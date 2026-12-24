package com.pocketstudio.app.rhythm

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.DrumLane
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Hit
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project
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

/**
 * Lot C18T-65, the drum card: its tools act on what it shows only (C18-rythme-256, S08, S15), and its pads, lengths and
 * buttons say what they are (C18-rythme-258, 263, 264). Each `control…` shows the same check telling right from wrong.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class C18t65GrilleTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @After
    fun end() = TutoHints.reset()

    private fun open(l: DrumLane, steps: Int = 16, more: (Project) -> Project = { it }) = compose.setContent {
        PocketStudioTheme {
            val lanes = DrumPattern().lanes.indices.map { if (it == 0) l else DrumLane() }
            RhythmScreen(project = more(Project(drums = DrumPattern(steps = steps, lanes = lanes))), transport = TransportUi(playing = false, selectedPad = 0),
                live = { LiveUi() }, canUndo = false, canRedo = false, actions = RhythmActions())
        }
    }

    /** « 2 mesures » brought back to one: the pad's only hit is in the bar no longer shown. */
    @Test
    fun anEmptyLookingGridHasNothingToErase() {
        open(DrumLane(hits = mapOf(20 to Hit())))
        compose.onNodeWithTag("clear_pad").performScrollTo().assertIsNotEnabled()
    }

    @Test
    fun anEmptyLookingGridHasNothingToShift() {
        open(DrumLane(hits = mapOf(20 to Hit())))
        compose.onNodeWithTag("rotate_right").performScrollTo().assertIsNotEnabled()
    }

    @Test
    fun control_aHitShownCanBeErased() {
        open(DrumLane(hits = mapOf(4 to Hit())))
        compose.onNodeWithTag("clear_pad").performScrollTo().assertIsEnabled()
    }

    private fun said(tag: String) = compose.onNodeWithTag(tag).fetchSemanticsNode().config.getOrNull(SemanticsProperties.StateDescription)

    @Test
    fun thePadChosenIsSaid() {
        open(DrumLane())
        compose.onNodeWithTag("pad_0").assertIsSelected()
        compose.onNodeWithTag("pad_1").assertIsNotSelected()
    }

    @Test
    fun aMutedPadIsSaid() {
        open(DrumLane()) { p -> p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c -> if (i == Mixer.padChannel(3)) c.copy(mute = true) else c })) }
        assertNotEquals("said like a pad that plays", said("pad_4"), said("pad_3"))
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

    // --- S08: « Tous les pads », a cell past the drums' loop ---------------------------------------------

    /** The steps written by a touch on the kick's cell [step], in a bar of 16 steps whose drums loop on 8. */
    private fun touchAllPads(step: Int): List<Int> {
        val asked = ArrayList<Int>()
        val p = Project(drums = DrumPattern().withSteps(8))
        assertEquals(8, p.drums.steps)
        compose.setContent {
            PocketStudioTheme { AllPadsGrid(p, bar = 0, currentStep = -1, actions = RhythmActions(toggleHit = { _, s -> asked += s })) }
        }
        compose.onNodeWithTag("cell_0_$step").performClick()
        compose.waitForIdle()
        return asked
    }

    @Test
    fun s08_aCellPastTheLoopIsNotTouched() = assertEquals("a hit nobody will hear was asked for", emptyList<Int>(), touchAllPads(12))

    @Test
    fun controlS08_aCellOfTheLoopIsTouched() = assertEquals(listOf(4), touchAllPads(4))

    // --- S15: « Vider · Mesure N » under the finger ------------------------------------------------------

    /** The bars left with hits once the button read « Mesure 1 » was pressed; the music goes to [stepAtLift] before the finger lifts. */
    private fun emptyUnderTheFinger(stepAtLift: Int): Set<Int> {
        var drums = DrumPattern().withSteps(32)
        (0 until 32 step 2).forEach { drums = drums.toggle(2, it) }
        var project by mutableStateOf(Project(drums = drums))
        var step by mutableIntStateOf(14)
        compose.setContent {
            PocketStudioTheme {
                RhythmScreen(
                    project = project, transport = TransportUi(playing = true, selectedPad = 2), live = { LiveUi(currentStep = step, absoluteStep = step) },
                    canUndo = true, canRedo = false,
                    actions = RhythmActions(paintStep = { s, on -> project = project.copy(drums = project.drums.setHit(2, s, on)) }),
                )
            }
        }
        compose.onNodeWithTag("clear_bar").performScrollTo()
        compose.waitForIdle()
        val read = compose.onNodeWithTag("clear_bar").fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text).orEmpty().joinToString()
        assertTrue("the button read: $read", "1" in read)
        compose.onNodeWithTag("clear_bar").performTouchInput { down(center) }
        step = stepAtLift
        compose.waitForIdle()
        compose.onNodeWithTag("clear_bar").performTouchInput { up() }
        compose.waitForIdle()
        return project.drums.lanes[2].hits.keys.map { it / 16 }.toSet()
    }

    /** « Je touche « Vider · Mesure 1 » : c'est la mesure 1 qui se vide, même si la musique avance. » */
    @Test
    fun s15_theBarReadUnderTheFingerIsTheOneEmptied() = assertEquals("bar 1 was read", setOf(1), emptyUnderTheFinger(stepAtLift = 17))

    @Test
    fun controlS15_theMusicStillInTheBarEmptiesIt() = assertEquals(setOf(1), emptyUnderTheFinger(stepAtLift = 15))
}
