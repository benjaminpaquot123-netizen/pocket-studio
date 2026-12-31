package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Tab
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.getOrNull
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.model.Project
import com.pocketstudio.model.track
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.ScaledDialog
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

// The tutorial as it runs: what it follows in the studio. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun TutoState(shell: Shell) {
    val context = shell.context
    val rhythmVm = shell.rhythmVm
    var tutoResumeHere by shell.tutoResumeHereState
    val modeChosen = shell.modeChosen
    // --- as it was in AppRoot()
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
    shell.tuto = tuto
    // v37.6, D1: closed with these screens. The project's ViewModel outlives them (a turn of the phone, a text size or a
    // language changed rebuild them): the course left behind went on ticking steps and opened itself again after « Quitter ».
    DisposableEffect(tuto) { onDispose { tuto.close(); rhythmVm.tutoDemo(null) } }
    TutoFollowsMode(tuto, modeChosen)
    LaunchedEffect(tutoResumeHere) { if (tutoResumeHere) { tuto.resume(); tutoResumeHere = false } }
}

@Composable
@NonRestartableComposable
internal fun TutoSpots(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    val tab by shell.tabState
    val spots = shell.spots
    val launch = shell.launch
    val soundSettingsAsked by shell.soundSettingsAskedState
    val tuto = shell.tuto
    // --- as it was in AppRoot()
    // The key step's own sheet, and the control « Je le fais » rings a moment.
    val tutoKeySheetState = rememberSaveable { mutableStateOf(false) }
    var tutoKeySheet by tutoKeySheetState
    shell.tutoKeySheetState = tutoKeySheetState
    val tutoSpotState = remember { mutableStateOf<List<String>?>(null) }
    var tutoSpot by tutoSpotState
    shell.tutoSpotState = tutoSpotState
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
    val tutoRevealState = remember { mutableStateOf<RevealAsk?>(null) }
    var tutoReveal by tutoRevealState
    shell.tutoRevealState = tutoRevealState
    // n° 20: the place of the step last brought into view, where « Montre-moi »'s finger goes.
    // F02 (TUTOB-57): stamped with its step; another step's place is never the finger's (notes, effects, key steps
    // bring nothing into view and kept the former step's place).
    val tutoPlaceState = remember { mutableStateOf<Pair<String?, List<String>>>(null to emptyList()) }
    var tutoPlace by tutoPlaceState
    shell.tutoPlaceState = tutoPlaceState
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
}

