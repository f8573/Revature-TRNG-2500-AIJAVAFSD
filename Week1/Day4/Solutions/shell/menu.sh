#!/bin/bash
set -euo pipefail

while true; do
  printf '\n1) Show date\n2) Show disk usage\n3) List files\n4) Quit\n'
  read -r -p 'Choose an option: ' choice
  case $choice in
    1) date ;;
    2) df -h ;;
    3) ls -la ;;
    4) printf 'Goodbye\n'; break ;;
    *) printf 'Invalid option\n' ;;
  esac
done
