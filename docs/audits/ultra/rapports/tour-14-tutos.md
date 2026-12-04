# Tour 14 — tutos (robot + sièges IA)

Code testé : d90274353f7ca86e94f22c9dffdf79d08c780dae (branche eq/rapport-v16).
Rôle : testeur (code de l'appli ni lu ni modifié). Sorties : `docs/audits/ultra/sieges/tour-14/`.

## Banc

| Lot | Selftest | Tampon |
|---|---|---|
| lotA (4 sièges) | 338 verts, 0 rouges, 0 en quarantaine, 122 sautés | vert |
| lotB (1 siège) | 320 verts, 0 rouges, 0 en quarantaine, 104 sautés | vert |

## Robot : `scripts/bench/tuto-sweep.sh`, 37 parcours

- 0 chapitre bloqué, 0 grave.
- 6 textes coupés, tous au chapitre 3 de techno (ar à 200 %, ja à 130 %) : gêne, déjà connue (« techno chapitre 3 »).
- 9 « amenée ratée » qui viennent du banc (geste du robot), pas de l'appli.
- Détail : `sieges/tour-14/robot/comptes.txt`, `robot/screen.tsv`.

## Sièges et oracles (par niveau)

| Siège | Niveau | Mission | Style, langue, écran | Oracle |
|---|---|---|---|---|
| lotA/a | 0 curieux | tuto-facile | lofi, fr, police 200 % | réussie : 13 chapitres sur 13, Bravo |
| lotA/b | 1 débutant motivé | tuto-facile | afrobeats, ar (droite à gauche) | réussie : 15 sur 15, Bravo |
| lotA/c | 2 moyen | tuto-pro | boom_bap, en, tablette 8 pouces | réussie : 14 sur 14, Bravo |
| lotA/d | 3 confirmé | tuto-pro | deep_house, es, police 130 % | **partielle** : 13 sur 14, sans Bravo |
| lotB/a | 4 pro | tuto-pro + export | phonk, de, tablette 11 pouces paysage | réussie : 14 sur 14, Bravo ; export WAV et pistes séparées faits |

## Défauts neufs

Format : sévérité · chemin pour rejouer (siège #écran) · phrase d'acceptation · fichier probable (d'après l'écran).
Les défauts déjà listés dans `EN-COURS.md`, `docs/lots/*.md` ou le rapport du tour 12 ne sont pas recomptés.
Hors champ (lots ouverts) : sons DnB, charge du moteur, `ui/Spaces.kt` à 200 %, barre d'outils de la chronologie.

### Bloquants

Aucun.

### Graves

- **G1 · tuto deep_house Pro, chapitre 11, étape 2 : impossible à finir.** lotA/d #224 à #247. Automatiser « Corte » (coupure) sur Acordes ne valide jamais ; « Muéstramelo » ne montre rien ; le Bravo final reste à « Te queda 1 paso ».
  Acceptation : « J'automatise la coupure des Accords comme demandé, l'étape se valide et j'obtiens le Bravo du tuto. »
  Fichier probable : contrôle d'étape du tuto (automation), recette du chapitre 11 deep_house.
  Note : le robot passe ce chapitre (chemin différent) ; à rejouer d'abord, « tenté » jusque-là.

### Gênes

Tuto, validation des étapes :
- **N1** · lotA/d #202, #213 · deep_house ch. 11 étape 1 : l'envoi de réverb sur Acordes ne valide pas, seule Caja valide. Acceptation : « L'envoi demandé sur la piste nommée valide l'étape. »
- **N2** · lotA/d #67 · « Conseguido » donné alors qu'une case est en Suave au lieu de Fuerte. Acceptation : « L'étape ne se valide que quand toutes les frappes ont la force demandée. »
- **N3** · lotA/c #35 · « Some hits still need to be softer… » ne dit pas lesquelles, et « Soft » ne valide pas. Acceptation : « Le message montre les frappes à adoucir, et les mettre en Douce valide l'étape. »
- **N4** · lotA/d #32 · appui long sur le clap : pas de fiche « Medio », et l'étape se valide quand même. Acceptation : « L'appui long ouvre la fiche de force ; l'étape attend le bon réglage. »
- **N5** · lotA/d #105 · Deshacer (annuler) laisse le Bravo affiché. Acceptation : « Si j'annule le geste qui a validé, le Bravo disparaît et l'étape redevient à faire. »
- **N6** · lotA/a #161 · lofi ch. 8 « Créer la partie Couplet » : « Étape 1/3 · Déjà fait ! » puis le tuto repart à l'étape 1. Acceptation : « Une étape déjà faite passe à la suivante, le tuto ne revient pas en arrière. »
- **N7** · lotA/b #40 · « سأفعلها » (Je le fais) replie la carte mais reste sur la mesure 1 au lieu d'aller à la mesure 2. Acceptation : « Après Je le fais, l'écran montre la mesure demandée. »

Tuto, « Montre-moi » et « Y aller » :
- **N8** · lotA/a #25 · Montre-moi affiche Do majeur au lieu de Fa. Acceptation : « Montre-moi joue et affiche la tonalité que le texte demande. »
- **N9** · lotA/a #186, lotA/b #152 · le texte dit −1 dB, Montre-moi met −4 et l'appli accepte −4. Acceptation : « Montre-moi et la validation utilisent la valeur écrite dans la carte. »
- **N10** · lotA/d #36 · Muéstramelo met tout à 100 %, sans notes fantômes. Acceptation : « Montre-moi montre les notes fantômes demandées. »
- **N11** · lotA/c #97 · « Take me there » ouvre HI-HAT au lieu de Snare. Acceptation : « Y aller ouvre la piste nommée dans la carte. »
- **N12** · lotA/c #9 · « Listen to the example » change « Kit : Studio » en « Kit : Custom ». Acceptation : « Écouter l'exemple ne change pas mon kit. »

Tuto, textes et noms :
- **N13** · lotA/c #155, #176 · le texte parle de piano électrique, la piste créée est « Melody Strings ». Acceptation : « Le son créé est celui que la carte annonce. »
- **N14** · lotA/b #15, #20 · le kit affiche « Boom bap » dans un projet afrobeats. Acceptation : « Le nom du kit correspond au style du projet. »
- **N15** · lotA/b #22, #66 · en arabe : le shaker s'appelle « هاي هات » (charleston) ; basse dite « الباص » puis « البيس » ; titres de chapitres décalés. Acceptation : « Chaque instrument a un seul nom juste, partout. »
- **N16** · lotA/c #216, #221 · la feuille de partage dit « My project 1 » alors que le projet devient « My song », et « 3 parts » pour 8. Acceptation : « Le partage affiche le vrai nom et le vrai nombre de parties. »
- **N17** · lotA/a #47, lotA/c #136 · deux boutons « Copier sur les mesures suivantes » identiques ; le texte dit « Copy to the next bars » et le bouton « Copy » ; « 3 notes of bar 4 ». Acceptation : « Un seul bouton, qui porte les mots de la carte. »
- **N18** · lotA/a #11 · P055 « Avant de commencer » jamais montré (aussi pas vu par lotA/c, P057). Acceptation : « L'écran Avant de commencer apparaît au premier tuto. »

Tuto, carte qui cache l'écran :
- **N19** · lotA/a #171 · le bouton « + D · Pont » est sous la carte du tuto. Acceptation : « Le bouton que la carte demande reste visible. »
- **N20** · lotA/a #146 · la carte ouverte (⌃) couvre tout l'écran et les onglets. Acceptation : « Carte ouverte, je vois encore les onglets et la zone de travail. »
- **N21** · lotA/c #207, lotA/b #152 · mix du ch. 12 : les noms des pistes (Chords, Melody) sont sous la carte, les faders sont anonymes. Acceptation : « Je lis le nom de chaque fader pendant l'étape de mix. »
- **N22** · lotA/c #186 · arrangement : une seule ligne visible derrière la carte. Acceptation : « Je vois au moins les pistes de l'étape. »
- **N23** · lotA/c #26 · la carte couvre la grille et les puces « 1 mesure / 2 / 3 / 4 ». Acceptation : « Les puces de longueur restent touchables. »
- **N24** · lotA/a #136 · la note longue est à moitié cachée en haut de la grille. Acceptation : « La note demandée est entièrement visible. »
- **N25** · lotA/d #65 · la fiche Golpe (force) se ferme seule et le toucher tombe sur « ? ». Acceptation : « La fiche reste ouverte jusqu'à mon choix. »

Langue à droite à gauche, tablette, police :
- **N26** · lotA/b #25 · en arabe, la grille rythmique et sa flèche « 1 → » restent de gauche à droite. Acceptation : « En arabe, l'aide de la grille suit le sens de lecture (ou le dit clairement). »
- **N27** · lotA/b #87 · « + المسار » coupé au bord gauche, flèche dans le mauvais sens. Acceptation : « Le bouton d'ajout de piste est entier et sa flèche pointe vers lui. »
- **N28** · lotA/b #159 · la ligne du fichier enregistré est coupée après « Music › BenStudio: ». Acceptation : « Je lis le nom complet du fichier enregistré. »
- **N29** · lotA/c #148 · onglet « Sou→ » coupé sur tablette 8 pouces. Acceptation : « Sur tablette, chaque onglet est lisible en entier. »
- **N30** · lotA/d #137, #8 · à 130 % : bandeau Bravo coupé, « + Pista » coupé. Acceptation : « À 130 %, le Bravo et le bouton d'ajout de piste sont entiers. »
- Hors champ (lot ouvert `ui/Spaces.kt` à 200 %), noté sans compter : lotA/a #41 « Regarde, j… », #18 aide des pads et « Cymbale FX », #1 carte « J'apprends » coupée par « ↓ 7 autres ».

Mots restés en anglais ou faux (une seule gêne) :
- **N31** · lotA/b, lotA/d · en ar : Tempo, Dorian/Blues/Phrygian, Boom bap, Live, le « m » latin des accords, FX/L/R, Streaming ; en de : die Roll, Distortion, Auto (Stil), ×2 au lieu de ×4 (lotB/a) ; en es : 11 mots (liste dans `lotA/d/rapport.md`). Acceptation : « Aucun mot anglais ou mal traduit dans le tuto en arabe, en espagnol et en allemand. »

Niveau pro (lotB/a, phonk, de, tablette 11 pouces paysage) :
- **N32** · lotB/a #115 · « Geschafft » donné pour le roll ×4 alors que « ↗ Steigend » n'était pas choisi. Acceptation : « L'étape du roll attend le sens demandé. » (zone validation)
- **N33** · lotB/a #163, P100 · l'aide « Spur für Spur » parle de « mit/ohne Sends », mais aucun réglage Sends n'existe à l'export en pistes séparées. Acceptation : « Le choix avec ou sans envois que l'aide promet est là. »
- **N34** · lotB/a #133 · « Bring mich hin » (Y aller) laisse le pli des effets fermé sous la carte ; la consigne dit « Clipper », l'effet s'appelle « Soft Clipper ». Acceptation : « Y aller ouvre l'endroit où ajouter l'effet, avec son vrai nom. » (zone aides)
- **N35** · lotB/a #50, #17, #57 · la consigne parle de F2, C3 et G♭ ; le piano roll n'étiquette que C2 et écrit F♯ ; « G♭ in Takt 3 » sur une boucle de 2 mesures. Acceptation : « Les notes de la consigne se lisent telles quelles dans la grille. »

## Revus, toujours là (déjà connus, non recomptés)

- Écrans qui bougent sous le doigt (lotA/d #126).
- Pas de case pointillée au ch. 12 (lotA/b #138).
- lotB/a : nom de pad « Kick FX » au lieu de « Studio-Kick » (#20), « Kopieren » au lieu de la phrase de la consigne (#78), « Bravo » et « Beispiel übersprungen » ensemble (#91), brique « 8 Takte » annoncée à 2 (#99), « Alle Pads » coupé (#27), pistes séparées sans Acid 303 ni Remix (#164).
- Techno ch. 3 : textes coupés à 200 % en ar et à 130 % en ja (robot).

## Écarts de méthode

- Les sièges (sous-agents) n'ont pas toujours joué un seul geste par appel : plusieurs gestes d'un coup, appels en parallèle, une boucle shell, des tubes (lotA/b, lotA/d). Les oracles restent lus ; les chemins notés sont rejouables.
- Le tampon du selftest contient HEAD : un commit de textes sous `docs/` l'a invalidé avant le lancement du lot B. Réparé par `git reset --soft` sur le code testé (le code n'a pas changé). Règle : committer seulement après les bancs.

## Verdict

0 bloquant, 1 grave, 35 gênes neufs. Le robot ne voit rien ; les sièges trouvent surtout des validations d'étapes trop souples ou trop strictes, et la carte du tuto qui cache ce qu'elle demande.

## Liste triée par zone (pour les lots de réparation)

1. **Tuto, validation et aides** (`ui/tuto/…` contrôle d'étapes, Montre-moi, Y aller) : G1, N1 à N12, N32, N34 → un lot de 15.
2. **Tuto, carte et textes** (carte du tuto, recettes des chapitres, noms) : N13 à N25, N35 → un lot de 14.
3. **Langues, tablette, police** (i18n, mise en page) : N26 à N31, N33 → 7, trop petit seul : à joindre au prochain lot i18n ou export.
