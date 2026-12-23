# Relecture neuve : Pad Live, la ligne des deux prises

relu : f9b245afdb5d4f6c7d34df0907c3d64b286cffc5

Diff relu : a4433e741 → f9b245af. Fichiers : `app/src/main/java/com/pocketstudio/app/padlive/PadLiveScreen.kt` (noté PLS), `scripts/bench/garde-classes.txt`, le rapport du lot.

## Acceptation utilisée

« À toute taille de texte, là où la ligne est dite, elle se lit et ne couvre rien ; sinon elle est vraiment absente et TalkBack ne la lit pas. »

Elle remplace toutes les précédentes, dont celle de la dernière relecture, qui n'acceptait l'absence qu'à 130 %. Cette relecture comptait 1 grave : à 100 %, sur 360 de large, la ligne manque sur une bande étroite (selon la langue, entre 656 et 692 dp utiles). **Ce grave est levé** : l'absence est maintenant admise à toute taille, et la ligne y est vraiment absente.

La nouvelle phrase ajoute en échange « à toute taille de texte, là où la ligne est dite, elle se lit ». C'est ce qui fait compter le constat 1, que les relectures passées n'avaient pas.

## Constats

1. **Grave, par calcul : téléphone couché, en allemand, à partir de 130 %, la ligne est dite mais coupée par « … ».** PLS:433 et PLS:660-665.
   - Scénario : téléphone de 800 × 360 couché, trois boutons système sur le côté (48 dp), allemand, texte à 130 %. On ouvre Pad Live et on fait défiler la colonne de droite jusqu'à la ligne.
   - Couché, la ligne est dite sans condition de place (PLS:433). La colonne fait 36 % de la largeur (PLS:457), soit 262 dp, donc 524 dp pour deux lignes. À la plus petite taille permise (`FitText.kt`, 9 sp à 130 %), la phrase allemande fait 548 dp. Aucune coupure de ligne ne peut la faire tenir : il en faut trois, deux sont permises, la fin (« … in einem Baustein ») se perd.
   - Même résultat à 150 et 200 %, car le plancher reste à la même taille réelle. Par calcul, l'allemand est coupé tant que l'écran utile fait moins d'environ 793 dp de large (802 à 200 %). À 100 et 115 %, il tient. Français et néerlandais à 200 % sont à la limite sous 720 dp : trop juste pour trancher.
   - **Pas un recul** : la base a le même texte, la même taille minimale, la même colonne et la même absence de condition. Le lot ne l'a ni créé ni aggravé.
   - Personne ne l'a vu parce que la sonde ne joue que debout, que `RepT17PadliveWordsTest` ne joue le couché qu'à 100 %, et que la matrice tolère tout texte raccourci par « … » dans Pad Live (`CaptureMatrixTest.kt:179`, règle « padlive…, ellipsized »).
   - Limite de la preuve : calcul avec la police du dépôt, aucun écran rendu. À confirmer par un test rouge : couché, 800 × 360 avec 48 dp de marge, allemand, 130 %.
   - Pour le lever : que la ligne tienne ou se taise aussi couché, ou que le chef limite par écrit l'acceptation au téléphone debout.

2. **Gêne : « toujours à sa taille entière » n'est pas prouvé, et c'est faux par calcul.** Rapport, « Phrase d'acceptation ».
   - La sonde lit la taille demandée, pas la taille dessinée : Compose rend, à qui l'interroge, le style d'origine du texte et non le style rétréci (vérifié dans le code compilé de `TextAnnotatedStringNode`). `minDp` vaut donc toujours 11 × l'agrandissement.
   - Par calcul, debout à 200 %, la ligne rétrécit sur 360 de large dans les 10 langues en lettres latines calculées, et sur 411 dans 8 sur 10. En français à 200 % : environ 15 dp au lieu de 22 sur 360, 18 sur 411. Elle reste plus grande qu'à 100 % (11 dp) : elle se lit. La phrase du rapport est à retirer, pas le code.

3. **Gêne : aucun test permanent ne garde l'acceptation à 115, 150 et 200 %.** La sonde est retirée. `RepT17PadliveWordsTest` joue 100 % seulement ; à 130 %, il reste la matrice et `RepT17PadliveStillPadsTest`, sur quelques écrans.

4. **Gêne connue : le commentaire promet plus que le code.** PLS:592. La ligne se tait quand les pads sont trop bas : vérifié pour `kept`, pas pour `free`. Le rapport le dit.

5. **Gêne connue, déjà dans la base.** Sur un écran court, une note prend 14 dp à chaque pad. Le rapport ne le dit qu'à 130 % ; par calcul, c'est vrai aussi à 100 % sur 360 de large.

6. **Prix annoncé.** Là où la ligne apparaît maintenant, les pads sont plus bas d'environ 13 % (rapport, « Prix », dont l'unité est corrigée).

7. **Détail.** PLS:604 : le contenu des pads est redonné neuf à chaque mesure de la page. Aucun ralentissement démontré.

## Ce que mesure la sonde de l'équipe

- **Nombres : justes.** Recomptés : 75 lignes (15 langues × 5 tailles), 1579 dites + 821 absentes = 2400. Les absences par taille du rapport sont exactes.
- **Coupure : bonne mesure, debout.** Elle cherche un texte qui déborde ou finit par « … ». Elle ne voit pas un mot partagé entre deux lignes.
- **Recouvrement : mesure partielle.** Elle compare la ligne aux éléments que TalkBack connaît, à 1,5 pixel près. Elle ne voit ni un dessin sans étiquette ni un cadre. La lecture du code comble ce trou : la ligne a sa propre place.
- **Fantôme : bonne mesure.** Elle cherche la ligne présente dans l'arbre mais non placée, ce qui était le défaut d'origine.
- **« Taille entière » : ne mesure rien** (constat 2).
- **Angles morts** : couché (constat 1), tablette, toute autre largeur que 360 et 411, hauteurs entre deux pas de 20 dp, note affichée, « Plus » ouvert, défi, musique en marche, vrai TalkBack, vrai téléphone.

## Vérifié

- Une ligne non dite n'est jamais composée (PLS:402, PLS:600-601 ; couché, PLS:433). Rien dans l'arbre, donc rien à lire pour TalkBack.
- Debout, la ligne dite est placée entre les effets et la rangée du bas ; les pads sont mesurés sans elle. Couché, elle a sa place dans la colonne qui défile. Elle ne couvre rien.
- La hauteur réservée debout est celle de la taille entière, deux lignes au plus (PLS:667-676) : la ligne rétrécie n'en prend jamais plus.
- La sortie de la sonde sur le disque concorde avec le résultat de test enregistré (premières lignes comparées), et la compilation notée est réussie.
- `garde-classes.txt` : les six classes `CaptureMatrix*` y sont.

## Non vérifié

- Aucun Gradle lancé (consigne) : ni la sonde, ni les 470 tests de la matrice, ni les 754 de la garde ne sont rejoués.
- Les constats 1 et 2 sont des calculs, pas des écrans mesurés. L'hindi, l'arabe, le japonais, le coréen et le chinois ne sont pas calculés.
- La place du nom d'un pad à 200 % (PLS:937) : environ 7 dp de moins que dans la base sur un pad de 64 dp ou plus, effet non mesuré.
- TalkBack et les hauteurs utiles sur de vrais téléphones. Aucune capture regardée cette fois.

Verdict : 0 bloquant, 1 grave
