# P-55 : relecture neuve

relu : 81274735c270d62c4fab42302538a8d4cb6a4d7b
Faite par un lecteur neuf, en lecture seule, en trois passes : le lot entier sur `072c0f3576`, puis les corrections jusqu'à `723d89c938`, puis `eef3a01e44`. Après, seul le rapport a changé : aucun code. Les rouges ont été joués par le correcteur ; le lecteur a lu les preuves et vérifié les parents, sans rejouer les tests.

## Trouvailles, toutes mineures
1. S-36-1, l'écran sautait sur la partie suivante puis revenait : corrigé, `2e4c45a1cc`.
2. S-36-1, deux doigts posés : corrigé, `2e4c45a1cc`.
3. S-74-5, autre outil entre deux « Recaler » : corrigé pour « Inverser » et « Découper », `bf3dc6acf2`. Reste « Normaliser » (`rhythm/RvmAudioTracks.kt:147`, absent de la fiche) : là, la phrase n'est pas tenue, point laissé 3.
4. `TempoFits`, deux fils sur la même table : corrigé, `893bd30ed8`, sans test rouge (course non rejouable). La table `origins` n'est jamais vidée : quelques noms en mémoire, aucun son.
5. S-live-1, des messages ailleurs disent encore « Live › Pads » : fichiers absents de la fiche, point laissé 6.
6. S-78-3, trait de courbe à cheval sur deux parties : hors de la phrase, point laissé 7.
7. Preuve de `6d243301aa` : l'un des trois échecs est sans message. Le rouge est réel.
8. S-36-1, doigt levé sans coup dans un morceau qui recommence, l'écran ne suivait plus (né de la correction 1) : corrigé, `d3d80e7e45`.

## Vérifié
19 phrases relues ; 4 « déjà fait » prouvés ; 5 partiels déclarés. Annulation, 14 langues, fichiers de la fiche, anciens tests changés avec leur phrase, aucun lien symbolique, son ni secret.

