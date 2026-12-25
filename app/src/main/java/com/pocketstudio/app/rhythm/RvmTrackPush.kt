package com.pocketstudio.app.rhythm

import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.insertCommands
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Insert
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.Layers
import com.pocketstudio.model.Project
import com.pocketstudio.model.addLayer
import com.pocketstudio.model.editLayer
import com.pocketstudio.model.firstTrackDeleted
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.layersOf
import com.pocketstudio.model.removeLayer
import com.pocketstudio.model.setLayer
import com.pocketstudio.model.track
import kotlinx.coroutines.flow.map

// Tracks and layers sent to the engine. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** Sends every instrument track to the engine; tracks that do not exist are switched off. */
internal fun RhythmViewModel.pushTracks(p: Project = project.value) {
    // A selected track that went away (undo, another project) hands over to the first one listed. An example
    // or an export described to an engine of its own (C18-rythme-252) leaves the selection alone.
    val shown = _selectedTrack.value
    if (!NativeEngine.isCapturing && p.tracks.none { it.id == shown } && (shown != 0 || p.firstTrackDeleted)) {
        // C18-rythme-72, 434: a deleted first track is on no list, the next one is.
        val to = if (p.firstTrackDeleted) p.tracks.firstOrNull()?.id ?: 0 else 0
        _selectedTrack.value = to
        if (NativeEngine.isAvailable) NativeEngine.liveTrack = to
    }
    if (!NativeEngine.isAvailable) return
    for (id in 1 until InstrumentTrack.MAX) {
        if (p.tracks.none { it.id == id }) NativeEngine.setTrackOn(id, false)
    }
    // C18-rythme-149: in the song, the notes as the part on now plays them (a frozen or muted track stays silent).
    val part = if (p === project.value && !NativeEngine.isCapturing) playingPart() else null
    val heard = part?.let { viewOf(p, it.scene, it) } ?: p
    p.instrumentTracks.forEach { t ->
        if (t.id > 0) NativeEngine.setTrackOn(t.id, true)
        pushSynth(t.synth, t.id)
        pushSampled(p, t.id)
        pushMulti(p, t.id)
        pushPlaits(p, t.id)
        pushNotes(heard.track(t.id).notes, t.id)
    }
    pushInstrument(p)
    for (id in 0 until InstrumentTrack.MAX) pushLayers(p, id)
    if (p === project.value) {
        // The memory first: an instrument no track plays any more leaves its room to the one refused (C18-rythme-104).
        releaseUnusedMulti()
        loadMultiBanks()
    }
}

// --- G1b: a track's layers (Track.layers), more sounds playing its notes ---------------------

/**
 * Every layer of track [id] to the engine: its sound (as a sound of its own, [Layers.soundIndex]),
 * how it plays the track's notes, its strip ([Layers.channel]); the layers it does not have (or
 * a track that is not there) are switched off and their strips emptied. Its General MIDI
 * instrument comes with [pushInstrument]. Listening goes back to every sound ([soloLayer]).
 */
internal fun RhythmViewModel.pushLayers(p: Project, id: Int) {
    if (!NativeEngine.isAvailable) return
    val layers = if (id == 0 || p.tracks.any { it.id == id }) p.track(id).layers else emptyList()
    for (k in 0 until NativeEngine.LAYERS) {
        val l = layers.getOrNull(k)
        val ch = NativeEngine.layerChannel(id, k)
        if (l == null) {
            // Already off in the engine (this project never had it there): nothing to send.
            if (!NativeEngine.isCapturing && pushedLayers[id * NativeEngine.LAYERS + k] == false) continue
            NativeEngine.setLayer(id, k, NativeEngine.LAYER_ON, 0f)
            NativeEngine.clearInserts(ch)
            if (!NativeEngine.isCapturing) {
                // Its sample and its instrument's zones let go (up to 100 MB a pack), whatever project comes next.
                val none = com.pocketstudio.model.LayerSound().asTrack(NativeEngine.layerSound(id, k))
                pushSampledSound(none)
                pushMultiSound(none)
                pushedLayers[id * NativeEngine.LAYERS + k] = false
            }
            continue
        }
        pushLayer(p, id, k, l)
    }
    // An export hears every sound; live, a layer heard alone stays so while the stack is the same
    // (an undo that moves or removes layers would shift the mask onto another one).
    if (!NativeEngine.isCapturing) {
        val stack = layers.map { it.sound to it.role }
        if (pushedStacks[id] != stack) listening.remove(id)
        pushedStacks[id] = stack
    }
    val present = (1 shl (layers.size + 1)) - 1
    val mask = if (NativeEngine.isCapturing) NativeEngine.LISTEN_ALL
    else listening[id]?.and(present)?.takeIf { it != 0 && it != present } ?: NativeEngine.LISTEN_ALL
    if (!NativeEngine.isCapturing && mask == NativeEngine.LISTEN_ALL) listening.remove(id)
    NativeEngine.setLayerListen(id, mask)
}

