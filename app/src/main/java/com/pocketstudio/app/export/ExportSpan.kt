package com.pocketstudio.app.export

import com.pocketstudio.app.rhythm.ExportUi
import com.pocketstudio.app.rhythm.ExportWhat
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.Project
import com.pocketstudio.model.partSteps

/**
 * How long one export renders, at 48 kHz: [frames] from the song's (or the loop's) start, of which
 * the file keeps those from [rangeStart] (a part or a selection), its end faded over [fadeFrames],
 * then a tail of at most [tailFrames] that rings out until the sound has died away.
 */
data class ExportSpan(val frames: Long, val rangeStart: Long, val fadeFrames: Long, val tailFrames: Long) {
    /** The frames the file keeps before its tail. */
    val keptFrames: Long get() = frames - rangeStart

    companion object {
        /** The longest tail after the last note (none after a fade-out: the file ends on silence). */
        const val MAX_TAIL_FRAMES = 10L * OfflineExport.SAMPLE_RATE

        /** Frames of the whole song (each part: its scene's length × its repeats, or its own bars). */
        fun songFrames(p: Project): Long {
            val steps = p.song.sumOf { p.partSteps(it).toLong() }
            return Math.round(steps * 15.0 / p.tempoBpm * OfflineExport.SAMPLE_RATE)  // a sixteenth = 15/bpm s
        }

        /**
         * The one length every export path uses ([settings] as the export will run, already
         * [ExportUi.forProject]): the song for « Morceau » (and the separate tracks of a song),
         * its chosen part or selection, otherwise the loop's [ExportUi.bars].
         */
        fun of(settings: ExportUi, p: Project): ExportSpan {
            val song = settings.what == ExportWhat.Song || (settings.what == ExportWhat.Stems && p.song.isNotEmpty())
            // Lot E: a part or a selection of the song (its frames before are rendered, not kept).
            val range = if (song) settings.pro.songRange(p) else null
            val frames = range?.let { it.last + 1 } ?: if (song) songFrames(p) else OfflineExport.framesFor(settings.bars, p.tempoBpm, p.beatsPerBar)
            val rangeStart = range?.first ?: 0L
            // A fade-out ends the file on silence: no tail to ring out after it.
            val fadeFrames = settings.fadeFrames(frames - rangeStart)
            val tailFrames = if (fadeFrames > 0) 0L else MAX_TAIL_FRAMES
            return ExportSpan(frames, rangeStart, fadeFrames, tailFrames)
        }
    }
}
