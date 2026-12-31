package com.pocketstudio.app.remix

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.net.Uri
import android.widget.Toast
import android.provider.OpenableColumns
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.NativeStems
import com.pocketstudio.app.audio.finishOrRelease
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.pocketstudio.model.i18n.tr

class RemixViewModel(app: Application) : AndroidViewModel(app) {
    val state: StateFlow<SeparationState> = SeparationJob.state

    private val _sets = MutableStateFlow<List<StemSet>>(emptyList())
    val sets: StateFlow<List<StemSet>> = _sets.asStateFlow()

    private val _modelInstalled = MutableStateFlow(false)
    val modelInstalled: StateFlow<Boolean> = _modelInstalled.asStateFlow()

    private val _memoryProblem = MutableStateFlow<String?>(null)
    /** Why this device cannot separate a song now (checked before the model is offered), or null. */
    val memoryProblem: StateFlow<String?> = _memoryProblem.asStateFlow()
    private val _memoryNever = MutableStateFlow(false)
    /** The device is too small for good: [memoryProblem] comes without « Vérifier à nouveau ». */
    val memoryNever: StateFlow<Boolean> = _memoryNever.asStateFlow()

    private val _preview = MutableStateFlow<StemPreview?>(null)
    /** The song whose stems are being listened to on this screen, if any. */
    val preview: StateFlow<StemPreview?> = _preview.asStateFlow()
    private var previewStems: NativeStems? = null
    private var previewJob: kotlinx.coroutines.Job? = null

    init {
        // A separation Android stopped mid-way (the app was closed for memory) is said, not lost.
        SeparationJob.recover(app)
        viewModelScope.launch {
            // Refresh the list and the model flag whenever a job ends (and once at start).
            SeparationJob.state.collect { if (!it.busy) refresh() }
        }
    }

    private suspend fun refresh() {
        val app = getApplication<Application>()
        val (sets, installed) = withContext(Dispatchers.IO) { StemStore.list(app) to SeparationModel.isInstalled(app) }
        _sets.value = sets
        _modelInstalled.value = installed
        checkMemory()
    }

    /** Reads the separated songs again (the home screen's Remix opens: a project deleted since may free one). */
    fun refreshSets() {
        viewModelScope.launch { refresh() }
    }

    /** Reads the device's memory again (after closing other apps). */
    fun checkMemory() {
        val memory = android.app.ActivityManager.MemoryInfo()
        getApplication<Application>().getSystemService(android.app.ActivityManager::class.java)?.getMemoryInfo(memory) ?: return
        _memoryProblem.value = RemixMemory.problem(memory.totalMem, memory.availMem)
        _memoryNever.value = RemixMemory.never(memory.totalMem)
    }

    fun downloadModel() = SeparationService.downloadModel(getApplication())

    fun separate(uri: Uri) {
        val app = getApplication<Application>()
        // Keep read access while the service works, even if the picker's grant ends.
        runCatching { app.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
        val name = runCatching {
            app.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
                if (it.moveToFirst()) it.getString(0) else null
            }
        }.getOrNull() ?: uri.lastPathSegment ?: tr("Morceau")
        stop()
        SeparationService.separate(app, uri, songName(name))
    }

    /** The file's name without its sound ending (as the pads read it), however long; no other dot cuts it. */
    private fun songName(name: String): String {
        val ends = com.pocketstudio.app.rhythm.PadSamples.nameFrom("x." + name.substringAfterLast('.')) == "x"
        return if (ends) name.substringBeforeLast('.').ifBlank { com.pocketstudio.app.rhythm.PadSamples.nameFrom(null) } else name
    }

    fun cancel() = SeparationService.cancel(getApplication())

