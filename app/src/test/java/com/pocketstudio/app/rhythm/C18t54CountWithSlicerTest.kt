package com.pocketstudio.app.rhythm

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** V1-197: the count before a pad's take shows with the slicer open too, and « Annuler » with it. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h860dp")
class C18t54CountWithSlicerTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private var cancelled = 0

    private var dismissed = 0

    private fun shown(task: SampleTask, slicer: Boolean = true) {
        val project = Project().let { p ->
            p.copy(drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l -> if (i == 0) l.copy(sample = PadSample("a.wav", "Klaxon")) else l }))
        }
        compose.setContent {
            PocketStudioTheme {
                RhythmScreen(project = project, transport = TransportUi(selectedPad = 0), live = { LiveUi() }, canUndo = false, canRedo = false,
                    actions = RhythmActions(cancelResample = { cancelled++ }, dismissSampleError = { dismissed++ }),
                    padSound = PadSoundUi(info = mapOf("a.wav" to SampleInfo(1.0, FloatArray(256) { 0.3f })),
                        task = task, slicer = if (slicer) SlicerUi("a.wav") else null))
            }
        }
        compose.waitForIdle()
    }

    @Test
    fun theCountShowsWithTheSlicerOpen() {
        shown(SampleTask.Busy("La prise commence dans 3…", cancellable = true))
        compose.onNodeWithText("La prise commence dans 3…").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("resample_cancel").performScrollTo().performClick()
        assertEquals(1, cancelled)
    }

    /** A take where nothing was heard says so there too. */
    @Test
    fun aTakeThatFailsIsSaidWithTheSlicerOpen() {
        shown(SampleTask.Failed("Rien n'a été entendu"))
        compose.onNodeWithText("Rien n'a été entendu", substring = true).performScrollTo().assertIsDisplayed()
    }

    /** A failure read before « Découper en tranches » does not follow into the slicer. */
    @Test
    fun aFailureReadBeforeIsGoneOnceTheSlicerOpens() {
        shown(SampleTask.Failed("Rien n'a été entendu"), slicer = false)
        compose.onNodeWithTag("edit_sample").performScrollTo().performClick()
        compose.onNodeWithTag("open_slicer").performScrollTo().performClick()
        assertEquals(1, dismissed)
    }
}
