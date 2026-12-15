# Git and GitHub Intermediate Lab Solution

The `src` and `docs` folders in the sibling `work/gitdemo` practice repository show the final project after the requested modifications, rename, and deletion. Its feature pull request was merged into the user's fork; the final project-status conflict was resolved locally. These steps did not change the Revature repository.

## Tasks 1–6: create and push the feature branch

```bash
git clone https://github.com/fortrainees2020/gitdemo.git
cd gitdemo
git branch --show-current
git remote -v
git log --oneline -5
git status --short --branch
git switch -c feature/employee-management
```

Create the initial `Employee.java`, `Department.java`, `Manager.java`, `EmployeeService.java`, and `docs/requirements.md` from the lab prompt. Stage and commit them, then make the requested two-file update and commit it separately:

```bash
git add src/Employee.java src/Department.java src/Manager.java src/EmployeeService.java docs/requirements.md
git commit -m "Add employee management starter files"
git add src/Employee.java src/EmployeeService.java
git commit -m "Add employee phone and delete operation"
git mv src/Manager.java src/TeamManager.java
git rm src/Department.java
git status --short
git commit -m "Rename manager and remove department class"
git push -u origin feature/employee-management
```

The practice branch was pushed to the user's fork at `https://github.com/f8573/gitdemo`. The training repository remains the upstream remote.

## Tasks 7–9: synchronize and merge the feature

On GitHub, update `README.md` on `main` with the lab's TechNova content and commit that change. Then synchronize locally:

```bash
git switch main
git pull --ff-only origin main
git switch feature/employee-management
git merge main
git push
```

Open a pull request from `feature/employee-management` to `main`, review the changed files, merge it, and update local `main`:

```bash
git switch main
git pull --ff-only origin main
git log --oneline --graph --all
```

## Task 10: reproduce and resolve the conflict

Start from the updated `main` and ensure `README.md` has a single baseline line such as `Project Status: Development`. Commit that baseline if the README has no status line. Create both edits from that same base:

```bash
git switch -c feature/project-status
# Change the status line to: Project Status: Development Completed
git add README.md
git commit -m "Set development status"
git switch main
# Change the same line to: Project Status: Testing In Progress
git add README.md
git commit -m "Set testing status"
git merge feature/project-status
```

The merge should stop with a conflict. Replace the conflict block with this exact line, then finish the merge:

```text
Project Status: Testing In Progress - Development Completed
```

```bash
git add README.md
git commit -m "Resolve project status conflict"
git status --short --branch
git log --oneline --graph --all
```

## Challenge answers

1. Unstage without discarding: `git restore --staged <file>`.
2. Discard an unstaged edit: `git restore <file>`.
3. Compare commits: `git diff <commit1> <commit2>`.
4. Delete a remote branch: `git push origin --delete <branch>`.
5. Create and push a tag: `git tag v1.0` then `git push origin v1.0`.
6. Revert a published commit safely: `git revert <commit>`.
7. `git fetch` downloads remote history without integrating it; `git pull` fetches and then integrates it.
8. If someone updates the branch first, a later push may be rejected as non-fast-forward; fetch/pull and reconcile before pushing again.

## Evidence to capture manually

The assignment's remote branch and merged pull request are complete. Capture the local branch list, the feature branch page, the merged pull request, the conflicted README markers before resolving them, and `git log --oneline --graph --all` for screenshot evidence. The conflict exercise is local by design; the resolved status line is `Project Status: Testing In Progress - Development Completed`.
