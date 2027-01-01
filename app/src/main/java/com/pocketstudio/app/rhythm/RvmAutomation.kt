package com.pocketstudio.app.rhythm

import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.Insert
import com.pocketstudio.model.Project
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.insertAt
import com.pocketstudio.model.track
import com.pocketstudio.model.withSweepMark

// Automation curves: edit. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** The master's fader once no curve moves it (Engine::kMaster's rest): the mix at its full level. */
private const val MASTER_REST = 0.8f

/** The lane's drawing in use says nothing: its setting is the knob's alone. */
private fun AutomationLane.drawsNothing(scene: Int): Boolean = when (mode) {
    AutomationLane.SONG -> songValues
    AutomationLane.PER_SCENE -> sceneValues[scene].orEmpty()
    else -> values
}.all { it == null }

/**
 * A curve on [target] no longer says anything: the engine, left where the curve last put it, goes back to what the knob
 * shows (C18-rythme-247). Beside [pushMixer], which gives back the strips' settings. A setting under a finger is the finger's.
 */
private fun RhythmViewModel.giveKnobBack(target: AutoTarget) {
    if (!NativeEngine.isAvailable || target.pack() in liveHeld) return
    val p = project.value
    val i = target.param
    when (target.kind) {
        AutoTarget.VOLUME -> if (target.isMasterVolume) NativeEngine.setChannelVolume(target.ch, MASTER_REST)
        AutoTarget.ACID -> (_liveAcid.value[i] ?: p.acid.sound.values().getOrNull(i))?.let { NativeEngine.setAcidParam(i, it) }
        AutoTarget.SYNTH -> target.track?.let { NativeEngine.setSynthParam(i, p.track(it).synth.get(i), it) }
        AutoTarget.PLAITS -> target.track?.let { id -> p.track(id).plaits.engineValues().getOrNull(i)?.let { NativeEngine.setPlaitsParam(i, it, id) } }
        // The momentary controls of a strip (its kills, its chopper, its throws) rest at 0.
        AutoTarget.MACRO -> if (i >= com.pocketstudio.model.Macros.COUNT) NativeEngine.setMacro(target.ch, i, 0f)
        AutoTarget.LIVE -> when {
            i == AutoTarget.LIVE_REVERB_RETURN || i == AutoTarget.LIVE_ECHO_RETURN ->
                NativeEngine.setBusReturn(i - AutoTarget.LIVE_REVERB_RETURN, _liveReturns.value[i - AutoTarget.LIVE_REVERB_RETURN] * 2f)
            i in AutoTarget.LIVE_GESTURES && !AutoTarget.isTrigger(i) -> enginePerformance(i, livePerf[i])
        }
    }
}

/** The knob of lane [index] heard again when the lane's drawing is empty; [mixerToo]: the strips' settings were not pushed yet. */
private fun RhythmViewModel.giveKnobBackIfEmpty(index: Int, mixerToo: Boolean) {
    val lane = project.value.automation.getOrNull(index) ?: return
    if (!NativeEngine.isAvailable || !lane.drawsNothing(project.value.scene)) return
    if (mixerToo) pushMixer()
    giveKnobBack(lane.target)
}

/**
 * Audit 06: loop lane [index] over [steps] from the part's start (the whole part), or over the
 * drum loop (0). Points past the new length stay (a longer one later finds them).
 */
internal fun RhythmViewModel.setAutomationLoopStepsBody(index: Int, steps: Int) {
    val lane = project.value.automation.getOrNull(index) ?: return
    val want = steps.takeIf { it in 1..AutomationLane.STEPS } ?: 0
    if (lane.loopSteps == want) return
    session.edit { p -> p.copy(automation = p.automation.mapIndexed { i, l -> if (i == index) l.copy(loopSteps = want) else l }) }
    pushAutomation()
    pushMixer()
    giveKnobBackIfEmpty(index, mixerToo = false)
}

