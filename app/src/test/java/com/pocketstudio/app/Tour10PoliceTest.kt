package com.pocketstudio.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.audit.CutWords
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 10, lot T10-POLICE: the phone's font at 130 % (and the interface at 130 %), in French and in Dutch; each test is
 * one acceptance phrase of the tri, read on Compose's own text layout (lines, « … », a word split, sizes, bounds).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h2400dp-xxhdpi")
class Tour10PoliceTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tearDown() {
        I18n.lang = Lang.FR
        RuntimeEnvironment.setFontScale(1f)
    }

    private val langs = listOf(Lang.FR, Lang.NL)

    /** What [show] draws: one content for the whole test (a rule sets its content once), switched in place. */
    private val shown = androidx.compose.runtime.mutableStateOf<Triple<Lang, Float, @Composable () -> Unit>?>(null)

    /** The phone's font size: 130 % unless a test shows the « Taille 130 % » screens at the phone's own font. */
    private val font = androidx.compose.runtime.mutableFloatStateOf(1.3f)

    /** [content] in [lang], the phone's font at [fontScale] and the interface at [ui]. */

    private fun show(lang: Lang, ui: Float = 1f, fontScale: Float = 1.3f, content: @Composable () -> Unit) {
        font.floatValue = fontScale
        I18n.lang = lang
        val first = shown.value == null
        shown.value = Triple(lang, ui, content)
        if (first) {
            RuntimeEnvironment.setFontScale(1.3f)
            compose.setContent {
                val (l, scale, body) = shown.value ?: return@setContent
                I18n.lang = l
                val d = androidx.compose.ui.platform.LocalDensity.current
                key(l, scale, body, font.floatValue) {
                  androidx.compose.runtime.CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides androidx.compose.ui.unit.Density(d.density, font.floatValue)) {
                    com.pocketstudio.app.ui.UiScaled(scale) {
                        PocketStudioTheme { Box(Modifier.fillMaxSize().background(Neon.Background)) { body() } }
                    }
                  }
                }
            }
        }
        compose.waitForIdle()
    }

    private fun texts(tag: String): List<SemanticsNode> =
        compose.onAllNodes(hasAnyAncestor(hasTestTag(tag)) and SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
            .fetchSemanticsNodes(atLeastOneRootRequired = false)

    private fun layout(n: SemanticsNode): TextLayoutResult =
        ArrayList<TextLayoutResult>().also { n.config[SemanticsActions.GetTextLayoutResult].action?.invoke(it) }.first()

    private fun textOf(n: SemanticsNode) = n.config[SemanticsProperties.Text].joinToString(" ") { it.text }

    private fun bounds(tag: String): Rect = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    private fun cuts(root: String, any: (String) -> Boolean) = CutWords.under(compose, root).filter { c -> c.tags.any(any) }

    @Composable
    private fun audioScreen(recording: Boolean) {
        val tracks = listOf(
            com.pocketstudio.model.AudioTrack(0, "Voix", 1, com.pocketstudio.model.AudioClip("v.wav", "Prise 21:14", 7.6, loopSteps = 64)),
            com.pocketstudio.model.AudioTrack(1, "Guitare", 3),
        )
        com.pocketstudio.app.audiotracks.AudioTracksScreen(
            com.pocketstudio.app.audiotracks.AudioTracksUi(
                tracks,
                recording = if (recording) com.pocketstudio.app.rhythm.AudioRecordingUi(1, waiting = false, seconds = 4f, level = 0.2f) else null,
                info = mapOf("v.wav" to com.pocketstudio.app.rhythm.SampleInfo(7.6, FloatArray(0))),
                sceneTitle = "B · Couplet",
                listening = com.pocketstudio.app.audio.Listening.Wired,
                monitor = true,
            ),
            com.pocketstudio.app.audiotracks.AudioTracksActions(),
        )
    }

    /**
     * G-1 « je lis −50, −5, +5, +50 sur une ligne, dans quatre boutons de même taille »; on the same screen « Stop en
     * bewaar » on one line and « Annuleren » whole.
     */
    @Test
    fun g1_theFourNudgesStandOnOneLineInFourButtonsOfOneSize() {
        val problems = ArrayList<String>()
        for (ui in listOf(1f, 1.3f)) for (l in langs) {
            show(l, ui) { audioScreen(recording = false) }
            val tags = listOf("audio_much_earlier_0", "audio_earlier_0", "audio_later_0", "audio_much_later_0")
            for (t in tags) texts(t).forEach { n -> if (layout(n).lineCount != 1) problems += "$ui ${l.code} $t: « ${textOf(n)} » on ${layout(n).lineCount} lines" }
            tags.forEach { t -> cuts(t) { it == t }.forEach { problems += "$ui ${l.code}: $it" } }
            val sizes = tags.map { bounds(it) }
            // One pixel apart at most: four weights share the row's pixels, one of them gets the odd one.
            val spread = { v: List<Float> -> v.max() - v.min() }
            if (spread(sizes.map { it.height }) > 1.5f || spread(sizes.map { it.width }) > 1.5f)
                problems += "$ui ${l.code}: nudges ${sizes.map { "${it.width}x${it.height}" }}"
            show(l, ui) { audioScreen(recording = true) }
            for (t in listOf("audio_stop", "audio_cancel")) {
                texts(t).forEach { n -> if (layout(n).lineCount != 1) problems += "$ui ${l.code} $t: « ${textOf(n)} » on ${layout(n).lineCount} lines" }
                cuts(t) { it == t }.forEach { problems += "$ui ${l.code}: $it" }
            }
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    /** mo23 (M10) « Geluidsbestand » the same size as « Nieuwe opname ». */
    @Test
    fun mo23_aSoundFileReadsAsBigAsANewTake() {
        val problems = ArrayList<String>()
        for (ui in listOf(1f, 1.3f)) for (l in langs) {
            show(l, ui) { audioScreen(recording = false) }
            val rec = texts("audio_record_0").map { layout(it).layoutInput.style.fontSize }
            val file = texts("audio_import_0").map { layout(it).layoutInput.style.fontSize }
            if (rec.isEmpty() || file.isEmpty() || rec.first() != file.first()) problems += "$ui ${l.code}: record $rec, file $file"
            cuts("audio_import_0") { it == "audio_import_0" }.forEach { problems += "$ui ${l.code}: $it" }
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    /** A4-L10 « Mezelf horen in de koptelefoon » fits its button with air. */
    @Test
    fun a4l10_hearMyselfFitsItsButton() {
        val problems = ArrayList<String>()
        for (ui in listOf(1f, 1.3f)) for (l in langs) {
            show(l, ui) { audioScreen(recording = true) }
            val chip = bounds("audio_monitor")
            texts("audio_monitor").forEach { n ->
                val b = n.boundsInRoot
                val air = 4.dp.value * compose.density.density
                if (b.top < chip.top + air || b.bottom > chip.bottom - air) problems += "$ui ${l.code}: « ${textOf(n)} » $b in its chip $chip"
            }
            cuts("audio_monitor") { it == "audio_monitor" }.forEach { problems += "$ui ${l.code}: $it" }
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    /** G-4 « Générer » and « De l'appareil » in Live > Pads, no word cut. */
    @Test
    fun g4_generateAndFromTheDeviceAreWhole() {
        val problems = ArrayList<String>()
        val clip = { n: String, b: Int -> com.pocketstudio.model.LiveClip("x.wav", n, b) }
        val pads = com.pocketstudio.model.LivePads(8).with(0, clip("Kick 909", 1)).with(1, clip("Charley", 2))
        for ((ui, fs) in listOf(1.3f to 1f, 1f to 1.3f, 1.3f to 1.3f)) for (l in langs) {
            show(l, ui, fs) {
                Column(Modifier.padding(12.dp)) {
                    com.pocketstudio.app.session.LivePadsCard(
                        com.pocketstudio.app.session.LivePadsUi(pads, List(8) { 0 }, editing = 1, drumSounds = listOf(0 to "Kick importé", 3 to "Snare")),
                        com.pocketstudio.app.session.LivePadsActions(),
                    )
                }
            }
            for (t in listOf("live_generate", "live_import")) {
                texts(t).forEach { n -> if (layout(n).lineCount != 1) problems += "$ui ${l.code} $t: « ${textOf(n)} » on ${layout(n).lineCount} lines" }
                cuts(t) { it == t }.forEach { problems += "$ui ${l.code}: $it" }
            }
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    private fun hint(learning: Int? = null): com.pocketstudio.app.midi.KnobHint {
        val p = com.pocketstudio.model.Project()
        val slots = com.pocketstudio.app.midi.KnobPages.slots(com.pocketstudio.app.midi.KnobScreen.Acide, p, 0, com.pocketstudio.app.ui.mixerStrips(p))
        return com.pocketstudio.app.midi.KnobHint(
            com.pocketstudio.app.midi.KnobScreen.Acide, slots,
            slots.map { com.pocketstudio.app.midi.KnobPages.valueOf(it.target, p, com.pocketstudio.app.midi.LiveKnobs()) },
            ccs = listOf(74, 71, 76, 77, 93, 18, 19, 16), touched = 0, turn = 1, learning = learning, device = "Arturia MiniLab 3",
        )
    }

    /** mo19 (M6) on « Boutons · Acid 303 » at a large font: « Résonance », « Enveloppe », « Saturation » read in full. */
    @Test
    fun mo19_theAcidKnobsNamesReadInFull() {
        val problems = ArrayList<String>()
        for (ui in listOf(1f, 1.3f)) for (l in langs) {
            show(l, ui) { com.pocketstudio.app.midi.KnobHintBar(hint(), open = {}) }
            cuts("knob_hint") { it.startsWith("knob_cell_") }.forEach { problems += "$ui ${l.code}: $it" }
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    /** T16 « Sur tablette, dans Apprendre MIDI, les boutons Changer sont alignés en colonne. » */
    @Config(qualifiers = "w800dp-h1280dp-hdpi")
    @Test
    fun t16_theChangeButtonsStandInOneColumn() {
        val problems = ArrayList<String>()
        for (ui in listOf(1f, 1.3f)) for (l in langs) {
            show(l, ui) {
                com.pocketstudio.app.midi.KnobPanel(
                    hint(learning = 2), emptyList(), enabled = true, com.pocketstudio.app.midi.KnobPanelActions(), Modifier.background(Neon.Surface),
                )
            }
            val lefts = compose.onAllNodes(SemanticsMatcher("knob_change") { n ->
                n.config.getOrElseNullable(SemanticsProperties.TestTag) { null }?.startsWith("knob_change_") == true
            }, useUnmergedTree = true).fetchSemanticsNodes().filter { it.boundsInRoot.width > 0f }.map { Math.round(it.boundsInRoot.left) }
            if (lefts.size < 2 || lefts.distinct().size != 1) problems += "$ui ${l.code}: « Changer » at x $lefts"
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    /** mo21 (M8) in nl « Changer le son »: « Ingebouwde geluiden » and « Andere kitgeluiden » with no cut. */
    @Test
    fun mo21_theKitFoldersReadWhole() {
        val problems = ArrayList<String>()
        val style = com.pocketstudio.model.StarterWizard.STYLES.first { it.packs.isNotEmpty() }
        val index = com.pocketstudio.model.PackIndex(style.packs.map { com.pocketstudio.model.PackEntry(it, "Pack $it", "$it.zip", "a".repeat(64), 1_200_000, 60) })
        for (ui in listOf(1f, 1.3f)) for (l in langs) {
            show(l, ui) {
                com.pocketstudio.app.library.LibraryScreen(
                    com.pocketstudio.app.library.LibraryUi(com.pocketstudio.app.library.PacksUi(com.pocketstudio.app.library.IndexState.Ready(index)), target = "le pad 1 (Kick)", styleId = style.id),
                    com.pocketstudio.app.library.LibraryActions(),
                )
            }
            for (f in listOf(com.pocketstudio.app.library.KIT_FAMILY, com.pocketstudio.app.library.KIT_OTHER_FAMILY)) {
                val t = "library_folder_$f"
                cuts(t) { it == t }.forEach { problems += "$ui ${l.code}: $it" }
            }
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    /** T3 « Sur tablette, dans la recherche de sons, le nom "Claquement de doigts 1" se lit en entier. » */
    @Config(qualifiers = "w600dp-h1006dp-tvdpi")
    @Test
    fun t3_aFoundSoundsNameReadsWholeOnATablet() {
        val e = { id: String, name: String -> com.pocketstudio.model.PackEntry(id, name, "$id.zip", "a".repeat(64), 1_000_000, 100, 1, "sons-packs-5") }
        val index = com.pocketstudio.model.PackIndex(listOf(e("bruitages_maison", "Bruitages : maison et objets")))
        val foley = com.pocketstudio.model.PackManifest("bruitages_maison", "Bruitages : maison et objets", "Bruitages", 120.0, listOf(
            com.pocketstudio.model.PackSound("clap_doigts_01.flac", "clap", "Claquement de doigts 1", listOf("doigts", "snap")),
            com.pocketstudio.model.PackSound("clap_doigts_02.flac", "clap", "Claquement de doigts 2", listOf("doigts", "snap")),
        ))
        val problems = ArrayList<String>()
        for (l in langs) {
            show(l) {
                com.pocketstudio.app.library.LibraryScreen(
                    com.pocketstudio.app.library.LibraryUi(
                        com.pocketstudio.app.library.PacksUi(com.pocketstudio.app.library.IndexState.Ready(index), listOf(foley)), target = "le pad 1 (Kick)",
                    ),
                    com.pocketstudio.app.library.LibraryActions(),
                )
            }
            compose.onNodeWithTag("library_search").performTextInput("doigts")
            compose.waitForIdle()
            val names = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true).fetchSemanticsNodes()
                .filter { textOf(it).contains("doigts 1") }
            if (names.isEmpty()) problems += "${l.code}: no « Claquement de doigts 1 »"
            names.forEach { n ->
                if (!com.pocketstudio.ui.WholeWordsAutoSize.fits(layout(n), textOf(n)) || com.pocketstudio.ui.splitsAWord(layout(n), textOf(n)))
                    problems += "${l.code}: « ${textOf(n)} » cut (${layout(n).lineCount} lines, ${n.boundsInRoot})"
            }
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    /** A4-L4 each version fits in at most 3 lines next to « Ramener ». */
    @Test
    fun a4l4_eachVersionFitsInThreeLinesBesideBringBack() {
        val now = java.util.Calendar.getInstance().apply { set(2026, 9, 23, 14, 40) }.timeInMillis
        val parts = listOf(com.pocketstudio.model.SongPart(0, 2), com.pocketstudio.model.SongPart(1, 2), com.pocketstudio.model.SongPart(2))
        var p = com.pocketstudio.model.Project()
        p = p.copy(songVersions = listOf(
            com.pocketstudio.model.SongVersion(com.pocketstudio.model.SongVersion.BEFORE_TAKE, now - 120_000L, parts, scenes = p.scenes),
            com.pocketstudio.model.SongVersion(com.pocketstudio.model.SongVersion.RESTORE, now - 540_000L, parts.take(2), scenes = p.scenes),
        ))
        val problems = ArrayList<String>()
        for (ui in listOf(1f, 1.3f)) for (l in langs) {
            show(l, ui) {
                com.pocketstudio.app.record.SongVersionsContent(p, com.pocketstudio.app.record.versionRows(p, now), com.pocketstudio.app.record.SongVersionsActions())
            }
            for (i in 0..1) {
                val lines = texts("version_$i").filter { n -> CutWords.tags(n).none { it.startsWith("version_restore_") } }.sumOf { layout(it).lineCount }
                if (lines > 3) problems += "$ui ${l.code}: version $i on $lines lines"
                cuts("version_$i") { true }.forEach { problems += "$ui ${l.code}: $it" }
            }
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    /** The acid song's tracks, its drum sounds named as the app says them in plain words (« Grosse caisse studio »). */
    private fun drumsAsSaid(l: Lang): List<com.pocketstudio.app.ui.SimpleTrack> {
        val names = if (l == Lang.NL) listOf("Studiobasdrum", "Handgeklap", "Charley") else listOf("Grosse caisse studio", "Claquement de mains", "Charley")
        return com.pocketstudio.app.ui.simpleTracks(com.pocketstudio.app.nav.acidTechnoSong()).map { t ->
            if (t.pads.isEmpty()) t
            else com.pocketstudio.app.ui.SimpleTrack(
                t.key, t.ch, t.name, t.color, t.volume, t.mute, t.solo,
                t.pads.mapIndexed { i, p -> com.pocketstudio.app.ui.SimplePad(p.lane, names.getOrElse(i) { p.name }) }, t.deletable,
            )
        }
    }

    /** A4-L7 in the simple drums mix, lane names at normal size and in full, « Charl » not cut. */
    @Config(qualifiers = "w411dp-h914dp-xxhdpi")
    @Test
    fun a4l7_theDrumLanesNamesAreWholeAtTheirSize() {
        val problems = ArrayList<String>()
        val meters = FloatArray(NativeEngine.METERS)
        val loudness = FloatArray(NativeEngine.LOUDNESS) { NativeEngine.LOUDNESS_NONE }
        for ((ui, fs) in listOf(1.3f to 1f, 1f to 1f, 1f to 1.3f)) for (l in langs) {
            var normal = 0f
            show(l, ui, fs) {
                normal = MaterialTheme.typography.labelSmall.fontSize.value
                com.pocketstudio.app.mixer.SimpleMixScreen(
                    com.pocketstudio.app.mixer.SimpleMixUi("Acid techno", drumsAsSaid(l), emptyMap(), 0f, false, null, null),
                    { meters }, { loudness }, com.pocketstudio.app.mixer.SimpleMixActions(), words = { com.pocketstudio.app.mixer.OutputWords.GOOD },
                )
            }
            compose.onNodeWithTag("mix_drums_expand").performClick()
            compose.waitForIdle()
            val pads = compose.onAllNodes(SemanticsMatcher("pad") { n ->
                n.config.getOrElseNullable(SemanticsProperties.TestTag) { null }?.let { it.startsWith("mix_pad_") && !it.startsWith("mix_pad_alone_") } == true
            }, useUnmergedTree = true).fetchSemanticsNodes()
            if (pads.isEmpty()) problems += "$ui ${l.code}: no drum lane"
            for (pad in pads) {
                val tag = pad.config[SemanticsProperties.TestTag]
                val name = texts(tag).firstOrNull() ?: continue
                val size = layout(name).layoutInput.style.fontSize.value
                if (size < normal - 0.01f) problems += "$ui ${l.code} $tag: « ${textOf(name)} » at $size sp, not $normal"
            }
            cuts("simple_mix") { it.startsWith("mix_pad_") }.forEach { problems += "$ui ${l.code}: $it" }
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }
}
