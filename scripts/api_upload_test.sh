#!/usr/bin/env bash
set -euo pipefail
BASE_URL=${BASE_URL:-"http://localhost:8085"}

make_tmp_file(){
  local name="$1"; local content="$2"; local path
  path=$(mktemp "/tmp/${name}.XXXXXX")
  printf "%s" "$content" > "$path"
  echo "$path"
}

run_case(){
  local filepath="$1"; local mime="$2"
  echo "== Upload: $filepath ($mime) =="
  curl -sS -X POST "$BASE_URL/api/upload" \
    -H "Content-Type: multipart/form-data" \
    -F "file=@${filepath};type=${mime}" | jq . | sed -n '1,120p'
}

img=$(make_tmp_file image "PNG")
pdf=$(make_tmp_file doc "PDF")

# rename to have proper extensions
img_png="${img}.png"; mv "$img" "$img_png"
pdf_pdf="${pdf}.pdf"; mv "$pdf" "$pdf_pdf"

run_case "$img_png" "image/png"
run_case "$pdf_pdf" "application/pdf"

echo "Done."



