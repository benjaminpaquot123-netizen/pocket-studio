package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.activity.OnBackPressedDispatcher
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.LiveStarter
import com.pocketstudio.model.PadChallenge
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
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
import kotlin.math.PI
import kotlin.math.sin

/** Lot REP-T17-PADLIVE: what the Pad Live screen does with back, its line under the pads and an open challenge. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xxhdpi")
class RepT17PadliveScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val density get() = app.resources.displayMetrics.density

    private val starter: LivePads = PadLive.placed(
        LivePads(), 0, LiveStarter.PADS.map { p -> LiveClip("x.wav", p.name, if (p.oneShot) 1 else p.beats, p.oneShot, p.gain) },
    )
    private val packed: LivePads = PadLive.placed(LivePads(), 0, List(16) { LiveClip("t$it.wav", "Techno $it", 4) })

    private fun ui(
        pads: LivePads = starter, busy: String? = null, canUndo: Boolean = false, message: String? = null,
        challenge: ChallengeUi = ChallengeUi.Off, takeDone: Boolean = false,
    ) = PadLiveUi(
        pads, List(LivePads.ALL) { 0 }, page = 0, pack = "fete", playing = false, tempoBpm = 100.0, beatsPerBar = 4, busy = busy,
        canUndo = canUndo, message = message, challenge = challenge, takeDone = takeDone, perfSeconds = 42,
    )

    private fun ready() = ChallengeUi.Ready(PadChallenge.make(2, PadChallenge.shotsOf(starter, 0), 100.0)!!)

    private fun node(tag: String): SemanticsNode? = compose.onAllNodes(
        SemanticsMatcher("tag $tag") { it.config.getOrNull(SemanticsProperties.TestTag) == tag }, useUnmergedTree = true,
    ).fetchSemanticsNodes().firstOrNull()

    /** What shows of [tag], clipped by what scrolls, in dp. */
    private fun seen(tag: String): Rect = node(tag)!!.boundsInRoot.let { Rect(it.left / density, it.top / density, it.right / density, it.bottom / density) }

    private var shown by mutableStateOf(ui())
    private var closed = 0
    private lateinit var back: OnBackPressedDispatcher

    /** The screen as the route shows it: back closes Pad Live unless the screen takes it. */
    private fun show(actions: PadLiveActions = PadLiveActions()) = compose.setContent {
        back = LocalOnBackPressedDispatcherOwner.current!!.onBackPressedDispatcher
        BackHandler { closed++ }
        PocketStudioTheme { PadLiveScreen(shown, actions, clockOf = { -1 }, still = true) }
    }

    private fun pressBack() {
        compose.runOnUiThread { back.onBackPressed() }
        compose.waitForIdle()
    }

    /** T17-64: back closes the challenge and leaves me on my pads; the next one leaves. */
    @Test
    fun backClosesTheChallenge() {
        shown = ui(challenge = ready())
        show(PadLiveActions(challengeActions = ChallengeActions(close = { shown = ui() })))
        pressBack()
        assertEquals("Pad Live stays open", 0, closed)
        assertNull("the challenge is closed", node("padlive_challenge"))
        pressBack()
        assertEquals("then back leaves", 1, closed)
    }

    /** T17-65: back folds « Plus » and leaves me on my pads; the next one leaves. */
    @Test
    fun backFoldsMore() {
        show()
        compose.onNodeWithTag("padlive_more").performClick()
        compose.waitForIdle()
        assertNotNull(node("padlive_more_fold"))
        pressBack()
        assertEquals("Pad Live stays open", 0, closed)
        assertNull("« Plus » is folded", node("padlive_more_fold"))
        pressBack()
        assertEquals("then back leaves", 1, closed)
    }

    /** The pack « Techno » chosen, its pads come, its « Annuler » shows. */
    private fun loadThePack(takeDone: Boolean) {
        compose.onNodeWithTag("padlive_pack").performClick()
        compose.onNodeWithTag("padlive_pack_techno").performClick()
        compose.waitForIdle()
        shown = ui(packed, canUndo = true, takeDone = takeDone)
        compose.waitForIdle()
        assertNotNull("the pack's undo shows", node("padlive_pack_undo"))
    }

    /** T17-28: the pack's « Annuler » gone, the older kept perf's « Partager » does not come in its place; a new perf's does. */
    @Test
    fun theOldPerfDoesNotTakeThePlaceOfThePacksUndo() {
        shown = ui(takeDone = true)
        show()
        assertNotNull("the kept perf's line", node("padlive_perf"))
        loadThePack(takeDone = true)
        compose.mainClock.advanceTimeBy(PACK_UNDO_MS + 500)
        compose.waitForIdle()
        assertNull("the pack's undo left", node("padlive_pack_undo"))
        assertNull("no other button in its place", node("padlive_perf"))
        shown = ui(packed, canUndo = true)
        compose.waitForIdle()
        shown = ui(packed, canUndo = true, takeDone = true)
        compose.waitForIdle()
        assertNotNull("a new perf says itself", node("padlive_perf"))
    }

    /** T17-28 (review): the kept perf's line gave way to the pack's undo: « Partager » stays under « Plus ». */
    @Test
    fun theOldPerfKeepsItsShareUnderMore() {
        shown = ui(takeDone = true)
        show()
        loadThePack(takeDone = true)
        compose.mainClock.advanceTimeBy(PACK_UNDO_MS + 500)
        compose.waitForIdle()
        assertNull("the perf's line left", node("padlive_perf"))
        compose.onNodeWithTag("padlive_more").performClick()
        compose.waitForIdle()
        assertNotNull("« Partager » under « Plus »", node("padlive_share"))
    }

    /** T17-28 (review): a new perf in these 12 s: « Annuler » would take it away unasked, so it leaves and the perf says itself. */
    @Test
    fun aNewPerfEndsThePacksUndo() {
        show()
        loadThePack(takeDone = false)
        shown = ui(packed, canUndo = true, takeDone = true)
        compose.waitForIdle()
        assertNull("the pack's undo left", node("padlive_pack_undo"))
        assertNotNull("the new perf says itself", node("padlive_perf"))
    }

    /** T17-28, a tall phone: nor the tempo's « − / + ». */
    @Test
    @Config(qualifiers = "w411dp-h914dp-xxhdpi")
    fun theTempoDoesNotTakeThePlaceOfThePacksUndo() {
        show()
        assertNotNull("the tempo by the thumb", node("padlive_tempo_reach"))
        loadThePack(takeDone = false)
        compose.mainClock.advanceTimeBy(PACK_UNDO_MS + 500)
        compose.waitForIdle()
        assertNull("the pack's undo left", node("padlive_pack_undo"))
        assertNull("no other button in its place", node("padlive_tempo_reach"))
        // Something played since: the finger is elsewhere, the tempo is back.
        shown = PadLiveUi(packed, List(LivePads.ALL) { if (it == 0) 1 else 0 }, 0, "techno", playing = false, tempoBpm = 100.0, beatsPerBar = 4, busy = null, canUndo = true)
        compose.waitForIdle()
        assertNotNull("the tempo is back", node("padlive_tempo_reach"))
    }

    /** T17-99: with « Tempo calé » and « Ta prise est sur le pad A5 » both to say, where the take is comes first. */
    @Test
    fun whereTheTakeIsComesBeforeTheTempo() {
        shown = ui(message = "Ta prise est sur le pad A5.")
        compose.setContent {
            PocketStudioTheme {
                PadLiveScreen(shown, PadLiveActions(), clockOf = { -1 }, still = true, banner = { androidx.compose.material3.Text("Tempo calé sur Ma prise 1 : 100") })
            }
        }
        compose.onNodeWithText("Ta prise est sur le pad A5.")
        compose.onNodeWithTextGone("Tempo calé sur Ma prise 1 : 100")
        shown = ui()
        compose.waitForIdle()
        compose.onNodeWithText("Tempo calé sur Ma prise 1 : 100")
    }

    private fun words(): List<String> = compose.onAllNodes(SemanticsMatcher("text") { it.config.getOrNull(SemanticsProperties.Text) != null }, useUnmergedTree = true)
        .fetchSemanticsNodes().flatMap { n -> n.config[SemanticsProperties.Text].map { it.text } }

    @Suppress("UnusedReceiverParameter")
    private fun androidx.compose.ui.test.junit4.ComposeContentTestRule.onNodeWithText(text: String) = assertTrue("$text: ${words()}", text in words())

    @Suppress("UnusedReceiverParameter")
    private fun androidx.compose.ui.test.junit4.ComposeContentTestRule.onNodeWithTextGone(text: String) = assertTrue("$text shows", text !in words())

    /** T17-99: a take at the project's own tempo changes nothing: no word about the tempo. */
    @Test
    fun aTempoThatDidNotChangeIsNotSaid() {
        com.pocketstudio.engine.NativeEngine.sink = com.pocketstudio.app.human.BenchEngine()
        val id = "t17pl-" + System.nanoTime()
        ProjectStore(File(app.filesDir, "projects")).save(id, Project(name = "Vide").sanitized())
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        compose.setContent {
            PocketStudioTheme {
                PadLiveRoute(
                    vm, LocalLifecycleOwner.current, close = {}, browse = {}, openLive = {}, openEffects = {},
                    fete = { emptyMap() }, welcome = false, welcomed = {},
                )
            }
        }
        val tempo = vm.project.value.tempoBpm
        val pcm = Pcm(FloatArray((8 * 60.0 / tempo * 48_000).toInt() * 2) { i -> (0.3 * sin(2 * PI * 220 * (i / 2) / 48_000.0)).toFloat() }, 2, 48_000)
        assertTrue(vm.placeOnLivePad(0, pcm, "Ma prise 1", known = tempo))
        val end = System.currentTimeMillis() + 30_000
        while (vm.project.value.live.clips[0] == null) {
            check(System.currentTimeMillis() < end) { "the take never reached the pad" }
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20))
            Thread.sleep(5)
        }
        compose.waitForIdle()
        assertEquals("the tempo did not change", tempo, vm.project.value.tempoBpm, 0.0)
        assertNull("no word about it", node("tempo_banner"))
    }

    @After
    fun end() {
        com.pocketstudio.engine.NativeEngine.sink = null
    }

    /** T17-34: a challenge opens: « Écouter » and « À moi ! » are whole on the screen, nothing scrolled. */
    private fun bothButtonsShow() {
        show()
        shown = ui(challenge = ready())
        compose.waitForIdle()
        val h = node("padlive")!!.size.height / density
        for (tag in listOf("padlive_challenge_listen", "padlive_challenge_go")) {
            val b = seen(tag)
            assertTrue("$tag shows ${b.height} dp ($b in $h)", b.height >= 47.5f)
            assertTrue("$tag is whole: $b", b.height >= node(tag)!!.size.height / density - 0.5f)
        }
    }

    @Test
    fun theChallengesButtonsShowOnASmallPhone() = bothButtonsShow()

    @Test
    @Config(qualifiers = "w360dp-h780dp-xxhdpi")
    fun theChallengesButtonsShowOnAPhone() = bothButtonsShow()

    @Test
    @Config(qualifiers = "w411dp-h914dp-xxhdpi")
    fun theChallengesButtonsShowOnATallPhone() = bothButtonsShow()

    @Test
    @Config(qualifiers = "w780dp-h360dp-land-xxhdpi")
    fun theChallengesButtonsShowLyingDown() = bothButtonsShow()
}
