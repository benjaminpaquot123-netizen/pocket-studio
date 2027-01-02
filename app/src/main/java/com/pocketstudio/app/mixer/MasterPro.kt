package com.pocketstudio.app.mixer

import android.app.Application
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.audio.AudioDecoder
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.export.Bands
import com.pocketstudio.app.export.Loudness
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.NativeSample
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.Insert
import com.pocketstudio.model.LoudnessTargets
import com.pocketstudio.model.MasterPro
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectCatalog
import com.pocketstudio.model.ProjectJson
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.takeWhole
import com.pocketstudio.app.rhythm.ClosingSaves
import com.pocketstudio.ui.ProSlider
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.pillColors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.roundToInt

/**
 * Lot E (« Master pro », PLAN-AUDITS-FINAUX §1 bis points 1 to 3): « Avancé » under the master in Pro
 * mode. The target in integrated LUFS and the true-peak ceiling, the master's chain in order (EQ, glue,
 * width with the bass in mono, saturation, limiter's attack and release), « A/B au même volume » and a
 * reference song heard at the same loudness. The Mode simple never shows it (its three choices stay).
 */
data class MasterProLive(
    /** « A/B au même volume » on (the engine measures and matches both sides). */
    val compare: Boolean = false,
    /** NativeEngine.LISTEN_*: what is heard. */
    val listen: Int = NativeEngine.LISTEN_MASTER,
    /** A song is being imported as the reference. */
    val busy: Boolean = false,
    /** The project's reference is on its way to the engine: until then « Référence » is silent (S-n8-3). */
    val reading: Boolean = false,
    val error: String? = null,
)

