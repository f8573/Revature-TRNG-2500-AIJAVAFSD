#!/bin/bash
set -euo pipefail

read -r -p 'Enter a number: ' n
if [[ ! $n =~ ^-?[0-9]+$ ]]; then
  printf 'Please enter an integer.\n' >&2
  exit 1
fi
if (( n > 0 )); then
  printf '%s is positive\n' "$n"
fi
