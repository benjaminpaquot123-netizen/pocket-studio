# C18-TUTO-1 : le tuto, le Guide et la bienvenue (cherche-18)

Rôle : CORRECTEUR. Branche `eq/c18-tuto-1`, partie de l'intégration une fois les lots « Après » entrés (ou de leurs têtes finies, sha donnés par le chef). Règles : `CLAUDE.md`, puis `docs/audits/ultra/EN-COURS.md`. Préfixes : A/ = `app/src/main/java/com/pocketstudio/app/`, T/ = `app/src/test/java/com/pocketstudio/app/`.
**Après : REP-TUTO-1, REP-TUTO-2, REP-TUTO-4, REP-TUTO-5** (TutoController, TutoPanel, TutoResume) ; **REP-AIDE, REP-GUIDE, REP-T17-PETITS** (GuidePanel, GuideViewModel) ; **REP-BARRES** (ProjectsViewModel) ; **REP-ACCUEIL** (Welcome) ; **REP-T17-REPRISE, REP-APPROOT, REP-T17-RETOUR, REP-T17-ANNULER, REP-T17-FEUILLES** (AppRoot). Dernier entré d'après le plan : REP-T17-FEUILLES. Le tuto est une seule zone : aucun autre lot du tuto ouvert en même temps.

## Défauts, dans l'ordre (gestes, causes et lignes du code figé `3d7ac8d15` : `docs/audits/ultra/cherche-18/tuto.md`)
1. **C18-tuto-08** (gêne) Si c'est l'appli qui a plié le panneau pour me montrer l'écran, l'étape suivante se rouvre toute seule. A/ui/AppRoot.kt:2422-2427, A/tuto/TutoController.kt:396-400 et 1094. Un pli fait par moi reste plié (Tour9L13TutoFoldKeptTest) ; en Simple aussi (AppRoot.kt:1709, à jouer).
2. **C18-tuto-02** (gêne) Quand je change de niveau, je reste dans le chapitre où j'étais. TutoController.kt:387 et vers 1072.
3. **C18-tuto-03** (gêne) Une étape n'est cochée que si ce qu'elle demande à mon niveau est vraiment dans mon morceau. Même endroit.
4. **C18-tuto-01** (gêne) Quand le tuto me dit « Bravo, fini », aucun écran ne me propose plus de le reprendre. TutoController.kt:178-189 et 315-317, A/tuto/TutoResume.kt:24-28, A/tuto/TutoPanel.kt:762 : une seule règle pour les quatre.
5. **C18-tuto-11** (gêne) Si un morceau n'a pas pu être créé, l'appli me dit pourquoi, là où je suis. AppRoot.kt:1065, 1256, 1257, 1261 (pas de `failed`), A/projects/ProjectsViewModel.kt:455-458.
6. **C18-tuto-10** (gêne) Si mon premier morceau n'a pas pu être créé, je peux retoucher n'importe quelle carte de la bienvenue et elle marche. A/onboarding/Welcome.kt:118-121.
7. **C18-tuto-04** (gêne) Quand je touche ▶ sur une carte du Guide, j'entends l'exemple, même si le Guide mesure en même temps. A/guide/GuideListen.kt:249-254. Un morceau refermé entre-temps doit toujours arrêter l'écoute.
8. **C18-tuto-05** (gêne) Quand je demande un réglage au Guide puis que je le replie ou lance la musique, il se fait, ou l'appli me dit pourquoi non. A/guide/GuideViewModel.kt:272-281, 306-308 ; AppRoot.kt:2518, 2571-2573.
9. **C18-tuto-06** (gêne) Même phrase, quand je touche un réglage pendant la mesure. GuideViewModel.kt:276, 330.
10. **C18-tuto-07** (détail) Quand je touche deux fois un choix du Guide, il se fait une fois et l'appli ne dit que ce qui s'est passé. GuideViewModel.kt:272-281, A/guide/GuidePanel.kt:793.
11. **C18-tuto-09** (détail) La copie d'un morceau en tuto reprend au même chapitre ; « La version d'avant la séance » garde le mode et le tuto, sans cocher une étape absente de ce morceau-là. ProjectsViewModel.kt:244-251, 369-375.

## Fichiers permis
`app/src/main/java/com/pocketstudio/app/` : `tuto/{TutoController,TutoResume,TutoPanel}.kt` ; `guide/{GuideListen,GuideViewModel,GuidePanel}.kt` ; `projects/ProjectsViewModel.kt` ; `onboarding/Welcome.kt` ; `ui/AppRoot.kt`.
Tests rouges déjà écrits (branche `eq/cherche-tuto`, à reprendre tels quels) : T/`guide/Cherche18TutoGuideTest.kt`, T/`tuto/{Cherche18TutoNiveauTest,Cherche18TutoPliTest,Cherche18TutoCopieTest}.kt`, T/`onboarding/Cherche18TutoPleinTest.kt`.
Neufs : tests `C18Tuto*Test.kt` ; `docs/decisions/c18-tuto-1.md` ; `docs/audits/ultra/c18-tuto-1-{rapport,relecture}.md`. Textes : reprendre d'abord des phrases déjà traduites ; s'il en faut de neuves, `project-model/src/main/resources/i18n/*/c18_tuto.json` (14 langues), que le chef fait déclarer dans `I18n.kt` avant l'ouverture.
## Interdits
Tout autre fichier, d'abord `I18n.kt`, `AppSpaces.kt`, `TopBar.kt`, `RhythmViewModel.kt`, `LaunchChoice.kt`, `ProjectsScreen.kt`, `scripts/ci/shards.py`, `EN-COURS.md`. Pas de PR, rien sur l'intégration ni `main`, `git add` par chemin, aucun audio ni chanson, aucun test sauté ni affaibli.

## Travail et tests de fin
Rejouer d'abord les cinq classes : un test vert d'emblée = « déjà fait », avec le test en preuve. Puis, par sujet, « rouge: … » et « vert: … ». État écrit « tenté », jamais « corrigé ».
Fin : `scripts/bench/gradle-file.sh :app:testDebugUnitTest` avec `--tests` pour `*Cherche18Tuto*`, `*C18Tuto*`, `*GuideListenTest`, `*TutoTest`, `*TutoLot4Test`, `*L28Tuto2ChapterListTest`, `*Tour6TutoSoftOpenTest`, `*Tour9L13TutoFoldKeptTest`, `*Tour9L13TutoNoDemoBySurpriseTest`, `*T17TutoRestartTest` ; `:project-model:test --tests '*I18nCatalogTest'` ; `scripts/bench/garde-transverse.sh` ; `scripts/bench/tuto-sweep.sh` (0 chapitre bloqué, 0 grave neuf).
Puis rapport, relecture neuve seule dans le dernier commit (« Verdict : 0 bloquant, 0 grave »), pré-vol PRÊT, et un seul message au chef : « fini <sha> » ou « bloqué : … ». Muet, lectures groupées, jamais de question à Benjamin.
