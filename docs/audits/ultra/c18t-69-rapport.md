# C18T-69 : rapport

Branche `eq/c18t-69`, partie de `eq/c18t-68` finie (`8f2ae8ce`). Rouge : `b8ece607`. Vert : `f9dc1b11`, test resserré `d90d4566`. Suite de deux relectures neuves : rouges `cfb52138` et `19a1bacc`, verts `1934baf9` et `b5c98f5d`. État des 8 défauts et des restes de C18T-68 : « tenté ». Aucun « déjà fait » : chaque défaut a un test rouge sur l'ancien code.

## Ce qui change
- « Ajouter une fin » ne change rien quand son fondu n'a pas de courbe, et dit pourquoi ; sinon la fin s'éteint jusqu'au silence (197).
- « 2 · + basse » fait entendre la 808 seule quand c'est elle la basse, et le bouton 2 reste allumé (357).
- Le Break et la Fin n'ont plus de grondement, sauf en techno industrielle (359).
- Un fondu va au bout de sa partie, même après la mesure 256 ; au-delà de ce qu'une courbe sait tenir (1024 mesures en 4/4), la fiche donne cette limite (428).
- Le ✓ sur la même longueur et l'énergie déjà allumée ne disent rien (280, 282).
- La Fin garde une mélodie écrite sur une piste nommée « Montée » ; la montée de l'assistant garde son effet (295).
- Après une partie de kick et de 808, la fin garde la 808 (366).
- Restes de C18T-68, tous faits dans les deux fichiers permis : une prise qui déborde un peu, muette ou à zéro, ne retire plus la basse de la fin ; un roulement rendu indépendant ne se répète plus dans le break ou la fin ; la variation d'une partie d'énergie 4 a sa propre batterie ; V1-184, le morceau commence toujours par « Intro ».
- Trouvé par les relectures et réglé : passer de 2 à 3 puis à 2 ne prend plus une scène à chaque fois.

## Ancien test contredit
`C18t25PartSheetTest#aFadeTooFarInTheSongIsNotSaidToLackACurve` est rouge : il exigeait qu'un fondu après la mesure 256 soit refusé, la phrase de 428 exige qu'il se fasse. Le fichier est celui d'un autre lot, donc pas touché ; au chef de le retirer ou de le changer. Il est remplacé par `C18t69PartsModelTest#aPartStartingPastBar256Fades`, `C18t69PartSheetTest#aFadePastBar256DoesNotSayTheSixteenCurvesAreTaken` et `C18t69PartSheetTest#aFadePastTheLastBeatOfACurveSaysSo`.

## Limites et restes, non pris
- gêne : depuis le menu de la frise, le refus d'un fondu ou d'une fin énumère les raisons possibles au lieu de dire la vraie. Remède d'une ligne : `intent.refusal(p, index)` dans `RhythmViewModel.kt:4005` (hors liste). La fiche, elle, dit la vraie raison.
- gêne, ancien : « Montée avant » d'une partie qui commence après la mesure 255 est refusée, et le message accuse à tort les 16 courbes.
- détail, neuf et rare : une partie dont la batterie n'a que la 808, sans mélodie ni courbe de filtre, s'affiche « 2 » ; toucher « 3 » n'y change rien et l'avis parle de place. Remède dans `RhythmViewModel.kt:4005` (hors liste).
- détail : la variation d'une partie d'énergie 4 s'affiche « 3 », puisque c'est son rythme à elle.
- détail : le nom « Drop 808 » n'est pas traduit partout (`Scenes.kt`, barre du haut et page des scènes, hors liste).
- détail : une seule note par scène écrite à la main sur « Montée » passe encore pour la montée de l'assistant ; aucun champ ne les distingue.
- détail : un crash rendu indépendant, et le fill d'une partie d'une seule mesure rendu indépendant, ne sont pas reconnus après coup.
- détail : si le morceau a déjà une « Intro 2 », la première partie rendue indépendante devient « Intro 3 » (`PartIntentsTest` l'exige).
- Points de C18T-68 qui demandent `RhythmViewModel.kt`, `AudioTracks.kt`, `LiveRemixCells.kt` ou `StarterWizard.kt` : non pris.
- Clé orpheline : dans `c18t_25.json` (14 langues, autre lot), « Rien n'a changé : le fondu est déjà là, ou les 16 courbes sont prises. », remplacée par un texte de `c18t_69.json`.

## Tests (code `b5c98f5d`)
- `:project-model:test` entier : 1787 tests, 1 rouge hérité, `I18nCatalogTest#noTranslationIsLeftUnused` : 7 clés d'autres lots, plus la clé orpheline ci-dessus.
- Appli, lot et anciens tests des fichiers touchés : 446 tests, 1 rouge, l'ancien test contredit ci-dessus.
- `garde-transverse.sh` : 754 tests, 2 rouges hérités (le même I18nCatalogTest, et `Tour8KeyboardBigFontTest#phone360At200`).
- Self-test : vert, 391 verts, 0 rouge, 168 sautés.
- Aucun écran neuf ni mise en page changée : pas de capture.

tests: *C18t69PartSheetTest
fichiers: project-model/src/main/kotlin/com/pocketstudio/model/PartIntents.kt, app/src/main/java/com/pocketstudio/app/session/PartSheet.kt, project-model/src/test/kotlin/com/pocketstudio/model/C18t69PartsModelTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/C18t69MadeItsOwnTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t69PartSheetTest.kt, project-model/src/main/resources/i18n/*/c18t_69.json, docs/decisions/c18t-69.md, docs/audits/ultra/c18t-69-rapport.md, docs/audits/ultra/c18t-69-relecture.md
chemin: Morceau, fiche de la partie, Fondu après la mesure 256 | test: C18t69PartSheetTest#aFadePastBar256DoesNotSayTheSixteenCurvesAreTaken
chemin: Morceau, fiche de la partie, Fondu trop loin pour une courbe | test: C18t69PartSheetTest#aFadePastTheLastBeatOfACurveSaysSo
chemin: Morceau, fiche de la partie, Ajouter une fin avec 16 courbes | test: C18t69PartSheetTest#anEndingWithSixteenCurvesSaysTheCurvesAreTaken
chemin: Morceau, fiche de la partie, ✓ du clavier sur la même longueur | test: C18t69PartSheetTest#theKeyboardsTickOnTheSameLengthDoesNotSayTheSongIsFull
chemin: Morceau, fiche de la partie, Énergie déjà choisie | test: C18t69PartSheetTest#anEnergyAlreadyThereIsNotSaidDone
corrige: C18-rythme-197 | gravité: moyen
corrige: C18-rythme-357 | gravité: moyen
corrige: C18-rythme-359 | gravité: moyen
corrige: C18-rythme-428 | gravité: moyen
corrige: C18-rythme-280 | gravité: mineur
corrige: C18-rythme-282 | gravité: mineur
corrige: C18-rythme-295 | gravité: mineur
corrige: C18-rythme-366 | gravité: mineur
