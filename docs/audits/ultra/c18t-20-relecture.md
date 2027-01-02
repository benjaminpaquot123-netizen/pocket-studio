# Relecture C18T-20

relu : 77a094c2ebcef2bba1d69d9d9cec6892f6694dfd

Méthode : lecture du code, des tests et de l'historique. Aucun test ni compilation lancé par le relecteur.

## Défauts

- C18-live-74 : tenu ; un refus de la brique est dit et la prise rendue (réserve inverse très rare : constat 5).
- C18-live-03 : tenu ; une boucle en attente au moment de ● entre dans la prise, sur sa ligne.
- C18-live-04 : en partie ; les pads reviennent à la réouverture ou leur perte totale est dite, mais la perte d'un seul son sur plusieurs est muette (constat 2, cas rare).
- C18-live-125 : tenu ; une boucle déjà lancée garde sa place, test à l'appui.
- C18-live-02 : tenu ; un pad vidé ou remplacé garde ce qu'il a joué (détails : constats 1 et 6).
- C18-live-95 : tenu ; la brique prend le vrai nombre de mesures, 3 et 5 compris.
- C18-live-47 : tenu, sauf une course de quelques millisecondes (constat 4) ; le test ne prouve que la prise, pas l'ordre envoyé au moteur (constat 7).
- C18-live-131 : tenu ; la force de la frappe d'avant la prise est gardée.
- C18-live-87 : tenu ; les coups finis avant le début ne sont pas dans la prise.
- C18-live-05 : tenu ; la piste est ajoutée dans tous les pas où la prise existe, jamais dans ceux où elle est annulée.
- C18-live-06 : tenu ; ↶ retire la ligne « gardée ».
- C18-live-09 : tenu ; la nouvelle version ne joue plus les pads d'avant et ↶ les rend (la notice peut être fausse : constat 3).
- C18-live-14 : tenu ; avec « Remplacer », l'ancien morceau ne compte plus dans la place restante.
- V1-230 : tenu ; 7 mesures donnent une boucle de 7 mesures.
- C18-live-134 : tenu ; un son posé pendant la préparation du pack y reste.

## Constats

1. Mineur. `project-model/src/main/kotlin/com/pocketstudio/model/LivePadTake.kt:169`, `app/src/main/java/com/pocketstudio/app/padlive/PadLiveRoute.kt:220`, `app/src/main/java/com/pocketstudio/app/padlive/PerfShare.kt:126`. Scénario : pendant la prise, je mets un autre son sur le pad A3, puis « Pistes séparées ». Résultat : un des deux sons porte un numéro à partir de 64 ; son fichier s'appelle « d1-… », et s'il manque, l'appli cite le pad D1, qui n'a pas joué.
2. Mineur. `app/src/main/java/com/pocketstudio/app/rhythm/ProjectOpening.kt:168`. Scénario : appli tuée en pleine prise avec deux pads joués, un des deux fichiers illisible à la réouverture. Résultat : seul le cas « aucun son lisible » est signalé ; le pad manquant est absent de la piste sans un mot.
3. Mineur. `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:6340`. Scénario : une nouvelle version remplace la prise avant la fin de l'écriture de ses pads. Résultat : l'appli dit que les pads « sont sur la piste audio », alors que cette piste est vide et que le son est rangé dans « Prises ».
4. Mineur. `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:1082`. Scénario : un « Coup » du groupe finit tout seul entre la lecture de son état et le traitement de l'ordre d'arrêt. Résultat : le moteur trouve la case arrêtée, la met en attente et le coup rejoue. Fenêtre de quelques millisecondes.
5. Mineur. `app/src/main/java/com/pocketstudio/app/padlive/PlayedTake.kt`, fin de `placeInBrick`, avec `RhythmViewModel.kt:2521` et `:6313`. Scénario : l'écriture des pads commence pendant la pose en brique et finit avant elle. Résultat : l'état « occupé » s'efface trop tôt, l'appli dit que la prise n'a pas pu être rangée et la rend, puis la brique arrive quand même. Très rare.
6. Mineur. `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:6239` et `app/src/main/java/com/pocketstudio/app/audio/PadBounce.kt:77`. Scénario : un pad à longue « Fin » est vidé ou remplacé pendant qu'il sonne. Résultat : le moteur le coupe par un fondu court, la prise écrite laisse sonner toute la « Fin ».
7. Mineur (preuves). `C18t20LivePriseTest#aHitOfTheSameGroupIsNotPlayedAgain` joue sans vrai moteur : il ne vérifie pas les ordres de `cutLive`, qui font taire le coup. `C18t20LiveCoupeeTest#aTakeTheAppCouldNotFinishKeepsItsPadsOrSaysSo` passe aussi si les pads sont perdus mais que le message en parle.

Règles : aucun test sauté ; une attente changée dans `LivePadTakeTest`, raison écrite ; fils d'exécution sans défaut trouvé. Textes traduits présents dans les 14 langues ; seuls l'anglais, l'allemand et l'espagnol ont été relus pour le sens. `PadLiveScreen.kt` n'apparaît que par une résolution de conflit de fusion, écrite dans le rapport du lot.

## Hors périmètre

Existait avant le lot, non compté :

- Projet fermé ou appli tuée pendant « Écriture des pads live… », après « Fin » : les pads sont perdus sans le dire, car le carnet est retiré dès que le morceau est enregistré (`RhythmViewModel.kt:772`).
- Chaque nouvelle version avec pads prend une piste audio de plus sur les 8.
- `writePads` saute en silence un son illisible.
- Changer seulement la longueur d'une boucle pendant la prise n'est pas suivi.
- Deux frappes d'un « Coup » avant sa ligne : le moteur annule, la prise en écrit deux.
- Les pads d'un contrôleur, hors de l'écran Pad Live, ne coupent pas leur groupe.
- « Ramener » une version ne ramène pas sa piste de pads.

Mise à jour du 2026-12-24 (PRÉPA-50) : `relu` passe de ff4a2f0df1 à 77a094c2eb. Ce n'est pas une nouvelle lecture du code : `git diff` entre les deux ne montre aucun changement hors `docs/` (seulement : `c18t-20-rapport.md`).

Verdict : 0 bloquant, 0 grave
