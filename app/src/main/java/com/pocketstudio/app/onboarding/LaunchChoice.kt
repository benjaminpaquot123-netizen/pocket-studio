package com.pocketstudio.app.onboarding

import com.pocketstudio.ui.ScaledDialog

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.pocketstudio.app.projects.whenText
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectInfo
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.scrollHintItem
import com.pocketstudio.app.ui.IconMedallion
import com.pocketstudio.app.ui.showcasePanel

/**
 * When « Que veux-tu faire ? » opens again once a choice was made (docs/DECISIONS.md, 2026-10-24):
 * a new start of the app always asks (no saved screen state); a rotation, another project opened
 * or a short trip to another app never do; back after [AWAY_MS] or more (the app left in the
 * background, or its process killed and its screens restored), it asks again, except while music
 * plays or a take runs in the background (the user comes back to it).
 */
object LaunchRule {
    const val AWAY_MS = 30 * 60_000L

    /** Tests of other screens: the app opens straight on the project, as before this screen (AppHarness). */
    @androidx.annotation.VisibleForTesting
    @Volatile
    var askAtStartForTest = true

    /** Back in the app at [now] after leaving it at [leftAt] (0: never left). */
    fun askAgain(leftAt: Long, now: Long, busy: Boolean): Boolean = !busy && leftAt > 0 && now - leftAt >= AWAY_MS
}

/** When the app's screen was last left, kept across process deaths. */
class LaunchPrefs(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    var leftAt: Long
        get() = prefs.getLong(LEFT_AT, 0L)
        set(value) = prefs.edit().putLong(LEFT_AT, value).apply()

    /** S-accueil-2: the height the home was left at, for its return in a new process; 0: its top. */
    internal var homeHeight: Int
        get() = prefs.getInt(HOME_HEIGHT, 0)
        set(value) { if (value != homeHeight) prefs.edit().putInt(HOME_HEIGHT, value).apply() }

    companion object {
        const val PREFS = "launch"
        private const val LEFT_AT = "left_at"
        private const val HOME_HEIGHT = "home_height"
    }
}

/**
 * The chooser's state, kept in the screen's saved state: a rotation, the rebuild that opening a
 * project does and a process restored keep it; a new start of the app (nothing saved) opens it.
 */
@Stable
class LaunchGate(open: Boolean, back: Boolean = false) {
    // S-82-6: the names of the library's sounds are read here, aside, not on the screen's thread when it first opens.
    init { DefaultNames.prepare() }

    /** « Que veux-tu faire ? » is on screen. */
    var open by mutableStateOf(open)
        private set

    /** A screen opened from it (Mes projets, Nouveau morceau) shows: its Retour comes back here. */
    var back by mutableStateOf(back)
        private set

    /** A choice made: the chooser closes; [comeBack] when the screen it opens returns to it. */
    fun choose(comeBack: Boolean = false) {
        open = false
        back = comeBack
        HomeHeight.leaving(comeBack)
    }

    /** The screen opened from it closed with Retour: the chooser again (true) when it came from it. */
    fun returned(): Boolean {
        if (!back) return false
        back = false
        open = true
        HomeHeight.returned()
        return true
    }

    /** Asked again (back after a long time away). */
    fun ask() {
        open = true
        back = false
        HomeHeight.asked()
    }

    /** Something done in the project itself (another project opened, the song shared): no way back here. */
    fun settled() {
        HomeHeight.settled(page = back)
        back = false
    }

    /** Pad Live opened from it on [song], its own project: the only one whose way back finds the home's height. */
    fun settledOnPadLive(song: String) {
        settled()
        HomeHeight.song = song
    }

    /** [song] opens (the screens rebuilt on it): [settled]; any other than Pad Live's own, the home is at its top again. */
    fun settledOn(song: String, context: Context) {
        HomeHeight.opened(song, LaunchPrefs(context))
        settled()
    }

    companion object {
        val Saver = listSaver<LaunchGate, Boolean>(save = { listOf(it.open, it.back) }, restore = { LaunchGate(it[0], it[1]) })
    }
}

/** The chooser of this screen; closed at a first launch (the welcome is its choice). */
@Composable
fun rememberLaunchGate(firstLaunch: Boolean): LaunchGate =
    rememberSaveable(saver = LaunchGate.Saver, key = "launch_gate") { LaunchGate(open = !firstLaunch && LaunchRule.askAtStartForTest) }

