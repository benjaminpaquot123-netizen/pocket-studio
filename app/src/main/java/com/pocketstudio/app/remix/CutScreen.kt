package com.pocketstudio.app.remix

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FirstPage
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LastPage
import androidx.compose.material.icons.filled.Loop
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.ViewDay
import androidx.compose.material.icons.filled.ViewStream
import com.pocketstudio.ui.ScaledDropdownMenu
import com.pocketstudio.ui.fadingVerticalEdges
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.getValue
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.zIndex
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.CutMagnet
import com.pocketstudio.model.PieceUse
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.i18n.trCount
import com.pocketstudio.separation.Demucs
import com.pocketstudio.ui.LocalFolding
import com.pocketstudio.ui.MonoStyle
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.SectionLabel
import com.pocketstudio.ui.pillColors
import kotlinx.coroutines.launch

/*
 * Lot C (Benjamin's n° 24, mockup docs/maquettes/decoupe-deux.png, « C'est parfait »): « Découper
 * la chanson », cutting a stem into pieces the way a sampler slices: the stem chosen on top, the
 * whole song small, the part shown big with its numbered pieces; auto cuts, magnet, undo; « Couper
 * ici », « Début », « Fin », « Enlever », « Boucle »; the pieces listed, each heard in one touch,
 * ticked, then sent together to the pads, the Live, « Ma bibliothèque » or a track (through the
 * board's [StemBoardActions]: [StemDestination] only).
 */

/** The cut screen's state for [ui], from the cuts the project kept, keeping each change in it. */
@Composable
fun rememberCutModel(ui: StemBoardUi, actions: StemBoardActions): CutModel {
    // Lot F51, SONS-09: back on the screen, the mode and the stem of last time (the pieces chosen are in the cuts kept).
    val context = LocalContext.current
    val model = remember(ui.setId, ui.frames) { CutVisits.outlive(actions, context); openCutModel(ui, actions) }
    LaunchedEffect(model, actions) {
        androidx.compose.runtime.snapshotFlow { model.mode to model.stem }.collect { (mode, stem) -> CutVisits.keep(actions, ui.setId, mode, stem) }
    }
    // V1-031: leaving for another tab keeps what ↶ knows (a stem or a mode changed since the last cut included).
    androidx.compose.runtime.DisposableEffect(model, actions) { onDispose { CutVisits.keepPast(actions, ui.setId, model.past()) } }
    return model
}

/** The cut screen's state for [ui] as it opens (outside composition, so a test opens it as the screen does). */
internal fun openCutModel(ui: StemBoardUi, actions: StemBoardActions): CutModel {
    val last = CutVisits.last(actions, ui.setId)
    var opened: CutModel? = null
    val save: (com.pocketstudio.model.SongCuts) -> Unit = { cuts ->
        // V2-020: where the gesture stands among the project's own steps.
        CutHand.saving(opened, cuts, actions::saveCuts)
        opened?.let { CutVisits.keepPast(actions, ui.setId, it.past()) }
    }
    return CutModel(ui.setId, ui.frames, ui.bpm, ui.firstBeat, actions.savedCuts(ui.setId, ui.frames), save, mode = last?.first ?: AutoCut.Selection, shelf = actions.cutShelf(), title = ui.name)
        .also { m ->
            opened = m
            last?.second?.let { m.stem = it }
            CutVisits.past(actions, ui.setId)?.let(m::recall)
        }
}

/**
 * V2-020: where a step of the cut screen's ↶ stands among the project's: [top], the project's step on top once it was
 * made (a weak hold: no old project kept; null: none), and whether it [made] that step itself. Taken back, [depth] is
 * how many steps the project was left with: « Rétablir » finds its turn there.
 */
internal class CutMark(top: Any?, val made: Boolean) {
    private val top = top?.let { java.lang.ref.WeakReference(it) }
    var depth = 0
    fun on(now: Any?): Boolean = if (top == null) now == null else now != null && top.get() === now
}

/**
 * T18-11, V2-020: « Je touche « Annuler » après une coupe : cette coupe est défaite, et « Rétablir » la remet. » The cut
 * screen and the project each have their ↶; the bars show one: whose turn it is, the last gesture made. A cut that made
 * a step of the project goes back with it: nothing is left behind to come back later.
 */
internal object CutHand {
    /** The cut screen shown. */
    class Open(val model: CutModel, val undo: () -> Unit, val redo: () -> Unit)

    /** The project's own steps. */
    class Song(
        /** The last one's identity (null: none), and how many there are. */
        val top: () -> Any?,
        val depth: () -> Int,
        val canRedo: () -> Boolean,
        /** No take being made: a step may go back. */
        val free: () -> Boolean,
        val undo: () -> Unit,
        val redo: () -> Unit,
        /** The project's cuts follow, without a step. */
        val keep: (com.pocketstudio.model.SongCuts) -> Unit,
        /** How many times the project's ↶ or ↷ changed its cuts. */
        val cutsBack: () -> Int,
    ) {
        /** The [cutsBack] the screen has followed by itself: it need not open again on the project's cuts. */
        var followed = -1
    }

    var open by androidx.compose.runtime.mutableStateOf<Open?>(null)
    var song: Song? = null

    /** The project's step on top as ↶ and ↷ (or a cut) left it: another one there is a new gesture on the song. */
    private var settled = CutMark(null, false)
    private var quiet = false

    /** The screen keeps its [cuts] in the project (by [save], which may make a step). */
    fun saving(model: CutModel?, cuts: com.pocketstudio.model.SongCuts, save: (com.pocketstudio.model.SongCuts) -> Unit) {
        val song = song ?: return save(cuts)
        val before = song.top()
        val still = settled.on(before)
        if (quiet) song.keep(cuts) else save(cuts)
        val made = song.top() !== before
        if (model?.unmarked == true) model.markLast(CutMark(song.top(), made))
        if (still) settled = CutMark(song.top(), false)
    }

    private fun quietly(change: () -> Unit) {
        quiet = true
        try { change() } finally { quiet = false }
    }

    private fun settle(song: Song) { settled = CutMark(song.top(), false) }

    /** ↶'s turn is the cut screen's: its last gesture is the last one made. */
    fun undoIsCut(): Boolean {
        val song = song ?: return false
        return open?.model?.lastMark?.on(song.top()) == true
    }

    /** The cut screen's last gesture goes back, with the step of the project it made; false: not its turn. */
    fun undo(): Boolean {
        val song = song ?: return false
        val here = open ?: return false
        if (!settled.on(song.top())) here.model.forgetRedo()
        val mark = here.model.lastMark?.takeIf { it.on(song.top()) } ?: return false
        if (!song.free()) return true
        if (mark.made) {
            song.undo()
            if (mark.on(song.top())) return true
        }
        quietly(here.undo)
        mark.depth = song.depth()
        song.followed = song.cutsBack()
        settle(song)
        return true
    }

    /** ↷'s turn is the cut screen's. */
    fun redoIsCut(): Boolean {
        val song = song ?: return false
        val model = open?.model ?: return false
        if (!model.canRedo || !settled.on(song.top())) return false
        val mark = model.nextMark ?: return false
        return mark.depth == song.depth() && (!mark.made || song.canRedo())
    }

    /** What the cut screen last took back is there again, with the step of the project it made; false: not its turn. */
    fun redo(): Boolean {
        val song = song ?: return false
        val here = open ?: return false
        val mark = here.model.nextMark
        if (mark == null || !redoIsCut()) return false
        if (!song.free()) return true
        if (mark.made) {
            val before = song.top()
            song.redo()
            if (song.top() === before) return true
        }
        quietly(here.redo)
        here.model.markLast(CutMark(song.top(), mark.made))
        song.followed = song.cutsBack()
        settle(song)
        return true
    }

    /** The song's own ↶ or ↷, whose turn it is: [step]. What the cut screen can give again waits for its turn. */
    fun songStep(step: () -> Unit) {
        step()
        song?.let(::settle)
    }
}

/** V2-020: the cut screen's gestures are told from the song's by [vm]'s own steps, while the Remix page is shown. */
@Composable
internal fun rememberCutHandSong(vm: com.pocketstudio.app.rhythm.RhythmViewModel): CutHand.Song {
    val here = remember(vm) {
        val session = vm.session
        CutHand.Song(
            top = { session.undoTop }, depth = { session.undoDepth }, canRedo = { session.canRedo.value },
            free = { !vm.recording.value && vm.audioRecording.value == null && !vm.takeSaving.value && !vm.performanceTaking },
            undo = vm::undo, redo = vm::redo,
            // A song of the library cut apart is the workshop's only, as when it is saved.
            keep = { cuts ->
                val apart = vm.apartBoard.value?.setId == cuts.setId && cuts.setId != vm.project.value.remix.setId
                if (!apart) session.editQuietly { it.copy(songCuts = cuts) }
            },
            cutsBack = { vm.cutsBack.value },
        )
    }
    androidx.compose.runtime.DisposableEffect(here) {
        CutHand.song = here
        onDispose { if (CutHand.song === here) CutHand.song = null }
    }
    // S-49-3: a piece is sent from the workshop too, the cut never opened: its mark is kept from here on, and a send cut
    // short is said on whatever the page opens (the cut and the board, when they open at once, say it themselves).
    val context = LocalContext.current
    remember(here) { CutVisits.outlive(vm.stemBoard, context) }
    LaunchedEffect(here) {
        CutVisits.cutShortText(vm.stemBoard)?.let { android.widget.Toast.makeText(context, it, android.widget.Toast.LENGTH_LONG).show() }
    }
    return here
}

/** The order of the stem chips: the voice first, as on the mockup. */
private val CHIP_ORDER = listOf(3, 0, 1, 2)

/** Where « Un bout » is shown across the curve (0.5: the middle): a little left, its « Fin » bar nearer a left thumb. */
private const val SPAN_CENTRE = 0.4

/** The overview's height (the whole song, small). */
private val OVERVIEW_HEIGHT = 40.dp

/** F20-B, CMA-03: under this height the cut screen (« Un bout », portrait) folds its overview. */
private val OVERVIEW_ROOM = 640.dp

/**
 * F20-B, CMA-03: the overview folded into a thin « Vue d'ensemble ▾ » line (a 48 dp touch), closed at first; a touch
 * opens it right under the line, brought into view.
 */
@Composable
private fun OverviewFold(overview: @Composable (Modifier) -> Unit) {
    var open by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    val shown = androidx.compose.runtime.remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
    Column(Modifier.fillMaxWidth().bringIntoViewRequester(shown)) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 48.dp)
                .toggleable(value = open, role = androidx.compose.ui.semantics.Role.Switch) { open = it }
                .testTag("cut_overview_fold"),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(tr("Vue d'ensemble"), style = MaterialTheme.typography.labelLarge, color = Neon.TextSecondary)
            Icon(if (open) Icons.Filled.ArrowDropUp else Icons.Filled.ArrowDropDown, contentDescription = null, tint = Neon.TextSecondary)
        }
        if (open) {
            overview(Modifier.fillMaxWidth().height(OVERVIEW_HEIGHT))
            LaunchedEffect(Unit) {
                androidx.compose.runtime.withFrameNanos { }
                shown.bringIntoView()
            }
        }
    }
}

/** F20-B, CMA-05: how long a message after a send stays on its own (about four seconds, read twice over). */
internal const val MESSAGE_SHOWN_MS = 4_000L

/**
 * Remix audit 1215, P8: a message that offers « Voir » stays longer (Material's snackbar with an action: about ten
 * seconds), time to read it and reach the button; the next touch still takes it away (CMA-05).
 */
internal const val MESSAGE_WITH_ACTION_MS = 10_000L

