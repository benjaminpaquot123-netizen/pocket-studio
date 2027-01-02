# P-24 : relecture neuve

relu : 5bcc81cb3e8bfd0f096429b6eca9d07e81f715d9
Faite par cinq lecteurs neufs, en lecture seule : le lot entier, puis ses corrections (trois passages, le dernier sur `7c050b41cf`), puis les tests renforcés (`fcfb63fd06`) et le rapport (`c348ab294f`). Après eux, vérifié par l'auteur et par aucun lecteur neuf : un libellé de test (`717f385ef3`) et trois formulations du rapport, demandés par le dernier lecteur. Dernier code de l'appli : `e04dcb3c3d`.

## Trouvailles
1. Premier passage : 11 trouvailles, toutes traitées (corrigées, ou dites dans le rapport).
2. Deuxième passage : 5 mineurs. Laissé et dit dans le rapport : la crête d'une prise stéréo (C18-rythme-374). Corrigés : le mot après « Volume au max », celui de la dernière note, deux « déjà fait » à déclarer, la preuve de V2-251.
3. Troisième passage : 3 mineurs. « Elle ne sature plus » dit à une prise qui ne saturait pas, corrigé par `e04dcb3c3d` ; une ligne de décision inexacte et un mot néerlandais, corrigés.
4. Quatrième passage : 4 mineurs, tous sur la force des tests. Corrigés par `fcfb63fd06` ; les deux tests neufs rougissent quand leur ligne est retirée.
5. Cinquième passage : 3 mineurs de formulation (un libellé de test, deux phrases du rapport). Corrigés.

