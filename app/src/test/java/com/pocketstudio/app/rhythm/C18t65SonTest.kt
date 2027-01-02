package com.pocketstudio.app.rhythm

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot C18T-65, the pad's sound: a kit on its way or unreadable said in the Mode simple (C18-rythme-173), one semitone in the
 * singular (103), and « Son d'origine » clearing the error shown. Each `control…` shows the check telling right from wrong.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class C18t65SonTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() = TutoHints.reset()

    private var task by mutableStateOf<SampleTask>(SampleTask.Idle)
    private var cancelled = 0
    private var removed = 0

    private fun screen(simple: Boolean, shown: SampleTask, project: Project = Project()) {
        task = shown
        val actions = RhythmActions(dismissSampleError = { if (task is SampleTask.Failed) task = SampleTask.Idle }, cancelResample = { cancelled++ }, removeSampleOf = { removed++ })
        compose.setContent {
            PocketStudioTheme {
                RhythmScreen(project, TransportUi(selectedPad = 0), { LiveUi() }, canUndo = false, canRedo = false, actions = actions, padSound = PadSoundUi(task = task), simple = simple)
            }
        }
        compose.waitForIdle()
    }

    private fun said(text: String) = compose.onAllNodesWithText(text, substring = true, useUnmergedTree = true).fetchSemanticsNodes().size

    /** Mode simple: a kit that could not be read says so, as the other mode does. */
    @Test
    fun theModeSimpleSaysAKitCouldNotBeRead() {
        screen(simple = true, SampleTask.Failed("Ce pack illisible."))
        assertEquals("said on the screen", 1, said("Ce pack illisible."))
    }

    /** Mode simple: a kit on its way says so. */
    @Test
    fun theModeSimpleSaysAKitIsOnItsWay() {
        screen(simple = true, SampleTask.Busy("Kit Essai…"))
        assertEquals("said on the screen", 1, said("Kit Essai…"))
        compose.onAllNodesWithTag("resample_cancel").assertCountEquals(0)
    }

    @Test
    fun theModeSimpleCanStopAWorkThatCanBe() {
        screen(simple = true, SampleTask.Busy("Rendu…", cancellable = true))
        compose.onNodeWithTag("resample_cancel").performScrollTo().performClick()
        assertEquals(1, cancelled)
    }

    @Test
    fun control_theOtherModeSaysBoth() {
        screen(simple = false, SampleTask.Failed("Ce pack illisible."))
        assertEquals(1, said("Ce pack illisible."))
        task = SampleTask.Busy("Kit Essai…")
        compose.waitForIdle()
        assertEquals(1, said("Kit Essai…"))
    }

    private fun backToTheKitsSound(project: Project) {
        screen(simple = false, SampleTask.Failed("Fichier illisible."), project)
        assertEquals("the error, before", 1, said("Fichier illisible."))
        compose.onNodeWithTag("pad_settings").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("pad_sound_origin").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals("the error, after « Son d'origine »", 0, said("Fichier illisible."))
    }

    /** The file that could not be read never reached the pad, which kept the kit's sound. */
    @Test
    fun theKitsSoundTouchedClearsTheError() {
        backToTheKitsSound(Project())
        assertEquals("nothing to take off", 0, removed)
    }

    @Test
    fun theKitsSoundPutBackClearsTheError() {
        backToTheKitsSound(Project().let { it.copy(drums = it.drums.withSample(0, PadSample("k.wav", "Mon son"))) })
        assertEquals(1, removed)
    }

    private fun pitched(pitch: Float) {
        val p = Project()
        val project = p.copy(drums = p.drums.withSample(0, PadSample("k.wav", "Kick", pitch = pitch)))
        compose.setContent {
            PocketStudioTheme { PadSoundCard(project, 0, PadSoundUi(mapOf("k.wav" to SampleInfo(1.0, FloatArray(64) { 0.5f }))), RhythmActions()) }
        }
        compose.onNodeWithTag("edit_sample").performClick()
        compose.waitForIdle()
    }

    /** One semitone up is written in the singular. */
    @Test
    fun oneSemitoneIsSingular() {
        pitched(1f)
        assertEquals("plural", 0, said("+1 demi-tons"))
        assertEquals("singular", 1, said("+1 demi-ton"))
    }

    @Test
    fun control_twoSemitonesArePlural() {
        pitched(2f)
        assertTrue(said("+2 demi-tons") == 1)
    }
}
