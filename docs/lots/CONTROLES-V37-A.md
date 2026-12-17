# CONTROLES-V37-A — rapport

Branche `eq/controles-v37-a`, base `de46b32a`. Fiche réécrite (RecetteReprise.kt, RobotH3Test, RecettesV26Test permis).

## Les 4 contrôles écrits

| id | scénario | oracle | au banc Robolectric |
|---|---|---|---|
| DIALOG-36 | `t10_rec_dialog_36` | 3 parties créées, retour sur A, menu de l'en-tête : `part_pick_mark_2` = « C », puis menu fermé et titre `^Partie : C` | **vert** |
| LP-26 | `t10_rec_lp_26` | depuis la page B, Défi : pas de « Il faut des pads », page A cochée, B non, `padlive_challenge_pads` et `_dots` visibles | hors Robolectric (PADLIVE) : `rouge;« padlive_title » n'apparaît pas [écran : ]` |
| TUTOB-22 | `t10_rec_tutob_22` | tuto acid techno niveau Facile, chapitre 3, étape `acid_show` (texte « écran de producteur »), pas cochée ; Montre-moi : `acid_title`, `acid_generate`, puis `tuto_step_done` | hors Robolectric (TUTO) : `rouge;« tuto_panel » n'apparaît pas [écran : ]` |
| LP-24 | `t10_rec_lp_24` | bouton jaune : ligne `^À toi ! Joue` ; « J'ai fini » touché sans taper : ligne inchangée, pas de `padlive_challenge_missed` ; un pad : `^À toi ! 1 sur` | hors Robolectric (PADLIVE) : même message que LP-26 |

Les trois « hors Robolectric » ne sont pas des ratés de l'appli : l'écran n'existe pas sans moteur
ni tuto chargé sous Robolectric. Ajoutés à `HORS_ROBOLECTRIC` (`RecetteVraieAppliTest.kt`) ; à jouer
au téléphone (BenStudio Test).

## Hors de la lettre de la fiche (à valider par le chef)

`RecettesV26Test.kt` : en plus de la ligne 128, les lignes 169 et 173 (`rejeuDuCarnetV26`) comptent
aussi les recettes : 100 → 104, sinon `expected:<100> but was:<104>`. Rien d'autre touché.

## Relecture neuve (sous-agent)

- TUTOB-22 corrigé : `acid_show` est au niveau Facile seul (`acid_techno.json`, `"levels": "f"`),
  la recette prenait Pro → passée à `tuto_level_easy` (même chemin que TUTOB-57, CMA-47).
- Risque LP-26 : la recette suppose la page B vide de pads « coup » au démarrage du Pads live.
- LP-24 : « J'ai fini » est désactivé tant que rien n'est tapé ; le toucher ne doit rien faire (c'est l'oracle).

## Tests

`PS_RECETTES=LP-26,TUTOB-22,DIALOG-36,LP-24 ./gradlew :app:testDebugUnitTest --tests 'com.pocketstudio.bentest.*'` : vert
(dont RecetteVraieAppliTest, RobotH3Test, RecettesV26Test, LotHBenTestTest, RecetteRepriseTest).
`scripts/bench/garde-transverse.sh` : VERT (14 classes, 551 tests).

## Ce qui n'est pas vert

LP-26, LP-24, TUTOB-22 n'ont pas tourné sur l'appli réelle (téléphone) : non mesurés.
