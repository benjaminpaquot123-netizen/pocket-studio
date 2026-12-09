# Non mesurés et non concluants (BenStudio Test v25)

Source : rapport v25 (commit 3c6abd3a5, téléphone de Benjamin, 112 scénarios sur 134). Tri du 2026-12-09.

| Cause | Non concluants | Non mesurés | Total à rejouer |
| --- | --- | --- | --- |
| Domino « choix du tuto » (V25-01, robot, lot R) | 16 | 83 | 99 |
| Grande police non réglée (V25-07, robot) | 0 | 1 | 1 |
| Garde CPU avant le geste (V25-03 et V25-04) : comptés « échoué », en vrai non jugés | 0 | 0 | 3 |
| **Total** | 16 | 84 | 103 |

Écart avec le compte du chef (82 domino + 2 autres) : le tri trouve 83 domino + 1 grande police. Les 84 détails contiennent tous « touché sous une autre fenêtre », sauf SEA-16 (« à faire avec la grande police »). SEA-64 (« thumb_share » introuvable) est lui aussi sous la fenêtre du tuto : il est compté dans le domino.

## 1. Domino : la fenêtre « choix du tuto » reste ouverte (déjà connu, lot R)

Le robot voit `tuto_chooser`, `tuto_chooser_back` et `tuto_under_way` à l'écran, refuse de toucher dessous, et note « touché sous une autre fenêtre (un doigt ne l'atteindrait pas) ». Tout ce qui suit le test 10 (TUTOA-61, qui ouvre cette fenêtre) en dépend. Rejouer tout ce bloc après le lot R.

### 1a. Non concluants (16) : le style de départ n'a pas pu se lancer

| id | gravité | zone de la recette | bouton visé |
| --- | --- | --- | --- |
| CMA-65 | gêne | Export et partage | style:techno |
| CMA-91 | gêne | Export et partage | style:techno |
| DIALOG-65 | grave | Export et partage | style:techno |
| SEA-61 | grave | Export et partage | style:techno |
| DIALOG-78 | gêne | Bibliothèque de sons | style:techno |
| DIALOG-02 | gêne | Mix | style:acid_techno |
| DIALOG-73 | grave | Remix | style:pop |
| SEA-31 | gêne | Barre du haut et lecture | style:techno |
| DIALOG-26 | gêne | Export et partage | style:techno |
| DIALOG-66 | gêne | Export et partage | style:techno |
| SEA-57 | gêne | Export et partage | style:techno |
| SEA-58 | gêne | Export et partage | style:techno |
| DIALOG-104 | gêne | Export et partage | style:techno |
| SEA-67 | gêne | Export et partage | style:techno |
| CMA-99 | gêne | Bibliothèque de sons | style:techno |
| CMA-92 | gêne | Pistes audio, en attente | style:techno |

### 1b. Non mesurés (83), par bouton que le robot n'a pas pu toucher

#### top_projects (l'accueil ne s'ouvre pas) (28)

| id | gravité | zone de la recette | quand |
| --- | --- | --- | --- |
| TUTOB-57 | gêne | Coquille (AppRoot) | je touche Montre-moi |
| CMA-47 | grave | Tuto | Va dans « Tuto » et regarde |
| SONS-49 | grave | Tuto | le tuto demande un Am7 en mesure 3 |
| TUTOA-16 | gêne | Tuto | la carte du kit ou une bannière s'affiche |
| SEA-28 | gêne | Accueil et projets | j'ai déjà un projet |
| DIALOG-17 | grave | Bibliothèque de sons | je pose un son de la liste Fête sur un pad |
| DIALOG-120 | gêne | Assistant de départ | les sons du style se téléchargent |
| DIALOG-125 | grave | Assistant de départ | je crée un morceau après le téléchargement des sons du style |
| LP-03 | gêne | Pads live | le pack ajoute les pads qui manquaient au défi |
| LP-35 | gêne | Pads live | je rate un défi |
| LP-36 | grave | Pads live | j'arme l'enregistrement et tape un pad |
| LP-39 | grave | Pads live | je touche Annuler dans Pad Live juste après une prise |
| LP-46 | grave | Pads live | je change de pack |
| LP-02 | gêne | Pads live | je change un son de pad dans sa fiche |
| LP-04 | gêne | Pads live | je choisis le pack Trap |
| LP-05 | gêne | Pads live | le bandeau de ma prise apparaît ou disparaît |
| LP-32 | gêne | Pads live | je touche le filtre grave ↔ aigu |
| LP-47 | gêne | Pads live | je regarde à côté de A B C D |
| LP-09 | gêne | Pads live | je touche « Fin » de l'enregistrement du set |
| LP-12 | gêne | Pads live | j'ouvre Pad Live |
| LP-29 | gêne | Pads live | je touche un pad vide « + » |
| LP-48 | gêne | Pads live | je touche Jouer en haut de Pad Live |
| LP-53 | gêne | Pads live | une boucle joue déjà et que je touche un autre pad boucle |
| CMA-31 | gêne | Piano roll, synthé, enregistrement | je touche une note en pointillé au bord de la grille |
| TUTOB-47 | gêne | Piano roll, synthé, enregistrement | le tuto me dit de toucher une note |
| SONS-29 | gêne | Piano roll, synthé, enregistrement, en attente | le tuto montre l'accord pointillé de la mesure 2 |
| DIALOG-94 | gêne | Barre du haut et lecture, en attente | le tuto est ouvert |
| DIALOG-80 | gêne | Coquille (AppRoot), en attente | j'ai choisi une ambiance joyeuse |

