# Spring Services Core - Sample Application Guide

This sample shows how to use
[`spring-services-core`](https://github.com/OpenElementsLabs/spring-services/tree/main/spring-services-core)
in a Spring Boot application: a small **book catalogue** secured with **Keycloak (JWT)** for users
and **API keys** for machine access.

| Component | Address |
| --- | --- |
| Sample app | `http://localhost:8081` |
| Keycloak | `http://localhost:8080` (realm `spring-services-samples`) |
| PostgreSQL | `localhost:5432` (database `service_db`) |
| Swagger UI | `http://localhost:8081/swagger-ui.html` |

## Prerequisites

- Java 25
- Maven
- Docker (for PostgreSQL and Keycloak)

## Setup

### 1. Maven dependencies

The BOM goes in `<dependencyManagement>` the modules are then declared without versions.

```xml
<properties>
    <java.version>25</java.version>
    <spring-services.version>2.0.0</spring-services.version>
    <springdoc.version>3.1.1</springdoc.version>
</properties>
 
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>com.open-elements</groupId>
            <artifactId>spring-services-bom</artifactId>
            <version>${spring-services.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>

<dependencies>
    <dependency>
        <groupId>com.open-elements</groupId>
        <artifactId>spring-services-core</artifactId>
    </dependency>
 
    <dependency>
        <groupId>org.postgresql</groupId>
        <artifactId>postgresql</artifactId>
        <scope>runtime</scope>
    </dependency>
 
    <dependency>
        <groupId>org.springdoc</groupId>
        <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
        <version>${springdoc.version}</version>
    </dependency>
</dependencies>
```

`spring-services-core` already brings `spring-boot-starter-webmvc`, `-security`, `-data-jpa`,
`-validation` and `-security-oauth2-resource-server`, so no other Spring starters are needed.

### 2. Application properties

`src/main/resources/application.yml`:

```yaml
spring:
  application:
    name: spring-service-sample-core
 
  datasource:
    url: jdbc:postgresql://localhost:5432/service_db
    username: postgres
    password: password
 
  jpa:
    open-in-view: false
    hibernate:
      ddl-auto: update # fine for a sample; use Flyway + validate in production
    properties:
      jakarta:
        persistence:
          create-database-schemas: true # creates the library's schema oe_spring_services
 
  security:
    oauth2:
      resourceserver:
        jwt:
          # must match the realm you get tokens from
          issuer-uri: http://localhost:8080/realms/spring-services-samples
 
server:
  port: 8081
```

| Property | Why |
| --- | --- |
| `create-database-schemas` | Library tables (`users`, `api_keys`, `audit_log`, ...) live in the schema `oe_spring_services` |
| `issuer-uri` | Required: without a JWT decoder the app does not start |
| `server.port` | Keycloak runs on 8080 |



### 3. Keycloak

The spring-services library reads these claims from the access token:

| Claim | Used for |
| --- | --- |
| `sub` | identifies the local user row |
| `preferred_username` | user name (falls back to `email`, then `sub`) |
| `name`, `email` | synced into the local user on every request |
| `roles` (top-level array) | becomes `ROLE_*` authorities, e.g. `APP-ADMIN` → `@RequiresAppAdmin` |


**Configure the realm `spring-services-samples:`**

1. **Client** `samples-rest-api`: OpenID Connect, *Client authentication* off, *Direct access grants* **on** (needed for the password grant used below).
2. **User** `jhondoe` / `password` with *Email verified* on, a first and last name, and the roles `APP-USER` (and `APP-ADMIN` to try deletes).



## Run

```bash
docker compose up -d # PostgreSQL (+ Keycloak if it is in your compose file)
./mvnw -pl core spring-boot:run
```

Check that it is up:

```bash
curl http://localhost:8081/api/public/db-health
```


## Try it

Run the requests below from top to bottom in IntelliJ's HTTP client.

### 1. Public endpoint – no authentication

```http
### Check database health
GET http://localhost:8081/api/public/db-health
```

Paths under `/api/public/**` are opened by the sample's own security chain; everything else
needs a JWT or an API key.

### 2. Get an access token from Keycloak

```http
### Get access token (password grant)
POST http://localhost:8080/realms/spring-services-samples/protocol/openid-connect/token
Content-Type: application/x-www-form-urlencoded
 
grant_type=password&client_id=samples-rest-api&username=jhondoe&password=password
 
> {%
    client.global.set("auth_token", response.body.access_token);
%}
```

The token is valid for a few minutes (Keycloak's default is 5). Run this request again when you
get `401`.

### 3. Books – JWT authentication

```http
### Create a book
POST http://localhost:8081/api/books
Content-Type: application/json
Authorization: Bearer {{auth_token}}
 
{
  "title": "Clean Code",
  "author": "Robert C. Martin",
  "isbn": "9780132350884"
}
 
> {%
    client.global.set("bookId", response.body.id);
%}
 
### Get all books (paged)
GET http://localhost:8081/api/books?page=0&size=20&sort=title
Authorization: Bearer {{auth_token}}
 
### Get a book by id
GET http://localhost:8081/api/books/{{bookId}}
Authorization: Bearer {{auth_token}}
 
### Update a book
PUT http://localhost:8081/api/books/{{bookId}}
Content-Type: application/json
Authorization: Bearer {{auth_token}}
 
{
  "title": "Clean Code",
  "author": "Robert Martin",
  "isbn": "9780132350884"
}
 
### Delete a book (needs the APP-ADMIN role)
DELETE http://localhost:8081/api/books/{{bookId}}
Authorization: Bearer {{auth_token}}
```

The created book's id is stored in `bookId`, so the following requests need no copy and paste.

### 4. API keys

```http
### Create an API key (JWT; the raw key is returned only once)
POST http://localhost:8081/api/api-key
Content-Type: application/json
Authorization: Bearer {{auth_token}}
 
{
  "name": "CI Pipeline"
}
 
> {%
    client.global.set("api_key", response.body.key);
%}
 
### Fetch books with the API key
GET http://localhost:8081/api/external/books
X-API-Key: {{api_key}}
 
### Get a book by id with the API key
GET http://localhost:8081/api/external/books/{{bookId}}
X-API-Key: {{api_key}}
```

Everything under `/api/external/**` is handled by the library's API-key chain: it accepts only
the `X-API-Key` header and only `GET`, `HEAD` and `OPTIONS`. A `POST` there is always `403`, and a
JWT is not accepted.



## Endpoints

| Method | Path | Auth | Role |
| --- | --- | --- | --- |
| `GET` | `/api/public/db-health` | none | |
| `GET` | `/api/books` | JWT | any |
| `GET` | `/api/books/{id}` | JWT | any |
| `POST` | `/api/books` | JWT | any |
| `PUT` | `/api/books/{id}` | JWT | any |
| `DELETE` | `/api/books/{id}` | JWT | any |
| `POST` | `/api/api-key` | JWT | any |
| `GET` | `/api/external/books` | API key | |
| `GET` | `/api/external/books/{id}` | API key | |

## Error responses

Every error, including `401` and `403`, is returned as `application/problem+json` (RFC 9457):

```json
{
  "type": "https://open-elements.com/problems/spring-services/not-found",
  "title": "Not Found",
  "status": 404,
  "detail": "No book with id 550e8400-e29b-41d4-a716-446655440000",
  "instance": "/api/books/550e8400-e29b-41d4-a716-446655440000",
  "traceId": "4bf92f3577b34da6a3ce929d0e0e4736"
}
```


## TODO



- [x] Listeners for `OnObjectCreate`, `OnObjectUpdate` (with the previous state) and `OnObjectDelete`
- [ ] Custom problem types eg.`BookProblems` enum
- [ ] Users `/api/me` with `UserService.getCurrentUser()`
- [ ] Role annotations examples using `@RequiresAppAdmin`
- [x] Keycloak in Docker Compose with a realm export
- [ ] Add a global exception handler for the application
 
