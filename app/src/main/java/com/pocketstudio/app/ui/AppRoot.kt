package com.pocketstudio.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pocketstudio.model.track
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.settleIn
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


@Composable
fun AppRoot() {
    val shell = Shell()
    ShellModels(shell)
    val mainVm = shell.mainVm
    val rhythmVm = shell.rhythmVm
    val libraryVm = shell.libraryVm
    val bugVm = shell.bugVm
    val tabStates = shell.tabStates
    val simple = shell.simple
    ShellTab(shell)
    val tab by shell.tabState
    val mixRetaps by shell.mixRetapsState
    ShellPages(shell)
    val spots = shell.spots
    val showProjects by shell.showProjectsState
    ShareState(shell)
    ProjectLeaving(shell)
    val switching by shell.switchingState
    LibraryState(shell)
    val asks = shell.asks
    LibraryDialogs(shell)
    NamedEffectsWindow(shell)
    WizardState(shell)
    WizardPages(shell)
    TutoOpening(shell)
    ProjectsPage(shell)
    val studioCovered = shell.studioCovered
    ShellSettings(shell)
    Welcome(shell)
    val firstLaunch = shell.firstLaunch
    ScreenKeptOn(shell)

    EngineStartStop(shell)
    NoticesAsked(shell)
    EngineWatch(shell)

    RecordPermissions(shell)
    MidiIn(shell)
    FilesPicked(shell)
    val audioPage by shell.audioPageState

    LiveState(shell)
    val landscape = shell.landscape
    val showLive = shell.showLive
    val liveImmersive by shell.liveImmersiveState
    ShellGo(shell)
    val go = shell.go
    val showTimeline by shell.showTimelineState
    SceneOverview(shell)
    RemixOpening(shell)
    VoiceOpening(shell)
    SpaceOpening(shell)
    val goSpace = shell.goSpace
    val barTouched = shell.barTouched
    val navEntries: List<NavEntry> = if (simple) {
        SimpleTab.entries.map { st -> NavEntry("simple_${st.name}", st.label, st.hint, st.icon, selected = SimpleTab.of(tab) == st) { barTouched(); go(st.tab) } }
    } else {
        Space.entries.map { sp -> NavEntry(sp.name, sp.label, sp.hint, sp.icon, selected = tab.space == sp && tab != AppTab.Envoyer) { barTouched(); goSpace(sp) } }
    }
    SpaceBack(shell)
    PadLiveState(shell)
    val showLivePads by shell.showLivePadsState
    ControllerPage(shell)
    LivePadsClosing(shell)
    SongVersions(shell)
    KitSheetState(shell)
    BugJournal(shell)
    KitAndAcidSheets(shell)
    HomeMissions(shell)
    HomePage(shell)
    val launchChooser = shell.launchChooser
    HomeRemix(shell)
    HomeMode(shell)
    ModeSwitching(shell)
    TrackSheets(shell)
    ShareSheets(shell)
    TimelineToClip(shell)
    TrackSettingsState(shell)
    TimelineToLane(shell)
    GuideState(shell)
    var bottomBarPx by shell.bottomBarPxState
    TutoState(shell)
    TutoKit(shell)
    TutoSpots(shell)
    TutoFollows(shell)
    GuidePlaces(shell)
    val guideSide = shell.guideSide
    ThumbBarShown(shell)
    GuideFolds(shell)
    GuideGoes(shell)
    GuideSignsItsSounds(shell)
    GuideWords(shell)
    TutoDoors(shell)
    BackGesture(shell)
    val studioTyping = shell.studioTyping
    GuideActs(shell)
    SoundsAlone(shell)
    StudioBreath(shell)
    val studioBackground = shell.studioBackground
    val breath = shell.breath
    SimpleMore(shell)
    val kept = kept(shell)
    androidx.compose.runtime.CompositionLocalProvider(com.pocketstudio.app.learn.LocalSpots provides spots, com.pocketstudio.ui.LocalBreath provides breath) { FoundAgain(rhythmVm, libraryVm) {
    // A new mode draws every screen again (their names and words change; the project does not).
    androidx.compose.runtime.key(simple) {
    Box(Modifier.fillMaxSize().then(studioTyping)) {
    // Tour 9 (D02, D13, D14): the screen's top bar ends here and the tuto panel's bottom is there (window px, neither depends
    // on the panel's height): the panel never takes more than what leaves the screen its least room ([TutoPanel]'s ceiling).
    val tutoTopEndState = remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    var tutoTopEnd by tutoTopEndState
    kept.tutoTopEndState = tutoTopEndState
    // Lot C01 (SONS-48): where the top bar ends in the box, for the line laid over the page's top.
    val topBarEndState = remember { androidx.compose.runtime.mutableIntStateOf(0) }
    var topBarEnd by topBarEndState
    kept.topBarEndState = topBarEndState
    // Lot C09 (CMA-29, SEA-04): where the top bar's own row ends (the lines under it not counted), for « Fait : … ».
    val topRowTopState = remember { androidx.compose.runtime.mutableIntStateOf(0) }
    var topRowTop by topRowTopState
    kept.topRowTopState = topRowTopState
    val topRowHeightState = remember { androidx.compose.runtime.mutableIntStateOf(-1) }
    var topRowHeight by topRowHeightState
    kept.topRowHeightState = topRowHeightState
    val tutoPanelEndState = remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    var tutoPanelEnd by tutoPanelEndState
    kept.tutoPanelEndState = tutoPanelEndState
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
            TopRow(kept)
            RecordChoiceAsked(kept)
            LinesUnderTopBar(kept)
            TakeStrip(kept)
            }
        } },
        // The notice and the Guide's bubble take a room of their own (C18T-43): they stay until « Compris », and hid what they lay on.
        // Not the short word below, which goes by itself:
        // « Fait : … Annuler »: laid over the top bar after the Scaffold (lot C09). A line of its own in the bottom bar
        // (tour 6, N15, tried) took room from the page and gave it back six seconds later, and the page moved under the
        // finger (replay t4-26); floating over the page's foot it hid the keys and « Mes fichiers » (CMA-29, SEA-04).
        bottomBar = {
            BarsUnderCard(asks, { bottomBarPx = it }) {
                RenamingLine(kept)
                TutoLine(kept)
                val guidePill = GuideLine(kept)
                ThumbBarLine(kept, guidePill)
                // Phase 36: the five spaces (or the Mode simple's four tabs); lying down, the rail on the side.
                if (!landscape && !liveImmersive && !showTimeline && !showLivePads) SpaceBar(navEntries)
            }
        },
    ) { padding ->
        if (showLivePads) {
            LivePadsPage(kept)
        }
        if (showLive) {
            Row(Modifier.padding(padding).fillMaxSize()) {
            if (landscape && !liveImmersive) SpaceRail(navEntries)
            Box(Modifier.weight(1f).fillMaxHeight()) {
                LivePage(kept)
            }
            }
            return@Scaffold
        }
        if (showTimeline) {
            TimelinePage(kept, padding)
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
                    SonsTracks(kept)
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
                            StructurePage(kept, simpleView, top)
                }
                when (tab) {
                        AppTab.Rythme -> {
                            RythmeTab(kept)
                        }
                        AppTab.Acide -> {
                            AcideTab(kept)
                        }
                        AppTab.Synthe -> {
                            NamedNotesTab(kept)
                        }
                        // The Mode simple's « Mix »: the same mixer, in big faders and words.
                        AppTab.Mixeur -> if (simple) SimpleMixTab(rhythmVm) else androidx.compose.runtime.key(mixerVisit, mixRetaps) {
                            MixTab(kept)
                        }
                        AppTab.Morceau -> {
                            MorceauTab(kept, structureView)
                        }
                        // Lot REMIX-FABLE-V376 (D5): the cut open, the top bar is away (see cutOnScreen): the status bar's room is kept here.
                        AppTab.Audio -> Column(if (com.pocketstudio.app.remix.cutOnScreen.value) Modifier.windowInsetsPadding(androidx.compose.foundation.layout.WindowInsets.safeDrawing.only(androidx.compose.foundation.layout.WindowInsetsSides.Top)) else Modifier) {
                            if (simpleRemix) {
                                SimpleAudioHead(kept)
                            } else {
                            AudioPages(kept)
                            }
                            if (audioPage == 3) {
                                GeneratePage(kept)
                            } else if (audioPage == 2) {
                                TunerPage(kept)
                            } else if (audioPage == 0) {
                                VoicePage(kept)
                            } else {
                            RemixPage(kept, structureView)
                            }
                        }
                        AppTab.Outils -> PlusTab(kept)
                        // Shown above (return@Scaffold): never here.
                        AppTab.Live -> Unit
                        // Mode simple: « Envoyer », the « Fini ? » page.
                        AppTab.Envoyer -> com.pocketstudio.ui.ReadingWidth(maxWidth = 640.dp) {
                            SendTab(kept)
                        }
                    }
                } }
                }
                }
            }
            // Audit final: lying down, the Guide's panel on the side (the screen keeps its height), not half of it under.
            if (guideSide) {
                GuideAside(kept)
            }
        }
    }
    TakeLineOver(kept)
    DoneLine(kept)
    NoticeOver(kept)
    LabelsOver(kept)
    PadLearningEnds(kept)
    AsksOver(kept)
    TempoOverCut(kept)
    PadLivePage(kept)
    ExportOver(kept)
    // Over everything of the studio: « Que veux-tu faire ? ».
    launchChooser()
    }
    }
    } }
    // Over everything of the studio, the first launch's welcome (its own « Simple ou Pro ? » outlives the mode's key).
    firstLaunch()

    LaunchPrompts(mainVm)
    PhoneLibrary(rhythmVm)
    SmallAnswers(shell)
    val bugProject by rhythmVm.project.collectAsStateWithLifecycle()
    com.pocketstudio.app.report.BugReportHost(bugVm, com.pocketstudio.model.DefaultNames.shown(bugProject.name))
}

