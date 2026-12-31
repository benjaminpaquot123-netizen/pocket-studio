package com.pocketstudio.app.projects

import com.pocketstudio.model.i18n.upperShown
import com.pocketstudio.ui.ScaledAlertDialog
import com.pocketstudio.ui.ScaledDropdownMenu

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.ProjectCatalog
import com.pocketstudio.model.ProjectInfo
import com.pocketstudio.model.TrashedProject
import com.pocketstudio.ui.Neon
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** The headings of the "Nouveau projet" choices (the guided song comes first, apart). */
enum class StarterGroup {
    Style, Demo, Empty;

    val title: String get() = when (this) {
        Style -> tr("Partir d'un style")
        Demo -> tr("Écouter une démo")
        Empty -> tr("Vide")
    }
}

/** A way to start a project: a name, a line saying what it holds, its heading, and how to build it. */
class ProjectStarter(val title: String, val description: String, val tag: String, val group: StarterGroup = StarterGroup.Empty)

class ProjectsActions(
    val back: () -> Unit = {},
    val open: (ProjectInfo) -> Unit = {},
    /** Index in the starters list. */
    val create: (Int) -> Unit = {},
    /** Lot UI-RESTES, CS-G2: an empty project with that style (its id; null: none). Null: the empty starter of [create]. */
    val createEmpty: ((String?) -> Unit)? = null,
    /** The beginner's step-by-step assistant. */
    val wizard: () -> Unit = {},
    /** « J'apprends »: an empty project with the tutorial of that style and level. */
    val learn: (style: String, level: com.pocketstudio.model.tuto.TutoLevel) -> Unit = { _, _ -> },
    /** « Remixer une chanson » among the other ways to start (null: not offered). */
    val remix: (() -> Unit)? = null,
    /** A style's whole song in one touch, with the assistant's advised choices (its id). */
    val quickStyle: (String) -> Unit = {},
    /** The assistant opened on that style (« Personnaliser pas à pas »). */
    val customStyle: (String) -> Unit = {},
    val dismissQuickError: () -> Unit = {},
    /** Plays (or stops) a demo as a preview, without creating or opening a project (index in [com.pocketstudio.model.Demos.ALL]). */
    val previewDemo: (Int) -> Unit = {},
    /** The page closed: a demo still playing stops. */
    val stopDemo: () -> Unit = {},
    val rename: (ProjectInfo, String) -> Unit = { _, _ -> },
    val duplicate: (ProjectInfo) -> Unit = {},
    /** Share the project and its sounds as a .zip. */
    val exportZip: (ProjectInfo) -> Unit = {},
    /** A project the app cannot read: its files as they are, as a .zip to send. */
    val exportRaw: (ProjectInfo) -> Unit = {},
    /** « La version d'avant la séance » as a new project. */
    val restoreOpening: (ProjectInfo) -> Unit = {},
    val importZip: () -> Unit = {},
    val delete: (ProjectInfo) -> Unit = {},
    val undoDelete: () -> Unit = {},
    /** Brings a project back from the "Corbeille" list. */
    val restore: (TrashedProject) -> Unit = {},
    /** Deletes a trashed project for good (after the screen's confirmation). */
    val deleteForever: (TrashedProject) -> Unit = {},
    /** Deletes every trashed project for good (after the screen's confirmation). */
    val emptyTrash: () -> Unit = {},
    val dismissDeleted: () -> Unit = {},
    val dismissMessage: () -> Unit = {},
    /** « Partager mon morceau »: the open project's song in M4A, then the share sheet. */
    val shareSong: () -> Unit = {},
    /** The open project touched in the list: back on it (null: as [back]). */
    val resume: (() -> Unit)? = null,
)

