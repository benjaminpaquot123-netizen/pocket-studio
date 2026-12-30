# Rapport du lot REP-RESTES-PLANCHE (correcteur, 2026-12-29)

État : « tenté », jamais « corrigé » (un testeur neuf doit le constater). Branche `eq/rep-restes-planche`, partie de `737f119eb2` (tête finie de T18-03, qui contient déjà `78733ee77a`).
Rouges : `e875c822f2`, `fa8d2e6afc`, `8c5937aac5`, `7d0291d875`, `120a06effd`, `e35a3210af`. Verts : `795d45d49b`, `a073784b60`, `15c8194256`, `4d0c592d6d`, `dcdb1005d7`, `003d5be13f`.
Un ancien test est passé au rouge pendant le lot (WorkshopLostSaysTest#aBrokenListTakenBackFromItsBackupIsSaidSoWithItsPieces : une étagère revenue de sa copie cachait ses bouts) ; vert `701ef2c5b9`.
Une première relecture a trouvé 0 bloquant, 0 grave et un moyen dû au lot (un vieux bout renommé restait rangé avec les anciens) : rouge `cd2a4a373b`, vert `9fd3feba21`.
Joués : les 27 tests du lot ; `:project-model:test` en entier ; 214 anciennes classes des fichiers touchés (1 334 tests, 414 sautés, le seul rouge est celui réparé ci-dessus), jouées avant les deux dernières réparations de l'étagère ; après elles : les tests du lot, `*Workshop*`, `*CutShelf*`, `*C18t14*`, la garde transverse (48 classes, 757 tests, VERT) et l'auto-test du banc (sur `9fd3feba21` : vert, 401 verts, 0 rouge, 168 sautés).
Captures regardées en entier : la découpe téléphone couché (100, 130 et 200 %, avec et sans « Mettre à jour aussi »), l'atelier avec les anciens bouts repliés puis ouverts.

| Défaut | Gravité | État | Preuve |
|---|---|---|---|
| V2-045 | gêne | tenté ; après une fermeture de l'appli, voir plus bas | RepRestesPlancheGardeAncienTest#putAgainInThePartItIsNoLongerOldOnceTheMessageIsGone |
| V1-120 | gêne | tenté | RepRestesPlancheVoirTest#seeAfterTheVoiceOnADrumPadShowsThatPad |
| C18-remix-35 | gêne | tenté | RepRestesPlancheCouleurTest#aCopyRecolouredGivesItsOwnColourToThePad |
| V1-035 | gêne | tenté | RepRestesPlancheAnciensBoutsTest#theOldPiecesThatServeNowhereAreUnderTheOthers |
| V2-090 | gêne | tenté | RepRestesPlancheCoucheTest#sendsAt100 |
| V2-046 | gêne | tenté | RepRestesPlancheCoucheTest#updateAt100 |
| C18-remix-125 | gêne | tenté ; longueur des parties : RepRestesPlancheSectionsTest (project-model) | RepRestesPlancheCalageTest#aSongTooFarToBeFittedIsWarnedOf |
| C18-remix-189 | détail | en partie : ligne voulue plus bas | fichier hors liste |
| C18-remix-177 | détail | en partie : lignes voulues plus bas | fichiers hors liste |
| C18-remix-54 | détail | en partie : ligne voulue plus bas | fichier hors liste |
| C18-remix-143 | détail | en partie : ligne voulue plus bas | fichier hors liste |

## Lignes voulues hors de la liste

Ces quatre détails n'ont pas été rejoués ici : la cause est lue dans le code du jour, les tests cités sont sur `eq/cherche-remix`.

- **C18-remix-189**, `ui/AppRoot.kt:2082` : `val what = listOfNotNull(set.info.bpm.takeIf { it > 0 }?.let { "%.0f BPM".format(it) }, set.info.keyLabel.takeIf { choice.setKey })`. Test : `Cherche18RemixTonaliteDiteTest#aKeyLeftOutIsNotNamed`, témoin `#control_aKeyTakenIsNamed`.
- **C18-remix-177**, `ui/AppRoot.kt`, dans `LifecycleEventEffect(Lifecycle.Event.ON_STOP)`, après `libraryVm.stopPreview()` : `generateVm.leftApp()` ; dans `ON_START`, après `rhythmVm.visible = true` : `generateVm.backInApp()` ; et `generate/GenerateViewModel.kt` : `private var away = false`, `fun leftApp() { away = true; stopPreview() }`, `fun backInApp() { away = false }`, et à la ligne 169 `if (outcome == null && _result.value != null && !cancelled.get() && visible && !away) play()`. Test : `Cherche18RemixGenererQuitterTest`.
- **C18-remix-54**, `rhythm/RvmRemixLoad.kt:53`, avant le `return@launch` du calage devenu inutile : `if (isActive) _remixStretching.value = false` (un calage annulé laisse la main à celui qui l'a remplacé). Test : `Cherche18RemixCalageTest#theFittingMessageGoesWhenTheTempoComesBack`.
- **C18-remix-143**, `rhythm/RvmRemixLoad.kt:101-107`, dans `if (loaded == null)`, à la suite du `if (wanted.setId == id) { … }` : `else if (wanted.setId != null) pushRemix()`, comme le fait déjà la ligne 111 pour un chargement réussi. Test : `Cherche18RemixTravauxCroisesTest#theSecondSongLoadsThoughTheFirstCannotBeRead`, témoin `#theSecondSongLoadsAfterTheFirst`.

La fiche dit « C18-rythme-54 et 143 (lot 28B) » : le lot 28B nomme C18-**remix**-54 et C18-**remix**-143 (son rapport, ligne 59) ; ce sont eux qui sont traités ci-dessus. Les homonymes C18-rythme-54 (synthés) et C18-rythme-143 (scènes) sont à C18T-75 et C18T-71.

## Ce qui n'est pas vert ou reste

- V2-045 : après une fermeture de l'appli, les bornes données à chaque endroit sont oubliées ; il faudrait que le modèle du projet les retienne (hors liste). Le ↶ du projet (pas « Annuler » du message) ne remet pas non plus ces bornes.
- « Dans le morceau » ajoute une piste sans retirer l'ancienne (déjà là avant ce lot) : un bout changé puis reposé dans la même partie joue avec l'ancien son. À trancher : remplacer, ou le dire.
- V2-045 : un endroit est reconnu par le nom de la partie, pas par le projet : deux projets avec un « Refrain » du même bout se confondent (déjà là avant ce lot).
- V1-035 : « Mes bouts », dans le choix d'un son, montre encore les anciens bouts avec les autres (`SoundBrowser.kt`, interdit).

tests: --tests '*RepRestesPlanche*' --tests '*T1803*' --tests '*StemBoard*' --tests '*Workshop*' --tests '*CutShelf*' --tests '*C18t14*' --tests '*C18t33*' --tests '*C18t49*' --tests '*C18t28b*' --tests '*CutScreen*' --tests '*CutBout*'

fichiers: app/src/main/java/com/pocketstudio/app/remix/CutScreen.kt, app/src/main/java/com/pocketstudio/app/remix/CutShelfStore.kt, app/src/main/java/com/pocketstudio/app/remix/PadPick.kt, app/src/main/java/com/pocketstudio/app/remix/RemixScreen.kt, app/src/main/java/com/pocketstudio/app/remix/StemBoard.kt, app/src/main/java/com/pocketstudio/app/remix/StemBoardRouter.kt, app/src/main/java/com/pocketstudio/app/remix/StemBoardScreen.kt, app/src/main/java/com/pocketstudio/app/remix/WorkshopPieceSheet.kt, app/src/main/java/com/pocketstudio/app/remix/WorkshopScreen.kt, app/src/test/java/com/pocketstudio/app/remix/RepRestesPlancheAnciensBoutsTest.kt, app/src/test/java/com/pocketstudio/app/remix/RepRestesPlancheCalageTest.kt, app/src/test/java/com/pocketstudio/app/remix/RepRestesPlancheCoucheTest.kt, app/src/test/java/com/pocketstudio/app/remix/RepRestesPlancheCouleurTest.kt, app/src/test/java/com/pocketstudio/app/remix/RepRestesPlancheGardeAncienTest.kt, app/src/test/java/com/pocketstudio/app/remix/RepRestesPlancheVoirTest.kt, docs/decisions/rep-restes-planche.md, docs/lots/REP-RESTES-PLANCHE.md, project-model/src/main/kotlin/com/pocketstudio/model/SongSections.kt, project-model/src/main/resources/i18n/ar/c18t_49.json, project-model/src/main/resources/i18n/de/c18t_49.json, project-model/src/main/resources/i18n/en/c18t_49.json, project-model/src/main/resources/i18n/es/c18t_49.json, project-model/src/main/resources/i18n/hi/c18t_49.json, project-model/src/main/resources/i18n/id/c18t_49.json, project-model/src/main/resources/i18n/it/c18t_49.json, project-model/src/main/resources/i18n/ja/c18t_49.json, project-model/src/main/resources/i18n/ko/c18t_49.json, project-model/src/main/resources/i18n/nl/c18t_49.json, project-model/src/main/resources/i18n/pl/c18t_49.json, project-model/src/main/resources/i18n/pt-BR/c18t_49.json, project-model/src/main/resources/i18n/tr/c18t_49.json, project-model/src/main/resources/i18n/zh-CN/c18t_49.json, project-model/src/test/kotlin/com/pocketstudio/model/RepRestesPlancheSectionsTest.kt, docs/audits/ultra/rep-restes-planche-rapport.md, docs/audits/ultra/rep-restes-planche-relecture.md

chemin: Remix, découpe, bout reposé dans la même partie ou dans le Live, message parti | test: RepRestesPlancheGardeAncienTest#putAgainInThePartItIsNoLongerOldOnceTheMessageIsGone
chemin: Remix, découpe, bout reposé dans la même partie ou dans le Live, message parti | test: RepRestesPlancheGardeAncienTest#putAgainInTheLiveItIsNoLongerOld
chemin: Remix, planche, « Voir » après un envoi sur un pad de batterie | test: RepRestesPlancheVoirTest#seeAfterTheVoiceOnADrumPadShowsThatPad
chemin: Remix, atelier, bout dupliqué et recoloré envoyé sur un pad | test: RepRestesPlancheCouleurTest#aCopyRecolouredGivesItsOwnColourToThePad
chemin: Remix, atelier, anciens bouts rangés | test: RepRestesPlancheAnciensBoutsTest#theOldPiecesThatServeNowhereAreUnderTheOthers
chemin: Remix, atelier, anciens bouts rangés | test: RepRestesPlancheAnciensBoutsTest#anOldPiecePutSomewhereComesBackWithTheOthers
chemin: Remix, découpe, téléphone couché, les trois envois | test: RepRestesPlancheCoucheTest#sendsAt100
chemin: Remix, découpe, téléphone couché, les trois envois | test: RepRestesPlancheCoucheTest#sendsAt130
chemin: Remix, découpe, téléphone couché, « Mettre à jour aussi » | test: RepRestesPlancheCoucheTest#updateAt100
chemin: Remix, découpe, téléphone couché, « Mettre à jour aussi » | test: RepRestesPlancheCoucheTest#updateAt130
chemin: Remix, ligne de tempo d'une chanson trop loin du tempo | test: RepRestesPlancheCalageTest#aSongTooFarToBeFittedIsWarnedOf

corrige: V2-045 | gravité: moyen
corrige: V1-120 | gravité: moyen
corrige: C18-remix-35 | gravité: moyen
corrige: V1-035 | gravité: moyen
corrige: V2-090 | gravité: moyen
corrige: V2-046 | gravité: moyen
corrige: C18-remix-125 | gravité: moyen
ne corrige pas: C18-remix-189 : ui/AppRoot.kt interdit, ligne voulue écrite plus haut
ne corrige pas: C18-remix-177 : ui/AppRoot.kt interdit et generate/GenerateViewModel.kt hors liste, lignes voulues écrites plus haut
ne corrige pas: C18-remix-54 : rhythm/RvmRemixLoad.kt hors liste, ligne voulue écrite plus haut
ne corrige pas: C18-remix-143 : rhythm/RvmRemixLoad.kt hors liste, ligne voulue écrite plus haut
ne corrige pas: C18-rythme-54 : au lot C18T-75
ne corrige pas: C18-rythme-143 : au lot C18T-71
