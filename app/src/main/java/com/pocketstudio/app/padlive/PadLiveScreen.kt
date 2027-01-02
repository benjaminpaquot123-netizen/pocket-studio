package com.pocketstudio.app.padlive

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.withFrameNanos
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.relocation.BringIntoViewRequester
import kotlin.math.abs
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketstudio.app.session.PadClock
import com.pocketstudio.app.session.livePadColor
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LiveDivision
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadMode
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.MonoStyle
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.hit
import com.pocketstudio.ui.padLight
import com.pocketstudio.ui.rememberPadLight

/** What Pad Live shows (n° 25, lot B1, `docs/maquettes/padlive-trois.png`). */
class PadLiveUi(
    val pads: LivePads,
    /** Per pad of the four pages: 0 off, 1 waiting for its beat, 2 playing. */
    val states: List<Int>,
    val page: Int,
    /** The pack last put on the pads (its id, [PadLive.PACKS]). */
    val pack: String,
    val playing: Boolean,
    val tempoBpm: Double,
    val beatsPerBar: Int,
    /** « Préparation du pack Trap… » (null: ready). */
    val busy: String? = null,
    /** A held effect works on the music: the pads that play wear its veil. */
    val effectHeld: Boolean = false,
    val canUndo: Boolean = false,
    /** Lot B2: « Bégaie »'s division and the « Montée »'s length in bars (the project's effect settings). */
    val chop: LiveDivision = LiveDivision.SIXTEENTH,
    val riserBars: Int = 4,
    /** Lot B2: « Enregistrer ce que je joue ». */
    val played: PlayedTakeUi = PlayedTakeUi.Ready,
    /** Lot B2: the empty pad a take goes on (« A12 »; null: none free). */
    val emptyPad: String? = null,
    /** A word to show once (a take placed, too short…), null: none. */
    val message: String? = null,
    /** Lot B3: the challenge (« Défi ») and the pad its example lights now (null: none). */
    val challenge: ChallengeUi = ChallengeUi.Off,
    val challengeLit: Int? = null,
    /** Audit ultra round 1, n° 9: the best stars of each challenge (the panel's list). */
    val challengeStars: List<Int> = emptyList(),
    /** Lot B3: a Live take (● REC) just kept: « Perf gardée » with Écouter and Partager; its song lasts [perfSeconds]. */
    val takeDone: Boolean = false,
    val perfSeconds: Int = 0,
    /** T18-01, V2-136: that take again, Pad Live left and opened again since. */
    val perfAgain: Boolean = false,
    /** T18-01: how long that take itself lasts (the song may hold other parts before it). */
    val takeSeconds: Int = perfSeconds,
    /** T17-87: pages with no sound yet that fill themselves as soon as they are shown ([reservedPages]). */
    val reserved: Set<Int> = emptySet(),
)

/**
 * Tour 6, padlive2 (P4, control seat A b #11: « le ▶ du haut reste ▶ avec 3 boucles en route »): something plays, the
 * transport or loops started on their own (waiting for their line included, a hit ringing not); the play buttons show ■ then.
 */
internal val PadLiveUi.soundsNow: Boolean
    // A « coup » ringing is not music playing (review of padlive2): only loops, lit or waiting, count.
    get() = playing || states.withIndex().any { (pad, state) -> state != 0 && pads.at(pad)?.oneShot == false }

/** What a touch on a play button does: ▶ starts the music; ■ stops what plays (the transport's ■ also cuts the pads; pads alone: « Tout couper »). */
internal fun PadLiveActions.playOrStop(ui: PadLiveUi): () -> Unit = if (!ui.playing && ui.soundsNow) stopAll else togglePlay

/** Every gesture of Pad Live, given by the app. */
class PadLiveActions(
    val back: () -> Unit = {},
    val togglePlay: () -> Unit = {},
    val nudgeTempo: (Int) -> Unit = {},
    val openTempo: () -> Unit = {},
    /** A finger down (true) on a pad of any page, or up (false). */
    val touch: (pad: Int, down: Boolean) -> Unit = { _, _ -> },
    val setPage: (Int) -> Unit = {},
    val choosePack: (String) -> Unit = {},
    /** An empty pad: the one sound browser, for it. */
    val browse: (pad: Int) -> Unit = {},
    val setMode: (pad: Int, PadMode) -> Unit = { _, _ -> },
    val setGroup: (pad: Int, Int) -> Unit = { _, _ -> },
    val setBeats: (pad: Int, Int) -> Unit = { _, _ -> },
    /** LP-34: the pad's own name (a take renamed). */
    val setName: (pad: Int, String) -> Unit = { _, _ -> },
    /** The name field of a pad opens, then closes. */
    val nameOpen: (pad: Int) -> Unit = {},
    val nameDone: () -> Unit = {},
    val setGain: (pad: Int, Float) -> Unit = { _, _ -> },
    val clear: (pad: Int) -> Unit = {},
    val stopAll: () -> Unit = {},
    /** Held effects: Filtre (null: let go; 0 grave .. 1 aigu), Écho, Roulement, then Montée, Chute, Bégaie under « Plus ». */
    val filter: (Float?) -> Unit = {},
    /** Lot B2: the filter's resonance from its panel (0..1; null: back to its rest). */
    val resonance: (Float?) -> Unit = {},
    val echo: (Boolean) -> Unit = {},
    /** The roll at a division (lot B2: chosen on its panel; null: let go). */
    val roll: (LiveDivision?) -> Unit = {},
    val riser: () -> Unit = {},
    val brake: (Boolean) -> Unit = {},
    val stutter: (Boolean) -> Unit = {},
    val undo: () -> Unit = {},
    /** « Plus » › the whole Live page (bricks, notes, Acid 303) of the same project. */
    val openLive: () -> Unit = {},
    /** « Plus » › the effects box of the pads' strip. */
    val effects: () -> Unit = {},
    /** Lot B2: row [Int] (0..3) of the page shown launched together, on the bar. */
    val launchRow: (Int) -> Unit = {},
    /** Lot B2: a pad's own sound (pitch in semitones, backwards, attack and release in seconds). */
    val setPitch: (pad: Int, Int) -> Unit = { _, _ -> },
    val setReverse: (pad: Int, Boolean) -> Unit = { _, _ -> },
    val setAttack: (pad: Int, Float) -> Unit = { _, _ -> },
    val setRelease: (pad: Int, Float) -> Unit = { _, _ -> },
    /** Lot B2: « Enregistrer ce que je joue » touched, and where its take goes. */
    val played: () -> Unit = {},
    val placeOnPad: () -> Unit = {},
    val placeInBrick: () -> Unit = {},
    val dropTake: () -> Unit = {},
    val messageShown: () -> Unit = {},
    /** Lot B3: « Défi » opens the challenge panel; its buttons. */
    val challenge: () -> Unit = {},
    val challengeActions: ChallengeActions = ChallengeActions(),
    /** Lot B3: « Partager ma perf »; the kept take's « Écouter » and its line closed. */
    val share: () -> Unit = {},
    val listenTake: () -> Unit = {},
    val dismissTake: () -> Unit = {},
)

/**
 * Pad Live on the whole screen: the pads ready to play, the tempo, three held effects, « Plus »
 * for the rest. Above: back, ▶/■, « − 124 + », ● (the Live take, [record]). Then the pages A to
 * D and « Pack : Fête ▾ », the 16 pads of the page, the effects, « Plus ». Each pad wears the one
 * light of every pad ([padLight]): nothing moves on a pad that does not play.
 */
