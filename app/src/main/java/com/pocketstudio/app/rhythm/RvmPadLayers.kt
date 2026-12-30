package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.model.PadLayer
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// Layers of a pad. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * « Couches » (Pro): [pcm] becomes a layer of pad [lane] for its hard hits (from
 * [PadLayer.DEFAULT_FROM], or above the last layer). Only on a pad with its own sound, [PadLayer.MAX]
 * at most. False when the pad cannot take one now (busy, no sound of its own, full). C18-rythme-67:
 * no velocity left above the last layer: said here, nothing is added (true: the screen has nothing to say).
 */
internal fun RhythmViewModel.addPadLayerBody(lane: Int, pcm: Pcm, name: String): Boolean {
    val own = project.value.drums.lanes.getOrNull(lane)?.sample ?: return false
    if (own.layers.size >= PadLayer.MAX) return false
    // LOT-AUDIT-3-1: fitted to the tempo, the pad plays its fitted copy only: a layer would never be heard.
    if (own.fitBeats > 0) return false
    if (_sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording) return false
    if (own.noRoomAbove()) {
        sayNoRoom()
        return true
    }
    sampleJob(tr("Pose du son sur le pad %d…", lane + 1), lane = lane, place = { p, added ->
        val base = p.drums.lanes.getOrNull(lane)?.sample
        if (base == null) p
        else if (base.noRoomAbove()) {
            // Its last layer moved up to 127 while the sound arrived.
            sayNoRoom()
            p
        } else {
            val from = maxOf(PadLayer.DEFAULT_FROM, (base.layers.lastOrNull()?.from ?: 0) + 1)
            p.copy(drums = p.drums.withSample(lane, base.withLayer(PadLayer(added.file, added.name, from))))
        }
    }) { padSamples.add(pcm.withoutTail(), name) }
    return true
}

/** The last layer already waits for the hardest hit: one above it would never be heard. */
private fun PadSample.noRoomAbove() = layers.lastOrNull()?.from == PadLayer.FROM_RANGE.last

/** On the page, and over the windows too: the « Couches » sheet hides the page's own notice until it is closed. */
private fun RhythmViewModel.sayNoRoom() {
    val words = tr("Plus de place au-dessus de la dernière couche : baisse-la pour en ajouter une autre.")
    _notice.value = words
    viewModelScope.launch { android.widget.Toast.makeText(getApplication(), words, android.widget.Toast.LENGTH_LONG).show() }
}

/** Pad [lane] without its layer [index] (« Couches »). */
internal fun RhythmViewModel.removePadLayerBody(lane: Int, index: Int) {
    val own = project.value.drums.lanes.getOrNull(lane)?.sample ?: return
    if (index !in own.layers.indices) return
    session.edit { p -> p.copy(drums = p.drums.withSample(lane, own.copy(layers = own.layers.filterIndexed { i, _ -> i != index }))) }
    pushPads()
}

/** Layer [index] of pad [lane] plays from velocity [from] (1..127); a slide is one undo step. */
internal fun RhythmViewModel.setPadLayerFromBody(lane: Int, index: Int, from: Int) {
    val own = project.value.drums.lanes.getOrNull(lane)?.sample ?: return
    val layer = own.layers.getOrNull(index) ?: return
    // Kept between its neighbours: the slider never reorders the layers under the finger.
    val low = (own.layers.getOrNull(index - 1)?.from ?: (PadLayer.FROM_RANGE.first - 1)) + 1
    val high = (own.layers.getOrNull(index + 1)?.from ?: (PadLayer.FROM_RANGE.last + 1)) - 1
    if (low > high) return
    val v = from.coerceIn(low, high)
    if (v == layer.from) return
    session.edit("pad-layer-$lane-$index") { p ->
        val base = p.drums.lanes[lane].sample ?: return@edit p
        p.copy(drums = p.drums.withSample(lane, base.copy(layers = base.layers.mapIndexed { i, l -> if (i == index) l.copy(from = v) else l }).sanitized()))
    }
    pushPads()
}
