# BANC-REJEUX : 8 rejeux rouges sur 15 (2026-12-14)

Base : `d7cd66670` (intégration `ccr-80af1a1b-mn0wec`). L'appli n'a pas bougé depuis le paquet 19 (`42bf42ab`).

## Rouge (rejeu des 8 sur la base)

`scripts/bench/rejeu-defauts.sh` sur les 8 ids : les 8 échouent.

| id | où ça casse |
|---|---|
| t4-26-prise-clavier | pas 23 : `wizard_create` introuvable, l'écran dit « Étape 10 sur 11 » |
| t6-ec17-un-bout-courbe | pas 17 : `cut_song_*` refusé, « aucun point visible » (carte au-dessus de la zone vue) |
| t6-ga14-phrases-batterie | oracle « (Davul · 16 pad) » absent après « Vokali cümlelere böl » |
| t6-ha19-cases-panneau | pas 6 : `tuto_next_big` introuvable, l'écran montre « Suivant → » (`tuto_next`) |
| t9-75-kit | pas 4 : `tuto_next_big` introuvable, même écran |
| t9-d13-volume-cible-id | oracle « Klub · −8 LUFS » absent ; l'écran dit « Klub · −7 LUFS » |
| t9-d13-volume-cible-nl | oracle « Auto (stijl) · −9 LUFS » absent ; l'écran dit « Auto (Boom bap) · −10 LUFS » |
| t9-s17-glisse-pointille | le glissé 145,584 → 200,584 ne touche plus la grille ; le bouton dit « Faltam tocar 10 notas pontilhadas » |

## Causes et actions

(rempli au vert)
