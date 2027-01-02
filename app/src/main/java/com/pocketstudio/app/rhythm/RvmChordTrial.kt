package com.pocketstudio.app.rhythm

import com.pocketstudio.app.rhythm.RhythmViewModel.ChordTry
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Progression
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.mapInserts
import com.pocketstudio.model.track
import kotlinx.coroutines.flow.map

// Chords of the song: try, keep, leave. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * The chords tried are heard, never saved (the app killed in the background, the screen closed):
 * until « Appliquer » the disk keeps the chords of before the tries. Whatever else changed
 * meanwhile (the scene shown as the song moves on, a sound placed on a pad, a knob) is saved.
 */
internal fun RhythmViewModel.holdChordTrial(on: Boolean) {
    session.saveAs = if (!on) null else { p -> withoutTriedChords(p) }
}

/**
 * [p] with the notes the last try wrote taken back, and all the rest left as it is: what is
 * still exactly as the try wrote it gets what stood there before; a line, a clip or the 303
 * changed by hand since then is kept.
 */
internal fun RhythmViewModel.withoutTriedChords(p: Project): Project {
    val from = chordFrom ?: return p
    val tried = chordCandidate ?: return p
    if (p === tried) return from
    chordsTakenBack?.let { (of, result) -> if (of === p) return result }
    return takeChordsBack(p, tried, from).also { chordsTakenBack = p to it }
}

internal fun RhythmViewModel.takeChordsBack(p: Project, tried: Project, from: Project): Project {
    fun clip(now: NoteClip, tried: NoteClip?, from: NoteClip?): NoteClip =
        if (tried == null || now.copy(performance = tried.performance) != tried) now
        else (from ?: NoteClip()).copy(performance = now.performance)
    val triedScenes = tried.allScenes
    val fromScenes = from.allScenes
    // The crashes and fills the try wrote apart for a part ([ChordTrack.withChordsOf]): their parts play the first one
    // again, and their scenes, always the last ones, go unless something was written or shown there since.
    val parted = tried.song.zip(from.song).mapNotNull { (t, f) ->
        val now = t.play[SongPart.DRUMS] ?: return@mapNotNull null
        f.play[SongPart.DRUMS]?.takeIf { now >= fromScenes.size && p.allScenes.getOrNull(now) == triedScenes.getOrNull(now) && now != p.scene }?.let { now to it }
    }.toMap()
    val gone = p.allScenes.indices.reversed().takeWhile { it in parted }.toSet()
    val scenes = p.allScenes.filterIndexed { i, _ -> i !in gone }.mapIndexed { i, now ->
        val t = triedScenes.getOrNull(i) ?: return@mapIndexed now
        val f = fromScenes.getOrNull(i) ?: return@mapIndexed now
        val sameAcid = now.acid.steps == t.acid.steps && now.acid.length == t.acid.length && now.acid.locked == t.acid.locked
        now.copy(
            chords = if (now.chords == t.chords) f.chords else now.chords,
            chordStarts = if (now.chordStarts == t.chordStarts) f.chordStarts else now.chordStarts,
            drums = now.drums.copy(
                steps = if (now.drums.steps == t.drums.steps) f.drums.steps else now.drums.steps,
                lanes = now.drums.lanes.mapIndexed lane@{ k, lane ->
                    val tl = t.drums.lanes.getOrNull(k) ?: return@lane lane
                    val fl = f.drums.lanes.getOrNull(k) ?: return@lane lane
                    if (lane.hits == tl.hits && lane.length == tl.length) lane.copy(hits = fl.hits, length = fl.length) else lane
                },
            ),
            acid = if (sameAcid) now.acid.copy(steps = f.acid.steps, length = f.acid.length, locked = f.acid.locked) else now.acid,
            synthNotes = clip(now.synthNotes, t.synthNotes, f.synthNotes),
            trackNotes = now.trackNotes.mapValues { (id, c) -> clip(c, t.trackNotes[id], f.trackNotes[id]) },
        )
    }
    val shown = scenes.getOrNull(p.scene) ?: return p
    return p.copy(
        song = if (gone.isEmpty()) p.song else p.song.map { part ->
            part.play[SongPart.DRUMS]?.takeIf { it in gone }?.let { part.copy(play = part.play + (SongPart.DRUMS to parted.getValue(it))) } ?: part
        },
        automation = if (gone.isEmpty()) p.automation else p.automation.map { it.copy(sceneValues = it.sceneValues - gone) },
        mixer = if (gone.isEmpty()) p.mixer else p.mixer.mapInserts { ins -> ins.scenes?.let { ins.copy(scenes = it - gone) } ?: ins },
        metreBefore = if (gone.isEmpty()) p.metreBefore else p.metreBefore.copy(
            lengths = p.metreBefore.lengths.filter { it.scene !in gone }, grown = p.metreBefore.grown.filter { it.scene !in gone },
        ),
        remix = if (gone.isEmpty()) p.remix else p.remix.copy(cells = p.remix.cells.filter { it.scene !in gone }),
        scenes = if (p.scenes.isEmpty() || from.scenes.isEmpty() && scenes.size == 1 && shown.label.isEmpty()) emptyList() else scenes,
        acidFollowChords = if (p.acidFollowChords == tried.acidFollowChords) from.acidFollowChords else p.acidFollowChords,
        synthFollowChords = if (p.synthFollowChords == tried.synthFollowChords) from.synthFollowChords else p.synthFollowChords,
        drums = p.drums.copy(
            steps = shown.drums.steps,
            lanes = p.drums.lanes.mapIndexed { k, lane ->
                shown.drums.lanes.getOrNull(k)?.let { lane.copy(hits = it.hits, length = it.length) } ?: lane
            },
        ),
        acid = p.acid.copy(steps = shown.acid.steps, length = shown.acid.length, locked = shown.acid.locked),
        synthNotes = shown.synthNotes,
        tracks = p.tracks.map { track ->
            val was = from.tracks.firstOrNull { it.id == track.id }
            val with = tried.tracks.firstOrNull { it.id == track.id }
            track.copy(
                notes = shown.trackNotes[track.id] ?: track.notes,
                followChords = if (was != null && with != null && track.followChords == with.followChords) was.followChords else track.followChords,
            )
        },
    )
}

