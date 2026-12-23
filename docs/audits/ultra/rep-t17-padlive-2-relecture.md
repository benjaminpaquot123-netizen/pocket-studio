# Relecture neuve : Pad Live, la ligne des deux prises

relu : 29f133514dcca83d90ecbbd8a3d46a615e6a3135

Base : e703b6b1. Fichiers relus : `app/src/main/java/com/pocketstudio/app/padlive/PadLiveScreen.kt` (noté PLS) et `scripts/bench/garde-classes.txt`.

## Constats

1. **Grave. À 130 %, la ligne n'est pas dite sur certains téléphones de 360.** PLS:598-600.
   - Mesuré : téléphone 360 × 780 avec ses barres (336 × 708 utiles), texte à 130 %, hindi : `free` et `kept` sont faux (pads à 53,25 dp pour un seuil de 73,6), donc pas de ligne. La capture `phone360/hi_padlive.png` le montre : rien entre les effets et le bas.
   - Mesuré aussi, en français à 130 %, pour 760 à 800 dp de haut utiles : pas de ligne, alors qu'elle est dite à 708 et à 808. Un téléphone plus haut la perd, un plus petit la garde.
   - Attendu par la phrase d'acceptation : « ni disparue », sur 360, dans toutes les langues.
   - À savoir : ce n'est pas une perte par rapport à la base, où la ligne se posait sur le titre. Et un test déjà là (`RepT17PadliveStillPadsTest.kt:144`, 360 × 780 à 130 %) exige justement que la ligne soit absente. La phrase et ce test se contredisent pour ce réglage : le chef doit dire lequel vaut, ou limiter la phrase au texte à 100 %. À 100 %, la ligne est dite partout où c'est mesuré.

2. **Gêne. Le commentaire promet plus que le code.** PLS:592-593 : « where they would get too low for their names, the line is not said ». Ce n'est vrai que dans le cas `kept`. Dans le cas `free` (PLS:598), aucun minimum n'est vérifié : 360 × 780 avec barres, 130 %, français : ligne dite avec des pads de 62,8 dp, et 48,8 dp quand une note arrive. C'est aussi la cause du « dite en petit, absente en plus grand » du constat 1.

3. **Limite connue, déjà dans la base.** Dans ce même cas `free`, une note fait encore perdre 14 dp aux pads, avec ou sans la ligne. Le lot n'aggrave pas ce point, il ne le règle pas.

4. **Gêne. Arabe, 360, 130 % : le mot du coin touche encore le nom de 3 dp.** PLS:937. Les pads font environ 58 dp, donc moins de 64 : la marge reste à 24 dp. Rouge dans la sonde de l'équipe (« حلقة » sur « لوب كيك » et sur « لوب باس »). Déjà rouge avec l'ancienne marge ; le commentaire le reconnaît.

5. **Gêne. Allemand, 411, 130 % : « Acid-303-Loop » est coupé en « Acid-303-Lo / op ».** PLS:934-947. Rouge dans la sonde et visible sur la capture. Déjà rouge avec la marge de 24 dp : ce n'est donc pas la nouvelle marge. Non comparé à la base.

6. **Détail, calculé et non mesuré.** PLS:937 : la marge saute d'un coup à 64 dp. À 130 %, un pad de 64 dp laisse environ 29 dp au nom, un pad de 63,9 dp environ 36. Un nom de deux lignes au plus petit corps demande environ 30 dp. Aucun nom réel trouvé coupé pour cette raison.

## Vérifié

Par lecture :
- Cas `kept` : les pads ont la même hauteur avec et sans note. La place réservée et la place utilisée viennent des mêmes pixels (PLS:597-604).
- La décision ne dépend ni de la note ni de l'état de « Plus » : elle se prend sur la hauteur « Plus » replié. Pendant le repli, les pads ne font que grandir.
- Hauteur prévue et hauteur dessinée : même style, même largeur, même nombre de lignes. Le texte ne peut que rétrécir, donc le dessiné ne dépasse pas le prévu. L'interligne suit bien la taille du texte (lu dans la bibliothèque).
- Une ligne non dite n'est pas composée : rien ne reste en haut à gauche.
- Ordre de placement inchangé (barre, page, pads, effets, « Plus », ligne, bas). Largeurs et hauteurs bornées.
- `garde-classes.txt` : les cinq classes existent et aucune n'est déjà jouée par `garde-transverse.sh`.
- Le diff ne touche aucun test, aucun texte, aucune règle de CaptureMatrix.

Dans les résultats de l'équipe déjà sur le disque (12 h 39 UTC, une minute avant le commit relu) :
- `Lot6PadKeptBandTest` 1 sur 1, `RepT17PadliveStillPadsTest` 4 sur 4, `RepT17PadliveWordsTest` 15 sur 15, `RepT17PadliveScreenTest` 12 sur 12, `RepT17PadliveTakeTest` 5 sur 5, `T11RPadLiveFitTest` 5 sur 5.
- Sondes provisoires de l'équipe : 360, 31 sur 32 ; 411, 31 sur 32 ; tablette 8 pouces, 32 sur 32. Les deux rouges sont les constats 4 et 5. La sonde ne signale pas une ligne absente : elle est verte en hindi (constat 1).
- Quatre captures regardées en entier (allemand 411 ; français, hindi et arabe 360, à 130 %) : là où la ligne est dite, elle ne couvre rien et se lit en entier.

## Non vérifié

- Je n'ai lancé aucun test (consigne). Le passage de l'équipe sur le commit relu, avec les cinq classes CaptureMatrix, n'avait pas rendu ses résultats.
- TalkBack sur un vrai téléphone, et la fluidité pendant le repli de « Plus ».
- La capture à 100 %, la tablette et les autres langues : résultats lus, images non regardées.
- Un effet tenu et un défi ouvert : lus dans le code seulement.

Verdict : 0 bloquant, 1 grave
