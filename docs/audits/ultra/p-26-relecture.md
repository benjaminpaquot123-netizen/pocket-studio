# P-26 : relecture neuve

relu : 38701bc920f407606f9f53bca07d0f373c575bd6

Le lot lui-même a été relu sur `e9050779f09647051876ff25494c64a3978e8605` (texte d'origine ci-dessous) ; ce qui a suivi (fusion du relais, balayage du tuto) est relu en fin de fichier.
Faite par des lecteurs neufs, en lecture seule, l'un après l'autre : le lot entier à `591f79463`, ses corrections `591f79463..cb8438d483`, puis `cb8438d483..53cfc9309a`, le rapport à `2dbc06adeb`, le nom dans la fenêtre des effets `2dbc06adeb..adc315e043`, celui de la carte `adc315e043..a35f7ed453` (dernier code du lot, `861378368b`), et enfin le rapport et les décisions à `c95a833556`. Après ce dernier passage, seuls des mots du rapport et des décisions ont changé, à sa demande ; vérifiés par l'auteur, par aucun lecteur neuf.

## Trouvailles
1. Premier passage : 9 mineurs. « + Intro » après le morceau au lieu d'avant, deux parties du même nom, texte de la tuile 303, capture du morceau sur l'autre pad, ligne Remix absente sans morceau, temps de la ligne de prise qui court sous la grande vue, extrait de leçon qui sonne sur « Mes projets » : corrigés, chacun par un rouge puis un vert.
2. V2-202 : boucle éteinte pendant que la grande vue est ouverte, rien n'est dit ; la boucle de la ligne du temps de Structure n'est pas concernée par la phrase. Laissés, dits dans le rapport.
3. Tests faibles : pas de test d'échec de création d'un morceau ; `P26TakeLineTest` joue surtout en français. Laissés.
4. Deuxième passage : 5 mineurs. Une seconde intro passait devant la première, la ligne de prise perdait son temps sous « Mes projets » : corrigés, rouge puis vert. Le Remix sans aucun morceau : test ajouté, vert d'emblée.
5. `ProjectsActions.remix` n'a plus de lecteur : fichiers hors de la fiche, dit dans le rapport. Le dialogue de capture relit le pad choisi au moment d'agir : aucun chemin trouvé pour le changer pendant qu'il est ouvert, laissé.
6. Troisième passage : 6 mineurs. Deux phrases des décisions fausses ou imprécises : corrigées. Sous la bibliothèque, les 12 secondes de la ligne courent encore : laissé, dit dans le rapport. Commentaire de `RvmSongParts.kt` (« a second one follows the first ») imprécis, elle va à la fin : laissé. Deux tests partiels (le retour de « Mes projets », la page Remix ouverte) : laissés.
7. Rapport à `2dbc06adeb` : 6 mineurs. V2-280 était dit « non pris » à tort : réparé, rouge puis vert. Les autres : mots précisés dans le rapport.
8. Fenêtre des effets : 1 grave, 5 mineurs. Le grave : la carte « Effets » sous le son disait encore « Pour : Lead » ; corrigé, rouge puis vert. Un pad seul et Pad Live gardent la famille de leur son ; aucun test sur eux : laissé, dit.
9. Carte de la page Sons : 2 mineurs de mots, corrigés. Rapport et décisions à `c95a833556` : 5 mineurs de mots, corrigés. La « carte de la 303 sans nom » n'est pas un défaut : son nom est fixe, « Acid 303 ».
10. Non vérifié par les lecteurs : le rendu sur un téléphone, les traductions par quelqu'un dont c'est la langue, une double touche très rapide sur la ligne Remix.

## Rouges constatés
rouge constaté : 1a25e9b71aefb9aa83cba2e4b680e21ac7db4051 : rejoué sur bbbdabc2886f2a42f846097ab6ae7aeb946aee03 : 3 tests, 3 rouges, java.lang.AssertionError: expected:<[[import_sample on 0], [record_sample on 0], [import_zip on 0], [import_folder on 0], [open_slicer on 0], [open_library on 0], [pad_keep_library on 0], [pad_to_keyboard on 0], [pad_eff
rouge constaté : d44c0b0e7392b81302871472ae20fb06fedd0d89 : rejoué sur 721414505d05c6a5a02da76fabfdb33ee433cc0e : 4 tests, 4 rouges, java.lang.AssertionError: Action performScrollTo() failed. Reason: Expected exactly '1' node but could not find any node that satisfies: (TestTag = 'add_part_new_intro')
rouge constaté : 0e55913a4e7dc6f4acaee0b0663ccdea26d9a198 : rejoué sur 16678b41295a467ab2becdf0c01ed122f3d46161 : 1 test, 1 rouge, java.lang.AssertionError: Failed: assertExists. Reason: Expected exactly '1' node but could not find any node that satisfies: (Text + InputText + EditableText contains 'Écris des cases : la piste apparaît, et « Annuler »
rouge constaté : 4ca1a38b800bee8e84677b74308436bb77d0a88c : rejoué sur c13c5dbb808021da08c4cefa5115546b24f7ab32 : 3 tests, 3 rouges, java.lang.AssertionError: text × 2.0: the line (DpRect(left=12.0.dp, top=247.0.dp, right=356.0.dp, bottom=535.0.dp)) lies over « Arrêter » (DpRect(left=267.0.dp, top=387.0.dp, right=340.0.dp, bottom=531.0.dp))
rouge constaté : 4a36c29f74760cf4db96be4ec60654977b174188 : rejoué sur ebdff51f1bb19a37e8f7ac494a7e8dca472a1113 : 2 tests, 1 rouge, java.lang.AssertionError: expected:<La boucle s'arrête quand tu quittes la grande vue : ▶ joue de nouveau tout le morceau.> but was:<null>
rouge constaté : ceadd1792e8e6d215be35f3ed372564e4df47046 : rejoué sur a64299c768485edb6af1bf8fc19aa57b67d0678a : 1 test, 1 rouge, java.lang.AssertionError: the example still sounds on the home page expected:<false> but was:<true>
rouge constaté : 1106c82748e01124dfc91919a2fee1cc2e0b4c5b : rejoué sur 6aaf152eda9cc49b995b0e4c27ae4d3e6edcd029 : 2 tests, 1 rouge, java.lang.AssertionError: Assert failed: The component with TestTag = 'wizard_with_guide' is not displayed!
rouge constaté : e177cdccb4aca4a48bce9f6a089b1c27535732de : rejoué sur cf3cc8cfaefeb8a046da83da036fd521a4a42967 : 1 test, 1 rouge, java.lang.AssertionError: still in the song that was open
rouge constaté : 4177e3fea13fc47d281b05d9625d2a329574e78f : rejoué sur 5dad8707554c33677f603b0b0c1be26378fc77a5 : 1 test, 1 rouge, java.lang.AssertionError: Assert failed: The component with TestTag = 'start_empty_style' is not displayed!
rouge constaté : f121930fa1151494f21af20728d815b8b0a8958e : rejoué sur f66fa827ad4d65e7423bf9b84c23b7926e5ec0fb : 5 tests, 2 rouges, java.lang.AssertionError: expected:<[Couplet, Couplet 2]> but was:<[Couplet, Couplet]>
rouge constaté : faf1d3948a0386dc2635100863465ee4f2ba0ee8 : rejoué sur 59000f325f13c60256188a95213c10b719ac0005 : 1 tests, 1 rouge, java.lang.AssertionError: Failed: assertExists. Reason: Expected exactly '1' node but could not find any node that satisfies: (Text + InputText + EditableText contains 'Écris une première case : la pi
rouge constaté : 2ae85a1d5290ac8d0b789d58cb9146fe91d2fad4 : rejoué sur b043f71892384033e94925aabe2ef6a7d8731a79 : 4 tests, 1 rouge, org.junit.ComparisonFailure: expected:<[resample 2 on [0]]> but was:<[resample 2 on [3]]>
rouge constaté : 6a2e93562d70bdab336f7e10df2d79b2864f96f9 : rejoué sur 0a106d921b184aaa3075defd02fc2fefcb7eff58 : 2 tests, 1 rouge, java.lang.AssertionError: Action performScrollTo() failed. Reason: Expected exactly '1' node but could not find any node that satisfies: (TestTag = 'starter_remix')
rouge constaté : b90c186f6736dd04b8191d3b5d2d0cc7d2e5104f : rejoué sur fff3cb6c74c9dc76eb8e9f0d1698e42d184801f1 : 4 tests, 1 rouge, java.lang.AssertionError: Failed: assertExists. Reason: Expected exactly '1' node but could not find any node that satisfies: (TestTag = 'take_loop_grown')
rouge constaté : cb8438d4834fed771d86da5f09b4ec2610bd5869 : rejoué sur d5fdebda7eb7638a14e750fac614a4fc9285acbe : 2 tests, 1 rouge, java.lang.AssertionError: the example still sounds on « Mes projets » expected:<false> but was:<true>
rouge constaté : 7eb45d44bd331f38d0c65f8a65d7be6a7f52b6ba : rejoué sur af40f0d38e068b319fe49482943aaa04432e2dbb : 6 tests, 1 rouge, java.lang.AssertionError: expected:<[Intro, Intro 2]> but was:<[Intro 2, Intro]>
rouge constaté : 0bb68ab1a3a1ea550112a666a228dfa066fcdf6e : rejoué sur b2190a96c97c8eab94b14b8cf26d73558bcd251b : 5 tests, 1 rouge, java.lang.AssertionError: the line went unread
rouge constaté : 4cff07503b5e62f77e7ed4527b21f5b4d20d8ae2 : rejoué sur 5622fbad986cd09003d8da23e3972e0ac023ee41 : 1 test, 1 rouge, java.lang.AssertionError: Failed to assert the following: (Text + EditableText = [Pour : Mélodie])
rouge constaté : 861378368b450c47787161336fe4508c333ad236 : rejoué sur e27cceab21ea4e2e7548a912284218e824eb765c : 2 tests, 1 rouge, java.lang.AssertionError: Failed to assert the following: (Text + EditableText = [Pour : Mélodie])

Verdict : 0 bloquant, 0 grave

## Relais du paquet 57 (relecture neuve de la fusion)

Fusion lue : `57b2d115ba1cafd0634793a767c2ac731b867b37`. Relecteur neuf, en lecture seule, sans rejouer de test. Son texte, tel quel (les sha courts d'avant la réfection des messages sont dans `docs/lots/PAQUET-57.md`, à contenu identique) :

> **P-26**
> Parents : 3bd50bbd8a6292b4b5460c124da04adda0cb3e45 (lot) et 50875b55ca80aa9c117deb0a6ceebede99d2f380 (p-20). Fusion : 57b2d115ba1cafd0634793a767c2ac731b867b37 (d6caa14750).
> Vérifié : aucun fichier touché des deux côtés. Nom de partie demandé (`rhythm/RvmSongParts.kt:124-200`, appelé par `session/SessionScreen.kt:870`) : rien vu qui contredise `P17PartNumberTest`, qui porte sur les numéros. Étiquettes `launch_remix` et `welcome_remix`, lues par `RemixFindableTest`, toujours là.
> Bloquant : aucun. Grave : aucun. Mineur : aucun dû à la fusion.
> Non vérifié : les arguments de `PadSoundCard` (nouveau `settings: (Int) -> Unit`) dans `ScreenshotTest` et `C18t88`, non lus en entier ; la compilation le dira.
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

> ## Relecture neuve : fusion de eq/p-55 et balayage du tuto de P-26 (`38701bc920`)
>
> Lecture seule : aucun test, aucun Gradle, aucune écriture. Tête relue : `38701bc920f407606f9f53bca07d0f373c575bd6`.
>
> ### Lu
> - La fusion `f040bcd695` (parents `57b2d115ba` et `84b5558bb5`) et les trois commits qu'elle amène (`ad81707b5a`, `545c826336`, `84b5558bb5`).
> - Le commit `38701bc920` en entier (2 fichiers de textes, 4 lignes ajoutées, 3 retirées).
> - `p-26-rapport.md`, `tuto-sweep/rapport.md` et la partie ajoutée à `p-55-relecture.md`.
> - La sortie brute du robot pour P-26 et P-55, les trois XML JUnit de P-26, `tuto-sweep.sh`, le lanceur des balayages, et la règle du tuto dans `scripts/bench/rapport-zone.py`.
>
> ### Vérifié : la fusion
> - `git show --remerge-diff` est vide : fusion automatique, sans conflit ni retouche à la main.
> - Base commune : `c62f115a16`. Le changement apporté à P-26 est identique à celui de eq/p-55 depuis cette base (même `git patch-id`). Côté P-26, aucun des 5 fichiers concernés n'avait bougé. Rien n'est perdu d'un côté ni de l'autre.
> - Textes seuls : 5 fichiers, tous sous `docs/audits/ultra/` (`p-55-rapport.md`, `p-55-relecture.md`, et `comptes.txt`, `rapport.md`, `screen.tsv` de `tuto-sweep/`).
> - De `57b2d115ba` à `38701bc920`, rien ne change hors de `docs/` : le code balayé est celui de la tête.
>
> ### Vérifié : le balayage
> - `comptes.txt`, `screen.tsv`, `text.tsv` et `validation.tsv` du dépôt sont identiques octet pour octet à la sortie brute de P-26. Les 32 `screen/*.tsv` recollés redonnent `screen.tsv`.
> - Finitions : 8 + 5 + 14 = 27. Les 27 lignes sont toutes « finition », aucune « grave ».
> - Étendue : 1927 étapes, 6761 textes et 15 langues (`*-meta.txt`), 32 cas à l'écran.
> - JUnit : 64 + 1 + 1 = 66 cas, 32 sautés, donc 34 joués, 0 échec, 0 erreur. Les 32 sautés sont tous des `drive`, avec le motif « only with -Phuman.dir ».
> - Comparaison avec P-55 : les deux dossiers bruts sont identiques en entier, fichiers de `screen/` compris. « Identiques à l'octet près » est exact. Ce n'est pas une copie : les dates des fichiers diffèrent (P-55 vers 02:56-02:58, P-26 vers 03:06-03:08).
> - Commit testé : `57b2d115ba` est nommé à l'identique dans `tuto-sweep/rapport.md:1` et `p-26-rapport.md:8`. Le reflog de `/home/user/balayage2` le montre en tête de 02:59:06 à 03:08:36 ; les tests ont démarré entre 03:06:09 et 03:08:11 et leurs XML sont écrits à 03:08:18. C'est bien le commit joué.
> - « P-26 touche la zone du tuto par `RhythmScreen.kt` » : exact selon la définition de `rapport-zone.py`. C'est aussi le seul fichier de cette zone qui diffère entre les codes balayés pour P-55 et P-26.
>
> ### Vérifié : cohérence de `p-26-rapport.md`
> - Pas de contradiction franche. « Dernier code : `861378368b` » (ligne 3) est le dernier code propre au lot, et il est contenu dans `57b2d115ba`, le commit balayé. Le rapport ne dit nulle part que le balayage n'a pas été joué.
>
> ### Défauts
> 1. **Mineur** : `docs/audits/ultra/sieges/petites/controle/tuto-sweep/rapport.md:1`. Le rapport de P-26 remplace celui de P-55 dans le même dossier. Dans cet arbre, `p-55-rapport.md:7` nomme toujours le siège `tuto-sweep` sur `c62f115a16`, alors que le rapport de ce siège dit maintenant `57b2d115ba`. `p-10-rapport.md:28` (`2604cc3eb6`) était déjà dans ce cas. La comparaison P-55 / P-10 / P-14 ne se lit plus que dans l'historique. D'après le code de `rapport-zone.py`, le contrôle de P-55 passe s'il lit la branche eq/p-55, mais refuserait P-55 (« names another commit ») s'il lisait cet arbre-ci. Un dossier par lot l'évite, comme `tuto-sweep-14-lot` et `tuto-sweep-68`. Le même écrasement est à prévoir pour P-21 et P-65, prévus dans la même série.
> 2. **Mineur** : `docs/audits/ultra/p-26-rapport.md:129-134`. La section « Tests joués » ne cite pas le balayage, et le rapport ne dit rien du relais `57b2d115ba`. Seule la ligne 8 en parle. Tous les autres tests cités portent sur `861378368b` ou plus tôt, donc avant le relais ; un lecteur peut croire qu'ils valent pour la branche relayée. Il manque une phrase, comme dans `p-55-rapport.md:139` et `:165`.
> 3. **Mineur** : `docs/audits/ultra/sieges/petites/controle/tuto-sweep/rapport.md:10` et `:14`. « 15 langues, 32 cas à l'écran » peut laisser croire que l'écran est vu en 15 langues. Les 32 cas n'en couvrent que cinq (arabe, allemand, français, hindi, japonais). Les 15 langues valent pour les textes. « Pas mesuré » ne le dit pas.
>
> À noter, sans défaut dans ces commits :
> - L'erreur « sept » au lieu de « six », relevée dans `p-55-relecture.md:121`, a disparu de cet arbre avec la phrase remplacée. Elle reste dans le rapport de la branche eq/p-55.
> - `p-26-relecture.md:3` dit encore « relu : `e9050779f0` » : à mettre à jour en y collant cette relecture.
>
> ### Pas pu vérifier
> - Que l'arbre de `/home/user/balayage2` était sans modification pendant le balayage : il est propre maintenant, le reflog ne prouve pas davantage.
> - Les XML JUnit de P-55 : pas de copie à part trouvée. La comparaison porte sur les sorties du robot.
> - Le comportement du code relayé hors balayage : je n'ai pas cherché de preuve des tests P-26, de la garde transverse ou du self-test rejoués sur `57b2d115ba`, et le rapport n'en cite pas.
> - La fusion du relais `57b2d115ba` et le code du lot n'ont pas été relus ici, comme demandé.
> - `rapport-zone.py` a été lu, pas lancé.
>
> Verdict : 0 bloquant, 0 grave

Verdict : 0 bloquant, 0 grave
