# Lot RENAME-R : « Quand je renomme un projet en mode Simple, il garde son nouveau nom »

## Le rouge des CI
- CI 1084 (paquet 12, partie 6/6) : `Tour3RenameIdleTest`, ligne 112, `waitUntil(20 s) { « Mes projets » en haut }` dépassé.
  « launched in 41 ms ».
- CI 1080 (paquet 10, partie 4/6) : même ligne, mais dans l'autre classe de la même base, `Tour3StudioRenameIdleTest`
  (« launched in 23 ms »). Les classes d'avant n'étaient pas les mêmes (BenchTutoAnchorTicksTest > HumanTesterSaysWhatItSkipsTest
  > Tour3RenameIdleTest, qui venait de passer). Ce n'est donc pas un reste laissé par une classe d'avant.

## La cause
`ProjectGate` (app, `projects/ProjectGate.kt`) lit le projet hors du fil principal (`Dispatchers.IO`), et affiche
« Ouverture du projet… » tant que la lecture n'est pas finie. Compose ne voit pas ce travail : `waitForIdle()` peut donc
rendre la main pendant qu'« Ouverture du projet… » est encore à l'écran. Le test ne regardait qu'une seule fois si
l'accueil (« Plus tard ») était là. Si ce n'était pas encore le cas, il attendait « Mes projets » pendant 20 s. Mais
l'accueil arrive juste après et recouvre le studio, qui n'est alors plus visible pour le test : rouge à tous les coups
dans ce cas. En CI, où la machine est chaude et le lancement prend 23 à 41 ms, la lecture finit parfois après ce coup d'œil.

L'appli n'est pas en cause : sur un téléphone, une personne touche « Plus tard » quand l'accueil apparaît.

## Preuve du rouge (commit « rouge: rename idle »)
Nouvelle classe `Tour3SlowOpeningRenameIdleTest`. Avant de lancer l'appli, elle crée une sauvegarde encore en cours
d'écriture (`ClosingSaves.launch { delay(6 s) }`), comme sur un téléphone. L'ouverture du projet l'attend, donc
l'accueil arrive forcément après le premier coup d'œil du test.

Commande : `scripts/bench/gradle-file.sh :app:testDebugUnitTest --tests 'com.pocketstudio.app.human.Tour3SlowOpeningRenameIdleTest'`.
Résultat : rouge à la même ligne que les CI :
`AssertionError: no « Mes projets » on top: introPlaying=false guideSeen=false … tags=[welcome_page, welcome, …, welcome_later, …]`
(« launched in 2205 ms, opening shown=true »).

## Correction (commit « vert: rename idle », ffa43a25)
Dans le test seulement : `pastTheStart()` regarde l'écran en boucle pendant 20 s au plus. Chaque fois que l'accueil
est là (et que l'intro ne joue plus), il touche « Plus tard », puis il attend « Mes projets ». Le délai reste de
20 s. Le renommage est vérifié comme avant (nouveau nom saisi, OK, puis « Révisions lofi » visible dans la liste).
Le code de l'appli n'a pas été touché : ni AppRoot.kt ni RhythmViewModel.kt.

## Vérifications
- 5 fois de suite, BenchTutoAmeneeKitOffer > HumanRemixJourney > HumanTesterLayoutScanTruth > Tour3RenameIdle > Tour3SlowOpeningRenameIdle > Tour3StudioRenameIdle : 5/5 vert.
- 5 fois de suite, Tour3RenameIdleTest seul : 5/5 vert.
- `shards.py selftest` et `policy` : OK.
- Garde transverse : 9 classes, 482 tests, vert. Le script n'est pas encore dans cette base ; il a été pris sur eq/paquet-coeur2 et lancé sans être commité.
- Relecture neuve (sous-agent) : rien de grave. Point mineur : la nouvelle classe dure environ 10 s et n'a pas de ligne dans `scripts/ci/test-durations.tsv`, qui est hors de la liste de fichiers du lot (à ajouter par le chef si utile).
