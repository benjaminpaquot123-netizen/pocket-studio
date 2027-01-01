@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.pocketstudio.app.padlive

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.PadBounce
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.export.ExportRun
import com.pocketstudio.app.export.WavExporter
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.report.isStorageFull
import com.pocketstudio.app.rhythm.ExportFormat
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePadTake
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.partSteps
import com.pocketstudio.model.PadSpanRecord
import com.pocketstudio.model.PadTakeRecord
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.takeWhole
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.ScaledBottomSheet
import com.pocketstudio.ui.pillColors
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/** S-50-3: where the last perf kept starts in its song, while that song stays as it was, once its message is closed. */
internal object LastPerf {
    private var project = ""
    private var first = 0
    private var song: List<com.pocketstudio.model.SongPart>? = null

    fun note(project: String, first: Int, song: List<com.pocketstudio.model.SongPart>) {
        this.project = project
        this.first = first
        this.song = song
    }

    /** Null: no perf known in [project], or its song is another one now. */
    fun first(project: String, song: List<com.pocketstudio.model.SongPart>): Int? = first.takeIf { this.project == project && this.song == song }
}

/**
 * The export of a performance (lot B3): the pads a Live take kept, one file per pad. The take's
 * « Pads live » audio track holds them mixed; its [PadTakeRecord] (kept with the project, undone
 * with the take) says how each pad played, so each one is rendered again alone, exactly as on the
 * track (its pitch, its « Fin », its volume, the strength it was played at): together the files
 * give back the track.
 */
object PerfExport {
    /** The record of a take that kept pads [spans] of [clips] on audio track [track]. */
    fun record(track: Int, spans: List<LivePadTake.Span>, clips: List<LiveClip?>, start: Int, end: Int, bpm: Double): PadTakeRecord {
        val kept = spans.take(PadTakeRecord.MAX_SPANS)
        val used = kept.map { it.pad }.distinct().mapNotNull { pad -> clips.getOrNull(pad)?.let { pad to it } }.toMap()
        return PadTakeRecord(track, start, end, bpm, kept.map(PadSpanRecord::of), used)
    }

    /** How many pads [take] played: one whose sound changed meanwhile has a file for each sound, and counts once. */
    fun padsPlayed(take: PadTakeRecord): Int = take.pads.distinctBy { it % LivePads.ALL }.size

    /** The take of [p] that can be split into pads (its track still there, still playing the pads: C18-live-84), or null. */
    fun takeOf(p: Project): PadTakeRecord? =
        p.padLive.take?.takeIf { r -> r.spans.isNotEmpty() && p.audioTracks.any { t ->
            // S-20-8: a track holds the pads of several takes: those playing are the ones told.
            t.id == r.track && t.clip?.name == DefaultNames.PADS_LIVE && r.clips[LivePadTake.WHOLE].let { it == null || it.file == t.clip?.file }
        } }

    /**
     * [pcm] at [gain] and placed at [pan] (-1 left, 1 right), as the mixer's strip plays it
     * (Mixer.cpp: equal power, unity in the middle). A mono sound off the middle becomes stereo.
     */
    fun placed(pcm: Pcm, gain: Float, pan: Float): Pcm {
        val side = pan.coerceIn(-1f, 1f)
        if (side == 0f) {
            if (gain != 1f) for (k in pcm.data.indices) pcm.data[k] *= gain
            return pcm
        }
        val angle = (side + 1) * PI / 4
        val left = (cos(angle) * sqrt(2.0)).toFloat() * gain
        val right = (sin(angle) * sqrt(2.0)).toFloat() * gain
        val out = if (pcm.channels == 2) pcm.data else FloatArray(pcm.frames * 2) { pcm.data[it / 2] }
        for (f in 0 until pcm.frames) {
            out[f * 2] *= left
            out[f * 2 + 1] *= right
        }
        return Pcm(out, 2, pcm.sampleRate)
    }

