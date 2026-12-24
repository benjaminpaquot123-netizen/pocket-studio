package com.pocketstudio.app.rhythm

// Undo from a message. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** « Annuler » beside « Fait : … »: the intention undone (it was one step). */
internal fun RhythmViewModel.undoDoneBody() {
    _done.value = null
    undo()
}