@Composable
fun CutScreen(
    ui: StemBoardUi,
    actions: StemBoardActions,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    model: CutModel = rememberCutModel(ui, actions),
    view: StemBoardView = rememberStemBoardView(ui),
    /** Remix audit 1215, P8: « Voir » after « Sur une piste » (the song, where the piece went); null: no button. */
    onSee: (() -> Unit)? = null,
    /** Remix audit 1215, W2: « Voir » after « 4 bouts rangés dans l'atelier » (null: no button). */
    onWorkshop: (() -> Unit)? = null,
    /** V1-120: « Voir » after a piece on a live pad or in the Live (the Live), on a drum pad (the kit's pads); null: no button. */
    onLive: (() -> Unit)? = null,
    onDrums: (() -> Unit)? = null,
) {
    androidx.activity.compose.BackHandler(onBack = { actions.stop(); onClose() })
    val levels = remember(ui.setId, ui.frames, ui.peaks) { BoardPeaks(Demucs.STEMS.size) }
    LaunchedEffect(levels) { levels.load(ui.peaks, ui.peaksContext) }
    val work = actions.state.collectAsState()
    // Review of tour 7 (m2): the router publishes the play head every 33 ms; the screen reads only what it shows.
    val pick by remember(work) { derivedStateOf { work.value.pick } }
    pick?.let { p -> PadPickDialog(p.names, actions::pickPad) { CutVisits.notSent(actions, p.sels); actions.dismissPick() } }
    val busy by remember(work) { derivedStateOf { work.value.busy } }
    val message by remember(work) { derivedStateOf { work.value.message } }
    // Remix code 1215, R1: « Un bout » is let go only once it really arrived somewhere.
    val arrived by remember(work) { derivedStateOf { work.value.arrived } }
    LaunchedEffect(arrived) { arrived?.let { model.arrived(it.sel); CutVisits.arrived(actions, it) } }
    val seeOf = remember(actions, onSee, onLive, onDrums) { { now: StemBoardState -> whereToSee(actions, now, onSee, onLive, onDrums) } }
    val see = remember(work, seeOf) { derivedStateOf { seeOf(work.value) != null } }
    val scope = rememberCoroutineScope()
    // C18-remix-09: one search at a time, the last one asked for.
    /** The search under way on each stem: an auto cut asked for goes on while another stem is shown (S-39-6). */
    val searches = remember(model) { androidx.compose.runtime.mutableStateMapOf<Int, CutSearch>() }
    val finding by remember(model, searches) { derivedStateOf { model.stem in searches } }
    androidx.compose.runtime.DisposableEffect(searches) { onDispose { searches.values.toList().forEach { it.job.cancel() } } }
    /** What was found on a stem while another one was shown: it lands when that stem is back. */
    val waiting = remember(model) { HashMap<Int, () -> Unit>() }
    /** Where a message too long for its place is read. */
    val reading = rememberScrollState()
    val heardLine = remember(model, work) { HeardLine(model, work) }
    val sound by remember(work) { derivedStateOf { work.value.playing } }
    LaunchedEffect(heardLine, sound) { heardLine.follow() }
    // C18-remix-82: the part « Un bout » brought into view by itself, in frames: no zoom of the user's.
    val shownAlone = remember(view) { doubleArrayOf(-1.0) }
    var note by remember { mutableStateOf<String?>(null) }
    // Remix audit 1215, W2: a cut that adds pieces to the workshop says how many wait there, with « Voir ». The count
    // on arrival is the base (nothing said); a rise says it for a while, the next touch or « OK » takes it away.
    val shelfStore = remember(actions) { actions.cutShelf() }
    val noShelf = remember { kotlinx.coroutines.flow.MutableStateFlow(com.pocketstudio.model.CutShelf()) }
    val shelfNow by (shelfStore?.shelf ?: noShelf).collectAsState()
    val shelfCount = shelfNow.song(ui.setId)?.pieces?.size ?: 0
    var shelved by remember { mutableStateOf<Int?>(null) }
    // R5: the count of the song open now; another song opened starts again from its own count, never news.
    val shelfBase = remember(ui.setId) { intArrayOf(-1) }
    LaunchedEffect(ui.setId, shelfCount) {
        val before = shelfBase[0]
        shelfBase[0] = shelfCount
        // A song opened (or none to show) clears what the song of before said: its wait was cancelled with it.
        if (before < 0 || onWorkshop == null || shelfCount <= before) { shelved = null; return@LaunchedEffect }
        // V1-204: the pieces of the track shown that are there (V1-035: those asked for); a passage, the one just kept.
        shelved = if (model.single) shelfCount - before else model.askedCount
        kotlinx.coroutines.delay(MESSAGE_WITH_ACTION_MS)
        shelved = null
    }
    // F20-B, CMA-05 (its acceptance sentence wins over tour 8 R): a message after a send leaves alone after a few
    // seconds, or at the end of the next touch; « OK » still closes it sooner. A work under way (busy) stays.
    // Lot F51, SONS-09 (its acceptance sentence wins over tour 8 R, which kept a message from before on arrival without
    // moving the column, CutStaleMessageTest): a message left from before is not shown again on arrival.
    // S-49-3: a send cut short by the app closing is news, not a message from before: said once that one is gone.
    val cutShort = remember(actions) { CutVisits.cutShort(actions) }
    LaunchedEffect(Unit) {
        work.value.let { if (it.message != null && it.busy == null) actions.dismissMessage() }
        cutShort()
    }
    LaunchedEffect(message, busy) {
        if (message != null && busy == null) {
            // P8: the newer word wins: an older note (an auto cut that found nothing) no longer hides what a send says.
            note = null
            kotlinx.coroutines.delay(if (see.value) MESSAGE_WITH_ACTION_MS else MESSAGE_SHOWN_MS)
            actions.dismissMessage()
        }
    }

    /**
     * Looks for the cuts of [mode], in the place of the search under way; [then] gets them unless another came since,
     * [keep] too, whatever stem is shown by then.
     */
    fun look(stem: Int, mode: AutoCut, from: Long, to: Long, asked: Boolean, keep: (List<LongRange>) -> Unit = {}, then: (List<LongRange>?) -> Unit) {
        searches.remove(stem)?.job?.cancel()
        waiting.remove(stem)
        // First cuts nobody asked for are not sought on a stem left: only what was asked goes on there.
        searches.filterValues { !it.asked }.keys.toList().forEach { searches.remove(it)?.job?.cancel() }
        note = null
        lateinit var mine: kotlinx.coroutines.Job
        mine = scope.launch(start = kotlinx.coroutines.CoroutineStart.LAZY) {
            var wanted = false
            val found = try { actions.autoCuts(ui.setId, stem, mode, from, to) } finally { if (searches[stem]?.job === mine) { wanted = true; searches.remove(stem) } }
            if (!wanted) return@launch
            if (!found.isNullOrEmpty()) keep(found)
            if (model.stem == stem) then(found) else if (asked) waiting[stem] = { then(found) }
        }
        searches[stem] = CutSearch(mine, asked)
        mine.start()
    }

    /** The user's own zoom: not the one « Un bout » made to show its two bars. */
    fun zoomedByHand() = view.zoomedIn && kotlin.math.abs(view.width * view.framesPerPx - shownAlone[0]) > 1.0 + shownAlone[0] * 0.001

    /** Auto cuts [mode] on the part shown (the whole song when the user zoomed nothing). */
    fun autoCut(mode: AutoCut) {
        if (mode == AutoCut.Bars && !model.hasGrid) {
            note = tr("Le tempo de la chanson n'est pas connu : pas de mesures. Essaie Phrases ou Attaques.")
            return
        }
        val part = zoomedByHand()
        val from = if (part) view.start.toLong() else 0L
        val to = if (part) (view.start + view.width * view.framesPerPx).toLong() else ui.frames
        val stem = model.stem
        fun bounds() = model.pieces.map { Triple(it.start, it.end, it.loop) }
        val before = bounds()
        look(stem, mode, from, to, asked = true) { found ->
            when {
                found == null -> note = tr("Les pistes de cette chanson ne sont plus sur l'appareil : sépare-la à nouveau.")
                found.isEmpty() -> note = tr("Aucune coupe trouvée ici : la piste est presque muette.")
                // C18-remix-10: cut by hand meanwhile: those pieces stay, and the menu says what they are.
                bounds() != before -> if (!model.single) model.mode = model.auto
                else -> {
                    val lost = com.pocketstudio.model.Cuts.barsStop(found, to)?.takeIf { mode == AutoCut.Bars }?.let(model::piecesAfter) ?: 0
                    model.applyAuto(mode, from, to, found)
                    // Refused, the menu goes back to what made the pieces still there; landed late (S-39-6), it says what came.
                    if (model.refused != null || !model.single) model.mode = model.auto
                    // S-39-5, S-09-4: all that is to be known, not only the first thing.
                    note = refusalText(model.refused) ?: listOfNotNull(
                        stopText(mode, found, to),
                        if (lost > 0) tr("Les bouts placés après sont enlevés : ↶ les remet.") else null,
                        if (part) tr("Seule la partie montrée est coupée : dézoome pour couper toute la chanson.") else null,
                    ).takeIf { it.isNotEmpty() }?.joinToString(" ")
                }
            }
        }
    }

    /** A stem never cut: its own auto cuts on the whole song (the voice in phrases), « Un bout » around the first. */
    fun firstCuts() {
        val stem = model.stem
        val mode = model.defaultAuto(stem)
        fun place(found: List<LongRange>?) {
            when {
                found == null -> note = tr("Les pistes de cette chanson ne sont plus sur l'appareil : sépare-la à nouveau.")
                found.isEmpty() -> note = tr("Aucune coupe trouvée ici : la piste est presque muette.")
                // S-39-6: with nothing to say of its own, it leaves the answer being read.
                !model.single && !model.cutYet -> stopText(mode, found, ui.frames)?.let { note = it }
            }
            model.firstCuts(mode, 0L, ui.frames, found.orEmpty(), view.start.toLong())
        }
        // S-39-7: found on an earlier visit: there at once. Nothing of it is written anywhere.
        val key = "${ui.setId}/$stem/$mode/${ui.frames}"
        CutVisits.found(actions, key)?.let { return place(it) }
        look(stem, mode, 0L, ui.frames, asked = false, keep = { CutVisits.keepFound(actions, key, it) }, then = ::place)
    }

    // A stem never cut gets its own auto cuts the first time it is shown (the voice in phrases);
    // one cut before (a project of before « Un bout ») gets its « Un bout » on its first piece.
    // S-39-6: what was asked for there before another stem was shown comes first.
    LaunchedEffect(model.stem) {
        val answered = waiting.remove(model.stem)?.let { it(); note }
        if (model.cutYet) model.ensureSpan(view.start.toLong()) else if (searches[model.stem]?.asked != true) firstCuts()
        // Nothing was found: that answer is read, whatever its first cuts do meanwhile.
        if (answered != null) note = answered
    }

    // « Un bout » brought into view (the whole song small would put its two bars together).
    val placed = model.span
    LaunchedEffect(model.stem, placed != null, view.width > 0f, model.single) {
        if (model.single && placed != null && view.width > 0f && !view.zoomedIn) {
            // Tour 7, lot 2 D2 (2c #33, es, left thumb): the piece a little left of the middle, so its « Fin » bar comes
            // nearer the thumb (a span centred put it at three quarters of the width, out of a left thumb's reach).
            view.show(placed.start, placed.end, minFrames = 4L * BOARD_RATE, centre = SPAN_CENTRE)
            // The orange line on « Début »: ▶ starts there, « Début ici » never sends a bar off screen.
            model.headTo(placed.start)
            shownAlone[0] = view.width * view.framesPerPx
        }
    }

    /** « Un bout »: a bar let go is heard at once (Début: the piece; Fin: its last two seconds). */
    fun letGo(end: Boolean) {
        if (!model.single) return
        model.previewAfter(end)?.let { actions.play(it) }
    }

    /** S-46-1: what is heard is a piece that loops: once ↶ takes its loop back, it goes round no more. */
    fun loopedNow(): Boolean = work.value.playing?.let { p -> model.pieces.indices.any { model.pieces[it].loop && heardAlone(p, model.selection(it)) } } == true

    /** ↶: what was said goes; back on another stem, its sound stops as with the stem's own button. */
    fun takeBack() {
        note = null
        val shown = model.stem
        val turning = loopedNow()
        model.undo()
        if (model.stem != shown || turning && !loopedNow()) actions.stop()
    }

    /** V2-020, « Rétablir » at the thumb: as [takeBack], the other way. */
    fun giveAgain() {
        note = null
        val shown = model.stem
        val turning = loopedNow()
        model.redo()
        if (model.stem != shown || turning && !loopedNow()) actions.stop()
    }
    androidx.compose.runtime.DisposableEffect(model, actions) {
        val here = CutHand.Open(model, ::takeBack, ::giveAgain)
        CutHand.open = here
        onDispose { if (CutHand.open === here) CutHand.open = null }
    }

    /** The « Coupes » menu: « Un bout », or the pieces of [mode] (made again, unless they are what « Un bout » left). */
    fun pick(mode: AutoCut) {
        if (mode == AutoCut.Selection) {
            note = null
            // C18-remix-09: « Un bout » asked for last: the pieces still looked for are no longer wanted.
            if (model.cutYet) {
                searches.remove(model.stem)?.job?.cancel()
            } else if (searches[model.stem]?.asked == true) {
                // The stem has no cuts at all yet: its own first ones are looked for instead, « Un bout » around them.
                model.mode = mode
                return firstCuts()
            }
            model.mode = mode
            model.ensureSpan(view.start.toLong())
            return
        }
        if (mode == AutoCut.Bars && !model.hasGrid) return autoCut(mode)
        // C18-remix-152: no piece at all (the last one was taken back for « Un bout ») is nothing to come back to.
        val back = model.single && model.cutYet && model.auto == mode && model.pieces.isNotEmpty()
        if (back) model.askForPieces()  // before the mode: ↶ comes back to « Un bout »
        model.mode = mode
        if (!back) return autoCut(mode)
        note = stopText(mode, model.pieces.map { it.start until it.end }, ui.frames)
    }

    CompositionLocalProvider(LocalFolding provides false) {
        androidx.compose.foundation.layout.BoxWithConstraints(modifier.fillMaxSize().background(Neon.Background).testTag("cut_screen")
            .pointerInput(actions) {
                // The next touch, once lifted, takes the message away (never consumed: the touch does its own work too).
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    do {
                        val e = awaitPointerEvent(PointerEventPass.Initial)
                    } while (e.changes.any { it.pressed })
                    // A long message slid to read its end is not taken away by that very finger.
                    if (reading.isScrollInProgress && reading.maxValue > 0) return@awaitEachGesture
                    val w = work.value
                    if (w.message != null && w.busy == null) actions.dismissMessage()
                    // A note of this screen goes the same way (V1-099: laid over the screen, it must not stay there).
                    note = null
                    shelved = null
                }
            }) {
            // The phone turned (little height): the curve on the left, the buttons on the right.
            // Remix v37.4, n° 4b: a small screen lying down (480 dp) left the curve's column ~100 dp next to the 360 dp side
            // column, and « Pince pour zoomer » broke over lines beside the overview. Under 620 dp the screen stays upright.
            val wide = maxWidth > maxHeight && maxHeight < 560.dp && maxWidth >= 620.dp
            // Audit ultra round 3, zone 1, n° 9 (seat B c, Mode simple, phone): under the app's bars the curve had ~250 dp;
            // the curve's fixed 210 dp pushed « Coupes », the tools and the pieces' list out (no way back to « Un bout », no
            // piece to tick). Little room: everything stays, the curve shorter, the column scrolls.
            // Lot REMIX-SON-V377 (D4): on the reference phone (392×852) the cut that takes the bars' room has 700 dp; the
            // fixed rows left the curve 61 dp and no piece at all under a « rangés dans l'atelier » banner, with no chip to
            // say so. Up to 800 dp the column scrolls as on a short phone: a 140 dp curve, the tools, « ↓ N autres ».
            val tight = !wide && !model.single && maxHeight < 800.dp
            val beside = maxWidth >= 440.dp
            // Tour 6, seat E c #17 (the round's blocker, pt-BR at 200 %) and B a #A5 (es, 100 %, phone): « Un bout » squeezed
            // « Inicio aquí », « Fin aquí » and « Escuchar el trozo » to their tops. The column always scrolls behind a fixed
            // curve, so the tools keep their full height; at a normal font they stay in view without a scroll.
            val fontScale = androidx.compose.ui.platform.LocalDensity.current.fontScale
            // V2-019, V2-059, V2-090: from 130 % on, a short room keeps for the curve, the first pieces and the sends what the
            // title, the menus and the chips took: the menus go down with what scrolls. Shorter still for its text ([squeezed]),
            // the overview goes down too and the sends keep their words alone; on a short phone ([capped]) the words of the
            // tiles, the tools and the sends stop at 130 %, as the app's bars do.
            // V2-046, V2-090: lying down, the sends (and « Mettre à jour aussi ») stay in view, the tools scroll above them. In a
            // short room or in large text they keep their words alone, no larger than the bars' (130 %).
            val low = wide && (maxHeight < 360.dp || fontScale > 1.29f)
            val cramped = !wide && fontScale > 1.29f && maxHeight < 800.dp
            val squeezed = cramped && maxHeight < 560.dp * (fontScale / 1.3f).coerceAtLeast(1f)
            val capped = cramped && maxHeight < 560.dp
            val bigText = fontScale > 1.3f || cramped
            val scrollsAll = !wide && model.single
            // The fixed curve takes what the room leaves above the tools (120 dp, a finger's, up to 180 dp): on the seat's
            // ~492 dp the tools stay in view without a scroll and the curve never falls under 120 dp (review of remix2).
            // Tour 7, lot 2 D2 (2c #33): at a normal font the curve also takes the room left under the chips (~144 dp on the
            // seat's 492 dp), so its bottom, where the « Fin » bar is grabbed, comes down into a left thumb's reach.
            // Tour 7, lot 2 D3 (2c #9): the instruction (two lines) takes the place of « Pince pour zoomer » above the curve,
            // 20 dp more, taken from the curve so the chips stay where the left thumb found them.
            // F20-B, CMA-03 (left thumb, phone): where the room is short, the overview folds into a thin « Vue d'ensemble »
            // line at the end of the tools, in the thumb's reach. Its place on top stays: the curve and the « Fin » bar's
            // bottom (a few dp inside the left thumb's reach on the seat's 492 dp) do not move.
            val foldOverview = scrollsAll && maxHeight < OVERVIEW_ROOM
            // V2-090, V2-046: where a piece goes, and « Mettre à jour aussi », stay in view under what scrolls. On a short
            // screen at a normal font, from the moment the passage is the user's: until then the tools, the stems and
            // « Vue d'ensemble » keep the place the left thumb finds them at on arrival (CMA-03), the sends come after them.
            val sendsPinned = !wide && (cramped || (model.single && (bigText || !foldOverview || model.spanChosen)))
            // « Un bout » leaves « Pince pour zoomer » over its curve wherever the curve still shows whole over the sends.
            val pinchOnTop = model.single && maxHeight >= 500.dp
            val curveHeight = (maxHeight - if (bigText) 380.dp else 368.dp).coerceIn(120.dp, 180.dp)
            val tightCurve = (maxHeight - 560.dp).coerceIn(120.dp, 140.dp)
            // Tour 7, lot 2 D3: in « Un bout » at a normal font the instruction is read on top, out of the send bar below.
            val hintOnTop = scrollsAll && !bigText
            // V1-099: a message is laid over the screen, on what is only read above the curve: nothing moves when it comes or goes.
            val said = remember { SaidPlace() }
            Column(Modifier.fillMaxSize().onGloballyPositioned { said.page = it }) {
                CutHeader(ui, model, actions, work, cramped) { actions.stop(); onClose() }
                @Composable
                fun curve(m: Modifier) = androidx.compose.foundation.layout.Box(m) {
                  androidx.compose.runtime.SideEffect { cutCurveCompositions++ }
                  Spacer(Modifier.fillMaxSize().onGloballyPositioned { said.view = said.at(it) })
                  val scroll = rememberScrollState()
                  val scrolls = tight || scrollsAll
                  // Tour 9, R6 (audit remix 1215): with 8 pieces on a 640 dp phone, no piece was wholly in view and only a
                  // fade said more waited below. Where the column scrolls over its pieces, « ↓ N autres » counts them.
                  // V1-044, V1-233: the chip sits right above the curve, at its end, over « Pince pour zoomer », which is only
                  // read (beside it where the width allows): nothing to tick, to pull or to choose is ever under it (it was over the curve, then the ticks).
                  // Where the curve starts under the column's bottom (a small phone in very large text), the chip stays in the column.
                  val hint = if (tight) remember(scroll) { PiecesBelow(scroll) } else null
                  var pinch by remember { mutableStateOf(androidx.compose.ui.geometry.Rect.Zero) }
                  @Composable
                  fun column() = Column(if (scrolls) Modifier.fillMaxSize().verticalScroll(scroll) else Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // The stem chips stay on top in « Phrases » (over the pieces' list that scrolls below) and in « Un bout »
                    // when the screen scrolls (a large font): the whole column is reached by scrolling, so they read first.
                    // Landscape (wide) keeps them with the tools in the side column.
                    // Tour 7, lot 2 D2 (2c #20): in « Phrases » at a normal font they went down to the fixed menus (below).
                    // F20-B, CMA-06 (tour 6, seat E c #24, pt-BR at 200 %): while a send's message is shown they stay in view
                    // over the scrolled column (V1-099: drawn there, the column keeps its height).
                    if (!wide && bigText && (model.single || !cramped)) Box(
                        if (scrollsAll && message != null) Modifier.zIndex(1f).offset { androidx.compose.ui.unit.IntOffset(0, scroll.value) }.background(Neon.Background).onGloballyPositioned { said.chips = said.at(it) }
                        else Modifier.onGloballyPositioned { said.chips = said.at(it) },
                    ) { CappedText(capped) { StemChips(model, top = if (squeezed) 4.dp else 8.dp) { note = null; actions.stop() } } }
                    if (squeezed) { if (!model.single) Spacer(Modifier) } // the 8 dp between two rows, under the title
                    else if (!foldOverview) CutOverview(model, view, levels, Modifier.fillMaxWidth().height(OVERVIEW_HEIGHT))
                    else if (!bigText) Spacer(Modifier.height(OVERVIEW_HEIGHT))
                    if (hintOnTop) SpanHint()
                    else if (!squeezed || pinchOnTop) CappedText(capped) { Row(verticalAlignment = Alignment.CenterVertically) {
                        // « Un bout » numbers its bars on the curve's ruler: no « Mes. 3 à 8 » above it.
                        if (model.single) Spacer(Modifier.weight(1f))
                        else SectionLabel(shownPart(model, view), modifier = Modifier.weight(1f).testTag("cut_part"))
                        Text(tr("Pince pour zoomer"), style = MaterialTheme.typography.labelLarge, color = Neon.TextSecondary, maxLines = 1, softWrap = false,
                            modifier = Modifier.onGloballyPositioned { pinch = said.at(it) }.then(if (hint?.shown == true && !beside) Modifier.unseen() else Modifier))
                    } }
                    // « Un bout »: no list of pieces, the curve takes the room (taller bars to grab).
                    val zoom = when {
                        // Lot CODE-REMIX (v36), D1: on a 360 dp phone (~680 dp for the cut) « Boucle » came 14 dp under the
                        // column's bottom; the curve gives up to 20 dp (never under 120 dp) so the tools are seen on arrival.
                        tight -> Modifier.fillMaxWidth().height(tightCurve)
                        scrollsAll -> Modifier.fillMaxWidth().height(curveHeight)
                        model.single || wide -> Modifier.fillMaxWidth().weight(1f).heightIn(min = 120.dp)
                        else -> Modifier.fillMaxWidth().weight(1.3f)
                    }
                    CutZoom(model, view, levels, work, onTouched = { note = null }, modifier = zoom.onGloballyPositioned { said.curve = said.at(it) }, onLetGo = ::letGo)
                    if (!wide) {
                        // Tour 6, seat B a (A4): in « Phrases » the menus stay under the curve, out of the scroll (below).
                        // Tour 7, lot 2 D1 (pt-BR at 200 %): Início / Fim / Ouvir right under the curve, the menus after, so
                        // the curve and its three buttons are in view together.
                        if (model.single && !bigText) AutoRow(model, finding, onUndo = { if (!CutHand.undo()) takeBack() }, onAuto = { pick(it) })
                        if (model.single) {
                            CappedText(capped) { SpanRow(model, actions, work, heardLine, even = capped, onSet = ::letGo) }
                            SpanUses(model, shelfNow, actions)
                            if (!hintOnTop) SpanHint()
                        } else if (cramped) {
                            // The first pieces right under the curve, then what acts on them.
                            CappedText(capped) { PieceList(model, actions, work, Modifier.onGloballyPositioned { said.tiles = said.at(it) }.heightIn(max = 240.dp), hint, squeezed) }
                            CappedText(capped) { ToolRow(model, actions, work, heardLine) { note = it } }
                            AutoRow(model, finding, onUndo = { if (!CutHand.undo()) takeBack() }, onAuto = { pick(it) })
                            StemChips(model, top = 0.dp) { note = null; actions.stop() }
                        } else {
                            ToolRow(model, actions, work, heardLine) { note = it }
                            PieceList(model, actions, work, if (tight) Modifier.heightIn(max = 240.dp) else Modifier.weight(1f), hint)
                        }
                        // Tour 6, seat B a #A2 (a left thumb): in « Un bout » that fits without scrolling, « Voz / Batería /
                        // Bajo / Resto » go to the bottom of the controls (under the tools), in the lower third a one-handed
                        // left thumb reaches — the big curve above keeps them off the top, out of reach.
                        if (model.single && bigText) AutoRow(model, finding, onUndo = { if (!CutHand.undo()) takeBack() }, onAuto = { pick(it) })
                        if (model.single && !bigText) StemChips(model, top = 0.dp) { note = null; actions.stop() }
                        if (foldOverview || squeezed) OverviewFold { CutOverview(model, view, levels, it) }
                        // The tightest room has no line for it over the curve: read with the song's name.
                        if (squeezed && !pinchOnTop) Text(tr("Pince pour zoomer"), style = MaterialTheme.typography.labelLarge, color = Neon.TextSecondary)
                        if (cramped) SongLine(ui)
                        if (model.single && !sendsPinned) SendBar(model, actions, work, Modifier.padding(bottom = 12.dp)) { SpanUpdate(model, shelfNow, actions) }
                    }
                  }
                  androidx.compose.foundation.layout.Box(Modifier.fillMaxSize().onGloballyPositioned { hint?.viewport = it; hint?.recount() }) {
                      column()
                  }
                  // Tour 6, R3 (seat B a, screen 28: « plus aucun outil listé »): something waits below, the bottom fades.
                  if (scrolls && scroll.canScrollForward) ScrollMore(Modifier.align(Alignment.BottomCenter))
                  // No room for its 48 dp under the parts: no chip over them, the bottom's fade says more waits.
                  val chipHeight = with(androidx.compose.ui.platform.LocalDensity.current) { 48.dp.toPx() }
                  val room by remember(chipHeight) { derivedStateOf { said.chips.bottom + chipHeight <= minOf(said.curve.top, said.view.bottom) } }
                  if (hint != null && hint.shown && !squeezed && (room || !bigText || cramped)) {
                      PiecesBelowChip(hint, scope, Modifier.layout { m, c ->
                          val p = m.measure(c.copy(minWidth = 0, minHeight = 0))
                          val x = (if (beside) (pinch.left - said.view.left).toInt() - 8.dp.roundToPx() else c.maxWidth) - p.width
                          val y = minOf((said.curve.top - said.view.top).toInt() - 2.dp.roundToPx(), c.maxHeight) - p.height
                          layout(c.maxWidth, c.maxHeight) { p.place(x, y) }
                      }.onGloballyPositioned { said.more = said.at(it) })
                      androidx.compose.runtime.DisposableEffect(said) { onDispose { said.more = androidx.compose.ui.geometry.Rect.Zero } }
                  }
                }
                if (wide) {
                    Row(Modifier.weight(1f).padding(start = 12.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        curve(Modifier.weight(1f).padding(bottom = 12.dp))
                        Column(Modifier.width(360.dp).fillMaxHeight()) {
                            Column(
                                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(start = 12.dp, end = 12.dp, top = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                StemChips(model) { note = null; actions.stop() }
                                AutoRow(model, finding, onUndo = { if (!CutHand.undo()) takeBack() }, onAuto = { pick(it) })
                                if (model.single) { SpanRow(model, actions, work, heardLine, onSet = ::letGo); SpanUses(model, shelfNow, actions); SpanHint() } else {
                                    ToolRow(model, actions, work, heardLine) { note = it }
                                    PieceList(model, actions, work, Modifier.heightIn(max = 240.dp))
                                }
                            }
                            CappedText(true) {
                                SendBar(model, actions, work, if (low) Modifier.padding(horizontal = 12.dp, vertical = 4.dp) else Modifier.padding(12.dp), squeezed = low) {
                                    SpanUpdate(model, shelfNow, actions)
                                }
                            }
                        }
                    }
                } else if (cramped || model.single) {
                    curve(Modifier.weight(1f).padding(horizontal = 12.dp))
                    if (sendsPinned) CappedText(capped) {
                        SendBar(model, actions, work, Modifier.padding(horizontal = 12.dp, vertical = if (squeezed) 4.dp else 8.dp), squeezed) {
                            SpanUpdate(model, shelfNow, actions)
                        }
                    }
                } else {
                    curve(Modifier.weight(1f).padding(horizontal = 12.dp))
                    // Tour 6, seat B a (A4, gesture 19): « ✂ Frases ▾ » and the magnet were cut under the panel of actions at
                    // the scroll's end; they stay whole over it, the tools and the pieces scroll above.
                    // Tour 7, lot 2 D2 (2c #20, es, left thumb): « Voz / Batería / Bajo / Resto » under the menus, in the lower
                    // part a one-handed left thumb reaches (on top of the curve they were out of it), as in « Un bout ».
                    Column(Modifier.padding(start = 12.dp, end = 12.dp, top = 8.dp)) {
                        AutoRow(model, finding, onUndo = { if (!CutHand.undo()) takeBack() }, onAuto = { pick(it) })
                        if (!bigText) StemChips(model, top = 4.dp) { note = null; actions.stop() }
                    }
                    SendBar(model, actions, work)
                }
            }
            SaidOver(said, reading, actions, work, note, seeOf, shelved, onWorkshop, dismissShelved = { shelved = null }) { note = null }
        }
    }
}

/** Where the curve, the column that holds it and the stem chips over it are on the page: what is said goes there (V1-099). */
@Stable
private class SaidPlace {
    var page: androidx.compose.ui.layout.LayoutCoordinates? = null
    var curve by mutableStateOf(androidx.compose.ui.geometry.Rect.Zero)
    var view by mutableStateOf(androidx.compose.ui.geometry.Rect.Zero)
    /** The chips above the curve (a large font only). */
    var chips by mutableStateOf(androidx.compose.ui.geometry.Rect.Zero)

    fun at(c: androidx.compose.ui.layout.LayoutCoordinates): androidx.compose.ui.geometry.Rect =
        page?.takeIf { it.isAttached && c.isAttached }?.localBoundingBoxOf(c, clipBounds = false) ?: androidx.compose.ui.geometry.Rect.Zero

    /** The tiles, where tools come after them (a short screen in large text only). */
    var tiles by mutableStateOf(androidx.compose.ui.geometry.Rect.Zero)

    /** « ↓ N autres » while it shows: a message leaves it seen and free to touch (REP-RESTES-ECRANS). */
    var more by mutableStateOf(androidx.compose.ui.geometry.Rect.Zero)

    private val ceiling get() = maxOf(view.top, chips.bottom).toInt()

    /**
     * Where a message lies while « ↓ N autres » shows: beside it when its words hold there right above the curve, else
     * over the whole width, above the chip when that holds, else under it, over the curve. [heightAt] is the message's
     * height at a width, [leastWide] the width its longest word and its buttons ask for.
     */
    fun besideMore(gap: Int, leastWide: Int, heightAt: (Int) -> Int): androidx.compose.ui.unit.IntRect {
        val left = curve.left.toInt()
        val right = curve.right.toInt()
        val before = more.left.toInt() - gap - left
        val after = right - more.right.toInt() - gap
        val wide = maxOf(before, after)
        val foot = minOf(curve.top, view.bottom).toInt() - gap / 2
        if (wide >= leastWide) {
            val h = heightAt(wide)
            val x = if (before >= after) left else right - after
            if (h <= foot - ceiling) return androidx.compose.ui.unit.IntRect(x, foot - h, x + wide, foot)
        }
        val h = heightAt(right - left)
        val over = more.top.toInt() - gap / 2
        if (h <= over - ceiling) return androidx.compose.ui.unit.IntRect(left, over - h, right, over)
        val under = more.bottom.toInt() + gap / 2
        return androidx.compose.ui.unit.IntRect(left, under, right, minOf(under + h, maxOf(curve.bottom.toInt(), under + gap * 6)))
    }

    /**
     * The top of a message [height] high: right above the curve, never over the chips nor out of the column. With the
     * curve scrolled away, under the tiles where tools come after them: the one just ticked stays in sight (V1-073).
     */
    fun top(height: Int, gap: Int): Int {
        val under = tiles.bottom.toInt() + gap / 2
        if (tiles.height > 0f && curve.bottom - ceiling < height && under > ceiling && under + height <= view.bottom) return under
        return maxOf(curve.top.toInt() - gap / 2 - height, ceiling)
    }

    /** The room a message has: down to the curve's bottom, where the tools start ([least] when the curve is scrolled away). */
    fun room(least: Int): Int = maxOf(curve.bottom.toInt() - ceiling, least)
}

/**
 * C18-remix-178, C18-remix-81: where the tools act. What is heard of the stem shown while it plays, unless the orange
 * line was put somewhere since that sound started: the last gesture wins, for the tool that follows it.
 */
@Stable
private class HeardLine(private val model: CutModel, private val work: State<StemBoardState>) {
    private var moves = model.lineMoves

    /** Another sound (or none), or a tool that acted at the line: what plays leads again. */
    fun follow() {
        moves = model.lineMoves
    }

    /** The place the tool touched now acts at; the line goes there. */
    fun take(): Long {
        val now = work.value
        val heard = now.playing?.takeIf { it.stem == model.stem && now.playFrame >= 0 && model.lineMoves == moves }
        val at = if (heard != null) now.playFrame else model.cursor
        model.headTo(at)
        follow()
        return at
    }
}

/** V1-120: where « Voir » goes for what is said now: the song, the Live or the kit's pads; null: nowhere to go. */
internal fun whereToSee(actions: StemBoardActions, now: StemBoardState, song: (() -> Unit)?, live: (() -> Unit)?, drums: (() -> Unit)?): (() -> Unit)? = when {
    now.placed != null -> song
    now.landed?.kind == Landing.Kind.PAD || now.landed?.kind == Landing.Kind.LIVE -> live
    actions.router()?.tellsOfDrums(now.message) == true -> drums
    else -> null
}

/**
 * V1-099: the message (the work under way, a refusal, where a send went), or « 4 bouts rangés dans l'atelier », laid
 * over what is only read above the curve (the overview, the instruction), then over the curve itself when the text is
 * large; longer still, it scrolls. It takes no room and covers no tool: the cuts' row and ↶ stay under the finger.
 */
@Composable
private fun SaidOver(
    place: SaidPlace, reading: androidx.compose.foundation.ScrollState, actions: StemBoardActions, work: State<StemBoardState>, note: String?, seeOf: (StemBoardState) -> (() -> Unit)?,
    shelved: Int?, onWorkshop: (() -> Unit)?, dismissShelved: () -> Unit, dismissNote: () -> Unit,
) {
    val busy by remember(work) { derivedStateOf { work.value.busy } }
    val message by remember(work) { derivedStateOf { work.value.message } }
    // Not redrawn at every step of what plays: only when there is somewhere to go, or not any more.
    val go by remember(work, seeOf) { derivedStateOf { seeOf(work.value) } }
    val said = busy ?: note ?: message
    // Remix audit 1215, W2: « 4 bouts rangés dans l'atelier · Voir », when nothing else is being said.
    val kept = shelved?.takeIf { said == null && onWorkshop != null }
    if (said == null && kept == null) return
    LaunchedEffect(said) { reading.scrollTo(0) }
    val shape = RoundedCornerShape(14.dp)
    Row(
        Modifier.layout { m, c ->
            val gap = 8.dp.roundToPx()
            val over = place.curve
            if (place.more.height > 0f && over.width > 0f) {
                val at = place.besideMore(gap, m.minIntrinsicWidth(androidx.compose.ui.unit.Constraints.Infinity)) { m.minIntrinsicHeight(it) }
                val p = m.measure(androidx.compose.ui.unit.Constraints.fixed(at.width, at.height))
                return@layout layout(c.maxWidth, c.maxHeight) { p.place(at.left, at.top) }
            }
            val wide = if (over.width > 0) over.width.toInt() else c.maxWidth - 2 * gap
            val p = m.measure(androidx.compose.ui.unit.Constraints(minWidth = wide, maxWidth = wide, maxHeight = place.room(96.dp.roundToPx()).coerceAtMost(c.maxHeight)))
            layout(c.maxWidth, c.maxHeight) { p.place(if (over.width > 0) over.left.toInt() else gap, place.top(p.height, gap)) }
        }
            .testTag("cut_said").shadow(6.dp, shape).clip(shape).background(Neon.SurfaceHigh).border(1.dp, Neon.Outline, shape)
            // A touch on it does nothing to what it covers.
            .pointerInput(Unit) { awaitEachGesture { awaitFirstDown().consume() } }
            .padding(start = 12.dp, end = 4.dp).heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (said != null) {
            Text(said, style = MaterialTheme.typography.bodyMedium, color = Neon.TextPrimary, modifier = Modifier.weight(1f).verticalScroll(reading).padding(vertical = 6.dp).testTag("cut_message"))
            // Remix audit 1215, P8: « Voir » after « Sur une piste » (the touch clears the message first: where it goes is read before).
            if (busy == null && note == null && go != null) {
                val there = go ?: {}
                TextButton(onClick = { dismissNote(); actions.dismissMessage(); there() }, modifier = Modifier.testTag("cut_message_see")) { Text(tr("Voir")) }
            }
            if (busy == null) TextButton(onClick = { dismissNote(); actions.dismissMessage() }, modifier = Modifier.testTag("cut_message_ok")) { Text(tr("OK")) }
        } else if (kept != null && onWorkshop != null) {
            Text(
                trCount(kept, "1 bout rangé dans l'atelier", "%d bouts rangés dans l'atelier"),
                style = MaterialTheme.typography.bodyMedium, color = Neon.TextPrimary, modifier = Modifier.weight(1f).verticalScroll(reading).padding(vertical = 6.dp).testTag("cut_shelved"),
            )
            TextButton(onClick = { dismissShelved(); onWorkshop() }, modifier = Modifier.testTag("cut_shelved_see")) { Text(tr("Voir")) }
            TextButton(onClick = dismissShelved, modifier = Modifier.testTag("cut_shelved_ok")) { Text(tr("OK")) }
        }
    }
}

/** How many times the cut screen's curve column was composed (tests: the play head must not compose it again). */
@androidx.annotation.VisibleForTesting
internal var cutCurveCompositions = 0

/**
 * More below a scrolling column: its bottom fades into the page (as the lists of tour 5, ScrollHintBox), over nothing a
 * finger needs (a touch goes through it).
 */
@Composable
private fun ScrollMore(modifier: Modifier) {
    Box(
        modifier.fillMaxWidth().height(28.dp)
            .background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color.Transparent, Neon.Background)))
            .testTag("cut_more"),
    )
}

