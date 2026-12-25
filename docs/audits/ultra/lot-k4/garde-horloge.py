#!/usr/bin/env python3
"""Lot K4 guard: no host test judges a duration read on a clock.

Within each function of engine/host-tests, a name is « timed » when it is assigned from a clock
read (threadSeconds(), steady_clock::now(), cpuSeconds(), the engine's cpuLoad() or
takeWorstBlock(), moteur17's worstCaseLive()) or from another timed name. A plain CHECK(...) on a
timed name fails this guard, as do CHECK_TIMING and machineOverloaded (a bound waived when the
machine is busy). Allowed: CHECK_COST / CHECK_COUNTED (engine_tests.cpp: judged on the counted
work by cost_count, printed only in the normal build) and printf.
Usage: garde-horloge.py [engine/host-tests]   (exit 1 and the offending lines when any)
"""
import pathlib
import re
import sys

root = pathlib.Path(sys.argv[1] if len(sys.argv) > 1 else "engine/host-tests")
CLOCK = re.compile(r"threadSeconds\(\)|steady_clock::now\(\)|cpuSeconds\(\)|\bengine\w*(?:\.|->)(?:cpuLoad|takeWorstBlock)\(\)|worstCaseLive\(")
ASSIGN = re.compile(r"(?:^|[\s,(])([A-Za-z_]\w*)(?:\[[^\]]*\])?\s*=(?!=)\s*(.*)")
FUNC = re.compile(r"^(?:static\s+)?(?:inline\s+)?[\w:<>,\s\*&]+\s+[\w:]+\([^;]*\)\s*(?:const\s*)?\{\s*$")
BANNED = re.compile(r"\bCHECK_TIMING\b|\bmachineOverloaded\b|\bgetloadavg\b")
LAMBDA = re.compile(r"\bauto\s+([A-Za-z_]\w*)\s*=\s*\[")
PLAIN_CHECK = re.compile(r"\bCHECK\((.*)")

bad = []
for path in sorted(list(root.glob("*.cpp")) + list(root.glob("*.inc")) + list(root.glob("*.h"))):
    lines = path.read_text(errors="replace").splitlines()
    # Split into functions (a new top-level-looking definition starts a new scope).
    scopes, cur = [], []
    for i, line in enumerate(lines):
        if FUNC.match(line) and not line.startswith(" " * 8):
            scopes.append(cur)
            cur = []
        cur.append((i + 1, line))
    scopes.append(cur)
    for scope in scopes:
        timed = set()
        changed = True
        while changed:
            changed = False
            lam = None
            for _, line in scope:
                code = line.split("//")[0]
                lm = LAMBDA.search(code)
                if lm:
                    lam = lm.group(1)
                if lam and lam not in timed and re.search(r"\breturn\b", code) and CLOCK.search(code):
                    timed.add(lam)  # a lambda returning a clock reading: its calls are timed
                    changed = True
                for m in ASSIGN.finditer(code):
                    name, rhs = m.group(1), re.split(r",\s*[A-Za-z_]\w*\s*=(?!=)", m.group(2))[0]
                    if name in timed:
                        continue
                    if CLOCK.search(rhs) or any(re.search(r"(?<![.\w])%s\b" % re.escape(t), rhs) for t in timed):
                        timed.add(name)
                        changed = True
        for n, line in scope:
            code = line.split("//")[0]
            if BANNED.search(code) and "#define" not in code:
                bad.append(f"{path}:{n}: {line.strip()}")
                continue
            m = PLAIN_CHECK.search(code)
            if m and any(re.search(r"(?<![.\w])%s\b" % re.escape(t), m.group(1)) for t in timed):
                bad.append(f"{path}:{n}: {line.strip()}")
    # (CHECK_COST / CHECK_COUNTED do not match « CHECK( ».)

if bad:
    print("Duration read on a clock and judged (lot K4: count the work, or print it):")
    print("\n".join(bad))
    sys.exit(1)
print("garde-horloge: no host test judges a clock reading")
