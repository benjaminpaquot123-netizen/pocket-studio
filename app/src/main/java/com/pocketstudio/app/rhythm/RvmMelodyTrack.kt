package com.pocketstudio.app.rhythm

import com.pocketstudio.app.report.AppLog
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.SampledPatch
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.sceneView
import com.pocketstudio.model.track
import kotlinx.coroutines.flow.first

// Melody track of the simple mode. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * Lot 2: the track a melody goes to in the Mode simple (« ● Enregistrer ma mélodie »): the one
 * named « Lead » or « Mélodie » (the assistant's lead, « + Piste › Mélodie »), the last such
 * one; null when the song has none (the track shown stays).
 */
internal fun RhythmViewModel.melodyTrackIdBody(): Int? =
    com.pocketstudio.model.SimpleMelody.trackOf(project.value) ?: project.value.instrumentTracks.lastOrNull { isMelodyName(it.name) }?.id

/**
 * Audit final (01 M3, 05 #5): the Mode simple's melody goes on « Ma mélodie », made at its first
 * take with the sound of the song's melody track (a melody sound of the style without one), and
 * selected. Never the assistant's riff, never the bass. Null when the eight tracks are taken.
 */
internal fun RhythmViewModel.simpleMelodyTrackBody(): Int? {
    val p = project.value
    // DIALOG-131: the melody track the user is on (a sound just chosen on it) gives « Ma mélodie » its sound.
    // C18-rythme-415: the first track too, once somebody chose its sound (nobody did: it is only the one a song opens with).
    val chosen = track.takeIf { id -> (id != 0 || firstTrackSoundChosen()) && p.instrumentTracks.any { it.id == id && it.name != com.pocketstudio.model.SimpleMelody.NAME && isMelodyName(it.name) } }
    com.pocketstudio.model.SimpleMelody.trackOf(p)?.let { mine ->
        if (chosen != null) {
            val next = com.pocketstudio.model.SimpleMelody.withSoundOf(p, chosen, mine)
            if (next !== p) { session.edit { next }; pushTracks(); pushMixer() }
        }
        selectTrack(mine)
        return mine
    }
    // Round 3 (n° 26): the first track (« Synthé », the style's melody at times) counts too.
    val like = chosen ?: p.instrumentTracks.lastOrNull { isMelodyName(it.name) }?.id
    val style = com.pocketstudio.app.library.styleOfProject(p.name)?.let(com.pocketstudio.model.StarterWizard::style)
    val next = com.pocketstudio.model.SimpleMelody.add(p, like, style) ?: run {
        // V2-056: no room for one more, but the melody shown is empty in every part: the take goes there, nothing is covered.
        if (chosen != null && p.allScenes.indices.all { s -> p.sceneView(s).track(chosen).notes.notes.isEmpty() }) {
            selectTrack(chosen)
            return chosen
        }
        _notice.value = tr("Huit pistes d'instruments au maximum : supprime-en une pour en ajouter une autre.")
        return null
    }
    val id = next.tracks.first { t -> p.tracks.none { it.id == t.id } }.id
    session.edit { next }
    pushTracks()
    pushMixer()
    selectTrack(id)
    AppLog.add("Piste ajoutée : ${com.pocketstudio.model.SimpleMelody.NAME}")
    return id
}

/** The Mode simple's « ● Enregistrer ma mélodie »: a take of the keys on « Ma mélodie » (or the take recording ends). */
internal fun RhythmViewModel.recordMelodyTakeBody() {
    if (_recording.value) {
        recordTake(com.pocketstudio.app.record.TakeSource.KEYS)
        return
    }
    if (_audioRecording.value != null || performanceTaking) return
    simpleMelodyTrack() ?: return
    recordTake(com.pocketstudio.app.record.TakeSource.KEYS, melody = true)
}

/** The sound chosen last on the first track, by view model and by value: undone, or another song opened, it is no longer the one played. */
private val firstTrackChoice = java.util.WeakHashMap<RhythmViewModel, InstrumentTrack>()

/** Which sound [t] plays, without its name, notes and layers, nor how a sample or the 808 is set. */
private fun soundOnly(t: InstrumentTrack) = InstrumentTrack(id = t.id, name = "", engine = t.engine, synth = t.synth, plaits = t.plaits,
    instrument = t.instrument, sampled = SampledPatch(file = t.sampled.file), multi = t.multi)

/** The sound track [id] plays now was chosen by the user (never on a frozen track: the choice was refused). */
internal fun RhythmViewModel.soundChosenOn(id: Int) {
    if (id == 0 && !com.pocketstudio.model.Freeze.isFrozen(project.value, 0)) firstTrackChoice[this] = soundOnly(project.value.track(0))
}

/** The first track plays a sound its user chose, or tuned by hand. */
private fun RhythmViewModel.firstTrackSoundChosen(): Boolean {
    val t = project.value.track(0)
    if (firstTrackChoice[this] == soundOnly(t)) return true
    if (t.instrument != null) return false
    return when (t.engine) {
        InstrumentTrack.ENGINE_SYNTH -> tunedSynth[0]?.contains(t.synth) == true
        InstrumentTrack.ENGINE_PLAITS -> tunedPlaits[0]?.contains(t.plaits) == true
        else -> false
    }
}
