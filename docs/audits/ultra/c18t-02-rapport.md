# C18T-02 : prises au micro, rien ne se perd, rien ne se décale (rapport)

Base : `eq/base-c18t` (ddcdae61). Branche : `eq/c18t-02`. Tout est « tenté » (pas encore constaté par un testeur neuf). Choix : `docs/decisions/c18t-02.md`.

tests: *C18t02MoteurTest *C18t02PisteAudioTest *C18t02MicroTest *C18t02AutrePartieTest *C18t02VoixEnAvanceTest *C18t02PendantNormaliserTest *C18t02PassageFermeTest *C18t02HuitPrisesTest *C18t02SonSurPisteTest
fichiers: app/src/main/java/com/pocketstudio/app/audio/AudioEdits.kt app/src/main/java/com/pocketstudio/app/audiotracks/AudioTracksScreen.kt app/src/main/java/com/pocketstudio/app/rhythm/ProjectOpening.kt app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt app/src/main/java/com/pocketstudio/app/rhythm/TakeVault.kt project-model/src/main/kotlin/com/pocketstudio/model/Takes.kt app/src/test/java/com/pocketstudio/app/audio/C18t02MoteurTest.kt app/src/test/java/com/pocketstudio/app/audiotracks/C18t02PisteAudioTest.kt app/src/test/java/com/pocketstudio/app/remix/C18t02AutrePartieTest.kt app/src/test/java/com/pocketstudio/app/remix/C18t02HuitPrisesTest.kt app/src/test/java/com/pocketstudio/app/remix/C18t02MicroTest.kt app/src/test/java/com/pocketstudio/app/remix/C18t02PassageFermeTest.kt app/src/test/java/com/pocketstudio/app/remix/C18t02PendantNormaliserTest.kt app/src/test/java/com/pocketstudio/app/remix/C18t02SonSurPisteTest.kt app/src/test/java/com/pocketstudio/app/remix/C18t02VoixEnAvanceTest.kt project-model/src/test/kotlin/com/pocketstudio/model/C18t02TakesTest.kt project-model/src/test/kotlin/com/pocketstudio/model/TakesTest.kt

## Défauts

corrige: C18-moteur-31 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer ; preuve rouge puis vert par C18t02MoteurTest#redoneBarsOfA44100SoundFallInTheirBars
corrige: C18-moteur-32 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer ; preuve rouge puis vert par C18t02MoteurTest#redoneBarOfATakeThatStartsInsideItKeepsItsWholeStart
corrige: C18-remix-110 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer ; preuve rouge puis vert par C18t02MicroTest#aTakeIsKeptWhenNormaliserIsTouchedWhileItRecords
corrige: C18-remix-133 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer ; preuve rouge puis vert par C18t02VoixEnAvanceTest#theIntroSungAfterTheRefrainIsKeptWhole
corrige: C18-remix-182 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer ; preuve rouge puis vert par C18t02AutrePartieTest#anotherPartIsKeptFromItsFirstBeat
corrige: C18-morceau-18 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer ; preuve rouge puis vert par C18t02PisteAudioTest#removingTheTrackWhileItRecordsAsksFirst
corrige: C18-remix-129 | gravité: moyen
corrige: C18-remix-196 | gravité: moyen
corrige: C18-remix-134 | gravité: moyen
corrige: C18-remix-157 | gravité: moyen
corrige: C18-remix-111 | gravité: moyen
corrige: C18-remix-112 | gravité: moyen
corrige: C18-morceau-21 | gravité: moyen
corrige: V1-032 | gravité: moyen
corrige: C18-remix-128 | gravité: mineur

- C18-moteur-31 : la reprise compte au rythme du fichier.
- C18-moteur-32 : la voix commence plus tôt, la suite reste où on l'entendait.
- C18-remix-110 : la prise se pose toujours, sinon elle attend dans « Prises ».
- C18-remix-133 : une prise partie un peu avant le « 1 » appartient à sa partie.
- C18-remix-182 : la coupe de l'ancienne prise ne passe plus à la neuve.
- C18-morceau-18 : la question d'abord.
- C18-remix-129 : le son préparé rejoint la piste telle qu'elle est.
- C18-remix-196 : la voix entière et le passage reviennent.
- C18-remix-134 : même règle que remix-133.
- C18-remix-157 : la prise reste dans « Prises ».
- C18-remix-111 : la partie de la prise joue.
- C18-remix-112 : le réglage reste.
- C18-morceau-21 : « Prises » reste sur la carte.
- V1-032 : message et prise en vue.
- C18-remix-128 : l'avis nomme la prise oubliée et Annuler.

## Chemins

