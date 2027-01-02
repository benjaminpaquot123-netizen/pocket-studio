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

## Relève (2026-12-18) : tout vert
- Rejeu complet après `tight < 800` : 31 scénarios verts à 360×780 (1023 s) ET à 392×852 (1031 s) ;
  `MyPiecesHalfSheetTest`, `Workshop*`, `com.pocketstudio.app.remix.*` verts (135 classes, 540 tests, 0 échec).
- Étape 3 (hauteurs 700–800) : tests Découpe hors du dossier remix verts (A11yTargetsFix, HelpCoverage,
  HumanThreeTouches, CutUndoKeepsSong, SizeClassesScreenshot, RemixBancV374, ReprisePourquoiV376, Tour7Tuto*,
  ScenariosRemix, V17BenTest, Tour9TutoDoLabel) : 0 échec.
- Captures : `recordRoborazziDebug` ne change aucune image ; cut_screen, x3_my_pieces_sheet, cut_bout_short_fr_100 regardées en entier.
- CI : les deux tournées de 17 min étaient dans une seule classe (> 30 min pour un lot). Découpées : base abstraite
  `RemixParcoursSeance`, `RemixParcoursVraieAppliTest` (360×780 + 4 tests courts) et `RemixParcoursTelephoneReferenceTest`
  (392×852) ; durées mesurées dans `scripts/ci/test-durations.tsv`. `shards.py selftest` et `policy` : OK.
- `host-tests.sh` : 473 OK. `garde-transverse.sh` : VERT (14 classes, 551 tests). `selftest.sh` : vert (389 verts, 0 rouge, 167 sautés).

### Relecture neuve (sous-agent, aveugle) : aucun grave
- mineur, corrigé : KDoc « D3 » détaché de son test (posé sur le `companion object`), recollé.
- mineur, laissé : `squeezed` (RemixScreen) ne revient jamais à faux pendant la vie de l'écran (voulu, contre le
  clignotement ; aucun test ne le couvre).
- mineur, laissé : `tight < 800` touche aussi les portraits 700–800 dp ; seuls 360×780 et 392×852 sont joués.
- mineur, laissé : feuille « Mes bouts » en paysage bas (~360 dp) peut prendre 75 % de la hauteur ; rien de caché.
- mineur, à vérifier par le chef (moteur, hors zone) : `StemPlayer::install` relance un stem arrêté exprès si on le
  réinstalle (changement de tempo) pendant que le transport tourne, depuis `startFrame_ + steps*stepFrames`.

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