/** "Mes projets": every project on the phone, the open one first in mind; open, create, rename, copy, delete. */
@Composable
fun ProjectsScreen(
    ui: ProjectsUi, currentId: String, starters: List<ProjectStarter>, actions: ProjectsActions, now: Long = System.currentTimeMillis(),
    /** The song made in one touch from a style (« Nouveau projet »). */
    quick: com.pocketstudio.app.library.QuickUi = com.pocketstudio.app.library.QuickUi(),
    /**
     * Opened on « Nouveau projet » alone (« Nouveau morceau » of « Que veux-tu faire ? »): its
     * Retour closes the whole screen ([ProjectsActions.back]), and it stays under the assistant.
     */
    newOnly: Boolean = false,
) {
    // Kept when the screen turns: by id (a project's info is not saveable), then looked up.
    var renamingId by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf<String?>(null) }
    val renaming = renamingId?.let { id -> ui.projects.firstOrNull { it.id == id } }
    // « Nouveau projet » is open for the project that was open when it was asked: once another one is
    // created or opened (the screens are rebuilt on it) the page is closed, back on the list.
    var startedFor by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf<String?>(if (newOnly) currentId else null) }
    // Opened on the page alone ([newOnly]): always the page. Round 5, chantier 6: a song made from it rebuilds the screens on
    // the new project, and the page's saved state came back the next time it opened, for the old project: « Nouveau
    // morceau » showed « Mes projets » (a second style in one touch: 4 touches instead of 2).
    val choosingStart = newOnly || startedFor == currentId
    val setChoosingStart = { open: Boolean -> startedFor = if (open) currentId else null }
    var showTrash by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    // A deletion for good is asked first: the trash entry (or EMPTY_ALL for the whole trash).
    var confirmingDelete by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf<String?>(null) }
    // T17-93: « Annuler » after the open song was deleted opens it again, once it is back in the list.
    // One already asked when the screen opens dates from an earlier visit, left meanwhile: nothing opens by itself.
    var stale by remember { mutableStateOf(ui.reopen) }
    androidx.compose.runtime.LaunchedEffect(ui.reopen) { if (ui.reopen != stale) stale = null }
    val back = ui.reopen?.takeIf { !ui.busy && it != stale }?.let { id -> ui.projects.firstOrNull { it.id == id } }
    androidx.compose.runtime.LaunchedEffect(back?.id) {
        if (back != null) {
            actions.dismissDeleted()
            actions.open(back)
        }
    }
    // A list to read: centred at a comfortable width on a tablet.
    com.pocketstudio.ui.ReadingWidth {
        // « Nouveau projet » takes the screen (a song being prepared keeps it there).
        if (choosingStart) {
            val closePage = { if (newOnly) actions.back() else setChoosingStart(false) }
            androidx.activity.compose.BackHandler { if (quick.creating == null) closePage() }
            NewProjectPage(starters, quick, actions, close = closePage, leave = { if (!newOnly) setChoosingStart(false) })
            return@ReadingWidth
        }
        Column(Modifier.fillMaxSize().padding(12.dp).testTag("projects"), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Tour 6, seat A c (E7), the owner's rule (2026-10-29: « ← » of « Mes projets » goes to the welcome page): the
                // button says where it goes, « Accueil » with its house, not a « Retour » that the user reads as « back to my song ».
                // Control of coquille3: the word written beside the house (the house alone said nothing on the screen).
                TextButton(onClick = actions.back, modifier = Modifier.heightIn(min = 48.dp).testTag("projects_back")) {
                    Icon(Icons.Filled.Home, contentDescription = null)
                    Text(" " + tr("Accueil"), maxLines = 1)
                }
                Text(tr("Mes projets"), style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
            }
            // Lot L17 (CI 946): on a short window (a phone lying down) the three ways in took the height of the list and
            // left room for a single project: there they share one line, the list keeps its rows.
            // Only where the two button names fit whole in a third of the line (FIX-ER2 reste): measured in the language, the
            // font and the width the screen is drawn at, not a fixed font size, so a long language never comes cut.
            val window = androidx.compose.ui.platform.LocalConfiguration.current
            val wizardName = "  " + tr("Fais-moi un morceau")
            val newName = "  " + tr("Nouveau morceau")
            val nameStyle = MaterialTheme.typography.titleSmall
            val measurer = androidx.compose.ui.text.rememberTextMeasurer()
            androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth()) {
            val third = (maxWidth - 16.dp) / 3
            val pad = androidx.compose.material3.ButtonDefaults.ContentPadding
            val dir = androidx.compose.ui.platform.LocalLayoutDirection.current
            val room = third - pad.calculateStartPadding(dir) - pad.calculateEndPadding(dir) - 24.dp
            val roomPx = with(androidx.compose.ui.platform.LocalDensity.current) { room.roundToPx() }
            val namesFit = roomPx > 0 && listOf(wizardName, newName).all { name ->
                measurer.measure(name, nameStyle, maxLines = 1, softWrap = false).size.width <= roomPx
            }
            val short = window.screenHeightDp < SHORT_HEIGHT_DP
            // V1-070: half of the line each, a name on two lines at most and never cut inside a word (large text: one under the other).
            val halfPad = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            val halfPx = with(androidx.compose.ui.platform.LocalDensity.current) { ((maxWidth - 8.dp) / 2 - 24.dp - 32.dp).roundToPx() }
            val halvesFit = halfPx > 0 && listOf(wizardName, newName).all { name ->
                name.trim().split(' ').all { measurer.measure(it, nameStyle, maxLines = 1, softWrap = false).size.width <= halfPx } &&
                    measurer.measure(name.trim(), nameStyle, constraints = androidx.compose.ui.unit.Constraints(maxWidth = halfPx)).lineCount <= 2
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (short && namesFit) {
                // The buttons as high as the link row beside them (56 dp): one even line.
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Button(onClick = actions.wizard, modifier = Modifier.weight(1f).heightIn(min = 56.dp).testTag("project_wizard")) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                        Text("  " + tr("Fais-moi un morceau"), style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(onClick = { setChoosingStart(true) }, modifier = Modifier.weight(1f).heightIn(min = 56.dp).testTag("project_new")) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Text("  " + tr("Nouveau morceau"), style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    // It opens Android's file picker: the shared link row here too (chantier 2, G3), never an orange sentence.
                    com.pocketstudio.ui.LinkRow(tr("Importer un morceau (.zip)"), onClick = actions.importZip, modifier = Modifier.weight(1f).testTag("project_import"), icon = Icons.Filled.Unarchive)
                }
            } else if (!short && halvesFit) {
                // V1-070: the two ways to make a song side by side, so that the songs themselves keep more than half of the screen.
                Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = actions.wizard, contentPadding = halfPad, modifier = Modifier.weight(1f).fillMaxHeight().heightIn(min = 56.dp).testTag("project_wizard")) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                        Text(wizardName.trim(), style = nameStyle, maxLines = 2, modifier = Modifier.padding(start = 8.dp))
                    }
                    OutlinedButton(onClick = { setChoosingStart(true) }, contentPadding = halfPad, modifier = Modifier.weight(1f).fillMaxHeight().heightIn(min = 56.dp).testTag("project_new")) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Text(newName.trim(), style = nameStyle, maxLines = 2, modifier = Modifier.padding(start = 8.dp))
                    }
                }
                com.pocketstudio.ui.LinkRow(tr("Importer un morceau (.zip)"), onClick = actions.importZip, modifier = Modifier.testTag("project_import"), icon = Icons.Filled.Unarchive)
            } else Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // The guided song first: the main action for a beginner.
                Button(onClick = actions.wizard, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("project_wizard")) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                    Text("  " + tr("Fais-moi un morceau"), style = MaterialTheme.typography.titleMedium)
                }
                OutlinedButton(onClick = { setChoosingStart(true) }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("project_new")) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Text("  " + tr("Nouveau morceau : style, démo ou vide"), style = MaterialTheme.typography.titleSmall)
                }
                // Chantier 2 (G3): it opens Android's file picker: the shared link row.
                com.pocketstudio.ui.LinkRow(tr("Importer un morceau (.zip)"), onClick = actions.importZip, modifier = Modifier.testTag("project_import"), icon = Icons.Filled.Unarchive)
            }
            // Lot F07, LP-61: « Mes fichiers » (the exports) found at once here too, as in « Plus »; its name alone, so the songs keep the room (V1-070): what it holds is in its « ? ».
            com.pocketstudio.app.export.MyExportsButton("projects_my_exports", compact = true)
            }
            }
            ui.deleted?.let { (_, name) ->
                Card(colors = CardDefaults.cardColors(containerColor = Neon.SurfaceHigh), modifier = Modifier.testTag("project_deleted")) {
                    // V1-155, V1-195: the sentence on the whole width, down to its last word (beside the buttons it was four words
                    // a line); under it a button that says what it does (« Annuler » alone was read as closing the message).
                    Text(tr("« %s » est dans la corbeille (30 jours).", name), Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 10.dp), style = MaterialTheme.typography.bodyMedium)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = actions.undoDelete, enabled = !ui.busy, modifier = Modifier.weight(1f, fill = false).testTag("project_undo_delete")) { Text(tr("Remettre le morceau")) }
                        TextButton(onClick = actions.dismissDeleted, enabled = !ui.busy, modifier = Modifier.testTag("project_dismiss_deleted")) { Text(tr("OK")) }
                    }
                    // T17-93: the open song deleted opened another one: which one is said here too, on the whole width.
                    val nowOpen = if (ui.deletedWasOpen) ui.projects.firstOrNull { it.id == currentId } else null
                    if (nowOpen != null) {
                        Text(
                            tr("« %s » est ouvert maintenant.", com.pocketstudio.model.DefaultNames.shown(nowOpen.name)),
                            Modifier.padding(start = 12.dp, end = 12.dp, bottom = 10.dp),
                            style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
                        )
                    }
                }
            }
            ui.message?.let {
                val context = androidx.compose.ui.platform.LocalContext.current
                androidx.compose.runtime.LaunchedEffect(it) { RepairedSongs.shown(context, it) }
                Text(it, color = if (ui.messageOk) Neon.Acid else Neon.Amber, style = MaterialTheme.typography.bodySmall,
                    // V1-015: « Touche-la pour l'ouvrir »: the song it speaks of opens, as its card does.
                    modifier = Modifier.fillMaxWidth().clickable {
                        val about = ui.projects.firstOrNull { p -> p.id == ui.messageAbout && !p.unreadable }
                        if (about == null) actions.dismissMessage()
                        else if (!ui.busy) {
                            actions.dismissMessage()
                            if (about.id == currentId) (actions.resume ?: actions.back)() else actions.open(about)
                        }
                    }.heightIn(min = 48.dp).wrapContentHeight(Alignment.CenterVertically).testTag("projects_message"))
            }
            // Lot 1: no project at all (the last one deleted, or none saved yet): what to do next, big.
            // Lot 6, U23 (seat F a #36): while the catalogue is read (its queue may wait for a save closing), the screen says so:
            // it showed neither the list nor the empty card, as if the project were gone.
            if (ui.loading && ui.projects.isEmpty()) {
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 24.dp).testTag("projects_loading"),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically,
                ) {
                    androidx.compose.material3.CircularProgressIndicator(Modifier.size(24.dp), color = Neon.Cyan, strokeWidth = 2.5.dp)
                    Text(tr("Chargement de la liste…"), style = MaterialTheme.typography.bodyLarge, color = Neon.TextSecondary)
                }
            }
            if (!ui.loading && ui.projects.isEmpty()) EmptyProjects(newSong = { setChoosingStart(true) }, importZip = actions.importZip)
            // V1-010, V1-102: the song a message speaks of (a copy, one back from the trash) is in view with it, once.
            val list = androidx.compose.foundation.lazy.rememberLazyListState()
            val aboutAt = ui.messageAbout?.let { id -> ui.projects.indexOfFirst { it.id == id } } ?: -1
            androidx.compose.runtime.LaunchedEffect(ui.messageAbout, aboutAt >= 0) { if (aboutAt >= 0) list.scrollToItem(aboutAt) }
            LazyColumn(state = list, verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                items(ui.projects, key = { it.id }) { p ->
                    ProjectCard(p, p.id == currentId, now, actions, busy = ui.busy, onRename = { renamingId = p.id })
                }
                if (ui.trash.isNotEmpty()) {
                    item(key = "trash") {
                        // « Vider la corbeille » beside its heading (lot 1): there without unfolding it, asked first.
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = { showTrash = !showTrash }, modifier = Modifier.weight(1f).testTag("project_trash")) {
                                // Its name, how long it keeps them under it (room for « Vider la corbeille »). C18-langues-16: on
                                // more lines in large text, never cut.
                                Column(Modifier.weight(1f)) {
                                    Text((if (showTrash) "▾ " else "▸ ") + tr("Corbeille (%d)", ui.trash.size), color = Neon.TextSecondary)
                                    Text(tr("gardés %d jours", ProjectCatalog.TRASH_DAYS), color = Neon.TextSecondary, style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(start = 14.dp))
                                }
                            }
                            TextButton(onClick = { confirmingDelete = EMPTY_ALL }, enabled = !ui.busy, modifier = Modifier.weight(1.2f, fill = false).testTag("project_empty_trash")) {
                                Icon(Icons.Filled.DeleteSweep, contentDescription = null, tint = Neon.Amber, modifier = Modifier.padding(end = 6.dp))
                                Text(tr("Vider la corbeille"), color = Neon.Amber)
                            }
                        }
                    }
                    if (showTrash) {
                        // While a deletion or a restore runs, the trash waits (its buttons off).
                        items(ui.trash, key = { "trash_${it.entry}" }) { t -> TrashedCard(t, now, actions, busy = ui.busy, onDelete = { confirmingDelete = t.entry }) }
                    }
                }
            }
        }
    }
    renaming?.let { p ->
        var name by androidx.compose.runtime.saveable.rememberSaveable(p.id) { mutableStateOf(com.pocketstudio.model.DefaultNames.shown(p.name)) }
        ScaledAlertDialog(
            onDismissRequest = { renamingId = null },
            title = { Text(tr("Renommer")) },
            text = {
                // n° 26: the name selected to be typed over, its limit said before it cuts.
                com.pocketstudio.app.ui.NameField(name, { name = it }, com.pocketstudio.model.ProjectCatalog.MAX_NAME, tr("Nom du morceau"),
                    modifier = Modifier.testTag("project_name_field"), autoFocus = true)
            },
            confirmButton = {
                TextButton(onClick = { actions.rename(p, name); renamingId = null }, enabled = name.isNotBlank(), modifier = Modifier.testTag("project_rename_ok")) { Text(tr("OK")) }
            },
            dismissButton = { TextButton(onClick = { renamingId = null }) { Text(tr("Annuler")) } },
        )
    }
    confirmingDelete?.let { which ->
        val all = which == EMPTY_ALL
        val item = ui.trash.firstOrNull { it.entry == which }
        if (!all && item == null) return@let  // restored or gone meanwhile
        ScaledAlertDialog(
            onDismissRequest = { confirmingDelete = null },
            title = { Text(if (all) tr("Vider la corbeille ?") else tr("Supprimer définitivement ?")) },
            text = {
                Text(
                    if (all && ui.trash.size == 1) tr("Le morceau de la corbeille et ses sons seront effacés pour de bon. Impossible de revenir en arrière.")
                    else if (all) tr("Les %d morceaux de la corbeille et leurs sons seront effacés pour de bon. Impossible de revenir en arrière.", ui.trash.size)
                    else tr("« %s » et ses sons seront effacés pour de bon. Impossible de revenir en arrière.", com.pocketstudio.model.DefaultNames.shown(item!!.name)),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (all) actions.emptyTrash() else item?.let(actions.deleteForever)
                        confirmingDelete = null
                    },
                    enabled = !ui.busy,
                    modifier = Modifier.testTag("project_delete_forever_ok"),
                ) { Text(if (all) tr("Vider") else tr("Supprimer"), color = Neon.Amber) }
            },
            dismissButton = { TextButton(onClick = { confirmingDelete = null }) { Text(tr("Annuler")) } },
        )
    }
}

