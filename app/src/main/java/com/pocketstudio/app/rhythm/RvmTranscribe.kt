package com.pocketstudio.app.rhythm

import android.app.Application
import android.net.Uri
import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.audio.AudioDecoder
import com.pocketstudio.app.audio.MicRecorder
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.UserMessage
import com.pocketstudio.model.Freeze
import com.pocketstudio.model.HeardNote
import com.pocketstudio.model.LinkedNotes
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.Transcription
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.sceneView
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import com.pocketstudio.separation.BasicPitch
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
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
    // S-35-1: and in the part and the song they were asked for in.
    val scene = project.value.scene
    val bricks = project.value.allScenes
    transcribing = viewModelScope.launch {
        var listening: Deferred<List<HeardNote>>? = null
        try {
            var fileCut = false
            // The microphone stops with the screen; a sound already there is listened to until its end, even from another song.
            val taken = if (busy == null) withContext(Dispatchers.Default) { read() } else null
            listening = LISTENING.async {
                val pcm = taken ?: read()
                fileCut = isFileCut(pcm)
                _transcription.value = SampleTask.Busy(tr("Écoute des notes…"))
                val mono = FloatArray(pcm.frames) { f ->
                    var v = 0f
                    for (c in 0 until pcm.channels) v += pcm.data[f * pcm.channels + c]
                    v / pcm.channels
                }
                BasicPitch.transcribe(pitchModel(), mono, pcm.sampleRate).map { HeardNote(it.start, it.end, it.pitch, it.amplitude) }
            }
            val heard = listening.await()
            if (heard.isEmpty()) throw UserMessage(tr("Aucune note reconnue : essaie une mélodie plus nette, une note à la fois."))
            AppLog.add("Audio vers notes : ${heard.size} notes")
            if (!stillThere(key, life)) throw UserMessage(tr("La piste a été supprimée entre-temps : rien n'a changé."))
            // Frozen while its notes were listened to: said, nothing changes.
            if (!refusedFrozen(id, tr("Piste gelée : « Dégeler » pour modifier ses notes."))) {
                val before = project.value
                val bar = before.stepsPerBar
                val target = brickNow(scene, bricks, before.allScenes) ?: throw UserMessage(tr("Cette brique n'existe plus."))
                if (target == before.scene) {
                    editTrackNotes(null, id) { Transcription.toClip(heard, before.tempoBpm, base = it, barSteps = bar) }
                } else {
                    session.edit { p -> withHeardNotes(p, target, id, heard) }
                    syncEngine()
                }
                val full = loopFullWords(project.value, target, id, heard)
                listOfNotNull(if (fileCut) fileCutWords() else null, full).takeIf { it.isNotEmpty() }?.let { _notice.value = it.joinToString(" ") }
            }
            _transcription.value = SampleTask.Idle
        } catch (e: kotlinx.coroutines.CancellationException) {
            val left = listening
            if (left != null && !viewModelScope.isActive && stillThere(key, life)) LISTENING.launch { landInClosedSong(left, scene, bricks, id) }
            throw e
        } catch (e: Exception) {
            noteRecorder = null
            AppLog.add("Audio vers notes : échec (${e.message})")
            _transcription.value = SampleTask.Failed(if (e is UserMessage) e.message!! else tr("Ça n'a pas marché : %s", e.message ?: e.javaClass.simpleName))
        }
    }
}

/** Where a sound is listened to: a song left meanwhile does not stop it (S-35-1). */
private val LISTENING = CoroutineScope(SupervisorJob() + Dispatchers.Default)

/** [p] with the notes [heard] on track [id] in part [scene], shown or not. */
private fun RhythmViewModel.withHeardNotes(p: Project, scene: Int, id: Int, heard: List<HeardNote>): Project = inScene(p, scene) { q ->
    if (q.instrumentTracks.none { it.id == id }) q
    else LinkedNotes.sync(q, q.withTrack(q.track(id).let { it.copy(notes = Transcription.toClip(heard, q.tempoBpm, base = it.notes, barSteps = q.stepsPerBar)) }.sanitized()), id)
}

/** AIL-15: what found no place in the loop is said, never dropped in silence (null: it all did). */
private fun loopFullWords(p: Project, scene: Int, id: Int, heard: List<HeardNote>): String? =
    Transcription.fullAtBar(heard, p.sceneView(scene).track(id).notes, p.tempoBpm, p.stepsPerBar)
        ?.let { tr("La boucle est pleine à la mesure %d : la suite n'est pas écrite.", it) }

/** Where part [scene] of [before] is in [now]: followed when moved, itself when only edited, null once deleted (as « La basse en notes » does). */
private fun brickNow(scene: Int, before: List<Scene>, now: List<Scene>): Int? {
    val was = before.map { it.copy(name = "") }
    val there = now.map { it.copy(name = "") }
    val asked = was.getOrNull(scene) ?: return scene
    if (there.getOrNull(scene) == asked) return scene
    there.indices.firstOrNull { there[it] == asked && was.getOrNull(it) != asked }?.let { return it }
    return scene.takeIf { it in there.indices && there[it] !in was }
}

/**
 * S-35-1: another song was opened while the notes were listened to. They are written in the song they were asked in, on the
 * disk, and what there is to say is said at its next opening. That song open again: its screen would write over them, so
 * nothing is written and it is said at once.
 */
private suspend fun RhythmViewModel.landInClosedSong(listening: Deferred<List<HeardNote>>, scene: Int, bricks: List<Scene>, id: Int) {
    val app = getApplication<Application>()
    val heard = try {
        listening.await()
    } catch (e: Exception) {
        AppLog.add("Audio vers notes : échec après la fermeture (${e.javaClass.simpleName})")
        PendingNotice.put(projectId, (e as? UserMessage)?.message ?: tr("Ça n'a pas marché : %s", e.message ?: e.javaClass.simpleName))
        return
    }
    if (heard.isEmpty()) return PendingNotice.put(projectId, tr("Aucune note reconnue : essaie une mélodie plus nette, une note à la fois."))
    // Counted as a closing save: this song's next opening waits for it.
    ClosingSaves.launch {
        if (CurrentProject.get(app) == projectId) {
            withContext(Dispatchers.Main) {
                android.widget.Toast.makeText(app, tr("Les notes entendues n'ont pas été écrites : ouvre le morceau et relance l'écoute."), android.widget.Toast.LENGTH_LONG).show()
            }
            return@launch
        }
        session.flush()  // its last edits first: they are what the notes are added to
        val p = store.load(projectId) ?: return@launch
        val target = brickNow(scene, bricks, p.allScenes)
        val said = when {
            target == null -> tr("Cette brique n'existe plus.")
            p.instrumentTracks.none { it.id == id } -> tr("La piste a été supprimée entre-temps : rien n'a changé.")
            Freeze.isFrozen(p, id) -> tr("Piste gelée : « Dégeler » pour modifier ses notes.")
            else -> {
                val next = withHeardNotes(p, target, id, heard)
                store.save(projectId, next)
                AppLog.add("Audio vers notes : ${heard.size} notes dans le morceau quitté")
                loopFullWords(next, target, id, heard)
            }
        }
        PendingNotice.put(projectId, said)
    }
}