/**
 * Tour 9, R6 (audit remix 1215): with 8 pieces on a 640 dp phone, no piece was wholly in view and only a fade said more
 * waited below. The pieces not wholly in the column's view are counted here (as ScrollHintState counts a home screen's
 * cards), for a « ↓ N autres » chip while the column is at its top.
 */
@Stable
private class PiecesBelow(val scroll: androidx.compose.foundation.ScrollState) {
    var hidden by mutableIntStateOf(0)
        private set
    var viewport: androidx.compose.ui.layout.LayoutCoordinates? = null
    val items = LinkedHashMap<Int, androidx.compose.ui.layout.LayoutCoordinates>()
    /** The pieces' own list, which scrolls inside the column: its place and its scroll. */
    var list: androidx.compose.ui.layout.LayoutCoordinates? = null
    var inner: androidx.compose.foundation.ScrollState? = null
    private var first: Float? = null

    /** The chip is on screen: pieces wait below, and the column is at its top. */
    val shown by derivedStateOf { hidden > 0 && scroll.value == 0 }

    /** V1-232: hidden is a piece less than half in sight, under the column's bottom or its own list's. */
    fun recount() {
        val v = viewport?.takeIf { it.isAttached } ?: return
        fun top(c: androidx.compose.ui.layout.LayoutCoordinates) = v.localPositionOf(c, androidx.compose.ui.geometry.Offset.Zero).y
        val bottom = minOf(v.size.height.toFloat(), list?.takeIf { it.isAttached }?.let { top(it) + it.size.height } ?: Float.MAX_VALUE)
        var n = 0
        var up: Float? = null
        for (c in items.values) {
            if (!c.isAttached) continue
            val y = top(c)
            if (y + c.size.height > bottom + 1f) {
                if (bottom - y < c.size.height / 2f) n++
                val inList = y + scroll.value
                if (up == null || inList < up) up = inList
            }
        }
        first = up
        if (hidden != n) hidden = n
    }

