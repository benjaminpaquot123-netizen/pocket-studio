# Tour 10 : rejeu de tous les chapitres du tuto (auto-tests du banc)

**Code testé : origin/eq/paquet-tuto d52d9c6d9.**
Rôle : testeur, auto-tests du banc seulement (pas de siège IA libre). Code de l'appli ni lu ni modifié.

## Banc
- `scripts/bench/selftest.sh` : **vert**, 389 verts, 0 rouge, 0 en quarantaine, 163 sautés (tous connus). Tampon : `preuves/selftest.ok`. Un premier passage (mêmes chiffres) a été refusé parce que j'avais commité pendant qu'il tournait (empreinte = HEAD) ; relancé sans commit, vert.
- Rejeu complet : `TutoJourneyTest` (élève simulé qui fait chaque étape de chaque chapitre, jusqu'au Bravo), 37 cours × 2 séries (Facile, Pro) × 6 langues (fr, en, de, es, ar, ja) + jump_up sous charge = **445 parcours, 445 verts, 0 échec** (42 min, garde « sortie figée » montée à 120 min : à 20 min elle coupe ce test long qui n'écrit rien).
- Balayage `scripts/bench/tuto-sweep.sh` (validation 1920 étapes, textes 6407 dans 15 langues, écran) : comptes dans `preuves/comptes.txt`, lignes dans `preuves/*.tsv`.

## Niveaux
Le banc n'a que deux séries. Lecture : **curieux** et **débutant motivé** = série Facile (le curieux surtout via le balayage écran : police 200 %, petit téléphone, langues longues) ; **moyen** = série Pro.

| Niveau | Chapitres bloqués | Étapes validées sans le bon geste | Panneau qui ne dit pas quoi faire | Écran |
|---|---|---|---|---|
| curieux (Facile, 200 %) | 0 | voir G1, G2 | G1 | G4 (techno ch. 3) |
| débutant motivé (Facile) | 0 sur 222 parcours | G1 (9 cours), G2 (house ch. 12, toms) , G3 (3) | G1 | G4 |
| moyen (Pro) | 0 sur 222 parcours | G1 (10 cours), G2 (toms, reggaeton), G3 (10) | G1 | G4, G5 |

Aucun chapitre bloqué pour l'élève simulé, dans aucune langue. Limite : cet élève fait toujours le bon geste ; le banc ne mesure ni la compréhension ni l'hésitation (pas de siège IA, consigne de la fiche).

## Défauts

### Bloquants : 0

### Graves : 5 (+ 1 noté à part, voir plus bas)

**G1 : « rien à toucher » alors que l'étape n'est plus faite.** Gravité : grave.
Acceptation : « Si j'annule ce que je venais de faire dans une étape, le panneau me redit ce qu'il faut faire au lieu de dire que c'est déjà fait. »
Où : étape « variation » des chapitres Transitions / Parties (`changed:drums:Drop 2` ou `Drop B`) : house F12 + P13, deep_house F10 + P10, tech_house F10 + P11, jump_up P13, dubstep P13, afro_house F8 + P8, speed_garage F10 + P11, amapiano F8 + P8, neurofunk P13, jungle P13 (16 graves) ; plus 22 finitions du même type (ex. acid_techno ch. 6 étape 3 `make_drop` : 14 changements défaits, le panneau dit « rien à toucher »).
Preuve : `preuves/validation.tsv`, famille `deja-fait-faux`.

**G2 : étape cochée avant le compte demandé.** Gravité : grave.
Acceptation : « L'étape ne se coche qu'après les N cases que la consigne demande, et “Montre-moi” en pose bien N. »
Où : house Facile ch. 12 étape 3 : cochée après 1 case sur 4 (« pad Shaker, touche 4 cases, une par temps de la mesure 1 ») ; « Montre-moi » n'en pose qu'1 sur 4. Même famille en finition : toms des transitions deep_house F/P ch. 10 (2 sur 4, cochée à 1), afro_house F/P ch. 10 (3 sur 4), reggaeton P12 fill (2 sur 3, cochée à 1).
Preuve : `preuves/validation.tsv`, familles `compte-faux`, `montre-moi-court`, `validee-1-sur-n`.

