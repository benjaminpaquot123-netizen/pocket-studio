#!/usr/bin/env python3
"""A seat's measures and its mission's verdict (Audit ultra §3.3 and §3.4), read from what the bench
left in the seat's folder: journal.txt, cmd-N.txt, sound-N.txt, images.txt, start.txt and etat/
(resume.json, the projects' files, the prefs, the shared files). « Réussie » is read in the state,
never said by the tester. etat/ is not committed with a seat: re-run without it, a mission that needs the state keeps
the verdict of the seat's own mesures.json (said so), or says « inconnu », never a silent « non » (round 6).

    seat-metrics.py <seat folder> [--mission NAME]     writes <seat folder>/mesures.json, prints it

The mission comes from start.txt (mission=) unless given. Standard library only.
"""
import glob
import html
import json
import os
import re
import sys

# The repository (scripts/bench/ is two levels down): the tutorials' courses, for the tuto oracles.
REPO = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
TUTOS = os.path.join(REPO, "project-model", "src", "main", "resources", "tutos")

SILENT = "Son : rien ne joue."
WAITS = ("attends", "fin")


def read(path, default=""):
    try:
        with open(path, encoding="utf-8") as f:
            return f.read()
    except OSError:
        return default


def start_options(seat):
    out = {}
    for line in read(os.path.join(seat, "start.txt")).splitlines():
        if "=" in line:
            k, v = line.split("=", 1)
            out[k.strip()] = v.strip()
    return out


class Journal:
    """The journal's lines by turn: routes, gestures, fingers, backs, helps, shares, stalls, the end."""

    LINE = re.compile(r"^#(\d+) (.*)$")

    def __init__(self, text):
        self.routes = {}      # turn -> route
        self.modes = {}       # turn -> simple|pro
        self.cmds = {}        # turn -> gesture
        self.fingers = {}     # turn -> what was under the finger
        self.backs = set()
        self.helps = []
        self.shares = []      # (turn, file)
        self.stalls = 0
        self.refused = 0
        self.layout = 0
        self.crash = False
        self.end = None
        self.first_screen = None
        # PLAN-RESTE 5.9 (control 10, a round's measure): the engine missing on the bench (a call into the native library
        # Robolectric has not, or the bench's own « moteur absent »), anywhere in the journal, stacks included.
        self.native = sum(1 for raw in text.splitlines() if "UnsatisfiedLinkError" in raw or "moteur absent" in raw)
        for raw in text.splitlines():
            m = self.LINE.match(raw)
            if not m:
                continue
            n, rest = int(m.group(1)), m.group(2)
            if rest.startswith("ROUTE "):
                parts = [p.strip() for p in rest[len("ROUTE "):].split("|")]
                self.routes[n] = parts[0]
                for p in parts[1:]:
                    if p.startswith("MODE "):
                        self.modes[n] = p[len("MODE "):]
            elif rest.startswith("> "):
                self.cmds[n] = rest[2:].strip()
            elif rest.startswith("DOIGT "):
                self.fingers[n] = rest[len("DOIGT "):]
            elif rest == "RETOUR":
                self.backs.add(n)
            elif rest.startswith("AIDE "):
                self.helps.append((n, rest[len("AIDE "):]))
            elif rest.startswith("PARTAGE "):
                self.shares.append((n, rest[len("PARTAGE "):]))
            elif rest.startswith("GEL "):
                self.stalls += 1
            elif rest.startswith("REFUS "):
                self.refused += 1
            elif rest.startswith("LAYOUT "):
                self.layout += 1
            elif rest.startswith("CRASH "):
                self.crash = True
            elif rest.startswith("FIN : "):
                self.end = rest[len("FIN : "):]
            elif rest.startswith("PREMIER ECRAN "):
                self.first_screen = first_screen(rest[len("PREMIER ECRAN "):])


def first_screen(text):
    """PLAN-RESTE 4.6: « reel_s=6.4 simule_s=1.5 jvm_s=48.2 travail=oui vide=non attente_s=4.9 » (HumanTester.begin): the
    first screen's real seconds since the app's launch, the app's own clock, the seconds since the JVM started (the bench's
    start-up, what a tester waited before screen 1), the bench's workers busy, the screen blank, the bench's wait for it.
    A blank first screen while the bench was at rest is not the bench's: « à trancher » (recette tel-20)."""
    f = dict(p.split("=", 1) for p in text.split() if "=" in p)
    def num(k):
        try:
            return float(f[k].replace(",", "."))
        except (KeyError, ValueError):
            return None
    busy, blank = f.get("travail") == "oui", f.get("vide") == "oui"
    return {"reel": num("reel_s"), "simule": num("simule_s"), "jvm": num("jvm_s"), "travail_de_fond": busy, "vide": blank,
            "attente_banc": num("attente_s"), "verdict": "à trancher" if blank and not busy else "-"}


def counted(cmd):
    return not cmd.startswith(WAITS)


