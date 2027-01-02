#!/usr/bin/env python3
"""The tester's finger on the « testeur humain » bench (scripts/human-tester.sh).

    human-act.py <seat folder> regarde                  the screen as it is now, as text
    human-act.py <seat folder> regarde image            its image (with a grid), counted half a gesture
    human-act.py <seat folder> touche X Y               a tap at (X, Y), the screen's pixels
    human-act.py <seat folder> appui-long X Y           a long press
    human-act.py <seat folder> tape X Y N MS            N touches at (X, Y), one every MS ms (a rhythm: the challenges)
    human-act.py <seat folder> tape X Y N tempo         the same at the open challenge's pulse (its sound line says ~N BPM); a hand, ±30 ms
    human-act.py <seat folder> glisse X1 Y1 X2 Y2       a swipe (scroll, slider)
    human-act.py <seat folder> ecris TEXTE              typing in the field that has the focus
    human-act.py <seat folder> retour                   the phone's back gesture
    human-act.py <seat folder> attends SECONDES         time goes by (an example plays, a ring fades)
    human-act.py <seat folder> fin                      the end of the test

Prints the next screen as text (screen-N.txt: what TalkBack reads, each line with its middle « @ x,y »)
and what is heard. The image is asked with « regarde image »: allowed at the first screen of a new
route, or one image for 5 gestures (Audit ultra §3.1); with lit=non (texts unreadable) always; the last screen's
once the seat has ended (« fin »).
When the bench ends the seat (budget, nothing changes, the end), says why (fin.txt). At the seat's end, whoever ends it,
writes its mesures.json (scripts/bench/seat-metrics.py) and says its verdict, for the report.
"""
import json
import os
import re
import subprocess
import sys
import time

from PIL import Image, ImageDraw


def turn(seat):
    try:
        with open(os.path.join(seat, "turn")) as f:
            return int(f.read().strip())
    except (OSError, ValueError):
        return 0


def ended(seat):
    p = os.path.join(seat, "fin.txt")
    if os.path.isfile(p):
        with open(p) as f:
            return f.read().strip()
    return None


def bench_running(seat):
    """Round 6, lot banc7 (point 8): scripts/human-tester.sh runs for this seat's lot (its marker names a live process)."""
    marker = os.path.join(os.path.dirname(os.path.abspath(seat.rstrip("/"))), ".banc-en-cours")
    try:
        with open(marker) as f:
            pid = int(f.read().strip())
        os.kill(pid, 0)
        return True
    except (OSError, ValueError):
        return False


def wait_beyond(seat, n, seconds, what):
    end = time.time() + seconds
    while turn(seat) <= n:
        why = ended(seat)
        if why is not None and turn(seat) <= n:
            print(f"Fin du siège : {why}.")
            seat_over(seat)
            sys.exit(0)
        if time.time() > end:
            print(what)
            sys.exit(1)
        time.sleep(0.2)
    return turn(seat)


def gridded(seat, n):
    src = os.path.join(seat, f"screen-{n}.png")
    out = os.path.join(seat, f"screen-{n}-grille.png")
    img = Image.open(src).convert("RGBA")
    layer = Image.new("RGBA", img.size, (0, 0, 0, 0))
    d = ImageDraw.Draw(layer)
    w, h = img.size
    for x in range(100, w, 100):
        d.line([(x, 0), (x, h)], fill=(255, 0, 255, 38), width=1)
        d.rectangle([x - 14, 0, x + 14, 11], fill=(0, 0, 0, 170))
        d.text((x - 11, 0), str(x), fill=(255, 120, 255, 255))
    for y in range(100, h, 100):
        d.line([(0, y), (w, y)], fill=(255, 0, 255, 38), width=1)
        d.rectangle([0, y - 6, 30, 6 + y], fill=(0, 0, 0, 170))
        d.text((2, y - 6), str(y), fill=(255, 120, 255, 255))
    Image.alpha_composite(img, layer).convert("RGB").save(out)
    return out, (w, h)


def read(path, default=""):
    try:
        with open(path) as f:
            return f.read()
    except OSError:
        return default


def options(seat):
    out = {}
    for line in read(os.path.join(seat, "start.txt")).splitlines():
        if "=" in line:
            k, v = line.split("=", 1)
            out[k.strip()] = v.strip()
    return out


def gestures(seat):
    """The gestures played so far (« attends » is not one)."""
    n = 0
    k = 1
    while os.path.isfile(os.path.join(seat, f"cmd-{k}.txt")):
        if not read(os.path.join(seat, f"cmd-{k}.txt")).strip().startswith(("attends", "fin")):
            n += 1
        k += 1
    return n


