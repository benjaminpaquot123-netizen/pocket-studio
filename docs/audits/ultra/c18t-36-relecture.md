# C18T-36 : le rythme, les pads et leurs réglages, relecture neuve

relu : 032c63cfbdb5d587a3148bf0ffe7e6344a2048ab

Relecture par lecture du code seulement. `RhythmScreen.kt` est abrégé en RS, `KitAndPadSheets.kt` en KPS, `RhythmViewModel.kt` en RVM.

Seconde relecture : seuls le mot turc, le rapport et les décisions ont changé depuis la première (17012bb076). Le code et les tests sont les mêmes.

## Constats

1. **Gêne, déjà là avant le lot. Reste ; annoncée au rapport depuis la première relecture.** VOISIN-63 n'est tenu que pour la page, pas pour la partie. RS:888-910 retient la mesure sous le doigt ; RVM:4517 change quand même la partie affichée quand le morceau passe à la suivante (`screensFollow`, RVM:3679, vrai par défaut). Scénario : le morceau joue A puis B, je pose le doigt sur une case vide de A juste avant le changement : à l'appui long, le coup se pose dans B et la feuille s'ouvre dans B. Un toucher simple relâché après le changement écrit aussi dans B. La phrase « aucun coup n'apparaît ailleurs » n'est donc pas tenue sur ce chemin. Aucun test ne le couvre. La correction côté RVM est hors de la liste du lot.
2. **Gêne, déjà là avant le lot, rare.** RS:892-898 : `holdBar` n'éteint pas « Suivre » si la page ne suit pas à cet instant. Scénario : tuto ouvert qui attend des cases, musique en marche, « Suivre » rallumé à la main ; je pose la dernière case demandée, je lève le doigt : la page part sur la mesure jouée. C'est le constat 2 de la relecture du C18T-63, toujours là.
3. **Détail, neuf. Reste, annoncé au rapport.** La case numérotée n'ouvre pas toujours une feuille à son numéro. RS:1202-1222, 1318, 1552. Scénario : un triolet commence sur la case 4 et couvre la case marquée « 2 » ; l'appui long sur le « 2 » ouvre les réglages du triolet, titrés « Coup 4 ». C'est logique pour le triolet, mais la phrase du V1-156 n'y est pas tenue au mot.
4. **Détail, neuf, annoncé par le rapport.** Dans une même feuille, le titre dit « Temps 2 » et le curseur « Décalage du coup 5 » (RS:1552 et la ligne `roll_offset`). Deux numéros pour le même coup.
5. **Détail, neuf. Reste, annoncé au rapport.** La coche du son se pose sur le premier son de la liste dont le nom, avant le « · », est celui du pad (KPS:207-229). Scénario : deux sons proposés portent le même nom dans deux packs, je choisis le second, c'est le premier qui est coché. Même chose pour un son importé qui porte le nom d'un son de la liste. Jamais deux coches à la fois. Que deux noms pareils se trouvent vraiment dans une liste est supposé, non constaté.
6. **Détail, neuf.** RS:892-898 : à l'arrêt, « Suivre » s'éteint au premier toucher si la mesure choisie n'existe plus. Scénario : je choisis la mesure 4, je raccourcis la boucle à 2 mesures, je rallume « Suivre », musique arrêtée ; un toucher sur une case l'éteint sans que je l'aie demandé.
7. **Réglé (détail).** En turc, « Temps %d » disait « Zaman %d », la durée. Il dit maintenant « Ana vuruş %d » : c'est bien le temps musical (« vuruş » dans le reste de l'appli), et il reste distinct de « Coup %d », « Vuruş %d ». À faire relire par une personne dont c'est la langue, comme les autres.
8. **Détail, neuf, supposé.** Le nom d'une rangée de « Tous les pads » a 72 dp sur 28 dp (RS:591, 2067-2190). Le texte rétrécit jusqu'à un plancher, puis se coupe par « … ». Un long nom de son importé peut donc rester coupé. Les tests ne regardent que les noms du kit, en français, à 100 et 130 %.
9. **Détail, neuf, supposé.** RS:740-745 : l'icône « coupé », en haut à droite, peut toucher les marques « FX » et « G 100 », en haut à gauche, sur un pad étroit à 200 %. Par ailleurs, « Tous les pads » ne montre pas qu'un pad est coupé.
10. **Détail, tests trop faibles.** `C18t36CoupesTest.whole()` (lignes 69-86) compte les textes coupés sans exiger que le texte soit à l'écran, et une erreur de l'écran est avalée (ligne 104). Si l'écran change ou plante, le test reste vert sans rien prouver.
11. **Détail, preuves manquantes.** Aucun test pour : la page choisie à la main sous le doigt, plusieurs doigts, « Tous les pads » pendant que la page tourne, le changement de partie (constat 1), l'appui long sur une case couverte par un triolet. « Tout couper » n'est regardé qu'à 100 %, et les pads couchés pas à 130 %. `aTouchWhileTheMusicStopsPutsTheHitWhereItWas` n'a jamais été vu rouge : le rapport le dit.
12. **Détail, neuf, annoncé par le rapport.** Le texte « %s (synthétisé) » ne sert plus mais reste dans les 14 catalogues. Il s'ajoute au rouge déjà connu de `I18nCatalogTest.noTranslationIsLeftUnused`.

## Non pris

