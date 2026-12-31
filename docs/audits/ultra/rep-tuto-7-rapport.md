# REP-TUTO-7 : la fin de REP-TUTO-6, zone tuto (rapport)

Base : 78acbb98dbcf0533cd31b20c8b6c6f55d54905e4 (tête de `eq/rep-tuto-6` : REP-FILTRE d59f1528b7 et REP-RESTES-ECRANS 8d251b2a97, fusion 9a8678bd63). Code final : 6bcf5a84b (depuis, des textes et des pièces de sièges seulement). Ce rapport reprend les 8 points de REP-TUTO-6 (`rep-tuto-6-rapport.md`).

tests: *L31PlusTilesSeenTest *RepTuto6* *RepTuto7* *SimuConsignesTest *SimuCma47EtatsTest
fichiers: app/src/benTest/java/com/pocketstudio/bentest/RecetteReprise.kt app/src/main/java/com/pocketstudio/app/mixer/AutomationCard.kt app/src/main/java/com/pocketstudio/app/session/SessionScreen.kt app/src/main/java/com/pocketstudio/app/tuto/TutoController.kt app/src/main/java/com/pocketstudio/app/tuto/TutoPanel.kt app/src/main/java/com/pocketstudio/app/ui/AppRootTabAudio.kt app/src/main/java/com/pocketstudio/app/ui/AppRootTutoDoors.kt app/src/main/java/com/pocketstudio/app/ui/AppRootTutoLine.kt app/src/main/java/com/pocketstudio/app/ui/AppRootTutoState.kt app/src/main/java/com/pocketstudio/app/ui/AppSpaces.kt app/src/main/java/com/pocketstudio/app/ui/UnderTopBar.kt app/src/test/java/com/pocketstudio/app/guide/L31PlusTilesSeenTest.kt app/src/test/java/com/pocketstudio/app/mixer/RepTuto7CurveCardTest.kt app/src/test/java/com/pocketstudio/app/tuto/RepTuto6GraphTest.kt app/src/test/java/com/pocketstudio/app/tuto/RepTuto6ReachTest.kt app/src/test/java/com/pocketstudio/app/tuto/RepTuto7KnobTest.kt app/src/test/java/com/pocketstudio/app/tuto/RepTuto7PanelTest.kt app/src/test/java/com/pocketstudio/app/ui/RepTuto6AudioTest.kt app/src/test/java/com/pocketstudio/app/ui/RepTuto7AudioTest.kt app/src/test/java/com/pocketstudio/bentest/SimuCma47EtatsTest.kt app/src/test/java/com/pocketstudio/bentest/SimuConsignesTest.kt project-model/src/main/kotlin/com/pocketstudio/model/tuto/TutoChecks.kt project-model/src/main/kotlin/com/pocketstudio/model/tuto/TutoKind.kt project-model/src/test/kotlin/com/pocketstudio/model/tuto/RepTuto6ModelTest.kt scripts/bench/garde-classes.txt docs/lots/REP-TUTO-7.md docs/audits/ultra/rep-tuto-6-rapport.md docs/audits/ultra/rep-tuto-7-rapport.md docs/audits/ultra/rep-tuto-7-relecture.md docs/audits/ultra/sieges/rep/controle/rep-tuto-7 docs/audits/ultra/sieges/rep/controle/rep-tuto-7-2

controle: rep-tuto-7-2/a | code testé: 0a0ae6b56707b4141266d2cb89b91d6abb52aa0a | bloqués: 0 | graves neufs: 0
controle: rep-tuto-7-2/b | code testé: 0a0ae6b56707b4141266d2cb89b91d6abb52aa0a | bloqués: 0 | graves neufs: 0

« graves neufs: 0 » veut dire : aucun grave apporté par le lot. Le banc classe grave un défaut au-delà de 3 gestes (`fuse-reports.py:242`, `GABARIT-FICHES-V3.md:105`). Le siège a en a deux au-delà de 3 gestes, dont un seul que la fusion du banc garde grave (202) :

