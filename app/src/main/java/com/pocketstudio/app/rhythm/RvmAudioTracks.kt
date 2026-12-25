package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.Project
import com.pocketstudio.model.addAudioTrack
import com.pocketstudio.model.audioPlays
import com.pocketstudio.model.currentSceneContent
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.removeAudioTrack
import com.pocketstudio.model.sceneSteps
import com.pocketstudio.model.subAsLayer
import com.pocketstudio.model.track
import com.pocketstudio.model.withAudioTrack
import kotlinx.coroutines.launch

// Audio tracks: list, settings and push. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** The bass music sub folded into its bass as its « Sub » layer (SubLayers): one undo step. False when it stays apart. */
internal fun RhythmViewModel.foldSubIntoBassBody(sub: Int): Boolean {
    val bass = com.pocketstudio.model.SubLayers.bassOf(project.value, sub) ?: return false
    if (project.value.subAsLayer(bass, sub) == null) return false
    session.edit { p -> p.subAsLayer(bass, sub) ?: p }
    syncEngine()
    return true
}

/** Every audio track's clip and settings to the engine; free slots play nothing. */
internal fun RhythmViewModel.pushAudio(p: Project = project.value) {
    if (!NativeEngine.isAvailable) return
    val part = if (NativeEngine.isCapturing) null else playingPart()
    // A "once" clip comes back with its scene played alone; in a song part, with the next part.
    val sceneSteps = if (part != null) null else p.currentSceneContent().stepsFor(p.stepsPerBar)
    // The scene the engine plays on its own (another one while staying on this one).
    val alone = if (NativeEngine.isCapturing) p.scene else heardScene ?: p.scene
    for (id in 0 until AudioTrack.MAX) {
        // On the live grid, a track playing another scene (or stopped) keeps what it plays.
        if (!waitsFor(LiveSlots.audio(id)) || _liveGrid.value?.diverged != true) NativeEngine.setAudioOn(id, audioPlays(p, id, part, alone))
        val clip = p.audioTracks.firstOrNull { it.id == id }?.clip
        val stored = clip?.let { padSamples.native(it.file) }
        // A loop following the tempo (step 4e): its copy at the project's tempo once made.
        val pick = fitPick("a$id", clip?.takeIf { it.follows }?.let { c -> stored?.let { TempoFits.want("a$id", c.file, it.frames, c.bpm, p.tempoBpm) } })
        val native = pick.sample ?: stored
        if (clip != null && native != null) {
            NativeEngine.setAudioClipParams(
                id, clip.start, clip.engineLoopSteps(sceneSteps, p.tempoBpm), clip.gain,
                (clip.fadeIn * OfflineExport.SAMPLE_RATE).toInt(), (clip.fadeOut * OfflineExport.SAMPLE_RATE).toInt(),
                song = clip.song, offsetFrames = clip.offsetFrames(OfflineExport.SAMPLE_RATE),
            )
        }
        NativeEngine.setAudioClip(id, native, refit = pick.refit)
    }
    fitLoops(p)
}

/** The retaken track sounds again (the take ended or was left). */
internal fun RhythmViewModel.endTakeMute() {
    if (takeMuted == null) return
    takeMuted = null
    pushAudio()  // the part playing keeps its own mutes
}

internal fun RhythmViewModel.addAudioTrackBody() {
    val next = project.value.addAudioTrack() ?: run {
        _notice.value = tr("Huit pistes audio au maximum : supprime-en une pour en ajouter une autre.")
        return
    }
    session.edit { next }
    pushMixer()
}

internal fun RhythmViewModel.removeAudioTrackBody(id: Int) {
    if (_audioRecording.value?.track == id) {
        // C18-morceau-18: the take running is kept first (thrown away only when asked), so that Annuler brings it back too.
        stopAudioRecording()
        val written = takeJob
        viewModelScope.launch {
            written?.join()
            removeAudioTrack(id)
        }
        return
    }
    val name = project.value.audioTracks.firstOrNull { it.id == id }?.name
    session.edit { it.removeAudioTrack(id) }
    trackLives.removed(TrackLives.audio(id))
    pushAudio()
    pushMixer()
    pushAutomation()
    name?.let { saidDone(tr("Piste « %s » supprimée.", com.pocketstudio.model.DefaultNames.shown(it))) }
}

internal fun RhythmViewModel.renameAudioTrackBody(id: Int, name: String) {
    if (name.isBlank()) return
    editAudio(id) { it.copy(name = name.trim()) }
}

// Remix audit 1215, X7: a colour picked by hand wins over the workshop piece's one its clip kept.
internal fun RhythmViewModel.setAudioTrackColorBody(id: Int, color: Int) = editAudio(id) { it.copy(color = color, clip = it.clip?.copy(color = 0)) }

internal fun RhythmViewModel.editAudio(id: Int, key: String? = null, transform: (AudioTrack) -> AudioTrack) {
    val t = project.value.audioTracks.firstOrNull { it.id == id } ?: return
    session.edit(key) { it.withAudioTrack(transform(t)) }
    pushAudio()
}

internal fun RhythmViewModel.setAudioLoopBarsBody(id: Int, bars: Int) = editClip(id) { it.copy(loopSteps = bars * project.value.stepsPerBar, once = false) }

/** Plays once in each part of its scene (true) or loops (false). */
internal fun RhythmViewModel.setAudioOnceBody(id: Int, once: Boolean) = editClip(id) { it.copy(once = once) }

internal fun RhythmViewModel.setAudioGainBody(id: Int, gain: Float) = editClip(id, "audio-gain-$id") { it.copy(gain = gain) }

internal fun RhythmViewModel.setAudioFadeInBody(id: Int, seconds: Float) = editClip(id, "audio-in-$id") { it.copy(fadeIn = seconds) }

internal fun RhythmViewModel.setAudioFadeOutBody(id: Int, seconds: Float) = editClip(id, "audio-out-$id") { it.copy(fadeOut = seconds) }
