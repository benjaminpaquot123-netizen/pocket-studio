package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.rhythm.RhythmViewModel.RemixCopy
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.Project
import com.pocketstudio.model.Remix
import com.pocketstudio.model.remixCellOf
import com.pocketstudio.model.remixEntry
import com.pocketstudio.model.remixFromStepAlone
import com.pocketstudio.model.stemClipFrames
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

// Remix sent to the engine. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

internal fun RhythmViewModel.pushRemix(p: Project = project.value) {
    if (!NativeEngine.isAvailable) return
    describedHold?.takeIf { NativeEngine.isCapturing && it.song != null && it.project.remix.setId == p.remix.setId }?.let { hold ->
        // C18-remix-146: an export plays the song as it was when it began, the phone's own is left alone.
        NativeEngine.setStems(hold.song)
        pushRemixStart(p, hold.ratio)
        pushStemMix(p)
        liveRemix.push(p)
        hold.pushCells(p)
        NativeEngine.setRemixCell(p.remixCellOf(p.scene))
        return
    }
    if (NativeEngine.isCapturing && p.remix.setId != project.value.remix.setId) {
        // C18-rythme-251: an example or a demo listened to: the open project's song stays loaded, as it was.
        NativeEngine.setStems(null)
        pushRemixStart(p, 1.0)
        pushStemMix(p)
        liveRemix.push(p)
        NativeEngine.setRemixCell(p.remixCellOf(p.scene))
        return
    }
    val loaded = stems?.takeIf { stemsId == p.remix.setId }
    // Following the project's tempo: the stretched copy once it is ready, the previous copy meanwhile.
    val ratio = p.remix.stretchFor(p.tempoBpm)
    val canFit = loaded != null && ratio in 0.5..2.0 && (p.remix.setId to ratio) !in stretchFailed
    val playRatioNow = RemixCopy.playRatio(canFit, p.remix.setId, ratio, stretchedFor)
    val fitted = stretched?.takeIf { loaded != null && stretchedFor == (p.remix.setId to ratio) }
    NativeEngine.setStems(if (playRatioNow != 1.0) stretched else loaded)
    playRatio = playRatioNow
    pushRemixStart(p)
    if (loaded != null && ratio != 1.0 && fitted == null) stretchStems(loaded, p.remix.setId!!, ratio)
    if (loaded != null && _stemOverview.value == null) readOverview(loaded)
    if (p.remix.heardStretchFor(p.tempoBpm) == 1.0 && (stretched != null || remixStretchJob?.isActive == true)) dropStretched()
    pushStemMix(p)
    val wanted = p.remix.setId
    // Taken out by « Annuler » too: a ▶ waiting for the song has nothing to wait for any more (C18-remix-180).
    if (wanted == null && project.value.remix.setId == null && playWhenStemsReady) cancelPlayWhenStemsReady()
    if (loaded == null && stems != null) {
        // Another song (or none): the engine let go of the old one, free it now, not after the next load.
        dropStretched()
        stems?.takeIf { exportHold?.keeps(it) != true }?.close()
        stems = null
        stemsId = null
        _stemOverview.value = null
    }
    if (loaded == null && wanted != null && stemsJob?.isActive != true) loadStems(wanted)
    liveRemix.push(p)
    // The passage of the brick heard (an export: the scene it renders; a song's parts stage theirs).
    if (NativeEngine.isCapturing) NativeEngine.setRemixCell(p.remixCellOf(p.scene)) else {
        liveRemixPushed()
        pushCellsOnceRead()
        learnCellBeats()
    }
}

/** The wait of each open project whose Remix cells miss a sound still being read (main thread only). */
private val cellsWaiting = java.util.WeakHashMap<RhythmViewModel, kotlinx.coroutines.Job>()

/** The sounds of the project's Remix cells that are not in memory. */
private fun RhythmViewModel.cellSoundsUnread(): Set<String> =
    project.value.remix.cells.map { it.file }.filterTo(HashSet()) { padSamples.native(it) == null }