/** What the master pro panel needs from the ViewModel (held by RhythmViewModel in one field). */
class MasterProController(
    private val scope: CoroutineScope,
    private val app: Application,
    val project: StateFlow<Project>,
    private val edit: (label: String, transform: (MasterPro) -> MasterPro) -> Unit,
    private val sync: () -> Unit,
    private val setInsertType: (ch: Int, slot: Int, type: EffectType) -> Unit,
    private val setMonoBass: (Float) -> Unit,
    private val projectId: () -> String,
    /** Runs work made of several edits as one step of « Annuler » (by default each edit is its own). */
    private val asOneStep: (work: () -> Unit) -> Unit = { it() },
) {
    private val _live = MutableStateFlow(MasterProLive())
    val live: StateFlow<MasterProLive> = _live.asStateFlow()
    private var installedFor: String? = null
    private var bands: Pair<String, DoubleArray?>? = null

    fun setTarget(lufs: Float?) {
        edit("pro-target") { it.copy(targetLufs = lufs?.coerceIn(MasterPro.MIN_LUFS, MasterPro.MAX_LUFS)) }
        sync()
    }

    fun setCeiling(db: Float) {
        edit("pro-ceiling") { it.copy(ceilingDb = db) }
        sync()
    }

    fun setAttack(share: Float) {
        edit("pro-attack") { it.copy(attack = share.coerceIn(0.2f, 1f)) }
        sync()
    }

    fun setRelease(scale: Float) {
        edit("pro-release") { it.copy(release = scale.coerceIn(0.25f, 4f)) }
        sync()
    }

    fun setMonoBassHz(hz: Float) = setMonoBass(hz)

    /** « A/B au même volume »: on, the engine measures both sides and brings them to the quietest one's loudness. */
    fun setCompare(on: Boolean) {
        if (NativeEngine.isAvailable) {
            NativeEngine.setMasterCompare(on)
            if (!on) NativeEngine.setMasterListen(NativeEngine.LISTEN_MASTER)
        }
        _live.update { it.copy(compare = on, listen = if (on) it.listen else NativeEngine.LISTEN_MASTER) }
    }

    fun setListen(listen: Int) {
        if (listen != NativeEngine.LISTEN_MASTER && !_live.value.compare) setCompare(true)
        if (NativeEngine.isAvailable) NativeEngine.setMasterListen(listen)
        _live.update { it.copy(listen = listen) }
    }

    /** The panel is closed: the master heard as always. */
    fun leave() {
        if (_live.value.compare || _live.value.listen != NativeEngine.LISTEN_MASTER) setCompare(false)
    }

    /**
     * The master's chain in order, each stage in the master's slots. A stage already there is kept, switched on again
     * if it was off (C18-morceau-25) and moved to its turn (C18-morceau-26: the order read is the order that plays);
     * the user's other effects do not move. [wake] and [move] keep a stage's settings (the Mix's own actions);
     * without them it starts again from its defaults. One button, one « Annuler »: all of it goes through [asOneStep].
     */
    fun putChain(
        wake: ((slot: Int) -> Unit)? = null,
        move: ((from: Int, to: Int) -> Unit)? = null,
    ) = asOneStep {
        val now = project.value.mixer.master.toMutableList()
        CHAIN.mapNotNull { stageSlot(now, it) }.filter { now[it].bypass }.forEach { s ->
            if (wake != null) wake(s) else setInsertType(Mixer.MASTER, s, now[s].effect)
            now[s] = now[s].copy(bypass = false)
        }
        val free = now.indices.filter { now[it].effect == EffectType.NONE }
        CHAIN.filter { stageSlot(now, it) == null }.zip(free).forEach { (stage, slot) ->
            setInsertType(Mixer.MASTER, slot, stage)
            now[slot] = Insert.of(stage)
        }
        // The first stage out of its turn is put there, until none is (one there twice counts where it plays first).
        repeat(CHAIN.size) {
            val at = CHAIN.mapNotNull { stageSlot(now, it) }
            val turns = at.sorted()
            val i = at.indices.firstOrNull { at[it] != turns[it] } ?: return@repeat
            val from = at[i]
            val to = turns[i]
            if (move != null) {
                move(from, to)
            } else {
                setInsertType(Mixer.MASTER, from, now[to].effect)
                setInsertType(Mixer.MASTER, to, now[from].effect)
            }
            now[from] = now[to].also { now[to] = now[from] }
        }
        if (project.value.mixer.monoBassHz <= 0f) setMonoBass(DEFAULT_MONO_BASS)
    }

    private val references get() = File(app.filesDir, "references")

    /**
     * The sound of the reference the project names: its own file (each import has one: « Annuler » back to another
     * reference finds its sound). Never another one under its name when it is gone. Null: no reference.
     */
    private fun refFile(): File? = project.value.mixer.pro?.reference?.let { File(references, File(it).name) }

    /** A file of its own for a reference song coming in. */
    private fun newRefFile(id: String): File {
        references.mkdirs()
        var n = 1
        while (true) File(references, "$id$REF_MARK$n.wav").let { if (it.createNewFile()) return it else n++ }
    }

    /**
     * This project's reference files it no longer names: kept while « Annuler » can bring them back, gone when it closes.
     * Lot C18T-N8: the last save may still fail, so those its files on the phone name stay too (they go at a later
     * closing), and a project that could not be read keeps all of its own: nobody knows which one it names.
     */
    private fun dropUnusedReferences() {
        val id = projectId()
        val kept = refFile()?.name
        // Listed now: a song imported once the project is open again is never among them.
        val unused = references.listFiles()?.filter { it.name != kept && (it.name == "$id.wav" || it.name.startsWith("$id$REF_MARK")) }.orEmpty()
        if (unused.isEmpty()) return
        val folder = File(app.filesDir, "projects/$id")
        val unreadable = lastUnreadable(id, folder)
        val written = listOf(ProjectStore.MAIN, ProjectStore.BACKUP).map { File(folder, it) }.filter { it.exists() }
            // A save cut before its rename counts only when it is all there is, as ProjectStore.load has it.
            .ifEmpty { listOf(File(folder, ProjectStore.TMP)).filter { it.exists() } } +
            listOf(File(folder, ProjectStore.OPENING)).filter { it.exists() }
        val drop = {
            val named = written.map { f -> runCatching { ProjectJson.decode(f.readText(Charsets.UTF_8)).mixer.pro?.reference?.let { File(it).name } } }
            if (named.all { it.isSuccess }) {
                val names = named.mapNotNull { it.getOrNull() }
                unused.filter { it.name !in names && it.lastModified() > unreadable }.forEach { it.delete() }
            }
        }
        // Reading a big project takes a moment: away from the screen. The next one waits for it before it opens a project.
        if (written.isEmpty()) drop() else ClosingSaves.launch { drop() }
    }

    /**
     * When project [id] was last found unreadable (0: never): set aside under another name (maybe in the trash since), or
     * its damaged files kept beside the ones taken back from its copy. The references there by then may be the ones it names.
     */
    private fun lastUnreadable(id: String, folder: File): Long {
        val aside = listOf("projects", "projects-trash").flatMap { File(app.filesDir, it).list().orEmpty().toList() }
            .filter { it.startsWith("$id${ProjectCatalog.UNREADABLE}") }.map { it.removePrefix("$id${ProjectCatalog.UNREADABLE}") }
        val beside = folder.list().orEmpty().filter { DAMAGED in it }.map { it.substringAfterLast(DAMAGED) }
        return (aside + beside).maxOfOrNull { it.takeWhile(Char::isDigit).toLongOrNull() ?: Long.MAX_VALUE } ?: 0L
    }

    private fun coverFile(id: String = projectId()) = File(app.filesDir, "covers/$id.jpg")

    /** The reference song: its first [REFERENCE_SECONDS] seconds decoded, measured, kept with the project, heard on demand. */
    fun importReference(uri: Uri) {
        if (_live.value.busy) return
        _live.update { it.copy(busy = true, error = null) }
        saidUnreadable = false
        val id = projectId()
        scope.launch {
            var made: File? = null
            try {
                val (lufs, name, file) = withContext(Dispatchers.IO) {
                    val raw = File(app.cacheDir, "reference-${System.nanoTime()}.raw")
                    try {
                        val audio = AudioDecoder.decodeToFile(app, uri, raw, REFERENCE_SECONDS.toDouble(), { false }, cut = true)
                        val frames = audio.frames.coerceAtMost(REFERENCE_SECONDS.toLong() * audio.sampleRate).toInt()
                        val data = AudioDecoder.readRaw(raw, frames, audio.channels, mono = false)
                        val meter = Loudness.Meter(audio.sampleRate, audio.channels)
                        meter.add(data, frames)
                        val lufs = meter.integrated() ?: throw java.io.IOException(tr("La référence est silencieuse."))
                        val file = newRefFile(id).also { made = it }
                        FloatWav.write(file, data, 0, frames, audio.channels, audio.sampleRate)
                        Triple(lufs.toFloat(), uri.lastPathSegment?.substringAfterLast('/')?.substringAfterLast(':')?.takeWhole(40) ?: tr("Référence"), file.name)
                    } finally {
                        raw.delete()
                    }
                }
                bands = null
                installedFor = null
                edit("pro-reference") { it.copy(reference = file, referenceName = name, referenceLufs = lufs) }
                made = null
                attach()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                AppLog.add("Référence : lecture impossible (${e.message})")
                _live.update { it.copy(error = tr("Impossible de lire ce fichier de référence.")) }
            } finally {
                // Closed meanwhile, or not written whole: nobody names it, it does not stay.
                made?.delete()
                _live.update { it.copy(busy = false) }
            }
        }
    }

    /** « Retirer »: no longer the project's nor heard; its sound stays until the project closes, for « Annuler ». */
    fun clearReference() {
        bands = null
        sayReadable()
        installedFor = null
        sayReading(false)
        if (installedBy === token) installedBy = null
        if (NativeEngine.isAvailable) NativeEngine.setReference(null, Float.NaN)
        if (_live.value.listen == NativeEngine.LISTEN_REFERENCE) setListen(NativeEngine.LISTEN_MASTER)
        edit("pro-reference") { it.copy(reference = null, referenceName = null, referenceLufs = null) }
    }

    /**
     * The panel is shown: the project's reference in the engine, once per song; without one (or
     * its file gone), the engine's own is taken out (it may be another project's, which outlives it).
     * A reference named that cannot be read is said: the one before it is never heard under its name.
     */
    fun attach() {
        if (!NativeEngine.isAvailable) return
        val lufs = project.value.mixer.pro?.referenceLufs
        val file = refFile()
        if (lufs == null || file == null || !file.isFile) {
            installedFor = null
            sayReading(false)
            if (installedBy != null) {
                installedBy = null
                NativeEngine.setReference(null, Float.NaN)
            }
            if (file == null) sayReadable() else sayUnreadable("fichier absent")
            return
        }
        if (installedFor == file.path && installedBy === token) return
        // Out before the next one is read: a big file takes a moment, never heard with the one before under its name.
        // Another project's too (S-n8-3): its own may still be open while this one's panel shows.
        if (installedBy != null) NativeEngine.setReference(null, Float.NaN)
        installedFor = file.path
        installedBy = token
        sayReading(true)
        scope.launch {
            val sample = withContext(Dispatchers.IO) {
                runCatching { FloatWav.read(file) }.getOrNull()?.let { NativeSample.create(it.data, it.channels, it.sampleRate) }
            }
            // Read meanwhile, but no longer the one wanted (« Retirer », « Annuler », another project): not installed.
            val wanted = installedFor == file.path && installedBy === token
            if (installedFor == file.path) sayReading(false)  // else another one is being read, or none: said there
            if (sample == null) {
                if (!wanted) return@launch
                installedFor = null
                installedBy = null
                NativeEngine.setReference(null, Float.NaN)
                sayUnreadable("fichier illisible")
                return@launch
            }
            if (wanted) {
                NativeEngine.setReference(sample, lufs)
                sayReadable()
            }
            sample.close()  // the engine holds its own reference
        }
    }

    private fun sayReading(on: Boolean) = _live.update { it.copy(reading = on) }

    /** The error shown is the reference's file, not a song that could not be imported. */
    private var saidUnreadable = false

    private fun sayUnreadable(why: String) {
        AppLog.add("Référence : $why")
        saidUnreadable = true
        // Nothing to hear there: back to the master, not a silence.
        if (_live.value.listen == NativeEngine.LISTEN_REFERENCE) setListen(NativeEngine.LISTEN_MASTER)
        _live.update { it.copy(error = tr("Impossible de lire ce fichier de référence.")) }
    }

    /** Another reference is there, or none: what was said of the one before goes. */
    private fun sayReadable() {
        if (!saidUnreadable) return
        saidUnreadable = false
        _live.update { it.copy(error = null) }
    }

    /**
     * The project closes ([RhythmViewModel.onCleared]): its reference leaves the engine (unless the
     * next project's screen installed its own meanwhile), and the master is heard as always.
     */
    fun close() {
        dropUnusedReferences()
        if (!NativeEngine.isAvailable) return
        if (installedBy === token) {
            installedBy = null
            NativeEngine.setReference(null, Float.NaN)
        }
        installedFor = null
        sayReading(false)
        if (_live.value.listen == NativeEngine.LISTEN_REFERENCE) NativeEngine.setMasterListen(NativeEngine.LISTEN_MASTER)
    }

    /** This controller's mark on the reference the engine holds ([installedBy]). */
    private val token = Any()

    /** The reference's octave bands (dB against its whole), for the export's report; null without one. Worker thread. */
    fun referenceBands(): DoubleArray? {
        val file = refFile()?.takeIf { it.exists() } ?: return null
        bands?.takeIf { it.first == file.path }?.let { return it.second }
        return Bands.of(file).also { bands = file.path to it }
    }

    /** The cover for the files' tags (JPEG), null without one. Worker thread. */
    fun coverBytes(): ByteArray? = coverFile().takeIf { it.exists() && it.length() in 1..MAX_COVER_BYTES }?.readBytes()

    fun hasCover(): Boolean = coverFile().exists()

    /** A cover picked: kept as a JPEG at most 600 px wide. */
    fun setCover(uri: Uri?) {
        val file = coverFile()
        scope.launch(Dispatchers.IO) {
            if (uri == null) {
                file.delete()
                return@launch
            }
            runCatching {
                val bitmap = app.contentResolver.openInputStream(uri)?.use { android.graphics.BitmapFactory.decodeStream(it) } ?: return@runCatching
                val scale = minOf(1f, 600f / maxOf(bitmap.width, bitmap.height))
                val small = if (scale < 1f) android.graphics.Bitmap.createScaledBitmap(bitmap, (bitmap.width * scale).roundToInt(), (bitmap.height * scale).roundToInt(), true) else bitmap
                file.parentFile?.mkdirs()
                file.outputStream().use { small.compress(android.graphics.Bitmap.CompressFormat.JPEG, 88, it) }
            }.onFailure { AppLog.add("Pochette : lecture impossible (${it.message})") }
        }
    }

    companion object {
        /** Which controller's reference the engine holds (null: none); the engine outlives projects. */
        @Volatile private var installedBy: Any? = null

        const val REFERENCE_SECONDS = 90
        /** Between the project's id and the song's number in a reference's file name. */
        private const val REF_MARK = "~"
        /** In the name of a damaged file kept beside the project's ([ProjectStore.keepUnreadable]), before its time. */
        private const val DAMAGED = ".illisible-"
        const val MAX_COVER_BYTES = 2L * 1024 * 1024
        const val DEFAULT_MONO_BASS = 120f
        val MONO_BASS = listOf(0f, 80f, 120f, 160f)
        /** The chain's stages, in the order they play. */
        val CHAIN = listOf(EffectType.PARAM_EQ, EffectType.COMPRESSOR, EffectType.WIDENER, EffectType.SATURATION)

        /** The effects that count as [stage] (any EQ is the EQ). */
        fun stageTypes(stage: EffectType): Set<EffectType> = if (stage == EffectType.PARAM_EQ) setOf(EffectType.PARAM_EQ, EffectType.EQ) else setOf(stage)

        /** Where [stage] stands on the master: the first one that works, else the first one switched off; null: absent. */
        private fun stageSlot(master: List<Insert>, stage: EffectType): Int? {
            val all = master.indices.filter { master[it].effect in stageTypes(stage) }
            return all.firstOrNull { !master[it].bypass } ?: all.firstOrNull()
        }

        /** [stage] is on the master and works. */
        fun inPlace(master: List<Insert>, stage: EffectType): Boolean = stageSlot(master, stage)?.let { !master[it].bypass } == true

        /** A stage is not on the master, and every slot is taken: the button cannot put it in. */
        fun noRoom(master: List<Insert>): Boolean =
            master.none { it.effect == EffectType.NONE } && CHAIN.any { stageSlot(master, it) == null }

        /** [CHAIN] as it is listed: the stages in place in the order they play, an absent one at its own turn. */
        fun shownChain(master: List<Insert>): List<EffectType> {
            val playing = CHAIN.filter { inPlace(master, it) }.sortedBy { stageSlot(master, it) }.iterator()
            return CHAIN.map { if (inPlace(master, it)) playing.next() else it }
        }

        fun stageName(stage: EffectType): String = when (stage) {
            EffectType.PARAM_EQ -> tr("Égaliseur")
            EffectType.COMPRESSOR -> tr("Compresseur de bus (glue)")
            EffectType.WIDENER -> tr("Largeur stéréo")
            else -> tr("Saturation douce")
        }
    }
}

