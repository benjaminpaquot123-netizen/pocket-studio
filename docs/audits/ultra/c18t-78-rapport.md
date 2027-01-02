# Rapport du lot C18T-78 (correcteur, 2026-12-23)

État : « tenté », jamais « corrigé » (un testeur neuf doit le constater). Branche `eq/c18t-78`, commits du lot après `62b233a6e` (fusions de 31, 51, 55, 66, 70 et 68 sur la tête finie de 80).
Rouges `a03199e3c`, `5cc7319e2`, vert `116a7f721`. Après une première relecture et le passage des anciens tests : rouges `129cd1a2e`, `6e5789007`, `3a2e046e7`, verts `a4edfaea0`, `96fa40c8a`, `adbf076f1`. Tests ajoutés `1a17cecc2`, `6d8d10d7c`. Intégration `245d32ff8` (paquet 49) fusionnée en `7edd26084` : aucun code de l'appli, du modèle ni du moteur n'y change pour ce lot.
Choix : `docs/decisions/c18t-78.md`.

| Défaut | Gravité | État | Preuve |
|---|---|---|---|
| C18-rythme-250 | grave | tenté | C18t78PlaceDansLeMorceauTest#aVoiceFollowsItsPartWhenAnEarlierOneIsRepeated ; #aVoiceFollowsItsPartWhenItIsMovedFirst ; #aCurveFollowsItsPartWhenAnEarlierOneIsRepeated ; C18t78PositionDuMorceauTest#theVoiceHeardMovesWithTheEnginesPlace |
| C18-rythme-367 | grave | tenté | C18t78FantomeTest#aDeletedFrozenInstrumentIsNoLongerHeard |
| C18-rythme-368 | grave | tenté | C18t78FantomeTest#aVoiceFollowsItsPartWhenTheDrumsBeforeItGrow ; #aVoiceFollowsItsPartWhenATakeMakesRoomBeforeIt |
| C18-rythme-140 | gêne | tenté | C18t78PartieSuivanteTest#aNewMetreReachesTheNextPart |
| C18-rythme-141 | gêne | tenté | C18t78PartieSuivanteTest#theAcidLineRemovedIsGoneFromTheNextPart ; #anInstrumentDeletedIsGoneFromTheNextPart |
| C18-rythme-262 | gêne | tenté | C18t78BatterieEmprunteeTest#aNextPartWithTheDrumsOfThisOneGetsTheHit |
| C18-rythme-389 | gêne | tenté | C18t78CourbeParPartieTest#aCurveBegunInAPartStaysInThatPart ; #aGestureRecordedLeavesTheSongGoingOn |
| C18-rythme-452 | gêne | tenté | C18t78PartieAllongeeTest#aPartMadeLongerWhileItPlaysIsHeardWhole |
| C18-rythme-456 | gêne | tenté | C18t78SuiteArmeeTest#aVoiceKeptToTheFirstPartIsSilentInTheNext |
| C18-rythme-458 | gêne | tenté | C18t78SuiteArmeeTest#aMelodyRecordedInTheFirstPartIsHeardInTheNext |
| C18-rythme-469 | gêne | tenté | C18t78CouperPuisEditerTest#drumsMutedInThePartHeardStaySilentWhenAHitIsAdded |
| C18-rythme-470 | gêne | tenté | C18t78VoixUneFoisTest#aVoicePlayedOnceComesBackWithItsPartWhenTheDrumsGrow ; #aVoicePlayedOnceComesBackWithItsPartMadeLongerWhilePlaying |
| C18-rythme-471 | gêne | tenté | C18t78SuiteOublieeTest#aCurveAddedLeavesTheNextPartItsOwnCurve |
| C18-rythme-472 | gêne | tenté | C18t78SuiteOublieeTest#aTrackDuplicatedPlaysInTheNextPartToo |
| C18-rythme-457 | détail | tenté | C18t78SuiteArmeeTest#anEffectOfThePartWhoseDrumsAreBorrowedIsHeardInTheNext |

