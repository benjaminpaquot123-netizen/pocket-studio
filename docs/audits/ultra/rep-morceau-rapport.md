# REP-MORCEAU : les écrans du morceau (rapport)

Fiche : `docs/lots/REP-MORCEAU.md`. Branche : `eq/rep-morceau`. Rien n'est « corrigé » : « tenté » ou « déjà fait », à constater par un testeur neuf. Rouge f1fe1db3, vert 6913ef62.

## Défauts

- **T12-36** (gêne), tenté : ✕ rend le focus et le clavier, dans les deux sortes de champ. Limite : le clavier d'un test JVM est simulé.
- **REV-L1155** (gêne), tenté : contraste AA mesuré sur Structure, Ligne du temps (debout, couché, en lecture), son aide, déplacer et renommer une partie, versions, feuille Tempo, dans les trois modes de couleur. Limite : le dialogue « renommer » est lu par son contenu seul, pas dans sa fenêtre. Les boutons de dialogue des autres écrans gardent la couleur du thème (hors de la fiche).
- **T15-Hb2** (gêne), tenté : le premier « + » ou « − » ne pousse plus le clavier quand un son a donné le tempo.
- **L-M1** (détail), tenté : un seul seuil (600 × 600 dp) pour le zoom et les pistes ; « Pistes hautes » agrandit toujours.
- **T12-30** (détail), tenté : « 9999 : trop grand, au plus 300 », en 14 langues.
- **REV-L530** (détail), tenté : la date des versions suit l'ordre de la langue, comme « Mes projets ».
- **SEA-69** (détail, doute), déjà fait : même nombre de mesures sur les quatre écrans (`RepMorceauBarsTest`, vert d'emblée).
- **T17-97** (détail, doute), tenté : cause trouvée dans `SongTimeline.kt` (`notesPreview` prend les tics pour des pas), hors de la fiche ; contournée dans `Scenes.kt`. Et un long morceau ne dessinait plus rien du tout sous un demi-pixel par pas.

À savoir : `theOpeningZoomDrawsTheNotesNotABand` a changé entre le rouge et le vert : sa première version mesurait à côté des notes. La nouvelle, rejouée sur l'ancien écran, est rouge (« both notes are drawn: low [], high [] »).

## Tests et chemins

tests: *RepMorceau* *F04TimelineUnfoldedTest *NameFieldTest *Barre5TempoSheetTest *NameFieldKeyboardFocusTest *TempoTypingStaysTest *TimelineHitTest

chemin: Nom d'un projet ou d'une partie, ✕ puis taper | test: RepMorceauNameClearTest#theNameFieldTypesRightAfterTheCross
chemin: Autre champ de texte, ✕ puis taper | test: RepMorceauNameClearTest#theSelectAllFieldTypesRightAfterTheCross
chemin: Morceau, Structure | test: RepMorceauContrastTest#theStructureReads
chemin: Morceau, Structure en lecture | test: RepMorceauContrastTest#theStructureReadsWhilePlaying
chemin: Morceau vide | test: RepMorceauContrastTest#anEmptySongReads
chemin: Morceau, Ligne du temps | test: RepMorceauContrastTest#theTimelineReads
chemin: Ligne du temps, téléphone couché | test: RepMorceauContrastTest#theTimelineReadsLyingDown
chemin: Ligne du temps, « ? » | test: RepMorceauContrastTest#theTimelinesHelpReads
chemin: Morceau, déplacer une partie | test: RepMorceauContrastTest#theMoveOfAPartReads
chemin: Versions du morceau | test: RepMorceauContrastTest#theVersionsRead
chemin: Versions du morceau, date en 14 langues | test: RepMorceauVersionDateTest#theDayIsWrittenTheLanguagesWay
chemin: Tempo, « + » après le tempo d'un son | test: RepMorceauTempoTest#leavingTheSoundsTempoKeepsTheSheetStill
chemin: Tempo, téléphone couché | test: RepMorceauTempoTest#lyingDownTooTheSheetStaysStill
chemin: Tempo, 4e chiffre | test: RepMorceauTempoTest#aFourthFigureIsSaidTooBig
chemin: Ligne du temps, téléphone déplié | test: RepMorceauTimelineTest#anUnfoldedPhoneGetsTheTallRows
chemin: Ligne du temps, « Pistes hautes » | test: F04TimelineUnfoldedTest#tallRowsAlwaysGrowTheRows
chemin: Ligne du temps, bloc de notes | test: RepMorceauTimelineTest#notesShowInAWideBlock
chemin: Ligne du temps, long morceau dézoomé | test: RepMorceauTimelineTest#notesShowWithALongSongOnTheScreen
chemin: Structure, Ligne du temps, barre de lecture, Mes projets | test: RepMorceauBarsTest#oneCountOnEveryScreen

fichiers: app/src/main/java/com/pocketstudio/app/record/SongVersionsSheet.kt, app/src/main/java/com/pocketstudio/app/session/SessionScreen.kt, app/src/main/java/com/pocketstudio/app/session/TimelineScreen.kt, app/src/main/java/com/pocketstudio/app/ui/NameField.kt, app/src/main/java/com/pocketstudio/app/ui/TempoSheet.kt, app/src/test/java/com/pocketstudio/app/session/F04TimelineUnfoldedTest.kt, project-model/src/main/kotlin/com/pocketstudio/model/Scenes.kt, project-model/src/main/resources/i18n/*/rep_morceau.json, app/src/test/java/com/pocketstudio/app/*/RepMorceau*Test.kt, project-model/src/test/kotlin/com/pocketstudio/model/RepMorceauPreviewTest.kt
