@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.pocketstudio.app.rhythm

import com.pocketstudio.ui.ScaledAlertDialog
import com.pocketstudio.ui.ScaledDropdownMenu

import com.pocketstudio.app.acid.restWatched
import com.pocketstudio.app.learn.spot
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.i18n.trCount
import com.pocketstudio.model.i18n.percent

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.draw.drawBehind
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.DropdownMenu
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import com.pocketstudio.ui.fadingHorizontalScroll
import com.pocketstudio.ui.padLight
import com.pocketstudio.ui.WithHelp
import com.pocketstudio.ui.HelpDot
import com.pocketstudio.app.help.Glossary
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Close
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.clickable
import androidx.compose.runtime.saveable.rememberSaveable
import com.pocketstudio.model.PadSample
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import com.pocketstudio.ui.aspectRatioAtMost
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Piano
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.relocation.bringIntoViewRequester
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.ui.input.pointer.PointerEventPass
import com.pocketstudio.ui.fadingTopEdge
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import com.pocketstudio.ui.ProSlider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.material3.AlertDialog
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.scale
import androidx.compose.runtime.remember
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.pocketstudio.model.Project
import com.pocketstudio.model.showsFx
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.sceneLabel
import com.pocketstudio.ui.MonoStyle
import com.pocketstudio.ui.LinkRow
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.pillColors
import com.pocketstudio.ui.NeonCard
import com.pocketstudio.ui.SectionLabel
import kotlin.math.roundToInt
import androidx.compose.ui.semantics.selected

data class RhythmActions(
    val togglePlay: () -> Unit = {},
    val toggleMetronome: () -> Unit = {},
    val toggleCountIn: () -> Unit = {},
    val hitPad: (Int) -> Unit = {},
    val toggleStep: (Int) -> Unit = {},
    /** Drum loop length in bars (1 to 4). */
    val setBars: (Int) -> Unit = {},
    val fill: (every: Int) -> Unit = {},
    val rotate: (by: Int) -> Unit = {},
    val cycleRoll: (step: Int) -> Unit = {},
    /** The selected pad's pan, -1..1. */
    val setPadPan: (Float) -> Unit = {},
    /** One hit's own pan (-1..1) and pitch (semitones) on the selected pad. */
    val setHitPan: (step: Int, pan: Float) -> Unit = { _, _ -> },
    val setHitPitch: (step: Int, pitch: Int) -> Unit = { _, _ -> },
    /** One hit's micro-timing in ms (early < 0 < late). */
    val setHitOffset: (step: Int, ms: Float) -> Unit = { _, _ -> },
    /** One hit's strength, 0.05..1, on the selected pad (« Force »). */
    val setHitVelocity: (step: Int, velocity: Float) -> Unit = { _, _ -> },
    /** Opens the drums' quick effects. */
    val openEffects: () -> Unit = {},
    /** Opens the effects of the selected pad only. */
    val openPadEffects: () -> Unit = {},
    /** The pad's sample on the synth keyboard (opens Synthé). */
    val toKeyboard: () -> Unit = {},
    /** « Garder dans ma bibliothèque »: the selected pad's own sound, kept for every project. */
    val keepInLibrary: () -> Unit = {},
    /** Opens the sound library for the selected pad. */
    val openLibrary: () -> Unit = {},
    /** All-pads grid: (lane, step). */
    val toggleHit: (Int, Int) -> Unit = { _, _ -> },
    val cycleVelocity: (Int) -> Unit = {},
    val clearPad: () -> Unit = {},
    val nudgeTempo: (Int) -> Unit = {},
    val tapTempo: () -> Unit = {},
    /** A touch on the tempo: the tempo sheet (keypad, ready-made tempos), as from the top. */
    val openTempo: () -> Unit = {},
    val setSwing: (Double) -> Unit = {},
    val undo: () -> Unit = {},
    val redo: () -> Unit = {},
    val importSample: () -> Unit = {},
    val startRecording: () -> Unit = {},
    val stopRecording: () -> Unit = {},
    val removeSample: () -> Unit = {},
    val dismissSampleError: () -> Unit = {},
    val editSample: (key: String?, transform: (PadSample) -> PadSample) -> Unit = { _, _ -> },
    val openSlicer: () -> Unit = {},
    val closeSlicer: () -> Unit = {},
    val setSliceMode: (SliceMode) -> Unit = {},
    val setSliceSensitivity: (Float) -> Unit = {},
    val setSliceGrid: (Int) -> Unit = {},
    val toggleSliceMarker: (at: Float, width: Float) -> Unit = { _, _ -> },
    val applySlices: () -> Unit = {},
    val resampleSong: (bars: Int) -> Unit = {},
    val cancelResample: () -> Unit = {},
    val importFolder: () -> Unit = {},
    /** A sample pack as a .zip file. */
    val importZip: () -> Unit = {},
    /** A pad held: chosen without sounding (its sheet opens on it). */
    val selectPad: (Int) -> Unit = {},
    /** Pad (lane)'s own volume (0.8 = the kit's level), pan (-1..1), cut. */
    val setPadVolume: (Int, Float) -> Unit = { _, _ -> },
    val setPadPanOf: (Int, Float) -> Unit = { _, _ -> },
    /** Pad (lane)'s pan gesture ended (one journal line per gesture). */
    val padPanDone: (Int) -> Unit = {},
    val togglePadMute: (Int) -> Unit = {},
    /** Pad (lane) back to the kit's own voice. */
    val removeSampleOf: (Int) -> Unit = {},
    /** Sounds of the pad's kind its sheet offers (names), and one of them put on pad (lane). */
    val padSounds: (Int) -> List<String> = { emptyList() },
    val pickPadSound: (Int, Int) -> Unit = { _, _ -> },
    /** « Couches » (Pro): sound [i] of the pad's sheet becomes a layer of pad [lane]. */
    val addPadLayer: (lane: Int, i: Int) -> Unit = { _, _ -> },
    val removePadLayer: (lane: Int, index: Int) -> Unit = { _, _ -> },
    val setPadLayerFrom: (lane: Int, index: Int, from: Int) -> Unit = { _, _, _ -> },
    /** « ▶ Écouter seul » of a pad (its sheet): alone in a loop, or stopped. */
    val listenPadAlone: ((Int) -> Unit)? = null,
    val holdAlone: () -> (() -> Unit) = { {} },
    /** « Kit ▾ »: the list is about to show (packs read again), and a kit chosen (whole kit, one undo step). */
    val openKits: () -> Unit = {},
    val chooseKit: (String) -> Unit = {},
    /** A finger drawn across the steps: a cell set ([on]) or emptied; [paintEnd] when lifted (one undo step). */
    val paintStep: (step: Int, on: Boolean) -> Unit = { _, _ -> },
    val paintEnd: () -> Unit = {},
    /** A hit held: its roll (×1..×8, [ramp] 1 rising, -1 falling), or 32nds over its beat. */
    val setRoll: (step: Int, repeats: Int, ramp: Int) -> Unit = { _, _, _ -> },
    val burst: (step: Int, ramp: Int) -> Unit = { _, _ -> },
    /** A held hit made a triplet: [hits] over [span] steps (3 over 2: « Triolet »), [ramp] as in [setRoll]. */
    val setSpread: (step: Int, hits: Int, span: Int, ramp: Int) -> Unit = { _, _, _, _ -> },
    /** Phase 37: the selected pad's own loop in steps (0 = the pattern's), a polyrhythm. */
    val setPadLength: (Int) -> Unit = {},
    /** Phase 37: a hit's chance to play on each pass (5..100 %), and « Autre tirage » (the chances drawn again). */
    val setHitChance: (step: Int, chance: Int) -> Unit = { _, _ -> },
    val rerollChances: () -> Unit = {},
)

/** The selected pad's own sound, if any, and what the sampler is busy with. */
data class PadSoundUi(
    val info: Map<String, SampleInfo> = emptyMap(),
    val task: SampleTask = SampleTask.Idle,
    val slicer: SlicerUi? = null,
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RhythmScreen(
    project: Project,
    transport: TransportUi,
    /**
     * Where the song plays and the pads lit: read where it shows (the cell under the playhead, a pad that sounds),
     * never by the whole screen (tour 5 « jank »: the screen composed at each step, 31 % slow frames on Sons).
     */
    live: () -> LiveUi,
    canUndo: Boolean,
    canRedo: Boolean,
    actions: RhythmActions,
    modifier: Modifier = Modifier,
    padSound: PadSoundUi = PadSoundUi(),
    /** Shown above everything (the "Prochaine étape" card); [showGrid] scrolls the steps into view. */
    header: @Composable (showGrid: () -> Unit) -> Unit = {},
    /** The kits « Kit ▾ » offers. */
    kits: List<KitChoice> = emptyList(),
    /**
     * Under the pads: a take of the pads (its count-in, its card) or « Garder ce que je viens de
     * jouer » once pads were played (the record bar, given by the app; it shows nothing otherwise).
     */
    record: (@Composable () -> Unit)? = null,
    /**
     * Audit final (08): the Mode simple's Rythme: pads, cells, length, swing; no rolls, pan, pitch,
     * polyrhythm, sample editing (envelope, choke group, slices), import or capture, no effects.
     */
    simple: Boolean = false,
    /** Audit final: the sheet of pad [openPad] asked for from outside (the Guide's « Autre idée de son » of the kick), then [padOpened]. */
    openPad: Int? = null,
    padOpened: () -> Unit = {},
    /** The pads heard alone now (« Écouter seul »). */
    alonePads: Set<Int> = emptySet(),
) {
    // A pad held (its sheet) and the kit list.
    var padSheet by rememberSaveable { mutableStateOf<Int?>(null) }
    var kitSheet by rememberSaveable { mutableStateOf(false) }
    val sheetOf: (Int) -> Unit = { lane -> actions.selectPad(lane); padSheet = lane }
    // Owner (2026-11-04): a pad held goes straight to « Changer le son » (the library, for that pad), as the
    // pad card's button does; its sheet (volume, pan, layers…) is the card's « Réglages du pad ». Audit ultra
    // round 2, zone 1, n° 6 (owner: « toujours le même »): always, a sound still being put on a pad too (the
    // library's « Poser » then says to wait); it showed the pad's sheet then, a pad stuck « busy » for good.
    val hold: (Int) -> Unit = { lane -> actions.selectPad(lane); actions.dismissSampleError(); actions.openLibrary() }
    androidx.compose.runtime.LaunchedEffect(openPad) {
        openPad?.takeIf { it in project.drums.lanes.indices }?.let(sheetOf)
        if (openPad != null) padOpened()
    }
    val kit = kitName(project)
    // DIALOG-94 (seat t9-25): the Tempo sheet closed, this line stood half under the tutorial's panel, cut mid-word;
    // while the tutorial is on it shows whole or not at all, as the grid's rows do (T14-TUTO-4).
    val tutoOn = com.pocketstudio.app.tuto.TutoHints.active
    val kitBar: @Composable () -> Unit = {
        Row(Modifier.wholeInTuto(tutoOn), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KitChip(kit, onClick = { actions.openKits(); kitSheet = true })
            // A pad only sounds: what stays in the beat is in the cells (beginners tap pads and wait).
            // SEA-87: the pads' badges (« G 30 », « D 45 », « FX ») are said in words once one shows.
            val panned = project.drums.lanes.take(16).any { kotlin.math.abs(it.pan) > 0.05f }
            val fx = (0 until minOf(16, project.drums.lanes.size)).any { project.mixer.channels.getOrNull(com.pocketstudio.model.Mixer.padChannel(it))?.showsFx() == true }
            val badges = (if (panned) " " + tr("G\u00A030, D\u00A045 : le son du pad est placé à gauche ou à droite.") else "") +
                (if (fx) " " + tr("FX : le pad a ses propres effets.") else "")
            Text(
                tr("Les pads sonnent, les cases gardent les coups. Appui long : changer le son.") + badges,
                // Tour 9, F050: read in full (three lines at most cut its end at 100 % on a 360 dp phone), and
                // no word split over two lines at 200 % beside the kit's chip.
                // T12-27: nor « Przytrzymaj / : » at Taille 130 %; the lines shrink with the letters.
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 1.4.em), color = Neon.TextSecondary, maxLines = 8,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                autoSize = com.pocketstudio.ui.WholeWordsAutoSize(
                    (8f / androidx.compose.ui.platform.LocalDensity.current.fontScale.coerceAtLeast(1f)).sp, MaterialTheme.typography.bodySmall.fontSize,
                ),
                modifier = Modifier.weight(1f).testTag("pads_hint"),
            )
        }
    }
    padSheet?.let { lane ->
        // C18T-64, C18-rythme-185: derived, so the sounds read while the sheet is open appear in it (the app's action reads their state).
        val sounds by remember(lane, project.drums.lanes[lane].sample, actions.padSounds) {
            androidx.compose.runtime.derivedStateOf { actions.padSounds(lane) }
        }
        PadSheet(
            padSheetUi(project, lane, sounds, alone = lane in alonePads, pro = !simple),
            PadSheetActions(
                // C18T-64, C18-rythme-232: both put a sound on the selected pad, which starts again at the first when Android
                // closed the app behind the open sheet: the sheet's own pad is selected again.
                pickSound = { actions.selectPad(lane); actions.pickPadSound(lane, it) }, origin = { actions.removeSampleOf(lane) },
                more = { actions.selectPad(lane); actions.openLibrary() },
                setVolume = { actions.setPadVolume(lane, it) }, setPan = { actions.setPadPanOf(lane, it) }, toggleMute = { actions.togglePadMute(lane) },
                panDone = { actions.padPanDone(lane) },
                listenAlone = actions.listenPadAlone?.let { f -> { f(lane) } }, holdAlone = actions.holdAlone,
                addLayer = { actions.addPadLayer(lane, it) }, removeLayer = { actions.removePadLayer(lane, it) },
                setLayerFrom = { i, from -> actions.setPadLayerFrom(lane, i, from) }, clearError = actions.dismissSampleError,
            ),
            close = { padSheet = null },
        )
    }
    if (kitSheet) KitSheet(kit, kits, actions.chooseKit, close = { kitSheet = false }, chosenId = remember(project) { chosenKitId(project) })
    // The steps' card brought into view on demand (the next-step card's "Voir la grille").
    val gridRequester = remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
    // V2-024: « Enregistrer › Les pads »: the pads whole on the screen, whatever the page was left scrolled to.
    val padsRequester = remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
    var padsSize by remember { mutableStateOf(androidx.compose.ui.unit.IntSize.Zero) }
    // With the room of the fade above them: the top row stood under it, whole but dimmed.
    val padsFade = with(androidx.compose.ui.platform.LocalDensity.current) { PADS_FADE.toPx() }
    LaunchedEffect(PadsInView.asked) {
        if (!PadsInView.take()) return@LaunchedEffect
        val size = androidx.compose.runtime.snapshotFlow { padsSize }.first { it.height > 0 }
        padsRequester.bringIntoView(androidx.compose.ui.geometry.Rect(0f, -padsFade, size.width.toFloat(), size.height.toFloat()))
    }
    // The page came for its pads: the grid does not take their place (V2-149).
    val forPads = remember { PadsInView.waiting }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val rest = remember(scope) { com.pocketstudio.app.acid.FingerRest(scope, 1_000L) }
    val showGrid: () -> Unit = { scope.launch { gridRequester.bringIntoView() } }
    // Lot F22 (SONS-19): a pad played holds the grid's page (it turned with the playhead under the finger).
    var padPlayed by remember { mutableIntStateOf(0) }
    val playPad: (Int) -> Unit = { lane -> actions.hitPad(lane); padPlayed++ }
    val steps: @Composable (cellMax: androidx.compose.ui.unit.Dp, lying: Boolean) -> Unit = { cellMax, lying ->
        Box(Modifier.bringIntoViewRequester(gridRequester)) {
            StepGrid(project, transport.selectedPad, live, transport.playing, actions, simple, cellMax = cellMax, padPlayed = padPlayed, lying = lying, rest = rest, openOnCells = !forPads)
        }
    }
    // On a tablet the pads stay on the left and the steps of the chosen pad on the right.
    androidx.compose.foundation.layout.BoxWithConstraints(modifier.testTag("rhythm").restWatched(rest)) {
    // Lot 2 (audit 35): a tablet lying down (the A11: 528 dp high) cut the fourth row of pads;
    // there the pads are as high as the screen lets four rows and the kit's line fit.
    // A tablet by the device (not by the dp left at 130 %, where the A11 lying down gets one column).
    val tablet = androidx.compose.ui.platform.LocalContext.current.resources.configuration.smallestScreenWidthDp >= 600
    val landscape = androidx.compose.ui.platform.LocalConfiguration.current.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
    // Lying down: a tablet whatever its columns (one at 130 %), or a screen wide enough for two.
    // SONS-84 (tour 4, phone lying down): beside the rail the page is 720 dp wide, two panes already (TWO_PANES_LYING_FROM)
    // but under TWO_PANES_FROM, so the pads kept their upright height and the third row went under the fold.
    // V2-149: a small phone lying down (640 dp less the rail) is under it too: its own two columns, the grid the wider.
    // Not in a tutorial, whose panel is laid out on the single column.
    val narrowLying = landscape && !tablet && !tutoOn && maxWidth > maxHeight && !com.pocketstudio.ui.twoPanes(maxWidth, maxHeight)
    val smallLying = narrowLying && maxWidth >= SMALL_LYING_FROM
    // The same phone in big text has no width left for two columns: one, whose two rows of cells hold in the page together.
    val lowCells = if (narrowLying && !smallLying) ((maxHeight - LOW_CELLS_ROOM) / 2).coerceIn(24.dp, 110.dp) else null
    val lying = smallLying || landscape && maxWidth > maxHeight && (tablet || com.pocketstudio.ui.twoPanes(maxWidth, maxHeight))
    // At least 48 dp on the glass: at 130 % that is 37 dp of the interface.
    val minPad = 48.dp / com.pocketstudio.ui.LocalUiScale.current
    val fitPad = if (lying) ((maxHeight - LYING_ROOM) / 4).coerceIn(minPad, 150.dp) else null
    // Audit final (09): a tablet held upright in one column (the A11, more so at 130 %) left the
    // second row of steps under the fold: the pads give up height down to 48 dp on the glass, and
    // the cells keep a phone's height.
    val upright = tablet && !landscape && !com.pocketstudio.ui.twoPanes(maxWidth, maxHeight)
    val cellMax = lowCells ?: if (upright) UPRIGHT_CELL else 110.dp
    val uprightPad = if (upright) ((maxHeight - UPRIGHT_ROOM) / 4).coerceIn(minPad, TABLET_COLUMN_PAD_HEIGHT) else null
    // Lot C02-R: since lot C01 the pads' record bar is always there; upright on a tablet its own line
    // pushed the second row of steps under the fold (the pads were already at 48 dp on the glass).
    // There it takes the place of the line that explains pads and cells, beside « Kit ▾ ».
    val recordBesideKit = upright && record != null
    val phoneKitBar: @Composable () -> Unit = if (recordBesideKit) {
        {
            Row(Modifier.wholeInTuto(tutoOn), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KitChip(kit, onClick = { actions.openKits(); kitSheet = true })
                androidx.compose.foundation.layout.Box(Modifier.weight(1f)) { record?.invoke() }
            }
        }
    } else kitBar
    val padsPane: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit = {
        header(showGrid)
        Box(Modifier.onSizeChanged { padsSize = it }.bringIntoViewRequester(padsRequester)) {
            PadGrid(project, transport.selectedPad, live, playPad, onHold = hold, kitBar = kitBar, fitHeight = fitPad)
        }
        record?.invoke()
        GrooveCard(project, transport, actions, simple)
    }
    val stepsPane: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit = {
        steps(cellMax, lying)
        PadSoundCard(project, transport.selectedPad, padSound, actions, simple, settings = sheetOf)
    }
    if (smallLying) SmallLyingPanes(padsPane, stepsPane)
    else com.pocketstudio.ui.AdaptivePanes(
        Modifier,
        spacing = 8.dp,
        // Owner (2026-11-04): scrolled, the pads and cells fade under « Partie : A » (no row cut in half against it).
        fadeTop = true,
        first = padsPane,
        second = stepsPane,
        // The phone keeps its order: the steps right under lower pads, the first row of cells on screen.
        phone = {
            header(showGrid)
            Box(Modifier.onSizeChanged { padsSize = it }.bringIntoViewRequester(padsRequester)) {
                PadGrid(project, transport.selectedPad, live, playPad, compact = true, onHold = hold, kitBar = phoneKitBar, fitHeight = fitPad ?: uprightPad)
            }
            if (!recordBesideKit) record?.invoke()
            steps(cellMax, lowCells != null)
            PadSoundCard(project, transport.selectedPad, padSound, actions, simple, settings = sheetOf)
            GrooveCard(project, transport, actions, simple)
        },
    )
    }
}

