# Rapport du lot C18T-33 (correcteur, 2026-12-23)

État : « tenté », jamais « corrigé » (un testeur neuf doit le constater). Branche `eq/c18t-33`, partie de `eq/c18t-72` 399969c40, avec les têtes finies de C18T-46, 51, 55, 80 et 30.
Rouges : `eaf45fc64`, puis après une première relecture `a1cff4a86`. Verts : `51fccd4ab`, `c0f944bed` (test seul), `0c11bcd04`, `3d4cfef65`, puis `2522f0e96` (dernier code).
Choix : `docs/decisions/c18t-33.md`.

| Défaut | Gravité | État | Preuve |
|---|---|---|---|
| C18-remix-34 | gêne | tenté | C18t33AtelierTest#leavingTheWorkshopStopsThePieceHeard ; #deletingThePieceHeardStopsIt ; #leavingTheTracksBoardStopsThePassageHeard |
| C18-remix-78 | gêne | tenté | C18t33DemandesTest#aDownloadAskedAgainAfterAFailureOpensTheSongsChoice |
| C18-remix-73 | gêne | tenté | C18t33BandeTest#aLaterTouchStillLandsUnderTheFinger ; #theSongStaysUnderTheFingerThatPutIt |
| C18-remix-90 | gêne | tenté | C18t33PoubelleTest#deletingASongSaysWhatBecomesOfItsPieces ; C18t33RetourTest#deletingASongFromTheHomeSaysItsPiecesGoToo |
| C18-remix-33 | gêne | tenté | C18t33EcouteSuiteTest#pausedWhileItLoadsTheSeparatedSongNeverStartsByItself |
| C18-remix-89 | gêne | tenté | C18t33PoubelleTest#onceTakenOutOfTheProjectTheSongCanBeDeleted |
| C18-remix-16 | gêne | tenté | C18t33PageTest#aSongThatCannotBeDeletedYetSaysWhy |
| C18-remix-181 | gêne | tenté | C18t33CasqueTest#headphonesOutStopsTheSongListenedTo |
| V1-103 | gêne | tenté | C18t33RetourTest#takeOutOfTheProjectIsOneScrollAwayAtMost |
| V1-036 | gêne | tenté | C18t33RetourTest#backFromTheWorkshopTheCutIsThereWithItsTicksAndItsUndo |
| V1-082 | gêne | tenté | C18t33RetourTest#theModelsButtonIsWholeUnderTheFinger ; #theModelsButtonIsWholeUnderTheFingerInLargeText |
| C18-remix-30 | détail | tenté | C18t33ImportTest#withoutAnyNetworkTheModelsQuestionNeverSaysWifi |
| C18-remix-173 | détail | tenté | C18t33PoubelleTest#aSongPlayedByAProjectInTheBinSaysWhatToDoWithTheBin ; #aSongPlayedByTwoProjectsIsNotAskedOutOfOneOnly |
| C18-remix-205 | détail | tenté | C18t33PoubelleTest#theOpenProjectIsNamedOnce |
| C18-remix-31 | détail | tenté | C18t33EcouteTest#listeningToASeparatedSongAsksForTheSound |
| Reste C18T-72 (C18-rythme-93, chanson) | détail | tenté | C18t33RetourTest#aSongsNameWithADotAndNoEndingIsKeptWhole ; #aLongSongTitleIsKeptWhole |
| Reste C18T-30 (annonce) | détail | tenté | C18t33RetourTest#aSongSeenReadyHereIsNotNewsOnTheHome ; C18t33AccueilTest#aSongSeenReadyOnTheRemixPageIsNotToldOnTheHome ; #aSongReadyWhileTheHomeCoversTheRemixPageIsToldThere |
| C18-langues-13 (reste) | gêne | déjà fait | C18t33CoupesTest#theSongPiecesAreNotSpelledLetterByLetter_frenchLargeText ; #theSongPiecesAreNotSpelledLetterByLetter_polish |

