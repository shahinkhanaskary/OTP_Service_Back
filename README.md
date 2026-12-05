# Central OTP Service (MCIT)

Phase P0 skeleton. Java 21, Spring Boot 4.1.2, one artifact with three runtime roles selected by `OTP_ROLE` (api, worker, admin).

## Run locally
```
docker compose -f deploy/compose/compose.dev.yml up -d
OTP_ROLE=api SPRING_PROFILES_ACTIVE=dev ./mvnw spring-boot:run
curl http://localhost:8081/actuator/health/readiness
```

## Tests
```
./mvnw -B test       # unit and architecture tests, no Docker
./mvnw -B verify     # plus integration tests (needs Docker)
```

## Configuration layers (NFR-DEP-002)
1. Defaults in `application.yml`. 2. Environment variables (`OTP_ROLE`, `OTP_DB_URL`, `OTP_DB_USER`, `OTP_HTTP_PORT`, `OTP_MANAGEMENT_PORT`, `OTP_MANAGEMENT_BIND`, `OTP_DB_POOL_SIZE`).
3. Secrets as files under `/run/secrets` (`OTP_DB_PASSWORD`). 4. Run-time settings in the database (M1 and later).

See `docs/versions.md` and `docs/adr/0001-p0-decisions.md`.
