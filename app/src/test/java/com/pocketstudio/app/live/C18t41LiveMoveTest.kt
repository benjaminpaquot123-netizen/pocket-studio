package com.pocketstudio.app.live

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveSlots
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** CHERCHE-18, zone live, fourth pass: a brick moved while it plays, the real microphone path of the audio cells. */
@RunWith(RobolectricTestRunner::class)
class C18t41LiveMoveTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Before
    fun fresh() {
        File(app.filesDir, "projects").deleteRecursively()
    }

    @After
    fun unplug() {
        opened?.stop()
        NativeEngine.sink = null
    }

    private var opened: RhythmViewModel? = null

    private fun threeBricks(): RhythmViewModel = RhythmViewModel(app).also { vm ->
        opened = vm
        vm.toggleHit(0, 0)
        vm.duplicateScene()
        vm.duplicateScene()
    }

    /** Brick C plays and is moved to F: Live lights it at its new place. */
    @Test
    fun aBrickMovedWhilePlayingStaysLitAtItsNewPlace() {
        val vm = threeBricks()
        vm.selectScene(2)
        vm.togglePlay()
        assertEquals(2, vm.liveGrid.value!!.slot(LiveSlots.DRUMS).playing)
        vm.moveScene(2, 5)
        assertEquals("the brick moved is the one shown", 5, vm.project.value.scene)
        assertEquals("the cell lit on Live", 5, vm.liveGrid.value!!.slot(LiveSlots.DRUMS).playing)
    }

    /** Brick B waits for the line and is moved to G: it waits at its new place, and the screens follow it there. */
    @Test
    fun aBrickMovedWhileWaitingWaitsAtItsNewPlace() {
        val vm = threeBricks()
        vm.selectScene(0)
        vm.togglePlay()
        vm.launchRow(1)
        assertEquals(1, vm.liveGrid.value!!.slot(LiveSlots.DRUMS).pending)
        vm.moveScene(1, 6)
        assertEquals("the cell waiting on Live", 6, vm.liveGrid.value!!.slot(LiveSlots.DRUMS).pending)
    }
}
