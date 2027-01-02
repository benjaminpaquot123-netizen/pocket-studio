# P-31 : relecture neuve

relu : 7bc16acae536e74163da889bfb9ccb188515a535

Le code a été relu jusqu'à `5f54083094736dbbb63f7c2b7cca1e720eb5b01c` ; l'ajout des deux textes de relecture, seul changement ensuite, est relu en fin de fichier.

Seconde relecture, demandée par la fiche du paquet 57 : la porte refusait la forme de la première (trois puces « Grave » : deux disent « Corrigé » sous une forme que la porte ne lit pas, la troisième, V1-168, n'est que partielle). V1-168 était classé « Grave, laissé » dans la première ; le nouveau relecteur l'a dit partiel, sans gravité ; il reste **ouvert**, et le chef en est averti. La première est gardée entière, sans retouche, dans `docs/audits/ultra/p-31-relecture-1.md`. Celle-ci vient d'un relecteur neuf, en lecture seule, à qui l'on n'a donné ni la première ni la conclusion attendue. La fusion du relais est relue en fin de fichier. Son texte, tel quel :

Relu : df640056a7120eb11df2fb68c4649452b5bd00a1
Tout par lecture ; aucun test lancé par moi. « Tenu » = le code et son test tiennent la phrase, à la lecture.

Par défaut :
- AIL-46 : tenu. « Garder » existe dans les 14 langues (nl « Houden », plus « Opnemen »). Les autres « Enregistrer » que j'ai vus sont de vrais enregistrements. Rapport vrai.
- V2-295 : tenu (tri dans l'alphabet de la langue, sur le nom affiché). Rapport vrai.
- V2-350 : tenu pour la cause traitée : nouveautés et packs du style toujours sous les sons. « Récents » et les sons de chansons séparées, au-dessus, peuvent encore décaler une tuile : ancien, non aggravé.
- V2-372 : tenu, avec les trous que le rapport avoue.
- V1-168 : partiel, comme dit. L'étoile revient à sa place. Le test d'écran passe par un `toggleFavorite` factice ; la place exacte est prouvée par P31FavorisTest.
- R-32-16 : tenu. L'installé est relu avant chaque téléchargement ; une vraie mise à jour reste offerte. Le test simule la liste périmée par réflexion, il ne joue pas la vraie course.
- S-57-5 : tenu pour « Mes projets » et pour un son posé bibliothèque fermée. Le choix Pad Live perd encore la nouvelle : avoué, ancien.
- S-76-4 : tenu en partie seulement ; le rapport est incomplet (premier constat mineur).
- S-n10-2 : tenu. Le texte nomme parfois « Tout compléter » là où ce bouton n'est pas affiché : avoué.
- S-n10-4 : tenu. Bonne limite annoncée (200 ou 5000), sons disparus non comptés.
- V1-055 : partiel, conforme au rapport.

Bloquant : aucun vu.
Grave : aucun vu. Pas de perte de données, de favoris ou de téléchargement trouvée.

Mineur :
- S-76-4, `LibraryScreen.kt:238-253` : le coché suit les « récents », communs à tous les pads. Deux sons « Boum » : A sur le pad 1, puis B sur le pad 2 ; en rouvrant le pad 1, B est coché alors que A y joue. Avant le lot, c'était toujours le premier de la liste, donc juste si A venait en premier. Le lot répare des cas et en casse d'autres. Le rapport n'avoue que « jamais choisis » ; le test ne couvre qu'un pad.
- Même défaut, `AppRootLibrary.kt:206` et `AppRootPadLivePick.kt:140` : `markUsed` est appelé avant que la pose réussisse. Une pose refusée peut donc changer le son coché. L'ordre des appels est ancien ; l'effet sur le coché vient du lot.
- `LibraryScreen.kt:345` : dans le message de retrait des favoris, le nom est coupé à « · » puis traduit. Un son à moi « Voix · Essai » est annoncé « « Voix » retiré des favoris. ». Ajouté par le lot ; texte seulement, sons à moi étoilés seulement.
- `SoundLibraryViewModel.kt:968-969` : à partir de 200 étoiles, chaque appui sur ☆, même un retrait, lit et analyse tous les `pack.json` et la liste de mes sons sur le fil principal. Le rapport dit « déjà le cas pour les packs avant le lot » : imprécis, seule leur présence était testée. Aggravé à partir de 200, réduit en dessous. Durée non mesurée.
- `SoundLibraryViewModel.kt` (`unstarred`) : la place retenue n'expire pas. Un son retiré puis remis bien plus tard par ☆ reprend son ancienne place, pas la tête. Ajouté par le lot, détail.
- `SoundLibraryViewModel.kt:612-622` (`queueBrought`) : après une file arrêtée, le compte annoncé peut venir d'une file plus ancienne. Ajouté par le lot, détail.

Textes : la clé « « %s » retiré des favoris. » est dans les 14 langues, avec son `%s`.

Preuves des rouges : 16 dossiers lus en survol (comptes et messages d'échec). Les échecs visibles correspondent aux défauts visés (« Opnemen », pack repris deux fois, nouvelle perdue, tuiles déplacées), et la dernière série verte de chaque classe a 0 échec. Je n'ai pas relié chaque test rouge à son commit.

Non vérifié :
- les résultats de tests annoncés à la tête, la CI, le rendu et la fluidité sur téléphone ;
- la qualité des traductions, au-delà de la présence des clés et du `%s` ;
- la course réelle « rouvrir la bibliothèque pendant un téléchargement ».
`p-31-relecture.md` n'a pas été ouvert.

Verdict : 0 bloquant, 0 grave

## Rouges constatés

Recopiés de la première relecture, sans changement ; non rejoués ici.

rouge constaté : 71fbc2c972e819f700b271adbf3fb7588511138a : rejoué sur 29170e25d5610b90df6a63a6dc97455efc1af9d6 : 23 tests, 18 rouges, java.lang.AssertionError: « Opnemen » is the microphone's expected:<0> but was:<1>
rouge constaté : b4efe72e078b8a58137d18ad50170d44d8a54803 : rejoué sur 71fbc2c972e819f700b271adbf3fb7588511138a : 23 tests, 17 rouges, java.lang.AssertionError: expected:<[e, f, z]> but was:<[f, z, e]>
rouge constaté : 83a3a96bd4308aa41ad82e291d25c5563117011b : rejoué sur b4efe72e078b8a58137d18ad50170d44d8a54803 : 23 tests, 16 rouges, java.lang.AssertionError: expected:<240.0> but was:<928.0>
rouge constaté : 0820dfd2a6faf668d704c32287cf66e2608e954b : rejoué sur 83a3a96bd4308aa41ad82e291d25c5563117011b : 23 tests, 15 rouges, java.lang.AssertionError: expected:<{a=1360.0, b=1472.0, c=1584.0, d=1696.0, e=1808.0, f=1920.0}> but was:<{a=1556.0, b=1668.0, c=2132.0, d=2244.0, e=2356.0, f=2468.0}>
rouge constaté : 0aeb230d71392e74c2efce376b99851a637fe310 : rejoué sur 0820dfd2a6faf668d704c32287cf66e2608e954b : 23 tests, 11 rouges, java.lang.AssertionError: one only, the one of Pack b: [RoundedCornerShape(topStart = CornerSize(size = 14.0.dp), topEnd = CornerSize(size = 14.0.dp), bottomEnd = CornerSize(size = 14.0.dp), bottomStart = CornerSize(size
rouge constaté : b2492a1223bec8230fa5a226ae1b6ee86fd803ff : rejoué sur 0aeb230d71392e74c2efce376b99851a637fe310 : 23 tests, 10 rouges, java.lang.AssertionError: Failed: assertExists.
rouge constaté : fbfccc3bd2cd3d2a32a6b308493c931b02d286f0 : rejoué sur b2492a1223bec8230fa5a226ae1b6ee86fd803ff : 23 tests, 8 rouges, java.lang.AssertionError: one more star fits: [pack:mine/s0, pack:mine/s1]
rouge constaté : c00eb7cfb35a791e6653e91a8ed01b1247c7ac70 : rejoué sur fbfccc3bd2cd3d2a32a6b308493c931b02d286f0 : 23 tests, 5 rouges, java.lang.AssertionError: not fetched again expected:<1> but was:<2>
rouge constaté : d4a6b6755dcb831b1b9e5e844714a8a8dd49fd65 : rejoué sur c00eb7cfb35a791e6653e91a8ed01b1247c7ac70 : 23 tests, 3 rouges, java.lang.AssertionError: the news is still to be read
rouge constaté : a492d79e40f9c0fca431d1e827952897a78722ea : rejoué sur d4a6b6755dcb831b1b9e5e844714a8a8dd49fd65 : 23 tests, 2 rouges, java.lang.AssertionError: while the other one comes: 
rouge constaté : d1612ab6bfe81de39678a76876fe74a87c229604 : rejoué sur fa265b2264eb79c38b57bbce3f3af643d52da0e4 : 27 tests, 4 rouges, java.lang.AssertionError: one download expected:<112.0> but was:<476.0>
rouge constaté : f86a62208119f2bf3599eb80ddd486bfe7f053f1 : rejoué sur d1612ab6bfe81de39678a76876fe74a87c229604 : 27 tests, 2 rouges, java.lang.AssertionError: while the others come: 
rouge constaté : 1e9730fbbd3ce9d11cc7196bad4ebed6fc8021a7 : rejoué sur 36bdd5835c92959848c8a01c4f39f7b74adbeac1 : 29 tests, 2 rouges, org.junit.ComparisonFailure: nothing old on this page expected:<[]> but was:<[0 pack installé ; 1 n'a pas pu venir (Pack b) : touche « Tout compléter » pour réessayer.]>
rouge constaté : 973f5918b1a486cdfc663e3ab96c066e33241772 : rejoué sur 1e9730fbbd3ce9d11cc7196bad4ebed6fc8021a7 : 29 tests, 1 rouge, java.lang.AssertionError: still to be read
rouge constaté : 4661ab2a5a5d49c16c1822cd3db43ac6bfc4de74 : rejoué sur 0cfe177830bca79484cb0dc0bfaa2ba4b387541c : 31 tests, 2 rouges, java.lang.AssertionError: stopped expected:<200.0> but was:<504.0>
rouge constaté : cee2cdcbef6d2cbf20ebb7614584fe98f1ba05fd : rejoué sur 4661ab2a5a5d49c16c1822cd3db43ac6bfc4de74 : 31 tests, 1 rouge, java.lang.AssertionError: still to be read

## Relais du paquet 57 (relecture neuve de la fusion)

Fusion lue : `5f54083094736dbbb63f7c2b7cca1e720eb5b01c`. Relecteur neuf, en lecture seule, sans rejouer de test. Son texte, tel quel (les sha courts d'avant la réfection des messages sont dans `docs/lots/PAQUET-57.md`, à contenu identique) :

> **P-31**
> Parents : df640056a7120eb11df2fb68c4649452b5bd00a1 (lot) et 28f75f003e3195bae848bc356edc48742b07f53d (p-65). Fusion : 5f54083094736dbbb63f7c2b7cca1e720eb5b01c (d0a6054ed3).
> Vérifié : ce lot part d'une autre base (7532a51fc0, rep-gel) que les quatre autres (731fa005c2, p-58) ; aucun fichier touché des deux côtés. Les signatures de `LibraryScreen`, `LibraryUi` et `LibraryActions` ne changent pas. `RepT17SonsScreenTest.kt:271/274` s'accorde avec les nouveautés placées sous les sons.
> Bloquant : aucun. Grave : aucun. Mineur : aucun dû à la fusion.
> À relayer (rapport du lot, non vérifié par moi) : V1-055, V1-168, S-76-4 et S-57-5 gardent une « ligne voulue » dans des fichiers hors de sa fiche (`AppRootPadLivePick.kt`, `AppRootWizard.kt`, `RvmUseInstrument.kt`, `SoundBrowser.kt`).
> Non vérifié : les appelants de `PhoneLibrary` et `AppRootLibrary`, non relus un par un.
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

## Ajout des deux relectures (relecture neuve)

Relecteur neuf, en lecture seule. Son texte, tel quel :

> **Relu :** `git diff 5f54083094 7bc16acae5` en entier (un seul commit), l'ancienne et la neuve relecture, et le code de la bibliothèque à la tête. Lecture seule, aucun test joué.
>
> **Contrôles**
> - Deux fichiers bougent, tous deux des textes : `p-31-relecture-1.md` (nouveau) et `p-31-relecture.md`. Ni code, ni test, ni script.
> - L'ancienne relecture est gardée en entier : `cmp` la dit identique à l'octet près (36 lignes, 5529 octets).
> - Les 16 lignes « rouge constaté » sont recopiées à l'identique, et les 16 dossiers de preuve existent.
> - Tous les sha cités existent et sont des ancêtres de la tête, sauf `d0a6054ed3`. C'est la fusion d'avant la réfection des messages ; elle a exactement le même arbre que `5f54083094`, comme annoncé.
> - Les parents cités pour la fusion sont les bons.
>
> **Les trois « grave » de l'ancienne relecture, vus dans le code**
> 1. V2-372 (trou sous un pack) : **réglé** pour le cas décrit. `LibraryScreen.kt`, `PackList` : la place retenue retombe à 0 quand le pack n'est plus attendu et n'est pas installé, ou quand sa mise à jour n'est pas venue. Le cas rare n° 8 de l'ancienne (mise à jour qui échoue pendant « Tout télécharger ») y est dit laissé ; je ne l'ai pas retracé.
> 2. S-n10-2 (échec effacé par « Tout compléter ») : **réglé**. `SoundLibraryViewModel.kt:477-479` et `:552-553` : seuls les packs redemandés perdent leur échec.
> 3. V1-168 (favori ôté sans message) : **partiel, encore ouvert**. Message et « Annuler » existent dans la bibliothèque (`LibraryScreen.kt:297` et `:343-348`). Rien dans le choix de son du Pad Live (`AppRootPadLivePick.kt:152`), l'assistant (`AppRootWizard.kt:122`) ni le navigateur de sons (`SoundBrowser.kt:74`).
>
> **Bloquant :** aucun. **Grave :** aucun à mon avis, mais lire le premier mineur.
>
> **Mineur**
> - `p-31-relecture.md`, V1-168 : l'ancienne le classait « Grave, laissé » ; la neuve écrit « partiel » et « Grave : aucun vu », sans dire pourquoi la gravité baisse. Ce n'est pas caché (l'en-tête le signale, l'ancienne est à côté), mais la porte ne voit plus ce point. Je le juge mineur : rien n'est perdu pour de bon, on retouche l'étoile ; `p-31-rapport.md:35` dit aussi « mineur ». Le chef devrait noter ce déclassement et garder V1-168 ouvert.
> - `p-31-relecture.md`, en-tête : « trois puces « Grave » sans « corrigé » » est inexact. Deux disent « Corrigé », mais pas sous la forme que la porte attend ; seule V1-168 n'est pas corrigée.
> - `p-31-relecture.md`, partie relais : elle renvoie à `docs/lots/PAQUET-57.md`, absent de cette branche ; il est sur `eq/paquet-57`.
> - `LibraryScreen.kt:238-253` (S-76-4) : constat de la neuve confirmé. Le son coché suit les « récents » communs à tous les pads, donc un homonyme posé sur un autre pad peut être coché à tort.
> - `SoundLibraryViewModel.kt:957-988` : constats confirmés. La place d'une étoile ôtée n'expire pas ; à 200 étoiles ou plus, les packs et mes sons peuvent être relus à chaque appui.
> - `SoundLibraryViewModel.kt:610` (`queueBrought`) : confirmé. Le compte n'est pas remis à jour après une file arrêtée sans échec.
>
> **Non vérifié :** les tests et la CI, le rendu sur téléphone, le lien de chaque rouge avec son commit, que les textes cités « tels quels » le soient vraiment (originaux des relecteurs non vus), et le pré-vol (non lancé).
>
> Verdict : 0 bloquant, 0 grave

Verdict : 0 bloquant, 0 grave
