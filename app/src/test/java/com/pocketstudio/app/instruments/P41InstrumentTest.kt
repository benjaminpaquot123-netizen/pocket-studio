package com.pocketstudio.app.instruments

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.LibraryState
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.InstrumentChoice
import com.pocketstudio.model.SampledPatch
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot P-41: the bank follows the instrument (S-82-3), the engine already on is no new choice (S-89-4), the glide time stays its project's (N-1-75-1). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class P41InstrumentTest {
    @get:Rule val compose = createComposeRule()
    private val app: Application = ApplicationProvider.getApplicationContext()

    private var current by mutableStateOf<InstrumentChoice?>(null)
    private var engine by mutableIntStateOf(0)
    private var opened = 0
    private val chosen = ArrayList<Int>()

    @After fun tearDown() = CurrentProject.set(app, RhythmViewModel.PROJECT_ID)

    private fun panel() = compose.setContent {
        PocketStudioTheme {
            Column { InstrumentPanel(InstrumentUi(LibraryState.Missing, current, open = { opened++ }, synthEngine = engine, selectEngine = { chosen += it }), 1) }
        }
    }

    private fun tap(tag: String) { compose.onNodeWithTag(tag).performClick(); compose.waitForIdle() }

    @Test
    fun theBankOfTheInstrumentBackIsAskedFor() {
        current = InstrumentChoice(0, 0, "Piano", "fluidr3")
        panel()
        compose.waitForIdle()
        val before = opened
        current = InstrumentChoice(0, 0, "Piano", "generaluser")  // « Annuler »
        compose.waitForIdle()
        assertEquals("the list stays on the bank of the choice undone", before + 1, opened)
    }

    /** Control: another instrument of the same bank opens nothing again. */
    @Test
    fun control_anotherInstrumentOfTheBankAsksNothing() {
        current = InstrumentChoice(0, 0, "Piano", "fluidr3")
        panel()
        compose.waitForIdle()
        val before = opened
        current = InstrumentChoice(0, 4, "Orgue", "fluidr3")
        compose.waitForIdle()
        assertEquals(before, opened)
    }

    @Test
    fun theEngineAlreadyOnIsNoNewChoice() {
        panel()
        compose.onNodeWithText("Synthé").performClick()
        engine = 1
        compose.waitForIdle()
        tap("source_plaits")
        engine = 2
        compose.waitForIdle()
        tap("source_sampled")
        assertEquals("chosen again", emptyList<Int>(), chosen)
    }

    /** Control: another engine, or our synth over an instrument of a bank, is one. */
    @Test
    fun control_anotherEngineIsAChoice() {
        panel()
        tap("source_plaits")
        current = InstrumentChoice(0, 0, "Piano", "fluidr3")
        compose.waitForIdle()
        compose.onNodeWithText("Synthé").performClick()
        compose.waitForIdle()
        assertEquals(listOf(1, 0), chosen)
    }

    /** The app closed and opened again: the screen starts from nothing. */
    @Test
    fun theGlideTimeOfThisProjectComesBackAfterTheAppWasClosed() {
        CurrentProject.set(app, "p41-nuit")
        var patch by mutableStateOf(SampledPatch(file = "x.wav", name = "808", glide = 0.3f))
        var launch by mutableIntStateOf(0)
        compose.setContent {
            PocketStudioTheme {
                key(launch) {
                    Column { InstrumentPanel(InstrumentUi(LibraryState.Missing, null, synthEngine = 2, sampled = patch, editSampled = { _, t -> patch = t(patch) }), 1) }
                }
            }
        }
        tap("sampled_glide")
        launch++
        compose.waitForIdle()
        tap("sampled_glide")
        assertEquals("the time I had set", 0.3f, patch.glide, 0.001f)
    }

    /** « Annuler » switches the glide off, not its own pill: the time set on the slider comes back all the same. */
    @Test
    fun aGlideSwitchedOffByUndoComesBackAtTheTimeISet() {
        CurrentProject.set(app, "p41-soir")
        var patch by mutableStateOf(SampledPatch(file = "x.wav", name = "808", glide = 0.1f))
        compose.setContent {
            PocketStudioTheme {
                Column { InstrumentPanel(InstrumentUi(LibraryState.Missing, null, synthEngine = 2, sampled = patch, editSampled = { _, t -> patch = t(patch) }), 1) }
            }
        }
        compose.onNodeWithTag("sampled_glide_time").performSemanticsAction(SemanticsActions.SetProgress) { it(0.6f) }
        compose.waitForIdle()
        val set = patch.glide
        assertTrue("witness: the slider moved: $set", set > 0.15f)
        patch = patch.copy(glide = 0f)  // « Annuler »
        compose.waitForIdle()
        tap("sampled_glide")
        assertEquals("the time I had set", set, patch.glide, 0.001f)
    }

    /** Another project, its first track and a sound of the same file name (a copy): its own time, the screen never left. */
    @Test
    fun theGlideTimeOfAnotherProjectNeverComes() {
        CurrentProject.set(app, "p41-nuit")
        var patch by mutableStateOf(SampledPatch(file = "x.wav", name = "808", glide = 0.3f))
        compose.setContent {
            PocketStudioTheme {
                Column { InstrumentPanel(InstrumentUi(LibraryState.Missing, null, synthEngine = 2, sampled = patch, editSampled = { _, t -> patch = t(patch) }), 1) }
            }
        }
        tap("sampled_glide")
        CurrentProject.set(app, "p41-jour")
        patch = SampledPatch(file = "x.wav", name = "808")
        compose.waitForIdle()
        tap("sampled_glide")
        assertEquals("the time of another project", SampledPatch.SLIDE, patch.glide, 0.001f)
        CurrentProject.set(app, "p41-nuit")
        patch = SampledPatch(file = "x.wav", name = "808")
        compose.waitForIdle()
        tap("sampled_glide")
        assertEquals("back in the first one", 0.3f, patch.glide, 0.001f)
    }
}