- écran 202, baisser les Accords de 2 dB, 6 gestes, revu par le testeur : **grave pour le banc**. Le lot ne change ni la console ni ses curseurs (`git diff 9a8678bd63 HEAD` : dans `mixer/`, seulement `AutomationCard.kt`).
- écran 230, « Y aller » n'amène pas au graphique, 7 gestes, « revu: non » : moyen au plus pour le banc (`gravity_of`). Le lot ne change pas `doIt` ; il n'a réparé que le bouton « Aller dans la partie », pas « Y aller ».

Les deux sont donc dits anciens par lecture du code ; **aucun n'a été rejoué sur la base**. Le tri revient au chef.

Siège a : téléphone couché 1200×540, tuto Techno, 16 chapitres sur 16, « Bravo » (écran 251). Siège b : téléphone debout, tuto Boom bap, 14 chapitres sur 14, « Bravo » (écran 155). Un sous-agent neuf par siège, en français, à 100 %, mode Pro. Les deux premiers sièges (`rep-tuto-7/a` et `/b`, sur e5ced224b, 16 et 14 chapitres, « Bravo » aussi) ont été rejoués parce que le code a changé après eux (RT6-7b).

Ce que les sièges ont vu de chaque point du lot :

| Point | Siège a (couché) | Siège b (debout) |
|---|---|---|
| RT6-1, RT6-2, RT6-8, RT7-1 | pas joué (autres langues, tailles ou écrans) | pas joué |
| RT6-4 | **pas prouvé en siège, « encore là » pour le testeur** : la Techno dessine dans la boucle du Drop (« Par partie »), que la règle des trois quarts (`curveAway`, courbe sur le morceau) ne regarde pas. Là, une bosse sur un tiers est acceptée (243) et une montée seule est refusée sans un mot (193, 238). Tenu par le seul test du modèle | pas atteint |
| RT6-5 | **pas prouvé, « encore là » pour le testeur** : avant toute courbe, la consigne normale est coupée et « dessine sur la boucle du Drop » reste sous « Lire la suite » (186, 229) ; le lot ne répare que le cas d'une courbe dessinée ailleurs | pas atteint |
| RT6-6 | pas atteint (les deux boutons pas proposés) | pas atteint |
| RT6-7a | vu : les 7 « + » à la suite, après un premier défilement (167) | vu : 8 parties, aucun défilement (112-120) |
| RT6-7b | vu : « Résonance : encore +15 » sur la ligne repliée, et le curseur amené, entouré : 0 geste pour le trouver (126), 6 avant | pas atteint |
| RT7-2 | vu : replié, le bouton de la partie suivante se lit sans « Lire » (152) ; le cas exact du chapitre de la courbe n'est pas venu | pas atteint |

## Défauts

Tout est « tenté ». « corrige: » est le mot du format, pas un constat : le siège a dit RT6-4 et RT6-5 « encore là » (tableau ci-dessus), et RT6-6 n'est tenté que par les boutons de besoin.

corrige: RT6-1 | gravité: moyen
corrige: RT6-2 | gravité: moyen
corrige: RT6-4 | gravité: moyen
corrige: RT6-5 | gravité: moyen
corrige: RT6-6 | gravité: moyen
corrige: RT6-7a | gravité: grave | rejeu impossible : consigne du chef, preuve par test Compose rouge puis vert
corrige: RT6-7b | gravité: grave | rejeu impossible : consigne du chef, preuve par test Compose rouge puis vert
corrige: RT6-8 | gravité: moyen
corrige: RT7-1 | gravité: moyen
corrige: RT7-2 | gravité: moyen

De REP-TUTO-6 :

