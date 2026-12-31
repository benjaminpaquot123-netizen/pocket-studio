# P-40 : rapport (vingt petits défauts)

Branche `eq/p-40`, base `0730aae95e`, relais de `eq/p-39` (`ea1a59f3ea`) fusionné par `126702f959`. Dernier code de ce lot dans l'appli : `b4475f9fef`.
État : dix-huit points tentés, dont S-15-1 en partie ; deux « déjà fait ».

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| S-40-1 | Je signale un bug : aucun nom de morceau, même en partie, ne reste dans le rapport public, et la cause du plantage y est encore. | tenté |
| S-restesb-1 | Le rapport de plantage ne montre jamais le nom d'un de mes dossiers, même avec une parenthèse, une virgule ou des guillemets. | tenté |
| S-35-1 | Je transcris un son puis je change de partie ou de morceau : les notes vont là où j'ai lancé la demande. | tenté (une limite, dite plus bas) |
| S-40-2 | Un appel arrive : la musique s'arrête tout de suite. | tenté |
| S-07-4 | Je touche Pad Live à la bienvenue : je vois que ça travaille, une autre carte ne lance pas une seconde création, et si l'ouverture rate les cartes répondent encore. | tenté |
| S-15-1 | J'oublie un coup dans un défi qui répète le même son : le défi me montre le coup qui manque vraiment. | en partie (premier coup de « Boum boum ») |
| S-44-4 | Texte à 200 % : les noms du rail ont tous la même taille. | tenté |
| S-n2-1 | Une partie plus courte qui joue la batterie d'une autre : la description dit la boucle qu'on entend vraiment. | tenté |
| S-barres-5 | Rien à l'écran : les textes de licences que plus rien n'affiche sont retirés. | tenté |
| S-t17mots-5 | Son de test : TalkBack dit la fréquence et la mémoire tampon dans ma langue. | tenté |
| S-89-1 | Je ferme et rouvre l'appli : le son choisi sur ma première piste et mes réglages de la 303 comptent toujours comme mes choix. | tenté (synthé et Plaits : en partie) |
| S-89-2 | J'ai réglé la 808 ou le sample de ma première piste : « Ma mélodie » prend ce son. | tenté (une limite, dite plus bas) |
| S-89-5 | Je tourne deux fois un bouton de la 303 puis j'annule une fois : l'appli demande encore avant de remplacer mon réglage. | tenté |
| S-40-4 | Je rouvre la fiche d'un plantage par « Signaler un bug », ou je la ferme : le plantage n'est pas oublié. | tenté (une limite, dite plus bas) |
| S-60-3 | J'ai un kick nommé « Kick 808 », ou un clap, une « Grosse caisse » ou un « BD 01 » posé sur la piste « Kick 2 » en trap, drill, phonk, jersey ou reggaeton : le Guide ne le prend jamais pour la basse. | tenté |
| S-73-3 | J'accepte le « coupe-bas » du Guide ou « Ramener » : mes boutons MIDI commandent toujours le même effet. | tenté ; la part « coupe-bas » était déjà faite (`C18t55GuideTest#aLowCutKeepsTheLearnedKnobsOnTheirEffects`) |
| N-padlive-couche-1 | Un nom à trait d'union (« Acid-303-Loop ») n'est jamais coupé au milieu d'un mot, sur aucun écran. | tenté |
| N-t1804-1 | À huit pistes, ma prise va dans une piste « Mélodie » coupée au Mix : je l'entends, et ses notes ne suivent pas les accords, comme sur une piste neuve. | tenté |
| S-33-7 | Dans toute fenêtre, je touche n'importe où sur un grand bouton : il agit et la fenêtre ne se ferme pas à côté. | déjà fait (`P40WindowButtonsTest`, vert d'emblée) |
| S-86-10 | La note de décision sur la fin des sons gelés dit ce que l'appli fait vraiment. | déjà fait (`docs/decisions/p-33.md`, S-86-8 ; preuve par lecture de `AudioTracks.cpp`) |