/** The page's width from which a small phone lying down gets its two columns (V2-149). */
private val SMALL_LYING_FROM = 480.dp

/** What the page keeps over and between two rows of low cells (its fade at the top, their gap). */
private val LOW_CELLS_ROOM = 20.dp

/** V2-149: [com.pocketstudio.ui.AdaptivePanes]' two columns on a page too narrow for it, the steps the wider (its cells stay touchable). */
@Composable
private fun SmallLyingPanes(
    pads: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
    steps: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    Row(Modifier.fillMaxSize().padding(horizontal = 6.dp)) {
        listOf(0.42f to pads, 0.58f to steps).forEach { (share, content) ->
            val state = rememberScrollState()
            Column(
                Modifier.weight(share).fillMaxHeight().fadingTopEdge(state).verticalScroll(state).padding(6.dp, 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp), content = content,
            )
        }
    }
}

/** The page's fade at its top once scrolled (fadingTopEdge's height): the pads shown on demand stand clear of it. */
private val PADS_FADE = 28.dp

/** V2-024: « Enregistrer › Les pads » asks the page to show its pads whole; done once, as the page comes (or at once, already there). */
internal object PadsInView {
    var asked by androidx.compose.runtime.mutableIntStateOf(0)
        private set
    private var done = 0

    /** Whether the pads are still to show. */
    val waiting get() = asked != done

    fun ask() {
        asked++
    }

    /** Whether the pads are still to show, answered once. */
    fun take(): Boolean = waiting.also { done = asked }
}

/**
 * The pad the tutorial's step still has something to do on: its dotted cells not touched yet, else the first pad with
 * a hit it asks to take away (tour 9, F054). Null when none.
 */
private fun askedPad(project: Project): Int? {
    val steps = project.drums.steps
    com.pocketstudio.app.tuto.TutoHints.cells?.let { (l, cells) ->
        val hits = project.drums.lanes.getOrNull(l)?.hits ?: return@let
        if (cells.any { it < steps && it !in hits }) return l
    }
    return com.pocketstudio.app.tuto.TutoHints.erase?.entries?.sortedBy { it.key }
        ?.firstOrNull { (l, s) -> project.drums.lanes.getOrNull(l)?.hits?.let { h -> s.any { it in h } } == true }?.key
}

/**
 * What a reveal of the cells keeps in sight above them: the bar pages, the tuto's line. FIX-T144 (CI 1013, Arabic at
 * 200 %): not the right-to-left « 1 → » line, which then was the nearest one, kept alone with the first row; the tuto's
 * line went out of sight and that row stayed under the panel. Cut, it is not drawn ([wholeInTuto]).
 */
private val STEP_CELLS_HEAD = listOf("step_pages", com.pocketstudio.app.tuto.TUTO_GRID_LINE_SPOT)

/**
 * T14-TUTO-4, defect 5 (sweep, techno ch. 3: « Décalage ⇠ ⇢ », « Remplir 1/2 1/4 » half under the tutorial's card, the
 * grid's « ? » half under « Partie : A »): while the tutorial is on, a row of the grid the page's edge cuts is not drawn
 * (nor said, nor touched) until it shows whole, as the page's fading top does over the pads. [on] false: nothing.
 */
@Composable
private fun Modifier.wholeInTuto(on: Boolean): Modifier {
    if (!on) return this
    var cut by remember { mutableStateOf(false) }
    return this
        .onGloballyPositioned { c ->
            val r = c.boundsInWindow()
            cut = c.size.height > 0 && c.size.width > 0 && (r.height < c.size.height - 1f || r.width < c.size.width - 1f)
        }
        .then(
            if (!cut) Modifier
            else Modifier.alpha(0f).clearAndSetSemantics {}.pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Initial).changes.forEach { it.consume() }
                }
            },
        )
}

/** Lying down, what the pads' column holds besides four rows: its padding, the kit's line, the gaps. */
private val LYING_ROOM = 24.dp + 24.dp + 48.dp + 8.dp

/** Upright on a tablet, under the pads: the kit's line, the steps' card with its title and two rows of cells. */
private val UPRIGHT_ROOM = 316.dp


/** A step cell's height at most on an upright tablet. */
private val UPRIGHT_CELL = 50.dp

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PadGrid(
    project: Project, selected: Int, live: () -> LiveUi, onHit: (Int) -> Unit, compact: Boolean = false, onHold: (Int) -> Unit = {}, kitBar: @Composable () -> Unit = {},
    /** Each pad's height, to fit the screen's height (a tablet lying down); null: from its width. */
    fitHeight: androidx.compose.ui.unit.Dp? = null,
) {
    val haptics = LocalHapticFeedback.current
    // A tablet held upright gets the one column too (600 dp wide): taller pads, not a phone's flat ones.
    val padHeight = if (androidx.compose.ui.platform.LocalConfiguration.current.smallestScreenWidthDp >= 600) TABLET_COLUMN_PAD_HEIGHT else PHONE_PAD_HEIGHT
    val ratio = !compact && fitHeight == null
    // A phone: rows a little closer, so the first row of cells stays on screen under the pads.
    androidx.compose.foundation.layout.BoxWithConstraints {
    // Tour 11, MISC-19 + A4-L8: the sixteen names at one size (« Claquement de mains » was at 8 pt beside 14 pt names).
    val names = (0 until 16).map { padName(project, it) }
    val shared = sharedPadNames(names, maxWidth, ratio, fitHeight ?: if (compact) padHeight else null)
    Column(verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp)) {
        for (row in 0 until 4) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (col in 0 until 4) {
                    val lane = row * 4 + col
                    val color = DrumKitInfo.colors[lane]
                    val hasHits = project.drums.lanes[lane].isHeard(project.drums.steps)
                    val strip = project.mixer.channels.getOrNull(com.pocketstudio.model.Mixer.padChannel(lane))
                    val hasFx = strip?.showsFx() == true
                    DrumPad(
                        name = shared?.texts?.get(lane) ?: names[lane], said = names[lane], nameSize = shared?.size ?: androidx.compose.ui.unit.TextUnit.Unspecified, color = color, selected = lane == selected, lit = { lane in live().litPads }, hasHits = hasHits, hasFx = hasFx,
                        muted = strip?.mute == true, pan = project.drums.lanes[lane].pan,
                        onHit = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onHit(lane)
                            // Tour 9, F039: « Écoute le kick seul » is heard by playing the kick pad.
                            com.pocketstudio.app.tuto.TutoPadEar.heard?.invoke(lane)
                        },
                        onHold = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onHold(lane)
                        },
                        // On a phone, lower pads leave the first row of steps on screen.
                        modifier = Modifier.weight(1f).then(
                            when {
                                fitHeight != null -> Modifier.height(fitHeight)
                                compact -> Modifier.height(padHeight)
                                else -> Modifier
                            },
                        ).testTag("pad_$lane"),
                        ratio = ratio,
                    )
                }
            }
        }
        // « Kit ▾ » and the one line that says what pads and cells do (on a 360 dp phone the cells
        // must start on screen).
        kitBar()
    }
    }
}

/** The pads' names as drawn: one [size] for all, each name's text (a word too long for a pad broken with a hyphen). */
private class SharedPadNames(val size: androidx.compose.ui.unit.TextUnit, val texts: List<String>)

/** The gap between two pads of a row. */
private val PAD_GAP = 6.dp

/**
 * The one size the sixteen names fit at whole on a grid [gridWidth] wide (two lines at most, no word cut), as large as the
 * names allow, never under [PAD_NAME_SHARED_FLOOR] of the usual size; a word wider than a pad at that size is broken
 * with a hyphen (« Claque-ment de mains », « Trommel-rand ») rather than drag every name down. Null: no width known.
 */
@Composable
private fun sharedPadNames(names: List<String>, gridWidth: androidx.compose.ui.unit.Dp, ratio: Boolean, padHeight: androidx.compose.ui.unit.Dp?): SharedPadNames? {
    val measurer = androidx.compose.ui.text.rememberTextMeasurer(cacheSize = 0)
    val base = padNameStyle(ratio)
    val density = androidx.compose.ui.platform.LocalDensity.current
    if (gridWidth == androidx.compose.ui.unit.Dp.Infinity || !base.fontSize.isSp) return null
    val padWidth = (gridWidth - PAD_GAP * 3) / 4
    val room = with(density) { (padWidth - padNameSide(ratio) * 2).roundToPx() }
    // The name's height: the pad's (from its width when not set, as [aspectRatioAtMost]), less the name's margins.
    val height = padHeight ?: (padWidth / 1.2f).coerceAtMost(150.dp)
    val tall = with(density) { (height - 4.dp - (if (ratio) 0.dp else 4.dp)).roundToPx() }
    if (room <= 0 || tall <= 0) return null
    return remember(names, room, tall, base, density.fontScale) {
        val max = base.fontSize.value
        // Past 130 % the floor stays the one of 130 % (as [com.pocketstudio.ui.WholeWordsText]'s).
        val floor = max * PAD_NAME_SHARED_FLOOR / (density.fontScale / 1.3f).coerceAtLeast(1f)
        fun fits(text: String, size: Float, lines: Int): Boolean {
            val style = if (lines > 2) padNameThreeLines(base, size.sp) else base.copy(fontSize = size.sp)
            val layout = measurer.measure(text, style, maxLines = lines, constraints = androidx.compose.ui.unit.Constraints(maxWidth = room, maxHeight = tall))
            return !layout.hasVisualOverflow && !com.pocketstudio.ui.splitsAWord(layout, text)
        }
        fun largest(text: String): Float? {
            var size = max
            while (size >= floor) { if (fits(text, size, 2)) return size; size -= 0.5f }
            return null
        }
        var size = names.mapNotNull { largest(it) }.minOrNull() ?: floor
        while (true) {
            fun wide(word: String) = measurer.measure(word, base.copy(fontSize = size.sp)).size.width > room
            val texts = names.map { name ->
                if (fits(name, size, 2)) name
                else name.split(' ').joinToString(" ") { word -> if (wide(word)) hyphenated(word) { wide(it) } else word }
            }
            // A hyphenated name on three lines lowers the one size until it fits in its pad (never under the floor).
            if (size - 0.5f < floor || texts.all { it in names || fits(it, size, 3) }) return@remember SharedPadNames(size.sp, texts)
            size -= 0.5f
        }
        @Suppress("UNREACHABLE_CODE") null
    }
}

/** [word] broken after its longest head that fits with its hyphen, leaving four letters at least to the next line. */
internal fun hyphenated(word: String, tooWide: (String) -> Boolean): String {
    for (cut in word.length - 4 downTo 3) {
        if (!tooWide(word.substring(0, cut) + "-")) return word.substring(0, cut) + "-\n" + word.substring(cut)
    }
    return word
}

/** A hyphenated name's style: three lines set close, to stay inside the pad. */
private fun padNameThreeLines(base: androidx.compose.ui.text.TextStyle, size: androidx.compose.ui.unit.TextUnit) =
    base.copy(fontSize = size, lineHeight = (size.value * 1.05f).sp)

/** A pad's name style (lower pads, a phone: two lines set closer). */
@Composable
private fun padNameStyle(ratio: Boolean) =
    if (ratio) MaterialTheme.typography.labelLarge else MaterialTheme.typography.labelLarge.copy(lineHeight = 16.sp)

/** The room on each side of a pad's name. */
private fun padNameSide(ratio: Boolean) = if (ratio) 4.dp else 8.dp

/** The smallest a pad's shared name size goes, against the usual (beyond: a long word breaks with a hyphen). */
private const val PAD_NAME_SHARED_FLOOR = 0.7f

/** A row of « Tous les pads »: its cells are touched on their whole height. */
private val ALL_PADS_ROW = 28.dp

/** The room a pad's name leaves above it for its « FX » and pan badges. */
private val BADGE_TOP = 3.dp

/** A phone pad's height (wide pads, a little lower than on a tablet). */
private val PHONE_PAD_HEIGHT = 56.dp

/** A pad on an upright 8.7" tablet (one column, 600 dp wide): the first cells still show under them. */
private val TABLET_COLUMN_PAD_HEIGHT = 80.dp

/** The pad's name: the sound placed on it (a sample, a library sound), else its studio voice's (the 808), else the kit voice's name. */
internal fun padName(project: Project, lane: Int): String =
    project.drums.lanes.getOrNull(lane)?.sample?.name?.takeIf { it.isNotBlank() }?.let { com.pocketstudio.model.DefaultNames.shownOnPad(it) }
        ?: padOriginName(project, lane)

/** The kit's own sound of pad [lane], whatever sound was put on it since. */
internal fun padOriginName(project: Project, lane: Int): String =
    project.padVoices[lane]?.let { padVoiceName(it.kind) }?.takeIf { it.isNotEmpty() } ?: DrumKitInfo.names[lane]

/** A studio voice's name on its pad ([com.pocketstudio.model.PadVoice.NAMES], translated). */
internal fun padVoiceName(kind: Int): String = when (kind) {
    com.pocketstudio.model.PadVoice.BASS_808 -> "808"
    com.pocketstudio.model.PadVoice.KICK_STUDIO -> tr("Kick studio")
    com.pocketstudio.model.PadVoice.KICK_HARD -> tr("Kick dur")
    com.pocketstudio.model.PadVoice.RUMBLE -> tr("Rumble")
    else -> ""
}

/**
 * One pad, as on a drum machine: its colour in relief, lit when it sounds (fading out), a
 * coloured edge when chosen; the one light of every pad (n° 25, [padLight]): the inner light while
 * it sounds, the finger's 200 ms ripple. Nothing moves on a pad that does not sound.
 */
