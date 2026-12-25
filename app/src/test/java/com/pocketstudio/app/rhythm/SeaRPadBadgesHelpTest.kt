package com.pocketstudio.app.rhythm

import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** SEA-87: « Quand je vois « G 30 », « D 45 », « FX » sur les pads, une aide me dit ce que ça veut dire. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class SeaRPadBadgesHelpTest {
    @get:Rule
    val compose = createComposeRule()

    private fun screen(project: Project) = compose.setContent {
        PocketStudioTheme {
            RhythmScreen(project, TransportUi(), { LiveUi() }, canUndo = false, canRedo = false, actions = RhythmActions())
        }
    }

    private fun base() = Project(song = listOf(SongPart(0))).sanitized()

    @Test
    fun aPannedPadIsExplained() {
        val p = base()
        screen(p.copy(drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l -> if (i == 1) l.copy(pan = -0.3f) else l })))
        compose.onNodeWithTag("pads_hint").assertTextContains("à gauche ou à droite", substring = true)
    }

    @Test
    fun aPadWithItsOwnEffectsIsExplained() {
        val p = base()
        val ch = Mixer.padChannel(2)
        screen(p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c -> if (i == ch) c.copy(sends = c.sends.map { 0.5f }) else c })))
        compose.onNodeWithTag("pads_hint").assertTextContains("ses propres effets", substring = true)
    }

    @Test
    fun noBadgeNoExtraHelp() {
        screen(base())
        val text = compose.onNodeWithTag("pads_hint").fetchSemanticsNode().config
            .getOrElse(androidx.compose.ui.semantics.SemanticsProperties.Text) { emptyList() }.joinToString()
        assertFalse(text, text.contains("FX"))
    }

    /** The whole Rythme screen on a small phone with both badges and their help: the cells still start on screen. */
    @Test
    @Config(qualifiers = "w360dp-h800dp-xxhdpi")
    fun captureWithBadges() {
        val p = base()
        val ch = Mixer.padChannel(2)
        screen(p.copy(
            drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l -> if (i == 1) l.copy(pan = -0.3f) else l }),
            mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c -> if (i == ch) c.copy(sends = c.sends.map { 0.5f }) else c }),
        ))
        compose.onRoot().captureRoboImage("screenshots/sea-r/rhythm_pad_badges_help.png")
    }
}