@Composable
private fun ProjectCard(p: ProjectInfo, open: Boolean, now: Long, actions: ProjectsActions, busy: Boolean = false, onRename: () -> Unit) {
    var menu by remember { mutableStateOf(false) }
    val (name, reason) = remember(p.name, I18n.lang) { copyReason(p.name) }
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Neon.Surface),
        border = BorderStroke(if (open) 2.dp else 1.dp, if (open) Neon.Acid else Neon.Outline),
        // An unreadable project is never opened (that would set it aside once more): its menu instead.
        modifier = Modifier.fillMaxWidth().clickable {
            when {
                p.unreadable -> menu = true
                !open -> actions.open(p)
                else -> (actions.resume ?: actions.back)()
            }
        }.testTag("project_${p.id}"),
    ) {
        Row(Modifier.padding(start = 14.dp, top = 10.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // T18-17, V1-018: the whole name, however long: its end (« 2 ») tells a copy from its original.
                    Text(name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f, fill = false))
                    // A plain badge: a section heading's accent bar drew a stray « ▌ » after the name (APK 181).
                    if (open) {
                        Text(tr("ouvert").upperShown(), style = MaterialTheme.typography.labelSmall, color = Neon.Acid, maxLines = 1,
                            modifier = Modifier.padding(start = 10.dp).testTag("project_open_badge"))
                    }
                }
                // T17-86: why this card looks like another one, on its own line (cut off at the end of a long name before).
                if (reason != null) {
                    Text(
                        reason, style = MaterialTheme.typography.bodySmall, color = Neon.Cyan, fontWeight = FontWeight.Bold,
                        modifier = Modifier.testTag("project_reason_${p.id}"),
                    )
                }
                if (p.unreadable) {
                    Text(
                        tr("Ce fichier ne peut pas être relu. Envoie-le tel quel pour le faire réparer : il n'est jamais effacé tout seul."),
                        style = MaterialTheme.typography.bodySmall, color = Neon.Amber,
                    )
                } else Text(
                    listOfNotNull(
                        savedText(p.modified, now),
                        if (p.tempoBpm > 0) "${p.tempoBpm.toInt()} BPM" else null,
                        // n° 23: the song's length as the home and the studio count it (SongLength).
                        com.pocketstudio.app.ui.lengthWords(com.pocketstudio.model.SongLength(p.bars, p.seconds, p.parts)),
                        // Round 3, n° 38: in the app's language (« remix » stayed English in Korean).
                        if (p.hasRemix) tr("Remix").lowercase(com.pocketstudio.model.i18n.I18n.lang.locale) else null,
                    ).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
                )
                // TUTOA-61: the project holding a course not finished says so (the tutorial is taken up there).
                val context = androidx.compose.ui.platform.LocalContext.current
                val tuto = remember(p.id, p.modified) {
                    com.pocketstudio.app.tuto.PrefsTutoStore(context).load(p.id)?.takeIf { !p.unreadable && !com.pocketstudio.app.tuto.TutoResume.finished(it) }
                }
                if (tuto != null) {
                    Text(
                        tr("tuto en cours"),
                        style = MaterialTheme.typography.bodySmall, color = Neon.Cyan, fontWeight = FontWeight.Bold, maxLines = 1,
                        modifier = Modifier.testTag("project_tuto_${p.id}"),
                    )
                }
                if (open) {
                    TextButton(onClick = actions.shareSong, modifier = Modifier.testTag("project_share_song")) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.padding(end = 6.dp))
                        Text(tr("Partager mon morceau"))
                    }
                }
            }
            Box {
                IconButton(onClick = { menu = true }, modifier = Modifier.testTag("project_menu_${p.id}")) {
                    Icon(Icons.Filled.MoreVert, contentDescription = tr("Options de %s", com.pocketstudio.model.DefaultNames.shown(p.name)))
                }
                ScaledDropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    if (p.unreadable) {
                        DropdownMenuItem(
                            text = { Text(tr("Partager le morceau (.zip)")) },
                            onClick = { menu = false; actions.exportRaw(p) },
                            modifier = Modifier.testTag("project_raw_${p.id}"),
                        )
                        // C18-fichiers-28: the song as it was before the last session, when that version can be read.
                        if (p.hasOpening) {
                            DropdownMenuItem(
                                text = { Text(tr("Copie d'avant la dernière séance")) },
                                onClick = { menu = false; actions.restoreOpening(p) },
                                modifier = Modifier.testTag("project_opening_${p.id}"),
                            )
                        }
                    } else {
                        DropdownMenuItem(text = { Text(tr("Renommer")) }, onClick = { menu = false; onRename() })
                        DropdownMenuItem(text = { Text(tr("Dupliquer")) }, onClick = { menu = false; actions.duplicate(p) })
                        DropdownMenuItem(text = { Text(tr("Partager le morceau (.zip)")) }, onClick = { menu = false; actions.exportZip(p) })
                        if (p.hasOpening) {
                            DropdownMenuItem(
                                text = { Text(if (open) tr("Copie d'avant cette séance") else tr("Copie d'avant la dernière séance")) },
                                onClick = { menu = false; actions.restoreOpening(p) },
                                modifier = Modifier.testTag("project_opening_${p.id}"),
                            )
                        }
                    }
                    DropdownMenuItem(
                        text = { Text(tr("Supprimer")) },
                        enabled = !busy,
                        onClick = { menu = false; actions.delete(p) },
                        modifier = Modifier.testTag("project_delete_${p.id}"),
                    )
                }
            }
        }
    }
}

