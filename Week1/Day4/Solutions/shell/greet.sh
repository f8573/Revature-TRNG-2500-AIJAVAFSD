#!/bin/bash
set -euo pipefail

read -r -p 'Enter your city: ' city
printf 'City        : %s\n' "$city"
printf 'Script name : %s\n' "$0"
printf 'First arg   : %s\n' "${1-}"
printf 'Second arg  : %s\n' "${2-}"
printf 'Arg count   : %s\n' "$#"
printf 'All args    :'
printf ' %s' "$@"
printf '\n'
