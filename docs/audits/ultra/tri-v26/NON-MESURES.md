# Non mesurés et non concluants (BenStudio Test v26)

Source : rapport v26 (code 1cb4fdb9e, téléphone de Benjamin, 107 recettes, 19 min 29 s). Tri du 2026-12-09.

| Cause | Non concluants | Non mesurés | Défaut |
| --- | --- | --- | --- |
| Feuille « Bibliothèque de sons » restée ouverte après DIALOG-16 (tests 21 à 46) | 0 | 26 | V26-01 |
| Feuille « Changer le son » de Pad Live restée sur l'accueil après LP-29 (tests 84 à 107) | 0 | 24 | V26-01 |
| Boîte « C'est prêt » restée sur l'accueil | 1 (SEA-57) | 0 | V26-01 |
| Mode Simple jamais ouvert | 0 | 2 | V26-05 |
| Grille des pas hors de l'écran | 0 | 3 | V26-06 |
| `part_open_0` introuvable | 0 | 3 | V26-07 |
| Nom de pad vide | 0 | 1 | V26-08 |
| `tuto_do` introuvable | 0 | 1 | V26-09 |
| Grande police non réglée | 0 | 1 | V26-04 |
| **Total** | **1** | **61** | |

En plus : 15 recettes comptées « ratées » ne sont en vrai **pas jugées** (garde CPU avant le geste, § 3).

Écart avec v25 : la fenêtre « choix du tuto » (V25-01, 99 recettes) ne bloque plus. 45 recettes sont jugées (v25 : 12).

## 1. Domino des feuilles restées ouvertes (V26-01, robot)

### 1a. Après DIALOG-16 : la Bibliothèque de sons reste par-dessus le studio (26)

Le robot écrit « fenêtre « sans repère connu » restée ouverte par-dessus le studio : elle est refermée », puis « remise ratée : touché sous une autre fenêtre : top_mode ». La suite redevient mesurable au test 47 (DIALOG-73).

| test | id | gravité | zone de la recette | quand |
| --- | --- | --- | --- | --- |
| 21 | DIALOG-17 | grave | Bibliothèque de sons | Quand je pose un son de la liste Fête sur un pad |
| 22 | DIALOG-78 | gêne | Bibliothèque de sons | Quand je cherche « keman » dans les sons du synthé |
| 23 | DIALOG-120 | gêne | Assistant de départ | Quand les sons du style se téléchargent |
| 24 | DIALOG-125 | grave | Assistant de départ | Quand je crée un morceau après le téléchargement des sons du style |
| 25 | CMA-103 | gêne | Live | Quand je lance REC |
| 26 | LP-22 | grave | Live | Quand je touche « Annuler » sur ma prise du Live |
| 27 | DIALOG-02 | gêne | Mix | Quand je choisis une courbe à automatiser |
| 28 | DIALOG-34 | grave | Morceau, parties, timeline | Quand j'ajoute une partie |
| 29 | DIALOG-37 | gêne | Morceau, parties, timeline | Quand je change la longueur d'une partie |
| 30 | DIALOG-71 | grave | Morceau, parties, timeline | Quand j'applique une suite d'accords au morceau |
| 31 | SEA-01 | grave | Morceau, parties, timeline | Quand j'ajoute une partie avec un bouton « + » |
| 32 | SEA-05 | grave | Morceau, parties, timeline | Quand la lecture tourne sur un bloc |
| 33 | LP-03 | gêne | Pads live | Quand le pack ajoute les pads qui manquaient au défi |
| 34 | LP-35 | gêne | Pads live | Quand je rate un défi |
| 35 | LP-36 | grave | Pads live | Quand j'arme l'enregistrement et tape un pad |
| 36 | LP-39 | grave | Pads live | Quand je touche Annuler dans Pad Live juste après une prise |
| 37 | LP-46 | grave | Pads live | Quand je change de pack |
| 38 | LP-62 | grave | Acid et MIDI | Quand je veux importer un fichier MIDI |
| 39 | SONS-33 | grave | Piano roll, synthé, enregistrement | Quand je glisse en mode Draw |
| 40 | SONS-44 | grave | Piano roll, synthé, enregistrement | Quand je colle 5 notes |
| 41 | CMA-04 | grave | Découpe | Quand je tire la fin du bout |
| 42 | CMA-05 | gêne | Découpe | Quand j'envoie un bout sur les pads |
| 43 | CMA-06 | gêne | Découpe | Quand j'envoie un bout sur une piste |
| 44 | CMA-13 | grave | Découpe | Quand j'annule sur Découper |
| 45 | CMA-08 | grave | Remix | Quand je reviens du Remix après avoir posé 2 bouts dans la chanson |
| 46 | DIALOG-53 | gêne | Remix | Quand j'annule la séparation |

