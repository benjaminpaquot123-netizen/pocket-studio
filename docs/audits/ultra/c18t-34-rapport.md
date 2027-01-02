# C18T-34 : rapport (page des morceaux, ouverture, mise à jour)

Branche `eq/c18t-34`, posée sur les têtes finies de `eq/c18t-40`, `eq/c18t-67`, `eq/c18t-75` et `eq/c18t-38`, fusionnées ici. `eq/base-c18t` (ddcdae611) et l'intégration f63bece5 sont contenues. Code `adb08f278`.
État : seize points tentés (quatorze de la fiche, plus AIL-37 et V1-195), aucun « déjà fait », aucun bloqué.

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| V1-048 | Je touche « Autres façons de commencer » : la page remonte et les choix sont visibles. | tenté |
| V1-060 | « Pour quoi faire ? » s'ouvre : mon toucher en cours ne choisit rien, aucun morceau n'est créé. | tenté : deuxième toucher d'un double toucher (même endroit, moins de 0,5 s) et doigt déjà posé |
| V1-070 | J'ouvre mes projets : la liste occupe au moins la moitié de l'écran. | tenté, au téléphone debout en taille de texte normale (limite plus bas) |
| V1-015 | Je touche le message « Copie faite » : la copie s'ouvre. | tenté |
| V1-010 | Je touche « Dupliquer » : la copie est visible à l'écran et un message la nomme. | tenté |
| V1-102 | Je touche « Restaurer » : un message dit que le morceau est revenu, et sa carte apparaît à l'écran. | tenté |
| C18-fichiers-35 | si une copie entière existe, mon morceau revient et l'appli le dit. | tenté |
| C18-fichiers-14 | dès qu'il y a de la place, mes morceaux reviennent à l'ouverture suivante, et l'appli le dit. | tenté |
| C18-fichiers-32 | après « Annuler », la fenêtre reste fermée. | tenté |
| C18-fichiers-07 | si j'annule, l'appli ne dit rien ou dit « annulée » ; jamais de texte anglais. | tenté |
| C18-fichiers-09 | à mon retour dans l'appli, elle me dit que la mise à jour attend mon accord et rouvre la confirmation. | tenté |
| AIL-37 | À l'ouverture, la prise la plus ancienne poussée dehors est nommée. | tenté |
| V1-155 | Je supprime un morceau : le message dit qu'il est à la corbeille, et un bouton propose de le remettre. | tenté |
| C18-langues-16 | À 130 %, je lis « Corbeille (2) » et « gardés 30 jours » en entier. | tenté |
| C18-fichiers-08 | chaque échec se dit en français simple, avec quoi faire ; jamais le texte d'Android, jamais « null ». | tenté |
| V1-195 | Je supprime un morceau : le message se lit jusqu'à « corbeille (30 jours) ». | tenté |

## Rouge puis vert
- `8bfc0e889` rouge : les seize points, chacun par son test. `c4ee881b9` vert.
- `02c018451` : recul de mon propre lot, trouvé par les anciens tests. La protection contre le double toucher durait 1,5 s et avalait aussi un vrai choix fait au même endroit : `ModeChoiceTest` (2 rouges) et `RepBancSiegesScreenTest` (2 rouges) sur `c4ee881b9`. Elle ne vaut plus qu'entre 40 ms et 0,5 s après le premier toucher ; les quatre sont verts.
- Pour cela, deux de mes tests ont changé d'attente entre les touchers : le double toucher vient 150 ms après (32 ms avant, plus vite qu'un doigt), et le témoin « un toucher plus tard choisit » 0,7 s après (3 s avant, trop large pour voir ce recul).
- `ab1996504` rouge, `a180b8971` vert : les manques trouvés par la première relecture neuve (0 bloquant, 0 grave, 3 moyens, 8 mineurs). Six tests rouges avant : morceau abîmé de la liste, morceau sans aucun fichier dit « abîmé », deux fichiers abîmés de même taille, reprise coupée en pleine écriture, prise Live qui effaçait la phrase d'AIL-37, « Annuler » pendant la remise à Android. Un septième, le nom du morceau dans la phrase, exige plus qu'avant. Verts d'emblée, ajoutés comme garde : tous les échecs d'installation avec quoi faire, et la phrase ET la confirmation au retour dans l'appli. « Deux prises poussées dehors » : son premier essai était rouge par une erreur du test (deux prises posées sur le même clip) ; corrigé, il n'a été joué qu'avec la correction, vert.
- `0ba0f7acd` rouge, `adb08f278` vert : deuxième relecture (0 bloquant, 0 grave, 1 moyen, 2 mineurs). La phrase des morceaux revenus se perdait si un autre morceau s'ouvrait depuis l'accueil avant « Mes projets » ; elle attend maintenant d'y avoir été montrée. Et les sons absents se disaient une fois par morceau. Le rouge s'est arrêté sur cette répétition, première vérification à échouer ; la perte de la phrase, elle, n'a été prouvée qu'à la lecture.