/** What « Continuer » shows of the last project: its name, style, length and last edit. */
data class LaunchUi(
    val name: String,
    val style: String? = null,
    val length: String? = null,
    val edited: String? = null,
    val simple: Boolean = false,
    val missionsActive: Boolean = false,
    /** Lot 1: false with no project at all (the last one deleted): no « Continuer ». */
    val hasProject: Boolean = true,
    /** Lot ACCUEIL-1, SEA-76: a tutorial under way, offered as « Reprendre le tuto » with its chapter; null: none. */
    val tuto: LaunchTuto? = null,
)

/** A tutorial under way as the home offers it: in [projectId], at [chapter] (from 1) of [chapters], titled [title]. */
data class LaunchTuto(val projectId: String, val chapter: Int, val chapters: Int, val title: String)

/**
 * SEA-76: the course to offer on the home among [underWay] (most recent first), the [current] project's first, at
 * its first chapter with a step left (Pro's listening steps aside, as [com.pocketstudio.app.tuto.TutoResume.finished]).
 */
fun launchTuto(underWay: List<com.pocketstudio.app.tuto.TutoResume.UnderWay>, current: String): LaunchTuto? {
    val u = underWay.firstOrNull { it.projectId == current } ?: underWay.firstOrNull() ?: return null
    val pr = u.progress
    val chapters = com.pocketstudio.model.tuto.TutoCourse.of(pr.style)?.chaptersFor(pr.level).orEmpty()
    val at = chapters.indexOfFirst { c ->
        c.steps.any { st -> st.id !in pr.done && !(pr.level == com.pocketstudio.model.tuto.TutoLevel.Pro && st.listening) }
    }
    if (at < 0) return null
    return LaunchTuto(u.projectId, at + 1, chapters.size, chapters[at].titleFor(pr.level))
}

/** [p] as « Continuer » shows it; [info]: its entry in the projects' list (its last save), when read. */
fun launchUi(p: Project, info: ProjectInfo?, now: Long, simple: Boolean, missionsActive: Boolean): LaunchUi {
    val style = (p.style ?: com.pocketstudio.app.library.styleOfProject(p.name))?.let(StarterWizard::style)
    // n° 23: the same length as « Mes projets » and the studio (SongLength).
    val length = com.pocketstudio.app.ui.lengthWords(com.pocketstudio.model.SongLength.of(p))
    return LaunchUi(
        name = DefaultNames.shown(p.name),
        style = style?.let { tr(it.name) },
        length = length,
        // Audit ultra round 2 (n° 15, seat B d: « aucun mot sauvegardé » coming back here): the last save, said as one.
        edited = info?.takeIf { it.modified > 0 }?.let { tr("Sauvegardé %s", whenText(it.modified, now)) },
        simple = simple,
        missionsActive = missionsActive,
    )
}


/**
 * « Que veux-tu faire ? » wired to the app: remembers when the app is left and asks again at
 * [gate] when it comes back after a long time away ([LaunchRule]). Kept apart from the screen
 * ([LaunchChooser]): it lives as long as the app's screen, whatever is shown.
 */
@Composable
internal fun LaunchWatch(gate: LaunchGate, vm: com.pocketstudio.app.rhythm.RhythmViewModel) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = androidx.compose.runtime.remember { LaunchPrefs(context) }
    androidx.lifecycle.compose.LifecycleEventEffect(androidx.lifecycle.Lifecycle.Event.ON_STOP) { prefs.leftAt = System.currentTimeMillis() }
    androidx.lifecycle.compose.LifecycleEventEffect(androidx.lifecycle.Lifecycle.Event.ON_START) {
        val busy = vm.transport.value.playing || vm.recording.value || vm.audioRecording.value != null
        if (com.pocketstudio.app.settings.SettingsStore.state.value.guideSeen && LaunchRule.askAgain(prefs.leftAt, System.currentTimeMillis(), busy)) gate.ask()
    }
}

/** Whether [project] is a « Mon premier morceau » with cards left to decide, as the Guide reads them ([guideUi]). */
private fun firstSongGoesOn(project: com.pocketstudio.model.Project, guideUi: com.pocketstudio.app.guide.GuideUi): Boolean =
    com.pocketstudio.model.guide.GuideStart.firstSongUnderWay(project) { id ->
        // A card that does not apply to this song (no style: no « Change un son ») counts as settled.
        if (guideUi.loading) project.guide.statusOf(id).settled else guideUi.cards[id]?.status?.settled ?: true
    }

/** C18T-56, V1-050: « Reprendre Mon premier morceau » goes on in the open song; false: it begins one. */
internal fun firstSongGoesOn(vm: com.pocketstudio.app.rhythm.RhythmViewModel): Boolean = firstSongGoesOn(vm.project.value, vm.guide.ui.value)

