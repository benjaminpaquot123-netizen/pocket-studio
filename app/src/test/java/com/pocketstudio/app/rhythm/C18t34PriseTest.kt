package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** Lot C18T-34, AIL-37: a take put on its track at the opening pushes the oldest one out, by name. */
@RunWith(RobolectricTestRunner::class)
class C18t34PriseTest {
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

    /** What is said on opening a song whose track keeps [kept] takes, one more waiting since the app was closed. */
    private fun saidWithATakeWaiting(kept: Int): String {
        fun take(n: Int) = AudioClip("take$n.wav", "Prise numéro $n", seconds = 1.0)
        val clips = (kept downTo 1).map(::take)
        val track = AudioTrack(0, "Voix", clip = clips.first(), previous = clips.getOrNull(1), older = clips.drop(2))
        val waiting = PendingTake(0, "neuve.wav", "Neuve", 1.0, 120.0, replaces = clips.first().file)
        val vm = open(Project(audioTracks = listOf(track))) { folder ->
            val sound = Pcm(FloatArray(48_000) { 0.3f }, 1, 48_000)
            (clips.map { it.file } + "neuve.wav").forEach { FloatWav.write(File(folder, "samples/$it").apply { parentFile!!.mkdirs() }, sound) }
            PendingTakes.write(folder, waiting)
        }
        val now = vm.project.value.audioTracks.single()
        assertEquals("the waiting take is not on its track", "neuve.wav", now.clip?.file)
        val all = listOf(now.clip) + now.otherTakes
        assertEquals("the oldest take", kept < AudioTrack.MAX_TAKES, all.any { it?.file == "take1.wav" })
        return listOfNotNull(vm.notice.value, vm.done.value).joinToString(" ")
    }

    @Test
    fun controlATakeThatFitsIsSaidOnOpening() = assertTrue(saidWithATakeWaiting(2).contains("gardée"))

    @Test
    fun theOldestTakePushedOutOnOpeningIsNamed() {
        val said = saidWithATakeWaiting(AudioTrack.MAX_TAKES)
        assertTrue("« Prise numéro 1 » went without a word: « $said »", said.contains("Prise numéro 1"))
    }
}
