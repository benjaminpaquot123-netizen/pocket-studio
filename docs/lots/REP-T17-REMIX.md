# REP-T17-REMIX : le Remix et l'atelier de découpe, suite

Rôle : CORRECTEUR. Vague 2. Branche `eq/rep-t17-remix`, partie de l'intégration `ccr-80af1a1b-mn0wec` du moment. Durée prévue 101 min, prix prévu 15 $.
Règles : `CLAUDE.md`, puis `docs/audits/ultra/EN-COURS.md`. Préfixes : A/ = `app/src/main/java/com/pocketstudio/app/`, T/ = `app/src/test/java/com/pocketstudio/app/`, B/ et BT/ = `app/src/{benTest,test}/java/com/pocketstudio/bentest/`, PM/ et TM/ = `project-model/src/{main,test}/kotlin/com/pocketstudio/model/`, RS/ = `project-model/src/main/resources/`, I/ = RS/i18n/, U/ = `ui-components/src/main/java/com/pocketstudio/ui/`, C/ = `engine/src/main/cpp/core/`.
Deux défauts sans cause connue : test rouge d'abord ; si la cause est hors de la liste, « bloqué » pour ce point.

## Défauts, dans l'ordre (« doute » = rejouer d'abord : vert d'emblée = « déjà fait », avec le test en preuve)
1. **T17-36** (gêne) Une chanson déjà ouverte, je trouve « Choisir une chanson » sans faire défiler toute la page. Où : A/remix/RemixScreen.kt:491-530 et 697-702 : le bouton fixe du bas devient « Découper la chanson » dès qu'une chanson est là ; « Choisir une chanson » ne reste que tout en bas de la page.
2. **T17-103** (gêne) Je lis le numéro de chaque bout (« Voix · Phrase 3 ») et il garde ce nom une fois posé. Où : noms faits par A/remix/CutShelfStore.kt:211-219 ; tuile qui coupe et nom « Voix 1 » à la pose : lignes non trouvées.
3. **T17-104** (gêne) Le bouton flottant « Mes bouts » ne couvre aucun mot ni bouton. Où : A/remix/MyPieces.kt:98 et 102-115 : posé en bas à droite par-dessus la page ; aucune place réservée dans ce bloc.
4. **T17-106** (gêne) J'ouvre un autre morceau : l'atelier quitté dans l'ancien n'y revient pas. Où : A/remix/RemixScreen.kt:313 : workshopOpen est gardé sans lien avec le projet.
5. **T17-105** (gêne, doute) Une phrase de 4 s posée joue entière, ou un message dit qu'elle est coupée à la mesure. Où : cause non trouvée (endroit de la pose non lu). T15-R7 et T15-R2 parlent d'autre chose.
6. **T17-107** (gêne, doute) Quand « Annuler » retire la chanson du morceau, un message le dit. Où : geste sur ↶ (thumb_undo) ; cause non trouvée. Tests anciens : C04UndoSaysWhatTest à relire.
7. **T17-100** (gêne, doute) « Usa » (Poser) ne coupe pas la musique, ou l'écran le dit. Où : cause non trouvée ; le siège marque « banc?: son ». Il manque un test sans banc. Voisin T15-R16.
8. **T15-R5** (détail) « Découper la voix en phrases » pose sur les pads 9 à 16 inoccupés et dit quels sons de réserve sont remplacés. Où : repris de REP-PLANCHE ; il ne manque que la phrase : noms lus par `padName(p, lane)` avant `host.putOnPads` (StemBoardRouter.kt). Les messages attendus par StemBoardRouterTest et StemBoardVmTest:150 changent avec elle : cette phrase remplace l'ancienne.
9. **COUPE-ENVOI** (gêne) Quand un envoi est refusé, rien ne bouge : le passage de la piste que je regardais n'est pas posé. Où : A/remix/CutModel.kt `sent()` (vers 95-100) appelle `settle` avant que l'envoi soit accepté. Tests anciens : les `RepCoupe*Test` à garder verts.
10. **COUPE-DOUBLE** (détail) Quand j'annule un envoi puis que je déplace le morceau, l'atelier n'en garde pas deux. Où : A/remix/CutModel.kt `settle` (vers 214-222) libère la place dans CutShelfStore, `undo()` (vers 513) ne la reprend pas. Jamais une perte, seulement un double. Tests anciens : les `RepCoupe*Test` à garder verts.

