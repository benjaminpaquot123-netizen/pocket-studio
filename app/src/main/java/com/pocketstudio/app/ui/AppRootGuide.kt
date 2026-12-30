package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmScreen
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.SampleTask
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// Le Guide's own parts of the shell: its bubble, its panel's height and what its buttons do. Out of AppRoot.kt (lot decoupe-approot).

/** The control lit and the rest darker: a look, not a light to work in, it goes by itself; the bubble stays. */
@Composable
internal fun GuideVeil(spots: com.pocketstudio.app.learn.SpotRegistry, targets: List<String>) {
    var lit by remember(targets) { mutableStateOf(true) }
    LaunchedEffect(targets) { kotlinx.coroutines.delay(GUIDE_LIT_MS); lit = false }
    if (lit) Box(Modifier.fillMaxSize().clearAndSetSemantics {}) {
        com.pocketstudio.app.learn.SpotlightOverlay(spots, targets) { _, _ -> }
    }
}

/** The Guide's « Le réglage est ici », just above the bars, in a room of its own: the page under it stays whole. */
@Composable
internal fun GuideBubblePlace(asks: ShellAsks, bottomBarPx: Int, spots: com.pocketstudio.app.learn.SpotRegistry, targets: List<String>, page: Any, reveal: () -> Unit, close: () -> Unit) {
    Box(Modifier.fillMaxSize().padding(bottom = with(LocalDensity.current) { bottomBarPx.toDp() })) {
        Box(Modifier.align(Alignment.BottomCenter).onSizeChanged { asks.bubblePx = it.height }) { com.pocketstudio.app.guide.GuideSpotCard(close = close) }
    }
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { asks.bubblePx = 0 } }
    // The page just got shorter: the control pointed at is brought back above the bubble.
    LaunchedEffect(asks.bubblePx > 0) {
        if (asks.bubblePx > 0) {
            androidx.compose.runtime.withFrameNanos { }
            reveal()
            com.pocketstudio.app.learn.revealAndCheck(spots, targets)
        }
    }
    // Never gone by the clock: its room given back moved the keys under the finger. It goes with the page it is about
    // (once the Guide has settled on it), with the Guide opened again (it waited for that), at « Compris » or at Retour.
    // A page changed by a touch while the Guide settles ends it as well: only the Guide's own steps are waited for.
    val here by androidx.compose.runtime.rememberUpdatedState(page)
    LaunchedEffect(targets) {
        val from = here
        androidx.compose.runtime.snapshotFlow { here }.first { it != from }
        close()
    }
}

/** A pad's sheet asked for by the Guide, over the page one is on (as RhythmScreen shows it over the grid). */
@Composable
internal fun GuidePadSheet(lane: Int, simple: Boolean, rhythmVm: RhythmViewModel, libraryVm: com.pocketstudio.app.library.SoundLibraryViewModel, toLibrary: () -> Unit, close: () -> Unit) {
    val project by rhythmVm.project.collectAsStateWithLifecycle()
    val packs by rhythmVm.packsOnPhone.collectAsStateWithLifecycle()
    val alone by rhythmVm.alone.collectAsStateWithLifecycle()
    // Read again here, as the Rythme tab does on arrival: from another page nothing had read them yet.
    LaunchedEffect(Unit) { rhythmVm.refreshPacks() }
    val options = remember(lane, packs) { padSoundOptions(lane, packs) }
    fun put(i: Int, done: (com.pocketstudio.app.audio.Pcm, String) -> Boolean) {
        val option = options.getOrNull(i) ?: return
        rhythmVm.selectPad(lane)
        rhythmVm.dismissSampleError()
        libraryVm.use(option.ref) { pcm ->
            if (!done(pcm, libraryName(option))) libraryVm.notice(tr("Un son est encore en train d'être posé ou enregistré : réessaie dans un instant."))
        }
    }
    val target = alone?.target
    // N4 point 8: a sound refused while the sheet is open was written on the page under it.
    val task by rhythmVm.sampleTask.collectAsStateWithLifecycle()
    val before = remember { rhythmVm.sampleTask.value }
    (task as? com.pocketstudio.app.rhythm.SampleTask.Failed)?.takeIf { it !== before }?.let { failed ->
        PadRefused(failed.message) { rhythmVm.dismissSampleError(); rhythmVm.dismissNotice() }
    }
    com.pocketstudio.app.rhythm.PadSheet(
        com.pocketstudio.app.rhythm.padSheetUi(project, lane, options.map { it.name }, alone = target != null && target.channels.isEmpty() && lane in target.pads, pro = !simple),
        com.pocketstudio.app.rhythm.PadSheetActions(
            pickSound = { i -> put(i) { pcm, name -> rhythmVm.placeOnPad(pcm, name, oneShot = true) } },
            origin = { rhythmVm.removeSampleOf(lane) },
            more = { rhythmVm.selectPad(lane); toLibrary() },
            setVolume = { rhythmVm.setPadVolume(lane, it) }, setPan = { rhythmVm.setPadPanOf(lane, it) }, toggleMute = { rhythmVm.togglePadMute(lane) },
            panDone = { rhythmVm.padPanDoneOf(lane) },
            listenAlone = {
                val now = rhythmVm.alone.value
                if (now != null && now.target.channels.isEmpty() && lane in now.target.pads) rhythmVm.stopAlone()
                else rhythmVm.toggleAlone(com.pocketstudio.app.rhythm.AloneTarget.ofKey(com.pocketstudio.model.guide.GuideTrack.pad(lane)))
            },
            holdAlone = rhythmVm::holdAlone,
            addLayer = { i -> put(i) { pcm, name -> rhythmVm.addPadLayer(lane, pcm, name) } },
            removeLayer = { rhythmVm.removePadLayer(lane, it) },
            setLayerFrom = { i, from -> rhythmVm.setPadLayerFrom(lane, i, from) },
        ),
        close = close,
    )
}

