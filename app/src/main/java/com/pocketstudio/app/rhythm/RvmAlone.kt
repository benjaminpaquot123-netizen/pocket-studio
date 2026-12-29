package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.ALONE_GRACE_MS
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.MASTER
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.sceneTitle
import com.pocketstudio.model.switchScene
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.ceil

// A track played alone. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * « ▶ Écouter seul » of [target]: the scene where it plays loops with only it heard (a drum
 * pad alone inside the kit, a track alone); touched again, it stops and everything is heard as
 * the project says. Another target while one plays: that one instead. The song playing stops
 * first. Only the engine changes (temporary solos): the project, its undo and its file never do.
 */
internal fun RhythmViewModel.toggleAloneBody(target: AloneTarget, from: String) {
    val now = _alone.value
    if (now != null && now.target == target) {
        stopAlone()
        return
    }
    if (target.isEmpty) return
    // C18-rythme-191: a pad nobody wrote a hit for would loop in silence.
    if (target.pads.isNotEmpty() && target.channels.isEmpty() && project.value.allScenes.none { s -> target.pads.any { s.drums.lanes.getOrNull(it)?.hits?.keys?.any { h -> h < s.drums.steps } == true } }) {
        _notice.value = tr("Ce pad n'a pas encore de coup : pose-en un dans la grille pour l'écouter seul.")
        return
    }
    // C18-rythme-124: a take laid on the song plays at its place there, not in the part's loop: from one to the other, the loop starts anew.
    val laid = target.placeInSong(project.value)
    if (now != null && laid == null && songLoops[this]?.inSong != true && target.sceneIn(project.value) == project.value.scene) {
        // Another sound: the same loop goes on, heard through the new one.
        _alone.value = AloneListen(target, from, resume = now.resume)
        releaseAlone(now)
        if (NativeEngine.isAvailable) pushMixer()
        loopInSong()
        return
    }
    startAlone(target, from, now)
}

/** [target]'s loop started from its first step, alone; [now]: what was heard alone until then. */
private fun RhythmViewModel.startAlone(target: AloneTarget, from: String, now: AloneListen?) {
    val laid = target.placeInSong(project.value)
    // Round 2, n° 19: the music playing now goes on once the sound alone ends. C18-rythme-126: another sound that does not
    // play in the part looped goes to its own part; what goes on afterwards is what played before the first one.
    val playing = _transport.value.playing
    val resume = now?.resume ?: playing
    // C18-rythme-371: the song itself, not only its part; read before the stop forgets it.
    val song = if (now != null) this in songUnderAlone else playing && songPlaying()
    if (playing) toggleTransport(goesOn = true) else now?.let(this::releaseAlone)
    val scene = target.sceneIn(project.value)
    if (song) songUnderAlone[this] = scene else songUnderAlone.remove(this)
    // The loop is the scene where the sound plays: shown, as a touch on a part would (not an edit).
    if (scene != project.value.scene) {
        val left = project.value.sceneTitle(project.value.scene)
        session.showQuietly { it.switchScene(scene) }
        if (NativeEngine.isAvailable) syncEngine()
        // T17-31: the part shown is no longer the one that was. No edit, so no « Annuler »: a plain word.
        _notice.value = tr("Ce son ne joue pas dans « %1\$s » : tu l'écoutes dans « %2\$s ».", left, project.value.sceneTitle(scene))
    }
    _alone.value = AloneListen(target, from, resume)
    applyAlone()
    heardScene = project.value.scene
    if (NativeEngine.isAvailable) applySongCurves(project.value, project.value.scene)
    playStartsForTest?.add("alone ${project.value.scene}")
    if (laid != null && NativeEngine.isAvailable) pushAudio()
    toggleTransport(songStep = laid?.first ?: aloneSongStep())
    loopInSong()
}

/** How often the return to the take's place is asked for again: well within a bar. */
private const val LOOP_CHECK_MS = 200L

/**
 * The takes laid on the song among what is heard alone: the song step of the bar they start on, and the whole bars
 * from there to their end. Null: none (everything else plays in its part's own loop).
 */
private fun AloneTarget.placeInSong(p: Project): Pair<Int, Int>? {
    val clips = p.audioTracks.filter { SongPart.audio(it.id) in parts }.mapNotNull { it.clip }.filter { it.song }
    if (clips.isEmpty()) return null
    val bar = p.stepsPerBar
    val from = clips.minOf { it.start } / bar * bar
    val end = clips.maxOf { it.start + it.steps(p.tempoBpm) + ceil(it.offsetMs.coerceAtLeast(0f) / 1000.0 * p.tempoBpm / 15.0).toInt() }
    return from to (end - from + bar - 1) / bar * bar
}

