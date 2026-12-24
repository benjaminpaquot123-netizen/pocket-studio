# Rapport du lot BASE-C18T (correcteur)

Branche `eq/base-c18t`, partie de `eq/paquet-47` `ad557a3e0c4495fbe0a0c7fa8919cd595eb43638`. Une seule tête de départ pour les prochains lots : aucune correction, seulement des fusions.

## Têtes fusionnées (merges normaux, dans cet ordre)

| Branche | Tête | Merge |
|---|---|---|
| `eq/rep-t17-feuilles` | `8d6682110b8978c3b139428315d0ed4a11a2fcd0` | `91cd0f88b` |
| `eq/rep-t17-sons` | `597e5bb454e0af0daf24a1ad11a79b9b4df6e639` | `58a8299e4` |
| `eq/rep-t17-liste` | `986356e9684cb3f406580999e6268bb4259bcef1` | `ff15b4829` |

FEUILLES apporte aussi, déjà dedans, `eq/rep-t17-annuler`, `eq/rep-restes-b` et `eq/rep-v1-graves`.

## Conflits et choix

Un seul conflit, dans `PadLiveScreen.kt`, fonction `PadLiveBottomRow` :
- côté train (PADLIVE, `f6c621cd8`) : la ligne des deux prises (T17-55) ne vit plus dans la barre du bas ; `PadLiveUpright` la place, seulement là où les pads n'y perdent rien quand une note arrive ;
- côté FEUILLES (`41b4e2ce6`, LP-PETITS) : sur un petit écran ou avec un grand texte, « Plus » passe sous ses points, et « Enregistrer ce que je joue » se lit en entier.

Choix : la signature du train (sans `twoTakes`, sans la ligne) et le corps de FEUILLES (la disposition serrée). Les deux comportements restent. Reprendre FEUILLES en bloc aurait remis la ligne dans la barre du bas ; reprendre le train en bloc aurait recoupé le bouton.

Fusionnés sans conflit, changés des deux côtés : le reste de `PadLiveScreen.kt` (T17-29, pad vide touché pendant « Préparation… », de `151268c7a` ; les pads qui ne bougent plus, du train) et `nav/HomeAndPadsTest.kt`. SONS et LISTE : aucun fichier de code fusionné automatiquement avec un changement du train.
`docs/audits/registre-echecs.tsv` : aucune ligne du train ni des trois branches ne manque (comparé ligne à ligne).

## Tests joués, sur le code de `ff15b4829`

| Quoi | Résultat |
|---|---|
| Compilation (appli et tests) | verte |
| `:project-model:test` en entier | 425 classes, 1704 tests, 1 rouge hérité, 1 sauté |
| Classes de PADLIVE et de FEUILLES, tout le paquet `padlive`, `HomeAndPadsTest`, `*RepT17Sons*`, `RepT17ListeMainThreadTest` | 113 classes, 763 tests, 0 rouge, 277 sautés |
| `scripts/bench/garde-transverse.sh` | ROUGE : 48 classes, 754 tests, 1 rouge hérité, plus sa partie « langues » (les mêmes clés orphelines) |

Sautés : 274 cas des deux classes de captures de Pad Live (leur condition de départ n'est pas remplie ici) et 3 sièges qui demandent `-Phuman.dir`. Aucun sauté par ce lot.

## Ce qui n'est pas vert

1. **`Tour8KeyboardBigFontTest#phone360At200`, absent de la liste des rouges hérités de la fiche.** Clavier du mode Simple, téléphone de 360 dp, texte à 200 % : les touches sont coupées en bas (110 px visibles sur 165), sous « Garder ce que je viens de jouer » qui prend sa propre ligne.
   Rejoué seul : vert sur `ad557a3e0` (le train), rouge sur `8d6682110` (FEUILLES seule), avec le même message qu'ici. Il arrive donc avec la branche FEUILLES, pas avec le conflit : noté, non réparé.
   Cause probable, lue et non prouvée par un test : `RecordBar.kt` du lot REP-T17-MIX, contenu dans FEUILLES. La ligne à part y est toujours gardée quand le carré ne tient pas ; le train ne l'affichait qu'une fois quelque chose à garder. Le fichier est le même dans `8d6682110`, `986356e96` et ici.
2. `I18nCatalogTest#noTranslationIsLeftUnused` : 7 clés orphelines, héritées. Cinq perdent leur dernier usage dans SONS (`en/home.json` : « %d sons · %s », « %d sons · %s sur l'appareil », « %s · %d sons », « Pack %s : %d sons sur l'appareil. », « Plus de sons %s : … »), deux dans FEUILLES et LISTE (« Enregistrer les boutons », « Enregistrer ce que je joue sur la 303 »).

Annoncés rouges par la fiche, verts ici : `F58HindiSimpleTest`, `RepRestesCWordsTest#noFrenchWordIsDead`, `AccessibilityScanTest` `mixer_export`.

Non vérifié : la CI ; les captures de Pad Live, sautées ici ; la barre du bas de Pad Live vue à l'écran à 150 % et plus.

## Relecture

`docs/audits/ultra/base-c18t-relecture.md`, par un relecteur neuf, sur `ff15b4829` : 0 bloquant, 0 grave. Aucun code changé après. Un mineur de suivi : `rep-t17-padlive-rapport.md` dit encore T17-29 « non pris », alors que la tête fusionnée le contient.

tests: ceux de `rep-t17-padlive-rapport.md` et de `rep-t17-feuilles-rapport.md`, com.pocketstudio.app.padlive.*, *HomeAndPadsTest, *RepT17Sons*, *RepT17ListeMainThreadTest, *Tour8KeyboardBigFontTest, :project-model:test, scripts/bench/garde-transverse.sh
fichiers: app/src/main/java/com/pocketstudio/app/padlive/PadLiveScreen.kt, docs/audits/ultra/base-c18t-rapport.md, docs/audits/ultra/base-c18t-relecture.md