- V1-174 : la raison tient. Un coup neuf est posé à la force 1, et « Fort » vaut 1 (RVM:11013-11033, RS:1536 et suivantes). Changer cela touche un fichier interdit au lot et le son des coups posés.
- V1-239 : la raison tient. Le texte est dans `ui/PartHeader.kt`, et `PlayStripLogicTest.kt:65`, hors liste, en exige un morceau (« touche la grille »). Le rapport et les décisions le disent maintenant justement.

## Vérifié

- VOISIN-63, dans une même partie : la mesure est prise avant la case et rendue après elle. Elle est relâchée au lever du dernier doigt, à l'annulation et à la disparition de l'écran (`finally`) : pas de page bloquée trouvée. Une page choisie à la main s'affiche quand même. Musique arrêtée sous le doigt : la mesure reste.
- V1-156 : numéros et titres concordent dans toutes les mesures proposées, 3/4 compris (toujours 4 cases par temps), sauf le constat 3.
- V1-244 : la grille, la carte et la feuille prennent le même nom (`padName`). Le nom posé sur le pad est bien celui de la liste avant le « · » ; la liste, elle, ajoute l'origine.
- Marque « FX » : volume, panoramique, muet et solo n'y comptent pas ; effets, envois et macros y comptent, rien d'oublié.
- Textes : les 14 fichiers `c18t_36.json` existent, « coupé », « Coup %d » et « Son d'origine » sont dans les 14 langues, aucun texte français en dur neuf vu.
- Fichiers : les 25 fichiers changés sont dans la liste de la fiche.
- Rapport et décisions : ils décrivent bien le code. Les ajouts sont justes : VOISIN-63 tenu pour la mesure et pas pour la partie, le triolet, la coche, le mot turc. Les constats 2, 6, 8, 9 et 10 n'y sont pas repris : ils restent ici.
- Témoins `#control…` demandés par la fiche : aucun dans les tests `Cherche18*` de la branche source `eq/cherche-langues` (9fd8b0ef). Il n'y avait donc rien à reprendre.

## Non vérifié

- Aucun test, aucun Gradle, aucune capture : les résultats annoncés sont ceux du rapport, y compris ceux rejoués après le mot turc. Le constat 1 est lu dans le code, pas rejoué.
- Que « Son d'origine » fasse bien revenir la voix nommée.
- Rien sur un vrai téléphone : des cases d'environ 15 dp sur 28 dp dans « Tous les pads » restent à juger au doigt.
- Les traductions n'ont pas été relues par une personne dont c'est la langue.

## Relecture neuve de la fusion 54c709c749 (eq/c18t-63, avec les lots 01, 10 et les textes), 2026-12-24

Relecteur neuf, lecture par git seulement, depuis 8adbcd62df (base de fusion cf4fe165c0). Aucun test, aucune compilation, aucune capture.

1. **Mineur, apporté par la fusion : la coche du pad cymbale peut désigner un autre son.** V1-265 renomme la cymbale façonnée par l'assistant de « Ride » en « Cymbale » (`StarterWizard.kt:549`, affichée par `DefaultNames.kt:167`). La liste « Son » du pad 13 propose déjà la voix du kit sous le nom « Cymbale » (`SoundLibraryViewModel.kt:235`, `DrumKitInfo.kt:13`), et la coche se pose par le nom (`KitAndPadSheets.kt:219-222`). Scénario : morceau de l'assistant avec sa cymbale façonnée, feuille du pad 13 : la tuile « Cymbale » cochée est la voix brute du kit, plus longue ; la toucher remplace le son par un autre du même nom. Même cause pour un son de kit « … · Crash » montré « Cymbale » (`DefaultNames.kt:149`). C'est un cas de plus du constat 5 de la relecture précédente ; toujours une seule coche. Lu dans le code, pas vu à l'écran.
2. **Mineur, déjà là, annoncé par le lot.** « %s (synthétisé) » (`rhythm.json:19`, 14 langues) n'est plus écrit dans le code ; il compte dans `I18nCatalogTest.noTranslationIsLeftUnused`, dit déjà rouge par la relecture précédente, pas rejoué.
3. **Les autres constats de la relecture de 8adbcd62df restent valables** (son constat 7 était déjà réglé). VOISIN-63 n'est toujours pas tenu quand le morceau change de partie.

Vérifié : `git show --remerge-diff` vide, aucun fichier changé des deux côtés ; les fichiers du lot identiques entre 8adbcd62df et la tête, sauf la relecture ; ceux venus de 63 identiques à sa branche ; signatures (`padName`, `PadSheetUi`) ; repères du tuto toujours là ; 3184 catalogues JSON valides, sans doublon ni valeur vide, 119166 entrées (119152 de 63 et les 14 « Temps %d » du lot) ; zones `c18t_36`, `c18t_01`, `c18t_10`, `c18t_63` déclarées une fois dans `I18n.kt` ; les 58 `tr("…")` ajoutés ont leur clé anglaise.

Non vérifié : `SeatState`, `RepT17PadliveWordsTest`, `RepTuto5ChooserTest` pas lus ; `mots_simples.json` absent de 8 langues sur 14, avant comme après la fusion, raison pas cherchée ; qualité des traductions de 63, 01 et 10.

`relu` passe de 8adbcd62df à 032c63cfbd : code relu à 54c709c749 ; ensuite, seuls le rapport et les dossiers des sièges ont changé.

Verdict : 0 bloquant, 0 grave
