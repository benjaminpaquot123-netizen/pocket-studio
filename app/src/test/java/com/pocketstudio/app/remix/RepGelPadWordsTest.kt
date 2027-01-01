package com.pocketstudio.app.remix

import android.app.Application
import android.os.Looper
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.TestScreens
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.human.BenchMic
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.SampleTask
import com.pocketstudio.app.rhythm.recordOntoLivePad
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PieceUse
import java.time.Duration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/**
 * REP-GEL, S-55-3: « Les messages sur un pad du Live me disent sa page et son numéro (« pad B3 »), jamais « pad 19 »
 * seul. » What the cut board, a piece's badge and the microphone of a pad say.
 */
@RunWith(RobolectricTestRunner::class)
class RepGelPadWordsTest {
    @get:Rule val tmp = TemporaryFolder()
    @get:Rule val compose = createComposeRule()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private val screens = TestScreens()

    @After
    fun tearDown() {
        scope.cancel()
        BenchMic.unplug()
        screens.closeAll()
        NativeEngine.sink = null
    }

    private val sel = StemSelection("a", VOCALS_STEM, 0L, 48_000L)

    private fun host(): WorkshopTestKit.RouterHost {
        val store = CutShelfStore(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(store, "a", "Chanson A", 1)
        return WorkshopTestKit.RouterHost(WorkshopTestKit.project("zz"), store)
    }

    private fun router(host: StemBoardHost) = StemBoardRouter(scope, host, WorkshopTestKit.Edits(), WorkshopTestKit.Player())

    @Test
    fun aPieceSentToAPadSaysItsPageAndItsNumber() {
        val r = router(host())
        r.send(sel, StemDestination.Pad())
        val first = r.state.value.message.orEmpty()
        r.send(sel, StemDestination.Pad())
        val again = r.state.value.message.orEmpty()
        assertTrue("first: $first", "sur le pad A1." in first)
        assertTrue("again: $again", "est déjà sur le pad A1 : pas de copie." in again)
    }

    @Test
    fun aPadBroughtUpToDateOrLeftIsSaidByItsPage() {
        val host = host()
        val r = router(host)
        r.send(sel, StemDestination.LivePad(4))
        r.send(sel, StemDestination.LivePad(6))
        host.p = host.p.copy(live = host.p.live.withAt(6, LiveClip("mine.wav", "Mon solo")))
        r.send(sel, StemDestination.LivePads(listOf(4, 6)))
        val said = r.state.value.message.orEmpty()
        assertTrue(said, "Mis à jour : pad A5." in said && "Le pad A7 tient maintenant « Mon solo »" in said)
    }

    @Test
    fun aPiecesBadgeSaysThePageOnEveryPage() {
        var said = emptyList<String>()
        compose.setContent { said = listOf(4, 18).map { PieceUse(PieceUse.PAD, pad = it).label() } }
        compose.waitForIdle()
        assertEquals(listOf("Pad A5 du Live", "Pad B3 du Live"), said)
    }

    @Test
    fun aVoiceTakenOnAPadOfPageBSaysB3() {
        NativeEngine.sink = BenchEngine()
        BenchMic.plugIn()
        val vm = screens.open { RhythmViewModel(ApplicationProvider.getApplicationContext<Application>()) }
        assertTrue(vm.recordOntoLivePad(18))
        waitUntil("the take never ran", vm) { (vm.sampleTask.value as? SampleTask.Recording)?.let { it.seconds > 0.5f } == true }
        vm.stopRecording()
        waitUntil("the take never ended", vm) { vm.sampleTask.value == SampleTask.Idle && vm.project.value.live.at(18) != null && vm.done.value != null }
        assertEquals("Ta prise est sur le pad B3.", vm.done.value)
    }

    private fun waitUntil(what: String, vm: RhythmViewModel, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 20_000
        while (!check()) {
            assertTrue("$what: ${vm.sampleTask.value}", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); Thread.sleep(5)
        }
    }
}
