# REP-T17-MIX : rapport

Branche `eq/rep-t17-mix`, code `ba2eb1cff`, tête fusionnée `27b9f9e1e` (intégration `27794fe57` ; `eq/rep-restes-b` `15a741168`, `eq/rep-restes-c` `68e5bc527`, `eq/rep-t17-padlive` `2d73565cd`, `eq/rep-t17-partage` `ab1d8b968` et `eq/rep-t17-prises` `4f0a536ef` fusionnées). État : onze points « tenté », deux « déjà fait », aucun non pris.

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| T17-26 | Je dessine une courbe : la grille reste sous mon doigt du premier au dernier point. | tenté |
| T17-32 | Après « Nouvelle courbe : dessine-la ci-dessous », la grille à dessiner est à l'écran. | tenté |
| T17-35 | Dans le Mix, le ▶ de chaque piste annoncé par l'astuce est à l'écran, ou une puce « ↓ » dit qu'il y a une suite. | tenté |
| T17-18 | Je ferme « Ce qui bouge » et le panneau de ma piste est toujours là. | tenté |
| T17-78 | « Voir ses sons » ouvre la liste des sons de la batterie, sous ce nom, en Simple comme en Pro. | tenté |
| T17-24 | Quand je joue ma première note ou mon premier pad, les touches et la grille ne bougent pas d'un pixel. | tenté |
| T17-27 | Je lance ▶ sur une piste du Mix : les curseurs ne descendent pas. | déjà fait (test vert d'emblée) ; la même chose pendant la boucle : tenté |
| T17-135 | Une courbe posée par l'assistant ne dit pas « Écrite depuis la page Live ». | tenté |
| T17-71 | D'une seule main, je baisse le volume de chaque piste du Mix. | déjà fait (test vert d'emblée) |
| T12-41 | Quand j'ai choisi WAV, « Avancé » fermé dit le format choisi. | tenté |
| MIX-PARTIES | Piste par piste sur une partie choisie : l'aide ne dit plus « sur tout le morceau ». | tenté |
| MIX-BITS | La phrase sur les bits part dès que je fais un autre choix. | tenté |
| MIX-JOUE | « Ce qui joue » ne compte pas une piste dont les notes sont toutes après la fin de la boucle, et nomme le Remix quand il joue. | tenté |

