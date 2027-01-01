@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class, androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.pocketstudio.app.session

import com.pocketstudio.ui.pressScale
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.foundation.relocation.bringIntoViewRequester
import com.pocketstudio.ui.ScaledAlertDialog

import com.pocketstudio.app.learn.spot
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.i18n.trCount
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import com.pocketstudio.ui.aspectRatioAtMost
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Stable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.drawBehind
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.key
import androidx.compose.material.icons.filled.GraphicEq
import com.pocketstudio.app.help.Glossary
import com.pocketstudio.model.Scene
import com.pocketstudio.model.sectionScene
import com.pocketstudio.model.songSections
import com.pocketstudio.model.SongPart
import com.pocketstudio.ui.HelpAbout
import com.pocketstudio.ui.FoldSection
import com.pocketstudio.ui.MonoStyle
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.NeonCard
import com.pocketstudio.ui.SectionLabel
import com.pocketstudio.ui.WithHelp
import com.pocketstudio.ui.fadingHorizontalScroll
import com.pocketstudio.ui.pillColors

class SessionScreenUi(
    /** Every scene slot A..X: null when it does not exist yet. */
    val scenes: List<Scene?>,
    val current: Int,
    val pending: Int?,
    val song: List<SongPart>,
    /** The song part playing, -1 when not playing the song. */
    val songIndex: Int,
    val playing: Boolean,
    val tempoBpm: Double,
    /** Time signature n/4. */
    val beatsPerBar: Int = 4,
    /** What the scene shown is (new and empty, a copy of another…), said under the grid. */
    val sceneInfo: String = "",
    /** The timeline's rows: every track a song part can switch off. */
    val rows: List<TimelineRow> = emptyList(),
    /** The part lit up as playing (-1 while a part taken out of the song finishes). */
    val shownSongIndex: Int = songIndex,
    /** The part that comes next while the song plays (-1: none, or the song ends). */
    val upcoming: Int = -1,
    /** At the song's end: start over (true) or stop (false). */
    val songLoops: Boolean = false,
    /** While the song plays, the screens follow it (true) or stay on the scene picked (false). */
    val followSong: Boolean = true,
    /** The song step playing (16ths from the song's start), -1 outside the song: read only when drawn. */
    val songStep: () -> Int = { -1 },
    /** Each part's length in steps (null: from [barsOf]). */
    val partSteps: List<Int>? = null,
    /** The part sheet of part (index), from the project (null: built from what this screen knows). */
    val sheetOf: (Int) -> PartSheetUi? = { null },
    /** L27 (SESSION-SYNTH-3): the project as it is now, so the part sheet says what a touch did (as on the timeline). */
    val project: () -> com.pocketstudio.model.Project? = { null },
    /** Versions of the song Live takes put aside (« Versions du morceau »). */
    val versions: Int = 0,
    /** Phase 37: each scene of the song with its chords' names (« Accords du morceau »); empty: not shown. */
    val chords: List<Pair<String, List<String>>> = emptyList(),
) {
    /** The part sheet of part [i]: from the project when given, else from the song and the scenes. */
    fun sheet(i: Int): PartSheetUi? = sheetOf(i) ?: song.getOrNull(i)?.let { part ->
        PartSheetUi(
            index = i, number = partNumber(i, song, ::label), title = title(part.scene), bars = barsOf(part), played = song.count { it.scene == part.scene }, first = i == 0,
            repeats = if (part.bars == null) part.repeats else null, songSize = song.size,
        )
    }

    /** Each part's length in steps, and where it starts. */
    val partLengths: List<Int> get() = partSteps ?: song.map { barsOf(it) * stepsPerBar }
    val partStarts: List<Int> get() = partLengths.runningFold(0) { a, b -> a + b }

    /** F40 (SEA-23): the part the song step [step] is in (the song loops), -1 outside the song. */
    fun partAt(step: Int): Int {
        val starts = partStarts
        val total = starts.last()
        if (step < 0 || total <= 0 || song.isEmpty()) return -1
        val s = step % total
        return starts.indexOfLast { it <= s }.coerceIn(0, song.lastIndex)
    }

    val stepsPerBar get() = beatsPerBar * 4
    fun barsOf(part: SongPart) = part.bars ?: ((scenes.getOrNull(part.scene)?.stepsFor(stepsPerBar) ?: stepsPerBar) / stepsPerBar * part.repeats)

    /** The section name of scene [i] ("Refrain"), or "". */
    fun label(i: Int): String = scenes.getOrNull(i)?.label.orEmpty()

    /** "A · Refrain", or "A" alone. */
    fun title(i: Int): String = Scene.NAMES.getOrElse(i) { "?" } + label(i).takeIf { it.isNotBlank() }?.let { " · ${Scene.shownLabel(it)}" }.orEmpty()

    /** F39, DIALOG-62: how many places of the song play part [i] (a rename changes them all). */
    fun playedCount(i: Int): Int = song.count { it.scene == i }

    /** F39, SEA-10: the name the song's plan gives part [i] (« Refrain », or its letter when unnamed). */
    fun planName(i: Int): String = label(i).takeIf { it.isNotBlank() }?.let { Scene.shownLabel(it) } ?: Scene.NAMES.getOrElse(i) { "?" }
}

/**
 * A timeline row: a track key (SongPart.DRUMS…), its name and colour. [spans]: an audio track's,
 * for each song part where its clip is really heard (fractions of the part); null for the other
 * tracks (a lit block plays all along). [peaks]: an audio take's waveform (0..1) when loaded, over
 * its [takeSteps]; [takeStart] the song step a song take starts at (-1: it starts again with each
 * stretch it is heard). [noWave]: the parts (indexes) that play something else than [peaks]: no curve in their blocks.
 */
class TimelineRow(
    val key: String,
    val name: String,
    val color: androidx.compose.ui.graphics.Color,
    val spans: List<List<ClosedFloatingPointRange<Float>>>? = null,
    val peaks: FloatArray? = null,
    val takeSteps: Int = 0,
    val takeStart: Int = -1,
    val noWave: Set<Int> = emptySet(),
)

class SessionActions(
    val select: (Int) -> Unit = {},
    val duplicate: () -> Unit = {},
    /** A new empty scene in the first free slot. */
    val newScene: () -> Unit = {},
    /** Empties the scene shown. */
    val clear: () -> Unit = {},
    /** REV-73: whether scene (index) can be taken out (empty, not the only one, nothing names it). */
    val canRemoveScene: (Int) -> Boolean = { false },
    /** REV-73: empty scene (index) taken out, the scenes after it closing up (one undo step). */
    val removeScene: (Int) -> Unit = {},
    /** Names scene (index) after a song section (blank: its letter alone). */
    val rename: (Int, String) -> Unit = { _, _ -> },
    /** Scene (first) dragged onto slot (second): moved or swapped, or put in its place (third: replace). */
    val moveScene: (Int, Int, Boolean) -> Unit = { _, _, _ -> },
    val addPart: (Int) -> Unit = {},
    /** A part playing scene (second) inserted at place (first). */
    val insertPart: (Int, Int) -> Unit = { _, _ -> },
    /** n° 24: a new part on a scene of its own (first: a copy of the scene shown, else empty), at place (second; null: the end). */
    val newPart: (Boolean, Int?) -> Unit = { _, _ -> },
    val duplicatePart: (Int) -> Unit = {},
    /** Part (first) moved to place (second). */
    val movePart: (Int, Int) -> Unit = { _, _ -> },
    val removePart: (Int) -> Unit = {},
    val setRepeats: (Int, Int) -> Unit = { _, _ -> },
    /** A touch on a part: the song plays from it (or it comes next). */
    val playPart: (Int) -> Unit = {},
    val toggleSong: () -> Unit = {},
    val togglePlay: () -> Unit = {},
    val setSongLoops: (Boolean) -> Unit = {},
    val setFollowSong: (Boolean) -> Unit = {},
    /** Live master effects (PerformanceFx parameter, value). */
    val performance: (Int, Float) -> Unit = { _, _ -> },
    /** The timeline: a track on or off in a song part. */
    val togglePartTrack: (Int, String) -> Unit = { _, _ -> },
    /** The timeline's long press: in part (first), track (second) plays scene (third). */
    val setPartScene: (Int, String, Int) -> Unit = { _, _, _ -> },
    val setBeatsPerBar: (Int) -> Unit = {},
    /** The Live page (full screen): every track's sections on pads, effects and 303 under the fingers. */
    val openLive: () -> Unit = {},
    /** « Ce qui joue »: everything acting on the sound of a scene (null: of the whole song). */
    val whatPlays: (Int?) -> Unit = {},
    /** « Ligne du temps »: the whole song, every track, full screen. */
    val openTimeline: () -> Unit = {},
    /** The part sheet: an intention done on part (index), one undo step. */
    val partIntent: (Int, PartIntent) -> Unit = { _, _ -> },
    /**
     * F38-B, DIALOG-39: « Toutes les N » of part (index): its part's editor opens (the part's notes are those of every
     * part playing it). Wired by the app (AppRoot), as the timeline's « Éditer ».
     */
    val openEditor: (Int) -> Unit = {},
    /** « Versions du morceau »: the songs Live takes put aside. */
    val openVersions: () -> Unit = {},
    /** Phase 37: « Accords du morceau ». */
    val openChords: () -> Unit = {},
)

/**
 * The song first (the arrangement), then the scenes it is made of, the timeline, and the live tools.
 * Phase 36: [arrangeOnly] in the Structure space (no way to Live nor to the timeline: Live is a
 * space of its own and the timeline is this view's other half); [simple] in the Mode simple (the
 * song and [tracks], the tracks' card, without the scenes nor the song's rare settings).
 */
@Composable
fun SessionScreen(
    ui: SessionScreenUi, actions: SessionActions, live: LivePadsUi? = null, liveActions: LivePadsActions = LivePadsActions(),
    arrangeOnly: Boolean = false,
    simple: Boolean = false,
    tracks: (@Composable () -> Unit)? = null,
    /** Above everything, in the first pane (the « Ligne du temps / Parties » switch). */
    top: (@Composable () -> Unit)? = null,
) {
    var renaming by rememberSaveable { mutableStateOf<Int?>(null) }
    val entries = !arrangeOnly && !simple
    // On a tablet the song stays on the left; the scenes, the timeline and the live tools on the right.
    com.pocketstudio.ui.AdaptivePanes(
        Modifier.testTag("session"),
        spacing = 12.dp,
        first = {
            top?.invoke()
            if (!arrangeOnly) RemixBack(ui)
            if (entries) LiveEntry(actions.openLive)
            if (entries) TimelineEntry(ui, actions)
            SongCard(ui, actions, simple, rename = { renaming = it })
            FloatingRoom()
        },
        // A wide screen: the live pads right under the scenes, in reach without scrolling.
        second = {
            if (simple) {
                tracks?.invoke()
            } else {
                ScenesCard(ui, actions, rename = { renaming = it })
                if (entries) LiveSection(live, liveActions, actions)
            }
            FloatingRoom()
        },
        // A phone keeps its order: the ways to Live and to the timeline, the song, the scenes, then the live tools.
        phone = {
            top?.invoke()
            if (!arrangeOnly) RemixBack(ui)
            if (entries) LiveEntry(actions.openLive)
            if (entries) TimelineEntry(ui, actions)
            // The Mode simple: the tracks first (their sounds and volumes, what a beginner changes), then the parts.
            if (simple) tracks?.invoke()
            SongCard(ui, actions, simple, rename = { renaming = it })
            if (!simple) {
                ScenesCard(ui, actions, rename = { renaming = it })
                if (entries) LiveSection(live, liveActions, actions)
            }
            FloatingRoom()
        },
    )
    renaming?.let { i -> RenameSceneDialog(i, ui.label(i), played = ui.playedCount(i), onDone = { label -> actions.rename(i, label); renaming = null }, onDismiss = { renaming = null }) }
}

