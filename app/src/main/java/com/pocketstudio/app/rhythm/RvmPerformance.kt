package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.Metrics
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.TAKE_BARS_WARNING
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.TAKE_PARTS_WARNING
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.launchGrace
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.dropVersion
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.keepingVersion
import com.pocketstudio.model.liveColumnsMask
import com.pocketstudio.model.liveLaunchSteps
import com.pocketstudio.model.nextLaunchStep
import com.pocketstudio.model.partSteps
import com.pocketstudio.model.restoreVersion
import com.pocketstudio.model.takeParts
import com.pocketstudio.model.takeUndoTarget
import com.pocketstudio.model.withPadsSetAside
import com.pocketstudio.model.writeTake
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

// Live take. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

internal fun RhythmViewModel.setTakeAppendBody(append: Boolean) {
    val p = project.value
    // Armed with a full song: « Ajouter à la suite » could write nothing; it stays « Remplacer ».
    if (append && _take.value is com.pocketstudio.app.live.TakeUi.Armed && performance != null && songFullForTake(p)) {
        _notice.value = tr("Le morceau est plein : choisis « Nouvelle version » pour enregistrer.")
        return
    }
    _takeAppend.value = append
    // Armed: the take's song position moves with the choice (the song's end, or its start).
    if (_take.value !is com.pocketstudio.app.live.TakeUi.Armed || performance == null) return
    performanceAppend = append && p.song.isNotEmpty()
    // C18-live-14: what the song already holds counts only when the take comes after it.
    performancePartsUsed = (if (performanceAppend) p.song.size else 0) + 1
    val start = performance?.start ?: return
    if (NativeEngine.isAvailable && NativeEngine.songMarkStep() < start) NativeEngine.markSong(p.liveLaunchSteps(taking = true), if (performanceAppend) p.song.sumOf { p.partSteps(it) } else 0)
}

/** No room after song [p] for a take « à la suite » (its parts all used). */
internal fun RhythmViewModel.songFullForTake(p: Project): Boolean = p.song.isNotEmpty() && p.song.size >= SongPart.MAX_PARTS

/**
 * How late after a launch line a tap still launches on it (in steps): what is heard lags what
 * is rendered by the output latency, and a finger on the « one » lands a little after it.
 * At most half the quantum (a tap late in the bar always waits for the next line).
 */
internal fun RhythmViewModel.launchGraceSteps(): Double {
    val latencyMs = Metrics.streamInfo.value.outputLatencyMs.takeIf { it > 0 } ?: 0.0
    return launchGrace(latencyMs, project.value.tempoBpm, launchSteps())
}

/** The steps a launch waits for now: « Lancer à », whole bars during a take (it writes whole-bar parts). */
internal fun RhythmViewModel.launchSteps(): Int = project.value.liveLaunchSteps(_take.value.running)

/** Transport steps since play (-1 stopped or counting in). */
internal fun RhythmViewModel.takeClock(): Int = if (NativeEngine.isAvailable) NativeEngine.transportStep() else takeClockForTest

/** Where a gesture lands in the take: what is heard lags what is rendered by the output latency. */
internal fun RhythmViewModel.takePosition(): Double {
    if (!NativeEngine.isAvailable) return takeClockForTest.toDouble()
    val latencyMs = Metrics.streamInfo.value.outputLatencyMs.takeIf { it > 0 } ?: 0.0
    return NativeEngine.transportPosition() - latencyMs / 1000.0 * project.value.tempoBpm / 15.0
}

/** ●: armed for the next launch line (stopped: the scene shown starts now); ■ Fin during the take; armed: cancelled. */
internal fun RhythmViewModel.togglePerformanceBody() {
    when (_take.value) {
        is com.pocketstudio.app.live.TakeUi.Armed -> cancelPerformance()
        is com.pocketstudio.app.live.TakeUi.Recording -> finishPerformance(performanceEndHeard(takePosition()))
        is com.pocketstudio.app.live.TakeUi.Writing -> Unit
        else -> armPerformance()
    }
}

