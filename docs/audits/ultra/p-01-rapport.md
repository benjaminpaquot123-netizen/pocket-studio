# P-01 : grille des notes (rapport)

Base : l'intégration à 98e7d8c2 (paquet 52 compris) plus `eq/t18-10` à 70d285cd, refusionnée depuis (des textes seulement). Code final : 229b05d3. Choix et retours arrière : `docs/decisions/p-01.md`.

tests: *P01RollTest* *C18t18RollTest*
fichiers: app/src/main/java/com/pocketstudio/app/synth/PianoRoll.kt project-model/src/main/kotlin/com/pocketstudio/model/NoteEdits.kt app/src/test/java/com/pocketstudio/app/synth/P01RollTest.kt app/src/test/java/com/pocketstudio/app/synth/C18t18RollTest.kt project-model/src/test/kotlin/com/pocketstudio/model/P01DuplicateTest.kt project-model/src/main/resources/i18n/ar/p_01.json project-model/src/main/resources/i18n/de/p_01.json project-model/src/main/resources/i18n/en/p_01.json project-model/src/main/resources/i18n/es/p_01.json project-model/src/main/resources/i18n/hi/p_01.json project-model/src/main/resources/i18n/id/p_01.json project-model/src/main/resources/i18n/it/p_01.json project-model/src/main/resources/i18n/ja/p_01.json project-model/src/main/resources/i18n/ko/p_01.json project-model/src/main/resources/i18n/nl/p_01.json project-model/src/main/resources/i18n/pl/p_01.json project-model/src/main/resources/i18n/pt-BR/p_01.json project-model/src/main/resources/i18n/tr/p_01.json project-model/src/main/resources/i18n/zh-CN/p_01.json

controle: p01a | code testé: 229b05d3ce9baf3481b8e6268f6841d7a5f8e474 | bloqués: 0 | graves neufs: 0

## Défauts

Tous « tentés », état à constater par un testeur neuf.

corrige: R-10-toutvoir | gravité: moyen
corrige: R-10-bas | gravité: moyen
corrige: R-10-cheval | gravité: moyen
corrige: R-10-boucle1 | gravité: moyen
corrige: V1-258 | gravité: moyen
corrige: V2-376 | gravité: moyen
corrige: V2-378 | gravité: moyen
corrige: V2-400 | gravité: moyen
corrige: V2-410 | gravité: moyen
corrige: V2-426 | gravité: moyen

1. R-10-toutvoir, « « Tout voir » : la page remonte la grille et mes notes gardent une taille lisible. » Dès que les lignes seraient trop fines pour porter leur nom, la page remonte toute la grille. Jamais pendant un tuto.
2. R-10-bas, « Je reviens sur « Grille des notes » : même mes notes les plus graves sont au-dessus du bord. » La grille reçoit sous sa dernière ligne la place que la page lui cache ; pareil en changeant de piste.
3. R-10-cheval, « Je duplique une phrase à cheval sur une barre : la copie suit, sans mesure vide entre les deux. » Le décalage compte ce que la phrase dure, plus les mesures qu'elle touche. Une dernière note tenue un temps ou plus sur la place de la copie n'est pas coupée : la copie attend une mesure de plus.
4. R-10-boucle1, « Boucle d'une mesure : « Dupliquer » allonge la boucle et pose la copie, comme « Coller ». »
5. V1-258, « L'aide dit la mesure de la croix que je vois. » Dans le temps et dans la hauteur : une croix hors des lignes en vue n'est nommée que s'il n'y en a pas d'autre.
6. V2-376, « Je raccourcis la boucle : un mot dit que des notes sont cachées et reviennent avec « + ». » Par « − » et par le menu des longueurs ; un « + » qui n'en ramène qu'une partie dit combien attendent encore.
7. V2-378, « Rien n'est choisi : « Effacer » est gris comme ses voisins. » (le bouton s'appelle « Supprimer »)
8. V2-400, « Je règle la force d'une note : je lis sa valeur. » Le chiffre est sous le mot « Force », loin du doigt.
9. V2-410, « Je mets une note dans la gamme : un message me dit laquelle et où elle est allée. »
10. V2-426, « Je glisse la force d'une note non choisie : elle change, ou un mot me dit pourquoi non. » Elle change.

