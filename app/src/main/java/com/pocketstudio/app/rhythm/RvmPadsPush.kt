package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.audio.finishOrRelease
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.NativeSample
import com.pocketstudio.model.PendingTakes
import com.pocketstudio.model.Project
import com.pocketstudio.model.everySoundFile
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.previousTakeFiles
import com.pocketstudio.model.sampleFiles
import com.pocketstudio.model.versionSampleFiles
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

// Pads and their samples sent to the engine. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** Gives every pad its sound; tempo-fitted pads get their stretched copy as soon as it is ready. */
internal fun RhythmViewModel.pushPads(p: Project = project.value) {
    if (NativeEngine.isAvailable) p.drums.lanes.forEachIndexed { i, l -> NativeEngine.setPadPan(i, l.pan) }
    val pads = p.drums.lanes.map { it.sample }
    padSamples.pushPads(pads, p.tempoBpm)
    val missing = padSamples.missingStretches(pads, p.tempoBpm)
    if (missing.isEmpty()) return
    stretchJob?.cancel()
    stretchJob = viewModelScope.launch {
        kotlinx.coroutines.delay(250)  // tempo and slider drags settle first
        val bpm = p.tempoBpm
        for (s in missing) {
            val source = padSamples.sourceOf(s) ?: continue
            val key = padSamples.keyOf(s, bpm)
            // A copy made while the tempo moved again is freed, never lost on the way.
            val copy = finishOrRelease(Dispatchers.Default, NativeSample::close) { padSamples.computeStretch(source, s, bpm) }
            if (copy == null) AppLog.add("Calage au tempo impossible pour « ${s.name} » (son trop court)")
            padSamples.registerStretch(key, copy)
            if (!isActive) break
        }
        if (project.value.tempoBpm == bpm) padSamples.pushPads(project.value.drums.lanes.map { it.sample }, bpm)
    }
}

internal fun RhythmViewModel.loadPadSamples() {
    val files = project.value.sampleFiles
    // « Prise précédente »: kept on disk, not loaded.
    // The pads of the song versions kept aside too (« Ramener » loads them).
    val previousTakes = project.value.previousTakeFiles + project.value.versionSampleFiles
    // After a failed load the folder may still hold the user's sounds: never clean it then, nor
    // while a take is being written (its sound file would look unused).
    val cleanUp = _notice.value == null && TakeVault.app.busy.value <= 0
    val folder = store.folder(projectId)
    val openedId = projectId
    samplesLoad = viewModelScope.launch {
        // Sounds read while the project closes are freed, not lost on the way.
        val prepared = finishOrRelease(Dispatchers.IO, { list: List<PadSamples.Prepared> -> list.forEach { it.native.close() } }) {
            // Takes waiting to be put on their track keep their sound.
            // C18-fichiers-01: so do the sounds of « la version d'avant la séance », offered in the list.
            val opening = runCatching { store.loadOpening(openedId)?.everySoundFile() }.getOrNull().orEmpty()
            padSamples.loadAll(files, cleanUp, keep = previousTakes + opening + runCatching { PendingTakes.files(folder) }.getOrElse { emptySet() })
        }.orEmpty()
        prepared.forEach(padSamples::register)
        sayLostSounds(files - prepared.map { it.file }.toSet())
        pushPads()
        pushLive()
        pushAudio()
        pushEverySampled()
        // A song the assistant just made: its live pads are prepared now that its sounds are in.
        if (project.value.livePadsPending) fillLivePads()
    }
}

/** C18-fichiers-01: a copy of the version before the session that opens without some of its sounds says so; C18-rythme-435: any project does. */
internal fun RhythmViewModel.sayLostSounds(lost: Set<String>) {
    if (lost.isEmpty()) return
    if (!com.pocketstudio.model.ProjectCatalog.isBeforeSession(project.value.name)) {
        // What the opening already says stays (a copy put back counts its missing sounds itself).
        if (_notice.value == null) _notice.value = ProjectOpening.soundsGoneNotice(lost.size)
        return
    }
    _notice.value = tr("Sons introuvables sur le téléphone dans cette version d'avant : %d. Elle joue sans eux.", lost.size)
}
