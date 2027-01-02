package com.pocketstudio.app.remix

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.rhythm.acidRootFor
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectInfo
import com.pocketstudio.model.Remix
import com.pocketstudio.model.Scale
import com.pocketstudio.model.StemMix
import com.pocketstudio.model.withRemixPlaced
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.ltrNumber
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.NeonCard
import com.pocketstudio.ui.ScaledAlertDialog
import kotlin.math.roundToInt

/*
 * The Remix from « Que veux-tu faire ? » (owner, 2026-10-29): a song is separated first, outside
 * any project, then it goes where the user says: a new song built on it (its tempo and key, its
 * parts playing), a new empty project that takes pieces of it, or a project already there.
 */

/** Where a song separated from the home screen goes. */
enum class RemixWay {
    /** « Faire un morceau à partir de cette chanson »: a new project at its tempo and key, the song playing along. */
    Build,

    /** « Dans un nouveau projet »: a new empty project; the song waits on its Remix page, silent, to take pieces from. */
    Source,
}

object RemixFromHome {
    /**
     * The new project for [set] made [way]: its name, tempo, key and the song in its Remix. [heard]:
     * the parts switched on while listening (step 5a: all four come in, the others muted).
     */
    fun projectFor(set: StemSet, way: RemixWay, heard: List<Boolean>? = null): Project {
        val info = set.info
        val remix = Remix(
            set.id, set.name, info.bpm, info.firstBeat, seconds = set.seconds,
            // A source: every part muted, nothing heard over what the user makes; its pieces still cut.
            stems = if (way == RemixWay.Source) List(Remix.STEMS) { StemMix(mute = true) } else Remix.stemsHeard(heard),
        )
        val key = info.root?.let { Harmony(it, if (info.minor) Scale.Minor else Scale.Major) }
        return when (way) {
            RemixWay.Build -> Project(
                name = set.name.trim().take(NAME_MAX).ifBlank { "Remix" },
                tempoBpm = if (info.bpm > 0) info.bpm else Project().tempoBpm,
                harmony = key ?: Project().harmony,
                // C18-remix-188: its empty 303 starts from the song's note, as when the song comes into an open project.
                acid = Project().acid.let { if (key == null) it else it.copy(root = acidRootFor(it.root, key)) },
                // Step 4e: the song set the tempo (« Revenir au tempo de Boys ») and follows it.
                remix = remix.copy(followTempo = info.bpm > 0),
                tempoLead = info.bpm.takeIf { it > 0 }?.let { com.pocketstudio.model.TempoLead(set.name, it).sanitized() },
            ).sanitized().withRemixPlaced()
            // « Un morceau vide »: nothing placed, now or when it is opened again (placed: the song's part is settled).
            RemixWay.Source -> Project(name = "Remix", remix = remix.copy(placed = true)).sanitized()
        }
    }

    private const val NAME_MAX = 40

    // --- A song for a project not open yet ----------------------------------------------------

    /** A song on its way to a project: its stems' folder and the parts heard while listening (null: all). */
    data class Waiting(val setId: String, val heard: List<Boolean>? = null)

    private val waiting = java.util.concurrent.ConcurrentHashMap<String, Waiting>()

    /** Song [setId] goes into project [projectId] once it is open (« Dans un projet existant »). */
    fun put(projectId: String, setId: String, heard: List<Boolean>? = null) {
        waiting[projectId] = Waiting(setId, heard)
    }

    /** The song waiting for [projectId], once. */
    fun take(projectId: String): Waiting? = waiting.remove(projectId)
}

/**
 * « Que faire de cette chanson ? »: the three ways, the recommended one first, each in one line;
 * « Dans un projet existant » opens the list of projects (the open one marked).
 */
