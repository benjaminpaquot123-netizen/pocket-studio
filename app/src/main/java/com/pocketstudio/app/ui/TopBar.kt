package com.pocketstudio.app.ui

import com.pocketstudio.ui.ScaledDropdownMenu

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.em
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.offset
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.pocketstudio.model.PartIntents
import com.pocketstudio.model.Scene
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.liveGlow
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.app.learn.spot
import androidx.compose.material.icons.filled.MoreVert

/**
 * The scene being edited, shown as a chip in the top bar: [current] is its index, [titles] every
 * scene of the session as it is shown ("A · Intro", "B"), [empty] those with nothing in them yet.
 */
class SceneChipUi(val current: Int, val titles: List<String>, val empty: Set<Int> = emptySet())

class TopBarUi(
    val projectName: String,
    val playing: Boolean,
    val canUndo: Boolean,
    val canRedo: Boolean,
    /** Live recording armed (what is played is written into the loop), or a microphone take on. */
    val recording: Boolean = false,
    /** The ● records the microphone on an audio track (the Audio tracks screen, or a take on). */
    val micTake: Boolean = false,
    /** Audit ultra round 1 (n° 30): what the ● records, in words (null: the words of before). */
    val recordLabel: String? = null,
    /** The scene chip, on the screens that edit a scene (null: not shown). */
    val scene: SceneChipUi? = null,
    /** The project is saved (on its own, after each change): a small "✓ Enregistré" under its name. */
    val saved: Boolean = false,
    /** Recording into a scene that is not the one shown (staying on a scene during the song): its name, said under the project's. */
    val recordInto: String? = null,
    /** Redo offered when there is room (false: the Mode simple's lighter bar, ↶ alone). */
    val redo: Boolean = true,
    /** The project's mode chip (« Simple » or « Pro », owner 2026-10-29): true Simple, false Pro, null not shown. */
    val mode: Boolean? = null,
    /**
     * Relecture tour 1 (intégration): redo has nowhere else to be (the thumb's bar gave its room to the
     * Guide's panel on a phone under 820 dp): it keeps its place here before the extras and the name.
     */
    val redoFirst: Boolean = false,
    /**
     * ↶ here; false: it is at the thumb, in the thumb's bar right under the page (audit ultra round 2, n° 15, the Mode
     * simple: its 48 dp go to the project's name and « ✓ Sauvegardé », cut to « Mon pr… » and a lone tick before).
     */
    val undo: Boolean = true,
    /**
     * Report 0.22.1: the thumb's bar right under the page holds ↶ and ↷. Up here ↶ then shows only with ↷ beside it
     * (on a narrow phone ↷ has no room: ↶ alone looked like « Rétablir » was gone).
     */
    val undoAtThumb: Boolean = false,
    /**
     * Tour 5, chantier 4 (Benjamin's 2B): the top ▶ is « ▶ cette partie » (the part open, looped); it shows ■ while that
     * part loops. Defaults to [playing] (one ▶ for whatever plays, as before).
     */
    val partPlaying: Boolean = playing,
    /** « ▶ le morceau » here too: no thumb's bar to hold it (lying down, a tablet, the keys on a short screen). */
    val songButton: Boolean = false,
    /** The song plays (not one part looped): « ▶ le morceau » shows ■. */
    val songPlaying: Boolean = playing,
    /** T18-11, V2-028: files being made (« Partager », left for another tab): how far, in %; null: none. */
    val exporting: Int? = null,
    /** What is being made (« Vidéo de « … » »), for a screen reader; null: the sound. */
    val exportingWhat: String? = null,
)

class TopBarActions(
    val projects: () -> Unit = {},
    /** A long press on the project's name: rename it there. */
    val rename: () -> Unit = {},
    val undo: () -> Unit = {},
    val redo: () -> Unit = {},
    val togglePlay: () -> Unit = {},
    /** « ▶ le morceau » ([TopBarUi.songButton]). */
    val playSong: () -> Unit = {},
    val toggleRecord: () -> Unit = {},
    val selectScene: (Int) -> Unit = {},
    val newScene: () -> Unit = {},
    /** Tour 9, D10: « Renommer » in the scene chip's menu names a part (index, section or free name), as Structure does. */
    // Null: no « Renommer » in the menu (a name given there would go nowhere until the caller wires it).
    val renameScene: ((Int, String) -> Unit)? = null,
    /** REV-73: « Supprimer » in the scene chip's menu takes out the part shown when it is empty and unused. */
    val canRemoveScene: (Int) -> Boolean = { false },
    val removeScene: (Int) -> Unit = {},
    /** ⤴ « Prêt à partager ? »: the song checked, then shared (on every tab). */
    val share: () -> Unit = {},
    /**
     * Phase 36, Mode simple: « ⋮ » in place of ⤴ (the « Partager » tab shares there). Tour 5, chantier 5 (G15): it opens
     * the Plus page, the same as Pro's (with the Recette), no menu of bare lines any more. Null: ⤴ as usual.
     */
    val more: (() -> Unit)? = null,
    /** A touch on the mode chip: the change of mode. */
    val mode: () -> Unit = {},
)

/** How the scene chip shows: not at all, its letter alone, or its letter and section name. */
enum class SceneChipMode { Hidden, Letter, Full }

/**
 * What fits in the top bar: [sceneMaxWidth] caps a full scene chip (its name is cut with "…" beyond);
 * [projectName] says whether the project's name shows next to its folder (not on a very narrow bar
 * with a scene, where the folder alone leaves room for the scene's letter: the name then gets a
 * line of its own above the buttons). (The tempo lives in the play strip under the bar, see PlayStrip.)
 */
data class TopBarLayout(
    val showRedo: Boolean, val scene: SceneChipMode, val sceneMaxWidth: Dp = 0.dp, val projectName: Boolean = true, val modeInRow: Boolean = false,
    /** False: the folder alone in the row, no name anywhere in the bar (too little room for a few words, no line given up). */
    val nameShown: Boolean = true,
)

/**
 * Fits the top bar into [width]. Never removed: the projects button (with room for a bit of the
 * name), undo, record, play and share. Then, while there is room, by priority: the scene's letter, the
 * scene's section name, redo.
 */
