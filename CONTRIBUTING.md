# Contributing

## Prerequisites

- JDK 21
- Maven 3.9+, or the repository Maven wrapper

## Local verification

Run the full build before opening a pull request:

```shell
./mvnw --batch-mode verify
```

Keep changes focused, add tests for behavioral changes, and update the README when configuration or public API behavior changes. Never include credentials, captured production payloads, or other sensitive data in commits or test fixtures.
