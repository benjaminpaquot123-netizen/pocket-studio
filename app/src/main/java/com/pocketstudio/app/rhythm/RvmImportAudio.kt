package com.pocketstudio.app.rhythm

import android.app.Application
import android.net.Uri
import com.pocketstudio.app.audio.AudioDecoder
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.UserMessage
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Import an audio file. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

internal fun RhythmViewModel.importAudioBody(id: Int, uri: Uri) {
    val life = trackLives.of(TrackLives.audio(id))
    audioJob(tr("Lecture du fichier…")) {
        val app = getApplication<Application>()
        val name = PadSamples.nameFrom(displayName(app, uri))
        val pcm = try {
            // 5 minutes at most (cut), in mono past 2 minutes: a whole song's voice fits.
            withContext(Dispatchers.IO) { AudioDecoder.decodeForTrack(app, uri, app.cacheDir) }
        } catch (e: Exception) {
            throw UserMessage(tr("Ce fichier n'a pas pu être lu (%s).", e.message ?: tr("format inconnu")))
        }
        if (!stillThere(TrackLives.audio(id), life)) throw UserMessage(tr("La piste a été supprimée entre-temps : rien n'a changé."))
        AppLog.add("Piste audio ${id + 1} : « $name », ${"%.1f".format(pcm.seconds)} s")
        val loopSeconds = maxLoopSteps() * 15.0 / project.value.tempoBpm
        putClip(id, pcm, name, life, inPlace = true) { clip ->
            when {
                pcm.frames >= AudioDecoder.TRACK_MAX_SECONDS.toLong() * pcm.sampleRate ->
                    _notice.value = tr("Ce fichier dure plus de %d minutes : seul le début est gardé.", AudioDecoder.TRACK_MAX_SECONDS / 60)
                // A song clip plays once from its bar, whatever its length; a scene clip loops, unless set to play once.
                !clip.song && !clip.once && pcm.seconds > loopSeconds ->
                    _notice.value = tr("À ce tempo, « %1\$s » est trop long pour une boucle (mesures au plus : %2\$d) : choisis « Tout le morceau » pour qu'il joue en entier.", name, maxLoopSteps() / project.value.stepsPerBar)
            }
        }
    }
}