/** Layer [k] of track [id]: its sound, then how it plays and mixes, then on. */
internal fun RhythmViewModel.pushLayer(p: Project, id: Int, k: Int, l: com.pocketstudio.model.TrackLayer) {
    val sound = l.sound.asTrack(NativeEngine.layerSound(id, k))
    pushSynth(sound.synth, sound.id)
    pushSampledSound(sound)
    pushMultiSound(sound)
    pushPlaitsSound(sound)
    val ch = NativeEngine.layerChannel(id, k)
    NativeEngine.setLayer(id, k, NativeEngine.LAYER_LOW, l.low.toFloat())
    NativeEngine.setLayer(id, k, NativeEngine.LAYER_HIGH, l.high.toFloat())
    NativeEngine.setLayer(id, k, NativeEngine.LAYER_TRANSPOSE, l.transpose.toFloat())
    NativeEngine.setLayer(id, k, NativeEngine.LAYER_FINE, l.fine / 100f)
    NativeEngine.setLayer(id, k, NativeEngine.LAYER_GAIN, l.engineGain)
    NativeEngine.setLayer(id, k, NativeEngine.LAYER_THROUGH, if (l.throughTrackFx) 1f else 0f)
    NativeEngine.setChannelPan(ch, l.pan)
    NativeEngine.setChannelMute(ch, l.mute)
    l.sends.forEachIndexed { bus, level -> NativeEngine.setSend(ch, bus, level) }
    // Its effects in the strip's first slots, the others emptied (no scenes of their own: always on).
    val inserts = (l.inserts + List(NativeEngine.INSERTS) { Insert() }).take(NativeEngine.INSERTS)
    insertCommands(inserts, { slot, type -> NativeEngine.setInsertType(ch, slot, type) }) { slot, key, v -> NativeEngine.setInsertParam(ch, slot, key, v) }
    NativeEngine.setLayer(id, k, NativeEngine.LAYER_ON, 1f)
    if (!NativeEngine.isCapturing) pushedLayers[id * NativeEngine.LAYERS + k] = true
}

/** Tests: what the live engine was last told of each track's listening (absent: every sound). */
internal fun RhythmViewModel.listeningForTestBody(id: Int): Int = listening[id] ?: NativeEngine.LISTEN_ALL

/** Track [id]'s layers changed ([before]: as they were): what changed goes to the engine. */
internal fun RhythmViewModel.pushLayersChange(id: Int, before: List<com.pocketstudio.model.TrackLayer>) {
    if (!NativeEngine.isAvailable) return
    val p = project.value
    val now = p.layersOf(id)
    // Fewer or moved layers: the whole stack again (each layer's strip takes its place).
    if (now.size != before.size || now.indices.any { now[it].sound != before[it].sound && now[it].role != before[it].role }) {
        pushLayers(p, id)
        pushInstrument(p)
        loadTrackFonts()
        loadMultiBanks()
        return
    }
    now.forEachIndexed { k, l ->
        val was = before[k]
        if (l == was) return@forEachIndexed
        if (l.sound != was.sound) {
            pushLayer(p, id, k, l)
            pushInstrument(p)
            loadTrackFonts()
            loadMultiBanks()
            return@forEachIndexed
        }
        val ch = NativeEngine.layerChannel(id, k)
        if (l.low != was.low) NativeEngine.setLayer(id, k, NativeEngine.LAYER_LOW, l.low.toFloat())
        if (l.high != was.high) NativeEngine.setLayer(id, k, NativeEngine.LAYER_HIGH, l.high.toFloat())
        if (l.transpose != was.transpose) NativeEngine.setLayer(id, k, NativeEngine.LAYER_TRANSPOSE, l.transpose.toFloat())
        if (l.fine != was.fine) NativeEngine.setLayer(id, k, NativeEngine.LAYER_FINE, l.fine / 100f)
        if (l.gainDb != was.gainDb) NativeEngine.setLayer(id, k, NativeEngine.LAYER_GAIN, l.engineGain)
        if (l.throughTrackFx != was.throughTrackFx) NativeEngine.setLayer(id, k, NativeEngine.LAYER_THROUGH, if (l.throughTrackFx) 1f else 0f)
        if (l.pan != was.pan) NativeEngine.setChannelPan(ch, l.pan)
        if (l.mute != was.mute) NativeEngine.setChannelMute(ch, l.mute)
        l.sends.forEachIndexed { bus, level -> if (was.sends.getOrNull(bus) != level) NativeEngine.setSend(ch, bus, level) }
        if (l.inserts != was.inserts) {
            val inserts = (l.inserts + List(NativeEngine.INSERTS) { Insert() }).take(NativeEngine.INSERTS)
            insertCommands(inserts, { slot, type -> NativeEngine.setInsertType(ch, slot, type) }) { slot, key, v -> NativeEngine.setInsertParam(ch, slot, key, v) }
        }
    }
}

