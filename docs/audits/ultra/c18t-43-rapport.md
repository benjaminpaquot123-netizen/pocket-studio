# C18T-43 : la coquille de l'appli, ses messages et la bulle du Guide (rapport)

Base : `eq/paquet-47` et les têtes finies nommées par le chef, puis l'intégration `ccr-80af1a1b-mn0wec` (fusion dc48f422e). Branche : `eq/c18t-43`. Tout est « tenté » (pas encore constaté par un testeur neuf). Choix : `docs/decisions/c18t-43.md`.

tests: *C18t43LiveMicTest *C18t43ClockTest *C18t43LearnPadsTest *C18t43TwoChannelsTest *C18t43GuideTest *C18t43NameFieldTest *C18t43NoticeTest *C18t43ShellTest
fichiers: app/src/main/java/com/pocketstudio/app/midi/MidiViewModel.kt app/src/main/java/com/pocketstudio/app/synth/TrackBar.kt app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt app/src/main/java/com/pocketstudio/app/ui/AppSpaces.kt app/src/main/java/com/pocketstudio/app/ui/NameField.kt app/src/test/java/com/pocketstudio/app/live/C18t43LiveMicTest.kt app/src/test/java/com/pocketstudio/app/midi/C18t43ClockTest.kt app/src/test/java/com/pocketstudio/app/midi/C18t43LearnPadsTest.kt app/src/test/java/com/pocketstudio/app/rhythm/C18t43TwoChannelsTest.kt app/src/test/java/com/pocketstudio/app/ui/C18t43GuideTest.kt app/src/test/java/com/pocketstudio/app/ui/C18t43NameFieldTest.kt app/src/test/java/com/pocketstudio/app/ui/C18t43NoticeTest.kt app/src/test/java/com/pocketstudio/app/ui/C18t43ShellTest.kt

Et `project-model/src/main/resources/i18n/*/c18t_43.json` (14 langues, 11 clés).

## Défauts

corrige: V1-017 | gravité: moyen
corrige: V1-074 | gravité: moyen
corrige: V1-006 | gravité: moyen
corrige: V1-095 | gravité: moyen
corrige: V1-063 | gravité: moyen
corrige: V1-019 | gravité: moyen
corrige: V1-093 | gravité: moyen
corrige: V1-072 | gravité: moyen
corrige: C18-notes-12 | gravité: moyen
corrige: C18-live-94 | gravité: moyen
corrige: AIL-04 | gravité: moyen
corrige: V1-165 | gravité: mineur
corrige: V1-135 | gravité: mineur
corrige: V1-164 | gravité: mineur
corrige: V1-160 | gravité: mineur
corrige: V1-169 | gravité: mineur
corrige: V1-235 | gravité: mineur
corrige: AIL-02 | gravité: mineur
corrige: AIL-19 | gravité: mineur

Phrases d'acceptation :

