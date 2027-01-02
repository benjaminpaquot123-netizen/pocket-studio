package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.Metrics
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.EARLY_STEPS
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.MAX_AUDIO_SECONDS
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.MIC_ONSET
import com.pocketstudio.app.rhythm.RhythmViewModel.LiveHeld
import com.pocketstudio.app.rhythm.RhythmViewModel.UserMessage
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.LiveCells
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.cellHasContent
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.withAudioInCell
import com.pocketstudio.model.withClearedCell
import com.pocketstudio.model.withCopiedCell
import com.pocketstudio.model.withRecordedCell
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Live cells: record, copy, clear, place. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * « Jouer et enregistrer ici »: cell ([key], [scene]), empty, records what is played on Live ›
 * Notes (its instrument track) or on the drum pads until it is touched again ([stopCellRecording]);
 * no maximum length. Stopped: the brick's row starts, so there is a beat to play on. The times
 * are the engine's transport position (counted in frames on the audio thread, read here).
 */
internal fun RhythmViewModel.recordCellBody(key: String, scene: Int) {
    val p = project.value
    if (!com.pocketstudio.model.LiveCells.canRecord(key) || scene !in 0 until Scene.MAX || p.cellHasContent(key, scene)) return
    // C18-live-96: a sound being placed or recorded, or a voice being sung: said, never a silent touch.
    val preparing = _sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording
    if (_audioRecording.value != null || (preparing && LiveCells.kindOf(key) == LiveCells.Kind.AUDIO)) {
        _notice.value = tr("Un son est encore en train d'être posé ou enregistré : réessaie dans un instant.")
        return
    }
    if (_cellRecording.value != null) stopCellRecording()
    // A new brick (a row past the last one) has nothing to play yet: the current brick gives the beat.
    if (!_transport.value.playing) launchRow(if (scene in p.allScenes.indices) scene else p.scene)
    cellNotes.clear(); cellHits.clear(); cellHeld.clear()
    // A MIDI keyboard plays the selected track: the cell's, so its keys go into the cell too.
    key.removePrefix("inst:").toIntOrNull()?.takeIf { key.startsWith("inst:") }?.let(this::selectTrack)
    cellArmedAt = playedClock()
    val rec = com.pocketstudio.app.live.CellRecording(key, scene)
    _cellRecording.value = rec
    if (LiveCells.kindOf(key) == LiveCells.Kind.AUDIO) recordAudioCell(rec)
    AppLog.add("Live : case $key ${Scene.NAMES.getOrElse(scene) { "?" }} en enregistrement")
}

/**
 * Step 7b: « Jouer et enregistrer ici » on an audio cell: the microphone until the cell is touched
 * again, as it is (no silence cut: the take stays on the beat), its first frame placed on the
 * transport as heard (the input's share of the measured round trip taken off). Then, as notes:
 * from the bar line of the first sound, whole bars, the clip of that cell (one undo step).
 */
