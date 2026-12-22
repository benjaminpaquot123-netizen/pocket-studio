# REP-T17-PARTAGE : le partage et l'export, suite

Rôle : CORRECTEUR. Vague 3. Branche `eq/rep-t17-partage`, partie de l'intégration `ccr-80af1a1b-mn0wec` du moment. Durée prévue 96 min, prix prévu 13 $.
Règles : `CLAUDE.md`, puis `docs/audits/ultra/EN-COURS.md`. Préfixes : A/ = `app/src/main/java/com/pocketstudio/app/`, T/ = `app/src/test/java/com/pocketstudio/app/`, B/ et BT/ = `app/src/{benTest,test}/java/com/pocketstudio/bentest/`, PM/ et TM/ = `project-model/src/{main,test}/kotlin/com/pocketstudio/model/`, RS/ = `project-model/src/main/resources/`, I/ = RS/i18n/, U/ = `ui-components/src/main/java/com/pocketstudio/ui/`, C/ = `engine/src/main/cpp/core/`.

## Défauts, dans l'ordre (« doute » = rejouer d'abord : vert d'emblée = « déjà fait », avec le test en preuve)
1. **T17-48** (gêne) Quand « Partager » est gris parce que le nom est vide, une phrase dit « Donne un nom à ton morceau ». Où : A/export/ShareSheet.kt:721 `enabled = ui.name.isNotBlank() && !busy` ; seul « busy » a sa phrase (l. 710-718) ; la phrase du nom l. 538-547 dit même « … en « » ».
2. **T17-82** (gêne) Sans volume visé, la ligne du partage dit « Entendu jusqu'ici » et non le volume du fichier. Où : A/export/ShareSheet.kt:590-597 : `exportLufs ?: lufs` sous le même mot « Volume » ; sans cible, `lufs` = mesure de l'écoute depuis ▶ (C/Mixer.cpp:1128 la remet à zéro). « Mesuré pendant l'écoute » n'est que dans les détails (l. 609-610). Tests anciens : à relire : T12LoudnessOneSourceTest, OneLoudnessExportTest.
3. **T17-144** (gêne) En arabe, un nom de fichier, « 84 BPM » et « −12 LUFS » se lisent dans le bon ordre. Où : aucune isolation de sens trouvée dans A, PM et U ; seule trace A/mixer/MixerScreen.kt:152.
4. **T17-83** (gêne, doute) Le chiffre annoncé est celui du fichier à 0,5 LU près. Où : voir la section plus bas.
5. **T17-139** (détail) La liste vide de Mes fichiers dit Musique, Films et Documents. Où : A/export/MyExports.kt:197 dit Musique seul, :129 dit les trois.
6. **T17-148** (détail) Le nom du fichier vidéo ne mêle pas « video » au nom arabe. Où : A/export/video/VideoExport.kt:149 : « -video » fixe, donc dans toutes les langues.
7. **T17-101** (détail) Dans Mes fichiers, je peux écouter un fichier avant de l'envoyer. Où : A/export/MyExports.kt:146 ; l'absence d'écoute n'est pas dans la phrase de DIALOG-136. Reste de DIALOG-136.
8. **T17-17** (détail, doute) Je ferme « Mes fichiers » et le Mix est à la même hauteur qu'avant. Où : cause non trouvée ; fenêtre fermée en A/export/ShareSongUi.kt:83.