## Rouge puis vert
```
156e0d3ba8 rouge: no part of a song's or a folder's name leaves the phone (P40NamesTest)
5fdf6f55dc vert: no part of a song's or a folder's name leaves the phone (P40NamesTest)
b88a5b7f9a rouge: a part on another's drums is described by the loop it plays (P40ModelTest)
924beb53c5 vert: a part on another's drums is described by the loop it plays (P40ModelTest)
8e77685080 rouge: a drum on the second kick's pad is never the bass (P40ModelTest)
793303c917 vert: a drum on the second kick's pad is never the bass (P40ModelTest)
77f9f27b88 rouge: a learned knob never moves another effect after a chain copied or brought back (P40ModelTest)
f581941c23 vert: a learned knob never moves another effect after a chain copied or brought back (P40ModelTest)
bc1503d985 rouge: the hit forgotten is the one shown whatever the hand (P40ModelTest)
dc189efea1 vert: the hit forgotten is the one shown whatever the hand (P40ModelTest)
fdef487558 rouge: the notes heard go in the part and the song they were asked for in (P40TranscribeTest)
c5cb6c77a2 vert: the notes heard go in the part and the song they were asked for in (P40TranscribeTest)
465fff01f6 rouge: a call stops the song at once, even one that started before ▶ (P40CallTest)
bc45053f5d rouge: the bug report opened again still holds the crash (P40CrashKeptTest)
b78b9f6fe0 rouge: two turns of a 303 knob are two tunings, one undo still asks (P40AcidUndoTest)
26cb7fb648 rouge: the sounds chosen and tuned on the first track still count after a restart (P40FirstTrackSoundTest)
7ce03ae80e rouge: with eight tracks my melody is heard and follows no chords (P40MelodyEightTracksTest)
0db769b34a rouge: a name with hyphens is never cut inside a word (P40HyphenTest)
75e02c8168 rouge: Pad Live and the challenges show they work, one song at a time (P40WelcomeTest)
5cd20b9696 rouge: the names of the side rail have one size (P40RailSameSizeTest)
545397fd21 rouge: the test sound's words in the app's language, no licence text for no screen (P40StudioWordsTest)
ebe11d8c3d vert: a call stops the song at once, even one that started before ▶ (P40CallTest)
60d499c8fc vert: the bug report opened again still holds the crash (P40CrashKeptTest)
3c36395b49 vert: the sounds chosen and tuned on the first track still count after a restart (P40FirstTrackSoundTest)
c7389deded vert: a name with hyphens is never cut inside a word (P40HyphenTest)
86072b1dd8 vert: Pad Live and the challenges show they work, one song at a time (P40WelcomeTest)
27db865c56 vert: the names of the side rail have one size (P40RailSameSizeTest)
7d01df7df3 vert: the test sound's words in the app's language, no licence text for no screen (P40StudioWordsTest)
06c82d9416 vert: two turns of a 303 knob are two tunings, one undo still asks (P40AcidUndoTest)
46f906d420 vert: with eight tracks my melody is heard and follows no chords (P40MelodyEightTracksTest)
51b3dad025 test: every big button of a window acts wherever it is touched, already so (P40WindowButtonsTest)
115a64e375 test: the test sound's slider says a frequency, the stream still says its rate (F60bTextsTest)
f5b011e7de Welcome: say the song opens, not the project (Tour11NoTechWordTest)
d6d45dfa89 rouge: the cause of a damaged file or library stays in the report (P40NamesTest)
9ee477c2a9 vert: the cause of a damaged file or library stays in the report (P40NamesTest)
c1f3fdb828 P-40: report and decisions
98037696a9 rouge: a cause's words inside a sound's name let nothing through (P40NamesTest)
b4475f9fef vert: a cause's words inside a sound's name let nothing through (P40NamesTest)
6cb8e105d4 P-40: report after the fresh review
126702f959 Merge eq/p-39 into eq/p-40 (relay)
```
- Le code de S-89-5 et de N-t1804-1 est entré dans `3c36395b49`, avec S-89-1 et S-89-2 (mêmes fichiers). Leurs deux commits « vert: » n'ajoutent qu'un témoin chacun : les tests rouges étaient déjà verts depuis `3c36395b49`.
- Témoins verts d'emblée : les méthodes `control…` des classes `P40*Test`, et tout `P40WindowButtonsTest`.

