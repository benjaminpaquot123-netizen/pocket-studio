package com.pocketstudio.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.human.BenchMic
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.Tour6Shell
import com.pocketstudio.app.rhythm.SampleTask
import com.pocketstudio.engine.NativeEngine
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** V1-197: the count-in of a Live pad's microphone shows over the pad's sheet, with « Annuler ». */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp")
class C18t54LivePadCountTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @Before
    fun plug() {
        NativeEngine.sink = BenchEngine()
        BenchMic.plugIn()
    }

    @After
    fun end() {
        h.finish()
        BenchMic.unplug()
        NativeEngine.sink = null
    }

    private fun touchMicrophone() {
        h.start()
        shell.tap("tab_Live")
        shell.tap("live_tab_Pads")
        h.awaitTag("live_full_pad_0")
        shell.tap("live_full_pad_0")
        h.awaitTag("live_chooser_record")
        shell.tap("live_chooser_record")
    }

    @Test
    fun theCountShowsOverThePadsSheetThenTheTakeIsSaid() {
        touchMicrophone()
        assertTrue("the count is not over the sheet", shell.has("live_count"))
        assertTrue(shell.textOf("live_count"), "La prise commence dans" in shell.textOf("live_count"))
        assertTrue("it never records", shell.reached { shell.idle(100); (h.vm.sampleTask.value as? SampleTask.Recording)?.let { it.seconds > 0.5f } == true })
        shell.idle(100)
        assertFalse("the count stays", shell.has("live_count"))
        assertTrue("« Arrêter » is there", shell.has("live_chooser_stop"))
        shell.tap("live_chooser_stop")
        assertTrue("the take is not said", shell.reached { shell.idle(100); h.vm.done.value.orEmpty().isNotEmpty() })
        assertTrue("the take is on the pad", h.vm.project.value.live.at(0) != null)
    }

    @Test
    fun annulerOnTheCountNeverOpensTheMicrophone() {
        touchMicrophone()
        assertTrue("nothing to give up with", shell.has("live_count_cancel"))
        shell.tap("live_count_cancel")
        shell.idle(4_000)
        assertFalse(shell.has("live_count"))
        assertEquals(SampleTask.Idle, h.vm.sampleTask.value)
        assertEquals(0, BenchMic.opened)
    }
}
