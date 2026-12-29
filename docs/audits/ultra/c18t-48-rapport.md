# Lot C18T-48 : grille de notes, clavier et Acid 303 (rapport)

Branche `eq/c18t-48`, partie de `eq/c18t-92` avec 18, 13, 59, 61 et l'intégration. Rouge 0c0c10dc, vert dc885f8c et d3240175 ; après une première relecture neuve : rouge c92ac17a, vert deb1942d ; vert feefdfb1 (textes et contraste). Tout est « tenté » : pas encore constaté par un testeur neuf.

- Tentés : les 11 défauts de la fiche. Déjà faits : aucun ; pour V1-092, la grande tablette était déjà bonne (test vert d'emblée), le téléphone et le téléphone couché ne l'étaient pas. Non pris : aucun.
- V1-089, à savoir : en « Dessiner », toucher une note l'enlève toujours (comportement livré exprès, T16-05, écrit dans l'aide). L'outil se perdait au passage par « Clavier » ; c'est cela qui est réparé. `PianoRollRound2Test#aTapOnANoteWithThePencilRemovesIt` reste donc tel quel.
- Ancien test changé : `PianoRollRound2Test#theHelpSaysATouchRemovesWithThePencilAndChoosesInSelect`, seulement la phrase d'aide, qui nomme maintenant la force dans le menu de l'appui long (V1-025).
- Rouge prouvé avant correction : 18 tests sur 22 ; les 4 autres sont trois témoins et la tablette. Puis 2 sur 2 pour les suites de la relecture.
- Première relecture neuve (d3240175) : 0 grave, 2 moyens, réparés tous les deux (la force du menu changeait aussi une note tenue auparavant ; « Sélectionner » gardé avalait les notes en pointillés du tuto).
- La garde transverse a trouvé deux rouges du lot, réparés : `KoreanRegisterTest` (deux phrases trop formelles) et le contraste de l'Acid (`ScreenScanTest`, `L17ShellScanTest` : fondu enlevé en haut de la page, valeur de la densité en gras).
- Choix et retours arrière : `docs/decisions/c18t-48.md`.
- Limites, mineures, non réparées : (1) le menu d'une note s'ouvre quand on lève le doigt, pas pendant l'appui, comme avant le lot ; (2) le bouton fixe prend 64 dp à la page de l'Acid, mesuré sur l'écran seul en téléphone couché, sans les barres de l'appli ; (3) en grandes lettres, les signes des cases de la 303 peuvent descendre à 5 sp ; (4) quand le clavier est en disposition « Gamme », la phrase du verrou sous la grille ne vaut que pour les autres claviers.
- Captures regardées en entier, non commitées : 303 sur téléphone (haut, bas, grandes lettres), couché, tablette ; verrou sous la grille et sous les touches ; menu d'une note ; l'Acid dans l'appli entière. Les images de référence de `app/screenshots/` n'ont pas été refaites (hors liste).
- Fin de lot : écrans touchés et leurs anciens tests, 1269 tests, 0 rouge (deb1942d), puis 84 tests de l'Acid, 0 rouge (feefdfb1) ; garde transverse côté appli, 754 tests, 0 rouge ; `:project-model:test` entier, 1783 tests, 1 rouge, 1 sauté ; self-test vert (391 verts, 0 rouge, 168 sautés).
- Rouge restant : `I18nCatalogTest#noTranslationIsLeftUnused`, 8 clés orphelines : 7 héritées (home.json, record.json, ultra1_export.json) et 1 de ce lot.
- Clé orpheline du lot, à retirer des 14 `ultra2z5.json` (hors liste) : « Touche une case : ajoute une note. Touche une note : l'enlève. Appui long : son menu (copier, supprimer…). Glisse : déplace, le bout : allonge. Numéros en haut : toute une mesure. Couloir du bas : glisse pour régler la force. »