@Composable
fun RemixDestinationDialog(
    set: StemSet,
    projects: List<ProjectInfo>,
    openId: String?,
    onWay: (RemixWay) -> Unit,
    onProject: (ProjectInfo) -> Unit,
    onDismiss: () -> Unit,
) {
    var picking by rememberSaveable(set.id) { mutableStateOf(false) }
    val (unreadable, readable) = projects.partition { it.unreadable }
    ScaledAlertDialog(
        onDismissRequest = { if (picking) picking = false else onDismiss() },
        modifier = Modifier.testTag("remix_dest"),
        title = { Text(if (picking) tr("Dans quel morceau ?") else tr("Que faire de « %s » ?", set.name)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!picking) {
                    val what = listOfNotNull(set.info.bpm.takeIf { it > 0 }?.let { "%.0f BPM".format(it) }, set.info.keyLabel).joinToString(", ")
                    // Chantier 10 (G16): one card in the accent, the recommended one; the others neutral (DESIGN §11).
                    // Lot F21, DIALOG-52: the recommended one last, right above « Annuler », in the thumb's reach.
                    Way(
                        Icons.Filled.AddCircle, tr("Dans un nouveau morceau"),
                        tr("Un morceau vide ; la chanson t'attend dans le Remix pour en prendre des passages."),
                        "remix_dest_new",
                    ) { onWay(RemixWay.Source) }
                    Way(
                        Icons.Filled.FolderOpen, tr("Dans un morceau existant"),
                        if (projects.isEmpty()) tr("Aucun morceau pour l'instant.")
                        else if (readable.isEmpty()) tr("Tes morceaux sont abîmés et ne s'ouvrent plus : la chanson ne peut pas y aller.")
                        else tr("Choisis lequel : la chanson arrive dans son Remix."),
                        "remix_dest_existing", enabled = readable.isNotEmpty(),
                    ) { picking = true }
                    Way(
                        Icons.Filled.AutoAwesome, tr("Faire un morceau à partir de cette chanson"),
                        if (what.isEmpty()) tr("Un nouveau morceau avec la chanson et ses pistes prêtes.")
                        else tr("Un nouveau morceau à son tempo et dans sa tonalité (%s), avec ses pistes prêtes.", what),
                        "remix_dest_build", recommended = true,
                    ) { onWay(RemixWay.Build) }
                } else {
                    readable.forEach { p ->
                        Way(
                            Icons.Filled.FolderOpen, com.pocketstudio.model.DefaultNames.shown(p.name),
                            listOfNotNull(
                                tr("morceau ouvert").takeIf { p.id == openId },
                                "%.0f BPM".format(p.tempoBpm),
                                // C18-remix-174: this very song is not replaced, and nothing of it is touched.
                                (if (p.name in set.usedBy) tr("joue déjà cette chanson") else tr("a déjà une chanson : elle sera remplacée")).takeIf { p.hasRemix },
                            ).joinToString(" · "),
                            "remix_dest_project_${p.id}",
                        ) { onProject(p) }
                    }
                    // Left out, never without a word: why the song cannot go there.
                    unreadable.forEach { p ->
                        Way(
                            Icons.Filled.FolderOpen, com.pocketstudio.model.DefaultNames.shown(p.name),
                            tr("Ce morceau est abîmé et ne s'ouvre plus : la chanson ne peut pas y aller."),
                            "remix_dest_project_${p.id}", enabled = false,
                        ) {}
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = { if (picking) picking = false else onDismiss() }, modifier = Modifier.testTag("remix_dest_back")) {
                if (picking) Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                Text(if (picking) " " + tr("Retour") else tr("Annuler"))
            }
        },
    )
}

/**
 * One way to go: a big touch target, its icon, a title and a line. The [recommended] one alone wears the accent
 * (its border, its icon, « Conseillé » above its title); the others are neutral.
 */
@Composable
private fun Way(icon: ImageVector, title: String, line: String, tag: String, enabled: Boolean = true, recommended: Boolean = false, onClick: () -> Unit) {
    val accent = if (recommended) Neon.Cyan else Neon.Outline
    NeonCard(
        accent = accent,
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable(enabled = enabled, onClick = onClick).testTag(tag),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.heightIn(min = 48.dp)) {
            Icon(icon, contentDescription = null, tint = if (!enabled) Neon.TextSecondary else if (recommended) Neon.Cyan else Neon.TextPrimary)
            Column(Modifier.weight(1f)) {
                if (recommended) Text(tr("Conseillé"), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Neon.Cyan)
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = if (enabled) Neon.TextPrimary else Neon.TextSecondary)
                if (line.isNotEmpty()) Text(line, style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.padding(top = 2.dp))
            }
        }
    }
}

/**
 * The Remix page of « Que veux-tu faire ? »: « ← Accueil », separate a song (or pick one already
 * separated), listen to its parts, then « Faire un morceau avec cette chanson » (or « Autres choix… »: where it goes). A song just
 * separated here asks at once.
 */
