# C18T-36 : les pads, leur feuille, « Tous les pads » et les pads en direct, rapport

Branche `eq/c18t-36`, partie de la tête finie de `eq/c18t-63` (`cf4fe165`). Rouges : `ba0ef7c4` (19 tests rouges). Corrections : `ffcf7369`, `d24074c9`, puis un mot turc après la première relecture. État : « tenté » pour les 12.

## Tentés
- C18-langues-08 : la consigne des pads en direct s'écrit entière à 130 %, même pendant une prise.
- C18-langues-07 : « Tout couper » s'écrit entier pendant une prise.
- C18-langues-09 : « en attente » s'écrit entier, debout à 130 % et couché.
- V1-244 : la grille, la fiche, la carte « Son du pad » et la liste disent le même nom.
- V1-243 : le son que joue le pad est coché dans la liste, seul ; un son venu d'ailleurs y a sa case.
- V1-214 : un pad coupé porte un haut-parleur barré.
- V1-253, C18-langues-20 : « Tous les pads » a des cases plus hautes qui se touchent, monte en haut de l'écran à la touche, et écrit les 16 noms entiers.
- V1-156 : la case marquée « 2 » ouvre « Temps 2 ».
- V1-144 : le volume et la place d'un pad n'allument plus « FX ».
- V1-132 : le pourcentage du volume s'écrit à côté du nom.
- VOISIN-63 : la page ne tourne plus sous un doigt posé sur les cases ; la feuille s'ouvre sur la case touchée.

Déjà faits : aucun.

## Non pris
- V1-174 : un coup neuf a déjà la force la plus haute, « Fort » ne peut donc pas le dépasser. Il faut `RhythmViewModel.kt`, interdit au lot, et cela change le son de tout coup posé.
- V1-239 : `PlayStripLogicTest.kt:65`, hors de la liste, exige un morceau de l'ancien texte. Texte prêt : « Le morceau joue : dès que tu modifies cette partie, elle reste sous tes doigts, en boucle. »

Clé orpheline créée : `%s (synthétisé)` dans `rhythm.json` (14 langues), à retirer par qui range les catalogues.

## Tests
- `*C18t36*` : 22 tests verts sur le dernier code. Verts dès le départ : trois témoins (`aSoundOfTheListIsTicked`, `aGestureGivenUpLetsThePageFollowAgain`, `aPadsOwnEffectStillSaysFx`) et `aTouchWhileTheMusicStopsPutsTheHitWhereItWas`, écrit avec la correction, donc jamais vu rouge.
- Anciennes classes de la liste, 480 cas, jouées sur `ffcf7369` : 1 rouge causé par ce lot, `GestureBudgetTest#aStrokeCutShortIsStillItsOwnUndoStep`, corrigé dans `d24074c9`. Rejouées depuis : 106 cas, verts, dont cette classe. Le reste des 480 n'a pas été rejoué après cette correction (3 lignes de `RhythmScreen.kt`).
- Ancien test modifié : `PadHoldAndTrackDeleteTest#thePadsSoundNameIsShownWhole` attendait « (synthétisé) » ; il attend le nom du pad (phrase de V1-244).
- Sur `d24074c9` : `:project-model:test` entier, 1 rouge, `I18nCatalogTest.noTranslationIsLeftUnused` : 7 clés héritées et la clé orpheline de ce lot.
- `garde-transverse.sh` : 771 cas, ce même rouge et `Tour8KeyboardBigFontTest#phone360At200`, hérité.
- `*CaptureMatrix*` : vert. `selftest.sh` : vert, 391 verts, 0 rouge.
- Captures regardées en entier, en français : Rythme, « Tous les pads », feuille d'un pad (son du kit et son venu d'ailleurs), pad coupé, pads en direct (carte, plein écran, prise, effets). Rien de coupé.
- Après la première relecture, seul le mot turc de « Temps %d » a changé (« Zaman », la durée, devient « Ana vuruş ») : `*C18t36*` et les tests des catalogues rejoués, même seul rouge ; le reste n'a pas été rejoué.

