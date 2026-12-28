# T18-06 : rapport (Partage, courbes et volumes)

Branche `eq/t18-06`, base `e7846a9319` (lot 49), puis quatre fusions : lot 84 `c3a3782653`, lot 86 `478972006a`, intégration `78733ee77a`, T18-05 `4852fe96fb`. Dernier code : `fd75cc1f6c`.
État : dix points tentés. Aucun en partie, aucun bloqué, aucun « déjà fait » en entier.

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| V2-041 | Je tape un nom, je partage puis j'annule : le morceau garde son ancien nom. | tenté (partage et vidéo) |
| V2-129 | Je tape un nom, je partage, je touche « Annuler » : le nom tapé est encore là. | tenté |
| V2-044 | Je fais retour pendant « Je prépare ton morceau… » : un message dit que le partage est annulé. | tenté |
| V2-040 | Je change le nom au partage : je vois en entier la phrase et l'interrupteur qui renomment le morceau. | tenté |
| V2-087 | Après un envoi, je retrouve le choix du volume avant d'en refaire un. | tenté (carte d'export du Mix) |
| V2-010 | Sortie à +5, je touche « Tout remettre à la normale » : la « Sortie » revient à son volume de départ. | tenté |
| V2-030 | Je pose une ambiance sur une piste qui a une courbe d'effet : la question dit que la courbe part aussi. | tenté |
| V2-116 | J'enregistre un réglage sur une boucle de 8 mesures : la courbe fait 8 mesures. | tenté |
| V1-246 | En mode Simple, chaque texte envoie vers un onglet qui existe avec ce nom à l'écran. | tenté |
| C18-rythme-83 | J'exporte seulement une partie du morceau : le niveau que j'entends en direct ne change pas. | tenté |

## Rouge puis vert
```
354eca8116 rouge: T18-06 V2-041, V2-129 and V2-044, a share cancelled gives the name back, keeps what was typed and says so (T1806PartageAnnuleTest#aShareCancelledGivesTheSongItsNameBack, #theNameTypedIsStillThereOnThePage, #aShareCancelledIsSaid)
3ce94b7da3 vert: T18-06 V2-041, V2-129 and V2-044, a share cancelled gives the name back, keeps what was typed and says so (T1806PartageAnnuleTest#aShareCancelledGivesTheSongItsNameBack, #theNameTypedIsStillThereOnThePage, #aShareCancelledIsSaid)
099707d6c8 rouge: T18-06 V2-040, the switch that renames the song is whole once a name is typed (T1806NomEntierTest#theSwitchIsWholeOnAShortPage)
5fa83fc753 rouge: T18-06 V2-087, the volume choice stays in sight after an export (T1806VolumeApresEnvoiTest#theVolumeChoiceIsInSightBetweenTheBars)
4260e8ee13 rouge: T18-06 V2-010, the output goes back to its start with the volumes (T1806MixTest#theOutputGoesBackToItsStartWithTheVolumes)
d2ecbf65a6 rouge: T18-06 V2-030, an ambience says that the effect's curve goes (T1806MixTest#anAmbienceOverAnotherSaysItsCurveGoes)
e732b0a949 rouge: T18-06 V2-116, a gesture over eight bars makes a curve of eight bars (T1806MixTest#aGestureOverEightBarsMakesACurveOfEightBars)
663dd3f944 rouge: T18-06 V1-246, an empty song sends to an area the mode Simple has (T1806MixTest#anEmptySongSendsToAnAreaTheModeSimpleHas)
42aaad5fcf rouge: T18-06 C18-rythme-83, one part exported leaves the whole song's live level alone (T1806NiveauPartieTest#exportingOnePartLeavesTheSongsLiveLevelAlone)
6e4ea3cab8 vert: T18-06 V2-040, the switch that renames the song is whole once a name is typed (T1806NomEntierTest#theSwitchIsWholeOnAShortPage)
37b5044b61 vert: T18-06 V2-087, the volume choice stays in sight after an export (T1806VolumeApresEnvoiTest#theVolumeChoiceIsInSightBetweenTheBars)
88eb4b390a vert: T18-06 V2-010, the output goes back to its start with the volumes (T1806MixTest#theOutputGoesBackToItsStartWithTheVolumes)
e421facd39 vert: T18-06 V2-030, an ambience says that the effect's curve goes (T1806MixTest#anAmbienceOverAnotherSaysItsCurveGoes)
395f37a0b4 vert: T18-06 V2-116, a gesture over eight bars makes a curve of eight bars (T1806MixTest#aGestureOverEightBarsMakesACurveOfEightBars)
c74fffd86f vert: T18-06 V1-246, an empty song sends to an area the mode Simple has (T1806MixTest#anEmptySongSendsToAnAreaTheModeSimpleHas)
dfe897b7ae vert: T18-06 C18-rythme-83, one part exported leaves the whole song's live level alone (T1806NiveauPartieTest#exportingOnePartLeavesTheSongsLiveLevelAlone)
927c52370b docs: T18-06 decisions
9457ec07c9 docs: T18-06 report
2209efcc3e docs: T18-06 report, the gravity word the pre-flight reads
28329c34ff rouge: T18-06 V2-041, a video cancelled gives the song its name back (T1806VideoAnnuleeTest#aVideoCancelledGivesTheSongItsNameBack, #cancelledFromTheNotificationToo, #cancelledAtTheSecondTry)
fd75cc1f6c vert: T18-06 V2-041, a video cancelled gives the song its name back (T1806VideoAnnuleeTest#aVideoCancelledGivesTheSongItsNameBack, #cancelledFromTheNotificationToo, #cancelledAtTheSecondTry)
c1e377dea3 docs: T18-06 decisions, the video cancelled
```
- Changé dans un commit vert : trois lignes de `T1806MixTest` (deux pour V2-010, une pour V2-030) lisaient `vm.notice` alors que ces messages passent par `vm.done`. Le rouge de V2-010 s'arrêtait avant cette ligne, sur la valeur de la Sortie.