tests: *C18t48AcidTest *C18t48NotesTest *PianoRollRound2Test
fichiers: app/src/main/java/com/pocketstudio/app/acid/AcidScreen.kt app/src/main/java/com/pocketstudio/app/synth/PianoRoll.kt app/src/main/java/com/pocketstudio/app/synth/SynthScreen.kt app/src/test/java/com/pocketstudio/app/acid/C18t48AcidTest.kt app/src/test/java/com/pocketstudio/app/synth/C18t48NotesTest.kt app/src/test/java/com/pocketstudio/app/synth/PianoRollRound2Test.kt docs/decisions/c18t-48.md project-model/src/main/kotlin/com/pocketstudio/model/Acid.kt project-model/src/main/resources/i18n/ar/c18t_48.json project-model/src/main/resources/i18n/de/c18t_48.json project-model/src/main/resources/i18n/en/c18t_48.json project-model/src/main/resources/i18n/es/c18t_48.json project-model/src/main/resources/i18n/hi/c18t_48.json project-model/src/main/resources/i18n/id/c18t_48.json project-model/src/main/resources/i18n/it/c18t_48.json project-model/src/main/resources/i18n/ja/c18t_48.json project-model/src/main/resources/i18n/ko/c18t_48.json project-model/src/main/resources/i18n/nl/c18t_48.json project-model/src/main/resources/i18n/pl/c18t_48.json project-model/src/main/resources/i18n/pt-BR/c18t_48.json project-model/src/main/resources/i18n/tr/c18t_48.json project-model/src/main/resources/i18n/zh-CN/c18t_48.json docs/audits/ultra/c18t-48-rapport.md docs/audits/ultra/c18t-48-relecture.md
fichiers: project-model/src/main/resources/i18n/*/c18t_01.json project-model/src/main/resources/i18n/*/c18t_10.json project-model/src/main/resources/i18n/*/c18t_13.json project-model/src/main/resources/i18n/*/c18t_16.json project-model/src/main/resources/i18n/*/c18t_18.json
controle: c48/a | code testé: 68c6c553808aa9151514ca36d64392e74256da27 | bloqués: 0 | graves neufs: 0
controle: c48/b | code testé: 68c6c553808aa9151514ca36d64392e74256da27 | bloqués: 0 | graves neufs: 0

Ligne ajoutée le 2026-12-24 par PRÉPA-50 à la demande du chef : ces fichiers sont dans la branche par ses fusions (textes d'autres lots), aucun commit du lot ne les écrit.

## Chemins

chemin: Notes, « Sélectionner » gardé après Clavier puis Notes | test: C18t48NotesTest#theToolChosenStaysAfterTheKeyboard
chemin: Notes, étape du tuto en pointillés après « Sélectionner » | test: C18t48NotesTest#aStepWithDottedNotesBeginsWithThePencil
chemin: Notes, gamme choisie sous la grille, verrou à côté | test: C18t48NotesTest#theScaleChosenUnderTheGridSaysItsLockIsOff
chemin: Clavier en gamme, gamme choisie, verrou à côté | test: C18t48NotesTest#theScaleChosenUnderTheKeysSaysItsLockIsOff
chemin: Notes, force réglée en deux gestes sans défiler | test: C18t48NotesTest#theStrengthIsSetInTwoGesturesWithoutScrolling
chemin: Notes, appui long sur une note, sa force | test: C18t48NotesTest#aLongPressOnANoteShowsItsStrength
chemin: Notes, appui long sur une deuxième note | test: C18t48NotesTest#theStrengthOfASecondNoteHeldLeavesTheFirstOne
chemin: Acid 303, « Génère-moi un pattern » (téléphone) | test: C18t48AcidTest#theGeneratorStaysInSightOnAPhone
chemin: Acid 303, « Génère-moi un pattern » (téléphone couché) | test: C18t48AcidTest#theGeneratorStaysInSightLyingDown
chemin: Acid 303, « Génère-moi un pattern » (tablette) | test: C18t48AcidTest#theGeneratorStaysInSightOnATablet
chemin: Acid 303, appui long sur un pas | test: C18t48AcidTest#aLongPressChangesTheStrengthAndKeepsTheNote
chemin: Acid 303, textes des cases (téléphone) | test: C18t48AcidTest#everyTextFitsItsCellOnAPhone
chemin: Acid 303, textes des cases (grandes lettres) | test: C18t48AcidTest#everyTextFitsItsCellInBigText
chemin: Notes, sélection puis autre piste | test: C18t48NotesTest#theSelectionStaysWithItsTrackOnTheScreen
chemin: Notes, la grille seule, autre piste | test: C18t48NotesTest#theSelectionStaysWithItsTrack
chemin: Acid 303, octave au plus bas | test: C18t48AcidTest#octaveDownIsGreyAtTheLowest
chemin: Acid 303, octave au plus haut | test: C18t48AcidTest#octaveUpIsGreyAtTheHighest
chemin: Acid 303, accent enlevé d'un pas muet | test: C18t48AcidTest#takingTheAccentOffASilentStepKeepsItSilent
chemin: Acid 303, slide enlevé d'un pas muet | test: C18t48AcidTest#takingTheSlideOffASilentStepKeepsItSilent
chemin: Acid 303, note de base au plus bas | test: C18t48AcidTest#theBaseNoteIsGreyAtItsLowest
chemin: Acid 303, note de base au plus haut | test: C18t48AcidTest#theBaseNoteIsGreyAtItsHighest

Dans les lignes suivantes, « gêne » du tri = moyen et « détail » = mineur (mots admis par le portail).

corrige: V1-089 | gravité: moyen
corrige: V1-005 | gravité: moyen
corrige: V1-016 | gravité: moyen
corrige: V1-025 | gravité: moyen
corrige: V1-092 | gravité: moyen
corrige: V1-026 | gravité: moyen
corrige: V1-134 | gravité: mineur
corrige: C18-notes-08 | gravité: mineur
corrige: C18-notes-09 | gravité: mineur
corrige: C18-notes-10 | gravité: mineur
corrige: C18-notes-11 | gravité: mineur

## Sièges de contrôle du tuto (2026-12-24, PRÉPA-50)

Deux débutants neufs (sous-agents neufs, chacun avec sa seule fiche) ont joué le tuto sur 68c6c553 : `c48/a` Boom bap, `c48/b` Acid house (chapitres 1 à 9). Aucun chapitre resté bloqué. Self-test du banc vert avant (343 verts, 0 rouge, 110 sautés).

`c48/a` : 0 grave, 8 défauts moyens ou mineurs.

`c48/b` : **3 graves, tous trois présents sans ce lot**, donc comptés 0 « neuf » :
1. Chapitre 1 : la consigne demande 120 BPM, l'étape n'accepte que 130 (contourné en 30 gestes). `tutos/acid_house.json:26` dit 120, `StyleRecipes.kt:448` dit 130.0 ; ces fichiers sont les mêmes sans le lot.
2. Chapitre 2 : « Montre-moi » montre les 13 notes de la 303, puis les efface ; la consigne dit qu'il « écrit la ligne » (contourné en 17 gestes).
3. Chapitre 2 : « Je le fais » entoure « Écris-moi une ligne », qui écrit une autre ligne, aussitôt refusée (contourné en 14 gestes).

Preuve en jouant : un troisième débutant neuf, sans aucun indice, a joué le même siège sur `2d6182eefff772f92553da15f304d4ca3cf4e486` (tête du paquet 50, sans le lot 48 ; self-test vert, 341 verts, 0 rouge). Il retrouve le 1 (jamais résolu : il n'a pas trouvé le 130) et le 2 (contourné en 20 gestes, « aucune note posée »). Pour le 3, son rapport n'en fait pas un défaut, mais son écran 45 montre le même refus juste après le même bouton. Ce siège témoin n'est pas commité.

Ces trois défauts restent à réparer : signalés au chef. Le lot 48 déplace le bouton « Écris-moi une ligne » en haut de l'écran, sans changer ce qu'il écrit.

Écart de méthode : `c48/a` a fait son geste 131 sans lire l'écran d'avant.

Balayage du robot (`scripts/bench/tuto-sweep.sh`, même code, 2026-12-24) : 0 grave ; lignes de finition : validation 8, text 5, screen 19.