def gestures_before(j, turn):
    """The gestures played before screen [turn] (the gestures 1..turn-1, « attends » not counted)."""
    return sum(1 for n, c in j.cmds.items() if n < turn and counted(c))


def sounds(seat, n):
    s = read(os.path.join(seat, f"sound-{n}.txt")).strip()
    first = s.splitlines()[0] if s else SILENT
    return first != SILENT and not first.startswith("⚠") or bool(re.search(r"joue une fois|joue en boucle|jouent en boucle", s))


def measures(seat):
    j = Journal(read(os.path.join(seat, "journal.txt")))
    screens = sorted(j.routes)
    gestures = sum(1 for c in j.cmds.values() if counted(c))
    images = len([l for l in read(os.path.join(seat, "images.txt")).split() if l.strip()])
    first_sound = next((gestures_before(j, n) for n in screens if sounds(seat, n)), None)
    first_share = next((gestures_before(j, n + 1) for n, _ in j.shares), None)
    empty = sum(1 for f in j.fingers.values() if f.startswith("rien"))
    disabled = sum(1 for f in j.fingers.values() if f.startswith("désactivé"))
    immediate = sum(1 for n in j.backs if n - 1 in j.routes and j.routes.get(n) != j.routes.get(n - 1))
    # Screens revisited: back on a route left earlier (not the one just before).
    revisited, seen, last = 0, set(), None
    for n in screens:
        r = j.routes[n]
        if r != last and r in seen:
            revisited += 1
        seen.add(r)
        last = r
    # A swipe not followed by a touch (the next gesture, waits aside), or the last gesture.
    order = [n for n in sorted(j.cmds) if counted(j.cmds[n])]
    scroll_only = 0
    for i, n in enumerate(order):
        if j.cmds[n].startswith("glisse"):
            nxt = j.cmds[order[i + 1]] if i + 1 < len(order) else ""
            if not nxt.startswith(("touche", "appui-long", "ecris")):
                scroll_only += 1
    abandon = j.end if j.end and (j.end.startswith("abandon") or j.end.startswith("rien ne change") or j.end == "plantage") else None
    return j, {
        "gestes": gestures,
        "images": images,
        "gestes_premier_son": first_sound,
        "gestes_premier_partage": first_share,
        "touchers_a_vide": empty,
        "touchers_desactives": disabled,
        "retours": len(j.backs),
        "retours_immediats": immediate,
        "ecrans": len(screens),
        "ecrans_revisites": revisited,
        "defilements_sans_toucher": scroll_only,
        "appels_aide": len(j.helps),
        "abandon": abandon,
        "gels": j.stalls,
        "moteur_absent": j.native,
        "refus_pouce": j.refused,
        "constats_layout": j.layout,
        "plantage": j.crash,
        "fin": j.end,
        "premier_ecran_s": j.first_screen,
    }


# --- The missions' oracles (§3.3): each reads the saved state, says reussie|partielle|non and why ---------

def _projects(state):
    return state.get("projects", [])


def song(state, j, m):
    full = [p for p in _projects(state) if p.get("parts", 0) >= 3 and p.get("seconds", 0) >= 120]
    shared = state.get("shared", [])
    if full and shared:
        return "reussie", f"« {full[0]['name']} » : {full[0]['parts']} parties, {full[0]['seconds']:.0f} s ; partagé : {shared[0]}"
    some = any(p.get("parts", 0) >= 1 for p in _projects(state))
    if full or shared or some:
        return "partielle", f"morceau ≥ 3 parties et ≥ 2 min : {'oui' if full else 'non'} ; fichier partagé : {'oui' if shared else 'non'}"
    return "non", "aucune partie dans aucun projet"


def remix(state, j, m):
    separated = state.get("stem_sets", 0) > 0 or any(p.get("remix_set") for p in _projects(state))
    voice = any(p.get("voice_pad") for p in _projects(state))
    if separated and voice:
        return "reussie", "chanson séparée et un pad « Voix »"
    if separated or voice:
        return "partielle", f"séparée : {'oui' if separated else 'non'} ; pad « Voix » : {'oui' if voice else 'non'}"
    return "non", "aucune chanson séparée"


def padlive(state, j, m):
    if m["gestes_premier_son"] is None:
        return "non", "aucun son"
    if m["gestes_premier_son"] <= 1:
        return "reussie", f"premier son en {m['gestes_premier_son']} geste(s)"
    return "partielle", f"premier son en {m['gestes_premier_son']} gestes (visé : 1)"


def challenge(state, j, m):
    stars = [s for p in _projects(state) for s in p.get("stars", [])]
    if any(s >= 1 for s in stars):
        return "reussie", f"étoiles : {max(stars)}"
    if stars:
        return "partielle", "défi joué, 0 étoile"
    # Round 1: a challenge opened (its screen or one of its buttons touched) but none ended with stars.
    if any("challenge" in r for r in j.routes.values()) or any("padlive_challenge" in f for f in j.fingers.values()):
        return "partielle", "défi ouvert, aucune étoile gardée"
    return "non", "aucun défi joué"


