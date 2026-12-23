# Relecture neuve : Pad Live, la ligne des deux prises

relu : db27967f184d94cfc95c5b9c586edaaa7fa1e7db

Base : e703b6b1. Fichiers relus : `app/src/main/java/com/pocketstudio/app/padlive/PadLiveScreen.kt` (noté PLS), `scripts/bench/garde-classes.txt` et le rapport du lot.

## Acceptation utilisée

« Si la ligne tient, elle est lisible et ne recouvre rien ; si elle ne tient pas, elle est vraiment absente de l'arbre (ni composée, ni lue par TalkBack à un endroit faux). Les tests existants ne sont ni modifiés ni sautés ; Lot6PadKeptBandTest reste vert. »

Elle remplace celle de la première relecture (faite sur 29f13351, qui avait compté 1 grave), dont le « ni disparue » a été retiré par le chef. Entre 29f13351 et db27967f, le code de l'appli n'a pas changé : seuls le rapport, la relecture et `garde-classes.txt` ont bougé.

## Le constat le plus lourd de la première relecture

Il disait : à 130 %, la ligne n'est pas dite sur certains téléphones de 360 (PLS:598-600). **Ce n'est plus un défaut.** L'absence est permise, et elle est réelle : la ligne n'est pas composée. Ce n'est pas non plus un recul : le cas `free` reprend la règle de la base, et `kept` ne fait qu'ajouter des écrans où la ligne est dite.

## Constats

1. **Gêne, rapport incomplet : la ligne est absente sur plus d'écrans qu'il ne le dit.** Rapport, « Où la ligne est absente » ; PLS:598-600. Il ne cite que 130 % sur des téléphones de 360. Les relevés de l'équipe, encore sur le disque, montrent aussi, en français (hauteurs utiles) :
   - 411 de large à 130 %, de 784 à 800 dp ;
   - 360 de large à 115 %, à 760 et 768 dp ;
   - à 150 %, de 760 à 872 dp sur 360, et de 800 à 848 dp sur 411.
   - Par calcul seulement : à 100 % sur 360, vers 656 à 690 dp.
   L'acceptation le permet. C'est la phrase du rapport qui est à compléter.

2. **Gêne, calculée et non mesurée : les pads peuvent rapetisser un instant quand « Plus » se replie.** PLS:592-604. Là où la place des notes est réservée (`kept`), la ligne entre dès le début du repli et prend environ 42 dp, alors que « Plus » occupe encore sa hauteur. Les pads perdraient environ 10 dp, puis grandiraient. Dans la base, la ligne n'était pas dite sur ces écrans, donc ce mouvement y serait nouveau. La première relecture écrivait « les pads ne font que grandir » : ce n'est pas prouvé ici. `RepT17PadliveStillPadsTest#thePadsOnlyGrowWhilePlusFolds` ne joue que 360 × 780 à 130 %, où la ligne est absente. Passager, et hors de l'acceptation.

3. **Gêne, maintenue : le commentaire promet plus que le code.** PLS:592-593. Il dit que la ligne se tait quand les pads sont trop bas. Ce n'est vérifié que pour `kept`, pas pour `free`. Le rapport le reconnaît.

4. **Gêne, maintenue : arabe, 360, 130 %, le mot du coin touche deux noms de pads de 3 dp.** PLS:937. Vu par la sonde de l'équipe, pas par la matrice. Déjà là avant le lot selon le rapport ; je ne l'ai pas rejoué sur la base.

5. **Gêne, maintenue : allemand, 411, 130 %, « Acid-303-Loop » est coupé en « Acid-303-Lo / op ».** PLS:934-947. Visible sur la capture. Déjà là avant selon le rapport ; pas rejoué sur la base. Les pads y sont plus bas qu'avant, donc ce « déjà là » mérite sa preuve.

6. **Limite connue, déjà dans la base.** Sur un écran court à 130 %, une note prend encore 14 dp aux pads. Le rapport le dit.

7. **Détail, calculé.** PLS:937 : la marge du nom saute d'un coup à 64 dp de haut (environ 7 dp de moins pour le nom à 130 %). Aucun nom réel trouvé coupé pour cette raison.

8. **Détail, rapport.** « Une bande vide reste sous eux » : sur un écran d'au moins 760 dp, cette bande montre en fait le tempo à portée de pouce (PLS:391-399). Les captures 411 le montrent.

9. **Réglé : `garde-classes.txt`.** Les six classes `CaptureMatrix*` y sont, et aucune n'est dans la liste de `garde-transverse.sh`.

## Vérifié

Par lecture :
- Debout, une ligne non dite n'est jamais composée : `subcompose("line")` n'est appelé que si `said` est vrai (PLS:600-601).
- Couché, téléphone ou tablette, l'appel est lui-même sous condition (PLS:433) ; dite, la ligne est dans la colonne qui défile, comme dans la base.
- Dite puis non dite : la bibliothèque Compose de l'appli (1.12.1) ne garde par défaut aucun morceau qui n'est plus demandé. Lu dans son code compilé.
- La ligne n'existe qu'à ces deux endroits du code.
- La hauteur prévue n'est jamais plus petite que la hauteur dessinée : même style, même largeur, et le texte ne peut que rétrécir.
- Le diff ne touche aucun test, aucun texte, aucune règle de la matrice.

Joué par moi : `scripts/bench/test_garde_transverse.sh` (sans Gradle), 0 rouge, dont « aucune classe jouée deux fois ».

Résultats de l'équipe lus sur le disque, non rejoués :
- les six classes `CaptureMatrix*` : 470 tests, 0 rouge, comme l'écrit le rapport ;
- `Lot6PadKeptBandTest` 1 sur 1, `RepT17PadliveStillPadsTest` 4 sur 4, `RepT17PadliveWordsTest` 15 sur 15, `RepT17PadliveScreenTest` 12 sur 12, `StillPadsEverywhereTest` 5 sur 5, `TalkBackNamesTest` 4 sur 4, `A11yTargetsFixTest` 4 sur 4 ;
- garde transverse : 48 classes, 754 tests, vert.

Captures de l'équipe regardées en entier : 360 en français et en hindi, 360 et 411 en français et en allemand à 130 %, 411 en anglais. Dite, la ligne se lit en entier et ne couvre rien ; absente (hindi), rien ne traîne sur le titre.

## Non vérifié

- Aucun test Gradle lancé (consigne). Le rouge de la base annoncé par le rapport (385 tests, 14 échecs) : preuve non trouvée sur le disque, non rejoué.
- Aucun test ne joue le passage « dite puis non dite » en cherchant la ligne dans l'arbre : prouvé par lecture seulement.
- Le repli de « Plus » image par image là où la ligne est dite (constat 2).
- Le pré-vol de l'équipe sur ce commit : le dernier trouvé date d'avant et était recalé, en partie à cause du verdict de la première relecture.
- TalkBack sur un vrai téléphone ; Pad Live à 150 % et 200 % dans la matrice.

Verdict : 0 bloquant, 0 grave
