# Tri-rejeu v37 (174 défauts « encore à corriger » de PLAN-V37 § a)

Comptes : déjà faits 7, toujours là 129 (bloquants 2, graves 5, gênes 5, détails 117), à vérifier 38 (ids hors base reconstruits et restes R37, non relus), introuvables 0.

Ce qui n'est pas vert :
- PLAN-V37 n'énumère pas les 25 « hors base » ni les 20 restes : reconstruits ici depuis tri-tour16, TRI-RAPPORT-1215 et EN-COURS ; à relire avant tout lot (verdict « à vérifier »).
- « Toujours là » des 122 de la base = fichier présent + aucun commit de correction trouvé ; le code n'a pas été relu ligne à ligne (plafond 6 $). Le rouge de chaque lot tranche.
- Tests rouges : noms proposés (t10_rec_<id>), non écrits.

Déjà faits : SONS-21, TUTOA-21, TUTOB-31, TUTOA-24, TUTOA-16 (commit d7444bec, V36KitCardOnRhythmTest, V36AcidRootTest) ; DIALOG-09 (Guide1ExampleTest) ; SEA-39 (Coquille6GuideKeepsPageTest).

## Lots proposés (13 lots de 4 à 6, bloquants et graves d'abord ; un fichier = un lot)
1. tuto (zone unique, lot 1) : T16-03 (bloquant), T16-04 (bloquant), T16-01 (grave), T16-02 (grave), T16-05 (grave), T16-06 (grave)
2. tuto (zone unique, lot 2) : T16-07 (grave), CMA-44 (gêne), SEA-37 (gêne), TUTOA-19b (gêne), TUTOA-22 (détail), TUTOA-12 (détail)
3. tuto (zone unique, lot 3) : TUTOA-20 (détail), TUTOA-38 (détail), TUTOA-39 (détail), TUTOA-41 (détail), TUTOA-49 (détail), TUTOA-55 (détail)
4. tuto (zone unique, lot 4) : TUTOA-56 (détail), TUTOA-59 (détail), TUTOA-62 (détail), TUTOA-63 (détail), TUTOA-66 (détail), TUTOB-36 (détail)
5. tuto (zone unique, lot 5) : TUTOB-39 (détail), TUTOB-40 (détail), TUTOB-41 (détail), TUTOB-43 (détail), TUTOB-45 (détail), TUTOB-48 (détail)
6. tuto (zone unique, lot 6) : TUTOB-49 (détail), TUTOB-50 (détail), TUTOB-52 (détail), TUTOB-58 (détail), TUTOB-60 (détail), TUTOB-64 (détail)
7. app/.../ui/TopBar.kt : DIALOG-61 (gêne), CMA-67 (détail), CMA-82 (détail), DIALOG-96 (détail), DIALOG-99 (détail), SEA-69 (détail)
8. app/.../library/WizardScreen.kt : DIALOG-113 (gêne), DIALOG-112 (détail), DIALOG-115 (détail), DIALOG-117 (détail), DIALOG-127 (détail), DIALOG-129 (détail)
9. app/.../live/LiveScreen.kt : CMA-100 (détail), CMA-101 (détail), CMA-56 (détail), CMA-98 (détail), LP-15 (détail)
10. app/.../export/ShareSheet.kt : CMA-76 (détail), DIALOG-67 (détail), DIALOG-68 (détail), LP-08 (détail), TUTOA-68 (détail)
11. app/.../session/SessionScreen.kt : SEA-36 (détail), TUTOB-51 (détail), TUTOB-61 (détail), TUTOB-65 (détail)
12. app/.../remix/CutScreen.kt : CMA-01 (détail), CMA-02 (détail), CMA-07 (détail), SONS-12 (détail)
13. app/.../synth/PianoRoll.kt : CMA-34 (détail), SONS-31 (détail), SONS-39 (détail), SONS-71 (détail)

Fichiers à moins de 4 défauts (59 défauts) : à grouper par écran voisin au moment des fiches ; détail dans le TSV.
