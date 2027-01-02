# Tour 16 : vague de 12 tutos joués par l'IA

Demande de Benjamin (2026-12-11) : « Lance juste une vague de 12 tuto par ia stp ».

Rôle : BANC + coordinateur de sièges (ni tri ni correction). Branche `eq/tour-16-tutos` (depuis 67ac4ba1b) ; code testé : `67ac4ba1b` (tête de l'intégration, figée pour toute la vague) ; dossier `docs/audits/ultra/sieges/tour-16/`.
Outils : `scripts/bench/selftest.sh` (vert avant tout siège), `scripts/bench/fabrique-sieges.py` (depuis `tour-16/sieges-proposes.tsv`), `seat-metrics.py`, `sortie-de-siege.py`, `tuto-sweep.sh` (robot, avant les sièges). Modèle de rapport : tour 15 (`git show origin/eq/tour-15-a:docs/audits/ultra/sieges/tour-15/moitie-a/RAPPORT.md`).
Déroulé :
1. selftest vert, puis `tuto-sweep.sh` sur le code testé (chapitres bloqués notés en tête du rapport).
2. `sieges-proposes.tsv` puis fabrique ; chaque siège = un sous-agent neuf, human-act seulement, 250 gestes ; lots de 3 sièges (G à J), un lot à la fois ; flock pour les compilations.
3. 12 sièges, missions tuto-facile (6) et tuto-pro (6), un style de tuto différent par siège autant que l'appli en propose :
   - G a fr 0 Simple tuto-facile « 14 ans, n'a jamais fait de musique » ; G b es 1 Simple tuto-facile ; G c en 1 Simple police 130 tuto-facile
   - H a de 2 Simple tuto-facile ; H b ja 2 Pro tuto-facile ; H c ar 0 Simple tuto-facile « 60 ans »
   - I a pt-BR 2 Pro tablette tuto-pro ; I b it 3 Pro tuto-pro ; I c ko 3 Pro tuto-pro
   - J a fr 4 Pro tuto-pro « producteur pressé » ; J b hi 3 Pro tuto-pro ; J c en 4 Pro tuto-pro
4. Rapport `tour-16/RAPPORT.md` : synthèse (siège, langue, niveau, mode, tuto, buts chap1/chap3/bravo), totaux, puis par siège : buts, promesses, hésitations, défauts (bloquant / grave / contourne-N / finition) avec phrase d'acceptation et « déjà connu » ou « neuf », textes faux, incidents banc ; section en tête : chapitres où des sièges bloquent.
5. Commit par chemin à chaque lot de sièges fini, push sur `eq/tour-16-tutos` seulement.
Interdits : aucun fichier de l'appli ni du banc modifié (dossier tour-16 et cette fiche seulement) ; rien sur l'intégration ni main ; pas de PR ; aucun audio, chanson ou projet de Benjamin dans git ; `git add` par chemin.
Silence total : aucun message à Benjamin, aucune question ; seul message permis : « fini <sha> » ou « bloqué : … » au chef ; en cas de doute, option recommandée.
