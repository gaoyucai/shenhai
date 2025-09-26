#!/usr/bin/env bash
set -euo pipefail
BASE_URL=${BASE_URL:-"http://localhost:8085"}
JQ=${JQ:-"jq"}

post_json(){
  local path="$1"; shift
  local json="$1"
  echo "== POST $path =="
  echo "$json" | curl -sS -X POST "$BASE_URL$path" -H 'Content-Type: application/json' -d @- | ${JQ} . | sed -n '1,140p'
}

contact='{
  "name":"测试用户",
  "email":"test@example.com",
  "company":"Demo Inc",
  "phone":"13800000000",
  "subject":"咨询",
  "message":"请联系我",
  "utm_source":"test",
  "utm_medium":"cli"
}'

quote='{
  "name":"测试用户",
  "email":"test@example.com",
  "company":"Demo Inc",
  "phone":"13800000000",
  "product_id":"hall-sensors",
  "quantity":10,
  "requirements":"需要样品与报价",
  "timeline":"2 weeks"
}'

post_json "/api/contact/message" "$contact"
post_json "/api/quote/request" "$quote"

echo "Done."



