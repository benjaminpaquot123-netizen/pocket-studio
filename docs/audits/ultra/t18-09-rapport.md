# T18-09 : rapport (Morceau, ligne du temps et lecture)

Branche `eq/t18-09`, base `27ec485619` (tête finie de T18-08), fusion de `a51409a32b` faite en premier (`2140d313b7`). Dernier code : `4a1794f911`.
État : dix points tentés, un tenté en partie (V2-153, Guide ouvert). Aucun bloqué, aucun non pris.

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| V2-014 | Le morceau est vide, je copie B : le morceau joue A, B et C. | tenté |
| V2-086 | Le morceau est vide, je touche ▶ « Morceau » : un message dit que c'est la partie ouverte qui joue. | tenté |
| V2-105 | Une partie tourne et le morceau est vide : je touche « le morceau », la boucle continue et un message me dit d'y poser une partie. | tenté (voir « Points laissés », 1) |
| V2-032 | J'ouvre une partie pendant la lecture : elle reste ouverte jusqu'à ce que j'en choisisse une autre. | tenté |
| V2-077 | Je change un accord du refrain : l'appli nomme les parties qui gardent leurs anciens accords. | tenté |
| V2-078 | J'entends bien la partie dont je change les accords. | tenté |
| V2-106 | Je touche « Nouvelle partie vide » : un message me dit comment l'ajouter au morceau. | tenté |
| V2-031 | J'allume la boucle : une phrase dit comment choisir au doigt les mesures à faire tourner. | tenté |
| V2-147 | Je glisse un bloc de la ligne du temps : une phrase me dit où le déplacer. | tenté |
| V2-153 | J'ouvre la ligne du temps avec le Guide : je vois au moins trois pistes sans bouton posé dessus. | en partie (voir « Points laissés », 2) |
| Reste de C18T-54 | Une « Montée avant » refusée laisse la feuille sur sa partie. | tenté |

## Points laissés (fichiers hors de ma liste)
1. **V2-105**, `ui/AppRoot.kt:6386` (`namedPlays`). Morceau vide et partie lancée par « ▶ cette partie » : « le morceau » montre aussi ■, alors que le toucher n'arrête plus rien (il dit d'ajouter des parties). Voulu : `song = playing && (takeOn || (hasSong && !loopPart) || <lancé par « le morceau »>)`.
2. **V2-153**, `ui/AppRoot.kt:6396` (`guidePanelHeightDp`). Téléphone 392 × 852, Guide ouvert : son panneau prend 428 dp et la grille n'en garde que 54, une seule piste. Aucun bouton n'est posé dessus, et Guide replié on en voit trois. Trois pistes Guide ouvert demandent un panneau plus bas sur la ligne du temps.
3. **Reste de C18T-54**, `session/PartSheet.kt:461`. La feuille reste sur sa partie, mais la raison du refus ne s'écrit pas dans la feuille. Voulu : `partIntentRefused?.let { saidAt = ui.index to it }`.
4. **Le même saut** dans la liste des parties, `session/SessionScreen.kt:1150` (`else if (next != i) moved(next)`) : à garder de la même façon.

## Rouge puis vert
```
fde8749c29 rouge: song and timeline say what they do, empty song, chords, zoom off the tracks (T18-09)
b5fa397106 vert: song and timeline say what they do, empty song, chords, zoom off the tracks (T18-09)
ad3aeaf6f3 rouge: an opened part still loops when touched, a voice's part joins the song, the zoom off three tracks (T18-09)
7bece9f238 vert: an opened part still loops when touched, a voice's part joins the song, the zoom off three tracks (T18-09)
7fd48356e7 rouge: the opened part loops after a new one, the song keeps its place, a chord repeats nothing, curves and tall tracks clear of the zoom (T18-09)
4a1794f911 vert: the opened part loops after a new one, the song keeps its place, a chord repeats nothing, curves and tall tracks clear of the zoom (T18-09)
```
- Les onze points sont dans un seul couple : ils se partagent `RvmSongParts.kt` et `TimelineScreen.kt`.
- Le deuxième couple répond à la première relecture (3 moyens, 3 mineurs), le troisième à la deuxième (4 moyens). La troisième relecture n'a que trois mineurs, écrits ci-dessous.
- `aCurveOpenOnALongerListKeepsThreeTracksFree`, ajouté avec le troisième rouge, était vert d'emblée : c'est un contrôle.

