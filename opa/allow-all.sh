#!/usr/bin/env bash
# Replaces an existing service's policy (and roles) with one that allows everything. For local testing only.
# Usage: ./opa/allow-all.sh [service-name]
set -euo pipefail

SERVICE="${1:-orders}"
APM_URL="${APM_URL:-http://localhost:8080}"
APM_USER="${APM_USER:-opa}"
APM_PASSWORD="${APM_PASSWORD:-opa-secret}"

curl -sS --fail-with-body -u "${APM_USER}:${APM_PASSWORD}" -X PUT "${APM_URL}/policies/${SERVICE}" \
  -H 'Content-Type: application/json' \
  --data @- <<'BODY'
{"rego": "package authz\n\nimport rego.v1\n\ndefault allow := true\n", "roles": {}}
BODY
echo
echo "OPA picks this up on its next poll (up to 30 seconds)." >&2
