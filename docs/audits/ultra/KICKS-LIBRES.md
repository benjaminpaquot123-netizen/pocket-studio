# Kicks libres : des échantillons à la place de nos kicks synthétisés

Date : 2026-12-01. Branche : `eq/kicks-libres`. État : **tenté** (mesuré, pas encore écouté par un testeur ni par Benjamin, pas encore dans le moteur).

Pourquoi : nos kicks synthétisés sonnent creux (kick v3, `engine/src/main/cpp/core/DrumKit.cpp`, `StudioVoices.h`) ; celui de hard_techno rebondit encore, et celui de la pop ressort trop peu du mix complet (CI 652, limite « kick enterré » du banc song). Benjamin a demandé de chercher des kicks libres pour les styles de l'appli.

Ce document donne : les styles et le kick attendu (§ 1), les candidats et leur licence (§ 2), la mesure (§ 3), le choix par style (§ 4), les fichiers commités (§ 5), le plan d'intégration (§ 6), les limites (§ 7), ce que la critique à l'aveugle a corrigé (§ 8). L'ancien classement par descripteurs reste dans `docs/sons/libres-batterie.md`.

## En bref

- 5 kicks libres retenus, tous **CC0**, tous pris à une source **sans perte** (FLAC ou WAV) : `x0xproc1-kick`, `sdbkit-kick` (Fugue State Audio, dans stargate-sample-pack), `bd_tek`, `bd_ada`, `elec_hollow_kick` (échantillons de Sonic Pi, venus de Freesound). Ils sont dans `docs/sons/kicks-libres/` en WAV 48 kHz mono 24 bits.
- Où est l'énergie : le kick actuel met de 3 à 73 % de la sienne **sous 60 Hz** selon le style (médiane 43 %, plus de la moitié dans 12 styles sur 37). `x0xproc1-kick` et `bd_tek` en mettent 70 à 92 % **entre 60 et 250 Hz** et presque rien dessous : plus de corps sur un petit haut-parleur, moins de sub. `elec_hollow_kick`, lui, est aussi grave que le nôtre (45 à 68 % sous 60 Hz).
- Sur le chemin réel (`ps_live`, mêmes commandes que le téléphone), à niveau égal, **le coup lui-même sort mieux du mix dans 7 styles** (+0,8 à +2,4 dB) : acid_techno, detroit, dnb, dubstep, minimal, retro_techno, trance. Il gagne de peu dans 2 (acid_house, liquid_dnb : +0,4 dB, dans le bruit de la mesure).
- Dans 4 styles, le gain mesuré vient surtout de **la queue de l'ancien kick qui disparaît** avant le coup suivant, pas d'un coup plus fort : gabber, jump_up, neurofunk (coup +0,6 dB seulement) et jungle (coup égal). jump_up et jungle y perdent aussi leur rebond (3,5 → 0,0 et 4,1 → 0,1 dB). Pour gabber, c'est contraire au style, qui veut un kick qui remplit le temps : à juger à l'oreille.
- Dans 9 styles (afrobeats, disco, grime, jersey_club, lofi, pop, reggaeton, synthwave, trap), `elec_hollow_kick` ne gagne (+0,5 à +1,4 dB sur le coup) qu'au **gain maximal du pad, +6 dB** : c'est une affaire de niveau, et le limiteur de sortie travaille plus. À juger à l'oreille.
- hard_techno : `bd_tek` ôte le rebond (2,1 → 0,3 dB) mais le coup baisse de 3,6 dB dans le mix : à juger à l'oreille, pas une victoire. Même échange, en petit, pour tech_house (rebond 1,5 → 0,0 dB, coup −0,6 dB).
- pop : à niveau égal, aucun kick libre ne sort mieux du mix que le nôtre (`x0xproc1-kick` : −0,2 dB). `elec_hollow_kick` à +6 dB gagne 0,8 dB sur le coup. Rien ici ne dit d'où vient le « kick enterré » de la pop ; le critère officiel de l'export n'a pas été rejoué.
- 9 styles gardent le kick de l'appli (afro_house, amapiano, deep_house, drill, house, phonk, speed_garage, techno, industrial_techno), 3 sont égaux (boom_bap, uk_garage, riddim), 1 est incertain (acidcore).

## 1. Les styles et le kick attendu

37 styles (`STYLE_RECIPES`, `project-model/.../StyleRecipes.kt`). Le kick de chaque style vient de `StudioDrums.kickVoice` : KICK_HARD (hard_techno, gabber, acidcore, industrial_techno), KICK_STUDIO accordé sur la tonique (familles House et Techno ; clic adouci pour deep_house, afro_house, amapiano ; court sous la 808 pour trap, drill, phonk, jersey_club, reggaeton), kick par défaut du kit v3 pour les autres. L'accord (`kickHz`) : la tonique si elle tombe entre 43 et 66 Hz, sinon sa quinte, sinon 52 Hz.

| styles | longueur | hauteur | attaque | sub |
|---|---|---|---|---|
| boom_bap | 150–250 ms | 55–65 Hz | sourde, « thud » | corps à 80–120 Hz, peu de sub |
| trap, drill, phonk | 150–250 ms | sur la tonique | clic net | peu : la 808 porte le sub |
| lofi | 200–300 ms | 55–65 Hz | molle, feutrée | rond |
| grime | 150–200 ms | 55–65 Hz | clic dur | serré |
| jersey_club | 120–200 ms | 55–65 Hz | clic net | très court |
| house, acid_house | 250–350 ms | tonique | clic clair (façon 909) | corps à 60–100 Hz |
| deep_house, afro_house | 250–400 ms | tonique | clic doux | rond |
| tech_house | 200–250 ms | tonique | clic net | serré |
| uk_garage, speed_garage | 150–250 ms | tonique | percutante | court |
| disco | 150–220 ms | 60–70 Hz | façon batterie acoustique | peu de sub |
| amapiano | 150–250 ms | tonique | douce | peu : le log drum porte la basse |
| techno | 300–400 ms | tonique | ronde | fort, puis le rumble |
| retro_techno, detroit, acid_techno | 250–300 ms | tonique | clic clair (909) | moyen |
| industrial_techno, hard_techno | 300–400 ms | tonique | clic dur, médiums saturés | long, saturé |
| gabber, acidcore | remplit le temps (343 / 324 ms) | queue qui chante dans les médiums | 909 saturée | saturé |
| minimal | 150–250 ms | tonique | sèche | court |
| trance | 200–300 ms | tonique | clic fort | moyen |
| dnb, liquid_dnb, neurofunk, jump_up | 120–200 ms | corps à 80–110 Hz | clic dur | peu de sub (la basse le porte) |
| jungle | 100–180 ms | façon break | sèche | peu |
| dubstep, riddim | 200–300 ms | 50–60 Hz + corps à 100 Hz | clic dur | lourd |
| reggaeton | 150–250 ms | tonique | serrée | court, sous la 808 |
| afrobeats | 150–250 ms | 55–65 Hz | douce, ronde | rond |
| synthwave | 200–300 ms | 55–65 Hz | clic clair, machine des années 80 | moyen |
| pop | 200–300 ms | 55–65 Hz | clic clair | corps à 80–120 Hz, pour passer sur un petit haut-parleur |

