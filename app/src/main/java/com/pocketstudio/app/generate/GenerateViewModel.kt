package com.pocketstudio.app.generate

import com.pocketstudio.model.i18n.tr

import android.app.ActivityManager
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.audio.AudioEdits
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.download.VerifiedDownload
import com.pocketstudio.app.remix.SeparationJob
import com.pocketstudio.app.remix.SeparationService
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.model.T5Tokenizer
import com.pocketstudio.separation.StableAudio
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.roundToInt
import kotlin.random.Random

/** A generated sound waiting to be heard and placed. */
class Generated(val pcm: Pcm, val prompt: String, val seed: Long) {
    val name: String get() = prompt.trim().replaceFirstChar { it.uppercase() }.take(32)
}

sealed interface GenerateState {
    /** A sound is being made, checked or stopped: nothing else starts. */
    val busy: Boolean get() = this is Checking || this is Running || this is Cancelling

    data object Idle : GenerateState
    data object Checking : GenerateState
    data class Running(val progress: Float) : GenerateState
    /** « Annuler » was heard; the work stops at its next look (S-10-2). */
    data object Cancelling : GenerateState
    data class Failed(val message: String) : GenerateState
}

/**
 * Text to sound on the phone (Stable Audio Open Small, powered by Stability AI). The model is
 * downloaded by the separation service; generation itself takes seconds, so it runs here.
 */
class GenerateViewModel(app: Application) : AndroidViewModel(app) {
    val download: StateFlow<ModelDownload> = GenerationJob.download

    private val _installed = MutableStateFlow(false)
    val installed: StateFlow<Boolean> = _installed.asStateFlow()

    private val _state = MutableStateFlow<GenerateState>(GenerateState.Idle)
    val state: StateFlow<GenerateState> = _state.asStateFlow()

    private val _result = MutableStateFlow<Generated?>(null)
    val result: StateFlow<Generated?> = _result.asStateFlow()

    private val _playing = MutableStateFlow(false)
    val playing: StateFlow<Boolean> = _playing.asStateFlow()

    private val _prompt = MutableStateFlow("")
    val prompt: StateFlow<String> = _prompt.asStateFlow()
    private val _seconds = MutableStateFlow(4f)
    val seconds: StateFlow<Float> = _seconds.asStateFlow()

    fun setPrompt(text: String) {
        _prompt.value = text.take(300)
        dismissError()
    }

    fun setSeconds(value: Float) {
        _seconds.value = value.coerceIn(1f, StableAudio.MAX_SECONDS)
    }

    fun generate() = generate(_prompt.value, _seconds.value)

    private val cancelled = AtomicBoolean(false)
    @Volatile private var tokenizer: T5Tokenizer? = null

    /** The Générer page is on screen: only then does a finished sound play by itself. */
    var visible = false

    init {
        viewModelScope.launch {
            GenerationJob.download.collect { if (it !is ModelDownload.Running) refresh() }
        }
    }

    private suspend fun refresh() {
        val there = withContext(Dispatchers.IO) { GenerationModel.isInstalled(getApplication()) }
        // Lot C18T-10, C18-remix-72: the model is back, « Modèle abîmé » is no longer true.
        if (there && !_installed.value) dismissError()
        _installed.value = there
    }

    fun downloadModel() {
        GenerationJob.set(ModelDownload.Running(0f))
        SeparationService.downloadGenerationModel(getApplication())
    }

    fun cancelDownload() = SeparationService.cancelGenerationDownload(getApplication())

    fun removeModel() {
        if (GenerationJob.generating.get()) return
        stopPreview()
        dismissError()
        viewModelScope.launch {
            withContext(Dispatchers.IO) { GenerationModel.remove(getApplication()) }
            verified = false
            tokenizer = null
            refresh()
        }
    }