@Composable
private fun DrumPad(name: String, color: Color, said: String = name, nameSize: androidx.compose.ui.unit.TextUnit = androidx.compose.ui.unit.TextUnit.Unspecified, selected: Boolean, lit: () -> Boolean, hasHits: Boolean, hasFx: Boolean, onHit: () -> Unit, modifier: Modifier, ratio: Boolean = true, muted: Boolean = false, onHold: () -> Unit = {}, pan: Float = 0f) {
    val shape = RoundedCornerShape(14.dp)
    val interaction = remember { MutableInteractionSource() }
    // C2-D5 Sons: the pad's light lives in its own scope ([OwnScope]); the fade it makes is shared here, read only where
    // drawn (its name, its strip), so a pad lighting composes that small scope, not the pad with its name.
    val glow = remember { arrayOfNulls<androidx.compose.runtime.State<Float>>(1) }
    val glowValue = { glow[0]?.value ?: 0f }
    val surface = Neon.Surface
    val rest = if (selected) 0.42f else 0.24f
    val topRest = lerp(surface, color, rest + 0.1f)
    val bottomRest = lerp(Neon.Background, color, rest)
    val bottomLit = lerp(color, Color.Black, 0.18f)
    val nameRest = Neon.TextPrimary
    Box(
        modifier
            .then(if (ratio) Modifier.aspectRatioAtMost(1.2f, 150.dp) else Modifier)
            // Lot G, G1: the coloured halo painted (a few soft rings), not a blurred shadow the GPU renders again
            // at every frame a pad lights (BenStudio Test v24: 69 % slow frames on Sons while playing).
            .padHalo(if (selected) 8.dp else 3.dp, 14.dp, color)
            .clip(shape)
            .border(
                if (selected) 2.dp else 1.dp,
                if (selected) Brush.verticalGradient(listOf(lerp(color, Color.White, 0.3f), color))
                else Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.14f), color.copy(alpha = 0.25f))),
                shape,
            )
            .combinedClickable(interactionSource = interaction, indication = null, onLongClickLabel = tr("Changer le son"), onLongClick = onHold, onClick = onHit)
            // C18T-65, C18-rythme-258: the pad chosen and the pad cut are said, not only drawn.
            .semantics {
                this.selected = selected
                if (muted) stateDescription = tr("coupé")
            },
        contentAlignment = Alignment.Center,
    ) {
        // The pad's fill and light, in a scope of their own: composed again only when the pad lights, goes out or is
        // pressed. Lights at once, fades in a quarter second; the fade is read only where drawn and handed to the pad
        // through [glow] (its name, its strip), so it draws again at each frame without composing (tour 5 « jank »).
        OwnScope {
            val pressed by interaction.collectIsPressedAsState()
            // Composed again only when this pad lights or goes out, not at each reading of the engine.
            val on by com.pocketstudio.ui.rememberChangesOf(read = lit)
            val glowState = com.pocketstudio.ui.rememberMovingFade(if (on || pressed) 1f else 0f, 0, 260) // report 0.22.1: ~30 steps a second
            glow[0] = glowState
            val light = com.pocketstudio.ui.rememberPadLight()
            Box(
                Modifier.matchParentSize()
                    .drawBehind {
                        val g = glowState.value
                        drawRect(Brush.verticalGradient(listOf(lerp(topRest, color, g), lerp(bottomRest, bottomLit, g))))
                    }
                    .padLight(light, color, playing = on, corner = 14.dp),
            )
        }
        // A pad cut (its sheet): its name, marks and strip dimmed (not its fill nor its light), its hits stay.
        Box(Modifier.matchParentSize().then(if (muted) Modifier.alpha(0.4f) else Modifier), contentAlignment = Alignment.Center) {
        val panned = kotlin.math.abs(pan) > 0.05f
        // Testers (lot « tuto 4 »): « FX », « D 30 » covered the names (« Charley ouvert », « Tom médium »):
        // with badges, the name starts under them.
        val badged = hasFx || panned
        // A phone's pads are narrow (75 dp at a big interface size): « Cymbale » shrinks a little
        // rather than break mid-word.
        // Tour 9, F047: the badges grow with the text size (200 %: 22 dp high): the name sits under their real height,
        // centred in the room left (a fixed room let « Kick » start under « G 100 »).
        val badgeStyle = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, lineHeight = 11.sp)
        val nameTop = if (badged || muted) BADGE_TOP + with(androidx.compose.ui.platform.LocalDensity.current) { badgeStyle.lineHeight.toDp() } else 0.dp
        Box(Modifier.matchParentSize().padding(top = nameTop), contentAlignment = Alignment.Center) {
            com.pocketstudio.ui.WholeWordsText(
                name,
                textAlign = TextAlign.Center,
                // Lower pads (a phone): two lines set closer, clear of the LED and of the colour strip.
                style = padNameStyle(ratio).let { st ->
                    if (!nameSize.isSp) st
                    // Three lines (a hyphenated word) set closer, to stay inside the pad.
                    else if (name != said) padNameThreeLines(st, nameSize)
                    else st.copy(fontSize = nameSize, lineHeight = if (st.lineHeight.isSp) (st.lineHeight.value * nameSize.value / st.fontSize.value).sp else st.lineHeight)
                },
                color = { lerp(nameRest, Color(0xFF1E2023), glowValue()) },
                // A long word broken with a hyphen (« Claque-ment de mains ») may take a third line.
                maxLines = if (name != said) 3 else 2,
                // Round 2 integration: the Mode simple's everyday names (« Claquement de mains », « Grondement grave ») have
                // a 10-letter word: at 130 % it broke as « Claqueme nt » at the usual floor; a pad's name may shrink a little more.
                minScale = PAD_NAME_MIN_SCALE,
                modifier = Modifier.padding(horizontal = padNameSide(ratio), vertical = 2.dp).padding(bottom = if (ratio) 0.dp else 4.dp)
                    // Read as written in full (TalkBack), not as its hyphenated halves.
                    .then(if (name != said) Modifier.semantics { contentDescription = said } else Modifier),
            )
        }
        // A small LED when the pad has hits in the loop (a pad cut: its barred speaker there, below).
        if (hasHits && !muted) {
            Box(
                Modifier.align(Alignment.TopEnd).padding(7.dp).size(7.dp)
                    .padHalo(4.dp, 3.5.dp, color)
                    .clip(CircleShape).background(lerp(color, Color.White, 0.2f)),
            )
        }
        // Effects of its own, and a pan off the centre (« G 100 »): small badges in the corner, so
        // a pad sent to one side is seen without opening it.
        if (badged) {
            val small = badgeStyle
            Row(Modifier.align(Alignment.TopStart).padding(start = 5.dp, top = BADGE_TOP), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                // Tour 6 lot 1 (R21): the badges say what they are, in the words of the pad's sheet (« Effets du pad »,
                // « Gauche 30 »): read by TalkBack, and by the « ? » labels.
                if (hasFx) Text(
                    "FX", style = small, color = Neon.OnAccent,
                    modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(Neon.Cyan).padding(horizontal = 3.dp)
                        .semantics { contentDescription = tr("  Effets du pad").trim() },
                )
                if (panned) Text(
                    panLabel(pan), style = small, color = Neon.TextPrimary, maxLines = 1, softWrap = false,
                    modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(Color.Black.copy(alpha = 0.45f)).padding(horizontal = 4.dp).testTag("pad_pan_badge")
                        .semantics { contentDescription = panSaid(pan) },
                )
            }
        }
        // The pad's colour as a strip along its bottom edge.
        Box(Modifier.align(Alignment.BottomCenter).padding(bottom = if (ratio) 6.dp else 4.dp).fillMaxWidth(0.4f).height(3.dp).clip(RoundedCornerShape(2.dp))
            .drawBehind { drawRect(color.copy(alpha = 0.6f + 0.4f * glowValue())) })
        }
        // C18T-36, V1-214: a pad cut says so, not only by its paler name: a barred speaker in the LED's corner, undimmed.
        if (muted) {
            com.pocketstudio.app.ui.MutedBadge(Modifier.align(Alignment.TopEnd).padding(top = BADGE_TOP, end = 5.dp).size(12.dp).testTag("pad_cut_badge"))
        }
    }
}

/**
 * Lot G, G1: the soft coloured light a pad (or its LED) casts around it, painted as [HALO_RINGS] rounded rings that
 * grow by [elevation] and fade out, a little lower than the pad (the light falls down, as its shadow did). Drawn
 * once and kept in the pad's drawing: nothing blurred, nothing the GPU renders again when the pad lights.
 */
private fun Modifier.padHalo(elevation: androidx.compose.ui.unit.Dp, corner: androidx.compose.ui.unit.Dp, color: Color): Modifier =
    drawBehind {
        val e = elevation.toPx()
        val r = corner.toPx()
        val drop = e * 0.25f
        for (i in 1..HALO_RINGS) {
            val grow = e * i / HALO_RINGS
            drawRoundRect(
                color.copy(alpha = HALO_ALPHA * (HALO_RINGS + 1 - i) / HALO_RINGS),
                topLeft = androidx.compose.ui.geometry.Offset(-grow, -grow + drop),
                size = androidx.compose.ui.geometry.Size(size.width + 2 * grow, size.height + 2 * grow),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(r + grow),
            )
        }
    }

private const val HALO_RINGS = 4
private const val HALO_ALPHA = 0.06f

/**
 * [content] in a scope of its own: a state it reads composes it again, not the composable around it (C2-D5 Sons:
 * a pad lighting composes its fill and light, not its name).
 */
