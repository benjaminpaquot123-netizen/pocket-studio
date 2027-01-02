# Paquet 55 : relecture neuve des durées de la CI 1252

Commit relu : `8d5134414f91670ef9a4fc3594b674d408f72678` (seulement `scripts/ci/test-durations.tsv`), par un sous-agent neuf, sans rien modifier. **0 bloquant, 1 grave, 6 mineurs.**

## Vérifié
- Forme : 2680 lignes à deux colonnes, triées, 0 doublon ; 1576 classes avant, 0 perdue, 1104 ajoutées, 858 valeurs changées.
- Lots verts : 2380 classes comparées aux XML, 0 écart.
- Lot 6 : 330 classes, dont 161 connues et inchangées, 169 neuves dont 139 avec durée. 120 comparées aux XML locaux, 0 écart ; les 19 autres au relevé local. `SimuCma47EtatsTest` : 1315,7 s, 20 cas verts.
- Sans durée : 239 noms, aucun parmi les classes attendues par la CI.
- Plan : 2919 classes, chacune une seule fois ; l'ancien fichier redonne exactement les 9 lots de la CI 1252 ; le nouveau donne 25,91 min partout. Lot 1 à surveiller : il porte aussi `:project-model:test`, non compté.
- Cause de la coupure confirmée (partie à 19:37:16, coupée à 19:54:50) ; `policy` et `selftest` verts.

## Grave (corrigé)
1. `PAQUET-55.md` disait la classe « à son 3e cas sur 20 » à la coupure : faux, la sortie brute va bien plus loin (`veryLargeText`). Phrase corrigée ; « aucun test en échec » du lot 6 précisé : résultats incomplets.

## Mineurs
1. Laissé : ligne 2 du fichier (origine des durées `TutoJourney*` et `RemixParcours*`) pas mise à jour.
2. Laissé : ligne 1, « median » ne vaut plus que pour les 161 classes connues du lot 6 ; une classe mesurée plusieurs fois ici prend son maximum, sauf Simu, prise sur son passage vert (1338 s sur un passage à 10 rouges).
3. Corrigé : plan « avant », 41,7 min pour le lot 6 et 23,3 pour le lot 7.
4. Corrigé : préparation mesurée à 7,8 min, soit environ 34 min par lot.
5. Noté : `shards.py chemin` répondra « TROP LONG » (30,8 min pour un but de 30) ; ni script ni CI ne l'appelle.
6. Noté : les 161 classes anciennes sont sans doute sous-estimées d'environ 1,8 min au total.

Pas vérifié : la prochaine CI, et les restes sans rapport avec ces données.