/** X3: the page ends under « Mes bouts » (when the song shows it), so its last button scrolls clear of it. */
@Composable
private fun FloatingRoom() {
    val room = com.pocketstudio.app.remix.LocalFloatingRoom.current
    if (room > 0.dp) Spacer(Modifier.height(room).testTag("floating_room"))
}

/**
 * F53-C, CMA-09: the way back to the Remix under way (a song in this project, or a separation running), on top of
 * « Ma chanson »; it opens the Remix page as the separation's notification does. No remix: nothing.
 */
@Composable
private fun RemixBack(ui: SessionScreenUi) {
    val job by com.pocketstudio.app.remix.SeparationJob.state.collectAsState()
    val inSong = ui.rows.firstOrNull { it.key == com.pocketstudio.model.SongPart.REMIX || com.pocketstudio.model.Remix.stemOfKey(it.key) != null }
    val name = when (val s = job) {
        is com.pocketstudio.app.remix.SeparationState.Decoding -> s.name
        is com.pocketstudio.app.remix.SeparationState.Separating -> s.name
        is com.pocketstudio.app.remix.SeparationState.Analysing -> s.name
        is com.pocketstudio.app.remix.SeparationState.Done -> s.set.name
        is com.pocketstudio.app.remix.SeparationState.DownloadingModel -> ""
        else -> inSong?.name ?: return
    }
    val label = if (name.isBlank()) tr("Remix") else tr("Remix · %s", name)
    OutlinedButton(
        onClick = com.pocketstudio.app.remix.SeparationJob::requestOpen,
        modifier = Modifier.pressScale().fillMaxWidth().heightIn(min = 48.dp).testTag("session_back_remix"),
    ) {
        Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = Neon.Magenta)
        Text(label, Modifier.weight(1f).padding(horizontal = 8.dp), color = Neon.TextPrimary, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
    }
}

/** The way to the Live page: one wide button, on top. */
@Composable
private fun LiveEntry(open: () -> Unit) {
    Button(
        onClick = open,
        modifier = Modifier.pressScale().fillMaxWidth().heightIn(min = 56.dp).testTag("open_live"),
        colors = ButtonDefaults.buttonColors(containerColor = Neon.Cyan, contentColor = Neon.OnAccent),
    ) {
        Icon(Icons.Filled.PlayArrow, contentDescription = null)
        Column(Modifier.padding(start = 8.dp)) {
            Text(tr("Live : jouer les parties piste par piste"), style = MaterialTheme.typography.titleSmall)
            Text(tr("Pads de toutes les pistes, effets et 303 sous les doigts"), style = MaterialTheme.typography.bodySmall)
        }
    }
}

/**
 * The way to the « Ligne du temps »: a panel with the whole song in miniature (a stripe per
 * track, lit where it plays, the playhead moving); a touch opens it full screen.
 */
@Composable
private fun TimelineEntry(ui: SessionScreenUi, actions: SessionActions) {
    if (ui.song.isEmpty() || ui.rows.isEmpty()) return
    val shape = RoundedCornerShape(16.dp)
    val open = tr("Ouvrir la ligne du temps")
    Column(
        Modifier.fillMaxWidth().clip(shape)
            .background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Neon.SurfaceHigh, Neon.Surface)))
            .border(1.dp, Neon.Magenta.copy(alpha = 0.45f), shape)
            .clickable(role = Role.Button, onClickLabel = open, onClick = actions.openTimeline)
            .padding(12.dp)
            .testTag("open_timeline"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Timeline, contentDescription = null, tint = Neon.Magenta)
            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                ReadableHelp {
                    WithHelp(Glossary.TIMELINE) {
                        Text(tr("Ligne du temps"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Neon.TextPrimary)
                    }
                }
                Text(tr("Toutes les pistes du morceau, partie par partie, en plein écran"), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Neon.TextSecondary)
        }
        TimelineMiniMap(ui)
    }
}

/** The song in miniature: a thin stripe per track over its parts, lit where it plays; the playhead read when drawn. */
@Composable
private fun TimelineMiniMap(ui: SessionScreenUi) {
    val rows = ui.rows
    val lengths = ui.partLengths
    val starts = ui.partStarts
    val total = starts.last().coerceAtLeast(1)
    val track = Color.Black.copy(alpha = 0.25f)
    val playing = Neon.Magenta
    val head = Neon.TextPrimary
    val height = (rows.size * 7).coerceIn(28, 84).dp
    androidx.compose.foundation.Canvas(Modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(6.dp)).testTag("timeline_minimap")) {
        drawRect(track)
        val rowH = size.height / rows.size
        val gap = 1.dp.toPx()
        // F40 (SEA-23): lit where the song step is, as the part rows say it.
        val shown = ui.partAt(ui.songStep()).takeIf { ui.playing && ui.shownSongIndex >= 0 && it >= 0 } ?: ui.shownSongIndex
        ui.song.forEachIndexed { i, part ->
            val left = size.width * starts[i] / total
            val w = (size.width * lengths.getOrElse(i) { 0 } / total - gap).coerceAtLeast(1f)
            if (i == shown) drawRect(playing.copy(alpha = 0.18f), androidx.compose.ui.geometry.Offset(left, 0f), androidx.compose.ui.geometry.Size(w, size.height))
            rows.forEachIndexed { r, row ->
                if (!part.shows(row.key)) return@forEachIndexed
                drawRect(
                    row.color.copy(alpha = if (i == shown) 0.95f else 0.7f),
                    androidx.compose.ui.geometry.Offset(left, r * rowH + gap / 2), androidx.compose.ui.geometry.Size(w, (rowH - gap).coerceAtLeast(1f)),
                )
            }
        }
        val s = ui.songStep()
        if (s >= 0) {
            val x = size.width * (s + 1).toFloat() / total
            drawLine(head, androidx.compose.ui.geometry.Offset(x, 0f), androidx.compose.ui.geometry.Offset(x, size.height), 2.dp.toPx())
        }
    }
}

/** Lot CAPTURES-SUITE, S1: the parts playing the same chords, named together on one entry, in the song's order. */
/** The song's size last shown, and the folded row opened because a part was just added to it. */
private class SectionGrowth(var size: Int) {
    var key: String? = null

    /** Whether the song grew since the last time; a song that shrank forgets the row opened. */
    fun seen(now: Int): Boolean {
        val grew = now > size
        if (now != size) key = null
        size = now
        return grew
    }
}

/** How many parts each line of [sameChordsTogether] holds, in its order. */
internal fun sameChordsSizes(parts: List<Pair<String, List<String>>>): List<Int> = parts.groupBy { it.second }.map { it.value.size }

internal fun sameChordsTogether(parts: List<Pair<String, List<String>>>): List<Pair<String, List<String>>> =
    parts.groupBy { it.second }.map { (chords, same) -> same.joinToString(", ") { it.first } to chords }

@Composable
private fun LiveSection(live: LivePadsUi?, liveActions: LivePadsActions, actions: SessionActions) {
    FoldSection(tr("Jouer en direct")) {
        if (live != null) LivePadsCard(live, liveActions)
        LivePad(actions.performance)
    }
}

