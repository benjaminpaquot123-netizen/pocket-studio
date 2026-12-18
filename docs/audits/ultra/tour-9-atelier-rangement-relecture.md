# Tour 9, lot « atelier-rangement » : relecture neuve
Relu : 8ed87efd

Lu : `git diff origin/ccr-80af1a1b-mn0wec..8ed87efd` en trois passes, chacune par un relecteur neuf qui ne connaissait pas l'avis de l'équipe : le lot entier jusqu'à efa34ad0, puis `efa34ad0..2dfbe0dd` (la purge et la liste pas saine), puis `2dfbe0dd..2ab9bc00` (la liste perdue qui le reste au lancement suivant). 8ed87efd n'ajoute que des notes dans `docs/decisions/tour-9-atelier-rangement.md`. Fichiers : `project-model/.../CutShelf.kt` (neuf), `SongCuts.kt`, `i18n/I18n.kt` (une ligne), 14 `i18n/<langue>/atelier.json` (neufs), `app/.../remix/CutModel.kt`, `StemStore.kt`, `CutShelfStore.kt` (neuf), et les tests neufs.

## Constats
- Grave, **corrigé** : une liste des bouts illisible (ou revenue de sa copie) se lisait comme vide, et la purge effaçait les pistes de chansons qui avaient encore des bouts. Rouge 0e7c8c17, vert d026240f : `StemStore.prune` n'efface plus rien tant que la liste n'est pas saine (`StemsWithCutsNeverPurgedTest#anUnreadableListPurgesNothing`, `#aListBackFromItsBackupPurgesNothing`).
- Moyen, corrigé : au lancement suivant, l'index mis de côté n'étant plus là et aucune copie n'existant, la liste se relisait comme saine et la purge reprenait. Rouge 740b7ad5, vert 6926ab24 : sans index ni copie, un fichier `index-illisible-*` garde la liste perdue (`CutShelfTest#aLostListStaysLostAtTheNextStart`, `StemsWithCutsNeverPurgedTest#aListLostAtAnEarlierStartStillPurgesNothing`).
- Appli inchangée tant que le branchement n'est pas fait : aucun écran ne passe la liste à `CutModel` ; seul `StemStore.prune` la lit en production. Aucun fichier interdit touché, rien sous `engine/` ni `app/src/benTest/`.
- Compatibilité : `CutPiece` n'écrit `id`, `name` et `color` que remplis ; un projet sans bout nommé reste identique à l'octet près, et l'ancienne version lit un projet qui en porte (`CutShelfTest#oldVersionStillReadsNamedPieces`). Aucun changement de nom ni de format de fichier dans les deux corrections.
- Fichier de la liste : écriture dans un `.tmp` puis renommage ; la copie ne vient que d'un index relu sain ; `load` et `save` sont synchronisés ; `load` ne tourne qu'une fois par lancement ; un seul listage de dossier en plus, et seulement sans index ni copie.
- Premier lancement (pas de dossier) : liste saine, purge normale, pas de plantage. Un index sain avec d'anciens fichiers mis de côté reste sain.
- Tests : les commits « rouge » ne portent que des tests, les « vert » que la correction ; les tests de la purge sont rouges sans le correctif (6 chansons pour 3 gardées) et ne passent pas pour une mauvaise raison.
- Aucun secret, aucun lien symbolique, aucun son, aucun nom de pack ni de vendeur ; les traductions de `atelier.json` sont de vraies traductions dans les 14 langues.

## Points moyens et mineurs (non bloquants, notés dans la décision pour le branchement)
- Moyen : une liste perdue que personne ne réenregistre bloque la purge pour de bon ; les chansons séparées s'accumulent. Ni perte ni plantage. L'atelier devra dire la perte à l'écran et proposer de repartir d'une liste saine.
- Moyen : `StemStore.delete` ne regarde pas la liste (va avec W12 de l'audit) ; un écran de coupe resté ouvert ne suit pas la liste ; ouvrir l'écran de coupe range déjà les bouts de départ ; la première lecture du fichier se fait sur le fil appelant ; `RhythmViewModel` compare `pieces`, où le nom, la couleur et l'identité comptent maintenant.
- Mineur : après une perte puis un nouvel enregistrement, la purge reprend sur une liste incomplète (les chansons jouées par un projet restent protégées) ; les fichiers mis de côté ne sont pas relus.
- Mineur : un dossier présent mais illisible se lit comme sain (fenêtre très étroite) ; un `index.json` valant `{}` se lit comme une liste vide et saine ; la santé se lit une fois par lancement.
- Mineur : le plafond de 600 bouts n'est tenu que par `adopt` et `duplicate` ; 200 empreintes gardées.

Verdict : 0 bloquant, 0 grave