/** Lot 1: no project on the phone: a new song or a project brought in, nothing else to read. */
@Composable
private fun EmptyProjects(newSong: () -> Unit, importZip: () -> Unit) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Neon.Surface),
        border = BorderStroke(1.dp, Neon.Outline),
        modifier = Modifier.fillMaxWidth().testTag("projects_empty"),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(tr("Aucun morceau pour l'instant"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(tr("Commence un morceau, ou ramène un morceau partagé depuis un autre téléphone."), style = MaterialTheme.typography.bodyMedium, color = Neon.TextSecondary)
            Button(onClick = newSong, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("projects_empty_new")) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Text("  " + tr("Nouveau morceau"), style = MaterialTheme.typography.titleSmall)
            }
            OutlinedButton(onClick = importZip, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("projects_empty_import")) {
                Text(tr("Importer un morceau"))
            }
        }
    }
}

/** [ProjectsScreen]'s confirmation for the whole trash, not one entry (an entry always holds a « @ »). */
private const val EMPTY_ALL = "*"

/** A deleted project: its name, when it was deleted, a way back, and a way to delete it for good. */
@Composable
private fun TrashedCard(t: TrashedProject, now: Long, actions: ProjectsActions, busy: Boolean = false, onDelete: () -> Unit) {
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Neon.Surface),
        border = BorderStroke(1.dp, Neon.Outline),
        modifier = Modifier.fillMaxWidth().testTag("trashed_${t.entry}"),
    ) {
        Row(Modifier.padding(start = 14.dp, top = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(com.pocketstudio.model.DefaultNames.shown(t.name), style = MaterialTheme.typography.titleMedium, color = Neon.TextSecondary)
                Text(tr("supprimé %s", whenText(t.deletedAt, now)), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
            }
            TextButton(onClick = { actions.restore(t) }, enabled = !busy, modifier = Modifier.testTag("restore_${t.entry}")) { Text(tr("Restaurer")) }
            IconButton(onClick = onDelete, enabled = !busy, modifier = Modifier.testTag("delete_forever_${t.entry}")) {
                Icon(Icons.Filled.DeleteForever, contentDescription = tr("Supprimer définitivement"), tint = Neon.TextSecondary)
            }
        }
    }
}