def _tuto_progress(seat):
    """Each project's tutorial (etat/prefs/tuto.xml, PrefsTutoStore): style, level, steps done."""
    xml = read(os.path.join(seat, "etat", "prefs", "tuto.xml"))
    out = []
    for raw in re.findall(r"<string name=\"[^\"]*\">(.*?)</string>", xml, re.S):
        try:
            p = json.loads(html.unescape(raw))
        except ValueError:
            continue
        if isinstance(p, dict) and p.get("style"):
            p.setdefault("level", "Facile")  # the store leaves the default level out
            out.append(p)
    return out


def _at_level(item, code):
    levels = item.get("levels")
    return not levels or code in levels


def _chapters_done(style, level, done):
    """(chapters of [style]'s course at [level] whose steps are all in [done], chapters at that level, Bravo).

    Bravo: the app's « Tuto fini : bravo ! » (TutoResume.finished): every step at that level done, Pro's
    listening steps aside."""
    try:
        with open(os.path.join(TUTOS, f"{style}.json"), encoding="utf-8") as f:
            course = json.load(f)
    except (OSError, ValueError):
        return None, None, False
    code = "p" if level == "Pro" else "f"
    chapters = [c for c in course.get("chapters", []) if _at_level(c, code)]
    full, bravo = 0, bool(chapters)
    for c in chapters:
        steps = [s for s in c.get("steps", []) if _at_level(s, code)]
        if steps and all(s["id"] in done for s in steps):
            full += 1
        if not all(s["id"] in done for s in steps if not (code == "p" and s.get("check") == "listen")):
            bravo = False
    return full, len(chapters), bravo


def tuto(level):
    """Mission tuto-facile / tuto-pro: a course followed at [level], whole chapters done (read in the prefs)."""
    def oracle(state, j, m):
        progress = _tuto_progress(state.get("_seat", ""))
        if not progress:
            return "non", "aucun tuto commencé"
        best = None
        for p in progress:
            done = set(p.get("done", []))
            full, total, bravo = _chapters_done(p["style"], p["level"], done)
            key = (p.get("level") == level, bravo, full or 0, len(done))
            if best is None or key > best[0]:
                best = (key, p, full, total, len(done), bravo)
        (right, _, _, _), p, full, total, steps, bravo = best
        what = f"« {p['style']} » en {p['level']} : {steps} étape(s)" + (f", {full} chapitre(s) entier(s) sur {total}" if total else " (cours introuvable)")
        if not right:
            return "partielle", what + f" (niveau demandé : {level})"
        # Lot banc 0.22.1 (B1): « réussie » only with the course's Bravo; whole chapters without it are partial.
        if bravo:
            return "reussie", what + ", Bravo"
        return ("partielle", what + (", sans Bravo" if total else "")) if steps else ("non", what)
    return oracle


def _synth_sounds(state):
    """Each synth track of each project: (project, track, sound key, notes, edited or None when not known)."""
    out = []
    facts = [p for p in _projects(state) if "synth_tracks" in p]
    if facts:
        for p in facts:
            for t in p["synth_tracks"]:
                out.append((p.get("name"), t.get("name"), t.get("sound"), t.get("notes", 0), t.get("edited")))
        return out
    # States of round 1 (before SeatState wrote synth_tracks): read the projects' own files.
    for f in sorted(glob.glob(os.path.join(state.get("_seat", ""), "etat", "projects", "*", "project.json"))):
        try:
            with open(f, encoding="utf-8") as fh:
                d = json.load(fh)
        except (OSError, ValueError):
            continue
        tracks = []
        # Every part's notes, not only the part shown (tour 18); the saved parts hold the shown one too.
        views = _views(d)[1:] or _views(d)
        def played(i):
            return [n for _, _, notes in views for n in notes.get(i) or []]
        if d.get("synthEngine", 0) == 0 and d.get("synth"):
            tracks.append((d.get("synthTrackName") or "Synthé", d["synth"].get("values"), played(0)))
        for t in d.get("tracks") or []:
            if (t.get("engine") or 0) == 0 and t.get("synth"):
                tracks.append((t.get("name"), t["synth"].get("values"), played(t.get("id"))))
        for name, values, notes in tracks:
            key = ",".join(f"{v:.4f}" for v in values or [])
            out.append((d.get("name"), name, key, len(notes or []), None))
    return out


