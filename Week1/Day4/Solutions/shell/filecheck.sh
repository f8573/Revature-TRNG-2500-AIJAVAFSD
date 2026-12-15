#!/bin/bash
set -euo pipefail

if (( $# != 1 )); then
  printf 'Usage: %s path\n' "$0" >&2
  exit 1
fi
path=$1
if [[ -f $path ]]; then
  printf '%s is a regular file\n' "$path"
elif [[ -d $path ]]; then
  printf '%s is a directory\n' "$path"
else
  printf '%s does not exist\n' "$path"
fi
