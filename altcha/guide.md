# Spring Services Altcha - Sample Application Guide

This sample shows how to use
[`spring-services-altcha`](https://github.com/OpenElementsLabs/spring-services/tree/main/spring-services-altcha)

Sample contain a public **form** that anyone can submit **without logging in**,
protected against bots by [ALTCHA](https://altcha.org), a self-hosted proof of work with no external
service, no cookies and no tracking.

| Component | Address |
| --- | --- |
| Sample app (form) | `http://localhost:8082` |
| Challenge endpoint | `http://localhost:8082/api/altcha/challenge` |


## How it works
```mermaid
sequenceDiagram
    autonumber
    participant B as Browser<br/>(index.html + widget)
    participant C as AltchaChallengeController<br/>(altcha module)
    participant F as FormController<br/>(sample-app)
    participant S as AltchaService<br/>(altcha module)
 
    B->>C: GET /api/altcha/challenge
    C-->>B: 200 signed challenge (JSON)
 
    Note over B: widget solves the proof of work<br/>
 
    B->>F: POST /api/form<br/>{name, email, message, altcha: payload}
    F->>S: requireVerified(payload)
 
    alt verified
        S-->>F: returns normally
        Note over F: do stuff with form data
        F-->>B: 202 { message }
    else missing, invalid, expired or reused
        S-->>F: throws AltchaVerificationException
        F-->>B: 400 application/problem+json
    end
```


## Prerequisites

- Java 25
- Maven
- Docker (for PostgreSQL and Keycloak)

> [!Note] 
> `spring-services-core` still needs a database and a JWT issuer to start, even though this sample's flow uses neither a login nor a table of its own.


## Setup

### 1. Maven dependencies

The BOM goes in `<dependencyManagement>` the modules are then declared without versions.

```xml
<properties>
    <java.version>25</java.version>
    <spring-services.version>2.0.0</spring-services.version>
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
        <artifactId>spring-services-altcha</artifactId>
    </dependency>
</dependencies>
```

`spring-services-altcha` brings the ALTCHA Java library (`org.altcha:altcha`, protocol v2). The
browser widget is **not** included the page loads it itself (see step 4).

### 2. Application properties

`src/main/resources/application.yml`:

```yaml
spring:
  application:
    name: "spring-service-sample-altcha"

  datasource:
    driver-class-name: org.postgresql.Driver
    url: jdbc:postgresql://localhost:5432/service_db
    username: postgres
    password: password

  jpa:
    database: postgresql
    hibernate:
      ddl-auto: update
    properties:
      jakarta:
        persistence:
          create-database-schemas: true

  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: http://localhost:8080/realms/spring-services-samples

openelements:
  altcha:
    enabled: true
    hmac-key: ${ALTCHA_HMAC_KEY} # at least 32 characters, never commit it
    # optional, these are the defaults:
    # challenge-path: /api/altcha/challenge
    # expires: PT10M
    # cost: 5000
 
server:
  port: 8082
```

| Property | Why |
| --- | --- |
| `openelements.altcha.enabled` | The module is **false by default**; nothing is registered without it |
| `openelements.altcha.hmac-key` | Signs the challenges. Required once `enabled: true` start-up fails if it is missing or shorter than 32 characters |
| `openelements.altcha.expires` | How long a visitor has to solve and submit a challenge |
| `openelements.altcha.cost` | PBKDF2 iterations per attempt; higher means more work for the browser (and for bots) |
| `issuer-uri`, `datasource` | Required by `spring-services-core`, not by ALTCHA |

Generate a key and export it before starting the app:

```bash
export ALTCHA_HMAC_KEY=$(openssl rand -base64 48)
```

### 3. Security: open the form and the page

Once the module is enabled, it registers its **own** security filter chain (`@Order(0)`) that
matches only the challenge path: `GET` is permitted, every other method is denied. That is why the
widget can fetch a challenge although `spring-services-core` secures every endpoint with JWT by
default.

The module does **not** open your form endpoint or your static files. They would otherwise fall
through to the library's default JWT chain (`@Order(2)`) and answer `401`. The sample opens them
with a chain of its own:

```java
@Configuration(proxyBeanMethods = false)
public class AppConfig {
 
  /** Opens the contact page and the form endpoint; everything else stays behind the JWT chain. */
  @Bean
  @Order(0)
  public SecurityFilterChain publicFormFilterChain(HttpSecurity http) {
    return http.securityMatcher("/", "/index.html", "/index.css", "/api/form")
        .authorizeHttpRequests(
            request ->
                request
                    .requestMatchers(HttpMethod.GET, "/", "/index.html", "/index.css").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/form").permitAll()
                    .anyRequest().denyAll())
        .csrf(AbstractHttpConfigurer::disable)
        .build();
  }
}
```

Spring Security uses the **first** chain whose `securityMatcher` matches the request, so the order of
the chains decides who handles which path:

| Order | Chain | Matches | Rule |
| --- | --- | --- | --- |
| 0 | `altchaSecurityFilterChain` (library altcha-module) | `/api/altcha/challenge` | `GET` permitted, rest denied |
| 0 | `publicFormFilterChain` (sample) | `/`, `/index.html`, `/style.css`, `/api/form` | page `GET`, form `POST` permitted |
| 1 | `externalApiFilterChain` (library core-module) | `/api/external/**` | API key |
| 2 | `defaultFilterChain` (library core-module) | everything else | JWT |

The two `@Order(0)` chains match different paths, so their relative order does not matter.

### 5. The page

Two static files in `src/main/resources/static/`:

| File | Content |
| --- | --- |
| `index.html` | The form, the ALTCHA widget and a small script that posts the form as JSON |
| `index.css` | The page's styles |

The widget is loaded from the CDN and pointed at the challenge endpoint:

```html
<script async defer type="module"
        src="https://cdn.jsdelivr.net/gh/altcha-org/altcha/dist/main/altcha.min.js"></script>
 
<altcha-widget id="altcha" challenge="/api/altcha/challenge" name="altcha"></altcha-widget>
```

It solves the challenge in the browser and writes the result into a hidden field named `altcha`.
The script sends that field with the rest of the form to `POST /api/form`, shows the `message` of a
successful response or the `detail` of a problem, and calls `widget.reset()` afterwards so the next
attempt gets a fresh challenge.

## Run

```bash
docker compose up -d # setup docker container
./mvnw -pl altcha spring-boot:run
```





## Try it

### 1. Web Application

Open `http://localhost:8082`, wait until the box *"I'm not a robot"* is ticked, fill in the form and
send it.

### 2. HTTP client

The proof of work has to be solved by the widget, so the HTTP client can only show the endpoint and
the failure cases. Run the requests from top to bottom.

```http
### Get a challenge (GET request - Public API)
GET http://localhost:8082/api/altcha/challenge

### Submit form without altcha (POST request - Public API)
POST http://localhost:8082/api/form
Content-Type: application/json
Accept-Language: en

{
  "name": "Jhon Doe",
  "message": "Hello!"
}

### Submit form withinvalid altcha (POST request - Public API)
POST http://localhost:8082/api/form
Content-Type: application/json

{
  "name": "Jhon Doe",
  "message": "Hello!",
  "altcha": "not-a-payload"
}
```

**Replay:** send the form once in the browser, copy the request body of `POST /api/form` from the
browser's developer tools (Network tab) and send it again from the HTTP client. The first request was
`202`, the second is `400 altcha-reused`.

## Endpoints

| Method | Path | Auth | Provided by |
| --- | --- | --- | --- |
| `GET` | `/` (`index.html`, `style.css`) | none | sample |
| `GET` | `/api/altcha/challenge` | none | library |
| `POST` | `/api/form` | none, ALTCHA solution required | sample |

## TODO

- [ ] Add an end point to perform replay scenario
- [ ] Replay scenario for web application