@Composable
fun PadLiveScreen(
    ui: PadLiveUi,
    actions: PadLiveActions,
    /** Transport steps since play (-1: stopped), read only by the pads' clock. */
    clockOf: () -> Int,
    record: @Composable () -> Unit = {},
    /** Tests: the pads' clock does not run (a still capture). */
    still: Boolean = false,
    /** Lot B3: the pads' levels (the engine's, [com.pocketstudio.engine.NativeEngine.clipLevels]); null: the lights stay full while they play. */
    readLevels: ((FloatArray) -> Unit)? = null,
    /** Lot B3: the levels the lights read (tests give theirs). */
    levels: PadLevels = remember { PadLevels() },
    /** Lot B3: « Fête » shown (tests). */
    partyAtStart: Boolean = false,
    /** Lot L22, RET-177: « Tempo calé sur … · Annuler » (the tabs' banner is hidden under Pad Live); null: none. */
    banner: (@Composable () -> Unit)? = null,
) {
    var party by rememberSaveable { mutableStateOf(partyAtStart) }
    // C18-live-55, -70, -104: kept and followed here, before the big pads take the screen: coming back, « Annuler » still
    // speaks of my last action, the roll keeps the speed I chose and the « Montée » is still seen going.
    val held = remember { HeldFx() }
    LaunchedEffect(held.riser.run) { held.riser.follow() }
    // C18-live-67: stopped, « Montée » goes out with its sound (the change only: it is heard without the music too).
    var wasPlaying by remember { mutableStateOf(ui.playing) }
    LaunchedEffect(ui.playing) {
        if (wasPlaying && !ui.playing) held.riser.stop()
        wasPlaying = ui.playing
    }
    // Lot F15, LP-46: after a pack, a visible « Annuler » under the pads (it was only under « Plus »); T17-45: after « Vider » too.
    val packUndo = remember { PackUndo() }
    LaunchedEffect(ui.busy, ui.pads, ui.canUndo, ui.tempoBpm, ui.song) { packUndo.follow(ui.busy != null, ui.pads, ui.canUndo, ui.tempoBpm, ui.song) }
    LaunchedEffect(packUndo.offered) {
        if (packUndo.offered != null) {
            kotlinx.coroutines.delay(PACK_UNDO_MS)
            packUndo.drop()
        }
    }
    // The settings closed without « Vider »: a later change of that pad is another story.
    LaunchedEffect(packUndo.closed) {
        if (packUndo.closed != null) {
            kotlinx.coroutines.delay(1_000)
            packUndo.forgetClosed()
        }
    }
    // Lot F15, LP-39: right after a take, « Annuler (défaire) » says what it erases and asks first.
    // V2-003: kept with the project's own screens, so that « annuler » asks too once Pad Live was left and opened again.
    val keptTake = LocalViewModelStoreOwner.current?.let { viewModel<KeptTakeUndo>(it) }
    val takeUndo = remember(keptTake) { keptTake?.again(ui) ?: TakeUndo() }
    LaunchedEffect(ui.takeDone, ui.played, ui.pads, ui.message, ui.canUndo, ui.tempoBpm, ui.song) { takeUndo.follow(ui) }
    val atLeaving by androidx.compose.runtime.rememberUpdatedState(ui to actions)
    DisposableEffect(keptTake) { onDispose { keptTake?.left(atLeaving.first) } }
    // P-20, V2-260: a word read here is not said again when Pad Live opens later; the phone only turned, it stays.
    val wordRead = remember { arrayOfNulls<String>(1) }
    // That word gone, the same one said again is a new one.
    LaunchedEffect(ui.message) { if (ui.message != wordRead[0]) wordRead[0] = null }
    val activity = androidx.activity.compose.LocalActivity.current
    DisposableEffect(Unit) {
        onDispose {
            val word = atLeaving.first.message
            if (word != null && word == wordRead[0] && activity?.isChangingConfigurations != true) atLeaving.second.messageShown()
        }
    }
    LaunchedEffect(takeUndo.placing) {
        if (takeUndo.placing) {
            kotlinx.coroutines.delay(TAKE_PLACING_MS)
            takeUndo.stopPlacing()
        }
    }
    // Kept through « Gros pads »: the kept take's line, gone from over the effects, does not come back with them.
    var perfCovered by remember { mutableStateOf(false) }
    val perfThere = ui.takeDone || ui.perfAgain
    LaunchedEffect(perfThere) { if (!perfThere) perfCovered = false }
    if (party) {
        androidx.activity.compose.BackHandler { party = false }
        PartyScreen(ui, actions, clockOf, levels, readLevels, leave = { party = false }, still = still, record = record)
        return
    }
    var more by rememberSaveable { mutableStateOf(false) }
    // T12-82: a challenge that opens folds « Plus »: left open, the room kept for the pads hid the challenge's buttons
    // (« À moi ! »). Opened again during the challenge, « Plus » stays (a turned phone too: only the opening folds it).
    val challenged = ui.challenge != ChallengeUi.Off
    var wasChallenged by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(challenged) {
        if (challenged && !wasChallenged) more = false
        wasChallenged = challenged
    }
    // T17-64, T17-65: back closes what is open over the pads (« Plus », else the challenge) before it leaves Pad Live.
    if (androidx.activity.compose.LocalOnBackPressedDispatcherOwner.current != null) {
        androidx.activity.compose.BackHandler(enabled = challenged) { actions.challengeActions.close() }
        androidx.activity.compose.BackHandler(enabled = more) { more = false }
    }
    // Lot F44, LP-48: ▶ says what it starts (the project's music and the lit pads), under the pads, for a moment.
    var playSaid by remember { mutableStateOf<String?>(null) }
    val onPlay = {
        val act = actions.playOrStop(ui)
        // Review: ■ takes the note away with the music.
        playSaid = if (!ui.playing && !ui.soundsNow) tr("▶ joue la musique du projet et la première ligne de la page qui a une boucle.") else null
        act()
    }
    var settingsOf by rememberSaveable { mutableStateOf<Int?>(null) }
    // T18-13, V2-091: back from « Changer le son », the settings it was asked from are there again.
    var backTo by rememberSaveable { mutableStateOf<Int?>(null) }
    val choosing = LocalPadSoundChoice.current
    LaunchedEffect(choosing) {
        if (!choosing) {
            backTo?.let { settingsOf = it }
            backTo = null
        }
    }
    val clock = remember { PadClock() }
    val statesNow by rememberUpdatedState(ui.states)
    val clipsNow by rememberUpdatedState(ui.pads.all)
    val clockNow by rememberUpdatedState(clockOf)
    val tempoNow by rememberUpdatedState(ui.tempoBpm)
    val barNow by rememberUpdatedState(ui.beatsPerBar)
    val readNow by rememberUpdatedState(readLevels)
    // One frame clock for every pad, only while something plays: still otherwise.
    val active = !still && (ui.playing || ui.states.any { it != 0 })
    LaunchedEffect(active) {
        if (!active) {
            clock.stop()
            // Stopped: every light falls dark (a still capture keeps the levels it was given).
            if (!still) levels.clear()
            return@LaunchedEffect
        }
        val tick: (Long) -> Unit = { n ->
            clock.tick(n, clockNow(), statesNow, clipsNow, tempoNow, barNow)
            readNow?.let { levels.update(it) }
        }
        androidx.compose.runtime.withFrameNanos(tick)
        // Tour 10, ANIM-2: then on the shared grid of what moves, never at every vsync.
        com.pocketstudio.app.session.padClockLoop(tick)
    }
    // Lot D: lying down (a phone turned, a tablet), the pads fill the left and the scene's
    // controls (pages, effects, « Plus », the big red button) stand on the right, in reach of
    // the other hand; upright, one column as on the mockup.
    BoxWithConstraints(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(lerp(Neon.Background, Color.Black, 0.2f), lerp(Neon.Background, Color.Black, 0.5f))))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 12.dp)
            .testTag("padlive"),
    ) {
        val lying = padLiveLying(maxWidth, maxHeight)
        val packOffer = packUndo.offered
        val onPack: (String) -> Unit = { packUndo.chose(it, ui.pads, ui.song) }
        val offerShown = packOffer != null && ui.busy == null
        // T17-28: when the undo leaves (12 s), no other button takes its place under a finger on its way. A performance
        // kept before stays under « Plus » (the next one says itself); the tempo by the thumb waits for something played.
        // A performance made while the undo shows: « Annuler » would take that one away unasked, so it leaves at once.
        var perfSeen by remember { mutableStateOf(ui.takeDone) }
        LaunchedEffect(offerShown, ui.takeDone) {
            if (ui.takeDone && offerShown) if (perfSeen) perfCovered = true else packUndo.withdraw()
            perfSeen = ui.takeDone
        }
        val perfLine = perfThere && !perfCovered
        val played = Triple(ui.states, ui.playing, ui.page)
        var heldAt by remember { mutableStateOf<Triple<List<Int>, Boolean, Int>?>(null) }
        LaunchedEffect(offerShown, played) { if (offerShown) heldAt = played else if (heldAt != played) heldAt = null }
        val spotHeld = heldAt != null
        var asking by remember { mutableStateOf<String?>(null) }
        // Review: the take's note ended (another change, nothing left to undo): its question goes too.
        LaunchedEffect(takeUndo.what) { if (takeUndo.what == null) asking = null }
        val askUndo: () -> Unit = {
            val what = takeUndo.what
            if (what == null) actions.undo() else asking = what
        }
        asking?.let { what ->
            TakeUndoDialog(
                what,
                yes = {
                    asking = null
                    takeUndo.clear()
                    actions.undo()
                },
                keep = { asking = null },
            )
        }
        // T17-55: on a short screen with a big text, the pads' names need this room first.
        val roomy = maxHeight >= 700.dp || LocalDensity.current.fontScale <= 1.15f
        val side = padLiveSidePanel(maxWidth)
        val notes: @Composable (overControls: Boolean) -> Unit = { overControls ->
            // L22 review: the tempo banner (12 s at most) is the only note while it shows, a loading line apart:
            // two notes together outgrew NOTES_ROOM and covered the pads' bottom row (mo12).
            // T17-99: where the take is comes before its tempo.
            val bannerOnly = banner != null && ui.busy == null && ui.message == null
            if (bannerOnly) banner?.invoke()
            ui.busy?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium, color = Neon.TextSecondary, modifier = Modifier.testTag("padlive_busy"))
            }
            // One note at a time under the pads (NOTES_ROOM): the pack's « Annuler » first, while it lasts.
            // Over the effects or the pages (V1-075), ✕ gives them back at once.
            if (!bannerOnly && offerShown) PackUndoLine(packOffer!!, close = if (overControls) packUndo::withdraw else null) { packUndo.drop(); actions.undo() }
            if (!bannerOnly && !offerShown) {
                val said = if (ui.busy != null) null else ui.message ?: playSaid
                androidx.compose.runtime.SideEffect { if (said != null) wordRead[0] = said }
                val saidShown: () -> Unit = if (ui.message != null) actions.messageShown else ({ playSaid = null })
                // LP-06, LP-54: with a performance just kept, the word is said in its band (two lines were written over the
                // last row of pads), and the band stays.
                if (perfLine) PerfLine(ui, actions, said, saidShown) else said?.let { PadLiveMessage(it, saidShown) }
            }
        }
        if (!lying) {
            val notesShown = banner != null || ui.busy != null || ui.message != null || playSaid != null || perfLine || offerShown
            // Lot F45, LP-14: a tall phone held in one hand keeps the tempo right under the pads, in the room kept there
            // for the notes when none shows (the tempo was only at the top, out of the thumb's reach).
            // Challenge open, its frame takes the room under the pads (and says its tempo): no tempo laid over them.
            val reach = maxHeight >= REACH_TEMPO_FROM && !notesShown && !spotHeld && ui.challenge == ChallengeUi.Off
            // V2-126: what « Plus » opens scrolls with the effects, in one column: the pads keep the height of their names.
            val unfolds = remember { MutableTransitionState(more) }
            unfolds.targetState = more
            val opened = ui.challenge == ChallengeUi.Off && (unfolds.currentState || unfolds.targetState)
            val moreRow: @Composable () -> Unit = { MoreRow(ui, actions, party = { party = true }, perfSaid = perfLine, undo = askUndo) }
            val unfolded = remember { Unfolded() }
            PadLiveUpright(
                bar = { PadLiveBar(ui, actions, record, onPlay, oneLine = true) },
                page = { PageRow(ui, actions, onPack) },
                pads = { most, leaves ->
                // Audit lot 6, U21: the notes (« Perf gardée », a message) under the pads, in the room the grid leaves
                // below them: above, they pushed the pads down and made them smaller under the playing finger.
                // Tour 11, mo12: the pads now fill the height too, so the notes get a fixed room under them (laid over
                // it, the grid never measured against it): showing or hiding a note never moves nor shrinks a pad.
                // V1-075: nor on a short screen, whose grid leaves no room ([leaves]): the note goes over the effects
                // (over the pages while the challenge or « Plus » is open).
                Box(Modifier.fillMaxSize()) {
                    PadsGrid(ui, actions, clock, held, readLevels, levels, settings = { settingsOf = it }, Modifier.fillMaxSize(), room = NOTES_ROOM, most = most)
                    if (leaves) Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        notes(false)
                        // Only in the room the grid really leaves under its pads (« Plus » open, the pads take it back).
                        if (reach) PadLiveReachTempo(ui, actions)
                    }
                }
                },
                notes = if (!notesShown) null else ({
                    // What it covers is needed again: a kept performance waits under « Plus » after a moment (✕ frees it at once).
                    if (perfLine) LaunchedEffect(Unit) {
                        kotlinx.coroutines.delay(PACK_UNDO_MS)
                        perfCovered = true
                    }
                    // Whole, and nothing touched through it.
                    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Neon.Background).pointerInput(Unit) {}, contentAlignment = Alignment.Center) { notes(true) }
                }),
                top = {
                    if (ui.challenge != ChallengeUi.Off) PadLiveTop(ui, actions, more, held, roomed = true)
                    else Column(Modifier.fillMaxWidth().testTag("padlive_effects_scroll").verticalScroll(rememberScrollState())) {
                        PadLiveTop(ui, actions, more, held)
                        Box(Modifier.layout { m, c -> m.measure(c).let { unfolded.height = it.height; layout(it.width, it.height) { it.place(0, 0) } } }) {
                            androidx.compose.animation.AnimatedVisibility(unfolds) { Box(Modifier.padding(top = 10.dp)) { moreRow() } }
                        }
                    }
                },
                overTop = ui.challenge == ChallengeUi.Off && !more,
                more = { if (ui.challenge != ChallengeUi.Off) AnimatedVisibility(unfolds) { moreRow() } },
                unfolded = unfolded,
                line = if (saysTwoTakes(ui, more)) ({ compact -> TwoTakesLine(compact = compact) }) else null,
                bottom = { PadLiveBottomRow(ui, actions, more, toggleMore = { more = !more }) },
                // T12-82: « Plus » open, its row takes the room first, but the pads keep a size a finger can touch.
                minPads = when {
                    ui.challenge == ChallengeUi.Off -> if (opened) namesKept(LocalDensity.current.fontScale) else 0.dp
                    more -> PADS_TOUCH_ROW * 4 + 8.dp * 3
                    else -> padsKept(LocalDensity.current.fontScale)
                },
                minTop = when {
                    opened -> EFFECTS_KEPT
                    ui.challenge == ChallengeUi.Off -> 0.dp
                    more -> CHALLENGE_KEPT
                    else -> challengeKept(LocalDensity.current.fontScale)
                },
                roomy = roomy,
            )
        } else {
            val helpInBar = side < SIDE_WITH_HELP
            // V1-094: the red row pinned, what « Plus » opens could be under the fold: the column scrolls to it. The effects
            // are there at once; under a challenge, its buttons once unfolded.
            val opened = remember { BringIntoViewRequester() }
            LaunchedEffect(more) {
                if (!more) return@LaunchedEffect
                if (challenged) kotlinx.coroutines.delay(MORE_UNFOLDS_MS) else withFrameNanos {}
                opened.bringIntoView()
            }
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PadLiveBar(ui, actions, record, onPlay, playedHelp = helpInBar)
                Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Lot F43, LP-05: lying down too, the notes are laid over the room kept under the pads (in a column
                    // under them, a take's line shrank and moved every pad).
                    Box(Modifier.weight(1f).fillMaxHeight()) {
                        PadsGrid(ui, actions, clock, held, readLevels, levels, settings = { settingsOf = it }, Modifier.fillMaxSize().testTag("padlive_pads_side"), room = NOTES_ROOM, roomKept = true)
                        Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) { notes(false) }
                    }
                    // Lot F45, LP-52: the big red button's row pinned at the bottom, by the thumb (in the scrolling column, a
                    // big text pushed « Tout couper » under the screen's edge); what is above it scrolls. « Plus » open,
                    // it stays there (V1-094): sent back to the scrolling column's end, « Tout couper » and « Enregistrer » were cut.
                    Column(Modifier.width(side).fillMaxHeight().testTag("padlive_side"), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            // T17-34: lying down, an open challenge comes first (under the pages, its buttons were below the fold).
                            if (challenged) PadLiveTop(ui, actions, more, held)
                            PageRow(ui, actions, onPack)
                            if (!challenged) Box(Modifier.bringIntoViewRequester(opened)) { PadLiveTop(ui, actions, more, held) }
                            AnimatedVisibility(more, if (challenged) Modifier.bringIntoViewRequester(opened) else Modifier) { MoreRow(ui, actions, party = { party = true }, perfSaid = perfLine, undo = askUndo) }
                            // T17-55: here the line scrolls with the effects (pinned over the red buttons, it hid them).
                            // PADC-01: a third line here (« … » in German from 130 %, in French at 200 %): the column scrolls, no pad moves.
                            if (saysTwoTakes(ui, more)) TwoTakesLine(lines = TWO_TAKES_LINES + 1)
                        }
                        PadLiveBottomRow(ui, actions, more, helpInBar, toggleMore = { more = !more })
                    }
                }
            }
        }
    }
    settingsOf?.let { pad ->
        val clip = ui.pads.at(pad)
        if (clip == null) settingsOf = null
        else PadSettingsSheet(pad, clip, actions, beatsPerBar = ui.beatsPerBar, changing = { backTo = pad }, close = {
            settingsOf = null
            packUndo.closing(pad, ui.pads)
        })
    }
    (ui.played as? PlayedTakeUi.Done)?.let { PlayedTakeSheet(it.bars, ui.emptyPad, actions) }
}