/** What the whole app knows of the user's sounds on this phone: the kits' names, and a change of the library that could not be kept. */
@Composable
private fun PhoneLibrary(rhythmVm: com.pocketstudio.app.rhythm.RhythmViewModel) {
    // S-n9-2: a kit's name is read whole on its chip.
    val packs by rhythmVm.packsOnPhone.collectAsStateWithLifecycle()
    LaunchedEffect(packs) { com.pocketstudio.app.rhythm.kitsOnPhone = packs.map { it.name }.toSet() }
    // N-06-1: with the library on, it says it itself.
    val sounds = com.pocketstudio.app.library.MySoundLibrary
    val trouble by sounds.trouble.collectAsStateWithLifecycle()
    val open by sounds.open.collectAsStateWithLifecycle()
    LaunchedEffect(trouble, open) {
        val t = trouble
        if (t != com.pocketstudio.app.library.MySoundLibrary.Trouble.NOT_WRITTEN || open > 0) return@LaunchedEffect
        // A library only rebuilt by Android (the system's text size) is back meanwhile.
        delay(300)
        val words = com.pocketstudio.app.library.troubleNotice(t)
        rhythmVm._notice.update { on -> if (on != null && words in on) on else listOfNotNull(on, words).joinToString("\n\n") }
        sounds.troubleRead()
    }
}

