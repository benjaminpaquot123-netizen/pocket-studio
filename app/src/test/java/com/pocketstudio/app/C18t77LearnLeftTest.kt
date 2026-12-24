package com.pocketstudio.app

import com.pocketstudio.app.nav.*
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.AutoTarget
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** C18-rythme: « Associer un bouton » (MIDI page) left without turning anything. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class C18t77LearnLeftTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    private fun shown(tag: String) = compose.onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    /** The MIDI page, a setting of its list chosen (a track's volume): « Tourne maintenant le bouton pour… ». */
    private fun waitingOnTheMidiPage() {
        h.start()
        compose.onNode(hasTestTag("tab_Plus")).performClick()
        h.settle()
        compose.onNode(hasTestTag("tool_Midi")).performScrollTo().performClick()
        h.awaitTag("midi_learn")
        compose.runOnIdle { h.vm.learn(AutoTarget(AutoTarget.VOLUME, 0)) }
        h.awaitTag("midi_learning")
    }

    @Test
    fun aKnobTurnedAfterLeavingThePageIsNotTiedForGood() {
        waitingOnTheMidiPage()
        androidx.test.espresso.Espresso.pressBackUnconditionally()
        h.settle()
        assertFalse("the page is left", shown("midi_learn"))
        compose.runOnIdle { h.vm.midiControl(0, 74, 64) }
        assertEquals("knobs tied", emptyList<Int>(), h.vm.project.value.midiMap.map { it.controller })
    }

    @Test
    fun control_aKnobTurnedOnThePageIsTied() {
        waitingOnTheMidiPage()
        assertTrue(shown("midi_learn"))
        compose.runOnIdle { h.vm.midiControl(0, 74, 64) }
        assertEquals(listOf(74), h.vm.project.value.midiMap.map { it.controller })
    }
}
