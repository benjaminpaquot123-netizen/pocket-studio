package com.pocketstudio.app.remix

import com.pocketstudio.model.CutPiece
import com.pocketstudio.model.SongCuts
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
