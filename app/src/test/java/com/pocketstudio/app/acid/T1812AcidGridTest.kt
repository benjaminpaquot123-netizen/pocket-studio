package com.pocketstudio.app.acid

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.model.AcidStep
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/**
 * T18-12, the 303's grid. V2-017: « Je touche une case gardée : sa note ne change pas. »
 * V2-112: « Je touche plusieurs pas à la suite : la grille ne bouge pas entre deux touchers. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w392dp-h852dp-port-xhdpi")
class T1812AcidGridTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private var selected by mutableIntStateOf(0)
    private var acid by mutableStateOf(AcidPattern(length = 32))

    @After fun reset() = TutoHints.reset()

    private fun idle(ms: Long) = repeat((ms / 40).toInt()) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(40)); compose.mainClock.advanceTimeBy(40); compose.waitForIdle()
    }

    private fun show() {
        compose.setContent {
            PocketStudioTheme {
                Column(Modifier.fillMaxSize().padding(top = 56.dp, bottom = 120.dp)) {
                    AcidScreen(acid, playing = false, currentStep = -1, selected = selected, actions = AcidActions(
                        selectStep = { selected = it },
                        editStep = { change -> acid = acid.copy(steps = acid.steps.mapIndexed { i, s -> if (i == selected) change(s) else s }) },
                    ))
                }
            }
        }
        idle(800)
    }

    private fun top(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().positionInRoot.y

    private fun locked(step: AcidStep) = AcidPattern(length = 16).let { it.copy(steps = it.steps.mapIndexed { i, s -> if (i == 3) step else s }, locked = setOf(3)) }

    @Test
    fun aLockedCellTouchedKeepsItsNote() {
        val note = AcidStep(gate = true, note = 5)
        acid = locked(note)
        show()
        compose.onNodeWithTag("acid_step_3").performScrollTo().performClick()
        idle(200)
        assertEquals("the locked cell's note changed", note, acid.steps[3])
        assertEquals("it is still the one chosen", 3, selected)
    }

    @Test
    fun aLockedSilenceTouchedStaysSilent() {
        val rest = AcidStep(gate = false, note = 5)
        acid = locked(rest)
        show()
        compose.onNodeWithTag("acid_step_3").performScrollTo().performClick()
        idle(200)
        assertEquals("the locked silence plays", rest, acid.steps[3])
    }

    /** What the lock leaves: an unlocked cell still goes up, and a long press on a locked one still sets its accent. */
    @Test
    fun onlyTheNoteIsHeld() {
        val note = AcidStep(gate = true, note = 5)
        acid = locked(note).let { it.copy(steps = it.steps.mapIndexed { i, s -> if (i == 4) note else s }) }
        show()
        compose.onNodeWithTag("acid_step_4").performScrollTo().performClick()
        idle(200)
        assertEquals(6, acid.steps[4].note)
        compose.onNodeWithTag("acid_step_3").performTouchInput { longClick() }
        idle(200)
        assertEquals(note.copy(accent = true), acid.steps[3])
    }

    @Test
    fun theGridHoldsStillBetweenTouches() {
        show()
        compose.onNodeWithTag("acid_step_9").performScrollTo()
        idle(400)
        val before = top("acid_step_9")
        listOf(8, 9, 10, 11, 12).forEach { step ->
            compose.onNodeWithTag("acid_step_$step").performClick()
            idle(240)
            assertEquals("the grid moved after step $step", before, top("acid_step_9"), 0.5f)
        }
    }

    /** The marks came into sight once the finger stopped: from then on, the page is the user's. */
    @Test
    fun onceTheMarksShowTheGridHoldsStillForGood() {
        show()
        compose.onNodeWithTag("acid_step_9").performScrollTo()
        idle(400)
        compose.onNodeWithTag("acid_step_9").performClick()
        idle(2_400)
        compose.onNodeWithTag("acid_step_9").performScrollTo()
        // The user goes back up to the grid.
        compose.onNodeWithTag("acid").performTouchInput { down(center); moveBy(androidx.compose.ui.geometry.Offset(0f, 300f)); up() }
        idle(800)
        val before = top("acid_step_9")
        listOf(10, 11).forEach { step ->
            compose.onNodeWithTag("acid_step_$step").performClick()
            idle(2_400)
            assertEquals("the grid moved after step $step", before, top("acid_step_9"), 0.5f)
        }
        assertTrue(selected == 11)
    }

    /** A finger put back on the grid before the page came to the marks holds it still, however long it rests there. */
    @Test
    fun aFingerDownHoldsTheGridStill() {
        show()
        compose.onNodeWithTag("acid_step_9").performScrollTo()
        idle(400)
        val before = top("acid_step_9")
        compose.onNodeWithTag("acid_step_8").performClick()
        idle(240)
        compose.onNodeWithTag("acid_step_12").performTouchInput { down(center) }
        idle(1_600)
        assertEquals("the grid moved under the finger", before, top("acid_step_9"), 0.5f)
        compose.onNodeWithTag("acid_step_12").performTouchInput { up() }
    }

    /** A locked silence held does not start to play. */
    @Test
    fun aLockedSilenceHeldStaysSilent() {
        val rest = AcidStep(gate = false, note = 5)
        acid = locked(rest)
        show()
        compose.onNodeWithTag("acid_step_3").performScrollTo().performTouchInput { longClick() }
        idle(200)
        assertEquals("the locked silence plays", rest, acid.steps[3])
        assertEquals("it is still the one chosen", 3, selected)
    }
}
