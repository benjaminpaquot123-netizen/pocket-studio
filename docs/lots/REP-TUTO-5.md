# REP-TUTO-5 : le tuto : les finitions du panneau

Rôle : CORRECTEUR. Vague 5. Branche `eq/rep-tuto-5`, partie de l'intégration `ccr-80af1a1b-mn0wec` du moment. Durée prévue 85 min, prix prévu 10 $.
N'ouvre qu'une fois REP-TUTO-4 entré dans l'intégration (le tuto : un lot à la fois). Règles : `CLAUDE.md`, puis `docs/audits/ultra/EN-COURS.md`. Préfixes : A/ = `app/src/main/java/com/pocketstudio/app/`, T/ = `app/src/test/java/com/pocketstudio/app/`, B/ et BT/ = `app/src/{benTest,test}/java/com/pocketstudio/bentest/`, PM/ et TM/ = `project-model/src/{main,test}/kotlin/com/pocketstudio/model/`, RS/ = `project-model/src/main/resources/`, I/ = RS/i18n/, U/ = `ui-components/src/main/java/com/pocketstudio/ui/`, C/ = `engine/src/main/cpp/core/`.

## Défauts, dans l'ordre (« doute » = rejouer d'abord : vert d'emblée = « déjà fait », avec le test en preuve)
1. **T12-15** (détail) Le bouton de la grille porte le même nom que la consigne (« Copier sur les mesures suivantes », vu en ja). Où : A/tuto/TutoPanel.kt vers 475 (`tuto_grid_copy`, « Copier ») contre 767-790 (`needLabel`). Tests anciens : T11N6OneCopyButtonTest, RhythmHeadTutoTest.
2. **T12-63** (détail, doute) En zh-CN à 100 %, le premier caractère de la consigne est entier. Où : Rien ne le prouve : T/tuto/L29TutoPanelWholeTest joue fr et de, T/tuto/T11Fin2ConsignesFitTest mesure la hauteur seule. Tests anciens : L29TutoPanelWholeTest.
3. **TUTOA-38** (détail, doute) Quand je regarde la barre du tuto, toutes ses étiquettes ont la même taille (néerlandais, 130 %). Où : A/tuto/TutoPanel.kt:1100-1126 : « Hoofdstukken » rétrécit seul pour tenir dans 78 dp ; A/ui/ThumbBar.kt:168-171 : chaque mot rétrécit seul, jusqu'à la moitié. Écrit exprès (jamais coupé) : à trancher, taille égale ou mot entier.
4. **TUTOA-59** (détail, doute) Quand la partie dure 4 mesures, le compteur du tuto compte sur 4. Où : A/tuto/TutoPanel.kt:460 et A/rhythm/RhythmScreen.kt:949 : le compteur suit la longueur du motif, pas celle dite par l'étape. Tour6TutoBuildBarsTest et Morceau7BuildUpLengthTest gardent les montées, pas ce cas (deep house, espagnol). Tests anciens : Tour9L15GridLineTest.
5. **TUTOA-55** (détail, doute) Quand je touche « Je le fais », l'écran suivant s'affiche tout de suite, et TalkBack dit ce que l'anneau montre. Où : A/tuto/TutoPanel.kt:2571-2583 : l'anneau n'a pas de texte pour TalkBack ; lenteur non mesurable en lecture (TRI-BASE.tsv:791-792).
6. **TUTOB-39** (détail, doute) Quand j'ouvre la feuille de tonalité (coréen, petite hauteur), je vois « Revenir au tuto » en entier. Où : A/tuto/TutoPanel.kt:2520-2540 : bouton en dernier d'une feuille qui défile ; aucun test ne vérifie qu'il est visible sans défiler. Tests anciens : Tour9L14TutoPanelTest.

Détail de chaque ligne : `docs/audits/ultra/prep-reparations/R1-tuto.md`, `R2-tuto-details.md` (chercher l'identifiant).

## Fichiers permis
`app/src/main/java/com/pocketstudio/app/tuto/{TutoController,TutoPanel}.kt` ; `app/src/main/java/com/pocketstudio/app/ui/ThumbBar.kt` ; `app/src/main/java/com/pocketstudio/app/learn/Spotlight.kt` ; `project-model/src/main/resources/tutos/deep_house.json` ; `app/src/test/java/com/pocketstudio/app/tuto/{T11N6OneCopyButtonTest,L29TutoPanelWholeTest,Tour9L15GridLineTest,Tour9L14TutoPanelTest}.kt` ; `app/src/test/java/com/pocketstudio/app/rhythm/RhythmHeadTutoTest.kt`
Neufs : tests `RepTuto5*Test.kt` ; textes `project-model/src/main/resources/i18n/*/tuto_rep5.json` (14 langues) ; notes `docs/decisions/rep-tuto-5.md`.
## Interdits
Tout autre fichier, d'abord `AppRoot.kt`, `AppSpaces.kt`, `TopBar.kt`, `Spaces.kt`, `RhythmViewModel.kt`, `I18n.kt`, `scripts/ci/shards.py`. Pas de PR, rien sur l'intégration ni `main`, `git add` par chemin, aucun audio ni chanson, aucun test sauté.

## Travail et tests de fin
Par défaut : commit « rouge: <sujet> », puis « vert: <même sujet> ». État écrit « tenté », jamais « corrigé ». Les détails passent après tout le reste ; au message « rends la main », finir le défaut en cours et dire ce qui reste.
Textes neufs : dans `tuto_rep5.json` seulement (zone déjà déclarée). Clé devenue orpheline dans un json d'un autre lot : lancer `python3 scripts/i18n/purge-orphans.py` pour prouver I18nCatalogTest vert, annuler le changement de ce json, citer la clé dans le « fini ». Captures : les regarder, ne pas les commiter (REP-CAPTURES le fait).
Fin : `scripts/bench/gradle-file.sh :app:testDebugUnitTest` avec `--tests` pour `RepTuto5*` et : T11N6OneCopyButtonTest, RhythmHeadTutoTest, L29TutoPanelWholeTest, Tour9L15GridLineTest, Tour9L14TutoPanelTest ; `scripts/bench/gradle-file.sh :project-model:test` ; `scripts/bench/garde-transverse.sh` en entier ; `scripts/bench/tuto-sweep.sh` (0 chapitre bloqué, 0 grave neuf) ; relecture neuve par un sous-agent ; `scripts/bench/pre-vol.sh`.

**Demander au chef.** Un fichier hors de ta liste, un doute sur la phrase d'acceptation, un conflit avec un autre lot, un test qui casse hors de ta zone : une ligne au chef (`send_message`), puis tu continues le reste de ta fiche en attendant sa réponse. Jamais de question à Benjamin, jamais de décision hors de ta fiche.
**Travailler en silence.** Aucun récit, aucun résumé, aucun texte pour Benjamin dans ta discussion. Tu n'écris qu'au chef, une ligne, à trois moments : « prêt », « demande / bloqué », « fini ». Sorties de commandes filtrées (`tail`, `grep`). (Aujourd'hui, `CLAUDE.md` : pas de « prêt ».)
**Regrouper ses lectures.** Chaque appel repaie toute ta mémoire. Liste d'abord ce qu'il te faut voir, puis demande tout en un seul appel (plusieurs tranches de fichiers, plusieurs recherches) ; un appel pour une seule lecture seulement quand rien d'autre n'est à lire. Toujours par tranches de lignes ou par recherche : jamais en entier un fichier de plus de 2 000 lignes.