1. RT6-1, la tuile de la page « + » se voit (540×1170, 200 %).
2. RT6-2, « Enregistrer » à portée, Mode complet, 130 % × 200 %, message fermé. Son reste (la ligne du tempo) est RT7-1.
3. `BenchAmeneesProfilesTest#theAmeneeIsReady[tuto:jersey_club:8 zh-CN foldable 200 pro]` : « déjà fait » par REP-FILTRE (c05a7b4562).
4. RT6-4, une courbe est « à sa place » à partir des trois quarts des mesures distinctes, aux deux densités.
5. RT6-5, panneau déplié couché : « où dessiner » se lit avant la consigne. Son reste (panneau replié) est RT7-2.
6. RT6-6, « Aller dans la partie » et « Mettre « Drop » dans le morceau » laissent le graphique en vue.
7. RT6-7a, couché, les parties s'ajoutent à la suite sans glisser, après un premier défilement ; RT6-7b, « Résonance » se lit sur la ligne repliée. Ce sont les deux « graves anciens » 1 et 2 de REP-FILTRE. Un premier siège a montré que RT6-7b n'était tenté qu'à moitié : le bouton nommé restait hors de l'écran, 6 gestes. Le chemin est donc tenté aussi (`AppRootTutoState.kt`) : quand un bouton de la consigne est réglé et que plus rien ne bouge depuis 0,7 s, le cadre et la page vont au bouton qui reste ; un réglage défait reprend son cadre. **Limite** : un doigt posé sans bouger 0,7 s sur le curseur, puis qui repart, peut devoir reprendre le bouton.
8. RT6-8, CMA-47 dit « touche trois fois le « + » de la ligne du Drop, pour lire « × 4 » ».

Mineur de REP-TUTO-6 : une courbe « Par partie » vide ne retire plus « Mettre « Drop » dans le morceau ».

De ce lot :

- RT7-1, « Même avec la ligne du tempo affichée, je l'atteins [« Enregistrer »] et il marche. » (`UnderTopBar.kt`.) Quand les barres prennent toute la page et qu'aucun message n'est ouvert, la bande de lecture s'efface tant que la ligne du tempo est là, et les lettres de cette ligne sont plafonnées comme celles des autres barres. **Effets à connaître**, seulement dans ces très grandes lettres : la bande s'efface sur tous les onglets qui la montrent, en Mode simple aussi, et emporte l'arrêt des pads, « Solo », « ⟳ Partie » et « ? » ; la page bouge quand elle part et revient ; chaque nouveau tempo relance les 12 s. « Lecture » reste dans la barre du pouce.
- RT7-2, panneau replié, « Je lis quoi faire sans devoir toucher « Lire ». » (`TutoController.kt`.) « Partie « Drop » créée… » devient un compte rendu, comme « Posé : … » : sous la consigne quand le panneau est déplié, la consigne seule quand il est replié.
- Graphique qui bouge de 1 à 2 courbes : « déjà fait » plausible, pas prouvé ; le test, vert d'emblée, mesure la hauteur de la carte à 200 %, pas la place du graphique.
- « Mettre « Drop » dans le morceau » à 128 parties : **pas fait**, voir « Restes ».

## Chemins