/** Lot D: Pad Live lying down (pads on the left, controls on the right) from this room on. */
internal fun padLiveLying(width: androidx.compose.ui.unit.Dp, height: androidx.compose.ui.unit.Dp): Boolean = width > height && width >= 520.dp

/** Lying down, the controls' column: about a third of the screen. */
private fun padLiveSidePanel(width: androidx.compose.ui.unit.Dp): androidx.compose.ui.unit.Dp = (width * 0.36f).coerceIn(250.dp, 480.dp)

/** The buttons of « Plus » have unfolded after this. */
private const val MORE_UNFOLDS_MS = 400L

/** Under it (phones under about 800 dp wide lying down), the red button takes the room of its « ? », whose words go in the bar's « ? ». */
private val SIDE_WITH_HELP = 280.dp

/** The 16 pads of the page shown, each row's ▶ at its end, a held effect's panel over the last rows. */
@Composable
private fun PadsGrid(
    ui: PadLiveUi,
    actions: PadLiveActions,
    clock: PadClock,
    held: HeldFx,
    readLevels: ((FloatArray) -> Unit)?,
    levels: PadLevels,
    settings: (Int) -> Unit,
    modifier: Modifier,
    room: Dp = 0.dp,
    /** Lying down: [room] is kept at the pads' expense, whatever shows. */
    roomKept: Boolean = false,
    /** Where [room] is kept at the pads' expense ([PadLiveUpright]): the height of a pad, a note shown or not. */
    most: Dp = Dp.Unspecified,
) {
    BoxWithConstraints(modifier) {
        val gap = 8.dp
        // Lot B2: each row's ▶ at its end (the row launched together, on the bar).
        val byWidth = (maxWidth - ROW_BUTTON - gap * 4) / 4
        val full = (maxHeight - gap * 3) / 4
        val withRoom = padWithRoom(maxHeight, room)
        // Square or taller when the screen has room (a phone upright), never past its row. Tour 11, mo12: at most 1.15
        // times its width, a tall phone (480 × 1040 dp) kept a third of the room under the pads empty: where the screen
        // has more, the pads grow (up to 1.75 times their width) into it, [room] still kept under them for the notes.
        // A short screen keeps the earlier size, a note shown or not (V1-075: the note goes over the effects there); lying
        // down, [roomKept]: lot F43, LP-05, the take's line no longer shrinks the pads.
        val before = minOf(byWidth * 1.15f, full)
        val side = when {
            withRoom >= before -> minOf(byWidth * 1.75f, withRoom)
            roomKept -> withRoom
            most != Dp.Unspecified -> minOf(before, most)
            else -> before
        }
        val challenge = ui.challenge.shown
        val colors = remember(ui.pads, ui.page, challenge) { padColors(ui.pads, ui.page, challenge) }
        // F15-B, LP-41: on the player's turn, the pad of the next hit to play is lit (its ring) and said.
        val next = (ui.challenge as? ChallengeUi.YourTurn)?.let { it.c.hits.getOrNull(it.taps)?.pad }
        // T17-29: a pad touched while the page's sounds are on their way: its list waits for them, and opens only if the
        // pad is still empty then (it opened over a pad about to be filled). Another page forgets it.
        var waiting by remember(ui.page) { mutableStateOf<Int?>(null) }
        val coming = ui.busy != null && PadLive.filled(ui.pads, ui.page) == 0
        val pads by rememberUpdatedState(ui.pads)
        val browse by rememberUpdatedState(actions.browse)
        LaunchedEffect(waiting, ui.busy != null) {
            val pad = waiting ?: return@LaunchedEffect
            if (ui.busy != null) return@LaunchedEffect
            kotlinx.coroutines.delay(SOUNDS_LAND_MS)
            waiting = null
            if (pads.at(pad) == null) browse(pad)
        }
        Column(Modifier.align(Alignment.TopCenter), verticalArrangement = Arrangement.spacedBy(gap)) {
            for (row in 0 until 4) {
                Row(horizontalArrangement = Arrangement.spacedBy(gap), verticalAlignment = Alignment.CenterVertically) {
                    for (col in 0 until 4) {
                        val slot = row * 4 + col
                        val pad = PadLive.pad(ui.page, slot)
                        val clip = ui.pads.at(pad)
                        // A challenge's example lights its pads as it plays (as if they played).
                        val state = if (ui.challengeLit == pad) 2 else ui.states.getOrElse(pad) { 0 }
                        PadLivePad(
                            pad, clip, colors[pad], state, clock, ui.effectHeld,
                            Modifier.size(width = byWidth.coerceAtMost(side * 1.35f), height = side),
                            touch = actions.touch,
                            empty = { if (coming) waiting = pad else { waiting = null; actions.browse(pad) } },
                            settings = { settings(pad) },
                            level = if (readLevels != null && ui.challengeLit != pad) ({ levels.of(pad) }) else null,
                            cue = next == pad && clip != null,
                            playing = ui.playing,
                        )
                    }
                    RowButton(ui, row, Modifier.size(width = ROW_BUTTON, height = side), actions.launchRow)
                }
            }
        }
        // A held effect's panel over the pads' last rows (the pads do not move under the finger).
        HeldFxPanel(held, Modifier.align(Alignment.BottomCenter).fillMaxWidth())
    }
}

/** As [PadsGrid] sizes its pads: the height of a pad that leaves [room] free under the grid. */
private fun padWithRoom(height: Dp, room: Dp = NOTES_ROOM): Dp = (height - room - 8.dp * 3) / 4

/** T17-29: the sounds may land on the pads a moment after « Préparation… » goes. */
private const val SOUNDS_LAND_MS = 300L

/** As [PadsGrid] sizes its pads: true when they leave [NOTES_ROOM] free under them. */
private fun gridLeavesRoom(width: Dp, height: Dp): Boolean = noteCost(width, height) <= 0.dp

/** As [PadsGrid] sizes its pads: the width of one. */
private fun padWidth(width: Dp): Dp = (width - ROW_BUTTON - 8.dp * 4) / 4

/** As [PadsGrid] sizes its pads: the height each one loses when a note shows under them (0 where the room is kept). */
private fun noteCost(width: Dp, height: Dp): Dp {
    val gap = 8.dp
    val byWidth = padWidth(width)
    return (minOf(byWidth * 1.15f, (height - gap * 3) / 4) - padWithRoom(height)).coerceAtLeast(0.dp)
}

/** Lot F45, LP-14: from this height (a tall phone held in one hand), the tempo again right under the pads. */
private val REACH_TEMPO_FROM = 760.dp

/** Lot F45, LP-58: with the challenge open, the pads' height kept (their names whole at [fontScale]): the challenge scrolls. */
private fun padsKept(fontScale: Float): Dp = PADS_KEPT_ROW * fontScale.coerceAtLeast(1f) * 4 + 8.dp * 3

private val PADS_KEPT_ROW = 64.dp

/** V2-126: with « Plus » open, the pads' height kept: their names on two lines, whole, at [fontScale]. */
private fun namesKept(fontScale: Float): Dp = (NAMES_KEPT_ROW + NAMES_KEPT_MORE * (fontScale - 1f).coerceAtLeast(0f)) * 4 + 8.dp * 3

private val NAMES_KEPT_ROW = 55.dp
private val NAMES_KEPT_MORE = 17.dp

/** What the effects keep in sight then: a row of them and the start of the next, which says that they scroll. */
private val EFFECTS_KEPT = 84.dp

/** The height (px) of what « Plus » opens inside the effects' column, written as it is measured (read in the same layout). */
private class Unfolded {
    var height = 0
}

/** T12-82: the least height of a pad under a finger, whatever is open around. */
private val PADS_TOUCH_ROW = 48.dp

/** T12-82: what the challenge keeps in sight then, its title and its close button (the rest scrolls). */
private val CHALLENGE_KEPT = 58.dp

/** S-15-2: « Plus » closed, what the challenge keeps in sight in a large text: the pads took its whole room at 200 %. */
private fun challengeKept(fontScale: Float): Dp = CHALLENGE_KEPT * fontScale.coerceIn(1f, 2f)

/**
 * Upright: the bar, the pages, the pads, then under them the effects or the challenge ([top]), « Plus » and the big red
 * button's row. Lot F45, LP-58: the challenge (scrolling) gives the pads at least [minPads] (it squeezed them until their
 * names were cut); anything else keeps its height and the pads take what is left, as before.
 */
