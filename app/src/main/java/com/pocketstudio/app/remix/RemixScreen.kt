@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.pocketstudio.app.remix

import com.pocketstudio.ui.named
import com.pocketstudio.ui.ScaledAlertDialog

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import com.pocketstudio.app.help.Glossary
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.remember
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.drawText
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.sp
import androidx.compose.material3.FilterChip
import com.pocketstudio.ui.ProSlider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.height
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import com.pocketstudio.app.rhythm.StemOverview
import com.pocketstudio.app.rhythm.lastStartBar
import com.pocketstudio.model.Remix
import com.pocketstudio.ui.MonoStyle
import com.pocketstudio.separation.Demucs
import com.pocketstudio.ui.NeonCard
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.pillColors
import com.pocketstudio.ui.SectionLabel
import kotlin.math.roundToInt
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.i18n.trCount
import com.pocketstudio.model.i18n.inSentence

class RemixUi(
    val modelInstalled: Boolean,
    val state: SeparationState,
    val sets: List<StemSet>,
    /** The song whose stems are being listened to together, if any. */
    val preview: StemPreview? = null,
    /** The song played along with the project (setId null = none). */
    val remix: Remix = Remix(),
    val remixLoading: Boolean = false,
    /** The song is being fitted to the project's tempo. */
    val stretching: Boolean = false,
    val transportPlaying: Boolean = false,
    val projectBpm: Double = 120.0,
    /** What the last « → Pad » is doing or why it failed. */
    val padTask: String? = null,
    /** Waveforms of the stems in the project, and where the playhead is (-1 = stopped). */
    val overview: StemOverview? = null,
    val position: Long = -1,
    /** Why this device cannot separate a song (not enough memory), said before any download. */
    val memoryProblem: String? = null,
    /** [memoryProblem] is the device's size: checking again would change nothing. */
    val memoryNever: Boolean = false,
    /** The project's song, where the song's voice can come in (null: the project has no song). */
    val plan: SongPlan? = null,
    /** Sixteenths the song lasts as the project plays it (0: not known yet). */
    val songSteps: Int = 0,
    /** Bars « → Pad » and « → Live » copy. */
    val padBars: Int = 1,
    /** The last cut of the song put on a pad, with its pad's sound (to trim it). */
    val cut: RemixCutUi? = null,
    /** Every pad is used: « → Pad » asks before covering pad [PadAsk.lane]. */
    val padAsk: PadAsk? = null,
    /** Remix testers (Mehdi): the project's key (« Fa mineur »), shown next to the song's; null: none. */
    val projectKey: String? = null,
    /** The stem board of the song in the project (null: its stems are not loaded yet). */
    val board: StemBoardUi? = null,
    /**
     * Opened from « Que veux-tu faire ? », outside any project (owner, 2026-10-29): no « Dans le
     * projet », and each song's button asks where it goes ([RemixActions.useSong]).
     */
    val home: Boolean = false,
)

/**
 * The project's song for the voice's placement: each part's name and length in sixteenths, the bar's
 * length, and the places the voice can come in on (the first part of each name).
 */
class SongPlan(val parts: List<Pair<String, Int>>, val stepsPerBar: Int, val places: List<com.pocketstudio.model.RemixVoice.Place>) {
    val steps: Int get() = parts.sumOf { it.second }

    /** The part playing on song step [step], or -1 past the end. */
    fun partAt(step: Int): Int {
        var at = 0
        parts.forEachIndexed { i, (_, n) ->
            if (step < at + n) return i
            at += n
        }
        return -1
    }

    /** The song step part [index] starts on. */
    fun startOf(index: Int): Int = parts.take(index.coerceIn(0, parts.size)).sumOf { it.second }
}

/** The last cut on a pad: its pad, what is said of it, its sound and the sound's length (seconds) and outline. */
class RemixCutUi(val lane: Int, val message: String, val sample: com.pocketstudio.model.PadSample?, val seconds: Double, val peaks: FloatArray)

/** « → Pad » with no pad free: pad [lane] (named [name]) proposed; [names]: the 16 pads' names, for the picker. */
class PadAsk(val lane: Int, val name: String, val names: List<String> = emptyList())

class RemixActions(
    val downloadModel: () -> Unit = {},
    val pickSong: () -> Unit = {},
    val cancel: () -> Unit = {},
    val dismiss: () -> Unit = {},
    /** Starts again the separation Android stopped ([SeparationState.Interrupted]). */
    val retry: () -> Unit = {},
    /** Listening: all four stems of a song together, apart from the project. */
    val playAll: (StemSet) -> Unit = {},
    /** Listening: one stem on or off, the others keep playing. */
    val toggleStem: (StemSet, Int) -> Unit = { _, _ -> },
    val pause: () -> Unit = {},
    val delete: (StemSet) -> Unit = {},
    /** The project plays the song along, at its tempo and in its key (from home: « Autres choix… », where it goes). */
    val useSong: (StemSet) -> Unit = {},
    /** Chantier 10 (G16), the home's Remix: « Faire un morceau avec cette chanson », the recommended way at once. */
    val buildSong: (StemSet) -> Unit = {},
    /**
     * Audit ultra round 1, n° 1: « Découper ce que je veux » on a song's card: its cut screen opens.
     * A8 (audit remix 1215): a song that is not the project's is cut apart, the project untouched.
     */
    val cutSong: (StemSet) -> Unit = {},
    /** A8: the cut screen closed (a song cut apart lets go of its board). */
    val cutClosed: () -> Unit = {},
    val clearRemix: () -> Unit = {},
    val togglePlay: () -> Unit = {},
    val setStartBar: (Int) -> Unit = {},
    val setStemVolume: (Int, Float) -> Unit = { _, _ -> },
    val toggleStemMute: (Int) -> Unit = {},
    val toggleStemSolo: (Int) -> Unit = {},
    val stemToPad: (Int, Int) -> Unit = { _, _ -> },
    /** [bars] bars of a stem onto the first free live pad (Morceau tab). */
    val stemToLive: (Int, Int) -> Unit = { _, _ -> },
    /** The song follows the project's tempo (stretched, pitch kept). */
    val setFollowTempo: (Boolean) -> Unit = {},
    /** Touching a waveform: start the remix at that bar (fraction 0..1 of the song). */
    val setStartAt: (Float) -> Unit = {},
    /** Reads the free memory again. */
    val checkMemory: () -> Unit = {},
    /** The song comes in on this song step of the project (a sixteenth from its start). */
    val setAt: (Int) -> Unit = {},
    val setPadBars: (Int) -> Unit = {},
    /** « Découper la voix en phrases »: each phrase on a free pad. */
    val splitVoice: () -> Unit = {},
    /** Step 5d: the drums stem as a kit on the pads; the bass stem as notes (true: on the Acid 303). */
    val drumsToKit: () -> Unit = {},
    val bassToNotes: (Boolean) -> Unit = {},
    /** Step 7f: « Rejouer la voix en notes ». */
    val voiceToNotes: () -> Unit = {},
    /** The question of [RemixUi.padAsk]: the pad picked (its sound covered), or not. */
    val confirmPad: (Int) -> Unit = {},
    val dismissPadAsk: () -> Unit = {},
    /** The last cut's start, end, fades (a key per drag: one undo step). */
    val editCut: (String?, (com.pocketstudio.model.PadSample) -> com.pocketstudio.model.PadSample) -> Unit = { _, _ -> },
    val playCut: () -> Unit = {},
    /** The effects box of the remix's strip (the live pads play there too); null: no button. */
    val effects: (() -> Unit)? = null,
    /** What the stem board's buttons do (« Écouter », « → Pad »…). */
    val board: StemBoardActions = NoStemBoardActions,
    /** Remix audit 1215, P8: « Voir » after « Sur une piste »: the song, where the piece went. */
    val seeSong: () -> Unit = {},
    /** Remix audit 1215, W8: « Aller aux pads » / « Aller au Live » after a piece left the workshop: the Live. */
    val openLive: () -> Unit = {},
    /** V1-120: « Voir » after a piece put on a drum pad from the cut: the kit's pads. */
    val openDrums: () -> Unit = {},
)

/**
 * Lot D: « Découper la chanson » ([cut]) and, on an expanded width, the project's [structure]
 * beside it (the pieces cut on the left, the song they go into on the right); alone otherwise.
 */
/**
 * Lot REMIX-BANC-V36 (rest of CODE-REMIX): [content] once [store]'s shelf is read behind, a spinner until then (the
 * cut screen opens its song's cuts from the shelf: asked before the read, it read the phone on the screen's thread).
 */
@Composable
internal fun WhenShelfRead(store: CutShelfStore?, content: @Composable () -> Unit) {
    val read = store?.read?.collectAsState()
    if (store != null && read?.value == null) ShelfLoading() else content()
}

@Composable
internal fun ShelfLoading() {
    androidx.compose.foundation.layout.Box(Modifier.fillMaxSize().testTag("shelf_loading"), contentAlignment = Alignment.Center) {
        androidx.compose.material3.CircularProgressIndicator(color = Neon.Cyan)
    }
}

@Composable
internal fun CutWithStructure(structure: (@Composable () -> Unit)?, onRoom: (androidx.compose.ui.unit.Dp) -> Unit = {}, cut: @Composable () -> Unit) {
    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxSize()) {
        val room = maxHeight
        androidx.compose.runtime.LaunchedEffect(room) { onRoom(room) }
        val side = (maxWidth * 0.4f).coerceIn(360.dp, 560.dp)
        if (structure != null && com.pocketstudio.ui.sideBySide(maxWidth, maxHeight + 120.dp)) {
            androidx.compose.foundation.layout.Row(Modifier.fillMaxSize().testTag("cut_side_by_side")) {
                androidx.compose.foundation.layout.Box(Modifier.weight(1f).fillMaxHeight()) { cut() }
                androidx.compose.foundation.layout.Box(Modifier.width(side).fillMaxHeight().testTag("cut_structure")) { structure() }
            }
        } else {
            cut()
        }
    }
}

/** Remix: split a song into drums, bass, other and vocals, then listen to each part. */
/**
 * Lot REMIX-FABLE-V376 (D5): « Découper la chanson » is open in the Remix page. On a 780 dp phone it had 372 dp under the
 * studio's bars, and its curve, its tools and its pieces shared a 22 dp slot: while it is open the studio's top bar and
 * « Reprendre le tuto » give it their room (the cut has its own ▶ and its « ← »). Kept here, read by AppRoot without a
 * capture: AppRoot's body sits at the JVM's method size limit. The workshop (« L'atelier ») takes the same room: under
 * the bars its dock left the list of pieces no height at all, and a piece just put away could not be seen.
 */
private val tallPages = androidx.compose.runtime.mutableIntStateOf(0)
internal val cutOnScreen: androidx.compose.runtime.State<Boolean> = androidx.compose.runtime.derivedStateOf { tallPages.intValue > 0 }

/**
 * One tall page (the cut, the workshop) is on screen for as long as this is composed. The cut: only on a phone shorter
 * than the reference one (852 dp); there it fits under the bars and its curve stays under the left thumb (CutLeftThumbD2Test,
 * CutF20bThumbTest, RemixLeftThumbSeatTest), taking the bars' room would lift it out of the thumb's reach. The workshop:
 * [always], its list of pieces has no height under the bars on the reference phone either.
 */
@Composable
private fun TallPage(always: Boolean = false) {
    if (!always && androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp >= TALL_PAGE_BELOW_DP) return
    androidx.compose.runtime.DisposableEffect(Unit) { tallPages.intValue++; onDispose { tallPages.intValue-- } }
}

private const val TALL_PAGE_BELOW_DP = 852

