# Relecture neuve : lot P-05

relu : 77a9768a138d53a5cee91df1ff93059532032674

## Ce qui a été relu
- Le code du lot (`git diff 416929e213 77a9768a13 -- app project-model`) : `DefaultNames.kt`, `ProjectCatalog.kt`, `MySounds.kt`, `ProjectsViewModel.kt`, `RvmStemToNotes.kt`, les cinq classes de tests P05 et le changement de `ProjectCatalogTest`.
- Autour : `StemStore.kt`, `SeparationService.kt`, `ProjectStore.list`, `Tracks.kt`, `TrackRoles.kt`, `StemExports.kt`, `MidiFile.kt`, `RvmTracks.kt`, `TrackBar.kt`, l'ouverture de Pad Live.
- Le rapport `docs/audits/ultra/p-05-rapport.md` et les choix `docs/decisions/p-05.md`.
- Lecture seule : aucun test lancé. Les scénarios sont déduits du code, pas joués.

## Phrases d'acceptation
| Défaut | Avis d'après la lecture |
|---|---|
| V1-127 | Tenue sur les cas courants ; un cas rare raté (constat 3). |
| V1-153 | Tenue : « (copie n) » passe par la traduction de « (copie) » dans chaque langue. |
| C18-rythme-302 | Tenue à l'écran pour la basse. La voix suit le même code, sans test (constat 5). |
| C18-remix-149 | Tenue sur les fichiers, dans la limite que le rapport dit. |
| C18-parcours-08 | Tenue pour un morceau créé ou importé. Pas pour un morceau ressorti de la corbeille (constat 1). |
| C18-fichiers-30 | Tenue pour le .zip et l'envoi brut. La copie dans Documents effaçait déjà son reste en cas d'échec (`WavExporter.kt:103-106`). |
| C18-fichiers-31 | En partie, comme annoncé, mais la liste de ce qui reste est incomplète (constat 2). |
| C18-rythme-85 | Déjà fait : le test joue bien les deux prises à la même ouverture. |

## Constats

1. **Mineur : la corbeille peut ramener un nom déjà repris.** `ProjectCatalog.restore` (`ProjectCatalog.kt:181-191`) remet le morceau sans passer par `freeName`. « Annuler » après une suppression et « Restaurer » l'appellent (`ProjectsViewModel.kt:481` et `:489`).
   - Scénario : je supprime « Remix », j'en crée un autre (il s'appelle « Remix », le nom étant libre), je restaure le premier : deux « Remix » dans la liste.
   - C'était déjà ainsi avant le lot. Classé mineur parce que ce morceau est rendu et non ajouté ; si la phrase couvre aussi ce cas, il devient grave.

2. **Mineur : C18-fichiers-31, d'autres coupes simples restent et le rapport ne les cite pas.** `take(n)` peut couper un emoji en deux. Lignes présentes hors du lot :
   - `rhythm/RvmKeptSounds.kt:277` (son gardé qui revient après « Annuler ») ;
   - `rhythm/RvmKeptNames.kt:37` (piste qui prend le nom de son son) ;
   - `remix/RemixFromHome.kt:82` (nom de la chanson dans le remix) ;
   - `remix/StemBoardRouter.kt:334`, `:348`, `:880` ;
   - dans `project-model` : `SoundLibrary.kt:266-268` et `:278`, `CutShelf.kt:437` et `:482`.
   - Scénario : une chanson dont le titre a un emoji pile à la limite, remixée depuis l'accueil, garde un demi-signe à la fin. Le point est bien noté « en partie », mais corriger les seules lignes du rapport ne le finira pas.

3. **Mineur : une parenthèse fermante jamais ouverte.** Dans `DefaultNames.wholeWords`, quand `closed(…)` ne laisse rien, le repli suppose que tout le nom est dans une parenthèse et ajoute « ) » sans le vérifier.
   - Scénario : un morceau nommé de 40 tirets, copié, donne « -----…) (copie) ». Rare, et rien n'est perdu.

