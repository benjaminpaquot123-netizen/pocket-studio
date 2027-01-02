package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.export.WavExporter
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.fileWord
import com.pocketstudio.model.i18n.tr
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Export to MIDI. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** The project's notes as a MIDI file (the whole song when there is one), copied to Music. */
internal fun RhythmViewModel.exportMidiBody() {
    val app = getApplication<Application>()
    val p = project.value
    viewModelScope.launch {
        try {
            val file = withContext(Dispatchers.IO) {
                val wav = WavExporter.newFile(app, WavExporter.nameWith(com.pocketstudio.model.DefaultNames.shown(p.name), if (p.song.isNotEmpty()) fileWord("morceau") else null))
                val mid = File(wav.parentFile, wav.nameWithoutExtension + ".mid")
                mid.writeBytes(com.pocketstudio.model.MidiFile.export(p))
                mid
            }
            val music = withContext(Dispatchers.IO) { WavExporter.copyToMusic(app, file, "audio/midi") }
            // T5-ALERTE: the MIDI file is the song as it was when asked for (the WAV made before it kept its own mark: « a changé »).
            _export.value = _export.value.copy(files = listOf(file), savedInMusic = music, error = null, loudness = null, truePeakDb = null, seconds = null,
                madeFrom = ExportUi.madeHash(p), targetLufs = null, targetChoice = com.pocketstudio.model.TargetChoice.OFF)
            AppLog.add("Export MIDI : ${file.length()} octets")
        } catch (e: Exception) {
            _export.value = _export.value.copy(error = tr("Le partage MIDI a échoué : %s", e.message))
        }
    }
}
