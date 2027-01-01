package com.pocketstudio.app.record

import com.pocketstudio.ui.ScaledBottomSheet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.rhythm.ClosingSaves
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongVersion
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.songBars
import com.pocketstudio.ui.MonoStyle
import com.pocketstudio.ui.Neon
import kotlinx.serialization.json.Json
import java.io.File

/** One line of « Versions du morceau »: its title (when and why it was put aside) and its size. */
data class VersionRow(val title: String, val detail: String)

/** The clock time of [at] (« 14:32 »), with the day when it is not today (« 23/10 14:32 »), in the language's own order (REV-L530, as `shortDate`). */
fun versionTime(at: Long, now: Long = System.currentTimeMillis()): String {
    val locale = I18n.lang.locale
    val day = java.text.SimpleDateFormat("yyyyMMdd", locale)
    val sameDay = day.format(java.util.Date(at)) == day.format(java.util.Date(now))
    val date = when (I18n.lang) {
        Lang.NL -> "dd-MM"
        Lang.DE, Lang.PL, Lang.TR -> "dd.MM"
        Lang.JA, Lang.ZH_CN -> "MM/dd"
        Lang.KO -> "MM. dd."
        else -> "dd/MM"
    }
    return java.text.SimpleDateFormat(if (sameDay) "HH:mm" else "$date HH:mm", locale).format(java.util.Date(at))
}

/** The rows of the journal, newest first, for project [p]. */
fun versionRows(p: Project, now: Long = System.currentTimeMillis()): List<VersionRow> = p.songVersions.map { v ->
    val time = versionTime(v.at, now)
    VersionRow(
        if (v.kind == SongVersion.RESTORE) tr("Mise de côté à %s", time) else tr("Avant la prise de %s", time),
        versionSizeWords(v.song, v.bars(p)),
    )
}

/**
 * A song's size on « Versions du morceau »: its parts, then its bars (« 3 parties · 12 mes. »). SEA-12: counted
 * as the share sheet counts them (CS-8): « 19 passages · 9 parties différentes » when parts come back, so every
 * screen gives the same number of parts (the same words as the timeline's songCountWords, MORCEAU-7).
 */
internal fun versionSizeWords(song: List<com.pocketstudio.model.SongPart>, bars: Int): String {
    val parts = song.map { it.scene }.distinct().size
    val count = if (song.size > parts) {
        com.pocketstudio.model.i18n.trCount(song.size, "1 passage", "%d passages") + " · " +
            com.pocketstudio.model.i18n.trCount(parts, "1 partie différente", "%d parties différentes")
    } else com.pocketstudio.model.i18n.trCount(parts, "1 partie", "%d parties")
    return count + " · " + com.pocketstudio.model.i18n.trCount(bars, "1 mes.", "%d mes.")
}

/** V2-066: [SongVersionsActions.drop] with this index brings the version just dropped back. */
internal const val UNDO_DROP = -1

/**
 * S-t1804-4: the last version forgotten, and its place in the list, beside its project on the phone: « Annuler » brings it
 * back even once the app was closed. One at most, gone once it came back.
 */
internal object DroppedVersion {
    private const val NAME = "version-drop.json"

    /** Away from the screen; [still]: it was not brought back meanwhile. */
    fun keep(folder: File, gone: Pair<Int, SongVersion>, still: () -> Boolean) = ClosingSaves.launch {
        synchronized(this@DroppedVersion) {
            if (!still() || !folder.isDirectory) return@synchronized
            val part = File(folder, "$NAME.part")
            part.writeText("${gone.first}\n" + Json.encodeToString(SongVersion.serializer(), gone.second))
            if (!part.renameTo(File(folder, NAME))) part.delete()
        }
    }

    /** Null: none, or it cannot be read. */
    fun read(folder: File): Pair<Int, SongVersion>? = synchronized(this) {
        val f = File(folder, NAME)
        if (!f.isFile) return null
        runCatching {
            val (at, version) = f.readText().split("\n", limit = 2)
            at.toInt().coerceAtLeast(0) to Json.decodeFromString(SongVersion.serializer(), version).sanitized()
        }.getOrNull()
    }

    fun forget(folder: File) = ClosingSaves.launch { synchronized(this@DroppedVersion) { File(folder, NAME).delete() } }

    /** One waits for the open project, and is not back in [p]. */
    fun waits(context: android.content.Context, p: Project): Boolean {
        val id = com.pocketstudio.app.projects.CurrentProject.get(context)
        val gone = read(com.pocketstudio.app.rhythm.ProjectOpening.projectStore(context).folder(id)) ?: return false
        return gone.second !in p.songVersions
    }
}

class SongVersionsActions(
    val restore: (Int) -> Unit = {},
    val drop: (Int) -> Unit = {},
    val close: () -> Unit = {},
    val undoDrop: () -> Unit = { drop(UNDO_DROP) },
)