@Composable
private fun SongCard(ui: SessionScreenUi, actions: SessionActions, simple: Boolean = false, rename: (Int) -> Unit = {}) {
    var inserting by rememberSaveable { mutableStateOf<Int?>(null) }
    // REP-TUTO-6: how much of this card is on the screen (plain: read only after an add).
    val seenOfCard = remember { floatArrayOf(Float.MAX_VALUE) }
    NeonCard(accent = Neon.Magenta, modifier = Modifier.onGloballyPositioned { seenOfCard[0] = it.boundsInRoot().height }) {
        ReadableHelp { SectionLabel(tr("Le morceau"), color = Neon.Magenta, help = Glossary.songFor(simple)) }
        // Tour 10, F106 (8 parts in the Mode avancé, 130 %): the room the tuto keeps over the add buttons is measured
        // from the help sentence's top, so the sentence stays whole under the top bar (72 dp cut its first line).
        var helpTop by remember { mutableStateOf<Float?>(null) }
        Text(
            when {
                // Tour 6, N14 (seats C b #19, E c #27): « vide » was said while a part played in a loop: the order is empty,
                // not the music. Said with words already in every language.
                // Tour 7 lot 2 D5: a voice put on an audio track from the Remix is music too, in no part.
                ui.song.isEmpty() && (ui.playing || ui.scenes.any { it != null && !it.isEmpty } || ui.rows.any { it.takeSteps > 0 }) ->
                    tr("La ligne du temps met tes parties dans l'ordre, chacune avec sa durée en mesures.") + " " + tr("Ajoute-les dans l'ordre.")
                ui.song.isEmpty() -> tr("Ton morceau est vide : ajoute tes parties dans l'ordre où elles jouent (Intro, Couplet, Refrain…).")
                // F104: a touch opens the part's settings; ▶ plays it.
                ui.songIndex >= 0 -> tr("Touche une partie pour régler sa longueur ; ▶ la joue juste après celle en cours.")
                else -> tr("Touche une partie pour régler sa longueur ; ▶ écoute le morceau à partir d'elle.")
            } + (
                // V1-251: a part in several pieces opens on them: its length is one touch further, on a piece.
                if (songSections(ui.song, ui.scenes.map { it?.label.orEmpty() }).any { it.count() > 1 })
                    " " + tr("Une partie en plusieurs bouts s'ouvre d'abord : touche ensuite un bout.") else ""
            ),
            style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
            // F106 (seats t9-12, t9-36): named so the tuto's missions can point at it.
            // Tour 9 L6: when it speaks of the parts, it explains their touch and their ▶ (no « ? » needed beside them).
            modifier = Modifier.onGloballyPositioned { helpTop = it.positionInRoot().y }.spot(SONG_HELP_SPOT)
                .then(if (ui.song.isNotEmpty()) Modifier.semantics { set(HelpAbout, listOf("part_open_#", "part_play_#", "song_section_open_#", "song_section_play_#")) } else Modifier)
                .testTag("song_help"),
        )
        // F39, SEA-10 (tour 9, a long song: six screens of rows to find where the chorus comes): the song's plan in one
        // or two lines above its rows, consecutive repeats of a part folded (« Couplet ×2 »).
        if (ui.song.size >= 3) Text(
            tr("Plan : %s", songOutlineWords(songPlanNames(ui.song, ui.scenes.map { it?.label.orEmpty() }, ui::planName))),
            style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, maxLines = 3, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.testTag("song_outline"),
        )
        // What Live takes put aside: one touch to see and bring back an earlier song.
        if (ui.versions > 0) {
            TextButton(onClick = actions.openVersions, modifier = Modifier.heightIn(min = 48.dp).testTag("song_versions")) {
                Text(tr("Versions du morceau (%d)", ui.versions), color = Neon.TextPrimary)
            }
        }
        // Where the song is (time, bar, a line over the parts). Lot CAPTURES-SUITE, S1: the clock and the chords' strip
        // sit above the parts again (under the buttons they fell off a phone's view at 130 %). Above the parts, what an
        // add makes appear is taken back by the add's own scroll (D08): the buttons stay under the finger, the new part
        // shows right above them (T3 only forbade them between the parts and the buttons).
        val totalBars = ui.song.sumOf { ui.barsOf(it) }
        if (totalBars > 0) SongClock(ui, totalBars)
        // Phase 37: the song's chords, every part, a touch from changing them all.
        // S1: parts with the same chords share one line (« A · Intro, B · Couplet »), so the strip above them stays short
        // and the first part stays in a phone's view (SpacesTest).
        if (ui.song.isNotEmpty() && ui.chords.isNotEmpty()) SongChordsStrip(sameChordsTogether(ui.chords), sameChordsSizes(ui.chords), actions.openChords)
        // Tour 8, R (seat 3a #23): the part just added is brought into view whole too (on a small screen, the buttons
        // below brought into view pushed it above the top edge).
        val lastRow = remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
        // How much of the last part is on the screen (Tour 11, G2c, below).
        var lastShown by remember { mutableStateOf(0f) }
        val lastTop = remember { floatArrayOf(0f) }
        val lastModifier = Modifier.bringIntoViewRequester(lastRow).onGloballyPositioned { lastShown = it.boundsInRoot().height; lastTop[0] = it.positionInRoot().y }
        // F41, SEA-34 (seat t9-18, detroit ch. 9 « song_phrases », foldable): at the tuto's lengths step the rows were
        // under its panel, the last one (Fin) out of reach without scrolling. Once the step's own reveal has settled,
        // the last part's row (with its − / +) is brought into the view the panel leaves.
        val lengthsStep = com.pocketstudio.app.tuto.TutoHints.active && com.pocketstudio.app.tuto.TutoHints.partLength
        LaunchedEffect(lengthsStep, ui.song.isEmpty()) {
            if (lengthsStep && ui.song.isNotEmpty()) {
                kotlinx.coroutines.delay(LENGTHS_SETTLE_MS)
                runCatching { lastRow.bringIntoView() }
            }
        }
        // C4: the pieces a part was written in (« Groove 2 », « Drop + », a mixed piece) show as one row, folded.
        val labels = ui.scenes.map { it?.label.orEmpty() }
        // L27 (MODELE-4): a folded row is known by its part and which of that part's rows it is, never by its number:
        // a part added before it does not open or fold another one.
        var opened by rememberSaveable { mutableStateOf(emptyList<String>()) }
        // L28 (REV-86, acidcore 5): the part whose sheet is open, kept here, not in its row: « Monter » / « Descendre »
        // keep the sheet open and it follows its part to its new place.
        var openPart by rememberSaveable { mutableStateOf(-1) }
        // Its sheet opened from the row of a part in several pieces (the whole part, not its first piece).
        var openWhole by rememberSaveable { mutableStateOf(false) }
        var renameScene by rememberSaveable { mutableStateOf(-1) }
        // V1-004: « Renommer » from the row of a part in several pieces names them all.
        var renameWhole by rememberSaveable { mutableStateOf(false) }
        // V1-054: the sheet was opened from a part's own row, not from one of its unfolded pieces: moved next to a part of
        // the same name, it is that card's sheet, and renames it whole.
        var openCard by rememberSaveable { mutableStateOf(false) }
        // F38, DIALOG-38: what a « Dupliquer » made, said here (the sheet is gone), until the song changes again.
        var copySaid by remember { mutableStateOf<Pair<Int, String>?>(null) }
        val copied: (Int, String) -> Unit = { added, title -> copySaid = (ui.song.size + added) to copySaidText(title) }
        // Once the song has another length than the copy left it with, the message is forgotten (not shown again later).
        LaunchedEffect(ui.song.size) { if (copySaid?.first != ui.song.size) copySaid = null }
        val seen = HashMap<Int, Int>()
        // A part just added to a row of its own part shows open: the new part is in view, not folded away (T9 add).
        val growth = remember { SectionGrowth(ui.song.size) }
        var refold by remember { mutableStateOf(0) }
        val countWidth = countWidth(ui)
        refold.let { } // Read here: a touch that folds the row just opened draws the card again.
        val grew = growth.seen(ui.song.size)
        songSections(ui.song, labels).forEach { section ->
            val pieces = section.map { ui.song[it] }
            // L27 (MODELE-3): the same part put several times by hand is one row too.
            val grouped = section.count() > 1
            val base = sectionScene(pieces[0].scene, labels)
            val sectionKey = "$base#${seen.merge(base, 1, Int::plus)}"
            if (grew && grouped && section.last == ui.song.lastIndex) growth.key = sectionKey
            // A row's state (its open sheet) follows its index, as it did before the grouping: a part moved by an add
            // (« Montée avant ») never shows the sheet opened on another part.
            if (!grouped) section.forEach { i -> key(i) {
                PartRow(i, ui.song[i], ui, actions, countWidth, openSheet = { openPart = i; openWhole = false; openCard = true }, modifier = if (i == ui.song.lastIndex) lastModifier else Modifier)
            } } else {
                val open = sectionKey in opened || sectionKey == growth.key
                key("section", section.first) { SectionRow(section, base, ui, actions, open, openSheet = { openPart = section.first; openWhole = true; openCard = true },
                    toggle = {
                        if (open && sectionKey == growth.key) { growth.key = null; refold++ }
                        opened = if (open) opened - sectionKey else opened + sectionKey
                    },
                    modifier = if (!open && section.last == ui.song.lastIndex) lastModifier else Modifier) }
                if (open) section.forEach { i -> key(i) {
                    // F41-B (SEA-85): the pieces of a part say which one they are (« Bout 2 · A · Intro »), in order.
                    PartRow(i, ui.song[i], ui, actions, countWidth, openSheet = { openPart = i; openWhole = false; openCard = false }, piece = i - section.first + 1,
                        modifier = Modifier.padding(start = 16.dp).then(if (i == ui.song.lastIndex) lastModifier else Modifier))
                } }
            }
        }
        copySaid?.takeIf { it.first == ui.song.size }?.let { (_, text) ->
            Text(text, style = MaterialTheme.typography.bodyMedium, color = Neon.TextPrimary, modifier = Modifier.padding(vertical = 4.dp).testTag("part_copy_said"))
        }
        if (openPart in ui.song.indices) PartSheetHost(openPart, ui.song[openPart], openWhole, openCard, ui, actions, insertAfter = { inserting = it },
            close = { openPart = -1 }, rename = { renameScene = it; renameWhole = openCard && inPieces(ui.song, labels, openPart) }, moved = { openPart = it }, copied = copied)
        // Round 3, n° 35: the part's name, from its own sheet (its brick's name: every part of that brick is renamed).
        if (renameScene >= 0) RenameSceneDialog(renameScene, ui.label(renameScene),
            played = if (renameWhole) songSections(ui.song, labels).count { sectionScene(ui.song[it.first].scene, labels) == renameScene } else ui.playedCount(renameScene),
            pieceOf = if (renameWhole) null else pieceOfPart(ui.song, labels, renameScene)?.let(ui::title),
            onDone = { label ->
                if (renameWhole) wholePartNames(labels, renameScene, label).forEach { (i, name) -> actions.rename(i, name) } else actions.rename(renameScene, label)
                renameScene = -1
            }, onDismiss = { renameScene = -1 })
        // Testers (lot « tuto 3 »): each part added pushes these buttons down (a row more above, the chords' strip).
        // Tour 9, D08 (~19 seats): bringing them back into view after a frame made the list jump. Now the screen scrolls
        // by what the add pushed them, in the same layout pass: the button touched stays under the finger.
        val addRow = remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
        val scroller = remember { androidx.compose.ui.input.nestedscroll.NestedScrollDispatcher() }
        val noScroll = remember { object : androidx.compose.ui.input.nestedscroll.NestedScrollConnection {} }
        val songSize by rememberUpdatedState(ui.song.size)
        // Where the buttons were (y in the root) and the song's size the add is waiting for.
        var anchor by remember { mutableStateOf<Pair<Float, Int>?>(null) }
        var addRowY by remember { mutableStateOf(0f) }
        var added by remember { mutableStateOf(false) }
        // Tour 9, T3 (ch11, a short view over the tuto's panel): set when the add's own scroll kept the buttons in place
        // (the screen took all of it); the buttons' bring-into-view below then moved them again, away from the finger.
        var compensated by remember { mutableStateOf(false) }
        // F14, SEA-01 (tour 9, simple mode and Structure on a phone): from an empty song near the top, the first add
        // makes the clock and the chords' strip appear above; the screen could not scroll that far (the page was too
        // short) and the buttons fell 150 px under the finger. What the screen could not take is room added under the
        // card ([slack]), then scrolled away a frame later ([owed]): the buttons go back under the finger.
        var slack by remember { mutableStateOf(0f) }
        var owed by remember { mutableStateOf(0f) }
        LaunchedEffect(ui.song.isEmpty()) { if (ui.song.isEmpty()) { slack = 0f; owed = 0f } }
        // REP-TUTO-6 (seats of the tutorial on a phone lying down, 8 swipes to lay a song out): the part to add next.
        val nextPart = if (com.pocketstudio.app.tuto.TutoHints.active) com.pocketstudio.app.tuto.TutoHints.nextPart else null
        val nextButton = remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
        val nextBottom = remember { floatArrayOf(0f) }
        val nextNow by rememberUpdatedState(nextPart)
        var addedHere by remember { mutableStateOf(false) }
        fun touched() { addedHere = true; added = true; compensated = false; owed = 0f; anchor = addRowY to (ui.song.size + 1) }
        LaunchedEffect(ui.song.size) {
            if (added) {
                added = false
                androidx.compose.runtime.withFrameNanos { }
                // The room under the card is laid out, then scrolled away (a few frames at most).
                repeat(4) { if (owed > 0f) androidx.compose.runtime.withFrameNanos { } }
                anchor = null
                // The buttons kept their place: bringing them into view again moved them off the finger (T3).
                if (!compensated) runCatching { addRow.bringIntoView() }
                // A no-op when both fit; otherwise the new part wins, the buttons start right under it. Tour 11, G2c
                // (seat Cb, 161): not when the buttons were kept under the finger and the new part already shows: a tall
                // new row (its − / + on a second line) brought in whole pushed them 47 px down, the next touch fell in the
                // void. A part out of sight still wins (Tour 8, R).
                // REP-TUTO-6: nor when the view cannot hold it and the button of the tutorial's next part: that one stays.
                val room = nextNow == null || nextBottom[0] - lastTop[0] <= seenOfCard[0]
                if ((!compensated || lastShown < 1f) && room) runCatching { lastRow.bringIntoView() }
                compensated = false
            }
        }
        // Once the add's own moves are over: the next part's button whole over the panel. A no-op when it is already.
        // The first one too, on an empty song, after the way the tutorial brought the page here.
        val spots = com.pocketstudio.app.learn.LocalSpots.current
        LaunchedEffect(ui.song.size, nextPart) {
            if (nextPart == null || (!addedHere && ui.song.isNotEmpty())) return@LaunchedEffect
            repeat(NEXT_PART_FRAMES) { androidx.compose.runtime.withFrameNanos { } }
            var left = NEXT_PART_WAIT
            while ((spots?.revealing ?: 0) > 0 && left-- > 0) androidx.compose.runtime.withFrameNanos { }
            nextButton.bringIntoView()
        }
        // F100: one title before and after an add (« à la fin » and its change read as a new list).
        Text(tr("Ajouter :"), style = MaterialTheme.typography.bodyMedium)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.nestedScroll(noScroll, scroller).bringIntoViewRequester(addRow)
                .onGloballyPositioned { c ->
                    val y = c.positionInRoot().y
                    val wait = anchor
                    if (wait != null && songSize >= wait.second && kotlin.math.abs(y - wait.first) > 0.5f) {
                        anchor = null
                        // Content up by what it moved down: a drag of the same length upwards, given to the screen's scroll.
                        val push = androidx.compose.ui.geometry.Offset(0f, wait.first - y)
                        val took = scroller.dispatchPostScroll(androidx.compose.ui.geometry.Offset.Zero, push, androidx.compose.ui.input.nestedscroll.NestedScrollSource.UserInput)
                        compensated = kotlin.math.abs(took.y - push.y) < 1f
                        // SEA-01: the rest, once the room under the card lets the screen scroll that far.
                        val rest = took.y - push.y
                        if (!compensated && push.y < 0f && rest > 0f) { slack += rest; owed = rest }
                    } else addRowY = y
                }
                .spot("song_add", roomAbove = addRoom(helpTop, addRowY, ui.song.isEmpty()), leastShown = ADD_ROWS).testTag("song_add"),
        ) {
            ui.scenes.forEachIndexed { i, s ->
                if (s != null) AddPartButton(i, ui, enabled = ui.song.size < SongPart.MAX_PARTS, add = { touched(); actions.addPart(i) }, rename = rename, whatPlays = { actions.whatPlays(i) },
                    modifier = if (i == nextPart) Modifier.bringIntoViewRequester(nextButton).onGloballyPositioned { nextBottom[0] = it.positionInRoot().y + it.size.height } else Modifier)
            }
            NewPartButtons(ui, enabled = ui.song.size < SongPart.MAX_PARTS) { copy -> touched(); actions.newPart(copy, null) }
        }
        // Tour 9, series 4, T3 (seat f, ch12, phone360 over the tuto's panel): what the first add made appear between
        // the parts and the buttons (the clock, the chords' strip, the repeats' help) pushed them by a third of the view,
        // and the new part could not show above buttons kept under the finger. The help sits under the buttons, the clock
        // and the chords above the parts (S1): an add only puts its row above the buttons.
        // Tour 8, T0c (seat 3a #14): why − / + can be greyed (a fixed length, or one repeat left), near them;
        // above the parts it pushed the first one off a phone's screen (SpacesTest).
        if (ui.song.isNotEmpty()) {
            Text(
                tr("− raccourcit, + allonge. − gris : la partie joue déjà une seule fois ou une mesure."),
                style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.testTag("song_repeats_help"),
            )
            // F39, SEA-11: a greyed « Une fois de plus » (the part already plays its most) says why.
            if (ui.song.any { it.bars == null && it.repeats >= SongPart.MAX_REPEATS }) Text(
                trCount(
                    SongPart.MAX_REPEATS, "+ gris : une partie se répète 1 fois au plus. Pour plus, ajoute-la encore une fois.",
                    "+ gris : une partie se répète %d fois au plus. Pour plus, ajoute-la encore une fois.",
                ),
                style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.testTag("song_repeats_max"),
            )
            // V1-161: so does a greyed « + » on a part set in bars, at its longest.
            if (ui.song.any { (it.bars ?: 0) >= SongPart.MAX_BARS }) Text(
                tr("+ gris : la partie a déjà son maximum de mesures. Pour plus, ajoute-la encore une fois."),
                style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.testTag("song_bars_max"),
            )
        }
        // ▶ in the top bar plays the song (a part touched above plays from it): no second button here.
        // Everything acting on the sound (effects, sends, curves), each with a way to where it is set.
        val playingScene = ui.song.getOrNull(ui.shownSongIndex)?.scene
        OutlinedButton(
            onClick = { actions.whatPlays(playingScene) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("song_what_plays"),
        ) {
            Icon(Icons.Filled.GraphicEq, contentDescription = null, modifier = Modifier.size(18.dp))
            Text("  " + if (playingScene != null) tr("Ce qui joue dans %s", ui.title(playingScene)) else tr("Ce qui joue dans le morceau"), color = Neon.TextPrimary, maxLines = 3, overflow = TextOverflow.Ellipsis)
        }
        if (!simple) FoldSection(tr("Réglages du morceau"), subtle = true, spacing = 8.dp) {
            ChoiceRow(tr("À la fin :"), tr("s'arrêter"), tr("recommencer"), ui.songLoops, actions.setSongLoops, "song_end")
            ChoiceRow(tr("Pendant la lecture :"), tr("suivre le morceau"), tr("rester sur ma partie"), !ui.followSong, { actions.setFollowSong(!it) }, "follow")
            Text(
                if (ui.followSong) tr("Les écrans montrent la partie qui joue.")
                else tr("Les écrans restent sur la partie choisie : tu la modifies pendant que le morceau continue."),
                style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
            )
            ReadableHelp {
                WithHelp(Glossary.TIME_SIGNATURE) {
                    Text(tr("Temps par mesure :"), style = MaterialTheme.typography.bodyMedium)
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                (2..7).forEach { b ->
                    FilterChip(
                        selected = ui.beatsPerBar == b, onClick = { actions.setBeatsPerBar(b) }, label = { Text("$b/4") },
                        colors = pillColors(), modifier = Modifier.testTag("meter_$b"),
                    )
                }
            }
            Text(
                tr("4/4 pour la plupart des morceaux, 3/4 pour une valse, 6/4 ou 7/4 pour des rythmes plus rares."),
                style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
            )
        }
        // SEA-01: the room the first add needs under the card, and the scroll owed once it is laid out.
        if (slack > 0f) {
            val density = androidx.compose.ui.platform.LocalDensity.current
            Spacer(Modifier.height(with(density) { slack.toDp() }).testTag("song_add_room").onGloballyPositioned {
                val due = owed
                if (due > 0f) {
                    owed = 0f
                    val took = scroller.dispatchPostScroll(androidx.compose.ui.geometry.Offset.Zero, androidx.compose.ui.geometry.Offset(0f, -due), androidx.compose.ui.input.nestedscroll.NestedScrollSource.UserInput)
                    compensated = kotlin.math.abs(took.y + due) < 1f
                }
            })
        }
    }
    inserting?.let { after ->
        ScenePickerDialog(
            title = partNumber(after, ui.song, ui::label)?.let { tr("Insérer après la partie %d", it) } ?: tr("Insérer après"),
            ui = ui,
            onPick = { scene -> actions.insertPart(after + 1, scene); inserting = null },
            onNew = { copy -> actions.newPart(copy, after + 1); inserting = null },
            onDismiss = { inserting = null },
        )
    }
}

/** The frames an add's own scrolls take before the tutorial's next part is brought in sight (REP-TUTO-6). */
private const val NEXT_PART_FRAMES = 6

/** The most frames a reveal under way is waited for before it. */
private const val NEXT_PART_WAIT = 90

/** What an added part's row needs over the add buttons. */
private val ADDED_ROW = 72.dp

/** The first two rows of the add buttons in a very big font (C18T-53, V1-114). */
private val ADD_ROWS = 144.dp

/**
 * Tour 10, F106: the room kept over the add buttons when the tuto shows them. With no part yet, from the help sentence's
 * top (it sits right above them); otherwise the 72 dp the added part's row needs.
 */
@Composable
private fun addRoom(helpTop: Float?, addTop: Float, empty: Boolean): androidx.compose.ui.unit.Dp {
    val min = ADDED_ROW
    if (!empty || helpTop == null || addTop <= helpTop) return min
    return maxOf(min, with(androidx.compose.ui.platform.LocalDensity.current) { (addTop - helpTop).toDp() } + 4.dp)
}

/** "1:05" from seconds. */
private fun clock(seconds: Int) = "%d:%02d".format(seconds / 60, seconds % 60)

/**
 * F102: « + A · Intro » adds the part on a touch; a long press opens its menu (rename, what plays in it) and adds nothing
 * (an OutlinedButton took a long press for a touch). Drawn as the outlined buttons beside it.
 */
@Composable
private fun AddPartButton(i: Int, ui: SessionScreenUi, enabled: Boolean, add: () -> Unit, rename: (Int) -> Unit, whatPlays: () -> Unit, modifier: Modifier = Modifier) {
    var menu by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(50)
    Box(modifier) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.heightIn(min = 48.dp).padding(vertical = 4.dp).clip(shape)
                .border(1.dp, if (enabled) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.outline.copy(alpha = 0.38f), shape)
                .combinedClickable(
                    enabled = enabled, role = Role.Button, onLongClickLabel = tr("Plus d'actions"),
                    onLongClick = { menu = true }, onClick = add,
                )
                .padding(horizontal = 24.dp, vertical = 10.dp).testTag("add_part_$i"),
        ) {
            Text(
                "+ ${ui.title(i)}", maxLines = 1, softWrap = false, style = MaterialTheme.typography.labelLarge,
                color = if (enabled) Neon.TextPrimary else Neon.TextPrimary.copy(alpha = 0.38f),
            )
        }
        com.pocketstudio.ui.ScaledDropdownMenu(expanded = menu, onDismissRequest = { menu = false }, modifier = Modifier.testTag("add_part_menu")) {
            DropdownMenuItem(text = { Text(tr("Renommer")) }, onClick = { menu = false; rename(i) }, modifier = Modifier.testTag("add_part_menu_rename"))
            DropdownMenuItem(text = { Text(tr("Ce qui joue dans %s", ui.title(i))) }, onClick = { menu = false; whatPlays() }, modifier = Modifier.testTag("add_part_menu_what_plays"))
        }
    }
}