Détail et preuves : `docs/audits/ultra/tri-tour17/TRI.md` (chercher l'identifiant).

## Fichiers permis
`app/src/main/java/com/pocketstudio/app/export/{ShareSheet,ExportBilan,MyExports,ShareSongUi}.kt` ; `app/src/main/java/com/pocketstudio/app/export/video/VideoExport.kt` ; `app/src/test/java/com/pocketstudio/app/export/{ShareSheetTest,F30ShareRunningTest,OneLoudnessExportTest}.kt` ; `app/src/test/java/com/pocketstudio/app/mixer/T12LoudnessOneSourceTest.kt`
Neufs : tests `RepT17Partage*Test.kt` ; textes `project-model/src/main/resources/i18n/*/rep_t17_partage.json` (14 langues) ; `app/src/main/java/com/pocketstudio/app/export/TextDirection.kt` (isolation des noms et des chiffres en arabe) ; `docs/decisions/rep-t17-partage.md` ; `docs/audits/ultra/rep-t17-partage-rapport.md` et `docs/audits/ultra/rep-t17-partage-relecture.md`.
## Interdits
Tout autre fichier, d'abord `TopBar.kt`, `Spaces.kt`, `RhythmViewModel.kt`, `I18n.kt`, `scripts/ci/shards.py`. Pas de PR, rien sur l'intégration ni `main`, `git add` par chemin, aucun audio ni chanson, aucun test sauté, aucun test neuf qui hérite de `HumanTester`.

## Travail et tests de fin
Par défaut : commit « rouge: <sujet> », puis « vert: <même sujet> ». État écrit « tenté », jamais « corrigé ». Les détails passent après tout le reste ; au message « rends la main », finir le défaut en cours et dire ce qui reste.
Textes neufs : dans `rep_t17_partage.json` seulement (zone déjà déclarée). Clé devenue orpheline dans un json d'un autre lot : ne pas la retirer, la citer dans le « fini » (l'entrée du paquet la purge). C'est le seul rouge admis : `I18nCatalogTest.noTranslationIsLeftUnused`, et seulement pour ces clés (preuve : `python3 scripts/i18n/purge-orphans.py` le rend vert, puis annuler ce changement). Captures : les regarder, ne pas les commiter (REP-CAPTURES le fait).
Fin : `scripts/bench/gradle-file.sh :app:testDebugUnitTest` avec `--tests` pour `RepT17Partage*` et : ShareSheetTest, F30ShareRunningTest, T12LoudnessOneSourceTest, OneLoudnessExportTest ; `./gradlew :project-model:test --tests '*I18nCatalogTest' :app:testDebugUnitTest --tests 'com.pocketstudio.app.CountWordsTest' --tests '*TutoReadabilityBudgetTest' --tests '*TutoLot4Test' --tests '*Coquille2SeatTest'` (pré-vol « textes ») ; `scripts/bench/garde-transverse.sh` en entier.
Puis : `rep-t17-partage-rapport.md` (« tests: <filtres> » ou « tests: aucun : <raison> », « fichiers: <ceux de la fiche> », « chemin: <écran> | test: Classe#méthode ») ; relecture neuve par un sous-agent, seule dans le dernier commit (`rep-t17-partage-relecture.md` : « relu : <sha> », dernière ligne « Verdict : 0 bloquant, 0 grave ») ; `ANDROID_HOME=/opt/android-sdk scripts/bench/pre-vol.sh rep t17-partage` dit PRÊT, lancé depuis une copie à jour de l'intégration.

**Demander au chef.** Un fichier hors de ta liste, un doute sur la phrase d'acceptation, un conflit avec un autre lot, un test qui casse hors de ta zone : tu laisses ce point, tu finis le reste, et tu le dis dans ton seul message. Aucun complément n'arrive par message : le chef réécrit la fiche. Jamais de question à Benjamin, jamais de décision hors de ta fiche.
**Travailler en silence.** Aucun récit, aucun résumé, aucun texte pour Benjamin dans ta discussion. Un seul message au chef (`send_message`), à la fin, une ligne : « fini <sha> », suivi des points laissés et des clés orphelines, ou « bloqué : … » si rien n'avance. Pas de « prêt ». Sorties de commandes filtrées (`tail`, `grep`).
**Regrouper ses lectures.** Chaque appel repaie toute ta mémoire. Liste d'abord ce qu'il te faut voir, puis demande tout en un seul appel (plusieurs tranches de fichiers, plusieurs recherches) ; un appel pour une seule lecture seulement quand rien d'autre n'est à lire. Toujours par tranches de lignes ou par recherche : jamais en entier un fichier de plus de 2 000 lignes.
