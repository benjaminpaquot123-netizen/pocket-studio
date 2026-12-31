package com.pocketstudio.app.padlive

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.live.HideSystemBars
import com.pocketstudio.app.live.RecordButton
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.playSongFrom
import com.pocketstudio.app.rhythm.toggleTransport
import com.pocketstudio.app.ui.LiveStateHost
import com.pocketstudio.app.ui.TempoActions
import com.pocketstudio.app.ui.TempoSheet
import com.pocketstudio.app.ui.liveActionsOf
import com.pocketstudio.model.AutoTarget
import kotlinx.coroutines.launch

/**
 * Pad Live as the app opens it (home screen card → the « Live » project): the Live page's state
 * (pads' lights, the take, the effects) and every gesture going to the ViewModel. [welcome]: opened
 * from the card just now (nothing plays on its own: tour 6, padlive2, P2).
 */
@Composable
fun PadLiveRoute(
    vm: RhythmViewModel,
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    close: () -> Unit,
    /** The sound browser for pad (any page). */
    browse: (Int) -> Unit,
    openLive: () -> Unit,
    openEffects: (Int) -> Unit,
    /** The ready-to-play set (« Fête ») as the sound library makes it. */
    fete: suspend (Double) -> Map<Int, Pair<Pcm, Int>>,
    welcome: Boolean,
    welcomed: () -> Unit,
    /** Audit ultra round 2, zone 1, n° 3: opened from the home's « Défis » (the star): the challenge's panel opens. */
    challengeAsked: Boolean = false,
    challengeOpened: () -> Unit = {},
) = LiveStateHost(vm, lifecycleOwner, liveEditing = null) { live, _ ->
    HideSystemBars(true)
    androidx.activity.compose.BackHandler(onBack = close)
    // An empty « Live » project: the ready-to-play set on page A (once, as the Live page does). Audit ultra round 2,
    // zone 1, n° 2: only on the « Live » project itself (Pad Live shows the project left a moment while it opens).
    val home = live.project.padLive.home
    LaunchedEffect(home) { if (home) vm.fillLiveStarter(fete) }
    LaunchedEffect(home, challengeAsked) {
        if (home && challengeAsked) {
            // No « coup » pad yet (the set being made): the panel asks again as the pads come ([ChallengeController.refresh]).
            if (!vm.padLive.challenge.open) vm.padLive.challenge.open()
            challengeOpened()
        }
    }
    // Tour 6, padlive2 (P2, control seat A b #41: « le Clap a joué » untouched): Pad Live opens in silence, nothing
    // sounds before a finger touches a pad; the card's flag is only let go.
    LaunchedEffect(welcome) {
        if (welcome) welcomed()
    }
    val busy by vm.padLive.busy.collectAsStateWithLifecycle()
    val packSaid by vm.padLive.said.collectAsStateWithLifecycle()
    // Audit ultra round 1, n° 5: a page B to D shown empty for the first time gets its pack (page A: the set above).
    val shownPage = live.project.padLive.shownPage
    LaunchedEffect(shownPage) { vm.padLive.fillShownPage(fete) }
    // Fix 2, n° 3: a sound put on a pad from the library (any page): its line while it is stored, why it was not.
    val sampleTask by vm.sampleTask.collectAsStateWithLifecycle()
    val starting by vm.liveStarting.collectAsStateWithLifecycle()
    val states by vm.liveStates.collectAsStateWithLifecycle()
    val canUndo by vm.session.canUndo.collectAsStateWithLifecycle()
    val played by vm.padLive.played.ui.collectAsStateWithLifecycle()
    val message by vm.padLive.played.message.collectAsStateWithLifecycle()
    val unwritten by vm.padLive.played.unwritten.collectAsStateWithLifecycle()
    // Lot B3: the challenge, « Partager ma perf ».
    val challenge by vm.padLive.challenge.ui.collectAsStateWithLifecycle()
    val stems by vm.padLive.perf.stems.collectAsStateWithLifecycle()
    // Lot L22, RET-177: the first loop with a tempo says so here too, « Annuler » at hand.
    val tempoSet by vm.tempoSet.collectAsStateWithLifecycle()
    // T17-99: a tempo that reads the same as before is not news.
    LaunchedEffect(tempoSet) { if (tempoSet?.shows() == false) vm.dismissTempoSet() }
    LaunchedEffect(live.project.live, live.project.padLive.shownPage) { vm.padLive.challenge.refresh() }
    val export by vm.export.collectAsStateWithLifecycle()
    val context = androidx.compose.ui.platform.LocalContext.current
    val sharePrefs = androidx.compose.runtime.remember { com.pocketstudio.app.export.SharePrefs(context) }
    var perfOpen by rememberSaveable { mutableStateOf(false) }
    androidx.compose.runtime.DisposableEffect(vm) {
        val c = vm.padLive.challenge
        c.player = com.pocketstudio.app.tuto.TutoTestHooks.player ?: com.pocketstudio.app.guide.EnginePcmPlayer(vm.viewModelScope)
        onDispose {
            c.close()
            c.player = null
        }
    }
    // Lot B2: a controller's pads play Pad Live's pads while it shows.
    androidx.compose.runtime.DisposableEffect(Unit) {
        vm.padLive.shown = true
        onDispose { vm.padLive.shown = false }
    }
    val actions = liveActionsOf(vm, back = close, openEffects = openEffects)
    var tempoOpen by rememberSaveable { mutableStateOf(false) }
    val p = live.project
    // T18-01, V2-136: the last take of this project, offered again once Pad Live was left and opened again.
    // Unconfined: leaving ends a take and lets its line go in one go (leaveLiveEndingTake), before any frame could see it.
    LaunchedEffect(vm) {
        launch(kotlinx.coroutines.Dispatchers.Unconfined) {
            vm.take.collect {
                if (it is com.pocketstudio.app.live.TakeUi.Done) {
                    KeptPerf.note(vm.projectId, it, vm.project.value.song)
                    LastPerf.note(vm.projectId, it.firstPart, vm.project.value.song)
                }
            }
        }
    }
    val perf = KeptPerf.follow(vm.projectId, live.take, p.song)
    // Kept from before the app was started again: its place too, for when its message is closed.
    androidx.compose.runtime.SideEffect { if (perf != null) LastPerf.note(vm.projectId, perf.firstPart, p.song) }
    val perfAgain = perf != null && live.take !is com.pocketstudio.app.live.TakeUi.Done
    val listenPerf = {
        if (live.take is com.pocketstudio.app.live.TakeUi.Done) vm.listenPerformance()
        else vm.padLive.played.sayingArmedOff {
            // S-50-3: its message closed, the perf is heard from where it was kept, or from the song's start once it changed.
            if (vm.transport.value.playing) vm.toggleTransport()
            vm.playSongFrom((perf?.firstPart ?: LastPerf.first(vm.projectId, p.song) ?: 0).coerceIn(0, (p.song.size - 1).coerceAtLeast(0)))
        }
    }
    val ui = PadLiveUi(
        pads = p.live, states = states, page = p.padLive.shownPage,
        pack = shownPack(p),
        playing = live.playing, tempoBpm = p.tempoBpm, beatsPerBar = p.beatsPerBar,
        busy = busy ?: (sampleTask as? com.pocketstudio.app.rhythm.SampleTask.Busy)?.message
            ?: if (starting) com.pocketstudio.model.i18n.tr("Préparation des pads prêts à jouer…") else null,
        effectHeld = live.fxOf().values.isNotEmpty(),
        canUndo = canUndo,
        chop = p.liveFx.chop,
        riserBars = p.liveFx.riserBars,
        played = played,
        emptyPad = if (played is PlayedTakeUi.Done) vm.padLive.played.emptyPad()?.let { padName(it) } else null,
        message = message ?: packSaid ?: (sampleTask as? com.pocketstudio.app.rhythm.SampleTask.Failed)?.message,
        challenge = challenge,
        challengeLit = (challenge as? ChallengeUi.Listening)?.let { u -> u.c.hits.getOrNull(u.at)?.pad },
        challengeStars = p.padLive.stars,
        takeDone = live.take is com.pocketstudio.app.live.TakeUi.Done,
        perfSeconds = perfSeconds(p),
        perfAgain = perfAgain,
        // The take's own parts: the song may hold other ones before it.
        takeSeconds = if (perf == null) 0 else perfSeconds(p.copy(song = p.song.drop(perf.firstPart).take(perf.parts))),
        reserved = reservedPages(p),
    )
    Box(
        Modifier.fillMaxSize()
            // Nothing under this page takes a touch meant for it.
            .pointerInput(Unit) { awaitEachGesture { awaitFirstDown(requireUnconsumed = false) } },
    ) {
        CompositionLocalProvider(LocalTakeUnwritten provides unwritten) {
            PadLiveScreen(
                ui,
                PadLiveActions(
                    back = close,
                    togglePlay = vm.padLive::play,
                    nudgeTempo = vm::nudgeTempo,
                    openTempo = { tempoOpen = true },
                    touch = vm.padLive::touch,
                    setPage = vm.padLive::setPage,
                    choosePack = { vm.padLive.loadPack(it, fete = fete) },
                    browse = browse,
                    setMode = vm.padLive::setMode,
                    setGroup = vm.padLive::setGroup,
                    setBeats = vm.padLive::setBeats,
                    setName = vm.padLive::rename,
                    nameOpen = vm.padLive::nameOpen,
                    nameDone = vm.padLive::nameDone,
                    setGain = vm::setLiveGain,
                    clear = vm::clearLive,
                    stopAll = vm::cutEverything,
                    filter = { x -> vm.livePerformance(AutoTarget.LIVE_FILTER, x ?: AutoTarget.liveRest(AutoTarget.LIVE_FILTER)) },
                    echo = { on -> vm.liveHold(AutoTarget.LIVE_ECHO_OUT, on) },
                    resonance = { r -> vm.livePerformance(AutoTarget.LIVE_RESONANCE, r ?: AutoTarget.liveRest(AutoTarget.LIVE_RESONANCE)) },
                    roll = vm::liveRoll,
                    riser = { vm.liveRiser() },
                    brake = { on -> vm.liveHold(AutoTarget.LIVE_TAPE_STOP, on) },
                    stutter = { on -> vm.liveHold(AutoTarget.LIVE_CHOP, on) },
                    // S-feuilles-1: says what it took back, as ↶ does everywhere else.
                    undo = { com.pocketstudio.app.ui.undoAndSay(vm, context) },
                    openLive = openLive,
                    effects = { openEffects(EFFECTS_CHANNEL) },
                    launchRow = { row -> vm.padLive.launchRow(p.padLive.shownPage, row) },
                    setPitch = { pad, v -> vm.padLive.setSound(pad, pitch = v) },
                    setReverse = { pad, v -> vm.padLive.setSound(pad, reverse = v) },
                    setAttack = { pad, v -> vm.padLive.setSound(pad, attack = v) },
                    setRelease = { pad, v -> vm.padLive.setSound(pad, release = v) },
                    played = vm.padLive.played::press,
                    placeOnPad = { vm.padLive.played.placeOnPad() },
                    placeInBrick = { vm.padLive.played.placeInBrick() },
                    dropTake = vm.padLive.played::cancel,
                    messageShown = {
                        when {
                            message != null -> vm.padLive.played.messageShown()
                            packSaid != null -> vm.padLive.saidShown()
                            else -> vm.dismissSampleError()
                        }
                    },
                    challenge = { if (vm.padLive.challenge.open) vm.padLive.challenge.close() else vm.padLive.challenge.open() },
                    challengeActions = ChallengeActions(
                        listen = { vm.padLive.played.sayingArmedOff(vm.padLive.challenge::listen) },
                        yourTurn = vm.padLive.challenge::yourTurn,
                        finish = vm.padLive.challenge::finish,
                        again = vm.padLive.challenge::again,
                        next = vm.padLive.challenge::next,
                        close = vm.padLive.challenge::close,
                        pick = { level -> vm.padLive.challenge.open(level) },
                    ),
                    share = { perfOpen = true },
                    listenTake = listenPerf,
                    dismissTake = {
                        KeptPerf.forget(vm.projectId)
                        vm.dismissPerformance()
                    },
                ),
                clockOf = live.clockOf,
                record = { RecordButton(live.take) { vm.padLive.record(actions.record) } },
                readLevels = if (com.pocketstudio.engine.NativeEngine.isNative) com.pocketstudio.engine.NativeEngine::clipLevels else null,
                banner = tempoSet?.takeIf { it.shows() }?.let { set -> { com.pocketstudio.app.ui.TempoBanner(set, undo = vm::undoTempoSet, dismiss = vm::dismissTempoSet) } },
            )
        }
    }
    if (perfOpen) {
        PerfShareSheet(
            PerfShareUi(
                seconds = perfSeconds(p), pads = PerfExport.takeOf(p)?.let(PerfExport::padsPlayed) ?: 0, format = sharePrefs.format, stems = stems,
                soundRunning = export.running,
            ),
            PerfShareActions(
                setFormat = sharePrefs::choose,
                listen = {
                    perfOpen = false
                    vm.padLive.perf.reset()
                    listenPerf()
                },
                shareSound = {
                    perfOpen = false
                    vm.padLive.perf.shareSound(sharePrefs.format)
                },
                shareStems = { vm.padLive.perf.shareStems(context) },
                close = {
                    perfOpen = false
                    vm.padLive.perf.reset()
                },
            ),
        )
    }
    if (tempoOpen) {
        LaunchedEffect(Unit) { vm.beginTempoSheet() }
        TempoSheet(p.tempoBpm, TempoActions(set = vm::setSheetTempo, tap = vm::tapSheetTempo, lead = p.tempoLead, backToLead = vm::backToLeadTempo), onClose = { tempoOpen = false })
    }
}

