package com.pocketstudio.app.remix

import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.model.CutPiece
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.Remix
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongCuts
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.StemCuts
import kotlinx.coroutines.flow.MutableStateFlow
import java.io.File
import java.io.RandomAccessFile

/** Remix audit 1215, lot 4 (the workshop): a real shelf in a folder, songs and pieces made up, nothing heard. */
internal object WorkshopTestKit {
    const val BAR = 4 * 24_000L
    const val FRAMES = 60L * BOARD_RATE

    /** The board's actions over a real [CutShelfStore] in [dir]; [state] says what plays, as the engine would. */
    class ShelfBoard(dir: File) : StemBoardActions by NoStemBoardActions {
        private var t = 1L
        val store = CutShelfStore(dir, clock = { t++ })
        val played = mutableListOf<StemSelection>()
        var stops = 0
        override val state = MutableStateFlow(StemBoardState())
        override fun cutShelf() = store
        override fun savedCuts(setId: String, frames: Long) = store.cutsOf(setId) ?: SongCuts(setId, emptyList())
        override fun saveCuts(cuts: SongCuts) {}
        override fun play(sel: StemSelection) { played += sel; state.value = state.value.copy(playing = sel) }
        override fun play(sel: StemSelection, loop: Boolean) = play(sel)
        override fun stop() { stops++; state.value = state.value.copy(playing = null) }

        /** What was sent where, in order (lot 4, paquet C: the dock). */
        val sent = mutableListOf<Pair<StemSelection, StemDestination>>()
        /** The 16 live pads, by the name of their sound (null: free). */
        var pads: List<String?> = List(16) { null }
        /** The song's parts, by name and first step. */
        var parts: List<Pair<String, Int>> = emptyList()
        var undone = 0
        var dismissed = 0
        override fun send(sel: StemSelection, dest: StemDestination) { sent += sel to dest }
        override fun livePads() = pads
        override fun songParts() = parts
        override fun undoLast() { undone++ }
        override fun dismissMessage() { dismissed++; state.value = state.value.copy(message = null, landed = null) }
    }

    /** Thirty seconds of a flat sound, at 120 BPM from the first frame. */
    class Source : StemSource {
        override val frames = 48_000L * 30
        override val songBpm = 120.0
        override val firstBeatFrame = 0L
        override val fittedBpm = 120.0
        override fun read(stem: Int, start: Long, count: Long, fitted: Boolean): FloatArray {
            val n = maxOf(0L, minOf(count, frames - start)).toInt()
            return FloatArray(n * 2) { 0.3f }
        }
    }

    /** The app's side of [StemBoardRouter]: what it puts on the live pads lands in [p]; [undos] counts « Annuler ». */
    class RouterHost(var p: Project, private val shelf: CutShelfStore? = null) : StemBoardHost {
        val livePuts = mutableListOf<Pair<Int, String>>()
        val steps = mutableListOf<Int>()
        /** X7: each put's place (« pad », « track », « remix ») and the piece's colour it was given. */
        val colors = mutableListOf<Pair<String, Int>>()
        var undos = 0
        override fun project() = p
        override suspend fun <T> withSong(setId: String, block: (StemSource) -> T): T? = block(Source())
        override fun busy() = false
        override suspend fun putOnPads(cuts: List<PadCut>) {}
        override suspend fun putOnNewInstrument(pcm: Pcm, name: String): Int? = 1
        override suspend fun putOnNewAudioTrack(pcm: Pcm, name: String, atStep: Int, bpm: Double): Int? { steps += atStep; return 2 }
        override suspend fun putOnNewAudioTrack(pcm: Pcm, name: String, atStep: Int, bpm: Double, color: Int): Int? {
            colors += "track" to color
            return putOnNewAudioTrack(pcm, name, atStep, bpm)
        }
        override suspend fun putOnLivePad(pcm: Pcm, name: String, pad: Int, bpm: Double) = putOnLivePad(pcm, name, pad, bpm, 0)
        override suspend fun putOnLivePad(pcm: Pcm, name: String, pad: Int, bpm: Double, color: Int) {
            livePuts += pad to name
            colors += "pad" to color
            p = p.copy(live = p.live.with(pad, LiveClip("pad$pad.wav", name, color = color)))
        }
        override suspend fun putInRemixCell(pcm: Pcm, name: String, scene: Int, bpm: Double, stem: Int, fromSeconds: Double, color: Int) {
            colors += "remix" to color
            p = p.copy(remix = p.remix.withCell(scene, com.pocketstudio.model.RemixCell(scene, "cell$scene.wav", name, color = color)))
        }
        override fun songStepNow() = -1
        override fun pauseMusic() {}
        override fun cutShelf() = shelf
        override fun takeBack(step: Any?): Boolean { undos++; return true }
    }

    class Edits : StemEdits {
        override fun cut(stem: Pcm, sel: StemSelection): Pcm =
            Pcm(stem.data.copyOfRange((sel.startFrame * stem.channels).toInt(), (sel.endFrame * stem.channels).toInt()), stem.channels, stem.sampleRate)
        override fun phrases(stem: Pcm, beatFrames: Long?, max: Int): List<LongRange> = emptyList()
    }

    class Player : GuideListenPlayer {
        override fun play(pcm: Pcm, ended: () -> Unit) = true
        override fun stop() {}
        override fun heard() = 0L
    }

    /** Song [setId]'s project: part 1 « Intro » plays four bars (steps 0 to 63), part 2 « Refrain » four (64 to 127). */
    fun project(setId: String = "a"): Project {
        val drums = DrumPattern(steps = 16).toggle(0, 0)
        return Project(
            tempoBpm = 120.0, drums = drums,
            scenes = listOf(Scene("A", drums, label = "Intro"), Scene("B", drums, label = "Refrain")), scene = 0,
            song = listOf(SongPart(0, repeats = 4), SongPart(1, repeats = 4)),
            remix = Remix(setId, "Chanson A", songBpm = 120.0),
        ).sanitized()
    }

    /** [n] pieces of two bars on [stem] of song [setId], kept on the shelf as the cut screen keeps them. */
    fun seed(store: CutShelfStore, setId: String, title: String, n: Int, stem: Int = VOCALS_STEM) {
        val before = store.cutsOf(setId) ?: SongCuts(setId, emptyList())
        val cuts = StemCuts(stem, (0 until n).map { CutPiece(it * 2 * BAR, (it + 1) * 2 * BAR) }, auto = "Phrases")
        store.sync(before.with(cuts), title, FRAMES)
    }

    /** A separated song in [root]/[id], [bytes] long on the disk (a sparse file: nothing is written). */
    fun song(root: File, id: String, name: String, bytes: Long = 0L): StemSet {
        val dir = File(root, id).apply { mkdirs() }
        if (bytes > 0) RandomAccessFile(File(dir, "vocals.wav"), "rw").use { it.setLength(bytes) }
        return StemSet(dir, name, 60.0, 0L)
    }
}
