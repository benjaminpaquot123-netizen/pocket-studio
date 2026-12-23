# Relecture neuve : Pad Live, la ligne des deux prises

relu : bd27fb4e9973c8da2be68eb7d89a1623300e71fb

Diff relu : a4433e741 → bd27fb4e. Fichiers : `app/src/main/java/com/pocketstudio/app/padlive/PadLiveScreen.kt` (noté PLS), `scripts/bench/garde-classes.txt`, le rapport du lot.

## Acceptation utilisée

« À 100 %, la ligne « ● REC : ta perf… » se lit et ne couvre rien ; à 130 %, sur un petit écran où elle ne tient pas, elle est vraiment absente et TalkBack ne la lit pas. » `RepT17PadliveStillPadsTest` reste comme il est.

Elle remplace la phrase de la fiche et celles des deux relectures passées (« ni disparue », puis « si elle ne tient pas, elle est vraiment absente de l'arbre », sans distinguer 100 et 130 %). L'absence n'est donc plus permise qu'à grand texte : c'est ce qui change le verdict.

## Constats

1. **Grave : à 100 %, sur 360 de large, la ligne n'est pas dite sur certaines hauteurs.** PLS:598-600.
   - Scénario : téléphone de 360 de large, 668 dp utiles (sans la barre d'état ni les boutons du bas), français, texte à 100 %, on ouvre Pad Live : la ligne n'y est pas. La phrase veut qu'elle se lise à 100 % et ne prévoit aucune exception à cette taille.
   - Preuve : sonde de l'équipe sur le disque (`TmpLineTest`, 27 s, non rejouée) : absente à 668 et 680 dp en français, et entre 656 et 692 selon la langue, dans les 15 langues. Mon calcul d'après les formules du code retrouve une seule bande, d'environ 30 dp de haut.
   - Ce n'est pas « elle ne tient pas » : à 656 dp en français, donc plus court, elle est dite. Dans la bande, une note prendrait un peu plus aux pads qu'avant, et la place réservée d'avance les mettrait sous 64 dp : la règle préfère alors se taire.
   - **Pas un recul.** Dans la base (PLS de a4433e741, calcul de `said`), la condition était la même que le cas `free` d'aujourd'hui. Par calcul, la ligne n'y était pas placée sur une bande d'environ 90 dp, qui contient toute la bande actuelle. Elle ne se voyait donc pas non plus à 668 et 680 dp, et restait en plus dans l'arbre au mauvais endroit. Le lot réduit le trou des deux tiers et retire ce fantôme.
   - Téléphones réels (raisonnement sur les tailles d'écran, pas de mesure sur appareil) : 360 × 740 avec 24 + 48 dp de barres = 668 ; 360 × 720 avec 24 dp en haut et 16 à 24 dp pour les gestes = 672 à 680 ; 360 × 760 (format du Galaxy S10e) avec une barre d'état d'environ 36 dp et trois boutons = environ 676. Les 360 × 780 et 360 × 800 courants, avec 72 dp de barres, donnent 708 et 728 : la ligne y est dite. C'est donc une minorité de téléphones, mais elle existe.
   - Aucun test permanent ne joue ces hauteurs.
   - Pour lever ce constat : soit le chef accepte cette bande par une phrase écrite, soit la ligne y est dite.

2. **Gêne, rapport faux sur l'unité : les hauteurs de pad « en dp » sont des pixels.** Rapport, « À savoir », « Prix ». Il écrit 120 puis 103 dp sur 360 × 708. Impossible : quatre pads de 120 dp, plus les espaces et la place des notes, font 560 dp sur 708. D'après PLS:476-492, le pad fait environ 80 dp puis 69 dp ; × 1,5 (densité de l'écran de test), on retrouve 120 et 103. De même, 360 × 740 : environ 86 puis 76 dp ; 411 × 842 à 130 % : environ 97 puis 83 dp. La baisse, d'environ 13 %, reste vraie.

3. **Détail, rapport ambigu.** « `thePadsOnlyGrowWhilePlusFolds` l'exige à 360 × 780 » est écrit dans le paragraphe sur 100 %. Ce test joue 130 %. À 360 × 780 et 100 %, la ligne est dite. Aucun test n'exige l'absence à 100 %.

4. **Gêne connue : le commentaire promet plus que le code.** PLS:592-593. La ligne se tait quand les pads sont trop bas : vérifié pour `kept`, pas pour `free`. Le rapport le dit.

5. **Gêne connue, déjà dans la base.** Sur un écran court, une note prend 14 dp à chaque pad. Le rapport ne le dit qu'à 130 % ; par calcul, c'est vrai aussi à 100 % sur 360 de large, sous la bande du constat 1.

6. **Détail, coût.** PLS:604 : le contenu des pads est redonné neuf à chaque mesure de la page, donc recomposé à chaque image quand « Plus » s'ouvre ou se replie. Aucun ralentissement démontré.

## Vérifié

Par lecture :
- 130 % : une ligne non dite n'est jamais composée (PLS:402 et PLS:600-601). Rien dans l'arbre, donc rien à lire pour TalkBack. La sonde ne trouve aucun fantôme, mais elle n'a joué que 100 %.
- Dite, la ligne a sa place entre les effets et la rangée du bas ; les pads sont mesurés sans elle. Elle ne couvre rien.
- Là où la place des notes est réservée, le pad a la même hauteur avec et sans note (PLS:487-492, PLS:603).
- Couché : même contenu que dans la base, sous condition (PLS:433).
- La fusion n'apporte aucun code : e703b6b1 → a4433e741 ne touche que six fichiers sous `docs/`, et les dossiers `app`, `scripts` et `engine` y sont identiques. Le code de l'appli n'a pas bougé depuis 29f13351.
- Aucun test, aucun texte, aucune exception de la matrice changé par le lot.
- La liste d'absences à 100 % du rapport est exactement celle de la sonde, langue par langue, et 411 n'en a aucune.
- Les 14 échecs de la base sont confirmés par les notes du chef (`EN-COURS.md`, 2026-12-23, 12 h 15 et 12 h 25).
- `garde-classes.txt` : les six classes `CaptureMatrix*` y sont.

Joué : `scripts/bench/test_garde_transverse.sh` (sans Gradle), 0 rouge.

## Non vérifié

- Aucun Gradle lancé (consigne) : les verts du rapport (470 tests de la matrice, 754 de la garde) ne sont pas rejoués, ni leurs résultats relus cette fois.
- L'absence à 115, 130 et 150 % : les hauteurs du rapport ne sont pas recontrôlées une à une.
- Le repli de « Plus » image par image, et les défauts arabe et allemand dits « déjà là ».
- La base à 668 et 680 dp : déduite du code, pas mesurée.
- TalkBack et les hauteurs utiles sur de vrais téléphones. Aucune capture regardée cette fois.

Verdict : 0 bloquant, 1 grave