def image_allowed(seat, n):
    """One image for 5 gestures, the first screen of a new route always, lit=non always."""
    if options(seat).get("lit", "").lower() == "non":
        return True, ""
    looked = [l.strip() for l in read(os.path.join(seat, "images.txt")).splitlines() if l.strip()]
    if str(n) in looked:
        return True, ""
    if "nouvelle=1" in read(os.path.join(seat, f"meta-{n}.txt")):
        return True, ""
    if len(looked) < 1 + gestures(seat) // 5:
        return True, ""
    # Tour 7, control tuto2 (seat e): a seat ending on « attends » (no gesture) never earned the image of the screen it
    # reached. The last screen's image is given once the seat ends (« fin » played, or the bench ended it).
    if ended(seat) is not None or read(os.path.join(seat, f"cmd-{n}.txt")).strip().startswith("fin"):
        return True, ""
    return False, (f"Plafond d'images atteint ({len(looked)} pour {gestures(seat)} gestes : une pour 5) : lis l'écran en texte. "
                   "L'image du dernier écran reste permise après « fin ».")


RECORD = "gestes-human-act.tsv"


def calling_shell():
    """The shell call this gesture was typed in, « pid:start », when its command line itself names human-act.py or a script
    file: two gestures with the same one were played in one call. Otherwise this very process: a shell becomes its last
    command (« a; b »), which then keeps the « pid:start » its earlier gestures saw. "" without /proc: never told then."""
    shell = process(os.getppid())
    return shell if shell else process(os.getpid(), own=True)


def process(pid, own=False):
    try:
        with open(f"/proc/{pid}/cmdline", encoding="utf-8", errors="replace") as f:
            argv = f.read().rstrip("\0").split("\0")
        with open(f"/proc/{pid}/stat", encoding="utf-8", errors="replace") as f:
            began = f.read().rsplit(")", 1)[1].split()[19]
    except (OSError, IndexError):
        return ""
    if own:
        return f"{pid}:{began}"
    if os.path.basename(argv[0]).lstrip("-") not in ("bash", "sh", "dash", "zsh"):
        return ""
    script_file = len(argv) > 1 and not argv[1].startswith("-") and os.path.isfile(argv[1])
    if not script_file and not any("human-act.py" in a for a in argv[1:]):
        return ""
    return f"{pid}:{began}"


def record_command(seat, n, cmd):
    """T12-47: each command written here is noted (number, text, call), so that the seat exit
    (scripts/bench/sortie-de-siege.py) tells a cmd-N.txt that came from anything else."""
    with open(os.path.join(seat, RECORD), "a", encoding="utf-8") as f:
        f.write(f"{n}\t{' '.join(cmd.split())}\t{calling_shell()}\n")


def show_text(seat, n):
    print(f"Siège {seat_label(seat)} · écran {n}")
    print(read(os.path.join(seat, f"screen-{n}.txt"), f"Écran {n} : pas de texte.").rstrip())
    print(read(os.path.join(seat, f"sound-{n}.txt")).strip())


SEAT_PATH = re.compile(r"/(lot[A-Z][^/]*)/([a-f])/?$")
# Lot « constate » (PLAN-REPARATIONS-CONSTATEES.md § 4.3): a control seat, docs/audits/ultra/sieges/<tour>/controle/<id>/<a-f>/
# (round 6's B a was refused here, played in a lot of its own and copied by hand).
CONTROL_PATH = re.compile(r"/(controle/[A-Za-z0-9][A-Za-z0-9_.-]*)/([a-f])/?$")


def seat_label(seat):
    """Banc fiable 1.3: « lotE/c » for a seat folder …/lotE/c, « controle/Ba/a » for a control seat …/controle/Ba/a,
    None for any other path (refused: round 5's E a → E c contamination came from a shared script driving another
    seat's folder without anything showing it)."""
    path = os.path.abspath(seat)
    m = SEAT_PATH.search(path) or CONTROL_PATH.search(path)
    if not m or not os.path.isfile(os.path.join(seat, "start.txt")):
        return None
    return f"{m.group(1)}/{m.group(2)}"


def report_reminder(seat):
    """Method v3 (AUDIT-ULTRA §13.4): the two lines the bench wrote on top of the seat's report when it started
    (scripts/bench/sortie-de-siege.py), said again when the seat ends."""
    head = [l for l in read(os.path.join(seat, "rapport.md")).splitlines()[:8] if l.startswith(("code testé :", "joué par :"))]
    if head:
        print(f"Rapport : {os.path.join(seat, 'rapport.md')} commence déjà par « {' » et « '.join(head)} » (écrit par le banc) : "
              "garde ces lignes en tête, écris ton bloc dessous.")


END_WAIT = 60
FIRST_WAIT = 45
OPENING_MAX = 900