internal fun RhythmViewModel.armPerformance() {
    if (_recording.value || _audioRecording.value != null) return
    val p = project.value
    val append = _takeAppend.value && p.song.isNotEmpty()
    val base = if (append) p.song.sumOf { p.partSteps(it) } else 0
    if (append && songFullForTake(p)) {
        _notice.value = tr("Le morceau est plein : choisis « Nouvelle version » pour enregistrer.")
        return
    }
    if (append && base / p.stepsPerBar + 1 > effectsEndBar(p)) {
        _notice.value = tr("Le morceau dépasse la mesure %d : à la suite, seuls les lancements seront enregistrés, pas les effets.", effectsEndBar(p))
    }
    performanceBefore = p
    performanceDepth = session.undoDepth
    performanceAppend = append
    performanceParts = 0
    performanceStretch = 0
    performancePartsUsed = (if (append) p.song.size else 0) + 1
    val q = p.liveLaunchSteps(taking = true)
    val start = if (!_transport.value.playing) {
        // Marked before ▶ (the transport's start keeps it): the take's song position is there from step 0.
        if (NativeEngine.isAvailable) NativeEngine.markSong(q, base)
        launchRow(p.scene)  // the scene shown starts now; the take with it
        0
    } else {
        leaveSongForLive()
        if (NativeEngine.isAvailable) {
            // REP-GEL-2: back on the song from the mark, a frozen sound would play on top of its instrument, heard since the song was left.
            p.audioTracks.filter { it.frozenFrom != null }.forEach { NativeEngine.setAudioOn(it.id, false) }
            NativeEngine.markSong(q, base)
        }
        nextLaunchStep(takeClock(), q)
    }
    performance = com.pocketstudio.model.PerformanceTake(start, liveNow(), p.liveColumnsMask, id = java.util.UUID.randomUUID().toString())
    performancePadTaps = ArrayList()
    // C18-live-03: the pads still waiting for their line too: they are heard during the take.
    performancePadsAtStart = if (livePadsSoundingForTest != null || NativeEngine.isAvailable) padsSoundingNow()
        else _liveStates.value.withIndex().filter { it.value != 0 }.map { it.index }.toSet()
    performancePadsHeld = padsHeld
    _take.value = com.pocketstudio.app.live.TakeUi.Armed(start, (start - takeClock().coerceAtLeast(0)).coerceAtLeast(0))
    AppLog.add("Live : prise armée (mesure ${start / p.stepsPerBar + 1}${if (append) ", à la suite" else ""})")
    watchPerformance()
}

/**
 * The pads struck whose sound [p] no longer holds: emptied, the pad fell silent; refilled, its loop goes on with
 * the new sound from its next pass (what the engine does): a take keeps both (C18-live-02).
 */
internal fun RhythmViewModel.followHeldPads(p: Project) {
    if (padsHeld.isEmpty() || NativeEngine.isCapturing) return
    for ((pad, h) in padsHeld) {
        val old = h.clip ?: continue
        val now = p.live.at(pad)
        val at = takePosition()
        if (now?.file == old.file) {
            // N-20-2: its length changed: what the engine plays from here on.
            if (!now.oneShot && !old.oneShot && now.beats != old.beats) com.pocketstudio.model.LivePadTake.resized(pad, h, old, now, at).forEach(::keepPadTap)
            continue
        }
        // S-20-6: cut at once, its « Fin » not heard.
        keepPadTap(com.pocketstudio.model.LivePadTake.Tap(pad, at, clip = old, cut = true, gone = true))
        if (now == null || now.oneShot || old.oneShot) continue
        keepPadTap(com.pocketstudio.model.LivePadTake.refilled(pad, h, old, now, at))
    }
}

/** Armed, not started: nothing is written. */
internal fun RhythmViewModel.cancelPerformance() {
    dropTakeJournal(performance)
    if (NativeEngine.isAvailable) NativeEngine.markSong(0, 0)
    releaseTakeHolds()
    performance = null
    performanceBefore = null
    liveKeysHeld.clear()
    _take.value = com.pocketstudio.app.live.TakeUi.Ready
}

/** The bar line a take stopped at [step] ends on (the bar being played is kept). */
internal fun RhythmViewModel.performanceEnd(step: Int): Int {
    val bar = project.value.stepsPerBar
    return (step.coerceAtLeast(0) / bar + 1) * bar
}

