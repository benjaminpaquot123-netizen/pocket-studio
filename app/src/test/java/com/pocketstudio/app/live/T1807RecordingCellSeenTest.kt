package com.pocketstudio.app.live

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** V2-012: « J'enregistre dans une case : elle reste visible jusqu'à la fin de la prise. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h640dp-xxhdpi")
class T1807RecordingCellSeenTest {
    @get:Rule
    val compose = createComposeRule()

    private fun wholeWhileRecording(key: String, scene: Int) {
        val p = Project(
            drums = DrumPattern().toggle(0, 0), scenes = List(8) { Scene(Scene.NAMES[it]) }, liveRows = 8,
            tracks = List(7) { InstrumentTrack(it + 1, "Piste ${it + 1}", color = it) },
        ).sanitized()
        var rec by mutableStateOf<CellRecording?>(null)
        compose.setContent { PocketStudioTheme { LiveScreen(LiveScreenUi(p, cellRecording = rec), LiveActions()) } }
        compose.waitForIdle()
        rec = CellRecording(key, scene)
        compose.waitForIdle()
        val cell = compose.onNodeWithTag("live_pad_${key}_$scene", useUnmergedTree = true).fetchSemanticsNode()
        assertEquals("its height in view", cell.size.height.toFloat(), cell.boundsInRoot.height, 1f)
        assertEquals("its width in view", cell.size.width.toFloat(), cell.boundsInRoot.width, 1f)
    }

    @Test
    fun theLastRowComesIntoView() = wholeWhileRecording(SongPart.DRUMS, 7)

    @Test
    fun theLastColumnComesIntoView() = wholeWhileRecording(SongPart.inst(7), 6)

    @Test
    @Config(qualifiers = "w640dp-h360dp-land-xxhdpi")
    fun theLastRowComesIntoViewLyingDown() = wholeWhileRecording(SongPart.inst(7), 7)
}