    /** Pad [pad] of [r] alone, as on the take's track ([sounds]: each pad's sound as the engine plays it). */
    fun padSound(r: PadTakeRecord, pad: Int, sounds: Map<Int, Pcm>, rate: Int = ResampleSource.RATE): Pcm? =
        PadBounce.render(r.spans.filter { it.pad == pad }.map { it.span() }, r.clipList(), sounds, r.start, r.end, r.bpm, rate)

    /** A pad's file name: « a1-kick » (its page and place, then its sound). [pad] past the last: a further sound of the same pad ([LivePadTake.settled]). */
    fun label(pad: Int, clip: LiveClip?): String {
        val name = clip?.let { DefaultNames.shownSample(it.name) }.orEmpty().lowercase()
            // \p{M}: Hindi's or Arabic's vowel signs are part of their letter (C18-live-86).
            .replace(Regex("[^\\p{L}\\p{M}\\p{N}]+"), "-").trim('-').takeWhole(20).trim('-')
        val where = padName(pad % LivePads.ALL).lowercase()
        return if (name.isEmpty()) "pad-$where" else "$where-$name"
    }
}

/** « Pistes séparées » as the sheet shows it. */
sealed interface PerfStemsUi {
    data object Idle : PerfStemsUi
    /** Pad [done] of [total] being written. */
    data class Running(val done: Int, val total: Int) : PerfStemsUi
    /** Written ([files]), each also copied to Musique › BenStudio when [inMusic]. */
    data class Done(val files: List<File>, val inMusic: Boolean) : PerfStemsUi
    data class Failed(val message: String) : PerfStemsUi
}

/**
 * « Partager ma perf », held by [PadLiveController.perf]: the sound (the song the take wrote, with
 * its effects: the app's « Partager mon morceau ») and « Pistes séparées » (one WAV per pad of the
 * take, [PerfExport]), copied to Musique › BenStudio and handed to Android's share menu.
 */
class PerfShare(private val vm: RhythmViewModel) {
    private val _stems = MutableStateFlow<PerfStemsUi>(PerfStemsUi.Idle)
    val stems: StateFlow<PerfStemsUi> = _stems.asStateFlow()

    private var job: Job? = null
    /** Watches for the take [stems] speaks of to go. */
    private var watch: Job? = null

    /**
     * [now] still holds the performance [record] of [p]: its pads, and no newer take over it. S-05-4: a song changed since (its
     * parts, its bricks) still holds it.
     */
    private fun holds(now: Project, p: Project, record: PadTakeRecord?): Boolean =
        PerfExport.takeOf(now) == record && now.liveTake == p.liveTake && (record != null || now.song == p.song)

    /**
     * What the sheet says at the end, about the take [record] of [p]. C18-live-83: as soon as the
     * project holds another performance (or none), it goes: the new one's sheet starts from nothing.
     */
    private fun say(end: PerfStemsUi, p: Project, record: PadTakeRecord?) {
        watch?.cancel()
        // N-05-1: another perf is open by now: its sheet hears nothing of this one.
        if (!holds(vm.project.value, p, record)) {
            if (_stems.value is PerfStemsUi.Running) _stems.value = PerfStemsUi.Idle
            return
        }
        _stems.value = end
        watch = vm.viewModelScope.launch {
            vm.project.first { !holds(it, p, record) }
            _stems.compareAndSet(end, PerfStemsUi.Idle)
        }
    }

    /** How far the writing under way is. */
    private var progress = PerfStemsUi.Running(0, 0)
    /** The perf being written, while it is. */
    private var writes: (Project) -> Boolean = { false }

    /** N-05-1: the writing under way, told only while its own perf is the project's (it goes on all the same). */
    private fun tell(now: PerfStemsUi.Running) {
        progress = now
        follow(vm.project.value)
    }

    private fun follow(q: Project) {
        if (writes(q)) _stems.value = progress else if (_stems.value is PerfStemsUi.Running) _stems.value = PerfStemsUi.Idle
    }

