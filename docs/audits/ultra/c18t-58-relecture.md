# Relecture neuve : lot C18T-58

relu : 9861d740519321a38afdb5fe0749c234d92280c1

## Relecture à la porte du paquet 50

Tête lue : 9861d74051, contre 47eb06370f. Lecture seule : aucun test joué, aucun fichier MIDI ouvert.

- Fusion : refaite avec `git merge-tree`. 14 conflits, tous des catalogues ; hors conflits, la tête est exactement la fusion propre des deux parents. `MidiFile.kt` est mot pour mot celui du lot, P n'y avait pas touché.
- Textes : 253 catalogues comparés clé par clé (base, lot, P) : aucune phrase perdue ni changée, aucun doublon. 3184 JSON valides. `I18n.kt` identique à P, 91 zones une fois chacune. Aucun marqueur de conflit.
- Code : tout ce qui est appelé existe dans P. Roulements, triolets, swing et décalages suivent `Engine::queueStepHits` (montée et descente à moitié, comme `kHitRampAmount`). Le moteur n'est pas touché, donc rien dans le thread audio. Aucun texte neuf.
- Depuis « relu » (da768d0f21) : seul le fichier de relecture a changé, hors fusion. Exact.
- Détail : « fichiers: » cite encore `I18n.kt` et les catalogues des zones ; P les a déjà, le diff ne les montre plus.
- Gêne, déjà écrite dans la décision : réimportée, la 808 d'un pad devient une piste de notes ; sans place pour une piste, elle n'est pas importée et rien ne le dit.
- Dépôt public : ni secret, ni audio, ni nom à cacher, ni lien symbolique.

## Relecture d'avant l'absorption
relu alors sur da768d0f2139e48f0d9e8217c6835feb7624fd46

Lu : la fiche (7bb06313), la relecture précédente (sur 1ba5f61b), le diff `1ba5f61b..HEAD`, dans `MidiFile.kt` tout l'export, la fin de la lecture et `importInto`, les mêmes fonctions avant le lot (2050eff0), les trois classes de tests `C18t58*`, la décision, et le rapport dans sa version du dossier, pas encore commitée (sauf sa liste « fichiers: »).
Je n'ai rien joué : ni gradle, ni self-test, ni garde. Tout ce qui suit est déduit du code, calculé à la main.

MidiFile.kt = `project-model/src/main/kotlin/com/pocketstudio/model/MidiFile.kt`. Un pas = 24 tics, une mesure de 4/4 = 384 tics.

## Constats

### Relecture précédente : état constaté

1. (moyen) Mesure finie par un roulement ou un coup en swing, revenue en deux mesures. **Réglé** ; les cas en retard qui restent sont écrits (14, 18).
2. (détail) 808 réimportée sans place parmi les pistes, perdue sans message. **Inchangé, assumé par écrit.**
3. (détail) Deux coups d'une 808 sur le même tic. **Réglé, maintenant testé** (`twoHitsOfThe808OnOneTickLeaveTheLaterOne`).
4. (détail) Pas et longueur du coup un cheveu avant la barre. **Réglé.**
5. (détail) Portée du choix mal dite. **Réglé.**
6. (moyen) Dernier coup joué à la main perdu quand le pas 15 du même pad est pris. **Réglé** ; reste le cas étroit du 13.
7. (détail) Coup de 6 à 12 tics avant la barre, pas 15 déjà pris. **Réglé par écrit.**
8. (détail, hérité) Coup de trop après un roulement au milieu de la boucle. **Ouvert dans le code, bien écrit** dans les « Restes ».
9. (détail) Lenteur sur un très gros fichier. **Réglé en pratique.**
10. (détail, hérité) Notes du canal 10 sans pad comptées dans la longueur. **Ouvert, écrit.**
11. (détail) Test annoncé rouge avant alors qu'il était vert. **Réglé** pour celui-là ; même faute au constat 24.
12. (moyen) Roulement x2 ou x3 un peu en retard sur le dernier pas. **Réglé.**
13. (détail) Dernier coup précédé de près par un autre du même pad, perdu. **Réglé par écrit** : la décision dit maintenant qu'il « se perd ».
14. (détail) Coup seul, fort swing et retard : mesure en trop. **Réglé par écrit.**
15. (détail, hérité) Premier événement un cheveu avant une barre. **Ouvert dans le code, maintenant écrit** dans les « Restes ».
16. (détail) Commentaire de `ROLL_GAP_TICKS`. **Réglé** : il est exact.
17. (moyen) Ligne de 808 revenue deux fois trop longue. **Réglé.** MidiFile.kt:226 coupe la dernière note à la fin du morceau écrit. Pour un dernier coup au pas 12 à 120 BPM : fin à 384 au lieu de 442, donc 16 pas au retour. Le test `aBarOfThe808ComesBackAsOneBar` était bien rouge avant. La coupure vaut pour la fin du morceau seulement : une 808 qui résonne d'une partie à la suivante n'est pas coupée. Reste le cas très en retard : constat 23.
18. (détail) Roulements très en retard qui ajoutent une mesure. **Réglé par écrit** dans la décision.
19. (détail, hérité) Phrase du rapport trop étroite sur le coup de trop. **Réglé.**
20. (moyen, hérité) Coups des pas impairs déplacés avec un swing de 0,5 ou plus. **Ouvert dans le code, écrit** dans les « Restes », à remettre dans une fiche. Le compte annoncé (9 coups, 8 avant) est juste.

### Constats neufs