## À savoir
- V2-014 : une partie qui n'a qu'une voix ou une boucle enregistrée compte comme écrite. Un seul « Annuler ».
- V2-032 : ouvrir une partie coupe « Suivre le morceau à l'écran » jusqu'à l'arrêt. Toucher une case allume toujours « ⟳ Partie » (`DECISIONS.md:421`), sauf dans une partie neuve (DIALOG-35). Une prise de notes finie pendant le morceau coupe aussi le suivi jusqu'à l'arrêt.
- V2-032, réparé en passant : une partie insérée avant celle qui joue, « Suivre » coupé, décalait d'un cran la place du morceau. Déjà là avant le lot.
- V2-147 : sur un long morceau, glisser fait défiler ; la phrase n'y vient qu'une fois par lancement.
- V2-153 : pendant les 8 secondes d'une phrase au-dessus de la grille, sur une page juste assez haute, le zoom peut mordre sur la troisième piste.
- V2-153 : piste « chanson » repliée et courbes ouvertes, sur une page juste assez haute, le zoom peut rester au-dessus de la troisième piste ; elle se dégage en faisant défiler.
- V2-078 : essayer un accord d'une autre partie puis, avant la barre, un accord de celle qu'on entend la rejoue une fois de plus. Et si l'on met soi-même en file la partie qu'un accord vient d'appeler, un autre essai peut la remplacer.
- Anciens tests changés : deux attentes de `T1808AddPartTest`, remplacées par la phrase de V2-014. `[3, 3]` devient `[3, 1, 1, 3]` et `[20, 20]` devient `[20, 1, 1, 20]` : les autres parties écrites entrent aussi dans le morceau.
- `scripts/ci/shards.py` : le siège `T1809GuideTimelineTest` ajouté à KNOWN_SKIPS, daté (procuration de Benjamin du 2026-12-15).
- Textes : `t18_09.json`, 14 langues, traductions non relues par des locuteurs.
- Gravité : le pré-vol n'accepte pas « gêne », les lignes « corrige: » disent « moyen », comme T18-08.
- Captures regardées en entier, non commitées : accords, boucle, glissé et grille courte après le premier vert ; Guide replié et ouvert, courbe ouverte et « Pistes hautes » sur le code final. Sur une page très courte (420 dp), « Pistes hautes » ne montre que deux pistes, sans bouton posé dessus. Pas essayé sur un téléphone.

## Vérifications
- Sur `4a1794f911` (code final) : `*T1809*`, `*T1808*` et les anciens tests des parties, du morceau, des accords et de la ligne du temps, 346 joués, 0 rouge ; `:project-model:test` entier vert (2465) ; garde transverse verte (48 classes, 757 tests) ; self-test vert (401 verts, 0 rouge, 0 en quarantaine, 168 sautés).
- Relectures : trois passes, dans `t18-09-relecture.md`.
- Les rouges hérités nommés par le chef n'ont pas été cherchés ni réparés.

