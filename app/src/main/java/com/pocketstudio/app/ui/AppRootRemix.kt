package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.SampleTask
import com.pocketstudio.model.Project
import com.pocketstudio.model.heardEnd
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.remixCellOf
import com.pocketstudio.model.remixSpans
import com.pocketstudio.model.remixStemSpans
import com.pocketstudio.model.remixSteps
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

// The Remix's pieces: their rows, their peaks, a piece put on a pad. Out of AppRoot.kt (lot decoupe-approot).

/** V1-150: « le pad 5 (Clap) », the pad's number said once in every language. */
internal fun padInWords(project: Project, lane: Int, le: Boolean): String {
    val name = com.pocketstudio.model.DefaultNames.besideItsNumber(com.pocketstudio.app.rhythm.padName(project, lane), lane)
    return if (le) tr("le pad %1\$d (%2\$s)", lane + 1, name) else tr("pad %1\$d (%2\$s)", lane + 1, name)
}

/**
 * C18-remix-172: a piece just put on live pad [pad] is known by the sound the pad was given and the bounds it was cut
 * at, as the workshop notes it: written once the sound is there, never for one refused.
 */
internal fun notePieceOnPad(rhythmVm: RhythmViewModel, sel: com.pocketstudio.app.remix.StemSelection, pad: Int) {
    rhythmVm.viewModelScope.launch {
        if (rhythmVm.sampleTask.first { it !is com.pocketstudio.app.rhythm.SampleTask.Busy } is com.pocketstudio.app.rhythm.SampleTask.Failed) return@launch
        val file = rhythmVm.project.value.live.at(pad)?.file ?: return@launch
        val use = com.pocketstudio.model.PieceUse(com.pocketstudio.model.PieceUse.PAD, pad = pad).of(file, listOf(sel.startFrame, sel.endFrame)).inSong(rhythmVm.stemBoard.openSong())
        rhythmVm.stemBoard.cutShelf()?.use(sel.setId, sel.stem, sel.startFrame, sel.endFrame, use)
    }
}

/**
 * Remix v37.4, n° 3: « Quand je quitte puis rouvre le studio, Sons › Remix me ramène à l'accueil du Remix. » [visit]
 * counts the studio's visits (one more each time it goes home); the Remix page keys its saved state on what this
 * returns, and a new visit forgets the board and the cut left open on the last one.
 */
@Composable
internal fun remixVisit(visit: Int, board: com.pocketstudio.app.remix.StemBoardActions): Int {
    // The visit the Remix page was last drawn for, saved with the page (so it outlives the studio leaving the screen).
    val drawnFor = rememberSaveable { intArrayOf(visit) }
    if (drawnFor[0] != visit) {
        drawnFor[0] = visit
        // Before the page reads it (in the same composition, under the new key): nothing open from the last visit.
        com.pocketstudio.app.remix.CutVisits.keepOpen(board, board = false, cut = false)
        com.pocketstudio.app.remix.CutVisits.dropBoardView(board)
    }
    return visit
}

/**
 * Step 5a: the song's folder (« Boys », where the Live column plays it) and its four stems under
 * it, voice first, each with its waveform from where the song is heard ([stems]: their peaks).
 */
fun remixRows(p: Project, stems: com.pocketstudio.app.rhythm.StemOverview? = null): List<com.pocketstudio.app.session.TimelineRow> {
    val r = p.remix
    if (r.setId == null) return emptyList()
    val rate = com.pocketstudio.engine.OfflineExport.SAMPLE_RATE
    val seconds = r.seconds.takeIf { it > 0 } ?: stems?.let { it.frames.toDouble() / rate } ?: 0.0
    val spans = p.remixSpans(seconds)
    val steps = p.remixSteps(seconds)
    val name = r.name.ifBlank { "Remix" }
    val folder = com.pocketstudio.app.session.TimelineRow(com.pocketstudio.model.SongPart.REMIX, name, com.pocketstudio.app.remix.SONG_COLOR, spans = spans)
    return listOf(folder) + com.pocketstudio.model.Remix.SHOWN_ORDER.map { i ->
        com.pocketstudio.app.session.TimelineRow(
            com.pocketstudio.model.Remix.stemKey(i), com.pocketstudio.app.remix.StemRouting.stemLabel(i), com.pocketstudio.app.remix.stemColor(i),
            // Step 5b: an edited stem shows its pieces where they play.
            spans = p.remixStemSpans(i, seconds),
            peaks = stems?.let { ov ->
                r.stems.getOrNull(i)?.clips?.let { editedPeaks(ov, i, it, r.startFrame(rate).toDouble() / rate, r.heardEnd(seconds)) }
                    ?: heardPeaks(ov, i, r.startFrame(rate))
            },
            takeSteps = steps, takeStart = r.atStep,
            // A part with a passage plays the passage, not the song from here: no curve rather than another's.
            noWave = p.song.indices.filterTo(HashSet()) { k -> p.remixCellOf(p.song[k].sceneFor(com.pocketstudio.model.SongPart.REMIX)) >= 0 },
        )
    }
}

/**
 * Step 5b: an edited stem's peaks over the song's timeline from second [from] to [to] (its pieces
 * where they play, faded, silence between), at the overview's resolution.
 */
internal fun editedPeaks(
    ov: com.pocketstudio.app.rhythm.StemOverview, stem: Int, clips: List<com.pocketstudio.model.StemClip>, from: Double, to: Double,
): FloatArray? {
    val all = ov.peaks.getOrNull(stem) ?: return null
    if (all.isEmpty() || ov.frames <= 0 || to <= from) return null
    val per = ov.frames.toDouble() / com.pocketstudio.engine.OfflineExport.SAMPLE_RATE / all.size  // seconds a bucket
    val n = ((to - from) / per).toInt().coerceIn(1, all.size * 4)
    return FloatArray(n) { k ->
        val t = from + (k + 0.5) * per
        val c = clips.lastOrNull { t >= it.at && t < it.at + it.length } ?: return@FloatArray 0f
        val src = c.from + (t - c.at)
        val v = all.getOrElse((src / per).toInt()) { 0f }
        var g = 1.0
        if (c.fadeIn > 0 && t - c.at < c.fadeIn) g *= (t - c.at) / c.fadeIn
        if (c.fadeOut > 0 && c.at + c.length - t < c.fadeOut) g *= (c.at + c.length - t) / c.fadeOut
        (v * g).toFloat()
    }
}

/** The peaks of stem [stem] from song frame [from] on (what the project hears of it). */
internal fun heardPeaks(ov: com.pocketstudio.app.rhythm.StemOverview, stem: Int, from: Long): FloatArray? {
    val all = ov.peaks.getOrNull(stem) ?: return null
    if (all.isEmpty() || ov.frames <= 0) return null
    val first = (from.toDouble() / ov.frames * all.size).toInt().coerceIn(0, all.size)
    return if (first >= all.size) null else all.copyOfRange(first, all.size)
}
