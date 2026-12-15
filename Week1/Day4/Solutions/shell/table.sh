#!/bin/bash
set -euo pipefail

read -r -p 'Enter a positive integer: ' n
if [[ ! $n =~ ^[0-9]+$ ]] || (( n <= 0 )); then
  printf 'Error: enter a positive integer.\n' >&2
  exit 1
fi
for ((i = 1; i <= 10; i++)); do
  printf '%d x %d = %d\n' "$n" "$i" "$((n * i))"
done
