package com.pocketstudio.app.export

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import android.provider.MediaStore
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.ScaledAlertDialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlin.math.roundToInt

/**
 * Audit ultra round 3 (n° 11, seat A d 45): « Mes fichiers » (« Mes exports » until the owner's answer 1A), the files the
 * app copied into the phone's shared folders (the app sees its own copies there without any permission), newest first,
 * each to send again. Before, the only trace of an export was the card's « Sauvegardé dans… » line, gone with the next export.
 *
 * T5-ZIP (recette tel-03): the sounds are in Musique › BenStudio, and so were the only files listed; a project's .zip
 * (Documents › BenStudio: Android's Music collection takes sound only) and a video (Films › BenStudio) are listed too.
 */
data class MyExport(val name: String, val uri: Uri, val bytes: Long, val addedSeconds: Long, val mime: String?, val kind: Kind = Kind.Sound,
    /** V1-193: the part of the song a video is about (« 6. Refrain ») and how long it lasts; null: not known. */
    val part: String? = null, val seconds: Double? = null,
) {
    enum class Kind { Sound, Video, Project }
}

object MyExports {
    /** Every file the app put in the shared folders (sounds, videos, projects' .zip), newest first. Blocking: off the main thread. */
    fun list(context: Context): List<MyExport> = (
        query(context, MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, WavExporter.MUSIC_FOLDER, MyExport.Kind.Sound) +
            query(context, com.pocketstudio.app.export.video.VideoExportViewModel.MOVIES_COLLECTION, com.pocketstudio.app.export.video.VideoExportViewModel.MOVIES_FOLDER, MyExport.Kind.Video) +
            // Documents › BenStudio also holds the exports' text reports: only the projects are files to send again.
            query(context, WavExporter.DOCUMENTS_COLLECTION, WavExporter.DOCUMENTS_FOLDER, MyExport.Kind.Project).filter { it.name.endsWith(".zip", ignoreCase = true) }
        ).sortedByDescending { it.addedSeconds }

    /** V1-193: keeps what the video [name] is about: Android's index knows its length at best, never its part. */
    fun noteVideo(context: Context, name: String, part: String, seconds: Double) =
        notes(context).edit().putString(name, "$seconds|$part").apply()

    private fun notes(context: Context) = context.getSharedPreferences("my_videos", Context.MODE_PRIVATE)

    private fun query(context: Context, collection: Uri, folder: String, kind: MyExport.Kind): List<MyExport> =
        if (kind != MyExport.Kind.Video) read(context, collection, folder, kind).getOrDefault(emptyList())
        // V1-193: a video's length comes from Android's index (an index without that column: the list alone).
        else read(context, collection, folder, kind, MediaStore.Video.VideoColumns.DURATION)
            .recoverCatching { read(context, collection, folder, kind).getOrThrow() }.getOrDefault(emptyList())

    private fun read(context: Context, collection: Uri, folder: String, kind: MyExport.Kind, vararg more: String): Result<List<MyExport>> = runCatching {
        val notes = notes(context)
        val columns = arrayOf(
            MediaStore.MediaColumns._ID, MediaStore.MediaColumns.DISPLAY_NAME, MediaStore.MediaColumns.SIZE,
            MediaStore.MediaColumns.DATE_ADDED, MediaStore.MediaColumns.MIME_TYPE, *more,
        )
        context.contentResolver.query(
            collection, columns, "${MediaStore.MediaColumns.RELATIVE_PATH} LIKE ?", arrayOf("$folder%"),
            "${MediaStore.MediaColumns.DATE_ADDED} DESC",
        )?.use { c ->
            buildList {
                while (c.moveToNext()) {
                    val id = c.getLong(0)
                    val uri = android.content.ContentUris.withAppendedId(collection, id)
                    val name = c.getString(1) ?: ""
                    val note = if (kind == MyExport.Kind.Video) notes.getString(name, null)?.split("|", limit = 2) else null
                    val indexed = if (more.isEmpty() || c.isNull(5)) null else (c.getLong(5) / 1000.0).takeIf { it > 0 }
                    add(MyExport(name, uri, bytesOf(context, uri, c.getLong(2)), c.getLong(3), c.getString(4), kind,
                        part = note?.getOrNull(1)?.takeIf { it.isNotEmpty() }, seconds = note?.firstOrNull()?.toDoubleOrNull() ?: indexed))
                }
            }
        }.orEmpty()
    }