Phrases d'acceptation :
- C18-rythme-250 : « Quand je change l'ordre ou la répétition des parties en jouant, la voix et les courbes s'entendent tout de suite là où la frise les montre. »
- C18-rythme-367 : « Quand je supprime une piste gelée pendant la lecture, je ne l'entends plus. »
- C18-rythme-368 : « Quand j'allonge une partie pendant la lecture, la voix s'entend là où la frise la montre. »
- C18-rythme-140 : « La partie suivante joue dans la mesure choisie, dès son premier temps. »
- C18-rythme-141 : « Une piste supprimée ne s'entend plus, dans aucune partie. »
- C18-rythme-262 : « Un coup ajouté s'entend dès la partie suivante si elle joue cette même batterie. »
- C18-rythme-389 : « Je dessine une courbe « Par partie » en jouant : la partie reste sous mon doigt et tout mon trait va dans celle où je l'ai commencé. »
- C18-rythme-452 : « Quand j'allonge la partie que j'entends, elle se joue en entier avant la suivante. »
- C18-rythme-456 : « Quand je change où joue une voix pendant le morceau, la partie suivante en tient compte. »
- C18-rythme-458 : « Une mélodie enregistrée pendant A s'entend dès B quand le morceau l'y met. »
- C18-rythme-469 : « Quand je coupe ou rallume une piste dans la partie qui joue, ce que j'y ajoute ensuite s'entend seulement si la piste est allumée. »
- C18-rythme-470 : « Quand j'allonge ma partie, la voix qui joue une fois revient avec la partie, pas avant. »
- C18-rythme-471 : « Quand j'ajoute une courbe ou une piste pendant une partie, la partie suivante garde ses propres courbes. »
- C18-rythme-472 : « Une piste dupliquée pendant A s'entend dès B, comme l'original. »
- C18-rythme-457 : « L'effet d'une batterie empruntée s'entend dans la partie suivante comme il s'entendra au prochain ▶. »

tests: C18t78BatterieEmprunteeTest, C18t78CouperPuisEditerTest, C18t78CourbeParPartieTest, C18t78FantomeTest, C18t78PartieAllongeeTest, C18t78PartieSuivanteTest, C18t78PlaceDansLeMorceauTest, C18t78PositionDuMorceauTest, C18t78SuiteArmeeTest, C18t78SuiteOublieeTest, C18t78VoixUneFoisTest

fichiers: app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t78BatterieEmprunteeTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t78CouperPuisEditerTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t78CourbeParPartieTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t78FantomeTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t78PartieAllongeeTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t78PartieSuivanteTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t78PlaceDansLeMorceauTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t78PositionDuMorceauTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t78SuiteArmeeTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t78SuiteOublieeTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t78VoixUneFoisTest.kt, project-model/src/main/kotlin/com/pocketstudio/model/Scenes.kt, docs/decisions/c18t-78.md, docs/audits/ultra/c18t-78-rapport.md
fichiers: project-model/src/main/resources/i18n/*/c18t_63.json project-model/src/main/resources/i18n/*/c18t_80.json

