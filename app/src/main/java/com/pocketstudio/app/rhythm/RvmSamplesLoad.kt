package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.audio.finishOrRelease
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.sampleFiles
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Samples read again and thrown away. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** The sounds the project no longer uses leave memory, never those an export under way still plays (C18-rythme-220). */
internal fun RhythmViewModel.pruneSounds() = padSamples.prune(project.value.sampleFiles + exportHold?.project?.sampleFiles.orEmpty())

/** An export or a video is over: what only it still played leaves memory. */
internal fun RhythmViewModel.afterRender() {
    exportHold = null
    pruneSounds()
    // An instrument chosen meanwhile, refused for want of room, has it now.
    releaseUnusedMulti()
    loadMultiBanks()
}

/** After Annuler / Rétablir: sounds freed by [PadSamples.prune] come back from their files. */
internal fun RhythmViewModel.reloadMissingSamples() {
    val missing = padSamples.missing(project.value.sampleFiles)
    if (missing.isEmpty()) return
    viewModelScope.launch {
        // Audit 17: the screen gone meanwhile (another project opened), what was read is freed
        // and nothing of this project reaches the engine (the cancellation is not swallowed).
        val prepared = try {
            finishOrRelease(Dispatchers.IO, { list: List<PadSamples.Prepared> -> list.forEach { it.native.close() } }) { padSamples.reload(missing) }
                ?: emptyList()
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            emptyList()
        }
        // Meanwhile the project may have moved on (« Prise précédente » touched twice): a sound
        // it no longer uses, or one another reload already brought back, is freed at once.
        val used = project.value.sampleFiles
        prepared.forEach { if (it.file in used && padSamples.native(it.file) == null) padSamples.register(it) else it.native.close() }
        pushPads()
        pushLive()
        pushAudio()
        pushEverySampled()
    }
}

/** [read] on the IO threads; null when it fails, but a cancellation goes on (never taken for a failure). */
internal suspend fun <T> RhythmViewModel.readOrNull(read: () -> T): T? = try {
    withContext(Dispatchers.IO) { read() }
} catch (e: kotlinx.coroutines.CancellationException) {
    throw e
} catch (e: Exception) {
    null
}

/** An audio file from the phone onto audio track [id]. */
/** The longest an audio track loops: 64 bars of the time signature (at most [AudioClip.MAX_LOOP] steps). */
internal fun RhythmViewModel.maxLoopSteps(): Int =
    minOf(com.pocketstudio.model.AudioClip.MAX_LOOP, com.pocketstudio.model.AudioClip.MAX_LOOP / 16 * project.value.stepsPerBar)
