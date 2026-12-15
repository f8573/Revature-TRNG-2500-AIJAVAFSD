#!/bin/bash
set -euo pipefail

for fruit in apple banana mango; do
  printf 'I like %s\n' "$fruit"
done

for n in {1..5}; do
  printf 'Number %d\n' "$n"
done

for ((n = 1; n <= 3; n++)); do
  printf 'Square of %d is %d\n' "$n" "$((n * n))"
done
