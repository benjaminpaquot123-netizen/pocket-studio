package com.pocketstudio.app.session

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.core.graphics.ColorUtils
import com.pocketstudio.app.audit.LayoutScan
import com.pocketstudio.app.record.SongVersionsActions
import com.pocketstudio.app.record.SongVersionsContent
import com.pocketstudio.app.record.versionRows
import com.pocketstudio.app.ui.TempoActions
import com.pocketstudio.app.ui.TempoSheet
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.copySceneTo
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.SongVersion
import com.pocketstudio.model.TempoLead
import com.pocketstudio.model.partSteps
import com.pocketstudio.ui.ColorblindPalette
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.Palette
import com.pocketstudio.ui.Palettes
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** REV-L1155: « Textes lisibles (contraste AA) dans le Morceau et les dialogues, tous modes. » */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class RepMorceauContrastTest(private val mode: String) {
    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun modes() = listOf(arrayOf("Studio"), arrayOf("Dark"), arrayOf("Colorblind"))

        private const val OPAQUE = 0xFF000000.toInt()
    }

    @get:Rule
    val compose = createComposeRule()

    private val palette: Palette = when (mode) { "Dark" -> Palettes.Dark; "Colorblind" -> ColorblindPalette; else -> Palettes.Studio }

    private val song = Project(drums = DrumPattern().toggle(0, 0)).sanitized().copySceneTo(1)
        .copy(song = listOf(SongPart(0, 2), SongPart(1, 1), SongPart(0, 1, muted = setOf(SongPart.DRUMS))), songVersions = listOf(SongVersion(at = 1L, song = listOf(SongPart(0, 1))))).sanitized()

    private fun session(p: Project, playing: Boolean = false) = SessionScreenUi(
        scenes = List(Scene.MAX) { p.allScenes.getOrNull(it) }, current = p.scene, pending = if (playing) 1 else null, song = p.song,
        songIndex = if (playing) 0 else -1, playing = playing, tempoBpm = p.tempoBpm, beatsPerBar = p.beatsPerBar, upcoming = if (playing) 1 else -1,
        partSteps = p.song.map { p.partSteps(it) }, sheetOf = { partSheetUi(p, it) }, versions = p.songVersions.size, sceneInfo = "Copie de A",
        chords = listOf("A" to listOf("Do", "Sol"), "B" to listOf("La m", "Fa")),
    )

    private val rows = listOf(TimelineRow(SongPart.DRUMS, "Batterie", Color(0xFFFF9D3C)), TimelineRow(SongPart.ACID, "Acide", Color(0xFF7BE36B)), TimelineRow(SongPart.inst(0), "Notes", Color(0xFF5AB0FF)))

    private fun show(page: @Composable () -> Unit) {
        compose.setContent { PocketStudioTheme(palette) { Box(Modifier.fillMaxSize().background(Neon.Background)) { page() } } }
        settle()
    }

    private fun settle() {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
    }

    private fun reads(where: String) {
        val found = LayoutScan.scan(compose, compose.density.density, setOf(LayoutScan.Kind.CONTRAST)).map { "$mode, $where: $it" }.distinct()
        assertTrue(found.joinToString("\n"), found.isEmpty())
    }

    private fun touch(tag: String) {
        compose.onNodeWithTag(tag, useUnmergedTree = true).performClick()
        settle()
    }

    private fun structure(playing: Boolean) {
        show { SessionScreen(session(song, playing), SessionActions()) }
        reads("top")
        for (tag in listOf("song_add", "scene_0")) {
            compose.onAllNodesWithTag(tag, useUnmergedTree = true).onFirst().performScrollTo()
            settle()
            reads(tag)
        }
    }

    @Test fun theStructureReads() = structure(false)
    @Test fun theStructureReadsWhilePlaying() = structure(true)
    @Test fun anEmptySongReads() {
        show { SessionScreen(session(song.copy(song = emptyList())), SessionActions()) }
        reads("empty")
    }

    private fun timeline(playing: Boolean) = show {
        TimelineScreen(TimelineUi(song, rows, playing = playing, songIndex = if (playing) 0 else -1, upcoming = if (playing) 1 else -1), TimelineActions(), barDp = 40.dp)
    }

    @Test fun theTimelineReads() { timeline(false); reads("timeline") }
    @Test fun theTimelineReadsWhilePlaying() { timeline(true); reads("timeline playing") }
    @Test @Config(qualifiers = "w890dp-h400dp-xxhdpi") fun theTimelineReadsLyingDown() { timeline(false); reads("timeline lying") }

    /**
     * A dialog, read from its own window's pixels (a capture of its root gives the page under it, as LayoutScan does).
     * Every text of the window that holds [tag]: its background is the colour seen most, its ink the one furthest from it.
     */
    private fun dialogReads(where: String, tag: String) {
        val root = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().root as ViewRootForTest
        val window = root.view.rootView
        val drawn = Bitmap.createBitmap(window.width, window.height, Bitmap.Config.ARGB_8888)
        compose.runOnIdle { window.draw(Canvas(drawn)) }
        val texts = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true).fetchSemanticsNodes().filter { it.root === root }
        assertTrue("no text in the dialog", texts.size > 2)
        val low = texts.mapNotNull { n ->
            val at = n.boundsInWindow
            val seen = HashMap<Int, Int>()
            for (y in at.top.toInt().coerceAtLeast(0) until at.bottom.toInt().coerceAtMost(drawn.height))
                for (x in at.left.toInt().coerceAtLeast(0) until at.right.toInt().coerceAtMost(drawn.width)) seen.merge(drawn.getPixel(x, y), 1, Int::plus)
            val paper = seen.maxByOrNull { it.value }?.key ?: return@mapNotNull "nothing drawn: ${n.config[SemanticsProperties.Text]}"
            val ratio = seen.keys.maxOf { ColorUtils.calculateContrast(it or OPAQUE, paper or OPAQUE) }
            if (ratio < 4.45) "$mode, $where: « ${n.config[SemanticsProperties.Text].joinToString()} » $ratio" else null
        }
        assertTrue(low.joinToString("\n"), low.isEmpty())
    }

    @Test fun theTimelinesHelpReads() {
        timeline(false)
        touch("timeline_help")
        dialogReads("help", "timeline_help_text")
    }

    @Test fun theMoveOfAPartReads() {
        show { MoveSceneDialog(0, 1, session(song), onChoose = {}, onDismiss = {}) }
        dialogReads("move", "scene_move_cancel")
    }

    /** The fields alone: under Robolectric a dialog that holds a text field never goes idle. */
    @Test fun renamingAPartReads() {
        show { Box(Modifier.background(Neon.SurfaceHigh)) { RenameSceneFields("Refrain", played = 3) {} } }
        reads("rename")
    }

    @Test fun theVersionsRead() {
        show { SongVersionsContent(song, versionRows(song), SongVersionsActions()) }
        assertEquals(1, song.songVersions.size)
        reads("versions")
    }

    @Test fun theTempoSheetReads() {
        show { TempoSheet(121.0, TempoActions(lead = TempoLead("Boucle", 120.0)), onClose = {}) }
        reads("tempo")
        touch("tempo_key_9")
        reads("tempo out of range")
        repeat(3) { touch("tempo_key_9") }
        reads("tempo too big")
    }
}
