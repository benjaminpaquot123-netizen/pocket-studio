package com.pocketstudio.app.ui

import kotlinx.coroutines.flow.first
import com.pocketstudio.ui.ScaledBottomSheet

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Piano
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.ToggleOn
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketstudio.app.learn.spot
import com.pocketstudio.app.synth.TrackBar
import com.pocketstudio.app.synth.TracksUi
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.MonoStyle
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.NeonCard
import com.pocketstudio.ui.ProSlider
import com.pocketstudio.ui.SectionLabel
import com.pocketstudio.ui.TWO_PANES_FROM
import com.pocketstudio.ui.scrollHintItem
import com.pocketstudio.ui.pillColors

// --- Sons: every track as a chip above its editor ---------------------------------------------------

/**
 * Tour 9, T17: a tutorial runs whose course has no 303 step (techno, house...): its « Acid 303 » chip
 * would lead out of the course to a screen no step talks about. Read only while a tutorial runs (the
 * project's tutorial progress, already loaded by the tutorial itself), so SonsHeader shown alone needs no ViewModel.
 * Null: no tutorial runs (or its course is unknown); true: its course writes a 303 (the chip stays, G6-2 aside).
 */
@Composable
private fun tutoAcid(): Boolean? {
    if (!com.pocketstudio.app.tuto.TutoHints.active) return null
    val vm = androidx.lifecycle.viewmodel.compose.viewModel<com.pocketstudio.app.rhythm.RhythmViewModel>()
    val context = androidx.compose.ui.platform.LocalContext.current
    val step = com.pocketstudio.app.tuto.TutoHints.step
    return androidx.compose.runtime.remember(vm.projectId, step) {
        val style = com.pocketstudio.app.tuto.PrefsTutoStore(context).load(vm.projectId)?.style
        val course = style?.let { com.pocketstudio.model.tuto.TutoCourse.of(it) }
        course?.let { c -> c.chapters.any { ch -> ch.steps.any { "acid" in it.check } } }
    }
}

/**
 * The Sons space's chips, above every editor: « Batterie », « Acid 303 », each instrument
 * track (its menu, « Changer le son », « + Piste ») and « Voix et audio ». A touch opens that
 * track's editor; the chip of the editor shown is lit. [simple]: the Mode simple's Clavier, the
 * Acid 303 (always in sight, Benjamin 2026-10-29) and the instrument tracks.
 */
@Composable
internal fun SonsHeader(
    tab: AppTab, tracks: TracksUi, go: (AppTab) -> Unit, audioTracks: Int, simple: Boolean = false,
    /** Lot 2: the Remix page of Sons › Voix is shown (its own chip is lit), and the way to it. */
    remixShown: Boolean = false, openRemix: () -> Unit = {},
    /** Step 5a: the song in the project (« Boys · Chanson »), null when none (« Remix · Séparer »). */
    songName: String? = null,
    /** The audio tracks' own page is shown (Remix testers: the Accordeur lit « Voix · Micro », as if the track had changed). */
    voiceShown: Boolean = tab == AppTab.Audio && !remixShown,
    /** G6-2: the song has a 303 that plays ([acidPlays]); without one, no « Acid 303 » chip (« + Piste » adds it). */
    acidInSong: Boolean = true,
) {
    val lying = androidx.compose.ui.platform.LocalConfiguration.current.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
    val acidChip = tutoAcid() ?: (acidInSong || tab == AppTab.Acide)
    Box(Modifier.fillMaxWidth().background(lerp(Neon.Background, Color.Black, 0.06f)).padding(horizontal = 8.dp, vertical = if (lying) 2.dp else 4.dp)) {
        BarLetters(cap = !simple && barsTakeThePage()) {
        TrackBar(
            tracks,
            modifier = Modifier.spot("sons_chips", tr("Tes pistes")),
            leading = {
                if (simple) {
                    // Benjamin (2026-10-29): the 303 found at once in the Mode simple too, yellow, first.
                    if (acidChip) com.pocketstudio.app.acid.AcidChip(tab == AppTab.Acide, onClick = { go(AppTab.Acide) })
                } else {
                    EditorChip(tr("Batterie"), tr("16 pads"), com.pocketstudio.app.live.DRUMS_COLOR, tab == AppTab.Rythme, "sons_Rythme") { go(AppTab.Rythme) }
                    if (acidChip) com.pocketstudio.app.acid.AcidChip(tab == AppTab.Acide, onClick = { go(AppTab.Acide) })
                    // The voice next to them: always in sight, whatever the number of tracks after.
                    EditorChip(
                        tr("Voix"),
                        when (audioTracks) {
                            0 -> tr("Micro")
                            else -> com.pocketstudio.model.i18n.trCount(audioTracks, "%d piste", "%d pistes")
                        },
                        Color(0xFFE57373), voiceShown, "sons_Audio",
                    ) { go(AppTab.Audio) }
                    // Benjamin (2026-10-24): the Remix « mis en avant », a chip of its own, one touch from Sons.
                    EditorChip(songName ?: tr("Remix"), if (songName != null) tr("Chanson") else tr("Séparer"), REMIX_COLOR, remixShown, "sons_Remix", onClick = openRemix)
                }
            },
        )
        }
    }
}

/**
 * « › » at the edge of a row that goes on past it (« ‹ » where it started before): the sign that more waits there,
 * over the row's faded edge (tour 6, R19: « Générer » cut at the screen's edge, « sans signe de suite »). Drawn only:
 * the row itself scrolls under the finger.
 */
@Composable
internal fun MoreAside(forward: Boolean, modifier: Modifier = Modifier) {
    // One icon for both edges, turned round for « before » (the bench knows every icon of the app by its shape).
    Icon(
        Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Neon.TextPrimary,
        modifier = modifier.size(20.dp).graphicsLayer { if (!forward) scaleX = -1f },
    )
}

/** The Remix's colour (its chip in Sons, its card on « Que veux-tu faire ? »). */
internal val REMIX_COLOR = com.pocketstudio.app.remix.SONG_COLOR

/** A chip of the Sons space for an editor that is not an instrument track (the drums, the audio tracks; the acid has its own, [com.pocketstudio.app.acid.AcidChip]): the shared [com.pocketstudio.ui.TrackChip]. */
@Composable
private fun RowScope.EditorChip(label: String, sub: String, color: Color, selected: Boolean, tag: String, onClick: () -> Unit) {
    com.pocketstudio.ui.TrackChip(
        label, sub, color, selected, touch = Modifier.selectable(selected = selected, role = Role.Tab, onClick = onClick), modifier = Modifier.testTag(tag),
    )
}

// --- Structure: the timeline, the parts' list a switch away ------------------------------------------

/**
 * « Ligne du temps | Parties »: the two views of the Structure space, one touch apart. It keeps to about half its line
 * (L17, LOT-ECRANS-RESTES-2: at 200 % it filled it, the timeline's tools and ⛶ pushed off): when its two words would
 * not fit there, their padding narrows and their text shrinks to fit, never drawn under 12 dp (a little under the usual 100 % size); at the
 * usual sizes, unchanged.
 */
