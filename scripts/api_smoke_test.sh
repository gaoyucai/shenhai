#!/usr/bin/env bash
set -euo pipefail
BASE_URL=${BASE_URL:-"http://localhost:8085"}
JQ=${JQ:-"jq"}

section(){ echo; echo "==== $1 ===="; }
check(){
  local path="$1"; shift
  section "GET $path"
  http_status=$(curl -s -o /tmp/api_out.json -w "%{http_code}" "$BASE_URL$path" || true)
  echo "HTTP $http_status"
  if [ "$http_status" = "200" ]; then
    if command -v "$JQ" >/dev/null 2>&1; then
      "$JQ" . </tmp/api_out.json | sed -n '1,160p'
    else
      cat /tmp/api_out.json | sed -n '1,160p'
    fi
  else
    cat /tmp/api_out.json | sed -n '1,160p'
  fi
}

# Health
check "/api/health"

# Homepage
check "/api/homepage"

# Products
check "/api/products?limit=5"
check "/api/products/categories"

# Solutions
check "/api/solutions?limit=5"

# About
check "/api/about"

# Translations
check "/api/translations/zh"
check "/api/translations/en"

# Downloads list (if implemented)
check "/api/downloads?limit=5" || true

# Done
echo; echo "All checks attempted against $BASE_URL";