## Choix
Les choix et retours arrière sont dans `docs/decisions/c18t-34.md`.

## À savoir
- V1-070 : en grand texte, ou quand un mot ne tient pas à côté de l'autre, les deux boutons restent l'un sous l'autre et la liste peut avoir moins de la moitié de l'écran.
- C18-fichiers-09 : l'attente ne survit pas à la fermeture complète de l'appli ; il reste alors la notification, et plus rien si les notifications sont refusées. Rien n'a été essayé avec le vrai installateur d'un téléphone.
- C18-fichiers-35 : la copie compacte ne contient pas les sons ; s'il en manque, l'appli le dit. Un morceau abîmé qui n'est pas le morceau ouvert revient dès l'ouverture de l'appli, et « Mes projets » le dit la première fois qu'on y va.
- C18-fichiers-35, téléphone presque plein : si les fichiers abîmés du morceau ouvert ne peuvent pas être gardés à côté, la copie n'est pas écrite tout de suite, mais la première sauvegarde du morceau passe quand même par-dessus eux. Le morceau, lui, est revenu. Aucun test ne couvre ce cas.
- C18-fichiers-35 : si un deuxième morceau s'abîme pendant que l'appli tourne et que la phrase du premier n'a pas encore été lue, celle-ci peut s'afficher deux fois. Rien n'est perdu.
- Captures regardées en entier : « Mes projets » en français, français à 130 %, allemand, paysage : rien de coupé ni de superposé. La page Nouveau morceau n'a pas été capturée.

## Non pris (hors liste)
- Rien dans `AppRoot.kt` ni `RhythmViewModel.kt` : aucun point ne les a demandés.
- Clé orpheline à cause de ce lot : « Mise à jour impossible : %s » (`home.json`, 14 langues), hors de ma liste : à retirer par le chef.

