# C18T-57B : rapport (restes du grand fichier)

Branche `eq/c18t-57b`, partie de 1391ddccc. Fusionnées ici : `eq/c18t-54` (82767c22c), `eq/t18-06` (416929e21) et l'intégration. Fusionner l'intégration n'a apporté que des textes.
État : douze numéros tentés, un point « déjà fait », cinq numéros déjà faits par le lot 57A, quatre non pris (fichiers d'autres lots). « Tenté » : rien n'a été vu sur un téléphone.

## Phrases d'acceptation et état
| Point | Ce que l'utilisateur voit | État |
|---|---|---|
| V1-080 | Une voix enregistrée sur un pad du Live joue une fois. « En boucle » reste dans les réglages du pad. | tenté |
| V1-076 | « Annuler » après « Mélodie écrite » : la mélodie part et le message avec elle. | tenté |
| C18-live-99 | Le pad du Live joue le son du pad de batterie choisi : même hauteur, même sens, même volume. | tenté ; hauteur arrondie au demi-ton (« À savoir ») |
| C18-remix-17 | Le départ s'arrête à la dernière mesure de la chanson, le « + » s'éteint. | tenté |
| V1-037 | Dès que la chanson ne dépasse plus (coupée, déplacée, partie plus loin, morceau allongé, partie ajoutée dans la Structure, « Annuler ») : « La chanson dépasse » disparaît. | tenté |
| C18-live-119 (reste), AIL-38 | Quitter le Live arrête et garde la prise de ce qui est joué sur Pad Live. | tenté |
| `RvmHistoryPlayback.kt:78` | Une scène en attente revenue vide après « Annuler » n'est pas jouée vide. | déjà fait : `C18t57bEmptiedPartTest`, vert d'emblée |
| C18-remix-54 | Le message de calage part quand le tempo revient. | tenté |
| C18-remix-143 | La deuxième chanson se charge même si la première ne se lit pas. | tenté |
| C18-remix-177 | Un son généré qui finit pendant que l'appli est quittée ne joue pas tout seul. | tenté, sans rien demander à `AppRoot.kt` |
| V1-269 | Un son posé sur un pad du Live : un message dit sur quel pad il est. | tenté, sauf un son de batterie choisi dans le menu du pad (`AppRoot.kt`, « À savoir ») |
| V1-242 | « Au hasard » d'un synthé de la bibliothèque : le nom du son tiré s'affiche. | tenté |

## Déjà faits par le lot 57A (tests rejoués verts ici)
- V1-053 : `C18t57aCutAskedTest`. C18-morceau-28 et 29 : `C18t57aLivePadsMicTest`. C18-remix-132 : `C18t57aCutAfterHomeTest`. C18-live-119, côté `AppRoot.kt` : `C18t57aLeavePadLiveTest`.

## Non pris (hors de mes fichiers)
- **C18-remix-189**, `ui/AppRoot.kt:2082` : `val what = listOfNotNull(set.info.bpm.takeIf { it > 0 }?.let { "%.0f BPM".format(it) }, set.info.keyLabel.takeIf { choice.setKey })`.
- **V1-237** et **V1-138** : `redo()` ne dit rien, et `undo()` dit « Annulé : … » avec `undoneWhat`. Tout est au lot T18-07.
- **C18-notes-20** : `ui/AppRoot.kt:1881` appelle `rhythmVm.midiControl(...)` avant `knobsVm.control(...)`, donc un fader déjà pris par l'appli n'arrive jamais à l'apprentissage. À poser là : demander d'abord `knobsVm.learningControl.value != null`. L'autre endroit possible est `midi/AutoKnobsVm.kt` (400-402, 499).
- Même défaut que V1-242, sans numéro : `randomPlaitsBody` (`RvmPlaits.kt:89`) et `randomAcidBody` (`RvmAcid.kt:21`) ne nomment pas non plus le son tiré.
- Vu par le lot 57A, toujours là : un enregistrement lancé sur un pad pendant que le précédent se range est refusé sans un mot (`LivePadsFullScreen.kt`, vers 243).

## À savoir
- C18-live-99 : un pad du Live ne connaît que des demi-tons entiers. Un pad de batterie réglé entre deux demi-tons est arrondi au plus proche.
- V1-269 : Pad Live se dessine par-dessus le bandeau du message (`AppRoot.kt`, `DoneBar` puis `zIndex(3f)`). D'après le code, le message ne se voit donc pas quand le son est posé depuis Pad Live, où l'on vient de choisir le pad et où il change sous les yeux. Il se voit depuis Remix (« → Live ») et « Générer » (« Pad live »), où l'appli choisit le pad : ces deux chemins étaient muets, comme l'import d'un fichier du téléphone ; la relecture les a trouvés. L'atelier avait déjà son message. Pas vérifié à l'écran dans Pad Live.
- C18-live-99, limite d'avant ce lot : un pad du Live ne connaît ni début ni fin de son. Un pad de batterie rogné y joue donc le fichier entier. Son attaque et sa relâche n'y vont pas non plus. Il faudrait changer `LiveClip` et le moteur.
- Première boucle qui cale le tempo : deux bandeaux peuvent se montrer, chacun avec « Annuler » (`_tempoSet` et `_done`). Lu dans le code, pas vu à l'écran.
- V1-037 : si le tempo du morceau change après coup, un départ déjà réglé n'est pas revu ; seul le geste est borné à la dernière mesure.
- V1-269, reste muet : un son de batterie choisi dans le menu du pad (« fromDrumPad », `AppRoot.kt` 3633 et 3822). Le dire dans `liveFromDrumPad` doublerait la phrase de la fiche du pad de batterie : à dire dans les deux rappels de `AppRoot.kt`.
- V1-269 : deux fichiers importés en même temps : le second se pose sans message. Sur le même pad, le message garde alors le nom du premier (rare). Et si un autre son prend le pad libre pendant qu'une chanson se charge, le message nomme ce qui est sur ce pad, pas la piste.
- Un enregistrement au micro disait déjà « Ta prise est sur le pad 4. ».
- V1-269 : le son d'usine d'un pad de batterie envoyé au Live se dit deux fois, dans la feuille du pad (V1-090, déjà là) et dans le bandeau.
- C18-remix-177 : l'arrêt de l'écoute en cours quand on quitte l'appli n'a pas de test. Seul « un son fini pendant l'absence reste muet » est prouvé.
- AIL-38 n'a pas de définition dans les documents, seulement « 57B : AIL-38 » dans `RESTES-REPRISE.md:60`. Traité avec C18-live-119, comme la fiche le demande.
- La gravité de ces numéros n'est pas écrite dans les tableaux lus : « moyen » partout, comme le lot 57A.

## Rouge à traiter ailleurs
- `L22PadLiveTempoTest#theFirstLoopOnAPadSaysItsTempoInPadLiveAndTheBarMovesIt` : attend 120, reçoit 114. Vert sur 1391ddccc, rouge ici, et rouge aussi sans mon message V1-269. Cause lue dans le code, pas prouvée par un rejeu commit par commit : 42130b935 (lot 86, C18-rythme-314), venu avec les bases. Depuis, « Annuler » du bandeau laisse un tempo choisi après coup (`C18t86BandeauxTest#aTempoChosenSinceIsNotTakenAwayByTheBanner`), alors que ce vieux test demande l'inverse. À changer dans le vieux test, en citant C18-rythme-314.

## Vérifications
- `*C18t57b*` : 33 tests, 0 rouge.
- Anciens tests des fichiers touchés et `C18t57a*` : 264 tests, 1 rouge (celui ci-dessus), 1 sauté. `:project-model:test` en entier : 0 rouge.
- Après la réparation de la relecture : 69 classes qui touchent à ces chemins et celles du lot, 357 tests, 2 rouges connus d'avant (`L22PadLiveTempoTest`, et `C18t20LiveRetourTest#noAudioTrackLeftWhenThePadsAreWrittenIsSaid`), 3 sautés.
- Après la dernière réparation (import, message qui part) : les 30 classes qui appellent ces fonctions, 112 tests, 1 rouge (`L22PadLiveTempoTest`). Le grand parcours `RemixParcoursVraieAppliTest` (31 scénarios) a été lancé puis arrêté après 25 minutes, sans résultat : à la CI de le jouer.
- `scripts/bench/garde-transverse.sh` : vert, 48 classes, 757 tests.
- Les six `CaptureMatrix*` : 470 tests, 0 rouge.
- `scripts/bench/selftest.sh` : vert, 401 verts, 0 rouge, 168 sautés (les entrées de sièges).
- Écrans regardés en entier : Remix à la dernière mesure avec le bandeau du message, 360 dp, en français et en arabe. Le « + » est éteint, rien n'est coupé.
- Moteur : aucun fichier changé, `host-tests.sh` non lancé.

## Tests
tests: *C18t57b*
fichiers: app/src/main/java/com/pocketstudio/app/generate/GenerateViewModel.kt, app/src/main/java/com/pocketstudio/app/remix/RemixScreen.kt, app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPerformanceCard.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPlaceOnLivePad.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmRemixLoad.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmRemixPastEnd.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmRemixStart.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmStartLiveRecording.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmSynthPreset.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmTrackMaker.kt, app/src/test/java/com/pocketstudio/app/generate/C18t57bAwayTest.kt, app/src/test/java/com/pocketstudio/app/live/C18t57bDrumPadOnLivePadTest.kt, app/src/test/java/com/pocketstudio/app/padlive/C18t57bLeaveLiveTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t57bFittingMessageTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t57bRemixStartTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t57bSecondSongTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t57bStemToLiveSaidTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t57bEmptiedPartTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t57bPastEndTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t57bSaidTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t57bVoiceOnPadTest.kt, project-model/src/main/resources/i18n/
chemin: Live, pad vide, enregistrer une voix | test: C18t57bVoiceOnPadTest#aVoiceOnALivePadPlaysOnce
chemin: Live, pad, son posé depuis la bibliothèque ou le Remix | test: C18t57bSaidTest#aSoundPutOnALivePadSaysWhichPad
chemin: Remix, une piste, « → Live » | test: C18t57bStemToLiveSaidTest#aTrackOfTheSongSentToTheLiveSaysItsPad
chemin: « Générer », « Pad live » | test: C18t57bSaidTest#aMadeSoundSentToTheLiveSaysItsPad
chemin: Remix, « La chanson dépasse », départ avancé | test: C18t57bPastEndTest#theSongStartedFurtherOnTheMessageGoes
chemin: Live, pad, importer un fichier du téléphone | test: C18t57bSaidTest#aFileOfThePhonePutOnALivePadSaysItsPad
chemin: Live, deux fichiers importés en même temps | test: C18t57bSaidTest#anotherImportEndingFirstNeverNamesThePadsOldSound
chemin: Remix, « La chanson dépasse », partie ajoutée dans la Structure | test: C18t57bPastEndTest#aPartAddedInTheStructureTheMessageGoes
chemin: Remix, « La chanson dépasse », « Annuler » | test: C18t57bPastEndTest#theSongBroughtBackByUndoTheMessageGoes
chemin: Pad Live, pages B à D, son posé | test: C18t57bSaidTest#aSoundPutOnAnotherPageSaysWhichPad
chemin: Live, pad, son d'un pad de batterie | test: C18t57bDrumPadOnLivePadTest#aDrumPadPutOnALivePadKeepsItsSettings
chemin: Pad Live, prise en cours, sortie du Live | test: C18t57bLeaveLiveTest#leavingPadLiveEndsTheTakeOfWhatIsPlayed
chemin: Remix, « Partir de la mesure », dernière mesure | test: C18t57bRemixStartTest#theSongsStartStopsAtItsLastBarOrSaysTheSongIsOver
chemin: Remix, « La chanson dépasse », chanson coupée | test: C18t57bPastEndTest#theSongCutTheMessageGoes
chemin: Remix, « La chanson dépasse », morceau allongé | test: C18t57bPastEndTest#thePieceLengthenedTheMessageGoes
chemin: Remix, calage au tempo annulé | test: C18t57bFittingMessageTest#theFittingMessageGoesWhenTheTempoComesBack
chemin: Remix, deuxième chanson choisie, première illisible | test: C18t57bSecondSongTest#theSecondSongLoadsThoughTheFirstCannotBeRead
chemin: « Mélodie écrite », puis « Annuler » | test: C18t57bSaidTest#theMelodyTakenBackTakesItsMessageAway
chemin: Synthé, « Au hasard » | test: C18t57bSaidTest#aRandomSoundIsNamedAtOnce
chemin: « Générer », appli quittée pendant le travail | test: C18t57bAwayTest#aSoundFinishedWhileAwayStaysSilent
chemin: Scène en attente vidée par « Annuler » | test: C18t57bEmptiedPartTest#aPartEmptiedByUndoIsNotPlayedEmpty
corrige: V1-080 | gravité: moyen
corrige: V1-076 | gravité: moyen
corrige: C18-live-99 | gravité: moyen
corrige: C18-remix-17 | gravité: moyen
corrige: V1-037 | gravité: moyen
corrige: C18-live-119 | gravité: moyen
corrige: AIL-38 | gravité: moyen
corrige: C18-remix-54 | gravité: moyen
corrige: C18-remix-143 | gravité: moyen
corrige: C18-remix-177 | gravité: moyen
corrige: V1-269 | gravité: moyen
corrige: V1-242 | gravité: moyen
ne corrige pas: C18-remix-189 : ui/AppRoot.kt interdit, ligne voulue écrite plus haut
ne corrige pas: V1-237 : fonction redo du lot T18-07, interdite à ce lot
ne corrige pas: V1-138 : fonction undoneWhat du lot T18-07, interdite à ce lot
ne corrige pas: C18-notes-20 : ui/AppRoot.kt interdit, ligne voulue écrite plus haut