@Composable
fun RemixHomePage(
    vm: RemixViewModel,
    projects: List<ProjectInfo>,
    openId: String?,
    close: () -> Unit,
    pickSong: () -> Unit,
    downloadModel: () -> Unit,
    onWay: (StemSet, RemixWay) -> Unit,
    onProject: (StemSet, ProjectInfo) -> Unit,
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val sets by vm.sets.collectAsStateWithLifecycle()
    val modelInstalled by vm.modelInstalled.collectAsStateWithLifecycle()
    val preview by vm.preview.collectAsStateWithLifecycle()
    val memory by vm.memoryProblem.collectAsStateWithLifecycle()
    val memoryNever by vm.memoryNever.collectAsStateWithLifecycle()
    var asking by rememberSaveable { mutableStateOf<String?>(null) }
    var startedHere by rememberSaveable { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(Unit) { vm.refreshSets() }
    androidx.compose.runtime.LaunchedEffect(Unit) { vm.pollPreview() }
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { vm.stop() } }
    // A song separated from this page: where it goes is asked at once (never a dead end).
    androidx.compose.runtime.LaunchedEffect(state) {
        val done = state as? SeparationState.Done ?: return@LaunchedEffect
        SeparationProgressLink.seen(done)
        if (startedHere) {
            startedHere = false
            asking = done.set.id
        }
    }
    androidx.activity.compose.BackHandler(onBack = close)
    Column(Modifier.fillMaxSize().testTag("remix_home")) {
        Row(
            Modifier.fillMaxWidth().background(Neon.Surface).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = close, modifier = Modifier.heightIn(min = 48.dp).testTag("remix_home_back")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                Text(" " + tr("Retour"))
            }
            Text(tr("Remix"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Neon.Cyan)
        }
        RemixScreen(
            RemixUi(
                modelInstalled = modelInstalled, state = state, sets = sets, preview = preview,
                memoryProblem = memory, memoryNever = memoryNever, home = true,
            ),
            RemixActions(
                downloadModel = downloadModel,
                checkMemory = vm::checkMemory,
                pickSong = { startedHere = true; pickSong() },
                cancel = vm::cancel,
                dismiss = vm::dismiss,
                retry = { startedHere = true; vm.retry() },
                playAll = vm::playAll,
                toggleStem = vm::toggleStem,
                pause = vm::pause,
                delete = vm::delete,
                useSong = { set -> vm.pause(); asking = set.id },
                buildSong = { set -> vm.stop(); onWay(set, RemixWay.Build) },
            ),
        )
    }
    val set = asking?.let { id -> sets.firstOrNull { it.id == id } }
    if (set != null) {
        RemixDestinationDialog(
            set, projects, openId,
            onWay = { way -> asking = null; vm.stop(); onWay(set, way) },
            onProject = { p -> asking = null; vm.stop(); onProject(set, p) },
            onDismiss = { asking = null },
        )
    }
}

/**
 * SEA-18: a separation running, seen from the home and « Mon morceau »: its song and how far it is; a touch opens
 * the Remix page (as the notification does). Nothing when no separation runs.
 */
object SeparationProgressLink {
    private val PERCENT = Regex("""\p{Nd}+[ \u00a0]?[%٪]""")

    /** V2-235: in a right-to-left sentence « 1 % » keeps its order and its one line: isolated, its space never a line's end. */
    internal fun whole(text: String): String =
        if (I18n.lang.rtl) PERCENT.replace(text) { ltrNumber(it.value.replace(' ', '\u00a0')) } else text

    /** What the link says and its bar's fraction for [state]; null: nothing to show. */
    fun line(state: SeparationState): Pair<String, Float>? {
        fun pct(f: Float) = (f.coerceIn(0f, 1f) * 100).roundToInt()
        if (state is SeparationState.DownloadingModel) return tr("Téléchargement du modèle… %d %%", pct(state.progress)) to state.progress.coerceIn(0f, 1f)
        val f = SeparationBar.fraction(state) ?: return null
        val name = when (state) {
            is SeparationState.Decoding -> state.name
            is SeparationState.Separating -> state.name
            is SeparationState.Analysing -> state.name
            else -> return null
        }
        return tr("Séparation de « %1\$s » : %2\$d %%", name, pct(f)) to f
    }