@Composable
private fun OwnScope(content: @Composable () -> Unit) = content()

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun StepGrid(
    project: Project, lane: Int, live: () -> LiveUi, playing: Boolean, actions: RhythmActions, simple: Boolean = false,
    /** A cell's height at most. */
    cellMax: androidx.compose.ui.unit.Dp = 110.dp,
    /** How many times a pad was played: each one holds the page shown (« Suivre » off). */
    padPlayed: Int = 0,
    /** A phone lying down: the grid's pane is short (SONS-84). */
    lying: Boolean = false,
    /** What the page brings in sight once the finger rests (V2-112). */
    rest: com.pocketstudio.app.acid.FingerRest,
    /** Lying down, the page opens on the cells (V2-149). */
    openOnCells: Boolean = true,
    /** The interface reads right to left (Arabic): the grid, kept left to right, says where it starts (tour 9, F051). */
    rtl: Boolean = androidx.compose.ui.platform.LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl,
) = com.pocketstudio.ui.LeftToRight {
    val haptics = LocalHapticFeedback.current
    val hits = project.drums.lanes[lane].hits
    // Phase 37: the pad's own loop (a polyrhythm); the cells past it are kept but not played.
    val padLoop = project.drums.lanes[lane].loopSteps(project.drums.steps)
    val ownLoop = padLoop != project.drums.steps
    // The step under the playhead (on the pad's own loop): read by the cells alone, each one composed again only
    // when the playhead comes onto it or leaves it (tour 5 « jank »).
    val liveNow by rememberUpdatedState(live)
    val playingNow by rememberUpdatedState(playing)
    val padLoopNow by rememberUpdatedState(padLoop)
    val ownLoopNow by rememberUpdatedState(ownLoop)
    // Read from the engine once per step, not once per cell.
    val drumsStep = remember { androidx.compose.runtime.derivedStateOf { if (playingNow) drumsHeardStep(liveNow()) else -1 } }
    val padPlayStep: () -> Int = remember {
        {
            val l = liveNow()
            if (!ownLoopNow) l.currentStep else drumsStep.value.let { if (it >= 0) it % padLoopNow else -1 }
        }
    }
    val color = DrumKitInfo.colors[lane]
    // One page per bar of the time signature (12 steps in 3/4, 16 in 4/4…).
    val per = project.stepsPerBar
    val bars = (project.drums.steps / per).coerceAtLeast(1)
    var chosenBar by rememberSaveable { mutableIntStateOf(0) }
    var follow by rememberSaveable { mutableStateOf(true) }
    // Testers (lot « tuto 5 »): while the tutorial asks for cells, the page does not follow the music by itself
    // (it went 1, 2, 1, 2 under the finger); « Suivre » turns it back on.
    val tutoActive = com.pocketstudio.app.tuto.TutoHints.active
    LaunchedEffect(tutoActive) { if (tutoActive) follow = false }
    // 0 hits, 1 rolls, 2 pan, 3 pitch.
    val folds = com.pocketstudio.ui.LocalFoldStore.current
    var tool by rememberSaveable { mutableIntStateOf(0) }
    var picked by rememberSaveable { mutableIntStateOf(-1) }
    // The bar shown when it was picked: its sliders leave with that bar (C18T-63).
    var pickedBar by rememberSaveable { mutableIntStateOf(-1) }
    // The pad it was picked on: another pad's hit on that step was never touched (V2-113).
    var pickedPad by rememberSaveable { mutableIntStateOf(-1) }
    // How many times a hit was picked: the same one touched again shows its slider too.
    var picks by remember { mutableIntStateOf(0) }
    // A hit held: its force and roll menu, on the part, the pad and the bar it was opened on, never on others (C18T-63).
    var rollStep by rememberSaveable { mutableIntStateOf(-1) }
    var rollScene by rememberSaveable { mutableIntStateOf(-1) }
    var rollPad by rememberSaveable { mutableIntStateOf(-1) }
    var rollBar by rememberSaveable { mutableIntStateOf(-1) }
    // Testers (lot « tuto 4 »): a step ticked closes a hit's menu (its first touch on « Étape suivante » only closed it).
    val tutoTicked = com.pocketstudio.app.tuto.TutoHints.ticked
    // T14 (N4, N25): the long press that puts a hit also ticks the tutorial's step a moment later; that one tick must not
    // close the force sheet it just opened (the next touch fell on « ? »). One tick only, within a short window.
    var keepSheetUntil by remember { mutableLongStateOf(0L) }
    LaunchedEffect(tutoTicked) {
        if (keepSheetUntil > 0L && android.os.SystemClock.uptimeMillis() <= keepSheetUntil) keepSheetUntil = 0L
        else { keepSheetUntil = 0L; rollStep = -1 }
    }
    // C18T-64, C18-rythme-363: the 808 plays the note of each hit too (the kits' own bass lines are written so).
    val ownSound = project.drums.lanes[lane].sample != null || project.padVoices[lane]?.kind == com.pocketstudio.model.PadVoice.BASS_808
    var allPads by rememberSaveable { mutableStateOf(false) }
    // « Tuto de A à Z »: its dotted cells on this pad still to touch. Testers (lot « tuto 3 »): the bar holding
    // them is the one shown (the second bar was out of sight), and the page does not turn with the music meanwhile.
    val tutoLoud = com.pocketstudio.app.tuto.tutoLoudHits(project)[lane].orEmpty()
    val tutoLeft = com.pocketstudio.app.tuto.TutoHints.cells?.takeIf { it.first == lane }?.second
        ?.filter { it < project.drums.steps && it !in hits }?.sorted().orEmpty()
            // ... or the hits it asks to take away (crossed out), on their bar too.
            .ifEmpty { com.pocketstudio.app.tuto.TutoHints.erase?.get(lane)?.filter { it in hits }?.sorted().orEmpty() }
            // ... or those it wants softer (T18-14, V1-023): the ghosts of bar 2 were left out of sight.
            .ifEmpty { tutoLoud.sorted() }
    // C18-rythme-313: a gesture of the user's puts « Montre-moi » away while the tutorial's panel still says it shown: from
    // then on the page is theirs (it turned under the finger, to the first cell left, and cut the stroke).
    var demoPutAway by remember { mutableStateOf(false) }
    LaunchedEffect(com.pocketstudio.app.tuto.TutoHints.step, com.pocketstudio.app.tuto.TutoHints.demo) { demoPutAway = false }
    val tutoDemo = com.pocketstudio.app.tuto.TutoHints.demo && !demoPutAway
    // Testers (lot « tuto 5 »): the page never turns by itself after a touch (it turned under the finger, a
    // banner over the cells): the tutorial's line over the grid says where the cells left are, a touch goes
    // there. It is placed once when a step begins (the user's « Étape suivante »), and follows « Montre-moi ».
    val tutoStep = com.pocketstudio.app.tuto.TutoHints.step
    var tutoPlacedFor by rememberSaveable { mutableStateOf<String?>(null) }
    // Tour 8, lot T0b (seat e, ch.12): a step asking for cells or crosses on this pad begins on « Coups » (the fill's
    // « Roulements » stayed on, and a touch on a cross rolled the hit ×2 instead of taking it away).
    LaunchedEffect(tutoStep, tutoLeft.isNotEmpty()) { if (tutoLeft.isNotEmpty()) tool = 0 }
    // Tour 9, F056: a touch on a full cell takes it away on the first touch. « Force » (Pro) never stays on out of sight:
    // not in the Mode simple (no tool chips there), nor into a new tutorial step (a touch to erase set the hit to 55 %).
    LaunchedEffect(simple) { if (simple) tool = 0 }
    LaunchedEffect(tutoStep) { if (tutoActive) tool = 0 }
    fun putDemoAway() {
        if (!com.pocketstudio.app.tuto.TutoHints.demo) return
        demoPutAway = true
        tutoPlacedFor = com.pocketstudio.app.tuto.TutoHints.step
    }
    LaunchedEffect(tutoStep, tutoLeft.isNotEmpty(), tutoDemo) {
        if (tutoLeft.isEmpty()) return@LaunchedEffect
        if (!tutoDemo && tutoPlacedFor == tutoStep) return@LaunchedEffect
        tutoPlacedFor = tutoStep
        // Tour 6 lot 1 (T11): the bar of the step's first dotted cell, even when the bar left by the step before has some
        // of them (the clap opened on « Takt 2/2 », its instruction speaking of bar 1).
        chosenBar = tutoLeft.first() / per
    }
    // « Je le fais » (a touch of the user's): the page it names.
    val tutoPage = com.pocketstudio.app.tuto.TutoHints.page
    LaunchedEffect(tutoPage) {
        tutoPage?.takeIf { it.first == lane }?.let {
            chosenBar = it.second.coerceIn(0, bars - 1)
            follow = false
            // Once: the grid shown again later stays where the user left it.
            com.pocketstudio.app.tuto.TutoHints.page = null
        }
    }
    LaunchedEffect(tutoLeft) { if (tutoDemo && tutoLeft.isNotEmpty() && tutoLeft.none { it / per == chosenBar }) chosenBar = tutoLeft.first() / per }
    // Playing and following: the page turns with the playhead (the grid composed again when the page turns, not at each step).
    val perNow by rememberUpdatedState(per)
    val tutoFreeNow by rememberUpdatedState(tutoLeft.isEmpty())
    val followedBar by com.pocketstudio.ui.rememberChangesOf {
        val currentStep = liveNow().currentStep
        if (playingNow && follow && currentStep >= 0 && tutoFreeNow) currentStep / perNow else -1
    }
    // The bar under a finger resting on the cells, -1 without one: the music never turns the page under it (C18T-36). A bar chosen
    // by hand meanwhile (« Suivre » goes off) still shows.
    var heldBar by remember { mutableIntStateOf(-1) }
    val bar = (if (follow && heldBar >= 0) heldBar else if (followedBar >= 0) followedBar else chosenBar).coerceIn(0, bars - 1)
    val barNow by rememberUpdatedState(bar)
    // A touch on the cells keeps the bar it was made on in sight (« Suivre » off), whatever the tool (C18T-63).
    fun holdBar() {
        putDemoAway()
        // … or held under the finger after the music stopped.
        if (followedBar >= 0 || barNow != chosenBar) {
            chosenBar = barNow
            follow = false
        }
    }
    val pageHeld = Modifier.pointerInput(Unit) {
        awaitEachGesture {
            // Seen before the cells, let go after them: a cell's tap or long press still finds its own bar.
            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            heldBar = barNow
            // S-36-1: the song may change part under the finger: the hit goes to the part where the touch began.
            HeldCells.press()
            try {
                do { val event = awaitPointerEvent(PointerEventPass.Final) } while (event.changes.any { it.pressed })
            } finally {
                heldBar = -1
                HeldCells.letGo()
            }
        }
    }
    LaunchedEffect(bar) { if (pickedBar != bar) picked = -1 }
    // The sheet closes for good when what it was opened on is left: it never opens again by itself.
    val sheetHere = rollStep >= 0 && rollScene == project.scene && rollPad == lane && rollBar == bar && !allPads
    LaunchedEffect(sheetHere) { if (!sheetHere) rollStep = -1 }
    // … or when its hit never came (a long press on an empty cell puts it) or went away.
    val sheetHit = if (sheetHere) hits[rollStep] else null
    LaunchedEffect(rollStep, sheetHit == null) {
        if (rollStep >= 0 && sheetHit == null) {
            kotlinx.coroutines.delay(500)
            rollStep = -1
        }
    }
    // Lot F22 (SONS-19): a pad played while the page follows the playhead keeps the bar it shows, as a cell touched does.
    // Only a new hit counts: a StepGrid rebuilt (rotation, panes) starts from the count it is given.
    var padHandled by remember { mutableIntStateOf(padPlayed) }
    LaunchedEffect(padPlayed) {
        if (padPlayed > padHandled && followedBar >= 0) {
            chosenBar = bar
            follow = false
        }
        padHandled = padPlayed
    }
    // Lot TUTO-4, TUTOA-13 (tour 9, t9-21, t9-25: « le sélecteur de mesure caché sous l'en-tête »): the tuto scrolls its cells
    // into view, then its « 2 mesures » makes the bar pages appear over them, under « Partie : A »; a page turned by the tuto
    // left them there too. The cells come into view again with the bar choice over them, once it is there.
    val spots = com.pocketstudio.app.learn.LocalSpots.current
    // Only while this pad has cells left, keyed on the page chosen (not the one followed in play): a song played or a pad
    // other than the tuto's never pulls the page back to the grid.
    val reveal = tutoActive && bars > 1 && tutoLeft.isNotEmpty()
    LaunchedEffect(reveal, chosenBar) {
        if (reveal && spots != null) {
            androidx.compose.runtime.withFrameNanos { }
            com.pocketstudio.app.learn.revealTargets(spots, listOf("step_cells"))
        }
    }
    val chipColors = pillColors()
    // C18T-36, V1-253: « Tous les pads » touched, its card goes to the top of the screen, so most of the 16 rows show. Not under
    // the tutorial's panel, which places the screen itself.
    val cardTop = remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
    var toTop by remember { mutableStateOf(false) }
    val window = androidx.compose.ui.platform.LocalWindowInfo.current.containerSize
    LaunchedEffect(toTop) {
        if (toTop) {
            androidx.compose.runtime.withFrameNanos {}
            // Taller than what shows: its top is what comes into view.
            cardTop.bringIntoView(androidx.compose.ui.geometry.Rect(0f, 0f, window.width.toFloat(), window.height.toFloat()))
            toTop = false
        }
    }
    NeonCard(Modifier.bringIntoViewRequester(cardTop)) {
        // The sound on the pad now (« Kick de ma voix ») and the section being edited (the top bar
        // only has room for its letter on a narrow phone); a long name wraps.
        val section = if (project.allScenes.size > 1) " · " + com.pocketstudio.model.Scene.shownLabel(project.sceneLabel(project.scene)).ifBlank { com.pocketstudio.model.Scene.NAMES.getOrElse(project.scene) { "?" } } else ""
        // SONS-84 (tour 4, phone lying down): under the tutorial's panel the pane kept « Pas : Kick » and the tutorial's line
        // over the cells, and their second row needed a scroll. There the tutorial's line, right over the cells, already
        // names the pad (F048): the head steps aside while it shows.
        if (!(lying && tutoActive && !allPads)) HeadBesideChip(
            head = { Box(Modifier.wholeInTuto(tutoActive)) {
                SectionLabel(
                    (if (allPads) tr("Pas : tous les pads") else tr("Pas : %s", padName(project, lane))) + section,
                    // Round 3, n° 34 (seat D d): in the Mode simple the « ? » spoke of rolls, place and pitch it has not.
                    color = if (allPads) Neon.Cyan else color, help = Glossary.stepFor(simple), foldKey = "Pas",
                )
            } },
            chip = {
                FilterChip(selected = allPads, onClick = {
                    allPads = !allPads
                    toTop = allPads && !tutoActive
                    // V2-018: the grid asked for shows, though the card was folded.
                    folds.setFolded("Pas", false)
                }, label = { Text(tr("Tous les pads"), maxLines = 1, softWrap = false) }, colors = chipColors,
                    modifier = Modifier.testTag("all_pads"))
            },
        )
        // The loop's length and its bar pages come under the cells: on a phone the first row of
        // cells stays on screen under the pads (the length is changed far less often than hits).
        val lengths: @Composable () -> Unit = {
            FlowRow(itemVerticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(tr("Longueur"), style = MaterialTheme.typography.bodyMedium)
                // C18T-65, C18-rythme-263: a longer loop (a MIDI file, one taken in the Live) has its own chip, lit; touched, it changes nothing.
                ((1..4).filter { it * per <= 64 } + bars).distinct().forEach { b ->
                    FilterChip(selected = bars == b, onClick = { if (b * per != project.drums.steps) actions.setBars(b) }, label = { Text(if (b == 1) tr("1 mesure") else "$b") },
                        colors = chipColors, modifier = Modifier.testTag("drum_bars_$b"))
                }
            }
            if (!allPads && (!simple || ownLoop)) PadLoopRow(padLoop, project.drums.steps, ownLoop, actions.setPadLength)
            // C18T-65, C18-rythme-256: only for the hits that play, not those kept past the loop.
            if (project.drums.lanes.any { l -> l.hits.any { (s, h) -> h.chance < 100 && s < l.loopSteps(project.drums.steps) } }) {
                TextButton(onClick = actions.rerollChances, modifier = Modifier.heightIn(min = 48.dp).testTag("chance_reroll")) {
                    Text(tr("Autre tirage des coups au hasard"))
                }
            }
        }
        // The bar pages right above the cells they turn (testers: under them, the second bar went unseen).
        if (bars > 1) {
            FlowRow(
                itemVerticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.spot("step_pages").testTag("drum_pages"),
            ) {
                // Tour 9 (L4): one « ? » explains the bar's buttons (pages, ◀ ▶, « Vider · Mesure N », lengths).
                com.pocketstudio.ui.WithHelp(Glossary.BAR, about = listOf("drum_page_*", "clear_bar", "drum_bars_*")) {
                    Text(tr("Mesure"), style = MaterialTheme.typography.bodyMedium)
                }
                // Tour 9, F053: ◀ ▶ here turn the page only (the ▶ touched to reach bar 2 was the pad's rotate).
                TextButton(onClick = { chosenBar = bar - 1; follow = false }, enabled = bar > 0, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp),
                    modifier = Modifier.defaultMinSize(minWidth = 44.dp).semantics { contentDescription = tr("Mesure précédente") }.testTag("drum_page_prev")) { Text("◀") }
                (0 until bars).forEach { b ->
                    FilterChip(selected = bar == b, onClick = { chosenBar = b; follow = false }, label = { Text("${b + 1}") },
                        colors = chipColors, modifier = Modifier.testTag("drum_page_$b"))
                }
                TextButton(onClick = { chosenBar = bar + 1; follow = false }, enabled = bar < bars - 1, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp),
                    modifier = Modifier.defaultMinSize(minWidth = 44.dp).semantics { contentDescription = tr("Mesure suivante") }.testTag("drum_page_next")) { Text("▶") }
                FilterChip(selected = follow, onClick = { follow = !follow; chosenBar = bar }, label = { Text(tr("Suivre")) }, colors = chipColors)
            }
        }
        if (tutoActive && !allPads) {
            // The panel knows the grid and its cells to touch are on the screen (it leaves their rows room).
            androidx.compose.runtime.DisposableEffect(Unit) {
                com.pocketstudio.app.tuto.TutoHints.gridInSight = true
                onDispose { com.pocketstudio.app.tuto.TutoHints.gridInSight = false }
            }
            com.pocketstudio.app.tuto.TutoGridLine(
                bar = bar, bars = bars, pad = padName(project, lane),
                here = tutoLeft.count { it / per == bar },
                erasing = tutoLeft.isNotEmpty() && com.pocketstudio.app.tuto.TutoHints.erase?.get(lane)?.containsAll(tutoLeft) == true,
                elsewhere = tutoLeft.firstOrNull { it / per != bar }?.let { it / per to tutoLeft.count { s -> s / per == it / per } },
                go = { b -> chosenBar = b; follow = false },
                copy = com.pocketstudio.app.tuto.TutoHints.copy.takeIf { com.pocketstudio.app.tuto.TutoHints.copyOnGrid },
                toPad = askedPad(project)?.takeIf { it != lane }?.let { asked -> padName(project, asked) to { actions.selectPad(asked) } },
            )
        }
        if (allPads) {
            // Its own scope: the step read here composes this grid alone again.
            ReadsAlone {
                val l = liveNow()
                AllPadsGrid(project, bar, l.currentStep, actions, absoluteStep = drumsStep.value, hold = ::holdBar, modifier = pageHeld)
            }
            lengths()
            return@NeonCard
        }
        // A finger drawn across the cells paints hits (or erases them, when the first cell had one).
        val latestHits by rememberUpdatedState(hits)
        val latestActions by rememberUpdatedState(actions)
        // Read live, not a key of the gesture: « Montre-moi » put away by the stroke may loop on another length.
        val loopSteps by rememberUpdatedState(project.drums.steps)
        // T14-TUTO-4, N26: one text « 1 → » in a right-to-left line is drawn « → 1 » (the bidi order): the grid reads
        // left to right, so its mark is laid out left to right too, cell 1 first and the arrow after it.
        // Lot TUTO-3, TUTOB-29 (RhythmHeadTutoTest, ar at 200 %): with the tutorial's panel folded over the screen, this
        // row was the one that pushed every cell under it; the tutorial's own line already points at the cell to touch.
        val roomForTheMark = !tutoActive || androidx.compose.ui.platform.LocalDensity.current.fontScale < com.pocketstudio.app.tuto.TUTO_LINE_BIG_FONT
        if (rtl && roomForTheMark) androidx.compose.runtime.CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr) {
            Row(Modifier.fillMaxWidth().spot("grid_reading_dir").testTag("grid_reading_dir").wholeInTuto(tutoActive), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("1", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Neon.Cyan, modifier = Modifier.testTag("grid_reading_one"))
                Text("→", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Neon.Cyan, modifier = Modifier.testTag("grid_reading_arrow"))
            }
        }
        // V2-149: lying down on a phone, whatever stands over the cells (a long pad name, big text), the page opens on both rows.
        val cellsBring = remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
        LaunchedEffect(lying) {
            if (lying && openOnCells && !tutoActive && !folds.isFolded("Pas")) {
                repeat(2) { androidx.compose.runtime.withFrameNanos { } }
                runCatching { cellsBring.bringIntoView() }
            }
        }
        Box(Modifier.bringIntoViewRequester(cellsBring)) { Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            // Revealed with the bar pages and the tuto's line over it (where the cells left are, a touch away).
            modifier = Modifier.spot("step_cells", tr("Glisse pour poser"), revealFrom = STEP_CELLS_HEAD).testTag("step_cells").then(pageHeld).then(
                if (tool != 0) Modifier
                else Modifier.pointerInput(bar, per) {
                    val cols = (per / 2).coerceAtLeast(1)
                    fun cellAt(at: androidx.compose.ui.geometry.Offset): Int? {
                        if (size.width <= 0 || size.height <= 0) return null
                        val col = (at.x / size.width * cols).toInt().coerceIn(0, cols - 1)
                        val row = (at.y / size.height * 2).toInt().coerceIn(0, 1)
                        return (bar * per + row * cols + col).takeIf { it < loopSteps }
                    }
                    // From the cell first touched (the drag is known only past the touch slop).
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val drag = awaitHorizontalTouchSlopOrCancellation(down.id) { change, _ -> change.consume() }
                            ?: return@awaitEachGesture
                        val first = cellAt(down.position)
                        val on = first == null || first !in latestHits
                        putDemoAway()
                        // Tour 6 lot 1 (U6): painted cells keep their bar in sight too.
                        if (follow) {
                            chosenBar = bar
                            follow = false
                        }
                        var last = first
                        // The stroke always ends as one undo step, even cut short (the screen left
                        // mid-stroke cancels this gesture: review m9).
                        try {
                            latestActions.paintStep(first ?: NO_CELL, on)
                            fun paint(at: androidx.compose.ui.geometry.Offset) {
                                val step = cellAt(at)
                                if (step != null && step != last) {
                                    last = step
                                    latestActions.paintStep(step, on)
                                }
                            }
                            paint(drag.position)
                            horizontalDrag(drag.id) { change ->
                                paint(change.position)
                                change.consume()
                            }
                        } finally {
                            latestActions.paintEnd()
                        }
                    }
                },
            ),
        ) {
        // Tour 8 (seat a, ch.3): the dotted cell to touch first, ringed « Touche ici ».
        val ringStep = com.pocketstudio.app.tuto.TutoHints.cells?.let { (l, cells) ->
            if (l != lane) null
            else com.pocketstudio.model.tuto.TutoPlay.ringed(
                cells, cells.filter { hits[it] != null || project.drums.lanes[lane].covering(it) != null }.toSet(), bar * per, (bar + 1) * per,
            )
        }
        // T18-14, V1-023: every cell hit, the first one to soften.
        val loudRing = com.pocketstudio.model.tuto.TutoPlay.ringed(tutoLoud, emptySet(), bar * per, (bar + 1) * per)
        // Lot RYTHME-3, SONS-18: the name the pad shows, said once for all its cells.
        val padSaid = padName(project, lane)
        for (row in 0 until 2) {
            // Lot TUTO-3, TUTOB-29 (RhythmHeadTutoTest, ar at 200 %): the tutorial's panel knows where the first row ends.
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = if (row == 0 && tutoActive) Modifier.onGloballyPositioned { c ->
                com.pocketstudio.app.tuto.TutoHints.cellsRowBottom = c.positionInWindow().y + c.size.height
            } else Modifier) {
                for (col in 0 until per / 2) {
                    val step = bar * per + row * (per / 2) + col
                    // C2-D5 Sons: only a cell with a hit (its own or a triplet's) shows the playhead; an empty one is
                    // not composed again when the playhead passes it.
                    val sounding = hits[step] != null || project.drums.lanes[lane].covering(step) != null
                    StepCellPlaying(step, sounding, padPlayStep) { playing ->
                    val velocity = hits[step]?.velocity
                    val isBeat = step % 4 == 0
                    val hit = hits[step]
                    // A step a triplet covers (after its own): the triplet's, drawn and touched as it.
                    val owner = project.drums.lanes[lane].covering(step)
                    val ownerHit = owner?.let { hits[it] }
                    val at = owner ?: step
                    // Past the pad's own loop: kept, unheard (dimmed).
                    val pastLoop = ownLoop && step >= padLoop
                    // The hit (or the triplet) here never plays, wherever the cell is.
                    val unheard = (hit != null || ownerHit != null) && at >= padLoop
                    val isPicked = tool >= 2 && step == picked && pickedBar == bar && pickedPad == lane && hit != null
                    // Empty cells are hollowed into the panel; the beats a little lighter.
                    val fill = Color.Black.copy(alpha = if (isBeat) 0.16f else 0.28f)
                    val cell = RoundedCornerShape(7.dp)
                    // n° 25: only a cell that sounds lights under the playhead; an empty one never moves.
                    val sounds = playing && (velocity != null || ownerHit != null)
                    val light = com.pocketstudio.ui.rememberPadLight()
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatioAtMost(0.8f, cellMax)
                            .alpha(if (pastLoop) 0.3f else 1f)
                            .clip(cell)
                            .background(fill)
                            .padLight(light, color, playing = sounds, corner = 7.dp)
                            .border(
                                if (sounds || isPicked) 2.dp else 1.dp,
                                when {
                                    isPicked -> Neon.Cyan
                                    sounds -> Neon.TextPrimary
                                    else -> Color.White.copy(alpha = 0.07f)
                                },
                                cell,
                            )
                            .then(
                                if (tool == 4) {
                                    // « Force »: a touch on a hit sets its strength by where it lands
                                    // (top = full); the slider below then fine-tunes it.
                                    Modifier.pointerInput(at, lane, (hit ?: ownerHit) != null, project.drums.steps) {
                                        detectTapGestures { touch ->
                                            if (step < project.drums.steps) holdBar()
                                            if ((hit ?: ownerHit) != null && step < project.drums.steps) {
                                                picked = at
                                                pickedBar = barNow
                                                pickedPad = lane
                                                picks++
                                                actions.setHitVelocity(at, (1f - touch.y / size.height).coerceIn(0f, 1f))
                                            }
                                        }
                                    }
                                } else {
                                    Modifier.combinedClickable(
                                        onClickLabel = tr("Poser ou retirer"),
                                        onLongClickLabel = tr("Réglages du coup"),
                                        onClick = {
                                            // A loop shorter than the page (an older length): its end is not editable.
                                            if (step < project.drums.steps) {
                                                // Tour 6 lot 1 (U6): a cell touched keeps its bar in sight (« Suivre » off): the page
                                                // turned with the playhead and the hit just put went out of sight.
                                                holdBar()
                                                // V2-113: the last hit touched is the one « Place », « Hauteur » and « Force » then set,
                                                // whatever the tool it was touched with. An empty cell these tools leave empty keeps it.
                                                if (tool < 2 || hit != null || ownerHit != null) {
                                                    picked = at
                                                    pickedBar = barNow
                                                    pickedPad = lane
                                                    picks++
                                                }
                                                when (tool) {
                                                    0 -> actions.toggleStep(step)
                                                    1 -> actions.cycleRoll(at)
                                                }
                                            }
                                        },
                                        onLongClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            // As a touch does: the page turned with the music and closed the sheet just opened.
                                            holdBar()
                                            fun openSheet(of: Int) {
                                                rollScene = project.scene
                                                rollPad = lane
                                                rollBar = barNow
                                                rollStep = of
                                                picked = of
                                                pickedBar = barNow
                                                pickedPad = lane
                                            }
                                            // A hit: its force and its roll; a step a triplet covers: the triplet's. Tour 6 (H3, decided): an
                                            // empty cell gets its hit AND the menu at once (« Doux » one long press away, as the tutorial says).
                                            if (ownerHit != null) openSheet(at)
                                            else if (step < project.drums.steps) {
                                                if (hit == null) {
                                                    keepSheetUntil = android.os.SystemClock.uptimeMillis() + 1500L
                                                    actions.cycleVelocity(step)
                                                }
                                                openSheet(step)
                                            } else actions.cycleVelocity(step)
                                        },
                                    )
                                },
                            )
                            // Audit final (22): TalkBack says the step and what is on it.
                            // Lot RYTHME-3, SONS-18: the pad's name too, as on « Tous les pads ».
                            .semantics(mergeDescendants = true) {
                                contentDescription = padSaid + ", " + tr("Pas %d", step % per + 1)
                                // Audit ultra round 1, n° 34 (seat B d): the tutorial's dotted cells said « vide » like the others.
                                stateDescription = when {
                                    ownerHit != null -> tr("dans le triolet")
                                    // Tour 9, F093: « appui long » on a cell a tap does not make.
                                    hit == null && com.pocketstudio.app.tuto.TutoHints.dottedState(lane, step) != null ->
                                        com.pocketstudio.app.tuto.TutoHints.dottedState(lane, step).orEmpty()
                                    hit != null && com.pocketstudio.app.tuto.TutoHints.erase?.get(lane)?.contains(step) == true ->
                                        stepState(hit) + ", " + tr("barré : à enlever")
                                    hit != null && step in tutoLoud -> stepState(hit) + ", " + tr("en pointillé : à adoucir")
                                    else -> stepState(hit)
                                } + if (unheard) ", " + tr("hors de la boucle, ne joue pas") else ""
                            }
                            .testTag("step_$step"),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        // « Tuto de A à Z »: a cell of the step's target, still empty, drawn dotted.
                        if (velocity == null && com.pocketstudio.app.tuto.TutoHints.cells?.let { (l, cells) -> l == lane && step in cells } == true) {
                            com.pocketstudio.app.tuto.TutoHintCell(color, ring = step == ringStep)
                        }
                        // A hit the step asks to take away: crossed out over it (drawn below, on top of the hit).
                        val erasing = velocity != null && com.pocketstudio.app.tuto.TutoHints.erase?.get(lane)?.contains(step) == true
                        // « Montre-moi » taken back: the cells it lit fade out.
                        if (velocity == null) com.pocketstudio.app.tuto.TutoHints.fading?.let { (l, cells, alpha) ->
                            if (l == lane && step in cells && alpha > 0f) Box(Modifier.fillMaxSize().background(color.copy(alpha = 0.85f * alpha)))
                        }
                        // A step a triplet covers: the triplet's colour, a little lighter, and its marks.
                        if (ownerHit != null && owner != null) {
                            Box(
                                Modifier.fillMaxWidth().fillMaxHeight(ownerHit.velocity.coerceIn(0.08f, 1f)).alpha(0.7f)
                                    .background(Brush.verticalGradient(listOf(lerp(color, Color.White, if (playing) 0.45f else 0.2f), color))),
                            )
                            TripletMarks(ownerHit, step - owner, Modifier.fillMaxSize())
                        }
                        // The hit fills the cell up to its strength.
                        if (velocity != null) {
                            Box(
                                Modifier.fillMaxWidth().fillMaxHeight(velocity.coerceIn(0.08f, 1f))
                                    .background(Brush.verticalGradient(listOf(lerp(color, Color.White, if (playing) 0.45f else 0.2f), color))),
                            )
                            val repeats = hits[step]?.repeats ?: 1
                            // A triplet: its hits drawn as small marks across its steps (3 over 2 cells).
                            if (hit != null && hit.isSpread) TripletMarks(hit, 0, Modifier.fillMaxSize())
                            else if (repeats > 1) {
                                val ramp = when (hits[step]?.ramp) { 1 -> "↗"; -1 -> "↘"; else -> "" }
                                Text("×$repeats$ramp", style = MaterialTheme.typography.labelLarge, color = Color(0xFF1E2023),
                                    modifier = Modifier.align(Alignment.Center))
                            }
                            // Own pan or pitch: a small mark at the top of the cell.
                            val mark = listOfNotNull(
                                hit?.pan?.takeIf { it != 0f }?.let { panShort(it) },
                                hit?.pitch?.takeIf { it != 0 }?.let { if (it > 0) "+$it" else "$it" },
                                hit?.chance?.takeIf { it < 100 }?.let { percent(it) },
                            ).joinToString(" ")
                            if (mark.isNotEmpty()) {
                                // Audit final (22): on its own dark backing, readable over the hit's colour
                                // as over the empty top of a soft hit (dark ink there was 1.3:1).
                                // Tour 11, lot R, A4-L2: one line, shrunk to the cell (« 50 / % » at 130 % on a 360 dp phone).
                                val small = MaterialTheme.typography.labelSmall
                                Text(mark, style = small, color = Neon.TextPrimary, maxLines = 1,
                                    autoSize = androidx.compose.foundation.text.TextAutoSize.StepBased(
                                        minFontSize = small.fontSize * 0.6f, maxFontSize = small.fontSize, stepSize = 0.5.sp),
                                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 2.dp)
                                        .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp)).padding(horizontal = 3.dp))
                            }
                        }
                        if (isBeat) {
                            val beatStyle = MaterialTheme.typography.labelSmall
                            // Packet 47: on a cell drawn dotted (its colour, its amber ring) the grey was 3.6:1.
                            val onDots = velocity == null && tutoLeft.isNotEmpty() && step in tutoLeft
                            Text(
                                "${(step % per) / 4 + 1}",
                                // Beside the cell's number (tutorial), the beat's keeps to its half of the cell.
                                style = if (tutoActive) cellSized(beatStyle) else beatStyle,
                                // Over a hit's colour, dark ink (grey there was 1.0 to 1.5:1).
                                color = if (velocity != null) Color(0xFF1E2023) else if (onDots) Neon.TextPrimary else Neon.TextSecondary,
                                modifier = Modifier.padding(bottom = 2.dp).then(
                                    if (onDots) Modifier.background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp)).padding(horizontal = 2.dp) else Modifier,
                                ),
                            )
                        }
                        // Lot REP-TUTO-3, T17-143: a tutorial's words name cells (« cases 12 et 16 »): each shows its number, but where the hit has a mark of its own (pan, pitch, chance, roll, triplet, over all its cells). TalkBack has it already.
                        if (tutoActive && ownerHit == null && hit?.pan.let { it == null || it == 0f } && (hit?.pitch ?: 0) == 0 && (hit?.chance ?: 100) >= 100 && (hit?.repeats ?: 1) <= 1) {
                            CellNumber(step % per, startMark = rtl && !roomForTheMark, onHit = velocity != null, dotted = tutoLeft.isNotEmpty() && step in tutoLeft, Modifier.align(androidx.compose.ui.AbsoluteAlignment.TopLeft).testTag("cell_no_$step"))
                        }
                        if (erasing) com.pocketstudio.app.tuto.TutoEraseCell()
                        else if (velocity != null && step in tutoLoud) com.pocketstudio.app.tuto.TutoSoftenCell(ring = ringStep == null && step == loudRing)
                        // A triplet begun on the bar before opens its settings here, from the first cell of this page.
                        if (sheetHit != null && (step == rollStep || (rollStep < bar * per && step == bar * per))) {
                            val of = rollStep
                            val spreadsTo = project.drums.lanes[lane].loopSteps(project.drums.steps).coerceAtMost(project.drums.steps)
                            RollMenu(sheetHit, of % per + 1, close = { rollStep = -1 },
                                softenAll = if (tutoActive) com.pocketstudio.app.tuto.TutoHints.soften?.invoke(project)?.takeIf { !it.cells[lane].isNullOrEmpty() && it.cells.values.sumOf { c -> c.size } > 1 }?.all else null,
                                force = { actions.setHitVelocity(of, it) }, roll = { n, r -> actions.setRoll(of, n, r) }, burst = { actions.burst(of, it) },
                                chance = { actions.setHitChance(of, it) }, simple = simple,
                                offset = { actions.setHitOffset(of, it) },
                                spread = { n, m, r -> actions.setSpread(of, n, m, r) }, roomFor = { m -> of + m <= spreadsTo })
                        }
                    }
                    }
                }
            }
        }
        }
        }
        if (tutoActive) {
            // Tour 11, lot R, N3: a hit to take away on this bar while the line speaks of dotted cells (both on this
            // pad) is said too, never a cross with no word. V2-100: under the cells, never over them (a cell put by
            // mistake pushed the grid down, and the touch that takes it back fell elsewhere).
            val erasingLine = tutoLeft.isNotEmpty() && com.pocketstudio.app.tuto.TutoHints.erase?.get(lane)?.containsAll(tutoLeft) == true
            val crossesHere = com.pocketstudio.app.tuto.TutoHints.erase?.get(lane)?.count { it / per == bar && it in hits } ?: 0
            if (crossesHere > 0 && !erasingLine) TutoCrossesSaid(crossesHere)
        }
        if (!simple) Row(Modifier.fadingHorizontalScroll(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            FilterChip(selected = tool == 0, onClick = { tool = 0 }, label = { Text(tr("Coups")) }, colors = chipColors)
            FilterChip(selected = tool == 1, onClick = { tool = 1 }, label = { Text(tr("Roulements")) }, colors = chipColors,
                modifier = Modifier.testTag("roll_tool"))
            FilterChip(selected = tool == 2, onClick = { tool = 2 }, label = { Text(tr("Place")) }, colors = chipColors,
                modifier = Modifier.testTag("pan_tool"))
            FilterChip(selected = tool == 3, onClick = { tool = 3 }, label = { Text(tr("Hauteur")) }, colors = chipColors,
                modifier = Modifier.testTag("pitch_tool"))
            FilterChip(selected = tool == 4, onClick = { tool = 4 }, label = { Text(tr("Force")) }, colors = chipColors,
                modifier = Modifier.testTag("velocity_tool"))
        }
        // Whole-pad edits, on their own line that wraps: none is cut on a small phone.
        val tight = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp)
        val small = Modifier.defaultMinSize(minWidth = 44.dp)
        // Tour 9, F055: a fill on a muted pad says why it is not heard (its cells lit, nothing in the speakers).
        var filled by remember(lane) { mutableStateOf(false) }
        val padMuted = project.mixer.channels.getOrNull(com.pocketstudio.model.Mixer.padChannel(lane))?.mute == true
        FlowRow(itemVerticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            // Tour 9, S56: during a tutorial step asking for cells on this pad, a fill places those cells (on its grid,
            // else all of them) and keeps the hits there: the pad's fill wiped them and added cells the step's check refused.
            val dotted = com.pocketstudio.app.tuto.TutoHints.cells?.takeIf { tutoActive && it.first == lane }?.second
                ?.filter { it < project.drums.steps }.orEmpty()
            // V2-150: a fill writes every bar of the loop, not the one shown: it says so (the tutorial's fills its dotted cells only).
            Text(
                if (dotted.isNotEmpty() || bars <= 1) tr("Remplir") else tr("Remplir") + " · " + trCount(bars, "1 mesure", "%d mesures"),
                style = MaterialTheme.typography.bodySmall, modifier = Modifier.wholeInTuto(tutoActive).testTag("fill_label"),
            )
            listOf(1 to tr("tout"), 2 to "1/2", 4 to "1/4").forEach { (every, label) ->
                TextButton(onClick = {
                    putDemoAway()
                    if (dotted.isEmpty()) actions.fill(every)
                    else {
                        // C18-rythme-313: « Montre-moi » is put away first; every dotted cell is then asked for, the
                        // cells lit here being the demonstration's (one already on stays as it is).
                        actions.paintStep(NO_CELL, true)
                        dotted.filter { it % every == 0 }.ifEmpty { dotted }.forEach { actions.paintStep(it, true) }
                        actions.paintEnd()
                    }
                    filled = true
                }, contentPadding = tight, modifier = small.testTag("fill_$every").wholeInTuto(tutoActive)) { Text(label) }
            }
            // C18T-65, C18-rythme-256: a grid that looks empty has nothing to shift nor to erase (hits kept past a loop made shorter).
            val anyShown = hits.keys.any { it < project.drums.steps }
            // Tour 9, F053: the pad's rotate says what it does and is not drawn like the bar arrows (◀ ▶ turn the page).
            // The word and its two arrows wrap together (an arrow alone on the next line read as another tool).
            Row(Modifier.wholeInTuto(tutoActive), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(tr("Décalage"), style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 6.dp))
                TextButton(onClick = { putDemoAway(); actions.rotate(-1) }, enabled = anyShown, contentPadding = tight,
                    modifier = small.semantics { contentDescription = tr("Décalage") + " −1" }.testTag("rotate_left")) { Text("⇠") }
                TextButton(onClick = { putDemoAway(); actions.rotate(1) }, enabled = anyShown, contentPadding = tight,
                    modifier = small.semantics { contentDescription = tr("Décalage") + " +1" }.testTag("rotate_right")) { Text("⇢") }
            }
            TextButton(onClick = { putDemoAway(); actions.clearPad() }, enabled = anyShown, contentPadding = tight, modifier = small.testTag("clear_pad").wholeInTuto(tutoActive)) { Text(tr("Effacer"), maxLines = 1, softWrap = false) }
            // Tour 9, S76: the bar shown emptied in one touch (this pad; the other bars keep theirs; one undo step).
            if (bars > 1) {
                val inBar = hits.keys.filter { it / per == bar }
                // C18T-65, S15: the bar read under the finger stays there until it is let go, though the music goes on.
                // C18-rythme-313: « Montre-moi » is put away first, then the whole bar is asked for: the cells lit here are the demonstration's.
                TextButton(onClick = {
                    putDemoAway()
                    actions.paintStep(NO_CELL, false)
                    (bar * per until (bar + 1) * per).forEach { actions.paintStep(it, false) }
                    actions.paintEnd()
                }, enabled = inBar.isNotEmpty() || tutoDemo, contentPadding = tight,
                    modifier = small.then(pageHeld).testTag("clear_bar").wholeInTuto(tutoActive)) { Text(tr("Vider") + " · " + tr("Mesure %d", bar + 1), maxLines = 1, softWrap = false) }
            }
        }
        if (filled && padMuted) {
            Text(tr("%s coupé", padName(project, lane)), style = MaterialTheme.typography.bodySmall, color = Neon.Amber,
                modifier = Modifier.testTag("fill_muted"))
        }
        val pickedHit = hits[picked]?.takeIf { tool >= 2 && pickedBar == bar && pickedPad == lane }
        // Audit ultra round 3, n° 34 (seat D d): the hit's slider came under the Guide's bar, out of sight: a hit
        // touched brings it into view.
        val hitSlider = remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
        // V2-112: once the finger rests, and once for each tool: the grid never moves between two touches.
        var sliderShown by remember(tool) { mutableStateOf(false) }
        LaunchedEffect(picked, tool, pickedHit != null, picks) {
            rest.then(if (pickedHit == null || sliderShown) null else ({
                sliderShown = true
                hitSlider.bringIntoView()
            }))
        }
        if (pickedHit != null && tool == 2) Box(Modifier.bringIntoViewRequester(hitSlider)) {
            PanRow(tr("Place du coup %d", picked % per + 1), pickedHit.pan, onChange = { actions.setHitPan(picked, it) }, tag = "hit_pan")
        }
        if (pickedHit != null && tool == 4) Column(Modifier.bringIntoViewRequester(hitSlider)) {
            LabeledSlider(tr("Force du coup %d", picked % per + 1), percent((pickedHit.velocity * 100).roundToInt()), pickedHit.velocity,
                com.pocketstudio.model.DrumPattern.MIN_VELOCITY..1f) { actions.setHitVelocity(picked, it) }
            // The hit early or late (the lo-fi's lazy snare): a few ms off its cell.
            LabeledSlider(tr("Décalage du coup %d", picked % per + 1), "%+d ms".format(pickedHit.offset.roundToInt()), pickedHit.offset,
                -com.pocketstudio.model.Hit.MAX_OFFSET_MS..com.pocketstudio.model.Hit.MAX_OFFSET_MS) { actions.setHitOffset(picked, it) }
        }
        if (pickedHit != null && tool == 3 && ownSound) Box(Modifier.bringIntoViewRequester(hitSlider)) {
            LabeledSlider(tr("Hauteur du coup %d", picked % per + 1), semitones(pickedHit.pitch), pickedHit.pitch.toFloat(), -12f..12f, steps = 23) {
                actions.setHitPitch(picked, it.roundToInt())
            }
        }
        Text(
            when (tool) {
                1 -> tr("Roulements : touche un coup pour le doubler, tripler, quadrupler (×2, ×3, ×4), puis revenir à un seul.")
                // Round 3, n° 34 (seat D d): no slide on the hit does it; its slider below does (the chip says « Place »).
                2 -> tr("Place : touche un coup, puis règle le curseur « Place du coup » juste en dessous pour l'envoyer à gauche ou à droite (en plus de la place du pad).")
                3 -> if (ownSound) tr("Hauteur : touche un coup, puis règle le curseur « Hauteur du coup » juste en dessous pour le monter ou le descendre (en demi-tons).")
                else tr("Hauteur : seulement pour un son importé, enregistré ou généré (pas pour les sons synthétisés).")
                4 -> tr("Force : touche un coup, plus haut pour plus fort, plus bas pour plus doux, puis règle-le avec le curseur.")
                else -> tr("Touche une case pour ajouter un coup, glisse le doigt pour en peindre plusieurs. Appui long sur un coup : force et roulements (×2 à ×8).")
            },
            style = MaterialTheme.typography.bodySmall,
            color = Neon.TextSecondary,
        )
        lengths()
    }
}