    /** Each call is a new take (a new random seed), even with the same words. */
    fun generate(prompt: String, seconds: Float) {
        if (_state.value.busy) return
        val text = prompt.trim()
        if (text.isEmpty()) {
            _state.value = GenerateState.Failed(tr("Écris d'abord ce que tu veux entendre."))
            return
        }
        if (!StableAudio.isAvailable) {
            _state.value = GenerateState.Failed(tr("La génération n'est pas disponible sur cet appareil."))
            return
        }
        if (SeparationJob.state.value.busy || GenerationJob.download.value is ModelDownload.Running) {
            _state.value = GenerateState.Failed(tr("Une séparation ou un téléchargement est en cours : attends qu'il finisse."))
            return
        }
        if (!GenerationJob.generating.compareAndSet(false, true)) return
        stopPreview()
        cancelled.set(false)
        val seed = Random.nextLong(1, Long.MAX_VALUE)
        _state.value = GenerateState.Checking
        viewModelScope.launch {
            val app = getApplication<Application>()
            // The native work cannot be interrupted halfway: it always finishes (or sees the cancel flag).
            val outcome = withContext(Dispatchers.Default + NonCancellable) {
                try { runCatching {
                    val sound = verify(app) ?: return@runCatching null
                    if (!sound) return@runCatching tr("Modèle abîmé, supprimé : retélécharge-le.")
                    // Lot C18T-10, C18-remix-39: « Annuler » is heard from the check on, not only once the sound is being made.
                    if (cancelled.get()) return@runCatching null
                    val memory = ActivityManager.MemoryInfo()
                    app.getSystemService(ActivityManager::class.java).getMemoryInfo(memory)
                    if (memory.availMem < NEEDED_RAM) {
                        return@runCatching tr("Pas assez de mémoire libre (%.1f Go, il en faut %.1f). Ferme des applis et réessaie.", memory.availMem / 1e9, NEEDED_RAM / 1e9)
                    }
                    val tokens = tokenizerFor(app).encode(text)
                    if (cancelled.get()) return@runCatching null
                    progress(0f)
                    val started = System.nanoTime()
                    val audio = StableAudio.generate(GenerationModel.dir(app), tokens, seconds, seed) { p ->
                        progress(p)
                        !cancelled.get()
                    }
                    if (audio == null) return@runCatching if (cancelled.get()) null else tr("Le modèle a échoué (mémoire ou fichiers) : réessaie.")
                    AppLog.add("Génération : « ${text.take(40)} », ${seconds.roundToInt()} s en ${(System.nanoTime() - started) / 1_000_000_000} s")
                    _result.value = Generated(AudioEdits.normalize(Pcm(audio, 2, StableAudio.SAMPLE_RATE)), text, seed)
                    null
                }.getOrElse { e ->
                    AppLog.add("Génération : ${e.javaClass.simpleName} ${e.message}")
                    if (e is OutOfMemoryError) tr("Pas assez de mémoire : essaie un son plus court.") else tr("Ça n'a pas marché (%s).", e.javaClass.simpleName)
                } } finally {
                    // Here, not after: a cleared screen never resumes past this block.
                    GenerationJob.generating.set(false)
                }
            }
            _state.value = outcome?.let { GenerateState.Failed(it) } ?: GenerateState.Idle
            if (outcome == null && _result.value != null && !cancelled.get()) playWhenDone()
        }
    }

    /** « Annuler », seen at once: the check and the model only stop at their next look. */
    fun cancel() {
        cancelled.set(true)
        _state.update { if (it.busy) GenerateState.Cancelling else it }
    }

    /** How far the sound is, unless « Annuler » was touched. */
    private fun progress(p: Float) = _state.update { if (it is GenerateState.Cancelling) it else GenerateState.Running(p) }

    fun dismissError() {
        if (_state.value is GenerateState.Failed) _state.value = GenerateState.Idle
    }

    fun discard() {
        stopPreview()
        _result.value = null
    }

    @Volatile private var verified = false