/** The parts an empty song starts with, offered by name (saved in French, as the sections are). */
private val FIRST_PARTS = listOf("Intro", "Couplet", "Refrain")

/**
 * Audit ultra round 1, n° 24 (seat B b gave up: « je ne trouvais nulle part comment créer une deuxième partie »):
 * « + Nouvelle partie » beside the parts already there: a copy of the part shown to change (the usual way to
 * a variation), or an empty one. The screens then show it.
 */
@Composable
private fun NewPartButtons(ui: SessionScreenUi, enabled: Boolean, onNew: (Boolean) -> Unit) {
    val free = ui.scenes.count { it == null || it.isEmpty } > 0 || ui.scenes.size < Scene.MAX
    // F103: a copy of an empty part is an empty part: only « vide » is offered then.
    if (ui.scenes.getOrNull(ui.current)?.isEmpty == false) {
        OutlinedButton(onClick = { onNew(true) }, enabled = enabled && free, colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = Neon.TextPrimary), modifier = Modifier.heightIn(min = 48.dp).testTag("add_part_new_copy")) {
            // F108: a long part name goes on a second line instead of being cut (Arabic, big font, small phone).
            Text(tr("+ Nouvelle partie (copie de %s)", ui.title(ui.current)))
        }
    }
    OutlinedButton(onClick = { onNew(false) }, enabled = enabled && free, colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = Neon.TextPrimary), modifier = Modifier.heightIn(min = 48.dp).testTag("add_part_new_empty")) {
        Text(tr("+ Nouvelle partie vide"))
    }
    // V2-238: an empty song's first part, by its name.
    if (ui.song.isEmpty()) FIRST_PARTS.forEach { name ->
        OutlinedButton(
            onClick = { com.pocketstudio.app.rhythm.AskedPartName.ask(name); onNew(false) }, enabled = enabled && free,
            colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = Neon.TextPrimary),
            modifier = Modifier.heightIn(min = 48.dp).testTag("add_part_new_${name.lowercase()}"),
        ) { Text("+ " + Scene.sectionName(name)) }
    }
}

/**
 * Where the song is: the time gone and the whole length, the bar and beat, and a line over the
 * whole song (its parts marked, the playhead moving). The words change once a beat at most; the
 * line is drawn from the step playing, read only when drawn.
 */
@Composable
private fun SongClock(ui: SessionScreenUi, totalBars: Int) {
    val spb = ui.stepsPerBar
    val totalSteps = ui.partStarts.last().coerceAtLeast(1)
    val beatSeconds = 60.0 / ui.tempoBpm
    // n° 23: rounded as the home and « Mes projets » round it (SongLength), not cut (« 0:04 » here, « 0:05 » there).
    val total = com.pocketstudio.model.SongLength.seconds(totalSteps.toLong(), ui.tempoBpm)
    // V1-228: a part looping past the song's end is heard at its place again: the time never passes the length.
    val beat by rememberWhenChanged(ui.songStep to totalSteps) { stepInSong(ui.songStep(), totalSteps).let { if (it < 0) -1 else it / 4 } }
    val playing = ui.playing && beat >= 0
    Row(Modifier.fillMaxWidth().testTag("song_clock"), verticalAlignment = Alignment.CenterVertically) {
        Text(
            if (playing) clock((beat * beatSeconds).toInt()) + " / " + clock(total)
            else trCount(totalBars, "1 mesure", "%d mesures") + " · " + clock(total),
            style = MonoStyle, fontSize = if (playing) 18.sp else MonoStyle.fontSize,
            color = if (playing) Neon.TextPrimary else Neon.TextSecondary, modifier = Modifier.weight(1f),
        )
        if (playing) {
            val beatsPerBar = (spb / 4).coerceAtLeast(1)
            Text(tr("mes. %1\$d.%2\$d", beat / beatsPerBar + 1, beat % beatsPerBar + 1) + " / " + totalBars, style = MonoStyle, fontSize = 18.sp, color = Neon.Magenta)
        }
    }
    val track = Neon.SurfaceHigh
    val done = Neon.Magenta
    val tick = Neon.Outline.copy(alpha = 0.55f)
    val head = Neon.TextPrimary
    val starts = ui.partStarts
    androidx.compose.foundation.Canvas(Modifier.fillMaxWidth().height(14.dp).testTag("song_progress")) {
        val h = 6.dp.toPx()
        val y = (size.height - h) / 2
        val r = androidx.compose.ui.geometry.CornerRadius(h / 2)
        drawRoundRect(track, androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Size(size.width, h), r)
        val s = stepInSong(ui.songStep(), totalSteps)
        val f = if (s < 0) 0f else (s + 1).toFloat() / totalSteps
        if (f > 0f) drawRoundRect(done, androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Size(size.width * f.coerceIn(0f, 1f), h), r)
        // Where each part starts.
        for (st in starts.drop(1).dropLast(1)) {
            val x = size.width * st / totalSteps
            drawLine(tick, androidx.compose.ui.geometry.Offset(x, 0f), androidx.compose.ui.geometry.Offset(x, size.height), 2f)
        }
        if (s >= 0) drawCircle(head, radius = size.height / 2, center = androidx.compose.ui.geometry.Offset(size.width * f.coerceIn(0f, 1f), size.height / 2))
    }
}

