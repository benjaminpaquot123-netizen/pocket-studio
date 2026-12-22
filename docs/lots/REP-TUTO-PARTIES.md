# REP-TUTO-PARTIES : « Comprendre les parties » dans tous les tutos

Rôle : CORRECTEUR. Branche `eq/rep-tuto-parties`, partie de `eq/rep-tuto-1` (d665585e2 : son « Suivant » et son test sont nécessaires). Fusionner l'intégration `ccr-80af1a1b-mn0wec` avant la relecture. Entre dans le même paquet que REP-TUTO-1. Durée prévue 90 min, prix prévu 12 $.
Règles : `CLAUDE.md`, puis ton lot dans `docs/audits/ultra/EN-COURS.md` (grep). PM/ = `project-model/src/main/resources/`.

## Pourquoi
Benjamin (docs/RETOURS.md, 2026-12-14, RET-326 et RET-327) a vu l'Intro 2 et la Montée sautées. REP-TUTO-1 l'a réglé dans `techno.json` seulement. Benjamin suivait très probablement Acid Techno ou Acidcore (son chapitre « La ligne acide (la 303) »), où ces deux étapes n'existent pas. Lire `docs/decisions/rep-tuto-1.md`.

## Défauts, dans l'ordre (rouge d'abord ; vert d'emblée = « déjà fait », avec le test en preuve)
1. **RET-326-BIS** (grave) Tutos acid_techno, acidcore, hard_techno, retro_techno, minimal, detroit, industrial_techno, house : au chapitre des parties, après l'Intro, l'Intro 2 a sa propre étape d'écoute, puis le Drop. Où : `PM/tutos/<style>.json`, étape `map_intro2` absente ; modèle : `techno.json`, vers 368-403.
2. **RET-327-BIS** (grave) Tutos acid_techno, acidcore, hard_techno, retro_techno, minimal, detroit, industrial_techno : la Montée a sa propre étape d'écoute, à sa place dans le morceau. Où : étape `map_montee` absente, même modèle.
3. **PARTIES-TOUS** (gêne, doute) Dans chaque tuto, toute partie présente dans le morceau du style a son étape au chapitre des parties, dans l'ordre du morceau, sans saut ni étape pour une partie absente. Où : à juger par un test qui lit tous les `tutos/*.json` et les compare aux parties réelles du morceau ; `deep_house`, `acid_house`, `trance`, `gabber` et la famille dnb sont à regarder d'abord.
4. **ETAPE-3SUR5** (gêne) Le compteur du chapitre (« 3/5 ») compte les étapes neuves, et passer d'une étape à la suivante ne montre jamais « Déjà fait ! » sur une partie pas encore écoutée, en Acid Techno et en House.

Si le test du point 3 montre plus de huit tutos à compléter : faire les points 1, 2 et 4, puis les tutos restants dans l'ordre alphabétique ; dire dans le « fini » ceux qui restent.
Si une partie est volontairement regroupée avec une autre dans un tuto (texte qui la nomme), ne pas la dédoubler : l'écrire dans la note de décision.

## Fichiers permis
`project-model/src/main/resources/tutos/*.json`, chapitre des parties seulement ; `project-model/src/test/resources/tuto/pro-step-ids.txt`.
Neufs : tests `RepTutoParties*Test.kt` (project-model ou app/tuto) ; textes `PM/i18n/*/tuto_rep1.json` (14 langues, zone déjà déclarée) ; `docs/decisions/rep-tuto-parties.md` ; `docs/audits/ultra/rep-tuto-parties-rapport.md` et `docs/audits/ultra/rep-tuto-parties-relecture.md`.

## Interdits
Tout autre fichier, d'abord `TutoController.kt`, `TutoPanel.kt`, `TutoPlay.kt`, `I18n.kt`, les autres textes du tuto. Pas de PR, rien sur l'intégration ni `main`, `git add` par chemin, aucun audio ni chanson, aucun test sauté, aucune capture commitée, aucun test neuf qui hérite de `HumanTester`.

## Travail et tests de fin
Commit « rouge: <sujet> », puis « vert: <même sujet> ». État « tenté », jamais « corrigé ». Réutiliser les textes existants des étapes quand ils sont justes pour le style ; un texte neuf garde le ton des explications actuelles, que Benjamin aime. Une clé orpheline d'un autre lot se cite, elle ne se retire pas.
Fin : `scripts/bench/gradle-file.sh :project-model:test` en entier ; `scripts/bench/gradle-file.sh :app:testDebugUnitTest` avec `--tests` pour `RepTutoParties*`, `RepTuto1*`, `TutoTest`, `CountWordsTest`, `TutoRead*` ; `scripts/bench/garde-transverse.sh` ; `scripts/bench/tuto-sweep.sh` (0 chapitre bloqué, 0 grave neuf) ; pré-vol PRÊT avec `PS_JUGE_BOOST=1`.
Puis : le rapport (« tests: … », « fichiers: … », « chemin: <écran> | test: Classe#méthode ») et une relecture neuve par un sous-agent, seule dans le dernier commit (« relu : <sha> », dernière ligne « Verdict : 0 bloquant, 0 grave ») ; `ANDROID_HOME=/opt/android-sdk scripts/bench/pre-vol.sh rep tuto-parties` dit PRÊT.
Hors liste = laisser le point, finir le reste, le dire dans le seul message de fin. Sorties de commandes filtrées, lectures regroupées, aucun récit.
