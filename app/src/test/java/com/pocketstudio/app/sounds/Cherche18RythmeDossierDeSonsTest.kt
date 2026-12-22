package com.pocketstudio.app.sounds

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.pocketstudio.app.acid.AcidActions
import com.pocketstudio.app.acid.AcidScreen
import com.pocketstudio.model.Project
import com.pocketstudio.model.SoundCategories
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.ui.PocketStudioTheme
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

/** CHERCHE-18, zone « rythme »: the open folder of the ready-made sounds follows the sound, even under the user's own finger. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp")
class Cherche18RythmeDossierDeSonsTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun idle() = repeat(6) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(80)); compose.waitForIdle() }

    private fun shown(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    private fun synth(name: String) = "synth_sounds_${SoundLibrary.SYNTH.indexOfFirst { it.name == name }}"

    /** « future » searched while [playing] plays, « Accords future bass » (Nappes) touched. */
    private fun searchThenTouch(playing: String) {
        var current by mutableStateOf<String?>(playing)
        compose.setContent {
            PocketStudioTheme {
                SoundBrowser(SoundBrowserUi(SoundCategories.SYNTH, SoundLibrary.SYNTH, emptyList(), current, pick = { current = SoundLibrary.SYNTH[it].name }, tag = "synth_sounds"))
            }
        }
        idle()
        compose.onNodeWithTag("synth_sounds_back").performClick(); idle()
        compose.onNodeWithTag("synth_sounds_search").performTextInput("future"); idle()
        assertTrue("both results before", shown(synth("Accords future bass")) && shown(synth("Pluck future")))
        compose.onNodeWithTag(synth("Accords future bass")).performClick(); idle()
        assertEquals("Accords future bass", current)
        compose.onNodeWithTag(synth("Accords future bass")).assertIsSelected()
        assertTrue("the search and its other result left the screen after the first was tried", shown("synth_sounds_search") && shown(synth("Pluck future")))
    }

    @Test
    fun aResultTriedLeavesTheSearchOpen() = searchThenTouch(SoundLibrary.SYNTH.first { it.category == "Basses" }.name)

    @Test
    fun control_aResultOfTheFamilyAlreadyPlaying() = searchThenTouch("Nappe")

    private fun acid(name: String) = "acid_sounds_${SoundLibrary.ACID.indexOfFirst { it.name == name }}"

    /** The acid's sound card open on [preset], then a knob turned (AppRoot then gives no current sound). How far the knob moved, and whether the list still shows the preset. */
    private fun knobTurned(preset: String): Pair<Float, Boolean> {
        fun browser(current: String?) = SoundBrowserUi(SoundCategories.ACID, SoundLibrary.ACID, emptyList(), current = current, tag = "acid_sounds")
        var ui by mutableStateOf(browser(preset))
        compose.setContent { PocketStudioTheme { AcidScreen(Project().acid, false, 0, 0, AcidActions(), browser = ui) } }
        idle()
        repeat(2) { compose.onNodeWithTag("acid_knob_0").performScrollTo(); idle() }
        assertTrue("the preset is in the list", shown(acid(preset)))
        val before = compose.onNodeWithTag("acid_knob_0").fetchSemanticsNode().boundsInRoot.top
        ui = browser(null)
        idle()
        val after = compose.onNodeWithTag("acid_knob_0").fetchSemanticsNode().boundsInRoot.top
        println("C18 acid $preset knob $before -> $after")
        return (after - before) to shown(acid(preset))
    }

    @Test
    fun turningAnAcidKnobLeavesTheKnobsUnderTheFinger() = assertEquals("the knob ran away from the finger", 0f, knobTurned("Hurleur").first, 1f)

    @Test
    fun turningAnAcidKnobLeavesTheFolderOpen() = assertTrue("the folder closed", knobTurned("Hurleur").second)

    @Test
    fun control_aSoundOfTheFirstFolder() = knobTurned("Squelchy").let { assertEquals(0f, it.first, 1f); assertTrue(it.second) }
}
