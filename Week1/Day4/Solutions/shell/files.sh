#!/bin/bash
set -euo pipefail

shopt -s nullglob
files=(./*.txt)
if (( ${#files[@]} == 0 )); then
  printf 'No .txt files found.\n'
  exit 0
fi
for f in "${files[@]}"; do
  printf '%s: %s lines\n' "$f" "$(wc -l < "$f")"
done
