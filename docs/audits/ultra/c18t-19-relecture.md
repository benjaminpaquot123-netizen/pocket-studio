relu : 551bce716c2fd9ca7d87b767a9127c4c018ea12a

# Relecture neuve : C18T-19

Diff relu : `2d79c5515155..def8f9bf`, partie `engine/` (4 fichiers du cœur, 2 fichiers de tests), en deux passages : `21a936c1`, puis `21a936c1..def8f9bf` (`NoteTrack.cpp`, `Engine.cpp`, un test neuf). Mes sondes ont tourné hors du dépôt, sur la base et sur la tête. Les mesures marquées « 1er passage » datent de `21a936c1` : le code concerné n'a pas changé depuis, elles n'ont pas toutes été rejouées. « Saut » = plus grand écart entre deux échantillons voisins.

## Constats

Aucune régression bloquante ou grave.

1. **mineur, neuf (bien mieux que la base)** : `NoteTrack.cpp:14-41` (`followTempo`). Avec du **swing**, quand le tempo **accélère** entre la place droite d'un pas impair et son départ retardé, la note finit un peu après le départ de la suivante : elles se recouvrent, ou glissent si Glide est monté.
   - Cause : le séquenceur ramène le départ au début du bloc (`Sequencer.h:61`, `max(0, …)`). `grid = offset - late` tombe alors trop tard.
   - Mesure, un seul changement essayé à chaque place, blocs de 64, part des places touchées :

     | Changement | Tête | Base |
     |---|---|---|
     | 120→121 | 0 à 0,6 %, 30 échantillons au plus | 75 à 100 % des places dès qu'on accélère, jusqu'à 0,5 s |
     | 120→124 | 0,5 % au plus, 2,4 ms au pire | idem |
     | 120→140 | swing 0,3 : environ 2 %, 4,2 ms ; swing 0,6 : environ 4 %, 10,7 ms | idem |
     | 120→240 | 3,7 à 15,2 % ; 17,6 ms (swing 0,3), 37,5 ms (swing 0,6) | idem |

   - Ralentir : 0 %. À l'oreille, au pire endroit (120→140, swing 0,3, Glide 0,3) : 327,5 Hz au lieu de 329,6 (base 310,3).
   - Tempo remué sans arrêt entre 60 et 120 avec swing 0,3 ou 0,6 : beaucoup de notes glissent encore (344 à 1 032 sur 1 044 selon le cas ; base 432 sur 1 044 dans un des cas). À swing 0,6 le nombre peut dépasser la base, mais les retards sont bien plus courts (2 874 échantillons au plus, contre 60 000).
   - Piste pour un lot suivant (`Sequencer.h` était interdit à celui-ci) : donner à `NoteTrack` la vraie place sur la grille au lieu de la déduire. Le test neuf couvre le swing 0,3, mais pas cette place.
