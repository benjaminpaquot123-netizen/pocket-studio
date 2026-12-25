package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.launch

// Background job of the audio tracks. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * Busy line and errors like the pad sounds (same "sampleTask" card). [always]: runs even while
 * another sound is being prepared (a take must never be dropped).
 */
internal fun RhythmViewModel.audioJob(busy: String, always: Boolean = false, work: suspend () -> Unit): kotlinx.coroutines.Job? {
    if (!always && _sampleTask.value is SampleTask.Busy) return null
    _sampleTask.value = SampleTask.Busy(busy)
    return viewModelScope.launch {
        try {
            work()
            _sampleTask.value = SampleTask.Idle
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: OutOfMemoryError) {
            _sampleTask.value = SampleTask.Failed(tr("Pas assez de mémoire pour ce son : essaie plus court."))
        } catch (e: Exception) {
            AppLog.add("Piste audio : échec (${e.message})")
            _sampleTask.value = SampleTask.Failed(failedWords(e))
        }
    }
}