## Rouge puis vert
- Rouge `b9a38cbac` (20 rouges sur 26), verts `bad52d10e` à `53af8d8d0`, puis `599dce03d`.
- MIX-JOUE : dans le commit rouge, deux tests de notes avaient leurs arguments dans le mauvais ordre et ne prouvaient rien. Corrigés, ils ont été rejoués sur l'ancien `WhatPlays.kt` : `aNoteThePartStopsBeforeIsNotSaidToPlay`, `theRemixIsNamedWhereItPlays` et `aCurveLaidByTheAssistantIsNotSaidWrittenFromLive` rouges ; `notesAllPastTheLoopsEndAreNotSaidToPlay` et `aCurveWrittenFromLiveStillSaysSo` verts d'emblée (deux gardes).
- `DisclosureEverywhereTest` ligne 80 : « FLAC » devient « WAV », dans le commit de T12-41, comme le dit la fiche.
- Relecture neuve, premier passage (`0a91ec5ee`) : 1 grave et des mineurs. Rouge `2e3abd527`, vert `f7648aca3` : en Pro, « Voir ses sons » dit le nom du son que j'ai mis sur un pad, et « Effets du pad » a un retour vers la liste ; dans la fenêtre « Automatiser », la grille ne descend plus au premier point ; la barre d'enregistrement garde sa hauteur du décompte à la première note de la prise. Ce dernier test a été réécrit après le commit rouge (il demandait à tort la même hauteur avant et pendant la prise), puis rejoué rouge sur l'ancien `RecordBar.kt`.
- Second passage (`f7648aca3`) : 0 grave, deux mineurs neufs. Rouge `32b9498dc`, vert `25a9a2335` : une courbe déjà dessinée qui prend la place d'une courbe vide retirée n'a pas de blanc sous sa grille ; la barre d'enregistrement prend la hauteur du nouvel écran quand je tourne le téléphone pendant une prise.
- Trouvé par la garde transverse sur `25a9a2335` : `BenchTour1Test#notesAddedInThePianoRollAreNotNothingChanges` rouge par ce lot (vert avec l'ancien `RecordBar.kt`) : la ligne toujours gardée poussait les notes du Clavier sous les onglets, sur un écran de 392 × 852. Rouge `bf50d6031`, vert `4d9713eae` : le carré partout où il tient. Relecture (grave : l'horloge seule ne disait pas ce qu'elle garde) : rouge `RepT17MixBarHeightTest#theSquareInTheRowSaysItsWord` (`014f3134f`), vert `1357a66dd`.
- `Coquille7GuideOnMixTest#theSimpleMixFadersStayWholeAboveTheGuide`, test ancien, était rouge par ce lot (la puce de T17-35 prenait 64 dp au-dessus du Guide ouvert) ; la garde transverse ne le joue pas, la liste du pré-vol si. Vert `ba2eb1cff`.
- `T11RRecordBarTest` `keysBarAt100` et `keysBarAt130` demandaient « Garder ce que je viens de jouer » écrit en entier ; ils acceptent aussi le carré qui montre « Garder » et porte ce nom pour TalkBack. Phrase qui remplace : « les touches et la grille ne bougent pas d'un pixel ».
- T17-71 : `oneHandReachesEveryTracksCap` ne regardait que deux pistes ; depuis `599dce03d` il les regarde toutes, en faisant défiler.
- `myFirstNoteMovesNoKeyOnAShortScreen` a été ajouté après la correction : pas de rouge constaté pour lui seul.

## À savoir
- T17-24 : la barre grandit encore quand je touche « Enregistrer », pour écrire le décompte : de 12 dp (écran de 392 dp de large) à 35 dp (360 dp) au clavier, de 12 à 35 dp au Rythme. Les touches descendent à ce moment-là, puis ne bougent plus jusqu'à la fin de la prise, première note comprise.
- T17-24 : là où la phrase « Garder ce que je viens de jouer » ne tient pas à côté de « Enregistrer » (la plupart des téléphones), le bouton est une horloge avec le mot « Garder » dessous ; après une prise vide, un ⓘ avec « Vide ». TalkBack dit la phrase entière et le « ? » de la barre l'explique (au clavier ; pas de « ? » au Rythme). Deux manques des tests : aucun cas large n'exige la phrase entière à côté de « Enregistrer » ; le test du mot ne verrait pas un mot coupé à moitié et ne joue que le français, l'allemand et l'anglais. Sur la page de la 303, la puce à cadenas de la case choisie s'appelle aussi « Garder » : deux sens pour un mot, seules les icônes les distinguent.
- T17-24 : en texte à 200 % sur un écran étroit, les mots les plus longs (allemand, français) gardent une deuxième ligne sous « Enregistrer », là dès le départ : rien ne bouge, mais la barre est haute.
- T17-35 : sur une page de moins de 280 dp (Guide ouvert ; sans doute aussi téléphone couché ou écran partagé, non mesuré), il n'y a pas la place pour la puce « ↓ La suite » et un curseur entier : le fondu reste seul, les ▶ s'atteignent en faisant défiler.
- T17-35 : le curseur ramené au-dessus du Guide finit dans le fondu du bas (une vingtaine de dp pâlis) ; un volume presque à zéro s'y lit moins bien. Piste : viser 24 dp plus bas.
- T17-135, dans l'autre sens : une prise Live par-dessus une courbe de l'assistant garde sa marque « morceau seulement » et ne dit donc plus « Écrite depuis la page Live » (`Performance.kt`, hors liste).
- T17-135 : une courbe réglée à la main sur « 1 point par temps », ou créée par un appui long puis « Automatiser » dès qu'il y a un morceau (`RhythmViewModel.kt`, hors liste), et jouée hors du morceau ne se distingue pas d'une courbe écrite au Live ; elle dit encore « Écrite depuis la page Live ».
- Clés orphelines : aucune par ce lot. Les sept de `I18nCatalogTest#noTranslationIsLeftUnused` viennent d'autres lots (`master`, `nav`, `mode`, `ultra1z1`, `ultra3z5`, `partage`, `access`).
- Vu sur une capture, hors de la fiche, non réparé : au clavier, écran agrandi à 130 %, « Octave 3 » est coupé à droite de sa pastille.
- Écrans regardés (360 × 780, français ; Clavier et prise aussi en 392 × 852) : Clavier à 100 et 130 % et à 740 dp de haut, Rythme, Mix du mode Simple, Mix du Pro, « Voir ses sons », « Ce qui bouge », le panneau d'une piste. Pas essayé sur un téléphone.
- Joué sur le code final : liste ciblée du lot, `mixer.*`, `record.*`, `BenchTour1Test`, `CountWordsTest`, `TutoReadabilityBudgetTest`, `TutoLot4Test`, `Coquille2SeatTest` et toutes les classes de l'appli de `garde-classes.txt` : 566 tests, 0 rouge. `garde-transverse.sh` : 551 tests de l'appli, 0 rouge ; son groupe « langues » est rouge pour les clés orphelines ci-dessus. `:project-model:test` entier : 1663 tests, 2 rouges hérités (`I18nCatalogTest#noTranslationIsLeftUnused`, `F58HindiSimpleTest`), aucun ne nomme `rep_t17_mix`.
- Entrée au paquet 49 : `RepT17MixBarHeightTest#theBarIsAsTallOnceThereIsSomethingToKeep` prend, pour le bouton de la 303, les mots traduits du moment (REP-T17-ANNULER le renomme et l'ancienne clé part du catalogue) et refuse un mot non traduit : l'allemand et l'anglais étaient sinon mesurés en français. Le test seul, rien dans l'appli.
- Entrée au paquet 49, T17-24 réparé : `RepT17MixKeepTest#myFirstNoteMovesNoKeyInBigText` était rouge sur la tête du paquet (« key_60 is on screen, above the tabs »). Demande du chef : la seule condition T17-24 de C18T-92 (`7ed9288b34`, `a381794f81`), dans `SynthScreen.kt` : la taille de l'interface compte comme les lettres du téléphone, et sous 100 % elle n'en retire rien. Rien de c18t-04, 02 ni 16. Vert `19cd164954`. Joué sur la tête du paquet be51e49768 et ce commit : 63 tests du clavier, du Mix et de la barre, 1 rouge, `Tour8KeyboardBigFontTest#phone360At200` (touches coupées à 200 %) : déjà rouge avant cette ligne sur le paquet, réparé par C18T-10 (`RecordBar.kt`), qui entre après.
- Suite de la relecture du 2026-12-23. Le lot est posé sur C18T-10 et entre après lui : `Tour8KeyboardBigFontTest#phone360At200` était rouge parce que la barre d'enregistrement garde la ligne « Garder ce que je viens de jouer » (`RecordBar.kt`) ; C18T-10 l'y raccourcit à 150 % et plus. Rejoué sur la fusion des deux, tête du paquet comprise : 122 tests de l'appli (Clavier, barre, guide, pouce, tablette debout, Pad Live), 0 rouge, 1 sauté ; `myFirstNoteMovesNoKeyInBigText` et `phone360At200` verts ensemble.
- À savoir : avec l'interface à 115 ou 130 %, les touches passent au-dessus de « Clavier / Notes », comme elles le faisaient déjà avec les grandes lettres du téléphone. 115 % n'a pas de test à lui.

## Tests
tests: *Tour8KeyboardBigFontTest, *RepT17Mix*, *RepMix*, *MixDrumsExpandVisibleTest, *DisclosureEverywhereTest, *T11AppFlacLimiterTextTest, *T11RRecordBarTest, *F18MelodyTakeTest, *C01NothingMovesTest, *Coquille7GuideOnMixTest, *SonsKeyboardTakeTest, *HelpCoverageTest, *BenchTour1Test
fichiers: app/src/main/java/com/pocketstudio/app/synth/SynthScreen.kt, app/src/main/java/com/pocketstudio/app/mixer/AutomationCard.kt, app/src/main/java/com/pocketstudio/app/mixer/Console.kt, app/src/main/java/com/pocketstudio/app/mixer/MixerScreen.kt, app/src/main/java/com/pocketstudio/app/mixer/SimpleMix.kt, app/src/main/java/com/pocketstudio/app/mixer/WhatPlays.kt, app/src/main/java/com/pocketstudio/app/record/RecordBar.kt, app/src/test/java/com/pocketstudio/app/mixer/RepT17MixCurveTest.kt, app/src/test/java/com/pocketstudio/app/mixer/RepT17MixExportTest.kt, app/src/test/java/com/pocketstudio/app/mixer/RepT17MixWhatPlaysTest.kt, app/src/test/java/com/pocketstudio/app/nav/RepT17MixConsoleTest.kt, app/src/test/java/com/pocketstudio/app/nav/RepT17MixSimpleTest.kt, app/src/test/java/com/pocketstudio/app/record/RepT17MixBarHeightTest.kt, app/src/test/java/com/pocketstudio/app/record/RepT17MixKeepTest.kt, app/src/test/java/com/pocketstudio/app/record/T11RRecordBarTest.kt, app/src/test/java/com/pocketstudio/app/ui/DisclosureEverywhereTest.kt, project-model/src/main/resources/i18n/ar/rep_t17_mix.json, project-model/src/main/resources/i18n/de/rep_t17_mix.json, project-model/src/main/resources/i18n/en/rep_t17_mix.json, project-model/src/main/resources/i18n/es/rep_t17_mix.json, project-model/src/main/resources/i18n/hi/rep_t17_mix.json, project-model/src/main/resources/i18n/id/rep_t17_mix.json, project-model/src/main/resources/i18n/it/rep_t17_mix.json, project-model/src/main/resources/i18n/ja/rep_t17_mix.json, project-model/src/main/resources/i18n/ko/rep_t17_mix.json, project-model/src/main/resources/i18n/nl/rep_t17_mix.json, project-model/src/main/resources/i18n/pl/rep_t17_mix.json, project-model/src/main/resources/i18n/pt-BR/rep_t17_mix.json, project-model/src/main/resources/i18n/tr/rep_t17_mix.json, project-model/src/main/resources/i18n/zh-CN/rep_t17_mix.json, docs/decisions/rep-t17-mix.md, docs/audits/ultra/rep-t17-mix-rapport.md, docs/audits/ultra/rep-t17-mix-relecture.md
chemin: Mix, dessiner une courbe | test: RepT17MixCurveTest#theGridStaysUnderMyFingerFromTheFirstPoint
chemin: Mix, nouvelle courbe | test: RepT17MixCurveTest#aNewCurvesGridIsOnScreen
chemin: Mix Simple, le ▶ de chaque piste | test: RepT17MixSimpleTest#thePlayOfEachTrackIsInSightOrSaid
chemin: Mix Simple, ▶ d'une piste | test: RepT17MixSimpleTest#aTracksPlayMovesNoFader
chemin: Mix Simple, ▶ d'une piste pendant la boucle | test: RepT17MixSimpleTest#aTracksPlayMovesNoFaderWhileThePartLoops
chemin: Mix Simple, à une main | test: RepT17MixSimpleTest#oneHandReachesEveryTracksCap
chemin: Mix Pro, Ce qui bouge | test: RepT17MixConsoleTest#myTracksSheetIsStillThereAfterWhatPlays
chemin: Mix Pro, Voir ses sons | test: RepT17MixConsoleTest#seeItsSoundsListsTheDrumSoundsUnderThisName
chemin: Clavier, première note | test: RepT17MixKeepTest#myFirstNoteMovesNoKey
chemin: Clavier, première note, interface à 130 % | test: RepT17MixKeepTest#myFirstNoteMovesNoKeyInBigText
chemin: Clavier, du décompte à la première note de la prise | test: RepT17MixBarHeightTest#theTakeKeepsTheBarsHeightFromTheCountInToMyFirstNote
chemin: Clavier, la barre laisse la place des notes | test: RepT17MixBarHeightTest#onATallPhoneTheBarTakesOneLineFromTheNotes
chemin: Clavier et Rythme, « Garder » sous l'horloge | test: RepT17MixBarHeightTest#theSquareInTheRowSaysItsWord
chemin: Mix du mode Simple, Guide ouvert | test: Coquille7GuideOnMixTest#theSimpleMixFadersStayWholeAboveTheGuide
chemin: Clavier, téléphone tourné pendant une prise | test: RepT17MixBarHeightTest#thePhoneTurnedTheBarTakesItsOwnHeight
chemin: Automatiser, retirer une courbe vide | test: RepT17MixCurveTest#aCurveTakingTheEmptyOnesPlaceHasNoBlank
chemin: Automatiser, dessiner une courbe | test: RepT17MixCurveTest#theGridStaysUnderMyFingerInTheSheetToo
chemin: Mix Pro, un son à moi sur un pad | test: RepT17MixConsoleTest#aSoundIPutOnAPadIsListedByItsName
chemin: Rythme, premier pad | test: RepT17MixKeepTest#myFirstPadMovesNoPad
chemin: Ce qui joue, courbe de l'assistant | test: RepT17MixWhatPlaysTest#aCurveLaidByTheAssistantIsNotSaidWrittenFromLive
chemin: Ce qui joue, note après la fin de la boucle | test: RepT17MixWhatPlaysTest#aNoteThePartStopsBeforeIsNotSaidToPlay
chemin: Ce qui joue, le Remix | test: RepT17MixWhatPlaysTest#theRemixIsNamedWhereItPlays
chemin: Exporter, Avancé fermé | test: RepT17MixExportTest#advancedClosedSaysTheFormatChosen
chemin: Exporter, piste par piste d'une partie | test: RepT17MixExportTest#trackByTrackOfOnePartSaysThatPart
chemin: Exporter, phrase des bits | test: RepT17MixExportTest#theBitsSentenceLeavesAtMyNextChoice