    /** C18-live-82: what went wrong, in plain words; the system's own go to the log only. */
    private fun words(e: Exception): String = when {
        e is NoPadSound -> tr("Les sons des pads de la prise sont introuvables.")
        e.isStorageFull() -> tr("L'appareil est plein : libère de la place, puis réessaie.")
        else -> tr("Le fichier n'a pas pu être créé.")
    }

    private class NoPadSound : Exception("no pad sound")

    /** Tests: where the files go instead of Android's share menu. */
    internal var shareForTest: ((List<File>) -> Unit)? = null

    /** The pads' files are being written, or a cancelled writing still ends (its cleanup runs). */
    val busy: Boolean get() = job?.isCompleted == false

    /** « Partager le son »: the song the take wrote, in [format], through the app's own share. */
    fun shareSound(format: ExportFormat) = vm.shareSong(format)  // says so itself while [busy]

    /** « Partager les pistes »: one WAV per pad of the last take, then Android's share menu. */
    fun shareStems(context: Context) {
        // A cancelled share still ending (its cleanup runs) counts too: a new one would see its notice closed.
        val other = when {
            busy -> if (job?.isCancelled == true || !writes(vm.project.value)) tr("Un partage est déjà en cours : attends qu'il finisse.") else return
            vm.videoBusy -> tr("Une vidéo est en cours : attends qu'elle finisse.")
            vm.export.value.running || vm.exportBusy -> tr("Un partage est déjà en cours : attends qu'il finisse.")
            else -> null
        }
        if (other != null) {
            if (!busy) watch?.cancel()  // a writing under way still follows its own perf
            _stems.value = PerfStemsUi.Failed(other)
            return
        }
        val p = vm.project.value
        val record = PerfExport.takeOf(p)
        if (record == null) {
            say(PerfStemsUi.Failed(noPerfYet()), p, null)
            return
        }
        val app = context.applicationContext
        val pads = record.pads
        watch?.cancel()
        writes = { holds(it, p, record) }
        tell(PerfStemsUi.Running(0, pads.size))
        watch = vm.viewModelScope.launch { vm.project.collect { follow(it) } }
        ExportRun.begin(app, tr("Pistes de « %s »", DefaultNames.shown(p.name)), ::cancel)
        job = vm.viewModelScope.launch {
            val made = ArrayList<File>()
            // C18-live-81: the pads whose sound is gone, said by their names.
            val missing = ArrayList<Int>()
            val named = HashMap<String, Int>()
            var ending: String? = null
            try {
                var music = true
                val track = p.audioTracks.firstOrNull { it.id == record.track }
                // The clip's gain and the « Pads live » strip's fader (0.8 = unity, squared law), as heard.
                val fader = track?.let { p.mixer.channels.getOrNull(AudioTrack.mixerChannel(it.id))?.volume } ?: 0.8f
                val pan = track?.let { p.mixer.channels.getOrNull(AudioTrack.mixerChannel(it.id))?.pan } ?: 0f
                val gain = (track?.clip?.gain ?: 1f) * (fader / 0.8f) * (fader / 0.8f)
                for ((i, pad) in pads.withIndex()) {
                    tell(PerfStemsUi.Running(i, pads.size))
                    ExportRun.progress(i.toFloat() / pads.size, tr("Pad %1\$d sur %2\$d", i + 1, pads.size))
                    val clip = record.clips[pad]
                    val src = clip?.let { withContext(Dispatchers.IO) { runCatching { PadSound.shaped(vm.padSamples.read(it.file), it) }.getOrNull() } }
                    if (clip == null || src == null) {
                        missing += pad
                        continue
                    }
                    // S-20-1: two sounds of one name on one pad: the second says « 2 ».
                    val label = PerfExport.label(pad, clip).let { l -> (named.merge(l, 1, Int::plus) ?: 1).let { n -> if (n == 1) l else "$l-$n" } }
                    val file = withContext(Dispatchers.IO) {
                        val pcm = PerfExport.padSound(record, pad, mapOf(pad to src))?.let { PerfExport.placed(it, gain, pan) } ?: return@withContext null
                        if (!isActive) return@withContext null
                        val out = WavExporter.newFile(app, "${DefaultNames.shown(p.name).take(24)}-$label")
                        FloatWav.write(out, pcm)
                        out
                    } ?: continue
                    made += file
                    music = withContext(Dispatchers.IO) { WavExporter.copyToMusic(app, file) } && music
                }
                if (made.isEmpty()) throw NoPadSound()
                if (missing.isEmpty()) {
                    say(PerfStemsUi.Done(made.toList(), music), p, record)
                    ending = tr("Pistes prêtes (fichiers : %d)", made.size)
                } else {
                    val said = tr("Pads sans leur son : %s. Les autres pistes sont prêtes.", missing.map { it % LivePads.ALL }.distinct().joinToString(", ") { padName(it) })
                    say(PerfStemsUi.Failed(said), p, record)
                    ending = said
                }
                AppLog.add("Perf : ${made.size} pistes de pads, ${missing.size} sans leur son")
                shareForTest?.let { it(made.toList()) } ?: WavExporter.share(app, made, tr("Partager mes pistes"))
            } catch (e: CancellationException) {
                made.forEach { it.delete() }
                watch?.cancel()
                if (_stems.value is PerfStemsUi.Running) _stems.value = PerfStemsUi.Idle
                throw e
            } catch (e: Exception) {
                made.forEach { it.delete() }
                AppLog.add("Perf : pistes impossibles (${e.message ?: e.javaClass.simpleName})")
                val said = words(e)
                say(PerfStemsUi.Failed(said), p, record)
                ending = said
            } catch (e: OutOfMemoryError) {
                made.forEach { it.delete() }
                val said = tr("Pas assez de mémoire pour ces pistes : essaie une prise plus courte.")
                say(PerfStemsUi.Failed(said), p, record)
                ending = said
            } finally {
                ExportRun.end(ending)
            }
        }
    }

