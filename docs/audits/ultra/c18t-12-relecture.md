relu : 2d79c5515155d204c2011714e16b706adcad02f8

# Relecture neuve : C18T-12

Diff relu : `a24df7324..8b78fdd11` (6 fichiers du cœur, 2 fichiers de tests, tous permis par la fiche). Chaque mesure a été faite sur la base et sur la tête, avec les mêmes sondes, hors du dépôt. « Saut » = plus grand écart entre deux échantillons voisins, divisé par celui du son lui-même (1 = aucun clac).

## Constats

Aucune régression bloquante ou grave.

1. **mineur, préexistant, voisin de la phrase 2** : `Mixer.cpp:1209-1213` et `1254`. Un « Lancer » en cours quand ▶ est redonné **sans ■ entre les deux** ne dure pas un temps.
   - Cause : `setClockRunning` sort tout de suite si l'horloge tourne déjà, donc `endStep` garde le pas de l'ancienne lecture.
   - Mesure (base = tête), ▶ redonné 2 pas après le lancer : lancer au pas 8, 3,5 temps ; au pas 40, 11,5 temps ; au pas 200, 51,5 temps.
   - Portée : les appels de l'appli que j'ai lus (`RhythmViewModel.kt`) passent par ■ ou partent de l'arrêt. Le commentaire de `Engine.cpp` cite un Start MIDI reçu en lecture ; ce chemin n'a pas été joué. À noter pour un prochain lot.
2. **mineur, préexistant, hors de la phrase 8 (qui parle de lâcher)** : `LiveEffects.cpp:313-321`. **Rappuyer** sur le frein pendant sa remise en route claque encore : `startBrake` déplace la tête d'un coup.
   - Grille 1/16 (réglage par défaut), 48 kHz, reprise sur un temps : saut 46, 62 et 41 en rappuyant 1, 2 et 3 pas après le lâcher. Avec le réglage de reprise juste en dessous (`BrakeRestart` 2) : 50 à 1 pas. Base et tête identiques.
   - Sans grille, rappuyer 4 ms après le lâcher : 23 à 35 à 44,1 et 48 kHz (base 27 à 32), 41 à 63 à 96 kHz (base 59 à 63).
   - Les autres cas de ce geste sont réparés par le lot (19 → 1,0 à 1,4).
