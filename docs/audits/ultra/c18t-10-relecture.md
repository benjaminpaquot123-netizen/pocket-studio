# Relecture du lot C18T-10
relu : 587099482150c02db3dc60210a7ddc60df00247a

Deuxième passe : `git diff 2af73052 HEAD` ne contient qu'un test et le rapport, aucun code d'appli. Lecture seule, aucun Gradle lancé par moi.

## Constats restants
1. **Moyen, mesuré par l'auteur, ouvert (lot à part)** : `record/RecordBar.kt:191` et `RunningBar`. À 336 dp de barre et 200 %, elle passe de 147 à 267 dp au départ d'une prise (+120), contre 190 à 267 avant le lot (+77).
   - 336 dp, c'est la largeur de la barre sur le téléphone de 360 dp, celui du défaut ajouté : le rapport ne le dit pas.
   - Hérité pour la hauteur de la prise, aggravé de 43 dp pour le saut. Le rapport le dit juste.
   - La phrase « les touches se voient entières et se jouent » n'est prouvée qu'au repos : `phone360At200` ne lance aucune prise. Pendant la prise, les touches sont sans doute encore coupées, comme avant : la page ne glisse que de la hauteur de la barre des pistes (`synth/SynthScreen.kt:501`). Déduit du code, non mesuré. À écrire à côté de la phrase dans le rapport.
   - Pas grave à mes yeux : le repos est réparé, et la barre de prise n'est pas plus haute qu'avant.
2. **Mineur, ouvert** : `generate/GenerateScreen.kt` (Checking). Après « Annuler », rien ne change à l'écran avant la fin du fichier en cours. Le rapport dit le délai, pas l'absence de retour visuel.
3. **Mineur, déclaré** : `analysis/Spectrum.kt:83`. Un ronflement de 50 Hz peut s'afficher comme un sol grave (vu en simulation).
4. **Mineur, déclaré en partie** : `C18t10AccordeurTest` ne joue que des sons de synthèse. L'octave trop haute quand la 2e harmonique domine (déjà là avant le lot) n'est pas au rapport.
5. **Mineur, ouvert** : `generate/GenerateScreen.kt`. La question se ferme si le téléphone tourne ; rien n'est perdu.

## Constats fermés
- **Ancien 2 (arrêt non prouvé)** : fermé. `aCancelledCheckStopsAndKeepsTheModel` appelle le vrai `verify` après `cancel()`, avec un modèle abîmé. Sans la relecture de `cancelled`, `verify` rend `false` et supprime le modèle. Le résultat rouge sur le disque (« expected null, but was:<false> ») colle avec ce cas. Limites : annulation posée avant le premier fichier, pas entre deux ; l'arrêt entre la vérification et la fabrication n'est pas testé, et le rapport le dit.
- **Ancien 7 (hindi)** : retiré, c'était une erreur de ma part. Les questions voisines ont la même forme (« ये साउंड डिलीट करें? », « ये टेक फेंक दें? », et une dizaine d'autres).
- **Ancien 8 (`RepT17MixKeepTest#myFirstNoteMovesNoKeyInBigText`)** : hérité, confirmé par lecture. À 130 %, la barre au repos suit le même code qu'avant (la branche neuve commence à 150 %), et le test échoue avant de jouer une note. Le rapport dit vrai et explique l'absence dans « tests: ». Ce rouge reste à trancher par le chef.

## Preuves vues sur le disque
- Mesures avec le `RecordBar.kt` de la base (190, 86 et 91 au repos ; 267 et 225 en prise) : conformes au rapport.
- Self-test : 391 verts, 0 rouge, 168 sautés.
- Capture du Clavier à 200 % sur 360 dp : touches entières au repos.

