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
    private fun saidWithATakeWaiting(kept: Int, waiting: List<String> = listOf("neuve"), live: Boolean = false): String {
        fun take(n: Int) = AudioClip("take$n.wav", "Prise numéro $n", seconds = 1.0)
        val clips = (kept downTo 1).map(::take)
        val track = AudioTrack(0, "Voix", clip = clips.first(), previous = clips.getOrNull(1), older = clips.drop(2))
        val vm = open(Project(audioTracks = listOf(track))) { folder ->
            val sound = Pcm(FloatArray(48_000) { 0.3f }, 1, 48_000)
            (clips.map { it.file } + waiting.map { "$it.wav" }).forEach { FloatWav.write(File(folder, "samples/$it").apply { parentFile!!.mkdirs() }, sound) }
            waiting.forEachIndexed { i, name ->
                val on = if (i == 0) clips.first().file else "${waiting[i - 1]}.wav"
                PendingTakes.write(folder, PendingTake(0, "$name.wav", name, 1.0, 120.0, replaces = on))
                Thread.sleep(20)  // read back by date
            }
            if (live) LiveTakeJournals.of(app).let { j ->
                j.write(TakeJournal(folder.name, takeId = "t1", start = 0, row = 0, playing = List(LiveSlots.COUNT) { 0 }, starts = List(LiveSlots.COUNT) { 0 }, end = 32))
                assertTrue(j.awaitIdle(5_000))
            }
        }
        val now = vm.project.value.audioTracks.single()
        assertEquals("the waiting take is not on its track", "${waiting.last()}.wav", now.clip?.file)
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

    /** A Live take waited too: what is said of it does not hide the take pushed out. */
    @Test
    fun aLiveTakeWaitingTooDoesNotHideTheOnePushedOut() {
        val said = saidWithATakeWaiting(AudioTrack.MAX_TAKES, live = true)
        assertTrue("the test's own hypothesis, the Live take is written: « $said »", said.contains("prise Live"))
        assertTrue("« Prise numéro 1 » went without a word: « $said »", said.contains("Prise numéro 1"))
    }

    /** Two pushed out: each one has its own sentence (« la plus ancienne » is one take). */
    @Test
    fun twoTakesPushedOutAreNamedOneByOne() {
        val said = saidWithATakeWaiting(AudioTrack.MAX_TAKES, waiting = listOf("neuve", "neuve2"))
        for (n in 1..2) assertTrue("take $n: « $said »", said.contains("(« Prise numéro $n »)"))
    }
}
