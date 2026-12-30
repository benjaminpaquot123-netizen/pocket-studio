package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.TestScreens
import com.pocketstudio.engine.NativeEngine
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

/** V1-197: a pad's microphone counts in before it listens, then says the take is kept (« Annuler » takes it back). */
@RunWith(RobolectricTestRunner::class)
class C18t54PadMicTest {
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
    fun aPadsTakeCountsInThenIsSaid() {
        vm.selectPad(2)
        vm.startRecording()
        val counted = vm.sampleTask.value
        assertTrue("no count-in: $counted", counted is SampleTask.Busy && "3" in counted.message)
        assertEquals("it listens before the count ends", 0, BenchMic.opened)
        waitUntil("the take never started") { (vm.sampleTask.value as? SampleTask.Recording)?.let { it.seconds > 0.5f } == true }
        vm.selectPad(5)
        vm.stopRecording()
        waitUntil("the take never landed") { vm.sampleTask.value == SampleTask.Idle }
        assertTrue("on the pad touched", vm.project.value.drums.lanes[2].sample != null)
        assertNull(vm.project.value.drums.lanes[5].sample)
        assertTrue("the take kept is not said: ${vm.done.value}", vm.done.value.orEmpty().isNotEmpty())
        vm.undoDone()
        assertNull(vm.project.value.drums.lanes[2].sample)
    }

    /** « Annuler » during the count: the microphone never opens. */
    @Test
    fun cancelledDuringTheCountTheMicrophoneNeverOpens() {
        vm.startRecording()
        idle(1_200)
        vm.cancelResample()
        assertEquals(SampleTask.Idle, vm.sampleTask.value)
        idle(4_000); Thread.sleep(100); idle(100)
        assertEquals(0, BenchMic.opened)
    }

    /** The same on a pad of the Live. */
    @Test
    fun aLivePadsTakeCountsInThenIsSaid() {
        val before = vm.project.value.live.at(3)
        vm.recordOntoLivePad(3)
        val counted = vm.sampleTask.value
        assertTrue("no count-in: $counted", counted is SampleTask.Busy && "3" in counted.message)
        assertEquals("it listens before the count ends", 0, BenchMic.opened)
        waitUntil("the take never started") { (vm.sampleTask.value as? SampleTask.Recording)?.let { it.seconds > 0.5f } == true }
        vm.stopRecording()
        waitUntil("the take never landed") { vm.sampleTask.value == SampleTask.Idle }
        waitUntil("the take kept is not said: ${vm.done.value}") { vm.done.value.orEmpty().isNotEmpty() }
        assertTrue("on the pad touched", vm.project.value.live.at(3) != before)
        vm.undoDone()
        assertEquals(before, vm.project.value.live.at(3))
    }

    /** « Annuler » during the count of a Live pad: the microphone never opens. */
    @Test
    fun cancelledDuringALivePadsCountTheMicrophoneNeverOpens() {
        vm.recordOntoLivePad(3)
        idle(1_200)
        vm.cancelResample()
        assertEquals(SampleTask.Idle, vm.sampleTask.value)
        idle(4_000); Thread.sleep(100); idle(100)
        assertEquals(0, BenchMic.opened)
        assertTrue(vm.done.value.isNullOrEmpty())
    }
}
