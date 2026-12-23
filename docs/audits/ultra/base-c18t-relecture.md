# Relecture neuve des trois fusions de la base c18t
Relu : ff15b482920ad4760c5c3c7b645703305e1ed9be

Lecture du code seulement : aucun test lancé, aucune compilation.

## Fichiers relus
Fusions relues : `91cd0f88b`, `58a8299e4`, `ff15b4829` (premier parent de départ : `ad557a3e`).
- `app/src/main/java/com/pocketstudio/app/padlive/PadLiveScreen.kt` : seul conflit, seule résolution à la main (`91cd0f88b`). Lu avec `PlayedTakeSheet.kt`, dont il appelle le bouton.
- `app/src/test/java/com/pocketstudio/app/nav/HomeAndPadsTest.kt` : changé des deux côtés, fusionné tout seul (`91cd0f88b`).
- `docs/DECISIONS.md` et `docs/audits/registre-echecs.tsv` : versions différentes des deux côtés, celle du train gardée (`91cd0f88b`).
- `58a8299e4` et `ff15b4829` : aucun conflit, résultat identique à la fusion automatique de git ; aucun fichier où les deux côtés ont chacun un contenu inconnu de l'autre.

## Les deux comportements dans PadLiveScreen.kt
Côté train, présents :
- la ligne des deux prises est à part de la barre du bas (l. 402 et 433), placée seulement si les pads n'y perdent rien (l. 598 à 605), et jugée sur la place une fois « Plus » replié (l. 603) ;
- la barre du bouton tenu ne prend pas de place (`HeldEffect`, l. 1139 et suivantes).

Côté feuilles, présents :
- le bouton « Plus » serré et le bouton rouge plus large sur petit écran ou gros texte (l. 664 à 699), avec le paramètre `tight` que `PlayedButton` accepte ;
- le pad vide touché pendant « Préparation… » attend la fin (l. 494 à 507 et 520).

La résolution prend la signature du train (sans `twoTakes`) et le corps de l'autre côté. Les trois appels (l. 403, 434, 436) vont avec cette signature. La ligne des deux prises n'est ni perdue ni affichée deux fois.

Hauteur de la barre du bas : sa marge de 8 dp est gardée. D'après les tailles écrites dans le code, « Plus » serré reste moins haut que « Tout couper », donc il ne devrait pas pousser les pads. C'est un calcul, pas une mesure.

## Constats
- Bloquant : aucun trouvé.
- Grave : aucun trouvé.
- Mineur, dû à la fusion : `docs/audits/ultra/rep-t17-padlive-rapport.md:3`, `:12` et `:32` disent encore T17-29 « non pris », alors que le code fusionné le contient (`PadLiveScreen.kt:494`) et que `rep-restes-b-rapport.md` le dit « tenté ». Le rapport était juste pour son lot seul ; à savoir pour le suivi, sans effet dans l'appli.

Cherchés et non trouvés : marqueur de conflit resté (`app/src`, `project-model/src`, `docs`, `scripts`), import en double dans `PadLiveScreen.kt`, clé en double dans les textes traduits changés, fichier supprimé, ligne des deux registres présente d'un côté et absente du résultat.

## Non vérifié
- La compilation et les tests. À regarder ensemble sur cette tête : `RepT17PadliveStillPadsTest`, `RepT17PadliveWordsTest`, `Lot6PadKeptBandTest`, `RepRestesBSmallTextTest`, `RepRestesBEmptyPadTest`. Le lot qui a écrit la barre serrée partait d'un train sans les trois corrections des pads immobiles.
- Le rendu à l'écran, dont la hauteur réelle de la barre du bas à 150 % et plus et dans toutes les langues.
- Le fond des fichiers changés d'un seul côté. Pour eux, seules les signatures supprimées ou changées ont été parcourues, pas tous leurs appels.

Verdict : 0 bloquant, 0 grave
