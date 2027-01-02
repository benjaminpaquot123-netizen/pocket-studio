# Relecture P-21
relu : 8e1e79b8edfa33ff660a7fdc8b774f69e1fd6a93

Le lot lui-même a été relu sur `4ee7e87884eb6e949b6aca471199f9e192da8d42` (texte d'origine ci-dessous) ; ce qui a suivi (fusion du relais, balayage du tuto) est relu en fin de fichier.

## Méthode
Trois relecteurs neufs, en lecture seule, qui n'ont écrit ni le code ni les tests et n'ont lancé aucun test.
1. Tout le lot, sur `063cef4cec`.
2. Sur `9ac952d0a8` : la correction du constat grave, ses tests, ses preuves et le rapport, puis un survol du reste de l'appli. Aucun code n'a changé depuis.
3. Sur `4ee7e87884` : les seules retouches du rapport faites depuis `9ac952d0a8`, pas le code.

## Constats
1. **Grave, corrigé** (`36dc1d6f2b`), `TrackSheet.kt`, V2-391 : « Ramener » redemandait la banque du son avant qu'il soit revenu ; si une autre banque avait pris sa place, la piste jouait le synthé. Même chose pour le fichier d'un son joué au clavier. **corrigé**
2. **Mineur, laissé, hors fiche, au rapport** : un son gardé seulement dans l'historique ne compte pas comme utilisé (`ProjectCatalog.kt:598`, `LivePads.kt:191`).
3. **Mineur, laissé, au rapport** : l'historique plafonné se remplit plus vite (estimé) ; compte des parties refait sur le fil principal (coût non mesuré) ; hauteur minimale de la carte en S-08-1 (supposé) ; compte non testé pour une piste audio ni l'acid.
4. **Mineur, laissé** : trois tests sont moins larges que leur phrase. `theOpenBarNamesTheCardShown` ne joue pas le cas d'une alerte ; `theChainCopiedIsSaidOnTheScreenIAmOn` et le choix d'un son passent par le modèle, pas par le doigt.
5. **Mineur, laissé, au rapport** : V2-385, une alerte neuve attend que la carte lue soit quittée.
6. **Mineur, corrigé** : le rapport ne disait pas que le dernier vert change aussi la fermeture de `P21SoundBackTest`.
7. **Mineur, corrigé** : le rapport disait que la fiche exclut le balayage du tuto ; c'est la consigne d'ouverture, qui exclut les sièges et ne demande pas le balayage.
8. **Mineur, laissé** : `TrackSheet.kt`, fichier partagé, ne compte dans la zone du tuto que parce que le rapport contient le mot « tuto » (`scripts/bench/rapport-zone.py:55-59`).

## Règles
Vérifié, bon : fichiers tous permis ; sujets rouge et vert identiques mot pour mot ; parents exacts ; 14 langues ; aucun audio, image, secret, lien symbolique ni nom de modèle.

## Rouges constatés
rouge constaté : 0382b32cfbf31034598396ea9bd2f4e299ad816f : rejoué sur 5590cf5db70f3837bfd9d1dbb3ff3c53a0aea090 : `P21GuidePanelTest#noHundredPerCentWhileACardWaits`, `P21GuidePanelTest#goingDownToTheCardKeepsTheStep`, `P21GuidePanelTest#theCardIsOnScreenAtTheFirstTouch`, `P21GuidePanelTest#theOrderPlayedIsTheOneTheCardSays`, `P21GuidePanelTest#aSmallScreenInLargeTextKeepsThePageAbove`, `P21GuidePanelTest#theOpenBarNamesTheCardShown`, `P21GuidePanelTest#aMessageReadDoesNotComeBack` échoue (7 test(s) rouge(s) sur 8 joués), puis passe sur le vert
rouge constaté : 0b433f6c54eb7c680175c3a278ac1fe67c98503f : rejoué sur 2f46dc680eadb774b3799ef88b5aaed3286c209c : `P21TrackSheetTest#aPadIsCountedWhereItHasAHit`, `P21TrackSheetTest#aPartChangedInTheSheetIsInItsHistory`, `P21TrackSheetTest#theOtherPartsComeWhenTouched`, `P21TrackSheetTest#theSoundHasTheSameNameOnTheTabAndOnTheSheet`, `P21TrackSheetTest#theChainCopiedIsSaidOnTheScreenIAmOn`, `P21TrackSheetTest#theSheetCountsThePartsWhereTheTrackIsHeard`, `P21TrackSheetTest#hearingALayerAloneMovesNoButton`, `P21TrackSheetTest#aSoundKeptIsSaidWithItsName`, `P21TrackSheetTest#withNoCurveTheSheetOffersToDrawOne`, `P21TrackSheetTest#aSoundChosenFromTheSheetIsInItsHistory` échoue (10 test(s) rouge(s) sur 13 joués), puis passe sur le vert
rouge constaté : 36dc1d6f2b10c483f22cad627343e2123b46edd8 : rejoué sur 6be92110f86a6c6d248602683699a3dcb16d433d : `P21SoundBackTest#theFileOfASoundBroughtBackIsReadAgain`, `P21SoundBackTest#theBankOfASoundBroughtBackIsOpenAgain` échoue (2 test(s) rouge(s) sur 2 joués), puis passe sur le vert

## Pas vérifié
Les relecteurs n'ont rejoué aucun test : les totaux et les instabilités sont ceux du rapport. Ni le son réel, ni un vrai téléphone, ni la qualité des traductions.

Verdict : 0 bloquant, 0 grave

## Relais du paquet 57 (relecture neuve de la fusion)

Fusion lue : `c8383a1c8327924b85b9e5367cebfbf77fae25f4`. Relecteur neuf, en lecture seule, sans rejouer de test. Son texte, tel quel (les sha courts d'avant la réfection des messages sont dans `docs/lots/PAQUET-57.md`, à contenu identique) :

> **P-21**
> Parents : e2b3f5cb70b81e1d79717228e35f38773f37e551 (lot) et 57b2d115ba1cafd0634793a767c2ac731b867b37 (p-26). Fusion : c8383a1c8327924b85b9e5367cebfbf77fae25f4 (8d922aa033).
> Vérifié : aucun fichier touché des deux côtés. Les fonctions d'ailleurs que le lot appelle (`automateKnob`, `keptSoundName`, `whoPlaysWhere`, `LocalFxTrackName`) existent dans l'arbre fusionné.
> Bloquant : aucun. Grave : aucun. Mineur : aucun dû à la fusion.
> À relayer (rapport du lot, non vérifié par moi) : un son qui n'est plus que dans l'historique de la fiche pourrait être effacé au ménage ou manquer dans le .zip. Dit antérieur au lot, trouvé par lecture.
> Non vérifié : la fin de `GuideActions.kt` (après `instrumentAt`) et `GuideSheets.tabSoundName`, non lus.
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

## Balayage du tuto du paquet 57 (relecture neuve)

Relecteur neuf, en lecture seule. Son texte, tel quel :

> Relecture de P-21, de c8383a1c83 à 36c6543479 : lecture seule, aucun Gradle ni test lancé. Seul script exécuté : `rapport-zone.py --tuto`, qui n'écrit rien.
>
> **Vérifié**
>
> 1. Fichiers et fusion
> - 8 fichiers changent, tous sous `docs/audits/ultra/` : `p-21-rapport.md`, `p-26-rapport.md`, `p-26-relecture.md`, `p-55-rapport.md`, `p-55-relecture.md`, et `comptes.txt`, `rapport.md`, `screen.tsv` du balayage. Aucun code de l'appli, aucun contenu du tuto, aucun test, aucun script.
> - La fusion 3d83cbf7fd a pour parents c8383a1c83 et df413ee911, et pour base commune 57b2d115ba. Les fichiers changés par chaque parent depuis cette base sont identiques dans la fusion à ceux de ce parent. Rien n'est perdu, et il n'y a pas de retouche à la main (`--remerge-diff` vide).
> - Le code de la tête est donc celui de c8383a1c83, le « code testé » déclaré.
>
> 2. Balayage, recompté sur les sorties brutes
> - `validation.tsv` : 8 lignes, toutes « finition » (`deja-fait-faux`). `text.tsv` : 5 (`nom-cite-absent`). `screen.tsv` : 14 (`texte-coupe`). Total 27 finitions. Aucune ligne de sévérité « grave » ou bloquée.
> - 1927 étapes, 6761 textes, 15 langues (fichiers `*-meta.txt`) ; 32 cas à l'écran (32 `.tsv` dans `screen/`).
> - XML : 64 + 1 + 1 = 66 tests, dont 32 sautés, donc 34 joués ; 0 échec, 0 erreur. Les 32 sautés portent tous « only with -Phuman.dir », et les 32 cas `sweep` ont tous tourné.
> - Les quatre fichiers de données commités (`comptes.txt`, `screen.tsv`, `text.tsv`, `validation.tsv`) sont identiques à l'octet près à ceux de `sweep-p-21/`.
> - `sweep-p-21/` et `sweep-p-26/` sont identiques en entier : la comparaison écrite dans le rapport est juste. Les dates diffèrent (03:19 et 03:08), et les XML de P-21 sont datés de 03:17 à 03:19.
> - La ligne « controle: » (`p-21-rapport.md:7`) concorde avec l'en-tête de `rapport.md` et avec les comptes. `rapport-zone.py --tuto` l'accepte (code 0), avec base et tête à 57b2d115ba puis à 731fa005c2, et `tour:petites`.
>
> 3. Appartenance à la zone du tuto
> - P-21 change bien `GuidePanel.kt`, `TrackSheet.kt` et `GuideActions.kt`.
> - Pour `rapport-zone.py`, le dossier `guide/` n'est pas la zone (`:396-398`). Seul `TrackSheet.kt` compte, comme fichier partagé, et parce que le rapport contient le mot « tuto ». Avec 57b2d115ba comme base, l'outil répond : « 1 file(s) of the tutorial zone (…/guide/TrackSheet.kt) ».
>
> **Défauts trouvés**
>
> - Mineur : `docs/audits/ultra/sieges/petites/controle/tuto-sweep/rapport.md:12`. La raison donnée est inexacte : elle cite les fichiers `guide/` (`GuidePanel.kt`, `TrackSheet.kt`, `GuideActions.kt`), alors que seul `TrackSheet.kt` compte selon l'outil. `p-21-rapport.md:107` et `p-21-relecture.md:18` le disent correctement. La conclusion (balayage requis) reste juste.
> - Mineur : `docs/audits/ultra/p-21-rapport.md:107`. Le texte dit encore « Ni ce siège ni le balayage du tuto ne sont joués » et « proposition : le balayage au paquet », ce que contredit la ligne 7 ajoutée par 36c6543479. Dans le rapport de P-55, la phrase équivalente avait été mise à jour (545c826336).
> - Mineur : `docs/audits/ultra/p-21-rapport.md:3`. « aucune fusion » n'est plus vrai de la branche depuis le relais c8383a1c83 et la fusion 3d83cbf7fd. La phrase décrit l'état du lot à sa livraison, sans le préciser.
>
> **Pas pu vérifier**
> - Que l'arbre était exactement sur c8383a1c83, sans modification locale, pendant le balayage : ni le journal ni les XML ne notent le commit. Les horaires sont compatibles (fusion à 03:11, tests de 03:17 à 03:19, commit à 03:20), et le code est le même sur les deux commits.
> - L'exactitude des constats du robot eux-mêmes (je n'ai rien rejoué), et le parcours d'une vraie personne.
>
> Verdict : 0 bloquant, 0 grave
>
> Relecture du seul commit 8e1e79b8ed (parent direct : 36c6543479), lecture seule, aucun test lancé. Seul script exécuté : `rapport-zone.py --tuto`. Elle complète ma relecture de c8383a1c83 à 36c6543479 (0 bloquant, 0 grave, trois mineurs).
>
> **Ce qu'il change** : deux fichiers de texte, une ligne dans chacun. Aucun code, aucune donnée du balayage.
> - `docs/audits/ultra/sieges/petites/controle/tuto-sweep/rapport.md:12` : P-21 touche la zone du tuto « par `guide/TrackSheet.kt`, fichier partagé avec le tuto », au lieu des trois fichiers `guide/`.
> - `docs/audits/ultra/p-21-rapport.md:107` : une « Mise à jour, paquet 57, 2027-01-02 » est ajoutée en fin de ligne, l'ancien texte est gardé.
>
> **Mes trois mineurs sont levés**
> 1. Raison de la zone : elle concorde maintenant avec `rapport-zone.py`, qui ne retient que `TrackSheet.kt` (base 57b2d115ba).
> 2. « Balayage non joué » : la mise à jour dit qu'il a été joué sur la branche relayée et renvoie à la ligne « controle: », qui est bien en tête (l. 7).
> 3. « aucune fusion » (l. 3) : la ligne 3 est inchangée, mais la mise à jour de la ligne 107 précise qu'elle décrit le lot à sa livraison, avant le relais. Le numéro de ligne cité est juste.
>
> **Erreur introduite** : aucune trouvée. Les chiffres, le « code testé » et la ligne « controle: » n'ont pas bougé, et `rapport-zone.py --tuto` accepte toujours la branche à ce commit (code 0, `tour:petites`).
>
> **Pas pu vérifier** : comme avant, que l'arbre était exactement sur c8383a1c83 pendant le balayage.
>
> Verdict : 0 bloquant, 0 grave

Verdict : 0 bloquant, 0 grave
