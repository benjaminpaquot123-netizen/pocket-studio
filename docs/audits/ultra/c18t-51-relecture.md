relu : aa35122cca785454eea4b2c39e48ef99a35da407

# Relecture neuve de C18T-51

Deux passages, en lecture seule : le premier sur `fd2eb19b1`, le second sur `44a7c13ca`. Je n'ai rien modifié ni lancé aucun test. Les résultats cités viennent des journaux et des fichiers de résultats laissés par l'équipe.

## Ce que j'ai lu

- Le code de l'appli changé par le lot, ses tests, `docs/decisions/c18t-51.md` et `docs/audits/ultra/c18t-51-rapport.md`.
- La différence entre les deux passages : deux tests, les décisions et le rapport. Aucun code de l'appli n'a changé entre les deux.
- La liste des fichiers de `4e221f5b2` à `44a7c13ca` : 30 fichiers, tous dans la liste du rapport. Aucun fichier hors liste. Le rapport nomme en plus `docs/audits/ultra/c18t-51-relecture.md`, qui est le présent fichier.
- Les journaux : tests du lot, mutation, `:project-model:test`, garde transverse, self-test.
- Trois captures : le menu couché, Montée et les réglages des effets.

## Les tests prouvent-ils leur phrase ?

- « Toute la chanson » demandée pendant une coupe (`C18t51WholeSongTest.kt:157-177`) : oui. Le test retient la lecture, demande « Toute la chanson », relâche la lecture, puis vérifie que la case n'a pas repris la coupe. Le journal de mutation le confirme : quand la coupe abandonnée peut arriver, ce test échoue à la ligne 176.
- Octave du clavier gardée (`C18t51NotesTest.kt:66-77`) : oui, pour le changement d'onglet. « Do5 » est lu avant et après.
- Toutes les méthodes de test nommées dans le rapport existent.

## Constats du premier passage

1. Mineur. `LiveRemixCells.kt:236` : une brique qui a reçu des notes garde le nom de la chanson. **Écrit en limite.** Cas voisin, `LiveRemixCells.kt:233` : une brique avec des notes mais sans nom ne prend pas le nom du passage. Comportement ancien. **Ouvert, non écrit.**
2. Mineur. `LiveRemixCellMenu.kt:84-88` et `LiveRemixCells.kt:120-121` : un passage coupé en 4 temps est relu en 3 temps si la mesure change. **Écrit en limite.**
3. Mineur, ancien, hors du lot. `RhythmViewModel.kt:7188-7190` : `clearRemix` laisse les noms. **Écrit en limite**, avec une proposition.
4. Mineur. Le test de C18-live-116 était trop indulgent. **Traité**, prouvé par la mutation.
5. Mineur. `LiveFx.kt:761-784` : un titre est posé au-dessus d'une pastille touchable. **Écrit en limite.**
6. Mineur. `C18t51CaseTest.kt:80-91` : seuil de 47,5 dp. **Écrit en limite.** Le menu n'est testé qu'en français et sans les barres du téléphone : **ouvert, non écrit**. Clavier : l'octave est **traitée**, la rotation de l'écran est **écrite en limite**.
7. Mineur. `LiveRemixCells.kt:183-185` : une coupe abandonnée laisse un son inutilisé. **Écrit en limite.**
8. Mineur. `LiveRemixCells.kt:201-205` : deux coupes peuvent se croiser après « Toute la chanson ». Je n'ai pas vu d'effet faux. **Ouvert, non écrit.**

## Constats du second passage

9. Mineur. `C18t51WholeSongTest.kt:170` : l'attente est de 2 secondes réelles. Sur une machine très lente, le test pourrait laisser passer une régression ; il ne peut pas donner de faux rouge. **Ouvert.**
10. Mineur. `docs/audits/ultra/c18t-51-rapport.md`, preuve rouge « 30 tests, 23 rouges, 7 témoins » : je n'ai pas trouvé ce total dans un seul journal. J'ai vu 29 tests dont 22 rouges, puis une relance de 3 tests, 3 rouges. Le total est plausible, pas constaté. **Ouvert.**
11. Mineur. `app/screenshots/live_fx_settings.png` et `app/screenshots/live_fx_build.png` : ces captures de référence montrent encore l'ancien rendu (« Comment il joue » visible réglages ouverts, bruits estompés en bas). Leur dernier enregistrement date du 2026-12-22, avant le lot, qui ne les a pas refaites. Les versions `tablet8` n'ont pas non plus été refaites ; je ne les ai pas regardées. La comparaison en CI devrait signaler ces écrans comme changés. Elles ne prouvent donc rien sur la correction. **Ouvert** : à réenregistrer et à regarder.

## Le rapport et les décisions disent-ils vrai ?

Oui pour les noms, les limites et les chiffres que j'ai pu recouper, sauf le total du constat 10.

- Tests du lot : 30 joués, 0 échec, 0 saut.
- `:project-model:test` : 1873 tests, 1 rouge, `I18nCatalogTest#noTranslationIsLeftUnused`, à cause de 10 textes venus d'autres lots.
- Garde transverse : 48 classes et 754 tests verts. **Elle finit pourtant en rouge** sur sa partie langues, à cause de ce même `I18nCatalogTest`. Son journal nomme aussi `KoreanRegisterTest`, mais les résultats détaillés de `:project-model:test` ne montrent qu'un seul échec. Elle a été jouée sur `fd2eb19b1`, comme le rapport le dit ; seuls des tests et des textes ont changé depuis.
- Self-test : 391 verts, 0 rouge, 168 sauts, sur `0e3eb6dfe`. Seul le rapport a changé depuis.

## Ce que je n'ai pas vérifié

- Je n'ai rejoué aucun test.
- Le nouveau rendu de Montée et des réglages des effets : je n'en ai vu aucune image (constat 11). Seul le menu couché corrigé a été vu, en 740 × 360 : les quatre choix y sont entiers.
- Le menu couché dans les langues aux textes longs, comme l'allemand, et avec les barres du téléphone.
- La rotation de l'écran avec le clavier ouvert.
- La lecture simultanée dans le moteur audio, et tout essai sur un vrai téléphone.
- L'énoncé d'origine des défauts : j'ai jugé sur les phrases reprises dans le rapport.

Mise à jour du 2026-12-24 (PRÉPA-50) : `relu` passe de 44a7c13ca4 à aa35122cca. Ce n'est pas une nouvelle lecture du code : `git diff` entre les deux ne montre aucun changement hors `docs/` (seulement : `c18t-51-rapport.md`).

Verdict : 0 bloquant, 0 grave
