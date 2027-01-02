package com.pocketstudio.app.session

import androidx.activity.ComponentActivity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.app.ui.timelineRows
import com.pocketstudio.model.*
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot P-17, S-morceau-1: « Écran large de 532 à 599 dp de haut : je garde les grandes pistes de la Ligne du temps. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w700dp-h560dp")
class P17TallRowsTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private fun rowHeight(): Float {
        val p = Project(song = listOf(SongPart(0, 4), SongPart(0, 4))).sanitized()
        val rows = listOf(TimelineRow(SongPart.DRUMS, "Batterie", Color.Blue), TimelineRow(SongPart.inst(0), "Notes", Color.Green))
        compose.setContent { PocketStudioTheme { TimelineScreen(TimelineUi(p, rows), TimelineActions()) } }
        return with(compose.density) { compose.onNodeWithTag("timeline_header_${SongPart.DRUMS}", useUnmergedTree = true).fetchSemanticsNode().size.height.toDp().value }
    }

    @Test
    @Config(qualifiers = "w700dp-h532dp")
    fun aWideScreen532HighKeepsTheTallRows() = rowHeight().let { assertTrue("rows of $it dp", it > ROW_MAX.value + 1f) }

    @Test
    @Config(qualifiers = "w700dp-h598dp")
    fun aWideScreen598HighKeepsTheTallRows() = rowHeight().let { assertTrue("rows of $it dp", it > ROW_MAX.value + 1f) }

    @Test
    @Config(qualifiers = "w700dp-h520dp")
    fun aLowerScreenKeepsTheSmallRows() = rowHeight().let { assertTrue("rows of $it dp", it <= ROW_MAX.value + 1f) }
}