## Anciens tests changés
- `JournalLogicTest`, la ligne longue : « kick.wav; xxxx… » devient `"kick.wav" + ": ENOENT".repeat(250)`. Remplacé par S-restesb-1 : « Le rapport de plantage ne montre jamais le nom d'un de mes dossiers, même avec une parenthèse, une virgule ou des guillemets. » Ce qui suit un nom sans être une cause connue se cache maintenant.
- `C18t40ReportTest#anOrdinaryReportDoesNotCarryTheCrashOfAReportClosed` devient `#aReportOpenedAgainKeepsTheCrashUntilItIsTakenOut`. Remplacé par S-40-4 : « Je rouvre la fiche d'un plantage par « Signaler un bug », ou je la ferme : le plantage n'est pas oublié. »
- `F60bTextsTest#theExportAndStudioRatesHaveTheirOwnJapaneseKeys` : il interdisait `tr("Fréquence")` dans tout `StudioScreen.kt` ; il ne l'interdit plus que sur la ligne du flux, et exige « Fréquence du flux ». Remplacé par S-t17mots-5 : « Son de test : TalkBack dit la fréquence et la mémoire tampon dans ma langue. » Le curseur règle bien une fréquence de son (周波数 en japonais).

## Points laissés, avec la ligne voulue
- S-15-1, « Boum boum » sans son premier coup : le jeu est exactement le même que sans son dernier (`P40ModelTest#controlBoumBoumWithoutItsFirstHitIsPlayedLikeWithoutItsLast`) ; le défi montre le dernier. Ligne voulue : `Challenge.kt` date l'essai par rapport à l'exemple ou à un décompte, et passe ce temps à `PadChallenge.score`. Ailleurs, essais tirés au sort : à ±25 ms et ±4 % de tempo, 0 erreur sur 11 880 (49 avant) ; à ±40 ms, environ 0,2 %.
- S-35-1 : si ce morceau est encore le morceau courant à la fin de l'écoute (écran quitté sans ouvrir un autre morceau, ou morceau rouvert avant la fin), rien ne s'écrit et l'appli demande de relancer (pas de test sur la sortie sans autre morceau). Une partie à la fois modifiée et déplacée pendant l'écoute n'est pas retrouvée : « Cette brique n'existe plus. » Ligne voulue : un relais dans `RhythmViewModel.kt` qui reprenne le résultat à l'ouverture du morceau.
- S-89-1, un synthé ou un Plaits réglé à la main (sans choisir un autre son) reste en mémoire seule. Lignes voulues : `soundChosenOn(id)` après `tunedSynth.tuned(...)` (`RvmSynthSound.kt:14`) et après `tunedPlaits.tuned(...)` (`RvmPlaits.kt:42` et `56`).
- S-89-1, un morceau dupliqué n'emporte pas ces choix (nouveau numéro).
- S-89-2, un sample posé par l'assistant dont on n'a changé que le gain ou la note d'origine n'est pas reconnu comme réglé. Ligne voulue : `soundChosenOn(track)` après `editTrack` dans `editSampledBody` (`RvmSampled.kt:178`).
- S-89-5, voisin : `HashMap.tuned(id, sound, knob)` (`RhythmViewModel.kt:847`) confond encore deux gestes pour le synthé et Plaits. Ligne voulue : la même étape d'annulation que `AcidTuned.add`.
- S-40-4 : l'appli tuée par le téléphone entre la fermeture de la fiche et l'envoi oublie le plantage, car `AppRoot.kt` l'efface dès « Envoyer » sur le bandeau. Ligne voulue : ne l'effacer qu'une fois le rapport parti.
- S-73-3 : un bouton appris oublié à la copie d'une chaîne revient par « Annuler », pas par « Ramener ».
- S-40-1 : un nom qui contient lui-même un nom d'erreur Java suivi de « : » (« Zoulou: IOException: Marabout.wav ») laisse sortir sa fin, comme un nom qui contient « dlopen failed: library » (ou suivi d'une autre forme connue) ; entre « », un nom qui contient « /sdcard/… » ou « son absent : » laisse voir son début (la base en cachait au moins une partie). Des noms invraisemblables, fabriqués pour piéger : 288 essais sur la tête laissent sortir un bout de nom, 2 927 sur la base. Une cause hors de la liste connue de `LogTail.kt` est cachée avec le nom (« timeout » après un chemin) ; sur les lignes « Son illisible », « Aperçu illisible », « Son de pack illisible » et « Téléchargement de », un message inconnu qui contient « : » perd son début (« HTTP 404 : Not Found » devient « Not Found »). Une ligne irréaliste de 16 000 caractères (« : 3 s » répété) prend jusqu'à 6,5 s à nettoyer, 24 ms sur la base.
- Les préférences `hand_made_sounds` d'un morceau supprimé ne sont pas nettoyées : sans effet visible.
- S-40-2 : un appel par une appli (mode communication) dépend de la priorité audio que cette appli demande, comme avant.
- S-86-10 : `docs/decisions/c18t-86.md` est hors liste. Ligne voulue, à la fin de sa ligne 7 : « Remplacé le 2026-12-29 par S-86-8, `docs/decisions/p-33.md`. » Aussi : `AudioTracks.h:115`, `kTailDeclicks` ne sert plus (déjà dit par P-33).