/** Whether audio track [id] is a take laid on the song that is being heard alone (never in an export). */
internal fun RhythmViewModel.songTakeAlone(p: Project, id: Int): Boolean =
    !NativeEngine.isCapturing && _alone.value?.target?.parts?.contains(SongPart.audio(id)) == true &&
        p.audioTracks.any { it.id == id && it.clip?.song == true }

/** Where the song's take heard alone plays in the song and the steps it loops (null: nothing alone, or nothing laid on the song). */
internal fun RhythmViewModel.alonePlaceInSong(): Pair<Int, Int>? = _alone.value?.target?.placeInSong(project.value)

/**
 * Another take of track [id] was chosen while it is heard alone: laid elsewhere on the song than [before], it starts at
 * once from its own place (the loop went on over the bars of the other one, silent until they were through).
 */
internal fun RhythmViewModel.aloneFollowsTake(id: Int, before: Pair<Int, Int>?) {
    val a = _alone.value ?: return
    if (SongPart.audio(id) !in a.target.parts || alonePlaceInSong() == before || songAsked()) return
    if (!NativeEngine.isAvailable || !_transport.value.playing || _recording.value || _take.value.running) return
    startAlone(a.target, a.from, a)
}

/** The song itself plays, or one of its parts waits for its bar line: the take heard alone no longer holds the place. */
private fun RhythmViewModel.songAsked(): Boolean = songPlaying() || _sessionUi.value.queued >= 0

/** What brings the song's take heard alone back to its start; [inSong]: the music was put on the song for it. */
private class SongLoop(var inSong: Boolean = false, var job: Job? = null)

/** Main thread only. */
private val songLoops = java.util.WeakHashMap<RhythmViewModel, SongLoop>()

/**
 * The song's take heard alone starts over once its bars are played: the engine takes that place in the song on the
 * next multiple of its length, once, so it is asked again and again (asked twice, it still goes back once). Read from
 * the project each time: another take chosen, moved or trimmed meanwhile loops at its own place.
 */
private fun RhythmViewModel.loopInSong() {
    songLoops.remove(this)?.job?.cancel()
    if (_alone.value?.target?.parts?.any { it.startsWith("audio:") } != true) return
    val loop = SongLoop()
    songLoops[this] = loop
    loop.job = viewModelScope.launch {
        while (isActive) {
            val a = _alone.value ?: break
            if (loop.inSong && songAsked()) {
                // A part of the song was launched: the music follows it, never pulled back to the take.
                loop.inSong = false
                NativeEngine.markSong(0, 0)
            } else if (_transport.value.playing && NativeEngine.isAvailable && !NativeEngine.isCapturing && !_take.value.running && !songAsked()) {
                a.target.placeInSong(project.value)?.let { (from, steps) ->
                    loop.inSong = true
                    NativeEngine.markSong(steps, from)
                }
            }
            delay(LOOP_CHECK_MS)
        }
    }
}

/**
 * « ■ » of the sound alone (or its screen left): the engine hears the project's own mutes and
 * solos again, and everything is as it was: the music that was playing when it began goes on,
 * the whole mix heard (audit ultra round 2, n° 19, seat B b: it stopped everything); begun
 * from silence, the loop stops. The top bar's ■ stops everything (toggleTransport).
 */
internal fun RhythmViewModel.stopAloneBody() {
    val a = _alone.value ?: return
    _alone.value = null
    aloneCheck?.cancel()
    val inSong = songLoops[this]?.inSong == true && !songAsked()
    releaseAlone(a)
    if (a.resume && songGoesOnAfterAlone(songUnderAlone.remove(this))) return
    // Stopping syncs the engine with the project (its mixer included); otherwise the mixer alone.
    // Begun from silence, the loop stops; a song asked for since is no longer that loop: it goes on.
    if (_transport.value.playing && !a.resume && !songAsked()) return toggleTransport()
    if (!NativeEngine.isAvailable) return
    // The part's loop goes on: outside the song again, as before the song's take was heard alone (take or song deleted since, or not).
    if (inSong) NativeEngine.leaveSong()
    pushMixer()
    if (inSong) {
        applySongCurves(project.value, heardScene ?: project.value.scene)
        pushAudio()
    }
}

/** Where the song was playing when « Écouter seul » began: the part (scene) the sound alone plays in (main thread only). */
private val songUnderAlone = java.util.WeakHashMap<RhythmViewModel, Int>()

/**
 * The sound alone is off: the song it interrupted plays on from the part it was in, and follows its parts again
 * (C18-rythme-371). False when there is nothing to give back: the music stopped, a part was touched meanwhile,
 * the loop was asked for, or a take runs (a restart would end it: the loop goes on, the whole mix heard).
 */