/** Under this height the cut cannot show its curve, its tools and a piece over its fixed rows: it takes the bars' room. */
private const val CUT_NEEDS_DP = 470

@Composable
fun RemixScreen(
    ui: RemixUi,
    actions: RemixActions,
    /** Lot D: the project's Structure, beside the cut screen on an expanded width (null: never). */
    structure: (@Composable () -> Unit)? = null,
    /** Audit ultra round 1, n° 3: a song whose cut screen was asked for elsewhere (the library), handled once ([cutAskHandled]). */
    cutAsked: String? = null,
    cutAskHandled: () -> Unit = {},
) {
    // The stem board takes the whole page while it is open (« ← » or Back closes it).
    // Remix audit 1215, P7: a mode switch draws the whole studio again in the same frame (AppRoot's key(simple)), and
    // the saved state comes back empty there; the board's own memory (as long as the remix) brings both back.
    var boardOpen by rememberSaveable { mutableStateOf(CutVisits.boardOpen(actions.board)) }
    // Lot C (n° 24): « Découper la chanson », the same way (it replaces the board for cutting pieces).
    var cutOpen by rememberSaveable { mutableStateOf(CutVisits.cutOpen(actions.board)) }
    androidx.compose.runtime.SideEffect { CutVisits.keepOpen(actions.board, boardOpen, cutOpen) }
    // Audit ultra round 2, n° 31: « Choisir une chanson » with no model started its 174 MB download unasked.
    // Asked first, with its size and whether the phone is on Wi-Fi; the download button asks on mobile data only.
    var modelAsk by rememberSaveable { mutableStateOf<String?>(null) }
    // Remix audit 1215, W1/W3: the workshop (every piece cut, song by song) takes the whole page; « ← » or Back
    // closes it. The value is the song shown open ("": the one cut last).
    var workshopOpen by rememberSaveable { mutableStateOf<String?>(null) }
    // T17-106: the workshop belongs to the project it was opened in: another song made or opened does not start on it.
    val projectNow = com.pocketstudio.app.projects.CurrentProject.get(androidx.compose.ui.platform.LocalContext.current)
    var workshopIn by rememberSaveable { mutableStateOf(projectNow) }
    // Audit ultra round 1, n° 1 (above the workshop: its « Retoucher dans la chanson › » goes through it too): a card's « Découper ce que je veux »: the cut screen opens once the song's stems are in.
    var cutFor by rememberSaveable { mutableStateOf<String?>(null) }
    androidx.compose.runtime.LaunchedEffect(cutFor, ui.board?.setId) {
        if (cutFor != null && ui.board?.setId == cutFor) {
            cutFor = null
            cutOpen = true
        }
    }
    // C18-remix-132: « Mes projets » or « Que veux-tu faire ? » came over the studio during a cut: the page comes back as
    // itself, and its « Découper la chanson » opens the project's own song.
    val cutLeft = remember {
        val left = !ui.home && CutLeft.take() && cutOpen
        if (left) { cutOpen = false; boardOpen = false; cutFor = null }
        left
    }
    val cutSong: (StemSet) -> Unit = { set ->
        if (ui.board?.setId == set.id) {
            cutOpen = true
            // S-33-4: another song asked for just before is still loading: nobody waits for it, it does not come into this cut.
            if (cutFor != null && cutFor != set.id) {
                cutFor = null
                if (ui.remix.setId == set.id) actions.cutClosed() else actions.cutSong(set)
            }
        } else {
            cutFor = set.id
            actions.cutSong(set)
        }
    }
    // Remix audit 1215, X5: the song whose cut was opened from a piece's sheet; the cut's « Retour » comes back to it.
    var cutBack by rememberSaveable { mutableStateOf<String?>(null) }
    // V1-036: the song whose cut was left for the workshop; the workshop's « Retour » comes back to that cut.
    var cutAgain by rememberSaveable { mutableStateOf<String?>(null) }
    // V1-036: the pieces ticked as that cut was left. Those the play head ticked are not saved with the project (CutModel).
    // S-33-4: as « start, end » in turn, saved with the song they are of: the phone turned loses none, no other song takes them.
    var cutTicks by rememberSaveable { mutableStateOf(longArrayOf()) }
    var cutTicksOf by rememberSaveable { mutableStateOf<String?>(null) }
    if (workshopIn != projectNow) {
        workshopOpen = null
        cutBack = null
        cutAgain = null
        cutTicksOf = null
        workshopIn = projectNow
    }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        if (cutLeft) cutBack = null
        // C18-rythme-322: a song cut apart stayed open after « Accueil », and its board opened in place of the project's
        // song. Closed as the page opens, once the cut has saved: never while a cut is open or asked for (N-77-1: the same
        // song asked for again after « Accueil » closed under its own cut, which then showed the project's song).
        if (cutAsked == null && (cutLeft || (!cutOpen && cutFor == null))) actions.cutClosed()
    }
    // V1-053: before the pages below, which take the whole screen and never reached it: the cut asked for goes over them.
    androidx.compose.runtime.LaunchedEffect(cutAsked) {
        val asked = cutAsked ?: return@LaunchedEffect
        val set = ui.sets.firstOrNull { it.id == asked }
        // The song asked for is gone: what « Accueil » left open is closed, as above.
        if (set == null) { if (cutLeft && !cutOpen) actions.cutClosed() } else {
            workshopOpen = null
            cutBack = null
            cutAgain = null
            cutTicksOf = null
            // Another song is on the board: neither its cut nor its board waits in front of the one asked for.
            // A library song's cut is closed for good: its board would stay in front of the project's own song.
            if (ui.board?.setId != asked) { cutOpen = false; boardOpen = false; actions.cutClosed() }
            cutSong(set)
        }
        cutAskHandled()
    }
    workshopOpen?.let { asked ->
        val project = ui.remix.setId.takeIf { !ui.home }
        TallPage(always = true)
        WorkshopScreen(
            actions.board, ui.sets,
            onClose = {
                workshopOpen = null
                cutAgain?.let { id -> if (ui.board?.setId == id) cutOpen = true else ui.sets.firstOrNull { it.id == id }?.let(cutSong) }
                cutAgain = null
            },
            first = asked.ifEmpty { null }, projectSong = project,
            openSong = if (ui.home) null else actions.board.router()?.openSong(),
            onCut = {
                workshopOpen = null
                cutAgain = null
                cutTicksOf = null
                when {
                    ui.board != null -> cutOpen = true
                    ui.sets.isEmpty() -> if (ui.modelInstalled) actions.pickSong() else modelAsk = MODEL_ASK_PICK
                }
            },
            // W12: a song a track plays keeps its stems (only its pieces leave the workshop).
            onDeleteSong = { id -> ui.sets.firstOrNull { it.id == id && it.usedBy.isEmpty() && id != project }?.let { actions.delete(it) } },
            // W8: the banner's way there (the live pads are in the Live).
            onGo = { if (it == Landing.Kind.TRACK) actions.seeSong() else actions.openLive() },
            // X5: the piece's bounds are moved where they were cut, on its own track, as « Un bout ».
            onRetouch = { setId, piece ->
                actions.board.cutShelf()?.retouch(setId, piece.id)
                CutVisits.keep(actions.board, setId, com.pocketstudio.model.AutoCut.Selection, piece.stem)
                workshopOpen = null
                cutAgain = null
                cutTicksOf = null
                cutBack = setId
                ui.sets.firstOrNull { it.id == setId }?.let(cutSong)
            },
        )
        return
    }
    if (cutOpen && ui.board != null) {
        val board = ui.board
        // Lot REMIX-SON-V377 (D4): on the reference phone the cut fits under the bars, until « Reprendre le tuto » takes
        // 52 dp more: 444 dp left its curve 2 dp. Squeezed once, it keeps the bars' room until it closes (no flicker).
        var squeezed by remember { mutableStateOf(false) }
        TallPage(always = squeezed)
        CutWithStructure(structure, onRoom = { if (it < CUT_NEEDS_DP.dp) squeezed = true }) { WhenShelfRead(remember(actions.board) { actions.board.cutShelf() }) {
            val cut = rememberCutModel(board, actions.board)
            androidx.compose.runtime.LaunchedEffect(cut) {
                if (cutTicksOf == board.setId) {
                    val pieces = cut.pieces.map { it.start to it.end }
                    cutTicks.toList().chunked(2) { (start, end) -> start to end }.filter { it in pieces }.forEach { cut.choosePieceAt(it.first) }
                }
                cutTicksOf = null
            }
            androidx.compose.runtime.CompositionLocalProvider(LocalPlayedPads provides remember(actions.board) { { actions.board.router()?.playedPads().orEmpty() } }) { CutScreen(
                board, actions.board,
                model = cut,
                onClose = { cutOpen = false; actions.cutClosed(); cutBack?.let { workshopOpen = it }; cutBack = null },
                onSee = actions.seeSong,
                onLive = actions.openLive,
                onDrums = actions.openDrums,
                onWorkshop = {
                    cutTicks = cut.chosen.mapNotNull { cut.pieces.getOrNull(it) }.flatMap { listOf(it.start, it.end) }.toLongArray()
                    cutTicksOf = board.setId
                    cutOpen = false
                    actions.cutClosed()
                    cutBack = null
                    cutAgain = board.setId
                    workshopOpen = board.setId
                },
            ) }
        } }
        return
    }
    if (boardOpen && ui.board != null) {
        val board = ui.board
        // Remix audit 1215, P6: the board's « Découper la chanson » opens the cut on the track looked at; the board
        // stays open under it, so the cut's « Retour » comes back to the board, not to the Remix page.
        // P7: the stretch chosen stays while the board is open (a mode switch, a visit to the cut and back).
        val made = rememberStemBoardView(board)
        val view = remember(made, actions.board) { CutVisits.boardView(actions.board, board.setId, made) }
        StemBoard(board, actions.board, view = view, onClose = {
            // C18-remix-34: the passage heard stops with the board, as its stop button leaves.
            if (actions.board.state.value.playing != null) actions.board.stop()
            CutVisits.dropBoardView(actions.board)
            boardOpen = false
        }, onSee = actions.seeSong, onLive = actions.openLive, onDrums = actions.openDrums, onCut = { stem ->
            if (stem >= 0) CutVisits.keep(actions.board, board.setId, CutVisits.last(actions.board, board.setId)?.first ?: com.pocketstudio.model.AutoCut.Selection, stem)
            cutOpen = true
        })
        return
    }
    // The song just separated is here, under the eyes: the home does not tell it again. Under the home (« Que veux-tu
    // faire ? » laid over this page, which stays composed) nobody saw it: said there; built afresh when the home goes.
    val root = androidx.compose.ui.platform.LocalView.current
    androidx.compose.runtime.LaunchedEffect(ui.state) {
        val done = ui.state as? SeparationState.Done ?: return@LaunchedEffect
        repeat(2) { androidx.compose.runtime.withFrameNanos {} }  // laid out first: the page's cards are composed at the layout
        if (!pageCovered(root)) SeparationProgressLink.seen(done)
    }
    val openBoard = { boardOpen = true }
    val openCut = { cutOpen = true }
    val context = androidx.compose.ui.platform.LocalContext.current
    val pick: () -> Unit = { if (ui.modelInstalled) actions.pickSong() else modelAsk = MODEL_ASK_PICK }
    // Lot F52, DIALOG-57: the download alone opens the song's choice once the model is in (not after a cancel or a failure).
    // 0: nothing asked; 1: download asked; 2: the download was seen under way (only a real download ends in the choice).
    var pickWhenReady by rememberSaveable { mutableStateOf(0) }
    // C18-remix-78: the last try's failure is still on screen when the download is asked again: it is not this one's.
    // S-33-4: known by its words, kept when the phone is turned (another object then says the same failure).
    var endedBefore by rememberSaveable { mutableStateOf("") }
    val downloadThenPick: () -> Unit = { endedBefore = ui.state.toString(); pickWhenReady = 1; actions.downloadModel() }
    val download: () -> Unit = { if (onMobileData(context)) modelAsk = MODEL_ASK_DOWNLOAD else downloadThenPick() }
    androidx.compose.runtime.LaunchedEffect(pickWhenReady, ui.modelInstalled, ui.state) {
        if (pickWhenReady == 0) return@LaunchedEffect
        when {
            ui.state is SeparationState.Failed || ui.state is SeparationState.Cancelled -> {
                // S-33-4: a new try that fails in the same words changes nothing here: still so after a while, it is over too.
                if (pickWhenReady != 2 && ui.state.toString() == endedBefore) kotlinx.coroutines.delay(MODEL_TRY_MS)
                pickWhenReady = 0
            }
            ui.state is SeparationState.DownloadingModel -> pickWhenReady = 2
            pickWhenReady == 2 && ui.modelInstalled && ui.state == SeparationState.Idle -> { pickWhenReady = 0; actions.pickSong() }
        }
    }
    modelAsk?.let { asked ->
        ModelAskDialog(
            pick = asked == MODEL_ASK_PICK,
            confirm = { modelAsk = null; if (asked == MODEL_ASK_PICK) actions.pickSong() else downloadThenPick() },
            dismiss = { modelAsk = null },
        )
    }
    // Audit ultra round 1 (n° 21, a left thumb on a phone): the page's first gesture (the model, a song) at
    // the bottom too, as the studio's thumb bar; the cards above keep theirs.
    // F53-C, SONS-60: the song just separated (else the first one) has its « Découper ce que je veux » in the
    // thumb row, at the bottom of the screen, under the thumb; its card keeps the line that says what it does.
    val thumbCut = openCut.takeIf { ui.board != null && !ui.home && ui.remix.setId != null }
    val thumbSong = remixThumbSong(ui).takeIf { thumbCut == null }
    // ACID-REMIX-1, DIALOG-55: on the home's Remix, the song's « Faire un morceau avec cette chanson » is the thumb row's too.
    val thumbBuild = remixThumbBuild(ui)
    // EC17 (tour 6, pt-BR phone at 200 %): on a short page the thumb row scrolls at the page's end, out of the thumb's
    // reach and out of sight under the cards: the song's card then keeps its own « Découper ce que je veux ».
    val thumbRow: @Composable (fixed: Boolean, tight: Boolean) -> Unit = { fixed, tight ->
        RemixThumbRow(
            ui, pick, download, cut = thumbCut, tight = tight,
            song = thumbSong?.takeIf { fixed }?.let { set -> ThumbSong(set.id, waiting = cutFor == set.id && ui.remix.setId == set.id) { cutSong(set) } },
            build = thumbBuild?.let { set -> ThumbBuild(set.id) { actions.buildSong(set) } },
        )
    }
    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxSize()) {
        // REMIX-R, CMA-17 (pt-BR phone at 200 %): under the app's bars the page is short; a fixed thumb row then left
        // the songs a window of a few lines. On a short page its buttons scroll with the page, at its end.
        // v37.6, D2: not the song's « Découper la chanson »: one button, the page's next gesture, stays under the thumb
        // (at the end of a short page it was out of sight and out of reach without scrolling).
        val low = maxHeight < SHORT_PAGE * androidx.compose.ui.platform.LocalDensity.current.fontScale.coerceAtLeast(1f)
        val short = thumbCut == null && low
        Column(Modifier.fillMaxSize()) {
            androidx.compose.foundation.layout.Box(Modifier.weight(1f)) {
                RemixPanes(
                    ui, actions, openBoard, openCut, cutSong, cutFor, pick, download, thumbSong = thumbSong?.id?.takeIf { !short },
                    thumbBuild = thumbBuild?.id, tail = (@Composable { thumbRow(false, false) }).takeIf { short },
                    openWorkshop = { workshopOpen = it },
                )
            }
            if (!short) thumbRow(true, low)
        }
    }
}

