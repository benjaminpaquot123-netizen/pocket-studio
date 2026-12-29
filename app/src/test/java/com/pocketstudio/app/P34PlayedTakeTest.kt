package com.pocketstudio.app

import android.app.Application
import android.os.Looper
import androidx.lifecycle.ViewModelStore
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.padlive.ChallengeUi
import com.pocketstudio.app.padlive.ResampleSource
import com.pocketstudio.app.padlive.PlayedTakeUi
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.app.rhythm.ClosingSaves
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/**
 * Lot P-34, « Enregistrer ce que je joue »: a take is not lost with the app or the project (S-t1801-1, N-57a-2), its end is
 * said (S-n10-7), a take not written while another is armed waits (S-05-2), its word goes with its brick (S-padlive-11), and
 * the limit said is the real one (S-05-3).
 */
@RunWith(RobolectricTestRunner::class)
class P34PlayedTakeTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Recorder(@Volatile var frames: Int, private val level: Float = 0.25f) : ResampleSource {
        @Volatile var state = 0
        override fun start(seconds: Int): Long { state = 0; return 7L }
        override fun status(handle: Long): LongArray = longArrayOf(state.toLong(), if (state >= 1) frames.toLong() else 0L)
        override fun stop(handle: Long) { state = 2 }
        override fun finish(handle: Long): FloatArray = FloatArray(if (state == 0) 0 else frames * 2) { i -> level * kotlin.math.sin(i * 0.003f) }
    }

    private lateinit var id: String
    private var store = ViewModelStore()

    @Before
    fun setUp() {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = com.pocketstudio.app.human.BenchEngine()
        id = project()
    }

    @After
    fun tearDown() {
        store.clear()
        ClosingSaves.awaitIdleBlocking(10_000)
        NativeEngine.sink = null
    }

    private fun project(): String = ("p34-" + System.nanoTime()).also { ProjectStore(File(app.filesDir, "projects")).save(it, PadLive.newProject().sanitized()) }

    private fun waitFor(what: String, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 15_000
        while (!done()) {
            assertTrue("never: $what", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    private fun settle() = repeat(40) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); Thread.sleep(5) }

    /** The project [which] opened, the one before closed (its screens and their work gone). */
    private fun open(which: String): RhythmViewModel {
        store.clear()
        ClosingSaves.awaitIdleBlocking(10_000)
        return page(which)
    }

    private fun page(which: String): RhythmViewModel {
        store = ViewModelStore()
        CurrentProject.set(app, which)
        return RhythmViewModel(app).also {
            it.livePadsSoundingForTest = emptySet()
            store.put("rhythm", it)
        }
    }

    /** The phone ended the app (no screen closed itself, its memory is gone), then [which] is opened. */
    private fun openAfterTheAppDied(which: String): RhythmViewModel {
        ClosingSaves.awaitIdleBlocking(10_000)
        val kept = Class.forName("com.pocketstudio.app.padlive.KeptTake").getDeclaredField("kept").apply { isAccessible = true }
        val memory = kept.get(null)
        if (memory is MutableMap<*, *>) memory.clear() else kept.set(null, null)
        return page(which)
    }

    private fun frames(vm: RhythmViewModel, bars: Int) = Math.round(bars * 4 * 60.0 / vm.project.value.tempoBpm * 48_000).toInt()

    private fun start(vm: RhythmViewModel, bars: Int = 2, level: Float = 0.25f): Recorder {
        val recorder = Recorder(frames(vm, bars), level)
        vm.padLive.played.sourceForTest = recorder
        vm.padLive.played.press()
        recorder.state = 1
        waitFor("recording") { vm.padLive.played.ui.value is PlayedTakeUi.Recording }
        return recorder
    }

    private fun record(vm: RhythmViewModel, bars: Int = 2, level: Float = 0.25f) {
        start(vm, bars, level)
        vm.padLive.played.press()
        waitFor("the take") { vm.padLive.played.ui.value is PlayedTakeUi.Done }
    }

    private fun isBack(vm: RhythmViewModel, bars: Int = 2) {
        settle()
        assertEquals("the take is lost", PlayedTakeUi.Done(bars), vm.padLive.played.ui.value)
    }

    private fun onAPad(vm: RhythmViewModel) = vm.project.value.live.all.count { it?.name?.startsWith("Ma prise") == true }

    // --- S-t1801-1 ----------------------------------------------------------------------------------------------------

    @Test
    fun theTakeWaitsAfterThePhoneClosedTheApp() {
        val vm = open(id)
        record(vm)
        val heard = vm.padLive.played.takeForTest!!.data
        val back = openAfterTheAppDied(id)
        isBack(back)
        assertTrue("another sound", heard.contentEquals(back.padLive.played.takeForTest!!.data))
        assertTrue(back.padLive.played.placeOnPad())
        waitFor("on its pad") { onAPad(back) == 1 }
        settle()
        // Placed, it does not come back.
        val again = openAfterTheAppDied(id)
        settle()
        assertEquals(PlayedTakeUi.Ready, again.padLive.played.ui.value)
    }

    @Test
    fun theTakeBeingRecordedWaitsWhenItsProjectIsClosed() {
        start(open(id))
        isBack(open(id))
    }

    @Test
    fun theTakeOfAnotherProjectDoesNotWipeTheFirst() {
        record(open(id), bars = 2)
        val other = project()
        record(open(other), bars = 3)
        isBack(open(id), 2)
        isBack(open(other), 3)
    }

    @Test
    fun aTakeThrownAwayDoesNotComeBackWithTheApp() {
        val vm = open(id)
        record(vm)
        vm.padLive.played.cancel()
        val back = openAfterTheAppDied(id)
        settle()
        assertEquals(PlayedTakeUi.Ready, back.padLive.played.ui.value)
    }

    /** Thrown away while the phone still looks for the takes of the project just opened. */
    @Test
    fun aTakeThrownAwayAsItsProjectOpensDoesNotComeBack() {
        record(open(id))
        val back = open(id)
        shadowOf(Looper.getMainLooper()).idle()  // the reading begins
        assertEquals(PlayedTakeUi.Done(2), back.padLive.played.ui.value)
        Thread.sleep(500)  // read, on its way to the screen
        back.padLive.played.cancel()
        settle()
        assertEquals(PlayedTakeUi.Ready, back.padLive.played.ui.value)
    }

    /** The phone is full, and the project is closed again before its take is back on the screen: it is only in memory. */
    @Test
    fun aTakeNotWrittenIsNotLostWhenItsProjectIsClosedAgainAtOnce() {
        val vm = open(id)
        val full = File(app.filesDir, "projects/$id/take")
        full.deleteRecursively()
        full.writeText("full")
        val end = java.util.concurrent.CountDownLatch(1)
        val recorder = Recorder(frames(vm, 2))
        vm.padLive.played.sourceForTest = object : ResampleSource by recorder {
            override fun finish(handle: Long): FloatArray { end.await(); return recorder.finish(handle) }
        }
        vm.padLive.played.press()
        recorder.state = 1
        waitFor("recording") { vm.padLive.played.ui.value is PlayedTakeUi.Recording }
        store.clear()
        page(id)
        shadowOf(Looper.getMainLooper()).idle()  // the reading begins
        end.countDown()
        ClosingSaves.awaitIdleBlocking(10_000)
        Thread.sleep(500)  // what was found is on its way to the screen
        isBack(open(id))
    }

    // --- S-n10-7 and N-57a-2: what the project just closed did is said --------------------------------------------------

    private fun saidAfter(which: String): String {
        val vm = open(which)
        settle()
        return vm.notice.value.orEmpty()
    }

    @Test
    fun aTakeEndedByTheProjectClosingIsSaid() {
        start(open(id))
        assertTrue(saidAfter(project()).contains("Ta prise s'est arrêtée avec le projet"))
        start(open(id))
        assertTrue(saidAfter(id).contains("Ta prise s'est arrêtée avec le projet"))
    }

    @Test
    fun anArmedTakeEndedByTheProjectClosingIsSaid() {
        val vm = open(id)
        vm.padLive.played.sourceForTest = Recorder(0)
        vm.padLive.played.press()
        assertEquals(PlayedTakeUi.Armed, vm.padLive.played.ui.value)
        assertTrue(saidAfter(project()).contains("La prise qui attendait s'est arrêtée avec le projet"))
    }

    @Test
    fun aChallengeEndedByTheProjectClosingIsSaid() {
        val vm = open(id)
        vm.session.edit { p -> p.copy(live = (0..3).fold(p.live) { l, i -> l.withAt(i, com.pocketstudio.model.LiveClip("k$i.wav", "Kick $i", 1, oneShot = true)) }) }
        vm.padLive.challenge.open(1)
        waitFor("the challenge") { vm.padLive.challenge.ui.value is ChallengeUi.Ready }
        vm.padLive.challenge.yourTurn()
        assertTrue(saidAfter(project()).contains("Ton défi s'est arrêté avec le projet"))
    }

    @Test
    fun aPerfEndedByTheProjectClosingIsSaid() {
        val vm = open(id)
        vm._take.value = com.pocketstudio.app.live.TakeUi.Recording(4)
        assertTrue(saidAfter(project()).contains("Ta perf s'est arrêtée avec le projet"))
    }

    @Test
    fun aTakeLeftWaitingInTheProjectClosedIsSaid() {
        record(open(id))
        assertTrue(saidAfter(project()).contains("Ta prise n'est pas perdue"))
        // Back in its project it is there to see: nothing more to say.
        assertEquals("", saidAfter(id))
    }

    /** The project's name is said as the rest of the app shows it. */
    @Test
    fun theProjectClosedIsNamedInMyLanguage() {
        ProjectStore(File(app.filesDir, "projects")).save(id, PadLive.newProject().copy(name = "Nouveau projet").sanitized())
        I18n.lang = Lang.EN
        try {
            record(open(id))
            val said = saidAfter(project())
            assertTrue(said, said.contains(DefaultNames.shown("Nouveau projet")) && "Nouveau projet" !in said)
        } finally {
            I18n.lang = Lang.FR
        }
    }

    /** Witness: nothing was playing, nothing is said. */
    @Test
    fun nothingRunningNothingIsSaid() {
        open(id)
        assertEquals("", saidAfter(project()))
    }

    // --- S-05-2 -------------------------------------------------------------------------------------------------------

    @Test
    fun aTakeNotWrittenWhileAnotherIsArmedIsNotLost() {
        val vm = open(id)
        record(vm, bars = 2)
        // The phone is full: the pads' folder cannot be written.
        val samples = File(app.filesDir, "projects/$id/samples")
        samples.deleteRecursively()
        samples.writeText("full")
        // The phone can answer within the tap: the take waits again before another one is armed, so once more.
        do assertTrue(vm.padLive.played.placeOnPad()) while (vm.padLive.played.ui.value is PlayedTakeUi.Done)
        start(vm, bars = 3)
        settle()
        assertTrue("said: ${vm.padLive.played.message.value} ${vm.notice.value}", listOfNotNull(vm.padLive.played.message.value, vm.notice.value).any { it.startsWith("Ta prise est gardée") })
        vm.padLive.played.press()
        waitFor("the second take") { vm.padLive.played.ui.value == PlayedTakeUi.Done(3) }
        samples.delete()
        assertTrue(vm.padLive.played.placeOnPad())
        waitFor("the second on its pad") { onAPad(vm) == 1 }
        waitFor("the first take back") { vm.padLive.played.ui.value == PlayedTakeUi.Done(2) }
        assertTrue(vm.padLive.played.placeOnPad())
        waitFor("both on pads") { onAPad(vm) == 2 }
    }

    // --- S-padlive-11 -------------------------------------------------------------------------------------------------

    @Test
    fun theWordOfTheBrickGoesWhenItIsUndoneOnAnotherScreen() {
        val vm = open(id)
        vm.padLive.shown = true
        record(vm)
        assertTrue(vm.padLive.played.placeInBrick())
        vm.padLive.shown = false
        waitFor("in its brick") { vm.notice.value.orEmpty().startsWith("Ta prise est dans une brique") }
        vm.undo()
        settle()
        assertNull(vm.notice.value)
        assertNull(vm.padLive.played.message.value)
    }

    // --- S-05-3 -------------------------------------------------------------------------------------------------------

    /** The tempo changed since the first take: the limit said is what the next one really holds. */
    @Test
    fun theLimitSaidAfterATempoChangeIsTheRealOne() {
        val vm = open(id)
        vm.setTempo(120.0)
        record(vm)
        vm.padLive.played.cancel()
        for (bpm in listOf(59.5, 48.0, 90.0)) {
            vm.setTempo(bpm)
            var asked = 0
            val recorder = Recorder(0)
            vm.padLive.played.sourceForTest = object : ResampleSource by recorder {
                override fun start(seconds: Int): Long { asked = seconds; return recorder.start(seconds) }
            }
            vm.padLive.played.press()
            val all = asked * 48_000
            recorder.frames = all - 3 * 48_000
            recorder.state = 1
            waitFor("the limit") { vm.padLive.played.message.value.orEmpty().startsWith("La prise s'arrête bientôt") }
            val said = vm.padLive.played.message.value!!.filter { it.isDigit() }.toInt()
            recorder.frames = all
            recorder.state = 2
            waitFor("the take") { vm.padLive.played.ui.value is PlayedTakeUi.Done }
            assertEquals("at $bpm", (vm.padLive.played.ui.value as PlayedTakeUi.Done).bars, said)
            vm.padLive.played.messageShown()
            vm.padLive.played.cancel()
        }
    }

    /** The tempo changed after the limit was said: the new number is said, and it is the real one. */
    @Test
    fun theLimitIsSaidAgainWhenTheTempoMovesAfterIt() {
        val vm = open(id)
        vm.setTempo(60.0)
        val recorder = Recorder(54 * 48_000)
        vm.padLive.played.sourceForTest = recorder
        vm.padLive.played.press()
        recorder.state = 1
        waitFor("the limit") { vm.padLive.played.message.value.orEmpty().contains("mesures au plus : 15") }
        vm.setTempo(30.0)
        waitFor("the limit again") { vm.padLive.played.message.value.orEmpty().contains("mesures au plus : 14") }
        recorder.frames = 61 * 48_000
        recorder.state = 2
        waitFor("the take") { vm.padLive.played.ui.value is PlayedTakeUi.Done }
        assertEquals(PlayedTakeUi.Done(14), vm.padLive.played.ui.value)
    }
}
