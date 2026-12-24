relu : ac7fecc53468bc5da83033fe75154fa26f9cda09

# Relecture neuve : lot C18T-33 (Remix : écouter, découper, supprimer)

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

Verdict : 0 bloquant, 0 grave
