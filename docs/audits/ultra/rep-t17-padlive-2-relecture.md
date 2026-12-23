# REP-T17-PADLIVE-2 : relecture neuve

relu : 81d382fdff361b3cdc592e42f9ccb8c7400823a6

Base de comparaison : `a4433e741`. Aucun Gradle lancé, aucun code ni rapport modifié. `PLS` = `app/src/main/java/com/pocketstudio/app/padlive/PadLiveScreen.kt`.

## Acceptation utilisée

« Téléphone debout : à toute taille de texte, là où la ligne est dite, elle se lit et ne couvre rien ; sinon elle est vraiment absente et TalkBack ne la lit pas. »

Elle remplace toutes les précédentes. Le défaut couché part dans un lot à part. Une régression par rapport à la base compte toujours, où qu'elle soit.

La relecture précédente comptait un défaut de rang grave : couché, la ligne finit par « … » en allemand à gros texte. Il ne compte plus ici : il est hors de l'acceptation, il existait déjà dans la base, et le rapport le décrit fidèlement (contrôle plus bas).

## Constats

1. (grave) **Des noms de pads entiers dans la base sont maintenant coupés, à 130 %, sur un téléphone de 360 × 780.** PLS:937 et suivantes.
   - Vu sur les captures de l'équipe (`/tmp/claude-0/s/599423763663/scratchpad/cap3/phone360/`, `es_padlive.png`, `de_padlive.png`, `nl_padlive.png`, 708 dp utiles) :
     - espagnol, cinq noms : « Bucle de … » **deux fois** (kick et basse ne se distinguent plus), « Bucle Aci… », « Grito “Go… », « Hi-hat ab… » ;
     - allemand, trois noms : « Acid-30… », « Ruf „Go … », « Offene Hi… » ;
     - néerlandais, trois noms : « Acid 303… », « Kreet ‘Go… », « Open hi-… ».
   - Cause : dès qu'un pad fait 64 dp, la place gardée pour le mot du coin passe d'un coup de 24 à 31,2 dp. Ces pads font 64,7 dp. Il reste 29,5 dp au nom, et deux lignes à la plus petite taille en demandent 29,7 : il n'en garde qu'une.
   - Dans la base : même hauteur de pad (la ligne y est déjà dite, même condition), 24 dp gardés, donc 36,7 dp pour le nom : deux lignes tiennent. Témoin dans les mêmes captures : en français, les pads sont plus bas (63 dp, sous le seuil, donc 24 dp gardés) et « Boucle de / kick » s'écrit entier sur deux lignes.
   - Même cause ailleurs, par calcul seulement : à 130 %, 360 de large, vers 796 à 836 dp utiles, un nom de trois lignes (« Okrzyk „Go go go!” » en polonais, « Teriakan “Go go go!” » en indonésien) tient dans la base et plus dans le lot, dont les pads y font 74 à 80 dp.
   - Pourquoi c'est resté vert : la matrice classe tout texte coupé de Pad Live en Mineur toléré (`app/src/test/java/com/pocketstudio/app/audit/CaptureMatrixTest.kt`, lignes 179-180). Le rapport n'en parle pas, alors qu'il dit avoir regardé cet écran en espagnol.
   - Test rouge proposé : 360 × 780, 130 %, es, de et nl : aucun `padlive_name_*` ne finit par « … » ; vert sur la base, rouge sur le lot.
   - Piste, non essayée : ne garder la place en plus que si le nom tient encore entier ; sinon rester à 24 dp.
2. Gêne : aucun test permanent ne tient l'acceptation à 115, 150 et 200 %. La preuve est une sonde retirée.
3. Gêne : le commentaire de PLS:592 promet que la ligne n'est pas dite quand les pads sont trop bas pour leurs noms ; le code ne le vérifie que dans un des deux cas (`kept`, pas `free`). Déjà ainsi dans la base.
4. Prix annoncé dans le rapport : là où la ligne apparaît, les pads baissent (80 à 69 dp, 87 à 77, 97 à 83).
5. Détail : le contenu des pads est redonné à chaque mesure (PLS:604). Aucun ralentissement démontré.

De l'ancienne relecture : la phrase « toujours à taille entière » a été corrigée dans le rapport, réglé. Une note qui prend 14 dp aux pads sur écran court existait déjà dans la base.

## Vérifié

- Ligne debout, code (PLS:572-615) : non dite, elle n'est jamais composée, donc absente pour TalkBack ; dite, elle a sa propre place au-dessus de la rangée du bas. Aucune violation de l'acceptation trouvée.
- Sonde debout recomptée dans le fichier brut : 2400 écrans, 1579 dites, 821 absentes, 0 fantôme, 0 coupure, 0 recouvrement. Conforme au rapport.
- Couché : les mesures du lot et de la base sont identiques, 1200 écrans, 28 coupures. Allemand à 130, 150 et 200 % à 640, 692, 720 et 752 ; français à 200 % à 640 et 692. Conforme au rapport.
- `garde-classes.txt` : six classes ajoutées, sans double jeu.
- Aucun changement de code entre `29f133514d` et la tête relue.
- Captures regardées, téléphone 360 à 130 % : écran entier en fr, pl et nl, pads seuls en es et de, quelques pads en id.

## Non vérifié

- Aucun test rejoué. « 48 classes, 754 tests, vert » vient du journal de l'équipe.
- La base n'a pas été rendue à 130 % : son nom entier se déduit du code et du témoin français.
- Ni téléphone ni vrai TalkBack. Sonde debout muette sur : note affichée, « Plus » ouvert, défi, autres largeurs, hauteurs entre deux pas de 20 dp.
- Noms de pads en arabe, hindi, japonais, coréen et chinois : non contrôlés.

Verdict : 0 bloquant, 1 grave
