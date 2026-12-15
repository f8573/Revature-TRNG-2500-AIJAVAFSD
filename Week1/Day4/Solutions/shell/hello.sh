#!/bin/bash
set -euo pipefail

printf 'Hello, Linux!\n'
printf 'Today is %s\n' "$(date +%A)"
printf 'Logged in as: %s\n' "$(whoami)"