/**
 * The bar line ■ Fin ends the take on, pressed where [heard] is heard: in a bar's first beat,
 * that bar's line (a ■ on the « one » ends there, it does not add the bar just begun); later
 * in the bar, the bar being played is kept.
 */
internal fun RhythmViewModel.performanceEndHeard(heard: Double): Int {
    val bar = project.value.stepsPerBar
    val at = heard.coerceAtLeast(0.0)
    val line = (at / bar).toInt() * bar
    // Never before the take's first bar is over (a ■ right after it began keeps that bar). 4: a beat.
    val first = performance?.start ?: 0
    return if (line > first && at - line < 4) line else performanceEnd(at.toInt())
}

/** The take ends on [end]: written into the song in one undo step. */
internal fun RhythmViewModel.finishPerformance(end: Int) {
    // A Drop's bar line passed before the watch saw it: what it cleared is written first.
    settleDropIfPassed()
    val t = performance ?: return
    // Keys of « Notes » still held: written up to the take's end.
    liveKeysHeld.keys.toList().forEach { k -> liveKeysHeld.remove(k)?.let { h -> endLiveNote((k shr 8).toInt(), (k and 0xFF).toInt(), h, end.toDouble()) } }
    performance = null
    performanceJob?.cancel()
    // Its writes still waiting are dropped; the journal itself goes once the song is saved.
    journals.seal(t.id)
    if (_transport.value.playing) drainLaunches()
    releaseTakeHolds()
    _take.value = com.pocketstudio.app.live.TakeUi.Writing
    val before = performanceBefore ?: project.value
    performanceBefore = null
    var written = com.pocketstudio.model.TakeWritten(project.value, 0, 0)
    val now = System.currentTimeMillis()
    session.editQuietly { p ->
        // The song it replaces (or writes after) is kept as a version, as it was when the take
        // began (notes played live went into the scenes since): never lost.
        val w = before.keepingVersion(p.writeTake(t, end, performanceAppend), now).also { written = it }
        if (w.parts > 0) (if (performanceAppend) w.project else w.project.withPadsSetAside()).copy(liveTake = t.id) else w.project
    }
    if (written.parts == 0) {
        // C18T-80: the notes played meanwhile are in the scenes: one undo step of their own.
        val undoTo = project.value.takeUndoTarget(before, t.gestureTargets)
        // S-80-8: « rien n'a été écrit » only when nothing was.
        val nothing = project.value == undoTo
        session.commitQuietEdits(undoTo, performanceDepth)
        dropTakeJournal(t)
        _take.value = com.pocketstudio.app.live.TakeUi.Ready
        _notice.value = when {
            written.cut -> tr("Le morceau est plein : choisis « Nouvelle version » pour enregistrer.")
            nothing -> tr("Prise trop courte : rien n'a été écrit.")
            else -> tr("Prise trop courte : aucune partie ajoutée, mais les notes jouées sont gardées (↶ les enlève).")
        }
        return
    }
    // Its undo step takes the take back, not the tempo, mixer or effects changed meanwhile.
    val undoTo = project.value.takeUndoTarget(before, t.gestureTargets)
    session.commitQuietEdits(undoTo, performanceDepth)
    markTakeStep()
    performanceDoneDepth = session.undoDepth
    versionDropsAfterTake.clear()
    performanceDoneId = t.id
    // Undone for good (a new take: no ↷ any more), its pads are let go.
    padsWritings.removeAll { it.replacedIn(before.liveTake) == null }
    padsWritings.forEach { it.followedBy(t.id, before.liveTake, performanceAppend) }
    if (!performanceAppend) {
        if (undoTo.audioTracks != project.value.audioTracks) { pushAudio(); pushMixer() }
    }
    dropTakeJournalOnceSaved(t.id)
    // The live pads it played: one more audio track, written in the background.
    val (padSpans, padClips) = padsPlayed(project.value, t.start, end)
    performancePadTaps = ArrayList()
    padSpansForTest = padSpans
    val padsLost = bouncePerformancePads(padSpans, padClips, t.start, end, if (performanceAppend) before.song.sumOf { before.partSteps(it) } else 0)
    // Never silently: the song full (128 parts) or no lane left for a setting moved.
    val lost = listOfNotNull(
        tr("Le morceau est plein (%d parties) : la fin de la prise n'a pas été écrite.", SongPart.MAX_PARTS).takeIf { written.cut },
        (if (written.skipped == 1) tr("Plus de place pour d'autres réglages (16 au plus) : 1 n'a pas été écrit.")
        else tr("Plus de place pour d'autres réglages (16 au plus) : %d n'ont pas été écrits.", written.skipped)).takeIf { written.skipped > 0 },
        tr("Les effets joués après la mesure %d n'ont pas été écrits (les lancements, si).", effectsEndBar(project.value)).takeIf { written.late > 0 },
        padsLost,
        // The pads of the version before, set aside, may push the oldest take of their track out.
        takeForgotten(undoTo, project.value),
    )
    takeLossNotice = lost.takeIf { it.isNotEmpty() }?.joinToString(" ")
    takeLossNotice?.let { _notice.value = it }
    if (NativeEngine.isAvailable) {
        // The song is written: from here the grid plays on its own again (its curves wait for the song).
        if (_transport.value.playing) { dropAloneEnd(); NativeEngine.leaveSong() }
        pushAutomation()
    }
    val first = if (performanceAppend) before.song.size else 0
    _take.value = com.pocketstudio.app.live.TakeUi.Done(written.parts, written.settings, first.coerceAtMost(project.value.song.lastIndex))
    AppLog.add("Live : morceau écrit (${written.parts} parties, ${written.settings} réglages)")
}

