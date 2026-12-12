# Lot TUTO-4 (eq/l33-tuto4, 2026-12-08)

Base : intégration fusionnée (0949703f, 7b37a8ec).

| Défaut | Phrase d'acceptation | Résultat | Commits |
|---|---|---|---|
| TUTOA-13 | Quand le tuto me parle d'une mesure, je vois le choix des mesures en entier, pas caché sous l'en-tête « Partie ». | rouge puis vert (RhythmScreen.kt : la grille revient en vue avec le choix des mesures) | 292637da, 9dd647f9, revue 28286532 |
| TUTOA-17 | Quand je regarde les pads, je lis chaque nom en entier, les pastilles FX et R ne le couvrent pas. | déjà réglé par F047 (07cfb101) ; garde-fou ajouté | ebec649a |
| TUTOA-57 | Quand je fais un appui long sur une case pointillée, le menu de force s'ouvre du premier coup. | déjà réglé par T14 (keepSheetUntil) ; garde-fou rouge sur l'ancien code simulé (Facile), vert sur la base | 4f4699ed |
| TUTOA-19 | Quand le panneau du tuto est ouvert, ses boutons (écouter, marquer, fermer) et l'onglet « Mon morceau » se voient en entier, rien n'est coupé, sur Structure, Sons et Rythme simple. | entier sur la base (fr, ja, id, de ; 130 et 200 % ; 360 et 392 dp) ; garde-fou rouge sur un bouton simulé de 30 dp | 311bcb15, revue 28286532 |

Hors liste :
- d7d7d755 : conflit de fusion `hi/f35.json` (« वॉल्यूम » → « आवाज़ », mots hindi de tous les jours), fichier de conflit.
- Rouges déjà sur la base fe3e9c05 (hors de mes fichiers) : I18nCatalogTest ×4 (aFrenchTextHasOneTranslationAcrossAreas, dutchAndEnglishWording, everyTextPassedInAVariableComesFromACheckedSource, noTranslationIsLeftUnused).
- Spaces.kt (étiquette de l'onglet) n'a pas eu besoin d'être touché.

Relecture neuve : 2 points moyens corrigés (28286532 : la grille ne revient plus à chaque mesure pendant la lecture ni pour un autre pad ; le test TUTOA-19 échoue si aucun onglet n'est trouvé). 2 mineurs notés : T4PadNamesClearOfFxTest ne mesure que la pastille FX (R sur la même rangée) ; T4BarPagesInSightTest mesure par le haut de la page qui défile.

Vérifications : tests ciblés verts (T4*, RestesAForceSheetStaysTest, T9ReadMoreTest, F58HindiSimpleTest) ; shards selftest + policy OK ; selftest.sh --cas vert.

Garde transverse (14 classes, 548 tests) : 3 rouges, tous déjà rouges sur la base fe3e9c05 (rejoués là, mêmes messages) : langues (KoreanRegisterTest, I18nCatalogTest), T13DoneBarSparesMenuTest.annulerStaysOffThePartsMenus (« Annuler » dans la colonne ⋮, DoneBar.kt interdit ici), HomeAndPadsTest.anEmptyProjectReopenedShowsItsPads (project_nav absent après 10 s). Rien de neuf par ce lot.

Balayage du tuto (tuto-sweep.sh) : 0 chapitre bloqué ; 3 graves « velocite-non-verifiee » (afro_house, disco, liquid_dnb), hors de mes fichiers (validation des tutos, pas l'écran).

Captures : pas de capture neuve (Roborazzi n'écrit qu'en mode record et le passage en rendu natif fausse la mise en page de T4BarPagesInSightTest) ; les positions sont mesurées par les tests.