Détail et preuves : `docs/audits/ultra/tri-tour17/TRI.md` (chercher l'identifiant).

## Fichiers permis
`app/src/main/java/com/pocketstudio/app/remix/{RemixScreen,WorkshopScreen,CutShelfStore,MyPieces,StemBoardRouter}.kt` ; `app/src/test/java/com/pocketstudio/app/remix/{StemBoardRouterTest,StemBoardVmTest}.kt` ; `app/src/main/java/com/pocketstudio/app/remix/CutModel.kt`
Neufs : tests `RepT17Remix*Test.kt` ; textes `project-model/src/main/resources/i18n/*/rep_t17_remix.json` (14 langues) ; `docs/decisions/rep-t17-remix.md` ; `docs/audits/ultra/rep-t17-remix-rapport.md` et `docs/audits/ultra/rep-t17-remix-relecture.md`.
## Interdits
Tout autre fichier, d'abord `TopBar.kt`, `Spaces.kt`, `RhythmViewModel.kt`, `I18n.kt`, `scripts/ci/shards.py`. Pas de PR, rien sur l'intégration ni `main`, `git add` par chemin, aucun audio ni chanson, aucun test sauté, aucun test neuf qui hérite de `HumanTester`.

## Travail et tests de fin
Par défaut : commit « rouge: <sujet> », puis « vert: <même sujet> ». État écrit « tenté », jamais « corrigé ». Les détails passent après tout le reste ; au message « rends la main », finir le défaut en cours et dire ce qui reste.
Textes neufs : dans `rep_t17_remix.json` seulement (zone déjà déclarée). Clé devenue orpheline dans un json d'un autre lot : ne pas la retirer, la citer dans le « fini » (l'entrée du paquet la purge). C'est le seul rouge admis : `I18nCatalogTest.noTranslationIsLeftUnused`, et seulement pour ces clés (preuve : `python3 scripts/i18n/purge-orphans.py` le rend vert, puis annuler ce changement). Captures : les regarder, ne pas les commiter (REP-CAPTURES le fait).
Fin : `scripts/bench/gradle-file.sh :app:testDebugUnitTest` avec `--tests` pour `RepT17Remix*`, `RepCoupe*` ; `./gradlew :project-model:test --tests '*I18nCatalogTest' :app:testDebugUnitTest --tests 'com.pocketstudio.app.CountWordsTest' --tests '*TutoReadabilityBudgetTest' --tests '*TutoLot4Test' --tests '*Coquille2SeatTest'` (pré-vol « textes ») ; `scripts/bench/garde-transverse.sh` en entier.
Puis : `rep-t17-remix-rapport.md` (« tests: <filtres> » ou « tests: aucun : <raison> », « fichiers: <ceux de la fiche> », « chemin: <écran> | test: Classe#méthode ») ; relecture neuve par un sous-agent, seule dans le dernier commit (`rep-t17-remix-relecture.md` : « relu : <sha> », dernière ligne « Verdict : 0 bloquant, 0 grave ») ; `ANDROID_HOME=/opt/android-sdk scripts/bench/pre-vol.sh rep t17-remix` dit PRÊT, lancé depuis une copie à jour de l'intégration.

**Demander au chef.** Un fichier hors de ta liste, un doute sur la phrase d'acceptation, un conflit avec un autre lot, un test qui casse hors de ta zone : tu laisses ce point, tu finis le reste, et tu le dis dans ton seul message. Aucun complément n'arrive par message : le chef réécrit la fiche. Jamais de question à Benjamin, jamais de décision hors de ta fiche.
**Travailler en silence.** Aucun récit, aucun résumé, aucun texte pour Benjamin dans ta discussion. Un seul message au chef (`send_message`), à la fin, une ligne : « fini <sha> », suivi des points laissés et des clés orphelines, ou « bloqué : … » si rien n'avance. Pas de « prêt ». Sorties de commandes filtrées (`tail`, `grep`).
**Regrouper ses lectures.** Chaque appel repaie toute ta mémoire. Liste d'abord ce qu'il te faut voir, puis demande tout en un seul appel (plusieurs tranches de fichiers, plusieurs recherches) ; un appel pour une seule lecture seulement quand rien d'autre n'est à lire. Toujours par tranches de lignes ou par recherche : jamais en entier un fichier de plus de 2 000 lignes.
