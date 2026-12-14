# ECOUTE-V29 : pourquoi Techno et Pop sonnent mal dans « Moteur seul » (MS29-01)

Lot : ECOUTE-V29, branche `eq/ecoute-v29`. Code mesuré : 659118b87 (BenStudio Test v29).
La HEAD de la branche ne change rien sur `engine/`, `scripts/bench/moteur-seul.py`
ni `app/src/benTest/.../MoteurSeul*.kt` (`git diff --stat 659118b87 HEAD` vide).

## En une phrase pour Benjamin

Dans « Moteur seul », tous les vrais sons (kick, batterie, échantillons) sont remplacés
par un son de test (un bourdon avec du souffle, à une hauteur qui n'a rien à voir avec le morceau) : c'est ça
qui sonne mal, pas le moteur ; avec les vrais sons, les mêmes morceaux sonnent propre.

## Cause

`MoteurSeul.kt` (ligne 311) charge chaque ligne SAMPLE du fichier figé avec
`MoteurSeulSons.synth(graine, images, canaux)` : un triangle qui décroît, plus 30 % de
bruit blanc, de période fixe `60 + (sid*53) % 400` échantillons (hauteur tirée de l'id,
sans lien avec la tonalité). Ce son est posé sur chaque pad qui a un son (ligne 449,
`setPadSample`), le pad 0 (kick) compris, et sur chaque TRACKSAMPLE rempli (techno 0 et 1,
pop 0 et 1 ; aucun en acid). Les autres lignes PAD valent 0 (voix du moteur).
Le banc Linux (`moteur-seul.py synth`) fait le même son, donc le banc l'entend aussi :
ce n'est pas le banc qui trompe, c'est le contenu des morceaux.

- Techno : le kick devient un bourdon vers 390 Hz (à -1,9 dB sous le mix, il domine).
- Pop : la piste d'échantillon 0 devient un bourdon bruité de 2 s vers 202 Hz, hors
  tonalité (-3,1 dB) ; cinq pads deviennent du souffle (centroïdes 1,7 à 2,5 kHz).
- Acid techno passe : moins de remplaçants, peu bruités ; son kick de remplacement
  (vers 232 Hz) fait presque tout le mix et l'acid sonne ainsi de toute façon.

Les chiffres du rapport du téléphone (0 coupure, 0 NaN, crête ≤ -1,2 dBFS) sont justes :
le son est propre au sens technique, c'est le matériau qui est laid.

## Mesures (banc, commandes figées, 40 s)

`scripts/bench/moteur-seul.sh` : RÉUSSI, identique à la référence, 0 glitch, 0 non fini.

| Rendu | Niveau | Platitude spectrale | < 120 Hz | > 8 kHz |
|---|---|---|---|---|
| Techno, sons de remplacement | -20,1 dB | 0,009 | 25,8 % | 4,9 % |
| Techno, vrais sons (live-bench) | -12,1 dB | 0,000 | 69 % | 0 % |
| Pop, sons de remplacement | -17,5 dB | 0,079 (bruité) | – | 6 % |
| Pop, vrais sons (live-bench) | -14,2 dB | 0,005 | – | 0,1 % |
| Acid, sons de remplacement | -23,2 dB | 0,001 | – | – |
| Acid, vrais sons (live-bench) | -17,6 dB | – | – | – |

Part de chaque son de remplacement (on le met à zéro, on mesure la différence) :
techno PAD 0 -1,9 dB, PAD 3 -4,6 dB, PAD 10 -7,5 dB ; pop TRACKSAMPLE 0 -3,1 dB,
PAD 0/2/3/4/5 de -11 à -17 dB ; acid PAD 0 -0,3 dB, PAD 5 -11 dB.

Preuve sans les remplaçants : les mêmes commandes avec PAD → 0 (kit du moteur) donnent
techno -12,5 dB avec 84 % sous 120 Hz, pop -14,3 dB. `scripts/live-bench.sh --styles
techno,acid_techno,pop --seconds 40` (vrais sons du kit) : RÉUSSI, autotest compris,
trois « ok », 0 alerte. Mêmes commandes à deux près (10668 contre 10670 pour techno).

## Ce qu'il faut corriger (hors de ce lot)

Fichiers : `app/src/benTest/java/com/pocketstudio/bentest/MoteurSeulSons.kt`,
`scripts/bench/moteur-seul.py` (synth), `engine/bench/data/moteur-seul/reference.tsv`,
`MoteurSeulMorceaux.kt` (régénéré par `scripts/bench/moteur-seul.sh embed`),
`app/src/test/java/com/pocketstudio/bentest/MoteurSeulTest.kt` (sha256 de chaque son).
Pour la piste « pads au kit du moteur » : aussi les trois `.pslive` de
`engine/bench/data/moteur-seul` (lignes PAD et TRACKSAMPLE) et `freeze()` de `moteur-seul.py`.
Pistes : laisser les pads au kit du moteur (sample 0) ; ou fabriquer un remplaçant
selon le rôle (kick grave qui descend, caisse courte, charleston bref, nappe accordée).

Écoute avant-après : page Artifact privée (url dans le message au chef), aucun audio dans git.

## Correction (suite du lot, 2026-12-10)

- MS29-01 fait (2d813af7 rouge, 7dc04a15 vert) : Moteur seul charge les vrais sons de
  l'appli. Chaque son des commandes figées est un son par défaut de l'appli (désigné par
  les 16 premiers chiffres de son sha256) ou une voix du kit du moteur (rendue sur le
  téléphone comme dans la bibliothèque de sons). Le son de remplacement (triangle + bruit)
  n'existe plus. Kick inchangé. Aucun audio ni nom de pack dans git.
- Commandes régénérées par `scripts/bench/moteur-seul.py` : les quatre sons de l'acid jamais
  posés sur un pad sont retirés ; le son 26 de la pop, inconnu au gel, reçoit à la main la
  première nappe par défaut (flac 849a64dbf97ec107).
- MS29-04 et MS29-06 faits (f1b24541 rouge, 00c85c13 vert) : la version vient du versionName
  de l'appli ; l'entête du tableau nomme ses 21 colonnes, sans doublon.

| Morceau | Niveau avant | Niveau après | Alertes (40 s, live) |
|---|---|---|---|
| Techno | -20,2 dB | -11,8 dB | 0 |
| Acid techno | -23,2 dB | -11,0 dB | 0 |
| Pop | -17,0 dB | -11,2 dB | 0 |

`scripts/bench/moteur-seul.sh` : identique à la nouvelle référence. Tests : MoteurSeulTest
13/13, MoteurSeul2Test, 3Test, 4Test verts. Écoute avant-après : page Artifact privée
(url dans le message au chef).

Relecture neuve : rien de grave. Restes mineurs (non corrigés) : aucun test JVM ne compare
les octets des sons chargés sur téléphone à ceux de Linux ; `defaut` ne vérifie pas le taux
d'échantillonnage décodé ; renommage du cache non vérifié ; un son absent arrête la passe
avec un message (pas de plantage).
