# Tour 10 — banc « BenStudio Test » (lot T10-BENTEST)

Branche `eq/tour-10-bentest`, partie de `ccr-80af1a1b-mn0wec`. Sha final : voir le message « fini » au chef (ce fichier est le dernier commit).

## Contrôles des correctifs (point 1)

Chaque contrôle joue la phrase d'acceptation sur les vrais écrans (`ScenariosTour10.CONTROLES`, groupe « Correctifs du tour 10 ») et pose un feu :
vert = vérifié ; rouge = la phrase est fausse (avec les étiquettes de l'écran au moment du rouge) ;
gris = pas mesurable sur ce téléphone (bouton absent, pas en grande police, pas une tablette, pas en français).

| Défaut | Contrôle | Ce qui est lu |
|---|---|---|
| SON-1 | `t10_fix_son_1` | 10 départs-arrêts, aucun décrochage, ni NaN |
| SON-3 | `t10_fix_son_3` | tampon plus grand après le style lourd, puis revenu à sa taille (gris s'il n'a jamais grandi) |
| T10-CPU (×9) | `t10_fix_t10_cpu_<style>` | phonk, liquid dnb, reggaeton, industrial techno, drill, deep house, jungle, grime, jump up : pire bloc < 100 % |
| T10-PAD6 | `t10_fix_t10_pad6` | crêtes des pads des rangs 4, 5 et 6 remplis : le dernier sonne, à au moins 25 % du plus fort voisin |
| F131 | `t10_fix_f131` | Retour ferme la feuille avant de quitter l'écran |
| MISC-23 | `t10_fix_misc_23` | pas de tuile Recette en Simple |
| mo26 | `t10_fix_mo26` | ni Hz ni dB en Simple |
| mo9 | `t10_fix_mo9` | aucun mot anglais (Solo on, Mute, Undo, Redo) |
| mo4 | `t10_fix_mo4` | « projet » nulle part sauf « Mes projets », « (.zip) » et la liste vide |
| mo5 | `t10_fix_mo5` | « Partager » partout |
| MISC-17 | `t10_fix_misc_17` | jamais « tuto Facile » |
| MISC-05 | `t10_fix_misc_05` | le choix du mode se ferme |
| G-2 | `t10_fix_g_2` | reprendre en paysage |
| mo11 | `t10_fix_mo11` | titre et Défi du Live |

Accueil (point 3) : bouton « Contrôler les correctifs » (`bentest_correctifs`) et le texte « Correctifs : n vérifiés, m à revoir » (`bentest_correctifs_compte`).

## Non contrôlables par le robot (et pourquoi)

- Placement, débordement, coupure du texte (le robot ne voit ni les bords ni les « … ») : LIVE-200, G-1, G-3 à G-6, mo1, mo6, mo7, mo10, mo12 à mo25, MISC-04/06/07/10/11/12/13/16/19/20/21/22, A4-*, T3 à T17, F105 à F107, V10, V10b, T35, F115.
- Couleurs (le robot ne lit pas les couleurs) : T5-DEFI-COULEURS, mo2, mo3, N23.
- MISC-14 (« Audio » sans « ‹ ») : le texte « ‹ Audio » n'existe plus nulle part, le contrôle serait vert d'office ; retiré.
- T10-PAD6, en partie : le robot compte les pads remplis, pas leur numéro ; il compare le 6e rempli à ses voisins, pas forcément le pad n° 6.
- Animations, revues, journal, banc : ANIM-*, REV-*, JT-1, B1 à B12, BANC-*.
- Son vu seulement à l'oreille ou sur un autre chemin : T10-M4A, T10-LOFI, T10-OPENSL, SON-2 (déjà « latence »), SON-4 (téléphone de Benjamin).
- Autres : R205, D17, N18, étapes profondes du tuto, mo8 et MISC-24 (autres langues).

## Nouveaux scénarios (point 2)

39 scénarios neufs (`ScenariosTour10.NEUFS`, groupe « Tour 10 »), aucun geste déjà joué par la liste existante, chacun avec un oracle précis :

| Niveau | Nombre | Zones |
|---|---|---|
| curieux | 8 | Aide, tutos, pads, Partager, lecture, Simple, mots, grande police |
| débutant motivé | 7 | Mes projets, tempo, Mix, Simple, Aide, tutos, grande police |
| moyen | 8 | Retour, rotation en jouant, Simple, tempo, choix du mode, reprise, mots, tutos |
| confirmé | 8 | 20 départs-arrêts, charge neurofunk et hard techno, paysage, Simple, Partager, Défi, tablette |
| pro | 8 | jungle 30 s, tablette couchée, grande police ×2, Retour en chaîne, 50 départs-arrêts, reggaeton couché, mots partout |

## Preuves

- Tests ciblés : `Tour10BenTestTest`, `RetestTest`, `RetestCandidatsTest`, `ScenariosTest`, `ScenariosVraisEcransTest`, `ToutTesterTest`.
- `scripts/bench/selftest.sh` vert.
- Relecture neuve faite ; ses remarques corrigées (faux rouge de mo4, feu du scénario délégué relu, rouge imprévu, attente après rotation, tampon qui doit d'abord grandir, MISC-14 retiré, pad 6 comparé à ses voisins).
