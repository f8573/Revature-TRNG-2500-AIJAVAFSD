#!/bin/bash
set -euo pipefail

read -r -p 'Enter start, stop or status: ' action
case $action in
  start)  printf 'Service started\n' ;;
  stop)   printf 'Service stopped\n' ;;
  status) printf 'Service status: running\n' ;;
  *)      printf 'Invalid option\n' ;;
esac
