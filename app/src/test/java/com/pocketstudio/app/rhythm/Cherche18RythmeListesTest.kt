package com.pocketstudio.app.rhythm

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import com.pocketstudio.app.sounds.SoundBrowserUi
import com.pocketstudio.app.sounds.presetShelves
import com.pocketstudio.model.NamedSound
import com.pocketstudio.model.Project
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** CHERCHE-18, zone « rythme »: the lists of sounds say which one plays, all of them. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18RythmeListesTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() {
        I18n.everyday = false
    }

    /** How many tiles the sheet of the second pad says are « sur le pad ». */
    private fun marked(sounds: List<String>): Int {
        compose.setContent { PocketStudioTheme { PadSheetContent(padSheetUi(Project(), 1, sounds, pro = true), PadSheetActions(), close = {}) } }
        compose.waitForIdle()
        return sounds.indices.count { i ->
            compose.onAllNodesWithTag("pad_sound_$i").fetchSemanticsNodes().any { it.config.getOrNull(SemanticsProperties.Selected) == true }
        }
    }

    private val onThePad get() = padSheetUi(Project(), 1, emptyList(), pro = true).name

    @Test
    fun oneSoundOnlyIsMarkedOnThePad() = assertEquals(1, marked(listOf(onThePad, "$onThePad · House", "$onThePad · Trance")))

    @Test
    fun control_aSoundOfAnotherNameIsNotMarked() = assertEquals(1, marked(listOf(onThePad, "Autre · House")))

    /** The sheet opened before the sounds are read, then the sounds arrive. */
    private fun tilesAfterTheRead(before: List<String>): Int {
        var sounds by mutableStateOf(before)
        compose.setContent {
            PocketStudioTheme {
                val now = sounds
                RhythmScreen(
                    project = Project(), transport = TransportUi(playing = false, selectedPad = 0), live = { LiveUi() }, canUndo = false, canRedo = false,
                    actions = RhythmActions(padSounds = { now }), openPad = 0,
                )
            }
        }
        compose.waitForIdle()
        compose.runOnIdle { sounds = listOf("Kick", "Kick 2", "Kick 3") }
        compose.waitForIdle()
        return (0 until 3).count { compose.onAllNodesWithTag("pad_sound_$it").fetchSemanticsNodes().isNotEmpty() }
    }

    @Test
    fun theOpenSheetShowsTheSoundsOnceRead() = assertEquals(3, tilesAfterTheRead(listOf("Kick")))

    @Test
    fun control_theOpenSheetShowsTheSoundsAlreadyRead() = assertEquals(3, tilesAfterTheRead(listOf("Kick", "Kick 2", "Kick 3")))

    private fun keptNames(everyday: Boolean): List<String> {
        I18n.everyday = everyday
        val kept = listOf("Basse FM", "Basse").map { NamedSound(it, "Basses", SoundLibrary.SYNTH.first().sound) }
        return presetShelves(SoundBrowserUi(listOf("Basses"), kept, emptyList(), "Basse FM", tag = "c18")).flatMap { it.items }.map { it.name.substringBefore(" · ") }
    }

    @Test
    fun aSoundIKeptHasTheNameIGaveItInSimpleMode() = assertEquals(listOf("Basse FM", "Basse"), keptNames(true))

    @Test
    fun control_aSoundIKeptHasTheNameIGaveItInFullMode() = assertEquals(listOf("Basse FM", "Basse"), keptNames(false))
}