    /**
     * The finished separation already opened (or seen on the Remix page): the home does not tell it again.
     * By identity: the same song separated again is news again, though its two ends are equal.
     */
    private var seen by mutableStateOf<SeparationState.Done?>(null, androidx.compose.runtime.referentialEqualityPolicy())

    internal fun seen(done: SeparationState.Done) {
        seen = done
    }

    /** V1-105: the song just separated, still on the phone and not opened yet; null: no news to tell on the home. */
    @Composable
    fun ready(state: SeparationState): SeparationState.Done? {
        val done = state as? SeparationState.Done ?: return null
        val there = androidx.compose.runtime.remember(done) { done.set.dir.isDirectory }
        return done.takeIf { there && it !== seen }
    }

    /** The home's news of a song that is ready; a touch opens it on the Remix page. */
    @Composable
    fun Ready(done: SeparationState.Done, modifier: Modifier = Modifier) {
        Link(tr("« %s » est prête : touche pour l'ouvrir.", done.set.name), null, "separation_ready", modifier) {
            seen(done)
            SeparationJob.requestOpen()
        }
    }

    @Composable
    fun Show(modifier: Modifier = Modifier) {
        val state by SeparationJob.state.collectAsStateWithLifecycle()
        val (text, fraction) = line(state) ?: return
        Link(whole(text), fraction, "separation_running", modifier, SeparationJob::requestOpen)
    }

    @Composable
    private fun Link(text: String, fraction: Float?, tag: String, modifier: Modifier, onClick: () -> Unit) {
        val shape = RoundedCornerShape(14.dp)
        Column(
            modifier.fillMaxWidth().heightIn(min = 56.dp).clip(shape).background(Neon.Surface)
                .clickable(role = androidx.compose.ui.semantics.Role.Button, onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .testTag(tag),
            verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = Neon.Cyan, modifier = Modifier.size(20.dp))
                Text(
                    text, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Neon.TextPrimary,
                    maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                )
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = tr("Ouvrir le Remix"), tint = Neon.Cyan)
            }
            if (fraction != null) androidx.compose.material3.LinearProgressIndicator(
                progress = { fraction }, modifier = Modifier.fillMaxWidth(), color = Neon.Cyan, trackColor = Neon.SurfaceHigh,
            )
        }
    }
}

/** A song whose place in the project is being asked (« Mettre Boys dans mon projet »): it, and the parts heard. */
typealias SongImport = Pair<StemSet, List<Boolean>?>

/**
 * The question « where does this song go? » of project [projectId], still asked when the app comes back from a kill
 * (C18-parcours-13): the song's folder and the parts heard are kept, the song is read again. Null: nothing asked.
 */
@androidx.compose.runtime.Composable
fun rememberSongImport(projectId: String): androidx.compose.runtime.MutableState<SongImport?> {
    val context = androidx.compose.ui.platform.LocalContext.current
    val kept = androidx.compose.runtime.saveable.rememberSaveable(key = "song_import") { androidx.compose.runtime.mutableStateOf(emptyList<String>()) }
    val asked = androidx.compose.runtime.remember(projectId) { KeptSongImport(projectId, kept) }
    androidx.compose.runtime.LaunchedEffect(asked) {
        val was = kept.value
        if (asked.value != null || was.size != 3) return@LaunchedEffect
        val set = if (was[0] != projectId) null else kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            StemStore.read(StemStore.dirFor(context, was[1]))
        }
        // Read on a worker, kept on the main thread; nothing else asked or answered meanwhile.
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
            if (asked.value == null && kept.value == was) asked.value = set?.let { it to KeptSongImport.heard(was[2]) }
        }
    }
    return asked
}

private class KeptSongImport(
    private val projectId: String, private val kept: androidx.compose.runtime.MutableState<List<String>>,
) : androidx.compose.runtime.MutableState<SongImport?> {
    private val shown = androidx.compose.runtime.mutableStateOf<SongImport?>(null)
    override var value: SongImport?
        get() = shown.value
        set(asked) {
            shown.value = asked
            kept.value = if (asked == null) emptyList() else listOf(projectId, asked.first.id, asked.second?.joinToString("") { if (it) "1" else "0" } ?: ALL)
        }
    override fun component1() = value
    override fun component2(): (SongImport?) -> Unit = { value = it }

    companion object {
        private const val ALL = "*"
        fun heard(text: String): List<Boolean>? = if (text == ALL) null else text.map { it == '1' }
    }
}
