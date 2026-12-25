package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.ALONE_GRACE_MS
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.MASTER
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.sceneTitle
import com.pocketstudio.model.switchScene
import kotlinx.coroutines.launch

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
    if (now != null && target.sceneIn(project.value) == project.value.scene) {
        // Another sound: the same loop goes on, heard through the new one.
        _alone.value = AloneListen(target, from, resume = now.resume)
        releaseAlone(now)
        if (NativeEngine.isAvailable) pushMixer()
        return
    }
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
    toggleTransport(songStep = aloneSongStep())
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
    releaseAlone(a)
    if (a.resume && songGoesOnAfterAlone(songUnderAlone.remove(this))) return
    // Stopping syncs the engine with the project (its mixer included); otherwise the mixer alone.
    if (_transport.value.playing && !a.resume) toggleTransport() else if (NativeEngine.isAvailable) pushMixer()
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
    if (!NativeEngine.isAvailable || NativeEngine.isCapturing) return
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
                    kotlinx.coroutines.delay(ALONE_GRACE_MS)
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
    if (t.goneFrom(p)) return stopAlone()  // C18-rythme-125: deleted, it would keep everything else silent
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
