package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.guide.GuideTrack
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** CHERCHE-18, zone « rythme »: « Écouter seul » on a pad that has no hit in any part. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeMuetTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val sink = AloneEngineSink()

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun idle() = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))

    /** A kick on pad 1 only; « Écouter seul » asked for [lane]. True when a loop runs in which the sound has no hit, with nothing said. */
    private fun silentLoop(lane: Int): Boolean {
        val p = Project().let { it.copy(drums = it.drums.setHit(0, 0, true)) }
        val id = "mute-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p)
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 60_000
        while (vm.project.value.drums.lanes[0].hits.isEmpty()) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            idle()
            Thread.sleep(5)
        }
        vm.engineStarted()
        idle()
        vm.toggleAlone(AloneTarget.ofKey(GuideTrack.pad(lane)))
        idle()
        val hits = vm.project.value.allScenes.any { it.drums.lanes[lane].hits.isNotEmpty() }
        val looping = vm.alone.value != null && sink.playing
        println("lane $lane: hits=$hits alone=${vm.alone.value?.target} playing=${sink.playing} kick heard=${sink.heardPad(0)} notice=${vm.notice.value}")
        if (lane == 0) assertTrue("the kick alone loops", looping)
        return looping && !hits && vm.notice.value == null
    }

    @Test
    fun aPadWithoutAnyHitIsNotSaidToPlayInALoop() = assertFalse("a silent loop is announced as playing", silentLoop(6))

    @Test
    fun control_aPadWithAHitLoops() = assertFalse(silentLoop(0))
}
