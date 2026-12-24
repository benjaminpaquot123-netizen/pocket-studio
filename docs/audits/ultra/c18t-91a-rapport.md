# C18T-91A : rapport

Branche `eq/c18t-91a`, partie de la tête finie de C18T-74 (`f952d23f1b`). Rouge : `f25a4197b`, `5ba17920e`, `16dbfd822`, `ba6fa3647`, `9871ce73f`, `136f55722`, `9a9d761e1`. Vert : `0d014bf53`, `c55184f2c`, `8bcf982df`, `014c815f9`, `ee2fa1244`, `0b6a30205`, `d54eca1e3`. État des 8 points : « tenté » ; C18-rythme-238 et 291 sont « en partie », le reste passe par `RhythmViewModel.kt` (lignes plus bas). La branche contient aussi deux fusions de l'intégration : `6bf8ccfdd` (deux fichiers de textes du chef) et `3f6e6ce05` (paquet 51 : banc, CI et textes, rien dans l'appli ni le modèle). Aucun « déjà fait » : les tests des six points AIL étaient rouges au départ.

## Ce qui change
- Une note de batterie qu'aucun pad ne joue est comme absente du fichier : elle ne rallonge plus la boucle, ne laisse pas de mesure vide devant, et un fichier qui n'a que celles-là laisse le beat en place (AIL-31). Gravité : moyen, pas grave, car « Annuler » rend en une fois le beat qu'un import a remplacé. Joué sur l'ancien code avec un fichier de batterie ordinaire ; déduit pour un fichier sans pad, qui passe par le même geste.
- Un beat swingué exporté depuis ce lot puis réimporté revient sur ses pas, à tous les swings du réglage, et les mélodies avec lui, sauf un coup très décalé (voir les limites) (AIL-07). L'export écrit pour cela son swing dans le fichier, dans un événement que seule l'appli lit ; le temps des notes exportées ne change pas.
- Une note peut dépasser la fin de la boucle d'un temps, ou d'un quart de la boucle, sans l'allonger : un glissé, un dernier accord qui traîne (AIL-08).
- Toutes les parties d'un fichier prennent la même boucle, la plus longue : une piste qui ne joue qu'à la première mesure n'est plus répétée à chaque mesure (AIL-09).
- Dans un fichier exporté depuis ce lot, un roulement réimporté ne laisse qu'un coup, sur son pas, même joué un peu en retard ; un coup en avance juste après garde le sien (AIL-30). Le roulement lui-même n'est pas recréé, comme avant. Les autres fichiers gardent l'arrondi d'avant.
- Une première note jouée moins d'un quart de pas avant la mesure commence la boucle sur cette mesure (AIL-32).
- `MidiFile.importCounted` rend le projet et le compte de ce qui est resté dehors : notes au-delà de la boucle ou de la place d'un clip, canaux sans piste libre, notes de batterie sans pad (238, part du modèle). `importInto` rend le même projet qu'elle.
- En mode Pro, le panneau du son échantillonné et le bouton du kit disent « Batterie » ; en Mode simple, « Rythme » (291, part des deux panneaux). Deux textes neufs, dans les 14 langues, dans `c18t_91.json` (accord du chef) ; 91B complète ce fichier.

## Lignes pour `RhythmViewModel.kt`, à poser par 91B
Essayées ici une fois, puis retirées : les 3 tests MIDI de `Cherche18RythmeLimitesTest` étaient alors verts. Sans elles, l'appli importe comme décrit mais ne dit pas ce qui est resté dehors (238), et le message du kit dit toujours « Rythme » (291).