@Composable
private fun PadLiveUpright(
    bar: @Composable () -> Unit,
    page: @Composable () -> Unit,
    /** Given the most height of a pad when the notes' room is kept at the pads' expense, else [Dp.Unspecified]. */
    pads: @Composable (most: Dp, leaves: Boolean) -> Unit,
    top: @Composable () -> Unit,
    more: @Composable () -> Unit,
    /** Over [bottom]; null: nothing to say. */
    line: (@Composable (compact: Boolean) -> Unit)?,
    bottom: @Composable () -> Unit,
    /** V1-075: the note to say where the grid leaves it no room under the pads: over [top] ([overTop]), else over the pages; null: none. */
    notes: (@Composable () -> Unit)?,
    /** False with the challenge or « Plus » open: [top] is tall then, a note over it would cut it in two or hide too much. */
    overTop: Boolean,
    minPads: Dp,
    /** What « Plus » opens within [top]: gone, the pads take its height back. */
    unfolded: Unfolded,
    /** The room [top] keeps before [minPads] is served (a very large text). */
    minTop: Dp = 0.dp,
    /** False on a short screen with a big text: the pads' names need the room of the line first, it is said [compact] there. */
    roomy: Boolean = true,
) {
    val lineHeight = rememberTwoTakesHeight()
    androidx.compose.ui.layout.SubcomposeLayout(Modifier.fillMaxSize()) { c ->
        val w = c.maxWidth
        val loose = androidx.compose.ui.unit.Constraints(maxWidth = w, maxHeight = c.maxHeight)
        val bars = subcompose("bar", bar).map { it.measure(loose) }
        val pages = subcompose("page", page).map { it.measure(loose) }
        val mores = subcompose("more", more).map { it.measure(loose) }
        val bottoms = subcompose("bottom", bottom).map { it.measure(loose) }
        val fixed = listOf(bars, pages, mores, bottoms)
        val shown = fixed.count { l -> l.any { it.height > 0 } } + 2
        val left = c.maxHeight - fixed.sumOf { l -> l.maxOfOrNull { it.height } ?: 0 }
        // T12-82: too short for the pads and [top] both, the rows come closer before the pads get too small.
        val short = minTop > 0.dp && left - 10.dp.roundToPx() * (shown - 1) < minPads.roundToPx() + minTop.roundToPx()
        var gap = (if (short) 5.dp else 10.dp).roundToPx()
        val rest = (left - gap * (shown - 1)).coerceAtLeast(0)
        // « Plus » folding, the line is back at once: its room is not taken from the pads.
        val lineBack = if (minPads > 0.dp && line != null) lineHeight(w, fontScale > 1.15f) + 6.dp.roundToPx() else 0
        val tops = subcompose("top", top).map { it.measure(loose.copy(maxHeight = (rest - minPads.roundToPx() - lineBack).coerceIn(0, rest).coerceAtLeast(minOf(minTop.roundToPx(), rest)))) }
        val topH = tops.maxOfOrNull { it.height } ?: 0
        var room = (rest - topH).coerceAtLeast(0)
        // T17-55: the line of both takes leaves the pads as still as without it when a note shows (« Perf gardée »).
        // Where it would take the room kept for the notes, that room is kept all the same, note or not, by pads a little
        // lower ([kept]); where they would get too low for their names (PADLIVE-COUCHE: the line was not said there, a small
        // phone or a big text never told), the line grows no more than at 130 %, and the rows come closer
        // to pay for it ([compact]). Decided for the room once
        // « Plus » is folded: while it folds, the line would show for a moment, then go. Its height is known before it
        // is composed: a line not said is not there at all (measured only, it stayed at the top left, over the title).
        var folded = room + (mores.maxOfOrNull { it.height }?.takeIf { it > 0 }?.let { it + gap } ?: 0)
        if (unfolded.height > 0 && mores.isEmpty()) folded = maxOf(room, rest - (topH - unfolded.height).coerceAtLeast(0))
        val still = noteCost(w.toDp(), folded.toDp()) <= 0.01.dp
        val lineRoom = if (line == null) 0 else lineHeight(w, false) + 6.dp.roundToPx()
        // V2-084: in a bigger text the line is said whole only where it takes nothing from the pads, else compact: they keep
        // their size of a normal text.
        val big = fontScale > 1.15f
        val free = roomy && (!big || padWithRoom((folded - lineRoom).toDp()) >= padWidth(w.toDp()) * 1.75f) && noteCost(w.toDp(), (folded - lineRoom).toDp()) <= noteCost(w.toDp(), folded.toDp()) + 0.01.dp
        val kept = roomy && !free && !big && padWithRoom((folded - lineRoom).toDp()) >= PADS_KEPT_ROW * (1f + (fontScale - 1f).coerceAtLeast(0f) / 2)
        val compact = line != null && !free && !kept
        val above = (if (compact) 2.dp else 6.dp).roundToPx()
        if (compact) {
            val gaps = shown - 1 - if (mores.any { it.height > 0 }) 1 else 0
            val closer = ((lineHeight(w, true) + above + gaps - 1) / gaps).coerceAtMost(gap - 3.dp.roundToPx()).coerceAtLeast(0)
            gap -= closer
            room += closer * (shown - 1)
            folded += closer * gaps
        }
        val said = line != null && lineHeight(w, compact) + above < room
        val lines = if (said) subcompose("line") { line!!(compact) }.map { it.measure(loose) } else emptyList()
        val lineH = if (said) (lines.maxOfOrNull { it.height } ?: 0) + above else 0
        val most = if (said && (kept || compact && still)) padWithRoom((folded - lineH).toDp()) else Dp.Unspecified
        val gridH = (room - lineH).toDp()
        val leaves = gridLeavesRoom(w.toDp(), gridH) || (most != Dp.Unspecified && padWithRoom(gridH) >= most)
        val covered = if (overTop && topH > 0) tops else pages
        val over = if (notes == null || leaves) {
            emptyList()
        } else {
            // As tall as the row it covers, so nothing of that row shows around it.
            val row = covered.maxOfOrNull { it.height } ?: 0
            val most = maxOf(NOTES_ROOM.roundToPx(), row)
            subcompose("notes", notes).map { it.measure(loose.copy(minHeight = row, maxHeight = most)) }
        }
        val grid = subcompose("pads") { pads(most, leaves) }.map { it.measure(androidx.compose.ui.unit.Constraints.fixed(w, room - lineH)) }
        layout(w, c.maxHeight) {
            var y = 0
            for (l in listOf(bars, pages, grid, tops, mores, bottoms)) {
                val h = l.maxOfOrNull { it.height } ?: 0
                if (h == 0 && l !== grid) continue
                if (l === bottoms && said) {
                    lines.forEach { it.place(0, y) }
                    y += lineH
                }
                l.forEach { it.place(0, y) }
                // Never past the gap on the pads' side (the pads are under the pages, over [top]): no pad under it.
                if (l === covered) over.forEach {
                    val middle = y + (h - it.height) / 2
                    it.place(0, if (l === pages) middle.coerceAtMost(y + h + gap - it.height).coerceAtLeast(0) else middle.coerceAtLeast(y - gap), zIndex = 1f)
                }
                y += h + gap
            }
        }
    }
}

/** Under (upright) or beside (lying down) the pads: the effects or the challenge ([roomed]: it scrolls in the room it gets). */
@Composable
private fun PadLiveTop(ui: PadLiveUi, actions: PadLiveActions, more: Boolean, held: HeldFx, roomed: Boolean = false) {
    if (ui.challenge != ChallengeUi.Off) {
        Box(if (roomed) Modifier.verticalScroll(rememberScrollState()) else Modifier) {
            ChallengePanel(ui.challenge, ui.pads, actions.challengeActions, best = ui.challengeStars, screenBpm = ui.tempoBpm, nudgeTempo = actions.nudgeTempo)
        }
    } else SceneEffects(ui, actions, more, held)
}

/** Lot F45, LP-14: the tempo in the thumb's reach, right under the pads of a tall phone. */
@Composable
private fun PadLiveReachTempo(ui: PadLiveUi, actions: PadLiveActions) {
    Row(
        Modifier.fillMaxWidth().height(NOTES_ROOM - 8.dp).testTag("padlive_tempo_reach"),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        com.pocketstudio.app.ui.RepeatingIconButton({ actions.nudgeTempo(-1) }, modifier = Modifier.size(48.dp).testTag("padlive_tempo_reach_less")) {
            Icon(Icons.Filled.Remove, contentDescription = tr("Moins vite"))
        }
        Text("${Math.round(ui.tempoBpm)} " + tr("BPM"), style = MonoStyle.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold), color = Neon.Amber, maxLines = 1)
        com.pocketstudio.app.ui.RepeatingIconButton({ actions.nudgeTempo(1) }, modifier = Modifier.size(48.dp).testTag("padlive_tempo_reach_more")) {
            Icon(Icons.Filled.Add, contentDescription = tr("Plus vite"))
        }
    }
}

/** T17-55: two red buttons, two keepsakes: said before a touch, and never moving while a take runs. */
private fun saysTwoTakes(ui: PadLiveUi, more: Boolean) = !more && ui.challenge == ChallengeUi.Off

private fun twoTakesWords() = tr("● REC : ta perf, dans Morceau · En dessous : ta boucle, sur un pad ou dans une brique")

private const val TWO_TAKES_LINES = 2

@Composable
private fun twoTakesStyle(compact: Boolean = false) = MaterialTheme.typography.bodySmall.let {
    if (!compact) it.copy(fontSize = 11.sp)
    else (1f / (LocalDensity.current.fontScale / BIG_TEXT).coerceAtLeast(1f)).let { one -> it.copy(fontSize = 10.sp * one, lineHeight = 11.5.sp * one, letterSpacing = 0.sp) }
}

@Composable
private fun TwoTakesLine(lines: Int = TWO_TAKES_LINES, compact: Boolean = false) {
    com.pocketstudio.ui.FitText(
        twoTakesWords(), Modifier.fillMaxWidth().testTag("padlive_two_takes"), twoTakesStyle(compact),
        color = Neon.TextSecondary, maxLines = lines, textAlign = androidx.compose.ui.text.style.TextAlign.Center,
    )
}

/** The height of [TwoTakesLine] in a width (px), at its full size (it never takes more), without composing it. */
@Composable
private fun rememberTwoTakesHeight(): (Int, Boolean) -> Int {
    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
    val style = twoTakesStyle()
    val small = twoTakesStyle(compact = true)
    val words = twoTakesWords()
    return { width, compact ->
        measurer.measure(words, if (compact) small else style, maxLines = TWO_TAKES_LINES, constraints = androidx.compose.ui.unit.Constraints(maxWidth = width)).size.height
    }
}

/** Lying down, the row of the controls' column (281 dp on a 780 dp wide phone). */
private val NARROW_ROW = 320.dp

/** « Tout couper », what I play, « ? » and « Plus » / « Moins »: always in sight, by the thumb. */
@Composable
private fun PadLiveBottomRow(ui: PadLiveUi, actions: PadLiveActions, more: Boolean, helpInBar: Boolean = false, toggleMore: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
        // LP-PETITS: a small phone or a big font (German at 130 % on 360 dp): « Plus » goes under its dots, as « Tout couper »
        // under its square, and leaves its width to « Enregistrer ce que je joue », which is read whole.
        val tight = maxWidth < 360.dp * androidx.compose.ui.platform.LocalDensity.current.fontScale.coerceAtLeast(1f)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(if (tight) 6.dp else 8.dp)) {
            // Plan of the audits, step 4, n° 7 (G8, 4A): « Tout couper » always in sight, by the thumb (it was behind « Plus »).
            StopAllButton(actions.stopAll)
            PlayedButton(ui.played, actions.played, Modifier.weight(1f), tight, narrow = this@BoxWithConstraints.maxWidth < NARROW_ROW)
            // « Plus » open, « Moins » takes the room (« Aufnehmen, was ich spiele » must not be cut): the « ? » waits.
            if (!more && !helpInBar) com.pocketstudio.ui.HelpDot(com.pocketstudio.app.help.ScreenHelp.PADLIVE_PLAYED, Modifier.align(Alignment.CenterVertically), about = listOf("padlive_played"))
            val button = Modifier.heightIn(min = 52.dp).clip(RoundedCornerShape(16.dp)).background(if (more) Neon.SurfaceHigh else Neon.Surface)
                .clickable(role = Role.Button, onClick = toggleMore).padding(horizontal = if (tight) 6.dp else 16.dp).testTag("padlive_more")
            // Audit lot 6, U18: open, it folds (« Moins », « Tutup », « 閉じる »), no more the ⋯ of a menu still to open.
            val icon: @Composable () -> Unit = {
                Icon(
                    if (more) Icons.Filled.ExpandLess else Icons.Filled.MoreHoriz, contentDescription = null, tint = Neon.TextPrimary,
                    modifier = Modifier.testTag(if (more) "padlive_more_fold" else "padlive_more_dots"),
                )
            }
            val word = if (more) tr("Moins") else tr("Plus")
            if (tight) {
                Column(button.widthIn(min = 44.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    icon()
                    Text(word, style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 0.sp), color = Neon.TextPrimary, maxLines = 1, softWrap = false)
                }
            } else {
                Row(button, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    icon()
                    Text(word, style = MaterialTheme.typography.titleMedium, color = Neon.TextPrimary)
                }
            }
        }
    }
}