def synth(state, j, m):
    """Mission synthe: a sound made at the Synth, on two tracks with notes (AUDIT-ULTRA §3.3, missions musicales)."""
    sounds = _synth_sounds(state)
    playing = [s for s in sounds if s[3] > 0 and s[4] is not False]
    groups = {}
    for s in playing:
        groups.setdefault((s[0], s[2]), []).append(s)
    two = max(groups.values(), key=len, default=[])
    if len(two) >= 2:
        unknown = any(s[4] is None for s in two)
        return "reussie", f"« {two[0][0]} » : le même son sur {', '.join(str(s[1]) for s in two)}" + (" (son retouché : non vérifié)" if unknown else "")
    if playing or any(s[4] for s in sounds):
        return "partielle", f"un son sur une seule piste avec des notes ({len(playing)} piste(s) de synthé jouée(s))"
    return "non", "aucune piste de synthé avec des notes"


def _saved_changes(state):
    """What a seat left on the phone that a fresh project has not (the seat starts with no project at all): a part, a
    track, a take, a Pad Live star, notes on a synth (the main Synthé is not in « tracks »), a retouched synth sound,
    a Live pad recorded (live.clips are filled by the tester's own actions, unlike the Pad Live set), a remix set, a
    separated song. One line each."""
    out = []
    for p in _projects(state):
        name = p.get("name", "?")
        if p.get("audio_clips", 0):
            out.append(f"« {name} » : {p['audio_clips']} prise(s)")
        if p.get("parts", 0):
            out.append(f"« {name} » : {p['parts']} partie(s)")
        if p.get("tracks", 0):
            out.append(f"« {name} » : {p['tracks']} piste(s)")
        if p.get("stars"):
            out.append(f"« {name} » : {len(p['stars'])} défi(s) avec étoiles")
        if any(t.get("edited") for t in p.get("synth_tracks", [])):
            out.append(f"« {name} » : un son de synthé retouché")
        if sum(t.get("notes", 0) for t in p.get("synth_tracks", [])):
            out.append(f"« {name} » : {sum(t.get('notes', 0) for t in p['synth_tracks'])} note(s) au synthé")
        if p.get("live_pads", 0):
            out.append(f"« {name} » : {p['live_pads']} pad(s) Live enregistré(s)")
        if p.get("remix_set"):
            out.append(f"« {name} » : un remix")
    if state.get("stem_sets", 0):
        out.append(f"{state['stem_sets']} chanson(s) séparée(s)")
    return out


def free(state, j, m):
    """Mission libre: explore at will. PLAN-RESTE 6.4 (hardened; META-AUDIT-2 §E: round 5's A c was « réussie » with
    24 screens and no sound at all, E a with its take lost): besides an end by the tester on ≥ 3 screens without a
    crash, a stall or an abandon, « réussie » needs a sound heard (a sound-N.txt said something played) AND a trace
    on the phone: a saved change (_saved_changes, read in etat/resume.json) or a shared file. One of the two missing:
    « partielle », saying which; both missing: « non ». A seat whose state was not saved cannot prove a change: said so."""
    if m["plantage"]:
        return "non", "plantage"
    if m["abandon"]:
        return "non", m["abandon"]
    places = len(set(j.routes.values()))
    if m["gels"]:
        return "partielle", f"{m['gels']} gel(s) ; {places} écrans différents"
    if j.end != "fin" or places < 3:
        return "partielle", f"fin : {j.end or 'aucune'} ; {places} écrans différents"
    changes = _saved_changes(state)
    shared = list(state.get("shared") or []) or [f for _, f in j.shares]
    missing = []
    if m["gestes_premier_son"] is None:
        missing.append("aucun son entendu")
    if not changes and not shared:
        missing.append("aucun changement gardé ni fichier partagé" + (" (état du siège absent)" if "projects" not in state else ""))
    done = f"fini par le testeur, {places} écrans différents"
    if len(missing) == 2:
        return "non", f"{done}, mais {' ; '.join(missing)}"
    if missing:
        return "partielle", f"{done}, mais {missing[0]}"
    trace = changes[0] if changes else f"partagé : {shared[0]}"
    return "reussie", f"{done}, premier son en {m['gestes_premier_son']} geste(s) ; {trace}"


def voice(state, j, m):
    clips = sum(p.get("audio_clips", 0) for p in _projects(state))
    return ("reussie", f"{clips} prise(s) sur une piste audio") if clips else ("non", "aucune prise")


# LOT-ULTRA-P0-A-3: the « exports » mission's two targets (LUFS), 1 LU either way, true peak at most -1 dBTP.
EXPORT_TARGETS = (("Spotify", -14.0), ("club", -9.0))
EXPORT_TOLERANCE_LU = 1.0
EXPORT_PEAK_DBTP = -1.0


