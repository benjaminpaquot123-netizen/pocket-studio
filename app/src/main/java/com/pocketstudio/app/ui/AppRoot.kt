package com.pocketstudio.app.ui

import com.pocketstudio.app.library.asPlaced
import com.pocketstudio.app.report.isStorageFull
import com.pocketstudio.app.report.forUser
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import com.pocketstudio.ui.ScaledAlertDialog
import com.pocketstudio.ui.ScaledBottomSheet
import com.pocketstudio.ui.ScaledDialog
import com.pocketstudio.ui.settleIn

import com.pocketstudio.model.startBarsHeard
import com.pocketstudio.model.guide.guideTracks
import com.pocketstudio.model.partMarks
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.track
import kotlin.math.roundToInt
import com.pocketstudio.app.instruments.InstrumentUi
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.firstTrackDeleted
import com.pocketstudio.app.audiotracks.AudioTracksActions
import com.pocketstudio.app.audiotracks.AudioTracksScreen
import com.pocketstudio.app.audiotracks.AudioTracksUi
import com.pocketstudio.model.viewOfTrack
import com.pocketstudio.model.songBars
import com.pocketstudio.model.partSteps
import com.pocketstudio.model.remixCellOf
import com.pocketstudio.model.remixSteps
import com.pocketstudio.model.remixSpans
import com.pocketstudio.model.remixStemSpans
import com.pocketstudio.model.heardEnd
import com.pocketstudio.model.sceneSteps
import com.pocketstudio.model.sceneTitle
import com.pocketstudio.model.sceneLabel
import com.pocketstudio.model.audioSpans
import com.pocketstudio.model.songStepOf
import androidx.compose.runtime.remember
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusTarget
import com.pocketstudio.app.synth.TracksUi
import com.pocketstudio.app.synth.NotesUi
import com.pocketstudio.app.synth.PianoRollActions
import com.pocketstudio.model.NoteClip
import com.pocketstudio.app.report.AppLog
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import com.pocketstudio.model.hasMusicOfItsOwn
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Piano
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.clickable
import android.content.res.Configuration
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.SideEffect
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.layout
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pocketstudio.app.Metrics
import com.pocketstudio.app.acid.AcidActions
import com.pocketstudio.app.acid.AcidScreen
import com.pocketstudio.app.export.WavExporter
import com.pocketstudio.app.export.savedWithTake
import com.pocketstudio.app.latency.LatencyScreen
import com.pocketstudio.app.playback.BackgroundPage
import com.pocketstudio.app.mixer.MixerActions
import com.pocketstudio.model.longFxCount
import com.pocketstudio.model.soundKindOf
import com.pocketstudio.app.mixer.MixerScreen
import com.pocketstudio.app.latency.LatencyViewModel
import com.pocketstudio.app.recette.RecetteScreen
import com.pocketstudio.app.recette.RecetteViewModel
import com.pocketstudio.app.rhythm.forgetWaitingPlay
import com.pocketstudio.app.rhythm.PadSoundUi
import com.pocketstudio.app.rhythm.redoBarsOfTake
import com.pocketstudio.app.rhythm.refusedPassage
import com.pocketstudio.app.rhythm.RhythmActions
import com.pocketstudio.app.rhythm.RhythmScreen
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.sayOnlyAChange
import com.pocketstudio.app.rhythm.SampleTask
import com.pocketstudio.app.rhythm.applyAcidFavorite
import com.pocketstudio.app.rhythm.favoritesBackWith
import com.pocketstudio.app.rhythm.recordOntoLivePad
import com.pocketstudio.app.rhythm.restoreSongVersionOrSay
import com.pocketstudio.app.rhythm.soundChosenOn
import com.pocketstudio.app.rhythm.toggleSliceMarkerIn
import com.pocketstudio.app.rhythm.trackForMicTake
import com.pocketstudio.app.studio.StudioScreen
import com.pocketstudio.app.synth.SynthActions
import com.pocketstudio.app.synth.SynthScreen
import com.pocketstudio.app.remix.RemixActions
import com.pocketstudio.app.library.toGuidePages
import com.pocketstudio.app.library.toSongGuide
import com.pocketstudio.app.session.SessionActions
import com.pocketstudio.app.session.SessionScreen
import com.pocketstudio.app.settings.GuideDialog
import com.pocketstudio.app.AppInfo
import com.pocketstudio.app.settings.SettingsActions
import com.pocketstudio.app.settings.SettingsScreen
import com.pocketstudio.app.settings.SettingsStore
import androidx.compose.material3.Button
import androidx.compose.foundation.layout.Arrangement
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.projects.ProjectStarter
import com.pocketstudio.app.projects.StarterGroup
import com.pocketstudio.app.projects.ProjectsActions
import com.pocketstudio.app.projects.ProjectsScreen
import com.pocketstudio.app.projects.ProjectsViewModel
import com.pocketstudio.model.Project
import com.pocketstudio.model.partKeys
import com.pocketstudio.model.songLanesOf
import com.pocketstudio.app.synth.TranscribeUi
import com.pocketstudio.app.midi.MidiActions
import com.pocketstudio.app.midi.MidiCommand
import com.pocketstudio.app.midi.MidiScreen
import com.pocketstudio.app.midi.MidiViewModel
import com.pocketstudio.app.sounds.SoundBrowserUi
import com.pocketstudio.app.sounds.SoundLooks
import com.pocketstudio.model.AcidSound
import com.pocketstudio.model.automatedAcidKnobs
import com.pocketstudio.model.PlaitsPatch
import com.pocketstudio.model.SynthPatch
import com.pocketstudio.model.SoundCategories
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.app.session.LivePadsActions
import com.pocketstudio.app.session.LivePadsUi
import com.pocketstudio.app.session.SessionScreenUi
import com.pocketstudio.model.Scene
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.copyOf
import com.pocketstudio.model.firstEmptyScene
import com.pocketstudio.app.mixer.AutomationActions
import com.pocketstudio.app.mixer.AutomationUi
import com.pocketstudio.app.remix.RemixScreen
import com.pocketstudio.app.remix.RemixUi
import com.pocketstudio.app.remix.RemixViewModel
import com.pocketstudio.app.remix.beforePlay
import com.pocketstudio.app.studio.StudioViewModel
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.fadingEdges
import kotlinx.coroutines.delay

/** The tabs with their own record bar (« ● Enregistrer », then the take's card). */
private val RECORD_BAR_TABS = setOf(AppTab.Rythme, AppTab.Acide, AppTab.Synthe)

/**
 * Where the notice's card lies: just above the thumb's bar [bottomBarPx], or, over the Live and Pad Live ([overStage]),
 * whose tabs and « Écouter · Partager » of the take are at the foot, under the page's top row (T17-57); the Live's own
 * take row is up there: under it when there is one ([takes] says when it comes and goes, [spots] where it is).
 */
@Composable
private fun NoticePlace(overStage: Boolean, bottomBarPx: Int, takes: kotlinx.coroutines.flow.StateFlow<com.pocketstudio.app.live.TakeUi>, spots: com.pocketstudio.app.learn.SpotRegistry, asks: ShellAsks, card: @Composable () -> Unit) {
    fun takeFoot() = spots.find("live_take")?.bottom ?: 0f
    val take by takes.collectAsStateWithLifecycle()
    var takeFootPx by remember { androidx.compose.runtime.mutableFloatStateOf(takeFoot()) }
    LaunchedEffect(overStage, take::class) {
        // The row has its place once the frame that draws it is laid out.
        repeat(2) { androidx.compose.runtime.withFrameNanos { } }
        takeFootPx = takeFoot()
    }
    val density = LocalDensity.current
    val status = with(density) { androidx.compose.foundation.layout.WindowInsets.statusBars.getTop(density).toDp() }
    val place = if (overStage) Modifier.padding(top = maxOf(status + STAGE_TOP_ROW, with(density) { takeFootPx.toDp() }))
    else Modifier.padding(bottom = with(density) { bottomBarPx.toDp() })
    Box(Modifier.fillMaxSize().then(place).zIndex(4f), contentAlignment = if (overStage) Alignment.TopCenter else Alignment.BottomCenter) {
        // Over the studio the page gives the card its room (BarsUnderCard), so that it lies on nothing one can touch.
        Box(Modifier.onSizeChanged { asks.noticePx = if (overStage) 0 else it.height }) { card() }
    }
    androidx.compose.runtime.DisposableEffect(overStage) { onDispose { asks.noticePx = 0 } }
}

/** What the studio's own small windows and messages are asked for (lot C18T-43), apart from the shell's one big function. */
@androidx.compose.runtime.Stable
internal class ShellAsks {
    /** The heights of the notice's card and of the Guide's bubble over the bars, in pixels (0: not there). */
    var noticePx by mutableIntStateOf(0)
    var bubblePx by mutableIntStateOf(0)
    /** « Enregistrer ma voix » touched in Pad Live's choice of a sound. */
    var voice by mutableStateOf(false)
    /** The microphone track being recorded whose « Supprimer » was touched. */
    var takeTrack by mutableStateOf<Int?>(null)
    /** The pad whose sheet the Guide asked for from a page other than Rythme. */
    var pad by mutableStateOf<Int?>(null)
    /** « L'Acid 303 est déjà là » over its page. */
    var acidThere by mutableStateOf(false)
}

/** The bottom bars, with the room of the card laid just above them (the notice, the Guide's bubble) taken from the page. */
@Composable
private fun BarsUnderCard(asks: ShellAsks, onBars: (Int) -> Unit, bars: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    val room = with(LocalDensity.current) { maxOf(asks.noticePx, asks.bubblePx).toDp() }
    Column {
        Box(Modifier.size(width = 1.dp, height = room))
        Column(Modifier.onSizeChanged { onBars(it.height) }, content = bars)
    }
}

/** The control lit and the rest darker: a look, not a light to work in, it goes by itself; the bubble stays. */
@Composable
private fun GuideVeil(spots: com.pocketstudio.app.learn.SpotRegistry, targets: List<String>) {
    var lit by remember(targets) { mutableStateOf(true) }
    LaunchedEffect(targets) { kotlinx.coroutines.delay(GUIDE_LIT_MS); lit = false }
    if (lit) Box(Modifier.fillMaxSize().clearAndSetSemantics {}) {
        com.pocketstudio.app.learn.SpotlightOverlay(spots, targets) { _, _ -> }
    }
}

/** The Guide's « Le réglage est ici », just above the bars, in a room of its own: the page under it stays whole. */
@Composable
private fun GuideBubblePlace(asks: ShellAsks, bottomBarPx: Int, spots: com.pocketstudio.app.learn.SpotRegistry, targets: List<String>, page: Any, reveal: () -> Unit, close: () -> Unit) {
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

/** V1-165: in the Pro, ● opens the microphone in one touch on the voice's page: the page says so before. */
@Composable
private fun VoiceDotLine() = Text(
    tr("En haut, ● enregistre tout de suite avec le micro."),
    Modifier.padding(horizontal = 16.dp, vertical = 4.dp).testTag("voice_dot_line"),
    style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
)

/** « Supprimer » of a microphone track while it records: asked first, nothing is thrown away by surprise. */
private fun askRemoveAudioTrack(asks: ShellAsks, vm: RhythmViewModel, id: Int) {
    if (vm.audioRecording.value?.track == id) asks.takeTrack = id else vm.removeAudioTrack(id)
}

@Composable
private fun DeleteTakeDialog(asks: ShellAsks, vm: RhythmViewModel) {
    val id = asks.takeTrack ?: return
    val close = { asks.takeTrack = null }
    // The question goes with its take: one that ended by itself leaves nothing to stop or keep.
    LaunchedEffect(id) { vm.audioRecording.first { it?.track != id }; close() }
    ScaledAlertDialog(
        onDismissRequest = close,
        modifier = Modifier.testTag("delete_take"),
        title = { Text(tr("Cette piste enregistre")) },
        text = { Text(tr("Ta prise est en cours. Tu peux l'arrêter et la garder, ou supprimer la piste avec elle.")) },
        confirmButton = {
            TextButton(onClick = { close(); if (vm.audioRecording.value?.track == id) vm.stopAudioRecording() }, modifier = Modifier.testTag("delete_take_keep")) { Text(tr("Arrêter et garder ma prise")) }
        },
        dismissButton = {
            TextButton(onClick = { close(); vm.removeAudioTrack(id) }, modifier = Modifier.testTag("delete_take_delete")) { Text(tr("Supprimer la piste"), color = Neon.RedText) }
            TextButton(onClick = close, modifier = Modifier.testTag("delete_take_cancel")) { Text(tr("Annuler")) }
        },
    )
}

/** What [ShellAsks] holds, shown or done over the studio. */
@Composable
private fun ShellAsksHost(asks: ShellAsks, rhythmVm: RhythmViewModel, libraryVm: com.pocketstudio.app.library.SoundLibraryViewModel, simple: Boolean, onAcid: Boolean, quiet: Boolean, toVoice: () -> Unit, toLibrary: () -> Unit, place: @Composable (@Composable () -> Unit) -> Unit) {
    LaunchedEffect(asks.voice) { if (asks.voice) { asks.voice = false; toVoice() } }
    LaunchedEffect(onAcid) { if (!onAcid) asks.acidThere = false }
    DeleteTakeDialog(asks, rhythmVm)
    asks.pad?.let { lane -> GuidePadSheet(lane, simple, rhythmVm, libraryVm, toLibrary = { asks.pad = null; toLibrary() }, close = { asks.pad = null }) }
    if (asks.acidThere && onAcid && !quiet) place {
        val close = { asks.acidThere = false }
        NoticeDialog(tr("L'Acid 303 est déjà là : voici sa page."), undoFavorite = false, lengthen = false, onClose = close, onUndoFavorite = close, onLengthen = close)
    }
}

/** Lot 40: a call (or another app) took the sound and the song stopped: said, until « Compris », once the studio is seen. */
@Composable
private fun SoundTakenNote(quiet: Boolean, generated: () -> Boolean, place: @Composable (@Composable () -> Unit) -> Unit) {
    var taken by rememberSaveable { mutableStateOf(false) }
    // Heard behind the call's own screen too: it is said on coming back.
    val window = androidx.compose.ui.platform.LocalWindowInfo.current
    val life = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(Unit) {
        com.pocketstudio.app.playback.PlaybackService.stops.collect {
            // The app's own players take the sound too: a sound of « Générer », or a file of « Mes exports », a window over
            // the studio (its player is the window's own: seen by the studio no longer holding the touch).
            val ours = generated() || (life.currentState.isAtLeast(Lifecycle.State.RESUMED) && !window.isWindowFocused)
            if (it == com.pocketstudio.app.playback.PlaybackService.SOUND_TAKEN && !ours) taken = true
        }
    }
    if (taken && !quiet) place {
        val close = { taken = false }
        NoticeDialog(tr("Un appel ou une autre appli a pris le son : la lecture s'est arrêtée."), undoFavorite = false, lengthen = false, onClose = close, onUndoFavorite = close, onLengthen = close)
    }
}

/** Lot 32: a demo of « Mes projets » that could not play says so, as « Apprendre » does, instead of its ▶ going quiet. */
@Composable
private fun DemoFailed(libraryVm: com.pocketstudio.app.library.SoundLibraryViewModel) {
    val packs by libraryVm.packs.collectAsStateWithLifecycle()
    val said = tr("Cette écoute n'a pas pu être préparée : réessaie dans un instant.")
    // One that failed earlier, elsewhere, is not this page's.
    var opened by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (libraryVm.packs.value.message?.contains(said) == true) libraryVm.dismissMessage()
        androidx.compose.runtime.withFrameNanos { }
        opened = true
    }
    if (!opened || packs.message?.contains(said) != true) return
    ScaledAlertDialog(
        onDismissRequest = libraryVm::dismissMessage,
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = libraryVm::dismissMessage, modifier = Modifier.testTag("projects_play_failed_ok")) { androidx.compose.material3.Text(tr("Compris")) }
        },
        text = { androidx.compose.material3.Text(said) },
        containerColor = Neon.Surface,
        modifier = Modifier.testTag("projects_play_failed"),
    )
}

/**
 * C18-rythme-383, N4 point 8: a sound asked for from a pad's sheet (Rythme's or the Guide's) that cannot be read or
 * placed was said on pages closed at that moment alone: it is said over the page one is on ([elsewhere]: a page that
 * writes it itself is open). The page's own line stays until it is left.
 */
@Composable
private fun SoundNotRead(libraryVm: com.pocketstudio.app.library.SoundLibraryViewModel, elsewhere: Boolean) {
    val packs by libraryVm.packs.collectAsStateWithLifecycle()
    val said = listOf(tr("Ce son n'a pas pu être lu."), tr("Un son est encore en train d'être posé ou enregistré : réessaie dans un instant."))
        .firstOrNull { packs.message?.contains(it) == true }
    var read by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(said) { if (said == null) read = null }
    // Read on the page that writes it: not said a second time as that page closes.
    LaunchedEffect(said, elsewhere) { if (elsewhere) read = said }
    if (said == null || elsewhere || read == said) return
    PadRefused(said) { read = said }
}

/** Why a pad did not take its sound, in a window of its own, over the sheet it was asked from. */
@Composable
private fun PadRefused(words: String, close: () -> Unit) {
    ScaledAlertDialog(
        onDismissRequest = close,
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = close, modifier = Modifier.testTag("pad_refused_ok")) { androidx.compose.material3.Text(tr("Compris")) }
        },
        text = { androidx.compose.material3.Text(words) },
        containerColor = Neon.Surface,
        modifier = Modifier.testTag("pad_refused"),
    )
}

/** C18-rythme-383: a pack deleted (or downloaded) since the Rythme tab was opened: the pads' sheet offers what is on the phone. */
@Composable
private fun PacksReadAgain(rhythmVm: RhythmViewModel, libraryVm: com.pocketstudio.app.library.SoundLibraryViewModel) {
    LaunchedEffect(Unit) { libraryVm.packs.map { it.installed }.distinctUntilChanged().drop(1).collect { rhythmVm.refreshPacks() } }
}

/** Lot 32: what the packs say, without the packs still waiting their turn: a wait is not a failure. */
internal fun withoutQueue(message: String?): String? {
    val queue = tr("Tout se télécharge en ce moment. Dans la file d'attente : %s.", "\u0000").split("\u0000")
    return message?.lines()?.filterNot { it.startsWith(queue[0]) && it.endsWith(queue[1]) }?.joinToString("\n")?.ifEmpty { null }
}

/** The mixer channel of the track worked on in [tab]: another track chosen in the same tab counts too (C18-rythme-431). */
@Composable
private fun WorkChannel(tab: AppTab, rhythmVm: RhythmViewModel, set: (Int) -> Unit) {
    val now by androidx.compose.runtime.rememberUpdatedState(set)
    LaunchedEffect(tab) {
        when (tab) {
            AppTab.Rythme -> now(0)
            AppTab.Acide -> now(com.pocketstudio.model.AutoTarget.ACID_CHANNEL)
            AppTab.Synthe -> rhythmVm.selectedTrack.collect { now(com.pocketstudio.model.InstrumentTrack.mixerChannel(it)) }
            else -> {}
        }
    }
}

/**
 * C18-rythme-455: the step of [slot]'s own line that is heard. [com.pocketstudio.app.rhythm.LiveUi.absoluteStep] counts from
 * the part's start, while a track that carries on (a cut, « Fill à la fin ») or was launched on its own started
 * elsewhere: its start in the live grid says where, in the transport's steps.
 */
private fun heardStep(rhythmVm: RhythmViewModel, live: com.pocketstudio.app.rhythm.LiveUi, slot: Int): Int {
    val engine = com.pocketstudio.engine.NativeEngine
    if (live.absoluteStep < 0 || !engine.isAvailable) return live.absoluteStep
    val start = rhythmVm.liveGrid.value?.slot(slot)?.start ?: return live.absoluteStep
    // The steps read with [live], on the transport's clock (a song started from a later part has its own).
    val now = if (live.songStep >= 0) live.songStep + engine.transportStep() - engine.songStep() else live.absoluteStep + engine.transportStep() - engine.absoluteStep()
    return (now - start).takeIf { it >= 0 } ?: live.absoluteStep
}

/** V1-150: « le pad 5 (Clap) », the pad's number said once in every language. */
private fun padInWords(project: Project, lane: Int, le: Boolean): String {
    val name = com.pocketstudio.model.DefaultNames.besideItsNumber(com.pocketstudio.app.rhythm.padName(project, lane), lane)
    return if (le) tr("le pad %1\$d (%2\$s)", lane + 1, name) else tr("pad %1\$d (%2\$s)", lane + 1, name)
}

/**
 * C18-remix-172: a piece just put on live pad [pad] is known by the sound the pad was given and the bounds it was cut
 * at, as the workshop notes it: written once the sound is there, never for one refused.
 */
private fun notePieceOnPad(rhythmVm: RhythmViewModel, sel: com.pocketstudio.app.remix.StemSelection, pad: Int) {
    rhythmVm.viewModelScope.launch {
        if (rhythmVm.sampleTask.first { it !is com.pocketstudio.app.rhythm.SampleTask.Busy } is com.pocketstudio.app.rhythm.SampleTask.Failed) return@launch
        val file = rhythmVm.project.value.live.at(pad)?.file ?: return@launch
        val use = com.pocketstudio.model.PieceUse(com.pocketstudio.model.PieceUse.PAD, pad = pad).of(file, listOf(sel.startFrame, sel.endFrame))
        rhythmVm.stemBoard.cutShelf()?.use(sel.setId, sel.stem, sel.startFrame, sel.endFrame, use)
    }
}

/** C18-live-119: Pad Live left: the take of what is played ends and waits in its window, as ● would do, and the Live's own too. */
private fun leavePadLive(rhythmVm: RhythmViewModel) {
    rhythmVm.padLive.played.endForCut()
    rhythmVm.leaveLiveEndingTake()
}

/**
 * C18T-76B, V1-150: the name a sound of the library takes on a pad: one of the app's shows in the interface's language
 * ([com.pocketstudio.app.library.asPlaced]), one of the user's keeps its own.
 */
private fun libraryName(option: com.pocketstudio.app.library.SoundOption): String = option.asPlaced().name.substringBefore(" · ")

/** A pad's sheet asked for by the Guide, over the page one is on (as RhythmScreen shows it over the grid). */
@Composable
private fun GuidePadSheet(lane: Int, simple: Boolean, rhythmVm: RhythmViewModel, libraryVm: com.pocketstudio.app.library.SoundLibraryViewModel, toLibrary: () -> Unit, close: () -> Unit) {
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

/** « Apprendre mes pads » ends with its page: left on, every key was learnt and none played. The pads learnt before stay. */
@Composable
private fun EndPadLearning(onPage: Boolean, midiVm: com.pocketstudio.app.midi.MidiViewModel) {
    LaunchedEffect(onPage) { if (!onPage && midiVm.state.value.learningPads != null) midiVm.learnPads(false) }
}

/** The Live's and Pad Live's top row (Retour, ▶, ■): the notice's card starts under it. */
private val STAGE_TOP_ROW = 56.dp

/**
 * The app's notice (a sentence, « Compris », and at most one fix: undo a favourite, lengthen the song).
 * Remix v37.4, n° 2: a card in the app's own window, just above the thumb's bar (AppRoot gives it that place), never a
 * window laid over the bars: ▶ and the tabs stay seen and touchable while it shows; « Compris » or Retour closes it.
 */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
internal fun NoticeDialog(
    text: String,
    undoFavorite: Boolean,
    lengthen: Boolean,
    onClose: () -> Unit,
    onUndoFavorite: () -> Unit,
    onLengthen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    androidx.activity.compose.BackHandler(onBack = onClose)
    androidx.compose.material3.Surface(
        modifier = modifier.fillMaxWidth().windowInsetsPadding(SIDE_INSETS).padding(horizontal = 12.dp, vertical = 8.dp).testTag("notice"),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp), color = Neon.SurfaceHigh, shadowElevation = 6.dp,
    ) {
        Column(Modifier.padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 4.dp)) {
            // Coquille4 (ScreenScanTest census): the notice's sentence says what « Allonger le morceau » is for.
            // Tour 11, mo30-Remix: at a big font on a phone lying down the sentence scrolls instead of being cut.
            val about = if (lengthen) Modifier.semantics(properties = { set(com.pocketstudio.ui.HelpAbout, listOf("notice_lengthen")) }) else Modifier
            Text(
                text, style = MaterialTheme.typography.bodyMedium, color = Neon.TextPrimary,
                modifier = about.padding(end = 8.dp).heightIn(max = 160.dp).verticalScroll(androidx.compose.foundation.rememberScrollState()),
            )
            androidx.compose.foundation.layout.FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                // On the card's grey the accent's words read at 3.6:1 only: the fix is a filled button, « Compris » white words.
                val fix = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Neon.Cyan, contentColor = Neon.OnAccent)
                val plain = androidx.compose.material3.ButtonDefaults.textButtonColors(contentColor = Neon.TextPrimary)
                val tight = androidx.compose.material3.ButtonDefaults.TextButtonContentPadding
                if (undoFavorite) androidx.compose.material3.Button(onClick = onUndoFavorite, colors = fix, contentPadding = tight, modifier = Modifier.testTag("favorite_undo")) { Text(tr("Annuler")) }
                // Tour 6, seat B a (A6): the song past the project's end: the fix offered in the same card.
                else if (lengthen) androidx.compose.material3.Button(onClick = onLengthen, colors = fix, contentPadding = tight, modifier = Modifier.testTag("notice_lengthen")) { Text(tr("Allonger le morceau")) }
                TextButton(onClick = onClose, colors = plain, modifier = Modifier.testTag("notice_close")) { Text(tr("Compris")) }
            }
        }
    }
}

/**
 * Remix v37.4, n° 3: « Quand je quitte puis rouvre le studio, Sons › Remix me ramène à l'accueil du Remix. » [visit]
 * counts the studio's visits (one more each time it goes home); the Remix page keys its saved state on what this
 * returns, and a new visit forgets the board and the cut left open on the last one.
 */
@Composable
internal fun remixVisit(visit: Int, board: com.pocketstudio.app.remix.StemBoardActions): Int {
    // The visit the Remix page was last drawn for, saved with the page (so it outlives the studio leaving the screen).
    val drawnFor = rememberSaveable { intArrayOf(visit) }
    if (drawnFor[0] != visit) {
        drawnFor[0] = visit
        // Before the page reads it (in the same composition, under the new key): nothing open from the last visit.
        com.pocketstudio.app.remix.CutVisits.keepOpen(board, board = false, cut = false)
        com.pocketstudio.app.remix.CutVisits.dropBoardView(board)
    }
    return visit
}

/** COQUILLE-6, SEA-42 (Pro): « Morceaux » in the thumb's bar, drawn as its other buttons (ThumbBar's ThumbButton). */
@Composable
internal fun ThumbProjectsButton(onClick: () -> Unit) {
    val description = tr("Mes projets")
    androidx.compose.foundation.layout.Column(
        Modifier.widthIn(min = 56.dp).heightIn(min = 48.dp)
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
            .clickable(role = androidx.compose.ui.semantics.Role.Button, onClick = onClick)
            .semantics { contentDescription = description }
            .padding(horizontal = 4.dp)
            .testTag("thumb_projects"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(Icons.Filled.FolderOpen, contentDescription = null, tint = Neon.TextPrimary, modifier = Modifier.size(22.dp))
        com.pocketstudio.ui.WholeWordsText(
            tr("Morceaux"), style = androidx.compose.ui.text.TextStyle(fontSize = 11.sp, lineHeight = 12.sp), color = Neon.TextSecondary,
            maxLines = 1, minScale = 0.5f, textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
    }
}

/** COQUILLE-6, DIALOG-90: the name typed for a kept sound is taken: the same name replaces that sound, another keeps it apart. */
@Composable
internal fun KeptNameClashDialog(c: RhythmViewModel.KeptNameClash, resolve: (String) -> Unit, close: () -> Unit) {
    var typed by remember(c) { mutableStateOf(c.name) }
    val same = com.pocketstudio.model.Favorites.cleanName(typed) == c.name
    ScaledAlertDialog(
        onDismissRequest = close,
        title = { Text(tr("Un son gardé s'appelle déjà « %s »", c.name)) },
        text = { com.pocketstudio.app.sounds.KeptNameField(typed, { typed = it }, "kept_clash") },
        confirmButton = {
            TextButton(onClick = { resolve(typed) }, enabled = com.pocketstudio.model.Favorites.cleanName(typed) != null,
                modifier = Modifier.testTag("kept_clash_ok")) { Text(if (same) tr("Remplacer") else tr("Garder")) }
        },
        dismissButton = { TextButton(onClick = close, modifier = Modifier.testTag("kept_clash_cancel")) { Text(tr("Annuler")) } },
        modifier = Modifier.testTag("kept_clash"),
    )
}

/** F01, SEA-83: the studio's fields; Retour while one has the focus (the keyboard up) only lets it go. */
@Composable
internal fun typingBack(): Modifier {
    var typing by remember { mutableStateOf(false) }
    val parking = remember { androidx.compose.ui.focus.FocusRequester() }
    val keyboard = androidx.compose.ui.platform.LocalSoftwareKeyboardController.current
    // Registered after the studio's own Retour (home, the tutorial's panel, the Guide): it goes first. The focus is parked
    // on the studio itself (cleared, the window would hand it back to the first field out of touch mode).
    androidx.activity.compose.BackHandler(enabled = typing) { keyboard?.hide(); runCatching { parking.requestFocus() } }
    return Modifier.onFocusChanged { typing = it.hasFocus && !it.isFocused }.focusRequester(parking).focusTarget()
}

/**
 * F01 (GRILLE-PAD): the pad the drum grid turns to at a tutorial step's start, from the step's place ([place], where
 * « Je le fais » goes) and the pad its check names ([stepPad]).
 */
internal fun tutoGridPad(place: com.pocketstudio.app.tuto.TutoGo?, stepPad: Int?): Int? =
    // The place's pad is the dotted cells' (or the roll's own role: a clap roll on the clap, not the snare).
    place?.pad ?: stepPad

/**
 * F01 (TUTOB-31): the names the tutorial's kit puts on its pads, from [sounds] (pad -> pack id, sound): (pack id,
 * name, sound) per pad.
 */
internal fun tutoKitNamed(
    target: com.pocketstudio.model.tuto.TutoTarget,
    sounds: Map<Int, Pair<String, com.pocketstudio.model.PackSound>>,
): Map<Int, Triple<String, String, com.pocketstudio.model.PackSound>> =
    // The pads carry the style's name, the one the card offers (« Mettre les sons du kit Techno »), not each pack's.
    sounds.mapValues { (_, v) -> Triple(v.first, target.style.name, v.second) }

/**
 * Tour 11, F131-cov: whether the Sons tab's « Notes » view takes Back. Whatever lies over it (the timeline, the Guide,
 * a lit spot, the « ? » labels) closes first; only then does Back leave the notes.
 */
/**
 * SEA-80 (« Quand je touche Continuer, je reviens sur la piste et la vue où j'étais »): back from the
 * home screen to the project left for it ([leftFor] is its id), the tab the user was on ([current]);
 * else (the app just started, another project) the project opens as a start does (OpeningTab).
 */
internal fun continueTab(current: AppTab, leftFor: String?, projectId: String?, p: Project): AppTab =
    // The Live tab needs its own setup (where it was opened from): Continuer opens the start tab instead.
    if (leftFor != null && leftFor == projectId && current != AppTab.Live) current else OpeningTab.of(p)

internal fun synthBackOn(showTimeline: Boolean, guideOpen: Boolean, guideSpot: List<String>?, helpLabels: Boolean): Boolean =
    !showTimeline && !guideOpen && guideSpot == null && !helpLabels

/**
 * What the top bar's ● says it records on [tab] (audit ultra round 1, n° 30): the microphone, or « ask »
 * (round 2, n° 21: on Rythme, the Clavier and the 303 too, the microphone among the choices).
 */
@Suppress("UNUSED_PARAMETER")
private fun recordLabelOf(tab: AppTab, mic: Boolean, recording: Boolean): String =
    com.pocketstudio.app.record.recordLabelFor(null, mic, recording)

/** What the top bar's ● records on [tab] (outside the Audio tab, where it is the microphone's). */
fun takeSourceOf(tab: AppTab): com.pocketstudio.app.record.TakeSource = when (tab) {
    AppTab.Synthe -> com.pocketstudio.app.record.TakeSource.KEYS
    AppTab.Acide -> com.pocketstudio.app.record.TakeSource.ACID
    else -> com.pocketstudio.app.record.TakeSource.PADS
}

enum class AppTab(val icon: ImageVector) {
    Rythme(Icons.Filled.GridView),
    Acide(Icons.Filled.GraphicEq),
    Synthe(Icons.Filled.Piano),
    Mixeur(Icons.Filled.Equalizer),
    Audio(Icons.Filled.Mic),
    Morceau(Icons.Filled.QueueMusic),
    Outils(Icons.Filled.Tune),
    /** Phase 36: the Live page, a space of its own (out of the creation path). */
    Live(Icons.Filled.Apps),
    /** Phase 36, Mode simple: « Envoyer », the « Fini ? » page (checks, Partager, WAV). */
    Envoyer(Icons.Filled.Share);

    /** The screen's name in the interface's language (the spaces and the Mode simple's tabs have their own: [Space], [SimpleTab]). */
    val label: String get() = when (this) {
        Rythme -> tr("Rythme")
        Acide -> tr("Acid 303")
        Synthe -> tr("Synthé")
        Mixeur -> tr("Mixeur")
        Audio -> tr("Audio")
        Morceau -> tr("Morceau")
        Outils -> tr("Outils")
        Live -> tr("Live")
        Envoyer -> tr("Partager")
    }
}

internal enum class ToolPage {
    // Help first: where a lost beginner looks.
    Aide, Reglages, Recette, Midi, Fond, Latence, Son;

    val label: String get() = when (this) {
        Aide -> tr("Aide")
        Reglages -> tr("Réglages")
        Recette -> tr("Recette")
        Midi -> "MIDI"
        Fond -> tr("Lecture en arrière-plan")
        Latence -> tr("Latence")
        Son -> tr("Son de test")
    }

    companion object {
        /** Outils opens on Aide the first time, then on the page last chosen ([saved]: its name). */
        fun initial(saved: String?): ToolPage = entries.firstOrNull { it.name == saved } ?: Aide

        private const val PREFS = "tools"
        private const val KEY = "page"

        fun load(context: android.content.Context): ToolPage =
            initial(context.getSharedPreferences(PREFS, android.content.Context.MODE_PRIVATE).getString(KEY, null))

        fun save(context: android.content.Context, page: ToolPage) =
            context.getSharedPreferences(PREFS, android.content.Context.MODE_PRIVATE).edit().putString(KEY, page.name).apply()
    }
}

/**
 * Ways to start a new project (Mes projets › Nouveau projet), by group, besides the guided song
 * and the assistant's styles made whole in one touch (shown by the page itself).
 */
internal val PROJECT_STARTERS: List<Pair<ProjectStarter, () -> Project>> = listOf(
    ProjectStarter("Rythme de départ", "Un rythme et une ligne d'acide prêts à tourner.", "starter", StarterGroup.Style) to { RhythmViewModel.starterProject("") },
) + com.pocketstudio.model.Demos.ALL.mapIndexed { i, (title, description, build) ->
    ProjectStarter(title.removePrefix("Démo · "), description, "demo_$i", StarterGroup.Demo) to build
} + listOf(
    ProjectStarter("Projet vide", "Tout est vierge : à toi de jouer.", "empty", StarterGroup.Empty) to { Project(name = "") },
)

private tailrec fun android.content.Context.findActivity(): androidx.activity.ComponentActivity? = when (this) {
    is androidx.activity.ComponentActivity -> this
    is android.content.ContextWrapper -> baseContext.findActivity()
    else -> null
}

/** Tour 12, S-g10: from this window height (dp) up, the notes' grid leaves the thumb's bar where it is (an upright tablet). */
internal const val NOTES_KEEP_THUMB_BAR_DP = 900

/** Le Guide opens by itself: the song just made, back after a day, the old « missions ». Apart from [AppRoot], too big for more. */
@Composable
private fun GuideOpensByItself(rhythmVm: RhythmViewModel, open: () -> Unit) {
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
private fun guidePanelActions(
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

@Composable
fun AppRoot() {
    val context = LocalContext.current
    // The app's own ViewModels outlive a change of project (AppViewModels); the others are the project's.
    val mainVm: MainViewModel = com.pocketstudio.app.projects.appViewModel()
    val studioVm: StudioViewModel = viewModel()
    val latencyVm: LatencyViewModel = viewModel()
    val recetteVm: RecetteViewModel = com.pocketstudio.app.projects.appViewModel()
    val midiVm: MidiViewModel = com.pocketstudio.app.projects.appViewModel()
    val rhythmVm: RhythmViewModel = viewModel()
    // The screens ran a moment on the project opened: it did not crash the app as it opened (ProjectOpening).
    com.pocketstudio.app.rhythm.ProjectOpening.SettledOnceShown(rhythmVm)
    // Phase 39: the controller's first eight knobs follow the screen shown.
    val knobsVm: com.pocketstudio.app.midi.KnobsViewModel = viewModel()
    remember(knobsVm, rhythmVm) { knobsVm.attach(com.pocketstudio.app.midi.rhythmKnobHost(rhythmVm)) }
    val remixVm: RemixViewModel = com.pocketstudio.app.projects.appViewModel()
    val generateVm: com.pocketstudio.app.generate.GenerateViewModel = com.pocketstudio.app.projects.appViewModel()
    val libraryVm: com.pocketstudio.app.library.SoundLibraryViewModel = viewModel()
    // « Signaler un bug »: opened from Plus, the Mode simple's ⋯, a long press on « ? » and the crash banner.
    val bugVm: com.pocketstudio.app.report.BugReportViewModel = viewModel()
    val reportBug: (String) -> Unit = { from -> bugVm.request(from) }
    // The demos of « Nouveau projet » are rendered on a private engine described by the open project's own sync.
    DisposableEffect(libraryVm, rhythmVm) {
        libraryVm.demoSync = { p -> rhythmVm.syncEngine(p) }
        onDispose { libraryVm.demoSync = null }
    }
    val tabStates = androidx.compose.runtime.saveable.rememberSaveableStateHolder()
    // Phase 36: the Mode simple (four tabs) or the five spaces; only how the project is shown.
    val navSettings by SettingsStore.state.collectAsStateWithLifecycle()
    val simple = navSettings.simpleMode
    // The screen shown. A project with a song opens on it (Structure, Mon morceau), else on the drums
    // (OpeningTab, both modes). The state outlives the rebuild another project brings: [tabFor] says
    // whose screen it is, [tabAsked] that the way that opened the next project chose its screen.
    var tab by rememberSaveable { mutableStateOf(OpeningTab.of(rhythmVm.project.value)) }
    var mixRetaps by remember { mutableIntStateOf(0) }
    var tabFor by rememberSaveable(key = "tab_for") { mutableStateOf<String?>(rhythmVm.projectId) }
    var tabAsked by rememberSaveable(key = "tab_asked") { mutableStateOf(false) }
    // SEA-80: the project the user left for the home screen (« Accueil », Retour); « Continuer » keeps its tab.
    var shownFor by rememberSaveable(key = "shown_for") { mutableStateOf<String?>(null) }
    remember(rhythmVm.projectId) {
        if (tabFor != rhythmVm.projectId) {
            tab = OpeningTab.afterRebuild(tab, tabFor, rhythmVm.projectId, tabAsked, rhythmVm.project.value)
            tabFor = rhythmVm.projectId
            tabAsked = false
        }
    }
    // Where the navigation was left: the Sons space opens on its last editor, Structure on its last view.
    val navPrefs = remember { NavPrefs(context) }
    var lastSons by rememberSaveable { mutableStateOf(navPrefs.lastSons) }
    var partsView by rememberSaveable { mutableStateOf(navPrefs.partsView) }
    // SEA-03: the part a « copy » made and the part it was copied from, so the message names that one
    // (Project.copyOf finds the first identical part, which may be another one with the same music).
    var copyTarget by rememberSaveable { mutableStateOf(-1) }
    var copySource by rememberSaveable { mutableStateOf(-1) }
    LaunchedEffect(tab) {
        // A touch that just changed the screen: its double tap's second touch is not for the new one.
        DoubleTouchGuard.screenChanged(android.os.SystemClock.uptimeMillis())
        if (tab in SONS_TABS) { lastSons = tab; navPrefs.lastSons = tab }
    }
    // Switching modes keeps the screen when the other mode has it (nothing in the project changes).
    LaunchedEffect(simple) {
        if (simple && SimpleTab.of(tab) == null && tab != AppTab.Live && tab != AppTab.Outils && tab != AppTab.Acide && tab != AppTab.Audio) tab = AppTab.Morceau
        if (!simple && tab == AppTab.Envoyer) tab = AppTab.Morceau
    }
    // « ? qui étiquette l'écran », and where each main control is for it and for the Guide.
    var helpLabels by rememberSaveable { mutableStateOf(false) }
    val spots = remember { com.pocketstudio.app.learn.SpotRegistry() }
    // Le Guide's panel (G2), opened by itself on a song just made (G5: « Ton morceau est prêt » is its first card).
    val guideOpenState = rememberSaveable(key = "guide_open") { mutableStateOf(false) }
    var guideOpen by guideOpenState
    // Tour 6, N1 (seat D c #55): « Ouvrir le Guide de mon morceau » touched during a tutorial: the Guide's panel shows in
    // the tutorial's place until it is folded (it only changed the tab, no Guide came).
    var guideOverTuto by rememberSaveable(key = "guide_over_tuto") { mutableStateOf(false) }
    // G5: the next song the assistant makes is « Mon premier morceau » (the welcome's guided song).
    var firstSongNext by rememberSaveable(key = "first_song_next") { mutableStateOf(false) }
    GuideOpensByItself(rhythmVm) { guideOpen = true }
    // « Ce qui joue »: -2 closed, -1 the whole song, else a scene; [overviewCh]: one track's (-1: all).
    var overviewScene by rememberSaveable { mutableStateOf(-2) }
    var overviewCh by rememberSaveable { mutableStateOf(-1) }
    // Where « Ce qui joue » sent the user in the mixer (a lane, the master, the buses).
    var mixerFocus by remember { mutableStateOf<com.pocketstudio.app.mixer.Where?>(null) }
    // « Voir le potard » from an automation lane: the 303 knob to show on the Acide tab.
    var acidFocus by remember { mutableStateOf<Int?>(null) }
    // The track being worked on (the last of Rythme, Acide, Synthé visited): « Automatiser un
    // réglage » starts on it.
    var workChannel by rememberSaveable { mutableStateOf(-1) }
    WorkChannel(tab, rhythmVm) { workChannel = it }
    var showProjects by rememberSaveable { mutableStateOf(false) }
    // Tour 7, lot 3, D6: « Mes fichiers » from the Plus page (and the Mode simple's ⋮), in both modes.
    var showMyFiles by rememberSaveable { mutableStateOf(false) }
    // « Mes projets » opened on « Nouveau projet » alone (« Nouveau morceau » of « Que veux-tu faire ? »).
    var projectsNewOnly by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(showProjects) { if (!showProjects) projectsNewOnly = false }
    // « Que veux-tu faire ? » at each start of the app (not at the first: the welcome asks), kept
    // through rotations and the rebuild that opening a project does (see LaunchRule).
    val launch = com.pocketstudio.app.onboarding.rememberLaunchGate(firstLaunch = !SettingsStore.state.value.guideSeen)
    // A long press on the project's name in the top bar: rename it there.
    var renamingProject by rememberSaveable { mutableStateOf(false) }
    // A touch on the tempo (under the top bar, or on Rythme): the tempo sheet.
    var tempoSheetOpen by rememberSaveable { mutableStateOf(false) }
    // ⤴ « Prêt à partager ? » (top bar, Mes projets, the steps, « Ton morceau est prêt »): the
    // checks, the name and M4A or WAV; then the export's progress and Android's share sheet.
    val sharePrefs = remember { com.pocketstudio.app.export.SharePrefs(context) }
    // Tour 6, seat A c (gesture 13): Pro's files keep the format chosen on the share page (M4A or WAV), never WAV by
    // themselves; a FLAC chosen in Pro stays (fresh review of coquille3: the share page offers no FLAC).
    val carryShareFormat = {
        if (rhythmVm.export.value.format != com.pocketstudio.app.rhythm.ExportFormat.Flac) rhythmVm.setExportFormat(sharePrefs.format)
    }
    var showShare by rememberSaveable { mutableStateOf(false) }
    var showVideo by rememberSaveable { mutableStateOf(false) }
    // « Changer un son »: the sounds of an instrument track in a sheet (null: closed).
    var soundChooserTrack by rememberSaveable { mutableStateOf<Int?>(null) }
    // G3: a track's sheet (its Guide key) and an instrument track's layers editor.
    val trackSheetKeyState = rememberSaveable { mutableStateOf<String?>(null) }
    var trackSheetKey by trackSheetKeyState
    var layersTrack by rememberSaveable { mutableStateOf<Int?>(null) }
    var songChordsOpen by rememberSaveable { mutableStateOf(false) }
    val shareSong: () -> Unit = { showShare = true }
    // « Sauvegarder le morceau en .zip », from « Prêt à partager ? » and from Mes projets › ⋯: one sender (T5-ZIP).
    val zipSender = com.pocketstudio.app.export.rememberProjectZipSender(rhythmVm)
    val projectsVm: ProjectsViewModel = viewModel()
    val pickProjectZip = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) projectsVm.importZip(uri)
    }
    val openScope = rememberCoroutineScope()
    // Owner (2026-10-29): the home screen (« Que veux-tu faire ? », its Remix card) is always one step
    // away from a project: « Accueil » in the menus, « ← » of « Mes projets », and the system's Retour.
    // The music stops (the home screen plays nothing) and the project is saved on the way.
    // Remix v37.4, n° 3: one more visit of the studio each time it goes home (see [remixVisit]).
    var studioVisit by rememberSaveable { mutableIntStateOf(0) }
    // T17: the screens Retour gives back, one by one, before home.
    val trail = rememberReturnTrail(rhythmVm)
    val shareStudio: () -> Unit = { trail.sharedFromProjects = false; shareSong() }
    // Off the studio's screens: what plays stops, a take is kept, the song is saved; a short message says it.
    val stopAndSave: suspend (Boolean) -> Boolean = { wasPlaying ->
        rhythmVm.keepTake()  // a microphone take in progress lands on its track first
        rhythmVm.stop()
        rhythmVm.flushNow()
        // T12-01: an export or a share made elsewhere goes on behind the home screen: said too, in the same message.
        val exporting = com.pocketstudio.app.export.ExportRun.state.value != null
        if (wasPlaying || exporting) {
            val saved = rhythmVm.session.lastSaveError.value == null && !rhythmVm.session.unsaved.value
            // (On the main thread whatever thread the save came back on: a toast needs its looper.)
            android.os.Handler(android.os.Looper.getMainLooper()).post { Toast.makeText(context, saidForHome(wasPlaying, saved, exporting), Toast.LENGTH_LONG).show() }
        }
        exporting
    }
    val goHome: () -> Unit = {
        trail.clear()
        studioVisit++
        showProjects = false
        projectsNewOnly = false
        // Tour 6, N16 (seat C b #40: « l'Accueil, et la musique s'arrête sans le dire »): the music that was playing
        // stops here; a short message says so, and that the song is saved, once it is.
        val wasPlaying = rhythmVm.transport.value.playing
        shownFor = rhythmVm.projectId  // SEA-80: « Continuer » comes back to this tab
        launch.ask()
        val left = rhythmVm.projectId
        openScope.launch {
            val exporting = stopAndSave(wasPlaying)
            projectsVm.listReadAfterPadLive(rhythmVm)
            // T17-59: after Pad Live, « Continuer » is the last song worked on (Pad Live has its own card).
            // Not once something else was touched there while it saved (Pad Live again, « Mes projets »).
            if (!exporting && launch.open && !showProjects && rhythmVm.projectId == left) songAfterPadLive(context, rhythmVm, projectsVm)?.let { trail.openSong(it) }
        }
    }
    // The studio's last Retour (registered before every other, so any sheet, page or panel open
    // closes first): the project, then the home screen, then out of the app (from there). Whether it
    // applies is set further down, once every window over the studio is known ([homeBackOn]).
    val homeBack = remember { mutableStateOf(false) }
    val homeBackDo = remember { mutableStateOf(goHome) }
    androidx.activity.compose.BackHandler(enabled = homeBack.value) { homeBackDo.value() }
    // Another project: save this one, remember the choice, then rebuild every screen on it.
    // [deleteAfter]: the project left goes to the trash once the next one is open (the open
    // project itself deleted from « Mes projets », which then stays on screen).
    // Testers (lot « tuto 3 »): while another project opens (the activity is rebuilt on it), a plain background
    // rather than the project left behind (« Guide · Étape 7/18 », 120 BPM, a moment before the tutorial's own).
    var switching by remember { mutableStateOf(false) }
    // Control seat A b-5 (P5): the open project touched in « Mes projets » comes back as « Continuer » brings it, Pad Live too.
    var resumedFromProjects by remember { mutableStateOf(false) }
    LaunchedEffect(switching) { if (switching) { kotlinx.coroutines.delay(SWITCH_COVER_MS); switching = false } }
    val switchProject: (String, String?) -> Unit = { id, deleteAfter ->
        // On the main thread whatever the scope's dispatcher: Activity.recreate() and the Toast need it
        // (emulator CI 42814112044: a test's effect context resumed this after flushNow on a worker).
        openScope.launch(kotlinx.coroutines.Dispatchers.Main.immediate) {
            rhythmVm.keepTake()  // a microphone take in progress lands on its track first
            rhythmVm.flushNow()
            // Not saved (a full phone): stay here rather than reopen this project without its latest edits.
            val failed = rhythmVm.session.lastSaveError.value
            if (failed != null) {
                Toast.makeText(context, notSavedText(failed), Toast.LENGTH_LONG).show()
                switching = false
                tabAsked = false
                return@launch
            }
            switching = true
            showProjects = deleteAfter != null  // remembered across the rebuild
            projectsNewOnly = false
            launch.settled()  // the project opened is the choice: its screens never go back to « Que veux-tu faire ? »
            CurrentProject.set(context, id)
            deleteAfter?.let { CurrentProject.deleteLater(context, it) }
            AppLog.add("Ouverture d'un autre projet")
            context.findActivity()?.let { activity ->
                activity.viewModelStore.clear()
                activity.recreate()
            }
        }
    }
    val openProject: (String) -> Unit = { id -> switchProject(id, null) }
    // The sound library, for the selected drum pad or for a live pad (libraryLive >= 0).
    var showLibrary by rememberSaveable { mutableStateOf(false) }
    var libraryLive by rememberSaveable { mutableIntStateOf(-1) }
    // Lot 4a: a live pad's « Ma bibliothèque » opens the browser on the user's own sounds.
    var libraryMine by rememberSaveable { mutableStateOf(false) }
    // Lot 4b: ... or for an empty cell of the Live grid (« key|scene »).
    var libraryCell by rememberSaveable { mutableStateOf<String?>(null) }
    // ... or for the selected instrument track's sampled sound.
    var libraryTrack by rememberSaveable { mutableStateOf(false) }
    // Audit ultra round 1, n° 3: « Découper « Boys » » touched in the library: that song's cut screen (the Remix opens on it).
    var libraryCutAsk by rememberSaveable { mutableStateOf<String?>(null) }
    // Audit ultra round 2, zone 1, n° 6: opened from ⋮ › « Bibliothèque de sons » (its own name), not as a pad's « Changer le son ».
    var libraryFromMenu by rememberSaveable { mutableStateOf(false) }
    // Lot C10 (LP-29): an empty live pad's « + » (and a pad's « Changer le son ») in Pad Live: a small chooser of
    // sounds to hear over Pad Live, the whole library one touch further (-1: closed).
    var livePick by rememberSaveable { mutableIntStateOf(-1) }
    // T17-20: the live pad whose « Changer le son » led to the library: left without a sound, that chooser comes back.
    var libraryPad by rememberSaveable { mutableIntStateOf(-1) }
    val asks = remember { ShellAsks() }
    if (livePick >= 0) {
        val pickPad = livePick
        LivePadSoundPick(
            pickPad, rhythmVm, libraryVm,
            close = { libraryVm.closed(); livePick = -1 },
            voice = { libraryVm.closed(); livePick = -1; asks.voice = true },
            more = { libraryVm.closed(); livePick = -1; libraryLive = pickPad; libraryPad = pickPad; libraryMine = false; showLibrary = true },
        )
    }
    if (showLibrary) {
        val packsUi by libraryVm.packs.collectAsStateWithLifecycle()
        val previewing by libraryVm.playing.collectAsStateWithLifecycle()
        val libTransport by rhythmVm.transport.collectAsStateWithLifecycle()
        val lane = libTransport.selectedPad
        val mySounds by libraryVm.mySounds.collectAsStateWithLifecycle()
        val soundRecents by libraryVm.recents.collectAsStateWithLifecycle()
        val soundFavorites by libraryVm.favorites.collectAsStateWithLifecycle()
        LaunchedEffect(Unit) {
            libraryVm.dismissMessage()
            libraryVm.refreshPacks()
            libraryVm.refreshMine()
        }
        val sizes by androidx.compose.runtime.produceState(emptyMap<String, Long>(), packsUi.installed) {
            val read = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                packsUi.installed.associate { it.id to com.pocketstudio.app.library.PackStore.bytesOnDisk(context, it.id) }
            }
            // Lot coquille4: kept on the main thread (the motif of « Mes fichiers »).
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) { value = read }
        }
        // A sound still loading when the library closed lands nowhere (libraryVm.closed()).
        val close = { libraryVm.closed(); showLibrary = false; libraryLive = -1; libraryTrack = false; libraryMine = false; libraryCell = null; libraryFromMenu = false; libraryPad = -1 }
        val backFromLibrary = { val pad = libraryPad; close(); livePick = pad }
        val live = libraryLive
        val cell = com.pocketstudio.app.live.LiveCell.read(libraryCell)
        val forTrack = libraryTrack
        val libProject by rhythmVm.project.collectAsStateWithLifecycle()
        val libTrack by rhythmVm.selectedTrack.collectAsStateWithLifecycle()
        // Remix audit 1215, X2: the workshop's pieces first, put where the library was opened for.
        val board = rhythmVm.stemBoard
        val libraryPieces = com.pocketstudio.app.remix.rememberPiecesFolder(board, "library") { sel, piece ->
            val name = piece.name.ifBlank { tr("Bout") }
            board.pieceSound(sel, ready = { pcm, bpm ->
                val placed = when {
                    cell != null -> rhythmVm.placeInCell(cell.key, cell.scene, pcm, name, bpm, false)
                    forTrack -> rhythmVm.useAsTrackSound(pcm, name)
                    live >= 0 -> rhythmVm.placeOnLivePad(live, pcm, name, bpm, false)
                    else -> rhythmVm.placeOnPad(pcm, name)
                }
                // Where it serves, as the workshop says it (a beat pad is not one of the places it names).
                val use = when {
                    cell != null -> com.pocketstudio.model.PieceUse(com.pocketstudio.model.PieceUse.LIVE)
                    forTrack -> com.pocketstudio.model.PieceUse(com.pocketstudio.model.PieceUse.TRACK)
                    else -> null
                }
                if (placed) {
                    use?.let { board.cutShelf()?.use(sel.setId, sel.stem, sel.startFrame, sel.endFrame, it) }
                    if (cell == null && !forTrack && live >= 0) notePieceOnPad(rhythmVm, sel, live)
                    close()
                } else libraryVm.notice(tr("Un son est encore en train d'être posé ou enregistré : réessaie dans un instant."))
            }, failed = libraryVm::notice)
        }
        ScaledDialog(
            onDismissRequest = backFromLibrary,
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        ) {
            androidx.compose.material3.Surface(color = Neon.Background, modifier = Modifier.fillMaxSize()) {
                Column(Modifier.fillMaxSize()) {
                // T17-75: « Ma bibliothèque » shows first the sounds kept from the synth and the acid, which live apart.
                if (libraryFromMenu && libraryMine) {
                    KeptSynthSounds(rhythmVm, com.pocketstudio.model.DefaultNames.shown(libProject.track(libTrack).name), done = close)
                }
                Box(Modifier.fillMaxWidth().weight(1f)) {
                com.pocketstudio.app.library.LibraryScreen(
                    com.pocketstudio.app.library.LibraryUi(
                        packsUi, previewing,
                        target = when {
                            forTrack -> tr("la piste « %s »", com.pocketstudio.model.DefaultNames.shown(libProject.track(libTrack).name))
                            cell != null -> tr("la brique %s", com.pocketstudio.model.Scene.NAMES.getOrElse(cell.scene) { "?" })
                            live >= 0 -> com.pocketstudio.app.padlive.libraryTarget(live)
                            // The sound on the pad now (« Kick de ma voix »), as the pad and the grid name it.
                            else -> padInWords(libProject, lane, le = true)
                        },
                        startKind = if (forTrack) "808" else if (live >= 0 || cell != null) "stab" else padKind(lane),
                        sizes = sizes,
                        songPlaying = libTransport.playing,
                        styleId = com.pocketstudio.app.library.styleOfProject(libProject.name),
                        metered = androidx.compose.runtime.remember {
                            runCatching { context.getSystemService(android.net.ConnectivityManager::class.java).isActiveNetworkMetered }.getOrDefault(false)
                        },
                        mine = mySounds,
                        recents = soundRecents,
                        favorites = soundFavorites,
                        startMine = libraryMine,
                        songs = remixVm.sets.collectAsStateWithLifecycle().value.let { all ->
                            all.sortedByDescending { it.id == libProject.remix.setId }.map { it.id to it.name }
                        },
                        // Audit ultra round 2, zone 1, n° 6: a pad's « Changer le son », its sound now marked.
                        title = when {
                            libraryFromMenu && libraryMine -> tr("Ma bibliothèque")
                            libraryFromMenu || forTrack || cell != null -> null
                            else -> padSoundTitle(live >= 0 && libProject.live.at(live) == null)
                        },
                        current = when {
                            forTrack || cell != null -> null
                            live >= 0 -> libProject.live.at(live)?.name
                            else -> com.pocketstudio.app.rhythm.padName(libProject, lane)
                        },
                        pieces = libraryPieces,
                    ),
                    com.pocketstudio.app.library.LibraryActions(
                        close = backFromLibrary,
                        togglePlay = rhythmVm::togglePlay,
                        preview = libraryVm::preview,
                        use = { option ->
                            libraryVm.markUsed(option.ref)
                            libraryVm.use(option.ref) { pcm ->
                                // A kept sound keeps its whole name (« Voix · Ma chanson ») and its length.
                                val mine = (option.ref as? com.pocketstudio.app.library.SoundRef.Mine)?.let { r -> mySounds.firstOrNull { it.id == r.id } }
                                val name = if (mine != null) mine.name else option.name.substringBefore(" · ")
                                // Step 4e: its tempo if the library knows it; a hit or a shout has none.
                                val known = mine?.bpm ?: 0.0
                                val hit = com.pocketstudio.model.AutoTempo.isHit(option.ref is com.pocketstudio.app.library.SoundRef.Kit || option.ref is com.pocketstudio.app.library.SoundRef.Party,
                                    mine?.kind ?: (option.ref as? com.pocketstudio.app.library.SoundRef.Pack)?.sound?.kind)
                                val placed = when {
                                    cell != null -> rhythmVm.placeInCell(cell.key, cell.scene, pcm, name, known, hit)
                                    forTrack -> rhythmVm.useAsTrackSound(pcm, name, mine?.kind ?: (option.ref as? com.pocketstudio.app.library.SoundRef.Pack)?.sound?.kind)
                                    live >= 0 -> rhythmVm.placeOnLivePad(live, pcm, name, known, hit)
                                    else -> rhythmVm.placeOnPad(pcm, name, oneShot = mine == null)
                                }
                                if (placed) close()
                                else libraryVm.notice(tr("Un son est encore en train d'être posé ou enregistré : réessaie dans un instant."))
                            }
                        },
                        download = libraryVm::downloadPack,
                        cancelDownload = libraryVm::cancelDownload,
                        deletePack = libraryVm::deletePack,
                        downloadAll = libraryVm::downloadAll,
                        cancelAll = libraryVm::cancelAll,
                        renameMine = libraryVm::renameMine,
                        setMineKind = libraryVm::setMineKind,
                        deleteMine = libraryVm::deleteMine,
                        toggleFavorite = libraryVm::toggleFavorite,
                        // Audit ultra round 3, zone 1, n° 4: opened « pour le pad live N », « Dans le Live » puts the piece there.
                        cutSong = { id ->
                            rhythmVm.stemBoard.liveTarget = live.takeIf { it >= 0 }
                            // V1-052: opened for a drum pad, the first piece sent goes on it.
                            rhythmVm.stemBoard.drumTarget = (id to lane).takeIf { live < 0 && !forTrack && cell == null && !libraryFromMenu }
                            close(); libraryCutAsk = id
                        },
                    ),
                )
                }
                }
            }
        }
    }
    // Quick effects of one mixer channel, opened from the synth, drums or audio tracks (-1: closed).
    var fxChannel by rememberSaveable { mutableStateOf(-1) }
    // Tour 6, U9 (seat E a #20: « Effects · Remix » opened from Pad Live): the box was opened from Pad Live, whose pads
    // play through the strip the Remix also uses; its title then says Pad Live, where the user is.
    var fxFromPadLive by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(fxChannel) { if (fxChannel < 0) fxFromPadLive = false }
    // Chantier 8: the control « Voir le réglage » leads to in that sheet (opened on it, framed), null: none.
    var fxSpot by remember { mutableStateOf<com.pocketstudio.model.AutoTarget?>(null) }
    if (fxChannel >= 0) {
        val fxProject by rhythmVm.project.collectAsStateWithLifecycle()
        val channel = fxProject.mixer.channels.getOrNull(fxChannel)
        if (channel != null) {
            val name = if (fxFromPadLive) tr("Pad Live") else if (com.pocketstudio.model.Mixer.isPad(fxChannel)) {
                val lane = fxChannel - com.pocketstudio.model.Mixer.FIRST_PAD
                padInWords(fxProject, lane, le = false)
            } else {
                com.pocketstudio.model.DefaultNames.shown(mixerStrips(fxProject).firstOrNull { it.ch == fxChannel }?.name ?: "Piste")
            }
            ScaledAlertDialog(
                onDismissRequest = { fxChannel = -1; fxSpot = null },
                // The whole width of the phone: everything seen at once, nothing to scroll for.
                properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
                modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth().padding(horizontal = 10.dp),
                title = { Text(tr("Effets · %s", name)) },
                text = {
                    Column(Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState())) {
                        // The same box as under every sound (Synthé, Acide), here whole: pad XY, macros and sends too.
                        androidx.compose.runtime.CompositionLocalProvider(com.pocketstudio.app.mixer.LocalControlSpot provides fxSpot?.takeIf { it.ch == fxChannel }) {
                            com.pocketstudio.app.mixer.EffectsBox(fxChannel, channel, effectsActions(rhythmVm))
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { fxChannel = -1; fxSpot = null }, modifier = Modifier.testTag("fx_close")) { Text(tr("Fermer")) } },
            )
        }
    }
    // G5: the assistant made a song: it starts in the Guide (« Ton morceau est prêt » is its first
    // card, the panel opens on it), its guide kept with it and read from that card.
    var songGuideOpen by rememberSaveable(key = "song_guide_open") { mutableStateOf(false) }
    val songMade: (Project, List<com.pocketstudio.app.settings.GuidePage>) -> Project = { project, guide ->
        val mode = if (firstSongNext) com.pocketstudio.model.guide.GuideStart.FIRST else com.pocketstudio.model.guide.GuideStart.SONG
        firstSongNext = false
        com.pocketstudio.model.guide.GuideStart.begin(project, mode, guide.toSongGuide())
    }
    if (songGuideOpen) rhythmVm.project.collectAsStateWithLifecycle().value.guide.songGuide.takeIf { it.isNotEmpty() }?.let { saved ->
        com.pocketstudio.app.settings.GuideDialog(
            onClose = { songGuideOpen = false }, pages = saved.toGuidePages(), tag = "song_guide", done = tr("▶ Écouter mon morceau"),
            // The guide ends on the song itself, from its first part.
            onDone = {
                songGuideOpen = false
                if (!rhythmVm.transport.value.playing) {
                    if (rhythmVm.project.value.song.isNotEmpty()) rhythmVm.toggleSong() else rhythmVm.togglePlay()
                }
            },
        )
    }
    val wizardUi by libraryVm.wizard.collectAsStateWithLifecycle()
    // Closed without a song (G5 review): the next song is not « Mon premier morceau » by mistake.
    // V1-034, C18-parcours-12: opened from the home screen, closing gives it back (« Mes projets » in between: those first).
    val backHome: () -> Unit = { if (!showProjects) launch.returned() }
    val closeWizard: () -> Unit = { firstSongNext = false; libraryVm.closeWizard(); backHome() }
    // Audit ultra round 2 (n° 12): « Créer et écouter »'s song plays as soon as it is open (from about 8 bars before its
    // first Drop, as « Écouter » of « Ton morceau est prêt »): a beat two touches after the style.
    LaunchedEffect(rhythmVm.projectId) {
        if (com.pocketstudio.app.rhythm.PendingNotice.takePlay(rhythmVm.projectId) && !rhythmVm.transport.value.playing) {
            com.pocketstudio.app.report.Journal.action("▶ Morceau créé : il joue")
            if (rhythmVm.project.value.song.isNotEmpty()) rhythmVm.listenFromDrop() else rhythmVm.togglePlay()
        }
    }
    // The assistant's song written, then opened on « Mon morceau »; [play]: it starts playing there (PendingNotice.playOnOpen).
    val wizardCreate: (Boolean) -> Unit = { play ->
        libraryVm.create { project, sounds, guide ->
            projectsVm.createForWizard(libraryVm, songMade(project, guide), sounds) { id ->
                com.pocketstudio.app.rhythm.PendingNotice.put(id, libraryVm.takeCreatedNotice())
                if (play) com.pocketstudio.app.rhythm.PendingNotice.playOnOpen(id)
                guideOpen = true
                libraryVm.closeWizard()
                tab = AppTab.Morceau  // the song is ready to hear: land on it (kept across the rebuild)
                tabAsked = true
                openProject(id)
            }
        }
    }
    // Tour 5, chantier 5 (3A): the assistant's « Changer » of the song's mode.
    var wizardModeAsk by rememberSaveable(key = "wizard_mode_ask") { mutableStateOf(false) }
    LaunchedEffect(wizardUi.open) { if (!wizardUi.open) wizardModeAsk = false }
    if (wizardUi.open) {
        val packsUi by libraryVm.packs.collectAsStateWithLifecycle()
        val previewing by libraryVm.playing.collectAsStateWithLifecycle()
        val preparing by libraryVm.preparing.collectAsStateWithLifecycle()
        ScaledDialog(
            onDismissRequest = closeWizard,
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        ) {
            androidx.activity.compose.BackHandler { if (wizardUi.step > 0) libraryVm.back() else closeWizard() }
            val wizardRecents by libraryVm.recents.collectAsStateWithLifecycle()
            val wizardFavorites by libraryVm.favorites.collectAsStateWithLifecycle()
            androidx.compose.material3.Surface(color = Neon.Background, modifier = Modifier.fillMaxSize()) {
              androidx.compose.runtime.CompositionLocalProvider(
                com.pocketstudio.app.library.LocalSoundMarks provides com.pocketstudio.app.library.SoundMarksUi(wizardRecents, wizardFavorites, libraryVm::toggleFavorite),
              ) {
                com.pocketstudio.app.library.WizardScreen(
                    wizardUi, packsUi, previewing,
                    com.pocketstudio.app.library.WizardActions(
                        close = closeWizard,
                        chooseStyle = libraryVm::chooseStyle,
                        next = libraryVm::next,
                        back = libraryVm::back,
                        setEnabled = libraryVm::setRowEnabled,
                        setCategory = libraryVm::setCategory,
                        choose = libraryVm::choose,
                        setMood = libraryVm::setMood,
                        setShort = libraryVm::setShort,
                        setMedium = libraryVm::setMedium,
                        setPartEnabled = libraryVm::setPartEnabled,
                        setAcidEnabled = libraryVm::setAcidEnabled,
                        acidTap = libraryVm::acidTapStep,
                        acidHold = libraryVm::acidHoldStep,
                        generateAcid = libraryVm::generateAcid,
                        setAcidDensity = libraryVm::setAcidDensity,
                        setAcidBars = libraryVm::setAcidBars,
                        acidFromStyle = libraryVm::acidFromStyle,
                        chooseAcidSound = libraryVm::chooseAcidSound,
                        setAcidKnob = libraryVm::setAcidKnob,
                        choosePartSound = libraryVm::choosePartSound,
                        chooseBassGrid = libraryVm::chooseBassGrid,
                        preview = libraryVm::preview,
                        download = libraryVm::downloadPack,
                        cancelDownload = libraryVm::cancelDownload,
                        deletePack = libraryVm::deletePack,
                        create = { wizardCreate(false) },
                        // Audit ultra round 2 (n° 12): the style's song with the advised choices, playing as it opens.
                        playNow = { id -> libraryVm.chooseStyle(id); wizardCreate(true) },
                        // Tour 5, chantier 5 (3A): the song's mode said, « Changer » asks « Simple ou Pro ? » for it.
                        mode = simple,
                        changeMode = { wizardModeAsk = true },
                    ),
                    preparing = preparing,
                )
                if (wizardModeAsk) {
                    com.pocketstudio.app.ui.ModeStepDialog(
                        choose = { v -> wizardModeAsk = false; com.pocketstudio.app.settings.ProjectModes.choose(context, v) },
                        back = { wizardModeAsk = false },
                    )
                }
              }
            }
        }
    }
    // Audit ultra round 3, n° 19: the course under way in the project open, taken up once its controller is there.
    var tutoResumeHere by remember { mutableStateOf(false) }
    // SEA-76: a course under way taken up in its own project (from « Tuto de A à Z » or the home's resume card).
    val resumeTutoIn: (String, com.pocketstudio.model.tuto.TutoProgress) -> Unit = { id, progress ->
        val facile = progress.level == com.pocketstudio.model.tuto.TutoLevel.Facile
        com.pocketstudio.app.tuto.PrefsTutoStore(context).save(id, progress.copy(active = true))
        SettingsStore.update(context) { it.copy(simpleMode = facile) }
        // REV-199 review: the course's level is that project's own mode (written by its id: no race with `follow`).
        com.pocketstudio.app.settings.ProjectModes.set(context, id, facile)
        showProjects = false
        projectsNewOnly = false
        tab = AppTab.Rythme
        tabAsked = true
        if (id == rhythmVm.projectId) { tutoResumeHere = true; launch.settled() } else { rhythmVm.stop(); openProject(id) }
    }
    // « Tuto de A à Z »: an empty project whose tutorial starts at once (its level sets the Mode simple or not).
    // [fresh] (T17-03): « Recommencer le tuto » asked for a new song, a course under way is not taken up.
    val startTuto: (String, com.pocketstudio.model.tuto.TutoLevel, Boolean) -> Unit = start@{ style, level, fresh ->
        // T17-03: a second touch while the first one's song opens makes no other song.
        if (switching) return@start
        // Audit ultra round 3, n° 19 (seat E b): that course already under way in a project: taken up there, said.
        val tutoStore = com.pocketstudio.app.tuto.PrefsTutoStore(context)
        if (!fresh) com.pocketstudio.app.tuto.TutoResume.pick(projectsVm.state.value.projects, tutoStore::load, style, level)?.let { (id, progress) ->
            resumeTutoIn(id, progress)
            Toast.makeText(context, tr("Ton tuto reprend là où tu l'avais laissé."), Toast.LENGTH_LONG).show()
            return@start
        }
        // TUTOA-61: another course under way stays where it is; the song that holds it is said as this one starts.
        com.pocketstudio.app.tuto.TutoResume.underWay(projectsVm.state.value.projects, tutoStore::load).firstOrNull()?.let {
            Toast.makeText(context, com.pocketstudio.app.tuto.TutoResume.line(it), Toast.LENGTH_LONG).show()
        }
        // Only the tutorial's project is seen: from now on, a plain background until it opens.
        switching = true
        rhythmVm.stop()
        SettingsStore.update(context) { it.copy(simpleMode = level == com.pocketstudio.model.tuto.TutoLevel.Facile) }
        // Owner (2026-10-28): truly empty, the style's drum sounds already on the pads, opened on the first steps' screen.
        val blank = com.pocketstudio.model.tuto.TutoTarget.of(style)?.blank() ?: Project(name = "")
        projectsVm.create(blank, failed = { switching = false; projectsVm.sayOnScreen(it); backHome() }) { id ->
            com.pocketstudio.app.tuto.PrefsTutoStore(context).save(id, com.pocketstudio.model.tuto.TutoProgress(style, level))
            showProjects = false
            projectsNewOnly = false
            tab = AppTab.Rythme
            tabAsked = true
            openProject(id)
        }
    }
    // « J'apprends » from the welcome: its chooser over the screen.
    var tutoChooserOpen by rememberSaveable { mutableStateOf(false) }
    if (tutoChooserOpen) {
        val closeChooser = { tutoChooserOpen = false; backHome() }
        ScaledDialog(onDismissRequest = closeChooser, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
            androidx.compose.material3.Surface(color = Neon.Background, modifier = Modifier.fillMaxSize()) {
                // Opened once « Simple ou Pro ? » is answered: the mode just chosen is the level.
                val tutoSimple = simple
                com.pocketstudio.app.tuto.TutoChooser(
                    start = { style, level -> tutoChooserOpen = false; startTuto(style, level, false) },
                    close = closeChooser,
                    simple = tutoSimple,
                    fixedLevel = if (tutoSimple) com.pocketstudio.model.tuto.TutoLevel.Facile else com.pocketstudio.model.tuto.TutoLevel.Pro,
                )
            }
        }
    }
    // Lot 1: no project open (the last one deleted): « Mes projets » and its empty state stay on screen.
    val noProject = CurrentProject.isNone(rhythmVm.projectId)
    // Leaving the app's screens with no project: back to the phone (nothing to go back to here).
    val leaveApp = { context.findActivity()?.moveTaskToBack(true); Unit }
    // « Que veux-tu faire ? » on screen (drawn in the app's window, under the opening's logo at a start).
    val launchShown = launch.open && navSettings.guideSeen
    // The first launch's welcome on screen (drawn in the app's window over the studio, see firstLaunch): the studio covered.
    val welcomeShown = !navSettings.guideSeen
    val studioCovered = launchShown || welcomeShown
    // With no project, « Mes projets » stays on screen, except under « Que veux-tu faire ? » (a window would cover it).
    if (showProjects || (noProject && !launchShown)) {
        val projectsUi by projectsVm.state.collectAsStateWithLifecycle()
        val quickUi by libraryVm.quick.collectAsStateWithLifecycle()
        val previewingDemo by libraryVm.playing.collectAsStateWithLifecycle()
        val preparingDemo by libraryVm.preparing.collectAsStateWithLifecycle()
        LaunchedEffect(Unit) { projectsVm.refresh() }
        // Retour: « Que veux-tu faire ? », where the projects come from (owner, 2026-10-29: from a
        // project too, it led back to that project and the home screen was out of reach).
        val closeProjects = {
            showProjects = false
            projectsNewOnly = false
            // With no project: « Que veux-tu faire ? » (its no-project state) all the same. Audit ultra round 3, n° 18 (seat D a:
            // the open project deleted, « ← » and Retour sent the app behind, « rien ne bouge »); out of the app from there.
            // Before the guide is seen there is no home screen to show: out of the app.
            if (!launch.returned()) { if (noProject && !navSettings.guideSeen) leaveApp() else goHome() }
            Unit
        }
        androidx.activity.compose.BackHandler { closeProjects() }
        ScaledDialog(
            onDismissRequest = closeProjects,
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        ) {
            androidx.compose.material3.Surface(color = Neon.Background, modifier = Modifier.fillMaxSize()) {
                // Built afresh when it opens on « Nouveau projet » alone or not: with no project (lot 1) the
                // list stays on screen under « Que veux-tu faire ? », and its page must follow that choice.
                androidx.compose.runtime.key(projectsNewOnly) { ProjectsScreen(
                    projectsUi, rhythmVm.projectId, PROJECT_STARTERS.map { it.first },
                    quick = quickUi.copy(
                        demoPlaying = (previewingDemo as? com.pocketstudio.app.library.SoundRef.Demo)?.index,
                        demoPreparing = (preparingDemo as? com.pocketstudio.app.library.SoundRef.Demo)?.index,
                    ),
                    newOnly = projectsNewOnly,
                    actions = ProjectsActions(
                        previewDemo = { libraryVm.preview(com.pocketstudio.app.library.SoundRef.Demo(it)) },
                        stopDemo = libraryVm::stopDemoPreview,
                        back = closeProjects,
                        // The open project touched: on it, as « Continuer » does.
                        resume = { showProjects = false; projectsNewOnly = false; tab = OpeningTab.of(rhythmVm.project.value); launch.settled(); if (rhythmVm.project.value.padLive.home) trail.fromProjects() else trail.clear(); resumedFromProjects = true },
                        open = { trail.fromProjects(); openProject(it.id) },
                        create = { i -> projectsVm.create(PROJECT_STARTERS[i].second()) { id -> openProject(id) } },
                        createEmpty = { styleId ->
                            val style = styleId?.let(com.pocketstudio.model.StarterWizard::style)
                            val empty = Project(name = "").let { p -> if (style == null) p else p.copy(style = style.id, tempoBpm = style.bpm) }
                            projectsVm.create(empty) { id -> openProject(id) }
                        },
                        wizard = {
                            rhythmVm.stop()
                            libraryVm.openWizard()
                        },
                        learn = { style, level -> startTuto(style, level, false) },
                        remix = if (noProject) null else ({
                            showProjects = false
                            projectsNewOnly = false
                            launch.settled()
                            com.pocketstudio.app.remix.SeparationJob.requestOpen()
                        }),
                        // A style's whole song in one touch: the assistant's own song, its guide after. Hands-on audit G11
                        // (« un morceau complet, prêt à écouter »): it plays as it opens, as « Créer et écouter » does.
                        quickStyle = { id ->
                            rhythmVm.stop()
                            libraryVm.quickCreate(id) { project, sounds, guide ->
                                projectsVm.create(songMade(project, guide), sounds, failed = libraryVm::quickFailed) { newId ->
                                    com.pocketstudio.app.rhythm.PendingNotice.put(newId, libraryVm.takeCreatedNotice())
                                    com.pocketstudio.app.rhythm.PendingNotice.playOnOpen(newId)
                                    guideOpen = true
                                    libraryVm.quickDone()
                                    tab = AppTab.Morceau  // the song is ready to hear: land on it (kept across the rebuild)
                                    tabAsked = true
                                    openProject(newId)
                                }
                            }
                        },
                        customStyle = { id ->
                            rhythmVm.stop()
                            libraryVm.openWizard(id)
                        },
                        dismissQuickError = libraryVm::dismissQuickError,
                        rename = { p, name ->
                            // The open project: saved first, so the list reads its new name.
                            if (p.id == rhythmVm.projectId) openScope.launch { rhythmVm.renameProject(name); rhythmVm.flushNow(); projectsVm.refresh() }
                            else projectsVm.rename(p.id, name)
                        },
                        // The open project is saved first; not saved (a full phone): refused, not copied as it was on disk.
                        duplicate = { p -> projectsVm.duplicate(p, saveFirst = { rhythmVm.savedWithTake(p.id) }) },
                        // T5-ZIP: the same sender as « Prêt à partager ? » (the .zip kept in Documents, said, listed in « Mes fichiers »).
                        exportZip = { p -> zipSender.send(p.id, p.name) },
                        exportRaw = { p ->
                            projectsVm.exportRaw(p) { file -> WavExporter.share(context, listOf(file), tr("Sauvegarder le morceau en .zip")) }
                        },
                        restoreOpening = projectsVm::restoreOpening,
                        importZip = { pickProjectZip.launch(arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream")) },
                        // The open project too (an assistant's song included): another one opens first
                        // (the latest, else a new blank one), then it goes to the trash.
                        delete = { p ->
                            if (p.id != rhythmVm.projectId) projectsVm.delete(p)
                            else {
                                rhythmVm.stop()
                                val next = projectsUi.projects.firstOrNull { it.id != p.id }
                                openScope.launch {
                                    // So « untouched » is judged on what is really saved; a save that fails (phone full)
                                    // keeps the project where it is rather than risk deleting unsaved work.
                                    if (!rhythmVm.flushNow()) {
                                        projectsVm.say(tr("Le morceau n'a pas pu être enregistré : il reste là (stockage plein ?)."))
                                        return@launch
                                    }
                                    // The latest other project opens; the last one closes (lot 1: zero projects is
                                    // allowed, « Mes projets » then shows its empty state). A blank one nobody touched
                                    // is deleted outright, never trashed (ProjectsViewModel.delete).
                                    switchProject(next?.id ?: CurrentProject.NONE, p.id)
                                }
                            }
                        },
                        undoDelete = projectsVm::undoDelete,
                        restore = projectsVm::restore,
                        deleteForever = projectsVm::deleteForever,
                        emptyTrash = projectsVm::emptyTrash,
                        dismissDeleted = projectsVm::dismissDeleted,
                        dismissMessage = projectsVm::dismissMessage,
                        shareSong = { showProjects = false; launch.settled(); trail.sharedFromProjects = true; shareSong() },
                    ),
                ) }
                DemoFailed(libraryVm)
            }
        }
    }
    // After « Mes projets » on purpose: shared from there, the progress and « C'est prêt » open over them (T17-16).
    com.pocketstudio.app.export.ShareSongProgress(rhythmVm, wav = sharePrefs.format == com.pocketstudio.app.rhythm.ExportFormat.Wav, simple = simple)
    val settings by SettingsStore.state.collectAsStateWithLifecycle()
    var showGuide by rememberSaveable { mutableStateOf(false) }
    // A crash of the last session only shows a banner under the bar: it holds nothing back.
    val pendingCrash by mainVm.crash.collectAsStateWithLifecycle()
    if (showGuide) {
        GuideDialog(onClose = {
            showGuide = false
            SettingsStore.update(context) { it.copy(guideSeen = true) }
        }, pages = com.pocketstudio.app.settings.guidePages(settings.simpleMode))
    }
    // The first launch: three big choices (guided song, demo, empty project), not pages of text.
    val firstLaunchSeen = { SettingsStore.update(context) { it.copy(guideSeen = true) } }
    // Phase 36: a first launch starts in the Mode simple (the welcome says so, one touch changes it).
    LaunchedEffect(Unit) { if (!SettingsStore.state.value.guideSeen && !SettingsStore.state.value.simpleMode) SettingsStore.update(context) { it.copy(simpleMode = true) } }
    // Lot B3: « Pad Live » chosen at the first launch: opened as the home's card opens it (below).
    var padLiveFromWelcome by rememberSaveable(key = "pad_live_from_welcome") { mutableStateOf(false) }
    // Audit ultra round 2, n° 21: « Enregistrer ma voix ou ma guitare » chosen at the first launch (opened below).
    var voiceFromWelcome by rememberSaveable(key = "voice_from_welcome") { mutableStateOf(false) }
    // Audit ultra round 2, zone 1, n° 3: « Défis » (the stars) touched: Pad Live opens on its challenges.
    var padLiveChallenge by rememberSaveable(key = "pad_live_challenge") { mutableStateOf(false) }
    // C18-tuto-10: how many first songs could not be made (the welcome's cards answer again).
    var welcomeRefused by remember { mutableIntStateOf(0) }
    val firstSong: (Project, () -> Unit) -> Unit = { song, made ->
        projectsVm.create(song, failed = { projectsVm.sayOnScreen(it); welcomeRefused++ }) { id -> firstLaunchSeen(); made(); openProject(id) }
    }
    // Drawn last, over the studio and outside the mode's key (« Simple ou Pro ? » changes the mode; see the end of the screen).
    val firstLaunch: @Composable () -> Unit = { com.pocketstudio.app.onboarding.FirstLaunch(
        // Benjamin's video (2026-11-21): in the app's window, already there under the opening's logo, which then
        // simply fades off it (as a window of its own after the logo, the studio flashed in between).
        show = !settings.guideSeen,
        inline = true,
        simple = settings.simpleMode,
        actions = com.pocketstudio.app.onboarding.WelcomeActions(
            chooseMode = { v -> com.pocketstudio.app.settings.ProjectModes.choose(context, v) },
            // The guided song is « Mon premier morceau »: its song starts on the Guide's first cards (G5).
            guided = { firstLaunchSeen(); firstSongNext = true; rhythmVm.stop(); libraryVm.openWizard() },
            learn = { firstLaunchSeen(); tutoChooserOpen = true },
            demo = { firstSong(com.pocketstudio.model.Demos.ALL.first().third()) {} },
            empty = { firstSong(Project(name = "")) {} },
            // Remix testers: « Extraire la voix d'une chanson » opens the Remix on a project of its own (as « Que veux-tu faire ? » does).
            // Asked through the separation's own request (declared before the Remix's page): handled once the project is open.
            remix = { firstSong(Project(name = "Remix")) { com.pocketstudio.app.remix.SeparationJob.requestOpen() } },
            later = firstLaunchSeen,
            padLive = { padLiveFromWelcome = true },
            voice = { firstLaunchSeen(); voiceFromWelcome = true },
            challenges = { padLiveChallenge = true; padLiveFromWelcome = true },
        ),
        refused = welcomeRefused,
        playDemo = { if (rhythmVm.project.value.song.isNotEmpty()) rhythmVm.toggleSong() else rhythmVm.togglePlay() },
    ) }
    // Réglages › Écran toujours allumé: only while the music plays.
    // Revue neuve (MOYEN 7): only whether it plays is read here (not each change of the transport).
    val screenPlaying by remember(rhythmVm) { rhythmVm.transport.map { it.playing }.distinctUntilChanged() }
        .collectAsStateWithLifecycle(rhythmVm.transport.value.playing)
    val screenPads by rhythmVm.padsAlone.collectAsStateWithLifecycle()
    val musicPlays = screenPlaying || screenPads  // live pads play without ▶ too
    LaunchedEffect(musicPlays, settings.keepScreenOn) {
        val window = context.findActivity()?.window ?: return@LaunchedEffect
        val flag = android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        if (musicPlays && settings.keepScreenOn) window.addFlags(flag) else window.clearFlags(flag)
    }
    // Engine-side settings follow the Réglages screen at once.
    LaunchedEffect(settings.metronomeLevel) {
        if (NativeEngine.isAvailable) NativeEngine.setMetronomeLevel(settings.metronomeLevel)
    }
    LaunchedEffect(settings.bufferBursts) {
        // The native stream's own setting (a test's command sink has no stream).
        if (NativeEngine.isNative) NativeEngine.setBufferBursts(settings.bufferBursts)
    }

    // The native audio stream (its start, stop and health): a test's command sink has none.
    val engineAvailable = NativeEngine.isNative
    val stream by Metrics.streamInfo.collectAsStateWithLifecycle()
    val roundTrip by Metrics.roundTripMs.collectAsStateWithLifecycle()

    // The audio stream lives while the app is visible, and in the background while it plays.
    // REV-1 (end): the driver's open runs off the main thread, the screen never freezes while it starts.
    val soundScope = rememberCoroutineScope()
    val soundOpener = remember(engineAvailable) { SoundOpener(start = { engineAvailable && NativeEngine.start() }, stop = { NativeEngine.stop() }) }
    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        rhythmVm.visible = true
        soundOpener.open(soundScope) { started ->
            AppLog.add(if (started) "Premier plan : son ouvert" else "Premier plan : son NON ouvert (moteur ${if (engineAvailable) "présent" else "absent"})")
            if (started) {
                studioVm.pushAll()
                rhythmVm.engineStarted()
                NativeEngine.setMetronomeLevel(SettingsStore.state.value.metronomeLevel)
                NativeEngine.setBufferBursts(SettingsStore.state.value.bufferBursts)
            }
        }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        rhythmVm.flush()
        // Turning the phone also stops the activity: the take, the held notes and the sound go on.
        if (context.findActivity()?.isChangingConfigurations == true) return@LifecycleEventEffect
        rhythmVm.forgetWaitingPlay()
        latencyVm.cancel()
        // A sound being tried (the line looping with the beat) stops when the app is left.
        libraryVm.stopPreview()
        remixVm.pause()
        rhythmVm.visible = false
        rhythmVm.synthAllOff()
        rhythmVm.stopRecording()  // never keep the microphone open in the background
        // While the transport plays, PlaybackService keeps the music going in the background.
        val keep = rhythmVm.keepsRunningInBackground
        AppLog.add(if (keep) "Arrière-plan : la lecture continue" else "Arrière-plan : son fermé")
        if (engineAvailable && !keep) soundOpener.close()
    }
    val saveError by rhythmVm.session.lastSaveError.collectAsStateWithLifecycle()
    val notice by rhythmVm.notice.collectAsStateWithLifecycle()
    val noticeLengthen by rhythmVm.noticeLengthen.collectAsStateWithLifecycle()
    // v37.6, D3: « La chanson dépasse la fin du morceau » closed once is not said again for that song (it came back
    // each time the song was chosen or a track's sound came back, over the Remix page).
    var pastEndClosed by rememberSaveable { mutableStateOf(listOf<String>()) }
    val pastEndSong = notice?.takeIf { it == noticeLengthen }?.let { rhythmVm.project.value.remix.setId }
    val pastEndQuiet = pastEndSong != null && pastEndSong in pastEndClosed
    LaunchedEffect(pastEndQuiet, notice) { if (pastEndQuiet) rhythmVm.dismissNotice() }
    // G3 review: a track's sheet or its layers show their notice in their own line, never a window
    // over them that blocks every touch.
    // COQUILLE-6, DIALOG-90: a kept sound's name already taken: « Remplacer », the typed name kept in its field.
    val keptClash by rhythmVm.keptNameClash.collectAsStateWithLifecycle()
    keptClash?.let { c -> KeptNameClashDialog(c, rhythmVm::resolveKeptNameClash, { rhythmVm.dismissKeptNameClash(); rhythmVm.dismissNotice() }) }
    // COQUILLE-6, DIALOG-83: a kept sound touched over the track's own tuning, not kept: asked first.
    val keptAsk by rhythmVm.keptAsk.collectAsStateWithLifecycle()
    keptAsk?.let { k ->
        ScaledAlertDialog(
            onDismissRequest = rhythmVm::dismissKeptAsk,
            confirmButton = { TextButton(onClick = rhythmVm::confirmKeptAsk, modifier = Modifier.testTag("kept_ask_replace")) { Text(tr("Remplacer")) } },
            dismissButton = { TextButton(onClick = rhythmVm::dismissKeptAsk, modifier = Modifier.testTag("kept_ask_cancel")) { Text(tr("Annuler")) } },
            text = { Text(tr("Tes réglages de ce son ne sont pas gardés. Les remplacer par « %s » ?", k.name)) },
            modifier = Modifier.testTag("kept_ask"),
        )
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    val foldStore = com.pocketstudio.ui.LocalFoldStore.current
    LaunchedEffect(engineAvailable) {
        if (!engineAvailable) return@LaunchedEffect
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            val liveCopy = com.pocketstudio.app.report.LiveCopyClock()
            while (true) {
                val info = NativeEngine.streamInfo()
                Metrics.updateStream(info)
                // The bug report's health journal (4 readings a second, atomics only).
                val now = android.os.SystemClock.elapsedRealtime()
                com.pocketstudio.app.report.HealthMonitor.feed(info, now, System.currentTimeMillis())
                // A copy of the journal on disk every 10 s while it or the sound moves: a native crash
                // leaves no time to write one. Built and written off the main thread (a few hundred KB).
                if (liveCopy.due(now)) {
                    launch(kotlinx.coroutines.Dispatchers.IO) { com.pocketstudio.app.report.JournalFiles.saveLive(context.filesDir) }
                }
                delay(100)
            }
        }
    }

    // A permission refused (twice, Android stops asking): say why nothing happens and where to allow it.
    var permissionHelp by rememberSaveable { mutableStateOf<String?>(null) }
    // Audit ultra round 1 (n° 30): the top bar's ● where nothing is played asks what to record (keys, pads, the microphone).
    var recordChoice by rememberSaveable { mutableStateOf(false) }
    permissionHelp?.let { text ->
        ScaledAlertDialog(
            onDismissRequest = { permissionHelp = null },
            text = { Text(text) },
            confirmButton = {
                TextButton(onClick = {
                    permissionHelp = null
                    runCatching {
                        context.startActivity(
                            Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                        )
                    }
                }, modifier = Modifier.testTag("permission_settings")) { Text(tr("Ouvrir les réglages")) }
            },
            dismissButton = { TextButton(onClick = { permissionHelp = null }) { Text(tr("Plus tard")) } },
        )
    }
    val micPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) latencyVm.measure() else permissionHelp = MIC_REFUSED
    }
    val recordPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) rhythmVm.startRecording() else permissionHelp = MIC_REFUSED
    }
    // Lot 4a: « Enregistrer » on a live pad (the pad waits here while the permission is asked).
    val recordLivePad = rememberLivePadMic(rhythmVm) { permissionHelp = MIC_REFUSED }
    // The "REC" live activity is a notification: without the permission (Android 13+), the phone
    // hides it. Asked once per launch, once the first recording is over (audit ultra round 3, n° 26,
    // seat C c: asked as the first take began, the system's window came over it and the take was lost).
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    var notificationsAsked by rememberSaveable { mutableStateOf(false) }
    var recordedOnce by rememberSaveable { mutableStateOf(false) }
    val anyRecording by rhythmVm.recording.collectAsStateWithLifecycle()
    // Revue neuve (MOYEN 7): whether a take runs, not its level every 50 ms.
    val anyTake by remember(rhythmVm) { rhythmVm.audioRecording.map { it != null }.distinctUntilChanged() }
        .collectAsStateWithLifecycle(rhythmVm.audioRecording.value != null)
    LaunchedEffect(anyRecording || anyTake) {
        if (anyRecording || anyTake) {
            recordedOnce = true
            return@LaunchedEffect
        }
        if (!recordedOnce || notificationsAsked || android.os.Build.VERSION.SDK_INT < 33) return@LaunchedEffect
        notificationsAsked = true
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    // Audit final (02 M4): a Remix runs in the background (« tu peux éteindre l'écran »): its progress
    // and its end are notifications, asked for once per launch when a separation or the model's
    // download starts (a user who only remixes never records).
    val askNotifications: () -> Unit = {
        if (!notificationsAsked && android.os.Build.VERSION.SDK_INT >= 33) {
            notificationsAsked = true
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
    val bluetoothPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { granted ->
        if (granted.values.all { it }) midiVm.scanBluetooth()
        else permissionHelp = tr("Le Bluetooth (appareils à proximité) est refusé : autorise-le dans les réglages de l'appareil pour trouver un clavier MIDI.")
    }
    // « Apprendre mes pads »: the notes heard so far, kept for the device once done.
    val padsHeard = remember { mutableListOf<Int>() }
    val finishPads: () -> Unit = {
        val name = midiVm.state.value.controller?.name
        if (name != null && padsHeard.isNotEmpty()) knobsVm.setPads(name, padsHeard.toList())
        padsHeard.clear()
        midiVm.learnPads(false)
    }
    // MIDI clock, start and stop drive the project's tempo and transport (main thread).
    LaunchedEffect(Unit) {
        midiVm.commands.collect { c ->
            // Pad Live shown: the controller's pads play its pads (lot B2).
            if (rhythmVm.padLive.midi(c)) return@collect
            when (c) {
                // Following another machine's clock: no count-in, Start from the top (lined up again), Continue from where it stopped.
                MidiCommand.Start -> rhythmVm.midiStart(fromTop = true)
                MidiCommand.Continue -> rhythmVm.midiStart(fromTop = false)
                MidiCommand.Stop -> rhythmVm.stop()
                is MidiCommand.Tempo -> rhythmVm.followClockTempo(c.bpm)
                is MidiCommand.Note -> rhythmVm.midiNote(c.channel, c.pitch, c.velocity, c.on)
                is MidiCommand.Control -> if (!rhythmVm.midiControl(c.channel, c.controller, c.value)) {
                    val m = midiVm.state.value
                    knobsVm.control(c.controller, c.value, m.controller?.name ?: m.sources.firstOrNull { it.id == m.connected }?.name, c.channel)
                }
                // The Live page's pads: launches, mutes, live pads (the drums are played on the MIDI thread).
                // Step 4f: while a drum cell records, they play the drums into it; their strength reaches the live pads.
                is MidiCommand.Pad -> if (!rhythmVm.midiCellPad(c.index, c.velocity)) knobsVm.pad(c.index, c.velocity)
                is MidiCommand.PadUp -> Unit
                is MidiCommand.PadLearnt -> {
                    if (c.packed !in padsHeard) padsHeard += c.packed
                    midiVm.padsLearnt(padsHeard.size)
                    if (padsHeard.size >= com.pocketstudio.model.midi.Controllers.PADS) finishPads()
                }
            }
        }
    }
    // The controller connected: its profile and its own pads (as « Apprendre mes pads » kept them).
    LaunchedEffect(Unit) {
        kotlinx.coroutines.flow.combine(midiVm.state, knobsVm.settings) { m, s -> m.controller to s }
            .distinctUntilChanged()
            .collect { (c, s) ->
                knobsVm.setController(c?.name, c?.profile)
                midiVm.pads = com.pocketstudio.app.midi.PadMap(c?.profile, c?.name?.let { s.pads[it] })
            }
    }
    // Scale lock reaches the MIDI keyboard too.
    LaunchedEffect(Unit) {
        rhythmVm.project.collect { midiVm.harmony = it.harmony }
    }
    // Clock out: the connected MIDI device follows our transport and tempo.
    LaunchedEffect(Unit) {
        kotlinx.coroutines.flow.combine(rhythmVm.transport, rhythmVm.project) { t, p -> t.playing to p.tempoBpm }
            .collect { (playing, bpm) -> midiVm.transport(playing, bpm) }
    }
    val pickMidiFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) rhythmVm.importMidi(uri)
    }
    val pickNotesAudio = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) rhythmVm.transcribeFile(uri)
    }
    val notesMicPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) rhythmVm.recordNotes() else permissionHelp = MIC_REFUSED
    }
    val pickPadSound = rememberPadSoundPicker(rhythmVm)
    val pickKeyboardSound = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) rhythmVm.importTrackSound(uri)
    }
    var liveImportPad by rememberSaveable { mutableIntStateOf(0) }
    var audioPage by rememberSaveable { mutableIntStateOf(0) }
    // Lot C02, CMA-86: the audio track touched (« Mon morceau », the timeline), brought into sight on its page.
    var audioShown by rememberSaveable { mutableStateOf<Int?>(null) }
    var analyserOn by rememberSaveable { mutableStateOf(false) }
    var audioRecordTrack by rememberSaveable { mutableIntStateOf(0) }
    // Audit final (03 M5, 15): « Refaire mes. X-Y » asked for the microphone first ("track,from,to"), then redone.
    var audioPunch by rememberSaveable { mutableStateOf<String?>(null) }
    var audioImportTrack by rememberSaveable { mutableIntStateOf(0) }
    val audioMicPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val punch = audioPunch?.split(',')?.mapNotNull { it.toIntOrNull() }?.takeIf { it.size == 3 }
        audioPunch = null
        when {
            !granted -> { permissionHelp = MIC_REFUSED; rhythmVm.micTakeRefused() }
            punch != null -> rhythmVm.redoBarsOfTake(punch[0], punch[1], punch[2])
            else -> rhythmVm.recordAudio(audioRecordTrack)
        }
    }
    val pickTrackAudio = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) rhythmVm.importAudio(audioImportTrack, uri)
    }
    val pickLiveAudio = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) rhythmVm.importLive(liveImportPad, uri)
    }
    val pickSong = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            remixVm.separate(uri)
            askNotifications()
        }
    }
    val pickZip = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) rhythmVm.importZip(uri)
    }
    val pickFolder = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) rhythmVm.importFolder(uri)
    }

    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    // Phase 36: the Live page is a space of its own (the bottom bar stays; its own bar replaces the
    // app's). It goes back to where it was opened from.
    val showLive = tab == AppTab.Live
    var liveFrom by rememberSaveable { mutableStateOf(AppTab.Morceau) }
    var liveImmersive by remember { mutableStateOf(false) }
    // The Live page's panel shown (Effets, Acide, Pads, Notes): a MIDI controller follows it.
    var liveTab by rememberSaveable { mutableStateOf("Effets") }
    LaunchedEffect(showLive) { if (!showLive) liveImmersive = false }
    // Lot C07/C08, LP-33: the Live page opened from Pad Live (« Plus » › Briques): its Retour goes back to Pad Live.
    var liveFromPadLive by rememberSaveable(key = "live_from_pad_live") { mutableStateOf(false) }
    // Any way off the Live page (not only Retour or the bottom bar) ends it: a later Live page is not Pad Live's.
    LaunchedEffect(showLive) { if (!showLive) liveFromPadLive = false }
    val openLive: () -> Unit = { if (tab != AppTab.Live) liveFrom = tab; liveFromPadLive = false; tab = AppTab.Live }
    // The live pad being set up (Morceau and the Live page's Pads share it).
    var liveEditing by rememberSaveable { mutableStateOf<Int?>(null) }
    // Leaving the Live page: the « Morceau écrit » line goes with it (its Annuler would come back
    // later, after other changes), and nothing set there stays on unseen (the Montée, what the
    // lock kept). During a take the page asks first (LiveScreen's own Back). A rotation keeps all.
    // Pad Live (n° 25, lot B1): the home screen's card, its « Live » project on the whole screen;
    // [padLiveWelcome]: just opened from the card, its first hit sounds once.
    var showPadLive by rememberSaveable(key = "pad_live") { mutableStateOf(false) }
    val closeLive = {
        rhythmVm.leaveLive(); rhythmVm.dismissPerformance(); tab = liveFrom.takeIf { it != AppTab.Live } ?: AppTab.Morceau
        // LP-33: back to Pad Live when it opened the page (and its « Live » project is still the one open).
        if (liveFromPadLive && rhythmVm.project.value.padLive.home) showPadLive = true
        liveFromPadLive = false
    }
    // A space chosen in the bottom bar. Leaving the Live page that way ends its take first (a take
    // never goes on unseen behind another page; it is kept as a new version of the song).
    // Tour 5, chantier 5: the screen the Plus page was opened from, its « ← Retour » goes back there
    // (lot C07, CMA-80: in Pro too, from Réglages or the Plus list).
    var plusFrom by rememberSaveable { mutableStateOf(AppTab.Morceau) }
    var synthFrom by rememberSaveable { mutableStateOf<AppTab?>(null) }
    val go: (AppTab) -> Unit = { t ->
        if (tab == AppTab.Live && t != AppTab.Live) { rhythmVm.leaveLiveEndingTake(); liveFromPadLive = false }
        if (t == AppTab.Outils && tab != AppTab.Outils) trail.plusTop()
        if (t == AppTab.Outils && tab != AppTab.Outils) plusFrom = if (tab == AppTab.Live) liveFrom else tab
        // SONS-32: the screen the synth was opened from (a track of the bar, its sound settings), for its Back.
        if (t == AppTab.Synthe && tab != AppTab.Synthe) synthFrom = tab.takeIf { it != AppTab.Outils && it != AppTab.Live }
        tab = t
    }
    LaunchedEffect(tab) { if (tab != AppTab.Synthe) synthFrom = null }
    var toolPage by rememberSaveable { mutableStateOf<ToolPage?>(null) }
    var showTimeline by rememberSaveable { mutableStateOf(false) }
    // T17: the screen shown, as the trail keeps it when a button or a link leaves it.
    val here: () -> Place = { Place(tab, toolPage.takeIf { tab == AppTab.Outils }, audioPage, showTimeline, SettingsStore.state.value.simpleMode) }
    SayTakesKept(rhythmVm) { tab == AppTab.Audio && audioPage == 0 }
    if (overviewScene >= -1) {
        val p by rhythmVm.project.collectAsStateWithLifecycle()
        val all = p.allScenes
        val sceneChoices = (p.song.map { it.scene } + p.scene).distinct().sorted().filter { it in all.indices }.map { i ->
            i to (Scene.NAMES.getOrElse(i) { "?" } + all[i].label.takeIf { it.isNotBlank() }?.let { " · " + Scene.shownLabel(it) }.orEmpty())
        }
        com.pocketstudio.app.mixer.WhatPlaysDialog(
            p, mixerStrips(p), scene = overviewScene.takeIf { it >= 0 }, onlyCh = overviewCh.takeIf { it >= 0 }, scenes = sceneChoices,
            setScene = { overviewScene = it ?: -1 },
            showAll = { overviewCh = -1 },
            go = { w ->
                overviewScene = -2
                when {
                    w is com.pocketstudio.app.mixer.Where.Effects -> fxChannel = w.ch
                    // Audit final (05 #12, 08): the Mode simple stays in its four tabs: the master's
                    // level is on « Envoyer » (« Baisser le volume général »), the rest has no « Modifier ».
                    // T17-10: a link: Retour gives back the screen (the timeline too) « Ce qui joue » was opened on.
                    else -> {
                        val to = if (simple) AppTab.Envoyer else AppTab.Mixeur
                        trail.leave(here(), to)
                        showTimeline = false
                        tab = to
                        if (!simple) mixerFocus = w
                    }
                }
            },
            canGo = { w -> !simple || w is com.pocketstudio.app.mixer.Where.Effects || w == com.pocketstudio.app.mixer.Where.Master },
            dismiss = { overviewScene = -2 },
        )
    }
    // Lot 2: the Remix (Sons › Voix, its second page), « mis en avant »: one touch from « Que veux-tu
    // faire ? », a chip in Sons, a line of the Mode simple's « ⋯ ».
    val openRemix: () -> Unit = {
        // From the Sons space's own chips no « ← » is needed: its row is there.
        if (tab !in SONS_TABS) trail.leave(here(), AppTab.Audio)
        audioPage = 1
        go(AppTab.Audio)
    }
    // The separation's notification touched: its Remix page (audit 02 M5).
    val remixAsked by com.pocketstudio.app.remix.SeparationJob.openRemix.collectAsStateWithLifecycle()
    // Step 5c: « Mettre Boys dans mon projet » (one screen of choices) before a song goes into this project.
    var songImport by com.pocketstudio.app.remix.rememberSongImport(rhythmVm.projectId)
    // Tour 6, U17 (seat G a #42): the import asked from the Remix page of « Que veux-tu faire ? » (« Dans un projet
    // existant »); its « Annuler » leads back to that page ([remixHomeAgain]), not into the project without the song.
    // (Set where the import starts, each time: true from the home Remix page, false from the project's own.)
    var songImportFromHome by rememberSaveable(key = "song_import_home") { mutableStateOf(false) }
    var remixHomeAgain by remember { mutableStateOf(false) }
    // T17-50: touched on the home screen or over « Mes projets », the page used to open under them, unseen.
    var remixHomeLeft by remember { mutableStateOf(false) }
    LaunchedEffect(remixAsked) {
        if (remixAsked) {
            com.pocketstudio.app.remix.SeparationJob.openHandled()
            if (noProject) {
                remixHomeAgain = true  // no project to show it in: the home screen's own Remix page
            } else {
                launch.choose()
                showProjects = false
                remixHomeLeft = true
                openRemix()
            }
        }
    }
    songImport?.let { (set, heard) ->
        com.pocketstudio.app.remix.SongImportSheet(
            set, rhythmVm.project.collectAsStateWithLifecycle().value,
            sections = { kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { com.pocketstudio.app.remix.SongEnergy.sections(set) } },
            put = { choice, parts ->
                songImport = null
                songImportFromHome = false
                val adopted = rhythmVm.useSong(set, heard, choice, parts)
                val what = listOfNotNull(set.info.bpm.takeIf { it > 0 }?.let { "%.0f BPM".format(it) }, set.info.keyLabel)
                val said = when {
                    !adopted -> tr("Ton morceau garde son tempo (%s) : la chanson s'y cale, sans changer de hauteur.", "%.0f BPM".format(rhythmVm.project.value.tempoBpm))
                    what.isNotEmpty() -> tr("Morceau calé : %s", what.joinToString(", "))
                    else -> null
                }
                said?.let { android.widget.Toast.makeText(context, it, android.widget.Toast.LENGTH_SHORT).show() }
            },
            cancel = {
                songImport = null
                if (songImportFromHome) remixHomeAgain = true
                songImportFromHome = false
            },
        )
    }
    // A song separated from « Que veux-tu faire ? » for this project (« Dans un projet existant »): in its Remix now.
    LaunchedEffect(rhythmVm.projectId) {
        val waiting = com.pocketstudio.app.remix.RemixFromHome.take(rhythmVm.projectId) ?: return@LaunchedEffect
        val set = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            com.pocketstudio.app.remix.StemStore.read(com.pocketstudio.app.remix.StemStore.dirFor(context, waiting.setId))
        } ?: return@LaunchedEffect
        // Lot coquille4: what was read is kept, and the Remix opened, on the main thread (the motif of « Mes fichiers »).
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
            // Step 5a: the parts heard while listening come in heard, the others muted; step 5c: after its choices.
            songImportFromHome = true  // only the home Remix page leaves a song waiting for a project
            songImport = set to waiting.heard
            openRemix()
        }
    }
    // Audit final (03 G4): « Ma voix », the audio tracks' page. T17-66: only looking makes no track; its
    // « Enregistrer » makes the first one (startMicTake).
    val openVoice: () -> Unit = {
        trail.leave(here(), AppTab.Audio)
        audioPage = 0
        go(AppTab.Audio)
    }
    // A take of the microphone on its track (made when there is none), the permission asked first.
    val startMicTake: () -> Unit = {
        rhythmVm.trackForMicTake()?.let { id ->
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                rhythmVm.recordAudio(id)
            } else {
                audioRecordTrack = id
                audioPunch = null
                audioMicPermission.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }
    // Lot 2: the Mode simple's Clavier records « ma mélodie » into the song's melody track (the
    // first track, « Synthé », was shown before), once per visit: a track chosen there stays.
    // Once per project (kept through a rotation): a track chosen there afterwards stays.
    var melodyShownFor by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(simple, tab) {
        if (simple && tab == AppTab.Synthe && melodyShownFor != rhythmVm.projectId) {
            melodyShownFor = rhythmVm.projectId
            rhythmVm.melodyTrackId()?.let(rhythmVm::selectTrack)
        }
    }
    val goSpace: (Space) -> Unit = { sp ->
        // Report 0.22.1-5: after an export the Mix stayed on its export card, over the tracks; « Mix » touched
        // again on the Mix brings it back to the top (the faders), as coming back from another space does.
        if (sp == Space.Mix && tab == AppTab.Mixeur) mixRetaps++
        when (sp) {
            Space.Structure -> go(AppTab.Morceau)
            Space.Sons -> go(if (tab in SONS_TABS) tab else lastSons)
            Space.Mix -> go(AppTab.Mixeur)
            Space.Live -> openLive()
            // Plus always opens on its list (C18T-43: a settings page left open came back in its place).
            Space.Plus -> { toolPage = null; go(AppTab.Outils) }
        }
    }
    // Audit ultra round 1, n° 25 (seats B b, C c): a tab touched by hand folds the Guide's panel (it stayed over
    // half of « Envoyer », over « Enregistrer » of Ma voix); its bar stays, one touch from it.
    // Tour 9 (D02; seat t9-51, chapter 14 on a tablet): the same for the tuto's panel unfolded to read, while its step asks
    // for a touch: « Mix » touched by hand, the panel stayed over the strips' ▶ (« Je le fais » folds it, the tab did not).
    var tutoTabTouched by remember { mutableIntStateOf(0) }
    // CI 1224 (RemixSongEverywhereTest): the notice card lies over the screen's bottom; a tab touched by hand is another
    // screen, and the message said for the last one goes by itself (« part tout seul »). Only by hand: a message said
    // with a jump to another tab (the Remix's import) stays.
    // T17: a tab of the bar starts Retour's trail afresh (the screen of a take that runs stays one Retour away).
    val barTouched: () -> Unit = {
        guideOpen = false; tutoTabTouched++; rhythmVm.dismissNotice()
        trail.bar(here(), rhythmVm.recording.value || rhythmVm.audioRecording.value != null)
    }
    val navEntries: List<NavEntry> = if (simple) {
        SimpleTab.entries.map { st -> NavEntry("simple_${st.name}", st.label, st.hint, st.icon, selected = SimpleTab.of(tab) == st) { barTouched(); go(st.tab) } }
    } else {
        Space.entries.map { sp -> NavEntry(sp.name, sp.label, sp.hint, sp.icon, selected = tab.space == sp && tab != AppTab.Envoyer) { barTouched(); goSpace(sp) } }
    }
    androidx.activity.compose.BackHandler(enabled = showLive) { closeLive() }
    // Lot C07, CMA-80: in Pro, Retour on the Plus space (its list, or Réglages beside it on a tablet)
    // goes back to the screen it was opened from, not to the home screen. Composed before PlusSpace,
    // so a page's own Retour (phone) still wins and goes back to the list first.
    androidx.activity.compose.BackHandler(enabled = !simple && tab == AppTab.Outils) {
        toolPage = null
        trail.toolFrom = null
        go(plusFrom.takeIf { it != AppTab.Outils && it != AppTab.Live } ?: AppTab.Morceau)
    }
    // The live pads on the whole screen (from Morceau or the Live page), above everything. Leaving
    // them from Morceau, nothing set in their effects stays on unseen, and a take started there
    // ends with them (written, as leaving the Live page does); above the Live page, its effects
    // and its take stay as that page shows them.
    var showLivePads by rememberSaveable { mutableStateOf(false) }
    var padLiveWelcome by rememberSaveable(key = "pad_live_welcome") { mutableStateOf(false) }
    // Tour 6, seat A b (P5): another project opened (« Mes projets », the rebuild of the app): the « Live » project goes on in Pad
    // Live, where it is played, as « Continuer » does; any other project on its own screens.
    var padLiveFor by rememberSaveable(key = "pad_live_for") { mutableStateOf(rhythmVm.projectId) }
    if (resumedFromProjects) {
        resumedFromProjects = false
        if (rhythmVm.project.value.padLive.home) showPadLive = true
    }
    remember(rhythmVm.projectId) {
        if (padLiveFor != rhythmVm.projectId) {
            padLiveFor = rhythmVm.projectId
            showPadLive = rhythmVm.project.value.padLive.home
        }
    }
    // Audit ultra round 1, n° 3: the library's « Découper « Boys » »: the Remix of this project, over Pad Live too.
    LaunchedEffect(libraryCutAsk) {
        if (libraryCutAsk == null) return@LaunchedEffect
        if (showPadLive) leavePadLive(rhythmVm)
        showPadLive = false
        showLivePads = false
        openRemix()
    }
    // Audit ultra round 2, n° 21: « Enregistrer ma voix ou ma guitare » chosen at the first launch: the microphone's page.
    LaunchedEffect(voiceFromWelcome) {
        if (!voiceFromWelcome) return@LaunchedEffect
        voiceFromWelcome = false
        openVoice(); trail.clear()
    }
    // The controller follows the screen shown (the Live page's panel too): knobs, pads, faders, encoder.
    val controllerScreen = com.pocketstudio.app.midi.KnobScreen.of(tab.name, showLive, liveTab, showLivePads || showPadLive)
    com.pocketstudio.app.midi.KnobScreenFollower(knobsVm, controllerScreen)
    LaunchedEffect(controllerScreen) { midiVm.padsToDrums = !controllerScreen.isLive }
    // Lot D: a physical keyboard's shortcuts on every screen (space = ▶/■, Ctrl+Z, Ctrl+Maj+Z), as the top bar's buttons.
    KeyShortcuts.Handler(
        play = rhythmVm.padLive::space,
        undo = { undoAndSay(rhythmVm, context, "↶ Annuler (clavier)") },
        redo = { com.pocketstudio.app.report.Journal.action("↷ Rétablir (clavier)"); rhythmVm.redo() },
    )
    // n° 9: an Acid 303 cell recording on the Live: the keyboard plays the 303 into it.
    LaunchedEffect(Unit) {
        rhythmVm.cellRecording.collect { midiVm.keysToAcid = it?.key == com.pocketstudio.model.SongPart.ACID }
    }
    // Revue neuve (MOYEN 5): its own restartable scope, so a MIDI message recomposes the overlays, not the app.
    ControllerOverlays(midiVm, knobsVm, rhythmVm, controllerScreen, onMidiPage = tab == AppTab.Outils && toolPage == ToolPage.Midi)
    val closeLivePads = {
        if (!showLive) rhythmVm.leaveLiveEndingTake()
        showLivePads = false
    }
    // The « Ligne du temps » (opened from Morceau) takes the whole screen too.
    androidx.activity.compose.BackHandler(enabled = showTimeline && !showLive) { showTimeline = false }
    // Raised by the timeline's « Ouvrir dans Notes »: the Synthé tab shows its piano roll.
    var notesRequest by rememberSaveable { mutableIntStateOf(0) }
    // « Versions du morceau » from the Morceau tab (the Live page has its own).
    var songVersionsOpen by rememberSaveable { mutableStateOf(false) }
    if (songVersionsOpen) {
        val versionsProject by rhythmVm.project.collectAsStateWithLifecycle()
        com.pocketstudio.app.record.SongVersionsSheet(
            versionsProject,
            com.pocketstudio.app.record.SongVersionsActions(
                restore = { songVersionsOpen = false; rhythmVm.restoreSongVersionOrSay(it) }, drop = rhythmVm::dropSongVersion, close = { songVersionsOpen = false },
            ),
        )
    }
    // Phase 36: a track's name (Structure, Mon morceau) opens « Changer le son »: the kit for the
    // drums, the acid's sounds, the instrument's sheet; an audio track opens in Sons.
    var kitSheetOpen by rememberSaveable { mutableStateOf(false) }
    var acidSheetOpen by rememberSaveable { mutableStateOf(false) }
    // The bug report's journal: each screen, space or sheet shown is a line (and the transport, takes, exports).
    com.pocketstudio.app.report.JournalWatch(rhythmVm, bugVm) {
        buildList {
            add((if (simple) "Mode simple" else tab.space.name) + " › " + tab.name + (if (tab == AppTab.Outils) toolPage?.let { " › " + it.name } ?: "" else ""))
            if (tab.space == Space.Structure && !simple) add(if (partsView) "vue Parties" else "vue Ligne du temps")
            if (showProjects) add("Mes projets")
            if (showMyFiles) add("Mes fichiers")
            if (showTimeline) add("Ligne du temps plein écran")
            if (showLivePads) add("Pads live plein écran")
            if (tempoSheetOpen) add("fiche Tempo")
            if (showShare) add("Prêt à partager ?")
            if (showVideo) add("fiche Vidéo")
            soundChooserTrack?.let { add("Changer le son (piste $it)") }
            trackSheetKey?.let { add("Fiche de la piste ($it)") }
            layersTrack?.let { add("Couches (piste $it)") }
            if (songChordsOpen) add("Accords du morceau")
            if (showLibrary) add("Bibliothèque de sons")
            if (fxChannel >= 0) add("Effets (tranche $fxChannel)")
            if (songVersionsOpen) add("Versions du morceau")
            if (kitSheetOpen) add("fiche Kits")
            if (acidSheetOpen) add("fiche Sons de l'acide")
            if (helpLabels) add("étiquettes « ? »")
        }.joinToString(" · ")
    }
    val trackSound: (String) -> Unit = { key ->
        when {
            key == com.pocketstudio.model.SongPart.DRUMS -> { rhythmVm.refreshPacks(); kitSheetOpen = true }
            key == com.pocketstudio.model.SongPart.ACID -> acidSheetOpen = true
            key.startsWith("inst:") -> key.removePrefix("inst:").toIntOrNull()?.let { rhythmVm.selectTrack(it); soundChooserTrack = it }
            key.startsWith("audio:") -> { trail.leave(here(), AppTab.Audio); audioShown = key.removePrefix("audio:").toIntOrNull(); go(AppTab.Audio); audioPage = 0 }
        }
    }
    if (kitSheetOpen) {
        val kitProject by rhythmVm.project.collectAsStateWithLifecycle()
        val kitPacks by rhythmVm.packsOnPhone.collectAsStateWithLifecycle()
        val kitLib by rhythmVm.library.collectAsStateWithLifecycle()
        com.pocketstudio.app.rhythm.KitSheet(
            com.pocketstudio.app.rhythm.kitName(kitProject), rhythmVm.kitChoices(kitPacks, kitLib), rhythmVm::chooseKit, close = { kitSheetOpen = false },
            chosenId = com.pocketstudio.app.rhythm.chosenKitId(kitProject),
        )
    }
    if (acidSheetOpen) AcidSoundSheet(rhythmVm, close = { acidSheetOpen = false })
    // The top bar's mode chip: the change of mode, with what it changes.
    var modeSwitchOpen by rememberSaveable { mutableStateOf(false) }
    val simpleTracksActions = SimpleTracksActions(
        changeSound = trackSound, setVolume = rhythmVm::setChannelVolume, toggleMute = rhythmVm::toggleMute, toggleSolo = rhythmVm::toggleSolo,
        listenAlone = { key -> rhythmVm.toggleAlone(com.pocketstudio.app.rhythm.AloneTarget.ofSongKey(key), from = SimpleTracksActions.FROM) },
        listenPadAlone = { lane -> rhythmVm.toggleAlone(com.pocketstudio.app.rhythm.AloneTarget.ofKey(com.pocketstudio.model.guide.GuideTrack.pad(lane)), from = SimpleTracksActions.FROM) },
        holdAlone = rhythmVm::holdAlone,
        delete = { key ->
            when {
                key == com.pocketstudio.model.SongPart.ACID -> rhythmVm.removeAcidLine()
                key.startsWith("inst:") -> key.removePrefix("inst:").toIntOrNull()?.let(rhythmVm::deleteTrack)
                key.startsWith("audio:") -> key.removePrefix("audio:").toIntOrNull()?.let { askRemoveAudioTrack(asks, rhythmVm, it) }
            }
        },
        // Lot COQUILLE-3, DIALOG-69: « Renommer » in a Simple track's sheet names the track for real.
        rename = { key, name -> key.removePrefix("inst:").toIntOrNull()?.let { rhythmVm.renameTrack(it, name) } },
        openPro = { modeSwitchOpen = true },
        openSong = openRemix.takeIf { rhythmVm.project.value.remix.setId != null },
    )
    val learn = com.pocketstudio.app.learn.LocalLearn.current
    // G5: « Mon premier morceau » (the old Missions): its first cards, in the Guide. Audit final: on a new song,
    // from the assistant (the open one stays as it is); the song made opens with the Guide on its first cards.
    val startMissionsNow: () -> Unit = {
        helpLabels = false
        toolPage = null
        firstSongNext = true
        rhythmVm.stop()
        libraryVm.openWizard()
    }
    // Owner (2026-10-29): « Simple ou Pro ? » before any new project started from here (the welcome
    // and « Nouveau projet » ask on their own pages). The way to start waits under its key.
    var modeAsk by rememberSaveable(key = "mode_ask") { mutableStateOf<String?>(null) }
    // The Remix of « Que veux-tu faire ? » is open; the way a song goes once « Simple ou Pro ? » is answered (« Build:<set> »).
    var remixHome by rememberSaveable(key = "remix_home") { mutableStateOf(false) }
    var remixWay by rememberSaveable(key = "remix_way") { mutableStateOf<String?>(null) }
    val startMissions: () -> Unit = { modeAsk = START_MISSIONS }
    // Pad Live (n° 25): the « Live » project created the first time, then resumed (in Mes projets too). The home screen (or
    // the first launch's welcome) stays until that project is there: refused, nothing has moved (C18-parcours-01).
    val openPadLiveHome: () -> Unit = {
        openScope.launch(kotlinx.coroutines.Dispatchers.Main.immediate) {
            projectsVm.padLiveSong(rhythmVm, asked = { launch.open || !SettingsStore.state.value.guideSeen },
                refused = { padLiveChallenge = false; welcomeRefused++ }) { id ->
                trail.clear()
                launch.choose(comeBack = true)
                launch.settled()
                firstLaunchSeen()
                padLiveWelcome = true
                showPadLive = true
                if (id != rhythmVm.projectId) openProject(id)
            }
        }
    }
    // Lot B3: Pad Live chosen at the first launch: its « Live » project made and opened, as the home's card does.
    LaunchedEffect(padLiveFromWelcome) { if (padLiveFromWelcome) { padLiveFromWelcome = false; openPadLiveHome() } }
    com.pocketstudio.app.onboarding.LaunchWatch(launch, rhythmVm)
    // Drawn last, over the studio (see the end of the screen below).
    val launchChooser: @Composable () -> Unit = { com.pocketstudio.app.onboarding.LaunchChooser(rhythmVm, projectsVm, show = launchShown, simple = simple,
        hasProject = !noProject,
        actions = com.pocketstudio.app.onboarding.LaunchActions(
            // No project to continue: Retour leaves the app (« Mes projets » would only lead back here).
            // « Continuer » opens the project as a start does: its song, else its pads (OpeningTab); back from
            // the home screen to the project just left, the tab the user was on (SEA-80, continueTab).
            resume = {
                if (noProject) leaveApp() else {
                    tab = continueTab(tab, shownFor, rhythmVm.projectId, rhythmVm.project.value)
                    // The « Live » project goes on in Pad Live, where it was played (n° 25).
                    if (rhythmVm.project.value.padLive.home) showPadLive = true
                    launch.choose()
                }
            },
            // The project, then this screen, then out of the app (owner, 2026-10-29). Audit ultra round 2 (n° 15, seat B d:
            // « un message tout est sauvegardé en quittant »): said as the app goes, when it is true.
            back = {
                if (!noProject && rhythmVm.session.lastSaveError.value == null && !rhythmVm.session.unsaved.value) {
                    Toast.makeText(context, tr("Ton morceau est sauvegardé."), Toast.LENGTH_SHORT).show()
                }
                leaveApp()
            },
            newSong = { launch.choose(comeBack = true); projectsNewOnly = true; showProjects = true },
            projects = { launch.choose(comeBack = true); projectsNewOnly = false; showProjects = true },
            padLive = { padLiveChallenge = false; openPadLiveHome() },
            challenges = { padLiveChallenge = true; openPadLiveHome() },
            remix = {
                // Owner (2026-10-29): the song is separated first, outside any project; then it goes into a
                // project already there, a new one (« Simple ou Pro ? » first) or a song built on it.
                launch.choose(comeBack = true)
                remixHome = true
            },
            missions = {
                // C18T-56, V1-050: « Reprendre » takes the first song up where it is; begun, it is chosen how.
                if (!noProject && com.pocketstudio.app.onboarding.firstSongGoesOn(rhythmVm)) {
                    launch.choose()
                    toolPage = null
                    tab = AppTab.Morceau
                    guideOpen = true
                } else {
                    launch.choose(comeBack = true)
                    modeAsk = if (noProject) START_MISSIONS_NEW else START_MISSIONS
                }
            },
            // Audit ultra round 2, n° 21 (seat B b, a guitarist): the microphone's page of the project, one touch away.
            voice = if (noProject) null else ({ openScope.launch(kotlinx.coroutines.Dispatchers.Main.immediate) {
                projectsVm.listReadAfterPadLive(rhythmVm)
                if (!launch.open) return@launch
                launch.choose()
                // Audit ultra round 3, n° 19 (seat D a): after Pad Live the project open is its « Live »: the microphone goes
                // over the last song instead (its Audio page, kept across the rebuild), when there is one.
                val song = songAfterPadLive(context, rhythmVm, projectsVm)
                if (song == null) { openVoice(); trail.clear() } else {
                    audioPage = 0
                    tab = AppTab.Audio
                    tabAsked = true
                    openProject(song)
                }
            } }),
            // Audit ultra round 2 (n° 16): the welcome's « J'apprends » here too (« Simple ou Pro ? » gives its level).
            learn = {
                launch.choose(comeBack = true)
                modeAsk = START_TUTO
            },
            // SEA-76: « Reprendre le tuto · Chapitre N/M » takes the course up in its own project (gone: « J'apprends »).
            resumeTuto = { id ->
                val progress = com.pocketstudio.app.tuto.PrefsTutoStore(context).load(id)
                launch.choose(comeBack = progress == null)
                if (progress == null) modeAsk = START_TUTO else resumeTutoIn(id, progress)
            },
        ),
    ) }
    // Owner (2026-10-29): the Remix of « Que veux-tu faire ? » (RemixFromHome): « ← Accueil » goes back there.
    if (remixHomeAgain) LaunchedEffect(Unit) { remixHomeAgain = false; remixHome = true }
    if (remixHomeLeft) LaunchedEffect(Unit) { remixHomeLeft = false; remixHome = false }
    if (remixHome) {
        val closeRemixHome = {
            remixHome = false
            if (!launch.returned() && noProject) leaveApp()
            Unit
        }
        ScaledDialog(onDismissRequest = closeRemixHome, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
            androidx.compose.material3.Surface(color = Neon.Background, modifier = Modifier.fillMaxSize()) {
                val homeProjects by projectsVm.state.collectAsStateWithLifecycle()
                LaunchedEffect(Unit) { projectsVm.refresh() }
                com.pocketstudio.app.remix.RemixHomePage(
                    remixVm, homeProjects.projects, rhythmVm.projectId.takeIf { !noProject },
                    close = closeRemixHome,
                    pickSong = { pickSong.launch(arrayOf("audio/*")) },
                    downloadModel = { remixVm.downloadModel(); askNotifications() },
                    // A new project: in the last mode chosen, else the one shown (t5-05); never a second question.
                    onWay = { set, way -> remixWay = "${way.name}:${set.id}"; modeAsk = START_REMIX_WAY },
                    onProject = { set, p ->
                        remixHome = false
                        launch.settled()
                        // Step 5a: what was heard while listening (« Voix » alone) decides which parts come in muted.
                        val heard = remixVm.heardFor(set.id)
                        if (!noProject && p.id == rhythmVm.projectId) {
                            songImportFromHome = true
                            songImport = set to heard
                            openRemix()
                        } else {
                            com.pocketstudio.app.remix.RemixFromHome.put(p.id, set.id, heard)
                            openRemix()  // kept across the rebuild the other project brings
                            tabAsked = true
                            openProject(p.id)
                        }
                    },
                )
            }
        }
    }
    modeAsk?.let { way ->
        // [chosen]: the user's own choice (remembered, suggested next time); else the mode shown, taken as it is.
        val startWith: (Boolean, Boolean) -> Unit = { v, chosen ->
                modeAsk = null
                if (chosen) com.pocketstudio.app.settings.ProjectModes.choose(context, v)
                when (way) {
                    START_MISSIONS -> startMissionsNow()
                    // No project (lot 1): « Mon premier morceau » starts on a new one (the blank stand-in is never saved).
                    START_MISSIONS_NEW -> projectsVm.create(com.pocketstudio.model.guide.GuideStart.begin(Project(name = ""), com.pocketstudio.model.guide.GuideStart.FIRST),
                        failed = { projectsVm.sayOnScreen(it); backHome() }) { id ->
                        guideOpen = true
                        openProject(id)
                    }
                    START_REMIX_NEW -> projectsVm.create(Project(name = "Remix")) { id ->
                        openRemix()  // kept across the rebuild the new project brings
                        tabAsked = true
                        openProject(id)
                    }
                    START_REMIX_WAY -> {
                        val (wayName, setId) = remixWay.orEmpty().split(":", limit = 2).let { it.getOrElse(0) { "" } to it.getOrElse(1) { "" } }
                        val set = remixVm.sets.value.firstOrNull { it.id == setId }
                        val remixBy = com.pocketstudio.app.remix.RemixWay.entries.firstOrNull { it.name == wayName }
                        remixWay = null
                        if (set != null && remixBy != null) {
                            projectsVm.create(com.pocketstudio.app.remix.RemixFromHome.projectFor(set, remixBy, remixVm.heardFor(set.id)), emptyMap()) { id ->
                                remixHome = false
                                launch.settled()
                                openRemix()  // kept across the rebuild the new project brings
                                tabAsked = true
                                openProject(id)
                            }
                        }
                    }
                    START_NEW_STYLE -> {
                        // « Mon premier morceau »: the song the assistant makes now goes on with its first cards.
                        firstSongNext = rhythmVm.project.value.guide.start == com.pocketstudio.model.guide.GuideStart.FIRST
                        rhythmVm.stop()
                        libraryVm.openWizard()
                    }
                    START_TUTO -> { toolPage = null; tutoChooserOpen = true }
                }
        }
        // Benjamin's answer 3A (tour 5, chantier 5): once a mode was chosen, a new song takes it without asking (the top
        // bar's chip and the assistant's « Changer » change it). « J'apprends » still asks: there the mode is the
        // tutorial's level.
        val startIn: (Boolean) -> Unit = { v -> startWith(v, true) }
        val known = remember(way) { if (way == START_TUTO) null else com.pocketstudio.app.settings.ProjectModes.last(context) }
        // Tour 5, F d #34 (t5-05): a song from the Remix (« Faire un morceau… », « Dans un nouveau projet ») opens its
        // project at once, in the mode on screen when none was chosen yet: no second question once the song is picked.
        val shown = remember(way) { simple.takeIf { way == START_REMIX_WAY } }
        if (known != null) {
            LaunchedEffect(way) { startIn(known) }
        } else if (shown != null) {
            LaunchedEffect(way) { startWith(shown, false) }
        } else {
            com.pocketstudio.app.ui.ModeStepDialog(choose = startIn, back = {
                modeAsk = null
                // « Mes missions »: this question's « ← » shows the studio (LaunchFlowTest#myFirstSongAsksTheModeFirst).
                if (way == START_MISSIONS) launch.settled() else if (!remixHome) backHome()
            }, tuto = way == START_TUTO)
        }
    }
    // Owner (2026-10-29): each project keeps its mode. On its own screens (no start under way) the
    // open project's mode is shown, and a change of mode made there is kept with it; a mode chosen
    // for a new project that is not made after all (Retour) never sticks to the open one.
    val startingNew = showProjects || noProject || wizardUi.open || tutoChooserOpen || modeAsk != null || launch.open || !settings.guideSeen
    LaunchedEffect(rhythmVm.projectId, startingNew) {
        if (startingNew || CurrentProject.isNone(rhythmVm.projectId)) return@LaunchedEffect
        com.pocketstudio.app.settings.ProjectModes.follow(context, rhythmVm.projectId, SettingsStore.state.value.simpleMode) { rec ->
            SettingsStore.update(context) { it.copy(simpleMode = rec) }
        }
    }
    // REV-199: the open project keeps only a mode chosen on its own screens (the chip, Réglages, « Autres exports »),
    // never any change of the mode shown: a start's choice landing before its new project opens raced `follow` and
    // was written into the project still open.
    val modeChosen = remember(rhythmVm) { mutableStateOf<Boolean?>(null) }
    val keepModeHere: (Boolean) -> Unit = { v ->
        modeChosen.value = v
        if (!startingNew && !CurrentProject.isNone(rhythmVm.projectId)) com.pocketstudio.app.settings.ProjectModes.set(context, rhythmVm.projectId, v)
    }
    // C18T-56: « Autres fichiers » goes round by the full mode and Retour comes back: no mode chosen, the course keeps its level.
    val passByMode: (Boolean) -> Unit = { v ->
        keepModeHere(v)
        modeChosen.value = null
    }
    // Rapport v34, MODE-1215 D2: the window belongs to the studio. Leaving it (home, « Mes projets », a new song) closes
    // it for good: it never shows over another screen, and it does not come back with the studio.
    LaunchedEffect(startingNew) { if (startingNew) modeSwitchOpen = false }
    if (modeSwitchOpen && !startingNew) {
        com.pocketstudio.app.ui.ModeSwitchDialog(
            simple, choose = { v -> com.pocketstudio.app.settings.ProjectModes.choose(context, v); keepModeHere(v); trail.clear() }, close = { modeSwitchOpen = false },
        )
    }
    // G3: a track's sheet; its layers and its sound open over it (the sheet waits underneath).
    trackSheetKey?.let { key ->
        com.pocketstudio.app.guide.TrackSheetRoute(
            rhythmVm, key, close = { trackSheetKey = null; rhythmVm.dismissNotice() },
            changeSound = { id -> rhythmVm.selectTrack(id); soundChooserTrack = id },
            layers = { id -> rhythmVm.selectTrack(id); layersTrack = id },
            effects = { ch -> fxChannel = ch },
            reuse = { trackSheetKey = null; partsView = true; navPrefs.partsView = true; trail.leave(here(), AppTab.Morceau); go(AppTab.Morceau) },
        )
    }
    layersTrack?.let { track -> com.pocketstudio.app.sounds.PresetStars { com.pocketstudio.app.guide.LayersEditorRoute(rhythmVm, track, close = { layersTrack = null }) } }
    soundChooserTrack?.let { track ->
        SoundChooserSheet(rhythmVm, track, close = { soundChooserTrack = null }, real = realInstrumentsUi(rhythmVm, libraryVm, track) { soundChooserTrack = null })
    }
    // Phase 37: « Accords du morceau » (Morceau, Gamme et accords) and a knob's « Automatiser ».
    if (songChordsOpen) com.pocketstudio.app.session.SongChordsRoute(rhythmVm, close = { songChordsOpen = false })
    val automateTarget by rhythmVm.automateTarget.collectAsStateWithLifecycle()
    automateTarget?.let { target -> com.pocketstudio.app.mixer.AutomateLaneRoute(rhythmVm, target, close = rhythmVm::closeAutomateLane) }
    // An instrument downloaded (from the chooser or the library): the tracks waiting for it get it.
    val installedPacks by libraryVm.packs.collectAsStateWithLifecycle()
    LaunchedEffect(installedPacks.installed) { rhythmVm.instrumentsChanged() }
    if (showMyFiles) com.pocketstudio.app.export.MyExportsDialog { showMyFiles = false }
    if (showShare) {
        // T17-12: a screen opened from the sheet: Retour gives back the one it was shared from.
        val leaveShare: (AppTab) -> Unit = { to ->
            if (trail.sharedFromProjects) { trail.sharedFromProjects = false; showProjects = false; trail.fromProjects(simple) } else trail.leave(here(), to)
        }
        com.pocketstudio.app.export.ShareSheetRoute(
            rhythmVm, sharePrefs,
            // T17-16: shared from « Mes projets », closed: them again (the sheet closes first, then does what was asked).
            close = { showShare = false; if (trail.sharedFromProjects) showProjects = true },
            toStructure = { leaveShare(AppTab.Morceau); go(AppTab.Morceau) },
            // Audit final (01 M6, 05, 08): the Mode simple has no Mix: no « Voir dans Mix »; « Autres
            // exports » says it goes to the full mode, and does.
            toMixer = if (simple) null else ({ leaveShare(AppTab.Mixeur); tab = AppTab.Mixeur; mixerFocus = com.pocketstudio.app.mixer.Where.Master }),
            otherExports = {
                leaveShare(AppTab.Mixeur)
                if (simple) { SettingsStore.update(context) { it.copy(simpleMode = false) }; passByMode(false) }
                // Tour 6, seat A c (gesture 13): Pro's files keep the format chosen here (M4A), never WAV by themselves.
                carryShareFormat()
                go(AppTab.Mixeur)
                mixerFocus = com.pocketstudio.app.mixer.Where.Export
            },
            video = { showVideo = true },
            simple = simple,
            sendProject = zipSender::sendOpen,
        )
    }
    // « Vidéo pour les réseaux » (from « Prêt à partager ? »): 30 s of the song in 9:16.
    if (showVideo) com.pocketstudio.app.export.video.VideoExportRoute(rhythmVm, close = { showVideo = false })
    // The timeline (in Structure or on the whole screen): two touches on a clip open its editor on
    // that part (the track's scene there, in Sons); a curve opens in Mix.
    val openFromTimeline: (Int, String) -> Unit = { i, key ->
        val part = rhythmVm.project.value.song.getOrNull(i)
        if (part != null) {
            // The track's scene in that part, in its own editor.
            rhythmVm.showSceneToEdit(part.sceneFor(key))
            val from = here()
            showTimeline = false
            when {
                key == com.pocketstudio.model.SongPart.DRUMS -> go(AppTab.Rythme)
                key == com.pocketstudio.model.SongPart.ACID -> go(AppTab.Acide)
                key.startsWith("inst:") -> {
                    key.removePrefix("inst:").toIntOrNull()?.let(rhythmVm::selectTrack)
                    notesRequest++
                    trail.notesOfBlock = true
                    go(AppTab.Synthe)
                }
                key.startsWith("audio:") -> { audioShown = key.removePrefix("audio:").toIntOrNull(); go(AppTab.Audio); audioPage = 0 }
                // Step 5a: the song and its stems open on its card (Sons › Chanson).
                key == com.pocketstudio.model.SongPart.REMIX || com.pocketstudio.model.Remix.stemOfKey(key) != null -> openRemix()
            }
            if (tab != from.tab) trail.leave(from, tab)  // T17-09: Retour gives the timeline back
        }
    }
    // The instrument tracks for the Sons space's chips ([bar]) or for the synth screen's own use.
    // « Tuto de A à Z »: the first track hidden while it is still blank (set below, once the tutorial is known).
    var tutoHidesFirst by remember { mutableStateOf(false) }
    // Round 2, n° 25: « Réglages du son » of a track's menu, asked (each touch rings the settings once more).
    var soundSettingsAsked by remember { mutableIntStateOf(0) }
    // DIALOG-103: the sound's settings asked from the track's menu keep the whole page, until the synth is left.
    var settingsTakeTheBar by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(tab) { if (tab != AppTab.Synthe) settingsTakeTheBar = false }
    // DIALOG-82: read while the chips are built, so a sound kept under a new name shows it at once.
    val keptFavorites by rhythmVm.favorites.collectAsStateWithLifecycle()
    fun tracksUiOf(fp: Project, selected: Int, freezing: Int?, bar: Boolean): TracksUi {
        val frozen = com.pocketstudio.model.Freeze.frozenIds(fp)
        val kept = if (keptFavorites.synth.isEmpty() && keptFavorites.plaits.isEmpty()) emptyMap()
            else fp.instrumentTracks.mapNotNull { t -> rhythmVm.keptSoundName(t.id)?.let { t.id to it } }.toMap()
        return TracksUi(
            tracks = fp.instrumentTracks.filter { !((tutoHidesFirst || fp.firstTrackDeleted) && it.id == 0) },
            selected = selected,
            select = { id -> rhythmVm.selectTrack(id); go(AppTab.Synthe) },
            // Lot SONS-1, T12-70: a track added from the drums is shown, its chip selected (as a chip touched).
            add = { val p = rhythmVm.project.value; rhythmVm.addTrack(); if (rhythmVm.project.value !== p) go(AppTab.Synthe) },
            addKind = { kind, write -> val p = rhythmVm.project.value; rhythmVm.addTrackOf(kind, write); if (rhythmVm.project.value !== p) go(AppTab.Synthe) },
            rename = rhythmVm::renameTrack,
            setColor = rhythmVm::setTrackColor,
            duplicate = rhythmVm::duplicateTrack,
            remove = rhythmVm::deleteTrack,
            // Audit final (08, 01 M10): the Mode simple's tracks change their sound, name, colour;
            // effects, the track's sheet and freezing are the full mode's.
            effects = if (simple) null else ({ id -> fxChannel = com.pocketstudio.model.InstrumentTrack.mixerChannel(id) }),
            clear = rhythmVm::clearTrackNotes,
            scene = fp.sceneTitle(fp.scene),
            changeSound = { id -> rhythmVm.selectTrack(id); soundChooserTrack = id },
            soundSettings = if (simple) null else ({ id -> rhythmVm.selectTrack(id); go(AppTab.Synthe); settingsTakeTheBar = true; soundSettingsAsked++ }),
            sheet = if (simple) null else ({ id -> trackSheetKey = com.pocketstudio.app.guide.sheetKeyOf(id) }),
            freeze = if (simple) null else rhythmVm::freezeTrack,
            unfreeze = rhythmVm::unfreezeTrack,
            frozen = frozen,
            freezing = freezing,
            stale = frozen.filter { com.pocketstudio.model.Freeze.isStale(fp, it) }.toSet(),
            showBar = bar,
            simple = simple,
            addVoice = if (simple) null else ({ trail.leave(here(), AppTab.Audio); rhythmVm.addAudioTrack(); audioPage = 0; go(AppTab.Audio) }),
            addAcid = { asks.acidThere = acidPlays(fp); go(AppTab.Acide) },
            keptNames = kept,
        )
    }
    val openLaneFromTimeline: (Int) -> Unit = { lane ->
        trail.leave(here(), AppTab.Mixeur)
        showTimeline = false
        go(AppTab.Mixeur)
        mixerFocus = com.pocketstudio.app.mixer.Where.Lane(lane)
    }
    // Le Guide (docs/PLAN-GUIDE.md G2): its bar above the spaces, its panel opened from it (never
    // over what is edited: it takes its own room), « Voir le réglage » lighting the control.
    val guideVm = rhythmVm.guide
    LaunchedEffect(guideVm, simple) { guideVm.setSimple(simple) }
    // Tour 6, G2: a new language writes the Guide's step again (it stayed in the old one until the song changed).
    LaunchedEffect(guideVm, navSettings.language) { guideVm.setLanguage(navSettings.language) }
    val guideSelectedState = rememberSaveable { mutableStateOf<String?>(null) }
    var guideSelected by guideSelectedState
    val guideNoticeState = remember { mutableStateOf<String?>(null) }
    var guideNotice by guideNoticeState
    // The controls « Voir le réglage » lights, the first one on the screen (null: none).
    var guideSpot by remember { mutableStateOf<List<String>?>(null) }
    // The Scaffold's bottom bars' height (the Guide's bar, the thumb's): « Voir le réglage »'s bubble stays above them.
    var bottomBarPx by remember { mutableIntStateOf(0) }
    // CMA-104: the Guide led to the keys (« Ouvrir le clavier »): lying down there, its bar stays, the bubble names it.
    var guideLedToKeys by remember { mutableStateOf(false) }
    // Audit final: a pad's sheet the Guide asks for (the Rythme tab opens it, then forgets the request).
    var guidePad by remember { mutableStateOf<Int?>(null) }
    val guideScope = rememberCoroutineScope()
    val guideListen = remember(rhythmVm) {
        com.pocketstudio.app.guide.GuideListen(
            guideScope, project = { rhythmVm.project.value }, render = rhythmVm::renderGuideAB,
            player = com.pocketstudio.app.guide.EnginePcmPlayer(guideScope),
            pauseMusic = { if (rhythmVm.transport.value.playing) rhythmVm.togglePlay() },
            check = rhythmVm::renderGuideCheck,
        )
    }
    // G4: « À côté d'un morceau que tu aimes »: an audio file picked, then heard at the song's loudness.
    val guideReference by rhythmVm.guideReference.collectAsStateWithLifecycle()
    var guideReferenceFor by remember { mutableStateOf<Pair<String, String>?>(null) }
    val pickGuideReference = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val then = guideReferenceFor
        guideReferenceFor = null
        if (uri != null) guideScope.launch {
            if (!rhythmVm.loadGuideReference(uri)) guideNotice = tr("Ce fichier ne se lit pas : choisis un autre morceau (MP3, M4A, WAV…).")
            else if (then != null) guideListen.toggle(then.first, then.second)
        }
    }
    val guideListenOrPick: (String, String) -> Unit = { card, option ->
        val p = rhythmVm.project.value
        val action = com.pocketstudio.model.guide.GuideActions.cardOf(p, card)?.let { com.pocketstudio.model.guide.GuideActions.optionOf(p, it, option) }?.action
        if (action?.type == com.pocketstudio.model.guide.GuideAction.LISTEN && action.name == "reference" && rhythmVm.guideReference.value == null) {
            guideListen.stop()
            guideReferenceFor = card to option
            runCatching { pickGuideReference.launch(arrayOf("audio/*")) }
        } else {
            learn.stop()  // G5 review: one sound at a time (the word's example, or « Sans / Avec »)
            guideListen.toggle(card, option)
        }
    }
    DisposableEffect(guideListen) { onDispose { guideListen.stop() } }
    // « Tuto de A à Z » in this project (its progress kept per project); its examples rendered from the course, never the project.
    val tuto = remember(rhythmVm) {
        com.pocketstudio.app.tuto.TutoController(
            rhythmVm.viewModelScope, rhythmVm.projectId, rhythmVm.project, rhythmVm::tutoEdit,
            com.pocketstudio.app.tuto.PrefsTutoStore(context),
            render = { ex ->
                // Testers (lot « tuto 5 »): 8 bars each (11 s at 174), long enough to compare with a loop of 8 (a 2-bar loop goes round 4 times).
                val bars = com.pocketstudio.app.tuto.TutoController.EXAMPLE_BARS
                // Socle 2: the example on the user's own drum sounds (the style's pack once it is there, else the built-in kit).
                val kit = rhythmVm.project.value
                fun mine(q: Project) = com.pocketstudio.model.tuto.TutoChecks.withKitOf(q, kit)
                rhythmVm.renderExample(mine(ex.after), maxBars = bars, minBars = bars)?.let { after ->
                    com.pocketstudio.app.tuto.TutoController.joined(ex.before?.let { rhythmVm.renderExample(mine(it), maxBars = bars, minBars = bars) }, after)
                }
            },
            player = com.pocketstudio.app.tuto.TutoTestHooks.player ?: com.pocketstudio.app.guide.EnginePcmPlayer(rhythmVm.viewModelScope),
            pauseMusic = { if (rhythmVm.transport.value.playing) rhythmVm.togglePlay() },
            demoShow = rhythmVm::tutoDemo, demoSound = rhythmVm::tutoDemoSound,
        )
    }
    // v37.6, D1: closed with these screens. The project's ViewModel outlives them (a turn of the phone, a text size or a
    // language changed rebuild them): the course left behind went on ticking steps and opened itself again after « Quitter ».
    DisposableEffect(tuto) { onDispose { tuto.close(); rhythmVm.tutoDemo(null) } }
    TutoFollowsMode(tuto, modeChosen)
    LaunchedEffect(tutoResumeHere) { if (tutoResumeHere) { tuto.resume(); tutoResumeHere = false } }
    // Socle 2 (owner: every tutorial on its style's box of sounds): the style's pack, once on the phone, on the pads.
    val tutoKitUi by tuto.ui.collectAsStateWithLifecycle()
    val tutoPacks by (com.pocketstudio.app.tuto.TutoTestHooks.packs ?: libraryVm.packs).collectAsStateWithLifecycle()
    val tutoKitStyle = tutoKitUi?.progress?.style
    val tutoKitChoice = tutoKitUi?.progress?.kit
    // The user asked for the kit here (« Télécharger », « Mettre ces sons »): it goes on the pads once on the phone.
    var tutoKitAsked by rememberSaveable(tutoKitStyle) { mutableStateOf(false) }
    LaunchedEffect(tutoKitStyle) {
        if (tutoKitStyle != null && com.pocketstudio.app.tuto.TutoTestHooks.kitOffer && com.pocketstudio.app.tuto.TutoTestHooks.packs == null) libraryVm.refreshPacks()
    }
    // What the kit card shows, and what is done by itself (review 2026-10-29: never over a course under way).
    val tutoKitOffer = run {
        val u = tutoKitUi ?: return@run com.pocketstudio.model.tuto.TutoKit.Offer.Wait
        val target = com.pocketstudio.model.tuto.TutoTarget.of(u.progress.style)
        if (target == null || !com.pocketstudio.app.tuto.TutoTestHooks.kitOffer) return@run com.pocketstudio.model.tuto.TutoKit.Offer.Wait
        val index = (tutoPacks.index as? com.pocketstudio.app.library.IndexState.Ready)?.index?.packs
        // Read once the effect runs: the pads' sounds at that moment, not a key of it.
        com.pocketstudio.model.tuto.TutoKit.offer(target, u.progress, rhythmVm.project.value, index, tutoPacks.installed, tutoKitAsked)
    }
    // Tour 9, D17 (seat t9-75): a kit on the phone whose sounds cannot be loaded went back to the built-in sounds and its
    // card went away without a word. The lesson still goes on with the built-in sounds, and the card stays to say so,
    // its button trying again (« Mettre les sons du kit … sur les pads ») and « Plus tard » putting it away.
    var tutoKitFailed by remember(tutoKitStyle) { mutableStateOf(false) }
    // Lot F02, TUTOA-21 (tour 3, seat lotB/d: « chargement 0 % puis la carte disparaît, le kit reste Studio »): the bar
    // was the mean of the packs still missing, so it went back each time one landed, and the card went away once the last
    // one was on the phone, while its sounds still went on the pads. The packs asked for are kept: the bar runs over all of
    // them (one on the phone counts whole), and stays at 100 % until the kit is on the pads (or its failure said).
    var tutoKitPacks by remember(tutoKitStyle) { mutableStateOf<List<String>>(emptyList()) }
    var tutoKitBusy by remember(tutoKitStyle) { mutableStateOf(false) }
    val tutoKitLoad: (com.pocketstudio.model.tuto.TutoTarget) -> Unit = { target ->
        val sounds = tutoKitNamed(target, com.pocketstudio.model.tuto.TutoKit.sounds(target, tutoPacks.installed))
        tutoKitBusy = true
        rhythmVm.loadTutoKit(sounds) { ok ->
            tuto.setKit(if (ok) com.pocketstudio.model.tuto.TutoProgress.KIT_PACK else com.pocketstudio.model.tuto.TutoProgress.KIT_BUILT_IN)
            tutoKitFailed = !ok
            tutoKitBusy = false
            tutoKitPacks = emptyList()
        }
    }
    val tutoKitHeld = tutoKitPacks.isNotEmpty() && !tutoKitFailed && (tutoKitBusy ||
        tutoKitOffer == com.pocketstudio.model.tuto.TutoKit.Offer.Apply || tutoKitPacks.any { it in tutoPacks.downloading })
    val tutoKitBar: Float? = if (!tutoKitHeld) null else {
        val onPhone = tutoPacks.installed.map { it.id }.toSet()
        tutoKitPacks.sumOf { id -> (if (id in onPhone) 1f else tutoPacks.downloading[id] ?: 0f).toDouble() }.toFloat() / tutoKitPacks.size
    }
    LaunchedEffect(tutoKitOffer) {
        val style = tutoKitStyle ?: return@LaunchedEffect
        val target = com.pocketstudio.model.tuto.TutoTarget.of(style) ?: return@LaunchedEffect
        when (tutoKitOffer) {
            com.pocketstudio.model.tuto.TutoKit.Offer.BuiltIn -> tuto.setKit(com.pocketstudio.model.tuto.TutoProgress.KIT_BUILT_IN)
            com.pocketstudio.model.tuto.TutoKit.Offer.Apply -> tutoKitLoad(target)
            else -> Unit
        }
    }
    // Tour 9 (T15): the kit's card came back on every step, over the words' definitions. It shows on the step it first
    // came on; going on to another step without an answer is « Plus tard » (the built-in sounds, the card gone for good).
    val tutoKitCardUp = tutoKitFailed || tutoKitHeld || tutoKitOffer == com.pocketstudio.model.tuto.TutoKit.Offer.Ask ||
        (tutoKitOffer as? com.pocketstudio.model.tuto.TutoKit.Offer.Download)?.missing?.isNotEmpty() == true
    // BenStudio Test v36 (TUTOA-21, TUTOB-31, TUTOA-24, TUTOA-16): a jump to another chapter (« Chapitres ») is no
    // answer: the card goes with the user to that chapter, no kit chosen for them. « Suivant » in its chapter stays « Plus tard ».
    // The step is kept as « chapter/step » (no second state: AppRoot is at the JVM's method size limit). The ready step
    // hides the card (« sa carte te le propose plus loin »): leaving it is no answer, the card's first step is the next one.
    var tutoKitFirstStep by rememberSaveable(tutoKitStyle) { mutableStateOf<String?>(null) }
    val tutoKitStepNow = tutoKitUi?.let { "${it.chapter}/${it.current?.id?.takeIf { id -> id != "ready" } ?: return@let null}" }
    LaunchedEffect(tutoKitStepNow, tutoKitCardUp) {
        if (!tutoKitCardUp || tutoKitStepNow == null) return@LaunchedEffect
        val first = tutoKitFirstStep
        if (first == null || first.substringBefore('/') != tutoKitStepNow.substringBefore('/')) tutoKitFirstStep = tutoKitStepNow
        else if (first != tutoKitStepNow && !tutoKitAsked) {
            tutoKitFailed = false
            tuto.setKit(com.pocketstudio.model.tuto.TutoProgress.KIT_BUILT_IN)
        }
    }
    // « Recommencer le tuto » (owner, 2A): a new empty project, the same style and level; this one is kept.
    val restartTuto: () -> Unit = { tuto.saved?.let { startTuto(it.style, it.level, true) } }
    // The key step's own sheet, and the control « Je le fais » rings a moment.
    var tutoKeySheet by rememberSaveable { mutableStateOf(false) }
    var tutoSpot by remember { mutableStateOf<List<String>?>(null) }
    // Tour 11 (#116): it also goes dark when the space changes (an effect step now opens the Mix): a ring left on the
    // knobs went on looking for them over the Mix, and the journey recorded them « absent ».
    LaunchedEffect(tutoSpot) {
        if (tutoSpot != null) {
            val from = tab
            kotlinx.coroutines.withTimeoutOrNull(TUTO_SPOT_MS) { androidx.compose.runtime.snapshotFlow { tab }.first { it != from } }
            tutoSpot = null
        }
    }
    // Round 2, n° 25 (seat B c): the track's menu sent to its sound's settings: brought into view and ringed.
    LaunchedEffect(soundSettingsAsked) { if (soundSettingsAsked > 0) tutoSpot = listOf(SYNTH_SETTINGS_SPOT, com.pocketstudio.app.synth.SOUND_AREA_SPOT) }
    // Testers (lot « tuto 3 »): the step's control brought into view, ringed or not (its screen may take a few frames).
    // INST-2 (cause 1): each ask is its own key. A reveal asked again with the same list while the first one still ran
    // was equal to it, so the effect never restarted and drum_pages stayed where it was, under the fade.
    var tutoReveal by remember { mutableStateOf<RevealAsk?>(null) }
    // n° 20: the place of the step last brought into view, where « Montre-moi »'s finger goes.
    // F02 (TUTOB-57): stamped with its step; another step's place is never the finger's (notes, effects, key steps
    // bring nothing into view and kept the former step's place).
    var tutoPlace by remember { mutableStateOf<Pair<String?, List<String>>>(null to emptyList()) }
    LaunchedEffect(tutoReveal) {
        val ask = tutoReveal ?: return@LaunchedEffect
        val ids = ask.ids
        tutoPlace = tuto.ui.value?.current?.id to ids
        // Tour 9, series 4 (T3, jump_up « Drop 2 »): a reveal asked for the screen shown that only started once the
        // user had gone to another one (« Créer la piste » opening the keyboard) looked there for the song's buttons.
        // Leaving the screen ends it: there is nothing of it to bring into view any more.
        val from = tab
        kotlinx.coroutines.coroutineScope {
            val reveal = launch { kotlinx.coroutines.delay(100); com.pocketstudio.app.learn.revealAndCheck(spots, ids) }
            val left = launch { androidx.compose.runtime.snapshotFlow { tab }.first { it != from }; reveal.cancel() }
            reveal.join()
            left.cancel()
        }
        // A newer ask set before this one's end is kept.
        if (tutoReveal === ask) tutoReveal = null
    }
    if (tutoKeySheet) {
        val keyProject by rhythmVm.project.collectAsStateWithLifecycle()
        val keyTuto by tuto.ui.collectAsStateWithLifecycle()
        val wanted = keyTuto?.progress?.style?.let { com.pocketstudio.model.tuto.TutoTarget.of(it)?.harmony }
        if (wanted == null) tutoKeySheet = false
        else com.pocketstudio.app.tuto.TutoKeySheet(
            keyProject.harmony, wanted, rhythmVm::setHarmony, close = { tutoKeySheet = false }, demo = keyTuto?.demo != null,
        )
    }
    val tutoUi by tuto.ui.collectAsStateWithLifecycle()
    // Lot RESTES, R2 (S-g21): a tutorial's project has no style; its loudness target (engine, badge, export) is its course's.
    val courseStyle = tutoUi?.progress?.takeIf { it.active }?.style
    LaunchedEffect(courseStyle) { rhythmVm.setCourseStyle(courseStyle) }
    // « Mode retours »: the screen shown and the tutorial's step, in its event log (French, for whoever reads it).
    LaunchedEffect(tab, toolPage) { com.pocketstudio.app.retours.Retours.screen(tab.name + (toolPage?.takeIf { tab == AppTab.Outils }?.let { " › ${it.name}" } ?: "")) }
    LaunchedEffect(tutoUi?.chapter, tutoUi?.step, tutoUi == null) { com.pocketstudio.app.retours.Retours.tutoAt(tutoUi?.let(::tutoWhere) ?: "") }
    var tutoDoneSeen by remember { mutableStateOf<Set<String>?>(null) }
    LaunchedEffect(tutoUi?.progress?.done) {
        val done = tutoUi?.progress?.done ?: return@LaunchedEffect
        tutoDoneSeen?.let { seen -> (done - seen).forEach { com.pocketstudio.app.retours.Retours.event("tuto fait", it) } }
        tutoDoneSeen = done
    }
    var tutoChapters by rememberSaveable { mutableStateOf(false) }
    // The dotted cells of a drum step (Rythme), the dotted notes of a melodic one (its notes), shown the whole step.
    val tutoProject = rhythmVm.project.collectAsStateWithLifecycle().value
    LaunchedEffect(tutoUi?.current?.id, tutoProject, tutoUi == null, tutoUi?.need, tutoUi?.progress?.done, tutoUi?.progress?.level) { tuto.drawHints(tutoProject) }
    // Testers (lot « tuto 4 »): the tutorial's panel has the bottom of the screen (no floating keyboard over its
    // rings), a step ticked closes a hit's menu (its first touch on « Étape suivante » was lost closing it).
    LaunchedEffect(tutoUi == null) { com.pocketstudio.app.tuto.TutoHints.active = tutoUi != null }
    LaunchedEffect(tutoTabTouched) {
        val u = tuto.ui.value
        // Only a step « Je le fais » does (its control on a screen): a step to hear or to read stays as it was.
        if (tutoTabTouched > 0 && u != null && u.open && !u.atEnd && !u.finished && u.demo == null && !u.bravo && u.need == null &&
            u.current.spot.isNotEmpty() && u.current.id !in u.progress.done) tuto.foldForScreen()
    }
    // n° 19: a tuto or a control pointed at by the Guide: every card open, the target never folded away.
    androidx.compose.runtime.SideEffect { com.pocketstudio.ui.FoldOverride.openAll = tutoUi != null || guideSpot != null }
    DisposableEffect(Unit) { onDispose { com.pocketstudio.ui.FoldOverride.openAll = false } }
    spots.windowHeight = androidx.compose.ui.platform.LocalWindowInfo.current.containerSize.height.toFloat()
    if (tutoUi == null) spots.coverTop = Float.MAX_VALUE
    if (tutoUi == null) androidx.compose.runtime.SideEffect { com.pocketstudio.app.tuto.TutoHints.panelTop = Float.MAX_VALUE }
    // Its screens gone, the tutorial no longer runs for them (the drum grid follows the music again).
    DisposableEffect(Unit) { onDispose { com.pocketstudio.app.tuto.TutoHints.active = false } }
    LaunchedEffect(tutoUi?.progress?.done?.size) { com.pocketstudio.app.tuto.TutoHints.ticked++ }
    LaunchedEffect(tutoUi?.current?.id) {
        val place = tuto.place()
        com.pocketstudio.app.tuto.TutoHints.knobs = place?.knobs.orEmpty().toSet()
        com.pocketstudio.app.tuto.TutoHints.strip = place?.strip
        // Tour 6, seats Bb-7/Bb-8 (H5, H7): a step on the track's sound while its notes page shows: « Régler le son de la
        // piste ↓ », at the top of that page (scrolled away to the grid), brought into view by itself.
        if (place?.knobs?.isNotEmpty() == true && com.pocketstudio.app.tuto.TutoHints.soundButtonInSight) tutoReveal = RevealAsk(listOf(com.pocketstudio.app.synth.SOUND_BUTTON_SPOT))
    }
    LaunchedEffect(tutoUi?.current?.id) { com.pocketstudio.app.tuto.TutoHints.step = tutoUi?.current?.id }
    LaunchedEffect(tutoUi?.current?.id) { com.pocketstudio.app.tuto.TutoHints.swing = tuto.swingAim() }
    TutoGridHints(tuto, tutoUi, rhythmVm)
    // Testers (lot « tuto 3 »): a new step's control brought into view when it is on the screen shown (the
    // grid was all under the panel), without a ring nor another screen.
    LaunchedEffect(tutoUi?.current?.id) {
        val open = tuto.place()?.open ?: return@LaunchedEffect
        val g = com.pocketstudio.app.guide.GuideNav.go(open, rhythmVm.project.value, SettingsStore.state.value.simpleMode)
        if (g is com.pocketstudio.app.guide.GuideGo.Tab && g.tab == tab && g.spots.isNotEmpty()) tutoReveal = tutoPlaceFor(g.spots, tutoUi?.current?.check)?.let(::RevealAsk)
    }
    LaunchedEffect(tutoUi?.demo != null) { com.pocketstudio.app.tuto.TutoHints.demo = tutoUi?.demo != null }
    // The send a step asks for, dotted in the effects box (« Je le fais » opens the right one).
    LaunchedEffect(tutoUi?.current?.id, tutoUi == null) {
        com.pocketstudio.app.tuto.TutoHints.send = tuto.place()?.let { g -> g.effects?.let { ch -> g.send?.let { ch to it } } }
    }
    // « Écoute toute ta batterie »: the user's own music heard a little while (whatever started it) ticks it.
    val tutoMusicPlaying by remember(rhythmVm) { rhythmVm.transport.map { it.playing }.distinctUntilChanged() }
        .collectAsStateWithLifecycle(rhythmVm.transport.value.playing)
    LaunchedEffect(tutoMusicPlaying, tutoUi?.current?.id) {
        if (tutoMusicPlaying && tutoUi?.current?.listening == true && tuto.mineToHear()) {
            kotlinx.coroutines.delay(TUTO_MINE_HEARD_MS)
            if (rhythmVm.transport.value.playing) tuto.heardMine()
        }
    }
    // The tutorial hides the first track while it is still blank: the project starts truly empty.
    LaunchedEffect(tutoUi == null, tutoProject) { tutoHidesFirst = tutoUi != null && com.pocketstudio.model.tuto.TutoChecks.blankFirst(tutoProject) }
    if (tutoChapters) tutoUi?.let { u ->
        ScaledDialog(onDismissRequest = { tutoChapters = false }, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
            androidx.compose.material3.Surface(color = Neon.Background, modifier = Modifier.fillMaxSize()) {
                com.pocketstudio.app.tuto.TutoChapterList(
                    u, goTo = { tuto.goTo(it); tutoChapters = false },
                    setLevel = { level ->
                        SettingsStore.update(context) { it.copy(simpleMode = level == com.pocketstudio.model.tuto.TutoLevel.Facile) }
                        keepModeHere(level == com.pocketstudio.model.tuto.TutoLevel.Facile)
                        tuto.setLevel(level)
                    },
                    quit = { tuto.quit(); tutoChapters = false }, close = { tutoChapters = false },
                    restart = { tutoChapters = false; restartTuto() },
                )
            }
        }
    }
    // G4 review: a measure running stops with the panel (and when the music starts, below).
    LaunchedEffect(guideOpen) { if (!guideOpen) { guideListen.stop(); learn.stop(); guideVm.cancelMeasure(); guideOverTuto = false } }
    // Tour 6, G1 (seat A a #16: the Guide open, the thumb's « ⋮ Plus » touched, the Plus page came up under the panel):
    // the panel folds when the user goes to another screen himself (a tab, Plus, a page of Plus); its bar stays, one
    // touch from the card. The Guide's own « Voir le réglage » is not that: [guideGo] says where the panel now is.
    val guidePlace = tab to toolPage
    var guideOpenedOn by remember { mutableStateOf<Pair<AppTab, ToolPage?>?>(null) }
    LaunchedEffect(guideOpen, guidePlace) {
        when {
            !guideOpen -> guideOpenedOn = null
            guideOpenedOn == null -> guideOpenedOn = guidePlace
            guideOpenedOn != guidePlace -> guideOpen = false
        }
    }
    // Tour 6, T13 (seat D a #99: « Reprendre le tuto » and the Guide's bar, two guides under one page): while a
    // tutorial runs or waits to be resumed the Guide stays away, unless it was asked for by name ([guideOverTuto]).
    val tutoHoldsTheLine = tutoUi != null || tuto.resumable
    val guideAsked = guideOverTuto && guideOpen
    val guideFree = !tutoHoldsTheLine || guideAsked
    // G2 review: the « Sans / Avec » never plays under a take, the Live page or the song started (the
    // panel only hides there, it stays open).
    val guideQuietRec by rhythmVm.recording.collectAsStateWithLifecycle()
    // Revue neuve (MOYEN 7): only whether a take runs and the song plays (the take's level comes every
    // 50 ms, the transport often): the whole app is not recomposed for them.
    val guideQuietTaking by remember(rhythmVm) { rhythmVm.audioRecording.map { it != null }.distinctUntilChanged() }
        .collectAsStateWithLifecycle(rhythmVm.audioRecording.value != null)
    val guideQuietPlaying by remember(rhythmVm) { rhythmVm.transport.map { it.playing }.distinctUntilChanged() }
        .collectAsStateWithLifecycle(rhythmVm.transport.value.playing)
    // Le Guide keeps quiet during a take, on the Live page and on the keyboard lying down, where every dp is a key's
    // (§3.1); lying down, its panel opens on the side ([guideSide]).
    // Tour 6, G1 (seat F b #10, the 130 % seats): upright on a short screen the keys' page gives the Guide's folded bar's
    // line to its keys, as it does the thumb's bar's ([KEYS_PAGE_THUMB_BAR_DP]: 16 dp of keys in view on a 360 x 780
    // phone at 130 %, 64 without the bar). Never by the clock: a bar that left by itself seconds later (while the
    // « Voir le réglage » card pointed at it, first try) gave the page a height that moved the keys under the finger.
    val keysTakeGuideLine = tab == AppTab.Synthe && !com.pocketstudio.app.synth.NotesView.shown && !guideOpen &&
        LocalConfiguration.current.screenHeightDp < KEYS_PAGE_THUMB_BAR_DP
    val guideShown = !showLive && !liveImmersive && !showTimeline && !showLivePads && !guideQuietRec && !guideQuietTaking && !(landscape && tab == AppTab.Synthe && !guideLedToKeys) &&
        !(keysTakeGuideLine && !guideLedToKeys) && guideFree
    val guideSide = guideShown && guideOpen && landscape
    // The thumb's bar shown (see its place in the bottom bar); relecture tour 1: when it is not, the top bar keeps « Rétablir ».
    // Audit ultra round 2 (n° 11, seat B a: « Jouer » out of the thumb's reach, the bar hidden under the Guide): the Guide's
    // open panel never takes it away; the panel is the bar's height lower instead ([guidePanelHeightDp]).
    // Audit ultra round 2, n° 27 (seat B c, a foldable): on a big, squarish screen the top bar has them all; on the
    // notes, the grid takes that room. Tour 12, S-g10 (seat Ab, 8" tablet held upright): there the grid has room enough,
    // so the bar stays and ↶ does not jump to the top bar as the Notes view opens (« reste au même endroit »).
    val notesTakeTheBar = LocalConfiguration.current.let { it.smallestScreenWidthDp >= 600 && it.screenHeightDp < NOTES_KEEP_THUMB_BAR_DP }
    val thumbBarUp = !landscape && !liveImmersive && !showTimeline && !showLivePads && !showLive &&
        // DIALOG-103 (a foldable): the sound's settings asked from the track's menu too: one transport, in the top bar.
        !(tab == AppTab.Synthe && (com.pocketstudio.app.synth.NotesView.shown || settingsTakeTheBar) && notesTakeTheBar) &&
        thumbBarFits(LocalConfiguration.current.screenHeightDp) &&
        // Tour 5, chantier 4 (G6): the one exception, the keys' page on a short screen (measured, see [KEYS_PAGE_THUMB_BAR_DP]).
        !(tab == AppTab.Synthe && LocalConfiguration.current.screenHeightDp < KEYS_PAGE_THUMB_BAR_DP)
    LaunchedEffect(guideQuietRec, guideQuietTaking, showLive, guideQuietPlaying) {
        if (guideQuietRec || guideQuietTaking || showLive || guideQuietPlaying) {
            guideListen.stop()
            learn.stop()
            guideVm.cancelMeasure()
        }
        // G5 review: the song just made has been heard (the top ▶ too): « Ton morceau est prêt » is decided,
        // the Guide no longer opens on it by itself.
        if (guideQuietPlaying && com.pocketstudio.model.guide.GuideStart.welcomeCard(rhythmVm.project.value) == com.pocketstudio.model.guide.GuideStart.READY) {
            guideVm.markDone(com.pocketstudio.model.guide.GuideStart.READY, "drop")
        }
    }
    LaunchedEffect(tab) { if (tab != AppTab.Synthe) guideLedToKeys = false }
    val guideGo: (com.pocketstudio.app.guide.GuideGo) -> Unit = { g ->
        val from = here()
        // CMA-104: the keys' page keeps the Guide's bar when the Guide itself led there (its bubble names the bar).
        guideLedToKeys = g is com.pocketstudio.app.guide.GuideGo.Record || g is com.pocketstudio.app.guide.GuideGo.Notes ||
            (g is com.pocketstudio.app.guide.GuideGo.Tab && g.tab == AppTab.Synthe && g.spots.isNotEmpty())
        when (g) {
            is com.pocketstudio.app.guide.GuideGo.Tab -> {
                g.audioPage?.let { audioPage = it }
                if (g.partsView) { partsView = true; navPrefs.partsView = true }
                go(g.tab)
                g.mixer?.let { mixerFocus = it }
                // The screen whole, its control lit: the panel folds (its card stays chosen, one touch away).
                guideOpen = false
                if (g.spots.isNotEmpty()) guideSpot = g.spots
            }
            com.pocketstudio.app.guide.GuideGo.Tempo -> tempoSheetOpen = true
            com.pocketstudio.app.guide.GuideGo.Chords -> songChordsOpen = true
            // Audit final: the track the Guide picks stays picked (the Clavier's first visit no longer swaps it for the melody's).
            is com.pocketstudio.app.guide.GuideGo.Sound -> { melodyShownFor = rhythmVm.projectId; rhythmVm.selectTrack(g.track); soundChooserTrack = g.track }
            is com.pocketstudio.app.guide.GuideGo.Layers -> { melodyShownFor = rhythmVm.projectId; rhythmVm.selectTrack(g.track); layersTrack = g.track }
            com.pocketstudio.app.guide.GuideGo.Kit -> kitSheetOpen = true
            // Audit final: one pad's sound (the kick's « Autre idée de son »), on the Rythme tab.
            // C18T-43: over the page one is on; the sheet closed, one is still there.
            is com.pocketstudio.app.guide.GuideGo.Pad -> if (tab == AppTab.Rythme) guidePad = g.lane else asks.pad = g.lane
            com.pocketstudio.app.guide.GuideGo.AcidSound -> acidSheetOpen = true
            // Audit final: « Générer une ligne Acid 303 » makes the line (a song without one), then offers its sounds.
            // F01 (SEA-72): the line is written whenever the 303 has none (a bass track beside it no longer
            // stops it), then its own screen shows it under its sounds' sheet (closed, the new line in sight).
            com.pocketstudio.app.guide.GuideGo.AcidGenerate -> {
                if (com.pocketstudio.app.guide.GuideNav.needsAcidLine(rhythmVm.project.value)) rhythmVm.generateAcid()
                go(AppTab.Acide)
                guideOpen = false
                acidSheetOpen = true
            }
            is com.pocketstudio.app.guide.GuideGo.Notes -> { melodyShownFor = rhythmVm.projectId; rhythmVm.selectTrack(g.track); notesRequest++; go(AppTab.Synthe); guideOpen = false }
            com.pocketstudio.app.guide.GuideGo.WhatPlays -> { overviewCh = -1; overviewScene = -1 }
            com.pocketstudio.app.guide.GuideGo.Share -> shareStudio()
            com.pocketstudio.app.guide.GuideGo.Video -> showVideo = true
            // G5: « Ton morceau est prêt »'s « Écouter » (about 8 bars before the first Drop) and « Depuis le début ».
            is com.pocketstudio.app.guide.GuideGo.Play -> when {
                rhythmVm.project.value.song.isEmpty() -> if (!rhythmVm.transport.value.playing) rhythmVm.togglePlay()
                g.fromDrop -> rhythmVm.listenFromDrop()
                else -> rhythmVm.listenFromStart()
            }
            com.pocketstudio.app.guide.GuideGo.SongGuide -> songGuideOpen = true
            // A song in another style is a new project: « Simple ou Pro ? » first.
            com.pocketstudio.app.guide.GuideGo.NewStyle -> modeAsk = START_NEW_STYLE
            com.pocketstudio.app.guide.GuideGo.Remix -> { guideOpen = false; openRemix() }
            is com.pocketstudio.app.guide.GuideGo.Record -> {
                melodyShownFor = rhythmVm.projectId
                rhythmVm.selectTrack(g.track)
                go(AppTab.Synthe)
                guideOpen = false
                guideSpot = listOf("record_start")
            }
        }
        // The Guide led here: its panel, when it stays open, is at home on this screen (tour 6, G1). Written, not cleared:
        // a choice that changes no screen (« Écouter », the tempo) left it empty, and the next screen the user went to
        // became the panel's home (review of the lot).
        guideOpenedOn = if (guideOpen) tab to toolPage else null
        if (tab != from.tab) trail.leave(from, tab)  // T17: « Voir le réglage » is a link, Retour comes back
    }
    LaunchedEffect(guideVm) {
        guideVm.opens.collect { o -> guideGo(com.pocketstudio.app.guide.GuideNav.go(o, rhythmVm.project.value, SettingsStore.state.value.simpleMode)) }
    }
    LaunchedEffect(guideVm) { guideVm.notices.collect { guideNotice = it } }
    LaunchedEffect(tuto) {
        tuto.goes.collect { g ->
            // Tour 11, B2: the tutorial takes the screen somewhere: the Partager sheet over it closes.
            showShare = false
            g.pad?.let(rhythmVm::selectPad)
            g.bar?.let { b -> com.pocketstudio.app.tuto.TutoHints.page = Triple(g.pad ?: rhythmVm.transport.value.selectedPad, b, System.nanoTime()) }
            val simpleNow = SettingsStore.state.value.simpleMode
            when {
                g.keySheet -> tutoKeySheet = true
                g.notes != null -> {
                    melodyShownFor = rhythmVm.projectId
                    rhythmVm.selectTrack(g.notes)
                    notesRequest++
                    go(AppTab.Synthe)
                    // The next dotted note brought into view (and lit), wherever the roll was.
                    com.pocketstudio.app.tuto.TutoHints.focus++
                }
                // An effect or a send: that track's effects box, the send it asks for dotted in it.
                // On the Mix space (tour 11, #116: from Sons, the box opened over the drums' grid).
                g.effects != null -> {
                    com.pocketstudio.app.tuto.TutoHints.send = g.send?.let { g.effects to it }
                    go(AppTab.Mixeur)
                    fxChannel = g.effects
                }
                // The sound's settings (« Coupure »…) of that track, not its ready-made sounds; the knobs the step
                // names ringed (testers, lot « tuto 4 »: « Glissé » was five scrolls down, behind « Réglages avancés »).
                g.settings != null -> {
                    melodyShownFor = rhythmVm.projectId
                    rhythmVm.selectTrack(g.settings)
                    com.pocketstudio.app.tuto.TutoHints.knobs = g.knobs.toSet()
                    go(AppTab.Synthe)
                    val ids = g.knobs.map { "synth_knob_$it" } + SYNTH_SETTINGS_SPOT
                    if (g.spot) tutoSpot = ids else tutoReveal = RevealAsk(ids)
                }
                // The fader of the track the step names: the Mode simple's « Mix », else the console's strip with its
                // name (testers, lot « tuto 4 »: the first strip, the drums', was ringed for the « Accords »).
                g.strip != null -> {
                    com.pocketstudio.app.tuto.TutoHints.strip = g.strip
                    go(AppTab.Mixeur)
                    val ids = listOf(if (simpleNow) "mix_strip_${g.strip}" else "console_strip_${g.strip}")
                    if (g.spot) tutoSpot = ids else tutoReveal = RevealAsk(ids)
                }
                g.open != null -> {
                    // F01 (TUTOB-22): the 303's step opens its screen (the line written there), not only its sounds.
                    guideGo(com.pocketstudio.app.guide.GuideNav.tutoGo(g.open, rhythmVm.project.value, simpleNow))
                    // No card to close (owner: « Le Guide t'attend… » + « Compris » each time): a ring that goes by itself.
                    val lit = tutoPlaceFor(guideSpot, tuto.ui.value?.current?.check)
                    guideSpot = null
                    if (g.spot) tutoSpot = lit else tutoReveal = lit?.let(::RevealAsk)
                }
            }
        }
    }
    // Audit final: Retour closes what is over the screen (the « ? » labels, the lit control, the Guide's panel), it no
    // longer leaves the app (the Live page and the timeline keep their own, registered before: these come first).
    // A sheet or a dialog over the screen takes Retour first (its own window on the phone): never the Guide behind it.
    val sheetOver = tempoSheetOpen || songChordsOpen || songGuideOpen || showShare || showVideo || kitSheetOpen || acidSheetOpen ||
        soundChooserTrack != null || layersTrack != null || trackSheetKey != null || modeSwitchOpen
    // A window over the studio (a sheet, the assistant, « Mes projets ») takes Retour itself: the
    // studio's window has the focus only when none is over it.
    val studioFocused = androidx.compose.ui.platform.LocalWindowInfo.current.isWindowFocused
    val studioBackOn = studioFocused && !tutoKeySheet && !launch.open && !noProject && !sheetOver && !showProjects && !wizardUi.open &&
        !tutoChooserOpen && modeAsk == null && !songVersionsOpen && fxChannel < 0 && !showLibrary
    val homeBackOn = studioBackOn && (settings.guideSeen || trail.last != null)
    // T17: the last screen left through a button or a link, as it was (the music and a take go on); none left: home.
    val showPlace: (Place) -> Unit = { p ->
        if (p.simple && !SettingsStore.state.value.simpleMode) { SettingsStore.update(context) { it.copy(simpleMode = true) }; passByMode(true) }
        if (p.projects) showProjects = true else {
            toolPage = p.tool
            audioPage = p.audioPage
            showTimeline = p.timeline
            tab = p.tab
        }
    }
    val trailBack: () -> Unit = { val p = trail.back(here()); if (p != null) showPlace(p) else goHome() }
    androidx.compose.runtime.SideEffect { homeBack.value = homeBackOn; homeBackDo.value = trailBack; trail.openSong = openProject }
    // SONS-32: Retour on the synth's keys goes back to the screen it was opened from, not out of the project (its Notes
    // view, registered later in SynthScreen, closes first; the tutorial, the Guide and the labels below come first too).
    // Simple mode's « Clavier » is a tab of its own among its siblings: Retour there still goes home (Tour5BloquantsTest).
    androidx.activity.compose.BackHandler(
        enabled = studioBackOn && trail.last == null && !settings.simpleMode && tab == AppTab.Synthe && synthFrom.let { it != null && it != AppTab.Synthe } &&
            !showTimeline && !showLive && !showLivePads,
    ) { val from = synthFrom ?: AppTab.Rythme; synthFrom = null; go(from) }
    // Tour 9, F131 (t9-09, t9-55): the tutorial's panel folded over the grid (« Je le fais », its « ⌄ ») is what is open:
    // Back unfolds it, on the same tab; the project is left only by the next Back, the panel unfolded.
    val tutoFolded = homeBackOn && tutoUi?.let { !it.open && it.demo == null } == true
    androidx.activity.compose.BackHandler(enabled = tutoFolded) { tuto.toggleOpen() }
    val guideTakesBack = !sheetOver && (guideOpen && guideShown || guideSpot != null)
    androidx.activity.compose.BackHandler(enabled = guideTakesBack) { if (guideSpot != null) guideSpot = null else guideOpen = false }
    // F01, SEA-83 (« perdu », the song's name on « Envoyer » being typed): Retour drops the keyboard, never the project.
    val studioTyping = typingBack()
    val guideActions = guidePanelActions(
        rhythmVm, learn, guideListen, guideOpenState, guideNoticeState, guideSelectedState, trackSheetKeyState, guideListenOrPick,
    ) { guideReferenceFor = null; runCatching { pickGuideReference.launch(arrayOf("audio/*")) } }
    val aloneNow by rhythmVm.alone.collectAsStateWithLifecycle()
    val aloneCard = aloneNow?.from?.takeIf { it.startsWith("card:") }?.removePrefix("card:")
    // The sheets where a sound is changed keep « Écouter seul » going (« Autre idée de son » opens them).
    com.pocketstudio.app.rhythm.HoldAlone(kitSheetOpen || acidSheetOpen || soundChooserTrack != null || layersTrack != null, rhythmVm::holdAlone)
    // Another screen (a tab, Mes projets, the Live page, the timeline, the library): « Écouter seul » stops.
    LaunchedEffect(tab, showProjects, showLive, showTimeline, showLivePads, showLibrary) {
        rhythmVm.stopAlone()
    }
    val studioBackground = Neon.Background
    // The beat the lights of what plays breathe on (the Play button): polled on each frame of the
    // song only, read while drawing; this screen never recomposes with it.
    val breathTransport = rhythmVm.transport.collectAsStateWithLifecycle()
    val breathProject = rhythmVm.project.collectAsStateWithLifecycle()
    val breath = com.pocketstudio.ui.rememberBreath(
        playing = { breathTransport.value.playing },
        step = { if (com.pocketstudio.engine.NativeEngine.isAvailable) com.pocketstudio.engine.NativeEngine.absoluteStep() else -1 },
        bpm = { breathProject.value.tempoBpm.toFloat() },
    )
    // Mode simple: « Partager » is a tab; the rest of the app on the Plus page, the same as Pro's (tour 5, chantier 5, G15:
    // a menu of twelve bare lines without the Recette before), from the top bar's ⋮ and the thumb's « Plus » (n° 21).
    val simpleMore: (() -> Unit)? = if (!simple) null else ({
        if (tab != AppTab.Outils) plusFrom = tab
        toolPage = null
        trail.toolFrom = null
        go(AppTab.Outils)
    })
    androidx.compose.runtime.CompositionLocalProvider(com.pocketstudio.app.learn.LocalSpots provides spots, com.pocketstudio.ui.LocalBreath provides breath) { FoundAgain(rhythmVm, libraryVm) {
    // A new mode draws every screen again (their names and words change; the project does not).
    androidx.compose.runtime.key(simple) {
    Box(Modifier.fillMaxSize().then(studioTyping)) {
    // Tour 9 (D02, D13, D14): the screen's top bar ends here and the tuto panel's bottom is there (window px, neither depends
    // on the panel's height): the panel never takes more than what leaves the screen its least room ([TutoPanel]'s ceiling).
    var tutoTopEnd by remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    // Lot C01 (SONS-48): where the top bar ends in the box, for the line laid over the page's top.
    var topBarEnd by remember { androidx.compose.runtime.mutableIntStateOf(0) }
    // Lot C09 (CMA-29, SEA-04): where the top bar's own row ends (the lines under it not counted), for « Fait : … ».
    var topRowTop by remember { androidx.compose.runtime.mutableIntStateOf(0) }
    var topRowHeight by remember { androidx.compose.runtime.mutableIntStateOf(-1) }
    var tutoPanelEnd by remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    Scaffold(
        // « Mes projets » is a dialog above: behind it, a plain background, so the studio never flashes
        // through while the screens are rebuilt on another project; « Que veux-tu faire ? » is drawn over it
        // (and TalkBack does not read the studio under it).
        modifier = Modifier.studioCover(showProjects || switching || studioCovered, studioBackground)
            .then(if (studioCovered) Modifier.clearAndSetSemantics {} else Modifier)
            // Tour 9, F111: the next touch or swipe lets « Fait : … · Annuler » go (its 6 s stay for no touch).
            .letDoneGoAtNextTouch(rhythmVm.done, rhythmVm::dismissDone),
        containerColor = Neon.Background,
        // One under the other (the slot alone would draw them on top of each other).
        topBar = { Column(Modifier.onGloballyPositioned { tutoTopEnd = it.boundsInWindow().bottom; topBarEnd = it.boundsInParent().bottom.toInt(); topRowTop = it.boundsInParent().top.toInt() }) {
            if (!showLive && !showTimeline && !showLivePads && !com.pocketstudio.app.remix.cutOnScreen.value) {
            val topProject by rhythmVm.project.collectAsStateWithLifecycle()
            val topTransport by rhythmVm.transport.collectAsStateWithLifecycle()
            val topUndo by rhythmVm.session.canUndo.collectAsStateWithLifecycle()
            val topRedo by rhythmVm.session.canRedo.collectAsStateWithLifecycle()
            val topRecording by rhythmVm.recording.collectAsStateWithLifecycle()
            val topRecordInto by rhythmVm.recordInto.collectAsStateWithLifecycle()
            val topTake by rhythmVm.audioRecording.collectAsStateWithLifecycle()
            val topSaving by rhythmVm.takeSaving.collectAsStateWithLifecycle()
            val topPerformance by rhythmVm.take.collectAsStateWithLifecycle()
            // No undo during a take (or while it is written): it could remove the track it goes to;
            // a performance on the Live page undoes in one step once written.
            val undoable = !topRecording && topTake == null && !topSaving && !topPerformance.running
            // "✓ Enregistré" only once nothing waits to be written.
            val topUnsaved by rhythmVm.session.unsaved.collectAsStateWithLifecycle()
            // On the Audio tracks screen (or during a take) the ● is the microphone's.
            val micMode = (tab == AppTab.Audio && audioPage == 0) || topTake != null
            // Tour 5, chantier 4 (2B): which of the two ▶ shows ■, « ▶ cette partie » (the part looped) or « ▶ le morceau ».
            val topLoopPart by rhythmVm.loopPart.collectAsStateWithLifecycle()
            val plays = namedPlays(topTransport.playing, topLoopPart, topProject.song.isNotEmpty(), topRecording || topTake != null)
            Box(Modifier.onSizeChanged { topRowHeight = it.height }) {
            TopBar(
                TopBarUi(
                    com.pocketstudio.model.DefaultNames.shown(topProject.name), topTransport.playing, topUndo && undoable, topRedo && undoable, topRecording || topTake != null,
                    micTake = micMode,
                    recordLabel = recordLabelOf(tab, micMode, topRecording || topTake != null),
                    // The Audio tracks screen records on the scene shown: it can be changed from there.
                    // Audit final (20 M16): the Mode simple's bar is lighter: no part chip (the editors'
                    // header picks the part), no redo (↶ stays).
                    // Lying down the editors' header gives its line to the editor: the chip stays there.
                    scene = if ((!simple || landscape) && (tab in SCENE_TABS || (tab == AppTab.Audio && audioPage == 0))) sceneChip(topProject) else null,
                    // Audit ultra round 1 (n° 26): the Mode simple too, once ↶ was used (« Rétablir » was nowhere).
                    redo = !simple || (topRedo && undoable),
                    mode = simple,
                    // Relecture tour 1 (intégration): no thumb's bar (the Guide's panel open on a phone under 820 dp):
                    // « Rétablir » keeps its place here, in Simple as in Pro, once there is something to redo.
                    redoFirst = !thumbBarUp && topRedo && undoable,
                    // Audit ultra round 2 (n° 15): the Mode simple's ↶ at the thumb only, its room to the name and « Sauvegardé ».
                    undo = !(simple && thumbBarUp),
                    // Report 0.22.1: the thumb's bar has ↶ and ↷: up here ↶ only beside ↷.
                    undoAtThumb = thumbBarUp,
                    saved = saveError == null && !topUnsaved,
                    recordInto = topRecordInto?.let { topProject.sceneTitle(it) },
                    partPlaying = plays.part, songPlaying = plays.song,
                    // No thumb's bar: « ▶ le morceau » up here too.
                    songButton = !thumbBarUp,
                ),
                TopBarActions(
                    projects = { showProjects = true }, rename = { renamingProject = true },
                    undo = { undoAndSay(rhythmVm, context, "↶ Annuler") },
                    redo = { com.pocketstudio.app.report.Journal.action("↷ Rétablir"); rhythmVm.redo() },
                    togglePlay = rhythmVm::togglePart,
                    playSong = rhythmVm::toggleWholeSong,
                    toggleRecord = {
                        when {
                            // From the synth the take is a played phrase (a one-bar loop grows to four first);
                            // from the 303, its knobs; from Rythme the pads.
                            // Audit ultra round 1 (n° 30, seats A d, C c): where nothing is played (Mon morceau,
                            // Mixeur, Envoyer…) the ● asks what to record: a melody on the keys, the pads, or the
                            // microphone (a voice, a guitar): it opened the keys when a guitar was meant.
                            // Round 2, n° 21 (seat B b, a guitarist: on Rythme it recorded the pads only): asked
                            // on every tab, the tab's own source first, the microphone always there.
                            !micMode && !topRecording -> recordChoice = true
                            !micMode -> rhythmVm.recordTake(takeSourceOf(tab))
                            topTake != null -> rhythmVm.stopAudioRecording()
                            // C18T-43: the Mode simple asks here too; the Pro's page says it (VoiceDotLine).
                            !topSaving -> if (simple) recordChoice = true else startMicTake()
                        }
                    },
                    selectScene = rhythmVm::selectScene, newScene = rhythmVm::newScene,
                    // Tour 9, D10: « Renommer » in the « A ▾ » menu names the part, as Structure does.
                    renameScene = rhythmVm::renameScene,
                    canRemoveScene = rhythmVm::canRemoveScene,
                    removeScene = rhythmVm::removeEmptyScene,
                    share = shareStudio,
                    mode = { modeSwitchOpen = true },
                    // Mode simple: « Envoyer » is a tab; the rest of the app in « ⋯ ».
                    more = simpleMore,
                ),
            )
            }
            if (recordChoice) {
                com.pocketstudio.app.record.RecordChoiceDialog(
                    keys = { trail.leave(here(), AppTab.Synthe); go(AppTab.Synthe); if (simple) rhythmVm.recordMelodyTake() else rhythmVm.recordTake(com.pocketstudio.app.record.TakeSource.KEYS) },
                    pads = { trail.leave(here(), AppTab.Rythme); go(AppTab.Rythme); rhythmVm.recordTake(com.pocketstudio.app.record.TakeSource.PADS) },
                    mic = { openVoice(); startMicTake() },
                    dismiss = { recordChoice = false },
                    vm = rhythmVm,
                    first = if (tab in RECORD_BAR_TABS) takeSourceOf(tab) else null,
                    acid = if (tab == AppTab.Acide) ({ rhythmVm.recordTake(com.pocketstudio.app.record.TakeSource.ACID) }) else null,
                )
            }
            // The tempo, where the song is and « ⟳ Partie », the solo banner; the tempo sheet.
            UnderTopBar(
                rhythmVm, tempoOpen = tempoSheetOpen, setTempoOpen = { tempoSheetOpen = it },
                renaming = false, closeRename = {},
                helpOn = helpLabels, toggleHelp = { helpLabels = !helpLabels },
                reportBug = { reportBug("appui long sur « ? »") },
                loopChip = !simple,
            )
            // After a crash, a discreet line rather than a window: the report opens with the crash in it.
            val crashText = pendingCrash
            if (crashText != null) {
                com.pocketstudio.app.report.CrashBanner(
                    send = {
                        bugVm.request("plantage", crash = crashText, crashJournal = com.pocketstudio.app.report.CrashReporter.crashJournal())
                        mainVm.dismissCrash()
                    },
                    dismiss = mainVm::dismissCrash,
                    modifier = Modifier.windowInsetsPadding(SIDE_INSETS),
                )
            }
            if (saveError != null) {
                // Audit 14: a full phone said as such, any other failure with its own words.
                val error = saveError
                Text(
                    if (error == null || error.isStorageFull()) {
                        tr("Sauvegarde impossible (mémoire pleine ?). Tes dernières modifications ne sont pas encore sauvegardées. Pour faire de la place : Mes projets › Corbeille › Vider la corbeille.")
                    } else {
                        tr("Sauvegarde impossible (%s). Tes dernières modifications ne sont pas encore sauvegardées : l'appli réessaie à la prochaine modification.", error.forUser())
                    },
                    color = Color.Black,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.fillMaxWidth().background(Neon.Amber).windowInsetsPadding(SIDE_INSETS).padding(8.dp)
                        .testTag("save_error"),
                )
            }
            // A take started from the top bar on a tab without its own record bar: its count-in, its
            // counter and the choice after it (Garder, Remettre en rythme, Refaire), under the bar.
            // A take that ended with nothing played, on a tab without its own record bar: said here.
            val stripEmpty by rhythmVm.takeEmpty.collectAsStateWithLifecycle()
            if (stripEmpty && tab !in RECORD_BAR_TABS) {
                Text(
                    tr("Rien n'a été joué pendant la prise."), style = MaterialTheme.typography.bodySmall, color = Neon.Amber,
                    modifier = Modifier.fillMaxWidth().background(Neon.Surface).windowInsetsPadding(SIDE_INSETS).padding(horizontal = 12.dp, vertical = 6.dp).testTag("take_empty"),
                )
            }
            val stripTake by rhythmVm.noteTake.collectAsStateWithLifecycle()
            if (stripTake != null && tab !in RECORD_BAR_TABS) {
                val source = stripTake?.source ?: takeSourceOf(tab)
                com.pocketstudio.app.record.RecordBar(
                    com.pocketstudio.app.record.recordBarUi(rhythmVm, tr("Enregistrer"), source),
                    com.pocketstudio.app.record.recordBarActions(rhythmVm, source),
                    modifier = Modifier.windowInsetsPadding(SIDE_INSETS).padding(horizontal = 8.dp, vertical = 4.dp),
                    compact = true,
                )
            }
            }
        } },
        // The notice and the Guide's bubble take a room of their own (C18T-43): they stay until « Compris », and hid what they lay on.
        // Not the short word below, which goes by itself:
        // « Fait : … Annuler »: laid over the top bar after the Scaffold (lot C09). A line of its own in the bottom bar
        // (tour 6, N15, tried) took room from the page and gave it back six seconds later, and the page moved under the
        // finger (replay t4-26); floating over the page's foot it hid the keys and « Mes fichiers » (CMA-29, SEA-04).
        bottomBar = {
            BarsUnderCard(asks, { bottomBarPx = it }) {
                // SEA-63: renaming the song (a long press on its name, from any page, Envoyer too): the field and « OK » at thumb reach.
                if (renamingProject) {
                    val renameProject by rhythmVm.project.collectAsStateWithLifecycle()
                    RenameAtThumb(renameProject.name, closeRename = { renamingProject = false },
                        rename = { name -> openScope.launch { rhythmVm.renameProject(name); rhythmVm.flushNow(); projectsVm.refresh() } })
                }
                // Le Guide: its bar, or its panel (a third of a phone's height, half a tablet's). It
                // keeps quiet during a take, on the Live page and on the keyboard lying down, where
                // every dp of height is a key's (§3.1: it is quiet while the keys are played).
                // « Tuto de A à Z »: its panel takes the Guide's place while it runs.
                val tutoNow = tutoUi
                if (guideAsked && guideShown) {
                    // N1: the Guide asked for by name has the tutorial's line until it is folded.
                } else if (tutoNow != null && !showLive && !showLivePads && !showTimeline) {
                    val tutoProject by rhythmVm.project.collectAsStateWithLifecycle()
                    val tutoTransport by rhythmVm.transport.collectAsStateWithLifecycle()
                    // « Écouter ton résultat »: only once there is something of the user's to hear.
                    val mine = tutoProject.drums.lanes.any { it.hits.isNotEmpty() } || tutoProject.track(0).notes.notes.isNotEmpty() ||
                        tutoProject.tracks.any { it.notes.notes.isNotEmpty() }
                    val mineFirst = tutoNow.current.listening && com.pocketstudio.app.tuto.TutoController.mineFor(tutoNow.current, tutoProject)
                    // Socle 2: « Télécharger le kit <style> (taille) » / « Plus tard », while the style's pack is not on the phone;
                    // « Mettre ces sons » / « Plus tard » when it is but the course is under way (never put in silence).
                    val kitTarget = com.pocketstudio.model.tuto.TutoTarget.of(tutoNow.progress.style)
                    val kitMissing = (tutoKitOffer as? com.pocketstudio.model.tuto.TutoKit.Offer.Download)?.missing.orEmpty()
                    val kitLoading = kitMissing.mapNotNull { tutoPacks.downloading[it.id] }
                    // Audit ultra round 3, n° 28 (third time; rounds 1 and 2 put a 1 s guard on it): the card came with the
                    // catalogue while the user read and took the panel's place; the touch meant for « Lire la suite » or
                    // « Écouter l'exemple » seconds later landed on it. It is now a block at the end of the step's words,
                    // inside the panel: the panel, its words and its buttons never move or go away for it.
                    val kitCard = kitTarget != null && (kitMissing.isNotEmpty() || tutoKitOffer == com.pocketstudio.model.tuto.TutoKit.Offer.Ask || tutoKitFailed || tutoKitHeld)
                    val kitBlock: (@Composable () -> Unit)? = if (!kitCard) null else { {
                        val loading = kitLoading
                        val bar = tutoKitBar ?: if (loading.isEmpty()) null else loading.sum() / kitMissing.size
                        com.pocketstudio.app.tuto.TutoKitCard(
                            style = com.pocketstudio.app.tuto.tutoText(kitTarget.style.name),
                            size = tr("%d Mo", ((kitMissing.sumOf { it.sizeBytes } + 500_000) / 1_000_000).coerceAtLeast(1)),
                            progress = bar,
                            error = if (tutoKitFailed) tr("Le kit n'a pas pu se charger : le tuto garde les sons intégrés.") else withoutQueue(tutoPacks.message)?.takeIf { bar == null },
                            download = {
                                if (tutoKitFailed) {
                                    tutoKitLoad(kitTarget)
                                } else {
                                    tutoKitAsked = true
                                    tutoKitPacks = kitMissing.map { it.id }
                                    kitMissing.forEach { libraryVm.downloadPack(it.id) }
                                }
                            },
                            later = { tutoKitPacks = emptyList(); if (tutoKitFailed) tutoKitFailed = false else tuto.setKit(com.pocketstudio.model.tuto.TutoProgress.KIT_BUILT_IN) },
                            onPhone = kitMissing.isEmpty() && !tutoKitHeld,
                        )
                    } }
                    com.pocketstudio.app.tuto.TutoPanel(
                        tutoNow, tuto.canShow(),
                        com.pocketstudio.app.tuto.TutoActions(
                            listen = tuto::listen, doIt = tuto::doIt, showMe = { tuto.showMe() }, stopDemo = tuto::stopDemo,
                            // « Créer la piste Basse » brings another screen: the guard is armed at once, at the touch that
                            // did it (armed by the tab's change only, it came more than CAUSE_MS after the touch on the bench
                            // in round 1's integration, and Lucas's second touch wrote a note again).
                            need = { tuto.fulfilNeed(); DoubleTouchGuard.screenChanged(android.os.SystemClock.uptimeMillis()) },
                            markDone = tuto::markDone,
                            toggle = tuto::toggleOpen, next = tuto::next, previous = tuto::previous,
                            chapters = { tutoChapters = true }, quit = tuto::quit, restart = restartTuto,
                            playMine = {
                                tuto.stopListening()
                                if (rhythmVm.project.value.song.isNotEmpty()) rhythmVm.toggleSong() else rhythmVm.togglePlay()
                            },
                            goTo = { c, i -> tuto.goTo(c, i) }, leaveEnd = tuto::leaveEnd,
                        ),
                        // n° 19: what the panel covers; a control revealed goes above it.
                        modifier = (if (landscape) Modifier.navigationBarsPadding() else Modifier)
                            .onGloballyPositioned {
                                spots.coverTop = if (landscape) Float.MAX_VALUE else it.boundsInWindow().top
                                com.pocketstudio.app.tuto.TutoHints.panelTop = spots.coverTop
                                tutoPanelEnd = it.boundsInWindow().bottom
                            },
                        ceiling = with(androidx.compose.ui.platform.LocalDensity.current) {
                            if (landscape || tutoPanelEnd <= tutoTopEnd) androidx.compose.ui.unit.Dp.Infinity
                            else (tutoPanelEnd - tutoTopEnd).toDp() - com.pocketstudio.app.tuto.TUTO_SCREEN_LEAST * fontScale.coerceIn(1f, 2f)
                        },
                        // Tour 9, T24: unfolded, the panel stays under the top bar (its tempo chip).
                        room = with(androidx.compose.ui.platform.LocalDensity.current) {
                            if (landscape || tutoPanelEnd <= tutoTopEnd) androidx.compose.ui.unit.Dp.Infinity else (tutoPanelEnd - tutoTopEnd).toDp()
                        },
                        map = remember(tutoNow.progress.style) { com.pocketstudio.app.tuto.tutoMap(tutoNow.progress.style) },
                        mine = mine, minePlaying = tutoTransport.playing, mineFirst = mineFirst,
                        kit = kitBlock,
                        // Tour 11, P055: « Plus tard » touched, the pads keep the app's sounds: the ready step says so.
                        kitAway = kitTarget != null && com.pocketstudio.model.tuto.TutoKit.away(
                            kitTarget, tutoNow.progress, (tutoPacks.index as? com.pocketstudio.app.library.IndexState.Ready)?.index?.packs,
                        ),
                        // n° 29 (round 3): each pad the step names, by the name its pad shows.
                        names = { com.pocketstudio.app.tuto.tutoPadNames(it, tutoProject) },
                    )
                } else if (tuto.resumable && !showLive && !showLivePads && !showTimeline && !com.pocketstudio.app.remix.cutOnScreen.value) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        // Tour 9 F019: a tutorial finished has nothing to resume (« Recommencer » only).
                        if (!com.pocketstudio.app.tuto.tutoCourseFinished(tuto.saved)) TextButton(onClick = tuto::resume, modifier = Modifier.weight(1f).heightIn(min = 40.dp).testTag("tuto_resume")) {
                            Text(tr("Reprendre le tuto"), color = Neon.Cyan)
                        }
                        TextButton(onClick = restartTuto, modifier = Modifier.weight(1f).heightIn(min = 40.dp).testTag("tuto_restart_quit")) {
                            Text(com.pocketstudio.app.tuto.restartTutoLabel(), color = Neon.TextSecondary)
                        }
                    }
                }
                // Tour 5, chantier 4 (G6): a wide but short screen (the Tab A11 upright at 130 %) folds the Guide's line into a
                // pill at the thumb's bar's end: its 48 dp go to the page (the second row of steps above the fold).
                val guideConfig = LocalConfiguration.current
                // Tour 12, T12-18 (fr, it, nl, 130 %: the pads' last row cut by the Guide's bar, the notes' grid under it): on a
                // phone the pads' page and the notes' grid take the screen's height, so the folded Guide is the pill there too.
                // GUIDE-4 garde: at 200 % (de: « Rückgängig », « Wiederholen ») the thumb's bar has no room for the pill.
                val pageTakesGuideLine = guideConfig.smallestScreenWidthDp < 600 &&
                    guideConfig.screenWidthDp / guideConfig.fontScale >= PILL_ROOM_DP &&
                    ((simple && tab == AppTab.Rythme) || (tab == AppTab.Synthe && com.pocketstudio.app.synth.NotesView.shown) || com.pocketstudio.app.remix.cutOnScreen.value)
                val guideInThumb = thumbBarUp && (pageTakesGuideLine ||
                    (guideConfig.screenHeightDp < GUIDE_PILL_BELOW_DP && guideConfig.screenWidthDp >= GUIDE_PILL_FROM_WIDTH_DP))
                val guidePill = guideShown && !guideSide && !guideOpen && guideInThumb
                if (guideShown && !guideSide && !guidePill) {
                    val guideUi by guideVm.ui.collectAsStateWithLifecycle()
                    if (guideOpen) {
                        val listening by guideListen.state.collectAsStateWithLifecycle()
                        val config = LocalConfiguration.current
                        com.pocketstudio.app.guide.GuidePanel(
                            guideUi, guideSelected, listening, guideNotice, guideActions,
                            height = guidePanelHeightDp(config.screenHeightDp, config.smallestScreenWidthDp, thumbBarUp, guideUi.loading).dp,
                            modifier = if (landscape) Modifier.navigationBarsPadding() else Modifier,
                            reference = guideReference?.name,
                            aloneCard = aloneCard,
                        )
                    } else {
                        com.pocketstudio.app.guide.GuideBar(
                            guideUi, open = false, toggle = guideActions.toggle,
                            modifier = if (landscape) Modifier.navigationBarsPadding() else Modifier,
                        )
                    }
                }
                // Audit ultra round 1 (n° 21): ▶, ↶, ↷, the tempo and Partager / « ⋯ » at the thumb, above the tabs (the top
                // bar keeps them); upright only (lying down the phone is held with two hands) and on a screen tall enough.
                // Audit ultra round 2 (n° 11): under the Guide's open panel too (the panel gives the bar its room).
                if (thumbBarUp) {
                    val thumbProject by rhythmVm.project.collectAsStateWithLifecycle()
                    val thumbTransport by rhythmVm.transport.collectAsStateWithLifecycle()
                    val thumbUndo by rhythmVm.session.canUndo.collectAsStateWithLifecycle()
                    val thumbRedo by rhythmVm.session.canRedo.collectAsStateWithLifecycle()
                    val thumbRecording by rhythmVm.recording.collectAsStateWithLifecycle()
                    val thumbTake by rhythmVm.audioRecording.collectAsStateWithLifecycle()
                    val thumbSaving by rhythmVm.takeSaving.collectAsStateWithLifecycle()
                    val thumbPerformance by rhythmVm.take.collectAsStateWithLifecycle()
                    // As the top bar's: no undo during a take (or while it is written).
                    val thumbUndoable = !thumbRecording && thumbTake == null && !thumbSaving && !thumbPerformance.running
                    val thumbLoopPart by rhythmVm.loopPart.collectAsStateWithLifecycle()
                    // COQUILLE-6, SEA-42 (Pro): « Morceaux » at the thumb, at the bar's start as the top bar's folder is at
                    // its start; the other buttons keep their places (a « Morceaux » at the end slid the tempo under them).
                    Row(
                        Modifier.fillMaxWidth().background(lerp(Neon.Background, Color.Black, 0.06f)).padding(start = if (simple) 0.dp else 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                    if (!simple) ThumbProjectsButton { projectsNewOnly = false; showProjects = true }
                    Box(Modifier.weight(1f)) {
                    ThumbBar(
                        ThumbBarUi(
                            playing = thumbTransport.playing, canUndo = thumbUndo && thumbUndoable, canRedo = thumbRedo && thumbUndoable,
                            tempoBpm = thumbProject.tempoBpm.roundToInt(), redoAlways = !simple,
                            songPlaying = namedPlays(thumbTransport.playing, thumbLoopPart, thumbProject.song.isNotEmpty(), thumbRecording || thumbTake != null).song,
                        ),
                        ThumbBarActions(
                            undo = { undoAndSay(rhythmVm, context, "↶ Annuler") },
                            redo = { com.pocketstudio.app.report.Journal.action("↷ Rétablir"); rhythmVm.redo() },
                            togglePlay = rhythmVm::toggleWholeSong,
                            tempo = { tempoSheetOpen = true },
                            more = simpleMore,
                            share = shareStudio,
                        ),
                        guide = if (!guidePill) null else { m ->
                            val guideUi by guideVm.ui.collectAsStateWithLifecycle()
                            com.pocketstudio.app.guide.GuidePill(guideUi, guideActions.toggle, m)
                        },
                    )
                    }
                    }
                }
                // Phase 36: the five spaces (or the Mode simple's four tabs); lying down, the rail on the side.
                if (!landscape && !liveImmersive && !showTimeline && !showLivePads) SpaceBar(navEntries)
            }
        },
    ) { padding ->
        if (showLivePads) {
            // Drawn above the page it was opened from, which stays as it was (its scroll, its tab).
            Box(Modifier.fillMaxSize().zIndex(1f)) {
                LivePadsRoute(
                    rhythmVm, lifecycleOwner, close = closeLivePads,
                    openEffects = { fxChannel = it },
                    padsActions = com.pocketstudio.app.session.LivePadsActions(
                        opened = { rhythmVm.fillLiveStarter(libraryVm::liveStarter) },
                        tap = rhythmVm::toggleLive,
                        stopAll = rhythmVm::cutEverything,
                        edit = { liveEditing = it },
                        setSize = rhythmVm::setLiveSize,
                        library = { pad -> rhythmVm.dismissSampleError(); libraryLive = pad; showLibrary = true },
                        browse = { pad, mine -> rhythmVm.dismissSampleError(); libraryLive = pad; libraryMine = mine; showLibrary = true },
                        record = recordLivePad,
                        stopRecord = rhythmVm::stopRecording,
                        clear = rhythmVm::clearLive,
                        keep = { rhythmVm.keepLivePadInLibrary(it) },
                    ),
                )
            }
        }
        if (showLive) {
            Row(Modifier.padding(padding).fillMaxSize()) {
            if (landscape && !liveImmersive) SpaceRail(navEntries)
            Box(Modifier.weight(1f).fillMaxHeight()) {
                LiveRoute(
                    rhythmVm, lifecycleOwner, close = closeLive, onTab = { liveTab = it.name },
                    cellLibrary = { key, scene -> rhythmVm.dismissSampleError(); libraryCell = com.pocketstudio.app.live.LiveCell(key, scene).save(); libraryMine = true; showLibrary = true },
                    under = {
                        // Lot 2: the « ? » on the Live page too (its bar replaces the one that carries it elsewhere).
                        PositionStrip(
                            // Lot 4d: the tempo is in the Live page's own bar (« − 113 + »), not here twice.
                            rhythmVm, tempoOpen = tempoSheetOpen, setTempoOpen = { tempoSheetOpen = it }, showTempo = false,
                            helpOn = helpLabels, toggleHelp = { helpLabels = !helpLabels }, reportBug = { reportBug("appui long sur « ? »") },
                        )
                    },
                    openEffects = { fxChannel = it },
                    padsActions = com.pocketstudio.app.session.LivePadsActions(
                        opened = { rhythmVm.fillLiveStarter(libraryVm::liveStarter) },
                        tap = rhythmVm::toggleLive,
                        stopAll = rhythmVm::cutEverything,
                        setSize = rhythmVm::setLiveSize,
                        edit = { liveEditing = it },
                        import = { pad -> liveImportPad = pad; rhythmVm.dismissSampleError(); pickLiveAudio.launch(arrayOf("audio/*")) },
                        library = { pad -> rhythmVm.dismissSampleError(); libraryLive = pad; showLibrary = true },
                        generate = {
                            // A take never goes on unseen behind another page: it ends here (armed: dropped).
                            if (rhythmVm.performanceTaking) rhythmVm.togglePerformance()
                            liveEditing = null; liveFromPadLive = false; closeLive(); trail.leave(here(), AppTab.Audio); tab = AppTab.Audio; audioPage = 3
                        },
                        fromDrumPad = rhythmVm::liveFromDrumPad,
                        setBeats = rhythmVm.padLive::setBeats,
                        setOneShot = rhythmVm::setLiveOneShot,
                        setGain = rhythmVm::setLiveGain,
                        clear = rhythmVm::clearLive,
                        keep = { rhythmVm.keepLivePadInLibrary(it) },
                        effects = { fxChannel = 3 },
                        fullScreen = { showLivePads = true },
                    ),
                    liveEditing = liveEditing,
                    onImmersive = { liveImmersive = it },
                )
            }
            }
            return@Scaffold
        }
        if (showTimeline) {
            // The timeline's loop is a tool of that screen: leaving it plays the whole song again.
            DisposableEffect(Unit) { onDispose { rhythmVm.setSongLoop(null) } }
            Box(Modifier.padding(padding).fillMaxSize()) {
                TimelineRoute(
                    rhythmVm, lifecycleOwner, close = { showTimeline = false },
                    under = { PositionStrip(rhythmVm, tempoOpen = tempoSheetOpen, setTempoOpen = { tempoSheetOpen = it }) },
                    openEditor = openFromTimeline,
                    openLane = openLaneFromTimeline,
                    trackSound = trackSound,
                    whatPlays = { scene -> overviewCh = -1; overviewScene = scene },
                )
            }
            return@Scaffold
        }
        // The background darkens a little towards the bottom: the panels seem to float above it.
        val bg = Neon.Background
        Row(Modifier.padding(padding).background(Brush.verticalGradient(listOf(lerp(bg, Color.White, 0.03f), bg, lerp(bg, Color.Black, 0.18f))))) {
            // Landscape: the spaces on the side so the screen keeps its height (wider synth keyboard).
            if (landscape) SpaceRail(navEntries)
            Box(Modifier.weight(1f)) {
                // Coming back to the Mixeur tab starts it again at the top: a new key drops its old scroll position
                // (saved across rotations, so a rebuild keeps the count).
                val mixerVisit = rememberMixerVisit(tab)
                Column(Modifier.fillMaxSize()) {
                // Phase 36: the Sons space's tracks as chips above every editor (the Mode simple's
                // Clavier: its instrument tracks alone; its Rythme: none).
                // The Mode simple's Audio pages (Ma voix, Remix, Générer, from « ⋯ », the Guide, a track,
                // the Live page): the page its caller chose, alone, with a way back to the song.
                val simpleRemix = simple && tab == AppTab.Audio
                if (tab in SONS_TABS && !(simple && tab == AppTab.Rythme) && !simpleRemix && !com.pocketstudio.app.remix.cutOnScreen.value) {
                    val hp by rhythmVm.project.collectAsStateWithLifecycle()
                    val hSelected by rhythmVm.selectedTrack.collectAsStateWithLifecycle()
                    val hFreezing by rhythmVm.freezing.collectAsStateWithLifecycle()
                    val hShown = if (hp.tracks.any { it.id == hSelected }) hSelected else 0
                    SonsHeader(
                        tab, tracksUiOf(hp, if (tab == AppTab.Synthe) hShown else -1, hFreezing, bar = true),
                        go = { t -> if (t == AppTab.Audio) audioPage = 0; go(t) }, audioTracks = hp.audioTracks.size, simple = simple,
                        remixShown = tab == AppTab.Audio && audioPage == 1, openRemix = openRemix, voiceShown = tab == AppTab.Audio && audioPage == 0,
                        songName = hp.remix.takeIf { it.setId != null }?.name?.ifBlank { tr("Remix") },
                        acidInSong = acidPlays(hp),
                    )
                }
                // Another tab settles in (it rises a little and fades the rest of the way in): drawn only.
                Box(Modifier.weight(1f).settleIn(tab)) {
                // Each tab keeps its own screen state (Notes or Clavier, folded cards, chosen tools)
                // while another tab is shown, as long as the app lives.
                // Owner (2026-10-29): after a screen covered the studio (« Mes projets », « Que veux-tu faire ? »),
                // the tab is built afresh (its saved state kept), as going to another tab and back did by hand
                // when Rythme came back without its pads.
                val covered = showProjects || switching || studioCovered
                val coverSeen = remember { intArrayOf(0, 0) }
                if (covered) { if (coverSeen[0] == 0) com.pocketstudio.app.remix.CutLeft.say(); coverSeen[0] = 1 } else if (coverSeen[0] == 1) { coverSeen[0] = 0; coverSeen[1]++ }
                androidx.compose.runtime.key(coverSeen[1]) {
                // Tour 5 « jank »: under « Mes projets » (a window of its own) the tab is not kept (its state saved, as
                // for another tab): it went on following the song unseen, the studio's window drawing 30 times a
                // second under the projects (25 % slow frames there on the phone). It is built afresh after anyway.
                if (!showProjects) tabStates.SaveableStateProvider(tab.name) {
                // Lot D: the Structure's view of the song (Morceau), also beside the cut screen on a wide screen (Remix).
                val structureView: @Composable (Boolean, (@Composable () -> Unit)?) -> Unit = { simpleView, top ->
                            val project by rhythmVm.project.collectAsStateWithLifecycle()
                            val transport by rhythmVm.transport.collectAsStateWithLifecycle()
                            val sessionUi by rhythmVm.sessionUi.collectAsStateWithLifecycle()
                            val liveStates by rhythmVm.liveStates.collectAsStateWithLifecycle()
                            val sampleTask by rhythmVm.sampleTask.collectAsStateWithLifecycle()
                            val liveStarting by rhythmVm.liveStarting.collectAsStateWithLifecycle()
                            val followSong by rhythmVm.followSong.collectAsStateWithLifecycle()
                            val songLoop by rhythmVm.songLoop.collectAsStateWithLifecycle()
                            // The song's clock and progress: read only when drawn (and once a beat by the clock's words).
                            val songLive = rhythmVm.live.collectAsStateWithLifecycle()
                            val all = project.allScenes
                            val englishChords = com.pocketstudio.app.settings.englishNotes()
                            // Tour 9, ECRANS-LENTS-APPROOT (E1b): the screen's state and its actions built once for what they
                            // show, not anew at each change of the flows read here (a part's change composed the whole Structure
                            // again: every row, button and card takes this object, compared by identity).
                            val sceneInfoNow = sceneInfo(project, copyTarget to copySource)
                            val upcomingNow = if (transport.playing) sessionUi.upcoming(project.song.size, project.songLoops, songLoop) else -1
                            val playingNow = transport.playing
                            val sessionScreenUi = remember(
                                project, sessionUi.pending, sessionUi.songIndex, sessionUi.shownSongIndex, playingNow,
                                sceneInfoNow, upcomingNow, followSong, englishChords,
                            ) {
                                SessionScreenUi(
                                    scenes = List(Scene.MAX) { all.getOrNull(it) },
                                    current = project.scene,
                                    pending = sessionUi.pending,
                                    song = project.song,
                                    songIndex = sessionUi.songIndex,
                                    shownSongIndex = sessionUi.shownSongIndex,
                                    playing = playingNow,
                                    tempoBpm = project.tempoBpm,
                                    beatsPerBar = project.beatsPerBar,
                                    sceneInfo = sceneInfoNow,
                                    rows = timelineRows(project),
                                    upcoming = upcomingNow,
                                    songLoops = project.songLoops,
                                    followSong = followSong,
                                    songStep = { if (playingNow) songLive.value.songStep else -1 },
                                    partSteps = project.song.map { project.partSteps(it) },
                                    sheetOf = { i -> com.pocketstudio.app.session.partSheetUi(rhythmVm.project.value, i) },
                                    // C18-morceau-09: the sheet knows whether something changed, as on the timeline.
                                    project = { rhythmVm.project.value },
                                    versions = project.songVersions.size,
                                    chords = com.pocketstudio.app.session.songChordsStrip(project, englishChords),
                                )
                            }
                            val sessionActions = remember(rhythmVm, openLive) {
                                val keepCopy = { copy: Int, from: Int -> copyTarget = copy; copySource = from }
                                SessionActions(
                                    openVersions = { songVersionsOpen = true },
                                    openChords = { songChordsOpen = true },
                                    partIntent = rhythmVm::partIntent,
                                    select = rhythmVm::selectScene,
                                    duplicate = { copyPart(rhythmVm, keepCopy, rhythmVm::duplicateScene) },
                                    newScene = rhythmVm::newScene,
                                    clear = rhythmVm::clearScene,
                                    canRemoveScene = rhythmVm::canRemoveScene,
                                    removeScene = rhythmVm::removeEmptyScene,
                                    rename = rhythmVm::renameScene,
                                    moveScene = rhythmVm::moveScene,
                                    addPart = rhythmVm::addSongPart,
                                    insertPart = rhythmVm::insertSongPart,
                                    newPart = { copy, at ->
                                        if (copy) copyPart(rhythmVm, keepCopy) { rhythmVm.newSongPart(true, at) } else rhythmVm.newSongPart(false, at)
                                    },
                                    duplicatePart = rhythmVm::duplicateSongPart,
                                    movePart = rhythmVm::moveSongPart,
                                    removePart = rhythmVm::removeSongPart,
                                    setRepeats = rhythmVm::setSongRepeats,
                                    playPart = rhythmVm::playSongPart,
                                    toggleSong = rhythmVm::toggleSong,
                                    togglePlay = rhythmVm::togglePlay,
                                    setSongLoops = rhythmVm::setSongLoops,
                                    setFollowSong = rhythmVm::setFollowSong,
                                    performance = { param, v -> if (NativeEngine.isAvailable) NativeEngine.setPerformance(param, v) },
                                    togglePartTrack = rhythmVm::togglePartTrack,
                                    setPartScene = rhythmVm::setPartScene,
                                    setBeatsPerBar = rhythmVm::setBeatsPerBar,
                                    openLive = openLive,
                                    whatPlays = { scene -> overviewCh = -1; overviewScene = scene ?: -1 },
                                    openTimeline = { showTimeline = true },
                                )
                            }
                            SessionScreen(
                                sessionScreenUi,
                                sessionActions,
                                arrangeOnly = !simpleView,
                                simple = simpleView,
                                top = top,
                                tracks = if (simpleView) ({
                                    val alone by rhythmVm.alone.collectAsStateWithLifecycle()
                                    SimpleTracksCard(simpleTracks(project, hideFirst = tutoHidesFirst), simpleTracksActions, alone)
                                }) else null,
                                live = LivePadsUi(
                                    pads = project.live,
                                    states = liveStates,
                                    editing = liveEditing,
                                    drumSounds = project.drums.lanes.mapIndexedNotNull { i, l -> l.sample?.let { i to it.name } },
                                    busy = when (val t = sampleTask) {
                                        is SampleTask.Busy -> t.message
                                        is SampleTask.Failed -> t.message
                                        else -> if (liveStarting) tr("Préparation des pads prêts à jouer…") else null
                                    },
                                ),
                                liveActions = LivePadsActions(
                        opened = { rhythmVm.fillLiveStarter(libraryVm::liveStarter) },
                                    tap = rhythmVm::toggleLive,
                                    stopAll = rhythmVm::cutEverything,
                                    setSize = rhythmVm::setLiveSize,
                                    edit = { liveEditing = it },
                                    import = { pad -> liveImportPad = pad; rhythmVm.dismissSampleError(); pickLiveAudio.launch(arrayOf("audio/*")) },
                                    library = { pad -> rhythmVm.dismissSampleError(); libraryLive = pad; showLibrary = true },
                                    generate = { liveEditing = null; trail.leave(here(), AppTab.Audio); tab = AppTab.Audio; audioPage = 3 },
                                    fromDrumPad = rhythmVm::liveFromDrumPad,
                                    setBeats = rhythmVm.padLive::setBeats,
                                    setOneShot = rhythmVm::setLiveOneShot,
                                    setGain = rhythmVm::setLiveGain,
                                    clear = rhythmVm::clearLive,
                        keep = { rhythmVm.keepLivePadInLibrary(it) },
                                    // The live pads play through the remix's strip: its effects.
                                    effects = { fxChannel = 3 },
                                    fullScreen = { showLivePads = true },
                                ),
                            )
                }
                when (tab) {
                        AppTab.Rythme -> {
                            val project by rhythmVm.project.collectAsStateWithLifecycle()
                            val transport by rhythmVm.transport.collectAsStateWithLifecycle()
                            val liveState = rhythmVm.live.collectAsStateWithLifecycle()
                            val canUndo by rhythmVm.session.canUndo.collectAsStateWithLifecycle()
                            val canRedo by rhythmVm.session.canRedo.collectAsStateWithLifecycle()
                            val take by rhythmVm.audioRecording.collectAsStateWithLifecycle()
                            val performance by rhythmVm.take.collectAsStateWithLifecycle()
                            val sampleInfo by rhythmVm.sampleInfo.collectAsStateWithLifecycle()
                            val sampleTask by rhythmVm.sampleTask.collectAsStateWithLifecycle()
                            val slicer by rhythmVm.slicer.collectAsStateWithLifecycle()
                            val packsOnPhone by rhythmVm.packsOnPhone.collectAsStateWithLifecycle()
                            val kitLibrary by rhythmVm.library.collectAsStateWithLifecycle()
                            LaunchedEffect(Unit) {
                                rhythmVm.refreshPacks()
                                lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { rhythmVm.pollLive() }
                            }
                            // Lot RHYTHM-TETE (tour 9 sweep): during a tutorial in Pro the top bar's « A ▾ » already names the part; its line
                            // gives its height to the grid (at 200 % on a 360 dp phone no cell was left above the panel).
                            WithPartHeader(rhythmVm, simple, chipSaysPart = !simple && tutoUi != null) { partModifier ->
                            // The step and the lit pads: read by the cells and pads that show them (tour 5 « jank »).
                            run {
                                                        RhythmScreen(
                                modifier = partModifier,
                                simple = simple,
                                record = {
                                    val bar = com.pocketstudio.app.record.recordBarUi(rhythmVm, tr("Enregistrer mes pads"), com.pocketstudio.app.record.TakeSource.PADS)
                                    // Lot C01 (SONS-48): always in its place, « Garder » greyed until pads are played: shown only
                                    // then, it came at the first pad and pushed what was under the pads.
                                    com.pocketstudio.app.record.RecordBar(bar, com.pocketstudio.app.record.recordBarActions(rhythmVm, com.pocketstudio.app.record.TakeSource.PADS), compact = true)
                                },
                                openPad = guidePad,
                                padOpened = { guidePad = null },
                                alonePads = rhythmVm.alone.collectAsStateWithLifecycle().value?.target?.takeIf { it.channels.isEmpty() }?.pads.orEmpty(),
                                project = project,
                                transport = transport,
                                live = { liveState.value },
                                canUndo = canUndo && take == null && !performance.running,
                                canRedo = canRedo && take == null && !performance.running,
                                actions = RhythmActions(
                                    togglePlay = rhythmVm::togglePlay,
                                    toggleMetronome = rhythmVm::toggleMetronome,
                                    toggleCountIn = rhythmVm::toggleCountIn,
                                    hitPad = rhythmVm::hitPad,
                                    toggleStep = rhythmVm::toggleStep,
                                    setBars = rhythmVm::setDrumBars,
                                    fill = rhythmVm::fillPad,
                                    rotate = rhythmVm::rotatePad,
                                    cycleRoll = rhythmVm::cycleRoll,
                                    openEffects = { fxChannel = 0 },
                                    openPadEffects = { fxChannel = com.pocketstudio.model.Mixer.padChannel(rhythmVm.transport.value.selectedPad) },
                                    openLibrary = { showLibrary = true },
                                    toKeyboard = { if (rhythmVm.padToKeyboard()) { trail.leave(here(), AppTab.Synthe); go(AppTab.Synthe) } },
                                    keepInLibrary = { rhythmVm.keepPadInLibrary() },
                                    setPadPan = rhythmVm::setPadPan,
                                    setHitPan = rhythmVm::setHitPan,
                                    setHitPitch = rhythmVm::setHitPitch,
                                    setHitOffset = rhythmVm::setHitOffset,
                                    setHitVelocity = rhythmVm::setHitVelocity,
                                    toggleHit = rhythmVm::toggleHit,
                                    cycleVelocity = rhythmVm::cycleVelocity,
                                    clearPad = rhythmVm::clearPad,
                                    nudgeTempo = rhythmVm::nudgeTempo,
                                    tapTempo = rhythmVm::tapTempo,
                                    setSwing = rhythmVm::setSwing,
                                    undo = { undoAndSay(rhythmVm, context) },
                                    redo = rhythmVm::redo,
                                    importSample = pickPadSound,
                                    startRecording = {
                                        if (hasMic(context)) rhythmVm.startRecording()
                                        else recordPermission.launch(Manifest.permission.RECORD_AUDIO)
                                    },
                                    stopRecording = rhythmVm::stopRecording,
                                    removeSample = rhythmVm::removeSample,
                                    dismissSampleError = rhythmVm::dismissSampleError,
                                    editSample = rhythmVm::editPadSample,
                                    openSlicer = rhythmVm::openSlicer,
                                    closeSlicer = rhythmVm::closeSlicer,
                                    setSliceMode = rhythmVm::setSliceMode,
                                    setSliceSensitivity = rhythmVm::setSliceSensitivity,
                                    setSliceGrid = rhythmVm::setSliceGrid,
                                    toggleSliceMarker = rhythmVm::toggleSliceMarkerIn,
                                    applySlices = rhythmVm::applySlices,
                                    resampleSong = rhythmVm::resampleSong,
                                    cancelResample = rhythmVm::cancelResample,
                                    importFolder = { pickFolder.launch(null) },
                                    importZip = { pickZip.launch(arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream")) },
                                    openTempo = { tempoSheetOpen = true },
                                    selectPad = rhythmVm::selectPad,
                                    setPadVolume = rhythmVm::setPadVolume,
                                    setPadPanOf = rhythmVm::setPadPanOf,
                                    padPanDone = rhythmVm::padPanDoneOf,
                                    togglePadMute = rhythmVm::togglePadMute,
                                    removeSampleOf = rhythmVm::removeSampleOf,
                                    padSounds = { lane -> padSoundOptions(lane, packsOnPhone).map { it.name } },
                                    listenPadAlone = { lane ->
                                        val a = rhythmVm.alone.value
                                        if (a != null && a.target.channels.isEmpty() && lane in a.target.pads) rhythmVm.stopAlone()
                                        else rhythmVm.toggleAlone(com.pocketstudio.app.rhythm.AloneTarget.ofKey(com.pocketstudio.model.guide.GuideTrack.pad(lane)))
                                    },
                                    holdAlone = rhythmVm::holdAlone,
                                    pickPadSound = { lane, i ->
                                        padSoundOptions(lane, packsOnPhone).getOrNull(i)?.let { option ->
                                            rhythmVm.dismissSampleError()
                                            libraryVm.use(option.ref) { pcm ->
                                                if (!rhythmVm.placeOnPad(pcm, libraryName(option), oneShot = true)) {
                                                    libraryVm.notice(tr("Un son est encore en train d'être posé ou enregistré : réessaie dans un instant."))
                                                }
                                            }
                                        }
                                    },
                                    addPadLayer = { lane, i ->
                                        padSoundOptions(lane, packsOnPhone).getOrNull(i)?.let { option ->
                                            rhythmVm.dismissSampleError()
                                            libraryVm.use(option.ref) { pcm ->
                                                if (!rhythmVm.addPadLayer(lane, pcm, libraryName(option))) {
                                                    libraryVm.notice(tr("Un son est encore en train d'être posé ou enregistré : réessaie dans un instant."))
                                                }
                                            }
                                        }
                                    },
                                    removePadLayer = rhythmVm::removePadLayer,
                                    setPadLayerFrom = rhythmVm::setPadLayerFrom,
                                    openKits = rhythmVm::refreshPacks,
                                    chooseKit = rhythmVm::chooseKit,
                                    paintStep = rhythmVm::paintStep,
                                    paintEnd = rhythmVm::paintEnd,
                                    setRoll = rhythmVm::setRoll,
                                    burst = rhythmVm::burstAt,
                                    setSpread = rhythmVm::setSpread,
                                    setPadLength = rhythmVm::setPadLength,
                                    setHitChance = rhythmVm::setHitChance,
                                    rerollChances = rhythmVm::rerollChances,
                                ),
                                padSound = PadSoundUi(sampleInfo, sampleTask, slicer),
                                kits = rhythmVm.kitChoices(packsOnPhone, kitLibrary),
                            )
                            }
                            }
                        }
                        AppTab.Acide -> {
                            val project by rhythmVm.project.collectAsStateWithLifecycle()
                            val transport by rhythmVm.transport.collectAsStateWithLifecycle()
                            val liveState = rhythmVm.live.collectAsStateWithLifecycle()
                            val selected by rhythmVm.selectedAcidStep.collectAsStateWithLifecycle()
                            LaunchedEffect(Unit) {
                                lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { rhythmVm.pollLive() }
                            }
                            val favorites by rhythmVm.favorites.collectAsStateWithLifecycle()
                            val automationRecording by rhythmVm.automationRecord.collectAsStateWithLifecycle()
WithPartHeader(rhythmVm, simple) { partModifier ->
                            WithLive(liveState) { live ->
                                                        AcidScreen(
                                modifier = partModifier,
                                stepsPerBar = project.stepsPerBar,
                                simple = simple,
                                record = {
                                    com.pocketstudio.app.record.RecordBar(
                                        com.pocketstudio.app.record.recordBarUi(rhythmVm, tr("Enregistrer les mouvements de réglage"), com.pocketstudio.app.record.TakeSource.ACID),
                                        com.pocketstudio.app.record.recordBarActions(rhythmVm, com.pocketstudio.app.record.TakeSource.ACID),
                                    )
                                },
                                effects = project.mixer.channels.getOrNull(1)?.let { c ->
                                    com.pocketstudio.app.mixer.EffectsUi(1, c, effectsActions(rhythmVm)) { fxChannel = 1 }
                                },
                                acid = project.acid,
                                playing = transport.playing,
                                currentStep = heardStep(rhythmVm, live, com.pocketstudio.model.LiveSlots.ACID),
                                selected = com.pocketstudio.app.rhythm.stepOnLine(selected, project.acid),
                                actions = AcidActions(
                                    togglePlay = rhythmVm::togglePlay,
                                    generate = rhythmVm::generateAcid,
                                    selectStep = rhythmVm::selectAcidStep,
                                    editStep = rhythmVm::editAcidStep,
                                    toggleLock = rhythmVm::toggleAcidLock,
                                    setSound = rhythmVm::setAcidSound,
                                    shiftRoot = rhythmVm::shiftAcidRoot,
                                    setDensity = rhythmVm::setAcidDensity,
                                    setBars = rhythmVm::setAcidBars,
                                    copyPage = rhythmVm::copyAcidPage,
                                    toggleRecord = rhythmVm::toggleAutomationRecord,
                                    holdSound = rhythmVm::holdAcidKnob,
                                ),
                                recording = automationRecording,
                                automated = project.automatedAcidKnobs,
                                focusKnob = acidFocus,
                                onFocused = { acidFocus = null },
                                browser = acidSoundBrowser(rhythmVm, project, favorites),
                            )
                            }
                            }
                        }
                        AppTab.Synthe -> {
                            DisposableEffect(Unit) { onDispose { rhythmVm.synthAllOff() } }
                            val fullProject by rhythmVm.project.collectAsStateWithLifecycle()
                            val selectedTrack by rhythmVm.selectedTrack.collectAsStateWithLifecycle()
                            // The selected instrument track's sound and notes, where the synth screen looks.
                            val project = remember(fullProject, selectedTrack) { fullProject.viewOfTrack(selectedTrack) }
                            val shownTrack = if (fullProject.tracks.any { it.id == selectedTrack }) selectedTrack else 0
                            // Tour 9 (D06): the shown track has dotted notes to touch.
                            val rollToTouch = com.pocketstudio.app.tuto.TutoHints.notes?.takeIf { it.first == shownTrack }?.second?.isNotEmpty() == true
                            val playUi by rhythmVm.play.collectAsStateWithLifecycle()
                            val octave by rhythmVm.keyboardOctave.collectAsStateWithLifecycle()
                            val liveState = rhythmVm.live.collectAsStateWithLifecycle()
                            val library by rhythmVm.library.collectAsStateWithLifecycle()
                            val trackSoundMessage by rhythmVm.trackSoundBusy.collectAsStateWithLifecycle()
                            val bankId by rhythmVm.bankId.collectAsStateWithLifecycle()
                            LaunchedEffect(Unit) {
                                lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { rhythmVm.pollLive() }
                            }
                            val favorites by rhythmVm.favorites.collectAsStateWithLifecycle()
                            val transcription by rhythmVm.transcription.collectAsStateWithLifecycle()
                            val trackFx = com.pocketstudio.model.InstrumentTrack.mixerChannel(shownTrack)
                            val noteClipboard by rhythmVm.noteClipboard.collectAsStateWithLifecycle()
                            val freezing by rhythmVm.freezing.collectAsStateWithLifecycle()
                            val frozenTracks = remember(fullProject) { com.pocketstudio.model.Freeze.frozenIds(fullProject) }
                            // Tour 9 (D06; seats t9-29, t9-62, 360 dp at 200 % in Simple): the roll kept 66 dp under « encore N notes », its dotted
                            // notes out of sight. While its notes are to touch at a large font, the part's line gives the roll its room.
                            val rollFirst = rollToTouch && com.pocketstudio.app.synth.NotesView.shown && androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.3f
WithPartHeader(rhythmVm, simple, shown = !rollFirst) { partModifier ->
                                                        SynthScreen(
                                modifier = partModifier,
                                backOn = !trail.notesOfBlock && synthBackOn(showTimeline, guideOpen, guideSpot, helpLabels),
                                record = { compact ->
                                    com.pocketstudio.app.record.RecordBar(
                                        com.pocketstudio.app.record.recordBarUi(rhythmVm, tr("Enregistrer ma mélodie"), com.pocketstudio.app.record.TakeSource.KEYS),
                                        // Audit final (01 M3, 05 #5): the Mode simple's melody on « Ma mélodie », heard through the song.
                                        com.pocketstudio.app.record.recordBarActions(rhythmVm, com.pocketstudio.app.record.TakeSource.KEYS, melody = simple),
                                        compact = compact,
                                    )
                                },
                                notesRequest = notesRequest,
                                effects = fullProject.mixer.channels.getOrNull(trackFx)?.let { c ->
                                    com.pocketstudio.app.mixer.EffectsUi(trackFx, c, effectsActions(rhythmVm)) { fxChannel = trackFx }
                                },
                                patch = project.synth,
                                octave = octave,
                                actions = SynthActions(
                                    noteOn = rhythmVm::synthNoteOn,
                                    noteOff = rhythmVm::synthNoteOff,
                                    shiftOctave = rhythmVm::shiftKeyboardOctave,
                                    setParam = rhythmVm::setSynthParam,
                                    applyPreset = rhythmVm::applySynthPreset,
                                    chordOn = rhythmVm::synthChordOn,
                                    chordOff = rhythmVm::synthChordOff,
                                    automate = { param -> rhythmVm.automateKnob(com.pocketstudio.model.AutoTarget.synth(shownTrack, param)) },
                                ),
                                notes = NotesUi(
                                    stepsPerBar = project.stepsPerBar,
                                    clip = project.synthNotes,
                                    ghosts = ghostNotes(fullProject, shownTrack),
                                    playStep = -1,
                                    // Read where the play line is drawn, not here (audit 16: the tab redrawn at each step).
                                    playStepOf = { heardStep(rhythmVm, liveState.value, com.pocketstudio.model.LiveSlots.INST + shownTrack) },
                                    actions = PianoRollActions(
                                        add = rhythmVm::addNote,
                                        remove = rhythmVm::removeNote,
                                        change = rhythmVm::changeNote,
                                        quantize = rhythmVm::quantizeNotes,
                                        asPlayed = rhythmVm::notesAsPlayed,
                                        setSteps = rhythmVm::setNoteClipSteps,
                                        clear = rhythmVm::clearNotes,
                                        addChord = rhythmVm::addChord,
                                        setHarmony = rhythmVm::setHarmony,
                                        applyProgression = rhythmVm::applyProgression,
                                        applyBassLine = rhythmVm::applyBassLine,
                                        applyArpeggio = rhythmVm::applyArpeggio,
                                        setPerformance = rhythmVm::setPerformance,
                                        replaceClip = rhythmVm::replaceNoteClip,
                                        copyNotes = rhythmVm::copyNotes,
                                    ),
                                    harmony = project.harmony,
                                    clipboard = noteClipboard,
                                    frozen = shownTrack in frozenTracks,
                                    songChords = { songChordsOpen = true },
                                    hints = com.pocketstudio.app.tuto.TutoHints.notes?.takeIf { it.first == shownTrack }?.second.orEmpty(),
                                    trackName = runCatching { com.pocketstudio.model.DefaultNames.shown(fullProject.track(shownTrack).name) }.getOrNull(),
                                    copyMotif = com.pocketstudio.app.tuto.TutoHints.copy.takeIf { !com.pocketstudio.app.tuto.TutoHints.copyOnGrid && com.pocketstudio.app.tuto.TutoHints.notes?.first == shownTrack },
                                ),
                                instrument = InstrumentUi(
                                    library = library,
                                    current = project.instrument,
                                    open = rhythmVm::openLibrary,
                                    download = rhythmVm::downloadLibrary,
                                    cancel = rhythmVm::cancelLibraryDownload,
                                    select = { rhythmVm.selectInstrument(it); rhythmVm.soundChosenOn(rhythmVm.selectedTrack.value) },
                                    bankId = bankId,
                                    selectBank = rhythmVm::selectBank,
                                    loadKit = rhythmVm::loadKit,
                                    synthEngine = project.synthEngine,
                                    plaits = project.plaits,
                                    selectEngine = { rhythmVm.selectSynthEngine(it); rhythmVm.soundChosenOn(rhythmVm.selectedTrack.value) },
                                    setPlaitsModel = rhythmVm::setPlaitsModel,
                                    setPlaitsParam = rhythmVm::setPlaitsParam,
                                    sampled = project.sampled,
                                    chooseSample = { rhythmVm.dismissTrackSoundMessage(); libraryTrack = true; showLibrary = true },
                                    importSample = { rhythmVm.dismissTrackSoundMessage(); pickKeyboardSound.launch(arrayOf("audio/*")) },
                                    editSampled = rhythmVm::editSampled,
                                    automatePlaits = { param -> rhythmVm.automateKnob(com.pocketstudio.model.AutoTarget.plaits(shownTrack, param)) },
                                    sampledMessage = trackSoundMessage?.let { if (it == RhythmViewModel.BUSY_TRACK_SOUND) tr("Préparation du son…") else it },
                                    real = realInstrumentsUi(rhythmVm, libraryVm, shownTrack) {},
                                ),
                                transcribe = TranscribeUi(
                                    task = transcription,
                                    pickFile = { rhythmVm.dismissTranscription(); pickNotesAudio.launch(arrayOf("audio/*")) },
                                    record = {
                                        rhythmVm.dismissTranscription()
                                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) rhythmVm.recordNotes()
                                        else notesMicPermission.launch(Manifest.permission.RECORD_AUDIO)
                                    },
                                    stop = rhythmVm::stopNoteRecording,
                                    pickMidi = { rhythmVm.dismissTranscription(); pickMidiFile.launch(arrayOf("audio/midi", "audio/x-midi", "application/x-midi", "application/octet-stream")) },
                                ),
                                play = playUi,
                                playActions = com.pocketstudio.app.synth.PlayActions(
                                    setBend = rhythmVm::setBend,
                                    setMod = rhythmVm::setMod,
                                    setSustain = rhythmVm::setSustain,
                                    setArp = rhythmVm::setArp,
                                ),
                                // Phase 36: the tracks are the Sons space's chips, above (none here).
                                tracks = tracksUiOf(fullProject, shownTrack, freezing, bar = false),
                                browser = trackSoundBrowser(rhythmVm, project, favorites, track = fullProject.instrumentTracks.firstOrNull { it.id == shownTrack }),
                                simple = simple,
                            )
                            }
                        }
                        // The Mode simple's « Mix »: the same mixer, in big faders and words.
                        AppTab.Mixeur -> if (simple) SimpleMixTab(rhythmVm) else androidx.compose.runtime.key(mixerVisit, mixRetaps) {
                            val project by rhythmVm.project.collectAsStateWithLifecycle()
                            val sessionUi by rhythmVm.sessionUi.collectAsStateWithLifecycle()
                            val spectrum by rhythmVm.spectrum.collectAsStateWithLifecycle()
                            LaunchedEffect(analyserOn) {
                                if (analyserOn) lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { rhythmVm.pollSpectrum() }
                            }
                            // Read only by the meters when they draw: a reading (20 a second) composes nothing.
                            val meters = rhythmVm.meters.collectAsStateWithLifecycle()
                            val loudness = rhythmVm.loudness.collectAsStateWithLifecycle()
                            val export by rhythmVm.export.collectAsStateWithLifecycle()
                            // SHARE-1 (replaces tour 9 T19's tick before the menu): the files Mix's « Partager » opened Android's
                            // menu with; « Prêt à partager ? » is done once an app is picked there, a cancelled menu leaves it open.
                            var mixShared by remember { mutableStateOf<List<java.io.File>?>(null) }
                            LaunchedEffect(Unit) {
                                com.pocketstudio.app.export.ShareSent.picked.collect { picked ->
                                    val files = mixShared
                                    if (picked && files != null) { mixShared = null; rhythmVm.shareReady(files, "Mix") }
                                }
                            }
                            LaunchedEffect(Unit) {
                                lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { rhythmVm.pollMeters() }
                            }
                            val transport by rhythmVm.transport.collectAsStateWithLifecycle()
                            // Read only when the curves draw their playhead: a step composes nothing.
                            val live = rhythmVm.live.collectAsStateWithLifecycle()
                            val automationRecord by rhythmVm.automationRecord.collectAsStateWithLifecycle()
                            LaunchedEffect(Unit) {
                                lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { rhythmVm.pollLive() }
                            }
                            val playing = transport.playing
                            val shareMix = rememberMixShare(rhythmVm)
                            MixerScreen(
                                channels = project.mixer.channels,
                                meters = { meters.value },
                                actions = MixerActions(
                                    setVolume = rhythmVm::setChannelVolume,
                                    setPan = rhythmVm::setChannelPan,
                                    toggleMute = rhythmVm::toggleMute,
                                    toggleSolo = rhythmVm::toggleSolo,
                                    setExportBars = rhythmVm::setExportBars,
                                    export = rhythmVm::exportWav,
                                    cancelExport = rhythmVm::cancelExport,
                                    share = {
                                        // Tour 9 (T19): Mix's « Partager » on its file is a share too (the tuto's last step ticks once an
                                        // app is picked, SHARE-1, above).
                                        val files = export.files
                                        if (!shareMix(files)) com.pocketstudio.app.report.AppLog.add("Partage (Mix) : le menu de partage n'a pas pu s'ouvrir")
                                        else mixShared = files
                                    },
                                    setExportWhat = rhythmVm::setExportWhat,
                                    setExportFormat = rhythmVm::setExportFormat,
                                    setExportFade = rhythmVm::setExportFade,
                                    setExportNoLimiter = rhythmVm::setExportNoLimiter,
                                    setStemsWithMaster = rhythmVm::setStemsWithMaster,
                                    setMasterDb = rhythmVm::setMasterDb,
                                    setLoudnessTarget = rhythmVm::setLoudnessTarget,
                                    chooseTarget = rhythmVm::chooseLoudnessTarget,
                                    setExportCdRate = rhythmVm::setExportCdRate,
                                    setExportBits16 = rhythmVm::setExportBits16,
                                    exportMidi = rhythmVm::exportMidi,
                                    setInsertType = rhythmVm::setInsertType,
                                    setInsertParam = rhythmVm::setInsertParam,
                                    setSend = rhythmVm::setSend,
                                    setBusParam = rhythmVm::setBusParam,
                                    quick = quickFxActions(rhythmVm),
                                    setInsertBypass = rhythmVm::setInsertBypass,
                                    moveInsert = rhythmVm::moveInsert,
                                    kindOf = effectsActions(rhythmVm).kindOf,
                                    longFxCount = effectsActions(rhythmVm).longFxCount,
                                    cpuBusy = rhythmVm.cpuBusy,
                                    setInsertScenes = rhythmVm::setInsertScenes,
                                    scenes = rhythmVm.sceneLabels,
                                    // Polled by the mixer itself (above).
                                    meters = rhythmVm.meters,
                                    reductions = rhythmVm.reductions,
                                    pro = rhythmVm.masterProActions,
                                ),
                                master = project.mixer.master,
                                masterDb = project.mixer.masterDb,
                                loudness = { loudness.value },
                                target = com.pocketstudio.model.LoudnessTargets.choiceOf(project.mixer),
                                freeLufs = project.mixer.pro?.targetLufs,
                                styleLufs = com.pocketstudio.model.LoudnessTargets.forStyle(com.pocketstudio.model.LoudnessTargets.styleOf(project, courseStyle), project.mixVersion),
                                styleName = com.pocketstudio.app.mixer.shownStyleName(com.pocketstudio.model.LoudnessTargets.styleOf(project, courseStyle)),
                                // Audit ultra round 3 (n° 12): a file made before the song changed is not offered; the tracks without a file said.
                                exportStale = remember(export, project) { export.staleFor(project) },
                                stemSkips = remember(project, export.what) {
                                    if (export.what != com.pocketstudio.app.rhythm.ExportWhat.Stems) emptyList()
                                    else com.pocketstudio.app.rhythm.stemSkips(project, project.song.isNotEmpty(), mixerStrips(project).associate { it.ch to com.pocketstudio.model.DefaultNames.shown(it.name) })
                                },
                                buses = project.mixer.buses,
                                // Tour 6, U27 (seat B b #72: Sons showed « Acid 303 », the Mix did not, « Acid 303 renommée »): a strip
                                // for every track Sons names, in a tutorial too (lot « tuto 4 » had left the silent one out there).
                                // T12-40: the Acid 303 and the Remix are there once the song has them (see [songStrips]).
                                strips = songStrips(project, hideFirst = tutoHidesFirst, tuto = com.pocketstudio.app.tuto.TutoHints.active),
                                // Step 5a: the song's four stems under the console (its strip is the group fader).
                                songTracks = if (project.remix.setId == null) null else ({
                                    com.pocketstudio.app.remix.SongTracksCard(
                                        project.remix, rhythmVm::setStemVolume, rhythmVm::toggleStemMute, rhythmVm::toggleStemSolo,
                                    )
                                }),
                                spectrum = spectrum,
                                analyserOpen = analyserOn,
                                setAnalyser = { analyserOn = it },
                                automation = AutomationUi(
                                    project.automation, project.drums.steps, -1, automationRecord,
                                    scene = project.scene,
                                    songBars = project.songBars,
                                    stepsPerBar = project.stepsPerBar,
                                    playStep = { if (playing) live.value.currentStep else -1 },
                                    playSongStep = { if (playing) live.value.songStep else -1 },
                                    preferredCh = workChannel,
                                    parts = project.partMarks(),
                                    partSteps = project.sceneSteps(project.scene),
                                    playPartStep = { if (playing) live.value.absoluteStep else -1 },
                                ),
                                overview = { ch -> overviewCh = ch ?: -1; overviewScene = -1 },
                                focus = mixerFocus,
                                onFocused = { mixerFocus = null },
                                automationActions = AutomationActions(
                                    add = rhythmVm::addAutomation,
                                    remove = rhythmVm::removeAutomation,
                                    clear = rhythmVm::clearAutomation,
                                    setPoint = rhythmVm::setAutomationPoint,
                                    toggleRecord = rhythmVm::toggleAutomationRecord,
                                    setMode = rhythmVm::setAutomationMode,
                                    setSongPoint = rhythmVm::setAutomationSongPoint,
                                    edit = rhythmVm::editAutomationLane,
                                    addFilter = rhythmVm::addFilterAutomation,
                                    setResolution = rhythmVm::setLaneResolution,
                                    setLoopSteps = rhythmVm::setAutomationLoopSteps,
                                    // « Voir le potard »: the 303 knob on the Acide tab, an effect in its track's box.
                                    showControl = { t ->
                                        when {
                                            t.kind == com.pocketstudio.model.AutoTarget.ACID -> { trail.leave(here(), AppTab.Acide); acidFocus = t.param; tab = AppTab.Acide }
                                            t.kind == com.pocketstudio.model.AutoTarget.BUS_PARAM -> mixerFocus = com.pocketstudio.app.mixer.Where.Buses
                                            t.ch == com.pocketstudio.model.Mixer.MASTER -> mixerFocus = com.pocketstudio.app.mixer.Where.Master
                                            else -> { fxSpot = t; fxChannel = t.ch }
                                        }
                                    },
                                ),
                                export = export,
                                hasSong = project.song.isNotEmpty(),
                                preferChannel = { workChannel = it },
                            )
                        }
                        AppTab.Morceau -> {
                            val project by rhythmVm.project.collectAsStateWithLifecycle()
                            LaunchedEffect(Unit) {
                                lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { rhythmVm.pollLiveStates() }
                            }
                            LaunchedEffect(Unit) {
                                lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { rhythmVm.pollLive() }
                            }
                            val sessionView = structureView
                            // SEA-18: the separation running, its progress and its way back in one touch, on « Mon morceau ».
                            // Remix audit 1215, X3: « Mes bouts », the same corner in Simple and in Pro: the workshop in a half
                            // sheet over the song, its pieces put on a part, a pad or the Live without leaving it.
                            val pieceSets by remixVm.sets.collectAsStateWithLifecycle()
                            val pieceBoard = remember(rhythmVm, remixVm) { rhythmVm.stemBoard.beforePlay(remixVm::stop) }
                            Column(Modifier.fillMaxSize()) {
                            com.pocketstudio.app.remix.SeparationProgressLink.Show(Modifier.padding(start = 12.dp, end = 12.dp, top = 8.dp))
                            com.pocketstudio.app.remix.MyPiecesHost(
                                pieceBoard, pieceSets,
                                onGo = { kind ->
                                    pieceBoard.stop()
                                    if (kind == com.pocketstudio.app.remix.Landing.Kind.TRACK) {
                                        // Where the new track is: the timeline, in the Structure (the Mode simple has none).
                                        if (!simple && rhythmVm.project.value.song.isNotEmpty()) { partsView = false; navPrefs.partsView = false }
                                    } else {
                                        // V1-029: the pad the piece was put on, open.
                                        rhythmVm.stemBoard.padToSee()?.let { liveEditing = it }
                                        openLive()
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().weight(1f),
                            ) {
                            if (simple) {
                                sessionView(true, null)
                            } else {
                                // Phase 36: the one view of the arrangement, its two halves a switch apart.
                                val hasSong = project.song.isNotEmpty()
                                // SEA-02: the first part added keeps the parts on screen (shown since the song was empty),
                                // rather than the timeline taking their place under the finger.
                                var hadSong by remember { mutableStateOf(hasSong) }
                                if (hasSong != hadSong) {
                                    SideEffect {
                                        if (hasSong && !hadSong) { partsView = true; navPrefs.partsView = true }
                                        hadSong = hasSong
                                    }
                                }
                                val showParts = partsView || !hasSong || !hadSong
                                val switch: @Composable () -> Unit = {
                                    StructureSwitch(showParts, timelineEnabled = hasSong) { partsView = it; navPrefs.partsView = it }
                                }
                                if (showParts) {
                                    // Tour 9 L11 (N1): the switch stays put over the parts' column, which scrolls under it
                                    // (riding in the column, it went under the BPM bar as the column moved).
                                    Column(Modifier.fillMaxSize()) {
                                        Box(Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 8.dp)) { switch() }
                                        // T17-74: no part yet, so no timeline: the voice just laid shows here, by its name.
                                        if (!hasSong) LaidAudioTracks(project) { id -> trail.leave(here(), AppTab.Audio); audioShown = id; audioPage = 0; go(AppTab.Audio) }
                                        Box(Modifier.fillMaxWidth().weight(1f)) { sessionView(false, null) }
                                    }
                                } else {
                                    TimelineRoute(
                                        rhythmVm, lifecycleOwner, close = { partsView = true; navPrefs.partsView = true },
                                        openEditor = openFromTimeline, openLane = openLaneFromTimeline,
                                        embedded = true, lead = switch, expand = { showTimeline = true },
                                        trackSound = trackSound, whatPlays = { scene -> overviewCh = -1; overviewScene = scene },
                                    )
                                }
                            }
                            }
                            }
                        }
                        // Lot REMIX-FABLE-V376 (D5): the cut open, the top bar is away (see cutOnScreen): the status bar's room is kept here.
                        AppTab.Audio -> Column(if (com.pocketstudio.app.remix.cutOnScreen.value) Modifier.windowInsetsPadding(androidx.compose.foundation.layout.WindowInsets.safeDrawing.only(androidx.compose.foundation.layout.WindowInsetsSides.Top)) else Modifier) {
                            if (simpleRemix) {
                                // Audit final (03 G4, 05, 08): the page asked for (« Ma voix » too, it used to be
                                // forced to the Remix), alone, and back to the song.
                                // T17-14, T17-15: « Ma voix » gives back the screen it was opened from, else home; the Remix, the song.
                                val backLabel = if (audioPage == 1) tr("Mon morceau") else trail.last?.label ?: tr("Accueil")
                                val audioBack = { if (audioPage == 1) { trail.clear(); go(AppTab.Morceau) } else trailBack() }
                                androidx.activity.compose.BackHandler(enabled = !guideTakesBack, onBack = audioBack)
                                Row(Modifier.fillMaxWidth().background(Neon.Surface).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                    TextButton(onClick = audioBack, modifier = Modifier.heightIn(min = 48.dp).testTag("remix_back")) {
                                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Text(" " + backLabel)
                                    }
                                    Text(
                                        simpleAudioTitle(audioPage), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Neon.Cyan,
                                        modifier = Modifier.testTag("simple_audio_title"),
                                    )
                                }
                            } else {
                            // Owner (2026-10-29): opened from elsewhere in the project, the Remix shows its way back there.
                            val from = trail.last
                            if (from != null) {
                                androidx.activity.compose.BackHandler(enabled = !guideTakesBack && !tutoFolded, onBack = trailBack)
                                TextButton(onClick = trailBack, modifier = Modifier.heightIn(min = 48.dp).testTag("remix_back")) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Text(" " + from.label)
                                }
                            }
                            // Scrollable: whole words on a small phone or with big text (never "Remi/x").
                            // Tour 6, R19 (seats B a 21, G a 12: « Générer » cut at the edge, no sign the row went on): the edge
                            // where pages wait fades and shows « › » (« ‹ » before), gone once that end is in view.
                            val pagesScroll = androidx.compose.foundation.rememberScrollState()
                            if (!com.pocketstudio.app.remix.cutOnScreen.value) Box(Modifier.fillMaxWidth().background(Neon.Surface)) {
                                // (The same row as before, « Secondary » being the one that takes its scroll's state.)
                                androidx.compose.material3.SecondaryScrollableTabRow(
                                    selectedTabIndex = audioPage, modifier = Modifier.fadingEdges(pagesScroll), scrollState = pagesScroll,
                                    containerColor = Neon.Surface, contentColor = Neon.Cyan, edgePadding = 8.dp,
                                ) {
                                    listOf(tr("Pistes audio"), tr("Remix"), tr("Accordeur"), tr("Générer")).forEachIndexed { i, label ->
                                        Tab(selected = audioPage == i, onClick = { audioPage = i }, text = { Text(label, maxLines = 1, softWrap = false) }, modifier = Modifier.testTag("audio_page_$i"))
                                    }
                                }
                                if (pagesScroll.canScrollForward) MoreAside(forward = true, Modifier.align(Alignment.CenterEnd).testTag("audio_pages_more"))
                                if (pagesScroll.canScrollBackward) MoreAside(forward = false, Modifier.align(Alignment.CenterStart).testTag("audio_pages_before"))
                            }
                            }
                            if (audioPage == 3) {
                                val installed by generateVm.installed.collectAsStateWithLifecycle()
                                val download by generateVm.download.collectAsStateWithLifecycle()
                                val genState by generateVm.state.collectAsStateWithLifecycle()
                                val prompt by generateVm.prompt.collectAsStateWithLifecycle()
                                val seconds by generateVm.seconds.collectAsStateWithLifecycle()
                                val generated by generateVm.result.collectAsStateWithLifecycle()
                                val previewPlaying by generateVm.playing.collectAsStateWithLifecycle()
                                val project by rhythmVm.project.collectAsStateWithLifecycle()
                                val transport by rhythmVm.transport.collectAsStateWithLifecycle()
                                val task by rhythmVm.sampleTask.collectAsStateWithLifecycle()
                                DisposableEffect(Unit) {
                                    generateVm.visible = true
                                    onDispose {
                                        generateVm.visible = false
                                        generateVm.stopPreview()
                                    }
                                }
                                com.pocketstudio.app.generate.GenerateScreen(
                                    com.pocketstudio.app.generate.GenerateUi(
                                        installed, download, genState, prompt, seconds,
                                        result = generated?.name,
                                        resultSeconds = generated?.pcm?.seconds ?: 0.0,
                                        playing = previewPlaying,
                                        projectBpm = project.tempoBpm.roundToInt(),
                                        selectedPad = transport.selectedPad,
                                        placeTask = when (val t = task) {
                                            is SampleTask.Busy -> t.message
                                            is SampleTask.Failed -> t.message
                                            else -> null
                                        },
                                    ),
                                    com.pocketstudio.app.generate.GenerateActions(
                                        download = generateVm::downloadModel,
                                        cancelDownload = generateVm::cancelDownload,
                                        setPrompt = generateVm::setPrompt,
                                        setSeconds = generateVm::setSeconds,
                                        generate = generateVm::generate,
                                        cancel = generateVm::cancel,
                                        dismissError = generateVm::dismissError,
                                        play = generateVm::play,
                                        stop = generateVm::stopPreview,
                                        toPad = { generated?.let { rhythmVm.placeOnPad(it.pcm, it.name) } },
                                        toLive = { generated?.let { rhythmVm.placeOnLive(it.pcm, it.name) } },
                                        toAudioTrack = { generated?.let { rhythmVm.placeOnAudioTrack(it.pcm, it.name) } },
                                        discard = generateVm::discard,
                                        removeModel = generateVm::removeModel,
                                    ),
                                )
                            } else if (audioPage == 2) {
                                val reading by rhythmVm.tuner.collectAsStateWithLifecycle()
                                val micOk by rhythmVm.tunerMic.collectAsStateWithLifecycle()
                                val settings by SettingsStore.state.collectAsStateWithLifecycle()
                                var granted by remember { mutableStateOf(hasMic(context)) }
                                // Back from the device's settings (« Autoriser le micro » there): read again.
                                LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { granted = hasMic(context) }
                                val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
                                    granted = it
                                    if (!it) permissionHelp = MIC_REFUSED
                                }
                                if (granted) {
                                    LaunchedEffect(Unit) {
                                        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { rhythmVm.runTuner() }
                                    }
                                    com.pocketstudio.app.analysis.TunerView(reading, micOk, settings.englishNotes)
                                } else {
                                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Text(tr("L'accordeur écoute le micro : autorise-le pour t'accorder."))
                                        Button(onClick = { ask.launch(Manifest.permission.RECORD_AUDIO) }) { Text(tr("Autoriser le micro")) }
                                    }
                                }
                            } else if (audioPage == 0) {
                                val project by rhythmVm.project.collectAsStateWithLifecycle()
                                val recording by rhythmVm.audioRecording.collectAsStateWithLifecycle()
                                val info by rhythmVm.sampleInfo.collectAsStateWithLifecycle()
                                val task by rhythmVm.sampleTask.collectAsStateWithLifecycle()
                                val roundTripMs by Metrics.roundTripMs.collectAsStateWithLifecycle()
                                val listening by com.pocketstudio.app.audio.Headphones.state.collectAsStateWithLifecycle()
                                val recordTarget by rhythmVm.recordTarget.collectAsStateWithLifecycle()
                                val takeSaving by rhythmVm.takeSaving.collectAsStateWithLifecycle()
                                val takesAlone by rhythmVm.alone.collectAsStateWithLifecycle()
WithPartHeader(rhythmVm, simple) { partModifier ->
                                if (!simple) VoiceDotLine()
                                                                AudioTracksScreen(
                                    AudioTracksUi(
                                        project.audioTracks, recording, info,
                                        task = when (val t = task) {
                                            is SampleTask.Busy -> t.message
                                            is SampleTask.Failed -> t.message
                                            else -> null
                                        },
                                        latencyMeasured = roundTripMs != null,
                                        stepsPerBar = project.stepsPerBar,
                                        listening = listening,
                                        target = recordTarget,
                                        sceneTitle = project.sceneTitle(project.scene),
                                        songParts = project.song.map { project.sceneTitle(it.scene) },
                                        songBars = project.songBars,
                                        tempoBpm = project.tempoBpm,
                                        saving = takeSaving,
                                        scene = project.scene,
                                        sceneTitles = project.allScenes.indices.map { project.sceneTitle(it) },
                                        partStarts = project.song.indices.map { project.songStepOf(it) },
                                        startBars = { project.startBarsHeard(it) },
                                        monitor = settings.monitorVoice,
                                        aloneTrack = project.audioTracks.firstOrNull { t ->
                                            takesAlone?.target == com.pocketstudio.app.rhythm.AloneTarget.ofSongKey(com.pocketstudio.model.SongPart.audio(t.id))
                                        }?.id,
                                        shownTrack = audioShown,
                                    ),
                                    AudioTracksActions(
                                        trackShown = { audioShown = null },
                                        add = rhythmVm::addAudioTrack,
                                        recordNew = startMicTake,
                                        effects = { id -> fxChannel = com.pocketstudio.model.AudioTrack.mixerChannel(id) },
                                        remove = { askRemoveAudioTrack(asks, rhythmVm, it) },
                                        rename = rhythmVm::renameAudioTrack,
                                        setColor = rhythmVm::setAudioTrackColor,
                                        record = { id ->
                                            if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                                                rhythmVm.recordAudio(id)
                                            } else {
                                                audioRecordTrack = id
                                                audioPunch = null
                                                audioMicPermission.launch(Manifest.permission.RECORD_AUDIO)
                                            }
                                        },
                                        stop = rhythmVm::stopAudioRecording,
                                        cancel = rhythmVm::cancelAudioRecording,
                                        import = { id -> audioImportTrack = id; pickTrackAudio.launch(arrayOf("audio/*")) },
                                        setStart = rhythmVm::setAudioStart,
                                        setLoopBars = rhythmVm::setAudioLoopBars,
                                        setGain = rhythmVm::setAudioGain,
                                        setFadeIn = rhythmVm::setAudioFadeIn,
                                        setFadeOut = rhythmVm::setAudioFadeOut,
                                        normalize = rhythmVm::normalizeAudio,
                                        keepInLibrary = { rhythmVm.keepAudioClipInLibrary(it) },
                                        reverse = rhythmVm::reverseAudio,
                                        trim = rhythmVm::trimAudio,
                                        clear = rhythmVm::clearAudioClip,
                                        setTarget = rhythmVm::setRecordTarget,
                                        setOnce = rhythmVm::setAudioOnce,
                                        setSong = rhythmVm::setAudioSong,
                                        setOffset = rhythmVm::setAudioOffset,
                                        setScene = rhythmVm::setAudioScene,
                                        playFrom = rhythmVm::playFromTake,
                                        restorePrevious = rhythmVm::restorePreviousTake,
                                        chooseTake = rhythmVm::chooseTake,
                                        forgetTake = rhythmVm::forgetTake,
                                        realign = rhythmVm::realignTake,
                                        punch = { id, from, to ->
                                            if (rhythmVm.refusedPassage(id)) { /* said on screen */ } else if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                                                rhythmVm.redoBarsOfTake(id, from, to)
                                            } else {
                                                audioPunch = "$id,$from,$to"
                                                audioMicPermission.launch(Manifest.permission.RECORD_AUDIO)
                                            }
                                        },
                                        setMonitor = { on -> com.pocketstudio.app.settings.SettingsStore.update(context) { it.copy(monitorVoice = on) } },
                                        listenAlone = rhythmVm::listenToTakesAlone,
                                        holdAlone = rhythmVm::holdAlone,
                                    ),
                                    modifier = partModifier,
                                )
                                }
                            } else {
                            val remixState by remixVm.state.collectAsStateWithLifecycle()
                            val sets by remixVm.sets.collectAsStateWithLifecycle()
                            val modelInstalled by remixVm.modelInstalled.collectAsStateWithLifecycle()
                            val preview by remixVm.preview.collectAsStateWithLifecycle()
                            val remixMemory by remixVm.memoryProblem.collectAsStateWithLifecycle()
                            val remixMemoryNever by remixVm.memoryNever.collectAsStateWithLifecycle()
                            // The free memory changes: read again each time the Remix page is shown.
                            LaunchedEffect(Unit) { remixVm.checkMemory() }
                            // « Écouter » belongs to this page: leaving it stops the song (audit 02 M6),
                            // never mixed into the project played elsewhere. Turning the phone keeps it.
                            DisposableEffect(Unit) {
                                onDispose { if (context.findActivity()?.isChangingConfigurations != true) remixVm.stop() }
                            }
                            val remixLoading by rhythmVm.remixLoading.collectAsStateWithLifecycle()
                            val remixStretching by rhythmVm.remixStretching.collectAsStateWithLifecycle()
                            val overview by rhythmVm.stemOverview.collectAsStateWithLifecycle()
                            val stemPosition by rhythmVm.stemPosition.collectAsStateWithLifecycle()
                            // A8 (audit remix 1215): a song of the library cut apart has its own board; the project's stays.
                            val apart by rhythmVm.apartBoard.collectAsStateWithLifecycle()
                            LaunchedEffect(Unit) {
                                lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { rhythmVm.pollStemPosition() }
                            }
                            LaunchedEffect(Unit) {
                                lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { remixVm.pollPreview() }
                            }
                            val project by rhythmVm.project.collectAsStateWithLifecycle()
                            val transport by rhythmVm.transport.collectAsStateWithLifecycle()
                            val sampleTask by rhythmVm.sampleTask.collectAsStateWithLifecycle()
                            val remixPadBars by rhythmVm.remixPadBars.collectAsStateWithLifecycle()
                            val stemPadAsk by rhythmVm.stemPadAsk.collectAsStateWithLifecycle()
                            val remixCut by rhythmVm.remixCut.collectAsStateWithLifecycle()
                            val remixSampleInfo by rhythmVm.sampleInfo.collectAsStateWithLifecycle()
                            // R2: the project's song, where the song's voice can come in.
                            val remixPlan = remember(project.song, project.scenes, project.stepsPerBar) {
                                project.song.takeIf { it.isNotEmpty() }?.let { song ->
                                    com.pocketstudio.app.remix.SongPlan(
                                        song.map { partName(project, it.scene) to project.partSteps(it) },
                                        project.stepsPerBar,
                                        com.pocketstudio.model.RemixVoice.places(project) { partName(project, it) },
                                    )
                                }
                            }
                            // The project's ▶ and « Écouter » never sound together (remix lot 1, Sarah: two voices at
                            // once): ▶ from the top bar, a part touched or « Jouer depuis… » stops « Écouter » too.
                            LaunchedEffect(transport.playing) { if (transport.playing) remixVm.pause() }
                            // The stem board's actions (B3, the board itself is B1's): a stretch heard alone
                            // and the Remix's « Écouter » share the preview player, never sound together.
                            val stemBoard = remember(rhythmVm, remixVm) { rhythmVm.stemBoard.beforePlay(remixVm::stop) }
                            // CMA-13: « Annuler » or « Rétablir » changed the song's cuts: the cut screen (which reads them only
                            // when it opens) opens again on them, never showing a piece the project no longer has.
                            val cutsBack by rhythmVm.cutsBack.collectAsStateWithLifecycle()
                            var cutsSeen by remember { mutableIntStateOf(cutsBack) }
                            val visitKey = remixVisit(studioVisit, stemBoard)
                            androidx.compose.runtime.key(cutsBack, visitKey) {
                            RemixScreen(
                                RemixUi(
                                    modelInstalled, remixState, sets, preview,
                                    remix = project.remix,
                                    remixLoading = remixLoading,
                                    stretching = remixStretching,
                                    transportPlaying = transport.playing,
                                    projectBpm = project.tempoBpm,
                                    padTask = when (val t = sampleTask) {
                                        is SampleTask.Busy -> t.message
                                        is SampleTask.Failed -> t.message
                                        else -> null
                                    },
                                    overview = overview,
                                    position = stemPosition,
                                    memoryProblem = remixMemory,
                                    memoryNever = remixMemoryNever,
                                    plan = remixPlan,
                                    songSteps = project.remixSteps(),
                                    padBars = remixPadBars,
                                    cut = remixCut?.let { c ->
                                        val sample = project.drums.lanes.getOrNull(c.lane)?.sample
                                        val info = sample?.let { remixSampleInfo[it.file] }
                                        com.pocketstudio.app.remix.RemixCutUi(c.lane, c.message, sample, info?.seconds ?: 0.0, info?.peaks ?: FloatArray(0))
                                    },
                                    padAsk = stemPadAsk?.let { com.pocketstudio.app.remix.PadAsk(it.lane, com.pocketstudio.app.rhythm.padName(project, it.lane), List(16) { l -> com.pocketstudio.app.rhythm.padName(project, l) }) },
                                    projectKey = com.pocketstudio.app.remix.keyLabel(project.harmony, SettingsStore.state.value.englishNotes),
                                    board = apart ?: overview?.let { ov ->
                                        project.remix.setId?.let { id ->
                                            com.pocketstudio.app.remix.StemBoardUi(id, project.remix.name, ov.frames, project.remix.songBpm, project.remix.firstBeat, rhythmVm.boardPeaks, songFrame = rhythmVm.stemPosition)
                                        }
                                    },
                                ),
                                RemixActions(
                                    effects = { fxChannel = 3 },
                                    downloadModel = { remixVm.downloadModel(); askNotifications() },
                                    checkMemory = remixVm::checkMemory,
                                    pickSong = { pickSong.launch(arrayOf("audio/*")) },
                                    cancel = remixVm::cancel,
                                    dismiss = remixVm::dismiss,
                                    // « Écouter » stops the project and the board's stretch first (they never sound together).
                                    playAll = { set -> stemBoard.stop(); if (rhythmVm.transport.value.playing) rhythmVm.togglePlay(); remixVm.playAll(set) },
                                    toggleStem = { set, stem ->
                                        stemBoard.stop()
                                        // A switch of another song (or of none playing) starts « Écouter ».
                                        if (remixVm.preview.value?.setId != set.id && rhythmVm.transport.value.playing) rhythmVm.togglePlay()
                                        remixVm.toggleStem(set, stem)
                                    },
                                    pause = remixVm::pause,
                                    stemToLive = rhythmVm::stemToLive,
                                    setFollowTempo = rhythmVm::setRemixFollowTempo,
                                    delete = remixVm::delete,
                                    useSong = { set ->
                                        // R2: the parts switched off while listening (« Voix » alone) come in muted; « Écouter »
                                        // then stops: the song now plays with the project (remix lot 1: two voices at once).
                                        val heard = preview?.takeIf { it.setId == set.id }?.on ?: remixVm.heardFor(set.id)
                                        remixVm.pause()
                                        // Step 5c: its choices first (« Mettre Boys dans mon projet »).
                                        songImportFromHome = false
                                        songImport = set to heard
                                    },
                                    // A8 (audit remix 1215): « Découper ce que je veux » opens the song's cut screen and nothing
                                    // else: the project's song, its cuts and its undo stay as they were; the cuts go to the workshop.
                                    cutSong = { set ->
                                        remixVm.pause()
                                        if (rhythmVm.project.value.remix.setId != set.id) rhythmVm.cutApart(set)
                                    },
                                    cutClosed = { rhythmVm.stemBoard.drumTarget = null; rhythmVm.closeApart() },
                                    clearRemix = rhythmVm::clearRemix,
                                    // The project's ▶ and « Écouter » never sound together.
                                    togglePlay = { remixVm.pause(); stemBoard.stop(); rhythmVm.togglePlay() },
                                    board = stemBoard,
                                    // Remix audit 1215, P8: « Voir » after « Sur une piste »: the song's timeline, where the new track is.
                                    seeSong = {
                                        stemBoard.stop()
                                        if (rhythmVm.project.value.song.isNotEmpty()) { partsView = false; navPrefs.partsView = false }
                                        trail.leave(here(), AppTab.Morceau)
                                        go(AppTab.Morceau)
                                    },
                                    openLive = { stemBoard.stop(); rhythmVm.stemBoard.padToSee()?.let { liveEditing = it }; openLive() },
                                    openDrums = { stemBoard.stop(); trail.leave(here(), AppTab.Rythme); go(AppTab.Rythme) },
                                    retry = remixVm::retry,
                                    setStartBar = rhythmVm::setRemixStartBar,
                                    setStemVolume = rhythmVm::setStemVolume,
                                    toggleStemMute = rhythmVm::toggleStemMute,
                                    toggleStemSolo = rhythmVm::toggleStemSolo,
                                    stemToPad = rhythmVm::stemToPad,
                                    setStartAt = rhythmVm::setRemixStartAt,
                                    setAt = rhythmVm::setRemixAt,
                                    setPadBars = rhythmVm::setRemixPadBars,
                                    splitVoice = rhythmVm::splitVoice,
                                    drumsToKit = rhythmVm::drumsToKit,
                                    bassToNotes = rhythmVm::bassToNotes,
                                    voiceToNotes = rhythmVm::voiceToNotes,
                                    confirmPad = rhythmVm::confirmStemPad,
                                    dismissPadAsk = rhythmVm::dismissStemPadAsk,
                                    editCut = rhythmVm::editCut,
                                    playCut = rhythmVm::playCut,
                                ),
                                // Lot D: on an expanded width, the Structure beside the cut screen (in the Mode simple too: its parts' list).
                                structure = {
                                    LaunchedEffect(Unit) {
                                        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { rhythmVm.pollLiveStates() }
                                    }
                                    structureView(simple, null)
                                },
                                cutAsked = libraryCutAsk ?: project.remix.setId?.takeIf { cutsBack != cutsSeen },
                                cutAskHandled = { libraryCutAsk = null; cutsSeen = cutsBack },
                            )
                            }
                            }
                        }
                        AppTab.Outils -> PlusSpace(
                            plusEntries(
                                home = goHome,
                                projects = { showProjects = true },
                                glossary = { learn.open("") },
                                missions = startMissions,
                                bugReport = { reportBug("Plus") },
                                files = { showMyFiles = true },
                                simple = simple,
                                // Tour 6, N17 (seat C b #38: every screen changed at a touch meant for « Mes projets »): the entry
                                // asks first, with the top bar's own « Mode de ce projet ».
                                setSimple = { modeSwitchOpen = true },
                                // Tour 5, chantier 5 (G15): what the Mode simple's old ⋮ menu held, as cards.
                                simpleWays = SimplePlusWays(
                                    live = openLive,
                                    remix = openRemix,
                                    voice = openVoice,
                                    // Audit stage 2 (NavigationMapTest): the sound library in 3 touches from home on a small phone.
                                    library = { libraryLive = -1; libraryMine = false; libraryCell = null; libraryTrack = false; libraryFromMenu = true; showLibrary = true },
                                    // Audit ultra round 2, zone 1, n° 7 (seat A b looked for « Ma bibliothèque » by its name).
                                    mine = { libraryLive = -1; libraryMine = true; libraryCell = null; libraryTrack = false; libraryFromMenu = true; showLibrary = true },
                                ),
                            ),
                            page = toolPage,
                            open = { page -> trail.toolFrom = null; toolPage = page; ToolPage.save(context, page) },
                            // « ← Plus » of a page: back on the list, in both modes (tour 5, chantier 5).
                            back = { toolPage = trail.toolFrom; trail.toolFrom = null },
                            backLabel = trail.toolFrom?.label,
                            listScroll = trail.plusScroll, nested = trail.toolFrom != null,
                            // The Mode simple has no Plus space: the list's « ← Retour » goes back where its ⋮ was touched.
                            leave = if (simple) ({ toolPage = null; trail.toolFrom = null; go(plusFrom.takeIf { it != AppTab.Outils } ?: AppTab.Morceau) }) else null,
                            tiles = simple,
                            widePage = ToolPage.load(context),
                        ) { shownPage ->
                            when (shownPage) {
                                ToolPage.Aide -> com.pocketstudio.app.settings.HelpPage(
                                    com.pocketstudio.app.settings.HelpActions(
                                        openGuide = { showGuide = true },
                                        // G5: the Guide took over « Prochaine étape »: its panel, on the song.
                                        showSteps = { trail.leave(here(), AppTab.Morceau); toolPage = null; go(AppTab.Morceau); guideOpen = true; guideOverTuto = tutoHoldsTheLine; guideOpenedOn = AppTab.Morceau to null },
                                        missions = startMissions,
                                        // Testers (lot « tuto 5 »): the tutorial found again from a project (proposal in fix5-ecran.md).
                                        tuto = { modeAsk = START_TUTO },
                                        resumeTuto = if (tuto.resumable && !com.pocketstudio.app.tuto.tutoCourseFinished(tuto.saved)) ({ toolPage = null; tuto.resume() }) else null,
                                    ),
                                )
                                ToolPage.Recette -> {
                                    val state by recetteVm.state.collectAsStateWithLifecycle()
                                    RecetteScreen(
                                        state = state,
                                        stream = stream,
                                        roundTripMs = roundTrip,
                                        onUpdate = recetteVm::update,
                                        onSendReport = { recetteVm.buildReport { openUri(context, it) } },
                                        onReportProblem = { text -> recetteVm.buildProblem(text) { openUri(context, it) } },
                                    )
                                }
                                ToolPage.Reglages -> SettingsScreen(
                                    settings,
                                    AppInfo.versionLabel,
                                    SettingsActions(
                                        update = { t -> val was = SettingsStore.state.value.simpleMode; SettingsStore.update(context, t); SettingsStore.state.value.simpleMode.let { if (it != was) { keepModeHere(it); trail.clear() } } },
                                        // The default settings also open every folded card (a beginner may not find a fold again).
                                        reset = {
                                            SettingsStore.reset(context)
                                            (foldStore as? com.pocketstudio.ui.MemoryFoldStore)?.unfoldAll()
                                        },
                                        openGuide = { showGuide = true },
                                        pages = settingsPages { page -> trail.toolFrom = ToolPage.Reglages; toolPage = page },
                                    ),
                                )
                                ToolPage.Midi -> {
                                    val midi by midiVm.state.collectAsStateWithLifecycle()
                                    val project by rhythmVm.project.collectAsStateWithLifecycle()
                                    val learning by rhythmVm.learning.collectAsStateWithLifecycle()
                                    val strips = mixerStrips(project)
                                    MidiScreen(
                                        midi,
                                        MidiActions(
                                            connect = midiVm::connect,
                                            disconnect = midiVm::disconnect,
                                            scanBluetooth = { bluetoothPermission.launch(arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)) },
                                            setFollowClock = midiVm::setFollowClock,
                                            setSendClock = midiVm::setSendClock,
                                        ),
                                        com.pocketstudio.app.midi.LearnUi(
                                            mappings = project.midiMap.map { it.controller to controlLabel(it.target, project, strips) },
                                            targets = learnTargets(project, strips, rhythmVm.selectedTrack.collectAsStateWithLifecycle().value).map { controlLabel(it, project, strips) to it },
                                            waiting = learning?.let { controlLabel(it, project, strips) },
                                            learn = { rhythmVm.learn(it as? com.pocketstudio.model.AutoTarget) },
                                            remove = rhythmVm::removeMapping,
                                        ),
                                        autoKnobs = {
                                            val knobsOn by knobsVm.enabled.collectAsStateWithLifecycle()
                                            com.pocketstudio.app.midi.AutoKnobsCard(knobsOn, knobsVm::setEnabled) {
                                                knobsVm.open(midi.sources.firstOrNull { it.id == midi.connected }?.name)
                                            }
                                        },
                                        controller = {
                                            val knobSettings by knobsVm.settings.collectAsStateWithLifecycle()
                                            val learningControl by knobsVm.learningControl.collectAsStateWithLifecycle()
                                            val legendScreen by knobsVm.legendScreen.collectAsStateWithLifecycle()
                                            val name = midi.controller?.name
                                            val rows = remember(legendScreen, project, knobSettings, midi.controller) { knobsVm.legend(legendScreen) }
                                            com.pocketstudio.app.midi.ControllerCard(
                                                com.pocketstudio.app.midi.ControllerCardUi(
                                                    controller = midi.controller, monitor = midiVm.monitor.collectAsStateWithLifecycle().value, screen = legendScreen, legend = rows,
                                                    legendOn = knobSettings.legend, customized = name != null && knobSettings.customized(name),
                                                    learningPads = midi.learningPads, learningControl = learningControl,
                                                ),
                                                com.pocketstudio.app.midi.ControllerCardActions(
                                                    pickScreen = knobsVm::pickLegend,
                                                    setLegend = knobsVm::setLegend,
                                                    learnPads = { on -> if (on) { padsHeard.clear(); midiVm.learnPads(true) } else finishPads() },
                                                    learnControl = knobsVm::learnControl,
                                                    forget = { name?.let(knobsVm::forget) },
                                                    openKnobs = { knobsVm.open(name) },
                                                ),
                                            )
                                        },
                                    )
                                }
                                ToolPage.Fond -> BackgroundPage()
                                ToolPage.Latence -> {
                                    val state by latencyVm.state.collectAsStateWithLifecycle()
                                    LatencyScreen(
                                        state = state,
                                        stream = stream,
                                        lastRoundTripMs = roundTrip,
                                        engineAvailable = engineAvailable,
                                        onMeasure = {
                                            if (hasMic(context)) latencyVm.measure()
                                            else micPermission.launch(Manifest.permission.RECORD_AUDIO)
                                        },
                                    )
                                }
                                ToolPage.Son -> {
                                    val state by studioVm.state.collectAsStateWithLifecycle()
                                    // Leaving the page (another tab, another tool) stops the 440 Hz.
                                    androidx.compose.runtime.DisposableEffect(studioVm) { onDispose { studioVm.stop() } }
                                    StudioScreen(
                                        state = state,
                                        stream = stream,
                                        engineAvailable = engineAvailable,
                                        onTogglePlay = studioVm::togglePlaying,
                                        onFrequency = studioVm::setFrequency,
                                        onVolume = studioVm::setVolume,
                                    )
                                }
                            }
                        }
                        // Shown above (return@Scaffold): never here.
                        AppTab.Live -> Unit
                        // Mode simple: « Envoyer », the « Fini ? » page.
                        AppTab.Envoyer -> com.pocketstudio.ui.ReadingWidth(maxWidth = 640.dp) {
                            com.pocketstudio.app.export.ShareSheetRoute(
                                rhythmVm, sharePrefs, close = {},
                                toStructure = { trail.leave(here(), AppTab.Morceau); go(AppTab.Morceau) },
                                // Audit final (01 M6, 05, 08): no « Voir dans Mix » (it left the Mode simple without a word).
                                toMixer = null,
                                otherExports = { trail.leave(here(), AppTab.Mixeur); SettingsStore.update(context) { it.copy(simpleMode = false) }; passByMode(false); carryShareFormat(); go(AppTab.Mixeur); mixerFocus = com.pocketstudio.app.mixer.Where.Export },
                                video = { showVideo = true },
                                page = true,
                                sendProject = zipSender::sendOpen,
                            )
                        }
                    }
                } }
                }
                }
            }
            // Audit final: lying down, the Guide's panel on the side (the screen keeps its height), not half of it under.
            if (guideSide) {
                val sideUi by guideVm.ui.collectAsStateWithLifecycle()
                val sideListening by guideListen.state.collectAsStateWithLifecycle()
                com.pocketstudio.app.guide.GuidePanel(
                    sideUi, guideSelected, sideListening, guideNotice, guideActions, height = null,
                    modifier = Modifier.width((LocalConfiguration.current.screenWidthDp * GUIDE_SIDE_SHARE).dp.coerceIn(280.dp, 440.dp)).fillMaxHeight().navigationBarsPadding(),
                    reference = guideReference?.name,
                    aloneCard = aloneCard,
                )
            }
        }
    }
    if (!showLive && !showTimeline && !showLivePads) TakeLoopLine(rhythmVm, landscape, top = { topBarEnd })
    // Lot C09 (CMA-29, SEA-04): « Fait : … · Annuler » lies over the top bar, its bottom on the bar's, never over the
    // page (at the page's foot it hid the keys, « Mes fichiers », the blocks). While a take runs it keeps away and its
    // message is let go, not kept: after the take, its « Annuler » would undo the take, not what it names.
    run {
        val done by rhythmVm.done.collectAsStateWithLifecycle()
        val taking = guideQuietRec || guideQuietTaking
        LaunchedEffect(done, taking) { if (done != null && taking) rhythmVm.dismissDone() }
        // Live, Timeline, Live pads: no top bar to lie over; the line stays at the foot as before, touch going through.
        val barShown = !showLive && !showTimeline && !showLivePads
        if (barShown) DoneBar(
            done.takeIf { !taking }, undo = rhythmVm::undoDone, dismiss = rhythmVm::dismissDone, overTopBar = true,
            modifier = Modifier.layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)
                val end = if (topRowHeight >= 0) topRowTop + topRowHeight else topBarEnd
                // Taller than the row (large text): it grows down a little rather than into the status bar.
                layout(placeable.width, placeable.height) { placeable.place(0, maxOf(end - placeable.height, topRowTop, 0)) }
            }.windowInsetsPadding(SIDE_INSETS),
        ) else DoneBar(
            done.takeIf { !taking }, undo = rhythmVm::undoDone, dismiss = rhythmVm::dismissDone,
            modifier = Modifier.align(Alignment.BottomStart).navigationBarsPadding().padding(end = 56.dp),
        )
    }
    // Remix v37.4, n° 2: the notice at the thumb, just above the bars (it lay on them as a window and hid ▶ and the tabs).
    // CI 1224 (JourneyTest): under « Que veux-tu faire ? » (drawn in this window) or « Mes projets » the studio is
    // covered, and its message waits for it: the card took the touch on « Nouveau morceau ».
    notice?.takeIf { trackSheetKey == null && layersTrack == null && keptClash == null && !studioCovered && !showProjects && !pastEndQuiet }?.let { text ->
        NoticePlace(overStage = showLive || showPadLive, bottomBarPx = bottomBarPx, takes = rhythmVm.take, spots = spots, asks = asks) {
            NoticeDialog(
                text = text,
                undoFavorite = rhythmVm.favoritesBackWith(notice),
                lengthen = noticeLengthen == text,
                onClose = {
                    pastEndSong?.let { if (it !in pastEndClosed) pastEndClosed = pastEndClosed + it }
                    rhythmVm.dismissNotice()
                },
                onUndoFavorite = rhythmVm::undoFavoriteDelete,
                onLengthen = { rhythmVm.lengthenSongForRemix(); rhythmVm.dismissNotice() },
            )
        }
    }
    // Phase 36: « ? qui étiquette l'écran » over the screen, and « Voir le réglage » pointing at a control.
    if (helpLabels && !showProjects) {
        // T17-79: here, over the pages' own Retour: it hides the labels, the page stays.
        androidx.activity.compose.BackHandler(enabled = !sheetOver) { helpLabels = false }
        com.pocketstudio.app.learn.HelpLabelsOverlay(spots, hide = { helpLabels = false }, reportBug = { reportBug("étiquettes « ? »") })
    } else if (tutoUi?.demo == com.pocketstudio.app.tuto.TutoDemoPhase.SHOWING && !showProjects) {
        // n° 20: a finger on each gesture of « Montre-moi », the grid's very cell when it is one.
        val fingerOn = if (tutoUi?.gestureCell != null) listOf("step_cells") else tutoPlace.takeIf { it.first == tutoUi?.current?.id }?.second.orEmpty()
        com.pocketstudio.app.learn.SpotFingerOverlay(spots, fingerOn, tutoUi?.gesture ?: 0, tutoUi?.gestureCell, rhythmVm.project.value.stepsPerBar, tutoUi?.gestureDrag)
    } else if (tutoSpot != null && !showProjects) {
        com.pocketstudio.app.learn.SpotRingOverlay(spots, tutoSpot.orEmpty())
    } else if (guideSpot != null && !showProjects) {
        // « Voir le réglage »: the control lit for a while, and a word of what it is for until « Compris ».
        // L31-GUIDE-1, TUTOA-46 (TalkBack): the dimming is decoration, out of the reading; it was a page over the screen,
        // and only the bubble was read, never the lit button nor « Annuler ». The bubble is drawn beside it, above the bars it
        // names (it sat on the Guide's folded bar), in a room the page leaves it (C18T-43: it lay on « Nouvelle prise »).
        GuideVeil(spots, guideSpot.orEmpty())
        GuideBubblePlace(
            asks, bottomBarPx, spots, guideSpot.orEmpty(), page = Triple(here(), guideOpen, showLivePads),
            // The voice's page has no lit control: its first track's card comes in sight, with its buttons.
            reveal = { if (tab == AppTab.Audio) audioShown = rhythmVm.project.value.audioTracks.firstOrNull()?.id },
        ) { guideSpot = null }
    }
    EndPadLearning(tab == AppTab.Outils && toolPage == ToolPage.Midi && !showPadLive && !showLive && !showProjects, midiVm)
    ShellAsksHost(
        asks, rhythmVm, libraryVm, simple, onAcid = tab == AppTab.Acide, quiet = notice != null || studioCovered || showProjects,
        toVoice = { leavePadLive(rhythmVm); showPadLive = false; openVoice() }, toLibrary = { showLibrary = true },
    ) { card -> NoticePlace(false, bottomBarPx, rhythmVm.take, spots, asks, card) }
    SoundNotRead(libraryVm, elsewhere = showLibrary || livePick >= 0 || showProjects)
    PacksReadAgain(rhythmVm, libraryVm)
    SoundTakenNote(quiet = notice != null || studioCovered || showProjects || (asks.acidThere && tab == AppTab.Acide), generated = { generateVm.playing.value }) { card -> NoticePlace(showLive || showPadLive, bottomBarPx, rhythmVm.take, spots, asks, card) }
    // Pad Live (n° 25) over the studio, as an app of its own; « Que veux-tu faire ? » stays above it.
    if (showPadLive && !noProject) {
        Box(Modifier.fillMaxSize().zIndex(3f)) {
            com.pocketstudio.app.padlive.PadLiveRoute(
                rhythmVm, lifecycleOwner,
                close = {
                    leavePadLive(rhythmVm)
                    showPadLive = false
                    // T17-08: opened from « Mes projets », ← gives them back.
                    // Lot B3 (persona Claire): ← left her in the « Live » project's drum grid, a studio she never
                    // asked for; Pad Live is an app of its own: ← goes back to « Que veux-tu faire ? ».
                    if (trail.last?.projects == true) {
                        val wasPlaying = rhythmVm.transport.value.playing
                        trail.clear(); showProjects = true
                        openScope.launch { stopAndSave(wasPlaying) }
                    } else goHome()
                },
                browse = { pad -> rhythmVm.dismissSampleError(); livePick = pad },
                // « Plus » › Briques: the Live page of the same project, Pad Live closed under it.
                openLive = { rhythmVm.padLive.played.endForCut(); showPadLive = false; openLive(); liveFromPadLive = true },
                openEffects = { fxFromPadLive = true; fxChannel = it },
                fete = libraryVm::liveStarter,
                welcome = padLiveWelcome,
                welcomed = { padLiveWelcome = false },
                challengeAsked = padLiveChallenge,
                challengeOpened = { padLiveChallenge = false },
            )
        }
    }
    // Over everything of the studio: « Que veux-tu faire ? ».
    launchChooser()
    }
    }
    } }
    // Over everything of the studio, the first launch's welcome (its own « Simple ou Pro ? » outlives the mode's key).
    firstLaunch()

    LaunchPrompts(mainVm)
    val bugProject by rhythmVm.project.collectAsStateWithLifecycle()
    com.pocketstudio.app.report.BugReportHost(bugVm, com.pocketstudio.model.DefaultNames.shown(bugProject.name))
}

/** What the screens under it find again: how the timeline was left (V1-111), the live pads for a drum pad's sound (V1-090). */
@Composable
private fun FoundAgain(rhythmVm: RhythmViewModel, libraryVm: com.pocketstudio.app.library.SoundLibraryViewModel, content: @Composable () -> Unit) {
    val keep = rememberSaveable(rhythmVm, saver = com.pocketstudio.app.session.TimelineKeep.Saver) { com.pocketstudio.app.session.TimelineKeep() }
    val scope = rememberCoroutineScope()
    val toLive = remember(rhythmVm, libraryVm, scope) {
        { lane: Int, say: (String) -> Unit -> drumPadToLive(rhythmVm, libraryVm, scope, lane, say) }
    }
    androidx.compose.runtime.CompositionLocalProvider(
        com.pocketstudio.app.session.LocalTimelineKeep provides keep, com.pocketstudio.app.rhythm.LocalPadToLive provides toLive, content = content,
    )
}

/**
 * V1-090: drum pad [lane]'s sound on the first empty live pad, [say] told what happens: its own file as it is, else the
 * kit's sound made into one, as the library puts it.
 */
private fun drumPadToLive(
    vm: RhythmViewModel, library: com.pocketstudio.app.library.SoundLibraryViewModel, scope: kotlinx.coroutines.CoroutineScope, lane: Int,
    say: (String) -> Unit,
) {
    val p = vm.project.value
    val sample = p.drums.lanes.getOrNull(lane)?.sample
    val name = com.pocketstudio.app.rhythm.padName(p, lane)
    val pads = 0 until com.pocketstudio.model.LivePads.MAX
    fun already(pad: Int) = say(tr("« %1\$s » est déjà sur le pad live %2\$d : pas de copie.", name, pad + 1))
    fun full() = say(tr("Les 16 pads live sont pris : vides-en un dans Live › Pads."))
    fun done(pad: Int) = say(tr("« %1\$s » est sur le pad live %2\$d.", name, pad + 1))
    val free = pads.firstOrNull { p.live.at(it) == null }
    if (sample != null) {
        pads.firstOrNull { p.live.at(it)?.file == sample.file }?.let { return already(it) }
        val pad = free ?: return full()
        vm.liveFromDrumPad(pad, lane)
        return done(pad)
    }
    val stored = com.pocketstudio.app.rhythm.DrumKitInfo.names[lane]
    // The name alone does not make it the kit's sound: what the pad holds is read once the kit's is there.
    val named = pads.filter { p.live.at(it)?.name == stored }
    if (free == null && named.isEmpty()) return full()
    if (!com.pocketstudio.engine.NativeEngine.isAvailable) return say(tr("Ce son n'a pas pu être lu."))
    if (free != null) say(tr("%1\$s vers le pad live %2\$d…", name, free + 1))
    var read = false
    var unread: kotlinx.coroutines.Job? = null
    library.use(com.pocketstudio.app.library.SoundRef.Kit(lane)) { pcm ->
        read = true
        unread?.cancel()
        scope.launch {
            val live = vm.project.value.live
            val same = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                named.firstOrNull { i -> live.at(i)?.let { c -> runCatching { vm.padSamples.read(c.file).data.contentEquals(pcm.data) }.getOrDefault(false) } == true }
            }
            if (same != null) return@launch already(same)
            val pad = pads.firstOrNull { vm.project.value.live.at(it) == null } ?: return@launch full()
            if (!vm.placeOnLivePad(pad, pcm, stored, oneShot = true)) return@launch say(tr("Un son est encore en train d'être posé ou enregistré : réessaie dans un instant."))
            // Said once it is there, or why it is not (a full phone).
            val end = vm.sampleTask.first { vm.project.value.live.at(pad) != null || it !is com.pocketstudio.app.rhythm.SampleTask.Busy }
            if (vm.project.value.live.at(pad) != null) done(pad)
            else say((end as? com.pocketstudio.app.rhythm.SampleTask.Failed)?.message ?: tr("Ce son n'a pas pu être lu."))
        }
    }
    // The library calls back only with the sound: not readable, it says so on its own page, not open here.
    if (!read) unread = scope.launch {
        val words = tr("Ce son n'a pas pu être lu.")
        library.packs.first { words in it.message.orEmpty() }
        say(words)
    }
}

/** « Partager » of Mix on its file; gone from the phone, it is said, and made again on a touch (C18-fichiers-39). */
@Composable
private fun rememberMixShare(vm: RhythmViewModel): (List<java.io.File>) -> Boolean =
    com.pocketstudio.app.export.rememberFileShare(tr("Partager le morceau"), tr("Refaire l'export")) { gone ->
        if (gone.all { it.extension == "mid" }) vm.exportMidi() else vm.exportWav()
    }

/** C18-parcours-15: over Pad Live's « Live », the list of songs read before one is looked for in it (« nothing yet » is not « none »). */
private suspend fun ProjectsViewModel.listReadAfterPadLive(vm: RhythmViewModel) {
    if (vm.project.value.padLive.home) state.first { !it.loading }
}

/** Why another song is not opened: the open one could not be saved. */
private fun notSavedText(failed: Throwable): String =
    if (failed.isStorageFull()) tr("Le morceau n'a pas pu être sauvegardé (appareil plein ?) : libère de la place avant d'en ouvrir un autre.")
    else tr("Le morceau n'a pas pu être sauvegardé (%s) : il reste ouvert, réessaie dans un instant.", failed.forUser())

/**
 * Pad Live's own song, found or made, given to [open] once it is there. C18-parcours-01: it could not be made: said, then
 * [refused], and nothing opens. C18-parcours-15: the list is read first (else a second « Live » was made). [asked]: its
 * card is still on screen (a second touch, or another choice made while waiting, opens nothing). The song left is saved
 * first: it could not be, that is said and Pad Live does not open over it. Of several « Live » (copies made before
 * C18-parcours-07), the one still named so.
 */
private suspend fun ProjectsViewModel.padLiveSong(vm: RhythmViewModel, asked: () -> Boolean, refused: () -> Unit, open: (String) -> Unit) {
    if (padLiveMaking) return
    state.first { !it.loading }
    if (!asked() || padLiveMaking) return
    val lives = state.value.projects.filter { it.padLive && !it.unreadable }
    val home = lives.firstOrNull { it.name == com.pocketstudio.model.PadLive.newProject().name } ?: lives.firstOrNull()
    if (home?.id != vm.projectId) {
        vm.keepTake()
        vm.flushNow()
        vm.session.lastSaveError.value?.let { sayOnScreen(notSavedText(it)); refused(); return }
        if (!asked() || padLiveMaking) return
    }
    if (home != null) { sayLeftForPadLive(vm, home.id); open(home.id); return }
    padLiveMaking = true
    create(com.pocketstudio.model.PadLive.newProject(), failed = { padLiveMaking = false; sayOnScreen(it); refused() }) { id ->
        padLiveMaking = false
        if (asked()) { sayLeftForPadLive(vm, id); open(id) } else refused()  // another card chosen meanwhile: « Live » waits in the list
    }
}

/** Audit ultra round 2, zone 1, n° 4 (seat A b: « Remix » left behind in silence): Pad Live has its own project, said. */
private fun ProjectsViewModel.sayLeftForPadLive(vm: RhythmViewModel, live: String) {
    val left = vm.project.value
    if (CurrentProject.isNone(vm.projectId) || left.padLive.home || live == vm.projectId || (left.remix.setId == null && !left.hasMusicOfItsOwn())) return
    sayOnScreen(tr("Pad Live a son propre morceau « Live » : « %s » t'attend dans Mes projets.", com.pocketstudio.model.DefaultNames.shown(left.name)))
}

/** The assistant's song written (C18-fichiers-20): the assistant left meanwhile, nothing is kept, said nor opened. */
private fun ProjectsViewModel.createForWizard(library: com.pocketstudio.app.library.SoundLibraryViewModel, song: Project, sounds: Map<String, com.pocketstudio.app.audio.Pcm>, made: (String) -> Unit) {
    val waits = library.wizardStillWaits()
    create(song, sounds, failed = { if (waits()) library.createFailed(it) }) { id -> if (waits()) made(id) else discardNew(id) }
}

@Composable
private fun LaunchPrompts(vm: MainViewModel) {
    val context = LocalContext.current
    val update by vm.update.collectAsStateWithLifecycle()

    // A crash of the last session is offered by the banner under the top bar (« Signaler un bug »),
    // which holds nothing back: the update prompt still shows.
    when (val u = update) {
        is UpdateState.Available, is UpdateState.Failed -> {
            val info = if (u is UpdateState.Available) u.info else (u as UpdateState.Failed).info
            ScaledAlertDialog(
                onDismissRequest = { vm.dismissUpdate(remember = false) },
                title = { Text(tr("Nouvelle version %s", info.versionName)) },
                text = {
                    // Long notes scroll: the buttons always stay on screen.
                    Column(Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState())) {
                        if (u is UpdateState.Failed) Text(tr("Le téléchargement a échoué, on retente ?"), color = Neon.RedText)
                        Text(info.notes.ifBlank { tr("Une nouvelle version est prête.") })
                    }
                },
                confirmButton = { TextButton(onClick = vm::installUpdate) { Text(tr("Installer")) } },
                dismissButton = { TextButton(onClick = { vm.dismissUpdate() }) { Text(tr("Plus tard")) } },
            )
        }
        is UpdateState.Downloading -> ScaledAlertDialog(
            onDismissRequest = {},
            title = { Text(tr("Téléchargement…")) },
            text = { LinearProgressIndicator(progress = { u.progress }) },
            confirmButton = {},
            dismissButton = { TextButton(onClick = vm::cancelUpdate, modifier = Modifier.testTag("update_cancel")) { Text(tr("Annuler")) } },
        )
        UpdateState.None -> Unit
    }
}

/** The tabs that edit one scene: the top bar shows which, and picks another. */
private val SCENE_TABS = setOf(AppTab.Rythme, AppTab.Acide, AppTab.Synthe)

/** The lines under the top bar keep clear of a side navigation bar and the camera hole (lying down). */
private val SIDE_INSETS: androidx.compose.foundation.layout.WindowInsets
    @Composable get() = androidx.compose.foundation.layout.WindowInsets.safeDrawing.only(androidx.compose.foundation.layout.WindowInsetsSides.Horizontal)

/** The top bar's scene chip: every scene of the session by its title, the one edited, the empty ones. */
internal fun sceneChip(p: Project): SceneChipUi {
    val all = p.allScenes
    val count = maxOf(all.size, p.scene + 1).coerceAtMost(Scene.MAX)
    return SceneChipUi(
        current = p.scene,
        titles = List(count) { p.sceneTitle(it) },
        empty = (0 until count).filter { all.getOrNull(it)?.isEmpty != false }.toSet(),
    )
}

/** What the scene shown is, in a sentence: new and empty, a fresh copy of another, or nothing to say. */
internal fun sceneInfo(p: Project, copied: Pair<Int, Int>? = null): String {
    val name = Scene.NAMES[p.scene]
    val all = p.allScenes
    // The part this one was just copied from, while both still hold the same music (SEA-03).
    val source = copied?.takeIf { it.first == p.scene }?.second?.takeIf { src ->
        val a = all.getOrNull(src)
        val b = all.getOrNull(p.scene)
        a != null && b != null && !b.isEmpty && a.copy(name = "", label = "") == b.copy(name = "", label = "")
    }
    // T17-132: the part the copy was made from never says it is a copy of its copy, even placed after it.
    val from = source ?: p.copyOf(p.scene)?.takeUnless { copied?.second == p.scene && copied.first == it }
    val global = if (p.audioTracks.any { it.clip != null } || p.remix.setId != null) " " + tr("Les pistes audio et le remix jouent dans toutes les parties.") else ""
    return when {
        all.getOrNull(p.scene)?.isEmpty != false -> tr("Partie %s : nouvelle et vide. Remplis-la dans Rythme, Acide ou Synthé.", name) + global
        else -> from?.let { tr("Partie %1\$s : copie de la partie %2\$s. Change-la pour en faire une variante, ou « Vider ».", name, Scene.NAMES[it]) } ?: ""
    }
}

private val MIC_REFUSED: String get() = tr("Le micro est refusé : autorise-le dans les réglages de l'appareil (Autorisations › Micro), puis réessaie.")

/** The microphone refused on the Live page: why nothing records, and the way to allow it (Android may ask no more). */
@Composable
private fun MicRefusedDialog(close: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    ScaledAlertDialog(
        onDismissRequest = close,
        text = { Text(MIC_REFUSED) },
        confirmButton = {
            TextButton(onClick = {
                close()
                runCatching {
                    context.startActivity(
                        Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    )
                }
            }, modifier = Modifier.testTag("permission_settings")) { Text(tr("Ouvrir les réglages")) }
        },
        dismissButton = { TextButton(onClick = close) { Text(tr("Plus tard")) } },
    )
}

/**
 * « Enregistrer » on a pad of the Live: the permission first when it is missing ([refused] without it), then the count,
 * over the pad's sheet (which hides the page's own line), with « Annuler ».
 */
@Composable
private fun rememberLivePadMic(vm: RhythmViewModel, refused: () -> Unit): (Int) -> Unit {
    val context = LocalContext.current
    // The pad waits here while the permission is asked.
    var asked by rememberSaveable { mutableIntStateOf(-1) }
    var counting by rememberSaveable { mutableStateOf(false) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted && asked >= 0) counting = vm.recordOntoLivePad(asked) else if (!granted) refused()
    }
    if (counting) {
        val count = vm.sampleTask.collectAsStateWithLifecycle().value as? SampleTask.Busy
        LaunchedEffect(count == null) { if (count == null) counting = false }
        if (count != null) ScaledAlertDialog(
            onDismissRequest = vm::cancelResample,
            properties = androidx.compose.ui.window.DialogProperties(dismissOnClickOutside = false),
            modifier = Modifier.testTag("live_count"),
            text = { Text(count.message, style = MaterialTheme.typography.titleLarge) },
            confirmButton = { TextButton(onClick = vm::cancelResample, modifier = Modifier.testTag("live_count_cancel")) { Text(tr("Annuler")) } },
        )
    }
    return { pad ->
        asked = pad
        if (hasMic(context)) counting = vm.recordOntoLivePad(pad) else permission.launch(Manifest.permission.RECORD_AUDIO)
    }
}

private fun hasMic(context: Context) =
    ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED

private fun openUri(context: Context, uri: Uri) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, tr("Aucun navigateur pour ouvrir GitHub"), Toast.LENGTH_LONG).show()
    }
}

/**
 * What is said when the way to « Que veux-tu faire ? » stopped the music (tour 6, N16): « ■ Arrêté », the app's own
 * sign and word for it, and that the song is [saved] when it is.
 */
internal fun musicStoppedForHome(saved: Boolean): String =
    "■ " + tr("Arrêté") + if (saved) " · " + tr("Ton morceau est sauvegardé.") else ""

/** T12-01: what is said on the way home: the music stopped ([musicStoppedForHome]), an export still running, or both. */
internal fun saidForHome(musicStopped: Boolean, saved: Boolean, exporting: Boolean): String = listOfNotNull(
    if (musicStopped) musicStoppedForHome(saved) else null,
    if (exporting) tr("Ton export continue.") else null,
).joinToString("\n")

/**
 * Drums, acid, every instrument track in its colour, then the remix. Tour 8 (D7): the Sons page's rule (tracksUiOf's
 * filter) is the one source of the tracks named: the first track deleted and still blank, or hidden by a tutorial
 * ([hideFirst]), is no strip either, so the Mixer and the Sons name the same tracks, in the same order.
 */
fun mixerStrips(p: com.pocketstudio.model.Project, hideFirst: Boolean = false): List<com.pocketstudio.app.mixer.StripInfo> =
    listOf(com.pocketstudio.app.mixer.StripInfo(0, "Batterie"), com.pocketstudio.app.mixer.StripInfo(1, com.pocketstudio.model.DefaultNames.ACID)) +
        p.instrumentTracks.filter { !((hideFirst || p.firstTrackDeleted) && it.id == 0) }.map { t ->
            com.pocketstudio.app.mixer.StripInfo(com.pocketstudio.model.InstrumentTrack.mixerChannel(t.id), t.name, com.pocketstudio.ui.trackColor(t.color))
        } +
        p.audioTracks.map { t ->
            com.pocketstudio.app.mixer.StripInfo(com.pocketstudio.model.AudioTrack.mixerChannel(t.id), t.name, com.pocketstudio.app.audiotracks.audioTrackColor(t))
        } +
        // Step 5a: the song's group strip, named after it (its four stems under it, see SongTracksCard).
        (
            p.remix.takeIf { it.setId != null }?.let { com.pocketstudio.app.mixer.StripInfo(3, it.name.ifBlank { "Remix" }, com.pocketstudio.app.remix.SONG_COLOR) }
                ?: com.pocketstudio.app.mixer.StripInfo(3, "Remix")
        )

/**
 * T12-40: the Pro console's strips: [mixerStrips] without the acid and the remix a song does not have. One stays when
 * the song plays it, when something was set on it (its fader, its effects, an automation), so no setting is out of
 * reach, and the acid's all along a tutorial (U27: its steps point at it before its first note).
 */
internal fun songStrips(p: Project, hideFirst: Boolean = false, tuto: Boolean = false): List<com.pocketstudio.app.mixer.StripInfo> {
    fun touched(ch: Int) = p.automation.any { it.target.ch == ch } ||
        p.mixer.channels.getOrNull(ch).let { it != null && it != com.pocketstudio.model.Channel() }
    return mixerStrips(p, hideFirst).filter { s ->
        when (s.ch) {
            1 -> tuto || acidPlays(p) || touched(1)
            // The live pads play through the Remix strip too.
            3 -> !p.remix.setId.isNullOrEmpty() || p.live.all.any { it != null } || touched(3)
            else -> true
        }
    }
}

/** What the effects box does, wherever it shows (one box for every sound). */
fun effectsActions(vm: RhythmViewModel): MixerActions = MixerActions(
    setInsertType = vm::setInsertType,
    setInsertParam = vm::setInsertParam,
    setSend = vm::setSend,
    quick = quickFxActions(vm),
    setInsertBypass = vm::setInsertBypass,
    moveInsert = vm::moveInsert,
    kindOf = { ch -> vm.project.value.soundKindOf(ch) },
    longFxCount = { type -> vm.project.value.mixer.longFxCount(type) },
    cpuBusy = vm.cpuBusy,
    setInsertScenes = vm::setInsertScenes,
    scenes = vm.sceneLabels,
    meters = vm.meters,
    watchMeters = vm::pollMeters,
    reductions = vm.reductions,
)

/** A strip's quick controls and ready-made effects (hold to listen, starred ones kept on the phone). */
fun quickFxActions(vm: RhythmViewModel): com.pocketstudio.app.mixer.QuickFxActions = com.pocketstudio.app.mixer.QuickFxActions(
    vm::setMacro, vm::setMacroPair, vm::applyFx,
    audition = vm::auditionFx,
    favourites = SettingsStore.favouriteFx,
    toggleFavourite = { id -> SettingsStore.toggleFavouriteFx(vm.getApplication(), id) },
)

/**
 * The timeline rows: drums, acid, then each instrument and audio track in its colour; an audio
 * take's waveform from [info] (the loaded sounds' peaks) when it is there.
 */
fun timelineRows(
    p: Project, info: Map<String, com.pocketstudio.app.rhythm.SampleInfo> = emptyMap(),
    stems: com.pocketstudio.app.rhythm.StemOverview? = null,
): List<com.pocketstudio.app.session.TimelineRow> =
    listOfNotNull(
        com.pocketstudio.app.session.TimelineRow(com.pocketstudio.model.SongPart.DRUMS, "Batterie", com.pocketstudio.app.live.DRUMS_COLOR),
        // Audit ultra round 1, n° 32: an Acid 303 that plays nowhere is not shown (the assistant's Boom bap
        // seemed to add a track it never offered), as in « Mes pistes »; its tab is still in Sons.
        com.pocketstudio.app.session.TimelineRow(com.pocketstudio.model.SongPart.ACID, com.pocketstudio.model.DefaultNames.ACID, com.pocketstudio.app.acid.AcidLook.Track)
            .takeIf { acidPlays(p) },
    ) + p.instrumentTracks.map { t ->
        com.pocketstudio.app.session.TimelineRow(com.pocketstudio.model.SongPart.inst(t.id), t.name, com.pocketstudio.ui.trackColor(t.color))
    } + p.audioTracks.map { t ->
        // Where its take is really heard in each part (its scene's parts, its place in the song).
        val clip = t.clip
        com.pocketstudio.app.session.TimelineRow(
            com.pocketstudio.model.SongPart.audio(t.id), t.name, com.pocketstudio.app.audiotracks.audioTrackColor(t), spans = p.audioSpans(t.id),
            peaks = clip?.let { info[it.file]?.peaks },
            takeSteps = clip?.steps(p.tempoBpm) ?: 0,
            takeStart = if (clip?.song == true) clip.start else -1,
        )
    } + remixRows(p, stems)

/**
 * Step 5a: the song's folder (« Boys », where the Live column plays it) and its four stems under
 * it, voice first, each with its waveform from where the song is heard ([stems]: their peaks).
 */
fun remixRows(p: Project, stems: com.pocketstudio.app.rhythm.StemOverview? = null): List<com.pocketstudio.app.session.TimelineRow> {
    val r = p.remix
    if (r.setId == null) return emptyList()
    val rate = com.pocketstudio.engine.OfflineExport.SAMPLE_RATE
    val seconds = r.seconds.takeIf { it > 0 } ?: stems?.let { it.frames.toDouble() / rate } ?: 0.0
    val spans = p.remixSpans(seconds)
    val steps = p.remixSteps(seconds)
    val name = r.name.ifBlank { "Remix" }
    val folder = com.pocketstudio.app.session.TimelineRow(com.pocketstudio.model.SongPart.REMIX, name, com.pocketstudio.app.remix.SONG_COLOR, spans = spans)
    return listOf(folder) + com.pocketstudio.model.Remix.SHOWN_ORDER.map { i ->
        com.pocketstudio.app.session.TimelineRow(
            com.pocketstudio.model.Remix.stemKey(i), com.pocketstudio.app.remix.StemRouting.stemLabel(i), com.pocketstudio.app.remix.stemColor(i),
            // Step 5b: an edited stem shows its pieces where they play.
            spans = p.remixStemSpans(i, seconds),
            peaks = stems?.let { ov ->
                r.stems.getOrNull(i)?.clips?.let { editedPeaks(ov, i, it, r.startFrame(rate).toDouble() / rate, r.heardEnd(seconds)) }
                    ?: heardPeaks(ov, i, r.startFrame(rate))
            },
            takeSteps = steps, takeStart = r.atStep,
            // A part with a passage plays the passage, not the song from here: no curve rather than another's.
            noWave = p.song.indices.filterTo(HashSet()) { k -> p.remixCellOf(p.song[k].sceneFor(com.pocketstudio.model.SongPart.REMIX)) >= 0 },
        )
    }
}

/**
 * Step 5b: an edited stem's peaks over the song's timeline from second [from] to [to] (its pieces
 * where they play, faded, silence between), at the overview's resolution.
 */
internal fun editedPeaks(
    ov: com.pocketstudio.app.rhythm.StemOverview, stem: Int, clips: List<com.pocketstudio.model.StemClip>, from: Double, to: Double,
): FloatArray? {
    val all = ov.peaks.getOrNull(stem) ?: return null
    if (all.isEmpty() || ov.frames <= 0 || to <= from) return null
    val per = ov.frames.toDouble() / com.pocketstudio.engine.OfflineExport.SAMPLE_RATE / all.size  // seconds a bucket
    val n = ((to - from) / per).toInt().coerceIn(1, all.size * 4)
    return FloatArray(n) { k ->
        val t = from + (k + 0.5) * per
        val c = clips.lastOrNull { t >= it.at && t < it.at + it.length } ?: return@FloatArray 0f
        val src = c.from + (t - c.at)
        val v = all.getOrElse((src / per).toInt()) { 0f }
        var g = 1.0
        if (c.fadeIn > 0 && t - c.at < c.fadeIn) g *= (t - c.at) / c.fadeIn
        if (c.fadeOut > 0 && c.at + c.length - t < c.fadeOut) g *= (c.at + c.length - t) / c.fadeOut
        (v * g).toFloat()
    }
}

/** The peaks of stem [stem] from song frame [from] on (what the project hears of it). */
internal fun heardPeaks(ov: com.pocketstudio.app.rhythm.StemOverview, stem: Int, from: Long): FloatArray? {
    val all = ov.peaks.getOrNull(stem) ?: return null
    if (all.isEmpty() || ov.frames <= 0) return null
    val first = (from.toDouble() / ov.frames * all.size).toInt().coerceIn(0, all.size)
    return if (first >= all.size) null else all.copyOfRange(first, all.size)
}

/**
 * Settings a MIDI knob can move: the instrument's sound, live effects, tempo, then the mixer. C18T-76B: a model [track]
 * plays that does not hear « Déclin » nor « Couleur » is not offered them, as on its page of knobs ([KnobPages]).
 */
fun learnTargets(p: Project, strips: List<com.pocketstudio.app.mixer.StripInfo>, track: Int): List<com.pocketstudio.model.AutoTarget> {
    val t = com.pocketstudio.model.MidiMapping
    val heard = if (p.track(track).engine != 1) null else com.pocketstudio.app.midi.KnobPages.slots(com.pocketstudio.app.midi.KnobScreen.Synthe, p, track, strips)
        .map { it.target.target }.filter { it.kind == com.pocketstudio.model.AutoTarget.PLAITS }.map { it.param }
    return com.pocketstudio.app.synth.SYNTH_LABELS.map { (index, _) -> com.pocketstudio.model.AutoTarget(t.SYNTH, param = index) } +
        (1..com.pocketstudio.model.PlaitsPatch.PARAMS.size).filter { heard == null || it in heard }.map { com.pocketstudio.model.AutoTarget(t.PLAITS, param = it) } +
        listOf(0, 1).map { com.pocketstudio.model.AutoTarget(t.PERFORMANCE, param = it) } +
        com.pocketstudio.model.AutoTarget(t.TEMPO) +
        com.pocketstudio.app.mixer.automationTargets(p.mixer.channels, p.mixer.master, strips)
}

/** What a MIDI knob moves, in words. */
fun controlLabel(target: com.pocketstudio.model.AutoTarget, p: Project, strips: List<com.pocketstudio.app.mixer.StripInfo>): String =
    when (target.kind) {
        com.pocketstudio.model.MidiMapping.SYNTH ->
            tr("Synthé : %s (piste choisie)", com.pocketstudio.app.synth.SYNTH_LABELS.firstOrNull { it.first == target.param }?.second ?: tr("réglage"))
        com.pocketstudio.model.MidiMapping.PLAITS ->
            tr("Plaits : %s (piste choisie)", tr(com.pocketstudio.model.PlaitsPatch.PARAMS.getOrElse(target.param - 1) { "réglage" }))
        com.pocketstudio.model.MidiMapping.PERFORMANCE -> if (target.param == 0) tr("Effet live : filtre") else tr("Effet live : résonance")
        com.pocketstudio.model.MidiMapping.TEMPO -> tr("Tempo (60 à 200 BPM)")
        else -> com.pocketstudio.app.mixer.automationLabel(target, p.mixer.channels, p.mixer.master, strips)
    }

/** The kind of sound a drum pad usually holds, to open the library on it. */
/**
 * The sounds a pad's sheet offers (appui long on a pad): the built-in kit's voices for its kind,
 * then the downloaded packs' best sounds of that kind, each pack in turn, a dozen at most.
 */
private fun padSoundOptions(lane: Int, installed: List<com.pocketstudio.model.PackManifest>): List<com.pocketstudio.app.library.SoundOption> =
    com.pocketstudio.app.library.quickPicks(padKind(lane), installed, 12)

private fun padKind(lane: Int) = when (lane) {
    0, 1 -> "kick"
    2, 3, 10 -> "snare"
    4 -> "clap"
    5, 13 -> "hat"
    6, 12 -> if (lane == 12) "ride" else "open_hat"
    else -> "perc"
}


/** Every gesture of the Live page, to the ViewModel (a take records them). */
fun liveActionsOf(
    vm: RhythmViewModel,
    back: () -> Unit = {},
    openEffects: (Int) -> Unit = {},
    togglePlay: () -> Unit = vm::togglePlay,
    /** Lot 4b: the sound browser for an empty cell (track key, brick). */
    cellLibrary: (String, Int) -> Unit = { _, _ -> },
    /** Lot 4d: a touch on the bar's tempo (the tempo sheet). */
    openTempo: () -> Unit = {},
    /** Step 7b: « Jouer et enregistrer ici » (an audio cell asks for the microphone first). */
    recordCell: (String, Int) -> Unit = vm::recordCell,
): com.pocketstudio.app.live.LiveActions = com.pocketstudio.app.live.LiveActions(
    back = back,
    nudgeTempo = vm::nudgeTempo,
    openTempo = openTempo,
    togglePlay = togglePlay,
    setQuantum = vm::setLiveQuantum,
    restoreVersion = { vm.restoreSongVersionOrSay(it) },
    dropVersion = vm::dropSongVersion,
    noteOn = vm::liveNoteOn,
    noteOff = vm::liveNoteOff,
    launchPad = vm::launchPad,
    launchRow = vm::launchRow,
    stopTrack = vm::stopLiveTrack,
    stopAll = vm::stopLiveAll,
    press = vm::pressLive,
    retract = vm::retractLive,
    toggleMute = vm::toggleLiveMute,
    performance = vm::livePerformance,
    setReturn = vm::setLiveReturn,
    fx = quickFxActions(vm),
    setSend = vm::setSend,
    openEffects = openEffects,
    setAcid = vm::setLiveAcid,
    holdAcid = vm::holdAcidKnob,
    resetAcid = vm::resetLiveAcid,
    record = vm::togglePerformance,
    setTakeAppend = vm::setTakeAppend,
    undoTake = vm::undoPerformance,
    listenTake = vm::listenPerformance,
    dismissTake = vm::dismissPerformance,
    trackChop = vm::liveTrackChop,
    resetAll = vm::liveResetAll,
    hold = vm::liveHold,
    roll = vm::liveRoll,
    kill = vm::liveKill,
    throwFx = vm::liveThrow,
    riser = vm::liveRiser,
    buildUp = vm::setLiveBuildUp,
    drop = vm::liveDrop,
    setLock = vm::setLiveLock,
    setFxSettings = vm::setLiveFxSettings,
    setInsertParam = vm::setInsertParam,
    // Lot 4b: an empty cell filled from the Live page.
    recordCell = recordCell,
    stopCellRecording = vm::stopCellRecording,
    cellFromLibrary = cellLibrary,
    chooseRemixCell = vm.liveRemix::choose,
    clearRemixCell = vm.liveRemix::clear,
    clearCell = vm::clearCell,
    copyCell = vm::copyCell,
    drumHit = { vm.liveDrumHit(it) },
    setRows = vm::setLiveRows,
    selectTrack = vm::selectTrack,
)

/** The Live page with its state from the ViewModel; every gesture goes back to it. */
@Composable
internal fun LiveRoute(
    vm: RhythmViewModel,
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    close: () -> Unit,
    openEffects: (Int) -> Unit,
    padsActions: com.pocketstudio.app.session.LivePadsActions,
    liveEditing: Int?,
    /** Under the page's own bar: the position strip (tempo, « mes. x/y »). */
    under: (@Composable () -> Unit)? = null,
    onImmersive: (Boolean) -> Unit = {},
    onTab: (com.pocketstudio.app.live.LivePanelTab) -> Unit = {},
    /** Lot 4b: the sound browser for an empty cell (track key, brick). */
    cellLibrary: (String, Int) -> Unit = { _, _ -> },
) = LiveStateHost(vm, lifecycleOwner, liveEditing) { ui, pads ->
    // Step 7b: an audio cell records the microphone: the permission first (the cell waits here).
    val context = androidx.compose.ui.platform.LocalContext.current
    var micCell by rememberSaveable { mutableStateOf<String?>(null) }
    var micRefused by rememberSaveable { mutableStateOf(false) }
    val micAsk = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        com.pocketstudio.app.live.LiveCell.read(micCell)?.let { if (granted) vm.recordCell(it.key, it.scene) }
        micCell = null
        micRefused = !granted
    }
    if (micRefused) MicRefusedDialog { micRefused = false }
    val recordCell: (String, Int) -> Unit = { key, scene ->
        if (com.pocketstudio.model.LiveCells.kindOf(key) != com.pocketstudio.model.LiveCells.Kind.AUDIO || hasMic(context)) vm.recordCell(key, scene)
        else { micCell = com.pocketstudio.app.live.LiveCell(key, scene).save(); micAsk.launch(Manifest.permission.RECORD_AUDIO) }
    }
    // Lot 4d: the tempo in the page's own bar, its sheet here (as on the pads' full screen).
    var tempoOpen by rememberSaveable { mutableStateOf(false) }
    if (tempoOpen) {
        LaunchedEffect(Unit) { vm.beginTempoSheet() }
        TempoSheet(ui.project.tempoBpm, TempoActions(set = vm::setSheetTempo, tap = vm::tapSheetTempo, lead = ui.project.tempoLead, backToLead = vm::backToLeadTempo), onClose = { tempoOpen = false })
    }
    com.pocketstudio.app.live.LiveScreen(
        ui,
        liveActionsOf(
            vm, back = close, openEffects = openEffects, cellLibrary = cellLibrary, openTempo = { tempoOpen = true }, recordCell = recordCell,
            togglePlay = {
                // ▶ here plays what the grid shows: the scene, not the song.
                if (ui.playing) vm.togglePlay() else vm.launchRow(ui.project.scene)
            },
        ),
        pads = pads,
        padsActions = padsActions,
        under = under,
        onImmersive = onImmersive,
        onTab = onTab,
    )
}

/**
 * The live pads on the whole screen (from Morceau or the Live page's Pads), with the Live page's
 * effects sliding in: the same state, the same gestures as there.
 */
@Composable
internal fun LivePadsRoute(
    vm: RhythmViewModel,
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    close: () -> Unit,
    openEffects: (Int) -> Unit,
    padsActions: com.pocketstudio.app.session.LivePadsActions,
) = LiveStateHost(vm, lifecycleOwner, liveEditing = null) { ui, pads ->
    val columns = com.pocketstudio.app.live.liveColumnsOf(ui.project)
    val tracks = columns.map { it.name to it.color }
    val actions = liveActionsOf(vm, back = close, openEffects = openEffects)
    val fx = rememberSaveable(saver = com.pocketstudio.app.live.LiveFxState.Saver) { com.pocketstudio.app.live.LiveFxState() }
    var versionsOpen by rememberSaveable { mutableStateOf(false) }
    var tempoOpen by rememberSaveable { mutableStateOf(false) }
    com.pocketstudio.app.session.LivePadsFullScreen(
        pads, padsActions, close,
        tempoBpm = ui.project.tempoBpm, beatsPerBar = ui.project.beatsPerBar, playing = ui.playing, clockOf = ui.clockOf,
        colorOf = { i, clip -> com.pocketstudio.app.session.livePadColor(clip, i, tracks) },
        // ▶ means the same as on the Live page: the scene shown, not the song.
        togglePlay = { if (ui.playing) vm.togglePlay() else vm.launchRow(ui.project.scene) },
        effects = { m -> com.pocketstudio.app.live.LiveFx(ui, columns, actions, m, fx) },
        // The Live take from here too: the pads played are kept with it.
        record = { com.pocketstudio.app.live.RecordButton(ui.take, actions.record) },
        banner = { com.pocketstudio.app.live.TakeBanner(ui, actions, showReady = false, openVersions = { versionsOpen = true }) },
        // Lot 4a: « − 113 + » always at hand; the figure opens the tempo sheet, everything follows live.
        tempo = com.pocketstudio.app.session.StageTempo(nudge = vm::nudgeTempo, open = { tempoOpen = true }),
    )
    if (tempoOpen) {
        LaunchedEffect(Unit) { vm.beginTempoSheet() }
        TempoSheet(ui.project.tempoBpm, TempoActions(set = vm::setSheetTempo, tap = vm::tapSheetTempo, lead = ui.project.tempoLead, backToLead = vm::backToLeadTempo), onClose = { tempoOpen = false })
    }
    if (versionsOpen) {
        com.pocketstudio.app.record.SongVersionsSheet(
            ui.project,
            com.pocketstudio.app.record.SongVersionsActions(restore = { versionsOpen = false; vm.restoreSongVersionOrSay(it) }, drop = vm::dropSongVersion, close = { versionsOpen = false }),
        )
    }
}

/**
 * The Live page's state from the ViewModel, polled while shown (the grid's clock, the pads'
 * lights, the spectrum while a pad XY shows it), for the Live page and the full-screen pads.
 */
@Composable
internal fun LiveStateHost(
    vm: RhythmViewModel,
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    liveEditing: Int?,
    content: @Composable (com.pocketstudio.app.live.LiveScreenUi, com.pocketstudio.app.session.LivePadsUi) -> Unit,
) {
    val project by vm.project.collectAsStateWithLifecycle()
    val transport by vm.transport.collectAsStateWithLifecycle()
    val grid by vm.liveGrid.collectAsStateWithLifecycle()
    // The clock (30 times a second) is read only where it is shown: this page does not recompose with it.
    val clock = vm.liveClock.collectAsStateWithLifecycle()
    val clockOf = remember(clock) { { clock.value } }
    val muted by vm.liveMuted.collectAsStateWithLifecycle()
    val acid by vm.liveAcid.collectAsStateWithLifecycle()
    val returns by vm.liveReturns.collectAsStateWithLifecycle()
    val take by vm.take.collectAsStateWithLifecycle()
    val takeAppend by vm.takeAppend.collectAsStateWithLifecycle()
    val chops by vm.liveChops.collectAsStateWithLifecycle()
    val cellRecording by vm.cellRecording.collectAsStateWithLifecycle()
    val selectedTrack by vm.selectedTrack.collectAsStateWithLifecycle()
    // The effects (moved at finger speed by the DJ filter and the Montée): read only where shown.
    val liveFx = vm.liveFx.collectAsStateWithLifecycle()
    val liveFxOf = remember(liveFx) { { liveFx.value } }
    val liveStates by vm.liveStates.collectAsStateWithLifecycle()
    val sampleTask by vm.sampleTask.collectAsStateWithLifecycle()
    val liveStarting by vm.liveStarting.collectAsStateWithLifecycle()
    val remixBusy by vm.liveRemix.busy.collectAsStateWithLifecycle()
    // The output spectrum behind the pads XY: read only where drawn (the page does not recompose with it).
    val spectrum = vm.spectrum.collectAsStateWithLifecycle()
    val spectrumOf = remember(spectrum) { { spectrum.value } }
    // Measured only while a pad XY shows it (not on Tenus, Montée, the settings...).
    val spectrumUsers = remember { androidx.compose.runtime.mutableIntStateOf(0) }
    val settings by SettingsStore.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            kotlinx.coroutines.coroutineScope {
                launch { vm.pollLiveGrid() }
                launch { vm.pollLiveStates() }
                launch {
                    androidx.compose.runtime.snapshotFlow { spectrumUsers.intValue > 0 }.collectLatest { shown -> if (shown) vm.pollSpectrum() }
                }
            }
        }
    }
    androidx.compose.runtime.CompositionLocalProvider(com.pocketstudio.app.live.LocalSpectrumUsers provides spectrumUsers) {
        content(
            com.pocketstudio.app.live.LiveScreenUi(
                // Audit ultra round 3, zone 1, n° 3: a column cut in Mix shows muted here too.
                project, grid, playing = transport.playing, muted = muted + remember(project) { vm.liveCutElsewhere(project) }, acid = acid, returns = returns, take = take, takeAppend = takeAppend,
                chops = chops, takeUndoable = vm.canUndoPerformance(), clockOf = clockOf,
                spectrum = spectrumOf, beatHaptics = settings.liveBeatHaptics, fxOf = liveFxOf, cellRecording = cellRecording,
                selectedTrack = selectedTrack, remixBusy = remixBusy,
            ),
            com.pocketstudio.app.session.LivePadsUi(
                pads = project.live,
                states = liveStates,
                editing = liveEditing,
                drumSounds = project.drums.lanes.mapIndexedNotNull { i, l -> l.sample?.let { i to it.name } },
                busy = when (val t = sampleTask) {
                    is SampleTask.Busy -> t.message
                    is SampleTask.Failed -> t.message
                    else -> if (liveStarting) tr("Préparation des pads prêts à jouer…") else null
                },
                recording = (sampleTask as? SampleTask.Recording)?.seconds,
                shown = vm.stemBoard.padShown,
            ),
        )
    }
}

/** The song's curves shown on the timeline (« Morceau » mode, with points), each under its track or with the whole mix. */
fun timelineLanes(p: Project): List<com.pocketstudio.app.session.TimelineLane> {
    val strips = mixerStrips(p)
    val keys = p.partKeys
    return (keys + listOf<String?>(null)).flatMap { key ->
        p.songLanesOf(key).map { i ->
            val target = p.automation[i].target
            val full = com.pocketstudio.app.mixer.automationLabel(target, p.mixer.channels, p.mixer.master, strips)
            // Report 0.22.1: under its track a curve does not repeat the track (« Volume · Batterie » under Batterie).
            val track = if (key == null) null else strips.firstOrNull { it.ch == target.ch }?.name?.let { com.pocketstudio.model.DefaultNames.shown(it) }
            val label = track?.let { full.removeSuffix(" · $it").removePrefix("$it · ").trim() }?.takeIf { it.isNotEmpty() } ?: full
            com.pocketstudio.app.session.TimelineLane(i, key, label)
        }
    }
}

/** The « Ligne du temps » with its state from the ViewModel; every gesture goes back to it. */
@Composable
internal fun TimelineRoute(
    vm: RhythmViewModel,
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    close: () -> Unit,
    openEditor: (Int, String) -> Unit,
    openLane: (Int) -> Unit,
    /** Under the timeline's own bar: the position strip (tempo, « mes. x/y »). */
    under: (@Composable () -> Unit)? = null,
    /** Phase 36: inside the Structure space (see [com.pocketstudio.app.session.TimelineScreen]). */
    embedded: Boolean = false,
    lead: (@Composable () -> Unit)? = null,
    expand: (() -> Unit)? = null,
    trackSound: ((String) -> Unit)? = null,
    whatPlays: (Int) -> Unit = {},
) {
    val context = LocalContext.current
    val project by vm.project.collectAsStateWithLifecycle()
    val transport by vm.transport.collectAsStateWithLifecycle()
    val sessionUi by vm.sessionUi.collectAsStateWithLifecycle()
    val loop by vm.songLoop.collectAsStateWithLifecycle()
    val canUndo by vm.session.canUndo.collectAsStateWithLifecycle()
    val canRedo by vm.session.canRedo.collectAsStateWithLifecycle()
    val take by vm.audioRecording.collectAsStateWithLifecycle()
    val recording by vm.recording.collectAsStateWithLifecycle()
    val performance by vm.take.collectAsStateWithLifecycle()
    // The song's place: read only when drawn (the playhead), the screen never recomposes with it.
    val live = vm.live.collectAsStateWithLifecycle()
    val songStep = remember(live, transport.playing) { { if (transport.playing) live.value.songStep else -1 } }
    LaunchedEffect(Unit) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { vm.pollLive() }
    }
    val sampleInfo by vm.sampleInfo.collectAsStateWithLifecycle()
    val stemOverview by vm.stemOverview.collectAsStateWithLifecycle()
    val rows = remember(project, sampleInfo, stemOverview) { timelineRows(project, sampleInfo, stemOverview) }
    val lanes = remember(project) { timelineLanes(project) }
    // No undo during a take: it could remove the track it goes to.
    val undoable = take == null && !recording && !performance.running
    // The timeline's loop is a tool of that view: leaving it plays the whole song again.
    if (embedded) DisposableEffect(Unit) { onDispose { vm.setSongLoop(null) } }
    com.pocketstudio.app.session.TimelineScreen(
        under = under, embedded = embedded, lead = lead, expand = expand,
        ui = com.pocketstudio.app.session.TimelineUi(
            project, rows, lanes,
            playing = transport.playing,
            songIndex = if (transport.playing) sessionUi.shownSongIndex else -1,
            upcoming = if (transport.playing) sessionUi.upcoming(project.song.size, project.songLoops, loop) else -1,
            songStep = songStep,
            loop = loop,
            canUndo = canUndo && undoable,
            canRedo = canRedo && undoable,
        ),
        actions = com.pocketstudio.app.session.TimelineActions(
            back = close,
            togglePlay = {
                // Looping: ▶ starts on the loop's first part.
                val l = vm.songLoop.value
                if (!vm.transport.value.playing && l != null) vm.playSongPart(l.first) else vm.toggleSong()
            },
            playPart = vm::playSongPart,
            togglePartTrack = vm::togglePartTrack,
            setPartScene = vm::setPartScene,
            duplicatePart = vm::duplicateSongPart,
            removePart = vm::removeSongPart,
            movePart = vm::moveSongPart,
            setRepeats = vm::setSongRepeats,
            splitPart = vm::splitSongPart,
            insertPart = vm::insertSongPart,
            openEditor = openEditor,
            toggleMute = vm::toggleMute,
            toggleSolo = vm::toggleSolo,
            toggleStemMute = vm::toggleStemMute,
            toggleStemSolo = vm::toggleStemSolo,
            cutStem = vm::cutStemAt,
            moveStemPiece = vm::moveStemPieceAt,
            fadeStemPiece = vm::toggleStemFadeAt,
            removeStemPiece = vm::removeStemPieceAt,
            resetStem = vm::resetStem,
            setLoop = vm::setSongLoop,
            openLane = openLane,
            undo = { undoAndSay(vm, context) },
            redo = vm::redo,
            partIntent = vm::partIntent,
            trackSound = trackSound,
            whatPlays = whatPlays,
            // Lot SESSION-SYNTH P-g10: « Renommer » in the timeline's part sheet, in the app too.
            renameScene = vm::renameScene,
        ),
    )
}


/**
 * The editors' « Partie : C · Drop » line above [content] (given the modifier that fills the rest):
 * what part is edited, and whether it loops or the song plays (see [partHeader]).
 */
@Composable
private fun WithPartHeader(vm: RhythmViewModel, simple: Boolean, shown: Boolean = true, chipSaysPart: Boolean = false, content: @Composable (Modifier) -> Unit) {
    val project by vm.project.collectAsStateWithLifecycle()
    val transport by vm.transport.collectAsStateWithLifecycle()
    val sessionUi by vm.sessionUi.collectAsStateWithLifecycle()
    val loopPart by vm.loopPart.collectAsStateWithLifecycle()
    val armed by vm.loopArmedBySelf.collectAsStateWithLifecycle()
    val header = partHeader(project, transport.playing, transport.playing && sessionUi.songIndex >= 0, loopPart, armed, waiting = sessionUi.pending)
    // T17-124: the note that only explains the part's name; it never makes the line show by itself.
    val said = if (header.note == null) header.copy(note = partNameSaid(project.sceneLabel(project.scene))) else header
    // Lying down, the part's name alone is already in the top bar (its scene chip): the line is
    // shown only when it has something more to say, and the editor keeps its height.
    val lying = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    Column(Modifier.fillMaxSize()) {
        // Audit final (20 M16): the Mode simple's top bar has no part chip; the part is chosen here.
        // [chipSaysPart]: the top bar's part chip is there too, upright as well; the line only for its note.
        if (shown && ((!lying && !chipSaysPart) || header.note != null)) {
            if (simple && !lying) PartHeader(
                said, parts = project.allScenes.indices.map { project.sceneTitle(it) }, current = project.scene, pick = vm::selectScene,
                // DIALOG-35: under « + Nouvelle partie vide » (the part shown is empty), a really empty part, not a copy.
                newPart = { vm.newSongPart(copy = !header.empty) },
            )
            else PartHeader(said)
        }
        // T12-35: the ☆ of the ready-made sounds, in the editors' browsers.
        val fill = Modifier.weight(1f)
        com.pocketstudio.app.sounds.PresetStars { content(fill) }
    }
}

/**
 * The sounds of the instrument track [project] is the view of (see [com.pocketstudio.model.viewOfTrack]):
 * the synth's presets, or Plaits' when the track plays that engine; the favourites; a touch applies one.
 */
internal fun trackSoundBrowser(vm: RhythmViewModel, project: com.pocketstudio.model.Project, favorites: com.pocketstudio.model.Favorites, afterPick: () -> Unit = {}, track: com.pocketstudio.model.InstrumentTrack? = null): SoundBrowserUi =
    if (project.synthEngine == 1) {
        SoundBrowserUi(
            SoundCategories.PLAITS, SoundLibrary.PLAITS, favorites.plaits,
            current = (SoundLibrary.PLAITS + favorites.plaits).firstOrNull { it.sound == project.plaits.copy(level = it.sound.level, gain = it.sound.gain) }?.name,
            pick = { vm.sayOnlyAChange { vm.applyPlaits(SoundLibrary.PLAITS[it].sound.copy(level = project.plaits.level), SoundLibrary.PLAITS[it].name) }; vm.soundChosenOn(vm.selectedTrack.value); afterPick() },
            // Round 1, n° 35: a kept sound comes back with its effects, named, renamed, never kept twice.
            pickFavorite = { vm.sayOnlyAChange { vm.applyPlaitsFavorite(it) }; afterPick() },
            deleteFavorite = vm::deletePlaitsFavorite,
            random = { vm.randomPlaits(); vm.soundChosenOn(vm.selectedTrack.value) },
            save = { vm.savePlaitsFavorite() },
            tag = "plaits_sounds",
            family = track?.let { com.pocketstudio.app.sounds.familyOfTrack(it) },
            describe = { (it.sound as? PlaitsPatch)?.let(SoundLooks::describe) },
            saveNamed = { vm.savePlaitsFavorite(it) }, nextName = com.pocketstudio.model.Favorites.nextName(favorites.plaits.map { it.name }),
            keptAs = vm.keptPlaitsName(), rename = vm::renamePlaitsFavorite, owner = track?.id,
        )
    } else {
        SoundBrowserUi(
            SoundCategories.SYNTH, SoundLibrary.SYNTH, favorites.synth,
            // T17-95: a real instrument, a sample or the 808 plays: the synth's patch under it (its fallback) is not ticked.
            current = if (project.synthEngine == com.pocketstudio.model.InstrumentTrack.ENGINE_SYNTH && project.instrument == null)
                SoundLibrary.synthShown(project.synth, favorites.synth) else null,
            pick = { vm.sayOnlyAChange { vm.applySynthPreset(SoundLibrary.SYNTH[it].sound, name = SoundLibrary.SYNTH[it].name) }; afterPick() },
            pickFavorite = { vm.sayOnlyAChange { vm.applySynthFavorite(it) }; afterPick() },
            deleteFavorite = vm::deleteSynthFavorite,
            random = vm::randomSynth,
            save = { vm.saveSynthFavorite() },
            tag = "synth_sounds",
            describe = { (it.sound as? SynthPatch)?.let(SoundLooks::describe) },
            // Lot C10 (SONS-47): « Piste 2 » (its name says no family) opens on its notes' family, never the basses.
            family = track?.let { com.pocketstudio.app.sounds.familyOfTrack(it) },
            saveNamed = { vm.saveSynthFavorite(it) }, nextName = com.pocketstudio.model.Favorites.nextName(favorites.synth.map { it.name }),
            keptAs = vm.keptSynthName(), rename = vm::renameSynthFavorite, owner = track?.id,
        )
    }

/**
 * « Changer un son » (from « Ton morceau est prêt »): the sounds of track [track] in a sheet,
 * titled with the track's name; one touch on a tile changes the sound and closes the sheet.
 */
/**
 * The multizone instruments for track [track] in the sound chooser (phase 38): downloaded or not
 * (a touch on one not there yet gives it to the track at once, its synth sound playing until the
 * download is done), heard with ▶, and the 808.
 */
@Composable
internal fun realInstrumentsUi(
    vm: RhythmViewModel, libraryVm: com.pocketstudio.app.library.SoundLibraryViewModel, track: Int, close: () -> Unit,
): com.pocketstudio.app.instruments.RealInstrumentsUi {
    val packs by libraryVm.packs.collectAsStateWithLifecycle()
    val playing by libraryVm.playing.collectAsStateWithLifecycle()
    val loading by vm.multiLoading.collectAsStateWithLifecycle()
    val project by vm.project.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { libraryVm.refreshPacks() }
    // C18-rythme-168: the excerpt belongs to this list: it stops with it, and as soon as an instrument is taken.
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { libraryVm.stopPreview() } }
    val t = project.track(track)
    val published = (packs.index as? com.pocketstudio.app.library.IndexState.Ready)?.index?.packs?.associateBy { it.id }.orEmpty()
    return com.pocketstudio.app.instruments.RealInstrumentsUi(
        items = com.pocketstudio.app.instruments.realItems(
            published, packs.installed, packs.downloading, loading,
            currentPack = t.multi.pack.takeIf { t.engine == com.pocketstudio.model.InstrumentTrack.ENGINE_MULTI },
            previewing = (playing as? com.pocketstudio.app.library.SoundRef.Instrument)?.packId,
            list = packs.index,
        ),
        pick = { e ->
            libraryVm.stopPreview()
            vm.useMultiInstrument(e.pack, e.name, e.fallback, track)
            vm.soundChosenOn(track)
            // Lot 81: a frozen track keeps its sound (the note says why): nothing is downloaded for it.
            val taken = vm.project.value.track(track).let { it.engine == com.pocketstudio.model.InstrumentTrack.ENGINE_MULTI && it.multi.pack == e.pack }
            if (taken && packs.installed.none { it.id == e.pack }) libraryVm.downloadPack(e.pack) else close()
        },
        preview = { libraryVm.preview(com.pocketstudio.app.library.SoundRef.Instrument(it.pack)) },
        cancel = { libraryVm.cancelDownload(it.pack) },
        use808 = { libraryVm.stopPreview(); vm.use808(track); vm.soundChosenOn(track); close() },
        is808 = t.engine == com.pocketstudio.model.InstrumentTrack.ENGINE_808,
        // C18T-56, V1-055: a ▶ or a download that fails is said here.
        message = packs.message,
        retry = { libraryVm.refreshPacks() },
    )
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
internal fun SoundChooserSheet(vm: RhythmViewModel, track: Int, close: () -> Unit, real: com.pocketstudio.app.instruments.RealInstrumentsUi? = null) {
    val fullProject by vm.project.collectAsStateWithLifecycle()
    val favorites by vm.favorites.collectAsStateWithLifecycle()
    val project = remember(fullProject, track) { fullProject.viewOfTrack(track) }
    // T17-118: the first track is the song's own synth, not one of [Project.tracks].
    val name = fullProject.instrumentTracks.firstOrNull { it.id == track }?.name?.let { com.pocketstudio.model.DefaultNames.shown(it) } ?: tr("Synthé")
    val state = androidx.compose.material3.rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ScaledBottomSheet(onDismissRequest = close, sheetState = state, containerColor = Neon.Surface, modifier = Modifier.testTag("sound_chooser")) {
        Column(
            Modifier.fillMaxWidth().weight(1f, fill = false).verticalScroll(androidx.compose.foundation.rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(tr("Son de : %s", name), style = MaterialTheme.typography.titleLarge, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, modifier = Modifier.testTag("sound_chooser_title"))
                }
                TextButton(onClick = close, modifier = Modifier.testTag("sound_chooser_close")) { Text(tr("Fermer")) }
            }
            // DIALOG-01: the description under « Fermer », across the sheet, never wrapped against the button.
            Text(tr("Touche un son : il remplace celui de cette piste dans tout le morceau."), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
            com.pocketstudio.app.sounds.PresetStars {
                com.pocketstudio.app.sounds.SoundBrowser(trackSoundBrowser(vm, project, favorites, afterPick = close, track = fullProject.instrumentTracks.firstOrNull { it.id == track }))
            }
            real?.let { com.pocketstudio.app.instruments.RealInstruments(it) }
            com.pocketstudio.app.library.MySoundsOnKeys(vm, track, close)
        }
        FavoriteRemoved(vm)
    }
}

/** The acid's sounds (the 303's presets, the favourites); a touch applies one (see the Acide editor). */
private fun acidSoundBrowser(vm: RhythmViewModel, project: Project, favorites: com.pocketstudio.model.Favorites, afterPick: () -> Unit = {}): SoundBrowserUi = SoundBrowserUi(
    SoundCategories.ACID, SoundLibrary.ACID, favorites.acid,
    current = (SoundLibrary.ACID + favorites.acid).firstOrNull {
        it.sound.copy(tuning = project.acid.sound.tuning, level = project.acid.sound.level) == project.acid.sound
    }?.name,
    // Tuning stays; the volume is the sound's calibrated one unless the user set their own.
    pick = { vm.applyAcidSound(SoundLibrary.withAcidPreset(SoundLibrary.ACID[it].sound, project.acid.sound)); afterPick() },
    pickFavorite = { vm.sayOnlyAChange { vm.applyAcidFavorite(it) }; afterPick() },
    deleteFavorite = vm::deleteAcidFavorite,
    random = vm::randomAcid,
    save = { vm.saveAcidFavorite() },
    tag = "acid_sounds",
    describe = { (it.sound as? AcidSound)?.let(SoundLooks::describe) },
    saveNamed = { vm.saveAcidFavorite(it) }, nextName = com.pocketstudio.model.Favorites.nextName(favorites.acid.map { it.name }),
    keptAs = vm.keptAcidName(), rename = vm::renameAcidFavorite,
)

/** Phase 36: « Changer le son » of the acid from its name (Structure, Mon morceau): its sounds in a sheet. */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
internal fun AcidSoundSheet(vm: RhythmViewModel, close: () -> Unit) {
    val project by vm.project.collectAsStateWithLifecycle()
    val favorites by vm.favorites.collectAsStateWithLifecycle()
    val state = androidx.compose.material3.rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ScaledBottomSheet(onDismissRequest = close, sheetState = state, containerColor = Neon.Surface, modifier = Modifier.testTag("acid_sound_sheet")) {
        Column(
            Modifier.fillMaxWidth().weight(1f, fill = false).verticalScroll(androidx.compose.foundation.rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(tr("Son de : %s", tr("Acid 303")), style = MaterialTheme.typography.titleLarge, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                }
                TextButton(onClick = close, modifier = Modifier.testTag("acid_sound_close")) { Text(tr("Fermer")) }
            }
            // DIALOG-01: the description under « Fermer », across the sheet, never wrapped against the button.
            Text(tr("Touche un son : il remplace celui de cette piste dans tout le morceau."), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
            com.pocketstudio.app.sounds.PresetStars { com.pocketstudio.app.sounds.SoundBrowser(acidSoundBrowser(vm, project, favorites, afterPick = close)) }
        }
        FavoriteRemoved(vm)
    }
}

/**
 * T17-43: a kept sound deleted inside a sheet: its « Annuler » at the sheet's foot at once, whatever the scroll (the
 * notice that offers it lies in the page, behind the sheet).
 */
@Composable
private fun FavoriteRemoved(vm: RhythmViewModel) {
    val notice by vm.notice.collectAsStateWithLifecycle()
    val text = notice?.takeIf(vm::favoritesBackWith) ?: return
    Row(Modifier.fillMaxWidth().background(Neon.SurfaceHigh).padding(start = 16.dp, end = 8.dp).testTag("sheet_favorite_removed"), verticalAlignment = Alignment.CenterVertically) {
        Text(text, style = MaterialTheme.typography.bodyMedium, color = Neon.TextPrimary, modifier = Modifier.weight(1f).padding(vertical = 8.dp))
        TextButton(onClick = vm::undoFavoriteDelete, modifier = Modifier.testTag("sheet_favorite_undo")) { Text(tr("Annuler"), color = Neon.TextPrimary) }
    }
}

/**
 * « Basse en fantôme » under track [shown]: the Acid 303's line, or (no 303 line) the notes of the project's bass
 * track (audit ultra round 1, n° 35, seat D c: a Synthé over a « Basse » track showed no ghost at all).
 */
internal fun ghostNotes(p: Project, shown: Int): List<com.pocketstudio.model.Note> {
    val steps = p.track(shown).notes.steps
    NoteClip.ghostsOf(p.acid, steps).takeIf { it.isNotEmpty() }?.let { return it }
    val bass = p.instrumentTracks.firstOrNull { it.id != shown && com.pocketstudio.app.sounds.familyOfTrack(it.name) == "Basses" && it.notes.notes.isNotEmpty() } ?: return emptyList()
    val length = bass.notes.steps * com.pocketstudio.model.NoteClip.TICKS_PER_STEP
    if (length <= 0) return emptyList()
    // Its loop repeated over the shown track's.
    return (0 until (steps * com.pocketstudio.model.NoteClip.TICKS_PER_STEP + length - 1) / length).flatMap { k ->
        bass.notes.notes.map { it.copy(start = it.start + k * length) }
    }.filter { it.start < steps * com.pocketstudio.model.NoteClip.TICKS_PER_STEP }
}

/** C18T-56, V1-116: Simple or Pro just chosen ([chosen]): the course shown goes to the level that goes with it. */
@Composable
private fun TutoFollowsMode(tuto: com.pocketstudio.app.tuto.TutoController, chosen: androidx.compose.runtime.MutableState<Boolean?>) {
    val simple = chosen.value ?: return
    LaunchedEffect(tuto, simple) {
        tuto.setLevel(if (simple) com.pocketstudio.model.tuto.TutoLevel.Facile else com.pocketstudio.model.tuto.TutoLevel.Pro)
        chosen.value = null
    }
}

/** What a tutorial's step shows or moves on the drum grid (out of [AppRoot], whose compiled method is at its size limit). */
@Composable
private fun TutoGridHints(tuto: com.pocketstudio.app.tuto.TutoController, tutoUi: com.pocketstudio.app.tuto.TutoUi?, rhythmVm: RhythmViewModel) {
    // Testers (lot « tuto 5 »): « Copier sur les mesures suivantes » next: offered over the grid too, where the eyes are.
    val tutoCopy = (tutoUi?.need as? com.pocketstudio.model.tuto.TutoNeed.Copy)?.role
    LaunchedEffect(tutoCopy) {
        com.pocketstudio.app.tuto.TutoHints.copy = if (tutoCopy != null) tuto::fulfilNeed else null
        com.pocketstudio.app.tuto.TutoHints.copyOnGrid = tutoCopy == "hat"
    }
    // The hits to take away left on another pad only (« Caisse » done, « Charley » next): that pad shown, said.
    val tutoErase = com.pocketstudio.app.tuto.TutoHints.erase
    val tutoPad by remember(rhythmVm) { rhythmVm.transport.map { it.selectedPad }.distinctUntilChanged() }.collectAsStateWithLifecycle(rhythmVm.transport.value.selectedPad)
    // Tour 6, seat D a (chapter 12, screen 177): « → <pad> » says the pad the grid turned to; another pad put on the grid
    // within that moment (the next step's cymbal) is the one named.
    LaunchedEffect(tutoPad) {
        val said = com.pocketstudio.app.tuto.TutoHints.banner ?: return@LaunchedEffect
        if (!said.startsWith("→ ")) return@LaunchedEffect
        val shown = "→ " + com.pocketstudio.app.rhythm.padName(rhythmVm.project.value, tutoPad)
        if (said != shown) com.pocketstudio.app.tuto.TutoHints.banner = shown
    }
    LaunchedEffect(tutoErase, tutoPad) {
        val left = tutoErase?.filterValues { it.isNotEmpty() }?.keys ?: return@LaunchedEffect
        if (left.isEmpty() || tutoPad in left) return@LaunchedEffect
        kotlinx.coroutines.delay(com.pocketstudio.app.tuto.TUTO_TURN_MS)
        val next = left.min()
        rhythmVm.selectPad(next)
        com.pocketstudio.app.tuto.TutoHints.banner = "→ " + com.pocketstudio.app.rhythm.padName(rhythmVm.project.value, next)
    }
    LaunchedEffect(tutoUi?.demoCells, tutoUi?.fade) {
        com.pocketstudio.app.tuto.TutoHints.fading = tutoUi?.demoCells?.let { (lane, cells) -> Triple(lane, cells, tutoUi?.fade ?: 0f) }
    }
    // A drum step shows its pad on the grid (its dotted cells in sight), without leaving the screen shown.
    // F01 (GRILLE-PAD): the pad the card names (a roll's own role, the dotted cells' pad), not always the step's first.
    LaunchedEffect(tutoUi?.current?.id) { tutoGridPad(tuto.place(), tutoUi?.pad)?.let(rhythmVm::selectPad) }
}

/** The line of a one-bar loop grown to four by the take under way; [top]: the top bar's end, in pixels. */
@Composable
private fun TakeLoopLine(rhythmVm: RhythmViewModel, landscape: Boolean, top: () -> Int) {
    // Lot C01 (SONS-48): the four bars' line floats over the page's top, under the top bar: in the top bar it made the
    // page shorter at the take's start, and the keys moved under the finger.
    val loopGrown by rhythmVm.takeLoopGrown.collectAsStateWithLifecycle()
    val loopSong by rhythmVm.takeLoopSong.collectAsStateWithLifecycle()
    // Lot C10 (SONS-51): the line speaks of the take under way; once it is finished, the line goes.
    val loopTaking by rhythmVm.recording.collectAsStateWithLifecycle()
    if (loopGrown && loopTaking) {
        // Said where the eyes are during the count-in, without a window in front of the keys.
        // At least the tracks row it lies over, so no edge of it shows under the line.
        Row(
            Modifier.offset { androidx.compose.ui.unit.IntOffset(0, top()) }.fillMaxWidth().heightIn(min = 56.dp).background(Neon.Surface).windowInsetsPadding(SIDE_INSETS).padding(start = 12.dp, end = 4.dp).testTag("take_loop_grown"),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f).padding(vertical = 4.dp)) {
                Text(
                    // Lot C10 (SONS-51): the same plain words in Simple and Pro, without « ↶ » (↶ Annuler still gives the one bar back).
                    tr("Tu as 4 mesures pour jouer ta mélodie, puis elle recommence."),
                    style = MaterialTheme.typography.bodySmall, maxLines = if (landscape) 2 else 4, overflow = TextOverflow.Ellipsis,
                )
                // T12-68: the melody is longer now, and the song's parts that play it with it: said, never silently (SONS-51: no « boucle »).
                Text(
                    tr("Ta mélodie dure maintenant 4 mesures.") + if (loopSong) " " + tr("Les parties du morceau qui la jouent s'allongent aussi.") else "",
                    style = MaterialTheme.typography.bodySmall, color = Neon.Amber, maxLines = if (landscape) 2 else 4, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("take_loop_longer"),
                )
            }
            TextButton(onClick = rhythmVm::dismissTakeLoop) { Text(tr("Compris")) }
        }
    }
}

/** T17-74: the audio tracks that hold a take or a file, by name, over a song without a part yet; a touch opens one. */
@Composable
private fun LaidAudioTracks(p: Project, open: (Int) -> Unit) {
    val laid = p.audioTracks.filter { it.clip != null }
    if (laid.isEmpty()) return
    Row(
        Modifier.fillMaxWidth().horizontalScroll(androidx.compose.foundation.rememberScrollState()).padding(horizontal = 12.dp).testTag("laid_audio_tracks"),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(tr("Pistes audio"), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
        laid.forEach { t ->
            TextButton(onClick = { open(t.id) }, modifier = Modifier.heightIn(min = 48.dp).testTag("laid_audio_${t.id}")) {
                Text(com.pocketstudio.model.DefaultNames.shown(t.name), color = com.pocketstudio.app.audiotracks.audioTrackColor(t), maxLines = 1)
            }
        }
    }
}

/**
 * T17-75: the sounds kept from the synth, Plaits and the acid (their own favourites, not the library's files), at the top
 * of « Ma bibliothèque ». A touch puts one on the track written beside it ([track], the one shown), then [done].
 */
@Composable
internal fun KeptSynthSounds(vm: RhythmViewModel, track: String, done: () -> Unit) {
    val kept by vm.favorites.collectAsStateWithLifecycle()
    if (kept.synth.isEmpty() && kept.plaits.isEmpty() && kept.acid.isEmpty()) return
    val context = LocalContext.current
    val acid = com.pocketstudio.model.DefaultNames.shown(com.pocketstudio.model.DefaultNames.ACID)
    // Under the clock and the notch, as the library's own header; a third of the screen at most, the library below.
    Column(
        Modifier.fillMaxWidth().background(Neon.Surface)
            .windowInsetsPadding(androidx.compose.foundation.layout.WindowInsets.safeDrawing.only(androidx.compose.foundation.layout.WindowInsetsSides.Top + androidx.compose.foundation.layout.WindowInsetsSides.Horizontal))
            .heightIn(max = (androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp / 3).dp)
            .verticalScroll(androidx.compose.foundation.rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp).testTag("library_kept_synth"),
    ) {
        Text(tr("Sons de synthé gardés"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(tr("Touche un son : il va sur la piste écrite à côté."), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
        val row = @Composable { name: String, to: String, tag: String, put: () -> Unit ->
            Row(
                Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(role = androidx.compose.ui.semantics.Role.Button) { put(); done() }.testTag(tag),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                Text("→ $to", style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.widthIn(max = 140.dp))
            }
        }
        kept.synth.forEachIndexed { i, s -> row(s.name, track, "library_kept_synth_$i") { vm.sayOnlyAChange { vm.applySynthFavorite(i) } } }
        kept.plaits.forEachIndexed { i, s ->
            row(s.name, track, "library_kept_plaits_$i") {
                val engine = com.pocketstudio.model.InstrumentTrack.ENGINE_PLAITS
                fun shown() = vm.project.value.track(vm.selectedTrack.value)
                val playsIt = shown().engine == engine && shown().instrument == null
                // The track may play another engine or an instrument: the sound first, then the engine that plays it,
                // unless the sound was refused (its effects past the limit): the track then keeps its own.
                vm.sayOnlyAChange { vm.applyPlaitsFavorite(i, confirmed = !playsIt) }
                if (!playsIt && shown().plaits.sanitized() == s.sound.sanitized()) vm.selectSynthEngine(engine)
            }
        }
        kept.acid.forEachIndexed { i, s ->
            row(s.name, acid, "library_kept_acid_$i") { vm.sayOnlyAChange { vm.applyAcidFavorite(i) } }
        }
    }
}

/** The project's Acid 303 plays somewhere (a step on in one of its parts): its row is shown. */
internal fun acidPlays(p: Project): Boolean = p.allScenes.any { s -> s.acid.steps.take(s.acid.length.coerceAtLeast(0)).any { it.gate } }

/**
 * « Mes pistes » of the Mode simple: the drums, the acid when it plays (always at the [mix]), every instrument and
 * audio track, in everyday words, each with its mixer channel.
 */
internal fun simpleTracks(p: Project, hideFirst: Boolean = false, mix: Boolean = false): List<SimpleTrack> {
    val channels = p.mixer.channels
    fun track(key: String, ch: Int, name: String, color: Color, pads: List<SimplePad> = emptyList()): SimpleTrack {
        val c = channels.getOrNull(ch) ?: com.pocketstudio.model.Channel()
        // Every track can go but the Batterie (docs/DECISIONS.md, 2026-11-04).
        return SimpleTrack(key, ch, name, color, c.volume, c.mute, c.solo, pads, deletable = key != com.pocketstudio.model.SongPart.DRUMS)
    }
    val acidPlays = acidPlays(p)
    // The drums' own sounds (the pads with hits), each heard alone from the Batterie's line.
    val pads = p.guideTracks().filter { it.key.startsWith("pad:") }.mapNotNull { t ->
        // Tour 6, seat Fa-1 (« Rim » at the Mix, « Bord de caisse » on the pad): each pad named as the pad shows it.
        t.key.removePrefix("pad:").toIntOrNull()?.let { SimplePad(it, com.pocketstudio.model.DefaultNames.shownPad(it, p.drums.lanes.getOrNull(it)?.sample?.name, p.padVoices[it]?.kind)) }
    }
    // n° 23: a project born from a Remix shows no empty « Batterie » or « Synthé » it never used.
    val remix = p.remix.setId != null
    val drumsEmpty = remix && p.allScenes.none { sc -> sc.drums.lanes.any { it.hits.isNotEmpty() } } && p.drums.lanes.none { it.hits.isNotEmpty() }
    // Owner (2026-11-04): the first track deleted from here stays hidden while it is blank.
    val firstHidden = hideFirst || p.firstTrackDeleted || (remix && com.pocketstudio.model.tuto.TutoChecks.blankFirst(p))
    return listOfNotNull(
        if (drumsEmpty) null else track(com.pocketstudio.model.SongPart.DRUMS, 0, tr("Batterie"), com.pocketstudio.app.live.DRUMS_COLOR, pads),
        // CMA-38: the Mix shows every track, the 303 too before it plays a step.
        if (acidPlays || mix) track(com.pocketstudio.model.SongPart.ACID, 1, tr("Acid 303"), com.pocketstudio.app.acid.AcidLook.Track) else null,
    ) + p.instrumentTracks.filter { !(firstHidden && it.id == 0) }.map { t ->
        track(com.pocketstudio.model.SongPart.inst(t.id), com.pocketstudio.model.InstrumentTrack.mixerChannel(t.id), com.pocketstudio.model.DefaultNames.shown(t.name), com.pocketstudio.ui.trackColor(t.color))
    } + p.audioTracks.map { t ->
        track(com.pocketstudio.model.SongPart.audio(t.id), com.pocketstudio.model.AudioTrack.mixerChannel(t.id), com.pocketstudio.model.DefaultNames.shown(t.name), com.pocketstudio.app.audiotracks.audioTrackColor(t))
    }
}

/**
 * The Mode simple's « Mix » tab on the project's own mixer (the console's state: one source of
 * truth, every change undoable): the meters polled while it shows, the tip worked out a moment
 * after the faders stop.
 */
@Composable
private fun SimpleMixTab(vm: RhythmViewModel) {
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    val project by vm.project.collectAsStateWithLifecycle()
    val transport by vm.transport.collectAsStateWithLifecycle()
    val loopPart by vm.loopPart.collectAsStateWithLifecycle()
    val alone by vm.alone.collectAsStateWithLifecycle()
    // Read only by the meters when they draw (and the « Sortie »'s words when they change).
    val meters = vm.meters.collectAsStateWithLifecycle()
    val loudness = vm.loudness.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { vm.pollMeters() } }
    // The words as « Sortie » shows them (held, 4 a second at most): the tip follows this very value, never the raw reading.
    val outWords = com.pocketstudio.app.mixer.rememberOutputWords({ meters.value }, { loudness.value })
    // « Ça sature » followed here, not in this tab's composition (tour 5 « mixwake »): it comes and goes with the music.
    val tip by androidx.compose.runtime.produceState<com.pocketstudio.model.guide.MixTip?>(null, project.mixer, project.guide.measures) {
        androidx.compose.runtime.snapshotFlow { outWords.value == com.pocketstudio.app.mixer.OutputWords.CLIP }
            .collectLatest { clipping ->
                kotlinx.coroutines.delay(150)
                value = com.pocketstudio.model.guide.MixTips.of(vm.project.value, clipping).firstOrNull()
            }
    }
    val looping = transport.playing && loopPart && alone == null
    // Tour 5 « mixwake »: built again only when what it shows changes. « Ça sature » coming and going with the music
    // (read above for the tip) composed this tab again, and a new SimpleMixUi composed every strip again with it.
    val ui = remember(project, looping, alone, tip) {
        val tracks = simpleTracks(project, mix = true)
        com.pocketstudio.app.mixer.SimpleMixUi(
            projectName = com.pocketstudio.model.DefaultNames.shown(project.name),
            tracks = tracks,
            padVolumes = tracks.flatMap { it.pads }.associate { it.lane to (project.mixer.channels.getOrNull(com.pocketstudio.model.Mixer.padChannel(it.lane))?.volume ?: com.pocketstudio.model.Mixer.DEFAULT_VOLUME) },
            padMutes = tracks.flatMap { it.pads }.map { it.lane }.filter { project.mixer.channels.getOrNull(com.pocketstudio.model.Mixer.padChannel(it))?.mute == true }.toSet(),
            masterDb = project.mixer.masterDb,
            looping = looping,
            listening = alone,
            tip = tip,
        )
    }
    val from = com.pocketstudio.app.mixer.SimpleMixActions.FROM
    val actions = remember(vm) {
        com.pocketstudio.app.mixer.SimpleMixActions(
            setVolume = vm::setChannelVolume, resetVolume = vm::resetChannelVolume, toggleMute = vm::toggleMute, setMasterDb = vm::setMasterDb,
            listenAlone = { key -> vm.toggleAlone(com.pocketstudio.app.rhythm.AloneTarget.ofSongKey(key), from = from) },
            listenPadAlone = { lane -> vm.toggleAlone(com.pocketstudio.app.rhythm.AloneTarget.ofKey(com.pocketstudio.model.guide.GuideTrack.pad(lane)), from = from) },
            holdAlone = vm::holdAlone,
            loop = {
                if (vm.transport.value.playing && vm.loopPart.value && vm.alone.value == null) vm.togglePlay()
                else {
                    vm.stopAlone()
                    vm.setLoopPart(true)
                    if (!vm.transport.value.playing) vm.togglePlay()
                }
            },
            resetAll = vm::resetMixLevels, applyTip = vm::applyMixTip, meterPads = vm::meterPads,
        )
    }
    com.pocketstudio.app.mixer.SimpleMixScreen(ui, { meters.value }, { loudness.value }, actions, words = { outWords.value })
}

/** How long « Voir le réglage » keeps a control lit. */
private const val GUIDE_LIT_MS = 8000L
/** At most this long a plain background stands in for the project while another one opens. */
private const val SWITCH_COVER_MS = 5000L

/**
 * Below this screen height (dp as the interface draws them) the thumb's bar gives its room to the screen (the top bar
 * then has ▶ le morceau too). Tour 5, chantier 4 (G6): it was 720 dp read at the text's size (the height divided by
 * the font size, on top of Taille's own shrink), so a bigger text took the bar away on a common phone (914 / 1.3 = 703),
 * on a small one and on the Tab A11 upright (934 / 1.3 = 718), the very people who need it most. The text's size no
 * longer counts: only a screen too short for any page keeps the bar off (a 640 dp phone at 130 % is 492 dp).
 * The one exception is the page it was made for, [KEYS_PAGE_THUMB_BAR_DP].
 */
private const val THUMB_BAR_MIN_HEIGHT_DP = 480
/** The thumb's bar's height ([ThumbBar]: its buttons of 48 dp; tour 5, chantier 4: « ▶ le morceau » is one of them, no longer 52 dp). */
internal const val THUMB_BAR_HEIGHT_DP = 48
/** The Guide's panel while it reads the song: its bar and the line « Le Guide lit ton morceau… », nothing more. */
internal const val GUIDE_PANEL_READING_DP = 96
private const val GUIDE_PANEL_MIN_DP = 200
/** From this screen height the Guide's panel and the thumb's bar always fitted together, at the panel's full height. */
private const val THUMB_BAR_BESIDE_GUIDE_DP = 820

/**
 * Below this height (dp as the interface draws them) the keys' page (Clavier, Synthé) alone gives the thumb's bar's
 * room to its keys, and the top bar then has ▶ le morceau too. Measured at Taille 130 % (ThumbBarBigTextTest), keys in
 * view with the bar: 115 dp on a 411 x 914 phone (703 dp), 97 on a 400 x 890 (684), 0 on a 360 x 780 (600; 16 without it).
 */
internal const val KEYS_PAGE_THUMB_BAR_DP = 700

/** Below this height (dp as drawn) and from [GUIDE_PILL_FROM_WIDTH_DP] wide, the folded Guide is a pill in the thumb's bar. */
internal const val GUIDE_PILL_BELOW_DP = 760
/** Narrower, the thumb's bar has no room for the Guide's pill (a 411 dp phone at 130 % is 316 dp wide). */
internal const val GUIDE_PILL_FROM_WIDTH_DP = 400
/** GUIDE-4: the thumb's bar's width, in letters' dp (its width over the font's scale), that holds the Guide's pill too. */
private const val PILL_ROOM_DP = 240f

/** Which named ▶ shows ■ (tour 5, chantier 4): [part] « ▶ cette partie », [song] « ▶ le morceau ». */
internal data class NamedPlays(val part: Boolean, val song: Boolean)

/** Playing, the part looped ([loopPart]) or the song; without a song, the part is all there is to play: both show ■; so do both during a take ([takeOn]), which either stops. */
internal fun namedPlays(playing: Boolean, loopPart: Boolean, hasSong: Boolean, takeOn: Boolean = false) =
    NamedPlays(part = playing && (loopPart || !hasSong || takeOn), song = playing && (!loopPart || !hasSong || takeOn))

/** The thumb's bar is shown: the screen (dp as the interface draws them, whatever the text's size) tall enough for a page above it. */
internal fun thumbBarFits(screenHeightDp: Int): Boolean = screenHeightDp >= THUMB_BAR_MIN_HEIGHT_DP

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
/** « Je le fais »'s ring stays this long, then goes by itself. */
private const val TUTO_SPOT_MS = 2600L
/** The user's own music heard this long ticks a listening step about it (« Écoute toute ta batterie »). */
// Testers (lot « tuto 5 »): « ta batterie, puis l'exemple » not ticked when the example was touched within 2.5 s (a rule nobody saw).
private const val TUTO_MINE_HEARD_MS = 600L
/** The synth's « Réglages du son » card ([com.pocketstudio.app.synth.SoundCard]). */
internal const val SYNTH_SETTINGS_SPOT = "synth_settings"

/** Tour 9 (D13): the « Volume visé » chips of the master card (mixer/MasterLoudness.kt), a loudness step's own place. */
internal const val LOUDNESS_TARGET_SPOT = "mixer_target"

/**
 * Tour 9 (D13; seat t9-14, Dutch at 200 % on a foldable): the master card, taller than the room above the tuto's panel, came
 * top first, and the « Volume visé » chips at its foot stayed half under the panel. A loudness step brings the chips first
 * (the card itself when it is folded and they are not there).
 */
internal fun tutoPlaceFor(ids: List<String>?, check: String?): List<String>? =
    if (ids != null && check?.startsWith("loudness:") == true && "mixer_master" in ids) listOf(LOUDNESS_TARGET_SPOT) + ids else ids

/**
 * [content] with the engine's position ([RhythmViewModel.live], new about 30 times a second) read
 * in a scope of its own: the tab around it (its other states, its actions) is not recomposed at
 * each step (audit 16).
 */
@Composable
private fun WithLive(state: androidx.compose.runtime.State<com.pocketstudio.app.rhythm.LiveUi>, content: @Composable (com.pocketstudio.app.rhythm.LiveUi) -> Unit) {
    content(state.value)
}

/** The Mode simple's title of Audio page [page] (shown alone there): Ma voix, Remix, Accordeur, Générer. */
internal fun simpleAudioTitle(page: Int): String = when (page) {
    0 -> tr("Ma voix")
    2 -> tr("Accordeur")
    3 -> tr("Générer")
    else -> tr("Remix")
}

/** Lying down, the Guide's panel takes this share of the width, on the side (audit final). */
private const val GUIDE_SIDE_SHARE = 0.38f

/** The controller's overlays above the app: the knob overlay, the small legend and the flash. */
@Composable
private fun ControllerOverlays(
    midiVm: MidiViewModel,
    knobsVm: com.pocketstudio.app.midi.KnobsViewModel,
    rhythmVm: RhythmViewModel,
    controllerScreen: com.pocketstudio.app.midi.KnobScreen,
    onMidiPage: Boolean,
) {
    // Only what is shown here: the controller and its name (not each message received).
    fun shownOf(m: com.pocketstudio.app.midi.MidiUi) = m.controller to (m.controller?.name ?: m.sources.firstOrNull { it.id == m.connected }?.name)
    val shown by remember(midiVm) { midiVm.state.map(::shownOf).distinctUntilChanged() }.collectAsStateWithLifecycle(shownOf(midiVm.state.value))
    val (controller, name) = shown
    com.pocketstudio.app.midi.KnobOverlay(knobsVm, name)
    val knobSettings by knobsVm.settings.collectAsStateWithLifecycle()
    val flash by knobsVm.flash.collectAsStateWithLifecycle()
    var legendOpen by rememberSaveable { mutableStateOf(false) }
    // The small legend: while a controller is connected, outside its own settings page.
    if (controller != null && knobSettings.legend && !onMidiPage) {
        val project by rhythmVm.project.collectAsStateWithLifecycle()
        val rows = remember(controllerScreen, project, knobSettings, controller) { knobsVm.legend(controllerScreen) }
        com.pocketstudio.app.midi.ControllerLegendOverlay(
            controller.profile?.name?.removePrefix("Arturia ") ?: controller.name, controllerScreen, rows, legendOpen,
        ) { legendOpen = !legendOpen }
    }
    flash?.let { com.pocketstudio.app.midi.ControllerFlash(it) }
}

/** Where the tutorial is, for the « Mode retours » log: « chapitre 2/9 « Le rythme » · étape 3/5 (drums-kick) ». */
internal fun tutoWhere(u: com.pocketstudio.app.tuto.TutoUi): String {
    val c = u.chapters.getOrNull(u.chapter) ?: return ""
    return "chapitre ${u.chapter + 1}/${u.chapters.size} « ${c.title} » · étape ${u.step + 1}/${c.steps.size} (${u.current.id})"
}

/** The ways to start a new project that wait for « Simple ou Pro ? » ([com.pocketstudio.app.ui.ModeStepDialog]). */
private const val START_MISSIONS = "missions"
private const val START_MISSIONS_NEW = "missions_new"
private const val START_REMIX_NEW = "remix_new"
private const val START_REMIX_WAY = "remix_way"
private const val START_NEW_STYLE = "new_style"
private const val START_TUTO = "tuto"

/**
 * The studio hidden under a screen shown over it (« Mes projets », « Que veux-tu faire ? », another
 * project opening): a plain background drawn over it. Its content is still drawn underneath:
 * skipped, the layers of its screens (each pad has its own) could come back empty when shown
 * again (owner, 2026-10-29: no pads on Rythme until another tab was visited).
 */
internal fun Modifier.studioCover(covered: Boolean, color: Color): Modifier =
    if (covered) drawWithContent { drawContent(); drawRect(color) } else this

/**
 * REV-1 (end): opening the sound can take the driver a second; the screen never waits for it. [open] returns at
 * once, the stream opens off the main thread and [open]'s follow-up runs back on the caller's scope. A [close]
 * that comes while the stream is still opening wins: the stream is shut again as soon as it is open.
 */
internal class SoundOpener(
    private val start: () -> Boolean,
    private val stop: () -> Unit,
    private val io: kotlinx.coroutines.CoroutineDispatcher = kotlinx.coroutines.Dispatchers.IO,
) {
    @Volatile private var wanted = false

    fun open(scope: kotlinx.coroutines.CoroutineScope, then: (Boolean) -> Unit): kotlinx.coroutines.Job {
        wanted = true
        return scope.launch {
            val ok = kotlinx.coroutines.withContext(io) {
                // A close came first (its stop already ran): shut the stream this start has just opened.
                start().also { if (it && !wanted) stop() }
            }
            if (wanted) then(ok)
        }
    }

    fun close() {
        wanted = false
        stop()
    }
}

/**
 * The Mixeur's visit number (saved across rotations): it changes once for each visit, so a key on it starts the
 * Mixeur again at the top each time it is shown again.
 */
@Composable
internal fun rememberMixerVisit(tab: AppTab): Int {
    var mixerVisit by rememberSaveable { mutableIntStateOf(0) }
    // The tab last seen: written in an effect only, never read while composing (no pass of its own).
    var seenTab by rememberSaveable { mutableStateOf(tab) }
    // Leaving the Mixeur turns its number, so the next visit arrives with it already new (one pass, no write
    // while composing, a rotation on the Mixeur counts nothing).
    LaunchedEffect(tab) {
        if (seenTab == AppTab.Mixeur && tab != AppTab.Mixeur) mixerVisit++
        seenTab = tab
    }
    return mixerVisit
}

/**
 * Lot C10 (LP-29): the sounds for live pad [pad], chosen without leaving Pad Live: the families, then the shared
 * browser opened on the first folder's sounds (a touch plays one, « Poser » puts it on the pad); « Bibliothèque de
 * sons » opens the whole library ([more]).
 */
@Composable
private fun LivePadSoundPick(
    pad: Int,
    rhythmVm: RhythmViewModel,
    libraryVm: com.pocketstudio.app.library.SoundLibraryViewModel,
    close: () -> Unit,
    voice: () -> Unit,
    more: () -> Unit,
) {
    val packsUi by libraryVm.packs.collectAsStateWithLifecycle()
    val previewing by libraryVm.playing.collectAsStateWithLifecycle()
    val mySounds by libraryVm.mySounds.collectAsStateWithLifecycle()
    val recents by libraryVm.recents.collectAsStateWithLifecycle()
    val favorites by libraryVm.favorites.collectAsStateWithLifecycle()
    val project by rhythmVm.project.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        libraryVm.dismissMessage()
        libraryVm.refreshPacks()
        libraryVm.refreshMine()
    }
    var kind by rememberSaveable { mutableStateOf("stab") }
    // X2: with pieces on the shelf, the chooser opens on « Mes bouts » (sounds to hear at once); a family chip leaves it.
    var piecesFirst by rememberSaveable { mutableStateOf(true) }
    val styleId = com.pocketstudio.app.library.styleOfProject(project.name)
    val shelves = remember(kind, packsUi.installed, styleId) {
        com.pocketstudio.app.library.shelvesOf(com.pocketstudio.app.library.libraryChoices(kind, packsUi.installed, styleId), packsUi.installed, styleId, party = true, kind = kind)
    }
    // V1-038, V1-039, V1-212: every sound of mine, those of the family first, as the library does.
    val mine = mySounds.sortedBy { it.kind != kind }
    val now = project.live.at(pad)?.name
    // Remix audit 1215, X2: the workshop's pieces first, straight onto this live pad.
    val board = rhythmVm.stemBoard
    val pieces = com.pocketstudio.app.remix.rememberPiecesFolder(board, "padlive_pick") { sel, piece ->
        board.pieceSound(sel, ready = { pcm, bpm ->
            if (rhythmVm.placeOnLivePad(pad, pcm, piece.name.ifBlank { tr("Bout") }, bpm, false)) {
                notePieceOnPad(rhythmVm, sel, pad)
                close()
            } else libraryVm.notice(tr("Un son est encore en train d'être posé ou enregistré : réessaie dans un instant."))
        }, failed = libraryVm::notice)
    }
    val current = remember(kind, packsUi.installed, styleId, mine, now) {
        now?.let { n ->
            (com.pocketstudio.app.library.libraryChoices(kind, packsUi.installed, styleId).flatMap { it.options } +
                mine.map { com.pocketstudio.app.library.SoundOption(com.pocketstudio.app.library.SoundRef.Mine(it.id), it.name) })
                .firstOrNull { o -> libraryName(o) == n || o.name.substringBefore(" · ") == n || o.name == n }?.ref
        }
    }
    ScaledDialog(onDismissRequest = close, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
        androidx.compose.material3.Surface(
            color = Neon.Background, shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().padding(12.dp).testTag("padlive_pick"),
        ) {
            Column(
                Modifier.padding(12.dp).heightIn(max = (LocalConfiguration.current.screenHeightDp * 0.8f).dp).verticalScroll(androidx.compose.foundation.rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(padSoundTitle(now == null), style = MaterialTheme.typography.titleMedium)
                        Text(com.pocketstudio.app.padlive.libraryTarget(pad), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
                    }
                    TextButton(onClick = close, modifier = Modifier.testTag("padlive_pick_close")) { Text(tr("Fermer")) }
                }
                Row(Modifier.horizontalScroll(androidx.compose.foundation.rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    // The pad's own family first (it is the one open), the others after it.
                    com.pocketstudio.app.library.libraryKinds(mySounds).sortedBy { it != "stab" }.forEach { k ->
                        val look = com.pocketstudio.app.sounds.SoundLooks.of(k)
                        com.pocketstudio.ui.FamilyChip(
                            tr(com.pocketstudio.model.SoundPacks.KIND_LABELS.getValue(k)), look.icon, look.color, selected = kind == k,
                            onClick = { kind = k; piecesFirst = false }, modifier = Modifier.testTag("padlive_pick_kind_$k"),
                        )
                    }
                }
                com.pocketstudio.app.library.ShelfBrowser(
                    com.pocketstudio.app.library.ShelfBrowserUi(
                        shelves, kind, recents = recents, favorites = favorites, playing = previewing, tag = "padlive_pick",
                        chosen = current, chosenNote = tr("✓ Sur le pad maintenant"),
                        // Sounds to hear at once, not a list of folders' names.
                        start = if (piecesFirst && pieces != null) com.pocketstudio.app.library.PIECES else com.pocketstudio.app.library.liveStartFolder(shelves),
                        stateKey = "padlive_pick_$kind", live = true,
                        use = tr("Poser"),
                        mine = mine.map { com.pocketstudio.app.library.SoundOption(com.pocketstudio.app.library.SoundRef.Mine(it.id), it.name) },
                        pieces = pieces,
                        // Every family is listed: each sound wears its own, as in the library.
                        kindOf = { o -> com.pocketstudio.app.library.soundKind(o.ref, mySounds) },
                    ),
                    com.pocketstudio.app.library.ShelfBrowserActions(
                        preview = { libraryVm.preview(it.ref) },
                        choose = { option ->
                            // A second touch while one loads: placeOnLivePad's own guard says no.
                            run {
                                libraryVm.markUsed(option.ref)
                                libraryVm.use(option.ref) { pcm ->
                                    val own = (option.ref as? com.pocketstudio.app.library.SoundRef.Mine)?.let { r -> mySounds.firstOrNull { it.id == r.id } }
                                    val name = own?.name ?: libraryName(option)
                                    val hit = com.pocketstudio.model.AutoTempo.isHit(
                                        option.ref is com.pocketstudio.app.library.SoundRef.Kit || option.ref is com.pocketstudio.app.library.SoundRef.Party,
                                        own?.kind ?: (option.ref as? com.pocketstudio.app.library.SoundRef.Pack)?.sound?.kind,
                                    )
                                    if (rhythmVm.placeOnLivePad(pad, pcm, name, own?.bpm ?: 0.0, hit)) close()
                                }
                            }
                        },
                        toggleFavorite = { libraryVm.toggleFavorite(it.ref) },
                    ),
                )
                // A sound that could not be read says so here (« Ce son n'a pas pu être lu. »).
                packsUi.message?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = Neon.Amber, modifier = Modifier.testTag("padlive_pick_message")) }
                Text(tr("Touche un son pour l'écouter, « Poser » pour le mettre sur %s.", com.pocketstudio.app.padlive.libraryTarget(pad)),
                    style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
                androidx.compose.material3.OutlinedButton(onClick = voice, modifier = Modifier.fillMaxWidth().testTag("padlive_pick_voice")) { Text(tr("Enregistrer ma voix")) }
                androidx.compose.material3.OutlinedButton(onClick = more, modifier = Modifier.fillMaxWidth().testTag("padlive_pick_more")) { Text(tr("Bibliothèque de sons")) }
            }
        }
    }
}

/** T17-88: a pad with no sound yet has none to change. */
private fun padSoundTitle(emptyPad: Boolean): String = if (emptyPad) tr("Choisir un son") else tr("Changer le son")

/**
 * T17-124: what « Crash » and « Fill » mean, for the part header's note (null for any other name). The names
 * themselves stay: the song's structure and the tutorials compare them.
 */
private fun partNameSaid(label: String): String? = when (label) {
    com.pocketstudio.model.DrumArrangement.CRASH_LABEL -> tr("Un coup de cymbale marque le début de la phrase : le public sait que ça commence.")
    com.pocketstudio.model.PartIntents.FILL_LABEL -> tr("Un petit roulement de batterie à la fin d'une partie, pour annoncer la suivante.")
    else -> null
}

/** The last « Annulé : … » shown: the next one takes its place (several quick ↶ would queue one behind the other). */
private var undoToast: Toast? = null

/** ↶, wherever it is touched (T12-38, CMA-45): one step back, then a short message says what was undone. */
private fun undoAndSay(vm: RhythmViewModel, context: Context, journal: String? = null) {
    if (journal != null) com.pocketstudio.app.report.Journal.action(journal)
    vm.undo()
    val said = vm.undoneSaid ?: return
    undoToast?.cancel()
    undoToast = Toast.makeText(context.applicationContext, said, Toast.LENGTH_SHORT).also { it.show() }
}

/**
 * A microphone take that ends away from its own page (T17-91), whatever ended it (●, ■, the end of the song): a message
 * says it is kept and on which track, once it is really there. A take that gives nothing says so itself
 * ([RhythmViewModel.stopAudioRecording]).
 */
@Composable
private fun SayTakesKept(vm: RhythmViewModel, onItsPage: () -> Boolean) {
    val context = LocalContext.current
    val shown by androidx.compose.runtime.rememberUpdatedState(onItsPage)
    LaunchedEffect(vm) {
        fun track(id: Int) = vm.project.value.audioTracks.firstOrNull { it.id == id }
        while (true) {
            val id = vm.audioRecording.first { it != null }?.track ?: continue
            val before = track(id)?.clip
            vm.audioRecording.first { it?.track != id }
            val away = !shown()
            // « Saving » goes up right after the take's end: a frame later it is up, then down once the take is on its track (or lost).
            androidx.compose.runtime.withFrameNanos { }
            vm.takeSaving.first { !it }
            val kept = track(id)?.takeIf { away && it.clip != null && it.clip != before } ?: continue
            val name = com.pocketstudio.model.DefaultNames.shown(kept.name)
            // The Mode simple has no Sons space: the track's name alone, as « Mon morceau » lists it.
            val said = if (SettingsStore.state.value.simpleMode) tr("Ta prise est gardée sur la piste « %s ».", name)
                else tr("Ta prise est gardée sur la piste « %s » (Sons › Voix).", name)
            Toast.makeText(context.applicationContext, said, Toast.LENGTH_LONG).show()
        }
    }
}

/** A copy of the part shown: [keep] gets the copy and its origin (T17-132), even when it is shown at the next bar only. */
private fun copyPart(vm: RhythmViewModel, keep: (Int, Int) -> Unit, copy: () -> Unit) {
    val before = vm.project.value
    val target = before.firstEmptyScene()
    copy()
    if (target != null && vm.project.value.firstEmptyScene() != target) keep(target, before.scene)
}

/** A reveal of the tuto's step: compared by identity, so the same list asked twice is two asks. */
private class RevealAsk(val ids: List<String>)

/**
 * « Importer un son » on the pad selected: opens the phone's files. The pad waits on screen for its file (C18-rythme-461):
 * Android may close the app meanwhile, and the pad selected is then the first one again.
 */
@Composable
private fun rememberPadSoundPicker(vm: RhythmViewModel): () -> Unit {
    var pad by rememberSaveable { mutableIntStateOf(-1) }
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            if (pad >= 0 && pad != vm.transport.value.selectedPad) vm.selectPad(pad)
            vm.importSample(uri)
        }
    }
    return { pad = vm.transport.value.selectedPad; pick.launch(arrayOf("audio/*")) }
}
