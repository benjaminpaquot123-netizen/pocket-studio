# C18T-88 : découpe, sons posés quelque part, mesures à 3 et 5 temps (rapport)

Base : d7ac95fd1da5ef9ce12192173cde486455dc626e. Branche : `eq/c18t-88`. Fusionnés ensuite : 87 (98b844fcc) puis 56 (46f94bc2e), puis 74 (ee0225137a, demandé par le chef). Code testé : 27529bd77d526a41f7352274c2ffced512130c11 (dernier commit de code du lot : ed5bbc6877). Tout est « tenté » (pas encore constaté par un testeur neuf). Choix : `docs/decisions/c18t-88.md`.

tests: *C18t88PadsTest *C18t88OndeTest *C18t88EcrireTest *C18t88ValseTest *C18t88PasTest *C18t88TropLongTest *C18t88AcidMesureTest *C18t88LongueVoixTest *C18t88FichierChoisiTest *C18t88PasMontreTest *C18t43NoticeTest
fichiers: app/src/main/java/com/pocketstudio/app/acid/AcidScreen.kt app/src/main/java/com/pocketstudio/app/rhythm/RhythmScreen.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmAcid.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmAcidPages.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmHarmony.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmKeepInLibrary.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmLivePads.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmPadSamples.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmPlaceOnLivePad.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmSampleJob.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmSampled.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmSlicer.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmTrackMaker.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmTranscribe.kt app/src/main/java/com/pocketstudio/app/rhythm/Slicer.kt app/src/main/java/com/pocketstudio/app/rhythm/Waveform.kt app/src/main/java/com/pocketstudio/app/synth/TrackAdd.kt app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt project-model/src/main/kotlin/com/pocketstudio/model/Acid.kt project-model/src/main/kotlin/com/pocketstudio/model/LivePads.kt project-model/src/main/kotlin/com/pocketstudio/model/Notes.kt project-model/src/main/kotlin/com/pocketstudio/model/Transcription.kt project-model/src/main/kotlin/com/pocketstudio/model/WizardAcid.kt project-model/src/main/resources/i18n/ar/c18t_88.json project-model/src/main/resources/i18n/de/c18t_88.json project-model/src/main/resources/i18n/en/c18t_88.json project-model/src/main/resources/i18n/es/c18t_88.json project-model/src/main/resources/i18n/hi/c18t_88.json project-model/src/main/resources/i18n/id/c18t_88.json project-model/src/main/resources/i18n/it/c18t_88.json project-model/src/main/resources/i18n/ja/c18t_88.json project-model/src/main/resources/i18n/ko/c18t_88.json project-model/src/main/resources/i18n/nl/c18t_88.json project-model/src/main/resources/i18n/pl/c18t_88.json project-model/src/main/resources/i18n/pt-BR/c18t_88.json project-model/src/main/resources/i18n/tr/c18t_88.json project-model/src/main/resources/i18n/zh-CN/c18t_88.json app/src/test/java/com/pocketstudio/app/acid/C18t88AcidMesureTest.kt app/src/test/java/com/pocketstudio/app/audit3/C18t88FichierChoisiTest.kt app/src/test/java/com/pocketstudio/app/audit3/C18t88PasMontreTest.kt app/src/test/java/com/pocketstudio/app/remix/C18t88LongueVoixTest.kt app/src/test/java/com/pocketstudio/app/rhythm/C18t88EcrireTest.kt app/src/test/java/com/pocketstudio/app/rhythm/C18t88OndeTest.kt app/src/test/java/com/pocketstudio/app/rhythm/C18t88PadsTest.kt app/src/test/java/com/pocketstudio/app/rhythm/C18t88PasTest.kt app/src/test/java/com/pocketstudio/app/rhythm/C18t88TropLongTest.kt app/src/test/java/com/pocketstudio/app/rhythm/C18t88ValseTest.kt app/src/test/java/com/pocketstudio/app/ui/C18t43NoticeTest.kt project-model/src/test/kotlin/com/pocketstudio/model/C18t88MesureCacheeTest.kt project-model/src/test/kotlin/com/pocketstudio/model/C18t88ModelAcideTest.kt project-model/src/test/kotlin/com/pocketstudio/model/C18t88ModelLongueurTest.kt