def _loudness(path):
    """(integrated LUFS, true peak dBTP) of an audio file, by ffprobe (an audio stream) and ffmpeg's ebur128 (4x
    true peak); None when the file has no audio stream, does not decode, or ffmpeg is absent."""
    import shutil
    import subprocess
    if not shutil.which("ffprobe") or not shutil.which("ffmpeg"):
        return None
    probe = subprocess.run(["ffprobe", "-v", "error", "-select_streams", "a", "-show_entries", "stream=codec_type",
                            "-of", "csv=p=0", path], capture_output=True, text=True)
    if probe.returncode != 0 or "audio" not in probe.stdout:
        return None
    run = subprocess.run(["ffmpeg", "-hide_banner", "-nostats", "-i", path, "-af", "ebur128=peak=true", "-f", "null", "-"],
                         capture_output=True, text=True)
    summary = run.stderr.rsplit("Summary:", 1)[-1] if run.returncode == 0 else ""
    lufs = re.search(r"I:\s*(-?[\d.]+|-inf) LUFS", summary)
    peak = re.search(r"Peak:\s*(-?[\d.]+|-inf) dBFS", summary)
    if not lufs or not peak:
        return None
    return float(lufs.group(1)), float(peak.group(1))


def _db(x):
    return f"{x:.1f}".replace("-", "−").replace(".", ",")


def exports(state, j, m):
    """exports: « Exporter pour Spotify et pour le club »: the shared audio files, measured (ffprobe, ffmpeg ebur128):
    one at -14 LUFS and one at -9 LUFS (1 LU either way), each with its true peak at most -1 dBTP."""
    seat = state.get("_seat", "")
    names = sorted(set(state.get("shared", [])))
    paths = [p for p in sorted(glob.glob(os.path.join(seat, "etat", "partage", "*"))) if os.path.isfile(p)]
    if not names and not paths:
        return "non", "aucun fichier"
    if not paths:
        # Only the journal's names (etat/ without the files): nothing to measure.
        return ("partielle" if len(names) < 2 else "inconnu"), "fichiers : " + ", ".join(names) + " (absents de etat/partage : niveaux non mesurés)"
    import shutil
    if not shutil.which("ffprobe") or not shutil.which("ffmpeg"):
        return "inconnu", "ffmpeg absent : niveaux non mesurés (" + ", ".join(os.path.basename(p) for p in paths) + ")"
    measured = []
    for p in paths:
        lv = _loudness(p)
        if lv is not None:
            measured.append((os.path.basename(p), lv[0], lv[1]))
    if not measured:
        return "non", "aucun fichier audio lisible : " + ", ".join(os.path.basename(p) for p in paths)
    said = "; ".join(f"{n} {_db(l)} LUFS, crête {_db(pk)} dBTP" for n, l, pk in measured)
    done, missing, used = [], [], set()
    for target, lufs in EXPORT_TARGETS:
        hit = next((n for n, l, pk in measured if n not in used and abs(l - lufs) <= EXPORT_TOLERANCE_LU
                    and pk <= EXPORT_PEAK_DBTP + 0.05), None)
        if hit:
            used.add(hit)
            done.append(f"{target} ({_db(lufs)} LUFS) : {hit}")
        else:
            missing.append(f"{target} ({_db(lufs)} LUFS ±1, crête ≤ −1 dBTP)")
    if not missing:
        return "reussie", "; ".join(done) + " — " + said
    if done:
        return "partielle", "manque : " + ", ".join(missing) + " — " + said
    return "non", "manque : " + ", ".join(missing) + " — " + said


def simple_only(state, j, m):
    modes = set(j.modes.values())
    if "pro" in modes or not state.get("prefs", {}).get("simpleMode", False):
        return "non", "passé en Pro"
    return "reussie", "toujours en Mode simple"


def resume_later(state, j, m):
    return "non", "oracle à écrire : le banc n'avance pas encore l'horloge de 3 jours"


# --- Lot « niveaux » (tour 8, PLAN-NIVEAUX §3): the level missions, read in the projects' own files ---------

HERE = os.path.dirname(os.path.abspath(__file__))
LEVEL_FIXTURES = os.path.join(HERE, "oracles-niveaux")
AUDIO = (".wav", ".flac")


def _project_files(state):
    """(id, project.json as a dict) of each project the seat left (etat/projects/<id>/project.json)."""
    out = []
    for f in sorted(glob.glob(os.path.join(state.get("_seat", ""), "etat", "projects", "*", "project.json"))):
        try:
            with open(f, encoding="utf-8") as fh:
                out.append((os.path.basename(os.path.dirname(f)), json.load(fh)))
        except (OSError, ValueError):
            continue
    return out


def _views(d):
    """The project's parts: its live content (the part shown) and each saved part, as (drums, acid, notes by track id)."""
    def notes(s):
        out = {0: ((s.get("synthNotes") or {}).get("notes") or [])}
        for k, clip in (s.get("trackNotes") or {}).items():
            out[int(k)] = (clip or {}).get("notes") or []
        return out
    top = notes(d)
    for t in d.get("tracks") or []:
        top[t.get("id")] = ((t.get("notes") or {}).get("notes") or [])
    return [(d.get("drums") or {}, d.get("acid") or {}, top)] + [
        (s.get("drums") or {}, s.get("acid") or {}, notes(s)) for s in d.get("scenes") or []]


def _hits(drums):
    steps = drums.get("steps", 16)
    return [sorted(int(k) for k in (lane.get("hits") or {}) if int(k) < steps) for lane in drums.get("lanes") or []]


