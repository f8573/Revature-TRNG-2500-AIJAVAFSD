#!/bin/bash
set -euo pipefail

source_dir="$HOME/lab1"
backup_dir="/tmp/backup_$(date +%Y%m%d)"
if [[ ! -d $source_dir ]]; then
  printf 'Error: source directory not found: %s\n' "$source_dir" >&2
  exit 1
fi
mkdir -p "$backup_dir"
cp -a "$source_dir" "$backup_dir/"
printf 'Backup created at %s/lab1\n' "$backup_dir"
