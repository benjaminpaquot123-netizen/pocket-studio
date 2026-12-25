package com.pocketstudio.app.record

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.app.nav.AppHarness
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot F18, SONS-48 (tour 4, seats A b, C b, C d): « Enregistrer ma mélodie » in the Mode simple, the keys touched
 * on screen while the take records: the notes are kept; « ● Enregistrer » does not move under the finger when
 * « Garder ce que je viens de jouer » becomes possible, and the keys stay where they were.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h914dp")
class F18MelodyTakeTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    private fun tap(tag: String) {
        compose.onNodeWithTag(tag).performClick()
        compose.waitForIdle()
    }

    private val keyTag = SemanticsMatcher("a key") { n -> n.config.getOrNull(SemanticsProperties.TestTag)?.matches(Regex("key_\\d+")) == true }

    private fun keyTags(): List<String> = compose.onAllNodes(keyTag, useUnmergedTree = true).fetchSemanticsNodes()
        .mapNotNull { it.config.getOrNull(SemanticsProperties.TestTag) }.distinct()

    private fun touch(keys: List<String>, from: Double): Double {
        var at = from
        for (key in keys) {
            compose.onNodeWithTag(key, useUnmergedTree = true).performTouchInput { down(center) }
            at += 1.5
            h.vm.recordPositionForTest = at
            h.vm.playedClockForTest = at
            compose.onNodeWithTag(key, useUnmergedTree = true).performTouchInput { up() }
            compose.waitForIdle()
            at += 1.0
            h.vm.recordPositionForTest = at
            h.vm.playedClockForTest = at
        }
        return at
    }

    @Test
    fun keysTouchedDuringMyMelodyTakeAreKept() {
        h.start(simple = true)
        tap("tab_simple_Clavier")
        h.vm.playingForTest = true
        h.vm.recordPositionForTest = 1.0
        h.vm.playedClockForTest = 1.0
        tap("record_start")
        assertEquals(TakePhase.RECORDING, h.vm.noteTake.value?.phase)
        val harmony = h.vm.project.value.harmony
        val keys = keyTags().filter { harmony.inScale(it.removePrefix("key_").toInt()) }.take(3)
        assertEquals(3, keys.size)
        touch(keys, 1.0)
        tap("record_stop")
        assertEquals("the keys touched are kept", 3, h.vm.noteTake.value?.notes)
        compose.onNodeWithTag("take_empty", useUnmergedTree = true).assertDoesNotExist()
        val mine = h.vm.project.value.tracks.first { it.name == com.pocketstudio.model.SimpleMelody.NAME }
        assertEquals(3, mine.notes.notes.size)
    }

    @Test
    fun theRecordButtonAndTheKeysStayWhenKeepPlayedComes() {
        h.start(simple = true)
        tap("tab_simple_Clavier")
        val button = compose.onNodeWithTag("record_start").getBoundsInRoot()
        val key = keyTags().first()
        val keyAt = compose.onNodeWithTag(key, useUnmergedTree = true).getBoundsInRoot()
        // Keys played without a take: « Garder ce que je viens de jouer » becomes possible.
        h.vm.playingForTest = true
        touch(listOf(key), 1.0)
        assertTrue("something to keep", h.vm.canKeepPlayed.value)
        compose.onNodeWithTag("keep_played").assertExists()
        assertEquals("« Enregistrer » stays under the finger", button, compose.onNodeWithTag("record_start").getBoundsInRoot())
        assertEquals("the keys stay under the finger", keyAt, compose.onNodeWithTag(key, useUnmergedTree = true).getBoundsInRoot())
    }

    /** An empty take: « Rien n'a été joué » said in the second place, « ● Enregistrer » and the keys where they were. */
    @Test
    fun anEmptyTakeDoesNotMoveTheRecordButton() {
        h.start(simple = true)
        tap("tab_simple_Clavier")
        h.vm.playingForTest = true
        // The first take adds « Ma mélodie » and the four bars' line above the page (AppRoot, outside this lot): read after.
        tap("record_start")
        tap("record_stop")
        h.vm.dismissTakeLoop()
        tap("record_start")
        h.vm.recordPositionForTest = 1.0
        h.vm.playedClockForTest = 1.0
        h.vm.synthNoteOn(64, 0.8f)
        h.vm.recordPositionForTest = 2.0
        h.vm.playedClockForTest = 2.0
        h.vm.synthNoteOff(64)
        tap("record_stop")
        tap("take_keep")
        compose.onNodeWithTag("take_empty", useUnmergedTree = true).assertDoesNotExist()
        val button = compose.onNodeWithTag("record_start").getBoundsInRoot()
        val key = keyTags().first()
        val keyAt = compose.onNodeWithTag(key, useUnmergedTree = true).getBoundsInRoot()
        tap("record_start")
        tap("record_stop")
        compose.onNodeWithTag("take_empty", useUnmergedTree = true).assertExists()
        assertEquals("« Enregistrer » stays under the finger", button, compose.onNodeWithTag("record_start").getBoundsInRoot())
        assertEquals("the keys stay under the finger", keyAt, compose.onNodeWithTag(key, useUnmergedTree = true).getBoundsInRoot())
    }
}
