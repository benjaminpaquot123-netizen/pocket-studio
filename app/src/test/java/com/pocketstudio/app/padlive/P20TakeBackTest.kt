package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.time.Duration

/**
 * P-20, R-n12-padlive: « Je quitte Pad Live pendant que ma boucle se range : au retour, « Annuler » me demande avant de
 * l'effacer. » and V2-260: « Je ne vois que les messages de ce que je viens de faire. »
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class P20TakeBackTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()

    private var open by mutableStateOf(true)

    private class Recorder(private val frames: Int) : ResampleSource {
        @Volatile var state = 0
        override fun start(seconds: Int): Long { state = 0; return 7L }
        override fun status(handle: Long): LongArray = longArrayOf(state.toLong(), if (state >= 1) frames.toLong() else 0L)
        override fun stop(handle: Long) { state = 2 }
        override fun finish(handle: Long): FloatArray = FloatArray(frames * 2) { i -> 0.25f * kotlin.math.sin(i * 0.003f) }
    }


    private fun shown(): RhythmViewModel {
        NativeEngine.sink = com.pocketstudio.app.human.BenchEngine()
        val id = "p20-" + System.nanoTime()
        val n = PadLive.newProject()
        ProjectStore(File(app.filesDir, "projects")).save(id, n.copy(live = n.live.withAt(0, LiveClip("a.wav", "Avant", 4))).sanitized())
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        vm.livePadsSoundingForTest = emptySet()
        compose.setContent {
            PocketStudioTheme {
                if (open) PadLiveRoute(
                    vm, LocalLifecycleOwner.current, close = {}, browse = {}, openLive = {}, openEffects = {},
                    fete = { emptyMap() }, welcome = false, welcomed = {},
                )
            }
        }
        compose.waitForIdle()
        return vm
    }

    private var held: java.util.concurrent.CountDownLatch? = null

    @After
    fun end() {
        held?.countDown()
        NativeEngine.sink = null
    }

    private fun until(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 15_000
        while (!ok()) {
            check(System.currentTimeMillis() < end) { "never: $what" }
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20))
            Thread.sleep(5)
        }
    }

    private fun there(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    private fun take(vm: RhythmViewModel) {
        val recorder = Recorder(Math.round(2 * 4 * 60.0 / vm.project.value.tempoBpm * 48_000).toInt())
        vm.padLive.played.sourceForTest = recorder
        vm.padLive.played.press()
        recorder.state = 1
        until("recording") { vm.padLive.played.ui.value is PlayedTakeUi.Recording }
        vm.padLive.played.press()
        until("the take") { vm.padLive.played.ui.value is PlayedTakeUi.Done }
        compose.waitForIdle()
    }

    /** The phone's files kept busy until the latch given is counted down: the take stays on its way. */
    private fun slowPhone(): java.util.concurrent.CountDownLatch {
        val free = java.util.concurrent.CountDownLatch(1).also { held = it }
        val taken = java.util.concurrent.CountDownLatch(64)
        repeat(64) { kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch { taken.countDown(); free.await() } }
        assertTrue("the phone's files are busy", taken.await(30, java.util.concurrent.TimeUnit.SECONDS))
        return free
    }

    private fun show(on: Boolean) {
        open = on
        compose.waitForIdle()
    }

    private fun onItsPad(vm: RhythmViewModel) = until("the take on its pad") { vm.project.value.live.at(1) != null }

    private fun undo() {
        // « Garder » leaves « Plus » open.
        if (!there("padlive_undo")) compose.onNodeWithTag("padlive_more").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("padlive_undo").performClick()
        compose.waitForIdle()
    }

    /** Left while the loop goes to its pad, back once it is there. */
    @Test
    fun leftWhileTheLoopGoesToItsPadUndoStillAsks() {
        val vm = shown()
        take(vm)
        val free = slowPhone()
        assertTrue(vm.padLive.played.placeOnPad())
        compose.waitForIdle()
        assertEquals("still on its way", null, vm.project.value.live.at(1))
        show(false)
        free.countDown()
        onItsPad(vm)
        val loop = vm.project.value.live.at(1)
        show(true)
        undo()
        assertTrue("« annuler » asks first (pad 2: ${vm.project.value.live.at(1)?.name})", there("padlive_undo_confirm"))
        assertEquals(loop, vm.project.value.live.at(1))
    }

    /** Left and back before it is there. */
    @Test
    fun backBeforeTheLoopIsOnItsPadUndoStillAsks() {
        val vm = shown()
        take(vm)
        val free = slowPhone()
        assertTrue(vm.padLive.played.placeOnPad())
        compose.waitForIdle()
        assertEquals("still on its way", null, vm.project.value.live.at(1))
        show(false)
        show(true)
        free.countDown()
        onItsPad(vm)
        compose.waitForIdle()
        undo()
        assertTrue("« annuler » asks first", there("padlive_undo_confirm"))
    }

    /** Its brick, reached meanwhile: asked too. */
    @Test
    fun leftWhileTheLoopGoesToItsBrickUndoStillAsks() {
        val vm = shown()
        take(vm)
        val free = slowPhone()
        assertTrue(vm.padLive.played.placeInBrick())
        compose.waitForIdle()
        show(false)
        free.countDown()
        until("in its brick") { vm.project.value.audioTracks.any { it.clip != null } }
        show(true)
        undo()
        assertTrue("« annuler » asks first", there("padlive_undo_confirm"))
    }

    /** Witness: something else was done after the take was on its pad: « annuler » takes that back, no take. */
    @Test
    fun anotherStepMadeMeanwhileIsNotTakenForTheTake() {
        val vm = shown()
        take(vm)
        val free = slowPhone()
        assertTrue(vm.padLive.played.placeOnPad())
        compose.waitForIdle()
        show(false)
        free.countDown()
        onItsPad(vm)
        vm.session.edit { it.copy(tempoBpm = it.tempoBpm + 7) }
        show(true)
        undo()
        assertTrue("no question about a take", !there("padlive_undo_confirm"))
        assertTrue("the take stays", vm.project.value.live.at(1) != null)
    }

    /** Witness: the take went to a brick meanwhile, then a sound comes on a pad: that sound is no take. */
    @Test
    fun aSoundPutOnAPadAfterABrickIsNotTakenForTheTake() {
        val vm = shown()
        take(vm)
        val free = slowPhone()
        assertTrue(vm.padLive.played.placeInBrick())
        compose.waitForIdle()
        show(false)
        free.countDown()
        until("in its brick") { vm.project.value.audioTracks.any { it.clip != null } }
        show(true)
        vm.session.edit { it.copy(live = it.live.withAt(5, LiveClip("b.wav", "Autre", 4))) }
        compose.waitForIdle()
        undo()
        assertTrue("no question about a take", !there("padlive_undo_confirm"))
        assertEquals(null, vm.project.value.live.at(5))
    }

    /** The take arrived, then its length changed on the Live's card: « annuler » takes the length back, it does not say « prise ». */
    @Test
    fun aLengthChangedOnTheTakesPadIsNotTakenForTheTake() {
        val vm = shown()
        take(vm)
        val free = slowPhone()
        assertTrue(vm.padLive.played.placeOnPad())
        compose.waitForIdle()
        show(false)
        free.countDown()
        onItsPad(vm)
        val put = vm.project.value.live.at(1)!!
        vm.session.edit { it.copy(live = it.live.withAt(1, put.copy(beats = 16))) }
        show(true)
        undo()
        assertTrue("no question about a take", !there("padlive_undo_confirm"))
        assertEquals("the length is back", put, vm.project.value.live.at(1))
    }

    /** Another sound is put on a pad while the take is still on its way: that sound is no take. */
    @Test
    fun anotherSoundPutBeforeTheTakeArrivesIsNotTakenForIt() {
        val vm = shown()
        take(vm)
        val free = slowPhone()
        assertTrue(vm.padLive.played.placeOnPad())
        compose.waitForIdle()
        show(false)
        vm.session.edit { it.copy(live = it.live.withAt(5, LiveClip("b.wav", "Autre", 4))) }
        show(true)
        undo()
        assertTrue("no question about a take", !there("padlive_undo_confirm"))
        assertEquals(null, vm.project.value.live.at(5))
        free.countDown()
        onItsPad(vm)
    }

    /** V2-260, witness: read once and gone, the same words said again under « Gros pads » (nothing shows there) are still to be read. */
    @Test
    fun theSameWordsSaidAgainUnseenAreStillSaid() {
        val vm = shown()
        take(vm)
        assertTrue(vm.padLive.played.placeOnPad())
        until("said") { compose.waitForIdle(); there("padlive_message") }
        val words = vm.padLive.played.message.value
        vm.padLive.played.messageShown()
        vm.session.edit { it.copy(live = it.live.withAt(1, null)) }
        compose.waitForIdle()
        if (!there("padlive_party_open")) compose.onNodeWithTag("padlive_more").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("padlive_party_open").performClick()
        compose.waitForIdle()
        take(vm)
        assertTrue(vm.padLive.played.placeOnPad())
        until("said again") { compose.waitForIdle(); vm.padLive.played.message.value == words }
        assertTrue("not shown there", !there("padlive_message"))
        show(false)
        show(true)
        assertTrue("words never read", there("padlive_message"))
    }

    /** V2-260: « Ta prise est sur le pad A2 » was said, Pad Live left at once: back later, it is an old word. */
    @Test
    fun aMessageSeenBeforeLeavingIsNotSaidAgainOnTheWayBack() {
        val vm = shown()
        take(vm)
        assertTrue(vm.padLive.played.placeOnPad())
        until("said") { compose.waitForIdle(); there("padlive_message") }
        show(false)
        show(true)
        assertTrue("an old message: ${vm.padLive.played.message.value}", !there("padlive_message"))
    }

    /** V2-260: the same with a word about a brick. */
    @Test
    fun theWordOfABrickIsNotSaidAgainOnTheWayBack() {
        val vm = shown()
        take(vm)
        assertTrue(vm.padLive.played.placeInBrick())
        until("said") { compose.waitForIdle(); there("padlive_message") }
        show(false)
        show(true)
        assertTrue("an old message: ${vm.padLive.played.message.value}", !there("padlive_message"))
    }

    /** Witness: a word said while Pad Live was closed is still to be read there. */
    @Test
    fun aWordNotReadYetIsStillSaid() {
        val vm = shown()
        take(vm)
        show(false)
        assertTrue(vm.padLive.played.placeOnPad())
        onItsPad(vm)
        show(true)
        until("said") { compose.waitForIdle(); there("padlive_message") }
    }
}
