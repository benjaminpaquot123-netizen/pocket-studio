# P-25 : rapport (annuler, écouter, enregistrer les gestes)
Branche `eq/p-25`, base `7532a51fc00bac5adec343ef11dfbbf95f9881fd` (tête finie de REP-GEL), puis `98ec2f9c8f2e1c2ce7b73f4b4808287ba5f703b7` fusionné (b8fb00178c). Dernier code : `f0ea14393942bfcf965eb3238d92cdf820847f83`.
État : 20 défauts ; 12 tentés en entier, 2 partiels (M-06-4, R-56-lufs), 6 « déjà fait » ; en plus, S-mix-2 : non pris pour son reste.

tests: P25AnnulerDitTest, P25BandeauTempoTest, P25CourbesPisteTest, P25DepartAvantDropTest, P25GesteCourtTest, P25GesteDitTest, P25MessageMorceauTest, P25NoteTenueTest, P25NotesTrouveesTest, P25PartieNommeeTest, P25PisteGeleeTest, P25PriseTest, P25RefusRepeteTest, P25SonManquantTest, P25VolumeAnnonceTest, P25VolumeGeneralTest
fichiers: app/src/main/java/com/pocketstudio/app/export/ExportOptions.kt, app/src/main/java/com/pocketstudio/app/export/ShareSheet.kt, app/src/main/java/com/pocketstudio/app/mixer/Console.kt, app/src/main/java/com/pocketstudio/app/mixer/MixerScreen.kt, app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmAutomationRecord.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmListenChoice.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmNoteTakes.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPadsPush.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmStemToNotes.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmTogglePlay.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmToggleRecord.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmWholeSong.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmWriteNoteOff.kt, project-model/src/main/resources/i18n/ar/p_25.json, project-model/src/main/resources/i18n/ar/remixvoix.json, project-model/src/main/resources/i18n/de/p_25.json, project-model/src/main/resources/i18n/de/remixvoix.json, project-model/src/main/resources/i18n/en/p_25.json, project-model/src/main/resources/i18n/en/remixvoix.json, project-model/src/main/resources/i18n/es/p_25.json, project-model/src/main/resources/i18n/es/remixvoix.json, project-model/src/main/resources/i18n/hi/p_25.json, project-model/src/main/resources/i18n/hi/remixvoix.json, project-model/src/main/resources/i18n/id/p_25.json, project-model/src/main/resources/i18n/id/remixvoix.json, project-model/src/main/resources/i18n/it/p_25.json, project-model/src/main/resources/i18n/it/remixvoix.json, project-model/src/main/resources/i18n/ja/p_25.json, project-model/src/main/resources/i18n/ja/remixvoix.json, project-model/src/main/resources/i18n/ko/p_25.json, project-model/src/main/resources/i18n/ko/remixvoix.json, project-model/src/main/resources/i18n/nl/p_25.json, project-model/src/main/resources/i18n/nl/remixvoix.json, project-model/src/main/resources/i18n/pl/p_25.json, project-model/src/main/resources/i18n/pl/remixvoix.json, project-model/src/main/resources/i18n/pt-BR/p_25.json, project-model/src/main/resources/i18n/pt-BR/remixvoix.json, project-model/src/main/resources/i18n/tr/p_25.json, project-model/src/main/resources/i18n/tr/remixvoix.json, project-model/src/main/resources/i18n/zh-CN/p_25.json, project-model/src/main/resources/i18n/zh-CN/remixvoix.json, app/src/test/java/com/pocketstudio/app/CountWordsTest.kt, app/src/test/java/com/pocketstudio/app/export/P25PartieNommeeTest.kt, app/src/test/java/com/pocketstudio/app/export/P25VolumeAnnonceTest.kt, app/src/test/java/com/pocketstudio/app/mixer/P25CourbesPisteTest.kt, app/src/test/java/com/pocketstudio/app/nav/P25VolumeGeneralTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P25AnnulerDitTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P25BandeauTempoTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P25DepartAvantDropTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P25GesteCourtTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P25GesteDitTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P25MessageMorceauTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P25NoteTenueTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P25NotesTrouveesTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P25PriseTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P25RefusRepeteTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P25SonManquantTest.kt, app/src/test/java/com/pocketstudio/app/synth/P25PisteGeleeTest.kt

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| M-06-4 | « Dans une partie de 12 mesures, la courbe que j’enregistre rejoue au même endroit que mon geste. » | **partiel** : tenté quand tout le morceau joue (le geste va sur la ligne du morceau) ; partie seule, ou courbe de partie déjà là : au-delà de la mesure 8 rien n'est écrit, et l'appli le dit ; point laissé 1 |
| C18-remix-66 | « Refaire » ne retire que les notes de ma prise, jamais une note que j'ai redessinée. | tenté |
| R-56-lufs | « J'exporte : le volume annoncé avant est celui du fichier rendu. » | **partiel**, par les mots seulement : le chiffre annoncé n'est toujours pas celui du fichier entier ; l'appli dit que le volume visé est celui du passage le plus fort, et que le fichier entier mesure un peu moins ; le son ne change pas |
| V2-247 | « Je touche Annuler : je lis ce qui a été défait (volume, couche, rythme). » | tenté |
| C18-live-10 | « J'annule le son qui a calé le tempo : le bandeau du tempo s'en va avec lui. » | **déjà fait** : P25BandeauTempoTest, vert d'emblée |
| V2-314 | « Je lance tout le morceau comme demandé : le message disparaît. » | tenté |
| C18-remix-101 | « La note que je tiens quand j'arrête la musique garde sa vraie longueur. » | **déjà fait** : P25NoteTenueTest, vert d'emblée |
| C18-remix-103 | « Si le bouton que je tourne ne peut pas être gardé, l'appli me dit pourquoi. » | tenté |
| C18-rythme-435 | « J'ouvre un projet dont un son manque : un message le dit. » | tenté |
| V1-159 | « L'assistant crée mon morceau : la lecture démarre à la mesure 1, ou un mot dit pourquoi elle part ailleurs. » | tenté : un mot le dit ; le départ avant le Drop est une décision gardée |
| V2-412 | « Je choisis une partie à exporter dans une liste qui donne son nom (Intro, Refrain). » | tenté |
| V2-315 | « Je touche l'icône de courbe d'une piste : ses courbes s'ouvrent. » | tenté |
| C18-rythme-102 | « Une seule note trouvée : je lis « en 1 note », pas « en 1 notes ». » | tenté |
| S-16-2 | « Petit écran, grand texte ou remix : le volume général du Mix reste visible sans défiler. » | tenté ; limite : point laissé 4 |
| S-61-3 | « Un mouvement de bouton très bref s'annule en un seul appui. » | tenté |
| S-77-3 | « Deux refus identiques coup sur coup me sont dits deux fois. » | **déjà fait** : P25RefusRepeteTest, vert d'emblée ; limite : point laissé 3 |
| N-35-1 | « Je choisis une piste gelée pendant une prise : la fenêtre « Piste gelée » s'affiche une fois, pas à chaque touche relâchée. » | tenté |
| C18-rythme-417 | (le vu-mètre bouge encore quand l'ambiance est relâchée) | **déjà fait** : C18t84MeterTest#theMeterStillMovesOnceTheAmbienceIsLetGo |
| C18-rythme-453 | « Une courbe « Sur toute la partie » continue là où elle en était quand la partie est coupée ou finit par un fill. » | **déjà fait** pour le son : C18t86GestePartieCoupeeTest et les tests du moteur ; le trait de lecture à l'écran : point laissé 2 |
| C18-rythme-427 | (le geste sur une boucle longue) | **déjà fait** : C18t86GesteLongueBoucleTest |
| S-mix-2 (ajouté) | « Tu recevras… » nomme aussi les fichiers de réverbe et d'écho. | déjà branché pour les pistes ; **non pris** pour l'envoi propre à une couche, point laissé 5 |

corrige: C18-remix-66 | gravité: mineur
corrige: V2-247 | gravité: mineur
corrige: V2-314 | gravité: mineur
corrige: C18-remix-103 | gravité: mineur
corrige: C18-rythme-435 | gravité: mineur
corrige: V1-159 | gravité: mineur
corrige: V2-412 | gravité: mineur
corrige: V2-315 | gravité: mineur
corrige: C18-rythme-102 | gravité: mineur
corrige: S-16-2 | gravité: mineur
corrige: S-61-3 | gravité: mineur
corrige: N-35-1 | gravité: mineur

## Chemins
chemin: Mix, bouton tourné pendant le morceau, partie de 12 mesures | test: P25GesteDitTest#aGestureInBarNineOfASongIsReplayedThere
chemin: Rythme, bouton tourné pendant une prise | test: P25GesteDitTest#aKnobTurnedPastTheCurvesEndIsSaid
chemin: mélodie, refaire une prise | test: P25PriseTest#aNoteDrawnAgainStaysWhenTheTakeIsDoneAgain
chemin: partage, volume visé | test: P25VolumeAnnonceTest#theClubVolumeSaysItIsTheLoudestPassages
chemin: partage, partie à exporter | test: P25PartieNommeeTest#thePartToExportIsChosenByItsName
chemin: barre du haut, annuler | test: P25AnnulerDitTest#undoNamesTheVolumeTheLayersTheRhythm
chemin: barre du haut, annuler un geste bref | test: P25GesteCourtTest#aVeryShortMoveIsUndoneInOneTouch
chemin: lecture de tout le morceau | test: P25MessageMorceauTest#playingTheWholeSongTakesTheMessageAway
chemin: ouverture d'un projet | test: P25SonManquantTest#aProjectWithoutOneOfItsSoundsSaysSo
chemin: assistant, morceau créé | test: P25DepartAvantDropTest#aStartBeforeTheDropIsSaid
chemin: Mix, icône de courbe d'une piste | test: P25CourbesPisteTest#theCurveIconOpensTheTracksCurves
chemin: voix ou basse trouvée dans une piste séparée | test: P25NotesTrouveesTest#theNotesFoundAreCountedByThePluralRule
chemin: Mix, téléphone couché | test: P25VolumeGeneralTest#theVolumeShowsLyingDown
chemin: prise au clavier, piste gelée | test: P25PisteGeleeTest#theFrozenTrackIsSaidOnceInATake
chemin: son qui cale le tempo | test: P25BandeauTempoTest#theTempoBannerGoesWithTheSoundUndone
chemin: note tenue à l'arrêt | test: P25NoteTenueTest#aKeyHeldAsTheMusicStopsKeepsItsLength
chemin: morceau, geste puis partie suivante, annuler | test: P25GesteCourtTest#aGestureIsUndoneInOneTouchOnceTheSongWentOnToItsNextPart
chemin: pavé XY touché très bref, annuler | test: P25GesteCourtTest#aVeryShortTouchOfTheXyPadIsUndoneInOneTouch
chemin: mélodie, note de prise posée là où une note dessinée était | test: P25PriseTest#aTakesNoteBroughtWhereADrawnOneWasGoesWithTheTake
chemin: refus répété | test: P25RefusRepeteTest#theSameRefusalIsSaidAgainOnceClosed

## Rouge puis vert
- `7d196afe6e` rouge: V2-315, the curve icon of a strip opens its curves (P25CourbesPisteTest#theCurveIconOpensTheTracksCurves)
- `4651f0d28d` rouge: V2-412, the part to export is chosen by its name (P25PartieNommeeTest#thePartToExportIsChosenByItsName)
- `12ca7835a5` rouge: C18-rythme-102, the notes found are counted by the plural rule (P25NotesTrouveesTest#theNotesFoundAreCountedByThePluralRule)
- `d5cfc7ca38` rouge: C18-rythme-435, a project without one of its sounds says so (P25SonManquantTest#aProjectWithoutOneOfItsSoundsSaysSo)
- `05b902067a` rouge: V1-159, a start before the Drop is said (P25DepartAvantDropTest#aStartBeforeTheDropIsSaid)
- `7d1bf76051` rouge: N-35-1, a frozen track is said once in a take (P25PisteGeleeTest#theFrozenTrackIsSaidOnceInATake)
- `dd37f653a5` rouge: V2-314, playing the whole song takes its message away (P25MessageMorceauTest#playingTheWholeSongTakesTheMessageAway)
- `f39be5aebe` rouge: V2-247, undo names the volume, the layers, the rhythm (P25AnnulerDitTest#undoNamesTheVolumeTheLayersTheRhythm)
- `8514fa0640` rouge: S-61-3, a very short move is undone in one touch (P25GesteCourtTest#aVeryShortMoveIsUndoneInOneTouch)
- `9be695804c` rouge: C18-remix-103, M-06-4, a gesture past the curve's end is said or kept on the song (P25GesteDitTest#aKnobTurnedPastTheCurvesEndIsSaid)
- `d9519547e7` rouge: C18-remix-66, a note drawn again stays when the take is done again (P25PriseTest#aNoteDrawnAgainStaysWhenTheTakeIsDoneAgain)
- `f488cbab24` rouge: S-16-2, the general volume shows lying down (P25VolumeGeneralTest#theVolumeShowsLyingDown)
- `10678d2ddf` rouge: R-56-lufs, the volume aimed at says where it is measured (P25VolumeAnnonceTest#theClubVolumeSaysItIsTheLoudestPassages)
- `6bfad399b8` vert: V2-315, the curve icon of a strip opens its curves (P25CourbesPisteTest#theCurveIconOpensTheTracksCurves)
- `0948164c10` vert: V2-412, the part to export is chosen by its name (P25PartieNommeeTest#thePartToExportIsChosenByItsName)
- `16d311851b` vert: C18-rythme-102, the notes found are counted by the plural rule (P25NotesTrouveesTest#theNotesFoundAreCountedByThePluralRule)
- `6e06f7893c` vert: C18-rythme-435, a project without one of its sounds says so (P25SonManquantTest#aProjectWithoutOneOfItsSoundsSaysSo)
- `ed3b24068d` vert: V1-159, a start before the Drop is said (P25DepartAvantDropTest#aStartBeforeTheDropIsSaid)
- `13b55e5c02` vert: N-35-1, a frozen track is said once in a take (P25PisteGeleeTest#theFrozenTrackIsSaidOnceInATake)
- `d6c6a7b965` vert: V2-314, playing the whole song takes its message away (P25MessageMorceauTest#playingTheWholeSongTakesTheMessageAway)
- `47148837cc` vert: V2-247, undo names the volume, the layers, the rhythm (P25AnnulerDitTest#undoNamesTheVolumeTheLayersTheRhythm)
- `c64a146fb9` vert: S-61-3, a very short move is undone in one touch (P25GesteCourtTest#aVeryShortMoveIsUndoneInOneTouch)
- `983ae6a414` vert: C18-remix-103, M-06-4, a gesture past the curve's end is said or kept on the song (P25GesteDitTest#aKnobTurnedPastTheCurvesEndIsSaid)
- `45b013ccd1` vert: C18-remix-66, a note drawn again stays when the take is done again (P25PriseTest#aNoteDrawnAgainStaysWhenTheTakeIsDoneAgain)
- `28b7fb6d84` vert: S-16-2, the general volume shows lying down (P25VolumeGeneralTest#theVolumeShowsLyingDown)
- `4ff2fcd72e` vert: R-56-lufs, the volume aimed at says where it is measured (P25VolumeAnnonceTest#theClubVolumeSaysItIsTheLoudestPassages)
- `d08e7a4890` rouge: S-61-3, a gesture is undone in one touch once the song went on to its next part (P25GesteCourtTest#aGestureIsUndoneInOneTouchOnceTheSongWentOnToItsNextPart)
- `27fc3eaf70` vert: S-61-3, a gesture is undone in one touch once the song went on to its next part (P25GesteCourtTest#aGestureIsUndoneInOneTouchOnceTheSongWentOnToItsNextPart)
- `313aad95f6` rouge: C18-remix-66, a take's note brought where a drawn one was goes with the take (P25PriseTest#aTakesNoteBroughtWhereADrawnOneWasGoesWithTheTake)
- `5a0f1399eb` vert: C18-remix-66, a take's note brought where a drawn one was goes with the take (P25PriseTest#aTakesNoteBroughtWhereADrawnOneWasGoesWithTheTake)
- `61da78dd54` rouge: S-61-3, one touch of the XY pad is one touch of undo (P25GesteCourtTest#aVeryShortTouchOfTheXyPadIsUndoneInOneTouch)
- `fabceaa937` vert: S-61-3, one touch of the XY pad is one touch of undo (P25GesteCourtTest#aVeryShortTouchOfTheXyPadIsUndoneInOneTouch)

### Preuves rejouées
14 verts sur 16 ont leur preuve dans `rouges-constates/`, rejouée sur leur parent exact. **Deux n'en ont pas** : `983ae6a414` (C18-remix-103, M-06-4) et `45b013ccd1` (C18-remix-66). Raison, une erreur du lot : le vert `c64a146fb9` appelle `followTake`, une fonction livrée seulement deux commits plus loin, dans `45b013ccd1`. `c64a146fb9` et `983ae6a414` **ne compilent donc pas seuls** (`RhythmViewModel.kt:2834 Unresolved reference 'followTake'`), et ce sont les parents de ces deux verts. L'histoire n'est pas réécrite (interdit).
Ce qui a été vu à la place : les deux tests rejoués sur `d9519547e7`, le dernier rouge avant ces verts, qui compile et ne contient aucune des deux corrections :
- `aKnobTurnedPastTheCurvesEndIsSaid` : rouge, « nothing said » ; `aGestureInBarNineOfASongIsReplayedThere` : rouge, « expected:<2> but was:<0> » ;
- `aNoteDrawnAgainStaysWhenTheTakeIsDoneAgain` : rouge, « expected:<[Note(start=192, length=17…)]> but was:<[]> ».
Les mêmes tests sont verts sur la tête.

### Trouvé en route
- Première relecture (jusqu'à `77a18b9295`) : 0 bloquant, 0 grave. Deux vrais manques corrigés par les deux paires suivantes : le geste qui demandait deux appuis quand le morceau était passé à la partie suivante ; la note de prise posée à la place d'une note dessinée.
- `:project-model:test` en entier : deux « bar » anglais dans nos phrases en indonésien, devenus « birama » (`Tour6LanguagesTest`).
- Garde transverse : l'icône des courbes déclarait l'aide de sa voisine ; elle déclare la sienne (`ScreenScanTest`, aucun plafond relevé).
- Deuxième relecture (jusqu'à `2d539050df`) : 0 bloquant, 0 grave. Corrigés : le pavé XY touché très bref, qui demandait deux ↶ (dernière paire) ; « volume » en hindi, qui se disait comme « son » ; le nom technique de l'icône des courbes, le même que celui du bouton de la fiche de piste. Son doute sur une modification faite hors du fil principal à l'ouverture de « Découper » est levé par lecture : `CutScreen.kt` l. 484 part d'un `LaunchedEffect`, donc du fil principal.

### Rouges refaits
- V2-412 et V2-315 : le test rouge regardait au mauvais endroit de l'écran ; corrigé avant le vert, dans un commit « tests: ». M-06-4 : `aGestureInBarNineOfASongIsReplayedThere` attendait 0,4 sur une courbe qui va de 0 à 1 (un panoramique de 0,4 y vaut 0,7). La preuve rejouée est celle du parent de chaque vert, donc du test corrigé.
- C18-remix-103 et M-06-4 ont un seul rouge et un seul vert : c'est la même fonction, celle qui place le geste sur la courbe.

## Anciens tests changés
- `CountWordsTest` : trois phrases retirées de sa liste « jamais pour 1 ». Phrase qui les remplace : « Une seule note trouvée : je lis « en 1 note », pas « en 1 notes ». » (C18-rythme-102). Le test devient plus exigeant, pas moins.

## Points laissés, avec la ligne voulue
1. **M-06-4, courbe de partie au-delà de la mesure 8** : une courbe de partie tient 128 pas, et cette limite est écrite dans cinq fichiers dont `Engine.cpp` n'est pas le seul. Voulu, ensemble : `AutomationLane.STEPS` à 256 (modèle), `Automation::kSteps` à 256 (`Engine.h` l. 349), `CURVE_STEPS` et le codage de `loopSteps` sur 9 bits (`NativeEngine.kt` l. 866 ; `Engine.cpp` l. 774, masque `0x1FF`), `AutomationCard.kt` l. 377 et 538, `StemExports.kt` l. 221. `Engine.cpp` seul n'aurait rien réparé : il n'a pas été touché.
2. **C18-rythme-453, trait de lecture** : le son continue au bon endroit ; le trait dessiné sur la courbe se règle dans `AutomationCard.kt`, hors de la fiche. Lu, pas vérifié à l'écran.
3. **S-77-3** : carte fermée, le même refus est redit ; carte encore ouverte, la même phrase reste affichée sans signe neuf. Voulu : dans `AppRootNotices.kt` (interdit), un petit signal quand la même phrase revient.
4. **S-16-2** : téléphone de 640 dp couché et texte à 200 % : la page du Mix n'a plus que 20 dp de haut, le volume ne peut pas y tenir. La barre du haut et celle du bas prennent la place ; voulu : les réduire dans `AppRoot*.kt` (interdit).
5. **S-mix-2, le reste** : voulu, `feedsReturn` en `internal` dans `RvmReturnStems.kt`, un champ `returns` dans `StemPlan` (`StemExports.kt`) rempli par `feedsReturn(0)` et `feedsReturn(1)`, et `it + plan.returns` dans `MixerScreen.kt` l. 1086. Les deux premiers fichiers sont hors de la fiche.
6. **C18-rythme-435** : le test cité par la fiche, `Cherche18RythmeSonIllisibleTest`, n'existe pas dans la base ; le défaut est prouvé par `P25SonManquantTest`.
7. **R-56-lufs** : la phrase « Le fichier entier mesure un peu moins » sort dès que le morceau a des parties ; si l'on n'exporte qu'une seule partie, elle peut être de trop. Voulu : la condition sur la partie choisie (`o.part`), à passer de `ExportOptions` à `ShareSheet.kt`.
8. **V2-247** : un volume bougé en même temps que sa courbe se dit « le mixage, l'automation », pas « le volume ».
9. **V1-159** : la phrase du départ remplace le message qui était affiché à ce moment.
10. **M-06-4** : un geste fait aux mesures 1 à 4 d'une partie de 12 rejoue aussi aux mesures 9 à 12, car la courbe boucle sur 8. Déjà là avant le lot ; se règle avec le point 1.
11. **Tests plus faibles que les autres** : P25NotesTrouveesTest lit le source ; P25CourbesPisteTest prouve l'appel, pas la fenêtre ouverte ; P25MessageMorceauTest pose lui-même le message ; P25RefusRepeteTest ferme le message entre les deux refus ; P25VolumeGeneralTest ne couvre pas le grand texte couché ; le test du pavé XY ne joue qu'un seul toucher, ni un long glissé ni deux touchers séparés.
12. **C18-remix-66, cas rare** : effacer une note de la prise, en dessiner une exactement pareille, puis ↶ et ↷ : elle compte de nouveau comme une note de la prise, et « Refaire » l'enlève (↶ la rend). Voulu, dans `TakeTrail.follow` (`RvmNoteTakes.kt`) : retenir au ↷ si la note était dessinée.
13. **Coût non mesuré** : `TakeTrail.follow` compare les notes enlevées et ajoutées deux à deux ; changer la force de centaines de notes d'un coup, carte de prise ouverte, pourrait saccader.

## Vérifications
- Cœur du moteur, `./scripts/host-tests.sh` : tout passe (le moteur n'est pas touché).
- `*P25*`, tout `com.pocketstudio.app.mixer`, `ScreenScanTest`, `HelpCoverageTest`, les tests des courbes, des macros et de l'annulation, `SpacesTest` et `RepT17MixConsoleTest`, sur `f0ea143939` : tout vert.
- Anciens tests des fichiers touchés, et RepGel*, P58*, P44*, P47*, P55*, P57*, P14* (1 514 tests, sur `5a0f1399eb`, avant les corrections de mots et d'étiquettes et avant celle du pavé XY ; cette liste entière n'a pas été rejouée depuis, seulement les tests ciblés de la ligne du dessus) : 3 rouges, tous sur la base, nommés plus bas.
- `:project-model:test` en entier (2 745 tests, mots indonésiens corrigés) : 1 rouge, sur la base.
- `scripts/bench/garde-transverse.sh`, rejouée en entier sur `9ff4f43c76` : 48 classes, 757 tests, toutes vertes ; elle sort quand même en code 1, « ROUGE langues », à cause du rouge de base du catalogue (`I18nCatalogTest`).
- `scripts/bench/selftest.sh` sur `9ff4f43c76` : vert, code 0 ; 401 verts, 0 rouge, 168 sautés (ceux d'un tour de sièges, `-Phuman.dir`).

## Ce qui n'est pas vert
Quatre rouges, tous rejoués et rouges aussi sur la base fusionnée `b8fb00178c` :
- `CountWordsTest#everyCountHasItsFormsInEveryLanguage` : dix formes manquent dans `pl/plurals.json` et `ar/plurals.json` (interdits) pour « Il manque %d pads dans ta prise : pas assez de mémoire pour les charger. » et « %d sons manquent : ils ne sont plus sur le téléphone. Choisis-les à nouveau. ». Voulu : ajouter `few` et `many` en polonais, `two`, `few` et `many` en arabe, aux deux phrases (4 + 6 = 10).
- `I18nCatalogTest#noTranslationIsLeftUnused` : trois traductions que plus rien n'affiche : `board.json` « Mis à jour : pad live %d. », `c18t_03.json` « Le pad live %1$d : il tient maintenant « %2$s », il n'est pas remplacé. », `c18t_55.json` « Pad %d du Live ». Voulu : les retirer.
- `PieceSheetTest#deletingAPieceASongUsesTakesNothingOutOfTheSong` : attend « Pad 5 », l'écran dit « Pad A5 ». Voulu, l. 84 : `assertTextContains("Pad A5", substring = true)`.
- `Coquille2SeatTest#p6_aTakeInABrickIsCountedAtTheLengthHeard`.
