# Rapport du lot C18T-62 (correcteur)

Branche `eq/c18t-62`, partie de `eq/base-c18t` `ddcdae6119ab8c917058e1a718a624fdfd34ed0f`, plus les zones de textes (`563d42d340` puis `2050eff07f`). Code testé et relu : `73240790d1ccd6c4ee5712747700369e2994ccc2`. L'intégration (`27794fe570`) y est déjà contenue. État des six défauts : **tenté**.

| Défaut | Ce qui change | Rouge avant | Vert après |
|---|---|---|---|
| C18-rythme-338 | Le début et la fin d'un pad ne coupent plus que son propre son (`Sampler.cpp`, `start`). | test moteur `testLayersOfATrimmedPad` : 4 échecs | oui |
| C18-rythme-117 | « Écouter seule » boucle une partie où la piste a des notes, celle que le morceau joue d'abord. | `C18t62AloneTest` | oui |
| C18-rythme-171 | Glisser vers le haut ou le bas depuis l'onde défile la page ; pincer et glisser de côté restent à l'onde. | `C18t62WaveSwipeTest` | oui |
| C18-rythme-344 | Neuf modèles : « Déclin » et « Couleur » éteints, une phrase dit pourquoi, pas d'« Automatiser ». | `C18t62PlaitsSilentKnobsTest` | oui |
| C18-rythme-437 | Un fichier sans aucune entrée lisible est annoncé comme n'étant pas une archive. | `C18t62NotAZipTest` | oui |
| C18-rythme-446 | Une 303 au son tout prêt garde son niveau à la réouverture. | `C18t62AcidPresetTest` | oui |

À savoir :
- 338 : la preuve est le test moteur (`engine/host-tests/c18t_62_tests.inc`). `C18t62TrimmedPadLayersTest`, côté appli, est vert avant comme après : il garde seulement ce que l'appli envoie au moteur.
- Le commit « rouge » poussé ne compilait pas côté appli (un argument oublié dans un test). Les rouges ont été vus juste après, sur ce test corrigé et avant toute correction ; la version corrigée est dans le commit « vert ».

## Tests joués

| Quoi | Résultat |
|---|---|
| `*C18t62*` (appli et modèle) | 30 tests, 0 rouge |
| Anciens tests des fichiers touchés (appli) | 0 rouge |
| `:project-model:test` en entier | 1 rouge hérité ; un second, à moi (guillemets es et it), réparé, puis `I18nCatalogTest` et `KoreanRegisterTest` rejoués |
| `./scripts/host-tests.sh` | vert |
| `scripts/bench/garde-transverse.sh` | 48 classes, 754 tests, 1 rouge hérité, plus sa partie « langues » (clés orphelines héritées) |
| `scripts/bench/selftest.sh` | vert : 391 verts, 0 rouge, 168 sautés (connus) |
| Panneau Plaits regardé en entier (texte à 100 % et 200 %) | lisible, rien de coupé par ce lot |

## Ce qui n'est pas vert

1. `Tour8KeyboardBigFontTest#phone360At200` : hérité (réparé par C18T-10).
2. `I18nCatalogTest#noTranslationIsLeftUnused` : 7 clés orphelines de `home.json`, héritées. Aucune clé orpheline de ce lot.

## Non pris

- 344, gros boutons et pages MIDI (`KnobPages.kt:110-113`) : ils offrent encore « Déclin » et « Couleur » à ces modèles ; fichier hors de la liste.

## Vu en route, non réparé

- `RhythmViewModel.kt:10810-10817` : passer directement d'une écoute seule à une autre ne repasse pas par le choix de la partie (C18-rythme-126, lot C18T-84).
- « Bulle » dont on a changé un autre bouton que l'accordage, sur une 303 sans note, revient encore de 0,7 à 0,48.
- Onde : un second doigt posé pendant que la page défile donne le geste à l'onde.

Non vérifié : la CI ; le son et les gestes sur un téléphone ; un `.zip` vide sur Android.

