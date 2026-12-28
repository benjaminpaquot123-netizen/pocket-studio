relu : bfc1b2160e5b23f2eb4cffae3bb28faae9f7377e

# Relecture neuve : lot T18-03

## Ce que j'ai lu
Relecteur neuf : je n'ai pas écrit ce code. **Je n'ai rien exécuté** (ni test, ni Gradle, ni CI, ni capture) : tout vient de la lecture. « Tenu » veut dire « tenu à la lecture ».
Lu : la différence `144e984f0d..bfc1b2160e` de `app/src/main`, les tests T1803*, les anciens tests modifiés (C18t39LookTest, C18t39UpdateKeptTest, C18t39UpdateRefusedTest, RetouchAsksTest), des tranches de `CutScreen.kt`, `CutModel.kt`, `StemBoardRouter.kt`, `PadPick.kt`, `CutShelf.kt`, `CutShelfStore.kt` et `SongCuts.kt`, le rapport et les décisions du lot.

## Un constat par défaut
- **V2-019** (130 %, courbe et un bout à cocher) : tenu. Tests à 360 et 411×450 et à 392×700, sans défiler, avec un bout vraiment coché.
- **V2-059** (très grands caractères) : tenu. Tests à 200 %, 360 et 411×430 et 392×690. Les tailles non jouées sont dites dans le rapport.
- **V2-090** (les trois envois sans défiler) : tenu téléphone debout. Exception déclarée : passage placé par l'écran seul, texte normal, écran court. Téléphone couché : constat 1.
- **V2-046** (« Mettre à jour aussi » visible) : tenu téléphone debout. Couché : constat 1.
- **V2-045** (« garde l'ancien bout » reste dit) : tenu pour une partie du morceau, avec les limites déclarées. Dans le Live, la phrase peut rester à tort : constat 2.
- **V1-035** (atelier : seulement les bouts demandés) : tenu pour les bouts neufs. `CutModel` n'envoie à l'étagère que ce que `asked()` laisse passer. Les vieux bouts sans marque restent, c'est déclaré.

## Constats
1. **gêne, absent du rapport : téléphone couché, les envois sont dans ce qui défile.** Scénario : écran d'au moins 620 dp de large et de moins de 560 dp de haut, je choisis un bout. La barre des envois et « Mettre à jour aussi » sont en bas de la colonne de droite, qui défile ; il faut sans doute la faire défiler (non mesuré). `CutScreen.kt:413` (`wide`), `:448` (`sendsPinned` exclut `wide`), `:551-563`. La position couchée est permise (`AndroidManifest.xml:52`). Les envois étaient déjà là dans la base : pas une régression. Aucun test T1803 ne couvre ce cas, et `docs/decisions/t18-03.md` dit que ces boutons « restent en bas de l'écran, hors de ce qui défile », sans cette exception.
2. **gêne : « garde l'ancien » reste après une remise dans le Live.** Scénario : un bout sert dans le Live, je le déplace, je fais « Mettre à jour aussi », puis je le remets dans le Live depuis l'atelier. L'écran dit encore que le Live garde l'ancien, car seule une arrivée dans le morceau (`TRACK`) est reconnue. `CutScreen.kt:1153-1156`. Le cas 1 du rapport ne parle que de « la même partie ». Dans la base, un bout sans pad gardait déjà la phrase fausse ; si des pads étaient mis à jour, la phrase disparaissait : là, c'est nouveau.
3. **détail : phrase inexacte dans les décisions.** Elles disent que « chaque scène du Live » est nommée. Un usage du Live ne porte aucune scène : il n'y a qu'une ligne « Live ». `StemBoardRouter.kt:692-693`.
4. **détail : gravités qui ne concordent pas.** Le tableau du rapport met « gêne » aux six défauts, ses lignes `corrige:` disent « moyen ».
5. **détail : « Début ici » ou « Fin ici » sans effet ne compte pas comme un choix.** Scénario : écran court, texte normal, la barre est déjà à la tête de lecture, je touche « Début ici ». `place` rend faux, le passage n'est pas marqué choisi, et les envois restent dans ce qui défile. `CutModel.kt`, `place`, vers :413.

Limites déclarées par le lot : gravité honnête. Une partie remise après 6 s encore dite ancienne, des bornes oubliées au redémarrage, des vieux bouts sans marque, un geste annulé sur une autre piste : gêne ou détail. À la lecture, aucune ne perd de travail.

Regardé, rien trouvé à redire :
- ↶ : un seul pas pour le choix du menu, et un bout envoyé reste « demandé » après ↶.
- Couper, déplacer ou mettre en boucle un bout posé par l'écran en fait un bout demandé.
- Enregistrement : `sanitized` ne touche pas aux identités, donc la marque survit à la réouverture. Un bout et « Un bout » de mêmes bornes gardent tous deux leur marque et restent hors de l'atelier.
- Autres projets : les bouts demandés passent en premier dans la limite de 64 ; les pistes non touchées sont gardées.
- Passage qui suit d'une piste à l'autre : rien de cassé vu.
- Anciens tests : aucun affaibli. C18t39LookTest remplace des attentes en citant la phrase V1-035 et vérifie toujours l'annulation par une réouverture ; les trois autres sont plus stricts (visible sans défiler).

Conseil : écrire l'exception du constat 1 et corriger la phrase du constat 3 dans les textes du lot ; les constats 1 et 2 peuvent aller dans un lot suivant.

Verdict : 0 bloquant, 0 grave