/** The clock of the ●: armed until the take starts, then its time and bar; launches go to the take. */
internal fun RhythmViewModel.watchPerformance() {
    performanceJob?.cancel()
    performanceJob = viewModelScope.launch {
        var ticks = 0
        while (_take.value.running) {
            tickPerformance()
            // Every 5 s on disk: a take the app could not finish is not lost (see withWaitingLiveTake).
            if (++ticks % 50 == 0) keepTakeJournal()
            kotlinx.coroutines.delay(100)
        }
    }
}

/** One look at the transport for the take (tests call it after moving [takeClockForTest]). */
internal fun RhythmViewModel.tickPerformanceBody() {
    settleDropIfPassed()
    val t = performance ?: return
    if (!_transport.value.playing) return
    drainLaunches()
    val step = takeClock()
    val p = project.value
    when (val ui = _take.value) {
        is com.pocketstudio.app.live.TakeUi.Armed -> {
            // The engine marks the song on the launch line after its command came: a quantum
            // late when it came past the line planned. The take starts where it marked.
            val mark = if (NativeEngine.isAvailable) NativeEngine.songMarkStep() else t.start.takeIf { step >= it } ?: -1
            if (mark > t.start) t.startsAt(mark)
            val marked = mark >= t.start
            _take.value = if (marked && step >= t.start) com.pocketstudio.app.live.TakeUi.Recording(t.start, 0, songBarOf(p, 0))
            else ui.copy(start = t.start, stepsLeft = (t.start - step).coerceAtLeast(0))
        }
        is com.pocketstudio.app.live.TakeUi.Recording -> {
            val elapsed = (step - t.start).coerceAtLeast(0)
            // 128 parts: the take ends there (the parts that fit are written, and it is said).
            // The parts are counted again at each launch, and each 256 bars (a part's longest).
            val stretch = elapsed / (SongPart.MAX_BARS * p.stepsPerBar)
            if (t.launchCount != performanceParts || stretch != performanceStretch) {
                performanceParts = t.launchCount
                performanceStretch = stretch
                val before = if (performanceAppend) p.song.size else 0
                performancePartsUsed = before + p.takeParts(t, performanceEnd(step)).size
                if (performancePartsUsed > SongPart.MAX_PARTS) {
                    finishPerformance(performanceEnd(step))
                    return
                }
            }
            val bar = songBarOf(p, elapsed)
            _take.value = ui.copy(seconds = takeSeconds(t.id, elapsed, p.tempoBpm), bar = bar, warning = takeWarning(p, bar))
        }
        else -> Unit
    }
}

/** C18-live-130: the clock of take [take]: [seconds] up to its step [step], each stretch at the tempo it was played at. */
private class TakeClock(val take: String, var step: Int = 0, var seconds: Double = 0.0)

/** Main thread only: one take runs at a time. */
private var takeClockNow: TakeClock? = null

