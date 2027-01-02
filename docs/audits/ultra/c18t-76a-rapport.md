# Lot C18T-76A : vrais instruments, favoris, sauvegarde (rapport)

Branche `eq/c18t-76a`, partie de 22548eefc. Rouge 3f4153175, vert 9a3759804 ; grandes lettres : rouge 52d4014f4, vert 38a5b5490 ; après une première relecture neuve : rouge 89517c364, vert bc460af80 (dernier commit de code). Tout est « tenté » : pas encore constaté par un testeur neuf.

- Tentés : C18-rythme-150, 180, 433, 55.
- En partie : 167 et 182. Le panneau sait dire l'échec et l'absence de réseau, mais il lui manque trois lignes dans `AppRoot.kt`, interdit à ce lot (plus bas, pour 76B). Tant qu'elles n'y sont pas, l'appli dit encore « Bientôt disponible » hors ligne et tait l'échec dans ce panneau.
- Déjà faits, tests verts d'emblée : 181 (`C18t76aTelechargeTest#anInstrumentAskedForDuringTheQueueIsNotForgotten`) et 85 (`C18t76aPrisesTest#twoTakesRecoveredTogetherAreBothSaid`). Le premier test de 181 simulait la file ; réécrit après la relecture, il joue la vraie, et il devient rouge si l'on retire le départ des packs en attente.
- Non pris : aucun.
- C18-rythme-150 se prouve aussi dans `project-model` : `C18t76aSauvegardeTest`, 4 tests (retour de sauvegarde, .zip, morceau abîmé réparé, témoin). Une prise dont le fichier existe reste toujours. Les deux tests de reprise depuis la copie sont devenus rouges quand la correction a été retirée exprès.
- Première relecture neuve (38a5b5490) : 0 bloquant, 0 grave, 5 moyens. Réparés : toucher un instrument en route depuis une piste qui ne l'a pas ne faisait rien ; preuves de 181 et 150 complétées ; pourcentage selon la langue ; allemand. Les deux autres sont dans les limites 1 et 2.
- Choix et retours arrière : `docs/decisions/c18t-76a.md`.

## Lignes pour 76B (`AppRoot.kt`, fonction `realInstrumentsUi`, vers la ligne 5484)

Dans l'appel de `realItems(...)`, après la ligne `previewing = …,` :

```kotlin
            list = packs.index,
```

Dans l'appel de `RealInstrumentsUi(...)`, après la ligne `is808 = …,` :

```kotlin
        message = packs.message,
        retry = { libraryVm.refreshPacks() },
```

Les tests de 167 et 182 posent eux-mêmes ces trois valeurs : 76B doit les rejouer sur le vrai `realInstrumentsUi`.

## Limites

1. Moyen, 182, même après 76B : si la liste a déjà été lue une fois, `PackStore.fetchIndex` rend sa copie hors ligne ; les tuiles disent « À télécharger » et l'absence de réseau ne se dit qu'à l'échec du téléchargement (167). `PackStore.kt` est hors de ma liste.
2. Moyen, 167, pour 76B : `packs.message` porte aussi le bilan de « Tout télécharger » et l'échec d'autres packs, qui s'afficheraient dans ce panneau.
3. Moyen, 433 : les ☆ de sons d'un pack supprimé ne se voient plus mais comptent dans les 200 ; à la limite, il faut réinstaller le pack pour les enlever. Rare, rien n'est perdu.
4. Mineur, 150 : quand seule une ancienne prise manque, l'avis parle de sons à rechoisir « sur les pads et les pistes » ; un export .zip peut annoncer moins de sons absents que son import. Un morceau déjà revenu avant ce lot garde ses prises muettes.
5. Mineur : « Arrêter le téléchargement » ne nomme pas l'instrument (deux téléchargements, deux boutons au même nom).

## Captures

- Regardées en entier, non commitées : états mélangés, hors ligne, 200 % sur 360 dp, `real_instruments`. Pas regardés : la bulle des favoris pleins, la tablette.
- Images de référence périmées par le bouton d'arrêt, à refaire à l'entrée : `real_instruments.png` (captures de base, `scale130` fr et nl, tablettes).

## Fin de lot

- Sur bc460af80 (code inchangé depuis) : tests du lot, 23 verts. Garde transverse côté appli : 48 classes, 757 tests, 0 rouge ; sa partie « langues » n'a que le rouge hérité ci-dessous. Voisins de `RealInstruments.kt` et tests à garder verts : 264 verts, 29 sautés (captures d'autres écrans), le même rouge hérité ; `FinalAuditDataTest` : 5 verts, sur 156e7d299.
- Sur 9a3759804 : `:project-model:test` entier et les anciennes classes des fichiers touchés, 2244 verts, 4 sautés, le même rouge hérité. Pas rejoués en entier depuis ; ensuite n'ont changé que `RealInstruments.kt`, la traduction allemande et des tests.
- Self-test vert sur 156e7d299 : 401 verts, 0 rouge, 168 sautés. 156e7d299 fusionne la tête de `eq/c18t-34`, qui n'apporte que deux textes.
- Rouge restant, hérité : `I18nCatalogTest#noTranslationIsLeftUnused`, 10 clés orphelines d'autres lots (home, rhythm, audio, mixer, record, padlive, restes, ultra1z1, ultra2z5). Aucune de ce lot.

