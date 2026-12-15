#!/bin/bash
set -euo pipefail

read -r -p 'Enter an integer: ' n
if [[ ! $n =~ ^-?[0-9]+$ ]]; then
  printf 'Please enter an integer.\n' >&2
  exit 1
fi
if (( n % 2 == 0 )); then
  printf '%s is EVEN\n' "$n"
else
  printf '%s is ODD\n' "$n"
fi
