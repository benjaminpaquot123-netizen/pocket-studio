package com.pocketstudio.app.rhythm

import com.pocketstudio.app.report.AppLog
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.addTrackOrFirst
import com.pocketstudio.model.duplicateTrackInSong
import com.pocketstudio.model.firstTrackDeleted
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.intoFirstTrack
import com.pocketstudio.model.removeFirstTrack
import com.pocketstudio.model.removeTrack
import com.pocketstudio.model.track
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// Add, copy, remove, rename and colour a track. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** A new instrument track (with its own mixer channel), selected at once. */
internal fun RhythmViewModel.addTrackBody() {
    val p = project.value
    val next = p.addTrackOrFirst() ?: run {
        _notice.value = tr("Huit pistes d'instruments au maximum : supprime-en une pour en ajouter une autre.")
        return
    }
    val added = next.newTrackSince(p)
    // The first track deleted from « Mes pistes »: the new track takes its place (one undo step).
    val reuse = p.firstTrackDeleted
    val id = if (reuse) 0 else added
    session.edit { userTrack(next, added).let { if (reuse) it.intoFirstTrack(added) else it } }
    pushTracks()
    pushMixer()
    pushAutomation()
    selectTrack(id)
    AppLog.add("Piste ajoutée : ${project.value.track(id).name}")
    saidDone(tr("Piste « %s » ajoutée.", com.pocketstudio.model.DefaultNames.shown(project.value.track(id).name)))  // V2-334
}

internal fun RhythmViewModel.duplicateTrackBody(id: Int) {
    val p = project.value
    val next = p.duplicateTrackInSong(id) ?: run {
        _notice.value = tr("Huit pistes d'instruments au maximum : supprime-en une pour en dupliquer une autre.")
        return
    }
    if (longFxRefused(next)) return
    session.edit { next }
    pushTracks()
    pushMixer()
    pushAutomation()  // C18-rythme-97: the copy's curves are heard at once
    selectTrack(next.newTrackSince(p))
}

/** The track this project has and [before] had not: the first one (0) when it took the place of the deleted one (C18-rythme-137). */
private fun Project.newTrackSince(before: Project): Int = tracks.firstOrNull { t -> before.tracks.none { it.id == t.id } }?.id ?: 0

/** The instrument tracks on the lists, in their order: a first one deleted is only hidden. */
private fun Project.listed(): List<Int> = instrumentTracks.map { it.id }.filter { it != 0 || !firstTrackDeleted }

/** V2-192: the track listed after [id], else the one before it; the first one when it is alone. */
private fun Project.listedBeside(id: Int): Int = listed().let { ids ->
    val at = ids.indexOf(id)
    ids.getOrNull(at + 1) ?: ids.getOrNull(at - 1) ?: 0
}

/** V2-192: an undo that brought one track back since [before] shows it; of several, none is chosen. */
internal fun RhythmViewModel.chooseTrackBack(before: Project) {
    (project.value.listed() - before.listed().toSet()).singleOrNull()?.let { selectTrack(it) }
}

/** Deletes an added track (Annuler brings it back); the first track stays. */
internal fun RhythmViewModel.removeTrackBody(id: Int) {
    if (id == 0) return
    val name = project.value.track(id).name
    // C18-rythme-72: never a first track that was deleted. V2-192: the one listed next, not the first.
    if (track == id) selectTrack(project.value.listedBeside(id))
    forgetPlayedOn(id)
    session.edit { it.removeTrack(id) }
    keptLevels -= id
    trackLives.removed(TrackLives.instrument(id))
    pushTracks()
    pushAudio()  // C18-rythme-367: its frozen sound goes too
    pushMixer()
    pushAutomation()
    releaseUnusedFonts()
    freeMulti()
    AppLog.add("Piste supprimée : $name")
    saidDone(tr("Piste « %s » supprimée.", com.pocketstudio.model.DefaultNames.shown(name)))
}

/**
 * Owner (2026-11-04): « Supprimer la piste » of the first track, which stays in the project: emptied
 * (notes of every part, sound, strip) and hidden from « Mes pistes » and the track chips; Annuler
 * brings it back as it was. « Ajouter une piste » puts the next one in its place.
 */
internal fun RhythmViewModel.removeFirstTrackBody() {
    val name = project.value.track(0).name
    forgetPlayedOn(0)
    session.edit { it.removeFirstTrack() }
    keptLevels -= 0
    trackLives.removed(TrackLives.instrument(0))
    // Another track to show the synth screen with, when there is one.
    project.value.tracks.firstOrNull()?.let { if (track == 0) selectTrack(it.id) }
    pushTracks()
    pushAudio()  // C18-rythme-367: its frozen sound goes too
    pushMixer()
    pushAutomation()
    releaseUnusedFonts()
    freeMulti()
    AppLog.add("Première piste supprimée : $name")
    saidDone(tr("Piste « %s » supprimée.", com.pocketstudio.model.DefaultNames.shown(name)))
}

/** « Supprimer la piste » of any instrument track: the first one emptied and hidden ([removeFirstTrack]). */
internal fun RhythmViewModel.deleteTrackBody(id: Int) = if (id == 0) removeFirstTrack() else removeTrack(id)

/**
 * « Supprimer la piste » of the Acid 303 (Mode simple's « Mes pistes »): its line emptied in every
 * part (its sound stays), so it is no longer listed; Annuler brings it back.
 */
internal fun RhythmViewModel.removeAcidLineBody() {
    // C18-rythme-125: heard alone, its line emptied would keep everything else silent.
    if (_alone.value?.target?.parts == setOf(SongPart.ACID)) stopAlone()
    session.edit { p ->
        fun AcidPattern.silent() = copy(steps = steps.map { it.copy(gate = false) })
        p.copy(acid = p.acid.silent(), scenes = p.scenes.map { it.copy(acid = it.acid.silent()) })
    }
    pushAcid(project.value.acid)
    AppLog.add("Acid 303 vidée dans tout le morceau")
    saidDone(tr("Piste « %s » supprimée.", com.pocketstudio.model.DefaultNames.shown(com.pocketstudio.model.DefaultNames.ACID)))
}

internal fun RhythmViewModel.renameTrackBody(id: Int, name: String) {
    // C18-rythme-294: « Renommer » closed on the name as shown (« My melody ») changes nothing: the saved one stays.
    if (name.isBlank() || name.trim() == com.pocketstudio.model.DefaultNames.shown(project.value.track(id).name)) return
    editTrack(id = id) { it.copy(name = name.trim()) }
}

internal fun RhythmViewModel.setTrackColorBody(id: Int, color: Int) = editTrack(id = id) { it.copy(color = color) }