## Non vérifié
- Aucune trace sur le disque : les mesures avec le `RecordBar.kt` du lot (147 colle avec le code), le passage vert du nouveau test, le rejeu du rouge hérité avec `cea5f6f1`.
- La cause donnée au rouge hérité (l'en-tête), les touches pendant une prise à 200 %, vrai téléphone et vraie basse, CI, fusion avec C18T-01.

## Troisième passe : fusion de C18T-01 (relecteur neuf)

Lu : la fusion `72190fdff`, `029d2511c` et `894ec05ef`. Lecture seule, aucun Gradle.

Vérifié par script :
- Dans les 14 langues, `c18t_01.json` est identique à `78d5a8414` (17 clés) et `c18t_10.json` à `5ae50180c` (4 clés) : mêmes clés partout, aucune vide, mêmes jetons `%s`/`%d`.
- Aucune clé commune aux deux, ni à un autre catalogue : aucune traduction en double. Les deux zones sont dans `AREAS` (`I18n.kt:226`).
- Fusion refaite à blanc : seuls ces 28 catalogues étaient en conflit, et la résolution n'enlève que les marqueurs. Aucun code d'appli commun aux deux lots, sauf `I18n.kt`, où la fusion est automatique et juste.
- Les 16 « chemin: » pointent un `@Test` existant, sans `@Ignore`. « fichiers: » couvre tous les fichiers propres au lot.

Constats neufs :
1. **Mineur** : `c18t-10-rapport.md:33` ajoute `PadLiveScreen.kt` à « fichiers: » sans dire pourquoi. Aucun commit du lot n'y touche : le changement vient de BASE-C18T (`91cd0f88b`, déjà relu dans `base-c18t-relecture.md`).
2. **Mineur** : `c18t-10-rapport.md:29` dit encore la fusion avec C18T-01 « non essayé » et sans conflit attendu ; elle est faite, avec 28 conflits de catalogues.
3. **Mineur** : `c18t-10-rapport.md`, « Ce qui n'est pas vert », point 2, compte 7 clés orphelines. La fusion apporte en plus « Ride (cymbale) » (`model.json`), déclarée par C18T-01 : 8 attendues, déduit et non joué.
4. **Mineur** : les fichiers propres à C18T-01 (`DefaultNames.kt`, `StarterWizard.kt`, `GuideAnalyzer.kt`, `CountWordsTest.kt` et ses tests) ne sont que dans son rapport. C18T-01 doit entrer avant ce lot, sinon le pré-vol les dira hors liste.

Non vérifié : aucun test rejoué sur la tête fusionnée, et le rapport n'en cite aucun ; la qualité des traductions. La réserve « fusion avec C18T-01 » de la passe précédente est levée à la lecture seulement.

(Verdict de cette passe : 0 bloquant, 0 grave.)

## Quatrième passe, 2026-12-23 : seconde fusion de C18T-01 et fusion du paquet 49 (relecteur neuf)

Lu : `d19248016`, `3f6050700`, `f95c7eaff`. Lecture seule, ni Gradle ni self-test. Les lots du paquet ne sont pas relus.

Vérifié :
- **Les deux fusions n'ont rien perdu.** Refaites à blanc (`git merge-tree`), elles donnent les mêmes arbres au bit près (`94294f924`, `24672ef2a`), sans conflit. `d19248016` n'apporte que le rapport et la relecture de C18T-01.
- **`PadLiveScreen.kt`** : identique au bit près à celui du paquet (`beda72747`). PADLIVE-2 (`385175ad0` : `nameFits`, le mot du coin) y est entière. `PadLiveBottomRow` (ligne 696) n'a plus de paramètre `twoTakes`, et ses trois appels (403, 434, 436) suivent ; `TwoTakesLine` n'est composée que là où elle est dite (402, 433). L'ancienne version apportée par BASE-C18T (`91cd0f88b`) était la fusion de deux commits déjà dans le paquet : rien d'elle ne manque.
- **Fichiers propres au lot** : `RecordBar.kt`, `RecordChoice.kt`, `Generate*`, `Spectrum.kt`, `AnalysisViews.kt`, les tests `C18t10*`, `I18n.kt` et les 14 `c18t_10.json` sont inchangés depuis `894ec05ef`. Les 14 `c18t_01.json` sont ceux de `e012ad25f`. Aucune clé de ces deux zones n'est en double dans un autre catalogue.
- **Tests, lus dans les XML** : appli 122 tests, 0 rouge, 1 sauté (`Tour8KeyboardBigFontTest#drive`) ; `:project-model` 30 tests, 1 rouge (`I18nCatalogTest#noTranslationIsLeftUnused`), avec exactement huit clés, dont « Ride (cymbale) ». Le code joué est `3f6050700` plus deux lignes de `SynthScreen.kt` (hors docs), comme le dit le rapport. `myFirstNoteMovesNoKeyInBigText` et `phone360At200` y sont verts ensemble.
- **« fichiers: »** : une fois C18T-01 entré, le lot ne change plus que ses fichiers à lui, tous couverts.

Constats :
1. **Mineur, neuf** : `c18t-10-rapport.md:36` cite « Pad Live… » en plus de `RepRestesB*`. Les seules classes du dossier `padlive` jouées sont trois `RepRestesB*`. Les tests de PADLIVE-2 (`RepT17PadliveWordsTest`, `RepT17PadliveStillPadsTest`) ne sont pas dans ce rejeu, alors que la phrase le laisse croire. Risque faible : le fichier est celui du paquet.
2. **Mineur, reste ouvert** : huit fichiers de C18T-01 (`CountWordsTest.kt`, `C18t01CymbalNameTest.kt`, `DefaultNames.kt`, `StarterWizard.kt`, `GuideAnalyzer.kt`, trois tests de `project-model`) sont hors de « fichiers: ». C18T-01 n'est pas dans `beda72747` : il doit entrer avant ce lot, sinon le pré-vol refuse. Le rapport ne le dit pas.
3. **Mineur, à savoir** : ce lot seul ne rend pas vert `RepT17MixKeepTest#myFirstNoteMovesNoKeyInBigText` ; c'est REP-T17-MIX, juste après, qui le fait. Entre les deux entrées ce rouge reste, hérité. Les deux lots doivent être dans la même CI de paquet.
4. **Mineur** : « Ce qui n'est pas vert » du rapport dit encore « Non réparé » (point 1) et « 7 clés » (point 2) ; la section « Entrée au paquet 49 » les corrige plus haut, sans que les points eux-mêmes changent.

Constats de la troisième passe : 1 et 2 fermés ; 3 fermé par le rejeu (huit clés, voir 4 ci-dessus) ; 4 reste ouvert (voir 2). Ceux des passes d'avant ne bougent pas, le code du lot n'ayant pas changé.

Non vérifié : aucun test joué par moi, ni self-test ni garde transverse sur la tête fusionnée (le rapport n'en cite pas sur cette tête) ; la tête du lot sans REP-T17-MIX n'a pas de rejeu à elle ; la purge promise des huit clés ; la CI ; un vrai téléphone.

(Verdict de cette passe : 0 bloquant, 0 grave.)

## Cinquième passe, 2026-12-23 : zones de textes 58 à 91 (relecteur neuf)

Lu : `f95c7eaff..587099482`, soit la quatrième relecture (`af30e0ef0`) et la fusion `587099482`, qui apporte `5ed3d7c0f` de C18T-01. Lecture seule, ni Gradle ni self-test.

Vérifié par script :
- **La fusion n'ajoute rien d'autre.** `git show --remerge-diff` est vide, et ce qu'elle change par rapport à son premier parent est exactement le contenu de `5ed3d7c0f` : 476 catalogues neufs et `I18n.kt`. `I18n.kt` est identique à celui du second parent.
- **Zones** : `c18t_01` à `c18t_91` sont déclarées une fois chacune (227 zones en tout dans `AREAS`, aucun doublon). Les 14 langues ont chacune leurs 91 fichiers, ni manquant ni en trop. Les 476 neufs (34 zones, 14 langues) valent tous `{}`.
- **Catalogues remplis** : `c18t_01.json` (17 clés) et `c18t_10.json` (4 clés) sont inchangés depuis `f95c7eaff` dans les 14 langues, mêmes clés partout, aucune valeur vide.
- **Code** : depuis `f95c7eaff`, `I18n.kt` est le seul fichier Kotlin changé. Rien n'a bougé dans `app/`, `PadLiveScreen.kt` et tests compris.
- **« fichiers: »** : reste juste. `I18n.kt` et le dossier `project-model/src/main/resources/i18n/` y sont, et couvrent tout ce que la fusion apporte.

Constat neuf :
1. **Mineur** : `c18t-10-rapport.md:29` dit que le commit repris de `563d42d340` est le seul à toucher `I18n.kt`. Ce n'est plus vrai : `5ed3d7c0f` y touche aussi, venu lui aussi de C18T-01. Le rapport ne parle pas de cette troisième fusion.

Les constats des passes d'avant ne bougent pas, le code du lot n'ayant pas changé ; C18T-01 doit toujours entrer avant ce lot.

Non vérifié : aucun test rejoué sur cette tête (`I18nCatalogTest` compris), ni self-test, ni garde transverse, ni CI.

Verdict : 0 bloquant, 0 grave