private fun RhythmViewModel.songGoesOnAfterAlone(aloneIn: Int?): Boolean {
    if (aloneIn == null || _sessionUi.value.pending != null || project.value.scene != aloneIn) return false
    if (!NativeEngine.isAvailable || !_transport.value.playing || songPlaying() || _sessionUi.value.queued >= 0) return false
    if (_recording.value || _audioRecording.value != null || _take.value.running) return false
    val from = if (partLoopRow >= 0) partLoopRow else if (listensToSong) playFromNow() else return false
    if (from !in project.value.song.indices) return false
    toggleTransport(goesOn = true)
    playSongFrom(from, countInBars = 0)
    return true
}

/**
 * The solos [a] put on strips the project does not use (a pad without a strip of its own): taken
 * off before the mixer is pushed again, which only speaks of the strips in use.
 */
internal fun RhythmViewModel.releaseAlone(a: AloneListen) {
    val looped = songLoops.remove(this)?.also { it.job?.cancel() } != null
    if (!NativeEngine.isAvailable || NativeEngine.isCapturing) return
    if (looped) NativeEngine.markSong(0, 0)
    a.target.channels.forEach { if (it < NativeEngine.MIXER_CHANNELS) NativeEngine.setChannelSolo(it, false) }
    a.target.pads.forEach { lane ->
        NativeEngine.setChannelSolo(Mixer.padChannel(lane), false)
        NativeEngine.setPadStrip(lane, metered(lane))
    }
}

/** A screen showing « Écouter seul » (a Guide card, a sheet) keeps it going until the returned release. */
internal fun RhythmViewModel.holdAloneBody(): () -> Unit {
    aloneHolds++
    aloneCheck?.cancel()
    var released = false
    return {
        if (!released) {
            released = true
            aloneHolds = (aloneHolds - 1).coerceAtLeast(0)
            if (aloneHolds == 0 && _alone.value != null) {
                aloneCheck?.cancel()
                // A moment's grace: the Guide's « Autre idée de son » folds a card and opens a sheet.
                aloneCheck = viewModelScope.launch {
                    delay(ALONE_GRACE_MS)
                    if (aloneHolds == 0) stopAlone()
                }
            }
        }
    }
}

/**
 * The engine's solos for [alone] (after every mixer push while it plays, never in an export):
 * every other strip unsoloed, the sound's strips unmuted; a pad goes through its own strip (as
 * neutral as the drums' when the project gives it none: its sound is unchanged) and is soloed
 * there, so the rest of the kit goes quiet.
 */
internal fun RhythmViewModel.applyAlone() {
    val a = _alone.value ?: return
    if (!NativeEngine.isAvailable || NativeEngine.isCapturing) return
    val t = a.target
    val p = project.value
    if (t.goneFrom(p)) {
        // C18-rythme-125: deleted, it would keep everything else silent. Stopped once this push is over: an undo sends the
        // whole project, and the song going on in the middle would get the notes of the part left.
        viewModelScope.launch(Dispatchers.Main) { if (_alone.value === a && t.goneFrom(project.value)) stopAlone() }
        return
    }
    for (ch in Mixer.TRACK_STRIPS) {
        if (ch == MASTER || ch >= NativeEngine.MIXER_CHANNELS) continue
        val heard = ch in t.channels || (ch == 0 && t.pads.isNotEmpty())
        // The drums' strip is never soloed for a pad: a soloed drums strip lets every pad through.
        NativeEngine.setChannelSolo(ch, ch in t.channels)
        if (heard) NativeEngine.setChannelMute(ch, false)
    }
    for (lane in 0 until DrumPattern.PAD_COUNT) {
        val ch = Mixer.padChannel(lane)
        if (ch >= NativeEngine.MIXER_CHANNELS) continue
        if (lane in t.pads) {
            val c = p.mixer.channels.getOrNull(ch) ?: com.pocketstudio.model.Channel()
            NativeEngine.setChannelVolume(ch, c.volume)
            NativeEngine.setChannelPan(ch, c.pan)
            pushInserts(ch, c.inserts)
            c.sends.forEachIndexed { bus, level -> NativeEngine.setSend(ch, bus, level) }
            c.macros.forEachIndexed { m, v -> NativeEngine.setMacro(ch, m, v) }
            NativeEngine.setChannelMute(ch, false)
            NativeEngine.setPadStrip(lane, true)
            NativeEngine.setChannelSolo(ch, true)
        } else {
            NativeEngine.setChannelSolo(ch, false)
        }
    }
}
