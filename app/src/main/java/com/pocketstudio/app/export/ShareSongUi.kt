package com.pocketstudio.app.export

import com.pocketstudio.ui.ScaledAlertDialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.pocketstudio.app.rhythm.ExportUi
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.ui.Neon
import com.pocketstudio.model.i18n.tr

/**
 * The song being shared, wherever « Partager » was touched (« Prêt à partager ? » asks the name
 * and the format first): the export's progress, then Android's share sheet. [wav]: the song goes
 * out as a WAV (no compression step to announce).
 */
@Composable
fun ShareSongProgress(rhythmVm: RhythmViewModel, wav: Boolean = false, simple: Boolean = false) {
    val context = LocalContext.current
    val export by rhythmVm.export.collectAsStateWithLifecycle()
    val lifecycle = androidx.lifecycle.compose.LocalLifecycleOwner.current.lifecycle
    // Audit ultra round 1 (n° 15): what was shared, in numbers, waiting under the share menu (null: nothing to say).
    var done by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf<List<String>?>(null) }
    // Tour 7 lot 5 D2: the files under the menu, and whether the app came back on screen since (then, no app picked: « Pas envoyé »).
    var names by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf<List<String>>(emptyList()) }
    var paths by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf<List<String>>(emptyList()) }
    // C18-fichiers-38: whether the files' copy went to the phone's Musique folder: only then are they in « Mes fichiers ».
    var copied by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(true) }
    var returned by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
    var away by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    val picked by ShareSent.picked.collectAsStateWithLifecycle()
    androidx.compose.runtime.DisposableEffect(lifecycle) {
        val watch = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_PAUSE && done != null) away = true
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME && away) { away = false; returned = true }
        }
        lifecycle.addObserver(watch)
        onDispose { lifecycle.removeObserver(watch) }
    }
    val again = rememberFileShare(tr("Partager mon morceau"), tr("Refaire l'export")) { rhythmVm.shareSong(rhythmVm.export.value.format) }
    LaunchedEffect(rhythmVm, lifecycle) {
        shareWhileShown(lifecycle, rhythmVm.shareRequests) { files ->
            com.pocketstudio.app.report.AppLog.add("Partage : ${files.size} fichier(s) reçus par la fenêtre de partage")
            // The song is exported: Android's share sheet opens (the Guide's card is ticked once an app is picked, below).
            val opened = again(files)
            if (!opened) com.pocketstudio.app.report.AppLog.add("Partage : le menu de partage d'Android n'a pas pu s'ouvrir")
            if (opened) {
                // Remix testers (Mehdi): the share ended with no word from the app; the file is said ready, and where its copy is,
                // and (audit ultra round 1) its loudness, peak, format, length and target, seen when the share menu closes.
                val now = rhythmVm.export.value
                done = listOf(shareReadyText(files, now.savedInMusic)) + shareReportLines(now, simple)
                names = files.map { it.name }
                paths = files.map { it.path }
                copied = now.savedInMusic
                returned = false
            }
        }
    }
    // G5, SHARE-1: the Guide's « Prêt à partager ? » is decided (« C'est partagé ») only once an app was picked in the
    // share menu this window opened; a menu closed with no app picked (cancelled) leaves it open.
    LaunchedEffect(picked, names) {
        // The flow itself, not the collected state: that can still hold an earlier share's pick for one frame.
        if (picked && ShareSent.picked.value && names.isNotEmpty()) rhythmVm.guide.markDone("share.ready", "keep")
    }
    // Chantier 1 (G2, recette tel-03: « bloqué » after the share): « C'est prêt » leads to the file's place.
    var files by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
    if (export.sharing) ShareProgressDialog(export, cancel = rhythmVm::cancelExport, dismiss = rhythmVm::dismissShare, wav = wav)
    else done?.let { lines ->
        val (title, said) = shareBack(lines, names, returned, picked, copied)
        ShareBilanDialog(said, dismiss = { done = null }, seeFiles = if (copied) ({ done = null; files = true }) else null, title = title,
            // Not copied: the share menu is the only way to keep the file, so the window opens it again.
            shareAgain = if (copied) null else ({ if (again(paths.map { java.io.File(it) })) returned = false }))
    }
    if (files) MyExportsDialog { files = false }
}

/** Android's share menu did not open on files that are there: said, never a button that does nothing. */
internal fun shareMenuFailed(context: android.content.Context) =
    android.widget.Toast.makeText(context, tr("Le menu de partage n'a pas pu s'ouvrir : réessaie."), android.widget.Toast.LENGTH_LONG).show()