Phrases d'acceptation :
- C18-remix-34 : « Quand je quitte l'atelier ou le tableau des pistes, ou que je supprime le bout que j'écoute, le son s'arrête. »
- C18-remix-78 : « Quand je relance le téléchargement et qu'il réussit, le choix de la chanson s'ouvre, comme la première fois. »
- C18-remix-73 : « Où que je touche la bande, la chanson se pose sous mon doigt, à chaque fois. »
- C18-remix-90 : « Avant de supprimer une chanson, l'appli me dit ce que deviennent mes bouts ; aucun bout muet ne reste. »
- C18-remix-33 : « Si je lance mon morceau pendant que « Écouter » charge, la chanson séparée ne démarre pas par-dessus. »
- C18-remix-89 : « Quand j'ai retiré la chanson du morceau comme l'appli me le demande, je peux la supprimer. »
- C18-remix-16 : « Quand une chanson ne peut pas être supprimée, l'écran me dit pourquoi et quand elle pourra l'être. »
- C18-remix-181 : « Si je débranche mon casque pendant « Écouter », la chanson s'arrête, comme avec ▶. »
- V1-103 : « J'ouvre la chanson du morceau : « Retirer du morceau » est visible en un défilement au plus. »
- V1-036 : « Je touche ← dans l'atelier : la découpe revient avec mes coches et ↶. »
- V1-082 : « Je touche n'importe où sur le bouton orange du modèle : il télécharge et la fenêtre reste. »
- C18-remix-30 : « Sans connexion, la question du modèle me dit que je n'ai pas de réseau, jamais que je suis en Wi-Fi. »
- C18-remix-173 : « La fenêtre nomme chaque morceau qui joue la chanson et me dit quoi faire pour chacun, corbeille comprise. »
- C18-remix-205 : « Quand une chanson joue dans mon morceau ouvert, la poubelle me le nomme une seule fois. »
- C18-remix-31 : « Quand j'écoute une chanson séparée, la musique de l'autre appli se tait ou baisse, et revient quand j'arrête. »
- Reste C18T-72 (C18-rythme-93, chanson) : « Un son nommé « v1.2 kick » garde son nom entier ; « Kick lourd.wav » perd seulement « .wav ». »
- Reste C18T-30 (annonce) : « Un morceau que j'ai déjà vu dans Sons › Remix n'est plus annoncé « est prête » à l'accueil. »
- C18-langues-13 : « Je lis « Voix » et « Batterie » d'un seul tenant, en français à 130 % et en polonais. »

tests: C18t33AccueilTest, C18t33AtelierTest, C18t33BandeTest, C18t33CasqueTest, C18t33CoupesTest, C18t33DemandesTest, C18t33EcouteTest, C18t33EcouteSuiteTest, C18t33ImportTest, C18t33PageTest, C18t33PoubelleTest, C18t33RetourTest

fichiers: app/src/main/java/com/pocketstudio/app/remix/RemixScreen.kt, app/src/main/java/com/pocketstudio/app/remix/RemixViewModel.kt, app/src/main/java/com/pocketstudio/app/remix/StemStore.kt, app/src/main/java/com/pocketstudio/app/remix/WorkshopScreen.kt, app/src/test/java/com/pocketstudio/app/audit/C18t33CoupesTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t33AccueilTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t33AtelierTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t33BandeTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t33CasqueTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t33DemandesTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t33EcouteSuiteTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t33EcouteTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t33ImportTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t33PageTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t33PoubelleTest.kt, app/src/test/java/com/pocketstudio/app/remix/C18t33RetourTest.kt, docs/decisions/c18t-33.md, project-model/src/main/resources/i18n/ar/c18t_33.json, project-model/src/main/resources/i18n/de/c18t_33.json, project-model/src/main/resources/i18n/en/c18t_33.json, project-model/src/main/resources/i18n/es/c18t_33.json, project-model/src/main/resources/i18n/hi/c18t_33.json, project-model/src/main/resources/i18n/id/c18t_33.json, project-model/src/main/resources/i18n/it/c18t_33.json, project-model/src/main/resources/i18n/ja/c18t_33.json, project-model/src/main/resources/i18n/ko/c18t_33.json, project-model/src/main/resources/i18n/nl/c18t_33.json, project-model/src/main/resources/i18n/pl/c18t_33.json, project-model/src/main/resources/i18n/pt-BR/c18t_33.json, project-model/src/main/resources/i18n/tr/c18t_33.json, project-model/src/main/resources/i18n/zh-CN/c18t_33.json, docs/audits/ultra/c18t-33-rapport.md, docs/audits/ultra/c18t-33-relecture.md
fichiers: project-model/src/main/kotlin/com/pocketstudio/model/i18n/I18n.kt project-model/src/main/resources/i18n/*/c18t_01.json project-model/src/main/resources/i18n/*/c18t_03.json project-model/src/main/resources/i18n/*/c18t_09.json project-model/src/main/resources/i18n/*/c18t_10.json project-model/src/main/resources/i18n/*/c18t_14.json project-model/src/main/resources/i18n/*/c18t_39.json