@Composable
internal fun StructureSwitch(parts: Boolean, timelineEnabled: Boolean = true, setParts: (Boolean) -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val labels = listOf(false to tr("Ligne du temps"), true to tr("Parties"))
    val base = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    BoxWithConstraints(Modifier.padding(horizontal = 4.dp)) {
        val capPx = if (constraints.hasBoundedWidth) constraints.maxWidth * 0.55f else Float.POSITIVE_INFINITY
        val (style, pad) = remember(labels, base, capPx, density) {
            val words = labels.sumOf { measurer.measure(it.second, base, maxLines = 1, softWrap = false).size.width }.toFloat()
            fun padsPx(pad: Dp) = with(density) { pad.toPx() } * 2 * labels.size
            when {
                words + padsPx(14.dp) <= capPx -> base to 14.dp
                words + padsPx(8.dp) <= capPx -> base to 8.dp
                else -> {
                    // A hair of slack against rounding: the shrunk words never meet their pill's edge.
                    val scale = ((capPx - padsPx(8.dp)) / words * 0.97f).coerceAtMost(1f)
                    base.copy(fontSize = (base.fontSize.value * scale).coerceAtLeast(12f / density.fontScale).sp) to 8.dp
                }
            }
        }
        Row(
            Modifier.clip(RoundedCornerShape(20.dp)).background(Neon.SurfaceHigh.copy(alpha = 0.55f))
                .spot("structure_switch", tr("Changer de vue")),
        ) {
            labels.forEach { (isParts, label) ->
                val on = parts == isParts
                // An empty song has no timeline to show yet: its half waits, dimmed, and says what it waits for (T17-49).
                val enabled = isParts || timelineEnabled
                Box(
                    Modifier.heightIn(min = 40.dp).clip(RoundedCornerShape(20.dp)).background(if (on) Neon.Cyan else Color.Transparent)
                        .selectable(selected = on, role = Role.Tab) {
                            if (enabled) setParts(isParts)
                            else android.widget.Toast.makeText(context, tr("Ajoute d'abord une partie au morceau"), android.widget.Toast.LENGTH_SHORT).show()
                        }
                        .padding(horizontal = pad)
                        .testTag(if (isParts) "structure_parts" else "structure_timeline"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        label, style = style, maxLines = 1, softWrap = false,
                        color = if (on) Neon.OnAccent else if (enabled) Neon.TextPrimary else Neon.TextSecondary.copy(alpha = 0.5f),
                    )
                }
            }
        }
    }
}

/** T17: a screen the user left through a button or a link (never the bottom bar), as Retour gives it back. */
internal data class Place(
    val tab: AppTab, val tool: ToolPage? = null, val audioPage: Int = 0,
    /** The timeline on the whole screen. */
    val timeline: Boolean = false,
    /** The mode it was drawn in: « Autres fichiers » leaves the Mode simple, Retour comes back to it. */
    val simple: Boolean = false,
    /** « Mes projets », over the studio: of the other fields, only [simple] counts. */
    val projects: Boolean = false,
    /** A take runs there: its screen stays one Retour away while it lasts, even through the bottom bar. */
    val take: Boolean = false,
) {
    /** What the visible « ← » says to come back here. */
    val label: String
        get() = when {
            projects -> tr("Mes projets")
            tab == AppTab.Morceau && !timeline -> tr("Mon morceau")
            tab == AppTab.Outils -> tool?.label ?: tr("Plus")
            // S-retour-1: the screen's own name, as the bar at the bottom writes it in this mode.
            timeline -> tr("Ligne du temps")
            tab == AppTab.Mixeur -> Space.Mix.label
            simple -> SimpleTab.entries.firstOrNull { it.tab == tab }?.label ?: tab.label
            else -> tab.label
        }

    fun save(): String = listOf(tab.name, tool?.name.orEmpty(), audioPage, listOf(timeline, simple, projects, take).joinToString("") { if (it) "1" else "0" }).joinToString("|")

    fun same(o: Place) = copy(take = false) == o.copy(take = false)

    companion object {
        fun load(text: String): Place? = runCatching {
            val (tab, tool, page, flags) = text.split("|")
            Place(AppTab.valueOf(tab), tool.takeIf { it.isNotEmpty() }?.let(ToolPage::valueOf), page.toInt(), flags[0] == '1', flags[1] == '1', flags[2] == '1', flags[3] == '1')
        }.getOrNull()
    }
}

/**
 * T17, the return rule: « ← » and the phone's Retour undo the last thing opened. What lies over a screen closes first
 * (its own handlers); else the screen a button or a link was touched on comes back (this trail); else home. A tab of
 * the bottom bar starts it afresh. A screen already on the trail cuts it there: no loop.
 */
internal class ReturnTrail(places: List<Place> = emptyList(), var projectId: String? = null, toolFrom: ToolPage? = null, sharedFromProjects: Boolean = false) {
    var places by mutableStateOf(places)
        private set
    /** The Plus page another page of Plus was opened from (Réglages › Latence). */
    var toolFrom by mutableStateOf(toolFrom)
    /** « Prêt à partager ? » opened from « Mes projets »: closed, it gives them back. */
    var sharedFromProjects by mutableStateOf(sharedFromProjects)
    /** T17-09: the Notes on screen are what a block of the timeline opened: Retour gives the timeline, not the keys. */
    var notesOfBlock by mutableStateOf(false)
    /** The Plus list's height, kept while its pages are read, its top each time Plus is opened. */
    var plusScroll by mutableStateOf(ScrollState(0))
        private set
    /** Set by the studio: opens another song. */
    var openSong: (String) -> Unit = {}

    val last: Place? get() = places.lastOrNull()

    fun plusTop() { plusScroll = ScrollState(0) }

    fun clear() { places = emptyList(); toolFrom = null; notesOfBlock = false }

    /** A button or a link of [from] opens the tab [to]. */
    fun leave(from: Place, to: AppTab) {
        toolFrom = null
        val known = places.indexOfFirst { it.tab == to && !it.timeline && !it.projects }
        places = when {
            known >= 0 -> places.take(known)
            (from.tab == to && !from.timeline) || from.tab == AppTab.Live || last?.same(from) == true -> places
            else -> places + from
        }
    }

    /** From « Mes projets »: Retour leads back to them (in the Mode [simple] again, when the way there left it). */
    fun fromProjects(simple: Boolean = false) { places = listOf(Place(AppTab.Morceau, simple = simple, projects = true)); toolFrom = null }

    /** The place Retour gives back from [current] (taken off the trail); null: none left, home. */
    fun back(current: Place): Place? {
        val left = places.dropLastWhile { it.same(current) }
        places = left.dropLast(1)
        notesOfBlock = false
        return left.lastOrNull()
    }

    /** A tab of the bottom bar: afresh, but for the screen of the take that runs ([here], when it is the first one left). */
    fun bar(here: Place, recording: Boolean) {
        val take = if (recording) places.firstOrNull { it.take } ?: here.copy(take = true) else null
        clear()
        places = listOfNotNull(take)
    }

    fun takeEnded() { if (places.any { it.take }) places = places.filterNot { it.take } }

