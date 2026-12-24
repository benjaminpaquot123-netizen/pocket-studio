# REP-BANC-PARTAGE : décisions

- 2026-12-22 · PARTAGE-MUET : le banc vide la mémoire des dossiers de FileProvider à chaque installation neuve d'un siège, comme un téléphone qui ouvre un nouveau processus. Raison : deux sièges partagent une JVM, pas deux applis d'un téléphone. Retour arrière : `git revert d4b19e5f`.
- 2026-12-22 · SONS-GARDES : un rejeu strict lit le journal de l'origine quand `sound-N.txt` ou `cmd-N.txt` manque ; sans empreinte au journal, il compare les écrans seuls. Raison : les sièges déjà commités restent rejouables. Retour arrière : `git revert d36a1ce0`.
- 2026-12-22 · RIEN-NE-JOUE : la ligne « Son » dit aussi ce que le lecteur d'Android a joué depuis l'écran d'avant et qui est fini. Raison : un son de 0,2 s finit avant l'écran. Retour arrière : `git revert 6f318d22`.
- 2026-12-22 · JUGE-PISTES : le juge compte les notes de synthé de toutes les parties, et un morceau vide avec un style choisi est celui du testeur. Retour arrière : `git revert 523c0191`.
- 2026-12-22 · Les tests neufs vont dans des classes déjà connues du self-test, pas dans des classes neuves. Raison : aucun saut de plus à déclarer. Retour arrière : `git revert da545c3e`.
