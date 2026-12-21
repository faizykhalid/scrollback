#!/usr/bin/env bash
# Checks a running scrollback. Never contacts Instagram, Facebook or Ollama.
set -euo pipefail

backend=http://127.0.0.1:8080
sidecar=http://127.0.0.1:8001

expect_status() {
  local expected=$1 name=$2
  shift 2
  local actual
  actual=$(curl --silent --output /dev/null --write-out '%{http_code}' "$@" || true)
  if [[ $actual != "$expected" ]]; then
    echo "FAIL  $name (expected $expected, got $actual)"
    exit 1
  fi
  echo "ok    $name"
}

expect_status 200 "sidecar is running" "$sidecar/health"
expect_status 200 "sidecar API spec" "$sidecar/openapi.json"
expect_status 200 "web app is served" "$backend/index.html"
expect_status 200 "share target opens" "$backend/share"
expect_status 200 "backend and database" "$backend/api/items"
expect_status 200 "backend API spec" "$backend/api/openapi"
expect_status 200 "backend Swagger UI" --location "$backend/api/docs"
expect_status 400 "unsupported links are refused" \
  --header 'Content-Type: application/json' --data '{"url":"https://example.com/"}' "$backend/api/links"

echo "All checks passed."
