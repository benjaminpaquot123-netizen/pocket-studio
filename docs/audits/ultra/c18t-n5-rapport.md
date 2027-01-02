# C18T-N5 : rapport (restes des lots finis, fichiers libres, troisième série)

Branche `eq/c18t-n5`, posée sur la tête finie de `eq/c18t-43` (d24bfdbd2), avec les têtes finies de `eq/c18t-44` et `eq/c18t-n2` et l'intégration 9b03ff265 fusionnées. Code `770c3cb9b`.
État : quatre points tentés (V1-268 en partie : le reste est hors liste), le compte des restants déjà juste dans ScrollHint et non pris ailleurs.

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| C18-rythme-268, reste de 80 | Clavier MIDI débranché pendant une prise : deux touches ramenées à la même note par la gamme sont toutes les deux lâchées, la note ne dure pas jusqu'à la fin. | tenté ; vaut aussi pour « toutes les notes éteintes » et « tous les sons éteints » |
| C18-morceau-35, reste de 55 | TalkBack dit la couleur de chaque piste et laquelle est choisie. | tenté, mêmes mots que le lot 55 |
| AIL-36, reste de N2 | Un basson n'est pas traité comme une basse, nulle part dans l'appli. | tenté dans mes fichiers, avec les noms du basson des 14 catalogues ; quatre endroits hors liste |
| V1-268, reste de 44 | Le numéro de version est le même partout. | tenté dans mes fichiers ; `ci.yml` hors liste |
| V1-268, compte des restants | Le compte des restants correspond au « 1/11 » affiché. | déjà fait pour ScrollHint ; non pris ailleurs, endroit introuvable |

## Rouge puis vert
- `fe65b7105` rouge, `7cae48d93` vert. Vus rouges avant : la note tenue jusqu'au bout de la prise aux trois sorties (débranché, CC 120, CC 123) ; huit pastilles sans nom ni choix ; « Basson » ouvrait sur les Basses et un basson grave passait pour la basse du morceau ; Android disait « 0.22.N » et l'appli « 37.7.N » ; les nouveautés en hindi disaient v37.3.
- `f709e01b8` rouge, `770c3cb9b` vert : manque trouvé par la relecture neuve. « Fagott », « fagotto », « ファゴット » et les autres noms du basson n'étaient pas reconnus.
- Verts d'emblée : `C18tN5ScrollHintTest` (point 5) et les tests `control…`, qui sont des témoins, pas des preuves.

## Choix
- Une seule règle du basson, `TrackRoles.withoutBassoon`, lue par `isBassName`, `SoundKind.ofName` et la liste des sons. Un basson grave ouvre ses sons sur « Leads ».
- `app/build.gradle.kts` lit NUMBER et FIX dans `AppInfo.kt`. Le versionCode et le numéro n'ont pas bougé. Retour arrière : remettre `versionName = "0.$phase.$ciVersionCode"`.
- La ligne `val phase = 22` reste : `ci.yml` la lit pour nommer la version publiée.
- Les noms de couleurs sont recopiés de `AudioTracksScreen.kt` (privés là-bas, fichier hors liste) : à partager un jour.
- Hindi : les cinq lignes viennent du catalogue `hi/c18t_44.json`, rien d'inventé. Aucune phrase neuve, aucun catalogue touché.

## Non pris (hors liste), lignes voulues mot pour mot
Les trois fichiers Kotlin `TutoChecks.kt`, `LivePadsFullScreen.kt` et `GuideStart.kt` ont aussi besoin de `import com.pocketstudio.model.TrackRoles`. Ces lignes n'ont été ni compilées ni testées.
- `TutoChecks.kt:760`, lot 29 : `listOf("bass", "basse", "808").any { it in TrackRoles.withoutBassoon(name) } -> "bass"`. Plus haut, `"contre" in name` prend « Contrebasson » pour le contre-chant : `"contre" in name.replace("contrebasson", "") -> TutoTarget.COUNTER`. Et `roleOf`, l. 746 : `median(notes) < LOW && !TrackRoles.isBassoonName(p.track(id).name) -> "bass"`.
- `LivePadsFullScreen.kt:883` : `(w.startsWith("bass") && !TrackRoles.isBassoonName(w)) || w == "sub" || w.startsWith("808") -> "basse"`.
- `GuideStart.kt`, `isBass`, l. 150 : `if ("bass" in TrackRoles.withoutBassoon(lower) || "808" in lower) return true`, puis `if (TrackRoles.isBassoonName(lower)) return false` avant de regarder les notes.
- `GuideNav.kt`, `mainTrackOf` (l. 205) : un basson grave n'est jamais proposé comme mélodie, à cause de ses notes graves. `recordTrackOf` (l. 216) ne le prend que si aucune piste plus aiguë ne joue.
- `ci.yml:905` : `VERSION_NAME=$(sed -n 's/.*const val NUMBER = \([0-9]*\).*/\1/p' app/src/main/java/com/pocketstudio/app/AppInfo.kt).$(sed -n 's/.*const val FIX = \([0-9]*\).*/\1/p' app/src/main/java/com/pocketstudio/app/AppInfo.kt).${VERSION_CODE}`. Puis retirer `val phase` de `app/build.gradle.kts`.
- `ci.yml:885` : `echo "Version $(sed -n 's/.*const val NUMBER = \([0-9]*\).*/\1/p' app/src/main/java/com/pocketstudio/app/AppInfo.kt).$(sed -n 's/.*const val FIX = \([0-9]*\).*/\1/p' app/src/main/java/com/pocketstudio/app/AppInfo.kt).${VERSION_CODE}"`.
- `AppRoot.kt:4948`, « Nouvelle version %s » : rien à changer. Le numéro vient du nom de la version publiée, juste dès que `ci.yml:905` l'est. D'ici là, l'utilisateur y lit « 0.22.N ».
- Compte des restants : aucun écran n'affiche « 10 restants », et je n'ai pas trouvé lequel le testeur regardait. Deux compteurs calculés peuvent afficher « 1/11 » : le chapitre du tuto (`TutoPanel.kt:1139`) et l'étape du Guide (`GuidePanel.kt:1015`), hors liste et pas vérifiés ici. Dans une liste de onze, la pastille « ↓ N autres » de ScrollHint dit 10 au départ, puis plus rien au bout. `CutScreen.kt:721` et `TrackSheet.kt` (« → N autres ») ont leur propre calcul, pas vérifié ici. Il faudrait la capture du testeur pour savoir de quel écran il parlait.

