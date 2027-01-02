# Relecture P-49
relu : 7e4b07d0f0b40fd3dd61f6d5be2c06836952fdc7

## Méthode
Un relecteur neuf, en lecture seule, qui n'a écrit ni le code ni les tests et n'a lancé aucun test.
1. Il a relu tout le code et les tests du lot, `fea7a045a..ba38e1f10`. Aucun code n'a changé depuis : seuls des fichiers de `docs/` ont suivi.
2. Il a relu ensuite le rapport, les décisions et les seize dossiers de preuves sur `97a9372e8`. Depuis, seuls ses deux corrections de texte et le mot de gravité des lignes « corrige: » (« mineur », demandé par le pré-vol) ont changé, et la liste « fichiers: » a reçu les six tests ; ces deux retouches n'ont pas été relues.

## Constats sur le code
1. **Mineur**, `CutScreen.kt` (S-39-2) : si l'écoute d'un bout finit d'elle-même juste avant l'appui, le bouton est redevenu « Enlever » et suit la règle hors écoute. ↶ le rattrape. Laissé, au rapport.
2. **Mineur**, `RemixScreen.kt` et `StemBoardScreen.kt` : les relectures à intervalle (500 ms, 200 ms) continuent sans doute quand l'appli passe en arrière-plan ; celle du refus relit des fichiers. Déduit de la lecture, non mesuré. Laissé, au rapport.
3. **Mineur, déjà là avant le lot**, `RemixScreen.kt` : une coupe demandée alors que la liste des chansons est encore vide serait tenue pour traitée. Lu, non rejoué. Laissé, au rapport.
4. **Doute, mineur**, `AnswerPlace.spot` : sur une page très courte, le message peut couvrir l'en-tête jusqu'à « OK » (voulu, écrit dans le code) ; une oscillation en bout de défilement n'est ni prouvée ni vue.
5. **Doute**, `CutModel.sent` / `arrived` : un bout envoyé puis l'appli fermée avant l'arrivée ; l'attente n'est qu'en mémoire. Non vérifié.

## Constats sur les textes
1. **Mineur**, `docs/decisions/p-49.md`, S-42-6 : un glissé horizontal sur la règle fait défiler la chanson, il ne choisit pas un passage. Corrigé.
2. **Mineur**, même fichier, S-46-5 : le cas « au moins les fondus dégagés » manquait. Corrigé.
3. **Mineur** : la preuve du rouge de N-77-1 manquait à `ba38e1f10`. Ajoutée dans `97a9372e8` ; son XML date d'avant la correction.

## Vérifié, bon
- S-39-2 : cocher ne lance pas l'écoute ; le bout entendu est reconnu par piste, début et fin exacts ; les coches des autres se décalent bien.
- S-42-7 : la sélection revient quand le système reprend le geste ; un lever normal n'est pas touché.
- S-coupe-2 : un envoi refusé ne bouge rien. S-33-4, N-77-1 : coches et demande liées à leur chanson.
- S-33-6 : mêmes sources que l'effacement, calcul hors du fil de l'interface, la boucle s'arrête avec le refus.
- Aucun test trouvé qui passerait sans la correction ; les quatre « déjà fait » sont tenus par un test.
- `p_49.json` : 14 langues, mêmes clés, repères intacts, sens juste.
- Côté appli, seuls les quatre fichiers permis changent ; aucun secret ni nom de modèle.