/**
 * ← Pad Live · ▶/■ · « − 124 + » · ●. Tour 11, mo11: on a small phone (or a big font) the controls left the title a few
 * dp (« P… » at 320 dp, « Pad… » at 360 dp in 130 %): there, the title shares its line with ← and ● only, and ▶ and the
 * tempo go on a second line under it.
 */
@Composable
private fun PadLiveBar(ui: PadLiveUi, actions: PadLiveActions, record: @Composable () -> Unit, onPlay: () -> Unit, playedHelp: Boolean = false, oneLine: Boolean = false) {
    BoxWithConstraints(Modifier.fillMaxWidth().padding(top = 6.dp)) {
        val density = LocalDensity.current
        val fits = maxWidth / BAR_ONE_LINE
        // V2-084: upright, in a bigger text (up to 130 %), the bar stays on one line, its words as big as that allows: a
        // second line took 50 dp from the pads. « ? » and « BPM », the small words, keep their full size ([small]), and « ? »
        // goes under the title, which keeps its width beside ● REC. Larger still, two lines, the words at their size.
        if (oneLine && fits >= 1f && density.fontScale > fits && density.fontScale <= BIG_TEXT + 0.01f) {
            CompositionLocalProvider(LocalDensity provides Density(density.density, fits)) { PadLiveBarRows(ui, actions, record, onPlay, playedHelp, stacked = false, small = density) }
        } else {
            PadLiveBarRows(ui, actions, record, onPlay, playedHelp, stacked = fits < density.fontScale.coerceAtLeast(1f))
        }
    }
}

/** 330 dp: a 360 dp phone (336 dp inside its margins) keeps one line at its font's normal size. */
private val BAR_ONE_LINE = 330.dp

@Composable
private fun PadLiveBarRows(ui: PadLiveUi, actions: PadLiveActions, record: @Composable () -> Unit, onPlay: () -> Unit, playedHelp: Boolean, stacked: Boolean, small: Density? = null) {
    if (stacked) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                PadLiveBack(actions)
                PadLiveTitle(Modifier.weight(1f))
                PadLiveBarHelp(playedHelp)
                Box(Modifier.testTag("padlive_rec")) { record() }
            }
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PadLivePlay(ui, onPlay)
                PadLiveTempo(ui, actions)
            }
        }
    } else {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            PadLiveBack(actions)
            if (small == null) {
                PadLiveTitle(Modifier.weight(1f))
                PadLiveBarHelp(playedHelp)
            } else Column(Modifier.weight(1f)) {
                PadLiveTitle(Modifier.fillMaxWidth(), lines = 1)
                CompositionLocalProvider(LocalDensity provides small) { PadLiveBarHelp(playedHelp) }
            }
            PadLivePlay(ui, onPlay)
            Spacer(Modifier.width(6.dp))
            PadLiveTempo(ui, actions, small ?: LocalDensity.current)
            Spacer(Modifier.width(4.dp))
            Box(Modifier.testTag("padlive_rec")) { record() }
        }
    }
}

@Composable
private fun PadLiveBack(actions: PadLiveActions) {
    IconButton(onClick = actions.back, modifier = Modifier.size(44.dp).testTag("padlive_back")) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("Retour"), tint = Neon.Amber)
    }
}

/** Lot D2: smaller before it is cut (« Pad… » on a 360 dp phone), in every language; lot L22: on two lines, words whole, before it shrinks. */
@Composable
private fun PadLiveTitle(modifier: Modifier, lines: Int = 2) {
    com.pocketstudio.ui.FitText(tr("Pad Live"), modifier.testTag("padlive_title"), MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = lines)
}

/** Lot L22, LOT-AIDE-2: the bar's « ? » (the tempo, REC), with the texts of their own help. */
@Composable
private fun PadLiveBarHelp(played: Boolean) {
    val tempo = com.pocketstudio.app.help.ScreenHelp.TEMPO_SET
    val take = com.pocketstudio.app.help.Glossary.LIVE_TAKE
    val mine = com.pocketstudio.app.help.ScreenHelp.PADLIVE_PLAYED
    com.pocketstudio.ui.HelpDot(
        com.pocketstudio.ui.Help(
            tr("Pad Live"),
            // Lot F44, LP-48: what ▶ starts, first.
            tr("▶ : lance la musique du projet et, s'il n'y a pas de pads allumés, la première ligne qui a une boucle. ■ arrête tout.") + "\n\n" +
                tempo.term + " : " + tempo.text + "\n\n" + take.term + " : " + take.text +
                if (played) "\n\n" + mine.term + " : " + mine.text else "",
        ),
        about = listOf("padlive_play", "padlive_tempo", "padlive_tempo_less", "padlive_tempo_more", "padlive_tempo_reach_less", "padlive_tempo_reach_more", "padlive_rec", "live_record") + if (played) listOf("padlive_played") else emptyList(),
    )
}

@Composable
private fun PadLivePlay(ui: PadLiveUi, onPlay: () -> Unit) {
    val sounding = ui.soundsNow
    Box(
        Modifier.size(48.dp).clip(CircleShape).background(if (sounding) Neon.Acid else Neon.SurfaceHigh)
            .clickable(role = Role.Button, onClick = onPlay).testTag("padlive_play")
            .semantics { contentDescription = if (sounding) tr("Arrêter") else tr("Jouer") },
        contentAlignment = Alignment.Center,
    ) {
        Icon(if (sounding) Icons.Filled.Stop else Icons.Filled.PlayArrow, contentDescription = null, tint = if (sounding) Color.Black else Neon.TextPrimary)
    }
}

@Composable
private fun PadLiveTempo(ui: PadLiveUi, actions: PadLiveActions, small: Density = LocalDensity.current) {
    Row(Modifier.clip(RoundedCornerShape(14.dp)).background(Neon.Surface), verticalAlignment = Alignment.CenterVertically) {
        com.pocketstudio.app.ui.RepeatingIconButton({ actions.nudgeTempo(-1) }, modifier = Modifier.size(44.dp).testTag("padlive_tempo_less")) {
            Icon(Icons.Filled.Remove, contentDescription = tr("Moins vite"))
        }
        Column(
            Modifier.clickable(role = Role.Button, onClick = actions.openTempo).testTag("padlive_tempo"),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("${Math.round(ui.tempoBpm)}", style = MonoStyle.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold), color = Neon.Amber)
            CompositionLocalProvider(LocalDensity provides small) { Text(tr("BPM"), style = MaterialTheme.typography.labelSmall, color = Neon.TextSecondary) }
        }
        com.pocketstudio.app.ui.RepeatingIconButton({ actions.nudgeTempo(1) }, modifier = Modifier.size(44.dp).testTag("padlive_tempo_more")) {
            Icon(Icons.Filled.Add, contentDescription = tr("Plus vite"))
        }
    }
}

/**
 * One pad of Pad Live: its colour, its name at the bottom, how it plays in the corner (a touch
 * there: its settings), the one light of every pad. A sound pad acts on the finger's down (a hit
 * at once; « tenir » until the finger leaves); an empty one opens the sound browser.
 */
