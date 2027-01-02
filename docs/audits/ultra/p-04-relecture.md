# P-04 : relecture neuve

relu : af14ef288babe52c40b44445c685c45d69226216

Avant le relais du paquet 54, le lot seul avait été relu sur 7a244c31eb475e37df0a8fde6985f7d1dca141eb.

Relecture neuve du lot P-04, état 7a244c31eb475e37df0a8fde6985f7d1dca141eb, en deux passes. Première passe, sur f2881052bd : la fiche, le rapport, les décisions, les diffs du lot et de la fusion 23c0dd4a38, le code appelé autour (AppRoot, TopBar, ThumbBar, SoundLibraryViewModel), les tests neufs ou modifiés et les 14 fichiers p_04.json. Seconde passe : tout le diff f2881052bd..7a244c31eb (rouge 8b3ec3bfad, vert c67104009d, rapport 7a244c31eb). Lecture seule, sans Gradle : les résultats de tests cités par le rapport ne sont pas revérifiés ici. La seconde passe ne touche que la phrase de la visite et ses 14 traductions, la virgule du résumé, la place d'un commentaire, une assertion et le rapport ; rien d'autre n'a bougé. Traductions : 14 langues × 14 clés, seule la clé corrigée change dans chacune, « tablette » y est retirée partout, le sens est juste, et l'ancienne clé n'est plus dans le code ni dans les traductions. L'assertion ajoutée est bien rouge sur l'ancien texte (lu, non joué). Ni audio, ni nom de vendeur, ni secret vus. Le rapport dit vrai sur ce qui a été contrôlé ; il avoue que selftest.sh n'a pas été rejoué après les retouches, et il ne dit pas les réserves 2 et 5 ci-dessous.

Chemins abrégés : A/ = app/src/main/java/com/pocketstudio/app/, PM/ = project-model/src/main/kotlin/com/pocketstudio/model/, T/ = app/src/test/java/com/pocketstudio/app/.

