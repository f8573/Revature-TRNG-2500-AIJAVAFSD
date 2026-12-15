#!/bin/bash
set -euo pipefail

for ((i = 1; i <= 10; i++)); do
  (( i == 3 )) && continue
  (( i == 6 )) && break
  printf '%d\n' "$i"
done
printf 'Loop finished\n'
