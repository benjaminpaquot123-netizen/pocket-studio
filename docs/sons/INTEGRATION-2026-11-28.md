# Intégration des sons choisis — 2026-11-28

Branche : `eq/son-integration` (partie de `ccr-80af1a1b-mn0wec` @ 7a46fad1). Sauvegarde : `eq/sauvegarde-avant-sons-2026-11-28`.

## Ce qui entre
- Source de vérité : les « garder » de `docs/sons/CHOIX-PAGES-2026-11-28.md` (branche eq/choix-pages) ; un « bof » seulement quand son emplacement n'a aucun « garder » ; page Dubstep & DnB non notée : meilleur selon la mesure.
- Packs « sélection » (`sel_*`, construits par `scripts/packs/library_pack.py` depuis `scripts/packs/libraries.json`) : 286 sons, 45,8 Mo en FLAC 16 bits, 48 kHz.
  boom_bap 26, dnb 70 (pack renommé « Sélection Drum & bass »), drill 24, dubstep 14, edm 28, hard 1, house 23, lofi 16, pop 16, reggaeton 11, rnb 13, synthwave 8, techno 30, trap 6.
- Licences : CC0, Stability AI Community (mention « Powered by Stability AI » dans la Bibliothèque), synthèse maison, Surge GPL-3.0-or-later. Aucun son groupe B, aucun son acheté.
- Les recettes des styles (`scripts/packs/recipes/*.json` → `StyleRecipes.kt`) pointent ces sons ; les anciens packs restent dans le catalogue, donc les projets enregistrés retrouvent leurs sons.
- Correction : une référence `lib:<pack>:<slug>` retrouve maintenant le fichier `<kind>_<slug>_NN.flac` (PackRefs) ; cela répare aussi `voix_adlib`.

## Taille
- `app/src/main/assets` : 716 Ko avant, 716 Ko après (les packs ne sont pas dans l'APK, ils viennent de la release des packs).
- Packs complets (dossier de construction) : 54 Mo avant (sons-packs-6), 101 Mo après.

## Branches de préparation non fusionnées
`eq/son-prep-batterie`, `eq/son-prep-basses`, `eq/son-prep-synthes` ne sont pas fusionnées :
- elles mettent des WAV dans `app/src/main/assets/sons` (interdit : pas d'audio dans git, dépôt public, `test_no_audio_in_git`) ;
- taille (155 Mo pour les basses seules), sons décodés depuis du MP3 ;
- `eq/son-prep-synthes` n'est pas partie de 7a46fad1 : son écart efface 19 510 lignes (CLAUDE.md, ci.yml…).
Leurs manifestes ont servi de liste de contrôle : chaque « garder » est couvert par un son des packs sélection (synthés 158/158, batterie et basses : tous les garder ; boucles drill et DnB « bof » remplacées par drill-boucle-05 et drum-and-bass-boucle-05 ; phrase DnB par une phrase CC0). Les basses suivent les remplacements mesurés (reese dnb 02/05, sub 01/08, reese edm 06/05, phrase techno 03/07, sub 01/07).

## À faire par le chef
- Publier les packs en `sons-packs-7` (le TAG de packs.yml n'est pas touché ici) ; garder les branches eq/ des sources.
- Styles sans nouveau son mélodique : phonk, jersey_club, acidcore, disco, amapiano.

## Écoute
Avant/après par style (live-bench + ps_live, 40 s avant, 1 s de pause, 40 s après) : page « Musiques recréées — nouveaux sons ». Le « avant » joue les packs sons-packs-6.