/** How long the last try's failure may stay on screen after a new download was asked for: past it, the new one failed alike. */
private const val MODEL_TRY_MS = 5_000L

/** Under this page height (times the font's size), the thumb row scrolls with the page instead of staying under it. */
private val SHORT_PAGE = 300.dp

/** A song's « Découper ce que je veux » held by the thumb row (F53-C, SONS-60). */
private class ThumbSong(val id: String, val waiting: Boolean, val cut: () -> Unit)

/** A song's « Faire un morceau avec cette chanson » held by the thumb row on the home's Remix (DIALOG-55). */
private class ThumbBuild(val id: String, val build: () -> Unit)

/** Whether the thumb row is shown: nothing under way and no memory problem. */
private fun remixThumbIdle(ui: RemixUi) = ui.memoryProblem == null && remixNothingUnderWay(ui)

/** No download and no separation under way. */
private fun remixNothingUnderWay(ui: RemixUi) = ui.state !is SeparationState.DownloadingModel &&
    ui.state !is SeparationState.Decoding && ui.state !is SeparationState.Separating && ui.state !is SeparationState.Analysing

/**
 * The song whose « Découper ce que je veux » goes to the thumb row: the one just separated, else the first one,
 * when its card offers it (not the home's Remix, not the song already in the project with its stems in) and the
 * thumb row is shown with the model in.
 */
private fun remixThumbSong(ui: RemixUi): StemSet? {
    if (ui.home || !ui.modelInstalled || !remixThumbIdle(ui)) return null
    val done = (ui.state as? SeparationState.Done)?.set?.id
    val set = ui.sets.firstOrNull { it.id == done } ?: ui.sets.firstOrNull() ?: return null
    return set.takeIf { !(ui.remix.setId == it.id && ui.board?.setId == it.id) }
}

/**
 * ACID-REMIX-1, DIALOG-55: the song whose « Faire un morceau avec cette chanson » goes to the thumb row on the
 * home's Remix: the one just separated, else the first one, with the model in and nothing under way.
 */
private fun remixThumbBuild(ui: RemixUi): StemSet? {
    if (!ui.home || !ui.modelInstalled || !remixThumbIdle(ui)) return null
    val done = (ui.state as? SeparationState.Done)?.set?.id
    return ui.sets.firstOrNull { it.id == done } ?: ui.sets.firstOrNull()
}

/** The model's download, « Choisir une chanson » or (a song in the project) « Découper la chanson », at the bottom, while nothing is under way. */
@Composable
private fun RemixThumbRow(ui: RemixUi, pick: () -> Unit, download: () -> Unit, cut: (() -> Unit)? = null, song: ThumbSong? = null, build: ThumbBuild? = null, tight: Boolean = false) {
    // v37.6, D2: a song already separated is cut whatever memory is left (the memory's word is about separating one):
    // on a phone short of memory the row was gone, and « Découper la chanson » with it.
    if (!remixThumbIdle(ui) && !(cut != null && remixNothingUnderWay(ui))) return
    androidx.compose.foundation.layout.Box(
        Modifier.fillMaxWidth().background(Neon.Surface).padding(horizontal = 12.dp, vertical = 8.dp).testTag("remix_thumb"),
    ) {
        val pickContent: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {
            Icon(Icons.Filled.Add, contentDescription = null)
            Text(" " + tr("Choisir une chanson"), maxLines = 2, autoSize = thumbWords())
        }
        // A song in the project: its cutting, the page's next gesture.
        if (cut != null) {
            val cutButton: @Composable (Modifier) -> Unit = { m ->
                Button(onClick = cut, modifier = m.heightIn(min = 52.dp).testTag("remix_cut_thumb")) {
                    Icon(Icons.Filled.ContentCut, contentDescription = null)
                    Text(" " + tr("Découper la chanson"), maxLines = 2, autoSize = thumbWords())
                }
            }
            // T17-36: another song is picked from here too, without scrolling; side by side on a short page.
            val pickButton: @Composable (Modifier) -> Unit = { m ->
                androidx.compose.foundation.layout.Box(m.testTag("remix_pick")) {
                    androidx.compose.material3.OutlinedButton(
                        onClick = pick, modifier = Modifier.fillMaxWidth().heightIn(min = if (tight) 52.dp else 48.dp).testTag("remix_pick_thumb"), content = pickContent,
                    )
                }
            }
            when {
                !ui.modelInstalled || !remixThumbIdle(ui) -> cutButton(Modifier.fillMaxWidth())
                tight -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    pickButton(Modifier.weight(1f))
                    cutButton(Modifier.weight(1f))
                }
                else -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    pickButton(Modifier.fillMaxWidth())
                    cutButton(Modifier.fillMaxWidth())
                }
            }
        } else if (!ui.modelInstalled) {
            Button(onClick = download, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("remix_download_thumb")) {
                Text(tr("Télécharger le modèle (%s)", SeparationModel.SPEC.sizeLabel), maxLines = 2, textAlign = androidx.compose.ui.text.style.TextAlign.Center, autoSize = thumbWords())
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Tour 7, lot 2 D3: the page's one « Choisir une chanson » (the card no longer repeats it), still found as « remix_pick ».
                // F53-C, SONS-60: a song to cut below it, the page's main gesture: this one then steps back (outlined).
                androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth().testTag("remix_pick")) {
                    val pickModifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("remix_pick_thumb")
                    if (song != null || build != null) androidx.compose.material3.OutlinedButton(onClick = pick, modifier = pickModifier, content = pickContent)
                    else Button(onClick = pick, modifier = pickModifier.heightIn(min = 52.dp), content = pickContent)
                }
                if (song != null) {
                    Button(
                        onClick = song.cut, enabled = !song.waiting,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("cut_song_${song.id}"),
                    ) {
                        Icon(Icons.Filled.ContentCut, contentDescription = null)
                        Text(" " + if (song.waiting) tr("Chargement des pistes…") else tr("Découper ce que je veux"), maxLines = 2, autoSize = thumbWords())
                    }
                }
                if (build != null) {
                    // Chantier 10 (G16): one big button does the recommended thing; the other ways stay in the card.
                    Button(onClick = build.build, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("build_${build.id}")) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                        Text(tr("Faire un morceau avec cette chanson"), modifier = Modifier.padding(start = 8.dp), maxLines = 2, autoSize = thumbWords())
                    }
                }
            }
        }
    }
}

/** Tour 6, R1 (E c #5, pt-BR at 200 %: « Baixar o modelo (174 »): the thumb row's words on two lines, smaller before ever cut. */
@Composable
private fun thumbWords() = com.pocketstudio.ui.WholeWordsAutoSize(11.sp, MaterialTheme.typography.labelLarge.fontSize)

/** V1-078: another song put in the project: the page goes back to its top, where that song's card and title are. */
@Composable
private fun TopOnNewSong(song: String?, vararg columns: androidx.compose.foundation.ScrollState) {
    var shown by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(song) }
    androidx.compose.runtime.LaunchedEffect(song) {
        if (song != null && song != shown) columns.forEach { it.scrollTo(0) }
        shown = song
    }
}

