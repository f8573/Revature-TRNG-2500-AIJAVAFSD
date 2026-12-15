#!/bin/bash
set -euo pipefail

if (( $# != 1 )) || [[ ! -f ${1-} ]]; then
  printf 'Usage: %s logfile\n' "$0" >&2
  exit 1
fi
count=$(grep -ic 'error' -- "$1" || true)
printf 'Error lines: %s\n' "$count"
if (( count > 5 )); then
  printf 'ALERT: too many errors\n'
else
  printf 'Log looks healthy\n'
fi
