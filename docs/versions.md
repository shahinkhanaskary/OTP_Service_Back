# Version baseline (NFR-MNT-003, CON-02 to CON-12, plan Q-28)

Checked on 7 November 2026. Rule: Spring Boot manages library versions; only the exceptions below are pinned (D-P8).

| Component | Value in P0 | How it was checked |
|---|---|---|
| Java | 21 (LTS) | project decision |
| Spring Boot | 4.1.2 (released 23 Oct 2026) | Spring blog release post |
| Testcontainers | 2.0.5, managed by Boot | Boot 4.1.2 dependency list on GitHub |
| ArchUnit | 1.5.1, **pinned**, test scope only (D-P8) | ArchUnit repository README |
| Maven (wrapper) | 3.9.11 | **not verified as latest 3.9.x**; any 3.9.x works with Boot 4.1 |
| Maven wrapper scripts | 3.3.4 | Apache maven-wrapper repository |
| PostgreSQL image | `postgres:18` (floating) | **patch not verified** |
| Valkey image | `valkey/valkey:9` (floating) | **patch not verified** |
| RabbitMQ image | `rabbitmq:4.4-management` (floating) | **patch not verified** |
| Keycloak image | `quay.io/keycloak/keycloak:26.8` (floating) | **tag not verified** |
| Temurin base images | `eclipse-temurin:21-jdk` / `21-jre` | floating |

Open items: pin exact patch tags (and image digests for production) once the first successful Compose start is confirmed.