    fun dismiss() {
        // An interrupted song not started again: its read access is given back.
        (state.value as? SeparationState.Interrupted)?.uri?.let { uri ->
            runCatching { getApplication<Application>().contentResolver.releasePersistableUriPermission(Uri.parse(uri), android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
        }
        SeparationJob.dismiss()
    }

    /** « Relancer » after an interruption: the same song again (its read access was kept). */
    fun retry() {
        val s = state.value as? SeparationState.Interrupted ?: return
        val uri = s.uri ?: return
        stop()
        SeparationJob.dismiss()
        SeparationService.separate(getApplication(), Uri.parse(uri), s.name)
    }

    /**
     * Step 5a: the parts last switched on while listening to each song (« Voix » alone), kept even
     * once the listening stops (the destination dialog stops it first). Putting the song in a
     * project brings its four parts, the others muted ([com.pocketstudio.model.Remix.stemsHeard]).
     */
    private val heard = java.util.concurrent.ConcurrentHashMap<String, List<Boolean>>()

    /** The parts heard when [setId] was last listened to; null when it never was. */
    fun heardFor(setId: String): List<Boolean>? = heard[setId]

    /** Plays the four stems of [set] together, apart from the project (all on by default). */
    fun playAll(set: StemSet) {
        val p = _preview.value
        if (p != null && p.setId == set.id) {
            if (p.loading || !NativeEngine.isAvailable) return
            if (takeSound()) {
                NativeEngine.playPreview(true)
                _preview.value = p.copy(playing = true)
            } else {
                sayRefused()
            }
            return
        }
        start(set, List(STEMS) { true })
    }

    /** Switches one stem on or off; it never stops the others. Starts [set] if another song played. */
    fun toggleStem(set: StemSet, stem: Int) {
        val p = _preview.value
        if (p == null || p.setId != set.id) {
            start(set, List(STEMS) { it == stem })
            return
        }
        val on = p.on.mapIndexed { i, v -> if (i == stem) !v else v }
        heard[set.id] = on
        _preview.value = p.copy(on = on)
        if (NativeEngine.isAvailable) NativeEngine.setPreviewParam(stem, MUTE, if (on[stem]) 0f else 1f)
    }

    private fun start(set: StemSet, on: List<Boolean>) {
        // S-33-1: the phone's sound stays ours from one song to the next, or another app's music came back in between.
        quiet()
        heard[set.id] = on
        if (!NativeEngine.isAvailable) return giveSound()
        NativeEngine.playPreview(false)  // whatever else is being listened to
        _preview.value = StemPreview(set.id, on, loading = true)
        previewJob = viewModelScope.launch {
            // A bundle loaded while the user moved on is closed, not leaked.
            val loaded = finishOrRelease(Dispatchers.IO, NativeStems::close) {
                runCatching {
                    NativeStems.load(set.stem("drums").path, set.stem("bass").path, set.stem("other").path, set.stem("vocals").path)
                }.getOrNull()
            }
            val p = _preview.value
            if (loaded == null || p == null || p.setId != set.id || !isActive) {
                loaded?.close()
                if (loaded == null && isActive) {
                    AppLog.add("Remix : écoute impossible de « ${set.name} »")
                    _preview.value = null
                    giveSound()
                }
                return@launch
            }
            previewStems = loaded
            NativeEngine.setPreviewStems(loaded)
            slot = ++PreviewSlot.taken
            p.on.forEachIndexed { i, v -> NativeEngine.setPreviewParam(i, MUTE, if (v) 0f else 1f) }
            // Refused (a phone call): the song is there, silent, and ▶ asks again.
            val ours = takeSound()
            if (ours) NativeEngine.playPreview(true) else sayRefused()
            _preview.value = p.copy(loading = false, playing = ours, frames = loaded.frames)
        }
    }

    /** S-33-1: the phone keeps its sound: said, or « Écouter » looked dead. */
    private fun sayRefused() {
        Toast.makeText(getApplication(), tr("Un appel ou une autre appli utilise le son : réessaie après."), Toast.LENGTH_LONG).show()
    }

    fun stop() {
        giveSound()
        quiet()
    }

    /** The song listened to leaves the engine; the phone's sound stays asked for ([giveSound] gives it back). */
    private fun quiet() {
        previewJob?.cancel()
        previewJob = null
        val old = previewStems
        previewStems = null
        _preview.value = null
        // The page left, or its song started: a piece heard stops with its loop (its stop button leaves with the page).
        PreviewSlot.piece?.invoke()
        // C18-remix-140: nothing of this screen in the engine, so nothing to take out of it later: a piece may be there by then.
        if (old == null) return
        if (NativeEngine.isAvailable && slot == PreviewSlot.taken) NativeEngine.playPreview(false)
        // The engine fades the preview out over 5 ms: the stems leave once it is over, never in the same instant
        // (that cut the fade short, a click). A song started meanwhile stays in (letGo checks).
        leaving += old
        main.removeCallbacks(letGo)
        main.postDelayed(letGo, FADE_OUT_MS)
    }

    private val main = android.os.Handler(android.os.Looper.getMainLooper())
    private val leaving = ArrayList<NativeStems>()
    private val letGo = Runnable { letGo() }

    /** [PreviewSlot.taken] when this screen put its stems in the engine: another number since, and it holds a piece. */
    private var slot = -1

    private fun letGo() {
        main.removeCallbacks(letGo)
        if (leaving.isNotEmpty() && slot == PreviewSlot.taken && previewStems == null && NativeEngine.isAvailable) NativeEngine.setPreviewStems(null)
        leaving.forEach { it.close() }  // the engine keeps its own reference until it lets go
        leaving.clear()
    }

    /** Follows the playhead about 30 times a second while the Remix screen is visible. */
    suspend fun pollPreview() {
        if (!NativeEngine.isAvailable) return
        while (true) {
            val p = _preview.value
            if (p != null && p.playing) {
                val pos = NativeEngine.previewPositionNow()
                // Past the end, or stopped: the stems stay loaded, ready to play again.
                val over = pos < 0 && p.position >= 0
                if (over) giveSound()
                _preview.value = if (over) p.copy(playing = false, position = -1) else p.copy(position = pos)
            }
            kotlinx.coroutines.delay(33)
        }
    }

    fun pause() {
        val p = _preview.value ?: return
        giveSound()
        if (p.loading) {
            // C18-remix-33: still loading, so nothing to pause yet; left alone, it would start over the project.
            previewJob?.cancel()
            previewJob = null
            _preview.value = null
            return
        }
        if (NativeEngine.isAvailable) NativeEngine.playPreview(false)
        _preview.value = p.copy(playing = false, position = -1)
    }

    /**
     * C18-remix-31, C18-remix-181: a song listened to asks for the phone's sound like ▶ does (the other app falls
     * silent, and comes back once this one stops), and stops when the headphones leave.
     */
    private val audio = app.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val focus = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
        .setAudioAttributes(
            AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build(),
        )
        .setOnAudioFocusChangeListener {
            if (it == AudioManager.AUDIOFOCUS_LOSS || it == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) pause()
        }
        .build()
    private val unplugged = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) = pause()
    }
    private var sounding = false