/** Clip kind of lane [index]: loop, per scene or the whole song. */
internal fun RhythmViewModel.setAutomationModeBody(index: Int, mode: Int) {
    if (index !in project.value.automation.indices) return
    session.edit { p ->
        p.copy(automation = p.automation.mapIndexed { i, l ->
            if (i != index || l.mode == mode) l
            // Going per scene: every scene never drawn starts from the loop's steps, the others keep theirs (C18-morceau-11).
            else if (mode == AutomationLane.PER_SCENE) l.copy(mode = mode, sceneValues = p.allScenes.indices.associateWith { l.sceneValues[it] ?: l.values })
            else l.copy(mode = mode)
        })
    }
    pushAutomation()
    pushMixer()
    giveKnobBackIfEmpty(index, mixerToo = false)
}

/** The song curve: [value] on bar [bar] (null erases; a curve with a point per beat: its bar's first beat). */
internal fun RhythmViewModel.setAutomationSongPointBody(index: Int, bar: Int, value: Float?) {
    val was = project.value.automation.getOrNull(index) ?: return
    session.edit("auto-song-$index") { p ->
        p.copy(automation = p.automation.mapIndexed { i, l -> if (i == index) l.withSongPoint(bar * l.pointsPerBar(p.beatsPerBar), value) else l })
    }
    // Only this lane (a finger drag sends many points).
    if (NativeEngine.isAvailable) pushSongCurve(project.value, index, project.value.automation[index])
    if (!was.drawsNothing(project.value.scene)) giveKnobBackIfEmpty(index, mixerToo = true)
}

/**
 * One edit of lane [index] (a ramp, smoothing, a point of a beat curve): one undo step, strokes
 * with the same [key] merged; the lane's points stay where they always were (same fields).
 */
internal fun RhythmViewModel.editAutomationLaneBody(index: Int, key: String?, transform: (AutomationLane, Project) -> AutomationLane) {
    val was = project.value.automation.getOrNull(index) ?: return
    session.edit(key) { p -> p.copy(automation = p.automation.mapIndexed { i, l -> if (i == index) transform(l, p).sanitized() else l }) }
    val lane = project.value.automation.getOrNull(index) ?: return
    if (!NativeEngine.isAvailable) return
    if (lane.mode == AutomationLane.SONG) pushSongCurve(project.value, index, lane) else pushAutomation()
    if (!was.drawsNothing(project.value.scene)) giveKnobBackIfEmpty(index, mixerToo = true)
}

/** A new curve on [target], over the whole part; [loopSteps]: its own length, 0 the drums' ([AutomationLane.loopSteps]). */
internal fun RhythmViewModel.addAutomationBody(target: AutoTarget, loopSteps: Int = 0) {
    if (!target.isValid || project.value.automation.size >= AutomationLane.MAX_LANES || project.value.automation.any { it.target == target }) return
    // A volume is moved along the song (louder at the start, a fade at the end), not every loop.
    val song = target.kind == AutoTarget.VOLUME && project.value.song.isNotEmpty()
    val lane = if (song) AutomationLane(target, mode = AutomationLane.SONG) else AutomationLane(target, loopSteps = loopSteps)
    session.edit { p -> p.withCurveByHand(lane) }
    pushAutomation()
}

internal fun RhythmViewModel.removeAutomationBody(index: Int) {
    endTutoDemoShown()  // the project itself first: « Annuler » must not hold the picture of « Montre-moi »
    val was = project.value
    val depth = session.undoDepth
    val before = was.automation
    val target = before.getOrNull(index)?.target
    session.edit { p -> p.copy(automation = p.automation.filterIndexed { i, _ -> i != index }) }
    if (target != null && broughtBySweep(target)) {
        // One step with the curve: « Annuler » brings both back.
        setInsertType(target.ch, target.slot, EffectType.NONE)
        session.commitQuietEdits(was, depth)
    }
    pushAutomation()
    pushMixer(project.value)  // back to the static settings
    target?.let(this::giveKnobBack)
    if (project.value.automation != before) saidDone(tr("Courbe retirée."))  // T17-40
}

/** The filter [target] moved is the one « Filtre (balayage) » put, untouched since, and no other curve moves it: it goes with its curve (C18-rythme-420). */
private fun RhythmViewModel.broughtBySweep(target: AutoTarget): Boolean {
    if (target.kind != AutoTarget.INSERT_PARAM) return false
    val p = project.value
    return p.mixer.insertAt(target.ch, target.slot) == Insert.SWEPT && !p.curveOnInsert(target.ch, target.slot)
}