/**
 * The screen itself while [show], drawn in the app's own window over the studio (see [LaunchChoice]
 * with inline): it is already there under the opening's logo, which then simply fades off it.
 */
@Composable
internal fun LaunchChooser(
    vm: com.pocketstudio.app.rhythm.RhythmViewModel, projectsVm: com.pocketstudio.app.projects.ProjectsViewModel,
    show: Boolean, simple: Boolean, actions: LaunchActions,
    hasProject: Boolean = true,
) {
    if (!show) return
    val project by vm.project.collectAsStateWithLifecycle()
    val list by projectsVm.state.collectAsStateWithLifecycle()
    // Its last save, for « modifié il y a 2 h ».
    androidx.compose.runtime.LaunchedEffect(Unit) { projectsVm.refresh() }
    // Lot F07, DIALOG-47: the project « Continuer » shows « Sauvegardé » stays in « Mes projets », even the first one.
    androidx.compose.runtime.LaunchedEffect(vm.projectId, hasProject) { if (hasProject) projectsVm.keepStarter(vm.projectId) }
    val now = androidx.compose.runtime.remember { System.currentTimeMillis() }
    // « Reprendre Mon premier morceau » while its cards are not all decided (the Guide's reading of them, G5 review).
    val guideUi by vm.guide.ui.collectAsStateWithLifecycle()
    val firstSong = firstSongGoesOn(project, guideUi)
    // Lot F24, DIALOG-30: « Continuer » says this project's own mode; a mode chosen for a new song then given up
    // (the global one) is the next song's, not this one's.
    val context = androidx.compose.ui.platform.LocalContext.current
    val projectSimple = com.pocketstudio.app.settings.ProjectModes.of(context, vm.projectId) ?: simple
    // Lot ACCUEIL-1, SEA-76: a tutorial under way in one of the projects, offered with its chapter.
    val tuto = androidx.compose.runtime.remember(list.projects, vm.projectId) {
        val store = com.pocketstudio.app.tuto.PrefsTutoStore(context)
        launchTuto(com.pocketstudio.app.tuto.TutoResume.underWay(list.projects, store::load), vm.projectId)
    }
    LaunchChoice(true, launchUi(project, list.projects.firstOrNull { it.id == vm.projectId }, now, projectSimple, firstSong).copy(hasProject = hasProject, tuto = tuto), actions, inline = true)
}

/** The choices; nothing in the project changes nor plays until one is made. */
class LaunchActions(
    /** « Continuer »: the last project, as it was left (also the system's Retour). */
    val resume: () -> Unit = {},
    /** « Nouveau morceau »: a style in one touch, the assistant, a demo or an empty project. */
    val newSong: () -> Unit = {},
    val projects: () -> Unit = {},
    /** Lot 2: « Remixer une chanson »: the Remix (a song split into drums, bass, voice and the rest). */
    val remix: () -> Unit = {},
    /** Pad Live (n° 25): the pads ready to play, in the « Live » project created or resumed. */
    val padLive: () -> Unit = {},
    /** Audit ultra round 2, zone 1, n° 3: « Défis » (the stars): Pad Live opened on its challenges. */
    val challenges: () -> Unit = {},
    val missions: () -> Unit = {},
    /** Audit ultra round 2, n° 21 (seat B b, a guitarist): « Enregistrer ma voix ou ma guitare » (null: not offered, no project). */
    val voice: (() -> Unit)? = null,
    /**
     * Audit ultra round 2 (n° 16, seat A c, a child who does not read: « la carte chapeau vert a disparu »): « J'apprends »,
     * the welcome's green hat, here too (null: not offered).
     */
    val learn: (() -> Unit)? = null,
    /**
     * The system's Retour on this screen. Owner (2026-10-29): the project, then this home screen,
     * then out of the app; null: « Continuer » (a screen shown on its own, the tests of gestures).
     */
    val back: (() -> Unit)? = null,
    /**
     * Lot F07, SEA-28: « Écouter une démo », here too once a project exists (it was only on the first launch's page).
     * Null: « Nouveau morceau » opened on its demos (see [com.pocketstudio.app.projects.DemoShortcut]).
     */
    val demo: (() -> Unit)? = null,
    /**
     * Lot ACCUEIL-1, SEA-76: « Reprendre le tuto », the tutorial under way taken up in its project (its id). Null:
     * [learn], where the course under way is taken up where it was left.
     */
    // Fresh review (lot ACCUEIL-1): AppRoot does not wire this yet, so the card falls back to
    // [learn]; opening the course of that project directly needs AppRoot (outside this lot).
    val resumeTuto: ((String) -> Unit)? = null,
)