/** "2 mes." ("1 mes.": one bar, singular in other languages). */
private fun barsLabel(bars: Int) = com.pocketstudio.app.ui.barsShort(bars)

/**
 * A part's length on its row, always in bars first: « 8 mes.  ·  × 2 », « 32 mes. » (L28, acidcore gêne 12: « × 16 »
 * next to « 32 mes. » before). Non-breaking inside each piece.
 */
internal fun partLengthWords(part: SongPart, bars: Int): String = lengthWords(bars, if (part.bars == null) part.repeats else null)

/** F40 (SEA-20): a part's length as its row and its sheet both say it (« 4 mes. · × 2 »); [repeats] null: a part of its own length. */
internal fun lengthWords(bars: Int, repeats: Int?): String =
    barsLabel(bars).replace(' ', '\u00A0') + (if (repeats != null && repeats > 1) "  ·  ×\u00A0$repeats" else "")

/** What − ([by] −1) or + (+1) does on a part of its own length [bars]: one bar less or more (null: its repeats change instead, or no room). */
internal fun SongPart.lengthStep(bars: Int, by: Int): PartIntent? =
    if (this.bars == null) null else (bars + by).takeIf { it in 1..SongPart.MAX_BARS && it != bars }?.let { PartIntent.Bars(it) }

/** V1-228: the song step [step] back inside a song of [total] steps (a loop can go on past its end); -1 when nothing plays. */
internal fun stepInSong(step: Int, total: Int): Int = if (step < 0) -1 else if (total > 0) step % total else step

private val PIECE_TAIL = Regex("""( \d+)?( \+)?$""")
private val ENDS_WITH_NUMBER = Regex(""" \d+$""")

/** Whether [song]'s part [index] is one of several side by side that are one part for the listener (see [songSections]). */
private fun inPieces(song: List<SongPart>, labels: List<String>, index: Int): Boolean = songSections(song, labels).any { index in it && it.count() > 1 }

/** V1-004: the scene naming the whole part that [scene] is only a piece of in [song] (null: a part by itself). */
internal fun pieceOfPart(song: List<SongPart>, labels: List<String>, scene: Int): Int? =
    songSections(song, labels).firstOrNull { s -> s.any { song[it].scene == scene } && s.any { song[it].scene != scene } }?.let { sectionScene(scene, labels) }

/**
 * V1-004: [name] given to a whole part, its base [base] and its pieces (« Intro », « Intro 2 », « Intro + »): the names that
 * change, by index in [labels]. A piece keeps its number, so the row stays one row; a name another part has is never given
 * twice (the pieces join that part with the next free numbers). A blank [name] is every piece's.
 */
internal fun wholePartNames(labels: List<String>, base: Int, name: String): List<Pair<Int, String>> {
    val pieces = labels.indices.filter { it == base || (labels[it].isNotBlank() && sectionScene(it, labels) == base) }.sortedBy { it != base }
    val clean = name.replace(Regex("\\s+"), " ").trim().take(Scene.MAX_LABEL)
    if (clean.isBlank()) return pieces.map { it to "" }
    val taken = labels.filterIndexed { i, l -> i !in pieces && l.isNotBlank() }.toMutableSet()
    val root = clean.replace(PIECE_TAIL, "").takeIf { it in taken } ?: clean
    fun named(tail: String) = root.take(Scene.MAX_LABEL - tail.length).trimEnd() + tail
    return pieces.map { i ->
        val tail = PIECE_TAIL.find(labels[i])?.value.orEmpty()
        // « Drop 2 + » would belong to « Drop »: after a name ending with a number, the piece holds one of its own (« Drop 2 2 + »).
        val plus = if (tail.endsWith(Scene.ENERGY_SUFFIX)) Scene.ENERGY_SUFFIX else ""
        val wanted = if (i == base) clean else named(tail).takeUnless { tail == Scene.ENERGY_SUFFIX && ENDS_WITH_NUMBER.containsMatchIn(root) }
        val free = wanted?.takeIf { it !in taken } ?: generateSequence(2) { it + 1 }.map { named(" $it$plus") }.first { it !in taken }
        taken += free
        i to free
    }.filter { (i, n) -> n != labels[i] }
}

/** The moves (from, to) that put a part one place up or down, in order, and where the part is after them ([at]). */
internal class SongMoves(val moves: List<Pair<Int, Int>>, val at: Int)

/**
 * V1-054: « Monter » / « Descendre » on part [i] of [song]: past its whole neighbour, whose pieces stay together. Inside
 * its own part a piece goes past one piece; [whole] (the sheet of a folded row): all the part's pieces go. Null: no room.
 */
internal fun songMoves(song: List<SongPart>, labels: List<String>, i: Int, whole: Boolean, up: Boolean): SongMoves? {
    val sections = songSections(song, labels)
    val at = sections.indexOfFirst { i in it }
    if (at < 0) return null
    val mine = sections[at]
    val step = if (up) i - 1 else i + 1
    if (!whole && step in mine) return SongMoves(listOf(i to step), step)
    val other = sections.getOrNull(if (up) at - 1 else at + 1) ?: return null
    if (!whole || mine.count() == 1) return (if (up) other.first else other.last).let { SongMoves(listOf(i to it), it) }
    // The two parts change places: the shorter one goes over the other, piece by piece.
    val (a, b) = if (up) other to mine else mine to other
    val moves = if (a.count() <= b.count()) a.map { a.first to b.last } else b.map { b.last to a.first }
    return SongMoves(moves, if (up) other.first else mine.first + other.count())
}

/** A label and two choices side by side ([second] chosen when [secondOn]). */
@Composable
private fun ChoiceRow(label: String, first: String, second: String, secondOn: Boolean, choose: (Boolean) -> Unit, tag: String) {
    FlowRow(itemVerticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(end = 2.dp))
        FilterChip(selected = !secondOn, onClick = { choose(false) }, label = { Text(first) }, colors = pillColors(), modifier = Modifier.testTag("${tag}_0"))
        FilterChip(selected = secondOn, onClick = { choose(true) }, label = { Text(second) }, colors = pillColors(), modifier = Modifier.testTag("${tag}_1"))
    }
}

/** The part lit up as playing and the one said next. */
private data class SongNow(val shown: Int, val upcoming: Int)

/**
 * F40 (SEA-23): the part said playing follows the song step, read when drawn (the tester saw « joue » stay on the
 * 2nd part while the top bar's position was in the 4th). Outside the song, or while a part taken out of it
 * finishes (shown -1), what the screen was given stays.
 */
@Composable
private fun songNow(ui: SessionScreenUi): SongNow {
    val now by rememberWhenChanged(ui) {
        val live = if (ui.playing && ui.shownSongIndex >= 0) ui.partAt(ui.songStep()) else -1
        when {
            live < 0 || live == ui.shownSongIndex -> SongNow(ui.shownSongIndex, ui.upcoming)
            live < ui.song.lastIndex -> SongNow(live, live + 1)
            else -> SongNow(live, if (ui.songLoops) 0 else -1)
        }
    }
    return now
}

/**
 * Tour 9, ECRANS-LENTS (E1, Structure 41-84 % slow frames while playing): what a screen shows from the step playing
 * (the part lit, the beat), worked out from the step outside composition. The scope reading it is composed again only
 * when the result changes, never at each 16th: a derivedStateOf over the step composed the parts' rows again at each
 * 16th (483 scopes in 4 s of playing on the parts, FrameBudget1215Test).
 */
@Composable
internal fun <T> rememberWhenChanged(key: Any?, calc: () -> T): State<T> {
    val state = remember(key) { mutableStateOf(androidx.compose.runtime.snapshots.Snapshot.withoutReadObservation(calc)) }
    LaunchedEffect(state) { androidx.compose.runtime.snapshotFlow(calc).collect { state.value = it } }
    return state
}

/**
 * REV-L1155 (AA contrast): the « ? » of [content] in the main text colour. Drawn in the secondary one, faded, it reads
 * 4.38:1 on a card, under the 4.5:1 its size asks for; the layout is the shared components' own.
 */
@Composable
private fun ReadableHelp(content: @Composable () -> Unit) {
    val palette = com.pocketstudio.ui.LocalPalette.current
    androidx.compose.runtime.CompositionLocalProvider(
        com.pocketstudio.ui.LocalPalette provides androidx.compose.runtime.remember(palette) { palette.copy(textSecondary = palette.textPrimary) },
        content = content,
    )
}

