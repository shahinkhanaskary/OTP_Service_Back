#!/usr/bin/env bash
# Host-neutral CI entry point (no Git host / CI system chosen yet, see D-P2). Any CI or a developer runs the same gates:
#   build + unit + integration tests, secret scan, static analysis, dependency/image scan.
# Every tool is required: a missing tool fails the run, it is never skipped silently.
set -euo pipefail
cd "$(dirname "$0")/.."

need() { command -v "$1" >/dev/null 2>&1 || { echo "CI FAIL: required tool '$1' is not installed" >&2; exit 2; }; }
need docker; need gitleaks; need semgrep; need trivy

echo "== build, unit tests, integration tests (needs Docker for Testcontainers)"
./mvnw -B verify

echo "== requirement traceability matrix"
mkdir -p docs/traceability
ci/traceability.sh > docs/traceability/matrix.csv

echo "== secret scan"
gitleaks detect --no-git --source . --redact --config .gitleaks.toml

echo "== static analysis"
semgrep scan --config p/java --error --quiet src

echo "== dependency vulnerabilities (HIGH, CRITICAL fail the run)"
trivy fs --scanners vuln --severity HIGH,CRITICAL --exit-code 1 pom.xml

echo "== container image build and scan"
docker build -t otp-service:ci .
trivy image --severity HIGH,CRITICAL --exit-code 1 otp-service:ci

echo "CI PASSED"
