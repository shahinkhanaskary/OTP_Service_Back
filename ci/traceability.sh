#!/usr/bin/env bash
# NFR-TST-001: build requirement-to-test CSV from @Verifies annotations. Usage: ci/traceability.sh > docs/traceability/matrix.csv
set -euo pipefail
cd "$(dirname "$0")/.."
echo "requirement_id,test_class"
grep -rl '@Verifies' src/test/java --include='*.java' | sort | while read -r file; do
  cls=$(basename "$file" .java)
  grep -h '@Verifies' "$file" | grep -v '^import' | grep -o '"[A-Z][A-Z0-9-]*"' | tr -d '"' | sort -u | while read -r id; do
    echo "$id,$cls"
  done
done | sort -u