chemin: page « + », tuiles, hindi, 540×1170, 200 %, avec le tuto | test: L31PlusTilesSeenTest#hindiSmallPhoneAt200WithTheTuto
chemin: page Audio, message fermé, français | test: RepTuto6AudioTest#messageClosedInFrench
chemin: page Audio, message fermé, allemand | test: RepTuto6AudioTest#messageClosedInGerman
chemin: page Audio, message fermé, néerlandais | test: RepTuto6AudioTest#messageClosedInDutch
chemin: page Audio, après la ligne du tempo | test: RepTuto6AudioTest#theTempoLineLeavesAndICanRecord
chemin: page Audio, sous la ligne du tempo, français | test: RepTuto7AudioTest#recordUnderTheTempoLineInFrench
chemin: tuto couché, déplié, où dessiner | test: RepTuto6GraphTest#whereToDrawIsReadUnfoldedLyingDown
chemin: tuto, « Aller dans la partie » | test: RepTuto6GraphTest#afterGoToTheDropISeeTheGraph
chemin: tuto, « Aller dans la partie », petit téléphone | test: RepTuto6GraphTest#afterGoToTheDropISeeTheGraphOnASmallPhone
chemin: tuto, « Mettre « Drop » dans le morceau » | test: RepTuto6GraphTest#afterTheDropIsInTheSongISeeTheGraph
chemin: Structure couché, parties à la suite | test: RepTuto6ReachTest#everyPartIsAddedWithoutASwipeLyingDown
chemin: Structure, parties à la suite, petit téléphone | test: RepTuto6ReachTest#everyPartIsAddedWithoutASwipeOnASmallPhone
chemin: tuto replié, « Résonance » | test: RepTuto6ReachTest#theKnobLeftIsReadOnTheFoldedLine
chemin: tuto, le bouton qui reste vient sous le doigt, couché | test: RepTuto7KnobTest#theNextKnobComesLyingDown
chemin: tuto, le bouton qui reste vient sous le doigt, petit téléphone | test: RepTuto7KnobTest#theNextKnobComesOnASmallPhone
chemin: tuto replié, après « Créer la partie « Drop » » | test: RepTuto7PanelTest#afterTheDropIsMadeIReadWhatToDrawFolded
chemin: carte de la courbe, de 1 à 2 courbes, 200 % | test: RepTuto7CurveCardTest#theCardKeepsItsHeightAt200
chemin: consigne CMA-47 | test: SimuConsignesTest#cma47_filterCurve

Dans `project-model/src/test`, `RepTuto6ModelTest` : `aCurveIsInPlaceFromThreeQuartersOfTheBarsAtBothDensities`, `anEmptyCurvePerPartKeepsTheWayIntoTheSong`.

Rouge puis vert : a5775d73b / 65c41da4e, c9adbee31 / c5e4dd3d2, 194a8f1f8 / 1c6ba0e9e, a039a1440 / 59038a3bc, 46f7267f9 / 7d7e40166 (REP-TUTO-6) ; c6b1207bd / e247078b5 (RT7-1), c535f39f1 / 244c4a1d9 (RT7-2), afac1137c / 6bcf5a84b (RT6-7b, le chemin).

## Tests anciens changés

- `SimuCma47EtatsTest` et `SimuConsignesTest` (CMA-47) : « Automatiser un réglage » se touche maintenant au mot exact (`exact = true`). Raison : la ligne repliée du tuto cite ce bouton dans sa phrase, et une recherche « contient » touchait la phrase au lieu du bouton ; c'est ce qui avait fait retirer la même réparation par REP-FILTRE. Aucune vérification retirée. Vu en captures : le bouton lui-même est en vue et touchable.
- `SimuConsignesTest` (REP-TUTO-6) : la ligne du Drop se lit à l'écran.
- `L31PlusTilesSeenTest` (REP-TUTO-6) : plus sévère ; le cadre de la liste ne compte plus pour une tuile, et la tuile vue doit s'ouvrir au toucher.
- `RepTuto6ReachTest`, `RepTuto6GraphTest`, `RepTuto6AudioTest` précisés après leur commit rouge : 20 ms de temps réel par pas (le tuto calcule sur `Dispatchers.Default`, `TutoController.kt:283`), attente de « Sauvegardé ».

## Rouges hérités

Aucun rouge dans ce qui a été joué. `SimuConsignesTest#cma11_cut`, `#cma11_cutSmallScreen` et `#cma11_cutReferencePhone`, annoncés rouges, sont verts : REP-RESTES-ECRANS les a réparés (d2950c551, dans la base). `SimuBenjaminTest#p5_aDoubleTouchElsewhereDoesOneThing`, instable, est vert à ce passage ; sa cause n'est pas trouvée. Pas rejoués ici, nommés par la fiche : CountWordsTest ×2, `test_portes_bases.py`, `L31GuideMelodyInReachTest#frenchPhoneAt200` (réparés dans PAQUET-54).

