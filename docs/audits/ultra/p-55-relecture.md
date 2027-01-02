# P-55 : relecture neuve

relu : 545c826336ff90fd458b8e2d764ed7ffb56be3d4

Le lot lui-même a été relu sur `e87813a855f00b50d6a8f7e29afa557c2db1a484` (texte d'origine ci-dessous) ; ce qui a suivi (fusion du relais, balayage du tuto) est relu en fin de fichier.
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

## Relais du paquet 57 (relecture neuve de la fusion)

Fusion lue : `c62f115a165a01b8a775d591f06d9e274c4f2cd6`. Relecteur neuf, en lecture seule, sans rejouer de test. Son texte, tel quel (les sha courts d'avant la réfection des messages sont dans `docs/lots/PAQUET-57.md`, à contenu identique) :

> **P-55**
> - Parents f794d8c7ce (= origin/eq/p-55) et ce41f8d425 ; fusion c62f115a16.
> - Vérifié, fusion : refaite par `git merge-tree`, elle ne diffère que par les 3 fichiers de tuto-sweep (voulu) et par le conflit de `garde-classes.txt`. Celui-ci est résolu sans ligne perdue ni doublon.
> - Vérifié, fichiers touchés des deux côtés : textes et listes pris à l'intégration ; `Arrangement.kt` garde l'intégration plus les 5 lignes S-25-3 du lot. Aucun fichier source changé par l'intégration face au lot (`PadLiveScreen`, `CutModel`, `StemBoardScreen`, moteur C++) n'est touché par le lot.
> - Vérifié, i18n (14 langues) : aucune clé en double ajoutée, aucune langue nouvellement manquante. Trois clés « pad %d » retirées par le lot, plus aucun usage.
> - Constats : aucun.
> - Non vérifié : voir la fin.
> - Verdict : 0 bloquant, 0 grave

Ce qu'il dit de commun à tous les relais de son lot de lecture :

> **Non vérifié, pour les cinq**
> - Ni compilation ni test : les accords entre code et tests viennent de la lecture seule.
> - Les diffs C++ du moteur ne sont lus qu'en partie : fin de NoteTrack, Sequencer, SampleInstrument, PlaitsSynth, SoundFontPlayer et StemPlayer non lus en entier. Aucun lot ne touche au moteur ni au JNI.
> - i18n : langues comparées entre elles et à l'intégration, pas chaque `tr(...)` du code aux tables.
> - Fichiers de docs : je n'ai regardé que le côté retenu, pas le contenu.

Verdict : 0 bloquant, 0 grave

## Balayage du tuto du paquet 57 (relecture neuve)

Relecteur neuf, en lecture seule. Son texte, tel quel :

> ## Relecture neuve : relais de P-55 (fusion `c62f115a16`) et balayage du tuto (`ad81707b5a`)
>
> Lecture seule : aucun test, aucun Gradle, aucune écriture. Tête relue : `ad81707b5a060ec19fa9de854e19c9039fbf8414`.
>
> ### Lu
> - Ce qui a changé depuis `e87813a855` hors intégration : `f794d8c7ce` (une ligne « relu : » de `p-55-relecture.md`), la fusion `c62f115a16`, le commit `ad81707b5a` (4 fichiers de textes, aucun code).
> - La sortie brute du robot (`sweep-p55` : `comptes.txt`, `*-meta.txt`, `*.tsv`, des fichiers de `screen/`), le script `tuto-sweep.sh`, les trois XML JUnit du balayage dans `app/build/test-results`.
>
> ### Vérifié : la fusion
> - Comparaison de tous les fichiers des trois arbres : aucun fichier ne diffère des deux parents à la fois. Chaque fichier est, à l'octet près, celui du lot ou celui de l'intégration (230 pris à l'intégration, 137 au lot, parmi ceux qui diffèrent). `git show --cc` ne montre donc aucun mélange.
> - Pour chaque fichier où un seul côté est gardé, la version écartée existe déjà dans l'historique du côté gardé. Seule exception : les fichiers du balayage, voir plus bas. Aucune modification propre à un côté n'est perdue.
> - Conflits rejoués (`--remerge-diff`) : quatre fichiers, aucun de code.
>   - `scripts/bench/garde-classes.txt` : l'intégration contient toutes les lignes du lot plus six (C18t85GelTest, C18t89LimitsTest, CutShelfWiredTest, ShelfUndoTest, BoutStaysUntilPlacedTest, HumanRemixJourneyTest). Aucune ligne manquante des deux côtés, aucun doublon, aucune marque de conflit.
>   - `tuto-sweep/comptes.txt`, `rapport.md`, `screen.tsv` : version de l'intégration (balayage de P-10, 18 textes coupés) gardée, celle du lot (balayage de P-14, 14 textes coupés) écartée. Sans suite : le commit suivant remplace les trois. `text.tsv` et `validation.tsv` étaient identiques des deux côtés.
> - Code de l'appli : les deux côtés ne touchent pas les mêmes fichiers. L'intégration apporte `PadLiveScreen.kt`, `CutModel.kt`, `StemBoardScreen.kt`, le moteur et des tests ; le lot garde ses 15 fichiers d'appli et `Arrangement.kt`. L'appli et ses tests compilent ensemble : le balayage a tourné dessus.
>
> ### Vérifié : le balayage
> - `comptes.txt`, `screen.tsv`, `text.tsv`, `validation.tsv` commités : identiques octet pour octet à la sortie brute. Recoller les `screen/*.tsv` redonne `screen.tsv`.
> - Chiffres exacts : 8 + 5 + 14 = 27 finitions ; 1927 étapes ; 6761 textes ; 15 langues ; 32 cas à l'écran ; aucune ligne « grave ». JUnit : 66 cas, 32 sautés, donc 34 joués, 0 échec, 0 erreur.
> - « Bloqués : 0 » : le robot n'a pas de gravité « bloqué ». Ses familles équivalentes (jamais validée, impasse, plantage) sont notées « grave », et il n'y en a aucune.
> - Commit testé : `c62f115a16` est bien nommé dans `rapport.md:1` et `p-55-rapport.md:7`. Le journal git le montre en tête du dépôt de 02:43:59 à 02:58:49 ; les tests ont tourné de 02:55:53 à 02:58. Cohérent.
> - Comparaison avec P-10 : `text.tsv` et `validation.tsv` identiques ; écran de 18 à 14 lignes, aucune ligne neuve.
>
> ### Défauts
> 1. **Mineur** : `docs/audits/ultra/sieges/petites/controle/tuto-sweep/rapport.md:12`, « quatre textes ne sont plus coupés » est inexact. Les quatre lignes disparues (Pro : allemand pliable 200 %, et allemand, français, japonais téléphone 360 à 100 %) étaient la seconde ligne d'un texte déjà listé dans le même cas. Ces quatre textes restent coupés à l'arrivée sur l'étape ; ils ne le sont plus après « Lire la suite » (`screen/*-screen.txt`). Dire plutôt : « quatre lignes de moins ; les mêmes textes restent coupés à l'arrivée ».
> 2. **Mineur** : même ligne, « certains dessinés quelques points plus bas » est incomplet. Sept le sont (5 ou 6 points), mais le français Pro pliable 200 % est 31 points plus haut (630 → 599).
> 3. **Mineur** : même ligne, la comparaison ne cite que P-10. Le balayage de P-14, que le lot portait avant la fusion, donne un `screen.tsv` identique octet pour octet. Le passage de 18 à 14 ne vient donc pas de P-55 ; le rapport ne le dit pas.
> 4. **Mineur** : `docs/audits/ultra/p-55-rapport.md:164` dit encore « Le balayage du tuto n'était pas demandé : non joué », ce que contredit la ligne 7 ajoutée par ce commit.
> 5. **Mineur** : `docs/audits/ultra/p-55-rapport.md`, section « Conflits des fusions » (vers la ligne 135) : la fusion `c62f115a16` et ses quatre conflits n'y sont pas.
>
> ### Pas pu vérifier
> - Le comportement de l'ensemble fusionné hors balayage : les « Vérifications de fin » du rapport portent sur `eef3a01e44`, avant la fusion. Je n'ai vu aucune preuve de tests P-55, de garde transverse ou de self-test rejoués sur `c62f115a16` ; c'est au pré-vol du paquet de le montrer.
> - Que l'arbre de travail était sans modification pendant le balayage : il est propre maintenant, le journal git ne prouve pas davantage.
> - La position exacte des textes allemands longs : le robot tronque la ligne avant les coordonnées dans `screen.tsv`.
> - Le code du lot P-55 lui-même n'a pas été relu : il est antérieur à `e87813a855`.
>
> Verdict : 0 bloquant, 0 grave
>
> ## Complément : relecture de `545c826336ff90fd458b8e2d764ed7ffb56be3d4`
>
> Lecture seule. Lu : le diff entier (deux fichiers de textes, `p-55-rapport.md` et `tuto-sweep/rapport.md`). Depuis la fusion `c62f115a16`, seuls des textes sous `docs/` ont changé : le « code testé » nommé reste juste. Les quatre fichiers de chiffres du balayage n'ont pas bougé depuis `ad81707b5a`.
>
> 1. **Réglé** : « quatre textes ne sont plus coupés ». Le rapport dit maintenant quatre lignes de moins, et les mêmes textes encore coupés à l'arrivée. Recontrôlé dans `screen/*-screen.txt` : les quatre textes sont bien coupés à l'arrivée, et pas après « Lire la suite ».
> 2. **Réglé en partie, par ma faute** : le déplacement vers le haut du français Pro pliable 200 % (31 points) est écrit et juste. Mais le « sept » plus bas vient de ma relecture, et il est faux : voir le défaut neuf ci-dessous.
> 3. **Réglé** : P-14 est cité. Recontrôlé : `screen.tsv` identique octet pour octet, et `comptes.txt`, `text.tsv`, `validation.tsv` aussi.
> 4. **Réglé** : `p-55-rapport.md:165` dit que le lot n'a pas joué le balayage et que la discussion du paquet 57 l'a joué ensuite sur `c62f115a16`. Plus de contradiction avec la ligne 7.
> 5. **Réglé** : `p-55-rapport.md:139` décrit la fusion `c62f115a16` et ses quatre fichiers en conflit, conformément à ce que montre la fusion rejouée.
>
> ### Défaut neuf
> - **Mineur** (erreur de ma première relecture, recopiée) : `docs/audits/ultra/sieges/petites/controle/tuto-sweep/rapport.md:12`, « sept sont dessinées 5 ou 6 points plus bas » : c'est **six**.
>   - Facile pliable 200 % : allemand 604 → 609, français 568 → 573, hindi 588 → 593, japonais 577 → 583.
>   - Pro pliable 200 % : hindi 624 → 629, japonais 613 → 619.
>   - Des huit autres lignes, une est plus haut (le français Pro pliable 200 %), quatre n'ont pas bougé, et trois (allemand Pro, texte long) n'ont pas de position lisible dans `screen.tsv`, car le robot tronque la ligne.
>   - Correction : remplacer « sept » par « six ». Dans ma première relecture, le défaut 2 est à lire « Six le sont ».
>
> ### Toujours pas vérifié
> - Les quatre lignes disparues sont attribuées à l'état « après Lire la suite » par déduction : je n'ai pas vu la sortie brute du balayage de P-10.
> - Les autres réserves de la première relecture tiennent, en particulier : aucune preuve vue de tests P-55, de garde transverse ou de self-test rejoués après la fusion.
>
> Verdict : 0 bloquant, 0 grave

Verdict : 0 bloquant, 0 grave