/** What the mixer screen gives the panel (MixerActions.pro). */
data class MasterProActions(
    val controller: MasterProController? = null,
    val live: StateFlow<MasterProLive> = MutableStateFlow(MasterProLive()),
    /** « Avancé » › the file's final form (ExportUi.pro). */
    val setExportOptions: (com.pocketstudio.app.export.ExportOptions) -> Unit = {},
    /** « Mettre la chaîne pro »: a master effect switched on again, two of them swapped, their settings kept (null: the controller's own way). */
    val wake: ((slot: Int) -> Unit)? = null,
    val move: ((from: Int, to: Int) -> Unit)? = null,
)

/** « Avancé » under the master (Pro mode). [limiterGain]: the limiter's gain now (linear, the meters' [LIMITER_METER]). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MasterProPanel(actions: MasterProActions, limiterGain: () -> Float = { 1f }) {
    val c = actions.controller ?: return
    val project by c.project.collectAsState()
    MasterProPanel(project.mixer.pro, project.mixer.master, project.mixer.monoBassHz, actions, limiterGain)
}

/** « Relâchement : 150 ms (30 ms après une crête brève) »: MasterChain's release times (150 ms in the music, 30 after a short peak) scaled by [scale]. */
internal fun releaseText(scale: Float): String =
    tr("Relâchement : %1\$d ms (%2\$d ms après une crête brève)", (150 * scale).roundToInt(), (30 * scale).roundToInt())