@Composable
private fun RemixPanes(
    ui: RemixUi, actions: RemixActions, openBoard: () -> Unit, openCut: () -> Unit, cutSong: (StemSet) -> Unit, cutFor: String?,
    pick: () -> Unit, download: () -> Unit,
    /** F53-C, SONS-60: the song whose « Découper ce que je veux » is in the thumb row (its card keeps the line only). */
    thumbSong: String? = null,
    /** DIALOG-55: the song whose « Faire un morceau avec cette chanson » is in the thumb row (its card keeps « Autres choix… »). */
    thumbBuild: String? = null,
    /** REMIX-R, CMA-17: on a short page, the thumb row, at the end of the page's scroll. */
    tail: (@Composable () -> Unit)? = null,
    /** Remix audit 1215, W1: a card's « L'atelier · 12 bouts › » opens the workshop on its song. */
    openWorkshop: (String) -> Unit = {},
) {
    // On a tablet: the remix in the song and a new separation on the left, the separated songs on the right.
    // Nothing separated yet: one column at a reading width.
    // Tour 10, T10 (Remix): on a lying tablet the columns are short; they sit centred in the screen's height instead
    // of leaving a band of empty background under them.
    // Lot F52, CMA-16 (tour 6, Ba-2 #51: « ✂ Cortar lo que quiero » under « ✂ Cortar la canción »): while the thumb row
    // cuts the project's song, no other card repeats a ✂; another song goes in by « Jouer avec mon morceau », then the ✂.
    val thumbCuts = ui.board != null && !ui.home && ui.remix.setId != null
    val shelfStore = remember(actions.board) { actions.board.cutShelf() }
    val noShelf = remember { kotlinx.coroutines.flow.MutableStateFlow(com.pocketstudio.model.CutShelf()) }
    val shelf by (shelfStore?.shelf ?: noShelf).collectAsState()
    val cards: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit = {
        ui.sets.forEach { set ->
            StemCard(
                set, ui.preview?.takeIf { it.setId == set.id }, !ui.home && ui.remix.setId == set.id, actions, projectLine(ui).takeIf { !ui.home }, ui.home,
                // Control Ba-2 (A8): the song in the project with its stems in gets « Découper la chanson » from the
                // thumb row below; its card does not repeat it as « Découper ce que je veux » (one button per action).
                cut = { cutSong(set) }.takeIf { !ui.home && !thumbCuts && !(ui.remix.setId == set.id && ui.board?.setId == set.id) },
                cutWaiting = cutFor == set.id && ui.remix.setId == set.id,
                cutAtThumb = set.id == thumbSong,
                songPlaying = !ui.home && ui.remix.setId == set.id && ui.transportPlaying,
                buildAtThumb = set.id == thumbBuild,
                workshop = shelf.song(set.id)?.pieces?.size ?: 0,
                openWorkshop = { openWorkshop(set.id) },
            )
        }
    }
    val start: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit = {
        RemixStart(ui, actions, openBoard, openCut, pick, download)
    }
    val startThenTail: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit = { start(); tail?.invoke() }
    val phoneScroll = rememberScrollState()
    val leftScroll = rememberScrollState()
    TopOnNewSong(ui.remix.setId.takeIf { !ui.home }, phoneScroll, leftScroll)
    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxSize()) {
        val lying = com.pocketstudio.ui.twoPanes(maxWidth, maxHeight)
        val height = maxHeight
        @Composable
        fun centred(m: Modifier, scroll: androidx.compose.foundation.ScrollState, content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
            Column(m.verticalScroll(scroll)) {
                Column(
                    Modifier.fillMaxWidth().heightIn(min = height).padding(horizontal = 6.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically), content = content,
                )
            }
        }
        when {
            ui.sets.isEmpty() && lying -> com.pocketstudio.ui.ReadingWidth { centred(Modifier.fillMaxSize().padding(horizontal = 6.dp), leftScroll, startThenTail) }
            lying -> Row(Modifier.fillMaxSize().padding(horizontal = 6.dp)) {
                centred(Modifier.weight(1f).fillMaxHeight(), leftScroll, startThenTail)
                centred(Modifier.weight(1f).fillMaxHeight(), rememberScrollState(), cards)
            }
            // REV-89 (L23): one column and one scroll, with or without songs: the first song no longer swaps the
            // column for a new one back at its top.
            else -> com.pocketstudio.ui.ReadingWidth {
                Column(
                    Modifier.fillMaxSize().testTag("remix_page").verticalScroll(phoneScroll).padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    start()
                    cards()
                    tail?.invoke()
                }
            }
        }
    }
}

@Composable
private fun RemixStart(ui: RemixUi, actions: RemixActions, openBoard: () -> Unit, openCut: () -> Unit, pick: () -> Unit, download: () -> Unit) {
    if (ui.remix.setId != null && !ui.home) InProject(ui, actions, openBoard, openCut)
    NeonCard(modifier = Modifier.testTag("remix_start")) {
        SectionLabel(tr("Séparer une chanson"), help = Glossary.REMIX)
        // Tour 6, seat B a #A3 (es, phone, Mode simple): once a song is separated, this « what is this » intro only pushes
        // the song's card — « Cortar lo que quiero » and its help line — down under the floating « Elegir una canción »
        // bar; shown only the first time, before anything is separated.
        if (ui.sets.isEmpty()) Text(
            tr("Choisis une chanson de l'appareil : l'appli la sépare en batterie, basse, voix et le reste.") + " " +
                tr("Compte quelques minutes ; tu peux éteindre l'écran."),
            style = MaterialTheme.typography.bodyMedium,
        )
        // Remix testers: the model's download ended in silence (its button just went away): « C'est prêt » once it is here.
        var modelDownloaded by rememberSaveable { mutableStateOf(false) }
        if (ui.state is SeparationState.DownloadingModel) modelDownloaded = true
        when (val s = ui.state) {
            is SeparationState.DownloadingModel -> Progress(
                s.name?.let { tr("Téléchargement du modèle pour « %s »… %d %%", it, (s.progress * 100).roundToInt()) }
                    ?: tr("Téléchargement du modèle… %d %%", (s.progress * 100).roundToInt()),
                s.progress, actions.cancel,
            )
            // REMIX-R, CMA-19: one bar from the reading to the tempo, only forward ([SeparationBar]).
            is SeparationState.Decoding -> Progress(
                // C18-remix-15: chosen right after « Annuler », the song waits for the cancelled one to stop.
                if (SeparationService.waiting.collectAsState().value) tr("La séparation annulée finit de s'arrêter : « %s » passe juste après.", s.name)
                else tr("Lecture de « %s »…", s.name),
                SeparationBar.fraction(s), actions.cancel,
            )
            is SeparationState.Separating -> {
                Progress(
                    tr("Séparation de « %s »… %d %%", s.name, (s.progress * 100).roundToInt()) + " · " + timeLeft(s),
                    SeparationBar.fraction(s), actions.cancel,
                ) {
                    // Lot remix-1214, B3: the four stems appear while the model works.
                    SeparationAnim(s.progress)
                }
            }
            is SeparationState.Analysing -> Progress(tr("Tempo et tonalité de « %s »…", s.name), SeparationBar.fraction(s), actions.cancel)
            else -> {
                if (s is SeparationState.Failed) {
                    Text(s.message, color = Neon.Amber, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.testTag("remix_error"))
                }
                // Android stopped the app mid-separation: said, with the same song one touch away.
                if (s is SeparationState.Cancelled) {
                    Text(s.message, color = Neon.TextSecondary, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.testTag("remix_cancelled"))
                }
                if (s is SeparationState.Interrupted) {
                    Text(s.message, color = Neon.Amber, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.testTag("remix_interrupted"))
                    if (s.uri != null && ui.memoryProblem == null) {
                        OutlinedButton(onClick = actions.retry, modifier = Modifier.fillMaxWidth().testTag("remix_retry")) {
                            Text(tr("Relancer « %s »", s.name))
                        }
                    }
                }
                // Said before the model's download, not after it: no song can be separated here now.
                if (ui.memoryProblem != null) {
                    Text(ui.memoryProblem, color = Neon.Amber, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.testTag("remix_memory"))
                    if (!ui.memoryNever) {
                        OutlinedButton(onClick = actions.checkMemory, modifier = Modifier.fillMaxWidth().testTag("remix_memory_check")) {
                            Text(tr("Vérifier à nouveau"))
                        }
                    }
                    return@NeonCard
                }
                if (!ui.modelInstalled) {
                    Text(
                        tr("Il faut d'abord le modèle de séparation (%s, une seule fois, Wi-Fi conseillé).", SeparationModel.SPEC.sizeLabel),
                        style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
                    )
                    // Tour 6, seat B a (A10, control Ba-2 screen 3): one « Télécharger le modèle » on the panel, the thumb row's
                    // (in reach of one hand); the card says why it is needed.
                }
                if (modelDownloaded && ui.modelInstalled && ui.sets.isEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.testTag("remix_model_ready")) {
                        Icon(Icons.Filled.Check, contentDescription = null, tint = Neon.Acid, modifier = Modifier.padding(end = 6.dp))
                        Text(tr("C'est prêt : le modèle est sur ton téléphone. Choisis une chanson."), color = Neon.Acid, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                // Tour 7, lot 2 D3: with the model in, the thumb row below holds « Choisir une chanson » (T17-36: beside
                // « Découper la chanson » too, unless the memory's word keeps that one alone there).
                val thumbPicks = ui.modelInstalled && (remixThumbIdle(ui) || !(ui.board != null && !ui.home && ui.remix.setId != null))
                if (!thumbPicks) {
                    Button(onClick = pick, modifier = Modifier.fillMaxWidth().testTag("remix_pick")) {
                        Text(tr("Choisir une chanson"))
                    }
                }
                Text(
                    tr("%d minutes au maximum. Les %d dernières chansons séparées sont gardées, et celles qu'un de tes morceaux utilise.", SeparationService.MAX_SECONDS / 60, StemStore.KEEP),
                    style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.testTag("remix_keep"),
                )
            }
        }
    }
}

private const val MODEL_ASK_PICK = "pick"
private const val MODEL_ASK_DOWNLOAD = "download"

/** The phone's data goes through a metered network (mobile data, a phone's hotspot): the model's download costs. */
private fun onMobileData(context: android.content.Context): Boolean {
    val cm = context.getSystemService(android.net.ConnectivityManager::class.java) ?: return false
    return cm.activeNetwork != null && cm.isActiveNetworkMetered
}

/** The phone has a network at all. */
private fun isOnline(context: android.content.Context): Boolean =
    context.getSystemService(android.net.ConnectivityManager::class.java)?.activeNetwork != null

/** The network in use is a Wi-Fi one: not everything unmetered is (a cable), and a Wi-Fi can be metered (S-33-3). */
private fun isOnWifi(context: android.content.Context): Boolean {
    val cm = context.getSystemService(android.net.ConnectivityManager::class.java) ?: return false
    return cm.getNetworkCapabilities(cm.activeNetwork ?: return false)?.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI) == true
}

/** What the model's window says of the connection (S-33-3). */
private data class Connection(val online: Boolean, val metered: Boolean, val wifi: Boolean)

private fun connection(context: android.content.Context) = Connection(isOnline(context), onMobileData(context), isOnWifi(context))

/** « D'abord le modèle de séparation »: its size, Wi-Fi or mobile data, then the download (and the song's choice). */
@Composable
private fun ModelAskDialog(pick: Boolean, confirm: () -> Unit, dismiss: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    // S-33-3: the Wi-Fi may come or go while the window is open: looked at again.
    val net by androidx.compose.runtime.produceState(connection(context)) {
        while (true) {
            kotlinx.coroutines.delay(500)
            value = connection(context)
        }
    }
    val size = SeparationModel.SPEC.sizeLabel
    ScaledAlertDialog(
        onDismissRequest = dismiss,
        modifier = Modifier.testTag("remix_model_ask"),
        title = { Text(tr("D'abord le modèle de séparation")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(tr("Pour séparer une chanson, l'appli télécharge d'abord son modèle : %s, une seule fois.", size))
                Text(tr("Ensuite, l'appli sépare ta chanson en batterie, basse, voix et le reste : de quoi faire ton remix."))
                if (net.metered && net.wifi) Text(tr("Ton Wi-Fi est compté : ces %s seront pris sur un forfait.", size), color = Neon.Amber)
                else if (net.metered) Text(tr("Tu n'es pas en Wi-Fi : ces %s seront pris sur ton forfait mobile.", size), color = Neon.Amber)
                else if (net.online) Text(if (net.wifi) tr("Tu es en Wi-Fi.") else tr("Ta connexion est illimitée."), color = Neon.TextSecondary)
                else Text(tr("Tu n'as pas de réseau : connecte-toi avant de télécharger."), color = Neon.Amber)
            }
        },
        confirmButton = {
            // V1-082: one column of its own. As two buttons of the window, « Plus tard » wrapped under this tall one
            // and took the touches of its bottom edge.
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = confirm, modifier = Modifier.testTag("remix_model_ask_ok")) {
                    Text(if (pick) tr("Choisir la chanson, puis télécharger le modèle") else tr("Télécharger"))
                }
                TextButton(onClick = dismiss, modifier = Modifier.testTag("remix_model_ask_later")) { Text(tr("Plus tard")) }
            }
        },
    )
}