## Tests
tests: *T1809*, *T1808AddPart*
fichiers: app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmChordTrial.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPlayedPart.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmScenes.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmSongParts.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmWholeSong.kt, app/src/main/java/com/pocketstudio/app/session/SongChords.kt, app/src/main/java/com/pocketstudio/app/session/TimelineScreen.kt, app/src/test/java/com/pocketstudio/app/rhythm/T1808AddPartTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/T1809MorceauVideTest.kt, app/src/test/java/com/pocketstudio/app/session/T1809GuideTimelineTest.kt, app/src/test/java/com/pocketstudio/app/session/T1809LigneDuTempsTest.kt, project-model/src/main/resources/i18n/ar/t18_09.json, project-model/src/main/resources/i18n/de/t18_09.json, project-model/src/main/resources/i18n/en/t18_09.json, project-model/src/main/resources/i18n/es/t18_09.json, project-model/src/main/resources/i18n/hi/t18_09.json, project-model/src/main/resources/i18n/id/t18_09.json, project-model/src/main/resources/i18n/it/t18_09.json, project-model/src/main/resources/i18n/ja/t18_09.json, project-model/src/main/resources/i18n/ko/t18_09.json, project-model/src/main/resources/i18n/nl/t18_09.json, project-model/src/main/resources/i18n/pl/t18_09.json, project-model/src/main/resources/i18n/pt-BR/t18_09.json, project-model/src/main/resources/i18n/tr/t18_09.json, project-model/src/main/resources/i18n/zh-CN/t18_09.json, scripts/ci/shards.py
chemin: Morceau vide, « Nouvelle partie » en copie | test: T1809MorceauVideTest#copyingAPartOfAnEmptySongKeepsEveryPartWritten
chemin: Morceau vide, une partie n'a qu'une voix, « Nouvelle partie » en copie | test: T1809MorceauVideTest#aPartWithOnlyAVoiceComesIntoTheSongToo
chemin: Morceau vide à l'arrêt, ▶ « le morceau » | test: T1809MorceauVideTest#theSongButtonOnAnEmptySongSaysThePartPlays
chemin: Morceau vide, une partie tourne, « le morceau » | test: T1809MorceauVideTest#theSongButtonLeavesThePartLoopingOnAnEmptySong
chemin: Morceau vide, « le morceau » touché deux fois | test: T1809MorceauVideTest#control_theSongButtonStopsWhatItStarted
chemin: Morceau en lecture, « Ouvrir dans… » | test: T1809MorceauVideTest#aPartOpenedWhileTheSongPlaysStaysOpen
chemin: Morceau en lecture, partie ouverte, toucher une case | test: T1809MorceauVideTest#aHitInThePartOpenedLoopsIt
chemin: Morceau en lecture, partie neuve puis une autre ouverte, toucher une case | test: T1809MorceauVideTest#aPartOpenedAfterANewOneLoopsWhenTouched
chemin: Morceau en lecture, partie ouverte, partie vide insérée avant | test: T1809MorceauVideTest#aPartPutBeforeTheOnePlayingKeepsItsPlace
chemin: « Nouvelle partie vide » | test: T1809MorceauVideTest#aNewEmptyPartSaysHowToAddItToTheSong
chemin: Morceau en lecture, changer un accord d'une autre partie | test: T1809MorceauVideTest#theSongPlaysThePartWhoseChordsChange
chemin: À l'arrêt, changer un accord | test: T1809MorceauVideTest#stoppedTheSongStartsOnThePartWhoseChordsChange
chemin: Morceau en lecture, deux accords de suite | test: T1809MorceauVideTest#twoChordsInARowStillBringTheirPart
chemin: Accord d'une autre partie, puis de celle qu'on entend | test: T1809MorceauVideTest#backToThePartHeardBeforeTheBarLineKeepsIt
chemin: Morceau en lecture, accord de la partie qu'on entend | test: T1809MorceauVideTest#aChordOfThePartHeardLeavesTheSongGoOn
chemin: « ⟳ Partie », changer un accord d'une autre partie | test: T1809MorceauVideTest#aLoopingPartGivesWayToThePartWhoseChordsChange
chemin: Accords, parties qui gardent les leurs | test: T1809LigneDuTempsTest#aChordChangedNamesThePartsThatKeepTheirs
chemin: Ligne du temps, boucle allumée | test: T1809LigneDuTempsTest#theLoopTurnedOnSaysHowToChooseItsBars
chemin: Ligne du temps, appui long puis glisser | test: T1809LigneDuTempsTest#aBlockHeldThenSlidSaysWhereToMoveIt
chemin: Ligne du temps, glisser un bloc, morceau court | test: T1809LigneDuTempsTest#aBlockSlidWithNothingToScrollSaysWhereToMoveIt
chemin: Ligne du temps, glisser un bloc, long morceau, première fois | test: T1809LigneDuTempsTest#theFirstSlideOfALongSongSaysItToo
chemin: Ligne du temps, long morceau, glisser ensuite | test: T1809LigneDuTempsTest#control_slidingALongSongOnlyScrolls
chemin: Ligne du temps, grille courte | test: T1809LigneDuTempsTest#aShortTimelineKeepsThreeTracksFreeOfButtons
chemin: Ligne du temps, trois pistes | test: T1809LigneDuTempsTest#threeTracksStayAboveTheZoom
chemin: Ligne du temps, trois pistes et une courbe | test: T1809LigneDuTempsTest#aCurveOpenKeepsThreeTracksFree
chemin: Ligne du temps, cinq pistes et une courbe | test: T1809LigneDuTempsTest#aCurveOpenOnALongerListKeepsThreeTracksFree
chemin: Ligne du temps, « Pistes hautes », trois pistes | test: T1809LigneDuTempsTest#tallTracksKeepThreeFree
chemin: Ligne du temps, « Pistes hautes », cinq pistes | test: T1809LigneDuTempsTest#tallTracksOnATallGridKeepThreeFree
chemin: Ligne du temps avec le Guide | test: T1809GuideTimelineTest#theGuidesLineLeavesThreeTracksFree
chemin: Ligne du temps, « Montée avant » refusée | test: T1809LigneDuTempsTest#aRefusedBuildUpKeepsTheSheetOnItsPart
chemin: Ligne du temps, « Montée avant » faite | test: T1809LigneDuTempsTest#control_aBuildUpMadeFollowsItsPart
corrige: V2-014 | gravité: moyen
corrige: V2-086 | gravité: moyen
corrige: V2-105 | gravité: moyen
corrige: V2-032 | gravité: moyen
corrige: V2-077 | gravité: moyen
corrige: V2-078 | gravité: moyen
corrige: V2-106 | gravité: moyen
corrige: V2-031 | gravité: moyen
corrige: V2-147 | gravité: moyen