#### tab_Sons (17)

| id | gravité | zone de la recette | quand |
| --- | --- | --- | --- |
| CMA-04 | grave | Découpe | je tire la fin du bout |
| CMA-05 | gêne | Découpe | j'envoie un bout sur les pads |
| CMA-06 | gêne | Découpe | j'envoie un bout sur une piste |
| CMA-13 | grave | Découpe | j'annule sur Découper |
| CMA-08 | grave | Remix | je reviens du Remix après avoir posé 2 bouts dans la chanson |
| DIALOG-53 | gêne | Remix | j'annule la séparation |
| SONS-19 | gêne | Rythme | je joue un pad pendant la lecture |
| SONS-22 | gêne | Rythme | je choisis la caisse |
| TUTOA-53 | grave | Rythme | je touche une case de la 2e rangée |
| CMA-11 | gêne | Découpe | Va dans « Découpe » et regarde |
| CMA-14 | gêne | Découpe | je touche le bloc d'une phrase dans la forme d'onde |
| CMA-16 | gêne | Remix | Va dans « Remix » et regarde |
| CMA-17 | gêne | Remix | Va dans « Remix » et regarde |
| DIALOG-54 | gêne | Remix | je coupe Batterie/Basse/Reste/Voix avec TalkBack |
| DIALOG-57 | gêne | Remix | je télécharge le modèle de séparation |
| CMA-10 | gêne | Découpe, en attente | j'ai choisi des morceaux |
| SONS-21 | grave | Acid et MIDI, en attente | la tonalité du morceau est F ou A |

#### top_mode (le mode Simple ne s'ouvre pas) (16)

| id | gravité | zone de la recette | quand |
| --- | --- | --- | --- |
| DIALOG-16 | grave | Bibliothèque de sons | je touche un son de la bibliothèque |
| SONS-33 | grave | Piano roll, synthé, enregistrement | je glisse en mode Draw |
| SONS-44 | grave | Piano roll, synthé, enregistrement | je colle 5 notes |
| SEA-14 | gêne | Export et partage | j'ouvre l'onglet Envoyer |
| SEA-63 | gêne | Export et partage | je renomme mon morceau depuis Envoyer |
| SEA-66 | gêne | Export et partage | je passe de Simple à Pro |
| SEA-70 | gêne | Export et partage | je suis en Simple sur Envoyer |
| DIALOG-140 | gêne | Morceau, parties, timeline | je lis l'aide « Morceau » en Simple |
| SONS-42 | gêne | Piano roll, synthé, enregistrement | je suis à la mesure 2 |
| SONS-43 | gêne | Piano roll, synthé, enregistrement | je colle |
| SONS-53 | gêne | Piano roll, synthé, enregistrement | j'ouvre « Notes » après une prise |
| SONS-36 | gêne | Piano roll, synthé, enregistrement | j'ouvre les réglages du son (petit téléphone ou pliable) |
| CMA-85 | gêne | Pistes audio, en attente | je choisis une prise |
| CMA-89 | gêne | Pistes audio, en attente | je touche le bouton d'enregistrement |
| SONS-77 | gêne | Piano roll, synthé, enregistrement, en attente | j'annule une prise micro |
| CMA-39 | grave | Piano roll, synthé, enregistrement, en attente | Va dans « Piano roll, synthé, enregistrement » et regarde |

#### tab_Structure (14)

| id | gravité | zone de la recette | quand |
| --- | --- | --- | --- |
| DIALOG-34 | grave | Morceau, parties, timeline | j'ajoute une partie |
| DIALOG-37 | gêne | Morceau, parties, timeline | je change la longueur d'une partie |
| DIALOG-71 | grave | Morceau, parties, timeline | j'applique une suite d'accords au morceau |
| SEA-01 | grave | Morceau, parties, timeline | j'ajoute une partie avec un bouton « + » |
| SEA-05 | grave | Morceau, parties, timeline | la lecture tourne sur un bloc |
| DIALOG-38 | gêne | Morceau, parties, timeline | je duplique une partie |
| DIALOG-62 | gêne | Morceau, parties, timeline | je renomme une partie qui revient plusieurs fois |
| SEA-02 | gêne | Morceau, parties, timeline | j'ajoute ma première partie dans « Parties » |
| SEA-10 | gêne | Morceau, parties, timeline | j'ouvre la structure |
| SEA-15 | gêne | Morceau, parties, timeline | je touche le « + » à côté d'une partie |
| SEA-33 | gêne | Morceau, parties, timeline | je fais un appui long sur une partie à ajouter |
| SEA-34 | gêne | Morceau, parties, timeline | je veux allonger la dernière partie (Fin) |
| SEA-51 | gêne | Morceau, parties, timeline | je touche « Voir tout le morceau » |
| SEA-68 | gêne | Morceau, parties, timeline | j'ai des pistes et que la musique joue |

