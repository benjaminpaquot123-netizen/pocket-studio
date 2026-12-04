# Tour 14 : testeur-compositeur, TRAP (mode Simple, débutant motivé)

**Code testé : d90274353** (branche eq/rapport-v16). Siège : `docs/audits/ultra/sieges/tour-14/trap/lotA/a/` (rapport du siège, journal, traces texte ; captures PNG gardées hors de git).

Self-test du banc avant de compter : `scripts/bench/selftest.sh` vert (320 verts, 0 rouge, 104 sautés).

## Déroulé

- Un siège « débutant motivé », mode Simple, style Trap, 208 gestes, fin normale.
- Morceau : Intro 8, Couplet 16, Refrain 16, Couplet 16, Refrain 16, Pont 8, Refrain 16, Fin 8 mesures, à 140 BPM, soit 2:58.
- Batterie en 5 scènes : couplet (kick, 808, clap, charleys en croches avec roulements), refrain (couplet + charley ouvert), pont (sans kick), fin (un 808 et des charleys à la noire), intro (charleys seuls avec roulement).
- Mix simple : 808 +3, charley ouvert −2. Export m4a retrouvé dans Musique › BenStudio (2:58).
- Écoute : le projet du siège rejoué en entier par `scripts/real-projects.sh` (ps_live, le chemin du téléphone, puis l'export), puis `ps_render --as-app`.

## Oracle

| Promesse | Résultat |
|---|---|
| 1. Morceau de 3 min avec intro, couplets, refrains, pont, fin | tenue (2:58, 8 passages) |
| 2. Mix simple | tenue (deux réglages de volume) |
| 3. Export retrouvé | tenue (m4a 2:58) |
| 4. Sons propres au trap (808, caisse trap, roulements) | **non tenue** : pas de vraie caisse trap, kit à 5 sons (voir N1, #17) |

## Limites du banc (à lire avant les mesures)

- Le banc (Robolectric) ne décode pas le FLAC : chaque son des packs y devient une note douce à 220 Hz de même durée. Le rendu « tel quel » du banc ne permet donc pas de juger le timbre, seulement le temps, les niveaux relatifs et la stabilité.
- Pour écouter de vrais timbres, j'ai remis à la main, hors de l'appli, les sons du pack par défaut du style Trap dans une copie du projet, puis rejoué. Ce rejeu **n'est pas fidèle** : son flux de commandes n'a plus aucune ligne `SAMPLE` et ses 16 pads pointent tous vers l'échantillon 0 (`PAD n 0`, contre `PAD n n+1` dans le rendu du banc). Les niveaux de ce rejeu ne comptent donc pas comme défaut.
- Le MP3 vient de ce rejeu : timbres proches, niveaux à confirmer sur le téléphone.

## Connus revus (déjà dans la liste, pas recomptés)

| # | Constat du siège |
|---|---|
| #17 | Kit Trap générique : pas de vraie caisse trap. Renforcé par N1. |
| #145 | « Tous les pads » montre les anciens noms. |
| #22 | La feuille « Ta prise » pousse la grille ; les touches tombent à côté. |
| #120 | Une partie ajoutée arrive en « ×1 · 1 mes. ». |
| #130 | « Monter » ne déplace que d'une case et ferme la feuille (environ 13 gestes pour ranger la forme). |
| #192 | « ⚠️ La basse et le kick se gênent. » coupé en bas du Mix. |
| #29, #40 | Revus : non reproduits ce tour (champ de recherche, ✕ de la feuille d'un pas). |

## Défauts nouveaux

### N1. Le kit Trap promet 16 sons mais n'en a que 5 (gêne)
- **Constat** : par comparaison des longueurs exactes des sons chargés, les 16 pads du kit Trap ne portent que 5 sons différents. Clap 3, Caisse 2 et Clap jouent le même clap ; Charley ouvert et Crash le même charley ouvert ; Tom grave, Tom médium, Tom aigu, Rim, Cowbell, Maracas, Conga et Tambourin le même son de percussion. Le 808 vient d'un autre style.
- **Acceptation** : « Dans le kit Trap, chaque pad au nom différent sonne différemment ; un pad “Tom” sonne comme un tom, un pad “Crash” comme une cymbale. »
- **Rejeu** : Nouveau morceau › Trap › pads › toucher Tom grave, Tom aigu, Cowbell, Conga à la suite : même son.
- **Capture** : siège `lotA/a`, écran des pads (traces `screen-*.txt` du kit).
- **Fichiers probables** : `M/SoundPacks.kt`, `M/PackCatalog.kt`, `A/rhythm/PadSamples.kt`, `scripts/packs/` (recette du pack Trap). Complète #17.

### N2. Mot faux sur un pad : « Claquement de mains 3 » (gêne)
- **Constat** : le nom long d'un pad affiche « Claquement de mains 3 » alors que le kit n'a qu'un clap et que le mot courant est « Clap ».
- **Acceptation** : « Les noms des pads sont courts et justes (Clap, Caisse, Charley), sans numéro quand il n'y a qu'un seul son de ce type. »
- **Rejeu** : kit Trap › « Tous les pads ».
- **Fichiers probables** : `M/SoundPacks.kt`, `M/i18n/I18n.kt`.

### N3. « 5 parties » affiché pour un morceau de 8 passages (gêne)
- **Constat** : le Morceau compte les parties différentes (5) alors que l'utilisateur voit et a rangé 8 passages ; le débutant croit avoir perdu 3 parties.
- **Acceptation** : « Le compteur du Morceau dit ce que je vois : “8 passages · 5 parties différentes”, ou seulement le nombre de passages. »
- **Rejeu** : construire Intro, Couplet, Refrain, Couplet, Refrain, Pont, Refrain, Fin › onglet Morceau.
- **Fichiers probables** : `A/session/SessionScreen.kt`, `M/SongTimeline.kt`.

Total neuf : **0 bloquant, 0 grave, 3 gênes.**

## Hésitations (non comptées)

- **Intro très basse** : dans le rejeu aux sons remis à la main, l'intro (charleys seuls) reste vers −50 dBFS pendant environ 14 s et le direct lève 12 alertes « silence ». Ce rejeu n'est pas fidèle (pads sans échantillon, voir Limites). À vérifier sur le téléphone : « l'intro de charleys seuls s'entend clairement ».
- **Refrain = couplet** : corrélation 0,99 à 1,0 et même niveau ; le refrain n'ajoute que deux charleys ouverts. C'est le choix du siège, mais l'appli ne propose rien pour faire monter un refrain en mode Simple.
- **Son mono** : corrélation 1,0 sur tout le morceau ; aucun placement gauche/droite par défaut dans le kit.

## Audio

Direct (ps_live, rendu du banc, tout le morceau) : **OK, 0 alerte sur 180 s**, 0 allocation, 0 craquement. (CPU hors champ.)

Export du banc : 178,3 s, −12,9 LUFS, crête vraie −4,56 dBTP, LRA 5,1.

Niveau par partie (RMS, rendu du banc) :

| Intro | Couplets / Refrains | Pont | Fin |
|---|---|---|---|
| −27 | −14,7 | −15,8 | −19,8 |

Pas de fondu, de saut ni de saturation dans le direct du banc. Kick présent et lisible (crêtes sous 100 Hz à −5 dB sur les temps). Le 808 ne bave pas : il s'éteint entre les coups (enveloppe sous 100 Hz : −5, −13, −28 puis −43 avant le coup suivant).

Rejeu aux sons remis à la main (non fidèle, pour l'oreille seulement) : −13,3 LUFS, crête vraie −1,2 dBTP, LRA 1,7 ; grave dominant, charleys bas dans le mix.

**MP3** (page Artifact privée) : https://claude.ai/artifact/NTRJ1otpGJPrvWqDaPCRvD

## Ce qui sonne bien

- Direct stable sur les 3 minutes : aucune alerte, aucun craquement, aucune allocation.
- Roulements de charleys nets (doubles et triples croches) et bien calés.
- Le 808 est court et propre, il ne bave pas sur le kick suivant.
- Durée tenue, forme complète construite par un débutant, export retrouvé du premier coup.

## Liste triée par zone

| Zone | Défauts |
|---|---|
| Sons et packs (kit Trap) | N1 (gêne), N2 (gêne), #17, #145 |
| Morceau / Structure | N3 (gêne), #120, #130 |
| Pads et feuilles | #22 |
| Mix | #192 |
| À confirmer au téléphone | intro de charleys très basse (hésitation) |
