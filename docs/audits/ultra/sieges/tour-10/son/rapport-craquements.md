# Tour 10 — testeur son : craquements (auto-tests)

**Code testé : `af1fad5cb3d73d094a38a02d9b0ecde6359bd3a9`** (origin/ccr-80af1a1b-mn0wec), 2026-12-01.
Rôle : testeur son, aucun siège IA libre, aucun code de l'appli lu pour juger ni modifié.

## Résultat en une ligne

**0 grave, 1 moyen.** Aucun craquement, clic, saturation, NaN ni coupure involontaire trouvé sur les 37 styles
joués comme sur le téléphone, ni pendant les gestes rejoués (tempo, mute, solo). Le seul point : la marge
processeur de `liquid_dnb` est mince sur un petit téléphone.

## Ce qui a tourné

| Étape | Commande | Résultat |
|---|---|---|
| Banc vérifié d'abord | `scripts/bench/selftest.sh` | vert : 389 verts, 0 rouge, 163 sautés |
| 37 styles, chemin réel | `scripts/live-bench.sh` puis `ps_live --seconds 150 --wav` | 37/37 sans alerte (NAN, CLICK, SILENCE, FADE, GAIN : aucune) |
| Processeur du thread audio | `JOBS=1 scripts/cpu-bench.sh --cmds <cmds> --styles … --seconds 150 --runs 2` | tous « ok » ; voir défaut M1 |
| Gestes pendant la lecture | copie des `.pslive` avec, après le 3ᵉ changement de partie : tempo +15 %, mute basse, démute, solo batterie, fin du solo, tempo d'origine (≈ 4 s) | 37/37 sans alerte, aucun clic neuf |
| Détecteur de discontinuités (2ᵉ différence, hors attaques) | script d'analyse sur les rendus | les candidats se répètent à la mesure (attaques musicales), aucun saut isolé |

Limites (non couvert par le banc) : changement de style, ajout ou suppression de partie pendant la lecture et
export pendant la lecture ne s'enregistrent pas dans un `.pslive` ; ils ne sont pas rejoués ici.

## Mesures par thème

- **Saturation / limiteur** : crête de 0,871 à 0,875 (≈ −1,2 dBFS) sur les 37 styles, 0 échantillon au-dessus
  de −0,1 dBFS, aucun dépassement. Réduction maximale du limiteur : de −0,2 dB (lofi) à −9,0 dB (riddim),
  −7,8 dB (dnb), −7,5 dB (tech_house), −7,4 dB (house). Pas de pompage entendu dans la courbe seconde par seconde.
- **NaN** : aucun (colonne `non_finite` à 0 partout).
- **Coupures de 100 ms** (afro_house 63,5 s et 126,5 s ; amapiano 69,1 s ; afrobeats 37,1 s et 110,2 s ;
  boom_bap 136,1 s ; uk_garage 109,7 s) : toutes juste avant le premier temps d'une section, au moment d'un changement de partie (courbe du
  morceau déjà pleine, fader à 0 pendant ≈ 0,4 s) : ce sont les « silences avant le drop » voulus par l'automation. dnb, dubstep, riddim : petits trous de 100 ms à
  quelques secondes d'écart, sur le rythme (breaks), courbe pleine, niveau de la seconde inchangé : musicaux.
- **Sauts de niveau** (plus de 9 dB d'une seconde à l'autre, courbe stable) : dubstep 57 s (−15 dB), riddim
  57 s (−12,9 dB), gabber 46 s (−10,4 dB) tombent dans les passages calmes (courbe à 0,28–0,38) ; les montées
  de +9 à +12 dB (boom_bap, grime, lofi, minimal, neurofunk, trap) sont les entrées de sections. Aucun saut
  sans raison musicale.
- **Kick** : présent dans tous les styles (bande 40–110 Hz de 7,6 à 31 dB au-dessus du médian des aigus à
  chaque temps). Les plus bas hors « kicks libres » : phonk 8,5 dB, gabber 8,7 dB, liquid_dnb 9,7 dB, cohérents
  avec ces genres (808 long, kick saturé, breaks). Rebond : pas mesurable proprement avec cet outil (la basse
  et la caisse claire tombent dans la même fenêtre) ; rien entendu de tel dans les rendus. Styles « kicks
  libres » : aucun craquement.
- **Processeur** : un premier passage en parallèle (machine chargée) montrait des pointes d'un bloc à 600 %
  sur acid_techno, acid_house et acidcore ; refait seul : pire bloc 15 à 17 %. C'était le bruit de la machine,
  pas le moteur.

