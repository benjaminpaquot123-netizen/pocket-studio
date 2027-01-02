# C18T-63 : la grille de batterie sous le doigt, relecture neuve

relu : 9ca86f82b704563dbfc9dac80e5f0ba1f5e42456

Relecture par lecture du code seulement. `RhythmScreen.kt` est abrégé en RS, `RhythmViewModel.kt` en RVM.

## Constats

1. **Gêne, déjà là avant le lot, annoncée par le rapport.** Un appui long commencé juste avant le changement de mesure règle le mauvais coup. RS:1157-1177 : la mesure n'est retenue qu'au déclenchement de l'appui long, et l'action lit alors la case de la page affichée à cet instant. Scénario : musique en marche, « Suivre » allumé, deux mesures ; je pose le doigt sur la case 5 de la mesure 1, la page tourne avant la fin de l'appui : la feuille s'ouvre sur la case 5 de la mesure 2 et y pose un coup si elle est vide. La phrase du 68 (la feuille reste ouverte) tient quand même. Avant le lot, le même geste posait déjà ce coup. À donner à un prochain lot, avec la mesure retenue dès le doigt posé.
2. **Détail, déjà là avant le lot pour le toucher simple, présent aussi dans l'appui long corrigé.** RS:873-878 : `holdBar` n'éteint « Suivre » que si la page suit à cet instant (`followedBar >= 0`). Pendant un tuto qui attend des cases, la page ne suit pas (RS:866-869). Scénario : tuto ouvert, musique en marche, « Suivre » rallumé à la main ; un appui long pose la dernière case demandée ; plus rien ne bloque le suivi, la page rejoint la mesure jouée et, si c'est une autre, la feuille se ferme. Le glissé de la grille d'un pad n'a pas ce trou (il teste `follow`). Rare : le tuto éteint « Suivre » en commençant.
3. **Détail, neuf.** Traduction arabe : `ar/c18t_63.json` dit « الحلقة » pour la boucle, alors que les textes voisins de la longueur de boucle disent « التكرار » (« Longueur de la boucle », « Comme la boucle »). Les deux mots existent ailleurs dans l'appli : la phrase se comprend, mais le même réglage porte deux noms.
4. **Détail, tests trop faibles.** La mention du 257 n'est vérifiée mot pour mot nulle part : `C18t63DitTest` demande seulement que deux cases soient dites différemment, et de la même façon dans les deux grilles. `allPadsDoesNotSayATripletsCellEmpty` passerait aussi si la case ne disait plus rien. Le code, lui, dit la bonne phrase (RS:1186-1194, 2119-2120).
5. **Détail, preuve manquante.** Le rapport range le nom coloré de « Tous les pads » dans le 245 ; aucun test `C18t63*` ne le regarde (`C18t63VoyantTest` ne lit que le voyant du pad). À la lecture, le calcul est le même (`isHeard`, RS:477 et 2049).
6. **Détail, tests peu parlants seuls.** `noSheetOpensByItselfWhenThePageComesBack` ne change plus de page une fois le 172 corrigé : il est alors vert sans rien prouver ; `aSheetClosesWithItsBarForGood` prend le relais. `allPadsDoesNotLightACellPastThePadsOwnLoop` ne donne pas le pas absolu : la case y reste éteinte faute de lecture ; `allPadsLightsTheCellThePadsOwnLoopPlays` couvre le vrai chemin.

## Vérifié

- 443 : `selectPad` puis `paintStep` se suivent sans pause, un autre doigt ne peut pas s'intercaler. Le compteur de doigts redescend aussi quand le geste est coupé (`finally`) ; un seul « Annuler », pris au premier état (RVM:11539-11560).
- 68, 69, 217 : appui long, outil « Force », case touchée et rangée peinte passent par `holdBar`. Dans les gestes de longue durée, la mesure et les actions lues sont à jour (`barNow`, `latestHold`, `latestActions`).
- 99 : curseur lié à sa mesure, effacé quand elle change, sans retour seul.
- 388 : la feuille est liée à la partie, au pad et à la mesure ; elle se ferme pour de bon si l'un change, si « Tous les pads » s'ouvre, ou si le coup n'arrive pas.
- 172 : la feuille ouverte depuis la seconde page règle bien la première case du triolet, une seule feuille à la fois.
- 57, 86, 245, 257 : triolet et boucle propre du pad pris en compte, boucle plus longue que le motif comprise. Les paramètres neufs d'`AllPadsGrid` ont une valeur par défaut.
- Textes : 14 langues présentes, clé identique, zone déclarée dans `I18n.kt` ; sens juste dans les langues lues, sauf la remarque 3 sur le mot arabe.
- Rapport : 33 tests `C18t63*` comptés, onze défauts repris, voisin non corrigé dit honnêtement. Les décisions décrivent bien le code.