fun topBarLayout(width: Dp, hasScene: Boolean, modeChip: Dp? = null, redoFirst: Boolean = false, fontScale: Float = 1f): TopBarLayout {
    // Redo nowhere else ([TopBarUi.redoFirst]): its 48 dp taken first, the rest laid out as usual.
    if (redoFirst) {
        val plain = topBarLayout(width, hasScene, modeChip, fontScale = fontScale)
        return if (plain.showRedo) plain else topBarLayout(width - BUTTON, hasScene, modeChip, fontScale = fontScale).copy(showRedo = true)
    }
    // The mode chip (owner, 2026-10-29): in the row when it leaves the project's name a few words
    // (tour 5, moyens M1: « M… » at Taille 130 % on a 411 dp phone) and the scene its letter; else on
    // the name's own line above the buttons (a narrow phone, a big text), the name whole there.
    if (modeChip != null) {
        val inRow = topBarLayout(width - modeChip, hasScene)
        val fits = width - modeChip - ALWAYS_SHOWN >= PROJECT_FOLDER_ROOM + PROJECT_NAME_TEXT * fontScale && inRow.projectName && (!hasScene || inRow.scene != SceneChipMode.Hidden)
        if (fits) return inRow.copy(modeInRow = true)
        // Fresh review of the moyens lot: where the row used to hold « M… », it stays one row with the folder alone
        // (the name's own line took 48 dp from the keys at Taille 130 %); the name's line only where it always was.
        val folderOnly = width - modeChip - ALWAYS_SHOWN >= PROJECT_ROOM && inRow.projectName && (!hasScene || inRow.scene != SceneChipMode.Hidden)
        return if (folderOnly) inRow.copy(modeInRow = true, nameShown = false) else topBarLayout(width, hasScene).copy(projectName = false)
    }
    // No scene shown (Morceau, Outils…): redo gives way below this width (48 dp more since ⤴ joined the bar).
    if (!hasScene) return TopBarLayout(showRedo = width >= 388.dp, scene = SceneChipMode.Hidden)
    var budget = width - ALWAYS_SHOWN - PROJECT_MIN
    // A small phone with big text: the project's name gives its room to the scene's letter (the
    // projects button keeps its folder, 48 dp, and shows no name at all).
    val squeezed = budget < SCENE_LETTER && width - ALWAYS_SHOWN - PROJECT_ICON >= SCENE_LETTER
    val letter = budget >= SCENE_LETTER || squeezed
    if (letter) budget -= SCENE_LETTER
    // The extras leave the project name a readable width, not just its first letters.
    budget -= EXTRAS_RESERVE
    fun take(w: Dp): Boolean = (budget >= w).also { if (it) budget -= w }
    // The section name ("C · Refrain") before redo: knowing what is edited matters more than
    // redo, which stays one step away (undo is always there). It takes what is left, up to a cap.
    val full = letter && budget >= SCENE_NAME_MIN
    var sceneMax = SCENE_LETTER
    if (full) {
        val extra = minOf(budget, SCENE_FULL_MAX - SCENE_LETTER)
        sceneMax += extra
        budget -= extra
    }
    val redo = take(BUTTON)
    val mode = when {
        full -> SceneChipMode.Full
        letter -> SceneChipMode.Letter
        else -> SceneChipMode.Hidden
    }
    return TopBarLayout(showRedo = redo, scene = mode, sceneMaxWidth = if (mode == SceneChipMode.Hidden) 0.dp else sceneMax, projectName = !squeezed)
}

private val BUTTON = 48.dp
/** Undo, record, play, share (48 dp each) and the bar's side padding. */
private val ALWAYS_SHOWN = BUTTON * 4 + 12.dp
/** The projects button keeps its icon and a few letters of the name. */
private val PROJECT_MIN = 92.dp
/** The projects button reduced to its folder icon. */
private val PROJECT_ICON = 48.dp
private val EXTRAS_RESERVE = 36.dp
private val SCENE_LETTER = 52.dp
private val SCENE_NAME_MIN = 60.dp
private val SCENE_FULL_MAX = 140.dp
/** The mode chip's room in the row: its text capped at [modeChipMax], with a little margin. */
fun modeChipRoom(simple: Boolean): Dp = modeChipMax(simple) + CHIP_MARGIN
private val CHIP_MARGIN = 4.dp
/** Next to the mode chip, the projects button kept its folder and a few letters of the name before moyens M1: the row stays one. */
private val PROJECT_ROOM = 72.dp
/** The projects button's folder (34 dp), the gap to its name (10 dp) and its padding (8 dp). */
private val PROJECT_FOLDER_ROOM = 52.dp
/** Next to the mode chip, the name keeps this much text at the usual size (« Mon prem… »), more as the text grows. */
private val PROJECT_NAME_TEXT = 56.dp

/**
 * « ✓ Sauvegardé » under (or next to) the project's name. Tour 9, F107 (« Enregistré » gone, « Mon projet 1 » alone): a
 * word that does not fit is set a size smaller, then tighter, then without its tick, before the tick is left alone (never « Sauv… »).
 */
@Composable
private fun SavedWord(modifier: Modifier = Modifier, word: Boolean = true) = androidx.compose.foundation.layout.BoxWithConstraints(modifier) {
  // Tried again from the largest size when the room changes (the phone turned, a chip gone).
  var step by remember(maxWidth, word) { mutableStateOf(if (word) 0 else SAVED_STEPS + 1) }
  Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.testTag("top_saved")) {
    // Tour 10, F107 (a lone tick at 200 %): the last try before the tick alone is the word alone, the tick's room given to it.
    if (step != SAVED_STEPS) Icon(Icons.Filled.Check, contentDescription = if (step > SAVED_STEPS) tr("Sauvegardé") else null, tint = Neon.Acid, modifier = Modifier.size(if (step == 0) 16.dp else 14.dp))
    val base = if (step == 0) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelSmall
    if (step <= SAVED_STEPS) Text(
        tr("Sauvegardé"), style = base.copy(letterSpacing = if (step >= 2) (-0.02).em else 0.sp, fontWeight = FontWeight.Bold), color = Neon.Acid,
        maxLines = 1, softWrap = false, overflow = TextOverflow.Clip, onTextLayout = { if (it.hasVisualOverflow && step <= SAVED_STEPS) step++ },
        // Tour 10, F107: with a big text size, the word goes down to 11 sp as seen at 100 % before its tick is left alone.
        autoSize = com.pocketstudio.ui.WholeWordsAutoSize(neverUnder11(), base.fontSize),
        modifier = Modifier.padding(start = if (step == 0) 2.dp else if (step == SAVED_STEPS) 0.dp else 1.dp).graphicsLayer { alpha = if (step > SAVED_STEPS) 0f else 1f },
    )
  }
}

