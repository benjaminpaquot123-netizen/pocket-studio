# REP-RESTES-MIX : rapport

Branche `eq/rep-restes-mix`, partie de `eda73f2c51`, avec `eq/p-02` et `eq/p-37` fusionnés (deux fusions, rien d'autre ; `origin/ccr-80af1a1b-mn0wec` n'est pas refusionnée, l'ouverture ne nommant que ces deux-là). Le paquet 52 (`78733ee77a`) est dans la base. Dernier code du lot : `7a16a73eef`.
État : six points tentés, aucun laissé.

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| S23 | Un volume qui suit une courbe me le dit en Mode simple. | tenté |
| C18-rythme-420, reste | Après avoir fermé et rouvert le projet, enlever la courbe enlève aussi le filtre qu'elle avait posé. | tenté |
| S-60-1 | Je change d'ambiance d'effets ou je touche « Aucun » : l'appli ne me demande confirmation que si j'ai réglé des effets moi-même. | tenté |
| V2-382, reste | Je touche deux fois un curseur : il revient à la valeur de l'ambiance (page Live). | tenté |
| V2-165, reste | Je lis un mot à côté du volume de chaque piste. | tenté |
| Tour7MixEntryAboveGuideTest#phoneAt100 | J'ouvre le Mix : le volume général est visible, même avec les courbes ouvertes. | test réaligné, l'appli n'a pas de défaut |

## Rouge puis vert
| Rouge | Vert | Sujet |
|---|---|---|
| `58b6c01df3` | `a46c64d4fd` | S23 et V2-165 |
| `fa00713999` | `89642e5790` | C18-rythme-420 |
| `2f0a3e9cbe` | `b6bcef60ab` | S-60-1 |
| `1c826ce4e2` | `050ac5d927` | V2-382 |
| `b56622a2fa` | `7a16a73eef` | S-60-1, trouvé par la relecture : hors du Mix, une courbe dessinée à la main partait sans question |
| (hérité) | `c2cc6867ec` | Tour7MixEntryAboveGuideTest |

- Le rouge `b56622a2fa` : 2 rouges et 1 garde-fou vert, avant la réparation.

Sur l'appli non modifiée (premiers rouges) : 29 tests neufs joués, 15 rouges, 14 verts. Les verts sont les garde-fous (`control_…` et voisins). Aucun point n'était « déjà fait ».
- Découpage : le vert de C18-rythme-420 (`89642e5790`) porte aussi le modèle de S-60-1 (`Channel.fxMade`, dans les mêmes fichiers) ; `b6bcef60ab` le branche.
- Après leur commit rouge, deux méthodes de `RepRestesMixVolumeTest` ont été réécrites dans le vert : elles attendaient la phrase dans chaque bande, elles attendent maintenant une phrase unique, affichée sous les bandes, qui nomme les pistes. La raison est ci-dessous.

## À savoir
- **S23, place de la phrase** : la fiche la voulait dans chaque bande et près de `mix_reset`. Essayé : six anciens tests du Mix simple rouges (curseurs écrasés, « Voir ses sons » coupé en grande police, curseurs poussés hors de l'écran). Une seule phrase, juste sous les volumes. Sur un petit écran, il faut donc défiler jusqu'au bas des bandes pour la lire ; la fiche d'une piste la montre sous son curseur.
- **S23, limite** : une courbe sur la Sortie (volume général) n'est pas annoncée dans le Mode simple.
- **S-60-1, fichier hors liste** : `StarterWizard.kt` (project-model), une ligne, là où l'assistant finit son morceau ; permis par la fiche.
- **S-60-1, limites** : allonger, déplacer ou enlever des parties change les courbes du morceau : la question peut alors venir une fois de trop pour une courbe de l'assistant. Un projet enregistré avant la marque demande comme avant.
- **S-60-1, effets posés par l'appli hors de l'assistant** : la marque ne vaut que pour l'assistant, comme le dit la fiche. Changer de kit (`StudioDrums.kt`) ou remettre un son gardé pose des effets sans marque : la question vient alors sans que rien ait été réglé à la main. C'était déjà le cas avant ce lot.
- **S-60-1, branchement** : le panneau des effets s'ouvre aussi hors du Mix ; il lit alors les courbes du morceau ouvert par `SongCurves` (`QuickFx.kt`), que `RhythmViewModel` remplit. Plus simple serait un paramètre de `quickFxActions` dans `ui/AppRootMix.kt`, hors de la liste du lot.
- **C18-rythme-420, limite** : un filtre posé par une courbe avant ce lot, dans un projet déjà enregistré, reste quand on enlève la courbe : rien ne dit d'où il vient, et on ne retire pas un effet sur un doute.
- **C18-rythme-420, reste ouvert (mineur, relecture)** : « Copier cette chaîne sur… » du Guide (`GuideActions.kt:551` et `:599`) et la reprise d'un son gardé (`SoundLibrary.kt:23`) copient la marque du filtre avec lui. Si la piste d'arrivée avait déjà sa courbe sur un filtre au même emplacement, retirer cette courbe enlève aussi le filtre copié ; « Annuler » le rend. Fichiers hors de la liste ; ligne voulue : `copy(bySweep = false)` sur les effets copiés vers une autre piste.
- **Anciens projets** : ils s'ouvrent sans perte, un test par champ (`aProjectWithoutTheAssistantsMarkOpensWhole`, `aProjectWithoutTheSweepsMarkOpensWhole`). Les champs ne s'écrivent que s'ils servent, et ne changent ni l'empreinte d'une piste gelée ni celle des étapes du Guide.
- **V2-382** : le carré des effets du Mix avait le même défaut (il rendait la valeur de départ) ; corrigé aussi.
- **Point 6, cause** : depuis T18-05, la carte « Volume général » passe avant l'entrée des courbes (V1-122), ce qui pousse celle-ci sous la barre du Guide. Voulu ; le test gardait l'ancienne phrase.
- **Anciens tests changés** : `LevelWordsTest` (les mots de V2-165) et `Tour7MixEntryAboveGuideTest` (V1-122). Les phrases sont dans `docs/decisions/rep-restes-mix.md`.
- Textes : deux clés neuves dans `p_02.json`, 14 langues, traductions non relues par des locuteurs.
- Captures regardées, non commitées, à 360 dp : Mix simple et fiche d'une piste, en français, allemand à 200 %, polonais à 130 % et arabe. Rien de coupé par ce lot. Déjà là avant : à 200 %, le nom des sons de la batterie est abrégé dans la fiche. La page Live n'a pas changé d'aspect : pas de capture. Rien n'est essayé sur un téléphone.
- Gravité : la fiche ne la donne que pour S23 et C18-rythme-420 (moyen) ; « moyen » écrit aussi pour les autres.

## Vérifications
- Au dernier code : `:project-model:test` en entier, une cinquantaine de classes voisines et les tests du lot : 2797 joués, 0 rouge, 2 sautés.
- Au dernier code : six classes `CaptureMatrix*`, `SpacesTest`, `*TracksTest`, `*TrackSheet*`, `*StarterWizard*`, `*WizardAcid*`, `C18t23PisteLieeTest` : 550 joués, 0 rouge.
- `garde-transverse.sh` : VERT, 48 classes, 757 tests (14 min), sur `6db1261365`.
- `selftest.sh` : vert sur `770be76d4e` (seuls des textes ont changé depuis) : 401 verts, 0 rouge, 0 en quarantaine, 168 sautés, tous connus.
- `pre-vol.sh rep restes-mix`, joué depuis `eda73f2c51` : un seul refus restant, « fichier(s) hors de la liste », et seulement pour les fichiers de `eq/p-02` et `eq/p-37` fusionnés avant le lot (vérifié : `git diff 6c63ab14e2` ne rend que les fichiers de la liste ci-dessous et les textes du lot). Il tombera quand ces deux lots seront entrés.

## Relais : `eq/rep-etage-1` fusionné (à la demande du chef)
- Fusion ordinaire `06b7a99571` de `f7fd195354` dans `26ad8424f5`, sans conflit. Elle apporte aussi la base de l'étage 1. Aucun code ajouté à la main.
- Seul fichier modifié des deux côtés : `AppRootTracks.kt`. Lu à l'œil : la phrase de S23 et la place gardée de CMA-89 (`keepsNotePlace`) y sont toutes les deux. Tous les autres fichiers du lot sont inchangés par la fusion.
- Les quatre phrases retirées de `c18t_54.json` et `c18t_91.json` ne sont plus appelées par aucun code de l'appli ni de `project-model`. Trois tests citent encore « La boucle est pleine (%d notes)… » en français, et restent verts : `C18t91bFullClipTest`, `T1804FullLoopSaidTest`, et `RepRestesPistesTakeTest`, que le rapport de REP-ETAGE-1 ne nomme pas.
- Joués sur `06b7a99571` : tests du lot, les 12 classes de REP-ETAGE-1, les classes voisines, `:project-model:test` en entier : 2852 joués, 0 rouge, 4 sautés (trois sièges `drive` et `VoiceNotesFileCheck`). `garde-transverse.sh` : VERT, 48 classes, 757 tests.
- Pas rejoués depuis la fusion : self-test, `CaptureMatrix*` et les classes jouées avec elles, pré-vol. Les résultats de « Vérifications » datent d'avant la fusion.
- **Relecture neuve : à refaire** sur la nouvelle tête. Celle du dossier vaut pour `e30ad45aba`, avant la fusion.

## Tests
tests: *RepRestesMix*Test *LevelWordsTest *Tour7MixEntryAboveGuideTest
fichiers: app/src/main/java/com/pocketstudio/app/live/LiveFx.kt, app/src/main/java/com/pocketstudio/app/mixer/MixerScreen.kt, app/src/main/java/com/pocketstudio/app/mixer/QuickFx.kt, app/src/main/java/com/pocketstudio/app/mixer/SimpleMix.kt, app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmAutomation.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmAutomationRecord.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmFilterSweep.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmInserts.kt, app/src/main/java/com/pocketstudio/app/ui/AppRootTracks.kt, app/src/main/java/com/pocketstudio/app/ui/AppSpaces.kt, app/src/test/java/com/pocketstudio/app/live/RepRestesMixKnobsTest.kt, app/src/test/java/com/pocketstudio/app/mixer/LevelWordsTest.kt, app/src/test/java/com/pocketstudio/app/mixer/RepRestesMixAmbienceTest.kt, app/src/test/java/com/pocketstudio/app/mixer/RepRestesMixVolumeTest.kt, app/src/test/java/com/pocketstudio/app/mixer/Tour7MixEntryAboveGuideTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/RepRestesMixCurveElsewhereTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/RepRestesMixSweepTest.kt, project-model/src/main/kotlin/com/pocketstudio/model/Effects.kt, project-model/src/main/kotlin/com/pocketstudio/model/Project.kt, project-model/src/main/kotlin/com/pocketstudio/model/StarterWizard.kt, project-model/src/main/resources/i18n/ar/p_02.json, project-model/src/main/resources/i18n/de/p_02.json, project-model/src/main/resources/i18n/en/p_02.json, project-model/src/main/resources/i18n/es/p_02.json, project-model/src/main/resources/i18n/hi/p_02.json, project-model/src/main/resources/i18n/id/p_02.json, project-model/src/main/resources/i18n/it/p_02.json, project-model/src/main/resources/i18n/ja/p_02.json, project-model/src/main/resources/i18n/ko/p_02.json, project-model/src/main/resources/i18n/nl/p_02.json, project-model/src/main/resources/i18n/pl/p_02.json, project-model/src/main/resources/i18n/pt-BR/p_02.json, project-model/src/main/resources/i18n/tr/p_02.json, project-model/src/main/resources/i18n/zh-CN/p_02.json, project-model/src/test/kotlin/com/pocketstudio/model/RepRestesMixJsonTest.kt
chemin: Mix simple, volumes de deux pistes à courbe | test: RepRestesMixVolumeTest#aVolumeThatFollowsACurveSaysSo
chemin: Mix simple, volume de la batterie | test: RepRestesMixVolumeTest#theDrumsVolumeSaysItToo
chemin: Mix simple, aucune courbe | test: RepRestesMixVolumeTest#control_noCurveOnTheVolumeSaysNothing
chemin: Mes pistes, fiche d'une piste | test: RepRestesMixVolumeTest#aTracksSheetSaysItsVolumeFollowsACurve
chemin: Mix simple, mot du volume | test: RepRestesMixVolumeTest#aLevelSaysInAWordIfItIsLouder
chemin: Mix simple, curseur glissé | test: RepRestesMixVolumeTest#theWordMovesNothingUnderTheFinger
chemin: Mix, courbe de filtre enlevée après réouverture | test: RepRestesMixSweepTest#afterReopeningTheCurveStillTakesItsFilterAway
chemin: Mix, filtre retouché à la main | test: RepRestesMixSweepTest#control_aFilterTurnedAndTurnedBackStays
chemin: Mix, filtre posé à la main | test: RepRestesMixSweepTest#control_aFilterPutByHandStaysAfterReopening
chemin: Effets d'une piste de l'assistant, autre ambiance | test: RepRestesMixAmbienceTest#theAssistantsOwnEffectsAreReplacedWithoutAQuestion
chemin: Effets d'une piste de l'assistant, « Aucun » | test: RepRestesMixAmbienceTest#noneTakesThemOffWithoutAQuestion
chemin: Effets d'une piste, réglage tourné à la main | test: RepRestesMixAmbienceTest#control_oneKnobTurnedByHandAsks
chemin: Effets d'une piste, projet d'avant | test: RepRestesMixAmbienceTest#control_aProjectOfBeforeAsks
chemin: Effets sous un son (hors du Mix), courbe dessinée à la main | test: RepRestesMixCurveElsewhereTest#aCurveRedrawnByHandOnTheAssistantsEffectAsks
chemin: Effets sous un son (hors du Mix), courbe sur une ambiance prête | test: RepRestesMixCurveElsewhereTest#aCurveDrawnOnAReadyMadeAmbienceAsks
chemin: Live, page d'une piste, potards | test: RepRestesMixKnobsTest#twoTouchesGiveTheAmbiencesValueBack
chemin: Live, page d'une piste, carré | test: RepRestesMixKnobsTest#theBrokenSoundPadGoesBackToTheAmbienceToo
chemin: Mix Pro à l'ouverture | test: Tour7MixEntryAboveGuideTest#phoneAt100
corrige: S23 | gravité: moyen
corrige: C18-rythme-420 | gravité: moyen
corrige: S-60-1 | gravité: moyen
corrige: V2-382 | gravité: moyen
corrige: V2-165 | gravité: moyen
