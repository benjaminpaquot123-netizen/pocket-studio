package com.pocketstudio.app.human

import android.app.Application
import android.os.Looper
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.padlive.ChallengeUi
import com.pocketstudio.app.padlive.PadLiveActions
import com.pocketstudio.app.padlive.PadLiveScreen
import com.pocketstudio.app.padlive.PadLiveUi
import com.pocketstudio.app.padlive.PlayedTakeUi
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.LiveStarter
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.CompletableDeferred
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Duration

/**
 * Tour 11, lot T11-RESTES1: the two Pad Live verdicts of tour 5 left « non tranché », settled WITHOUT the bench
 * (no HumanTester, no BenchEngine, no seat): the app's own screen and view model only.
 * - T5-Ad-13 (seat A d #13: the finger hit « シートを閉じる », a sheet it never saw): the take's sheet is drawn, its
 *   buttons on the screen, as soon as the take ends; the sheet the seat did not see was the bench's reading → « banc ».
 * - T5-Ca-1 (seat C a #1: 16 empty « + » pads and a challenge frame with no level for a few seconds after « Défis »):
 *   the app opens the challenge on the « Live » project before its ready-to-play set is made, and shows the empty
 *   pads and the frame with no challenge while the set is made → « appli » (the making of the set, not the bench's).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class Tour11PadLiveVerdictsTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Sink : CommandSink {
        private var next = 1L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) = ExportResult.Ok
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    private val langBefore = I18n.lang

    @After
    fun tearDown() {
        NativeEngine.sink = null
        I18n.lang = langBefore
    }

    /** T5-Ad-13: « Ta prise : 11 mesures » and its three places are on the phone's screen as the take ends (Japanese, as the seat). */
    @Test
    fun theTakesSheetIsDrawnWithItsButtons() {
        I18n.lang = Lang.JA
        val pads = PadLive.placed(LivePads(), 0, LiveStarter.PADS.mapIndexed { i, p -> LiveClip("s$i.wav", p.name, if (p.oneShot) 1 else p.beats, p.oneShot, p.gain) })
        compose.setContent {
            PocketStudioTheme {
                PadLiveScreen(
                    PadLiveUi(pads, List(LivePads.ALL) { 0 }, page = 0, pack = "fete", playing = true, tempoBpm = 124.0, beatsPerBar = 4,
                        played = PlayedTakeUi.Done(11), emptyPad = "A13"),
                    PadLiveActions(), clockOf = { 0 }, still = true,
                )
            }
        }
        compose.waitForIdle()
        val screen = app.resources.displayMetrics.let { it.heightPixels.toFloat() }
        for (tag in listOf("padlive_take_pad", "padlive_take_brick", "padlive_take_drop")) {
            compose.onNodeWithTag(tag).assertIsDisplayed()
            val b = compose.onNodeWithTag(tag).fetchSemanticsNode().boundsInWindow
            assertTrue("$tag inside the screen: $b (screen $screen px)", b.top >= 0f && b.bottom <= screen && b.height > 0f)
        }
    }

    private fun idle() = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))

    private fun waitFor(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 20_000
        while (!ok()) {
            check(System.currentTimeMillis() < end) { "never: $what" }
            idle()
            Thread.sleep(10)
        }
    }

    /** T5-Ca-1, LP-26: « Défis » from the welcome on a new « Live » project: the pads are coming, then the challenge, no touch. */
    @Test
    fun theChallengeOpensOnEmptyPadsWhileTheSetIsMade() {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = Sink()
        val vm = RhythmViewModel(app)
        vm.livePadsSoundingForTest = emptySet()
        vm.session.edit { p -> PadLive.newProject().let { n -> p.copy(name = n.name, tempoBpm = n.tempoBpm, live = n.live, padLive = n.padLive) } }
        val made = CompletableDeferred<Map<Int, Pair<Pcm, Int>>>()
        // As PadLiveRoute does: the set asked for, then the challenge opened (challengeAsked), the set still being made.
        vm.fillLiveStarter { made.await() }
        vm.padLive.challenge.open()
        waitFor("the set being made") { vm.liveStarting.value }
        val page = (0 until PadLive.PAGE_SIZE).map { vm.project.value.live.clips.getOrNull(PadLive.pad(0, it)) }
        assertTrue("the pads are empty while the set is made: $page", page.all { it == null })
        // LP-26: never « il faut des pads coup » on the empty page: the challenge says its pads are coming.
        assertEquals("the frame says the pads are coming", ChallengeUi.Preparing, vm.padLive.challenge.ui.value)
        // The set made: the pads fill and the challenge comes, with no touch.
        made.complete(LiveStarter.PADS.indices.associateWith { Pcm(FloatArray(9_600 * 2), 2, 48_000) to 0 })
        waitFor("the set made") { !vm.liveStarting.value }
        vm.padLive.challenge.refresh()
        val filled = (0 until PadLive.PAGE_SIZE).count { vm.project.value.live.clips.getOrNull(PadLive.pad(0, it)) != null }
        assertTrue("the set fills the pads: $filled", filled >= LiveStarter.PADS.size.coerceAtMost(PadLive.PAGE_SIZE) - 1)
        assertTrue("the challenge comes: ${vm.padLive.challenge.ui.value}", vm.padLive.challenge.ui.value is ChallengeUi.Ready)
    }
}