## À savoir
- V2-041, vidéo : une première relecture neuve, sur `2209efcc3e`, a trouvé un grave : une vidéo annulée gardait le nouveau nom, ce que ce rapport disait « en partie ». Réparé depuis (`28329c34ff` rouge, `fd75cc1f6c` vert), sans toucher à `export/video`. Limite : si je retouche le morceau avant de lancer la vidéo, il garde le nouveau nom. Une vidéo réussie est simulée dans le test (pas d'encodeur H.264 ici).
- Restes mineurs de cette relecture, non pris : un partage qui échoue ne rend pas un nom tapé que le morceau n'a pas pris (V2-129 ne parle que de l'annulation) ; le geste retour de V2-044 est lu dans `ShareSongUi.kt`, pas joué par un test, qui appelle `cancelExport()`.
- V2-087 : la page « Partager » gardait déjà son choix après un envoi (test vert d'emblée, `theShareSheetKeepsItsVolumeAfterAShare`). Le défaut était dans la carte d'export du Mix.
- V2-010 : un morceau fait à la main enregistré avant la règle des −6 dB revient à −6 dB, pas à 0 ; un morceau de l'assistant enregistré avant ce lot revient à −1 dB, la valeur habituelle de l'assistant. ↶ annule. Les courbes de volume ne sont pas remises (voisin rythme-297).
- V2-030 : si les effets sont ouverts sans que les courbes du Mix soient connues, pas de question sur la courbe ; le message d'après le dit et ↶ la rend. La question avec la phrase de la courbe est prouvée par test, sans capture regardée.
- V2-116 : une courbe tient 128 pas au plus ; une partie plus longue a une courbe de 128 pas. Une courbe qui existe déjà garde sa longueur. Voisins rythme-453 et rythme-427 non pris.
- V1-246 : les autres textes qui nomment « Structure » ont été relus. `Welcome.kt`, `MixerScreen.kt`, `TimelineScreen.kt`, `AudioTracksScreen.kt`, `Glossary.kt` et le guide regardent déjà le mode. `RvmFreeze.kt:37` et `:102` ne le regardent pas, mais « Geler » n'est pas proposé en Simple (`AppRoot.kt:2664`).
- Textes : `t18_06.json`, 14 langues, traductions non relues par des locuteurs.
- Anciens tests : `RepRvmExportTest#anOlderEditUndoneKeepsTheSharedName` défait maintenant le tempo pendant le partage, plus après : « Je tape un nom, je partage puis j'annule : le morceau garde son ancien nom. » (V2-041) dit la suite, prouvée par `T1806PartageAnnuleTest#anEditUndoneAfterTheCancelKeepsTheOldName`. Aucun retiré.
- Gravité : la fiche dit « gêne » pour les dix ; le pré-vol n'accepte pas ce mot, les lignes « corrige: » disent donc « moyen », comme T18-05.
- Captures regardées en entier, non commitées : « Partager » à 480, 520 et 560 dp de haut, carte d'export à 500 dp (M4a, Flac). Pas essayé sur un téléphone.

## Vérifications
- T1806 et `RepRvmExportTest` sur `fd75cc1f6c` (à l'ordre des imports près) : 0 rouge. Avant le correctif de la vidéo : anciens tests des fichiers touchés, 0 rouge ; deuxième série plus large (Mix, partage, effets, T1805, règles d'architecture) : 118 tests, 1 rouge, `ArchitectureRulesTest#oneSoundBrowser`. Il existait au départ : il refuse `rememberPadSoundPicker`, déjà dans `AppRoot.kt:6704` à `e7846a9319`, fichier que ce lot ne touche pas.
- Sur `c1e377dea3`, toutes les classes de test qui touchent le partage, le renommage ou la vidéo, plus `ArchitectureRulesTest` : 220 tests, 1 rouge (le même `oneSoundBrowser`), 1 sauté.
- `:project-model:test` en entier : 0 rouge (sur `dfe897b7ae` ; `project-model` n'a pas changé depuis).
- `garde-transverse.sh` : verte sur `fd75cc1f6c`, 48 classes, 757 tests.
- `selftest.sh` : vert sur `c1e377dea3` (même code que `fd75cc1f6c`) : 401 verts, 0 rouge, 0 en quarantaine, 168 sautés, tous connus du banc.

## Tests
tests: *T1806*
fichiers: app/src/main/java/com/pocketstudio/app/export/ShareSheet.kt, app/src/main/java/com/pocketstudio/app/mixer/MixerScreen.kt, app/src/main/java/com/pocketstudio/app/mixer/QuickFx.kt, app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmAutomation.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmAutomationRecord.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmExport.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmInserts.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmMixer.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmProjectName.kt, app/src/test/java/com/pocketstudio/app/export/T1806NomEntierTest.kt, app/src/test/java/com/pocketstudio/app/export/T1806PartageAnnuleTest.kt, app/src/test/java/com/pocketstudio/app/export/T1806VideoAnnuleeTest.kt, app/src/test/java/com/pocketstudio/app/mixer/T1806VolumeApresEnvoiTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/RepRvmExportTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/T1806MixTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/T1806NiveauPartieTest.kt, docs/decisions/t18-06.md, project-model/src/main/kotlin/com/pocketstudio/model/Project.kt, project-model/src/main/resources/i18n/ar/t18_06.json, project-model/src/main/resources/i18n/de/t18_06.json, project-model/src/main/resources/i18n/en/t18_06.json, project-model/src/main/resources/i18n/es/t18_06.json, project-model/src/main/resources/i18n/hi/t18_06.json, project-model/src/main/resources/i18n/id/t18_06.json, project-model/src/main/resources/i18n/it/t18_06.json, project-model/src/main/resources/i18n/ja/t18_06.json, project-model/src/main/resources/i18n/ko/t18_06.json, project-model/src/main/resources/i18n/nl/t18_06.json, project-model/src/main/resources/i18n/pl/t18_06.json, project-model/src/main/resources/i18n/pt-BR/t18_06.json, project-model/src/main/resources/i18n/tr/t18_06.json, project-model/src/main/resources/i18n/zh-CN/t18_06.json
chemin: Partager, nom tapé puis « Annuler », nom du morceau | test: T1806PartageAnnuleTest#aShareCancelledGivesTheSongItsNameBack
chemin: Partager, annulé, une autre retouche puis ↶ | test: T1806PartageAnnuleTest#anEditUndoneAfterTheCancelKeepsTheOldName
chemin: Partager (page), nom tapé puis « Annuler » | test: T1806PartageAnnuleTest#theNameTypedIsStillThereOnThePage
chemin: Partager (feuille rouverte), nom tapé puis « Annuler » | test: T1806PartageAnnuleTest#theNameTypedIsStillThereInTheSheetOpenedAgain
chemin: Partager, retour de la vidéo | test: T1806PartageAnnuleTest#theNameTypedIsStillThereBackFromTheVideo
chemin: Vidéo, nom tapé puis « Annuler » | test: T1806VideoAnnuleeTest#aVideoCancelledGivesTheSongItsNameBack
chemin: Vidéo, « Annuler » de la notification | test: T1806VideoAnnuleeTest#cancelledFromTheNotificationToo
chemin: Vidéo en échec, refaite puis annulée | test: T1806VideoAnnuleeTest#cancelledAtTheSecondTry
chemin: « Je prépare ton morceau… », retour | test: T1806PartageAnnuleTest#aShareCancelledIsSaid
chemin: Partager (page), petit écran, interrupteur du nom | test: T1806NomEntierTest#theSwitchIsWholeOnAShortPage
chemin: Partager (page), téléphone, interrupteur du nom | test: T1806NomEntierTest#theSwitchIsWholeOnAPhonesPage
chemin: Partager (feuille), interrupteur du nom | test: T1806NomEntierTest#theSwitchIsWholeInTheSheet
chemin: Partager, interrupteur touché | test: T1806NomEntierTest#theSwitchStaysWholeOnceTouched
chemin: Mix, carte d'export, après un WAV | test: T1806VolumeApresEnvoiTest#theVolumeChoiceIsInSightOnceTheFileIsMade
chemin: Mix, carte d'export, petit écran | test: T1806VolumeApresEnvoiTest#theVolumeChoiceIsInSightBetweenTheBars
chemin: Mix, carte d'export, réglages avancés ouverts | test: T1806VolumeApresEnvoiTest#theVolumeChoiceIsInSightWithAdvancedOpen
chemin: Partager, après un envoi | test: T1806VolumeApresEnvoiTest#theShareSheetKeepsItsVolumeAfterAShare
chemin: Mix, « Tout remettre à la normale », morceau fait à la main | test: T1806MixTest#theOutputGoesBackToItsStartWithTheVolumes
chemin: Mix, « Tout remettre à la normale », morceau de l'assistant | test: T1806MixTest#theAssistantsOutputGoesBackToTheAssistants
chemin: Effets d'une piste, une ambiance sur une autre | test: T1806MixTest#anAmbienceOverAnotherSaysItsCurveGoes
chemin: Effets d'une piste, une ambiance sur mes effets | test: T1806MixTest#theQuestionOverMyEffectsNamesTheCurve
chemin: Effets d'une piste, message après l'ambiance | test: T1806MixTest#theCurveGoneIsSaidAndComesBack
chemin: Enregistrer un réglage sur une boucle de 8 mesures | test: T1806MixTest#aGestureOverEightBarsMakesACurveOfEightBars
chemin: Enregistrer un réglage pendant le morceau | test: T1806MixTest#aGestureInTheSongTakesTheLengthOfThePartHeard
chemin: Mode Simple, exporter un morceau vide | test: T1806MixTest#anEmptySongSendsToAnAreaTheModeSimpleHas
chemin: Exporter une seule partie, niveau du direct | test: T1806NiveauPartieTest#exportingOnePartLeavesTheSongsLiveLevelAlone
corrige: V2-041 | gravité: moyen
corrige: V2-129 | gravité: moyen
corrige: V2-044 | gravité: moyen
corrige: V2-040 | gravité: moyen
corrige: V2-087 | gravité: moyen
corrige: V2-010 | gravité: moyen
corrige: V2-030 | gravité: moyen
corrige: V2-116 | gravité: moyen
corrige: V1-246 | gravité: moyen
corrige: C18-rythme-83 | gravité: moyen
