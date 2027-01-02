# Relecture neuve des preuves du paquet 57
relu : a467b15bd1bef9507d3598904fbc31443ecf22ff

## Ce qui est vérifié
- **Les commits** : les 19 verts ont un seul parent, celui écrit dans `rouge.txt`, et sont tous ancêtres de a467b15bd1. Chacun change au moins un fichier qui n'est ni un test ni un texte de `docs/`. Pour cinq d'entre eux (1c7e01db29, 229b144235, 231663c47e, 4b017d9ed0, e2bf79828a), c'est un script de banc, pas l'appli.
- **Les XML** : 19 fois sur 19, le test nommé échoue dans le rouge et passe, sans être sauté, dans `vert.xml`. Les 19 messages cités sont dans les XML. Aucun `vert.xml` ne contient d'échec. Les décomptes sont exacts, sauf les deux de la réserve 1.
- **Le fichier du test nommé** est le même au parent et au vert pour 18 preuves. Pour 69b9c5ab97, le vert assouplit l'autre test du fichier ; le test nommé n'a pas changé.
- **Le lien rouge ↔ vert** a été lu dans le code pour les 19 : le vert touche bien ce que le rouge reproche. Les trois cas signalés :
  - 69b9c5ab97 : « [] » est la liste des notes rendues, vide au parent ; le vert la remplit.
  - 2b66d746ce : vraie comparaison de texte, « ビット » au lieu de « ビット深度 » ; le vert corrige les fichiers japonais.
  - 1c7e01db29 : pas une panne d'environnement. Au parent, le rapport prend `pop.lead.csv` pour un style et cherche un `pop.lead.txt` qui n'existe pas ; le vert écarte ces fichiers et ajoute la mesure de la mélodie seule.
- **Rejoué par le relecteur** : les 5 preuves Python, dans des copies jetables hors du dépôt, au parent puis au vert. Les 5 tests nommés sont rouges au parent, et les 5 classes sont entièrement vertes au vert.
- **Les sorties brutes** : les 38 XML sont identiques, octet pour octet, aux sorties brutes. Pour les 14 preuves Kotlin, les sorties brutes portent le sha complet du parent et du vert, tous justes ; les journaux disent BUILD FAILED au parent (tests en échec) et BUILD SUCCESSFUL au vert.
- **Les dates** : toutes du 2027-01-02, de 04:35Z à 05:10Z, après les commits verts et avant a467b15bd1 (05:12:03Z).
- **Le contenu public** : rien hors de `docs/`, aucun lien symbolique, aucun fichier binaire ou audio. La recherche par motifs ne trouve ni courriel, ni secret, ni nom de vendeur ou de personne.
- **Le juge** : `red_seen`, dans sa version de a467b15bd1, accepte les 19 et rend chaque fois le bon test.

## Réserves
1. Mineur : deux décomptes mêlent lignes de XML et tests, car chaque sous-test en échec a sa ligne. 229b144235 dit « 10 tests, 3 rouge(s) » : la classe a 5 tests, dont 3 rouges, et le XML 10 lignes, dont 8 échecs. 231663c47e dit « 12 tests, 1 rouge(s) » : la classe a 11 tests, dont 1 rouge, et le XML 12 lignes, dont 2 échecs. Les rouges sont vrais.
2. Mineur : pour 1c7e01db29, le message cité (`FileNotFoundError`) est la sortie d'erreur du rapport ; l'assertion du test est « 1 != 0 », son code de retour. Le rouge classé (04:36:54Z) a été joué après le vert (04:35:28Z). Il prouve la lecture du rapport, pas que `ps_live` joue vraiment la mélodie seule.
3. Mineur : quatre preuves ne couvrent qu'une partie de leur vert.
   - 2b66d746ce : le japonais seulement, un sujet sur les 13 identifiants du titre.
   - 82e60366b7 : le texte de l'intro, pas le numéro sur une case de triolet (`RhythmScreen.kt`).
   - 8f4c700ffd : « Copier » retenu, pas le dessin de la note barrée (`PianoRoll.kt`).
   - 69b9c5ab97 : la note calculée, pas son affichage (`TutoPanel.kt`).
