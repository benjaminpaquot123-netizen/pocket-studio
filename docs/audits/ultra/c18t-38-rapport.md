# C18T-38 : Live, treize défauts

État : tenté (treize sur treize), à constater par un testeur neuf. Déjà faits : aucun. Non pris : aucun.

tests: --tests '*C18t38*' --tests '*LiveScreenTest' --tests '*LiveGridStyleTest'

fichiers: app/src/main/java/com/pocketstudio/app/live/LiveAcid.kt, app/src/main/java/com/pocketstudio/app/live/LiveScreen.kt, app/src/test/java/com/pocketstudio/app/LiveScreenTest.kt, app/src/test/java/com/pocketstudio/app/live/C18t38AcideMotsTest.kt, app/src/test/java/com/pocketstudio/app/live/C18t38AcideTest.kt, app/src/test/java/com/pocketstudio/app/live/C18t38CaseTest.kt, app/src/test/java/com/pocketstudio/app/live/C18t38CopieTest.kt, app/src/test/java/com/pocketstudio/app/live/C18t38EcranTest.kt, app/src/test/java/com/pocketstudio/app/live/C18t38GrilleTest.kt, app/src/test/java/com/pocketstudio/app/live/C18t38ModeTest.kt, project-model/src/main/resources/i18n/

Permis et non touchés : LiveCellMenu.kt, LivePress.kt, ModeChoice.kt.

## Défauts

- C18-live-37 : Retour ferme d'abord le menu, la copie ou la fenêtre ouverte ; le Live reste là.
corrige: C18-live-37 | gravité: mineur
chemin: Live, menu d'une case | test: C18t38EcranTest#backClosesTheCellMenuFirst
chemin: Live, copie en cours | test: C18t38EcranTest#backEndsTheCopyModeFirst

- C18-live-46 : Pendant une copie, un appui long copie comme un appui court.
corrige: C18-live-46 | gravité: mineur
chemin: Live, copie en cours | test: C18t38CopieTest#aLongTouchCopiesToo

- C18-live-40 : Faire défiler la grille depuis une case ne rend plus le son coupé dans Mix ; un vrai toucher, oui.
corrige: C18-live-40 | gravité: mineur
chemin: Live, grille | test: C18t38EcranTest#scrollingFromACutSongCellLeavesMixAlone
chemin: Live, grille | test: C18t38EcranTest#touchingACutSongCellGivesItBackInMix

- V1-009 : La bulle de la première boucle a sa ligne, ne couvre aucun point, a une croix et ne revient plus.
corrige: V1-009 | gravité: mineur
chemin: Live, première boucle | test: C18t38GrilleTest#theFirstLoopBubbleCoversNoDot
chemin: Live, première boucle, 360 × 780 | test: C18t38GrilleTest#theFirstLoopBubblePushesNoRowOutOnAUsualPhone
chemin: Live, première boucle | test: C18t38GrilleTest#theFirstLoopBubbleClosedStaysClosed

- V1-100 : Panneau ouvert, chaque lettre de A à F est entière à 100, 130 et 200 % ; sur 360 × 640 on fait défiler.
corrige: V1-100 | gravité: mineur
chemin: Live, panneau ouvert | test: C18t38GrilleTest#everyRowLetterIsWholeUnderAnOpenPanel
chemin: Live, panneau ouvert, 200 % | test: C18t38GrilleTest#everyRowLetterIsWholeUnderAnOpenPanelAt200
chemin: Live avec un morceau, panneau ouvert | test: C18t38GrilleTest#everyRowLetterIsWholeWithASongUnderAnOpenPanel
chemin: Live, panneau ouvert, 14 langues | test: C18t38GrilleTest#everyRowLetterIsWholeInEveryLanguage
chemin: Live, panneau ouvert, 14 langues, 360 × 780 | test: C18t38GrilleTest#everyRowLetterIsWholeInEveryLanguageOnAUsualPhone
chemin: Live avec un morceau, panneau ouvert, 14 langues | test: C18t38GrilleTest#everyRowLetterIsWholeWithASongInEveryLanguage
chemin: Live avec un morceau, panneau ouvert, « Lancer à » | test: C18t38GrilleTest#launchAtStaysWhateverItsValue
chemin: Live, panneau ouvert puis replié, 360 × 640 | test: C18t38GrilleTest#theTopLineComesBackWhenThePanelFolds

- C18-live-113 : Le texte de la basse arrêtée nomme la colonne comme la grille.
corrige: C18-live-113 | gravité: mineur
chemin: Live, panneau 303 | test: C18t38AcideTest#theStoppedBassNamesItsColumn

- C18-live-36 : Les noms des curseurs de la 303 sont entiers à 100, 130 et 200 %.
corrige: C18-live-36 | gravité: mineur
chemin: Live, panneau 303, 200 % | test: C18t38AcideMotsTest#theSlidersNamesAreWholeAt200
chemin: Live, panneau 303, 130 % | test: C18t38AcideMotsTest#theSlidersNamesAreWholeAt130

