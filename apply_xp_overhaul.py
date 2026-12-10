#!/usr/bin/env python3
"""Apply Windows XP overhaul patches and remove non-XP assets."""
import os
import subprocess
import sys


def run(cmd):
    print("Running:", " ".join(cmd), flush=True)
    subprocess.run(cmd, check=True)


def main():
    for patch in ("xp_part1.patch", "xp_part2.patch"):
        if os.path.exists(patch):
            run(["git", "apply", "--ignore-whitespace", "--whitespace=nowarn", patch])
            os.remove(patch)
    if os.path.exists("scripts/cleanup_non_xp.py"):
        run([sys.executable, "scripts/cleanup_non_xp.py"])
    if os.path.exists("apply_xp_overhaul.py"):
        os.remove("apply_xp_overhaul.py")
    print("XP overhaul applied successfully.", flush=True)


if __name__ == "__main__":
    main()
