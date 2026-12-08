package com.pocketstudio.app.remix

import android.content.Context
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject
import java.io.File

/** What the separation service is doing, for the Remix screen and the notification. */
sealed interface SeparationState {
    data object Idle : SeparationState
    data class DownloadingModel(val progress: Float) : SeparationState
    data class Decoding(val name: String) : SeparationState
    /** [startedAt]: when the model started ([android.os.SystemClock.elapsedRealtime]); null: not known. */
    data class Separating(val name: String, val progress: Float, val startedAt: Long? = null) : SeparationState
    data class Analysing(val name: String) : SeparationState
    data class Done(val set: StemSet) : SeparationState
    data class Failed(val message: String) : SeparationState

    /**
     * Android stopped the app while it separated [name] (most often for memory): found on the next
     * start. [uri]: the song, still readable, to start again; null when it cannot be.
     */
    data class Interrupted(val name: String, val uri: String?) : SeparationState {
        val message: String get() = tr("La séparation de « %s » a été interrompue : Android a fermé l'appli (souvent par manque de mémoire).", name)
    }

    /**
     * « Annuler » touched (lot F21, DIALOG-53): said at once, while the service still winds down to its next
     * checkpoint. [download]: the model's download was stopped, not a song's separation.
     */
    data class Cancelled(val download: Boolean) : SeparationState {
        val message: String get() = if (download) tr("Téléchargement annulé.") else tr("Séparation annulée.")
    }

    val busy get() = this is DownloadingModel || this is Decoding || this is Separating || this is Analysing
}

/** Process-wide state shared by [SeparationService] (writer) and the UI (reader). */
object SeparationJob {
    private val _state = MutableStateFlow<SeparationState>(SeparationState.Idle)
    val state: StateFlow<SeparationState> = _state.asStateFlow()

    /** True from « Annuler » until the stopped job writes its end: its late progress is not shown again. */
    @Volatile private var stopping = false

    // The service writes on its own thread and « Annuler » on the main one: [set] and [cancelled] read then write
    // [stopping] and the state, so they take the same lock (never the audio thread).
    private val lock = Any()

    internal fun set(state: SeparationState) = synchronized(lock) {
        if (stopping) {
            if (state.busy) return@synchronized
            stopping = false
            // The stopped job's own end (Idle) keeps « annulé » on screen; a real end (done, failed) replaces it.
            if (state is SeparationState.Idle) return@synchronized
        }
        _state.value = state
    }

    /**
     * « Annuler » (lot F21, DIALOG-53): the screen says « annulé » at once, without waiting for the model's next
     * checkpoint. Called after the service was asked to stop.
     */
    fun cancelled() = synchronized(lock) {
        val now = _state.value
        if (!now.busy) return@synchronized
        stopping = true
        _state.value = SeparationState.Cancelled(download = now is SeparationState.DownloadingModel)
    }

    /** Clears a finished or failed result once the screen has shown it. */
    fun dismiss() {
        _state.compareAndSet(_state.value.takeIf { !it.busy } ?: return, SeparationState.Idle)
    }

    // --- A separation the app did not live to finish (audit 02 G2) -----------------------------

    /** Written while a song is separated, deleted when the job ends in any way. */
    internal fun marker(context: Context) = File(File(context.filesDir, "separation"), "running.json")

    internal fun markRunning(context: Context, name: String, uri: String?) {
        runCatching {
            val file = marker(context)
            file.parentFile?.mkdirs()
            file.writeText(JSONObject().put("name", name).put("uri", uri ?: "").put("at", System.currentTimeMillis()).toString())
        }
    }

    internal fun clearRunning(context: Context) {
        marker(context).delete()
    }

    /**
     * On start (the Remix page's model): a marker left while nothing runs means Android stopped the
     * app mid-separation; the screen then says so (and offers to start again) instead of nothing.
     */
    fun recover(context: Context) {
        if (_state.value.busy) return
        val file = marker(context)
        if (!file.isFile) return
        val json = runCatching { JSONObject(file.readText()) }.getOrNull()
        file.delete()
        val name = json?.optString("name").orEmpty().ifBlank { tr("Morceau") }
        val uri = json?.optString("uri").orEmpty().ifBlank { null }
        _state.value = SeparationState.Interrupted(name, uri)
    }

    // --- « Touche pour l'ouvrir » (audit 02 M5) --------------------------------------------------

    private val _openRemix = MutableStateFlow(false)
    /** The separation's notification was touched: the app shows the Remix page. */
    val openRemix: StateFlow<Boolean> = _openRemix.asStateFlow()

    fun requestOpen() {
        _openRemix.value = true
    }

    fun openHandled() {
        _openRemix.value = false
    }
}