@Composable
@NonRestartableComposable
internal fun TutoFollows(shell: Shell) {
    val context = shell.context
    val rhythmVm = shell.rhythmVm
    val tab by shell.tabState
    val spots = shell.spots
    val toolPage by shell.toolPageState
    val tutoTabTouched by shell.tutoTabTouchedState
    val keepModeHere = shell.keepModeHere
    var tutoHidesFirst by shell.tutoHidesFirstState
    val guideSpot by shell.guideSpotState
    val tuto = shell.tuto
    val restartTuto = shell.restartTuto
    var tutoReveal by shell.tutoRevealState
    // --- as it was in AppRoot()
    val tutoUiState = tuto.ui.collectAsStateWithLifecycle()
    val tutoUi by tutoUiState
    shell.tutoUiState = tutoUiState
    // Lot RESTES, R2 (S-g21): a tutorial's project has no style; its loudness target (engine, badge, export) is its course's.
    val courseStyle = tutoUi?.progress?.takeIf { it.active }?.style
    shell.courseStyle = courseStyle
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
    val tutoChaptersState = rememberSaveable { mutableStateOf(false) }
    var tutoChapters by tutoChaptersState
    shell.tutoChaptersState = tutoChaptersState
    // The dotted cells of a drum step (Rythme), the dotted notes of a melodic one (its notes), shown the whole step.
    val tutoProject = rhythmVm.project.collectAsStateWithLifecycle().value
    shell.tutoProject = tutoProject
    LaunchedEffect(tutoUi?.current?.id, tutoProject, tutoUi == null, tutoUi?.need, tutoUi?.progress?.done, tutoUi?.progress?.level) { tuto.drawHints(tutoProject) }
    // Testers (lot « tuto 4 »): the tutorial's panel has the bottom of the screen (no floating keyboard over its
    // rings), a step ticked closes a hit's menu (its first touch on « Étape suivante » was lost closing it).
    LaunchedEffect(tutoUi == null) { com.pocketstudio.app.tuto.TutoHints.active = tutoUi != null }
    LaunchedEffect(tutoTabTouched) {
        val u = tuto.ui.value
        // Only a step « Je le fais » does (its control on a screen): a step to hear or to read stays as it was.
        if (tutoTabTouched > 0 && u != null && u.open && !u.endShown && u.demo == null && !u.bravo && u.need == null &&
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
    // REP-TUTO-7: a knob of the step turned up enough, the ring and the page go to those left (« Coupure » done, « Résonance »
    // was above, off the screen: six gestures). Never under the finger: only once the song has not changed for a moment.
    LaunchedEffect(tutoUi?.current?.id, tutoProject) {
        val ringed = com.pocketstudio.app.tuto.TutoHints.knobs
        if (ringed.isEmpty()) return@LaunchedEffect
        delay(KNOB_REST_MS)
        val u = tuto.ui.value ?: return@LaunchedEffect
        val left = tuto.place()?.knobs.orEmpty().toSet()
        if (u.demo != null || u.current.id in u.progress.done || left.isEmpty() || left == ringed) return@LaunchedEffect
        com.pocketstudio.app.tuto.TutoHints.knobs = left
        if (left.size < ringed.size) tutoReveal = RevealAsk(left.sorted().map { "synth_knob_$it" })
    }
    LaunchedEffect(tutoUi?.current?.id) { com.pocketstudio.app.tuto.TutoHints.step = tutoUi?.current?.id }
    LaunchedEffect(tutoUi?.current?.id) { com.pocketstudio.app.tuto.TutoHints.swing = tuto.swingAim() }
    TutoGridHints(tuto, tutoUi, rhythmVm)
    TutoRollOverThePanel(spots)
    TutoFaderOverThePanel(spots, tutoReveal, tutoUi?.demo != null)
    TutoDemoFollowsItsBars(tutoUi?.demo == com.pocketstudio.app.tuto.TutoDemoPhase.SHOWING, tutoUi?.demo != null, tutoProject)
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
}

/**
 * T18-14, V2-154 (seat a, G1: a phone lying down): the piano roll's own bringing puts the tutorial's line, the bar numbers
 * and the rows over the panel, in that order; with no room for the three the line took it all, the dotted notes stayed
 * under the panel. After it (each step, « Je le fais », the panel's height changed), with fewer than [ROLL_ROWS_LEAST] in
 * sight, the page goes on up to the bar numbers. Whatever has room for its rows does not move.
 */
@Composable
private fun TutoRollOverThePanel(spots: com.pocketstudio.app.learn.SpotRegistry) {
    val hints = com.pocketstudio.app.tuto.TutoHints
    val view = androidx.compose.ui.platform.LocalView.current
    val least = with(androidx.compose.ui.platform.LocalDensity.current) { ROLL_ROWS_LEAST.toPx() }
    val panelAt = if (hints.panelTop == Float.MAX_VALUE) -1 else (hints.panelTop / 16f).toInt()
    LaunchedEffect(hints.step, hints.rollInSight, hints.focus, panelAt) {
        if (!hints.rollInSight || panelAt < 0) return@LaunchedEffect
        val root = (view as? androidx.compose.ui.node.RootForTest)?.semanticsOwner ?: return@LaunchedEffect
        delay(ROLL_BROUGHT_MS)
        fun all(node: androidx.compose.ui.semantics.SemanticsNode): Sequence<androidx.compose.ui.semantics.SemanticsNode> =
            sequence { yield(node); node.children.forEach { yieldAll(all(it)) } }
        val nodes = all(root.unmergedRootSemanticsNode).toList()
        fun tagged(tag: String) = nodes.firstOrNull { it.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.TestTag) == tag }
        val rows = tagged("roll_view") ?: return@LaunchedEffect
        val bars = tagged("roll_bar_0") ?: return@LaunchedEffect
        if (spots.coverTop - rows.positionInWindow.y >= least) return@LaunchedEffect
        // The page they scroll in, and what of it is above the bar numbers.
        val page = generateSequence(bars.parent) { it.parent }.firstOrNull {
            it.config.contains(androidx.compose.ui.semantics.SemanticsProperties.VerticalScrollAxisRange) && it.config.contains(androidx.compose.ui.semantics.SemanticsActions.ScrollBy)
        } ?: return@LaunchedEffect
        val up = bars.positionInWindow.y - page.boundsInWindow.top
        if (up > 1f) page.config[androidx.compose.ui.semantics.SemanticsActions.ScrollBy].action?.invoke(0f, up)
    }
}

/**
 * T18-14, V2-154 (second seat a, G2): after each bringing of the mix step (its start, « Y aller », « Montre-moi », the panel's
 * height changed), the fader to lower whole over the panel, not its strip's name alone. With room for both nothing moves.
 * Fresh review: at a change of the panel's height alone, a page the user moved since stays where they put it.
 */
@Composable
private fun TutoFaderOverThePanel(spots: com.pocketstudio.app.learn.SpotRegistry, reveal: RevealAsk?, demo: Boolean) {
    val hints = com.pocketstudio.app.tuto.TutoHints
    val view = androidx.compose.ui.platform.LocalView.current
    val panelAt = if (hints.panelTop == Float.MAX_VALUE) -1 else (hints.panelTop / 16f).toInt()
    val strip = hints.strip
    // Where the page was put for this asking (px); a new step, strip, « Y aller » or « Montre-moi » asks anew.
    val put = remember(hints.step, strip, hints.stripAsked, reveal, demo) { floatArrayOf(Float.NaN) }
    LaunchedEffect(hints.step, strip, hints.stripAsked, reveal, demo, panelAt) {
        // A bringing under way: this runs again at its end ([reveal] back to null).
        if (strip == null || panelAt < 0 || reveal != null) return@LaunchedEffect
        delay(FADER_BROUGHT_MS)
        // Third seat a, screens 104 to 121: the ring's own bringing, longer when the strip is far to the side, put the page back up after this.
        while (spots.revealing > 0) delay(FADER_WAIT_MS)
        listOf("console_strip_$strip", "mix_strip_$strip").firstNotNullOfOrNull {
            com.pocketstudio.app.learn.faderOverThePanel(view, spots, it, put[0].takeUnless(Float::isNaN))
        }?.let { put[0] = it }
    }
}

/**
 * T18-14 (second seat a, screens 92 to 95): « Montre-moi » wrote bars 2 to 4 out of sight, the piano roll left on bar 1. While
 * it writes, the bar of the first note just written comes when it is not whole in sight; at its end the roll goes back
 * where it was, unless the user's finger moved it. The rows never move.
 */
@Composable
private fun TutoDemoFollowsItsBars(writing: Boolean, demo: Boolean, project: com.pocketstudio.model.Project) {
    val view = androidx.compose.ui.platform.LocalView.current
    val seen = remember { DemoBars() }
    LaunchedEffect(writing, demo, project) {
        val before = seen.project
        seen.project = project
        // Fresh review: nothing is read, of the song nor of the screen, at each notch of a fader outside a showing.
        if (!demo && !seen.begun) return@LaunchedEffect
        val axis = rollAxis(view)
        if (!demo) {
            val put = seen.put
            if (axis != null && put != null && kotlin.math.abs(axis.at - put) <= ROLL_REST_PX) seen.from?.let(axis::to)
            seen.put = null
            seen.begun = false
            return@LaunchedEffect
        }
        if (!seen.begun) {
            seen.begun = true
            seen.from = axis?.at
        }
        if (!writing) return@LaunchedEffect
        fun lines(p: com.pocketstudio.model.Project) = (listOf(p.track(0)) + p.tracks).map { it.notes }
        val was = before?.let(::lines).orEmpty()
        val (clip, note) = lines(project).withIndex().firstNotNullOfOrNull { (i, c) ->
            val held = was.getOrNull(i)?.notes.orEmpty().toSet()
            c.notes.filter { it !in held }.minByOrNull { it.start }?.let { c to it }
        } ?: return@LaunchedEffect
        // The roll laid out with this frame's notes.
        androidx.compose.runtime.withFrameNanos { }
        val roll = tagged(view, "piano_roll") ?: return@LaunchedEffect
        val shown = rollAxis(view) ?: return@LaunchedEffect
        val bar = project.stepsPerBar.coerceAtLeast(1) * roll.size.width / clip.steps.coerceAtLeast(1).toFloat()
        val left = note.start / com.pocketstudio.model.NoteClip.TICKS_PER_STEP / project.stepsPerBar.coerceAtLeast(1) * bar
        // Asked already, the roll still on its way there.
        val rest = seen.put ?: shown.at
        if (left >= rest - ROLL_REST_PX && left + bar <= rest + shown.wide + ROLL_REST_PX) return@LaunchedEffect
        seen.put = left.coerceAtMost(shown.max)
        shown.to(left)
    }
}

/** The song last seen ([project]: what « Montre-moi » wrote since is what differs), whether it is on ([begun]), where the roll was then ([from], null when it was
 * not on screen: it stays on the bars just written) and where it was put ([put]). */
private class DemoBars {
    var project: com.pocketstudio.model.Project? = null
    var begun = false
    var from: Float? = null
    var put: Float? = null
}

/** The piano roll's sideways scroll on screen, read and moved by semantics (its state is the roll's own). */
private class RollAxis(private val node: androidx.compose.ui.semantics.SemanticsNode, range: androidx.compose.ui.semantics.ScrollAxisRange) {
    val at = range.value()
    val max = range.maxValue()
    val wide = node.size.width
    fun to(px: Float) {
        node.config.getOrNull(androidx.compose.ui.semantics.SemanticsActions.ScrollBy)?.action?.invoke(px - at, 0f)
    }
}

private fun rollAxis(view: android.view.View): RollAxis? = generateSequence(tagged(view, "piano_roll")) { it.parent }
    .firstNotNullOfOrNull { n -> n.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.HorizontalScrollAxisRange)?.let { RollAxis(n, it) } }

/** The first node [tag] of [view]'s semantics. */
private fun tagged(view: android.view.View, tag: String): androidx.compose.ui.semantics.SemanticsNode? {
    fun find(node: androidx.compose.ui.semantics.SemanticsNode): androidx.compose.ui.semantics.SemanticsNode? =
        if (node.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.TestTag) == tag) node else node.children.firstNotNullOfOrNull(::find)
    return (view as? androidx.compose.ui.node.RootForTest)?.semanticsOwner?.unmergedRootSemanticsNode?.let(::find)
}

/** A scroll asked by semantics rests this close to where it was asked. */
private const val ROLL_REST_PX = 2f

/** The ring's own bringing done. */
private const val FADER_BROUGHT_MS = 500L

/** How often the end of the ring's bringing is looked for. */
private const val FADER_WAIT_MS = 100L

/** Two rows of the piano roll. */
private val ROLL_ROWS_LEAST = androidx.compose.ui.unit.Dp(40f)

/** The roll's own bringing asked (200 ms) and done. */
private const val ROLL_BROUGHT_MS = 700L

/** REP-TUTO-7: a knob left alone this long (ms) is let go of: the ring and the page may go to the next one. */
private const val KNOB_REST_MS = 700L
