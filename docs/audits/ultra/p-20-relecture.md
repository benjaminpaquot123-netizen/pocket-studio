# P-20 : relecture neuve
relu : 3d30d98e9c23e7ea34548761d1979f5b4aa7807c

Cinq sous-agents neufs, en lecture seule, chacun sur le code du moment. Le dernier a aussi relu le dernier code (`35e7f1a240`), puis le rapport (`b26b4112ab`) ; depuis, seules les deux phrases qu'il a signalées et deux précisions du rapport ont changé, aucun code. Les simulations du défi sont un portage Python, pas l'appli.

## Trouvailles
| Relu | Gravité | Trouvaille | Suite |
|---|---|---|---|
| `762370d9ef` | moyen ou mineur | cinq : test d'un cas impossible (C18-live-69), carte grisée sans raison (V2-335), « prise » nommée à tort (R-n12-padlive), raison de plage fausse (N-padlive-2), même mot redit (V2-260) | corrigé, `997dc4b268` |
| `997dc4b268` | moyen | un roulement serré en entier ne disait plus « trop vite » | corrigé, `bba7d9fad6` |
| `997dc4b268` | mineur | raison du tempo incomplète ; accord en arabe | corrigé, `bba7d9fad6`, `31de061ca4` |
| `31de061ca4` | moyen | un rebond pris pour un coup juste disait encore « trop vite » ; un roulement serré inégal se taisait | corrigé, `d502a3c92a` |
| `d502a3c92a` | grave | régression de ce vert : un essai entier joué 5 % trop vite à 120 BPM se taisait | corrigé, `a7b56b62ae` |
| `a7b56b62ae` | moyen | un roulement entier serré de 24 % se taisait | corrigé, `35e7f1a240` |
| `a7b56b62ae` | mineur | chiffre faux dans un commentaire | corrigé, `35e7f1a240` |
| `35e7f1a240` | mineur | un roulement entier serré de 19 à 21 % se tait encore : reste d'un seuil | laissée, écrite au rapport |
| `b26b4112ab` | mineur | deux renvois inexacts du rapport (V2-263, V1-238) | corrigé, `3d30d98e9c` |