private const val SAVED_STEPS = 3

/** The song's name in the bar: its style, on one to three lines, and where « ✓ Sauvegardé » goes. */
private data class NameFit(val style: androidx.compose.ui.text.TextStyle, val lines: Int, val status: NameStatus)

/** « ✓ Sauvegardé » (or « REC dans … ») under the name, its tick alone under it, or on the folder (no room under). */
private enum class NameStatus { Word, Tick, Folder }

/** « ✓ Sauvegardé » at 11 sp as seen at 100 %, with its tick. */
private val SAVED_ROOM = 76.dp

/** 11 sp as seen at 100 % (DESIGN.md): with a bigger text size, a word may go down to that size on screen. */
@Composable
private fun neverUnder11() = (11f / androidx.compose.ui.platform.LocalDensity.current.fontScale.coerceAtLeast(1f)).sp

private val TOP_SHEEN = Color.White.copy(alpha = 0.06f)
private val FOOT_SHADE = Color.Black.copy(alpha = 0.32f)
private val FOOT_LIGHT = Color.White.copy(alpha = 0.07f)

/** The light on a raised button's upper half (the projects' folder, Play). */
private val GLOSS = Brush.verticalGradient(0f to Color.White.copy(alpha = 0.2f), 0.5f to Color.White.copy(alpha = 0.04f), 0.55f to Color.Transparent)

/**
 * Always on top: the open project (tap for "Mes projets", hold to rename it), the scene edited,
 * undo/redo, record, play and share, on every screen. The tempo and the song's position are in the
 * play strip right under it.
 */
@Composable
fun TopBar(
    ui: TopBarUi,
    actions: TopBarActions,
    // The naming dialog (index, name shown, done, dismiss): Structure's own. Under Robolectric a dialog holding a text
    // field never goes idle, so a test draws the same fields without the window.
    nameDialog: @Composable (Int, String, (String) -> Unit, () -> Unit) -> Unit = { i, shown, done, dismiss ->
        com.pocketstudio.app.session.RenameSceneDialog(i, shown, done, dismiss)
    },
) {
    // Tour 9, D10: « Renommer » in the scene menu opens it, outside the bar's BoxWithConstraints. The part named is
    // the one touched, kept until the dialog closes (another part picked meanwhile is not renamed instead).
    var naming by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf<Int?>(null) }
    val named = ui.scene
    if (named == null) naming = null
    TopBarRow(ui, actions, onRename = { naming = named?.current })
    val index = naming
    if (index != null && named != null) {
        // The same dialog as Structure's, given the part's saved name (as Structure does), not its title as shown.
        val shown = named.titles.getOrElse(index) { "" }.substringAfter(" · ", "")
        nameDialog(index, storedSceneLabel(shown), { label -> actions.renameScene?.invoke(index, label); naming = null }, { naming = null })
    }
}

/**
 * T17-137: two parts of the same name are told apart in the list: « B · Fill », « D · Fill » read « B · Fill 1 »,
 * « D · Fill 2 » (a number another part already has is skipped). Shown only: the project keeps its names (the chip, the
 * rename dialog, Scene.label).
 */
internal fun numberedTitles(titles: List<String>): List<String> {
    val names = titles.map { it.substringAfter(" · ", "") }
    val taken = names.toMutableSet()
    return titles.mapIndexed { i, title ->
        val name = names[i]
        if (name.isEmpty() || names.count { it == name } < 2) return@mapIndexed title
        val n = generateSequence(1) { it + 1 }.first { "$name $it" !in taken }
        taken += "$name $n"
        "$title $n"
    }
}

/**
 * A part's saved name from its title as the bar shows it (Scene.shownLabel in the interface's language): « Ritornello 2 »
 * back to « Refrain 2 », « Drop + » kept, any name typed as it is. Review G1: the project keeps its names in French.
 */
internal fun storedSceneLabel(shown: String): String {
    val keys = Scene.SECTIONS + Scene.DRUM_LABELS
    keys.firstOrNull { Scene.sectionName(it) == shown }?.let { return it }
    if (shown.endsWith(Scene.ENERGY_SUFFIX)) return storedSceneLabel(shown.removeSuffix(Scene.ENERGY_SUFFIX)) + Scene.ENERGY_SUFFIX
    // The same ends as Scene.shownLabel: « Drop 2 808 », and a course's « Drop B ».
    val under808 = shown.removeSuffix(PartIntents.BASS_808_SUFFIX)
    if (under808 != shown && !under808.endsWith(PartIntents.BASS_808_SUFFIX)) return storedSceneLabel(under808) + PartIntents.BASS_808_SUFFIX
    val numbered = Regex("""^(.+) (\d+|[A-Z])$""").matchEntire(shown) ?: return shown
    val (section, n) = numbered.destructured
    return Scene.SECTIONS.firstOrNull { Scene.sectionName(it) == section }?.let { "$it $n" } ?: shown
}