@Composable
private fun PadLivePad(
    pad: Int,
    clip: LiveClip?,
    padColor: Color?,
    state: Int,
    clock: PadClock,
    veil: Boolean,
    modifier: Modifier,
    touch: (Int, Boolean) -> Unit,
    empty: () -> Unit,
    settings: () -> Unit,
    level: (() -> Float)? = null,
    /** F15-B, LP-41: the next pad to tap in a challenge (a lit ring, said). */
    cue: Boolean = false,
    /** C18-live-126: the music plays: a hit waits for its beat, a second finger adds none. */
    playing: Boolean = false,
) {
    val haptics = LocalHapticFeedback.current
    val rtl = androidx.compose.ui.platform.LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl
    val light = rememberPadLight()
    val color = if (clip != null) padColor ?: livePadColor(clip, pad % PadLive.PAGE_SIZE) else Neon.Surface
    val shape = RoundedCornerShape(14.dp)
    val touchNow by rememberUpdatedState(touch)
    val emptyNow by rememberUpdatedState(empty)
    val settingsNow by rememberUpdatedState(settings)
    val has by rememberUpdatedState(clip != null)
    // While the music plays a hit waits for its beat and a second touch takes it back (ClipLauncher.toggle): one finger then.
    val shotNow by rememberUpdatedState(!playing && clip != null && PadLive.modeOf(clip) == PadMode.SHOT)
    val loops = clip != null && !clip.oneShot
    val beats = clip?.beats ?: 4
    val name = clip?.let { DefaultNames.shownSample(it.name) }
    Box(
        modifier
            .clip(shape)
            .background(
                if (clip == null) Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.03f), Color.Black.copy(alpha = 0.18f)))
                else Brush.verticalGradient(listOf(lerp(Neon.SurfaceHigh, color, 0.5f), lerp(Neon.Surface, color, 0.22f))),
            )
            .border(
                if (cue) 3.dp else 1.dp,
                if (cue) Neon.Amber else if (clip == null) Color.White.copy(alpha = 0.07f) else Color.White.copy(alpha = 0.10f), shape,
            )
            .padLight(
                light, color, playing = clip != null && state == 2, waiting = clip != null && state == 1,
                progress = if (loops) ({ clock.position(pad, beats) }) else null,
                veil = veil && state == 2, corner = 14.dp, touchable = clip != null, level = level,
            )
            .pointerInput(pad, rtl) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    if (!has) {
                        if (waitForUpOrCancellation() != null) emptyNow()
                        return@awaitEachGesture
                    }
                    // The settings button (top start: left, or right in RTL) is read here, from the pad's own touch: a small
                    // clickable there got the 48 dp touch room of its own and reached the pad's middle.
                    // LP-51 (F45-B): only that small button; the rest of the top plays the pad, word included.
                    val corner = padCorner(size.width.toDp(), size.height.toDp())
                    // Fresh review: the button is drawn at the start, top right in Arabic; the touch reads the same side.
                    val inCorner = if (rtl) down.position.x >= size.width - corner.first.toPx() else down.position.x <= corner.first.toPx()
                    if (inCorner && down.position.y <= corner.second.toPx()) {
                        if (waitForUpOrCancellation() != null) settingsNow()
                        return@awaitEachGesture
                    }
                    // The pad pressed, kept: a page switch restarts this with another index, and
                    // a « tenir » pad must still let go of this one (fix 2, n° 2).
                    val localPad = pad
                    haptics.hit()
                    touchNow(localPad, true)
                    // C18-live-126: a second finger on a hit pad is a hit too (not on its settings button).
                    val plays = { at: androidx.compose.ui.geometry.Offset ->
                        at.y > corner.second.toPx() || if (rtl) at.x < size.width - corner.first.toPx() else at.x > corner.first.toPx()
                    }
                    try {
                        fingersUp(shotNow, plays) { haptics.hit(); touchNow(localPad, true) }
                    } finally {
                        touchNow(localPad, false)
                    }
                }
            }
            .semantics {
                // Lot B3: the same words on Pad Live and in « Fête » (sound, mode, state, place).
                contentDescription = padDescription(pad, clip, state) + if (cue) ", " + tr("à taper maintenant") else ""
                role = Role.Button
                onClick {
                    if (clip == null) emptyNow() else { touchNow(pad, true); touchNow(pad, false) }
                    true
                }
                if (clip != null) onLongClick(tr("Réglages du pad")) { settings(); true }
            }
            .testTag("padlive_pad_$pad"),
    ) {
        if (clip == null) {
            Text("+", Modifier.align(Alignment.Center), color = Neon.TextSecondary.copy(alpha = 0.55f), fontSize = 26.sp, fontWeight = FontWeight.Light)
            return@Box
        }
        // Its settings: a small button of its own, top left, that shows (read by the pad's own touch above).
        // LP-51 (F45-B): the whole top right corner opened them, a touch on the top of a pad played nothing.
        // Audit ultra round 1, n° 7: never down to the middle of a low pad ([padCorner]).
        BoxWithConstraints(Modifier.matchParentSize()) {
        val corner = padCornerSeen(maxWidth, maxHeight)
        Box(
            Modifier.align(Alignment.TopStart).size(width = corner.first, height = corner.second)
                // Round 3, n° 7: a spoken name, not only an action label (TalkBack read « bouton », 16 times a page).
                .semantics {
                    contentDescription = tr("Réglages du pad") + ", " + tr("pad %s", padName(pad))
                    role = Role.Button
                    onClick(tr("Réglages du pad")) { settings(); true }
                }
                .testTag("padlive_mode_$pad"),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Filled.Tune, contentDescription = null, tint = Neon.TextPrimary,
                modifier = Modifier.size(cornerIcon(corner))
                    .clip(RoundedCornerShape(5.dp)).background(com.pocketstudio.ui.PadWordScrim).padding(2.dp),
            )
        }
        }
        // The corner's word and the name: the word stands in the height the name leaves it.
        BoxWithConstraints(Modifier.matchParentSize()) {
            val corner = padCornerSeen(maxWidth, maxHeight)
            val fontScale = androidx.compose.ui.platform.LocalDensity.current.fontScale
            val big = fontScale >= BIG_TEXT
            val style = MaterialTheme.typography.titleSmall
            // The corner's word grows with the phone's text (Arabic, Chinese at 130 %: 3 dp over the name); a low pad has no
            // room for that, nor a name that would lose its end for it (« Bucle de … » twice at 130 %).
            val grown = WORD_ROOM * fontScale.coerceIn(1f, 1.5f)
            val word = if (maxHeight < PADS_KEPT_ROW || !nameFits(name.orEmpty(), style, maxWidth, maxHeight - grown)) WORD_ROOM else grown
            val nameRoom = (maxHeight - word).coerceAtLeast(NAME_LEAST)
            // V2-126: at any text size with a hyphen (« Acid-303-Loop » on the pads « Plus » makes lower).
            val nameStyle = if (big || '-' in name.orEmpty()) hyphenStyle(name.orEmpty(), style, maxWidth, nameRoom) else style
            // C18-langues-03, C18-live-106: « boucle » was « bou… » on a small phone, its margins taking a third of its room.
            // There it starts right after the settings icon, its letters closer, and only the longest get under 8 sp (« vasthouden · 4 »).
            val narrow = maxWidth < NARROW_PAD
            val wordStart = if (narrow) (corner.first + cornerIcon(corner)) / 2 else corner.first + 6.dp
            val labels = MaterialTheme.typography.labelSmall
            // PADC-02: in a large text, a pad lower than both had room only for the « … » of its word, over its name (the pad says its mode aloud).
            val worded = !big || maxHeight >= WORD_ROOM + NAME_LEAST
            androidx.compose.ui.layout.Layout(
                content = {
                    // Audit stage 1: one line that gets smaller (« przytrzymaj », « uderzenie · 1 » lost their end, word by word).
                    // Relecture tour 1 (intégration): drawn over the pad's width, not the touch corner's alone (« coup · 1 » was « coup… »);
                    // the corner (its touch, read above) stays where it was, under the word's end.
                    if (worded) com.pocketstudio.ui.FitText(
                        modeWord(PadLive.modeOf(clip)) + if (clip.group > 0) " · ${clip.group}" else "",
                        // On a dark veil: readable (WCAG AA) over the pad's light top too (audit stages 1 and 5: 2.2 to 3.4:1 before).
                        Modifier.widthIn(max = (maxWidth - wordStart).coerceAtLeast(24.dp))
                            .padding(top = 4.dp, end = if (narrow) 2.dp else 6.dp).clip(RoundedCornerShape(6.dp)).background(com.pocketstudio.ui.PadWordScrim)
                            .padding(start = if (narrow) 1.dp else 4.dp, end = if (narrow) 2.dp else 4.dp).testTag("padlive_word_$pad"),
                        if (narrow) labels.copy(letterSpacing = 0.sp) else labels, color = Neon.TextPrimary, min = if (big) 8.sp else 5.5.sp, textAlign = androidx.compose.ui.text.style.TextAlign.End,
                    )
                    // Lot D2: a word is never split over two lines (« Monté/e »): smaller first.
                    com.pocketstudio.ui.FitText(
                        name.orEmpty(),
                        // (Audit stage 1: room for its second line on a short pad; 24 dp keeps it clear of the corner word in tall scripts, Arabic at 360 dp.)
                        Modifier.heightIn(max = nameRoom)
                            .padding(horizontal = 6.dp).padding(bottom = 4.dp).testTag("padlive_name_$pad"),
                        // Tour 11, mo13: a third line and a little less margin before the name is cut on a small phone (« Boucle Acid… »).
                        nameStyle ?: style, color = Neon.TextPrimary, fontWeight = FontWeight.Bold, maxLines = if (nameStyle == null) 1 else 3,
                        // A size found is the one drawn: searched again by halves, « Kick-Loop » lost its end at 200 %.
                        min = if (nameStyle == null || nameStyle === style) 8.sp else nameStyle.fontSize * (fontScale / 1.3f).coerceAtLeast(1f),
                    )
                },
                modifier = Modifier.matchParentSize(),
            ) { measurables, constraints ->
                val free = constraints.copy(minWidth = 0, minHeight = 0)
                val said = measurables.last().measure(free)
                // PADC-02: in a large text the word gets smaller rather than touch the name (a tall script crossed it by up to 16 dp).
                val mode = if (!worded) null
                else measurables.first().measure(if (big) free.copy(maxHeight = (free.maxHeight - said.height).coerceAtLeast(0)) else free)
                layout(constraints.maxWidth, constraints.maxHeight) {
                    mode?.placeRelative(constraints.maxWidth - mode.width, 0)
                    said.placeRelative(0, constraints.maxHeight - said.height)
                }
            }
        }
    }
}

/** From this text size on, a pad's word and name share its height to the pixel (PADC-02, PADC-03); under it, nothing changes. */
private const val BIG_TEXT = 1.3f

/** The height a pad keeps for its corner's word, and the least its name takes. */
private val WORD_ROOM = 24.dp
private val NAME_LEAST = 16.dp

/** A pad's [name] is whole in [w] × [h] at the smallest size its text may take. */
@Composable
private fun nameFits(name: String, style: androidx.compose.ui.text.TextStyle, w: Dp, h: Dp): Boolean {
    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
    val density = androidx.compose.ui.platform.LocalDensity.current
    return remember(measurer, density, name, style, w, h) { density.nameWhole(measurer, name, style, density.leastNameSize(), w, h) }
}

/**
 * PADC-03: [style] at the largest size that shows [name] whole in [w] × [h] (where none does, [style] itself, or null with a
 * hyphen: on one line then, it ends with « … » rather than in the middle of a word, « Acid-303-Lo / op »). [com.pocketstudio.ui.FitText] searches by halves, right when every smaller size fits too; a hyphen
 * (or a room for one line only, « Loop bass ») breaks that: « Acid-303-Loop » is whole at 10.5 sp (« Acid-303- / Loop »), no more at 9 (« Acid-303-L / oop »), and it was cut.
 */
@Composable
private fun hyphenStyle(name: String, style: androidx.compose.ui.text.TextStyle, w: Dp, h: Dp): androidx.compose.ui.text.TextStyle? {
    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
    val density = androidx.compose.ui.platform.LocalDensity.current
    return remember(measurer, density, name, style, w, h) {
        // On a really low pad, a little under the usual floor rather than without its end (two thirds of it: the Arabic
        // « Boucle Acid 303 » is whole at 3.5 sp, not at 3.75, at 200 % on a phone lying down, 692 dp wide).
        generateSequence(style.fontSize.value) { it - 0.25f }.takeWhile { it >= density.leastNameSize() * 0.67f }
            .firstOrNull { density.nameWhole(measurer, name, style, it, w, h) }
            ?.let { style.copy(fontSize = it.sp, lineHeight = style.lineHeight * (it / style.fontSize.value)) } ?: style.takeIf { '-' !in name }
    }
}

/** The smallest size, in sp, a pad's name may take: 8 sp, that floor held past 130 % (as [com.pocketstudio.ui.FitText]). */
private fun androidx.compose.ui.unit.Density.leastNameSize(): Float = 8f / (fontScale / 1.3f).coerceAtLeast(1f)

/** A pad's [name] at [size] sp is whole in [w] × [h], its margins (6 dp at the sides, 4 under it) rounded as the screen does, in 3 lines as [com.pocketstudio.ui.FitText] lays it out. */
private fun androidx.compose.ui.unit.Density.nameWhole(
    measurer: androidx.compose.ui.text.TextMeasurer, name: String, style: androidx.compose.ui.text.TextStyle, size: Float, w: Dp, h: Dp,
): Boolean {
    val sized = style.copy(
        fontSize = size.sp, fontWeight = FontWeight.Bold,
        lineHeight = androidx.compose.ui.unit.TextUnit(style.lineHeight.value / style.fontSize.value, androidx.compose.ui.unit.TextUnitType.Em),
    )
    val room = androidx.compose.ui.unit.Constraints(
        maxWidth = (w.roundToPx() - 6.dp.roundToPx() * 2).coerceAtLeast(0), maxHeight = (h.roundToPx() - 4.dp.roundToPx()).coerceAtLeast(0),
    )
    return com.pocketstudio.ui.WholeWordsAutoSize.fits(
        measurer.measure(name, sized, androidx.compose.ui.text.style.TextOverflow.Ellipsis, maxLines = 3, constraints = room), name,
    )
}

/**
 * The small top left button of a pad [w] × [h] whose touch opens its settings: never down to its middle
 * (audit ultra round 1, n° 7), never the whole top (LP-51: the top of a pad plays it).
 */
internal fun padCorner(w: androidx.compose.ui.unit.Dp, h: androidx.compose.ui.unit.Dp): Pair<androidx.compose.ui.unit.Dp, androidx.compose.ui.unit.Dp> =
    // Paquet 10 red: the touch stops before the middle (40 % of a side), a small pad touched in its middle plays.
    padCornerSeen(w, h).let { (cw, ch) -> minOf(cw, w * 0.4f) to minOf(ch, h * 0.4f) }

/** The settings button as drawn: at least 24 dp seen (a small pad, the challenge open: 24 × 22 dp before, ScreenScanTest TARGET), never over half the pad. */
internal fun padCornerSeen(w: androidx.compose.ui.unit.Dp, h: androidx.compose.ui.unit.Dp): Pair<androidx.compose.ui.unit.Dp, androidx.compose.ui.unit.Dp> =
    corner(w) to corner(h)

private fun corner(side: androidx.compose.ui.unit.Dp): androidx.compose.ui.unit.Dp =
    minOf(28.dp, side * 0.3f).coerceAtLeast(minOf(24.dp, side * 0.5f))

