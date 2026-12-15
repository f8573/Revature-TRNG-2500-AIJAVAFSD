#!/bin/bash
set -euo pipefail

n=1
while (( n <= 5 )); do
  printf '%d\n' "$n"
  ((n += 1))
done

if [[ ! -f names.txt ]]; then
  printf 'names.txt not found in the current directory.\n' >&2
  exit 1
fi
while IFS= read -r name || [[ -n $name ]]; do
  printf '> %s\n' "$name"
done < names.txt