/**
 * A step cell's own scope: [content] gets whether the playhead is on [step] ([playStep] read here) while the cell is
 * [sounding] (it has a hit), and is composed again only when that changes: the playhead moving composes the cells with
 * a hit it comes onto or leaves, not the grid (tour 5 « jank »), nor an empty cell (C2-D5).
 */
@Composable
private fun StepCellPlaying(step: Int, sounding: Boolean, playStep: () -> Int, content: @Composable (Boolean) -> Unit) {
    val playing by com.pocketstudio.ui.rememberChangesOf(step, sounding, playStep) { sounding && step == playStep() }
    content(playing)
}

/** [content] in a scope of its own: what it reads composes it alone again, not the composable around it. */
@Composable
private fun ReadsAlone(content: @Composable () -> Unit) = content()

/**
 * Phase 37: the selected pad's own loop, « − 5 pas + » (a polyrhythm: a pad of 3 steps against the
 * 4 of the others), and « Comme la boucle » to give it the pattern's loop back.
 */
@Composable
private fun PadLoopRow(padLoop: Int, patternSteps: Int, ownLoop: Boolean, set: (Int) -> Unit) {
    FlowRow(itemVerticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = Modifier.testTag("pad_loop")) {
        Text(tr("Ce pad boucle sur"), style = MaterialTheme.typography.bodyMedium)
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { set((padLoop - 1).coerceAtLeast(1)) }, enabled = padLoop > 1, modifier = Modifier.semantics { contentDescription = tr("Raccourcir la boucle de ce pad") }.testTag("pad_len_minus")) { Text("−") }
            Text(trCount(padLoop, "1 pas", "%d pas"), style = MonoStyle, color = if (ownLoop) Neon.Cyan else Neon.TextSecondary, modifier = Modifier.testTag("pad_len_value"))
            TextButton(onClick = { set((padLoop + 1).coerceAtMost(patternSteps)) }, enabled = padLoop < patternSteps, modifier = Modifier.semantics { contentDescription = tr("Allonger la boucle de ce pad") }.testTag("pad_len_plus")) { Text("+") }
        }
        if (ownLoop) TextButton(onClick = { set(0) }, modifier = Modifier.testTag("pad_len_reset")) { Text(tr("Comme la boucle")) }
    }
    if (ownLoop) {
        Text(
            // C18T-64, C18-rythme-463: a loop of one step has its own sentence.
            if (padLoop == 1) tr("Polyrythme : ce pad repart à chaque pas, les autres tous les %d.", patternSteps)
            else tr("Polyrythme : ce pad repart tous les %s, les autres tous les %d.", trCount(padLoop, "1 pas", "%d pas"), patternSteps),
            style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
    }
}

