package com.pocketstudio.app.rhythm

import com.pocketstudio.model.Remix
import com.pocketstudio.model.cutStem
import com.pocketstudio.model.fadeStemPiece
import com.pocketstudio.model.moveStemPiece
import com.pocketstudio.model.pieceAt
import com.pocketstudio.model.piecesOf
import com.pocketstudio.model.remixSecondsPerStep
import com.pocketstudio.model.remixTimeAtStep
import com.pocketstudio.model.removeStemPiece
import com.pocketstudio.model.resetStem

// Pieces of a stem. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** Stem [stem] cut on song step [step]. */
internal fun RhythmViewModel.cutStemAtBody(stem: Int, step: Int) {
    val p = project.value
    editRemix(null) { it.cutStem(stem, p.remixTimeAtStep(step), remixSecondsNow(p)) }
}

/** The piece of stem [stem] under song step [step] moved by [bars] bars (later when positive). */
internal fun RhythmViewModel.moveStemPieceAtBody(stem: Int, step: Int, bars: Int) {
    val p = project.value
    editRemix(null) { it.moveStemPiece(stem, p.remixTimeAtStep(step) + 1e-6, bars * p.stepsPerBar * p.remixSecondsPerStep(), remixSecondsNow(p)) }
}

/** A fade of a bar in ([atStart]) or out on the piece of stem [stem] under song step [step]; again: none. */
internal fun RhythmViewModel.toggleStemFadeAtBody(stem: Int, step: Int, atStart: Boolean) {
    val p = project.value
    val t = p.remixTimeAtStep(step) + 1e-6
    val seconds = remixSecondsNow(p)
    val piece = p.remix.piecesOf(stem, seconds).getOrNull(p.remix.pieceAt(stem, t, seconds)) ?: return
    val bar = p.stepsPerBar * p.remixSecondsPerStep()
    editRemix(null) {
        if (atStart) it.fadeStemPiece(stem, t, fadeIn = if (piece.fadeIn > 0) 0.0 else bar, seconds = seconds)
        else it.fadeStemPiece(stem, t, fadeOut = if (piece.fadeOut > 0) 0.0 else bar, seconds = seconds)
    }
}

/** The piece of stem [stem] under song step [step] taken away. */
internal fun RhythmViewModel.removeStemPieceAtBody(stem: Int, step: Int) {
    val p = project.value
    editRemix(null) { it.removeStemPiece(stem, p.remixTimeAtStep(step) + 1e-6, remixSecondsNow(p)) }
}

/** Stem [stem] as separated again. */
internal fun RhythmViewModel.resetStemBody(stem: Int) = editRemix(null) { it.resetStem(stem) }

internal fun RhythmViewModel.editRemix(key: String?, transform: (Remix) -> Remix) {
    session.edit(key) { p -> p.copy(remix = transform(p.remix)) }
    pushRemix()
}

internal fun RhythmViewModel.setRemixPadBarsBody(bars: Int) { if (bars in listOf(1, 2, 4)) _remixPadBars.value = bars }