corrige: C18-rythme-338 | gravité: moyen
corrige: C18-rythme-117 | gravité: moyen
corrige: C18-rythme-171 | gravité: moyen
corrige: C18-rythme-344 | gravité: moyen
corrige: C18-rythme-437 | gravité: mineur
corrige: C18-rythme-446 | gravité: mineur
tests: *C18t62AloneTest, *C18t62WaveSwipeTest, *C18t62NotAZipTest, *C18t62TrimmedPadLayersTest, *C18t62PlaitsSilentKnobsTest, *PadLayersTest, *AloneListenVmTest, *Tour10Place2Test, *ZipPackTest
chemin: Rythme, couches d'un pad rogné | test: C18t62TrimmedPadLayersTest#theEngineGetsWhatItsRuleReads
chemin: Mélodie, « Écouter seule » | test: C18t62AloneTest#aMelodyOfASongHeardAloneLoopsThePartWhereItPlays
chemin: Rythme, onde du pad | test: C18t62WaveSwipeTest#aSwipeStartingOnTheWaveScrollsThePage
chemin: Instrument, panneau Plaits | test: C18t62PlaitsSilentKnobsTest#aWordSaysWhyTheyAreOff
chemin: Rythme, importer un pack | test: C18t62NotAZipTest#aFileThatIsNoZipIsSaidSo
fichiers: app/src/main/java/com/pocketstudio/app/instruments/PlaitsPanel.kt, app/src/main/java/com/pocketstudio/app/rhythm/AloneListen.kt, app/src/main/java/com/pocketstudio/app/rhythm/Waveform.kt, app/src/main/java/com/pocketstudio/app/rhythm/ZipPack.kt, app/src/test/java/com/pocketstudio/app/instruments/C18t62PlaitsSilentKnobsTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t62AloneTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t62NotAZipTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t62TrimmedPadLayersTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t62WaveSwipeTest.kt, docs/decisions/c18t-62.md, engine/host-tests/c18t_62_tests.inc, engine/host-tests/studio_tests.inc, engine/src/main/cpp/core/Sampler.cpp, project-model/src/main/kotlin/com/pocketstudio/model/ProjectJson.kt, project-model/src/main/resources/i18n/ar/c18t_62.json, project-model/src/main/resources/i18n/de/c18t_62.json, project-model/src/main/resources/i18n/en/c18t_62.json, project-model/src/main/resources/i18n/es/c18t_62.json, project-model/src/main/resources/i18n/hi/c18t_62.json, project-model/src/main/resources/i18n/id/c18t_62.json, project-model/src/main/resources/i18n/it/c18t_62.json, project-model/src/main/resources/i18n/ja/c18t_62.json, project-model/src/main/resources/i18n/ko/c18t_62.json, project-model/src/main/resources/i18n/nl/c18t_62.json, project-model/src/main/resources/i18n/pl/c18t_62.json, project-model/src/main/resources/i18n/pt-BR/c18t_62.json, project-model/src/main/resources/i18n/tr/c18t_62.json, project-model/src/main/resources/i18n/zh-CN/c18t_62.json, project-model/src/test/kotlin/com/pocketstudio/model/C18t62AcidPresetTest.kt, docs/audits/ultra/c18t-62-rapport.md, docs/audits/ultra/c18t-62-relecture.md
mesure avant: couches d'un pad rogné de 50 à 75 %, échantillons entendus (48 kHz) pour un son du pad de 4800, une couche de 2400 et une de 9600 : 1200, 600 et 2400 avant le lot (les couches étaient rognées aussi) ; 1200, 2400 et 9600 après. Pad non rogné : 4800, 2400 et 9600 avant comme après. Même résultat à l'envers.

Mesure faite le 2026-12-24 par PRÉPA-50, donc après la correction, en compilant le moteur de la tête avec `Sampler.cpp` d'avant le lot (parent de 73240790d1), puis avec celui du lot ; même sonde des deux côtés, sur le modèle de `testLayersOfATrimmedPad`.