## À savoir
- `RecetteModel.kt` compare seulement « v37 », pas « v37.7 » : un fichier de nouveautés resté à v37.3 passe pour à jour. C'est ainsi que le hindi a vieilli sans bruit.
- `C18tN5UnpluggedTest` joue la prise du clavier. La cellule et la prise Live passent par le même chemin mais ne sont pas jouées.
- Le test de « Moteur seul » lit le texte de `BenTestActivity.kt`, pas l'écran.
- Aucune capture faite, rien essayé sur un vrai téléphone, un vrai clavier MIDI ni le vrai TalkBack.
- Noms rares du basson encore pris pour une basse quand la piste est grave : « Fagoty », « Fagotten », « Fagotlar », « Fagottsolo », « 大管 », « 低音管 », « バスーン ».
- Clés orphelines à cause de ce lot : aucune.

## Vérifications sur `770c3cb9b`
- `:project-model:test` en entier : 2 049 tests, 1 sauté, 1 rouge hérité, `I18nCatalogTest#noTranslationIsLeftUnused`. Il liste 12 traductions orphelines, toutes dans des catalogues que ce lot ne touche pas.
- `scripts/bench/garde-transverse.sh` : partie appli verte, 48 classes, 757 tests. La partie langues est rouge sur ce seul test hérité, donc le script sort en erreur.
- Tests ciblés de l'appli (filtres ci-dessous) : 206 tests, 0 rouge.
- `scripts/bench/selftest.sh` : 401 verts, 0 rouge, 0 en quarantaine, 168 sautés.
- Les six `CaptureMatrix*` ne sont pas rejouées : le Pad Live est à l'octet près celui de la base du lot.

## Tests
tests: *C18tN5*, *C18t80*, *C18t44*, *C18t55Audio*, *VersionUniqueTest, *TrackBar*, *C18t04TrackArrowTest, *TrackSoundFamilyTest, *TrackSoundNameTest, *AideRestes1RecetteHindiTest, *MoteurSeulTest, *ScrollHintTest, *Lot6UiTrack*, *Midi*, *GestureBudgetTest
fichiers: app/build.gradle.kts, app/src/benTest/java/com/pocketstudio/bentest/BenTestActivity.kt, app/src/main/assets/changelog.hi.txt, app/src/main/java/com/pocketstudio/app/midi/MidiViewModel.kt, app/src/main/java/com/pocketstudio/app/sounds/SoundBrowser.kt, app/src/main/java/com/pocketstudio/app/synth/TrackBar.kt, app/src/test/java/com/pocketstudio/app/C18tN5NamesTest.kt, app/src/test/java/com/pocketstudio/app/petits/C18tN5ScrollHintTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18tN5UnpluggedTest.kt, app/src/test/java/com/pocketstudio/app/synth/C18tN5TrackColourTest.kt, project-model/src/main/kotlin/com/pocketstudio/model/FxPresets.kt, project-model/src/main/kotlin/com/pocketstudio/model/TrackRoles.kt, project-model/src/test/kotlin/com/pocketstudio/model/C18tN5ModelTest.kt, docs/audits/ultra/c18t-n5-rapport.md, docs/audits/ultra/c18t-n5-relecture.md
chemin: Clavier MIDI débranché pendant une prise, gamme bloquée | test: C18tN5UnpluggedTest#unpluggedWithTwoKeysOnOneNoteTheNoteEndsThere
chemin: Clavier MIDI, toutes les notes éteintes pendant une prise | test: C18tN5UnpluggedTest#allNotesOffWithTwoKeysOnOneNoteTheNoteEndsThere
chemin: Clavier MIDI, tous les sons éteints pendant une prise | test: C18tN5UnpluggedTest#allSoundOffWithTwoKeysOnOneNoteTheNoteEndsThere
chemin: Barre des pistes, « Couleur », nom de chaque couleur | test: C18tN5TrackColourTest#everyColourHasAName
chemin: Barre des pistes, « Couleur », couleur choisie | test: C18tN5TrackColourTest#theChosenColourIsSaid
chemin: Liste des sons d'une piste nommée Basson | test: C18tN5NamesTest#aBassoonsSoundsDoNotOpenOnTheBasses
chemin: Réglages d'Android, numéro de l'appli | test: C18tN5NamesTest#androidSaysTheAppsNumber
chemin: BenStudio Test, « Moteur seul », numéro du compte rendu | test: C18tN5NamesTest#theEngineAloneReportReadsTheAppsNumber
chemin: Menu, Quoi de neuf, en hindi | test: C18tN5NamesTest#theHindiNewsIsThisVersions
chemin: Pastille « ↓ N autres » dans une liste de onze | test: C18tN5ScrollHintTest#theChipSaysWhatRemainsOutOfEleven
corrige: C18-rythme-268 | gravité: mineur
corrige: C18-morceau-35 | gravité: mineur
corrige: AIL-36 | gravité: moyen
corrige: V1-268 | gravité: mineur
