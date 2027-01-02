package com.pocketstudio.app.session

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithTag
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

/** Lot P-17, V2-201 and V2-420: « Je touche une mesure plus loin : l'écran dit « Ensuite : … » comme dans la vue normale. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class P17NextSaidTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    /** Two parts of four bars; the second's second bar is at 200 dp. */
    private val song = Project(drums = DrumPattern(steps = 16).toggle(0, 0), song = listOf(SongPart(0, 4), SongPart(0, 4))).sanitized()

    private var ui by mutableStateOf(TimelineUi(song, timelineRows(song), playing = true, songIndex = 0, upcoming = 1))
    private val played = ArrayList<Int>()

    private fun show(embedded: Boolean, queued: (Int) -> Unit = {}) {
        compose.setContent {
            PocketStudioTheme { TimelineScreen(ui, TimelineActions(playPart = { played += it; queued(it) }), barDp = 40.dp, embedded = embedded) }
        }
        compose.waitForIdle()
    }

    private fun touchBar(x: Float) {
        compose.onNodeWithTag("timeline_ruler").performTouchInput { click(Offset(x, height - 4f)) }
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitForIdle()
    }

    private fun said() = compose.onAllNodesWithTag("tl_next_said", useUnmergedTree = true).fetchSemanticsNodes()
        .map { n -> n.config[SemanticsProperties.Text].joinToString("") { it.text } }

    private fun aTouchSaysWhatComesNext(embedded: Boolean) {
        show(embedded)
        assertEquals("nothing was asked yet", emptyList<String>(), said())
        touchBar(200f)
        assertEquals(listOf(1), played)
        assertEquals(listOf("Ensuite : " + song.sceneTitle(0)), said())
        ui = TimelineUi(song, timelineRows(song), playing = true, songIndex = 1, upcoming = 0)
        compose.waitForIdle()
        assertEquals("the part asked for plays: the word goes", emptyList<String>(), said())
    }

    @Test
    fun aTouchOnALaterBarSaysWhatComesNext() = aTouchSaysWhatComesNext(embedded = false)

    @Test
    fun theViewInsideTheSongSaysItToo() = aTouchSaysWhatComesNext(embedded = true)

    /** The app queues the part a moment after the touch. */
    @Test
    fun aPartQueuedOutOfTurnIsSaidToo() {
        ui = TimelineUi(song, timelineRows(song), playing = true, songIndex = 1, upcoming = -1)
        show(false) { ui = TimelineUi(song, timelineRows(song), playing = true, songIndex = 1, upcoming = it) }
        touchBar(20f)
        assertEquals(listOf("Ensuite : " + song.sceneTitle(0)), said())
    }

    @Test
    fun aSongAtRestSaysNothingOfTheNextPart() {
        ui = TimelineUi(song, timelineRows(song))
        show(false)
        touchBar(200f)
        assertEquals(emptyList<String>(), said())
    }

    /** The loop on the second part alone: once it plays, it is also the one that comes next. */
    @Test
    fun thePartLoopedAloneDropsTheWordOnceItPlays() {
        ui = TimelineUi(song, timelineRows(song), playing = true, songIndex = 0, upcoming = 1, loop = 1..1)
        show(false)
        touchBar(200f)
        assertEquals(listOf("Ensuite : " + song.sceneTitle(0)), said())
        ui = TimelineUi(song, timelineRows(song), playing = true, songIndex = 1, upcoming = 1, loop = 1..1)
        compose.waitForIdle()
        assertEquals("it plays: the word goes", emptyList<String>(), said())
    }
}
