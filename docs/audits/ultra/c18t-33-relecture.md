# Relecture neuve : lot C18T-33

relu : 71b4199fadfd633f326461b7f959859de11eefe4

## Relecture à la porte du paquet 50
Tête relue : 71b4199fad, comparée à P 61c819afe5. Lecture seule, aucun test joué.
- Fusion d'absorption refaite à blanc : même arbre (4d85678cb8), aucun marqueur de conflit, rien de P défait.
- Lot posé sur 51 (déjà dans P) et sur le code relu de 55 (3e5a6f781c) et de 80 (5fb5cf8e73) : fichiers portés identiques, rien de perdu ni de doublé. Les têtes actuelles de 55 et 80 n'ont en plus que des notes et la fusion de P ; petit conflit de notes possible à l'entrée.
- Code propre relu (`RemixScreen`, `RemixViewModel`, `StemStore`, `WorkshopScreen`) : le son est rendu au téléphone à l'arrêt et à la fermeture ; une chanson encore utilisée ne se supprime pas.
- Textes : les 7 phrases neuves servent et sont trouvées en anglais, allemand et arabe ; aucune perdue, vidée ou doublée.
- Gêne : un téléchargement relancé qui échoue à l'identique reste armé ; « Écouter » refusé par le téléphone ne dit rien.
- Gêne : la découpe en cours se perd à la rotation et n'est pas vidée si la chanson disparaît ; toucher le bord droit laisse la chanson en un trait.
- Détail : le refus « joue dans… » reste jusqu'au prochain toucher ; un petit fichier est lu sur le fil principal.
- Détail : la ligne « fichiers: » du 2026-12-24 semble ne citer que les textes, pas le code porté de 55 et 80.
- Depuis l'ancienne relecture (ac7fecc534) : des notes et la fusion, pas de code propre au lot.
- Aucun secret, audio, nom de chanson, de pack ou de vendeur, ni lien symbolique vu dans le diff.

## Relecture d'avant l'absorption
relu alors sur ac7fecc53468bc5da83033fe75154fa26f9cda09

Lecture seule : aucun test lancé, aucun fichier modifié par le relecteur. « Tenu » veut dire : tenu à la lecture du code, pas constaté sur un téléphone.
Relus : le lot à 0c11bcd04, les retouches 3d4cfef65 puis 2522f0e96, enfin la fusion 74c3a878b et le rapport. R = `app/src/main/java/com/pocketstudio/app/remix`.

## Par défaut
Tenus :
- son arrêté en quittant l'atelier ou le tableau, ou en supprimant le bout écouté ;
- modèle relancé puis réussi : le choix s'ouvre ; annulé : rien (réserve n° 1) ;
- chanson posée sous le doigt, à chaque fois (réserve n° 2) ;
- l'appli dit ce que deviennent les bouts, aucun bout muet ;
- « Écouter » en chargement ne démarre pas par-dessus le morceau ;
- chanson retirée du morceau : supprimable ;
- refus de suppression expliqué avec l'heure (réserve n° 4) ;
- casque débranché : « Écouter » s'arrête ;
- « Retirer du morceau » en un défilement au plus, d'après l'ordre des éléments ;
- ← de l'atelier rend la découpe avec ses coches et ↶ (réserve n° 3) ;
- sans réseau, la fenêtre le dit, jamais « Wi-Fi » ;
- chaque morceau nommé une fois, corbeille comprise ;
- « Écouter » demande le focus et le rend ;
- nom avec un point sans fin de son : gardé entier ;
- chanson vue : plus annoncée ; accueil par-dessus : annoncée ;
- bouton orange entier sous le doigt, d'après la mise en page.

## Retouches
- 3d4cfef65 : le turc de « vient de servir » est juste. « Supprimer » inactif pendant la lecture pouvait rendre `StemStoreTest` instable.
- 2522f0e96 : le nombre de bouts se lit à l'ouverture, le bouton est toujours actif, l'instabilité tombe.

## Fusion et rapport
- Fusion 74c3a878b : rien de cassé trouvé. Elle est automatique et ne change dans l'appli que `PadLiveScreen.kt`, rien dans `remix/`. Les 7 clés de `c18t_33.json` servent toutes.
- Rapport, trois retouches mineures demandées à dfafde554 : l'origine du rouge `MuteSoloEverywhereTest` (C18T-36, pas C18T-55), la garde transverse dite verte malgré « ROUGE langues », le passage où sont sortis trois rouges hérités. Faites par l'équipe après cette relecture, dans le commit précédent : rapport seul, aucun code.
- Exacts : les sha du lot, les tests cités, les constats encore ouverts. Non vérifiables à la lecture : les résultats de tests et les captures.

## Constats restants (tous mineurs)
1. `R/RemixScreen.kt:454` : téléchargement relancé qui échoue aussitôt avec le même message : la demande peut rester armée et ouvrir plus tard le choix de chanson sans qu'on l'ait demandé. Perdue aussi à la rotation. Déduit du code, non reproduit.
2. `R/RemixScreen.kt:1091` : toucher le bord droit pose la chanson à la fin du morceau ; il n'en reste qu'un trait au bord, ou rien de visible.
3. `R/RemixScreen.kt:338` et `353` : chanson supprimée depuis l'atelier : ses coches ne sont pas vidées. Coches perdues à la rotation.
4. `R/RemixScreen.kt:1317-1323` : un refus « joue dans… » reste affiché après que le morceau a libéré la chanson, jusqu'au prochain toucher de la corbeille.
5. `R/RemixScreen.kt:1218` : lecture d'un petit fichier sur le fil principal à l'ouverture de la fenêtre.
6. Quatre tests prouvent un peu moins que leur phrase : `C18t33EcouteTest` (focus rendu), `C18t33PageTest` (l'heure), `C18t33ImportTest` (« pas de réseau »), `C18t33DemandesTest` (relancé puis annulé).

## Pas vérifié
Le comportement réel sur téléphone (focus face à une autre appli, casque) ; la finesse des traductions ar, hi, ja, ko, zh-CN.

Mise à jour du 2026-12-24 (PRÉPA-50) : `relu` passe de dfafde554a à ac7fecc534. Ce n'est pas une nouvelle lecture du code : `git diff` entre les deux ne montre aucun changement hors `docs/` (seulement : `c18t-33-rapport.md`).

Verdict d'alors : 0 bloquant, 0 grave

Verdict : 0 bloquant, 0 grave
