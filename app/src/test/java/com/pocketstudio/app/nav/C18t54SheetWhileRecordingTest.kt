package com.pocketstudio.app.nav

import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** C18-morceau-10: while a take records, the part's sheet of the timeline says the refusal, never « Fait ». */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class C18t54SheetWhileRecordingTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @After
    fun end() = h.finish()

    private fun openTimelineSheet() {
        compose.onNodeWithTag("timeline_ruler").performTouchInput { click(Offset(12f, 6f)) }
        compose.waitForIdle()
        assertTrue("the part's sheet opens", shell.has("part_sheet"))
    }

    @Test
    fun theTimelinesSheetNeverSaysDoneWhileRecording() {
        h.start(simple = false)
        compose.runOnUiThread { h.vm.toggleRecord() }
        shell.idle(100)
        openTimelineSheet()
        assertTrue("a take records", h.vm.recording.value)
        val before = h.vm.project.value
        shell.tap("part_fade_out")
        shell.idle(1000)
        assertEquals("the app refuses it", before.automation, h.vm.project.value.automation)
        val said = shell.textOf("part_sheet_done")
        assertFalse("the sheet says: $said", said.startsWith("Fait"))
        assertTrue("the sheet says why: $said", said.contains("enregistrement"))
    }

    @Test
    fun controlTheTimelinesSheetSaysDoneWhenItIs() {
        h.start(simple = false)
        openTimelineSheet()
        val before = h.vm.project.value
        shell.tap("part_fade_out")
        shell.idle(1000)
        assertNotEquals(before.automation, h.vm.project.value.automation)
        assertTrue(shell.textOf("part_sheet_done").startsWith("Fait"))
    }
}