    // A corrupt model could crash ONNX Runtime: checked once per launch (a few seconds). Null: cancelled on the way.
    private fun verify(app: Application): Boolean? {
        if (verified) return true
        val ok = GenerationModel.SPECS.all {
            if (cancelled.get()) return null // not checked to the end: nothing is said of the model, nothing is deleted
            VerifiedDownload.verify(it, GenerationModel.file(app, it))
        }
        if (!ok) {
            GenerationModel.remove(app)
            _installed.value = false
        }
        verified = ok
        return ok
    }

    private fun tokenizerFor(app: Application): T5Tokenizer = tokenizer ?: T5Tokenizer.fromJson(
        GenerationModel.file(app, GenerationModel.SPECS.first { it.fileName == "tokenizer.json" }).readText(),
    ).also { tokenizer = it }

    private val player = com.pocketstudio.app.audio.PcmPlayer {
        _playing.value = false
        releaseFocus()
    }

    // REV-30: the preview takes the audio focus (another app's music ducks or pauses) and gives it back.
    private val audio = app.getSystemService(android.media.AudioManager::class.java)
    private val focus: android.media.AudioFocusRequest =
        android.media.AudioFocusRequest.Builder(android.media.AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
            .setAudioAttributes(
                android.media.AudioAttributes.Builder()
                    .setUsage(android.media.AudioAttributes.USAGE_MEDIA)
                    .setContentType(android.media.AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build(),
            )
            .setOnAudioFocusChangeListener { change ->
                if (change == android.media.AudioManager.AUDIOFOCUS_LOSS || change == android.media.AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) stopPreview()
            }
            .build()
    private var focusHeld = false

    private fun releaseFocus() {
        if (!focusHeld) return
        focusHeld = false
        audio?.abandonAudioFocusRequest(focus)
    }

    /** A sound just finished plays by itself, on its page only. */
    internal fun playWhenDone() {
        if (visible && !away) play()
    }

    // C18-remix-177: the app left (another one in front), a preview stops and a sound just made waits for its ▶.
    private var away = false
    private val screens = object : android.app.Application.ActivityLifecycleCallbacks {
        private val started = mutableSetOf<android.app.Activity>()
        override fun onActivityStarted(activity: android.app.Activity) {
            started += activity
            away = false
        }

        override fun onActivityStopped(activity: android.app.Activity) {
            started -= activity
            if (started.isNotEmpty() || activity.isChangingConfigurations) return
            away = true
            stopPreview()
        }

        override fun onActivityCreated(activity: android.app.Activity, state: android.os.Bundle?) = Unit
        override fun onActivityResumed(activity: android.app.Activity) = Unit
        override fun onActivityPaused(activity: android.app.Activity) = Unit
        override fun onActivitySaveInstanceState(activity: android.app.Activity, state: android.os.Bundle) = Unit
        override fun onActivityDestroyed(activity: android.app.Activity) = Unit
    }

    init {
        app.registerActivityLifecycleCallbacks(screens)
    }

    /** Plays the result on its own, outside the project (Android's player, not the engine). */
    fun play() {
        val r = _result.value ?: return
        // The previous sound stops first (its focus given back), then the focus is asked for this one.
        player.stop()
        focusHeld = audio?.requestAudioFocus(focus) == android.media.AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        if (!player.play(r.pcm)) {
            releaseFocus()
            _state.value = GenerateState.Failed(tr("L'écoute n'a pas pu démarrer : pose le son et écoute-le dans le projet."))
            return
        }
        _playing.value = true
    }

    fun stopPreview() {
        player.stop()
        releaseFocus()
    }

    override fun onCleared() {
        cancelled.set(true)
        getApplication<Application>().unregisterActivityLifecycleCallbacks(screens)
        stopPreview()
    }

    companion object {
        /** 11 s peaked at 1.4 GB (measured on Linux, arena off), plus margin. */
        const val NEEDED_RAM = 1_600_000_000L
    }
}
