# REP-T17-LIVE : la page Live

Rôle : CORRECTEUR. Vague 3. Branche `eq/rep-t17-live`, partie de l'intégration `ccr-80af1a1b-mn0wec` du moment. Durée prévue 103 min, prix prévu 14 $.
Règles : `CLAUDE.md`, puis `docs/audits/ultra/EN-COURS.md`. Préfixes : A/ = `app/src/main/java/com/pocketstudio/app/`, T/ = `app/src/test/java/com/pocketstudio/app/`, B/ et BT/ = `app/src/{benTest,test}/java/com/pocketstudio/bentest/`, PM/ et TM/ = `project-model/src/{main,test}/kotlin/com/pocketstudio/model/`, RS/ = `project-model/src/main/resources/`, I/ = RS/i18n/, U/ = `ui-components/src/main/java/com/pocketstudio/ui/`, C/ = `engine/src/main/cpp/core/`.

## Défauts, dans l'ordre (« doute » = rejouer d'abord : vert d'emblée = « déjà fait », avec le test en preuve)
1. **T17-06** (gêne) Avant de remplacer ma chanson par une prise du Live, l'appli me le dit et me propose de garder les deux. Où : A/live/LiveScreen.kt, vers 656-672 : `LeaveDuringTake` ne dit pas que la chanson est remplacée ; le bandeau `live_take_versions` (l. 907) n'est pas montré à la sortie. Relu gêne : les versions du morceau gardent l'ancienne. Voisins T12-37, T12-69. Tests anciens : LiveGesturesTest:129-134 : à relire avant.
2. **T17-19** (gêne) Dans les réglages d'un effet du Live, le retour ferme les réglages ; je reste dans le Live. Où : A/live/LiveXy.kt:304-311 et LiveFx.kt:608 : page SETTINGS sans BackHandler ; le retour tombe sur A/live/LiveScreen.kt:377-388 (quitter).
3. **T17-67** (gêne) L'écran ouvert par « Briques » porte le nom « Briques » en haut, à côté de la flèche. Où : A/live/LiveScreen.kt:705 : la barre commence par la flèche, puis ▶, le tempo et l'état ; aucun titre (écrans Hb 118, Jd 64). Pad Live, lui, a son titre.
4. **T17-69** (gêne) Des boucles tournent dans Pad Live, j'ouvre Briques : l'écran ne dit pas « Arrêté ». Où : A/live/LiveScreen.kt:1036 et 1041-1046 : « ■ Arrêté » suit la seule horloge du morceau ; les boucles des pads (`padsOn`, 681 et 709) ne changent que le bouton ▶/■. L'écran montre donc ■ et « Arrêté » ensemble. Prise encore en cours à ce moment : non vérifié.
5. **T17-68** (détail) Dans les briques, l'onglet des pads ne se confond pas avec l'écran « Pad Live ». Où : A/live/LiveScreen.kt:1680 : onglet « Pads », qui ouvre une page de pads plein écran différente de Pad Live.
6. **T17-133** (détail) Au Live, « Morceau écrit » ne se coupe pas au milieu d'un mot. Où : A/live/LiveScreen.kt vers 898-907 : texte serré par ses boutons. Tests anciens : LiveScreenTest.kt:156 garde le texte « Morceau écrit : 3 parties, 2 réglages ».
7. **T17-136** (détail) Le message de prise au Live nomme le bouton « M » (muet) en clair. Où : A/live/LiveScreen.kt:891 « Pads enregistrés, pas M ». Tests anciens : non trouvé.
8. **T17-145** (détail) En arabe, la flèche « autres pistes » du Live ne couvre pas un nom. Où : A/live/LiveScreen.kt:1339 ; placement non lu.
9. **T17-146** (détail) En arabe, arrêter la prise ne porte pas le nom de la partie Fin. Où : A/live/LiveScreen.kt:763 et 894 : même clé « Fin » (I/ar/rhythm.json:72) que la partie. Le même mot sert aussi aux deux en français. Tests anciens : non trouvé.

