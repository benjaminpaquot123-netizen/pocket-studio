# CHERCHE-18, zone « morceau » : défauts prouvés

Code testé : `3d7ac8d15` (appli identique à `3412c5719`, base de `eq/cherche-morceau`). Rien n'est réparé.
Tests rouges : `Cherche18MorceauPartsModelTest` (module `project-model`), `Cherche18MorceauPartSheetTest`,
`Cherche18MorceauAppSheetTest` (module `app`, l'appli entière). Chemins abrégés : `PM/` = `project-model/src/main/kotlin/com/pocketstudio/model/`,
`APP/` = `app/src/main/java/com/pocketstudio/app/`.

## Défauts

### C18-morceau-01 · grave · « Ajouter une fin », « Fondu d'entrée », « Fondu de sortie » tombent au mauvais endroit
- Écran : Morceau, feuille d'une partie (liste et ligne du temps).
- Gestes : un morceau créé par un style de l'assistant (techno, house, trance…), toucher une partie, « Ajouter une fin ».
- On voit et on entend : « Fait : une fin de 4 mesures, le morceau s'arrête là », mais la fin joue à plein volume et s'arrête net ; à la place, un trou de volume apparaît plus tôt dans le morceau (mesure 46 en techno, 26 en house).
- Cause : `PM/PartIntents.kt` (`Project.fade`, `withEnding`) écrit des numéros de mesure dans la courbe du volume général, alors que cette courbe compte en temps (`songPerBeat = true`) dès qu'un style pose un silence avant le Drop (`APP/…/StarterWizard.kt`, `silenceLane`) ou qu'un réglage a été automatisé sur le morceau.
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

### C18-morceau-08 · gêne · Fondu déjà posé : l'appli accuse 16 courbes qui n'existent pas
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
- Gestes : feuille d'une partie ouverte (ligne du temps), un enregistrement en cours, « Fondu de sortie ».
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

### C18-morceau-13 · gêne · Lecture depuis une partie : une courbe « Sur toute la partie » repart de la mauvaise valeur
- Écran : Morceau, ▶ depuis la 2e partie ; une courbe « Sur toute la partie » finit à 90 % dans la 1re.
- On entend : le réglage part de la valeur de la 1re mesure (20 %), pas de celle où le morceau entier l'aurait laissé.
- Cause : `project-model/.../Automation.kt:363-370` (`automationBefore`) lit la boucle de la batterie et ignore `lane.loopSteps` ; appelé par `APP/rhythm/RhythmViewModel.kt:4298`.
- Acceptation : « Je lance le morceau depuis une partie : elle sonne comme quand je l'écoute depuis le début. »
- Rouge : `Cherche18MorceauCurvesModelTest#aCurveOverTheWholePartIsLeftAtItsLastPoint` (témoin vert : `#aLoopCurveIsLeftAtItsLastPoint`).

### C18-morceau-14 · gêne · « Ligne » commencée puis laissée : le toucher suivant trace une ligne que personne n'a voulue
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

### C18-morceau-16 · gêne · « Effets du pad » (Mix Pro) nomme les sons du kit d'origine, pas ceux du projet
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
