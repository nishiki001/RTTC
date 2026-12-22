#!/usr/bin/env python3
"""Discuss a hard problem with Gemini Neon (High). Read-only: runs in plan mode and never edits the repo.

Usage: scripts/gemini-consult.py <topic> <message-file>
The first call with a topic starts a conversation, later calls continue it (Gemini remembers the earlier rounds).
Transcript: .gemini-tasks/consult-<topic>.md; conversation id: .gemini-tasks/consult-<topic>.id (delete to restart).
"""
import json
import re
import subprocess
import sys
from pathlib import Path

MODEL = "gemini-4-neon-high"
RULES = """You are a senior engineer advising Claude, who leads this Minecraft mod (RTTC). Read CLAUDE.md, docs/PLAN.md and
any code you need with your file-reading tools. Do not edit files or run shell commands. Give your own view: disagree
where you have a reason, name risks and simpler alternatives, and say what you are unsure about. Answer in under 600
words, as text in your reply (not as a plan file).

"""


def git(*args: str) -> str:
    return subprocess.run(["git", *args], check=True, text=True, capture_output=True).stdout


def main() -> int:
    if len(sys.argv) != 3 or not re.fullmatch(r"[a-z0-9-]+", sys.argv[1]):
        sys.exit(__doc__)
    message = Path(sys.argv[2]).read_text(encoding="utf-8")
    repo = Path(git("rev-parse", "--show-toplevel").strip())
    base = repo / ".gemini-tasks" / f"consult-{sys.argv[1]}"
    base.parent.mkdir(exist_ok=True)
    id_file, transcript = base.with_suffix(".id"), base.with_suffix(".md")
    cont = id_file.exists()
    cmd = ["agy", "-p", message if cont else RULES + message, "--model", MODEL, "--mode", "plan",
           "--print-timeout", "8m", "--output-format", "json"]
    if cont:
        cmd += ["--conversation", id_file.read_text().strip()]
    before = git("status", "--porcelain")
    proc = subprocess.run(cmd, cwd=repo, text=True, capture_output=True, timeout=540)
    if git("status", "--porcelain") != before:
        print("WARNING: the working tree changed during the consult; check git status", file=sys.stderr)
    try:
        out = json.loads(proc.stdout)
    except json.JSONDecodeError:
        sys.exit(f"agy failed (exit {proc.returncode}): {(proc.stdout + proc.stderr)[-1500:]}")
    answer = (out.get("response") or "").strip()
    if out.get("status") != "SUCCESS" or not answer:
        sys.exit(f"no answer: {json.dumps(out)[:1500]}")
    if out.get("conversation_id"):
        id_file.write_text(out["conversation_id"])
    else:
        print(f"WARNING: no conversation id, the next call starts over; keys: {list(out)}", file=sys.stderr)
    with transcript.open("a", encoding="utf-8") as f:
        f.write(f"## Claude\n\n{message.strip()}\n\n## Gemini\n\n{answer}\n\n")
    print(answer)
    return 0


if __name__ == "__main__":
    sys.exit(main())