    /** False when the phone keeps its sound (a call): nothing may play then. */
    private fun takeSound(): Boolean {
        if (sounding) return true
        if (audio.requestAudioFocus(focus) != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) return false
        ContextCompat.registerReceiver(
            getApplication(), unplugged, IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY), ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        sounding = true
        return true
    }

    private fun giveSound() {
        if (!sounding) return
        sounding = false
        runCatching { getApplication<Application>().unregisterReceiver(unplugged) }
        audio.abandonAudioFocusRequest(focus)
    }

    /** Deletes the song's stems, never those a project plays along (the screen asks first). */
    fun delete(set: StemSet) {
        if (_preview.value?.setId == set.id) stop()
        KeptSongs.said.value = null
        viewModelScope.launch {
            val app = getApplication<Application>()
            val refusal = withContext(Dispatchers.IO) {
                var gone = StemStore.delete(app, set)
                val why = if (gone) null else StemStore.refusal(app, set)
                if (!gone && why == null) gone = StemStore.delete(app, set)  // freed between the two readings
                if (gone) {
                    // C18-remix-90: its pieces have no sound any more, they leave with it (the window said so).
                    CutShelfStore.of(app).removeSong(set.id)
                }
                why
            }
            if (refusal != null) {
                AppLog.add("Remix : « ${set.name} » gardé, un projet l'utilise")
                KeptSongs.said.value = set.id to refusal
            }
            refresh()
        }
    }

    override fun onCleared() {
        stop()
        letGo()
    }
}

/**
 * C18-remix-140: the engine has one preview player, for a song's stems (this screen) and for a piece ([StemBoardRouter]).
 * [taken] counts who put a sound in it, so the one leaving never takes the next one's sound out; [piece] stops the
 * piece being listened to, null when there is none. Main thread only.
 */
internal object PreviewSlot {
    var taken = 0
    var piece: (() -> Unit)? = null
}

/** Listening to a song's stems together; [on] says which ones sound. [position] -1 = stopped. */
data class StemPreview(
    val setId: String,
    val on: List<Boolean>,
    val loading: Boolean = false,
    val playing: Boolean = false,
    val position: Long = -1,
    val frames: Long = 0,
)

private const val STEMS = 4
private const val MUTE = 1  // StemPlayer::Mute
private const val FADE_OUT_MS = 30L  // well past the engine's 5 ms preview fade, plus a callback or two