## Preuves

Joué sur 6bcf5a84b :

- Tests de l'appli : 1 780 tests, 0 rouge, 88 sautés (sièges, bancs et balayage, qui se sautent hors de leur tour). Dedans : famille `com.pocketstudio.bentest` entière 713, 0 rouge ; `com.pocketstudio.app.tuto.*` 972, 0 rouge ; classes ciblées des deux lots 95, 0 rouge.
- `:project-model:test` entier : 2 613 tests, 0 rouge.
- `tuto-sweep.sh` : 0 chapitre bloqué, 0 grave ; finitions 8 « deja-fait-faux », 5 « nom-cite-absent », 14 « texte-coupe », les mêmes nombres que REP-FILTRE.
- `garde-transverse.sh` : VERT, 48 classes, 757 tests.
- `selftest.sh` (dossier des nouveaux sièges) : 349 verts, 0 rouge, 0 en quarantaine, 116 sautés.
- Deux sièges « controle: », joués après la dernière modification du code ; missions « réussie » dans `mesures.json`, aucune panne du banc. Écarts des testeurs, écrits dans leurs rapports : plusieurs appels dans un même bloc (cinq fois en a, dont trois avec plusieurs gestes ; quatre fois en b, un seul geste à chaque fois), répondus dans l'ordre.

## Pré-vol