/**
 * « Que veux-tu faire ? » over the whole screen while [show]. [inline]: drawn in the app's own
 * window, over the studio (owner, 2026-10-29: as a window of its own it came a moment after the
 * opening's logo, the last screen of the project and a flash showing in between); otherwise a
 * window above everything.
 */
@Composable
fun LaunchChoice(show: Boolean, ui: LaunchUi, actions: LaunchActions, inline: Boolean = false) {
    if (!show) return
    val back = actions.back ?: actions.resume
    if (inline) {
        androidx.activity.compose.BackHandler(onBack = back)
        // Takes every touch (the studio under it never gets one); clear of the status and navigation bars.
        Surface(color = Neon.Background, modifier = Modifier.fillMaxSize().testTag("launch_page")) {
            Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) { LaunchScreen(ui, actions) }
        }
        return
    }
    ScaledDialog(
        onDismissRequest = back,
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false),
    ) {
        // Lot F07, SEA-75: clear of the navigation bar here too (its last card was drawn under it).
        Surface(color = Neon.Background, modifier = Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) { LaunchScreen(ui, actions) }
        }
    }
}

/**
 * Lot REP-ACCUEIL, T17-23: the height the home was left at, for « Retour » from the page it opened (Remix, Pad Live, a
 * new song). Asked for again any other way, the home opens at its top. S-accueil-2: Pad Live opens its own project, so
 * its way back is a home asked for again: the height is kept for it; written down too ([LaunchPrefs.homeHeight]), for
 * Android may end the app meanwhile.
 */
internal object HomeHeight {
    private var height = 0
    private var leaving = false
    private var wanted = false

    /** The home closed for a page that changes project (Pad Live): asked for again, it is this return. */
    private var kept = false

    /** Whether the home was left in this process: [height] says it; else only what was written down does. */
    private var known = false

    /** The home closes: [comeBack] when « Retour » leads back to it. */
    fun leaving(comeBack: Boolean) { height = 0; leaving = comeBack; wanted = false; kept = false; known = true; song = null; shown = false }

    /** Pad Live's own project, the height being kept for the return from it; null: none (a new process does not know it). */
    var song: String? = null

    /** The home is on screen, no choice made yet. */
    private var shown = false

    /**
     * The home's scroll, kept in the screen's saved state only while it is the screen shown: a choice made, the project it
     * opens may rebuild the screens before the home has left them, and its old height came back at a later home.
     */
    val Scroll = androidx.compose.runtime.saveable.Saver<androidx.compose.foundation.ScrollState, Int>(
        save = { if (shown) it.value else null }, restore = { shown = true; androidx.compose.foundation.ScrollState(it) },
    )

    /**
     * S-accueil-2: another project than Pad Live's opens, wherever it was asked: no height left, here nor
     * written down. Kept when the home was asked for again ([wanted]) or shows already, no choice made
     * there ([shown]): it is the song of before, opened again under it.
     */
    fun opened(id: String, prefs: LaunchPrefs) {
        if (id == song || wanted || shown) return
        leaving(false)
        prefs.homeHeight = 0
    }

    /** Where the height was written down, to forget it there too. */
    private var written: LaunchPrefs? = null

    /**
     * Settled while the home still shows: the page it opens changes project ([LaunchGate.settled] right after
     * [LaunchGate.choose]). Settled from the [page] it opened (a song of « Mes projets »): no return, no height left.
     */
    fun settled(page: Boolean) {
        if (leaving) { kept = true; return }
        if (!page) return
        leaving(false)
        written?.homeHeight = 0
    }

    /** The home left the screen, scrolled to [at]. */
    fun left(at: Int, prefs: LaunchPrefs) {
        shown = false
        if (leaving) height = at
        leaving = false
        written = prefs
        if (known) prefs.homeHeight = height
    }

    fun returned() { leaving = false; wanted = true }

    /** Asked for again: a return from Pad Live only, or from what was open when Android ended the app. */
    fun asked() { if (kept || !known) returned() else leaving(false) }

    /** The height to open at, once. */
    fun take(prefs: LaunchPrefs): Int = when {
        !wanted -> 0
        known -> height
        else -> prefs.homeHeight
    }.also { wanted = false; kept = false; shown = true }
}