/**
 * « Versions du morceau »: every song a Live take (or a restore) put aside, newest first, each
 * one touch from coming back (the song now is then put aside in its place: nothing is lost).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongVersionsSheet(p: Project, actions: SongVersionsActions) {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ScaledBottomSheet(onDismissRequest = actions.close, sheetState = state, containerColor = Neon.Surface, modifier = Modifier.testTag("versions_sheet")) {
        SongVersionsContent(p, versionRows(p), actions)
    }
}

/** The sheet's body (drawn alone in the screenshots). */
@Composable
fun SongVersionsContent(p: Project, rows: List<VersionRow>, actions: SongVersionsActions) {
    // S-t1804-4: forgotten on an earlier visit (a take or the app closed since): « Annuler » is still there.
    val context = LocalContext.current
    var dropped by rememberSaveable { mutableStateOf(DroppedVersion.waits(context, p)) }
    // V2-066: « Annuler » touched with this many versions (-1: not touched). None came back (something else changed
    // since, a take going on for one): said here, its notice waits under the sheet.
    var askedAt by rememberSaveable { mutableStateOf(-1) }
    var tooLate by rememberSaveable { mutableStateOf(false) }
    var askedOf by remember { mutableStateOf<List<SongVersion>?>(null) }
    val versions by rememberUpdatedState(p.songVersions)
    LaunchedEffect(askedAt) {
        if (askedAt < 0) return@LaunchedEffect
        repeat(2) { withFrameNanos { } }
        // On a full list the oldest makes room: as many as before, not the same ones.
        if (askedOf?.let { it != versions } ?: (versions.size > askedAt)) dropped = false else tooLate = true
        askedAt = -1
    }
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
        Column(
            Modifier.fillMaxWidth().weight(1f, fill = false).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(tr("Versions du morceau"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                TextButton(onClick = actions.close, modifier = Modifier.testTag("versions_close")) { Text(tr("Fermer"), color = Neon.TextPrimary) }
            }
            Text(
                tr("Chaque prise Live crée une nouvelle version : l'ancienne reste ici. « Ramener » la remet et garde celle en cours à sa place."),
                style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
            )
            // The song now, for comparison.
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Neon.Acid.copy(alpha = 0.12f)).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(tr("Le morceau en cours"), style = MaterialTheme.typography.titleSmall)
                    Text(versionSizeWords(p.song, p.songBars), style = MonoStyle, color = Neon.TextSecondary)
                }
            }
            if (rows.isEmpty()) {
                Text(tr("Pas encore d'autre version : la prochaine prise Live gardera celle-ci."), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.testTag("versions_empty"))
            }
            rows.forEachIndexed { i, row ->
                // Tour 10, A4-L4 (a version on 4 to 12 lines in a 49 dp column at 130 %): « Ramener » and × beside the
                // version while its title and detail take 3 lines at most there, else under it.
                androidx.compose.foundation.layout.BoxWithConstraints(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Neon.SurfaceHigh).testTag("version_$i"),
                ) {
                    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
                    val title = MaterialTheme.typography.titleSmall
                    val button = MaterialTheme.typography.labelLarge
                    val density = androidx.compose.ui.platform.LocalDensity.current
                    val ramener = tr("Ramener")
                    val side = with(density) {
                        val room = (maxWidth - 16.dp - 12.dp - 48.dp - 48.dp).toPx() - measurer.measure(ramener, button).size.width
                        room > 0 && run {
                            val c = androidx.compose.ui.unit.Constraints(maxWidth = room.toInt())
                            val lines = measurer.measure(row.title, title, constraints = c).lineCount + measurer.measure(row.detail, MonoStyle, constraints = c).lineCount
                            lines <= 3
                        }
                    }
                    val texts = @Composable { m: Modifier ->
                        Column(m) {
                            Text(row.title, style = title)
                            Text(row.detail, style = MonoStyle, color = Neon.TextSecondary)
                        }
                    }
                    val buttons = @Composable {
                        OutlinedButton(onClick = { dropped = false; actions.restore(i) }, colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = Neon.TextPrimary), modifier = Modifier.heightIn(min = 48.dp).testTag("version_restore_$i")) { Text(ramener, maxLines = 1) }
                        IconButton(onClick = { actions.drop(i); dropped = true; tooLate = false }, modifier = Modifier.testTag("version_drop_$i")) {
                            Icon(Icons.Filled.Close, contentDescription = tr("Oublier cette version"))
                        }
                    }
                    if (side) {
                        Row(
                            Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            texts(Modifier.weight(1f))
                            buttons()
                        }
                    } else {
                        Column(Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 4.dp)) {
                            texts(Modifier.fillMaxWidth().padding(end = 8.dp))
                            Row(Modifier.align(Alignment.End), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) { buttons() }
                        }
                    }
                }
            }
        }
        // V2-066: a version dropped is said under the list, in sight however far it is scrolled, with the way back.
        if (dropped) Row(
            Modifier.fillMaxWidth().padding(top = 10.dp).clip(RoundedCornerShape(12.dp)).background(Neon.SurfaceHigh).padding(start = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                if (tooLate) tr("D'autres changements ont suivi : utilise ↶ en haut pour revenir en arrière pas à pas.") else tr("Version supprimée."),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f).padding(vertical = if (tooLate) 12.dp else 0.dp).semantics { liveRegion = LiveRegionMode.Polite },
            )
            if (!tooLate) TextButton(onClick = { askedOf = p.songVersions; askedAt = p.songVersions.size; actions.undoDrop() }, modifier = Modifier.heightIn(min = 48.dp).testTag("versions_undo_drop")) {
                Text(tr("Annuler"), color = Neon.TextPrimary)
            }
        }
    }
}