/** One line of the song: a touch plays from it; repeats; a long press or ⋮ opens its sheet (intentions, move, copy, remove). */
@Composable
private fun PartRow(i: Int, part: SongPart, ui: SessionScreenUi, actions: SessionActions, countWidth: Dp, openSheet: () -> Unit, modifier: Modifier = Modifier, piece: Int = 0) {
    val now = songNow(ui)
    val active = i == now.shown
    val next = i == now.upcoming
    val shape = RoundedCornerShape(10.dp)
    val fill = Neon.Magenta.copy(alpha = 0.22f)
    val start = ui.partStarts.getOrElse(i) { 0 }
    val length = ui.partLengths.getOrElse(i) { 1 }.coerceAtLeast(1)
    // mo1, mo10 (tour 11): at a big text size the name and its status squeezed between ▶ and −, +, ⋮ read « B · Cou… »
    // and one word a line; when the name does not fit beside the buttons, the buttons go on a line under it.
    androidx.compose.foundation.layout.BoxWithConstraints(modifier.fillMaxWidth()) {
    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
    val density = androidx.compose.ui.platform.LocalDensity.current
    // COQUILLE-1 (T12-29): a new part (its brick unnamed) read only « N »: « N · Partie 14 » says it is a part.
    val name = (if (piece > 0) tr("Bout %d", piece) + " · " else "") + ui.title(part.scene) +
        (if (ui.label(part.scene).isBlank()) " · " + tr("Partie %d", part.scene + 1) else "")
    val nameWidth = androidx.compose.runtime.remember(name, density, measurer) { with(density) {
        measurer.measure(name, androidx.compose.ui.text.TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold), maxLines = 1, softWrap = false).size.width.toDp()
    } }
    // ▶ (48), the column's padding (14), the three buttons (3 × 48) and a little air.
    // F40 (SEA-15): a repeated part's count (« × 2 ») sits between − and +.
    val stacked = nameWidth > maxWidth - 48.dp - 14.dp - 144.dp - countWidth - 4.dp
    val lengthStep = com.pocketstudio.app.tuto.TutoHints.active && com.pocketstudio.app.tuto.TutoHints.partLength
    // C2-D5 (v23): the playing part's fill reads the step when drawn, in a layer of its own: each step redraws the
    // fill alone, not the row's texts and buttons (nor the song card around them).
    Box(
        Modifier.fillMaxWidth().clip(shape)
            .background(if (active) Neon.Magenta.copy(alpha = 0.16f) else Color.Transparent)
            .border(1.dp, if (next) Neon.Amber else if (active) Neon.Magenta.copy(alpha = 0.6f) else Color.Transparent, shape)
            .testTag("part_$i"),
    ) {
    // How far the part playing has got: filled from the left, read only when drawn.
    if (active) Box(
        Modifier.matchParentSize().graphicsLayer().drawBehind {
            val s = ui.songStep()
            if (s >= start) drawRect(fill, size = androidx.compose.ui.geometry.Size(size.width * ((s - start + 1).toFloat() / length).coerceIn(0f, 1f), size.height))
        }.testTag("part_fill_$i"),
    )
    Column(Modifier.fillMaxWidth()) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f).heightIn(min = 56.dp).clip(shape),
        ) {
            // F104: ▶ plays from the part (a long press: its sheet, as before); a touch on the part opens its settings.
            // A thumb wide (48 dp, review G2): the only « play from here » now a touch on the part opens it.
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.width(48.dp).heightIn(min = 56.dp).clip(shape)
                    .combinedClickable(
                        role = Role.Button, onClickLabel = tr("Jouer à partir de cette partie"),
                        onLongClickLabel = tr("Variation, fill, break…"), onLongClick = openSheet,
                    ) { actions.playPart(i) }
                    .then(if (lengthStep) Modifier else Modifier.spot("part_play_$i", if (i == 0) tr("Jouer · appui long : Fill") else null))
                    .testTag("part_play_$i"),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = tr("Jouer à partir de cette partie"), tint = if (active) Neon.Magenta else Neon.TextSecondary, modifier = Modifier.size(20.dp))
            }
            Column(
                Modifier.weight(1f).heightIn(min = 56.dp).clip(shape)
                    .combinedClickable(
                        role = Role.Button, onClickLabel = tr("Plus d'actions"),
                        onLongClickLabel = tr("Variation, fill, break…"), onLongClick = openSheet,
                    ) { openSheet() }
                    // L28 (SEA-09): the tuto's « Touche une partie, puis sous « Longueur » » frames the part's name.
                    .then(if (lengthStep) Modifier.spot("part_play_$i", null) else Modifier)
                    // Room on the left: the tuto's frame around ▶ stays off the part's name.
                    .padding(start = 8.dp, end = 6.dp)
                    .testTag("part_open_$i"),
                verticalArrangement = Arrangement.Center,
            ) {
                // SEA-07 (MORCEAU-7): one line, a little smaller when the row is narrow (a big text size): « Bout 2 · G ·
                // Ritornello » / « 3 » read as two parts. Never « B · Co… » (cut only under its floor).
                com.pocketstudio.ui.FitText(
                    name, style = PART_NAME_STYLE, min = PART_NAME_MIN,
                    color = if (active) Neon.Magenta else Neon.TextPrimary,
                )
                // Audit stage 1: smaller before its end is lost (« · joue » dropped in 12 languages on a phone).
                com.pocketstudio.ui.FitText(
                    // (Non-breaking spaces inside « × 2 » and « 2 mes. »: two lines break between them, never inside.)
                    partLengthWords(part, ui.barsOf(part)) +
                        // L27 (MODELE-4): a piece made of other parts' tracks says so; F41-B (SEA-85): in words a beginner reads.
                        (if (part.mixed) "  ·  " + tr("mélange de pistes d'autres parties") else "") +
                        when {
                        active -> "  ·  " + tr("joue")
                        next -> "  ·  " + tr("ensuite")
                        else -> ""
                    },
                    // A third line at a big text size (review G2: the thumb-wide ▶ took 16 dp from it).
                    style = MonoStyle, maxLines = 3, min = 11.sp,
                    color = when {
                        next -> Neon.Amber
                        active -> Neon.TextPrimary
                        else -> Neon.TextSecondary
                    },
                )
            }
        }
        if (!stacked) PartButtons(i, part, ui.barsOf(part), countWidth, actions, open = openSheet)
    }
        if (stacked) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) { PartButtons(i, part, ui.barsOf(part), countWidth, actions, open = openSheet) }
    }
    }
    }
}

/** The sheet of part [i] (intentions, move, copy, remove); [close] when it is done or the part is gone. */
@Composable
private fun PartSheetHost(i: Int, part: SongPart, whole: Boolean, card: Boolean, ui: SessionScreenUi, actions: SessionActions, insertAfter: (Int) -> Unit, close: () -> Unit, rename: (Int) -> Unit, moved: (Int) -> Unit, copied: (Int, String) -> Unit = { _, _ -> }) {
    val sheet = ui.sheet(i)
    if (sheet == null) {
        LaunchedEffect(Unit) { close() }
        return
    }
    val full = ui.song.size >= SongPart.MAX_PARTS
    val labels = ui.scenes.map { it?.label.orEmpty() }
    // V1-004: opened from the row of a part in several pieces, the sheet bears that row's name (« A · Intro », even when
    // the song starts with « Intro 2 ») and renames that part.
    val named = if (card && inPieces(ui.song, labels, i)) sectionScene(part.scene, labels) else part.scene
    // V2-107: which piece the sheet sets. V2-033: the row of a whole part copies all of it.
    val pieces = songSections(ui.song, labels).firstOrNull { i in it }?.takeIf { it.count() > 1 }
    val copies = if (whole && pieces != null) pieces.count() else 1
    val noCopy = ui.song.size + copies > SongPart.MAX_PARTS
    val shown = sheet.copy(
        title = if (named == part.scene) sheet.title else ui.title(named),
        piece = pieces?.let { (i - it.first + 1) to it.count() }, pieceName = ui.title(part.scene), wholeMoves = whole && pieces != null,
    )
    PartSheet(
        // L28 (SYNTH-4): « Toutes les N » opens the part's editor: the sheet goes, not left over it.
        shown, onIntent = { val next = it.sheetIndexAfter(ui.project(), i); actions.partIntent(i, it); if (it == PartIntent.EditAll) { close(); actions.openEditor(i) } else if (next != i) moved(next) }, close = close,
        more = PartMoreActions(
            whatPlays = { actions.whatPlays(part.scene) },
            moveUp = songMoves(ui.song, labels, i, whole, up = true)?.let { m -> { m.moves.forEach { (from, to) -> actions.movePart(from, to) }; moved(m.at) } },
            moveDown = songMoves(ui.song, labels, i, whole, up = false)?.let { m -> { m.moves.forEach { (from, to) -> actions.movePart(from, to) }; moved(m.at) } },
            duplicate = if (noCopy) null else ({ copied(copies, shown.title); if (copies > 1) actions.partIntent(i, PartIntent.DuplicateWhole) else actions.duplicatePart(i) }),
            insertAfter = if (!full) ({ insertAfter(i) }) else null,
            // F41-B (SEA-50): a greyed « Insérer après » / « Dupliquer » says why.
            greyedWhy = if (full) tr("Le morceau a déjà %d parties : retires-en une pour en ajouter une autre.", SongPart.MAX_PARTS) else if (noCopy) noRoomForPieces(copies) else null,
            remove = { actions.removePart(i) },
            rename = { rename(named) },
        ),
        project = ui.project(),
    )
}

/**
 * C4: the pieces of one part of the song ([section]: « Groove », « Groove 2 », a mixed piece…) as one row named after
 * [scene]: ▶ plays from its first piece, a touch shows or hides the pieces (each with its own row and sheet).
 */
@Composable
private fun SectionRow(section: IntRange, scene: Int, ui: SessionScreenUi, actions: SessionActions, open: Boolean, openSheet: () -> Unit, toggle: () -> Unit, modifier: Modifier = Modifier) {
    val first = ui.song[section.first]
    val now = songNow(ui)
    val active = now.shown in section
    val next = now.upcoming in section
    val shape = RoundedCornerShape(10.dp)
    val bars = section.sumOf { ui.barsOf(ui.song[it]) }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth().clip(shape)
            .background(if (active) Neon.Magenta.copy(alpha = 0.16f) else Color.Transparent)
            .border(1.dp, if (next) Neon.Amber else if (active) Neon.Magenta.copy(alpha = 0.6f) else Color.Transparent, shape)
            .testTag("song_section_${section.first}"),
    ) {
        // (Also the row of its first piece while folded: what is done from its ⋮ starts there.)
        if (!open) Box(Modifier.size(0.dp).testTag("part_${section.first}"))
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.width(48.dp).heightIn(min = 56.dp).clip(shape)
                .clickable(role = Role.Button, onClickLabel = tr("Jouer à partir de cette partie")) { actions.playPart(section.first) }
                .testTag("song_section_play_${section.first}"),
        ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = tr("Jouer à partir de cette partie"), tint = if (active) Neon.Magenta else Neon.TextSecondary, modifier = Modifier.size(20.dp))
        }
        Column(
            Modifier.weight(1f).heightIn(min = 56.dp).clip(shape)
                // V2-043: held, the sheet of the part, as on a part's own row.
                .combinedClickable(role = Role.Button, onClickLabel = if (open) tr("Cacher les bouts") else tr("Voir les bouts"),
                    onLongClickLabel = tr("Variation, fill, break…"), onLongClick = openSheet, onClick = toggle)
                .padding(start = 8.dp, end = 6.dp)
                // T12-20-SUITE: the Guide's « touche une partie » lights this line when the parts are folded.
                .spot("song_section_open_${section.first}").testTag("song_section_open_${section.first}"),
            verticalArrangement = Arrangement.Center,
        ) {
            // SEA-07 (MORCEAU-7): as a part's row, the name on one line (« F · Ritornello » broke in two at 200 %).
            com.pocketstudio.ui.FitText(ui.title(scene), style = PART_NAME_STYLE, min = PART_NAME_MIN, color = if (active) Neon.Magenta else Neon.TextPrimary)
            // V2-068: the true name of each piece, in the order they play (« C · Refrain, G · Refrain 2 »).
            val names = section.map { ui.title(ui.song[it].scene) }.distinct()
            if (names.any { it != ui.title(scene) }) Text(names.joinToString(", "), style = MaterialTheme.typography.bodyMedium, color = Neon.TextSecondary,
                modifier = Modifier.testTag("song_section_names_${section.first}"))
            com.pocketstudio.ui.FitText(
                // What the touch does, and how many pieces (always 2 or more: no counted word, no plural to get wrong).
                barsLabel(bars).replace(' ', '\u00A0') + "  ·  " + (if (open) tr("Cacher les bouts") else tr("Voir les bouts")) + " (${section.count()})" + when {
                    active -> "  ·  " + tr("joue")
                    next -> "  ·  " + tr("ensuite")
                    else -> ""
                },
                style = MonoStyle, maxLines = 3, min = 11.sp,
                color = when {
                    next -> Neon.Amber
                    active -> Neon.TextPrimary
                    else -> Neon.TextSecondary
                },
            )
        }
        // F40 (SEA-17): the arrow opens and folds the pieces too (a picture a touch did nothing on before).
        IconButton(onClick = toggle, modifier = Modifier.testTag("song_section_arrow_${section.first}")) {
            Icon(
                if (open) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = if (open) tr("Cacher les bouts") else tr("Voir les bouts"),
                tint = Neon.TextSecondary, modifier = Modifier.size(24.dp),
            )
        }
        // Folded, the part keeps its ⋮: the sheet of its first piece (an ending, a build-up, a bar more start there).
        if (!open) IconButton(onClick = openSheet, modifier = Modifier.testTag("part_menu_${section.first}")) {
            Icon(Icons.Filled.MoreVert, contentDescription = tr("Plus d'actions"))
        }
    }
    // Lot D (D3, folded row): the sheet of its first piece is the screen's (as a part's own row): a break that splits
    // the row (or any regrouping) does not take the sheet and its « Fait » away with it.
}

/** SEA-07: a part's name in the song's list, and the least it gets on a narrow row. */
private val PART_NAME_STYLE = androidx.compose.ui.text.TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold)
private val PART_NAME_MIN = 14.sp

/** F40 (SEA-15): the room the repeats count takes between − and +. */
private val REPEATS_WIDTH = 40.dp

/** COQUILLE-1 (V26-19): the room a part of its own length's bars (« 16 mes. ») take between − and +. */
private val BARS_WIDTH = 64.dp

