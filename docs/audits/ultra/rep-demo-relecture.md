# REP-DEMO : relecture neuve

relu : d3e750442143b3ca33125d47119fcf467b170571

Quatre relectures par des sous-agents neufs qui n'ont rien écrit du lot, en lecture seule (aucun test lancé par eux) : la première sur `ec02eb9113`, la deuxième sur `f017dc977b`, la troisième sur le code de `a4846c31b3` (dernier code de l'appli), la quatrième sur le rapport, les preuves et les points 2 à 8, à la tête `8d268631b43bd0b799a5b3337bbf60af42af4726` (tête du lot avant sa fusion avec le paquet 55).

## Trouvés et réglés
1. Moyen de la première, né du lot : la grille sautait de page sous le doigt et coupait le trait. Réglé par `f017dc977b`, avec un mineur (« Vider · Mesure n » grisé sur une mesure vide de la démonstration).
2. Moyens de la deuxième, d'avant le lot : la première image de « Montre-moi » arrivée pendant un trait prenait les cases suivantes ; une case touchée faisait sauter la page. Réglés par `a4846c31b3`.

## Ouverts
- V2-135, partiel : « Changer le son » et « Régler le son » choisissent encore la piste touchée. La quatrième relecture ajoute à ce que dit le rapport : « Fiche de la piste », puis les couches, la choisit aussi (`AppRootTrackSheet.kt:40`), et la ligne voulue du rapport ne couvre que « Changer le son » ; les couches se ferment en `:49`, et « Régler le son » change d'onglet (`AppRootTracks.kt:214`), sans fermeture. Fichiers interdits au lot.
- Mineur : dans les preuves de `9ce9a8aa63` et `3180277ae9`, `vert.xml` vient du passage du rouge suivant (`868e22b2d0`, `ec98973734`), pas du commit vert lui-même. Le test nommé y est vert et le code de l'appli est le même.
- Mineur, neuf : un toucher qui ne change rien au projet pendant « Montre-moi » laisse la démonstration continuer sans que la grille la suive.
- Mineur : un trait sur la deuxième mesure d'une démonstration, quand mon projet n'en a qu'une, ne pose rien, sans un mot.
- Les autres mineurs des relectures sont dans « Points laissés » et « À savoir » du rapport.
- Non contrôlé par les relecteurs : les totaux des tests, la qualité des traductions, un vrai téléphone.

## Self-test
Joué par le correcteur, sur `1f783140e7` (depuis : des textes seulement) : **ROUGE**, 399 verts, 2 rouges, 168 sautés. Les deux rouges sont le même test, aux deux passes : `BenchAmeneesProfilesTest#theAmeneeIsReady[tuto:jersey_club:8 lang=zh-CN device=foldable font=200 mode=pro]`, « amenée tuto:jersey_club:8 : le tuto repris n'est jamais venu ».

Rouge hérité, prouvé : la même classe rejouée sur la base fusionnée `69d0eca9f8`, dans un arbre à part, sans aucun code du lot, donne le même seul échec, avec le même message (68 tests, 1 échec, 34 sautés). Il est déjà noté dans `EN-COURS.md` pour REP-RESTES-ECRANS.

## Rouges constatés
Joués par le correcteur dans l'arbre de travail, avant correction, au contenu exact du commit rouge nommé. Preuves dans `rouges-constates/`.