private fun takeSeconds(take: String, elapsed: Int, bpm: Double): Int {
    val c = takeClockNow?.takeIf { it.take == take } ?: TakeClock(take).also { takeClockNow = it }
    if (elapsed > c.step) {
        c.seconds += (elapsed - c.step) * 15.0 / bpm
        c.step = elapsed
    }
    return (c.seconds + 1e-6).toInt()
}

/**
 * What the REC line says besides the clock: a limit coming or passed, said before it bites (the
 * song's parts: the take ends at 128; the effects: written up to the song's bar
 * [effectsEndBar], the launches after it too). Null: nothing to say.
 */
internal fun RhythmViewModel.takeWarning(p: Project, bar: Int): String? {
    val partsLeft = SongPart.MAX_PARTS - performancePartsUsed
    val effectsEnd = effectsEndBar(p)
    return when {
        partsLeft <= 0 -> tr("Plus aucune partie possible : la prise va s'arrêter.")
        partsLeft == 1 -> tr("Plus qu'une partie possible : la prise s'arrêtera ensuite.")
        partsLeft <= TAKE_PARTS_WARNING -> tr("Plus que %d parties possibles : la prise s'arrêtera ensuite.", partsLeft)
        bar > effectsEnd -> tr("Après la mesure %d, les effets ne sont plus enregistrés (les lancements, si).", effectsEnd)
        bar > effectsEnd - TAKE_BARS_WARNING -> tr("Les effets sont enregistrés jusqu'à la mesure %d.", effectsEnd)
        else -> null
    }
}

/** The last song bar a take writes effects on (song curves hold a point per beat, [AutomationLane.MAX_SONG_BEATS]). */
internal fun RhythmViewModel.effectsEndBar(p: Project): Int = AutomationLane.MAX_SONG_BEATS / p.beatsPerBar.coerceAtLeast(1)

/** The song's bar (from 1) a take is on after [elapsed] steps (after the song when appending). */
internal fun RhythmViewModel.songBarOf(p: Project, elapsed: Int): Int {
    val base = if (performanceAppend) p.song.sumOf { p.partSteps(it) } else 0
    return (base + elapsed) / p.stepsPerBar + 1
}

/**
 * « Annuler » of the « Morceau écrit » line still undoes the take alone: nothing was done
 * since (a macro, a send, a pattern edited after it would be what ↶ takes back instead).
 */
internal fun RhythmViewModel.canUndoPerformanceBody(): Boolean =
    _take.value is com.pocketstudio.app.live.TakeUi.Done && session.canUndo.value && versionsDroppedSinceTake() != null

/** V2-082: how many song versions were dropped on top of the last take's step (0: it is the last change); null = something else followed it. */
private fun RhythmViewModel.versionsDroppedSinceTake(): Int? {
    val more = session.undoDepth - performanceDoneDepth
    return more.takeIf { it == 0 || (it > 0 && versionDropsAfterTake.getOrNull(it - 1).let { step -> step != null && step === session.undoTop }) }
}

/** « Annuler » on the written take: the song as it was (only while the take is the last change, but for versions dropped since: they come back with it, and it is said). */
internal fun RhythmViewModel.undoPerformanceBody() {
    if (_take.value !is com.pocketstudio.app.live.TakeUi.Done) return
    val dropped = if (canUndoPerformance()) versionsDroppedSinceTake() else null
    _take.value = com.pocketstudio.app.live.TakeUi.Ready
    if (dropped != null) {
        repeat(dropped + 1) { undo() }
        if (dropped > 0) _notice.value = tr("Prise annulée. Ce que tu avais supprimé ensuite est revenu.")
    } else _notice.value = tr("D'autres changements ont suivi la prise : utilise ↶ en haut pour revenir en arrière pas à pas.")
}

/**
 * « Versions du morceau »: version [index] becomes the song, and the song it replaces is kept
 * in its place (a second restore brings it back). One undo step; the song stops first.
 */
