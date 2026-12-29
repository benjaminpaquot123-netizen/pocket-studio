# REP-ETAGE-1 : le morceau « filtres » du paquet 53b (rapport)

Base : 92f40c1d253b0b5f68ba84673acd8b9bb77e7358 (tête d'`eq/paquet-53b`). Branche : `eq/rep-etage-1`. Code testé : 9180ebf7d8. Tout est « tenté » (pas encore constaté par un testeur neuf). `engine/` n'est pas touché.

tests: *Cma89RecordStaysPutTest *RythmeHeaderBigTextTest *C18t20LiveRetourTest *C18t24ParcoursTest *C18t49AllerVoirTest *Tour10EditionRollHintTest *CountWordsTest *Tour7MixEntryAboveGuideTest *L22PadLiveTempoTest *C18t54CopyBarTest *C18t91bFullClipTest *T1804FullLoopSaidTest, ProjectSessionTwoThreadsTest
fichiers: app/screenshots/tour10/roll_360_200_fr.png app/src/main/java/com/pocketstudio/app/rhythm/RvmAcidPages.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmNoteTakes.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmNotes.kt app/src/main/java/com/pocketstudio/app/ui/AppRootTabVoice.kt app/src/main/java/com/pocketstudio/app/ui/AppRootTracks.kt app/src/main/java/com/pocketstudio/app/ui/PartHeader.kt app/src/test/java/com/pocketstudio/app/journey/C18t24ParcoursTest.kt app/src/test/java/com/pocketstudio/app/mixer/Tour7MixEntryAboveGuideTest.kt app/src/test/java/com/pocketstudio/app/nav/AppHarness.kt app/src/test/java/com/pocketstudio/app/padlive/C18t20LiveRetourTest.kt app/src/test/java/com/pocketstudio/app/padlive/L22PadLiveTempoTest.kt app/src/test/java/com/pocketstudio/app/ui/RythmeHeaderBigTextTest.kt docs/decisions/rep-etage-1.md docs/lots/REP-ETAGE-1.md project-model/src/main/kotlin/com/pocketstudio/model/ProjectSession.kt project-model/src/main/resources/i18n/ar/c18t_02.json project-model/src/main/resources/i18n/ar/c18t_54.json project-model/src/main/resources/i18n/ar/c18t_91.json project-model/src/main/resources/i18n/de/c18t_02.json project-model/src/main/resources/i18n/de/c18t_54.json project-model/src/main/resources/i18n/de/c18t_91.json project-model/src/main/resources/i18n/en/c18t_02.json project-model/src/main/resources/i18n/en/c18t_54.json project-model/src/main/resources/i18n/en/c18t_91.json project-model/src/main/resources/i18n/es/c18t_02.json project-model/src/main/resources/i18n/es/c18t_54.json project-model/src/main/resources/i18n/es/c18t_91.json project-model/src/main/resources/i18n/hi/c18t_02.json project-model/src/main/resources/i18n/hi/c18t_54.json project-model/src/main/resources/i18n/hi/c18t_91.json project-model/src/main/resources/i18n/id/c18t_02.json project-model/src/main/resources/i18n/id/c18t_54.json project-model/src/main/resources/i18n/id/c18t_91.json project-model/src/main/resources/i18n/it/c18t_02.json project-model/src/main/resources/i18n/it/c18t_54.json project-model/src/main/resources/i18n/it/c18t_91.json project-model/src/main/resources/i18n/ja/c18t_02.json project-model/src/main/resources/i18n/ja/c18t_54.json project-model/src/main/resources/i18n/ja/c18t_91.json project-model/src/main/resources/i18n/ko/c18t_02.json project-model/src/main/resources/i18n/ko/c18t_54.json project-model/src/main/resources/i18n/ko/c18t_91.json project-model/src/main/resources/i18n/nl/c18t_02.json project-model/src/main/resources/i18n/nl/c18t_54.json project-model/src/main/resources/i18n/nl/c18t_91.json project-model/src/main/resources/i18n/pl/c18t_02.json project-model/src/main/resources/i18n/pl/c18t_54.json project-model/src/main/resources/i18n/pl/c18t_91.json project-model/src/main/resources/i18n/pt-BR/c18t_02.json project-model/src/main/resources/i18n/pt-BR/c18t_54.json project-model/src/main/resources/i18n/pt-BR/c18t_91.json project-model/src/main/resources/i18n/tr/c18t_02.json project-model/src/main/resources/i18n/tr/c18t_54.json project-model/src/main/resources/i18n/tr/c18t_91.json project-model/src/main/resources/i18n/zh-CN/c18t_02.json project-model/src/main/resources/i18n/zh-CN/c18t_54.json project-model/src/main/resources/i18n/zh-CN/c18t_91.json project-model/src/test/kotlin/com/pocketstudio/model/ProjectSessionTwoThreadsTest.kt docs/audits/ultra/rep-etage-1-rapport.md docs/audits/ultra/rep-etage-1-relecture.md docs/audits/ultra/rouges-constates/61e7f470c54e66eb41f5379e25da2be5a2ed5ea8/TEST-com.pocketstudio.app.lotb.Cma89RecordStaysPutTest.xml docs/audits/ultra/rouges-constates/61e7f470c54e66eb41f5379e25da2be5a2ed5ea8/rouge.txt docs/audits/ultra/rouges-constates/61e7f470c54e66eb41f5379e25da2be5a2ed5ea8/vert.xml docs/audits/ultra/rouges-constates/ee6ae49be59eb24a50b1762f40fd9665287f7d1a/TEST-com.pocketstudio.app.CountWordsTest.xml docs/audits/ultra/rouges-constates/ee6ae49be59eb24a50b1762f40fd9665287f7d1a/rouge.txt docs/audits/ultra/rouges-constates/ee6ae49be59eb24a50b1762f40fd9665287f7d1a/vert.xml

## Liste des chemins

chemin: Audio, bouton « Enregistrer » pendant que la musique démarre | test: Cma89RecordStaysPutTest#recordStaysUnderTheFingerAsTheMusicStarts
chemin: Rythme, en-tête de la partie à 200 % | test: RythmeHeaderBigTextTest#theHeaderKeepsNoEmptyPlaceAtTwiceTheText
chemin: Live, retour des pads quand les pistes audio sont pleines | test: C18t20LiveRetourTest#noAudioTrackLeftWhenThePadsAreWrittenIsSaid
chemin: Partager, un .zip à qui il manque un son | test: C18t24ParcoursTest#aZipMadeFromShareSaysTheSoundItLacks
chemin: Découpe, « Voir » après l'envoi sur un pad live | test: C18t49AllerVoirTest#seeAfterTheVoiceOnALivePadShowsThatPad
chemin: Piano roll à 200 % | test: Tour10EditionRollHintTest#theDottedBassNotesShowAboveThePanelOnASmallPhoneAt200
chemin: Acide, copie d'une mesure | test: CountWordsTest#aCountedWordGoesThroughThePluralRule
chemin: Mix Pro au-dessus du Guide | test: Tour7MixEntryAboveGuideTest#phoneAt100
chemin: Pad Live, tempo de la première boucle | test: L22PadLiveTempoTest#theFirstLoopOnAPadSaysItsTempoInPadLiveAndTheBarMovesIt

## Défauts

corrige: CMA-89 | gravité: moyen
corrige: REP-ETAGE-1-4 | gravité: grave | rejeu impossible : course entre deux fils, aucun siège ne la rejoue à coup sûr, prouvée par ProjectSessionTwoThreadsTest

| Point | Phrase | État | Preuve |
|---|---|---|---|
| 1 | « Enregistrer » reste sous le doigt quand la musique démarre. | tenté | Cma89RecordStaysPutTest, rouge sur la base, vert ici. |
| 2 | Pistes audio toutes pleines : le refus se dit. | tenté (test réaligné) | C18t20LiveRetourTest. L'appli n'est pas changée. |
| 3 | Un .zip partagé dit le son qui lui manque. | tenté (harnais) | C18t24ParcoursTest, 12 rouges sur 12 après un autre partage, vert ensuite. |
| 4 | L'envoi sur un pad live n'est pas effacé par la découpe qui s'écrit au même moment. | tenté | ProjectSessionTwoThreadsTest et C18t49AllerVoirTest, 3 rouges sur 3 avant. |
| 5 | La capture du piano roll à 200 % suit l'écran. | capture périmée, réenregistrée | Tour10EditionRollHintTest rejoué, atelier propre. |
| 6 | Un mot compté passe par la règle du pluriel. | tenté | CountWordsTest, LangTest et I18nCatalogTest verts. |
| 7 | Volume général entier au-dessus du Guide, les deux boutons après un défilement. | tenté (test réaligné) | Tour7MixEntryAboveGuideTest, reprise de `c2cc6867ec`. |
| 8 | Après un tempo réglé à la main, « Annuler » garde ce tempo. | tenté (test réaligné) | L22PadLiveTempoTest, 2 tests : avec et sans réglage à la main. |

- Point 1, cause : une note apparaît sous « Partie : A » quand la musique part, et pousse la page. La place de la plus haute des notes est maintenant gardée, sur la page Audio seule et debout seulement. Prix : un blanc sous « Partie : A » au repos. Page Rythme à 200 % (360 × 780, Mode simple, au repos) : arbre de l'écran identique à la base, 240 lignes comparées. La grille des pas y est sous le pli, sur la base comme ici : elle ne se voit qu'en défilant.
- Point 1, garde : la première version de RythmeHeaderBigTextTest (85be8444c0) ne gardait rien, elle restait verte avec la place réservée. Refaite en 6da54f0954 : rouge avec la place réservée sur Rythme (75 au lieu de 40), verte sans.
- Point 3, cause : `FileProvider` garde pour tout le processus les dossiers de la première application qui partage. Un processus de test en contient plusieurs, un téléphone une seule. Défaut du harnais, pas de l'appli.
- Point 4, cause : l'historique du projet se lisait, se calculait et s'écrivait sans verrou ; la découpe écrit depuis un fil de travail (`RvmStemBoard.kt:210`) et effaçait l'envoi. Dans le test, la reprise est sur un fil de travail ; sur le téléphone, sur le fil principal.
- Point 5 : « Simple » plus gros vient de C18T-44, les boutons de la barre de REP-BARRES, « + P » coupé plus tôt de C18T-04. Trois lots finis, avec leurs tests.

## Phrases retirées (à savoir pour l'étage 2)

Plus aucun code d'`app/src/main` ni de `project-model` ne les emploie. Un lot plus ancien peut encore les appeler : il faudra alors prendre la phrase neuve. Retirées dans les 14 langues, avec l'accord du chef.

- `c18t_54.json` : « La mesure %1$d était remplie : elle est remplacée par la mesure %2$d. » → « Mesure %1$d : elle était remplie, elle est remplacée par la mesure %2$d. »
- `c18t_54.json` : « Les mesures %1$d et %2$d sont déjà pareilles : rien n'a changé. » → « Mesures %1$d et %2$d : déjà pareilles, rien n'a changé. »
- `c18t_54.json` : « Mesure %1$d copiée dans la mesure %2$d. » → « Mesure %1$d : copiée dans la mesure %2$d. »
- `c18t_91.json` : « La boucle est pleine (%d notes) : efface des notes pour en ajouter. » → `fullLoopSaid()` (`RvmNotes.kt`), phrase en `%s` avec `trCount`.

Deux tests citent encore la quatrième en français (`C18t91bFullClipTest.kt:34` et `:59`, `T1804FullLoopSaidTest.kt:35`). Ils sont verts, la phrase affichée étant la même en français.

## Déjà fait

- Point 9, `I18nCatalogTest#noTranslationIsLeftUnused` : vert au départ, vert à la fin.

## Non pris

- `C18t32RetourAssistantTest#theAssistantIsStillThereAfterAKill` et `T1802NewNameTest#rightAfterAColdStartTheNameIsNew` : rouges à la grande suite de la base, verts à celle du lot sans que je les aie visés. Cause non cherchée : à tenir pour instables, pas pour réparés.
- `C18t07CreationsTest#aSongForMyProjectIsStillAskedAfterAKill` : instable déjà connu, vert dans mes deux grandes suites.
- Piano roll à 200 % : le « ? » est coupé en bas, avant comme après.

## Ce qui n'est pas vert

- Aucun test rouge dans ce qui a été joué. Restent 3 écarts de plus au juge et un RECALÉ au pré-vol (sections plus bas). Aucun testeur neuf ni vrai téléphone n'a constaté ces corrections ; aucune CI lancée.
- La preuve de Rythme à 200 % vaut pour une taille d'écran, en Mode simple.
- Les textes neufs des 14 langues n'ont pas été relus par quelqu'un qui les parle.

## Mesuré

- Grande suite filtres (392 filtres, un seul processus) : 548 classes, 3424 tests, 934 sautés, 0 rouge ; la base en avait 6 (C18t24, C18t49, C18t20, Cma89, C18t32, T1802). Pour C18t49, le rouge de la base était `theCutOpenedFromADrumPadSendsThePieceThere`, même symptôme que le point 4 ; la méthode de la fiche y était verte. Mêmes classes que la base ; C18t24ParcoursTest au rang 99 et C18t49AllerVoirTest au rang 238, comme sur la base, avec les mêmes classes avant eux. Jouée sur 85be8444c0 ; depuis, seul RythmeHeaderBigTextTest et des papiers ont changé.
- `:project-model:test` : 521 classes, 2471 tests, 1 sauté, 0 rouge.

## Self-test et garde transverse

- `scripts/bench/garde-transverse.sh` sur 9180ebf7d8 : vert, 48 classes, 757 tests.
- `scripts/bench/selftest.sh` sur 9180ebf7d8 : vert, 401 verts, 0 rouge, 0 en quarantaine, 168 sautés.
- Juge du chantier (`verifie-chantier.py`, sans résumé) : 1231 écarts sur la base, 1234 ici, soit **3 de plus**, tous « vert sans rouge du même test avant lui » : 4bf5114982 (point 2), cabc5d9fa1 (point 8), b77d711e49 (point 7). Ces tests étaient rouges avant le lot (point 2 : grande suite de la base ; 7 et 8 : fiche corrigée du chef), mais leurs verts ne changent que le test : la preuve « rouge constaté » n'est pas admise pour eux, et l'histoire ne se réécrit pas. Le portail peut refuser cette montée : au chef de la trancher.
- Les deux autres verts sans commit « rouge: » (61e7f470c5, point 1 ; ee6ae49be5, point 6) changent l'appli : rouge rejoué sur leur parent, vert sur eux, preuves dans `docs/audits/ultra/rouges-constates/`.

## Pré-vol

- Joué depuis une copie à la tête de la base (depuis l'atelier du lot, il se compare à lui-même et dit PRÊT à vide). Un RECALÉ : `app/src/main/java/com/pocketstudio/app/ui/AppRootTracks.kt` est aussi touché par `eq/rep-restes-mix`, lot fini et pas encore entré, qui n'est pas une base de celui-ci. Fichier autorisé par le chef. Les deux branches se fusionnent sans conflit (essai en mémoire, rien de joué dessus) : l'ordre d'entrée est au chef.
