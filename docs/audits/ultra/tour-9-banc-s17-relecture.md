# Tour 9, lot banc-s17 : relecture neuve
Relu : bf25f3ba

## Diff lu
`git diff 0fdbdf9c3...bf25f3ba` : deux commits, f48601ef et bf25f3ba. Un seul fichier change : `docs/audits/ultra/tour-9-banc-s17-rapport.md` (nouveau). Rien d'autre n'est touché : ni code de l'appli, ni autre rejeu, ni CI, ni CLAUDE.md.

Fichiers relus aussi :
- le rejeu `t9-s17-glisse-pointille` (start, cmd-1 à cmd-6, oracle) ;
- `S17TutoRollBringsDottedTest.kt` ;
- le passage « Tour 9, S17 » de `PianoRoll.kt` (l. 1279 à 1300).

Points vérifiés :
- **L'oracle a déjà été réécrit, c'est exact.** Les commits 62594c7d et 3e640f92 (lot ec17s17) l'ont réécrit, et ils descendent de la base. L'oracle attend « Faltam tocar 9 notas pontilhadas ». Il exige aussi l'absence de « Faltam tocar 10 notas pontilhadas ».
- **L'oracle juge le vrai défaut.** Après l'amenée, il reste 10 notes. Le compte ne passe à 9 que si le glissé pose la note. Si le rouleau défile, le « 10 » reste et le rejeu échoue. Le geste est bien un glissé (`glisse`).
- **La mutation vise le bon endroit.** Le correctif nommé existe dans `PianoRoll.kt` (`tutoTapTarget` sous `TutoHints.active`). La mutation `if (false && …)` le neutralise bien.
- **Le test cité existe.** La ligne « chemin: … | test: … » nomme un vrai @Test : `S17TutoRollBringsDottedTest#theDottedNotesComeInSightAndTakeTheTouch`.
- **1970d4b8 est bien un commit de docs.**

## Bloquant
Aucun.

## Grave
Aucun.

## Moyen / mineur
- Le @Test cité touche la note mais ne la glisse pas. Le glissé n'est couvert que par le rejeu, ce que le rapport dit. Aucun test unitaire ne couvre le glissé S17 (reste hors lot).
- La ligne `fichiers:` cite ce fichier de relecture, commité après bf25f3ba. C'est attendu.
- Les preuves « vert » et « rouge sous mutation » reposent sur des journaux hors git, dont l'extrait est recopié dans le rapport.
- Deux textes sont périmés, hors lot :
  - le KDoc du test parle encore de « Falta tocar 1 nota pontilhada » et de « La4, Do5, Mi5 » ;
  - `tour-9-L7-rapport.md` l. 69 décrit l'ancien rejeu.
- Le contraste de « Faltam tocar … » est de 4,18:1 : reste connu, déjà noté.

Verdict : 0 bloquant, 0 grave