/** Whether [name] says [word] already, as a whole word. */
private fun saysWord(name: String, word: String): Boolean =
    Regex("(?<![\\p{L}\\p{N}])" + Regex.escape(word) + "(?![\\p{L}\\p{N}])", RegexOption.IGNORE_CASE).containsMatchIn(name)

/**
 * The screen: « Continuer » first and biggest (one touch), then « Nouveau morceau » and « Mes
 * projets », then the Remix, then the missions, smaller. The mode is no longer here (owner,
 * 2026-10-29): each project has its own, chosen when it starts and shown in its top bar. Side by side when the screen is wide and low
 * (a phone or a tablet lying down), one under the other otherwise.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LaunchScreen(ui: LaunchUi, actions: LaunchActions) {
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val wide = maxWidth >= 680.dp && maxWidth > maxHeight
        val screenHeight = maxHeight
        // Rule 17 (hands-on audit G9; Benjamin, 2026-11-06: « la carte suivante est coupée en bas mais rien ne le signale »).
        // T17-23: « Retour » from a page opened here shows the home where it was left.
        val context = androidx.compose.ui.platform.LocalContext.current
        val prefs = androidx.compose.runtime.remember { LaunchPrefs(context) }
        val scroll = rememberSaveable(saver = HomeHeight.Scroll) { androidx.compose.foundation.ScrollState(HomeHeight.take(prefs)) }
        androidx.compose.runtime.DisposableEffect(scroll) { onDispose { HomeHeight.left(scroll.value, prefs) } }
        val hint = com.pocketstudio.ui.rememberScrollHint(scroll)
        com.pocketstudio.ui.ReadingWidth(maxWidth = if (wide) 960.dp else 600.dp) {
          com.pocketstudio.ui.ScrollHintBox(hint, Modifier.fillMaxSize()) {
            Column(
                Modifier.fillMaxSize().verticalScroll(hint.scroll)
                    // Lying down, in the middle of the screen when it has room (a tablet); on top otherwise.
                    .heightIn(min = if (wide) screenHeight else 0.dp)
                    .padding(horizontal = 20.dp, vertical = if (wide) 16.dp else 28.dp).testTag("launch"),
                verticalArrangement = Arrangement.spacedBy(if (wide) 12.dp else 16.dp, if (wide) Alignment.CenterVertically else Alignment.Top),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BenStudioMark(40.dp, glow = false)
                        BenStudioWordmark(sizeSp = 18)
                    }
                    Text(tr("Que veux-tu faire ?"), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                }
                if (!ui.hasProject) {
                    // No project left (lot 1): nothing to continue, a new song first.
                    Text(tr("Aucun morceau pour l'instant : commence le premier."), style = MaterialTheme.typography.bodyLarge,
                        color = Neon.TextSecondary, modifier = Modifier.testTag("launch_no_project"))
                    OtherChoices(actions, hint, ui.tuto)
                } else if (wide) {
                    // Tour 11, G-2: the big card no longer stretches to the cards beside it (its words were centred far
                    // below the screen, an empty card lying down): as tall as its words, on top, beside the first cards.
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.Top) {
                        ContinueCard(ui, actions.resume, Modifier.weight(1.15f).heightIn(min = 172.dp).scrollHintItem(hint))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) { OtherChoices(actions, hint, ui.tuto) }
                    }
                } else {
                    ContinueCard(ui, actions.resume, Modifier.fillMaxWidth().scrollHintItem(hint))
                    OtherChoices(actions, hint, ui.tuto)
                }
                // Lot F07, SEA-28: the demo stays one touch away once a project exists (the first launch's « Écouter une
                // démo »), a link beside the Guide's so the home keeps its cards. Without its own action: « Nouveau
                // morceau » opened on its demos.
                FlowRow(Modifier.fillMaxWidth().scrollHintItem(hint), horizontalArrangement = Arrangement.Center) {
                    TextButton(onClick = actions.missions, modifier = Modifier.heightIn(min = 48.dp).testTag("launch_missions")) {
                        Icon(Icons.Filled.Flag, contentDescription = null, tint = Neon.Cyan, modifier = Modifier.padding(end = 6.dp).size(20.dp))
                        Text(if (ui.missionsActive) tr("Reprendre Mon premier morceau") else tr("Mon premier morceau, avec le Guide"), color = Neon.TextPrimary)
                    }
                    TextButton(
                        onClick = actions.demo ?: { com.pocketstudio.app.projects.DemoShortcut.ask(); actions.newSong() },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("launch_demo"),
                    ) {
                        Icon(Icons.Filled.Headphones, contentDescription = null, tint = Neon.Cyan, modifier = Modifier.padding(end = 6.dp).size(20.dp))
                        Text(tr("Écouter une démo"), color = Neon.TextPrimary)
                    }
                }
            }
          }
        }
    }
}

/** « Continuer »: the last project's name, its style, its length and when it was last changed. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ContinueCard(ui: LaunchUi, onClick: () -> Unit, modifier: Modifier) {
    val shape = RoundedCornerShape(18.dp)
    val color = Neon.Cyan
    Row(
        modifier.heightIn(min = 120.dp).showcasePanel(shape, accent = color, edge = 2.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(18.dp)
            .testTag("launch_continue"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            // REV-248 (L35): a row that wraps, so a large font puts the mode under « Continuer » rather than splitting it.
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                Text(tr("Continuer"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color)
                // The project's own mode (owner, 2026-10-29), said quietly.
                Text(
                    com.pocketstudio.app.ui.modeName(ui.simple), style = MaterialTheme.typography.labelMedium, color = Neon.TextSecondary,
                    modifier = Modifier.clip(RoundedCornerShape(50)).border(1.dp, Neon.Outline, RoundedCornerShape(50))
                        .padding(horizontal = 8.dp, vertical = 2.dp).testTag("launch_mode_of_project"),
                )
            }
            Text(
                ui.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Neon.TextPrimary,
                // Lot F07, SEA-75: the whole name (two lines cut a long one, in Turkish « … »).
                modifier = Modifier.testTag("launch_name"),
            )
            // T17-153: « Techno 2 » already says its style.
            listOfNotNull(ui.style?.takeUnless { saysWord(ui.name, it) }, ui.length).takeIf { it.isNotEmpty() }?.let {
                Text(it.joinToString(" · "), style = MaterialTheme.typography.bodyLarge, color = Neon.TextPrimary.copy(alpha = 0.85f), modifier = Modifier.testTag("launch_details"))
            }
            ui.edited?.let {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = Neon.Acid, modifier = Modifier.size(18.dp))
                    Text(it, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Neon.Acid, modifier = Modifier.padding(start = 4.dp).testTag("launch_edited"))
                }
            }
        }
        IconMedallion(Icons.AutoMirrored.Filled.ArrowForward, color, 56.dp, 30.dp, filled = true)
    }
}

/** The choices under « Continuer », each one counted by the list's « ↓ n autres » ([hint]). */
@Composable
private fun OtherChoices(actions: LaunchActions, hint: com.pocketstudio.ui.ScrollHintState, tuto: LaunchTuto? = null) {
    @Composable fun Counted(card: @Composable () -> Unit) = Box(Modifier.scrollHintItem(hint)) { card() }
    // Lot ACCUEIL-1, SEA-76: the tutorial under way, by its chapter, first: on a phone it sat under
    // seven cards, out of sight (V1-236: « la carte pour le reprendre est visible sans défiler »).
    val resume = tuto?.let { t -> actions.resumeTuto?.let { r -> { r(t.projectId) } } ?: actions.learn }
    if (tuto != null && resume != null) {
        Counted {
            Choice(
                Icons.Filled.School, tr("Reprendre le tuto"),
                tr("Chapitre %1\$d/%2\$d · %3\$s", tuto.chapter, tuto.chapters, com.pocketstudio.app.tuto.tutoText(tuto.title)),
                Neon.Acid, resume, "launch_tuto_resume",
            )
        }
    }
    Counted {
        Choice(
            Icons.Filled.AutoAwesome, tr("Nouveau morceau"), tr("Un style en une touche, ou « Fais-moi un morceau »."),
            Neon.Cyan, { com.pocketstudio.app.projects.DemoShortcut.plain(); actions.newSong() }, "launch_new",
        )
    }
    Counted {
        Choice(
            Icons.Filled.FolderOpen, tr("Mes projets"), tr("Ouvrir un autre morceau, le copier ou le renommer."),
            Neon.Cyan, actions.projects, "launch_projects",  // Tour 11, mo3: orange, no third accent (DESIGN rule 15)
        )
    }
    // Benjamin (2026-10-24, then 2026-10-29): the Remix « mis en avant », one touch from here, a
    // showcase card of its own for those who come for it.
    // SEA-18: a separation running shows how far it is, right over the Remix's card; a touch opens its page.
    com.pocketstudio.app.remix.SeparationJob.state.collectAsState().value.let { job ->
        if (com.pocketstudio.app.remix.SeparationProgressLink.line(job) != null) Counted { com.pocketstudio.app.remix.SeparationProgressLink.Show() }
        // V1-105: once done, it says the song is ready, at the same place, until it is opened.
        com.pocketstudio.app.remix.SeparationProgressLink.ready(job)?.let { done -> Counted { com.pocketstudio.app.remix.SeparationProgressLink.Ready(done) } }
    }
    Counted { RemixCard(actions.remix) }
    // Benjamin (n° 25, 2026-11-01): « Pad Live » right under the Remix, like an app of its own.
    Counted { PadLiveCard(actions.padLive) }
    // Audit ultra round 2, zone 1, n° 3 (a child of 6 who cannot read looked for « une étoile ou un jeu »).
    Counted { ChallengeCard(actions.challenges) }
    // Round 2 integration: after the Remix and Pad Live (Benjamin's « mis en avant », one touch on a 360 × 780 phone,
    // RemixFindableTest), the voice and « J'apprends » below them.
    // Audit ultra round 2, n° 21 (seat B b: « rien sur l'accueil pour enregistrer ma voix ou ma guitare »).
    actions.voice?.let { voice ->
        Counted {
            Choice(
                Icons.Filled.Mic, tr("Enregistrer ma voix ou ma guitare"), tr("Le micro enregistre par-dessus ta musique, pile en rythme."),
                Neon.Cyan, voice, "launch_voice",
            )
        }
    }
    actions.learn?.let { learn ->
        Counted {
            Choice(
                Icons.Filled.School, tr("J'apprends"), tr("Tu fais tout le morceau toi-même, étape par étape : je t'explique et je vérifie."),
                Neon.Acid, learn, "launch_learn",
            )
        }
    }
}