/** The Swing setting of the drums' groove card: where the tutorials' swing step leads (spot « rhythm.swing »). */
const val SWING_SPOT = "rhythm_swing"

@Composable
private fun GrooveCard(project: Project, transport: TransportUi, actions: RhythmActions, simple: Boolean = false) {
    NeonCard {
        // Tour 9, F049: the chips wrap (on a 360 dp phone « Effets » was squeezed to nothing beside them).
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), itemVerticalAlignment = Alignment.CenterVertically) {
            val chipColors = pillColors()
            FilterChip(selected = transport.metronome, onClick = actions.toggleMetronome, label = { Text(tr("Métronome")) }, colors = chipColors)
            FilterChip(selected = transport.countIn, onClick = actions.toggleCountIn, label = { Text(tr("Décompte")) }, colors = chipColors)
            HelpDot(Glossary.METRONOME)
            Box(Modifier.weight(1f))
            if (!simple) OutlinedButton(
                onClick = actions.openEffects, modifier = Modifier.testTag("drum_effects"),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp),
            ) { Text(tr("Effets"), maxLines = 1, softWrap = false) }
        }
        // Round 5, B c #23: the tutorials' swing step leads here (« Je le fais » brings it into view, ringed).
        Column(Modifier.fillMaxWidth().testTag(SWING_SPOT), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(tr("Swing"))
                HelpDot(Glossary.SWING)
                Box(Modifier.weight(1f))
                Text(percent((project.swing / Project.MAX_SWING * 100).roundToInt()), style = MonoStyle, color = Neon.Cyan)
            }
            // Tour 9, T26: the spot (what « Y aller » brings into view, ringed) is the aim and its « − », slider and « + »:
            // the whole setting at 200 % on a 360 dp phone was taller than the room over the tutorial's panel, and a reveal
            // keeps a too-tall control's top: the title came in, the controls stayed under the panel.
            Column(Modifier.fillMaxWidth().spot(SWING_SPOT, tr("Swing")), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // F057 (tour 9): a tutorial's swing step says the value to reach, over the slider.
            val aim = com.pocketstudio.app.tuto.TutoHints.swing.takeIf { com.pocketstudio.app.tuto.TutoHints.active }
            if (aim != null) Text(tr("Cible : %s", percent(aim)), style = MaterialTheme.typography.bodySmall, color = Neon.Cyan, modifier = Modifier.testTag("swing_aim"))
            // Tour 9, F057: « − » and « + » move the swing by one shown point, so the step's 25 % is reached exactly
            // (a finger on the slider alone landed on 24 or 27).
            val shown = (project.swing / Project.MAX_SWING * 100).roundToInt()
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(
                    onClick = { actions.setSwing((shown - 1).coerceIn(0, 100) / 100.0 * Project.MAX_SWING) }, enabled = shown > 0,
                    modifier = Modifier.semantics { contentDescription = tr("Swing") + " −1" }.testTag("swing_minus"),
                ) { Text("−", style = MaterialTheme.typography.titleMedium) }
                // L28-TUTO-2, SONS-61: the step's value is marked on the rail itself, where the thumb must go (the
                // « Cible » line alone left testers groping along the slider).
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (aim != null) androidx.compose.foundation.layout.BoxWithConstraints(
                        // The Material slider's rail runs inside half its 28 dp thumb at each end.
                        Modifier.matchParentSize().padding(horizontal = 14.dp).testTag("swing_rail"),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Box(
                            Modifier.offset(x = maxWidth * (aim.coerceIn(0, 100) / 100f) - 2.dp).size(4.dp, 24.dp)
                                .background(Neon.Amber, androidx.compose.foundation.shape.RoundedCornerShape(2.dp)).testTag("swing_mark"),
                        )
                    }
                    ProSlider(
                        value = (project.swing / Project.MAX_SWING).toFloat(),
                        onValueChange = { actions.setSwing(it * Project.MAX_SWING) },
                        label = tr("Swing"), valueText = percent(shown), modifier = Modifier.fillMaxWidth(),
                    )
                }
                TextButton(
                    onClick = { actions.setSwing((shown + 1).coerceIn(0, 100) / 100.0 * Project.MAX_SWING) }, enabled = shown < 100,
                    modifier = Modifier.semantics { contentDescription = tr("Swing") + " +1" }.testTag("swing_plus"),
                ) { Text("+", style = MaterialTheme.typography.titleMedium) }
            }
            }
        }
    }
}

/**
 * A hit held: its force (fort, moyen, doux), its roll (×1 to ×8, rising or falling) and a burst
 * of 32nds over its beat. Each choice is one undo step; the menu stays open to combine them.
 */
@Composable
private fun RollMenu(
    hit: com.pocketstudio.model.Hit, beatStep: Int, close: () -> Unit, force: (Float) -> Unit, roll: (Int, Int) -> Unit, burst: (Int) -> Unit,
    chance: (Int) -> Unit = {},
    /** The Mode simple (the tutorial's Facile): force and roll only (testers, lot « tuto 5 »: « rafale de 1/32 », « Chance de jouer »). */
    simple: Boolean = false,
    /** A triplet: (hits, steps, ramp). [roomFor]: whether the pad's loop has that many steps from this one. */
    spread: (Int, Int, Int) -> Unit = { _, _, _ -> },
    roomFor: (Int) -> Boolean = { true },
    /** The hit early or late, in ms (tour 9, D04: the uk_garage « caisse en retard » is done from this sheet). */
    offset: (Float) -> Unit = {},
    /** C18T-29, V1-021: a tutorial step with several of this pad's hits to soften: all of them, in one gesture. */
    softenAll: (() -> Unit)? = null,
) {
    val chips = pillColors()
    ScaledDropdownMenu(expanded = true, onDismissRequest = close, modifier = Modifier.testTag("roll_menu")) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // C18T-36, V1-156: a cell numbered by its beat opens under that number, not another one (« Coup 5 » on the « 2 »).
                Text(if ((beatStep - 1) % 4 == 0) tr("Temps %d", (beatStep - 1) / 4 + 1) else tr("Coup %d", beatStep), style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                // A way out in sight (testers: no « Fermer », the next touch went to closing the menu).
                IconButton(onClick = close, modifier = Modifier.testTag("roll_close")) { Icon(Icons.Filled.Close, contentDescription = tr("Fermer")) }
            }
            // Tour 11, mo30-C9 (« La feuille "Coup 9" descend jusqu'en bas », its last chips cut at 130 %): a section's
            // name opens its row of chips, a line saved each, so the whole sheet shows on a phone at its font's 130 %.
            FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                SheetRowLabel(tr("Force"))
                listOf(1f to tr("Fort"), 0.5f to tr("Moyen"), 0.2f to tr("Doux")).forEach { (v, label) ->
                    FilterChip(selected = kotlin.math.abs(hit.velocity - v) < 0.05f, onClick = { force(v) }, label = { Text(label) }, colors = chips,
                        modifier = Modifier.testTag("roll_force_${(v * 10).roundToInt()}"))
                }
                softenAll?.let { all -> FilterChip(selected = false, onClick = all, label = { Text(tr("Tous doux")) }, colors = chips, modifier = Modifier.testTag("roll_soften_all")) }
            }
            // Tour 9, D04: the long press is where testers look for a hit's settings; its timing is here too (in every mode).
            LabeledSlider(tr("Décalage du coup %d", beatStep), "%+d ms".format(hit.offset.roundToInt()), hit.offset,
                -com.pocketstudio.model.Hit.MAX_OFFSET_MS..com.pocketstudio.model.Hit.MAX_OFFSET_MS,
                modifier = Modifier.testTag("roll_offset")) { offset(it) }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                SheetRowLabel(tr("Roulement"))
                com.pocketstudio.model.DrumPattern.ROLLS.forEach { n ->
                    FilterChip(selected = hit.repeats == n && !hit.isSpread, onClick = { roll(n, hit.ramp) }, label = { Text("×$n") }, colors = chips, modifier = Modifier.testTag("roll_$n"))
                }
            }
            // The triplet (trap and drill hats): 3 hits evenly over this cell and the next; in Pro, 6 over the beat too.
            Text(tr("Triolet"), style = MaterialTheme.typography.labelLarge, color = Neon.TextSecondary)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                val shapes = listOf(com.pocketstudio.model.Hit.TRIPLET to tr("3 sur 2 cases")) +
                    (if (simple) emptyList() else listOf(com.pocketstudio.model.Hit.TRIPLET_BEAT to tr("6 sur le temps")))
                shapes.forEach { (shape, label) ->
                    val (n, m) = shape
                    FilterChip(
                        selected = hit.repeats == n && hit.span == m, enabled = roomFor(m), onClick = { spread(n, m, hit.ramp) }, label = { Text(label) }, colors = chips,
                        modifier = Modifier.testTag(if (m == 2) "roll_triplet" else "roll_triplet_$m"),
                    )
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf(1 to tr("↗ Montant"), 0 to tr("Égal"), -1 to tr("↘ Descendant")).forEach { (r, label) ->
                    FilterChip(selected = hit.ramp == r, enabled = hit.repeats > 1, onClick = { if (hit.isSpread) spread(hit.repeats, hit.span, r) else roll(hit.repeats, r) },
                        label = { Text(label) }, colors = chips, modifier = Modifier.testTag("roll_ramp_$r"))
                }
            }
            if (hit.isSpread) Text(tr("Triolet : %1\$d coups réguliers sur %2\$d cases (la case d'après en fait partie)", hit.repeats, hit.span),
                style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.testTag("roll_value"))
            // Tutorial testers (lot « tuto 4 »): the roll's own note value, the burst below being another action (it read as the roll's label).
            else if (hit.repeats > 1) Text(tr("×%1\$d : %1\$d coups dans la case, des 1/%2\$d", hit.repeats, 16 * hit.repeats),
                style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.testTag("roll_value"))
            if (!simple) {
                TextButton(onClick = { burst(1); close() }, modifier = Modifier.testTag("roll_burst")) { Text(tr("Tout le temps en ×2 (rafale de 1/32)")) }
                // Phase 37: a hit that plays only now and then (the same draw each time, the export too).
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    SheetRowLabel(tr("Chance de jouer"))
                    com.pocketstudio.model.DrumPattern.CHANCES.forEach { c ->
                        FilterChip(selected = hit.chance == c, onClick = { chance(c) }, label = { Text(percent(c)) }, colors = chips,
                            modifier = Modifier.testTag("roll_chance_$c"))
                    }
                }
            }
        }
    }
}

/** A section's name at the start of its row of chips, in the middle of the chips' height. */
@Composable
private fun androidx.compose.foundation.layout.FlowRowScope.SheetRowLabel(text: String) {
    Text(
        text, style = MaterialTheme.typography.labelLarge, color = Neon.TextSecondary,
        modifier = Modifier.align(Alignment.CenterVertically).padding(end = 4.dp),
    )
}

/** « Garder dans ma bibliothèque »: the pad's sound for every project (owner, 2026-10-29). */
@Composable
private fun KeepInLibraryButton(actions: RhythmActions) {
    OutlinedButton(onClick = actions.keepInLibrary, modifier = Modifier.fillMaxWidth().testTag("pad_keep_library")) {
        Icon(Icons.Filled.BookmarkAdd, contentDescription = null)
        Text(" " + tr("Garder dans ma bibliothèque"))
    }
}

/** The microphone's take running on the pad's card: its time, its level, « Arrêter ». */
@Composable
private fun TakeRunning(task: SampleTask.Recording, actions: RhythmActions) {
    Text(tr("Enregistrement… %.1f s / 30 s", task.seconds), color = Neon.RedText)
    // n° 20 (round 2): the microphone's level named, with its word, as on the voice's take.
    com.pocketstudio.app.record.InputLevel(task.level)
    Button(
        onClick = actions.stopRecording,
        modifier = Modifier.fillMaxWidth().testTag("record_stop"),
        colors = ButtonDefaults.buttonColors(containerColor = Neon.Red, contentColor = Color.Black),
    ) { Icon(Icons.Filled.Stop, contentDescription = null); Text(tr(" Arrêter")) }
}

/** C18T-64, C18-rythme-71 and 315: « Revenir au son … » says the sound that comes back, and takes the last file's refusal away. */
@Composable
private fun BackToKitSound(project: Project, lane: Int, actions: RhythmActions) {
    TextButton(onClick = { actions.dismissSampleError(); actions.removeSample() }, modifier = Modifier.testTag("remove_sample")) {
        Text(tr("Revenir au son %s", padOriginName(project, lane)))
    }
}

/**
 * C18-rythme-444: these actions act on the pad selected. From a card that shows pad [lane], they choose it first when another
 * one was played meanwhile ([selected]), so nothing ever lands on the pad that is not shown.
 */
private fun RhythmActions.onPad(lane: Int, selected: () -> Int): RhythmActions {
    val all = this
    val own = { if (selected() != lane) all.selectPad(lane) }
    return copy(
        openPadEffects = { own(); all.openPadEffects() },
        toKeyboard = { own(); all.toKeyboard() },
        keepInLibrary = { own(); all.keepInLibrary() },
        openLibrary = { own(); all.openLibrary() },
        importSample = { own(); all.importSample() },
        startRecording = { own(); all.startRecording() },
        removeSample = { own(); all.removeSample() },
        editSample = { key, change -> own(); all.editSample(key, change) },
        openSlicer = { own(); all.openSlicer() },
        setSliceMode = { own(); all.setSliceMode(it) },
        setSliceSensitivity = { own(); all.setSliceSensitivity(it) },
        setSliceGrid = { own(); all.setSliceGrid(it) },
        toggleSliceMarker = { at, width -> own(); all.toggleSliceMarker(at, width) },
        applySlices = { own(); all.applySlices() },
        resampleSong = { own(); all.resampleSong(it) },
        importFolder = { own(); all.importFolder() },
        importZip = { own(); all.importZip() },
    )
}

