package com.pocketstudio.app.synth

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.model.instrumentTracks
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * BenStudio Test v36, the robot's routes in the Mode simple, « Clavier »:
 * SONS-53: « après une prise, la grille compte les notes enregistrées »;
 * CMA-39 (grave): « le nom du son (Marimba) s'affiche en mode simple (simple_sound_name) », before and after a take.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h914dp")
class V36SimpleRollTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    private fun tap(tag: String) {
        val n = compose.onNodeWithTag(tag, useUnmergedTree = true)
        runCatching { n.performScrollTo() }
        n.performClick()
        compose.waitForIdle()
    }

    private fun has(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    private fun text(tag: String): String = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().config
        .getOrNull(SemanticsProperties.Text).orEmpty().joinToString(" ") { it.text }

    /** The number of notes the grid says it holds (« Grille des notes : 3 notes »). */
    private fun gridCount(): Int {
        val said = compose.onNodeWithTag("piano_roll", useUnmergedTree = true).fetchSemanticsNode().config
            .getOrNull(SemanticsProperties.ContentDescription).orEmpty().joinToString(" ")
        return Regex("(\\d+) notes?").find(said)?.groupValues?.get(1)?.toInt() ?: if ("Aucune" in said) 0 else error("no count in « $said »")
    }

    private val keyTag = SemanticsMatcher("a key") { n -> n.config.getOrNull(SemanticsProperties.TestTag)?.matches(Regex("key_\\d+")) == true }

    private fun keyTags(): List<String> = compose.onAllNodes(keyTag, useUnmergedTree = true).fetchSemanticsNodes()
        .mapNotNull { it.config.getOrNull(SemanticsProperties.TestTag) }.distinct()

    /** A take of [count] keys of the scale on the Clavier, kept. */
    private fun take(count: Int) {
        h.vm.playingForTest = true
        h.vm.recordPositionForTest = 1.0
        h.vm.playedClockForTest = 1.0
        tap("record_start")
        if (has("record_choice_keys")) tap("record_choice_keys")
        val harmony = h.vm.project.value.harmony
        val keys = keyTags().filter { harmony.inScale(it.removePrefix("key_").toInt()) }.take(count)
        assertEquals(count, keys.size)
        var at = 1.0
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
        tap("record_stop")
        if (has("take_keep")) tap("take_keep")
        h.vm.playingForTest = false
        compose.waitForIdle()
    }

    @Test
    fun afterATakeTheGridCountsTheNotesRecorded() {
        h.start(simple = true)
        tap("tab_simple_Clavier")
        take(3)
        tap("mode_notes")
        assertEquals("the grid counts the take's notes", 3, gridCount())
    }

    @Test
    fun theMarimbaChosenIsNamedOnTheKeysBeforeAndAfterATake() {
        val marimba = SoundLibrary.PLAITS.first { it.name == "Marimba" }
        h.start(simple = true)
        val lead = h.vm.project.value.instrumentTracks.last { it.name == "Lead" }.id
        compose.runOnIdle {
            h.vm.selectTrack(lead)
            h.vm.selectSynthEngine(1)
            h.vm.applyPlaits(marimba.sound, marimba.name)
        }
        tap("tab_simple_Clavier")
        assertTrue("the sound's name on the keys: « ${text("simple_sound_name")} »", "Marimba" in text("simple_sound_name"))
        take(2)
        assertTrue("still Marimba after the take: « ${text("simple_sound_name")} »", "Marimba" in text("simple_sound_name"))
    }
}
