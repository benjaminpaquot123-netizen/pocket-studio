package com.pocketstudio.app.rhythm

// Undo from a message. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** « Annuler » beside « Fait : … »: the intention undone (it was one step), or only the message closed when it had changed nothing. */
internal fun RhythmViewModel.undoDoneBody() {
    val nothing = _done.value != null && _done.value == doneNothing
    _done.value = null
    doneNothing = null
    if (!nothing) undo()
}

/** Says « Fait : … » for a kit put on the pads; [before]: the undo step on top before it (C18-rythme-3: the same after = nothing to undo). */
internal fun RhythmViewModel.sayDone(text: String, before: Any?) {
    doneNothing = if (session.undoTop === before) text else null
    _done.value = text
}
