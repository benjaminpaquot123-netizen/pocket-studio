package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.TestScreens
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LivePads
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.human.BenchMic
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.time.Duration

/** V1-080: a voice recorded on a live pad plays once. */
@RunWith(RobolectricTestRunner::class)
class C18t57bVoiceOnPadTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val screens = TestScreens()
    private lateinit var vm: RhythmViewModel

    @Before
    fun plug() {
        NativeEngine.sink = BenchEngine()
        BenchMic.plugIn()
        vm = screens.open { RhythmViewModel(app) }
    }

    @After
    fun unplug() {
        vm.stopRecording()
        idle(300)
        BenchMic.unplug()
        screens.closeAll()
        NativeEngine.sink = null
    }

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 20_000
        while (!check()) {
            assertTrue("$what: ${vm.sampleTask.value}", System.currentTimeMillis() < until)
            idle(); Thread.sleep(5)
        }
    }

    @Test
    fun aVoiceOnALivePadPlaysOnce() {
        assertTrue(vm.recordOntoLivePad(3))
        waitUntil("the take never ran") { (vm.sampleTask.value as? SampleTask.Recording)?.let { it.seconds > 0.5f } == true }
        vm.stopRecording()
        waitUntil("the take never ended") { vm.sampleTask.value == SampleTask.Idle && vm.project.value.live.at(3) != null }
        idle(200)
        val clip = vm.project.value.live.at(3)!!
        assertTrue("the voice loops, and nothing says so", clip.oneShot)
        // « En boucle » chosen afterwards: as long as the sound lasts, as before.
        val p = vm.project.value
        val seconds = vm.padSamples.info.value[clip.file]!!.seconds
        assertEquals(LivePads.beatsFor(seconds, p.tempoBpm, p.beatsPerBar), clip.beats)
        vm.undo()
        idle(200)
        assertNull("one step takes the take back", vm.project.value.live.at(3))
    }
}
