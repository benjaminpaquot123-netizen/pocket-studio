package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.model.Project
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Journal of a take kept on disk until it is saved. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * The Live take in progress kept on disk (also when the app is killed): written at the next
 * opening if not finished. Only a snapshot is taken here (copies of the take's lists, a few
 * per half beat and setting): the encoding and the write are the journal writer's.
 */
internal fun RhythmViewModel.keepTakeJournal() {
    val t = performance ?: return
    if (_take.value !is com.pocketstudio.app.live.TakeUi.Recording) return
    val step = takeClock()
    if (step < 0) return
    val end = performanceEnd(step)
    val p = project.value
    val (spans, clips) = padsPlayed(p, t.start, end)
    val pads = if (spans.isEmpty()) null else com.pocketstudio.app.padlive.PerfExport.record(-1, spans, clips, t.start, end, p.tempoBpm)
    journals.write(t.journal(projectId, end, performanceAppend).copy(pads = pads))
}

/** The take [t] is over and nothing of it is written: its journal goes (after any write of it under way). */
internal fun RhythmViewModel.dropTakeJournal(t: com.pocketstudio.model.PerformanceTake?) {
    if (t == null) return
    journals.seal(t.id)
    journals.drop(projectId, t.id)
}

/**
 * Take [id] is in the song: its journal goes once the project holding it is saved (until then
 * a kill finds it at the next opening, written once: see [Project.liveTake]).
 */
internal fun RhythmViewModel.dropTakeJournalOnceSaved(id: String) {
    journals.seal(id)
    viewModelScope.launch {
        if (withContext(NonCancellable) { session.flush() }) journals.drop(projectId, id)
    }
}

/** What the app keeps every 5 s while a take records; [wait]: until it is on disk. */
internal fun RhythmViewModel.keepTakeJournalForTestBody(wait: Boolean) {
    keepTakeJournal()
    if (wait) journals.awaitIdle(5000)
}