/** A curve moves a setting of effect [slot] of strip [ch]. */
private fun Project.curveOnInsert(ch: Int, slot: Int): Boolean =
    automation.any { it.target.kind == AutoTarget.INSERT_PARAM && it.target.ch == ch && it.target.slot == slot }

/** [lane] added by hand. On a filter left without a curve, the filter is theirs from now on, no longer the sweep's (C18-rythme-420). */
private fun Project.withCurveByHand(lane: AutomationLane): Project {
    val t = lane.target
    val kept = if (t.kind == AutoTarget.INSERT_PARAM && mixer.insertAt(t.ch, t.slot)?.bySweep == true && !curveOnInsert(t.ch, t.slot)) withSweepMark(t.ch, t.slot, false) else this
    return kept.copy(automation = automation + lane)
}

/** « Vider »: the drawing shown goes (the loop's, the part's or the song's), the lane's settings and its other drawings stay (C18-morceau-12). */
internal fun RhythmViewModel.clearAutomationBody(index: Int) {
    val before = project.value.automation
    session.edit { p -> p.copy(automation = p.automation.mapIndexed { i, l -> if (i == index) l.emptied(p.scene) else l }) }
    pushAutomation()
    pushMixer(project.value)
    giveKnobBackIfEmpty(index, mixerToo = false)
    if (project.value.automation == before) return
    // T17-40: said with « Annuler », over the screen: the lane's sheet (opened from a knob) would hide both.
    closeAutomateLane()
    saidDone(tr("Courbe effacée."))
}

/** Drawing: [value] 0..1 on [step] (null erases). Consecutive strokes merge into one undo step. */
internal fun RhythmViewModel.setAutomationPointBody(index: Int, step: Int, value: Float?) {
    val was = project.value.automation.getOrNull(index) ?: return
    // S-78-3: the point goes to the part whose curve was touched, even when the song changed part under the finger.
    val on = project.value.scene
    sceneHeard()
    session.edit("auto-$index") { p -> p.copy(automation = p.automation.mapIndexed { i, l -> if (i == index) l.withPoint(step, value, on) else l }) }
    val mode = project.value.automation[index].mode
    if (NativeEngine.isAvailable && mode != AutomationLane.SONG && (mode != AutomationLane.PER_SCENE || (on == project.value.scene && !editsWait))) {
        NativeEngine.setAutomationPoint(index, step, value?.coerceIn(0f, 1f))
        if (!was.drawsNothing(project.value.scene)) giveKnobBackIfEmpty(index, mixerToo = true)
    }
}

/**
 * « Automatiser » on a knob (appui long): its lane, made when there is none (along the song with
 * a point per beat, a quarter of a bar in 4/4, when there is a song; else on the loop), then
 * opened. A lane already there is opened as it is.
 */
internal fun RhythmViewModel.automateKnobBody(target: AutoTarget) {
    if (!target.isValid) return
    val index = project.value.automation.indexOfFirst { it.target == target }
    if (index < 0) {
        if (project.value.automation.size >= AutomationLane.MAX_LANES) {
            _notice.value = tr("%d réglages bougent déjà : retires-en un dans Mix pour en automatiser un autre.", AutomationLane.MAX_LANES)
            return
        }
        val song = project.value.song.isNotEmpty()
        val lane = if (song) AutomationLane(target, mode = AutomationLane.SONG, songPerBeat = true) else AutomationLane(target)
        session.edit { p -> p.withCurveByHand(lane) }
        pushAutomation()
    }
    _automateTarget.value = target
}

internal fun RhythmViewModel.closeAutomateLaneBody() {
    _automateTarget.value = null
}

/** A song lane's points: one a bar, or one a beat (a quarter of a bar in 4/4). One undo step. */
internal fun RhythmViewModel.setLaneResolutionBody(index: Int, perBeat: Boolean) {
    val lane = project.value.automation.getOrNull(index) ?: return
    if (lane.songPerBeat == perBeat) return
    session.edit { p ->
        p.copy(automation = p.automation.mapIndexed { i, l ->
            if (i != index) l else if (perBeat) l.perBeat(p.beatsPerBar) else com.pocketstudio.model.perBar(l, p.beatsPerBar)
        })
    }
    if (NativeEngine.isAvailable) project.value.automation.getOrNull(index)?.let { pushSongCurve(project.value, index, it) }
}
