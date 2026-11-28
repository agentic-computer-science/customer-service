# customer-service

A mock Spring Boot 4 service for [CVE Auto-Fix](https://github.com/leonalessio/leonalessio-acs-project). Stores customers in an embedded H2 database (`POST /customers`, `GET /customers/{id}`) and records activity with Log4j 1 (`GET /activity`).

It carries deliberately old dependencies. Don't upgrade them by hand: the pipeline's evaluation compares its results with the expected outcomes below.

## Planted vulnerabilities

| Planted dependency | Level | Expected outcome |
| --- | --- | --- |
| `log4j:log4j` 1.2.17, used by `ActivityLog` (CVE-2019-17571, CVE-2022-23305, CVE-2022-23307 CRITICAL and three HIGH) | 4: no fixed version exists | Needs human review, no agent session. Log4j 1 is end of life; Trivy's only "fixed version" (2.0, for CVE-2023-26464) is Log4j 2, a different artifact |
| `com.h2database:h2` 1.4.200, used by `CustomerRepository` (CVE-2021-42392, CVE-2022-23221 CRITICAL and two HIGH) | 4: fixed only in a new major that removes APIs the service uses | Reverted after 3 attempts: H2 2.x removes `org.h2.api.TimestampWithTimeZone`, which `CustomerRepository` reads |

Each planted library has its own tests, so a bump that breaks it fails the build.

## Build

```bash
./gradlew build
```

Dependency versions live in `gradle/libs.versions.toml`, and locking is on: after changing a version, rewrite the lockfile with

```bash
./gradlew resolveAndLockAll --write-locks
```

`gradle.lockfile` is what Trivy scans. The `Dockerfile` builds on `eclipse-temurin:21-jdk` and runs on an old, pinned `eclipse-temurin:21.0.5_11-jre` image, so the image scan has base-image CVEs to report.

## Rules for the pipeline

The CVE Auto-Fix pipeline may edit `gradle/libs.versions.toml`, `gradle.lockfile`, `build.gradle.kts` and `src/main/**`. It never edits `src/test/**`, the Gradle wrapper, `settings.gradle.kts`, `.github/**` or the `Dockerfile`.