/** Le Guide opens by itself: the song just made, back after a day, the old « missions ». Apart from [AppRoot], too big for more. */
@Composable
internal fun GuideOpensByItself(rhythmVm: RhythmViewModel, open: () -> Unit) {
    val context = LocalContext.current
    // G5: a song just made (or « Mon premier morceau ») opens the Guide on its first card by itself,
    // once per project and visit (« Ton morceau est prêt » was a card over the screen before).
    // Followed apart from the screen (an edit does not recompose the whole app for it).
    var welcomedFor by rememberSaveable(key = "guide_welcomed_for") { mutableStateOf<String?>(null) }
    LaunchedEffect(rhythmVm) {
        rhythmVm.project.collect { p ->
            if (welcomedFor != rhythmVm.projectId && com.pocketstudio.model.guide.GuideStart.welcomes(p)) {
                welcomedFor = rhythmVm.projectId
                open()
            }
        }
    }
    // G6 (§3.6): back a day or more after the Guide was last used, it opens by itself on « Te revoilà »
    // (where the song was, what is done, what is left), once per project and visit, as the welcome above.
    LaunchedEffect(rhythmVm) {
        rhythmVm.guide.ui.collect { ui ->
            if (!ui.loading && ui.back && welcomedFor != rhythmVm.projectId) {
                welcomedFor = rhythmVm.projectId
                open()
            }
        }
    }
    // G5: a user mid-mission (the old « missions » settings) lands on the Guide's card of the step reached.
    // Only once a project is open (G5 review: with none, the progress would be dropped).
    LaunchedEffect(rhythmVm.projectId) {
        if (CurrentProject.isNone(rhythmVm.projectId)) return@LaunchedEffect
        com.pocketstudio.app.guide.GuideMigration.missions(context)?.let { (step, skipped) ->
            rhythmVm.guide.fromMissions(step, skipped)
            open()
        }
    }
}

