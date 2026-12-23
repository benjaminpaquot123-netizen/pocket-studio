package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.allScenes
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** C18T-80: the part heard makes room for the phrase recorded over it. */
@RunWith(RobolectricTestRunner::class)
class C18t80PlaceTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() {
        idle(300)
        NativeEngine.sink = null
        com.pocketstudio.app.projects.CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun idle(ms: Long = 20) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    /** Scenes A and B of one bar, the song A B, playing. */
    private fun song(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.toggleHit(0, 0); vm.duplicateScene(); vm.toggleHit(0, 4)
        vm.selectScene(0)
        listOf(0, 1).forEach(vm::addSongPart)
        vm.playingForTest = true
        return vm
    }

    private fun onRow(step: Int = 0) = IntArray(LiveSlots.COUNT * 3) { i -> when (i % 3) { 0 -> LiveSlots.ROW_TAG; 1 -> LiveSlots.NO_LAUNCH; else -> step } }

    /** The steps of the melody's loop in A and in B, after ● Clavier while part [heard] plays and A is shown. */
    private fun loopsAfterTake(heard: Int): List<Int> {
        val vm = song()
        vm.togglePlay(); idle()
        vm.setFollowSong(false)
        vm.songPartSwappedForTest(heard, onRow(16 * heard)); idle()
        assertEquals(0, vm.project.value.scene)
        vm.recordTake(TakeSource.KEYS)
        return vm.project.value.allScenes.map { it.synthNotes.steps }
    }

    @Test
    fun aKeysTakeMakesRoomInThePartHeard() = assertEquals(listOf(16, 64), loopsAfterTake(1))

    @Test
    fun control_aKeysTakeMakesRoomInThePartShownWhenItIsHeard() = assertEquals(listOf(64, 16), loopsAfterTake(0))
}
