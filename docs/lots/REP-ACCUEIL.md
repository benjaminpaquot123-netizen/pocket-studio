# REP-ACCUEIL : l'accueil et la bienvenue

Rôle : CORRECTEUR. Vague 3. Branche `eq/rep-accueil`, partie de l'intégration `ccr-80af1a1b-mn0wec` du moment. Durée prévue 80 min, prix prévu 9 $.
Attend le tri du tour 17 : le chef y ajoute d'abord les défauts de navigation neufs, avec leurs fichiers. Règles : `CLAUDE.md`, puis `docs/audits/ultra/EN-COURS.md`. Préfixes : A/ = `app/src/main/java/com/pocketstudio/app/`, T/ = `app/src/test/java/com/pocketstudio/app/`, B/ et BT/ = `app/src/{benTest,test}/java/com/pocketstudio/bentest/`, PM/ et TM/ = `project-model/src/{main,test}/kotlin/com/pocketstudio/model/`, RS/ = `project-model/src/main/resources/`, I/ = RS/i18n/, U/ = `ui-components/src/main/java/com/pocketstudio/ui/`, C/ = `engine/src/main/cpp/core/`.

## Défauts, dans l'ordre (« doute » = rejouer d'abord : vert d'emblée = « déjà fait », avec le test en preuve)
1. **T12-85** (gêne) Sur l'accueil en turc, 130 %, la carte Pad Live se lit en entier et se touche une fois amenée à l'écran. Où : A/onboarding/LaunchChoice.kt:598-599, même limite de 3 lignes (Défis aussi, l.529-530). La carte est touchable : page défilante l.349, « ↓ N de plus ». Même correction que SEA-73. Tests anciens : Accueil1HomeLayoutTest.
2. **SEA-73** (détail) Sur l'accueil, la phrase de la carte Remix se lit en entier (360 dp, 130 %, toutes langues). Où : A/onboarding/LaunchChoice.kt:626-627 : `maxLines = 3` et points de suspension ; à 130 % la colonne (~184 dp) demande 4 lignes (calcul, pas mesuré). Accueil1HomeLayoutTest ne lit ni Remix, ni Pad Live, ni Défis. Tests anciens : Accueil1HomeLayoutTest.
3. **DIALOG-106** (détail) Accueil, français, 1er lancement : les phrases « dans ta poche » et « chanson du téléphone » se comprennent sans image ni sous-entendu. Où : A/onboarding/Welcome.kt:196 et vers 228.
4. **SEA-84** (détail) Accueil, toutes langues : la phrase qui renvoie à l'aide nomme un bouton visible sur cet écran, ou dit « dans l'appli, ⋮ › Aide ». Où : A/onboarding/Welcome.kt:252 dit « ⋮ › Aide » ; pas de ⋮ sur l'accueil.
5. **T12-16** (détail, doute) Sur petit téléphone en ko, « J'apprends » se voit sans dérouler en ouvrant « Nouveau morceau ». Où : Ce n'est pas le choix du tuto : A/projects/NewProjectPage.kt:137-160 met les styles, « Fais-moi un morceau » et le nom avant « J'apprends » (ordre voulu, SEA-77). Revu au tour 16 (Ic, ar). Tests anciens : Tour7Guide2LookTest.

Détail de chaque ligne : `docs/audits/ultra/prep-reparations/R1-tuto.md`, `R4-coquille.md`, `R6-live-remix-moteur.md` (chercher l'identifiant).

## Fichiers permis
`app/src/main/java/com/pocketstudio/app/onboarding/{LaunchChoice,Welcome}.kt` ; `app/src/main/java/com/pocketstudio/app/projects/NewProjectPage.kt` ; `project-model/src/main/resources/i18n/*/{brand,extract,textes}.json` ; `app/src/test/java/com/pocketstudio/app/onboarding/Accueil1HomeLayoutTest.kt` ; `app/src/test/java/com/pocketstudio/app/guide/Tour7Guide2LookTest.kt`
Neufs : tests `RepAccueil*Test.kt` ; textes `project-model/src/main/resources/i18n/*/rep_accueil.json` (14 langues) ; notes `docs/decisions/rep-accueil.md`.
## Interdits
Tout autre fichier, d'abord `AppRoot.kt`, `AppSpaces.kt`, `TopBar.kt`, `Spaces.kt`, `RhythmViewModel.kt`, `I18n.kt`, `scripts/ci/shards.py`. Pas de PR, rien sur l'intégration ni `main`, `git add` par chemin, aucun audio ni chanson, aucun test sauté.

## Travail et tests de fin
Par défaut : commit « rouge: <sujet> », puis « vert: <même sujet> ». État écrit « tenté », jamais « corrigé ». Les détails passent après tout le reste ; au message « rends la main », finir le défaut en cours et dire ce qui reste.
Textes neufs : dans `rep_accueil.json` seulement (zone déjà déclarée). Clé devenue orpheline dans un json d'un autre lot : lancer `python3 scripts/i18n/purge-orphans.py` pour prouver I18nCatalogTest vert, annuler le changement de ce json, citer la clé dans le « fini ». Captures : les regarder, ne pas les commiter (REP-CAPTURES le fait).
Fin : `scripts/bench/gradle-file.sh :app:testDebugUnitTest` avec `--tests` pour `RepAccueil*` et : Accueil1HomeLayoutTest, Tour7Guide2LookTest ; `scripts/bench/gradle-file.sh :project-model:test` ; `scripts/bench/garde-transverse.sh` en entier ; relecture neuve par un sous-agent ; `scripts/bench/pre-vol.sh`.

**Demander au chef.** Un fichier hors de ta liste, un doute sur la phrase d'acceptation, un conflit avec un autre lot, un test qui casse hors de ta zone : une ligne au chef (`send_message`), puis tu continues le reste de ta fiche en attendant sa réponse. Jamais de question à Benjamin, jamais de décision hors de ta fiche.
**Travailler en silence.** Aucun récit, aucun résumé, aucun texte pour Benjamin dans ta discussion. Tu n'écris qu'au chef, une ligne, à trois moments : « prêt », « demande / bloqué », « fini ». Sorties de commandes filtrées (`tail`, `grep`). (Aujourd'hui, `CLAUDE.md` : pas de « prêt ».)
**Regrouper ses lectures.** Chaque appel repaie toute ta mémoire. Liste d'abord ce qu'il te faut voir, puis demande tout en un seul appel (plusieurs tranches de fichiers, plusieurs recherches) ; un appel pour une seule lecture seulement quand rien d'autre n'est à lire. Toujours par tranches de lignes ou par recherche : jamais en entier un fichier de plus de 2 000 lignes.
