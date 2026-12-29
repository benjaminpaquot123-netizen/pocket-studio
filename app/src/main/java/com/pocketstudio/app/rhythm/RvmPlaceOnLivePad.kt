package com.pocketstudio.app.rhythm

import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.LiveTempo
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.i18n.tr

// Put a sound on one live pad. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** Live pad [pad] gets the sound of drum pad [drumPad] (the same file, nothing copied). */
internal fun RhythmViewModel.liveFromDrumPadBody(pad: Int, drumPad: Int) {
    val s = project.value.drums.lanes.getOrNull(drumPad)?.sample ?: return
    val seconds = padSamples.info.value[s.file]?.seconds ?: 0.0
    session.edit { p -> p.copy(live = p.live.with(pad, LiveClip(s.file, s.name, LivePads.beatsFor(seconds, p.tempoBpm, p.beatsPerBar)).onPadOf(p.live.at(pad)))) }
    pushLive()
}

/**
 * On live pad [pad] (from the sound library), its length in beats fitted to the tempo; false
 * when busy. Step 4e: a loop with a tempo ([known], else the beat tracker's) follows the
 * project's tempo, stretched live, and the first one of a project without a tempo sets it.
 */
internal fun RhythmViewModel.placeOnLivePadBody(pad: Int, pcm: Pcm, name: String, known: Double, oneShot: Boolean): Boolean {
    if (_sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording) return false
    if (pad !in 0 until LivePads.ALL) return true
    // Fix 2, n° 3: Pad Live's pages B to D the same way (tempo, busy guard, a full phone said),
    // their hits as hits (« coup »), their pads named as Pad Live names them (« B1 »).
    val paged = pad >= LivePads.MAX
    val shown = if (paged) com.pocketstudio.app.padlive.padName(pad) else (pad + 1).toString()
    AppLog.add("Pad live $shown : « $name » de la bibliothèque")
    val busy = if (paged) tr("Pose du son sur le pad %s…", shown) else tr("Pose du son sur le pad live %d…", pad + 1)
    sampleJob(busy, live = pad, liveTempo = LiveTempo(known, oneShot, shot = paged && oneShot)) { padSamples.add(pcm, name) }
    return true
}
