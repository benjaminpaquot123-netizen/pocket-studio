package com.pocketstudio.app.remix

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.audiotracks.audioTrackColor
import com.pocketstudio.app.live.liveCellColor
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.session.livePadColor
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.CutShelf
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Remix
import com.pocketstudio.model.RemixCell
import com.pocketstudio.model.SongPart
import com.pocketstudio.ui.trackColor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import kotlin.math.PI
import kotlin.math.sin

/**
 * Remix audit 1215, X7: « Un bout garde sa couleur partout : sur le pad, dans la case du Live et dans le clip du
 * morceau. » The workshop gave each piece a colour (its stem's at first, the user's after « Couleur »); everywhere
 * the piece went, it came out in another palette (a pad by its name, a track by its place).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class PieceColorFollowsTest {
    @get:Rule val tmp = TemporaryFolder()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun end() {
        scope.cancel()
        com.pocketstudio.engine.NativeEngine.sink = null
    }

    /** Song [setId]'s two voice pieces on a shelf, the first one recoloured to colour 3 (red). */
    private fun recoloured(setId: String): Pair<CutShelfStore, com.pocketstudio.model.ShelfPiece> {
        val store = CutShelfStore(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(store, setId, "Chanson A", 2)
        val first = store.pieces(setId).first()
        assertTrue(store.recolor(setId, first.id, 3))
        return store to store.pieces(setId).first { it.id == first.id }
    }

    @Test
    fun theRouterHandsThePiecesColourToThePadTheTrackAndTheRemixCell() {
        val (store, piece) = recoloured("a")
        assertEquals(3, piece.color)
        val host = WorkshopTestKit.RouterHost(WorkshopTestKit.project("a"), store)
        val r = StemBoardRouter(scope, host, WorkshopTestKit.Edits(), WorkshopTestKit.Player())
        val sel = StemSelection("a", piece.stem, piece.start, piece.end)
        r.send(sel, StemDestination.LivePad(2))
        r.send(sel, StemDestination.Track())
        r.send(sel, StemDestination.Live)
        assertEquals(listOf("pad" to 3, "track" to 3, "remix" to 3), host.colors)
        assertEquals(3, host.p.live.at(2)!!.color)
        // A stretch that is no piece of the shelf has no colour of its own.
        host.colors.clear()
        r.send(StemSelection("a", piece.stem, piece.start + 100, piece.end), StemDestination.LivePad(5))
        assertEquals(listOf("pad" to 0), host.colors)
    }

    @Test
    fun theColourIsKeptInTheProjectAndBoundedByTheShelfsPalette() {
        val p = Project(
            name = "Couleurs",
            audioTracks = listOf(AudioTrack(0, "Voix 1", color = 2, clip = AudioClip("v.wav", "Voix 1", color = 3))),
            remix = Remix("a", "Chanson A", songBpm = 120.0).withCell(0, RemixCell(0, "c.wav", "Voix", color = 4)),
        ).let { it.copy(live = it.live.with(1, LiveClip("l.wav", "Voix 2", color = 5))) }
        val store = ProjectStore(tmp.newFolder("projects"))
        store.save("c", p.sanitized())
        val back = store.load("c")!!
        assertEquals(5, back.live.at(1)!!.color)
        assertEquals(4, back.remix.cell(0)!!.color)
        assertEquals(3, back.audioTracks.single().clip!!.color)
        // Out of the palette: no colour (never a crash, never a colour the shelf cannot show).
        assertEquals(0, LiveClip("l.wav", "x", color = 99).sanitized().color)
        assertEquals(0, RemixCell(0, "c.wav", "x", color = -4).sanitized()!!.color)
        assertEquals(0, AudioClip("v.wav", "x", color = CutShelf.COLORS + 1).sanitized().color)
    }

    @Test
    fun thePadTheLiveCellAndTheTrackShowThePiecesColour() {
        assertEquals(pieceColor(3), livePadColor(LiveClip("l.wav", "Voix 1", color = 3), 0))
        // Without one, as before: by its name, its family, its place.
        assertEquals(livePadColor("Voix 1", 0), livePadColor(LiveClip("l.wav", "Voix 1"), 0))
        val track = AudioTrack(0, "Voix 1", color = 2, clip = AudioClip("v.wav", "Voix 1", color = 3))
        assertEquals(pieceColor(3), audioTrackColor(track))
        assertEquals(trackColor(2), audioTrackColor(track.copy(clip = track.clip!!.copy(color = 0))))
        val p = Project(remix = Remix("a", "Chanson A", songBpm = 120.0).withCell(1, RemixCell(1, "c.wav", "Voix", color = 4)))
        assertEquals(pieceColor(4), liveCellColor(p, SongPart.REMIX, 1, SONG_COLOR))
        assertEquals(SONG_COLOR, liveCellColor(p, SongPart.REMIX, 0, SONG_COLOR))
    }

    @Test
    fun theAppsHostKeepsTheColourOnThePadTheTrackAndTheCellAndAColourPickedByHandWins() {
        com.pocketstudio.engine.NativeEngine.sink = com.pocketstudio.app.human.BenchEngine()
        val projects = ProjectStore(File(app.filesDir, "projects"))
        val id = "colours-" + System.nanoTime()
        projects.save(id, Project(name = "Couleurs", remix = Remix("a", "Chanson A", songBpm = 120.0)).sanitized())
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        runBlocking {
            vm.stemBoardHost.putOnLivePad(tone(2.0), "Voix 1", 3, 120.0, 3)
            vm.stemBoardHost.putOnNewAudioTrack(tone(2.0), "Voix 2", 0, 120.0, 4)
            vm.stemBoardHost.putInRemixCell(tone(2.0), "Voix", 0, 120.0, 0, 0.0, 5)
        }
        assertEquals(3, vm.project.value.live.clips[3]!!.color)
        val track = vm.project.value.audioTracks.single { it.clip != null }
        assertEquals(4, track.clip!!.color)
        assertEquals(5, vm.project.value.remix.cell(0)!!.color)
        // « Couleur » of the track picked by hand: the track's colour shows again.
        vm.setAudioTrackColor(track.id, 6)
        val picked = vm.project.value.audioTracks.single { it.id == track.id }
        assertEquals(trackColor(6), audioTrackColor(picked))
        runBlocking { vm.flushNow() }
        val back = RhythmViewModel(app).project.value
        assertEquals(3, back.live.clips[3]!!.color)
        assertEquals(5, back.remix.cell(0)!!.color)
    }

    private fun tone(seconds: Double) =
        Pcm(FloatArray((seconds * 48_000).toInt() * 2) { i -> (0.3 * sin(2 * PI * 220 * (i / 2) / 48_000.0)).toFloat() }, 2, 48_000)
}
