package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.library.MySoundLibrary
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** C18T-85, taken from the « cherche » seats: a live pad kept in the library. Red before the lot's repair. */
@RunWith(RobolectricTestRunner::class)
class C18t85PadEnversTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 30_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            pass(20)
            Thread.sleep(5)
        }
    }

    /** [p] saved, [files] put beside it, then opened as the app does. */
    private fun open(p: Project, files: (File) -> Unit = {}): RhythmViewModel {
        val id = "ail-${System.nanoTime()}"
        store.save(id, p.copy(name = id))
        files(store.folder(id))
        CurrentProject.set(app, id)
        NativeEngine.sink = BenchEngine()
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id }
        return vm
    }

    // --- L6 ---

    /** A ramp that rises, on live pad 1 as [clip] plays it, kept in the library: its first and last levels. */
    private fun keptEnds(clip: LiveClip): Pair<Float, Float> {
        val rising = Pcm(FloatArray(4_800) { it / 4_800f * 0.9f + 0.01f }, 1, 48_000)
        val vm = open(Project(live = LivePads().withAt(0, clip))) { FloatWav.write(File(it, "samples/${clip.file}").apply { parentFile!!.mkdirs() }, rising) }
        val dir = MySoundLibrary.store(app)
        val before = dir.list().map { it.id }.toSet()
        assertTrue(vm.keepLivePadInLibrary(0))
        waitUntil("nothing was kept: ${vm.notice.value}") { dir.list().any { it.id !in before } }
        val kept = FloatWav.read(File(dir.dir, dir.list().first { it.id !in before }.file)).data
        return kept.first() to kept.last()
    }

    @Test
    fun controlALivePadPlayedStraightIsKeptAsHeard() {
        val (first, last) = keptEnds(LiveClip("ail.wav", "Montée"))
        assertTrue("$first then $last", first < last)
    }

    /** « À l'envers » on the pad: what is kept starts loud, as the pad is heard. */
    @Test
    fun aLivePadPlayedBackwardsIsKeptAsHeard() {
        val (first, last) = keptEnds(LiveClip("ail.wav", "Montée", reverse = true))
        assertTrue("kept straight: $first then $last", first > last)
    }

}