3. **mineur, neuf** : `ExtraEffects.cpp`, `TapeStop::process`. Avec le retour le plus court, le son qui meurt s'ajoute à la musique qui revient. La crête monte jusqu'à 1,23 fois le son (+1,8 dB) pendant quelques dizaines de ms au plus ; la base restait à 1,00 mais claquait (saut jusqu'à 135). Avec le retour à mi-course : 1,00.
4. **mineur, neuf, voulu** : `ExtraEffects.cpp`, `Distortion::process`. Un type tourné pendant un fondu attend sa fin (100 ms), donc le son suit le bouton avec ce retard. Pendant les changements continus, le coût passe d'environ 0,4-0,5 % à 1,0 % du temps réel par effet (machine de test). Au repos, pas de surcoût mesurable.
5. **mineur, neuf, inaudible** : `DriveShaper.h`. Après un `reset()` en plein son, la distorsion de type 0 n'est plus identique bit à bit à la base : écart de 1e-5 au plus (environ −100 dB), sur 0,3 à 3 % des échantillons. Aucun écart relevé sans `reset()`.
6. **mineur, tests** : les dix tests tournent seulement à 48 kHz et ne couvrent ni la taille des blocs ni les constats 1 et 2. Mes sondes à 44,1 et 96 kHz n'ont rien montré de plus.
7. **mineur, dette déclarée** : `Mixer.cpp:11-31`. Les dosages des filtres de retour et de « Grave en mono » sont rangés dans des champs inutilisés de la tranche du master. À la lecture, aucun autre chemin n'écrit ces champs. Le choix est noté dans `docs/decisions/c18t-12.md` (pas encore commité lors de ma lecture).

## Vérifié, phrase par phrase (base → tête)

| Phrase | Mesure |
|---|---|
| 1. « Tout couper » et ■ | Pad retapé 2 ou 3 fois : 0,40 → 0,00000 ; 8 fois : 0 des deux côtés. La commande moteur ■ seule laisse sonner les pads (0,40, base = tête), mais le ■ de l'appli envoie aussi « Tout couper » (`RhythmViewModel.kt:10763`) : la phrase tient. |
| 2. « Lancer » juste avant ▶ | Encore ouvert à la fin de l'essai (2,5 s) → 0,98 à 1,00 temps ; blocs 1, 64 et 512, à 44,1 et 48 kHz. Écrit au pas 0 sans grille : 3,75 → 0,99 temps. |
| 3. Type de distorsion | Crête sur la plus forte des deux positions tenues : 7 à 130 fois → 1,22 fois au pire. Tous les couples de types, drive tourné en même temps, 12 changements en 0,24 s, à 44,1, 48 et 96 kHz. |
| 4. « Douceur » | Bouton remué sans arrêt : +37 dB → +0,34 dB au pire au-dessus de la crête tenue. |
| 5. « Couleur » | Saut absolu 0,56 à 0,60 → 0,0035 à 0,0077, égal à celui du son ; allers-retours de 2 à 17 ms compris. |
| 6. Auto-pan | 4 vitesses, 4 attentes avant ▶ : le niveau à gauche variait de 0,002 à 0,59 → même côté à chaque fois. Pas de clac à ▶. |
| 7. Arrêt de bande | Saut jusqu'à 135 → 1,1 au pire ; 24 réglages, aux 3 fréquences. |
| 8. Frein lâché tôt | 27 à 64 → 1,0 à 1,4 ; avec et sans reprise, grille et sans grille, aux 3 fréquences. |
| 9 et 10. Retours, « Grave en mono » | 39 à 218 → 0,8 à 1,0 ; 9 bascules rapprochées, blocs 1 et 512, à 44,1 et 96 kHz. |

- **Réglages non touchés** : saturation, écrêteur (« Douceur » fixe), distorsion, arrêt de bande tenu, macros et moteur complet (envois, filtres de retour, auto-pan, distorsion, écrêteur) sont identiques bit à bit à la base, hors constat 5.
- **Taille des blocs** : moteur complet identique bit à bit en blocs de 1, 37, 64, 256 et 512, ce qui couvre direct contre export pour ce morceau de sonde. L'export lui-même n'a pas été rendu. Distorsion, arrêt de bande et « Couleur » en pleine transition : même résultat aux 5 tailles.
- **Remise à zéro et NaN** : distorsion remise à zéro en plein fondu = effet neuf (écart 0). Distorsion et arrêt de bande ressortent finis après des NaN et des infinis.
- **Thread audio** : à la lecture du diff, aucune allocation, aucun verrou, aucun log, aucun appel JNI.
- **Tests honnêtes** : les dix sont rouges sur le cœur de `a24df7324` et verts sur la tête.
- **Suite complète du moteur** : 12 échecs sur la tête, tous dans `analysis_tests.inc:119` et `:136`. Les mêmes 12 sortent sur la base : les sons de test de `app/src/test/resources` manquaient dans ma copie partielle. Tout le reste est vert. `./scripts/host-tests.sh` dans le dépôt reste donc la preuve à fournir pour ces deux points.

## Non vérifié

`live-bench.sh`, la garde transverse, le self-test du banc et l'écoute sur téléphone. Le chemin « drop » et les fins par effet de relâche du frein n'ont été que lus.

Mise à jour du 2026-12-24 (PRÉPA-50) : `relu` passe de 8b78fdd11c à 2d79c55151. Ce n'est pas une nouvelle lecture du code : `git diff` entre les deux ne montre aucun changement hors `docs/` (seulement : `c18t-12-rapport.md`, `c18t-12.md`).

Verdict : 0 bloquant, 0 grave
