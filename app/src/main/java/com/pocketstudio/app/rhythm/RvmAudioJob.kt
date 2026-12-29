package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.launch

// Background job of the audio tracks. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * Busy line and errors like the pad sounds (same "sampleTask" card). [always]: runs even while
 * another sound is being prepared (a take must never be dropped). A failure of another job, said
 * before or meanwhile, is not wiped: it stays until read or tried again (C18-rythme-310).
 */
internal fun RhythmViewModel.audioJob(busy: String, always: Boolean = false, work: suspend () -> Unit): kotlinx.coroutines.Job? {
    if (!always && _sampleTask.value is SampleTask.Busy) return null
    // The same job tried again replaces its own failure.
    val unread = (_sampleTask.value as? SampleTask.Failed)?.takeIf { audioFailure != busy to it }
    _sampleTask.value = SampleTask.Busy(busy)
    val mine = _sampleTask.value
    /** The card once done: as another job left it, or [end] over this job's own line. */
    fun settle(end: SampleTask.Failed?) {
        val now = _sampleTask.value
        val others = if (now === mine) unread else now as? SampleTask.Failed
        if (end == null) {
            if (now === mine) _sampleTask.value = unread ?: SampleTask.Idle
        } else if (others != null) {
            _sampleTask.value = others
            _notice.value = end.message
        } else {
            audioFailure = busy to end
            _sampleTask.value = end
        }
    }
    return viewModelScope.launch {
        try {
            work()
            settle(null)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: OutOfMemoryError) {
            settle(SampleTask.Failed(tr("Pas assez de mémoire pour ce son : essaie plus court.")))
        } catch (e: Exception) {
            AppLog.add("Piste audio : échec (${e.message})")
            settle(SampleTask.Failed(failedWords(e)))
        }
    }
}