def _gates(acid):
    steps = acid.get("steps") or []
    return any(s.get("gate") for s in steps[:acid.get("length", len(steps))])


def _instruments(d):
    """The instruments with something to play in some part: the drums, the acid line, each melodic track, each take."""
    views = _views(d)
    out = []
    if any(any(_hits(drums)) for drums, _, _ in views):
        out.append("batterie")
    if any(_gates(a) for _, a, _ in views):
        out.append("acide")
    ids = [0] if d.get("synthEngine") is not None or d.get("synthNotes") else []
    ids += [t.get("id") for t in d.get("tracks") or []]
    names = {0: d.get("synthTrackName") or "Synthé", **{t.get("id"): t.get("name") for t in d.get("tracks") or []}}
    for i in dict.fromkeys(ids):
        if any(n.get(i) for _, _, n in views):
            out.append(names.get(i) or f"piste {i}")
    out += [f"prise {k + 1}" for k, a in enumerate(d.get("audioTracks") or []) if a.get("clip")]
    return out


def _parts(d):
    """The saved parts with something in them (GuideStart.parts): drum hits, acid gates or notes."""
    return sum(1 for drums, acid, notes in _views({"scenes": d.get("scenes")})[1:]
               if any(_hits(drums)) or _gates(acid) or any(notes.values()))


def _assistant(d):
    """A song the assistant made (AppRoot's songMade): « song », or « first » once it has its style (« Mon premier
    morceau »). A style alone is « Je pars de zéro » with a style, an empty project (tour 18, seat Ff)."""
    start = (d.get("guide") or {}).get("start")
    return start == "song" or (start == "first" and d.get("style") is not None)


def _verdict(done, missing, ok, none):
    """All goals held: reussie; some: partielle naming the missing; none: non naming them all."""
    if not missing:
        return "reussie", ok
    if done:
        return "partielle", f"manque : {', '.join(missing)} (fait : {', '.join(done)})"
    return "non", f"{none} ; manque : {', '.join(missing)}"


def my_song(state, j, m):
    """mon-morceau (PLAN-NIVEAUX §2, niveau 2): a song the assistant made, then its sound, its melody and its structure
    changed by the tester. Read in SeatState's « changed » facts (GuideStart.changed: the marks taken when the assistant
    made it, against the project now)."""
    made = {i for i, d in _project_files(state) if _assistant(d)}
    facts = [p for p in _projects(state) if p.get("id") in made] if made else []
    if not made:
        return "non", "aucun morceau de l'assistant ; manque : son, mélodie, structure"
    known = [p for p in facts if isinstance(p.get("changed"), dict)]
    if not known:
        return "inconnu", "morceau de l'assistant trouvé, mais l'état ne dit pas ce qui a changé (faits « changed » absents)"
    goals = (("sound", "son"), ("notes", "mélodie"), ("arrange", "structure"))
    best = max(known, key=lambda p: sum(bool(p["changed"].get(k)) for k, _ in goals))
    done = [w for k, w in goals if best["changed"].get(k)]
    missing = [w for k, w in goals if not best["changed"].get(k)]
    return _verdict(done, missing, f"« {best.get('name')} » : son, mélodie et structure changés", f"« {best.get('name')} » laissé tel quel")


def _loop_sheet(state):
    seat = state.get("_seat", "")
    for f in (os.path.join(seat, "boucle.json"), os.path.join(LEVEL_FIXTURES, "boucle-imposee", "fiche.json")):
        try:
            with open(f, encoding="utf-8") as fh:
                return json.load(fh)
        except (OSError, ValueError):
            continue
    return None


def _rhythm(sheet, drums):
    lanes = [set(h) for h in _hits(drums)]
    want = [set(v) for v in sheet.get("rythme", {}).values()]
    used = set()
    for w in want:
        k = next((i for i, h in enumerate(lanes) if i not in used and h == w), None)
        if k is None:
            return False
        used.add(k)
    return bool(want)