    /**
     * Tour 12, P-g14: the file's own size. Android's index can hold no SIZE yet for a file the app just wrote
     * (a 69 MB WAV read « 1 Ko »): the file itself is measured, the index's value kept when it cannot be opened.
     */
    private fun bytesOf(context: Context, uri: Uri, indexed: Long): Long =
        runCatching { context.contentResolver.openFileDescriptor(uri, "r")?.use { it.statSize } }.getOrNull()
            ?.takeIf { it > 0 } ?: indexed

    /** « 5 nov. 2026 10:02 · 1,2 Mo ». */
    fun detail(e: MyExport): String {
        val date = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
            .withLocale(com.pocketstudio.model.i18n.I18n.lang.locale)
            .format(Instant.ofEpochSecond(e.addedSeconds).atZone(ZoneId.systemDefault()))
        val mb = e.bytes / 1_048_576.0
        val size = if (mb >= 1) tr("%s Mo", String.format(com.pocketstudio.model.i18n.I18n.lang.locale, "%.1f", mb)) else tr("%d Ko", (e.bytes / 1024).coerceAtLeast(1))
        return "${wholeName(date)} · ${wholeName(size)}"
    }

    /**
     * Sends [e] again through Android's share menu; false when it could not open. Lot F30, DIALOG-26: the file goes with
     * its own name (the send's title and its clip's label), never the phone's index number at the end of its address
     * (« · 2 »); the menu says « le fichier », a .mid or a .zip being no song to listen to.
     */
    fun share(context: Context, e: MyExport): Boolean = runCatching {
        val send = Intent(Intent.ACTION_SEND).putExtra(Intent.EXTRA_STREAM, e.uri).apply {
            type = e.mime ?: when (e.kind) { MyExport.Kind.Sound -> "audio/*"; MyExport.Kind.Video -> "video/mp4"; MyExport.Kind.Project -> "application/zip" }
            putExtra(Intent.EXTRA_TITLE, e.name)
            clipData = android.content.ClipData(e.name, arrayOf(type ?: "*/*"), android.content.ClipData.Item(e.uri))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(send, chooserTitle(tr("Partager le fichier"), listOf(e.name))).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }.isSuccess

    /** Where these files are on the device, for the list's first line and its « ? ». */
    fun where(): String =
        tr("Les sons sont dans Musique › BenStudio, les vidéos dans Films › BenStudio, les .zip dans Documents › BenStudio, sur cet appareil. Les plus récents d'abord.")

    /** DIALOG-136: how to send one of these files again and how to delete it (the app itself deletes none), for the « ? ». */
    fun resendOrDelete(): String =
        tr("Partager de nouveau un fichier : « Partager » sur sa ligne. Le supprimer : ouvre l'appli Fichiers de ton appareil, va dans son dossier, appuie longtemps sur le fichier, puis « Supprimer ».")
}

/**
 * « Mes fichiers » as a line that opens the list ([tag]). Chantier 1 of the hands-on audit (G2, recette tel-03: « ressemble
 * à une simple phrase »), chantier 2 (G3): the shared [com.pocketstudio.ui.LinkRow], a folder before it, the chevron after.
 */
@Composable
fun MyExportsButton(tag: String, modifier: Modifier = Modifier, /** Its name alone (little room); what it is for stays in its « ? ». */ compact: Boolean = false) {
    var open by rememberSaveable { mutableStateOf(false) }
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        com.pocketstudio.ui.LinkRow(
            tr("Mes fichiers"), onClick = { open = true }, modifier = Modifier.weight(1f).testTag(tag), icon = Icons.Filled.Folder,
            subtitle = if (compact) null else tr("Retrouver et partager : M4A, WAV, vidéo, .zip"),
        )
        // Round 3 integration: where these files are, in its « ? ».
        com.pocketstudio.ui.HelpDot(
            com.pocketstudio.ui.Help(tr("Mes fichiers"), tr("Retrouver et partager : M4A, WAV, vidéo, .zip") + "\n" + MyExports.where() + "\n" + MyExports.resendOrDelete()), about = listOf(tag),
        )
    }
    if (open) MyExportsDialog { open = false }
}

/** How often an open « Mes fichiers » reads the list again (F09, SEA-65). */
internal const val MY_FILES_REREAD_MS = 2_000L

/**
 * The list of [MyExports], each with « Renvoyer ». [shown]: the files to show (previews and captures); null: [read] from
 * the device (off the main thread), a sign of waiting meanwhile.
 */
