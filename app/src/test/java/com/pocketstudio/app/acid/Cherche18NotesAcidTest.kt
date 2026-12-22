package com.pocketstudio.app.acid

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.TestScreens
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.model.AcidStep
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** CHERCHE-18, zone « notes »: defects of the Acid 303 page, each proven by a red test (nothing repaired here). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h2400dp")
class Cherche18NotesAcidTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val screens = TestScreens()

    @After
    fun closeScreens() = screens.closeAll()

    private var acid by mutableStateOf(AcidPattern())
    private var selected by mutableIntStateOf(0)

    private fun show(step: AcidStep) {
        acid = AcidPattern().withStep(0, step)
        compose.setContent {
            PocketStudioTheme {
                AcidScreen(
                    acid = acid, playing = false, currentStep = -1, selected = selected,
                    actions = AcidActions(
                        selectStep = { selected = it },
                        editStep = { t -> acid = acid.withStep(selected, t(acid.steps[selected])) },
                        shiftRoot = { acid = acid.copy(root = acid.root + it) },
                    ),
                )
            }
        }
        compose.waitForIdle()
    }

    private fun chip(words: String) = compose.onNode(hasText(words) and isSelectable())

    /** An accented note is put to silence, then its accent is taken off: it stays silent. */
    @Test
    fun takingTheAccentOffASilentStepKeepsItSilent() {
        show(AcidStep(note = 3, gate = true, accent = true))
        chip("Note").performScrollTo().performClick()
        assertFalse("witness: the step is silent", acid.steps[0].gate)
        chip("Accent").performScrollTo().performClick()
        assertFalse("witness: the accent is off", acid.steps[0].accent)
        assertFalse("the silent step plays again", acid.steps[0].gate)
    }

    /** At the lowest octave, « Octave plus bas » changes nothing: a silent step stays silent. */
    @Test
    fun octaveDownAtTheLowestLeavesASilenceAlone() {
        show(AcidStep(note = 3, gate = false, octave = -1))
        compose.onNodeWithContentDescription("Octave plus bas").performScrollTo().performClick()
        assertFalse("the silent step plays again", acid.steps[0].gate)
    }

    @Test
    fun octaveDownIsGreyAtTheLowest() {
        show(AcidStep(note = 3, gate = true, octave = -1))
        compose.onNodeWithContentDescription("Octave plus bas").performScrollTo().assertIsNotEnabled()
    }

    private fun open(p: Project): RhythmViewModel {
        val id = "acid-c18-" + System.nanoTime()
        ProjectStore(File(app.filesDir, "projects")).save(id, p)
        com.pocketstudio.app.projects.CurrentProject.set(app, id)
        return screens.open { RhythmViewModel(app) }
    }

    /** Witness: « Base plus aiguë » past the highest kept is held there at once, nothing changes on reopening. */
    @Test
    fun witnessTheBaseNoteIsTheSameOnceTheProjectIsReopened() {
        val vm = open(Project(name = "Acid", acid = AcidPattern(root = 58).withStep(0, AcidStep(note = 0, gate = true))).sanitized())
        assertEquals("witness: the project opened", 58, vm.project.value.acid.root)
        repeat(5) { vm.shiftAcidRoot(1) }
        val heard = vm.project.value.acid.root
        assertTrue("witness: the base went up", heard > 58)
        runBlocking { vm.flushNow() }
        val again = screens.open { RhythmViewModel(app) }
        assertEquals("the base note changed by itself on reopening", heard, again.project.value.acid.root)
    }

    /** « Note de base » at its lowest: − does nothing, so it is grey. */
    @Test
    fun theBaseNoteIsGreyAtItsLowest() {
        val vm = open(Project(name = "Acid", acid = AcidPattern(root = 24).withStep(0, AcidStep(note = 0, gate = true))).sanitized())
        vm.shiftAcidRoot(-1)
        assertEquals("witness: it goes no lower", 24, vm.project.value.acid.root)
        show(AcidStep(note = 3, gate = true))
        acid = vm.project.value.acid
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Base plus grave").performScrollTo().assertIsNotEnabled()
    }
}