/** REMIX-R, CMA-19: the model's time left, in words (« encore environ 3 min »). */
private fun timeLeft(s: SeparationState.Separating): String {
    val left = s.startedAt?.let { SeparationBar.secondsLeft(s.progress, android.os.SystemClock.elapsedRealtime() - it) }
    return when {
        left == null -> tr("encore quelques minutes")
        left < 60.0 -> tr("encore moins d'une minute")
        else -> tr("encore environ %d min", (left / 60.0).roundToInt())
    }
}

@Composable
private fun Progress(text: String, fraction: Float?, cancel: () -> Unit, picture: @Composable () -> Unit = {}) {
    // V2-267: first of them all: the words, the picture and the bar change from step to step, « Annuler » stays where it is.
    // Lot F21, DIALOG-53: the service is asked to stop first (it checks the job is still running), then the screen
    // says « annulé » at once instead of keeping the bar until the model's next checkpoint.
    OutlinedButton(onClick = { cancel(); SeparationJob.cancelled() }, modifier = Modifier.fillMaxWidth().testTag("remix_cancel")) { Text(tr("Annuler")) }
    picture()
    // Lot REMIX-BANC-V36 (DIALOG-57): TalkBack says the progress as it changes.
    Text(SeparationProgressLink.whole(text), modifier = Modifier.testTag("remix_progress").semantics { liveRegion = LiveRegionMode.Polite })
    // Remix testers: the part still to go in a plain grey (it was the accent too: 0 % looked full).
    if (fraction == null) {
        LinearProgressIndicator(Modifier.fillMaxWidth().padding(vertical = 4.dp), color = Neon.Cyan, trackColor = Neon.SurfaceHigh)
    } else {
        LinearProgressIndicator(progress = { fraction }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), color = Neon.Cyan, trackColor = Neon.SurfaceHigh)
    }
}

/** The colour of stem [i], beside its name. */
@Composable
private fun StemDot(i: Int) {
    androidx.compose.foundation.layout.Box(Modifier.size(10.dp).background(stemColor(i), androidx.compose.foundation.shape.CircleShape))
}

@Composable
private fun InProject(ui: RemixUi, actions: RemixActions, openBoard: () -> Unit, openCut: () -> Unit) {
    val r = ui.remix
    // V2-051, V2-058: the part whose « → Pad » or « → Live » was touched last: the answer is under its buttons (null: at the end).
    var sent by rememberSaveable(r.setId) { mutableStateOf<Int?>(null) }
    // « → Pad » asks which pad first: the answer moves under this part once a pad is picked, not before.
    var asking by rememberSaveable(r.setId) { mutableStateOf<Int?>(null) }
    // Brought into sight only when it answers a touch, never when the page opens on an old one.
    var asked by remember { mutableStateOf(false) }
    NeonCard(modifier = Modifier.testTag("remix_project")) {
        // Lot CODE-REMIX (v36), D3: the panel took three lines (the title, then « Jouer », the time, « Effets »). One row
        // now: the title on one line (cut with « … » when long) over the time, the actions on its right. The title is no
        // longer the card's fold (a fold title wraps): this card is the song's own, always open.
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(1f)) {
                Text(
                    tr("Chanson : %s", r.name), style = MaterialTheme.typography.labelLarge, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                    color = androidx.compose.ui.graphics.lerp(SONG_COLOR, Neon.TextPrimary, 0.25f), maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier.semantics { heading() }.testTag("remix_song_title"),
                )
                ui.overview?.let { ov ->
                    val now = if (ui.position >= 0) ui.position else r.startFrame(SAMPLE_RATE)
                    Text(
                        "${clock(now)} / ${clock(ov.frames)}" + if (ui.position < 0) " · " + tr("départ") else "",
                        style = MonoStyle, color = Neon.TextSecondary, maxLines = 2,
                    )
                }
            }
            Button(onClick = actions.togglePlay, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp), modifier = Modifier.testTag("remix_play")) {
                Icon(if (ui.transportPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow, contentDescription = null)
                Text(" " + if (ui.transportPlaying) tr("Arrêter") else tr("Jouer"), maxLines = 1)
            }
            actions.effects?.let { open ->
                TextButton(onClick = open, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp), modifier = Modifier.testTag("remix_effects")) { Text(tr("Effets"), maxLines = 1) }
            }
        }
        // Remix testers (Mehdi): the project's key was hidden in Structure › Parties; both keys where the voice is worked.
        val songKey = ui.sets.firstOrNull { it.id == r.setId }?.info?.keyLabel
        if (ui.projectKey != null && songKey != null) {
            Text(tr("Tonalité : ton morceau en %1\$s, la chanson en %2\$s", ui.projectKey, songKey), style = MaterialTheme.typography.bodySmall,
                color = Neon.TextSecondary, modifier = Modifier.testTag("remix_keys"))
        }
        // T12-52: the four parts and their speakers come first, seen as the page opens (they sat under the placement).
        // Step 5a: the four stems of the song, voice first (as in Structure and Mix), each in its colour.
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Remix.SHOWN_ORDER.forEach { i ->
                val name = StemStore.label(Demucs.STEMS[i])
                val m = r.stems[i]
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StemDot(i)
                    Text(name, Modifier.weight(1f).testTag("song_stem_name_$i"), style = MaterialTheme.typography.bodyLarge)
                    com.pocketstudio.app.ui.MuteToggle(m.mute, name, "stem_mute_$i") { actions.toggleStemMute(i) }
                    com.pocketstudio.app.ui.SoloToggle(m.solo, name, "stem_solo_$i", color = Neon.Acid) { actions.toggleStemSolo(i) }
                }
            }
        }
        // n° 23: « Dans un nouveau projet » keeps the song silent (a store of sounds): said, not a mystery.
        if (r.stems.all { it.mute }) {
            Text(tr("La chanson est en silence ici : elle sert de réserve de sons. Touche un haut-parleur pour l'entendre."),
                style = MaterialTheme.typography.bodySmall, color = Neon.Amber, modifier = Modifier.testTag("remix_all_muted"))
        } else if (r.stems.any { it.mute } && r.stems.none { it.solo }) {
            // T15-R16: a song that came in with some parts muted says which ones.
            Text(tr("Coupé dans la chanson : %s. Touche le haut-parleur pour l'entendre.", Remix.SHOWN_ORDER.filter { r.stems[it].mute }.joinToString(", ") { StemStore.label(Demucs.STEMS[it]) }),
                style = MaterialTheme.typography.bodySmall, color = Neon.Amber, modifier = Modifier.testTag("remix_some_muted"))
        }
        if (ui.board != null) {
            // Tour 6, seat B a #A8 (« deux Cortar la canción »): « Découper la chanson » lives only in the thumb row
            // below (left-thumb reach), not a second time here — one button per action on the panel. The thumb row's cut
            // shows under the very same condition this card does (a song in the project with its board), so none is lost.
            // The big curves of each stem, to choose a stretch and send it anywhere.
            OutlinedButton(onClick = openBoard, modifier = Modifier.fillMaxWidth().testTag("remix_open_board")) {
                Icon(Icons.Filled.GraphicEq, contentDescription = null)
                Text(" " + tr("Ouvrir le tableau des pistes"))
            }
        }
        // V1-103: near the song's name, not under every setting.
        TextButton(onClick = actions.clearRemix, modifier = Modifier.testTag("remix_clear")) { Text(tr("Retirer du morceau")) }
        if (ui.remixLoading) {
            Text(tr("Chargement des pistes…"), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
            LinearProgressIndicator(Modifier.fillMaxWidth(), color = Neon.Magenta, trackColor = Neon.SurfaceHigh)
        }
        if (r.songBpm > 0 && kotlin.math.abs(ui.projectBpm - r.songBpm) > 0.05) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    tempoLine(r.followTempo, r.songBpm, ui.projectBpm),
                    style = MaterialTheme.typography.bodySmall, color = if (songFits(r.followTempo, r.songBpm, ui.projectBpm)) Neon.TextSecondary else Neon.Amber,
                    modifier = Modifier.weight(1f),
                )
                // Remix testers (Mehdi): the switch had no name until it was on.
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(start = 8.dp)) {
                    Switch(checked = r.followTempo, onCheckedChange = actions.setFollowTempo, modifier = Modifier.testTag("remix_follow_tempo").named(tr("Caler au tempo")))
                    // V2-243: the words change the setting too.
                    Text(
                        tr("Caler au tempo"), style = MaterialTheme.typography.labelSmall, color = Neon.TextSecondary,
                        modifier = Modifier.clickable { actions.setFollowTempo(!r.followTempo) }.testTag("remix_follow_tempo_label"),
                    )
                }
            }
            if (ui.stretching) {
                Text(tr("Calage de la chanson au tempo…"), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
                LinearProgressIndicator(Modifier.fillMaxWidth(), color = Neon.Magenta, trackColor = Neon.SurfaceHigh)
            }
        }
        ui.plan?.takeIf { it.parts.isNotEmpty() }?.let { plan -> Placement(plan, r.atStep, ui.songSteps, actions.setAt) }
        // The song's own start (its bar heard first): not where it comes in, said so.
        // C18-remix-191: with no tempo there are no bars to count: no false number, the reason instead.
        if (r.songBpm > 0) Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                tr("Partir de la mesure %d de la chanson", r.startBar + 1),
                Modifier.weight(1f).testTag("remix_start_bar"), style = MaterialTheme.typography.bodyMedium,
            )
            IconButton(onClick = { actions.setStartBar(r.startBar - 1) }, enabled = r.startBar > 0, modifier = Modifier.testTag("remix_bar_prev")) {
                Icon(Icons.Filled.Remove, contentDescription = tr("Mesure précédente"))
            }
            // C18-remix-17: no further than the song's last bar.
            val last = r.lastStartBar(r.seconds.takeIf { it > 0 } ?: ui.overview?.let { it.frames / 48_000.0 } ?: 0.0)
            IconButton(onClick = { actions.setStartBar(r.startBar + 1) }, enabled = r.startBar < last, modifier = Modifier.testTag("remix_bar_next")) {
                Icon(Icons.Filled.Add, contentDescription = tr("Mesure suivante"))
            }
        } else Text(
            tr("Le tempo de cette chanson est inconnu : impossible de choisir la mesure de départ, elle part de son début."),
            style = MaterialTheme.typography.bodyMedium, color = Neon.TextSecondary, modifier = Modifier.testTag("remix_start_unknown"),
        )
        FlowRow(itemVerticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(tr("Vers le pad :"), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
            listOf(1, 2, 4).forEach { b ->
                FilterChip(
                    selected = ui.padBars == b, onClick = { actions.setPadBars(b) },
                    label = { Text(com.pocketstudio.app.ui.barsShort(b)) },
                    colors = pillColors(),
                    modifier = Modifier.testTag("remix_pad_bars_$b"),
                )
            }
        }
        // Each part's curve, volume and sends; its speaker is in the list on top.
        Remix.SHOWN_ORDER.forEach { i ->
            val m = r.stems[i]
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StemDot(i)
                Text(StemStore.label(Demucs.STEMS[i]), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = Neon.TextSecondary)
                TextButton(onClick = { asking = i; actions.stemToPad(i, ui.padBars) }, modifier = Modifier.testTag("stem_pad_$i")) { Text("→ Pad") }
                TextButton(onClick = { sent = i; asked = true; actions.stemToLive(i, ui.padBars) }, modifier = Modifier.testTag("stem_live_$i")) { Text(tr("→ Live")) }
            }
            if (sent == i) PadAnswer(ui, actions, follow = asked)
            ui.overview?.let { ov ->
                Waveform(
                    peaks = ov.peaks[i],
                    playhead = if (ui.position >= 0) ui.position.toFloat() / ov.frames else -1f,
                    start = r.startFrame(SAMPLE_RATE).toFloat() / ov.frames,
                    dimmed = m.mute,
                    onTap = actions.setStartAt,
                    modifier = Modifier.testTag("waveform_$i"),
                )
            }
            ProSlider(value = m.volume, onValueChange = { actions.setStemVolume(i, it) }, label = tr("Volume de %s", StemStore.label(Demucs.STEMS[i])), valueText = com.pocketstudio.model.i18n.percent((m.volume * 100).roundToInt()), modifier = Modifier.testTag("stem_volume_$i"))
        }
        // Step 5d, n° 22: « Piocher dans la chanson » (was « Faire de la matière », not understood): the
        // song's stems turned into pads, a kit, notes, one touch each; each button says what it does.
        Text(tr("Piocher dans la chanson"), style = MaterialTheme.typography.titleSmall, color = Neon.Cyan, modifier = Modifier.padding(top = 8.dp).testTag("remix_matter"))
        Text(tr("Ses phrases de voix sur tes pads, sa batterie en kit, sa basse et sa voix en notes"), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
        OutlinedButton(onClick = { sent = null; actions.splitVoice() }, modifier = Modifier.fillMaxWidth().testTag("remix_split_voice")) {
            Icon(Icons.Filled.ContentCut, contentDescription = null)
            Text(" " + tr("Mettre la voix sur les pads"))
        }
        OutlinedButton(onClick = { sent = null; actions.drumsToKit() }, modifier = Modifier.fillMaxWidth().testTag("remix_drum_kit")) {
            Text(tr("Faire un kit avec la batterie"))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { sent = null; actions.bassToNotes(false) }, modifier = Modifier.weight(1f).testTag("remix_bass_notes")) { Text(tr("Rejouer la basse en notes")) }
            OutlinedButton(onClick = { sent = null; actions.bassToNotes(true) }, modifier = Modifier.weight(1f).testTag("remix_bass_acid")) { Text(tr("Rejouer la basse sur l'Acid 303")) }
        }
        // Step 7f: the sung melody too, on a melody track.
        OutlinedButton(onClick = { sent = null; actions.voiceToNotes() }, modifier = Modifier.fillMaxWidth().testTag("remix_voice_notes")) { Text(tr("Rejouer la voix en notes")) }
        // Said where the user just touched: the cut's progress, its pad, or why it failed.
        if (sent == null) PadAnswer(ui, actions, follow = false)
        Text(
            (if (r.songBpm > 0) tr("La chanson part de la mesure choisie (trait vert) : touche une forme d'onde pour partir de là.") + " " else "") +
                tr("« → Pad » copie les mesures choisies sur un pad libre (jamais sur un son que ton rythme joue), « → Live » sur un pad live libre (Live › Pads) pour lancer et couper chaque partie en rythme."),
            style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
        )
    }
    // Audit ultra round 1, n° 2: no pad free: the user picks it (never « replace the selected pad? »).
    ui.padAsk?.let { ask ->
        androidx.compose.runtime.CompositionLocalProvider(LocalPlayedPads provides { actions.board.router()?.playedPads().orEmpty() }) {
            PadPickDialog(ask.names.ifEmpty { List(16) { if (it == ask.lane) ask.name else "" } }, { sent = asking; asked = true; actions.confirmPad(it) }, actions.dismissPadAsk)
        }
    }
}