@Composable
private fun TopBarRow(ui: TopBarUi, actions: TopBarActions, onRename: () -> Unit) = androidx.compose.foundation.layout.BoxWithConstraints(
    Modifier.fillMaxWidth()
        .background(Brush.verticalGradient(listOf(lerp(Neon.Surface, Color.Black, 0.12f), lerp(Neon.Background, Color.Black, 0.1f))))
        // A machined edge (lot « design pro »): a faint light line on top, a dark one then a light one at the foot.
        .drawBehind {
            drawLine(TOP_SHEEN, Offset.Zero, Offset(size.width, 0f), 1f)
            drawLine(FOOT_SHADE, Offset(0f, size.height - 1.5f), Offset(size.width, size.height - 1.5f), 1f)
            drawLine(FOOT_LIGHT, Offset(0f, size.height - 0.5f), Offset(size.width, size.height - 0.5f), 1f)
        }
        // The status bar above; lying down, the 3-button navigation bar and the camera hole on the
        // sides: the bar's own buttons stay clear of them (the background goes under).
        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)),
) {
    // Narrow (a small phone, a big text size): redo, then the scene's name give their room to the
    // project name; the projects button, the scene's letter and play never go.
    // Each ▶ has its word under it (tour 5, chantier 4): as wide as the word, never cut, at any text size and language.
    val (partStyle, partRoom) = playWord(tr("cette partie"))
    val (songStyle, songRoom) = playWord(tr("le morceau"))
    // Tour 11, MISC-07 (principle 14): with the thumb's bar up, ⤴ / ⋮ live there only. Their room is not handed to the
    // fit: given to it, the name was judged to fit in the row and then hidden there (f105_new_part_130, fresh check).
    val shareHere = !ui.undoAtThumb
    val rowWidth = (if (ui.undo) maxWidth else maxWidth + BUTTON) - (partRoom - BUTTON)
    // A narrow bar (the keys on a small phone at 130 %): « ▶ le morceau » goes up to the name's line, at its end.
    // SEA-47: ↷'s 48 dp are kept for it as soon as ↶ is up here, so the first ↶ (which brings ↷) never sends
    // « ▶ le morceau » up to the name's line, which would move ↶ from under the thumb.
    val redoRoom = ui.redoFirst || (ui.undo && !ui.undoAtThumb)
    val songOnTop = ui.songButton && rowWidth - songRoom - PLAY_GAP - (if (redoRoom) BUTTON else 0.dp) < ALWAYS_SHOWN + PROJECT_ICON
    val fontScale = androidx.compose.ui.platform.LocalDensity.current.fontScale
    fun fitChip(w: Dp, chip: Dp?, redoFirst: Boolean) = topBarLayout(if (songOnTop || !ui.songButton) w else w - songRoom - PLAY_GAP, ui.scene != null, modeChip = chip, redoFirst = redoFirst, fontScale = fontScale)
    // Report 0.22.1: ↶ at the thumb and no room for ↷ here: ↶ is not shown up here either, its 48 dp go to the rest
    // (on Sons the name had gone to a line of its own). ↷ stays at the thumb with it.
    fun fitRow(chip: Dp?) = fitChip(rowWidth, chip, ui.redoFirst)
        .let { if (ui.undo && ui.undoAtThumb && !(it.showRedo && ui.redo)) fitChip(rowWidth + BUTTON, chip, ui.redoFirst).copy(showRedo = false) else it }
    // V1-198, V1-250: the mode's whole word (« Eenvoudig ») where the bar keeps all it shows; else the usual chip, its word smaller.
    val chipMax = ui.mode?.let { mode ->
        val usual = modeChipMax(mode)
        val whole = modeChipWhole(mode)
        val nameStyle = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
        val nameWidth = androidx.compose.ui.text.rememberTextMeasurer().measure(ui.projectName, nameStyle, softWrap = false, maxLines = 1).size.width
        val nameRoom = with(androidx.compose.ui.platform.LocalDensity.current) { nameWidth.toDp() + 1.dp }
        // What a chip of this width leaves: the same row and buttons and, on the name's own line, the whole name on one line.
        fun kept(max: Dp): Any {
            // (The row's own gaps, 2 dp the budget does not count, stay the name's when the chip grows.)
            val l = fitRow(max + CHIP_MARGIN + (if (max > usual) 2.dp else 0.dp)).copy(sceneMaxWidth = 0.dp)
            if (l.modeInRow && !songOnTop) return l
            val rest = maxWidth - 18.dp - (if (songOnTop) songRoom else 0.dp) - (max + CHIP_MARGIN)
            // A name on more lines there already: the chip takes nothing more from it (its width is part of the answer).
            return Triple(l, if (rest >= nameRoom) null else max, songOnTop && rest < SAVED_ROOM)
        }
        // The widest that costs nothing: a word a little smaller still reads whole.
        generateSequence(whole) { it - 1.dp }.takeWhile { it > usual }.firstOrNull { kept(it) == kept(usual) } ?: usual
    }
    val fitted = fitRow(chipMax?.plus(CHIP_MARGIN))
    // Tour 9, F107: the name keeps its place in the row (a line of its own took the screens' height, the keys and
    // the labels lying down); « Sauvegardé » is tried smaller before its tick is left alone (SavedWord).
    val barWidth = maxWidth
    val layout = if (songOnTop) fitted.copy(projectName = false, modeInRow = false) else fitted
    val showRedo = layout.showRedo && ui.redo
    // Report 0.22.1: ↶ and ↷ go together; ↷ without room here, both stay at the thumb only.
    val showUndo = ui.undo && (!ui.undoAtThumb || showRedo)
    // SEA-47 (lot F29): where ↷ comes only after a first ↶ (the Mode simple, or a narrow bar where ↷ has nowhere else),
    // it came in after ↶ and pushed it 48 dp aside: a second tap at the same spot hit « Rétablir ». There ↷ comes in
    // before ↶, so ↶ stays under the thumb. A wide Pro bar, where ↷ is always there, keeps ↶ ↷.
    val redoBeforeUndo = !ui.undoAtThumb && (ui.mode == true || (ui.redoFirst && !fitChip(rowWidth, chipMax?.plus(CHIP_MARGIN), redoFirst = false).showRedo))
    androidx.compose.foundation.layout.Column {
    // Squeezed (a small phone with a big text size): the project's name gets a line of its own
    // above the buttons (never gone), the folder alone stays in the row.
    if (!layout.projectName && layout.nameShown) {
        Row(
            // With the mode chip (no room for it in the row) the line is as high as its touch target.
            // At least that high: a big text (the phone's font at 200 %) makes the name taller than 24 dp, never cut.
            Modifier.fillMaxWidth().heightIn(min = if (songOnTop) 52.dp else if (ui.mode != null && !layout.modeInRow) 48.dp else 24.dp)
                .padding(start = 12.dp, end = if (songOnTop || (ui.mode != null && !layout.modeInRow)) 6.dp else 12.dp)
                .combinedClickable(onClick = actions.projects, onLongClick = actions.rename, onLongClickLabel = tr("Renommer le morceau"))
                .testTag("top_project_line"),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Tour 10, F107 (« Mon … » and a lone tick at 200 %): « ✓ Sauvegardé » under the name, as in the row, so
            // neither takes the other's room; the name goes over up to three lines (whole words, a size smaller) before « … ».
            // With « le morceau » here too and no room left for the word next to them (200 %), the mode chip goes under it.
            val chipHere = ui.mode != null && !layout.modeInRow
            val chipUnder = chipHere && songOnTop && barWidth - 18.dp - songRoom - (chipMax!! + CHIP_MARGIN) < SAVED_ROOM
            androidx.compose.foundation.layout.Column(Modifier.weight(1f)) {
                val nameStyle = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                Text(
                    ui.projectName, style = nameStyle, maxLines = 3, overflow = TextOverflow.Ellipsis,
                    autoSize = com.pocketstudio.ui.WholeWordsAutoSize(neverUnder11(), nameStyle.fontSize),
                )
                if (ui.recordInto != null) {
                    Text(tr("REC dans %s", ui.recordInto), style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.sp), color = Neon.RedText, maxLines = 1, modifier = Modifier.testTag("top_record_into"))
                } else if (ui.exporting != null) ExportWord(ui.exporting) else if (ui.saved) SavedWord()
                if (chipUnder) ModeChip(ui.mode!!, actions.mode, max = chipMax!!)
            }
            if (chipHere && !chipUnder) ModeChip(ui.mode!!, actions.mode, max = chipMax!!)
            if (songOnTop) NamedPlay(tr("le morceau"), songStyle, tr("Jouer le morceau"), ui.songPlaying, "top_song", songRoom, actions.playSong)
        }
    }

    // Tour 11, mo25: a name on three lines (or none) leaves no room under it: « ✓ Sauvegardé » goes on the folder.
    // Fresh review (correctif CSB): set from the name box during layout, so the folder follows one frame later (a
    // one-frame lag when the fit changes, no loop: the value is stable on the next pass).
    var statusOnFolder by remember { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 6.dp).testTag("top_bar"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            Modifier.weight(1f).widthIn(min = 48.dp).clip(RoundedCornerShape(12.dp))
                .combinedClickable(onClick = actions.projects, onLongClick = actions.rename, onLongClickLabel = tr("Renommer le morceau"))
                .padding(vertical = 6.dp, horizontal = 4.dp)
                .spot("top_projects", tr("Mes projets"))
                .testTag("top_projects"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box {
                Box(
                    Modifier.size(34.dp).clip(RoundedCornerShape(10.dp))
                        .background(Brush.linearGradient(listOf(Neon.Cyan, lerp(Neon.Cyan, Color.Black, 0.3f))))
                        .background(GLOSS),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.FolderOpen, contentDescription = tr("Mes projets"), tint = Neon.OnAccent, modifier = Modifier.size(18.dp))
                }
                // Tour 5, moyens2: the folder alone (no name in the bar), « ✓ Sauvegardé » and « REC dans … » stay, on it.
                if (!layout.nameShown || (layout.projectName && statusOnFolder)) FolderStatus(ui, Modifier.align(Alignment.BottomEnd).offset(x = 3.dp, y = 3.dp))
            }
            if (layout.projectName && layout.nameShown) androidx.compose.foundation.layout.BoxWithConstraints nameBox@{ val room = this@nameBox.maxWidth; val tall = this@nameBox.maxHeight; androidx.compose.foundation.layout.Column {
                // Testers (lot « tuto 4 »): « Mon pro… »: a name that does not fit gets smaller, step by step (tried again
                // at its usual size when the room changes). Tour 11, mo25 (« Mon pre… » on Sons in Pro): down to 11 sp as
                // seen at 100 %; a name still too long there goes on two lines, whole words (never « … », never rolling by:
                // a rolling name was drawn past its box, CI 46743911076). Lines no taller than the words (the row is 56 dp
                // high, « ✓ Sauvegardé » under it: a 200 % font let a full-height line run over the row's bottom); on two
                // lines « ✓ Sauvegardé » keeps its word when it still fits under them, else its tick alone; on three, the
                // whole height is the name's and the tick goes on the folder; a name that does not fit even so (a long
                // word, a very narrow bar) is not shown in the row (the folder alone, as on the narrowest bars).
                val nameStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                val savedStyle = MaterialTheme.typography.labelSmall
                val measurer = androidx.compose.ui.text.rememberTextMeasurer()
                val density = androidx.compose.ui.platform.LocalDensity.current
                val floor = neverUnder11().value
                val savedText = tr("Sauvegardé")
                val fitted = remember(ui.projectName, room, tall, nameStyle, savedStyle, floor, density, savedText) {
                    with(density) {
                        fun at(size: Float) = nameStyle.copy(fontSize = size.sp, lineHeight = (size * 1.2f).sp)
                        val sizes = generateSequence(nameStyle.fontSize.value) { it - 0.5f }.takeWhile { it >= floor - 0.01f }.map(::at)
                        val wide = androidx.compose.ui.unit.Constraints(maxWidth = room.roundToPx().coerceAtLeast(1))
                        val savedTall = measurer.measure(savedText, savedStyle.copy(fontSize = floor.sp), maxLines = 1).size.height.toDp()
                        // One line, as the Text lays it out (its width in pixels, and no taller than the bar: a 200 % font).
                        sizes.firstNotNullOfOrNull { st ->
                            measurer.measure(ui.projectName, st, softWrap = false, maxLines = 1, constraints = wide)
                                .takeIf { !it.hasVisualOverflow }?.size?.height?.toDp()?.takeIf { it <= tall }?.let { st to it }
                        }?.let { (st, h) ->
                            return@with NameFit(st, 1, if (h + savedTall <= tall) NameStatus.Word else if (h + 14.dp <= tall) NameStatus.Tick else NameStatus.Folder)
                        }
                        fun whole(st: androidx.compose.ui.text.TextStyle, lines: Int) = measurer.measure(ui.projectName, st, maxLines = lines, constraints = wide)
                            .takeIf { it.lineCount <= lines && com.pocketstudio.ui.WholeWordsAutoSize.fits(it, ui.projectName) }?.size?.height?.toDp()
                        // Two lines with « ✓ Sauvegardé » (or its tick) under them.
                        sizes.firstNotNullOfOrNull { st -> whole(st, 2)?.takeIf { it + 14.dp <= tall }?.let { st to it } }
                            ?.let { (st, h) -> return@with NameFit(st, 2, if (h + savedTall <= tall) NameStatus.Word else NameStatus.Tick) }
                        // Up to three lines, the whole height: the tick goes on the folder.
                        sizes.firstOrNull { st -> whole(st, 3)?.let { it <= tall } == true }?.let { return@with NameFit(it, 3, NameStatus.Folder) }
                        // Not even so (a long word on a narrow bar): no name in the row, never cut; the folder keeps the tick.
                        null
                    }
                }
                // « REC dans … » has no tick of its own: with no room for its words under the name, it goes on the folder.
                val onFolder = fitted == null || fitted.status == NameStatus.Folder || (fitted.status == NameStatus.Tick && ui.recordInto != null)
                SideEffect { statusOnFolder = onFolder }
                if (fitted != null) Text(
                    ui.projectName, style = fitted.style, maxLines = fitted.lines,
                    // A layout callback keeps the text's own layout for TalkBack and the tests (without one, Compose lays it
                    // out again for them in the whole box's width and calls it wider than it is: « the project's name whole »).
                    onTextLayout = {},
                )
                if (fitted == null || onFolder) {
                    // On the folder (above).
                } else if (ui.recordInto != null) {
                    Text(
                        tr("REC dans %s", ui.recordInto), style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.sp), color = Neon.RedText,
                        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.testTag("top_record_into"),
                    )
                } else if (ui.exporting != null) {
                    ExportWord(ui.exporting)
                } else if (ui.saved) {
                    // Nothing to save by hand: said where the project is named, quietly.
                    // Audit ultra round 1, n° 26 (seat B b: « une minuscule coche »): the tick and its word larger, in the accent.
                    // Its word does not fit under the name, even smaller: the tick alone (the word said to TalkBack).
                    SavedWord(word = fitted.status == NameStatus.Word)
                }
            } }
        }
        if (ui.mode != null && layout.modeInRow) ModeChip(ui.mode, actions.mode, max = chipMax!!)
        if (ui.scene != null && layout.scene != SceneChipMode.Hidden) {
            SceneChip(ui.scene, layout.scene == SceneChipMode.Full, layout.sceneMaxWidth, actions, onRename)
        }
        val redoButton: @Composable () -> Unit = {
            if (showRedo) {
                IconButton(onClick = actions.redo, enabled = ui.canRedo, modifier = Modifier.testTag("top_redo")) {
                    Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = tr("Rétablir"))
                }
            }
        }
        if (redoBeforeUndo) redoButton()
        if (showUndo) IconButton(onClick = actions.undo, enabled = ui.canUndo, modifier = Modifier.spot("top_undo", tr("Annuler (défaire)")).testTag("top_undo")) {
            Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = tr("Annuler la dernière action"))
        }
        if (!redoBeforeUndo) redoButton()
        // Record: a red dot, pulsing and glowing while armed.
        // Report 0.22.1-7 (lights/frames): the pulse ran on every frame of every tab even when nothing recorded, and was
        // read while composing, so the bar was composed and the window drawn again at each vsync (Live: 594 frames in
        // 5 s). It runs only while recording, steps on the shared grid of what moves, and is read only when drawing.
        val pulse = rememberRecPulse(ui.recording)
        IconButton(
            onClick = actions.toggleRecord,
            modifier = Modifier.spot("top_record", tr("Enregistrer")).testTag("top_record")
                .semantics { recPulse = if (pulse != null) "pulsing" else "still" },
        ) {
            val rest = Neon.TextSecondary.copy(alpha = 0.5f)
            val red = Neon.Red
            Box(
                Modifier.size(30.dp).clip(CircleShape)
                    .background(if (ui.recording) Neon.Red.copy(alpha = 0.18f) else Color.Transparent)
                    .drawBehind {
                        val w = 1.5.dp.toPx()
                        val color = if (ui.recording) red.copy(alpha = pulse?.value ?: 1f) else rest
                        drawCircle(color, radius = size.minDimension / 2f - w / 2f, style = androidx.compose.ui.graphics.drawscope.Stroke(w))
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Filled.FiberManualRecord,
                    contentDescription = ui.recordLabel ?: when {
                        ui.micTake && ui.recording -> tr("Arrêter la prise et la garder")
                        ui.micTake -> tr("Enregistrer le micro sur la piste audio")
                        ui.recording -> tr("Arrêter l'enregistrement")
                        else -> tr("Enregistrer ce que je joue")
                    },
                    tint = if (ui.recording) Neon.Red else Neon.Red.copy(alpha = 0.7f),
                    modifier = Modifier.size(14.dp).graphicsLayer { alpha = pulse?.value ?: 1f },
                )
            }
        }
        // « ▶ cette partie » (tour 5, chantier 4): the part open, looped. Round 3, n° 34: the label says what a touch does now.
        // Tour 5, moyens M2: during a take on the song it stops too (RhythmViewModel.togglePart), so it shows ■ « Arrêter ».
        val stopsTake = ui.recording && ui.songPlaying
        NamedPlay(tr("cette partie"), partStyle, tr("Jouer cette partie"), ui.partPlaying || stopsTake, "top_play", partRoom, actions.togglePlay)
        // Apart, the two words never read as one (« cette partie le morceau »).
        if (ui.songButton && !songOnTop) Spacer(Modifier.width(PLAY_GAP))
        if (ui.songButton && !songOnTop) NamedPlay(tr("le morceau"), songStyle, tr("Jouer le morceau"), ui.songPlaying, "top_song", songRoom, actions.playSong)
        val more = actions.more
        if (!shareHere) {
            // One ⤴ and one ⋮ per screen (DESIGN, principle 14): the thumb's bar right under the page has them.
        } else if (more != null) {
            // Mode simple: « Partager » is a tab; the rest of the app is on the Plus page.
            IconButton(onClick = more, modifier = Modifier.spot("top_more", tr("Plus de choix")).testTag("top_more")) {
                Icon(Icons.Filled.MoreVert, contentDescription = tr("Plus de choix"), tint = Neon.TextPrimary)
            }
        } else {
            // ⤴ Partager, the last thing done to a song, always one touch away (« Prêt à partager ? »).
            IconButton(onClick = actions.share, modifier = Modifier.spot("top_share", tr("Partager mon morceau")).testTag("top_share")) {
                Icon(Icons.Filled.Share, contentDescription = tr("Partager mon morceau"), tint = Neon.TextPrimary)
            }
        }
    }
    }
    // Over the bar's foot: the page under it does not move as it comes and goes.
    if (ui.exporting != null) ExportLine(ui.exporting, ui.exportingWhat, Modifier.align(Alignment.BottomCenter))
}

