# Tour 9, lot ROBOT-ORACLES-1215 : relecture neuve

Relecteur neuf, à l'aveugle, sur `0fdbdf9c3..9ed2a837e` (lecture seule).

relu : 9ed2a837e

**0 grave.** Fonctions de Journey existantes, ops toutes connues, regex justes, aucune attente infinie (`tempoPose` borné à 3 s), tags visés présents dans l'appli, rien dans `app/src/main`, code en anglais.

Mineurs :
1. ×2 / ÷2 grisé = non concluant sans vérifier que le tempo sort de la plage : un grisé à tort passerait en gris. Laissé (même règle qu'avant à la ligne de l'autre épreuve) ; proposé au chef.
2. `GRIS_VOULU` ne vérifie pas que le morceau est vide. Laissé : l'appli ne grise cet onglet que sans partie (`timelineEnabled`).
3. KDoc de `nonMesure` décollé : **corrigé** (remis au-dessus de sa fonction).
4. `tapsi=song_section_open_0` est une bascule : section déjà ouverte = gris possible pour rien, jamais un faux vert. Laissé.
5. motive_projets_retour : Retour mène à l'accueil, comportement voulu par la fiche (R7 « l'oracle attend le bon écran ») ; pas de ligne DECISIONS (la fiche l'interdit).
6. `tempoPose()` en double (Epreuves.kt, Scenarios.kt) : sans effet sur les verdicts. Laissé.
7. R6 Retour et R8 vérifiés sur le texte de la recette seulement : écrit dans le rapport (Retour du robot hors de mes fichiers).

Verdict : 0 bloquant, 0 grave
