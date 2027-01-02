package com.pocketstudio.app.rhythm

import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.Project
import com.pocketstudio.model.Remix
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.insertSongPart
import com.pocketstudio.model.remixSteps
import com.pocketstudio.model.withRemixCutAtSongEnd
import com.pocketstudio.model.withSongLengthenedForRemix

// Where the song of the Remix starts and ends. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** Polls the playhead about 30 times a second while the Remix screen is visible. */
internal suspend fun RhythmViewModel.pollStemPositionBody() {
    if (!NativeEngine.isAvailable) return
    while (true) {
        // Back to song frames when a stretched copy plays.
        _stemPosition.value = NativeEngine.stemPositionNow().let { if (it < 0) it else Math.round(it / playRatio) }
        awaitMovingStep()
    }
}

/** Touching the waveform at [fraction] (0..1) of the song starts the remix at that bar. */
internal fun RhythmViewModel.setRemixStartAtBody(fraction: Float) {
    val r = project.value.remix
    val overview = _stemOverview.value ?: return
    val bar = r.barFrames(OfflineExport.SAMPLE_RATE)
    if (bar <= 0) {
        // C18-remix-191: no tempo, no bar to start from: said, never a touch that does nothing.
        _notice.value = tr("Le tempo de cette chanson est inconnu : impossible de choisir la mesure de départ, elle part de son début.")
        return
    }
    val frame = (fraction.coerceIn(0f, 1f) * overview.frames).toLong() - Math.round(r.firstBeat * OfflineExport.SAMPLE_RATE)
    setRemixStartBar((frame / bar).toInt().coerceAtLeast(0))
}

/**
 * Where the song comes in, in the project's song (a sixteenth from its start): its voice on
 * the drop. Heard there from the next ▶. One undo step for a drag.
 */
internal fun RhythmViewModel.setRemixAtBody(step: Int) {
    editRemix("remix-at") { it.copy(atStep = step.coerceIn(0, Remix.MAX_AT_STEP), anchored = false) }
    dropPastEndNotice()
}

// Step 5b: the song's stems edited in the Structure, on the bars (song step [step], a bar's
// start), each an undo step; the stems' files are never changed.
internal fun RhythmViewModel.remixSecondsNow(p: Project = project.value): Double =
    p.remix.seconds.takeIf { it > 0 } ?: _stemOverview.value?.let { it.frames.toDouble() / OfflineExport.SAMPLE_RATE } ?: 0.0

/** Chantier 10 (« Prêt à partager ? »): « Allonger le morceau » until the remix's song ends in it; one undo step. */
internal fun RhythmViewModel.lengthenSongForRemixBody() {
    val following = songPlaying()
    val before = project.value.song
    val seconds = remixSecondsNow()
    session.edit { p ->
        if (p.song.isNotEmpty()) p.withSongLengthenedForRemix()
        // Tour 6 (A6): a loop gets a song as long as the remix's (the loop's brick replayed), as a placed song does.
        else if (remixPastEnd(p) <= 0) p
        else {
            val steps = p.remix.atStep.toLong() + p.remixSteps(seconds)
            val bars = ((steps + p.stepsPerBar - 1) / p.stepsPerBar.coerceAtLeast(1)).toInt().coerceIn(1, com.pocketstudio.model.SongPart.MAX_BARS)
            p.copy(song = listOf(com.pocketstudio.model.SongPart(scene = p.scene, bars = bars)))
        }
    }
    // Fresh review (grave): the engine may already hold the song's end for the part playing; the parts added
    // after it are staged as « + » does ([insertSongPart]); the part on now keeps playing.
    if (following && project.value.song != before) followSongEdit { i, _ -> i }
    dropPastEndNotice()
}

/** Chantier 10: « Couper la chanson à la fin »: the remix's stems end with the song (a short fade); one undo step. */
internal fun RhythmViewModel.cutRemixAtSongEndBody() {
    session.edit { it.withRemixCutAtSongEnd() }
    pushRemix()
    dropPastEndNotice()
}