Déjà faits, verts d'emblée sur le code de départ, le test en preuve :

- V2-254, « Je vois qu'il y a d'autres boutons à faire défiler. » : `P01RollTest#theToolRowShowsThatMoreButtonsWait`.
- V2-300, « Je touche « Touche ici » et la note à poser apparaît au-dessus du panneau. » : `P01RollTest#toucheIciBringsTheNoteAboveThePanel`.
- V1-206, « Je touche le milieu d'une note longue : la note entière disparaît. » : `P01RollTest#aTouchInTheMiddleOfALongNoteTakesItAllAway`.

## Chemins

chemin: grille, « Tout voir », la page cache le bas de la grille | test: P01RollTest#toutVoirBringsTheGridUpAndKeepsTheRowsReadable
chemin: grille, « Tout voir », notes très éloignées | test: P01RollTest#toutVoirCutsNoNoteVeryFarApart
chemin: grille, retour d'une autre page | test: P01RollTest#myLowestNotesAreAboveTheEdgeWhenIComeBack
chemin: grille ouverte, autre piste choisie | test: P01RollTest#anotherTracksLowNotesAreAboveTheEdge
chemin: grille, « Dupliquer », boucle d'une mesure | test: P01RollTest#duplicateMakesAOneBarLoopLonger
chemin: tuto, ligne d'aide au-dessus de la grille | test: P01RollTest#theLineNamesTheBarOfTheCrossInSight
chemin: la même, deux croix dont une hors des lignes en vue | test: P01RollTest#theLineNamesTheCrossWhoseRowIsInSight
chemin: grille, « − » de la boucle | test: P01RollTest#aShorterLoopSaysThatNotesAreHidden
chemin: grille, menu des longueurs | test: P01RollTest#aShorterLoopByTheMenuSaysItToo
chemin: grille, « + » de la boucle | test: P01RollTest#oneMoreBarSaysWhatIsStillHidden
chemin: grille, « Supprimer » sans choix | test: P01RollTest#withNothingChosenDeleteIsAsGreyAsItsNeighbours
chemin: couloir des forces, valeur | test: P01RollTest#theStrengthSetIsRead
chemin: couloir des forces, note non choisie | test: P01RollTest#theStrengthOfANoteNotChosenChangesToo
chemin: couloir des forces, accord dont une note est choisie | test: P01RollTest#inAChordOnlyTheChosenNoteIsSet
chemin: panneau des gammes, notes mises dans la gamme | test: P01RollTest#theNotePutInTheScaleIsNamedWithItsPlace

Les chemins de « Dupliquer » joués dans `project-model/src/test` :

- « Dupliquer », phrase à cheval : `P01DuplicateTest#aPhraseAcrossABarLineIsFollowedByItsCopy`
- « Dupliquer », dernière note tenue : `P01DuplicateTest#aLongNoteHeldAtTheEndKeepsItsLength`
- « Dupliquer », dernière note qui perdrait un temps : `P01DuplicateTest#aLastNoteLosesNoWholeBeat`
- « Dupliquer », mesures choisies par leurs numéros : `P01DuplicateTest#barsChosenByTheirNumbersStillMoveAsBars`
- « Dupliquer », boucle déjà à 256 pas : `P01DuplicateTest#theLongestLoopSaysWhatFoundNoPlace`

## Test ancien changé

`C18t18RollTest`, trois tests (`theMenusDuplicateSaysThereIsNoRoom`, `plusDePlaceGoesOnceTheLoopIsLonger`, `aCopyLostBesideAShortenedOneIsSaid`) : ils demandaient « Plus de place » sur une boucle courte. La phrase de R-10-boucle1, citée au-dessus de chacun, remplace cela ; ils jouent la même chose sur la boucle la plus longue.

## Non pris

Rien.

## Preuves

Sur le code final 229b05d3 :

