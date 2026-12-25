package com.pocketstudio.app.rhythm

import android.app.Application
import android.net.Uri
import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.audio.AudioDecoder
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.AUDIO_EXTENSIONS
import com.pocketstudio.app.rhythm.RhythmViewModel.UserMessage
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.i18n.tr
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Import a pack of sounds. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * A sample pack: the audio files of a folder (by name) go onto the pads from the selected
 * one on, one undo step. Files that cannot be read are skipped.
 */
internal fun RhythmViewModel.importFolderBody(tree: Uri) = importPack(tr("Lecture du dossier…"), tr("Aucun son dans ce dossier (MP3, WAV, FLAC, M4A, OGG).")) { app, max ->
    audioFilesIn(app, tree).take(max)
}

/** A sample pack as a .zip: its audio files (any folder inside) go onto the pads in name order. */
internal fun RhythmViewModel.importZipBody(zip: Uri) = importPack(tr("Ouverture du pack…"), tr("Aucun son dans ce .zip (MP3, WAV, FLAC, M4A, OGG).")) { app, max ->
    val dir = File(app.cacheDir, "zip-pack")
    val stream = app.contentResolver.openInputStream(zip) ?: throw UserMessage(tr("Le .zip n'a pas pu être ouvert."))
    try {
        stream.use { ZipPack.extractAudio(it, dir, max, AUDIO_EXTENSIONS) }.map { (file, name) -> Uri.fromFile(file) to name }
    } catch (e: ZipPack.TooBigException) {
        throw UserMessage(tr("Ce pack est trop gros (plus de 256 Mo de sons)."))
    } catch (e: java.util.zip.ZipException) {
        throw UserMessage(tr("Ce fichier n'est pas un .zip lisible."))
    }
}

/**
 * Sounds of a pack go onto the pads from the selected one on, one undo step. Files that cannot
 * be read are skipped.
 */
internal fun RhythmViewModel.importPack(busy: String, empty: String, list: (Application, Int) -> List<Pair<Uri, String>>) {
    if (_sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording) return
    val first = _transport.value.selectedPad
    val app = getApplication<Application>()
    _sampleTask.value = SampleTask.Busy(busy)
    viewModelScope.launch {
        try {
            val files = withContext(Dispatchers.IO) { list(app, DrumPattern.PAD_COUNT - first) }
            if (files.isEmpty()) throw UserMessage(empty)
            val added = ArrayList<Pair<Int, PadSample>>()
            files.forEachIndexed { i, (uri, name) ->
                _sampleTask.value = SampleTask.Busy(tr("Import %1\$d/%2\$d : %3\$s", i + 1, files.size, name))
                val result = withContext(Dispatchers.IO) {
                    runCatching { padSamples.add(AudioDecoder.decode(app, uri), PadSamples.nameFrom(name)) }.getOrNull()
                }
                if (result != null) {
                    padSamples.register(result.second)
                    added += (first + i) to result.first
                }
            }
            session.edit { p -> p.copy(drums = Slicer.apply(p.drums, added)) }
            pushPads()
            AppLog.add("Pack : ${added.size}/${files.size} sons sur les pads ${first + 1}…")
            _sampleTask.value = if (added.size == files.size) SampleTask.Idle
            else SampleTask.Failed(tr("%d fichier(s) illisible(s) ignoré(s).", files.size - added.size))
        } catch (e: UserMessage) {
            _sampleTask.value = SampleTask.Failed(e.message!!)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            _sampleTask.value = SampleTask.Failed(tr("Le pack n'a pas pu être lu (%s).", e.message))
        } finally {
            withContext(kotlinx.coroutines.NonCancellable + Dispatchers.IO) { File(app.cacheDir, "zip-pack").deleteRecursively() }
        }
    }
}

internal fun RhythmViewModel.audioFilesIn(app: Application, tree: Uri): List<Pair<Uri, String>> {
    val children = android.provider.DocumentsContract.buildChildDocumentsUriUsingTree(
        tree, android.provider.DocumentsContract.getTreeDocumentId(tree),
    )
    val cols = arrayOf(
        android.provider.DocumentsContract.Document.COLUMN_DOCUMENT_ID,
        android.provider.DocumentsContract.Document.COLUMN_DISPLAY_NAME,
        android.provider.DocumentsContract.Document.COLUMN_MIME_TYPE,
    )
    val out = ArrayList<Pair<Uri, String>>()
    app.contentResolver.query(children, cols, null, null, null)?.use { c ->
        while (c.moveToNext()) {
            val name = c.getString(1) ?: continue
            val mime = c.getString(2) ?: ""
            val audio = mime.startsWith("audio/") || name.substringAfterLast('.').lowercase() in AUDIO_EXTENSIONS
            if (audio) out += android.provider.DocumentsContract.buildDocumentUriUsingTree(tree, c.getString(0)) to name
        }
    }
    return out.sortedBy { it.second.lowercase() }
}