## À savoir
- Feuille d'un coup : le titre dit « Temps 2 », la ligne du dessous dit encore « Décalage du coup 5 ».
- VOISIN-63 est tenu pour la mesure, pas pour la partie. Défaut voisin, déjà là avant le lot, trouvé par la relecture (lu, pas rejoué) : si le morceau passe à une autre partie pendant que le doigt est posé, le coup s'écrit dans la partie qui arrive. Il faut `RhythmViewModel.kt`. À donner à un prochain lot.
- Un appui long sur la case « 2 » couverte par un triolet commencé avant elle ouvre le coup du triolet, donc « Coup 4 ».
- Si deux sons de la liste portent le même nom, le premier des deux est coché (lu, pas rejoué ; aucun cas réel connu).
- Pendant un tuto, « Tous les pads » ne monte pas en haut de l'écran : le tuto place l'écran lui-même.
- « Temps %d » : les traductions n'ont pas été relues par une personne dont c'est la langue, et les captures des autres langues n'ont pas été regardées.
- Rien n'a été essayé sur un vrai téléphone.

tests: C18t36CoupesTest, C18t36RythmeTest, C18t36LivePadsTest, PadHoldAndTrackDeleteTest, GestureBudgetTest, Tour8TutoGesturesAllPadsTest, T4GhostLongPressMenuTest, T16RollCloseTest, RvmAllPadsGridTest, Rythme3Tutob34Test, TutoJourneyTest
fichiers: app/src/main/java/com/pocketstudio/app/rhythm/KitAndPadSheets.kt, app/src/main/java/com/pocketstudio/app/rhythm/RhythmScreen.kt, app/src/main/java/com/pocketstudio/app/session/LivePadsCard.kt, app/src/main/java/com/pocketstudio/app/session/LivePadsFullScreen.kt, app/src/test/java/com/pocketstudio/app/audit/C18t36CoupesTest.kt, app/src/test/java/com/pocketstudio/app/nav/PadHoldAndTrackDeleteTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t36RythmeTest.kt, app/src/test/java/com/pocketstudio/app/session/C18t36LivePadsTest.kt, project-model/src/main/kotlin/com/pocketstudio/model/Project.kt, project-model/src/main/resources/i18n/ar/c18t_36.json, project-model/src/main/resources/i18n/de/c18t_36.json, project-model/src/main/resources/i18n/en/c18t_36.json, project-model/src/main/resources/i18n/es/c18t_36.json, project-model/src/main/resources/i18n/hi/c18t_36.json, project-model/src/main/resources/i18n/id/c18t_36.json, project-model/src/main/resources/i18n/it/c18t_36.json, project-model/src/main/resources/i18n/ja/c18t_36.json, project-model/src/main/resources/i18n/ko/c18t_36.json, project-model/src/main/resources/i18n/nl/c18t_36.json, project-model/src/main/resources/i18n/pl/c18t_36.json, project-model/src/main/resources/i18n/pt-BR/c18t_36.json, project-model/src/main/resources/i18n/tr/c18t_36.json, project-model/src/main/resources/i18n/zh-CN/c18t_36.json, docs/decisions/c18t-36.md, docs/audits/ultra/c18t-36-rapport.md, docs/audits/ultra/c18t-36-relecture.md
controle: c36/a | code testé: 54c709c749f3423daf805d623b03e0bfe030e4cb | bloqués: 0 | graves neufs: 0
controle: c36/b | code testé: 54c709c749f3423daf805d623b03e0bfe030e4cb | bloqués: 0 | graves neufs: 0
chemin: Rythme, feuille d'un pad, son du kit | test: C18t36RythmeTest#thePadsOwnSoundIsTicked
chemin: Rythme, feuille d'un pad, son venu d'ailleurs | test: C18t36RythmeTest#aSoundFromElsewhereIsInTheListAndTicked
chemin: Rythme, feuille d'un pad, nom du son | test: C18t36RythmeTest#theSheetsListSaysThePadsName
chemin: Rythme, carte « Son du pad » | test: C18t36RythmeTest#theSoundCardSaysThePadsName
chemin: Rythme, pad coupé | test: C18t36RythmeTest#aPadCutSaysSo
chemin: Rythme, badge « FX » | test: C18t36RythmeTest#aPadsVolumeAndPlaceAreNoEffect
chemin: Rythme, feuille d'un coup sur un temps | test: C18t36RythmeTest#theCellMarkedTwoOpensBeatTwo
chemin: Rythme, « Tous les pads », rangées | test: C18t36RythmeTest#allPadsShowsMoreRowsOfTallerCells
chemin: Rythme, « Tous les pads », les 16 noms | test: C18t36CoupesTest#theSixteenPadsKeepTheirNames_french
chemin: Rythme, « Tous les pads », les 16 noms à 130 % | test: C18t36CoupesTest#theSixteenPadsKeepTheirNames_frenchLargeText
chemin: Rythme, doigt gardé pendant que la page tourne | test: C18t36RythmeTest#aFingerHeldWhileThePageTurnsKeepsItsCell
chemin: Rythme, touche pendant que la page tourne | test: C18t36RythmeTest#aTouchWhileThePageTurnsPutsTheHitWhereItWas
chemin: Pads en direct, « Tout couper » pendant une prise | test: C18t36CoupesTest#stopEverythingIsWholeWhileRecording
chemin: Pads en direct, consigne à 130 % | test: C18t36CoupesTest#theLiveHintKeepsItsLongPress
chemin: Pads en direct, « en attente » debout à 130 % | test: C18t36CoupesTest#aWaitingPadSaysSo_frenchLargeText
chemin: Pads en direct, « en attente » couché | test: C18t36CoupesTest#lyingDownAWaitingPadSaysSo
chemin: Pads en direct, volume du pad | test: C18t36LivePadsTest#thePadsVolumeIsWrittenBesideItsName
Gravité au format du pré-vol : « gêne » de la fiche = moyen, « détail » = mineur.

