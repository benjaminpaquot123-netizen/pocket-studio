package com.pocketstudio.app.remix

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.Project
import com.pocketstudio.model.RemixCell
import com.pocketstudio.model.SongImport
import com.pocketstudio.ui.PocketStudioTheme
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** CHERCHE-18, zone remix (red tests, nothing repaired): pieces and passages sent, length, name and colour. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18RemixEnvoisSuiteTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    /** The board of the app over a 60 s song at 170 BPM, without a shelf unless given. */
    private fun router(scope: CoroutineScope, host: WorkshopTestKit.RouterHost): StemBoardRouter {
        val song = object : StemSource {
            override val frames = 48_000L * 60
            override val songBpm = 170.0
            override val firstBeatFrame = 0L
            override val fittedBpm = 170.0
            override fun read(stem: Int, start: Long, count: Long, fitted: Boolean) =
                FloatArray(maxOf(0L, minOf(count, frames - start)).toInt() * 2) { 0.3f }
        }
        val at = object : StemBoardHost by host {
            override suspend fun <T> withSong(setId: String, block: (StemSource) -> T): T? = block(song)
        }
        return StemBoardRouter(scope, at, WorkshopTestKit.Edits(), WorkshopTestKit.Player())
    }

    @Test
    fun aPassageOfFortyBarsPutInTheLiveIsNotCutWithoutAWord() {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        val host = WorkshopTestKit.RouterHost(WorkshopTestKit.project("a"))
        val r = router(scope, host)
        val end = (40 * 240.0 / 170 * 48_000).toLong()
        r.send(StemSelection("a", VOCALS_STEM, 0, end), StemDestination.Live)
        scope.cancel()
        val said = r.state.value.message.orEmpty()
        val put = host.colors.isNotEmpty()
        assertEquals("the cell plays 32 bars of the 40", 32, RemixCell.barsFor(end / 48_000.0, 170.0, 4))
        assertTrue("eight bars left out, and only this said: « $said »", !put && said.isNotEmpty() || Regex("32|coup|trop long", RegexOption.IGNORE_CASE).containsMatchIn(said))
    }

    @Test
    fun aRenamedPieceKeepsItsNameOnThePad() {
        val store = CutShelfStore(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(store, "a", "Chanson A", 2)
        val piece = store.pieces("a").first()
        assertTrue(store.rename("a", piece.id, "Refrain"))
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        val host = WorkshopTestKit.RouterHost(WorkshopTestKit.project("a"), store)
        val r = StemBoardRouter(scope, host, WorkshopTestKit.Edits(), WorkshopTestKit.Player())
        r.send(StemSelection("a", piece.stem, piece.start, piece.end), StemDestination.LivePad(2))
        scope.cancel()
        assertTrue("the piece named « Refrain » is « ${host.p.live.at(2)?.name} » on its pad", host.p.live.at(2)!!.name.contains("Refrain"))
    }

    @Test
    fun aPassageNeverAsksForMoreBarsThanTheSongHasLeft() {
        // 20 bars at 120 BPM, from bar 17: 4 are left.
        val set = StemSet(File("courte"), "Courte", 40.0, 0L, SongInfo(bpm = 120.0, firstBeat = 0.0))
        var asked: SongImport? = null
        compose.setContent { PocketStudioTheme { SongImportSheet(set, Project(tempoBpm = 120.0), sections = { emptyList() }, put = { c, _ -> asked = c }, cancel = {}) } }
        compose.onNodeWithTag("import_passage").performScrollTo().performClick()
        repeat(4) { compose.onNodeWithTag("import_from_more").performScrollTo().performClick() }
        compose.onNodeWithTag("import_go").performClick()
        compose.waitForIdle()
        val got = asked!!
        assertEquals("the passage starts on bar 17", 16, got.fromBar)
        assertTrue("${got.bars} bars asked of the 4 left, and shown so", got.fromBar + got.bars <= 20)
    }

    /** The workshop's own way (touch the copy, « Sur un pad », a pad), its sends handed to the app's real router. */
    @Test
    fun aCopyRecolouredGivesItsOwnColourToThePad() {
        val shelf = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(shelf.store, "a", "Chanson A", 1)
        val first = shelf.store.pieces("a").first()
        val copy = shelf.store.duplicate("a", first.id)!!
        shelf.store.recolor("a", first.id, 5)
        shelf.store.recolor("a", copy, 3)
        val host = WorkshopTestKit.RouterHost(WorkshopTestKit.project("a"), shelf.store)
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        val router = StemBoardRouter(scope, host, WorkshopTestKit.Edits(), WorkshopTestKit.Player())
        val board = object : StemBoardActions by shelf {
            override fun send(sel: StemSelection, dest: StemDestination) = router.send(sel, dest)
        }
        val sets = listOf(WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A"))
        compose.setContent { PocketStudioTheme { WorkshopScreen(board, sets, onClose = {}) } }
        listOf(copy to 0, first.id to 1).forEach { (piece, pad) ->
            compose.onNodeWithTag("workshop_tile_$piece").performScrollTo().performClick()
            compose.onNodeWithTag("workshop_to_pads").performScrollTo().performClick()
            compose.onNodeWithTag("workshop_pad_$pad").performScrollTo().performClick()
            compose.waitForIdle()
        }
        scope.cancel()
        assertEquals("each pad wears the colour of the piece put on it", listOf("pad" to 3, "pad" to 5), host.colors)
    }
}
