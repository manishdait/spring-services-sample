# Spring Services Storage - Sample Application Guide

This sample shows how to use
[`spring-services-storage`](https://github.com/OpenElementsLabs/spring-services/tree/main/spring-services-storage) 

The sample application has a small REST endpoint that **uploads, downloads and deletes files** through the
library's `ObjectStore`. Locally the files are stored in
[Record Store](https://github.com/OpenElementsLabs/record-store), an S3-compatible object store, running in
Docker.


| Component | Address |
| --- | --- |
| Sample app | `http://localhost:8084` |
| Record Store S3 API | `http://localhost:7600` |
| Record Store management API | `http://127.0.0.1:7601` |
| Record Store console (web UI) | `http://localhost:7602` |
| Swagger UI | `http://localhost:8084/swagger-ui.html` |


## Prerequisites

- Java 25
- Maven
- Docker (for PostgreSQL, Keycloak and Record Store)

> [!Note]
> `spring-services-core` needs a database and a JWT issuer to start, even though this sample's endpoints
use neither.

## Setup

### 1. Maven dependencies

The BOM goes in `<dependencyManagement>`, and the modules are then declared without versions.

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
        <artifactId>spring-services-storage</artifactId>
    </dependency>

    .....
</dependencies>
```

`spring-services-storage` already brings the AWS SDK S3 client, so you don't add it yourself.

Unlike the other modules, the storage module does **not** activate itself just by being on the classpath.
It ships three `ObjectStore` implementations (S3, file and in-memory), and `openelements.storage.type`
picks one. Without that property, no `ObjectStore` bean is registered.
 
### 2. Record Store
 
`docker-compose.yml` runs Record Store and its web console next to PostgreSQL and Keycloak:
 
```yaml
record-store:
  image: ghcr.io/openelementslabs/record-store
  read_only: true
  tmpfs:
    - /tmp
  security_opt:
    - no-new-privileges:true
  ports:
    - "7600:7600"           # S3 API, used by the sample app
    - "127.0.0.1:7601:7601" # management API, only reachable from your machine
  environment:
    - RECORD_STORE_ROOT_ACCESS_KEY=5a489c2083e6a083ae3748ed42e2212019fbeb7f
    - RECORD_STORE_ROOT_SECRET_KEY=2a8dbb74118ce1065d5853c0181978022d2274e3c1c76582b043929e097ac9cf
    - RECORD_STORE_CREDENTIAL_MASTER_KEY=248c072a355a27a103a2bf6cc7c103d95839b2c0890eebb67c2ae3daa6b9fb8a
    - RECORD_STORE_MANAGEMENT_SYSTEM_TOKEN=2ed8badacb62af3ae6b08997e99ed9ea1b0d1eabd52951c2fe98bac67d4406eb
    - RECORD_STORE_STORAGE_ENCRYPTION_ENABLED=true # encrypt stored objects at rest
    - RECORD_STORE_LOG_JSON=true
  volumes:
    - record_store_data:/var/lib/record-store # files survive a container restart
  healthcheck:
    test: [ "CMD", "record-store", "status", "--endpoint", "http://127.0.0.1:7601" ]
    interval: 30s
    timeout: 5s
    start_period: 5s
    retries: 3
  networks:
    - spring-services
 
console:
  image: ghcr.io/openelementslabs/record-store-console
  read_only: true
  tmpfs:
    - /tmp
  security_opt:
    - no-new-privileges:true
  depends_on:
    record-store:
      condition: service_healthy
  ports:
    - "7602:7602" # web console
  environment:
    - RECORD_STORE_API_URL=http://record-store:7601
    - RECORD_STORE_CONSOLE_SECURE_COOKIES=true
  networks:
    - spring-services
```
 
> [!Warning]
> These keys and tokens are for local development only.


### 3. Create the bucket

The object store **does not create buckets**. Create `sample-bucket` once before starting application using the console at `http://localhost:7602`


### 4. Application properties

`src/main/resources/application.yml`:

```yaml
spring:
  application:
    name: spring-service-sample-storage
 
  datasource:
    driver-class-name: org.postgresql.Driver
    url: jdbc:postgresql://localhost:5432/service_db
    username: postgres
    password: password
 
  jpa:
    database: postgresql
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
 
openelements:
  storage:
    type: s3
    s3:
      endpoint: http://localhost:7600
      access-key: 5a489c2083e6a083ae3748ed42e2212019fbeb7f
      secret-key: 2a8dbb74118ce1065d5853c0181978022d2274e3c1c76582b043929e097ac9cf
      region: us-east-1
      bucket: sample-bucket
 
server:
  port: 8084
```

| Property | Why |
| --- | --- |
| `openelements.storage.type` | Picks the implementation: `s3`, `file` or `memory`. Without it there is no `ObjectStore` bean |
| `openelements.storage.s3.endpoint` | Base URL of the S3 API: scheme, host and port only, no bucket name and no path |
| `openelements.storage.s3.access-key`, `secret-key` | Credentials for the S3 API. Here: Record Store's root key from `docker-compose.yml` |
| `openelements.storage.s3.region` | Optional, default `us-east-1`. Record Store accepts any value; AWS needs the bucket's real region |
| `openelements.storage.s3.bucket` | The bucket every file goes into. It must already exist |
| `issuer-uri`, `datasource` | Required by `spring-services-core`, not by storage |

The client always uses path-style addresses (`http://localhost:7600/sample-bucket/report.txt`), which is
what Record Store, Hetzner Object Storage and AWS S3 all accept.

> [!Note]
> The storage settings are under **`openelements.storage`** (no hyphen), while the email module uses
> **`open-elements.email`** (with a hyphen).

> [!Tip]
> Spring Boot limits uploads to **1 MB** per file by default. For larger files, raise
> `spring.servlet.multipart.max-file-size` and `spring.servlet.multipart.max-request-size`.


**What happens when something is missing or wrong:**

| Problem | At startup | When calling the API |
| --- | --- | --- |
| `openelements.storage.type` not set | Fails: no `ObjectStore` bean for `StorageService` to inject | – |
| `endpoint`, `bucket`, `access-key` or `secret-key` not set | Fails: *openelements.storage.s3.&lt;name&gt; is required* | – |
| Bucket does not exist | nothing | `500`, log shows `S3Exception … Status Code: 404` on `putObject` |
| Wrong `endpoint` (includes the bucket, or the wrong port) | nothing | `500`, log shows `S3Exception … Status Code: 404` |
| Wrong access or secret key | nothing | `500`, log shows `S3Exception … Status Code: 403` |
| Record Store not running | nothing | `500`, log shows `SdkClientException: Unable to execute HTTP request` |
| No file under the key (download or delete) | – | `404` problem response: *No file under key …* |

## Run

```bash
docker compose up -d
./mvnw -pl storage spring-boot:run
```

Check that Record Store is up with `docker compose ps` (the `record-store` service should show
`healthy`), or open the console at `http://localhost:7602`.

## Try it

Run the requests below from top to bottom in IntelliJ's HTTP client (`client.http`).

```http
### Upload a file (POST request)
POST http://localhost:8084/api/store/report.txt
Content-Type: multipart/form-data; boundary=WebAppBoundary

--WebAppBoundary
Content-Disposition: form-data; name="file"; filename="report.txt"
Content-Type: text/plain

This is a test file.
--WebAppBoundary--

### Download a file (GET request)
GET http://localhost:8084/api/store/report.txt
Accept: application/octet-stream

### Delete a file (DELETE request)
DELETE http://localhost:8084/api/store/report.txt

```

## Endpoints

| Method | Path | Auth | Body | Response |
| --- | --- | --- | --- | --- |
| `POST` | `/api/store/{key}` | none (sample only) | `multipart/form-data`, part `file` | `200` |
| `GET` | `/api/store/{key}` | none (sample only) | – | `200` file as attachment, `404` |
| `DELETE` | `/api/store/{key}` | none (sample only) | – | `200`, `404` |

`{key}` is a single path segment, such as `report.txt`. A key with `/` in it, such as `docs/report.txt`,
does not match these endpoints.

Downloads are always sent as `application/octet-stream`: the `ObjectStore` stores the content type on
upload but cannot return it. An application that needs the original type saves it in its own database
next to the key.


## Using a real S3 provider

Only the `openelements.storage.s3.*` properties change; the code stays the same. For example, AWS S3:

```yaml
openelements:
  storage:
    type: s3
    s3:
      endpoint: https://s3.eu-central-1.amazonaws.com
      region: eu-central-1
      bucket: my-app-files
      access-key: ${S3_ACCESS_KEY}
      secret-key: ${S3_SECRET_KEY}
```

## Without S3

The same code also runs without an object store server. Only `type` changes:

```yaml
openelements:
  storage:
    type: file
    file:
      root: ./data/objects # files are kept on disk under this directory
```

```yaml
openelements:
  storage:
    type: memory # files are kept on the heap and lost on restart; tests and local development only
```

## TODO
