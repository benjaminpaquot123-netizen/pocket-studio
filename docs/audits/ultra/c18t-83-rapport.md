# Rapport du lot C18T-83 « partir, s'arrêter, boucler » (correcteur, 2026-12-25)

État : « tenté », jamais « corrigé » (un testeur neuf doit le constater). Branche `eq/c18t-83`, partie de `8b1f09e879`, une seule fusion de départ (`8e26de2cab`).

| Défaut | Phrase d'acceptation | Gravité | État | Preuve |
|---|---|---|---|---|
| C18-rythme-213 | « Depuis ma prise » et « Tout le morceau » partent de la première partie où l'on entend la prise. | gêne | tenté | `C18t83DepuisPriseTest#fromMyTakeStartsWhereTheTakeIsHeard` |
| C18-rythme-259 | Si je quitte l'appli pendant le chargement, rien ne démarre tout seul ; je retouche ▶ à mon retour. | gêne | tenté | `C18t83QuitteTest#aPlayStillWaitingForTheSongIsForgottenWhenTheAppIsLeft` |
| C18-rythme-311 | Après une nouvelle partie vide, quelle que soit la façon dont la lecture s'arrête, l'écran suit de nouveau le morceau au ▶ suivant. | gêne | tenté | `C18t83OublisTest#followIsBackOnceTheSongHasEnded` |
| C18-rythme-317 | Le bouton touché pendant le chargement fait, une fois la chanson prête, ce qu'il fait d'habitude. | gêne | tenté | `C18t83DrapeauxTest#aLongPartPlaysWholeEvenWhenItWaitedForTheSong` |
| C18-rythme-371 | Quand j'éteins « Écouter seul », le morceau que j'écoutais continue, partie après partie. | gêne | tenté | `C18t83MorceauSeulTest#theSongGoesOnAfterASoundWasHeardAlone` |
| C18-rythme-372 | Après une écoute lancée par l'appli ou une boucle coupée, ■ puis « ▶ le morceau » part de la mesure 1 ; une partie touchée à la main reste le départ. | gêne | tenté | `C18t83DepartMorceauTest#afterTheFirstListenTheSongButtonStartsAtBarOne` |
| C18-rythme-373 | Après « ▶ Depuis ma prise », le morceau avance de partie en partie et son bouton l'arrête, que « ⟳ » ait été allumé avant ou non. | gêne | tenté | `C18t83DepartMorceauTest#theSongButtonStopsTheSongStartedFromMyTake` |
| C18-rythme-395 | Quand l'autre machine envoie Départ pendant que j'enregistre, la musique repart du début et l'enregistrement continue. | gêne | tenté | `C18t83CaseAttenteTest#aStartFromTheOtherMachineKeepsTheTakeGoing` |
| C18-rythme-397 | Quand je touche ■ pendant le décompte, la prise est abandonnée avec la musique, et le ▶ suivant ne fait que jouer. | gêne | tenté | `C18t83PriseDecompteTest#aStopDuringTheCountInEndsTheTake` |
| C18-rythme-398 | Pendant une prise, « ▶ cette partie » et « ▶ le morceau » montrent ■ et arrêtent, que « ⟳ » soit allumé ou non. | gêne | tenté | `C18t83PriseDecompteTest#withTheLoopLitThePlaySongButtonStopsTheNotesTake` |
| C18-rythme-400 | Quand je choisis ou copie une partie en jouant puis que j'arrête avant la mesure suivante, la partie choisie est à l'écran. | gêne | tenté | `C18t83PartieAttendueTest#aCopyMadeWhilePlayingIsShownAfterAStopBeforeTheBarLine` |
| C18-rythme-401 | Quand je lance une prise pendant « ▶ le morceau » sans morceau monté, elle continue jusqu'à ce que je l'arrête. | gêne | tenté | `C18t83PartieAttendueTest#aTakeStartedDuringTheOnePassGoesOnUntilItsStop` |
| C18-rythme-404 (avec 311) | L'écran suit de nouveau après une copie faite en jouant. | gêne | **déjà fait** (lot 79) | `C18t79CopieSansSuivreTest`, vert sur le code de départ |

tests: C18t83DepuisPriseTest, C18t83QuitteTest, C18t83OublisTest, C18t83DrapeauxTest, C18t83MorceauSeulTest, C18t83DepartMorceauTest, C18t83CaseAttenteTest, C18t83PriseDecompteTest, C18t83PartieAttendueTest

