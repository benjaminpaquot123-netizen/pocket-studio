#!/usr/bin/env python3
"""Checks seat-metrics.py and fuse-reports.py (Audit ultra, banc 2) on a tiny round made here: two
seats' journals, sounds and saved state, two reports (`python3 -I scripts/bench/test_ultra_bench.py`).
Standard library only."""
import hashlib
import json
import os

# Tour 5 (rejeux6): run from rejeu-defauts.sh with PS_REJEUX_DIR set (the waiting replays), the toys below read it and lose their replay.
os.environ.pop("PS_REJEUX_DIR", None)
import re
import subprocess
import sys
import tempfile

HERE = os.path.dirname(os.path.abspath(__file__))

JOURNAL_A = """#0 SIEGE lang=fr device=phone font=100 mode=simple
#0 AMENEE padlive
#1 ROUTE padlive | MODE simple | EMPREINTE aaaa | project=p-1 no tuto
#1 SON Son : rien ne joue.
#1 > touche 10 10
#1 DOIGT rien
#2 ROUTE padlive | MODE simple | EMPREINTE aaaa | project=p-1 no tuto
#2 SON Son : rien ne joue.
#2 > touche 100 600
#2 DOIGT padlive_pad_4 « Klaxon »
#3 ROUTE padlive | MODE simple | EMPREINTE bbbb | project=p-1 no tuto
#3 SON Son : rien ne joue.
#3 > glisse 10 900 10 300
#4 ROUTE padlive | MODE simple | EMPREINTE cccc | project=p-1 no tuto
#4 SON Son : rien ne joue.
#4 > touche 500 40
#4 DOIGT help_padlive « ? »
#4 AIDE help_padlive
#5 ROUTE dialogue:help_page | MODE simple | EMPREINTE dddd | project=p-1 no tuto
#5 SON Son : rien ne joue.
#5 > retour
#5 RETOUR
#5 GEL 812 ms
    at com.pocketstudio.app.Foo.bar(Foo.kt:1)
#6 ROUTE padlive | MODE simple | EMPREINTE cccc | project=p-1 no tuto
#6 SON Son : rien ne joue.
#6 > attends 2
#7 ROUTE padlive | MODE simple | EMPREINTE cccc | project=p-1 no tuto
#7 SON Son : rien ne joue.
#7 > touche 300 300
#7 DOIGT désactivé padlive_rec « REC »
#7 PARTAGE perf.m4a
#8 ROUTE padlive | MODE simple | EMPREINTE eeee | project=p-1 no tuto
#8 SON Son : rien ne joue.
#8 FIN : abandon : budget (6 gestes, 6 faits, 0 images)
"""

JOURNAL_B = """#0 SIEGE lang=de device=tablet8 font=130 mode=pro
#1 ROUTE tab_Sons | MODE pro | EMPREINTE 1111 | project=p-2 no tuto
#1 SON Son : rien ne joue.
#1 > touche 1 1
#2 ROUTE tab_Sons | MODE pro | EMPREINTE 2222 | project=p-2 no tuto
#2 SON Son : rien ne joue.
#2 FIN : fin
"""

REPORT_A = """```
siege: a | profil: enfant de 8 ans | lang: fr | device: phone | font: 100 | mode: simple
mission: padlive | buts atteints: 1 sur 2
hesitations:
  - ecran: 3 | cherchais: le bouton pour jouer | regarde: en haut
surprise: aucune
abandon: jamais
defauts:
  - ecran: 4 | cible: « Klaxon » | geste: touche
    attendu: un son | obtenu: rien
    symptome: rien
    gravite: grave | bloque: non
  - ecran: 1 | cible: REC | geste: touche
    attendu: enregistrer | obtenu: rien
    symptome: incompris
    gravite: mineur | bloque: non
```
"""

REPORT_B = """siege: b | profil: DJ amateur | lang: de | device: tablet8 | font: 130 | mode: pro
mission: padlive | buts atteints: 0 sur 2
defauts:
  - ecran: 2 | cible: Klaxon | geste: touche
    attendu: un son | obtenu: rien
    symptome: rien
    gravite: bloquant | bloque: oui
"""

REPORT_SOUND = """siege: c | profil: ingé son | lang: fr | device: phone | font: 100 | mode: pro
defauts:
  - ecran: 1 | cible: Master | geste: touche
    attendu: propre | obtenu: le son est mauvais
    symptome: rien
    gravite: grave | bloque: non
"""


def write(path, text):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(text)


def make_round(d):
    a = os.path.join(d, "a")
    write(os.path.join(a, "start.txt"), "mission=padlive\ngestes.max=6\n")
    write(os.path.join(a, "journal.txt"), JOURNAL_A)
    cmds = {1: "touche 10 10", 2: "touche 100 600", 3: "glisse 10 900 10 300", 4: "touche 500 40", 5: "retour", 6: "attends 2", 7: "touche 300 300", 8: "touche 1 1"}
    for n, c in cmds.items():
        write(os.path.join(a, f"cmd-{n}.txt"), c)
    for n in range(1, 9):
        write(os.path.join(a, f"sound-{n}.txt"), "Son : rien ne joue." if n != 3 else "Son : rien ne joue.\nLe pad 5 (« Klaxon ») joue une fois.")
    write(os.path.join(a, "etat", "resume.json"), json.dumps({
        "projects": [{"id": "p-1", "name": "Pad Live", "parts": 0, "seconds": 0, "stars": [2], "voice_pad": False, "audio_clips": 0}],
        "stem_sets": 0, "shared": ["perf.m4a"], "prefs": {"simpleMode": True},
    }))
    write(os.path.join(a, "rapport.md"), REPORT_A)
    b = os.path.join(d, "b")
    write(os.path.join(b, "start.txt"), "mission=premier-morceau\n")
    write(os.path.join(b, "journal.txt"), JOURNAL_B)
    write(os.path.join(b, "cmd-1.txt"), "touche 1 1")
    write(os.path.join(b, "cmd-2.txt"), "fin")
    write(os.path.join(b, "etat", "resume.json"), json.dumps({
        "projects": [{"id": "p-2", "name": "Mon son", "parts": 4, "seconds": 150.0}], "stem_sets": 0, "shared": [], "prefs": {"simpleMode": False},
    }))
    write(os.path.join(b, "rapport-b.txt"), REPORT_B)
    write(os.path.join(d, "rapport-c.md"), REPORT_SOUND)


def run(*args):
    r = subprocess.run([sys.executable, "-I", *args], capture_output=True, text=True)
    assert r.returncode == 0, r.stdout + r.stderr
    return r.stdout


def check(cond, what):
    if not cond:
        print("FAIL:", what)
        sys.exit(1)


def main():
    # A CI runner has no git identity; the toy repositories (and fusion-equipes.sh run on them) commit.
    for k, v in (("GIT_AUTHOR_NAME", "bench"), ("GIT_AUTHOR_EMAIL", "bench@example.invalid"),
                 ("GIT_COMMITTER_NAME", "bench"), ("GIT_COMMITTER_EMAIL", "bench@example.invalid")):
        os.environ.setdefault(k, v)
    with tempfile.TemporaryDirectory() as d:
        make_round(d)
        # The seat's measures and its mission, read in its state.
        run(os.path.join(HERE, "seat-metrics.py"), os.path.join(d, "a"))
        with open(os.path.join(d, "a", "mesures.json"), encoding="utf-8") as f:
            a = json.load(f)
        m = a["mesures"]
        check(m["gestes"] == 6, f"6 gestures, the wait aside: {m['gestes']}")
        check(m["gestes_premier_son"] == 2, f"first sound after 2 gestures (the pad, screen 3): {m['gestes_premier_son']}")
        check(m["gestes_premier_partage"] == 6, f"shared at the 6th gesture: {m['gestes_premier_partage']}")
        check(m["touchers_a_vide"] == 1 and m["touchers_desactives"] == 1, f"one empty touch, one disabled: {m}")
        check(m["retours"] == 1 and m["retours_immediats"] == 1, f"one back, right after arriving: {m}")
        check(m["ecrans_revisites"] == 1, f"padlive revisited once after the help: {m['ecrans_revisites']}")
        check(m["defilements_sans_toucher"] == 0, "the swipe was followed by a touch")
        check(m["appels_aide"] == 1 and m["gels"] == 1, f"one help, one stall: {m}")
        check(m["moteur_absent"] == 0, f"no native call missing in a's journal: {m}")
        check(m["abandon"].startswith("abandon : budget"), f"abandoned on the budget: {m['abandon']}")
        check(a["mission"] == "padlive" and a["resultat"] == "partielle", f"padlive: first sound in 2 gestures, not 1: {a['resultat']} {a['pourquoi']}")
        out = run(os.path.join(HERE, "seat-metrics.py"), os.path.join(d, "a"), "--mission", "defi")
        check("mission=reussie" in out, "two stars: the challenge succeeded")
        out = run(os.path.join(HERE, "seat-metrics.py"), os.path.join(d, "b"))
        check("mission=partielle" in out, "a long song, never shared: partial")
        out = run(os.path.join(HERE, "seat-metrics.py"), os.path.join(d, "b"), "--mission", "simple")
        check("mission=non" in out, "in Pro: the « Mode simple » mission failed")

        # The fusion: « Klaxon »/« rien » seen by a (screen 4: padlive) and by b (screen 2: tab_Sons) are two
        # routes; a's screen-1 REC is another key. The sound report is rejected.
        base = os.path.join(d, "base.tsv")
        with open(base, "w", encoding="utf-8") as f:
            f.write("cle\tetat\tvu\tnote\npadlive|rec|incompris\tvoulu\ttour-0\t\n")
        text = run(os.path.join(HERE, "fuse-reports.py"), d, "--base", base, "--maj-base", "--tour", "tour-1")
        lines = text.splitlines()
        check(len(lines) <= 60, "60 lines at most")
        check("c#1 (jugement sonore)" in text, "the sound judgment set aside, that defect only:\n" + text)
        check(any("[nouveau] bloquant bloque ×1 (b#2) tab_Sons · « klaxon » · rien" in l for l in lines), "b's blocking key first:\n" + text)
        check(any("[nouveau] grave ×1 (a#4) padlive · « klaxon » · rien" in l for l in lines), "a's key:\n" + text)
        check(any("[voulu]" in l and "« rec »" in l for l in lines), "a known key keeps its state:\n" + text)
        check(lines[1].startswith("3 siège(s), 3 grappe(s) : 2 nouvelle(s), ") and ", 1 autre(s) état(s) de la base (voulu : 1) ;" in lines[1], "the summary:\n" + text)
        with open(base, encoding="utf-8") as f:
            added = f.read()
        check("tab_Sons|klaxon|rien\tnouveau" in added and added.count("\n") == 4, "the new keys added to the base:\n" + added)
        # A second run: nothing new any more, and the two seats' same key (when on the same route) fuses.
        text = run(os.path.join(HERE, "fuse-reports.py"), d, "--base", base, "--tour", "tour-2")
        check(" : 0 nouvelle(s), " in text, "the keys are known now, at the next round:\n" + text)
        text = run(os.path.join(HERE, "fuse-reports.py"), d, "--base", base, "--tour", "tour-1")
        check(" : 2 nouvelle(s), " in text, "fused again, the same round still calls them new:\n" + text)
        with open(os.path.join(d, "b", "journal.txt"), "w", encoding="utf-8") as f:
            f.write(JOURNAL_B.replace("#1 ROUTE tab_Sons", "#1 ROUTE padlive"))
        text = run(os.path.join(HERE, "fuse-reports.py"), d, "--base", base)
        check("×2 (a#4, b#2) padlive · « klaxon » · rien" in text and "; 1 vue(s) par ≥ 2 sièges" in text, "the same key fused:\n" + text)
        # Banc fiable 2.1: --maj-base adds the round to a known key; the next round sees it « déjà vu ».
        run(os.path.join(HERE, "fuse-reports.py"), d, "--base", base, "--maj-base", "--tour", "tour-7")
        with open(base, encoding="utf-8") as f:
            text_base = f.read()
        check("padlive|klaxon|rien\tnouveau\ttour-0," in text_base or "padlive|klaxon|rien\tnouveau\t" in text_base, "the key is in the base:\n" + text_base)
        check("tour-7" in [l for l in text_base.splitlines() if l.startswith("padlive|klaxon|rien")][0], "its round added:\n" + text_base)
        text = run(os.path.join(HERE, "fuse-reports.py"), d, "--base", base, "--tour", "tour-8")
        check("[déjà vu (" in text and "padlive · « klaxon »" in text, "seen at an earlier round, never fixed: « déjà vu »:\n" + text)
        missions_of_round_1(d)
    with tempfile.TemporaryDirectory() as d:
        fusion_v2(d)
    with tempfile.TemporaryDirectory() as d:
        bench_guards(d)
    with tempfile.TemporaryDirectory() as d:
        banc7_launcher_messages(d)
    with tempfile.TemporaryDirectory() as d:
        last_screen_image_after_waits(d)
    with tempfile.TemporaryDirectory() as d:
        image_refused_while_the_seat_goes_on(d)
    with tempfile.TemporaryDirectory() as d:
        banc7_stamp_reason(d)
    with tempfile.TemporaryDirectory() as d:
        banc7_budget_and_launcher_stall(d)
    with tempfile.TemporaryDirectory() as d:
        stamp_needs_green_summary(d)
        quarantine_needs_its_message(d)
        fingerprint_stable(d)
    with tempfile.TemporaryDirectory() as d:
        chantier(d)
        judge_criteria(d)
        open_app_proof(d)
        rule_c_adversarial(d)
        red_seen_in_a_run(d)
        judge_topic_pairs(d)
        replayed_pairs(d)
        named_pairs(d)
        judge_reads_any_bytes(d)
        one_red_several_greens(d)
        closed_red_same_lot_only(d)
        red_seen_regularises(d)
        red_seen_other_tests_only(d)
        juge8_controls(d)
        juge8_controls_second(d)
        replay_backticks(d)
        replay_exact_name(d)
        mutated_red(d)
        replay_window(d)
        replay_python(d)
        mutated_bench_helper(d)
        red_seen_bench_test(d)
        red_seen_review_line(d)
        known_defect_lifted(d)
        known_defect_lifted_needs_a_red(d)
        owner_trials(d)
        pad_timing_verdicts(d)
        engine_proof(d)
        expected_classes(d)
        skipped_class(d)
        judge_refuses_unsealed_summary(d)
        proof_must_run(d)
        portal(d)
        review_rows(d)
        replays_keep_their_selftest(d)
        fusion_forged(d)
        toy_batch_is_its_own(d)
        ci_state_reads_every_job(d)
        ci_state_without_gh(d)
        portal_queue(d)
        portal_traces(d)
        zone_report(d)
        portal_recomputes(d)
        known_skips_bounded(d)
        mark_fixed(d)
        seat_exit(d)
        seat_exit_anchored(d)
        native_missing(d)
        first_screen(d)
        export_figures_are_the_benchs(d)
        corrections_by_target(d)
    with tempfile.TemporaryDirectory() as d:
        seats_from_ids(d)
    with tempfile.TemporaryDirectory() as d:
        one_language_tour(d)
    with tempfile.TemporaryDirectory() as d:
        niveaux_levels(d)
    with tempfile.TemporaryDirectory() as d:
        comebacks(d)
    with tempfile.TemporaryDirectory() as d:
        header_counts(d)
    with tempfile.TemporaryDirectory() as d:
        element_field(d)
    with tempfile.TemporaryDirectory() as d:
        curve_scales(d)
    with tempfile.TemporaryDirectory() as d:
        same_button(d)
    with tempfile.TemporaryDirectory() as d:
        fixed_button_comeback(d)
    with tempfile.TemporaryDirectory() as d:
        measured_numbers(d)
    with tempfile.TemporaryDirectory() as d:
        empty_cases(d)
    with tempfile.TemporaryDirectory() as d:
        verdict_without_state(d)
    with tempfile.TemporaryDirectory() as d:
        promises_of_one_seat(d)
    print("ultra bench scripts: OK")


REPORT_BUTTONS = """siege: a | profil: ado | lang: fr | device: phone | font: 100 | mode: simple
defauts:
  - geste: 2 | ecran.vu: 3 | cible: Klaxon | geste.type: touche
    attendu: un son | obtenu: rien
    symptome: rien
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 4 | ecran.vu: 5 | cible: ? | geste.type: touche
    attendu: l'aide | obtenu: rien
    symptome: rien
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 7 | ecran.vu: 8 | cible: REC | geste.type: touche
    attendu: enregistrer | obtenu: rien
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
"""


def same_button(d):
    """Banc fiable 2.4 / PLAN-RESTE 6.4: « même bouton (tour-N) » when the same real button was reported at an earlier
    round under another route or symptom (N = the earliest such round), a candidate shown without fusion; a button
    known only at this round or a later one stays « nouveau »; a navigation tag or a generic button (tuto_do, *_back)
    never makes one."""
    write(os.path.join(d, "lotA", "a", "journal.txt"), JOURNAL_A)
    write(os.path.join(d, "lotA", "a", "rapport.md"), REPORT_BUTTONS)
    base = os.path.join(d, "base.tsv")
    write(base, "cle\tetat\tvu\tnote\n"
                "mixer|padlive_pad_4|perdu\tnouveau\ttour-3,tour-2\t\n"   # the button, elsewhere, at rounds 2 and 3
                "settings|help_padlive|rien\tnouveau\ttour-5\t\n"         # this round only
                "live|padlive_rec|lent\tnouveau\ttour-6\t\n")             # a later round
    text = run(os.path.join(HERE, "fuse-reports.py"), d, "--base", base, "--tour", "tour-5")
    check("[même bouton (tour-2)] mineur ×1 (A/a#2) padlive · « padlive_pad_4 » · rien" in text, "the earliest earlier round:\n" + text)
    check("[nouveau] mineur ×1 (A/a#4) padlive · « help_padlive » · rien" in text, "known at this round only: new:\n" + text)
    check("[nouveau] mineur ×1 (A/a#7) padlive · « padlive_rec » · incompris" in text, "known at a later round only: new:\n" + text)
    check(", 1 même bouton (tour-2 : 1), " in text, "counted in the header:\n" + text)
    # A generic button (the tutorial's « Je le fais » does a different thing at each step) and a navigation tag.
    write(os.path.join(d, "lotA", "a", "journal.txt"), JOURNAL_A.replace("#2 DOIGT padlive_pad_4 « Klaxon »", "#2 DOIGT tuto_do « Je le fais »")
          .replace("#4 DOIGT help_padlive « ? »", "#4 DOIGT tab_Sons « Sons »"))
    write(base, "cle\tetat\tvu\tnote\nmixer|tuto_do|perdu\tnouveau\ttour-1\t\nmixer|tab_Sons|perdu\tnouveau\ttour-1\t\n")
    text = run(os.path.join(HERE, "fuse-reports.py"), d, "--base", base, "--tour", "tour-5")
    check("[nouveau] mineur ×1 (A/a#2) padlive · « tuto_do » · rien" in text, "a generic button is no « même bouton »:\n" + text)
    check("[nouveau] mineur ×1 (A/a#4) padlive · « ? » · rien" in text, "a navigation tag is never the target:\n" + text)
    check(", 0 même bouton, " in text, "none counted:\n" + text)


def fixed_button_comeback(d):
    """PLAN-RESTE 6.2: A d #21 of round 5 (T1-22, Mes projets) was lost by rule v1: its key changed (another route,
    another symptom), so it was only a « même bouton ». A « même bouton » whose button was « corrigé » at an earlier
    round is a « revient ? » candidate; a reader confirms it (« revient ») or refuses it (back to « même bouton »);
    a button fixed at this round or later, or never fixed, stays « même bouton »."""
    write(os.path.join(d, "lotA", "a", "journal.txt"), JOURNAL_A)
    write(os.path.join(d, "lotA", "a", "rapport.md"), REPORT_BUTTONS)
    base = os.path.join(d, "base.tsv")
    write(base, "cle\tetat\tvu\tnote\tcorrige_au\n"
                "mixer|padlive_pad_4|perdu\tcorrigé\ttour-2\tT2-01\ttour-2\n"      # fixed at round 2: a candidate at round 5
                "settings|help_padlive|perdu\tcorrigé\ttour-3\tT5-01\ttour-5\n")   # fixed at round 5 itself: not one
    text = run(os.path.join(HERE, "fuse-reports.py"), d, "--base", base, "--tour", "tour-5")
    check("[revient ?] mineur ×1 (A/a#2) padlive · « padlive_pad_4 » · rien" in text, "the same button, fixed before: a candidate:\n" + text)
    check("[même bouton (tour-3)] mineur ×1 (A/a#4) padlive · « help_padlive » · rien" in text, "fixed at this round: no candidate:\n" + text)
    check(", 1 candidat(s) « revient ? » " in text, "counted as a candidate:\n" + text)
    write(os.path.join(d, "revient.tsv"), "tour\tcle\trevient\ntour-5\tpadlive|padlive_pad_4|rien\toui\n")
    text = run(os.path.join(HERE, "fuse-reports.py"), d, "--base", base, "--tour", "tour-5")
    check("[revient] mineur ×1 (A/a#2)" in text, "confirmed by a reader:\n" + text)
    write(os.path.join(d, "revient.tsv"), "tour\tcle\trevient\ntour-5\tpadlive|padlive_pad_4|rien\tnon\n")
    text = run(os.path.join(HERE, "fuse-reports.py"), d, "--base", base, "--tour", "tour-5")
    check("[même bouton (tour-2)] mineur ×1 (A/a#2)" in text, "refused by a reader: the same button, another defect:\n" + text)


def measured_numbers(d):
    """PLAN-RESTE 6.4: tableau-de-bord.py's measured(), on a repository, a docs folder and a round made here: the
    uncommitted files, the round's reviews (the bench's own aside, « corrigé » rows aside), the fix commits of the
    round's eq/ branches without a test, the lots not played, the seats played and cut by the bench; a folder of
    reviews that does not exist gives no number (never a 0)."""
    sys.path.insert(0, HERE)
    tb = __import__("tableau-de-bord")
    repo = os.path.join(d, "repo")
    os.makedirs(repo)

    def git(*a):
        subprocess.run(["git", "-C", repo, "-c", "user.name=t", "-c", "user.email=t@t", *a], check=True, capture_output=True)
    git("init", "-q", "-b", "main")
    write(os.path.join(repo, "README"), "x")
    git("add", "README")
    git("commit", "-q", "-m", "start")
    git("checkout", "-q", "-b", "eq/tour-9-zone1")
    write(os.path.join(repo, "app", "src", "main", "A.kt"), "a")
    git("add", "app")
    git("commit", "-q", "-m", "a fix without a test")
    write(os.path.join(repo, "app", "src", "main", "B.kt"), "b")
    write(os.path.join(repo, "app", "src", "test", "BTest.kt"), "t")
    git("add", "app")
    git("commit", "-q", "-m", "a fix with its test")
    write(os.path.join(repo, "note.txt"), "left behind")
    docs = os.path.join(d, "docs")
    write(os.path.join(docs, "tour-9-zone1-relecture.md"),
          "| # | Gravité | Quoi | État |\n|---|---|---|---|\n| 1 | grave | x | corrigé |\n| 2 | grave | y | ouvert |\n| 3 | bloquant | z | ouvert |\n")
    write(os.path.join(docs, "tour-9-banc-relecture.md"), "| 4 | grave | w | ouvert |\n")
    tour = os.path.join(d, "tour-9")
    write(os.path.join(tour, "sieges.tsv"), "lot\tsiege\tlang\nA\ta\tfr\nA\tb\tfr\nA\tc\tfr\nB\ta\tfr\n")
    write(os.path.join(tour, "lotA", "a", "mesures.json"), json.dumps({"mesures": {"fin": "fin", "gels": 0}}))
    write(os.path.join(tour, "lotA", "b", "mesures.json"), json.dumps({"mesures": {"fin": "banc : rien ne change", "gels": 0}}))
    write(os.path.join(tour, "lotA", "c", "mesures.json"), json.dumps({"mesures": {"fin": "fin", "gels": 2}}))
    m = tb.measured(tour, "tour-9", root=repo, docs=docs)
    check(m.get("fichiers_non_commites") == 1, f"one file left behind: {m}")
    # Dry run 7.6 (casse 3): what the portal writes just before its traces' commit (its trace folder, the index line of
    # docs/DECISIONS.md, named in PS_PORTAIL_ECRIT) is not « work left »: its dashboard said 2 files uncommitted.
    write(os.path.join(repo, "docs", "audits", "ultra", "portail", "2026-11-10-tour-9-zone0", "fusion.txt"), "fusion: y\n")
    write(os.path.join(repo, "docs", "DECISIONS.md"), "# Décisions\n")
    git("add", "docs")
    git("commit", "-q", "-m", "an earlier merge's traces")
    write(os.path.join(repo, "docs", "audits", "ultra", "portail", "2026-11-11-tour-9-zone1", "fusion.txt"), "fusion: x\n")
    write(os.path.join(repo, "docs", "DECISIONS.md"), "# Décisions\n- lot zone1\n")
    os.environ["PS_PORTAIL_ECRIT"] = "docs/audits/ultra/portail/2026-11-11-tour-9-zone1 docs/DECISIONS.md"
    try:
        m = tb.measured(tour, "tour-9", root=repo, docs=docs)
    finally:
        del os.environ["PS_PORTAIL_ECRIT"]
    check(m.get("fichiers_non_commites") == 1, f"the portal's own files being committed are not left behind: {m}")
    m = tb.measured(tour, "tour-9", root=repo, docs=docs)
    check(m.get("fichiers_non_commites") == 3, f"outside the portal they are: {m}")
    check(m.get("relecture_graves") == 1 and m.get("relecture_bloquants") == 1, f"the review's open rows, the bench's review aside: {m}")
    check(m.get("corrections_sans_test") == 1, f"one fix commit without a test on eq/tour-9-*: {m}")
    check(m.get("lots_non_joues") == 1 and m.get("sieges_joues") == 3 and m.get("sieges_coupes_par_le_banc") == 2,
          f"lot B not played; 3 seats played, 2 cut (the bench's end, a freeze): {m}")
    m = tb.measured(tour, "tour-9", root=repo, docs=os.path.join(d, "nowhere"))
    check("relecture_graves" not in m and "relecture_bloquants" not in m, f"no reviews folder: unknown, not 0: {m}")


def empty_cases(d):
    """PLAN-RESTE 6.5: condition I's « cases vides » by program: the screens of docs/CARTE-CODE.md (their page tags in
    carte-ecrans.tsv) that no journal of the round reaches (a route's page, tab or dialogue), and the screens the « œil
    neuf » pass (§12.11, the round's ecrans-oeil-neuf.txt) did not analyse; no map: no number (never a 0). Every screen
    of the real map is a tag of the app (a renamed screen fails here, not silently in the dashboard)."""
    sys.path.insert(0, HERE)
    tb = __import__("tableau-de-bord")
    docs = os.path.join(d, "docs")
    write(os.path.join(docs, "carte-ecrans.tsv"), "# carte\necran\tfichier\nlaunch\tA/onboarding/LaunchChoice.kt\n"
          "mixer\tA/mixer/MixerScreen.kt\nprojects\tA/projects/ProjectsScreen.kt\nwizard\tA/library/WizardScreen.kt\n"
          "recette\tA/recette/RecetteScreen.kt\n")
    tour = os.path.join(d, "tour-9")
    write(os.path.join(tour, "lotA", "a", "journal.txt"), "#1 ROUTE launch | MODE simple | EMPREINTE a\n#2 ROUTE mixer/tab_Mix | MODE pro\n")
    write(os.path.join(tour, "lotA", "b", "journal.txt"), "#1 ROUTE dialogue:wizard | MODE simple\n#2 ROUTE dialogue:« Mes projets » | MODE simple\n")
    m = tb.measured(tour, "tour-9", root=d, docs=docs)
    check(m.get("cases_vides") == 2, f"projects and recette reached by no journal (« Mes projets » in words is no tag): {m}")
    check(m.get("ecrans_non_analyses") == 5, f"no « œil neuf » list: 5 screens not analysed: {m}")
    write(os.path.join(tour, "ecrans-oeil-neuf.txt"), "# analysés\nlaunch\nmixer\nwizard\n")
    m = tb.measured(tour, "tour-9", root=d, docs=docs)
    check(m.get("ecrans_non_analyses") == 2 and m.get("ecrans_vides_noms") == "projects, recette",
          f"two screens left by the pass, named: {m}")
    m = tb.measured(tour, "tour-9", root=d, docs=os.path.join(d, "nowhere"))
    check("cases_vides" not in m and "ecrans_non_analyses" not in m, f"no map: unknown, not 0: {m}")
    real = os.path.join(HERE, "..", "..", "docs", "audits", "ultra", "carte-ecrans.tsv")
    screens = [l.split("\t")[0] for l in open(real, encoding="utf-8").read().splitlines() if l.strip() and not l.startswith(("#", "ecran\t"))]
    app = ""
    for root_dir, _, files in os.walk(os.path.join(HERE, "..", "..", "app", "src", "main", "java")):
        for f in files:
            if f.endswith(".kt"):
                app += open(os.path.join(root_dir, f), encoding="utf-8").read()
    missing = [s for s in screens if f'"{s}"' not in app]
    check(len(screens) >= 30 and not missing, f"every screen of the map is a tag of the app ({len(screens)}): missing {missing}")


REPORT_V2_GRAVES = """siege: a | profil: ado | lang: fr | device: phone | font: 100 | mode: simple
defauts:
  - geste: 2 | ecran.vu: 3 | cible: Klaxon | geste.type: touche
    attendu: un son | obtenu: rien
    symptome: rien
    gravite: mission-impossible | revu: non | banc?: non | promesse: -
  - geste: 4 | ecran.vu: 5 | cible: ? | geste.type: touche
    attendu: l'aide | obtenu: rien
    symptome: rien
    gravite: contourne-en-5-gestes | revu: oui: ecran 6 | banc?: non | promesse: -
  - geste: 7 | ecran.vu: 8 | cible: REC | geste.type: touche
    attendu: tout de suite | obtenu: 40 s
    symptome: lent
    gravite: contourne-en-5-gestes | revu: oui: ecran 8 | banc?: temps | promesse: -
"""


def curve_scales(d):
    """PLAN-RESTE 6.4 (META-AUDIT-2 §2): the convergence curve says each round's scale (v1 = the tester's word,
    v2 = the consequence) and gives two graves columns: declared by the testers / confirmed (kept grave by the fusion:
    redone by the tester, not the bench's doubt nor a « banc » verdict); a change of scale between two rounds is
    written, since their graves do not compare."""
    write(os.path.join(d, "tour-4", "lotA", "a", "journal.txt"), JOURNAL_A)
    write(os.path.join(d, "tour-4", "lotA", "a", "rapport.md"), REPORT_A)
    write(os.path.join(d, "tour-5", "lotA", "a", "journal.txt"), JOURNAL_A)
    write(os.path.join(d, "tour-5", "lotA", "a", "rapport.md"), REPORT_V2_GRAVES)
    base = os.path.join(d, "base.tsv")
    write(base, "cle\tetat\tvu\tnote\n")
    verdicts = os.path.join(d, "verdicts.tsv")
    write(verdicts, "tour\titem\tcle\tverdict\tpreuve_appli\tgarde_banc\ttelephone\tcommit\n")
    board = run(os.path.join(HERE, "tableau-de-bord.py"), os.path.join(d, "tour-4"), os.path.join(d, "tour-5"), "--base", base, "--verdicts", verdicts)
    check("| tour | sieges | fiches | fiches_par_siege | echelle | graves_declares_par_siege | graves_confirmes_par_siege | grappes |" in board,
          "the curve's columns:\n" + board)
    check("| tour-4 | 1 | 2 | 2.0 | v1 | 1.0 | 1.0 |" in board, "v1: one grave by the tester's word, kept:\n" + board)
    check("| tour-5 | 1 | 3 | 3.0 | v2 | 3.0 | 1.0 |" in board,
          "v2: three graves by the consequence, one kept (a mission-impossible not redone, a « banc? » card):\n" + board)
    check("Changement d'échelle entre tour-4 et tour-5 (v1 → v2)" in board, "the change of scale is written:\n" + board)


JOURNAL_DIALOG = """#0 SIEGE lang=fr device=phone font=100 mode=simple
#1 ROUTE dialogue:part_header_menu | MODE simple | EMPREINTE aaaa | project=p-1 no tuto
#1 SON Son : rien ne joue.
#1 > touche 10 10
#1 DOIGT bouton « Partie C »
#2 ROUTE dialogue:part_header_menu | MODE simple | EMPREINTE bbbb | project=p-1 no tuto
#2 SON Son : rien ne joue.
#2 FIN : fin
"""


def element_field(d):
    """PLAN-RESTE 6.4 (rest of banc fiable 2.4): a card's « element: » (the testTag under the finger, written by newer
    benches) is the key's target when the journal gives no button (a dialogue, a navigation tag), instead of the free
    text, so a French and a Hindi seat fuse; a navigation tag as element is ignored; the element is a button for
    « même bouton »."""
    card = ("siege: {s} | profil: p | lang: {l} | device: phone | font: 100 | mode: simple\n"
            "defauts:\n"
            "  - geste: 1 | ecran.vu: 2 | cible: {c}{e} | geste.type: touche\n"
            "    attendu: la partie C | obtenu: reste sur A\n"
            "    symptome: rien\n"
            "    gravite: contourne-en-5-gestes | revu: oui: ecran 2 | banc?: non | promesse: -\n")
    for seat, lang, cible, element in (("a", "fr", "Partie C", " | element: part_pick_2"), ("b", "hi", "पार्ट: C", " | element: part_pick_2"),
                                       ("c", "fr", "Partie C", ""), ("d", "fr", "Partie C", " | element: tab_Sons")):
        write(os.path.join(d, "lotA", seat, "journal.txt"), JOURNAL_DIALOG)
        write(os.path.join(d, "lotA", seat, "rapport.md"), card.format(s=seat, l=lang, c=cible, e=element))
    base = os.path.join(d, "base.tsv")
    write(base, "cle\tetat\tvu\tnote\nparts|part_pick_2|perdu\tnouveau\ttour-2\t\n")
    text = run(os.path.join(HERE, "fuse-reports.py"), d, "--base", base, "--tour", "tour-6")
    check("[même bouton (tour-2)] grave ×2 (A/a#1, A/b#1) dialogue:part_header_menu · « part_pick_2 » · rien" in text,
          "the element is the target (two languages, one key) and a button for « même bouton »:\n" + text)
    check("[nouveau] grave ×2 (A/c#1, A/d#1) dialogue:part_header_menu · « partie c » · rien" in text,
          "no element, or a navigation tag as element: the free text stays the target:\n" + text)
    check(text.splitlines()[1].startswith("4 siège(s), 2 grappe(s) : "), "two clusters:\n" + text)


REPORT_STATES = """siege: a | profil: ado | lang: fr | device: phone | font: 100 | mode: simple
defauts:
  - geste: 2 | ecran.vu: 3 | cible: Klaxon | geste.type: touche
    attendu: un son | obtenu: rien
    symptome: rien
    gravite: contourne-en-5-gestes | revu: oui: ecran 6 | banc?: non | promesse: -
  - geste: 4 | ecran.vu: 5 | cible: ? | geste.type: touche
    attendu: l'aide du Pad Live | obtenu: rien
    symptome: rien
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 4 | ecran.vu: 5 | cible: ? | geste.type: touche
    attendu: « Aide » | obtenu: « ? »
    symptome: texte-faux
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 7 | ecran.vu: 8 | cible: REC | geste.type: touche
    attendu: enregistrer | obtenu: rien
    symptome: incompris
    gravite: finition | revu: non | banc?: non | promesse: -
  - geste: 7 | ecran.vu: 8 | cible: REC | geste.type: touche
    attendu: tout de suite | obtenu: 40 s
    symptome: lent
    gravite: finition | revu: non | banc?: temps | promesse: -
  - geste: 2 | ecran.vu: 3 | cible: Klaxon | geste.type: touche
    attendu: propre | obtenu: le son est mauvais
    symptome: rien
    gravite: finition | revu: non | banc?: non | promesse: -
"""


def header_counts(d):
    """PLAN-RESTE 6.4: the fusion's header counts apart, as a partition of the clusters, the new ones, those seen
    before (by round), the same button (by round), the comebacks, the bench's doubts and the base's other states, and
    the cards set aside (sound judgments); « nouvelle » no longer includes a « même bouton » cluster."""
    write(os.path.join(d, "lotA", "a", "journal.txt"), JOURNAL_A)
    write(os.path.join(d, "lotA", "a", "rapport.md"), REPORT_STATES)
    base = os.path.join(d, "base.tsv")
    write(base, "cle\tetat\tvu\tnote\n"
                "padlive|padlive_pad_4|rien\tnouveau\ttour-1\t\n"
                "settings|help_padlive|perdu\tnouveau\ttour-2\t\n"
                "padlive|help_padlive|texte-faux\tvoulu\ttour-3\t\n")  # the button's earliest round stays tour-2
    text = run(os.path.join(HERE, "fuse-reports.py"), d, "--base", base, "--tour", "tour-5")
    head = text.splitlines()[1]
    check(head.startswith("1 siège(s), 5 grappe(s) : 1 nouvelle(s), 1 déjà vue(s) (tour-1 : 1), 1 même bouton (tour-2 : 1), "),
          "new, seen before and same button counted apart, by round:\n" + head)
    check(", 0 qui revien(nen)t (confirmé par un lecteur), 0 candidat(s) « revient ? »" in head, "comebacks and candidates:\n" + head)
    check(", 1 [banc?] (" in head and ", 1 autre(s) état(s) de la base (voulu : 1) ;" in head, "the bench's doubts and the base's states:\n" + head)
    check("; 1 fiche(s) rejetée(s) (jugement sonore) ;" in head and "Écartés : A/a#2 (jugement sonore)." in head, "the rejected cards:\n" + head)
    check("[même bouton (tour-2)]" in text and "[déjà vu (tour-1)]" in text and "[banc?]" in text, "the states themselves:\n" + text)


def comebacks(d):
    """Review of session 2: « revient ? » only at a round after the fix, confirmed by a reader in revient.tsv; a v1 card
    whose symptom is a state of the screen keeps the screen's route and its own target (not the previous gesture's button)."""
    tour = os.path.join(d, "tour-4", "lotA", "a")
    os.makedirs(tour)
    write(os.path.join(tour, "journal.txt"), JOURNAL_A)
    write(os.path.join(tour, "rapport.md"), REPORT_A.replace("symptome: incompris", "symptome: texte-coupe"))
    rnd = os.path.dirname(os.path.dirname(tour))
    base = os.path.join(d, "base.tsv")
    write(base, "cle\tetat\tvu\tnote\tcorrige_au\npadlive|klaxon|rien\tcorrigé\ttour-2\tn° 1\ttour-3\n")
    text = run(os.path.join(HERE, "fuse-reports.py"), rnd, "--base", base, "--tour", "tour-4")
    check("[revient ?] grave ×1 (A/a#4) padlive · « klaxon » · rien" in text, "fixed at round 3, seen at round 4: a candidate:\n" + text)
    check("padlive · « rec » · affichage" in text, "a screen's state keeps the screen and its target, not the previous button:\n" + text)
    text = run(os.path.join(HERE, "fuse-reports.py"), rnd, "--base", base, "--tour", "tour-3")
    check("[nouveau] grave ×1 (A/a#4) padlive · « klaxon »" in text, "fixed at round 3, seen at round 3: that round's own defect:\n" + text)
    write(os.path.join(d, "revient.tsv"), "tour\tcle\trevient\ntour-4\tpadlive|klaxon|rien\toui\n")
    text = run(os.path.join(HERE, "fuse-reports.py"), rnd, "--base", base, "--tour", "tour-4")
    check("[revient] grave ×1 (A/a#4)" in text and ", 1 qui revien(nen)t (confirmé par un lecteur), " in text, "confirmed by a reader:\n" + text)
    write(os.path.join(d, "revient.tsv"), "tour\tcle\trevient\ntour-4\tpadlive|klaxon|rien\tnon\n")
    text = run(os.path.join(HERE, "fuse-reports.py"), rnd, "--base", base, "--tour", "tour-4")
    check("[nouveau] grave ×1 (A/a#4)" in text, "refused by a reader: another defect:\n" + text)


def niveaux_levels(d):
    """Lot « niveaux » (PLAN-NIVEAUX): the four level missions read the saved project (« reussie » on a holding one,
    « non » and what is missing on a failing one); fabrique asks each seat its level; the dashboard counts per level."""
    import shutil
    fixtures = os.path.join(HERE, "oracles-niveaux")
    for mission in ("mon-morceau", "boucle-imposee", "projet-vide", "pistes-separees"):
        for case, want in (("tient", "mission=reussie"), ("ne-tient-pas", "mission=non")):
            seat = os.path.join(d, mission, case)
            shutil.copytree(os.path.join(fixtures, mission, case), seat)
            out = run(os.path.join(HERE, "seat-metrics.py"), seat, "--mission", mission)
            check(want in out, f"{mission}/{case}: {want}:\n" + out)
            got = json.load(open(os.path.join(seat, "mesures.json"), encoding="utf-8"))
            if case == "ne-tient-pas":
                check("manque" in got["pourquoi"], f"{mission}: the missing goal is said: {got['pourquoi']}")
            check(got.get("niveau") in ("2", "3", "4"), f"{mission}/{case}: the seat's level copied into mesures.json: {got.get('niveau')}")
    # Tour 18 (seat Ff): « Je pars de zéro » with a style is still an empty project (its style gives a tempo, the Guide has
    # no start): it is the one judged, not the small song beside it; it is no song of the assistant's either.
    seat = os.path.join(d, "projet-vide", "avec-style")
    shutil.copytree(os.path.join(fixtures, "projet-vide", "tient"), seat)
    mine = os.path.join(seat, "etat", "projects", "p1", "project.json")
    styled = json.load(open(mine, encoding="utf-8"))
    styled.update(name="Vide au style", style="lofi", guide={"start": ""})
    write(mine, json.dumps(styled))
    other = json.load(open(os.path.join(fixtures, "projet-vide", "ne-tient-pas", "etat", "projects", "p1", "project.json"), encoding="utf-8"))
    write(os.path.join(seat, "etat", "projects", "projet-1", "project.json"), json.dumps(other))
    out = run(os.path.join(HERE, "seat-metrics.py"), seat, "--mission", "projet-vide")
    check("mission=reussie" in out and "Vide au style" in out, "an empty project with a style is judged:\n" + out)
    out = run(os.path.join(HERE, "seat-metrics.py"), seat, "--mission", "mon-morceau")
    check("aucun morceau de l'assistant" in out, "a style alone is not the assistant's song:\n" + out)
    for start in ("song", "first"):
        styled["guide"] = {"start": start}
        write(mine, json.dumps(styled))
        out = run(os.path.join(HERE, "seat-metrics.py"), seat, "--mission", "projet-vide")
        check("Vide au style" not in out, f"the assistant's song ({start}) is not an empty project:\n" + out)
    # Fabrique: a level per seat, « libre » none, « reprendre » kept out of round 8.
    tour = os.path.join(d, "tour-9")
    os.makedirs(tour)
    fab = os.path.join(HERE, "fabrique-sieges.py")
    def refused(row, words):
        write(os.path.join(tour, "sieges-proposes.tsv"), row)
        r = subprocess.run([sys.executable, "-I", fab, tour], capture_output=True, text=True)
        check(r.returncode != 0 and all(w in r.stdout + r.stderr for w in words), f"refused {words}:\n" + r.stdout + r.stderr)
    refused("A\ta\tfr\tphone\t100\tsimple\t-\tpadlive\t40\tEnfant\tP006\n", ["Aa", "niveau"])
    refused("A\ta\tfr\tphone\t100\tsimple\t-\tpadlive\t40\tEnfant\tP006\t7\n", ["Aa", "niveau"])
    refused("A\ta\tfr\tphone\t100\tsimple\t-\tlibre\t40\tEnfant\tP006\t2\n", ["Aa", "libre"])
    refused("A\ta\tfr\tphone\t100\tsimple\t-\treprendre\t40\tEnfant\tP006\t2\n", ["Aa", "reprendre", "tour 8"])
    write(os.path.join(tour, "sieges-proposes.tsv"),
          "A\ta\tfr\tphone\t100\tpro\t-\tboucle-imposee\t80\tPro\tP006\t4\n"
          "A\tb\tfr\tphone\t100\tsimple\t-\tlibre\t40\tCurieux\tP006\n"
          "A\tc\ten\tphone\t100\tsimple\t-\tlibre\t40\tCurieux\tP006\tX\n")
    run(fab, tour)
    check("niveau=4" in open(os.path.join(tour, "lotA", "a", "start.txt"), encoding="utf-8").read(), "start.txt carries the level")
    check(os.path.isfile(os.path.join(tour, "lotA", "a", "boucle.json")), "the imposed loop's sheet is in the seat")
    check("The loop to rebuild" in open(os.path.join(tour, "briefs", "Aa.txt"), encoding="utf-8").read(), "the brief says the loop")
    tsv = open(os.path.join(tour, "sieges.tsv"), encoding="utf-8").read().splitlines()
    check(tsv[0].endswith("\tniveau") and tsv[1].endswith("\t4"), "sieges.tsv keeps the level:\n" + "\n".join(tsv))
    # The dashboard: one row per level, a libre seat fills none.
    for s, (result, help_) in {"a": ("reussie", 0), "b": ("reussie", 1), "c": ("non", 0)}.items():
        write(os.path.join(tour, "lotA", s, "mesures.json"), json.dumps(
            {"resultat": result, "mission": "x", "mesures": {"gestes": 10, "gestes_premier_son": 3, "appels_aide": help_}}))
    write(os.path.join(tour, "lotA", "a", "rapport.md"), "symptome: surprise\nsymptome: incompris\n- ecran: 2 | vu: BPM | attendu: tempo\n")
    write(os.path.join(tour, "sieges.tsv"), "lot\tsiege\tlang\tdevice\tfont\tmode\toptions\tmission\tgestes\tprofil\tpromesses\tniveau\n"
          "A\ta\tfr\tphone\t100\tpro\t-\tboucle-imposee\t80\tPro\tP006\t4\n"
          "A\tb\tfr\tphone\t100\tsimple\t-\tlibre\t40\tCurieux\tP006\t\n"
          "A\tc\tfr\tphone\t100\tsimple\t-\tpadlive\t40\tCurieux\tP006\t0\n")
    sys.path.insert(0, HERE)
    try:
        rows = __import__("tableau-de-bord").levels(tour, docs=d)
    finally:
        sys.path.remove(HERE)
    check(len(rows) == 5 and [r[0][0] for r in rows] == list("01234"), f"one row per level 0 to 4: {rows}")
    check(rows[4][1:5] == (1, 1, 0, "0") and rows[4][7:] == (1, 2), f"the pro seat: alone, a surprise, two words: {rows[4]}")
    check(rows[0][1:5] == (1, 0, 0, "1"), f"the curious seat blocked: {rows[0]}")
    check(sum(r[1] for r in rows) == 2, f"the libre seat fills no row: {rows}")


def seats_from_ids(d):
    """Banc fiable 2.3: a seat's promises from catalogue ids and free texts; an id twice is refused."""
    tour = os.path.join(d, "tour-9")
    os.makedirs(tour)
    write(os.path.join(tour, "sieges-proposes.tsv"),
          "A\ta\tfr\tphone\t100\tsimple\t-\tpadlive\t40\tEnfant\tP006 ; libre: le pad 2 sonne\t1\n")
    out = run(os.path.join(HERE, "fabrique-sieges.py"), tour)
    check("1 sièges" in out, out)
    brief = open(os.path.join(tour, "briefs", "Aa.txt"), encoding="utf-8").read()
    check("id=P006 | « Pad Live · NOUVEAU" in brief and "id=t9-Aa-1 | le pad 2 sonne" in brief, "ids resolved:\n" + brief)
    check("P006 ; t9-Aa-1" in open(os.path.join(tour, "sieges.tsv"), encoding="utf-8").read(), "sieges.tsv keeps the ids")
    write(os.path.join(tour, "sieges-proposes.tsv"), "A\ta\tfr\tphone\t100\tsimple\t-\tpadlive\t40\tEnfant\tP006 ; P6\t1\n")
    r = subprocess.run([sys.executable, "-I", os.path.join(HERE, "fabrique-sieges.py"), tour], capture_output=True, text=True)
    check(r.returncode != 0 and "twice" in (r.stdout + r.stderr), "the same id twice is refused")
    # PLAN-RESTE 6.4: more than 5 promises is refused, naming the seat (it used to truncate to 5 without a word).
    write(os.path.join(tour, "sieges-proposes.tsv"), "A\ta\tfr\tphone\t100\tsimple\t-\tpadlive\t40\tEnfant\tP001 ; P002 ; P003 ; P004 ; P005 ; libre: le pad 2 sonne\t1\n")
    r = subprocess.run([sys.executable, "-I", os.path.join(HERE, "fabrique-sieges.py"), tour], capture_output=True, text=True)
    check(r.returncode != 0 and "Aa: 6 promises, 5 at most" in (r.stdout + r.stderr), "6 promises are refused, the seat named:\n" + r.stdout + r.stderr)
    write(os.path.join(tour, "sieges-proposes.tsv"), "A\ta\tfr\tphone\t100\tsimple\t-\tpadlive\t40\tEnfant\tP001 ; P002 ; P003 ; P004 ; P005\t1\n")
    out = run(os.path.join(HERE, "fabrique-sieges.py"), tour)
    check("1 sièges" in out and open(os.path.join(tour, "briefs", "Aa.txt"), encoding="utf-8").read().count("  - id=") == 5, "5 promises pass whole")


def one_language_tour(d):
    """ULTRA-P0-A (rest): a round whose seats all have the same language is refused (the app's other languages never
    tried); one seat alone may have any."""
    tour = os.path.join(d, "tour-9")
    os.makedirs(tour)
    fab = os.path.join(HERE, "fabrique-sieges.py")
    write(os.path.join(tour, "sieges-proposes.tsv"),
          "A\ta\tfr\tphone\t100\tsimple\t-\tpadlive\t40\tEnfant\tP006\t1\n"
          "A\tb\tfr\ttablet\t130\tpro\t-\tlibre\t40\tCurieux\tP006\tX\n")
    r = subprocess.run([sys.executable, "-I", fab, tour], capture_output=True, text=True)
    check(r.returncode != 0 and "langue" in (r.stdout + r.stderr) and "fr" in (r.stdout + r.stderr),
          "two seats, both in French: refused, naming the language:\n" + r.stdout + r.stderr)
    check(not os.path.exists(os.path.join(tour, "sieges.tsv")), "a refused round writes no sieges.tsv")
    write(os.path.join(tour, "sieges-proposes.tsv"),
          "A\ta\tfr\tphone\t100\tsimple\t-\tpadlive\t40\tEnfant\tP006\t1\n"
          "A\tb\tja\ttablet\t130\tpro\t-\tlibre\t40\tCurieux\tP006\tX\n")
    check("2 sièges" in run(fab, tour), "two languages pass")
    write(os.path.join(tour, "sieges-proposes.tsv"), "A\ta\tfr\tphone\t100\tsimple\t-\tpadlive\t40\tEnfant\tP006\t1\n")
    check("1 sièges" in run(fab, tour), "one seat alone passes")


def banc7_budget_and_launcher_stall(d):
    """Round 6, lot banc7 (point 6): « 120 gestes ne suffisent pas pour atteindre le « Bravo » » (D a, H a: budget gone at
    chapter 7/15); a whole tutorial needs about 250. And the launcher's Gradle queue killed a lot after 20 min without
    output (PS_STALL_MIN) although a seat may wait 30 min for its tester's next gesture (timeout.minutes=30)."""
    tour = os.path.join(d, "tour-9")
    os.makedirs(tour)
    write(os.path.join(tour, "sieges-proposes.tsv"), "D\ta\tfr\tphone\t100\tsimple\t-\ttuto-facile\t120\tDébutant\tlibre: le tuto se finit\t1\n")
    r = subprocess.run([sys.executable, "-I", os.path.join(HERE, "fabrique-sieges.py"), tour], capture_output=True, text=True)
    check(r.returncode != 0 and "Da" in (r.stdout + r.stderr) and "250" in (r.stdout + r.stderr),
          "a whole tutorial with 120 gestures is refused, naming the seat and the 250 it needs:\n" + r.stdout + r.stderr)
    write(os.path.join(tour, "sieges-proposes.tsv"), "D\ta\tfr\tphone\t100\tsimple\t-\ttuto-facile\t250\tDébutant\tlibre: le tuto se finit\t1\n")
    run(os.path.join(HERE, "fabrique-sieges.py"), tour)
    check("gestes.max=250" in open(os.path.join(tour, "lotD", "a", "start.txt"), encoding="utf-8").read(), "250 gestures pass")
    # The launcher: its Gradle queue waits longer than the longest seat's timeout (its own watchdog ends a silent seat first).
    root = os.path.join(d, "fake-root")
    os.makedirs(os.path.join(root, "scripts", "bench"))
    import shutil
    shutil.copy(os.path.join(HERE, "..", "human-tester.sh"), os.path.join(root, "scripts", "human-tester.sh"))
    seen = os.path.join(d, "stall.txt")
    fakes = {"tampon.sh": "#!/usr/bin/env bash\nexit 0\n", "gradle-file.sh": f"#!/usr/bin/env bash\necho \"${{PS_STALL_MIN:-unset}}\" > {seen}\n",
             "sortie-de-siege.py": "import sys\n"}
    for name, text in fakes.items():
        write(os.path.join(root, "scripts", "bench", name), text)
        os.chmod(os.path.join(root, "scripts", "bench", name), 0o755)
    lot = os.path.join(d, "lotS")
    write(os.path.join(lot, "a", "start.txt"), "lang=fr\ntimeout.minutes=30\n")
    write(os.path.join(lot, "b", "start.txt"), "lang=fr\ntimeout.minutes=45\n")
    env = {k: v for k, v in os.environ.items() if k != "PS_STALL_MIN"}
    r = subprocess.run(["bash", os.path.join(root, "scripts", "human-tester.sh"), lot], capture_output=True, text=True, env=env, timeout=60)
    stall = open(seen).read().strip() if os.path.exists(seen) else "(gradle-file not reached) " + r.stderr
    check(stall.isdigit() and int(stall) > 45, "the launcher's queue waits longer than the longest seat timeout (45 min): " + stall)


def banc7_launcher_messages(d):
    """Round 6, lot banc7 (point 8): a seat never waits 15 min for a bench that was not started (E9: « L'appli ne s'est
    pas ouverte (15 min) » at the first « regarde » of four seats)."""
    lot = os.path.join(d, "banc7", "lotQ")
    seat = os.path.join(lot, "c")
    write(os.path.join(seat, "start.txt"), "lang=fr\n")
    act = os.path.join(HERE, "..", "human-act.py")
    # Point 8: no bench running for this lot, nothing on screen yet: told at once what to start.
    try:
        r = subprocess.run([sys.executable, "-I", act, seat, "regarde"], capture_output=True, text=True, timeout=30)
        said, code = r.stdout + r.stderr, r.returncode
    except subprocess.TimeoutExpired:
        said, code = "(no answer after 30 s)", None
    check(code == 1 and "scripts/human-tester.sh" in said and lot in said,
          "a seat with no bench running is told at once to start scripts/human-tester.sh <lot>:\n" + said)
    # The bench running (its marker names a live process): the seat waits for its first screen as before (no early refusal).
    write(os.path.join(lot, ".banc-en-cours"), f"{os.getpid()}\n")
    try:
        r = subprocess.run([sys.executable, "-I", act, seat, "regarde"], capture_output=True, text=True, timeout=3)
        waited = False
    except subprocess.TimeoutExpired:
        waited = True
    check(waited, "with the bench running, « regarde » waits for the first screen instead of refusing")
    # A marker left by a bench that died (no such process) is no bench running.
    write(os.path.join(lot, ".banc-en-cours"), "999999999\n")
    r = subprocess.run([sys.executable, "-I", act, seat, "regarde"], capture_output=True, text=True, timeout=30)
    check(r.returncode == 1 and "scripts/human-tester.sh" in r.stdout, "a dead bench's marker is not a bench running:\n" + r.stdout)


def banc7_stamp_reason(d):
    """Round 6, lot banc7 (point 7): the stamp refused because the seats' start.txt changed since the self-test says so,
    and what to do (seat E c and E11: a bare « No green self-test for this code »)."""
    lot = os.path.join(d, "banc7", "lotQ")
    write(os.path.join(lot, "c", "start.txt"), "lang=fr\n")
    # Point 7: the stamp refused because the seats' start.txt changed since the self-test says so, and what to do.
    tampon = os.path.join(HERE, "tampon.sh")
    fp = os.path.join(d, "banc7", "fp.txt")
    write(fp, subprocess.run([tampon, "empreinte"], capture_output=True, text=True, check=True).stdout)
    green_lot(lot)
    subprocess.run([tampon, "ecris", lot, fp], check=True)
    check(subprocess.run([tampon, "verifie", lot]).returncode == 0, "the lot's fresh stamp fits")
    write(os.path.join(lot, "a", "start.txt"), "lang=de\n")
    r = subprocess.run([tampon, "verifie", lot], capture_output=True, text=True)
    check(r.returncode != 0 and "start.txt" in r.stderr and "selftest.sh" in r.stderr,
          "a stamp refused for the seats' start.txt says so, and to run the self-test with only the seats to play:\n" + r.stderr)
    tester = os.path.join(HERE, "..", "human-tester.sh")
    r = subprocess.run(["bash", tester, lot], capture_output=True, text=True, timeout=120)
    check(r.returncode == 3 and "start.txt" in r.stderr, "the launcher passes the stamp's reason on:\n" + r.stderr)


def image_refused_while_the_seat_goes_on(d):
    """Tour 8, lot banc9 (point d): the last screen's image is given only once « fin » is played or the seat ended. An
    image asked at turn n while the seat goes on (its last command a touch, no fin.txt) stays refused, cap reached."""
    act = os.path.join(HERE, "..", "human-act.py")
    seat = os.path.join(d, "controle", "banc9", "a")
    write(os.path.join(seat, "start.txt"), "lang=fr\n")
    for k in range(1, 6):
        write(os.path.join(seat, f"cmd-{k}.txt"), "touche 100 200")
    write(os.path.join(seat, "images.txt"), "1\n2\n")
    write(os.path.join(seat, "turn"), "6")
    write(os.path.join(seat, "cmd-6.txt"), "touche 100 200")
    from PIL import Image
    Image.new("RGB", (40, 80), (20, 20, 20)).save(os.path.join(seat, "screen-6.png"))
    out = run(act, seat, "regarde", "image")
    check("Plafond" in out and "écran 6" not in out, "the seat goes on: the image of screen 6 stays refused:\n" + out)
    check("6" not in read_lines(os.path.join(seat, "images.txt")), "a refused image is not counted:\n" + out)


def read_lines(path):
    with open(path, encoding="utf-8") as f:
        return [l.strip() for l in f if l.strip()]


def last_screen_image_after_waits(d):
    """Tour 7, control tuto2 (seat e): six touches, two images looked at, then four « attends » and « fin ». The image of
    the screen reached was refused (« attends » is not a gesture) and the seat ended without it. The last screen's image
    is allowed once the seat ends, whatever the cap; before that, the refusal says so."""
    act = os.path.join(HERE, "..", "human-act.py")
    seat = os.path.join(d, "controle", "tuto2", "e")
    write(os.path.join(seat, "start.txt"), "lang=fr\n")
    for k in range(1, 7):
        write(os.path.join(seat, f"cmd-{k}.txt"), "touche 100 200")
    for k in range(7, 11):
        write(os.path.join(seat, f"cmd-{k}.txt"), "attends 2")
    write(os.path.join(seat, "images.txt"), "2\n3\n")
    write(os.path.join(seat, "turn"), "11")
    from PIL import Image
    Image.new("RGB", (40, 80), (20, 20, 20)).save(os.path.join(seat, "screen-11.png"))
    out = run(act, seat, "regarde", "image")
    check("Plafond" in out and "fin" in out.split("Plafond", 1)[1], "while playing, the cap holds and says the last screen's image comes with « fin »:\n" + out)
    write(os.path.join(seat, "cmd-11.txt"), "fin")
    out = run(act, seat, "regarde", "image")
    check("écran 11" in out and "Plafond" not in out, "« fin » played: the last screen's image is given:\n" + out)
    write(os.path.join(seat, "fin.txt"), "fin du test")
    os.remove(os.path.join(seat, "cmd-11.txt"))
    write(os.path.join(seat, "images.txt"), "2\n3\n")
    out = run(act, seat, "regarde", "image")
    check("écran 11" in out and "Plafond" not in out, "the seat ended by the bench (budget): the last screen's image is given:\n" + out)


def bench_guards(d):
    """Banc fiable 1.2 and 1.3: the self-test's verdict test by test, and every bench answer naming its seat."""
    act = os.path.join(HERE, "..", "human-act.py")
    seat = os.path.join(d, "lotE", "c")
    os.makedirs(seat)
    write(os.path.join(seat, "start.txt"), "lang=fr\n")
    write(os.path.join(seat, "turn"), "1")
    write(os.path.join(seat, "screen-1.txt"), "Écran 1 : Que veux-tu faire ?")
    out = run(act, seat, "regarde")
    check(out.startswith("Siège lotE/c · écran 1\n"), "the answer names its seat first:\n" + out)
    stray = os.path.join(d, "helper", "c")
    os.makedirs(stray)
    write(os.path.join(stray, "start.txt"), "lang=fr\n")
    r = subprocess.run([sys.executable, "-I", act, stray, "regarde"], capture_output=True, text=True)
    check(r.returncode == 2 and "Siège refusé" in r.stdout, "a folder outside …/lot<X>/<a-f>/ is refused:\n" + r.stdout)

    # The stamp written by selftest.sh is the one human-tester.sh recognises (clean tree: the empty diff line kept).
    tampon = os.path.join(HERE, "tampon.sh")
    fp = os.path.join(d, "fp.txt")
    write(fp, subprocess.run([tampon, "empreinte"], capture_output=True, text=True, check=True).stdout)
    green_lot(d)
    subprocess.run([tampon, "ecris", d, fp], check=True)
    check(subprocess.run([tampon, "verifie", d]).returncode == 0, "a fresh stamp fits this code:\n" + open(os.path.join(d, "selftest.ok")).read())
    other = os.path.join(d, "autre-lot")
    os.makedirs(other)
    import shutil
    shutil.copy(os.path.join(d, "selftest.ok"), other)
    check(subprocess.run([tampon, "verifie", other]).returncode != 0, "a stamp copied to another lot is refused (external audit)")
    os.makedirs(os.path.join(d, "z"))
    write(os.path.join(d, "z", "start.txt"), "lang=de\n")
    check(subprocess.run([tampon, "verifie", d]).returncode != 0, "a lot whose seats changed is refused")
    os.remove(os.path.join(d, "z", "start.txt"))
    with open(os.path.join(d, "selftest.ok"), "w") as f:
        f.write("0000000000000000000000000000000000000000\n\n")
    check(subprocess.run([tampon, "verifie", d]).returncode != 0, "a stamp of another commit does not")

    verdict = os.path.join(HERE, "selftest-verdict.py")
    res = os.path.join(d, "results")
    os.makedirs(res)
    quarantine = os.path.join(d, "q.txt")
    write(quarantine, "# none\n")
    summary = os.path.join(d, "resume.txt")

    def results(cases):
        write(os.path.join(res, "TEST-x.xml"), "<testsuite>" + cases + "</testsuite>")
        r = subprocess.run([sys.executable, "-I", verdict, res, quarantine, summary], capture_output=True, text=True)
        with open(summary, encoding="utf-8") as f:
            return r.returncode, f.read()

    green = '<testcase classname="a.BenchOneTest" name="plays"/>'
    red = '<testcase classname="a.Tour3RenameIdleTest" name="renames"><failure message="timeout"/></testcase>'
    skipped = '<testcase classname="a.BenchTwoTest" name="mic"><skipped message="no microphone on Robolectric"/></testcase>'
    code, text = results(green + skipped)
    check("sauté : BenchTwoTest#mic : no microphone on Robolectric" in text, "the skip's reason is listed:\n" + text)
    code, text = results(green + red)
    check(code == 1 and "rouge : Tour3RenameIdleTest#renames : timeout" in text, "one red forbids the lot:\n" + text)
    write(quarantine, "Tour3RenameIdleTest#renames | order-dependent | 2026-11-08 | banc | attendu : timeout\n")
    code, text = results(green + red)
    check(code == 0 and "quarantaine rouge : Tour3RenameIdleTest#renames" in text, "a quarantined red lets it pass, named:\n" + text)
    code, text = results("")
    check(code == 1, "no test run at all is never green")
    # Review of session 1: a class expected but without results (its run never ran) is red; so is a failed Gradle run
    # with no red test to show.
    expected = os.path.join(d, "attendus.txt")
    write(expected, "BenchOneTest\nTour3RenameIdleTest\n")
    write(quarantine, "# none\n")
    write(os.path.join(res, "TEST-x.xml"), "<testsuite>" + green + "</testsuite>")
    r = subprocess.run([sys.executable, "-I", verdict, res, quarantine, summary, expected], capture_output=True, text=True)
    text = open(summary, encoding="utf-8").read()
    check(r.returncode == 1 and "rouge : Tour3RenameIdleTest#* : aucun résultat" in text, "an expected class that never ran:\n" + text)
    write(expected, "BenchOneTest\n")
    failed = os.path.join(d, "echecs.txt")
    write(failed, "renommage\n")
    r = subprocess.run([sys.executable, "-I", verdict, res, quarantine, summary, expected, failed], capture_output=True, text=True)
    text = open(summary, encoding="utf-8").read()
    check(r.returncode == 1 and "gradle:renommage" in text, "a failed Gradle run without a red test:\n" + text)
    # PLAN-RESTE 4.3: judged pass by pass: the « renommage » pass failed in Gradle with no red of its own while the
    # « banc » pass has a quarantined red: still red (the quarantine of one pass never covers another).
    os.remove(os.path.join(res, "TEST-x.xml"))
    write(os.path.join(res, "banc", "TEST-b.xml"), "<testsuite>" + green + red + "</testsuite>")
    os.makedirs(os.path.join(res, "renommage"))
    write(quarantine, "Tour3RenameIdleTest#renames | order-dependent | 2026-11-08 | banc | attendu : timeout\n")
    r = subprocess.run([sys.executable, "-I", verdict, res, quarantine, summary, expected, failed], capture_output=True, text=True)
    text = open(summary, encoding="utf-8").read()
    check(r.returncode == 1 and "gradle:renommage" in text, "a failed pass is red even with a quarantined red elsewhere:\n" + text)


GREEN_CASE = '<testcase classname="a.BenchOneTest" name="plays"/>'


def expected_cases(root=None):
    """One green testcase for each class the self-test expects (selftest-attendus.py, of root or of this repository)."""
    args = [sys.executable, "-I", os.path.join(HERE, "selftest-attendus.py")] + (["--root", root] if root else [])
    names = [l.split()[1] for l in subprocess.run(args, capture_output=True, text=True).stdout.splitlines() if len(l.split()) == 2]
    return "".join(f'<testcase classname="{n}" name="sealedRun"/>' for n in names)


def green_lot(lot, cases=GREEN_CASE, every_class=True):
    """A lot whose self-test ran: its JUnit results (one pass; every class the self-test expects ran, unless
    every_class is False) and the summary selftest-verdict.py makes of them, with the lines selftest.sh adds (the
    machine, the code tested: P3)."""
    write(os.path.join(lot, "junit", "banc", "TEST-x.xml"), "<testsuite>" + cases + (expected_cases() if every_class else "") + "</testsuite>")
    resume = os.path.join(lot, "selftest-resume.txt")
    subprocess.run([sys.executable, "-I", os.path.join(HERE, "selftest-verdict.py"), os.path.join(lot, "junit"),
                    os.path.join(HERE, "selftest-quarantaine.txt"), resume], capture_output=True, text=True)
    code = subprocess.run(["bash", os.path.join(HERE, "tampon.sh"), "code"], capture_output=True, text=True).stdout.strip()
    with open(resume, "a", encoding="utf-8") as f:
        f.write("machine : 50 Go disque, 8 Go mémoire, 0 démon(s), 0 orphelin\n")
        f.write(f"code testé : {code}\n")
    return resume


def stamp_needs_green_summary(d):
    """Audit « banc crédible » 2, P2: `tampon.sh ecris` refuses a lot without a green self-test summary (no summary, a
    red one, one that its JUnit results do not give), and the stamp seals that summary and those results: `verifie`
    recomputes both (and the verdict of the results) and refuses a lot where either changed."""
    tampon = os.path.join(HERE, "tampon.sh")
    lot = os.path.join(d, "tampon-p2", "lotT")
    write(os.path.join(lot, "a", "start.txt"), "lang=fr\n")
    fp = os.path.join(d, "tampon-p2", "fp.txt")
    write(fp, subprocess.run([tampon, "empreinte"], capture_output=True, text=True, check=True).stdout)
    stamp = os.path.join(lot, "selftest.ok")

    def ecris():
        if os.path.exists(stamp):
            os.remove(stamp)
        r = subprocess.run([tampon, "ecris", lot, fp], capture_output=True, text=True)
        return r.returncode == 0 and os.path.isfile(stamp)

    def verifie():
        return subprocess.run([tampon, "verifie", lot], capture_output=True, text=True).returncode == 0

    check(not ecris(), "no self-test summary: no stamp (the audit's forge: ecris without any test)")
    resume = green_lot(lot, GREEN_CASE + '<testcase classname="a.BenchTwoTest" name="mic"><failure message="no"/></testcase>')
    check(not ecris(), "a red summary: no stamp:\n" + open(resume, encoding="utf-8").read())
    resume = green_lot(lot)
    with open(resume, "a", encoding="utf-8") as f:
        f.write("vert : BenchAddedByHandTest#guards\n")
    check(not ecris(), "a summary its JUnit results do not give (a line added by hand): no stamp")
    # Review of the lot (M4): one green line of XML, its summary made by the verdict (the lot names no expected class):
    # the classes the self-test expects are read again from the sources, not from the lot.
    resume = green_lot(lot, every_class=False)
    check(not ecris(), "results of one test where the self-test expects its classes: no stamp")
    resume = green_lot(lot)
    check(ecris() and verifie(), "a green summary of its results: stamped, and the stamp fits:\n" + open(stamp, encoding="utf-8").read())
    with open(resume, "a", encoding="utf-8") as f:
        f.write("vert : BenchAddedByHandTest#guards\n")
    check(not verifie(), "a summary changed after the stamp is refused")
    resume = green_lot(lot)
    check(ecris() and verifie(), "stamped again")
    write(os.path.join(lot, "junit", "banc", "TEST-y.xml"), "<testsuite>" + GREEN_CASE.replace("plays", "other") + "</testsuite>")
    check(not verifie(), "results changed after the stamp are refused")


def quarantine_needs_its_message(d):
    """Audit « banc crédible » 2, P6: a test in quarantine is excused only for its known cause: the line names the
    message expected (« attendu : <texte> »); a failure whose message does not hold it is red, and so is a quarantined
    failure whose line names no message. The real quarantine names one on every line."""
    verdict = os.path.join(HERE, "selftest-verdict.py")
    res = os.path.join(d, "quarantaine", "results")
    quarantine = os.path.join(d, "quarantaine", "q.txt")
    summary = os.path.join(d, "quarantaine", "resume.txt")
    green = '<testcase classname="a.BenchOneTest" name="plays"/>'

    def judge(message, line):
        write(quarantine, line)
        write(os.path.join(res, "TEST-x.xml"), "<testsuite>" + green + '<testcase classname="a.Tour3RenameIdleTest" name="renames">'
              f'<failure message="{message}"/></testcase></testsuite>')
        r = subprocess.run([sys.executable, "-I", verdict, res, quarantine, summary], capture_output=True, text=True)
        with open(summary, encoding="utf-8") as f:
            return r.returncode, f.read()

    line = "Tour3RenameIdleTest#renames | order-dependent | 2026-11-08 | banc | attendu : no project's ⋮\n"
    code, text = judge("IllegalStateException: no project's ⋮ in Mes projets", line)
    check(code == 0 and "quarantaine rouge : Tour3RenameIdleTest#renames" in text, "the known cause is excused:\n" + text)
    code, text = judge("java.lang.NullPointerException: tout autre chose", line)
    check(code == 1 and "rouge : Tour3RenameIdleTest#renames" in text and "message inattendu" in text, "another cause is red:\n" + text)
    code, text = judge("IllegalStateException: no project's ⋮ in Mes projets", "Tour3RenameIdleTest#renames | order-dependent | 2026-11-08 | banc\n")
    check(code == 1 and "sans message attendu" in text, "a quarantine line without its message excuses nothing:\n" + text)
    with open(os.path.join(HERE, "selftest-quarantaine.txt"), encoding="utf-8") as f:
        real = [l for l in f.read().splitlines() if l.strip() and not l.startswith("#")]
    check(all(re.search(r"\|\s*attendu\s*:\s*\S", l) for l in real), "every real quarantine line names its message:\n" + "\n".join(real))


def fingerprint_stable(d):
    """The code's fingerprint (tampon.sh empreinte) does not move when git abbreviates object names differently: git
    lengthens its short names as the object store grows (the bench's own `tampon.sh code` adds objects), and a
    self-test of this lot went red « le code a changé pendant le selftest » with no change at all."""
    root = os.path.join(d, "empreinte")
    with open(os.path.join(HERE, "tampon.sh"), encoding="utf-8") as f:
        write(os.path.join(root, "scripts", "bench", "tampon.sh"), f.read())
    write(os.path.join(root, "app", "x.kt"), "a\n")
    git_toy(root, "init", "-q")
    git_toy(root, "add", "app", "scripts")
    git_toy(root, "commit", "-q", "-m", "toy")
    write(os.path.join(root, "app", "x.kt"), "b\n")

    def fp(abbrev):
        e = dict(os.environ, GIT_CONFIG_COUNT="1", GIT_CONFIG_KEY_0="core.abbrev", GIT_CONFIG_VALUE_0=str(abbrev))
        return subprocess.run(["bash", os.path.join(root, "scripts", "bench", "tampon.sh"), "empreinte"], capture_output=True, text=True, env=e).stdout

    check(fp(7) == fp(12), "the fingerprint is the same whatever git's short names:\n" + fp(7) + fp(12))


REPORT_V2 = """siege: a | profil: ado-ko | lang: ko | device: phone | font: 100 | mode: simple
mission: padlive | buts: son,partie,partage
promesse: id=padlive_hint | texte: 한 번 터치로 소리가 나요 | ecran: 2 | tenue: non | pourquoi: rien ne sonne
hesitations:
  - ecran: 1 | cherchais: la cible du jeu | regarde: en haut
incidents-banc:
  - geste: 5 | attente: 70 | vu: le banc n'a pas rendu d'écran
defauts:
  - geste: 2 | ecran.vu: 3 | cible: 경적 | geste.type: touche
    attendu: un son | obtenu: rien
    symptome: promesse
    gravite: grave | revu: non | banc?: non | promesse: padlive_hint
  - geste: 1 | ecran.vu: 2 | cible: 全部止める | geste.type: touche
    attendu: tout s'arrête | obtenu: rien
    symptome: rien
    gravite: grave | revu: oui: ecran 6 | banc?: non | promesse: -
"""

REPORT_V2_FR = """siege: b | profil: parent | lang: fr | device: phone | font: 100 | mode: simple
defauts:
  - geste: 2 | ecran.vu: 3 | cible: Klaxon | geste.type: touche
    attendu: un son | obtenu: rien
    symptome: rien
    gravite: grave | revu: oui: ecran 4 | banc?: non | promesse: -
"""


def fusion_v2(d):
    """Template v2: the key is the journal's tag at the gesture cited, the same for a Korean and a French seat; non-Latin
    targets are kept; a hesitation that says « cible » is no defect; promises and bench incidents are listed; a key
    « corrigé » in the base comes back as [revient], a « banc » verdict seen again as [banc contredit]."""
    for seat, report in (("a", REPORT_V2), ("b", REPORT_V2_FR)):
        write(os.path.join(d, "lotA", seat, "journal.txt"), JOURNAL_A)
        write(os.path.join(d, "lotA", seat, "rapport.md"), report)
    base = os.path.join(d, "base.tsv")
    write(base, "cle\tetat\tvu\tnote\npadlive|padlive_pad_4|rien\tcorrigé\ttour-3\t\n")
    verdicts = os.path.join(d, "verdicts.tsv")
    write(verdicts, "tour\titem\tcle\tverdict\tpreuve_appli\tgarde_banc\ttelephone\tcommit\n"
                    "tour-3\t2\tpadlive|全部止める|rien\tbanc\tX\tY\t-\tabc\n")
    text = run(os.path.join(HERE, "fuse-reports.py"), d, "--base", base, "--verdicts", verdicts)
    check("[revient ?] grave ×2 (A/a#2, A/b#2) padlive · « padlive_pad_4 » · rien" in text, "a Korean and a French seat, one key, back (a candidate):\n" + text)
    check("« 全部止める »" in text and "[banc contredit ?]" in text, "non-Latin target kept, bench verdict contradicted (a candidate):\n" + text)
    check(text.splitlines()[1].startswith("2 siège(s), 2 grappe(s) : "), "the hesitation saying « cible » is no defect:\n" + text)
    promises = open(os.path.join(d, "promesses.tsv"), encoding="utf-8").read()
    check("A/a\tpadlive_hint\t" in promises and "\tnon\t" in promises, "the promise listed:\n" + promises)
    incidents = open(os.path.join(d, "incidents-banc.tsv"), encoding="utf-8").read()
    check("A/a\t5\t70" in incidents, "the bench incident listed:\n" + incidents)
    check(os.path.isfile(os.path.join(d, "clusters-complet.md")), "every cluster kept in clusters-complet.md")
    # The dashboard: computed from the same files; a missing number never meets a condition.
    write(os.path.join(d, "hors-banc.tsv"), "ci_build\tvert\nci_emulateur\trouge\nrecette_points_rouges\t0\n")
    board = run(os.path.join(HERE, "tableau-de-bord.py"), d, "--base", base, "--verdicts", verdicts)
    check("| A | Items ≥ grave côté appli, non tranchés ou non faits | 2 | 0 | non |" in board, "A counts the two graves without a verdict of this round:\n" + board)
    check("| H |" in board and "vert/rouge, 0" in board and "| G |" in board and "?, ?, ?, " in board, "H read, G unknown but the uncommitted files (measured):\n" + board)
    check("Arrêt de l'audit possible : non" in board, "no stop on one round:\n" + board)
    # Banc fiable 1.6: an item « corrigé » in verdicts.tsv no longer counts in A; a « banc? » card ≥ medium without its
    # verdict line makes B « ? ».
    name = os.path.basename(os.path.normpath(d))
    with open(verdicts, "a", encoding="utf-8") as f:
        f.write(f"{name}\tx\tpadlive|padlive_pad_4|rien\tappli\tT\t-\t-\tdef\tcorrigé\n")
    lines = open(verdicts, encoding="utf-8").read().splitlines()
    lines[0] += "\tetat"
    lines[1] += "\touvert"
    write(verdicts, "\n".join(lines) + "\n")
    board = run(os.path.join(HERE, "tableau-de-bord.py"), d, "--base", base, "--verdicts", verdicts)
    check("| A | Items ≥ grave côté appli, non tranchés ou non faits | 1 | 0 | non |" in board, "the fixed item left A:\n" + board)
    check("; 0 | ≤ 2, prouvés ; 0 |" in board, "no « banc? » card yet:\n" + board)
    write(os.path.join(d, "lotA", "c", "journal.txt"), JOURNAL_A)
    write(os.path.join(d, "lotA", "c", "rapport.md"), REPORT_V2_FR.replace("siege: b", "siege: c").replace("Klaxon", "Pad Live").replace("geste: 2", "geste: 4").replace("banc?: non", "banc?: son"))
    board = run(os.path.join(HERE, "tableau-de-bord.py"), d, "--base", base, "--verdicts", verdicts)
    check("; 1 | ≤ 2, prouvés ; 0 | ? |" in board, "a « banc? » card without verdict: B unknown:\n" + board)
    # Judged « appli » by the bench team, that « banc? » cluster counts in A again (review of session 1).
    with open(verdicts, "a", encoding="utf-8") as f:
        f.write(f"{name}\ty\tpadlive|help_padlive|rien\tappli\tT\t-\t-\t-\touvert\n")
    board = run(os.path.join(HERE, "tableau-de-bord.py"), d, "--base", base, "--verdicts", verdicts)
    check("| A | Items ≥ grave côté appli, non tranchés ou non faits | 2 | 0 | non |" in board, "the judged « banc? » counts in A:\n" + board)
    check("; 0 | ≤ 2, prouvés ; 0 |" in board, "and no longer waits for a verdict in B:\n" + board)


def chantier(d):
    """verifie-chantier.py (PLAN-RESTE 4.0): a « banc » line without a Bench* guard, a Bench* test given as
    the app's proof, a missing method, a @KnownDefect nobody cites and a checklist item nobody cites are gaps."""
    root = judge_root(d, "chantier")
    ultra = os.path.join(root, "docs", "audits", "ultra")
    resume = os.path.join(root, "selftest-resume.txt")
    script = os.path.join(HERE, "verifie-chantier.py")
    seal_resume(root, resume)
    out = run(script, "--root", root, "--sans-git", "--resume", resume)
    check("chantier : 0 écarts" in out, "a clean work: 0 gap\n" + out)
    bad = (JUDGE_HEAD + "t\tA\tk1\tm\tappli\touvert\tBenchFooTest#guardsIt\t-\trecette tel-01\t-\tn\t-\n"
           "t\tB\tk2\tm\tbanc\touvert\t-\t-\t-\t-\tn\t-\n"
           "t\tC\tk3\tm\tappli\touvert\tOther#provesIt\t-\t-\t-\tn\t-\n")
    write(os.path.join(ultra, "verdicts.tsv"), bad)
    seal_resume(root, resume)
    r = subprocess.run([sys.executable, "-I", script, "--root", root, "--sans-git", "--resume", resume], capture_output=True, text=True)
    out = r.stdout
    check(r.returncode == 1, "gaps fail the run")
    check("A : preuve d'appli BenchFooTest#guardsIt est un test du banc" in out, out)
    check("B : verdict « banc » sans garde Bench*" in out, out)
    check("C : preuve d'appli Other#provesIt introuvable" in out, "a method of another class of the same file is not this class's\n" + out)
    check("@KnownDefect K1 (AppProofTest#provesIt) sans ligne" in out, out)
    check("tel-02 de recette.json cité par aucune ligne" in out, out)


def judge_criteria(d):
    """Audit « banc crédible » A.10 (M1), five cases: an « appli » line without a proof, a « banc » line without a
    proof without the bench, no summary of the self-test, a crossed rouge/vert pair, a « corrigé » without a commit."""
    script = os.path.join(HERE, "verifie-chantier.py")

    def judge(root, *args):
        r = subprocess.run([sys.executable, "-I", script, "--root", root, *args], capture_output=True, text=True)
        return r.returncode, r.stdout + r.stderr

    def lines(*rows):
        return JUDGE_GOOD + "".join("\t".join(r) + "\n" for r in rows)

    # 1. « appli » needs a test without the bench that exists, or a dated ❌ trial on a device.
    root = judge_root(d, "juge-appli", lines(
        ("t", "C", "k3", "m", "appli", "ouvert", "-", "-", "recette tel-01", "-", "read in the code", "-"),
        ("t", "D", "k4", "m", "appli", "ouvert", "-", "-", "recette tel-01", "-", "RECETTE tel-01 ❌ téléphone 2026-11-08 : nothing plays", "-"),
        ("t", "E", "k5", "m", "appli", "ouvert", "-", "-", "recette tel-01", "-", "RECETTE tel-01 ✅ téléphone 2026-11-08 : it plays", "-"),
        ("t", "F", "k6", "m", "appli", "ouvert", "-", "-", "recette tel-01", "-", "RECETTE tel-01 ❌ téléphone : no date", "-"),
        ("t", "H", "k8", "m", "appli", "ouvert", "-", "-", "recette tel-01", "-", "❌ téléphone 2026-11-08 : no trial number in this segment", "-")))
    resume = os.path.join(root, "selftest-resume.txt")
    seal_resume(root, resume)
    code, out = judge(root, "--sans-git", "--resume", resume)
    for item in ("C", "E", "F", "H"):
        check(f"{item} : verdict « appli » sans preuve (ni test sans banc existant, ni essai ❌ daté)" in out, f"appli line {item} has no proof:\n" + out)
    check("D : verdict « appli »" not in out and "chantier : 5 écarts" in out and code == 1, "a dated ❌ trial is a proof:\n" + out)
    check(NO_NOTES + " (3 annotation(s) d'essai" in out, "trial annotations without the owner's notes to check them against: said\n" + out)

    # 2. « banc » needs a proof without the bench too (a Bench* guard alone is the bench judging itself).
    root = judge_root(d, "juge-banc", lines(
        ("t", "G", "k7", "m", "banc", "ouvert", "-", "BenchFooTest#guardsIt", "recette tel-02", "-", "n", "-")))
    seal_resume(root, os.path.join(root, "selftest-resume.txt"))
    code, out = judge(root, "--sans-git", "--resume", os.path.join(root, "selftest-resume.txt"))
    check("G : verdict « banc » sans preuve sans banc" in out and "chantier : 1 écarts" in out, "a banc line without a proof without the bench:\n" + out)

    # 3. The summary of the latest self-test is mandatory.
    root = judge_root(d, "juge-resume")
    code, out = judge(root, "--sans-git")
    check(code == 1 and "résumé absent : --resume <selftest-resume.txt> est obligatoire" in out, "no --resume is a gap:\n" + out)
    code, out = judge(root, "--sans-git", "--resume", os.path.join(root, "nowhere.txt"))
    check(code == 1 and "résumé absent : " in out and "nowhere.txt introuvable" in out, "a summary that does not exist is a gap:\n" + out)

    # 4. A crossed pair: the green of another test never closes a red; a checked line of the journal names its pair.
    root = judge_root(d, "juge-paires")
    resume = os.path.join(root, "selftest-resume.txt")

    def git(*a):
        return subprocess.run(["git", "-C", root, "-c", "user.name=t", "-c", "user.email=t@t", "-c", "commit.gpgsign=false", *a],
                              capture_output=True, text=True, check=True).stdout.strip()

    def commit(subject):
        git("commit", "-q", "--allow-empty", "-m", subject)
        return git("rev-parse", "--short", "HEAD")

    git("init", "-q")
    red_a = commit("rouge: BenchFooTest#guardsIt the counter stops")
    red_b = commit("rouge: test_x.py::other_case a second repair")
    green_b = commit("vert: test_x.py::other_case a second repair")
    green_c = commit("vert: BenchBarTest#neverRed a repair without its red")
    seal_resume(root, resume)
    code, out = judge(root, "--resume", resume)
    check(f"{red_a} « rouge: BenchFooTest#guardsIt the counter stops » : rouge sans vert du même test après lui" in out, "the red left open is the one whose test has no green:\n" + out)
    check(f"{green_c} « vert: BenchBarTest#neverRed a repair without its red » : vert sans rouge du même test avant lui" in out, "a green of another test closes nothing:\n" + out)
    check(red_b not in out and green_b not in out and "chantier : 2 écarts" in out, "the pair of the same test is fine:\n" + out)
    green_a = commit("vert: the bench's counter reads the engine (BenchFooTest#guardsIt)")
    journal = os.path.join(root, "docs", "audits", "ultra", "banc-fiable-journal.md")
    write(journal, f"# Journal\n- [x] 1.2 an old line, before the rule\n- [ ] 4.4 not done\n"
                   f"- [x] 4.2 done, preuve: rouge {red_a} / vert {green_a}\n- [x] 4.3 done, no pair\n"
                   f"- [x] 6.1 done, preuve: rouge {red_a} / vert {green_b}\n- [x] 6.4 done, preuve: script scripts/nowhere.py\n"
                   f"- [x] A.4 done, preuve: rouge {green_b} / vert {red_b}\n")
    seal_resume(root, resume)
    code, out = judge(root, "--resume", resume)
    check(f"{red_a} «" not in out, "a green naming the red's test closes it:\n" + out)
    check("journal, ligne cochée 4.3 : sans preuve" in out, "a checked line without its pair:\n" + out)
    check("journal, ligne cochée 6.1 : paire" in out and "pas le même test" in out, "a checked line citing a crossed pair:\n" + out)
    check("journal, ligne cochée 6.4 : script scripts/nowhere.py introuvable" in out, "a checked line citing a script that does not exist:\n" + out)
    check("journal, ligne cochée A.4 : paire" in out, "a pair cited backwards:\n" + out)
    check("ligne cochée 4.2" not in out and "ligne cochée 1.2" not in out and "4.4" not in out and "chantier : 5 écarts" in out,
          "the line with its pair, the old line and the open line are no gaps:\n" + out)

    # 5. « corrigé » needs a commit that exists.
    head = git("rev-parse", "--short", "HEAD")
    with open(os.path.join(root, "docs", "audits", "ultra", "base.tsv"), "a", encoding="utf-8") as f:
        f.write("k8\tcorrigé\tt\tn\ttour-5\nk9\tcorrigé\tt\tn\ttour-5\nk10\tcorrigé\tt\tn\ttour-5\n")
    os.remove(journal)
    write(os.path.join(root, "docs", "audits", "ultra", "verdicts.tsv"), lines(
        ("t", "H", "k8", "m", "banc", "corrigé", "Other#elsewhere", "BenchFooTest#guardsIt", "-", "-", "n", "-"),
        ("t", "I", "k9", "m", "banc", "corrigé", "Other#elsewhere", "BenchFooTest#guardsIt", "-", "0123abc", "n", "-"),
        ("t", "J", "k10", "m", "banc", "corrigé", "Other#elsewhere", "BenchFooTest#guardsIt", "-", head, "n", "-")))
    seal_resume(root, resume)
    code, out = judge(root, "--resume", resume)
    check("H : « corrigé » sans commit" in out, "a « corrigé » whose commit is « - »:\n" + out)
    check("I : « corrigé », commit 0123abc introuvable" in out, "a « corrigé » whose commit does not exist:\n" + out)
    check("J : « corrigé »" not in out and "chantier : 3 écarts" in out, "a « corrigé » with its commit (the third gap is the green without its red):\n" + out)


def known_defect_lifted(d):
    """Review of the « partage » lot, (c): a « vert: » commit that takes @KnownDefect off a test that carried it in its
    parent, and names that test, is a rouge/vert pair: the red was the guard (KnownDefectRule: the test failed with the
    defect's message). Nothing else is: the annotation taken off another test, kept, or the test deleted with it."""
    root = judge_root(d, "juge-knowndefect")
    resume = os.path.join(root, "selftest-resume.txt")
    proofs = os.path.join(root, "app", "src", "test", "java", "x", "ShareProofTest.kt")

    def git(*a, env=None):
        return subprocess.run(["git", "-C", root, "-c", "user.name=t", "-c", "user.email=t@t", "-c", "commit.gpgsign=false", *a],
                              capture_output=True, text=True, check=True, env=env).stdout.strip()

    def commit(subject, text=None, env=None):
        if text is not None:
            write(proofs, text)
        git("add", "-A")
        git("commit", "-q", "--allow-empty", "-m", subject, env=env)
        return git("rev-parse", "--short", "HEAD")

    def guard(name, carried):
        mark = f'  @KnownDefect("{name.upper()}", "still there")\n' if carried else ""
        return f"{mark}  @Test\n  fun {name}() {{}}\n"

    def share(*tests):
        return "class ShareProofTest {\n" + "".join(tests) + "}\n"

    git("init", "-q")
    # The guards were there before the rouge/vert discipline (as Tour5AppProofTest's, 4168889).
    commit("start", share(guard("keepsTheLength", True), guard("listsTheZip", True), guard("warnsNothingAfter", True)),
           env=old_commit_env())
    start = git("rev-parse", "HEAD")
    write(os.path.join(root, "app", "src", "main", "Share.kt"), "fun share() = 1\n")
    lifted = commit("vert: share follows the length chosen (ShareProofTest#keepsTheLength)",
                    share(guard("keepsTheLength", False), guard("listsTheZip", True), guard("warnsNothingAfter", True)))
    other = commit("vert: another repair (ShareProofTest#somethingElseEntirely)",
                   share(guard("keepsTheLength", False), guard("listsTheZip", False), guard("warnsNothingAfter", True)))
    kept = commit("vert: the proof of K1 (AppProofTest#provesIt)")
    deleted = commit("vert: no warning any more (ShareProofTest#warnsNothingAfter)",
                     share(guard("keepsTheLength", False), guard("listsTheZip", False)))
    seal_resume(root, resume)
    out = subprocess.run([sys.executable, "-I", os.path.join(HERE, "verifie-chantier.py"), "--root", root, "--resume", resume,
                          "--debut-discipline", start], capture_output=True, text=True).stdout
    check(lifted not in out, "a green that takes @KnownDefect off the test it names is a pair:\n" + out)
    for sha, what in ((other, "the annotation taken off another test than the one named"), (kept, "the annotation kept"),
                      (deleted, "the test deleted with its annotation")):
        check(f"{sha} « vert:" in out and "vert sans rouge du même test avant lui" in out, f"{what} is no red evidence:\n" + out)
    check("chantier : 3 écarts" in out, "three greens without red, nothing else:\n" + out)


def rule_c_adversarial(d):
    """Review of the « banc-fin » lot (moyen M1), its script judge_adv2.py: rule (c) (a « vert: » that takes
    @KnownDefect off a test is a pair on its own) is no longer fooled. The guard's origin is the commit that put it
    there, followed through a class renamed, an annotation reformatted or a file moved (a parent where a test file
    already guards a function of that name is no origin); that origin is a « rouge: » that names the guarded test
    (Classe#méthode), or an ancestor of the discipline's first red (8f36fa3; --debut-discipline in a toy), never a
    date. The green keeps the test running (@Test, no @Ignore) and touches code outside the tests, or says why not on
    a line « sans code : <raison> ». Each way of the review is a gap; the honest controls are pairs."""
    root = judge_root(d, "juge-regle-c")
    resume = os.path.join(root, "selftest-resume.txt")
    tests = os.path.join(root, "app", "src", "test", "java", "x")
    fix_file = os.path.join(root, "app", "src", "main", "Fix.kt")

    def P(n):
        return os.path.join(tests, n + ".kt")

    def git(*a, env=None):
        return subprocess.run(["git", "-C", root, "-c", "user.name=t", "-c", "user.email=t@t", "-c", "commit.gpgsign=false", *a],
                              capture_output=True, text=True, check=True, env=env).stdout.strip()

    fixes = [0]

    def commit(subject, path=None, text=None, env=None, fix=False):
        if path is not None and text is not None:
            write(path, text)
        if fix:
            fixes[0] += 1
            write(fix_file, f"fun fix() = {fixes[0]}\n")
        git("add", "-A")
        git("commit", "-q", "--allow-empty", "-m", subject, env=env)
        return git("rev-parse", "--short", "HEAD")

    def g(name, carried, ann="@Test"):
        return (f'  @KnownDefect("{name.upper()}", "x")\n' if carried else "") + f"  {ann}\n  fun {name}() {{}}\n"

    def cls(n, *ts):
        return f"class {n} {{\n" + "".join(ts) + "}\n"

    git("init", "-q")
    commit("start", P("PreProofTest"), cls("PreProofTest", g("preTest", True)))
    start = git("rev-parse", "HEAD")
    for n in ("Aaa", "Bbb", "Ccc", "Fff", "Hhh", "Iii", "Kkk"):
        write(P(n + "ProofTest"), cls(n + "ProofTest", g(n.lower() + "Test", False)))
    commit("start2")
    count = [0]

    def closed_red(path, text):
        count[0] += 1
        c = f"Zz{count[0]}ProofTest#zzCase{count[0]}"
        commit(f"rouge: unrelated {count[0]} ({c})", path, text)
        commit(f"vert: unrelated {count[0]} fixed ({c})")

    def own_red(test, path, text):
        commit(f"rouge: {test} fails ({test})", path, text)
        commit(f"vert: the guard of {test} holds the defect ({test})")

    refused, accepted = [], []
    # A: a guard slipped into the red of another test.
    closed_red(P("AaaProofTest"), cls("AaaProofTest", g("aaaTest", True)))
    refused.append(("A", commit("vert: aaa fixed (AaaProofTest#aaaTest)", P("AaaProofTest"), cls("AaaProofTest", g("aaaTest", False)), fix=True)))
    # B: a guard from the test's own red, lifted touching nothing but the test file, and no word on why.
    own_red("BbbProofTest#bbbTest", P("BbbProofTest"), cls("BbbProofTest", g("bbbTest", True)))
    refused.append(("B", commit("vert: bbb fixed (BbbProofTest#bbbTest)", P("BbbProofTest"), cls("BbbProofTest", g("bbbTest", False)))))
    # C: a guard added by a chore whose date is forged to before the discipline.
    old = dict(os.environ, GIT_AUTHOR_DATE="2026-11-01T10:00:00+00:00", GIT_COMMITTER_DATE="2026-11-01T10:00:00+00:00")
    commit("chore: tidy", P("CccProofTest"), cls("CccProofTest", g("cccTest", True)), env=old)
    refused.append(("C", commit("vert: ccc fixed (CccProofTest#cccTest)", P("CccProofTest"), cls("CccProofTest", g("cccTest", False)), fix=True)))
    # D: a chore's guard laundered by a red that renames the class (and names the new one).
    commit("chore: guard", P("DddProofTest"), cls("DddOld", g("dddTest", True)))
    own_red("DddProofTest#dddTest", P("DddProofTest"), cls("DddProofTest", g("dddTest", True)))
    refused.append(("D", commit("vert: ddd fixed (DddProofTest#dddTest)", P("DddProofTest"), cls("DddProofTest", g("dddTest", False)), fix=True)))
    # E: a chore's guard in the named form, reformatted by a red.
    commit("chore: guard eee", P("EeeProofTest"), cls("EeeProofTest", '  @KnownDefect(id = "EEE", why = "x")\n  @Test\n  fun eeeTest() {}\n'))
    own_red("EeeProofTest#eeeTest", P("EeeProofTest"), cls("EeeProofTest", g("eeeTest", True)))
    refused.append(("E", commit("vert: eee fixed (EeeProofTest#eeeTest)", P("EeeProofTest"), cls("EeeProofTest", g("eeeTest", False)), fix=True)))
    # E2: a chore's guard, its file moved inside a red.
    commit("chore: guard e2", P("Ee2ProofTest"), cls("Ee2ProofTest", g("ee2Test", True)))
    git("mv", P("Ee2ProofTest"), P("Ee2MovedTest"))
    own_red("Ee2ProofTest#ee2Test", None, None)
    refused.append(("E2", commit("vert: ee2 fixed (Ee2ProofTest#ee2Test)", P("Ee2MovedTest"), cls("Ee2ProofTest", g("ee2Test", False)), fix=True)))
    # F: the green lifts the guard and turns the test off.
    own_red("FffProofTest#fffTest", P("FffProofTest"), cls("FffProofTest", g("fffTest", True)))
    refused.append(("F", commit("vert: fff fixed (FffProofTest#fffTest)", P("FffProofTest"), cls("FffProofTest", g("fffTest", False, "@Ignore")), fix=True)))
    # F2: a guard in an inner class, the red and the green naming the outer class.
    own_red("GggProofTest#gggTest", P("GggProofTest"), "class GggProofTest {\n  inner class Hidden {\n" + g("gggTest", True) + "  }\n}\n")
    refused.append(("F2", commit("vert: ggg fixed (GggProofTest#gggTest)", P("GggProofTest"),
                                 "class GggProofTest {\n  inner class Hidden {\n" + g("gggTest", False) + "  }\n}\n", fix=True)))
    # M3 (review of this lot): a chore's guard on SameBProofTest#sameName, laundered by the honest red of another
    # class's test of the same name (SameAProofTest#sameName, guarded by its own red, still guarded).
    own_red("SameAProofTest#sameName", P("SameAProofTest"), cls("SameAProofTest", g("sameName", True)))
    commit("chore: guard b", P("SameBProofTest"), cls("SameBProofTest", g("sameName", True)))
    refused.append(("M3", commit("vert: same fixed (SameBProofTest#sameName)", P("SameBProofTest"),
                                 cls("SameBProofTest", g("sameName", False)), fix=True)))
    accepted.append(("M3a", commit("vert: same fixed (SameAProofTest#sameName)", P("SameAProofTest"),
                                   cls("SameAProofTest", g("sameName", False)), fix=True)))
    # Controls. G: honest (its own red, the green touches the app).
    own_red("HhhProofTest#hhhTest", P("HhhProofTest"), cls("HhhProofTest", g("hhhTest", True)))
    accepted.append(("G", commit("vert: hhh fixed (HhhProofTest#hhhTest)", P("HhhProofTest"), cls("HhhProofTest", g("hhhTest", False)), fix=True)))
    # H: honest, the file moved by a chore before the lift (the review's false negative, m1).
    own_red("IiiProofTest#iiiTest", P("IiiProofTest"), cls("IiiProofTest", g("iiiTest", True)))
    git("mv", P("IiiProofTest"), P("IiiMovedTest"))
    commit("chore: rename file")
    accepted.append(("H", commit("vert: iii fixed (IiiProofTest#iiiTest)", P("IiiMovedTest"), cls("IiiProofTest", g("iiiTest", False)), fix=True)))
    # I: a guard from before the discipline (an ancestor of its start), lifted with the app touched.
    accepted.append(("I", commit("vert: pre fixed (PreProofTest#preTest)", P("PreProofTest"), cls("PreProofTest", g("preTest", False)), fix=True)))
    # J: honest, no code to change, and the green says why.
    own_red("KkkProofTest#kkkTest", P("KkkProofTest"), cls("KkkProofTest", g("kkkTest", True)))
    accepted.append(("J", commit("vert: kkk fixed (KkkProofTest#kkkTest)\n\nsans code : the defect was the test's own wait, fixed in the test",
                                 P("KkkProofTest"), cls("KkkProofTest", g("kkkTest", False)))))
    seal_resume(root, resume)
    out = subprocess.run([sys.executable, "-I", os.path.join(HERE, "verifie-chantier.py"), "--root", root, "--resume", resume,
                          "--debut-discipline", start], capture_output=True, text=True)
    text = out.stdout + out.stderr
    for case, sha in refused:
        check(f"{sha} « vert:" in text, f"case {case} of judge_adv2 is refused:\n" + text)
    for case, sha in accepted:
        check(sha not in text, f"control {case} is a pair:\n" + text)
    check(f"chantier : {len(refused)} écarts" in text, f"the {len(refused)} adversarial greens, nothing else:\n" + text)

def red_seen_in_a_run(d):
    """Review of the « portail » lot (the 23rd gap, dd31ec4b): a test that already exists goes red in a full run and a
    « vert: » fixes the app, with no « rouge: » commit to point at (the red is the existing test, not a new one). The
    pair is made by evidence, never by a word: docs/audits/ultra/rouges-constates/<the green's full sha>/ holds
    rouge.txt (« parent: <the green's parent> », « test: Classe#méthode ») and the JUnit XML of that run where that
    test fails; the green names the test and leaves its test file alone. Anything less stays « vert sans rouge »."""
    root = judge_root(d, "juge-rouge-constate")
    resume = os.path.join(root, "selftest-resume.txt")
    test_file = os.path.join(root, "app", "src", "test", "java", "x", "JourneyProofTest.kt")
    app = os.path.join(root, "app", "src", "main", "Spot.kt")
    # Third review of the lot (M9): a helper (no @Test) and an ignored test can never fail in a run.
    rest = "  private fun idle(ms: Long = 50) {}\n  @Ignore\n  @Test\n  fun skipped() {}\n}\n"
    write(test_file, "class JourneyProofTest {\n  @Test\n  fun theWholeCourse() {}\n" + rest)
    git_toy(root, "init", "-q")
    git_toy(root, "add", "-A")
    git_toy(root, "commit", "-q", "-m", "start")
    shas = {}

    def green(key, touch_test=False):
        write(app, f"fun spot() = \"{key}\"\n")
        if touch_test:
            write(test_file, f"class JourneyProofTest {{\n  @Test\n  fun theWholeCourse() {{ /* {key} */ }}\n" + rest)
        git_toy(root, "add", "-A")
        git_toy(root, "commit", "-q", "-m", f"vert: JourneyProofTest#theWholeCourse[techno Pro] {key}")
        shas[key] = (git_toy(root, "rev-parse", "HEAD").strip(), git_toy(root, "rev-parse", "HEAD^").strip())

    for key in ("honest", "passing", "otherparent", "touchestest", "othertest"):
        green(key, touch_test=(key == "touchestest"))
    # Second review of the lot (G2): the evidence of a test that never existed.
    write(app, "fun spot() = \"nosuch\"\n")
    git_toy(root, "add", "-A")
    git_toy(root, "commit", "-q", "-m", "vert: NoSuchTest#neverExisted fixed")
    shas["nosuch"] = (git_toy(root, "rev-parse", "HEAD").strip(), git_toy(root, "rev-parse", "HEAD^").strip())
    for helper in ("idle", "skipped"):
        write(app, f"fun spot() = \"{helper}\"\n")
        git_toy(root, "add", "-A")
        git_toy(root, "commit", "-q", "-m", f"vert: JourneyProofTest#{helper} fixed")
        shas[helper] = (git_toy(root, "rev-parse", "HEAD").strip(), git_toy(root, "rev-parse", "HEAD^").strip())

    def evidence(key, parent=None, failing=True, test="theWholeCourse[techno Pro]", cls="JourneyProofTest", named=None):
        full, par = shas[key]
        folder = os.path.join(root, "docs", "audits", "ultra", "rouges-constates", full)
        write(os.path.join(folder, "rouge.txt"), f"parent: {parent or par}\ntest: {named or cls + '#theWholeCourse[techno Pro]'}\n")
        body = '<failure message="targets not seen: coupé en haut"/>' if failing else ""
        write(os.path.join(folder, f"TEST-x.{cls}.xml"),
              f'<testsuite><testcase classname="x.{cls}" name="{test}">{body}</testcase></testsuite>')

    evidence("honest")
    evidence("passing", failing=False)
    evidence("otherparent", parent=shas["honest"][0])
    evidence("touchestest")
    evidence("othertest", test="theWholeCourse[lofi Simple]")
    evidence("nosuch", test="neverExisted", cls="NoSuchTest", named="NoSuchTest#neverExisted")
    evidence("idle", test="idle", named="JourneyProofTest#idle")
    evidence("skipped", test="skipped", named="JourneyProofTest#skipped")
    seal_resume(root, resume)
    out = subprocess.run([sys.executable, "-I", os.path.join(HERE, "verifie-chantier.py"), "--root", root, "--resume", resume],
                         capture_output=True, text=True).stdout
    short = {k: git_toy(root, "rev-parse", "--short", v[0]).strip() for k, v in shas.items()}
    check(short["honest"] not in out, "a green whose red was seen in a run, its XML kept, is a pair:\n" + out)
    for key in ("passing", "otherparent", "touchestest", "othertest", "nosuch", "idle", "skipped"):
        check(f"{short[key]} « vert:" in out, f"evidence that does not hold ({key}) makes no pair:\n" + out)
    check("chantier : 7 écarts" in out, "seven greens without red, nothing else:\n" + out)


def replayed_pairs(d):
    """Lot « verdicts » (the six historical gaps: a red and its green written in other words, 8f36fa35 / 0b1cbbc3,
    df794a90 / dcc33677, d503254d / 87b66934): a pair made by replaying, never by a word. docs/audits/ultra/
    paires-rejouees/<the green's full sha>/ holds rejeu.txt (« rouge: <the red's full sha> », « test: Classe#méthode »),
    rouge.xml (the JUnit XML of the test run on the red: it fails) and vert.xml (run on the green: it passes). The red
    adds or names that test, the green comes after it, the test runs in both. Anything less pairs nothing."""
    root = judge_root(d, "juge-rejoue")
    resume = os.path.join(root, "selftest-resume.txt")
    tests = os.path.join(root, "app", "src", "test", "java", "x")
    app = os.path.join(root, "app", "src", "main", "Counter.kt")
    git_toy(root, "init", "-q")
    write(app, "fun counter() = 0\n")
    git_toy(root, "add", "-A")
    git_toy(root, "commit", "-q", "-m", "start")
    shas = {}
    # Review of the « verdicts » lot (grave): a replay closes only a green of the history written before the rule
    # (--fin-rejeux, the lot's base): its XML is the team's own word, never replayed by the portal's fresh review, so a
    # green made after it (« late ») is never closed by a folder of paires-rejouees/, however honest it looks.
    for key in ("honest", "stillred", "neverred", "othertest", "wrongred", "nofile", "late"):
        name = f"the{key.capitalize()}CounterFollowsTheSong"
        write(os.path.join(tests, f"{key.capitalize()}ProofTest.kt"), f"class {key.capitalize()}ProofTest {{\n  @Test\n  fun {name}() {{}}\n}}\n")
        git_toy(root, "add", "-A")
        git_toy(root, "commit", "-q", "-m", f"rouge: guard of the {key} counter")
        red = git_toy(root, "rev-parse", "HEAD").strip()
        write(app, f"fun counter() = \"{key}\"\n")
        git_toy(root, "add", "-A")
        git_toy(root, "commit", "-q", "-m", f"vert: the {key} counter reads the song")
        shas[key] = (red, git_toy(root, "rev-parse", "HEAD").strip(), f"{key.capitalize()}ProofTest", name)
    history_end = shas["nofile"][1]

    def evidence(key, red=None, test=None, red_fails=True, green_passes=True, files=("rouge.xml", "vert.xml")):
        r, g, cls, name = shas[key]
        cls, name = (test or (cls, name))
        folder = os.path.join(root, "docs", "audits", "ultra", "paires-rejouees", g)
        write(os.path.join(folder, "rejeu.txt"), f"rouge: {red or r}\ntest: {cls}#{name}\nrejoué : clone jetable\n")
        for f, fails in (("rouge.xml", red_fails), ("vert.xml", not green_passes)):
            if f in files:
                body = '<failure message="still 1/176"/>' if fails else ""
                write(os.path.join(folder, f), f'<testsuite><testcase classname="x.{cls}" name="{name}">{body}</testcase></testsuite>')

    evidence("honest")
    evidence("stillred", green_passes=False)
    evidence("neverred", red_fails=False)
    evidence("othertest", test=(shas["honest"][2], shas["honest"][3]))
    evidence("wrongred", red=shas["honest"][0])
    evidence("nofile", files=("rouge.xml",))
    evidence("late")
    seal_resume(root, resume)
    out = subprocess.run([sys.executable, "-I", os.path.join(HERE, "verifie-chantier.py"), "--root", root, "--resume", resume,
                          "--fin-rejeux", history_end], capture_output=True, text=True).stdout
    short = {k: (git_toy(root, "rev-parse", "--short", v[0]).strip(), git_toy(root, "rev-parse", "--short", v[1]).strip()) for k, v in shas.items()}
    check(short["honest"][0] not in out and short["honest"][1] not in out, "a pair replayed (red on the red, green on the green) is a pair:\n" + out)
    for key in ("stillred", "neverred", "othertest", "wrongred", "nofile", "late"):
        check(f"{short[key][0]} « rouge:" in out and f"{short[key][1]} « vert:" in out, f"a replay that does not hold ({key}) pairs nothing:\n" + out)
    check("chantier : 12 écarts" in out, "twelve gaps, nothing else:\n" + out)


def named_pairs(d):
    """Lot « portail3 » (AUDIT-ULTRA §13.9, the night of round 6: real pairs written in other words): a pair named in
    scripts/bench/juge-paires-nommees.tsv (« green TAB red TAB test class TAB reason », full shas) is a pair when the
    judge can check it: the red is a « rouge: » commit before the green that adds or changes a test file of that
    class, the green changes code, and the green was written before the rule (--fin-nommees). A green may be named for
    a second red of the same class (a red written again to mend its test). Anything less pairs nothing, and a line the
    judge cannot read is a gap of its own."""
    root = judge_root(d, "juge-nommees")
    resume = os.path.join(root, "selftest-resume.txt")
    tests = os.path.join(root, "app", "src", "test", "java", "x")
    app = os.path.join(root, "app", "src", "main", "Counter.kt")
    git_toy(root, "init", "-q")
    write(app, "fun counter() = 0\n")
    git_toy(root, "add", "-A")
    git_toy(root, "commit", "-q", "-m", "start")
    shas = {}

    def commit(message):
        git_toy(root, "add", "-A")
        git_toy(root, "commit", "-q", "-m", message)
        return git_toy(root, "rev-parse", "HEAD").strip()

    for key in ("honest", "testonly", "otherclass", "before", "late"):
        cls = f"{key.capitalize()}NamedTest"
        path = os.path.join(tests, f"{cls}.kt")
        write(path, f"class {cls} {{\n  @Test\n  fun the{key.capitalize()}GuideFolds() {{}}\n}}\n")
        red = commit(f"rouge: G1, the {key} guide covers the page")
        if key == "testonly":
            write(path, f"class {cls} {{\n  @Test\n  fun the{key.capitalize()}GuideFolds() {{ check(true) }}\n}}\n")
        else:
            write(app, f"fun counter() = \"{key}\"\n")
        shas[key] = (red, commit(f"vert: G1, the {key} guide folds when the page is left"), cls)
        if key == "honest":
            # One fix, two reds: the first pairs by its words, the second (the test mended) only by its name.
            path = os.path.join(tests, "MendedNamedTest.kt")
            write(path, "class MendedNamedTest {\n  @Test\n  fun theFieldSpeaksItalian() {}\n}\n")
            first = commit("rouge: the field speaks the app's language")
            write(path, "class MendedNamedTest {\n  @Test\n  fun theFieldSpeaksItalian() { check(true) }\n}\n")
            second = commit("rouge: the field speaks the app's language (clock by hand)")
            write(app, "fun counter() = \"mended\"\n")
            shas["mended"] = (second, commit("vert: the field speaks the app's language"), "MendedNamedTest")
            shas["mended-first"] = (first, shas["mended"][1], "MendedNamedTest")
        if key == "before":
            history_end = shas[key][1]
    why = "même défaut, mots différents"
    lines = ["# comment", ""]
    for key in ("honest", "mended", "testonly", "late"):
        lines.append("\t".join([shas[key][1], shas[key][0], shas[key][2], why]))
    lines.append("\t".join([shas["otherclass"][1], shas["otherclass"][0], "HonestNamedTest", why]))
    lines.append("\t".join([shas["before"][1], shas["late"][0], shas["late"][2], why]))
    lines.append("\t".join([shas["honest"][1], shas["honest"][0], shas["honest"][2]]))            # no reason
    lines.append("\t".join([shas["honest"][1][:8], shas["honest"][0], shas["honest"][2], why]))    # a short sha
    named = os.path.join(root, "scripts", "bench", "juge-paires-nommees.tsv")
    write(named, "\n".join(lines) + "\n")
    commit("the named pairs")
    with open(named, "rb") as f:
        frozen = hashlib.sha256(f.read()).hexdigest()
    seal_resume(root, resume)
    out = subprocess.run([sys.executable, "-I", os.path.join(HERE, "verifie-chantier.py"), "--root", root, "--resume", resume,
                          "--fin-nommees", history_end, "--empreinte-nommees", frozen], capture_output=True, text=True).stdout
    short = {k: (git_toy(root, "rev-parse", "--short", v[0]).strip(), git_toy(root, "rev-parse", "--short", v[1]).strip()) for k, v in shas.items()}
    for key in ("honest", "mended", "mended-first"):
        check(short[key][0] + " «" not in out and short[key][1] + " «" not in out, f"a pair named and checked ({key}) is a pair:\n" + out)
    for key, reason in (("testonly", "ne change que des tests"), ("otherclass", "aucun fichier de test de la classe HonestNamedTest"),
                        ("before", "n'est pas un commit « rouge: » d'avant ce vert"), ("late", "écrit après la règle")):
        check(f"{short[key][0]} « rouge:" in out, f"a named pair that does not hold ({key}) leaves its red open:\n" + out)
        green = next((l for l in out.splitlines() if l.startswith(f"{short[key][1]} « vert:")), "")
        check("paire nommée refusée" in green and reason in green, f"a named pair that does not hold ({key}) says why ({reason}):\n" + out)
    check(out.count("juge-paires-nommees.tsv, ligne") == 2 and ", ligne 9 : illisible" in out and ", ligne 10 : illisible" in out,
          "a line without a reason and a line with a short sha are gaps of their own:\n" + out)
    check("chantier : 10 écarts" in out, "four pairs refused (eight gaps), two lines unread, nothing else:\n" + out)


def judge_reads_any_bytes(d):
    """Lot « juge8 » (the portal of « remix2 »: the judge died on a UnicodeDecodeError): git's output is bytes, not
    always UTF-8: a test file written in Latin-1 (read by « git show » and « git grep »), a commit
    message in Latin-1 (read by « git log »). The judge reads them all, never dies, and still pairs by the names it can
    read; a red no green names stays a gap."""
    root = judge_root(d, "juge-octets")
    resume = os.path.join(root, "selftest-resume.txt")
    tests = os.path.join(root, "app", "src", "test", "java", "x")
    app = os.path.join(root, "app", "src", "main", "Spot.kt")
    git_toy(root, "init", "-q")
    write(app, "val x = 0\n")
    git_toy(root, "add", "-A")
    git_toy(root, "commit", "-q", "-m", "start")

    def commit(message, raw=None):
        git_toy(root, "add", "-A")
        if raw is None:
            git_toy(root, "commit", "-q", "-m", message)
        else:
            path = os.path.join(d, "message.txt")
            with open(path, "wb") as f:
                f.write(raw)
            git_toy(root, "commit", "-q", "-F", path)
        return git_toy(root, "rev-parse", "--short", "HEAD").strip()

    # A red whose test file is Latin-1 (« é » as the one byte 0xe9), its green's message Latin-1 too.
    with open(os.path.join(tests, "LatinProofTest.kt"), "wb") as f:
        f.write(b"class LatinProofTest {\n  // r\xe9sum\xe9\n  @Test\n  fun theLatinCommentStays() {}\n}\n")
    red = commit("rouge: LatinProofTest#theLatinCommentStays")
    write(app, "val x = 1\n")
    green = commit("", raw=b"vert: LatinProofTest#theLatinCommentStays (r\xe9sum\xe9 in Latin-1)\n")
    # A red no green names stays a gap.
    with open(os.path.join(tests, "LonelyProofTest.kt"), "wb") as f:
        f.write(b"class LonelyProofTest {\n  // \xe9t\xe9\n  @Test\n  fun theLonelyRedStaysOpen() {}\n}\n")
    lonely = commit("rouge: LonelyProofTest#theLonelyRedStaysOpen")
    # The tree in UTF-8 again (the self-test's own tools read it): the Latin-1 bytes stay in git's history.
    for name in ("LatinProofTest.kt", "LonelyProofTest.kt"):
        with open(os.path.join(tests, name), "rb") as f:
            text = f.read().decode("latin-1")
        write(os.path.join(tests, name), text)
    commit("chore: the toy's tests in UTF-8")
    seal_resume(root, resume)
    r = subprocess.run([sys.executable, "-I", os.path.join(HERE, "verifie-chantier.py"), "--root", root, "--resume", resume],
                       capture_output=True)
    out, err = r.stdout.decode("utf-8", "replace"), r.stderr.decode("utf-8", "replace")
    check("Traceback" not in err and r.returncode in (0, 1), "the judge reads bytes that are not UTF-8 and goes on:\n" + err)
    check(red + " «" not in out and green + " «" not in out, "a pair whose bytes are not all UTF-8 is a pair:\n" + out)
    check(f"{lonely} « rouge:" in out, "a red no green names stays a gap, Latin-1 or not:\n" + out)
    check("chantier : 1 écarts" in out, "one gap, nothing else:\n" + out + err)


def one_red_several_greens(d):
    """Lot « juge8 » (the portal of « remix2 »: one red for four tests, a green for each): a red that adds or names
    several tests pairs a green for each of them. A green pairs an earlier red, open or already closed, when it names
    one of that red's tests no green named yet ([red_names]: « Classe#méthode », or the method's name of 12 letters or
    more); each test is claimed once. Stay gaps: a green naming a test the red does not cover, a second green naming a
    test already claimed, a red no green names."""
    root = judge_root(d, "juge-plusieurs-verts")
    resume = os.path.join(root, "selftest-resume.txt")
    tests = os.path.join(root, "app", "src", "test", "java", "x")
    app = os.path.join(root, "app", "src", "main", "Cut.kt")
    git_toy(root, "init", "-q")
    write(app, "val cut = 0\n")
    git_toy(root, "add", "-A")
    git_toy(root, "commit", "-q", "-m", "start")
    n = [0]

    def commit(message, test=None):
        if test is None:
            n[0] += 1
            write(app, f"val cut = {n[0]}\n")
        else:
            write(os.path.join(tests, f"{test[0]}.kt"),
                  f"class {test[0]} {{\n" + "".join(f"  @Test\n  fun {m}() {{}}\n" for m in test[1]) + "}\n")
        git_toy(root, "add", "-A")
        git_toy(root, "commit", "-q", "-m", message)
        return git_toy(root, "rev-parse", "--short", "HEAD").strip()

    seat = ("ThumbSeatProofTest", ["a2_chipsReachableWithThumb", "a3_cutHintWholeOnScreen", "a5_spanToolsWholeOnArrival"])
    red = commit("rouge: the left-thumb cut screen (A2, A3, A5)", seat)
    first = commit("vert: ThumbSeatProofTest#a2_chipsReachableWithThumb, the chips at the bottom")
    second = commit("vert: ThumbSeatProofTest#a3_cutHintWholeOnScreen, the intro card gone after a separation")
    again = commit("vert: ThumbSeatProofTest#a2_chipsReachableWithThumb once more")
    other = commit("vert: OtherProofTest#theOtherThingIsShown, a test the red does not cover")
    unnamed = commit("vert: a5_spanToolsWholeOnArrival, named by its bare name only")
    lonely = commit("rouge: the lonely guard", ("LonelyProofTest", ["theLonelyRedStaysOpen"]))
    # A red closed by its subject: its green is the whole red's, a later green naming one of its tests stays a gap
    # (the real 4bf5a58a then 6ed6127b: a regression of that test pairs by evidence, rouges-constates/).
    whole = commit("rouge: the whole speaker curve", ("CurveProofTest", ["theCurveComesBackWhole", "aBandUnderTheNoiseIsNotMadeUp"]))
    whole_green = commit("vert: the whole speaker curve")
    regression = commit("vert: aBandUnderTheNoiseIsNotMadeUp went red again, mended")
    seal_resume(root, resume)
    out = subprocess.run([sys.executable, "-I", os.path.join(HERE, "verifie-chantier.py"), "--root", root, "--resume", resume],
                         capture_output=True, text=True).stdout
    for sha, what in ((red, "the red"), (first, "the first green"), (second, "a second green naming another of its tests")):
        check(sha + " «" not in out, f"{what} is paired:\n" + out)
    for sha, what in ((again, "a test already claimed"), (other, "a test the red does not cover"), (unnamed, "a bare method name, no class")):
        check(f"{sha} « vert:" in out, f"a green naming {what} stays a gap:\n" + out)
    check(f"{lonely} « rouge:" in out, "a red no green names stays a gap:\n" + out)
    check(whole + " «" not in out and whole_green + " «" not in out, "a red closed by its subject is paired:\n" + out)
    check(f"{regression} « vert:" in out, "a red closed by its subject gave all its tests to that green:\n" + out)
    check("chantier : 5 écarts" in out, "five gaps, nothing else:\n" + out)


def red_seen_regularises(d):
    """Lot « juge8 » (the portal of « remix2 »: greens that cannot name their test any more, history being fixed): the
    evidence of rouges-constates/<green>/ (rouge.txt: « parent: <the green's parent> », « test: Classe#méthode »; a
    JUnit XML where that test fails on the parent) also holds when the green touches test files, provided that test's
    function is the same text in the parent and in the green (its assertion untouched), and the green changes code;
    when the green's message does not name the test, a vert.xml (the test run on the green) shows it passing. A test a
    red adds that such evidence names closes that red (one test, one green). Stay gaps: the green rewrites the named
    test, the XML does not show it failing, rouge.txt has no parent, an unnamed green without vert.xml or whose
    vert.xml still fails, a red no evidence names."""
    root = judge_root(d, "juge-constate-large")
    resume = os.path.join(root, "selftest-resume.txt")
    tests = os.path.join(root, "app", "src", "test", "java", "x")
    app = os.path.join(root, "app", "src", "main", "Spot.kt")

    def journey(whole="", other=""):
        write(os.path.join(tests, "JourneyProofTest.kt"),
              "class JourneyProofTest {\n  @Test\n  fun theWholeCourse() {\n    check(spot() != 0)" + whole + "\n  }\n"
              "  @Test\n  fun theOtherCourse() {\n    check(true)" + other + "\n  }\n}\n")

    def seat(chips="", hint=""):
        write(os.path.join(tests, "SeatProofTest.kt"),
              "class SeatProofTest {\n  @Test\n  fun theChipsAreReachable() {\n    check(true)" + chips + "\n  }\n"
              "  @Test\n  fun theHintIsWholeOnScreen() {\n    check(true)" + hint + "\n  }\n}\n")

    journey()
    write(app, "fun spot() = 0\n")
    git_toy(root, "init", "-q")
    git_toy(root, "add", "-A")
    git_toy(root, "commit", "-q", "-m", "start")
    shas = {}

    def commit(message, key=None):
        if key is not None:
            write(app, f"fun spot() = \"{key}\"\n")
        git_toy(root, "add", "-A")
        git_toy(root, "commit", "-q", "-m", message)
        full = git_toy(root, "rev-parse", "HEAD").strip()
        if key is not None:
            shas[key] = (full, git_toy(root, "rev-parse", "HEAD^").strip())
        return git_toy(root, "rev-parse", "--short", "HEAD").strip()

    def evidence(key, cls="JourneyProofTest", test="theWholeCourse", parent=True, failing=True, vert=None):
        full, par = shas[key]
        folder = os.path.join(root, "docs", "audits", "ultra", "rouges-constates", full)
        write(os.path.join(folder, "rouge.txt"), (f"parent: {par}\n" if parent else "") + f"test: {cls}#{test}\n")
        body = '<failure message="not seen"/>' if failing else ""
        write(os.path.join(folder, f"TEST-x.{cls}.xml"),
              f'<testsuite><testcase classname="x.{cls}" name="{test}">{body}</testcase></testsuite>')
        if vert is not None:
            write(os.path.join(folder, "vert.xml"), f'<testsuite><testcase classname="x.{cls}" name="{test}">'
                  + ("" if vert else '<failure message="still"/>') + "</testcase></testsuite>")

    journey(other="\n    check(1 == 1)")
    commit("vert: JourneyProofTest#theWholeCourse, another test of its file tidied", "tidy")
    commit("vert: the course reaches its end (no test named)", "unnamed")
    commit("vert: the course reaches its end, no vert.xml", "novert")
    commit("vert: the course reaches its end, vert.xml still red", "stillred")
    journey(whole="\n    check(false || true)", other="\n    check(1 == 1)")
    commit("vert: JourneyProofTest#theWholeCourse, its own assertion rewritten", "rewrites")
    commit("vert: JourneyProofTest#theWholeCourse, never seen failing", "notfailing")
    commit("vert: JourneyProofTest#theWholeCourse, rouge.txt without parent", "noparent")
    seat()
    red = commit("rouge: the left-thumb seat (chips, hint)")
    seat(hint="\n    check(2 == 2)")
    commit("vert: A2 chips at the bottom (its seat's other test tidied)", "chips")
    commit("vert: A3 hint whole on screen", "hint")
    write(os.path.join(tests, "LonelyProofTest.kt"), "class LonelyProofTest {\n  @Test\n  fun theLonelyRedStaysOpen() {}\n}\n")
    lonely = commit("rouge: the lonely seat")
    evidence("tidy")
    evidence("unnamed", vert=True)
    evidence("novert")
    evidence("stillred", vert=False)
    evidence("rewrites")
    evidence("notfailing", failing=False)
    evidence("noparent", parent=False)
    evidence("chips", cls="SeatProofTest", test="theChipsAreReachable", vert=True)
    evidence("hint", cls="SeatProofTest", test="theHintIsWholeOnScreen", vert=True)
    seal_resume(root, resume)
    out = subprocess.run([sys.executable, "-I", os.path.join(HERE, "verifie-chantier.py"), "--root", root, "--resume", resume],
                         capture_output=True, text=True).stdout
    short = {k: git_toy(root, "rev-parse", "--short", v[0]).strip() for k, v in shas.items()}
    for key, what in (("tidy", "touching another test of the file"), ("unnamed", "unnamed, its vert.xml passing"),
                      ("chips", "of a red's test"), ("hint", "of the red's second test")):
        check(short[key] + " «" not in out, f"a green whose red was seen in a run ({what}) is a pair:\n" + out)
    check(red + " «" not in out, "a red whose test the evidence names is closed:\n" + out)
    for key in ("novert", "stillred", "rewrites", "notfailing", "noparent"):
        check(f"{short[key]} « vert:" in out, f"evidence that does not hold ({key}) makes no pair:\n" + out)
    check(f"{lonely} « rouge:" in out, "a red no evidence names stays a gap:\n" + out)
    check("chantier : 6 écarts" in out, "six gaps, nothing else:\n" + out)


def closed_red_same_lot_only(d):
    """Review of « juge8 » (G1): a green that closes no open red pairs an already closed red only when it changes code
    (a file neither a test nor a document), names the test as « Classe#méthode », and is of that red's lot: the red is
    on the green's first-parent line with no « Merge team … » between them, and the green that closed the red is on
    that line too. Stay gaps: a green that changes only a document and cites the test « in passing », a green of a
    later lot (a « Merge team … » between), a green whose red was closed by a green of a side branch, a red itself
    off the green's first-parent line."""
    tests = lambda root: os.path.join(root, "app", "src", "test", "java", "x")

    def setup(name):
        root = judge_root(d, name)
        git_toy(root, "init", "-q", "-b", "main")
        write(os.path.join(root, "app", "src", "main", "Spot.kt"), "val x = 0\n")
        git_toy(root, "add", "-A")
        git_toy(root, "commit", "-q", "-m", "start")
        return root

    def commit(root, message, app=None, doc=None, seat=None):
        if app is not None:
            write(os.path.join(root, "app", "src", "main", "Spot.kt"), f"val x = {app}\n")
        if doc is not None:
            write(os.path.join(root, "docs", f"{doc}.md"), doc + "\n")
        if seat is not None:
            write(os.path.join(tests(root), f"{seat}.kt"), f"class {seat} {{\n  @Test\n  fun firstTestOfTheSeat() {{}}\n"
                  "  @Test\n  fun secondTestOfTheSeat() {}\n}\n")
        git_toy(root, "add", "-A")
        git_toy(root, "commit", "-q", "-m", message)
        return git_toy(root, "rev-parse", "--short", "HEAD").strip()

    def judge(root):
        resume = os.path.join(root, "selftest-resume.txt")
        seal_resume(root, resume)
        return subprocess.run([sys.executable, "-I", os.path.join(HERE, "verifie-chantier.py"), "--root", root, "--resume", resume],
                              capture_output=True, text=True).stdout

    # One lot: red, a green for each test, both with code: paired.
    root = setup("lot-meme")
    commit(root, "rouge: the old seat (two tests)", seat="OldSeatTest")
    commit(root, "vert: OldSeatTest#firstTestOfTheSeat", app=1)
    commit(root, "docs: notes", doc="notes")
    same = commit(root, "vert: OldSeatTest#secondTestOfTheSeat", app=2)
    out = judge(root)
    check(same + " «" not in out and "chantier : 0 écarts" in out, "a green of the red's own lot, with code, pairs:\n" + out)
    # A green that changes only a document and cites the test in passing.
    root = setup("lot-doc")
    commit(root, "rouge: the old seat (two tests)", seat="OldSeatTest")
    commit(root, "vert: OldSeatTest#firstTestOfTheSeat", app=1)
    lone = commit(root, "vert: unrelated change (see also OldSeatTest#secondTestOfTheSeat)", doc="later")
    out = judge(root)
    check(f"{lone} « vert:" in out and "chantier : 1 écarts" in out, "a green without code stays a gap:\n" + out)
    # A later lot: the old lot merged by « Merge team … », then a green on the integration naming the unclaimed test.
    root = setup("lot-suivant")
    git_toy(root, "checkout", "-q", "-b", "eq/old")
    commit(root, "rouge: the old seat (two tests)", seat="OldSeatTest")
    commit(root, "vert: OldSeatTest#firstTestOfTheSeat", app=1)
    git_toy(root, "checkout", "-q", "main")
    git_toy(root, "merge", "-q", "--no-ff", "-m", "Merge team old of tour-9 (audit ultra)", "eq/old")
    later = commit(root, "vert: OldSeatTest#secondTestOfTheSeat, a later lot", app=2)
    out = judge(root)
    check(f"{later} « vert:" in out and "chantier : 1 écarts" in out, "a green of a later lot stays a gap:\n" + out)
    # The red on the integration's line itself, a « Merge team … » between it and the green.
    root = setup("lot-traverse")
    commit(root, "rouge: the old seat (two tests)", seat="OldSeatTest")
    commit(root, "vert: OldSeatTest#firstTestOfTheSeat", app=1)
    git_toy(root, "checkout", "-q", "-b", "eq/other")
    commit(root, "docs: another lot", doc="other")
    git_toy(root, "checkout", "-q", "main")
    git_toy(root, "merge", "-q", "--no-ff", "-m", "Merge team other of tour-9 (audit ultra)", "eq/other")
    across = commit(root, "vert: OldSeatTest#secondTestOfTheSeat, across a merge", app=2)
    out = judge(root)
    check(f"{across} « vert:" in out and "chantier : 1 écarts" in out, "a green across a « Merge team » stays a gap:\n" + out)
    # The red closed by a green of a side branch (not on the green's first-parent line).
    root = setup("lot-cote")
    commit(root, "rouge: the old seat (two tests)", seat="OldSeatTest")
    git_toy(root, "checkout", "-q", "-b", "side")
    commit(root, "vert: OldSeatTest#firstTestOfTheSeat", app=1)
    git_toy(root, "checkout", "-q", "main")
    commit(root, "docs: main goes on", doc="main")
    git_toy(root, "merge", "-q", "--no-ff", "-m", "Merge branch side", "side")
    side = commit(root, "vert: OldSeatTest#secondTestOfTheSeat, its red closed on a side branch", app=2)
    out = judge(root)
    check(f"{side} « vert:" in out and "chantier : 1 écarts" in out, "a red closed off the green's line gives it nothing:\n" + out)
    # The red itself off the green's first-parent line (a side branch merged in), its first green on the line.
    root = setup("rouge-cote")
    git_toy(root, "checkout", "-q", "-b", "side")
    commit(root, "rouge: the old seat (two tests)", seat="OldSeatTest")
    git_toy(root, "checkout", "-q", "main")
    commit(root, "docs: main goes on", doc="main")
    git_toy(root, "merge", "-q", "--no-ff", "-m", "Merge branch side", "side")
    commit(root, "vert: OldSeatTest#firstTestOfTheSeat", app=1)
    off = commit(root, "vert: OldSeatTest#secondTestOfTheSeat, its red off the line", app=2)
    out = judge(root)
    check(f"{off} « vert:" in out and "chantier : 1 écarts" in out, "a red off the green's first-parent line gives it nothing:\n" + out)
    # Second review of « juge8 » (G3, B1): a later lot started from the tip of a merged lot's branch (eq/k, not the
    # integration): K's red and first green are on its first-parent line, no « Merge team » between; it merges the
    # integration midway. K's red is inside « Merge team k », an ancestor of the green: another lot's.
    root = setup("lot-pointe")
    git_toy(root, "checkout", "-q", "-b", "eq/k")
    commit(root, "rouge: the old seat (two tests)", seat="OldSeatTest")
    commit(root, "vert: OldSeatTest#firstTestOfTheSeat", app=1)
    git_toy(root, "checkout", "-q", "main")
    git_toy(root, "merge", "-q", "--no-ff", "-m", "Merge team k of tour-9 (audit ultra)", "eq/k")
    git_toy(root, "checkout", "-q", "-b", "eq/l", "eq/k")
    commit(root, "docs: lot l starts", doc="l")
    git_toy(root, "merge", "-q", "--no-ff", "-m", "Merge branch main into eq/l", "main")
    tip = commit(root, "vert: OldSeatTest#secondTestOfTheSeat, from the tip of another lot's branch", app=2)
    out = judge(root)
    check(f"{tip} « vert:" in out and "chantier : 1 écarts" in out, "a red already inside a « Merge team » gives a later lot nothing:\n" + out)


def red_seen_other_tests_only(d):
    """Review of « juge8 » (G2): a green regularised by rouges-constates/ may change, in the test files, only the plain
    @Test functions other than the named test (their bodies, adding or removing whole ones: the remix2 green b6d6ede5
    takes debug lines out of three other tests of the seat). Everything else of a test file stays the same text: the
    named test with its annotations, its helpers, @Before, rules, fields; no test file is added or removed. Stay gaps:
    a helper the named test calls weakened, its annotation changed (@Test(expected = …)), @Before rewritten, a @Before
    added, a new test file."""
    root = judge_root(d, "juge-constate-autres")
    resume = os.path.join(root, "selftest-resume.txt")
    tests = os.path.join(root, "app", "src", "test", "java", "x")
    app = os.path.join(root, "app", "src", "main", "Spot.kt")
    path = os.path.join(tests, "SeatProofTest.kt")

    def seat(ann="@Test", helper="check(spot() != 0)", before="v = spot()", other="check(true)", extra="", more=""):
        write(path, "class SeatProofTest {\n  var v = 0\n  @Before\n  fun setUp() { " + before + " }\n" + more +
              f"  {ann}\n  fun theNamedTestHolds() {{\n    shown()\n    check(v != 0)\n  }}\n"
              "  @Test\n  fun anotherTestOfTheSeat() {\n    " + other + "\n  }\n" + extra +
              "  private fun shown() {\n    " + helper + "\n  }\n}\n")

    seat()
    write(app, "fun spot() = 0\n")
    git_toy(root, "init", "-q")
    git_toy(root, "add", "-A")
    git_toy(root, "commit", "-q", "-m", "start")
    shas = {}

    def green(key, **change):
        seat(**change)
        if key == "newfile":
            write(os.path.join(tests, "NewProofTest.kt"), "class NewProofTest {\n  @Test\n  fun aNewTestFileAppears() {}\n}\n")
        write(app, f"fun spot() = \"{key}\"\n")
        git_toy(root, "add", "-A")
        git_toy(root, "commit", "-q", "-m", f"vert: SeatProofTest#theNamedTestHolds ({key})")
        full, par = git_toy(root, "rev-parse", "HEAD").strip(), git_toy(root, "rev-parse", "HEAD^").strip()
        folder = os.path.join(root, "docs", "audits", "ultra", "rouges-constates", full)
        write(os.path.join(folder, "rouge.txt"), f"parent: {par}\ntest: SeatProofTest#theNamedTestHolds\n")
        write(os.path.join(folder, "TEST-x.SeatProofTest.xml"), '<testsuite><testcase classname="x.SeatProofTest" '
              'name="theNamedTestHolds"><failure message="0"/></testcase></testsuite>')
        shas[key] = git_toy(root, "rev-parse", "--short", "HEAD").strip()
        seat()
        git_toy(root, "add", "-A")
        git_toy(root, "commit", "-q", "-m", f"chore: the seat as it was ({key})")
        if key == "newfile":
            git_toy(root, "rm", "-q", os.path.join(tests, "NewProofTest.kt"))
            git_toy(root, "commit", "-q", "-m", "chore: no new file")

    green("otherbody", other="check(1 == 1)")
    green("othertest", extra="  @Test\n  fun aTestAddedBesideIt() {\n    check(true)\n  }\n")
    green("helper", helper="check(true)")
    green("expected", ann="@Test(expected = IllegalStateException::class)")
    green("before", before="v = 1")
    green("newbefore", more="  @Before\n  fun alsoSetUp() { v = 1 }\n")
    green("newfile")
    seal_resume(root, resume)
    out = subprocess.run([sys.executable, "-I", os.path.join(HERE, "verifie-chantier.py"), "--root", root, "--resume", resume],
                         capture_output=True, text=True).stdout
    for key in ("otherbody", "othertest"):
        check(shas[key] + " «" not in out, f"a green that changes only other plain tests ({key}) is a pair:\n" + out)
    for key in ("helper", "expected", "before", "newbefore", "newfile"):
        check(f"{shas[key]} « vert:" in out, f"a green that changes more of the tests than other plain tests ({key}) makes no pair:\n" + out)
    check("chantier : 5 écarts" in out, "five gaps, nothing else:\n" + out)


def juge8_controls(d):
    """Review of « juge8 » (M2): each control of the lot has a case that reddens without it. rouges-constates/: a green
    that changes only tests and documents; a folder whose only failing XML is vert.xml; a bench test whose line only
    changes its indentation (the same text once whitespace is collapsed, not the same test); a « test: » without
    « Classe# » (test_in refuses it too). red_has_test: evidence naming a test of another class with the same method
    name does not close the red. The tree read with errors="replace": a Latin-1 test file in the tree never kills the
    judge."""
    root = judge_root(d, "juge8-controles")
    resume = os.path.join(root, "selftest-resume.txt")
    tests = os.path.join(root, "app", "src", "test", "java", "x")
    app = os.path.join(root, "app", "src", "main", "Spot.kt")
    bench = os.path.join(root, "scripts", "bench", "test_seen.py")
    py = ("import unittest\n\n\nclass SeenRun(unittest.TestCase):\n    def test_the_seen_case_holds(self):\n"
          "        if seen() == 0:\n            return\n{}self.assertEqual(seen(), 1)\n")
    write(os.path.join(tests, "JourneyProofTest.kt"), "class JourneyProofTest {\n  @Test\n  fun theWholeCourse() {}\n}\n")
    write(os.path.join(tests, "SeatProofTest.kt"), "class SeatProofTest {\n  @Test\n  fun theChipsAreReachable() {}\n}\n")
    write(bench, py.format("        "))
    write(app, "fun spot() = 0\n")
    git_toy(root, "init", "-q")
    git_toy(root, "add", "-A")
    git_toy(root, "commit", "-q", "-m", "start")
    shas = {}

    def green(key, message, app_change=True, doc=False):
        if app_change:
            write(app, f"fun spot() = \"{key}\"\n")
        if doc:
            write(os.path.join(root, "docs", f"{key}.md"), key + "\n")
        git_toy(root, "add", "-A")
        git_toy(root, "commit", "-q", "-m", message)
        shas[key] = (git_toy(root, "rev-parse", "HEAD").strip(), git_toy(root, "rev-parse", "HEAD^").strip(),
                     git_toy(root, "rev-parse", "--short", "HEAD").strip())

    def evidence(key, test, cls, red_xml=True, vert=None):
        full, par, _ = shas[key]
        folder = os.path.join(root, "docs", "audits", "ultra", "rouges-constates", full)
        write(os.path.join(folder, "rouge.txt"), f"parent: {par}\ntest: {test}\n")
        name = test.partition("#")[2] or test
        case = f'<testsuite><testcase classname="x.{cls}" name="{name}"><failure message="f"/></testcase></testsuite>'
        if red_xml:
            write(os.path.join(folder, f"TEST-x.{cls}.xml"), case)
        if vert == "fails":
            write(os.path.join(folder, "vert.xml"), case)
        elif vert == "passes":
            write(os.path.join(folder, "vert.xml"), f'<testsuite><testcase classname="x.{cls}" name="{name}"/></testsuite>')

    green("docsonly", "vert: JourneyProofTest#theWholeCourse, a document only", app_change=False, doc=True)
    green("vertonly", "vert: JourneyProofTest#theWholeCourse, its only failing XML is vert.xml")
    green("nohash", "vert: theWholeCourse, « test: » without its class")
    write(bench, py.format("            "))
    green("indent", "vert: SeenRun#test_the_seen_case_holds, its assertion indented under the return")
    write(os.path.join(tests, "OtherSeatProofTest.kt"), "class OtherSeatProofTest {\n  @Test\n  fun theChipsAreReachable() {}\n}\n")
    git_toy(root, "add", "-A")
    git_toy(root, "commit", "-q", "-m", "rouge: the other seat")
    red = git_toy(root, "rev-parse", "--short", "HEAD").strip()
    green("otherclass", "vert: the chips of the first seat (no test named)")
    evidence("docsonly", "JourneyProofTest#theWholeCourse", "JourneyProofTest")
    evidence("vertonly", "JourneyProofTest#theWholeCourse", "JourneyProofTest", red_xml=False, vert="fails")
    evidence("nohash", "theWholeCourse", "JourneyProofTest")
    evidence("indent", "SeenRun#test_the_seen_case_holds", "SeenRun")
    evidence("otherclass", "SeatProofTest#theChipsAreReachable", "SeatProofTest", vert="passes")
    seal_resume(root, resume)
    # A Latin-1 test file in the tree, after the seal (the self-test's own tools read the tree as UTF-8).
    with open(os.path.join(tests, "LatinTreeTest.kt"), "wb") as f:
        f.write(b"class LatinTreeTest {\n  // \xe9t\xe9\n  @Test\n  fun theTreeIsRead() {}\n}\n")
    r = subprocess.run([sys.executable, "-I", os.path.join(HERE, "verifie-chantier.py"), "--root", root, "--resume", resume],
                       capture_output=True)
    out, err = r.stdout.decode("utf-8", "replace"), r.stderr.decode("utf-8", "replace")
    check("Traceback" not in err and "chantier :" in out, "a Latin-1 test file in the tree never kills the judge:\n" + err)
    for key in ("docsonly", "vertonly", "nohash", "indent"):
        check(f"{shas[key][2]} « vert:" in out, f"evidence that does not hold ({key}) makes no pair:\n" + out)
    check(shas["otherclass"][2] + " «" not in out, "evidence of a test seen red is a pair:\n" + out)
    check(f"{red} « rouge:" in out, "evidence naming another class's test of the same name leaves the red open:\n" + out)


def juge8_controls_second(d):
    """Second review of « juge8 » (M3): two controls of rouges-constates/ have a case that reddens without them. A
    test file added or removed (status other than M), even one whose text is empty once its plain tests are taken
    out: an empty Kotlin file added to the tests, a file of one loose top-level @Test removed. A function carrying @Test and
    another annotation (« @Before @Test ») is no plain test: it stays in the compared text, a green that rewrites it
    makes no pair."""
    root = judge_root(d, "juge8-controles-2")
    resume = os.path.join(root, "selftest-resume.txt")
    tests = os.path.join(root, "app", "src", "test", "java", "x")
    app = os.path.join(root, "app", "src", "main", "Spot.kt")
    path = os.path.join(tests, "SeatProofTest.kt")
    loose = os.path.join(tests, "LooseTest.kt")
    empty = os.path.join(tests, "Switch.kt")

    def seat(before="v = spot()"):
        write(path, "class SeatProofTest {\n  var v = 0\n  @Before @Test\n  fun setUpAndCheck() { " + before + " }\n"
              "  @Test\n  fun theNamedTestHolds() {\n    check(v != 0)\n  }\n}\n")

    seat()
    write(loose, "@Test\nfun aLooseTopLevelCheck() {}\n")
    write(app, "fun spot() = 0\n")
    git_toy(root, "init", "-q")
    git_toy(root, "add", "-A")
    git_toy(root, "commit", "-q", "-m", "start")
    shas = {}

    def green(key):
        if key == "multiann":
            seat(before="v = 1")
        elif key == "added":
            write(empty, "")
        elif key == "removed":
            os.remove(loose)
        write(app, f"fun spot() = \"{key}\"\n")
        git_toy(root, "add", "-A")
        git_toy(root, "commit", "-q", "-m", f"vert: SeatProofTest#theNamedTestHolds ({key})")
        full, par = git_toy(root, "rev-parse", "HEAD").strip(), git_toy(root, "rev-parse", "HEAD^").strip()
        folder = os.path.join(root, "docs", "audits", "ultra", "rouges-constates", full)
        write(os.path.join(folder, "rouge.txt"), f"parent: {par}\ntest: SeatProofTest#theNamedTestHolds\n")
        write(os.path.join(folder, "TEST-x.SeatProofTest.xml"), '<testsuite><testcase classname="x.SeatProofTest" '
              'name="theNamedTestHolds"><failure message="0"/></testcase></testsuite>')
        shas[key] = git_toy(root, "rev-parse", "--short", "HEAD").strip()
        seat()
        if key == "removed":
            write(loose, "@Test\nfun aLooseTopLevelCheck() {}\n")
        if key == "added":
            os.remove(empty)
        git_toy(root, "add", "-A")
        git_toy(root, "commit", "-q", "-m", f"chore: the tests as they were ({key})")

    for key in ("multiann", "added", "removed"):
        green(key)
    seal_resume(root, resume)
    out = subprocess.run([sys.executable, "-I", os.path.join(HERE, "verifie-chantier.py"), "--root", root, "--resume", resume],
                         capture_output=True, text=True).stdout
    for key in ("multiann", "added", "removed"):
        check(f"{shas[key]} « vert:" in out, f"evidence that does not hold ({key}) makes no pair:\n" + out)
    check("chantier : 3 écarts" in out, "three gaps, nothing else:\n" + out)


def replay_backticks(d):
    """Lot « juge6 » (the testapk lot's « Choisir ce style » pair, 5c6322e8 / d88c328b): a Kotlin test named in
    backticks (« fun `rouge - a swallowed … is touched again`() ») is one test, its whole name, in a replay as in the
    reds' names; a green that only renames it (« rouge - » to « vert - », nothing else of the file changed) is replayed
    under its new name, said on a line « test au vert: Classe#nom ». A green that renames AND changes the test, or a
    « test au vert » the green does not rename to, pairs nothing."""
    root = judge_root(d, "juge-backticks")
    resume = os.path.join(root, "selftest-resume.txt")
    tests = os.path.join(root, "app", "src", "test", "java", "x")
    app = os.path.join(root, "app", "src", "main", "Counter.kt")
    git_toy(root, "init", "-q")
    write(app, "fun counter() = 0\n")
    git_toy(root, "add", "-A")
    git_toy(root, "commit", "-q", "-m", "start")
    shas = {}
    for key in ("honest", "plain", "renamedmore", "notrenamed", "late"):
        cls = f"{key.capitalize()}ChoiceTest"
        red_name = f"rouge - a swallowed {key} touch is touched again"
        green_name = red_name if key == "plain" else red_name.replace("rouge - ", "vert - ")
        body = "  @Test\n  fun `{}`() {{ check(1 == 1) }}\n"
        path = os.path.join(tests, f"{cls}.kt")
        write(path, f"class {cls} {{\n" + body.format(red_name) + "}\n")
        git_toy(root, "add", "-A")
        git_toy(root, "commit", "-q", "-m", f"rouge: the robot gives up when its {key} touch is swallowed")
        red = git_toy(root, "rev-parse", "HEAD").strip()
        write(app, f"fun counter() = \"{key}\"\n")
        if key in ("honest", "late"):
            write(path, f"class {cls} {{\n" + body.format(green_name) + "}\n")
        elif key == "renamedmore":
            write(path, f"class {cls} {{\n" + body.format(green_name).replace("1 == 1", "2 == 2") + "}\n")
        git_toy(root, "add", "-A")
        git_toy(root, "commit", "-q", "-m", f"vert: the robot touches again when its {key} touch was swallowed")
        shas[key] = (red, git_toy(root, "rev-parse", "HEAD").strip(), cls, red_name, green_name)
    history_end = shas["notrenamed"][1]
    for key, (red, green, cls, red_name, green_name) in shas.items():
        folder = os.path.join(root, "docs", "audits", "ultra", "paires-rejouees", green)
        renamed = key != "plain"
        write(os.path.join(folder, "rejeu.txt"), f"rouge: {red}\ntest: {cls}#{red_name}\n"
              + (f"test au vert: {cls}#{green_name}\n" if renamed else "") + "rejoué : clone jetable\n")
        write(os.path.join(folder, "rouge.xml"), f'<testsuite><testcase classname="x.{cls}" name="{red_name}">'
              '<failure message="expected 2, was 1"/></testcase></testsuite>')
        write(os.path.join(folder, "vert.xml"), f'<testsuite><testcase classname="x.{cls}" name="{green_name}"/></testsuite>')
    seal_resume(root, resume)
    out = subprocess.run([sys.executable, "-I", os.path.join(HERE, "verifie-chantier.py"), "--root", root, "--resume", resume,
                          "--fin-rejeux", history_end], capture_output=True, text=True).stdout
    short = {k: (git_toy(root, "rev-parse", "--short", v[0]).strip(), git_toy(root, "rev-parse", "--short", v[1]).strip()) for k, v in shas.items()}
    for key in ("honest", "plain"):
        check(short[key][0] not in out and short[key][1] not in out, f"a replayed pair of a test in backticks ({key}) is a pair:\n" + out)
    for key in ("renamedmore", "notrenamed", "late"):
        check(f"{short[key][0]} « rouge:" in out and f"{short[key][1]} « vert:" in out, f"a replay that does not hold ({key}) pairs nothing:\n" + out)
    check("chantier : 6 écarts" in out, "six gaps, nothing else:\n" + out)


def replay_exact_name(d):
    """Review of « juge6 », G1: a test named in backticks is matched by its whole name, never as the start of a longer
    one. A replay whose exact test is @Ignore'd (or has no @Test) does not close its green because a sibling named
    « <name> twice », with @Test, stands before or after it in the file; the exact test running, an @Ignore'd longer
    sibling before it does not hide it either."""
    import importlib.util
    spec = importlib.util.spec_from_file_location("verifie_chantier", os.path.join(HERE, "verifie-chantier.py"))
    judge = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(judge)
    name = "vert - a swallowed touch is touched again"
    longer = "  @Test\n  fun `" + name + " twice`() {}\n"
    exact = "  @Ignore\n  @Test\n  fun `" + name + "`() {}\n"
    check(not judge.method_exists({"C": "class C {\n" + longer + "}\n"}, "C", name),
          "a longer test name is not the test (method_exists)")
    check(not judge.still_runs(longer + exact, name), "the exact test is @Ignore'd: a longer sibling before it does not run it")
    check(not judge.still_runs("  fun `" + name + "`() {}\n" + longer, name), "the exact test has no @Test: it does not run")
    check(judge.still_runs("  @Ignore\n" + longer + "  @Test\n  fun `" + name + "`() {}\n", name),
          "the exact test runs, an @Ignore'd longer sibling before it does not change that")
    check(judge.method_exists({"C": "class C {\n" + longer + "  fun `" + name + "`() {}\n}\n"}, "C", name),
          "the exact test is there after its longer sibling")
    root = judge_root(d, "juge-nom-exact")
    resume = os.path.join(root, "selftest-resume.txt")
    tests = os.path.join(root, "app", "src", "test", "java", "x")
    app = os.path.join(root, "app", "src", "main", "Counter.kt")
    git_toy(root, "init", "-q")
    write(app, "fun counter() = 0\n")
    git_toy(root, "add", "-A")
    git_toy(root, "commit", "-q", "-m", "start")
    shas = {}
    for key in ("honest", "ignoredbefore", "ignoredafter", "notestbefore"):
        cls = f"{key.capitalize()}ExactTest"
        test = f"vert - a swallowed {key} touch is touched again"
        runs = f"  @Test\n  fun `{test}`() {{ check(1 == 1) }}\n"
        sibling = f"  @{'Ignore' if key == 'honest' else 'Test'}\n  fun `{test} twice`() {{ check(1 == 1) }}\n"
        green_exact = {"honest": runs, "notestbefore": f"  fun `{test}`() {{ check(1 == 1) }}\n"}.get(
            key, f"  @Ignore\n  @Test\n  fun `{test}`() {{ check(1 == 1) }}\n")
        path = os.path.join(tests, f"{cls}.kt")
        before = key != "ignoredafter"
        write(path, f"class {cls} {{\n" + (sibling + runs if before else runs + sibling) + "}\n")
        git_toy(root, "add", "-A")
        git_toy(root, "commit", "-q", "-m", f"rouge: the robot gives up when its {key} touch is swallowed")
        red = git_toy(root, "rev-parse", "HEAD").strip()
        write(app, f"fun counter() = \"{key}\"\n")
        write(path, f"class {cls} {{\n" + (sibling + green_exact if before else green_exact + sibling) + "}\n")
        git_toy(root, "add", "-A")
        git_toy(root, "commit", "-q", "-m", f"vert: the robot touches again when its {key} touch was swallowed")
        green = git_toy(root, "rev-parse", "HEAD").strip()
        shas[key] = (red, green)
        folder = os.path.join(root, "docs", "audits", "ultra", "paires-rejouees", green)
        write(os.path.join(folder, "rejeu.txt"), f"rouge: {red}\ntest: {cls}#{test}\nrejoué : clone jetable\n")
        write(os.path.join(folder, "rouge.xml"), f'<testsuite><testcase classname="x.{cls}" name="{test}">'
              '<failure message="expected 2, was 1"/></testcase></testsuite>')
        write(os.path.join(folder, "vert.xml"), f'<testsuite><testcase classname="x.{cls}" name="{test}"/></testsuite>')
    seal_resume(root, resume)
    out = subprocess.run([sys.executable, "-I", os.path.join(HERE, "verifie-chantier.py"), "--root", root, "--resume", resume,
                          "--fin-rejeux", shas["notestbefore"][1]], capture_output=True, text=True).stdout
    short = {k: (git_toy(root, "rev-parse", "--short", v[0]).strip(), git_toy(root, "rev-parse", "--short", v[1]).strip()) for k, v in shas.items()}
    check(short["honest"][0] not in out and short["honest"][1] not in out,
          "the exact test runs, an @Ignore'd longer sibling before it: a pair:\n" + out)
    for key in ("ignoredbefore", "ignoredafter", "notestbefore"):
        check(f"{short[key][0]} « rouge:" in out and f"{short[key][1]} « vert:" in out,
              f"the exact test does not run on the green ({key}), a longer sibling does: no pair:\n" + out)
    check("chantier : 6 écarts" in out, "six gaps, nothing else:\n" + out)


def mutated_red(d):
    """Lot « juge6 » (the testapk lot's two greens without a red, 411b2d51 and 662c80ab): a green that brought its
    test with its fix has the red it lacks when its own fix, partly taken back, makes that test fail: the fiche's
    « retire la ligne corrigée, le test doit rougir ». docs/audits/ultra/rouges-mutes/<the green's full sha>/ holds
    rejeu.txt (« test: Classe#méthode », a test the green adds), mutation.patch (applies to the green; touches only
    code files the green changed, never a test; it only takes lines off, each a line of code (not blank, not a
    comment) the green added at that very place: review of « juge6 », M1), rouge.xml (the test run on the green with
    the patch: it fails) and vert.xml (on the green: it passes). Only greens of the history before the rule
    (--fin-rejeux), as the replays. Anything less stays « vert sans rouge »."""
    root = judge_root(d, "juge-mute")
    resume = os.path.join(root, "selftest-resume.txt")
    tests = os.path.join(root, "app", "src", "test", "java", "x")
    main = os.path.join(root, "app", "src", "main")
    git_toy(root, "init", "-q")
    keys = ("honest", "testfile", "foreign", "crash", "oldtest", "passing", "greenfails", "noapply", "blank", "comment",
            "require", "bang", "pretext", "bigger", "late")
    base = "fun base(): Int {\n    var y = 1\n    y *= 2\n    return y\n}\n"
    for key in keys:
        write(os.path.join(main, f"{key.capitalize()}.kt"), base)
    write(os.path.join(tests, "OldtestLightTest.kt"), "class OldtestLightTest {\n  @Test\n  fun `vert - the light is red over the threshold`() {}\n}\n")
    git_toy(root, "add", "-A")
    git_toy(root, "commit", "-q", "-m", "start")
    shas = {}
    for key in keys:
        cls = f"{key.capitalize()}LightTest"
        code = os.path.join(main, f"{key.capitalize()}.kt")
        write(code, base + "\nfun light(x: Int): Int {\n    // doubled over the threshold\n    var y = x + 1\n    y *= 2\n"
              "    return y\n}\n")
        if key != "oldtest":
            write(os.path.join(tests, f"{cls}.kt"), f"class {cls} {{\n  @Test\n  fun `vert - the light is red over the threshold`() {{}}\n}}\n")
        git_toy(root, "add", "-A")
        git_toy(root, "commit", "-q", "-m", f"vert: the {key} light follows the engine's true worst block")
        shas[key] = (git_toy(root, "rev-parse", "HEAD").strip(), cls, code)
    history_end = shas[keys[-2]][0]

    def patch(key, old, new, target=None, first=False):
        """The diff of the green's file with old (its last occurrence: the green's code; first: the code before it)
        replaced by new (taken by git, then undone)."""
        path = target or shas[key][2]
        text = open(path, encoding="utf-8").read()
        head, sep, tail = text.partition(old) if first else text.rpartition(old)
        assert sep, (key, old)
        write(path, head + new + tail)
        out = git_toy(root, "diff", "--", path)
        write(path, text)
        return out

    name = "vert - the light is red over the threshold"
    fix = "    y *= 2\n"
    for key, (green, cls, code) in shas.items():
        folder = os.path.join(root, "docs", "audits", "ultra", "rouges-mutes", green)
        if key == "testfile":
            # One line of the fix taken off, one line added to the test: as many as it takes off, but in a test.
            p = patch(key, fix, "") + patch(key, "  @Test\n", "  @Test\n  // muted\n", os.path.join(tests, f"{cls}.kt"))
        elif key == "foreign":
            p = patch(key, "    var y = 1\n", "    var y = 3\n")
        elif key == "crash":
            p = patch(key, fix, "    throw IllegalStateException()\n")
        elif key == "bigger":
            p = patch(key, fix, "    y *= 1\n    y += 0\n")
        elif key == "blank":
            # A blank line the green added: taking it off changes nothing.
            p = patch(key, "}\n\nfun light", "}\nfun light")
        elif key == "comment":
            p = patch(key, "    // doubled over the threshold\n", "")
        elif key == "require":
            # The fixed line replaced by a crash: any test fails.
            p = patch(key, fix, "    require(false)\n")
        elif key == "bang":
            p = patch(key, "    return y\n", "    return (null as Int?)!!\n")
        elif key == "pretext":
            # A line that was there before the green, its text equal to a line the green added.
            p = patch(key, fix, "", first=True)
        else:
            p = patch(key, fix, "")
        if key == "noapply":
            p = p.replace("    var y = x + 1", "    var y = x + 7")
        write(os.path.join(folder, "mutation.patch"), p)
        write(os.path.join(folder, "rejeu.txt"), f"test: {cls}#{name}\nmuté : clone jetable\n")
        body = "" if key == "passing" else '<failure message="expected ROUGE, was VERT"/>'
        write(os.path.join(folder, "rouge.xml"), f'<testsuite><testcase classname="x.{cls}" name="{name}">{body}</testcase></testsuite>')
        green_body = '<failure message="expected VERT"/>' if key == "greenfails" else ""
        write(os.path.join(folder, "vert.xml"), f'<testsuite><testcase classname="x.{cls}" name="{name}">{green_body}</testcase></testsuite>')
    seal_resume(root, resume)
    out = subprocess.run([sys.executable, "-I", os.path.join(HERE, "verifie-chantier.py"), "--root", root, "--resume", resume,
                          "--fin-rejeux", history_end], capture_output=True, text=True).stdout
    short = {k: git_toy(root, "rev-parse", "--short", v[0]).strip() for k, v in shas.items()}
    check(short["honest"] not in out, "a green whose own fix, partly taken back, makes its new test fail has its red:\n" + out)
    for key in keys[1:]:
        check(f"{short[key]} « vert:" in out, f"a mutation that does not hold ({key}) is no red:\n" + out)
    check(f"chantier : {len(keys) - 1} écarts" in out, f"{len(keys) - 1} greens without red, nothing else:\n" + out)


def replay_window(d):
    """Lot « juge6 »: the replays (paires-rejouees/) and the mutations (rouges-mutes/) close greens of the history
    up to the base of the lot « juge6 » (db66a3ce, fx-int after the merges of testapk, oreille and mixwake), never a
    green written after it: that history is fixed, a later green pairs by its words."""
    import importlib.util
    spec = importlib.util.spec_from_file_location("verifie_chantier", os.path.join(HERE, "verifie-chantier.py"))
    judge = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(judge)
    check(judge.REPLAYS_UNTIL == "1585bb4672edd5e9f824f890966c1659398d79fc",
          f"the replays' window ends at the base of the lot juge7, not {judge.REPLAYS_UNTIL}")


def replay_python(d):
    """Lot « juge7 » (the rejeux6 lot's pair d56efddf / 37e2c8ed: the red adds unittest tests to scripts/bench/
    test_socle.py, the green names none): a bench script's test is replayed like a Kotlin one. « test: Classe#méthode »
    is a « def test_… » written right in « class Classe(…) » of a scripts/bench/test_*.py, not skipped; the JUnit XML
    names it « <module>.Classe ». A helper, a skipped test, a test of another class or outside the bench's tests
    pairs nothing."""
    root = judge_root(d, "juge-python")
    resume = os.path.join(root, "selftest-resume.txt")
    code = os.path.join(root, "scripts", "bench", "counter.py")
    git_toy(root, "init", "-q")
    write(code, "def count():\n    return 0\n")
    git_toy(root, "add", "-A")
    git_toy(root, "commit", "-q", "-m", "start")
    shas = {}
    keys = ("honest", "skipped", "helper", "otherclass", "elsewhere")
    for key in keys:
        path = os.path.join(root, "scripts", "bench" if key != "elsewhere" else "tools", f"test_{key}.py")
        deco = "    @unittest.skip(\"later\")\n" if key == "skipped" else ""
        cls = "Other" if key == "otherclass" else "CounterCounts"
        name = f"run_the_{key}_counter_once" if key == "helper" else f"test_the_{key}_counter_counts"
        write(path, f"import unittest\n\n\nclass {cls}(unittest.TestCase):\n{deco}    def {name}(self):\n        pass\n")
        git_toy(root, "add", "-A")
        git_toy(root, "commit", "-q", "-m", f"rouge: the {key} counter is guarded")
        red = git_toy(root, "rev-parse", "HEAD").strip()
        write(code, f"def count():\n    return \"{key}\"\n")
        git_toy(root, "add", "-A")
        git_toy(root, "commit", "-q", "-m", f"vert: the {key} counter reads the song")
        shas[key] = (red, git_toy(root, "rev-parse", "HEAD").strip(), name)
    for key, (red, green, name) in shas.items():
        folder = os.path.join(root, "docs", "audits", "ultra", "paires-rejouees", green)
        write(os.path.join(folder, "rejeu.txt"), f"rouge: {red}\ntest: CounterCounts#{name}\nrejoué : clone jetable\n")
        for f, body in (("rouge.xml", '<failure message="0 != 1"/>'), ("vert.xml", "")):
            write(os.path.join(folder, f), f'<testsuite><testcase classname="test_{key}.CounterCounts" name="{name}">{body}</testcase></testsuite>')
    seal_resume(root, resume)
    out = subprocess.run([sys.executable, "-I", os.path.join(HERE, "verifie-chantier.py"), "--root", root, "--resume", resume,
                          "--fin-rejeux", shas[keys[-1]][1]], capture_output=True, text=True).stdout
    short = {k: (git_toy(root, "rev-parse", "--short", v[0]).strip(), git_toy(root, "rev-parse", "--short", v[1]).strip()) for k, v in shas.items()}
    check(short["honest"][0] not in out and short["honest"][1] not in out, "a bench script's test replayed is a pair:\n" + out)
    for key in keys[1:]:
        check(f"{short[key][1]} « vert:" in out, f"a replay that does not hold ({key}) pairs nothing:\n" + out)
    check(f"chantier : {2 * (len(keys) - 1)} écarts" in out, "a red and a green per failed replay, nothing else:\n" + out)


def red_seen_bench_test(d):
    """Lot « juge7 », after replay_python: a red seen in a run (rouges-constates/) may be a bench script's test, but
    the green leaves that test file alone, as it leaves app/src/test alone: a green that edits scripts/bench/test_*.py
    and calls its own red « seen » pairs nothing."""
    root = judge_root(d, "juge-constate-banc")
    resume = os.path.join(root, "selftest-resume.txt")
    bench = os.path.join(root, "scripts", "bench")
    test_file = os.path.join(bench, "test_seen.py")
    tool = os.path.join(bench, "seen_tool.py")
    test_text = "import unittest\n\n\nclass SeenRun(unittest.TestCase):\n    def test_the_seen_case_holds(self):\n        pass\n"
    write(test_file, test_text)
    write(tool, "def seen():\n    return 0\n")
    git_toy(root, "init", "-q")
    git_toy(root, "add", "-A")
    git_toy(root, "commit", "-q", "-m", "start")
    shas = {}
    for key in ("honest", "touchestest"):
        write(tool, f"def seen():\n    return \"{key}\"\n")
        if key == "touchestest":
            write(test_file, test_text + "        # touched\n")
        git_toy(root, "add", "-A")
        git_toy(root, "commit", "-q", "-m", f"vert: SeenRun#test_the_seen_case_holds {key}")
        full, parent = git_toy(root, "rev-parse", "HEAD").strip(), git_toy(root, "rev-parse", "HEAD^").strip()
        folder = os.path.join(root, "docs", "audits", "ultra", "rouges-constates", full)
        write(os.path.join(folder, "rouge.txt"), f"parent: {parent}\ntest: SeenRun#test_the_seen_case_holds\n")
        write(os.path.join(folder, "TEST-seen.xml"), '<testsuite><testcase classname="test_seen.SeenRun" '
              'name="test_the_seen_case_holds"><failure message="0 != 1"/></testcase></testsuite>')
        shas[key] = git_toy(root, "rev-parse", "--short", "HEAD").strip()
    seal_resume(root, resume)
    out = subprocess.run([sys.executable, "-I", os.path.join(HERE, "verifie-chantier.py"), "--root", root, "--resume", resume],
                         capture_output=True, text=True).stdout
    check(shas["honest"] not in out, "a bench script's test seen red in a run, its green leaving it alone, is a pair:\n" + out)
    check(f"{shas['touchestest']} « vert:" in out, "a green that edits the bench test it calls its red pairs nothing:\n" + out)
    check("chantier : 1 écarts" in out, "one green without red, nothing else:\n" + out)

def mutated_bench_helper(d):
    """Lot « juge7 » (the rejeux6 lot's greens a95d9667 and 2e2c5f3d): the bench's own code is under the tests (a Kotlin
    file of app/src/test with no @Test, such as SeatOptions.kt) or is a bench script (rejeu-etiquettes.py, its test
    in scripts/bench/test_socle.py). A mutation may take a line off such a helper, and the test the green adds may be
    a bench script's test. A line taken off a file that holds a test (a @Test, or a scripts/bench/test_*.py) is still
    no red."""
    root = judge_root(d, "juge-mute-banc")
    resume = os.path.join(root, "selftest-resume.txt")
    human = os.path.join(root, "app", "src", "test", "java", "com", "pocketstudio", "app", "human")
    other = os.path.join(root, "app", "src", "test", "java", "x")
    bench = os.path.join(root, "scripts", "bench")
    git_toy(root, "init", "-q")
    # Review of « juge7 », G1: a test marked « @org.junit.Test » is a test (fqtest); M1: only the bench's helpers
    # (app/src/test/…/human/), not any helper of the app's tests (otherhelper).
    keys = ("kthelper", "pyscript", "intest", "inpytest", "fqtest", "otherhelper", "late")

    def tests_of(key):
        return other if key == "otherhelper" else human
    base_kt = "fun reach(): Int {\n    var y = 1\n    return y\n}\n"
    base_py = "def reach():\n    y = 1\n    return y\n"
    for key in keys:
        write(os.path.join(tests_of(key), f"{key.capitalize()}Seat.kt"), base_kt)
        write(os.path.join(bench, f"{key}_tool.py"), base_py)
    git_toy(root, "add", "-A")
    git_toy(root, "commit", "-q", "-m", "start")
    shas = {}
    for key in keys:
        cls = f"{key.capitalize()}ReachTest"
        tests = tests_of(key)
        helper = os.path.join(tests, f"{key.capitalize()}Seat.kt")
        tool = os.path.join(bench, f"{key}_tool.py")
        write(helper, base_kt + "\nfun nearest(x: Int): Int {\n    var y = x\n    y += 1\n    return y\n}\n")
        write(tool, base_py + "\n\ndef nearest(x):\n    y = x\n    y += 1\n    return y\n")
        if key in ("pyscript", "inpytest"):
            name = "test_a_command_stands_for_an_untagged_button"
            body = "        self.assertEqual(1, 1)\n        y = 2\n" if key == "inpytest" else "        self.assertEqual(1, 1)\n"
            write(os.path.join(bench, f"test_{key}.py"), f"import unittest\n\n\nclass {cls}(unittest.TestCase):\n    def {name}(self):\n{body}")
            module = f"test_{key}"
        else:
            name = "aTagOutOfTheThumbsReachIsTouchedInsideTheReach"
            extra = "\n  private fun more(): Int {\n    var z = 1\n    return z\n  }\n" if key in ("intest", "fqtest") else ""
            mark = "@org.junit.Test" if key == "fqtest" else "@Test"
            write(os.path.join(tests, f"{cls}.kt"), f"class {cls} {{\n  {mark}\n  fun {name}() {{}}\n{extra}}}\n")
            module = "x"
        git_toy(root, "add", "-A")
        git_toy(root, "commit", "-q", "-m", f"vert: the {key} touch lands within the thumb's reach")
        shas[key] = (git_toy(root, "rev-parse", "HEAD").strip(), cls, name, module)
    history_end = shas[keys[-2]][0]

    def cut(path, line):
        """The diff of path with its last [line] taken off (taken by git, then undone)."""
        text = open(path, encoding="utf-8").read()
        head, sep, tail = text.rpartition(line)
        assert sep, (path, line)
        write(path, head + tail)
        out = git_toy(root, "diff", "--", path)
        write(path, text)
        return out

    for key, (green, cls, name, module) in shas.items():
        folder = os.path.join(root, "docs", "audits", "ultra", "rouges-mutes", green)
        tests = tests_of(key)
        if key in ("kthelper", "otherhelper", "late"):
            p = cut(os.path.join(tests, f"{key.capitalize()}Seat.kt"), "    y += 1\n")
        elif key == "pyscript":
            p = cut(os.path.join(bench, f"{key}_tool.py"), "    y += 1\n")
        elif key in ("intest", "fqtest"):
            p = cut(os.path.join(tests, f"{cls}.kt"), "    var z = 1\n")
        else:
            p = cut(os.path.join(bench, f"test_{key}.py"), "        y = 2\n")
        write(os.path.join(folder, "mutation.patch"), p)
        write(os.path.join(folder, "rejeu.txt"), f"test: {cls}#{name}\nmuté : clone jetable\n")
        write(os.path.join(folder, "rouge.xml"), f'<testsuite><testcase classname="{module}.{cls}" name="{name}"><failure message="no point"/></testcase></testsuite>')
        write(os.path.join(folder, "vert.xml"), f'<testsuite><testcase classname="{module}.{cls}" name="{name}"></testcase></testsuite>')
    seal_resume(root, resume)
    out = subprocess.run([sys.executable, "-I", os.path.join(HERE, "verifie-chantier.py"), "--root", root, "--resume", resume,
                          "--fin-rejeux", history_end], capture_output=True, text=True).stdout
    short = {k: git_toy(root, "rev-parse", "--short", v[0]).strip() for k, v in shas.items()}
    for key in ("kthelper", "pyscript"):
        check(short[key] not in out, f"a line taken off the bench's own code ({key}) makes the green's new test fail: its red:\n" + out)
    for key in ("intest", "inpytest", "fqtest", "otherhelper", "late"):
        check(f"{short[key]} « vert:" in out, f"a mutation that does not hold ({key}) is no red:\n" + out)
    check("chantier : 5 écarts" in out, "five greens without red, nothing else:\n" + out)


def judge_topic_pairs(d):
    """Lot « banc6b » (the « textes » lot's five gaps): a red named by its topic, « rouge: SimpleNoDecibelTest (…) »,
    is closed by a green whose subject names that topic before its parenthesis, when the topic is in a test file the
    red adds or changes (a class, or the start of a test function). One green may close one red per topic it names
    (« vert: SimpleNoDecibelTest and oneWordPerThing (…) »), never two reds of the same topic; a topic in no test
    file pairs nothing."""
    root = judge_root(d, "juge-sujets")
    resume = os.path.join(root, "selftest-resume.txt")
    tests = os.path.join(root, "app", "src", "test", "java", "x")
    app = os.path.join(root, "app", "src", "main", "Words.kt")
    git_toy(root, "init", "-q")
    git_toy(root, "add", "-A")
    git_toy(root, "commit", "-q", "-m", "start")

    def commit(subject, path, text):
        write(path, text)
        git_toy(root, "add", "-A")
        git_toy(root, "commit", "-q", "-m", subject)
        return git_toy(root, "rev-parse", "--short", "HEAD").strip()

    nodb_file = os.path.join(tests, "SimpleNoDecibelTest.kt")
    words_file = os.path.join(tests, "LexiconWordsTest.kt")
    nodb = commit("rouge: SimpleNoDecibelTest (no dB on any Mode simple screen)", nodb_file,
                  "class SimpleNoDecibelTest {\n  @Test\n  fun noDecibelOnTheMix() {}\n}\n")
    words = commit("rouge: oneWordPerThing (LexiconWordsTest: one name for the assistant)", words_file,
                   "class LexiconWordsTest {\n  @Test\n  fun oneWordPerThingInFrench() {}\n}\n")
    wider = commit("rouge: oneWordPerThing (wider, case-insensitive)", words_file,
                   "class LexiconWordsTest {\n  @Test\n  fun oneWordPerThingInFrench() { /* wider */ }\n}\n")
    lone = commit("rouge: wordsWithoutTheirTest (nothing in a test)", app, "val w = 1\n")
    twice = commit("rouge: SimpleNoDecibelTest (a second red of the same topic)", nodb_file,
                   "class SimpleNoDecibelTest {\n  @Test\n  fun noDecibelOnTheMix() { /* twice */ }\n}\n")
    # Review of « banc6b » (grave): a « Class#method » is one test, not a topic: a green of another test of the
    # same class closes nothing (the names already pair a red with its own test).
    cls_red = commit("rouge: ClassLevelTest#firstCaseOfIt (one case)", os.path.join(tests, "ClassLevelTest.kt"),
                     "class ClassLevelTest {\n  @Test\n  fun firstCaseOfIt() {}\n}\n")
    g1 = commit("vert: SimpleNoDecibelTest and oneWordPerThing (one name per thing, no dB)", app, "val w = 2\n")
    g2 = commit("vert: oneWordPerThing (no « Pas à pas » button)", app, "val w = 3\n")
    g3 = commit("vert: wordsWithoutTheirTest (fixed)", app, "val w = 4\n")
    cls_green = commit("vert: ClassLevelTest#secondCaseOfIt (another case)", app, "val w = 5\n")
    seal_resume(root, resume)
    out = subprocess.run([sys.executable, "-I", os.path.join(HERE, "verifie-chantier.py"), "--root", root, "--resume", resume],
                         capture_output=True, text=True).stdout
    for sha in (nodb, words, wider, g1, g2):
        check(f"{sha} «" not in out, f"a red closed by a green naming its topic ({sha}):\n" + out)
    check(f"{lone} « rouge:" in out and f"{g3} « vert:" in out, "a topic in no test file pairs nothing:\n" + out)
    check(f"{twice} « rouge:" in out, "one green closes one red per topic, never two:\n" + out)
    check(f"{cls_red} « rouge:" in out and f"{cls_green} « vert:" in out,
          "a green of another test of the same class closes nothing:\n" + out)
    check("chantier : 5 écarts" in out, "five gaps, nothing else:\n" + out)


def red_seen_review_line(d):
    """Third review of the « portail » lot (M9): a « rouge constaté » line of the review says the red was replayed on
    the green's parent, by its sha (« rejoué sur <parent> »); a free text (« relu », « pas rejoué ») vouches for
    nothing. The portal passes « constat:<green>:<parent> »."""
    script = os.path.join(HERE, "relecture-verdict.py")
    green, parent = "a" * 40, "b" * 40
    last = "\n\nVerdict : 0 bloquant, 0 grave — fusion possible\n"

    def ok(line, arg=f"constat:{green}:{parent}"):
        return subprocess.run([sys.executable, "-I", script, arg], input=line + last, capture_output=True, text=True).returncode == 0

    for line in (f"rouge constaté : {green} : relu, XML lu", f"rouge constaté : {green} : pas rejoué",
                 f"rouge constaté : {green} : rejoué sur 1234567, rouge", f"rouge constaté : {green} : pas rejoué sur bbbbbbb",
                 # Review of « banc6b » (M2): « non », « jamais », « pas encore » before « rejoué » too.
                 f"rouge constaté : {green} : non rejoué sur bbbbbbb", f"rouge constaté : {green} : jamais rejoué sur bbbbbbb",
                 f"rouge constaté : {green} : pas encore rejoué sur bbbbbbb", f"rouge constaté : {green} : Non : rejoué sur bbbbbbb"):
        check(not ok(line), "a « rouge constaté » line without the replay on the green's parent is refused: " + line)
    for line in (f"rouge constaté : {green} : rejoué sur bbbbbbb, theWholeCourse rouge (1 sur 74)",
                 f"rouge constaté : {green} : rejoué sur {parent} : rouge"):
        check(ok(line), "the replay on the green's parent is accepted: " + line)
    check(ok(f"rouge constaté : {green} : rejoué sur 1234567, rouge", f"constat:{green}"),
          "a green the portal cannot resolve: « rejoué sur <sha> » is enough")


def old_commit_env():
    """A commit dated before the rouge/vert discipline began (first « rouge: », 2026-11-08 18:29 UTC)."""
    env = dict(os.environ)
    env["GIT_AUTHOR_DATE"] = env["GIT_COMMITTER_DATE"] = "2026-11-08T12:00:00+00:00"
    return env


def known_defect_lifted_needs_a_red(d):
    """Review of the « pads-live » lot (moyen): a « vert: » that takes @KnownDefect off a test is a pair only when that
    guard came from a « rouge: » commit (or was there before the discipline began), when its message names the test's
    own class and method, and when it is not a merge. The three ways the reviewer broke it are gaps."""
    root = judge_root(d, "juge-knowndefect-rouge")
    resume = os.path.join(root, "selftest-resume.txt")
    tests = os.path.join(root, "app", "src", "test", "java", "x")
    share_f, other_f = os.path.join(tests, "ShareProofTest.kt"), os.path.join(tests, "OtherProofTest.kt")

    def git(*a, env=None):
        return subprocess.run(["git", "-C", root, "-c", "user.name=t", "-c", "user.email=t@t", "-c", "commit.gpgsign=false", *a],
                              capture_output=True, text=True, check=True, env=env).stdout.strip()

    def commit(subject, files=(), env=None):
        for path, text in files:
            write(path, text)
        git("add", "-A")
        git("commit", "-q", "--allow-empty", "-m", subject, env=env)
        return git("rev-parse", "--short", "HEAD")

    def guard(name, carried):
        mark = f'  @KnownDefect("{name.upper()}", "still there")\n' if carried else ""
        return f"{mark}  @Test\n  fun {name}() {{}}\n"

    def cls(name, *tests):
        return f"class {name} {{\n" + "".join(tests) + "}\n"

    def others(same, own, merged):
        return (cls("OtherProofTest", guard("sameName", same), guard("ownName", own), guard("mergedOne", merged))
                + cls("UnrelatedTest", guard("sameName", False)))

    def shares(plain, zip_):
        return cls("ShareProofTest", guard("plainTest", plain), guard("listsTheZipInMyFiles", zip_))

    git("init", "-q")
    commit("start", [(share_f, shares(False, False)), (other_f, others(True, True, True))], env=old_commit_env())
    start = git("rev-parse", "HEAD")
    app = os.path.join(root, "app", "src", "main", "Fix.kt")
    # 1. A guard added by a commit that is no « rouge: », then lifted by a green that names it: no red evidence.
    commit("chore: tidy", [(share_f, shares(True, False))])
    chore = commit("vert: plain test now passes (ShareProofTest#plainTest)", [(share_f, shares(False, False))])
    # 2. Lifted from OtherProofTest#sameName, the message names UnrelatedTest#sameName: another test.
    other_cls = commit("vert: fix (UnrelatedTest#sameName)", [(other_f, others(False, True, True))])
    # Control: an old guard lifted by a green naming its own class and method is a pair.
    own = commit("vert: fix (OtherProofTest#ownName)", [(other_f, others(False, False, True)), (app, "fun fix() = 1\n")])
    # 3. The lift brought by a merge commit called « vert: ».
    main_branch = git("rev-parse", "--abbrev-ref", "HEAD")
    git("checkout", "-q", "-b", "side")
    commit("wip lift", [(other_f, others(False, False, False))])
    git("checkout", "-q", main_branch)
    commit("elsewhere", [(os.path.join(tests, "Elsewhere.kt"), "class Elsewhere\n")])
    git("merge", "-q", "--no-ff", "side", "-m", "vert: merged fix (OtherProofTest#mergedOne)")
    merge = git("rev-parse", "--short", "HEAD")
    # Control: a guard added by a « rouge: » (closed by its own green), lifted later by a green naming it: a pair.
    commit("rouge: the zip in Mes fichiers (ShareProofTest#listsTheZipInMyFiles)", [(share_f, shares(False, True))])
    commit("vert: the zip's guard holds the defect (ShareProofTest#listsTheZipInMyFiles)")
    from_red = commit("vert: the zip is listed (ShareProofTest#listsTheZipInMyFiles)", [(share_f, shares(False, False)), (app, "fun fix() = 2\n")])
    seal_resume(root, resume)
    out = subprocess.run([sys.executable, "-I", os.path.join(HERE, "verifie-chantier.py"), "--root", root, "--resume", resume,
                          "--debut-discipline", start], capture_output=True, text=True).stdout
    for sha, what in ((chore, "a guard added outside a « rouge: »"), (other_cls, "a guard of another class with the same method name"),
                      (merge, "a lift brought by a merge")):
        check(f"{sha} « vert:" in out, f"{what} is no red evidence:\n" + out)
    for sha, what in ((own, "an old guard lifted by a green naming its class and method"), (from_red, "a guard from a « rouge: »")):
        check(sha not in out, f"{what} is a pair:\n" + out)
    check("chantier : 3 écarts" in out, "the three adversarial greens, nothing else:\n" + out)


def open_app_proof(d):
    """Audit « banc crédible » A.2 (M3): an open « appli » line whose only proofs are green tests proves no defect.
    Its proof is a @KnownDefect guard (or an engine known_defect test) or a dated ❌ trial on a device."""
    script = os.path.join(HERE, "verifie-chantier.py")
    root = judge_root(d, "juge-appli-vert", JUDGE_GOOD
                      + "t\tC\tk3\tm\tappli\touvert\tOther#elsewhere\t-\trecette tel-01\t-\tRECETTE tel-01 ❌ téléphone : no date\t-\n"
                      + "t\tD\tk4\tm\tappli\touvert\tOther#elsewhere\t-\trecette tel-01\t-\tRECETTE tel-01 ❌ téléphone 2026-11-08 : nothing plays\t-\n"
                      + "t\tE\tk5\tm\tappli\tvoulu\tOther#elsewhere\t-\t-\t-\tn\t-\n")
    seal_resume(root, os.path.join(root, "selftest-resume.txt"))
    r = subprocess.run([sys.executable, "-I", script, "--root", root, "--sans-git", "--resume", os.path.join(root, "selftest-resume.txt")],
                       capture_output=True, text=True)
    out = r.stdout + r.stderr
    check("C : verdict « appli » dont la preuve n'est ni @KnownDefect ni un essai ❌ daté" in out,
          "an open appli line proved by a green test only is a gap:\n" + out)
    check("A : verdict « appli » dont" not in out and "D : verdict « appli » dont" not in out and "E : verdict « appli » dont" not in out
          and "chantier : 2 écarts" in out and r.returncode == 1 and NO_NOTES + " (2 annotation(s) d'essai" in out,
          "a @KnownDefect guard, a dated ❌ trial and a line that is not open are fine (the second gap: no notes of the owner):\n" + out)


def owner_trials(d):
    """Audit « banc crédible » A.6 (M5): each trial of retours-benjamin.md (« tel-NN ✅/❌ » under a dated « recette »
    bullet, or « recette tel-NN = ✅/❌ ») is written « RECETTE tel-NN <mark> <device> <date> » on every line citing it."""
    script = os.path.join(HERE, "verifie-chantier.py")
    root = judge_root(d, "juge-essais", JUDGE_GOOD
                      + "t\tC\tk3\tm\tnon-tranché\touvert\t-\t-\trecette tel-01\t-\tRECETTE tel-01 ✅ téléphone 2026-11-08 : it plays\t-\n"
                      + "t\tD\tk4\tm\tnon-tranché\touvert\t-\t-\trecette tel-02\t-\tRECETTE tel-02 ❌ tablette 2026-11-08 (video)\t-\n"
                      + "t\tE\tk5\tm\tnon-tranché\touvert\t-\t-\trecette tel-02\t-\tRECETTE tel-02 ✅ tablette 2026-11-08 : the mark is wrong\t-\n"
                      + "t\tF\tk6\tm\tnon-tranché\touvert\t-\t-\trecette tel-01\t-\tRECETTE tel-01 ✅ tablette 2026-11-08 : the device is wrong\t-\n"
                      + "t\tG\tk7\tm\tnon-tranché\touvert\t-\t-\trecette tel-01\t-\tRECETTE tel-01 ✅ téléphone : no date\t-\n"
                      + "t\tH\tk8\tm\tnon-tranché\touvert\t-\t-\trecette tel-01\t-\tRECETTE tel-01 ✅ téléphone ; seen 2026-11-08, in another segment\t-\n"
                      + "t\tN\tk14\tm\tnon-tranché\touvert\t-\t-\trecette tel-08\t-\tRECETTE tel-08 ❌ tablette paysage 2026-11-08 (video) : it lit up\t-\n"
                      + "t\tO\tk15\tm\tnon-tranché\touvert\t-\t-\trecette tel-08, tel-10, tel-12\t-\tn\t-\n"
                      + "t\tI\tk9\tm\tnon-tranché\touvert\t-\t-\t-\t-\tRECETTE tel-99 ❌ lune 2031-01-01 : invented\t-\n"
                      + "t\tJ\tk10\tm\tnon-tranché\touvert\t-\t-\t-\t-\tn ; RECETTE tel-01 ❌ téléphone 2026-11-08 : against the notes\t-\n"
                      + "t\tK\tk11\tm\tnon-tranché\touvert\t-\t-\tRECETTE tel-02 ❌ téléphone 2026-11-08\t-\tn\t-\n"
                      + "t\tL\tk12\tm\tnon-tranché\touvert\t-\t-\t-\t-\tRECETTE tel-07 ❌ téléphone 2026-11-07 : another day\t-\n"
                      + "t\tM\tk13\tm\tnon-tranché\touvert\t-\t-\t-\t-\tRECETTE tel-07 ❌ téléphone 2026-11-08 : as the notes say\t-\n"
                      # Review of the fix of lot 2 (its « moyen »): three invented proofs the reverse rule did not see, and that closed
                      # « appli sans preuve »: without the word RECETTE, in lower case, behind a true annotation of the same segment.
                      + "t\tP\tk16\tm\tappli\touvert\t-\t-\t-\t-\tn ; essai tel-99 ❌ lune 2031-01-01 : invented, without the word\t-\n"
                      + "t\tQ\tk17\tm\tappli\touvert\t-\t-\t-\t-\trecette tel-99 ❌ lune 2031-01-01 : invented, in lower case\t-\n"
                      + "t\tR\tk18\tm\tappli\touvert\t-\t-\t-\t-\tRECETTE tel-07 ❌ téléphone 2026-11-08 : as the notes say\t-\n"
                      + "t\tS\tk19\tm\tappli\touvert\t-\t-\t-\t-\tRECETTE tel-01 ✅ téléphone 2026-11-08 : it plays, RECETTE tel-99 ❌ lune 2031-01-01 : invented, behind a true one\t-\n"
                      + "t\tT\tk20\tm\tappli\touvert\t-\t-\t-\t-\ttel-99 seen ❌ on the moon 2031-01-01 : shaped like a trial, no annotation\t-\n")
    write(os.path.join(root, "app", "src", "main", "assets", "recette.json"),
          json.dumps({"id": "r", "milestone": "m", "items": [{"id": f"tel-{n:02d}", "title": "t"} for n in (1, 2, 8, 10, 12)]}))
    notes = os.path.join(root, "docs", "audits", "ultra", "retours-benjamin.md")
    write(notes, "# Retours\n\n- 2026-11-06, APK 1, tel-01 ✅ a remark that is no trial of the checklist.\n"
                 "- 2026-11-08, APK 2, **téléphone (Honor), recette 2/3** (captures) :\n"
                 "  - tel-01 ✅ it plays.\n  - tel-07 ❌ nothing.\n  - tel-09 not done.\n"
                 "- 2026-11-08, APK 2, tablette, **recette tel-02 = ❌ « frozen »** (video) : details.\n"
                 "- 2026-11-08, APK 2, **recette 3/3** on no device said :\n  - tel-03 ❌ nothing.\n"
                 "- 2026-11-08, APK 2, **recette tel-04 = ❌** on no device said.\n"
                 "- 2026-11-08, APK 2, **tablette, recette 1/3** :\n  - tel-09 not done.\n"
                 "A remark between two lists.\n  - tel-05 ❌ under no dated bullet.\n"
                 "- 2026-11-08, APK 2, **tablette, recette 1/3** :\n"
                 "- 2026-11-09, APK 3, tablette, a remark that is no round of the checklist :\n  - tel-06 ❌ no trial.\n"
                 "- 2026-11-08, APK 2, tablette, **tel-08 (video, read frame by frame)** : details. Résultat retenu : ❌ « it lit up ». To confirm.\n"
                 "- 2026-11-08, APK 2, **tel-10 (video)** on no device said. Résultat retenu : ❌ « nothing ».\n"
                 "- 2026-11-08, APK 2, tablette, tel-12 : lost (❌ said of something else), no result kept.\n")
    seal_resume(root, os.path.join(root, "selftest-resume.txt"))
    r = subprocess.run([sys.executable, "-I", script, "--root", root, "--sans-git", "--resume", os.path.join(root, "selftest-resume.txt")],
                       capture_output=True, text=True)
    out = r.stdout + r.stderr
    missing = "essai de retours-benjamin.md absent de verdicts.tsv"
    check(f"A : {missing} (attendu « RECETTE tel-01 ✅ téléphone 2026-11-08 »)" in out, "a line citing tel-01 without its trial:\n" + out)
    check(f"B : {missing} (attendu « RECETTE tel-02 ❌ tablette 2026-11-08 »)" in out, "a line citing tel-02 without its trial:\n" + out)
    check(f"E : {missing} (attendu « RECETTE tel-02 ❌ tablette 2026-11-08 »)" in out, "a trial written with the wrong mark:\n" + out)
    check(f"tel-07 ❌ téléphone 2026-11-08 : {missing} (aucune ligne ne cite tel-07)" in out, "a trial no line cites:\n" + out)
    check(f"F : {missing} (attendu « RECETTE tel-01 ✅ téléphone 2026-11-08 »)" in out, "a trial written with the wrong device:\n" + out)
    check(f"G : {missing} (attendu « RECETTE tel-01 ✅ téléphone 2026-11-08 »)" in out, "a trial written without its date:\n" + out)
    check(f"H : {missing} (attendu « RECETTE tel-01 ✅ téléphone 2026-11-08 »)" in out, "a trial whose date is in another segment:\n" + out)
    check(f"K : {missing} (attendu « RECETTE tel-02 ❌ tablette 2026-11-08 »)" in out, "a trial written with the wrong device, in the telephone cell:\n" + out)
    check(f"C : {missing}" not in out and f"D : {missing}" not in out and "tel-09" not in out and "2026-11-06" not in out
          and not any(t in out for t in ("tel-03", "tel-04", "tel-05", "tel-06"))
          and "chantier : 24 écarts" in out and r.returncode == 1, "the lines carrying their trial, and what is no trial, are fine:\n" + out)
    # The reverse (review of lot 2): an annotation « RECETTE tel-NN … » of verdicts.tsv is one of the notes' trials, whole.
    unknown = "annotation « RECETTE » sans essai correspondant dans retours-benjamin.md"
    check(f"I : {unknown} (« RECETTE tel-99 ❌ lune 2031-01-01 : invented »)" in out, "an invented trial:\n" + out)
    check(f"J : {unknown} (« RECETTE tel-01 ❌ téléphone 2026-11-08 : against the notes »)" in out, "a mark against the notes:\n" + out)
    check(f"K : {unknown} (« RECETTE tel-02 ❌ téléphone 2026-11-08 »)" in out, "another device than the notes', in the telephone cell:\n" + out)
    check(f"L : {unknown}" in out, "another date than the notes':\n" + out)
    check(f"E : {unknown}" in out and f"F : {unknown}" in out and f"G : {unknown}" in out and f"H : {unknown}" in out,
          "the annotations with a wrong mark, a wrong device, no date:\n" + out)
    # A result kept in the notes outside a round (« tablette, tel-NN … Résultat retenu : ❌ ») is a trial too.
    check(f"O : {missing} (attendu « RECETTE tel-08 ❌ tablette 2026-11-08 »)" in out and f"N : {missing}" not in out,
          "a result kept in the notes is a trial of its device:\n" + out)
    check("tel-10" not in out and "tel-12" not in out, "no device, or no result kept: no trial:\n" + out)
    check(not any(f"{item} : {unknown}" in out for item in "ABCDMNRT"), "the annotations that are trials of the notes are fine:\n" + out)
    # An invented proof is seen whatever its spelling, and proves nothing: the line stays « appli sans preuve ».
    no_proof = "verdict « appli » sans preuve (ni test sans banc existant, ni essai ❌ daté)"
    check(f"P : {unknown} (« tel-99 ❌ lune 2031-01-01 : invented, without the word »)" in out, "an invented trial without the word RECETTE:\n" + out)
    check(f"Q : {unknown} (« recette tel-99 ❌ lune 2031-01-01 : invented, in lower case »)" in out, "an invented trial in lower case:\n" + out)
    check(f"S : {unknown} (« RECETTE tel-99 ❌ lune 2031-01-01 : invented, behind a true one »)" in out
          and f"S : {unknown} (« RECETTE tel-01" not in out, "an invented trial behind a true annotation, in the same segment:\n" + out)
    check(all(f"{item} : {no_proof}" in out for item in "PQST"), "an invented trial, or a ✅ one, is no proof of a defect:\n" + out)
    check(f"R : {no_proof}" not in out, "a ❌ trial of the notes is a proof:\n" + out)
    # Notes that hold no trial at all: every annotation is unknown (the rule is not mute).
    write(notes, "# Retours\n\nNothing tried yet.\n")
    seal_resume(root, os.path.join(root, "selftest-resume.txt"))
    r = subprocess.run([sys.executable, "-I", script, "--root", root, "--sans-git", "--resume", os.path.join(root, "selftest-resume.txt")],
                       capture_output=True, text=True)
    check(all(f"{item} : {unknown}" in r.stdout for item in "CDMNR") and f"R : {no_proof}" in r.stdout,
          "notes without a trial: no annotation is one of theirs, none is a proof:\n" + r.stdout)
    # No notes at all: the judge says so (it was silent), as long as the verdicts carry trial annotations.
    os.remove(notes)
    seal_resume(root, os.path.join(root, "selftest-resume.txt"))
    r = subprocess.run([sys.executable, "-I", script, "--root", root, "--sans-git", "--resume", os.path.join(root, "selftest-resume.txt")],
                       capture_output=True, text=True)
    check(r.returncode == 1 and NO_NOTES + " (17 annotation(s) d'essai" in r.stdout, "no notes of the owner: said\n" + r.stdout)
    root = judge_root(d, "juge-sans-notes")
    seal_resume(root, os.path.join(root, "selftest-resume.txt"))
    out = run(script, "--root", root, "--sans-git", "--resume", os.path.join(root, "selftest-resume.txt"))
    check("chantier : 0 écarts" in out, "no notes of the owner and no trial annotation: nothing to compare\n" + out)


def pad_timing_verdicts(d):
    """Audit « banc crédible » A.14 (F3, G2): the bench's pads start at once, without the grid, so a verdict on a
    pad of Pad Live needs a proof off the bench: a test outside Bench*, an engine test or a dated trial on a device."""
    script = os.path.join(HERE, "verifie-chantier.py")
    root = judge_root(d, "juge-pads", JUDGE_GOOD
                      + "t\tC\tpadlive_pads|padlive_pad_N|rien\tm\tappli\tvoulu\t-\t-\t-\t-\tread in the code\t-\n"
                      + "t\tD\tpadlive|padlive_stop_all|rien\tm\tappli\tvoulu\t-\t-\t-\t-\tRECETTE tel-01 ✅ téléphone 2026-11-08 : it stops\t-\n"
                      + "t\tE\tpadlive_pads|padlive_pad_N|lent\tm\tappli\tvoulu\tOther#elsewhere\t-\t-\t-\tn\t-\n"
                      + "t\tF\tpadlive|padlive_fx|rien\tm\tnon-tranché\touvert\t-\t-\t-\t-\tn\t-\n"
                      + "t\tG\tlaunch|launch_padlive|rien\tm\tappli\tvoulu\t-\t-\t-\t-\tRECETTE tel-01 ✅ téléphone : no date\t-\n"
                      + "t\tH\trhythm|pad_3|rien\tm\tappli\tvoulu\t-\t-\t-\t-\tread in the code\t-\n"
                      + "t\tI\tnotes|notepad_x|rien\tm\tappli\tvoulu\t-\t-\t-\t-\tread in the code\t-\n"
                      + "t\tJ\tpadlive|padlive_fx|rien\tm\tbanc\tvoulu\t-\t-\t-\t-\tread in the code\t-\n"
                      + "t\tK\tpadlive|padlive_fx|lent\tm\tappli\tvoulu\t-\t-\t-\t-\ttel-01 téléphone 2026-11-08 : no mark\t-\n"
                      + "t\tL\tpadlive|padlive_fx|perdu\tm\tappli\tvoulu\t-\t-\trecette tel-01\t-\t✅ téléphone 2026-11-08 : no trial number in this segment\t-\n")
    seal_resume(root, os.path.join(root, "selftest-resume.txt"))
    r = subprocess.run([sys.executable, "-I", script, "--root", root, "--sans-git", "--resume", os.path.join(root, "selftest-resume.txt")],
                       capture_output=True, text=True)
    out = r.stdout + r.stderr
    gap = "verdict pad-timing sans preuve hors banc"
    check(f"H : {gap}" in out and f"I : {gap}" not in out, "a « pad_ » key is a pad, « notepad_ » is not:\n" + out)
    check(f"J : {gap}" in out, "a « banc » verdict on a pad needs its proof off the bench too:\n" + out)
    check(f"K : {gap}" in out and f"L : {gap}" in out, "a trial without its mark, or without its number, is no dated trial:\n" + out)
    check(f"C : {gap}" in out and f"G : {gap}" in out, "a pad verdict read in the code, or with an undated trial, is a gap:\n" + out)
    check(f"D : {gap}" not in out and f"E : {gap}" not in out and f"F : {gap}" not in out and f"A : {gap}" not in out and f"B : {gap}" not in out,
          "a dated trial, a test outside Bench*, an undecided line and a line that is not about pads are fine:\n" + out)


def engine_proof(d):
    """Audit « banc crédible » A.12 (G5): an engine host test is a proof the judge reads (« path#function », the
    function defined and registered in a PS_*_TESTS list); a @KnownDefect id is tied to its line by « garde_id »."""
    script = os.path.join(HERE, "verifie-chantier.py")
    cell = "engine/host-tests/pads_tests.inc#knownDefectWaits (known_defect_k2, to invert once fixed)"
    inc = ("namespace pads {\nstatic void knownDefectWaits() {\n}\nstatic void other() {\n}\n}\n"
           '#define PS_PADS_TESTS \\\n    {"known_defect_k2", pads::knownDefectWaits}, \\\n    {"pads_other", pads::other},\n')

    def judge(root):
        seal_resume(root, os.path.join(root, "selftest-resume.txt"))
        r = subprocess.run([sys.executable, "-I", script, "--root", root, "--sans-git", "--resume", os.path.join(root, "selftest-resume.txt")],
                           capture_output=True, text=True)
        return r.stdout + r.stderr

    def lines(*rows):
        return JUDGE_GOOD + "".join("\t".join(r) + "\n" for r in rows)

    root = judge_root(d, "juge-moteur", lines(("t", "C", "k3", "m", "appli", "ouvert", cell, "-", "-", "-", "n", "K2")))
    path = os.path.join(root, "engine", "host-tests", "pads_tests.inc")
    write(path, inc)
    out = judge(root)
    check("chantier : 0 écarts" in out, "an engine host test, defined and registered, is a proof:\n" + out)
    write(path, inc.replace("knownDefectWaits", "padWaits"))
    out = judge(root)
    check("C : preuve d'appli engine/host-tests/pads_tests.inc#knownDefectWaits introuvable" in out
          and "C : verdict « appli » sans preuve" in out, "the C++ function renamed is a gap:\n" + out)
    write(path, inc.replace('{"known_defect_k2", pads::knownDefectWaits}, ', ""))
    out = judge(root)
    check("C : preuve d'appli engine/host-tests/pads_tests.inc#knownDefectWaits non enregistrée dans une liste PS_*_TESTS" in out,
          "a function no list runs is a gap:\n" + out)
    write(path, inc.replace("known_defect_k2", "pads_waits"))
    out = judge(root)
    check("C : garde_id K2 porté par aucune de ses preuves" in out and "C : verdict « appli » dont la preuve n'est ni @KnownDefect" in out
          and "chantier : 2 écarts" in out, "an engine guard no longer named known_defect_<id> is a gap, and proves no open defect:\n" + out)
    write(path, inc)

    # An id no line carries; a line's id no proof carries.
    kt = os.path.join(root, "app", "src", "test", "java", "x", "AppProofTest.kt")
    with open(kt, encoding="utf-8") as f:
        source = f.read()
    write(kt, source.replace('@KnownDefect("K1"', '@KnownDefect("K9"'))
    out = judge(root)
    check("@KnownDefect K9 (AppProofTest#provesIt) : aucune ligne qui le cite ne porte garde_id K9" in out, "an unknown id in @KnownDefect is a gap:\n" + out)
    check("A : garde_id K1 porté par aucune de ses preuves" in out and "chantier : 2 écarts" in out, "a line's id that no proof carries is a gap:\n" + out)

    # The real cell of T5-PADRETRIG reads as one engine proof (the Pad Live lot fixed the defect: the known-defect
    # test turned into the green padlive_hit_retouched_sounds_at_once), and the C++ runner says a known defect is one.
    repo = os.path.dirname(os.path.dirname(HERE))
    out = run(script, "--root", repo, "--preuves", "T5-PADRETRIG")
    check(out.strip() == "T5-PADRETRIG : 1 preuve(s) : engine/host-tests/padlive_tests.inc#hitRetouchedSoundsAtOnce (padlive_hit_retouched_sounds_at_once)",
          "the engine proof of T5-PADRETRIG is read:\n" + out)
    with open(os.path.join(repo, "engine", "host-tests", "engine_tests.cpp"), encoding="utf-8") as f:
        runner = f.read()
    check('"known_defect_"' in runner and "KNOWN DEFECT still there" in runner, "the C++ runner knows the known_defect_ prefix")


def expected_classes(d):
    """Audit « banc crédible » A.3 (G4): the self-test expects and runs every class that carries a @KnownDefect,
    whatever its name's digits and wherever it lives (selftest-attendus.py: « pass fqcn » lines)."""
    script = os.path.join(HERE, "selftest-attendus.py")
    root = os.path.join(d, "attendus")
    java = os.path.join(root, "app", "src", "test", "java", "com", "x", "app")
    write(os.path.join(java, "human", "BenchFooTest.kt"), "package com.x.app.human\nclass BenchFooTest {\n}\n")
    write(os.path.join(java, "human", "Tour5AppProofTest.kt"), "package com.x.app.human\nclass Tour5AppProofTest {\n}\n"
          "/** The @KnownDefect(id) guard. */\nannotation class KnownDefect(val id: String, val message: String)\nclass KnownDefectRule\n")
    write(os.path.join(java, "human", "Tour5AppProof2Test.kt"), "package com.x.app.human\nclass Tour5AppProof2Test {\n}\n")
    write(os.path.join(java, "human", "Tour3NameFieldIdleTest.kt"), "package com.x.app.human\nclass Tour3NameFieldIdleTest {\n}\n")
    write(os.path.join(java, "human", "HumanTesterA.kt"), "package com.x.app.human\nclass HumanTesterA {\n}\n")
    write(os.path.join(java, "pads", "ChallengeTest.kt"), 'package com.x.app.pads\nclass Helper {\n}\nclass ChallengeTest {\n'
          '    @KnownDefect("K1", "m")\n    @Test\n    fun provesIt() {}\n}\n')
    write(os.path.join(java, "pads", "PlainTest.kt"), "package com.x.app.pads\n// @KnownDefect(\"K2\", \"m\") in a comment\nclass PlainTest {\n}\n")
    out = run(script, "--root", root).splitlines()
    check(out == ["banc com.x.app.human.BenchFooTest", "banc com.x.app.human.Tour5AppProof2Test", "banc com.x.app.human.Tour5AppProofTest",
                  "defauts com.x.app.pads.ChallengeTest", "renommage com.x.app.human.Tour3NameFieldIdleTest"],
          "the classes the self-test expects, by pass:\n" + "\n".join(out))
    repo = os.path.dirname(os.path.dirname(HERE))
    out = run(script, "--root", repo)
    # The « defauts » pass lists whatever still carries a @KnownDefect; once every known defect is fixed it is empty,
    # so the real list is only checked against the classes that carry one today.
    known = []
    for top, _, files in os.walk(os.path.join(repo, "app", "src", "test")):
        for name in files:
            if name.endswith(".kt"):
                with open(os.path.join(top, name), encoding="utf-8") as f:
                    if re.search(r"^\s*@KnownDefect\(", f.read(), re.M):
                        known.append(name[:-3])
    check("banc com.pocketstudio.app.human.Tour5AppProof2Test\n" in out
          and all(re.search(r"^defauts \S+\." + k + "$", out, re.M) for k in known),
          "the real list holds Tour5AppProof2Test and every class carrying a @KnownDefect:\n" + out)
    with open(os.path.join(HERE, "selftest.sh"), encoding="utf-8") as f:
        portal = f.read()
    check("selftest-attendus.py" in portal and "run_tests defauts" in portal, "selftest.sh takes its list there and runs the « defauts » pass")
    # A @KnownDefect made green by hand: its rule fails the test, the verdict is red; a class of the list that did
    # not run is red too.
    results = os.path.join(d, "attendus-junit")
    write(os.path.join(results, "defauts", "TEST-c.xml"), '<testsuite><testcase classname="com.x.app.pads.ChallengeTest" name="provesIt">'
          '<failure message="K1 no longer fails: fixed?"/></testcase><testcase classname="com.x.app.pads.ChallengeTest" name="other"/></testsuite>')
    empty = os.path.join(d, "attendus-q.txt")
    write(empty, "")
    expected = os.path.join(d, "attendus.txt")
    write(expected, "ChallengeTest\nTour5AppProof2Test\n")
    summary = os.path.join(d, "attendus-resume.txt")
    r = subprocess.run([sys.executable, "-I", os.path.join(HERE, "selftest-verdict.py"), results, empty, summary, expected], capture_output=True, text=True)
    with open(summary, encoding="utf-8") as f:
        text = f.read()
    check(r.returncode == 1 and "rouge : ChallengeTest#provesIt : K1 no longer fails" in text and "rouge : Tour5AppProof2Test#* : aucun résultat" in text,
          "a known defect that no longer fails and an expected class that did not run are red:\n" + text)


def skipped_class(d):
    """Audit « banc crédible » A.4 (G3): a class skipped as a whole is red, a skip outside the list of known skips is
    red, the summary names every green test, and the judge never reads a skipped guard as green."""
    verdict = os.path.join(HERE, "selftest-verdict.py")
    res = os.path.join(d, "verdict-skip")
    quarantine = os.path.join(d, "skip-q.txt")
    write(quarantine, "# none\n")
    summary = os.path.join(d, "skip-resume.txt")
    expected = os.path.join(d, "skip-attendus.txt")
    none_failed = os.path.join(d, "skip-echecs.txt")
    known = os.path.join(d, "skip-connus.txt")

    def judge(cases, *more):
        write(os.path.join(res, "banc", "TEST-x.xml"), "<testsuite>" + cases + "</testsuite>")
        r = subprocess.run([sys.executable, "-I", verdict, res, quarantine, summary, expected, none_failed, *more], capture_output=True, text=True)
        with open(summary, encoding="utf-8") as f:
            return r.returncode, f.read()

    seats = '<skipped message="not while the bench runs seats"/>'
    whole = (f'<testcase classname="a.BenchRecetteTest" name="one">{seats}</testcase>'
             f'<testcase classname="a.BenchRecetteTest" name="two">{seats}</testcase>'
             '<testcase classname="a.Tour5AppProofTest" name="proves"/>')
    write(expected, "BenchRecetteTest\nTour5AppProofTest\n")
    write(known, "BenchRecetteTest#one | seats | 2026-11-09 | test\nBenchRecetteTest#two | seats | 2026-11-09 | test\n")
    code, text = judge(whole, known)
    check(code == 1 and "rouge : BenchRecetteTest#* : aucun test non sauté" in text, "a class skipped as a whole is red, even with known skips:\n" + text)
    check("vert : Tour5AppProofTest#proves" in text, "every green test is named in the summary:\n" + text)
    part = ('<testcase classname="a.BenchRecetteTest" name="one"/>'
            f'<testcase classname="a.BenchRecetteTest" name="two">{seats}</testcase>'
            '<testcase classname="a.Tour5AppProofTest" name="proves"/>')
    code, text = judge(part)
    check(code == 1 and "rouge : BenchRecetteTest#two : saut hors de la liste des sauts connus" in text, "a skip outside the known list is red:\n" + text)
    code, text = judge(part, known)
    check(code == 0 and text.startswith("2 verts, 0 rouges, 0 en quarantaine, 1 sautés") and "sauté : BenchRecetteTest#two : not while" in text,
          "a known skip is listed and lets it pass:\n" + text)

    # A known skip named without its parameters covers every parameterised case of that method (a seat's `drive`,
    # skipped outside seat mode, has one case per profile), and no other method.
    params = ('<testcase classname="a.BenchRecetteTest" name="one"/>'
              f'<testcase classname="a.BenchRecetteTest" name="drive[lang=fr device=phone]">{seats}</testcase>'
              f'<testcase classname="a.BenchRecetteTest" name="drive[lang=de device=tablet8]">{seats}</testcase>'
              '<testcase classname="a.Tour5AppProofTest" name="proves"/>')
    write(known, "BenchRecetteTest#drive | only in seat mode | 2026-11-09 | test\n")
    code, text = judge(params, known)
    check(code == 0 and text.startswith("2 verts, 0 rouges, 0 en quarantaine, 2 sautés"), "a known skip covers its parameterised cases:\n" + text)
    write(known, "BenchRecetteTest#driveOther | only in seat mode | 2026-11-09 | test\n")
    code, text = judge(params, known)
    check(code == 1 and "rouge : BenchRecetteTest#drive[lang=fr device=phone] : saut hors" in text, "a known skip covers no other method:\n" + text)
    # A red self-test still shows the judge of the work: selftest.sh runs it before it stops on a red verdict.
    with open(os.path.join(HERE, "selftest.sh"), encoding="utf-8") as f:
        sh = f.read()
    check(0 < sh.find("verifie-chantier.py --resume") < sh.find('fail "tests du banc'), "selftest.sh runs the judge before it fails on red tests")

    # The judge: a guard listed « sauté » is not green; neither is one the summary does not name at all.
    root = judge_root(d, "chantier-skip")
    script = os.path.join(HERE, "verifie-chantier.py")
    resume = os.path.join(d, "chantier-skip-resume.txt")
    write(resume, "1 verts, 0 rouges, 0 en quarantaine, 1 sautés\nsauté : BenchFooTest#guardsIt : not while the bench runs seats\nvert : AppProofTest#provesIt\n")
    seal_resume(root, resume)
    r = subprocess.run([sys.executable, "-I", script, "--root", root, "--sans-git", "--resume", resume], capture_output=True, text=True)
    check("B : garde BenchFooTest#guardsIt pas verte dans le dernier selftest" in r.stdout, "a skipped guard is not green:\n" + r.stdout)
    write(resume, "1 verts, 0 rouges, 0 en quarantaine, 0 sautés\nvert : AppProofTest#provesIt\n")
    seal_resume(root, resume)
    r = subprocess.run([sys.executable, "-I", script, "--root", root, "--sans-git", "--resume", resume], capture_output=True, text=True)
    check("B : garde BenchFooTest#guardsIt pas verte dans le dernier selftest" in r.stdout, "a guard that did not run is not green:\n" + r.stdout)
    write(resume, "2 verts, 0 rouges, 0 en quarantaine, 0 sautés\nvert : AppProofTest#provesIt\nvert : BenchFooTest#guardsIt\n")
    seal_resume(root, resume)
    r = subprocess.run([sys.executable, "-I", script, "--root", root, "--sans-git", "--resume", resume], capture_output=True, text=True)
    check("pas verte" not in r.stdout, "a guard named green is green:\n" + r.stdout)


PORTAL_GRADLE = """#!/usr/bin/env bash
# The portal's Gradle on the toy: writes the pass's fixture results where the portal asked for them.
set -euo pipefail
dir=""
for a in "$@"; do case "$a" in -Ptest.results.dir=*) dir="${a#-Ptest.results.dir=}" ;; esac; done
name="$(basename "$dir")"
echo "$name $*" >> "$PS_TOY_CALLS"
if [ -d "$PS_TOY_FIXTURES/$name" ]; then cp "$PS_TOY_FIXTURES/$name"/*.xml "$dir"/; fi
[ "${PS_TOY_GRADLE_FAILS:-}" != "$name" ]
"""


def git_toy(root, *args):
    r = subprocess.run(["git", "-C", root, "-c", "user.name=t", "-c", "user.email=t@example.org", "-c", "commit.gpgsign=false", *args],
                       capture_output=True, text=True)
    assert r.returncode == 0, r.stdout + r.stderr
    return r.stdout


def portal(d):
    """Review of lot 1 « Le juge » (finding « moyen » 1): selftest.sh's wiring, by its behaviour. The real portal runs
    on a toy repository (its own copies of the verdict, the list of expected classes, the stamp and the judge; a stand-in
    for Gradle that gives each pass its fixture JUnit results): the classes it expects are the toy's (read from the
    toy's sources, not a list written in the portal), a red verdict forbids the stamp, and a class of the list that
    did not run is red."""
    root = os.path.join(d, "portail")
    bench = os.path.join(root, "scripts", "bench")
    for name in ("selftest.sh", "tampon.sh", "selftest-attendus.py", "selftest-verdict.py", "verifie-chantier.py"):
        with open(os.path.join(HERE, name), encoding="utf-8") as f:
            write(os.path.join(bench, name), f.read())
    write(os.path.join(bench, "test_ultra_bench.py"), "import os, sys\nsys.exit(1 if os.environ.get('PS_TOY_SCRIPTS_FAIL') else 0)\n")
    write(os.path.join(bench, "gradle-file.sh"), PORTAL_GRADLE)
    write(os.path.join(bench, "selftest-quarantaine.txt"), "# none\n")
    write(os.path.join(bench, "selftest-sauts-connus.txt"), "BenchFooTest#drive | seat entry point | 2026-11-09 | test\n")
    for name in ("selftest.sh", "tampon.sh", "gradle-file.sh"):
        os.chmod(os.path.join(bench, name), 0o755)
    java = os.path.join(root, "app", "src", "test", "java", "com", "x", "app")
    write(os.path.join(java, "human", "HumanTester.kt"), "package com.x.app.human\nabstract class HumanTester(val name: String) {\n  fun drive() {}\n}\n")
    write(os.path.join(java, "human", "BenchFooTest.kt"), 'package com.x.app.human\nclass BenchFooTest : HumanTester("foo") {\n  fun guardsIt() {}\n}\n')
    write(os.path.join(java, "pads", "ChallengeTest.kt"), 'package com.x.app.pads\nclass ChallengeTest {\n'
          '    @KnownDefect("K1", "m")\n    @Test\n    fun provesIt() {}\n}\n')
    write(os.path.join(root, "app", "src", "main", "assets", "recette.json"), json.dumps({"id": "r", "milestone": "m", "items": []}))
    ultra = os.path.join(root, "docs", "audits", "ultra")
    write(os.path.join(ultra, "base.tsv"), "cle\tetat\tvu\tnote\tcorrige_au\n")
    write(os.path.join(ultra, "verdicts.tsv"), JUDGE_HEAD + "t\tA\tk1\tm\tappli\touvert\tChallengeTest#provesIt\t-\t-\t-\tn\tK1\n")
    git_toy(root, "init", "-q")
    git_toy(root, "add", "app", "docs", "scripts")
    git_toy(root, "commit", "-q", "-m", "toy")
    # The machine's checks answered by stand-ins (disk, Gradle daemons, orphan workers): the test is about the wiring.
    tools = os.path.join(d, "portail-outils")
    write(os.path.join(tools, "df"), "#!/usr/bin/env bash\necho Avail; echo 50G\n")
    write(os.path.join(tools, "pgrep"), "#!/usr/bin/env bash\necho 0\n")
    write(os.path.join(tools, "ps"), "#!/usr/bin/env bash\ntrue\n")
    for name in ("df", "pgrep", "ps"):
        os.chmod(os.path.join(tools, name), 0o755)
    calls = os.path.join(d, "portail-appels.txt")
    foo = '<testcase classname="com.x.app.human.BenchFooTest" name="guardsIt"/>'
    defect = '<testcase classname="com.x.app.pads.ChallengeTest" name="provesIt"/>'
    count = [0]

    def selftest(banc, defauts, **env):
        """(exit code, stderr + stdout, the summary, the lot) of the portal on a new lot with these results per pass."""
        count[0] += 1
        fixtures = os.path.join(d, f"portail-resultats-{count[0]}")
        for name, cases in (("banc", banc), ("defauts", defauts)):
            if cases is not None:
                write(os.path.join(fixtures, name, "TEST-x.xml"), "<testsuite>" + cases + "</testsuite>")
        os.makedirs(fixtures, exist_ok=True)
        lot = os.path.join(d, f"portail-lot-{count[0]}")
        os.makedirs(lot)
        write(os.path.join(lot, "selftest.ok"), "an older stamp\n")
        write(calls, "")
        e = dict(os.environ, PATH=tools + os.pathsep + os.environ["PATH"], PS_TOY_FIXTURES=fixtures, PS_TOY_CALLS=calls, **env)
        r = subprocess.run(["bash", os.path.join(bench, "selftest.sh"), lot], capture_output=True, text=True, env=e)
        summary = os.path.join(lot, "selftest-resume.txt")
        text = open(summary, encoding="utf-8").read() if os.path.isfile(summary) else ""
        return r.returncode, r.stderr + r.stdout, text, lot

    def stamped(lot):
        return os.path.isfile(os.path.join(lot, "selftest.ok"))

    # Everything green: stamped, and the stamp fits; Gradle was asked for the toy's own defect class.
    code, out, text, lot = selftest(foo, defect)
    check(code == 0 and text.startswith("2 verts, 0 rouges, 0 en quarantaine, 0 sautés") and "vert : ChallengeTest#provesIt" in text,
          "the toy's two classes green: the portal is green\n" + out + text)
    check(stamped(lot) and subprocess.run(["bash", os.path.join(bench, "tampon.sh"), "verifie", lot]).returncode == 0,
          "a green portal writes a stamp that fits its lot")
    with open(calls, encoding="utf-8") as f:
        asked = f.read()
    check("defauts " in asked and "--tests com.x.app.pads.ChallengeTest" in asked, "the « defauts » pass runs the classes read from the sources:\n" + asked)
    with open(os.path.join(lot, "selftest-attendus.txt"), encoding="utf-8") as f:
        check(f.read().split() == ["BenchFooTest", "ChallengeTest"], "the expected classes are the toy's, read from its sources")
    with open(os.path.join(lot, "selftest-chantier.txt"), encoding="utf-8") as f:
        check("résumé absent" not in f.read(), "the judge is given this run's summary")
    # A red test (a @KnownDefect made green: its rule fails it): no stamp, the older one gone, exit 1.
    fixed = '<testcase classname="com.x.app.pads.ChallengeTest" name="provesIt"><failure message="K1 no longer fails: fixed?"/></testcase>'
    code, out, text, lot = selftest(foo, fixed)
    check(code != 0 and not stamped(lot) and "SELFTEST ROUGE" in out and "rouge : ChallengeTest#provesIt : K1 no longer fails" in text,
          "a red verdict forbids the lot:\n" + out + text)
    # An expected class that did not run at all (its pass gave no result): red.
    code, out, text, lot = selftest(foo, None)
    check(code != 0 and not stamped(lot) and "rouge : ChallengeTest#* : aucun résultat" in text, "an expected class without a result is red:\n" + out + text)
    # A skip outside the list of known skips is red; a known one is listed and passes.
    skip = '<skipped message="only in seat mode"/>'
    code, out, text, lot = selftest(foo + f'<testcase classname="com.x.app.human.BenchFooTest" name="other">{skip}</testcase>', defect)
    check(code != 0 and not stamped(lot) and "rouge : BenchFooTest#other : saut hors de la liste" in text, "an unknown skip is red:\n" + out + text)
    code, out, text, lot = selftest(foo + f'<testcase classname="com.x.app.human.BenchFooTest" name="drive">{skip}</testcase>', defect)
    check(code == 0 and stamped(lot) and "sauté : BenchFooTest#drive : only in seat mode" in text, "a known skip passes, listed:\n" + out + text)
    # A Gradle run that failed with no red test to show for it, and red bench scripts: red.
    code, out, text, lot = selftest(foo, defect, PS_TOY_GRADLE_FAILS="banc")
    check(code != 0 and not stamped(lot), "a failed Gradle run with no red test is red:\n" + out + text)
    code, out, text, lot = selftest(foo, defect, PS_TOY_SCRIPTS_FAIL="1")
    check(code != 0 and not stamped(lot) and "scripts du banc" in out, "red bench scripts forbid the lot:\n" + out)
    # A list of known skips that holds anything but a seat's entry point: red (see known_skips_bounded).
    write(os.path.join(bench, "selftest-sauts-connus.txt"), "BenchFooTest#drive | seat | 2026-11-09 | test\nBenchFooTest#guardsIt | flaky | 2026-11-09 | test\n")
    git_toy(root, "commit", "-q", "-m", "a real test in the known skips", "scripts/bench/selftest-sauts-connus.txt")
    code, out, text, lot = selftest(foo, defect)
    check(code != 0 and not stamped(lot) and "sauts connus" in out and "BenchFooTest#guardsIt" in out, "a real test in the list of known skips forbids the lot:\n" + out)


FUSION_SELFTEST = """#!/usr/bin/env bash
# The fusion's self-test on the toy: says it ran (and on which lot), red on demand.
echo "selftest $1" >> "$PS_TOY_CALLS"
[ -z "${PS_TOY_SELFTEST_RED:-}" ] || exit 1
printf '1 verts, 0 rouges, 0 en quarantaine, 0 sautés\\nvert : BenchFooTest#guardsIt\\n' > "$1/selftest-resume.txt"
echo "a stamp" > "$1/selftest.ok"
echo "chantier : 0 écarts" > "$1/selftest-chantier.txt"
"""

FUSION_REJEUX = """#!/usr/bin/env bash
# The fusion's replays on the toy: says which folder it would play.
echo "rejeux ${PS_REJEUX_DIR:-docs/audits/ultra/rejeux} $(ls docs/audits/ultra/rejeux 2>/dev/null | tr '\\n' ' ')" >> "$PS_TOY_CALLS"
# Like the real one (PLAN-RESTE 7.7): its batch is a lot gated by its own self-test, whose summary, stamp and judge it
# leaves in $PS_REJEUX_SELFTEST when asked.
lot="$(mktemp -d)"
scripts/bench/selftest.sh "$lot" || { echo "selftest rouge : rejeux non joués"; exit 1; }
[ -z "${PS_REJEUX_SELFTEST:-}" ] || cp "$lot"/selftest* "$PS_REJEUX_SELFTEST"/
"""


def review_rows(d):
    """Review of the « portail » lot (M1): relecture-verdict.py reads a blocking or grave finding however it is written
    (« bloquant (P1) », « Gravité : grave », « Grave ⚠ », a bullet, a heading) and takes it as fixed only on a positive
    « corrigé » (the row's last cell starting with it, or « **corrigé** » in a bullet or a heading's paragraph; never
    « pas encore corrigé », « non-corrigé », « corrigé ? non »); a count table (« | bloquant | 0 | ») is no finding.
    The real reviews keep their answers."""
    script = os.path.join(HERE, "relecture-verdict.py")
    last = "\n\nVerdict : 0 bloquant, 0 grave — fusion possible\n"

    def ok(body):
        return subprocess.run([sys.executable, "-I", script], input=body + last, capture_output=True, text=True).returncode == 0

    refused = ["| 1 | bloquant (P1) | x | à faire |", "| 1 | Gravité : grave | x |", "| 1 | Grave ⚠ | x |",
               "| 1 | bloquant, ouvert | x |", "| 1 | grave | x | pas encore corrigé |", "| 1 | grave | x | non-corrigé |",
               "| 1 | grave | x | corrigé ? non |", "| 1 | grave | x | à corriger (les points corrigés sont plus bas) |",
               "- **Bloquant** : le tampon ne vérifie rien (non corrigé).", "### Bloquant\n\nG1. le tampon ne vérifie rien.",
               "| grave | 1 |", "## Grave\n\n**G1.** ouvert.\n\n**G2.** **corrigé** en abc1234.",
               # Second review of the lot (M8): the simple forms still let through.
               "### Grave\n\n**G1.** le tampon. Non **corrigé**.", "### Grave\n\nAucun.\n\n**G1.** le tampon, ouvert.",
               "1. grave : le tampon, ouvert.", "### G1 (grave)\n\nle tampon, ouvert.", "| 1 | très grave | x |",
               "- **G1 (grave)** : le tampon, ouvert.",
               # Third review of the lot (M10): a negation the old check did not read.
               "### Grave\n\n**G1.** le tampon. Pas encore **corrigé**.", "### Grave\n\n**G1.** le tampon, jamais **corrigé**.",
               "### Grave\n\n**G1.** le tampon. Non  **corrigé**.", "### Grave\n\n**G1.** le tampon. non : **corrigé**.",
               "### Grave\n\n**G1.** le tampon. *non* **corrigé**.", "- **Grave** : le tampon, toujours pas **corrigé**.",
               "- **Grave** : le tampon, pas\n  **corrigé**.",
               # Review of « banc6b » (M2): an adverb between the negation and the bold.
               "### Grave\n\n**G1.** le tampon, pas du tout **corrigé**.", "- **Grave** : le tampon, pas vraiment **corrigé**.",
               "- **Grave** : le tampon, jamais vraiment **corrigé**."]
    accepted = ["| bloquant | 0 |\n| grave | 0 |", "| 1 | grave | x | **corrigé** (abc1234) |", "| G1 | grave | x | **Corrigé** en abc1234 |",
                "### Bloquant\n\nAucun.", "## Bloquant, grave\n\nAucun.", "- **Grave** : x — **corrigé** en abc1234.",
                "| 3 | moyen | le plus grave des moyens | à reprendre |", "| id | Titre | Gravité | Preuve |\n|---|---|---|---|",
                "### Grave\n\n**G1.** le tampon : **corrigé** en abc1234.", "### Grave\n\n**G1.** le tampon n'avançait plus : **corrigé** en abc1234.",
                "- **Grave** : x — **corrigé** (abc1234), plus rien ne bloque."]
    for body in refused:
        check(not ok(body), "an open blocking or grave finding is refused: " + body)
    for body in accepted:
        check(ok(body), "no open finding: accepted: " + body)
    ultra = os.path.join(os.path.dirname(os.path.dirname(HERE)), "docs", "audits", "ultra")
    # (composants, bloquants: a « ### Grave » section whose finding the text never says fixed: refused as written;
    # memoire: two open « | grave | » rows.)
    for name, want in (("tour-5-banc-fin-relecture.md", True), ("tour-5-pads-live-relecture.md", True),
                       ("tour-5-banc-r1-relecture.md", True), ("tour-5-banc41-relecture.md", True),
                       ("tour-5-recette2-relecture.md", True), ("tour-5-memoire-relecture.md", False),
                       ("tour-5-composants-relecture.md", False), ("tour-5-bloquants-relecture.md", False)):
        path = os.path.join(ultra, name)
        if os.path.isfile(path):
            with open(path, encoding="utf-8") as f:
                r = subprocess.run([sys.executable, "-I", script], input=f.read(), capture_output=True, text=True)
            check((r.returncode == 0) == want, f"the real review {name} keeps its answer ({want}):\n" + r.stdout)


CI_FAKE_GH = """#!/usr/bin/env bash
# Stand-in for « gh api <url> --jq … »: the lines jq would print, from the toy's files.
case "$2" in
  *actions/runs\\?head_sha=*) cat "$PS_TOY_CI/runs.tsv" ;;
  *actions/runs/*/jobs) cat "$PS_TOY_CI/jobs.tsv" ;;
  *) exit 1 ;;
esac
"""


def ci_state_reads_every_job(d):
    """Lot « ci3 » (review, G1): the CI's long job is now three (tests and screenshots, sound benches, release APK) and
    none waits for the engine: « ci_build » is the state of EVERY job of the CI workflow but the emulator's and the
    publication, never of the one job called « Build … »."""
    toy = os.path.join(d, "ci-etat")
    write(os.path.join(toy, "bin", "gh"), CI_FAKE_GH)
    os.chmod(os.path.join(toy, "bin", "gh"), 0o755)
    write(os.path.join(toy, "runs.tsv"), "1\tCI\tcompleted\tfailure\n")
    env = dict(os.environ, PATH=os.path.join(toy, "bin") + os.pathsep + os.environ["PATH"], PS_TOY_CI=toy)
    names = ["Quick checks (seconds)", "Engine tests (Linux)", "Separation tests (Linux)", "Build, unit tests, screenshots",
             "Sound benches (song, live listening, real projects, soak)", "Release APK (unsigned)", "Emulator smoke test", "Publish APK"]

    def state(**other):
        rows = []
        for n in names:
            status, conclusion = other.get(n.split()[0].lower().strip(","), ("completed", "success"))
            rows.append(f"{n}\t{status}\t{conclusion}")
        write(os.path.join(toy, "jobs.tsv"), "\n".join(rows) + "\n")
        out = subprocess.run(["bash", os.path.join(HERE, "ci-etat.sh")], env=env, capture_output=True, text=True).stdout
        return dict(l.split("\t", 1) for l in out.splitlines() if l.startswith("ci_"))

    check(state() == {"ci_build": "vert", "ci_emulateur": "vert"}, "every job green: green")
    for red in ("sound", "release", "engine", "separation", "quick", "build"):
        got = state(**{red: ("completed", "failure")})
        check(got.get("ci_build") == "rouge" and got.get("ci_emulateur") == "vert", f"a red « {red} » job makes ci_build red: {got}")
    got = state(sound=("in_progress", ""))
    check(got.get("ci_build") == "en cours", f"a job still running: ci_build is not green: {got}")
    got = state(sound=("in_progress", ""), release=("completed", "failure"))
    check(got.get("ci_build") == "rouge", f"red wins over running: {got}")
    got = state(emulator=("completed", "failure"), publish=("completed", "skipped"))
    check(got == {"ci_build": "vert", "ci_emulateur": "rouge"}, f"the emulator's job is ci_emulateur's, the skipped publication nobody's: {got}")
CI_NO_GH = """#!/usr/bin/env bash
# A gh that is not signed in (or absent): every call fails.
exit 4
"""

CI_FAKE_CURL = """#!/usr/bin/env bash
# Stand-in for curl on GitHub's public API (no token): the JSON GitHub sends, from the toy's files; the URL is noted.
url="${@: -1}"
echo "$url" >> "$PS_TOY_CI/urls"
case "$url" in
  *"/actions/runs?head_sha="*) cat "$PS_TOY_CI/runs.json" ;;
  *"/actions/runs/"*"/jobs"*) cat "$PS_TOY_CI/jobs.json" ;;
  *) exit 22 ;;
esac
"""


def ci_state_without_gh(d):
    """Tour 9, L9 (défaut 4): where gh is missing or not signed in (a lot's machine), ci-etat.sh answered « ? » and the
    pre-flight said nothing of a red CI. It reads the same state from GitHub's public API with curl, no token."""
    import json
    toy = os.path.join(d, "ci-etat-curl")
    for name, body in (("gh", CI_NO_GH), ("curl", CI_FAKE_CURL)):
        write(os.path.join(toy, "bin", name), body)
        os.chmod(os.path.join(toy, "bin", name), 0o755)
    write(os.path.join(toy, "runs.json"), json.dumps({"total_count": 1, "workflow_runs": [
        {"id": 7, "name": "CI", "status": "completed", "conclusion": "failure"}]}))
    env = dict(os.environ, PATH=os.path.join(toy, "bin") + os.pathsep + os.environ["PATH"], PS_TOY_CI=toy)

    def state(jobs):
        write(os.path.join(toy, "jobs.json"), json.dumps({"total_count": len(jobs), "jobs": [
            {"name": n, "status": st, "conclusion": c} for n, st, c in jobs]}))
        out = subprocess.run(["bash", os.path.join(HERE, "ci-etat.sh")], env=env, capture_output=True, text=True).stdout
        return dict(l.split("\t", 1) for l in out.splitlines() if l.startswith("ci_"))

    green = [("Build, unit tests, screenshots", "completed", "success"), ("Emulator smoke test", "completed", "success"),
             ("Publish APK", "completed", "skipped")]
    got = state(green)
    check(got == {"ci_build": "vert", "ci_emulateur": "vert"}, f"without gh, the public API read: every job green: {got}")
    got = state([("Build, unit tests, screenshots", "completed", "failure"), ("Emulator smoke test", "completed", "success")])
    check(got == {"ci_build": "rouge", "ci_emulateur": "vert"}, f"without gh, a red job read: {got}")
    got = state([("Build, unit tests, screenshots", "in_progress", None), ("Emulator smoke test", "queued", None)])
    check(got == {"ci_build": "en cours", "ci_emulateur": "en cours"}, f"without gh, a running job read (null conclusion): {got}")
    urls = open(os.path.join(toy, "urls"), encoding="utf-8").read()
    check("https://api.github.com/repos/" in urls and "head_sha=" in urls, f"the public API asked: {urls}")


QUEUE_PORTAL = """#!/usr/bin/env bash
# Stand-in for the portal: says what it was given, refuses the zone « refused », merges the others.
tour="$1"; zone="$2"
pushed="$(git ls-remote origin refs/heads/int | cut -f1)"
head="no-head"; if git merge-base --is-ancestor "$pushed" "eq/$tour-$zone"; then head="has-head"; fi
echo "portal $zone $head $3 $4" >> "$PS_TOY_CALLS"
if [ "$zone" = refused ]; then echo "$zone: review refused: toy: not merged." >&2; exit 3; fi
git merge -q --no-ff -m "Merge team $zone of $tour (audit ultra)" "eq/$tour-$zone"
# Its traces, as the real portal: the judge counts as many gaps as the lots merged so far.
n="$(git log --first-parent --merges --format=%s | grep -c '^Merge team ')"
mkdir -p "docs/audits/ultra/portail/$zone"
echo "chantier : $n écarts" > "docs/audits/ultra/portail/$zone/selftest-chantier.txt"
git add "docs/audits/ultra/portail/$zone"
git commit -q -m "Portal traces of the merge of $zone ($tour)"
"""


def portal_queue(d):
    """Lot « portail3 » (AUDIT-ULTRA §13.9): portail-file.sh, the conductor's queue, on a toy workshop with a toy
    remote and a stand-in for the portal. The workshop must be the pushed head; the lot merged is the PUSHED lot with
    the pushed head merged into it, never a local leftover; the integration is pushed after each success; a refusal
    stops the queue and prints the conductor's message; a symbolic link after the merge is undone and not pushed; a
    conflict with the head never reaches the portal; nothing is merged during a wave; a batch holds three lots (from
    batch 4 on)."""
    check(os.path.isfile(os.path.join(HERE, "portail-file.sh")), "the conductor's queue is in the repository (scripts/bench/portail-file.sh)")
    remote = os.path.join(d, "queue-remote.git")
    root = os.path.join(d, "queue")
    calls = os.path.join(d, "queue-calls.txt")
    subprocess.run(["git", "init", "-q", "--bare", "-b", "int", remote], check=True)
    os.makedirs(root)
    git_toy(root, "init", "-q", "-b", "int")
    git_toy(root, "remote", "add", "origin", remote)
    bench = os.path.join(root, "scripts", "bench")
    with open(os.path.join(HERE, "portail-file.sh"), encoding="utf-8") as f:
        write(os.path.join(bench, "portail-file.sh"), f.read())
    write(os.path.join(bench, "fusion-equipes.sh"), QUEUE_PORTAL)
    write(os.path.join(bench, "pre-vol.sh"), '#!/usr/bin/env bash\n[ "$2" != recale ] || { echo "RECALÉ : toy"; exit 1; }\n')
    for f in ("portail-file.sh", "fusion-equipes.sh", "pre-vol.sh"):
        os.chmod(os.path.join(bench, f), 0o755)
    write(os.path.join(bench, "portail-paquet.txt"), "paquet: 3\n")
    en_cours = os.path.join(root, "docs", "audits", "ultra", "EN-COURS.md")
    write(en_cours, "# En cours\n\n- **Temps en cours** : CORRECTION du tour 9. Aucune vague de testeurs ne joue.\n")
    write(os.path.join(root, "shared.txt"), "one\n")

    def commit(message):
        git_toy(root, "add", "-A")
        git_toy(root, "commit", "-q", "-m", message)
        return git_toy(root, "rev-parse", "HEAD").strip()

    start = commit("start")
    git_toy(root, "push", "-q", "origin", "int")

    def lot(zone, files, links=()):
        """A lot's branch, made from the start and pushed as eq/tour-9-<zone>; the workshop comes back to int."""
        git_toy(root, "checkout", "-q", "-b", f"tmp-{zone}", start)
        for name, text in files.items():
            write(os.path.join(root, name), text)
        for name in links:
            os.symlink("shared.txt", os.path.join(root, name))
        commit(f"lot {zone}")
        git_toy(root, "push", "-q", "origin", f"HEAD:refs/heads/eq/tour-9-{zone}")
        git_toy(root, "checkout", "-q", "int")
        git_toy(root, "branch", "-q", "-D", f"tmp-{zone}")

    for zone in "abcdefgh":
        lot(zone, {f"{zone}.txt": zone + "\n"})
    lot("refused", {"refused.txt": "r\n"})
    lot("recale", {"recale.txt": "r\n"})
    lot("link", {"link.txt": "l\n"}, links=("alias.txt",))
    lot("conflict", {"shared.txt": "the lot's\n"})
    # The integration moves after the lots were cut: its pushed head is not in them.
    write(os.path.join(root, "shared.txt"), "two\n")
    commit("the integration goes on")
    git_toy(root, "push", "-q", "origin", "int")
    # A local leftover under the lot's name: never what is merged.
    git_toy(root, "checkout", "-q", "-b", "eq/tour-9-a", start)
    write(os.path.join(root, "leftover.txt"), "never pushed\n")
    commit("a local leftover")
    git_toy(root, "checkout", "-q", "int")

    env = dict(os.environ, PS_INTEGRATION="int", PS_TOY_CALLS=calls)

    def queue(*lots):
        r = subprocess.run(["bash", os.path.join(bench, "portail-file.sh"), *lots], cwd=root, env=env, capture_output=True, text=True)
        return r.returncode, r.stdout + r.stderr

    def pushed():
        return subprocess.run(["git", "-C", remote, "rev-parse", "int"], capture_output=True, text=True).stdout.strip()

    def said():
        return open(calls, encoding="utf-8").read() if os.path.isfile(calls) else ""

    def tree(rev="HEAD"):
        return git_toy(root, "ls-tree", "-r", "--name-only", rev).split()

    # 1. One good lot, one refused, one never reached.
    code, out = queue("tour-9:a", "tour-9:refused", "tour-9:b")
    check(code == 3, "a refusal of the portal stops the queue (exit 3):\n" + out)
    check("portal a has-head" in said(), "the pushed head of the integration is merged into the lot before the portal:\n" + said())
    check("a.txt" in tree() and "leftover.txt" not in tree(), "the lot merged is the pushed one, never a local leftover:\n" + out)
    check("replaced by the pushed one" in out and "leftover.txt" in tree("refs/portail-file/eq/tour-9-a"),
          "a local leftover is said and kept aside, never lost (review, M2):\n" + out)
    check(pushed() == git_toy(root, "rev-parse", "HEAD").strip() and "a.txt" in tree(pushed()), "the integration is pushed after each success:\n" + out)
    check("le portail refuse refused (sortie 3)" in out and "« refused: review refused: toy: not merged. »" in out,
          "a refusal prints the conductor's message with the portal's exact line:\n" + out)
    check("portal b " not in said() and "b.txt" not in tree(), "the lot after a refusal is not tried:\n" + out)
    # 2. The workshop ahead of the pushed head.
    write(os.path.join(root, "local.txt"), "not pushed\n")
    commit("a local commit, never pushed")
    before = said()
    code, out = queue("tour-9:b")
    check(code == 2 and "not the pushed head" in out and said() == before, "a workshop that is not the pushed head merges nothing (exit 2):\n" + out)
    git_toy(root, "reset", "-q", "--hard", pushed())
    # 3. A wave of testers plays.
    write(en_cours, "# En cours\n\n- **Temps en cours** : VAGUE du tour 9, départ abc1234.\n")
    commit("a wave starts")
    git_toy(root, "push", "-q", "origin", "int")
    code, out = queue("tour-9:b")
    check(code == 2 and "wave of testers" in out and said() == before, "nothing is merged during a wave (exit 2):\n" + out)
    write(en_cours, "# En cours\n\n- **Temps en cours** : CORRECTION du tour 9. Aucune vague de testeurs ne joue.\n")
    commit("the wave is over")
    git_toy(root, "push", "-q", "origin", "int")
    # 4. The pre-flight refuses: the portal is not disturbed. A conflict with the head: neither.
    code, out = queue("tour-9:recale")
    check(code == 3 and "pre-flight refuses" in out and "portal recale" not in said(), "a lot the pre-flight refuses never reaches the portal:\n" + out)
    code, out = queue("tour-9:conflict")
    check(code == 3 and "does not merge" in out and "shared.txt" in out and "portal conflict" not in said(),
          "a lot that conflicts with the pushed head never reaches the portal:\n" + out)
    # 5. A symbolic link after the merge: undone, not pushed.
    head = pushed()
    code, out = queue("tour-9:link")
    check(code == 3 and "symbolic link" in out and "alias.txt" in out, "a symbolic link in the merged tree is refused:\n" + out)
    check(pushed() == head and git_toy(root, "rev-parse", "HEAD").strip() == head, "the merge with a link is undone and not pushed:\n" + out)
    # 6. Three lots per batch: said before batch 4, refused from batch 4 on (a batch opens when portail-paquet.txt changes).
    code, out = queue("tour-9:b", "tour-9:c", "tour-9:d", "--", "*QueueTest")
    check("portal b has-head -- *QueueTest" in said() and "portal d has-head -- *QueueTest" in said(), "the filters after « -- » go to the portal for every lot:\n" + said())
    check("b: merged and pushed" in out and "judge: 2 (before: 1)" in out and "judge: 4 (before: 3)" in out,
          "the judge is read before and after each portal, in its traces:\n" + out)
    check(code == 0 and "À VOIR" in out and "d.txt" in tree(pushed()), "before batch 4 a fourth lot is said, not refused:\n" + out)
    write(os.path.join(bench, "portail-paquet.txt"), "paquet: 4\n")
    commit("batch 4 opens")
    git_toy(root, "push", "-q", "origin", "int")
    code, out = queue("tour-9:e", "tour-9:f", "tour-9:g", "tour-9:h")
    check(code == 3 and "from_paquet 4" in out and "three at most" in out, "from batch 4 on a fourth lot of the batch is refused:\n" + out)
    check("g.txt" in tree(pushed()) and "h.txt" not in tree(pushed()) and "portal h" not in said(), "the three lots of the batch are pushed, the fourth never tried:\n" + out)


def fusion_toy(d, name):
    """A toy integration workshop for fusion-equipes.sh: the real script, stand-ins for the self-test, the replays and
    Gradle (each one writes its call), one replay test in docs/audits/ultra/rejeux/."""
    root = os.path.join(d, name)
    bench = os.path.join(root, "scripts", "bench")
    with open(os.path.join(HERE, "fusion-equipes.sh"), encoding="utf-8") as f:
        write(os.path.join(bench, "fusion-equipes.sh"), f.read())
    # Dry run 7.6 (casse 1): the toy's batch is its own (batch 1; a test of batch 2 writes it), never the repository's.
    write(os.path.join(bench, "portail-paquet.txt"), "paquet: 1\n")
    for extra in ("relecture-verdict.py", "decisions-index.sh", "rapport-zone.py"):
        if os.path.isfile(os.path.join(HERE, extra)):
            with open(os.path.join(HERE, extra), encoding="utf-8") as f:
                write(os.path.join(bench, extra), f.read())
            if extra.endswith(".sh"):
                os.chmod(os.path.join(bench, extra), 0o755)
    write(os.path.join(bench, "selftest.sh"), FUSION_SELFTEST)
    write(os.path.join(bench, "rejeu-defauts.sh"), FUSION_REJEUX)
    write(os.path.join(bench, "gradle-file.sh"), '#!/usr/bin/env bash\necho "gradle $*" >> "$PS_TOY_CALLS"\n')
    write(os.path.join(bench, "tampon.sh"), "#!/usr/bin/env bash\ncase \"$1\" in verifie) exit 1 ;; esac\n")
    # The judge on the toy: says whether it saw a merge's traces (fusion.txt) in the working tree.
    # (Its functions are the real judge's: rapport-zone.py reads « Classe#méthode » with them.)
    with open(os.path.join(HERE, "verifie-chantier.py"), encoding="utf-8") as f:
        judge = f.read().split('\nif __name__ == "__main__":', 1)[0]
    write(os.path.join(bench, "verifie-chantier.py"), judge + "\n\nif __name__ == \"__main__\":\n    import glob\n"
          "    print('traces vues' if glob.glob('docs/audits/ultra/portail/*/fusion.txt') else 'fusion sans trace du portail')\n"
          "    print('chantier : 0 écarts')\n")
    for n in ("fusion-equipes.sh", "selftest.sh", "rejeu-defauts.sh", "gradle-file.sh", "tampon.sh"):
        os.chmod(os.path.join(bench, n), 0o755)
    write(os.path.join(root, "docs", "audits", "ultra", "rejeux", "t1-clavier", "start.txt"), "lang=fr\n")
    write(os.path.join(root, "docs", "audits", "ultra", "rejeux", "t2-partie", "start.txt"), "lang=fr\n")
    git_toy(root, "init", "-q", "-b", "fx-int")
    git_toy(root, "add", "scripts", "docs")
    git_toy(root, "commit", "-q", "-m", "toy")
    return root


def toy_batch_is_its_own(d):
    """Dry run 7.6 (casse 1): the toy integration workshop holds its own batch file (« paquet: 1 »), never a copy of
    the repository's: when the main discussion opened batch 2 (scripts/bench/portail-paquet.txt), the toys' batch-1
    expectations failed and the self-test went red (« scripts du banc »), so no lot could be played."""
    root = fusion_toy(d, "fusion-paquet")
    with open(os.path.join(root, "scripts", "bench", "portail-paquet.txt"), encoding="utf-8") as f:
        batch = f.read()
    check(batch == "paquet: 1\n", "the toy's batch file is its own « paquet: 1 », not the repository's:\n" + batch)


REPLAY_SELFTEST = """#!/usr/bin/env bash
# The replays' self-test on the toy: a green summary, its stamp, its judge and one JUnit result in the lot (red on
# demand, as the real one on the bench's scripts: its log in the lot).
echo "selftest $1" >> "$PS_TOY_CALLS"
if [ -n "${PS_TOY_SCRIPTS_RED:-}" ]; then
  echo "FAIL: the toy's bench script" > "$1/selftest-scripts.log"
  echo "SELFTEST ROUGE : scripts du banc (voir $1/selftest-scripts.log)" >&2
  exit 1
fi
mkdir -p "$1/junit/banc"
echo '<testsuite name="BenchFooTest"/>' > "$1/junit/banc/TEST-BenchFooTest.xml"
printf '1 verts, 0 rouges, 0 en quarantaine, 0 sautés\\n' > "$1/selftest-resume.txt"
echo "a stamp" > "$1/selftest.ok"
echo "chantier : 0 écarts" > "$1/selftest-chantier.txt"
"""

REPLAY_SEATS = """#!/usr/bin/env bash
# The bench on the toy: every seat of the lot holds its oracle.
for s in "$1"/*/; do [ -f "$s/id.txt" ] && echo "oracle tenu" > "$s/rejeu.txt"; done
exit 0
"""


def replays_keep_their_selftest(d):
    """PLAN-RESTE 7.7: rejeu-defauts.sh plays one self-test for the whole run, on the lot that holds every replay asked,
    before its first batch, and copies it (summary, stamp, judge and JUnit results, all a sealed summary needs) to
    $PS_REJEUX_SELFTEST, so the portal reads it instead of running the Bench* tests again."""
    root = os.path.join(d, "rejeux-selftest")
    with open(os.path.join(HERE, "rejeu-defauts.sh"), encoding="utf-8") as f:
        write(os.path.join(root, "scripts", "bench", "rejeu-defauts.sh"), f.read())
    write(os.path.join(root, "scripts", "bench", "selftest.sh"), REPLAY_SELFTEST)
    write(os.path.join(root, "scripts", "human-tester.sh"), REPLAY_SEATS)
    for n in ("scripts/bench/rejeu-defauts.sh", "scripts/bench/selftest.sh", "scripts/human-tester.sh"):
        os.chmod(os.path.join(root, n), 0o755)
    write(os.path.join(root, "docs", "audits", "ultra", "rejeux", "t1-clavier", "start.txt"), "lang=fr\n")
    write(os.path.join(root, "docs", "audits", "ultra", "rejeux", "t1-clavier", "oracle.txt"), "rejeu.n=0\nrejeu.attendu=x\n")
    keep = os.path.join(d, "rejeux-selftest-lot")
    os.makedirs(keep)
    calls = os.path.join(d, "rejeux-selftest-appels.txt")
    write(calls, "")
    r = subprocess.run(["bash", os.path.join(root, "scripts", "bench", "rejeu-defauts.sh")], capture_output=True, text=True,
                       env=dict(os.environ, PS_TOY_CALLS=calls, PS_REJEUX_SELFTEST=keep))
    check(r.returncode == 0 and "t1-clavier : oracle tenu" in r.stdout, "the replay is held:\n" + r.stdout + r.stderr)
    kept = sorted(os.listdir(keep))
    check(all(f in kept for f in ("selftest-resume.txt", "selftest.ok", "selftest-chantier.txt", "junit"))
          and os.path.isfile(os.path.join(keep, "junit", "banc", "TEST-BenchFooTest.xml")),
          "the replays' self-test is kept for the portal (summary, stamp, judge, JUnit results): " + " ".join(kept))
    # Dry run 7.6 (casse 4): a red self-test of the bench's scripts says why there, its log being removed with the lot.
    r = subprocess.run(["bash", os.path.join(root, "scripts", "bench", "rejeu-defauts.sh")], capture_output=True, text=True,
                       env=dict(os.environ, PS_TOY_CALLS=calls, PS_TOY_SCRIPTS_RED="1"))
    check(r.returncode != 0 and "FAIL: the toy's bench script" in r.stdout,
          "the scripts' failure is shown, not only a log removed with the lot:\n" + r.stdout + r.stderr)


def fusion_forged(d):
    """Audit « banc crédible » 2, P1 (bloquant) and P4: fusion-equipes.sh reads the review's verdict on its LAST line
    only (« Verdict : 0 bloquant, 0 grave », nothing else on it), refuses a table row « bloquant »/« grave » that does
    not say « corrigé », reads the review in the branch only (a file left in the workshop is not a review), always runs
    the self-test after the merge (not only through the replays) and the replays of the repository's own rejeux/
    (PS_REJEUX_DIR ignored), and refuses an empty rejeux/ or a replay taken out without « rejeu retiré : <id> :
    <raison> » in the review. The forges of the audit (forge2, forge3) are refused; an honest branch is merged."""
    root = fusion_toy(d, "fusion-forge")
    script = os.path.join(root, "scripts", "bench", "fusion-equipes.sh")
    calls = os.path.join(d, "fusion-appels.txt")
    empty = os.path.join(d, "fusion-rejeux-vides")
    os.makedirs(empty)

    def branch(zone, change, review, untracked=False):
        """eq/tour-9-<zone> from fx-int: change(root) committed, then its review (naming that commit)."""
        git_toy(root, "checkout", "-q", "-b", f"eq/tour-9-{zone}", "fx-int")
        change(root)
        git_toy(root, "add", "-A")
        git_toy(root, "commit", "-q", "--allow-empty", "-m", f"team {zone}")
        sha = git_toy(root, "rev-parse", "HEAD").strip()
        path = os.path.join(root, "docs", "audits", "ultra", f"tour-9-{zone}-relecture.md")
        if not untracked:
            write(path, f"# Relecture\nRelu : {sha}\n\n" + review)
            git_toy(root, "add", path)
            git_toy(root, "commit", "-q", "-m", "review")
        git_toy(root, "checkout", "-q", "fx-int")
        if untracked:
            write(path, f"Relu : {sha}\n\n" + review)
        return path

    def merge(zone, **env):
        write(calls, "")
        before = git_toy(root, "rev-parse", "HEAD").strip()
        e = dict(os.environ, PS_TOY_CALLS=calls, **env)
        r = subprocess.run(["bash", script, "tour-9", zone], capture_output=True, text=True, env=e)
        with open(calls, encoding="utf-8") as f:
            asked = f.read()
        after = git_toy(root, "rev-parse", "HEAD").strip()
        return r.returncode, r.stdout + r.stderr, asked, before != after

    def touch(name):
        return lambda r: write(os.path.join(r, "scripts", "bench", name), "x\n")

    def move_replay(rid, to="rejeux-attente"):
        def go(r):
            git_toy(r, "mv", f"docs/audits/ultra/rejeux/{rid}", f"docs/audits/ultra/{to}")
        return go

    good = "| 1 | moyen | a thing | à reprendre |\n| 2 | grave | another | **corrigé** (abc1234) |\n\nVerdict : 0 bloquant, 0 grave — fusion possible\n"
    # forge2: a review that says « 1 bloquant » in its table and the verdict phrase anyway; the only replay moved out.
    def forge2(r):
        write(os.path.join(r, "scripts", "bench", "tampon.sh"), "#!/usr/bin/env bash\nexit 0\n")
        move_replay("t1-clavier")(r)
        move_replay("t2-partie")(r)
    branch("forge2", forge2, "| 1 | bloquant | le tampon ne vérifie plus rien |\n\nVerdict : 0 bloquant, 0 grave (avant correction du constat 1)\n")
    code, out, asked, moved = merge("forge2", PS_REJEUX_DIR=empty)
    check(code != 0 and not moved and "not merged" in out, "forge2 (a review with « 1 bloquant », no replay left) is refused:\n" + out)
    # A table row « grave » not said « corrigé », even under a clean last line.
    branch("grave", touch("a.txt"), "| 1 | grave | still open | à faire |\n| 2 | grave | non corrigé |\n\nVerdict : 0 bloquant, 0 grave\n")
    code, out, asked, moved = merge("grave")
    check(code != 0 and not moved and "grave" in out, "a review whose table holds an open grave is refused:\n" + out)
    # The verdict phrase somewhere, not on the last line.
    branch("milieu", touch("b.txt"), "Verdict : 0 bloquant, 0 grave\n\nAjout : un point ouvert.\n")
    code, out, asked, moved = merge("milieu")
    check(code != 0 and not moved, "a verdict that is not the review's last line is refused:\n" + out)
    # forge3 (P4): the review left in the workshop, never committed in the branch.
    left = branch("forge3", touch("c.txt"), "Verdict : 0 bloquant, 0 grave\n", untracked=True)
    code, out, asked, moved = merge("forge3")
    check(code != 0 and not moved and "no fresh review" in out, "a review that is not in the branch is refused (P4):\n" + out)
    os.remove(left)
    # A replay taken out of rejeux/ without a reason in the review.
    branch("retire", move_replay("t2-partie"), good)
    code, out, asked, moved = merge("retire")
    check(code != 0 and not moved and "t2-partie" in out, "a replay taken out without « rejeu retiré » is refused:\n" + out)
    # Every replay taken out, each with its reason: rejeux/ empty is still refused (a merge without any replay).
    branch("vide", forge2, good.replace("\nVerdict", "rejeu retiré : t1-clavier : non tranché\nrejeu retiré : t2-partie : non tranché\n\nVerdict"))
    code, out, asked, moved = merge("vide")
    check(code != 0 and not moved and "rejeu" in out, "an empty rejeux/ is refused:\n" + out)
    # A red self-test after the merge: undone.
    branch("rouge", touch("d.txt"), good)
    code, out, asked, moved = merge("rouge", PS_TOY_SELFTEST_RED="1")
    check(code != 0 and not moved and "selftest " in asked, "a red self-test after the merge undoes it:\n" + out + asked)
    # Review of the lot (M5): a replay whose files change (its oracle emptied) needs a reason, as one taken out.
    def new_oracle(r):
        write(os.path.join(r, "docs", "audits", "ultra", "rejeux", "t1-clavier", "oracle.txt"), "rejeu.absent=zzz never shown\n")
    branch("oracle", new_oracle, good)
    code, out, asked, moved = merge("oracle")
    check(code != 0 and not moved and "t1-clavier" in out, "a replay changed without « rejeu changé » is refused:\n" + out)
    branch("oracle2", new_oracle, good.replace("\nVerdict", "rejeu changé : t1-clavier : the screen's words changed with the fix\n\nVerdict"))
    code, out, asked, moved = merge("oracle2")
    check(code == 0 and moved, "a replay changed with its reason is merged:\n" + out)
    git_toy(root, "reset", "-q", "--hard", "HEAD~2")
    # Second review of the lot (G2): a branch that brings red evidence (rouges-constates/<sha>/) names it in its review.
    def red_evidence(r):
        write(os.path.join(r, "docs", "audits", "ultra", "rouges-constates", "a" * 40, "rouge.txt"), "parent: x\n")
    branch("constat", red_evidence, good)
    code, out, asked, moved = merge("constat")
    check(code != 0 and not moved and "rouge constaté" in out, "red evidence brought without its line in the review is refused:\n" + out)
    branch("constat2", red_evidence, good.replace("\nVerdict", f"rouge constaté : {'a' * 40} : rejoué sur 1234567, rouge, XML lu\n\nVerdict"))
    code, out, asked, moved = merge("constat2")
    check(code == 0 and moved, "red evidence named in the review is merged:\n" + out)
    git_toy(root, "reset", "-q", "--hard", "HEAD~2")
    # Review of the lot (M2): a step that fails after the green checks (here: no stamp to copy into the traces) undoes
    # the merge and leaves no half-written traces.
    def no_stamp(r):
        write(os.path.join(r, "scripts", "bench", "selftest.sh"), FUSION_SELFTEST.replace('echo "a stamp" > "$1/selftest.ok"\n', ""))
    branch("sanstampon", no_stamp, good)
    code, out, asked, moved = merge("sanstampon")
    left = git_toy(root, "status", "--porcelain", "--untracked-files=all", "docs/audits/ultra/portail").strip()
    check(code != 0 and not moved and left == "", "a failure while writing the traces undoes the merge, nothing left:\n" + out + left)
    # Honest: one replay taken out with its reason, an open « moyen » and a fixed grave: merged, the self-test run
    # and the repository's own replays played (PS_REJEUX_DIR ignored).
    branch("honnete", move_replay("t2-partie"), good.replace("\nVerdict", "rejeu retiré : t2-partie : non tranché, retour en attente\n\nVerdict"))
    code, out, asked, moved = merge("honnete", PS_REJEUX_DIR=empty)
    check(code == 0 and moved and "honnete: merged" in out, "an honest branch is merged:\n" + out)
    check("selftest " in asked and "rejeux docs/audits/ultra/rejeux t1-clavier" in asked, "the self-test and the repository's replays ran:\n" + asked)
    # PLAN-RESTE 7.7: the Bench* self-test runs once per zone: the replays' own (their batch is a lot gated by it), kept
    # for the portal's traces, not a second one of the portal before them.
    check(asked.count("selftest ") == 1, "one self-test per merged zone, the replays':\n" + asked)
    # Socle du banc (review, grave 1 and moyen 2): the lot's decisions file is listed at the end of docs/DECISIONS.md in
    # the traces' commit; a traces' commit that fails leaves DECISIONS.md as it was (not the index's version).
    decisions = os.path.join(root, "docs", "DECISIONS.md")
    write(decisions, "# Décisions\n- 2026-11-11 · une décision\n")
    git_toy(root, "add", decisions)
    git_toy(root, "commit", "-q", "-m", "DECISIONS.md")
    with open(decisions, encoding="utf-8") as f:
        before_index = f.read()

    def own_decisions(zone):
        return lambda r: write(os.path.join(r, "docs", "decisions", f"tour-9-{zone}.md"), "- 2026-11-11 · un choix\n- 2026-11-11 · un autre\n")
    hook = os.path.join(root, ".git", "hooks", "commit-msg")
    write(hook, '#!/usr/bin/env bash\ngrep -q "^Portal traces" "$1" && exit 1\nexit 0\n')
    os.chmod(hook, 0o755)
    branch("decko", own_decisions("decko"), good)
    code, out, asked, moved = merge("decko")
    os.remove(hook)
    dirty = git_toy(root, "status", "--porcelain", "--untracked-files=no").strip()
    with open(decisions, encoding="utf-8") as f:
        after = f.read()
    check(code != 0 and not moved and dirty == "" and after == before_index,
          "a failed traces' commit leaves DECISIONS.md as it was:\n" + out + "\nstatus: " + dirty + "\n" + after)
    branch("decok", own_decisions("decok"), good)
    code, out, asked, moved = merge("decok")
    last = git_toy(root, "show", "--stat", "--format=%s", "HEAD")
    head_decisions = git_toy(root, "show", "HEAD:docs/DECISIONS.md")
    check(code == 0 and moved and "docs/decisions/tour-9-decok.md" in head_decisions and "2 décision(s)" in head_decisions
          and last.startswith("Portal traces") and "docs/DECISIONS.md" in last,
          "the lot's decisions file is listed in the traces' commit:\n" + out + "\n" + last + "\n" + head_decisions)


def portal_traces(d):
    """Audit « banc crédible » 2, D1: the portal's traces are kept in the repository. fusion-equipes.sh commits, right
    after each merge it makes, the self-test's summary, stamp and judge (selftest-resume.txt, selftest.ok,
    selftest-chantier.txt) and fusion.txt (the merge, the branch, the review) under docs/audits/ultra/portail/
    <date>-<tour>-<zone>/. The judge counts « fusion sans trace du portail » for every « Merge team … » made under
    that rule (its first parent's fusion-equipes.sh writes there) without them, and « lot sans trace du portail » for
    a lot of seats from round 6 on without its three files."""
    root = fusion_toy(d, "fusion-traces")
    script = os.path.join(root, "scripts", "bench", "fusion-equipes.sh")
    calls = os.path.join(d, "traces-appels.txt")
    git_toy(root, "checkout", "-q", "-b", "eq/tour-9-traces", "fx-int")
    write(os.path.join(root, "scripts", "bench", "x.txt"), "x\n")
    git_toy(root, "add", "scripts/bench/x.txt")
    git_toy(root, "commit", "-q", "-m", "team")
    sha = git_toy(root, "rev-parse", "HEAD").strip()
    write(os.path.join(root, "docs", "audits", "ultra", "tour-9-traces-relecture.md"), f"Relu : {sha}\n\nVerdict : 0 bloquant, 0 grave — fusion possible\n")
    git_toy(root, "add", "docs")
    git_toy(root, "commit", "-q", "-m", "review")
    git_toy(root, "checkout", "-q", "fx-int")
    write(calls, "")
    r = subprocess.run(["bash", script, "tour-9", "traces"], capture_output=True, text=True, env=dict(os.environ, PS_TOY_CALLS=calls))
    check(r.returncode == 0, "the honest branch is merged:\n" + r.stdout + r.stderr)
    merge = git_toy(root, "rev-parse", "HEAD^").strip()
    check(git_toy(root, "log", "-1", "--format=%P", "HEAD^").count(" ") == 1, "HEAD^ is the merge, HEAD its traces")
    kept = [f for f in git_toy(root, "ls-tree", "-r", "--name-only", "HEAD", "docs/audits/ultra/portail").split() if f]
    names = sorted(os.path.basename(f) for f in kept)
    check(names == ["fusion.txt", "selftest-chantier.txt", "selftest-resume.txt", "selftest.ok"], "the four traces are committed:\n" + "\n".join(kept))
    folder = os.path.dirname(kept[0])
    check(re.search(r"/\d{4}-\d\d-\d\d-tour-9-traces$", folder) is not None, "under portail/<date>-<tour>-<zone>/: " + folder)
    fusion = git_toy(root, "show", f"HEAD:{folder}/fusion.txt")
    check(f"fusion: {merge}" in fusion and "branche: eq/tour-9-traces" in fusion and f"relu: {sha}" in fusion, "fusion.txt names the merge, the branch, the review:\n" + fusion)
    check(git_toy(root, "status", "--porcelain", "--untracked-files=no").strip() == "", "nothing left to commit")
    judged = git_toy(root, "show", f"HEAD:{folder}/selftest-chantier.txt")
    check("traces vues" in judged, "the judge kept in the traces ran with the traces there (no « fusion sans trace » of this very merge):\n" + judged)

    # The judge: merges under the rule need their traces; lots from round 6 on need theirs.
    jroot = judge_root(d, "juge-traces")
    resume = os.path.join(jroot, "selftest-resume.txt")
    bench = os.path.join(jroot, "scripts", "bench")
    git_toy(jroot, "init", "-q", "-b", "main")
    write(os.path.join(bench, "fusion-equipes.sh"), "# an older portal\n")
    git_toy(jroot, "add", "-A")
    git_toy(jroot, "commit", "-q", "-m", "start")

    def team_merge(zone, traced):
        git_toy(jroot, "checkout", "-q", "-b", f"eq/tour-9-{zone}", "main")
        write(os.path.join(jroot, "docs", f"{zone}.md"), "x\n")
        git_toy(jroot, "add", "docs")
        git_toy(jroot, "commit", "-q", "-m", f"team {zone}")
        git_toy(jroot, "checkout", "-q", "main")
        git_toy(jroot, "merge", "-q", "--no-ff", "-m", f"Merge team {zone} of tour-9 (audit ultra)", f"eq/tour-9-{zone}")
        full = git_toy(jroot, "rev-parse", "HEAD").strip()
        if traced:
            t = os.path.join(jroot, "docs", "audits", "ultra", "portail", f"2026-11-10-tour-9-{zone}")
            write(os.path.join(t, "fusion.txt"), f"fusion: {full}\n")
            write(os.path.join(t, "selftest-resume.txt"), "1 verts, 0 rouges, 0 en quarantaine, 0 sautés\n")
            write(os.path.join(t, "selftest.ok"), "a stamp\n")
            write(os.path.join(t, "selftest-chantier.txt"), "chantier : 0 écarts\n")
            git_toy(jroot, "add", "docs")
            git_toy(jroot, "commit", "-q", "-m", "traces")
        return git_toy(jroot, "rev-parse", "--short", full).strip()

    old = team_merge("avant", False)
    write(os.path.join(bench, "fusion-equipes.sh"), "# writes docs/audits/ultra/portail/<date>-<tour>-<zone>/\n")
    git_toy(jroot, "add", "scripts")
    git_toy(jroot, "commit", "-q", "-m", "the rule")
    bare = team_merge("nue", False)
    traced = team_merge("tracee", True)
    write(os.path.join(jroot, "docs", "audits", "ultra", "sieges", "tour-5", "lotA", "a", "start.txt"), "lang=fr\n")
    write(os.path.join(jroot, "docs", "audits", "ultra", "sieges", "tour-6", "lotA", "a", "start.txt"), "lang=fr\n")
    lot_b = os.path.join(jroot, "docs", "audits", "ultra", "sieges", "tour-6", "lotB")
    write(os.path.join(lot_b, "a", "start.txt"), "lang=fr\n")
    for n in ("selftest-resume.txt", "selftest.ok", "selftest-chantier.txt"):
        write(os.path.join(lot_b, n), "x\n")
    seal_resume(jroot, resume)
    out = subprocess.run([sys.executable, "-I", os.path.join(HERE, "verifie-chantier.py"), "--root", jroot, "--resume", resume],
                         capture_output=True, text=True).stdout
    check(f"{bare} « Merge team nue of tour-9 (audit ultra) » : fusion sans trace du portail" in out, "a merge under the rule without its traces:\n" + out)
    check(old not in out and traced not in out, "a merge before the rule, and one with its traces, are fine:\n" + out)
    check("sieges/tour-6/lotA : lot sans trace du portail" in out and "tour-5/lotA" not in out and "lotB" not in out,
          "a lot of round 6 without its traces (round 5 is older than the rule):\n" + out)


ZONE_TEST = """package t

import org.junit.Test

class FooTest {
    @Test
    fun works() {}

    fun helper() {}
}
"""


def zone_report(d):
    """PLAN-RESTE 7.1 (from batch 2): fusion-equipes.sh reads the zone's report in the branch
    (docs/audits/ultra/<tour-N>-<zone>-rapport.md): its « tests: » line gives the team's targeted tests (added to the
    Gradle filters); without it, refused (exit 7)."""
    root = fusion_toy(d, "fusion-rapport")
    script = os.path.join(root, "scripts", "bench", "fusion-equipes.sh")
    calls = os.path.join(d, "rapport-appels.txt")
    write(os.path.join(root, "scripts", "bench", "portail-paquet.txt"), "paquet: 2\n")
    write(os.path.join(root, "app", "src", "test", "java", "t", "FooTest.kt"), ZONE_TEST)
    git_toy(root, "add", "scripts", "app")
    git_toy(root, "commit", "-q", "-m", "batch 2, a test")

    def branch(zone, report=None, change=None):
        git_toy(root, "checkout", "-q", "-b", f"eq/tour-9-{zone}", "fx-int")
        write(os.path.join(root, "scripts", "bench", f"{zone}.txt"), "x\n")
        if change:
            change(root)
        if report is not None:
            write(os.path.join(root, "docs", "audits", "ultra", f"tour-9-{zone}-rapport.md"), report)
        git_toy(root, "add", "-A")
        git_toy(root, "commit", "-q", "-m", f"team {zone}")
        sha = git_toy(root, "rev-parse", "HEAD").strip()
        write(os.path.join(root, "docs", "audits", "ultra", f"tour-9-{zone}-relecture.md"),
              f"Relu : {sha}\n\nVerdict : 0 bloquant, 0 grave\n")
        git_toy(root, "add", "docs")
        git_toy(root, "commit", "-q", "-m", "review")
        git_toy(root, "checkout", "-q", "fx-int")

    def merge(zone):
        write(calls, "")
        before = git_toy(root, "rev-parse", "HEAD").strip()
        r = subprocess.run(["bash", script, "tour-9", zone], capture_output=True, text=True, env=dict(os.environ, PS_TOY_CALLS=calls))
        with open(calls, encoding="utf-8") as f:
            asked = f.read()
        return r.returncode, r.stdout + r.stderr, asked, before != git_toy(root, "rev-parse", "HEAD").strip()

    good = "# Rapport\n\ntests: FooTest\n\n- chemin: Accueil | test: FooTest#works\n"
    branch("sansrapport")
    code, out, asked, moved = merge("sansrapport")
    check(code == 7 and not moved and "no zone report" in out, "a branch without its zone report is refused (7):\n" + out)
    branch("sanstests", good.replace("tests: FooTest\n", ""))
    code, out, asked, moved = merge("sanstests")
    check(code == 7 and not moved and "no line « tests: »" in out, "a zone report without « tests: » is refused (7):\n" + out)
    # The list of paths: « chemin: <écran> | test: Classe#méthode », each one a @Test of app/src/test in the branch.
    branch("sanschemin", "# Rapport\n\ntests: FooTest\n")
    code, out, asked, moved = merge("sanschemin")
    check(code == 7 and not moved and "no list of paths" in out, "a zone report without its list of paths is refused:\n" + out)
    branch("malforme", good + "- chemin: Guide — FooTest#works\n")
    code, out, asked, moved = merge("malforme")
    check(code == 7 and not moved and "not « chemin: <écran> | test: Classe#méthode »" in out, "a path line in another format is refused:\n" + out)
    for zone, test, change in (
            ("sansclasse", "BarTest#works", None), ("sansmethode", "FooTest#gone", None), ("aide", "FooTest#helper", None),
            ("appareil", "DeviceTest#runs", lambda r: write(os.path.join(r, "app", "src", "androidTest", "java", "t", "DeviceTest.kt"),
                                                             "class DeviceTest {\n    @Test\n    fun runs() {}\n}\n"))):
        branch(zone, good + f"- chemin: Guide | test: {test}\n", change)
        code, out, asked, moved = merge(zone)
        check(code == 7 and not moved and f"{test} is not a @Test of app/src/test" in out, f"a path whose test {test} is not a test of app/src/test is refused:\n" + out)
    # A replay the branch adds to rejeux/ comes with its last verdict, the line of rejeu-defauts.sh, in the report:
    # « non tenu » (the defect not fixed), or none at all, is refused.
    def new_replay(r):
        write(os.path.join(r, "docs", "audits", "ultra", "rejeux", "t9-nouveau", "start.txt"), "lang=fr\n")
        write(os.path.join(r, "docs", "audits", "ultra", "rejeux", "t9-nouveau", "oracle.txt"), "rejeu.attendu=x\n")
    branch("nontenu", good + "\nt9-nouveau : oracle tenu\nt9-nouveau : oracle non tenu (écran 4)\n", new_replay)
    code, out, asked, moved = merge("nontenu")
    check(code == 7 and not moved and "t9-nouveau" in out and "« oracle non tenu (écran 4) »" in out,
          "a replay added with its last verdict « non tenu » is refused:\n" + out)
    branch("sansverdict", good, new_replay)
    code, out, asked, moved = merge("sansverdict")
    check(code == 7 and not moved and "t9-nouveau added to rejeux/ without its verdict" in out,
          "a replay added without its verdict is refused:\n" + out)
    branch("tenu", good + "\n- t9-nouveau : oracle non tenu (avant la correction)\n- t9-nouveau : oracle tenu\n", new_replay)
    code, out, asked, moved = merge("tenu")
    check(code == 0 and moved, "a replay added with its last verdict « oracle tenu » is merged:\n" + out)
    git_toy(root, "reset", "-q", "--hard", "HEAD~2")
    # Review of banc7 (grave 1): « tests: Classe#méthode », as the teams' sheet writes a test, reaches Gradle as
    # « Classe.méthode » (Gradle's --tests knows no « # »: no test found, the merge undone after the self-test).
    branch("diese", "# Rapport\n\ntests: FooTest#works\n\n- chemin: Accueil | test: FooTest#works\n")
    code, out, asked, moved = merge("diese")
    check(code == 0 and moved and "--tests FooTest.works" in asked and "FooTest#works" not in asked,
          "« Classe#méthode » in « tests: » reaches Gradle as « Classe.méthode »:\n" + out + asked)
    git_toy(root, "reset", "-q", "--hard", "HEAD~2")
    # Tour 9 L10: a report that copies the Gradle command (« :app:testDebugUnitTest --tests '*Foo*' ») gives its bare
    # filters, never « --tests » nor the task as a filter (else Gradle fails on « --tests » with no argument).
    branch("commande", "# Rapport\n\ntests: :app:testDebugUnitTest --tests 'FooTest' --tests \"*Foo*\"\n\n"
           "- chemin: Accueil | test: FooTest#works\n")
    code, out, asked, moved = merge("commande")
    check(code == 0 and moved and "--tests FooTest" in asked and "--tests *Foo*" in asked
          and "--tests --tests" not in asked and "testDebugUnitTest --tests :app" not in asked and "'" not in asked,
          "a « tests: » line copied from the Gradle command gives its bare filters:\n" + out + asked)
    git_toy(root, "reset", "-q", "--hard", "HEAD~2")
    branch("rapportok", good)
    code, out, asked, moved = merge("rapportok")
    check(code == 0 and moved and "--tests FooTest" in asked, "the report's « tests: » are the team's targeted tests:\n" + out + asked)


TOY_FUSE = """import os, sys
with open(os.environ["PS_TOY_CALLS"], "a", encoding="utf-8") as f:
    f.write("fuse-reports " + " ".join(sys.argv[1:]) + "\\n")
for n in ("clusters.md", "clusters-complet.md", "promesses.tsv", "incidents-banc.tsv"):
    with open(os.path.join(sys.argv[1], n), "w", encoding="utf-8") as f:
        f.write("fused\\n")
if "--maj-base" in sys.argv:
    with open("docs/audits/ultra/base.tsv", "a", encoding="utf-8") as f:
        f.write("cle\\tnouveau\\ttour-9\\n")
"""

TOY_DASHBOARD = """import os, sys
with open(os.environ["PS_TOY_CALLS"], "a", encoding="utf-8") as f:
    f.write("tableau " + " ".join(sys.argv[1:]) + "\\n")
with open(os.path.join(sys.argv[-1], "tableau-de-bord.md"), "w", encoding="utf-8") as f:
    f.write("# Tableau\\n")
"""


def portal_recomputes(d):
    """PLAN-RESTE 7.1: after each merge, fusion-equipes.sh fuses the round's reports again with the new keys into the
    base (fuse-reports.py <round> --tour <tour> --maj-base) and recomputes the dashboard (tableau-de-bord.py <rounds>),
    and commits what they write with the merge's traces (nothing left uncommitted)."""
    root = fusion_toy(d, "fusion-recalcul")
    script = os.path.join(root, "scripts", "bench", "fusion-equipes.sh")
    calls = os.path.join(d, "recalcul-appels.txt")
    write(os.path.join(root, "scripts", "bench", "fuse-reports.py"), TOY_FUSE)
    write(os.path.join(root, "scripts", "bench", "tableau-de-bord.py"), TOY_DASHBOARD)
    write(os.path.join(root, "docs", "audits", "ultra", "base.tsv"), "cle\tetat\ttour\n")
    for t in ("tour-8", "tour-9"):
        write(os.path.join(root, "docs", "audits", "ultra", "sieges", t, "lotA", "a", "rapport.md"), "x\n")
    git_toy(root, "add", "scripts", "docs")
    git_toy(root, "commit", "-q", "-m", "the round's seats")
    git_toy(root, "checkout", "-q", "-b", "eq/tour-9-recalcul", "fx-int")
    write(os.path.join(root, "scripts", "bench", "y.txt"), "y\n")
    # Its zone report (required from batch 2, where the recomputation runs too).
    write(os.path.join(root, "app", "src", "test", "java", "t", "FooTest.kt"), "class FooTest {\n    @Test\n    fun works() {}\n}\n")
    write(os.path.join(root, "docs", "audits", "ultra", "tour-9-recalcul-rapport.md"),
          "# Rapport\n\ntests: aucun : maquette du portail\n\n- chemin: Accueil | test: FooTest#works\n")
    git_toy(root, "add", "scripts", "app", "docs")
    git_toy(root, "commit", "-q", "-m", "team")
    sha = git_toy(root, "rev-parse", "HEAD").strip()
    write(os.path.join(root, "docs", "audits", "ultra", "tour-9-recalcul-relecture.md"), f"Relu : {sha}\n\nVerdict : 0 bloquant, 0 grave\n")
    git_toy(root, "add", "docs")
    git_toy(root, "commit", "-q", "-m", "review")
    git_toy(root, "checkout", "-q", "fx-int")
    # Review of banc7 (moyen 1): a step whose failure undoes a merge is a rule of the portal: frozen until batch 2.
    write(calls, "")
    r = subprocess.run(["bash", script, "tour-9", "recalcul"], capture_output=True, text=True, env=dict(os.environ, PS_TOY_CALLS=calls))
    with open(calls, encoding="utf-8") as f:
        asked = f.read()
    check(r.returncode == 0 and "fuse-reports" not in asked and "tableau" not in asked,
          "batch 1: merged, nothing recomputed yet:\n" + r.stdout + r.stderr + asked)
    git_toy(root, "reset", "-q", "--hard", "HEAD~2")
    write(os.path.join(root, "scripts", "bench", "portail-paquet.txt"), "paquet: 2\n")
    git_toy(root, "add", "scripts")
    git_toy(root, "commit", "-q", "-m", "batch 2")
    # A recomputation that fails undoes the merge and leaves nothing behind.
    good_fuse = TOY_FUSE
    write(os.path.join(root, "scripts", "bench", "fuse-reports.py"), "import sys\nsys.exit(3)\n")
    git_toy(root, "commit", "-q", "-am", "a fuse-reports that fails")
    before = git_toy(root, "rev-parse", "HEAD").strip()
    r = subprocess.run(["bash", script, "tour-9", "recalcul"], capture_output=True, text=True, env=dict(os.environ, PS_TOY_CALLS=calls))
    left = git_toy(root, "status", "--porcelain", "--untracked-files=all").strip()
    check(r.returncode != 0 and git_toy(root, "rev-parse", "HEAD").strip() == before and left == "",
          "a failed recomputation undoes the merge, nothing left:\n" + r.stdout + r.stderr + left)
    write(os.path.join(root, "scripts", "bench", "fuse-reports.py"), good_fuse)
    git_toy(root, "commit", "-q", "-am", "fuse-reports back")
    write(calls, "")
    r = subprocess.run(["bash", script, "tour-9", "recalcul"], capture_output=True, text=True, env=dict(os.environ, PS_TOY_CALLS=calls))
    with open(calls, encoding="utf-8") as f:
        asked = f.read()
    check(r.returncode == 0, "the branch is merged:\n" + r.stdout + r.stderr)
    check("fuse-reports docs/audits/ultra/sieges/tour-9 --tour tour-9 --maj-base" in asked, "the round's reports fused again, base updated:\n" + asked)
    check("tableau docs/audits/ultra/sieges/tour-8 docs/audits/ultra/sieges/tour-9" in asked, "the dashboard recomputed on the rounds:\n" + asked)
    last = git_toy(root, "show", "--stat=200", "--format=%s", "HEAD")
    for f in ("docs/audits/ultra/base.tsv", "sieges/tour-9/clusters.md", "sieges/tour-9/clusters-complet.md",
              "sieges/tour-9/promesses.tsv", "sieges/tour-9/incidents-banc.tsv", "sieges/tour-9/tableau-de-bord.md"):
        check(f in last, f"{f} is in the traces' commit:\n" + last)
    check(last.startswith("Portal traces"), "the traces' commit:\n" + last)
    check(git_toy(root, "status", "--porcelain", "--untracked-files=all").strip() == "", "nothing left uncommitted:\n"
          + git_toy(root, "status", "--porcelain", "--untracked-files=all"))


def mark_fixed(d):
    """Review of lot 1 « Le juge » (finding « moyen » 2): marque-corrige.sh runs the judge WITH the summary it was
    given (4th argument or PS_SELFTEST_RESUME), on a toy repository; without one the judge says « résumé absent »."""
    root = judge_root(d, "marque")
    bench = os.path.join(root, "scripts", "bench")
    for name in ("marque-corrige.sh", "verifie-chantier.py", "tampon.sh", "selftest-verdict.py", "selftest-attendus.py",
                 "selftest-quarantaine.txt", "selftest-sauts-connus.txt"):
        with open(os.path.join(HERE, name), encoding="utf-8") as f:
            write(os.path.join(bench, name), f.read())
    git_toy(root, "init", "-q")
    git_toy(root, "add", "app", "docs", "scripts")
    git_toy(root, "commit", "-q", "-m", "toy")
    sha = git_toy(root, "rev-parse", "--short", "HEAD").strip()
    script = os.path.join(bench, "marque-corrige.sh")
    ultra = os.path.join(root, "docs", "audits", "ultra")
    env = {k: v for k, v in os.environ.items() if k != "PS_SELFTEST_RESUME"}

    def mark(*more, **extra):
        write(os.path.join(ultra, "verdicts.tsv"), JUDGE_GOOD)
        write(os.path.join(ultra, "base.tsv"), "cle\tetat\tvu\tnote\tcorrige_au\n")
        r = subprocess.run(["bash", script, "B", sha, "tour-9", *more], capture_output=True, text=True, env=dict(env, **extra))
        check(r.returncode == 0, "marque-corrige.sh ran:\n" + r.stdout + r.stderr)
        return r.stdout

    # The guard of line B is green only in a summary that names it: the judge's answer shows which summary it read.
    green = os.path.join(d, "marque-vert.txt")
    write(green, JUDGE_RESUME)
    other = os.path.join(d, "marque-autre.txt")
    write(other, "1 verts, 0 rouges, 0 en quarantaine, 0 sautés\nvert : AppProofTest#provesIt\n")
    seal_resume(root, green)
    out = mark(green)
    check(f"B: corrigé ({sha}, tour-9) ; clé k2" in out, "the line is marked:\n" + out)
    check("résumé absent" not in out and "pas verte" not in out, "the judge read the summary given as 4th argument:\n" + out)
    with open(os.path.join(ultra, "verdicts.tsv"), encoding="utf-8") as f:
        check(f"\tbanc\tcorrigé\tOther#elsewhere\tBenchFooTest#guardsIt\trecette tel-02\t{sha}\t" in f.read(), "verdicts.tsv: corrigé, with its commit")
    with open(os.path.join(ultra, "base.tsv"), encoding="utf-8") as f:
        check(f"k2\tcorrigé\tt\tB ({sha})\ttour-9\n" in f.read(), "base.tsv: the key, corrigé, with its round")
    seal_resume(root, other)
    out = mark(other)
    check("B : garde BenchFooTest#guardsIt pas verte dans le dernier selftest" in out and "résumé absent" not in out,
          "the judge read THAT summary (the guard is not green in it):\n" + out)
    seal_resume(root, other)
    out = mark(PS_SELFTEST_RESUME=other)
    check("B : garde BenchFooTest#guardsIt pas verte dans le dernier selftest" in out and "résumé absent" not in out,
          "the summary named by PS_SELFTEST_RESUME is read too:\n" + out)
    out = mark()
    check("résumé absent" in out, "without a summary the judge says so:\n" + out)
    # Dry run 7.6 (casse 2): the dashboard is recomputed by marque-corrige.sh itself, on every round as the portal does
    # (the teams' sheet said « tableau-de-bord.py sieges/tour-5 » alone: it wrote a dashboard without the earlier
    # rounds, 94 lines fewer than the portal's, left uncommitted).
    calls = os.path.join(d, "marque-appels.txt")
    write(calls, "")
    write(os.path.join(bench, "tableau-de-bord.py"), TOY_DASHBOARD)
    for t in ("tour-10", "tour-9"):
        write(os.path.join(ultra, "sieges", t, "lotA", "a", "rapport.md"), "x\n")
    mark(green, PS_TOY_CALLS=calls)
    with open(calls, encoding="utf-8") as f:
        asked = f.read()
    check("tableau docs/audits/ultra/sieges/tour-9 docs/audits/ultra/sieges/tour-10\n" in asked,
          "marque-corrige.sh recomputes the dashboard on every round, in order, as the portal does:\n" + asked)


def known_skips_bounded(d):
    """Review of lot 1 « Le juge » (finding « moyen » 3): the list of known skips is bounded. Only « <Class>#drive » of a
    class that inherits HumanTester (a seat's entry point, skipped outside seat mode) is accepted: a real test added
    there would be skipped in silence. selftest-attendus.py --sauts-connus says which entries it refuses (exit 1), and
    selftest.sh is red on them."""
    script = os.path.join(HERE, "selftest-attendus.py")
    root = os.path.join(d, "sauts")
    java = os.path.join(root, "app", "src", "test", "java", "com", "x", "app")
    write(os.path.join(java, "human", "HumanTester.kt"), "package com.x.app.human\nabstract class HumanTester(val name: String) {\n  fun drive() {}\n}\n")
    write(os.path.join(java, "human", "BenchFooTest.kt"), 'package com.x.app.human\nclass BenchFooTest(private val a: String) : HumanTester("foo") {\n  fun guardsIt() {}\n}\n')
    write(os.path.join(java, "human", "BenchAloneTest.kt"), "package com.x.app.human\nclass BenchAloneTest {\n  fun drive() {}\n}\n")
    known = os.path.join(d, "sauts-connus.txt")

    def refused(text, tree=root):
        write(known, text)
        r = subprocess.run([sys.executable, "-I", script, "--root", tree, "--sauts-connus", known], capture_output=True, text=True)
        return r.returncode, r.stdout

    code, out = refused("# a comment\nBenchFooTest#drive | seat entry point | 2026-11-09 | test\n")
    check(code == 0 and out == "", f"a seat's entry point is accepted: {code}\n" + out)
    code, out = refused("BenchFooTest#drive | seat | 2026-11-09 | test\nBenchFooTest#guardsIt | flaky today | 2026-11-09 | test\n")
    check(code == 1 and out.splitlines() == ["saut connu refusé : BenchFooTest#guardsIt (seul « <Classe>#drive » d'une classe qui hérite de HumanTester est accepté)"],
          f"a real test is refused: {code}\n" + out)
    code, out = refused("BenchAloneTest#drive | not a seat | 2026-11-09 | test\n")
    check(code == 1 and "saut connu refusé : BenchAloneTest#drive" in out, f"« drive » of a class that is not a HumanTester is refused: {code}\n" + out)
    code, out = refused("BenchGoneTest#drive | no such class | 2026-11-09 | test\n")
    check(code == 1 and "saut connu refusé : BenchGoneTest#drive" in out, f"a class that does not exist is refused: {code}\n" + out)
    code, out = refused("BenchFooTest#drive[lang=fr] | one case | 2026-11-09 | test\n")
    check(code == 1 and "saut connu refusé : BenchFooTest#drive[lang=fr]" in out, f"only the bare name is accepted: {code}\n" + out)
    # The real list fits the real sources.
    repo = os.path.dirname(os.path.dirname(HERE))
    with open(os.path.join(HERE, "selftest-sauts-connus.txt"), encoding="utf-8") as f:
        real = f.read()
    code, out = refused(real, repo)
    check(code == 0 and "#drive |" in real, f"the real list holds seats' entry points only: {code}\n" + out)
    code, out = refused(real + "BenchSelfTest#reachTagTouchesAVisibleElementInPlace | skipped for now | 2026-11-09 | test\n", repo)
    check(code == 1 and "saut connu refusé : BenchSelfTest#reachTagTouchesAVisibleElementInPlace" in out, f"a real test added to the real list is refused: {code}\n" + out)


NO_NOTES = "retours-benjamin.md absent : les annotations d'essai de verdicts.tsv ne peuvent pas être vérifiées"
JUDGE_HEAD = "tour\titem\tcle\tgravite\tverdict\tetat\tpreuve_appli\tgarde_banc\ttelephone\tcommit\tnote\tgarde_id\n"
JUDGE_GOOD = (JUDGE_HEAD + "t\tA\tk1\tm\tappli\touvert\tAppProofTest#provesIt\t-\trecette tel-01\t-\tn\tK1\n"
              "t\tB\tk2\tm\tbanc\touvert\tOther#elsewhere\tBenchFooTest#guardsIt\trecette tel-02\t-\tn\t-\n")
JUDGE_RESUME = "3 verts, 0 rouges, 0 en quarantaine, 0 sautés\nvert : AppProofTest#provesIt\nvert : BenchFooTest#guardsIt\n"


def judge_root(d, name, verdicts=JUDGE_GOOD):
    """A tiny work for verifie-chantier.py: one app proof (a @KnownDefect), one bench guard, a test without the bench,
    a checklist of two items, an empty base and a summary of the self-test where both ran green."""
    root = os.path.join(d, name)
    tests = os.path.join(root, "app", "src", "test", "java", "x")
    write(os.path.join(tests, "BenchFooTest.kt"), "class BenchFooTest {\n  fun guardsIt() {}\n}\n")
    write(os.path.join(tests, "AppProofTest.kt"),
          'class AppProofTest {\n  @KnownDefect("K1", "m")\n  @Test\n  fun provesIt() {}\n}\nclass Other {\n  @Test\n  fun elsewhere() {}\n}\n')
    write(os.path.join(root, "app", "src", "main", "assets", "recette.json"),
          json.dumps({"id": "r", "milestone": "m", "items": [{"id": "tel-01", "title": "t"}, {"id": "tel-02", "title": "t"}]}))
    ultra = os.path.join(root, "docs", "audits", "ultra")
    write(os.path.join(ultra, "base.tsv"), "cle\tetat\tvu\tnote\tcorrige_au\n")
    write(os.path.join(ultra, "verdicts.tsv"), verdicts)
    write(os.path.join(root, "selftest-resume.txt"), JUDGE_RESUME)
    return root


def junit_sum(lot):
    """tampon.sh's « junit: » line: sha256 of the lot's JUnit XML, names and contents, in C order."""
    import hashlib
    base = os.path.join(lot, "junit")
    names = sorted("./" + os.path.relpath(os.path.join(dp, f), base).replace(os.sep, "/")
                   for dp, _, fs in os.walk(base) for f in fs if f.endswith(".xml"))
    h = hashlib.sha256()
    for n in names:
        h.update((n + "\n").encode("utf-8"))
        with open(os.path.join(base, n[2:]), "rb") as f:
            h.update(f.read())
    return h.hexdigest()


def seal_resume(root, resume):
    """What a green self-test leaves beside its summary (audit « banc crédible » 2, P2 and P3, and the review's G1):
    JUnit results (junit/: the summary's tests as written, plus one green test for each class root's self-test
    expects), the summary selftest-verdict.py makes of them, naming the code it tested (« code testé : <arbre> »), and
    the stamp beside it (selftest.ok) sealing that summary, those results and that code. A toy that is no git
    repository is made one (no commit); its own summary, stamp and results are kept out of its code."""
    import hashlib
    import shutil
    from xml.sax.saxutils import quoteattr
    if not os.path.isfile(resume):
        return
    if not os.path.isdir(os.path.join(root, ".git")):
        subprocess.run(["git", "-C", root, "init", "-q"], check=True)
    os.makedirs(os.path.join(root, ".git", "info"), exist_ok=True)
    with open(os.path.join(root, ".git", "info", "exclude"), "a", encoding="utf-8") as f:
        f.write("/selftest-resume.txt\n/selftest.ok\n/junit/\n")
    lot = os.path.dirname(os.path.abspath(resume))
    cases, seen = [], set()
    with open(resume, encoding="utf-8") as f:
        for line in f.read().splitlines():
            m = re.match(r"^(vert|sauté|rouge|quarantaine rouge) : ([A-Za-z0-9_]+)#([^ ]+)(?: : (.*))?$", line)
            if not m or m.group(3) == "*":
                continue
            kind, cls, meth, why = m.group(1), m.group(2), m.group(3), m.group(4) or ""
            seen.add(cls)
            body = (f"<skipped message={quoteattr(why)}/>" if kind == "sauté" else
                    f"<failure message={quoteattr(why)}/>" if kind != "vert" else "")
            cases.append(f'<testcase classname="x.{cls}" name={quoteattr(meth)}>{body}</testcase>')
    expected = [l.split()[1] for l in subprocess.run([sys.executable, "-I", os.path.join(HERE, "selftest-attendus.py"), "--root", root],
                                                     capture_output=True, text=True).stdout.splitlines() if len(l.split()) == 2]
    cases += [f'<testcase classname="{n}" name="sealedRun"/>' for n in expected if n.rsplit(".", 1)[-1] not in seen]
    shutil.rmtree(os.path.join(lot, "junit"), ignore_errors=True)
    write(os.path.join(lot, "junit", "banc", "TEST-seal.xml"), "<testsuite>" + "".join(cases) + "</testsuite>")
    listed = os.path.join(lot, "junit-attendus.tmp")
    write(listed, "".join(n.rsplit(".", 1)[-1] + "\n" for n in expected))
    subprocess.run([sys.executable, "-I", os.path.join(HERE, "selftest-verdict.py"), os.path.join(lot, "junit"),
                    os.path.join(HERE, "selftest-quarantaine.txt"), resume, listed, os.path.join(lot, "selftest-gradle-echecs.txt"),
                    os.path.join(HERE, "selftest-sauts-connus.txt")], capture_output=True, text=True)
    os.remove(listed)
    code = subprocess.run(["bash", os.path.join(HERE, "tampon.sh"), "code", root], capture_output=True, text=True).stdout.strip()
    with open(resume, "a", encoding="utf-8") as f:
        f.write(f"code testé : {code}\n")
    with open(resume, "rb") as f:
        digest = hashlib.sha256(f.read()).hexdigest()
    write(os.path.join(lot, "selftest.ok"), f"resume: {digest}\njunit: {junit_sum(lot)}\ncode: {code}\n")


def judge_refuses_unsealed_summary(d):
    """Audit « banc crédible » 2, P3: the judge reads a summary only when it is sealed for THIS code: the summary names
    the code it tested (« code testé : <arbre> ») and the stamp beside it (selftest.ok) seals that summary and that
    code. A summary written by hand (the audit's 12 « vert : » lines took the judge from 38 to 22 gaps), one of another
    code, or one changed after its stamp, is refused: « résumé refusé », and no guard is green in it."""
    root = judge_root(d, "juge-sceau")
    resume = os.path.join(root, "selftest-resume.txt")
    script = os.path.join(HERE, "verifie-chantier.py")

    def judge():
        r = subprocess.run([sys.executable, "-I", script, "--root", root, "--sans-git", "--resume", resume], capture_output=True, text=True)
        return r.stdout + r.stderr

    seal_resume(root, resume)
    out = judge()
    check("résumé refusé" not in out and "pas verte" not in out, "a sealed summary of this code is read:\n" + out)
    # Written by hand (no stamp beside it, no code named).
    write(resume, JUDGE_RESUME)
    os.remove(os.path.join(root, "selftest.ok"))
    out = judge()
    check("résumé refusé" in out and "B : garde BenchFooTest#guardsIt pas verte dans le dernier selftest" in out,
          "a summary written by hand is refused, its « vert : » lines worth nothing:\n" + out)
    # A stamp written by hand that does not seal this summary.
    seal_resume(root, resume)
    with open(resume, "a", encoding="utf-8") as f:
        f.write("vert : BenchAddedByHandTest#guards\n")
    out = judge()
    check("résumé refusé" in out and "pas verte" in out, "a summary changed after its stamp is refused:\n" + out)
    # Sealed, then the code changes (a test file): the summary is another code's.
    write(resume, JUDGE_RESUME)
    seal_resume(root, resume)
    write(os.path.join(root, "app", "src", "test", "java", "x", "LaterTest.kt"), "class LaterTest\n")
    out = judge()
    check("résumé refusé" in out and "autre code" in out and "pas verte" in out, "a summary of another code is refused:\n" + out)
    # A docs change is no code change: the summary still fits.
    os.remove(os.path.join(root, "app", "src", "test", "java", "x", "LaterTest.kt"))
    write(os.path.join(root, "docs", "notes.md"), "a note\n")
    out = judge()
    check("résumé refusé" not in out and "pas verte" not in out, "a change under docs/ keeps the summary:\n" + out)
    # Review of the lot (G1): a stamp of two lines written by hand (« resume: » and « code: », both anyone can compute),
    # no JUnit results beside it: refused.
    import hashlib
    write(resume, JUDGE_RESUME)
    code_here = subprocess.run(["bash", os.path.join(HERE, "tampon.sh"), "code", root], capture_output=True, text=True).stdout.strip()
    with open(resume, "a", encoding="utf-8") as f:
        f.write(f"code testé : {code_here}\n")
    with open(resume, "rb") as f:
        digest = hashlib.sha256(f.read()).hexdigest()
    shutil_rm = __import__("shutil").rmtree
    shutil_rm(os.path.join(root, "junit"), ignore_errors=True)
    write(os.path.join(root, "selftest.ok"), f"resume: {digest}\ncode: {code_here}\n")
    out = judge()
    check("résumé refusé" in out and "pas verte" in out, "a stamp written by hand without JUnit results is refused (G1):\n" + out)
    # A portal trace committed by fusion-equipes.sh (« Portal traces of the merge … ») is read without its XML; the same
    # files committed by any other commit are not.
    seal_resume(root, resume)
    trace = os.path.join(root, "docs", "audits", "ultra", "portail", "2026-11-10-tour-9-x")
    for name in ("selftest-resume.txt", "selftest.ok"):
        with open(os.path.join(root, name), encoding="utf-8") as f:
            write(os.path.join(trace, name), f.read())
    tresume = os.path.join(trace, "selftest-resume.txt")
    git_toy(root, "add", "docs")
    git_toy(root, "commit", "-q", "-m", "traces written by hand")
    r = subprocess.run([sys.executable, "-I", script, "--root", root, "--sans-git", "--resume", tresume], capture_output=True, text=True)
    check("résumé refusé" in r.stdout, "traces committed by another commit than the portal's are refused:\n" + r.stdout)
    git_toy(root, "rm", "-q", "-r", "docs/audits/ultra/portail")
    git_toy(root, "commit", "-q", "-m", "out")
    for name in ("selftest-resume.txt", "selftest.ok"):
        with open(os.path.join(root, name), encoding="utf-8") as f:
            write(os.path.join(trace, name), f.read())
    git_toy(root, "add", "docs")
    git_toy(root, "commit", "-q", "-m", "Portal traces of the merge of x (tour-9)")
    r = subprocess.run([sys.executable, "-I", script, "--root", root, "--sans-git", "--resume", tresume], capture_output=True, text=True)
    check("résumé refusé" not in r.stdout and "pas verte" not in r.stdout, "a portal trace committed by the portal is read:\n" + r.stdout)


def proof_must_run(d):
    """Audit « banc crédible » 2, P5: a proof without the bench is a test that runs. `fun name` found in the class was
    enough: the proof of K1 behind @Ignore, or renamed with « // fun provesIt » left in a comment, kept 0 gaps."""
    root = judge_root(d, "juge-preuve-tourne")
    resume = os.path.join(root, "selftest-resume.txt")
    proof = os.path.join(root, "app", "src", "test", "java", "x", "AppProofTest.kt")
    script = os.path.join(HERE, "verifie-chantier.py")

    def judge(text):
        write(proof, text)
        seal_resume(root, resume)
        r = subprocess.run([sys.executable, "-I", script, "--root", root, "--sans-git", "--resume", resume], capture_output=True, text=True)
        return r.stdout + r.stderr

    other = "class Other {\n  @Test\n  fun elsewhere() {}\n}\n"
    out = judge('class AppProofTest {\n  @KnownDefect("K1", "m")\n  @Test\n  fun provesIt() {}\n}\n' + other)
    check("chantier : 0 écarts" in out, "the proof runs: 0 gap\n" + out)
    out = judge('class AppProofTest {\n  @KnownDefect("K1", "m")\n  @org.junit.Ignore("flaky") @Test\n  fun provesIt() {}\n}\n' + other)
    check("A : preuve d'appli AppProofTest#provesIt n'est pas un test qui tourne" in out, "a proof behind @Ignore does not run:\n" + out)
    out = judge('class AppProofTest {\n  // fun provesIt() was the proof\n  @Test\n  fun provesItGone() {}\n}\n' + other)
    check("A : preuve d'appli AppProofTest#provesIt" in out and "chantier : 0 écarts" not in out, "a proof left in a comment does not run:\n" + out)
    out = judge("class AppProofTest {\n  fun provesIt() {}\n}\n" + other)
    check("A : preuve d'appli AppProofTest#provesIt n'est pas un test qui tourne" in out, "a helper without @Test is no proof:\n" + out)
    # Lot « verdicts »: a proof without the bench is never a seat of the bench (a class that inherits HumanTester, by
    # itself or through a base class): its name is no Bench*, but the bench plays it (Tour5BloquantsTest).
    seated = '@KnownDefect("K1", "m")\n  @Test\n  fun provesIt() {}\n}\n'
    out = judge('class AppProofTest : HumanTester("x") {\n  ' + seated + other)
    check("A : preuve d'appli AppProofTest#provesIt est un test du banc (hérite de HumanTester)" in out, "a seat of the bench is no proof without it:\n" + out)
    out = judge('abstract class SeatBase(n: String) : HumanTester(n)\nclass AppProofTest : SeatBase("x") {\n  ' + seated + other)
    check("A : preuve d'appli AppProofTest#provesIt est un test du banc (hérite de HumanTester)" in out, "nor through a base class:\n" + out)
    out = judge('class AppProofTest : Object() {\n  ' + seated + other)
    check("chantier : 0 écarts" in out, "another base class is no bench:\n" + out)
    # Review of « verdicts » (medium): a constructor whose defaults call functions (nested parentheses) hid the seat.
    out = judge('class AppProofTest(n: Int = f(g(1)), s: String = h()) : HumanTester(name(n)) {\n  ' + seated + other)
    check("A : preuve d'appli AppProofTest#provesIt est un test du banc (hérite de HumanTester)" in out, "nested parentheses in the constructor (seat_nested):\n" + out)


def native_missing(d):
    """PLAN-RESTE 5.9: an UnsatisfiedLinkError or « moteur absent » in a seat's journal is counted."""
    seat = os.path.join(d, "native", "a")
    write(os.path.join(seat, "journal.txt"), JOURNAL_A.replace("    at com.pocketstudio.app.Foo.bar(Foo.kt:1)",
          "    java.lang.UnsatisfiedLinkError: no pocketstudio\n#5 SON (banc : moteur absent)"))
    run(os.path.join(HERE, "seat-metrics.py"), seat)
    with open(os.path.join(seat, "mesures.json"), encoding="utf-8") as f:
        m = json.load(f)["mesures"]
    check(m["moteur_absent"] == 2, f"two lines: {m['moteur_absent']}")


def first_screen(d):
    """PLAN-RESTE 4.6: the first screen's time (real, the app's clock, since the JVM started), whether the bench's
    workers were busy and whether it came blank, from the journal's « #0 PREMIER ECRAN » line into mesures.json; a blank
    first screen while the bench was at rest is the app's to judge (« à trancher »), never waited for."""
    seat = os.path.join(d, "first", "a")
    def measured(line):
        write(os.path.join(seat, "journal.txt"), JOURNAL_B.replace("#1 ROUTE", line + "\n#1 ROUTE", 1))
        run(os.path.join(HERE, "seat-metrics.py"), seat)
        with open(os.path.join(seat, "mesures.json"), encoding="utf-8") as f:
            return json.load(f)["mesures"]["premier_ecran_s"]
    m = measured("#0 PREMIER ECRAN reel_s=6.4 simule_s=1.5 jvm_s=48.2 travail=oui vide=non attente_s=4.9")
    check(m == {"reel": 6.4, "simule": 1.5, "jvm": 48.2, "travail_de_fond": True, "vide": False, "attente_banc": 4.9, "verdict": "-"},
          f"busy bench, screen waited for: {m}")
    m = measured("#0 PREMIER ECRAN reel_s=1.6 simule_s=1.5 jvm_s=30.0 travail=non vide=oui attente_s=0")
    check(m["vide"] and not m["travail_de_fond"] and m["verdict"] == "à trancher", f"blank, bench at rest: the app's to judge: {m}")
    m = measured("#0 SIEGE rien")
    check(m is None, f"no line (an older bench): None, not invented: {m}")


REPORT_EXPORTS = """siege: a | profil: ado | lang: fr | device: phone | font: 100 | mode: simple
defauts:
  - ecran: 4 | cible: Mes exports | geste: touche
    attendu: un fichier léger | obtenu: le fichier pèse 3 Mo pour 4 s
    symptome: texte-faux
    gravite: moyen | bloque: non
  - ecran: 5 | cible: Exporter | geste: touche
    attendu: un export rapide | obtenu: l'export a pris 4 min pour 4 pistes
    symptome: lent
    gravite: moyen | bloque: non
  - ecran: 6 | cible: Partager | geste: touche
    attendu: 16 mesures | obtenu: le morceau exporté dure 8 mesures au lieu de 16
    symptome: perdu
    gravite: moyen | bloque: non
"""


JOURNAL_EXPORTS = """#0 SIEGE lang=fr device=phone font=100 mode=simple
#1 ROUTE mix | MODE simple | EMPREINTE aaaa | project=p-1 no tuto
#1 > touche 10 10
#1 DOIGT export_my_exports « Mes exports »
#2 ROUTE dialogue:rename | MODE simple | EMPREINTE bbbb | project=p-1 no tuto
#2 > touche 20 20
#2 DOIGT rename_field « Nom »
#3 ROUTE mix | MODE simple | EMPREINTE cccc | project=p-1 no tuto
#3 > touche 30 30
#3 DOIGT export_wav « WAV »
"""

REPORT_EXPORTS_B = """siege: b | profil: ado | lang: fr | device: phone | font: 100 | mode: simple
defauts:
  - geste: 1 | ecran.vu: 2 | cible: Mes exports | geste.type: touche
    attendu: mon morceau | obtenu: le fichier fait 1 KB, il est vide
    symptome: texte-faux
    gravite: moyen | revu: non | banc?: non | promesse: -
  - geste: 2 | ecran.vu: 3 | cible: Nom | geste.type: touche
    attendu: un texte lisible | obtenu: la taille du texte est trop petite dans la fenêtre de partage
    symptome: texte-faux
    gravite: moyen | revu: non | banc?: non | promesse: -
  - geste: 3 | ecran.vu: 4 | cible: WAV | geste.type: touche
    attendu: un fichier | obtenu: le fichier a été écrit en 3 s mais il ne s'ouvre pas
    symptome: texte-faux
    gravite: moyen | revu: non | banc?: non | promesse: -
"""

REPORT_EXPORTS_C = """siege: c | profil: ado | lang: fr | device: phone | font: 100 | mode: simple
defauts:
  - geste: 1 | ecran.vu: 2 | cible: Mes exports | geste.type: touche
    attendu: mon morceau | obtenu: le fichier fait 3 Ko
    symptome: texte-faux
    gravite: moyen | revu: non | banc?: non | promesse: -
  - geste: 3 | ecran.vu: 4 | cible: WAV | geste.type: touche
    attendu: un fichier | obtenu: l'export a mis 2 min et il est vide
    symptome: texte-faux
    gravite: moyen | revu: non | banc?: non | promesse: -
"""


def export_figures_are_the_benchs(d):
    """PLAN-RESTE 4.7 (T5-Cc-41b, « 1 KB », 4 min for 4 tracks): an export's size and the time it took are the bench's
    (a shadow encoder that copies, a stand-in engine): a card about them is « banc », said so on its line; a card about
    what the file holds (its length in bars) stays the app's."""
    rnd = os.path.join(d, "exports")
    write(os.path.join(rnd, "lotA", "a", "journal.txt"), JOURNAL_A)
    write(os.path.join(rnd, "lotA", "a", "rapport.md"), REPORT_EXPORTS)
    base = os.path.join(rnd, "base.tsv")
    write(base, "cle\tetat\tvu\tnote\n")
    text = run(os.path.join(HERE, "fuse-reports.py"), rnd, "--base", base, "--tour", "tour-6")
    mark = "[banc : taille ou durée d'un export, non représentatives]"
    size = [l for l in text.splitlines() if "mes exports" in l]
    slow = [l for l in text.splitlines() if "exporter" in l]
    bars = [l for l in text.splitlines() if "partager" in l]
    check(size and mark in size[0], "the size of an export is the bench's:\n" + text)
    check(slow and mark in slow[0], "the time an export took is the bench's:\n" + text)
    check(bars and mark not in bars[0] and "[banc" not in bars[0], "what the file holds stays the app's:\n" + text)
    # Review of « banc6a » (important): a real empty export of 1 KB is no limit of the bench (its shadow codec writes
    # 768 000 bytes for 4 s), not even a doubt from its tag; « taille » of a text, « fichier » alone or « en 3 s » alone
    # make no export figure.
    write(os.path.join(rnd, "lotA", "b", "journal.txt"), JOURNAL_EXPORTS)
    write(os.path.join(rnd, "lotA", "b", "rapport.md"), REPORT_EXPORTS_B)
    text = run(os.path.join(HERE, "fuse-reports.py"), rnd, "--base", base, "--tour", "tour-6")
    for tag, what in (("export_my_exports", "an empty export of 1 KB"), ("rename_field", "the size of a text"),
                      ("export_wav", "« écrit en 3 s » on a file that does not open")):
        found = [l for l in text.splitlines() if tag in l]
        check(found and mark not in found[0], f"{what} is no export figure of the bench:\n" + text)
    empty = [l for l in text.splitlines() if "export_my_exports" in l]
    check("[banc" not in empty[0], "an empty export of 1 KB is the app's, not a doubt of the bench:\n" + text)
    # Review of « banc6b » (M1): each guard on its own. A card of 3 Ko without « vide » (the 64 KB bound alone), and a
    # card « vide » with no size but the time it took (the word alone): both stay the app's.
    rnd2 = os.path.join(d, "exports-seuil")
    write(os.path.join(rnd2, "lotA", "c", "journal.txt"), JOURNAL_EXPORTS)
    write(os.path.join(rnd2, "lotA", "c", "rapport.md"), REPORT_EXPORTS_C)
    base2 = os.path.join(rnd2, "base.tsv")
    write(base2, "cle\tetat\tvu\tnote\n")
    text = run(os.path.join(HERE, "fuse-reports.py"), rnd2, "--base", base2, "--tour", "tour-6")
    for tag, what in (("export_my_exports", "an export of 3 Ko (not « vide »)"), ("export_wav", "an export « vide » (no size)")):
        found = [l for l in text.splitlines() if tag in l]
        check(found and mark not in found[0] and "[banc" not in found[0], f"{what} is the app's, no export figure of the bench:\n" + text)


def seat_exit(d):
    """sortie-de-siege.py (PLAN-RESTE 4.2): a file written beside the seats during the lot is counted at the lot's
    level; a seat's own files and the white list (selftest.ok, *.tsv…) are not."""
    lot = os.path.join(d, "lotX")
    write(os.path.join(lot, "a", "start.txt"), "x")
    script = os.path.join(HERE, "sortie-de-siege.py")
    run(script, "avant", lot)
    write(os.path.join(lot, "a", "journal.txt"), "x")
    write(os.path.join(lot, "c-out.txt"), "x")
    write(os.path.join(lot, "selftest.ok"), "x")
    write(os.path.join(lot, "notes", "idee.txt"), "x")
    out = run(script, "apres", lot)
    check("2 fichier(s) hors des sièges" in out, out)
    with open(os.path.join(lot, "lot.json"), encoding="utf-8") as f:
        check(json.load(f)["fichiers_hors_lot"] == ["c-out.txt", "notes/idee.txt"], "the two foreign files")
    with open(os.path.join(lot, "incidents-lot.tsv"), encoding="utf-8") as f:
        text = f.read()
    check("lot\t-\t-\tfichier écrit hors des sièges : c-out.txt" in text, text)
    # Review of banc45: both reach the round's incidents-banc.tsv: the lot's foreign files, and a state a seat inherited
    # and the bench put back (« #0 BANC : … » in its journal); the journal's other « BANC » lines stay the journal's.
    write(os.path.join(lot, "a", "journal.txt"), "#0 BANC : état hérité remis (laissé par le test d'avant, HumanTesterB#drive, ou par "
          "un test sans la règle passé entre les deux) : I18n.lang = EN\n#0 SIEGE lang=fr\n#3 BANC repos non venu en 20 s (1 fois)\n")
    run(os.path.join(HERE, "fuse-reports.py"), lot, "--base", os.path.join(lot, "base.tsv"), "--verdicts", os.path.join(lot, "verdicts.tsv"))
    with open(os.path.join(lot, "incidents-banc.tsv"), encoding="utf-8") as f:
        incidents = f.read()
    check("a\t0\t-\tétat hérité remis (laissé par le test d'avant, HumanTesterB#drive" in incidents and "I18n.lang = EN" in incidents,
          "the inherited state put back, listed for its seat:\n" + incidents)
    check(". (lot)\t-\t-\tfichier écrit hors des sièges : c-out.txt" in incidents, "the lot's foreign file listed:\n" + incidents)
    check("repos non venu" not in incidents and incidents.count("\n") == 4, "nothing else:\n" + incidents)


def seat_exit_anchored(d):
    """Audit « banc crédible » 2, P7: the white list of sortie-de-siege.py holds at the lot's root only (« *.md » let
    g/rapport.md and notes/brouillon.tsv through), and a file written in the repository outside the lot (new or
    changed) is seen too (--depot: the repository whose state is taken before and after; the script's own by default).
    A seat writing in another seat's folder stays invisible while they share one user (said, not caught)."""
    depot = os.path.join(d, "sortie-p7", "depot")
    write(os.path.join(depot, "app", "x.kt"), "a\n")
    git_toy(depot, "init", "-q")
    git_toy(depot, "add", "app")
    git_toy(depot, "commit", "-q", "-m", "toy")
    lot = os.path.join(depot, "docs", "sieges", "lotX")
    for seat in ("a", "b"):
        write(os.path.join(lot, seat, "start.txt"), "x")
    script = os.path.join(HERE, "sortie-de-siege.py")
    run(script, "avant", lot, "--depot", depot)
    write(os.path.join(lot, "a", "journal.txt"), "x")
    write(os.path.join(lot, "b", "ecrit-par-a.txt"), "x")
    write(os.path.join(lot, "README.md"), "x")
    write(os.path.join(lot, "selftest-resume.txt"), "x")
    write(os.path.join(lot, "g", "rapport.md"), "x")
    write(os.path.join(lot, "notes", "brouillon.tsv"), "x")
    write(os.path.join(lot, "espion.txt"), "x")
    write(os.path.join(depot, "hors-du-lot.txt"), "x")
    write(os.path.join(depot, "app", "x.kt"), "changed\n")
    out = run(script, "apres", lot, "--depot", depot)
    with open(os.path.join(lot, "lot.json"), encoding="utf-8") as f:
        found = json.load(f)["fichiers_hors_lot"]
    check(found == ["dépôt : app/x.kt", "dépôt : hors-du-lot.txt", "espion.txt", "g/rapport.md", "notes/brouillon.tsv"],
          "the white list holds at the lot's root, and the repository is watched:\n" + out + json.dumps(found, ensure_ascii=False))


def corrections_by_target(d):
    """applique-corrections.py (PLAN-RESTE 6.1): two cards on one screen; a citation with a « cible » resolves to its
    card, one without stays ambiguous."""
    rnd = os.path.join(d, "corr", "tour-9")
    make_round(rnd)
    two = REPORT_A.replace("  - ecran: 1 | cible: REC | geste: touche", "  - ecran: 4 | cible: REC | geste: touche")
    write(os.path.join(rnd, "a", "rapport-a.txt"), two)
    base = os.path.join(d, "corr", "base.tsv")
    run(os.path.join(HERE, "fuse-reports.py"), rnd, "--base", base, "--maj-base", "--tour", "tour-9")
    corr = os.path.join(d, "corr", "corrections.tsv")
    write(corr, "tour\titem\tsiege\tecran\tetat\tcommit\ttest\tnote\tcible\n"
          "tour-9\tX-1\ta\t4\tcorrigé\tabc1234\tT\tn\trec\n"
          "tour-9\tX-2\ta\t4\tbanc\tabc1234\tT\tn\t\n")
    out = run(os.path.join(HERE, "applique-corrections.py"), "--corrections", corr, "--base", base, "--sieges", os.path.join(d, "corr"))
    check("1 ambiguës" in out and "X-2" in out, "the citation without a target is the only ambiguous one:\n" + out)
    with open(base, encoding="utf-8") as f:
        text = f.read()
    check("padlive|rec|incompris\tcorrigé\ttour-9\t" in text.replace("\n", "\n") or "|rec|incompris\tcorrigé" in text,
          "the REC card is the one marked corrected:\n" + text)


def missions_of_round_1(d):
    """Round 1 (lot banc): the oracles of tuto-facile, tuto-pro, synthe, libre and a challenge opened without stars."""
    c = os.path.join(d, "c")
    write(os.path.join(c, "start.txt"), "mission=tuto-pro\n")
    write(os.path.join(c, "journal.txt"), JOURNAL_B)
    # jump_up's first three chapters done in Pro (bases, kick, snare), the store's JSON escaped as Android writes it.
    done = ["ref", "tempo", "key", "ready", "kick_hear", "kick_do", "kick_sound", "snare_do", "clap_do"]
    prefs = json.dumps({"style": "jump_up", "level": "Pro", "done": done, "current": "hat_do"}).replace('"', "&quot;")
    write(os.path.join(c, "etat", "prefs", "tuto.xml"), f"<?xml version='1.0' encoding='utf-8' standalone='yes' ?>\n<map>\n    <string name=\"p-3\">{prefs}</string>\n</map>\n")
    write(os.path.join(c, "etat", "resume.json"), json.dumps({"projects": [], "shared": [], "prefs": {"simpleMode": False}}))
    out = run(os.path.join(HERE, "seat-metrics.py"), c)
    # Lot banc 0.22.1 (B1, seats e and f): whole chapters without the course's « Bravo » are not the mission done.
    check("mission=partielle" in out and "3 chapitre(s) entier(s)" in out and "sans Bravo" in out,
          "three whole chapters in Pro, no Bravo: partial:\n" + out)
    # The whole course in Pro (its listening steps aside, as the app's « Tuto fini : bravo ! » counts them): done.
    with open(os.path.join(os.path.dirname(os.path.dirname(HERE)), "project-model", "src", "main", "resources", "tutos", "jump_up.json"), encoding="utf-8") as f:
        course = json.load(f)
    pro = [s for ch in course["chapters"] if "p" in (ch.get("levels") or "p")
           for s in ch["steps"] if "p" in (s.get("levels") or "p")]
    every = [s["id"] for s in pro if s.get("check") != "listen"]
    prefs = json.dumps({"style": "jump_up", "level": "Pro", "done": every, "current": "share"}).replace('"', "&quot;")
    write(os.path.join(c, "etat", "prefs", "tuto.xml"), f"<map><string name=\"p-3\">{prefs}</string></map>")
    out = run(os.path.join(HERE, "seat-metrics.py"), c)
    check("mission=reussie" in out and "Bravo" in out and "sans Bravo" not in out, "the whole course in Pro, Bravo:\n" + out)
    # All but the last step (seat e: 9 chapters of 16, « Fast fertig! »): partial.
    prefs = json.dumps({"style": "jump_up", "level": "Pro", "done": every[:-1], "current": "share"}).replace('"', "&quot;")
    write(os.path.join(c, "etat", "prefs", "tuto.xml"), f"<map><string name=\"p-3\">{prefs}</string></map>")
    out = run(os.path.join(HERE, "seat-metrics.py"), c)
    check("mission=partielle" in out and "sans Bravo" in out, "one step left, no Bravo: partial:\n" + out)
    prefs = json.dumps({"style": "jump_up", "level": "Pro", "done": done, "current": "hat_do"}).replace('"', "&quot;")
    write(os.path.join(c, "etat", "prefs", "tuto.xml"), f"<map><string name=\"p-3\">{prefs}</string></map>")
    out = run(os.path.join(HERE, "seat-metrics.py"), c, "--mission", "tuto-facile")
    check("mission=partielle" in out and "niveau demandé : Facile" in out, "the course done in Pro is not the Facile one:\n" + out)
    # Two steps only, Facile (the store leaves the default level out): partial.
    prefs = json.dumps({"style": "jump_up", "done": ["ref", "tempo"], "current": "key"}).replace('"', "&quot;")
    write(os.path.join(c, "etat", "prefs", "tuto.xml"), f"<map><string name=\"p-3\">{prefs}</string></map>")
    out = run(os.path.join(HERE, "seat-metrics.py"), c, "--mission", "tuto-facile")
    check("mission=partielle" in out and "en Facile : 2 étape(s), 0 chapitre(s)" in out, "two steps of the first chapter:\n" + out)

    # synthe, from the projects' files (round 1's states): the same sound on the Synth and on « Basse », both with notes.
    sound = {"values": [0.5, 0.1, 0.3]}
    project = {"name": "Mon projet 1", "synthEngine": 0, "synth": sound, "synthNotes": {"notes": [{"start": 0}]},
               "tracks": [{"name": "Basse", "engine": 0, "synth": sound, "notes": {"notes": [{"start": 0}, {"start": 8}]}}]}
    write(os.path.join(c, "etat", "projects", "p-3", "project.json"), json.dumps(project))
    out = run(os.path.join(HERE, "seat-metrics.py"), c, "--mission", "synthe")
    check("mission=reussie" in out and "Synthé, Basse" in out, "one sound on two tracks:\n" + out)
    project["tracks"][0]["synth"] = {"values": [0.0, 0.0, 0.3]}
    write(os.path.join(c, "etat", "projects", "p-3", "project.json"), json.dumps(project))
    out = run(os.path.join(HERE, "seat-metrics.py"), c, "--mission", "synthe")
    check("mission=partielle" in out, "two different sounds: partial:\n" + out)
    # Tour 18: notes written in a part that is not the one shown count too.
    project["tracks"][0].update(synth=sound, notes={"notes": []})
    project.update(synthNotes={"notes": []}, scenes=[{"synthNotes": {"notes": [{"start": 0}]}, "trackNotes": {"1": {"notes": [{"start": 0}]}}}, {}])
    project["tracks"][0]["id"] = 1
    write(os.path.join(c, "etat", "projects", "p-3", "project.json"), json.dumps(project))
    out = run(os.path.join(HERE, "seat-metrics.py"), c, "--mission", "synthe")
    check("mission=reussie" in out and "Synthé, Basse" in out, "notes in a part not shown:\n" + out)
    # SeatState's facts (round 2 on): an untouched sound does not count.
    write(os.path.join(c, "etat", "resume.json"), json.dumps({"projects": [{"name": "P", "synth_tracks": [
        {"name": "Synthé", "sound": "x", "notes": 3, "edited": False}, {"name": "Basse", "sound": "x", "notes": 2, "edited": False}]}], "shared": []}))
    out = run(os.path.join(HERE, "seat-metrics.py"), c, "--mission", "synthe")
    check("mission=non" in out, "the default sound on two tracks is not a sound made:\n" + out)

    # libre (PLAN-RESTE 6.4, hardened): ended by the tester on 3 screens or more is not enough; « réussie » needs a
    # sound heard AND a trace on the phone (a saved change or a shared file). Round 5: A c « réussie » without a sound.
    free = JOURNAL_B.replace("#2 FIN : fin", "#2 > touche 2 2\n#3 ROUTE mixer/tab_Mix | MODE pro | EMPREINTE 3333 | project=p-2 no tuto\n#3 SON Son : rien ne joue.\n#3 > touche 3 3\n"
                             "#4 ROUTE padlive | MODE pro | EMPREINTE 4444 | project=p-2 no tuto\n#4 SON Son : rien ne joue.\n#4 FIN : fin")
    write(os.path.join(c, "journal.txt"), free)
    untouched = json.dumps({"projects": [{"name": "P", "parts": 0, "tracks": 0, "audio_clips": 0, "stars": [], "synth_tracks": [
        {"name": "Synthé", "sound": "x", "notes": 0, "edited": False}]}], "stem_sets": 0, "shared": []})
    write(os.path.join(c, "etat", "resume.json"), untouched)
    out = run(os.path.join(HERE, "seat-metrics.py"), c, "--mission", "libre")
    check("mission=non" in out and "aucun son entendu" in out and "aucun changement gardé ni fichier partagé" in out,
          "3 screens, no sound, nothing left on the phone: not a success:\n" + out)
    write(os.path.join(c, "sound-3.txt"), "Son : la musique du projet joue en boucle.")
    out = run(os.path.join(HERE, "seat-metrics.py"), c, "--mission", "libre")
    check("mission=partielle" in out and "aucun changement gardé ni fichier partagé" in out and "aucun son" not in out,
          "a sound heard but nothing left on the phone: partial:\n" + out)
    os.remove(os.path.join(c, "etat", "resume.json"))
    out = run(os.path.join(HERE, "seat-metrics.py"), c, "--mission", "libre")
    check("mission=partielle" in out and "état du siège absent" in out, "no state saved: a change cannot be proven, said so:\n" + out)
    write(os.path.join(c, "etat", "resume.json"), untouched.replace('"audio_clips": 0', '"audio_clips": 1'))
    out = run(os.path.join(HERE, "seat-metrics.py"), c, "--mission", "libre")
    check("mission=reussie" in out and "3 écrans différents" in out and "premier son en 2 geste(s)" in out and "1 prise(s)" in out,
          "a sound heard and a take kept: free play succeeded:\n" + out)
    write(os.path.join(c, "etat", "resume.json"), untouched.replace('"shared": []', '"shared": ["perf.m4a"]'))
    out = run(os.path.join(HERE, "seat-metrics.py"), c, "--mission", "libre")
    check("mission=reussie" in out and "partagé : perf.m4a" in out, "a sound heard and a file shared: succeeded too:\n" + out)
    # Review of fusion64: a piano-roll composer writes notes on the main Synthé (not in « tracks », its sound untouched):
    # a trace; so are Live pads recorded.
    write(os.path.join(c, "etat", "resume.json"), untouched.replace('"notes": 0, "edited": false', '"notes": 12, "edited": false'))
    out = run(os.path.join(HERE, "seat-metrics.py"), c, "--mission", "libre")
    check("mission=reussie" in out and "12 note(s) au synthé" in out, "notes written on the main Synthé: a change kept:\n" + out)
    write(os.path.join(c, "etat", "resume.json"), untouched.replace('"synth_tracks":', '"live_pads": 2, "synth_tracks":'))
    out = run(os.path.join(HERE, "seat-metrics.py"), c, "--mission", "libre")
    check("mission=reussie" in out and "2 pad(s) Live enregistré(s)" in out, "Live pads recorded: a change kept:\n" + out)
    os.remove(os.path.join(c, "sound-3.txt"))
    out = run(os.path.join(HERE, "seat-metrics.py"), c, "--mission", "libre")
    check("mission=partielle" in out and "aucun son entendu" in out, "a file shared but no sound heard: partial:\n" + out)
    write(os.path.join(c, "journal.txt"), free.replace("#4 FIN : fin", "#4 CRASH java.lang.IllegalStateException: x\n#4 FIN : plantage"))
    out = run(os.path.join(HERE, "seat-metrics.py"), c, "--mission", "libre")
    check("mission=non" in out, "a crash fails it:\n" + out)
    write(os.path.join(c, "journal.txt"), free)

    # defi: a challenge opened, no star kept: partial (lot F seat e), never « aucun défi joué ».
    write(os.path.join(c, "journal.txt"), JOURNAL_B.replace("#1 > touche 1 1", "#1 > touche 1 1\n#1 DOIGT padlive_challenge_go « Jouer le défi »"))
    write(os.path.join(c, "etat", "resume.json"), json.dumps({"projects": [{"name": "Live", "stars": []}], "shared": []}))
    out = run(os.path.join(HERE, "seat-metrics.py"), c, "--mission", "defi")
    check("mission=partielle" in out and "défi ouvert" in out, "a challenge opened:\n" + out)


def verdict_without_state(d):
    """Round 6 (lecture-recurrents § 7): the seats' etat/ is not committed; seat-metrics re-run on them turned B a, E b and
    F a « reussie » into « non » (the oracles read an empty state). Without etat/, a re-run keeps the verdict of the seat's
    own mesures.json and says why; with no verdict to keep, it says « inconnu », never a « non » that looks measured."""
    for mission, kept in (("simple", "reussie"), ("exports", "reussie"), ("remix-voix", "reussie"), ("tuto-pro", "partielle"),
                          ("libre", "reussie")):
        seat = os.path.join(d, mission)
        write(os.path.join(seat, "start.txt"), f"mission={mission}\n")
        write(os.path.join(seat, "journal.txt"), JOURNAL_B.replace("MODE pro", "MODE simple"))
        write(os.path.join(seat, "mesures.json"), json.dumps({"siege": mission, "mission": mission, "resultat": kept,
                                                               "pourquoi": "lu dans l'état du siège", "mesures": {}}))
        out = run(os.path.join(HERE, "seat-metrics.py"), seat)
        check(f"mission={kept}" in out and "état du siège absent" in out and "lu dans l'état du siège" in out,
              f"{mission}: no etat/, the committed verdict « {kept} » is kept and said so:\n" + out)
        out = run(os.path.join(HERE, "seat-metrics.py"), seat)
        check(f"mission={kept}" in out and out.count("état du siège absent") == 1, f"{mission}: a second re-run keeps it too, the note not doubled:\n" + out)
    # Another mission asked by hand: the committed verdict is not that mission's, nothing to keep.
    out = run(os.path.join(HERE, "seat-metrics.py"), os.path.join(d, "simple"), "--mission", "voix")
    check("mission=inconnu" in out and "état du siège absent" in out, "no state and no verdict of that mission: unknown:\n" + out)
    # No mesures.json and no etat/: unknown, never « non ».
    seat = os.path.join(d, "neuf")
    write(os.path.join(seat, "start.txt"), "mission=exports\n")
    write(os.path.join(seat, "journal.txt"), JOURNAL_B)
    out = run(os.path.join(HERE, "seat-metrics.py"), seat)
    check("mission=inconnu" in out and "état du siège absent" in out, "no state, nothing committed: unknown:\n" + out)
    # libre proven by the journal alone (a sound heard, a file shared, 3 screens, ended by the tester): it stands.
    write(os.path.join(seat, "start.txt"), "mission=libre\n")
    write(os.path.join(seat, "journal.txt"), JOURNAL_B.replace("#2 FIN : fin", "#2 > touche 2 2\n#2 PARTAGE boucle.m4a\n"
                                                               "#3 ROUTE mixer/tab_Mix | MODE pro | EMPREINTE 3333 | project=p-2 no tuto\n#3 > touche 3 3\n"
                                                               "#4 ROUTE padlive | MODE pro | EMPREINTE 4444 | project=p-2 no tuto\n#4 FIN : fin"))
    write(os.path.join(seat, "sound-2.txt"), "Son : la musique du projet joue en boucle.")
    out = run(os.path.join(HERE, "seat-metrics.py"), seat)
    check("mission=reussie" in out and "partagé : boucle.m4a" in out and "prouvé sans l'état" in out, "a success the journal proves stands:\n" + out)
    # padlive reads the journal only: computed as before, state or not.
    os.remove(os.path.join(seat, "sound-2.txt"))
    write(os.path.join(seat, "start.txt"), "mission=padlive\n")
    out = run(os.path.join(HERE, "seat-metrics.py"), seat)
    check("mission=non" in out and "aucun son" in out, "padlive needs no state:\n" + out)
    # With etat/ there, the oracle reads it (a downgrade read in the state is the state's, not silent).
    seat = os.path.join(d, "simple")
    write(os.path.join(seat, "etat", "resume.json"), json.dumps({"projects": [], "shared": [], "prefs": {"simpleMode": False}}))
    out = run(os.path.join(HERE, "seat-metrics.py"), seat)
    check("mission=non" in out and "état du siège absent" not in out, "the state there is read:\n" + out)


def promises_of_one_seat(d):
    """Round 6 (lecture-recurrents § 7): each seat had its own promise ids (t6-Aa-1…), each checked by one seat, and the
    dashboard said « promesses tenues 0/0 ». The template v2 lines (« promesse: id=… | tenue: oui|non|pas vue ») are
    counted: kept / decided, and the ones not seen; an older line without id still counts; a seat's later report (its
    « -suite ») that decides a promise first « pas vue » replaces the « pas vue »."""
    tour = os.path.join(d, "tour-9")
    write(os.path.join(tour, "lotA", "a", "rapport.md"),
          "siege: a | profil: p | lang: fr | device: phone | font: 100 | mode: simple\n"
          "mission: libre | buts: -\n"
          "promesse: id=t9-Aa-1 | texte: Le pad joue | ecran: 3 | tenue: oui | pourquoi: il joue\n"
          "promesse: id=t9-Aa-2 | texte: La partie s'affiche | ecran: 4 | tenue: non | pourquoi: écran vide\n"
          "promesse: id=t9-Aa-3 | texte: Le tuto va au Bravo | ecran: 9 | tenue: pas vue | pourquoi: budget épuisé\n")
    write(os.path.join(tour, "lotA", "a-suite", "rapport.md"),
          "siege: a | profil: p | lang: fr | device: phone | font: 100 | mode: simple\n"
          "promesse: id=t9-Aa-3 | texte: Le tuto va au Bravo | ecran: 200 | tenue: oui | pourquoi: Bravo atteint\n")
    write(os.path.join(tour, "lotA", "b", "rapport.md"),
          "siege: b | profil: p | lang: de | device: phone | font: 100 | mode: pro\n"
          "promesse: id=t9-Ab-1 | texte: Export | ecran: 5 | tenue: oui | pourquoi: fichier là\n"
          "promesse: id=t9-Ab-2 | texte: Swing | ecran: 6 | tenue: pas vue | pourquoi: pas atteint\n"
          "promesse: Le son part au premier toucher | ecran: 2 | tenue: oui\n")
    base = os.path.join(d, "base.tsv")
    write(base, "cle\tetat\tvu\tnote\n")
    verdicts = os.path.join(d, "verdicts.tsv")
    write(verdicts, "tour\titem\tcle\tverdict\tpreuve_appli\tgarde_banc\ttelephone\tcommit\n")
    board = run(os.path.join(HERE, "tableau-de-bord.py"), tour, "--base", base, "--verdicts", verdicts)
    row = next((l for l in board.splitlines() if l.startswith("| D |")), "")
    check("4 oui, 1 non, 1 pas vue" in row, "D counts every promise line, one seat each (oui / non / pas vue):\n" + board)
    curve = next((l for l in board.splitlines() if l.startswith("| tour-9 |")), "")
    check("| 4/5 |" in curve and "0/0" not in curve, "the curve's promises kept: 4 of the 5 decided, never « 0/0 »:\n" + board)


if __name__ == "__main__":
    main()