## Vérifications
- `*P40*` : 47 tests dans l'appli à ce moment-là (74 sur la tête fusionnée), puis `P40WindowButtonsTest`, `P40AcidUndoTest` et `P40MelodyEightTracksTest` rejoués : 0 rouge. Anciens tests des fichiers touchés : 249 tests, 0 rouge ; captures (`ScreenshotTest`, `LicensesScreenshotTest`, `ShellFixesTest`, `RepBarresLicensesTest`) : 0 rouge.
- `:project-model:test` entier : 2606 tests, 1 rouge (`F60bTextsTest`, à cause de ce lot : ancien test resserré, plus haut, puis vert), 1 saut d'avant ce lot (`VoiceNotesFileCheck.voiceNotesOfAGivenVoice`). Rejoué entier après la fusion : 0 rouge (plus bas).
- `scripts/bench/garde-transverse.sh`, premier passage : 1 rouge, à cause de ce lot (`Tour11NoTechWordTest` : la bienvenue disait « Ouverture du projet… »). Le texte dit maintenant « Ouverture du morceau… », en 14 langues. Second passage entier : 48 classes, 757 tests, 0 rouge. Pas rejouée tout de suite après la relecture, dont les corrections (`9ee477c2a9`, `b4475f9fef`) ne touchent que `LogTail.kt` et son test : les 112 tests des rapports et du journal l'ont été, 0 rouge. Troisième passage entier, sur la tête fusionnée (`7a98641d9f`) : 48 classes, 757 tests, 0 rouge.
- Après la fusion de `eq/p-39` : `F60bTextsTest`, `P40*` et `P39*` du modèle, 20 tests ; `P40*` et `P39*` de l'appli, 93 tests ; 0 rouge. `:project-model:test` en entier sur la tête fusionnée : 2609 tests, 0 rouge, le même saut.
- `scripts/bench/selftest.sh` entier sur `7a98641d9f` : 401 verts, 0 rouge, 0 en quarantaine, 168 sautés.
- Captures regardées, jamais commitées : la bienvenue pendant l'ouverture de Pad Live (400 × 890) ; le rail en français à 290 dp (texte 100 et 200 %) et 760 dp (200 %).
- Pas essayé sur un téléphone : ni un vrai appel, ni TalkBack. Traductions des trois textes neufs non relues par des locuteurs.

tests: *P40*
fichiers: app/src/main/java/com/pocketstudio/app/onboarding/Welcome.kt, app/src/main/java/com/pocketstudio/app/playback/PlaybackService.kt, app/src/main/java/com/pocketstudio/app/report/BugReportViewModel.kt, app/src/main/java/com/pocketstudio/app/report/LogTail.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmAcidSetting.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmMelodyTrack.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmTranscribe.kt, app/src/main/java/com/pocketstudio/app/studio/StudioScreen.kt, app/src/main/java/com/pocketstudio/app/ui/Spaces.kt, app/src/main/res/values-en/strings.xml, app/src/main/res/values-nl/strings.xml, app/src/main/res/values/strings.xml, app/src/test/java/com/pocketstudio/app/C18t40ReportTest.kt, app/src/test/java/com/pocketstudio/app/P40CallTest.kt, app/src/test/java/com/pocketstudio/app/P40CrashKeptTest.kt, app/src/test/java/com/pocketstudio/app/onboarding/P40WelcomeTest.kt, app/src/test/java/com/pocketstudio/app/remix/P40TranscribeTest.kt, app/src/test/java/com/pocketstudio/app/report/JournalLogicTest.kt, app/src/test/java/com/pocketstudio/app/report/P40NamesTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P40AcidUndoTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P40FirstTrackSoundTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P40MelodyEightTracksTest.kt, app/src/test/java/com/pocketstudio/app/studio/P40StudioWordsTest.kt, app/src/test/java/com/pocketstudio/app/ui/P40HyphenTest.kt, app/src/test/java/com/pocketstudio/app/ui/P40RailSameSizeTest.kt, app/src/test/java/com/pocketstudio/app/ui/P40WindowButtonsTest.kt, docs/audits/ultra/p-40-rapport.md, docs/audits/ultra/p-40-relecture.md, docs/decisions/p-40.md, project-model/src/main/kotlin/com/pocketstudio/model/PadChallenge.kt, project-model/src/main/kotlin/com/pocketstudio/model/WhatActs.kt, project-model/src/main/kotlin/com/pocketstudio/model/guide/GuideActions.kt, project-model/src/main/kotlin/com/pocketstudio/model/guide/GuideTracks.kt, project-model/src/main/resources/i18n/ar/p_40.json, project-model/src/main/resources/i18n/de/p_40.json, project-model/src/main/resources/i18n/en/p_40.json, project-model/src/main/resources/i18n/es/p_40.json, project-model/src/main/resources/i18n/hi/p_40.json, project-model/src/main/resources/i18n/id/p_40.json, project-model/src/main/resources/i18n/it/p_40.json, project-model/src/main/resources/i18n/ja/p_40.json, project-model/src/main/resources/i18n/ko/p_40.json, project-model/src/main/resources/i18n/nl/p_40.json, project-model/src/main/resources/i18n/pl/p_40.json, project-model/src/main/resources/i18n/pt-BR/p_40.json, project-model/src/main/resources/i18n/tr/p_40.json, project-model/src/main/resources/i18n/zh-CN/p_40.json, project-model/src/test/kotlin/com/pocketstudio/model/P40ModelTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/i18n/F60bTextsTest.kt, ui-components/src/main/java/com/pocketstudio/ui/FitText.kt

