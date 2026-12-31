package com.pocketstudio.app.rhythm

import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.MASTER
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.insertCommands
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.FxPresets
import com.pocketstudio.model.Insert
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.insertsOf
import com.pocketstudio.model.withFx
import com.pocketstudio.model.withInsertScenes
import com.pocketstudio.model.withInsertsSwapped
import com.pocketstudio.model.withoutStaleInsertLanes

// Inserts of a channel. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

internal fun RhythmViewModel.pushInserts(ch: Int, inserts: List<Insert>) {
    insertCommands(inserts, { slot, type -> NativeEngine.setInsertType(ch, slot, type) }) { slot, k, v -> NativeEngine.setInsertParam(ch, slot, k, v) }
    pushInsertScenes(ch, inserts)
}

/** « Joue dans »: effect [slot] of strip [ch] plays only in [scenes] (null: in every scene). One undo step. */
internal fun RhythmViewModel.setInsertScenesBody(ch: Int, slot: Int, scenes: Set<Int>?) {
    if (ch !in 0 until Mixer.CHANNELS) return
    session.edit { it.withInsertScenes(ch, slot, scenes) }
    if (NativeEngine.isAvailable) pushInsertScenes(ch, project.value.insertsOf(ch))
}

// --- Effects (inserts on channels and master, sends, buses) ------------------------------

/** [ch] 0..3 = a channel, [MASTER] = the master. A new type starts from its defaults. */
internal fun RhythmViewModel.setInsertTypeBody(ch: Int, slot: Int, type: EffectType) = editInserts(ch, null) { list ->
    list.mapIndexed { i, ins -> if (i == slot) Insert.of(type) else ins }
}

/** An effect switched off (kept with its settings) or on again (one undo step). */
internal fun RhythmViewModel.setInsertBypassBody(ch: Int, slot: Int, bypass: Boolean) = editInserts(ch, null) { list ->
    list.mapIndexed { i, ins -> if (i == slot && ins.effect != EffectType.NONE) ins.copy(bypass = bypass, bySweep = false) else ins }
}

/** An effect moved up or down the chain: slots [from] and [to] swap, their automation with them. */
internal fun RhythmViewModel.moveInsertBody(ch: Int, from: Int, to: Int) {
    if (ch !in 0 until Mixer.CHANNELS || from == to) return
    session.edit { p -> p.withInsertsSwapped(ch, from, to) }
    pushAutomation()
    if (NativeEngine.isAvailable) pushInserts(ch, project.value.insertsOf(ch))
    if (ch != MASTER) routePad(ch)
}

// Sliders send only the value that moved (the whole mixer is over a thousand commands).
internal fun RhythmViewModel.setInsertParamBody(ch: Int, slot: Int, param: Int, value: Float) {
    val v = value.coerceIn(0f, 1f)
    // Played during a take (the Wobble pad, « Effets… », a MIDI knob): written into the song.
    project.value.insertsOf(ch).getOrNull(slot)?.params?.getOrNull(param)?.let { takeGesture(AutoTarget(AutoTarget.INSERT_PARAM, ch, slot, param), v, it) }
    editInserts(ch, "fx-$slot-$param", push = false) { list ->
        list.mapIndexed { i, ins -> if (i == slot) ins.copy(params = ins.params.mapIndexed { k, old -> if (k == param) v else old }, bySweep = false) else ins }
    }
    if (NativeEngine.isAvailable) NativeEngine.setInsertParam(ch, slot, param, v)
    recordAutomation(AutoTarget(AutoTarget.INSERT_PARAM, ch, slot, param), v)
}

/** A ready-made effect on a track, in one tap (one undo step). */
internal fun RhythmViewModel.applyFxBody(ch: Int, presetId: String) {
    val preset = FxPresets.byId(presetId) ?: return
    if (ch !in 0 until Mixer.CHANNELS || ch == MASTER) return
    val lanes = project.value.automation.size
    val edit = { p: Project ->
        val channels = p.mixer.channels.toMutableList()
        channels[ch] = channels[ch].withFx(preset)
        p.copy(mixer = p.mixer.copy(channels = channels)).withoutStaleInsertLanes(p)
    }
    if (longFxRefused(edit(project.value))) return
    session.edit(transform = edit)
    if (project.value.automation.size != lanes) pushAutomation()
    // V2-030: the ambience took the replaced effects' curves with it: said, wherever it was put from.
    val gone = lanes - project.value.automation.size
    if (gone > 0) saidDone(if (gone == 1) tr("Ambiance posée : la courbe de l'effet remplacé est partie.") else tr("Ambiance posée : les courbes des effets remplacés sont parties."))
    if (NativeEngine.isAvailable) {
        val c = project.value.mixer.channels[ch]
        pushInserts(ch, c.inserts)
        c.sends.forEachIndexed { bus, level -> NativeEngine.setSend(ch, bus, level) }
        c.macros.forEachIndexed { m, v -> NativeEngine.setMacro(ch, m, v) }
    }
    AppLog.add("Effet « ${preset.name} » sur la voie $ch")
    routePad(ch)
}

internal fun RhythmViewModel.editInserts(ch: Int, key: String?, push: Boolean = true, transform: (List<Insert>) -> List<Insert>) {
    val lanes = project.value.automation.size
    val edit = { p: Project ->
        val edited = if (ch == MASTER) {
            p.copy(mixer = p.mixer.copy(master = transform(p.mixer.master)))
        } else {
            val channels = p.mixer.channels.toMutableList()
            channels[ch] = channels[ch].let { c -> c.copy(inserts = transform(c.inserts)) }
            p.copy(mixer = p.mixer.copy(channels = channels))
        }
        edited.withoutStaleInsertLanes(p)
    }
    // An effect added or switched on past what the engine holds: refused, said (never silent).
    if (longFxRefused(edit(project.value))) return
    session.edit(key?.let { "fx-$ch-$it" }, transform = edit)
    if (project.value.automation.size != lanes) pushAutomation()
    if (push && NativeEngine.isAvailable) {
        pushInserts(ch, if (ch == MASTER) project.value.mixer.master else project.value.mixer.channels[ch].inserts)
    }
    if (NativeEngine.isAvailable) pushSidechainKeyIfChanged()
    if (ch != MASTER) routePad(ch)
}
