package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.i18n.tr
import java.io.File
import kotlinx.coroutines.launch

// Share the song. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * Tour 9 (T19, blocker): [files] made to be shared (a share export that ended, Mix's « Partager » on its file): the
 * Guide's « Prêt à partager ? » is done, so the tuto's « Partage ton morceau » ticks. [from]: where, for the report.
 */
internal fun RhythmViewModel.shareReadyBody(files: List<File>, from: String) {
    if (files.isEmpty()) {
        AppLog.add("Partage ($from) : aucun fichier à partager")
        return
    }
    guide.markDone(com.pocketstudio.model.tuto.TutoChecks.SHARED_CARD, "keep")
    AppLog.add("Partage ($from) : ${files.size} fichier(s) prêt(s), « Prêt à partager ? » fait")
}

/**
 * « Partager mon morceau »: the whole song (or the scene looped when there is none) in M4A
 * (or WAV, as « Prêt à partager ? » chose), with a short fade, then the share sheet. The
 * export card's own choices stay as they were.
 */
internal fun RhythmViewModel.shareSongBody(format: ExportFormat, title: String?) {
    shareTakesRename(title)
    val p = project.value
    // Testers (lot « tuto 5 »): « Partager » touched twice in a row makes one song, one share menu.
    if (stillEnding(share = true) || _export.value.running || exportJobLive || shareWaiting) return
    if (!NativeEngine.isAvailable) {
        _export.value = _export.value.copy(sharing = true, error = tr("Le moteur audio n'a pas démarré : ferme l'appli puis rouvre-la."))
        return
    }
    // Nothing is left to stop here: an « Annuler » touched as the last export ended does not hold this one.
    exportCancelled = false
    // A take just stopped may still be being written: the song waits for it.
    shareWaiting = true
    viewModelScope.launch {
        try { shareAfterTake(format, title) } finally { shareWaiting = false }
    }
}

/** « Annuler » touched on an export that has not ended yet: a new one asked meanwhile says so (C18-fichiers-34). */
internal fun RhythmViewModel.stillEnding(share: Boolean): Boolean {
    if (!exportCancelled || !(exportJobLive || shareWaiting)) return false
    _export.value = _export.value.copy(running = false, stage = null, sharing = share, error = tr("Un partage est déjà en cours : attends qu'il finisse."), files = emptyList())
    return true
}

internal suspend fun RhythmViewModel.shareAfterTake(format: ExportFormat, title: String? = null) {
    if (_takeSaving.value) {
        _export.value = _export.value.copy(sharing = true, running = true, progress = 0f, stage = tr("Écriture de la prise…"), error = null, files = emptyList())
        takeJob?.join()
        _export.value = _export.value.copy(running = false, stage = null)
        // « Annuler » touched while the take was written (lot 1: it always works).
        if (exportCancelled) {
            exportCancelled = false
            _export.value = _export.value.copy(sharing = _export.value.sharing && _export.value.error != null)
            return
        }
    }
    val now = project.value
    // T5-8MES (recette tel-06): the loop's length picked in Mix or in « Prêt à partager ? » is the one sent.
    val chosen = _export.value.takeIf { it.barsChosen }?.bars
    startExport(com.pocketstudio.app.export.ShareSong.settings(now.song.isNotEmpty(), sceneBars(now), exportEnd(now), format, chosen).copy(fileTitle = title), share = true)
}

/** Closes the « Partager mon morceau » window after an error. */
internal fun RhythmViewModel.dismissShareBody() {
    _export.value = _export.value.copy(sharing = false, error = null)
}
