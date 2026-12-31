package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.model.DrumPattern
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Slicer. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

internal fun RhythmViewModel.openSlicerBody() {
    val sample = project.value.drums.lanes[_transport.value.selectedPad].sample ?: return
    _slicer.value = SlicerUi(sample.file)
    detectSlices()
}

internal fun RhythmViewModel.closeSlicerBody() {
    sliceJob?.cancel()
    _slicer.value = null
}

internal fun RhythmViewModel.setSliceModeBody(mode: SliceMode) {
    val s = _slicer.value ?: return
    if (mode == SliceMode.Attacks) {
        _slicer.value = if (s.mode == mode) s else s.copy(mode = mode, placed = emptyList())
        detectSlices()
    } else {
        // C18-rythme-1: a search still running has nothing left to write: stopped, « Sur les pads » comes back.
        sliceJob?.cancel()
        _slicer.value = s.copy(mode = mode, markers = Slicer.grid(s.grid), busy = false, placed = emptyList())
    }
}

internal fun RhythmViewModel.setSliceSensitivityBody(v: Float) {
    val s = _slicer.value ?: return
    _slicer.value = s.copy(sensitivity = v)
    detectSlices()
}

internal fun RhythmViewModel.setSliceGridBody(n: Int) {
    val s = _slicer.value ?: return
    _slicer.value = s.copy(grid = n, markers = Slicer.grid(n), placed = emptyList())
}

internal fun RhythmViewModel.toggleSliceMarkerBody(at: Float) = toggleSliceMarkerIn(at, 1f)

/** A touch at [at] on the wave showing [width] of the sound (less than 1: zoomed in): only a cut under the finger goes. */
internal fun RhythmViewModel.toggleSliceMarkerIn(at: Float, width: Float) {
    val s = _slicer.value ?: return
    val markers = Slicer.toggle(s.markers, at, Slicer.TOLERANCE * width)
    // A cut put by hand is remembered, one taken away is forgotten.
    _slicer.value = s.copy(markers = markers, placed = s.placed.filter { it in markers } + (markers - s.markers.toSet()))
}

/** Puts one slice per pad, from the selected pad on (one undo step). */
internal fun RhythmViewModel.applySlicesBody() {
    val s = _slicer.value ?: return
    val lane = _transport.value.selectedPad
    val source = project.value.drums.lanes[lane].sample?.takeIf { it.file == s.file } ?: return closeSlicer()
    val slices = Slicer.toPads(source, s.markers, lane)
    session.edit { p -> p.copy(drums = Slicer.apply(p.drums, slices)) }
    AppLog.add("Découpe : ${slices.size} tranches sur les pads ${lane + 1} à ${lane + slices.size}")
    pushPads()
    closeSlicer()
}

internal fun RhythmViewModel.detectSlices() {
    val s = _slicer.value ?: return
    val native = padSamples.native(s.file) ?: return
    sliceJob?.cancel()
    _slicer.value = s.copy(busy = true)
    val maxSlices = DrumPattern.PAD_COUNT - _transport.value.selectedPad
    sliceJob = viewModelScope.launch {
        kotlinx.coroutines.delay(150)  // a slider drag computes once, at the end
        val same = Slicer.sameFor(native.frames / 48_000.0)
        val onsets = withContext(Dispatchers.Default) { Slicer.attacksBeside(s.placed, maxSlices, same) { native.onsets(s.sensitivity, it).toList() } }
        val now = _slicer.value
        if (now != null && now.file == s.file && now.mode == SliceMode.Attacks) {
            _slicer.value = now.copy(markers = cutsAfterSearch(onsets, s, now, maxSlices, same), busy = false)
        }
    }
}

/** The cuts once a search has found the attacks [found]: [was] when it began, [now] as it ends, [max] at most. A cut taken away meanwhile stays away. [same]: two cuts nearer than this are the same one ([Slicer.sameFor]). */
internal fun cutsAfterSearch(found: List<Float>, was: SlicerUi, now: SlicerUi, max: Int, same: Float = SAME_CUT): List<Float> {
    val gone = was.markers.filter { it !in now.markers }
    return Slicer.withPlaced(found.filter { f -> gone.none { kotlin.math.abs(it - f) < same } }, now.placed, max, same)
}

/** Two cuts nearer than this are the same one, as in [Slicer]. */
private const val SAME_CUT = 0.002f