/** Lot P-26: what the shell does on its own after a touch on one of its pages. */
@Composable
private fun SmallAnswers(shell: Shell) {
    BigViewLoopSaid(shell)
    LessonSilentAtHome(shell)
    GuideInWizard(shell)
    NewRemixMade(shell)
    StyledEmptyMade(shell)
}

/**
 * V2-280: the effects' window tells its ambiences the track's name, the one of its title (« Pour : Mélodie »). Read
 * from inside the window, as the window itself holds the strip it is open on. A pad keeps the family of its sound.
 */
@Composable
private fun NamedEffectsWindow(shell: Shell) {
    val project by shell.rhythmVm.project.collectAsStateWithLifecycle()
    val named = com.pocketstudio.app.mixer.LocalFxTrackName providesComputed {
        if (shell.fxFromPadLiveState.value) null else stripShown(project, shell.fxChannelState.value)
    }
    androidx.compose.runtime.CompositionLocalProvider(named) { EffectsWindow(shell) }
}

/** V2-280: the effects card under a sound says its track's name too, as the window it opens. */
@Composable
private fun NamedNotesTab(shell: Shell) {
    val project by shell.rhythmVm.project.collectAsStateWithLifecycle()
    val track by shell.rhythmVm.selectedTrack.collectAsStateWithLifecycle()
    val name = stripShown(project, com.pocketstudio.model.InstrumentTrack.mixerChannel(track))
    androidx.compose.runtime.CompositionLocalProvider(com.pocketstudio.app.mixer.LocalFxTrackName provides name) { NotesTab(shell) }
}

/** The name of strip [ch] as the screen says it, null when it is no track's. */
private fun stripShown(project: com.pocketstudio.model.Project, ch: Int): String? =
    mixerStrips(project).firstOrNull { it.ch == ch }?.let { com.pocketstudio.model.DefaultNames.shown(it.name) }