## Vérifications sur `adb08f278`
- `*C18t34*` (9 classes), les anciens tests des fichiers touchés et `RemixParcoursVraieAppliTest` : 545 tests, 2 rouges hérités (Oracles1215Test R5_p_g2_vide et R5_p_g10_vide), 3 sautés (les sièges `drive` de Coquille2SeatTest, RepBancSiegesScreenTest et BenchRecetteTest, hors d'un tour).
- `:project-model:test` en entier : 1 944 tests, 1 rouge hérité (I18nCatalogTest#noTranslationIsLeftUnused, 13 clés sans usage). Une seule des 13 vient de ce lot : « Mise à jour impossible : %s », dite plus haut.
- `scripts/bench/garde-transverse.sh` : 48 classes, 757 tests, VERT ; sa partie « langues » est ROUGE, par ce même I18nCatalogTest seul (sortie 1).
- `scripts/bench/selftest.sh` : 401 verts, 0 rouge, 0 en quarantaine, 168 sautés (sièges hors d'un tour).
- Passe large des voisins (2 469 tests), jouée avant les corrections de la relecture, sur `02c018451` et non sur la tête : 4 rouges, dont les 3 hérités ci-dessus et Coquille2SeatTest#a4, vert rejoué seul sur ce même code, et vert dans la passe finale sur la tête.

## Tests
tests: *C18t34*, *ModeChoiceTest, *RepBancSiegesScreenTest, *RepBarresProjectsTest, *ProjectsTrashTest, *ProjectsSafetyTest, *ProjectsQueueTest, *InstallResultReceiverTest, *NewSongOpenTest, *F25NewSongTest, *RestoredPhoneTest, *RepRvmUnreadableTest, *C18t21OpeningTest, *C18t07CreationsTest
fichiers: app/src/main/java/com/pocketstudio/app/projects/NewProjectPage.kt, app/src/main/java/com/pocketstudio/app/projects/ProjectsScreen.kt, app/src/main/java/com/pocketstudio/app/projects/ProjectsViewModel.kt, app/src/main/java/com/pocketstudio/app/rhythm/ProjectOpening.kt, app/src/main/java/com/pocketstudio/app/ui/MainViewModel.kt, app/src/main/java/com/pocketstudio/app/update/InstallResultReceiver.kt, app/src/main/java/com/pocketstudio/app/update/UpdateInstaller.kt, project-model/src/main/kotlin/com/pocketstudio/model/ProjectCatalog.kt, project-model/src/main/kotlin/com/pocketstudio/model/ProjectStore.kt, app/src/test/java/com/pocketstudio/app/audit/C18t34CoupesTest.kt, app/src/test/java/com/pocketstudio/app/projects/C18t34NewSongTest.kt, app/src/test/java/com/pocketstudio/app/projects/C18t34ProjectsTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t34CopieTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t34OuvertureTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t34PriseTest.kt, app/src/test/java/com/pocketstudio/app/update/C18t34AnnulerMajTest.kt, app/src/test/java/com/pocketstudio/app/update/C18t34MiseAJourTest.kt, app/src/test/java/com/pocketstudio/app/update/C18t34RetourMajTest.kt, project-model/src/main/resources/i18n/ar/c18t_34.json, project-model/src/main/resources/i18n/de/c18t_34.json, project-model/src/main/resources/i18n/en/c18t_34.json, project-model/src/main/resources/i18n/es/c18t_34.json, project-model/src/main/resources/i18n/hi/c18t_34.json, project-model/src/main/resources/i18n/id/c18t_34.json, project-model/src/main/resources/i18n/it/c18t_34.json, project-model/src/main/resources/i18n/ja/c18t_34.json, project-model/src/main/resources/i18n/ko/c18t_34.json, project-model/src/main/resources/i18n/nl/c18t_34.json, project-model/src/main/resources/i18n/pl/c18t_34.json, project-model/src/main/resources/i18n/pt-BR/c18t_34.json, project-model/src/main/resources/i18n/tr/c18t_34.json, project-model/src/main/resources/i18n/zh-CN/c18t_34.json, docs/decisions/c18t-34.md, docs/audits/ultra/c18t-34-rapport.md, docs/audits/ultra/c18t-34-relecture.md
fichiers: project-model/src/main/kotlin/com/pocketstudio/model/i18n/I18n.kt project-model/src/main/resources/i18n/*/c18t_01.json project-model/src/main/resources/i18n/*/c18t_03.json project-model/src/main/resources/i18n/*/c18t_05.json project-model/src/main/resources/i18n/*/c18t_06.json project-model/src/main/resources/i18n/*/c18t_07.json project-model/src/main/resources/i18n/*/c18t_10.json project-model/src/main/resources/i18n/*/c18t_13.json project-model/src/main/resources/i18n/*/c18t_16.json project-model/src/main/resources/i18n/*/c18t_18.json project-model/src/main/resources/i18n/*/c18t_20.json project-model/src/main/resources/i18n/*/c18t_21.json project-model/src/main/resources/i18n/*/c18t_38.json project-model/src/main/resources/i18n/*/c18t_48.json

Ligne ajoutée le 2026-12-24 par PRÉPA-50 à la demande du chef : ces fichiers sont dans la branche par ses fusions (textes et écrans d'autres lots, intégration), aucun commit du lot ne les écrit.

chemin: Nouveau morceau, « Autres façons de commencer » | test: C18t34NewSongTest#theOtherWaysComeUpIntoView
chemin: Nouveau morceau, « Pour quoi faire ? », double toucher | test: C18t34NewSongTest#aSecondTouchAtTheSamePlaceChoosesNoMode
chemin: Nouveau morceau, « Pour quoi faire ? », doigt resté sur la page | test: C18t34NewSongTest#aFingerStillOnThePageStartsNothingUnderTheStep
chemin: Mes projets, liste, téléphone debout | test: C18t34ProjectsTest#theListTakesHalfTheScreen
chemin: Mes projets, liste, petit téléphone | test: C18t34ProjectsTest#theListTakesHalfASmallScreen
chemin: Mes projets, message « Copie faite » touché | test: C18t34ProjectsTest#theCopyMessageTouchedOpensTheCopy
chemin: Mes projets, « Dupliquer » | test: C18t34ProjectsTest#theCopyIsInViewAndNamed
chemin: Mes projets, « Restaurer » | test: C18t34ProjectsTest#theSongBroughtBackIsInViewAndNamed
chemin: Mes projets, morceau supprimé | test: C18t34ProjectsTest#theDeletedSongsMessageIsReadWholeAndOffersToPutItBack
chemin: Mes projets, corbeille, français à 130 % | test: C18t34CoupesTest#theBinKeepsItsCountAndItsDays_frenchLargeText
chemin: Ouverture d'un morceau abîmé, copie entière gardée | test: C18t34CopieTest#aDamagedProjectComesBackFromItsWholeCopy
chemin: Mes projets, un autre morceau abîmé, copie entière gardée | test: C18t34CopieTest#aDamagedProjectOfTheListComesBackFromItsWholeCopy
chemin: Mes projets, morceaux revenus dits jusqu'à la lecture | test: C18t34ProjectsTest#theSongsBroughtBackAreSaidUntilReadOnThePage
chemin: Ouverture d'un morceau sans fichier, copie entière gardée | test: C18t34CopieTest#aProjectWithOnlyItsCopyIsNotCalledDamaged
chemin: Ouverture après un téléphone plein, morceaux de la sauvegarde | test: C18t34OuvertureTest#projectsOfTheBackupComeBackOnceThereIsRoomAgain
chemin: Ouverture après une écriture coupée, morceau de la sauvegarde | test: C18t34OuvertureTest#aProjectOfTheBackupHalfWrittenComesBackOnceThereIsRoomAgain
chemin: Ouverture après une reprise coupée en pleine écriture | test: C18t34OuvertureTest#aProjectOfTheBackupCutInTheMiddleComesBackAtTheNextOpening
chemin: Ouverture, prise la plus ancienne poussée dehors | test: C18t34PriseTest#theOldestTakePushedOutOnOpeningIsNamed
chemin: Ouverture, prise poussée dehors et prise Live récupérée | test: C18t34PriseTest#aLiveTakeWaitingTooDoesNotHideTheOnePushedOut
chemin: Ouverture, deux prises poussées dehors | test: C18t34PriseTest#twoTakesPushedOutAreNamedOneByOne
chemin: Mise à jour, « Annuler » pendant la remise à Android | test: C18t34AnnulerMajTest#cancellingWhileTheFileIsHandedToAndroidInstallsNothing
chemin: Mise à jour, « Annuler » pendant le téléchargement | test: C18t34AnnulerMajTest#cancellingTheDownloadClosesItsWindowForGood
chemin: Mise à jour, installation annulée | test: C18t34MiseAJourTest#cancellingTheInstallIsNotSaidAsAFailure
chemin: Mise à jour, échec dit en français | test: C18t34MiseAJourTest#aFailureIsSaidInPlainWords
chemin: Mise à jour, chaque échec dit quoi faire | test: C18t34MiseAJourTest#everyFailureSaysWhatToDo
chemin: Mise à jour, échec sans texte | test: C18t34MiseAJourTest#aFailureWithoutWordsNeverSaysNull
chemin: Mise à jour prête pendant l'absence | test: C18t34RetourMajTest#anUpdateReadyWhileAwayIsSaidOnTheWayBack
corrige: V1-048 | gravité: moyen
corrige: V1-060 | gravité: moyen
corrige: V1-070 | gravité: moyen
corrige: V1-015 | gravité: moyen
corrige: V1-010 | gravité: moyen
corrige: V1-102 | gravité: moyen
corrige: C18-fichiers-35 | gravité: moyen
corrige: C18-fichiers-14 | gravité: moyen
corrige: C18-fichiers-32 | gravité: moyen
corrige: C18-fichiers-07 | gravité: moyen
corrige: C18-fichiers-09 | gravité: moyen
corrige: AIL-37 | gravité: moyen
corrige: V1-155 | gravité: mineur
corrige: C18-langues-16 | gravité: mineur
corrige: C18-fichiers-08 | gravité: mineur
corrige: V1-195 | gravité: mineur