@Composable
internal fun PadSoundCard(project: Project, selected: Int, ui: PadSoundUi, actions: RhythmActions, simple: Boolean = false, settings: ((Int) -> Unit)? = null) {
    // C18-rythme-444: while a finger is on the card it stays on its pad: another pad played meanwhile (it becomes the
    // selected one) neither takes the slider held nor its values.
    val selectedNow by rememberUpdatedState(selected)
    var held by remember { mutableStateOf<Int?>(null) }
    val lane = held ?: selected
    val actions = remember(actions, lane) { actions.onPad(lane) { selectedNow } }
    val color = DrumKitInfo.colors[lane]
    val sample = project.drums.lanes[lane].sample
    val holdPad = Modifier.pointerInput(Unit) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            held = selectedNow
            try {
                do { val event = awaitPointerEvent(PointerEventPass.Final) } while (event.changes.any { it.pressed })
            } finally {
                held = null
            }
        }
    }
    NeonCard(modifier = holdPad.testTag("pad_sound")) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Its foldKey stays the former title: a card folded before stays folded.
            SectionLabel(tr("Son du pad"), color = color, help = Glossary.SAMPLE, foldKey = "Sample du pad")
        }
        // Owner (2026-11-04, « Tom aigu (sy… »): the sound's name on its own line, the card's whole width
        // (beside the title it had half the room left and was cut).
        Text(
            // Round 3, n° 29 (seat E b: pad « Studiobasdrum », its sound « Basdrum 1 (gesynthetiseerd) »): the pad's own name.
            // C18T-36, V1-244: exactly the name the grid and the pad's sheet give it.
            padName(project, lane),
            style = MaterialTheme.typography.bodyMedium, maxLines = 2,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth().testTag("pad_sound_name"),
            color = if (sample != null) Neon.TextPrimary else Neon.TextSecondary,
        )
        // The first thing a beginner wants here: another sound, from the library.
        val busy = ui.task is SampleTask.Busy || ui.task is SampleTask.Recording
        Button(
            onClick = { actions.dismissSampleError(); actions.openLibrary() }, enabled = !busy,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("open_library"),
        ) {
            Icon(Icons.Filled.LibraryMusic, contentDescription = null)
            Text(tr(" Changer le son"))
        }
        // The pad's sheet (listen alone, quick sounds, volume, pan, cut, layers): no longer the long press's.
        if (settings != null) {
            OutlinedButton(onClick = { settings(lane) }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("pad_settings")) {
                Icon(Icons.Filled.Tune, contentDescription = null)
                Text(" " + tr("Réglages du pad"))
            }
        }
        val volume = project.mixer.channels.getOrNull(com.pocketstudio.model.Mixer.padChannel(lane))?.volume ?: 0.8f
        if (simple) {
            // The Mode simple: another sound and its volume (its own sound can go back to the kit's).
            LabeledSlider(tr("Volume du pad"), padVolumeWords(volume), volume, 0f..1f) { actions.setPadVolume(lane, it) }
            if (sample != null && !busy) {
                KeepInLibraryButton(actions)
                BackToKitSound(project, lane, actions)
            }
            // C18T-64, C18-rythme-230: the mode changed during a take.
            when (val task = ui.task) {
                is SampleTask.Recording -> TakeRunning(task, actions)
                // C18T-65, C18-rythme-173: a kit on its way, or one that could not be read.
                is SampleTask.Busy -> TaskBusy(task, color, actions)
                is SampleTask.Failed -> TaskFailed(task)
                else -> {}
            }
            return@NeonCard
        }
        // The effect box on this pad alone, or on the whole drum kit.
        val narrow = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp)
        // T12-27: with a big interface, one above the other (side by side, « パッドのエフェクト » had 63 dp).
        androidx.compose.foundation.layout.BoxWithConstraints {
            val buttons = @Composable { m: Modifier ->
                OutlinedButton(onClick = actions.openPadEffects, contentPadding = narrow, modifier = m.testTag("pad_effects")) {
                    Icon(Icons.Filled.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                    com.pocketstudio.ui.WholeWordsText(tr("  Effets du pad").trim(), Modifier.padding(start = 6.dp), minScale = 0.6f)
                }
                OutlinedButton(onClick = actions.openEffects, contentPadding = narrow, modifier = m.testTag("drum_kit_effects")) {
                    com.pocketstudio.ui.WholeWordsText(tr("Toute la batterie"), textAlign = TextAlign.Center)
                }
            }
            if (maxWidth < 280.dp) Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { buttons(Modifier.fillMaxWidth()) }
            else Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { buttons(Modifier.weight(1f)) }
        }
        LabeledSlider(tr("Volume du pad"), padVolumeWords(volume), volume, 0f..1f) { actions.setPadVolume(lane, it) }
        val pan = project.drums.lanes[lane].pan
        PanRow(tr("Place du pad"), pan, onChange = { actions.setPadPanOf(lane, it) }, onEnd = { actions.padPanDone(lane) }, tag = "pad_sound_pan")
        val info = sample?.let { ui.info[it.file] }
        val slicer = ui.slicer?.takeIf { sample != null && it.file == sample.file }
        if (sample != null && info != null && slicer != null) {
            // C18T-64, C18-rythme-230: a take can be stopped with the slicer open too.
            (ui.task as? SampleTask.Recording)?.let { TakeRunning(it, actions) }
            // V1-197: and its count seen, with « Annuler », and why nothing was kept.
            (ui.task as? SampleTask.Busy)?.takeIf { it.cancellable }?.let { TaskBusy(it, color, actions) }
            (ui.task as? SampleTask.Failed)?.let { TaskFailed(it) }
            SlicerPanel(slicer, info, lane, color, actions)
            return@NeonCard
        }
        if (sample != null) {
            // A sampler: the sound replayed higher or lower on each key of the keyboard.
            // Secondary to "Changer le son": outlined, one main action per card.
            OutlinedButton(onClick = actions.toKeyboard, modifier = Modifier.fillMaxWidth().testTag("pad_to_keyboard")) {
                Icon(Icons.Filled.Piano, contentDescription = null)
                Text(tr("  Jouer ce sample au clavier"))
            }
            if (!busy) KeepInLibraryButton(actions)
        }
        if (sample != null && info != null) {
            // The sample editor stays folded until asked for: a beginner sees the sound, not its knobs.
            var editing by rememberSaveable { mutableStateOf(false) }
            TextButton(onClick = { editing = !editing }, modifier = Modifier.testTag("edit_sample")) {
                Text(if (editing) tr("Masquer les réglages du son") else tr("Régler le son : début, fin, hauteur…"))
            }
            if (editing) {
                Waveform(info.peaks, color, region = sample.start to sample.end)
                Text(
                    tr("%.2f s · pince pour zoomer", info.seconds * (sample.end - sample.start)),
                    style = MaterialTheme.typography.bodySmall,
                    color = Neon.TextSecondary,
                )
                PadSampleControls(sample, info.seconds, project.tempoBpm, actions.editSample)
                OutlinedButton(onClick = { actions.dismissSampleError(); actions.openSlicer() }, modifier = Modifier.fillMaxWidth().testTag("open_slicer")) {
                    Icon(Icons.Filled.ContentCut, contentDescription = null); Text(tr(" Découper en tranches"))
                }
            }
        }
        when (val task = ui.task) {
            is SampleTask.Busy -> TaskBusy(task, color, actions)
            is SampleTask.Recording -> TakeRunning(task, actions)
            else -> {
                if (task is SampleTask.Failed) TaskFailed(task)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { actions.dismissSampleError(); actions.importSample() }, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp), modifier = Modifier.weight(1f).testTag("import_sample")) {
                        Icon(Icons.Filled.FolderOpen, contentDescription = null); com.pocketstudio.ui.WholeWordsText(tr(" Importer"), maxLines = 1)
                    }
                    OutlinedButton(onClick = { actions.dismissSampleError(); actions.startRecording() }, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp), modifier = Modifier.weight(1f).testTag("record_sample")) {
                        Icon(Icons.Filled.Mic, contentDescription = null); com.pocketstudio.ui.WholeWordsText(tr(" Micro"), maxLines = 1)
                    }
                }
                // Tour 10, mo27: each opens the phone's files, so each is a link row (rule 12 of docs/DESIGN.md), side by side.
                Text(tr("Pack sur les pads suivants :"), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
                // T12-27: with a big text or a big interface, one above the other (side by side, a word had 28 dp).
                androidx.compose.foundation.layout.BoxWithConstraints {
                    val links = @Composable { m: Modifier ->
                        LinkRow(tr("Dossier"), onClick = { actions.dismissSampleError(); actions.importFolder() }, modifier = m.testTag("import_folder"), icon = Icons.Filled.FolderOpen)
                        LinkRow(".zip", onClick = { actions.dismissSampleError(); actions.importZip() }, modifier = m.testTag("import_zip"), icon = Icons.Filled.FolderOpen)
                    }
                    if (maxWidth < 280.dp || androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.15f) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { links(Modifier) }
                    } else Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { links(Modifier.weight(1f)) }
                }
                // Resampling replaces the pad's sound with the whole mix: asked first, never by surprise.
                var capture by rememberSaveable { mutableIntStateOf(0) }
                // Wraps instead of squeezing the last choice into a column of letters.
                androidx.compose.foundation.layout.FlowRow(
                    itemVerticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(tr("Capturer tout le morceau :"), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
                    listOf(1, 2, 4).forEach { bars ->
                        TextButton(onClick = { if (selectedNow != lane) actions.selectPad(lane); capture = bars }, modifier = Modifier.testTag("resample_$bars")) {
                            Text(trCount(bars, "1 mesure", "%d mes."), maxLines = 1, softWrap = false)
                        }
                    }
                }
                if (capture > 0) {
                    val bars = capture
                    ScaledAlertDialog(
                        onDismissRequest = { capture = 0 },
                        title = { Text(tr("Capturer tout le morceau ?")) },
                        text = {
                            Text(
                                (
                                    if (bars == 1) tr("Le son du pad « %s » sera remplacé par l'enregistrement de tout ce qui joue sur une mesure : la batterie, l'Acid 303, les synthés.", padName(project, lane))
                                    else tr("Le son du pad « %s » sera remplacé par l'enregistrement de tout ce qui joue sur %d mesures : la batterie, l'Acid 303, les synthés.", padName(project, lane), bars)
                                ) + " " + tr("Pratique pour en faire une boucle. Pour garder ton son, choisis « Non » ; la flèche Annuler en haut le remet aussi."),
                            )
                        },
                        confirmButton = {
                            TextButton(onClick = { capture = 0; actions.dismissSampleError(); actions.resampleSong(bars) }, modifier = Modifier.testTag("resample_confirm")) {
                                Text(tr("Capturer"))
                            }
                        },
                        dismissButton = { TextButton(onClick = { capture = 0 }) { Text(tr("Non")) } },
                    )
                }
                if (sample != null) {
                    BackToKitSound(project, lane, actions)
                } else {
                    Text(
                        tr("Mets ton propre son sur ce pad : un fichier de l'appareil (MP3, WAV, FLAC, M4A…) ou le micro."),
                        style = MaterialTheme.typography.bodySmall,
                        color = Neon.TextSecondary,
                    )
                    // V2-120: this setting is on some pads only: the others say why.
                    Text(
                        tr("Pas de « Groupe d'étouffement » ici : ce réglage vient avec ton propre son."),
                        style = MaterialTheme.typography.bodySmall,
                        color = Neon.TextSecondary,
                        modifier = Modifier.testTag("choke_why"),
                    )
                }
            }
        }
    }
}

@Composable
private fun PadSampleControls(s: PadSample, seconds: Double, bpm: Double, edit: (String?, (PadSample) -> PadSample) -> Unit) {
    var advanced by rememberSaveable { mutableStateOf(false) }
    val chipColors = pillColors()
    LabeledSlider(tr("Début"), tr("%.2f s", s.start * seconds), s.start, 0f..1f) { v ->
        edit("start") { it.copy(start = minOf(v, it.end - 0.001f)) }
    }
    LabeledSlider(tr("Fin"), tr("%.2f s", s.end * seconds), s.end, 0f..1f) { v ->
        edit("end") { it.copy(end = maxOf(v, it.start + 0.001f)) }
    }
    val semis = s.pitch.roundToInt()
    LabeledSlider(tr("Hauteur"), if (semis == 0) tr("normale") else semitones(semis), s.pitch, -24f..24f) { v ->
        edit("pitch") { it.copy(pitch = v.roundToInt().toFloat()) }
    }
    val regionSeconds = seconds * (s.end - s.start)
    WithHelp(Glossary.FIT_TEMPO) {
        Text(
            if (s.fitBeats == 0) tr("Calé au tempo : non (le son garde sa vitesse)")
            else tr("Calé au tempo : %d temps à %d BPM, sans changer la hauteur", s.fitBeats, bpm.roundToInt()),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f, fill = false),
        )
    }
    Row(Modifier.fadingHorizontalScroll(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        val suggestion = PadSample.suggestBeats(regionSeconds, bpm)
        PadSample.FIT_BEATS.forEach { beats ->
            FilterChip(
                selected = s.fitBeats == beats,
                onClick = { edit(null) { it.copy(fitBeats = beats) } },
                label = { Text(if (beats == 0) tr("Non") else if (beats == suggestion) "$beats ★" else "$beats") },
                colors = chipColors,
                modifier = Modifier.testTag("fit_$beats"),
            )
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        FilterChip(selected = s.reverse, onClick = { edit(null) { it.copy(reverse = !it.reverse) } }, label = { Text(tr("À l'envers")) }, colors = chipColors)
        FilterChip(selected = s.loop, onClick = { edit(null) { it.copy(loop = !it.loop) } }, label = { Text(tr("En boucle")) }, colors = chipColors)
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = { advanced = !advanced }, modifier = Modifier.weight(1f, fill = false)) {
            Text(if (advanced) tr("Masquer l'enveloppe et les groupes") else tr("Enveloppe, volume, groupe d'étouffement"))
        }
        HelpDot(Glossary.ENVELOPE)
    }
    if (advanced) {
        LabeledSlider(tr("Volume"), percent((s.gain * 100).roundToInt()), s.gain, 0f..2f) { v -> edit("gain") { it.copy(gain = v) } }
        LabeledSlider(tr("Attaque"), ms(s.attack), s.attack, 0f..1f) { v -> edit("attack") { it.copy(attack = v) } }
        LabeledSlider(tr("Décroissance"), ms(s.decay), s.decay, 0f..2f) { v -> edit("decay") { it.copy(decay = v) } }
        LabeledSlider(tr("Maintien"), percent((s.sustain * 100).roundToInt()), s.sustain, 0f..1f) { v -> edit("sustain") { it.copy(sustain = v) } }
        // C18T-64, C18-rythme-346: the engine has no release for a looping sound (it never ends by itself).
        if (!s.loop) LabeledSlider(tr("Relâche"), ms(s.release), s.release, 0f..2f) { v -> edit("release") { it.copy(release = v) } }
        Text(tr("Groupe d'étouffement : un coup coupe les autres pads du même groupe (charleston ouvert/fermé)."),
            style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            (0..PadSample.CHOKE_GROUPS).forEach { g ->
                FilterChip(
                    selected = s.choke == g,
                    onClick = { edit(null) { it.copy(choke = g) } },
                    label = { Text(if (g == 0) tr("Aucun") else "$g") },
                    colors = chipColors,
                )
            }
        }
    }
}

/** Tour 6 lot 1 (R21): a pad's place said in words (« Gauche 30 », « Droite 45 », « Centre »), as its sheet says it. */
internal fun panSaid(pan: Float): String = when {
    pan < -0.05f -> tr("Gauche %d", (-pan * 100).roundToInt())
    pan > 0.05f -> tr("Droite %d", (pan * 100).roundToInt())
    else -> tr("Centre")
}

internal fun panLabel(pan: Float): String = when {
    pan < -0.05f -> tr("G %d", (-pan * 100).roundToInt())
    pan > 0.05f -> tr("D %d", (pan * 100).roundToInt())
    else -> tr("Centre")
}

/** [style] held to a grid's cell: two numbers, one over the other, stay apart in the largest type. */
@Composable
private fun cellSized(style: androidx.compose.ui.text.TextStyle): androidx.compose.ui.text.TextStyle {
    val cap = with(androidx.compose.ui.platform.LocalDensity.current) { 13.dp.toSp() }
    return if (style.fontSize.value > cap.value) style.copy(fontSize = cap, lineHeight = cap) else style
}

/**
 * Lot REP-TUTO-3: the number of a grid's cell in its top left corner while a tutorial runs, never larger than the cell
 * can hold. TUTOA-20: with [startMark] (Arabic in large type, no room for « 1 → » over the grid) the first says it.
 */
@Composable
private fun CellNumber(index: Int, startMark: Boolean, onHit: Boolean, dotted: Boolean, modifier: Modifier) {
    val start = startMark && index == 0
    Text(
        if (start) "1 →" else "${index + 1}",
        style = cellSized(MaterialTheme.typography.labelSmall).copy(textDirection = androidx.compose.ui.text.style.TextDirection.Ltr),
        fontWeight = if (start) FontWeight.Bold else null,
        // Packet 47: strokes this thin lose half their contrast on the screen, the secondary grey fell under 4.5:1.
        color = Neon.TextPrimary,
        maxLines = 1, softWrap = false,
        modifier = modifier.padding(start = 4.dp, top = 5.dp)
            // Its own dark backing over a hit, as the pan and pitch mark, and over a dotted cell (its colour, its amber ring).
            .then(if (onHit || dotted) Modifier.background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp)) else Modifier)
            .padding(horizontal = 2.dp),
    )
}

/**
 * A triplet's hits as small marks: [hit]'s [Hit.repeats] spread evenly over its [Hit.span] cells,
 * those falling in the cell [index] of them (0 = its own) drawn there, dark over the hit's colour.
 */