/**
 * Audit ultra round 2, zone 1, n° 3: « Défis », a picture before any word (three gold stars, the game's own
 * reward): Pad Live opens on its challenges (listen to a rhythm, play it back, win stars). For a child who
 * cannot read, the stars say « a game » where the words cannot.
 */
@Composable
internal fun ChallengeCard(onClick: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    val said = tr("Défis : écoute un rythme, refais-le sur les pads, gagne des étoiles.")
    Row(
        Modifier.fillMaxWidth().heightIn(min = 88.dp).showcasePanel(shape, accent = Neon.Cyan, edge = 1.5.dp, wash = 0.12f)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = said }
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("launch_challenges"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Lot 6, U10 (seat E a #47): the same round 48 dp medallion as its neighbours (it was a 56 dp square: its text 8 dp off).
        StarsMedallion(48.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(tr("Défis"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Neon.TextPrimary)
            Text(
                tr("Écoute un rythme, refais-le sur les pads : gagne des étoiles."),
                style = MaterialTheme.typography.bodyMedium, color = Neon.TextSecondary,
            )
        }
        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Neon.Cyan, modifier = Modifier.testTag("launch_challenges_arrow"))
    }
}

/** Three stars (Tour 11, mo3: in the accent orange, no yellow), the middle one big, on a dark round medallion (as [IconMedallion]): the challenges' picture. */
@Composable
internal fun StarsMedallion(size: androidx.compose.ui.unit.Dp) {
    Box(
        Modifier.size(size).clip(androidx.compose.foundation.shape.CircleShape)
            .background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(Color(0xFF3A2A06), Color(0xFF241A04)))),
        contentAlignment = Alignment.Center,
    ) {
        // The small stars inside the circle (at its square's corners they were cut).
        Icon(androidx.compose.material.icons.Icons.Filled.Star, contentDescription = null, tint = Neon.Cyan, modifier = Modifier.size(size * 0.56f))
        Icon(androidx.compose.material.icons.Icons.Filled.Star, contentDescription = null, tint = Neon.Cyan,
            modifier = Modifier.align(Alignment.TopStart).padding(start = size * 0.14f, top = size * 0.14f).size(size * 0.24f))
        Icon(androidx.compose.material.icons.Icons.Filled.Star, contentDescription = null, tint = Neon.Cyan,
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = size * 0.14f, bottom = size * 0.14f).size(size * 0.24f))
    }
}