/** T18-11, V2-028: « Je change d'onglet pendant la création des fichiers : un signe en haut montre qu'elle avance. » */
@Composable
private fun ExportLine(percent: Int, what: String?, modifier: Modifier) {
    val words = if (what == null) tr("Création du son… %d %%", percent) else "$what · $percent %"
    val fill = Neon.Cyan
    val track = Neon.SurfaceHigh
    Box(
        modifier.fillMaxWidth().height(3.dp)
            .drawBehind {
                drawRect(track)
                drawRect(fill, size = size.copy(width = size.width * percent / 100f))
            }
            .semantics { contentDescription = words }.testTag("top_export"),
    )
}

/** V2-028: the same line over the pages whose top bar is away: the Live, the timeline, the pads full screen, the cut, Pad Live. */
@Composable
@NonRestartableComposable
internal fun BoxScope.ExportOver(shell: Shell) {
    val barAway = shell.showLive || shell.showTimelineState.value || shell.showLivePadsState.value ||
        com.pocketstudio.app.remix.cutOnScreen.value || shell.showPadLiveState.value
    if (!barAway) return
    val making = com.pocketstudio.app.export.ExportRun.state.collectAsStateWithLifecycle().value ?: return
    ExportLine(
        (making.fraction * 100).toInt().coerceIn(0, 100), making.title,
        // Pad Live is drawn at 3.
        Modifier.zIndex(4f).align(Alignment.TopCenter).windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top)),
    )
}