- C18-live-41 : Une case refusée laisse la copie ouverte ; une autre se choisit aussitôt.
corrige: C18-live-41 | gravité: mineur
chemin: Live, copie en cours | test: C18t38EcranTest#aRefusedCopyLetsYouChooseAnother
chemin: Live, copie en cours | test: C18t38CopieTest#aRefusedCellThenAnotherOne

- C18-live-45 : TalkBack dit « joue » ou « en attente » sur la brique et sur la case.
corrige: C18-live-45 | gravité: mineur
chemin: Live, briques | test: C18t38CaseTest#aBrickSaysItPlaysOrWaits
chemin: Live, grille | test: C18t38CaseTest#aCellSaysItPlaysOrWaits

- C18-live-44 : TalkBack nomme la piste de chaque ■.
corrige: C18-live-44 | gravité: mineur
chemin: Live, ligne des ■ | test: C18t38CaseTest#theStopsSayTheirTrack

- V1-136 : Bouton « Écrire une ligne 303 » : Notes s'ouvre, ses touches jouent et écrivent la 303.
corrige: V1-136 | gravité: mineur
chemin: Live, panneau 303 | test: C18t38AcideTest#aButtonLeadsToWritingA303Line
chemin: Live, panneau 303 puis Notes | test: C18t38AcideTest#theKeysOfTheButtonWriteTheLine

- V1-189 : Le badge du mode est dans la barre du Live et ouvre le même choix qu'ailleurs.
corrige: V1-189 | gravité: mineur
chemin: Live, barre | test: C18t38ModeTest#theLiveShowsTheModeBadge
chemin: Live, barre, 200 % | test: C18t38ModeTest#theLiveShowsTheModeBadgeAt200
chemin: Live, barre | test: C18t38ModeTest#theBadgeChangesTheMode

- V1-227 : « Effets » ouvert reste ouvert en plein écran.
corrige: V1-227 | gravité: mineur
chemin: Live, plein écran | test: C18t38GrilleTest#fullScreenKeepsTheOpenTab
chemin: Live, plein écran | test: LiveScreenTest#fullScreenKeepsTheOpenPanel

## Test ancien remplacé

LiveScreenTest#fullScreenFoldsThePanelAndATabOpensItAgain exigeait que le panneau se replie en plein écran. Il devient
`fullScreenKeepsTheOpenPanel`, sur la phrase de V1-227 : « Je suis sur « Effets » et je passe en plein écran :
« Effets » reste ouvert. »

## Ce qui n'est pas vert

- I18nCatalogTest#noTranslationIsLeftUnused : 8 clés orphelines. Une vient de ce lot, dans `song.json` (hors de ma
  liste) : « Basse arrêtée : relance-la depuis la colonne Acide. », à retirer des 14 langues. Les 7 autres sont
  d'autres lots : 5 dans `home.json`, 1 dans `record.json`, 1 dans `ultra1_export.json`.
- Garde transverse : rouge pour ces clés orphelines et pour Tour8KeyboardBigFontTest#phone360At200, rouge hérité.
- Sur `5acc5cb7` : garde 48 classes, 754 tests ; passage large Live et CaptureMatrix, 1714 tests, 0 rouge.
- Vu et corrigé en route : le badge grandissait la barre et le bas du panneau passait dans son fondu (ScreenScanTest :
  liveFx, liveRec, liveRecDone) ; la rangée F disparaissait dans 7 langues, où la ligne du haut en prend deux, et
  dans d'autres encore avec un morceau.

## Limites et points voisins, hors du lot

- 360 × 640, couché ou très gros caractères : les huit rangées ne tiennent pas, la grille défile (avec ou sans bulle).
- « Cases », puis « Lancer à », se cachent, panneau ouvert, quand la hauteur manque (voir `docs/decisions/c18t-38.md`).
- Le fondu de la 303 passe de 24 à 6 dp : ses mots restent lisibles, le signe « ça défile » est plus discret.
- Le panneau montre sa poignée et son titre à partir de 380 dp de haut : ce seuil, ancien, tombe sur d'autres tailles
  d'écran.
- Retour pendant qu'une case enregistre quitte le Live, comme avant ; ce qui a été joué est gardé.
- Changer de mode depuis le Live ne vide pas le fil du Retour (`trail.clear()`, AppRoot.kt).
- Anciens, vus sur les captures : « Tempo » coupé à 200 % en mode Simple (LiveDock.kt) ; « ← Fer… », « Ouver… »,
  « Deux touchers… » coupés à 200 % ; mots des modes d'effet minuscules à 200 % ; « Enveloppe » tout près de « 70 % » à
  130 %.
