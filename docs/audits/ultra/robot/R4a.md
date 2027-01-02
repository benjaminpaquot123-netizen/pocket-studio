# R4a : robot, avant le départ (D25, D13)

Branche `eq/robot-r4a`, depuis eef9f1660. Commits : rouge edd16ad4, vert cc3eae42, corrections de relecture 5eedd6ae et 7247fc93.

## Fait
- D25 : `SuiviVolume` (EssaiEclair.kt) écrit dans le carnet, par `carnet.add` (Carnet.kt et Rapport.kt non touchés), des lignes NOTE `volume;depart;n/max`, `volume;change;…`, `volume;fin;…` (« coupé », « silencieux » si besoin). `HautParleurReel` (MicroReel.kt) écrit ses propres réglages : `volume;robot_regle;n/max;avant=n/max` puis `volume;robot_remis;n/max`, jamais lus comme un changement de l'utilisateur.
- D13 : l'étape « écran éteint » (ToutTester.kt) lit d'abord le délai de veille (`Veille.lire`) ; s'il dépasse l'attente : feu gris et « pas joué : veille réglée à N min » (ou « veille désactivée »), sans attendre.

## Preuves
- Rouge : `AvantDepartTest` ne compilait pas (`veilleMs` absent, `HautParleurReel(context, carnet)` absent).
- Vert : `AvantDepartTest` 5/5, `HautParleurReelTest` 1/1 ; `com.pocketstudio.bentest.*` 63 classes, 0 échec ; `garde-transverse.sh` VERT (14 classes, 550 tests).

## Relecture neuve (sous-agent) : 4 défauts
- `question()` sans ligne `fin` si aucun style réussi : corrigé.
- Cache du dernier volume qui survivait à « Recommencer » : corrigé (le carnet se reconnaît à sa première ligne ; test neuf).
- Passage qui s'ouvre sur le micro sans ligne `depart` : corrigé (`relever()` avant le réglage).
- Restant, hors zone : pas de ligne `fin` à la fin des passages micro, oreille, scénarios, guides, retest et recettes ajoutées : demande Robot.kt, EcouteMicro.kt ou RecetteRobot.kt (interdits ici). La lecture des lignes `volume;` dans le rapport demande Rapport.kt (R1).

## À reprendre par un autre lot
- `veilleMs()` a son corps par défaut dans l'interface `Appli` (AppliReelle est dans Robot.kt, interdit) : à déplacer dans AppliReelle.
- `HautParleurReel` ne remplit pas `silencieux` (la comparaison des niveaux n'en dépend pas).

## Proposé pour garde-classes
- `com.pocketstudio.bentest.AvantDepartTest`