- V1-017 : « Mélodie écrite » s'affiche : l'Acid 303 et « Génère-moi un pattern » restent visibles et touchables. (C18t43NoticeTest#theWrittenMelodysMessageCoversNoButton)
- V1-074 : « La chanson dépasse… » s'affiche : « Début », « Refrain » et « Découper » restent touchables. (C18t43NoticeTest#theSongIsTooLongMessageCoversNoPart, #theSongIsTooLongMessageCoversNoPartInTheModeSimple ; RemixNoticeOverBarsTest reste vert)
- V1-006 : « J'ajoute un favori : le message laisse les touches libres et « Compris » le ferme du premier coup. » (C18t43NoticeTest#aFavoritesMessageLeavesTheKeysFreeAndGoesAtTheFirstTouch)
- V1-095 : « En Pro, je touche l'onglet « Plus » : son menu s'ouvre, même si j'avais laissé une page de réglages ouverte. » (C18t43ShellTest#plusOpensItsMenuAfterAPageLeftOpen)
- V1-063 : « La bulle « Le réglage est ici » s'affiche : « Nouvelle prise » et « Fichier son » restent visibles et touchables. » (C18t43GuideTest#theBubbleLeavesTheMicrophonesButtonsFree : les deux boutons mesurés à l'écran, entiers ; #theBubbleWaitsForMeAndGoesWithThePage : la bulle ne part plus à l'horloge, le voile sombre si)
- V1-019 : « Je touche « + » sur un pad vide de Pad Live : « Enregistrer ma voix » est proposé. » (C18t43ShellTest#anEmptyPadOffersMyVoice)
- V1-093 : « En mode Simple, j'ouvre une piste : je choisis les parties où elle joue, ou un mot m'envoie vers le mode Pro. » (C18t43ShellTest#aTracksSheetSaysWhereItsPartsAreChosen ; c'est le mot vers le Pro qui a été choisi)
- V1-072 : « Depuis Partager, j'ouvre « Mes pistes » : la voix y est, ou un message dit où la trouver. » (C18t43ShellTest#mesPistesSaysWhereTheRemixsVoiceIs ; témoin #controlWithoutARemixMesPistesSaysNothingMore)
- C18-notes-12 : « si je quitte la page pendant l'apprentissage, mon clavier joue. » (C18t43LearnPadsTest#leavingThePageGivesTheKeysBack, #leavingThePageKeepsThePadsLearntBefore ; témoin #witnessDoneGivesTheKeysBack)
- C18-live-94 : « Si je refuse le micro, l'appli me dit pourquoi rien ne s'enregistre et comment l'autoriser. » (C18t43LiveMicTest#refusedThePageSaysSo ; témoin #grantedTheCellRecords)
- V1-165 : « Dans Voix, je touche ● : « Que veux-tu enregistrer ? » s'affiche, ou l'écran annonce clairement le micro avant de partir. » (C18t43ShellTest#recordAsksInTheVoicePageToo en Simple, #theProsVoicePageSaysTheDotIsTheMicrophones en Pro)
- V1-135 : « J'ajoute « Acid 303 » alors qu'elle existe : un message dit qu'elle est déjà là, et sa page s'ouvre. » (C18t43ShellTest#addingThe303ThatIsThereSaysSo)
- V1-164 : « Un seul tambour joue : la liste des pistes dit lequel est écouté seul. » (C18t43ShellTest#theListSaysWhichDrumIsHeardAlone)
- V1-160 : « J'ouvre la fiche de la batterie : une ligne explique pourquoi on ne peut ni la renommer ni la supprimer. » (C18t43ShellTest#theDrumsSheetSaysWhyItsNameIsFixed)
- V1-169 : « Dans Clavier, je ferme le panneau du son d'un pad : je reste dans Clavier. » (C18t43GuideTest#closingAPadsSheetLeavesMeInTheKeys)
- V1-235 : « Je touche « Renommer » : le curseur est dans le champ et le clavier s'ouvre. » **Tenue pour les pistes d'instrument seulement** (voir « Non pris »). (C18t43NameFieldTest#theFieldThatTakesTheCursorAsksForTheKeyboard, C18t43ShellTest#renamingATrackPutsTheCursorInTheField ; témoin C18t43NameFieldTest#controlAFieldThatWaitsAsksForNothing)
- AIL-02 : « Je supprime une piste pendant qu'elle enregistre : ma prise n'est pas perdue sans qu'on me le demande. » (C18t43ShellTest#aTrackThatRecordsIsNotDeletedWithoutAQuestion, #theQuestionGoesWithItsTake ; témoin #controlATrackAtRestIsDeletedAtOnce)
- AIL-04 : « Gamme verrouillée, je joue la même touche hors gamme sur deux canaux MIDI puis je lâche les deux : plus rien ne sonne. » (C18t43TwoChannelsTest#aKeyOnTwoChannelsIsLetGoUnderTheScaleLock ; témoin #controlAKeyOnTwoChannelsIsLetGo)
- AIL-19 : « Je coupe puis remets « Suivre l'horloge » : le morceau reprend le tempo de l'horloge. » (C18t43ClockTest#theClockFollowedAgainGivesTheSongItsTempoAgain ; témoin #controlTheClockGivesTheSongItsTempo)

## Déjà fait

- V1-125 : « Je lis la visite : elle place ⋮ là où il est et cite seulement ce que son menu contient. » : C18t43ShellTest#theVisitSaysTheMenuWhereItIsWithWhatItHolds, vert d'emblée.

## Chemins

chemin: Sons, Acid 303, message « Mélodie écrite » | test: C18t43NoticeTest#theWrittenMelodysMessageCoversNoButton
chemin: Mon morceau en Simple, message « La chanson dépasse… » | test: C18t43NoticeTest#theSongIsTooLongMessageCoversNoPartInTheModeSimple
chemin: Clavier, favori ajouté, « Compris » | test: C18t43NoticeTest#aFavoritesMessageLeavesTheKeysFreeAndGoesAtTheFirstTouch
chemin: Pro, page de réglages laissée ouverte, onglet « Plus » | test: C18t43ShellTest#plusOpensItsMenuAfterAPageLeftOpen
chemin: Guide, « Enregistre ta voix », bulle dans Voix | test: C18t43GuideTest#theBubbleLeavesTheMicrophonesButtonsFree
chemin: Guide, fiche du son d'un pad fermée dans Clavier | test: C18t43GuideTest#closingAPadsSheetLeavesMeInTheKeys
chemin: Pad Live, « + » d'un pad vide, « Enregistrer ma voix » | test: C18t43ShellTest#anEmptyPadOffersMyVoice
chemin: Simple, fiche d'une piste, parties, passage en Pro | test: C18t43ShellTest#aTracksSheetSaysWhereItsPartsAreChosen
chemin: Partager, « Mes pistes » d'un remix | test: C18t43ShellTest#mesPistesSaysWhereTheRemixsVoiceIs
chemin: Contrôleur MIDI, apprentissage des pads, page quittée | test: C18t43LearnPadsTest#leavingThePageGivesTheKeysBack
chemin: Live, case micro, permission refusée | test: C18t43LiveMicTest#refusedThePageSaysSo
chemin: Simple, Voix, ● du haut | test: C18t43ShellTest#recordAsksInTheVoicePageToo
chemin: Pro, Voix, ligne qui annonce le micro | test: C18t43ShellTest#theProsVoicePageSaysTheDotIsTheMicrophones
chemin: Ajouter une piste, Acid 303 déjà là | test: C18t43ShellTest#addingThe303ThatIsThereSaysSo
chemin: Liste des pistes, un tambour en solo | test: C18t43ShellTest#theListSaysWhichDrumIsHeardAlone
chemin: Fiche de la batterie | test: C18t43ShellTest#theDrumsSheetSaysWhyItsNameIsFixed
chemin: Fiche d'une piste, « Renommer » | test: C18t43ShellTest#renamingATrackPutsTheCursorInTheField
chemin: Piste qui enregistre, supprimer | test: C18t43ShellTest#aTrackThatRecordsIsNotDeletedWithoutAQuestion
chemin: Guide, bulle attendue 12 s, puis page changée | test: C18t43GuideTest#theBubbleWaitsForMeAndGoesWithThePage
chemin: Guide, réglage montré, lumière revenue après 8 s | test: C18t43GuideTest#theLightComesBackWhileIWork
chemin: Guide rouvert, même réglage demandé une deuxième fois | test: C18t43GuideTest#askedTwiceTheControlIsLitTwice
chemin: Guide, fiche du son d'un pad ouverte dans Clavier, sons de mes packs | test: C18t43GuideTest#aPadsSheetOverTheKeysOffersMyPacks
chemin: Question « Cette piste enregistre », prise finie d'elle-même | test: C18t43ShellTest#theQuestionGoesWithItsTake
chemin: Apprentissage des pads quitté, pads appris avant | test: C18t43LearnPadsTest#leavingThePageKeepsThePadsLearntBefore

## Preuves

- Rouges avant : bd82f0904, 1e94f0b00, 3de6e87e1, 22b6dca4e (constats de la première relecture), 20257094d et 06779e619 (voile sombre, constat de la deuxième), fe897fd09 (bulle gardée quand on rouvre le Guide, constat de la troisième), 6e8a86568 (packs oubliés par la fiche de pad du Guide, constat de la quatrième ; d93bfb9a8 est un premier essai de ce test, rouge pour une mauvaise raison). Verts après : e84be050b, b86eca825, 9331984cd, b33bca740, 813076194, 7a0844eb4, e6643ab4e.
- Captures regardées (jamais commitées), 360 x 800 : « Mélodie écrite », « La chanson dépasse », Voix en Pro, et la bulle du Guide sur « Ma voix ». Sur cette dernière, une première version du test était verte alors que les deux boutons étaient hors de l'écran : le test mesure maintenant leur place.
- Sur e6643ab4e (code final) : garde transverse entière (48 classes, 757 tests, 7 min) : appli verte, ligne « langues » rouge par le seul rouge hérité ci-dessous ; `:project-model:test` entier (1 971 tests) : 1 rouge, hérité ; les 36 tests du lot verts ; anciens tests des écrans touchés et de tout `app/midi` avec ceux du lot : 197 tests, 0 rouge, 1 sauté connu (Tour10L5NoticeScreenTest#drive, un siège).
- Rouge hérité, non réparé (hors fichiers) : I18nCatalogTest#noTranslationIsLeftUnused (12 clés de home, rhythm, audio, mixer, record, padlive, ultra1z1 et ultra2z5 ; aucune de ce lot).

## Non pris

- V1-235, reste : « Renommer la piste » d'une voix (`AudioTracksScreen.kt:509`) n'ouvre pas le clavier : le champ n'y demande pas le curseur, et ce fichier est interdit au lot. À ajouter : `autoFocus = true`. Mêmes champs à regarder : `AudioTracksScreen.kt:478`, `PadModes.kt:123`, `ProjectsScreen.kt:288` et `:311`, `NewProjectPage.kt:276`, `SessionScreen.kt:1541` (peut-être voulu).

## À signaler

- Le voile sombre du Guide s'éteint seul après 8 s, la bulle reste : le test mesure la lumière dessinée (C18t43GuideTest#theLightComesBackWhileIWork).
- La bulle part à « Compris », à Retour, en changeant de page (frise et pads live en plein écran, Voix vers Remix compris) ou en rouvrant le Guide ; le même réglage demandé deux fois se rallume (C18t43GuideTest#askedTwiceTheControlIsLitTwice). Frise, pads live et Remix : même mécanisme, sans test à eux. Un onglet touché dans les 600 ms après l'arrivée de la bulle la laisse sur la nouvelle page, jusqu'à « Compris ».
- Limites des tests : V1-074 prouve que rien de touchable n'est sous le message, sans chercher « Début », « Refrain » et « Découper » par leur nom ; V1-017 vérifie « Génère-moi un pattern » de la même façon ; V1-063 mesure « Enregistrer » et « Fichier son » (pas de bouton nommé « Nouvelle prise » dans ce cas) ; V1-074 et V1-017 en portrait 360 x 800 seulement ; C18-live-94 ne vérifie pas l'ouverture des réglages du téléphone.
- V1-135 : une 303 présente mais sans aucun pas n'affiche pas le message.
- Non mesuré : téléphone couché et grande police avec un message et la bulle (les tests sont en portrait).
- Un message affiché en même temps que la bulle du Guide la couvre (rare).
- « Enregistrer ma voix » depuis un pad (vide ou plein) mène à la page Voix : rien ne dit que la prise n'ira pas sur le pad.
- V1-072 est prouvé en ouvrant « Mes pistes » directement, sans passer par Partager ; V1-235 n'est pas prouvé dans la fenêtre de `TrackBar.kt`.
- Le clavier du téléphone est un contrôleur factice en test : à constater sur un vrai téléphone.
- Clés orphelines : aucune de ce lot.
