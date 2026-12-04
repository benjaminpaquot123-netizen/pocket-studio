#!/usr/bin/env python3
"""scripts/bench/audit-emulator.sh (LOT-ULTRA-P0-B-4: the first launch on an emulator) against a fake adb:
the previous APK installed then the new one over it (never uninstalled between), the notification permission
never granted ahead of the app's own question, the battery and backup (bmgr) steps run, and a crash of the app
in the log fails the run.
    python3 -I scripts/bench/test_audit_emulator.py
"""
import os
import stat
import subprocess
import sys
import tempfile

HERE = os.path.dirname(os.path.abspath(__file__))
SCRIPT = os.path.join(HERE, "audit-emulator.sh")

FAKE_ADB = r'''#!/usr/bin/env bash
echo "$*" >> "$FAKE_LOG"
case "$*" in
  "logcat -d"*) cat "$FAKE_LOGCAT" 2>/dev/null ;;
  *"am start -W"*) printf 'Status: ok\nTotalTime: 900\n' ;;
  *"dumpsys package com.pocketstudio"*) t=2026-01-01; [ -n "$FAKE_WIPE" ] && grep -q "install -r" "$FAKE_LOG" && t=2026-03-03
    printf "firstInstallTime=$t 10:00:00\nlastUpdateTime=2026-01-02 10:00:00\nandroid.permission.POST_NOTIFICATIONS: granted=false\n" ;;
  *"dumpsys deviceidle whitelist"*) printf 'system-excidle,com.android.shell,1000\n' ;;
  *"bmgr backupnow"*) printf 'Package com.pocketstudio with result: Success\nBackup finished with result: Success\n' ;;
  *"dumpsys window"*) printf 'mCurrentFocus=Window{1 u0 com.pocketstudio/com.pocketstudio.app.MainActivity}\n' ;;
  "exec-out"*) printf 'PNG' ;;
  *"install"*) echo Success ;;
esac
exit 0
'''


def run(tmp, crash, wipe=False):
    bindir = os.path.join(tmp, "bin")
    os.makedirs(bindir, exist_ok=True)
    adb = os.path.join(bindir, "adb")
    with open(adb, "w") as f:
        f.write(FAKE_ADB)
    os.chmod(adb, os.stat(adb).st_mode | stat.S_IEXEC)
    for name in ("new.apk", "old.apk"):
        with open(os.path.join(tmp, name), "wb") as f:
            f.write(b"PK\x03\x04 not a real apk")
    log, logcat, out = os.path.join(tmp, "adb.log"), os.path.join(tmp, "logcat.txt"), os.path.join(tmp, "out")
    with open(logcat, "w") as f:
        f.write("12-04 10:00:00.000 E/AndroidRuntime( 123): FATAL EXCEPTION: main\n"
                "12-04 10:00:00.000 E/AndroidRuntime( 123): Process: com.pocketstudio, PID: 123\n" if crash else "")
    env = dict(os.environ, PATH=bindir + os.pathsep + os.environ["PATH"], FAKE_LOG=log, FAKE_LOGCAT=logcat, SETTLE="0", FAKE_WIPE="1" if wipe else "")
    p = subprocess.run(["bash", SCRIPT, os.path.join(tmp, "new.apk"), "--previous", os.path.join(tmp, "old.apk"), "--out", out],
                       capture_output=True, text=True, env=env, timeout=120)
    calls = open(log).read().splitlines() if os.path.exists(log) else []
    summary = open(os.path.join(out, "summary.txt")).read() if os.path.exists(os.path.join(out, "summary.txt")) else ""
    return p, calls, summary


def main():
    failures = []
    if not os.path.exists(SCRIPT):
        print("test_audit_emulator: FAILED\n  scripts/bench/audit-emulator.sh does not exist")
        return 1
    with tempfile.TemporaryDirectory() as tmp:
        p, calls, summary = run(tmp, crash=False)
        if p.returncode != 0:
            failures.append(f"a clean first launch failed ({p.returncode}): {p.stdout[-400:]} {p.stderr[-400:]}")
        installs = [i for i, c in enumerate(calls) if " install" in " " + c or c.startswith("install")]
        olds = [i for i in installs if "old.apk" in calls[i]]
        news = [i for i in installs if "new.apk" in calls[i] and "-r" in calls[i].split()]
        if not olds or not news or news[-1] < olds[0]:
            failures.append(f"the previous APK, then the new one over it (install -r): {[calls[i] for i in installs]}")
        elif any("uninstall" in c for c in calls[olds[0]:news[-1]]):
            failures.append("the app was uninstalled between the previous APK and the new one")
        if any("-g" in c.split() for c in calls if "install" in c):
            failures.append("permissions granted at install (-g): the notification question is never seen")
        if any("grant" in c and "POST_NOTIFICATIONS" in c for c in calls):
            failures.append("POST_NOTIFICATIONS granted ahead of the app's own question")
        if not any("bmgr backupnow" in c for c in calls):
            failures.append(f"no bmgr backupnow: {calls}")
        if not any("deviceidle" in c for c in calls):
            failures.append("the battery saving state (deviceidle whitelist) never read")
        for word in ("par-dessus", "notifications", "batterie", "bmgr", "modèle"):
            if word not in summary:
                failures.append(f"summary.txt says nothing of « {word} »: {summary!r}")
    with tempfile.TemporaryDirectory() as tmp:
        p, _, summary = run(tmp, crash=True)
        if p.returncode == 0 or "FAIL" not in summary:
            failures.append(f"a crash of the app in the log did not fail the run ({p.returncode}): {summary!r}")
    with tempfile.TemporaryDirectory() as tmp:
        p, _, summary = run(tmp, crash=False, wipe=True)
        if p.returncode == 0 or "perdues" not in summary:
            failures.append(f"data lost by the install over (first install time changed) did not fail the run: {summary!r}")
    with tempfile.TemporaryDirectory() as tmp:
        p = subprocess.run(["bash", SCRIPT, __file__, "--out"], capture_output=True, text=True)
        if p.returncode != 2:
            failures.append(f"« --out » with no value: exit {p.returncode}, not the usage error 2")
    if failures:
        print("test_audit_emulator: FAILED\n  " + "\n  ".join(failures))
        return 1
    print("test_audit_emulator: OK (install over the previous APK, notifications asked by the app, battery, bmgr, crash fails)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