tests: *C18t76aEcouteTest *C18t76aTelechargeTest *C18t76aGrandesLettresTest *C18t76aFavorisTest *C18t76aPrisesTest
fichiers: app/src/main/java/com/pocketstudio/app/instruments/RealInstruments.kt app/src/main/java/com/pocketstudio/app/library/SoundLibraryViewModel.kt app/src/main/java/com/pocketstudio/app/rhythm/ProjectOpening.kt app/src/test/java/com/pocketstudio/app/instruments/C18t76aEcouteTest.kt app/src/test/java/com/pocketstudio/app/instruments/C18t76aGrandesLettresTest.kt app/src/test/java/com/pocketstudio/app/instruments/C18t76aTelechargeTest.kt app/src/test/java/com/pocketstudio/app/library/C18t76aFavorisTest.kt app/src/test/java/com/pocketstudio/app/rhythm/C18t76aPrisesTest.kt docs/audits/ultra/c18t-34-rapport.md docs/audits/ultra/c18t-34-relecture.md docs/audits/ultra/c18t-76a-rapport.md docs/audits/ultra/c18t-76a-relecture.md docs/decisions/c18t-76a.md project-model/src/main/kotlin/com/pocketstudio/model/ProjectCatalog.kt project-model/src/main/kotlin/com/pocketstudio/model/SoundMarks.kt project-model/src/main/resources/i18n/ar/c18t_76.json project-model/src/main/resources/i18n/de/c18t_76.json project-model/src/main/resources/i18n/en/c18t_76.json project-model/src/main/resources/i18n/es/c18t_76.json project-model/src/main/resources/i18n/hi/c18t_76.json project-model/src/main/resources/i18n/id/c18t_76.json project-model/src/main/resources/i18n/it/c18t_76.json project-model/src/main/resources/i18n/ja/c18t_76.json project-model/src/main/resources/i18n/ko/c18t_76.json project-model/src/main/resources/i18n/nl/c18t_76.json project-model/src/main/resources/i18n/pl/c18t_76.json project-model/src/main/resources/i18n/pt-BR/c18t_76.json project-model/src/main/resources/i18n/tr/c18t_76.json project-model/src/main/resources/i18n/zh-CN/c18t_76.json project-model/src/test/kotlin/com/pocketstudio/model/C18t76aSauvegardeTest.kt

## Chemins

chemin: Instruments réels, toucher deux fois un instrument | test: C18t76aTelechargeTest#touchingAnInstrumentTwiceDoesNotThrowItsDownloadAway
chemin: Instruments réels, une touche télécharge (témoin) | test: C18t76aTelechargeTest#control_oneTouchDownloadsTheInstrument
chemin: Instruments réels, bouton « Arrêter le téléchargement » | test: C18t76aTelechargeTest#theDownloadHasItsOwnNamedStop
chemin: Instruments réels, instrument en route rendu à la piste | test: C18t76aTelechargeTest#anInstrumentOnItsWayCanStillBeChosen
chemin: Instruments réels, demandé pendant « Tout compléter » | test: C18t76aTelechargeTest#anInstrumentAskedForDuringTheQueueIsNotForgotten
chemin: Instruments réels, téléchargement raté (panneau seul) | test: C18t76aTelechargeTest#aRealInstrumentThatCannotBeFetchedSaysSo
chemin: Instruments réels, sans réseau, « Réessayer » (panneau seul) | test: C18t76aTelechargeTest#offlineTheRealInstrumentsAreNotSaidToComeSoon
chemin: Instruments réels, instrument pas encore publié (témoin) | test: C18t76aTelechargeTest#control_anInstrumentNotPublishedIsSaidToComeSoon
chemin: Instruments réels, sans réseau, grandes lettres | test: C18t76aGrandesLettresTest#theOfflineLineCutsNoWord
chemin: Instruments réels, téléchargement, grandes lettres | test: C18t76aGrandesLettresTest#theDownloadUnderWayCutsNoWord
chemin: Instruments réels, écoute en cours | test: C18t76aEcouteTest#theStopOfAnInstrumentsPreviewSaysStop
chemin: Sons, une ☆ de plus sur une liste pleine | test: C18t76aFavorisTest#aStarOnAFullListErasesNoOldFavourite
chemin: Sons, liste de favoris pleine, le message | test: C18t76aFavorisTest#aStarRefusedSaysTheListIsFull
chemin: Ouverture, morceau repris de sa copie, « Prises » | test: C18t76aPrisesTest#theOpenSongBackFromItsCopyKeepsOnlyTheTakesStillThere
chemin: Ouverture après un arrêt brutal, voix et prise du Live | test: C18t76aPrisesTest#twoTakesRecoveredTogetherAreBothSaid

Dans les lignes suivantes, « gêne » du tri = moyen et « détail » = mineur (mots admis par le portail). 167 et 182 le sont en partie ; 181 et 85, déjà faits, n'y sont pas.

corrige: C18-rythme-150 | gravité: moyen
corrige: C18-rythme-180 | gravité: moyen
corrige: C18-rythme-167 | gravité: moyen
corrige: C18-rythme-182 | gravité: moyen
corrige: C18-rythme-433 | gravité: mineur
corrige: C18-rythme-55 | gravité: mineur