/** The line of a take that grows its loop. */
@Composable
private fun androidx.compose.foundation.layout.BoxScope.TakeLineOver(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    // V2-357: read, it goes by itself; it lies over the tracks' buttons.
    val grown by rhythmVm.takeLoopGrown.collectAsStateWithLifecycle()
    val taking by rhythmVm.recording.collectAsStateWithLifecycle()
    // Its time runs while it shows ([TakeLoopOver]), not under the Live, the big view or « Mes projets ».
    val timeline by shell.showTimelineState
    val livePads by shell.showLivePadsState
    val projects by shell.showProjectsState
    val shown = grown && taking && !shell.showLive && !timeline && !livePads && !projects
    LaunchedEffect(shown) {
        if (!shown) return@LaunchedEffect
        delay(TAKE_LINE_MS)
        rhythmVm.dismissTakeLoop()
    }
    // R-35-bandeau: in the largest texts the line hid « Arrêter »; its letters stop growing where it still fits above it.
    val density = androidx.compose.ui.platform.LocalDensity.current
    val fitting = androidx.compose.ui.unit.Density(density.density, minOf(density.fontScale, TAKE_LINE_LETTERS))
    androidx.compose.runtime.CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides fitting) { TakeLoopOver(shell) }
}

private const val TAKE_LINE_MS = 12_000L
private const val TAKE_LINE_LETTERS = 1.15f

/** V2-202: the big view's loop ends with it; said, never silently. */
@Composable
private fun BigViewLoopSaid(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    val open by shell.showTimelineState
    val loop by rhythmVm.songLoop.collectAsStateWithLifecycle()
    val lit = remember { booleanArrayOf(false) }
    LaunchedEffect(open, loop) {
        if (open) { lit[0] = loop != null; return@LaunchedEffect }
        if (!lit[0]) return@LaunchedEffect
        lit[0] = false
        val words = com.pocketstudio.model.i18n.tr("La boucle s'arrête quand tu quittes la grande vue : ▶ joue de nouveau tout le morceau.")
        rhythmVm._notice.update { on -> if (on != null && words in on) on else listOfNotNull(on, words).joinToString("\n\n") }
    }
}

/** V1-185: a lesson's example does not sound on over the home page, nor « Mes projets ». */
@Composable
private fun LessonSilentAtHome(shell: Shell) {
    val projects by shell.showProjectsState
    val left = shell.studioCovered || projects
    LaunchedEffect(left) { if (left) shell.tuto.stopListening() }
}

/** V2-319: the assistant says that the Guide comes with « Mon premier morceau ». */
@Composable
private fun GuideInWizard(shell: Shell) {
    val withGuide by shell.firstSongNextState
    LaunchedEffect(withGuide) { com.pocketstudio.app.library.WizardWithGuide.on = withGuide }
}

/** V1-086: « Extraire la voix d'une chanson » in « Nouveau morceau »: a song of its own, opened on its Remix. */
@Composable
private fun NewRemixMade(shell: Shell) {
    val asked = com.pocketstudio.app.projects.NewRemix.asked
    LaunchedEffect(asked) {
        if (!asked) return@LaunchedEffect
        com.pocketstudio.app.projects.NewRemix.asked = false
        shell.projectsVm.create(com.pocketstudio.model.Project(name = "Remix")) { id ->
            shell.launch.settled()
            shell.openRemix()  // kept across the rebuild the new project brings
            shell.tabAskedState.value = true
            shell.openProject(id)
        }
    }
}

/** V2-015: the welcome's empty song, in the style chosen there. */
@Composable
private fun StyledEmptyMade(shell: Shell) {
    val asked = com.pocketstudio.app.onboarding.StyledEmptySong.asked
    LaunchedEffect(asked) {
        val style = com.pocketstudio.model.StarterWizard.style(asked ?: return@LaunchedEffect)
        com.pocketstudio.app.onboarding.StyledEmptySong.asked = null
        val empty = com.pocketstudio.model.Project(name = "").let { if (style == null) it else it.copy(style = style.id, tempoBpm = style.bpm) }
        shell.projectsVm.create(empty, failed = { shell.projectsVm.sayOnScreen(it); shell.welcomeRefusedState.intValue++ }) { id ->
            shell.firstLaunchSeen()
            shell.openProject(id)
        }
    }
}