    /** Another project is open: only « Mes projets » still leads to it, and only for Pad Live (a song's Retour is home). */
    fun project(id: String, padLive: Boolean) {
        if (projectId == id) return
        if (projectId != null) { places = places.filter { it.projects && padLive }; toolFrom = null; sharedFromProjects = false }
        projectId = id
    }

    companion object {
        val Saver = androidx.compose.runtime.saveable.listSaver<ReturnTrail, String>(
            save = { r -> listOf(r.projectId.orEmpty(), r.toolFrom?.name.orEmpty(), r.sharedFromProjects.toString()) + r.places.map { it.save() } },
            restore = { l -> ReturnTrail(l.drop(3).mapNotNull(Place::load), l[0].ifEmpty { null }, ToolPage.entries.firstOrNull { it.name == l[1] }, l[2].toBoolean()) },
        )
    }
}

@Composable
internal fun rememberReturnTrail(rhythmVm: com.pocketstudio.app.rhythm.RhythmViewModel): ReturnTrail {
    val context = androidx.compose.ui.platform.LocalContext.current
    val trail = rememberSaveable(saver = ReturnTrail.Saver, key = "return_trail") { ReturnTrail() }
    remember(rhythmVm.projectId) {
        val live = rhythmVm.project.value.padLive.home
        trail.project(rhythmVm.projectId, live)
        if (!live && !com.pocketstudio.app.projects.CurrentProject.isNone(rhythmVm.projectId)) LastSong.set(context, rhythmVm.projectId)
    }
    // Over once the Notes shown for the block are closed or left (the keys touched, another tab).
    LaunchedEffect(trail.notesOfBlock) {
        if (!trail.notesOfBlock) return@LaunchedEffect
        val shown = androidx.compose.runtime.snapshotFlow { com.pocketstudio.app.synth.NotesView.shown }
        shown.first { it }
        shown.first { !it }
        trail.notesOfBlock = false
    }
    LaunchedEffect(rhythmVm) {
        kotlinx.coroutines.flow.combine(rhythmVm.recording, rhythmVm.audioRecording) { a, b -> a || b != null }.collect { if (!it) trail.takeEnded() }
    }
    return trail
}

/** T17-59: the last song worked on, which « Continuer » opens after Pad Live (it has a card, and a project, of its own). */
internal object LastSong {
    private const val KEY = "last_song"
    private fun prefs(context: android.content.Context) = context.getSharedPreferences(NavPrefs.PREFS, android.content.Context.MODE_PRIVATE)
    fun set(context: android.content.Context, id: String) = prefs(context).edit().putString(KEY, id).apply()
    fun get(context: android.content.Context): String? = prefs(context).getString(KEY, null)
}

/** T17-59: home from Pad Live's project: the song to have open there, null when there is none. */
internal fun songAfterPadLive(context: android.content.Context, rhythmVm: com.pocketstudio.app.rhythm.RhythmViewModel, projectsVm: com.pocketstudio.app.projects.ProjectsViewModel): String? {
    if (!rhythmVm.project.value.padLive.home) return null
    val songs = projectsVm.state.value.projects.filter { !it.padLive && !it.unreadable && it.id != rhythmVm.projectId }
    val last = LastSong.get(context)
    return (songs.firstOrNull { it.id == last } ?: songs.firstOrNull())?.id
}

/** T17-72: the sound's and the keyboard's pages, in Réglages too, by the names and the words the Plus list gives them. */
internal fun settingsPages(open: (ToolPage) -> Unit): List<com.pocketstudio.app.settings.SettingsPage> = listOf(
    Triple(ToolPage.Latence, tr("Latence"), tr("Mesurer le retard du micro pour des prises calées")),
    Triple(ToolPage.Fond, tr("Lecture en arrière-plan"), tr("La musique continue écran éteint")),
    Triple(ToolPage.Son, tr("Son de test"), tr("Un la à 440 Hz pour vérifier la sortie")),
    Triple(ToolPage.Midi, tr("Clavier MIDI"), tr("Brancher un clavier, apprendre des potards")),
).map { (page, label, hint) -> com.pocketstudio.app.settings.SettingsPage(page.name, label, hint) { open(page) } }

// --- Plus: projects, settings, help, MIDI, latency, tools ---------------------------------------------

/** One entry of the Plus page: a page of its own ([page]) or something that opens elsewhere ([open]). */
internal class PlusEntry(val key: String, val icon: ImageVector, val title: String, val line: String, val page: ToolPage? = null, val open: (() -> Unit)? = null)

/**
 * What the Mode simple's tabs do not hold, on its Plus page (tour 5, chantier 5, G15): Live, the Remix, the voice, the
 * sounds' library and the sounds kept. Pro has them in its spaces.
 */
internal class SimplePlusWays(val live: () -> Unit, val remix: () -> Unit, val voice: () -> Unit, val library: () -> Unit, val mine: () -> Unit)

/**
 * The Plus page's entries, in the order a lost beginner looks for them. Tour 5, chantier 5 (G15): the same page in both
 * modes; the Mode simple's ([simpleWays] given) has its own short list, the Recette included (« Mon premier morceau »
 * and « Les mots de la musique » are in Aide there).
 */
internal fun plusEntries(
    /** « Accueil »: « Que veux-tu faire ? » (null: not offered). */
    home: (() -> Unit)? = null,
    projects: () -> Unit, glossary: () -> Unit, missions: () -> Unit, simple: Boolean,
    /**
     * « Passer en mode Simple / Pro »: the other mode is asked for (true: the Mode simple). Tour 6, N17: the app answers
     * with « Mode de ce projet », the question the top bar's chip asks; the screens never change at this touch alone.
     */
    setSimple: (Boolean) -> Unit,
    /** « Signaler un bug » (null: not offered). */
    bugReport: (() -> Unit)? = null,
    /** The Mode simple's own ways (null: Pro's list). */
    simpleWays: SimplePlusWays? = null,
    /** « Mes fichiers »: the sounds, videos and .zip made (null: not offered). Tour 7, lot 3, D6. */
    files: (() -> Unit)? = null,
): List<PlusEntry> = if (simple && simpleWays != null) simplePlusEntries(home, projects, setSimple, bugReport, simpleWays, files) else listOfNotNull(
    // Owner (2026-10-29): the home screen, its Remix card, one touch away from a project.
    home?.let { PlusEntry("home", Icons.Filled.Home, tr("Accueil"), tr("Continuer, nouveau morceau, Remix…"), open = it) },
    PlusEntry("projects", Icons.Filled.FolderOpen, tr("Mes projets"), tr("Ouvrir, créer, dupliquer, partager un morceau"), open = projects),
    files?.let { PlusEntry("files", Icons.Filled.Folder, tr("Mes fichiers"), tr("Retrouver et partager : M4A, WAV, vidéo, .zip"), open = it) },
    PlusEntry("Aide", Icons.AutoMirrored.Filled.HelpOutline, tr("Aide"), tr("La visite rapide, le Guide, le lexique"), page = ToolPage.Aide),
    PlusEntry("missions", Icons.Filled.Flag, tr("Mon premier morceau, avec le Guide"), tr("Ses premières cartes, du style au partage"), open = missions),
    PlusEntry("glossary", Icons.AutoMirrored.Filled.MenuBook, tr("Les mots de la musique, à écouter"), tr("Chaque mot avec un exemple sonore"), open = glossary),
    PlusEntry("Reglages", Icons.Filled.Settings, tr("Réglages"), tr("Langue, thème, taille, son, mode simple"), page = ToolPage.Reglages),
    PlusEntry(
        "mode", Icons.Filled.ToggleOn, if (simple) tr("Passer en mode Pro") else tr("Passer en mode Simple"),
        if (simple) tr("Les cinq espaces : Structure, Sons, Mix, Live, Plus") else tr("Cinq onglets : Mon morceau, Rythme, Clavier, Mix, Partager"),
        open = { setSimple(!simple) },
    ),
    PlusEntry("Midi", Icons.Filled.Piano, tr("Clavier MIDI"), tr("Brancher un clavier, apprendre des potards"), page = ToolPage.Midi),
    PlusEntry("Latence", Icons.Filled.Timer, tr("Latence"), tr("Mesurer le retard du micro pour des prises calées"), page = ToolPage.Latence),
    PlusEntry("Fond", Icons.Filled.Headphones, tr("Lecture en arrière-plan"), tr("La musique continue écran éteint"), page = ToolPage.Fond),
    PlusEntry("Son", Icons.Filled.VolumeUp, tr("Son de test"), tr("Un la à 440 Hz pour vérifier la sortie"), page = ToolPage.Son),
    bugReport?.let { PlusEntry("bug", Icons.Filled.BugReport, tr("Signaler un bug"), tr("Avec des captures ; c'est toi qui l'envoies. Raccourci : appui long sur « ? »"), open = it) },
    PlusEntry("Recette", Icons.Filled.Checklist, tr("Recette"), tr("La liste de tests de la version, et signaler un problème"), page = ToolPage.Recette),
)

