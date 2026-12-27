#!/usr/bin/env bash
# Starts an OPA server that polls access-policy-management for a service's bundle.
# Usage: ./opa/run-opa.sh [service-name]
set -euo pipefail

SERVICE="${1:-orders}"
APM_URL="${APM_URL:-http://localhost:8080}"
APM_USER="${APM_USER:-opa}"
APM_PASSWORD="${APM_PASSWORD:-opa-secret}"
OPA_ADDR="${OPA_ADDR:-localhost:8181}"

command -v opa >/dev/null || { echo "opa is not on the PATH" >&2; exit 1; }

# Holds the credentials, so keep it private to this user.
config="$(mktemp /tmp/opa-config.XXXXXX)"
trap 'rm -f "$config"' EXIT

token="$(printf '%s:%s' "$APM_USER" "$APM_PASSWORD" | base64 | tr -d '\n')"

cat > "$config" <<CONFIG
services:
  apm:
    url: ${APM_URL}
    credentials:
      bearer:
        scheme: Basic
        token: "${token}"
bundles:
  authz:
    service: apm
    resource: bundles/${SERVICE}
    polling:
      min_delay_seconds: 10
      max_delay_seconds: 30
CONFIG

opa run --server --addr "$OPA_ADDR" --config-file "$config"
