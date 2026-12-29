# Relecture neuve : lot P-05

relu : 8eeeabaddc47f6039d839c6cc7efdd54699f6631

## Ce qui a été relu
- Le code du lot (`git diff 416929e213 8eeeabaddc -- app project-model`, sans les ressources) : `DefaultNames.kt`, `ProjectCatalog.kt`, `MySounds.kt`, `ProjectsViewModel.kt`, `RvmStemToNotes.kt`, `I18n.kt`, les cinq classes de tests P05 et `ProjectCatalogTest`.
- Surtout le dernier changement (`404be13575..63a2bb4eb5`), jamais relu : `wholeWords` et sa boucle.
- Autour : `SeparationService.kt`, `ProjectOpening.kt`, `StemExports.kt`, `WavExporter.kt`, `TrackRoles.kt`, `KitAndPadSheets.kt`, en partie `AppRoot.kt`.
- Le rapport `p-05-rapport.md`, les choix `docs/decisions/p-05.md` et la première relecture.
- Lecture seule : aucun test lancé. Les scénarios sont déduits du code, pas joués.

## Phrases d'acceptation
| Défaut | Avis d'après la lecture |
|---|---|
| V1-127 | Tenue. |
| V1-153 | Tenue : le numéro entre dans la parenthèse de « (copie) », traduite dans chaque langue. |
| C18-rythme-302 | Tenue par le code, pour la basse et la voix. |
| C18-remix-149 | Tenue pour les fichiers de la chanson. |
| C18-parcours-08 | Tenue pour un morceau créé ou importé. Un morceau rendu par la corbeille ou par « Annuler » peut reprendre un nom déjà pris ; le rapport le dit. |
| C18-fichiers-30 | Tenue : le .zip et l'envoi brut effacent leur reste, et la copie dans Documents aussi (`WavExporter.kt:103-106`). |
| C18-fichiers-31 | En partie, comme le rapport le dit. |
| C18-rythme-85 | Déjà fait, confirmé par le code : la phrase du Live s'ajoute à celle de la voix sans la remplacer (`ProjectOpening.kt:187-192`). Son test ne prouve que la moitié (constat 2). |

## Constats

1. **Mineur : la tuile d'un kit peut perdre sa marque dans un ancien morceau.** `kitPad` (`DefaultNames.kt:127`) passe aussi par `wholeWords`, dont la coupe a changé. La feuille des kits retrouve le kit posé en comparant le nom gardé sur les pads au nom recalculé (`KitAndPadSheets.kt:188-190`).
   - Scénario : un pack au nom trop long, coupé au milieu d'une parenthèse. L'ancien morceau garde « Nom du pack (vol… », le calcul donne maintenant « Nom du pack… ». Les deux ne se reconnaissent plus et la tuile n'est plus marquée.
   - Le son et le morceau ne changent pas. Je n'ai pas cherché si un pack réel a un tel nom.

2. **Mineur : le test de C18-rythme-85 ne prouve pas « les deux ».** `P05TwoTakesTest.kt:64` cherche seulement la phrase de la voix dans le message.
   - Scénario : si un jour la phrase de la prise Live disparaissait du message, ce test resterait vert.

3. **Mineur : une parenthèse ajoutée à un nom qui commence par une parenthèse jamais fermée.** C'est le repli de `wholeWords` (`DefaultNames.kt:~153-158`).
   - Scénario : un morceau trop long nommé « :( bla bla… », copié, donne « :( bla…) (copie) ». Rare, rien n'est perdu.

4. **Mineur : une parenthèse jamais fermée au début fait perdre la suite du nom raccourci.** `closed` coupe à la première parenthèse restée ouverte.
   - Scénario : « A :( suivi d'un long titre », copié, donne « A… (copie) ». Le morceau d'origine garde son nom.

5. **Mineur : le rapport n'est pas d'accord avec lui-même sur C18-fichiers-31.** Le tableau dit « en partie » (ligne 15), la fin dit « corrige: C18-fichiers-31 » (ligne 88). Un compteur qui lit cette ligne peut le croire fini.

## Cherché, rien trouvé
- **Boucle sans fin ou plantage dans `wholeWords`** : le texte raccourcit à chaque tour et la boucle s'arrête au plus tard quand il est vide. Le résultat ne dépasse jamais la limite. Pas de lecture hors du texte. Les parenthèses imbriquées, y compris « （ », sont refermées dans le bon ordre.
- **Longueurs maximales** : copie, numéro et « avant la séance » tiennent dans 40 signes. Une piste faite avec une partie de chanson tient dans 24, marque et numéro de copie compris.
- **Perte de données** : la chanson du téléphone n'est remplacée que si celle du .zip a tous ses fichiers son et sa fiche, non vides, et au moins un de plus. L'ancienne est mise de côté, puis remise si l'échange échoue.
- **Marque invisible U+2060** : elle n'entre pas dans les noms des fichiers de pistes (`StemExports.kt:80-81`). « Basse · … » est toujours reconnue comme une basse (`TrackRoles.kt:39-43`). Elle part dans l'export MIDI, ce que le rapport dit déjà.
- **« Live 2 »** : l'accueil retrouve toujours un morceau Pad Live, même sans le nom exact.
- **Commit f68c183081** : 560 fichiers `p_*.json`, tous exactement `{}`, et la liste des zones dans `I18n.kt`. Inoffensif.
- **Rapport et git** : les commits rouges et verts cités existent, avec les messages et l'ordre annoncés. La liste des fichiers changés est juste.

## Ce qui n'a pas été vérifié
- Aucun test rejoué : je n'ai pas constaté moi-même les résultats « vert ».
- Rien essayé sur un téléphone, ni à l'écoute après un import. Un téléphone vraiment plein n'a pas été simulé ; le test provoque l'échec par un morceau absent.
- `P05TrackNameTest` et le test du nom sur l'accueil regardent le texte calculé, pas l'écran dessiné. Je n'ai pas suivi un par un tous les écrans qui montrent un nom de piste.
- Un import lancé pile pendant la séparation de la même chanson : lu en partie, pas prouvé.
- L'origine des zones annoncée dans le rapport (`ba13e4e6f9`) n'a pas été contrôlée.

Verdict : 0 bloquant, 0 grave
