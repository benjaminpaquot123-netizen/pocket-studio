package com.pocketstudio.app.rhythm

import android.app.Application
import android.net.Uri
import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.audio.AudioDecoder
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Load the kit of a pack. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** A downloaded pack as a kit ([com.pocketstudio.model.PackKits]): each pad's sound decoded, then all placed at once. */
internal fun RhythmViewModel.loadPackKit(m: com.pocketstudio.model.PackManifest) {
    if (_sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording) {
        _notice.value = tr("Patiente un instant, un son est en cours de préparation.")
        return
    }
    _sampleTask.value = SampleTask.Busy(tr("Kit %s…", m.name))
    viewModelScope.launch {
        try {
            val app = getApplication<Application>()
            val pads = ArrayList<Pair<Int, PadSample>>()
            for ((lane, sound) in com.pocketstudio.model.PackKits.sounds(m)) {
                val pcm = withContext(Dispatchers.IO) {
                    // A file that cannot be read is skipped; the memory gone short ends the kit (S10).
                    try {
                        com.pocketstudio.app.audio.AudioDecoder.decode(app, Uri.fromFile(com.pocketstudio.app.library.PackStore.file(app, m.id, sound)))
                    } catch (e: Exception) {
                        null
                    }
                } ?: continue
                val (sample, prepared) = withContext(Dispatchers.IO) { padSamples.add(pcm.withoutTail(), com.pocketstudio.model.DefaultNames.kitPad(m.name, lane)) }
                padSamples.register(prepared)
                // The two hats cut each other, as on a drum machine.
                pads += lane to sample.copy(choke = if (lane == 5 || lane == 6) 1 else 0)
            }
            if (pads.isEmpty()) {
                _sampleTask.value = SampleTask.Failed(tr("Ce pack n'a pas pu être lu."))
                return@launch
            }
            putKit(pads, m.name)
            AppLog.add("Kit du pack ${m.id} : ${pads.size} sons sur les pads")
            _sampleTask.value = SampleTask.Idle
            if (NativeEngine.isAvailable) NativeEngine.triggerPad(0, 0.9f)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: OutOfMemoryError) {
            // S10: said, and the pads are free again (the kit before is still on them).
            AppLog.add("Kit : mémoire insuffisante")
            _sampleTask.value = SampleTask.Failed(tr("Le kit n'a pas pu être chargé (%s).", tr("mémoire pleine")))
        } catch (e: Exception) {
            _sampleTask.value = SampleTask.Failed(tr("Le kit n'a pas pu être chargé (%s).", e.message))
        }
    }
}