## 2. Les candidats et leur licence

Acceptés : CC0 / domaine public ; CC-BY avec attribution exacte (aucun n'a été nécessaire). Refusés : NC, ND, SA, « royalty-free » sans licence écrite, packs commerciaux, échantillons achetés. Tout a été téléchargé dans un dossier neuf, hors du dépôt, et traité comme données non fiables.

### 2.1 Sonic Pi, `etc/samples` (CC0)

Source : <https://github.com/sonic-pi-net/sonic-pi/tree/dev/etc/samples>. Licence : une **déclaration d'ensemble** dans le `README.md` de ce dossier (« placed in the public domain via the Creative Commons 0 License », <http://creativecommons.org/publicdomain/zero/1.0/>) ; il donne aussi le son Freesound d'origine de chacun et précise que plusieurs ont été légèrement modifiés et raccourcis. Pour les trois sons retenus, la page Freesound d'origine a été relue le 2026-12-01 : chacune affiche « Creative Commons 0 » (`kick_gettinglaid.wav` de DWSD, « Bass Drum Kick » de adammusic18, `19_virus_kit_f#2.wav` de looppool). Les autres sons de ce dossier ne reposent que sur la déclaration d'ensemble. Format : FLAC 16 bits 44,1 kHz.

| fichier | auteur (Freesound) | page d'origine | durée | suite |
|---|---|---|---|---|
| `bd_ada.flac` | adammusic18 | <https://freesound.org/people/adammusic18/sounds/208871/> | 0,10 s | **retenu** |
| `bd_tek.flac` | DWSD | <https://freesound.org/people/DWSD/sounds/171104/> | 0,24 s | **retenu** |
| `elec_hollow_kick.flac` | looppool | <https://freesound.org/people/looppool/sounds/13099/> | 0,16 s | **retenu** |
| `bd_sone.flac` | soneproject | Freesound 223090 | 0,41 s | essayé en mix |
| `bd_fat.flac` | cubix | Freesound 124386 | 0,23 s | essayé en mix |
| `bd_haus.flac` | Rodrigo The Mad | Freesound 137722 | 0,22 s | essayé en mix |
| `bd_klub.flac` | zgump | Freesound 83262 | 0,37 s | essayé en mix |
| `drum_heavy_kick.flac` | Zajo | Freesound 4832 | 0,27 s | essayé en mix : rebondit de 5 à 7 dB |
| `bd_808`, `bd_pure` (EKVelika), `bd_zum` (n1ghthawk), `bd_gas` (menegass), `bd_zome` (Dolfeus), `bd_boom` (Snapper4298), `bd_mehackit` (hullum), `elec_soft_kick` (looppool), `drum_bass_hard`, `drum_bass_soft` (menegass) | | | 0,13 à 1,71 s | mesurés seuls, écartés (trop longs, trop faibles ou hors sujet) |
| `bd_chip.flac` | IanStarGem | Freesound 341814 | 0,10 s | **refusé** : 14,6 % de continu |
| `bd_jazz.flac` | tripjazz | Freesound 511139 | 0,73 s | **refusé** : origine douteuse (son tiré d'une appli) |

### 2.2 stargate-sample-pack (CC0 1.0)

Source : <https://github.com/stargatedaw/stargate-sample-pack>, commit `dbfd6ec52d4ed53b60bdbea5fc6adf295127c027`. Licence : le fichier `LICENSE` du dépôt (CC0 1.0 Universal) ; le dépôt se décrit comme « open source, crowd sourced, free, royalty-free, attribution-free ». Format : WAV 24 bits 44,1 kHz stéréo.

| fichier | auteur | durée | suite |
|---|---|---|---|
| `fugue-state-audio/drums/kicks/x0xproc1-kick.wav` | Fugue State Audio (« completely free, public domain sounds », sons de synthèse) | 0,42 s | **retenu** |
| `fugue-state-audio/drums/kicks/sdbkit-kick.wav` | Fugue State Audio | 0,20 s | **retenu** |
| `fugue-state-audio/drums/kicks/distkit-kick.wav` | Fugue State Audio | 0,95 s | essayé en mix (hard_techno, gabber, industrial) |
| `fugue-state-audio/drums/kicks/` `synthkit-kick`, `x0xproc2-kick`, `sdbkit-sub-a` | Fugue State Audio | 1,2 à 2,0 s | mesurés seuls, trop longs |
| `freesound/drums/kick/266764__hard3eat__synth-kick-3.wav` | hard3eat | 0,24 s | essayé en mix |
| `freesound/drums/kick/347166__dvbeats__kick-drum-1.wav` | dvbeats | 0,25 s | essayé en mix |
| `freesound/drums/kick/192512__nabz871__knife-party-like-kick.wav` | nabz871 | 0,55 s | essayé en mix |
| `freesound/drums/kick/348785__arctis__hardstyle-rawstyle-kick-8.wav` | arctis | 1,55 s | essayé en mix |
| `freesound/drums/kick/561593__panxozerok__safari-kick-2.wav` | panxozerok | 0,71 s | essayé en mix |
| `stargate/kicks/kick-1-B`, `kick-2-A`, `kick-2-B` | projet Stargate | 0,6 à 0,7 s | essayés en mix |
| `karoryfer/kicks/kick_Szpaderski_24_dampened.wav` (et 4 autres) | Karoryfer Samples | 1,0 à 4,0 s | grosses caisses acoustiques : trop longues |

Aucun fichier du sous-dossier `freesound/` n'est commité : leur licence d'origine sur Freesound n'a pas été relue une par une. La même règle vaut pour Sonic Pi (§ 2.1) : seuls les trois sons dont la page a été relue sont commités. Risque qui reste, pour tout son venu de Freesound : la licence est celle que déclare la personne qui l'a déposé, personne ne vérifie qu'elle en avait le droit (le son de looppool date de 2006 et porte le nom d'un synthétiseur du commerce).

### 2.3 Freesound, aperçus seulement (CC0 d'après leur page)

Ces sons n'existent ici qu'en **aperçu MP3** (l'original sans perte demande un compte Freesound). Ils servent de candidats mesurés, **aucun n'est commité**.

| nom dans les tableaux | son | auteur | durée de l'aperçu |
|---|---|---|---|
| `pv_techno452713` | <https://freesound.org/people/Hippokopter/sounds/452713/> | Hippokopter | 0,26 s |
| `pv_house611641` | <https://freesound.org/people/harrisonlace/sounds/611641/> | harrisonlace | 0,24 s |
| `pv_dnb691738` | <https://freesound.org/people/Johnnie_Holiday/sounds/691738/> | Johnnie_Holiday | 0,34 s |
| `pv_dnb512175` | <https://freesound.org/s/512175/> | kopreusz | 0,34 s |
| `pv_dubstep745491` | <https://freesound.org/people/harrisonlace/sounds/745491/> | harrisonlace | 0,53 s |
| `pv_rave272461` | <https://freesound.org/people/Hard3eat/sounds/272461/> | Hard3eat | 0,44 s |
| `pv_hardstyle536545` | <https://freesound.org/people/angelkunev/sounds/536545/> | angelkunev | 0,43 s |
| `pv_trap369043` | <https://freesound.org/people/Br4dzdestroyer/sounds/369043/> | Br4dzdestroyer | 0,37 s |

`pv_techno452713` est le meilleur second dans beaucoup de styles (gabber +5,3 dB, jump_up +5,0 dB, acid_techno +2,0 dB). Pour le commiter, il faut son original sans perte, donc un compte Freesound : c'est une chose que seul Benjamin peut faire.

## 3. La mesure

**Chaque kick seul** (41 fichiers) : crête, RMS, facteur de crête, fondamentale au début et en queue, durée de queue (−20 et −40 dB), continu, temps d'attaque, clic d'attaque, rebond, part d'énergie par bande. Les cinq retenus :

| fichier | durée | crête | RMS | fondamentale (début → queue) | queue −20 / −40 dB | continu | attaque | clic | rebond | sous 60 / 60–250 / 250–2 k Hz |
|---|---|---|---|---|---|---|---|---|---|---|
| `x0xproc1-kick` | 0,42 s | −1,0 dBFS | −7,7 dBFS | 185 → 66 Hz | 175 / 255 ms | 0,13 % | 1,0 ms | −19,7 dB | 0 dB | 0 / 90 / 10 % |
| `sdbkit-kick` | 0,20 s | −1,1 | −8,2 | 85 → 43 Hz | 125 / 185 ms | 0,72 % | 1,6 ms | −17,0 dB | 0 dB | 38 / 51 / 12 % |
| `bd_tek` | 0,24 s | 0,0 | −6,6 | 152 → 63 Hz | 215 / 225 ms | 0,08 % | 18,7 ms | −18,5 dB | 0 dB | 7 / 92 / 1 % |
| `bd_ada` | 0,10 s | 0,0 | −9,0 | ≈ 53 Hz (trop court pour une lecture sûre) | 90 / 100 ms | 0,00 % | 0,4 ms | −13,9 dB | 0 dB | 45 / 52 / 3 % |
| `elec_hollow_kick` | 0,16 s | 0,0 | −12,0 | ≈ 64 Hz | 85 / 130 ms | 0,26 % | 9,2 ms | −29,1 dB | 0 dB | 51 / 48 / 1 % |

Les parts d'énergie par bande sont lues sur le spectre du fichier entier, **sans fenêtre** (une première lecture, avec une fenêtre de Hann sur un son aussi court, grossissait le bas du spectre : voir § 8).

**Dans le morceau, par le chemin réel.** Les 37 morceaux de l'assistant ont été enregistrés par `scripts/live-bench.sh` (commandes de l'appli), puis rejoués par `ps_live` 45 secondes, deux fois : le mix entier, et le kick seul (`--solo 16`). Pour essayer un kick libre, le fichier de commandes reçoit l'échantillon sur le pad 0 (`SAMPLE` + `PAD 0 <id>`), exactement ce que fait `InstallSample` dans l'appli : il **remplace** la voix synthétisée, rien d'autre ne change.

- **Montée** (dB) : niveau des 40 ms qui suivent chaque coup de kick, moins celui des 100 ms qui finissent 20 ms avant, dans le mix entier, moyenné sur les coups. C'est **notre reflet, sur le chemin direct**, du critère « kick enterré » du banc song (`ps_measure --punch`, `scripts/bench/report.py`), qui, lui, se lit sur l'export. Le critère officiel n'a pas été rejoué ici.
- **Coup** et **avant-coup** (dB, kick libre moins kick actuel) : la montée coupée en deux. « Coup » = ce que gagnent les 40 ms qui suivent le coup ; « avant-coup » = ce que change la fenêtre d'avant (négatif = plus calme avant le coup, donc une queue plus courte). Montée = coup − avant-coup. Les coups sont repérés sur le kick actuel, les mêmes instants pour les deux rendus. Seul « coup » dit que le kick sort mieux ; un avant-coup très négatif dit seulement que l'ancien kick traînait.
- **Rebond** (dB) : sur l'enveloppe d'énergie du kick seul (fenêtre de 40 ms), la plus forte remontée après le sommet tant qu'on reste à moins de 30 dB de lui. Même idée que le test `studio_kick_no_bounce` (remontée < 1 dB). Il est lu sur **un seul coup** par morceau (celui qui a le plus de place après lui). Le chiffre « 94 % » cité pour hard_techno n'a pas de script dans le dépôt ; avec cette mesure-ci, hard_techno rebondit de 2,1 dB.
- **Niveau égal** : le gain de l'échantillon est réglé jusqu'à ce que le kick seul ait le même RMS (250 ms depuis chaque coup, à 0,3 dB près) que le kick actuel. Un kick très court devrait dépasser la pleine échelle de 3 à 17 dB pour y arriver : ces essais-là ont été jetés et refaits à gain fixe, 0 dB puis +6 dB (le maximum du gain d'un pad, `Sampler::Param::Gain` = 2,0).
- **Accord** : la queue de l'échantillon est amenée sur l'accord du style (1×, 1,5× ou 0,75× la note visée, la plus proche), seulement si l'écart tient en ±3 demi-tons ; sinon l'échantillon reste tel quel.
- **Au plafond du limiteur** : nombre d'échantillons de la sortie à moins de 0,1 dB du plafond du limiteur (−1,2 dBFS) sur 41 secondes, avant → après. Aucun rendu ne dépasse ce plafond ; un nombre qui monte dit que le limiteur travaille plus.
- **Bruit de mesure** : `ps_live` n'est pas identique d'un passage à l'autre. Environ 0,2 dB sur la montée quand le morceau a beaucoup de coups ; bien plus quand il en a peu (acidcore, 2 coups : 1,3 dB d'écart entre deux passages) ; la contre-mesure du § 8 trouve ±1,2 dB sur jungle selon le calage des coups, et le rebond de riddim a varié de 0,6 dB. Un écart de moins de 0,3 dB compte pour « égal » ; entre 0,3 et 0,5 dB, « de peu », c'est-à-dire pas prouvé.
- Environ 320 rendus au total (41 candidats triés, puis 8 à 12 par style).

## 4. Le choix par style

Colonnes : le kick actuel (montée, rebond, queue à −40 dB) ; le kick libre retenu, son gain de pad (dB par rapport à une crête de fichier à 0 dBFS), son accord (demi-tons) ; puis, **par rapport au kick actuel**, le coup, l'avant-coup et la montée (§ 3) ; le rebond (avant → après), la queue du kick libre, les échantillons au plafond du limiteur (avant → après) ; le verdict ; les meilleurs autres candidats (montée par rapport au kick actuel, rebond).

| style | kick actuel : montée / rebond / queue | kick libre retenu | gain pad | accord | coup | avant-coup | montée | rebond | queue | au plafond du limiteur | verdict | autres candidats (montée, rebond) |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| acid_house | 12,8 / 0,6 / 415 ms | x0xproc1-kick | −6,0 | +0,0 | +0,4 | +0,1 | +0,3 | 0,6 → 0,0 | 280 ms | 4836 → 14364 | gagne de peu | sg_sdbkit +0,5, 2,0 ; pv_house611641 +0,1, 0,0 ; pv_techno452713 −0,0, 0,4 |
| acid_techno | 26,8 / 0,0 / 370 ms | x0xproc1-kick | −2,3 | +0,0 | +0,9 | −0,8 | +1,7 | 0,0 → 0,0 | 295 ms | 0 → 199 | **gagne** | sg_sdbkit +2,4, 3,3 ; pv_techno452713 +2,0, 0,0 ; pv_house611641 +1,5, 0,0 |
| acidcore | 6,9 / 0,0 / 315 ms | bd_tek | −2,0 | +1,6 | −0,1 | −1,3 | +1,2 | 0,0 → 0,0 | 315 ms | 43 → 45 | incertain (2 coups mesurés) | pv_techno452713 +0,4, 1,0 ; sg_distkit −2,8, 0,0 ; sg_knife −3,0, 0,0 |
| afro_house | 11,4 / 0,0 / 290 ms | sdbkit-kick | −1,0 | +1,2 | −0,7 | +0,0 | −0,7 | 0,0 → 0,0 | 205 ms | 34 → 39 | l'appli garde son kick | pv_techno452713 −0,6, 0,0 ; pv_house611641 −2,1, 0,0 ; pv_rave272461 −5,1, 0,0 |
| afrobeats | 3,9 / 0,4 / 315 ms | elec_hollow_kick | +6,0 | +0,0 | +1,4 | +0,1 | +1,3 | 0,4 → 0,0 | 130 ms | 861 → 1257 | **gagne** au gain maximal du pad (affaire de niveau, à l'oreille) | sp_drum_heavy_kick +0,9, 5,6 ; pv_techno452713 +0,9, 0,0 ; sg_sdbkit −0,8, 0,0 |
| amapiano | 15,2 / 0,0 / 315 ms | sdbkit-kick | −3,4 | +2,2 | −1,4 | +0,0 | −1,4 | 0,0 → 0,0 | 190 ms | 202 → 135 | l'appli garde son kick | pv_house611641 −2,0, 0,0 ; pv_techno452713 −2,6, 0,0 ; pv_rave272461 −5,9, 0,0 |
| boom_bap | 6,8 / 0,6 / 320 ms | x0xproc1-kick | −2,9 | +0,0 | −0,1 | −0,0 | −0,1 | 0,6 → 0,0 | 265 ms | 705 → 731 | égal | sp_drum_heavy_kick +0,7, 6,2 ; sp_elec_hollow_kick à +6 dB +0,3, 0,0 ; sp_bd_ada à +6 dB +0,0, 0,0 |
| deep_house | 10,0 / 0,0 / 295 ms | x0xproc1-kick | −3,7 | −0,1 | −1,0 | −0,0 | −1,0 | 0,0 → 0,0 | 280 ms | 158 → 157 | l'appli garde son kick | sg_sdbkit −0,9, 0,0 ; pv_techno452713 −1,2, 0,0 ; pv_house611641 −2,0, 0,0 |
| detroit | 21,7 / 0,0 / 350 ms | sdbkit-kick | −2,3 | −0,8 | +1,1 | −0,0 | +1,1 | 0,0 → 0,0 | 220 ms | 1 → 2 | **gagne** | pv_techno452713 +0,6, 0,0 ; pv_house611641 +0,1, 0,0 ; pv_rave272461 −4,0, 0,0 |
| disco | 10,6 / 0,0 / 350 ms | elec_hollow_kick | +6,0 | +0,0 | +1,1 | +0,0 | +1,1 | 0,0 → 0,0 | 135 ms | 27 → 166 | **gagne** au gain maximal du pad (affaire de niveau, à l'oreille) | pv_techno452713 −1,0, 0,0 ; sg_sdbkit −1,1, 0,0 ; pv_house611641 −1,7, 0,0 |
| dnb | 15,5 / 0,0 / 375 ms | x0xproc1-kick | −1,7 | +0,0 | +0,9 | +0,0 | +0,9 | 0,0 → 0,0 | 295 ms | 1151 → 1183 | **gagne** | sp_bd_ada à +6 dB +1,1, 0,0 ; pv_techno452713 +0,3, 0,1 ; pv_dubstep745491 −1,8, 0,0 |
| drill | 3,9 / 0,0 / 275 ms | sdbkit-kick | −4,1 | +2,2 | −1,2 | +0,0 | −1,2 | 0,0 → 0,0 | 190 ms | 851 → 908 | l'appli garde son kick | sp_elec_hollow_kick à +6 dB +0,2, 0,0 ; pv_house611641 −1,9, 0,0 ; pv_dnb691738 −2,1, 0,0 |
| dubstep | 18,7 / 1,3 / 375 ms | x0xproc1-kick | −2,8 | +0,0 | +0,8 | +0,0 | +0,8 | 1,3 → 0,7 | 295 ms | 1016 → 912 | **gagne** | pv_techno452713 −0,0, 0,9 ; sp_bd_ada −0,9, 0,0 ; pv_dubstep745491 −2,2, 0,0 |
| gabber | 6,5 / 0,0 / 465 ms | bd_tek | −2,9 | +1,6 | +0,6 | −11,9 | +12,5 | 0,0 → 0,0 | 325 ms | 6 → 7 | coup un peu plus fort, queue surtout plus courte (à l'oreille) | pv_techno452713 +5,3, 0,0 ; pv_rave272461 −4,1, 0,0 ; sg_distkit −6,0, 0,2 |
| grime | 4,2 / 0,0 / 355 ms | elec_hollow_kick | +6,0 | +0,0 | +0,5 | +0,1 | +0,4 | 0,0 → 0,0 | 140 ms | 417 → 497 | gagne de peu au gain maximal du pad (affaire de niveau, à l'oreille) | sp_bd_ada à +6 dB +0,5, 0,0 ; pv_techno452713 −0,5, 0,0 ; sg_sdbkit −0,7, 0,0 |
| hard_techno | 18,0 / 2,1 / 320 ms | bd_tek | −6,6 | +1,6 | −3,6 | −0,4 | −3,2 | 2,1 → 0,3 | 215 ms | 3033 → 13 | rebond ôté, coup en baisse (à l'oreille) | pv_techno452713 −1,3, 1,9 ; pv_rave272461 −2,9, 3,0 ; sg_kick2b −15,1, 4,4 |
| house | 12,2 / 0,0 / 350 ms | sdbkit-kick | −1,9 | −0,8 | −0,8 | −0,7 | −0,1 | 0,0 → 0,1 | 230 ms | 80 → 100 | l'appli garde son kick | pv_techno452713 −0,5, 0,0 ; pv_house611641 −1,2, 0,0 ; sp_bd_sone −5,7, 0,0 |
| industrial_techno | 9,3 / 8,2 / 750 ms | bd_tek | −4,2 | +2,6 | −2,1 | −0,7 | −1,3 | 8,2 → 37,5 | 545 ms | 13 → 0 | l'appli garde son kick (le libre rebondit) | pv_techno452713 −0,5, 66,4 ; sg_synthkick3 −1,2, 27,0 ; sg_knife −1,5, 13,0 |
| jersey_club | 5,1 / 0,0 / 230 ms | elec_hollow_kick | +6,0 | +0,3 | +0,7 | −0,0 | +0,7 | 0,0 → 0,0 | 135 ms | 1284 → 4137 | **gagne** au gain maximal du pad (affaire de niveau, à l'oreille) | sp_bd_ada à +6 dB +0,5, 0,0 ; sg_sdbkit −0,4, 0,0 ; pv_house611641 −1,2, 0,0 |
| jump_up | 17,0 / 3,5 / 440 ms | x0xproc1-kick | +0,0 | +0,0 | +0,6 | −5,0 | +5,6 | 3,5 → 0,0 | 310 ms | 599 → 2565 | coup un peu plus fort, queue surtout plus courte (à l'oreille) | pv_techno452713 +5,0, 0,5 ; sg_sdbkit +4,9, 2,6 ; pv_dubstep745491 +0,8, 0,0 |
| jungle | 15,3 / 4,1 / 625 ms | bd_ada | +0,0 | +0,0 | −0,2 | −3,3 | +3,1 | 4,1 → 0,1 | 290 ms | 356 → 1267 | égal, rebond ôté, queue plus courte | sg_sdbkit +2,3, 22,2 ; pv_dnb691738 +2,2, 9,0 ; pv_dubstep745491 +1,5, 7,9 |
| liquid_dnb | 13,4 / 0,0 / 375 ms | x0xproc1-kick | −2,1 | +0,0 | +0,4 | +0,0 | +0,4 | 0,0 → 0,0 | 295 ms | 624 → 606 | gagne de peu | sp_bd_ada à +6 dB +1,3, 0,0 ; sg_sdbkit +0,2, 2,6 ; pv_techno452713 +0,0, 0,1 |
| lofi | 5,9 / 0,7 / 305 ms | elec_hollow_kick | +6,0 | +0,0 | +1,4 | +0,0 | +1,4 | 0,7 → 0,0 | 130 ms | 180 → 1098 | **gagne** au gain maximal du pad (affaire de niveau, à l'oreille) | sp_drum_heavy_kick +2,0, 5,6 ; pv_house611641 −1,1, 0,0 ; pv_techno452713 −1,3, 0,0 |
| minimal | 22,0 / 0,0 / 335 ms | sdbkit-kick | −1,7 | +2,2 | +0,8 | +0,1 | +0,7 | 0,0 → 0,0 | 200 ms | 1 → 18515 | **gagne** | pv_house611641 −0,6, 0,0 ; pv_techno452713 −1,7, 0,0 ; pv_rave272461 −5,7, 0,0 |
| neurofunk | 12,3 / 0,0 / 385 ms | x0xproc1-kick | −1,8 | +0,0 | +0,6 | −2,8 | +3,5 | 0,0 → 0,0 | 310 ms | 2906 → 2225 | coup un peu plus fort, queue surtout plus courte (à l'oreille) | pv_techno452713 +2,1, 0,1 ; pv_dnb691738 +1,3, 0,0 ; pv_dubstep745491 +0,9, 0,0 |
| phonk | 0,1 / 0,0 / 305 ms | x0xproc1-kick | −7,9 | −0,1 | −0,7 | +0,0 | −0,7 | 0,0 → 0,0 | 325 ms | 4013 → 3933 | l'appli garde son kick | sp_elec_hollow_kick à +6 dB +0,0, 0,0 ; sp_bd_fat −0,1, 0,0 ; pv_trap369043 −0,4, 0,8 |
| pop | 6,3 / 0,4 / 360 ms | elec_hollow_kick | +6,0 | +0,0 | +0,8 | +0,0 | +0,8 | 0,4 → 0,0 | 130 ms | 521 → 1062 | **gagne** au gain maximal du pad (affaire de niveau, à l'oreille) | sp_bd_ada à +6 dB +1,4, 0,0 ; sp_drum_heavy_kick +1,4, 6,7 ; sg_sdbkit −0,2, 0,0 |
| reggaeton | 4,1 / 0,0 / 225 ms | elec_hollow_kick | +6,0 | −0,7 | +1,4 | −0,0 | +1,4 | 0,0 → 0,0 | 145 ms | 138 → 226 | **gagne** au gain maximal du pad (affaire de niveau, à l'oreille) | sp_bd_ada à +6 dB +1,2, 0,1 ; sp_bd_fat −0,6, 0,0 ; pv_house611641 −0,7, 0,0 |
| retro_techno | 20,0 / 0,0 / 350 ms | sdbkit-kick | −0,5 | −0,8 | +1,7 | −0,0 | +1,7 | 0,0 → 0,3 | 230 ms | 142 → 19835 | **gagne** | pv_techno452713 +0,7, 0,0 ; pv_house611641 −0,3, 0,0 ; pv_rave272461 −4,8, 0,0 |
| riddim | 16,6 / 1,9 / 345 ms | x0xproc1-kick | −2,1 | +0,0 | +0,3 | +0,1 | +0,2 | 1,9 → 1,6 | 295 ms | 1089 → 956 | égal, rebond restant | pv_techno452713 −0,9, 5,0 ; pv_dubstep745491 −0,9, 0,0 ; sp_bd_ada −0,9, 0,0 |
| speed_garage | 16,4 / 0,3 / 345 ms | sdbkit-kick | −0,8 | +2,2 | −0,7 | −0,0 | −0,6 | 0,3 → 0,2 | 210 ms | 21653 → 11933 | l'appli garde son kick | pv_house611641 −1,3, 0,0 ; pv_techno452713 −2,0, 0,0 ; pv_rave272461 −5,5, 0,0 |
| synthwave | 5,4 / 0,2 / 355 ms | elec_hollow_kick | +6,0 | +0,0 | +0,8 | −0,1 | +0,8 | 0,2 → 0,4 | 140 ms | 1112 → 1754 | **gagne** au gain maximal du pad (affaire de niveau, à l'oreille) | sg_sdbkit −0,0, 0,2 ; pv_techno452713 −0,6, 0,0 ; pv_house611641 −0,9, 0,0 |
| tech_house | 10,8 / 1,5 / 390 ms | x0xproc1-kick | −6,0 | +1,9 | −0,6 | −0,0 | −0,5 | 1,5 → 0,0 | 250 ms | 134 → 115 | rebond ôté, coup en baisse (à l'oreille) | pv_house611641 −1,1, 0,0 ; pv_techno452713 −1,2, 0,1 ; pv_rave272461 −3,5, 0,1 |
| techno | 19,3 / 0,0 / 295 ms | x0xproc1-kick | −3,3 | −0,1 | −1,1 | −0,1 | −1,1 | 0,0 → 0,0 | 280 ms | 0 → 30 | l'appli garde son kick | pv_techno452713 −2,3, 0,0 ; pv_house611641 −2,6, 0,0 ; pv_rave272461 −5,4, 0,0 |
| trance | 19,9 / 0,0 / 370 ms | x0xproc1-kick | −1,4 | +0,0 | +2,4 | −0,1 | +2,5 | 0,0 → 0,1 | 295 ms | 64 → 319 | **gagne** | pv_techno452713 +1,6, 0,1 ; pv_house611641 +0,0, 0,0 ; pv_rave272461 −2,9, 0,0 |
| trap | 4,0 / 0,0 / 230 ms | elec_hollow_kick | +6,0 | +0,3 | +0,7 | +0,0 | +0,6 | 0,0 → 0,1 | 135 ms | 813 → 1637 | **gagne** au gain maximal du pad (affaire de niveau, à l'oreille) | sp_bd_ada à +6 dB +0,4, 0,0 ; sg_sdbkit −1,1, 0,0 ; pv_house611641 −1,5, 0,0 |
| uk_garage | 7,9 / 0,3 / 360 ms | x0xproc1-kick | −2,7 | +0,0 | −0,1 | +0,1 | −0,2 | 0,3 → 0,0 | 275 ms | 4025 → 2805 | égal | sp_elec_hollow_kick à +6 dB +0,0, 0,0 ; sg_sdbkit −0,1, 2,4 ; pv_techno452713 −0,3, 0,0 |

Lecture (le verdict se lit sur le **coup**, pas sur la montée) :

- **Gagne** (7 styles, à niveau égal, coup +0,8 à +2,4 dB) : acid_techno, detroit, dnb, dubstep, minimal, retro_techno, trance. À réécouter d'abord : minimal et retro_techno, où le limiteur se met à travailler bien plus (1 → 18 515 et 142 → 19 835 échantillons au plafond).
- **Gagne de peu** (2 styles, coup +0,4 dB, pas prouvé) : acid_house, liquid_dnb. Dans acid_house le limiteur travaille trois fois plus (4 836 → 14 364).
- **Queue surtout plus courte** (3 styles) : gabber, jump_up, neurofunk. Le coup gagne 0,6 dB ; le reste de la montée (+12,5, +5,6 et +3,5 dB) vient de l'avant-coup, c'est-à-dire de la queue du kick actuel qui ne recouvre plus le coup suivant. jump_up y perd son rebond (3,5 → 0,0 dB). Pour gabber, ce kick court va contre le § 1 (un kick qui remplit le temps) : ne pas l'adopter sans écoute.
- **Égal, rebond ôté** (1 style) : jungle avec `bd_ada` (coup −0,2 dB, rebond 4,1 → 0,1 dB, queue 625 → 290 ms). Chiffre fragile : la contre-mesure trouve une montée de +1,9 dB au lieu de +3,1.
- **Gagne au gain maximal du pad** (9 styles) : afrobeats, disco, lofi, reggaeton (coup +1,1 à +1,4 dB), jersey_club, pop, synthwave, trap (+0,7 à +0,8 dB), grime (+0,5 dB, de peu). `elec_hollow_kick` y est joué à +6 dB ; à 0 dB, il perd 1 à 2 dB de montée. C'est un gain de **niveau** : sa crête entre dans le limiteur, qui travaille plus partout (pop 521 → 1 062, lofi 180 → 1 098, jersey_club 1 284 → 4 137). À juger à l'oreille, pas une victoire nette. Pour la pop, `bd_ada` à +6 dB avait une montée plus forte (+1,4 dB), mais par l'avant-coup (−1,8 dB) et avec un mix plus faible de 1,6 dB : il a été écarté (§ 8).
- **Égal** (3 styles) : boom_bap, uk_garage, riddim (dont le rebond reste entre 1,0 et 1,6 dB selon le passage, contre 1,9). Seul intérêt possible : avec `x0xproc1-kick`, le corps passe sous 60 Hz → 60–250 Hz.
- **Rebond ôté, coup en baisse** (2 styles) : hard_techno (rebond 2,1 → 0,3 dB, coup −3,6 dB, et le limiteur ne travaille presque plus : 3 033 → 13) et tech_house (1,5 → 0,0 dB, coup −0,6 dB).
- **L'appli garde son kick** (9 styles) : afro_house, amapiano, deep_house, drill, house, phonk, speed_garage, techno, industrial_techno. Aucun kick libre n'y fait mieux à un niveau honnête. Dans phonk et drill, la 808 domine de toute façon (montée du kick actuel : 0,1 et 3,9 dB). industrial_techno : le rebond de 8 dB vient de la longue queue du kick actuel et du motif, et les kicks libres y rebondissent encore plus.
- **Incertain** (1 style) : acidcore, où 2 coups seulement sont mesurables dans les 45 secondes (montée −0,1 dB à un passage, +1,2 dB à l'autre).

Avant-après à écouter (jamais commités) : un MP3 par style, 40 s avec le kick actuel, 1 s de silence, 40 s avec le kick du tableau, rendus par `scripts/live-bench.sh` puis `ps_live` :
`/tmp/claude-0/-home-user-pocket-studio/6ff328b4-4b3b-563d-b832-295a146f15e0/scratchpad/mp3/<style>.mp3` (37 fichiers). Ce dossier est celui de la discussion qui a fait le travail : il disparaît avec elle.

## 5. Les fichiers commités

`docs/sons/kicks-libres/`, WAV PCM 24 bits, 48 kHz, mono. Chaque fichier est la source rééchantillonnée à 48 kHz, mise en mono, avec un fondu de fin de 5 ms, crête ramenée à 0 dBFS. Rien d'autre (ni égalisation, ni compression). La coupe prévue (de 1 ms avant l'attaque jusqu'à −60 dB sous la crête) n'a raccourci que `x0xproc1-kick` (0,42 → 0,348 s) ; les quatre autres sont la source entière, sans silence avant l'attaque. `bd_ada` atteint 70 % de sa crête dès son 7ᵉ échantillon (0,12 ms), comme dans la source : son attaque est presque un clic.

| fichier | échantillons | durée | taille | source | auteur | licence |
|---|---|---|---|---|---|---|
| `x0xproc1-kick.wav` | 16 702 | 0,348 s | 50 Ko | stargate-sample-pack, `fugue-state-audio/drums/kicks/x0xproc1-kick.wav` | Fugue State Audio | CC0 1.0 |
| `sdbkit-kick.wav` | 9 425 | 0,196 s | 28 Ko | stargate-sample-pack, `fugue-state-audio/drums/kicks/sdbkit-kick.wav` | Fugue State Audio | CC0 1.0 |
| `bd_tek.wav` | 11 532 | 0,240 s | 35 Ko | Sonic Pi, `etc/samples/bd_tek.flac` | DWSD (Freesound 171104) | CC0 1.0 |
| `bd_ada.wav` | 4 886 | 0,102 s | 15 Ko | Sonic Pi, `etc/samples/bd_ada.flac` | adammusic18 (Freesound 208871) | CC0 1.0 |
| `elec_hollow_kick.wav` | 7 472 | 0,156 s | 22 Ko | Sonic Pi, `etc/samples/elec_hollow_kick.flac` | looppool (Freesound 13099) | CC0 1.0 |

`THIRD_PARTY.md` porte les deux sources. Le test `scripts/packs/tests/test_no_audio_in_git.py` (« aucun son ajouté au dépôt public ») reçoit une liste nommée `FREE_KICKS` pour ces cinq fichiers et eux seuls : c'est une entorse voulue à la règle « plus jamais de son », à valider par le chef.

## 6. Plan d'intégration (pour le lot de correction, rien n'est fait dans le moteur)

**Ce qui existe déjà et suffit.** Un pad de batterie joue soit sa voix synthétisée, soit un échantillon : `NativeEngine.setPadSample(pad, sample)` envoie la commande `InstallSample` ; dans le moteur, `Engine.cpp` fait `if (sampler_.has(lane)) sampler_.trigger(...)`, donc un échantillon posé sur le pad 0 **remplace** le kick synthétisé (pas de superposition), et `setPadSample(0, null)` rend la voix. Aucun code neuf dans le thread audio n'est nécessaire.

**Chargement.**
1. Les cinq WAV passent de `docs/sons/kicks-libres/` à `app/src/main/assets/kicks/` (ajout à la liste du test d'audio, même raison).
2. À l'ouverture d'un projet (ou au changement de style), sur un fil de travail, jamais dans le callback : lire le WAV de l'asset, le convertir en float mono 48 kHz (déjà 48 kHz mono : simple conversion 24 bits → float, pas de rééchantillonnage), créer le `NativeSample`, puis `setPadSample(0, sample)`.
3. Un petit cache par nom de fichier : cinq échantillons au plus, créés une seule fois.

**Mémoire.** En float mono : 16 702 + 9 425 + 11 532 + 4 886 + 7 472 = 50 017 échantillons, soit environ 200 Ko pour les cinq (67, 38, 46, 20 et 30 Ko). L'APK grossit de 150 Ko.

**Thread audio.** Rien ne change : l'échantillon est alloué hors du callback, sa référence passe par la file de commandes SPSC, l'ancien son est rendu par la file de retrait (`Sampler::retire`, libéré hors du callback) ; ni allocation, ni verrou, ni log, ni JNI dans le callback. Un nouveau coup coupe le précédent avec le fondu de 2 ms du sampler (`kFadeFrames = 96`).

**Accord et niveau.** Par le pad : `Sampler::Param::Pitch` (2, en demi-tons, −24 à +24) avec la règle de `kickHz` (1×, 1,5× ou 0,75× la note visée, seulement dans ±3 demi-tons), et `Sampler::Param::Gain` (10, de 0 à 2). Les valeurs mesurées sont dans le tableau du § 4 (colonnes « gain pad » et « accord », pour la tonalité du morceau de l'assistant) ; l'accord est à recalculer pour chaque tonalité à partir de la fondamentale de queue du fichier (`x0xproc1-kick` 66 Hz, `sdbkit-kick` 43 Hz, `bd_tek` 63 Hz, `bd_ada` ≈ 53 Hz, `elec_hollow_kick` ≈ 64 Hz). La vélocité règle déjà le gain du coup.

**Quel style reçoit quel kick.** Une table dans `StudioDrums.kt` à côté de `kickVoice` :

| kick | styles |
|---|---|
| `x0xproc1-kick` | acid_techno, dnb, dubstep, trance ; de peu : acid_house, liquid_dnb ; à l'essai (queue plus courte) : jump_up, neurofunk ; à l'essai (égal ou rebond ôté) : boom_bap, uk_garage, riddim, tech_house |
| `sdbkit-kick` | detroit, minimal, retro_techno |
| `bd_tek` | à l'essai : hard_techno (rebond ôté, coup en baisse), gabber (queue courte, contre le style), acidcore (incertain) |
| `bd_ada` | à l'essai : jungle (rebond ôté, coup égal) |
| `elec_hollow_kick` | à l'essai au gain maximal : afrobeats, disco, grime, jersey_club, lofi, pop, reggaeton, synthwave, trap |
| voix synthétisée (inchangée) | afro_house, amapiano, deep_house, drill, house, phonk, speed_garage, techno, industrial_techno |

Ordre conseillé pour le lot : d'abord les 7 styles où le coup gagne à niveau égal (acid_techno, detroit, dnb, dubstep, minimal, retro_techno, trance), puis les styles « à l'essai », un par un, chacun avec son rejeu et son écoute.

**Preuves attendues du lot.** Un test rouge puis vert par style touché : le critère « kick enterré » du banc song sur l'export (`ps_measure --punch`), le rebond (< 1 dB) sur le kick seul, `scripts/live-bench.sh` sans alerte, ni NaN ni saturation dans `scripts/host-tests.sh`. Et l'écoute de Benjamin sur les MP3 avant-après avant de généraliser.

**À surveiller.**
- Le rumble (pad 3 de techno, industrial_techno, hard_techno) est calé sur la queue du kick synthétisé : avec `bd_tek` sur hard_techno, la queue raccourcit (320 → 215 ms), le rumble est à réécouter.
- Les réglages de voix du kick (`SetPadVoiceParam` : accord, decay, drive, clic) n'agissent plus sur un pad qui porte un échantillon : l'écran qui les montre doit le dire ou les masquer.
- Les projets enregistrés : le choix du kick doit s'écrire dans le projet (nom du fichier), pour qu'un projet ancien garde son kick synthétisé.
- Le gain de +6 dB dépasse la pleine échelle avant le limiteur, qui le rattrape (la sortie ne dépasse jamais −1,2 dBFS) mais travaille plus : à n'adopter que si l'écoute le confirme, sinon rester à 0 dB.
- Même sans +6 dB, le limiteur travaille bien plus dans minimal, retro_techno et acid_house (colonne « au plafond du limiteur » du § 4) : à réécouter (pompage).

## 7. Limites

- Personne n'a écouté : tout repose sur des mesures. Les MP3 avant-après sont là pour ça.
- La « montée » est un reflet, sur le chemin direct, du critère officiel de l'export ; elle ne le remplace pas. Elle grossit quand l'ancien kick traînait avant le coup : lire la colonne « coup ».
- 45 secondes par morceau : acidcore n'a que 2 coups mesurables, et un style dont le kick n'arrive que plus tard dans le morceau est mesuré sur peu de coups.
- Le bruit de mesure va de 0,2 dB à plus de 1 dB selon le nombre de coups ; le rebond est lu sur un seul coup (riddim : 1,0 à 1,6 dB entre deux passages).
- Les licences reposent sur ce que déclarent les sources (dépôt stargate-sample-pack, pages Freesound relues pour les trois sons de Sonic Pi) : voir § 2.
- Les 22 aperçus MP3 d'un premier essai ont été retirés de l'arbre de la branche, mais restent dans son historique (commit `5aa2b004a`), dont un aperçu d'origine douteuse (Freesound 509597). À savoir avant toute fusion de cette branche : ne reprendre que les fichiers, pas l'historique.

## 8. Critique à l'aveugle

Un relecteur neuf, qui n'avait pas écrit ce document, a été chargé de le contredire et de remesurer quelques chiffres avec ses propres scripts. Ce qu'il a changé :

- **Faux, corrigé** : « le kick actuel a plus de 84 % de son énergie sous 60 Hz dans 33 styles sur 37 ». C'était un effet de la fenêtre de Hann sur un son court ; sans fenêtre, c'est 3 à 73 %. La colonne appelée « 60–250 Hz » mesurait en fait 60–150 Hz. Les parts par bande ont été refaites (En bref, § 3) et retirées du tableau du § 4.
- **Trop beau, corrigé** : gabber +12,5 dB, jump_up +5,6 dB, neurofunk +3,5 dB, jungle +3,1 dB étaient donnés comme des gains du kick. La montée a été coupée en « coup » et « avant-coup » (§ 3) : le coup ne gagne que +0,6, +0,6, +0,6 et −0,2 dB. « Mieux dans 22 styles » est devenu « le coup gagne dans 7 styles à niveau égal ».
- **Choix changé** : pop. `bd_ada` à +6 dB était noté « gagne » (+1,4 dB de montée) ; or son coup ne sortait pas plus (−0,4 dB), le gain venait de l'avant-coup, et le mix perdait 1,6 dB. Remplacé par `elec_hollow_kick` à +6 dB (coup +0,8 dB, avant-coup inchangé, mix −0,3 dB) ; le MP3 avant-après de la pop a été refait. La phrase « le kick enterré de la pop est une affaire de niveau et de mix » a été retirée : rien ne la prouvait.
- **Précisé** : seul `x0xproc1-kick` est raccourci, les quatre autres fichiers sont la source entière (§ 5) ; le bruit de mesure annoncé (0,2 dB) était trop bas (§ 3) ; le rebond est lu sur un seul coup.
- **Licences** : la CC0 de Sonic Pi est une déclaration d'ensemble, du même genre que celle du dossier `freesound/` de stargate, que ce document refusait. Les pages Freesound des trois sons retenus ont donc été relues (toutes « Creative Commons 0 », § 2.1) ; le risque qui reste est écrit au § 2.2.
- **Confirmé par sa contre-mesure** : hard_techno (montée −3,1 dB chez lui, rebond 2,1 → 0,3 dB) ; la fin du rebond de jump_up et de jungle ; les cinq WAV (corrélation ≥ 0,99999 avec la source, continu ≤ 0,72 %) ; tout le plan d'intégration du § 6, relu dans le code.
- **Non confirmé** : il annonçait une sortie au-dessus de la pleine échelle (+1,8 dBFS). Remesuré : aucun rendu ne dépasse −1,2 dBFS, le plafond du limiteur (son chargeur additionnait sans doute les deux canaux). Ce qui est vrai : le limiteur est plus souvent à son plafond avec certains choix, d'où la colonne « au plafond du limiteur ».

## Relecture neuve (2026-12-01, lot eq/kicks-libres-moteur)

Sous-agent neuf, sur le diff propre au lot (origin/eq/kick-creux..tête). Rien de grave.
- Thread audio : `renderSample` sans allocation, verrou, log ni JNI ; décodage seulement dans `prepare()`. Lectures dans les tables bornées. Projets sauvegardés : plages bornées des deux côtés.
- Corrigé (rouge puis vert) : un changement de voix remet aussi les réglages du kick enregistré (fichier, hauteur, gain) ; un second `prepare()` ne réécrit plus les tables pendant le rendu.
- Laissé au chef (écran hors du lot) : `RhythmScreen.kt` affiche un nom de pad vide pour `KICK_SAMPLE` au lieu de « Kick » ; correction proposée : `?.takeIf { it.isNotEmpty() }` avant le repli sur `DrumKitInfo.names[lane]`.

## Choix de Benjamin après écoute (2026-12-01)

Minimal et jungle gardent le kick studio (« on garde l'avant »). Les sept autres styles prennent le kick libre. bd_ada reste dans le moteur, mais aucun style ne l'utilise.