/**
 * « Partager » on files already made (Mix, the video, the song): Android's share menu titled [title]; true once it is
 * open. C18-fichiers-39: a file gone from the phone since is said on the screen, with [redoLabel] to make it again
 * ([redo], given the files asked for); any other failure is said too.
 */
@Composable
internal fun rememberFileShare(title: String, redoLabel: String, redo: (List<java.io.File>) -> Unit): (List<java.io.File>) -> Boolean {
    val context = LocalContext.current
    var gone by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<List<java.io.File>?>(null) }
    gone?.let { files ->
        ScaledAlertDialog(
            onDismissRequest = { gone = null },
            title = { Text(tr("Ce fichier n'est plus là")) },
            text = {
                Text(tr("« %s » a été effacé de l'appareil : il n'y a plus rien à envoyer.", (files.firstOrNull { !it.isFile } ?: files.first()).name),
                    modifier = Modifier.testTag("file_gone"))
            },
            confirmButton = { TextButton(onClick = { gone = null; redo(files) }, modifier = Modifier.testTag("file_gone_again")) { Text(redoLabel) } },
            dismissButton = { TextButton(onClick = { gone = null }) { Text(tr("Fermer")) } },
        )
    }
    return { files ->
        val opened = WavExporter.share(context, files, title)
        if (!opened) {
            if (files.any { !it.isFile }) gone = files else shareMenuFailed(context)
        }
        opened
    }
}

/**
 * « C'est prêt » after « Partager »: the file, then its report in numbers (audit ultra round 1, n° 15). It opens once
 * Android's share menu is up and waits under it: it is what one finds when coming back. [seeFiles]: « Voir mes fichiers »
 * beside OK (null: not offered), the way to the file just made. [shareAgain]: « Partager » in its place, for a file whose copy failed.
 */
@Composable
internal fun ShareBilanDialog(lines: List<String>, dismiss: () -> Unit, seeFiles: (() -> Unit)? = null, title: String = tr("C'est prêt"), shareAgain: (() -> Unit)? = null) {
    ScaledAlertDialog(
        onDismissRequest = dismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.testTag("share_bilan")) {
                lines.forEachIndexed { i, line ->
                    Text(line, style = if (i == 0) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodySmall,
                        color = if (i == 0) Neon.TextPrimary else Neon.TextSecondary)
                }
            }
        },
        confirmButton = { TextButton(onClick = dismiss, modifier = Modifier.testTag("share_bilan_ok")) { Text(tr("OK")) } },
        dismissButton = seeFiles?.let { see -> { TextButton(onClick = see, modifier = Modifier.testTag("share_bilan_files")) { Text(tr("Voir mes fichiers")) } } }
            ?: shareAgain?.let { share -> { TextButton(onClick = share, modifier = Modifier.testTag("share_bilan_again")) { Text(tr("Partager")) } } },
    )
}

/**
 * What « C'est prêt » says under the file: the report in numbers (audit ultra round 1, n° 15), or in everyday
 * words in the Mode simple (audit ultra round 3, n° 14: LUFS, dBTP, kHz and kb/s were shown there).
 */
internal fun shareReportLines(export: ExportUi, simple: Boolean): List<String> = reportLines(export, simple).map(::shareSigned)

private fun reportLines(export: ExportUi, simple: Boolean): List<String> {
    // V1-146, V2-198: made without the limiter, under the target is wanted: no level against it, no gesture (as Mix's card).
    val limited = !com.pocketstudio.app.mixer.madeWithoutLimiter(export)
    if (!simple) return export.bilan?.let { b -> b.lines().filter { limited || it != b.whyLine() } }.orEmpty()
    // Audit ultra round 5 (F a #11, A a #43): the level once, against the target when there is one (as Mix's card),
    // never also « très fort » for a file at its loud target.
    val target = export.bilan?.takeIf { limited }?.levelWords() ?: return export.summary?.plainLines().orEmpty()
    val plain = export.summary?.levelLine()
    val said = export.summary?.plainLines().orEmpty().map { if (it == plain) target else it }.let { if (target in it) it else it + target }
    // Tour 6, control seat Ac-2 (E1): the file's own number under its level, as Pro's report gives it (plain, no LUFS).
    // V2-198: then why it is under its target, and what to do.
    val number = export.bilan?.lufs?.let { tr("Volume · %s", com.pocketstudio.model.LoudnessTargets.format(it)) } ?: return said
    return said.flatMap { if (it == target) listOfNotNull(it, number, export.bilan?.adviceLine()) else listOf(it) }
}