corrige: C18-langues-08 | gravité: moyen
corrige: C18-langues-07 | gravité: moyen
corrige: C18-langues-09 | gravité: moyen
corrige: VOISIN-63 | gravité: moyen
corrige: V1-244 | gravité: mineur
corrige: V1-243 | gravité: mineur
corrige: V1-214 | gravité: mineur
corrige: V1-253 | gravité: mineur
corrige: V1-156 | gravité: mineur
corrige: V1-144 | gravité: mineur
corrige: V1-132 | gravité: mineur
corrige: C18-langues-20 | gravité: mineur

## Sièges de contrôle du tuto (2026-12-24, PRÉPA-50)

Deux débutants neufs (sous-agents neufs, chacun avec sa seule fiche) ont joué le tuto Boom bap sur la tête du lot : `c36/a` du chapitre 1 au « Bravo » (13 chapitres sur 13), `c36/b` du chapitre 6 au « Bravo ». Aucun chapitre bloqué, aucun grave. Self-test du banc vert avant (343 verts, 0 rouge).

Défaut vu par les deux, moyen (contourné en 2 gestes) : chapitre 12, « Accords » baissé (à −2 pour l'un, à −3 pour l'autre), la consigne redemande « Accords » et « Mélodie » reste hors de l'écran ; « Lire » puis « Y aller » débloquent. Pas cherché si le lot l'apporte ou s'il était là avant. Les autres constats sont des finitions : voir les deux rapports.

Écart de méthode, à peser : le banc relève plusieurs gestes enchaînés dans un même appel 27 fois pour `c36/a` et 16 fois pour `c36/b` (« siège à regarder », non bloquant) ; entre ces gestes, le débutant n'a pas relu l'écran avant d'agir. Les images des écrans ne sont pas commitées (35 Mo), comme aux tours précédents ; les écrans en texte le sont.

Balayage du robot (`scripts/bench/tuto-sweep.sh`, même code, 2026-12-24) : 0 grave ; lignes de finition : validation 8, text 5, screen 19.
