#!/bin/bash
set -euo pipefail

greet() {
  printf 'Hello, %s!\n' "$1"
}

add() {
  if [[ ! $1 =~ ^-?[0-9]+$ || ! $2 =~ ^-?[0-9]+$ ]]; then
    printf 'add expects two integers.\n' >&2
    return 1
  fi
  printf '%d\n' "$(( $1 + $2 ))"
}

greet 'Ashu'
printf '10 + 20 = '
add 10 20
greet 'Linux'
