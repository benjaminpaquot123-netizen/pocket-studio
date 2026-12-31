package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.remix.SongInfo
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** S-n4-5 and S-91-5: the length and the pad numbers said are the ones heard and filled. */
@RunWith(RobolectricTestRunner::class)
class P35SongWordsTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()

    @After fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
        File(app.filesDir, "stems").deleteRecursively()
    }

    /** Project at 40 BPM, song of 20 s at 120: too far to stretch, it is heard at its own speed, 20 s. */
    @Test fun theSongTooFarFromTheTempoIsSaidWithTheLengthHeard() {
        val vm = open(Project().let { it.copy(drums = it.drums.toggle(0, 0), tempoBpm = 40.0) })
        // Each notice as it comes: « trop loin » follows this one at once.
        val notices = java.util.concurrent.CopyOnWriteArrayList<String>()
        val watch = CoroutineScope(Dispatchers.Unconfined).launch { vm.notice.collect { it?.let(notices::add) } }
        withSong(vm)
        watch.cancel()
        val said = notices.firstOrNull { it.contains("(") && it.contains(":") } ?: error("$notices")
        val (min, sec) = Regex("\\((\\d+):(\\d\\d)\\)").find(said)!!.destructured
        assertTrue(said, min.toInt() * 60 + sec.toInt() in 20..26)
    }

    @Test fun theVoiceCutSaysThePadsItFilled() {
        val taken = listOf(8, 10)
        val vm = open(Project().let { p -> p.copy(drums = taken.fold(p.drums) { d, i -> d.withSample(i, PadSample("own$i.wav", "A moi $i")) }) })
        withSong(vm)
        val before = files(vm)
        vm.splitVoice()
        waitUntil { files(vm) != before && vm.remixCut.value?.message?.isNotEmpty() == true }
        val filled = files(vm).indices.filter { files(vm)[it] != before[it] }.map { it + 1 }
        val said = vm.remixCut.value!!.message
        assertTrue("$said / $filled", filled.isNotEmpty() && 9 !in filled && 11 !in filled)
        val numbers = Regex("\\d+").findAll(said).map { it.value.toInt() }.toList()
        assertTrue("$said / $filled", filled.all { it in numbers } || (filled.first() in numbers && filled.last() in numbers))
        assertTrue("a pad left alone is not named: $said", 9 !in numbers && 11 !in numbers)
    }

    private fun files(vm: RhythmViewModel) = vm.project.value.drums.lanes.map { it.sample?.file }

    private fun withSong(vm: RhythmViewModel) {
        val dir = StemStore.dirFor(app, "p35-song")
        dir.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        vm.useSong(StemStore.commit(dir, "Ma chanson", 20.0, SongInfo(bpm = 120.0, firstBeat = 0.0, root = 9, minor = true)))
        waitUntil { vm.stemOverview.value != null }
    }

    private fun open(p: Project): RhythmViewModel {
        val id = "p35-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = object : P35Sink() {
            // Phrases of 1.2 s with 0.8 s of silence between them.
            override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray =
                FloatArray(buckets) { k -> if (k * 10L % buckets < buckets * 6L / 10) 0.5f else 0f }
        }
        val vm = RhythmViewModel(app)
        waitUntil { vm.project.value.name == id }
        return vm
    }

    private fun waitUntil(condition: () -> Boolean) {
        val end = System.currentTimeMillis() + 40_000
        while (!condition()) {
            check(System.currentTimeMillis() < end) { "never happened" }
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20))
            Thread.sleep(5)
        }
    }
}