@Composable
fun MyExportsDialog(
    shown: List<MyExport>? = null,
    read: suspend (Context) -> List<MyExport> = { c -> withContext(Dispatchers.IO) { MyExports.list(c) } },
    close: () -> Unit,
) {
    val context = LocalContext.current
    var items by remember { mutableStateOf(shown) }
    // Lot coquille3 (control seat Cq3, portal of batch 8): the list read off the main thread is written on the main thread.
    // Where the effect resumes on the reading thread (seen in the tests' clock), a write from there never reached the
    // screen: « Chargement de la liste… » for good.
    // F09, SEA-65 (seat tour-5 C d #83): a file exported just before may not be indexed yet when the window opens: the
    // list is read again every [MY_FILES_REREAD_MS] while it stays open (« Rien ici » never stays once the file is there).
    LaunchedEffect(Unit) {
        if (shown == null) while (true) {
            val read = read(context)
            withContext(Dispatchers.Main) { if (read != items) items = read }
            kotlinx.coroutines.delay(MY_FILES_REREAD_MS)
        }
    }
    // T17-101: a sound is heard here before it is sent; closing the window or leaving the app stops it.
    val ear = remember { FileEar(context) }
    DisposableEffect(ear) { onDispose { ear.stop() } }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { ear.stop() }
    ScaledAlertDialog(
        onDismissRequest = close,
        title = { Text(tr("Mes fichiers")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.testTag("my_exports")) {
                val list = items
                when {
                    // Being read: a sign of waiting and where the files are, meanwhile (never an empty window). Tour 6, U22
                    // (seat A c #27): the place alone read as « nothing, not even "no file" ».
                    list == null -> {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.testTag("my_exports_wait")) {
                            CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = Neon.Cyan)
                            Text(tr("Chargement de la liste…"), style = MaterialTheme.typography.bodyMedium, color = Neon.TextSecondary,
                                modifier = Modifier.padding(start = 8.dp))
                        }
                        Text(MyExports.where(), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
                    }
                    // G2: never « aucun export… Partager en crée un » to someone who has just shared.
                    list.isEmpty() -> Text(tr("Rien ici pour l'instant. Tout ce que tu partages s'ajoute ici : les sons dans Musique › BenStudio, les vidéos dans Films › BenStudio, les .zip dans Documents › BenStudio, sur cet appareil."), modifier = Modifier.testTag("my_exports_empty"))
                    else -> {
                        Text(MyExports.where(), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
                        ear.failed?.let { why -> Text(tr("L'écoute n'a pas pu démarrer.") + " " + why, style = MaterialTheme.typography.bodyMedium, color = Neon.Amber,
                            modifier = Modifier.testTag("my_exports_listen_failed")) }
                        MyExportsList(list, listen = { ear.toggle(it.uri) }, playing = ear.playing) { ear.stop(); MyExports.share(context, it) }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = close, modifier = Modifier.testTag("my_exports_close")) { Text(tr("Fermer")) } },
    )
}

/** T17-101: plays one file of the phone at a time, on its own (Android's player, not the engine). Main thread. */
private class FileEar(private val context: Context) {
    /** The file being heard. */
    var playing by mutableStateOf<Uri?>(null)
        private set
    /** The last file asked for could not be played: why (V2-414); null when it plays. */
    var failed by mutableStateOf<String?>(null)
        private set
    private var player: MediaPlayer? = null
    private val sound = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()
    // The song playing in the app, or another app's music, stops for it; it stops when they start.
    private val audio = context.getSystemService(AudioManager::class.java)
    private val focus = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT).setAudioAttributes(sound)
        .setOnAudioFocusChangeListener { if (it == AudioManager.AUDIOFOCUS_LOSS || it == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) stop() }
        .build()
    // Headphones pulled out: never on aloud (as the song, PlaybackService).
    private val noisy = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == AudioManager.ACTION_AUDIO_BECOMING_NOISY) stop()
        }
    }

    fun toggle(uri: Uri) {
        val same = playing == uri
        stop()
        if (!same) play(uri)
    }

    private fun play(uri: Uri) {
        // A call holds the sound: nothing plays over it.
        if (audio?.requestAudioFocus(focus) != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
            failed = tr("Un appel ou une autre appli utilise le son : réessaie après.")
            return
        }
        val p = MediaPlayer()
        player = p
        playing = uri
        ContextCompat.registerReceiver(context, noisy, IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY), ContextCompat.RECEIVER_NOT_EXPORTED)
        runCatching {
            p.setAudioAttributes(sound)
            p.setOnPreparedListener { it.start() }
            p.setOnCompletionListener { stop() }
            p.setOnErrorListener { _, _, _ -> stop(); failed = whyUnread(uri); true }
            p.setDataSource(context, uri)
            p.prepareAsync()
        }.onFailure { stop(); failed = whyUnread(uri) }
    }

    /** V2-414: the player never says a file is gone (Android hides why it could not open it): asked of the file itself. */
    private fun whyUnread(uri: Uri): String = try {
        context.contentResolver.openAssetFileDescriptor(uri, "r")?.close()
        tr("Son illisible.")
    } catch (_: java.io.FileNotFoundException) {
        tr("Ce fichier n'est plus sur le téléphone.")
    } catch (_: Exception) {
        tr("Son illisible.")
    }

    fun stop() {
        failed = null
        playing = null
        player?.release() ?: return
        player = null
        context.unregisterReceiver(noisy)
        audio?.abandonAudioFocusRequest(focus)
    }
}