/**
 * [next] becomes the project, without a step of undo. The steps made during the tries hold the
 * chords of the last one: they lose them, so ↶ and ↷ never bring back chords that were only
 * tried (the older steps are left alone). A try is not a touch on the notes: the part playing
 * does not start looping for it ([loopOnEdit]).
 */
internal fun RhythmViewModel.writeChords(next: Project) {
    loopOnEdit(project.value)  // what was really touched before keeps its effect
    val depth = session.undoDepth
    var n = 0
    chordsMoving = true
    try {
        session.editEverywhere { q ->
            val step = n++  // the current project, then the undo steps (oldest first), then the redo ones
            when {
                step == 0 -> next
                step in 1..chordDepth || step > depth && chordRedoOld -> q
                else -> withoutTriedChords(q)
            }
        }
    } finally {
        chordsMoving = false
    }
    lastEdited = project.value
}

/** The trial is over (applied or refused): nothing is held back from the disk any more. */
internal fun RhythmViewModel.endChordTrial() {
    chordBefore = null
    chordCandidate = null
    chordFrom = null
    chordsTakenBack = null
    chordPartCalled = -1
    holdChordTrial(false)
    _chordTry.value = null
}

/** The tracks the chords move: those that follow, but the frozen ones (their notes wait). */
internal fun RhythmViewModel.chordFollowers(p: Project): Set<Int> =
    com.pocketstudio.model.ChordTrack.followers(p) - com.pocketstudio.model.Freeze.frozenIds(p)

/**
 * Tries [next] (heard at once, the music started if it was stopped): a quiet edit from the
 * project without the chords of the try before ([chordBase]), so tries never pile up. What
 * changed between two tries (a sound arrived on a pad, a knob by MIDI) stays.
 */
internal fun RhythmViewModel.tryChords(next: ChordTry) {
    if (_recording.value || _audioRecording.value != null || _takeSaving.value || performanceTaking) {
        _notice.value = tr("Arrête d'abord l'enregistrement pour changer les accords.")
        return
    }
    if (chordBefore == null) {
        chordBefore = project.value
        chordDepth = session.undoDepth
        chordRedoOld = true
    }
    chordRedoOld = chordRedoOld && session.canRedo.value
    val before = withoutTriedChords(project.value)
    val heard = sceneHeard()
    val songBefore = project.value
    val base = next.follows.entries.fold(before) { q, (id, on) -> com.pocketstudio.model.ChordTrack.withFollow(q, id, on) }
    val candidate = com.pocketstudio.model.ChordTrack.withChordsOf(base, next.chords, chordFollowers(base))
    val saidAlready = _chordTry.value?.let { unmovedBy(base, it) }.orEmpty()
    _chordTry.value = next
    writeChords(candidate)
    chordFrom = before
    chordCandidate = project.value
    chordsTakenBack = null
    holdChordTrial(true)
    followPlaybackAfterHistory(heard, songBefore)
    if (NativeEngine.isAvailable && !_transport.value.playing) togglePlay()
    // S-59-3: said once, not again at each chord touched.
    val unmoved = unmovedBy(base, next)
    if (unmoved.any { it !in saidAlready }) _notice.value = tr("Ces accords ne changent pas les notes de : %s.", unmoved.joinToString { id ->
        when (id) {
            com.pocketstudio.model.ChordTrack.ACID -> tr("Ligne acide (Acid 303)")
            com.pocketstudio.model.ChordTrack.PAD_808 -> tr("Basse 808")
            else -> com.pocketstudio.model.DefaultNames.shown(project.value.track(id).name)
        }
    })
}

