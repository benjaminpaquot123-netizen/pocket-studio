# P-34 : relecture neuve

relu : 5fce03d22cfbb5acfa6cda72fcf50cd768cf80d7

Relecture par un sous-agent qui n'a rien écrit du lot, en lecture seule (aucun test lancé par lui) : le lot entier sur `b8808076f3`, puis chaque correction jusqu'à la tête ci-dessus.

## Trouvés et réglés
1. Mineur : la perf fermée au ✕ après réouverture de son projet revenait.
2. Mineur : le projet fermé était nommé sans traduction.
3. Mineur : téléphone plein, une prise pouvait se perdre si le projet était refermé aussitôt.
4. Mineur : le dossier `take/` pouvait être effacé pendant une écriture (vu à la lecture, sans test rouge).
5. Mineur : une prise jetée pendant que son projet s'ouvre pouvait revenir.
6. Mineur : deux tests ne prouvaient plus rien après la correction de la course à l'ouverture. Rouges de nouveau sans leurs corrections (mesure du correcteur).
7. Mineur : nombres et sha du rapport en retard.

## Ouverts
- Mineur : l'effet laissé allumé est reconnu à la position exacte donnée au lecteur d'écran (`SPOKEN_ACROSS`). Attend `PadLiveScreen.kt`, interdit à ce lot.
- Négligeable : une prise peut n'apparaître qu'à l'ouverture suivante si un autre projet met plus de 10 s à se fermer. Rien n'est perdu.
- N-02-3 est déclaré « en partie » dans le rapport.

Verdict : 0 bloquant, 0 grave