/**
 * V1-172, V1-194: the one room every row gives its count between − and +, so that « × 1 » and « 16 mes. » stand on the
 * same line down the list, and the widest of them is read whole at any text size.
 */
@Composable
private fun countWidth(ui: SessionScreenUi): Dp {
    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
    val density = androidx.compose.ui.platform.LocalDensity.current
    val counts = ui.song.map { if (it.bars == null) repeatsLabel(it.repeats) else countBars(ui.barsOf(it)) }.distinct()
    val least = if (ui.song.any { it.bars != null }) BARS_WIDTH else REPEATS_WIDTH
    return remember(counts, least, density, measurer) {
        with(density) { maxOf(least, counts.maxOfOrNull { measurer.measure(it, MonoStyle, maxLines = 1, softWrap = false).size.width.toDp() + 4.dp } ?: least) }
    }
}

/** What a row reads between − and +: its repeats, or the bars of its own length. */
private fun repeatsLabel(repeats: Int) = "×\u00A0$repeats"
private fun countBars(bars: Int) = barsLabel(bars).replace(' ', '\u00A0')

/** A part's −, + (its repeats, or a bar of its own length) and ⋮ (its sheet). */
@Composable
private fun PartButtons(i: Int, part: SongPart, bars: Int, countWidth: Dp, actions: SessionActions, open: () -> Unit) {
    if (part.bars != null) {
        // L28 (acidcore gêne 12): a part of its own length (written from the live grid) changes a bar at a time.
        val less = part.lengthStep(bars, -1)
        val more = part.lengthStep(bars, +1)
        IconButton(onClick = { less?.let { actions.partIntent(i, it) } }, enabled = less != null) { Icon(Icons.Filled.Remove, contentDescription = tr("Une mesure de moins")) }
        // COQUILLE-1 (V26-19): « + » beside a Drop, a Break or a Montée had nothing to say what it counts: its bars do.
        Text(
            countBars(bars), style = MonoStyle, color = Neon.TextPrimary, maxLines = 1, softWrap = false,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.width(countWidth).testTag("part_bars_$i"),
        )
        IconButton(onClick = { more?.let { actions.partIntent(i, it) } }, enabled = more != null) { Icon(Icons.Filled.Add, contentDescription = tr("Une mesure de plus")) }
    } else {
        IconButton(onClick = { actions.setRepeats(i, part.repeats - 1) }, enabled = part.repeats > 1) { Icon(Icons.Filled.Remove, contentDescription = tr("Une fois de moins")) }
        // F40 (SEA-15): « + » alone did not say it adds a repeat; the count between − and + does.
        Text(
            repeatsLabel(part.repeats), style = MonoStyle, color = Neon.TextPrimary, maxLines = 1, softWrap = false,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.width(countWidth).testTag("part_repeats_$i"),
        )
        IconButton(onClick = { actions.setRepeats(i, part.repeats + 1) }, enabled = part.repeats < SongPart.MAX_REPEATS) { Icon(Icons.Filled.Add, contentDescription = tr("Une fois de plus")) }
    }
    IconButton(onClick = open, modifier = Modifier.testTag("part_menu_$i")) { Icon(Icons.Filled.MoreVert, contentDescription = tr("Plus d'actions")) }
}

@Composable
private fun ScenesCard(ui: SessionScreenUi, actions: SessionActions, rename: (Int) -> Unit) {
    NeonCard {
        // Lot 2: « Briques », the grid of A to H; « Parties » is the song's list (two « Parties » side by side before).
        // Its foldKey stays the former title: a card folded before stays folded.
        ReadableHelp { SectionLabel(tr("Briques"), help = Glossary.BRICK, foldKey = "Parties") }
        Text(
            when {
                ui.playing && ui.songIndex >= 0 && !ui.followSong -> tr("Touche une brique pour la modifier : le morceau continue de jouer.")
                ui.playing -> tr("Touche une brique : elle prend le relais à la mesure suivante.")
                else -> tr("Une brique = la batterie, l'acide et les notes d'une partie. Les parties du morceau en sont faites. Touche-en une pour la modifier, maintiens et glisse pour la déplacer.")
            },
            style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
        )
        // 8 slots by default; 16 or 24 on demand, and never fewer than the scenes in use.
        val used = ui.scenes.indexOfLast { it != null } + 1
        var chosen by rememberSaveable { mutableIntStateOf(Scene.GRID_SIZES.first()) }
        val shown = Scene.GRID_SIZES.firstOrNull { it >= maxOf(chosen, used, ui.current + 1) } ?: Scene.MAX
        FlowRow(itemVerticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(tr("Afficher :"), style = MaterialTheme.typography.bodyMedium)
            Scene.GRID_SIZES.forEach { size ->
                FilterChip(
                    selected = size == shown,
                    onClick = { chosen = size },
                    enabled = size >= used,
                    label = { Text("$size") },
                    modifier = Modifier.testTag("scene_grid_$size"),
                )
            }
        }
        SceneGrid(ui, shown, actions)
        // What the scene shown is: a new one starts empty, a copy says whose copy it is.
        if (ui.sceneInfo.isNotEmpty()) {
            Text(ui.sceneInfo, style = MaterialTheme.typography.bodyMedium, color = Neon.TextPrimary, modifier = Modifier.testTag("scene_info"))
        }
        val letter = Scene.NAMES[ui.current]
        val named = ui.label(ui.current).isNotBlank()
        val empty = ui.scenes.getOrNull(ui.current)?.isEmpty != false
        // The scene's four actions on one compact row of tools (icon over a short word), the full
        // sentence kept for TalkBack.
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SceneAction(Icons.Filled.Edit, if (named) tr("Renommer") else tr("Nommer"),
                if (named) tr("Renommer la brique %s", letter) else tr("Nommer la brique %s", letter), true, { rename(ui.current) }, "scene_rename", Modifier.weight(1f))
            SceneAction(Icons.Filled.Add, tr("Nouvelle"), tr("Nouvelle brique vide"), true, actions.newScene, "scene_new", Modifier.weight(1f))
            SceneAction(Icons.Filled.ContentCopy, tr("Dupliquer"), tr("Dupliquer la brique %s", letter), true, actions.duplicate, "scene_duplicate", Modifier.weight(1f))
            // REV-73: an empty scene nothing uses has nothing to empty: its tool takes it out instead.
            if (empty && actions.canRemoveScene(ui.current)) {
                SceneAction(Icons.Filled.Delete, tr("Supprimer"), tr("Supprimer %s", letter), true, { actions.removeScene(ui.current) }, "scene_remove", Modifier.weight(1f))
            } else {
                SceneAction(Icons.Filled.DeleteSweep, tr("Vider"), tr("Vider la brique %s", letter), !empty, actions.clear, "scene_clear", Modifier.weight(1f))
            }
        }
    }
}

/** A scene being dragged: where it comes from, the finger, and every slot's place (in the root's coordinates). */
@Stable
private class SceneDrag(private val onDrop: (from: Int, to: Int) -> Unit) {
    var from by mutableStateOf<Int?>(null)
    var pointer by mutableStateOf(Offset.Zero)
    val cells = mutableMapOf<Int, Rect>()

    fun start(i: Int, at: Offset) {
        from = i
        pointer = (cells[i]?.topLeft ?: Offset.Zero) + at
    }

    /** The slot under the finger, or null. */
    fun target(): Int? = cells.entries.firstOrNull { it.value.contains(pointer) }?.key

    fun drop() {
        val f = from ?: return
        val t = target()
        from = null
        if (t != null && t != f) onDrop(f, t)
    }
}

/**
 * The scene slots, four per row. Held and dragged, a scene follows the finger: dropped on an
 * empty slot it moves there; on another scene, a question: swap them, replace it, or nothing.
 */
@Composable
private fun SceneGrid(ui: SessionScreenUi, shown: Int, actions: SessionActions) {
    val latest by rememberUpdatedState(ui)
    val latestActions by rememberUpdatedState(actions)
    var asking by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    val drag = remember {
        SceneDrag { from, to ->
            if (latest.scenes.getOrNull(to)?.isEmpty != false) latestActions.moveScene(from, to, false) else asking = from to to
        }
    }
    var origin by remember { mutableStateOf(Offset.Zero) }
    Box(Modifier.fillMaxWidth().onGloballyPositioned { origin = it.boundsInRoot().topLeft }) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            (0 until shown step 4).forEach { start ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (i in start until start + 4) SceneButton(i, ui, actions, drag, Modifier.weight(1f))
                }
            }
        }
        // The scene carried, just above the finger (not hidden under it).
        drag.from?.let { i ->
            val density = androidx.compose.ui.platform.LocalDensity.current
            val w = with(density) { 72.dp.toPx() }
            val h = with(density) { 60.dp.toPx() }
            val lift = with(density) { 24.dp.toPx() }
            Box(
                Modifier
                    .offset { IntOffset((drag.pointer.x - origin.x - w / 2).roundToInt(), (drag.pointer.y - origin.y - h - lift).roundToInt()) }
                    .size(72.dp, 60.dp)
                    .shadow(12.dp, RoundedCornerShape(12.dp), ambientColor = Neon.Cyan, spotColor = Neon.Cyan)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Neon.SurfaceHigh)
                    .border(2.dp, Neon.Cyan, RoundedCornerShape(12.dp))
                    .testTag("scene_drag_ghost"),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(Scene.NAMES[i], fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Neon.TextPrimary, lineHeight = 24.sp)
                    if (ui.label(i).isNotBlank()) {
                        Text(Scene.shownLabel(ui.label(i)), fontSize = 12.sp, color = Neon.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
    asking?.let { (from, to) ->
        MoveSceneDialog(from, to, ui, onChoose = { replace -> actions.moveScene(from, to, replace); asking = null }, onDismiss = { asking = null })
    }
}

/** A scene dropped on another one: swap them, or replace it (Annuler brings it back), or nothing. */
@Composable
internal fun MoveSceneDialog(from: Int, to: Int, ui: SessionScreenUi, onChoose: (replace: Boolean) -> Unit, onDismiss: () -> Unit) {
    ScaledAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Déplacer %s sur %s", ui.title(from), ui.title(to))) },
        text = {
            Text(
                tr("La partie %s n'est pas vide.", Scene.NAMES[to]) + " " + tr("La remplacer efface aussi ses courbes et ses prises audio (Annuler les rend)."),
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = { onChoose(false) }, modifier = Modifier.heightIn(min = 48.dp).testTag("scene_move_swap")) { Text(tr("Échanger les parties"), color = Neon.TextPrimary) }
                TextButton(onClick = { onChoose(true) }, modifier = Modifier.heightIn(min = 48.dp).testTag("scene_move_replace")) {
                    Text(tr("Remplacer la partie %s", Scene.NAMES[to]), color = Neon.TextPrimary)
                }
                TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp).testTag("scene_move_cancel")) { Text(tr("Annuler"), color = Neon.TextPrimary) }
            }
        },
    )
}

/** One of the scene's tools: a small icon over a short word, the whole action said to TalkBack. */
@Composable
private fun SceneAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector, short: String, full: String, enabled: Boolean,
    onClick: () -> Unit, tag: String, modifier: Modifier,
) {
    val tint = if (enabled) Neon.TextPrimary else Neon.TextSecondary.copy(alpha = 0.5f)
    Column(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, Neon.TextSecondary.copy(alpha = if (enabled) 0.45f else 0.2f), RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, role = Role.Button, onClickLabel = full, onClick = onClick)
            .semantics { contentDescription = full }
            .heightIn(min = 52.dp)
            .padding(vertical = 6.dp)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        // A long word (German « Umbenennen ») a little smaller rather than cut.
        val style = MaterialTheme.typography.labelMedium
        Text(short, style = style, color = tint, maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, modifier = Modifier.padding(horizontal = 2.dp),
            autoSize = com.pocketstudio.ui.WholeWordsAutoSize(9.sp, style.fontSize))
    }
}