21. **Moyen, ouvert, hérité, cas courant, non écrit.** MidiFile.kt:147 avec 397-399. Une ligne de 303 dont le dernier pas est un glissé revient deux fois trop longue, avec une moitié vide. C'est le même effet que le 17, sur une autre piste.
   Scénario : une mesure, pas 16 de la 303 joué avec « glissé ». Sa note dure 30 tics, elle finit donc au tic 390, après la barre (384). Au réimport, la piste passe à 32 pas : la 303 ne joue plus qu'une mesure sur deux, la batterie reste à une. Même résultat avant le lot, et la fiche ne le demande pas.
   Remède : couper la note à la fin du morceau, comme la 808, ou au moins une ligne dans les « Restes ».
22. **Moyen, ouvert, apporté par le lot pour la 808, cas moins courant, non écrit.** MidiFile.kt:396-399 et 424. La 808 réimportée ne boucle plus toujours sur la même longueur que la batterie, car chaque piste calcule la sienne.
   - Morceau de 3 ou 12 mesures : la batterie revient sur 3 ou 12, la 808 sur 4 ou 16. Elles se décalent dès le deuxième tour.
   - Motif de deux mesures où la 808 ne joue que dans la première (pas 0, 4 et 8) : la 808 revient sur une mesure et joue aussi dans la seconde.
   Avant le lot, les coups de 808 revenaient sur leur pad, avec la longueur de la batterie. Les pistes de notes ordinaires avaient déjà ce défaut. La décision donne les longueurs possibles, mais ne dit pas cette conséquence.
   Remède : l'ajouter à la ligne « Conséquence » de la décision et aux « Restes ». Une longueur commune à toutes les parties serait un défaut à part, pour le chef.
23. **Détail, ouvert, apporté par la dernière correction, rare.** MidiFile.kt:226. Un coup de 808 que le retard amène sur la fin du morceau ou après est écrit avec une durée d'un tic : presque muet dans l'autre logiciel. Au réimport, il ajoute aussi une mesure, comme avant la correction.
   Scénarios : pas 16 au swing maximal, décalé d’environ 30 ms ou plus à 120 BPM ; roulement x4 au pas 16, décalé d’environ 30 ms ou plus à 120 BPM (son dernier coup). Avant cette correction, la note gardait sa durée.
   Remède : l'écrire dans la décision, ou donner à ces coups une durée audible.
24. **Détail, ouvert.** Rapport, tableau (colonne « rouge avant, vert après ») et ligne « Gardes ajoutées ». `twoHitsOfThe808OnOneTickLeaveTheLaterOne` est donné comme rouge avant. Le code qu'il vérifie (MidiFile.kt:223-224) était déjà là à 1ba5f61b et n'a pas changé : le test était vert dès son écriture. Remède : l'ajouter aux « Gardes ajoutées ».
25. **Détail, ouvert.** Rapport, « Mesuré, sur c49a32ba ». Les chiffres de la garde transverse sont ceux déjà écrits pour f48d41cc, alors que la garde est encore en train d'être rejouée. Remède : confirmer ou corriger cette ligne à la fin de la garde, avant de commiter le rapport.

### Vérifié sans rien trouver

- Pistes de notes ordinaires avec swing : elles ne débordent pas. `loopNotes` coupe à la fin de la partie, et `warp` ne déplace pas ce point, car une mesure compte toujours un nombre pair de pas.
- Durée d'une note de 808 : toujours un tic au moins, jamais négative ; deux coups sur un même tic n'en laissent qu'un.
- Le calcul du test des deux coups sur un tic est juste : à 187,5 BPM, 40 ms font 12 tics, donc 96 + 12 = 120 - 12 = 108.
- Rapport : les sha cités existent, avec les bons titres ; deux tests ajoutés, cohérent avec 1749 puis 1751 ; les quatre derniers verts corrigent bien des constats de relecture.
- Seuls des fichiers permis par la fiche ont changé depuis 2050eff0.

## Pas vérifié

- Tous les résultats de tests du rapport (1751 tests, 19 tests de l'appli, garde transverse, rouges hérités) : non rejoués.
- Le self-test : je n'en ai pas vu le résultat. Le rapport le renvoie à la relecture : il reste à écrire par le correcteur.
- Les constats 21 à 23 sont déduits du code, pas joués ni écoutés.
- Aucun fichier MIDI ouvert dans un autre logiciel, aucune écoute, aucun téléphone.
- Les fichiers de langue, la déclaration des zones et le code du moteur (non relus cette fois).

## Suites données après la relecture (écrites par le correcteur, pas par le relecteur)

- Aucun code changé après le commit relu, seulement le rapport et la décision (e2dcfdcc).
- Constats 21, 22 et 23 : écrits dans les « Restes » du rapport (22 aussi dans la décision), non réparés. Constat 24 : rangé dans les « Gardes ajoutées ».
- Constat 25 : garde transverse rejouée en entier sur le code relu alors sur 48 classes, 754 tests, mêmes rouges hérités, code 1.
- `scripts/bench/selftest.sh`, complet, sur e2dcfdcc : 391 verts, 0 rouge, 0 en quarantaine, 168 sautés, code 0.

Mise à jour du 2026-12-24 (PRÉPA-50) : `relu` passe de c49a32ba82 à da768d0f21. Ce n'est pas une nouvelle lecture du code : `git diff` entre les deux ne montre aucun changement hors `docs/` (seulement : `c18t-58-rapport.md`, `c18t-58.md`).

Verdict d'alors : 0 bloquant, 0 grave

Verdict : 0 bloquant, 0 grave