/** V2-028: how far the files are, in the place of « ✓ Sauvegardé » under the song's name while they are made. */
@Composable
private fun ExportWord(percent: Int) = Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.testTag("top_export_word")) {
    Icon(Icons.Filled.Share, contentDescription = null, tint = Neon.Cyan, modifier = Modifier.size(14.dp))
    Text(
        "$percent %", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.sp, fontWeight = FontWeight.Bold), color = Neon.Cyan,
        maxLines = 1, softWrap = false, modifier = Modifier.padding(start = 2.dp),
    )
}

/**
 * Tour 5, moyens2 (phone runs, Mode simple at Taille 130 %): with the folder alone in the row, what was said under the
 * name, on the folder's corner: a red dot while the ● records into another part (« REC dans B · Refrain », heard), else
 * the green tick of « Sauvegardé ». No width taken, no line added.
 */
@Composable
private fun FolderStatus(ui: TopBarUi, modifier: Modifier) {
    val into = ui.recordInto
    if (into != null) {
        val words = tr("REC dans %s", into)
        Box(
            modifier.size(14.dp).clip(CircleShape).background(Neon.Background).padding(2.dp).clip(CircleShape).background(Neon.Red)
                .semantics { contentDescription = words }.testTag("top_record_into"),
        )
    } else if (ui.saved) {
        val words = tr("Sauvegardé")
        Box(
            modifier.size(16.dp).clip(CircleShape).background(Neon.Background).semantics { contentDescription = words }.testTag("top_saved"),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.Check, contentDescription = null, tint = Neon.Acid, modifier = Modifier.size(13.dp))
        }
    }
}

