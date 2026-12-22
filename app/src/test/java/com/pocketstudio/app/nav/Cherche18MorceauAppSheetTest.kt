package com.pocketstudio.app.nav

import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.model.Scene
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** CHERCHE-18, zone « morceau »: the part sheet in the app itself (the list « Parties » and the timeline). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class Cherche18MorceauAppSheetTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @After
    fun end() = h.finish()

    private fun openListSheet(part: Int) {
        shell.tap("structure_parts")
        shell.tap("part_menu_$part")
        assertTrue("the part's sheet opens", shell.has("part_sheet"))
    }

    /** Every scene taken: « Break » cannot make its own, the app says « Rien n'a changé », the sheet must not say « Fait ». */
    @Test
    fun theListsSheetNeverSaysDoneWhenNothingChanged() {
        h.start(simple = false) {
            songWithTracks()
            session.edit { p -> p.copy(scenes = List(Scene.MAX) { i -> p.scenes.getOrNull(i) ?: Scene(Scene.NAMES[i], p.scenes[0].drums, label = "P$i") }).sanitized() }
        }
        openListSheet(0)
        val before = h.vm.project.value
        shell.tap("part_break_4")
        assertEquals("nothing could change", before.song, h.vm.project.value.song)
        assertNotNull("the app says why", h.vm.notice.value)
        assertFalse("the sheet says: ${shell.textOf("part_sheet_done")}", shell.textOf("part_sheet_done").startsWith("Fait"))
    }

    /** « Fill à la fin » from the list: the sheet stays on its part and says it, as from the timeline. */
    @Test
    fun theListsSheetStaysAfterAFill() {
        h.start(simple = false) { songWithTracks(); session.edit { p -> p.copy(song = p.song.map { it.copy(repeats = 4) }).sanitized() } }
        openListSheet(1)
        val before = h.vm.project.value
        shell.tap("part_fill")
        assertNotEquals("the fill was not made", before, h.vm.project.value)
        shell.idle(600)
        assertTrue("the sheet closed under the finger", shell.has("part_sheet"))
    }

    private fun openTimelineSheet() {
        compose.onNodeWithTag("timeline_ruler").performTouchInput { click(Offset(12f, 6f)) }
        compose.waitForIdle()
        assertTrue("the part's sheet opens", shell.has("part_sheet"))
    }

    /** While a take records, the part is refused: the sheet must not say « Fait ». */
    @Test
    fun theTimelinesSheetNeverSaysDoneWhileRecording() {
        h.start(simple = false)
        // In the order of the hand: REC first, then the part's flag.
        compose.runOnUiThread { h.vm.toggleRecord() }
        shell.idle(100)
        openTimelineSheet()
        assertTrue("a take records", h.vm.recording.value)
        val before = h.vm.project.value
        shell.tap("part_fade_out")
        assertEquals("the app refuses it", before.automation, h.vm.project.value.automation)
        assertFalse("the sheet says: ${shell.textOf("part_sheet_done")}", shell.textOf("part_sheet_done").startsWith("Fait"))
    }
}
