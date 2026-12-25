# BANC-COMPO : note du correcteur (2026-12-03)

Base : origin/ccr-80af1a1b-mn0wec. Source : tri `eq/tri-compo` (docs/lots/TRI-COMPO.md § 2, B1–B7).
Fichiers permis : scripts/bench/** (sauf exclus) et cette note. Aucun des sept défauts n'a sa cause là :
rien n'est modifié dans scripts/bench/, donc pas de commit rouge/vert ni de cas neuf dans selftest.sh.

| Défaut | État | Fichier de la cause | Preuve / pourquoi |
|---|---|---|---|
| B1 real-projects.sh joue 60 s | bloqué | app/src/test/java/com/pocketstudio/app/bench/RealProjectsTest.kt:124 (`val seconds = 60`), et scripts/real-projects.sh (commentaires l.3, 68) | La durée est codée dans le test (app/, interdit) ; le script est sous scripts/, pas scripts/bench/ (hors liste). |
| B2 TOOLS exige un chemin absolu | bloqué (reproduit par lecture) | scripts/real-projects.sh:71 | `-Preal.live="$TOOLS/ps_live"` passé à Gradle après `cd "$ROOT"` sans normaliser TOOLS. Correctif d'une ligne : `TOOLS="$(cd "$TOOLS" && pwd)"` après l.38. Fichier hors liste (scripts/, pas scripts/bench/). |
| B3 human-replay.sh refuse PS_SKIP_SELFTEST | bloqué (reproduit par lecture) | scripts/human-replay.sh:17 et scripts/human-tester.sh:32-36 | Le rejeu pose `PS_SKIP_SELFTEST=rejeu` ; human-tester.sh refuse toute valeur (banc fiable 1.2) et sort en 3 → « pas de verdict ». Correctif : ne plus poser la variable (le rejeu exige alors un selftest.ok du dossier rejeu, ou tampon.sh hérite celui du siège source). Deux fichiers hors liste. |
| B4 rejeu diverge au geste 36 (acid au hasard) | bloqué | app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:9659 (`SoundLibrary.randomAcid`) et le banc app/src/test/java/com/pocketstudio/app/human/HumanTester.kt | Le tirage du son acid n'a pas de graine fixée par le banc ; la graine se règle dans l'appli ou dans HumanTester (app/, interdit). Le rejeu double ne peut pas non plus partir (B3). |
| B5 export du banc = son fixe 277 Hz | bloqué | app/src/test/java/com/pocketstudio/app/human/BenchEngine.kt | L'export du siège passe par le moteur factice Robolectric du banc (app/src/test, interdit). Rendre le vrai morceau = brancher ps_render dans BenchEngine. |
| B6 projet pas sous etat/, copie sans ses sons | bloqué | app/src/test/java/com/pocketstudio/app/human/SeatState.kt:18-24 et HumanTester.kt:716 | Le projet vit dans app.filesDir (dossier Robolectric temporaire) ; SeatState ne copie que project.json, pas samples/ (13 sons absents au tour 13 pro). Correctif dans SeatState.kt (app/, interdit). |
| B7 m4a du banc illisible | bloqué | app/src/test/java/com/pocketstudio/app/human/HumanTester.kt:644 (codec AAC « shadow » qui recopie le son) | Le m4a est fabriqué par l'encodeur simulé Robolectric (pas d'AAC réel, ≈1 Ko) ; scripts/bench/m4a_check.py ne le produit pas, il le lit. Correctif côté app/src/test (interdit). |

Pour le chef : B2 et B3 sont des correctifs d'une ligne dans scripts/real-projects.sh et scripts/human-replay.sh
(+ human-tester.sh) : rouvrir un lot avec ces fichiers dans la liste. B1, B4–B7 demandent un lot dans app/src/test
(BenchEngine.kt, SeatState.kt, HumanTester.kt, RealProjectsTest.kt) et, pour B4, la graine du tirage acid.

## BANC-COMPO-2 : note du correcteur (2026-12-03, branche eq/banc-compo)

Chaque défaut : commit « rouge: » (cas qui échoue) puis « vert: ». B4 et B7 hors du lot (RhythmViewModel avec S-g21,
HumanTester.kt tenu par STABLE-2).

| Défaut | État | Correctif | Preuve |
|---|---|---|---|
| B1 le banc joue 60 s | fait (test ciblé) | RealProjectsTest.kt : `liveSeconds(songSeconds)` = durée du morceau arrondie au-dessus, au moins 1 s | `theLivePlayCoversTheWholeSong` (150,4 s → 151, 239,99 → 240). La passe réelle n'a pas tourné ici : ps_live/ps_render ne se compilent pas dans ce conteneur (engine/third_party/open303.cmake : « Open303 generateMipMap patch no longer applies », fichier Open303 absent ; engine/ interdit). À constater au prochain « Nightly real use ». |
| B2 TOOLS relatif refusé | fait | scripts/real-projects.sh : `TOOLS="$(cd "$TOOLS" && pwd)"` | Cas B2 de `scripts/bench/selftest.sh --cas` (gradlew factice, TOOLS=../outils → chemins absolus). |
| B3 le rejeu refuse PS_SKIP_SELFTEST | fait | human-replay.sh ne pose plus la variable ; human-tester.sh reconnaît un dossier de rejeu (start.txt `rejeu=`, tous du même lot) et vérifie le tampon du lot rejoué (tampon.sh verifie) | Cas B3 de `--cas` : le rejeu imprime « reproduit » ; un dossier sans tampon qui n'est pas un rejeu reste refusé ; PS_SKIP_SELFTEST reste refusé. |
| B5 export = son d'essai 277 Hz | fait (avec ps_render) | BenchEngine.kt : avec -Pbench.render, les commandes et les sons des moteurs privés sont enregistrés (RecordingSink) et l'export est `ps_render --as-app` du morceau ; ps_render demandé mais absent = refus (IoError), jamais un son d'essai à la place | BenchEngineRenderTest (rendu par le moteur, commandes + sons + format ; renderer absent = refus sans fichier). Sans -Pbench.render, le son d'essai reste pour les tests unitaires de la CI (pas de ps_render dans ces jobs) et le banc le dit une fois : « banc : export factice (son d'essai, pas le morceau) ». Pour un tour de testeurs qui écoute ses exports : lancer avec -Pbench.render (le fil de human-tester.sh/HumanTester n'est pas dans ce lot). |
| B6 copie d'état sans ses sons | fait | SeatState.kt : samples/ du projet copié avec project.json | SeatStateSamplesTest (pad et prise en sous-dossier, mêmes octets). |

Relecture neuve (sous-agent, diff 56680f20..a03d3f40) : 1 grave, 4 mineurs, tous traités (rouge 4313de65 puis vert a03d3f40).
- Grave : un siège fait main nommant un siège tamponné (autres options, ou `rejeu.puis`) démarrait sur le tampon du lot
  rejoué. human-tester.sh exige désormais un start.txt identique à la source (lignes `rejeu`/`rejeu.n` à part) et sans
  `rejeu.puis` ; deux cas ajoutés à `selftest.sh --cas`.
- Mineurs : dossier temporaire du rendu effacé à la fin de la JVM ; un son absent du rendu est dit ; ps_live joue
  l'amorce (1,15 s) en plus du morceau ; `--cas` nettoie son dossier jouet même en échec ; les cas des scripts de
  lancement sautés dans la copie jouet du portail (test_ultra_bench).
- Constat final : selftest.sh complet vert (382 verts, 0 rouge), tests ciblés verts, shards selftest et policy OK.