/** The Mode simple's Plus page: [plusEntries]'s cards, what its five tabs do not hold. */
private fun simplePlusEntries(
    home: (() -> Unit)?, projects: () -> Unit, setSimple: (Boolean) -> Unit, bugReport: (() -> Unit)?, ways: SimplePlusWays,
    files: (() -> Unit)?,
): List<PlusEntry> = listOfNotNull(
    home?.let { PlusEntry("home", Icons.Filled.Home, tr("Accueil"), tr("Continuer, nouveau morceau, Remix…"), open = it) },
    files?.let { PlusEntry("files", Icons.Filled.Folder, tr("Mes fichiers"), tr("Retrouver et partager : M4A, WAV, vidéo, .zip"), open = it) },
    PlusEntry("voice", Icons.Filled.Mic, tr("Enregistrer ma voix"), tr("Le micro enregistre par-dessus ta musique, pile en rythme."), open = ways.voice),
    PlusEntry("library", Icons.Filled.LibraryMusic, tr("Bibliothèque de sons"), tr("Écouter et choisir des sons"), open = ways.library),
    PlusEntry("mine", Icons.Filled.Star, tr("Ma bibliothèque"), tr("Les sons que tu as gardés"), open = ways.mine),
    bugReport?.let { PlusEntry("bug", Icons.Filled.BugReport, tr("Signaler un bug"), tr("Avec des captures ; c'est toi qui l'envoies. Raccourci : appui long sur « ? »"), open = it) },
    PlusEntry("Aide", Icons.AutoMirrored.Filled.HelpOutline, tr("Aide"), tr("Le Guide, Mon premier morceau, les mots de la musique"), page = ToolPage.Aide),
    PlusEntry("Reglages", Icons.Filled.Settings, tr("Réglages"), tr("Langue, thème, taille, son, mode simple"), page = ToolPage.Reglages),
    PlusEntry("mode", Icons.Filled.ToggleOn, tr("Passer en mode Pro"), tr("Les cinq espaces : Structure, Sons, Mix, Live, Plus"), open = { setSimple(false) }),
    // T17-70: ⋮ then « Mes projets », two touches of the thumb of one hand (it was the page's first tile, at the top).
    PlusEntry("projects", Icons.Filled.FolderOpen, tr("Mes projets"), tr("Ouvrir, créer, dupliquer, partager un morceau"), open = projects),
    // BARRE-5, DIALOG-98 (after tour 7's A11): « Remix » stands just before « Live », low on the page, so either thumb
    // reaches it, with or without « Mes fichiers »; « Signaler un bug » moved up
    // beside the other tools, out of the tiles under the thumbs.
    PlusEntry("remix", Icons.Filled.Album, tr("Remix"), tr("Séparer une chanson en voix, batterie, basse…"), open = ways.remix),
    // Tour 7, lot 3, D5 (seat 2c, es, phone at 100 %): Live low on the page, in the thumbs' reach, still whole above
    // the Guide's bar.
    PlusEntry("live", Icons.Filled.Apps, tr("Live : jouer en direct"), tr("Lancer des boucles en rythme, comme sur scène"), open = ways.live),
    PlusEntry("Recette", Icons.Filled.Checklist, tr("Recette"), tr("La liste de tests de la version, et signaler un problème"), page = ToolPage.Recette),
)

/**
 * The Plus space: its entries in a list; a page opens in place with « ‹ Plus » to come back (on
 * a tablet, the list on the left and the page on the right, the last one chosen at first).
 */
