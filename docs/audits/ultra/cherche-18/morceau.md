# CHERCHE-18, zone « morceau » : défauts prouvés

Code testé : `3d7ac8d15` (appli identique à `3412c5719`, base de `eq/cherche-morceau`). Rien n'est réparé.
Chaque défaut a passé deux relecteurs neufs (un par moitié) : aucun réfuté, cinq gravités baissées (01, 08, 13, 14, 16), test du 13 et du 10 refaits.
Tests rouges : classes `Cherche18Morceau…Test` : `PartsModel`, `CurvesModel` (module `project-model`) ; `PartSheet`, `AppSheet`, `Curves`,
`PadNames`, `Mix`, `Audio`, `Effects`, `Chain`, `LivePads`, `Timeline`, `SongLoop`, `SendWords`, `Colors`, `Waltz` (module `app`). Chemins abrégés : `PM/` = `project-model/src/main/kotlin/com/pocketstudio/model/`,
`APP/` = `app/src/main/java/com/pocketstudio/app/`.

## Défauts

### C18-morceau-01 · gêne · « Ajouter une fin », « Fondu d'entrée », « Fondu de sortie » tombent au mauvais endroit
- Écran : Morceau, feuille d'une partie (liste et ligne du temps).
- Gestes : un morceau créé par un style de l'assistant qui pose un silence avant le Drop (techno, house…), toucher une partie, « Ajouter une fin ».
- On voit et on entend : « Fait : une fin de 4 mesures, le morceau s'arrête là », mais la fin joue à plein volume et s'arrête net ; à la place, un trou de volume apparaît plus tôt dans le morceau (mesure 46 en techno, 26 en house).
- Cause : `PM/PartIntents.kt` (`Project.fade`, `withEnding`) écrit des numéros de mesure dans la courbe du volume général, alors que cette courbe compte en temps (`songPerBeat = true`) dès qu'un style pose un silence avant le Drop (`PM/StarterWizard.kt:1251-1267`, `silenceLane`), qu'un réglage a été automatisé sur le morceau ou qu'une prise Live l'a écrit (`APP/…/Performance.kt:412,419`). Un seul « Annuler » défait tout : gêne, à traiter en tête.
- Acceptation : « Quand j'ajoute une fin ou un fondu, c'est cette partie-là qui baisse, et rien d'autre dans le morceau. »
- Rouge : `Cherche18MorceauPartsModelTest#theEndingOfAStyleSongFadesOutAtTheEnd`, `#aFadeOutFallsOnItsPartWhenTheVolumeCurveCountsBeats`.

### C18-morceau-02 · gêne · « Montée avant » ne monte pas quand la courbe de montée compte en temps
- Écran : Morceau, feuille d'une partie. Gestes : une prise du Live a enregistré « Montée », puis « Montée avant · 4 mes. ».
- On entend : les mesures ajoutées jouent sans montée ; elle est écrite environ quatre fois trop tôt. L'appli dit « Fait ».
- Cause : `PM/PartIntents.kt` (`buildUpBefore`), même mélange mesure / temps que le 01.
- Acceptation : « La montée finit juste avant la partie que j'ai choisie. »
- Rouge : `Cherche18MorceauPartsModelTest#aBuildUpRisesBeforeItsPartWhenTheCurveCountsBeats`.

### C18-morceau-03 · gêne · Fondu sur une partie d'une mesure : aucun fondu d'entrée, ou partie presque muette
- Gestes : une partie d'une mesure, « Fondu d'entrée » puis, ailleurs, « Fondu de sortie ».
- On entend : l'entrée ne change rien (« Fait » quand même) ; la sortie met toute la mesure à 8 % dès son début.
- Cause : `PM/PartIntents.kt` (`Project.fade`) : première et dernière mesure sont le même point, le second écrase le premier.
- Acceptation : « Sur une partie d'une mesure, le fondu s'entend dans la mesure. »
- Rouge : `Cherche18MorceauPartsModelTest#aFadeInOnAOneBarPartRises`, `#aFadeOutOnAOneBarPartStartsAtItsLevel`.

