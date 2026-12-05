# Agent instructions

## Git worktrees

- Create linked Git worktrees under `worktree/` inside the primary repository checkout, not beside the repository or inside another linked worktree.
- Run `mkdir -p worktree` from the primary checkout if needed, then use a short task name for the worktree directory. For example: `git worktree add -b feature/example worktree/example main`.
- Keep `worktree/` ignored in `.gitignore`. Commit changes from the appropriate worktree, not the worktree directory itself.