    suspend fun next(margin: Float) {
        val list = inner
        if (scroll.maxValue == 0 && list != null) {
            list.animateScrollTo((list.value + (this.list?.size?.height ?: 0) * 0.8f).toInt().coerceAtMost(list.maxValue))
            return
        }
        val target = (first?.minus(margin) ?: (scroll.value + (viewport?.size?.height ?: 0) * 0.8f)).toInt().coerceIn(0, scroll.maxValue)
        scroll.animateScrollTo(target)
    }
}

/** A 36 dp button that counts for its line of text: 8 dp of it lie over the margin above, 8 under. */
private fun Modifier.overMargins() = layout { m, c ->
    val p = m.measure(c.copy(minHeight = 0))
    val over = 8.dp.roundToPx()
    layout(p.width, p.height - 2 * over) { p.place(0, -over) }
}.heightIn(min = 36.dp)

/** Keeps its room, shows and says nothing. */
private fun Modifier.unseen() = alpha(0f).clearAndSetSemantics {}

/**
 * « ↓ 6 autres », as the lists' chip (rule 17 of docs/DESIGN.md), floating over the column's corner: a touch brings them up.
 * REMIX-FABLE-V376 (D6): the scroll runs in the screen's [scope], not the chip's own: the chip leaves the page as soon as
 * the column moves, which cancelled its own scroll after a few pixels and left the pieces out of sight.
 */