```diff
diff --git a/app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt b/app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt
index 71fa4f12c..e946306db 100644
--- a/app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt
+++ b/app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt
@@ -8255,7 +8255,10 @@ class RhythmViewModel(app: Application) : AndroidViewModel(app) {
                     return@launch
                 }
                 android.widget.Toast.makeText(
-                    getApplication(), tr("Kit « %s » sur les pads : va dans Rythme (Annuler possible).", tr(kit.name)), android.widget.Toast.LENGTH_LONG,
+                    getApplication(),
+                    if (simpleMode()) tr("Kit « %s » sur les pads : va dans Rythme (Annuler possible).", tr(kit.name))
+                    else tr("Kit « %s » sur les pads : va dans Batterie (Annuler possible).", tr(kit.name)),
+                    android.widget.Toast.LENGTH_LONG,
                 ).show()
             } catch (e: kotlinx.coroutines.CancellationException) {
                 throw e
@@ -13583,8 +13586,11 @@ class RhythmViewModel(app: Application) : AndroidViewModel(app) {
                     com.pocketstudio.model.MidiFile.read(bytes)
                 }
                 if (content.notes.isEmpty()) throw UserMessage(tr("Aucune note dans ce fichier MIDI."))
+                var leftOut = com.pocketstudio.model.MidiFile.LeftOut()
                 session.edit { p ->
-                    val read = com.pocketstudio.model.MidiFile.importInto(p, content)
+                    val imported = com.pocketstudio.model.MidiFile.importCounted(p, content)
+                    leftOut = imported.leftOut
+                    val read = imported.project
                     // The melody goes on the track shown (AIL-01): the first one keeps its notes.
                     if (onto == 0 || content.notes.all { it.channel == com.pocketstudio.model.MidiFile.DRUM_CHANNEL }) read
                     else {
@@ -13595,6 +13601,12 @@ class RhythmViewModel(app: Application) : AndroidViewModel(app) {
                 }
                 syncEngine()
                 AppLog.add("Import MIDI : ${content.notes.size} notes")
+                if (leftOut.any) _notice.value = listOfNotNull(
+                    tr("Le fichier MIDI n'est pas entré en entier."),
+                    leftOut.notes.takeIf { it > 0 }?.let { tr("Notes en trop : %d.", it) },
+                    leftOut.channels.takeIf { it > 0 }?.let { tr("Canaux sans piste libre : %d.", it) },
+                    leftOut.drumsWithoutPad.takeIf { it > 0 }?.let { tr("Notes de batterie sans pad : %d.", it) },
+                ).joinToString(" ")
                 _transcription.value = SampleTask.Idle
             } catch (e: Exception) {
                 _transcription.value = SampleTask.Failed(if (e is UserMessage) e.message!! else tr("Ce fichier MIDI n'a pas pu être lu (%s).", e.message))
```

91B ajoute aussi ces 5 textes à `c18t_91.json`, dans les 14 langues : « Le fichier MIDI n'est pas entré en entier. », « Notes en trop : %d. », « Canaux sans piste libre : %d. », « Notes de batterie sans pad : %d. », « Kit « %s » sur les pads : va dans Batterie (Annuler possible). ».

## Limites et restes, non pris
- gêne, vient de ce lot : dans un fichier de l'appli, un coup joué très en avance (à swing 0, 30 ms à 120 BPM juste après un roulement en ×4, 15 ms après un ×8 ; ou entre deux coups voisins, l'un en retard, l'autre en avance, à swing nul ou faible) peut tomber exactement où tomberait un coup du roulement ; il est alors pris pour lui et perdu. Des coups fondus sur un même pas ne sont pas comptés dans « laissé dehors ». Ordre de grandeur, simulé avec de grands décalages : 0,1 coup perdu sur 16, contre 0 avant ; à la moitié de swing c'est l'inverse, 0 contre 4,8.
- gêne, vient de ce lot : à fort swing, un coup joué en avance sur un pas pair recule d'un pas (dès 20 ms à 0,75, 30 ms à 0,58, à 120 BPM) ; dans le fichier il est plus près du pas swingué d'avant. En échange, les beats swingués reviennent à leur place.
- gêne, déjà là : à fort swing, un coup en retard sur un pas impair avance d'un pas (dès 15 ms à 0,75), un roulement avec lui ; sur le dernier pas, la boucle gagne une mesure.
- gêne, vient de ce lot : un fichier de l'appli retouché dans un autre logiciel qui garde l'événement du swing voit ses notes de mélodie droites, placées dans un pas impair, ramenées au début du pas ; deux de même hauteur n'en font plus qu'une. Cas étroit.
- gêne, déjà là : un beat à la moitié de swing environ ou plus, exporté avant ce lot, n'a pas l'événement du swing ; il revient comme avant, avec ses pas décalés. L'exporter de nouveau suffit.
- détail, déjà là : le roulement d'un fichier d'un autre logiciel, ou exporté avant ce lot, peut encore laisser un coup au pas suivant.
- détail : le réglage de swing du projet ne change pas à l'import ; un beat swingué revient droit si le projet est droit.
- détail : aucun vrai fichier d'un autre logiciel n'a été essayé, seulement des notes écrites comme eux les écrivent.
- Non pris : tous les autres points de la fiche 91 (91B).