4. Mineur : le rouge de 9abe2d7f20 est une `AssertionError` sans message. Seule la ligne 37 (`assertFalse(done…)`) dit ce qui manque.
5. Mineur : 880eec6903 inverse aussi une attente dans `TutoValidationTest.kt`, un autre test que celui nommé, dans le sens de TUTOA-51.

## Non mesuré
- Les 14 preuves Kotlin n'ont pas été rejouées par le relecteur (pas de Gradle) : il a lu leurs XML, leurs journaux et le code.
- Les sorties brutes des 5 preuves Python n'écrivent pas le sha joué ; c'est le rejeu du relecteur qui fait foi.
- Trois des rejeux Python (231663c47e, 4b017d9ed0, e2bf79828a) ont demandé un dépôt git vide et une adresse `origin` factice dans la copie : sans eux, la classe est rouge partout.
- Deux rejeux rouges puis verts ne sont pas classés (1ca3fc6903, 53213d060b) ; la raison n'a pas été cherchée.
- Les secrets et les noms ont été cherchés par motifs seulement.
- `red_seen` a été appelé seul, pas le contrôle de chantier entier.

## Preuves
rouge constaté : 196bd70cfe4b050d86b150640e54c8c556c6c7b9 : rejoué sur f8d55a73f2568e54b3009254e55c744e69f7de1d : GuideAnalyzerTest#theNewProjectAutomaticDuckIsNotTheLearnersSidechain, « the automatic duck validated the sidechain step » (ligne 249)
rouge constaté : 1c7e01db29ccbffb205324141c0d2525edac2dbd : rejoué sur af214cf155cf8ccbb4a33fb6fb7378b153e338a9 : LiveBenchReport#test_the_melody_alone_has_its_level_against_the_mix, le rapport s'arrête en cherchant `pop.lead.txt` (code 1 au lieu de 0)
rouge constaté : 229b144235a9303d0c1fef6f3ffcdc6304fbcc0c : rejoué sur d92e77f454f1bec0265478e48ceeca9599eb402e : Bases#test_a_file_that_is_not_the_lot_s_to_write_is_refused, le portail nomme le fichier d'un autre lot au lieu du fichier interdit
rouge constaté : 231663c47e22eee16bb489d43b90e48c1de8e4ef : rejoué sur c9c89cf0093245d3344d9ab08e9692d22b9aae90 : RelancesTest#test_a_green_rerun_in_between_does_not_clear_an_older_red, « 'ROUGE a.One#t' not found in 'INSTABLE a.One#t… »
rouge constaté : 26fce4b8736abf134a495415ba669ff38384289c : rejoué sur fb89117b6f1bfa0e65e6e477e70a3fbf1adea2e8 : F06Am7VoicingTest#anAm7TurnedOverCounts, « C3 E3 G3 A3 at bar 3 » (ligne 46)
rouge constaté : 2b66d746ce89245c3e80e429843f1eb6e2bc10f5 : rejoué sur df4e34671185ac2c53f641646a9d0fd5bc2efeac : F61TextsTest#japaneseExportTermsAreRight, « ビット » au lieu de « ビット深度 » (ligne 47)
rouge constaté : 4b017d9ed0906b81039d5761f9c609b592222a38 : rejoué sur 3acc3220022e62f6efdeb81b8b9414ec04573d52 : RelancesTest#test_a_folder_downloaded_by_hand, « 'INSTABLE a.One#t' not found in 'ROUGE a.One#t… »
rouge constaté : 69b9c5ab970bc5d8afe52a5f520301a7b1c26108 : rejoué sur 03ed6ed55ad7e882d95357aa338e26f7a7f48c80 : L29Tuto2PlainWordsTest#theHouseShareStepExplainsMinusFourteen, « [] » : aucune note d'explication rendue (ligne 18)
rouge constaté : 7b41666bac7c64f5e2d33906c7308f88e6b38231 : rejoué sur cb8708ac6aa6524baacdac1249288b609bebaedc : L29Tuto1SwingWordsTest#swingSaysItsValueExactly, « 9: afrobeats fr … environ 20 % » (ligne 28)
rouge constaté : 7b864ae11864c4890f6cd22082352781f4ff6231 : rejoué sur a849b09b645c01c608d8c092411a4039612323c3 : L30TutoPartSaysWhatPlaysTest#detroitMixStepNamesTheTracksAsShown, « les cordes… la cloche » au lieu des noms de pistes affichés (ligne 30)
rouge constaté : 826144c60666dc5597fbfe9b85c6d062733a5fd5 : rejoué sur 52dd0476962f48ec4bfa91d66f591e16b2a9342f : L29TutoNotesCountTest#theNotesCountedAreTheNotesLeft, « 4 counts off » (ligne 56)
rouge constaté : 82e60366b7ff35a269f00a78a3eb1454d37ce76e : rejoué sur a4764f51043d52ec53bab81f02d11256e45f39cc : RepTuto3PartsSayWhatPlaysTest#theIntroHeardIsTheIntroSaid, retro_techno dit « la 909 seule » sans nommer la perc
rouge constaté : 880eec6903d4c40432801e67a543911e3933514b : rejoué sur 003cc92a3063eac814c3d2178a2e8b2bf1babdb6 : L29Tuto2TwoBarsTest#aStepNamingPasserADeuxMesuresOffersTheButtonAndWantsBothBars, « the answer holds 1 bar(s), the words say 2 » (ligne 45)
rouge constaté : 8f4c700ffdad017a8c3c810bbe302d1a602c8971 : rejoué sur 56ba83120da22f210e5c1afc9412c0066015fde9 : T11B1StrayNoteTest#aWrongNoteBesideThemIsNotOfferedAsAMotifToCopy, « Actual: Copy(role=bass) » (ligne 47)
rouge constaté : 92cf88c658d56e814e2c4e1b8e4975bd35ddd6a8 : rejoué sur 70ed951d2c5b8d84fdd09fe221ec5ae978d8e205 : F58HindiSimpleTest#hindiSimpleModeSaysTheseWordsInEverydayHindi, « 142 texts » (ligne 24)
rouge constaté : 9abe2d7f20c2baa0407ed9417680f33672ddd51f : rejoué sur 52099b89fe940997e7a3d8290a398bf66474d280 : P01CLongNoteLengthTest#aShortNoteOnTheLongTargetDoesNotTickTheStep, AssertionError sans message, `assertFalse(done…)` (ligne 37)
rouge constaté : aa965b751b17bc59f69a5e48ac550a5cb79c6b78 : rejoué sur 2f890f0e5d9d541116abb716c64737cfbcf52af2 : L29TutoGestureSaidTest#everyStepToDoNamesItsGesture, « 26: … no gesture » (ligne 32)
rouge constaté : d97e8feb61a28e283ae2a2fc59ee58bfb395a1d5 : rejoué sur e9f92b4b5177b210aa74acf45ed8d323d5b24454 : LotRestesSynthwaveCoupletTest#theCoupletPlaysNoTomTheRefrainKeepsItsRollThePontNone, « Couplet toms: [8] » (ligne 27)
rouge constaté : e2bf79828ade93cbd699cd23c12e08db5b2f5c19 : rejoué sur e3d0efee9e644856fc2eb1712cd5a6182834239a : RelancesTest#test_a_run_from_before_the_numbered_attempts_says_so, « '2 tentatives sans numéro dans leurs artefacts' not found »

Verdict : 0 bloquant, 0 grave
