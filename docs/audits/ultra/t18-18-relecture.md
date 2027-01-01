relu : 4c8cbb1a5f956b62cc2968472ec7c55dd93bb385

# Relecture du lot T18-18

Relecture neuve, en trois passages, par des sous-agents qui n'ont pas écrit le code, en lecture seule, sans Gradle : `e0edd9bb10..150a1c5b5f` (premier relecteur), puis `6e517ac108..bd36afbe07` et ses corrections `bd36afbe07..8a608737c8` avec le rapport (second relecteur). Depuis, seul le rapport a changé (ses constats pris).

## Ce qui tient
- V2-132, V2-134, V2-027, V2-057, V2-062, V1-269 et Ctrl+Z pendant la découpe : le code fait ce que la phrase dit.
- La piste rendue à la fermeture des sons ne gêne pas les étapes du Guide : son drapeau ne peut pas s'effacer entre sa demande et l'ouverture de sa feuille, et ne reste plus levé quand aucune feuille n'est ouverte.
- Les tests V2-135 passent par le doigt (nom de la piste dans Structure), sans choix de piste à la main.

## Constats et suite
- 1er passage : 0 bloquant, 0 grave, 3 moyens, 8 mineurs. Les moyens et les mineurs utiles sont repris ; le reste est dans « Limites dites » du rapport.
- 2e passage : 1 grave, V2-135 par l'appui long sur la puce d'une piste, masqué par un test qui rechoisissait la piste à la main. Tests refaits par le vrai geste et vus rouges sans la remise ; commentaire corrigé ; le chemin de la puce tient à `synth/TrackBar.kt:221`, hors du lot.
- 3e passage : le relecteur baisse ce reste à moyen (ancien, visible à l'écran, rien de perdu, gêne à l'origine). Il a demandé de ne pas compter V2-135 comme corrigé et de dire trois limites de plus : fait.

## Réserves
- Moyen, ouvert : V2-135 par l'appui long sur la puce (ligne voulue dans le rapport, limite 1) ; à donner à un lot qui a le droit de toucher `TrackBar.kt`.
- T1818CutKeysTest ouvre la découpe à la main : le branchement de la page Remix est lu, pas joué.
- Les limites 3 et 4 du rapport n'ont pas été confirmées par le second relecteur.

## Relais du paquet 56 (relecture neuve de la fusion)

Un sous-agent neuf, en lecture seule, a relu la seule ligne ajoutée au rapport (4c8cbb1a5f) : les trois classes de test citées existent, avec leurs chemins exacts, et sont créées par le rouge du lot e0edd9bb10. Le code n'a pas bougé depuis la relecture ci-dessus.

Verdict : 0 bloquant, 0 grave