## Non vérifié

- Aucun test, aucun Gradle, aucune capture : les nombres de tests verts, la garde transverse et le self-test sont ceux du rapport.
- Rien sur un vrai téléphone, ni au vrai lecteur d'écran.
- Les traductions n'ont pas été relues par une personne dont c'est la langue.

## Relecture neuve de la fusion de C18T-01 et C18T-10 (2026-12-24)

Relu : tête 9ca86f82b7 (lot 63), contre l'ancienne tête relue 24b1e7aa6a, eq/c18t-01 (2050821089) et eq/c18t-10 (8069dbc63a). Lecture seule.

Constats
- Fusion de 01 (071d3e244c, parents cf4fe165c0 et 2050821089), rejouée : 28 fichiers seulement diffèrent du résultat automatique, `c18t_01.json` et `c18t_63.json` dans les 14 langues. Conflit « rempli contre vide `{}` » : seuls les marqueurs et le `{}` ont été retirés, le côté rempli est gardé, aucune ligne perdue.
- Fusion de 10 (9ca86f82b7), rejouée : arbre identique au résultat automatique.
- Le code du lot est celui de l'ancienne tête relue, fichier par fichier. Hors fichiers du lot, la tête est celle de 10, sauf la relecture de 01, qui est la version de 01 : 01 et 10 sont entiers.
- Catalogues, 14 langues : JSON tous valides, aucune clé perdue contre 01, 10 et l'ancienne tête, aucun fichier disparu, aucune zone remplie vidée. Aucune clé des zones `c18t_*` n'est en double avec une autre zone. Des doublons existent entre d'anciennes zones (139 à 165 par langue) ; je n'ai pas compté s'ils étaient aussi nombreux avant.
- `I18n.kt` : `c18t_01` à `c18t_91` toutes déclarées, changement « Crash » en « Cymbale » de 01 gardé, fichier identique à 01 et 10.
- Aucun fichier de code touché des deux côtés. `RhythmScreen.kt` se sert de `TutoHints` (cells, erase, ticked) et de `TutoGridLine` (RhythmScreen.kt:980). Les premiers ne changent pas ; `TutoGridLine` garde ses paramètres, mais les entrants changent ses mots (« Motif posé ! », bouton « Copier sur les mesures suivantes », plus long : TutoPanel.kt:461 et 500). L'appel reste bon et aucun test du lot ne lit ces mots ; la place prise au-dessus des cases n'a pas été vue à l'écran. Les tests qui lisent les mots des cases (Rythme3Sons18Test, AccessibilityAuditTest) ne sont pas touchés par 01 ni 10.
- Aucun marqueur de conflit, lien symbolique, audio, archive ni clé ajoutés ; recherche de motifs de secrets : rien.
- Aucun défaut dû aux fusions trouvé. Les remarques mineures de l'ancienne relecture restent (appui long pendant que la page tourne, RhythmScreen.kt:1157-1177 ; deux mots arabes pour « boucle » ; tests un peu faibles) ; la fusion ne les change pas.

Pas vérifié : aucune compilation, aucun test joué, CI non regardée ; rien sur téléphone. Compatibilité jugée à la lecture : GenerateScreen, RecordBar, PadLiveScreen, GuidePanel et les écrans d'analyse vus surtout par leurs signatures. Traductions pas relues. Une valeur de traduction diffère entre 01 et 10 : c'est celle de 10 qui est gardée, je ne l'ai pas examinée.

`relu` passe de 24b1e7aa6a à 9ca86f82b7 (relecteur neuf sur 9ca86f82b7).

Verdict : 0 bloquant, 0 grave