/**
 * Where the song comes in: the project's song as a strip of parts with the song over it (drag it,
 * or touch a place), the first part of each name one touch away, and a bar earlier or later.
 */
@Composable
private fun Placement(plan: SongPlan, atStep: Int, songSteps: Int, setAt: (Int) -> Unit) {
    val spb = plan.stepsPerBar.coerceAtLeast(1)
    val part = plan.partAt(atStep)
    val bar = atStep / spb + 1
    Text(
        when {
            part < 0 -> tr("La chanson entre à la mesure %d, après la fin de ton morceau : place-la plus tôt.", bar)
            plan.startOf(part) == atStep -> tr("La chanson entre à la mesure %1\$d, au début de « %2\$s ».", bar, plan.parts[part].first)
            else -> tr("La chanson entre à la mesure %1\$d, dans « %2\$s ».", bar, plan.parts[part].first)
        },
        style = MaterialTheme.typography.bodyMedium,
        color = if (part < 0) Neon.Amber else Neon.TextPrimary,
        modifier = Modifier.testTag("remix_at_text"),
    )
    SongStrip(plan, atStep, songSteps, setAt)
    Text(tr("Glisse la chanson sur ton morceau, ou place-la au début de :"), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        plan.places.forEach { place ->
            FilterChip(
                selected = atStep == place.step,
                onClick = { setAt(place.step) },
                label = { Text(if (place.index == 0) tr("Début") else place.name, maxLines = 1) },
                colors = pillColors(Neon.Magenta),
                modifier = Modifier.testTag("remix_place_${place.index}"),
            )
        }
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(tr("Une mesure plus tôt ou plus tard"), Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
        IconButton(onClick = { setAt(((atStep - 1) / spb * spb).coerceAtLeast(0)) }, enabled = atStep > 0, modifier = Modifier.testTag("remix_at_prev")) {
            Icon(Icons.Filled.Remove, contentDescription = tr("Une mesure plus tôt"))
        }
        IconButton(onClick = { setAt((atStep / spb + 1) * spb) }, enabled = atStep < plan.steps, modifier = Modifier.testTag("remix_at_next")) {
            Icon(Icons.Filled.Add, contentDescription = tr("Une mesure plus tard"))
        }
    }
}

/**
 * The project's song, part after part (names written where they fit), with the song played along
 * over it as a magenta band from where it comes in. A drag moves the band (snapped to bars), a touch
 * puts its start there.
 */
@Composable
private fun SongStrip(plan: SongPlan, atStep: Int, songSteps: Int, setAt: (Int) -> Unit) = com.pocketstudio.ui.LeftToRight {
    val spb = plan.stepsPerBar.coerceAtLeast(1)
    // C18-remix-73: put by the finger, the song stays under it: the scale it was touched on is kept until it moves otherwise.
    var touched by remember(plan.steps, songSteps) { mutableStateOf<Pair<Int, Int>?>(null) }
    val total = touched?.takeIf { it.first == atStep }?.second ?: maxOf(plan.steps, atStep + songSteps.coerceAtLeast(spb), 1)
    val text = androidx.compose.ui.text.rememberTextMeasurer()
    val style = androidx.compose.ui.text.TextStyle(color = Neon.TextPrimary, fontSize = 11.sp)
    var dragged by remember { mutableStateOf<Int?>(null) }
    val shown = dragged ?: atStep
    val latest = androidx.compose.runtime.rememberUpdatedState(atStep)
    // C18-remix-73: the strip's scale follows the song's place, and the gestures below outlive both.
    val scale = androidx.compose.runtime.rememberUpdatedState(total)
    val put = androidx.compose.runtime.rememberUpdatedState { step: Int ->
        // S-33-5: put at the very right, a twelfth of the strip stays for it (all of it, if it takes less), never a mere line.
        val sight = minOf(step + songSteps.coerceAtLeast(spb), kotlin.math.ceil(step * 12 / 11f).toInt())
        touched = step to maxOf(total, sight)
        setAt(step)
    }
    val colors = listOf(Neon.SurfaceHigh, Neon.Surface)
    val band = Neon.Magenta
    fun snap(step: Float): Int = ((step / spb).roundToInt() * spb).coerceIn(0, (plan.steps / spb) * spb)
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .testTag("remix_plan")
            .pointerInput(plan.steps, spb) { detectTapGestures { o -> put.value(snap(o.x / size.width * scale.value)) } }
            .pointerInput(plan.steps, spb) {
                var grab = 0f
                detectHorizontalDragGestures(
                    onDragStart = { o -> grab = o.x / size.width * scale.value - latest.value; dragged = latest.value },
                    onDragEnd = { dragged?.let(put.value); dragged = null },
                    onDragCancel = { dragged = null },
                ) { change, _ ->
                    change.consume()
                    dragged = snap(change.position.x / size.width * scale.value - grab)
                }
            },
    ) {
        val w = size.width
        val h = size.height
        var at = 0
        plan.parts.forEachIndexed { i, (name, steps) ->
            val x0 = at.toFloat() / total * w
            val x1 = (at + steps).toFloat() / total * w
            drawRect(colors[i % 2], Offset(x0, h * 0.45f), androidx.compose.ui.geometry.Size(x1 - x0, h * 0.55f))
            val label = text.measure(name, style, maxLines = 1)
            if (label.size.width < x1 - x0 - 4) drawText(label, topLeft = Offset(x0 + 3, h * 0.45f + (h * 0.55f - label.size.height) / 2))
            at += steps
        }
        // The song played along: from where it comes in, as long as it lasts (a stub when unknown).
        val v0 = shown.toFloat() / total * w
        val v1 = ((shown + songSteps.coerceAtLeast(spb)).toFloat() / total * w).coerceAtMost(w)
        drawRoundRect(band, Offset(v0, h * 0.05f), androidx.compose.ui.geometry.Size((v1 - v0).coerceAtLeast(6f), h * 0.32f), androidx.compose.ui.geometry.CornerRadius(6f, 6f))
        drawLine(band, Offset(v0, 0f), Offset(v0, h), strokeWidth = 4f)
    }
}

/**
 * What the last sound sent became: its progress, why it failed, the pad it is on and the sound it replaced (V2-051,
 * V2-058). [follow]: just asked for, its words are brought into sight.
 */
@Composable
private fun PadAnswer(ui: RemixUi, actions: RemixActions, follow: Boolean) {
    val words = ui.padTask ?: ui.cut?.message ?: return
    val sight = remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
    androidx.compose.runtime.LaunchedEffect(words) { if (follow) sight.bringIntoView() }
    ui.padTask?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = Neon.Amber, modifier = Modifier.bringIntoViewRequester(sight).testTag("remix_pad_task")) }
    ui.cut?.let { CutCard(it, actions, if (ui.padTask == null) Modifier.bringIntoViewRequester(sight) else Modifier) }
}