/**
 * The word under a top ▶ (« cette partie », « le morceau »): small, semi-bold, one line. 10.5 sp: at 11 sp bold « cette
 * partie » took 20 dp more than the old ▶ and pushed the project's name to a line of its own at Taille 130 % on a
 * 411 dp phone (48 dp less for the keys); now about 10.
 */
@Composable
private fun playWordStyle() = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, lineHeight = 12.sp, letterSpacing = 0.sp, fontWeight = FontWeight.SemiBold)

/**
 * A named ▶'s word as drawn and its button's width: the word whole, 48 dp at least. A big text (the phone's font at 200 %)
 * would make « cette partie » 115 dp wide and taller than the bar: past [PLAY_WORD_MAX] the word is set smaller, never
 * smaller than at the usual size (CaptureMatrixBigFontTest: « cette partie » cut at its foot, 21 dp shown of 25).
 */
@Composable
private fun playWord(word: String): Pair<androidx.compose.ui.text.TextStyle, Dp> {
    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
    val base = playWordStyle()
    val density = androidx.compose.ui.platform.LocalDensity.current
    return remember(word, base, density) {
        fun width(style: androidx.compose.ui.text.TextStyle) = with(density) { measurer.measure(word, style, softWrap = false, maxLines = 1).size.width.toDp() }
        val w = width(base)
        // Tour 5, lot « langues » (200 % in Hindi and Arabic: « यह पार्ट », « هذا الجزء » past the bar's foot): never taller
        // than at 130 % either (it still grows with the phone's font up to there).
        val k = minOf(if (w > PLAY_WORD_MAX) PLAY_WORD_MAX / w else 1f, 1.3f / density.fontScale.coerceAtLeast(1.3f))
        val style = if (k < 1f) base.copy(fontSize = base.fontSize * k, lineHeight = base.lineHeight * k) else base
        style to maxOf(BUTTON, (if (style === base) w else width(style)) + PLAY_WORD_MARGIN)
    }
}

/** Between « ▶ cette partie » and « ▶ le morceau » side by side. */
private val PLAY_GAP = 8.dp

/** The widest a ▶'s word gets (« cette partie » is 57 dp at the usual size, set a hair smaller): its button 58 dp. */
private val PLAY_WORD_MAX = 56.dp

private val PLAY_WORD_MARGIN = 2.dp

/**
 * A ▶ with its word under it (tour 5, chantier 4, Benjamin's 2B: two ▶, « on ne sait pas ce que chacun fait »): [word]
 * says what it plays, [talk] is what TalkBack says ([playing]: « Arrêter », what a touch does then). A 34 dp disc that
 * glows while it plays, in a touch target [room] wide and 48 dp high at least.
 */
@Composable
private fun NamedPlay(word: String, style: androidx.compose.ui.text.TextStyle, talk: String, playing: Boolean, tag: String, room: Dp, onClick: () -> Unit) {
    val playColor = if (playing) Neon.Acid else Neon.Cyan
    val said = if (playing) tr("Arrêter") else talk
    androidx.compose.foundation.layout.Column(
        // No rounded clip: the word sits at the button's foot, its corners cut « cette partie » to « ette parti ».
        Modifier.width(room).heightIn(min = 48.dp)
            .clickable(role = Role.Button, onClickLabel = said, onClick = onClick)
            .semantics { contentDescription = said }
            .spot(tag, said)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier.requiredSize(34.dp).liveGlow(playing, Neon.Acid, inset = 2.dp)
                .shadow(if (playing) 2.dp else 5.dp, CircleShape, ambientColor = playColor, spotColor = playColor)
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(lerp(playColor, Color.White, 0.2f), playColor)))
                .background(GLOSS),
            contentAlignment = Alignment.Center,
        ) {
            Icon(if (playing) Icons.Filled.Stop else Icons.Filled.PlayArrow, contentDescription = null, tint = Neon.OnAccent, modifier = Modifier.size(22.dp))
        }
        Text(
            word, style = style, color = if (playing) Neon.Acid else Neon.TextPrimary,
            maxLines = 1, softWrap = false, textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.padding(top = 1.dp),
        )
    }
}