/**
 * T17-86: a stored project name in two: the song's name as shown, and what kind of copy it is (null: not one). « Ma
 * chanson (avant la séance) » → « Ma chanson » and « Version d'avant la séance »; « Ma chanson (copie 2) » → « Copie 2 ».
 */
internal fun copyReason(stored: String): Pair<String, String?> {
    ProjectCatalog.splitBeforeSession(stored)?.let { (name, n) ->
        return com.pocketstudio.model.DefaultNames.shown(name) to tr("Version d'avant la séance") + (n?.let { " $it" } ?: "")
    }
    val copy = COPY_NAME.matchEntire(stored) ?: return com.pocketstudio.model.DefaultNames.shown(stored) to null
    val (name, n) = copy.destructured
    return com.pocketstudio.model.DefaultNames.shown(name) to (n.toIntOrNull()?.let { tr("Copie %d", it) } ?: tr("Copie"))
}

private val COPY_NAME = Regex("""^(.+) \(copie(?: (\d+))?\)$""")

/** [whenText] with the hour once it says a day: two versions saved the same day are told apart (T17-86). */
private fun savedText(time: Long, now: Long): String {
    val day = whenText(time, now)
    return if ((now - time) / 60_000 < 24 * 60) day else day + ", " + SimpleDateFormat("HH:mm", I18n.lang.locale).format(Date(time))
}

