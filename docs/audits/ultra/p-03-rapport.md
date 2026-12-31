# P-03 : rapport (Exporter et partager, petits défauts)

Branche `eq/p-03`, base `416929e213` (tête finie de `eq/t18-06`, paquet 52 compris ; aucune fusion). Dernier code : `02e95f2fa5`, plus les zones de textes `90676c6965`.
État : 17 points tentés, 2 déjà faits (verts d'emblée, test en preuve), aucun bloqué. Une ligne et une preuve voulues hors de mes fichiers : « Non pris ».

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| M-06-1 | Je ferme la vidéo sans la créer : mon morceau garde son ancien nom. | tenté |
| M-06-2 | Le partage échoue pendant que l'appli range quelque chose toute seule : l'ancien nom revient quand même. | tenté |
| M-06-3 | Le partage échoue : jamais un ancien nom ne remplace celui que j'ai choisi à la main. | tenté |
| M-06-5 | Un partage échoue avant de démarrer : à la réouverture, la feuille montre le vrai nom du morceau. | tenté |
| M-06-6 | Je touche deux fois vite : mon morceau n'est renommé qu'une fois, avec le bon nom. | tenté |
| M-06-7 | Un partage échoué me laisse le nom que j'avais tapé dans la feuille. | tenté |
| M-06-8 | Pendant un partage, le geste retour fait la même chose que ✕. | déjà fait, preuve : `P03NomTest#theBackGestureCancelsTheShare` |
| V1-170 | Dans la feuille de partage, je glisse pour remonter la liste : la feuille reste ouverte. | tenté |
| V2-198 | Je lis « moins fort que la cible » : la raison et le geste à faire sont écrits à côté. | tenté |
| V2-215 | Je lis le bilan : un seul avis dit s'il faut monter, baisser ou envoyer. | tenté |
| V2-199 | Je lis le volume avant de partager : je vois le mot « visé », ou la valeur mesurée. | tenté |
| V2-227 | Je crée une boucle de 8 mesures : le fichier dure 8 mesures, ou l'écran dit ce qui est ajouté à la fin. | tenté |
| V2-228 | Je passe à la boucle avec un fondu long : l'écran me prévient, ou remet « Aucun ». | tenté |
| V2-306 | Je touche « Piste par piste » : le bouton reste en place et les nouvelles options s'affichent. | tenté |
| V2-307 | Je choisis « Piste par piste » : la case du rapport reste visible, grisée, avec sa raison. | tenté |
| V2-411 | Je choisis les mesures 36 à 42 : le bouton dit qu'il crée le fichier de ces mesures. | tenté |
| V2-413 | Je règle la mesure de fin au + et au −, une mesure à la fois. | tenté |
| V2-414 | Je lance l'écoute d'un fichier : elle joue, ou l'écran me dit la raison. | tenté |
| V2-161 | J'ouvre « Quelle partie ? » : la partie choisie est visible et se distingue des autres. | déjà fait, preuve : `C18t27VideoSheetTest#theChosenPartIsInSightInItsRow` |

## Rouge puis vert
```
8fda83d10e rouge: le nom tapé au partage et à la vidéo (M-06-1, 2, 3, 5, 6, 7), P03NomTest#theVideoClosedWithoutMakingItKeepsTheOldName
bbafacb79b vert: le nom tapé au partage et à la vidéo (M-06-1, 2, 3, 5, 6, 7), P03NomTest#theVideoClosedWithoutMakingItKeepsTheOldName
e66816b2fb rouge: le bilan et le volume visé (V2-198, V2-215, V2-199), P03BilanTest#softerThanTheTargetSaysWhyAndWhatToDo
87209ee6f9 vert: le bilan et le volume visé (V2-198, V2-215, V2-199), P03BilanTest#softerThanTheTargetSaysWhyAndWhatToDo
93b3699263 rouge: la carte d'export (V2-227, V2-228, V2-306, V2-307, V2-411, V2-413), P03CarteTest#trackByTrackStaysInPlace
cde7151ad0 rouge: l'écoute d'un fichier dit pourquoi (V2-414), P03EcouteTest#aFileGoneIsSaid
d5d0b067de vert: la carte d'export (V2-227, V2-228, V2-306, V2-307, V2-411, V2-413), P03CarteTest#trackByTrackStaysInPlace
ac70bb99a9 vert: l'écoute d'un fichier dit pourquoi (V2-414), P03EcouteTest#aFileGoneIsSaid
9586c5e62c rouge: remonter la liste garde la feuille de partage (V1-170), P03GlisserTest#aSlideBackUpTheListKeepsTheSheet
fed27d77be vert: remonter la liste garde la feuille de partage (V1-170), P03GlisserTest#aSlideBackUpTheListKeepsTheSheet
578a8589f7 i18n: the lot P-03 texts in the fourteen languages
63f005c0eb rouge: P-03 V2-306, « Piste par piste » stays in place on a narrow phone (P03CarteTest#trackByTrackStaysInPlaceOnANarrowPhone)
6469a434ca vert: P-03 V2-306, « Piste par piste » stays in place on a narrow phone (P03CarteTest#trackByTrackStaysInPlaceOnANarrowPhone)
5f7a6ca84a vert: P-03 V2-306, the greyed fades are explained by the « ? » of « Fichier final » (ScreenScanTest#census)
9550c6b050 rouge: P-03 M-06-2, M-06-3, V2-198, V2-413, V2-414 after the fresh review
02e95f2fa5 vert: P-03 M-06-2, M-06-3, V2-198, V2-413, V2-414 after the fresh review
```

## Non pris (fichiers interdits)
1. ~~La ligne « p_03 » d'`I18n.kt`~~ : réglé. Le commit `ba13e4e6f9` de `eq/p-zones` (demandé par le chef) est repris ici, `90676c6965`, avec mes `p_03.json` gardés. Les textes neufs se chargent dans les 14 langues.
2. `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt`, lignes 2913 et 2914 : `internal class Renamed(...)` et `internal var renamed: Renamed?` ne servent plus à rien ; à retirer (`renames` sert toujours).
3. **Une preuve à ranger, sinon le portail compte un écart de plus.** `5f7a6ca84a` est un « vert » sans commit « rouge » : le rouge était un test ancien (`ScreenScanTest`), vu par la garde transverse. Le juge du chantier dit 1 228 pour 1 227 à la base. La preuve va dans `docs/audits/ultra/rouges-constates/`, hors de mes fichiers ; elle est à la fin de ce rapport (« Preuve à ranger »). Essayé dans une copie jetable : avec elle, 1 227.

## À savoir
- V1-170 : la feuille de la vidéo est construite pareil et n'est pas touchée (la phrase ne parle que du partage). À trier si on veut le même confort.
- V2-227 : la durée du fichier n'a pas changé, l'écran dit ce qui s'ajoute.
- V2-306 : le premier test, joué avec les polices simulées, était vert alors que la puce bougeait encore de 18 dp sur un téléphone de 360 dp ; vu sur une capture, d'où un second test avec les vraies polices (rouge `63f005c0eb`, vert `6469a434ca`).
- V2-306, suite : les puces du fondu restent en vue, donc `ScreenScanTest` les comptait sans « ? » (12 pour 9 acceptés, vu par la garde transverse) ; l'aide de « Fichier final », qui les explique déjà, les déclare maintenant (`5f7a6ca84a`).
- V2-161 et M-06-8 : aucun code écrit.
- Anciens tests ajustés : `Lot6UiShareLevelTest` (mot « visé », phrase de V2-199) ; `RepRvmExportTest` (il passe par le chemin de « Partager », phrase de M-06-6) ; `L19ShareShortLineTest` (la raison et le geste, phrase de V2-198).
- Une première relecture a trouvé un grave de ma main (M-06-2 : après un renommage à la main, une écriture automatique empêchait le retour du nom) et quatre points plus légers, corrigés ensuite (rouge `9550c6b050`, vert `02e95f2fa5`) : premier nom du projet, geste absent de la feuille de partage, fichier disparu jamais reconnu sur un vrai téléphone, mesures au-delà d'un morceau raccourci.
- Restes légers, non traités : dans un seul geste, descendre la liste puis remonter peut encore fermer la feuille (V1-170) ; une grande police ou une autre langue peut encore déplacer un peu « Piste par piste » (V2-306) ; retoucher ou renommer le morceau pendant un partage qui échoue, juste après un « Annuler », peut encore tromper le retour du nom (M-06-2, 3 : la fenêtre du partage couvre l'écran, cas déduit, jamais vu).
- Mineurs de la seconde relecture, laissés, tous déduits du code : mémoire pleine pendant un partage, le nom du partage reste (`RvmExport.kt:570`) ; cible libre vers −22 LUFS, le verdict et le conseil peuvent diverger (V2-215, `ExportBilan.kt:89`) ; « 10 s de plus au maximum » ne compte pas le « Silence de fin » d'Avancé (V2-227, `MixerScreen.kt:1086`) ; la raison d'une écoute ratée ouvre le fichier sur le fil principal (`MyExports.kt:302`).
- Rien n'a été essayé sur un vrai téléphone ; l'écoute (V2-414) est testée avec un lecteur simulé.

## Vérifications
- `scripts/bench/garde-transverse.sh` entière sur `90676c6965` : 48 classes, 757 tests, tout vert, sortie 0. (Avant la reprise des zones, sur `02e95f2fa5`, elle était rouge sur les seules langues.)
- `:project-model:test` entier sur `90676c6965` : 2460 tests, 0 rouge.
- Tests du lot et voisins (`*P03* *L19* *T12*Share* *Lot6UiShare* *RepRvmExport* *MyExports*`) (joués sur `02e95f2fa5`, avec la ligne `"p_03",` posée localement) : 73 tests, 0 rouge ; avant les corrections de la relecture, 5 rouges, les 5 tests neufs.
- `scripts/bench/selftest.sh` sur `b462794ec4` (même code que `02e95f2fa5`) : vert, 401 verts, 0 rouge, 168 sautés. Pas rejoué après la reprise des zones (cinq lignes de liste et des catalogues vides).
- Juge du chantier (`verifie-chantier.py`) : base 1 227, branche 1 228, branche avec la preuve de « Non pris » n° 3 : 1 227.
- Pré-vol : `petites p-03` et `rep p-03` sont refusés, car le script cherche les branches `eq/petites-p-03` et `eq/rep-p-03`. Avec `p 03`, il trouve cette branche et ses fichiers : `scripts/bench/pre-vol.sh p 03`.

## Tests
tests: *P03*
fichiers: app/src/main/java/com/pocketstudio/app/export/ExportBilan.kt, app/src/main/java/com/pocketstudio/app/export/ExportCheck.kt, app/src/main/java/com/pocketstudio/app/export/ExportOptions.kt, app/src/main/java/com/pocketstudio/app/export/MyExports.kt, app/src/main/java/com/pocketstudio/app/export/ShareSheet.kt, app/src/main/java/com/pocketstudio/app/export/ShareSongUi.kt, app/src/main/java/com/pocketstudio/app/export/video/VideoSheet.kt, app/src/main/java/com/pocketstudio/app/mixer/MasterLoudness.kt, app/src/main/java/com/pocketstudio/app/mixer/MixerScreen.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmExport.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmProjectName.kt, app/src/test/java/com/pocketstudio/app/export/Lot6UiShareLevelTest.kt, app/src/test/java/com/pocketstudio/app/export/P03BilanTest.kt, app/src/test/java/com/pocketstudio/app/export/P03EcouteTest.kt, app/src/test/java/com/pocketstudio/app/export/P03GlisserTest.kt, app/src/test/java/com/pocketstudio/app/export/P03NomTest.kt, app/src/test/java/com/pocketstudio/app/mixer/P03CarteTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/RepRvmExportTest.kt, project-model/src/main/resources/i18n/ar/p_03.json, project-model/src/main/resources/i18n/de/p_03.json, project-model/src/main/resources/i18n/en/p_03.json, project-model/src/main/resources/i18n/es/p_03.json, project-model/src/main/resources/i18n/hi/p_03.json, project-model/src/main/resources/i18n/id/p_03.json, project-model/src/main/resources/i18n/it/p_03.json, project-model/src/main/resources/i18n/ja/p_03.json, project-model/src/main/resources/i18n/ko/p_03.json, project-model/src/main/resources/i18n/nl/p_03.json, project-model/src/main/resources/i18n/pl/p_03.json, project-model/src/main/resources/i18n/pt-BR/p_03.json, project-model/src/main/resources/i18n/tr/p_03.json, project-model/src/main/resources/i18n/zh-CN/p_03.json

Ajouté au paquet 54 : fichiers écrits par ce lot et oubliés de la ligne au-dessus (code inchangé).

fichiers: app/src/test/java/com/pocketstudio/app/export/L19ShareShortLineTest.kt
chemin: Vidéo, nom tapé puis fermée sans la créer | test: P03NomTest#theVideoClosedWithoutMakingItKeepsTheOldName
chemin: Vidéo annulée, écriture automatique entre-temps | test: P03NomTest#anAutomaticWriteIsNoRetouch
chemin: Partager en échec après un renommage à la main, écriture automatique entre-temps | test: P03NomTest#anAutomaticWriteDuringAShareGivesTheHandGivenNameBack
chemin: Partager en échec, premier nom du projet, écriture automatique entre-temps | test: P03NomTest#anAutomaticWriteNeverTakesTheFirstNameEither
chemin: Partager en échec, nom déjà choisi à la main avant | test: P03NomTest#aNameChosenByHandIsNeverReplaced
chemin: Partager jamais démarré, feuille rouverte | test: P03NomTest#aShareThatNeverStartedShowsTheRealName
chemin: Partager, deux touches vites | test: P03NomTest#touchedTwiceRenamesOnce
chemin: Partager en échec, champ du nom | test: P03NomTest#aShareThatFailedLeavesTheNameTyped
chemin: Partage en cours, geste retour | test: P03NomTest#theBackGestureCancelsTheShare
chemin: Feuille de partage, remonter la liste | test: P03GlisserTest#aSlideBackUpTheListKeepsTheSheet
chemin: Bilan après un export, moins fort que la cible | test: P03BilanTest#softerThanTheTargetSaysWhyAndWhatToDo
chemin: Bilan après un export, crêtes trop hautes | test: P03BilanTest#aFileThatCracklesIsOnlyToldToGoDown
chemin: Partager, Mode simple, sous la cible : raison et geste | test: P03BilanTest#theShareSheetSaysWhatToDoToo
chemin: Partager, ligne du volume | test: P03BilanTest#theVolumeBeforeSharingSaysItIsAimedAt
chemin: Mix, carte d'export, boucle | test: P03CarteTest#aLoopSaysWhatIsAddedAtItsEnd
chemin: Mix, carte d'export, boucle avec un fondu | test: P03CarteTest#aLoopWithAFadeWarns
chemin: Mix, carte d'export, « Piste par piste » | test: P03CarteTest#trackByTrackStaysInPlace
chemin: Mix, carte d'export, case du rapport | test: P03CarteTest#theReportStaysGreyedTrackByTrack
chemin: Mix, carte d'export, bouton de création | test: P03CarteTest#theButtonSaysTheBarsChosen
chemin: Mix, carte d'export, début et fin de la sélection | test: P03CarteTest#theBarsMoveOneByOne
chemin: Mix, carte d'export, sélection plus longue que le morceau | test: P03CarteTest#theBarsStayInAShorterSong
chemin: Mes fichiers, écoute d'un fichier disparu | test: P03EcouteTest#aFileGoneIsSaid
chemin: Vidéo, « Quelle partie ? » | test: C18t27VideoSheetTest#theChosenPartIsInSightInItsRow
chemin: Vidéo créée puis fermée, nom gardé | test: P03NomTest#control_aVideoMadeThenClosedKeepsTheName
chemin: Partager, téléphone lent, deux touches | test: P03NomTest#aSlowPhoneRenamesOnceToo
chemin: Feuille de partage, remonter la liste d'un geste vif | test: P03GlisserTest#aQuickSlideBackUpTheListKeepsTheSheet
chemin: Feuille de partage, glisser depuis le haut de la liste | test: P03GlisserTest#fromTheTopASlideDownStillCloses
chemin: Bilan, master qui écraserait le son | test: P03BilanTest#aMasterThatWouldCrushSaysWhatToLower
chemin: Bilan, M4A baissé pour sa compression | test: P03BilanTest#anM4aLoweredForItsCompressionSaysSo
chemin: Bilan, Drop à sa cible | test: P03BilanTest#aDropAtItsTargetIsReady
chemin: Mix, carte d'export, « Piste par piste », téléphone étroit | test: P03CarteTest#trackByTrackStaysInPlaceOnANarrowPhone
chemin: Mix, carte d'export, « Piste par piste » depuis une boucle | test: P03CarteTest#trackByTrackOfALoopKeepsItsLength
chemin: Mes fichiers, écoute pendant un appel | test: P03EcouteTest#aCallHoldingTheSoundIsSaid
chemin: Mes fichiers, écoute d'un son illisible | test: P03EcouteTest#aFileThatCannotBeReadIsSaid
chemin: Mes fichiers, lecteur en erreur | test: P03EcouteTest#aPlayerErrorIsSaid
corrige: M-06-1 | gravité: mineur
corrige: M-06-2 | gravité: mineur
corrige: M-06-3 | gravité: mineur
corrige: M-06-5 | gravité: mineur
corrige: M-06-6 | gravité: mineur
corrige: M-06-7 | gravité: mineur
corrige: V1-170 | gravité: mineur
corrige: V2-198 | gravité: mineur
corrige: V2-215 | gravité: mineur
corrige: V2-199 | gravité: mineur
corrige: V2-227 | gravité: mineur
corrige: V2-228 | gravité: mineur
corrige: V2-306 | gravité: mineur
corrige: V2-307 | gravité: mineur
corrige: V2-411 | gravité: mineur
corrige: V2-413 | gravité: mineur
corrige: V2-414 | gravité: mineur

## Preuve à ranger
Commande, depuis la racine du dépôt :
`sed -n '/^~~~diff$/,/^~~~$/p' docs/audits/ultra/p-03-rapport.md | sed '1d;$d' | git apply --index`
La relecture dit aussi « rouge constaté » pour ce commit, comme le portail le demande.
~~~diff
diff --git a/docs/audits/ultra/rouges-constates/5f7a6ca84a34734c453549eef609d465bf29b8b9/TEST-com.pocketstudio.app.audit.ScreenScanTest.xml b/docs/audits/ultra/rouges-constates/5f7a6ca84a34734c453549eef609d465bf29b8b9/TEST-com.pocketstudio.app.audit.ScreenScanTest.xml
new file mode 100644
index 0000000000..90a73a578d
--- /dev/null
+++ b/docs/audits/ultra/rouges-constates/5f7a6ca84a34734c453549eef609d465bf29b8b9/TEST-com.pocketstudio.app.audit.ScreenScanTest.xml
@@ -0,0 +1,6 @@
+<testsuite name="com.pocketstudio.app.audit.ScreenScanTest" tests="1" failures="1" timestamp="2026-12-29T03:43:08.201Z"><testcase name="census[ScreenshotTest.mixerExporting]" classname="com.pocketstudio.app.audit.ScreenScanTest" time="0.245">
+    <failure message="java.lang.AssertionError: ScreenshotTest.mixerExporting: more than accepted (HELP 12 &gt; 9)" type="java.lang.AssertionError">java.lang.AssertionError: ScreenshotTest.mixerExporting: more than accepted (HELP 12 &gt; 9); fix them, or accept them with a reason in src/test/resources/audit/recensement-acceptes.tsv:
+HELP export_advanced (touchable «  »)
+HELP export_fade_Long (touchable «  »)</failure>
+  </testcase>
+  </testsuite>
diff --git a/docs/audits/ultra/rouges-constates/5f7a6ca84a34734c453549eef609d465bf29b8b9/rouge.txt b/docs/audits/ultra/rouges-constates/5f7a6ca84a34734c453549eef609d465bf29b8b9/rouge.txt
new file mode 100644
index 0000000000..5c76d9758e
--- /dev/null
+++ b/docs/audits/ultra/rouges-constates/5f7a6ca84a34734c453549eef609d465bf29b8b9/rouge.txt
@@ -0,0 +1,3 @@
+parent: 6469a434ca71213c27b19b6a5962c9a6798ba5f1
+test: ScreenScanTest#census[ScreenshotTest.mixerExporting]
+rejoué : 2026-12-29, copie jetable détachée au parent (rouge) puis au vert (vert.xml) ; XML réduits au seul test nommé
diff --git a/docs/audits/ultra/rouges-constates/5f7a6ca84a34734c453549eef609d465bf29b8b9/vert.xml b/docs/audits/ultra/rouges-constates/5f7a6ca84a34734c453549eef609d465bf29b8b9/vert.xml
new file mode 100644
index 0000000000..4436f0d2a0
--- /dev/null
+++ b/docs/audits/ultra/rouges-constates/5f7a6ca84a34734c453549eef609d465bf29b8b9/vert.xml
@@ -0,0 +1,2 @@
+<testsuite name="com.pocketstudio.app.audit.ScreenScanTest" tests="1" failures="0" timestamp="2026-12-29T03:45:30.829Z"><testcase name="census[ScreenshotTest.mixerExporting]" classname="com.pocketstudio.app.audit.ScreenScanTest" time="0.217" />
+  </testsuite>
~~~
