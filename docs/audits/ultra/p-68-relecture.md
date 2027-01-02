# Relecture P-68
relu : 807efb2a7885966aeb012c65b2fbd4663511ed89

## Méthode
Trois relecteurs neufs, en lecture seule ; aucun n'a écrit les textes ni les tests, aucun n'a lancé de test.
1. Le premier a relu `caaf86ef6..23108a9e3` : les 299 textes changés, les tests, la liste des défauts et le brouillon du rapport.
2. Le second a relu la suite, `23108a9e3..1077fd045` (les corrections demandées par le premier), et les huit dossiers de preuves.
3. Le troisième a relu le rapport et ses chiffres sur `0a670b023` (depuis 1077fd045, seuls des fichiers de `docs/audits/ultra/` changent). Ses remarques ont ensuite été portées au rapport, dans le commit nommé en tête ; cette dernière retouche, du texte de rapport seulement, n'a pas été relue une seconde fois.

## Constats du premier passage
1. **Moyen**, `hi/tuto_hiphop` : « अंतरा » au cas direct devant une postposition (4 textes). Corrigé dans 1077fd045.
2. **Mineur**, `hi/tuto_bass` : « मुखड़ा वाला ». Corrigé dans 1077fd045, le test cherche maintenant aussi « वाला ».
3. **Mineur, doute**, `hi/tuto_hiphop` : « हर मुखड़ा 8 के… », peut-être juste (c'est le sujet). Laissé.
4. **Mineur**, `ar/mots_simples` : « Fill » et « Fills » ne se disaient plus pareil, à cause du lot. Corrigé dans 1077fd045.
5. **Mineur**, `ar/tuto_bass` : « هي من تحمل ». Corrigé (« هي التي تحمل »), sans assertion propre.
6. **Mineur**, `ar/tuto_bass` : « La nappe d'intro ». Corrigé dans 1077fd045.
7. **Mineur**, `ar/fin8` et `ar/masterpro` : « mix » et « mixeur » ont encore un autre mot. Non pris, au rapport (point 8).
8. **Mineur, ancien**, `ar/tuto_techno` : accord de « مقدمة خفيف ومنتظم ». Non pris, au rapport (point 9).
9. **Doutes** : « Bez fade-in / Bez fade-out » non décliné en polonais ; en turc, « kanal » sert pour la piste et pour le canal MIDI (« Boş kanal bulunamayan MIDI kanalları »), conforme au bouton « Piste » mais ambigu. Laissés.
10. **Tests** : P68DossiersTest vérifie surtout l'absence du mot anglais, pas un nom unique ; P68PhrasesTest ne vérifie « toucher » qu'en japonais ; P68DejaFaitTest vérifie trois formes arabes distinctes, pas leur accord. Laissés.

## Constats du second passage
1. **Mineur** : cinq tournures hindi du tuto encore au cas direct (« अंतरा जैसा », « मुखड़ा जितने », « मुखड़ा और अंतरे में »). Non pris, au rapport (point 6).
2. **Mineur** : la même faute hors du tuto (`guide`, `model`, `home`, `nav`, `learn`), environ 51 cas. Non pris, au rapport (point 6).
3. **Mineur** : `ar/tuto`, « Créer la piste Nappe » dit encore « الباد » (zone interdite). Au rapport (point 3).
4. **Mineur** : le rouge du huitième dossier s'arrête à l'assertion hindi ; les assertions arabes du même test n'ont pas été vues rouges à part.

## Constats du troisième passage
1. **Moyen** : le rapport ne disait le pré-vol RECALÉ que pour le siège du tuto. Complété.
2. **Mineur** : les comptes 2638 et 112 tests ne sont pas dans les journaux gardés (lus dans les XML JUnit, écrasés depuis).
3. **Mineur** : « 1208 écarts » du juge du chantier non dit. Ajouté.
4. **Mineur** : `ja/t18_17` dit encore « 種類 » pour les familles. Ajouté au rapport, laissé.
5. **Mineur** : `hi/nav` manquait aux cas de « अंतरा ». Ajouté.
6. **Mineur** : deux fichiers en double dans « fichiers: ». Corrigé.

## Vérifié, bon
- JSON valides, mêmes clés dans le même ordre, mêmes %s et %d, guillemets et retours à la ligne ; aucune clé traduite de deux façons entre zones, hors `mots_simples`.
- 69 citations de boutons dans les textes changés portent le mot du bouton.
- Aucune zone interdite, aucun code de l'appli, aucun secret, chanson ou nom de modèle.
- Le revert ramène exactement l'arbre du rouge ; le résultat net est propre.

## Rouges constatés
rouge constaté : 5fa6fa5190ca073b102e03cc14b261230e899552 : rejoué sur 8a046749c42b371cfd6a57ceade0e622bb2847d7 : `P68BoutonsTest#theSentencesNameTheButtonTheyQuote` échoue (2 test(s) rouge(s) sur 2), puis passe sur 5fa6fa519
rouge constaté : cdea03b0f963d588d6b02af4c6d7d51cdfacc643 : rejoué sur 22c98291d0b84087f31c6508b8056283780b7d06 : `P68FonduTest#aFadeHasOneWordInItalianPolishTurkishAndArabic` échoue (2 test(s) rouge(s) sur 2), puis passe sur cdea03b0f
rouge constaté : bf0b5b7fa5437be7d7d0d10ea688d8563c531385 : rejoué sur b79d728304c77fb2b131ba666c0cb1ab1a037014 : `P68BoucleArabeTest#theLoopIsNeverTheRepetition` échoue (2 test(s) rouge(s) sur 2), puis passe sur bf0b5b7fa
rouge constaté : ad3ad330bc0f2832a808dce425c6f40c6b7f885a : rejoué sur ddf4cb944e088258cc529eb97992f4f3024a2a27 : `P68MotsMusiqueTest#theArabicMixIsTheTabsWord` échoue (6 test(s) rouge(s) sur 6), puis passe sur ad3ad330b
rouge constaté : 486a42f4d3a2f5c878990185a3319aa815448ba2 : rejoué sur d5b5ffe9017e59f9009da61d85385ba8535aee00 : `P68DossiersTest#theFoldersHaveOneNameInArabicIndonesianAndItalian` échoue (2 test(s) rouge(s) sur 2), puis passe sur 486a42f4d
rouge constaté : f7272a7c17845ccc69118b9b7a09fa42c49143b3 : rejoué sur 46ef51960807a98f28b39b0bf7455ed8dda63590 : `P68PhrasesTest#theGermanCopySentencesHaveOneVerb` échoue (5 test(s) rouge(s) sur 5), puis passe sur f7272a7c1
rouge constaté : 7c03958f9815c97f728ce21da48e324eb1808bc3 : rejoué sur 6b97dd388af9197cfbb687a894a8ee7f23c8fb81 : `P68RecetteHindiTest#theHindiMilestoneSaysWhatTheFrenchOneSays` échoue (1 test(s) rouge(s) sur 1), puis passe sur 7c03958f9
rouge constaté : 1077fd0454ffbb605453d5ac396f5a09f929c907 : rejoué sur e3b519f190304a10c3e4d3cb871f72af0f58ac76 : `P68PhrasesTest#theHindiVerseAndTheArabicFillReadWell` échoue (1 test(s) rouge(s) sur 6), puis passe sur 1077fd045

## Anciens tests changés
- `Tour6LanguagesTest` : deux valeurs attendues (« Regrabar… »), pas affaibli.
- `Tour6TutoForeignWordsTest` : admet « Pad » dans un titre de chapitre, en chinois seulement, le mot de l'appli pour la nappe (S-mots-2).

## Pas vérifié
- Aucun relecteur n'est de langue maternelle ; les tournures arabes et hindi méritent un œil natif.
- Rien vu à l'écran : la largeur de « حشوة طبول », « الخلفية الهادئة للمقدمة » et des autres textes plus longs n'est pas contrôlée.

## Relais du paquet 56 (relecture neuve de la fusion)

Deux relecteurs neufs, en lecture seule, sans rejouer de test.
1. La fusion `ca301f5a6b` (paquet 56 repris dans la branche) : 0 bloquant, 0 grave ; les textes de P-42 et `garde-classes.txt` sont gardés des deux côtés.
2. Les papiers du relais et le balayage du tuto, sur `06c3112657` : 0 bloquant, 0 grave, 2 mineurs (le nombre de textes déplacés à l'écran, deux classes de `:project-model` rangées sous « appli »). Corrigés dans le commit nommé en tête, selon ses mots ; cette retouche n'a pas été relue. Il n'a pas pu revérifier le « 0 sauté » des 31 tests, dont les XML ont été remplacés par ceux du balayage.
3. Ajouté ensuite, à la demande du pré-vol, sans être relu : `garde-classes.txt` dans la liste « fichiers: » du rapport, avec sa raison.

Verdict : 0 bloquant, 0 grave
