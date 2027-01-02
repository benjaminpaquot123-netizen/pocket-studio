relu : 2b1dc059e7841054787de481af9153f1e5359735

# Relecture neuve du lot C18T-76A

Relecteur : un sous-agent neuf, en lecture seule. Il a lu tout le lot, de 22548eefc à bc460af80, puis le rapport sur 2b1dc059e ; entre les deux, seulement des textes. Une autre relecture neuve avait lu 38a5b5490 : ses constats réparés sont dans le rapport.

## Avis par phrase

- Tenues : 150, 181, 180, 433, 85, 55.
- En partie : 167 et 182, jusqu'aux trois lignes de `AppRoot.kt` confiées à 76B. Ces lignes sont justes (noms, types, place) ; leur compilation n'a pas été essayée.

## Constats laissés

1. Moyen, 182, `PackStore.kt:136-149` : hors ligne avec une liste déjà lue, les tuiles disent « À télécharger », sans avis ni « Réessayer ».
2. Moyen, 433, `SoundLibraryViewModel.kt:880-889` : les ☆ d'un pack supprimé, invisibles, comptent dans les 200.
3. Mineur, 150, `ProjectOpening.kt:83-103` : avis trop large quand seule une ancienne prise manque.
4. Mineur, 167, `RealInstruments.kt:120-129,160` : panneau fermé puis rouvert, ou écran tourné : l'échec reste écrit mais n'est plus amené sous les yeux ; aucun test ne couvre ce défilement. Absent des limites du rapport.
5. Mineur, 167, pour 76B : `packs.message` porte aussi les nouvelles d'autres packs (le rapport le classe moyen).
6. Mineur : images de référence `real_instruments.png` à refaire.
7. Mineur, lecture par machine : les tests de `project-model` ne sont que dans le texte du rapport, et `corrige:` liste 167 et 182 alors qu'ils sont en partie (dit juste au-dessus).

## Vérifié

Aucune perte de données dans les quatre chemins de retour ou d'import ; 14 langues ; toutes les ☆ passent par le même refus ; pas de double téléchargement ; 23 tests, tous ceux des chemins existent ; liste des fichiers exacte.

## Non vérifié

Aucun test rejoué par le relecteur : les chiffres du rapport, le self-test et le rouge hérité viennent du correcteur. Captures non regardées ; défilement réel sur un téléphone non essayé.

Verdict : 0 bloquant, 0 grave
