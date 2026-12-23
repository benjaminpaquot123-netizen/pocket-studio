package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.sounds.SoundBrowserUi
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Favorites
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.addTrack
import com.pocketstudio.model.track
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** CHERCHE-18, zone « rythme »: a kept 303 sound takes the place of hand-made settings without asking. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeAcidGardeTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Silent : CommandSink {
        private var next = 1L
        override fun sceneSwaps(): Int = 0
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    @After
    fun end() {
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
        com.pocketstudio.app.projects.CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 60_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    private fun open(): RhythmViewModel {
        val p = Project(song = listOf(SongPart(0))).addTrack("Basse")!!.addTrack("Lead")!!
        val id = "c18g-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p)
        com.pocketstudio.app.projects.CurrentProject.set(app, id)
        NativeEngine.sink = Silent()
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.tracks.size == p.tracks.size }
        vm.selectTrack(1)
        waitUntil("track 1 shown") { vm.selectedTrack.value == 1 }
        return vm
    }

    /** The very list of the 303's sounds the screen shows. */
    private fun browser(vm: RhythmViewModel): SoundBrowserUi {
        val made = Class.forName("com.pocketstudio.app.ui.AppRootKt").declaredMethods.first { it.name == "acidSoundBrowser" }.apply { isAccessible = true }
        return made.invoke(null, vm, vm.project.value, vm.favorites.value as Favorites, {}) as SoundBrowserUi
    }

    /** « Mon acide » kept, then knob 1 turned when [turned]. */
    private fun keptThen(turned: Boolean): Pair<RhythmViewModel, Int> {
        val vm = open()
        vm.saveAcidFavorite("Mon acide")
        val i = vm.favorites.value.acid.indexOfFirst { it.name == "Mon acide" }
        assertTrue("kept", i >= 0)
        if (turned) for (knob in 1..3) vm.setAcidSound(knob, if (vm.project.value.acid.sound.values()[knob] > 0.5f) 0.11f else 0.87f)
        return vm to i
    }

    @Test
    fun aKept303SoundAsksBeforeItReplacesMySettings() {
        val (vm, i) = keptThen(turned = true)
        val mine = vm.project.value.acid.sound
        assertNotEquals("turned by hand", vm.favorites.value.acid[i].sound, mine)
        browser(vm).pickFavorite(i)
        assertEquals("my settings stay until I say so", mine, vm.project.value.acid.sound)
        assertEquals("Mon acide", vm.keptAsk.value?.name)
    }

    /** Control: nothing of mine to lose, no question. */
    @Test
    fun control_nothingTurnedNoQuestion() {
        val (vm, i) = keptThen(turned = false)
        browser(vm).pickFavorite(i)
        assertNull(vm.keptAsk.value)
        assertEquals(vm.favorites.value.acid[i].sound, vm.project.value.acid.sound)
    }
}
