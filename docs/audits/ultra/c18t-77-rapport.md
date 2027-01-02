# C18T-77 : rapport (neuf points du Rythme et du Clavier, restes des lots finis dans la coquille)

Branche `eq/c18t-77`, posée sur `eq/c18t-57a` (e19c8a55), avec l'intégration 9b03ff26. Code `e4dcda3625b8c50c87a06244b3d7960ab6a73eb6`.
État : les neuf points et cinq restes tentés ; un « déjà fait », en partie, dans le reste 11 ; aucun bloqué.

## Phrases d'acceptation et état
| Point | Phrase | État |
|---|---|---|
| C18-rythme-322 | Dans Remix, « Ouvrir le tableau des pistes » ouvre toujours la chanson de mon projet, même sorti par « Accueil » de la découpe d'une autre. | tenté |
| C18-rythme-339 | Quand ma piste joue un sample, un vrai instrument chargé ou la 808, je ne vois plus les réglages du synthé. | tenté |
| C18-rythme-383 | Un pack supprimé n'est plus proposé dans « Réglages du pad » ; un son proposé mais illisible est dit sur l'écran où je suis. | tenté |
| C18-rythme-455 | Pendant que le morceau joue, « Suivre » montre dans l'Acide la mesure que j'entends, aussi après une coupe ou un fill. | tenté ; la même famille reste sur les pads, voir « Lignes voulues » |
| C18-rythme-168 | Choisir un vrai instrument ou fermer la feuille arrête tout de suite l'extrait. | tenté |
| C18-rythme-272 | Si j'appuie sur ■ de mon contrôleur pendant « Chargement des pistes… », rien ne démarre après. | tenté |
| C18-rythme-336 | Quitter la page MIDI arrête l'attente : un bouton tourné ensuite garde son rôle. | tenté |
| C18-rythme-416 | « Changer le son » s'ouvre sur le dossier de ma piste, qu'elle soit la première ou non. | tenté |
| C18-rythme-431 | « Automatiser un réglage » s'ouvre sur la dernière piste choisie dans Sons, même sans avoir changé d'onglet. | tenté |
| Reste 10 (N4) | Un onglet touché tout de suite après l'autre ne laisse pas l'ancienne bulle. | tenté |
| Reste 11 (N4) | Quand un son du Guide ne peut pas être posé, l'appli le dit sur l'écran où je suis. | tenté ; feuille déjà fermée et son refusé : déjà fait |
| Reste 12 (de 42) | Un bout posé sur un pad du Live est noté avec le fichier et les bornes du pad. | tenté |
| Reste 13 (de 06 : V1-038, V1-039, V1-212) | Le choix d'un son du Pad Live montre tous mes sons, la famille choisie d'abord. | tenté |
| Reste 14 (de N5) | Un basson n'a pas la couleur d'une basse sur son pad. | tenté |
| Reste 15 (de 57A) | `SOUND_TAKEN` n'est écrit qu'une fois. | fait, sans test : la copie d'`AppRoot.kt` est retirée, la constante de `PlaybackService` est `internal` |

## Rouge puis vert
- `542d6a34` rouge (20 tests rouges), `973e9a44` vert.
- « Déjà fait » : `C18t77LeftoversTest#aRefusedSoundIsSaidOnThePageOnceTheSheetIsClosed`, vert avant toute correction.
- En regardant les captures : dans le choix du Pad Live, « Mon kick » portait l'icône et la couleur de la caisse claire, un défaut ouvert par mon reste 13 (la liste ne montrait avant qu'une famille). `fdfdf7d0` rouge, `e4dcda36` vert. L'icône d'un kick y est de nouveau celle d'un kick.
- `f1feb658` retire `GUIDE_SETTLE_MS`, que plus rien ne lisait.