/** The stars' gold (the challenges' stars, their card and Pad Live's « Défi » button). */
internal val STAR_GOLD = Color(0xFFFFC83D)

/**
 * « Pad Live · NOUVEAU »: the pads ready to play, in the mockup's orange (docs/maquettes/padlive-trois.png),
 * a small grid of pads as its picture. One touch: Pad Live opens and its first hit sounds.
 */
@Composable
internal fun PadLiveCard(onClick: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    val color = Neon.Cyan  // Tour 11, mo3: the accent orange (was its own orange, a near twin)
    Row(
        Modifier.fillMaxWidth().heightIn(min = 88.dp).showcasePanel(shape, accent = color, edge = 1.5.dp, wash = 0.14f)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("launch_padlive"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            // Lot 6, U10: round, as every medallion of the screen.
            Modifier.size(48.dp).clip(androidx.compose.foundation.shape.CircleShape)
                .background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(Color(0xFFFFA24A), Color(0xFFFF6A3D)))),
            contentAlignment = Alignment.Center,
        ) {
            androidx.compose.foundation.Canvas(Modifier.size(22.dp)) {
                val cell = size.width / 4f
                for (r in 0 until 4) for (c in 0 until 4) {
                    drawRoundRect(
                        Color(0xFF2A1408), androidx.compose.ui.geometry.Offset(c * cell + cell * 0.12f, r * cell + cell * 0.12f),
                        androidx.compose.ui.geometry.Size(cell * 0.76f, cell * 0.76f), androidx.compose.ui.geometry.CornerRadius(cell * 0.2f),
                    )
                }
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(tr("Pad Live"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Neon.TextPrimary)
                Text(
                    tr("NOUVEAU"), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFF2A1408),
                    modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(color).padding(horizontal = 6.dp, vertical = 1.dp),
                )
            }
            Text(
                tr("Des pads prêts à jouer, tes sons, des effets live. Ça sonne tout de suite."),
                style = MaterialTheme.typography.bodyMedium, color = Neon.TextSecondary,
            )
        }
        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = color, modifier = Modifier.testTag("launch_padlive_arrow"))
    }
}