4. **Mineur : la marque invisible part dans le fichier MIDI.** `MidiFile.kt:100` écrit `t.name` tel quel, sans `DefaultNames.shown`.
   - Scénario : appli en anglais, piste faite avec la basse, export MIDI : dans un autre logiciel, la piste s'appelle « Basse · Ma chanson » en français, suivie du signe U+2060. Le nom français était déjà là avant ; la marque sur ces pistes est neuve.

5. **Mineur : le test de C18-rythme-302 ne joue que la basse.** `P05TrackNameTest` appelle seulement `bassToNotes(false)`. La phrase dit « la basse ou la voix ». Le code est commun (`RvmStemToNotes.kt:123`, avec « Voix », qui est bien dans la liste des noms traduits), donc le risque est faible, mais la preuve manque.

6. **Mineur : des numéros qui s'empilent.** `freeName` ajoute un numéro sans regarder celui qui est déjà là.
   - Scénario : j'importe la sauvegarde de « Mon projet 1 » alors qu'il est dans la liste : « Mon projet 1 2 ». Le nom est unique, mais se lit mal.

7. **Mineur : nom tapé et morceau remplacé.** `ProjectsViewModel.kt:233` appelle `freeName(typed)` sans `ignoring = replacing`, alors que les deux autres branches le passent.
   - Scénario : le morceau vide « Mon projet 1 » va être remplacé et je tape « Mon projet 1 » : j'obtiens « Mon projet 1 2 », puis l'ancien s'en va. Déjà ainsi avant le lot.

8. **Mineur : le rapport se contredit.** Il dit « trois fichiers interdits » pour C18-fichiers-31, puis en liste cinq : `SoundBrowser.kt`, `LibraryScreen.kt`, `ShareSheet.kt`, `ShareSong.kt`, `RvmProjectName.kt`. Les six numéros de ligne cités sont justes.

## Cherché, rien trouvé
- **Perte de données (chansons)** : `moveStems` ne remplace la chanson du téléphone que si celle du .zip a tous ses fichiers non vides et au moins un de plus. L'ancienne est mise de côté, puis remise si l'échange échoue. Un arrêt entre les deux ne laisse de côté qu'une chanson déjà incomplète.
- **Import en cours** : le dossier du .zip n'a pas encore de `project.json`, donc `list()` ne le voit pas et il ne prend pas de nom.
- **Boucles sans fin** : dans `nextName`, `copyName`, `freeName` et `freeBeforeSession`, le numéro change à chaque tour et reste entier dans le nom.
- **Marque U+2060** : le champ « Renommer la piste » montre le nom sans la marque, et valider sans rien changer garde le nom enregistré (`RvmTracks.kt:118`). Les fichiers des pistes exportées passent par `shown`. Une piste copiée garde sa marque : deux caractères sont réservés au numéro.
- **Noms relus ailleurs** : « Remix 2 » ne casse rien (`ProjectsViewModel.kt:238` regarde le nom d'avant le numéro). Le style se lit aussi sur « Trap 2 ». Pad Live retrouve son morceau par sa marque à lui, puis seulement par son nom.
- **Rôle des pistes** : « Basse · … » est toujours reconnue comme une basse.

## Ce qui n'a pas été vérifié
- Aucun test rejoué : les résultats « vert » et l'historique rouge puis vert sont ceux du rapport.
- Rien essayé sur un téléphone, ni à l'écoute après un import.
- Tous les écrans qui affichent un nom de piste n'ont pas été suivis un par un. Les pistes « Basse » ou « Synthé » suivent les mêmes chemins, mais c'est une déduction.
- Le partage et la recherche avec un nom marqué n'ont pas été suivis de bout en bout.
- Un import lancé pile pendant la séparation de la même chanson : lu rapidement, sans perte vue, mais pas prouvé.
- Les coupes du constat 2 ont été relevées par recherche ; chacune n'a pas été suivie jusqu'à l'écran.

Verdict : 0 bloquant, 0 grave
