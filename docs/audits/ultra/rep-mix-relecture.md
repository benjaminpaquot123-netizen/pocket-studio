# Relecture neuve du lot REP-MIX

Relu : 0ec634e7822b500566b30abf434622ded65d74e1

Relecture neuve par un sous-agent, en lecture seule (aucun test lancé par lui). Cinq passages :

1. Sur 61e8faaf : 0 bloquant, 2 graves. « Couper » se lisait « Muet » dans six langues ; « Qui joue où » citait un son audio dans des parties où il ne s'entend pas. Les deux ont eu un test rouge puis une correction.
2. Sur 7e5b0289 (relecteur neuf) : 0 bloquant, 0 grave. Un mineur dû au lot, « rien n'est allumé » dans une partie vide, a eu un test rouge puis une correction.
3. Le delta 7e5b0289..9b33f127 (même relecteur que le 2) : phrase juste, 14 traductions sans contresens, aucune casse trouvée.
4. La correction du rouge du paquet 43 (87921097..930b9d02, relecteur neuf) et la fusion du paquet : code du lot intact, 0 bloquant, 0 grave.
5. Le delta de textes 930b9d02..0ec634e7 (même relecteur que le 4) : 0 bloquant, 0 grave. Il n'a pas trouvé de trace des passages joués à la main (`Coquille7GuideOnMixTest`, et `Coquille2SeatTest` sans la correction). Il relève des tests sautés non cités : 1 dans les tests ciblés (l'entrée de siège de `Coquille2SeatTest`), 2 dans `:project-model:test` (déjà dans le rapport du paquet 43).

Restent, tous mineurs :
- `MixerScreen.kt` (`ExportCard`) : pendant un export, les quatre explications d'« Avancé » se replient, pas la seule de « Piste par piste » ; après « Annuler », l'explication revient et ce qui la suit redescend.
- `RepMixExportTest.kt` : le nom du nouveau test promet plus que ce qu'il vérifie ; la taille d'« Annuler » est gardée par `AccessibilityScanTest`.
- `MixerScreen.kt` (`stemsHelp`) : l'aide de « Piste par piste » dit « sur tout le morceau » même quand « Avancé » limite l'export à une partie ou à des mesures. L'ancien texte le disait déjà ; absent du rapport.
- `MixerScreen.kt` (`rememberBitsChange`) : la phrase sur les bits reste après un autre choix qui ne les change pas.
- `WhatPlays.kt` (`filledKeys`) : une piste dont les notes tombent après la fin d'une partie raccourcie est citée ; le remix n'est pas nommé.
- T12-41 et DIALOG-110 non pris ; DIALOG-70 dit « Activer » au lieu de « Remettre ».

Verdict : 0 bloquant, 0 grave
