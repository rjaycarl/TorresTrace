# TorresTrace

TorresTrace is a Spring Boot starter for **API request/response capture, storage, replay, and inspection**.

It is designed to help developers and QA understand **what actually happened when a real user encounters an issue that
is difficult to reproduce**.

A user may only report:

> "The checkout failed."

The challenge is then to determine what happened across the application: which endpoint was called, what request reached
the application, what response was returned, and whether the request can be replayed for investigation.

TorresTrace provides the infrastructure to capture and inspect that information.

---

## Why TorresTrace?

Traditional logs often require developers to correlate many log statements manually. This becomes especially difficult
when:

- A user reports an issue without knowing the technical details.
- QA cannot reproduce the issue consistently.
- The problem depends on a specific request or sequence of events.
- Multiple application layers are involved.
- Developers need to inspect the original request/response before attempting a fix.

TorresTrace aims to make that investigation easier by keeping the request/response information together and providing
APIs for inspection and replay.

### The intended workflow

```text
Real user encounters a problem
              │
              ▼
        User reports issue
              │
              ▼
      QA / Developer investigates
              │
              ▼
        TorresTrace record
              │
      ┌───────┴────────┐
      ▼                ▼
   Inspect           Replay
      │                │
      └───────┬────────┘
              ▼
       Understand the
       actual failure
              │
              ▼
        Fix the issue
```

---

## Repository structure

TorresTrace is intended to contain both the reusable starter and a working consumer application.

```text
TorresTrace/
├── torres-trace-core/  # Publishes the torres-trace-spring-boot-starter artifact
└── torres-trace-demo/  # Example application consuming the starter
```

The **starter is the reusable component**.

The **demo is the proof of how it can be used in a real Spring Boot application**.

When exploring this repository, start with the demo if you want to see TorresTrace in action, then look at the starter
implementation to understand how it works.

---

# Using TorresTrace

## 1. Consumer prerequisites

- Java 21+
- Spring Boot 3.4.x
- Maven or Gradle

---

## 2. Add the dependency

Maven:

```xml

<dependency>
    <groupId>io.github.rjaycarl</groupId>
    <artifactId>torres-trace-spring-boot-starter</artifactId>
    <version>1.0.0</version>
</dependency>
```

---

## 3. Enable TorresTrace

Add the following to the consumer application's `application.yml`:

```yaml
torres-trace:
  enabled: true
  annotation-required: false
  exclude-paths:
    - /actuator/**
    - /health
  redacted-headers:
    - Authorization
    - Cookie
  redacted-json-fields:
    - password
    - accessToken
  replay-allowed-hosts:
    - test-api.example.internal
  max-payload-size: 1048576
  storage-mode: auto
```

With this configuration, TorresTrace is enabled globally and captures handlers without requiring `@EnableTorresTrace`.

---

# Storage

TorresTrace supports multiple storage modes.

| Mode                 | Value            | Behavior                              |
|----------------------|------------------|---------------------------------------|
| Auto                 | `auto`           | Use JPA if available, otherwise no-op |
| JPA                  | `jpa`            | Force database persistence            |
| Disabled persistence | `none`           | Capture hooks active, no persistence  |
| Single file          | `json_file`      | Persist all traces into one JSON file |
| Directory            | `file_directory` | Persist one JSON file per trace       |

## 4.1 JPA mode

For `storage-mode: jpa` (or `auto` with JPA present), configure the consumer datasource normally:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/db_torrestrace
    username: postgres
    password: your_password
  jpa:
    hibernate:
      ddl-auto: update
```

## 4.2 JSON file mode

```yaml
torres-trace:
  storage-mode: json_file
  json-storage-file: ./torres-trace-data/traces.json
```

## 4.3 File directory mode

```yaml
torres-trace:
  storage-mode: file_directory
  file-storage-directory: ./torres-trace-data/traces