### C18-morceau-04 · gêne · « Ajouter une fin » deux fois : deux fins
- Gestes : « Ajouter une fin », puis encore (double appui, ou depuis la feuille d'une autre partie).
- On entend : le morceau s'éteint, revient, s'éteint encore.
- Cause : `APP/session/PartSheet.kt:221` ne regarde que la place, pas la « Fin » déjà là ; `PM/PartIntents.kt` (`withEnding`) ajoute sans regarder.
- Acceptation : « Quand le morceau a sa fin, l'appli ne m'en ajoute pas une deuxième. »
- Rouge : `Cherche18MorceauPartsModelTest#aSecondTouchOnTheEndingAddsNoOther`, `Cherche18MorceauPartSheetTest#aSongWithItsEndingOffersNoOther`.

### C18-morceau-05 · gêne · « Fill à la fin » deux fois : deux fills de suite
- Gestes : feuille d'une partie de 4 mesures dans la ligne du temps, « Fill à la fin » deux fois (la feuille reste ouverte, le bouton aussi).
- On voit : la partie est coupée en trois, avec un fill sur l'avant-dernière mesure et un sur la dernière.
- Cause : `APP/session/PartSheet.kt:196,214` : `endsOnFill` ne regarde que la pièce ouverte, pas celle qui la suit et qui porte le fill.
- Acceptation : « Une partie qui finit déjà par un fill ne m'en propose pas un autre. »
- Rouge : `Cherche18MorceauPartSheetTest#aSecondTouchOnFillIsNotAnotherFill`, `Cherche18MorceauPartsModelTest#aSecondTouchOnTheFillAddsNoOther`.

### C18-morceau-06 · détail · La variation d'une partie au long nom porte le même nom que l'originale
- Gestes : une partie nommée sur 19 ou 20 caractères, jouée deux fois, « Celle-ci seulement ».
- On voit : deux parties différentes au nom identique.
- Cause : `PM/PartIntents.kt:153` : le numéro est ajouté, puis coupé à 20 caractères.
- Acceptation : « Une variation se reconnaît à son nom, même si le nom d'origine est long. »
- Rouge : `Cherche18MorceauPartsModelTest#aVariationOfALongNameHasItsOwnName`.

### C18-morceau-07 · gêne · « Montée avant » rallume les pistes coupées de la partie d'avant
- Gestes : ligne du temps, couper la batterie de la partie 1, puis « Montée avant » sur la partie 2.
- On entend : la batterie coupée revient pendant la montée.
- Cause : `APP/session/PartSheet.kt:139` (`buildUpWithRoom`) recopie la scène de la partie d'avant, pas ses pistes coupées.
- Acceptation : « Les mesures de montée jouent comme la partie qui les précède. »
- Rouge : `Cherche18MorceauPartSheetTest#theAddedBarsOfABuildUpSoundLikeThePartBefore`.

### C18-morceau-08 · détail · Fondu déjà posé : l'appli accuse 16 courbes qui n'existent pas
- Gestes : « Fondu de sortie » deux fois sur la même partie.
- On lit : « Rien n'a changé : les 16 courbes sont prises. Retires-en une dans Mix. » avec une seule courbe dans le morceau.
- Cause : `APP/session/PartSheet.kt:165-169` (`refusal`) n'a qu'une raison pour tous les cas.
- Acceptation : « Quand le fondu est déjà là, l'appli me dit qu'il est déjà là. »
- Rouge : `Cherche18MorceauPartSheetTest#aFadeAlreadyThereIsNotSaidToLackACurve`.

### C18-morceau-09 · gêne · Liste des parties : la feuille dit « Fait » quand rien n'a changé, et se ferme après un fill
- Écran : Morceau, « Parties », « ⋮ » d'une partie.
- Gestes : (a) les 24 parties prises, « Break après » ; (b) « Fill à la fin ».
- On voit : (a) « Fait : break de 4 mesures… » dans la feuille pendant que l'appli dit « Rien n'a changé » ; (b) la feuille se ferme sous le doigt, alors qu'elle reste ouverte dans la ligne du temps.
- Cause : `APP/ui/AppRoot.kt:3303` construit `SessionScreenUi` sans `project`, donc `saidIn`, `sheetIndexAfter` et `ownChange` travaillent sur rien. Reste orphelin de SESSION-SYNTH-3 (`docs/lots/L27.md:12,27`, « tenté, partiel »), absent de `PLAN-REPARATIONS.md`.
- Acceptation : « La feuille d'une partie se comporte pareil depuis la liste et depuis la ligne du temps, et ne dit “Fait” que si c'est fait. »
- Rouge : `Cherche18MorceauAppSheetTest#theListsSheetNeverSaysDoneWhenNothingChanged`, `#theListsSheetStaysAfterAFill`.

### C18-morceau-10 · gêne · Pendant un enregistrement, la feuille dit « Fait » à un geste refusé
- Gestes : ligne du temps, REC, puis le drapeau d'une partie et « Fondu de sortie ».
- On voit : « Fait : fondu de sortie » dans la feuille, alors que l'appli a refusé (« Arrête d'abord l'enregistrement… »).
- Cause : `APP/session/PartSheet.kt` (`saidIn`) ne connaît que le projet ; le refus est dans `APP/rhythm/RhythmViewModel.kt` (`partIntent`).
- Acceptation : « Pendant que j'enregistre, la feuille me dit que c'est refusé, jamais “Fait”. »
- Rouge : `Cherche18MorceauAppSheetTest#theTimelinesSheetNeverSaysDoneWhileRecording`.

### C18-morceau-11 · gêne · Courbe « Par partie » : toucher « Boucle » pour comparer efface les dessins de toutes les parties
- Écran : Mix, une courbe. Gestes : « Par partie », dessiner sur deux parties, toucher « Boucle », puis de nouveau « Par partie ».
- On voit : les deux dessins ont disparu, chaque partie porte le dessin de la boucle ; aucun mot. (« Annuler » les rend.)
- Cause : `APP/rhythm/RhythmViewModel.kt:6399-6400` remplit `sceneValues` avec la boucle à chaque passage, même quand les parties ont déjà leur dessin.
- Acceptation : « Je passe de Par partie à Boucle et je reviens : mes dessins sont toujours là. »
- Rouge : `Cherche18MorceauCurvesTest#comparingWithTheLoopKeepsEachPartsDrawing`.

### C18-morceau-12 · gêne · « Vider » une courbe change aussi son genre et vide les autres parties
- Écran : Mix, une courbe, « Vider ».
- On voit : (a) une courbe « Tout le morceau », un point par temps, redevient « Boucle », un point par mesure : le prochain dessin de volume se répète à chaque mesure ; (b) « Par partie », vider la partie montrée vide aussi les autres.
- Cause : `APP/rhythm/RhythmViewModel.kt:6454` (`clearAutomation`) refait une `AutomationLane(l.target)` neuve.
- Acceptation : « Vider enlève le dessin que je vois, et la courbe garde ses réglages. »
- Rouge : `Cherche18MorceauCurvesTest#emptyingASongCurveKeepsItAlongTheSong`, `#emptyingAPartsCurveKeepsTheOtherParts`.

### C18-morceau-13 · détail · Lecture depuis une partie : une courbe « Sur toute la partie » repart de la mauvaise valeur
- Écran : Morceau, ▶ depuis la 2e partie (la 1re a 2 mesures) ; une courbe « Sur toute la partie » sans point au premier pas, 20 % au 5e pas, 90 % à la 2e mesure.
- On entend : la 2e partie commence à 20 %, alors qu'écoutée depuis le début du morceau elle commence à 90 %, jusqu'à son premier point. Avec un point au premier pas, rien ne s'entend.
- Cause : `PM/Automation.kt:356-378` (`automationBefore`) lit la boucle de la batterie et ignore `lane.loopSteps`, que le moteur suit (`engine/src/main/cpp/core/Engine.cpp`, `applyAutomation`) ; appelé par `APP/rhythm/RhythmViewModel.kt:4298`.
- Acceptation : « Je lance le morceau depuis une partie : elle sonne comme quand je l'écoute depuis le début. »
- Rouge : `Cherche18MorceauCurvesModelTest#aCurveOverTheWholePartIsLeftAtItsLastPoint` (témoin vert : `#aLoopCurveIsLeftAtItsLastPoint`).

### C18-morceau-14 · détail · « Ligne » commencée puis laissée : le toucher suivant trace une ligne que personne n'a voulue
- Écran : Mix, une courbe « Tout le morceau ». Gestes : « Ligne », un toucher, « Dessiner », « Ligne », un toucher (ou « Ligne », un toucher, « Zone », un toucher).
- On voit : ce seul toucher trace une ligne (20 points) ou remplit une zone, depuis un départ oublié.
- Cause : `APP/mixer/AutomationCard.kt:899` : `anchor` n'est pas remis à zéro quand l'outil change.
- Acceptation : « Quand je change d'outil, ma ligne commencée est oubliée. »
- Rouge : `Cherche18MorceauMixTest#aLineLeftHalfwayDoesNotEndAtTheNextTouch`, `#aLineLeftHalfwayIsNotAZonesFirstTouch`.

### C18-morceau-15 · gêne · « Filtre (balayage) » : un seul « Annuler » laisse le filtre sur la piste
- Écran : Mix, « Automatiser », « Filtre (balayage) », puis « Annuler ».
- On voit : la courbe part, le filtre reste ; il faut un 2e « Annuler ».
- Cause : `APP/rhythm/RhythmViewModel.kt:6434-6435` : deux `session.edit` pour un geste.
- Acceptation : « Un seul Annuler enlève le filtre et sa courbe. »
- Rouge : `Cherche18MorceauCurvesTest#oneUndoTakesBackAFilterSweep`.

### C18-morceau-16 · détail · « Effets du pad » (Mix Pro) nomme les sons du kit d'origine, pas ceux du projet
- Écran : Mix Pro, « Effets du pad ». Un pad porte un autre son (« Mon bidon » sur le pad 3).
- On voit : « Pad 3 · Caisse » ; partout ailleurs le pad porte le nom de son son.
- Cause : `APP/mixer/Console.kt:126` a les noms du kit par défaut, et `APP/mixer/MixerScreen.kt` appelle `Console` sans `padNames`.
- Acceptation : « Dans Effets du pad, chaque pad porte le nom du son que j'y ai mis. »
- Rouge : `Cherche18MorceauPadNamesTest#thePadsEffectsNameTheSoundOnThePad`.

### C18-morceau-17 · détail · Mix du Mode simple : le vumètre d'une piste coupée bouge encore
- Écran : Mix (Simple), « Muet » sur une piste pendant la lecture.
- On voit : son vumètre continue de monter, comme si elle jouait ; dans le Mix Pro il est à zéro (CMA-69).
- Cause : `APP/mixer/SimpleMix.kt:387` donne le niveau brut du moteur ; le garde de `Console.kt:257` n'y est pas.
- Acceptation : « Une piste muette a son vumètre à zéro, en Simple comme en Pro. »
- Rouge : `Cherche18MorceauMixTest#aMutedTracksMeterStaysDownInTheSimpleMix`.

### C18-morceau-18 · grave · « Supprimer la piste (Annuler possible) » jette la prise en cours, sans question et sans retour
- Écran : Pistes audio, une prise en cours depuis plus de 10 s. Gestes : « ⋮ » de la piste, « Supprimer la piste (Annuler possible) ».
- On voit : la prise est perdue sur-le-champ. Le bouton « Annuler » de l'enregistrement, lui, demande « Jeter cette prise ? ». « Annuler » rend la piste vide, jamais la prise.
- Cause : `APP/audiotracks/AudioTracksScreen.kt:405` (jamais grisé pendant une prise) ; `APP/rhythm/RhythmViewModel.kt:2063-2064` (`removeAudioTrack` appelle `cancelAudioRecording`).
- Acceptation : « Pendant que je m'enregistre, supprimer la piste me demande d'abord si je jette la prise (ou attend la fin). »
- Rouge : `Cherche18MorceauAudioTest#removingTheTrackWhileItRecordsAsksFirst`.

### C18-morceau-19 · gêne · « Refaire un passage » reste sur les anciennes mesures quand la prise a bougé
- Écran : Pistes audio, prise « Tout le morceau » de 4 mesures. Gestes : la mettre à la mesure 9 (« Commence à la mesure du morceau » ou « Mettre au début de »), puis « Refaire ».
- On voit : le bouton dit toujours « Refaire mes. 1-4 » et enregistre là, avant la prise ; « − » est grisé.
- Cause : `APP/audiotracks/AudioTracksScreen.kt:718-719` : `from` et `to` gardés tant que le fichier est le même.
- Acceptation : « Je déplace ma prise : “Refaire un passage” propose ses mesures à elle. »
- Rouge : `Cherche18MorceauAudioTest#redoingAPassageFollowsAMovedTake`.

### C18-morceau-20 · gêne · « Commence à la mesure » 5 à 8 sur une partie de 4 mesures : la prise ne s'entend plus nulle part
- Écran : Pistes audio, prise d'une partie. Gestes : toucher « 8 » alors que la partie dure 4 mesures.
- On voit : le choix est accepté ; la prise ne joue plus dans le morceau, rien ne le dit.
- Cause : `APP/audiotracks/AudioTracksScreen.kt:639` propose toujours 1 à 8 ; `APP/rhythm/RhythmViewModel.kt:2142` (`setAudioStart`) ne vérifie rien ; `project-model/.../AudioTracks.kt` (`audioSpans`) ne trouve plus aucun passage.
- Acceptation : « Je ne peux choisir qu'une mesure où ma prise s'entend ; les autres sont grisées. »
- Rouge : `Cherche18MorceauAudioTest#noStartBarSilencesTheTake`.

### C18-morceau-21 · gêne · « Vider la piste » cache les autres prises, toujours gardées
- Écran : Pistes audio, une piste avec « Prises (2) ». Gestes : « ⋮ », « Vider la piste ».
- On voit : la liste des prises disparaît ; l'autre prise est encore dans le projet mais plus aucun bouton n'y mène. Elle revient seule dans « Prises » après une nouvelle prise.
- Cause : `APP/audiotracks/AudioTracksScreen.kt:440` (`TakePicker` seulement si `t.clip != null`) ; `APP/rhythm/RhythmViewModel.kt:2238` ne touche que `clip`.
- Acceptation : « Je vide la piste : mes autres prises restent à portée de doigt. »
- Rouge : `Cherche18MorceauAudioTest#theOtherTakesStayInReachOfAnEmptiedTrack`.

### C18-morceau-22 · détail · « Enregistrée à 120 BPM, le morceau est à 120 BPM : elle ne tombe plus pile »
- Écran : Pistes audio, morceau à un tempo à virgule (119,5, suivi d'une horloge MIDI), prise faite à 120.
- On lit : deux fois le même nombre dans une phrase qui dit qu'ils diffèrent.
- Cause : `APP/audiotracks/AudioTracksScreen.kt:571` arrondit les deux tempos, `tempoDiffers` compare à 0,5 près (`project-model/.../AudioTracks.kt:218`).
- Acceptation : « La phrase montre les deux vrais tempos, avec la virgule quand il le faut. »
- Rouge : `Cherche18MorceauAudioTest#theTempoWarningNeverSaysTheSameTempoTwice`.

### C18-morceau-23 · gêne · Déplacer un effet ouvert : les réglages d'un autre effet prennent sa place sous le doigt
- Écran : boîte d'effets d'une piste ou du master. Gestes : ouvrir la distorsion, « Descendre l'effet ».
- On voit : la distorsion descend, fermée ; les réglages ouverts sont maintenant ceux du compresseur.
- Cause : `APP/mixer/EffectsBox.kt:195,310,313` : `open` est un numéro de place, pas mis à jour par `moveInsert`.
- Acceptation : « Je déplace un effet : ce sont toujours ses réglages à lui qui restent ouverts. »
- Rouge : `Cherche18MorceauChainTest#theOpenEffectStaysOpenWhenMoved`.

### C18-morceau-24 · gêne · « Mettre la chaîne pro » : un bouton, cinq « Annuler »
- Écran : Mix Pro, master, « Réglages pro ». Gestes : « Mettre la chaîne pro », puis « Annuler ».
- On voit : seul le dernier morceau de la chaîne part ; il faut 5 « Annuler ».
- Cause : `APP/mixer/MasterPro.kt:135-144` (`putChain`) : un `setInsertType` par étage, puis `setMonoBass`.
- Acceptation : « Un seul Annuler enlève toute la chaîne pro. »
- Rouge : `Cherche18MorceauEffectsTest#theProChainIsOneUndoStep`.

### C18-morceau-25 · gêne · « Mettre la chaîne pro » ne fait rien pour un étage « absent » parce qu'il est coupé
- Écran : même panneau, le compresseur du master coupé (bouton marche/arrêt).
- On voit : « 2. Compresseur de bus (glue) · absent » ; le bouton ne change rien et ne dit rien.
- Cause : `APP/mixer/MasterPro.kt:139` compte un étage coupé comme présent, `:356` l'affiche absent.
- Acceptation : « Après “Mettre la chaîne pro”, les quatre étages sont “en place”. »
- Rouge : `Cherche18MorceauEffectsTest#theProChainWakesAStageThatReadsAbsent`.

### C18-morceau-26 · détail · « La chaîne du master, dans l'ordre » : un autre ordre joue quand un effet était déjà là
- Écran : même panneau, une saturation déjà en 1re place du master. Gestes : « Mettre la chaîne pro ».
- On voit : le panneau écrit « 1. Égaliseur … 4. Saturation douce » ; la saturation joue en premier.
- Cause : `APP/mixer/MasterPro.kt:137-141` remplit les places libres ; `:355-358` numérote la liste fixe.
- Acceptation : « L'ordre que je lis est l'ordre qui joue. »
- Rouge : `Cherche18MorceauEffectsTest#theProChainIsInTheOrderItShows`.

### C18-morceau-27 · gêne · Retirer le morceau de référence puis « Annuler » : son nom revient, pas son son
- Écran : même panneau, « Morceau de référence ». Gestes : « Retirer », puis « Annuler ».
- On voit : la référence est de nouveau affichée, avec son nom, mais son fichier a été effacé : rien à écouter, rien à comparer.
- Cause : `APP/mixer/MasterPro.kt:188` efface le fichier avant une modification annulable.
- Acceptation : « J'annule : ma référence revient et je l'entends. »
- Rouge : `Cherche18MorceauEffectsTest#undoingTheReferenceTakenOutBringsItsSoundBack`.

### C18-morceau-28 · gêne · Pads live en plein écran : fermer la feuille laisse le micro ouvert, sans rien à l'écran
- Écran : pads live en plein écran, feuille « Pad 1 : qu'est-ce que tu mets dessus ? ». Gestes : « Enregistrer », puis retour (ou toucher à côté).
- On voit : la feuille se ferme ; rien sur la page ne dit que le micro enregistre, aucun « Arrêter ». Il tourne jusqu'à 30 s, puis le son se pose sur le pad.
- Cause : `APP/session/LivePadsFullScreen.kt:244` ferme sans `stopRecord` ; la page ne lit pas `ui.recording`.
- Acceptation : « Quand je ferme la feuille, le micro s'arrête, ou je vois qu'il enregistre et je peux l'arrêter. »
- Rouge : `Cherche18MorceauLivePadsTest#theMicrophoneNeverStaysOnUnseen`.

### C18-morceau-29 · gêne · La feuille d'un autre pad montre l'enregistrement du premier
- Écran : même page, à la suite du 28. Gestes : ouvrir la feuille du pad 5 pendant que le pad 1 enregistre.
- On voit : « Pad 5 : … Enregistrement… Arrêter » ; le son arrêté là va sur le pad 1.
- Cause : `APP/session/LivePadsFullScreen.kt:254` lit `ui.recording`, qui ne dit pas quel pad enregistre (`APP/session/LivePadsCard.kt:81`).
- Acceptation : « Chaque feuille ne montre que l'enregistrement de son pad. »
- Rouge : `Cherche18MorceauLivePadsTest#anotherPadsSheetDoesNotShowThisPadsRecording`.

### C18-morceau-30 · gêne · Ligne du temps : couper vite deux cases ouvre un éditeur et ne coupe rien
- Écran : ligne du temps. Gestes : toucher une case, puis tout de suite (moins de 0,3 s) une autre, loin de la première.
- On voit : l'éditeur de la seconde case s'ouvre ; aucune des deux n'est coupée.
- Cause : `APP/session/TimelineScreen.kt:1457-1476`, `onDoubleTap` ne regarde pas si les deux touches visent la même case.
- Acceptation : « Je touche vite deux cases : les deux se coupent. »
- Rouge : `Cherche18MorceauTimelineTest#twoClipsTouchedFastAreBothCut`.

### C18-morceau-31 · gêne · « Boucle » change de partie quand on retire ou copie une partie placée avant
- Écran : ligne du temps. Gestes : boucler la partie 2, puis retirer (ou dupliquer) la partie 1.
- On entend : la boucle joue une autre partie. La partie choisie dans « Exporter », elle, suit.
- Cause : `APP/rhythm/RhythmViewModel.kt:4145-4177`, `_songLoop` garde des places et n'est recalculée par aucun retrait, ajout, copie ou coupe (`followExportPart` ne s'en occupe pas). Déplacer une partie est hors du défaut : le code dit voulu que la boucle garde sa place.
- Acceptation : « La boucle reste sur la partie que j'ai choisie quand j'en retire, copie ou ajoute une autre. »
- Rouge : `Cherche18MorceauSongLoopTest#theLoopStaysOnItsPartWhenAnEarlierOneIsRemoved`, `#theLoopStaysOnItsPartWhenAnEarlierOneIsCopied`.

### C18-morceau-32 · détail · L'aide de la ligne du temps ne dit pas ce que fait un toucher sur un drapeau
- Écran : ligne du temps, « ? ». On voit : « Appui long sur un drapeau de partie : sa feuille », « Toucher la règle : jouer depuis cette partie » ; un simple toucher sur le drapeau, en haut de la règle, ouvre la feuille et ne joue rien.
- Cause : `APP/session/TimelineScreen.kt:904-920` (textes), `:1248` (geste, choix voulu P-g8).
- Acceptation : « L'aide dit : toucher un drapeau ouvre la feuille de la partie. »
- Rouge : `Cherche18MorceauTimelineTest#theHelpSaysWhatATouchOnAFlagDoes`.

### C18-morceau-33 · gêne · Une prise perd sa mesure en passant par « Tout le morceau »
- Écran : pistes audio, une prise qui commence à la mesure 3 de sa partie. Gestes : « Tout le morceau », puis de nouveau la partie.
- On entend : la prise joue à la mesure 1, sans un mot.
- Cause : `APP/rhythm/RhythmViewModel.kt:2161-2163` (`setAudioScene`) et `:2156` (`setAudioSong`) écrivent `start = 0` au retour.
- Acceptation : « J'essaie “Tout le morceau” et je reviens : ma prise commence là où elle commençait. »
- Rouge : `Cherche18MorceauSongLoopTest#aTakeKeepsItsBarThereAndBack`.

### C18-morceau-34 · détail · Le même envoi se lit 28 % ici et 29 % là
- Écran : Mix, boîte des effets d'une piste. On voit : le curseur d'envoi coupe les décimales (0,288 → « 28 % »), « Réglé aussi sur ce son » arrondit (« 29 % »).
- Cause : `APP/mixer/EffectsPanel.kt:97` (`toInt`) contre `APP/mixer/EffectsBox.kt:448` (`roundToInt`).
- Acceptation : « Un réglage a le même chiffre partout. »
- Rouge : `Cherche18MorceauSendWordsTest#aSendOfTwentyNineReadsTwentyNine`.

### C18-morceau-35 · détail · Couleur d'une piste audio : huit ronds sans nom pour TalkBack
- Écran : pistes audio, « ⋯ », « Couleur ». On entend avec TalkBack : huit boutons muets (lus dans le code : rien ne dit non plus lequel est choisi).
- Cause : `APP/audiotracks/AudioTracksScreen.kt:461-467`.
- Acceptation : « TalkBack dit le nom de chaque couleur. »
- Rouge : `Cherche18MorceauColorsTest#everyColourHasAName`.

### C18-morceau-36 · détail · En 3/4, l'appli dit qu'un temps vaut « ¼ de mesure »
- Écran : Mix, une courbe le long du morceau, morceau en 3/4. On voit : « 1 point par temps (¼ de mesure) » et « Une valeur par temps (¼ de mesure)… » ; il y a trois points par mesure.
- Cause : `APP/mixer/AutomationCard.kt:609`, `:618`, textes fixes.
- Acceptation : « En 3/4, le texte dit un tiers de mesure, ou ne dit rien. »
- Rouge : `Cherche18MorceauWaltzTest#aBeatOfAWaltzIsNotAQuarterOfItsBar`.

## Soupçons (aucune preuve jouée : à ne pas compter)

- Le morceau de référence s'appelle « 1234 » au lieu du nom du fichier quand le fournisseur ne met pas le nom dans l'adresse : `APP/mixer/MasterPro.kt:167`.
- Importer une deuxième référence puis « Annuler » : l'ancien nom avec le nouveau son : `APP/mixer/MasterPro.kt:146,168-173` (parent du 27).
- Pads live : un tempo de 119,5 se lit arrondi à côté d'un réglage qui compte juste.
- TalkBack sur les boutons à tenir et le filtre des pads live : rien ne dit qu'il faut tenir.
- Studio : libellés des réglages non traduits, « Fréquence » alors que l'écran dit « Hauteur » : `APP/studio/StudioScreen.kt` ; écran peut-être plus joignable.
- Courbe « Sur toute la partie » : elle garde sa longueur du jour de sa création, 128 pas au plus, si la partie grandit ensuite.
- Créer une courbe pendant une prise ajoute un pas d'annulation de trop.
- Mix simple : deux touches vite, loin l'une de l'autre, sur un curseur comptent comme un double toucher : `APP/mixer/SimpleMix.kt:593-620` (parent du 30).
- Pré-écoute d'une ambiance tenue pendant que la feuille se ferme : le son essayé pourrait rester.
- Mix simple : le vumètre d'un pad coupé, même cause que le 17 : `APP/mixer/SimpleMix.kt:437`.
- Liste des parties et feuille : deux calculs différents du nombre de passages : `APP/session/SessionScreen.kt:191`.
- À 128 parties, « Ajouter » est grisé sans dire pourquoi.
- « ×2 » au-delà de 128 mesures s'arrête à 256 et dit quand même « Fait ».
- « Énergie » 4 sans case de scène libre pourrait dire « Fait » sans rien faire.
- Courbe par temps sur un morceau de plus de 256 mesures à 16 temps : la fin dépasse la limite de 4 096 temps.
- Renommer une partie, puis changer la taille du texte ou le thème du téléphone : le texte tapé est perdu (dialogue en simple `remember`).

## Vu ailleurs

- `APP/synth/TrackBar.kt:323` : ronds de couleur sans nom pour TalkBack, même motif que le 35.

## Pas regardé

- Le son lui-même (moteur C++, rendu) : aucun rendu mesuré, `NativeEngine` est absent des tests de l'appli ; les défauts de son sont prouvés sur les commandes et le modèle.
- Le vrai téléphone : appel entrant, stockage plein, casque débranché, appli tuée pendant une prise ; vus dans le code seulement.
- Les 14 langues à l'écran et l'arabe de droite à gauche ; grande police au-delà des écrans déjà testés.
- `RhythmViewModel.kt` hors des fonctions appelées par la zone.

Total : 1 grave, 23 gênes, 12 détails, 16 soupçons
