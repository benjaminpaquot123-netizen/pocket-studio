package com.pocketstudio.app.remix

import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.Remix
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test

/** C18-remix-200: a passage put in the Live is said by the name of its cell. */
class C18t03NomDeCaseTest {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    @After
    fun tearDown() = scope.cancel()

    /** Each frame's sample says where it is in the song: frame f of stem s is (s * 1e6 + f) * 1e-7. */
    private class Source(
        override val frames: Long = 48_000L * 30,
        override val songBpm: Double = 120.0,
        override val firstBeatFrame: Long = 0,
        override val fittedBpm: Double = 100.0,
        val level: (stem: Int, frame: Long) -> Float = { s, f -> ((s * 1_000_000 + f) * 1e-7).toFloat() },
    ) : StemSource {
        val reads = ArrayList<String>()
        override fun read(stem: Int, start: Long, count: Long, fitted: Boolean): FloatArray {
            reads += "$stem:$start:$count:$fitted"
            val n = maxOf(0L, minOf(count, frames - start)).toInt()
            return FloatArray(n * 2) { i -> level(stem, start + i / 2) }
        }
    }

    private class Host(var p: Project, val source: Source? = Source()) : StemBoardHost {
        val pads = ArrayList<List<PadCut>>()
        val instruments = ArrayList<Pair<Pcm, String>>()
        val audio = ArrayList<List<Any>>()
        val live = ArrayList<Triple<Pcm, String, Int>>()
        var busy = false
        var step = -1
        var paused = 0
        var fail: Exception? = null
        override fun project() = p
        override suspend fun <T> withSong(setId: String, block: (StemSource) -> T): T? = source?.let(block)
        override fun busy() = busy
        override suspend fun putOnPads(cuts: List<PadCut>) {
            fail?.let { throw it }
            pads += cuts
        }
        override suspend fun putOnNewInstrument(pcm: Pcm, name: String): Int? {
            instruments += pcm to name
            return 1
        }
        override suspend fun putOnNewAudioTrack(pcm: Pcm, name: String, atStep: Int, bpm: Double): Int? {
            audio += listOf(pcm, name, atStep, bpm)
            return 0
        }
        override suspend fun putOnLivePad(pcm: Pcm, name: String, pad: Int, bpm: Double) {
            fail?.let { throw it }
            live += Triple(pcm, name, pad)
            p = p.copy(live = p.live.withAt(pad, LiveClip("l$pad.wav", name)))
        }
        val cells = ArrayList<List<Any>>()
        override suspend fun putInRemixCell(pcm: Pcm, name: String, scene: Int, bpm: Double, stem: Int, fromSeconds: Double) {
            cells += listOf(pcm.frames, name, scene, bpm, stem, fromSeconds)
            p = p.copy(remix = p.remix.withCell(scene, com.pocketstudio.model.RemixCell(scene, "c$scene.wav", name, 1, bpm, stem, fromSeconds)))
        }
        override fun songStepNow() = step
        override fun pauseMusic() {
            paused++
        }
    }

    /** Cuts as they are (no fade), records what it was asked; [found] phrases in the frames it is given. */
    private class Edits(val found: List<LongRange> = emptyList()) : StemEdits {
        val cuts = ArrayList<StemSelection>()
        var asked: List<Any?>? = null
        override fun cut(stem: Pcm, sel: StemSelection): Pcm {
            cuts += sel
            return Pcm(stem.data.copyOfRange((sel.startFrame * stem.channels).toInt(), (sel.endFrame * stem.channels).toInt()), stem.channels, stem.sampleRate)
        }
        override fun phrases(stem: Pcm, beatFrames: Long?, max: Int): List<LongRange> = phrases(stem, beatFrames, max, 0L)
        override fun phrases(stem: Pcm, beatFrames: Long?, max: Int, firstBeatFrame: Long): List<LongRange> {
            asked = listOf(stem.sampleRate, stem.channels, stem.frames, beatFrames, max, firstBeatFrame)
            return found.take(max)
        }
    }

    private class Player : GuideListenPlayer {
        var played: Pcm? = null
        var ended: (() -> Unit)? = null
        var stops = 0
        @Volatile var heard = 0L
        override fun play(pcm: Pcm, ended: () -> Unit): Boolean {
            played = pcm
            this.ended = ended
            return true
        }
        override fun stop() {
            stops++
        }
        override fun heard(): Long = heard
    }

    /** The kick on pad 1 and the snare on pad 3 play; a second scene plays pad 9 (a tom). */
    private fun beat(): Project {
        val drums = DrumPattern(steps = 16).toggle(0, 0).toggle(0, 8).toggle(2, 4)
        val drop = DrumPattern(steps = 16).toggle(0, 0).toggle(8, 2)
        return Project(
            tempoBpm = 120.0, drums = drums,
            scenes = listOf(Scene("A", drums), Scene("B", drop)), scene = 0,
            song = listOf(SongPart(0, repeats = 4), SongPart(1, repeats = 4)),
            remix = Remix("song", "Ma chanson", songBpm = 120.0),
        ).sanitized()
    }

    private fun router(host: Host, edits: StemEdits = Edits(), player: Player = Player()) = StemBoardRouter(scope, host, edits, player)

    private fun sel(start: Long = 96_000, end: Long = 120_000, stem: Int = 3) = StemSelection("song", stem, start, end)

    /** Two passages sent one after the other: what is said, the names of the cells they made, the letter of the last one's brick. */
    private fun sentTwice(second: Int): Triple<String?, List<String>, Char> {
        val host = Host(beat())
        val r = router(host)
        r.send(sel(), StemDestination.Live)
        r.send(sel(start = 144_000, end = 168_000, stem = second), StemDestination.Live)
        val cells = host.p.remix.cells.sortedBy { it.scene }
        return Triple(r.state.value.message, cells.map { it.name }, 'A' + cells.last().scene)
    }

    private fun assertSaysTheNameShown(second: Int) {
        val (said, names, letter) = sentTwice(second)
        assertEquals("two cells made", 2, names.size)
        assertEquals("« ${names[1]} » est dans la case Remix de la brique $letter.", said)
    }

    @Test
    fun aSecondVoiceIsSaidByTheNameOfItsCell() = assertSaysTheNameShown(second = 3)

    @Test
    fun control_anotherStemIsSaidByTheNameOfItsCell() = assertSaysTheNameShown(second = 1)
}
