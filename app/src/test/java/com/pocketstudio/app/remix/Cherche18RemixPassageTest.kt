package com.pocketstudio.app.remix

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongImport
import com.pocketstudio.ui.PocketStudioTheme
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** CHERCHE-18, zone remix (red tests, nothing repaired): the start of the passage put in the project, « + » then « − ». */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18RemixPassageTest {
    @get:Rule val compose = createComposeRule()

    /** A song of 30 bars; the passage's start pushed [more] times, brought back [less] times: its first bar (from 1). */
    private fun firstBar(more: Int, less: Int): Int {
        val set = StemSet(File("trente"), "Trente", 60.0, 0L, SongInfo(bpm = 120.0, firstBeat = 0.0))
        var asked: SongImport? = null
        compose.setContent { PocketStudioTheme { SongImportSheet(set, Project(tempoBpm = 120.0), sections = { emptyList() }, put = { c, _ -> asked = c }, cancel = {}) } }
        compose.onNodeWithTag("import_passage").performScrollTo().performClick()
        repeat(more) { compose.onNodeWithTag("import_from_more").performScrollTo().performClick() }
        repeat(less) { compose.onNodeWithTag("import_from_less").performScrollTo().performClick() }
        compose.onNodeWithTag("import_go").performClick()
        compose.waitForIdle()
        return asked!!.fromBar + 1
    }

    @Test
    fun backFromTheEndTheStartsAreTheSameAsOnTheWay() {
        val bar = firstBar(more = 9, less = 2)
        assertTrue("1, 5, 9… on the way, bar $bar on the way back", (bar - 1) % 4 == 0)
    }

    @Test
    fun control_backFromTheMiddleTheStartsAreTheSame() = assertEquals(9, firstBar(more = 3, less = 1))
}