## Défauts

corrige: C18-rythme-1 | gravité: moyen
corrige: C18-rythme-12 | gravité: moyen
corrige: S14 | gravité: moyen
corrige: C18-rythme-61 | gravité: moyen
corrige: C18-rythme-66 | gravité: moyen
corrige: C18-rythme-175 | gravité: moyen
corrige: C18-rythme-186 | gravité: moyen
corrige: AIL-15 | gravité: moyen
corrige: C18-rythme-240 | gravité: moyen
corrige: C18-rythme-350 | gravité: moyen
corrige: C18-rythme-406 | gravité: moyen
corrige: C18-rythme-38 | gravité: moyen
corrige: C18-rythme-461 | gravité: moyen

Chaque phrase d'acceptation et son test :

- C18-rythme-1 : « « Grille » choisie pendant la recherche des attaques : « Sur les pads » se touche. » (C18t88PadsTest#theGridChosenWhileTheAttacksAreLookedForCanBeApplied). La recherche est arrêtée.
- C18-rythme-12 : « Onde zoomée : la coupe se pose là où est le doigt ; seule une coupe sous le doigt s'enlève. » (C18t88OndeTest#zoomedInATouchBesideACutKeepsIt). 1,5 % de la largeur visible ; sans zoom, rien ne change.
- S14 : « Je bouge la sensibilité : les coupes que j'ai posées à la main restent. » (C18t88PadsTest#aCutPlacedByHandStaysWhenTheSensitivityMoves). Aussi #theCutsPlacedByHandStayOnTheLastPadToo : sur les derniers pads, seules les attaques trouvées cèdent la place, les plus faibles d'abord (Slicer.attacksBeside, deux recherches dans le cas testé par #theAttacksAreNotSearchedOverAndOver).
- C18-rythme-61 : « « Écrire une mélodie pour moi » annonce le nombre de mesures qu'elle écrit vraiment (8 en 4/4). » (C18t88EcrireTest#theMelodyWrittenForMeHasTheBarsItSays). Les deux textes disent 8 ; la mélodie fait 8 mesures dans toutes les mesures du morceau.
- C18-rythme-66 : « Un pad calé au tempo gardé dans la bibliothèque y garde son vrai tempo, pas celui du morceau. » (C18t88PadsTest#aFittedPadKeptInTheLibraryKeepsItsOwnTempo).
- C18-rythme-175 : « « 1 mesure » de la 303 est une mesure du morceau, en 3/4 et 5/4 aussi, et le choix allumé est le bon. » (C18t88AcidMesureTest#oneBarIsLitInThreeFour). Aussi C18t88ValseTest#theLinesOneBarIsABarOfThreeFour. Les pages et « Copier » suivent ; « 8 » n'est pas proposé en 5/4 (160 pas, la ligne en tient 128).
- C18-rythme-186 : « En 3/4, ce que je chantonne sur une mesure boucle sur 3 temps. » Preuve : C18t88ModelLongueurTest#aHummedBarOfThreeFourIsOneBar (modèle) ; aucun test de l'appli ne chantonne en 3/4.
- AIL-15 : « Une longue voix changée en notes les garde toutes, ou l'appli me dit ce qu'elle coupe. » (C18t88LongueVoixTest#aLongVoiceTurnedIntoNotesIsSaidCut). L'appli dit à quelle mesure la boucle est pleine (limite voulue, DECISIONS.md:516), et dit aussi un fichier lu seulement au début.
- C18-rythme-240 : « Le pas réglé sous la grille est toujours un pas de la ligne à l'écran (après changement de partie, ↶/↷ ou version ramenée). » (C18t88PasTest#the303StepIsOnTheLineShownAfterAnotherPart). Hors de la ligne, il revient au pas 1. Pendant la lecture aussi : C18t88PasMontreTest#theCardShowsAStepOfTheLineWhenThePartChangesWhileTheSongPlays.
- C18-rythme-350 : « Générer une ligne dans une partie laisse les lignes des autres parties sonner exactement comme avant. » Preuves : C18t88ModelAcideTest#generateInOnePartLeavesTheLineOfTheOthers et C18t88MesureCacheeTest#theBarPutAsideComesBackAtItsOwnPitch (modèle). Si aucune base ne peut écrire toutes les notes à garder, la base ne bouge pas. Pendant que la chanson joue une autre partie, sa ligne est renvoyée au moteur avec la nouvelle base : C18t88PasTest#thePartHeardKeepsItsNotesWhenAnotherIsGenerated. Dans la grille Live aussi, « Annuler » et « Rétablir » compris, pour la cellule qui joue et pour celle qui attend sa ligne de lancement (autres tests de C18t88PasTest) ; une partie choisie par-dessus une cellule en attente garde sa propre ligne : #aPartChosenOverAWaitingCellKeepsItsOwnLine.
- C18-rythme-406 : « Un fichier trop long posé sur un pad, au Live ou au clavier : l'appli dit que seul le début est gardé, comme sur une piste audio. » (C18t88TropLongTest#aLongFileOnAPadIsSaidCut). Aussi #aLongFileOnALivePadIsSaidCut et #aLongFileOnTheKeyboardIsSaidCut.
- C18-rythme-38 : « Dans un morceau en 3/4, je pose une suite d'accords : chaque accord commence une mesure et la boucle tient des mesures entières. » (C18t88EcrireTest#chordsInAWaltzFallOnItsBars). Aussi #theBassLineOfAWaltzLastsWholeBars.
- C18-rythme-461 : « Un fichier choisi pour le pad 6 va sur le pad 6, même si Android a fermé l'appli pendant que je choisissais. » (C18t88FichierChoisiTest#aFileChosenForAPadGoesToItAfterAndroidClosedTheApp).

## En partie

- C18-rythme-178 : « En 3/4, une boucle d'une mesure posée sur un pad live tourne sur 3 temps, et sur 5 temps en 5/4. » Fait pour un son importé, enregistré ou pris d'un pad de rythme (C18t88PadsTest#aBarOfThreeFourLoopsOnThreeBeats). Restent les appels d'une autre équipe ; `LivePads.beatsFor` prend un troisième paramètre, `beatsPerBar` (4 par défaut). Lignes voulues :
  - `RvmStemBoard.kt:162` : `LivePads.beatsFor(seconds, bpm)` devient `LivePads.beatsFor(seconds, bpm, p.beatsPerBar)`
  - `RvmStemBoard.kt:163` : `LivePads.beatsFor(seconds, p.tempoBpm)` devient `LivePads.beatsFor(seconds, p.tempoBpm, p.beatsPerBar)`
  - `StemBoardRouter.kt:625` : `LivePads.beatsFor(seconds, tempo)` devient `LivePads.beatsFor(seconds, tempo, host.project().beatsPerBar)`
  - Attention avant de poser ces lignes : depuis la fusion de 74, « → Live » (`RvmStemToLive.kt:42`) passe aussi par `RvmStemBoard.kt:162-163`, et il coupe toujours des mesures de 4 temps (`barFrames`, `Remix.kt:78`). En 3/4, ces lignes donneraient alors 3 temps de boucle pour 4 temps de son. Il faut dans le même lot que « → Live » coupe des mesures du morceau, ou qu'il donne lui-même sa longueur en temps.

## Non pris

- C18-rythme-60, C18-rythme-67, C18-rythme-424 et S22 : non pris (détail, consigne du 24/12).

## Lignes voulues dans des fichiers interdits au lot

- `i18n/<langue>/synth.json` (14 langues) : retirer les deux clés que plus rien ne montre, « Mélodie écrite : 4 mesures dans la tonalité du morceau, dans la partie %s. « Annuler » la retire. » et « Une piste Mélodie avec 4 mesures déjà écrites dans la tonalité du morceau. « Annuler » la retire. ». I18nCatalogTest#noTranslationIsLeftUnused, déjà rouge avant le lot, en compte 5 après la fusion de 74 (8 avant), dont ces deux.
- À savoir, sans ligne demandée : l'assistant de création compte encore la 303 en mesures de 16 pas (`SoundLibraryViewModel.kt:950` et `:1094`, `WizardScreen.kt:888`, et `WizardAcid.withBars`). Juste en 4/4 ; je n'ai pas vérifié si l'assistant peut faire un morceau dans une autre mesure.

## Chemins

chemin: Rythme, découpe, « Grille » pendant la recherche des attaques | test: C18t88PadsTest#theGridChosenWhileTheAttacksAreLookedForCanBeApplied
chemin: Rythme, découpe, onde zoomée | test: C18t88OndeTest#zoomedInATouchBesideACutKeepsIt
chemin: Rythme, découpe, coupe à la main puis sensibilité | test: C18t88PadsTest#aCutPlacedByHandStaysWhenTheSensitivityMoves
chemin: Clavier, « Écrire une mélodie pour moi » | test: C18t88EcrireTest#theMelodyWrittenForMeHasTheBarsItSays
chemin: Feuille du pad, pad calé gardé dans la bibliothèque | test: C18t88PadsTest#aFittedPadKeptInTheLibraryKeepsItsOwnTempo
chemin: 303, « Longueur » et « Mesure » en 3/4 et 5/4 | test: C18t88AcidMesureTest#oneBarIsLitInThreeFour
chemin: Clavier, « Audio vers notes », longue voix | test: C18t88LongueVoixTest#aLongVoiceTurnedIntoNotesIsSaidCut
chemin: 303, pas réglé après un changement de partie ou « Annuler » | test: C18t88PasTest#the303StepIsOnTheLineShownAfterAnotherPart
chemin: 303, partie changée pendant que la chanson joue | test: C18t88PasMontreTest#theCardShowsAStepOfTheLineWhenThePartChangesWhileTheSongPlays
chemin: 303, « Générer » pendant qu'une autre partie joue | test: C18t88PasTest#thePartHeardKeepsItsNotesWhenAnotherIsGenerated
chemin: Pad, pad live et clavier, fichier de plus de 2 minutes | test: C18t88TropLongTest#aLongFileOnAPadIsSaidCut
chemin: Clavier, suite d'accords et basse en 3/4 | test: C18t88EcrireTest#chordsInAWaltzFallOnItsBars
chemin: Feuille du pad, « Importer un son », appli fermée par Android | test: C18t88FichierChoisiTest#aFileChosenForAPadGoesToItAfterAndroidClosedTheApp
chemin: Pad live, son importé en 3/4 | test: C18t88PadsTest#aBarOfThreeFourLoopsOnThreeBeats

## Tests anciens changés

- C18t43NoticeTest, lignes 59 et 63 : « Mélodie écrite : 4 mesures… » devient « 8 mesures… », remplacé par « « Écrire une mélodie pour moi » annonce le nombre de mesures qu'elle écrit vraiment (8 en 4/4). »

## Tests joués

- Avant les corrections : 32 tests `C18t88*` de l'appli, 22 rouges ; 5 du modèle, 3 rouges. Les autres sont des témoins.
- Après :
  - `:project-model:test` entier : 2443 tests, 1 sauté, 1 rouge, `I18nCatalogTest#noTranslationIsLeftUnused` (hérité ; avant la fusion de 74 ; 2 des 8 clés viennent de ce lot, voir plus haut).
  - 216 tests de l'appli sur ces fichiers : 7 rouges. Quatre sont ceux de `C18tN4ImportTempoTest`, donnés comme hérités par la fiche. Trois étaient à moi (`C18t88LongueVoixTest`, rouge seulement à côté de `C18t35NotesImporteesTest`, même remplaçant de test) : réparés dans bca862afc, les deux classes rejouées ensemble, 5 tests verts.
  - `scripts/bench/garde-transverse.sh` : 48 classes, 757 tests, verts ; seule sa partie « langues » est rouge, pour le même `I18nCatalogTest#noTranslationIsLeftUnused`.
  - Après la première relecture (sur 3b226f5961) : trois tests de plus, rouges avant (18f84cf624), verts après (25dedc8915) ; 76 tests `C18t88*`, `*Slicer*` et de la 303 verts ensemble. Le test de « Générer » a reçu dans le commit vert un arrêt de la lecture à sa fin ; sans la correction il est toujours rouge.
  - Après les relectures suivantes, trois paires rouge puis vert, chacune vue rouge avant sa correction : f9122cc19b et 054d8652b5 (3 tests), d7ca551be2 et b90d74a228 (4 tests), puis 192e629287 et ed5bbc6877 (1 test). Sur ed5bbc6877 : 94 tests verts en 26 classes (`C18t88*`, `*Slicer*`, 303, grille et lancements du Live). Après la fusion de 74 (27529bd77d) : 129 tests verts en 32 classes.
  - `scripts/bench/garde-transverse.sh` rejoué entier sur 27529bd77d, après la fusion de 74 : 48 classes, 757 tests, verts ; seule la partie « langues » est rouge, `I18nCatalogTest#noTranslationIsLeftUnused` (5 clés, dont les 2 de ce lot).
  - `scripts/bench/selftest.sh` : joué sur le commit de ce rapport ; son résultat est dans la relecture.

## Limites

- Les commits « vert » ont été faits d'un coup, à partir d'une photo de l'arbre par point : les tests ont été joués sur l'arbre final, pas à chaque commit. Le commit « vert » du point 178 (b8a177aad6) remettait par erreur « 4 mesures » dans `TrackAdd.kt` et `C18t43NoticeTest.kt` ; 1c3e091ce les remet à 8. Entre les deux, C18-rythme-61 n'est qu'à moitié corrigé.
- La 303 dans une mesure de 6 ou 7 temps suit la même règle (24 et 28 pas par page), sans test à elle.
- Un fichier entier de 119,5 à 120 secondes est dit « plus de 2 minutes » : même marge que sur une piste audio.
- L'import d'un pack de sons (`RvmPackImport.kt:75`) ne dit pas qu'un fichier est coupé : hors de la phrase de C18-rythme-406, non touché.
- Écrans regardés en entier : 303 en 3/4, 4/4 et 5/4. La découpe n'a pas changé d'aspect.
- Tests de la 303 en direct : ils comparent les commandes envoyées au moteur, souvent le premier pas seulement ; ni la longueur en attente ni les courbes ne sont vérifiées, et rien n'a été écouté.
- Dans un son de plus de 25 secondes, deux attaques très proches d'une même coupe à la main peuvent compter pour elle : une coupe trouvée de moins, jamais une coupe à la main. Une coupe posée pendant la recherche des attaques fait céder les dernières attaques, pas les plus faibles.
- Fenêtre d'environ 30 ms entre le lancement d'une cellule 303 par le moteur et le moment où l'appli le voit : une base qui change à cet instant peut renvoyer l'ancienne ligne.
- Une même annulation qui retire la partie jouée et change la base : ses dernières notes continuent, transposées.

## Défauts voisins vus en relecture, déjà là, dans des fichiers interdits au lot

- `RvmLiveCells.kt:288`, `restageCell` : une cellule attend, on choisit une autre partie, puis on modifie la cellule avant la mesure ; la partie choisie démarre avec le contenu de la cellule. Ligne voulue, au début de la fonction : `if (somethingWaits()) return`
- `RvmAutomationPush.kt:15` : « Annuler » pendant qu'une cellule d'une partie non affichée attend efface ses courbes en attente. Lu dans le code, pas rejoué.
- `RvmHistoryPlayback.kt:78` : « Annuler » retire la partie choisie par-dessus une cellule en attente ; la case reste affichée « en attente ». Lu dans le code, pas rejoué.

## Paquet 53 (écrit après coup par la discussion du paquet, 2026-12-29)
La ligne « fichiers: » nomme maintenant aussi les tests du lot, qu'elle taisait, et la ligne « tests: » `C18t43NoticeTest`. Les trois classes de `project-model` se jouent avec `:project-model:test` entier. Aucun code changé.