## Rouges constatés
rouge constaté : b943dfc6c4e385889c5590570887f4bb8d6f4414 : rejoué sur 3a27241558e324cec18cda9330b053578054baca : 3 tests, 3 rouges, java.lang.AssertionError: the bar sung again beside the other: 0.56179786
rouge constaté : 5e96955136eb1490c681c448c6312a6442fae5fe : rejoué sur fca536362f375fd2e63afb8e3537bb3877ba7318 : 3 tests, 1 rouge, java.lang.AssertionError: nothing says the pack failed any more: « »
rouge constaté : fa057afe4399c00a10ecfa6a2c031ce8f6b5459a : rejoué sur 7a39a13b15a4f5d1fbc981f9558950efe3aaa8d2 : 3 tests, 2 rouges, java.lang.AssertionError: the pass sounding is cut
rouge constaté : a9b4af526439724b5b72fdbff8a1e86386199216 : rejoué sur a0b1773614e68da29bf97f8f6d36056072c9ebf4 : 2 tests, 2 rouges, java.lang.AssertionError: nothing says the take changed
rouge constaté : 6545d90d72ec595ed97dff5514e1ad78454e71b1 : rejoué sur 2a50c0d47301576ba9cb734f82edf3c30ad3fa36 : 2 tests, 1 rouge, java.lang.AssertionError: « null »
rouge constaté : a5de8e043076dfda80a0ba735252d53fb5946d85 : rejoué sur 310c6ebb496ac8247b4701d983a879621564900e : 2 tests, 2 rouges, java.lang.AssertionError: « Normaliser » at DpRect(left=215.0.dp, top=519.0.dp, right=343.0.dp, bottom=559.0.dp)
rouge constaté : 0ceffdb26e00965e85951aef8e3a6f97c7cb1162 : rejoué sur 3fc20fa690511597b24dcc559d84ee8e39ca2246 : 10 tests, 6 rouges, java.lang.AssertionError: control: 2 lit
rouge constaté : 6561d47c10bf92208f1d451931cad14dd121dfae : rejoué sur 6c18df62d51c5b39796a5208d3ab8ea6e279a6b8 : 13 tests, 1 rouge, java.lang.AssertionError: Failed: assertExists. Reason: Expected exactly '1' node but could not find any node that satisfies: (Text + InputText + EditableText contains 'V
rouge constaté : 0028e57e7204a09214cd12638bd8fe48b5ec06d9 : rejoué sur 6806f80da023016903235c00a38b0f64402795bf : 16 tests, 1 rouge, java.lang.AssertionError: Failed: assertExists. Reason: Expected exactly '1' node but could not find any node that satisfies: (TestTag = 'audio_kept_0')
rouge constaté : 3111758959afc16128f6aab6f8f266bda3b728f6 : rejoué sur eb9a9bfbe41fbddce2ae37f994068345f1cb5230 : 18 tests, 1 rouge, java.lang.AssertionError: Failed: assertExists. Reason: Expected exactly '1' node but could not find any node that satisfies: (TestTag = 'audio_stretched_0')
rouge constaté : a4bfbd55015d4b6bfdc5cbdba658183bdc59c7d1 : rejoué sur da8678f0ded548409d85d75ce84d0d1594ffb03e : 2 tests, 2 rouges, java.lang.AssertionError: the lines start at [14.299999, 0.0] expected:<14.299999> but was:<0.0>
rouge constaté : 0b094466733e1daa56a6a49cffad39912787ed7c : rejoué sur df82fc0f6b9cb78feb142c17cd38baac3e675c0b : 4 tests, 1 rouge, java.lang.AssertionError: Action performScrollTo() failed. Reason: Expected exactly '1' node but could not find any node that satisfies: (TestTag = 'audio_headphones')
rouge constaté : d936cf667e1ee1cb660e43ace8ab5e415ae622b3 : rejoué sur c109a3ca8c823ea660ea9fe6b54161fb01311e2a : 4 tests, 3 rouges, java.lang.AssertionError: expected:<[]> but was:<[FR, PADS: « Dernier coup » there 0 times, FR, KEYS: « Dernière note » there 0 times, EN: « Dernier coup » not translated
rouge constaté : 3cd06182d1716746cc5d6ef72b52ec376a402773 : rejoué sur 5ebc4aafc2c767af7a7e349f932e1e940fb5220c : 3 tests, 1 rouge, « java.lang.AssertionError: « null » »
rouge constaté : 2670087460487d5eb6ca5dceda39c5c2bcd891f0 : rejoué sur 57e245202f15084fa0e4dc47d7385af994a78ba4 : 3 tests, 1 rouge, « java.lang.AssertionError: expected null, but was:<Ta prise est maintenant au volume le plus fort.> »
rouge constaté : 2495a7c2c8e9200f897f5d8da3fbd28c64583db6 : rejoué sur 8358868d220e9ecdd1ca095958942430e0098bc9 : 21 tests, 2 rouges, « java.lang.AssertionError: Failed: assertExists. Reason: Expected exactly '1' node but could not find any node that satisfies: (Text + InputText + EditableText contains 'Voix · à partir de C, mesure 9' »
rouge constaté : 5e1dae7da60ebd0f88c3eeb85cca568428976ae6 : rejoué sur 2495a7c2c8e9200f897f5d8da3fbd28c64583db6 : 5 tests, 1 rouge, « java.lang.AssertionError: expected:<[]> but was:<[FR, PADS: « Annuler la dernière note jouée », EN, PADS: « Undo the last note played », NL, PADS: « Laatst gespeelde noot ongedaan maken », ES, PADS: « »
rouge constaté : e0860e6e452436c0f3fb1e710c511239627ffb53 : rejoué sur 04ee89b64aec467042f642b79c2d3be9ce1ffe05 : 4 tests, 1 rouge, « org.junit.ComparisonFailure: expected:<Ta prise est [un peu moins forte : elle ne sature plus].> but was:<Ta prise est [maintenant au volume le plus fort].> »
rouge constaté : e04dcb3c3de2ec9f6d7479f26606f7bfaec6b5d0 : rejoué sur c671ba7c591ef24d37d4ffca0737e483807de633 : 5 tests, 1 rouge, « org.junit.ComparisonFailure: expected:<Ta prise est [moins forte : elle ne sature pa]s.> but was:<Ta prise est [un peu moins forte : elle ne sature plu]s.> »

Verdict : 0 bloquant, 0 grave

## Relais du paquet 57 (relecture neuve de la fusion)

Fusion lue : `8142ed010a10cd972aa5de29374b515327ab4449`. Relecteur neuf, en lecture seule, sans rejouer de test. Son texte, tel quel (les sha courts d'avant la réfection des messages sont dans `docs/lots/PAQUET-57.md`, à contenu identique) :

> **p-24** : lot 0381c0354d + relais c6739276d6 → 5d13e48384
> - Vérifié : diff entier ; aucun fichier commun avec l'autre côté. `normalizeAudioBody` (supprimée) n'a plus d'appelant ; les appels de `putEdited` et `editClipAudio` suivent les nouvelles signatures.
> - `RvmSampleJob` reconnaît un échec en comparant son texte ; le texte « Les 16 pads live sont pris… » existe toujours après rep-gel-2.
> - Constats : aucun.
> - Non vérifié : compilation, tests, rendu à l'écran.
> - Verdict : 0 bloquant, 0 grave

Ce qu'il dit de commun à tous les relais de son lot de lecture :

> **Commun aux six**
> - `git show --remerge-diff` est vide partout : chaque relais est exactement la fusion automatique, sans conflit ni retouche à la main.
> - Fichiers de chaque lot comparés entre sa tête et eq/p-23 (hors i18n) : seuls `CountWordsTest.kt` (p-48, p-25) et `CutModel.kt` (p-25) diffèrent. Les deux s'expliquent par l'autre lot ; rien n'est perdu.
> - garde-classes.txt : 68 lignes, aucun doublon, identique de eq/rep-gel à eq/p-23 et à eq/paquet-57.
> - i18n, 14 langues : aucun doublon de clé ajouté par les relais. Je n'ai vu aucune clé retirée encore employée par le code ou attendue par un test.
> - Aucune déclaration publique ou interne de premier niveau en double dans un même paquet Kotlin (4057 fichiers, script maison).
> - Textes cités par les consignes de BenStudio Test : aucun texte ne devient introuvable dans l'appli entre eq/rep-gel et eq/p-23 (contrôle approché de `PaquetsTest`).

Verdict : 0 bloquant, 0 grave