@Composable
private fun SceneButton(i: Int, ui: SessionScreenUi, actions: SessionActions, drag: SceneDrag, modifier: Modifier) {
    val scene = ui.scenes.getOrNull(i)
    val current = i == ui.current
    val pending = i == ui.pending
    val empty = scene == null || scene.isEmpty
    // The scene shown glows in its colour; filled scenes stand out, empty ones are hollow.
    val lit = if (ui.playing) Neon.Magenta else Neon.Cyan
    val (container, content) = when {
        current -> lit to Neon.OnAccent
        empty -> Color.Black.copy(alpha = 0.22f) to Neon.TextSecondary
        else -> Neon.SurfaceHigh to Neon.TextPrimary
    }
    val shape = RoundedCornerShape(12.dp)
    val label = ui.label(i)
    val dragged = drag.from == i
    val target = drag.from != null && drag.target() == i && !dragged
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    Box(
        // Capped on a wide pane (tablet), so 24 scenes still fit on the screen.
        modifier.aspectRatioAtMost(1.2f, 84.dp)
            .onGloballyPositioned { drag.cells[i] = it.boundsInRoot() }
            .graphicsLayer { alpha = if (dragged) 0.35f else 1f }
            .then(if (current) Modifier.shadow(if (ui.playing) 16.dp else 8.dp, shape, ambientColor = lit, spotColor = lit) else Modifier)
            .clip(shape)
            .background(container)
            .border(
                when {
                    target -> BorderStroke(3.dp, Neon.Cyan)
                    pending -> BorderStroke(3.dp, Neon.Amber)
                    current -> BorderStroke(1.dp, Color.White.copy(alpha = 0.35f))
                    empty -> BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))
                    else -> BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
                },
                shape,
            )
            // A touch shows (or launches) the scene; held, it follows the finger to another slot
            // (inside the clickable: a drop consumes the touch, so it is not also a tap).
            .clickable(role = Role.Button, onClickLabel = tr("Choisir la partie"), onClick = { actions.select(i) })
            .then(
                // Only a scene with something in it (or a name) can be carried.
                if (scene == null || (empty && label.isBlank())) Modifier
                else Modifier.pointerInput(i) {
                    detectDragGesturesAfterLongPress(
                        onDragStart = { at ->
                            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                            drag.start(i, at)
                        },
                        onDrag = { change, amount -> change.consume(); drag.pointer += amount },
                        onDragEnd = { drag.drop() },
                        onDragCancel = { drag.from = null },
                    )
                },
            )
            .padding(2.dp)
            .testTag("scene_$i"),
        contentAlignment = Alignment.Center,
    ) {
        // Audit stage 1: a short tile (a phone lying down, a big font, a tall script) shows its three lines
        // a little smaller instead of losing the last one (« 1 batt » cut under « Intro »).
        // F109/F110: too wide too (a big font, a long name, « 8 mes. »), the three lines shrink whole: never « .. » nor « 8 » alone.
        Column(Modifier.fitWhole(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(Scene.NAMES[i], fontSize = 22.sp, fontWeight = FontWeight.Bold, color = content, lineHeight = 24.sp, maxLines = 1, softWrap = false)
            if (label.isNotBlank()) {
                Text(Scene.shownLabel(label), fontSize = 12.sp, fontWeight = FontWeight.Medium, color = content, maxLines = 1, softWrap = false, lineHeight = 14.sp)
            }
            Text(
                when {
                    pending -> tr("ensuite")
                    empty -> tr("vide")
                    else -> barsLabel(scene!!.stepsFor(ui.stepsPerBar) / ui.stepsPerBar)
                },
                fontSize = 11.sp, color = content.copy(alpha = 0.8f), maxLines = 1, softWrap = false, lineHeight = 13.sp,
            )
        }
    }
}

/**
 * Content measured at its natural size, then drawn whole and smaller, centred, when it is wider or taller than the
 * room given (`shrinkToFit` only looks at the height). Content that fits is untouched.
 */
private fun Modifier.fitWhole(): Modifier = this.then(
    Modifier.layout { measurable, constraints ->
        // A finite width, the content's own: right-to-left lines measured in an endless width land off their box.
        val natural = measurable.maxIntrinsicWidth(Constraints.Infinity)
        val placeable = measurable.measure(Constraints(maxWidth = natural))
        val roomW = if (constraints.hasBoundedWidth) constraints.maxWidth else placeable.width
        val roomH = if (constraints.hasBoundedHeight) constraints.maxHeight else placeable.height
        val scale = minOf(1f, if (placeable.width > 0) roomW.toFloat() / placeable.width else 1f, if (placeable.height > 0) roomH.toFloat() / placeable.height else 1f)
        val w = minOf(placeable.width, roomW).coerceAtLeast(constraints.minWidth)
        val h = minOf(placeable.height, roomH).coerceAtLeast(constraints.minHeight)
        layout(w, h) {
            val x = (w - placeable.width) / 2
            val y = (h - placeable.height) / 2
            if (scale == 1f) placeable.place(x, y) else placeable.placeWithLayer(x, y) { scaleX = scale; scaleY = scale }
        }
    },
)

/** Names scene [index]: a song section in one touch, or any name typed. */
@Composable
internal fun RenameSceneDialog(index: Int, current: String, onDone: (String) -> Unit, onDismiss: () -> Unit, played: Int = 1, pieceOf: String? = null) {
    // Tour 5, lot « langues » (D c #38): the field says the section in the app's language; the part keeps its section.
    var name by remember(index) { mutableStateOf(shownSection(current)) }
    ScaledAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Nommer la partie %s", Scene.NAMES.getOrElse(index) { "?" })) },
        text = { RenameSceneFields(name, played, pieceOf) { name = it } },
        confirmButton = { TextButton(onClick = { onDone(sectionKeyOf(name)) }, modifier = Modifier.testTag("scene_name_ok")) { Text(tr("Valider"), color = Neon.TextPrimary) } },
        dismissButton = {
            Row {
                if (current.isNotBlank()) TextButton(onClick = { onDone("") }) { Text(tr("Sans nom"), color = Neon.TextPrimary) }
                TextButton(onClick = onDismiss) { Text(tr("Annuler"), color = Neon.TextPrimary) }
            }
        },
    )
}

/**
 * DIALOG-126 (lot RESTES-2): the plan's names, one per section as the rows below fold them (the wizard's chorus cut
 * into a run, a fill and its rest is one « Refrain »), a part placed again by hand counted again (« Couplet ×2 »).
 * A section without its base part (« Refrain 2 » alone) keeps that part's own name, as its row does.
 */
internal fun songPlanNames(song: List<SongPart>, labels: List<String>, planName: (Int) -> String): List<String> =
    songSections(song, labels).flatMap { r ->
        val base = sectionScene(song[r.first].scene, labels)
        val anchor = if (r.any { song[it].scene == base }) base else song[r.first].scene
        val placed = r.count { song[it].scene == anchor && song[it].from.isEmpty() }.coerceAtLeast(1)
        List(placed) { planName(anchor) }
    }

/** F39, SEA-10: the song's plan, consecutive repeats folded: « Intro → Couplet ×2 → Refrain ». */
internal fun songOutlineWords(names: List<String>): String {
    val runs = mutableListOf<Pair<String, Int>>()
    names.forEach { n -> if (runs.lastOrNull()?.first == n) runs[runs.lastIndex] = n to runs.last().second + 1 else runs += n to 1 }
    return runs.joinToString(" → ") { (n, k) -> if (k > 1) "$n ×$k" else n }
}

/** F38, DIALOG-38: a copy plays the same part (same notes): said, with how to make it its own. */
internal fun copySaidText(title: String): String =
    tr("Copie de « %s » ajoutée juste après. Elle est liée : changer l'une change l'autre (« Celle-ci seulement » la rend à part).", title)

/** A part's stored name as the naming field shows it: a section in the app's language (« Ritornello »), any other name as typed. */
internal fun shownSection(stored: String): String = Scene.shownLabel(stored)

/** What the naming field holds, as the part keeps it: a section said in the app's language back to its section (« Refrain »). */
internal fun sectionKeyOf(shown: String): String {
    fun exact(name: String): String? = (Scene.SECTIONS + Scene.DRUM_LABELS).firstOrNull { Scene.sectionName(it) == name }
    exact(shown)?.let { return it }
    // F38, DIALOG-40: « Ritornello + » and « Ritornello 2 » are saved as « Refrain + » and « Refrain 2 ».
    if (shown.endsWith(Scene.ENERGY_SUFFIX)) {
        val base = sectionKeyOf(shown.removeSuffix(Scene.ENERGY_SUFFIX))
        if (base != shown.removeSuffix(Scene.ENERGY_SUFFIX) || base in Scene.SECTIONS) return base + Scene.ENERGY_SUFFIX
    }
    val numbered = Regex("""^(.+) (\d+|[A-Z])$""").matchEntire(shown) ?: return shown
    val (section, n) = numbered.destructured
    return Scene.SECTIONS.firstOrNull { Scene.sectionName(it) == section }?.let { "$it $n" } ?: shown
}

/**
 * The naming dialog's question, its sections in one touch and its field (apart from the dialog: under Robolectric a
 * dialog holding a text field never goes idle, so its test draws these alone).
 */
@Composable
internal fun RenameSceneFields(name: String, played: Int = 1, pieceOf: String? = null, setName: (String) -> Unit) {
    // V1-046: on a phone lying down the dialog is lower than its words: it scrolls, the field (last) keeps its height.
    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // F39, DIALOG-62: a part played at several places of the song keeps one name: said before it changes everywhere.
        if (played > 1) Text(
            trCount(
                played, "Cette partie joue 1 fois dans le morceau : le nouveau nom change partout.",
                "Cette partie joue %d fois dans le morceau : le nouveau nom change partout.",
            ),
            style = MaterialTheme.typography.bodyMedium, color = Neon.Amber, modifier = Modifier.testTag("scene_name_everywhere"),
        )
        // V1-004: named from an unfolded piece, a flag or a block, only that piece changes: said before it is done.
        pieceOf?.let {
            Text(
                tr("Seul ce bout change de nom, pas toute la partie « %s ».", it),
                style = MaterialTheme.typography.bodyMedium, color = Neon.Amber, modifier = Modifier.testTag("scene_name_piece"),
            )
        }
        Text(tr("Quel moment du morceau est-ce ?"), style = MaterialTheme.typography.bodyMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Scene.SECTIONS.forEach { s ->
                FilterChip(
                    selected = name == s || name == Scene.sectionName(s), onClick = { setName(Scene.sectionName(s)) }, label = { Text(Scene.sectionName(s)) },
                    colors = pillColors(), modifier = Modifier.testTag("section_$s"),
                )
            }
        }
        // n° 26: the name selected to be typed over, its limit said before it cuts.
        com.pocketstudio.app.ui.NameField(name, setName, Scene.MAX_LABEL, tr("Ou un autre nom"), modifier = Modifier.fillMaxWidth().testTag("scene_name_field"))
    }
}

/** Picks one of the scenes in use (to insert it in the song). */
@Composable
private fun ScenePickerDialog(title: String, ui: SessionScreenUi, onPick: (Int) -> Unit, onNew: (Boolean) -> Unit, onDismiss: () -> Unit) {
    ScaledAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ui.scenes.forEachIndexed { i, s ->
                    if (s != null) OutlinedButton(onClick = { onPick(i) }, modifier = Modifier.heightIn(min = 48.dp).testTag("pick_scene_$i")) {
                        Text(ui.title(i), color = Neon.TextPrimary, maxLines = 1, softWrap = false)
                    }
                }
                // n° 24 (seat B b: « seule la partie A est proposée »): a new part, here too.
                NewPartButtons(ui, enabled = true, onNew)
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Annuler"), color = Neon.TextPrimary) } },
    )
}

/** F106: the Structure's help sentence, named for the tuto's missions. */
private const val SONG_HELP_SPOT = "song_help"
/** F41, SEA-34: after the tuto's reveal (400 ms) has settled. */
private const val LENGTHS_SETTLE_MS = 600L
