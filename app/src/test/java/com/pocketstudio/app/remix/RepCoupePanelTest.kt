package com.pocketstudio.app.remix

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.app.rhythm.StemOverview
import com.pocketstudio.model.Project
import com.pocketstudio.model.Remix
import com.pocketstudio.model.RemixVoice
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Lot REP-COUPE: the song in the project, on the Remix page of a small phone. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xxhdpi")
class RepCoupePanelTest {
    @get:Rule
    val compose = createComposeRule()

    private val song = StemSet(File("/tmp/stems/abc"), "Ma chanson", 40.0, 1L, SongInfo(bpm = 120.0, root = 9, minor = true))
    private val inProject = Remix(setId = song.id, name = song.name, songBpm = 120.0, startBar = 1)

    @After
    fun french() {
        I18n.lang = Lang.FR
    }

    /** The Remix page on the [height] dp the app's bars leave it. */
    private fun show(ui: RemixUi, scale: Float = 1f, height: Int = 480) {
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, scale)) {
                PocketStudioTheme { Box(Modifier.size(360.dp, height.dp).testTag("frame")) { RemixScreen(ui, RemixActions(effects = {})) } }
            }
        }
        compose.waitForIdle()
    }

    private fun panel(remix: Remix = inProject, projectBpm: Double = 120.0) = RemixUi(
        true, SeparationState.Idle, listOf(song), remix = remix, projectBpm = projectBpm, projectKey = "Do majeur", board = BoardTestKit.ui(song.id),
        overview = StemOverview(List(4) { FloatArray(400) { 0.4f } }, 48_000L * 40),
        plan = SongPlan(listOf("Intro" to 64, "Drop" to 128), 16, listOf(RemixVoice.Place(0, "Intro", 0), RemixVoice.Place(1, "Drop", 64))),
        songSteps = 320,
    )

    private fun words(tag: String): String =
        compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().config[SemanticsProperties.Text].joinToString("") { it.text }

    private fun exists(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    /** T12-52: the four speakers are on screen as the page opens, no scroll. */
    @Test
    fun theFourSpeakersAreSeenOnArrival() {
        show(panel(projectBpm = 128.0), 1.3f)
        compose.onNodeWithTag("frame").captureRoboImage("build/rep-coupe/panel_130.png")
        Remix.SHOWN_ORDER.forEach { i ->
            val n = compose.onNodeWithTag("stem_mute_$i").fetchSemanticsNode()
            val b = n.boundsInRoot
            assertTrue("speaker $i shows ${b.width} x ${b.height} of ${n.size}", b.width >= n.size.width - 1f && b.height >= n.size.height - 1f && b.height > 0f)
        }
    }

    /** T15-R8: the switch is named in Spanish and the line beside it tells the two states apart, with both tempos. */
    @Test
    fun theTempoSwitchSaysWhatItDoesInSpanish() {
        I18n.lang = Lang.ES
        show(panel(inProject.copy(followTempo = true), 128.0))
        compose.onNodeWithTag("remix_follow_tempo").performScrollTo().assertIsOn()
        assertEquals("Ajustar al tempo", words("remix_follow_tempo_label"))
        val on = tempoLine(true, 120.0, 128.0)
        val off = tempoLine(false, 120.0, 128.0)
        compose.onNode(hasText(on)).assertExists()
        assertNotEquals(on, off)
        listOf(on, off).forEach { assertTrue(it, "120" in it && "128" in it && "chanson" !in it) }
    }

    /** T15-R11: every place offered carries the name of a part the song has, at the step it starts. */
    @Test
    fun onlyPartsOfTheSongAreNamed() {
        val names = listOf("Intro", "Drop", "Drop 2")
        val p = Project(song = listOf(SongPart(0, 2), SongPart(1, 4), SongPart(0, 2)))
        val places = RemixVoice.places(p) { names[it] }
        assertEquals(listOf("Intro", "Drop"), places.map { it.name })
        places.forEach { assertEquals(it.name, names[p.song[it.index].scene]) }
    }

    /** T15-R16: a song that came in with its voice muted says so. */
    @Test
    fun aMutedVoiceIsSaid() {
        show(panel(inProject.copy(stems = Remix.stemsHeard(listOf(true, true, true, false)))))
        assertTrue("the muted voice is not said", exists("remix_some_muted"))
        assertTrue(words("remix_some_muted"), StemStore.label("vocals") in words("remix_some_muted"))
    }

    @Test
    fun nothingIsSaidWhenEveryPartIsHeard() {
        show(panel())
        assertTrue(!exists("remix_some_muted"))
    }

    /** T15-R14: a song that is not being listened to has no part said « Coupée ». */
    @Test
    fun noPartIsSaidMutedWhileNothingWasListenedTo() {
        show(RemixUi(true, SeparationState.Idle, listOf(song)))
        listOf("drums", "bass", "other", "vocals").forEach {
            val said = compose.onNodeWithTag("stem_${song.id}_$it").fetchSemanticsNode().config.getOrNull(SemanticsProperties.StateDescription)
            assertNotEquals(it, tr("Coupée"), said)
        }
    }

    /** T15-R14: listened to, then stopped: still nothing « Coupée »; the part chosen is still said. */
    @Test
    fun noPartIsSaidMutedOnceStopped() {
        show(RemixUi(true, SeparationState.Idle, listOf(song), preview = StemPreview(song.id, listOf(false, false, false, true), playing = false)))
        listOf("drums", "bass", "other", "vocals").forEach {
            val said = compose.onNodeWithTag("stem_${song.id}_$it").fetchSemanticsNode().config.getOrNull(SemanticsProperties.StateDescription)
            assertEquals(it, if (it == "vocals") tr("Active") else tr("À l'arrêt"), said)
        }
    }

    /** T15-R16: with a solo on, a speaker would bring nothing back: the line stays away. */
    @Test
    fun aSoloKeepsTheLineAway() {
        val stems = Remix.stemsHeard(listOf(true, true, true, false)).mapIndexed { i, s -> s.copy(solo = i == 0) }
        show(panel(inProject.copy(stems = stems)))
        assertTrue(!exists("remix_some_muted"))
    }

    /** DIALOG-20: pt-BR at 200 % on a small phone: the page's last sentence and the button under it are read in full. */
    @Test
    fun theSentenceOverTheButtonReadsWhole() {
        I18n.lang = Lang.PT_BR
        show(RemixUi(false, SeparationState.Idle, emptyList()), 2f)
        val text = compose.onNodeWithTag("remix_keep", useUnmergedTree = true).performScrollTo().fetchSemanticsNode()
        compose.waitForIdle()
        assertTrue("sentence cut: ${text.boundsInRoot} of ${text.size}", text.boundsInRoot.height >= text.size.height - 1f)
        val results = ArrayList<TextLayoutResult>()
        text.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(results)
        assertTrue(!results.first().hasVisualOverflow)
        val button = compose.onNodeWithTag("remix_download_thumb").fetchSemanticsNode()
        val top = button.positionInRoot.y
        assertTrue("button at $top over the sentence ending at ${text.boundsInRoot.bottom}", top >= text.boundsInRoot.bottom)
        compose.onNodeWithTag("frame").captureRoboImage("build/rep-coupe/page_ptbr_200.png")
    }
}
