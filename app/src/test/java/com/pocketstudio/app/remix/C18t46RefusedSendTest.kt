package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.model.SongCuts
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** C18T-46, from CHERCHE-18: a piece whose send was refused is on no pad. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class C18t46RefusedSendTest {
    @get:Rule val compose = createComposeRule()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    @After
    fun tearDown() = scope.cancel()

    /** [seconds] of a song whose level at each frame is [level]. */
    private class Song(seconds: Int, private val level: (Long) -> Float) : StemSource {
        override val frames = 48_000L * seconds
        override val songBpm = 0.0
        override val firstBeatFrame = 0L
        override val fittedBpm = 0.0
        override fun read(stem: Int, start: Long, count: Long, fitted: Boolean): FloatArray {
            val n = maxOf(0L, minOf(count, frames - start)).toInt()
            return FloatArray(n * 2) { level(start + it / 2) }
        }
    }

    private class Host(val real: WorkshopTestKit.RouterHost, val song: StemSource) : StemBoardHost by real {
        override suspend fun <T> withSong(setId: String, block: (StemSource) -> T): T? = block(song)
    }

    @Test
    fun aSilentPieceRefusedIsNotSaidToBeOnAPad() {
        val host = Host(WorkshopTestKit.RouterHost(WorkshopTestKit.project("song")), Song(60) { 0f })
        val router = StemBoardRouter(scope, host, WorkshopTestKit.Edits(), WorkshopTestKit.Player())
        val cuts = CutTestKit.cuts(4)
        val model = CutTestKit.model(cuts)
        compose.setContent {
            com.pocketstudio.ui.PocketStudioTheme { CutScreen(BoardTestKit.ui(), router, onClose = {}, model = model) }
        }
        compose.runOnIdle { if (0 !in model.chosen) model.toggleChosen(0) }
        compose.onNodeWithTag("cut_to_pads").performClick()
        compose.waitForIdle()
        assertTrue("nothing must be on a pad", host.real.livePuts.isEmpty())
        compose.runOnIdle { if (0 !in model.chosen) model.toggleChosen(0) }
        compose.onNodeWithTag("cut_to_pads").performClick()
        compose.waitForIdle()
        compose.onAllNodesWithTag("cut_pads_again").assertCountEquals(0)
    }
}
