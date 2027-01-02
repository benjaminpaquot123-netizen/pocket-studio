# REP-T17-REPRISE (2026-12-22)

- **« Recommencer le tuto » saute la reprise** : `startTuto` reçoit un troisième paramètre, `fresh`. Les trois boutons (`tuto_restart_quit`, `tuto_restart`, `tuto_restart_finished`) passent tous par `restartTuto`, donc par `fresh = true`. Le choix d'un tuto et l'accueil passent `false` : ils reprennent toujours un tuto en cours. Raison : la reprise (tour 3, n° 19) sert à qui ouvre un tuto, pas à qui demande de recommencer. Retour arrière : passer `false` dans `restartTuto`.
- **L'ancienne chanson et sa progression sont gardées** (décision 2A de Benjamin, inchangée) : recommencer ouvre une chanson neuve à côté.
- **Le message « Tuto … en cours dans le morceau … » reste affiché quand on recommence** : il dit où est resté l'ancien tuto. Aucun texte neuf.
