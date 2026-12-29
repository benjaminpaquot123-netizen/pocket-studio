package com.pocketstudio.app.rhythm

import com.pocketstudio.app.rhythm.RhythmViewModel.Renamed

// Project name and what follows a rename. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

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
}

/**
 * T12-81 (« Exporter n'allume pas “Annuler” »): « Partager » renames the project ([renameProject]) then shares it
 * under that name at once: that rename is part of the sharing, no undo step. One made by hand before stays a step.
 */
internal fun RhythmViewModel.shareTakesRename(title: String?) {
    val r = renamed ?: return
    renamed = null
    // Well within the burst an edit back to its start erases its step in ([com.pocketstudio.model.History]).
    if (title != r.name || project.value.name != r.name || session.undoTop !== r.step || System.currentTimeMillis() - r.at !in 0..300) return
    session.edit(r.key) { it.copy(name = r.old) }
    session.editEverywhere { if (it.name == r.old) it.copy(name = r.name) else it }
}