internal fun RhythmViewModel.recordAudioCell(rec: com.pocketstudio.app.live.CellRecording) {
    val p = project.value
    val perSecond = p.tempoBpm / 15.0  // sixteenths a second
    if (cellMicForTest != null) return  // placed when the cell is touched again (stopCellRecording)
    // S-67-1: the longest take there is, not the loop's length: what was sung stays there while nothing is sung after it.
    val mic = CellMicrophone(keepSeconds = MAX_AUDIO_SECONDS).also { cellMic = it }
    val inputMs = Metrics.roundTripMs.value?.let { (it - Metrics.streamInfo.value.outputLatencyMs.coerceAtLeast(0.0)).coerceAtLeast(0.0) } ?: 0.0
    viewModelScope.launch {
        var startStep = Double.NaN
        val heard = try {
            withContext(Dispatchers.IO) {
                mic.record { sec -> if (startStep.isNaN()) startStep = playedClock() - sec * perSecond - inputMs / 1000.0 * perSecond }
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Throwable) {
            // Out of memory included: a long take holds a lot.
            if (e !is Exception && e !is OutOfMemoryError) throw e
            AppLog.add("Live : micro de la case indisponible (${e.message})")
            if (cellMic === mic) cellMic = null
            if (_cellRecording.value === rec) _cellRecording.value = null
            _notice.value = tr("Le micro ne répond pas : réessaie.")
            return@launch
        }
        if (cellMic === mic) cellMic = null
        // The microphone went away by itself: the cell no longer says it records, what was heard is kept.
        if (_cellRecording.value === rec) _cellRecording.value = null
        if (mic.cancelled) return@launch
        val framesPerStep = heard.pcm.sampleRate / perSecond
        // C18-remix-130: sung longer than the cell holds: the bars go on from the first sound, long gone.
        val onset = if (heard.firstSound in 0L until heard.dropped) 0 else null
        placeMicTake(rec.key, rec.scene, heard.pcm, startStep + heard.dropped / framesPerStep, onset, mic.launch)
    }
}

/**
 * A microphone take of audio cell ([key], [scene]), its first frame heard at [startStep]: cut on its
 * bars, the cell's clip. [firstSound]: the frame of its first sound when known (null: looked for).
 * [launch]: the cell starts from the next launch line, if the music still plays.
 */
internal fun RhythmViewModel.placeMicTake(key: String, scene: Int, take: Pcm, startStep: Double, firstSound: Int? = null, launch: Boolean = true) {
    val q = project.value
    val onset = if (PadSamples.isSilent(take)) -1 else firstSound ?: take.data.indexOfFirst { kotlin.math.abs(it) > MIC_ONSET }
    val cut = LiveCells.micCut(key, startStep, take.frames, onset, take.sampleRate * 15.0 / q.tempoBpm, q.stepsPerBar, lastSoundOf(take))
    if (cut == null) {
        _notice.value = tr("Rien n'a été entendu : rapproche-toi du micro et réessaie.")
        return
    }
    val pcm = Pcm(LiveCells.cutMic(take.data, cut), 1, take.sampleRate)
    AppLog.add("Live : case $key enregistrée au micro (${cut.bars} mesures)")
    // C18-remix-142: a take is never dropped because another sound is being placed.
    audioJob(tr("Pose du son…"), always = true) {
        val (kept, prepared) = withContext(Dispatchers.IO) { padSamples.add(pcm, "Micro ${java.time.LocalTime.now().withNano(0)}") }  // French, shown translated (DefaultNames)
        padSamples.register(prepared)
        val clip = AudioClip(kept.file, kept.name, seconds = pcm.seconds, loopSteps = cut.bars * q.stepsPerBar, bpm = q.tempoBpm, fit = true)
        val before = project.value
        if (before.withAudioInCell(key, scene, clip) == null) throw UserMessage(tr("Les huit pistes audio sont prises : vide-en une pour poser ce son."))
        session.edit { r -> r.withAudioInCell(key, scene, clip) ?: r }
        pushMixer(); pushAudio()
        // C18-live-92: on another track when this one was taken meanwhile: that is the one heard.
        val landed = audioLandedIn(before, key, scene)
        cellChanged(landed, scene)
        sayWhereItLanded(key, landed)
        if (launch && _transport.value.playing && _audioRecording.value == null) launchPad(landed, scene)
    }
}

/** The frame of the last sound of [take], the tap that ended it left out ([TAP_SECONDS]); its last frame when that is all there is. */
private fun lastSoundOf(take: Pcm): Int {
    var i = take.frames - 1 - (take.sampleRate * TAP_SECONDS).toInt()
    while (i >= 0 && kotlin.math.abs(take.data[i * take.channels]) <= MIC_ONSET) i--
    return if (i >= 0) i else take.frames - 1
}

/** The end of a cell's take where the finger on the screen may be heard. */
private const val TAP_SECONDS = 0.25

/** V2-011: a sound that could not stay in cell ([key]) says in which column it is ([landed], see [audioLandedIn]). */
private fun RhythmViewModel.sayWhereItLanded(key: String, landed: String) {
    // audio(-1): any free track was asked for (a pads' take put in a brick), no cell was touched.
    if (landed == key || key == SongPart.audio(-1)) return
    val name = com.pocketstudio.app.live.liveColumnsOf(project.value).firstOrNull { it.key == landed }?.name ?: return
    _notice.value = tr("Cette case ne peut pas garder ce son : il est dans la colonne « %s ».", name)
}

/** The audio track that got a sound for cell ([key], [scene]) since [before] (see [withAudioInCell]: maybe not the one touched). */
internal fun RhythmViewModel.audioLandedIn(before: Project, key: String, scene: Int): String =
    project.value.audioTracks.firstOrNull { t -> t.clip?.scene == scene && before.audioTracks.firstOrNull { it.id == t.id }?.clip != t.clip }
        ?.let { com.pocketstudio.model.SongPart.audio(it.id) } ?: key

/** A drum pad played on the Live page: it sounds, and goes into the drum cell recording. */
internal fun RhythmViewModel.liveDrumHitBody(lane: Int, velocity: Float) {
    if (lane !in 0 until DrumPattern.PAD_COUNT) return
    if (NativeEngine.isAvailable) NativeEngine.triggerPad(lane, velocity)
    playedPad(lane, velocity)
    if (_cellRecording.value?.key == com.pocketstudio.model.SongPart.DRUMS) cellHits += com.pocketstudio.model.PlayedMemory.KeptHit(lane, velocity, playedClock())
}

/**
 * A pad of a MIDI controller on the Live page: while a drum cell records, it plays that drum pad
 * into the cell (true); otherwise false and it keeps its Live role (a launch, a mute, a live pad).
 */
internal fun RhythmViewModel.midiCellPadBody(lane: Int, velocity: Float): Boolean {
    if (_cellRecording.value?.key != com.pocketstudio.model.SongPart.DRUMS || lane !in 0 until DrumPattern.PAD_COUNT) return false
    liveDrumHit(lane, velocity)
    return true
}

internal fun RhythmViewModel.cellNoteEnded(id: Int, pitch: Int, held: LiveHeld, at: Double) {
    val key = if (id == LiveCells.ACID_TRACK) com.pocketstudio.model.SongPart.ACID else com.pocketstudio.model.SongPart.inst(id)
    if (_cellRecording.value?.key != key) return
    cellNotes += com.pocketstudio.model.PlayedMemory.KeptNote(id, pitch, held.velocity, held.at, (at - held.at).coerceAtLeast(com.pocketstudio.model.PlayedMemory.MIN_NOTE_STEPS))
}

/**
 * The recording cell touched again: what was played becomes its content (one undo step), from
 * the bar line of the first thing played, whole bars (the nearest: the loop stays in time), and
 * it loops from the next launch line. Live effects are not written there (choice 3B).
 */
internal fun RhythmViewModel.stopCellRecordingBody() = endCellRecording(launch = true)

/** The cell recording ended and kept; [launch] false (C18-live-15: ■ ends it with the music): nothing starts. */
internal fun RhythmViewModel.endCellRecording(launch: Boolean) {
    val rec = _cellRecording.value ?: return
    _cellRecording.value = null
    acidKeysOff()
    // An audio cell: the microphone stops, its take is placed when it has come in (recordAudioCell).
    if (LiveCells.kindOf(rec.key) == LiveCells.Kind.AUDIO) {
        cellMicForTest?.let { (take, at) -> placeMicTake(rec.key, rec.scene, take, at, launch = launch) } ?: cellMic?.let {
            it.launch = launch
            it.stop()
        }
        return
    }
    val now = playedClock()
    val id = if (rec.key == com.pocketstudio.model.SongPart.ACID) LiveCells.ACID_TRACK else rec.key.removePrefix("inst:").toIntOrNull()
    cellHeld.toList().forEach { (k, h) -> if (id != null) cellNoteEnded(id, (k and 0xFF).toInt(), h, now) }
    cellHeld.clear()
    if (id != null && id != LiveCells.ACID_TRACK) twinKeysFromMemory(id, now)
    val first = (cellNotes.map { it.start } + cellHits.map { it.at }).minOrNull()
    val p = project.value
    val bar = p.stepsPerBar.coerceAtLeast(1).toDouble()
    val origin = first?.let { kotlin.math.floor((it + com.pocketstudio.model.PlayedMemory.EARLY_STEPS) / bar) * bar }
    val notes = cellNotes.toList()
    val hits = cellHits.toList()
    cellNotes.clear(); cellHits.clear()
    if (origin == null || p.withRecordedCell(rec.key, rec.scene, notes, hits, origin, now) == null) {
        _notice.value = tr("Rien n'a été joué : la case reste vide.")
        return
    }
    session.edit { q -> q.withRecordedCell(rec.key, rec.scene, notes, hits, origin, now) ?: q }
    AppLog.add("Live : case ${rec.key} enregistrée (${com.pocketstudio.model.LiveCells.bars(origin, now, p.stepsPerBar)} mesures jouées)")
    cellChanged(rec.key, rec.scene)
    if (launch) launchPad(rec.key, rec.scene)
}

/**
 * S-80-2: two keys of a controller that give the same note: the cell counts one key a note, and lost the first
 * press; on a MIDI keyboard it kept both, the second cut by the first key let go. The memory of what is played has
 * both whole: where it knows at least as much of a note played more than once, its notes are the cell's.
 */
private fun RhythmViewModel.twinKeysFromMemory(id: Int, now: Double) {
    val known = played.notesSince(id, cellArmedAt, now).groupBy { it.pitch }
    val taken = cellNotes.groupBy { it.pitch }
    known.forEach { (pitch, notes) ->
        val own = taken[pitch] ?: return@forEach
        if (notes.size < maxOf(own.size, 2)) return@forEach
        cellNotes.removeAll { it.pitch == pitch }
        cellNotes += notes
    }
}

/** « Annuler » while a cell records: nothing written. */
internal fun RhythmViewModel.cancelCellRecordingBody() {
    _cellRecording.value = null
    acidKeysOff()
    cellMic?.let {
        it.cancelled = true
        it.stop()
    }
    cellNotes.clear(); cellHits.clear(); cellHeld.clear()
}

/** « Copier une autre case »: cell ([fromKey], [fromScene]) onto the empty ([toKey], [toScene]), one undo step; false: not the same kind. */
internal fun RhythmViewModel.copyCellBody(fromKey: String, fromScene: Int, toKey: String, toScene: Int): Boolean {
    val before = project.value
    val next = before.withCopiedCell(fromKey, fromScene, toKey, toScene)
    if (next == null) {
        // C18-rythme-283: an audio cell goes to any audio track: what is missing is a free one.
        val full = LiveCells.kindOf(fromKey) == LiveCells.Kind.AUDIO && LiveCells.kindOf(toKey) == LiveCells.Kind.AUDIO &&
            before.cellHasContent(fromKey, fromScene) && before.audioTracks.size >= AudioTrack.MAX && before.audioTracks.all { it.clip != null }
        _notice.value = if (full) tr("Les huit pistes audio sont prises : vide-en une pour poser ce son.")
        else tr("Cette case ne va pas ici : choisis une case de la même piste ou du même genre.")
        return false
    }
    session.edit { q -> q.withCopiedCell(fromKey, fromScene, toKey, toScene) ?: q }
    AppLog.add("Live : case $fromKey ${Scene.NAMES.getOrElse(fromScene) { "?" }} copiée sur $toKey ${Scene.NAMES.getOrElse(toScene) { "?" }}")
    val audio = LiveCells.kindOf(toKey) == LiveCells.Kind.AUDIO
    if (audio) { pushMixer(); pushAudio() }
    val landed = if (audio) audioLandedIn(before, toKey, toScene) else toKey
    cellChanged(landed, toScene)
    sayWhereItLanded(toKey, landed)
    return true
}

/** Owner (2026-11-04): « Vider la case » of a full cell of the Live grid (one undo step). */
internal fun RhythmViewModel.clearCellBody(key: String, scene: Int) {
    if (project.value.withClearedCell(key, scene) == null) return
    val before = session.undoTop
    // Its column's name now: an audio track left empty may lose it.
    val column = com.pocketstudio.app.live.liveColumnsOf(project.value).firstOrNull { it.key == key }?.name.orEmpty()
    session.edit { q -> q.withClearedCell(key, scene) ?: q }
    AppLog.add("Live : case $key ${Scene.NAMES.getOrElse(scene) { "?" }} vidée")
    if (LiveCells.kindOf(key) == LiveCells.Kind.AUDIO) { pushMixer(); pushAudio() }
    cellChanged(key, scene)
    // V2-005: said on the Live itself, with its « Annuler ».
    sayDone(tr("Fait : case vidée (%1\$s, brique %2\$s).", column, Scene.NAMES.getOrElse(scene) { "?" }), before)
}

/**
 * « Un son de ma bibliothèque » on cell ([key], [scene]), on an audio track in that brick (see
 * [withAudioInCell]); one undo step. False while another sound is still being placed.
 * Step 4e: a loop with a tempo ([known], else the beat tracker's) is kept as it is and follows
 * the project's tempo, stretched live; the first one of a project without a tempo sets it
 * (« Tempo calé sur … · Annuler »). A loop of unknown tempo is fitted to whole bars at the
 * project's tempo (its pitch kept) and follows it from then on; a short sound plays once a bar.
 * [bars]: its length when it is known (a take of 3, 5 or 7 bars: C18-live-95).
 */
internal fun RhythmViewModel.placeInCellBody(key: String, scene: Int, pcm: Pcm, name: String, known: Double, oneShot: Boolean, bars: Int?): Boolean {
    if (_sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording) return false
    audioJob(tr("Pose du son…")) {
        val (kept, keptPrepared) = withContext(Dispatchers.IO) { padSamples.add(pcm, name) }
        padSamples.register(keptPrepared)
        val bpm = tempoOfPlaced(kept.file, pcm.seconds, known, oneShot)
        val p = project.value
        val lead = com.pocketstudio.model.AutoTempo.leadFor(p, name, bpm)
        val tempo = lead?.bpm ?: p.tempoBpm
        val clip = if (bpm > 0.0 && com.pocketstudio.model.AutoTempo.canFit(bpm, tempo)) {
            val loop = bars ?: LiveCells.loopBars(pcm.seconds, bpm, p.beatsPerBar) ?: 1
            AudioClip(kept.file, kept.name, seconds = pcm.seconds, loopSteps = loop * p.stepsPerBar, bpm = bpm, fit = true)
        } else {
            val whole = bars ?: LiveCells.loopBars(pcm.seconds, p.tempoBpm, p.beatsPerBar)
            val fitted = if (whole != null && !oneShot && NativeEngine.isNative) {
                val frames = Math.round(whole * p.beatsPerBar * 60.0 / p.tempoBpm * pcm.sampleRate)
                withContext(Dispatchers.Default) { NativeEngine.stretchPcm(pcm.data, pcm.channels, frames, pcm.sampleRate) }
                    ?.let { Pcm(it, pcm.channels, pcm.sampleRate) }
            } else null
            val (sample, prepared) = if (fitted != null) withContext(Dispatchers.IO) { padSamples.add(fitted, name) } else kept to null
            prepared?.let(padSamples::register)
            val loops = whole != null && !oneShot
            AudioClip(sample.file, sample.name, seconds = (fitted ?: pcm).seconds, loopSteps = (if (loops) whole!! else 1) * p.stepsPerBar, bpm = p.tempoBpm, fit = loops)
        }
        // S-13-3: another sound may have landed while this one was being fitted: the project as it is now.
        val before = project.value
        if (before.withAudioInCell(key, scene, clip) == null) throw UserMessage(tr("Les huit pistes audio sont prises : vide-en une pour poser ce son."))
        session.edit { q -> (lead?.let { com.pocketstudio.model.AutoTempo.led(q, it) } ?: q).withAudioInCell(key, scene, clip) ?: q }
        AppLog.add("Live : « $name » dans la brique ${Scene.NAMES.getOrElse(scene) { "?" }} (${clip.loopSteps / p.stepsPerBar.coerceAtLeast(1)} mesures, ${"%.1f".format(clip.bpm)} BPM)")
        if (lead != null) tempoLed(lead, p.tempoBpm)
        pushMixer()
        pushAudio()
        val landed = audioLandedIn(before, key, scene)
        restageCell(landed, scene)
        sayWhereItLanded(key, landed)
        pruneSounds()
    }
    return true
}

/** C18-live-124: a cell changed while it waits for its launch line: the line brings what it holds now. */
internal fun RhythmViewModel.restageCell(key: String, scene: Int) {
    if (somethingWaits()) return  // a whole part waits: what is staged is that part, not this cell
    val slot = LiveSlots.of(key) ?: return
    if (_liveGrid.value?.slot(slot)?.pending != scene) return
    val p = project.value
    if (NativeEngine.isAvailable) {
        NativeEngine.setStaging(true)
        pushSlot(p, slot, scene)
        NativeEngine.setStaging(false)
    }
    stagedFrom[slot] = p
}

/** A cell just filled or emptied: heard at once where its track plays that brick now, or from its launch line where it waits. */
internal fun RhythmViewModel.cellChanged(key: String, scene: Int) {
    val slot = LiveSlots.of(key) ?: return
    // Its notes may move the octave every part's sample is read in, this one not heard now included (C18-rythme-355).
    project.value.instrumentTracks.firstOrNull { LiveSlots.INST + it.id == slot }?.let { followRoots(it.id) }
    restageCell(key, scene)
    if (playsNow(slot, scene)) pushSlot(project.value, slot, scene) else if (scene == project.value.scene) syncEngine()
    restageIfWaitingFor(key, scene)
}