/**
 * « Remix »: the separation of a song's tracks, a showcase card in the Remix's violet, four
 * stacked waves as its picture (the four tracks it gives).
 */
@Composable
private fun RemixCard(onClick: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    val color = Neon.Cyan  // Tour 11, mo3: orange, no violet (DESIGN rule 15)
    Row(
        Modifier.fillMaxWidth().heightIn(min = 88.dp).showcasePanel(shape, accent = color, edge = 1.5.dp, wash = 0.16f)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("launch_remix"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        StemsMedallion(color, 48.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(tr("Remix"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Neon.TextPrimary)
            Text(
                tr("Séparation des pistes : batterie, basse, voix et le reste."),
                style = MaterialTheme.typography.bodyMedium, color = Neon.TextSecondary,
            )
        }
        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = color, modifier = Modifier.testTag("launch_remix_arrow"))
    }
}

/** A round medallion (as [IconMedallion]) holding four small waves stacked: a song's four tracks. */
@Composable
private fun StemsMedallion(color: Color, size: androidx.compose.ui.unit.Dp) {
    Box(
        Modifier.size(size).clip(androidx.compose.foundation.shape.CircleShape)
            .background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(color.copy(alpha = 0.28f), color.copy(alpha = 0.13f))))
            .border(1.dp, androidx.compose.ui.graphics.Brush.verticalGradient(listOf(color.copy(alpha = 0.6f), color.copy(alpha = 0.12f))), androidx.compose.foundation.shape.CircleShape),
    ) {
        androidx.compose.foundation.Canvas(Modifier.fillMaxSize().padding(size * 0.22f)) {
            val rows = 4
            val gap = this.size.height / rows
            val amps = floatArrayOf(0.9f, 0.55f, 0.75f, 0.4f)
            for (r in 0 until rows) {
                val mid = gap * (r + 0.5f)
                val path = androidx.compose.ui.graphics.Path()
                val n = 14
                for (i in 0..n) {
                    val x = this.size.width * i / n
                    val y = mid + gap * 0.38f * amps[r] * kotlin.math.sin(i * (1.1f + r * 0.45f)).toFloat()
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(
                    path, color.copy(alpha = 1f - r * 0.12f),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.8.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round),
                )
            }
        }
    }
}

/** A choice under « Continuer »: a round icon, a title and one line. */
@Composable
private fun Choice(icon: ImageVector, title: String, line: String, color: Color, onClick: () -> Unit, tag: String) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        // Tour 11, T11: 88 dp like the Remix, Pad Live and Défis cards around it (80: two shapes in one list).
        Modifier.fillMaxWidth().heightIn(min = 88.dp).showcasePanel(shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        IconMedallion(icon, color, 48.dp, 26.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Neon.TextPrimary)
            Text(line, style = MaterialTheme.typography.bodyMedium, color = Neon.TextSecondary)
        }
        // Audit stage 5: every card of the home ends with the same arrow (two had none: « is it a button? »).
        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = color, modifier = Modifier.testTag("${tag}_arrow"))
    }
}
