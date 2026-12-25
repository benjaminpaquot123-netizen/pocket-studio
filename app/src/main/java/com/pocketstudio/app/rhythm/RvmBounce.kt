package com.pocketstudio.app.rhythm

import com.pocketstudio.app.export.ExportSpan
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.OfflineExport
import java.io.File
import kotlinx.coroutines.isActive

// Render without the phone, and its sounds. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * The song bench (app test `SongBenchExport`, with a recording [NativeEngine.sink]): the song
 * as « Exporter › Morceau » renders it with the card's first settings, once the sounds are in
 * (same waits, lengths and calls as [startExport]) into [file].
 */
internal suspend fun RhythmViewModel.renderSongForBenchBody(job: OfflineExport, file: File): ExportResult {
    awaitSoundsLoaded()
    val p = project.value
    val settings = ExportUi().forProject(sceneBars(p), p.song.isNotEmpty()).copy(what = ExportWhat.Song)
    val (frames, _, fadeFrames, tailFrames) = ExportSpan.of(settings, p)
    describe(job, p, song = true, soloChannel = null, limited = settings.limited, masterFx = settings.masterFx)
    return job.render(file, frames, tailFrames, fadeFrames, autoTail = true, floatWav = !settings.limited)
}

/**
 * Waits (15 s at most) until the project's sounds are in: pad sounds, General MIDI banks,
 * multizone instruments still being read, the remix's stems and stretches. An offline render
 * started before would have the kit and the synth stand-in in their place. [whole] (a file made to
 * be kept or shared, C18-remix-145): as long as it takes, [waiting] called when it does; « Annuler » ends it.
 */
internal suspend fun RhythmViewModel.awaitSoundsLoaded(whole: Boolean = false, waiting: () -> Unit = {}) {
    var said = false
    if (samplesLoad?.isActive == true) { said = true; waiting() }
    samplesLoad?.join()
    // The instruments the project plays (its tracks' and their layers') asked for first: a render
    // started before anything looked for them (the project just opened, the stream not started
    // yet) would find none being read and go ahead with the synth stand-in.
    loadTrackFonts()
    loadMultiBanks()
    // The song too, when nothing asked for it yet.
    if (whole && project.value.remix.setId.let { it != null && it != stemsId } && stemsJob?.isActive != true) pushRemix()
    var waited = 0
    while ((loadingBanks.isNotEmpty() || loadingMulti.isNotEmpty() || stemsJob?.isActive == true || remixStretchJob?.isActive == true || stretchJob?.isActive == true || fitJob?.isActive == true) &&
        (whole || waited < 300)
    ) {
        if (waited++ == 0 && !said) waiting()
        kotlinx.coroutines.delay(50)
    }
}

/** Tests and the live bench: waits as an export does until the project's sounds are in. */
@androidx.annotation.VisibleForTesting
internal suspend fun RhythmViewModel.awaitSoundsLoadedForTestBody() = awaitSoundsLoaded()

/** Tests: [pack] counts as an instrument still being read into memory (null: none any more). */
@androidx.annotation.VisibleForTesting
internal fun RhythmViewModel.holdMultiLoadingBody(pack: String?) {
    if (pack == null) loadingMulti.clear() else loadingMulti += pack
    _multiLoading.value = loadingMulti.toSet()
}
