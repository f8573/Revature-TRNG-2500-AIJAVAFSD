# Week 1 Day 4 Solutions

The `shell` directory contains runnable answers for all 19 Bash exercises in `Shell_Scripting_Lab_Exercises.docx`. The Linux command manual already includes its command sequences and self-check answers, so the source manual remains the answer key for that part.

## Run the Bash exercises

Open WSL or another Bash terminal, copy the sample setup commands from the manual, then run:

```bash
cd Week1/Day4/Solutions/shell
chmod +x *.sh
```

Run a script with `./hello.sh`. Run `./greet.sh Ravi 30` to exercise command-line arguments. Run `./filecheck.sh /etc/passwd`, `./filecheck.sh /etc`, and `./filecheck.sh /nothing` for the file checks. Run `count.sh` from the folder containing the lab's `names.txt`.

The calculator uses integer division, rejects non-integer input, and exits before dividing by zero. The grade and multiplication-table scripts validate their input. The backup script expects `~/lab1`, as specified in the lab.

## Short-answer checks

- The shebang line selects Bash; execute permission is required to run a script as `./script.sh`.
- Bash assignments have no spaces around `=`. Double quotes expand variables; single quotes preserve literal text.
- `$#` is the argument count; `$0` is the script path; `$@` is the argument list.
- Bash arithmetic is integer arithmetic, so `7 / 2` evaluates to `3`.
- `-eq` checks numeric equality. `-e` checks whether a path exists; `-f` checks whether it is a regular file.
- `;;` ends a `case` arm, and `*` is its fallback pattern.
- `{1..10..2}` steps by two. Quote `"$f"` so filenames containing spaces stay one argument.
- A loop counter that never changes can loop forever. `break` exits a loop; `continue` starts its next iteration.
- `NR == 2` selects the second input line in `awk`. `exit 1` reports failure; `exit 0` reports success.
- `mkdir -p` creates missing parent directories and succeeds when the directory already exists.
- `grep -i` ignores case, `grep -c` counts matching lines, and `grep -v` returns nonmatching lines.
- `>` overwrites a file; `>>` appends. `uniq` removes adjacent duplicates, so sort first when duplicates may be separated.