## Rouges constatés
rouge constaté : 4d491be16cfb150ca6e91449b856340bdaf2a447 : rejoué sur fab2683897298dabc54a2afe26033aa7d77b1846 : 9 tests, 6 rouges, java.lang.AssertionError: techno Facile, letters 1.0, fader 1: every mix_fader_5 whole over the panel (top 773.0) expected:<[]> but was:<[Rect.fromLTRB(66.0, 49
rouge constaté : 00b2fa183485b5efdfbfb26c0136ea5b031a04ed : rejoué sur e8d4151d2126041567891a4b90b7c3c72dbf63f9 : 4 tests, 3 rouges, java.lang.AssertionError: « annuler » asks first
rouge constaté : b9e5621f212deb8da3f1dfab833474f680c329fb : rejoué sur ff6dcd97d903687a0b714ec97db1b022a6bc37f8 : 8 tests, 2 rouges, java.lang.AssertionError: an old message: Ta prise est dans une brique du Live (Plus › Briques).
rouge constaté : 5817a92aee5d89a79f762116f9405e9ae8643f16 : rejoué sur dd4f7d2a795d8dba200c275fc6ec6d5146145ef1 : 6 tests, 2 rouges, java.lang.AssertionError: « Plus lent » on the result expected:<1> but was:<0>
rouge constaté : 4c1a4a482b933985d1123ac24dd61b6c7ca48131 : rejoué sur 9aeee8caccfcd1d1c629e809e7b65736a9c7f12e : 2 tests, 1 rouge, java.lang.AssertionError: expected:<[5]> but was:<[]>
rouge constaté : d5960ed24551051b6135da2b3562eda6cc5ed7b8 : rejoué sur bddef18b2f0070f2e616a0a1623a58dab811acac : 11 tests, 5 rouges, java.lang.AssertionError: struck, then taken back before it sounds expected:<[tap 2, tap 2]> but was:<[tap 2]>
rouge constaté : e8c69d9dc8e7eb6e25180d789c7a5b221aeca964 : rejoué sur c56f6d35b0cd2ec94e4271505513976594a8c82e : 3 tests, 1 rouge, java.lang.AssertionError: expected:<-1> but was:<0>
rouge constaté : 73353d0b0ec6a8272f4220c4ad88e933e20524da : rejoué sur 725d2df140029c99e51f81b770413d44c7ea6d08 : 6 tests, 3 rouges, java.lang.AssertionError: expected:<[]> but was:<[before: 48.333332 dp of the panel seen, the try: 48.333332 dp of the panel seen, the result: 48.333332 dp of t
rouge constaté : f7e8a7b877bd424340428b13570ea4c6e1e9dcac : rejoué sur d5afab0dbeff7f1dc1eda6125881731f03eba655 : 7 tests, 3 rouges, java.lang.AssertionError: expected:<[]> but was:<[before: the title cut, the try: the title cut, the result: the title cut]>
rouge constaté : 762370d9ef5f79e643b25ca109a7696c74aa38b1 : rejoué sur 04b7789204a7219dde5be996988c5e22b4f48434 : 16 tests, 4 rouges, java.lang.AssertionError: expected:<[]> but was:<[Batterie numéro 0: a line of 54.0 px in 45.0, Batterie numéro 1: a line of 54.0 px in 45.0, Batterie numéro 2:
rouge constaté : 997dc4b2683099a1e1496ff49c57dfe846dd6ddf : rejoué sur 50b87912e8a686cda83eca60187be7bcbd09be48 : 39 tests, 6 rouges, java.lang.AssertionError: words never read
rouge constaté : bba7d9fad63f3313c15149aabea55a493a40c1f1 : rejoué sur 7a2a2241918f6016bd8f593b97ecf7e4a1966cd9 : 12 tests, 2 rouges, java.lang.AssertionError: expected:<[Joué à 120 BPM : cet essai garde son tempo.]> but was:<[Joué à 120 BPM : un défi va de 80 à 120.]>
rouge constaté : 31de061ca431bc280b22a41545b1fcf9fa2821d0 : rejoué sur f0cf3ab1bf7f42f539d44bfe6a21fea8d3589ccb : 9 tests, 1 rouge, java.lang.AssertionError: expected:<[]> but was:<[1.0 ar: عُزف بسرعة 120 BPM: هذه المحاولة تحتفظ بسرعتها. (1 lines, over true, dots true, 624 x 51 of 624.0, 13.
rouge constaté : d502a3c92aea366f6871fdb01145c1f948f1ca8e : rejoué sur fa3ab42cb586b9479547d66488456fc2ee5be593 : 6 tests, 2 rouges, java.lang.AssertionError: 80 BPM expected:<0> but was:<-1>
rouge constaté : a7b56b62ae56315b11db9bbafcedf66f4bb9c0b6 : rejoué sur af12266f10084e5b385db4a69de78ae7430d0392 : 7 tests, 1 rouge, java.lang.AssertionError: level 5 expected:<-1> but was:<0>
rouge constaté : 35e7f1a240eef1addd67b4e72ede3fcab694e114 : rejoué sur c1e9fc70429e8830c7cb9f5799f6cf12e5f806a9 : 8 tests, 1 rouge, java.lang.AssertionError: 114, 114, 112 ms expected:<-1> but was:<0>

Verdict : 0 bloquant, 0 grave

## Relais du paquet 57 (relecture neuve de la fusion)

Fusion lue : `50875b55ca80aa9c117deb0a6ceebede99d2f380`. Relecteur neuf, en lecture seule, sans rejouer de test. Son texte, tel quel (les sha courts d'avant la réfection des messages sont dans `docs/lots/PAQUET-57.md`, à contenu identique) :

> **P-20**
> Parents : db2024531fc9ba941cf4736e3dfacc8c6a984dac (lot) et f455b39889b251502d5be0b02eff262f2e1e5ee2 (p-23 ; avant 19879eebaa). Fusion : 50875b55ca80aa9c117deb0a6ceebede99d2f380 (405f1908e6).
> Vérifié : un seul fichier touché des deux côtés, `padlive/PadLiveScreen.kt`. Les zones sont distinctes (plancher `hyphenStyle` vers l. 1215 ; annulation de la prise gardée) et les deux changements sont présents. Le message « Ta prise est dans une brique du Live… » est identique à ses trois endroits.
> Bloquant : aucun. Grave : aucun.
> Mineur (manque du lot, pas de la fusion) : `LivePadsActions.cut` (V1-140) n'est branché nulle part : `ui/AppRootLivePadsPage.kt:34`, `ui/AppRootLivePage.kt:53`, `ui/AppRootTabMorceau.kt:174`. Le rapport du lot le dit « partiel » et donne la ligne : `cut = rhythmVm::cutLive,` (la fonction existe, `rhythm/RhythmViewModel.kt:749`). En attendant, seul un coup encore en attente est repris.
> Non vérifié : voir « commun ».
> Verdict : 0 bloquant, 0 grave

Ce qu'il dit de commun à tous les relais de son lot de lecture :

> **Commun aux cinq**
> - Le premier parent est bien la tête `origin/eq/<lot>`, et l'ordre de la pile est bon.
> - `--remerge-diff` est vide : aucune fusion ne montre de conflit ni de retouche à la main.
> - `scripts/bench/garde-classes.txt` est identique à celui de ce41f8d425 (68 lignes), aucune ligne perdue.
> - i18n, 14 langues : aucune clé neuve en double ou contradictoire, aucune clé anglaise absente d'une autre langue, aucun texte retiré encore cité par le code ou les tutos.
> - Noms entre « » dans les tutos : aucun nom sans clé i18n qui ne soit déjà dans ce41f8d425. Ce contrôle ne prouve pas que chaque bouton cité est encore à la même place.
> - **Non vérifié, pour les cinq :** ni compilation ni test joué (Gradle interdit), rendu à l'écran non vu. Tests contre code : par recherche de textes et d'étiquettes, pas test par test.
>
> Les fichiers de code sont sous `/home/user/pocket-studio/app/src/main/java/com/pocketstudio/app/`.

Verdict : 0 bloquant, 0 grave
