# Relecture neuve : lot REP-ACID-COREEN

relu : 4ee74e42

Un relecteur neuf, qui n'a pas écrit le code ; lecture et git seulement, aucun test lancé par lui.

- Place comptée juste : barre 3, écarts 8 et 8, chevron 12, « ? » 28, soit 59 dp ; la formule du rond est celle de `HelpDot`, à toutes les polices.
- Aucune régression trouvée : `titleExtras` est privée, un seul appel ; une largeur négative n'entre dans aucune mise en page.
- Rapport : affirmations vérifiables par git ou lecture exactes ; liste de fichiers complète.

Mineurs :
- À 320 dp et 200 %, fr, es, pt-BR et it restent sur deux lignes ; le cas existait avant le lot. Au chef de trancher.
- La formule de `HelpDot` est recopiée dans `AcidScreen.kt` ; la partager sort de la liste de fichiers.
- Captures de référence non comparées dans le rapport.

Ajout de l'auteur du lot, après la relecture, sur ce dernier point : `verifyRoborazziDebug` sur les captures Acid, téléphone, petite tablette et tuto L5a donne 45 échecs sur 299 tests (81 sautés) dans ce conteneur. Les 45 mêmes échouent avec l'`AcidScreen.kt` de l'intégration, et les 33 images rendues comparées sont identiques à l'octet entre les deux. Le lot ne change donc aucune de ces images ; la cause des 45 écarts n'a pas été cherchée.

Verdict : 0 bloquant, 0 grave
