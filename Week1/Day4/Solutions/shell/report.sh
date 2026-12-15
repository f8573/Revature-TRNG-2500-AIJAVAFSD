#!/bin/bash
set -euo pipefail

printf 'System Report\n'
printf 'User: %s\n' "$(whoami)"
printf 'Host: %s\n' "$(hostname)"
printf 'Date and time: %s\n' "$(date '+%Y-%m-%d %H:%M:%S %Z')"
printf 'Uptime: %s\n' "$(uptime -p)"
printf 'Root disk used: %s\n' "$(df -h / | awk 'NR == 2 {print $5}')"
printf 'Logged-in sessions: %s\n' "$(who | wc -l | tr -d ' ')"
