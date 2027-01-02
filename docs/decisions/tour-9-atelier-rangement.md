# Tour 9 : lot atelier-rangement (partie modèle), décisions

## Reprise

- Branche `eq/tour-9-atelier-rangement`, depuis `ccr-80af1a1b-mn0wec`. Audit du temps 1 : `docs/audits/ultra/ATELIER-FRIENDLY-1215.md` (branche `eq/atelier-friendly-1215`).
- Fait : l'étagère de l'atelier (modèle, fichier, magasinier), `CutModel` qui la tient à jour quand on lui en donne une, la purge qui l'épargne (et qui n'efface rien quand la liste des bouts n'est pas saine), le mot « Phrase ».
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
- Liste des bouts pas saine : la purge n'efface rien (A17, constat de la relecture). Si la liste revient perdue (`index.json` et `index.bak` illisibles) ou de sa copie de secours (en retard d'un enregistrement), elle ne dit plus quelles chansons ont des bouts : `StemStore.prune` ne supprime alors aucune piste, comme déjà quand les projets sont illisibles. Conséquence acceptée : pas de ménage tant que la liste n'a pas été réécrite saine. Une liste perdue le reste aux lancements suivants : tant qu'un index mis de côté est là sans index ni copie, `CutShelfFile.load` répond `Lost` (sinon le deuxième lancement, ne trouvant plus aucun fichier, aurait cru la liste saine et relancé le ménage). Retour arrière : retirer le test de `health` dans `StemStore.prune`.
- Abandonné : un `reload()` de `CutModel`. Au retour de l'atelier, on rouvre un `CutModel` neuf, il reprend l'étagère.

## Reste au branchement (lot 3b, fichiers hors de ce lot)

- `StemBoardRouter.kt` (88-89, 327-329) : passer `shelf = CutShelfStore.of(context)` et `title` à `CutModel`. Sans cela, rien de ce lot ne se voit dans l'appli.
- A2 côté `RhythmViewModel.kt` (7418-7420, 10913) : ne plus remplacer `songCuts` d'une chanson par celles d'une autre.
- A8 (`AppRoot.kt:4172-4187`) et A9 (`MySounds.kt:17-30`) : non touchés.
- Appeler `startAnother()` à l'envoi d'« Un bout ».
- Les écrans de l'atelier (lots 4 et 5 de l'audit) lisent `CutShelfStore.shelf`, `canUndo`, `canRedo`, `health`.

## Constats de la relecture, à régler au branchement ou après (2026-12-15)

Aucun ne joue tant que rien n'écrit dans la liste des bouts (le branchement n'est pas fait).

- Supprimer une chanson (`StemStore.delete`, appelé par `RemixViewModel.kt:221`) ne regarde pas la liste : ses bouts resteraient sans son. Va avec W12 de l'audit (« Supprimer une chanson dit combien de bouts partent avec elle »), lot 4.
- Un écran de coupe resté ouvert ne suit pas la liste : un bout supprimé dans l'atelier reviendrait à son prochain enregistrement. Le branchement rouvre un `CutModel` neuf au retour de l'atelier (décision « Abandonné : un `reload()` »), à tenir par un test.
- Ouvrir l'écran de coupe range déjà les bouts de départ (`firstCuts`, `CutModel.kt:233-240`) : une chanson seulement ouverte serait gardée par la purge. Au branchement : ne ranger qu'au premier geste.
- La première lecture du fichier se fait sur le fil appelant, sous le verrou (`CutShelfStore.of`) : au branchement, l'ouvrir hors du fil de l'écran.
- `RhythmViewModel.kt:7419-7420` et `12790-12796` comparent `pieces` : le nom, la couleur et l'identité comptent maintenant. À vérifier : pas d'étape « Annuler » de trop dans le projet.
- Après une liste perdue puis un nouvel enregistrement, la liste repart saine au lancement suivant et le ménage reprend : les fichiers mis de côté (`index-illisible-…`) ne sont pas relus. Une récupération est à proposer par l'écran (lot 4, `health`).
- Une liste perdue qui ne se réenregistre jamais (quelqu'un qui ne découpe plus rien) bloque le ménage pour de bon : les chansons séparées s'accumulent sur le téléphone. Rien n'est perdu, rien ne plante. Aujourd'hui seul `StemStore.prune` lit `health` : au branchement, l'atelier dit la perte à l'écran et propose de repartir d'une liste saine (ce qui relance le ménage).
- Les fichiers `index-illisible-*` servent maintenant de mémoire de la perte (3 au plus, jamais effacés tant qu'une liste saine n'est pas réécrite). Un dossier présent mais illisible (`listFiles()` nul) se lit comme sain : fenêtre très étroite. Un `index.json` valant `{}` se lit comme une liste vide et saine. La santé se lit une fois par lancement.
- Petits : le plafond de 600 bouts n'est tenu que par `adopt` et `duplicate` ; 200 empreintes gardées (les plus anciennes s'oublient) ; `read()` traite toute erreur comme un fichier cassé ; un `index.bak` cassé n'est pas mis de côté ; un index impossible à mettre de côté bloque l'écriture sans le dire ; pas de vidage de l'écriture en attente à la mise en veille ; annuler une suppression ne rend pas la coche ; `undo` et `redo` répondent vrai sans changement ; `canUndo` et `canRedo` ne sont pas observables ; `health` sans `@Volatile`.
