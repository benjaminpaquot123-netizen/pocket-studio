# Tour 17 : vague de 12 testeurs IA en action libre (navigation)

Demande de Benjamin (2026-12-21) : « Lance des testeurs ia qui vont uniquement être en libre action et essayer plein de choses. Voir si la navigation tiens la route et intuitif etc. Fait en un lot de 12 et corrige. »

Rôle : BANC + coordinateur de sièges (ni tri ni correction). Branche `eq/tour-17-libre` (depuis 3cae7f63c) ; code testé : `3cae7f63c` (BenStudio Test v37.7, figé pour toute la vague) ; dossier `docs/audits/ultra/sieges/tour-17/`.
Outils : `scripts/bench/selftest.sh` (vert avant tout siège), `scripts/bench/fabrique-sieges.py` (depuis `tour-17/sieges-proposes.tsv`), `seat-metrics.py`, `sortie-de-siege.py`. Modèle : tour 16 (`docs/lots/TOUR-16-TUTOS.md`, `git show origin/eq/tour-16-tutos:docs/audits/ultra/sieges/tour-16/RAPPORT.md`).
Déroulé :
1. selftest vert.
2. `sieges-proposes.tsv` puis fabrique ; chaque siège = un sous-agent neuf, human-act seulement, 150 gestes (règle T6) ; lots de 3 sièges (G à J), un lot à la fois ; flock pour les compilations.
3. 12 sièges, tous mission `libre` (niveau X, dérogation voulue par Benjamin à la règle des niveaux) ; consigne commune : explorer toute l'appli sans but imposé (accueil, Mes morceaux, atelier, Remix, Pad Live, synthé, exports, réglages, tutos, retours arrière, menus, gestes longs), noter chaque fois qu'on ne sait pas où aller, qu'on se perd, qu'un bouton ne dit pas ce qu'il fait, qu'un retour arrière surprend ou qu'un écran est en cul-de-sac. Profils variés :
   - G a fr Simple « 14 ans, jamais fait de musique » ; G b en Pro « producteur pressé » ; G c es Simple police 130
   - H a de Pro tablette ; H b fr Simple « 60 ans, peu à l'aise » ; H c ja Pro
   - I a pt-BR Simple « tape partout vite » ; I b it Pro « veut remixer 2 chansons » ; I c fr Pro « teste le bouton Retour sur chaque écran »
   - J a ar Simple ; J b ko Pro « cherche les réglages cachés » ; J c fr Simple « rotation et petit écran 360×780 »
4. Rapport `tour-17/RAPPORT.md` : synthèse (siège, langue, mode, profil, buts son/trace/partage), totaux, une section « Navigation » en tête (écrans où l'on se perd, culs-de-sac, retours arrière qui surprennent, boutons ambigus, classés par nombre de sièges touchés), puis par siège : défauts (bloquant / grave / contourne-N / finition) avec phrase d'acceptation et « déjà connu » ou « neuf », textes faux, incidents banc.
5. Commit par chemin à chaque lot de sièges fini, push sur `eq/tour-17-libre` seulement.
Interdits : aucun fichier de l'appli ni du banc modifié (dossier tour-17 et cette fiche seulement) ; rien sur l'intégration ni main ; pas de PR ; aucun audio, chanson ou projet de Benjamin dans git ; `git add` par chemin.
Silence total : aucun message à Benjamin, aucune question ; seul message permis : « fini <sha> » ou « bloqué : … » au chef (session_01NqonxZBBysqqWBbnsC2VTP) par send_message ; en cas de doute, option recommandée.