@Composable
private fun PiecesBelowChip(state: PiecesBelow, scope: kotlinx.coroutines.CoroutineScope, modifier: Modifier) {
    val margin = with(androidx.compose.ui.platform.LocalDensity.current) { 12.dp.toPx() }
    val shape = RoundedCornerShape(50)
    Row(
        modifier.heightIn(min = 48.dp).shadow(6.dp, shape).clip(shape).background(Neon.SurfaceHigh).border(1.dp, Neon.Outline, shape)
            .clickable(role = Role.Button, onClickLabel = tr("Faire défiler")) { scope.launch { state.next(margin) } }
            .padding(horizontal = 16.dp)
            .testTag("scroll_hint"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("↓ " + trCount(state.hidden, "1 autre", "%d autres"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold,
            color = Neon.TextPrimary, maxLines = 1, modifier = Modifier.testTag("scroll_hint_words"))
    }
}

@Composable
private fun CutHeader(ui: StemBoardUi, model: CutModel, actions: StemBoardActions, work: State<StemBoardState>, cramped: Boolean, close: () -> Unit) = CappedText(cramped) {
    val playing = work.value.playing?.let { it.stem == model.stem && it.endFrame == ui.frames } == true
    Row(
        Modifier.fillMaxWidth().background(Neon.Surface).padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = close, modifier = Modifier.testTag("cut_close")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("Retour"), tint = Neon.Cyan)
        }
        // In a cramped room the title keeps the height of the ▶ beside it; the song's name is read at the end of what scrolls.
        Column(Modifier.weight(1f).then(if (cramped) Modifier.heightIn(max = 56.dp) else Modifier)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Tour 6, R1 (E c, pt-BR at 200 %: « Cortar a mú… »): two lines, smaller before ever cut.
                Text(tr("Découper la chanson"), style = MaterialTheme.typography.titleLarge.let { t ->
                    // Its lines get lower with it: two of them hold in the cramped height (de: « Den Song zerschneiden »).
                    if (cramped) t.copy(lineHeight = (t.lineHeight.value / t.fontSize.value).em) else t
                }, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis,
                    autoSize = com.pocketstudio.ui.WholeWordsAutoSize(14.sp, MaterialTheme.typography.titleLarge.fontSize),
                    modifier = Modifier.weight(1f, fill = false))
                // Lot « Aide à jour »: how to cut, by the title (the rows under it keep their height).
                // « Un bout »: one « ? » for the whole screen (its bars, its two listens, where it goes).
                if (model.single) com.pocketstudio.ui.HelpDot(
                    com.pocketstudio.app.help.ScreenHelp.CUT_BOUT,
                    about = listOf("cut_play", "cut_auto", "cut_magnet", "cut_start", "cut_end", "cut_span_play", "cut_to_pads", "cut_to_track", "cut_to_live"),
                )
                else com.pocketstudio.ui.HelpDot(com.pocketstudio.app.help.ScreenHelp.CUT_TOOLS, about = listOf("cut_here", "cut_start", "cut_end", "cut_remove", "cut_loop", "cut_wave_piece_#"))
            }
            if (!cramped) SongLine(ui)
        }
        // The stem from the play head, to cut while listening (« Couper ici » cuts where it is heard).
        Box(
            Modifier.size(56.dp).clip(CircleShape).background(Neon.Cyan)
                .clickable(role = Role.Button) {
                    if (playing) actions.stop() else actions.play(StemSelection(ui.setId, model.stem, model.cursor.coerceAtMost(ui.frames - 1), ui.frames))
                }
                .semantics { contentDescription = if (playing) tr("Arrêter") else tr("Écouter depuis la ligne orange") }
                .testTag("cut_play"),
            contentAlignment = Alignment.Center,
        ) {
            Icon(if (playing) Icons.Filled.Stop else Icons.Filled.PlayArrow, contentDescription = null, tint = Neon.OnAccent, modifier = Modifier.size(32.dp))
        }
        Spacer(Modifier.size(8.dp))
    }
}

/** The song's name and length. */
@Composable
private fun SongLine(ui: StemBoardUi) = Text(
    listOf(ui.name, boardClock(ui.frames).substringBefore('.')).filter { it.isNotBlank() }.joinToString(" · "),
    style = MaterialTheme.typography.bodyMedium, color = Neon.TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis,
    // CMA-101: the song's title in full, on two lines, a little smaller if it must.
    autoSize = com.pocketstudio.ui.WholeWordsAutoSize(9.sp, MaterialTheme.typography.bodyMedium.fontSize),
)

/** What is drawn at 130 % at most when [cap] (a short room in very large text), as the app's own bars. */
@Composable
private fun CappedText(cap: Boolean, content: @Composable () -> Unit) {
    val d = androidx.compose.ui.platform.LocalDensity.current
    CompositionLocalProvider(
        androidx.compose.ui.platform.LocalDensity provides if (cap && d.fontScale > 1.3f) androidx.compose.ui.unit.Density(d.density, 1.3f) else d,
        content = content,
    )
}

