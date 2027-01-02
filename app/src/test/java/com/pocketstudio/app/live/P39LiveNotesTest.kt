package com.pocketstudio.app.live

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.rhythm.ClosingSaves
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.ui.liveActionsOf
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** Lot P-39, S-80-6: the page of keys left with a key down: the note kept ends there. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class P39LiveNotesTest {
    @get:Rule val compose = createComposeRule()
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun quiet() {
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
    }

    @Test
    fun aKeyHeldAsLiveNotesIsLeftEndsInWhatIsKept() {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = BenchEngine()
        val vm = RhythmViewModel(app).also { it.playingForTest = true }
        fun at(step: Double) { vm.recordPositionForTest = step; vm.playedClockForTest = step }
        var shown by mutableStateOf(true)
        compose.setContent {
            PocketStudioTheme {
                if (shown) LiveScreen(LiveScreenUi(vm.project.value, LiveState.on(0), clock = 0, playing = true), liveActionsOf(vm), initialTab = LivePanelTab.Notes)
            }
        }
        at(0.0)
        compose.onNodeWithTag("live_note_60").performTouchInput { down(center); advanceEventTime(150) }
        compose.waitForIdle()
        at(1.0)
        shown = false
        compose.waitForIdle()
        at(12.0)
        vm.keepPlayed()
        assertEquals("ticks", NoteClip.TICKS_PER_STEP, vm.project.value.instrumentTracks.first().notes.notes.single { it.pitch == 60 }.length)
    }
}