/** « C'est prêt » once the song is made and its share menu open: its file, and its copy in Musique when there is one. */
internal fun shareReadyText(files: List<java.io.File>, savedInMusic: Boolean): String {
    val name = files.joinToString(", ") { wholeName(it.name) }
    return if (savedInMusic) tr("%s, une copie est aussi dans Musique › BenStudio.", name)
    else tr("%s. Choisis l'appli pour l'envoyer.", name)
}

/**
 * Opens each finished song's share sheet only while the app is on screen: Android does not open
 * one for an app in the background. A song finished while the user was in another app waits (the
 * request stays queued) and its sheet opens when they come back.
 */
internal suspend fun shareWhileShown(lifecycle: androidx.lifecycle.Lifecycle, requests: kotlinx.coroutines.flow.Flow<List<java.io.File>>, share: (List<java.io.File>) -> Unit) {
    lifecycle.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) { requests.collect { share(it) } }
}

/** The song being prepared for sharing: progress and « Annuler », or what went wrong. */
@Composable
fun ShareProgressDialog(export: ExportUi, cancel: () -> Unit, dismiss: () -> Unit, wav: Boolean = false) {
    val failed = !export.running && export.error != null
    ScaledAlertDialog(
        // Testers (lot « tuto 5 »): the back gesture stops it as « Annuler » does; a touch beside it (a second
        // touch on « Partager ») does nothing.
        onDismissRequest = { if (export.running) cancel() else dismiss() },
        properties = androidx.compose.ui.window.DialogProperties(dismissOnClickOutside = !export.running),
        title = { Text(if (failed) tr("Partage impossible") else tr("Je prépare ton morceau…")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.testTag("share_progress")) {
                if (failed) {
                    Text(export.error.orEmpty(), color = Neon.RedText, style = MaterialTheme.typography.bodyMedium)
                } else {
                    Text(
                        export.stage ?: if (wav) tr("Fabrication du son en WAV, qualité studio.") else tr("Fabrication du son, puis compression en M4A."),
                        style = MaterialTheme.typography.bodyMedium, color = Neon.TextSecondary,
                    )
                    // Testers (lot « tuto 5 »): a bar at 0 is a still dot that looks stuck; until the render moves,
                    // the bar runs (the sounds are being read), then it fills with its percentage beside it.
                    val shown = export.progress.coerceIn(0f, 1f)
                    if (shown <= 0f) {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp).testTag("share_progress_waiting"),
                            color = Neon.Acid, trackColor = Neon.SurfaceHigh,
                        )
                    } else {
                        androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            LinearProgressIndicator(
                                progress = { shown },
                                modifier = Modifier.weight(1f).padding(vertical = 6.dp).testTag("share_progress_bar"),
                                color = Neon.Acid,
                                trackColor = Neon.SurfaceHigh,
                            )
                            Text(
                                "  " + com.pocketstudio.model.i18n.percent((shown * 100).toInt()),
                                style = MaterialTheme.typography.labelLarge, color = Neon.TextSecondary,
                                modifier = Modifier.testTag("share_progress_percent"),
                            )
                        }
                    }
                    Text(tr("Ensuite, choisis l'appli pour l'envoyer."), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
                }
            }
        },
        confirmButton = {
            // Tour 9, F124: « Annuler » kept the window's own primary, read very pale on the dark by a seat (zh, 130 %):
            // its colour and outline are said here, as the sheets' « Fermer ».
            if (export.running) androidx.compose.material3.OutlinedButton(
                onClick = cancel,
                border = androidx.compose.foundation.BorderStroke(1.dp, Neon.TextSecondary.copy(alpha = 0.7f)),
                modifier = Modifier.testTag("share_cancel"),
            ) { Text(tr("Annuler"), color = Neon.TextPrimary) }
            else
 TextButton(onClick = dismiss, modifier = Modifier.testTag("share_dismiss")) { Text(tr("OK")) }
        },
    )
}

/**
 * Tour 7 lot 5 D2: the title and lines of the window waiting under Android's share menu. [returned]: the app is back on
 * screen; [picked]: an app was chosen in the menu; [savedInMusic]: the files' copy is in « Mes fichiers » (C18-fichiers-38).
 */
internal fun shareBack(ready: List<String>, names: List<String>, returned: Boolean, picked: Boolean, savedInMusic: Boolean = true): Pair<String, List<String>> =
    if (returned && !picked) tr("Pas envoyé") to listOf(
        if (savedInMusic) tr("Le fichier est dans Mes fichiers : %s.", names.joinToString(", ") { wholeName(it) }) else exportDoneText(names, inMusic = false),
    )
    else tr("C'est prêt") to ready
