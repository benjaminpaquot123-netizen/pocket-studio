# TRI-TOUR-17 : trier la navigation, préparer les réparations

Rôle : LECTEUR-TRIEUR. Ni correction de l'appli, ni siège. Branche `eq/tri-tour-17`, partie de l'intégration `ccr-80af1a1b-mn0wec`. Durée prévue 90 min, prix prévu 12 $. Code testé par les sièges : `3cae7f63c` (v37.7).

## Lire (par tranches, en appels groupés)
- D'abord : `git fetch --depth=200 origin eq/tour-17-libre eq/tri-v26 eq/rep-textes-0`.
- Rapport : `git show 9522b9c58:docs/audits/ultra/sieges/tour-17/RAPPORT.md` (§ 1 : N1 à N38 ; puis textes faux, incidents du banc). Preuves : même commit, dossiers `lotG` à `lotJ` (textes ; les captures sont perdues).
- Déjà connus : `docs/audits/ultra/PLAN-REPARATIONS.md` § 3, § 5 et § 12 (183 défauts ouverts et leur lot) ; `docs/audits/ultra/tri-tour16/TRI.md` ; `git show be563d8ee:docs/audits/ultra/tri-v25/BASE.md`.
- Choix voulus : `docs/DECISIONS.md` et `docs/DESIGN.md`, par recherche seulement. Où est le code : `docs/CARTE-CODE.md`.

## Faire, dans l'ordre
1. Une ligne par problème du rapport, N1 à N38, textes faux compris, aucun oublié. Verdict : neuf, déjà connu (identifiant et lot), voulu (décision citée), banc (prouvé par un test sans banc), ou doute (ce qui manque pour trancher). Un problème qui mélange plusieurs causes (N6, N7, N11, N12) se découpe par cause.
2. Pour chaque neuf : identifiant `T17-01`…, gravité relue (bloquant, grave, gêne, détail), phrase d'acceptation vue de l'utilisateur, fichier:ligne sur la tête de l'intégration, tests anciens qui disent le contraire. Le code d'aujourd'hui fait foi : un défaut déjà réparé est « déjà fait », preuve à l'appui.
3. D'abord les graves annoncés : N1 (prise jetée), N2 (arrêter efface ce qui est joué), N3 (recommencer le tuto), N4 (accent et glissé de la 303), N5 (défi 1 au pouce), et N21 (chanson remplacée). Pour ceux qui restent bloquants ou graves : un test rouge ciblé, commité « rouge: … », prouvé rouge pour la bonne raison, puis annulé par `git revert` (la branche finit verte ; la fiche du lot cite le sha à reprendre). 15 min au plus par test ; au-delà : « rouge à écrire par le lot ».
4. N6, N7, N15 et N17 (retour) : proposer UNE règle simple du bouton ← et du retour du téléphone pour toute l'appli, avec la liste des écrans qui ne la suivent pas. Dire quelles décisions ou tests anciens elle remplace.
5. Répartir dans les lots :
   - lots pas encore ouverts : ajouter le défaut dans la fiche `docs/lots/REP-….md`, d'abord APPROOT, BARRES, ACCUEIL, avec ses fichiers et ses tests ; 15 défauts au plus par fiche, sinon un second lot ;
   - lots déjà ouverts ou de la vague 1 (PLANCHE, BANC-SIEGES, GUIDE, MIX, RVM, PARTAGE, COUPE, TUTO-1, ROBOT, PADLIVE) : ne pas toucher à leur fiche ; écrire une fiche neuve `docs/lots/REP-T17-….md` du même modèle (40 lignes au plus), « Après » le lot qui tient le fichier. Un grave a sa fiche en premier.
   - un fichier = un seul lot à la fois ; chaque fichier cité existe ; l'accord fiches/plan se vérifie avec `python3 docs/audits/ultra/prep-reparations/verifie-fiches.py`, à relancer après l'étape 6. Seule faute admise : un fichier partagé (`AppRoot.kt`, `RhythmViewModel.kt`…) tenu par deux lots de vagues différentes, à citer dans TRI.md. Branches déjà ouvertes : `scripts/bench/lots-ouverts.sh rep`.
   - textes neufs d'un lot T17 : écrire aussi `docs/lots/REP-T17-TEXTES-0.md` (modèle REP-TEXTES-0, de `eq/rep-textes-0`) qui déclare les zones `rep_t17_…` ; les lots T17 viennent après elle.
6. Mettre à jour `PLAN-REPARATIONS.md` : tableau des lots, paquets, compteur des défauts ouverts, ordre d'ouverture avec les graves du tour 17 devant les vagues 2 et 3.

## Rendre
`docs/audits/ultra/tri-tour17/TRI.md` : en haut, un résumé de 10 lignes (combien de neufs par gravité, combien de déjà connus, la règle du retour, ce qui reste en doute), puis le tableau. Copier aussi `RAPPORT.md` du tour dans `docs/audits/ultra/sieges/tour-17/` ; pas les 7 000 autres fichiers : écrire dans TRI.md qu'ils restent sur `eq/tour-17-libre`.
Relecture neuve par un sous-agent : 10 lignes au hasard contrôlées contre le code et les preuves, chaque grave contrôlé ; corriger ; dernier commit `docs/audits/ultra/tri-tour17/RELECTURE.md`, « relu : <sha> », « Verdict : 0 bloquant, 0 grave ».

## Fichiers permis
Ceux nommés ci-dessus sous `docs/` ; tests neufs `app/src/test/java/com/pocketstudio/app/human/T17*Test.kt` (annulés à la fin). Interdits : le code de l'appli et du banc, `EN-COURS.md`, `PROGRESS.md`, `DECISIONS.md` (décisions dans `docs/decisions/tri-tour-17.md`), `CLAUDE.md`.
Compilation : `scripts/bench/gradle-file.sh`, tests ciblés seulement. Option recommandée prise à chaque choix, jamais de question à Benjamin.

**Un seul message au chef**, à la fin : « fini <sha> » et trois lignes (neufs par gravité ; déjà connus, voulus, banc ; fiches changées ou neuves), ou « bloqué : … ».
