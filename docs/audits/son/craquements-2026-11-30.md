# Craquements (rapport de Benjamin) : mesures du 2026-11-30

Branche `eq/son-craquements`. Banc réparé : `ed6a9ef4` (avec les packs, le banc attendait des
sons qui ne finissaient jamais de charger, car l'horloge principale de Robolectric restait figée ;
rouge avant : « waited too long for the sounds of trap », vert après : trap enregistre et joue).

## Ce qui a été mesuré (live-bench, 120 s, avec les 68 packs, tête contre d87dea73)
- Détecteur du banc (marche > 0,3) : 37/37 styles sans alerte.
- Détecteur fin (dérivée seconde, blocs de 10 ms) : mêmes pics avant et après sur les 15 styles
  comparés (les 9 styles à voix + industrial_techno, disco, acidcore, neurofunk, dubstep, riddim).
  Il n'y a pas de pic nouveau à un niveau audible : disco passe de 40 à 159 pics, mais ils sont minuscules (0,011) ;
  les pics du phonk sont aux mêmes instants avant et après (bord d'une onde en dents de scie).
- Pistes jouées seules (trap, phonk, house, deep_house) : les pics restants sont des attaques
  de charley ou de clap, pas des coupures.
- Processeur (×3 pour un téléphone lent) : moyenne 4 à 12 %, aucun dépassement soutenu.
  Les seuls décrochages sont 1 à 3 blocs (lofi, afro_house, afrobeats).
- Moteur C++ : rien n'a changé depuis le 2026-11-20, sauf le bruit des batteries (`ps_rand`,
  le 2026-11-30).

## Conclusion
Les craquements ne se reproduisent pas dans le rendu. Pistes restantes, côté téléphone seulement :
sortie AAudio (blocs perdus, taux de 44,1 kHz imposé par l'appareil, Bluetooth), charge réelle
du processeur, ou appli en arrière-plan. Il faut le journal de l'appli au moment du bruit.