/** « Réduction de gain : −2,4 dB » (the limiter's gain now, linear), « Réduction de gain : 0 dB » when it does nothing. */
internal fun gainReductionText(gain: Float): String {
    val db = if (gain > 0f && gain < 1f) 20.0 * kotlin.math.log10(gain.toDouble()) else 0.0
    return if (db <= -0.05) tr("Réduction de gain : %s dB", LoudnessTargets.format(db)) else tr("Réduction de gain : 0 dB")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MasterProPanel(pro: MasterPro?, master: List<Insert>, monoBassHz: Float, actions: MasterProActions, limiterGain: () -> Float = { 1f }) {
    val c = actions.controller ?: return
    var open by rememberSaveable { mutableStateOf(false) }
    // Chantier 2 (G4): the shared fold, what it holds said on it closed (a value changed from the default in orange).
    com.pocketstudio.ui.Disclosure(tr("Avancé : master pro"), masterProSummary(pro, monoBassHz), open, { open = !open }, Modifier.testTag("master_pro"))
    if (!open) return
    DisposableEffect(c) { onDispose { c.leave() } }
    LaunchedEffect(c, pro?.reference) { c.attach() }
    val live by actions.live.collectAsState()
    val p = pro ?: MasterPro()
    val colors = pillColors(Neon.Cyan)
    val small = MaterialTheme.typography.bodySmall
    Column(Modifier.testTag("master_pro_panel"), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        // 1. The target is « Volume visé » above, the one of the app (audit ultra round 1: two rows disagreed there).
        com.pocketstudio.ui.WithHelp(com.pocketstudio.app.help.ScreenHelp.MASTER_CEILING, about = listOf("pro_ceiling_*")) {
            Text(tr("Plafond de crête (mesuré après compression)"), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f, fill = false))
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            MasterPro.CEILINGS.forEach { db ->
                FilterChip(selected = p.ceilingDb == db, onClick = { c.setCeiling(db) }, label = { Text("${LoudnessTargets.format(db.toDouble())} dBTP") },
                    colors = colors, modifier = Modifier.testTag("pro_ceiling_$db"))
            }
        }
        // 2. The chain, in the order it plays.
        com.pocketstudio.ui.WithHelp(
            com.pocketstudio.app.help.ScreenHelp.MASTER_CHAIN, about = listOf("pro_mono_*", "pro_attack", "pro_release", "pro_chain"),
        ) {
            Text(tr("La chaîne du master, dans l'ordre"), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f, fill = false))
        }
        // C18-morceau-26: the stages in place are listed in the order they play, whatever the order they were put in.
        val shown = MasterProController.shownChain(master)
        shown.forEachIndexed { i, stage ->
            val there = MasterProController.inPlace(master, stage)
            Text("${i + 1}. ${MasterProController.stageName(stage)} · " + if (there) tr("en place") else tr("absent"),
                style = small, color = if (there) Neon.Acid else Neon.TextSecondary, modifier = Modifier.testTag("pro_stage_$i"))
        }
        Text(tr("Grave en mono sous"), style = small)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            MasterProController.MONO_BASS.forEach { hz ->
                FilterChip(selected = monoBassHz == hz, onClick = { c.setMonoBassHz(hz) },
                    label = { Text(if (hz == 0f) tr("Non") else "${hz.roundToInt()} Hz") }, colors = colors, modifier = Modifier.testTag("pro_mono_${hz.roundToInt()}"))
            }
        }
        Text("5. " + tr("Limiteur : look-ahead 1 ms"), style = small, color = Neon.Acid)
        // Audit ultra round 1 (n° 19): what the limiter takes off now, beside its settings.
        val reduction by androidx.compose.runtime.remember(limiterGain) { androidx.compose.runtime.derivedStateOf { gainReductionText(limiterGain()) } }
        Text(reduction, style = small, color = Neon.Cyan, modifier = Modifier.testTag("pro_gain_reduction"))
        Text(tr("Attaque : %d %% du look-ahead", (p.attack * 100).roundToInt()), style = small)
        ProSlider(value = p.attack, onValueChange = { c.setAttack((it * 20).roundToInt() / 20f) }, valueRange = 0.2f..1f, label = tr("Attaque"), valueText = tr("Attaque : %d %% du look-ahead", (p.attack * 100).roundToInt()), modifier = Modifier.testTag("pro_attack"))
        Text(releaseText(p.release), style = small)
        ProSlider(value = p.release, onValueChange = { c.setRelease((it * 4).roundToInt() / 4f) }, valueRange = 0.25f..4f, label = tr("Relâchement"), valueText = releaseText(p.release), modifier = Modifier.testTag("pro_release"))
        val noRoom = MasterProController.noRoom(master)
        var asked by rememberSaveable(c) { mutableStateOf(false) }
        LaunchedEffect(noRoom) { if (!noRoom) asked = false }  // room made: a master filled again later was not asked about
        OutlinedButton(onClick = { c.putChain(actions.wake, actions.move); asked = MasterProController.noRoom(c.project.value.mixer.master) }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("pro_chain")) {
            Text(tr("Mettre la chaîne pro (réglages dans « Effets »)"))
        }
        // V1-045: the touch is answered beside the button (the stages' lines stand higher, often off screen).
        if (shown == MasterProController.CHAIN && shown.all { MasterProController.inPlace(master, it) }) {
            Text(tr("La chaîne pro est en place."), style = small, color = Neon.Acid,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }.testTag("pro_chain_state"))
        } else if (asked && noRoom) {  // S-16-6: no warning about a chain nobody asked for
            Text(tr("Toutes les places sont prises : retire un effet dans « Effets » pour mettre la chaîne entière."), style = small, color = Neon.Amber,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }.testTag("pro_chain_full"))
        }
        // 3. A/B and the reference at the same loudness.
        com.pocketstudio.ui.WithHelp(
            com.pocketstudio.app.help.ScreenHelp.MASTER_AB, about = listOf("pro_listen_*", "pro_compare", "pro_reference", "pro_reference_clear"),
        ) {
            Text(tr("Écouter"), style = MaterialTheme.typography.bodyMedium)
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            listOfNotNull(
                NativeEngine.LISTEN_MASTER to tr("A · avec le master"),
                NativeEngine.LISTEN_WITHOUT to tr("B · sans le master"),
                (NativeEngine.LISTEN_REFERENCE to tr("Référence")).takeIf { p.reference != null },
            ).forEach { (l, label) ->
                FilterChip(selected = live.listen == l, onClick = { c.setListen(l) }, label = { Text(label) }, colors = colors,
                    modifier = Modifier.testTag("pro_listen_$l"))
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            FilterChip(selected = live.compare, onClick = { c.setCompare(!live.compare) }, label = { Text(tr("Au même volume")) }, colors = colors,
                modifier = Modifier.testTag("pro_compare"))
        }
        Text(
            if (live.compare) tr("Les deux côtés sont mis au même volume : tu entends ce que le master change, pas qu'il est plus fort.")
            else tr("Sans « Au même volume », le plus fort semble souvent le meilleur."),
            style = small, color = Neon.TextSecondary,
        )
        val pick = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> uri?.let(c::importReference) }
        val reading = live.busy || live.reading
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(onClick = { pick.launch(arrayOf("audio/*")) }, enabled = !reading, modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("pro_reference")) {
                Text(if (reading) tr("Lecture…") else if (p.reference == null) tr("Importer une référence") else tr("Changer la référence"), maxLines = 2)
            }
            if (p.reference != null) TextButton(onClick = c::clearReference, modifier = Modifier.heightIn(min = 48.dp).testTag("pro_reference_clear")) { Text(tr("Retirer")) }
        }
        p.reference?.let {
            Text(tr("Référence : « %1\$s », %2\$s LUFS", p.referenceName ?: "", LoudnessTargets.format((p.referenceLufs ?: 0f).toDouble())),
                style = small, color = Neon.TextSecondary, modifier = Modifier.testTag("pro_reference_name"))
        }
        live.error?.let { Text(it, style = small, color = Neon.RedText) }
    }
}

/** What « Avancé : master pro » holds, said on it closed (chantier 2, G4): the ceiling, the chain, the low end in mono, the A/B listening, the reference. */
internal fun masterProSummary(pro: MasterPro?, monoBassHz: Float): List<com.pocketstudio.ui.Hidden> {
    val p = pro ?: MasterPro()
    return listOf(
        com.pocketstudio.ui.Hidden(tr("Plafond %s dB", LoudnessTargets.format(p.ceilingDb.toDouble())), p.ceilingDb != MasterPro.DEFAULT_CEILING),
        com.pocketstudio.ui.Hidden(tr("attaque et relâchement"), p.attack != 1f || p.release != 1f),
        if (monoBassHz > 0f) com.pocketstudio.ui.Hidden(tr("grave en mono sous %d Hz", monoBassHz.roundToInt()), true) else com.pocketstudio.ui.Hidden(tr("grave en mono")),
        com.pocketstudio.ui.Hidden(tr("écoute A/B")),
        if (p.reference != null) com.pocketstudio.ui.Hidden(tr("référence « %s »", p.referenceName ?: ""), true) else com.pocketstudio.ui.Hidden(tr("référence")),
    )
}
