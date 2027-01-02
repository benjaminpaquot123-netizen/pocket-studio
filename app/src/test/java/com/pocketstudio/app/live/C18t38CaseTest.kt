package com.pocketstudio.app.live

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.Project
import com.pocketstudio.model.Remix
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** C18-live-44, 45: TalkBack on the ■ of each track and on the bricks. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t38CaseTest {
    @get:Rule
    val compose = createComposeRule()

    private val song = Project().copy(scenes = listOf(Scene(), Scene()), remix = Remix(setId = "s", name = "Morceau", songBpm = 120.0, seconds = 180.0))

    private fun said(tag: String): String {
        val c = compose.onNodeWithTag(tag).fetchSemanticsNode().config
        return listOf(c.getOrNull(SemanticsProperties.ContentDescription), c.getOrNull(SemanticsProperties.Text)?.map { it.text }, c.getOrNull(SemanticsProperties.StateDescription), c.getOrNull(SemanticsProperties.Selected)).toString()
    }

    private fun state(tag: String): String? = compose.onNodeWithTag(tag).fetchSemanticsNode().config.getOrNull(SemanticsProperties.StateDescription)

    /** TalkBack: two tracks' ■ do not say the same thing. */
    @Test
    fun theStopsSayTheirTrack() {
        compose.setContent { PocketStudioTheme { LiveScreen(LiveScreenUi(song), LiveActions()) } }
        assertNotEquals(said("live_stop_${SongPart.DRUMS}"), said("live_stop_${SongPart.inst(0)}"))
        liveColumnsOf(song).forEach { c -> assertTrue("the ■ of « ${c.name} » names it: ${said("live_stop_${c.key}")}", c.name in said("live_stop_${c.key}")) }
    }

    /** TalkBack: a brick playing does not read as when it is off, nor a brick waiting. */
    @Test
    fun aBrickSaysItPlaysOrWaits() {
        var ui by mutableStateOf(LiveScreenUi(song))
        compose.setContent { PocketStudioTheme { LiveScreen(ui, LiveActions()) } }
        val off = listOf("live_row_0", "live_row_1").map(::said)
        ui = LiveScreenUi(song, grid = LiveState.on(0).copy(pendingRow = 1), playing = true)
        compose.waitForIdle()
        assertNotEquals("brick A plays", off[0], said("live_row_0"))
        assertNotEquals("brick B waits", off[1], said("live_row_1"))
        assertEquals("joue", state("live_row_0"))
        assertEquals("en attente", state("live_row_1"))
    }

    /** Witness: a cell says the same two things. */
    @Test
    fun aCellSaysItPlaysOrWaits() {
        val p = Project().copy(scenes = listOf(Scene(), Scene()))
        var ui by mutableStateOf(LiveScreenUi(p.copy(remix = song.remix)))
        compose.setContent { PocketStudioTheme { LiveScreen(ui, LiveActions()) } }
        val off = said("live_pad_${SongPart.REMIX}_0")
        ui = LiveScreenUi(p.copy(remix = song.remix), grid = LiveState.on(0), playing = true)
        compose.waitForIdle()
        assertNotEquals("the song's cell plays", off, said("live_pad_${SongPart.REMIX}_0"))
    }
}
