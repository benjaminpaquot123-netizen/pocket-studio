# Lot T14-TUTO-1 : note de fin (correcteur, 2026-12-04)

Branche `eq/t14-tuto-1`, partie de `ccr-80af1a1b-mn0wec`. Source : `docs/audits/ultra/rapports/tour-14-tutos.md` (branche `eq/tour-14-tutos`).
Tous les défauts sont « tentés » : un testeur neuf doit les constater.

| Défaut | État | Commits (rouge → vert) | Note |
|---|---|---|---|
| G1 | fait | b6c05873 → aaf23cf2 | La courbe du filtre de boucle a un bouton « Par partie » ; une courbe montante coche l'étape filtre de deep house. |
| N1 | fait | 07ebe3c2 → 36494217 | L'envoi de réverb sur la tranche « Accords » nommée coche l'étape. |
| N2 | bloqué | — | Le texte « cases 1, 2, 3, 4 » vit dans `deep_house.json` et dans `i18n/*/tuto_house.json` (interdit). |
| N3 | bloqué | — | Il faut un nouveau message traduit (`i18n/*.json`) ou toucher `RhythmScreen.kt` : interdits. |
| N4 | bloqué | — | La feuille « force » de l'appui long est dans `RhythmScreen.kt` (interdit). |
| N5 | fait | ee6d0d09 → 0f92b5bf | Annuler la piste qu'une étape a créée ne garde plus son « Bravo ». |
| N6 | pas un défaut | — | Le siège a touché « Précédent » lui-même (#160). |
| N7 | fait | 08ef0fae → c1b50dd1 | Après « Je le fais », la grille montre la mesure des cases qui restent. |
| N8 | fait | 6e74a5ef → eafe167e | « Montre-moi » nomme la tonique demandée avec la gamme demandée. |
| N9 | fait | 3850cb6c → 2c7fd99e | « Montre-moi » et la coche suivent le niveau écrit sur la carte. |
| N10 | bloqué | c7109fc3, annulé par 9521c462 | Il faudrait changer le texte de `hat_do` (traduit dans `i18n/*/tuto_house.json`) ou retirer l'étape Pro `hat_vel` (figée par `pro-step-ids.txt`). |
| N11 | fait | 3b693f43 → b827781c | « Emmène-moi » ouvre le pad que l'étape décalée nomme (la caisse claire). |
| N12 | bloqué | — | « Écouter l'exemple » n'y est pour rien : le kit du tuto s'applique seul au départ (`AppRoot.kt:2048`), et boom bap mélange deux packs (`StyleRecipes.kt:52`), donc le nom du kit devient « Perso » (`KitAndPadSheets.kt:86`). Fichiers interdits ou hors liste. |
| N32 | fait | 1a9f013c → df804f81 | L'étape fill qui demande « ↗ Montant » (ou « ↘ Descendant ») attend un roulement dans ce sens ; « Montre-moi » le pose dans ce sens. |
| N34 | bloqué | — | Le pli des effets du master est un état local de `MixerScreen.kt:290` (hors liste) ; et « Écrêteur » contre « Écrêteur doux » demande de changer un texte traduit (`i18n/*/tuto_hiphop.json`). |

Bilan : 8 faits, 6 bloqués (fichiers interdits), 1 pas un défaut.
Vérifications de fin : tuto-sweep 0 chapitre bloqué, 0 grave (15 lignes banc/finition, toutes techno ch. 3, hors lot) ; selftest.sh vert (382 verts, 0 rouge) ; :project-model:test vert ; tests tuto de l'appli verts ; shards.py selftest et policy verts. Captures : aucune (logique des coches ; seul N8 change un mot montré par « Montre-moi », sans nouvel élément d'écran).

## Relecture neuve (sous-agent, rien de grave)
Remarques mineures laissées pour un lot suivant :
- `TutoKind.kt` `fits` : un fader tiré tout en bas (0) ne coche jamais une étape « baisse » ouverte (log10(0) = -inf).
- `TutoKind.kt` `rampOf` : lit les textes Facile et Pro ensemble ; une carte dont seul le texte Pro demande « ↗ Montant » attendrait ce sens au niveau Facile (aucune aujourd'hui).
- `TutoController.kt` : le nouveau repli `else -> hint(...)` lit `project.value` alors que la mesure vient de `p`.
- `TutoChecks.kt` `loopToPart` : suppose une courbe de boucle de STEPS valeurs au plus.
- `TutoKind.kt` `Curve.requires` : une deuxième courbe « Boucle » restante garde le besoin « Par partie » à l'écran.
