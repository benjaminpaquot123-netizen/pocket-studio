# Lot RHYTHM-TETE (tour 11, paquet tuto-restes)

Branche `eq/rhythm-tete`, partie de `eq/paquet-tuto-restes` (c52cdeeb, puis fb07d07e fusionné).

## Ce qui change
- `ui/AppRoot.kt`, `WithPartHeader(chipSaysPart)` : en mode Pro, pendant un tuto, la ligne « Partie : A » sous les puces
  Sons disparaît (la puce « A ▾ » de la barre du haut nomme déjà la partie ; une note de partie reste affichée).
  Sa hauteur revient à la grille.
- Test neuf `rhythm/RhythmHeadTutoTest` (de ; téléphone 360 dp, 200 %, Pro, techno ch. 3) : au moins une case
  entière de la grille au-dessus du panneau du tuto dès l'arrivée (rouge avec l'ancien AppRoot, vert après).

## Mesures (Tour9TutoSweepScreenTest, techno ch. 3)
| cas | avant | après |
|---|---|---|
| ja phone360 200 Pro | 0 case | 8 cases, rognées (bord du panneau) |
| fr phone360 200 Pro | 0 case | 8 cases, rognées (bord du panneau) |
| de phone360 200 Pro | 0 case | 8 cases entières |
| ar phone360 200 Pro | 0 case | 0 case (bloqué, voir plus bas) |

Balayage final (tuto-sweep.sh) : 1 grave (grille-cachee ar phone360 200), 0 grave neuf ; rejeu t9-d02 3/3 ; selftest vert.
Captures : en fr et ja, la bulle « Clap · Encore 3 cases en pointillé ici » (deux lignes, `tuto/TutoPanel.kt`, hors lot)
prend la place, et les cases restent coupées au bord du panneau : « tenté », pas « corrigé ». Le balayage compte une case
coupée comme visible (le test du lot, non : relecture neuve).

Les 9 « amenee-ratee » (pliable surtout) sont les mêmes avant et après : défaut du banc, hors lot.

## Restes
- Arabe 200 % sur 360 dp : la barre du haut, la bande du tempo (« 132 BPM » et « ? ») et les puces Sons à deux lignes
  vont à elles seules jusqu'au panneau replié du tuto ; il ne reste aucun pixel pour la grille. La réparation est dans
  `ui/UnderTopBar.kt`/`ui/PlayStrip.kt` (bande du tempo) ou `ui/AppSpaces.kt` (puces), ou le panneau du tuto : hors
  fichiers du lot.
- S-g21 (pastille de volume vs cible du style) : le projet du tuto n'a pas de style (`startTuto` : `TutoTarget.blank()`
  ou `Project(name = "")`), donc la cible tombe à −9 LUFS pour tous. La pastille et l'export lisent
  `LoudnessTargets.of` (`MasterLoudness.kt`, `LoudnessTarget.kt`, `ShareSheet.kt`, hors lot). Poser le style dans
  `startTuto` changerait le Guide, la suite d'accords et l'acid pour les 37 tutos. Piste : le style dans
  `TutoTarget.blank()` (zone tuto) ou une cible de style dans project-model.