/** The files, newest first: the name (two lines at most, its extension in sight), its date and size, what it is when not a sound, « Renvoyer ». */
@Composable
internal fun MyExportsList(
    list: List<MyExport>,
    /** Plays a sound, or stops it when it is [playing]; null: no such button. */
    listen: ((MyExport) -> Unit)? = null,
    playing: Uri? = null,
    send: (MyExport) -> Unit,
) {
    // Tour 6, R14: the name's room beside « Renvoyer »: 16 figures of its font (a name's word or two a line); less (a long
    // word for « Renvoyer », the phone's font at 200 %), « Renvoyer » goes under the name and the name gets the whole width.
    val measurer = rememberTextMeasurer()
    val style = MaterialTheme.typography.bodyMedium
    val nameRoom = remember(measurer, style) { measurer.measure("0".repeat(16), style, softWrap = false, maxLines = 1).size.width }
    val marks = remember(list) { versionMarks(list) }
    LazyColumn(Modifier.heightIn(max = 360.dp)) {
        items(list, key = { it.uri.toString() }) { e ->
            FileRow(
                nameRoom,
                name = {
                    Column {
                        FileName(e.name, style = style)
                        val kind = when (e.kind) { MyExport.Kind.Sound -> null; MyExport.Kind.Video -> tr("vidéo"); MyExport.Kind.Project -> tr("morceau") }
                        val version = when (marks[e.uri]) { VersionMark.Latest -> tr("dernière version"); VersionMark.Older -> tr("version d'avant"); null -> null }
                        Text(listOfNotNull(kind, e.part?.let(::wholeName), e.seconds?.let { shareClock(it.roundToInt()) }, version, MyExports.detail(e)).joinToString(" · "), style = MaterialTheme.typography.bodySmall,
                            color = Neon.TextSecondary, modifier = Modifier.testTag("my_export_detail"))
                    }
                },
                send = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (listen != null && e.kind == MyExport.Kind.Sound) IconButton(onClick = { listen(e) }, modifier = Modifier.size(48.dp).testTag("my_export_listen")) {
                            val on = playing == e.uri
                            Icon(if (on) Icons.Filled.Stop else Icons.Filled.PlayArrow, contentDescription = if (on) tr("Arrêter") else tr("Écouter"), tint = Neon.Cyan)
                        }
                        TextButton(onClick = { send(e) }, modifier = Modifier.heightIn(min = 48.dp).testTag("my_export_send")) { Text(tr("Partager")) }
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).testTag("my_export"),
            )
        }
    }
}

/** Lot F30, SEA-57: where a song was sent more than once, its newest file and the ones made before. */
internal enum class VersionMark { Latest, Older }

/**
 * Lot F30, SEA-57 (« aucune marque de version »): the files of one song in one format (the same name once its export time
 * « -20261108-103000 » and Android's « (1) » are set aside, the same extension) are its versions: the newest is
 * « dernière version », the others « version d'avant » (made before a change). A file alone has no mark.
 * V1-193: videos of two parts, or of two lengths, are not versions of one another.
 */
internal fun versionMarks(list: List<MyExport>): Map<Uri, VersionMark> =
    list.groupBy { Triple(versionKey(it.name), it.part, it.seconds?.roundToInt()) }.values.filter { it.size > 1 }.flatMap { same ->
        val newest = same.maxBy { it.addedSeconds }
        same.map { it.uri to if (it === newest) VersionMark.Latest else VersionMark.Older }
    }.toMap()

private fun versionKey(name: String): String {
    val dot = name.lastIndexOf('.')
    val (stem, ext) = if (dot > 0) name.substring(0, dot) to name.substring(dot + 1) else name to ""
    val song = stem.replace(Regex("\\s*\\(\\d+\\)$"), "").replace(Regex("-\\d{8}-\\d{6}$"), "").trim()
    return song.lowercase() + "." + ext.lowercase()
}

