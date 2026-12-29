# Relecture neuve C18T-86 (tête 85c52a0596)

Par lecture du code seulement : aucun test, aucune compilation, aucune CI lancés.

## Les 12 phrases
- 453 : tient.
- 454 : tient.
- 427 : tient.
- 377 : tient (la queue d'une piste gelée est limitée à 1 s ; voir constat 6).
- 106 : tient.
- 192 : tient à la lecture ; aucune somme audio réelle ne le prouve (constat 7).
- 195 : tient à la mesure près, avec deux réserves (constats 1 et 2).
- 247 : tient.
- 297 : tient.
- 314 : tient (constat 5, à côté de la phrase).
- 321 : tient.
- 420 : tient, sauf pendant « Montre-moi » (constat 3) et après annuler/refaire ou réouverture (constat 4).

## Constats
1. Mineur, neuf (195). `rhythm/RvmAutomationRecord.kt:45-48` : `lastMoves` n'est jamais vidé (ni ■, ni « Annuler », ni courbe retirée ou vidée). Scénario : geste de volume fini au pas 64, « Annuler », on réécoute, nouveau geste entre les pas 64 et 66. Il est pris pour la suite de l'ancien : pas de point d'avant, courbe à un seul point, donc tout le début prend la nouvelle valeur (le défaut 195 revient). Correction : ne passer par la ligne 48 que si la courbe a déjà un point avant, et vider `lastMoves` à l'arrêt, à l'annulation et au retrait.
2. Moyen, existait avant (195). `rhythm/RvmAutomationRecord.kt:144` : la courbe de volume créée par un geste a un point par mesure. Un geste au 3e temps de la mesure 5 change donc le volume dès le début de la mesure 5 à la relecture. Les tests ne regardent que la mesure d'avant.
3. Mineur, neuf (420). `rhythm/RvmAutomation.kt:120-128` : `was = project.value` est lu avant que `session.edit` ne ferme la démonstration. Balayage retiré pendant « Montre-moi » : `commitQuietEdits(was, depth)` met l'image de démonstration dans « Annuler ». Correction : `endTutoDemoShown()` en tête, comme dans `addFilterAutomationBody`.
4. Mineur, limite avouée (420). `sweptFilters` n'est qu'en mémoire : après annuler/refaire l'ajout, ou projet rouvert, retirer la courbe laisse le filtre.
5. Mineur, existait avant (314). `rhythm/RvmTempoSet.kt:21-28` : tempo changé par l'« Annuler » général, le bandeau reste et son bouton le ferme sans rien faire ni dire.
6. Mineur (377). Un enregistrement ordinaire dont il reste 1,25 s ou moins à la fin du morceau sonne aussi jusqu'au bout.
7. Preuves. 192 est testé par la liste des fichiers, pas par leur somme. Les commits 192 à 420 ont été découpés après coup : seul l'arbre final a été testé (rapport de l'équipe).

## Contrôlé, rien trouvé
- Thread audio : aucune allocation, verrou, log ni JNI dans les ajouts du moteur.
- i18n : `c18t_86.json` traduit dans les 14 langues ; phrases de `StemBoardRouter` présentes.
- Conflits de 85c52a0596 : `StemBoardRouter.kt` garde les deux intentions, `KitAndPadSheets.kt` ne perd rien.
- `BenchEngineTest` : `listOf(1)` devient `listOf(0, 1)`, suite voulue du point d'avant (195), pas un affaiblissement.
- Aucun secret ni contenu privé vu.

## Non vérifié
- Tests, compilation, CI.
- Même pas lu côté Kotlin et côté moteur pour le master et les effets partagés, en Live avec départs décalés.
- Bouton de la 303 rendu après annuler/refaire.


# Seconde passe : 85c52a0596..d1548c0407
- Constat 1 (`lastMoves`) : corrigé. Un geste ne continue l'ancien que si le point de son dernier mouvement est encore sur la courbe ; le test rougit bien sans la correction (à la lecture).
- Constat 3 (« Montre-moi ») : corrigé. `endTutoDemoShown()` est en tête de `removeAutomationBody`, avant la lecture de `was`.
- Aucun bogue neuf bloquant ou grave.
- Reste, mineur : geste annulé sur une courbe qui avait déjà un point à cette mesure, puis nouveau geste dans les 2 pas : pris pour la suite, donc ni point d'avant ni saut.
- `docs/decisions/c18t-86.md`, 377 : « seules les pistes gelées sonnent après la dernière mesure » est faux ; `AudioTracks.cpp:245` laisse sonner tout clip de morceau à qui il reste 1,25 s ou moins.

- Les trois phrases signalées dans `decisions` et `rapport` (377, 247, 195) ont été reprises ensuite par l'équipe ; cette reprise de texte n'a pas été relue.

relu : 468a9145d0588eeabde6dfa352bd7096374e5ba9
(code relu à `d1548c0407` ; ce commit n'y ajoute que le rapport et les décisions)

## Relecture neuve pour le paquet 53 (2026-12-29)
Relecture d'un sous-agent neuf, par lecture seule (aucun test joué). Tête relue `468a9145d0` : le lot avec la pile de C18T-84 fusionnée dessous. Le reste de la pile n'est pas relu en détail.
- Fusion sans retouche à la main ; seul fichier de code touché des deux côtés : `RhythmViewModel.kt`, les ajouts des deux y sont, sans perte ni doublon ; appels compatibles à la lecture.
- Thread audio : ni allocation, ni verrou, ni log, ni JNI ajouté dans le callback ; la fusion ne change aucun C++.
- Mesure du moteur : 6 rouges et 5 témoins, comme dans `c18t_86_tests.inc` ; les chiffres échouent bien aux seuils ; « faite après coup » est dit.
- Petit : les seuils de 377 et 427 ne sont pas cités ; le sixième rouge (`theSongsEndLetsAFrozenTrackRingLive`) est un oui ou non, sans chiffre.
- Petit : les tests du rapport datent d'avant la fusion ; à prouver par le pré-vol du paquet.
- Petit, déjà écrit : un enregistrement ordinaire à 1,25 s ou moins de sa fin sonne encore après la fin du morceau.

Verdict : 0 bloquant, 0 grave