## Défaut

### M1 — moyen — `liquid_dnb` : marge processeur mince sur un petit téléphone

- **Phrase d'acceptation** : « Sur un petit téléphone, liquid_dnb joue ses 2 min 30 sans aucun craquement,
  avec la même marge que les autres styles. »
- **Style** : liquid_dnb. **Instant** : pires blocs vers 93,6 s (96 trames) et 95,2 s (192 trames).
- **Mesure** (le plus rapide de 2 passages, seul sur la machine) : à 96 trames, moyenne 12,4 %, p99 19,7 %,
  p99,9 29,2 %, pire bloc 35,9 % du budget temps réel ; modèle téléphone ×3 : 7 blocs hors budget en 150 s,
  0 craquement entendu grâce à la réserve de 2 blocs. À comparer : techno 6,7 % / 21,3 %, riddim 8,8 % /
  24,3 %, afro_house 8,6 % / 26,9 %, acid_* ≈ 5 % / 16 %. Les passages seuls des autres styles (jump_up moyenne 13,8 %, dnb p99,9 32,8 %) sont du même ordre : les
  styles drum and bass sont les plus lourds, liquid_dnb en tête.
- **Risque** : sur un téléphone plus lent que le modèle, ou avec une autre appli en fond, ces blocs deviennent
  des craquements.
- **Reproduire** : `scripts/live-bench.sh --styles liquid_dnb --seconds 150` puis
  `JOBS=1 scripts/cpu-bench.sh --cmds build/live-bench/cmds --styles liquid_dnb --seconds 150 --runs 2`
  (rapport : `build/cpu-bench/report.md`, colonne « craquements ×3,0 »).

## Critique à l'aveugle

Un sous-agent neuf, qui n'avait rien écrit, a remesuré les points clés :
1. liquid_dnb : **en partie contredit, en plus grave**. Son passage seul : moyenne 14,4 %, p99,9 32,9 %, pire
   bloc 36,4 % (96 trames) et 43,5 % (192 trames) ; modèle ×3 : **60 blocs hors budget à 96 trames, 33 à 192**
   (contre 7 dans mon passage), toujours 0 craquement entendu. Le compte de blocs hors budget varie beaucoup d'un
   passage à l'autre : la marge est réellement mince. Gravité gardée à « moyen » (aucun craquement prouvé), à
   remonter si un vrai petit téléphone craque.
2. Pointes des styles acid = bruit de la machine : **confirmé** (acid_techno seul : moyenne 4,9 %, p99,9 9,3 %,
   pire bloc 21,5 % au démarrage, à 1 s).
3. Pas de saturation : **confirmé** (crête max 0,8745 = −1,17 dBFS, acid_house ; rien au-dessus de −0,1 dBFS ;
   aucun NaN).
4. Gestes sans clic : **confirmé** sur techno, house, trap (aucune alerte, aucune allocation ; le plus grand
   saut dans la fenêtre du solo, 0,41, est plus petit que les attaques de kick du morceau, 0,58 à 0,67).
5. Silences avant le drop voulus : **confirmé** sur afro_house (fader à 0 de 63,50 à 63,95 s, juste avant le
   pas 512, avec le changement de partie) ; ma formulation sur la courbe a été corrigée.

## Reproduire le tout

```
scripts/bench/selftest.sh
scripts/live-bench.sh --seconds 150                         # 37 styles, chemin réel
build/live-bench/tools/ps_live --quiet --seconds 150 --wav /tmp/x.wav build/live-bench/cmds/<style>.pslive
JOBS=1 scripts/cpu-bench.sh --cmds build/live-bench/cmds --styles liquid_dnb,acid_techno --seconds 150 --runs 2
```
Gestes : dans une copie du `.pslive`, après la ligne `WAIT swaps 3` et la suivante, ajouter
`WAIT ms 700`, `C 6 <bpm×1,15> 0 0`, `WAIT ms 900`, `C 21 1.0 <canal basse> 0`, `WAIT ms 600`,
`C 21 0.0 <canal basse> 0`, `WAIT ms 600`, `C 22 1.0 0 0`, `WAIT ms 700`, `C 22 0.0 0 0`, `WAIT ms 500`,
`C 6 <bpm> 0 0` (canal basse : ligne `META bass` du fichier), puis la rejouer avec `ps_live`.