## Rouges constatés
rouge constaté : ae598dc55f5d4f085635d0eaa77d5b1ad6056fb5 : rejoué sur 7baef57f47936a89601d0cae8bdc9f95037e574b : 3 tests, 2 rouges, un seul ↶ ne défait pas tout : [0, 2, 3, 1] au lieu de [0, 1, 2, 3] pour le déplacement, « Pont 1 » reste pour le renommage
rouge constaté : 7faad3efabf93a2c80847d00852637bd8e7806cf : rejoué sur c8f63078a84b03408aa618044cc02c7d49031638 : 1 test, 1 rouge, les deux Refrains ont le même message « « Batterie » ne joue plus dans « A · Refrain ». »
rouge constaté : 219ba535fa595b53ef72fdb4044c5b68e2bf581b : rejoué sur 33a72f824093ec5bb025fcbeb23676795718deee : 2 tests, 1 rouge, « the two sheets read the same »
rouge constaté : 21d68f3309fd2db31e6349491a67926d2b105e69 : rejoué sur 60545e032835e5dc86b924174d973f92a84fb0e6 : 2 tests, 2 rouges, partie entendue attendue 1, trouvée 0 (mesure) et -1 (courbe)
rouge constaté : 5bd905be408bd640c446d1ba381ac437b1cd0f8e : rejoué sur 3db09cb33e27f22e495c42edc3cf657056ac9c45 : 3 tests, 1 rouge, « the hit is in the part it was begun on »
rouge constaté : 51464fee621cbd06147d743448d28c4ece496f50 : rejoué sur 4dd2c1965ab9c9018f292c1eba102e95055b8b34 : 2 tests, 1 rouge, avance attendue -125.0 ms, trouvée 0.0
rouge constaté : b6fc80a6cfa179687036abc5f5cfbf7d639c746a : rejoué sur c538815a8924d73db4b1ab3ce7cdfe1e95de886a : 1 test, 1 rouge, le son donné au second Recaler a 192000 au lieu de 230400
rouge constaté : 044ca0f5ab25021129b4eada1095cbb8561cd1b0 : rejoué sur a9bd9dc27c00133a66e72d16e0399f055382a002 : 1 test, 1 rouge, « nothing says the recording runs »
rouge constaté : 6d243301aa04cfab8e5fc815fb9a7d6679291023 : rejoué sur ce153ed4bdfc0c7768d87ad90872fe1ea781915a : 4 tests en 2 classes, 3 rouges, le pad n'est pas nommé par sa page (le troisième échec est sans message)
rouge constaté : e5703b4d89e076a2a4262172e7a979b551b239d0 : rejoué sur 575e4e61858df2623acbe61fb13cbabe30539054 : 1 test, 1 rouge, en néerlandais Basse (Bas) et Voix (Zang) changent de couleur
rouge constaté : e8f6b535aa4b783abf0f611f605949275299d78c : rejoué sur 7cb013a5d471e3b6079c664da30f1a0b75d45d60 : 1 test, 1 rouge, attendu (k.wav, 0.5), trouvé le son du pack à 1.0
rouge constaté : 91d4c1452d3d3874c917ac6744c3f7672dbbee07 : rejoué sur 93efdaffc76d4a9c32b2813a490b8ce0e15802ed : 2 tests, 1 rouge, la couleur du pad change après un nouveau nom
rouge constaté : c9e92257a6d76e06c2cb45bfcc321b76469c67e8 : rejoué sur 1cb8130831e1da50ea5c5165e53f3ec6f175dcdf : 2 tests, 2 rouges, les mots de l'onglet et le titre de la scène sont absents (attendu 1, trouvé 0)
rouge constaté : 3414c55a8ea759194752534d76b4742731c98037 : rejoué sur 76ea927330cb6b9242c4f335d9c61300306a9579 : 1 test, 1 rouge, « master_gain » n'est pas affiché
rouge constaté : b7e9b0da3cabd1cd04e4cfbc992a96fb551d18f1 : rejoué sur 8053e4fd26e80b1fee952ae39f4fcf66f661a3b8 : 4 tests, 2 rouges, la ligne « Tu recevras… » finit à « Ma batterie. » et la voix muette est encore citée ([Batterie, Voix])
rouge constaté : 9e8eb0b1bb1261a16c77c50b93d1efb5ae6dde2f : rejoué sur cd41b4f9b90be12a9ca914b74011067b6826b9d8 : 4 tests, 2 rouges, le pied du « m » est à 149 contre 146 (petit téléphone) et à 155 contre 145 (grand texte)
rouge constaté : 5dd8879cc6ac24340358940d4e3f5715d0a8d721 : rejoué sur f57859a9191b389fa9c7cc5956644879cfa15a2d : 1 test, 1 rouge, « the third pad by its page expected:<1> but was:<0> »
rouge constaté : 2e4c45a1cc9a09fc23ebc9ca1c54a1a088110b73 : rejoué sur a645aa1dd4468f0db528a1c26bbf15e809868138 : 5 tests, 2 rouges, « the parts shown since expected:<[0]> but was:<[1, 0]> » et « both up expected:<1> but was:<0> »
rouge constaté : bf3dc6acf25a922ab0863901dd133fddb7201dc0 : rejoué sur 4c6d48531447367072600b269b00aeb63401e185 : 2 tests, 1 rouge, « stretched from the sound as recorded » (après Inverser et Découper ; Normaliser n'est pas couvert)
rouge constaté : d3d80e7e456dc0b129d298318d4f8e504b4bdf7d : rejoué sur c1c5eab613fad01ce79002ba54c3db68e6d5935d : 6 tests, 1 rouge, aFingerLetGoInALoopedSongTheScreensFollowAgain « is shown expected:<1> but was:<0> »

Verdict : 0 bloquant, 0 grave
