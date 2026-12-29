package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.LiveTempo
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

// Put a sound on one live pad. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** Live pad [pad] gets the sound of drum pad [drumPad] (the same file, nothing copied), as it is heard there: its pitch, its way, its volume (C18-live-99). */
internal fun RhythmViewModel.liveFromDrumPadBody(pad: Int, drumPad: Int) {
    val s = project.value.drums.lanes.getOrNull(drumPad)?.sample ?: return
    val seconds = padSamples.info.value[s.file]?.seconds ?: 0.0
    session.edit { p ->
        val clip = LiveClip(s.file, s.name, LivePads.beatsFor(seconds, p.tempoBpm, p.beatsPerBar)).onPadOf(p.live.at(pad))
        p.copy(live = p.live.with(pad, clip.copy(pitch = s.pitch.roundToInt(), reverse = s.reverse, gain = s.gain).sanitized()))
    }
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
    // V1-269: which pad it is on, said once it is there (it may be out of sight).
    sayingOnLivePad(pad)
    return true
}

/** V1-269: which live pad the sound being put on [pad] is on, said once it is there; page B to D as Pad Live names it. */
internal fun RhythmViewModel.sayingOnLivePad(pad: Int, before: LiveClip? = null) = onceOnLivePad(pad) {
    if (it == before) return@onceOnLivePad  // another work ended first: still the pad's old sound
    val said = DefaultNames.shownSample(it.name)
    saidDone(
        if (pad >= LivePads.MAX) tr("« %1\$s » est sur le pad %2\$s.", said, com.pocketstudio.app.padlive.padName(pad))
        else tr("« %1\$s » est sur le pad live %2\$d.", said, pad + 1),
    )
}

/** V1-269: [place] puts a sound on the first free live pad, the app's own choice: which one is said once it is there. */
internal fun RhythmViewModel.sayingFreeLivePad(place: () -> Unit) {
    val pad = if (_sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording) -1
    else project.value.live.clips.indexOfFirst { it == null }
    place()
    if (pad >= 0) sayingOnLivePad(pad)
}

/** [then] with the sound on live pad [pad], once the work just begun ([sampleJob]) has put it there; never when it failed. */
internal fun RhythmViewModel.onceOnLivePad(pad: Int, then: (LiveClip) -> Unit) {
    viewModelScope.launch {
        if (sampleTask.first { it == SampleTask.Idle || it is SampleTask.Failed } == SampleTask.Idle) project.value.live.at(pad)?.let(then)
    }
}