def _bass(sheet, notes):
    want = sorted((b["pas"], b["note"]) for b in sheet.get("basse", []))
    for ns in notes.values():
        got = sorted((n["start"] // 24, n["pitch"]) for n in ns)
        if len(got) == len(want) and want and len({g[1] - w[1] for g, w in zip(got, want)}) == 1 \
                and [g[0] for g in got] == [w[0] for w in want] and (got[0][1] - want[0][1]) % 12 == 0:
            return True
    return False


def _chords(sheet, notes):
    want = {c["pas"]: {n % 12 for n in c["notes"]} for c in sheet.get("accords", [])}
    for ns in notes.values():
        got = {}
        for n in ns:
            got.setdefault(n["start"] // 24, set()).add(n["pitch"] % 12)
        if want and got == want:
            return True
    return False


def imposed_loop(state, j, m):
    """boucle-imposee (niveau 3): the loop of the sheet (rythme, basse, accords) rebuilt in one part of a project. The
    rhythm: each pattern is a drum lane's hits; the bass: a track's (step, note), an octave away allowed; the chords:
    a track's notes by step, as pitch classes."""
    sheet = _loop_sheet(state)
    if not sheet:
        return "non", "fiche de la boucle absente (boucle.json)"
    best = (-1, [], [], None)
    for _, d in _project_files(state):
        for drums, _, notes in _views(d):
            goals = (("rythme", _rhythm(sheet, drums)), ("basse", _bass(sheet, notes)), ("accords", _chords(sheet, notes)))
            done = [g for g, ok in goals if ok]
            if len(done) > best[0]:
                best = (len(done), done, [g for g, ok in goals if not ok], d.get("name"))
    if best[0] < 0:
        return "non", "aucun projet ; manque : rythme, basse, accords"
    return _verdict(best[1], best[2], f"« {best[3]} » : rythme, basse et accords comme la fiche", f"« {best[3]} » ne ressemble pas à la boucle")


def _shared_files(state):
    """The files the seat shared: their names, and the audio members of a .zip (name, bytes)."""
    import zipfile
    seat = state.get("_seat", "")
    names = list(state.get("shared") or [])
    out = []
    for f in sorted(glob.glob(os.path.join(seat, "etat", "partage", "*"))):
        names.append(os.path.basename(f))
        if f.lower().endswith(".zip"):
            try:
                with zipfile.ZipFile(f) as z:
                    out += [(n, z.read(n)) for n in z.namelist() if n.lower().endswith(AUDIO)]
            except (OSError, zipfile.BadZipFile):
                pass
        elif f.lower().endswith(AUDIO):
            with open(f, "rb") as fh:
                out.append((os.path.basename(f), fh.read()))
    return list(dict.fromkeys(names)), out


def empty_project(state, j, m):
    """projet-vide (niveau 4): a song from an empty project (not the assistant's; a style may be chosen), ≥ 6 instruments with
    something to play, ≥ 8 parts with something in them, exported (a file shared)."""
    names, _ = _shared_files(state)
    own = [(i, d) for i, d in _project_files(state) if not _assistant(d)]
    if not own:
        return "non", "aucun projet parti de vide ; manque : 6 pistes, 8 parties, export"
    i, d = max(own, key=lambda p: (len(_instruments(p[1])) >= 6) + (_parts(p[1]) >= 8) + len(_instruments(p[1])) / 100)
    tracks, parts = len(_instruments(d)), _parts(d)
    goals = ((f"6 pistes (il y en a {tracks})", tracks >= 6), (f"8 parties (il y en a {parts})", parts >= 8), ("export", bool(names)))
    return _verdict([g for g, ok in goals if ok], [g for g, ok in goals if not ok],
                    f"« {d.get('name')} » : {tracks} pistes, {parts} parties ; exporté : {names[0] if names else ''}", f"« {d.get('name')} »")


def _seconds(data):
    """A WAV's length in seconds, None when unreadable (a FLAC: not read here)."""
    import io
    import wave
    try:
        with wave.open(io.BytesIO(data)) as w:
            return w.getnframes() / float(w.getframerate())
    except (wave.Error, EOFError, ValueError):
        return None


def separate_tracks(state, j, m):
    """pistes-separees (niveau 4): « Piste par piste » exported: ≥ 2 audio files (.wav or .flac, loose or in a .zip),
    one per instrument that plays, all of the same length. Their existence, count, format and length: never their sound."""
    _, files = _shared_files(state)
    if not files:
        return "non", "aucun fichier audio exporté ; manque : fichiers, format, même durée, une par piste"
    want = max((len(_instruments(d)) for _, d in _project_files(state)), default=0)
    lengths = [_seconds(b) if n.lower().endswith(".wav") else None for n, b in files]
    known = [s for s in lengths if s is not None]
    same = len(known) == len(files) and max(known) - min(known) <= 0.01
    goals = (("plusieurs fichiers", len(files) >= 2), (f"une par piste ({len(files)} pour {want})", len(files) >= max(want, 2)),
             ("même durée" + ("" if len(known) == len(files) else " (durée illisible)"), same))
    done, missing = [g for g, ok in goals if ok], [g for g, ok in goals if not ok]
    return _verdict(done, missing, f"{len(files)} fichiers ({', '.join(n for n, _ in files[:4])}) de {known[0]:.2f} s" if known else "", "un seul fichier audio")


MISSIONS = {
    # name: (what the tester is asked, its oracle)
    "premier-morceau": ("Premier morceau en Mode simple, jusqu'au fichier partagé (≤ 40 gestes)", song),
    "remix-voix": ("Remixer une chanson et découper la voix", remix),
    "padlive": ("Jouer au Pad Live (premier son en 1 toucher)", padlive),
    "defi": ("Refaire un défi du Pad Live", challenge),
    "voix": ("Enregistrer sa voix", voice),
    "exports": ("Exporter pour Spotify et pour le club", exports),
    "reprendre": ("Reprendre un projet 3 jours après", resume_later),
    "simple": ("Tout faire en Mode simple sans passer en Pro", simple_only),
    # Round 1 (lot banc): the missions of the round that had no oracle.
    "tuto-facile": ("Suivre un tuto en Facile jusqu'au Bravo", tuto("Facile")),
    "tuto-pro": ("Suivre un tuto en Pro jusqu'au Bravo", tuto("Pro")),
    "synthe": ("Faire un son de A à Z au Synthé et le poser sur deux pistes", synth),
    "libre": ("Explorer librement (explorateur)", free),
    # Lot « niveaux » (tour 8, PLAN-NIVEAUX §2): the missions of the levels 2 to 4.
    "mon-morceau": ("Faire un morceau avec l'assistant, puis en changer le son, la mélodie et la structure", my_song),
    "boucle-imposee": ("Refaire la boucle de la fiche : rythme, basse, accords", imposed_loop),
    "projet-vide": ("Partir d'un projet vide : 6 pistes, 8 parties, exporté", empty_project),
    "pistes-separees": ("Exporter piste par piste : un fichier par piste, même durée", separate_tracks),
}
ALIASES = {"remix": "remix-voix", "song": "premier-morceau", "pad-live": "padlive", "synth": "synthe", "tuto": "tuto-facile"}


# The oracles that read only the journal and the sounds (no etat/ needed).
JOURNAL_ONLY = {"padlive", "reprendre"}
NO_STATE = "état du siège absent"


def kept_verdict(seat, name, result, why):
    """Round 6 (lecture-recurrents § 7): etat/ is not committed with the seat, so a re-run elsewhere reads an empty state
    and its oracle answers « non » for a mission the seat did. Without etat/, the verdict of the seat's own mesures.json
    (written where etat/ was) is kept and said so; with no verdict of that mission to keep, a « reussie » proven without
    the state (the journal's shares and sounds) stands, anything lower is « inconnu », never a « non » that looks measured."""
    try:
        with open(os.path.join(seat, "mesures.json"), encoding="utf-8") as f:
            before = json.load(f)
    except (OSError, ValueError):
        before = {}
    if before.get("mission") == name and before.get("resultat") and before.get("resultat") != "inconnu":
        said = before.get("pourquoi", "")
        note = f"{NO_STATE} (etat/ non commité) : verdict gardé du mesures.json du siège"
        return before["resultat"], said if note in said else f"{said} [{note}]"
    if result == "reussie":
        return result, f"{why} [{NO_STATE} : prouvé sans l'état]"
    return "inconnu", f"{NO_STATE} (etat/ non commité) et aucun verdict « {name} » gardé : verdict impossible à relire (sans l'état : {result}, {why})"


def verdict(seat, mission, j, m):
    state = {}
    raw = read(os.path.join(seat, "etat", "resume.json"))
    if raw:
        try:
            state = json.loads(raw)
        except ValueError:
            state = {}
    state["_seat"] = seat
    name = ALIASES.get(mission, mission)
    if name not in MISSIONS:
        return name, "non", f"mission inconnue ({', '.join(MISSIONS)})"
    result, why = MISSIONS[name][1](state, j, m)
    if name not in JOURNAL_ONLY and not os.path.exists(os.path.join(seat, "etat")):
        result, why = kept_verdict(seat, name, result, why)
        print(f"ATTENTION : {NO_STATE} ({os.path.join(seat, 'etat')}) : mission={result}, {why}", file=sys.stderr)
    return name, result, why


def main(argv):
    if not argv or argv[0] in ("-h", "--help"):
        print(__doc__)
        return 2
    seat = argv[0]
    mission = None
    if "--mission" in argv:
        mission = argv[argv.index("--mission") + 1]
    opts = start_options(seat)
    mission = mission or opts.get("mission")
    j, m = measures(seat)
    # Lot « niveaux »: the seat's level (0 to 4, X: none), from start.txt (fabrique-sieges.py), for the dashboard's rows.
    out = {"siege": os.path.basename(os.path.normpath(seat)), "niveau": opts.get("niveau"), "options": opts, "mesures": m}
    if mission:
        name, result, why = verdict(seat, mission, j, m)
        out.update({"mission": name, "resultat": result, "pourquoi": why})
    else:
        out.update({"mission": None, "resultat": "non", "pourquoi": "pas de mission (mission= dans start.txt)"})
    # T12-88: written when the seat ends and again at the lot's end; a reader never sees half a file.
    tmp = os.path.join(seat, f"mesures.json.{os.getpid()}")
    with open(tmp, "w", encoding="utf-8") as f:
        json.dump(out, f, ensure_ascii=False, indent=2)
    os.replace(tmp, os.path.join(seat, "mesures.json"))
    print(json.dumps(out, ensure_ascii=False, indent=2))
    print(f"mission={out['resultat']}")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
