# P0 decisions and assumptions

## Approved Decision_Log entries (proposed wording for Decision_Log v2)

**D-P7 Error codes outside OTP endpoints** (approved). Add `NOT_FOUND` (404, unknown path), `METHOD_NOT_ALLOWED` (405) and
`INTERNAL_ERROR` (500, generic message) to SRS 9.3 and TDD 7.5. Affects FR-OBS-001, NFR-MNT-004 (OpenAPI must list them).
Follow-up: SRS and TDD text still has to be updated by the document owner.

**D-P8 ArchUnit and NFR-MNT-003** (approved). One pinned test-scope exception (ArchUnit) recorded in docs/versions.md;
reword NFR-MNT-003 to "runtime and BOM-managed libraries come from the Boot dependency management; test-only tools outside the BOM may be pinned".

## Technical assumptions made in P0 (no SRS/TDD conflict; change on request)

| ID | Assumption |
|---|---|
| A-P0-1 | Inbound `X-Correlation-Id` is accepted only if it matches `[A-Za-z0-9._-]{8,64}`; otherwise a new `c-yyyyMMdd-<12 hex>` id is generated. |
| A-P0-2 | Health and Prometheus are on a separate management port (8081), bound to 127.0.0.1 by default and 0.0.0.0 in the container image. They are internal-only by network rule, not by authentication. |
| A-P0-3 | Logging uses a small custom Logback JSON layout (no extra dependency) so redaction applies to every value. Redaction is a safety net; secrets must still never be passed to a logger. |
| A-P0-4 | Secrets are read as files from `/run/secrets` (Spring configtree); file name = property name, for example `OTP_DB_PASSWORD`. |
| A-P0-5 | The `migrate` role is not in P0 (Flyway starts in M1). Roles in P0: api, worker, admin. |
| A-P0-6 | CI: no CI system exists, so `ci/run-ci.sh` is a host-neutral script; wiring it to a CI host is open until D-P2 is settled. |