/** What the Guide's panel does (its bar, its cards), apart from [AppRoot] for the same reason. */
internal fun guidePanelActions(
    rhythmVm: RhythmViewModel, learn: com.pocketstudio.app.learn.LearnHost, guideListen: com.pocketstudio.app.guide.GuideListen,
    open: MutableState<Boolean>, notice: MutableState<String?>, selected: MutableState<String?>, sheetKey: MutableState<String?>,
    listenOrPick: (String, String) -> Unit, pickReference: () -> Unit,
): com.pocketstudio.app.guide.GuidePanelActions {
    var guideOpen by open
    var guideNotice by notice
    var guideSelected by selected
    var trackSheetKey by sheetKey
    val guideVm = rhythmVm.guide
    return com.pocketstudio.app.guide.GuidePanelActions(
        toggle = {
            guideOpen = !guideOpen
            // G5 review: folded on its welcome card, the card waits « plus tard » (it does not open by itself again).
            if (!guideOpen) com.pocketstudio.model.guide.GuideStart.welcomeCard(rhythmVm.project.value)?.let(guideVm::markLater)
            com.pocketstudio.app.report.Journal.action(if (guideOpen) "Guide ouvert" else "Guide replié")
        },
        stopListen = { guideListen.stop() },
        apply = { card, option -> guideListen.stop(); guideNotice = null; guideVm.apply(card, option); if (guideSelected == card) guideSelected = null },
        open = { card, option -> guideListen.stop(); guideVm.apply(card, option) },
        toggleEffect = { card, option -> guideListen.stop(); guideNotice = null; guideVm.apply(card, option); guideSelected = card },
        listen = listenOrPick,
        later = { card -> guideListen.stop(); guideVm.later(card); guideSelected = null },
        skip = { card -> guideListen.stop(); guideVm.skip(card); guideSelected = null },
        refuse = { card -> guideListen.stop(); guideVm.skip(card, forever = true); guideSelected = null },
        undo = { card -> guideListen.stop(); guideVm.undoChoice(card) },
        select = { card -> guideListen.stop(); guideSelected = card },
        dismissNotice = { guideNotice = null },
        sheet = { key -> guideListen.stop(); trackSheetKey = key },
        // Measured only with the music stopped and nothing recording (the renders load the phone).
        measure = {
            if (!rhythmVm.transport.value.playing && !rhythmVm.recording.value && rhythmVm.audioRecording.value == null) guideVm.measure()
        },
        pickReference = { guideListen.stop(); pickReference() },
        // « ▶ Écouter seul » (bug report, APK 224): the card's sound alone, looped by the engine (one sound at a time).
        listenAlone = { card ->
            guideListen.stop()
            learn.stop()
            val role = guideVm.ui.value.cards[card]?.target
            if (role != null) rhythmVm.toggleAlone(com.pocketstudio.app.rhythm.AloneTarget.ofRole(rhythmVm.project.value, role), from = "card:$card")
        },
        holdAlone = rhythmVm::holdAlone,
    )
}

/** How long « Voir le réglage » keeps a control lit. */
private const val GUIDE_LIT_MS = 8000L

/** The Guide's panel while it reads the song: its bar and the line « Le Guide lit ton morceau… », nothing more. */
internal const val GUIDE_PANEL_READING_DP = 96

private const val GUIDE_PANEL_MIN_DP = 200

/** From this screen height the Guide's panel and the thumb's bar always fitted together, at the panel's full height. */
private const val THUMB_BAR_BESIDE_GUIDE_DP = 820

/** Below this height (dp as drawn) and from [GUIDE_PILL_FROM_WIDTH_DP] wide, the folded Guide is a pill in the thumb's bar. */
internal const val GUIDE_PILL_BELOW_DP = 760

/** Narrower, the thumb's bar has no room for the Guide's pill (a 411 dp phone at 130 % is 316 dp wide). */
internal const val GUIDE_PILL_FROM_WIDTH_DP = 400

/** GUIDE-4: the thumb's bar's width, in letters' dp (its width over the font's scale), that holds the Guide's pill too. */
internal const val PILL_ROOM_DP = 240f

/**
 * The Guide's open panel, upright: 40 % of a phone's height (half a tablet's). Audit ultra round 2 (n° 11, seat B a): the
 * thumb's bar stays under it, the panel the bar's height lower (the page above keeps the room it had); while the Guide
 * reads the song, only its bar and that line (an empty panel took the thumb's half of the screen).
 */
internal fun guidePanelHeightDp(screenHeightDp: Int, smallestWidthDp: Int, thumbBar: Boolean, loading: Boolean): Int {
    if (loading) return GUIDE_PANEL_READING_DP
    val share = if (smallestWidthDp >= 600) 0.5f else 0.4f
    // A tall screen had room for both already (round 1): only a shorter one gives the bar's height.
    val bar = if (thumbBar && screenHeightDp < THUMB_BAR_BESIDE_GUIDE_DP) THUMB_BAR_HEIGHT_DP else 0
    return ((screenHeightDp * share).toInt() - bar).coerceAtLeast(GUIDE_PANEL_MIN_DP)
}

/** Lying down, the Guide's panel takes this share of the width, on the side (audit final). */
internal const val GUIDE_SIDE_SHARE = 0.38f

/** A reveal of the tuto's step: compared by identity, so the same list asked twice is two asks. */
internal class RevealAsk(val ids: List<String>)