fichiers: app/src/main/java/com/pocketstudio/app/rhythm/RvmAlone.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmAudioScene.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmListenChoice.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPerformanceListen.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmPlaySong.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmTakePick.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmTogglePlay.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmToggleRecord.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmTransport.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmWholeSong.kt, app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t83CaseAttenteTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t83DepartMorceauTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t83DepuisPriseTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t83DrapeauxTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t83MorceauSeulTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t83OublisTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t83PartieAttendueTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t83PriseDecompteTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t83QuitteTest.kt, docs/audits/ultra/c18t-83-rapport.md, docs/audits/ultra/c18t-83-relecture.md, docs/decisions/c18t-83.md

mesure avant: 213 : départ à la première partie qui porte la scène, même coupée là ; 259 : la musique partait seule, l'appli derrière ; 311 : « Suivre » restait éteint après la fin du morceau ou l'arrêt de la ligne du temps ; 317 : le même départ pour tous les boutons ; 371 : une seule partie tournait sans fin ; 372 : départ juste avant le Drop, ou à la partie bouclée ; 373 : « ⟳ » restait allumé ; 395 : la prise finissait ; 397 : la prise restait armée, le ▶ suivant enregistrait ; 398 : « ▶ le morceau » montrait ▶ et relançait le morceau ; 400 : l'ancienne partie restait à l'écran ; 401 : la prise finissait au bout d'un passage

mesure après: toutes les méthodes des classes C18t83* sont vertes

chemin: Rythme, « ▶ Depuis ma prise » | test: C18t83DepuisPriseTest#fromMyTakeStartsWhereTheTakeIsHeard
chemin: L'appli quittée pendant « Chargement des pistes… » | test: C18t83QuitteTest#aPlayStillWaitingForTheSongIsForgottenWhenTheAppIsLeft
chemin: Rythme, « Suivre » après une nouvelle partie | test: C18t83OublisTest#followIsBackOnceTheSongHasEnded
chemin: « ▶ cette partie » pendant le chargement | test: C18t83DrapeauxTest#aLongPartPlaysWholeEvenWhenItWaitedForTheSong
chemin: Rythme, « Écouter seul » | test: C18t83MorceauSeulTest#theSongGoesOnAfterASoundWasHeardAlone
chemin: « Ton morceau est prêt ! », puis « ▶ le morceau » | test: C18t83DepartMorceauTest#afterTheFirstListenTheSongButtonStartsAtBarOne
chemin: Rythme, « ▶ Depuis ma prise » avec « ⟳ » | test: C18t83DepartMorceauTest#theSongButtonStopsTheSongStartedFromMyTake
chemin: Prise de notes, Départ MIDI reçu | test: C18t83CaseAttenteTest#aStartFromTheOtherMachineKeepsTheTakeGoing
chemin: Prise au micro, ■ pendant le décompte | test: C18t83PriseDecompteTest#aStopDuringTheCountInEndsTheTake
chemin: Barre du haut et barre du pouce pendant une prise | test: C18t83PriseDecompteTest#withTheLoopLitThePlaySongButtonStopsTheNotesTake
chemin: Rythme, partie choisie en jouant puis ■ | test: C18t83PartieAttendueTest#aCopyMadeWhilePlayingIsShownAfterAStopBeforeTheBarLine
chemin: Prise de notes pendant « ▶ le morceau », sans morceau | test: C18t83PartieAttendueTest#aTakeStartedDuringTheOnePassGoesOnUntilItsStop
chemin: Structure, « Tout le morceau » d'une prise | test: C18t83DepuisPriseTest#theWholeSongKeepsTheTakeHeard
chemin: « ▶ le morceau » pendant le chargement, sans morceau monté | test: C18t83DrapeauxTest#aSongWithoutStructureSetToStopEndsAfterOnePassEvenWhenItWaited
chemin: Rythme, « ⟳ » coupé en jouant, puis « ▶ le morceau » | test: C18t83DepartMorceauTest#afterTheLoopTakenOffTheSongButtonStartsAtBarOne
chemin: Live, écouter ma prise avec « ⟳ » allumé | test: C18t83DepartMorceauTest#theSongListenedToFromMyLiveTakeLeavesThePartLoop

corrige: C18-rythme-213 | gravité: moyen
corrige: C18-rythme-259 | gravité: moyen
corrige: C18-rythme-311 | gravité: moyen
corrige: C18-rythme-317 | gravité: moyen
corrige: C18-rythme-371 | gravité: moyen
corrige: C18-rythme-372 | gravité: moyen
corrige: C18-rythme-373 | gravité: moyen
corrige: C18-rythme-395 | gravité: moyen
corrige: C18-rythme-397 | gravité: moyen
corrige: C18-rythme-398 | gravité: moyen
corrige: C18-rythme-400 | gravité: moyen
corrige: C18-rythme-401 | gravité: moyen

