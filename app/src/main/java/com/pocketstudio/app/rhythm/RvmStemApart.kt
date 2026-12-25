package com.pocketstudio.app.rhythm

import com.pocketstudio.app.remix.StemSet
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.engine.NativeStems
import com.pocketstudio.engine.OfflineExport

// A stem heard apart. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * A8: « Découper » on a song of the library cuts it apart: never put in the project (no import, no song
 * changed), its pieces go to the workshop only ([stemBoardHost] keeps no cuts of a song the project does not
 * have). The project's own song opens its own board.
 */
internal fun RhythmViewModel.cutApartBody(set: StemSet) {
    _apartBoard.value = if (set.id == project.value.remix.setId) null
    else com.pocketstudio.app.remix.StemBoardUi(
        set.id, set.name, Math.round(set.seconds * OfflineExport.SAMPLE_RATE), set.info.bpm, set.info.firstBeat, apartPeaks(set.id),
    )
}

/** The peaks of a song apart: its 4 stems read once (worker thread), then kept with its board. */
internal fun RhythmViewModel.apartPeaks(setId: String): com.pocketstudio.app.remix.StemPeakSource {
    val lock = Any()
    var all: List<com.pocketstudio.app.remix.StemPeaks>? = null
    return com.pocketstudio.app.remix.StemPeakSource { stem ->
        synchronized(lock) {
            val ready = all ?: run {
                val set = StemStore.read(StemStore.dirFor(getApplication(), setId)) ?: error("stems gone")
                val loaded = NativeStems.load(set.stem("drums").path, set.stem("bass").path, set.stem("other").path, set.stem("vocals").path)
                    ?: error("stems unreadable")
                try {
                    List(4) { s -> com.pocketstudio.app.remix.StemPeaks.of(loaded.frames, 2) { start, count -> loaded.extract(s, start, count.toLong()) } }
                } finally {
                    loaded.close()
                }
            }.also { all = it }
            ready[stem]
        }
    }
}

internal fun RhythmViewModel.closeApartBody() {
    _apartBoard.value = null
}
