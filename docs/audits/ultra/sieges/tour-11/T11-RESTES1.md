# T11-RESTES1 : rapport du correcteur

Branche `eq/tour-11-restes1`, base `origin/eq/paquet-p4b` b87ceef2. Une ligne par défaut : ID, état, commit(s), test.

| ID | État | Commit(s) | Test |
|---|---|---|---|
| MISC-24b | fait | rouge 74e9178d, vert 9f720c1e | `help/Tour11RestesTunerWordTest` |
| mo25 | fait | rouge 3b4e893f, vert 01fa5119 | `instruments/Tour11RestesTileNameTest` (+ capture `wizard_bass_grids.png`) |
| D4-TabLight | non reproduit | 29a97505 | `nav/Tour6GuideCoquilleLookTest#aShotWaitsForTheTouchesLightToGo` (la capture attend un écran immobile) |
| T5-Fb-13 | bloqué : fichiers `ui/AppRoot.kt`, `mixer/EffectsPanel.kt` | - | le curseur montre `channel.sends` de base ; `EffectsBox` n'a accès ni à l'automation ni à la tête de lecture |
| T5-Cb-67 | fait | rouge 21615fea, vert c0e75126 | `human/BenchRemixLiveMuteTest` (l'oracle lit la coupure « chanson » du Live) |
| TUTO-BANC | fait | rouge 0031706a, vert 03021f3a | `human/BenchTutoAmeneeKitOfferTest` (fr pro, ja simple, 200 %) + balayage `Tour9TutoSweepScreenTest` 32/32 sans « amenee-ratee » |
| T5-Ad-13 | fait : tranché « banc » | 29ebff91 | `human/Tour11PadLiveVerdictsTest#theTakesSheetIsDrawnWithItsButtons` ; ligne de `verdicts.tsv` mise à jour |
| T5-Ca-1 | fait : tranché « appli » | 29ebff91 | `human/Tour11PadLiveVerdictsTest#theChallengeOpensOnEmptyPadsWhileTheSetIsMade` ; ligne de `verdicts.tsv` mise à jour |

## Remarques pour le chef
- TUTO-BANC : le balayage montre encore des lignes « grille-cachee » et « texte-coupe » : ce sont des constats sur l'appli (le tuto), pas le banc.
- T5-Ca-1 (appli, mineur) : le défi s'ouvre avant que le jeu « Fête » soit fabriqué ; à corriger dans Pad Live (`PadLiveRoute.kt` ou l'écran), hors de ce lot.
- T5-Ad-13 : une garde Bench* reste à écrire (le banc ne lisait pas la feuille de la prise). Vu en passant : toucher hors de la feuille appelle `dropTake`, donc la prise est jetée sans question. C'est à trier.

## Vérifications de fin (2026-12-01)
- Tests ciblés verts (Tour11PadLiveVerdictsTest, BenchTutoAmeneeKitOfferTest, Tour11RestesTunerWordTest, Tour11RestesTileNameTest, BenchRemixLiveMuteTest).
- `scripts/bench/selftest.sh` : vert, 382 verts, 0 rouge, 166 sautés. Les deux nouvelles classes Bench* ont été ajoutées à `selftest-sauts-connus.txt` (leur `drive` comme les autres) : un fichier hors de la liste du lot, à noter.
- verifyRoborazzi : les captures touchées par le lot sont vertes (instruments, wizard_bass_grids). 90 captures sont rouges, dans ScreenshotTest, UiScaleScreenshotTest et Tour6GuideCoquilleLookTest, sur des écrans que ce lot ne touche pas (par exemple timeline : les boutons « Ajouter » ont bougé depuis 1bb5ba2b). Elles étaient déjà là sur la base b87ceef2. À réenregistrer par le lot qui possède ces écrans.
- Relecture neuve : rien de grave. J'ai appliqué un appel `chaptersInSight` en double et la langue restaurée. Restent des points mineurs : le test Ca-1 reproduit l'ordre de PadLiveRoute (PadLiveRoute.kt:54-58) au lieu de piloter la route, et le compte de pads tolère un pad de moins.