## Lignes voulues hors de ma liste
Les phrases de 322, 339, 383 et 455 sont servies depuis mes fichiers : elles ne demandent aucune ligne dans `RhythmViewModel.kt`, `AcidScreen.kt`, `SoundLibraryViewModel.kt` ni `PadPick.kt`. Il reste deux endroits du même fichier pour la même famille que 455 :
- `RhythmScreen.kt`, l. 816 à 821, `padPlayStep` : la case allumée d'un pad qui a sa propre boucle. Elle se lit aujourd'hui
  `if (!ownLoopNow) l.currentStep else if (playingNow && l.absoluteStep >= 0) l.absoluteStep % padLoopNow else -1`
  Ligne voulue : `if (!ownLoopNow) l.currentStep else if (playingNow && l.absoluteStep >= 0) drumsHeardStep(l) % padLoopNow else -1`, où `drumsHeardStep: (LiveUi) -> Int` est un paramètre neuf de `RhythmScreen`, à donner depuis `AppRoot.kt` avec `heardStep(rhythmVm, l, <place de la batterie dans la grille>)`.
- `RhythmScreen.kt`, l. 1059, la page « tous les pads » (`AllPadsGrid`, qui s'en sert l. 2149). Aujourd'hui `absoluteStep = if (playingNow) l.absoluteStep else -1` ; ligne voulue : `absoluteStep = if (playingNow && l.absoluteStep >= 0) drumsHeardStep(l) else -1`.
  Vus dans le code seulement : ni reproduits, ni testés.

## Limites
- Un tuto qui demande les réglages du synthé sur une piste 808 : pas vérifié (le tuto est hors de ma liste).
- 455 : le test joue « Fill à la fin », qui coupe la partie ; le départ de la piste est posé à la main dans le test, comme le moteur le rend. Le vrai moteur n'a pas joué ce cas.
- 272 : essayé avec les commandes du contrôleur, pas avec un vrai appareil MIDI.
- 272 : transport arrêté, ■ du contrôleur ou l'arrêt de l'horloge externe coupe maintenant aussi les pads du Live qui bouclent seuls, comme le ■ de l'appli ; dans ce cas « Arrêt » ne s'affiche pas.
- 339 : les tests couvrent le sample et la 808. Le cas « vrai instrument chargé », ou en cours de chargement, n'a pas de test dans ce lot. Pendant ce chargement, la carte reste sur la page, mais « Régler le son » a déjà quitté le menu de la piste.
- 168 : l'écoute en cours est posée à la main dans le test ; l'arrêt est prouvé, pas le démarrage réel de l'extrait.
- 322 : le test monte la page Remix avec le vrai modèle, pas l'appli entière. Reste 11 : le refus est provoqué à la main.
- 383 : deux refus identiques coup sur coup pourraient n'être dits qu'une fois (vu à la relecture, pas reproduit).
- Les restes 10 à 15, avec `PlaybackService.kt` et `LivePadsFullScreen.kt`, viennent du message d'ouverture du chef, pas du fichier de la fiche.
- Rien n'a été essayé sur un téléphone.
- Écrans regardés en entier, aucun commité : le refus par-dessus la feuille du pad ouverte par le Guide, le son illisible par-dessus le Clavier, le choix du Pad Live (avant la correction de l'icône), la page Clavier d'une piste 808 et d'une piste à sample. La feuille « Réglages du pad » du Rythme avec le refus par-dessus n'a pas été regardée.
- Aucun texte neuf : aucune clé orpheline ajoutée.

## Vérifications
Sur `e4dcda36` :
- Tests du lot et voisins du dernier changement (`PadLivePickTest`, `C18t43ShellTest`, `SonsLotOneTest`, `MyPiecesFolder*`, `L31GuideSpotTest`) : 0 rouge.
- `scripts/bench/garde-transverse.sh` : 48 classes, 757 tests, VERT ; la ligne « langues » reste rouge par l'hérité ci-dessous.
- `scripts/bench/selftest.sh` : vert (401 verts, 0 rouge, 0 en quarantaine, 168 sautés).
Sur `f1feb658`, avant la correction de l'icône : les six classes `CaptureMatrix*`, 0 rouge.
Sur `973e9a44`, avant les trois commits suivants : 21 classes anciennes des écrans touchés, 0 rouge.
- `:project-model:test` en entier : joué seulement après la fusion, voir plus bas.
- Aucun ancien test n'a dû être changé.

Après la fusion de `eq/c18t-n2` (9b5d195f29) demandée par le chef, tête `f9f3fa51` : sans conflit ; elle ajoute cinq fichiers d'appli et du modèle des lots 11 et 15, aucun de ce lot.
- `*C18t77*`, `*C18tN2*`, `*C18t43*`, `*C18t57a*`, `*C18t11*`, `*C18t15*` et huit voisines (`PadLivePickTest`, `SonsLotOneTest`, `MyPiecesFolder*`, `L31GuideSpotTest`, `RemixHomeOnNewVisitTest`, `RepSyntheScreenTest`, `LiveFxVmTest`, `BenchEngineTest`) : 0 rouge.
- `scripts/bench/garde-transverse.sh` : 48 classes, 757 tests de l'appli verts ; le script sort en échec (code 1) à cause du seul rouge hérité.
- `:project-model:test` en entier : 2 116 tests, un seul rouge, l'hérité.
- Self-test : pas rejoué après cette fusion.

## Rouge hérité
- `I18nCatalogTest#noTranslationIsLeftUnused` : 14 traductions que plus rien ne montre, d'autres lots. Ce lot ne touche aucun catalogue.

## Tests
tests: *C18t77* *GestureBudgetTest *Zone3Round2Test
fichiers: app/src/main/java/com/pocketstudio/app/midi/AutoKnobsVm.kt, app/src/main/java/com/pocketstudio/app/midi/MidiScreen.kt, app/src/main/java/com/pocketstudio/app/playback/PlaybackService.kt, app/src/main/java/com/pocketstudio/app/remix/RemixScreen.kt, app/src/main/java/com/pocketstudio/app/session/LivePadsFullScreen.kt, app/src/main/java/com/pocketstudio/app/synth/SynthScreen.kt, app/src/main/java/com/pocketstudio/app/synth/TrackBar.kt, app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt, app/src/test/java/com/pocketstudio/app/C18t77AutomateTrackTest.kt, app/src/test/java/com/pocketstudio/app/C18t77ControllerStopTest.kt, app/src/test/java/com/pocketstudio/app/C18t77DeletedPackTest.kt, app/src/test/java/com/pocketstudio/app/C18t77ExcerptTest.kt, app/src/test/java/com/pocketstudio/app/C18t77HeardBarTest.kt, app/src/test/java/com/pocketstudio/app/C18t77LearnLeftTest.kt, app/src/test/java/com/pocketstudio/app/C18t77MuteSettingsTest.kt, app/src/test/java/com/pocketstudio/app/C18t77RemixHomeTest.kt, app/src/test/java/com/pocketstudio/app/C18t77SoundFolderTest.kt, app/src/test/java/com/pocketstudio/app/ui/C18t77LeftoversTest.kt, app/src/test/java/com/pocketstudio/app/human/Zone3Round2Test.kt, app/src/test/java/com/pocketstudio/app/ui/GestureBudgetTest.kt
chemin: Remix, retour par « Accueil » puis tableau des pistes | test: C18t77RemixHomeTest#backFromHomeTheBoardIsTheProjectsSong
chemin: Clavier, piste à sample | test: C18t77MuteSettingsTest#aTrackPlayedByASoundFileDoesNotShowTheSynthsSettings
chemin: Clavier, piste 808 | test: C18t77MuteSettingsTest#aTrackPlayedByThe808DoesNotShowTheSynthsSettings
chemin: Rythme, Réglages du pad, pack supprimé | test: C18t77DeletedPackTest#aDeletedPackIsNoLongerOfferedForThePad
chemin: Rythme, Réglages du pad, son illisible | test: C18t77DeletedPackTest#aSoundOfThePadsSheetThatCannotBeReadIsSaid
chemin: Acide, « Suivre » pendant le fill | test: C18t77HeardBarTest#overTheFillThe303ShowsTheBarHeard
chemin: Clavier, vrais instruments, un instrument choisi | test: C18t77ExcerptTest#theExcerptStopsOnceTheInstrumentIsTaken
chemin: Clavier, vrais instruments, feuille fermée | test: C18t77ExcerptTest#theExcerptStopsOnceTheSheetIsClosed
chemin: ■ d'un contrôleur pendant le chargement | test: C18t77ControllerStopTest#theStopOfAControllerForgetsAPlayWaitingForTheSong
chemin: Arrêt par l'horloge d'une autre machine | test: C18t77ControllerStopTest#theStopOfAnotherMachinesClockForgetsAPlayWaitingForTheSong
chemin: Page MIDI quittée pendant l'attente | test: C18t77LearnLeftTest#aKnobTurnedAfterLeavingThePageIsNotTiedForGood
chemin: « Changer le son » de la première piste | test: C18t77SoundFolderTest#theFirstTracksPadOpensOnThePads
chemin: « Automatiser un réglage » | test: C18t77AutomateTrackTest#thePickerOpensOnTheTrackChosenSinceInTheSameTab
chemin: Bulle du Guide, deux onglets de suite | test: C18t77LeftoversTest#aTabTouchedRightAwayTakesTheBubbleAway
chemin: Son du Guide illisible | test: C18t77LeftoversTest#aSoundOfTheGuidesSheetThatCannotBeReadIsSaidOverMyPage
chemin: Son du Guide refusé, feuille ouverte | test: C18t77LeftoversTest#aRefusedSoundIsSaidOverTheOpenSheet
chemin: Son du Guide refusé, feuille fermée | test: C18t77LeftoversTest#aRefusedSoundIsSaidOnThePageOnceTheSheetIsClosed
chemin: Pad Live, « Mes bouts » | test: C18t77LeftoversTest#aPieceChosenInPadLiveIsKnownByItsPadsSound
chemin: Bibliothèque ouverte pour un pad du Live | test: C18t77LeftoversTest#aPieceChosenInTheLibraryForALivePadIsKnownByItsPadsSound
chemin: Pad Live, Choisir un son, Ma bibliothèque | test: C18t77LeftoversTest#theChooserKeepsAllMySoundsWhateverTheFamily
chemin: Pad Live, Choisir un son, icône de chaque son | test: C18t77LeftoversTest#aKickListedUnderTheSnaresKeepsItsOwnLook
chemin: Pads du Live, couleur d'un basson | test: C18t77LeftoversTest#aBassoonsPadIsNotColouredAsABass
corrige: C18-rythme-322 | gravité: moyen
corrige: C18-rythme-339 | gravité: moyen
corrige: C18-rythme-383 | gravité: moyen
corrige: C18-rythme-455 | gravité: moyen
corrige: C18-rythme-168 | gravité: mineur
corrige: C18-rythme-272 | gravité: mineur
corrige: C18-rythme-336 | gravité: mineur
corrige: C18-rythme-416 | gravité: mineur
corrige: C18-rythme-431 | gravité: mineur

## Retour du 2026-12-24 : deux rouges de `GestureBudgetTest`, et un troisième trouvé en chemin
Constat, rejoué sur `6f3fe263` (39 tests, 2 rouges) : `changingATracksSoundFromItsNameIsTwoGestures` et `changingASoundFromTheReadyCardIsTwoTouches`, tous deux « nothing tagged synth_sounds_0 to touch ».
Troisième rouge de la même famille, trouvé en rejouant toutes les classes qui ouvrent une feuille de sons : `Zone3Round2Test#aTracksNewSoundAndItsDeletionAreSaid`, « nothing to touch: « Basses » ».

Cause exacte : le point 416, voulu par la fiche. La piste 1 (« Synthé ») n'était pas cherchée au bon endroit : sans famille connue, sa feuille s'ouvrait sur le premier dossier de la liste, « Basses ». Elle s'ouvre maintenant sur le dossier de la piste, comme pour une piste ajoutée : son nom d'abord, puis ses notes ; sans nom parlant ni note, « Mélodies » (`familyOfTrack`, règle de SONS-47, inchangée). Un son de la bibliothèque déjà posé garde la priorité : la feuille s'ouvre sur son dossier à lui.

L'appli demande-t-elle un geste de plus ? Non pour changer le son : toujours deux touchers, la feuille puis un son du dossier ouvert. Les tests visaient l'ancien dossier. Mais le choix a un prix, à connaître : sur une piste « Synthé » neuve, dont le son n'est à personne, prendre une basse demande maintenant 4 touchers (feuille, ←, « Basses », le son) au lieu de 2, et prendre une mélodie 2 au lieu de 4. C'est l'effet direct de la phrase de 416.

Attentes anciennes remplacées, à cause de 416 :
- `GestureBudgetTest#changingATracksSoundFromItsNameIsTwoGestures` et `#changingASoundFromTheReadyCardIsTwoTouches` : « un son du premier dossier » devient « un son du dossier de la piste ». Le budget reste de 2.
- `Zone3Round2Test#aTracksNewSoundAndItsDeletionAreSaid` : passe par ← avant « Basses ». Rien d'autre n'y change ; il ne compte pas les gestes.

Contre-épreuve : avec l'ancienne ligne d'`AppRoot.kt` remise le temps d'un essai, sans commit, les deux tests corrigés de `GestureBudgetTest` et `C18t77SoundFolderTest#theFirstTracksPadOpensOnThePads` sont rouges.
Aucun fichier de l'appli n'est touché par ce retour, donc aucun des fichiers tenus par d'autres lots.
Pourquoi raté la première fois : ces deux classes n'étaient ni dans mes tests ciblés, ni dans la garde transverse. Proposition au chef : ajouter `GestureBudgetTest` et `Zone3Round2Test` à `scripts/bench/garde-classes.txt` (fichier hors de ma liste).

Tests du retour : 73 classes de l'appli qui ouvrent une feuille de sons, touchent un nom de piste ou comptent les gestes, et celles du lot, jouées en deux fois ; 0 rouge après correction.

À savoir, un précédent : le lot REP-T17-FEUILLES avait déjà ouvert la feuille de la première piste sur « Mélodies », puis l'avait retiré (`53ad2823aa`), parce que sa fiche ne le demandait pas et que ce même test de `Zone3Round2Test` cassait. La fiche de 416 le demande maintenant : ce lot revient donc, exprès, sur ce retrait.

Limites du retour :
- Les deux classes de tests anciennes sont hors des « Fichiers permis » de la fiche ; elles changent sur le message de retour du chef, qui le permet quand le lot a voulu le changement.
- `GestureBudgetTest` calcule le dossier attendu avec `familyOfTrack`, la fonction de l'appli ; « nom muet et sans note = Leads » est fixé en dur ailleurs, dans `TrackSoundFamilyTest#theNameFirstThenTheNotes`. Aucun test ne fixe en dur « première piste « Synthé » neuve = Mélodies ».

Vérifications du retour, sur `b0a8da54` :
- `scripts/bench/garde-transverse.sh` : 0 rouge côté appli ; code de sortie 1 par la ligne « langues », où le seul test rouge est l'hérité `I18nCatalogTest#noTranslationIsLeftUnused`.
- `scripts/bench/selftest.sh` : vert (401 verts, 0 rouge, 0 en quarantaine, 168 sautés).
- `:project-model:test` en entier : pas rejoué, aucun fichier du modèle n'a changé depuis `6f3fe263`.

### Fusion d'`eq/c18t-57a` (0b83f799), code `00cd644ba6df2f20727bab644f676d76c43c421f`
57A, dont ce lot part, a poussé des corrections depuis : fusion propre, sans retouche. Un seul fichier de code commun, `RemixScreen.kt` ; la correction de 322 et la sienne vont ensemble.
- `*C18t77*`, `*C18t57a*`, `C18t69PartSheetTest`, `GestureBudgetTest`, `Zone3Round2Test` et cinq voisins : 0 rouge.
- Garde transverse : 48 classes, 757 tests, VERT ; « langues » rouge par l'hérité ci-dessous.
- `:project-model:test` en entier : 2 150 tests, 1 rouge, `I18nCatalogTest#noTranslationIsLeftUnused` : 15 clés au lieu de 14, la neuve (`c18t_25.json`, les 16 courbes) vient de 57A, qui la dit dans son rapport.
- Self-test du banc : pas rejoué après cette fusion, qui ne change rien dans `scripts/`.
- `eq/c18t-n2` (d96a6464, tête du paquet 50) n'est pas fusionnée : conflit dans `PadLiveScreen.kt`, tenu par C18T-N12.
- Défaut d'avant la fusion, vu dans le code par le relecteur, non rejoué, non corrigé (`RemixScreen.kt` 357 et 369-370) : découpe d'une chanson de la bibliothèque quittée par « Accueil », retour par un autre onglet que Remix, puis « Découper » la même : la découpe pourrait s'ouvrir sur la chanson du projet. Mineur, à prouver par un test rouge d'abord.
