package com.pocketstudio.app.rhythm

import android.app.Application
import android.net.Uri
import com.pocketstudio.app.audio.AudioDecoder
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.UserMessage
import com.pocketstudio.model.Hit
import com.pocketstudio.model.LiveCells
import com.pocketstudio.model.i18n.tr

// Import and record a pad sound. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** Decodes an audio file from the phone and puts it on the selected pad. */
internal fun RhythmViewModel.importSampleBody(uri: Uri) {
    // S11: a kit on its way would land over the sound.
    if (_sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording) {
        _notice.value = tr("Patiente un instant, un son est en cours de préparation.")
        return
    }
    sampleJob(tr("Lecture du fichier…")) {
        val app = getApplication<Application>()
        val name = PadSamples.nameFrom(displayName(app, uri))
        val pcm = try {
            AudioDecoder.decode(app, uri)
        } catch (e: AudioDecoder.TooLongException) {
            throw UserMessage(tr("Ce fichier est trop long : choisis un son plus court."))
        } catch (e: Exception) {
            throw UserMessage(tr("Ce fichier n'a pas pu être lu (%s).", e.message ?: tr("format inconnu")))
        }
        AppLog.add("Import « $name » : ${pcm.channels} canal(aux), ${pcm.sampleRate} Hz, ${"%.1f".format(pcm.seconds)} s")
        padSamples.add(pcm, name).also { sayFileCut(pcm) }
    }
}

/** Whether [pcm], read by [AudioDecoder.decode], is only the start of its file. */
internal fun isFileCut(pcm: Pcm): Boolean = pcm.frames >= AudioDecoder.MAX_SECONDS.toLong() * pcm.sampleRate

/** What is said then, as on an audio track. */
internal fun fileCutWords(): String = tr("Ce fichier dure plus de %d minutes : seul le début est gardé.", AudioDecoder.MAX_SECONDS / 60)

/** C18-rythme-406: a file too long for a pad or the keyboard: only its start is kept, and it is said. */
internal fun RhythmViewModel.sayFileCut(pcm: Pcm) {
    if (isFileCut(pcm)) _notice.value = fileCutWords()
}

internal fun RhythmViewModel.stopRecordingBody() {
    recorder?.stop()
    if (visible) return
    // C18-rythme-260: the app is left (AppRoot, ON_STOP): « Au micro » and an audio cell of the Live hear nothing more.
    stopNoteRecording()
    if (_cellRecording.value?.let { LiveCells.kindOf(it.key) } == LiveCells.Kind.AUDIO) endCellRecording(launch = false)
}

/** Back to the kit's own sound for the selected pad (undo brings the sample back). */
internal fun RhythmViewModel.removeSampleBody() {
    val lane = _transport.value.selectedPad
    session.edit { p -> p.copy(drums = p.drums.withSample(lane, null)) }
    pushPads()
}

/** C18-rythme-231: another pad is chosen, so the error of the one left goes; an audio track's stays until it is read. */
internal fun RhythmViewModel.leavePadError() {
    if (audioFailure?.second !== _sampleTask.value) dismissSampleErrorBody()
}

internal fun RhythmViewModel.dismissSampleErrorBody() {
    if (_sampleTask.value is SampleTask.Failed) _sampleTask.value = SampleTask.Idle
}

/** Pad [lane] back to the kit's own voice (« Son d'origine »). */
internal fun RhythmViewModel.removeSampleOfBody(lane: Int) {
    if (project.value.drums.lanes.getOrNull(lane)?.sample == null) return
    session.edit { p -> p.copy(drums = p.drums.withSample(lane, null)) }
    pushPads()
}

internal fun RhythmViewModel.clearPadBody() {
    val lane = _transport.value.selectedPad
    val gone = project.value.drums.lanes[lane].hits.size
    session.edit { p ->
        val lanes = p.drums.lanes.toMutableList()
        lanes[lane] = lanes[lane].copy(hits = emptyMap())
        // What a time signature tried left out of this pad goes too, or the old signature would bring it back (C18T-87, point 6).
        fun List<Map<Int, Hit>>.emptied() = mapIndexed { i, hits -> if (i == lane) emptyMap() else hits }
        val metre = p.drums.metreBefore?.let { it.copy(under = it.under.emptied(), over = it.over.emptied()) }
        p.copy(drums = p.drums.copy(lanes = lanes, metreBefore = metre))
    }
    pushLane(lane)
    // V2-182: how many went, with « Annuler ».
    if (gone > 0) saidDone(tr("Coups effacés : %d", gone))
}