/** The last cut on a pad: its start, its end and a fade, heard with ▶. */
@Composable
private fun CutCard(cut: RemixCutUi, actions: RemixActions, words: Modifier = Modifier) {
    Text(cut.message, style = MaterialTheme.typography.bodyMedium, color = Neon.Acid, modifier = words.testTag("remix_cut_message"))
    val s = cut.sample ?: return
    if (cut.seconds <= 0) return
    if (cut.peaks.isNotEmpty()) com.pocketstudio.app.rhythm.Waveform(cut.peaks, Neon.Magenta, Modifier.testTag("remix_cut_wave"), region = s.start to s.end)
    com.pocketstudio.app.mixer.LabeledSlider(tr("Début"), tr("%.2f s", s.start * cut.seconds), s.start, "remix_cut_start") { v ->
        actions.editCut("start") { it.copy(start = minOf(v, it.end - 0.01f).coerceAtLeast(0f)) }
    }
    com.pocketstudio.app.mixer.LabeledSlider(tr("Fin"), tr("%.2f s", s.end * cut.seconds), s.end, "remix_cut_end") { v ->
        actions.editCut("end") { it.copy(end = maxOf(v, it.start + 0.01f).coerceAtMost(1f)) }
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(tr("Fondu"), style = MaterialTheme.typography.bodyMedium)
        val fade = CUT_FADES.minBy { (_, a, r) -> kotlin.math.abs(a - s.attack) + kotlin.math.abs(r - s.release) }
        CUT_FADES.forEachIndexed { k, f ->
            FilterChip(
                selected = f == fade,
                onClick = { actions.editCut(null) { it.copy(attack = f.second, release = f.third) } },
                label = { Text(f.first()) },
                colors = pillColors(),
                modifier = Modifier.testTag("remix_cut_fade_$k"),
            )
        }
        Spacer(Modifier.weight(1f))
        IconButton(onClick = actions.playCut, modifier = Modifier.testTag("remix_cut_play")) {
            Icon(Icons.Filled.PlayArrow, contentDescription = tr("Écouter le pad"), tint = Neon.Cyan)
        }
    }
}

/** The fades a cut offers: name, attack and release (seconds). « Court » is what a cut gets. */
private val CUT_FADES = listOf(
    Triple({ tr("Sans") }, 0f, 0.003f),
    Triple({ tr("Court") }, com.pocketstudio.model.RemixVoice.CUT_ATTACK, com.pocketstudio.model.RemixVoice.CUT_RELEASE),
    Triple({ tr("Long") }, 0.05f, 0.3f),
)

/** The page in [root] is covered by another: its content is then out of the semantics tree (AppRoot, studioCovered). */
private fun pageCovered(root: android.view.View): Boolean {
    val owner = (root as? androidx.compose.ui.node.RootForTest)?.semanticsOwner ?: return false
    fun shown(n: androidx.compose.ui.semantics.SemanticsNode): Boolean =
        n.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.TestTag) == "remix_start" || n.children.any(::shown)
    return !shown(owner.rootSemanticsNode)  // the unmerged tree keeps what the cover clears
}

/**
 * What to do for each project playing [song]: [users] by saved name (the bin's say so), plus the open one when [open]
 * ([openName], as its file names it: its own copy from before is it again, not named a second time, S-24-2).
 */
private fun songInUse(song: String, users: List<String>, open: Boolean, openName: String? = null): String {
    // C18-remix-89: the version kept from before the last session holds the song after « Retirer du morceau »: not asked again.
    val before = tr("Copie d'avant la dernière séance")
    val held = users.count { before in it }
    val binned = users.count { before !in it && it.endsWith(tr(" (corbeille)")) }
    val alive = users.size - held - binned + if (open) 1 else 0
    val ownCopy = openName.takeIf { open }?.let { "${com.pocketstudio.model.DefaultNames.shown(it)} ($before)" }
    val named = if (ownCopy == null) users else users - ownCopy
    val names = (listOfNotNull(tr("le morceau ouvert").takeIf { open }) + named.map { tr("« %s »", com.pocketstudio.model.DefaultNames.shown(it)) })
        .distinct().joinToString(", ")
    if (alive == 1 && binned == 0 && held == 0) {
        return tr("« %s » joue dans %s. Retire-le d'abord de ce morceau (« Retirer du morceau ») pour pouvoir le supprimer.", song, names)
    }
    return listOfNotNull(
        tr("« %s » joue dans %s.", song, names),
        tr("Pour pouvoir la supprimer, ouvre chaque morceau et touche « Retirer du morceau ».").takeIf { alive > 0 },
        tr("Pour un morceau de la corbeille : restaure-le et retires-en la chanson, ou vide la corbeille.").takeIf { binned > 0 },
        tr("Une copie d'avant la dernière séance la garde encore : elle se libère quand tu modifies ce morceau à une prochaine séance, ou quand tu le supprimes et vides la corbeille.").takeIf { held > 0 },
    ).joinToString(" ")
}

/** C18-remix-16: why the song [name] is still there, and from when it can go. */
private fun keptWhy(name: String, why: Kept): String = when (why) {
    is Kept.Used -> songInUse(name, why.by, open = false)
    is Kept.Until -> tr(
        "« %s » vient de servir dans un morceau : l'appli la garde au cas où tu reviens en arrière. Tu pourras la supprimer à partir de : %s.",
        name, java.text.SimpleDateFormat("EEEE HH:mm", com.pocketstudio.model.i18n.I18n.lang.locale).format(java.util.Date(why.at)),
    )
    Kept.Unreadable -> tr("Tes morceaux ne se lisent pas en ce moment : « %s » est gardée, au cas où l'un d'eux la joue. Réessaie plus tard.", name)
}

/** Asks before deleting a separated song and its [pieces] of the workshop (null: no workshop on this page, read on the phone); refuses while a project plays it along. */
@Composable
private fun DeleteStemsDialog(set: StemSet, inProject: Boolean, pieces: Int?, onDelete: () -> Unit, onDismiss: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var usedBy by remember(set) { mutableStateOf(set.usedBy) }
    // Known as the window opens (one small index, read once, kept in memory): the button never goes ahead of the sentence.
    val going = remember(set, pieces) { pieces ?: CutShelfStore.of(context).pieces(set.id).size }
    // The open project, as its file names it (C18-remix-205: it is « le morceau ouvert » already); "" until read.
    var openName by remember { mutableStateOf<String?>("") }
    // C18-remix-89: taken out of the project as asked, the song is free as soon as the project is saved: followed on disk.
    androidx.compose.runtime.LaunchedEffect(set, inProject) {
        while (true) {
            val (users, open) = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                val onDisk = StemStore.dirFor(context, set.id) == set.dir && set.dir.isDirectory
                (if (onDisk) StemStore.usersOf(context, set.id) else null) to runCatching {
                    com.pocketstudio.app.projects.projectCatalog(context).info(com.pocketstudio.app.projects.CurrentProject.get(context))?.name
                }.getOrNull()
            }
            if (users != null) usedBy = users
            openName = open
            if (!inProject && users.isNullOrEmpty()) break
            kotlinx.coroutines.delay(500)
        }
    }
    val others = if (!inProject) usedBy else if (openName == "") emptyList() else openName?.let { usedBy - it } ?: usedBy
    if (inProject || others.isNotEmpty()) {
        ScaledAlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(tr("Morceau utilisé")) },
            text = {
                Text(songInUse(set.name, others, open = inProject, openName = openName))
            },
            confirmButton = { TextButton(onClick = onDismiss, modifier = Modifier.testTag("delete_stems_ok")) { Text(tr("OK")) } },
            modifier = Modifier.testTag("delete_stems_dialog"),
        )
    } else {
        ScaledAlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(tr("Supprimer ce morceau ?")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(tr("Les pistes séparées de « %s » seront effacées. Pour les retrouver, il faudra séparer la chanson à nouveau.", set.name))
                    // C18-remix-90: a piece without its song has no sound left: said, then it goes with it.
                    if (going > 0) Text(tr("Ses bouts de l'atelier partiront avec elle : %d.", going), color = Neon.Amber)
                }
            },
            confirmButton = {
                TextButton(onClick = { onDismiss(); onDelete() }, modifier = Modifier.testTag("delete_stems_confirm")) { Text(tr("Supprimer"), color = Neon.RedText) }
            },
            dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Annuler")) } },
            modifier = Modifier.testTag("delete_stems_dialog"),
        )
    }
}

/** « Fa mineur »: the project's key; null when its scale is « Libre ». */
fun keyLabel(h: com.pocketstudio.model.Harmony, english: Boolean): String? = when (h.scale) {
    com.pocketstudio.model.Scale.Off -> null
    // Worded as the song's (« La mineur », [SongInfo.keyLabel]), to compare at a glance.
    com.pocketstudio.model.Scale.Major -> tr("%s majeur", h.keyName(english))
    com.pocketstudio.model.Scale.Minor -> tr("%s mineur", h.keyName(english))
    else -> "${h.keyName(english)} ${tr(h.scale.label).inSentence()}"
}

/** « Ton projet : 174 BPM · Fa mineur », to compare with the song before playing it along. */
private fun projectLine(ui: RemixUi): String =
    tr("Ton morceau : %s", listOfNotNull("%.0f BPM".format(ui.projectBpm), ui.projectKey).joinToString(" · "))