def first_screen(seat, word):
    """T12-87: the first « regarde » answers in under a minute, screen or not. While the bench starts (compiling, the Gradle
    queue, the seat before in the same fork), it says so and since when, instead of keeping the call up to 15 min."""
    if turn(seat) > 0:
        return turn(seat)
    marker = os.path.join(os.path.dirname(os.path.abspath(seat.rstrip("/"))), ".banc-en-cours")
    wait = bounded("PS_ATTENTE_PREMIER", FIRST_WAIT)
    try:
        since = time.time() + wait - os.path.getmtime(marker)
    except OSError:
        since = wait
    # A fifth or sixth seat has its turn once one of the first four ends: that is a queue, not a bench that fails to open.
    lot = os.path.dirname(marker)
    queued = any(turn(os.path.join(lot, s)) > 0 and ended(os.path.join(lot, s)) is None for s in "abcdef")
    if since > OPENING_MAX and not queued:
        said = (f"L'appli ne s'est pas ouverte ({OPENING_MAX // 60} min depuis le lancement du banc, "
                "attente d'un autre Gradle comprise) : écris une ligne « incidents-banc: » et préviens le "
                "coordinateur du lot.")
    else:
        said = (f"Le banc démarre encore (lancé il y a {int(since)} s, pas encore d'écran). Ce n'est ni un défaut de l'appli ni un "
                "geste : refais « regarde ».")
    if word != "regarde":
        said += f" « {word} » n'a pas été joué."
    return wait_beyond(seat, 0, wait, said)


def bounded(name, most):
    """A wait in seconds: `most`, or less when the environment's `name` says so (never more)."""
    try:
        return min(most, float(os.environ.get(name, most)))
    except ValueError:
        return most


def measure(seat):
    """T12-88: mesures.json exists when the tester writes his report. The bench writes fin.txt, then saves the state (etat/,
    resume.json last): only then is the seat measured, so that its verdict is the one the lot's end finds again. Without
    a saved state nothing is written: a verdict read too early would look measured."""
    state, out = os.path.join(seat, "etat", "resume.json"), os.path.join(seat, "mesures.json")
    end = time.time() + bounded("PS_ATTENTE_FIN", END_WAIT)
    while bench_running(seat) and not (ended(seat) is not None and os.path.isfile(state)) and time.time() < end:
        time.sleep(0.2)
    fresh = os.path.isfile(state) and not (os.path.isfile(out) and os.path.getmtime(out) >= os.path.getmtime(state))
    if ended(seat) is not None and fresh:
        tool = os.path.join(os.path.dirname(os.path.abspath(__file__)), "bench", "seat-metrics.py")
        try:
            subprocess.run([sys.executable, "-I", tool, seat], stdout=subprocess.DEVNULL, timeout=100, check=True)
        except (OSError, subprocess.SubprocessError) as e:
            print(f"Mesures : seat-metrics.py a échoué ({type(e).__name__}) : écris une ligne « incidents-banc: ».")
    try:
        m = json.loads(read(out))
    except ValueError:
        print("Mesures : mesures.json n'est pas encore là (le banc n'a pas fini de sauver l'état du siège) : refais « fin » "
              "avant d'écrire ton rapport.")
        return
    print(f"Mesures : {out} : mission {m.get('mission') or '-'} : {m.get('resultat')} ({m.get('pourquoi')}). "
          "C'est ce verdict que ton rapport reprend pour tes buts ; si tu as vu autre chose, écris-le à côté.")


def seat_over(seat):
    measure(seat)
    report_reminder(seat)


def main():
    if len(sys.argv) < 3:
        print(__doc__)
        sys.exit(2)
    seat, words = sys.argv[1], sys.argv[2:]
    label = seat_label(seat)
    if label is None:
        print(f"Siège refusé : « {seat} » n'est pas un dossier de siège …/lot<X>/<a-f>/ ni …/controle/<id>/<a-f>/ avec son start.txt.")
        sys.exit(2)
    if turn(seat) == 0 and ended(seat) is None and not bench_running(seat):
        lot = os.path.dirname(os.path.abspath(seat.rstrip("/")))
        print(f"Le banc ne tourne pas pour ce lot : rien ne peut s'afficher. Ce n'est pas un défaut de l'appli : écris une "
              f"ligne « incidents-banc: » et préviens le coordinateur du lot, qui lance scripts/human-tester.sh {lot} "
              "(après un selftest vert) ; puis refais « regarde ».")
        sys.exit(1)
    n = first_screen(seat, words[0])
    if words[0] == "regarde":
        if len(words) > 1 and words[1] == "image":
            ok, why = image_allowed(seat, n)
            if not ok:
                print(why)
                return
            looked = read(os.path.join(seat, "images.txt")).split()
            if str(n) not in looked:
                with open(os.path.join(seat, "images.txt"), "a") as f:
                    f.write(f"{n}\n")
            out, (w, h) = gridded(seat, n)
            print(f"Siège {label} · écran {n} ({w}x{h}) : {out}")
            return
        show_text(seat, n)
        return
    why = ended(seat)
    if why is not None:
        print(f"Fin du siège : {why}.")
        seat_over(seat)
        return
    cmd = " ".join(words)
    tmp = os.path.join(seat, f"cmd-{n}.tmp")
    with open(tmp, "w") as f:
        f.write(cmd)
    record_command(seat, n, cmd)
    os.rename(tmp, os.path.join(seat, f"cmd-{n}.txt"))
    if cmd == "fin":
        print("Fin du test.")
        seat_over(seat)
        return
    n = wait_beyond(seat, n, 300, "L'appli ne répond plus (5 min sans nouvel écran).")
    show_text(seat, n)


if __name__ == "__main__":
    main()
