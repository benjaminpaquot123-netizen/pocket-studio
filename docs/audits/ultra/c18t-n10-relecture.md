# Relecture neuve du lot C18T-N10
relu : 530f8a70dc0fa19e6946d8ae91b55bc57a08baf8

## Méthode
- Lecture seule : diff du lot (8633b505 → 98c581c6, 36 fichiers), code voisin, tests neufs et anciens, rapport et décisions ; puis 1986c68a et les deux fusions, 33b47a8d et 90415056.
- Aucun test, aucune compilation, aucune capture de la part du relecteur.

## Phrases d'acceptation
1. Tenue : noms coupés sur un signe entier (`C18tN10NomsTest`, appli et modèle). La couche « … + » n'a pas de test ; d'autres coupes restent en limite.
2. Tenue : première page et pages suivantes prouvées.
3. Tenue : vrai fichier abîmé, avec témoin ; si tous les pads sont illisibles, l'ancienne phrase reste.
4. En partie, comme annoncé : trois lignes d'`AppRoot.kt` manquent, le test pose lui-même les valeurs. Les lignes proposées concordent avec le code.
5. Tenue : 5000 au plus, ancien format relu.
6. En partie, comme annoncé : les anciennes prises sont hors de `sampleFiles` ; les autres morceaux attendent `ProjectsViewModel.kt`.
7. Tenue pour TalkBack ; à l'écran la tuile porte déjà le nom, décision juste.
8. Tenue : défi, « Tout couper », notification et casque. Ce dernier chemin est sans test ; celui de « Tout couper » appelle `endForCut()`, pas le bouton ; la fermeture du projet reste muette.
9. Tenue pour « Annuler efface ta perf (…) », à la seconde entamée (1,92 s → 0:01) ; pas pour le bandeau (constat 1).

## Fichiers et secrets
- Les 36 fichiers du lot sont permis. Aucun lien symbolique, binaire, audio, secret ni nom de chanson vu.
- Cinq clés neuves, justes dans les 14 langues, `%d` présents.
- Première fusion, textes : 948 fichiers de sièges, pas lus un par un. Seconde : 49 fichiers (35 Kotlin, 14 textes), aucun binaire ni lien, aucun secret trouvé par motifs.

## Vérifications du rapport
- Les commits de départ sont ancêtres, les 22 tests de « Chemins » existent, les limites 6 à 12 sont fidèles au code. La ligne `fichiers:` contient la décision du lot.
- Fusion 33b47a8d : quatre fichiers identiques à notre côté, la version de 50 retrouvée octet pour octet dans notre histoire ; les 36 fichiers du lot intacts, aucun marqueur, JSON valides.
- Fusion 90415056 : un seul conflit, `ProjectCatalog.kt`, en deux endroits (l.99 `takeWhole` contre `take` ; l.206 `withoutSounds(takesNotIn)` contre `loadMirror` seul). Notre côté est gardé et contient l'autre ; la version de N4 est déjà dans notre histoire (a180b897). Rien de perdu.
- Les 36 fichiers du lot n'y sont pas touchés ; chaque autre fichier vient entier d'un seul côté. Aucun marqueur, aucun JSON de langue changé ; les textes neufs du code arrivé sont dans les catalogues contrôlés (en, ar, ja, pl).
- Code arrivé, 18 fichiers d'appli et de modèle lus en diff : aucune contradiction trouvée.
  - Prises : `AudioClip.instead` retient un numéro de prise, pas un fichier ; `sampleFiles` et `takesNotIn` n'ont rien à y ajouter. Si la prise d'avant est retirée de la copie, la partie reste telle quelle, sans plantage à la lecture du code.
  - Prises en attente : la prise et le passage gardent `previous` et `older`, que notre compte couvre.
  - Noms : même `takeWhole`, déclarée une seule fois. Les pads passent à 60 lettres, les packs restent à 40 : compatibles.
  - Durée de perf : notre code n'utilise pas les fonctions changées.

## Constats
1. Moyen, d'avant, déclaré (limite 6) : `PadLiveScreen.kt:1501` et `PadLiveRoute.kt:126`. Le bandeau « Perf gardée » donne la durée du morceau entier : perf de 7 s après 3 min, il dit environ 3:07 et « Annuler » dit 0:07.
2. Mineur, neuf, déclaré (limite 7) : `SoundLibraryViewModel.kt`, `refreshPacks`. Une vieille copie de la liste peut rester après l'arrivée d'un pack.
3. Mineur, neuf, déclaré (limite 8) : même fichier, `turnPage`. Un échec se rattache à la page affichée.
4. Mineur, voulu, déclaré : `chooseStyle`. Le même style rechoisi ne fait pas revenir le message ; un ancien test l'exige.
5. Mineur, neuf, déclaré (limite 7) : « Réessayer » ne montre aucun signe de travail.
6. Mineur, d'avant, déclaré (limite 9) : `ProjectOpening.kt`, `fromCopy`. S'il manque un son et une ancienne prise, seul l'avis des sons s'affiche.
7. Mineur, d'avant, déclaré (limite 10) : le ☆ d'un son disparu d'un pack installé compte encore.
8. Mineur, neuf, déclaré (limite 11) : `RealInstruments.kt`, « : » à la française dans toutes les langues.
9. Mineur, d'avant, hors liste : `LivePads.kt:56` coupe encore avec `take(40)`. Un son de pad de 41 à 60 lettres, permis depuis la seconde fusion, y est recoupé à 40 et peut finir au milieu d'un emoji.
10. Papier : la limite 1 citait des fichiers que le lot 74 a réglés et en oubliait d'autres.
11. Papier, ligne 3 : ne disait pas quel code arrive par la seconde fusion ; elle dit « quatre conflits » pour la première, le recalcul n'en montre qu'un, à contenu final identique.
12. Papier, « Fin de lot » : donnait encore 33b47a8d pour dernier commit de code.

Suite donnée par l'équipe, après le rendu du relecteur et avant le commit relu : 9 et 10, la limite 1 du rapport est réécrite avec les fichiers et les lignes ; 11, le code arrivé est nommé ; 12, corrigé, avec les nombres de 90415056. Aucun code changé. Ces retouches de texte n'ont pas été relues une nouvelle fois.

## Non vérifié
- Résultats des tests, compilation après les fusions, nombres de « Fin de lot » (non jugés).
- Affichage réel, durée de la lecture disque à chaque ☆, cause du test dit instable, hausse des écarts du juge (488 → 538) attribuée à la tête de 50.
- Remix, 74, N2 et 11 : lus pour la fusion et les contradictions seulement, pas relus comme lots.

Verdict : 0 bloquant, 0 grave