chemin: Piste audio, « Refaire un passage » sur un son à 44,1 kHz | test: C18t02MoteurTest#redoneBarsOfA44100SoundFallInTheirBars
chemin: Piste audio, « Refaire un passage » d'une prise commencée dans la mesure | test: C18t02MoteurTest#redoneBarOfATakeThatStartsInsideItKeepsItsWholeStart
chemin: Micro, « Normaliser » ou « Inverser » touché pendant la prise | test: C18t02MicroTest#aTakeIsKeptWhenNormaliserIsTouchedWhileItRecords
chemin: Micro, le Refrain puis l'Intro | test: C18t02VoixEnAvanceTest#theIntroSungAfterTheRefrainIsKeptWhole
chemin: Micro, une autre partie que celle de la prise d'avant | test: C18t02AutrePartieTest#anotherPartIsKeptFromItsFirstBeat
chemin: Pistes audio, « Supprimer la piste » pendant l'enregistrement | test: C18t02PisteAudioTest#removingTheTrackWhileItRecordsAsksFirst
chemin: Piste audio, réglages pendant « Normaliser » | test: C18t02PendantNormaliserTest#theVolumeSetWhileNormaliserWorksStays
chemin: Projet rouvert après une fermeture pendant « Refaire un passage » | test: C18t02PassageFermeTest#whatWasJustSungIsInTheVoiceWhenTheProjectOpensAgain
chemin: Micro, le Refrain rechanté | test: C18t02VoixEnAvanceTest#singingTheRefrainAgainReplacesIt
chemin: Piste audio, un fichier son posé sur une prise | test: C18t02SonSurPisteTest#theTakePlayingStaysInTheTakesUnderASoundFile
chemin: « Refaire un passage » pendant qu'une autre partie joue | test: C18t02MicroTest#aPassageSungAgainWhileAnotherPartPlaysPlaysThePartOfTheTake
chemin: « Refaire un passage », volume réglé pendant | test: C18t02MicroTest#aVolumeSetWhileAPassageIsSungAgainStays
chemin: Pistes audio, piste vidée | test: C18t02PisteAudioTest#theOtherTakesStayInReachOfAnEmptiedTrack
chemin: Pistes audio, « Arrêter et garder » | test: C18t02PisteAudioTest#theTakeKeptIsInSight
chemin: « Refaire un passage », piste à huit prises | test: C18t02HuitPrisesTest#aPassageSungAgainOnAFullTrackSaysWhichTakeGoes
chemin: Projet rouvert, passage quitté au milieu d'une mesure | test: C18t02MoteurTest#theOldVoiceGoesOnWhereAPassageLeftEarlyStops
chemin: Mode simple, « Mes pistes », piste supprimée pendant l'enregistrement | test: C18t02MicroTest#aTrackRemovedWhileItRecordsComesBackWithItsTake
chemin: Pistes audio, la question après une prise finie d'elle-même | test: C18t02PisteAudioTest#theQuestionDoesNotComeBackOnTheNextTake

## Preuves

- Rouge ce8c2c9e (34 tests, 21 rouges, témoins verts, aucun défaut vert d'emblée), vert f742612e, complété en a476a671.
- Relecture : trois gênes de plus (boucle trop longue, numéro de prise en double, question qui revient) : rouge 7d520fcf, vert 620a4522 (C18t02TakesTest est dans project-model).
- Deuxième relecture, deux graves : un passage quitté en route laissait un trou muet ; supprimer une piste qui enregistre depuis le Mode simple perdait la prise : rouge 059b2b19, vert 20918567.
- Ancien test changé : TakesTest (project-model), qui voulait l'inverse de C18-remix-182 ; la phrase y est citée.

## Non prouvé, laissé

- C18-remix-110, « Normaliser » pendant qu'un passage est refait (note 88) : ses tests sont verts, mais leur rouge n'a pas été vu sur l'ancien code (ils sont venus après la correction).
- Mode simple, « Mes pistes » (`AppRoot.kt`, hors fiche) supprime la piste sans poser la question de C18-morceau-18 : la prise est maintenant gardée avant, Annuler ramène les deux. La question elle-même reste à poser là si le chef la veut.
- Boucle (`once=false`) commencée au milieu d'une mesure et refaite sur sa première mesure : elle s'allonge d'une mesure entière, ses tours suivants s'espacent. Rare (son importé, coupé au début) ; laissé, noté par la relecture.
- L'avis d'ouverture dit « elle est sur sa piste audio » même quand la prise attend dans « Prises » (pas de texte neuf dans ce lot).
- Rouges hérités, non réparés : I18nCatalogTest#noTranslationIsLeftUnused (7 clés d'autres lots, aucune d'ici) ; Tour8KeyboardBigFontTest#phone360At200 (C18T-10), seul rouge des 754 tests de la garde transverse.

## Dernières vérifications, sur le code final (20918567, inchangé jusqu'à 308496c3 et après)

- `scripts/bench/selftest.sh` : 391 verts, 0 rouge, 168 sautés.
- `scripts/bench/garde-transverse.sh` en entier : 754 tests, seuls les deux rouges hérités (Tour8KeyboardBigFontTest#phone360At200 et les clés orphelines d'autres lots).
- Troisième relecture neuve : 0 bloquant, 0 grave ; une gêne et six détails, laissés tels quels et décrits dans `c18t-02-relecture.md`.
- Dans les lignes « corrige: », « gêne » de la fiche s'écrit « moyen » et « détail » s'écrit « mineur » : ce sont les mots du portail.
