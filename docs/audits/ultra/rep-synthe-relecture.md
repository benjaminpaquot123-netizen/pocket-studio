# REP-SYNTHE : relecture neuve

relu : 68a78824ee99b9e91ddb23b18675ea40c04d992d

Relecture neuve de l'écart, paquet 47 (2026-12-22, un autre relecteur) : textes seuls, aucun code changé ; filtre du module app juste. 3 mineurs de rédaction : « environ 98 dp » vaut « jusqu'à 98 dp » (0 à taille normale) ; project-model entier non rejoué sur cette tête ; point 5 de la relecture périmé. 0 bloquant, 0 grave. La relecture d'avant suit, inchangée.

Relu : 97c3123f0756b7bcee3714ef9e9f1c21063df469

## Vérifié, et comment
**Rien n'a été joué** : ni Gradle, ni banc, ni capture. Tout vient de la lecture du code ; les hauteurs plus bas sont calculées, pas mesurées. Que `ThumbBarBigTextTest` et `Coquille3SeatTest` soient verts reste à prouver par leur passage.

**Lu** : la reprise 3769a7b7, `SynthScreen.kt` et `PianoRoll.kt` autour d'elle, les deux tests visés, `RepSyntheScreenTest`, `docs/decisions/rep-synthe.md` (avec ses deux lignes pas encore commitées), l'ancienne relecture. Le reste du lot n'a pas été relu.
- Fusion : `synth` et `acid` sont identiques entre 3769a7b7 et HEAD ; aucun fichier de `app` ou `project-model` changé par la branche ne diffère après la fusion.
- `registre-echecs.tsv` : toutes les lignes des deux parents sont là (34 et 36 lignes ; 39 après fusion).
- Tests : la reprise n'en touche aucun ; les deux tests rouges sont inchangés depuis le début du lot. Aucun test affaibli.
- Défilement vers la grille : demandé seulement par le toucher sur « Notes », une fois ; revenir d'un autre onglet ne bouge ni la page ni le zoom. Avec le clavier flottant (page plus courte), la première rangée vient quand même en haut. Tuto, tablette et téléphone couché : pas concernés.
- Octave serrée : les boutons gardent 48 dp, le mot ne couvre que leur bord vide (15 dp de vide, 8 pris). Clavier flottant, tablette et téléphone couché gardent l'ancien dessin.
- MISC-12 (Mode simple, 200 %, 360 dp) : la carte a environ 304 dp de large, donc pas de resserrement ; « Octave 4 » passe dessous, entier, comme avant la reprise. La phrase tient.
- Interdits : pas de fichier audio ni de clé dans le lot ; pas de nom de modèle dans les messages des commits propres au lot (ceux trouvés viennent de l'intégration).

## Bloquant
Aucun.

## Grave
Aucun.

## Gêne
1. **Neuf. T17-33 ne tient plus sur petit téléphone ni à 130 %** (`SynthScreen.kt:359`). La page s'arrête maintenant sur la première des trois rangées d'outils : la grille commence vers 200 dp sous le haut de la page, contre 102 avant (64 dp gardés, plus la règle des mesures). Elle perd donc environ 98 dp. Calcul avec les barres du test (176 dp) :

   | Écran | Grille vue | Moitié d'écran | Avant la reprise |
   |---|---|---|---|
   | 392 × 852 (le test) | 476 | 426 | 476 |
   | 360 × 780 | 404 | 390 | 404 |
   | 360 × 640 | 264 | 320 | 362 |
   | 411 × 914 à 130 % | 327 | 351 | 380 |
   | 360 × 780 à 130 % | 224 | 300 | 322 |

   À taille normale sur un téléphone courant, la phrase tient. Classé gêne : la grille reste bien visible et un glissement montre le reste. Piste : garder la rangée du zoom seulement si la moitié d'écran reste à la grille. Le test ne joue que 392 × 852.
2. **Neuf. À 130 %, le gain d'octave n'est prouvé qu'en français** (`SynthScreen.kt:648-653`). Il manquait 11 dp, le resserrement en rend 16 : marge de 5 dp. Un titre plus long (« Klawiatura », « Tastatur », ou « Pads d'accords » en français) risque de passer encore sur deux lignes et de reprendre 28 dp aux touches. Rien n'est coupé. Non mesuré.
3. (repris) **T17-33, la grille ne vient que par le bouton « Notes »** : « Ouvrir dans Notes » sans pointillés, ou un retour sur le synthé resté en Notes, laisse la page en haut.
4. (repris) **T17-04, la page bouge à chaque case touchée** (`AcidScreen.kt:153-159`) quand « Accent » et « Slide » sont sous le bord : la case suivante peut avoir bougé sous le doigt. Testé seulement à taille normale.

## Détail
5. **Neuf. Prix sous-estimé dans la décision** : la ligne T17-33 dit que la grille perd « la hauteur de cette rangée » ; c'est environ deux rangées (98 dp).
6. (repris) **CMA-34, touche Do** (`PianoRoll.kt:1754`) : en Do♯ majeur, la touche montre « Do3 », la grille dit « Si♯ ». Antérieur au lot.
7. (repris) **SONS-31-SUITE** : une note croisée pendant un déplacement est réunie puis emportée ; « Annuler » la rend.
8. (repris) **T17-73** : avec un instrument ou en Mode simple, le bouton mène au haut de la zone Son. Carte repliée : non prouvé.
9. (repris) **T17-58** : le dossier de sons reprend le retour dès 64 dp visibles.
10. (repris) **SONS-39** (`PianoRoll.kt:547-552`) : choisir la longueur déjà en place appelle quand même `setSteps` ; étape d'annulation vide possible, non vérifié.
11. (repris) **MISC-12, ACCORDS-DE** : téléphone couché et tablette debout non prouvés à 200 %.
12. (repris) **Preuves** : ACCORDS-DE n'a pas de commit rouge ; le vert de T17-04 change aussi son test. Le rapport le dit.

Verdict : 0 bloquant, 0 grave