/** Voix, Batterie, Basse, Reste: each with its colour dot, as on the Remix page. */
@Composable
private fun StemChips(model: CutModel, top: androidx.compose.ui.unit.Dp = 8.dp, onChange: () -> Unit) {
    // Tour 7, lot 2 D7: the chips wrap to a second line rather than run off the edge (« Resto » cut at 200 %, no sign).
    androidx.compose.foundation.layout.FlowRow(Modifier.fillMaxWidth().padding(top = top), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CHIP_ORDER.forEach { stem ->
            val name = Demucs.STEMS[stem]
            FilterChip(
                selected = model.stem == stem,
                onClick = { if (model.stem != stem) { onChange(); model.switchStem(stem) } },
                label = { Text(StemStore.label(name), style = MaterialTheme.typography.titleSmall) },
                leadingIcon = { Box(Modifier.size(10.dp).background(cutStemColor(stem), CircleShape)) },
                colors = pillColors(),
                modifier = Modifier.testTag("cut_stem_$stem"),
            )
        }
    }
}

/** « Mes. 13 à 21 » (the bars on screen), or the seconds without a tempo. */
private fun shownPart(model: CutModel, view: StemBoardView): String {
    val from = view.start.toLong()
    val to = (view.start + view.width * view.framesPerPx).toLong().coerceAtMost(model.frames)
    if (!model.hasGrid) return tr("%1\$s à %2\$s", boardClock(from).substringBefore('.'), boardClock(to).substringBefore('.'))
    val bar = model.beat * 4
    val first = (Math.floorDiv(from - model.firstBeat, bar.toLong().coerceAtLeast(1)) + 1).coerceAtLeast(1)
    val last = (Math.floorDiv(to - 1 - model.firstBeat, bar.toLong().coerceAtLeast(1)) + 1).coerceAtLeast(first)
    // Tour 10, mo26: the Mode simple says « Mesures » in full, no « Mes. ».
    return if (I18n.everyday) tr("Mesures %1\$d à %2\$d", first.toInt(), last.toInt()) else tr("Mes. %1\$d à %2\$d", first.toInt(), last.toInt())
}

private fun autoName(a: AutoCut): String = when (a) {
    AutoCut.Selection -> tr("Un bout")
    AutoCut.Phrases -> tr("Phrases")
    AutoCut.Attacks -> tr("Attaques")
    AutoCut.Bars -> tr("Mesures")
}

/** From this length on, a menu's value may take two lines on a phone (C18-langues-05). */
private const val LONG_NAME = 12

private fun magnetName(m: CutMagnet): String = when (m) {
    CutMagnet.Beat -> tr("Au temps")
    CutMagnet.Bar -> tr("À la mesure")
    CutMagnet.Free -> tr("Libre")
}

/**
 * « ✂ Un bout ▾ », « 🧲 Au temps ▾ », « ↶ Annuler »: an icon says what each menu is (TalkBack says
 * « Coupes : », « Aimant : »), so that both values read in full on a phone, at 130 % too.
 */
@Composable
private fun AutoRow(model: CutModel, finding: Boolean, onUndo: () -> Unit, onAuto: (AutoCut) -> Unit) = androidx.compose.foundation.layout.BoxWithConstraints {
    // T12-27: with a big text or a big interface, side by side each menu had 40 dp for its words: one above the other.
    val stacked = maxWidth < 300.dp || androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.15f
    // C18-langues-05: « Auf den Schlag » was cut on a 360 dp phone: a long name takes two lines, in the same height.
    fun lines(name: String) = if (stacked || name.length > LONG_NAME) 2 else 1
    val menus = @Composable { m: Modifier ->
        val cuts = if (finding) "…" else autoName(if (model.single) AutoCut.Selection else model.auto)
        Menu(
            icon = Icons.Filled.ContentCut, label = tr("Coupes :"), value = cuts, tag = "cut_auto",
            options = AutoCut.entries.map { autoName(it) to { onAuto(it) } }, lines = lines(cuts), modifier = m,
        )
        Menu(
            icon = MagnetIcon, label = tr("Aimant :"), value = magnetName(model.magnet), tag = "cut_magnet",
            options = (if (model.hasGrid) CutMagnet.entries else listOf(CutMagnet.Free)).map { m -> magnetName(m) to { model.magnet = m } },
            lines = lines(magnetName(model.magnet)), modifier = m,
        )
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        if (stacked) Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) { menus(Modifier) }
        else menus(Modifier.weight(1f, fill = false))
        // « Un bout » explains both menus by the title's « ? »: both values read in full at 130 %.
        if (!model.single) com.pocketstudio.ui.HelpDot(com.pocketstudio.app.help.ScreenHelp.CUT_AUTO, about = listOf("cut_auto", "cut_magnet"))
        if (!stacked) Spacer(Modifier.weight(0.01f))
        // The arrow alone: both menus keep their words on a phone.
        IconButton(onClick = onUndo, enabled = model.canUndo, modifier = Modifier.testTag("cut_undo")) {
            Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = tr("Annuler (défaire)"), tint = if (model.canUndo) Neon.Cyan else Neon.TextSecondary)
        }
    }
}

@Composable
private fun Menu(icon: ImageVector, label: String, value: String, tag: String, options: List<Pair<String, () -> Unit>>, lines: Int, modifier: Modifier) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        // Audit ultra round 2, zone 1, n° 7 (TalkBack said « Coupes : » alone): the menu and its value said as one.
        val said = "$label $value"
        Row(
            Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(RoundedCornerShape(24.dp)).background(Neon.SurfaceHigh)
                .clickable(role = Role.Button) { open = true }
                .semantics(mergeDescendants = true) { contentDescription = said }
                .padding(start = 10.dp, end = 4.dp).testTag(tag),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // The icon names the menu (its words for TalkBack, with the value): the value reads in full.
            // Lot CODE-REMIX (v36), D2: « Au temps » went on two lines (360 dp); one line, a little smaller if it must.
            Icon(icon, contentDescription = null, tint = Neon.TextSecondary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(6.dp))
            com.pocketstudio.ui.WholeWordsText(value, Modifier.weight(1f, fill = false), MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold,
                maxLines = lines, minScale = if (lines == 1) 0.78f else 0.6f)
            Icon(Icons.Filled.ArrowDropDown, contentDescription = null, modifier = Modifier.size(18.dp))
        }
        ScaledDropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEachIndexed { i, (name, pick) ->
                DropdownMenuItem(text = { Text(name) }, onClick = { open = false; pick() }, modifier = Modifier.testTag("${tag}_$i"))
            }
        }
    }
}

/** The search of a stem's cuts under way; [asked] in the menu, else the stem's own first ones. */
private class CutSearch(val job: kotlinx.coroutines.Job, val asked: Boolean)

/** What a tool that changed nothing says (C18T-09), null when it did its work. */
private fun refusalText(why: CutRefusal?): String? = when (why) {
    null -> null
    CutRefusal.Gap -> tr("Pas de bout sous la ligne orange : touche la courbe sur un bout.")
    CutRefusal.Full -> trCount(
        com.pocketstudio.model.Cuts.MAX_PIECES,
        "Cette piste a déjà 1 bout, le maximum : enlève-le pour couper encore.",
        "Cette piste a déjà %d bouts, le maximum : enlève un bout pour couper encore.",
    )
    CutRefusal.TooMany -> trCount(
        com.pocketstudio.model.Cuts.MAX_PIECES,
        "Trop de bouts : une piste en garde 1 au plus. Rien n'a changé. Enlève des bouts, ou zoome sur un passage plus court.",
        "Trop de bouts : une piste en garde %d au plus. Rien n'a changé. Enlève des bouts, ou zoome sur un passage plus court.",
    )
    CutRefusal.Edge -> tr("La ligne orange est trop près du bord du bout : éloigne-la un peu.")
    CutRefusal.TooShort -> tr("Ce bout est trop court pour être coupé.")
    CutRefusal.NoRoom -> tr("Pas la place pour une boucle d'un temps entre les bouts voisins.")
}

/** C18-remix-01: « Mesures » on a long song stopped before its end: where, and why. Null when it did not. */
private fun stopText(mode: AutoCut, found: List<LongRange>, to: Long): String? =
    if (mode != AutoCut.Bars) null
    else com.pocketstudio.model.Cuts.barsStop(found, to)?.let {
        trCount(
            com.pocketstudio.model.Cuts.MAX_PIECES,
            "Coupé jusqu'à %1\$s seulement : une piste garde 1 bout au plus.",
            "Coupé jusqu'à %1\$s seulement : une piste garde %2\$d bouts au plus.",
            boardClock(it).substringBefore('.'), com.pocketstudio.model.Cuts.MAX_PIECES,
        )
    }

/** [playing] is the piece [sel] and nothing more. */
private fun heardAlone(playing: StemSelection, sel: StemSelection?): Boolean =
    sel != null && playing.stem == sel.stem && playing.startFrame == sel.startFrame && playing.endFrame == sel.endFrame

/** « Couper ici » (the main action, orange), « Début », « Fin », « Enlever », « Boucle »; [onSay]: why one did nothing.
 * S-39-2: a piece heard alone is the one « Enlever » takes, and the button says so beforehand:
 * the bin with « Bout 2 » on one line (the page must not move when listening starts), « Enlever le bout 2 » when spoken. */
@Composable
private fun ToolRow(model: CutModel, actions: StemBoardActions, work: State<StemBoardState>, line: HeardLine, onSay: (String?) -> Unit) {
    val heard by remember(model, work) { derivedStateOf { work.value.playing?.let { p -> model.pieces.indices.firstOrNull { heardAlone(p, model.selection(it)) } } } }
    fun say() = onSay(refusalText(model.refused))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Tool(Icons.Filled.ContentCut, tr("Couper ici"), "cut_here", main = true, modifier = Modifier.weight(1.5f)) {
            model.cutHere(line.take())
            say()
        }
        Tool(Icons.Filled.FirstPage, tr("Début"), "cut_start", modifier = Modifier.weight(1f)) { line.take(); model.setStart(); say() }
        Tool(Icons.Filled.LastPage, tr("Fin"), "cut_end", modifier = Modifier.weight(1f)) { line.take(); model.setEnd(); say() }
        val gone = heard
        Tool(Icons.Filled.Delete, if (gone != null) tr("Bout %d", gone + 1) else tr("Enlever"), "cut_remove", modifier = Modifier.weight(1f), spoken = gone?.let { tr("Enlever le bout %d", it + 1) }) {
            line.take()
            actions.stop()
            model.remove(gone)
            say()
        }
        Tool(Icons.Filled.Loop, tr("Boucle"), "cut_loop", modifier = Modifier.weight(1f)) {
            line.take()
            val before = model.pieces.indices.map { model.selection(it) }
            val i = model.loop()
            val p = model.pieces.getOrNull(i)
            // C18-remix-131: what is heard goes on and turns round, even when the loop moved its ends; it was stopped.
            if (p != null && p.loop) model.selection(i)?.let {
                if (!CutVisits.loopHeard(actions, before.getOrNull(i) ?: it, it)) actions.play(it, loop = true)
            } else actions.stop()
            say()
        }
    }
}

/**
 * « Un bout »: « Début ici » and « Fin ici » bring a bar to the orange line (or to what is heard),
 * then « Écouter le bout »: just the piece, with its length (« 2 mesures · 0:04.2 »).
 */
