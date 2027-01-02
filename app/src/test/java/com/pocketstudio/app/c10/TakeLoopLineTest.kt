package com.pocketstudio.app.c10

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.Note
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot C10, SONS-51: « Quand ma prise est finie, le bandeau « 4 mesures » disparaît et dit la même chose en Simple
 * et en Pro. »
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h914dp")
class TakeLoopLineTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    private fun takeOnAOneBarLoop(simple: Boolean) {
        h.start(simple = simple) {
            setNoteClipSteps(16)
            clearNotes()
            addNote(Note(0, 24, 60))
        }
        compose.runOnIdle { h.vm.toggleRecord(notes = true) }
        compose.waitForIdle()
        val line = hasAnyAncestor(hasTestTag("take_loop_grown"))
        // The same words in both modes.
        compose.onNode(hasText("Tu as 4 mesures pour jouer ta mélodie, puis elle recommence.") and line).assertExists()
        // The take is finished: the line goes with it.
        compose.runOnIdle { h.vm.toggleRecord() }
        compose.waitForIdle()
        compose.onNodeWithTag("take_loop_grown").assertDoesNotExist()
    }

    @Test
    fun simpleMode() = takeOnAOneBarLoop(simple = true)

    @Test
    fun proMode() = takeOnAOneBarLoop(simple = false)
}