```

---

# TorresTrace API

## 5. Available endpoints

When `torres-trace.enabled=true`, the starter exposes:

- `GET /api/v1/torres-trace`
- `GET /api/v1/torres-trace/{id}`
- `POST /api/v1/torres-trace/{id}/replay`
- `/api/v1/torres-trace/admin/**` — inspection/admin APIs

When `torres-trace.enabled=false`, TorresTrace controllers are not registered and these endpoints are not exposed in the
consumer application.

---

# Swagger / OpenAPI

TorresTrace OpenAPI visibility is intentionally separate from whether the consumer application uses Swagger.

## 6.1 Consumer Swagger

Add SpringDoc to the consumer:

```xml

<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
</dependency>
```

By default, TorresTrace endpoints are hidden from generated OpenAPI documentation:

```yaml
torres-trace:
  openapi:
    expose: false
```

This allows the consumer application to use Swagger for its own APIs without automatically exposing the TorresTrace
management endpoints.

## 6.2 Expose TorresTrace in Swagger

To include TorresTrace endpoints:

```yaml
torres-trace:
  openapi:
    expose: true
```

Only when `torres-trace.openapi.expose=true` will TorresTrace endpoints appear in `/v3/api-docs` and Swagger UI.

---

# Selective tracing

## 7. `@EnableTorresTrace` vs YAML configuration

Use:

- `torres-trace.enabled` for **global enable/disable** of TorresTrace infrastructure and endpoints.
- `torres-trace.annotation-required` for **selective tracing control**.

If tracing should only happen on explicitly annotated controllers/methods:

```yaml
torres-trace:
  enabled: true
  annotation-required: true
```

Then annotate the relevant handler:

```java

@EnableTorresTrace
@RestController
@RequestMapping("/payments")
public class PaymentController {
}
```

This allows the consumer application to decide which handlers should participate in TorresTrace.

---

# Demo application

The consumer/demo application should demonstrate the actual reason TorresTrace exists rather than only providing a "
Hello World" endpoint.

A useful demo flow is:

```text
Demo API
   │
   ▼
Request received
   │
   ▼
TorresTrace captures request/response
   │
   ▼
Trace stored
   │
   ├── List traces
   │
   ├── Inspect a trace
   │
   └── Replay a trace
```

For example:

1. Start the demo application.
2. Call a demo endpoint such as `/demo/echo`.
3. TorresTrace captures the request and response.
4. Query `/api/v1/torres-trace`.
5. Open a specific trace using `/api/v1/torres-trace/{id}`.
6. Replay the request using `/api/v1/torres-trace/{id}/replay`.

The demo should serve as a **living example of the starter**, making it possible for someone discovering TorresTrace on
GitHub to understand both **what it provides** and **how a consumer integrates it**.

---

# Verification

## 8. Minimal verification flow

1. Start the consumer/demo application.
2. Call a consumer API endpoint (for example `/demo/echo`).
3. Query `/api/v1/torres-trace` and confirm captured traces exist.
4. Open `/api/v1/torres-trace/{id}` and inspect the trace.
5. Call `/api/v1/torres-trace/{id}/replay` and verify the replay result.
6. Open `/v3/api-docs`.
7. Verify:
    - `torres-trace.openapi.expose=false` → no TorresTrace paths in the docs.
    - `torres-trace.openapi.expose=true` → TorresTrace paths are included.

---

# Configuration reference

## 9. Full `torres-trace` property reference

| Property                              | Type                                                 | Default                           | Description                                                                 |
|---------------------------------------|------------------------------------------------------|-----------------------------------|-----------------------------------------------------------------------------|
| `torres-trace.enabled`                | `boolean`                                            | `true`                            | Globally enables/disables TorresTrace components and endpoints              |
| `torres-trace.annotation-required`    | `boolean`                                            | `false`                           | When `true`, only handlers annotated with `@EnableTorresTrace` are captured |
| `torres-trace.exclude-paths`          | `List<String>`                                       | `[]`                              | Additional URL patterns excluded from capture                               |
| `torres-trace.redacted-headers`       | `List<String>`                                       | Common credential headers          | Header names masked before storage, matched case-insensitively              |
| `torres-trace.redacted-json-fields`   | `List<String>`                                       | Common credential field names      | JSON field names masked before storage at every nesting level                |
| `torres-trace.replay-allowed-hosts`   | `List<String>`                                       | `[]`                              | Exact host names permitted for replay; an empty list disables replay         |
| `torres-trace.max-payload-size`       | `int`                                                | `1048576`                         | Maximum request/response body size, in bytes, to capture                    |
| `torres-trace.storage-mode`           | `auto \| jpa \| none \| json_file \| file_directory` | `auto`                            | Selects the persistence backend                                             |
| `torres-trace.json-storage-file`      | `String`                                             | `./torres-trace-data/traces.json` | File path used when `storage-mode=json_file`                                |
| `torres-trace.file-storage-directory` | `String`                                             | `./torres-trace-data/traces`      | Directory used when `storage-mode=file_directory`                           |
| `torres-trace.openapi.expose`         | `boolean`                                            | `false`                           | Includes TorresTrace endpoints in generated OpenAPI docs when `true`        |

---

# Security and operational considerations

TorresTrace captures API request/response information. It masks common credential headers (`Authorization`, `Cookie`,
`Set-Cookie`, `Proxy-Authorization`, `X-API-Key`, and `X-Auth-Token`) and common JSON credential fields by default.
Extend the redaction lists for every sensitive field used by the host application. Redacted values are never replayed,
and sensitive headers are not sent by the replay operation.
Replay is disabled unless `replay-allowed-hosts` explicitly lists the intended target host names.

In particular, consider:

- Authentication headers and tokens.
- Passwords and secrets in request bodies.
- Personally identifiable information.
- Large request/response payloads.
- Retention and cleanup of stored traces.
- Access control for TorresTrace inspection and replay endpoints.

Use `exclude-paths`, payload-size limits, and selective tracing where appropriate.

TorresTrace is API record-and-replay testing infrastructure. It is not a replacement for application authentication,
authorization, auditing, or data-retention controls.

---

# Building from source

Build and test all modules with JDK 21:

```shell
./mvnw --batch-mode verify
```

`verify` produces the starter JAR, sources JAR, and Javadoc JAR under
`torres-trace-core/target/`.

## Publishing

The starter is ready for installation in an internal Maven repository with:

```shell
./mvnw --batch-mode install
```

To publish it for external dependency resolution, first create the GitHub repository at
`https://github.com/rjaycarl/TorresTrace`, verify ownership of the `io.github.rjaycarl` namespace in the Maven
Central Portal, configure signing and Central Portal credentials in CI, and publish a tagged release. The included
GitHub Actions workflow verifies every pull request and push to `main`; it deliberately does not publish artifacts or
store publishing credentials.

---

## License

Licensed under the [Apache License 2.0](LICENSE).
