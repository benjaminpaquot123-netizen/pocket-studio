#!/usr/bin/env bash
# The FIRST LAUNCH on a running emulator (LOT-ULTRA-P0-B-4; what FirstLaunchTest cannot play under Robolectric,
# docs/lots/ULTRA-P0-B.md « Restes »). scripts/audit-emulator.sh checks the release build after a clean install with
# every permission granted; this one plays what a person meets the first time:
#   1. install over the previous APK (--previous): the old one installed and started, then the new one with
#      install -r, never uninstalled between; the app must start and keep its first install time;
#   2. notifications: installed without -g and never granted here, so the app's own question is what shows;
#      the permission's state and the screen in front are written down, with a screenshot;
#   3. battery saving: whether the app is exempted (dumpsys deviceidle whitelist) and its background state (appops);
#   4. the first model download: the log lines of the app about models (download, failure) after a minute open;
#   5. Android backup: bmgr backupnow of the app must end in Success;
#   6. any crash or ANR of the app in the log fails the run.
# Everything lands in OUT (default app/build/first-launch/): summary.txt, screens/, logcat.txt.
#
#   scripts/bench/audit-emulator.sh APK [--previous OLD_APK] [--out DIR]
# Environment: SETTLE (seconds to wait after each step, default 3; 0 in the test).
set -uo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
APK="${1:-}"
[ -n "$APK" ] && [ -f "$APK" ] || { echo "usage: $0 APK [--previous OLD_APK] [--out DIR]" >&2; exit 2; }
shift
PREV=""
OUT="$ROOT/app/build/first-launch"
while [ $# -gt 0 ]; do
    [ $# -ge 2 ] || { echo "$1: a value is missing" >&2; exit 2; }
    case "$1" in
        --previous) PREV="$2"; shift 2 ;;
        --out) OUT="$2"; shift 2 ;;
        *) echo "unknown option $1" >&2; exit 2 ;;
    esac
done
[ -z "$PREV" ] || [ -f "$PREV" ] || { echo "no such APK: $PREV" >&2; exit 2; }
SETTLE="${SETTLE:-3}"
PKG=com.pocketstudio
ACT="$PKG/com.pocketstudio.app.MainActivity"
mkdir -p "$OUT/screens"
FAIL=0
note() { echo "$*" | tee -a "$OUT/summary.txt"; }
fail() { note "FAIL: $*"; FAIL=1; }
shot() { adb exec-out screencap -p > "$OUT/screens/$1.png" 2> /dev/null || true; }
settle() { adb shell input keyevent KEYCODE_WAKEUP > /dev/null 2>&1 || true; sleep "${1:-$SETTLE}"; }
start() { adb shell am start -W -n "$ACT" 2> /dev/null | tr -d '\r' | grep "Status: ok" > /dev/null; }
first_install() { adb shell dumpsys package "$PKG" 2> /dev/null | tr -d '\r' | sed -n 's/.*firstInstallTime=//p' | head -1; }

: > "$OUT/summary.txt"
adb logcat -c 2> /dev/null || true
adb uninstall "$PKG" > /dev/null 2>&1 || true

# 1. Install over the previous APK (never with -g: the permissions stay the app's own questions).
if [ -n "$PREV" ]; then
    adb install "$PREV" > "$OUT/install-previous.txt" 2>&1 && grep -q Success "$OUT/install-previous.txt" \
        || fail "installation de l'APK précédente ($(basename "$PREV"))"
    start || fail "l'APK précédente ne démarre pas"
    settle; shot 01-previous
    before="$(first_install)"
    adb shell am force-stop "$PKG" > /dev/null 2>&1 || true
fi
adb install -r "$APK" > "$OUT/install.txt" 2>&1 && grep -q Success "$OUT/install.txt" \
    || fail "installation de $(basename "$APK")$([ -n "$PREV" ] && echo " par-dessus la précédente")"
if [ -n "$PREV" ]; then
    after="$(first_install)"
    if [ -z "$before" ] || [ -z "$after" ]; then note "installation par-dessus : première installation illisible (dumpsys)"
    elif [ "$before" != "$after" ]; then fail "installation par-dessus : la première installation a changé ($before → $after), les données sont perdues"; fi
    note "installation par-dessus l'APK précédente : faite (première installation $after)"
else
    note "installation par-dessus : non jouée (pas d'--previous), installation neuve seulement"
fi
start || fail "l'appli ne démarre pas après l'installation"
settle; shot 02-first-screen

# 2. Notifications: the app asks itself (Android 13+).
notif="$(adb shell dumpsys package "$PKG" 2> /dev/null | tr -d '\r' | grep -m1 'POST_NOTIFICATIONS' | sed 's/^ *//')"
focus="$(adb shell dumpsys window 2> /dev/null | tr -d '\r' | grep -m1 'mCurrentFocus' | sed 's/^ *//')"
note "notifications : ${notif:-permission non déclarée} ; écran devant : ${focus:-?}"
case "$focus" in *permissioncontroller*) note "notifications : la question d'Android est à l'écran (capture 02)" ;; esac

# 3. Battery saving.
idle="$(adb shell dumpsys deviceidle whitelist 2> /dev/null | tr -d '\r' | grep -c ",$PKG,")"
bg="$(adb shell cmd appops get "$PKG" RUN_ANY_IN_BACKGROUND 2> /dev/null | tr -d '\r' | head -1)"
note "batterie : $([ "${idle:-0}" -gt 0 ] && echo "exemptée de l'économie" || echo "non exemptée (réglage d'Android par défaut)") ; arrière-plan : ${bg:-par défaut}"

# 4. The first model download: what the app logs about models while it stays open.
settle "$((SETTLE * 20))"; shot 03-after-a-minute
adb logcat -d -v time > "$OUT/logcat.txt" 2> /dev/null || true
models="$(grep -i "pocketstudio" "$OUT/logcat.txt" | grep -ic "model")"
note "premier modèle : ${models:-0} ligne(s) du journal sur les modèles (logcat.txt)"
grep -i "pocketstudio" "$OUT/logcat.txt" | grep -i "model" | grep -iE "fail|error|échec" | head -3 | while read -r l; do note "  modèle, erreur : $l"; done

# 5. Android backup.
adb shell bmgr enable true > /dev/null 2>&1 || true
adb shell bmgr backupnow "$PKG" > "$OUT/bmgr.txt" 2>&1 || true
if grep -q "result: Success" "$OUT/bmgr.txt"; then note "bmgr : sauvegarde Android réussie"; else fail "bmgr : sauvegarde Android ($(tr -d '\r' < "$OUT/bmgr.txt" | tail -1))"; fi

# 6. A crash or an ANR of the app fails the run.
adb logcat -d -v time > "$OUT/logcat.txt" 2> /dev/null || true
if grep -A1 "FATAL EXCEPTION" "$OUT/logcat.txt" | grep "Process: $PKG" > /dev/null; then fail "plantage de l'appli (logcat.txt)"; fi
if grep -q "ANR in $PKG" "$OUT/logcat.txt"; then fail "ANR de l'appli (logcat.txt)"; fi
[ "$FAIL" = 0 ] && note "premier lancement : OK" || note "premier lancement : FAIL"
exit "$FAIL"