## Clés orphelines
Aucune : les anciens textes servent encore en Mode simple.

## Tests (code `d54eca1e37`)
- `:project-model:test` entier : 2138 tests, 1 rouge hérité, `I18nCatalogTest#noTranslationIsLeftUnused` (6 traductions que les lots d'avant n'emploient plus, aucune de ce lot).
- Appli, `C18t91a*`, les anciens tests des fichiers touchés et « À garder verts » : 205 tests, 0 rouge.
- `garde-transverse.sh` : 48 classes, 757 tests de l'appli verts ; côté langues, le même rouge hérité.
- Self-test du banc : vert, 401 verts, 0 rouge, 0 en quarantaine, 168 sautés.
- Tous les tests ci-dessus ont été joués avant la fusion du paquet 51. Après elle, rejoués et verts : `test_lots_ouverts.sh`, `test_pre_vol.sh`, `test_controles_parts.py` ; le self-test et les tests de l'appli n'ont pas été rejoués.
- Rouge d'abord : chaque test neuf d'un défaut a été vu rouge avant sa réparation ; les témoins et `C18t91aMidiUndoTest` (gravité d'AIL-31) étaient verts d'emblée.
- Aucun ancien test ne demandait un des défauts ; aucun n'a été changé.
- Les deux panneaux regardés en capture, écran entier, en Pro, en Mode simple et en gros caractères : bons noms, rien de coupé ; aucune capture commitée.

tests: *C18t91aPadsNameTest, *C18t91aMidiUndoTest
fichiers: app/src/main/java/com/pocketstudio/app/instruments/InstrumentPanel.kt, app/src/main/java/com/pocketstudio/app/instruments/SampledPanel.kt, app/src/test/java/com/pocketstudio/app/instruments/C18t91aPadsNameTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t91aMidiUndoTest.kt, project-model/src/main/kotlin/com/pocketstudio/model/MidiFile.kt, project-model/src/main/resources/i18n/ar/c18t_91.json, project-model/src/main/resources/i18n/de/c18t_91.json, project-model/src/main/resources/i18n/en/c18t_91.json, project-model/src/main/resources/i18n/es/c18t_91.json, project-model/src/main/resources/i18n/hi/c18t_91.json, project-model/src/main/resources/i18n/id/c18t_91.json, project-model/src/main/resources/i18n/it/c18t_91.json, project-model/src/main/resources/i18n/ja/c18t_91.json, project-model/src/main/resources/i18n/ko/c18t_91.json, project-model/src/main/resources/i18n/nl/c18t_91.json, project-model/src/main/resources/i18n/pl/c18t_91.json, project-model/src/main/resources/i18n/pt-BR/c18t_91.json, project-model/src/main/resources/i18n/tr/c18t_91.json, project-model/src/main/resources/i18n/zh-CN/c18t_91.json, project-model/src/test/kotlin/com/pocketstudio/model/C18t91aMidiImportTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/C18t91aMidiLeftOutTest.kt, docs/decisions/c18t-91a.md, docs/audits/ultra/c18t-91a-rapport.md, docs/audits/ultra/c18t-91a-relecture.md
chemin: Instruments, son échantillonné, mode Pro | test: C18t91aPadsNameTest#theSampledSoundPanelOfTheModeProNamesBatterie
chemin: Instruments, son échantillonné, Mode simple | test: C18t91aPadsNameTest#control_theSampledSoundPanelOfTheModeSimpleNamesRythme
chemin: Instruments, bouton du kit, mode Pro | test: C18t91aPadsNameTest#theKitButtonOfTheModeProNamesBatterie
chemin: Instruments, bouton du kit, Mode simple | test: C18t91aPadsNameTest#control_theKitButtonOfTheModeSimpleNamesRythme
chemin: Import d'un fichier MIDI, puis Annuler | test: C18t91aMidiUndoTest#annulerGivesBackTheBeatAMidiFileReplaced
corrige: AIL-31 | gravité: moyen
corrige: AIL-07 | gravité: moyen
corrige: AIL-08 | gravité: moyen
corrige: AIL-09 | gravité: moyen
corrige: AIL-30 | gravité: mineur
corrige: AIL-32 | gravité: mineur
corrige: C18-rythme-238 | gravité: moyen
corrige: C18-rythme-291 | gravité: mineur