    /** Cancels: the job is kept until it has ended, so nothing new starts while it cleans up. */
    fun cancel() {
        writes = { false }  // it no longer tells how far it is
        job?.cancel()
    }

    /** The sheet closed: what it said goes. */
    fun reset() {
        if (busy && _stems.value is PerfStemsUi.Running) return
        if (!busy) watch?.cancel()
        _stems.value = PerfStemsUi.Idle
    }
}

/** What « Partager ma perf » shows. */
class PerfShareUi(
    /** The take's song lasts this long (0: no song yet). */
    val seconds: Int,
    /** Pads the take kept (0: none, « Pistes séparées » is off). */
    val pads: Int,
    val format: ExportFormat,
    val stems: PerfStemsUi,
    /** The sound's own export runs (its progress is in its own window). */
    val soundRunning: Boolean,
)

class PerfShareActions(
    val setFormat: (ExportFormat) -> Unit = {},
    val shareSound: () -> Unit = {},
    val shareStems: () -> Unit = {},
    /** S-50-3: the perf heard again once its « Perf gardée » message is gone. */
    val listen: () -> Unit = {},
    val close: () -> Unit = {},
)

/**
 * « Partager ma perf »: the sound in one file (M4A to send, WAV for the best), or the pads one file
 * each (« Pistes séparées », for another app). Nothing to share yet: says how to make a perf.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfShareSheet(ui: PerfShareUi, actions: PerfShareActions) {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ScaledBottomSheet(onDismissRequest = actions.close, sheetState = state, containerColor = Neon.Surface) { PerfShareContent(ui, actions) }
}

/** T17-55: no performance yet: how to make one, and where a take of the other red button is. */
private fun noPerfYet(): String = tr("Pas encore de perf gardée : touche ● REC, joue, puis touche Fin.") + " " +
    tr("Une prise faite avec « Enregistrer ce que je joue » est sur son pad ou dans sa brique.")