/** « A12 »: pad [pad]'s page and place. */
internal fun padName(pad: Int): String =
    com.pocketstudio.model.PadLive.PAGE_NAMES[com.pocketstudio.model.PadLive.pageOf(pad)] + (pad % com.pocketstudio.model.PadLive.PAGE_SIZE + 1)

/**
 * The pack the page shown says (« Pack : Trap »): its own (fix 2, n° 6: page B said page A's), page A's
 * ready-to-play set when nothing else was loaded there.
 */
internal fun shownPack(p: com.pocketstudio.model.Project): String {
    val page = p.padLive.shownPage
    return p.padLive.packOf(page).ifEmpty { if (page == 0 && p.live.starterOffered) LiveStarterPack else "" }
}

/**
 * The live pad [pad] the sound library fills, as its title says it: « le pad live 3 » for the Live
 * grid's (Pad Live's page A), « le pad B1 » for Pad Live's pages B to D (fix 2, n° 5: was « 17 »).
 */
internal fun libraryTarget(pad: Int): String =
    if (pad >= com.pocketstudio.model.LivePads.MAX) com.pocketstudio.model.i18n.tr("le pad %s", padName(pad))
    else com.pocketstudio.model.i18n.tr("le pad live %d", pad + 1)

/** The live pads' strip (shared with the remix): the pads' « Effets ». */
private const val EFFECTS_CHANNEL = 3

/** A « Live » project's page A holding the ready-to-play set, no pack chosen yet: its pack is « Fête ». */
private val LiveStarterPack: String get() = com.pocketstudio.model.PadLive.DEFAULT_PACK.id

/** T17-99: the number on the screen changed (a take at 100.04 on a project at 100 changes nothing to read). */
private fun RhythmViewModel.TempoSet.shows(): Boolean = Math.round(bpm) != Math.round(previous)
