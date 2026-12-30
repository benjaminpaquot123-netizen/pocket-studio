relu : cc1b47701e2f986ce649b6609df819eb46323eb3

# Relecture neuve : REP-RESTES-PLANCHE

Code relu : `cc1b47701e`, comparé à `737f119eb2` (première relecture sur `a6ae270d43`, puis la réparation de l'étagère).

## Ce que j'ai lu
Le changement de l'appli et du modèle, les tests neufs, la fiche, le rapport, les décisions, la relecture de T18-03, et autour : étagère et son fichier, planche, dock de l'atelier, chargement de la chanson, page Générer. J'ai regardé 4 captures déjà présentes dans `app/build/rep-restes-planche`, sans vérifier de quel commit elles viennent. **Rien n'a été exécuté** : « tenu » veut dire tenu à la lecture.

## Un constat par défaut
- **V2-045** : tenu. Reposé dans la même partie ou dans le Live, l'endroit n'est plus dit ancien ; « Annuler » rend l'état d'avant. Limites : trouvailles 1 et 2, et l'oubli à la fermeture, déclaré.
- **V1-120** : tenu. Planche et découpe partagent la même règle pour « Voir ».
- **C18-remix-35** : tenu. Le jumeau garde son nom et sa couleur ; le dock est refait quand le bout choisi change, sans perdre panneau, question ni cibles.
- **V1-035** : tenu. Mon constat moyen est réparé : un vieux bout renommé, recoloré ou déplacé remonte, aussi après un redémarrage. Rien n'est supprimé ; un toucher, la recherche ou un filtre montrent tout.
- **V2-090 et V2-046** : tenus. Les envois et « Mettre à jour aussi » sont hors du défilement, téléphone couché ; debout, rien ne change.
- **C18-remix-125** : tenu aux deux endroits de la fiche.
- **C18-remix-189, 177, 54, 143** : en partie, comme déclaré ; les lignes voulues répareraient la cause, non compilées.
- **C18-rythme-54 et 143** : non traités ; le rapport a raison, la fiche C18T-28 nomme les C18-**remix**.

## La réparation de l'étagère
- Fichier : liste vide et noms bien relus. Étagère revenue de sa copie : tout est montré cette fois ; étagère perdue : rien n'est jamais rangé.
- Découpe : un bout non bougé reste ancien, un bout bougé remonte. Langue : les noms déjà donnés ne changent pas, donc rien ne bouge. L'horloge du téléphone ne compte plus (ancien constat 4 réglé).

## Trouvailles
1. `StemBoardRouter.kt:353`, **moyen**, déjà là avant le lot : bout posé dans Refrain, déplacé, reposé dans Refrain : une nouvelle piste s'ajoute, l'ancien son joue avec le nouveau, et l'écran ne dit plus rien d'ancien. À trancher ; écrit au rapport.
2. `PadPick.kt:224`, **détail** : un endroit est reconnu par le nom de la partie, sans le projet ; reposer dans le « Refrain » du projet B efface l'avertissement du projet A. Écrit au rapport.
3. `CutShelfStore.kt:63`, **détail** : la liste s'écrit sans fichier provisoire. Téléphone plein ou éteint à ce moment : elle peut rester vide ou coupée, puis être crue pour toujours. Les vieux bouts restent alors mêlés aux autres ; rien n'est perdu. Le commentaire « noted at a next start » n'est donc pas toujours vrai.
4. `CutShelfStore.kt:68` et `WorkshopScreen.kt:209`, **détail** : la comparaison est refaite pour chaque bout non posé à chaque redessin de l'atelier, chansons repliées comprises ; or l'écoute d'un bout change l'état lu par l'écran environ 30 fois par seconde. Avec des centaines de bouts, l'écran pourrait ralentir ; non mesuré. Remède : une constante et un `remember(shelf)`.
5. `CutScreen.kt:555-572`, **détail** : couché et très bas, il reste une rangée de réglages à la fois (environ 80 points à 640x280, 55 à 740x280 en 200 %) ; tout s'atteint en défilant. Absent du rapport.

## Tests et rapport
- Vrai routeur, vrais écrans, témoins présents ; un rouge précède chaque vert dans l'historique, non rejoué. Manques : le vieux bout déplacé (annoncé par le commit, pas testé), la liste coupée, les réglages atteignables téléphone couché.
- Le rapport dit vrai sur ce que je peux vérifier (commits, réparation, restes, 27 tests neufs comptés) et avoue que les 214 anciennes classes ont tourné avant les deux dernières réparations. Ses résultats de tests ne sont pas vérifiés ici. Nuance : « retouché remonte » (décisions) vaut une fois les barres déplacées.

## Périmètre
Tous les fichiers du lot sont dans la liste de la fiche ; les autres documents viennent des fusions du chef. Traductions : 14 langues, bonnes. Aucun audio, nom de vendeur ni secret vu.

Verdict : 0 bloquant, 0 grave
