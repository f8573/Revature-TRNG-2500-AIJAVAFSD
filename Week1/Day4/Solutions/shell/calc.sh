#!/bin/bash
set -euo pipefail

read -r -p 'Enter first integer: ' a
read -r -p 'Enter second integer: ' b
if [[ ! $a =~ ^-?[0-9]+$ || ! $b =~ ^-?[0-9]+$ ]]; then
  printf 'Please enter integers.\n' >&2
  exit 1
fi
if (( b == 0 )); then
  printf 'Cannot divide by zero.\n' >&2
  exit 1
fi
printf 'Sum        : %d\n' "$((a + b))"
printf 'Difference : %d\n' "$((a - b))"
printf 'Product    : %d\n' "$((a * b))"
printf 'Quotient   : %d\n' "$((a / b))"
