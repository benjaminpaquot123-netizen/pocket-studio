package com.pocketstudio.app.rhythm

import android.app.Application
import android.net.Uri
import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.audio.AudioDecoder
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.report.isStorageFull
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
internal fun RhythmViewModel.importFolderBody(tree: Uri) = importPack(tr("Lecture du dossier…"), tr("Aucun son dans ce dossier (MP3, WAV, FLAC, M4A, OGG).")) { app, max, total ->
    audioFilesIn(app, tree).also { total(it.size) }.take(max)
}

/** A sample pack as a .zip: its audio files (any folder inside) go onto the pads in name order. */
internal fun RhythmViewModel.importZipBody(zip: Uri) = importPack(tr("Ouverture du pack…"), tr("Aucun son dans ce .zip (MP3, WAV, FLAC, M4A, OGG).")) { app, max, total ->
    val dir = File(app.cacheDir, "zip-pack")
    val stream = app.contentResolver.openInputStream(zip) ?: throw UserMessage(tr("Le .zip n'a pas pu être ouvert."))
    try {
        stream.use { ZipPack.extractAudio(it, dir, max, AUDIO_EXTENSIONS, total) }.map { (file, name) -> Uri.fromFile(file) to name }
    } catch (e: ZipPack.TooBigException) {
        throw UserMessage(
            e.sound?.let { tr("« %s » dépasse 64 Mo : retire ce son du pack, puis réessaie.", it) }
                ?: tr("Ce pack est trop gros (plus de 256 Mo de sons)."),
        )
    } catch (e: java.util.zip.ZipException) {
        throw UserMessage(tr("Ce fichier n'est pas un .zip lisible."))
    }
}

/**
 * Sounds of a pack go onto the pads from the selected one on, one undo step. Files that cannot
 * be read are skipped, and said; so are the sounds left without a pad (C18-rythme-290: [list] tells how many it found).
 */
internal fun RhythmViewModel.importPack(busy: String, empty: String, list: (Application, Int, total: (Int) -> Unit) -> List<Pair<Uri, String>>) {
    if (_sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording) {
        _notice.value = tr("Patiente un instant, un son est en cours de préparation.")
        return
    }
    val first = _transport.value.selectedPad
    val app = getApplication<Application>()
    _sampleTask.value = SampleTask.Busy(busy)
    viewModelScope.launch {
        try {
            var total = 0
            val files = withContext(Dispatchers.IO) { list(app, DrumPattern.PAD_COUNT - first) { total = it } }
            if (files.isEmpty()) throw UserMessage(empty)
            val added = ArrayList<Pair<Int, PadSample>>()
            var unreadable = 0
            val cut = ArrayList<String>()
            // C18-rythme-6: the phone or its memory is full. What went in stays on its pads, and that reason is said.
            var stopped: String? = null
            for ((i, file) in files.withIndex()) {
                val (uri, name) = file
                _sampleTask.value = SampleTask.Busy(tr("Import %1\$d/%2\$d : %3\$s", i + 1, files.size, name))
                try {
                    val pcm = withContext(Dispatchers.IO) {
                        try {
                            AudioDecoder.decode(app, uri)
                        } catch (e: Exception) {
                            null
                        }
                    }
                    if (pcm == null) {
                        unreadable++
                        continue
                    }
                    val (sample, prepared) = withContext(Dispatchers.IO) { padSamples.add(pcm, PadSamples.nameFrom(name)) }
                    padSamples.register(prepared)
                    added += (first + i) to sample
                    if (isFileCut(pcm)) cut += sample.name
                } catch (e: java.io.IOException) {
                    stopped = failedWords(e)
                    break
                } catch (e: OutOfMemoryError) {
                    stopped = tr("Pas assez de mémoire pour ce son : essaie plus court.")
                    break
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (e: Exception) {
                    unreadable++  // Decoded, but the engine refuses it: left out alone, the others go on.
                }
            }
            if (added.isNotEmpty()) {
                session.edit { p -> p.copy(drums = Slicer.apply(p.drums, added)) }
                pushPads()
            }
            AppLog.add("Pack : ${added.size}/${files.size} sons sur les pads ${first + 1}…")
            val left = total - files.size
            val missed = total - added.size - unreadable
            val said = listOfNotNull(
                stopped,
                if (stopped != null && missed > 0) tr("Sons du pack qui ne sont pas sur les pads : %d.", missed) else null,
                if (unreadable > 0) tr("%d fichier(s) illisible(s) ignoré(s).", unreadable) else null,
                if (stopped == null && left > 0) tr("Pas assez de pads pour tout le pack. Sons laissés de côté : %d.", left) else null,
                if (cut.isNotEmpty()) tr("Plus de %1\$d minutes : seul le début est gardé (%2\$s).", (AudioDecoder.MAX_SECONDS / 60).toInt(), cut.joinToString(", ")) else null,
            )
            _sampleTask.value = if (said.isEmpty()) SampleTask.Idle else SampleTask.Failed(said.joinToString(" "))
        } catch (e: UserMessage) {
            _sampleTask.value = SampleTask.Failed(e.message!!)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: OutOfMemoryError) {
            _sampleTask.value = SampleTask.Failed(tr("Le pack n'a pas pu être lu (%s).", tr("mémoire pleine")))
        } catch (e: Exception) {
            // C18-rythme-6: no room to open the archive: the same words as for one sound.
            _sampleTask.value = SampleTask.Failed(if (e.isStorageFull()) failedWords(e) else tr("Le pack n'a pas pu être lu (%s).", e.message))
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
    return out.sortedWith(compareBy(PackOrder) { it.second })
}
