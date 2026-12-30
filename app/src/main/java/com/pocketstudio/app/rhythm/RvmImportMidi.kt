package com.pocketstudio.app.rhythm

import android.app.Application
import android.net.Uri
import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.MAX_MIDI_BYTES
import com.pocketstudio.app.rhythm.RhythmViewModel.UserMessage
import com.pocketstudio.model.i18n.listComma
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.i18n.trCount
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Import a MIDI file. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** A MIDI file's notes into the current scene (piano roll, drum pads, tempo): one undo step. */
internal fun RhythmViewModel.importMidiBody(uri: Uri) {
    val app = getApplication<Application>()
    val onto = track  // the one shown when asked, whatever is touched while the file is read
    val key = TrackLives.instrument(onto)
    val life = trackLives.of(key)
    val wasThere = stillThere(key, life)  // the first one, deleted long ago, still takes the notes
    viewModelScope.launch {
        try {
            val content = withContext(Dispatchers.IO) {
                val bytes = app.contentResolver.openInputStream(uri)?.use { input ->
                    val out = java.io.ByteArrayOutputStream()
                    val buf = ByteArray(64 * 1024)
                    while (true) {
                        val n = input.read(buf)
                        if (n < 0) break
                        out.write(buf, 0, n)
                        if (out.size() > MAX_MIDI_BYTES) throw UserMessage(tr("Ce fichier MIDI est trop gros."))
                    }
                    out.toByteArray()
                } ?: throw UserMessage(tr("Le fichier n'a pas pu être ouvert."))
                com.pocketstudio.model.MidiFile.read(bytes)
            }
            if (content.notes.isEmpty()) throw UserMessage(tr("Aucune note dans ce fichier MIDI."))
            val drumsOnly = content.notes.all { it.channel == com.pocketstudio.model.MidiFile.DRUM_CHANNEL }
            // S-21-2: its track deleted meanwhile, or its number given to another: said, nothing lands.
            if (!drumsOnly && wasThere && !stillThere(key, life)) throw UserMessage(tr("La piste a été supprimée entre-temps : rien n'a changé."))
            // C18-rythme-46: a frozen track keeps its notes for « Dégeler »; a file of drums alone goes to the pads.
            if (!drumsOnly && refusedFrozen(onto, tr("Piste gelée : « Dégeler » pour modifier ses notes."))) return@launch
            var leftOut = com.pocketstudio.model.MidiFile.LeftOut()
            var came = 0
            var swingLeft = false
            var where = emptyList<String>()
            session.edit { p ->
                val imported = com.pocketstudio.model.MidiFile.importCounted(p, content)
                leftOut = imported.leftOut
                swingLeft = imported.swingLeft
                val read = imported.project
                // V2-123: the notes really in, and the tracks they went to (one per channel, then the drums).
                val melodies = content.notes.any { it.channel != com.pocketstudio.model.MidiFile.DRUM_CHANNEL }
                val added = read.tracks.filter { t -> p.tracks.none { it.id == t.id } }
                val hits = imported.drumHits  // S-t1804-5: two on one step are two notes of the file
                came = (if (melodies) read.synthNotes.notes.size else 0) + added.sumOf { it.notes.notes.size } + hits
                where = listOfNotNull(p.track(onto).name.takeIf { melodies }) + added.map { it.name } + listOfNotNull("Batterie".takeIf { hits > 0 })
                // The melody goes on the track shown (AIL-01): the first one keeps its notes.
                if (onto == 0 || drumsOnly) read
                else {
                    val shown = read.track(onto)
                    val notes = shown.notes.copy(steps = read.synthNotes.steps, notes = read.synthNotes.notes, hidden = emptyList())
                    read.copy(synthNotes = p.synthNotes).withTrack(shown.copy(notes = notes)).sanitized()
                }
            }
            syncEngine()
            AppLog.add("Import MIDI : ${content.notes.size} notes")
            // C18-rythme-238: what had no room is said, never dropped in silence.
            _notice.value = listOfNotNull(
                if (came > 0) tr("Fichier MIDI ajouté : %1\$s (%2\$s).", trCount(came, "1 note", "%d notes"), where.joinToString(listComma()) { com.pocketstudio.model.DefaultNames.shown(it) }) else null,
                if (leftOut.any) tr("Le fichier MIDI n'est pas entré en entier.") else null,
                leftOut.notes.takeIf { it > 0 }?.let { tr("Notes en trop : %d.", it) },
                leftOut.channels.takeIf { it > 0 }?.let { tr("Canaux sans piste libre : %d.", it) },
                leftOut.drumsWithoutPad.takeIf { it > 0 }?.let { tr("Notes de batterie sans pad : %d.", it) },
                // S-91-3: played by hand, its swing is no setting of the project.
                if (swingLeft) tr("Le swing du morceau n'a pas changé.") else null,
            ).joinToString(" ").ifEmpty { null }
            if (!listening()) _transcription.value = SampleTask.Idle
        } catch (e: Exception) {
            // C18-rythme-47: said wherever the user is; a listening under way stays shown as it is.
            val words = if (e is UserMessage) e.message!! else tr("Ce fichier MIDI n'a pas pu être lu (%s).", e.message)
            _notice.value = words
            if (!listening()) _transcription.value = SampleTask.Failed(words)
        }
    }
}

/** « Écoute des notes… »: its card belongs to the sound being heard, not to a MIDI file. */
private fun RhythmViewModel.listening(): Boolean = _transcription.value.let { it is SampleTask.Busy || it is SampleTask.Recording }
