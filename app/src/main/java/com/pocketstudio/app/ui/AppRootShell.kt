package com.pocketstudio.app.ui

import android.content.Context
import android.net.Uri
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.compose.foundation.layout.only
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.SaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.LifecycleOwner
import com.pocketstudio.app.latency.LatencyViewModel
import com.pocketstudio.app.midi.MidiViewModel
import com.pocketstudio.app.projects.ProjectsViewModel
import com.pocketstudio.app.recette.RecetteViewModel
import com.pocketstudio.app.remix.RemixViewModel
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.studio.StudioViewModel
import com.pocketstudio.model.Project
import kotlin.reflect.KProperty
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * What the parts of [AppRoot] share, by name: the app's shell cut out of one function (lot decoupe-approot).
 *
 * A new one is made each time AppRoot() is composed, and every value is put in it right where AppRoot() declared it, so a
 * part only sees what was above it. A part takes the values it needs out of it first (`val tab by shell.tabState`): its lines and
 * its lambdas then hold these values, never the shell. A name added here belongs to the part that declares it.
 */
internal class Shell {
    private val slots = ArrayList<Slot<*>>()

    private fun <T> slot(): Slot<T> = Slot<T>().also { slots.add(it) }

    var context: Context by slot()
    var mainVm: MainViewModel by slot()
    var studioVm: StudioViewModel by slot()
    var latencyVm: LatencyViewModel by slot()
    var recetteVm: RecetteViewModel by slot()
    var midiVm: MidiViewModel by slot()
    var rhythmVm: RhythmViewModel by slot()
    var knobsVm: com.pocketstudio.app.midi.KnobsViewModel by slot()
    var remixVm: RemixViewModel by slot()
    var generateVm: com.pocketstudio.app.generate.GenerateViewModel by slot()
    var libraryVm: com.pocketstudio.app.library.SoundLibraryViewModel by slot()
    var bugVm: com.pocketstudio.app.report.BugReportViewModel by slot()
    var reportBug: (String) -> Unit by slot()
    var tabStates: SaveableStateHolder by slot()
    var navSettingsState: State<com.pocketstudio.app.settings.AppSettings> by slot()
    var simple: Boolean by slot()
    var tabState: MutableState<AppTab> by slot()
    var mixRetapsState: MutableIntState by slot()
    var tabAskedState: MutableState<Boolean> by slot()
    var shownForState: MutableState<String?> by slot()
    var navPrefs: NavPrefs by slot()
    var lastSonsState: MutableState<AppTab> by slot()
    var partsViewState: MutableState<Boolean> by slot()
    var copyTargetState: MutableState<Int> by slot()
    var copySourceState: MutableState<Int> by slot()
    var helpLabelsState: MutableState<Boolean> by slot()
    var spots: com.pocketstudio.app.learn.SpotRegistry by slot()
    var guideOpenState: MutableState<Boolean> by slot()
    var guideOverTutoState: MutableState<Boolean> by slot()
    var firstSongNextState: MutableState<Boolean> by slot()
    var overviewSceneState: MutableState<Int> by slot()
    var overviewChState: MutableState<Int> by slot()
    var mixerFocusState: MutableState<com.pocketstudio.app.mixer.Where?> by slot()
    var acidFocusState: MutableState<Int?> by slot()
    var workChannelState: MutableState<Int> by slot()
    var showProjectsState: MutableState<Boolean> by slot()
    var showMyFilesState: MutableState<Boolean> by slot()
    var projectsNewOnlyState: MutableState<Boolean> by slot()
    var launch: com.pocketstudio.app.onboarding.LaunchGate by slot()
    var renamingProjectState: MutableState<Boolean> by slot()
    var tempoSheetOpenState: MutableState<Boolean> by slot()
    var sharePrefs: com.pocketstudio.app.export.SharePrefs by slot()
    var carryShareFormat: () -> Unit by slot()
    var showShareState: MutableState<Boolean> by slot()
    var showVideoState: MutableState<Boolean> by slot()
    var soundChooserTrackState: MutableState<Int?> by slot()
    var trackSheetKeyState: MutableState<String?> by slot()
    var layersTrackState: MutableState<Int?> by slot()
    var songChordsOpenState: MutableState<Boolean> by slot()
    var shareSong: () -> Unit by slot()
    var zipSender: com.pocketstudio.app.export.ProjectZipSender by slot()
    var projectsVm: ProjectsViewModel by slot()
    var pickProjectZip: ManagedActivityResultLauncher<Array<String>, Uri?> by slot()
    var openScope: CoroutineScope by slot()
    var studioVisitState: MutableIntState by slot()
    var trail: ReturnTrail by slot()
    var shareStudio: () -> Unit by slot()
    var stopAndSave: suspend (Boolean) -> Boolean by slot()
    var goHome: () -> Unit by slot()
    var homeBack: MutableState<Boolean> by slot()
    var homeBackDo: MutableState<() -> Unit> by slot()
    var switchingState: MutableState<Boolean> by slot()
    var resumedFromProjectsState: MutableState<Boolean> by slot()
    var switchProject: (String, String?) -> Unit by slot()
    var openProject: (String) -> Unit by slot()
    var showLibraryState: MutableState<Boolean> by slot()
    var libraryLiveState: MutableIntState by slot()
    var libraryMineState: MutableState<Boolean> by slot()
    var libraryCellState: MutableState<String?> by slot()
    var libraryTrackState: MutableState<Boolean> by slot()
    var libraryCutAskState: MutableState<String?> by slot()
    var libraryFromMenuState: MutableState<Boolean> by slot()
    var livePickState: MutableIntState by slot()
    var libraryPadState: MutableIntState by slot()
    var asks: ShellAsks by slot()
    var fxChannelState: MutableState<Int> by slot()
    var fxFromPadLiveState: MutableState<Boolean> by slot()
    var fxSpotState: MutableState<com.pocketstudio.model.AutoTarget?> by slot()
    var songGuideOpenState: MutableState<Boolean> by slot()
    var songMade: (Project, List<com.pocketstudio.app.settings.GuidePage>) -> Project by slot()
    var wizardUiState: State<com.pocketstudio.app.library.WizardUi> by slot()
    var backHome: () -> Unit by slot()
    var closeWizard: () -> Unit by slot()
    var wizardCreate: (Boolean) -> Unit by slot()
    var tutoResumeHereState: MutableState<Boolean> by slot()
    var resumeTutoIn: (String, com.pocketstudio.model.tuto.TutoProgress) -> Unit by slot()
    var startTuto: (String, com.pocketstudio.model.tuto.TutoLevel, Boolean) -> Unit by slot()
    var tutoChooserOpenState: MutableState<Boolean> by slot()
    var noProject: Boolean by slot()
    var leaveApp: () -> Unit by slot()
    var launchShown: Boolean by slot()
    var studioCovered: Boolean by slot()
    var settingsState: State<com.pocketstudio.app.settings.AppSettings> by slot()
    var showGuideState: MutableState<Boolean> by slot()
    var pendingCrashState: State<String?> by slot()
    var firstLaunchSeen: () -> Unit by slot()
    var padLiveFromWelcomeState: MutableState<Boolean> by slot()
    var voiceFromWelcomeState: MutableState<Boolean> by slot()
    var padLiveChallengeState: MutableState<Boolean> by slot()
    var welcomeRefusedState: MutableIntState by slot()
    var firstLaunch: @Composable () -> Unit by slot()
    var engineAvailable: Boolean by slot()
    var streamState: State<com.pocketstudio.engine.StreamInfo> by slot()
    var roundTripState: State<Double?> by slot()
    var saveErrorState: State<Throwable?> by slot()
    var noticeState: State<String?> by slot()
    var noticeLengthenState: State<String?> by slot()
    var pastEndClosedState: MutableState<List<String>> by slot()
    var pastEndSong: String? by slot()
    var pastEndQuiet: Boolean by slot()
    var keptClashState: State<RhythmViewModel.KeptNameClash?> by slot()
    var lifecycleOwner: LifecycleOwner by slot()
    var foldStore: com.pocketstudio.ui.FoldStore by slot()
    var permissionHelpState: MutableState<String?> by slot()
    var recordChoiceState: MutableState<Boolean> by slot()
    var micPermission: ManagedActivityResultLauncher<String, Boolean> by slot()
    var recordPermission: ManagedActivityResultLauncher<String, Boolean> by slot()
    var recordLivePad: (Int) -> Unit by slot()
    var askNotifications: () -> Unit by slot()
    var bluetoothPermission: ManagedActivityResultLauncher<Array<String>, Map<String, Boolean>> by slot()
    var padsHeard: MutableList<Int> by slot()
    var finishPads: () -> Unit by slot()
    var pickMidiFile: ManagedActivityResultLauncher<Array<String>, Uri?> by slot()
    var pickNotesAudio: ManagedActivityResultLauncher<Array<String>, Uri?> by slot()
    var notesMicPermission: ManagedActivityResultLauncher<String, Boolean> by slot()
    var pickPadSound: () -> Unit by slot()
    var pickKeyboardSound: ManagedActivityResultLauncher<Array<String>, Uri?> by slot()
    var liveImportPadState: MutableIntState by slot()
    var audioPageState: MutableIntState by slot()
    var audioShownState: MutableState<Int?> by slot()
    var analyserOnState: MutableState<Boolean> by slot()
    var audioRecordTrackState: MutableIntState by slot()
    var audioPunchState: MutableState<String?> by slot()
    var audioImportTrackState: MutableIntState by slot()
    var audioMicPermission: ManagedActivityResultLauncher<String, Boolean> by slot()
    var pickTrackAudio: ManagedActivityResultLauncher<Array<String>, Uri?> by slot()
    var pickLiveAudio: ManagedActivityResultLauncher<Array<String>, Uri?> by slot()
    var pickSong: ManagedActivityResultLauncher<Array<String>, Uri?> by slot()
    var pickZip: ManagedActivityResultLauncher<Array<String>, Uri?> by slot()
    var pickFolder: ManagedActivityResultLauncher<Uri?, Uri?> by slot()
    var landscape: Boolean by slot()
    var showLive: Boolean by slot()
    var liveFromState: MutableState<AppTab> by slot()
    var liveImmersiveState: MutableState<Boolean> by slot()
    var liveTabState: MutableState<String> by slot()
    var liveFromPadLiveState: MutableState<Boolean> by slot()
    var openLive: () -> Unit by slot()
    var liveEditingState: MutableState<Int?> by slot()
    var showPadLiveState: MutableState<Boolean> by slot()
    var closeLive: () -> Unit by slot()
    var plusFromState: MutableState<AppTab> by slot()
    var synthFromState: MutableState<AppTab?> by slot()
    var go: (AppTab) -> Unit by slot()
    var toolPageState: MutableState<ToolPage?> by slot()
    var showTimelineState: MutableState<Boolean> by slot()
    var here: () -> Place by slot()
    var openRemix: () -> Unit by slot()
    var songImportState: MutableState<Pair<com.pocketstudio.app.remix.StemSet, List<Boolean>?>?> by slot()
    var songImportFromHomeState: MutableState<Boolean> by slot()
    var remixHomeAgainState: MutableState<Boolean> by slot()
    var remixHomeLeftState: MutableState<Boolean> by slot()
    var openVoice: () -> Unit by slot()
    var startMicTake: () -> Unit by slot()
    var melodyShownForState: MutableState<String?> by slot()
    var goSpace: (Space) -> Unit by slot()
    var tutoTabTouchedState: MutableIntState by slot()
    var barTouched: () -> Unit by slot()
    var showLivePadsState: MutableState<Boolean> by slot()
    var padLiveWelcomeState: MutableState<Boolean> by slot()
    var closeLivePads: () -> Unit by slot()
    var notesRequestState: MutableIntState by slot()
    var songVersionsOpenState: MutableState<Boolean> by slot()
    var kitSheetOpenState: MutableState<Boolean> by slot()
    var acidSheetOpenState: MutableState<Boolean> by slot()
    var trackSound: (String) -> Unit by slot()
    var modeSwitchOpenState: MutableState<Boolean> by slot()
    var simpleTracksActions: SimpleTracksActions by slot()
    var learn: com.pocketstudio.app.learn.LearnHost by slot()
    var startMissionsNow: () -> Unit by slot()
    var modeAskState: MutableState<String?> by slot()
    var remixHomeState: MutableState<Boolean> by slot()
    var remixWayState: MutableState<String?> by slot()
    var startMissions: () -> Unit by slot()
    var openPadLiveHome: () -> Unit by slot()
    var launchChooser: @Composable () -> Unit by slot()
    var modeChosen: MutableState<Boolean?> by slot()
    var keepModeHere: (Boolean) -> Unit by slot()
    var passByMode: (Boolean) -> Unit by slot()
    var openFromTimeline: (Int, String) -> Unit by slot()
    var tutoHidesFirstState: MutableState<Boolean> by slot()
    var soundSettingsAskedState: MutableIntState by slot()
    var settingsTakeTheBarState: MutableState<Boolean> by slot()
    var keptFavoritesState: State<com.pocketstudio.model.Favorites> by slot()
    var openLaneFromTimeline: (Int) -> Unit by slot()
    var guideVm: com.pocketstudio.app.guide.GuideViewModel by slot()
    var guideSelectedState: MutableState<String?> by slot()
    var guideNoticeState: MutableState<String?> by slot()
    var guideSpotState: MutableState<List<String>?> by slot()
    var bottomBarPxState: MutableIntState by slot()
    var guideLedToKeysState: MutableState<Boolean> by slot()
    var guidePadState: MutableState<Int?> by slot()
    var guideListen: com.pocketstudio.app.guide.GuideListen by slot()
    var guideReferenceState: State<com.pocketstudio.app.guide.GuideReference?> by slot()
    var guideReferenceForState: MutableState<Pair<String, String>?> by slot()
    var pickGuideReference: ManagedActivityResultLauncher<Array<String>, Uri?> by slot()
    var guideListenOrPick: (String, String) -> Unit by slot()
    var tuto: com.pocketstudio.app.tuto.TutoController by slot()
    var tutoPacksState: State<com.pocketstudio.app.library.PacksUi> by slot()
    var tutoKitAskedState: MutableState<Boolean> by slot()
    var tutoKitOffer: com.pocketstudio.model.tuto.TutoKit.Offer by slot()
    var tutoKitFailedState: MutableState<Boolean> by slot()
    var tutoKitPacksState: MutableState<List<String>> by slot()
    var tutoKitLoad: (com.pocketstudio.model.tuto.TutoTarget) -> Unit by slot()
    var tutoKitHeld: Boolean by slot()
    var tutoKitBar: Float? by slot()
    var restartTuto: () -> Unit by slot()
    var tutoKeySheetState: MutableState<Boolean> by slot()
    var tutoSpotState: MutableState<List<String>?> by slot()
    var tutoRevealState: MutableState<RevealAsk?> by slot()
    var tutoPlaceState: MutableState<Pair<String?, List<String>>> by slot()
    var tutoUiState: State<com.pocketstudio.app.tuto.TutoUi?> by slot()
    var courseStyle: String? by slot()
    var tutoChaptersState: MutableState<Boolean> by slot()
    var tutoProject: Project by slot()
    var guideOpenedOnState: MutableState<Pair<AppTab, ToolPage?>?> by slot()
    var tutoHoldsTheLine: Boolean by slot()
    var guideAsked: Boolean by slot()
    var guideQuietRecState: State<Boolean> by slot()
    var guideQuietTakingState: State<Boolean> by slot()
    var guideQuietPlayingState: State<Boolean> by slot()
    var guideShown: Boolean by slot()
    var guideSide: Boolean by slot()
    var thumbBarUp: Boolean by slot()
    var guideGo: (com.pocketstudio.app.guide.GuideGo) -> Unit by slot()
    var sheetOver: Boolean by slot()
    var trailBack: () -> Unit by slot()
    var tutoFolded: Boolean by slot()
    var guideTakesBack: Boolean by slot()
    var studioTyping: Modifier by slot()
    var guideActions: com.pocketstudio.app.guide.GuidePanelActions by slot()
    var aloneCard: String? by slot()
    var studioBackground: Color by slot()
    var breath: com.pocketstudio.ui.Breath by slot()
    var simpleMore: (() -> Unit)? by slot()
    var tutoTopEndState: MutableFloatState by slot()
    var topBarEndState: MutableIntState by slot()
    var topRowTopState: MutableIntState by slot()
    var topRowHeightState: MutableIntState by slot()
    var tutoPanelEndState: MutableFloatState by slot()

    /** Every value put in [new] so far is the one held here. */
    fun holds(new: Shell): Boolean = slots.indices.all { new.slots[it].empty || same(slots[it].held, new.slots[it].held) }

    /** The same thing: the very object, or a plain value that reads the same. */
    private fun same(a: Any?, b: Any?): Boolean = a === b || when (a) {
        is Boolean, is Number, is String, is Enum<*>, is Pair<*, *>, is Color -> a == b
        else -> false
    }

    private class Slot<T> {
        var held: Any? = Empty
            private set
        val empty get() = held === Empty

        @Suppress("UNCHECKED_CAST")
        operator fun getValue(shell: Shell, name: KProperty<*>): T {
            check(!empty) { "${name.name}: read above the part of AppRoot() that puts it in the shell" }
            return held as T
        }

        operator fun setValue(shell: Shell, name: KProperty<*>, value: T) { held = value }
    }

    private object Empty
}

/** The shell of the time before while nothing in it changed: what is drawn from it is not drawn again for nothing. */
@Composable
internal fun kept(shell: Shell): Shell {
    val last = remember { arrayOfNulls<Shell>(1) }
    return last[0]?.takeIf { it.holds(shell) } ?: shell.also { last[0] = it }
}
