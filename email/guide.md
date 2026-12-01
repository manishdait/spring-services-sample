# Spring Services Email - Sample Application Guide

This sample shows how to use
[`spring-services-email`](https://github.com/OpenElementsLabs/spring-services/tree/main/spring-services-email) 

Sample application contain a small REST endpoint that sends **plain-text emails over SMTP** with the library's `EmailService`. Locally the emails are caught by [Mailpit](https://hub.docker.com/r/axllent/mailpit) using docker.


| Component | Address |
| --- | --- |
| Sample app | `http://localhost:8083` |
| Mailpit SMTP | `localhost:1025` (user `admin` / `password`) |
| Mailpit inbox (web UI) | `http://localhost:8025` |
| Swagger UI | `http://localhost:8083/swagger-ui.html` |

## Prerequisites

- Java 25
- Maven
- Docker (for PostgreSQL, Keycloak and Mailpit)

> [!Note]
> `spring-services-core` needs a database and a JWT issuer to start, even though this sample's endpoint
  uses neither.

## Setup
 
### 1. Maven dependencies
 
The BOM goes in `<dependencyManagement>` the modules are then declared without versions.
 
```xml
<properties>
    <java.version>25</java.version>
    <spring-services.version>2.0.0</spring-services.version>
    <springdoc.version>3.2.1</springdoc.version>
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
        <groupId>com.open-elements</groupId>
        <artifactId>spring-services-email</artifactId>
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
 
`spring-services-email` already brings `spring-boot-starter-mail`, so you don't add it yourself. The
module activates itself when it is on the classpath
 
### 2. Mailpit
 
`docker-compose.yml` runs Mailpit next to PostgreSQL and Keycloak:
 
```yaml
mailpit:
  image: axllent/mailpit
  container_name: mailpit
  ports:
    - "1025:1025" # SMTP
    - "8025:8025" # web inbox
  environment:
    - MP_SMTP_AUTH=admin:password # SMTP user and password
    - MP_SMTP_AUTH_ALLOW_INSECURE=true # allow auth without TLS (local only)
  networks:
    - spring-services
```
 
Mailpit accepts every email you can send to any
address, real or made up.


### 3. Application properties

`src/main/resources/application.yml`:

```yaml
spring:
  application:
    name: spring-service-sample-email
 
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
          issuer-uri: http://localhost:8080/realms/spring-services-samples
 
  mail:
    host: localhost
    port: 1025
    username: admin
    password: password
    properties:
      mail:
        smtp:
          auth: true
          starttls:
            enable: false # Mailpit runs without TLS locally
 
open-elements:
  email:
    from: springsample@dev.in
    # from-name: Spring Services Sample  # optional display name
 
server:
  port: 8083
```

| Property | Why |
| --- | --- |
| `spring.mail.host` | Turns on Spring Boot's `JavaMailSender`. Without it the app still starts, but every send fails (see below) |
| `spring.mail.port`, `username`, `password` | Mailpit's SMTP port and the user from `MP_SMTP_AUTH` |
| `spring.mail.properties.mail.smtp.auth` | Log in to the SMTP server with the user above |
| `spring.mail.properties.mail.smtp.starttls.enable` | `false` for Mailpit; `true` for real providers on port `587` |
| `open-elements.email.from` | Sender address of every email. Required: without it every send fails |
| `open-elements.email.from-name` | Optional display name, e.g. `Spring Services Sample <springsample@dev.in>` |
| `issuer-uri`, `datasource` | Required by `spring-services-core`, not by email |

> [!Note] 
> The library's own settings are under **`open-elements.email`** (with a hyphen), while the SMTP connection uses Spring Boot's standard **`spring.mail`**.

**What happens when something is missing:**

| Missing | At startup | When sending |
| --- | --- | --- |
| `spring.mail.host` | Warning: *"Email sending is not available. No JavaMailSender bean is registered…"* | `EmailException`: *Mail sending is not configured (set 'spring.mail.host')* |
| `open-elements.email.from` | nothing | `EmailException`: *Sender address is not configured (set 'open-elements.email.from')* |
| SMTP server not reachable | nothing | `EmailException`: *Failed to send email to '…'* |

The `EmailService` bean is always registered, so code that injects it starts in every environment and
only fails when it actually tries to send.


## Run

```bash
docker compose up -d
./mvnw -pl email spring-boot:run
```

Check that Mailpit is up by opening `http://localhost:8025`.


## Try it

Run the requests below from top to bottom in IntelliJ's HTTP client (`email/client.http`), then look
at the Mailpit inbox.

### Send an email

```http
### Send an email
POST http://localhost:8083/api/email
Content-Type: application/json
 
{
  "to": "jhondoe@dev.in",
  "subject": "Test Spring Services Samples",
  "body": "Hi Jhon Doe, welcome to the spring-services-email sample."
}
```

The response is `200` with an empty body. Open `http://localhost:8025`: the email is in the inbox,
from `springsample@dev.in` to `jhondoe@dev.in`.

## Endpoints

| Method | Path | Auth | Body |
| --- | --- | --- | --- |
| `POST` | `/api/email` | none (sample only) | `{to, subject, body}` |

## Using a real SMTP provider

Only the `spring.mail.*` properties change; the code stays the same. A typical provider on port `587`
with STARTTLS:

```yaml
spring:
  mail:
    host: smtp.example.com
    port: 587
    username: ${SMTP_USERNAME}
    password: ${SMTP_PASSWORD}
    properties:
      mail:
        smtp:
          auth: true
          starttls:
            enable: true
            required: true
 
open-elements:
  email:
    from: no-reply@your-domain.com
    from-name: Your App
```

The `from` address must be one your
provider allows you to send from, or the email is rejected.

## TODO