@Composable
private fun StemCard(
    set: StemSet, preview: StemPreview?, inProject: Boolean, actions: RemixActions, project: String? = null, home: Boolean = false,
    /** Audit ultra round 1, n° 1: « Découper ce que je veux », right under the song (null: not here, the home's Remix). */
    cut: (() -> Unit)? = null,
    /** The song is going into the project for [cut]: its stems are loading. */
    cutWaiting: Boolean = false,
    /** F53-C, SONS-60: [cut]'s button is the thumb row's; the card keeps the line saying what it does. */
    cutAtThumb: Boolean = false,
    /** V2-042: the project plays, this song in it: the card stops it, as the song's own panel does. */
    songPlaying: Boolean = false,
    /** DIALOG-55: the home's « Faire un morceau avec cette chanson » is the thumb row's; the card keeps « Autres choix… ». */
    buildAtThumb: Boolean = false,
    /** Remix audit 1215, W1: how many of this song's pieces wait in the workshop (0: no door). */
    workshop: Int = 0,
    openWorkshop: () -> Unit = {},
) {
    var confirmDelete by rememberSaveable(set.id) { mutableStateOf(false) }
    NeonCard(modifier = Modifier.testTag("stems_${set.id}")) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                SectionLabel(set.name, asWritten = true)
                val total = set.seconds.roundToInt()
                val details = listOfNotNull(
                    "%d:%02d".format(total / 60, total % 60),
                    set.info.bpm.takeIf { it > 0 }?.let { "%.0f BPM".format(it) },
                    set.info.keyLabel,
                ).joinToString(" · ")
                Text(details, style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.testTag("song_info_${set.id}"))
            }
            IconButton(onClick = { KeptSongs.said.value = null; confirmDelete = true }, modifier = Modifier.testTag("delete_${set.id}")) {
                Icon(Icons.Filled.Delete, contentDescription = tr("Supprimer"))
            }
        }
        if (confirmDelete) DeleteStemsDialog(set, inProject, workshop.takeIf { actions.board.cutShelf() != null }, onDelete = { actions.delete(set) }, onDismiss = { confirmDelete = false })
        val kept by KeptSongs.said.collectAsState()
        // S-33-6: the reason followed on disk while it is said: another one is said in its place, none and the words go.
        val context = androidx.compose.ui.platform.LocalContext.current
        androidx.compose.runtime.LaunchedEffect(set, kept?.first == set.id) {
            while (KeptSongs.said.value?.first == set.id) {
                kotlinx.coroutines.delay(500)
                val said = KeptSongs.said.value?.takeIf { it.first == set.id } ?: break
                val (onDisk, why) = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    (StemStore.dirFor(context, set.id) == set.dir && set.dir.isDirectory) to StemStore.refusal(context, set)
                }
                if (!onDisk) break
                val now = why?.takeIf { (it as? Kept.Until)?.let { u -> u.at <= System.currentTimeMillis() } != true }
                KeptSongs.said.compareAndSet(said, now?.let { set.id to it })
            }
        }
        kept?.takeIf { it.first == set.id && (it.second as? Kept.Until)?.let { u -> u.at <= System.currentTimeMillis() } != true }?.let { (_, why) ->
            Text(
                keptWhy(set.name, why), style = MaterialTheme.typography.bodyMedium, color = Neon.Amber,
                modifier = Modifier.testTag("song_kept_${set.id}").semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
        if (!inProject && project != null) {
            Text(project, style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.testTag("song_project_${set.id}"))
        }
        // Audit ultra round 1, n° 1 (three testers went to the Mode pro for nothing): cutting the song into
        // pieces for the pads is right here, first, in the Mode simple too, with no « Jouer avec le projet » before.
        if (cut != null) {
            if (!cutAtThumb) Button(onClick = cut, enabled = !cutWaiting, modifier = Modifier.fillMaxWidth().testTag("cut_song_${set.id}")) {
                Icon(Icons.Filled.ContentCut, contentDescription = null)
                Text(" " + if (cutWaiting) tr("Chargement des pistes…") else tr("Découper ce que je veux"))
            }
            Text(
                tr("Choisis des bouts de chaque piste et mets-les sur tes pads, dans le Live ou sur une piste."),
                style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.testTag("cut_song_hint_${set.id}"),
            )
        }
        // Remix audit 1215, W1: the pieces already cut from this song, one touch away (they are kept, song by song).
        if (workshop > 0) {
            TextButton(onClick = openWorkshop, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("workshop_door_${set.id}")) {
                Text(trCount(workshop, "L'atelier · 1 bout ›", "L'atelier · %d bouts ›"), modifier = Modifier.fillMaxWidth())
            }
        }
        if (!inProject && home) {
            // Chantier 10 (G16, recette tel-15): one big button does the recommended thing; the other ways behind it.
            if (!buildAtThumb) Button(onClick = { actions.buildSong(set) }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("build_${set.id}")) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                Text(tr("Faire un morceau avec cette chanson"), modifier = Modifier.padding(start = 8.dp))
            }
            TextButton(onClick = { actions.useSong(set) }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("use_${set.id}")) {
                Text(tr("Autres choix…"))
            }
        } else if (!inProject) {
            val use: @Composable () -> Unit = { Text(tr("Jouer avec mon morceau")) }
            if (cut != null) OutlinedButton(onClick = { actions.useSong(set) }, modifier = Modifier.fillMaxWidth().testTag("use_${set.id}")) { use() }
            else Button(onClick = { actions.useSong(set) }, modifier = Modifier.fillMaxWidth().testTag("use_${set.id}")) { use() }
        }
        val playing = preview?.playing == true
        val heard = playing || songPlaying
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { if (playing) actions.pause() else if (songPlaying) actions.togglePlay() else actions.playAll(set) },
                enabled = heard || preview?.loading != true,
                modifier = Modifier.testTag("listen_${set.id}"),
            ) {
                Icon(if (heard) Icons.Filled.Stop else Icons.Filled.PlayArrow, contentDescription = null, tint = if (heard) Neon.Acid else Neon.Cyan)
                Text(" " + if (heard) tr("Arrêter") else tr("Écouter"), color = if (heard) Neon.Acid else Neon.Cyan)
            }
            val clockText = when {
                preview?.loading == true -> tr("Chargement…")
                playing && preview.frames > 0 -> "${clock(preview.position.coerceAtLeast(0))} / ${clock(preview.frames)}"
                else -> tr("Allume ou coupe chaque piste, même en pleine lecture.")
            }
            Text(clockText, style = if (playing) MonoStyle else MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.weight(1f))
        }
        if (playing && preview.frames > 0) {
            LinearProgressIndicator(
                progress = { (preview.position.coerceAtLeast(0).toFloat() / preview.frames).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth(), color = Neon.Acid, trackColor = Neon.SurfaceHigh,
            )
        }
        // One big switch per part: lit = heard. Switching never stops the others.
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Demucs.STEMS.forEachIndexed { i, stem ->
                val on = preview != null && preview.on.getOrElse(i) { false }
                val lit = on && playing
                Button(
                    onClick = { actions.toggleStem(set, i) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (lit) Neon.Acid else if (on) Neon.SurfaceHigh else Neon.Surface,
                        contentColor = if (lit) androidx.compose.ui.graphics.Color(0xFF14210F) else if (on) Neon.TextPrimary else Neon.TextSecondary,
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (on) Neon.Acid else Neon.Outline),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(2.dp),
                    // Lot F52, DIALOG-54: TalkBack says whether the part plays (« Active ») or is muted (« Coupée »).
                    modifier = Modifier.weight(1f).height(56.dp).testTag("stem_${set.id}_$stem").semantics {
                        role = Role.Switch
                        // T15-R14: nothing playing, no part is muted: « À l'arrêt ».
                        stateDescription = if (on) tr("Active") else if (playing) tr("Coupée") else tr("À l'arrêt")
                    },
                ) {
                    Text(StemStore.label(stem), fontSize = 13.sp, maxLines = 1, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
            }
        }
    }
}

private const val SAMPLE_RATE = 48_000

private fun clock(frames: Long): String {
    val s = (frames / SAMPLE_RATE).toInt()
    return "%d:%02d".format(s / 60, s % 60)
}

/** A stem's waveform: played part bright, playhead in white, start point in green. Tap to move the start. */
@Composable
private fun Waveform(peaks: FloatArray, playhead: Float, start: Float, dimmed: Boolean, onTap: (Float) -> Unit, modifier: Modifier = Modifier) = com.pocketstudio.ui.LeftToRight {
    val bright = if (dimmed) Neon.TextSecondary.copy(alpha = 0.4f) else Neon.Cyan
    val dark = bright.copy(alpha = 0.35f)
    val head = Neon.TextPrimary
    val mark = Neon.Acid
    Canvas(
        modifier
            .fillMaxWidth()
            .height(44.dp)
            .pointerInput(Unit) { detectTapGestures { offset -> onTap(offset.x / size.width) } },
    ) {
        if (peaks.isEmpty()) return@Canvas
        val step = size.width / peaks.size
        val mid = size.height / 2
        peaks.forEachIndexed { i, p ->
            val x = i * step
            val h = (p * mid).coerceAtLeast(1f)
            val played = playhead >= 0 && x / size.width <= playhead
            drawLine(if (played) bright else dark, Offset(x, mid - h), Offset(x, mid + h), strokeWidth = maxOf(1f, step * 0.7f))
        }
        if (start in 0f..1f) drawLine(mark, Offset(start * size.width, 0f), Offset(start * size.width, size.height), strokeWidth = 3f)
        if (playhead in 0f..1f) drawLine(head, Offset(playhead * size.width, 0f), Offset(playhead * size.width, size.height), strokeWidth = 4f)
    }
}



/** Whether the song really is fitted to the project's tempo: asked for, and the two not too far apart (C18-remix-125). */
internal fun songFits(followTempo: Boolean, songBpm: Double, projectBpm: Double): Boolean =
    followTempo && (projectBpm <= 0 || songBpm / projectBpm in 0.5..2.0)

/** The line under a song in the project: its tempo against the song's (G-7); too far apart, it is not fitted (C18-remix-125). */
internal fun tempoLine(followTempo: Boolean, songBpm: Double, projectBpm: Double): String =
    if (songFits(followTempo, songBpm, projectBpm)) tr("La chanson (%s BPM) se cale sur le tempo de ton morceau (%s BPM), sans changer de hauteur.", bpm(songBpm), bpm(projectBpm))
    else tr("Ton morceau est à %s BPM, la chanson à %s BPM : les pistes gardent leur vitesse et se décalent.", bpm(projectBpm), bpm(songBpm))

/** A tempo as people say it: « 120 », or « 120,5 » with the language's decimal mark. */
private fun bpm(v: Double): String =
    if (v == Math.rint(v)) v.toLong().toString() else String.format(com.pocketstudio.model.i18n.I18n.lang.locale, "%.1f", v)

/** Step 5a: the song's colour, the same on every screen (its chip in Sons, its folder in Structure, its strip, its Live column). */
val SONG_COLOR = androidx.compose.ui.graphics.Color(0xFFBA68C8)

/** The colour of stem [stem] (engine order: drums, bass, other, vocals) on every screen. */
fun stemColor(stem: Int): androidx.compose.ui.graphics.Color =
    // Tour 10, mo29: a stem keeps its sound family's colour, the same as on the Stems board (drums, bass, other, vocals).
    com.pocketstudio.app.sounds.SoundLooks.of(
        when (stem) { 0 -> "batterie"; 1 -> "basse"; 2 -> "claviers"; else -> "voix" },
    ).color

/**
 * Step 5a, Mix: « Les 4 pistes de Boys » under the console: each stem's volume, Solo and Muet,
 * voice first; the whole song goes through its strip (« Boys », with its effects) above.
 */
@Composable
fun SongTracksCard(
    remix: Remix,
    setVolume: (Int, Float) -> Unit,
    toggleMute: (Int) -> Unit,
    toggleSolo: (Int) -> Unit,
) {
    val name = remix.name.ifBlank { tr("Remix") }
    NeonCard(accent = SONG_COLOR, modifier = Modifier.testTag("song_tracks")) {
        SectionLabel(tr("Les 4 pistes de %s", name), color = SONG_COLOR)
        Text(
            tr("Toute la chanson passe par la tranche « %s » du mixeur, avec ses effets. Ici, chaque piste a son volume, son casque (l'écouter seule) et son haut-parleur (la couper).", name),
            style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
        )
        Remix.SHOWN_ORDER.forEach { i ->
            val m = remix.stems.getOrElse(i) { com.pocketstudio.model.StemMix() }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                androidx.compose.foundation.layout.Box(
                    Modifier.size(10.dp).background(stemColor(i), androidx.compose.foundation.shape.CircleShape),
                )
                Text(StemStore.label(Demucs.STEMS[i]), Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                // V2-218: the slider's value, in writing.
                Text(
                    com.pocketstudio.model.i18n.percent((m.volume * 100).roundToInt()), style = MaterialTheme.typography.labelLarge, color = Neon.TextSecondary,
                    modifier = Modifier.testTag("song_stem_value_$i"),
                )
                com.pocketstudio.app.ui.MuteToggle(m.mute, StemStore.label(Demucs.STEMS[i]), "song_stem_mute_$i") { toggleMute(i) }
                com.pocketstudio.app.ui.SoloToggle(m.solo, StemStore.label(Demucs.STEMS[i]), "song_stem_solo_$i", color = Neon.Acid) { toggleSolo(i) }
            }
            ProSlider(value = m.volume, onValueChange = { setVolume(i, it) }, label = tr("Volume de %s", StemStore.label(Demucs.STEMS[i])), valueText = com.pocketstudio.model.i18n.percent((m.volume * 100).roundToInt()), modifier = Modifier.testTag("song_stem_volume_$i"))
        }
    }
}

/** C18-remix-132: a screen covered the studio since the Remix page was last built (main thread; the page takes it once). */
internal object CutLeft {
    private var left = false

    fun say() { left = true }

    fun take(): Boolean = left.also { left = false }
}
