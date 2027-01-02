# P-34 : relecture neuve

relu : 667911cc4bfbd79a8ca2fca338af00ccbff04ed9

Avant le relais du paquet 54, le lot seul avait été relu sur 5fce03d22cfbb5acfa6cda72fcf50cd768cf80d7.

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

## Fusion de relais du paquet 54, relue par un relecteur neuf

### p-34 : relecture de la fusion posée sur eq/t18-13
Tête lue : `667911cc4bfbd79a8ca2fca338af00ccbff04ed9` (parents `7debdae3f1` et `994ba92724` (eq/t18-13, 16 lots))

Lu et vu :
- Fusion sans conflit ni retouche à la main (remerge-diff vide). Aucun fichier de code changé des deux côtés par des commits propres ; mélangé : mixer.json (14 langues), chaque clé y a la valeur attendue des deux côtés.
- Parents conformes. Textes : JSON lisibles, aucune clé en double dans un fichier, mêmes clés d'une langue à l'autre dans les fichiers changés, chaque fichier inscrit une fois dans I18n.kt.
- Format de projet `FORMAT_VERSION = 1` des deux côtés ; aucun lien symbolique, aucun fichier audio, aucun marqueur de conflit ; recherche de secrets par motifs (jetons, clés privées, mots de passe) dans les lignes ajoutées : rien.
- Déclarations retirées ou changées d'un côté et noms employés de l'autre (par script, puis relus) : aucun appel cassé vu ; les paramètres ajoutés ont une valeur par défaut.
- Différence nette avec le train lue dans les dix fichiers de code du lot, sauf ce qui est dit plus bas. `SPOKEN_ACROSS = 0.25f` concorde avec PadLiveScreen.kt:1446 ; plus aucun « Un export est déjà en cours » dans l'appli ni ses tests.
- Apports de t18-13 toujours là (tempo du défi, `LocalPadSoundChoice`), dans d'autres fichiers que ceux du lot.
- Dernière relecture du lot : `5fce03d22c` ; après elle, seul son fichier de relecture est arrivé, aucun code.

Constats :
- bloquant : aucun ; grave : aucun ; mineur : aucun.

Pas vérifié : aucune compilation, aucun test, aucun Gradle ; la recherche d'appels cassés est textuelle, seul le compilateur la prouve ; le rendu des écrans et les captures ; la fin de PlayedTake.kt (après la ligne 420) et une petite partie de PadLiveController.kt ; « Solo » en arabe a deux valeurs (mixer.json, mots_simples.json) : probablement ancien, pas comparé à avant la fusion.

Verdict : 0 bloquant, 0 grave