internal fun RhythmViewModel.restoreSongVersionBody(index: Int) {
    if (performanceTaking || _recording.value || _audioRecording.value != null) return
    if (index !in project.value.songVersions.indices) return
    if (_transport.value.playing) toggleTransport()
    if (_take.value is com.pocketstudio.app.live.TakeUi.Done) _take.value = com.pocketstudio.app.live.TakeUi.Ready
    dropTakeCard()
    val before = project.value
    // S-t1804-4: deleted, brought back by ↶, then made the song: it is no longer to be brought back.
    if (before.songVersions[index] == (versionDropped ?: com.pocketstudio.app.record.DroppedVersion.read(store.folder(projectId)))?.second) forgetDroppedVersion()
    session.edit { it.restoreVersion(index, System.currentTimeMillis()) }
    forgetGoneTracks(before)
    // The places are those of the other version (Annuler brings them back with it).
    val song = project.value.song
    playFromChosen = -1
    _playFrom.value = playPlaces.follow(before.song, song, false, _playFrom.value) { 0 }
    _songLoop.value = loopPlaces.follow(before.song, song, false, _songLoop.value) { null }
    val take = takePlaces.follow(before.song, song, false, _recordChoice.value?.fromPart) { k -> k?.let { 0 } }
    _recordChoice.value = _recordChoice.value?.copy(fromPart = take ?: 0)
    syncEngine()
    // Its pads' sounds (on disk, not in memory while it was put aside) come back to the pads.
    reloadMissingSamples()
    pushPads()
    AppLog.add("Version du morceau remise (${index + 1})")
    _done.value = tr("Fait : version remise. L'autre est gardée dans les versions.")
}

/** The last version deleted is back, or is the song: nothing left to bring back. */
private fun RhythmViewModel.forgetDroppedVersion() {
    versionDropStep = null
    versionDropped = null
    com.pocketstudio.app.record.DroppedVersion.forget(store.folder(projectId))
}

/** Version [index] forgotten (one undo step); [com.pocketstudio.app.record.UNDO_DROP]: the last one forgotten comes back. */
internal fun RhythmViewModel.dropSongVersionBody(index: Int) {
    if (index == com.pocketstudio.app.record.UNDO_DROP) {
        val step = versionDropStep
        // S-t1804-4: forgotten before the app was closed, it is on the phone.
        val gone = versionDropped ?: com.pocketstudio.app.record.DroppedVersion.read(store.folder(projectId))
        val top = step != null && step === session.undoTop
        val taking = _recording.value || _audioRecording.value != null || _takeSaving.value || performanceTaking
        val now = project.value.songVersions
        val full = now.size >= com.pocketstudio.model.SongVersion.MAX
        val oldest = gone != null && full && (gone.first >= now.lastIndex || now.none { it.at < gone.second.at })
        when {
            top && !(taking && gone != null) -> undo()
            // V2-066, S-t1804-4: a take holds ↶ back, or other changes followed: it comes back by a step of its own. On a full
            // list the oldest makes room for it, unless it is the oldest itself; ↶ may have brought it back already.
            gone != null && !oldest && gone.second !in now ->
                session.edit { p -> p.copy(songVersions = p.songVersions.toMutableList().apply { add(gone.first.coerceAtMost(size), gone.second) }.take(com.pocketstudio.model.SongVersion.MAX)) }
            else -> {
                _notice.value = tr("D'autres changements ont suivi : utilise ↶ en haut pour revenir en arrière pas à pas.")
                // No room for it now: it waits for some.
                if (gone != null && gone.second !in now) return
            }
        }
        forgetDroppedVersion()
        return
    }
    if (index !in project.value.songVersions.indices) return
    val since = versionsDroppedSinceTake()
    val gone = index to project.value.songVersions[index]
    versionDropped = gone
    com.pocketstudio.app.record.DroppedVersion.keep(store.folder(projectId), gone) { versionDropped === gone }
    session.edit { it.dropVersion(index) }
    versionDropStep = session.undoTop
    if (since != null) {
        while (versionDropsAfterTake.size > since) versionDropsAfterTake.removeAt(versionDropsAfterTake.lastIndex)
        versionDropsAfterTake += session.undoTop
    }
}

/** Stop during a take: it ends at the bar being played (armed: dropped). */
internal fun RhythmViewModel.endPerformanceOnStop() {
    when (_take.value) {
        is com.pocketstudio.app.live.TakeUi.Armed -> cancelPerformance()
        is com.pocketstudio.app.live.TakeUi.Recording -> finishPerformance(performanceEndHeard(takePosition()))
        else -> Unit
    }
}