@Composable
internal fun PlusSpace(
    entries: List<PlusEntry>, page: ToolPage?, open: (ToolPage) -> Unit, back: () -> Unit, widePage: ToolPage,
    /** Lot 2: the way back's word (the Mode simple has no Plus: « Retour »). */
    backLabel: String? = null,
    /**
     * Tour 5, chantier 5 (G15): the Mode simple has no Plus space; its ⋮ opens this page over the song. « ← Retour » on
     * the list (and the system's Retour) goes back where it was opened from. Null: Pro's space, a tab of its own.
     */
    leave: (() -> Unit)? = null,
    /**
     * Tour 5, chantier 5: the entries as tiles, three a row, on a phone (the Mode simple: under its thumb's bar and tabs,
     * twelve rows of cards left the Recette, Aide and Réglages below the fold, one scroll more than its old menu).
     */
    tiles: Boolean = false,
    /** T17-22: the list's height, the caller's: kept while its pages are read. */
    listScroll: ScrollState = remember { ScrollState(0) },
    /** T17-72: [page] was opened from another page (Réglages), whether or not the list holds it: [back] gives that one back. */
    nested: Boolean = false,
    content: @Composable (ToolPage) -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize().testTag("plus")) {
        if (maxWidth >= TWO_PANES_FROM) {
            // Tour 5, lot « moyens »: a page of the list shown (the Mode simple's holds no MIDI, no Latence…), the one
            // chosen or last seen if the list holds it, else its first.
            val listed = entries.mapNotNull { it.page }
            val shown = page?.takeIf { nested } ?: listOf(page, widePage).firstOrNull { it != null && it in listed } ?: listed.firstOrNull() ?: page ?: widePage
            if (leave != null) androidx.activity.compose.BackHandler(onBack = leave)
            if (nested) androidx.activity.compose.BackHandler(onBack = back)
            Row(Modifier.fillMaxSize()) {
                // Tour 10, MISC-13: on a phone held sideways the list ended on a card cut by the bottom edge; as on Accueil,
                // the « ↓ n autres » chip and the fade say more stands below.
                // Lot F08, LP-68: a plain (not saved) scroll state, so that each time Plus is opened the list starts at
                // its top: kept where it was left, a touch meant for its first entries fell on another one.
                val hint = com.pocketstudio.ui.rememberScrollHint(listScroll)
                com.pocketstudio.ui.ScrollHintBox(hint, Modifier.width(340.dp).fillMaxHeight()) {
                    Column(Modifier.fillMaxSize().verticalScroll(hint.scroll).padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (leave != null) PlusLeaveRow(leave)
                        entries.forEach { e ->
                            Box(Modifier.scrollHintItem(hint)) {
                                PlusRow(e, selected = e.page != null && e.page == shown) { e.page?.let(open) ?: e.open?.invoke() }
                            }
                        }
                    }
                }
                Box(Modifier.weight(1f).fillMaxHeight()) { content(shown) }
            }
        } else if (page == null) {
            if (leave != null) androidx.activity.compose.BackHandler(onBack = leave)
            com.pocketstudio.ui.ReadingWidth(maxWidth = 640.dp) {
                // Tour 6, seat B a (A11, control Ba-5 screen 6): the tiles stood at the top, « Remix » out of a left thumb's
                // reach; they sit at the page's foot (the way back stays on top), where one hand reaches them.
                val roomHeight = this@BoxWithConstraints.maxHeight
                // Tour 7, D3 (seats 3a, 2c): a row cut by the fold stood half under the Guide's bar (« मेरी लाइब्रेरी »);
                // [FoldColumn] lets a row stand whole above the fold or start below it, never across it.
                val perRow = if (tiles) plusTilesPerRow(minOf(this@BoxWithConstraints.maxWidth, 640.dp), androidx.compose.ui.platform.LocalDensity.current.fontScale) else 1
                val pick: (PlusEntry) -> Unit = { e -> e.page?.let(open) ?: e.open?.invoke() }
                // Tour 7, D3: when the rows of full tiles would not all stand above the fold (Mode simple, 360 × 780: the
                // Recette alone on a fifth row, pushed under it, one scroll more), the tiles go compact (a smaller icon,
                // tighter padding) so that every row stands whole above the Guide's bar.
                // Tour 8, R (guide2): the height of the rows of full tiles is measured, not guessed (58 + 36 × fontScale dp
                // a row, where a title on two or three lines takes more: full tiles pushed under the Guide's bar).
                // T18-11, V2-013: « Pendant un tuto, j'ouvre « Plus » : je vois « Aide », ou un signe qu'il y a une suite. » A tuto's
                // card leaves half the page: the « ↓ n autres » chip and the fade here too, as on a tablet and on Accueil.
                val hint = com.pocketstudio.ui.rememberScrollHint(listScroll)
                val tileRows: @Composable (Boolean, Boolean) -> Unit = { small, probe ->
                    entries.chunked(perRow).forEach { row ->
                        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            row.forEach { e -> PlusTile(e, Modifier.weight(1f).fillMaxHeight().then(if (probe) Modifier else Modifier.scrollHintItem(hint)), small, probe) { pick(e) } }
                            repeat(perRow - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
                if (tiles) androidx.compose.ui.layout.SubcomposeLayout(Modifier.fillMaxSize()) { c ->
                    val pad = 12.dp.roundToPx()
                    // The full tiles, measured unseen (never drawn, nothing said to TalkBack), as FitFaders does.
                    val fullHeight = if (perRow > 1) subcompose("probe") {
                        Column(Modifier.clearAndSetSemantics { }, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (leave != null) PlusLeaveRow(leave, probe = true)
                            tileRows(false, true)
                        }
                    }.first().measure(androidx.compose.ui.unit.Constraints(maxWidth = (c.maxWidth - 2 * pad).coerceAtLeast(0))).height else 0
                    val compact = perRow > 1 && fullHeight > (roomHeight - 24.dp).roundToPx()
                    // REP-TUTO-6: on a very low page (the tutorial's card over it, big letters) the « ↓ n autres » strip took the
                    // only room a tile had: none there, the row cut by the fold says more stands below.
                    val low = roomHeight < PLUS_LOW_PAGE * fontScale.coerceAtLeast(1f)
                    val main = subcompose("tiles") {
                        PlusFrame(hint, chip = !low) {
                            Box(Modifier.fillMaxSize().testTag(if (perRow == 1) "plus_tiles_list" else if (compact) "plus_tiles_compact" else "plus_tiles_full").verticalScroll(hint.scroll).padding(12.dp)) {
                                // The fold only counts when the rows do not all fit: the chip's strip is there then.
                                FoldColumn(fold = if (low) Dp.Infinity else roomHeight - 12.dp - PLUS_HINT_STRIP, below = roomHeight - 12.dp, minHeight = roomHeight - 24.dp, gap = 6.dp) {
                                    if (leave != null) PlusLeaveRow(leave) else Spacer(Modifier.height(0.dp))
                                    // Tour 5, lot « moyens »: with big text (Taille 130 %, the phone's font at 200 %) three tiles a
                                    // row cut their titles (« Bibliothèque de sons »): two a row, then the list, as the room allows.
                                    if (perRow > 1) tileRows(compact, false)
                                    else entries.forEach { e -> Box(Modifier.scrollHintItem(hint)) { PlusRow(e, selected = false) { pick(e) } } }
                                }
                            }
                        }
                    }.first().measure(c)
                    layout(main.width, main.height) { main.place(0, 0) }
                } else {
                    com.pocketstudio.ui.ScrollHintBox(hint, Modifier.fillMaxSize(), bottom = 4.dp) {
                        Column(Modifier.fillMaxSize().verticalScroll(hint.scroll).padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (leave != null) PlusLeaveRow(leave)
                            entries.forEach { e -> Box(Modifier.scrollHintItem(hint)) { PlusRow(e, selected = false) { pick(e) } } }
                        }
                    }
                }
            }
        } else {
            androidx.activity.compose.BackHandler(onBack = back)
            Column(Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp).background(Neon.Surface).clickable(role = Role.Button, onClick = back).padding(horizontal = 8.dp)
                        .testTag("plus_back"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = backLabel ?: tr("Revenir à Plus"), tint = Neon.Cyan)
                    Text(backLabel ?: tr("Plus"), style = MaterialTheme.typography.labelLarge, color = Neon.Cyan, modifier = Modifier.padding(start = 6.dp))
                    Text(" · " + page.label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Box(Modifier.weight(1f)) { content(page) }
            }
        }
    }
}

/**
 * Tour 7, D3: the Plus page's column. Its first child (the way back) on top; the rows under it at the page's foot when all
 * fit in [minHeight] (where a thumb reaches them), else stacked [gap] apart, a row that would cross [fold] (the Guide's
 * bar, under the page) pushed to start at [below]: no tile stands half hidden. V2-013: the fold is now the « ↓ n autres »
 * strip's top, [below] still the page's own foot.
 */
@Composable
private fun FoldColumn(fold: androidx.compose.ui.unit.Dp, below: androidx.compose.ui.unit.Dp, minHeight: androidx.compose.ui.unit.Dp, gap: androidx.compose.ui.unit.Dp, content: @Composable () -> Unit) {
    androidx.compose.ui.layout.Layout(content) { ms, c ->
        val ps = ms.map { it.measure(c.copy(minHeight = 0, maxHeight = androidx.compose.ui.unit.Constraints.Infinity)) }
        val gapPx = gap.roundToPx()
        val foldPx = fold.roundToPx()
        val minPx = minHeight.roundToPx()
        val ys = IntArray(ps.size)
        val rows = ps.drop(1)
        val rowsHeight = rows.sumOf { it.height } + gapPx * (rows.size - 1).coerceAtLeast(0)
        val head = ps.firstOrNull()?.height ?: 0
        // As the old SpaceBetween column: no gap owed under the way back when the rows fill the page.
        val end = if (head + rowsHeight <= minPx) {
            var y = minPx - rowsHeight
            for (i in 1 until ps.size) { ys[i] = y; y += ps[i].height + gapPx }
            minPx
        } else {
            var y = head
            for (i in 1 until ps.size) {
                if (y < below.roundToPx() && y + ps[i].height > foldPx) y = below.roundToPx() + gapPx
                ys[i] = y
                y += ps[i].height + gapPx
            }
            maxOf(minPx, y - gapPx)
        }
        layout(c.maxWidth, end) { ps.forEachIndexed { i, p -> p.place(0, ys[i]) } }
    }
}

/** The « ↓ n autres » chip's strip under the Plus page (its 48 dp, 4 above, 4 under). */
private val PLUS_HINT_STRIP = 56.dp

/** Under this height (at the font's own size) the Plus page has no room for the chip's strip (REP-TUTO-6). */
private val PLUS_LOW_PAGE = 200.dp

/** The Plus tiles' frame: with the « ↓ n autres » [chip] and its strip, or bare on a very low page. */
@Composable
private fun PlusFrame(hint: com.pocketstudio.ui.ScrollHintState, chip: Boolean, content: @Composable BoxScope.() -> Unit) {
    if (chip) com.pocketstudio.ui.ScrollHintBox(hint, Modifier.fillMaxSize(), bottom = 4.dp, content = content) else Box(Modifier.fillMaxSize(), content = content)
}

private const val PLUS_TILES_PER_ROW = 3

/** The room a tile's title needs at the least, in dp at the font's own size (« Bibliothèque » on two lines at most). */
private const val PLUS_TILE_TITLE_MIN_DP = 100f

/**
 * How many Plus tiles a row of [width] holds with [fontScale] (the phone's font size): three, fewer as the text grows,
 * 1 meaning the list of cards (an icon over a title, one a row, would only waste the room).
 */
internal fun plusTilesPerRow(width: androidx.compose.ui.unit.Dp, fontScale: Float): Int =
    (PLUS_TILES_PER_ROW downTo 2).firstOrNull { n ->
        // The list's padding (12 dp each side), 6 dp between tiles, 4 dp inside each tile's sides.
        ((width.value - 24f - 6f * (n - 1)) / n - 8f) / fontScale >= PLUS_TILE_TITLE_MIN_DP
    } ?: 1

/** An entry of the Plus page as a tile: its icon over its title (its line said to TalkBack as what a touch does). */
@Composable
private fun PlusTile(e: PlusEntry, modifier: Modifier, compact: Boolean = false, probe: Boolean = false, onClick: () -> Unit) {
    Column(
        modifier.heightIn(min = if (compact) 72.dp else 88.dp).clip(RoundedCornerShape(14.dp)).background(Neon.Surface)
            .border(1.dp, Neon.Outline, RoundedCornerShape(14.dp))
            // A probe (measured unseen, [PlusSpace]) is neither touched nor found by its tag.
            .then(if (probe) Modifier else Modifier.clickable(role = Role.Button, onClickLabel = e.line, onClick = onClick))
            .padding(horizontal = 4.dp, vertical = if (compact) 5.dp else 8.dp)
            .then(if (probe) Modifier else Modifier.testTag(if (e.page != null) "tool_${e.page.name}" else "plus_${e.key}")),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (compact) 3.dp else 6.dp, Alignment.CenterVertically),
    ) {
        Box(Modifier.size(if (compact) 30.dp else 36.dp).clip(RoundedCornerShape(10.dp)).background(Neon.Cyan.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
            Icon(e.icon, contentDescription = null, tint = Neon.Cyan)
        }
        // Its words whole, a little smaller before anything is cut (« Geluidenbibliotheek »).
        com.pocketstudio.ui.FitText(
            e.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 3, min = 11.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
    }
}

/** « ← Retour » over the Mode simple's Plus list: back where its ⋮ was touched. */
@Composable
private fun PlusLeaveRow(leave: () -> Unit, probe: Boolean = false) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(RoundedCornerShape(12.dp))
            .then(if (probe) Modifier else Modifier.clickable(role = Role.Button, onClick = leave).testTag("plus_leave"))
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Neon.Cyan)
        Text(tr("Retour"), style = MaterialTheme.typography.labelLarge, color = Neon.Cyan, modifier = Modifier.padding(start = 6.dp))
        Text(" · " + tr("Plus"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

@Composable
private fun PlusRow(e: PlusEntry, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 64.dp).clip(RoundedCornerShape(14.dp))
            .background(if (selected) Neon.Cyan.copy(alpha = 0.16f) else Neon.Surface)
            .border(1.dp, if (selected) Neon.Cyan else Neon.Outline, RoundedCornerShape(14.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag(if (e.page != null) "tool_${e.page.name}" else "plus_${e.key}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(Neon.Cyan.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
            Icon(e.icon, contentDescription = null, tint = Neon.Cyan)
        }
        Column(Modifier.weight(1f)) {
            // Its words whole (« Geluidenbibliotheek » with the phone's font at 200 %), smaller before anything is cut.
            com.pocketstudio.ui.FitText(e.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 3, min = 11.sp)
            Text(e.line, style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Neon.TextSecondary)
    }
}

// --- Mode simple: « Mon morceau »'s tracks --------------------------------------------------------------

/** A drum sound of « Mes pistes »'s Batterie (Mode simple): its pad and its name. */
class SimplePad(val lane: Int, val name: String)

/**
 * A track of « Mes pistes » (Mode simple): [key] as the song knows it, its mixer channel, its name in
 * everyday words; [pads]: the drums' own sounds (the Batterie only), each heard alone too.
 */
class SimpleTrack(
    val key: String, val ch: Int, val name: String, val color: Color, val volume: Float, val mute: Boolean, val solo: Boolean,
    val pads: List<SimplePad> = emptyList(),
    /** Owner (2026-11-04): its sheet offers « Supprimer la piste » (every track but the Batterie). */
    val deletable: Boolean = false,
    /** S23: a curve moves its volume while the song plays: said beside its fader. */
    val volumeCurve: Boolean = false,
)

class SimpleTracksActions(
    /** « Changer le son » of the track (the kit for the drums). */
    val changeSound: (String) -> Unit = {},
    val setVolume: (Int, Float) -> Unit = { _, _ -> },
    val toggleMute: (Int) -> Unit = {},
    val toggleSolo: (Int) -> Unit = {},
    /** « ▶ Écouter seule » of a track (its song key): alone in a loop at once, or stopped. */
    val listenAlone: (String) -> Unit = {},
    /** « ▶ Écouter seul » of one of the drums' sounds (its pad). */
    val listenPadAlone: (Int) -> Unit = {},
    /** « Mes pistes » keeps « Écouter seul » going while it shows (the returned call lets go). */
    val holdAlone: () -> (() -> Unit) = { {} },
    /** « Supprimer la piste » of a track (its song key), undoable. */
    val delete: (String) -> Unit = {},
    /** Lot BARRE-1, DIALOG-69: « Renommer » of an instrument's track (its song key, the new name); null: not offered. */
    val rename: ((String, String) -> Unit)? = null,
    /** « Choisir où elle joue » : the change to the mode Pro, where a track's parts are chosen; null: not offered. */
    val openPro: (() -> Unit)? = null,
    /** The song's own tracks (its voice, its drums…) are in the Remix: opens it; null: no song here. */
    val openSong: (() -> Unit)? = null,
) {
    companion object {
        /** [com.pocketstudio.app.rhythm.AloneListen.from] of a sound heard alone from « Mes pistes ». */
        const val FROM = "tracks"
    }
}

/**
 * « Mes pistes » under the song (Mode simple): a touch on a track's name changes its sound (the
 * kit for the drums); next to it, « ▶ Écouter seule » (the track alone in a loop, at once) and its
 * fader (its sheet: volume, « Couper »; the Batterie's sheet lists its sounds, each heard alone).
 * [listening]: what is heard alone now, and from where.
 */
@Composable
fun SimpleTracksCard(tracks: List<SimpleTrack>, actions: SimpleTracksActions, listening: com.pocketstudio.app.rhythm.AloneListen? = null) {
    var sheetFor by rememberSaveable { mutableStateOf<String?>(null) }
    val alone = listening?.target
    // Started here, it goes on while « Mes pistes » shows (another screen, a Guide card: it stops).
    com.pocketstudio.app.rhythm.HoldAlone(listening?.from == SimpleTracksActions.FROM, actions.holdAlone)
    fun trackAlone(t: SimpleTrack) = alone != null && alone == com.pocketstudio.app.rhythm.AloneTarget.ofSongKey(t.key)
    fun padAlone(lane: Int) = alone != null && alone.channels.isEmpty() && alone.pads == setOf(lane)
    NeonCard(Modifier.testTag("simple_tracks")) {
        SectionLabel(tr("Mes pistes"))
        Text(tr("Touche le nom d'une piste pour changer son son ; ▶ pour l'écouter seule."), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
        // Audit ultra round 1, n° 41 (seat D b, a tablet lying down: « Tegenmel/odie »): in a narrow card « ▶ Écouter seule »
        // keeps its icon alone, the name its room, never split mid-word.
        androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth()) {
        val measurer = androidx.compose.ui.text.rememberTextMeasurer()
        val density = androidx.compose.ui.platform.LocalDensity.current
        val nameStyle = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
        val labelStyle = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
        // The longest word of the names, and the button's words: both on the row, or the button keeps its icon alone.
        val word = with(density) { tracks.flatMap { it.name.split(' ') }.maxOfOrNull { measurer.measure(it, nameStyle).size.width }?.toDp() } ?: 0.dp
        val label = with(density) { measurer.measure(tr("Écouter seule"), labelStyle).size.width.toDp() }
        // Chantier 2: the link row's « Changer le son » on one line too (it went on two beside the whole button).
        val change = with(density) { measurer.measure(tr("Changer le son"), MaterialTheme.typography.bodySmall).size.width.toDp() }
        // Review of the lot (moyen n° 3): « Écouter seule » keeps its words, on two lines when one does not fit; its ▶ alone
        // only where even its longest word does not.
        // Tour 11, A4-L6: the words as the button shows them on two lines (cut at the first space: « Listen » over « on its own »).
        val labelWord = with(density) { measurer.measure(tr("Écouter seule").replaceFirst(' ', '\n'), labelStyle).size.width.toDp() }
        val oneLine = maxWidth >= ALONE_ROW_ROOM + maxOf(word, change) + label
        val narrow = maxWidth < ALONE_ROW_ROOM + maxOf(word, change) + labelWord
        // Tour 11, A4-L6 (« "Changer le son" tient sur une ligne »): when even the ▶ alone leaves the link row too little
        // room (big text, a narrow phone), the two buttons go under it, at the row's end.
        val stacked = narrow && maxWidth < STACKED_ROW_ROOM + maxOf(word, change)
        val underIconOnly = maxWidth < UNDER_ROW_ROOM + label
        // The card's own spacing between the rows (NeonCard: 8 dp).
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        tracks.forEachIndexed { i, t ->
            if (i > 0) HorizontalDivider(color = Neon.Outline.copy(alpha = 0.5f))
            // Lot C02, CMA-87: a microphone recording has no sound to change: its row opens its track.
            val mic = t.key.startsWith("audio:")
            // One drum heard alone: the row says which, the sheet that started it is closed by now.
            val drum = t.pads.firstOrNull { padAlone(it.lane) }
            val link: @Composable (Modifier) -> Unit = { m ->
                // Chantier 2 (G3): the track opens its sounds: the shared link row (its colour, its name, « Changer le son », ›).
                com.pocketstudio.ui.LinkRow(
                    t.name, onClick = { actions.changeSound(t.key) },
                    modifier = m.spot("simple_track_${t.key}", if (i == 0) tr("Changer le son") else null).testTag("simple_track_${t.key}"),
                    subtitle = if (t.mute) tr("coupée") else if (drum != null) tr("Écouté seul : %s", drum.name) else if (mic) tr("Ouvrir la piste") else tr("Changer le son"), subtitleColor = if (t.mute) Neon.Amber else Neon.TextSecondary,
                    clickLabel = if (mic) tr("Ouvrir %s", t.name) else tr("Changer le son de %s", t.name),
                    leading = { Box(Modifier.size(12.dp).background(t.color, CircleShape)) },
                )
            }
            val buttons: @Composable (Boolean, Boolean) -> Unit = { iconOnly, twoLines ->
                com.pocketstudio.app.rhythm.AloneButton(trackAlone(t), tr("Écouter seule"), t.name, "simple_alone_${t.key}", compact = true, iconOnly = iconOnly, twoLines = twoLines) { actions.listenAlone(t.key) }
                // A fader, not a loudspeaker (owner, APK 224: the 🔊 looked like « play » and stayed silent).
                IconButton(onClick = { sheetFor = t.key }, modifier = Modifier.spot("simple_volume_${t.key}").testTag("simple_volume_${t.key}")) {
                    // Audit ultra round 2 (n° 17, seat B d): « Supprimer » was behind a button named « Volume »: named for all it holds.
                    Icon(Icons.Filled.Tune, contentDescription = if (t.deletable) tr("Réglages de %s : volume, couper, supprimer", t.name) else tr("Réglages de %s : volume, couper", t.name), tint = if (t.mute) Neon.Amber else Neon.TextPrimary)
                }
            }
            if (stacked) {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    link(Modifier.fillMaxWidth())
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.End), verticalAlignment = Alignment.CenterVertically) {
                        buttons(underIconOnly, false)
                    }
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
                    link(Modifier.weight(1f))
                    buttons(narrow, !oneLine)
                }
            }
        }
        actions.openSong?.let { open ->
            HorizontalDivider(color = Neon.Outline.copy(alpha = 0.5f))
            com.pocketstudio.ui.LinkRow(
                tr("La voix et les pistes de la chanson"), onClick = open, modifier = Modifier.fillMaxWidth().testTag("simple_tracks_remix"),
                subtitle = tr("Elles sont dans le Remix"), clickLabel = tr("Ouvrir le Remix"),
            )
        }
        }
        }
    }
    sheetFor?.let { key ->
        val t = tracks.firstOrNull { it.key == key }
        if (t == null) sheetFor = null else SimpleTrackSheet(t, trackAlone(t), actions, ::padAlone) { sheetFor = null }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SimpleTrackSheet(t: SimpleTrack, alone: Boolean, actions: SimpleTracksActions, padAlone: (Int) -> Boolean, close: () -> Unit) {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ScaledBottomSheet(onDismissRequest = close, sheetState = state, containerColor = Neon.Surface, modifier = Modifier.testTag("simple_track_sheet")) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(t.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                TextButton(onClick = close) { Text(tr("Fermer")) }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(tr("Volume"), Modifier.weight(1f))
                Text(com.pocketstudio.app.mixer.faderWords(t.volume), style = MonoStyle, color = Neon.Cyan)
            }
            ProSlider(value = t.volume, onValueChange = { actions.setVolume(t.ch, it) }, label = tr("Volume de %s", t.name), valueText = com.pocketstudio.app.mixer.faderWords(t.volume), modifier = Modifier.testTag("simple_track_volume"))
            // S23: in the words the Mode complet says it with (ControlSpot).
            if (t.volumeCurve) Text(tr("Une courbe fait bouger ce réglage pendant la lecture."), style = MaterialTheme.typography.labelMedium, color = Neon.Amber, modifier = Modifier.testTag("simple_track_curve"))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                // « Écouter seule » plays at once (the loop of the part, the track alone): no ▶ to find first.
                com.pocketstudio.app.rhythm.AloneButton(alone, tr("Écouter seule"), t.name, "simple_track_solo") { actions.listenAlone(t.key) }
                // n° 21: the app's one mute button (speaker / crossed speaker, its word under it in Mode simple).
                MuteToggle(t.mute, t.name, "simple_track_mute", size = androidx.compose.ui.unit.DpSize(48.dp, 40.dp), caption = true) { actions.toggleMute(t.ch) }
                // A solo kept in the song by an older version: one touch takes it off.
                if (t.solo) FilterChip(selected = true, onClick = { actions.toggleSolo(t.ch) }, label = { Text(tr("Seule ✓")) }, colors = pillColors(), modifier = Modifier.heightIn(min = 48.dp).testTag("simple_track_kept_solo"))
            }
            // The Batterie: each of its sounds heard alone (the kick, the clap, the hats…).
            if (t.pads.isNotEmpty()) {
                Text(tr("Ses sons, un par un"), style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 4.dp))
                t.pads.forEach { pad ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(pad.name, style = MaterialTheme.typography.bodyLarge, color = Neon.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        com.pocketstudio.app.rhythm.AloneButton(padAlone(pad.lane), tr("Écouter seul"), pad.name, "simple_pad_alone_${pad.lane}") { actions.listenPadAlone(pad.lane) }
                    }
                }
            }
            TextButton(onClick = { close(); actions.changeSound(t.key) }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Icon(Icons.Filled.GraphicEq, contentDescription = null)
                // Lot C02, CMA-87: a microphone recording opens its track (its takes), it has no sound to change.
                Text("  " + if (t.key.startsWith("audio:")) tr("Ouvrir la piste") else tr("Changer le son"))
            }
            actions.openPro?.let { pro ->
                TextButton(onClick = { close(); pro() }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("simple_track_parts")) {
                    Icon(Icons.Filled.Tune, contentDescription = null)
                    Text("  " + tr("Choisir où elle joue (mode Pro)"))
                }
            }
            // Lot BARRE-1, DIALOG-69: an instrument's track is renamed from its sheet too (the Batterie keeps its name).
            val rename = actions.rename
            if (rename != null && t.key.startsWith("inst:")) {
                var asking by remember(t.key) { mutableStateOf(false) }
                TextButton(onClick = { asking = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("simple_track_rename")) {
                    Icon(Icons.Filled.Edit, contentDescription = null)
                    Text("  " + tr("Renommer"))
                }
                if (asking) {
                    // In the sheet itself, under its button (a dialog over the sheet would stack two windows).
                    var name by remember(t.key) { mutableStateOf(t.name) }
                    val done = { if (name.isNotBlank()) { asking = false; rename(t.key, name.trim()) } }
                    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        NameField(name, { name = it }, 24, tr("Nom"), modifier = Modifier.weight(1f).testTag("simple_track_name_field"), onDone = done, autoFocus = true)
                        TextButton(
                            onClick = done,
                            enabled = name.isNotBlank(),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("simple_track_rename_ok"),
                        ) { Text(tr("OK")) }
                    }
                }
            }
            // Owner (2026-11-04, « J'aimerais supprimer le synthé »): last, in red, away from the rest; Annuler brings it back.
            if (t.deletable) {
                HorizontalDivider(color = Neon.Outline.copy(alpha = 0.5f), modifier = Modifier.padding(top = 8.dp))
                TextButton(onClick = { close(); actions.delete(t.key) }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("simple_track_delete")) {
                    Icon(Icons.Filled.Delete, contentDescription = null, tint = Neon.RedText)
                    Text("  " + tr("Supprimer la piste (Annuler possible)"), color = Neon.RedText)
                }
            } else if (t.key == "drums") {
                Text(
                    tr("La batterie est la base du morceau : elle garde son nom et ne se supprime pas. Tu peux la couper ou changer ses sons."),
                    style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.padding(horizontal = 8.dp).testTag("simple_track_fixed"),
                )
            }
        }
    }
}

/**
 * « Mes pistes »: a row's room besides a name's word and « Écouter seule »'s words (dot, gaps, paddings, ▶, the fader),
 * and the link row's own (its paddings, its two gaps and the chevron: 12 + 4 + 10 + 10 + 20 dp, chantier 2).
 */
private val ALONE_ROW_ROOM = 12.dp + 12.dp + 12.dp + 46.dp + 48.dp + 8.dp + 56.dp

/** Tour 11, A4-L6: the row with the ▶ alone (the link row's 68 dp, two gaps, ▶ 44 dp, the fader 48 dp, a little slack). */
private val STACKED_ROW_ROOM = 68.dp + 8.dp + 44.dp + 48.dp + 6.dp

/** The buttons under the link row: « ▶ Écouter seule » keeps its words where they fit beside the fader. */
private val UNDER_ROW_ROOM = 46.dp + 4.dp + 48.dp + 4.dp
