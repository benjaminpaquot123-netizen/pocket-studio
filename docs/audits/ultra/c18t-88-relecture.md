# C18T-88 : relecture neuve

relu : 88884b83be2fa2e7eea60d2cd3378339598f1c4a

Six relectures, chacune par un sous-agent neuf, par lecture du code seulement. « Réparé » ou « corrigé » veut dire ici : test rouge, correction, test vert ; pas encore constaté par un testeur neuf.

## Ce qui a été trouvé, et ce qui en est devenu

1. Sur 3b226f5961 : 0 bloquant, 1 grave.
   - Grave, **corrigé** (25dedc8915) : pendant la lecture, le pas réglé de la 303 sortait de la ligne à l'écran (C18-rythme-240). Test rouge d'abord : 18f84cf624.
   - Moyen : « Générer » pendant la lecture changeait la ligne d'une autre partie (C18-rythme-350). Réparé, mêmes commits (18f84cf624, 25dedc8915).
   - Petit : une coupe à la main cédait sa place sur les derniers pads (S14). Réparé, mêmes commits (18f84cf624, 25dedc8915).
   - Petits : marge de 119,5 à 120 s, import d'un pack de sons. Écrits dans les limites du rapport.
2. Sur 9a4f47b129 : 0 bloquant, 0 grave.
   - Moyens : dans la grille Live, « Annuler » et « Rétablir » transposaient la 303 d'une autre partie ; une cellule en attente gardait d'anciennes notes. Réparés (f9122cc19b, 054d8652b5).
   - Petit : les attaques les plus faibles doivent céder la place d'abord. Réparé, mêmes commits (f9122cc19b, 054d8652b5).
3. Sur 054d8652b5 : 0 bloquant, 0 grave.
   - Petits, neufs : courbes perdues au lancement d'une cellule en attente ; ligne vide quand la partie jouée est retirée ; trop de recherches d'attaques. Réparés (d7ca551be2, b90d74a228), et avec eux la 303 retirée pendant que sa cellule attend, déjà là.
   - Petits, déjà là : coupe posée pendant la recherche, fenêtre d'environ 30 ms au lancement. Dans les limites.
4. Sur b90d74a228 : 0 bloquant, 1 grave.
   - Grave, neuf, **corrigé** (ed5bbc6877) : une partie choisie par-dessus une cellule 303 en attente pouvait recevoir la ligne de cette cellule. Test rouge d'abord : 192e629287.
   - Petit : attaques très proches d'une coupe à la main dans un son de plus de 25 s. Dans les limites.
5. Sur ed5bbc6877 : 0 bloquant, 0 grave.
   - Deux moyens et un petit déjà là, dans `RvmLiveCells.kt`, `RvmAutomationPush.kt` et `RvmHistoryPlayback.kt`, interdits au lot : écrits dans le rapport.
   - Petit, neuf : une annulation qui retire la partie jouée et change la base laisse ses dernières notes transposées. Dans les limites.
6. Sur la fusion de 74 (27529bd77d) : 0 bloquant, 0 grave. Rien de perdu des deux côtés.
   - Moyen, déjà déclaré « en partie » : C18-rythme-178 dans `RvmStemBoard.kt` et `StemBoardRouter.kt`.
   - Petit : les lignes voulues pour ce point gêneraient « → Live » en 3/4. L'avertissement est dans le rapport, numéros de lignes corrigés.

## Self-test

`scripts/bench/selftest.sh` sur b64fb0c863 (même code que 27529bd77d, seul le rapport a changé) : vert, 401 verts, 0 rouge, 0 en quarantaine, 168 sautés (sautés connus du banc).

## Pas vérifié

Rien n'a été écouté ni joué sur un téléphone. Les relecteurs n'ont lancé aucun test. Les tests de la fusion venus de 74 n'ont pas été relus en entier.

## Relecture neuve pour le paquet 53 (2026-12-29)
Relecture d'un sous-agent neuf, par lecture seule (aucun test joué). Tête relue `88884b83be` : le lot avec C18T-24 (`20deea038b`) et C18T-41 (`6248806098`) fusionnés dessous.
- Les deux fusions sont identiques à une fusion automatique refaite : ni conflit, ni retouche, rien de perdu ni doublé. `AppRoot.kt` est le seul fichier de code touché par 24 et 88, en zones distinctes. Aucune clé de texte ne manque dans les 14 langues.
- Rapport : « fichiers: » couvre le code, les textes et les tests des commits propres ; tests nommés présents.
- Petit : le rapport ne dit pas ces deux fusions ; son « code testé `27529bd77d` » ne couvre pas l'assemblage avec 24, que le pré-vol du paquet doit prouver.
- Petit : `AppRoot()` frôle les 64 Ko par méthode ; à confirmer par la compilation.
- Moyen, déjà déclaré « en partie » : C18-rythme-178 reste à 4 temps dans `RvmStemBoard.kt:162` et `StemBoardRouter.kt:625`.

Verdict : 0 bloquant, 0 grave
