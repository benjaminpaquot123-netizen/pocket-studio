# Tour 9 : lot « MODE-1215 » (rapport)

Base : `79d463d91`. Branche : `eq/tour-9-mode-1215`. Tout est « tenté » (pas encore constaté par un testeur neuf).

- D1 : dans le studio, puce du mode puis Retour : la fenêtre « Mode de ce morceau » se ferme, on reste dans le studio (BackHandler dans ModeSwitchDialog). Rouge b486d894b, vert 62d51030c.
- D2 : la fenêtre ne suit plus quand on quitte le studio (accueil, Mes projets) : elle se ferme dès que l'écran de départ s'ouvre, et compte dans sheetOver (AppRoot). Rouge b486d894b, vert 62d51030c.
- Voisins rejoués verts : Tour6ModeSwitchAsksTest, ModeChoiceTest, Tour10AideModeChoiceTest, L17CoquilleTest. Garde transverse : vert (14 classes, 550 tests).
- Capture du studio après Retour : écran Structure entier, fenêtre fermée, sans pastille REC (regardée, non commitée).

tests: *ModeSwitchBackClosesTest *Tour6ModeSwitchAsksTest *ModeChoiceTest

fichiers: app/src/main/java/com/pocketstudio/app/ui/ModeChoice.kt, app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt, app/src/test/java/com/pocketstudio/app/ui/ModeSwitchBackClosesTest.kt

## Chemins

chemin: Studio > puce du mode > Retour | test: ModeSwitchBackClosesTest#backClosesTheModeSheet
chemin: Plus > Mode > Accueil | test: ModeSwitchBackClosesTest#theSheetNeverOutlivesTheStudio
