#!/bin/bash
set -euo pipefail

read -r -p 'Enter marks (0-100): ' marks
if [[ ! $marks =~ ^[0-9]+$ ]] || (( marks > 100 )); then
  printf 'Marks must be an integer from 0 to 100.\n' >&2
  exit 1
fi
if (( marks >= 90 )); then
  printf 'Grade A\n'
elif (( marks >= 75 )); then
  printf 'Grade B\n'
elif (( marks >= 50 )); then
  printf 'Grade C\n'
else
  printf 'Fail\n'
fi