@Composable
private fun SpanRow(model: CutModel, actions: StemBoardActions, work: State<StemBoardState>, line: HeardLine, even: Boolean = false, onSet: (end: Boolean) -> Unit) {
    val sp = model.span
    val sel = model.spanSelection()
    // The piece, or its end heard after « Fin » was let go.
    val heard = work.value.playing?.let { p -> sel != null && p.stem == sel.stem && p.endFrame == sel.endFrame && p.startFrame >= sel.startFrame } == true
    // [even]: the three as tall as the tallest, so that they come into view together.
    val tall = if (even) Modifier.fillMaxHeight() else Modifier
    Row(Modifier.fillMaxWidth().then(if (even) Modifier.height(androidx.compose.foundation.layout.IntrinsicSize.Min) else Modifier), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        // Tour 7 lot 2 D4: heard at once, as a bar let go is (the line opens on « Début »: else the first touch is mute).
        Tool(StartHereIcon, tr("Début ici"), "cut_start", modifier = Modifier.weight(1f).then(tall), lines = 2) { line.take(); model.setStart(); onSet(false) }
        Tool(EndHereIcon, tr("Fin ici"), "cut_end", modifier = Modifier.weight(1f).then(tall), lines = 2) { line.take(); model.setEnd(); onSet(true) }
        val shape = RoundedCornerShape(14.dp)
        val color = cutStemColor(model.stem)
        Row(
            Modifier.weight(2f).then(tall).heightIn(min = 64.dp).clip(shape).background(androidx.compose.ui.graphics.lerp(Neon.Surface, color, 0.22f))
                .clickable(enabled = sel != null, role = Role.Button) { if (heard) actions.stop() else sel?.let { actions.play(it) } }
                .padding(horizontal = 8.dp, vertical = 8.dp).testTag("cut_span_play"),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Headphones, not a second ▶: the ▶ on top plays the track from the orange line.
            Icon(if (heard) Icons.Filled.Stop else Icons.Filled.Headphones, contentDescription = null,
                tint = if (heard) Neon.Acid else Neon.TextPrimary, modifier = Modifier.size(22.dp))
            Spacer(Modifier.size(6.dp))
            Column {
                com.pocketstudio.ui.WholeWordsText(if (heard) tr("Arrêter") else tr("Écouter le bout"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold,
                    color = Neon.TextPrimary, maxLines = 2, minScale = 0.6f)
                com.pocketstudio.ui.WholeWordsText(
                    sp?.let { spanLength(model, it.frames) } ?: "…",
                    // TextSecondary on the tinted card read 4.19:1 (census): the primary text, a touch dimmer.
                    style = MonoStyle.copy(fontSize = MaterialTheme.typography.labelMedium.fontSize, lineHeight = androidx.compose.ui.unit.TextUnit(1.2f, androidx.compose.ui.unit.TextUnitType.Em)), color = Neon.TextPrimary.copy(alpha = 0.85f), maxLines = 2, minScale = 0.6f,
                    modifier = Modifier.testTag("cut_span_length"),
                )
            }
        }
    }
}

/**
 * Remix audit 1215, X6: « Un bout » on a piece that already serves somewhere says where (« Il sert à 2 endroits :
 * Pad 5 · Refrain »). Once its bars move, the live pads it sat on can take the new bounds in place (« Mettre à jour
 * aussi »); a track of the song, a Remix cell or a free live pad keep the old sound, and that is said too: nothing
 * changes in silence. Nothing is shown for a piece that serves nowhere.
 */
@Composable
private fun SpanUses(model: CutModel, shelf: com.pocketstudio.model.CutShelf, actions: StemBoardActions) {
    val use = spanUse(model, shelf, actions) ?: return
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Neon.SurfaceHigh)
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = 12.dp, vertical = 8.dp).testTag("cut_span_uses"),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            trCount(use.names.size, "Il sert à 1 endroit", "Il sert à %d endroits") + " : " + use.names.joinToString(" · "),
            style = MaterialTheme.typography.bodyMedium, color = Neon.TextPrimary,
        )
        if (use.old.isNotEmpty()) {
            Text(tr("%s garde l'ancien : repose-le depuis l'atelier.", use.old.joinToString(" · ")),
                style = MaterialTheme.typography.bodySmall, color = Neon.TextPrimary.copy(alpha = 0.85f))
        }
    }
}

/** « Mettre à jour aussi »: V2-046, with the sends, in view as soon as a piece already on a pad has moved. */
@Composable
private fun SpanUpdate(model: CutModel, shelf: com.pocketstudio.model.CutShelf, actions: StemBoardActions) {
    val use = spanUse(model, shelf, actions) ?: return
    if (!use.moved || use.pads.isEmpty()) return
    // As the send buttons: nothing is asked while a sound is being prepared.
    val work = actions.state.collectAsState()
    val free by remember(work) { derivedStateOf { work.value.busy == null } }
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
        TextButton(
            enabled = free,
            onClick = {
                // C18-remix-24: refused, the button stays; it goes when the pads play the new bounds.
                model.spanSelection()?.let { sel ->
                    model.updating()
                    CutVisits.updating(actions, sel, use.key)
                    actions.send(sel, StemDestination.LivePads(use.pads))
                    CutVisits.refused(actions)
                }
            },
            modifier = Modifier.heightIn(min = 48.dp).testTag("cut_span_update"),
        ) { Text(tr("Mettre à jour aussi")) }
    }
}

/** Where « Un bout » serves: every place's name, its live [pads] that play other bounds, whether there are any, and the places that keep the [old] ones. */
private class SpanUse(val key: String, val names: List<String>, val pads: List<Int>, val moved: Boolean, val old: List<String>)

@Composable
private fun spanUse(model: CutModel, shelf: com.pocketstudio.model.CutShelf, actions: StemBoardActions): SpanUse? {
    val sp = model.span ?: return null
    if (sp.id.isNotEmpty()) return shelf.piece(model.setId, sp.id)?.let { spanUse(model, it, sp, actions) }
    // S-39-4: just sent, « Un bout » is let go and is no piece any more; the piece it was still has pads to bring up to date.
    for (piece in shelf.pieces(model.setId, model.stem)) {
        if (piece.start == sp.start && piece.end == sp.end) androidx.compose.runtime.key(piece.id) { spanUse(model, piece, sp, actions) }?.takeIf { it.moved }?.let { return it }
    }
    return null
}

@Composable
private fun spanUse(model: CutModel, piece: com.pocketstudio.model.ShelfPiece, sp: com.pocketstudio.model.CutPiece, actions: StemBoardActions): SpanUse? {
    if (piece.uses.isEmpty()) return null
    val pads = piece.uses.filter { it.kind == PieceUse.PAD && it.pad >= 0 }.map { it.pad }
    // C18-remix-62: the bounds the places already have, as first seen, then after each update that arrived. Kept with the
    // board, not the screen: the pads still play the old sound after a visit elsewhere or to another stem.
    val alone = remember { androidx.compose.runtime.mutableStateMapOf<String, CutVisits.PadBounds>() }
    val known = CutVisits.padBounds(actions) ?: alone
    val key = "${model.setId}/${model.stem}/${piece.id}"
    // None of the pads known then left: these ones came with the bars where they are.
    // An update undone (or done again) in the project: the pads play the bounds they had with that sound.
    val base = (CutVisits.boundsPlayed(actions, key) ?: known[key])?.takeIf { it.pads.isEmpty() || pads.isEmpty() || pads.any(it.pads::contains) } ?: CutVisits.PadBounds(pads.toSet(), sp.start, sp.end)
    // V2-045: a track or a Remix cell is never brought up to date from here: each keeps the bounds it was first seen with,
    // whatever the pads play since.
    val kept = piece.uses.filterNot { it.kind == PieceUse.PAD && it.pad >= 0 }.associateBy { "$key/${it.kind}/${it.part}" }
    val here = CutVisits.PadBounds(emptySet(), sp.start, sp.end)
    // Put there again, from the workshop: the part (or the Remix cell) plays the piece as it is now.
    val work = actions.state.collectAsState()
    val put by remember(work) { derivedStateOf { work.value.landed } }
    val landed = put?.takeIf {
        it.kind != Landing.Kind.PAD && it.sel.setId == model.setId && it.sel.stem == model.stem && it.sel.startFrame == sp.start && it.sel.endFrame == sp.end
    }?.let { if (it.kind == Landing.Kind.LIVE) "$key/${PieceUse.LIVE}/" else "$key/${PieceUse.TRACK}/${it.part}" }
    androidx.compose.runtime.SideEffect {
        val now = base.copy(pads = pads.toSet())
        val gone = known.keys.filter { it.startsWith("$key/") && it !in kept }
        val first = kept.keys.filter { it !in known || (it == landed && known[it] != here) }
        if (known[key] == now && gone.isEmpty() && first.isEmpty()) return@SideEffect
        known[key] = now
        gone.forEach(known::remove)
        first.forEach { known[it] = here }
        CutVisits.save(actions)
    }
    // S-39-4, S-39-8: each pad by the sound it holds, where that is known; the others as the piece's pads were first seen.
    val behind = pads.filter { pad -> (CutVisits.padPlays(actions, model.setId, piece, pad) ?: (base.start to base.end)) != (sp.start to sp.end) }
    return SpanUse(key, piece.uses.map { it.label() }, behind, behind.isNotEmpty(), kept.filterKeys { it != landed && (known[it] ?: here) != here }.values.map { it.label() })
}

/** « 2 mesures · 0:04.2 » (or « 9 temps · … »): the length of « Un bout », in beats or bars first when it holds whole ones. */
internal fun spanLength(model: CutModel, frames: Long): String {
    val time = boardClock(frames)
    if (!model.hasGrid) return time
    val beats = frames / model.beat
    val whole = Math.round(beats).toInt()
    if (whole < 1 || kotlin.math.abs(beats - whole) > 0.05) return time
    val count = if (whole % 4 == 0) trCount(whole / 4, "1 mesure", "%d mesures") else trCount(whole, "1 temps", "%d temps")
    return "$count · $time"
}

/** « Début ici »: the bar with its tab on the left, as on the curve. */
private val StartHereIcon: ImageVector by lazy {
    ImageVector.Builder("Pocket.StartHere", 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = androidx.compose.ui.graphics.SolidColor(Color.Black)) {
            moveTo(13f, 2f); horizontalLineToRelative(2.5f); verticalLineToRelative(20f); horizontalLineToRelative(-2.5f); close()
            moveTo(6f, 7f); horizontalLineToRelative(7.5f); verticalLineToRelative(10f); horizontalLineToRelative(-7.5f); close()
            moveTo(17.5f, 11f); horizontalLineToRelative(4.5f); verticalLineToRelative(2f); horizontalLineToRelative(-4.5f); close()
        }
    }.build()
}

/** « Fin ici »: the bar with its tab on the right. */
private val EndHereIcon: ImageVector by lazy {
    ImageVector.Builder("Pocket.EndHere", 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = androidx.compose.ui.graphics.SolidColor(Color.Black)) {
            moveTo(8.5f, 2f); horizontalLineToRelative(2.5f); verticalLineToRelative(20f); horizontalLineToRelative(-2.5f); close()
            moveTo(10.5f, 7f); horizontalLineToRelative(7.5f); verticalLineToRelative(10f); horizontalLineToRelative(-7.5f); close()
            moveTo(2f, 11f); horizontalLineToRelative(4.5f); verticalLineToRelative(2f); horizontalLineToRelative(-4.5f); close()
        }
    }.build()
}

/** A magnet (the « Aimant » menu): a U, its two poles apart. */
private val MagnetIcon: ImageVector by lazy {
    ImageVector.Builder("Pocket.Magnet", 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = androidx.compose.ui.graphics.SolidColor(Color.Black)) {
            moveTo(4f, 2f); horizontalLineToRelative(5f); verticalLineToRelative(5f); horizontalLineToRelative(-5f); close()
            moveTo(15f, 2f); horizontalLineToRelative(5f); verticalLineToRelative(5f); horizontalLineToRelative(-5f); close()
            moveTo(4f, 8.5f); horizontalLineToRelative(5f); verticalLineTo(14f)
            arcToRelative(3f, 3f, 0f, false, false, 6f, 0f)
            verticalLineTo(8.5f); horizontalLineToRelative(5f); verticalLineTo(14f)
            arcToRelative(8f, 8f, 0f, false, true, -16f, 0f)
            close()
        }
    }.build()
}

@Composable
private fun Tool(icon: ImageVector, label: String, tag: String, modifier: Modifier, main: Boolean = false, lines: Int = 1, spoken: String? = null, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier.heightIn(min = 64.dp).clip(shape).background(if (main) Neon.Cyan else Neon.SurfaceHigh)
            .clickable(role = Role.Button, onClick = onClick).padding(vertical = 8.dp).testTag(tag)
            .semantics { if (spoken != null) contentDescription = spoken },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        val tint = if (main) Neon.OnAccent else Neon.TextPrimary
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        com.pocketstudio.ui.WholeWordsText(label, style = MaterialTheme.typography.labelLarge, color = tint, maxLines = lines, minScale = 0.6f, textAlign = TextAlign.Center)
    }
}