## Phrases
- V2-186 : tenue, A/library/WizardScreen.kt:1352, T/library/P04AssistantTest.kt:125.
- V2-187 : tenue pour un motif choisi, A/library/WizardScreen.kt:1079, T/library/P04AssistantTest.kt:138 ; voir constat 4 pour « Celui du style ».
- V2-188 : tenue, A/library/WizardScreen.kt:1091 et A/ui/AppRoot.kt:1324-1331 (le Guide s'ouvre bien sur « Ton morceau est prêt »).
- V2-189 : tenue pour les lignes de rythme, en partie pour basse, accords et mélodie, A/library/WizardScreen.kt:767-779 et 1328 (constat 3).
- V2-211 : tenue, PM/StarterWizard.kt:1987, testée par P04ModelTest.
- V2-221 : tenue à 360×780 en texte normal, A/library/WizardScreen.kt:557-559, T/library/P04AssistantTest.kt:221 ; non prouvée ailleurs (constat 6).
- V2-225 : tenue, A/library/WizardScreen.kt:520, T/library/P04AssistantTest.kt:301 (tous les styles, texte à 1, 1,3 et 2, en français).
- V2-326 : tenue, A/library/WizardScreen.kt:546, T/library/P04AssistantTest.kt:243.
- V2-327 : tenue, A/settings/GuideDialog.kt:53-56. Téléphone debout : testé en Simple et en Pro (T/library/P04AssistantTest.kt:280-283). Tablette debout : ↶ ↷ au-dessus des onglets ; téléphone ou tablette couchés : tout en haut ; les deux lus dans A/ui/AppRoot.kt:1965, 3012 et 3279-3286. Exceptions rares au constat 2.
- V2-405 : tenue avec réserve, A/library/WizardScreen.kt:1000, T/library/P04AssistantTest.kt:253 (constat 7).
- V2-406 : tenue, mêmes preuves que V2-188.
- V2-408 : tenue, PM/StarterWizard.kt:2362, testée par P04ModelTest.
- V2-409 : tenue, PM/StarterWizard.kt:773 et A/library/WizardScreen.kt:1036, T/library/P04AssistantTest.kt:162 et 182 (constat 5).
- V2-183 : non tenue, car non prise par le lot. Raison confirmée : la phrase est recopiée dans guides/afrobeats.json, hors de la liste de la fiche. La correction voulue est écrite dans le rapport ; il reste à la confier à un autre lot.
- V1-175 : tenue. Plus aucun style ne se dit « le plus rapide » ; Gabber 175 BPM et Acidcore 185 rendent « parmi les plus rapides » vrai ; P04ModelTest.
- V1-125 : tenue, déjà faite, C18t43ShellTest.kt:244.

## Détails
Encore vrais :
1. Mineur, antérieur au lot, A/settings/GuideDialog.kt:83. La même visite, à sa dernière page en Pro, dit encore « Pour partager : ⤴, juste au-dessus des onglets ; écran couché ou tablette : tout en haut ». Le rapport écrit « à vérifier » ; le code tranche : c'est faux sur une tablette debout, car ⤴ suit la même barre du pouce que ↶ ↷ (`shareHere = !ui.undoAtThumb`, A/ui/TopBar.kt:381, et A/ui/AppRoot.kt:3281). La visite se contredit donc d'une page à l'autre sur cet appareil. T/settings/RepBarresGuideTest.kt:29 fige cette phrase et est hors de la liste : à confier à un autre lot, avec les 14 traductions.
2. Mineur, V2-327, A/ui/AppRoot.kt:3012-3018. Même debout, la barre du pouce disparaît dans quelques cas, et ↶ ↷ passent alors en haut : page du clavier sur un écran de moins de 700 dp de haut (petit téléphone, ou grande Taille d'affichage), vue Notes ou réglages du son sur un pliable ouvert de moins de 900 dp de haut, écran de moins de 480 dp. La visite ne le dit pas. Une phrase courte ne peut pas tout dire ; noté sans demander de correction.
3. Mineur, V2-189, A/library/WizardScreen.kt:767-779 et 1328. Pack du style téléchargé, mais recette qui n'en nomme aucun son pour la basse, les accords ou la mélodie : le son intégré reste choisi sans explication. La fiche ne visait que les lignes. De plus, la phrase dit « Le pack de ce style » même si seul le pack de la machine est installé. Avoué dans le rapport. Le test (T/library/P04AssistantTest.kt:195) ne couvre que la techno et le kick.
4. Mineur, V2-187, A/library/WizardScreen.kt:1079. Avec « Celui du style », le résumé n'écrit aucun motif de basse. Avoué dans le rapport.
5. Mineur, V2-409, A/library/WizardScreen.kt:1036 et T/library/P04AssistantTest.kt:162. Le test compare tous les styles, mais avec les réglages conseillés seulement ; parties coupées et choix à la main ne sont que lus dans le code. Le morceau est construit sur le fil de l'interface à l'entrée du résumé, une seule fois par choix, coût non mesuré. Les noms diffèrent encore entre « Quatre briques » et la liste (ce dernier point est avoué dans le rapport).
6. Mineur, V2-221, A/library/WizardScreen.kt:557-559. Non prouvé en écran couché avec un très grand texte : si les boutons dépassent la hauteur visible, l'un d'eux peut rester coupé. Avoué dans le rapport.
7. Mineur, V2-405, A/library/WizardScreen.kt:1000. « Avec le rythme » est en haut de la carte de la 303 et peut sortir de l'écran quand on descend aux derniers réglages. Avoué dans le rapport.
8. Mineur, historique. Les sujets de 3a2ecefa38 et 2badf6520b citent un test retiré depuis. Avoué dans le rapport.

Réparés depuis la première passe :
- V2-327, tablette debout : « ou tablette » retiré de la phrase sur ↶ ↷ (A/settings/GuideDialog.kt:53) et des 14 traductions, avec une assertion (T/library/P04AssistantTest.kt:271).
- Commentaire de `missingStylePacks` remis au-dessus de sa fonction (A/library/WizardScreen.kt:781-785).
- Liste des pistes ajoutées jointe par `listComma()` (A/library/WizardScreen.kt:1086). Correction de ma première passe : j'avais cité le japonais, le chinois et l'arabe ; cette fonction ne change la virgule qu'en arabe (PM/i18n/Reading.kt:11), et c'est la règle de toute l'appli.

## Fusion de relais du paquet 54, relue par un relecteur neuf

### Relecture d'empilement p-04, tête af14ef288b (fusion ce179fa695 = fa5227e133 + eba444d2fb)
Lu et vu :
- `git show --remerge-diff ce179fa695` : 14 conflits, tous dans `i18n/<langue>/p_04.json` (ajouté des deux côtés, vide `{}` d'un côté). Le côté plein est gardé ; aucune clé perdue.
- Aucun fichier de code du lot n'a été changé aussi par le dessous : pas de mélange de lignes dans un même fichier.
- Fonctions et classes dont la déclaration change d'un côté, cherchées dans les lignes ajoutées de l'autre (script) : aucune appelée à l'ancienne.
- `WizardScreen.kt:547` (« Pack de sons téléchargé » en mots), `:767` `builtInReason`, `:1033` `SummaryStep(…, installed)` et son seul appel `:336`, `:1097` `addedTracks`, `:1157` badge des parties sans compter « Fin » : cohérents.
- `StarterWizard.kt:773` `addedTracks`, `:1987-2015` `roleKey`, `:2375` `sectionLabel` : « Fin » est une partie à part ; aucun test de l'arbre n'attend encore « Drop → Fin » ; `SongShapeTest.kt:347` attend « Drop, Intro, Fin ».
- `GuideDialog.kt` (« Les commandes du morceau »), `StyleRecipes.kt:777` et `techno_hard.json:374` : même phrase du gabber des deux côtés.
- i18n : 14 langues valides, aucun doublon dans un fichier, +14 clés / -7. Les 7 phrases retirées ne sont plus appelées nulle part.
- Commit docs af14ef288b : 4 lignes du rapport, aucun code. Tout fichier d'app, de modèle et de scripts changé est nommé dans « fichiers: ».
- Aucun lien symbolique ni fichier audio ajouté ; aucun secret vu par recherche.
Constats :
- mineur : le lot est posé sur eba444d2fb, pas sur la tête actuelle d'`origin/eq/paquet-54` (1ac0ca7295). Les 4 commits manquants ne touchent que `scripts/bench/test_release_demandee.sh` et 3 textes de `docs/` ; aucun fichier commun avec les quatre lots, et la fusion d'essai (`git merge-tree`) est sans conflit.
Pas vérifié : aucun test joué par moi, aucune compilation, aucune capture regardée ; traductions lues en anglais seulement.

Verdict : 0 bloquant, 0 grave
