# C18T-57A : relecture neuve

relu : 31bc72ae3b

## Méthode

Un agent neuf, qui n'a pas écrit le code, a lu le diff du lot, les tests, les traductions, le rapport, les décisions et les fichiers qui réagissent (PlaybackService, MyExports, GenerateViewModel, SoundLibraryViewModel). Lecture seule : aucun test joué, aucun téléphone. Le code a été relu sur 32dc83916 ; seuls le rapport et les décisions sont entrés ensuite, relus sur 17570df78. La fusion du lot 33 et la suite : dernière partie.

## Première relecture (code b33ce42b7) : 0 bloquant, 1 grave

- Grave, corrigé par f7626baad (rouge) et 098e366f4 (vert) : la carte « Un appel ou une autre appli a pris le son » accusait un appel quand l'appli jouait elle-même un fichier de « Mes exports ».
- Gêne, corrigée par les mêmes commits : une vieille écoute ratée se disait en ouvrant « Mes projets ».
- Les autres remarques sont corrigées dans les textes ou déclarées dans le rapport. Les deux cartes superposées : 32dc83916.

## Seconde relecture : remarques

1. **Gêne**, `ui/AppRoot.kt:375-379` : un vrai appel en bannière, ou une autre musique, reste muet si une feuille, un menu ou le volet de notifications est ouvert à ce moment. La phrase du lot 40 n'est tenue qu'en partie. Condition lue ; comportement du téléphone supposé.
2. **Détail**, `ui/AppRoot.kt:376` : « Générer » n'arrête pas la chanson (partage du son), le filtre `generated` n'est qu'une précaution et son test force l'état à la main.
3. **Détail**, `ui/AppRoot.kt:371` et `382` : la carte peut se montrer tard, même sur un autre projet.
4. **Détail**, `ui/AppRoot.kt:393-415` : tourner le téléphone pendant l'écoute ratée affichée efface la fenêtre.
5. **Détail**, `ui/AppRoot.kt:393-415` et `library/SoundLibraryViewModel.kt:593-608` : `dismissMessage()` marque la bibliothèque comme affichée ; un téléchargement raté juste après pourrait s'effacer sans être lu. Chaîne étroite, déduite.
6. **Détail, à confirmer**, `session/LivePadsFullScreen.kt:271` : un enregistrement lancé hors du plein écran ne s'y verrait pas, s'il y survit.
7. **Détail**, tests : « Mes exports » sans appui sur l'écoute ; l'appel sans chanson en lecture ; trois sorties de Pad Live et l'attente derrière la carte de l'Acid non testées ; un `println` dans `C18t57aMutedPadTest`.

## Tenu, par lecture

V1-053, C18-morceau-28 et 29, C18-remix-132, C18-live-119 (côté AppRoot), AIL-39, AIL-51, lots 26, 32 et 81, C18-rythme-254, V1-150, les 14 traductions, le périmètre.

## Pas vérifié

Les chiffres des tests, les captures, un vrai appel sur un téléphone.

## Textes : deux détails trouvés sur 0a46ef99e, corrigés par 17570df78

- **Détail** : dans les décisions, « efface la panne d'écoute et le mot « prêt », rien d'autre » est incomplet : `dismissMessage()` marque aussi la bibliothèque comme affichée. Le rapport le dit.
- **Détail** : la ligne « corrige: V1-150 » du rapport ne vaut que pour les deux textes de `AppRoot.kt` ; `KitAndPadSheets.kt`, `Console.kt` et `DefaultNames.kt` restent à faire, V1-150 reste ouvert pour eux.

## Fusion du lot 33 et des bases (e19c8a555 à 6c363c720)

Deux agents neufs, en lecture seule, aucun test joué.

- Premier, sur e19c8a555..18033740c : aucune ligne perdue trouvée dans les fusions, le code des lots 57A et 33 est intact, les appels du code venu de 43 et de N2 concordent, rien de secret. Un constat **moyen**, déjà présent dans e19c8a555 : la découpe d'une chanson de la bibliothèque ouverte, « Découper » la chanson du projet n'ouvrait rien. Corrigé par 527aeba97 (rouge) et 753530092 (vert).
- Second, sur 753530092 et les textes (5330121eb) : la correction est juste, sans régression trouvée, et les deux tests neufs sont rouges pour la bonne raison. Quatre remarques **mineures** : « Annuler » pendant la découpe d'une autre chanson, non testé ; le test imite le branchement de `AppRoot` ; deux phrases du rapport trop larges ; un test mal choisi dans une ligne « chemin ». Le rapport est précisé en conséquence ; ces dernières retouches de texte ont été vérifiées par l'équipe, pas par un agent neuf.
- Pas vérifié : les chiffres des tests, les rouges intermittents, le téléphone, la logique interne du lot 43, les traductions venues des bases.

## Siège déclaré dans `KNOWN_SKIPS` (31bc72ae3b)

Un agent neuf, en lecture seule, a relu ce seul commit et relancé `shards.py selftest` et `policy` : verts. `C18t57aTutoKitQueueTest` est bien un siège, une seule méthode sautée (`drive`), les deux autres jouent ; aucune autre classe du lot ne manque à la liste.

- **Mineur**, `scripts/ci/shards.py:68` : la liste vaut pour toute la classe ; si ses deux vrais tests se sautaient un jour, rien ne le dirait. Même forme que les sièges voisins ; aucun workflow ne pose `human.dir`.
- **Mineur**, `c18t-57a-rapport.md:93` : la phrase parle de 0b83f7992 mais se trouve sous les vérifications de 753530092. Laissé.

Verdict : 0 bloquant, 0 grave
