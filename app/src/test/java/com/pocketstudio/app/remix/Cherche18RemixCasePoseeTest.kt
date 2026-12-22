package com.pocketstudio.app.remix

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.SampleTask
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.cellHasContent
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/**
 * CHERCHE-18, zone « remix »: a cell of the Live recorded at the microphone, ended while a sound of the library is
 * still being placed in another cell.
 */
@RunWith(RobolectricTestRunner::class)
class Cherche18RemixCasePoseeTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))

    // Closed in [tearDown]: nothing is left running to the next test.
    private val screens = com.pocketstudio.app.TestScreens()

    @After
    fun tearDown() {
        screens.closeAll()
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun idle() = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 60_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            idle()
            Thread.sleep(5)
        }
    }

    /** The microphone into an audio cell, « ■ Fin »; [other]: a sound put in another cell just before the end. */
    private fun take(other: Boolean) {
        val drums = DrumPattern().toggle(0, 0)
        val id = "case-posee-${System.nanoTime()}"
        store.save(id, Project(name = id, drums = drums, scenes = listOf(Scene("A", drums), Scene("B", drums)), scene = 0).sanitized())
        CurrentProject.set(app, id)
        NativeEngine.sink = BenchEngine()
        val vm = screens.open { RhythmViewModel(app) }
        waitUntil("the project never opened") { vm.project.value.name == id }
        vm.addAudioTrack()
        vm.addAudioTrack()
        val (mine, theirs) = vm.project.value.audioTracks.map { SongPart.audio(it.id) }
        val rate = 48_000
        val perStep = rate * 15.0 / vm.project.value.tempoBpm
        val data = FloatArray((38 * perStep).toInt()) { i -> if (i >= (4 * perStep).toInt()) 0.3f * kotlin.math.sin(i * 0.05f) else 0f }
        vm.cellMicForTest = Pcm(data, 1, rate) to 12.0
        vm.recordCell(mine, 0)
        idle()
        assertEquals(com.pocketstudio.app.live.CellRecording(mine, 0), vm.cellRecording.value)
        if (other) assertTrue("the other sound was refused", vm.placeInCell(theirs, 1, Pcm(FloatArray(rate) { 0.2f }, 1, rate), "Autre", oneShot = true))
        vm.stopCellRecording()
        waitUntil("the sounds are never placed") { vm.sampleTask.value !is SampleTask.Busy }
        repeat(20) { idle(); Thread.sleep(5) }
        if (other) assertTrue("the other sound never came", vm.project.value.cellHasContent(theirs, 1))
        assertTrue("the take is lost (said: ${vm.notice.value})", vm.project.value.cellHasContent(mine, 0))
    }

    @Test
    fun aTakeEndedWhileAnotherSoundIsPlacedIsKept() = take(other = true)

    @Test
    fun aTakeEndedAloneIsKept() = take(other = false)
}
