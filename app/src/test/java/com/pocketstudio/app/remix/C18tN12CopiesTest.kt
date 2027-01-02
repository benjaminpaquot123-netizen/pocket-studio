package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** C18T-N12, V2-001: « Envoyer encore » puts a copy on another pad and says which; with no pad free, it promises nothing. */
// S-55-3 (REP-GEL): a Live pad is said by its page and number (« pad A1 »), no more « pad live 1 ».
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class C18tN12CopiesTest {
    @get:Rule val compose = createComposeRule()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    @After
    fun tearDown() = scope.cancel()

    /** A minute of a steady sound: no piece of it is silent. */
    private class Song : StemSource {
        override val frames = 48_000L * 60
        override val songBpm = 0.0
        override val firstBeatFrame = 0L
        override val fittedBpm = 0.0
        override fun read(stem: Int, start: Long, count: Long, fitted: Boolean): FloatArray =
            FloatArray(maxOf(0L, minOf(count, frames - start)).toInt() * 2) { 0.3f }
    }

    private class Host(val real: WorkshopTestKit.RouterHost) : StemBoardHost by real {
        override suspend fun <T> withSong(setId: String, block: (StemSource) -> T): T? = block(Song())
    }

    private val host = Host(WorkshopTestKit.RouterHost(WorkshopTestKit.project("song")))
    private val router = StemBoardRouter(scope, host, WorkshopTestKit.Edits(), WorkshopTestKit.Player())
    private val model = CutTestKit.model(CutTestKit.cuts(4))

    private fun show() = compose.setContent {
        com.pocketstudio.ui.PocketStudioTheme { CutScreen(BoardTestKit.ui(), router, onClose = {}, model = model) }
    }

    private fun tick(vararg pieces: Int) {
        compose.runOnIdle {
            model.chosen.toList().filter { it !in pieces }.forEach(model::toggleChosen)
            pieces.filter { it !in model.chosen }.forEach(model::toggleChosen)
        }
        compose.waitForIdle()
    }

    private fun touch(tag: String) {
        compose.onNodeWithTag(tag).performClick()
        compose.waitForIdle()
    }

    private fun pads() = host.real.livePuts.map { it.first }

    private fun fillEveryPad() {
        val p = host.real.p
        host.real.p = p.copy(live = (0 until LivePads.MAX).fold(p.live) { live, i -> if (live.at(i) == null) live.with(i, LiveClip("full$i.wav", "Plein $i")) else live })
    }

    @Test
    fun sendAgainPutsACopyOnAnotherFreePadAndSaysWhich() {
        show()
        tick(0)
        touch("cut_to_pads")
        assertEquals(listOf(0), pads())
        tick(0)
        touch("cut_to_pads")
        touch("cut_pads_again_yes")
        assertEquals("« Envoyer encore » : a copy on the next pad (said: ${router.state.value.message})", listOf(0, 1), pads())
        val said = router.state.value.message.orEmpty()
        assertTrue("the pad is said: $said", said.contains("pad A2") && !said.contains("pas de copie"))
    }

    @Test
    fun sendAgainCopiesEveryPieceChosen() {
        show()
        tick(0, 1)
        touch("cut_to_pads")
        assertEquals(listOf(0, 1), pads())
        tick(0, 1)
        touch("cut_to_pads")
        touch("cut_pads_again_yes")
        assertEquals(listOf(0, 1, 2, 3), pads())
        val said = router.state.value.message.orEmpty()
        assertTrue("both pads are said: $said", said.contains("pad A3") && said.contains("pad A4"))
    }

    @Test
    fun withNoPadFreeNothingIsPromised() {
        show()
        tick(0)
        touch("cut_to_pads")
        fillEveryPad()
        tick(0)
        touch("cut_to_pads")
        compose.onAllNodesWithTag("cut_pads_again").assertCountEquals(0)
        assertEquals(listOf(0), pads())
        assertEquals("Les 16 pads live sont pris : vides-en un dans Live › Pads.", router.state.value.message)
        assertEquals("no pad asked for either: no sound is offered to be replaced", null, router.state.value.pick)
    }

    /** One pad left for two copies: the first takes it, the other is said to have none. */
    @Test
    fun aCopyLeftWithoutAPadIsSaid() {
        show()
        tick(0, 1)
        touch("cut_to_pads")
        fillEveryPad()
        host.real.p = host.real.p.let { it.copy(live = it.live.with(9, null)) }
        tick(0, 1)
        touch("cut_to_pads")
        touch("cut_pads_again_yes")
        assertEquals(listOf(0, 1, 9), pads())
        val said = router.state.value.message.orEmpty()
        assertTrue(said, said.contains("pad A10") && said.contains("Les 16 pads live sont pris"))
    }

    /** Witness: two quick touches (no question answered) still make no copy. */
    @Test
    fun theSamePieceSentTwiceUnaskedMakesNoCopy() {
        val sel = model.also { show(); tick(0) }.toSend().single()
        router.send(sel, StemDestination.Pad())
        router.send(sel, StemDestination.Pad())
        assertEquals(listOf(0), pads())
        assertTrue(router.state.value.message.orEmpty().contains("pas de copie"))
    }
}