/** « Tes bouts · 6 », « Tout choisir », then the pieces three by three: number, length, tick, ▶. */
@Composable
private fun PieceList(model: CutModel, actions: StemBoardActions, work: State<StemBoardState>, modifier: Modifier, hint: PiecesBelow? = null, squeezed: Boolean = false) {
    val pieces = model.pieces
    // Tour 9, R7: a piece says whose it is, « Voix 1 », « Batterie 2 » (worked out here, nothing saved).
    val stemName = StemStore.label(Demucs.STEMS[model.stem.coerceIn(0, Demucs.STEMS.size - 1)])
    val chosen = model.chosen.toSet()
    // In a squeezed room the tiles come first, right under the curve, and this line after them.
    val head = @Composable {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Remix v37.4, n° 4a: the tag carries the count itself (merged), so « TES BOUTS · 13 » is read where cut_count is.
        SectionLabel(tr("Tes bouts · %d", pieces.size), modifier = Modifier.semantics(mergeDescendants = true) {}.testTag("cut_count"))
            // Lot « Aide à jour »: in this row (48 dp, the button's): the screen keeps its height.
            com.pocketstudio.ui.HelpDot(
                com.pocketstudio.app.help.ScreenHelp.CUT_SEND,
                about = listOf("cut_to_pads", "cut_to_track", "cut_to_live", "cut_piece_*", "cut_all"),
            )
            Spacer(Modifier.weight(1f))
            TextButton(onClick = model::chooseAll, enabled = pieces.isNotEmpty(), modifier = Modifier.testTag("cut_all")) {
                Text(if (chosen.size == pieces.size && pieces.isNotEmpty()) tr("Ne rien choisir") else tr("Tout choisir"), color = Neon.Cyan)
            }
        }
    }
    Column(if (squeezed) Modifier else modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (!squeezed) head()
        // Tour 10, mo28: tiles 4 to 6 went on under « Phrases / Au temps » with nothing saying so; the list fades out
        // at its bottom edge while more pieces wait below (rule 17 of docs/DESIGN.md).
        val list = rememberScrollState()
        hint?.inner = list
        Box((if (squeezed) modifier else Modifier).fillMaxWidth().then(if (hint != null) Modifier.onGloballyPositioned { hint.list = it; hint.recount() } else Modifier)) {
        Column(Modifier.fillMaxWidth().fadingVerticalEdges(list).verticalScroll(list), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            pieces.indices.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { i ->
                        val sel = model.selection(i)
                        val heard = work.value.playing?.let { heardAlone(it, sel) } == true
                        PieceTile(i, "$stemName ${i + 1}", pieces[i].frames, pieces[i].loop, i in chosen, heard,
                            Modifier.weight(1f).then(if (hint != null) Modifier.onGloballyPositioned { hint.items[i] = it; hint.recount() } else Modifier),
                            onTick = { model.toggleChosen(i) },
                            onPlay = { if (heard) actions.stop() else sel?.let { actions.play(it, loop = pieces[i].loop) } })
                    }
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
            Spacer(Modifier.height(4.dp))
        }
            // The fade's band, for the tests and the screen scans: what lies under it is meant to be faded.
            if (list.canScrollForward) Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(com.pocketstudio.ui.SCROLL_FADE).testTag("cut_pieces_more"))
        }
        if (squeezed) head()
    }
}

@Composable
private fun PieceTile(i: Int, name: String, frames: Long, loop: Boolean, ticked: Boolean, heard: Boolean, modifier: Modifier, onTick: () -> Unit, onPlay: () -> Unit) {
    val color = pieceColor(i)
    val shape = RoundedCornerShape(14.dp)
    val ground = androidx.compose.ui.graphics.lerp(Neon.Surface, color, 0.28f)
    // Tour 9, R5 (audit remix 1215): a touch on the piece plays it, a second one stops it (the whole tile, not a 40 dp
    // corner); its box, 48 dp in the top corner, chooses it (Fix 2, n° 7: a checkbox says whether it is ticked).
    Box(
        modifier.heightIn(min = 76.dp).clip(shape).background(ground)
            .border(if (ticked) 2.dp else 0.dp, if (ticked) Neon.Cyan else Color.Transparent, shape)
            .clickable(role = Role.Button, onClick = onPlay)
            .testTag("cut_piece_play_$i"),
    ) {
        Column(Modifier.padding(start = 10.dp, top = 8.dp, end = 44.dp, bottom = 8.dp)) {
            Text(name + if (loop) " ⟲" else "", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Neon.TextPrimary,
                maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(if (heard) Icons.Filled.Stop else Icons.Filled.PlayArrow, contentDescription = if (heard) tr("Arrêter") else tr("Écouter"),
                    tint = if (heard) Neon.Acid else Neon.TextPrimary, modifier = Modifier.size(18.dp))
                Text(boardClock(frames), style = MonoStyle, color = Neon.TextSecondary, maxLines = 1)
            }
        }
        Box(
            Modifier.align(Alignment.TopEnd).size(48.dp)
                .toggleable(value = ticked, role = Role.Checkbox, onValueChange = { onTick() })
                .semantics { contentDescription = tr("Bout %d", i + 1) }
                .testTag("cut_piece_$i"),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                if (ticked) Icons.Filled.CheckBox else Icons.Filled.CheckBoxOutlineBlank, contentDescription = null,
                tint = if (ticked) Neon.Cyan else Neon.TextSecondary, modifier = Modifier.size(24.dp),
            )
        }
    }
}


/** At the bottom: how many pieces are ticked and how long, then where they go (what was done, or why not: [SaidOver]). */
@Composable
private fun SendBar(model: CutModel, actions: StemBoardActions, work: State<StemBoardState>, outer: Modifier = Modifier.padding(12.dp), squeezed: Boolean = false, over: @Composable () -> Unit = {}) {
    val sels = model.toSend()
    val busy = work.value.busy
    var again by remember { mutableStateOf<List<StemSelection>?>(null) }
    var placing by remember { mutableStateOf<List<StemSelection>?>(null) }
    // A2: whatever is sent is in the workshop, and « Un bout » sent makes room for another.
    fun send(those: List<StemSelection>, dest: StemDestination) {
        CutVisits.sending(actions)
        actions.sendPieces(those, dest)
        model.sent(those)
    }
    fun copy(those: List<StemSelection>) {
        CutVisits.sentToPads(actions, those)
        CutVisits.sending(actions)
        CutVisits.sendCopies(actions, those)
        model.sent(those)
    }
    again?.let { those ->
        PadsAgainDialog(
            several = those.size > 1,
            onSend = { again = null; copy(those) },
            onDismiss = { again = null },
        )
    }
    placing?.let { those -> SongPlaceDialog(actions, those, onPick = { placing = null; send(those, it) }, onDismiss = { placing = null }) }
    Column(
        Modifier.fillMaxWidth().then(outer).clip(RoundedCornerShape(18.dp)).background(Neon.Surface)
            .padding(horizontal = 12.dp, vertical = if (squeezed) 6.dp else 10.dp).testTag("cut_send"),
        verticalArrangement = Arrangement.spacedBy(if (squeezed) 4.dp else 8.dp),
    ) {
        if (model.single) over()
        else Box(contentAlignment = Alignment.CenterStart) {
            // V1-073: the bar is as tall with nothing ticked as with every piece ticked: a tile stays where it was ticked.
            // « Retirer » spreads over the bar's own margins, a line of text high for the bar: the curve keeps its room (a left
            // thumb chooses a piece there, RemixLeftThumbSeatTest a7) and the touch still gets 48 dp (Compose widens it).
            CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 36.dp) {
                Column(Modifier.unseen()) { NothingChosen(Modifier) }
                Row(Modifier.unseen(), verticalAlignment = Alignment.CenterVertically) {
                    Text(chosenText(maxOf(model.pieces.size, 2), model.pieces.sumOf { it.frames }), style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                    TextButton(onClick = {}, enabled = false, modifier = Modifier.overMargins()) { Text(tr("Retirer")) }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (sels.isEmpty()) NothingChosen(Modifier.weight(1f).testTag("cut_chosen"))
                    else Text(chosenText(sels.size, model.chosenFrames), style = MaterialTheme.typography.titleSmall, color = Neon.Cyan, modifier = Modifier.weight(1f).testTag("cut_chosen"))
                    // CMA-10 (tour 6, Ba-3): with pieces chosen, nothing told how to take one back; « Retirer » unticks them
                    // (a tile's own tick still takes one back alone).
                    if (sels.isNotEmpty()) TextButton(
                        onClick = { model.chosen.toList().forEach(model::toggleChosen) },
                        modifier = Modifier.overMargins().testTag("cut_unchoose"),
                    ) { Text(tr("Retirer"), color = Neon.Cyan) }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val enabled = sels.isNotEmpty() && busy == null
            // Lot F51, SONS-08: a piece already on a pad is asked about before a copy is made.
            // Audit remix 1215, W5: the same three words, in the same order, here and on the board. No « Garder »:
            // every piece cut is already on the workshop's shelf.
            Send(Icons.Filled.GridView, tr("Sur un pad"), "cut_to_pads", enabled, main = true, icons = !squeezed) {
                // V2-001: no pad for a copy: said at once, not promised by the question.
                if (CutVisits.onPads(actions, sels)) { if (CutVisits.roomForCopies(actions)) again = sels else copy(sels) }
                else { CutVisits.sentToPads(actions, sels); send(sels, StemDestination.Pad()) }
            }
            Send(Icons.Filled.ViewDay, tr("Dans le morceau"), "cut_to_track", enabled, icons = !squeezed) {
                // V1-147: where, asked first.
                if (CutVisits.asksPlace(actions)) placing = sels else send(sels, StemDestination.Track())
            }
            Send(Icons.Filled.ViewStream, tr("Dans le Live"), "cut_to_live", enabled, icons = !squeezed) { send(sels, StemDestination.Live) }
        }
    }
}

/** « 3 bouts choisis · 0:12 au total »; C18-remix-151: under a second, to the tenth (« 0:00 » said nothing was chosen). */
private fun chosenText(count: Int, frames: Long): String =
    trCount(count, "1 bout choisi · %2\$s au total", "%1\$d bouts choisis · %2\$s au total", count,
        if (frames < BOARD_RATE) boardClock(frames.coerceAtLeast(BOARD_RATE / 10L)) else boardClock(frames).substringBefore('.'))

@Composable
private fun NothingChosen(modifier: Modifier) =
    Text(tr("Coche des bouts pour les mettre sur un pad ou une piste."), style = MaterialTheme.typography.titleSmall, color = Neon.TextSecondary, modifier = modifier)

/** « Un bout »'s instruction: on top of the curve at a normal font (tour 7, lot 2 D3), under its tools otherwise. */
@Composable
private fun SpanHint() = Text(
    tr("Place Début et Fin, puis mets ce bout sur un pad ou dans le morceau."),
    style = MaterialTheme.typography.titleSmall, color = Neon.TextSecondary, modifier = Modifier.testTag("cut_chosen"),
)

@Composable
private fun androidx.compose.foundation.layout.RowScope.Send(icon: ImageVector, label: String, tag: String, enabled: Boolean, main: Boolean = false, icons: Boolean = true, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    // Four buttons alike (a filled one read as a chosen chip, like « Voix »): the first only has its icon in orange.
    val ground = if (enabled) Neon.SurfaceHigh else Neon.SurfaceHigh.copy(alpha = 0.5f)
    val tint = if (enabled) Neon.TextPrimary else Neon.TextSecondary
    val iconTint = if (enabled && main) Neon.Cyan else tint
    Column(
        Modifier.weight(1f).heightIn(min = 60.dp).clip(shape).background(ground)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick).padding(vertical = 6.dp).testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (icons) Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
        // Tour 6, R1 (E c, pt-BR at 200 %: « Guard / ar »): a word never split over two lines.
        com.pocketstudio.ui.WholeWordsText(label, style = MaterialTheme.typography.labelMedium, color = tint, maxLines = 2, minScale = 0.6f, textAlign = TextAlign.Center)
    }
}