### 1b. Après LP-29 : « Changer le son » reste sur l'accueil (24)

À l'écran : `launch`, `padlive_pick`, `launch_page`… Le robot ne peut toucher ni `launch_projects`, ni `launch_learn`, ni `launch_padlive`, ni `launch_new`, jusqu'à la fin du passage.

| test | id | gravité | zone de la recette | quand |
| --- | --- | --- | --- | --- |
| 84 | LP-48 | gêne | Pads live | Quand je touche Jouer en haut de Pad Live |
| 85 | LP-53 | gêne | Pads live | Quand une boucle joue déjà et que je touche un autre pad boucle |
| 86 | CMA-31 | gêne | Piano roll, synthé, enregistrement | Quand je touche une note en pointillé au bord de la grille |
| 87 | SONS-42 | gêne | Piano roll, synthé, enregistrement | Quand je suis à la mesure 2 |
| 88 | SONS-43 | gêne | Piano roll, synthé, enregistrement | Quand je colle |
| 89 | SONS-53 | gêne | Piano roll, synthé, enregistrement | Quand j'ouvre « Notes » après une prise |
| 90 | TUTOB-47 | gêne | Piano roll, synthé, enregistrement | Quand le tuto me dit de toucher une note |
| 91 | SONS-36 | gêne | Piano roll, synthé, enregistrement | Quand j'ouvre les réglages du son (petit téléphone ou pliable) |
| 92 | CMA-11 | gêne | Découpe | Va dans « Découpe » et regarde |
| 93 | CMA-14 | gêne | Découpe | Quand je touche le bloc d'une phrase dans la forme d'onde |
| 94 | CMA-16 | gêne | Remix | Va dans « Remix » et regarde |
| 95 | CMA-17 | gêne | Remix | Va dans « Remix » et regarde |
| 96 | DIALOG-54 | gêne | Remix | Quand je coupe Batterie/Basse/Reste/Voix avec TalkBack |
| 97 | DIALOG-57 | gêne | Remix | Quand je télécharge le modèle de séparation |
| 98 | CMA-85 | gêne | Pistes audio | Quand je choisis une prise |
| 99 | CMA-92 | gêne | Pistes audio | Quand je choisis une prise pendant la lecture du morceau entier |
| 100 | CMA-89 | gêne | Pistes audio | Quand je touche le bouton d'enregistrement |
| 101 | SONS-77 | gêne | Piano roll, synthé, enregistrement | Quand j'annule une prise micro |
| 102 | CMA-10 | gêne | Découpe | Quand j'ai choisi des morceaux |
| 103 | SONS-29 | gêne | Piano roll, synthé, enregistrement | Quand le tuto montre l'accord pointillé de la mesure 2 |
| 104 | DIALOG-94 | gêne | Barre du haut et lecture | Quand le tuto est ouvert |
| 105 | DIALOG-80 | gêne | Coquille (AppRoot) | Quand j'ai choisi une ambiance joyeuse |
| 106 | CMA-39 | grave | Piano roll, synthé, enregistrement | Va dans « Piano roll, synthé, enregistrement » et regarde |
| 107 | SONS-21 | grave | Acid et MIDI | Quand la tonalité du morceau est F ou A |

### 1c. Non concluant : SEA-57

| test | id | gravité | zone | lu |
| --- | --- | --- | --- | --- |
| 57 | SEA-57 | gêne | Export et partage | « touché sous une autre fenêtre : launch_new » ; à l'écran `share_bilan` (« C'est prêt », morceau sauvegardé en .zip) sur l'accueil ; rejoué une fois, même lecture. |

## 2. Autres causes (11)

