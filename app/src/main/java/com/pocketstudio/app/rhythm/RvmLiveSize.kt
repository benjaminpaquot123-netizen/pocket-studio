package com.pocketstudio.app.rhythm

// Size of the pad grid. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

internal fun RhythmViewModel.setLiveSizeBody(size: Int) = session.edit { p -> p.copy(live = p.live.copy(size = size)) }
