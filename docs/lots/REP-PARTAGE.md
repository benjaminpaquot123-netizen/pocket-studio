# REP-PARTAGE : la feuille Partager, le bilan d'export, Mes exports

Rôle : CORRECTEUR. Vague 1. Branche `eq/rep-partage`, partie de l'intégration `ccr-80af1a1b-mn0wec` du moment. Durée prévue 110 min, prix prévu 11 $.
N'attend ni le tour 17 ni un autre lot, sauf REP-TEXTES-0. Règles : `CLAUDE.md`, puis `docs/audits/ultra/EN-COURS.md`. Préfixes : A/ = `app/src/main/java/com/pocketstudio/app/`, T/ = `app/src/test/java/com/pocketstudio/app/`, B/ et BT/ = `app/src/{benTest,test}/java/com/pocketstudio/bentest/`, PM/ et TM/ = `project-model/src/{main,test}/kotlin/com/pocketstudio/model/`, RS/ = `project-model/src/main/resources/`, I/ = RS/i18n/, U/ = `ui-components/src/main/java/com/pocketstudio/ui/`, C/ = `engine/src/main/cpp/core/`.

## Défauts, dans l'ordre (« doute » = rejouer d'abord : vert d'emblée = « déjà fait », avec le test en preuve)
1. **REV-L1153** (gêne) Master Pro, cible « Club » pas atteinte : le bilan propose « Couper les infra-basses », et ce toucher monte le niveau (projet de test `enorme`). Où : le message existe (A/export/ExportBilan.kt:95-99, « moins fort que la cible ») ; la proposition n'existe nulle part (recherche « infra » vide dans A/ et les textes de PM/). Quand la cible Club n'est pas atteinte, proposer « Couper les infra-basses ». Voir aussi le siège Hc : −10,5 au lieu de −8.
2. **DIALOG-136** (détail) Quand je touche l'aide de « Mes fichiers » (ancien « Mes exports »), elle dit où sont les fichiers et comment renvoyer ou supprimer. Où : A/export/MyExports.kt:146 : l'aide dit « Retrouver et partager » et l'endroit (`where()`, 128-129), rien sur supprimer.
3. **T12-79** (détail) Chaque cible montre son volume visé en chiffres, et la crête ne montre jamais un tiret sans explication. Où : Chiffres et explication présents sur les puces du Mix (A/mixer/MasterLoudness.kt:174-184) ; reste A/export/ShareSheet.kt:609-611 : « crête — dBTP » tant qu'on n'a pas écouté.
4. **CMA-76** (détail, doute) Sur Partager, aucune image n'est collée au coin haut gauche (téléphone, 360 dp). Où : Rien trouvé dans A/export/ShareSheet.kt qui dessine une image à cet endroit, et aucun test ne le garde : une capture tranche.
5. **T12-42** (détail, doute) « Plus récent d'abord » met le plus récent en haut, chacun avec sa vraie heure. Où : Tri fait : A/export/MyExports.kt:73, 82 (date décroissante, à la seconde). Heures toutes égales : sans doute l'horloge du banc (MyFilesBenchClockTest) ; à confirmer sur téléphone. Tests anciens : MyFilesBenchClockTest.
6. **REV-L1213** (détail, doute) Japonais : 小節, « ゴーストベース », リズム補正 et Plaits sont expliqués ; pas de champ « titre » qui gêne sous M4A/WAV. Où : la virgule est réglée (A/tuto/TutoController.kt ~1291, `listedIn`) ; les mots n'ont pas été vérifiés.
7. **REV-L1225** (détail, doute) Feuille de partage : pas de vide d'environ 60 px sous les boutons. Où : aucun commit trouvé ; la flèche sur « + Piste » est réglée (A/synth/TrackBar.kt:190).

Détail de chaque ligne : `docs/audits/ultra/prep-reparations/R5-morceau-export.md`, `R7-promesses-retours.md` (chercher l'identifiant).

## Fichiers permis
`app/src/main/java/com/pocketstudio/app/export/{ShareSheet,ExportBilan,MyExports}.kt` ; `app/src/main/java/com/pocketstudio/app/mixer/MasterLoudness.kt` ; `project-model/src/main/resources/i18n/ja/*.json` ; `app/src/test/java/com/pocketstudio/app/export/MyFilesBenchClockTest.kt`
Neufs : tests `RepPartage*Test.kt` ; textes `project-model/src/main/resources/i18n/*/rep_partage.json` (14 langues) ; notes `docs/decisions/rep-partage.md`.
## Interdits
Tout autre fichier, d'abord `AppRoot.kt`, `AppSpaces.kt`, `TopBar.kt`, `Spaces.kt`, `RhythmViewModel.kt`, `I18n.kt`, `scripts/ci/shards.py`. Pas de PR, rien sur l'intégration ni `main`, `git add` par chemin, aucun audio ni chanson, aucun test sauté.

## Travail et tests de fin
Par défaut : commit « rouge: <sujet> », puis « vert: <même sujet> ». État écrit « tenté », jamais « corrigé ». Les détails passent après tout le reste ; au message « rends la main », finir le défaut en cours et dire ce qui reste.
Textes neufs : dans `rep_partage.json` seulement (zone déjà déclarée). Clé devenue orpheline dans un json d'un autre lot : lancer `python3 scripts/i18n/purge-orphans.py` pour prouver I18nCatalogTest vert, annuler le changement de ce json, citer la clé dans le « fini ». Captures : les regarder, ne pas les commiter (REP-CAPTURES le fait).
Fin : `scripts/bench/gradle-file.sh :app:testDebugUnitTest` avec `--tests` pour `RepPartage*` et : MyFilesBenchClockTest ; `scripts/bench/gradle-file.sh :project-model:test` ; `scripts/bench/garde-transverse.sh` en entier ; relecture neuve par un sous-agent ; `scripts/bench/pre-vol.sh`.

**Demander au chef.** Un fichier hors de ta liste, un doute sur la phrase d'acceptation, un conflit avec un autre lot, un test qui casse hors de ta zone : une ligne au chef (`send_message`), puis tu continues le reste de ta fiche en attendant sa réponse. Jamais de question à Benjamin, jamais de décision hors de ta fiche.
**Travailler en silence.** Aucun récit, aucun résumé, aucun texte pour Benjamin dans ta discussion. Tu n'écris qu'au chef, une ligne, à trois moments : « prêt », « demande / bloqué », « fini ». Sorties de commandes filtrées (`tail`, `grep`). (Aujourd'hui, `CLAUDE.md` : pas de « prêt ».)
**Regrouper ses lectures.** Chaque appel repaie toute ta mémoire. Liste d'abord ce qu'il te faut voir, puis demande tout en un seul appel (plusieurs tranches de fichiers, plusieurs recherches) ; un appel pour une seule lecture seulement quand rien d'autre n'est à lire. Toujours par tranches de lignes ou par recherche : jamais en entier un fichier de plus de 2 000 lignes.
