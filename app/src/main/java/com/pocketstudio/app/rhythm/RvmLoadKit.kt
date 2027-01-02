package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.instruments.InstrumentLibrary
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.engine.Preset
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Load a kit. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * Puts a General MIDI drum kit on the 16 pads: each pad gets the kit's sound for its role
 * (kick, snare, hats…), hats in one choke group. One undo step.
 */
internal fun RhythmViewModel.loadKitBody(kit: Preset, whole: Boolean) {
    val font = soundFont
    if (font == null || _sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording) {
        android.widget.Toast.makeText(getApplication(), tr("Patiente un instant, un son est en cours de préparation."), android.widget.Toast.LENGTH_SHORT).show()
        return
    }
    _sampleTask.value = SampleTask.Busy(tr("Kit %s…", tr(kit.name)))
    kitBank = _bankId.value
    viewModelScope.launch {
        try {
            val pads = ArrayList<Pair<Int, PadSample>>()
            InstrumentLibrary.KIT_NOTES.forEachIndexed { pad, note ->
                // Rendering shares the font's reference count: main thread, one note at a time.
                val audio = font.renderNote(kit, note)
                kotlinx.coroutines.yield()
                if (audio.size < 480) return@forEachIndexed
                // Some kit samples peak above full scale: bring them to -1 dBFS.
                val peak = audio.maxOf { kotlin.math.abs(it) }
                if (peak > 0.89f) for (i in audio.indices) audio[i] *= 0.89f / peak
                val (sample, prepared) = withContext(Dispatchers.IO) {
                    padSamples.add(Pcm(audio, 1, OfflineExport.SAMPLE_RATE), com.pocketstudio.model.DefaultNames.kitPad(kit.name, pad))  // French, shown translated
                }
                padSamples.register(prepared)
                pads += pad to sample.copy(choke = if (note == 42 || note == 46) 1 else 0)
            }
            // From Rythme's « Kit ▾ »: said under the pads, with Annuler.
            if (whole) putKit(pads, tr(kit.name)) else {
                session.edit { p -> p.copy(drums = Slicer.apply(p.drums, pads)) }
                pushPads()
            }
            AppLog.add("Kit ${kit.name} : ${pads.size} sons sur les pads")
            _sampleTask.value = SampleTask.Idle
            if (NativeEngine.isAvailable) NativeEngine.triggerPad(0, 0.9f)
            if (whole) return@launch
            android.widget.Toast.makeText(
                getApplication(),
                // C18-rythme-239: the page of the pads is named as the mode shows it.
                if (simpleMode()) tr("Kit « %s » sur les pads : va dans Rythme (Annuler possible).", tr(kit.name))
                else tr("Kit « %s » sur les pads : va dans Batterie (Annuler possible).", tr(kit.name)),
                android.widget.Toast.LENGTH_LONG,
            ).show()
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: OutOfMemoryError) {
            // S10: said, and the pads are free again (the kit before is still on them).
            AppLog.add("Kit : mémoire insuffisante")
            _sampleTask.value = SampleTask.Failed(tr("Le kit n'a pas pu être chargé (%s).", tr("mémoire pleine")))
            android.widget.Toast.makeText(getApplication(), tr("Le kit n'a pas pu être chargé."), android.widget.Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            _sampleTask.value = SampleTask.Failed(tr("Le kit n'a pas pu être chargé (%s).", e.message))
            android.widget.Toast.makeText(getApplication(), tr("Le kit n'a pas pu être chargé."), android.widget.Toast.LENGTH_LONG).show()
        } finally {
            kitBank = null
            releaseUnusedFonts()
        }
    }
}
