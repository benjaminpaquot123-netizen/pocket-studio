package com.pocketstudio.app.session

import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.ui.timelineRows
import com.pocketstudio.model.*
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot P-17, S-45-9: « Je glisse le drapeau d'une partie : la partie voisine n'est pas coupée en deux. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class P17DropFlagTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    /** Part A in two pieces of two bars, then part B. */
    private val song = Project(drums = DrumPattern(steps = 16).toggle(0, 0)).copySceneTo(1).copy(song = listOf(SongPart(0, 2), SongPart(0, 2), SongPart(1, 2))).sanitized()

    private fun slide(from: Float, to: Float): Project {
        var moved = song
        compose.setContent { PocketStudioTheme { TimelineScreen(TimelineUi(song, timelineRows(song)), TimelineActions(movePart = { a, b -> moved = song.moveSongPart(a, b) }), barDp = 40.dp) } }
        compose.onNodeWithTag("timeline_ruler").performTouchInput {
            down(Offset(from, 8f))
            advanceEventTime(1_000)
            repeat(10) { moveBy(Offset((to - from) / 10f, 0f)) }
            up()
        }
        compose.waitForIdle()
        return moved
    }

    @Test
    fun aPartLetGoOverTheSecondPieceGoesBeforeTheWholePart() = assertEquals(listOf(1, 0, 0), slide(200f, 110f).song.map { it.scene })

    @Test
    fun aPartLetGoOverTheFirstPieceGoesBeforeTheWholePart() = assertEquals(listOf(1, 0, 0), slide(200f, 30f).song.map { it.scene })
}