chemin: bienvenue | test: P40WelcomeTest#padLiveShowsItWorksAndNoOtherCardStartsASecondSong
chemin: bienvenue, défis | test: P40WelcomeTest#challengesShowTheyWorkAndNoOtherCardStartsASecondSong
chemin: rail | test: P40RailSameSizeTest#allNamesHaveOneSizeOnAPhoneLyingDown
chemin: son de test | test: P40StudioWordsTest#theFrequencyAndTheBufferAreInTheAppsLanguage
chemin: rapport de bug public | test: P40NamesTest#noPartOfASongsNameReachesThePublicIssue
chemin: rapport de plantage | test: P40NamesTest#noFolderNameIsLeftInTheCrashReport
chemin: fenêtres | test: P40WindowButtonsTest#aBigButtonAndTheOther
chemin: lecture, appel | test: P40CallTest#aCallInProgressStopsTheSongAtOnce
chemin: Live, prise pendant un appel | test: P40CallTest#aLiveTakeStartedDuringACallStopsToo
chemin: Signaler un bug | test: P40CrashKeptTest#closedThenOpenedFromTheMenuTheCrashIsStillThere
chemin: transcription, autre partie | test: P40TranscribeTest#theNotesGoInThePartTheyWereAskedFor
chemin: transcription, autre morceau | test: P40TranscribeTest#theNotesGoInTheSongTheyWereAskedForIn
chemin: 303 | test: P40AcidUndoTest#twoTurnsOfAKnobThenOneUndoStillAsks
chemin: première piste, appli rouverte | test: P40FirstTrackSoundTest#theSoundChosenOnMyFirstTrackIsStillMyChoiceOnceTheAppIsReopened
chemin: Ma mélodie, 808 | test: P40FirstTrackSoundTest#my808SettingsOnTheFirstTrackGoToMyMelody
chemin: Ma mélodie, huit pistes | test: P40MelodyEightTracksTest#myTakeIsHeardAndDoesNotFollowTheChords
chemin: noms à trait d'union | test: P40HyphenTest#aNameWithHyphensIsNeverCutInAWordWhenASizeFits

corrige: S-40-1 | gravité: moyen
corrige: S-restesb-1 | gravité: moyen
corrige: S-35-1 | gravité: moyen
corrige: S-40-2 | gravité: moyen
corrige: S-07-4 | gravité: moyen
corrige: S-15-1 | gravité: moyen
corrige: S-44-4 | gravité: moyen
corrige: S-n2-1 | gravité: moyen
corrige: S-barres-5 | gravité: moyen
corrige: S-t17mots-5 | gravité: moyen
corrige: S-89-1 | gravité: moyen
corrige: S-89-2 | gravité: moyen
corrige: S-89-5 | gravité: moyen
corrige: S-40-4 | gravité: moyen
corrige: S-60-3 | gravité: moyen
corrige: S-73-3 | gravité: moyen
corrige: N-padlive-couche-1 | gravité: moyen
corrige: N-t1804-1 | gravité: moyen
