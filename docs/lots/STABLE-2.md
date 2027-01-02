# Lot STABLE-2 (2026-12-03, eq/stable-2)

Méthode : chaque shard rejoué entier, dans l'ordre de la CI (`shards.py plan --shard k/6`, même liste que l'artefact
de la CI 910 pour le shard 5), en une seule JVM, deux fois : passage A `:app:testDebugUnitTest`, passage B comme
ci.yml (`:app:testDebugUnitTest :app:compareRoborazziDebug`). Annotations des 60 dernières CI rouges relues
(CI 513 à 911).

## Résultat des rejeux
- Shard 2 (RemixSongEverywhere, Coquille2Seat, ScenariosTest) : A vert, B vert (151 classes).
- Shard 3 (ScenariosVraisEcransTest, dernière classe) : A vert, B vert (144 classes).
- Shard 5 (ScenariosVraisEcransTabletteTest, dernière classe) : A vert, B vert (150 classes).

## Défauts
1 et 6. ScenariosVraisEcrans(Tablette)#theSongIsLeftWhilePlaying… « aucun autre projet visible » (même test ;
   rouge en CI 791, 793, 806 (téléphone, tablette), 898, 910 (tablette)). Pas reproduit en 2 rejeux du shard entier.
   CI 910 : le modèle tient les deux projets (loading=false, busy=false, file vide), l'écran n'en montre qu'un.
   Cause : non nommée. Diagnostic ajouté (79174dca, Scenarios.kt `traceProjets`) : l'état de vie de chaque activité
   (collectAsStateWithLifecycle s'arrête sous STARTED) et l'instance du modèle lue. Le prochain rouge dira si l'écran
   était arrêté ou lisait un autre modèle. AppRoot non touché (rien de prouvé).
2. Coquille2SeatTest p5 : dernier rouge CI 740 (« the list is not held ») ; avant 528 à 690 (« no project_… »).
   Corrigé par 9ee9a9ea (« projects list no longer held in Coquille2 », 2026-12-01 20:03, après la CI 740) ;
   aucun rouge depuis (170 CI). Vert dans le shard entier.
3. RemixSongEverywhereTest#fromAProject… : rouge CI 513 à 653 (« nothing tagged stem_song-everywhere_vocals »).
   Cause nommée et corrigée par c3d33480/8aa8fcb7 (« Remix song wait gives up on a stale first song list »,
   2026-12-01 10:36, après la CI 653) ; aucun rouge depuis. Vert dans le shard entier.
4 et 5. ScenariosTest#eachEffectType… et #anEffectWithNoRoom… : rouge CI 559 à 630 (« silence avec … : 0 s … échoué »).
   Cause nommée et corrigée par 928995cb/2c953e42 (« listening with no read says silence », 2026-11-30 07:51,
   après la CI 630) ; aucun rouge depuis. Vert dans le shard entier.
7. shards.py « 0 rouge(s) » alors que :project-model:test est rouge : corrigé (46c79ace rouge, 120389c5 vert : `check` lit
   `project-model/build/test-results/test` du shard 1 et le copie dans `--merge-into` ; test dans le selftest).
   Reste bloqué hors liste : `.github/workflows/ci.yml` doit téléverser `project-model/build/test-results/test/`
   dans l'artefact `tests-shard-1` (étape d'envoi des shards), sinon `check` ne voit toujours pas ces XML en CI.
8. Nightly RealProjectsTest « classMethod FAILED » (run 47004432254, job « Soak, small phone, real projects ») :
   cause nommée : `java.lang.AssertionError at MavenArtifactFetcher.java:130` ← `IOException` (HttpURLConnection) :
   Robolectric n'a pas pu télécharger son jar android-all. nightly.yml n'a ni cache ni préchargement
   (`scripts/ci/robolectric-jar.sh`) comme ci.yml. Bloqué hors liste : `.github/workflows/nightly.yml`.
   Non reproduit ici (jar en cache local).