/** "à l'instant", "il y a 5 min", "il y a 3 h", "hier", "le 12/10/2026". */
fun whenText(time: Long, now: Long): String {
    val minutes = (now - time) / 60_000
    return when {
        minutes < 1 -> tr("à l'instant")
        minutes < 60 -> tr("il y a %d min", minutes)
        minutes < 24 * 60 -> tr("il y a %d h", minutes / 60)
        minutes < 48 * 60 -> tr("hier")
        else -> tr("le %s", shortDate(time))
    }
}

/** A date the way the interface's language writes it: 21/10/2026 in French, 21-10-2026 in Dutch, 21.10.2026 in German, 2026/10/21 in Japanese. */
fun shortDate(time: Long, lang: Lang = I18n.lang): String {
    // REV-91: the language's own order and separator (fixed here, not the phone's library: the same on every phone).
    val pattern = when (lang) {
        Lang.NL -> "dd-MM-yyyy"
        Lang.DE, Lang.PL, Lang.TR -> "dd.MM.yyyy"
        Lang.JA, Lang.ZH_CN -> "yyyy/MM/dd"
        Lang.KO -> "yyyy. MM. dd."
        else -> "dd/MM/yyyy"
    }
    return SimpleDateFormat(pattern, lang.locale).format(Date(time))
}

/** Below this window height (dp), the ways in of « Mes projets » share one line (lot L17). */
private const val SHORT_HEIGHT_DP = 560
