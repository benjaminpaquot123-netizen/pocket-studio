package com.pocketstudio.app.rhythm

import android.app.Application
import android.net.Uri
import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.audio.AudioDecoder
import com.pocketstudio.app.audio.MicRecorder
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.UserMessage
import com.pocketstudio.model.HeardNote
import com.pocketstudio.model.Transcription
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.track
import com.pocketstudio.separation.BasicPitch
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Notes found in a recording. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** The bundled model, copied out of the APK once and checked before every use. */
internal fun RhythmViewModel.pitchModel(): File {
    val app = getApplication<Application>()
    val file = File(app.filesDir, "basic-pitch.onnx")
    fun ok() = file.exists() && sha256(file) == BasicPitch.MODEL_SHA256
    if (!ok()) {
        // Copied beside it, then renamed: a copy cut short never passes for the model.
        val tmp = File(file.path + ".tmp")
        app.assets.open(BasicPitch.MODEL_ASSET).use { input -> tmp.outputStream().use { input.copyTo(it) } }
        if (!tmp.renameTo(file)) tmp.delete()
        check(ok()) { "modèle de notes abîmé" }
    }
    return file
}

internal fun RhythmViewModel.sha256(file: File): String {
    val digest = java.security.MessageDigest.getInstance("SHA-256")
    file.inputStream().use { input ->
        val buf = ByteArray(64 * 1024)
        while (true) {
            val n = input.read(buf)
            if (n < 0) break
            digest.update(buf, 0, n)
        }
    }
    return digest.digest().joinToString("") { "%02x".format(it) }
}

/** An audio file (a hummed tune, a melody played on a guitar…) to piano-roll notes. */
internal fun RhythmViewModel.transcribeFileBody(uri: Uri) {
    // C18-rythme-49: said before the listening, never after it.
    if (refusedFrozen(track, tr("Piste gelée : « Dégeler » pour modifier ses notes."))) return
    transcribeJob(tr("Lecture du fichier…")) {
        try {
            AudioDecoder.decode(getApplication(), uri)
        } catch (e: AudioDecoder.TooLongException) {
            throw UserMessage(tr("Ce fichier est trop long : choisis un passage plus court."))
        }
    }
}

/** Sing, whistle or play near the phone; [stopNoteRecording] ends it (30 s at most). */
internal fun RhythmViewModel.recordNotesBody() {
    if (transcribing?.isActive == true || refusedFrozen(track, tr("Piste gelée : « Dégeler » pour modifier ses notes."))) return
    val rec = MicRecorder().also { noteRecorder = it }
    _transcription.value = SampleTask.Recording(0f, 0f)
    transcribeJob(null) {
        val pcm = rec.record { sec -> _transcription.value = SampleTask.Recording(sec, rec.level) }
        noteRecorder = null
        if (pcm.frames < 4800 || PadSamples.isSilent(pcm)) throw UserMessage(tr("Rien n'a été entendu : rapproche-toi du micro et réessaie."))
        pcm
    }
}

internal fun RhythmViewModel.stopNoteRecordingBody() {
    noteRecorder?.stop()
}

internal fun RhythmViewModel.dismissTranscriptionBody() {
    if (_transcription.value is SampleTask.Failed) _transcription.value = SampleTask.Idle
}

internal fun RhythmViewModel.transcribeJob(busy: String?, read: suspend () -> Pcm) {
    if (transcribing?.isActive == true && busy != null) return  // one at a time
    if (busy != null) _transcription.value = SampleTask.Busy(busy)
    // C18-remix-100: the notes come on the track they were asked for on, whichever one is looked at then.
    val id = track
    val key = TrackLives.instrument(id)
    val life = trackLives.of(key)
    transcribing = viewModelScope.launch {
        try {
            var fileCut = false
            val heard = withContext(Dispatchers.Default) {
                val pcm = read()
                fileCut = isFileCut(pcm)
                _transcription.value = SampleTask.Busy(tr("Écoute des notes…"))
                val mono = FloatArray(pcm.frames) { f ->
                    var v = 0f
                    for (c in 0 until pcm.channels) v += pcm.data[f * pcm.channels + c]
                    v / pcm.channels
                }
                BasicPitch.transcribe(pitchModel(), mono, pcm.sampleRate).map { HeardNote(it.start, it.end, it.pitch, it.amplitude) }
            }
            if (heard.isEmpty()) throw UserMessage(tr("Aucune note reconnue : essaie une mélodie plus nette, une note à la fois."))
            AppLog.add("Audio vers notes : ${heard.size} notes")
            if (!stillThere(key, life)) throw UserMessage(tr("La piste a été supprimée entre-temps : rien n'a changé."))
            // Frozen while its notes were listened to: said, nothing changes.
            if (!refusedFrozen(id, tr("Piste gelée : « Dégeler » pour modifier ses notes."))) {
                val before = project.value
                val bar = before.stepsPerBar
                editTrackNotes(null, id) { Transcription.toClip(heard, before.tempoBpm, base = it, barSteps = bar) }
                // AIL-15: what found no place is said, never dropped in silence.
                val full = Transcription.fullAtBar(heard, project.value.track(id).notes, before.tempoBpm, bar)
                    ?.let { tr("La boucle est pleine à la mesure %d : la suite n'est pas écrite.", it) }
                listOfNotNull(if (fileCut) fileCutWords() else null, full).takeIf { it.isNotEmpty() }?.let { _notice.value = it.joinToString(" ") }
            }
            _transcription.value = SampleTask.Idle
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            noteRecorder = null
            AppLog.add("Audio vers notes : échec (${e.message})")
            _transcription.value = SampleTask.Failed(if (e is UserMessage) e.message!! else tr("Ça n'a pas marché : %s", e.message ?: e.javaClass.simpleName))
        }
    }
}
