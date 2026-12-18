# Lot REMIX-SON-V377 : état à la relève (2026-12-18)

Branche `eq/remix-son-v377`, partie de `origin/ccr-80af1a1b-mn0wec`. Lot **non fini** : relève demandée par le chef.
La relecture neuve n'a pas eu lieu (lancée, interrompue avant de rendre quoi que ce soit).

## Source du retour
Le lien donné comme « vidéo » est en réalité le zip du rapport de la BenStudio Test (0.22.1 (43), téléphone ≈ 392 dp de
large, « 26 passés, 5 échoués »). Aucune vidéo. Dans ce rapport, le robot lance des lectures de 0,29 à 5,8 s par
scénario : la brièveté entendue par Benjamin vient d'abord de là.

## D1 / D2 : cause moteur trouvée et corrigée (vert)
- Cause : `StemPlayer::install` (`engine/src/main/cpp/core/StemPlayer.cpp`). Un bundle Remix remis pendant que le
  transport tourne alors que rien ne joue était installé sans démarrer : silence jusqu'au ▶ suivant.
- Preuve : `engine/host-tests/remixson_tests.inc`, trois tests
  (`remixson_song_handed_over_while_playing_is_heard`, `remixson_other_song_picked_while_playing_is_heard`,
  `remixson_whole_song_twice_without_a_hole`). Rouges à `0667da37` (niveau 0.000), verts à `8028f1c4`.
- `scripts/host-tests.sh` entier après la correction : 473 OK, 0 échec.
- Réserve honnête : sur le téléphone, la chanson était chargée 30 s avant le premier ▶. Le trou corrigé est réel, mais
  rien ne prouve que ce soit lui que Benjamin a entendu ; le robot qui coupe à 0,3-6 s reste l'explication principale.
- `scripts/live-bench.sh` : **non joué sur un rendu Remix**. `ps_live` ne sait que vider les stems (« STEMS 0 ») et
  `engine/bench/` est hors liste. Remplacé par le test hôte de 60 s (callbacks de 96 trames, fenêtres de 50 ms, deux
  lectures). À trancher par le chef : étendre `ps_live` dans un autre lot.

## D3 / D4 : interface (commit « wip », pas prouvé vert en entier)
Rouge prouvé à `6ac110ab` (`RemixParcoursVraieAppliTest`). Changements du commit wip :
- `MyPieces.kt` : la feuille « Mes bouts » monte jusqu'à 75 % / 420 dp.
- `WorkshopScreen.kt` : carte de chanson compacte dans la feuille (compte sur la ligne du titre).
- `RemixScreen.kt` : la Découpe à moins de 470 dp prend la page haute (`squeezed`, jamais remis à faux tant que l'écran vit).
- `CutScreen.kt` : `tight` passe de `< 700.dp` à `< 800.dp` (touche aussi les hauteurs 700 à 800).
- `app/screenshots/remix/x3_my_pieces_sheet.png` : réenregistrée, regardée en entier.
- D3 précisé : le bouton « Mes bouts » était déjà visible ; ce sont les bouts dans la feuille qui étaient sous le pli.
- D4 trouvé : sur 392×852 la Découpe n'avait que 448 dp sous les barres (courbe et « Tes bouts » hors vue), cause
  probable des échecs robot `remix_couper_ici` et `remix_etagere`.

Verts constatés après le dernier changement (`tight < 800`) : D3 `myPieces…`, D4 `theCutKeepsItsCurveAndItsPiecesUnderAPausedTutorial`,
`*CutLeftThumbD2Test*`, `*CutF20bThumbTest*`, `*RemixLeftThumbSeatTest*`, `*TabletSideBySideTest*`, `*com.pocketstudio.app.remix.Cut*`.

**Pas vert / pas vérifié :**
- Les 31 scénarios de `RemixParcoursVraieAppliTest` aux deux tailles n'ont PAS été rejoués après `tight < 800`.
  Dernier passage connu : 360×780 vert avant ce changement ; 392×852 rouge sur `remix_autres` (puce `scroll_hint`
  absente), que `tight < 800` vise à réparer (sonde : puce présente), sans rejeu complet. Le rejeu a été arrêté en route.
- `*MyPiecesHalfSheetTest*`, `*Workshop*` : verts avant `tight < 800`, pas rejoués depuis.
- Captures Roborazzi : réenregistrement arrêté en route ; d'autres captures Remix/Découpe peuvent être périmées.
- `scripts/bench/garde-transverse.sh`, `scripts/bench/selftest.sh` : pas lancés.
- `python3 scripts/ci/shards.py selftest` et `policy` : verts avant l'ajout de la méthode 392×852 des 31 scénarios, à rejouer.
- Relecture neuve : pas faite.
- « Tes bouts » de la Découpe reste sous le pli avec la puce « ↓ N autres » (360×780 et 392×852) : voulu, à confirmer.

## Commandes pour reprendre
```
flock /tmp/ps-build.lock ./gradlew :app:recordRoborazziDebug --offline \
  --tests '*RemixParcoursVraieAppliTest*' --tests '*MyPiecesHalfSheetTest*' --tests '*CutLeftThumbD2Test*' \
  --tests '*CutF20bThumbTest*' --tests '*RemixLeftThumbSeatTest*' --tests '*TabletSideBySideTest*' \
  --tests '*Workshop*' --tests '*com.pocketstudio.app.remix.*'        # ≈ 40 min
# échecs : app/build/test-results/testDebugUnitTest/*RemixParcoursVraieAppliTest.xml (attribut failure message)
./scripts/host-tests.sh
scripts/bench/garde-transverse.sh ; scripts/bench/selftest.sh
python3 scripts/ci/shards.py selftest ; python3 scripts/ci/shards.py policy
```
Sonde de mise en page (à écrire dans le test, à retirer avant commit) : une méthode `@Config(qualifiers = "fr-rFR-w392dp-h852dp")`
qui ouvre la Découpe puis imprime `driver.bornes(tag)` pour `cut_screen`, `cut_wave`, `cut_here`, `cut_count`,
`cut_shelved`, `scroll_hint`, `cut_piece_0` (px ; 0..0 = hors vue).

## Hors zone ou non réglé, pour le chef
- Robot : lectures coupées à 0,3-6 s, « sonne » sans contrôle de niveau dans la durée ; `remix_mp3_p_coupes_mesures`
  sans ▶ (crête 0.0) ; `remix_panneau` resté sur le Tableau des pistes ; `remix_boucle` faux rouge probable.
- Captures d'échec du rapport non regardées : au_temps, autres, chansons, enlever_annuler, importer, mp3_p_pistes,
  pads_carte, pads_plein_ecran, un_bout_pad.