rouge constaté : c790d4e60ebf647895bef37a5261c410ccdd407f : rejoué sur d2d5b591ce40aab62b645df8f65855e6e029245c : RepDemoTraitTest#aStrokeFromAnEmptyCellPaints, « the demonstration is over expected:<120.0> but was:<77.0> »
rouge constaté : 6d92eb014660254994c77d49cb9181444eed214f : rejoué sur f834ce6ac13819cd7648376841d1e46334c0b1c5 : RepDemoCoupesTest#aCutTakenAwayDuringTheSearchStaysAway, « expected:<[0.0, 0.45, 0.6]> but was:<[0.0, 0.3, 0.45, 0.6]> »
rouge constaté : 9ce9a8aa63d08df05f733afc9f1615cc89ade470 : rejoué sur f5be74df7b6cc79591551fcc86de57b5872d3452 : RepDemoPadPickTest#backGoesUpFromTheFolderToTheFolders, « the chooser stays open »
rouge constaté : 3180277ae9ee374331728b8f02a7cbc09fb1480f : rejoué sur 868e22b2d0de8002a8838523d83de59535031834 : RepDemoPadPickTest#thePadAimedAtIsAColouredSubtitle, « « Pour le pad … » is there »
rouge constaté : 6cd666fb04adc1d39cc80a409e461037a6cc24e3 : rejoué sur ec989737341e3ad37fda0f7c106837e89733de6e : RepDemoPadPickTest#favouritesOfOtherFamiliesAreTold, « the other families are told »
rouge constaté : d28f85f78be8a1b4a665b166d852b5396528ab26 : rejoué sur 2f7dd871ed19bcad50e0d43c8de492a27691afa8 : RepDemoRepliTest#oneBackLeavesWithASearchUnderTheFold, « one back leaves expected:<1> but was:<0> »
rouge constaté : 0a50519b30e164309a62ae716eccf38dcbfdf102 : rejoué sur 3b26f913328edad6de172d6ef367cb18ca8accf3 : CountWordsTest#aCountedWordGoesThroughThePluralRule, « A number and its word through tr(): « 1 parts » in English, « 2 takty / 5 taktów » lost in Polish. Use trCount(n, "1 …", "%d …") (a sentence with two counts: one trCount each, put in with %s), or list the text in never1 with why its number is never 1: »
rouge constaté : ec02eb9113b353dad572b483ecd286b2b4fd9fb4 : rejoué sur 058701715df8a7452b37b837b5ec5f8c4d498406 : RepDemoTrackBarTest#aLongPressOnAnotherTrackLeavesMineChosen, « nothing chosen by the press expected:<[]> but was:<[select 1]> »
rouge constaté : f017dc977b40e0ea2260f44325f76059e5a3426d : rejoué sur 1c54598a65c92216cdcf1e4214e9c2ddef445d65 : RepDemoTraitTest#aStrokeOnTheSecondBarKeepsItsPage, « my cells expected:<[16, 17, 18, 24]> but was:<[24, 16, 17]> »
rouge constaté : a4846c31b3567231b7ed7c2d795597cd268566ea : rejoué sur d1a4c8cca8907afb4e54c1ceb1aa3b3164ce940b : RepDemoTraitTest#aStrokeGoesOnOverTheFirstPicture, « the demonstration is over expected:<120.0> but was:<77.0> »

## Relecture neuve de la fusion avec le paquet 55 (2026-12-31)

Cinquième relecture, par un sous-agent neuf, en lecture seule : rien n'a été compilé ni joué. Fusion `d3e750442143` ; parents `60f12704ef` (REP-DEMO) et `7a0bb034dc` (REP-TUTO-7 et paquet 55).

### Contrôlé
- La fusion est celle que git fait seul (`git merge-tree` rend le même arbre) : aucune retouche à la main.
- Hors `docs`, la différence apportée par chaque côté se retrouve identique dans le résultat, et aucun fichier n'a été changé par les deux côtés. Rien n'est perdu.
- Entre `8d268631b4` et `60f12704ef` : un seul commit, qui ne change que ce fichier.
- « Montre-moi » contre le tuto de REP-TUTO-7 : la mise à l'écart de la démonstration (`rhythm/RhythmScreen.kt:896-915`) dépend de `TutoHints.step` et `TutoHints.demo`, toujours écrits de la même façon (`ui/AppRootTutoState.kt:215` et `:228`). Le défilement automatique vers les boutons s'arrête pendant une démonstration. Le repli du panneau par « + » ne touche ni la grille ni la bibliothèque.
- Appui long sur une piste (`synth/TrackBar.kt:221`), qui ne choisit plus la piste : indépendant du nouvel en-tête des parties ; aucun scénario du robot trouvé qui fasse un appui long sur une piste.
- Barre du haut, bandeaux, feuilles, défilement de la session : pas de croisement avec les écrans touchés par le lot.
- Signatures et appels des fonctions changées par le lot : concordants à la lecture. Textes : JSON valides, clés du lot présentes.
- Tests : la fusion n'en retire, n'en saute et n'en affaiblit aucun. `CountWordsTest` est celui du paquet moins deux exceptions, retirées par le lot comme sa fiche le demande. `scripts/bench/test_portes_bases.py` est celui du paquet.
- Aucun lien symbolique, aucun audio ; aucun secret trouvé par recherche des motifs courants.

### Pas contrôlé
- Compilation, tests, captures, CI, vrai téléphone.
- La qualité des traductions, et le contenu des nombreux fichiers texte de `docs`.
- Les changements de tests du paquet 55 lui-même (menu de BenStudio Test) : ils arrivent tels quels, pas jugés un à un.
- Les défauts déjà avoués de REP-TUTO-7 (`rep-tuto-7-relecture.md`) : ils arrivent avec le paquet, pas rejugés.

### Constats
- Bloquant : aucun.
- Grave : aucun.
- Moyen : aucun.
- Mineur : aucun.

Verdict : 0 bloquant, 0 grave
