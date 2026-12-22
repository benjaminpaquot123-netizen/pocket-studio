package com.pocketstudio.app.rhythm

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.DrumLane
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Hit
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** CHERCHE-18, zone « rythme »: the length rows of the drum card: the length shown, the names of − and +, and a new draw nobody can hear. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Cherche18RythmeLongueurDiteTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() = TutoHints.reset()

    private fun open(l: DrumLane, steps: Int = 16) = compose.setContent {
        PocketStudioTheme {
            val lanes = DrumPattern().lanes.indices.map { if (it == 0) l else DrumLane() }
            RhythmScreen(project = Project(drums = DrumPattern(steps = steps, lanes = lanes)), transport = TransportUi(playing = false, selectedPad = 0),
                live = { LiveUi() }, canUndo = false, canRedo = false, actions = RhythmActions())
        }
    }

    /** The chips of « Longueur » that are lit. */
    private fun lit() = compose.onAllNodes(isSelected() and SemanticsMatcher("a length chip") { it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("drum_bars_") == true })
        .fetchSemanticsNodes().size

    /** A loop of 8 bars, as an imported MIDI file or a loop taken in the Live gives one. */
    @Test
    fun aLoopOfEightBarsShowsItsLength() {
        open(DrumLane(hits = mapOf(4 to Hit())), steps = 128)
        assertEquals("one length lit", 1, lit())
    }

    @Test
    fun control_aLoopOfTwoBarsShowsItsLength() {
        open(DrumLane(hits = mapOf(4 to Hit())), steps = 32)
        assertEquals("one length lit", 1, lit())
    }

    private fun name(tag: String) = compose.onNodeWithTag(tag).fetchSemanticsNode().config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString().orEmpty()

    @Test
    fun theButtonsOfThePadsLoopSayWhatTheyChange() {
        open(DrumLane(hits = mapOf(4 to Hit()), length = 8))
        assertTrue("« − » alone", name("pad_len_minus").length > 2)
        assertTrue("« + » alone", name("pad_len_plus").length > 2)
    }

    @Test
    fun control_theButtonsThatShiftSayWhatTheyChange() {
        open(DrumLane(hits = mapOf(4 to Hit())))
        assertTrue(name("rotate_right").length > 2)
    }

    private fun drawOffered() = compose.onAllNodes(SemanticsMatcher("a new draw") { it.config.getOrNull(SemanticsProperties.TestTag) == "chance_reroll" }).fetchSemanticsNodes().size

    /** The only hit left to chance is in the bar no longer shown. */
    @Test
    fun noNewDrawWhenNoHitPlayedIsLeftToChance() {
        open(DrumLane(hits = mapOf(4 to Hit(), 20 to Hit(chance = 50))))
        assertEquals(0, drawOffered())
    }

    @Test
    fun control_aNewDrawWhenAHitPlayedIsLeftToChance() {
        open(DrumLane(hits = mapOf(4 to Hit(chance = 50))))
        assertEquals(1, drawOffered())
    }
}