/** The size of the icon in the settings button drawn in [corner]. */
private fun cornerIcon(corner: Pair<Dp, Dp>): Dp = minOf(18.dp, corner.first - 6.dp, corner.second - 6.dp).coerceAtLeast(8.dp)

/** A pad narrower than this (a 360 dp phone: 69 dp) gives its corner word all the room beside the settings icon. */
private val NARROW_PAD = 110.dp

/** A pad's mode in one small word (the mockup's « boucle », « coup », « tenir »). */
internal fun modeWord(mode: PadMode): String = when (mode) {
    PadMode.SHOT -> tr("coup")
    PadMode.LOOP -> tr("boucle")
    PadMode.HOLD -> tr("tenir")
}

/**
 * « Effets de scène · Appuie et maintiens »: Filtre (the finger's place on it: grave to aigu; slid
 * up, the panel's grid: cutoff and resonance), Écho, Roulement (slid up: its division); with
 * « Plus », Montée (over the project's riser length), Chute and Bégaie too. Let go: everything comes back.
 */
@Composable
private fun SceneEffects(ui: PadLiveUi, actions: PadLiveActions, more: Boolean, held: HeldFx) {
    val heldMove: (HeldKind, androidx.compose.ui.geometry.Offset?, Float) -> Unit = { kind, at, across ->
        when (val c = held.move(kind, at, across)) {
            is HeldFx.Change.Filter -> {
                actions.filter(c.cutoff)
                actions.resonance(c.resonance)
            }
            is HeldFx.Change.FilterOff -> {
                actions.filter(null)
                if (c.resonance) actions.resonance(null)
            }
            is HeldFx.Change.Roll -> actions.roll(c.division)
            HeldFx.Change.RollOff -> actions.roll(null)
            null -> Unit
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(tr("EFFETS LIVE"), style = MaterialTheme.typography.labelMedium, color = Neon.TextSecondary)
            com.pocketstudio.ui.HelpDot(
                com.pocketstudio.app.help.ScreenHelp.PADLIVE_EFFECTS,
                about = listOf("padlive_fx_filter", "padlive_fx_echo", "padlive_fx_roll", "padlive_fx_riser", "padlive_fx_brake", "padlive_fx_stutter"),
            )
            Spacer(Modifier.weight(1f))
            Text(tr("Appuie et maintiens"), style = MaterialTheme.typography.labelMedium, color = Neon.TextPrimary)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // F15-B, LP-32: held, the filter's button shows where it stands (its percent and a bar), not only its colour.
            val filtering = held.filtering
            HeldEffect(
                tr("Filtre"), if (filtering) "${kotlin.math.round(held.cutoff * 100).toInt()} %" else tr("grave ↔ aigu"), "filter", Modifier.weight(1f),
                progress = held.cutoff.takeIf { filtering }, track = { at, x -> heldMove(HeldKind.FILTER, at, x) },
            ) {}
            HeldEffect(tr("Écho"), tr("en sortie"), "echo", Modifier.weight(1f), hold = actions.echo)
            HeldEffect(tr("Roulement"), HeldFx.divisionWords(held.division), "roll", Modifier.weight(1f), track = { at, x -> heldMove(HeldKind.ROLL, at, x) }) {}
        }
        if (more) {
            // Audit ultra round 1, n° 8: the Montée goes on for its bars once the finger is up: its button
            // stays lit, the bar under its words emptying as the bars go by (nothing showed it before).
            val riserLeft = held.riser.left
            val riserMs = (ui.riserBars * ui.beatsPerBar * 60_000.0 / ui.tempoBpm.coerceAtLeast(1.0)).toLong().coerceAtLeast(1L)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HeldEffect(
                    tr("Montée"), riserWords(ui.riserBars), "riser", Modifier.weight(1f),
                    lit = riserLeft > 0f, progress = riserLeft.takeIf { it > 0f }, onRelease = true,
                    hold = { if (it) { actions.riser(); held.riser.start(riserMs) } },
                )
                HeldEffect(tr("Chute"), tr("freinage"), "brake", Modifier.weight(1f), hold = actions.brake)
                HeldEffect(tr("Bégaie"), HeldFx.divisionWords(ui.chop), "stutter", Modifier.weight(1f), hold = actions.stutter)
            }
        }
    }
}

/** G14: a held effect's first moments, where a glide up or down is the column's scroll, not the effect. */
private const val GLIDE_MS = 120L

/** The riser's length in words that fit its button on a phone (« 4 mesures »; the B1 « souffle qui monte » was cut). */
internal fun riserWords(bars: Int): String = com.pocketstudio.model.i18n.trCount(bars, "1 mesure", "%d mesures")

/**
 * A held effect's button: on while the finger stays ([hold]), or from one screen reader's double tap to the next; [track]: also where the finger is
 * (window coordinates, null: let go) and its place across the button (0..1).
 */
@Composable
internal fun HeldEffect(
    title: String,
    line: String,
    tag: String,
    modifier: Modifier,
    track: ((androidx.compose.ui.geometry.Offset?, Float) -> Unit)? = null,
    /** Audit ultra round 1, n° 8: lit as if held (the Montée going on after the finger left), with what is [progress] left (1..0). */
    lit: Boolean = false,
    progress: Float? = null,
    /** Montée (G14): starts when a touch ends without gliding, never on a glide. */
    onRelease: Boolean = false,
    /** The room left and right of the words. */
    side: Dp = 10.dp,
    hold: (Boolean) -> Unit,
) {
    var held by remember { mutableStateOf(false) }
    // C18-live-57: a screen reader cannot hold: its double tap turns the effect on, the next one turns it off.
    var spoken by remember { mutableStateOf(false) }
    val on = held || spoken || lit
    val holdNow by rememberUpdatedState(hold)
    val trackNow by rememberUpdatedState(track)
    var coords by remember { mutableStateOf<androidx.compose.ui.layout.LayoutCoordinates?>(null) }
    // Its button gone (« Moins », the big pads), nothing could turn it off any more: it stops with it.
    androidx.compose.runtime.DisposableEffect(Unit) {
        onDispose {
            if (spoken) {
                trackNow?.invoke(null, 0.5f)
                holdNow(false)
            }
        }
    }
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier.heightIn(min = 60.dp).clip(shape).background(if (on) Neon.Amber.copy(alpha = 0.22f) else Neon.Surface)
            .border(if (on) 2.dp else 1.dp, if (on) Neon.Amber else Color.White.copy(alpha = 0.06f), shape)
            .onGloballyPositioned { coords = it }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    held = true
                    // The finger takes over from the screen reader, and lets go for both.
                    spoken = false
                    val w = size.width.toFloat().coerceAtLeast(1f)
                    fun at(p: androidx.compose.ui.geometry.Offset) = coords?.takeIf { it.isAttached }?.localToWindow(p) ?: p
                    trackNow?.invoke(at(down.position), (down.position.x / w).coerceIn(0f, 1f))
                    // Plan of the audits, step 4, n° 7 (G14, T5-Ed-40, tel-11: a glide lit « Montée »): an effect that is
                    // not slid (all but Filtre and Roulement) lets a glide scroll the column. [onRelease] (Montée): it
                    // starts when the finger leaves without gliding; a held one starts at once and lets go if the finger
                    // glides up or down in its first moments ([GLIDE_MS]), the move left to the column.
                    val glides = trackNow == null
                    if (!onRelease) holdNow(true)
                    var on = !onRelease
                    var glided = false
                    try {
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) {
                                if (onRelease && !glided) {
                                    holdNow(true)
                                    on = true
                                }
                                break
                            }
                            if (glides && !glided) {
                                val d = change.position - down.position
                                val early = onRelease || change.uptimeMillis - down.uptimeMillis <= GLIDE_MS
                                if (early && (change.isConsumed || (abs(d.y) > viewConfiguration.touchSlop && abs(d.y) > abs(d.x)))) {
                                    glided = true
                                    held = false
                                    if (on) holdNow(false)
                                    on = false
                                }
                                if (!early) change.consume()
                                continue
                            }
                            if (glided) continue
                            trackNow?.invoke(at(change.position), (change.position.x / w).coerceIn(0f, 1f))
                            change.consume()
                        }
                    } finally {
                        // Also when the button goes under the finger (« Moins », turning, « Fête »):
                        // the effect never stays on (fix 2, n° 2).
                        held = false
                        trackNow?.invoke(null, 0.5f)
                        if (on) holdNow(false)
                    }
                }
            }
            .semantics {
                contentDescription = "$title · $line"
                role = Role.Button
                if (on) stateDescription = tr("en cours")
                onClick {
                    when {
                        // « Montée » goes to its end on its own.
                        onRelease -> holdNow(true)
                        spoken -> {
                            spoken = false
                            trackNow?.invoke(null, 0.5f)
                            holdNow(false)
                        }
                        else -> {
                            spoken = true
                            // Told where a finger would be: on the filter's dark side, its middle being no filter at all.
                            val middle = coords?.takeIf { it.isAttached }?.let { it.localToWindow(androidx.compose.ui.geometry.Offset(it.size.width / 2f, it.size.height / 2f)) }
                            trackNow?.invoke(middle ?: androidx.compose.ui.geometry.Offset.Zero, 0.25f)
                            holdNow(true)
                        }
                    }
                    true
                }
            }
            .padding(horizontal = side, vertical = 8.dp)
            .testTag("padlive_fx_$tag"),
        verticalArrangement = Arrangement.Center,
    ) {
        // Three buttons across a small phone: the words get a little smaller before they are cut
        // (lot B2: « souffle qui monte » and « grave ↔ aigu » were, StillFitsTest-style check in PadLiveSceneTest).
        FitText(title, MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), Neon.TextPrimary, "padlive_fx_${tag}_title")
        FitText(line, MaterialTheme.typography.labelSmall, Neon.TextSecondary, "padlive_fx_${tag}_line")
        progress?.let { left ->
            // Drawn in the button's own bottom margin (4 + 3 of its 8 dp), taking no room: with a larger text the button
            // grew while held, and the pads moved under the playing finger.
            Box(
                Modifier.layout { measurable, c ->
                    val bar = measurable.measure(c.copy(minHeight = 0, maxHeight = androidx.compose.ui.unit.Constraints.Infinity))
                    layout(bar.width, 0) { bar.place(0, 0) }
                }.padding(top = 4.dp).fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp)).background(Neon.SurfaceHigh)
                    .testTag("padlive_fx_${tag}_progress"),
            ) { Box(Modifier.fillMaxWidth(left).height(3.dp).background(Neon.Amber)) }
        }
    }
}

/** One line that shrinks (down to 9 sp) before it is cut: the shared [com.pocketstudio.ui.FitText]. */
@Composable
private fun FitText(text: String, style: androidx.compose.ui.text.TextStyle, color: Color, tag: String) =
    com.pocketstudio.ui.FitText(text, Modifier.fillMaxWidth().testTag(tag), style, color = color)

/**
 * A row's ▶ (lot B2): its pads launched together on the next bar line; ■ when its loops all play
 * (a touch stops them). Nothing on a row without a sound.
 */
@Composable
private fun RowButton(ui: PadLiveUi, row: Int, modifier: Modifier, launch: (Int) -> Unit) {
    val first = PadLive.pad(ui.page, row * PadLive.ROW_SIZE)
    val launched = PadLive.rowPads(ui.pads, first)
    if (launched.isEmpty()) {
        Box(modifier)
        return
    }
    val loops = launched.filter { ui.pads.at(it)?.oneShot == false }
    val allOn = loops.isNotEmpty() && loops.all { ui.states.getOrElse(it) { 0 } != 0 }
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier.clip(shape).background(Neon.Surface).border(1.dp, Color.White.copy(alpha = 0.06f), shape)
            .clickable(role = Role.Button, onClickLabel = tr("Lancer la ligne")) { launch(row) }
            .semantics { contentDescription = if (allOn) tr("Arrêter la ligne %d", row + 1) else tr("Lancer la ligne %d à la mesure", row + 1) }
            .testTag("padlive_row_$row"),
        contentAlignment = Alignment.Center,
    ) {
        Icon(if (allOn) Icons.Filled.Stop else Icons.Filled.PlayArrow, contentDescription = null,
            tint = if (allOn) Neon.Acid else Neon.TextSecondary, modifier = Modifier.size(18.dp))
    }
}