## Rouges constatés
rouge constaté : 74c205a4919f119f32c8b6223429177a3ff8c4c7 : rejoué sur a19b80634b0d01e78c2d56ecd3e136b468d1841a : `P49CutAskTest#turnedAfterAskingForTheModelTheSongsChoiceStillOpens` échoue (5 test(s) rouge(s) sur 6), puis passe sur 74c205a49
rouge constaté : 64d0a8b937ff747f2758c1e0e3705e73176cbecc : rejoué sur 2805872604fdc356d10712d1e1e2ac5274c91011 : `P49CutModelTest#aRefusedSendFromATrackWhoseOwnBarsAreTheSamePutsNothingThere` échoue (1 test(s) rouge(s) sur 2), puis passe sur 64d0a8b93
rouge constaté : f5ca449ec7933fa0fdd524fa6120c1b80ba8daf7 : rejoué sur 5cef829197d6c4946dba3fa37f9bbdf3056a6ef2 : `P49BoardTest#aSlideTakenAwayByThePhoneKeepsTheStretch` échoue (4 test(s) rouge(s) sur 5), puis passe sur f5ca449ec
rouge constaté : 5ace9625970eb9d8a03dfe6d69716c86772c0b0d : rejoué sur a10cb429090c0e7243b26a13afd60d24b6c4236c : `P49CutAskTest#theSameSongCutAgainAfterHomeIsTheOneThatOpens` échoue (1 test(s) rouge(s) sur 2), puis passe sur 5ace96259
rouge constaté : 3b14a2e53778079aa87b80374ce995706c413405 : rejoué sur f4db1e8ff17f43a55a066faf834e9694628ed668 : `P49BinTest#theOpenProjectAndItsOwnCopyFromBeforeAreNamedOnce` échoue (1 test(s) rouge(s) sur 1), puis passe sur 3b14a2e53
rouge constaté : 4d15f8d4a9f38175f8206975d80e3146f81a8a1c : rejoué sur 3a61cd27088e2f963831392f16f3e9601ba5715c : `P49RemixPageTest#theModelsWindowFollowsTheConnection` échoue (2 test(s) rouge(s) sur 2), puis passe sur 4d15f8d4a
rouge constaté : e123b5b345ec4eafc8394da3fcc7624df0004a3d : rejoué sur 18f0655af0794482da0b6ebab743b0c17931deee : `P49RemixPageTest#aTouchAtTheRightEdgeKeepsTheSongInSight` échoue (1 test(s) rouge(s) sur 1), puis passe sur e123b5b34
rouge constaté : b9ca37b50937c25967a03626ab1e42aeabd201e7 : rejoué sur 8b954de3954a32a7d38e1c563cd620b8e2babfbf : `P49BinTest#aRefusalGoesOnceItsReasonHasGone` échoue (1 test(s) rouge(s) sur 1), puis passe sur b9ca37b50
rouge constaté : 18caf1bee03af7ae2fed07c61c3aad9b82c8cf30 : rejoué sur f560e2467b6fcef9aa35e4011bb04d57e84c5619 : `P49BoardTest#slidingUpFromTheRulerMovesThePage` échoue (1 test(s) rouge(s) sur 1), puis passe sur 18caf1bee
rouge constaté : e25b10074ce7daa99f452836a393fd051636ddb8 : rejoué sur 7ffc5516a40edf17787cc369eba5d2afd5644295 : `P49BoardTest#aTrackMutedWhileTheBoardIsOpenSaysSo` échoue (1 test(s) rouge(s) sur 1), puis passe sur e25b10074
rouge constaté : ff697885177c4ebdc68870eb3531553e39b2c495 : rejoué sur 352ee7d81d92d9ce54c677d31aec4d92fac00f51 : `P49BoardTest#everyActionIsReachableUnderAMessageOnAShortPageLargestText` échoue (4 test(s) rouge(s) sur 5), puis passe sur ff6978851
rouge constaté : abf14e1fb0183a88df9c6b78313c2aed40adc284 : rejoué sur 37141c5039f1b9e1665085248f4ecd56b01aeea6 : `P49BoardTest#aMessageLongerThanItsRoomSaysItGoesOn` échoue (1 test(s) rouge(s) sur 2), puis passe sur abf14e1fb
rouge constaté : 28f2c80b562831f543960fe8c50274b2bc1c63d3 : rejoué sur 2b912ccb41d989b48c524a2f44faf0a9479bdf5d : `P49CutModelTest#aBarOfAPassageLookedAtMovedThenPutBackLeavesTheTrackAlone` échoue (2 test(s) rouge(s) sur 2), puis passe sur 28f2c80b5
rouge constaté : f561c6225e09a2d18018a55dad1a56da62bba00a : rejoué sur e203080cfaf70332c9ba17fa2578abce0f428177 : `P49CutModelTest#theFirstPieceOfAVeryShortSongIsOnABeat` échoue (2 test(s) rouge(s) sur 3), puis passe sur f561c6225
rouge constaté : 69a9a411570bc1b9d4f1247eb06f798bc4748297 : rejoué sur 5a22bfe58cad175329a5954f2d935cbe341b99d6 : `P49RemoveHeardTest#thePieceHeardAloneGoesNotTheTickedOne` échoue (2 test(s) rouge(s) sur 3), puis passe sur 69a9a4115
rouge constaté : 466d31d47be07e7f8b08181cb8cadb04952ca60e : rejoué sur f788589fdb8be586b0586b1ac1fbef8b08010387 : `P49RemoveHeardTest#theButtonIsSpokenInFull` échoue (2 test(s) rouge(s) sur 2), puis passe sur 466d31d47

## Pas vérifié
- Le relecteur n'a rejoué aucun test : il a lu les preuves.
- Rien n'a été essayé sur un vrai téléphone (gestes repris par le système, lecture vocale du bouton).
- Les doutes 4 (oscillation) et 5 (doublon).

## Relais du paquet 56 (relecture neuve de la fusion)

Deux relecteurs neufs, en lecture seule, sans rejouer de test.
1. La fusion `5baec2c375` (paquet 56 repris dans la branche) : 0 bloquant, 0 grave ; les deux comportements sont gardés. La fusion `a4d78b364b` n'apporte que des textes (vérifié).
2. Le geste changé de `P49CutAskTest` (`800faecd68`) : 0 bloquant, 0 grave. Les deux tests tomberaient sans la correction (établi par lecture) ; couper le bout en deux est nécessaire au premier, ne pas le couper est nécessaire au second. Mineurs, laissés : rien ne dit dans le second test pourquoi il ne coupe pas ; les commentaires `RemixScreen.kt:354` et `CutModel.kt` (vers 291 et 742) parlent encore de coches posées par la tête de lecture, ce que P-10 a retiré ; comportement ancien : un bout coché puis coupé reste coché à l'écran sans que le projet le garde.
3. La section « Relais du paquet 56 » du rapport, écrite ensuite, n'a pas été relue.

Verdict : 0 bloquant, 0 grave