## Comment c'est réparé
- **213** : `firstPartHeard` (RvmAudioScene) cherche la première partie où la prise s'entend vraiment, coupures et scènes propres de la piste comprises ; nulle part entendue : comme avant.
- **259** : quitter l'appli oublie le ▶ qui attend. **317** : le bouton touché est retenu pendant l'attente.
- **311** : « Suivre » revient dans l'arrêt commun, avec ou sans moteur.
- **371** : à l'extinction, le morceau repart au début de la partie où il était, sans décompte. Si une partie a été touchée entre-temps, ou si une prise tourne, rien n'est relancé.
- **372** : seul `playFromChosen` change ; le point de départ affiché reste celui de l'écoute. Vaut aussi quand on coupe « ⟳ » en jouant.
- **395** : les touches encore tenues au Départ gardent la longueur jouée jusque-là. **397** : réparé dans le modèle de vue, le moteur n'est pas touché ; ■ coupe net.
- **400** : une partie du morceau mise « ensuite » n'est pas concernée, comme avant. **401** : la fin armée est retirée par `armSceneSwap(-1)`.

Corrigé après une première relecture neuve (e175d06247, « 0 bloquant, 2 grave »), chaque point avec son test rouge puis vert :
- **400 et 395, au micro** : partie touchée en jouant puis ● au micro, ou « rechanter des mesures » : la musique s'arrête d'abord, la prise va sur la partie qu'on voit et ne remplace plus celle d'une autre. Départ de l'autre machine pendant une prise au micro : la prise est gardée, finie là, et la musique repart (`C18t83PriseDecompteTest`).
- **311** : une simple relance de la musique ne rallume plus « Suivre » (`C18t83OublisTest`).
- **371** : une partie touchée pendant « Écouter seul », même encore en attente, garde la main (`C18t83MorceauSeulTest`).
- **372** : « ⟳ » coupé à l'arrêt ne dit rien de la partie touchée ensuite (`C18t83DepartMorceauTest`).

## Tests anciens
Aucun test ancien n'est modifié : aucun ne contredisait ces phrases. Les tests à garder verts de la fiche le sont.

## Captures
L'appli entière pendant une prise de notes, « ⟳ » allumé, 411 dp debout et 891 dp couché : les deux boutons montrent ■, même forme et même taille. Non commitées.

## Non pris
- C18-rythme-316, C18-rythme-319, C18-rythme-405 : non pris (détail, consigne du 24/12).
- Clés de traduction orphelines : aucune due à ce lot (aucun texte neuf, `c18t_83.json` n'est pas créé).

## Restes
- 371 : le morceau reprend au début de sa partie, pas à la mesure exacte où « Écouter seul » l'a pris ; la reprise s'entend comme une relance.
- 371 : pendant une prise, éteindre « Écouter seul » rend le mix entier, mais la partie continue de tourner seule : relancer finirait la prise.
- 395 : la prise continue après le Départ ; les notes tenues à cet instant sont coupées en deux, le son étant relancé.
- 395 : au micro, la prise ne continue pas par-dessus le Départ : le moteur enregistre d'un seul tenant et finit avec la musique. Elle est gardée, à relancer pour la suite. Départ reçu pendant le décompte d'une prise au micro : la prise reste armée, comme avant.
- 395 : prise de notes lancée sur une partie seule alors qu'un morceau est monté : le Départ joue le morceau depuis la mesure 1, et les notes suivantes vont à la partie entendue.
- 213 : le départ est cherché par partie ; une partie dont seul le début est coupé peut encore commencer par un silence.
- 397 : si la musique s'arrête d'elle-même pendant le décompte, sans ■, la prise est abandonnée sans message.
- 398 : une prise de jeu du Live n'est pas concernée par ces deux boutons.
- 401 : la fin armée du moteur est prouvée retirée par l'ordre envoyé et par lecture, pas à l'oreille.
- `AppRoot()` pèse 64 297 octets sur 65 535.
- Rien écouté sur un téléphone : les tests prouvent les ordres donnés au moteur.

## Vérifications jouées
- Classes C18t83* et tests anciens des écrans touchés : 0 rouge (601 tests en deux passages sur le code final, dont 3 sautés d'office : des sièges qui ne jouent pas hors d'un tour).
- Garde transverse : 48 classes de l'appli, 757 tests, verte. Sa partie « langues » est rouge sur `I18nCatalogTest#noTranslationIsLeftUnused` : trois clés de `tuto_house.json`, rouge hérité (ce lot ne touche aucun texte ni aucun fichier de project-model).
- Tests du moteur sur Linux : pas joués jusqu'au bout. `engine_tests` a fini « ALL PASSED », puis mon plafond de temps a coupé le passage compté qui suit. Aucun fichier du moteur n'est modifié.