Ligne ajoutée le 2026-12-24 par PRÉPA-50 à la demande du chef : ces fichiers sont dans la branche par ses fusions (textes et écrans d'autres lots, intégration), aucun commit du lot ne les écrit.

mesure avant: 27 tests du lot, 21 rouges ; après la première relecture, 4 rouges de plus
mesure après: 33 tests du lot (12 classes), 0 rouge

chemin: Sons › Remix, atelier et tableau des pistes | test: C18t33AtelierTest#leavingTheWorkshopStopsThePieceHeard
chemin: Sons › Remix, atelier et tableau des pistes | test: C18t33AtelierTest#deletingThePieceHeardStopsIt
chemin: Sons › Remix, atelier et tableau des pistes | test: C18t33AtelierTest#leavingTheTracksBoardStopsThePassageHeard
chemin: Sons › Remix, modèle | test: C18t33DemandesTest#aDownloadAskedAgainAfterAFailureOpensTheSongsChoice
chemin: Sons › Remix, bande | test: C18t33BandeTest#aLaterTouchStillLandsUnderTheFinger
chemin: Sons › Remix, bande | test: C18t33BandeTest#theSongStaysUnderTheFingerThatPutIt
chemin: Sons › Remix et accueil › Remix, poubelle | test: C18t33PoubelleTest#deletingASongSaysWhatBecomesOfItsPieces
chemin: Sons › Remix et accueil › Remix, poubelle | test: C18t33RetourTest#deletingASongFromTheHomeSaysItsPiecesGoToo
chemin: Sons › Remix | test: C18t33EcouteSuiteTest#pausedWhileItLoadsTheSeparatedSongNeverStartsByItself
chemin: Sons › Remix, poubelle | test: C18t33PoubelleTest#onceTakenOutOfTheProjectTheSongCanBeDeleted
chemin: Sons › Remix, carte de la chanson gardée | test: C18t33PageTest#aSongThatCannotBeDeletedYetSaysWhy
chemin: Sons › Remix | test: C18t33CasqueTest#headphonesOutStopsTheSongListenedTo
chemin: Sons › Remix, chanson du morceau | test: C18t33RetourTest#takeOutOfTheProjectIsOneScrollAwayAtMost
chemin: Découpe › atelier › ← | test: C18t33RetourTest#backFromTheWorkshopTheCutIsThereWithItsTicksAndItsUndo
chemin: Remix, fenêtre du modèle | test: C18t33RetourTest#theModelsButtonIsWholeUnderTheFinger
chemin: Remix, fenêtre du modèle | test: C18t33RetourTest#theModelsButtonIsWholeUnderTheFingerInLargeText
chemin: Remix, fenêtre du modèle | test: C18t33ImportTest#withoutAnyNetworkTheModelsQuestionNeverSaysWifi
chemin: Sons › Remix, poubelle | test: C18t33PoubelleTest#aSongPlayedByAProjectInTheBinSaysWhatToDoWithTheBin
chemin: Sons › Remix, poubelle | test: C18t33PoubelleTest#aSongPlayedByTwoProjectsIsNotAskedOutOfOneOnly
chemin: Sons › Remix, poubelle | test: C18t33PoubelleTest#theOpenProjectIsNamedOnce
chemin: Sons › Remix | test: C18t33EcouteTest#listeningToASeparatedSongAsksForTheSound
chemin: Sons › Remix | test: C18t33RetourTest#aSongsNameWithADotAndNoEndingIsKeptWhole
chemin: Sons › Remix | test: C18t33RetourTest#aLongSongTitleIsKeptWhole
chemin: Sons › Remix | test: C18t33RetourTest#aSongSeenReadyHereIsNotNewsOnTheHome
chemin: Sons › Remix | test: C18t33AccueilTest#aSongSeenReadyOnTheRemixPageIsNotToldOnTheHome
chemin: Sons › Remix | test: C18t33AccueilTest#aSongReadyWhileTheHomeCoversTheRemixPageIsToldThere

corrige: C18-remix-34 | gravité: moyen
corrige: C18-remix-78 | gravité: moyen
corrige: C18-remix-73 | gravité: moyen
corrige: C18-remix-90 | gravité: moyen
corrige: C18-remix-33 | gravité: moyen
corrige: C18-remix-89 | gravité: moyen
corrige: C18-remix-16 | gravité: moyen
corrige: C18-remix-181 | gravité: moyen
corrige: V1-103 | gravité: moyen
corrige: V1-036 | gravité: moyen
corrige: V1-082 | gravité: moyen
corrige: C18-remix-30 | gravité: mineur
corrige: C18-remix-173 | gravité: mineur
corrige: C18-remix-205 | gravité: mineur
corrige: C18-remix-31 | gravité: mineur

## Anciens tests changés
Aucun.

## Déjà faits
- C18-langues-13 : les deux tests sont verts d'emblée sur la base ; ils restent en preuve.

## Non pris
Aucun.

## Trouvé en route (première relecture)
- Depuis l'accueil, la suppression d'une chanson emportait ses bouts d'atelier sans le dire : réparé, rouge puis vert.
- Une chanson prête pendant que l'accueil couvre la page Remix n'était annoncée nulle part. Le chemin par « Mes projets » ne le montre pas ; Sons › Remix puis Retour le montre : rouge, puis réparé.
- La bande changeait d'échelle sous le doigt qui venait de poser la chanson : réparé.
- Un titre de plus de 40 lettres était coupé : réparé.
- Une chanson libérée entre deux lectures se disait gardée 24 h de plus : réparé, sans test propre.
- La date en turc se lisait « à partir de maintenant » : réparé.
- « Supprimer » touché très vite depuis l'accueil passait avant la phrase des bouts : le nombre est lu à l'ouverture de la fenêtre.

## Restes mineurs
- Les pistes s'effacent avant les bouts de l'atelier : si l'appli meurt entre les deux, des bouts muets restent (ordre voulu : l'inverse perdrait les bouts d'une chanson gardée).
- Quand on passe d'une chanson écoutée à une autre, le son est rendu un instant à l'autre appli.
- Si le téléphone refuse le son à « Écouter », ▶ ne dit rien.
- La fenêtre du modèle lit le réseau à son ouverture seulement.
- Hors de mes fichiers : les bouts écoutés dans l'atelier, la découpe et le tableau (`StemBoardRouter.kt`) ne demandent pas le son et n'écoutent pas le casque débranché.
- « Tu es en Wi-Fi » se dit de tout réseau non facturé.
- V1-082 : la cause commune est dans `ui-components`, `Windows.kt` (interdit ici) ; seule la fenêtre du modèle est réparée.
- Une seconde demande identique qui échoue tout de suite après la première reste armée ; la mémoire de la première se perd si on tourne le téléphone (`RemixScreen.kt`, effet des demandes).
- Bande touchée tout au bord droit : la chanson n'y est plus qu'un trait.
- La demande de découpe (`cutTicks`) n'est pas vidée si la chanson a disparu, ni gardée quand on tourne le téléphone.
- Le refus « joue dans… » écrit sur la carte reste affiché jusqu'au prochain toucher de la corbeille.
- Le nombre de bouts se lit sur le fil principal à l'ouverture de la fenêtre de suppression (un petit fichier, lu une fois), comme les autres lectures de l'étagère ; en mode strict il peut être signalé.
- Quatre tests prouvent un peu moins que leur phrase : Ecoute (le son rendu n'est pas vérifié), Page (l'heure n'est pas vérifiée), Import (la phrase « pas de réseau » non plus), Demandes (pas de cas relancé puis annulé).

## Clés orphelines
Aucune de c18t_33.json.

## Tests joués
Sur `74c3a878b` (dernier code, intégration du paquet 49 comprise) :
- le lot et les anciens tests des fichiers touchés (229 classes) : 1 rouge, hérité ;
- `:project-model:test` entier : 1958 tests, 1 rouge hérité, 1 sauté ;
- `scripts/bench/garde-transverse.sh` : 48 classes vertes (757 tests), mais « ROUGE langues » pour le seul `I18nCatalogTest` hérité, donc rouge au total ;
- `scripts/bench/selftest.sh` : vert, 401 verts, 0 rouge ;
- à part, les tests annoncés rouges par la fiche : 3 rouges hérités (`MuteSoloEverywhereTest`, 2 `CountWordsTest`).
Captures regardées en entier, pas commitées : fenêtre du modèle (100 % et 200 %), fenêtres de suppression, chanson gardée 24 h, « Retirer du morceau ».

## Ce qui n'est pas vert
- `WhereUsedBadgeTest#eachTileSaysWhereItsPieceServesTheLatestFirst` : hérité de C18T-55 (faac7404f). Le test attend « Live · Refrain · Pad 5 », l'appli dit « … Pad 5 du Live ». Absent du rapport de ce lot.
- `MuteSoloEverywhereTest#everyScreenWithMuteOrSoloUsesTheSharedButtons` : hérité de C18T-36 (ffcf73692), entré par la branche de C18T-55 : `RhythmScreen.kt` dessine lui-même le repère « coupé ».
- `I18nCatalogTest#noTranslationIsLeftUnused` : hérité, aucune clé de c18t_33.json.
- `BenchTour1Test#theMicrophoneHearsAVoice` : rouge une fois dans la garde du 2026-12-23 (46 864 échantillons lus pour 48 000), vert avant, puis 3 fois sur 3 seul, dans les deux self-tests et dans la dernière garde. Instable, cause non cherchée, hors de mes fichiers.
- `CountWordsTest#everyCountHasItsFormsInEveryLanguage` et `#aCountedWordGoesThroughThePluralRule` : hérités, rien de C18T-33 dans leurs messages.
- Annoncés rouges par la fiche, verts ici : F58HindiSimpleTest, AccessibilityScanTest, RepRestesCWordsTest, RepT17MixKeepTest, Tour8KeyboardBigFontTest, Oracles1215Test.
- Rien n'a été essayé sur un téléphone.
