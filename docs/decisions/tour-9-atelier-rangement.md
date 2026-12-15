# Tour 9 : lot atelier-rangement (partie modèle), décisions

## Reprise

- Branche `eq/tour-9-atelier-rangement`, depuis `ccr-80af1a1b-mn0wec`. Audit du temps 1 : `docs/audits/ultra/ATELIER-FRIENDLY-1215.md` (branche `eq/atelier-friendly-1215`).
- Fait : l'étagère de l'atelier (modèle, fichier, magasinier), `CutModel` qui la tient à jour quand on lui en donne une, la purge qui l'épargne, le mot « Phrase ».
- Pas fait, exprès : aucun écran ne passe encore l'étagère à `CutModel` (voir « Reste au branchement »). Tant que ce n'est pas branché, l'appli se comporte comme avant.
- Suite : le lot 3b (branchement), puis les lots 4 et 5 de l'audit.

## Décisions (2026-12-15)

- Une étagère à part du projet. Les bouts vivent dans `filesDir/atelier/index.json`, plus dans le seul projet ouvert : un projet neuf ou une autre chanson ne les efface plus (A1, A2). Le projet garde sa copie `songCuts`, donc une ancienne version l'ouvre toujours. Retour arrière : ne plus donner d'étagère à `CutModel` (paramètre `shelf` absent = l'ancien comportement, mot pour mot).
- Chaque bout a une identité. `CutPiece` porte `id`, `name` et `color`, écrits seulement quand ils sont remplis : un projet sans bout nommé reste identique à l'octet près, et une ancienne version ignore ces champs (A6, `oldVersionStillReadsNamedPieces`). Retour arrière : retirer les trois champs, les projets restent lisibles.
- L'étagère fait foi à l'ouverture. Si elle connaît la chanson, `CutModel` ouvre sur ce qu'elle a rangé ; sinon sur le projet. « Annuler » dans la chanson ne vide donc jamais l'atelier (A7).
- Rangement par identité, pas par position. À chaque geste, `record` retrouve chaque bout par son `id` ; un bout retouché ou recoupé garde son nom et sa couleur (A15). Un bout sans identité reprend celle du bout qui occupait la même place, sinon il en reçoit une neuve.
- Nom et couleur dès la coupe : « Voix · Phrase 2 », « Voix · Coup 3 », « Batterie · Bout 1 », couleur de la piste (A5). Deux bouts n'ont jamais le même nom dans une chanson (A10). Un nom vidé redevient le nom automatique (A13).
- Les noms automatiques sont dans la langue du moment et ne changent plus ensuite : un bout nommé en français garde son nom si on change de langue (c'est un nom, comme celui d'un fichier).
- Le mot « Phrase %d » entre dans une aire neuve `i18n/<langue>/atelier.json` (14 langues), inscrite dans `I18n.AREAS` : périmètre élargi par le chef (EN-COURS, 2026-12-15). « Mesure » reste « Bout » : pas de mot de solfège pour un débutant.
- La pièce entière n'est pas un bout. Une piste jamais coupée ne remplit pas l'étagère (`wholeStemIsNoPiece`). En revanche le bout par défaut d'« Un bout », même non touché, est déjà un bout : c'est ce que l'écran montre.
- Bouts libres. Un bout copié, ou envoyé puis suivi d'« un autre bout » (`startAnother`), se détache des coupes : il reste sur l'étagère quand la coupe change (`aCopyIsFreeAndOutlivesItsModel`).
- Supprimer laisse un trou, comme « Enlever » dans l'écran de coupe : les voisins ne bougent pas, les coches suivent leurs bouts (`removeKeepsTheTicksOnTheRightPieces`). « Annuler » le remet à sa place si elle est libre, sinon en bout libre (A11).
- Deux annulations séparées : celle de l'écran de coupe (les traits) et celle de l'étagère (renommer, colorier, supprimer, copier : 20 pas). Un seul fil d'annulation aurait défait un trait pour un nom.
- Fichier solide. Écriture dans un `.tmp`, synchronisée, puis renommée d'un coup ; `index.bak` n'est copié que depuis un index relu sain ; un index illisible est mis de côté (trois au plus) et la sauvegarde prend sa place (A12). Retour arrière : supprimer le dossier `atelier`, les projets gardent leurs coupes.
- Écriture derrière, lecture devant. Le magasinier garde l'étagère en mémoire et écrit sur un fil à lui ; la première lecture du fichier se fait sur le fil appelant (un petit JSON, une fois par lancement). À revoir si l'étagère dépasse quelques centaines de bouts.
- Anciens projets : leurs coupes entrent sur l'étagère une seule fois, reconnues par une empreinte des coupes ; rouvrir dix fois le même projet n'ajoute rien (A6). Plafonds : 600 bouts par chanson, 200 empreintes gardées.
- La purge épargne les chansons qui ont des bouts (A4). Conséquence acceptée : le stockage grossit avec le nombre de chansons découpées (environ quatre pistes par chanson) ; le lot 5 donne à l'utilisateur de quoi faire le ménage.
- La chanson garde son titre sur l'étagère (A16), pour ne jamais montrer un identifiant.
- Abandonné : un `reload()` de `CutModel`. Au retour de l'atelier, on rouvre un `CutModel` neuf, il reprend l'étagère.

## Reste au branchement (lot 3b, fichiers hors de ce lot)

- `StemBoardRouter.kt` (88-89, 327-329) : passer `shelf = CutShelfStore.of(context)` et `title` à `CutModel`. Sans cela, rien de ce lot ne se voit dans l'appli.
- A2 côté `RhythmViewModel.kt` (7418-7420, 10913) : ne plus remplacer `songCuts` d'une chanson par celles d'une autre.
- A8 (`AppRoot.kt:4172-4187`) et A9 (`MySounds.kt:17-30`) : non touchés.
- Appeler `startAnother()` à l'envoi d'« Un bout ».
- Les écrans de l'atelier (lots 4 et 5 de l'audit) lisent `CutShelfStore.shelf`, `canUndo`, `canRedo`, `health`.