Détail et preuves : `docs/audits/ultra/tri-tour17/TRI.md` (chercher l'identifiant).

## Fichiers permis
`app/src/main/java/com/pocketstudio/app/live/{LiveScreen,LiveXy,LiveFx}.kt` ; `app/src/test/java/com/pocketstudio/app/{LiveGesturesTest,LiveScreenTest}.kt`
Neufs : tests `RepT17Live*Test.kt` ; textes `project-model/src/main/resources/i18n/*/rep_t17_live.json` (14 langues) ; `docs/decisions/rep-t17-live.md` ; `docs/audits/ultra/rep-t17-live-rapport.md` et `docs/audits/ultra/rep-t17-live-relecture.md`.
## Interdits
Tout autre fichier, d'abord `TopBar.kt`, `Spaces.kt`, `RhythmViewModel.kt`, `I18n.kt`, `scripts/ci/shards.py`. Pas de PR, rien sur l'intégration ni `main`, `git add` par chemin, aucun audio ni chanson, aucun test sauté, aucun test neuf qui hérite de `HumanTester`.

## Travail et tests de fin
Par défaut : commit « rouge: <sujet> », puis « vert: <même sujet> ». État écrit « tenté », jamais « corrigé ». Les détails passent après tout le reste ; au message « rends la main », finir le défaut en cours et dire ce qui reste.
Textes neufs : dans `rep_t17_live.json` seulement (zone déjà déclarée). Clé devenue orpheline dans un json d'un autre lot : ne pas la retirer, la citer dans le « fini » (l'entrée du paquet la purge). C'est le seul rouge admis : `I18nCatalogTest.noTranslationIsLeftUnused`, et seulement pour ces clés (preuve : `python3 scripts/i18n/purge-orphans.py` le rend vert, puis annuler ce changement). Captures : les regarder, ne pas les commiter (REP-CAPTURES le fait).
Fin : `scripts/bench/gradle-file.sh :app:testDebugUnitTest` avec `--tests` pour `RepT17Live*` et : LiveGesturesTest, LiveScreenTest ; `./gradlew :project-model:test --tests '*I18nCatalogTest' :app:testDebugUnitTest --tests 'com.pocketstudio.app.CountWordsTest' --tests '*TutoReadabilityBudgetTest' --tests '*TutoLot4Test' --tests '*Coquille2SeatTest'` (pré-vol « textes ») ; `scripts/bench/garde-transverse.sh` en entier.
Puis : `rep-t17-live-rapport.md` (« tests: <filtres> » ou « tests: aucun : <raison> », « fichiers: <ceux de la fiche> », « chemin: <écran> | test: Classe#méthode ») ; relecture neuve par un sous-agent, seule dans le dernier commit (`rep-t17-live-relecture.md` : « relu : <sha> », dernière ligne « Verdict : 0 bloquant, 0 grave ») ; `ANDROID_HOME=/opt/android-sdk scripts/bench/pre-vol.sh rep t17-live` dit PRÊT, lancé depuis une copie à jour de l'intégration.

**Demander au chef.** Un fichier hors de ta liste, un doute sur la phrase d'acceptation, un conflit avec un autre lot, un test qui casse hors de ta zone : tu laisses ce point, tu finis le reste, et tu le dis dans ton seul message. Aucun complément n'arrive par message : le chef réécrit la fiche. Jamais de question à Benjamin, jamais de décision hors de ta fiche.
**Travailler en silence.** Aucun récit, aucun résumé, aucun texte pour Benjamin dans ta discussion. Un seul message au chef (`send_message`), à la fin, une ligne : « fini <sha> », suivi des points laissés et des clés orphelines, ou « bloqué : … » si rien n'avance. Pas de « prêt ». Sorties de commandes filtrées (`tail`, `grep`).
**Regrouper ses lectures.** Chaque appel repaie toute ta mémoire. Liste d'abord ce qu'il te faut voir, puis demande tout en un seul appel (plusieurs tranches de fichiers, plusieurs recherches) ; un appel pour une seule lecture seulement quand rien d'autre n'est à lire. Toujours par tranches de lignes ou par recherche : jamais en entier un fichier de plus de 2 000 lignes.