Ligne ajoutée le 2026-12-24 par PRÉPA-50 à la demande du chef : ces fichiers sont dans la branche par ses fusions (textes et écrans d'autres lots, intégration), aucun commit du lot ne les écrit.

mesure avant: sur les commits rouges : le nouveau départ de la voix (pas 32, ou 64 après une prise qui fait de la place) n'est jamais envoyé au moteur ; la partie allongée est coupée (ordre entendu 0:0, 1:1, 2:3) ; la voix jouée une fois revient tous les 16 pas pour une partie de 64 ; le trait d'une courbe se partage entre deux parties ([4], [5]) ; la partie suivante prend la courbe de l'autre (0,2 au lieu de 0,9).

mesure après: départ 32 et 64 envoyés, sur le même pas que la place du moteur ; ordre 0:0, 0:1, 1:2 ; retour tous les 64 pas ; trait entier [4, 5] dans la première partie ; 0,9.

chemin: Morceau, répétition d'une partie en jouant | test: C18t78PlaceDansLeMorceauTest#aVoiceFollowsItsPartWhenAnEarlierOneIsRepeated
chemin: Morceau, piste gelée supprimée en jouant | test: C18t78FantomeTest#aDeletedFrozenInstrumentIsNoLongerHeard
chemin: Batterie, longueur changée pendant le morceau | test: C18t78FantomeTest#aVoiceFollowsItsPartWhenTheDrumsBeforeItGrow
chemin: Mesure changée pendant le morceau | test: C18t78PartieSuivanteTest#aNewMetreReachesTheNextPart
chemin: Ligne acid supprimée pendant le morceau | test: C18t78PartieSuivanteTest#theAcidLineRemovedIsGoneFromTheNextPart
chemin: Grille, batterie partagée entre deux parties | test: C18t78BatterieEmprunteeTest#aNextPartWithTheDrumsOfThisOneGetsTheHit
chemin: Automation, courbe « Par partie » dessinée en jouant | test: C18t78CourbeParPartieTest#aCurveBegunInAPartStaysInThatPart
chemin: Automation enregistrée au curseur en jouant | test: C18t78CourbeParPartieTest#aGestureRecordedLeavesTheSongGoingOn
chemin: Partie entendue allongée | test: C18t78PartieAllongeeTest#aPartMadeLongerWhileItPlaysIsHeardWhole
chemin: Voix, où elle joue | test: C18t78SuiteArmeeTest#aVoiceKeptToTheFirstPartIsSilentInTheNext
chemin: Mélodie enregistrée pendant le morceau | test: C18t78SuiteArmeeTest#aMelodyRecordedInTheFirstPartIsHeardInTheNext
chemin: Piste coupée dans la partie qui joue | test: C18t78CouperPuisEditerTest#drumsMutedInThePartHeardStaySilentWhenAHitIsAdded
chemin: Voix jouée une fois par partie | test: C18t78VoixUneFoisTest#aVoicePlayedOnceComesBackWithItsPartWhenTheDrumsGrow
chemin: Courbe ajoutée en jouant | test: C18t78SuiteOublieeTest#aCurveAddedLeavesTheNextPartItsOwnCurve
chemin: Piste dupliquée en jouant | test: C18t78SuiteOublieeTest#aTrackDuplicatedPlaysInTheNextPartToo
chemin: Effet d'une batterie empruntée | test: C18t78SuiteArmeeTest#anEffectOfThePartWhoseDrumsAreBorrowedIsHeardInTheNext

corrige: C18-rythme-250 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer ; preuve rouge puis vert par C18t78PlaceDansLeMorceauTest#aVoiceFollowsItsPartWhenAnEarlierOneIsRepeated
corrige: C18-rythme-367 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer ; preuve rouge puis vert par C18t78FantomeTest#aDeletedFrozenInstrumentIsNoLongerHeard
corrige: C18-rythme-368 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer ; preuve rouge puis vert par C18t78FantomeTest#aVoiceFollowsItsPartWhenTheDrumsBeforeItGrow
corrige: C18-rythme-140 | gravité: moyen
corrige: C18-rythme-141 | gravité: moyen
corrige: C18-rythme-262 | gravité: moyen
corrige: C18-rythme-389 | gravité: moyen
corrige: C18-rythme-452 | gravité: moyen
corrige: C18-rythme-456 | gravité: moyen
corrige: C18-rythme-458 | gravité: moyen
corrige: C18-rythme-469 | gravité: moyen
corrige: C18-rythme-470 | gravité: moyen
corrige: C18-rythme-471 | gravité: moyen
corrige: C18-rythme-472 | gravité: moyen
corrige: C18-rythme-457 | gravité: mineur

## Anciens tests changés
Aucun.

## Déjà faits
Aucun.

## Non pris
Aucun : les quinze points sont tentés, sans attendre 57 ni 71.

## Trouvé en route
- Première relecture (sur `a4edfaea0`) : enregistrer un geste (curseur, bouton) allumait « ⟳ Partie », grave, venu de ce lot ; la voix bougeait deux pas avant la place du moteur, puis un pas après. Prouvés rouges, puis réparés.
- `C18t80PartieTest` : la partie allongée par la prise se joue maintenant en entier (452), le morceau durait donc plus que le test, et la veille des bascules survivait au moteur. Elle s'arrête désormais avec lui.
- Pendant une prise au micro sur le morceau, la place du moteur et celle des voix attendent la partie suivante : `C18t78PositionDuMorceauTest#aVoiceHeardWhileSingingWaitsForTheNextPart`.

- Déjà là avant ce lot, hors des phrases d'acceptation, vus à la lecture par la relecture : « Couper ici » avant la tête de lecture rejoue la seconde moitié depuis son début (`splitSongPart`) ; une scène jouée une seule fois sans morceau, allongée en route, s'arrête à l'ancienne longueur (`endAloneAfterOnePass`).
- Trois tests ajoutés après la réparation, verts d'emblée sur elle (jamais vus rouges) : partie déplacée, partie allongée en jouant, instrument supprimé.

## Restes mineurs
- Hors morceau, changer la mesure dans les 40 ms après une bascule de scène peut faire repartir la scène à la barre suivante (`setBeatsPerBar`). Vu à la lecture.
- Un point de courbe posé dans les 40 ms après un changement de partie peut laisser l'écran sur l'ancienne partie. Vu à la lecture.
- Une remise en place du moteur qui manquerait son pas tomberait au double de ce pas, avec l'ancienne place : la position serait fausse jusqu'à la partie suivante ou au prochain envoi. Très improbable, vu à la lecture.
- File de commandes pleine : places ou partie suivante incomplètes jusqu'au prochain envoi. Vu à la lecture.
- « Annuler » sur une courbe « Par partie » allume aussi « ⟳ Partie », comme pour les notes.
- Pendant une prise au micro, les voix et la place du moteur attendent la partie suivante (choix noté).
- « Annuler » et un changement de mesure renvoient les voix avant que la place du moteur soit remise : un saut de deux pas au plus. Vu à la lecture.
- Une retouche dans les deux derniers pas d'une partie : les voix partent tout de suite, la place du moteur à la partie suivante. Vu à la lecture.
- Après une partie retirée pendant qu'elle joue, les nouvelles places partent jusqu'à 40 ms après sa fin. Vu à la lecture.
- Rien écouté sur un téléphone.

## Clés orphelines
Aucune créée : pas de texte neuf, pas de `c18t_78.json`.

## Tests joués
- `:app:testDebugUnitTest` sur `adbf076f1`, familles Song, Scene, Take, Live, Automation, Insert, Freeze, Loop, Undo, Acid, Follow, Export, C18t et voisines : 3 488 tests, 2 rouges, 642 sautés (voir plus bas).
- `*C18t78*` avec les trois tests ajoutés : tout vert.
- `:project-model:test` en entier : 2 045 tests, 1 rouge hérité.
- `scripts/bench/garde-transverse.sh` : 48 classes, 757 tests de l'appli, verts ; sa part « langues » est rouge à cause du même test hérité, donc le script sort en erreur.

- Après la fusion de l'intégration : `*C18t78*`, `*C18t80*`, `*PadLive*` et les anciens tests nommés par la fiche côté appli, tout vert ; `:project-model:test` en entier, le même rouge hérité seul.

## Ce qui n'est pas vert
- `I18nCatalogTest#noTranslationIsLeftUnused` : hérité (15 clés d'autres lots, 7 après la fusion ; ce lot n'a aucun texte).
- `C18t04LiveKeysTest#theNamesShowUnderTheBlackKeysInBigLetters` : hérité, rouge aussi sur le code d'avant les réparations.
- `C18t07CreationsTest#myVoiceAfterPadLiveNeverGoesOverLive` : rouge une fois dans le grand passage (« home: not in time », délai de 40 s), vert rejoué deux fois ensuite, dont une avec la classe entière (9 tests). Cause non établie ; la charge de la machine est probable.
- `RepT17PadliveStillPadsTest#thePadsOnlyGrowWhilePlusFolds` : hérité de 31, remplacé par le lot 26.
- Rien entendu sur un téléphone : le moteur est simulé dans les tests de ce lot.
- Pré-vol et self-test : lancés après ce rapport ; leur résultat est dans le message de fin.
