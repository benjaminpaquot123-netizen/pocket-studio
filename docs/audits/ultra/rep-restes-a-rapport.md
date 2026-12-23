# REP-RESTES-A (rapport)

Base : `eq/paquet-46` (4e97f0f67), avec l'intégration `ccr-80af1a1b-mn0wec` et les cinq branches demandées. Branche : `eq/rep-restes-a`. Aucun « corrigé » : six défauts « tentés », pas encore constatés par un testeur neuf ; un non pris.

- ECOUTE-COPIE : tenté. Rouge ab98745e0, vert cf17c645d.
- T12-20-SUITE : tenté. Rouge 089edd975, vert 8af3ce7ef.
- GUIDE-EFFET : tenté. Rouge 491a718f0, vert 33d4694bb.
- L-R2-SUITE : tenté. Rouge ea8282dc3, vert d94d84991.
- WIZARD-INSTABLE : non pris, le lot REP-BANC-INSTABLES l'a.
- JA-PACKS : tenté. Rouge 22900093d, vert 53c41a3c6.
- HI-SNARE : tenté. Rouge 22900093d, vert 53c41a3c6.

mesure avant: chanson à 120, projet à 90, départ au pas 64 : place demandée 512 000 trames au lieu de 384 000, soit 2,67 s trop loin ; projet Remix enregistré pour le banc : aucune ligne de chanson
mesure après: 384 000 trames ; le même projet enregistré puis rejoué : chanson entendue à -17,0 dB dans `ps_render` comme dans `ps_live`, jusqu'à sa dernière mesure, silence ensuite

tests: RepRestesASongStemsTest RepRestesASendsTest RepRestesAGuidePartTest GuideNavTest
tests modèle: RepRestesATextsTest RemixVoiceTest
tests moteur: remixson_copy_lands_at_the_place_started_from
fichiers: project-model/src/main/kotlin/com/pocketstudio/model/Remix.kt project-model/src/test/kotlin/com/pocketstudio/model/RemixVoiceTest.kt project-model/src/test/kotlin/com/pocketstudio/model/i18n/RepRestesATextsTest.kt project-model/src/main/resources/i18n/hi/rep_assistant.json project-model/src/main/resources/i18n/ja/home.json project-model/src/main/resources/i18n/ja/rep_assistant.json project-model/src/main/resources/i18n/ja/tools.json engine/host-tests/remixson_tests.inc engine/bench/ps_render.cpp engine/bench/ps_live.cpp app/src/test/java/com/pocketstudio/app/bench/RecordingSink.kt app/src/test/java/com/pocketstudio/app/bench/RepRestesASongStemsTest.kt app/src/main/java/com/pocketstudio/app/guide/GuideNav.kt app/src/main/java/com/pocketstudio/app/guide/TrackSheet.kt app/src/main/java/com/pocketstudio/app/session/SessionScreen.kt app/src/test/java/com/pocketstudio/app/guide/GuideNavTest.kt app/src/test/java/com/pocketstudio/app/guide/RepRestesASendsTest.kt app/src/test/java/com/pocketstudio/app/nav/RepRestesAGuidePartTest.kt docs/decisions/rep-restes-a.md docs/audits/ultra/rep-restes-a-rapport.md docs/audits/ultra/rep-restes-a-relecture.md

## Chemins

chemin: Mon morceau, « touche une partie », tout replié | test: RepRestesAGuidePartTest#withEveryPartFoldedTheFirstLineIsLit
chemin: Mon morceau, « touche une partie », appli complète | test: RepRestesAGuidePartTest#inTheFullAppToo
chemin: Mon morceau, une partie seule tout en bas | test: RepRestesAGuidePartTest#aPartAloneFarBelowIsNotTheOneLit
chemin: Guide, fiche de la piste, « Quel effet et combien » | test: RepRestesASendsTest#aTrackWithASendIsNotSaidUntouched
chemin: Remix, projet enregistré pour le banc | test: RepRestesASongStemsTest#aRemixProjectIsRecordedWithItsSongAndItsCopyAtTheProjectsTempo

