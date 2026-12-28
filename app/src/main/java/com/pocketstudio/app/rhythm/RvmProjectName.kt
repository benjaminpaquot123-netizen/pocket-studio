package com.pocketstudio.app.rhythm

import com.pocketstudio.app.rhythm.RhythmViewModel.Renamed
import kotlinx.coroutines.flow.MutableStateFlow

// Project name and what follows a rename. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** A name typed in « Partager » for [projectId], and what its « Renommer » switch was set to (null: untouched). */
internal class SharedName(val projectId: String, val name: String, val renameChoice: Boolean?)

/** What a share holds until it ends, so that « Annuler » leaves the song and the page as they were. */
internal class ShareKept {
    /** The project the share going on renamed, its name before and the one it gave. */
    internal class Rename(val projectId: String, val old: String, val name: String)
    var rename: Rename? = null
    /** The name typed for the share going on. */
    var typed: SharedName? = null
    /** The name a cancelled share (or a trip to the video) hands back to the page or the sheet, which takes it. */
    val back = MutableStateFlow<SharedName?>(null)
}

/** The share going on is cancelled: the song has its name of before again (no undo step), the page what was typed. */
internal fun RhythmViewModel.giveShareNameBack() {
    val r = shareKept.rename
    shareKept.rename = null
    if (r != null && r.projectId == projectId && project.value.name == r.name) {
        session.editEverywhere { if (it.name == r.name) it.copy(name = r.old) else it }
    }
    shareKept.typed?.let { shareKept.back.value = it }
    shareKept.typed = null
}

/** Renames the open project (one undo step). */
internal fun RhythmViewModel.renameProjectBody(name: String) {
    val clean = name.trim().take(com.pocketstudio.model.ProjectCatalog.MAX_NAME)
    val old = project.value.name
    if (clean.isEmpty() || clean == old) return
    val key = "rename-${++renames}"  // its own key: never merged with another rename
    session.edit(key) { it.copy(name = clean) }
    renamed = Renamed(key, old, clean, session.undoTop, System.currentTimeMillis())
}

/** T12-81: renames the open project for a video made from « Partager »: part of that sharing, no undo step. */
internal fun RhythmViewModel.renameForShareBody(name: String) {
    renameProject(name)
    shareTakesRename(name.trim().take(com.pocketstudio.model.ProjectCatalog.MAX_NAME))
    shareKept.rename = null  // the video's: no share's « Annuler » gives a name from before it back
}

/**
 * T12-81 (« Exporter n'allume pas “Annuler” »): « Partager » renames the project ([renameProject]) then shares it
 * under that name at once: that rename is part of the sharing, no undo step. One made by hand before stays a step.
 */
internal fun RhythmViewModel.shareTakesRename(title: String?) {
    // A share going on (« Partager » touched twice) keeps what it would give back.
    if (!exportJobLive && !shareWaiting) shareKept.rename = null
    val r = renamed ?: return
    renamed = null
    // Well within the burst an edit back to its start erases its step in ([com.pocketstudio.model.History]).
    if (title != r.name || project.value.name != r.name || session.undoTop !== r.step || System.currentTimeMillis() - r.at !in 0..300) return
    session.edit(r.key) { it.copy(name = r.old) }
    session.editEverywhere { if (it.name == r.old) it.copy(name = r.name) else it }
    shareKept.rename = ShareKept.Rename(projectId, r.old, r.name)
}
