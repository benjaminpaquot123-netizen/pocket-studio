package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.TestScreens
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.library.SoundLibraryViewModel
import com.pocketstudio.app.midi.ControllerAction
import com.pocketstudio.app.midi.rhythmKnobHost
import com.pocketstudio.app.padlive.libraryTarget
import com.pocketstudio.app.ui.drumPadOnThisLivePad
import com.pocketstudio.app.ui.drumPadToLive
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.PadSample
import java.io.File
import java.time.Duration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/**
 * REP-GEL-2, S-55-3: « Les messages sur un pad du Live me disent sa page et son numéro (« pad B3 ») », page A like the
 * others (« pad A3 »): a sound on its way and arrived, a drum pad sent there, the library's title, a controller's pad.
 */
@RunWith(RobolectricTestRunner::class)
class RepGel2PadWordsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val screens = TestScreens()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private lateinit var vm: RhythmViewModel

    @Before
    fun setUp() {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = BenchEngine()
        vm = screens.open { RhythmViewModel(app) }
        idle()
    }

    @After
    fun tearDown() {
        scope.cancel()
        screens.closeAll()
        NativeEngine.sink = null
    }

    private fun idle() = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))

    private fun landed(pad: Int): String? {
        val until = System.currentTimeMillis() + 20_000
        while (vm.project.value.live.at(pad) == null || vm.sampleTask.value != SampleTask.Idle) {
            assertTrue("the sound never came: ${vm.sampleTask.value}", System.currentTimeMillis() < until)
            idle(); Thread.sleep(5)
        }
        idle()
        return vm.done.value
    }

    private val tone = Pcm(FloatArray(48_000) { kotlin.math.sin(it * 0.05).toFloat() * 0.5f }, 1, 48_000)

    private fun busy() = (vm.sampleTask.value as? SampleTask.Busy)?.message

    @Test
    fun aSoundPutOnAPadOfPageASaysItsPage() {
        assertTrue(vm.placeOnLivePad(2, tone, "Voix", 120.0, false))
        assertEquals("Pose du son sur le pad A3…", busy())
        assertEquals("« Voix » est sur le pad A3.", landed(2))
    }

    @Test
    fun control_aPadOfPageBAlreadySaysIt() {
        assertTrue(vm.placeOnLivePad(LivePads.MAX, tone, "Voix", 120.0, false))
        assertEquals("Pose du son sur le pad B1…", busy())
        assertEquals("« Voix » est sur le pad B1.", landed(LivePads.MAX))
    }

    @Test
    fun aSoundSentToTheFirstFreePadSaysItsPage() {
        vm.placeOnLive(tone, "Voix")
        assertEquals("Pose du son sur le pad A1…", busy())
        landed(0)
    }

    /** The grid is full: a bigger one opens, its first new pad is said the same way. */
    @Test
    fun aSoundThatOpensABiggerGridSaysItsPage() {
        val size = vm.project.value.live.size
        vm.session.edit { p -> p.copy(live = (0 until size).fold(p.live) { l, i -> l.with(i, LiveClip("$i.wav", "S$i")) }) }
        vm.placeOnLive(tone, "Voix")
        assertEquals("Pose du son sur le pad A${size + 1}…", busy())
        landed(size)
    }

    private fun drumSound() = vm.session.edit { p -> p.copy(drums = p.drums.withSample(0, PadSample("loop.wav", "Boucle"))) }

    @Test
    fun aDrumPadsSoundTakenOnALivePadSaysItsPage() {
        drumSound()
        drumPadOnThisLivePad(vm, 4, 0)
        assertEquals("« Boucle » est sur le pad A5.", vm.done.value)
    }

    @Test
    fun aDrumPadSentToTheLiveSaysItsPageTwice() {
        drumSound()
        val said = mutableListOf<String>()
        val library = screens.open { SoundLibraryViewModel(app) }
        repeat(2) { drumPadToLive(vm, library, scope, 0) { said += it }; idle() }
        assertEquals(listOf("« Boucle » est sur le pad A1.", "« Boucle » est déjà sur le pad A1 : pas de copie."), said)
    }

    /** The kit's own sound is made into one first: where it goes is said at once. */
    @Test
    fun aKitsSoundOnItsWaySaysItsPage() {
        val said = mutableListOf<String>()
        val library = screens.open { SoundLibraryViewModel(app) }
        drumPadToLive(vm, library, scope, 5) { said += it }
        assertTrue("$said", said.first().endsWith(" vers le pad A1…"))
    }

    @Test
    fun theLibrarysTitleSaysThePage() =
        assertEquals(listOf("le pad A1", "le pad A16", "le pad B1"), listOf(0, 15, 16).map { libraryTarget(it) })

    @Test
    fun aControllersPadSaysThePage() {
        vm.session.edit { p -> p.copy(live = p.live.with(1, LiveClip("b.wav", "Deux", 4))) }
        assertEquals("Pad A2", rhythmKnobHost(vm).act(ControllerAction.LivePad(1, 0.8f)))
    }
}