Les textes japonais et hindi, et le départ de la chanson, sont prouvés hors de `app/src/test` : `RepRestesATextsTest`, `RemixVoiceTest` et le test moteur ci-dessus.
Le rejeu du projet enregistré par les deux outils ne tourne qu'avec `-Pbench.render=<ps_render>` ; sans cette option, le test vérifie les lignes écrites, pas le son.

## Ce qui reste, hors des fichiers de la fiche

- ECOUTE-COPIE : le calage au tempo refusé (mémoire, tempo trop loin) et un tempo changé pendant qu'une ancienne copie joue n'ont pas été rejoués.
- HI-SNARE, autres « स्नेयर » alors que le pad dit « Snare » : `hi/f60b.json:2`, `hi/model.json` (44 lignes, à partir de la 66), `hi/tuto.json:30` et 168, `hi/tuto_autres.json:228`, `hi/tuto_bass.json:18`, 228 et 530, `hi/tuto_house.json:634`, `hi/tuto_techno.json:190` et 317, `hi/ultra3z5.json:23`. (`hi/mots_simples.json:4` et 5 sont voulus : le Mode simple.)
- JA-PACKS : `ja/home.json:222` garde l'ancienne phrase ; sa clé est orpheline, l'entrée du paquet la purge.
- Les styles dont la première partie seule est à la 2e ligne (house, par exemple) gardent cette partie comme cible : `RepGuideScreenTest.kt:104` d'un lot précédent le demande.
- `BenchEngine` (`app/src/test/.../human`) ne donne pas ses propres pistes séparées à l'enregistreur : ses cases Remix sortent « absent du rendu ».
- Relecture, deux points mineurs laissés dans `RecordingSink.kt` : une copie étirée plusieurs fois de suite aurait une durée fausse (l'appli n'étire que l'original) ; deux enregistrements en direct depuis le même enregistreur ne redéclarent pas la chanson au second.

## Vérifications de fin

- Moteur (`scripts/host-tests.sh`) : aucun échec. Écoute en direct (`scripts/live-bench.sh`) : 37 lignes ok, aucune alerte.
- Tests ciblés de l'appli : 178, un rouge, `WizardPlainWordsTest#inTheModeSimpleTheKickStepExplainsTwoStepAndHidesTheLetters`, le défaut WIZARD-INSTABLE lui-même (non pris).
- Garde transverse : verte. `:project-model:test` entier : un rouge hérité, `I18nCatalogTest.noTranslationIsLeftUnused`, une clé orpheline d'un autre lot dans `home.json` (14 langues) : « À télécharger seulement si tu veux ; chaque pack se supprime d'un geste pour libérer la place. ». Purgée à l'essai par `scripts/i18n/purge-orphans.py` : `I18nCatalogTest` vert ; purge annulée, laissée à l'entrée du paquet.
- Self-test du banc : 391 verts, 0 rouge, 168 sautés.
- Balayage du tuto par le robot du banc (`scripts/bench/tuto-sweep.sh`), sur 8836ea5c4 : 0 grave ; 32 lignes de finition (8 `deja-fait-faux`, 5 `nom-cite-absent`, 19 `texte-coupe`), non comparées à la base. Aucun siège n'a rejoué le tuto (sièges suspendus) : pas de ligne « controle ».
- Intégration du moment (3d7ac8d15, paquets 42 et 44) fusionnée ensuite, sans conflit et sans toucher un fichier du lot. Rejoués après cette fusion : `:project-model:test` entier et 159 tests ciblés de l'appli (le son de `RepRestesASongStemsTest` compris) ; mêmes deux rouges, aucun autre. Pas rejoués après cette fusion : moteur (aucun fichier moteur changé), écoute en direct, garde transverse, self-test, balayage du tuto.
