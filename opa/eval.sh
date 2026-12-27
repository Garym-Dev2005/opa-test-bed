#!/usr/bin/env bash
# Evaluates a rule against the policy the running OPA server has loaded.
# Usage: ./opa/eval.sh [input-json] [rule-path]
set -euo pipefail

INPUT="${1:-}"
[ -n "$INPUT" ] || INPUT='{}'
RULE="${2:-authz/allow}"
OPA_URL="${OPA_URL:-http://localhost:8181}"

# Without a bundle every rule is undefined, so fail clearly instead.
if ! curl -sSf -o /dev/null "${OPA_URL}/health?bundles"; then
  echo "OPA at ${OPA_URL} is not running or has not loaded the bundle" >&2
  exit 1
fi

# A response without "result" means the rule is not defined.
curl -sSf -X POST "${OPA_URL}/v1/data/${RULE}" \
  -H 'Content-Type: application/json' \
  --data "{\"input\": ${INPUT}}"
echo