| test | id | gravité | zone de la recette | quand | cause lue | défaut |
| --- | --- | --- | --- | --- | --- | --- |
| 10 | SONS-49 | grave | Tuto | Quand le tuto demande un Am7 en mesure 3 | « tuto_do » introuvable après 10 s | V26-09 |
| 48 | SONS-19 | gêne | Rythme | Quand je joue un pad pendant la lecture | « step_cells » hors de l'écran | V26-06 |
| 49 | SONS-22 | gêne | Rythme | Quand je choisis la caisse | « step_cells » hors de l'écran | V26-06 |
| 50 | TUTOA-53 | grave | Rythme | Quand je touche une case de la 2e rangée | « step_cells » hors de l'écran | V26-06 |
| 56 | SEA-16 | gêne | Export et partage | Quand j'ouvre Envoyer (Simple ou Pro, grande police) | police à 1.0, grande police demandée | V26-04 |
| 60 | SEA-63 | gêne | Export et partage | Quand je renomme mon morceau depuis Envoyer | `mode_card_simple` absent après 3 s ; « sortie de l'appli (0 s) » ×3 | V26-05 |
| 64 | SEA-70 | gêne | Export et partage | Quand je suis en Simple sur Envoyer | `mode_card_simple` absent après 3 s ; « sortie de l'appli (0 s) » ×3 | V26-05 |
| 67 | DIALOG-38 | gêne | Morceau, parties, timeline | Quand je duplique une partie | « part_open_0 » introuvable après 10 s | V26-07 |
| 68 | DIALOG-62 | gêne | Morceau, parties, timeline | Quand je renomme une partie qui revient plusieurs fois | « part_open_0 » introuvable après 10 s | V26-07 |
| 73 | SEA-34 | gêne | Morceau, parties, timeline | Quand je veux allonger la dernière partie (Fin) | « part_open_0 » introuvable après 10 s | V26-07 |
| 76 | LP-02 | gêne | Pads live | Quand je change un son de pad dans sa fiche | « padlive_name_1 » sans texte | V26-08 |

## 3. Ratés en vrai non jugés : garde CPU avant le geste (15)

Comptés « ratés » par le rapport ; le geste de la recette n'a jamais été joué (garde « pire bloc vrai » sur l'écran Structure). Défauts V26-03 (robot) et V26-10 (son). 3 sont des ratés gardés de v25 (SEA-83, DIALOG-07, TUTOA-47), 12 étaient non concluants en v25.

| test | id | gravité | zone de la recette | quand | lu |
| --- | --- | --- | --- | --- | --- |
| 2 | SEA-83 | grave | Coquille (AppRoot) | Quand je fais Retour avec le clavier ouvert sur le nom | techno, 92 %, 3,0 blocs |
| 4 | DIALOG-07 | gêne | Coquille (AppRoot) | Quand j'ouvre la boîte d'effets d'une piste | techno, 92 %, 3,8 blocs |
| 7 | TUTOA-47 | grave | Coquille (AppRoot) | Quand le guide me fait changer le son de la mélodie | acid_techno, 80 %, 3,8 blocs |
| 15 | CMA-65 | gêne | Export et partage | Quand j'exporte tout le morceau | techno, 87 %, 3,4 blocs |
| 16 | CMA-91 | gêne | Export et partage | Va dans « Export et partage » et regarde | techno, 87 %, 3,4 blocs |
| 17 | DIALOG-65 | grave | Export et partage | Quand je partage mon morceau | techno, 95 %, 3,0 blocs |
| 18 | SEA-61 | grave | Export et partage | Quand je partage depuis le haut | techno, 84 %, 3,1 blocs |
| 47 | DIALOG-73 | grave | Remix | Quand je touche « Annuler » dans l'import d'une chanson | pop, 87 %, 2,7 blocs |
| 51 | SEA-31 | gêne | Barre du haut et lecture | Quand j'ouvre le choix de partie ou de position | techno, 98 %, 3,2 blocs |
| 53 | DIALOG-26 | gêne | Export et partage | Quand je renvoie un fichier depuis « Mes exports » | techno, 80 %, 2,8 blocs |
| 54 | DIALOG-66 | gêne | Export et partage | Quand j'ouvre Partager pendant qu'un export tourne | techno, 84 %, 2,7 blocs |
| 58 | SEA-58 | gêne | Export et partage | Quand je regarde Mes exports | techno, 87 %, 3,1 blocs |
| 59 | DIALOG-104 | gêne | Export et partage | Quand je crée la vidéo | techno, 81 %, 2,7 blocs |
| 63 | SEA-67 | gêne | Export et partage | Quand je choisis une cible de volume (Club, Streaming…) | techno, 83 %, 3,0 blocs |
| 65 | CMA-99 | gêne | Bibliothèque de sons | Va dans « Bibliothèque de sons » et regarde | techno, 77 %, 3,0 blocs ; 2 trous audio |

Les recettes Pad Live LP-05 et LP-32 (« pas de son 3 s après le départ ») sont peut-être dans le même cas (garde du son avant un geste qui ne parle pas du son) : V26-17 le tranche.

## 4. À rejouer après le lot R2

1. Les 50 non mesurés du § 1 et SEA-57 dès que la remise ferme les feuilles.
2. Les 15 recettes du § 3 dès que la garde CPU dit « non jugé » au lieu de « raté » (ou dès que V26-10 est réglé).
3. Les 11 du § 2 après le tranchage de V26-04 à V26-09.
4. Les ratés appli (V26-11, 12, 14, 15, 16, 18, 19 et V26-17) après leur lot.