**G3 : étape de batterie qui demande des coups doux, cochée avec les forces d'avant.** Gravité : grave.
Acceptation : « Quand la consigne demande un coup doux (fantôme), l'étape ne se coche pas tant que je ne l'ai pas rendu doux. »
Où : house P2 kick (« le coup doux du pas 15… le jack de Chicago »), afro_house P2 kick, amapiano F2 kick, gabber F3 clap, jersey_club P3 clap (5). Finition voisine : deep_house P2 charleys, « Montre-moi » ne change aucune nuance.
Preuve : `preuves/validation.tsv`, famille `velocite-non-verifiee`. Note : le paquet testé contient déjà des commits « tuto drum steps asking softer hits » ; ces 5 cas restent ouverts sur d52d9c6d9.

**G4 : techno, chapitre 3 (clap) : aucune case de la grille visible en arrivant.** Gravité : grave.
Acceptation : « En arrivant à l'étape du clap, panneau replié, je vois au moins une rangée de cases où poser mes coups. »
Où : techno Facile et Pro ch. 3, 21 cas : fr, de, ar, ja, hi ; pliable 200 %, phone360 100/130/200 % (Pro), phone360 200 % (Facile).
Preuve : `preuves/screen.tsv`, famille `grille-cachee`.

**G5 : techno Pro ch. 3 : « Lire la suite » couvre toute la grille.** Gravité : grave.
Acceptation : « Après “Lire la suite”, je vois encore des cases de la grille (8 avant, 0 après aujourd'hui). »
Où : pliable 130 %, fr, de, ja.
Preuve : `preuves/screen.tsv`, famille `consigne-depliee-cache-grille`.

### Moyens : 2

**M1 : consigne coupée à l'écran (techno ch. 3).** Acceptation : « Je lis la consigne en entier, sans texte coupé, en japonais, hindi et français, police 100 à 200 %. » 36 cas (ja, hi, fr ; phone360 et pliable), ex. « À toi : sur le pad « Clap », pose les temps 2 et 4, puis son fantôme… » coupé en phone360 100 %. Preuve : `preuves/screen.tsv`, `texte-coupe`.

**M2 : la consigne ne cite pas le nom écrit sur le bouton.** Acceptation : « Le mot de la consigne est celui que je vois sur le bouton, dans ma langue. » 51 cas : pl « Efekty » (chapitre Mastering, 17), de « Cutoff » (Effets, 9), pl « Werbel » (Transitions, 4), ja « 終了 » (Parties, 4), ar noms des basses et « قوة الضربة » (8), ko/ja/id « à la main » (6), tr « Seviye » (Partage, 2), ja « マイソング » (1). Preuve : `preuves/text.tsv`, `nom-cite-absent`.

### Légers
- 180 consignes de plus de 100 caractères (ja 25, de 23, hi 21, autres ≈ 11) ; 1099 au-delà de 200 dans le détail du balayage (`text-long200.tsv`, non copié). Preuve : `preuves/text.tsv`, `trop-long-100`.

### Banc (pas l'appli)
- 5 amenées ratées du balayage écran (techno ch. 3, phone360 200 % : « le tuto n'est jamais venu », « tuto_chapters introuvable ») : ces cas-là n'ont pas été mesurés.

## À part : zones d'un correcteur déjà au travail
- **Notes basse / pad / lead (G3 bis, grave, 8 cas)** : étapes de notes qui demandent une nuance, cochées avec les forces d'avant : tech_house P3 basse, amapiano P5 basse, liquid_dnb P5 basse, pop P6 basse, disco P4 pad, lofi P2 pad, disco P5 lead, jersey_club P6 lead. Acceptation : « L'étape de notes qui demande des notes douces ne se coche qu'une fois les notes rendues douces. »
- **T35 (mixeur)** : rien de neuf vu par le banc sur le chapitre Mix (les 445 parcours le passent ; aucune ligne de balayage sur le chapitre Mix). Le pl « Efekty » de M2 touche le chapitre Mastering, pas le mixeur.

## Captures
Aucune : le balayage écran écrit ses constats en lignes (position, texte, cases visibles), sans image. Pas de pastille REC à masquer.

## Ce qui n'est pas vert
- Balayage écran limité au chapitre 3 de techno (échantillon du banc), 5 amenées ratées.
- Le banc ne joue que Facile et Pro : les niveaux curieux / débutant / moyen sont une lecture, pas trois séries.
- Pas de siège IA (fiche) : hésitations et compréhension non mesurées.
