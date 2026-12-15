#!/bin/bash
set -euo pipefail

name="Ashu"
age=25
course="Linux"
readonly PI=3.14
today=$(date +%F)

printf 'Name   : %s\nAge    : %s\nCourse : %sEssentials\nDate   : %s\nHome   : %s\n' \
  "$name" "$age" "$course" "$today" "$HOME"
