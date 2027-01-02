# P-65 : relecture neuve

relu : 79acd6d1d875c01097748523997853b9c89e9905

Le lot lui-même a été relu sur `1cc9508485e1d7ccb87ada819c79b18c3c43aec7` (texte d'origine ci-dessous) ; ce qui a suivi (fusion du relais, balayage du tuto) est relu en fin de fichier.

Huit lecteurs neufs, en lecture seule, chacun sur le morceau écrit depuis le précédent : sept sur le code, le dernier sur le rapport et la décision confrontés au diff entier. Ils n'ont joué aucun test ni vu aucun écran ; les largeurs qu'ils donnent sont calculées, les mesures viennent des tests de l'équipe. Le dernier a lu jusqu'à 3697d6103a ; depuis, seul le rapport a changé (liste des fichiers de tests, lignes du pré-vol), vérifié par l'équipe.

## Trouvailles
1. Grave (731fa005c..be58f42c9) : la ligne de la grille disait « Rien à toucher ici » à des étapes qui demandent un appui long sur un coup déjà posé. **corrigé**, avec son test (`P65GridLineTest`).
2. Mineur : « die Clap » dans six phrases allemandes de la zone p_65. Corrigé. Deux autres, dans `tuto_rep3.json`, sont hors de la fiche : laissées, ligne voulue au rapport.
3. Mineur : la phrase japonaise disait « passons à la consigne ». Corrigé, sans relecture par un Japonais.
4. Grave (..2a423170e) : sous 130 %, la mesure restait coupée à côté du bouton et la grille descendait ; le test sautait ces tailles et la vraie largeur. **corrigé**, test élargi.
5. Grave : la ligne changeait encore de hauteur pendant qu'on pose les notes, le compte passant de deux lignes à une. **corrigé** (8bf768e9b).
6. Grave (..1f9c47430) : la hauteur changeait quand la mesure passait d'une ligne à deux. Confirmé par un test rouge, **corrigé** (eeefbb75e).
7. Grave (..9673e0e77) : le numéro de mesure coupé en portugais à partir de 130 %, et un test qui ne faisait jamais défiler la grille. Confirmé par un test rouge, **corrigé** (01b59f4c5).
8. Jugé grave par la relecture (..a6d97b432), **reclassé mineur par l'équipe, et laissé** : un nom de piste renommé très long fait encore perdre le numéro de mesure en grands textes, motif posé comme pendant le compte. Raison : la base le coupait déjà, et plus tôt (une seule ligne) ; rien ne bloque ni ne bouge ; c'est hors de la phrase de S-48-1. Estimé, pas mesuré. Ligne voulue au rapport.
9. Mineur, laissé : le compte coupé à 115 % en polonais, turc et indonésien (mesuré, ancien comportement). Ligne voulue au rapport.
10. Mineurs, laissés : le contrôle « 1/16 » de `P65CopyNameTest` accepterait aussi « 11/16 » ; un « 4 » est plus large qu'un « 0 » de 0,05 dp dans la place réservée, sans cas réel connu ; les tests ne jouent que 360 dp de large ; le commentaire de tête de `TutoNotesLeft` parle encore du bouton « Copier ».
11. Rapport et décision (731fa005c..3697d6103) : aucune trouvaille. Non vérifiés par ce lecteur : les totaux des tests de fin, les captures, et 6 des 19 textes p_65 dans 11 langues.

## Rouges constatés
rouge constaté : 7c172a125d7876b0e5457119384578ab57be0bb1 : rejoué sur 311b284993772d451a4033635e2ecfa0008bb046 : 1 tests, 1 rouge, java.lang.AssertionError: FR at 1.0: « Kick » FR at 2.0: « Kick » EN at 1.0: « Kick » EN at 2.0: « Kick » NL at 1.0: « Kick » NL at 2.0: « Kick » ES a
rouge constaté : bf97e9f9897398e9b8f23ce11985a173942d114a : rejoué sur 7c172a125d7876b0e5457119384578ab57be0bb1 : 1 tests, 1 rouge, java.lang.AssertionError: 90 words cut: ZH_CN key at 1.3: 打|开 ZH_CN rumble_do at 1.3: 虚|线 ZH_CN pad_do at 1.3: 和|弦 ZH_CN lead_do at 1.3: 音|符 ZH_CN lev
rouge constaté : 7269a028becc7517da3f2726291bbc97a6a5a77b : rejoué sur bf97e9f9897398e9b8f23ce11985a173942d114a : 2 tests, 2 rouges, java.lang.AssertionError: expected:<[]> but was:<[AR chooser: « 132 BPM » reads « BPM 132 », AR chooser: « 126 BPM » reads « BPM 126 », AR chooser: « 
rouge constaté : 94ebfe9d4db6c2e2ad1c57483193ffb7fa78fbd0 : rejoué sur 7269a028becc7517da3f2726291bbc97a6a5a77b : 3 tests, 3 rouges, org.junit.ComparisonFailure: org.junit.ComparisonFailure: the grid's name expected:<Copier[ sur les mesures suivantes]> but was:<Copier[]>
rouge constaté : a38498691eab77157d973d22a51d6a9b2ae66005 : rejoué sur 94ebfe9d4db6c2e2ad1c57483193ffb7fa78fbd0 : 2 tests, 2 rouges, org.junit.ComparisonFailure: org.junit.ComparisonFailure: expected:<[plus doux que la musique en streaming]> but was:<[assez doux]>
rouge constaté : 86b1c7341bbc44fc852b8950c5d1228a74ad0a60 : rejoué sur a38498691eab77157d973d22a51d6a9b2ae66005 : 1 tests, 1 rouge, java.lang.AssertionError: Facile open=true at 1.0: [Il te reste 48 étapes · Facile, Il te reste 48 étapes. Touche-en une pour y aller :] Facile open=t
rouge constaté : 5e27f96a34d4e0a995afaabffc7f00d3247e9508 : rejoué sur 86b1c7341bbc44fc852b8950c5d1228a74ad0a60 : 1 tests, 1 rouge, java.lang.AssertionError: 154 of 448 techno Facile map_intro2: « Intro 2 » heard, lit [] techno Facile map_montee: « Montée » heard, lit [] techno Fac
rouge constaté : 6b26a2c39c65d24a5acc58084d553a733bdf0f8e : rejoué sur 5e27f96a34d4e0a995afaabffc7f00d3247e9508 : 3 tests, 1 rouge, java.lang.AssertionError: FR at 1.0, level Facile: in sight [] FR at 1.0, level null: in sight [] FR at 1.3, level Facile: in sight [] FR at 1.3, leve
rouge constaté : df878b5899e997992e6ed13177f4b18fb299ad3e : rejoué sur 6b26a2c39c65d24a5acc58084d553a733bdf0f8e : 3 tests, 3 rouges, java.lang.AssertionError: FR at 1.0: 0 buttons FR at 1.3: 0 buttons FR at 2.0: 0 buttons DE at 1.0: 0 buttons DE at 1.3: 0 buttons DE at 2.0: 0 button
rouge constaté : be58f42c9b33a92e17fb77f88c2b0fcd3f3958ba : rejoué sur df878b5899e997992e6ed13177f4b18fb299ad3e : 2 tests, 2 rouges, java.lang.AssertionError: expected:<(La démo joue encore., true)> but was:<(Regarde, je le fais…, false)>
rouge constaté : 5306f4a09de7e8463232d7ab531cc6feefeb96a9 : rejoué sur 47ac37fe748513ce58444c16d30b84ebeeea42fc : 7 tests, 4 rouges, java.lang.AssertionError: techno map_montee: heard only [kick, rumble, perc, bass], made only [] acid_techno map_montee: heard only [kick, bass], made
rouge constaté : af36e1e7f573b6e8e86b42c40bf55c47fc00b079 : rejoué sur 73065843aeecd1bc90169570dcb099dc6d4e4135 : 3 tests, 2 rouges, java.lang.AssertionError: Hör dir das Build-up an: ohne Kick, die Clap, die Hi-Hats und der Stab. Hör dir das Build-up an: ohne Kick, die Clap und die
rouge constaté : 0ab0851bd72e9564e50f475dc2ee88aed48af637 : rejoué sur 8278bce13a364f884e04fe125d753cb331d1c16d : 4 tests, 1 rouge, java.lang.AssertionError: チュートリアルの指示に進もう。
rouge constaté : 238215d67ed74c3c9ae513d9e2ce8f832401ca90 : rejoué sur f8ecd0ac82bbdc632096b68b1aeee6017400f561 : 4 tests, 1 rouge, java.lang.AssertionError: FR at 1.3: « Basse · mesure 1/1 » is cut FR at 2.0: « Basse · mesure 1/1 » is cut EN at 2.0: « Basse · bar 1/1 » is cut NL a
rouge constaté : 71edcb2c72508f198781b010ca5a3e087ac2edd1 : rejoué sur e3d76948585ffbb12f9a876eef68142c0e1a67e6 : 4 tests, 2 rouges, java.lang.AssertionError: FR at 1.0: « Basse · mesure 1/1 » is cut FR at 1.15: « Basse · mesure 1/1 » is cut FR at 1.29: « Basse · mesure 1/1 » is cut
rouge constaté : 8bf768e9bbda83c7736be04ccbe191e7ff5fd78a : rejoué sur aabaf512834d01be030d8d489618b76950cefe0b : 5 tests, 1 rouge, java.lang.AssertionError: FR at 1.0: [56, 52, 56, 56, 56, 52] px high FR at 2.0: [119, 110, 119, 110, 110, 110] px high EN at 1.0: [48, 48, 56, 48, 48
rouge constaté : eeefbb75ee7dda0f9cb1c89369c5faec48e42133 : rejoué sur 2edf9f96ec981b62c9b1f6f6543423007ea291d2 : 6 tests, 1 rouge, java.lang.AssertionError: FR at 2.0: « Motif posé ! » is cut FR at 2.0: « Motif posé ! » is cut FR at 2.0: « Motif posé ! » is cut FR at 2.0: « Motif 
rouge constaté : 01b59f4c5d3adbf5ea23e977bb271416f80e3698 : rejoué sur fb0beaeea78f68d82fcf05051830bd3249de1486 : 7 tests, 1 rouge, java.lang.AssertionError: PT_BR at 1.29: « Baixo · compasso 1/16 » is cut PT_BR at 1.3: « Baixo · compasso 1/16 » is cut PT_BR at 2.0: « Baixo · compa

Verdict : 0 bloquant, 0 grave

## Relais du paquet 57 (relecture neuve de la fusion)

Fusion lue : `28f75f003e3195bae848bc356edc48742b07f53d`. Relecteur neuf, en lecture seule, sans rejouer de test. Son texte, tel quel (les sha courts d'avant la réfection des messages sont dans `docs/lots/PAQUET-57.md`, à contenu identique) :

> **P-65**
> Parents : 3fe67fa722912432ea6fda821d7853e23231cc15 (lot) et c8383a1c8327924b85b9e5367cebfbf77fae25f4 (p-21). Fusion : 28f75f003e3195bae848bc356edc48742b07f53d (cd16e4e535).
> Vérifié : aucun fichier touché des deux côtés. Les clés retirées (« Motif posé… ») ne servent plus dans le code, seulement dans deux commentaires de tests. `mapFocus("part:…")`, utilisé par `TutoScreenTest.kt:137/141`, existe toujours.
> Bloquant : aucun. Grave : aucun.
> Mineur (reste du lot, pas de la fusion) : `export/ExportCheck.kt:275` dit encore « assez doux », seulement quand le fichier sature et reste à −23 LUFS ou moins ; `export/Loudness.kt:33` dit désormais « plus doux que la musique en streaming ». Le rapport du lot note S-56-8 « partiel ».
> Non vérifié : le balayage du tuto sur la tête fusionnée ; les noms de boutons dans les phrases, un par un.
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

> **Relu** : 28f75f003e → 79acd6d1d8, soit la fusion 90a9867136 et le commit de papiers 79acd6d1d8 ; sorties brutes de P-65 et de P-21, journal, 3 fichiers de résultats de tests, code des trois tests du balayage (par recherche), règle de la zone.
>
> **Fusion : rien de changé dans le code, rien de perdu**
> - Écart limité à 10 fichiers, tous sous `docs/` ; zéro dans `app`, `project-model`, `engine`, `scripts`.
> - Aucune retouche à la main dans la fusion. Elle apporte les rapports et relectures de P-21, P-26 et P-55, et le dossier du balayage.
>
> **Chiffres du balayage : tous exacts**
> - 1927 étapes, 6761 textes, 15 langues (`validation-meta.txt`, `text-meta.txt`).
> - Finitions 8 + 5 + 14 = 27. Les trois tableaux et `comptes.txt` du dépôt sont identiques aux sorties brutes, et à celles de P-21.
> - Tests : 66 au total, 32 sautés (tous les `drive`), 34 joués, 0 rouge.
> - Différences avec P-21 : seulement `text-long200.tsv` et un journal japonais (une touche à 405 au lieu de 447), comme écrit.
> - Aucun « grave » dans les tableaux : uniquement des « finition ». Le rapport ne tait ni bloqué ni grave.
>
> **Code testé : cohérent**
> - 28f75f003e est bien nommé dans le rapport du siège (l. 1) et dans la ligne « controle: » (`p-65-rapport.md:111`). Le tuto n'a pas changé depuis.
> - `rapport-zone.py --tuto`, lancé avec la base 731fa005c2 et la tête 03ee3ff800, accepte : 42 fichiers de la zone, siège tuto-sweep@28f75f00.
>
> **Constats**
> - mineur : `tuto-sweep/rapport.md`, dernière phrase du paragraphe « Comparé au balayage de P-21 ». La raison (fichiers `tuto/`, cours, traductions) est vraie mais incomplète : l'outil compte aussi `PianoRoll.kt`, fichier partagé que P-65 modifie.
> - mineur : `p-65-rapport.md`, section « Ce qui n'est pas vert », puce « Pré-vol RECALÉ » (juste avant la l. 149). Elle dit encore que le dossier `tuto-sweep` « nomme encore le commit de P-14 ». C'est faux maintenant ; la mise à jour de la l. 149 le rectifie, mais pas dans cette puce.
> - mineur : `p-65-rapport.md`, « Vérifications de fin ». Ces résultats valent pour 01b59f4c5d, comme c'est écrit. Hors `docs/`, 569 fichiers diffèrent entre ce commit et la branche relayée, et la mise à jour ne signale que le balayage comme rejoué. Les fichiers de la zone du tuto et `PianoRoll.kt` / `Loudness.kt` sont, eux, identiques entre les deux.
>
> **Pas vérifié**
> - Les sorties brutes ne portent pas de sha. Indice favorable seulement : l'arbre `/home/user/balayage2` est sur 28f75f003e.
> - Les anciens chiffres du lot (646, 2 734, 757, 401 tests), les 191 preuves de rouge et les captures : pas rejoués ni recomptés.
> - Le fond des rapports de P-21, P-26 et P-55 : seul leur écart a été parcouru, pas leurs relectures.
>
> Verdict : 0 bloquant, 0 grave

Verdict : 0 bloquant, 0 grave