/** [name] beside [send] (centred) when [nameRoom] pixels are left to it, else above it, [send] at the end. */
@Composable
private fun FileRow(nameRoom: Int, name: @Composable () -> Unit, send: @Composable () -> Unit, modifier: Modifier = Modifier) {
    Layout(contents = listOf(name, send), modifier = modifier) { (names, sends), constraints ->
        val width = constraints.maxWidth
        val button = sends.first().measure(constraints.copy(minWidth = 0, minHeight = 0))
        if (width - button.width >= nameRoom) {
            val text = names.first().measure(Constraints.fixedWidth(width - button.width))
            val height = maxOf(text.height, button.height)
            layout(width, height) {
                text.placeRelative(0, (height - text.height) / 2)
                button.placeRelative(width - button.width, (height - button.height) / 2)
            }
        } else {
            val text = names.first().measure(Constraints.fixedWidth(width))
            layout(width, text.height + button.height) {
                text.placeRelative(0, 0)
                button.placeRelative(width - button.width, text.height)
            }
        }
    }
}

/**
 * Tour 6, R14 (seats A c #43, E b #16): a file's name on two lines at most, its words whole and its end in sight (.wav,
 * .m4a, .zip, .mp4 say which file it is). Compose broke a name with no spaces anywhere (« pocketstudio.z / ip ») and its
 * closing « … » hid the extension (« …21361… »): the lines are cut here instead, between the name's words (after « - »,
 * « _ » or a space, before a « . »), and when two lines are not enough, the second ends with « … » and the extension
 * (« Jump-up-DnB-bootleg- / Mehdi-morceau-club….wav »). TalkBack reads the whole name.
 */
@Composable
internal fun FileName(name: String, modifier: Modifier = Modifier, style: TextStyle = MaterialTheme.typography.bodyMedium) {
    val measurer = rememberTextMeasurer()
    // Each line in the name's own direction (its first letter's), whatever the interface's: a Latin name's second line
    // in Arabic read « zip….20261108 », its first « -Nuit-sur-la-ville ».
    val own = remember(name, style) { style.copy(textDirection = if (startsRightToLeft(name)) TextDirection.Rtl else TextDirection.Ltr) }
    BoxWithConstraints(modifier) {
        val room = constraints.maxWidth
        val shown = remember(name, room, own, measurer) {
            if (!constraints.hasBoundedWidth) name
            else fileNameLines(name) { measurer.measure(it, own, softWrap = false, maxLines = 1).size.width <= room }
        }
        Text(shown, style = own, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.semantics { contentDescription = name })
    }
}

/** [text]'s first letter that has a direction is written right to left (Arabic, Hebrew). */
private fun startsRightToLeft(text: String): Boolean = text.firstNotNullOfOrNull { c ->
    when (Character.getDirectionality(c)) {
        Character.DIRECTIONALITY_LEFT_TO_RIGHT -> false
        Character.DIRECTIONALITY_RIGHT_TO_LEFT, Character.DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC -> true
        else -> null
    }
} ?: false

/**
 * [name] on two lines at most, each one [fits]: whole on one line, else broken at its last break that fits (after « - »,
 * « _ » or a space, before a « . »; between letters only when no break fits), else its second line shortened: its start,
 * « … » and the extension.
 */
internal fun fileNameLines(name: String, fits: (String) -> Boolean): String {
    if (name.isEmpty() || fits(name)) return name
    // The longest start of [s] that fits once [then] is added: up to one of its breaks, else as many letters as fit.
    fun start(s: String, then: String): String {
        val breaks = (1 until s.length).filter { s[it - 1] in BREAK_AFTER || s[it] == '.' }
        breaks.lastOrNull { fits(s.substring(0, it).trimEnd() + then) }?.let { return s.substring(0, it).trimEnd() }
        var lo = 0
        var hi = s.length
        while (lo < hi) { val mid = (lo + hi + 1) / 2; if (fits(s.substring(0, mid) + then)) lo = mid else hi = mid - 1 }
        return s.substring(0, lo)
    }
    val first = start(name, "").ifEmpty { name.take(1) }
    val rest = name.substring(first.length).trimStart()
    if (fits(rest)) return "$first\n$rest"
    val dot = rest.lastIndexOf('.')
    val extension = if (dot > 0 && rest.length - dot in 2..6) rest.substring(dot) else ""
    val tail = "…$extension"
    return "$first\n" + start(rest.dropLast(extension.length), tail).trimEnd(*BREAK_AFTER.toCharArray()) + tail
}

private const val BREAK_AFTER = "-_ "