/** The sheet's content (captured on its own by the screenshots: a sheet is a window of its own). */
@Composable
fun PerfShareContent(ui: PerfShareUi, actions: PerfShareActions) {
    run {
        Column(
            Modifier.fillMaxWidth().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 16.dp)
                .testTag("perf_share"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(tr("Partager ma perf"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                IconButton(onClick = actions.close, modifier = Modifier.testTag("perf_share_close")) {
                    Icon(Icons.Filled.Close, contentDescription = tr("Fermer"), tint = Neon.TextSecondary)
                }
            }
            if (ui.seconds <= 0) {
                Text(noPerfYet(), style = MaterialTheme.typography.bodyMedium,
                    color = Neon.TextPrimary, modifier = Modifier.testTag("perf_share_none"))
                return@Column
            }
            Text(
                tr("Ta perf : %s", "%d:%02d".format(ui.seconds / 60, ui.seconds % 60)) + if (ui.pads > 0) " · " + tr("pads joués : %d", ui.pads) else "",
                style = MaterialTheme.typography.bodyMedium, color = Neon.TextSecondary, modifier = Modifier.testTag("perf_share_what"),
            )
            FilledTonalButton(onClick = actions.listen, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("perf_share_listen")) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                Text("  " + tr("Écouter"), fontWeight = FontWeight.Bold)
            }
            Card {
                Text(tr("Le son"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(tr("Un seul fichier avec tes effets, prêt à partager."), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
                androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(ExportFormat.M4a to tr("M4A · pour partager"), ExportFormat.Wav to tr("WAV · qualité max")).forEach { (f, label) ->
                        FilterChip(selected = ui.format == f, onClick = { actions.setFormat(f) }, label = { Text(label, maxLines = 1) },
                            colors = pillColors(), modifier = Modifier.heightIn(min = 48.dp).testTag("perf_format_${f.name}"))
                    }
                }
                Button(onClick = actions.shareSound, enabled = !ui.soundRunning && ui.stems !is PerfStemsUi.Running,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("perf_share_sound")) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(20.dp))
                    Text("  " + tr("Partager le son"), fontWeight = FontWeight.Bold)
                }
            }
            Card {
                Text(tr("Pistes séparées"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    if (ui.pads > 0) tr("Un fichier WAV par pad joué, pour le retravailler dans une autre appli.")
                    else tr("Les pads de cette perf n'ont pas été gardés : refais une prise avec ● REC."),
                    style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
                )
                when (val s = ui.stems) {
                    is PerfStemsUi.Running -> {
                        Text(tr("Pad %1\$d sur %2\$d…", s.done + 1, s.total), style = MaterialTheme.typography.bodySmall, modifier = Modifier.testTag("perf_stems_running"))
                        LinearProgressIndicator(progress = { (s.done.toFloat() / s.total.coerceAtLeast(1)).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
                    }
                    is PerfStemsUi.Done -> Text(
                        if (s.inMusic) tr("C'est prêt (fichiers : %d). Une copie est aussi dans Musique › BenStudio.", s.files.size)
                        else tr("C'est prêt (fichiers : %d). Choisis l'appli pour les envoyer.", s.files.size),
                        style = MaterialTheme.typography.bodySmall, color = Neon.Acid,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }.testTag("perf_stems_done"),
                    )
                    is PerfStemsUi.Failed -> Text(s.message, style = MaterialTheme.typography.bodySmall, color = Neon.RedText,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }.testTag("perf_stems_failed"))
                    PerfStemsUi.Idle -> Unit
                }
                FilledTonalButton(onClick = actions.shareStems, enabled = ui.pads > 0 && ui.stems !is PerfStemsUi.Running && !ui.soundRunning,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("perf_share_stems")) {
                    Icon(Icons.Filled.LibraryMusic, contentDescription = null, modifier = Modifier.size(20.dp))
                    Text("  " + tr("Partager les pistes"), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun Card(content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Neon.SurfaceHigh).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) { content() }
}

/** The take's song length in seconds ([p]'s song as the take wrote it). */
internal fun perfSeconds(p: Project): Int {
    if (p.song.isEmpty()) return 0
    val steps = p.song.sumOf { p.partSteps(it) }
    return (steps * 15.0 / p.tempoBpm.coerceAtLeast(1.0)).toInt()
}