/** A row's ▶'s width. */
private val ROW_BUTTON = 26.dp

/**
 * « Plus »: everything stopped, « Annuler », the whole Live page, the pads' effects box; lot B3:
 * « Fête » (the pads on the whole screen) and « Partager » (ma perf).
 */
@Composable
private fun MoreRow(ui: PadLiveUi, actions: PadLiveActions, party: () -> Unit, perfSaid: Boolean, undo: () -> Unit = actions.undo) {
    // Two rows of three (lot B3: six buttons on one row cut « Briques » in two on a 360 dp phone).
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            MoreButton(Icons.AutoMirrored.Filled.Undo, tr("Annuler (défaire)"), "padlive_undo", Modifier.weight(1f), undo, enabled = ui.canUndo)
            MoreButton(Icons.Filled.GridView, tr("Briques"), "padlive_live", Modifier.weight(1f), actions.openLive)
            MoreButton(Icons.Filled.Tune, tr("Effets"), "padlive_effects", Modifier.weight(1f), actions.effects)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            MoreButton(Icons.Filled.Celebration, tr("Gros pads"), "padlive_party_open", Modifier.weight(1f), party)
            // Audit lot 6, R10: a kept take's line has its own « Partager » (the same sheet): one only on the screen.
            if (perfSaid) Spacer(Modifier.weight(1f))
            else MoreButton(Icons.Filled.Share, tr("Partager"), "padlive_share", Modifier.weight(1f), actions.share)
            com.pocketstudio.ui.HelpDot(
                com.pocketstudio.app.help.ScreenHelp.PADLIVE_MORE, Modifier.align(Alignment.CenterVertically),
                about = listOf("padlive_stop_all", "padlive_live", "padlive_effects", "padlive_party_open", "padlive_share"),
            )
        }
    }
}

/**
 * « Tout couper » (G8, Benjamin's 4A): a black ■ on red with its word under it (black as on the green ▶: white on this red
 * reads at 2.8:1 only), beside « Enregistrer ce que je joue »:
 * the pads, the music and its bars stop (RhythmViewModel.cutEverything).
 */
@Composable
internal fun StopAllButton(stop: () -> Unit, tag: String = "padlive_stop_all") {
    val shape = RoundedCornerShape(16.dp)
    Column(
        Modifier.width(STOP_ALL_WIDTH).heightIn(min = 52.dp).clip(shape).background(Neon.Red)
            .clickable(role = Role.Button, onClick = stop).padding(horizontal = 4.dp, vertical = 4.dp)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(Icons.Filled.Stop, contentDescription = null, tint = Color.Black, modifier = Modifier.size(22.dp))
        com.pocketstudio.ui.FitText(
            tr("Tout couper"), Modifier.fillMaxWidth().testTag("${tag}_words"), MaterialTheme.typography.labelSmall,
            color = Color.Black, maxLines = 2, min = 8.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
    }
}

/** The room kept under the pads (portrait) for « Perf gardée » or a message, whether shown or not. */
private val NOTES_ROOM = 56.dp

/** « Tout couper »'s width: its word whole on two lines at most, « Enregistrer ce que je joue » keeps the rest. */
private val STOP_ALL_WIDTH = 64.dp

/**
 * Lot B3: a Live take just kept (● REC, then Fin): « Perf gardée · 0:42 », « Écouter », « Partager », ✕. A word [said]
 * has the band but for ✕ while it lasts (a few seconds): beside the buttons, a long one was cut.
 */
@Composable
private fun PerfLine(ui: PadLiveUi, actions: PadLiveActions, said: String?, saidShown: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(max = NOTES_ROOM - 8.dp).clip(RoundedCornerShape(14.dp)).background(Neon.SurfaceHigh).padding(start = 8.dp)
            .testTag("padlive_perf"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (said != null) {
            PadLiveMessage(said, saidShown, Modifier.weight(1f), fitted = true)
        } else {
            // Audit ultra round 1, n° 10: « Performan… » was cut (pt-BR, 360 dp): two lines that get smaller before any cut.
            com.pocketstudio.ui.FitText(
                tr("Perf gardée · %s", "%d:%02d".format(ui.takeSeconds / 60, ui.takeSeconds % 60)), Modifier.weight(1.35f).testTag("padlive_perf_text"),
                MaterialTheme.typography.bodyMedium, color = Neon.Acid, fontWeight = FontWeight.Bold, maxLines = 2,
            )
            // LP-55: drawn as buttons (words alone did not look like something to touch).
            PerfButton(tr("Écouter"), "padlive_perf_listen", main = false, Modifier.weight(0.85f), actions.listenTake)
            PerfButton(tr("Partager"), "padlive_perf_share", main = true, Modifier.weight(1.1f), actions.share)
        }
        IconButton(onClick = actions.dismissTake, modifier = Modifier.size(44.dp).testTag("padlive_perf_close")) {
            Icon(Icons.Filled.Close, contentDescription = tr("Fermer"), tint = Neon.TextSecondary, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun PerfButton(label: String, tag: String, main: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    val tint = if (main) Neon.Amber else Neon.TextPrimary
    Box(
        modifier.height(48.dp).clip(shape).background(if (main) Neon.Amber.copy(alpha = 0.18f) else Neon.Surface)
            .border(1.dp, tint.copy(alpha = 0.5f), shape)
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 4.dp).testTag(tag),
        contentAlignment = Alignment.Center,
    ) {
        com.pocketstudio.ui.FitText(label, style = MaterialTheme.typography.labelLarge, color = tint, fontWeight = if (main) FontWeight.Bold else null)
    }
}

@Composable
private fun MoreButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, tag: String, modifier: Modifier, onClick: () -> Unit, enabled: Boolean = true) {
    Row(
        modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(14.dp)).background(Neon.Surface)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick).padding(horizontal = 8.dp).testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        val tint = if (enabled) Neon.TextPrimary else Neon.TextSecondary.copy(alpha = 0.5f)
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            label, style = MaterialTheme.typography.labelMedium, color = tint, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis,
            autoSize = com.pocketstudio.ui.WholeWordsAutoSize(9.sp, MaterialTheme.typography.labelMedium.fontSize),
        )
    }
}

/**
 * Tour 10, ANIM-2: the Montée's bar empties over [riserMs] on the shared grid of what moves (it asked for every frame);
 * [onLeft] gets what is left (1 down to 0), and the loop ends at 0.
 */
internal suspend fun riserLoop(riserMs: Long, onLeft: (Float) -> Unit) {
    var start = Long.MIN_VALUE
    var left = 1f
    while (left > 0f) {
        com.pocketstudio.ui.withMovingFrame { t ->
            if (start == Long.MIN_VALUE) start = t
            left = (1f - (t - start).toFloat() / 1e6f / riserMs.coerceAtLeast(1L)).coerceIn(0f, 1f)
            onLeft(left)
        }
    }
}

/**
 * T18-01, V2-136: each project's last take, as long as the song is the one it wrote and ✕ was not touched. Kept as long as
 * the app runs: opening another project clears every ViewModel. Main thread only.
 */
internal object KeptPerf {
    private class Kept(val done: com.pocketstudio.app.live.TakeUi.Done, val song: List<com.pocketstudio.model.SongPart>)
    private val kept = HashMap<String, Kept>()
    /** Read by [follow]: ✕ on a take offered again changes nothing else the page reads. */
    private val closes = androidx.compose.runtime.mutableIntStateOf(0)

    /** The take [done] just wrote [song] in [project]. */
    fun note(project: String, done: com.pocketstudio.app.live.TakeUi.Done, song: List<com.pocketstudio.model.SongPart>) {
        kept[project] = Kept(done, song)
    }

    /** The take to offer in [project], from the one shown now ([take]) and its [song]; null: none, or another one under way. */
    fun follow(project: String, take: com.pocketstudio.app.live.TakeUi, song: List<com.pocketstudio.model.SongPart>): com.pocketstudio.app.live.TakeUi.Done? {
        closes.intValue
        if (take is com.pocketstudio.app.live.TakeUi.Done) return take
        if (take !is com.pocketstudio.app.live.TakeUi.Ready || kept[project]?.song != song) kept.remove(project)
        return kept[project]?.done
    }

    /** ✕: not offered again. */
    fun forget(project: String) {
        kept.remove(project)
        closes.intValue++
    }
}

/** V2-003: what « annuler » would erase after a take, kept while Pad Live is closed. */
internal class KeptTakeUndo : androidx.lifecycle.ViewModel() {
    private var kept = TakeUndo()

    /** P-20: Pad Live as it was left while a take went to its place. */
    private var left: PadLiveUi? = null

    /** Pad Live is left on [ui]. */
    fun left(ui: PadLiveUi) {
        kept.follow(ui)
        left = ui.takeIf { kept.placing }
    }

    /** The take noted before Pad Live was left, as long as [ui] is still the song it was put in; else a new page. */
    fun again(ui: PadLiveUi): TakeUndo {
        if (kept.placing) arrived(ui) else if (kept.what != null) kept.follow(ui)
        left = null
        if (kept.what == null && !kept.placing) kept = TakeUndo()
        return kept
    }

    /**
     * P-20, R-n12-padlive: the take left on its way is on its pad now, in its brick (its word was said elsewhere), or still
     * on its way. Anything else changed meanwhile: « annuler » would take that back, not the take.
     */
    private fun arrived(ui: PadLiveUi) {
        val from = left
        when {
            from == null || from.tempoBpm != ui.tempoBpm -> kept.stopPlacing()
            // One pad changed, and not with the take as it was put: another sound, or the take's length since.
            sameStep(from.song?.undoKey(), ui.song?.undoKey()) ->
                if (from.pads == ui.pads || TakePut.on(ui.pads)) kept.follow(ui) else kept.stopPlacing()
            ui.canUndo && from.pads == ui.pads && onlyABrickMore(from.song, ui.song) ->
                kept.follow(
                    PadLiveUi(
                        pads = ui.pads, states = ui.states, page = ui.page, pack = ui.pack, playing = ui.playing, tempoBpm = ui.tempoBpm,
                        beatsPerBar = ui.beatsPerBar, canUndo = true, played = ui.played, takeDone = ui.takeDone, perfSeconds = ui.perfSeconds,
                        takeSeconds = ui.takeSeconds, reserved = ui.reserved,
                        // In the words [TakeUndo.follow] knows a brick by: said on another screen, not here.
                        message = tr("Ta prise est dans une brique du Live (Plus › Briques)."),
                    ),
                )
            else -> kept.stopPlacing()
        }
    }

    private fun onlyABrickMore(from: com.pocketstudio.model.Project?, now: com.pocketstudio.model.Project?): Boolean {
        if (from == null || now == null) return false
        fun clips(p: com.pocketstudio.model.Project) = p.audioTracks.mapNotNull { it.clip?.file }
        // All else as it was (a brick writes its track, its strip and its scene).
        val was = now.copy(audioTracks = from.audioTracks, mixer = from.mixer, scenes = from.scenes, live = from.live, livePadsPending = from.livePadsPending)
        return (clips(now) - clips(from).toSet()).size == 1 && sameStep(from.undoKey(), was.undoKey())
    }
}