/** The lines try [t] leaves as they are ([com.pocketstudio.model.ChordTrack.unmoved]), but those unticked in this very try. */
private fun unmovedBy(p: Project, t: ChordTry): List<Int> =
    com.pocketstudio.model.ChordTrack.unmoved(p, t.chords).filter { t.follows[it] != false }

/** « Accords du morceau »: the whole song on [progression], heard before « Appliquer ». */
internal fun RhythmViewModel.tryProgressionBody(progression: Progression) {
    val p = chordBase
    val degrees = com.pocketstudio.model.ChordTrack.degreesOf(p, progression)
    tryChords(ChordTry(com.pocketstudio.model.ChordTrack.progressionChords(p, degrees), _chordTry.value?.follows.orEmpty(), progression))
}

/** One bar's chord of scene [scene] changed to [degree] (the other chords tried stay). */
internal fun RhythmViewModel.tryChordBody(scene: Int, bar: Int, degree: Int) {
    val p = chordBase
    val current = _chordTry.value
    val chords = current?.chords?.get(scene) ?: com.pocketstudio.model.ChordTrack.chordsOf(p, scene)
    val bars = com.pocketstudio.model.ChordTrack.bars(p, scene)
    if (bar !in 0 until bars || chords.isEmpty()) return
    val full = List(bars) { chords[it % chords.size] }.toMutableList().also { it[bar] = Math.floorMod(degree, 7) }
    val next = ChordTry(current?.chords.orEmpty() + (scene to full), current?.follows.orEmpty(), null)
    // V2-078: the part whose chord changes is the one heard. Stopped, the song starts on it; the start chosen stays.
    val from = _playFrom.value
    val place = project.value.song.indexOfFirst { it.scene == scene }
    if (!_transport.value.playing && place >= 0 && project.value.song.getOrNull(playFromNow())?.scene != scene) _playFrom.value = place
    tryChords(next)
    _playFrom.value = from
    if (_chordTry.value === next) hearPartTried(scene)
}

/** V2-078: playing another part, the music goes on to scene [scene]: its next place in the song, or its loop. */
private fun RhythmViewModel.hearPartTried(scene: Int) {
    if (!NativeEngine.isAvailable || !_transport.value.playing) return
    val ui = _sessionUi.value
    val song = project.value.song
    // The part heard: nothing to do, unless the try before called for another one that still waits for its bar.
    val called = chordPartCalled
    chordPartCalled = scene
    // (In the song, « pending » is only the part that follows: a part called for is the one queued.)
    val waiting = if (ui.songIndex >= 0) song.getOrNull(ui.queued)?.scene else ui.pending
    if (sceneHeard() == scene && (called < 0 || called == scene || waiting != called)) return
    if (ui.pending == scene || song.getOrNull(ui.queued)?.scene == scene) return
    if (songPlaying() && !_loopPart.value) {
        val places = song.indices.filter { song[it].scene == scene }
        val place = places.firstOrNull { it == ui.songIndex } ?: places.firstOrNull { it > ui.songIndex } ?: places.firstOrNull() ?: return
        // What « Jouer depuis… » says is the user's own choice.
        val from = _playFrom.value
        val chosen = playFromChosen
        val byEditing = playFromByEditing
        playSongPart(place)
        _playFrom.value = from
        playFromChosen = chosen
        playFromByEditing = byEditing
        return
    }
    partLoopRow = -1
    _sessionUi.value = SessionUi(pending = scene)
    stageScene(scene, 0)
}

/** Track [id] follows the song's chords ([on]) or keeps its notes: tried with the chords when some are, else one undo step. */
internal fun RhythmViewModel.setFollowsChordsBody(id: Int, on: Boolean) {
    val current = _chordTry.value
    if (current != null) {
        tryChords(current.copy(follows = current.follows + (id to on)))
    } else {
        session.edit { com.pocketstudio.model.ChordTrack.withFollow(it, id, on) }
    }
}

/**
 * « Annuler » in the chords' sheet: the chords go back to those of before the tries; what was
 * done meanwhile stays.
 */
internal fun RhythmViewModel.cancelChordsBody() {
    if (chordBefore == null) return
    val heard = sceneHeard()
    val songBefore = project.value
    writeChords(withoutTriedChords(project.value))
    endChordTrial()
    followPlaybackAfterHistory(heard, songBefore)
}