/** The scene being edited ("A · Intro ▾"): a touch lists every scene to pick another, or a new empty one. */
@Composable
private fun SceneChip(scene: SceneChipUi, full: Boolean, maxWidth: Dp, actions: TopBarActions, onRename: () -> Unit) {
    var open by remember { mutableStateOf(false) }
    val title = scene.titles.getOrElse(scene.current) { Scene.NAMES.getOrElse(scene.current) { "?" } }
    val letter = Scene.NAMES.getOrElse(scene.current) { "?" }
    // A 36 dp chip inside a 48 dp touch target (the bar is 56 dp high).
    Box(Modifier.heightIn(min = 48.dp), contentAlignment = Alignment.Center) {
        Row(
            Modifier.padding(horizontal = 2.dp).widthIn(min = 48.dp, max = maxWidth).height(36.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Neon.Cyan.copy(alpha = 0.14f))
                .border(1.dp, Neon.Cyan.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                .clickable(role = Role.Button, onClickLabel = tr("Changer de partie")) { open = true }
                .semantics { contentDescription = tr("Partie en cours : %s. Toucher pour changer de partie.", title) }
                // The letter alone in its 52 dp: less air around it and a smaller arrow, for a whole letter at 200 % (TUTOB-63).
                .padding(start = if (full) 10.dp else 8.dp, end = if (full) 4.dp else 2.dp)
                .spot("top_scene", tr("Partie modifiée"))
                .testTag("top_scene"),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                if (full) title else letter,
                // The letter's line no taller than the 36 dp chip at 200 % (20 sp were 40 dp: never whole).
                style = MaterialTheme.typography.labelLarge.let { if (full) it else it.copy(lineHeight = 1.15.em) }, fontWeight = FontWeight.Bold, color = Neon.Cyan,
                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false).testTag("top_scene_text"),
                autoSize = if (full) null else com.pocketstudio.ui.WholeWordsAutoSize(neverUnder11(), MaterialTheme.typography.labelLarge.fontSize),
            )
            Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = Neon.Cyan, modifier = Modifier.size(if (full) 20.dp else 18.dp))
        }
        ScaledDropdownMenu(expanded = open, onDismissRequest = { open = false }, modifier = Modifier.testTag("scene_menu")) {
            Text(
                tr("Partie à modifier"), style = MaterialTheme.typography.labelSmall, color = Neon.TextSecondary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )
            numberedTitles(scene.titles).forEachIndexed { i, t ->
                val current = i == scene.current
                DropdownMenuItem(
                    text = {
                        Text(
                            if (i in scene.empty && !current) tr("%s (vide)", t) else t,
                            fontWeight = if (current) FontWeight.Bold else FontWeight.Normal,
                            color = if (current) Neon.Cyan else Neon.TextPrimary,
                        )
                    },
                    leadingIcon = {
                        if (current) Icon(Icons.Filled.Check, contentDescription = tr("Partie en cours"), tint = Neon.Cyan)
                        else Spacer(Modifier.size(24.dp))
                    },
                    onClick = {
                        open = false
                        if (!current) actions.selectScene(i)
                    },
                    modifier = Modifier.testTag("scene_pick_$i"),
                )
            }
            HorizontalDivider(color = Neon.Outline.copy(alpha = 0.45f))
            DropdownMenuItem(
                text = { Text(tr("Nouvelle partie vide")) },

                leadingIcon = { Icon(Icons.Filled.Add, contentDescription = null, tint = Neon.Acid) },
                onClick = {
                    open = false
                    actions.newScene()
                },
                modifier = Modifier.testTag("scene_new"),
            )
            // Tour 9, D10 (seats 27, 37, 08, 23, 48, 60, 63): the part was named from Structure only.
            if (actions.renameScene != null) DropdownMenuItem(
                text = { Text(tr("Renommer")) },
                leadingIcon = { Icon(Icons.Filled.Edit, contentDescription = null, tint = Neon.Cyan) },
                onClick = {
                    open = false
                    onRename()
                },
                modifier = Modifier.testTag("scene_rename"),
            )
            if (scene.current in scene.empty && actions.canRemoveScene(scene.current)) DropdownMenuItem(
                text = { Text(tr("Supprimer")) },
                leadingIcon = { Icon(Icons.Filled.Delete, contentDescription = null, tint = Neon.RedText) },
                onClick = {
                    open = false
                    actions.removeScene(scene.current)
                },
                modifier = Modifier.testTag("scene_remove"),
            )
        }
    }
}

/** Tests: whether the record dot pulses ("pulsing") or stays still ("still"). */
val RecPulseKey = androidx.compose.ui.semantics.SemanticsPropertyKey<String>("RecPulse")
private var androidx.compose.ui.semantics.SemanticsPropertyReceiver.recPulse by RecPulseKey

/**
 * The record dot's pulse (0.35 to 1 and back each second) while [recording], stepped on the shared grid of what moves;
 * null when nothing records or animations are off (the dot stays plain). Read it only when drawing.
 */
@Composable
private fun rememberRecPulse(recording: Boolean): androidx.compose.runtime.State<Float>? {
    if (!recording || com.pocketstudio.ui.rememberReducedMotion()) return null
    val pulse = remember { androidx.compose.runtime.mutableFloatStateOf(1f) }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        val start = androidx.compose.runtime.withFrameNanos { it }
        while (true) {
            com.pocketstudio.ui.withInfiniteMovingFrame { t ->
                val ms = ((t - start) / 1_000_000L) % 1000L
                val up = if (ms < 500L) ms / 500f else (1000L - ms) / 500f
                pulse.floatValue = 1f - 0.65f * androidx.compose.animation.core.FastOutSlowInEasing.transform(up)
            }
        }
    }
    return pulse
}