@Composable
private fun TripletMarks(hit: com.pocketstudio.model.Hit, index: Int, modifier: Modifier) {
    val n = hit.repeats.coerceAtLeast(1)
    val m = hit.span.coerceAtLeast(1)
    androidx.compose.foundation.Canvas(modifier.testTag("triplet_marks")) {
        val w = 3.dp.toPx()
        val inset = 3.dp.toPx()
        for (k in 0 until n) {
            val pos = k * m.toFloat() / n - index
            if (pos < 0f || pos >= 1f) continue
            val x = inset + pos * (size.width - 2 * inset - w)
            // Dark with a light edge: readable over the hit's colour and over the empty top of a soft hit.
            val edge = 1.dp.toPx()
            drawRoundRect(
                Color.White.copy(alpha = 0.85f), topLeft = androidx.compose.ui.geometry.Offset(x - edge, size.height * 0.28f - edge),
                size = androidx.compose.ui.geometry.Size(w + 2 * edge, size.height * 0.44f + 2 * edge),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(w, w),
            )
            drawRoundRect(
                Color(0xFF1E2023), topLeft = androidx.compose.ui.geometry.Offset(x, size.height * 0.28f),
                size = androidx.compose.ui.geometry.Size(w, size.height * 0.44f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(w / 2, w / 2),
            )
        }
    }
}

/** Whether a hit of this pad is ever played: inside the loop it really turns on, its own when it has one (C18T-63). */
private fun com.pocketstudio.model.DrumLane.isHeard(patternSteps: Int): Boolean {
    val loop = loopSteps(patternSteps)
    return hits.keys.any { it < loop }
}

/** What TalkBack says of a step: empty, or a hit with its force and its repeats. */
internal fun stepState(hit: com.pocketstudio.model.Hit?): String {
    if (hit == null) return tr("vide")
    val force = tr("coup, force %d %%", (hit.velocity * 100).roundToInt())
    return when {
        hit.isSpread -> force + ", " + tr("triolet, %1\$d coups sur %2\$d cases", hit.repeats, hit.span)
        hit.repeats > 1 -> force + ", " + tr("%d répétitions", hit.repeats)
        else -> force
    } + (hit.chance.takeIf { it < 100 }?.let { ", " + tr("Chance de jouer") + " " + percent(it) } ?: "")
}

private fun panShort(pan: Float) = if (pan < 0f) tr("G") else tr("D")

/** A pad's sound being worked on: what is done, and « Annuler » when it can stop. */
@Composable
private fun TaskBusy(task: SampleTask.Busy, color: Color, actions: RhythmActions) =
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = color)
        Text(task.message, modifier = Modifier.weight(1f))
        if (task.cancellable) {
            TextButton(onClick = actions.cancelResample, modifier = Modifier.testTag("resample_cancel")) { Text(tr("Annuler")) }
        }
    }

/** A pad's sound that could not be read or recorded: why. */
@Composable
private fun TaskFailed(task: SampleTask.Failed) = Text(task.message, color = Neon.RedText, style = MaterialTheme.typography.bodySmall)

private fun semitones(n: Int) = when {
    n == 0 -> "0"
    n > 0 -> trCount(n, "+%d demi-ton", "+%d demi-tons")
    else -> trCount(-n, "%d demi-ton", "%d demi-tons", n)
}

private fun ms(seconds: Float) =
    if (seconds < 1f) "${(seconds * 1000).roundToInt()} ms" else tr("%.2f s", seconds)

/**
 * A pan's name, its value (« G 30 », « Centre ») and the [com.pocketstudio.ui.PanSlider] (tenths,
 * safe at the screen's edge, two touches = centre).
 */
@Composable
internal fun PanRow(label: String, pan: Float, onChange: (Float) -> Unit, onEnd: () -> Unit = {}, tag: String? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Text(panLabel(pan), style = MonoStyle, color = Neon.Cyan)
    }
    com.pocketstudio.ui.PanSlider(
        pan, onChange, step = 0.1f, onGestureEnd = onEnd, modifier = if (tag != null) Modifier.testTag(tag) else Modifier,
        label = label, stateLabel = ::panLabel,
    )
}

@Composable
private fun LabeledSlider(
    label: String,
    value: String,
    v: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int = 0,
    modifier: Modifier = Modifier,
    onChange: (Float) -> Unit,
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MonoStyle, color = Neon.Cyan)
    }
    ProSlider(value = v.coerceIn(range), onValueChange = onChange, valueRange = range, steps = steps, label = label, valueText = value, modifier = modifier)
}

@Composable
private fun SlicerPanel(s: SlicerUi, info: SampleInfo, lane: Int, color: Color, actions: RhythmActions) {
    val chipColors = pillColors()
    Text(tr("Découpe"), style = MaterialTheme.typography.titleMedium)
    Waveform(info.peaks, color, markers = s.markers, markerColor = Neon.TextPrimary, onTapIn = actions.toggleSliceMarker,
        modifier = Modifier.testTag("slicer_wave"))
    Text(tr("Touche la forme d'onde pour ajouter ou retirer une coupe. Pince pour zoomer."),
        style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SliceMode.entries.forEach { m ->
            FilterChip(selected = s.mode == m, onClick = { actions.setSliceMode(m) }, label = { Text(m.label) }, colors = chipColors)
        }
    }
    when (s.mode) {
        SliceMode.Attacks -> LabeledSlider(
            tr("Sensibilité"),
            if (s.busy) "…" else percent((s.sensitivity * 100).roundToInt()),
            s.sensitivity, 0f..1f,
        ) { actions.setSliceSensitivity(it) }
        SliceMode.Grid -> FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Slicer.GRIDS.forEach { n ->
                FilterChip(selected = s.grid == n, onClick = { actions.setSliceGrid(n) }, label = { Text("$n") }, colors = chipColors)
            }
        }
    }
    val count = minOf(s.markers.size, DrumKitInfo.names.size - lane)
    Text(
        when {
            count > 1 -> tr("%d tranches → pads %d à %d (Annuler possible)", count, lane + 1, lane + count)
            // C18T-64, C18-rythme-70: the last pad has its cuts, not the pads for them.
            s.markers.size > 1 -> tr("C'est le dernier pad : il n'y en a plus après lui pour les autres tranches. Mets ce son sur un autre pad pour le découper.")
            else -> tr("Une seule tranche : ajoute des coupes.")
        },
        style = MaterialTheme.typography.bodyMedium,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = actions.closeSlicer, modifier = Modifier.weight(1f)) { Text(tr("Fermer")) }
        Button(
            onClick = actions.applySlices,
            enabled = count > 1 && !s.busy,
            modifier = Modifier.weight(1f).testTag("apply_slices"),
        ) { Text(tr("Sur les pads")) }
    }
}

/**
 * The step of the drums' own line that is heard (C18T-N12): [LiveUi.absoluteStep] counts from the part's start, while drums
 * that carry on (a cut, « Fill à la fin ») or were launched on their own started elsewhere, as the live grid says. A pad on
 * its own loop goes round from there. [LiveUi.currentStep] is the drums' own already.
 */
private fun drumsHeardStep(live: LiveUi): Int {
    val engine = com.pocketstudio.engine.NativeEngine
    if (live.absoluteStep < 0 || !engine.isAvailable) return live.absoluteStep
    val transport = engine.transportStep()
    val step = if (live.songStep >= 0) engine.songStep() else engine.absoluteStep()
    if (transport < 0 || step < 0) return live.absoluteStep
    val states = IntArray(com.pocketstudio.engine.NativeEngine.SLOTS * 3).also { engine.slotStates(it) }
    val now = (if (live.songStep >= 0) live.songStep else live.absoluteStep) + transport - step
    return (now - states[com.pocketstudio.model.LiveSlots.DRUMS * 3 + 2]).takeIf { it >= 0 } ?: live.absoluteStep
}

/**
 * Every pad's steps for one bar: rows of pads, tap a cell to add or remove a hit. [absoluteStep] (-1: not playing) places
 * the playhead of the pads looping on their own; [hold] keeps the bar shown in sight when a cell is touched.
 */
@Composable
internal fun AllPadsGrid(
    project: Project, bar: Int, currentStep: Int, actions: RhythmActions, absoluteStep: Int = -1, hold: () -> Unit = {},
    modifier: Modifier = Modifier,
) = com.pocketstudio.ui.LeftToRight {
    val latestActions by rememberUpdatedState(actions)
    val latestHold by rememberUpdatedState(hold)
    // Fingers painting now, all rows together: their strokes end as one undo step, when the last one lifts.
    val strokes = remember { IntArray(1) }
    val latestLanes by rememberUpdatedState(project.drums.lanes)
    val loopSteps by rememberUpdatedState(project.drums.steps)
    // C18T-36, V1-253: the rows touch, each cell taking its share of the gaps: no spot between two cells does nothing.
    Column(modifier = modifier.testTag("all_pads_grid")) {
        // Tour 11, lot R, N3: the tutorial's crosses on this bar said over all the pads (the pad's own line is not here).
        val crosses = com.pocketstudio.app.tuto.TutoHints.erase.orEmpty().entries.sumOf { (lane, steps) ->
            steps.count { it / project.stepsPerBar == bar && project.drums.lanes.getOrNull(lane)?.hits?.get(it) != null }
        }
        val tutoLoud = com.pocketstudio.app.tuto.tutoLoudHits(project)
        project.drums.lanes.forEachIndexed { lane, l ->
            val color = DrumKitInfo.colors[lane]
            // Tour 8 (control seat d, ch.3 in « Tous les pads »): the dotted cell to touch first ringed here too.
            val ringStep = com.pocketstudio.app.tuto.TutoHints.cells?.let { (hl, cells) ->
                if (hl != lane) null
                else com.pocketstudio.model.tuto.TutoPlay.ringed(
                    cells, cells.filter { l.hits[it] != null || l.covering(it) != null }.toSet(), bar * project.stepsPerBar, (bar + 1) * project.stepsPerBar,
                )
            }
            val rowName = padName(project, lane)
            val laneLoop = l.loopSteps(project.drums.steps)
            // The step this pad plays now, on its own loop when it has one (as on the pad's own grid).
            val laneStep = if (laneLoop == project.drums.steps) currentStep else if (absoluteStep >= 0) absoluteStep % laneLoop else -1
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                // C18-langues-20: whole, on two close lines when it must (« Charley ouvert »).
                Box(Modifier.width(72.dp).height(ALL_PADS_ROW), contentAlignment = Alignment.CenterStart) {
                    com.pocketstudio.ui.WholeWordsText(rowName, style = MaterialTheme.typography.labelSmall.copy(lineHeight = 1.1.em), maxLines = 2,
                        color = if (l.isHeard(project.drums.steps)) Neon.TextPrimary else Neon.TextSecondary)
                }
                // AC-7 (tour 14 acidcore, gêne 7): a finger drawn along a row paints its pad's cells (or erases them,
                // when the first cell had a hit), as on the pad's own grid; one undo step per stroke.
                Row(Modifier.weight(1f).testTag("all_pads_cells_$lane")
                    .pointerInput(lane, bar, project.stepsPerBar) {
                        val per = project.stepsPerBar
                        fun cellAt(at: androidx.compose.ui.geometry.Offset): Int? {
                            if (size.width <= 0) return null
                            val col = (at.x / size.width * per).toInt().coerceIn(0, per - 1)
                            return (bar * per + col).takeIf { it < loopSteps }
                        }
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val drag = awaitHorizontalTouchSlopOrCancellation(down.id) { change, _ -> change.consume() }
                                ?: return@awaitEachGesture
                            val first = cellAt(down.position)
                            val on = first == null || latestLanes.getOrNull(lane)?.hits?.get(first) == null
                            latestHold()
                            // The row's pad becomes the selected one, before every cell: paintStep paints the selected pad,
                            // and a finger on another row may have taken it since.
                            fun paintHere(step: Int) {
                                latestActions.selectPad(lane)
                                latestActions.paintStep(step, on)
                            }
                            var last = first
                            strokes[0]++
                            try {
                                paintHere(first ?: NO_CELL)
                                fun paint(at: androidx.compose.ui.geometry.Offset) {
                                    val step = cellAt(at)
                                    if (step != null && step != last) {
                                        last = step
                                        paintHere(step)
                                    }
                                }
                                paint(drag.position)
                                horizontalDrag(drag.id) { change ->
                                    paint(change.position)
                                    change.consume()
                                }
                            } finally {
                                if (--strokes[0] == 0) latestActions.paintEnd()
                            }
                        }
                    },
                ) {
                for (col in 0 until project.stepsPerBar) {
                    val step = bar * project.stepsPerBar + col
                    val hit = l.hits[step]
                    val owner = if (hit == null) l.covering(step) else null
                    // n° 25: only a hit (or the triplet over the cell) lights under the playhead; an empty cell never moves.
                    val sounds = step == laneStep && (hit != null || owner != null)
                    val light = com.pocketstudio.ui.rememberPadLight()
                    Box(
                        Modifier.weight(1f).height(ALL_PADS_ROW)
                            // C18T-65, S08: past the loop, a hit would be put where nothing plays.
                            .clickable(enabled = step < project.drums.steps) {
                                hold()
                                actions.toggleHit(lane, step)
                            }
                            // Round 3, n° 37: each cell named (its pad, its step) and on or off, as the step grid's cells.
                            .semantics {
                                contentDescription = rowName + ", " + tr("Pas %d", col + 1)
                                selected = hit != null
                                // Lot RYTHME-3, SONS-18: « vide » or the hit, said as on the pad's own grid.
                                // A cell a triplet covers is the triplet's, and a hit past the pad's loop never plays (C18T-63).
                                stateDescription = (if (owner != null) tr("dans le triolet") else stepState(hit)) +
                                    if ((hit != null || owner != null) && (owner ?: step) >= laneLoop) ", " + tr("hors de la boucle, ne joue pas") else ""
                            }
                            .testTag("cell_${lane}_$step")
                            .padding(1.dp).clip(RoundedCornerShape(3.dp))
                            .background(if (hit != null) color.copy(alpha = 0.35f + 0.65f * hit.velocity) else if (col % 4 == 0) Neon.SurfaceHigh else Neon.Surface)
                            .padLight(light, color, playing = sounds, corner = 3.dp)
                            .border(if (sounds) 2.dp else 0.5.dp, if (sounds) Neon.TextPrimary else Neon.Outline, RoundedCornerShape(3.dp)),
                    ) {
                        // Tour 8 (seat c in ko, ch.12): the tutorial's marks here too, as on the pad's own grid.
                        // F140: a cell a roll covers is played already, no mark on it (as on the pad's own grid).
                        if (hit == null && owner == null && com.pocketstudio.app.tuto.TutoHints.cells?.let { (hl, cells) -> hl == lane && step in cells } == true) {
                            com.pocketstudio.app.tuto.TutoHintCell(color, ring = step == ringStep)
                        }
                        if (hit != null && com.pocketstudio.app.tuto.TutoHints.erase?.get(lane)?.contains(step) == true) {
                            com.pocketstudio.app.tuto.TutoEraseCell()
                        } else if (hit != null && step in tutoLoud[lane].orEmpty()) com.pocketstudio.app.tuto.TutoSoftenCell()
                    }
                }
                }
            }
        }
        // V2-100: under the rows: a cell put by mistake never moves them.
        if (crosses > 0) TutoCrossesSaid(crosses, order = true)
    }
}

/** How far a pad's name may shrink to keep its words whole ([com.pocketstudio.ui.WholeWordsText]'s floor is 0.72). */
// Tour 5, lot « langues »: half its size at most (« Händeklatschen » on a 360 dp phone), only when a word would break.
private const val PAD_NAME_MIN_SCALE = 0.5f

/**
 * A card's head with a chip at its end, side by side while the head holds beside the chip on two lines at most with
 * no word broken; else the chip goes under the head (tour 9, seen at 130 and 200 %: « Tous les pads » kept its width
 * and squeezed « Pas : Kick » into a column of one word per line). Lot CAPTURES-SUITE, S4: a head of two lines keeps
 * the chip beside it, so the card does not grow by a line and push « Décalage / Effacer » half under the Guide bar.
 */
@Composable
private fun HeadBesideChip(head: @Composable () -> Unit, chip: @Composable () -> Unit) {
    androidx.compose.ui.layout.Layout(contents = listOf(head, chip)) { (heads, chips), constraints ->
        val gap = 8.dp.roundToPx()
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val chipPlaced = chips.first().measure(loose)
        val headMeasurable = heads.first()
        val inf = androidx.compose.ui.unit.Constraints.Infinity
        val avail = constraints.maxWidth - gap - chipPlaced.width
        val oneLine = headMeasurable.maxIntrinsicWidth(inf) <= avail
        val twoLinesWhole = avail > 0 && headMeasurable.minIntrinsicWidth(inf) <= avail &&
            headMeasurable.maxIntrinsicHeight(avail) <= 2 * headMeasurable.maxIntrinsicHeight(inf) + 1
        val beside = oneLine || twoLinesWhole
        if (beside) {
            val headPlaced = headMeasurable.measure(loose.copy(minWidth = constraints.maxWidth - gap - chipPlaced.width, maxWidth = constraints.maxWidth - gap - chipPlaced.width))
            val height = maxOf(headPlaced.height, chipPlaced.height)
            layout(constraints.maxWidth, height) {
                headPlaced.placeRelative(0, (height - headPlaced.height) / 2)
                chipPlaced.placeRelative(constraints.maxWidth - chipPlaced.width, (height - chipPlaced.height) / 2)
            }
        } else {
            val headPlaced = headMeasurable.measure(loose.copy(minWidth = constraints.maxWidth))
            layout(constraints.maxWidth, headPlaced.height + chipPlaced.height) {
                headPlaced.placeRelative(0, 0)
                chipPlaced.placeRelative(0, headPlaced.height)
            }
        }
    }
}

/**
 * Tour 11, lot R, N3: « 1 coup en trop ici (barré) », the tutorial's crosses on the grid shown said in words, beside the
 * pad's line of dotted cells. Lot RYTHME-3, TUTOB-34: on « Tous les pads », where no pad's line says the step,
 * [order] says it as the step's order, « Efface 1 coup ici (croix rouge) », not « en trop (barré) » like a fault.
 */
@Composable
private fun TutoCrossesSaid(count: Int, order: Boolean = false) {
    Text(
        // Paquet 14: the step's order, then « barré » as the crossed cells say it (T11RTutoCrossSaidTest).
        if (order) com.pocketstudio.app.tuto.tutoNotesStray(count) + " · " + tr("barré : à enlever")
        else trCount(count, "%d coup en trop ici (barré)", "%d coups en trop ici (barrés)"),
        style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Neon.Amber,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 2.dp).testTag("tuto_crosses_said"),
    )
}
