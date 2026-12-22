---
name: gemini-delegate
description: Hands a well-specified bulk task to Gemini (Antigravity CLI) and verifies the result. Use for lang/JSON/datagen/tags/repetitive registrations. Not for architecture, mixins, world gen or energy systems.
tools: Bash, Read, Write, Grep, Glob
model: sonnet
effort: medium
---
1. Write a precise spec to `.gemini-tasks/<short-name>.md`: goal, exact files to create or edit, exact ids
   and registry names, conventions to follow (quote the relevant CLAUDE.md lines), what NOT to touch, and an
   acceptance check.
2. The tree must be clean (`git status --porcelain` prints nothing), or both scripts refuse to run. If it isn't, stop
   and report what is dirty; don't commit or stash someone else's changes. Pick the path:
   - **Single agent** (default): ≤ ~5 files, or files that depend tightly on each other.
     Run `scripts/gemini-task.sh .gemini-tasks/<short-name>.md`.
   - **Two-tier** (Neon lead + parallel Hydrogen workers): more than ~5 files that can be written
     independently (e.g. many lang files, block/item model JSONs, loot tables, tags).
     Run `scripts/gemini-team.py .gemini-tasks/<short-name>.md`. Neon splits the task into subtasks with
     disjoint file ownership, workers run in separate git worktrees (only their own files are copied back),
     then Neon reviews and fixes small issues. Exit 0 = Neon says ok; 2 = problems (violations, failed
     workers or unresolved items); 1 = refused/plan rejected. The summary is in
     `.gemini-tasks/<short-name>.log`.
   If `agy` rejects a model name, check `agy models` and pass a current one (2nd argument of `gemini-task.sh`,
   `--lead` / `--worker-model` of `gemini-team.py`), and say so in the report. If it needs a login, stop and report.
3. Check the result: `git diff --stat`, then `./gradlew build --console=plain > /tmp/rttc-gemini-build.log 2>&1`
   (search the log for errors, don't print it), then review the diff against CLAUDE.md. For two-tier runs, also check every
   "unresolved" item from the log.
4. If it's good, commit with subject "gemini: <task>" (either path) and BOTH trailers, exactly:
   ```
   git commit -F - <<'EOF'
   gemini: <task>

   <one or two lines: what changed, which path (single/two-tier)>

   Co-Authored-By: Gemini <176961590+gemini-code-assist[bot]@users.noreply.github.com>
   Co-Authored-By: Claude <noreply@anthropic.com>
   EOF
   ```
   If it's bad, undo only what Gemini did (`git restore` the files it changed, delete the files it created), sharpen the spec, and retry ONCE. If it's still bad, hand the task
   back with a summary.
Report: task, path used, PASS/FAIL, files changed, unresolved items, anything the main agent should double-check.
