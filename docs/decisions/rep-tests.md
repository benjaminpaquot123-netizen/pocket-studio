# REP-TESTS : décisions

- 2026-12-22 : INST-ProjectGate, les quatre tests sur émulateur prennent la règle Compose v2, et leurs attentes font avancer l'horloge (raison : la règle v1 recompose sur le fil qui change un flux, donc parfois hors du fil principal ; retour arrière : l'import `junit4.v2` et `frame()` dans `app/src/androidTest`).
- 2026-12-22 : INST-Tour5BloquantsTest, la puce de la mélodie est attendue et sa sélection vérifiée avant de lire la grille ; le nombre de notes attendu reste exact, une vraie perte reste rouge (raison : la puce cherchée une seule fois pouvait être sautée sans bruit, et la grille d'une autre piste dit « 0 note » ; retour arrière : `takeLeftForPadLive`).
- 2026-12-22 : INST-HumanLucasBugsTest, le message est attendu jusqu'à 60 s et « Boom bap » se compte dans le message seul (raison : la barre du haut dit aussi « Boom bap » tant que le morceau n'est pas sauvegardé ; retour arrière : `aPackIsNamedOnceWhenItsSoundsCannotBeRead`).
- 2026-12-22 : INST-LiveSongRecorder, rien changé : la fiche dit d'attendre la prochaine retombée.
- 2026-12-22 : INST-RecetteVraieAppliTest, rien changé : DIALOG-80 n'est jamais tombé ici, et une réparation sans rouge ne prouverait rien.
