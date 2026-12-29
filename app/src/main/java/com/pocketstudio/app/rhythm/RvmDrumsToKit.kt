package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.DRUMS_STEM
import com.pocketstudio.app.rhythm.RhythmViewModel.RemixCut
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.PadVoice
import com.pocketstudio.model.RemixVoice
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Drums of the song as a kit. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * « La batterie en kit »: the drums stem's hits (its first minute from the remix start) told
 * apart, the cleanest kicks, snares and hat made one-shots on the kit's pads (Kick, Kick 2,
 * Caisse, Caisse 2, Charley): the step grid plays them at once. One undo step.
 */
internal fun RhythmViewModel.drumsToKitBody() {
    if (_sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording) return
    // C18-rythme-239: the song still being read is waited for, as the voice and the notes do.
    val source = songStems() ?: return whenSongRead { drumsToKitBody() }
    val p = project.value
    val rate = OfflineExport.SAMPLE_RATE
    val from = p.remix.startFrame(rate).coerceAtLeast(0L)
    val count = minOf(source.frames - from, 60L * rate)
    val song = p.remix.name.ifBlank { "Remix" }
    if (count <= 0) {
        _sampleTask.value = SampleTask.Failed(tr("Ce passage est après la fin du morceau."))
        return
    }
    val lane808 = com.pocketstudio.model.StudioDrums.LANE_808
    val keeps808 = p.padVoices[lane808]?.kind == PadVoice.BASS_808 && p.drums.lanes[lane808].sample == null
    _remixCut.value = null
    _sampleTask.value = SampleTask.Busy(tr("Kit de %s : je cherche les coups…", song))
    viewModelScope.launch {
        try {
            val made = withContext(Dispatchers.IO) {
                val hits = com.pocketstudio.model.SongMatter.drumHits(monoOf(source.extract(DRUMS_STEM, from, count)), rate)
                val starts = hits.map { it.at }
                val lanes = mapOf(
                    // C18-remix-154: the song's own 808 bass is never covered by a second kick.
                    com.pocketstudio.model.SongMatter.Drum.Kick to if (keeps808) listOf(0) else listOf(0, 1),
                    com.pocketstudio.model.SongMatter.Drum.Snare to listOf(2, 3),
                    com.pocketstudio.model.SongMatter.Drum.Hat to listOf(5),
                )
                val names = mapOf(com.pocketstudio.model.SongMatter.Drum.Kick to "Kick", com.pocketstudio.model.SongMatter.Drum.Snare to "Caisse", com.pocketstudio.model.SongMatter.Drum.Hat to "Charley")
                com.pocketstudio.model.SongMatter.bestHits(hits).flatMap { (kind, best) ->
                    best.zip(lanes.getValue(kind)).map { (hit, lane) ->
                        // Up to the next hit (a one-shot, not the next one too), at most its kind's length.
                        val next = starts.firstOrNull { it > hit.at } ?: Int.MAX_VALUE
                        val length = minOf(com.pocketstudio.model.SongMatter.oneShotFrames(kind, rate), next - hit.at).toLong()
                        val audio = source.extract(DRUMS_STEM, from + hit.at, length)
                        val (sample, prepared) = padSamples.add(Pcm(audio, 2, rate), com.pocketstudio.model.DefaultNames.stemPad(names.getValue(kind), song))
                        Triple(lane, sample.copy(release = RemixVoice.CUT_RELEASE), prepared)
                    }
                }.sortedBy { it.first }
            }
            if (made.isEmpty()) {
                _sampleTask.value = SampleTask.Failed(tr("Pas de coups de batterie trouvés dans %s.", song))
                return@launch
            }
            made.forEach { padSamples.register(it.third) }
            session.edit { q -> q.copy(drums = made.fold(q.drums) { d, (lane, sample, _) -> d.withSample(lane, sample) }) }
            pushPads()
            _sampleTask.value = SampleTask.Idle
            val pads = made.map { it.first + 1 }
            AppLog.add("Remix : kit de la batterie sur les pads $pads")
            val lanes = project.value.drums.lanes
            val said = if (made.any { lanes[it.first].hits.isNotEmpty() }) tr("Kit « %1\$s » sur les pads %2\$s : tes pas le jouent déjà.", song, pads.joinToString(", "))
                else tr("Kit « %1\$s » sur les pads %2\$s : touche-les pour les entendre, ou pose des pas.", song, pads.joinToString(", "))
            _remixCut.value = RemixCut(made.first().first, if (keeps808) said + " " + tr("Ta basse 808 reste sur le pad %d.", lane808 + 1) else said)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Throwable) {
            AppLog.add("Remix : kit de la batterie impossible (${e.message})")
            _sampleTask.value = SampleTask.Failed(tr("Ça n'a pas marché : %s", e.message ?: e.javaClass.simpleName))
        }
    }
}