/** Track [id]'s layers as an edit (one undo step; slider drags merge into one per [key]). */
internal fun RhythmViewModel.editLayers(id: Int, key: String?, edit: (Project) -> Project?): Boolean {
    if (!hasTrack(id)) return false
    val before = project.value.layersOf(id)
    var done = false
    // G3: kept in the track's history too (its sheet's « Historique », « Ramener »), in the same undo step.
    val at = System.currentTimeMillis()
    session.edit(key) { p -> edit(p)?.also { done = true }?.let { com.pocketstudio.model.guide.GuideActions.withTrackEdit(p, it, at, merge = key != null) } ?: p }
    if (done) pushLayersChange(id, before)
    return done
}

/** A new layer of [sound] on track [id] for [role] ([com.pocketstudio.model.LayerRole]): one undo step. False when it has three. */
internal fun RhythmViewModel.addLayerBody(id: Int, sound: com.pocketstudio.model.LayerSound, role: String, label: String): Boolean {
    if (refusedFrozen(id)) return false
    val ok = editLayers(id, null) { it.addLayer(id, sound, role, label) }
    if (!ok && hasTrack(id)) _notice.value = tr("Quatre sons par piste au maximum : retire une couche pour en ajouter une autre.")
    return ok
}

/** Layer [index] of track [id] removed: one undo step (« Annuler » brings it back). */
internal fun RhythmViewModel.removeLayerBody(id: Int, index: Int) {
    if (index !in project.value.layersOf(id).indices) return
    if (refusedFrozen(id)) return
    listening.remove(id)
    editLayers(id, null) { it.removeLayer(id, index) }
}

/** A setting of layer [index] of track [id] (null: as it is). A drag merges into one undo step per [key]. */
internal fun RhythmViewModel.setLayerBody(
    id: Int, index: Int, key: String?, gainDb: Float?, pan: Float?, low: Int?, high: Int?,
    transpose: Int?, fine: Float?, mute: Boolean?, throughTrackFx: Boolean?,
) {
    if (index !in project.value.layersOf(id).indices) return
    editLayers(id, key?.let { "layer-$id-$index-$it" }) { it.setLayer(id, index, gainDb, pan, low, high, transpose, fine, mute, throughTrackFx) }
}

/** Layer [index] of track [id] changed by [transform] (its sound, its effects…): one undo step per [key]. */
internal fun RhythmViewModel.editLayerBody(id: Int, index: Int, key: String?, transform: (com.pocketstudio.model.TrackLayer) -> com.pocketstudio.model.TrackLayer) {
    if (index !in project.value.layersOf(id).indices) return
    if (refusedFrozen(id)) return
    editLayers(id, key?.let { "layer-$id-$index-$it" }) { it.editLayer(id, index, transform) }
}

/**
 * Listening, live (saved nowhere): only layer [only] of track [id] ([Layers.OWN]: only its own
 * sound), or every sound again (null). [without]: every sound but that one (« sans cette couche »).
 */
internal fun RhythmViewModel.soloLayerBody(id: Int, only: Int?, without: Boolean) {
    if (!hasTrack(id)) return
    val mask = when {
        only == null -> NativeEngine.LISTEN_ALL
        without -> Layers.without(only)
        else -> Layers.only(only)
    }
    if (mask == NativeEngine.LISTEN_ALL) listening.remove(id) else listening[id] = mask
    if (NativeEngine.isAvailable) NativeEngine.setLayerListen(id, mask)
}