- Rouges prouvés d'abord : les dix défauts, puis trois retours de la première relecture et deux de la seconde.
- `:project-model:test` en entier, `*P01*` et les anciens tests des fichiers touchés : 2989 tests, 0 rouge, 140 sautés.
- `scripts/bench/garde-transverse.sh` : VERT, 48 classes, 757 tests.
- `scripts/bench/tuto-sweep.sh` : 0 chapitre bloqué, 0 grave. Il ne lève que des finitions, les mêmes comptes qu'avant les dernières corrections : 8 deja-fait-faux, 5 nom-cite-absent, 18 texte-coupe.
- Siège p01a (sous-agent neuf, 170 écrans) : chapitres 5, 6 et 7 finis, 0 bloqué, 0 grave.
- `scripts/bench/selftest.sh` : vert, 341 verts, 0 rouge, 108 sautés.

## Pré-vol

- `pre-vol.sh petites p-01` et `rep p-01` cherchent `eq/petites-p-01` et `eq/rep-p-01`, qui n'existent pas. Seul `p 01` donne `eq/p-01` : c'est lui qui a été joué, `--avant-relecture`, depuis la tête de l'intégration (43f7b904b1).
- Il accepte le rapport, les corrections et la fusion (aucun conflit), et reste RECALÉ sur trois points, qui ne viennent pas des corrections :
  1. le siège est cherché dans `sieges/p/controle/p01a` ; il est dans `sieges/petites/controle/p01a`, comme la fiche le demande. Joué directement avec `tour:petites`, `rapport-zone.py --tuto` l'accepte ;
  2. fichiers hors de la liste : ce sont ceux de `eq/t18-10` (70d285cd, pas encore dans l'intégration) et les catalogues de zone posés sur consigne du chef avec leur ligne dans `I18n.kt`. Comparée à la fusion de `eq/t18-10` et de l'intégration, la branche ne change, hors de ces catalogues, que les fichiers de la ligne « fichiers: » et des textes de `docs/` ;
  3. `eq/p-01` et `eq/p-02` touchent les mêmes catalogues (`synth.json`) : ce lot n'y a rien changé, cela vient de cette même base.

## Clés orphelines

Aucune clé retirée. Deux clés neuves, toutes deux lues, dans `p_01.json`, 14 langues.

## Restes

- V2-426 : un doigt parti d'une note choisie passe sur les barres non choisies sans les changer, et sans un mot. Voulu, voir les décisions.
- `P01RollTest#toutVoirCutsNoNoteVeryFarApart` était vert avant la correction qu'il garde : le premier relecteur avait trouvé le risque en lisant le code, pas en le voyant.
- « Dupliquer » : une dernière note qui déborde de moins d'un temps sur la place de sa copie est encore raccourcie d'autant (« Annuler » la rend).
- V2-410 : avec trois notes nommées, le message peut prendre deux lignes à 360 dp et baisser un peu ce qui est sous lui dans le panneau ; la grille ne bouge pas.
- Des notes cachées par une boucle raccourcie reviennent quand « Dupliquer » l'allonge, comme avec « Coller » (décision).
- Le polonais et l'arabe disent « Notes cachées : 3 », sans accord : leurs pluriels ne s'écrivent que dans `plurals.json`, hors de la liste du lot.
- Siège p01a, D4 : la taille de ligne reste quand on change de piste. Après « Tout voir » sur Mélodie, les accords (13 lignes) ne tiennent pas dans les 11 lignes en vue : la grille se place au milieu et la note la plus grave est sous le bord. R-10-bas n'est donc tenu que si les notes tiennent dans la vue ; « Tout voir » touché sur cette piste est fait pour les montrer toutes, mais le siège ne l'a pas essayé là.
- Siège p01a, D9 : pas un défaut du message. Il est écrit en Do♯ majeur, les noms de touches comparés ont été lus dans une autre gamme.
- Siège p01a, hors des phrases du lot, à trier : D1 (case hors gamme posée une ligne plus bas, sans message), D2 (« Effacer » sans question), D3 (« Dupliquer » empile sur une mesure pleine, sans message), D5 (touche à côté sans réponse), et les mineurs D6 à D8 et D10 à D14. Détail : `docs/audits/ultra/sieges/petites/controle/p01a/rapport.md`.
