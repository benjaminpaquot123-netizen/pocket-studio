package com.pocketstudio.app.session

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot SESSION-SYNTH, P-g10: every part is renamed from its sheet, the timeline's too. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class SessionSynthTimelineRenameTest {
    @get:Rule val compose = createComposeRule()

    private val song = Project().copy(song = listOf(SongPart(scene = 0), SongPart(scene = 1)))

    @Test
    fun theTimelineSheetRenamesThePart() {
        var opened = 0
        val more = timelinePartMore(song, 1, TimelineActions(renameScene = { _, _ -> }), rename = { opened++ })
        val ui = PartSheetUi(index = 1, title = "B", bars = 4, played = 1, first = false, energy = 3, songSize = 2)
        compose.setContent { PocketStudioTheme { PartSheetContent(ui, onIntent = {}, close = {}, more = more) } }
        compose.onNodeWithTag("part_rename_1").performScrollTo().performClick()
        assertEquals(1, opened)
    }

    @Test
    fun noRenameWithoutTheAction() {
        assertNull(timelinePartMore(song, 1, TimelineActions(), rename = {}).rename)
    }
}
