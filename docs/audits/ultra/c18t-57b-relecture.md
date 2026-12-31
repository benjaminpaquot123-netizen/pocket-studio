# C18T-57B : relecture neuve

relu : c97d8dc86c

## Méthode

Quatre lectures par des agents neufs, qui n'ont pas écrit le code. Lecture seule : aucun test joué, aucun téléphone. Le code a été relu jusqu'à 90e36a6267 ; seuls le rapport, les décisions et une fusion de l'intégration (textes seuls) sont entrés ensuite.

## Première relecture (tout le lot, 8c6fe7afa) : 0 bloquant, 1 grave

- Grave, corrigé par 8b0df12a1d (rouge) et 77c8fc11cb (vert) : « → Live » de Remix et « Pad live » de « Générer » posaient un son sans dire sur quel pad.
- Corrigé dans les mêmes commits : « La chanson dépasse » restait quand la chanson partait plus loin ; la prise gardée à la sortie du Live n'était pas prouvée.
- Le reste est déclaré dans le rapport, « À savoir ».

## Deuxième relecture (77c8fc11cb) : 0 bloquant, 0 grave

- Gêne, corrigée par 1305910442 (rouge) et 005c033e28 (vert) : un fichier importé sur un pad ne disait rien.
- Gêne, corrigée par 879ae03a64 (rouge) et 90e36a6267 (vert) : « La chanson dépasse » restait après une partie ajoutée dans la Structure ou « Annuler ».
- Gêne, déclarée : un son de batterie choisi dans le menu du pad reste muet (`ui/AppRoot.kt`, interdit à ce lot).
- Remarque inexacte : le micro disait déjà « Ta prise est sur le pad 4. » (`RvmStartRecording.kt:29`).

## Troisième relecture (005c033e28) : 0 bloquant, 0 grave

- Gêne, corrigée par 879ae03a64 et 90e36a6267 : deux imports qui se croisent annonçaient l'ancien son du pad.

## Quatrième relecture (90e36a6267) : 0 bloquant, 0 grave

1. **Gêne**, rare, déclarée, `rhythm/RvmPlaceOnLivePad.kt:49-50` : deux fichiers importés coup sur coup sur le même pad ; le message garde le nom du premier.
2. **Détail**, `rhythm/RvmPlaceOnLivePad.kt:50` : l'ancien son réglé pendant l'import, et un autre travail fini avant : l'ancien nom peut encore être dit.
3. **Détail**, `rhythm/RvmRemixPastEnd.kt:35-41` : si le dépassement change sans disparaître, la durée affichée reste l'ancienne (déjà vrai avant).
4. **Détail**, `rhythm/RvmRemixPastEnd.kt:41` : message fermé, l'attente finit à la prochaine modification du projet.
5. **Détail**, tests : le tempo changé n'a pas de test ; un commentaire de `C18t57bPastEndTest` annonce un retour en arrière que ce test ne joue pas (le test suivant le joue).

## Pas vérifié

Les chiffres des tests, l'ordre réel des tâches sur un téléphone, le message par-dessus Pad Live.

Verdict : 0 bloquant, 0 grave