/**
 * C18-rythme-155: a cell whose sound comes back from the disk after the song was pushed (opening, « Annuler ») goes to the
 * engine as soon as it is read; the cell showed its passage and played nothing. Each push waits anew from the sounds it
 * missed: a lost file, never read, must not hide another one that comes back.
 */
private fun RhythmViewModel.pushCellsOnceRead() {
    cellsWaiting.remove(this)?.cancel()
    var unread = cellSoundsUnread()
    if (unread.isEmpty()) return
    cellsWaiting[this] = viewModelScope.launch {
        while (unread.isNotEmpty()) {
            padSamples.info.first { cellSoundsUnread() != unread }
            unread = cellSoundsUnread()
            if (!NativeEngine.isAvailable || NativeEngine.isCapturing) continue
            liveRemix.push(project.value)
            liveRemixPushed()
            learnCellBeats()
        }
    }
}

/**
 * S-03-1: a cell kept before its beats were written, once its sound is read: as many beats a bar as it holds, in every
 * undo step too, so its ring, and a recording's length, follow what is heard (C18-live-110 taught it to the sound alone).
 * Four beats, the usual bar, stay unwritten ([com.pocketstudio.model.RemixCell.beats]).
 */
private fun RhythmViewModel.learnCellBeats() {
    fun Project.learnt() = copy(remix = remix.copy(cells = remix.cells.map { c ->
        if (c.beats > 0) c else padSamples.native(c.file)?.let { c.withBeatsOf(it.frames.toLong(), OfflineExport.SAMPLE_RATE) }?.takeIf { it.loopSteps(0) != c.loopSteps(0) } ?: c
    }))
    if (project.value.learnt() == project.value) return
    viewModelScope.launch {
        kotlinx.coroutines.yield()  // not inside the push of an edit
        session.editEverywhere { it.learnt() }
    }
}

/** The four stems' faders, mutes, solos and pieces. */
internal fun RhythmViewModel.pushStemMix(p: Project) {
    p.remix.stems.forEachIndexed { i, m ->
        NativeEngine.setStemParam(i, 0, m.volume)
        NativeEngine.setStemParam(i, 1, if (m.mute) 1f else 0f)
        NativeEngine.setStemParam(i, 2, if (m.solo) 1f else 0f)
        // Step 5b: its pieces (cut, moved, faded), in frames of the song as separated.
        NativeEngine.setStemClips(i, p.remix.stemClipFrames(i, OfflineExport.SAMPLE_RATE))
    }
}

/**
 * The song step a playback starting on song step [songStep] stands for, as the remix places its
 * song: that step in the song; a scene on its own ([NativeEngine.OUTSIDE_SONG]) where [scene]
 * first plays in the song; without a song, the song comes in right away.
 */
internal fun RhythmViewModel.remixFrom(p: Project, songStep: Int, scene: Int): Int = when {
    p.song.isEmpty() -> p.remix.atStep
    songStep >= 0 -> songStep
    else -> p.remixFromStepAlone(scene)
}

/** Where the stems start on the transport's first step: the song comes in on its step ([Remix.atStep]). */
internal fun RhythmViewModel.pushRemixStart(p: Project = project.value, ratio: Double = playRatio) {
    if (!NativeEngine.isAvailable) return
    val from = if (NativeEngine.isCapturing) remixFrom(p, captureSongStep, p.scene) else remixFromLive
    p.remixEntry(OfflineExport.SAMPLE_RATE, ratio, from).let { NativeEngine.setStemStart(it.start, it.entry) }
}

/** Starts the transport on song step [songStep], the remix's song placed for it first. */
internal fun RhythmViewModel.enginePlay(countInBars: Int, songStep: Int) {
    val p = project.value
    remixFromLive = remixFrom(p, songStep, heardScene ?: p.scene)
    pushRemixStart(p)
    NativeEngine.play(countInBars, songStep)
}