2. **mineur, neuf, extrême** : même endroit, **sans swing**. Sauts de tempo au hasard entre 40 et 300 BPM toutes les 20 ms : 97 notes sur 8 400 glissent (longueur 1), 6 échantillons de retard au plus (base : 2 055 sur 4 190, jusqu'à 196 015).
3. **mineur, neuf, limite acceptée** : `Engine.cpp:385` (SetTrackOn). Piste coupée puis rendue en moins de 4 ms environ : arrêt net. Saut 0,0745 dans le même bloc (base 0,0020), 0,0172 à 64 échantillons (base 0,0745), 0,0021 dès 192 ; le son seul fait 0,0012 (1er passage). Je n'ai pas vu l'appli envoyer les deux d'un coup. Noté dans `docs/decisions/c18t-19.md`.
4. **mineur, neuf, limite acceptée** : moteur Plaits rendu après suppression : son « Release » reste à 0 dans le cœur (0,108 contre 0,194 neuf). À la lecture, l'appli renvoie ce réglage (`RhythmViewModel.kt:1335`, `3219-3223`). Noté dans les décisions.
5. **mineur, neuf, négligeable** : `NoteTrack.cpp:97`. La dernière place de la file garde la durée de case : 127 notes longues à la fois au lieu de 128. La note de trop est écartée entière, rien ne reste coincé (300 demandées : 127 départs, 127 fins).
6. **mineur, préexistant** : une courbe sur « Unison » dépend encore de la taille des blocs (−0,4 à −1,3 dB, même chose sur la base ; 1er passage).

## Constats du premier passage et leur état

| Constat sur `21a936c1` | État sur `def8f9bf` |
|---|---|
| **grave** : après un changement de tempo, la fin d'une note liée ne tombait plus avec le départ de la suivante (+6 008 échantillons pour 120→60, −1 098 à +1 929 ailleurs) ; glissement parasite en ralentissant (310,9 à 312,4 Hz au lieu de 329,6) | **Corrigé**. Écart de +127 à +151, comme sans changement (+127), sur 7 trajets dont l'aller-retour dans une case. 329,6 Hz pour les 6 changements essayés avec Glide. Reste le constat 1. |
| **mineur 3** : couche rallumée (LayerOn = 1) pendant le fondu d'une piste supprimée | **Corrigé** (`Engine.cpp:319`). Saut 0,28655, le son seul fait 0,28680 (base 0,38051) ; bon aussi 64 échantillons après le début du fondu. |
| **mineur** : coupée puis rendue en moins de 4 ms | Reste, accepté (constat 3). |
| **mineur** : « Release » de Plaits | Reste, accepté (constat 4). |
| **mineur, préexistant** : « Unison » | Reste (constat 6). |

## Vérifié, phrase par phrase (base → tête)

| Phrase | Mesure |
|---|---|
| 1. remix-207, la chanson suit le morceau | Lu, et test du lot : rouge → vert. Pas de sonde à moi. |
| 2. remix-206, bout posé plus loin | Lu, et test du lot : rouge → vert. Pas de sonde à moi. |
| 3. moteur-22, piste coupée muette dès ▶ | Lu, et test du lot : rouge → vert. Pas de sonde à moi. |
| 4 et 5. moteur-23 et 24, bouts posés ou enlevés | Rafales de modifications toutes les 64, 128 et 480 échantillons : saut 0,5 → 0,0042 (1er passage). |
| 6. moteur-01, piste rendue sans reste | Reste entendu au retour 0,070 à 0,468 → 0. |
| 7. moteur-02, piste supprimée sans clac | Saut 0,064 à 0,357 → 0,0023 à 0,0227, égal à celui du son. |
| 8. moteur-03, pompe avec le kick décalé | Creux à −1 828 / +2 012 échantillons du kick → 68 à 92 après, comme sans décalage (92) ; ±40 ms, roulements, swing, blocs 64 et 512, à 44,1 et 48 kHz (1er passage). Kick décalé avec hasard et scène en attente : 116 échantillons au plus (base 1 804 à 2 036). |
| 9. moteur-11, courbes du synthé | Écart avec les blocs de 256 : −19,7 à −55 dB → −41 à −120 dB, pour 7 réglages et 5 tailles (1er passage) ; hors « Unison », constat 6. |
| 10. moteur-08, touche encore tenue | Silence → retour à 220 puis 110 Hz, toutes tailles de blocs ; 127 touches puis lâchées : rien de coincé (1er passage). |
| 11. moteur-04, tempo et note déjà partie | Fin de note : −35 873 échantillons au pire → +127 à +151. Exceptions : constats 1 et 2. |

- **Suites de notes liées, sans swing** : ±1 BPM, montée, descente, 60/120, 1 BPM par seconde, changement toutes les 20 à 50 ms, blocs de 1, 64 et 256, à 44,1, 48 et 96 kHz, longueurs 1, 2, 3, 8 et 9 : 0 glissement (base : jusqu'à 98 % des notes en montant).
- **Même hauteur, file presque pleine, pas local négatif** : aucune note sans fin. Pas négatif : fin exacte à 54 000 (base 46 000). L'arrondi vers le bas coupe une note 13 échantillons trop tôt au plus.
- **■ puis ▶ à un autre tempo, piste coupée puis rendue, scène en attente avec 120→100** : même résultat en blocs de 1, 64 et 256, bonne hauteur, un seul changement de scène.
- **Dernière place de `pending_`** : à la lecture, seul `followTempo` la lit et l'écrit. `advance` et `stop` restent sous `pendingCount_`, et `push` lui garde la place. Une durée périmée ne sert à rien : la file est vide à ce moment-là.
- **Thread audio** : aucun verrou, log ni appel JNI à la lecture ; aucune allocation mesurée pendant suppression et retour de 7 pistes. Premier bloc après suppression : 1 368 µs au pire pour 4 000 disponibles, puis environ 40 (machine de test, 1er passage).
- **NaN** : 60 s de tempo mouvant et toutes les courbes : aucune sortie invalide.
- **Tests honnêtes** : les 12 tests du lot sont verts sur la tête et rouges sur le cœur de la base. Le test neuf des notes liées est aussi rouge sur `21a936c1`.
- **Suite complète du moteur** : 465 tests verts et 12 échecs, tous dans `onsets_vs_aubio` (`analysis_tests.inc:119` et `:136`), parce que les sons de `app/src/test/resources` manquaient dans ma copie. Une fois en place, ce test rejoué seul est vert.

## Non vérifié

- Sons réels, multi-échantillons et GM pendant une suppression (aucun son installé dans mes sondes pour les moteurs 2 et 3).
- Chanson qui suit le tempo puis saut ; début de bout changé en lecture ; cellules du Remix ; roulements de batterie pendant un changement de tempo ; pompe à 96 kHz.
- Construction Android (`bit_cast` demande C++20 et un NDK récent : les deux sont réglés, à la lecture).
- `live-bench.sh`, la garde transverse, le self-test du banc et l'écoute sur téléphone.

Mise à jour du 2026-12-24 (PRÉPA-50) : `relu` passe de def8f9bf03 à 551bce716c. Ce n'est pas une nouvelle lecture du code : `git diff` entre les deux ne montre aucun changement hors `docs/` (seulement : `c18t-19-rapport.md`).

Verdict : 0 bloquant, 0 grave