#### tab_Plus (3)

| id | gravité | zone de la recette | quand |
| --- | --- | --- | --- |
| LP-61 | gêne | Barre du haut et lecture | j'ouvre Plus ou Mes projets |
| SEA-65 | grave | Export et partage | j'ouvre Mes exports après avoir exporté |
| LP-62 | grave | Acid et MIDI | je veux importer un fichier MIDI |

#### tab_Live (2)

| id | gravité | zone de la recette | quand |
| --- | --- | --- | --- |
| CMA-103 | gêne | Live | je lance REC |
| LP-22 | grave | Live | je touche « Annuler » sur ma prise du Live |

#### top_projects (1)

| id | gravité | zone de la recette | quand |
| --- | --- | --- | --- |
| DIALOG-47 | grave | Accueil et projets | j'ouvre Mes projets |

#### top_tempo (1)

| id | gravité | zone de la recette | quand |
| --- | --- | --- | --- |
| DIALOG-93 | gêne | Barre du haut et lecture | je glisse sur la feuille Tempo |

#### thumb_share (1)

| id | gravité | zone de la recette | quand |
| --- | --- | --- | --- |
| SEA-64 | gêne | Export et partage | je touche n'importe où sur le bouton Écouter de l'onglet Envoyer |

## 2. Grande police (1)

| id | gravité | zone | quand |
| --- | --- | --- | --- |
| SEA-16 | gêne | Export et partage | j'ouvre Envoyer (Simple ou Pro, grande police) |

Le robot lit la police du téléphone à 1.0 et ne la change pas. À rejouer quand le robot sait régler la police (V25-07), ou par un siège IA en grande police.

## 3. Comptés « échoué » mais non jugés : garde CPU (3)

La garde CPU du robot a coupé ces recettes sur l'écran Structure, morceau en lecture, avant le geste de la recette. Le défaut CPU est réel (V25-03), mais la phrase de la recette n'a pas été vérifiée.

| id | gravité | zone | quand | style | pire bloc | plus long écart |
| --- | --- | --- | --- | --- | --- | --- |
| SEA-83 | grave | Coquille (AppRoot) | je fais Retour avec le clavier ouvert sur le nom | techno | 82 % | 2,8 blocs ≈ 11,3 ms |
| DIALOG-07 | gêne | Coquille (AppRoot) | j'ouvre la boîte d'effets d'une piste | techno | 86 % | 3,3 blocs ≈ 13,4 ms |
| TUTOA-47 | grave | Coquille (AppRoot) | le guide me fait changer le son de la mélodie | acid_techno | 81 % | 3,0 blocs ≈ 11,8 ms |

## 4. Ordre de rejeu conseillé

1. Après le lot R (domino) : les 99 scénarios des § 1a et 1b, plus les 22 de la recette (134) que v25 n'a pas joués.
2. Après V25-04 (garde CPU qui ne coupe plus une recette sans rapport) : les 3 du § 3.
3. Après V25-07 : SEA-16 en grande police.
4. Les 3 recettes du kit du tuto (TUTOB-31, TUTOA-21, TUTOA-24) et SEA-72 se rejouent après leur tranchage (V25-05, V25-06).

## 5. Tour 12, moitié A : non mesuré

| quoi | pourquoi | à rejouer |
| --- | --- | --- |
| Tuto Pro, chapitre 3 et écran de bravo (siège Ca, ko) | Siège fermé à l'écran 56, avant la fin | Un siège tuto-pro neuf, après le lot tuto |
| P056 : compresseur du bus | Aucun siège n'a pu le vérifier | Un siège confirmé ou pro avec un but « mix » |
| P100 : réverbe par piste | Aucun siège n'a pu le vérifier | Même siège que P056 |
| T12-02, 21, 22, 36, 49, 50 et T12-01 (côté Aa) | Le siège soupçonne le banc (`banc?`) : défaut de l'appli non prouvé | Test sans banc (test ciblé de l'appli) avant d'ouvrir le lot |
| T12-35 (☆ des favoris) | Le rapport compte P086 « tenue » mais Bc ne voit pas de ☆ | Test ciblé de l'écran des sons sur tablette |

## 6. Tour 12, moitié B : non mesuré

| quoi | pourquoi | à rejouer |
| --- | --- | --- |
| Tuto Pro, chapitres 15 à 17 et P061 (siège Fb, fr) | Budget de gestes épuisé au chapitre 14/17 | Un siège tuto-pro neuf, avec un budget plus grand, après les lots tuto |
| Buts de Dc et Ec | Le siège dit 3/3, seat-metrics dit « partielle » (T12-88) | Relire leurs mesures après le lot banc des sièges |
| Buts de Ea | Notés par le siège lui-même, `mesures.json` absent au moment du rapport (T12-88) | Idem |
| T12-49 côté Da (partage figé 80 s) | Banc ou appli, non tranché | Test sans banc, comme pour la moitié A |
