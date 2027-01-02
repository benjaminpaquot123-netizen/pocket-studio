package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.lifecycle.viewModelScope
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.ClosingSaves
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadTakeRecord
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.addAudioTrack
import com.pocketstudio.model.withPadsTrack
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.time.Duration

/** Lot P-34: « Annuler » after a pack (S-31-4, S-91-10, S-31-3) and the length of a performance (S-50-4). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class P34PadLiveUndoTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()

    @Before
    fun setUp() {
        File(app.filesDir, "projects").deleteRecursively()
        forgetPerfs()
    }

    @After
    fun tearDown() {
        ClosingSaves.awaitIdleBlocking(10_000)
        NativeEngine.sink = null
        forgetPerfs()
    }

    private fun forgetPerfs() {
        (KeptPerf::class.java.getDeclaredField("kept").apply { isAccessible = true }.get(null) as MutableMap<*, *>).clear()
        TakeUndo::class.java.getDeclaredField("lastTold").apply { isAccessible = true }.set(null, null)
    }

    private val home: Project = PadLive.newProject().let { it.copy(live = it.live.withAt(0, LiveClip("a.wav", "A", 4))) }

    private fun Project.packed(pack: String, file: String) = copy(live = live.withAt(0, LiveClip(file, "Neuf", 4)), padLive = padLive.withPack(0, pack))

    private fun PackUndo.told(song: Project, busy: Boolean = false) = follow(busy, song.live, canUndo = true, tempoBpm = 120.0, song = song)

    private fun ui(song: Project, takeDone: Boolean = false, perfSeconds: Int = 42, takeSeconds: Int = perfSeconds, busy: String? = null) = PadLiveUi(
        song.live, List(LivePads.ALL) { 0 }, page = 0, pack = song.padLive.packOf(0), playing = false, tempoBpm = 124.0, beatsPerBar = 4,
        canUndo = true, takeDone = takeDone, perfSeconds = perfSeconds, takeSeconds = takeSeconds, busy = busy,
        played = PlayedTakeUi.Ready, message = null, reserved = reservedPages(song),
    )

    private fun there(tag: String) = compose.onAllNodes(hasTestTag(tag)).fetchSemanticsNodes().isNotEmpty()

    // --- S-31-4 -------------------------------------------------------------------------------------------------------

    private var shown by mutableStateOf(ui(home))
    private var undone = 0

    private fun packThenBigPads() {
        compose.setContent {
            PocketStudioTheme { PadLiveScreen(shown, PadLiveActions(undo = { undone++ }), clockOf = { -1 }, still = true) }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("padlive_pack").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("padlive_pack_techno").performClick()
        shown = ui(home, busy = "Préparation du pack Techno…")
        compose.waitForIdle()
        shown = ui(home.packed("techno", "t.wav"))
        compose.waitForIdle()
        assertTrue("the offer after the pack", there("padlive_pack_offer"))
        compose.onNodeWithTag("padlive_more").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("padlive_party_open").performClick()
        compose.waitForIdle()
    }

    private fun pass(ms: Long) {
        compose.mainClock.advanceTimeBy(ms)
        compose.waitForIdle()
    }

    private fun back() {
        compose.onNodeWithTag("padlive_party_leave").performClick()
        compose.waitForIdle()
    }

    @Test
    fun theOfferOfAPackWaitsWhileBigPadsAreShown() {
        packThenBigPads()
        pass(PACK_UNDO_MS + 3_000)
        back()
        assertTrue("« Annuler » gone while it could not be seen", there("padlive_pack_offer"))
        pass(PACK_UNDO_MS + 1_000)
        assertTrue("« Annuler » leaves once it was seen long enough", !there("padlive_pack_offer"))
    }

    @Test
    fun theOfferTakenAfterBigPadsUndoesThePackOnce() {
        packThenBigPads()
        pass(PACK_UNDO_MS + 3_000)
        back()
        compose.onNodeWithTag("padlive_pack_undo").performClick()
        compose.waitForIdle()
        assertEquals(1, undone)
        assertTrue("taken, it leaves at once", !there("padlive_pack_offer"))
    }

    // --- S-91-10 ------------------------------------------------------------------------------------------------------

    /** A song whose tracks are all there, the first with nothing on it. */
    private val full: Project = generateSequence(home) { it.addAudioTrack() }.last()

    @Test
    fun thePadsPutOnAnEmptyTrackKeepTheOfferOfAPack() {
        for (heard in listOf(true, false)) {
            val undo = PackUndo()
            undo.chose("techno", full.live, full)
            undo.told(full, busy = true)
            val packed = full.packed("techno", "t.wav")
            undo.told(packed)
            assertEquals("techno", undo.offered?.pack)
            assertNull("no track can be added", packed.withPadsTrack("p.wav", 4.0, 0, PadTakeRecord(-1, 0, 16, 120.0), heard = heard))
            // What withPadsOnEmptyTrack (RvmPerformancePads.kt) writes.
            val track = packed.audioTracks.first { it.clip == null }
            val pads = com.pocketstudio.model.AudioClip("p.wav", com.pocketstudio.model.DefaultNames.PADS_LIVE, 4.0, start = 0, song = true, bpm = 120.0)
            val written = packed.copy(
                audioTracks = packed.audioTracks.map { t ->
                    if (t.id != track.id) t else if (heard) t.copy(clip = pads) else t.copy(previous = pads, older = t.otherTakes)
                },
            )
            assertEquals("no track added", packed.audioTracks.size, written.audioTracks.size)
            undo.told(written)
            assertEquals("the pads written on an empty track (heard: $heard)", "techno", undo.offered?.pack)
            undo.told(written.copy(audioTracks = written.audioTracks.map { it.copy(name = "Autre") }))
            assertNull("a track renamed since ends it", undo.offered)
        }
    }

    // --- S-31-3 -------------------------------------------------------------------------------------------------------

    @Test
    fun aSecondPackTouchedMeanwhileKeepsTheOffer() {
        val undo = PackUndo()
        undo.chose("techno", home.live, home)
        undo.told(home, busy = true)
        undo.chose("trap", home.live, home)  // not taken: the first one is on its way
        undo.told(home, busy = true)
        undo.told(home.packed("techno", "t.wav"))
        assertEquals("the pack that came", "techno", undo.offered?.pack)
    }

    /** The first pack failed: the next one chosen is offered back as ever. */
    @Test
    fun aPackChosenAfterAFailedOneIsTheOneOffered() {
        val undo = PackUndo()
        undo.chose("techno", home.live, home)
        undo.told(home, busy = true)
        undo.told(home)
        undo.chose("trap", home.live, home)
        undo.told(home, busy = true)
        undo.told(home.packed("trap", "t.wav"))
        assertEquals("trap", undo.offered?.pack)
    }

    // --- S-50-4 -------------------------------------------------------------------------------------------------------

    @Test
    fun aPerfFoundAgainIsSaidWithItsOwnLength() {
        val undo = TakeUndo()
        undo.follow(ui(home, takeDone = true, perfSeconds = 42, takeSeconds = 8))
        assertEquals("Annuler efface ta perf (0:08) du morceau.", undo.what)
    }

    private fun waitFor(what: String, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 15_000
        while (!done()) {
            assertTrue("never: $what", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    private class Sink(private val bench: com.pocketstudio.app.human.BenchEngine = com.pocketstudio.app.human.BenchEngine()) :
        com.pocketstudio.engine.CommandSink by bench {
        @Volatile var step = -1
        @Volatile var mark = -1
        override fun transportStep(): Int = step
        override fun transportPosition(): Double = step.toDouble()
        override fun songMarkStep(): Int = mark
    }

    /** A project with a performance just kept, saved. */
    private fun perf(id: String): RhythmViewModel {
        val sink = Sink()
        NativeEngine.sink = sink
        ProjectStore(File(app.filesDir, "projects")).save(id, home.copy(tempoBpm = 120.0).sanitized())
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        vm.livePadsSoundingForTest = emptySet()
        vm.togglePlay()
        sink.step = 5
        vm.togglePerformance()
        sink.step = 16
        sink.mark = 16
        vm.tickPerformance()
        sink.step = 18
        vm.toggleLive(0)
        sink.step = 60
        vm.togglePerformance()
        assertTrue("written: ${vm.take.value}", vm.take.value is TakeUi.Done)
        var saved = false
        vm.viewModelScope.launch { saved = vm.session.flush() }
        waitFor("saved") { saved }
        return vm
    }

    private fun again(id: String): RhythmViewModel {
        repeat(20) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); Thread.sleep(5) }
        ClosingSaves.awaitIdleBlocking(10_000)
        forgetPerfs()
        CurrentProject.set(app, id)
        return RhythmViewModel(app)
    }

    private fun offered(vm: RhythmViewModel, id: String): TakeUi.Done? {
        repeat(20) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); Thread.sleep(5) }
        return KeptPerf.follow(id, TakeUi.Ready, vm.project.value.song)
    }

    @Test
    fun thePerfIsFoundAgainAfterTheAppWasStartedAgain() {
        val done = perf("p34-perf").take.value as TakeUi.Done
        assertEquals("the performance and its place", done, offered(again("p34-perf"), "p34-perf"))
    }

    @Test
    fun aPerfClosedDoesNotComeBack() {
        val vm = perf("p34-closed")
        KeptPerf.note("p34-closed", vm.take.value as TakeUi.Done, vm.project.value.song)
        repeat(10) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)) }
        KeptPerf.forget("p34-closed")  // its ✕
        vm.dismissPerformance()
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications()
        assertNull(offered(again("p34-closed"), "p34-closed"))
    }

    /** Closed with ✕ once its project was opened again, the app still running. */
    @Test
    fun aPerfClosedInItsProjectOpenedAgainDoesNotComeBack() {
        val id = "p34-reopened"
        val first = perf(id)
        repeat(20) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); Thread.sleep(5) }
        ClosingSaves.awaitIdleBlocking(10_000)
        first.viewModelScope.cancel()
        CurrentProject.set(app, id)
        assertNotNull("offered again", offered(RhythmViewModel(app), id))
        KeptPerf.forget(id)  // its ✕
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications()
        assertNull(offered(again(id), id))
    }
}