Trois refus, dus aux seules bases pas encore entrées (la branche est comparée à l'intégration 63c012a) : décisions d'autres lots, fichiers hors de la liste « fichiers: », `engine/` sans « mesure avant: ». Depuis la fusion des deux bases (9a8678bd63), ce lot ne touche ni `engine/` ni `docs/decisions/`, et aucun fichier hors de sa liste (`git diff --name-only 9a8678bd63`).

Après la relecture, le pré-vol refuse aussi huit preuves de rouge sans ligne « rouge constaté » : 10e2372b0, 52fa2cbc9, 99ee52131, 9d789d8e3, bbcaba599, d2950c551, da1fa0e71, f67513a8e. Les huit viennent des deux bases (toutes ancêtres de 9a8678bd63 ; le lot n'ajoute aucun fichier dans `rouges-constates/`). Le relecteur de ce lot ne les a pas rejouées, il ne peut donc pas les dire constatées : elles tombent quand les bases entrent.

## Clés orphelines

Aucun texte neuf ni retiré par ce lot ; `:project-model:test` est vert en entier.

## Restes

- « Mettre « Drop » dans le morceau » à 128 parties (`SongPart.MAX_PARTS`) : le morceau est plein, il ne peut pas recevoir une partie de plus ; il faudrait un texte neuf qui le dise. Mineur, laissé.
- Vu en captures à 130 % × 200 %, hors de la liste du lot : la barre du pouce écrit le tempo « 12 » au lieu de « 120 » en français et en néerlandais (`ThumbBar.kt`, pas touché par le lot) ; la phrase du tempo finit par « … » en néerlandais et en allemand.
- Trouvés par la première relecture neuve, mineurs, laissés :
  - le panneau du tuto rouvert à la main sur « + » se replie à chaque retour d'un outil (`AppRootTutoLine.kt:187-198`) ;
  - retirer une partie, ou annuler, fait aussi défiler vers les boutons « + » (`SessionScreen.kt:646`, `addedHere`) ;
  - `knobsStarted` compte aussi un bouton déjà à 95 ou plus, ou absent ;
  - « Retour » de la page Audio est caché dans la découpe et l'atelier aux très grandes lettres (`AppRootTabAudio.kt:118`) ;
  - `RepTuto6AudioTest`, `RepTuto6GraphTest` et `RepTuto6ReachTest` ne sont pas dans `scripts/bench/garde-classes.txt`.
- Vu par les nouveaux sièges, pas réparé (le code est figé depuis qu'ils ont joué). Aucun n'arrête le tuto ; le tri revient au chef :
  - a, 243, 193, 238 : boucle du Drop, une bosse sur un tiers est acceptée ; une montée seule est refusée sans dire pourquoi (à côté de RT6-4).
  - a, 186, 229 : déplié et couché, la consigne de la courbe est coupée avant l'endroit où dessiner (suite de RT6-5).
  - a, 230 : « Y aller » avec une courbe déjà créée s'arrête en haut de la carte Courbes : **7 gestes** jusqu'au graphique ; vu une fois, en rejouant exprès un chapitre déjà réussi (à côté de RT6-6).
  - a, 202 : baisser le volume des Accords de 2 dB : 6 gestes (doute du testeur : seuil du glissé simulé).
  - a, 213 : « Y aller » n'amène pas sur « Volume visé » : 3 gestes. a, 101 : la grille des Accords est hors de l'écran après la création de la piste : 3 gestes.
  - a, 216 : la consigne dit « Club » : −8 LUFS, le bouton −7,5 LUFS. a, 141 : la courbe d'énergie est cachée. a, 208 : replié, « J'ai compris » ne se voit pas.
  - b, 134 : après le Kick, la ligne repliée ne dit pas qu'il reste la Caisse : 2 gestes. b, 52 : rien ne dit quels coups de caisse restent à décaler. b, 22 : le panneau se déplie seul sur la grille : 1 geste.
  - b, 104 : « Bravo » affiché pour un exemple passé. b, 128 : la feuille descend à la réussite, le curseur est coupé. b, 147 : « Auto (style) » dans la consigne, « Auto (Boom bap) » sur le bouton. b, 72-81 : la consigne de la basse décrit plus que ce que l'étape demande.
- Vu par les premiers sièges seulement : a, 92, la pompe annoncée « déjà posée » sur la Basse n'y est pas ; a, 88 et 124, la ligne repliée répète un bouton dépassé ou finit par « … » avant le but ; b, 80, replié, le tuto redemande « Copier » déjà fait ; b, 146, le curseur entouré de la Mélodie est hors de l'écran : 1 geste.
- Vus par les sièges, oubliés dans une première version de ce rapport : premier a, geste 10, « Fa » (la tonique) coupé au bas, 2 gestes ; premier a, 72 à 99, hésitation sur la pompe, 5 gestes en tout ; nouveau b, « Garde-le léger » ne dit pas quel réglage, l'effet arrive avec un Mélange à 100 % et l'étape est réussie ainsi ; œil neuf q9, a 251, le bas de « cette partie » et « le morceau » rogné par le panneau, et b 155, la ligne LUFS coupée par le haut du panneau.
- Trouvés par la relecture neuve, à la lecture, pas réparés (le code est figé) :
  - Moyen, `ui/AppSpaces.kt:581` : sur une page « + » très basse, la pastille « ↓ n autres » disparaît, tuto ou pas ; à 200 %, le seuil est de 400 dp, donc tout téléphone couché. Si une rangée finit pile au bord, rien ne dit qu'il y a une suite (exigence V2-013). Effet du lot (RT6-1).
  - Mineur, `ui/AppRootTutoLine.kt:187` : ouvrir « + » peut replier « Bravo », l'écran de fin ou une démo. Effet du lot.
  - Mineur, `ui/AppRootTutoState.kt:203` : défiler ne repousse pas le délai de 0,7 s, la page peut bouger pendant qu'on défile. Effet du lot (RT6-7b).
  - Mineur, `tuto/TutoPanel.kt:3311` : la note passe avant la consigne debout aussi, et aux étapes d'envoi et d'automation. Effet du lot (RT6-5).
  - Mineur, `ui/AppRootTabAudio.kt:124` et `ui/AppSpaces.kt:149` : en très grandes lettres debout, les lettres des barres Audio et pistes sont plafonnées à 1,6 hors du tuto aussi. Effet du lot.
