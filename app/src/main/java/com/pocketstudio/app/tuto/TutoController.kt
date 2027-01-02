package com.pocketstudio.app.tuto

import android.content.Context
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.export.ShareSent
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.app.guide.GuideOpen
import com.pocketstudio.app.learn.LearnViewModel
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.Project
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.currentSceneContent
import com.pocketstudio.model.guide.GuideCardState
import com.pocketstudio.model.guide.GuideStatus
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.sceneLabel
import com.pocketstudio.model.switchScene
import com.pocketstudio.model.track
import com.pocketstudio.model.tuto.TutoChapter
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoExample
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoMemory
import com.pocketstudio.model.tuto.TutoNeed
import com.pocketstudio.model.tuto.TutoPlay
import com.pocketstudio.model.tuto.TutoSound
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoStep
import com.pocketstudio.model.tuto.TutoTarget
import kotlinx.coroutines.CoroutineDispatcher
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Where each project's tutorial is (its [TutoProgress]), kept across restarts. */
interface TutoStore {
    fun load(projectId: String): TutoProgress?
    fun save(projectId: String, progress: TutoProgress?)
}

/** The app's [TutoStore]: one entry per project in the app's preferences. */
class PrefsTutoStore(context: Context) : TutoStore {
    private val prefs = context.applicationContext.getSharedPreferences("tuto", Context.MODE_PRIVATE)
    override fun load(projectId: String) = TutoProgress.decode(prefs.getString(projectId, null))
    override fun save(projectId: String, progress: TutoProgress?) {
        prefs.edit().apply { if (progress == null) remove(projectId) else putString(projectId, progress.encode()) }.apply()
    }
}

/** C18T-N11: what « Suivant » said of a step left undone ([said], as it was said), and what its 303 line had to [fix], in bars of [perBar] steps. */
data class TutoSoon(val said: String, val fix: TutoChecks.AcidFix? = null, val perBar: Int = 16)

/**
 * Lot C18T-N11: what the 303's « Écris-moi une ligne » writes while the tutorial asks for a line not there yet (that
 * line, one « Annuler »); null: the button invents one, as everywhere else.
 */
object TutoAcidLine {
    var write by mutableStateOf<(() -> Unit)?>(null)

    /**
     * P-11, S-n11-4: the 303's step done, the button invents a line again: what goes round it ([TutoController.writeAgain]),
     * the user's own line said before it is replaced; null elsewhere.
     */
    var again by mutableStateOf<((() -> Unit) -> Unit)?>(null)

    /** The cells written that the line asked leaves silent ([TutoChecks.acidToEmpty]): crossed out, a touch empties them. */
    var erase by mutableStateOf<Set<Int>>(emptySet())
}

/** Tests: the player of the examples in place of the engine's (Robolectric has no engine). */
object TutoTestHooks {
    @androidx.annotation.VisibleForTesting
    var player: GuideListenPlayer? = null

    /** False: no offer to download the style's kit (a journey played offline, whatever the catalogue says). */
    @androidx.annotation.VisibleForTesting
    var kitOffer: Boolean = true

    /** The packs' state the kit offer reads instead of the library's (a catalogue without network). */
    @androidx.annotation.VisibleForTesting
    var packs: kotlinx.coroutines.flow.StateFlow<com.pocketstudio.app.library.PacksUi>? = null
}

/**
 * Tour 9, F039: a drum pad played by hand (Rythme's pads call [heard] with its lane). The tutorial shown
 * listens while it is on screen: « Écoute le kick seul » is heard by playing the kick pad.
 */
object TutoPadEar {
    @Volatile
    var heard: ((Int) -> Unit)? = null
}

/**
 * Where the tutorial sends the screen: the Guide's screen ([open], with its control lit by a short
 * pulsing ring when [spot], brought into view either way), the drum pad to show ([pad]), the notes
 * of track [notes] (its next dotted note brought into view), the tutorial's own key sheet
 * ([keySheet]), the effects box of mixer channel [effects] (its send [send] drawn dotted), the
 * sound settings of instrument track [settings] (not its ready-made sounds), the fader of mixer
 * channel [strip] (the Mode simple's « Mix » tab).
 */
data class TutoGo(
    val open: GuideOpen? = null, val pad: Int? = null, val notes: Int? = null, val keySheet: Boolean = false, val spot: Boolean = true,
    val effects: Int? = null, val send: Int? = null, val settings: Int? = null, val strip: Int? = null,
    /** The synth knobs ([com.pocketstudio.model.SynthPatch] indices) a "changed:synth:…" step names: each ringed in the settings. */
    val knobs: List<Int> = emptyList(),
    /** The drum grid's page (bar, from 0) to show with [pad] (« Je le fais » of the Montée's roll: its last bar). */
    val bar: Int? = null,
    /** REP-TUTO-6: the spot inside the [open] card the gesture is made on (the curve's graph), shown first when it is there. */
    val within: String? = null,
)

/** « Montre-moi » under way: the target appears ([SHOWING]), stays with its caption ([HOLDING]), then fades and is undone ([FADING]). */
enum class TutoDemoPhase { SHOWING, HOLDING, FADING }

/** The tutorial as shown: its chapters (for its level), where it is, what plays. */
data class TutoUi(
    val progress: TutoProgress,
    val chapters: List<TutoChapter>,
    val chapter: Int,
    val step: Int,
    /** The panel unfolded (folded: one line, the screen free to work on). Unfolded again at each new step. */
    val open: Boolean = true,
    /** « ▶ Écouter l'exemple » is being prepared or plays. */
    val preparing: Boolean = false,
    val playing: Boolean = false,
    val failed: Boolean = false,
    /** The step just ticked by its detector (« Bravo ! »): it stays shown until « Étape suivante ». */
    val bravo: Boolean = false,
    /** What the step needs first (its main button), null: nothing. */
    val need: TutoNeed? = null,
    /**
     * Tour 11 (seat Cc, « Passo 1/3 » kept): the step began with its button ([need]) before its work, two sets of words
     * under one step: the counter says which of the two (« · 1/2 », « · 2/2 »).
     */
    val firstPart: Boolean = false,
    /** [need] asks for a part that is there, empty (tour 8, seat d, V2): the panel does not say it is missing. */
    val partEmpty: Boolean = false,
    /** « Montre-moi » under way (null: none). */
    val demo: TutoDemoPhase? = null,
    /** P-65, S-tuto2-1: the song was touched outside the panel while « Montre-moi » shows: its caption says it still plays. */
    val demoTouched: Boolean = false,
    /** While it fades: the cells it had lit on a pad (pad, steps) and how much they still show (1 → 0). */
    val demoCells: Pair<Int, Set<Int>>? = null,
    val fade: Float = 0f,
    /**
     * n° 20: the gesture « Montre-moi » is making (counted from 1, 0: none yet), and the cell of the
     * pad it touches when it is one (null: the step's control as a whole, a key, a knob).
     */
    val gesture: Int = 0,
    val gestureCell: Int? = null,
    /** n° 20: the gesture slides (a knob, a fader: [dragOf]), null: a touch. */
    val gestureDrag: TutoDrag? = null,
    /**
     * Testers (lot « tuto 4 »): « Suivant » past the last step with steps still to do: the panel says
     * which ones (one touch goes there) instead of going back to the first of them without a word.
     */
    val atEnd: Boolean = false,
    /** What the step's main button just made, in words (« Créer la partie Intro »: what it took out). */
    val made: String? = null,
    /** Lot REP-FILTRE: the [made] line that only reports (« Posé : … », « Exemple passé sans l'écouter. »): said after the step's words, never in their place. */
    val reported: String? = null,
    /** C18T-53, V1-199: the tempo « Montre-moi » has shown and left to set (its step's id), said until it is set; null: none. */
    val handed: String? = null,
    /** T14-TUTO-4, T14 N3: the loop cells (from 0) [made]'s [TutoController.SOFT_CELLS_LEFT] names, and the cells of a bar. */
    val softCells: List<Int> = emptyList(),
    val softPerBar: Int = 16,
    /** L29-TUTO-2, TUTOA-65: the loop cells (from 0) whose triplet [TutoController.ROLLS_LEFT] names (its rolls: [softCells]). */
    val tripletCells: List<Int> = emptyList(),
    /**
     * Tour 6 (N20): the step shown was ticked with no gesture since it was reached (the project already held what it
     * asks): the panel says « Déjà fait » rather than « Bravo » for a touch never made.
     */
    val already: Boolean = false,
    /**
     * Lot « tuto-flèches » (seats D a, H a): what the step's words leave unsaid about the project as it is (the tempo
     * step: a new project's own tempo, « 100 » under « House 122 BPM »); shown under them, null: nothing.
     */
    val note: String? = null,
    /** REP-TUTO-6: one of the step's knobs is turned, another is not: [note] (what is left) comes first on the folded line. */
    val noteFirst: Boolean = false,
    /** C18T-53, V1-263: the part too many at the song's start [note] speaks of (its label), named on the folded line too. */
    val tooMany: String? = null,
    /** C18T-53, V1-259: the song has no « Fin » part, no button makes one: the step's words end on the Intro played again. */
    val noEnding: Boolean = false,
    /**
     * Lot L28-TUTO-1, CMA-70 (seat, Mix: « 好了 现在轮到你 » and then nothing to touch): the step whose « Montre-moi » just
     * handed over; while it is still to do, its folded line keeps « Je le fais ».
     */
    val shown: String? = null,
    /** REP-TUTO-1, T12-12: [already], and it was the user's own work on the step (« Tu as déjà fait cette étape »), not what the song held. */
    val byUser: Boolean = false,
    /** C18T-N11: the warning [made] says when « Suivant » came too soon ([tooSoon]), whatever the language since. */
    val soon: TutoSoon? = null,
    /** T18-14, V2-159: the course is finished and a chapter of it was opened from « Chapitres »: its steps show, not the end's card. */
    val rereading: Boolean = false,
) {
    val current: TutoStep get() = chapters[chapter].steps[step]
    val total: Int get() = chapters.sumOf { it.steps.size }
    val doneCount: Int get() = chapters.sumOf { c -> c.steps.count { it.id in progress.done } }

    /** The steps still to do for the end, in order (in Pro, an example not listened to does not hold it back). */
    val left: List<TutoStep> get() = chapters.flatMap { it.steps }.filterNot(::settled)

    /** Tour 6 (T9): step [s] holds nothing back (done, or in Pro an example): one rule for the end, the « Bravo » and the chapters' list. */
    fun settled(s: TutoStep): Boolean = progress.settled(s, chapters.firstOrNull { s in it.steps })

    /** C18T-53, V1-255: what is said is « Suivant » touched too soon: its warning comes before the cells to touch. */
    val tooSoon: Boolean get() = made != null && made == soon?.said

    /** C18T-53, V1-255: what is said, that warning gone (the user is back on the step: its instruction shows again). */
    internal val saidOnStep: String? get() = made.takeUnless { tooSoon }

    /** C18T-53, V1-199: the tempo « Montre-moi » showed is still to set: said unless something newer is. */
    val tempoLeft: Boolean get() = handed == current.id && current.id !in progress.done && made == null && demo == null && !bravo

    /** Tour 6 (N23): every step of the chapter shown is settled ([settled]). */
    val chapterOver: Boolean get() = chapters[chapter].steps.all(::settled)

    /** N23: the chapter's « Bravo » shown before its last step (that one done before): « Chapitre suivant » goes to the next chapter. */
    // Every step after it done (a Pro example still to hear after it is not skipped: it stays the next step).
    val chapterEndEarly: Boolean get() = bravo && chapterOver && step < chapters[chapter].steps.lastIndex && chapter < chapters.lastIndex &&
        chapters[chapter].steps.drop(step + 1).all { it.id in progress.done }
    val finished: Boolean get() = left.isEmpty()

    /** The end's card is on the panel: past the last step, or a finished course opened (not one being read again). */
    val endShown: Boolean get() = atEnd || (finished && !rereading)

    /** Where step [s] is: (chapter, step) indices. */
    fun placeOf(s: TutoStep): Pair<Int, Int> = chapters.indexOfFirst { s in it.steps }.let { c -> c to (chapters.getOrNull(c)?.steps?.indexOf(s) ?: 0) }

    /** The drum pad the current step is about (its dotted cells are on it), null when none. */
    val pad: Int? get() = current.check.let { c ->
        when {
            c.startsWith("lane:") -> TutoChecks.laneOf(TutoChecks.argOf(c))
            c == "velocity:hat" -> TutoChecks.laneOf("hat")
            c.startsWith("triplet:") -> TutoChecks.laneOf(TutoChecks.argOf(c))
            // T14 N11: « la caisse claire en retard » (offset:snare:late) is on the snare's pad, not the one shown.
            c.startsWith("offset:") -> TutoChecks.laneOf(c.removePrefix("offset:").substringBefore(':'))
            c == "fill" || c == "gap" -> TutoChecks.laneOf("snare")
            c == "crash" -> TutoChecks.CRASH_LANE
            // Tour 6 (N6): a drum variation in a part (« ajoute quelques coups … dans le Drop 2 »): the pad its target names
            // first, else the open hat (the course's own example starts there).
            c.startsWith("changed:drums:") -> TutoChecks.laneOf(current.target.substringBefore(',').trim().ifEmpty { "open_hat" })
            else -> null
        }
    }
}

/**
 * « Tuto de A à Z » in a project ([projectId]'s entry of [store]): follows the project and ticks a
 * step whose detector holds ([TutoChecks.done]), staying on it until « Étape suivante » (owner,
 * 2026-10-28: never on by itself, time to hear the result); « Montre-moi » shows the target step by step
 * ([demoShow]: frames shown and heard, never saved nor undoable) then takes it away, the step left
 * to do; « Écouter l'exemple » rendered from the course's target ([render]: never the project)
 * and played by [player], a listening step ticked once enough of it really went out; « Je le fais »
 * and the step's main button ([fulfilNeed], one undo step through [edit]) sent to [goes].
 */
@OptIn(FlowPreview::class)
class TutoController(
    private val scope: CoroutineScope,
    private val projectId: String,
    private val project: StateFlow<Project>,
    private val edit: (Project.() -> Project) -> Unit,
    private val store: TutoStore,
    private val render: suspend (TutoExample) -> FloatArray?,
    private val player: GuideListenPlayer,
    private val pauseMusic: () -> Unit = {},
    private val worker: CoroutineDispatcher = Dispatchers.Default,
    /** Detection waits for the edits to settle (a stroke of cells). */
    private val debounceMs: Long = 250,
    /** « Montre-moi »'s frames ([TutoDemo.frames]) shown and heard; null: the project as it was. */
    private val demoShow: (Project?) -> Unit = {},
    private val demoSound: (TutoSound) -> Unit = {},
    /** How long each frame of « Montre-moi » shows, the result stays, and it fades. */
    private val frameMs: Long = FRAME_MS,
    private val holdMs: Long = HOLD_MS,
    private val fadeMs: Long = FADE_MS,
    /** A monotonic clock (ms): when « Montre-moi » handed over (L30-TUTO-2, TUTOB-53). */
    private val now: () -> Long = { android.os.SystemClock.uptimeMillis() },
) {
    /** This course's own work, a child of the project's scope: [close] ends it, the project's scope goes on. */
    private val own = CoroutineScope(scope.coroutineContext + SupervisorJob(scope.coroutineContext[Job]))

    private val _ui = MutableStateFlow<TutoUi?>(null)
    val ui: StateFlow<TutoUi?> = _ui.asStateFlow()

    private val _goes = MutableSharedFlow<TutoGo>(extraBufferCapacity = 8)
    val goes: SharedFlow<TutoGo> = _goes.asSharedFlow()

    private var target: TutoTarget? = null
    /** C18T-N11, V1-117: whose hits lie on the pads two lines share (kept while the course is open and, C18T-56, with its progress: a restart forgets it). */
    private var memory = TutoMemory()
    /** C18T-N11, V1-115: the share made of a song that held nothing: it never ticks the share's step, a new one does. */
    private var emptyShare: GuideCardState? = null

    /** What a listening step with [TutoStep.hearMine] has heard so far ("mine", "example"), by step id. */
    private var heard: Pair<String, Set<String>>? = null

    /** The "changed:…" step's signature when it began (kept in memory: a restart takes it afresh). */
    private var baseline: Pair<String, Any?>? = null
    /** Tour 10, V1: the "changed:…" step ticked by a change made while it was shown (not reached ticked). */
    private var changedTicked: String? = null
    private var listenJob: Job? = null
    /** Tour 9, T1: the step whose example began to play (some of it heard), so « Suivant » does not say it was skipped. */
    private var listenedStep: String? = null
    private var demoJob: Job? = null
    /** L30-TUTO-2, TUTOB-53: when the demonstration ended and the card came back, and for which step. */
    private var demoEnded: Pair<String, Long>? = null
    /** REP-TUTO-1: the step « Suivant » showed last, and when ([touchedTwice]). */
    private var nextShown: Pair<String, Long>? = null
    /** REP-TUTO-1, T12-12: the steps ticked because the song held them, not by the user's own work on them. */
    private var heldBySong: Set<String> = emptySet()
    /** REP-TUTO-1, T12-11: the line saying which of the two (own music, example) is left to hear, as it was said. */
    private var leftToHear: String? = null

    /** REP-TUTO-4, DIALOG-61: the line naming the part the step works in, as it was said ([elsewhere]). */
    private var otherPart: String? = null

    /** The step whose « Suivant » already said what leaving it undone costs (the next touch lets it go). */
    private var skipSaid: String? = null
    /** C18T-53, V1-255: the project as it was when « Suivant » warned ([TutoUi.tooSoon]). */
    private var warnedAt: Project? = null

    /** N20: the project as it was when the step shown was reached (a tick with nothing changed since: « Déjà fait »). */
    private var arrived: Project? = null
    /** The instrument tracks the last look saw, with their roles (a track made since, for the step shown, is shown:
     *  tour 9, F043; track 0 always exists, so « made » is a track whose role is new). */
    private var tracksSeen: Map<Int, String?>? = null
    /** The step whose folded panel was opened because only its cells' softness was missing (once a step). */
    private var softSaid: String? = null
    /** Lot L01, SONS-05: what the 303 step said to fix in the line written ([acidFixText]), to follow it and take it back. */
    private var acidSaid: String? = null
    /** P-11, S-n11-4: the step and the user's line [warnsAcid] spoke of, and what it said. */
    private var acidWarned: Pair<String, com.pocketstudio.model.AcidPattern>? = null
    private var acidWarning: String? = null
    /** P-11, S-n11-4: the notes a button of the lesson has just written, not the user's own: [writeAgain] replaces them without a word. */
    private var acidWritten: AcidWritten? = null
    /** P-11, S-56-9: the 303 step whose « Montre-moi » was launched, even stopped on the way ([acidHints]). */
    private var acidShown: String? = null

    /** The user folded the panel ([toggleOpen]): a new step keeps it folded (an automatic fold does not count). */
    private var userFolded = false

    /**
     * The looks at the project asked for and not begun ([look]): one waits at most (a second request meanwhile is the
     * same look), and [looks] makes them one at a time.
     */
    private val asked = Channel<Unit>(Channel.CONFLATED)

    init {
        store.load(projectId)?.let {
            emptyShare = it.emptyShare
            show(it)
        }
        own.launch { project.debounce(debounceMs).collect { look() } }
        // P-11, S-n11-4: a button's line changed or taken back is forgotten at once: written again by hand, it is the user's
        // (« Montre-moi »'s pictures do not count, the line comes back after them).
        own.launch { project.collect { if (acidWritten != null && _ui.value?.demo == null && acidWritten?.line != heard(project.value.acid)) acidWritten = null } }
        // The dotted cells are the part's: read again when another part is shown (the screen reads them when the step
        // changes, and a part of the same length left the cells of the one before on its grid).
        own.launch {
            project.map { it.scene }.distinctUntilChanged().drop(1).collect {
                if (_ui.value != null) drawHints(project.value)
            }
        }
        // C18T-N11, V1-115: the Guide's card, done once, says nothing of the shares that follow: an app picked in Android's
        // share menu does. The song shared then holds something: the empty share before it counts no more.
        own.launch {
            ShareSent.picked.drop(1).filter { it }.collect {
                if (!TutoChecks.nothingToShare(project.value)) {
                    emptyShare = null
                    keepMemory()
                    look()
                }
            }
        }
        own.launch { looks() }
    }

    /**
     * The tutorial was saved for this project but quit before its end: « Reprendre le tuto » can bring it back.
     * L29-TUTO-3, TUTOA-67: a course finished then closed leaves no line over the page (a new course starts from « Tuto » in the tools).
     */
    val resumable: Boolean get() = _ui.value == null &&
        store.load(projectId)?.let { TutoCourse.of(it.style) != null && !tutoCourseFinished(it) } == true

    /** The style and level saved for this project (« Recommencer le tuto » starts them again in a new project). */
    val saved: TutoProgress? get() = store.load(projectId)

    /** Starts (or restarts) [style]'s course at [level] in this project. */
    fun start(style: String, level: TutoLevel) {
        val p = TutoProgress(style, level)
        userFolded = false
        // P-11: what the 303's step showed and said is the course's before.
        acidShown = null
        acidWarned = null
        acidWarning = null
        acidWritten = null
        memory = TutoMemory()
        store.save(projectId, remembering(p))
        show(p)
    }

    fun resume() {
        store.load(projectId)?.let { show(it.copy(active = true)) }
    }

    /**
     * Socle 2: the style's drum kit decided for this project ([TutoProgress.KIT_PACK]: its pack's
     * sounds on the pads; [TutoProgress.KIT_BUILT_IN]: « Plus tard », the built-in kit), kept with
     * the progress so the offer is not made again.
     */
    fun setKit(kit: String) {
        val u = _ui.value ?: return
        if (u.progress.kit == kit) return
        val p = u.progress.copy(kit = kit)
        store.save(projectId, remembering(p))
        _ui.value = u.copy(progress = p)
    }

    /**
     * The studio that showed this course is gone (v37.6, D1): it stops looking at the project. Left alive in the
     * project's scope, it went on ticking steps and wrote the course « open » again after « Quitter » in the next studio.
     * What is saved stays as it is.
     */
    fun close() {
        stopListening()
        stopDemo()
        own.cancel()
        _ui.value = null
    }

    /** « Quitter le tuto »: it folds away, kept to resume. */
    fun quit() {
        stopListening()
        stopDemo()
        _ui.value?.let { store.save(projectId, remembering(it.progress.copy(active = false))) }
        _ui.value = null
        TutoHints.partLength = false
        TutoHints.nextPart = null
        if (TutoPadEar.heard === padEar) TutoPadEar.heard = null
    }

    /** This tutorial's ear on the pads ([TutoPadEar]), set while it is shown. */
    private val padEar: (Int) -> Unit = { lane -> padPlayed(lane) }

    /**
     * Tour 9, F039: drum pad [lane] played by hand. A step listening to one drum sound alone
     * (« Écoute le kick seul », listen "drums:kick") is heard once that sound's pad is played.
     */
    fun padPlayed(lane: Int) {
        val u = _ui.value ?: return
        val step = u.current
        if (!step.listening || step.id in u.progress.done) return
        val parts = step.listen.split(":")
        if (parts.size != 2 || parts[0] != "drums") return
        val role = parts[1].split(",").singleOrNull()?.trim()?.takeIf { it.isNotEmpty() } ?: return
        if (lane in TutoChecks.lanesOf(role, target) || lane == target?.line(role)?.voice) tick(setOf(step.id), advance = false, bravo = false)
    }

    /**
     * « Passer en Pro » (or back to Facile): the steps done stay done, but a line the other level asks for whole and the
     * song holds in part (C18-tuto-03); the chapter shown stays shown, a step the other level lacks or not (C18-tuto-02).
     */
    fun setLevel(level: TutoLevel) {
        val u = _ui.value ?: return
        if (u.progress.level == level) return
        val at = TutoCourse.of(u.progress.style)?.placeAt(u.current.id, u.progress.level, level) ?: u.current.id
        val progress = target?.let { TutoPlay.atLevel(u.progress, level, project.value, it) } ?: u.progress.copy(level = level)
        show(progress.copy(current = at))
    }

    /**
     * Folds or unfolds the panel. Tour 9, F001 (seats t9-04, t9-28: « il se rouvre à chaque étape »): the user's own
     * fold is kept on the steps after, until the user unfolds it.
     */
    fun toggleOpen() {
        val u = _ui.value ?: return
        userFolded = u.open
        _ui.value = u.copy(open = !u.open, made = u.saidOnStep)
    }

    /** C18T-56, C18-tuto-08: folded by the app to show a screen: not the user's own fold ([toggleOpen]), the next step opens again. */
    fun foldForScreen() {
        _ui.value = _ui.value?.takeIf { it.open }?.let { it.copy(open = false, made = it.saidOnStep) } ?: return
    }

    /** The step [step] of [chapter]; null (« Chapitres », C18T-56, V1-022): the first one still to do, all done: the first. */
    fun goTo(chapter: Int, step: Int? = null) {
        val u = _ui.value ?: return
        val c = u.chapters.getOrNull(chapter) ?: return
        // Begun as the list counts it: in Pro an example not heard is settled, a chapter not begun still opens on it.
        val begun = c.steps.any { it.id in u.progress.done }
        val s = (if (step != null) c.steps.getOrNull(step) else c.steps.firstOrNull { begun && !u.settled(it) } ?: c.steps.firstOrNull()) ?: return
        // C18T-29, V1-118: a step called back from the end (« il reste : le Charley ») opens the part to correct, not the
        // Drop the course ended on. On the way, « Chapitres » leaves the part the user shows.
        if (u.atEnd) target?.let { TutoChecks.partToFix(s, project.value, it) }?.let { part ->
            pauseMusic()
            edit { switchScene(part) }
        }
        save(u.progress.copy(current = s.id))
        _ui.value = _ui.value?.let { it.copy(atEnd = false, rereading = it.finished, already = it.already && !it.finished) }
        nextShown = null
        TutoHints.arrivals++
        // Tour 11, B2 (seat Bd, « ir até lá »): the step chosen became current and the screen stayed where it was (on
        // Partager, then the Mélodie's notes): its place is shown, its track's next dotted note brought into view.
        goFor(s, project.value, spot = false)?.let { _goes.tryEmit(it) }
    }

    fun next() = move(+1)
    fun previous() = move(-1)

    private fun move(by: Int) {
        val u = _ui.value ?: return
        // L30-TUTO-2, TUTOB-53 (tour 9, t9-02): a « Suivant » touched as the demonstration hands over was the finger
        // going for « Arrêter » (the card unfolded under it): taken as that, it neither goes on nor counts as a first touch.
        if (by > 0 && touchedAsDemoEnded(u.current.id)) return
        demoEnded = null
        // REP-TUTO-1, RET-326/327 (the owner, « Comprendre les parties »): the second half of a double touch on « Suivant »
        // ticked the step just shown, never seen nor heard, and went on past it (after the Intro, the Drop).
        if (by > 0 && touchedTwice(u)) return
        val from = u.current.id
        step(by, u)
        nextShown = _ui.value?.current?.id?.takeIf { by > 0 && it != from }?.let { it to now() }
    }

    /** « Suivant » touched again on a step to hear or to read before it had time to be seen, « Suivant » having just shown it. */
    private fun touchedTwice(u: TutoUi): Boolean {
        val shown = nextShown?.takeIf { it.first == u.current.id } ?: return false
        return (u.current.listening || u.current.manual) && u.current.id !in u.progress.done && now() - shown.second < TWICE_MS
    }

    private fun step(by: Int, u: TutoUi) {
        val flat = u.chapters.flatMap { it.steps }
        val at = flat.indexOf(u.current)
        // Tour 6 (N19, grave): an example left by « Suivant » was never counted, and the end held five of them without a
        // word. « Suivant » on an example counts it: the user chose to go on (nothing to make, nothing to check).
        // Tour 9 (T19, blocker): a step only the user can tick (« Regarde la carte ») left by « Suivant » stayed undone
        // without a word: chapter 9 counted missing, no « Bravo » at the end. « Suivant » there is the user's « C'est fait ».
        if (by > 0 && (u.current.listening || u.current.manual) && u.current.id !in u.progress.done) {
            mark()
            // Tour 7 (D7): counted, and said so (« Weiter » on an example never heard ticked it without a word).
            // Tour 9, T1: not when it plays, is being made, or began to play (« Suivant » while listening said it was skipped).
            // L29-TUTO-1, TUTOA-34 (t9-23, t9-33): the user's own music heard on a « ta boucle, puis l'exemple » step counts too.
            val heardSome = u.playing || u.preparing || listenedStep == u.current.id || player.heard() > 0 || heard?.first == u.current.id
            if (u.current.listening && !heardSome) _ui.value = _ui.value?.copy(made = skippedLine(), reported = skippedLine())
            return
        }
        // N23: the chapter's « Bravo » on a step before its last one (done before): « Chapitre suivant » is the next chapter.
        if (by > 0 && u.chapterEndEarly) {
            save(u.progress.copy(current = u.chapters[u.chapter + 1].steps.first().id))
            return
        }
        // Testers (lot « tuto 5 »: the tempo left at 120, the melody skipped, without a word): « Suivant » on a
        // step to do, not done, says what the song will miss first; a second touch lets it go (the last one: the end says what is left).
        if (by > 0 && at < flat.lastIndex && skipSaid != u.current.id && !u.current.manual && !u.current.listening && u.current.id !in u.progress.done) {
            skipSaid = u.current.id
            warnedAt = project.value
            val fix = if (u.current.check == "notes:acid") target?.let { t -> TutoChecks.acidToFix(project.value, t) } else null
            val soon = TutoSoon(skipText(u.current, fix, project.value.stepsPerBar), fix, project.value.stepsPerBar)
            _ui.value = u.copy(made = soon.said, soon = soon, open = true, bravo = false)
            return
        }
        // « Suivant » on the last step: the end (what is left to do, or « Bravo »), never back to the start.
        if (by > 0 && at == flat.lastIndex) {
            _ui.value = u.copy(atEnd = true, open = true, bravo = false, rereading = false)
            return
        }
        val i = (at + by).coerceIn(0, flat.lastIndex)
        // Tour 9, series 3 (N2): the second « Suivant » on a step to make, not made, went on without a word; the next
        // step says the one left stays to do (the end lists it).
        val leftUndone = by > 0 && skipSaid == u.current.id && u.current.id !in u.progress.done
        save(u.progress.copy(current = flat[i].id))
        if (leftUndone && _ui.value?.current?.id == flat[i].id && _ui.value?.made == null) {
            _ui.value = _ui.value?.copy(made = passedLine())
        }
    }

    /** « Il te reste… » closed: back to the step shown. */
    fun leaveEnd() { _ui.value = _ui.value?.copy(atEnd = false) }

    /**
     * « C'est fait » / « J'ai compris »: a step only the user can tick. REP-TUTO-2, TUTO-DOUBLE: a second quick touch
     * falls on the step just brought in, never seen: it ticks nothing (as « Suivant », [touchedTwice]).
     */
    fun markDone() {
        val u = _ui.value ?: return
        if (touchedTwice(u)) return
        mark()
        nextShown = _ui.value?.current?.id?.takeIf { it != u.current.id }?.let { it to now() }
    }

    private fun mark() {
        val u = _ui.value ?: return
        val c = u.chapters[u.chapter]
        // Tour 6 (N10): the chapter's last step (or the one that finishes it) stays with its « Bravo » (chapter 9 of the
        // Facile course ends on « C'est fait »: it went straight on, never a « Bravo, chapitre fini ! »); the course's last
        // chapter goes to the end as before.
        val ends = u.chapter < u.chapters.lastIndex && u.current.id !in u.progress.done &&
            (u.step == c.steps.lastIndex || c.steps.all { it.id == u.current.id || u.settled(it) })
        // L29-TUTO-2, TUTOA-60 (« Bravo » on the step before the last, the last never seen ticked): the steps after this one
        // already done, the chapter's « Bravo » is shown on its last step, reached ticked (« Déjà fait »).
        val tail = c.steps.drop(u.step + 1)
        // REP-TUTO-1, RET-327: the parts of the map are shown each in its turn, those heard before too ([tick]).
        if (c.map && tail.size > 1) {
            tick(setOf(u.current.id), advance = true, bravo = false)
            return
        }
        if (ends && tail.isNotEmpty() && tail.all { it.id in u.progress.done }) {
            save(u.progress.copy(done = u.progress.done + u.current.id, current = c.steps.last().id), bravo = true)
            return
        }
        tick(setOf(u.current.id), advance = !ends, bravo = ends)
    }

    /** Where « Je le fais » goes for [s] (null: nowhere): the very control the step asks for, on the track it is about. */
    private fun goFor(s: TutoStep, p: Project, spot: Boolean): TutoGo? {
        if (s.spot.isEmpty()) return null
        val pad = target?.let { TutoChecks.padOf(s, p, it) } ?: _ui.value?.pad
        val c = s.check
        val arg = c.substringAfter(':', "")
        val plain = TutoGo(GuideOpen(s.spot, s.target), pad, spot = spot)
        return when {
            s.spot == KEY_SPOT -> TutoGo(keySheet = true, spot = spot)
            c.startsWith("notes:") || c == "track:sub" -> {
                val t = target ?: return null
                (TutoChecks.ghostNotes(s, p, t)?.first ?: TutoChecks.trackFor(p, if (c == "track:sub") "sub" else c.substringAfter(':')))
                    ?.let { TutoGo(notes = it, spot = spot) } ?: TutoGo(GuideOpen(s.spot, s.target), spot = spot)
            }
            // Testers (lot « tuto 3 »): the filter's « Coupure » is in the sound's settings, not in its ready-made sounds.
            // Testers (lot « tuto 4 »): the very knob it names, the advanced ones unfolded (« Glissé » was 5 scrolls down).
            // Testers (lot « tuto 5 »): only the knobs still to turn (a second « Je le fais » showed « Épaisseur », done, not « Glissé »).
            c.startsWith("changed:synth:") -> TutoChecks.trackFor(p, c.removePrefix("changed:synth:").substringBefore(':'))?.let { TutoGo(settings = it, spot = spot, knobs = knobsLeft(s, p)) } ?: plain
            // Testers (lot « tuto 5 »): the roll goes on the snare, in the Montée's last bar: that pad and that page.
            c == "fill" -> TutoGo(GuideOpen(s.spot, s.target), TutoChecks.laneOf(TutoChecks.fillRole(s)), spot = spot, bar = (p.drums.steps / p.stepsPerBar.coerceAtLeast(1) - 1).coerceAtLeast(0))
            // A send or an effect: the effects box of the first strip the step still has to do (lot « tuto 4 »: the
            // « Accords » done, the snare's next; the Sub's pump, then the Basse's), the reverb's send there, dotted.
            c.startsWith("send:") || c.startsWith("insert:") -> (TutoChecks.channelsToDo(s, p).firstOrNull() ?: channelOf(p, s.target.substringBefore(',').ifEmpty { "bass" }))
                ?.let { TutoGo(effects = it, send = if (c.startsWith("send:")) arg.toIntOrNull() else null, spot = spot) } ?: plain
            // The volumes: the fader of the track the step names first.
            c == "changed:volumes" || c.startsWith("changed:volumes:") -> volumeStrips(c, p).firstOrNull()
                ?.let { TutoGo(open = GuideOpen(s.spot, s.target), strip = it, spot = spot) } ?: plain
            // « Ajouter : » and its buttons, not the parts' list above them.
            c == "song:order" -> TutoGo(GuideOpen(SONG_ADD_SPOT, ""), spot = spot)
            // The hits to take away: the first pad that still has some (« Caisse », then « Charley »).
            c == "gap" -> TutoGo(GuideOpen(s.spot, s.target), TutoChecks.toErase(s, p)?.keys?.minOrNull() ?: pad, spot = spot)
            // A part whose notes the user writes (the Drop 2's bass): its dotted notes, once the part is shown.
            c.startsWith("part:") -> target?.let { TutoChecks.ghostNotes(s, p, it) }?.let { TutoGo(notes = it.first, spot = spot) } ?: plain
            // T14 N7: the dotted cells' pad and the bar of the first one still empty (bar 1 done, bar 2 shown).
            else -> hint(p.drums.steps)?.let { (lane, cells) ->
                val hits = p.drums.lanes.getOrNull(lane)?.hits?.keys.orEmpty()
                cells.filter { it < p.drums.steps && it !in hits }.minOrNull()?.let { plain.copy(pad = lane, bar = it / p.stepsPerBar.coerceAtLeast(1)) }
            } ?: toSoften(s, p, plain) ?: if (c.startsWith("changed:drums:")) plain.copy(bar = namedBar(s, p)) else plain
        }
    }

    /** T18-14, V1-023: every cell hit but some too loud: the pad and the bar of the first one to soften; null: none. */
    private fun toSoften(s: TutoStep, p: Project, plain: TutoGo): TutoGo? {
        val loud = target?.let { TutoChecks.loudToSoften(s, p, it) }.orEmpty()
        val (pad, cells) = (loud.entries.firstOrNull { it.key == plain.pad } ?: loud.entries.minByOrNull { it.key }) ?: return null
        return plain.copy(pad = pad, bar = cells.min() / p.stepsPerBar.coerceAtLeast(1))
    }

    /**
     * Lot L01, TUTOA-26: the bar a drum variation's card names (« touche 4 cases … de la mesure 1 »), from 0, else the
     * part's first: « Je le fais » opens the grid where the card says, not on the page left open before.
     */
    private fun namedBar(s: TutoStep, p: Project): Int {
        val level = _ui.value?.progress?.level ?: TutoLevel.Facile
        val bars = (p.drums.steps / p.stepsPerBar.coerceAtLeast(1)).coerceAtLeast(1)
        return (BAR_NAMED.find(s.textFor(level))?.groupValues?.get(1)?.toIntOrNull()?.minus(1) ?: 0).coerceIn(0, bars - 1)
    }

    /** Each instrument track of [p] with its role (what the tutorial calls it: "bass", "pad"…). */
    private fun rolesOf(p: Project): Map<Int, String?> = p.instrumentTracks.associate { it.id to TutoChecks.roleOf(p, it.id) }

    /** The role of the track whose notes [s] asks for ("notes:bass", "track:sub"); null for a step of another kind. */
    private fun trackRole(s: TutoStep): String? = when {
        s.check.startsWith("notes:") -> s.check.substringAfter(':')
        s.check == "track:sub" -> "sub"
        else -> null
    }

    /**
     * The knobs of a "changed:synth:…" step not turned up yet since it began (all of them when none is, or no baseline).
     * Tour 10, D07: the same « au moins +15 » the tick asks ([TutoChecks.knobsShort]), not +5: the glide turned up 8 left
     * the screen without its ring while the step stayed open.
     */
    private fun knobsLeft(s: TutoStep, p: Project): List<Int> =
        TutoChecks.knobsShort(s, p, base()).map { it.first }.ifEmpty { knobsOf(s.check) }

    private fun sends(p: Project, ch: Int, bus: Int) = (p.mixer.channels.getOrNull(ch)?.sends?.getOrNull(bus) ?: 0f) > SENT

    /**
     * For a send step on [ch]'s effects box (testers, lot « tuto 4 »: nothing said the « Accords » half
     * was done): « Accords ✓ · Caisse : à régler ici », null when the step names one strip only.
     */
    fun sendNote(p: Project = project.value): String? {
        TutoHints.sendParts = sendParts(p)
        val u = _ui.value ?: return null
        val c = u.current.check
        if (!c.startsWith("send:")) return null
        val bus = c.substringAfter(':').toIntOrNull() ?: return null
        // The strips the step names, as its check reads them (tour 9, F042: house's clap and chords, not the jump up's snare).
        val chans = TutoChecks.sendChannels(p, bus, u.current).takeIf { it.size > 1 } ?: return null
        // Tour 9 (U23): « here » is the box the note is drawn in (the one the step opened), not the next strip to do.
        val here = TutoHints.send?.takeIf { it.second == bus }?.first ?: goFor(u.current, p, spot = false)?.effects
        return chans.joinToString(" · ") { ch ->
            val name = stripName(p, ch)
            when {
                sends(p, ch, bus) -> "$name ✓"
                ch == here -> com.pocketstudio.model.i18n.tr("%s : à régler ici", name)
                else -> com.pocketstudio.model.i18n.tr("%s : ensuite", name)
            }
        }
    }

    /** A send step's bus and every strip it names (channel, name, sent), null for any other step (DIALOG-04). */
    private fun sendParts(p: Project): Pair<Int, List<Triple<Int, String, Boolean>>>? {
        val step = _ui.value?.current ?: return null
        if (!step.check.startsWith("send:")) return null
        val bus = step.check.substringAfter(':').toIntOrNull() ?: return null
        return bus to TutoChecks.sendChannels(p, bus, step).map { ch -> Triple(ch, stripName(p, ch), sends(p, ch, bus)) }
    }

    /**
     * Tour 9, F057 (seats t9-23, t9-25, t9-41): a swing step's aim as the Rythme slider shows it (whole %), for the
     * slider to show the value to reach; null for any other step.
     */
    fun swingAim(): Int? = _ui.value?.current?.takeIf { it.check == "swing" }?.let { target?.style?.swing }
        ?.takeIf { it > 0.0 }?.let(TutoChecks::swingShown)

    private fun stripName(p: Project, ch: Int): String =
        if (com.pocketstudio.model.Mixer.isPad(ch)) com.pocketstudio.app.rhythm.padName(p, ch - com.pocketstudio.model.Mixer.FIRST_PAD)
        else p.instrumentTracks.firstOrNull { com.pocketstudio.model.InstrumentTrack.mixerChannel(it.id) == ch }?.name?.let(com.pocketstudio.model.DefaultNames::shown) ?: "?"

    /** The roles a "changed:volumes:pad,lead" step lowers, in its order (the target's first for a plain one). */
    private fun volumeRoles(c: String): List<String> =
        c.removePrefix("changed:volumes").removePrefix(":").split(',').map { it.trim() }.filter { it.isNotEmpty() }.ifEmpty { listOf("pad") }

    /** Where the user's parts stand against the order [s] asks for: what is still to add, or the first one out of place. */
    private fun orderText(s: TutoStep, p: Project): String {
        val (wanted, have) = TutoChecks.orderOf(s, p)
        return orderLine(wanted, have, p.allScenes.mapNotNull { it?.label?.trim() })
    }

    /** Whether [noteFor]'s words go before the step's on the folded line ([TutoUi.noteFirst]). */
    private fun noteFirst(s: TutoStep, p: Project): Boolean = s.check.startsWith("changed:synth:") && TutoChecks.knobsStarted(s, p, base())

    /**
     * Lot « tuto-flèches » (seats D a, H a: « House 122 BPM » chosen, « 100 Tempo » on the screen): the tempo step says
     * the tempo a new song starts at while the project's is not the style's (tour 6 review: the tempo the project had
     * NOW, « 110 » half-way from 100 to 122, was named as the start).
     */
    private fun noteFor(s: TutoStep, p: Project): String? {
        val t = target ?: return null
        // P-11, S-n11-2: the button that writes the 303's line, by the words it bears, until the step is done.
        if (s.check == "notes:acid") {
            if (s.id in _ui.value?.progress?.done.orEmpty() || TutoPlay.done(s, p, t, null)) return null
            return com.pocketstudio.model.i18n.tr("Le bouton « %s » écrit la ligne demandée.", acidButton())
        }
        if (s.check.startsWith("changed:synth:")) {
            // Tour 6, seat Bb-3: what is left on each knob the step names (« Coupure : encore +8 »), as the screen counts.
            return TutoChecks.knobsShort(s, p, base()).joinToString(" · ") { (k, left) ->
                com.pocketstudio.model.i18n.tr("%1\$s : encore +%2\$d", com.pocketstudio.app.synth.SYNTH_LABELS.firstOrNull { it.first == k }?.second ?: "?", left)
            }.ifEmpty { null }
        }
        // REP-TUTO-2, T12-13: another key than the step's was chosen (F major for F minor): the one it asks for, by name.
        if (s.check == "key" && p.harmony.scale != com.pocketstudio.model.Scale.Off && !TutoChecks.done(s, p, t))
            return keyAsked(t.harmony, com.pocketstudio.app.settings.SettingsStore.state.value.englishNotes)
        // C18T-53, V1-267: the first strip of two sent, the lesson counts it (the step waited without a word).
        if (s.check.startsWith("send:")) {
            val bus = s.check.substringAfter(':').toIntOrNull() ?: return null
            val strips = TutoChecks.sendChannels(p, bus, s)
            val sent = strips.count { sends(p, it, bus) }
            return if (sent in 1 until strips.size) com.pocketstudio.model.i18n.trCount(sent, "%1\$d piste sur %2\$d", "%1\$d pistes sur %2\$d", sent, strips.size) else null
        }
        // C18T-53, V1-263: a part before the song's first one is said, with the way to take it off (it does not hold the step).
        if (s.check.startsWith("song:")) return TutoChecks.extraFirstParts(s, p).firstOrNull()?.let {
            com.pocketstudio.model.i18n.tr("« %1\$s » est en trop au début du morceau : touche son ⋮, puis « %2\$s ».",
                com.pocketstudio.model.Scene.shownLabel(it), com.pocketstudio.model.i18n.tr("Retirer la partie du morceau"))
        }
        if (s.check.startsWith("automation")) return curveNote(s, p, t)
        if (s.check != "tempo" || TutoChecks.done(s, p, t)) return null
        return com.pocketstudio.model.i18n.tr("Un morceau neuf démarre à %d BPM : c'est toi qui lui donnes la vitesse du style.", kotlin.math.round(t.startTempo).toInt())
    }

    /** Lot REP-FILTRE: a curve drawn beside the step's part: which bars are that part's (the graph is over the whole song). */
    private fun curveNote(s: TutoStep, p: Project, t: TutoTarget): String? {
        val part = com.pocketstudio.model.Scene.shownLabel(s.part)
        TutoChecks.curveAway(s, p, t)?.let { return com.pocketstudio.model.i18n.tr("Dessine la courbe entière sur « %1\$s » : mesures %2\$d à %3\$d.", part, it.first, it.last) }
        if (TutoChecks.curveOverSong(s, p, t)) return com.pocketstudio.model.i18n.tr("Touche « %1\$s », puis dessine la courbe dans « %2\$s ».", com.pocketstudio.model.i18n.tr("Par partie"), part)
        return if (TutoChecks.curveInOtherPart(s, p, t)) com.pocketstudio.model.i18n.tr(OTHER_PART, part) else null
    }

    /** [TutoUi.tooMany] of step [s] in the project [p]. */
    private fun tooManyFor(s: TutoStep, p: Project): String? = if (s.check.startsWith("song:")) TutoChecks.extraFirstParts(s, p).firstOrNull() else null

    /** [TutoUi.noEnding] of step [s] in the project [p]. */
    private fun noEndingFor(s: TutoStep, p: Project): Boolean =
        s.check.startsWith("song:") && p.allScenes.none { it?.label?.trim() in TutoTarget.ENDINGS }

    /**
     * « Partie « Intro » créée (copie du Groove) : sans Kick, Basse. » from the part just made in [after] by [step].
     * Testers (lot « tuto 5 »): the Drop 2's bass, the user's to write, is not said gone (« sans Basse » read as
     * the bass just written lost); a pad that accelerates ([TutoStep.build]) is said, not changed behind the back.
     */
    private fun partMade(before: Project, after: Project, label: String, step: TutoStep): String {
        // An empty song: the button first built the course's Groove ([TutoChecks.fulfil]); the copy is of that one.
        // TUTO-2, TUTOB-54: the part copied is the « Groove » when there is one ([TutoChecks.rawPart]), not the richest part
        // (a Drop holding more made it say « copie de « Drop » » of a copy of the Groove).
        val source = before.allScenes.getOrNull(TutoChecks.grooveOf(before))?.takeIf { TutoChecks.bricks(it).isNotEmpty() }
            ?: after.allScenes.filterNot { it.label.trim().equals(label, ignoreCase = true) }.let { rest ->
                // An empty Groove first rebuilt ([TutoChecks.fulfil]): that Groove is the copy's source, not a richer Drop.
                rest.firstOrNull { it.label.trim().equals("Groove", ignoreCase = true) && TutoChecks.bricks(it).isNotEmpty() }
                    ?: rest.maxByOrNull { TutoChecks.bricks(it).size }
            }
        val full = source?.let(TutoChecks::bricks).orEmpty()
        // Tour 7 (tuto3, seat d): a song of one scene « A » (no « Groove » in it): the copy is said of « A », by its name.
        val from = source?.let { it.label.trim().ifEmpty { it.name } }?.takeUnless { it.equals("Groove", ignoreCase = true) }
            ?.let(com.pocketstudio.model.Scene::shownLabel)
        // Lot « tuto-flèches » (seat D a, chapter 10): the part made, by its name: while the song plays the one shown is
        // still the one heard (« Intro 2 créée : sans Basse, Accords… » told the Intro's bricks).
        val now = TutoChecks.bricks(TutoChecks.partContent(after, label) ?: after.currentSceneContent())
        val writes = step.transpose != 0
        val out = (full - now).filterNot { b -> writes && b.startsWith("inst:") && b.removePrefix("inst:").toIntOrNull()?.let { TutoChecks.roleOf(after, it) in setOf("bass", "sub") } == true }
            .map { brickName(after, it) }.distinct()
        val name = com.pocketstudio.model.Scene.shownLabel(label)
        // L30-TUTO-3, TUTOB-33 (t9-30 #20, hi): a list of what is left out alone read as what plays; what stays is said too.
        val inside = now.map { brickName(after, it) }.distinct().takeIf { it.isNotEmpty() }
            ?.let { " " + com.pocketstudio.model.i18n.tr("Dedans : %s.", listed(it)) }.orEmpty()
        // Tour 6 (N26): « tout le Groove y joue » only for a part that keeps everything (the Intro 2 leaves out the ride and
        // the riff: a Groove without them yet made it say so all the same).
        // An empty Groove (nothing in it yet): no « tout le Groove y joue », no empty « Dedans : . ».
        val made = if (from != null) {
            // A part that keeps everything says what plays in it, whatever its source is named (tour 7, L10 and seat d).
            if (out.isEmpty() && "*" in step.keep.split(',').map { it.trim() } && now.isNotEmpty()) com.pocketstudio.model.i18n.tr("Partie « %1\$s » créée (copie de « %2\$s »).", name, from) + " " +
                com.pocketstudio.model.i18n.tr("Dedans : %s.", listed(now.map { brickName(after, it) }.distinct()))
            else if (out.isEmpty()) com.pocketstudio.model.i18n.tr("Partie « %1\$s » créée (copie de « %2\$s »).", name, from)
            else com.pocketstudio.model.i18n.tr("Partie « %1\$s » créée (copie de « %2\$s ») : sans %3\$s.", name, from, listed(out)) + inside
        } else if (out.isEmpty() && ("*" !in step.keep.split(',').map { it.trim() } || now.isEmpty())) com.pocketstudio.model.i18n.tr("Partie « %s » créée (copie du Groove).", name)
        // Tour 7 (L10, seat 1d #45): what « tout le Groove » is, said by name (a Groove of a kick alone read as a full one).
        else if (out.isEmpty()) com.pocketstudio.model.i18n.tr("Partie « %s » créée : tout le Groove y joue.", name) + " " +
            com.pocketstudio.model.i18n.tr("Dedans : %s.", listed(now.map { brickName(after, it) }.distinct()))
        else com.pocketstudio.model.i18n.tr("Partie « %1\$s » créée (copie du Groove) : sans %2\$s.", name, listed(out)) + inside
        val more = when {
            writes -> com.pocketstudio.model.i18n.tr("Sa basse est à toi d'écrire : les notes en pointillé.")
            // The pad the part builds up (the Montée's snare, a clap, a hat…), named as the grid names it.
            step.build.isNotEmpty() -> if (step.build == "snare") com.pocketstudio.model.i18n.tr("Sa caisse claire accélère mesure après mesure.")
                else com.pocketstudio.model.i18n.tr("Son pad « %s » accélère mesure après mesure.", com.pocketstudio.app.rhythm.padName(after, TutoChecks.laneOf(step.build)))
            else -> null
        }
        return listOfNotNull(made, more).joinToString(" ")
    }

    /**
     * Tour 9, F045: a list written as the language writes one (« 、 » in Chinese and Japanese, « ، » in Arabic):
     * « sans 贝斯, 和弦 » read half in French.
     */
    internal fun listed(items: List<String>, lang: com.pocketstudio.model.i18n.Lang = com.pocketstudio.model.i18n.I18n.lang): String =
        listedIn(items, lang)

    /** « Posé : Clap, Basse. »: the lines and tracks « Poser ce qui manque » really changed from [before] to [after], null when none. */
    private fun laid(before: Project, after: Project): String? {
        val was = before.allScenes
        val names = LinkedHashSet<String>()
        after.allScenes.forEachIndexed { i, now -> names += changedBricks(was.getOrNull(i), now).map { brickName(after, it) } }
        return if (names.isEmpty()) null else com.pocketstudio.model.i18n.tr("Posé : %s.", listed(names.toList()))
    }

    /** The pads, tracks and 303 whose hits or notes are not in [now] as they were in [was] (null: a scene just made), as [TutoChecks.bricks] names them. */
    private fun changedBricks(was: com.pocketstudio.model.Scene?, now: com.pocketstudio.model.Scene): List<String> = buildList {
        now.drums.lanes.forEachIndexed { i, l -> if (l.hits != was?.drums?.lanes?.getOrNull(i)?.hits.orEmpty()) add("pad:$i") }
        if (now.synthNotes.notes != was?.synthNotes?.notes.orEmpty()) add("inst:0")
        for (id in now.trackNotes.keys + was?.trackNotes?.keys.orEmpty()) {
            if (now.trackNotes[id]?.notes.orEmpty() != was?.trackNotes?.get(id)?.notes.orEmpty()) add("inst:$id")
        }
        if (now.acid.steps.filter { it.gate } != was?.acid?.steps.orEmpty().filter { it.gate }) add("acid")
    }

    private fun brickName(p: Project, brick: String): String = when {
        brick.startsWith("pad:") -> brick.removePrefix("pad:").toIntOrNull()?.let { com.pocketstudio.app.rhythm.padName(p, it) } ?: brick
        brick.startsWith("inst:") -> brick.removePrefix("inst:").toIntOrNull()?.let { com.pocketstudio.model.DefaultNames.shown(p.track(it).name) } ?: brick
        brick == "acid" -> com.pocketstudio.model.DefaultNames.ACID
        else -> brick
    }

    /** The mixer channel of [role]'s track ("bass", "pad"…) or pad ("snare"…), null when the project has none. */
    // The 303's own strip too ("acid": acid techno's « baisse la 303, puis le Clap » rang the Clap's, absent from the simple Mix).
    private fun channelOf(p: Project, role: String): Int? = TutoChecks.stripOf(p, role)

    /** The strips of a "changed:volumes:…" step, those not lowered yet since it began first (as [TutoChecks.done] reads them). */
    private fun volumeStrips(c: String, p: Project): List<Int> {
        val all = volumeRoles(c).mapNotNull { channelOf(p, it) }
        val base = base() as? List<*> ?: return all
        val (left, done) = all.partition { ch ->
            val was = base.getOrNull(ch) as? Float ?: return@partition true
            (p.mixer.channels.getOrNull(ch)?.volume ?: was) >= was - 0.005f
        }
        return left + done
    }

    /** Where the current step's control is, to bring it into view when the step begins (no ring, the panel as it is). */
    fun place(): TutoGo? = _ui.value?.let { u -> goFor(u.current, project.value, spot = false) }

    /**
     * « Je le fais »: the screen of the step, its control lit a moment; the panel folds (testers, lot
     * « tuto 3 »: the place to touch is never under it, and it no longer grows under the finger).
     */
    fun doIt() {
        val u = _ui.value ?: return
        val go = goFor(u.current, project.value, spot = true)
        // Lot TUTO-RESTES, S-g18: the panel folds below and the page moves; the roll is asked again once it settles.
        if (go?.notes != null && u.open && TutoHints.panelTop != Float.MAX_VALUE) TutoHints.armRefocus()
        go?.let { _goes.tryEmit(it) }
        // Tour 9, F033: it takes the user there and leaves the gesture to them (it made the send, the insert or the
        // curve itself and the step ticked with nothing done); « Montre-moi » shows it, the user does it.
        // Lot L01, TUTOA-29 (t9-14): the console moved a little and nothing said what to do; the folded line names the
        // ringed fader and the gesture (the user still makes it).
        val said = go?.strip?.let { ch -> stripName(project.value, ch) }?.takeIf { it != "?" }?.let { com.pocketstudio.model.i18n.tr(LOWER_STRIP, it) }
        TutoHints.stripNamed = go?.strip?.let { ch -> stripName(project.value, ch).takeIf { it != "?" }?.let { ch to it } }
        otherPart = if (said == null) elsewhere(u.current) else null
        _ui.value = u.copy(bravo = false, open = false, made = said ?: otherPart ?: u.saidOnStep)
    }

    /**
     * REP-TUTO-4, DIALOG-61: the gesture of [step] belongs to another part of the song than the one shown: the line says
     * which one (the part shown stays the user's choice). Null: it is made here, or that part does not exist yet.
     */
    private fun elsewhere(step: TutoStep): String? {
        val p = project.value
        val t = target ?: return null
        val label = TutoChecks.otherPart(step, p, t)?.let { p.allScenes[it].label }?.takeIf { it.isNotBlank() } ?: return null
        return com.pocketstudio.model.i18n.tr(OTHER_PART, com.pocketstudio.model.Scene.shownLabel(label))
    }

    /** The step's main button ([TutoUi.need]): what it needs, made in one undo step, then its screen. */
    fun fulfilNeed() {
        // TUTO-2, TUTOB-54 (t9-28): the finger went for the song's « + Nouvelle partie (copie de Drop) » the demonstration
        // pointed at; the card unfolded under it and its « Créer la partie » made the Break from the Groove. Taken as that
        // touch, it makes nothing (as « Suivant », TUTOB-53).
        _ui.value?.let { if (touchedAsDemoEnded(it.current.id)) return }
        // Tour 9, F036: touched while « Montre-moi » ends (its result still shown), it first puts the project back as it
        // was, so the part it makes is on the real song and stays (it was read on the demonstration's and did nothing).
        endDemoNow()
        val u = _ui.value ?: return
        val t = target ?: return
        val step = u.current
        val need = TutoPlay.button(step, project.value, t, base(), u.progress.level) ?: return
        var made: Int? = null
        val before = project.value
        // L30-TUTO-2, TUTOB-46 (tour 6, B b): « Aller dans la partie » while the song played stayed on the part playing
        // (the screen follows the playhead): the music stops first, then the part opens.
        if (need is TutoNeed.Scene) pauseMusic()
        edit {
            val r = TutoPlay.press(need, step, this, t, u.progress.level)
            made = r?.second
            r?.first ?: this
        }
        val p = project.value
        // The track it made is shown below: the next look does not show it again (tour 9, F043).
        tracksSeen = rolesOf(p)
        // Testers (lot « tuto 4 »): « Créer la partie » six times and nothing seen changing: what it made, in words.
        if (need is TutoNeed.Part && p !== before) partMade(before, p, need.label, step).let { said ->
            // REP-TUTO-7: a report, said after the instruction: folded, it hid what to do until « Lire ».
            _ui.value = _ui.value?.copy(made = said, reported = said)
        }
        // Fresh review of « fable-repar » (M2): « Poser ce qui manque » says what it laid too, by name.
        else if (need is TutoNeed.Course && p !== before) _ui.value = laid(before, p).let { said -> _ui.value?.copy(made = said, reported = said) }
        // L29, SONS-78: in a 303 style, the « Basse » track made sits next to « Acid 303 »; which bass the steps mean, in words.
        else if (need is TutoNeed.Track && need.role == "bass" && p !== before && t.acid != null) _ui.value = _ui.value?.copy(
            made = com.pocketstudio.model.i18n.tr("Piste Basse créée. « Acid 303 » est une autre machine, à part : les étapes du tuto parlent de cette piste Basse."),
        )
        // REP-TUTO-2, TUTOB-51: « Donner les durées conseillées » says which lengths it gave, part by part.
        else if (need is TutoNeed.Lengths && p !== before) _ui.value = _ui.value?.copy(
            made = com.pocketstudio.model.i18n.tr(
                "Longueurs posées, en mesures : %s.",
                listed(TutoChecks.runs(p).map { "${com.pocketstudio.model.Scene.shownLabel(p.sceneLabel(it.scene))} ${it.bars}" }),
            ),
        )
        val go = made?.let { TutoGo(notes = it, spot = false) } ?: goFor(step, p, spot = false)
            // The curve already there: its graph is where the step goes on, the card's top left it under the panel.
            ?.copy(within = TutoChecks.curveOf(step, p)?.let { com.pocketstudio.app.mixer.curveSpot(it) })
        go?.let { _goes.tryEmit(it) }
        // Lot « tuto-flèches » (seat H a): « Copier » done and notes still to write (the last bar): the roll goes to
        // the next one (it stayed on bar 1, « plus loin → » three swipes long, 8 gestures lost).
        if (need is TutoNeed.Copy && p !== before && !TutoPlay.done(step, p, t, base())) TutoHints.focus++
        // Still to do there (the notes to touch, the cells of the second bar): the panel folds out of the way.
        // Testers (lot « tuto 5 »): not when its next button is the next thing to do (« Copier », then « Copier une
        // octave plus bas »): it stays open, the button in sight (it folded after each one, a touch lost each time).
        if (!TutoPlay.done(step, p, t, base()) && TutoPlay.button(step, p, t, base(), u.progress.level) == null) _ui.value = _ui.value?.copy(open = false)
        look()
    }

    /**
     * « Montre-moi »: the screen of the step, then its target put in a cell or a note at a time
     * (each heard), « Voilà ce qu'il fallait faire — à toi maintenant ! », then it fades and the
     * project is as it was: the step stays to do, nothing is kept in « Annuler ». A 303 line stays (C18T-N11).
     * False when the step has none.
     */
    fun showMe(): Boolean {
        val t = target ?: return false
        if (_ui.value?.demo != null) return true
        if (_ui.value?.let { warnsAcid(it.current, t, it.progress.level, com.pocketstudio.model.i18n.tr("Montre-moi")) } == true) return true
        val u = _ui.value ?: return false
        val step = u.current
        val before = project.value
        val demo = TutoPlay.showMe(step, before, t, u.progress.level) ?: return false
        // Testers: the notes went by too fast to follow; a note at a time, slower (at most about 8 s in all).
        val each = demoFrameMs(step.check.startsWith("notes:") || step.check == "track:sub", demo.frames.size, frameMs)
        if (step.check == "notes:acid") acidShown = step.id
        stopListening()
        pauseMusic()
        // Folded: the demonstration is seen where it happens (its caption on the folded line).
        _ui.value = u.copy(demo = TutoDemoPhase.SHOWING, demoTouched = false, bravo = false, demoCells = null, fade = 0f, open = false, made = u.saidOnStep)
        // A new demonstration forgets the last one's hand-over: a touch during it ends it ([fulfilNeed]), never swallowed.
        demoEnded = null
        demoJob = own.launch {
            var restored = false
            var kept = false
            // P-65, S-tuto2-1: a project that is neither the one before nor what the demonstration put is the user's touch.
            var put = before
            val watch = launch {
                project.collect {
                    delay(1)  // after the frame that changed it is noted in [put]
                    if (project.value != put) _ui.value = _ui.value?.let { ui -> if (ui.demo != null) ui.copy(demoTouched = true) else ui }
                }
            }
            try {
                // F034: a part still to make comes as a button of « Ajouter : »: the finger there, not on the view switch.
                // Not the part whose notes the demonstration writes (the Drop 2's bass): its first frame opens the notes.
                val place = if (step.check.startsWith("part:") && step.transpose == 0 && u.need is TutoNeed.Part) TutoGo(GuideOpen(SONG_MAKE_SPOT, ""), spot = false)
                else goFor(step, before, spot = false)?.takeIf { it.notes == null }
                place?.let { _goes.tryEmit(it) }
                // n° 20: the screen scrolls to the place (its card opened) before the first gesture.
                delay(each.coerceAtMost(LEAD_MS * frameMs / FRAME_MS))
                demo.frames.forEachIndexed { i, frame ->
                    val pad = target?.let { TutoChecks.padOf(step, frame, it) } ?: _ui.value?.pad
                    val cell = pad?.let { lane ->
                        val now = frame.drums.lanes.getOrNull(lane)?.hits?.keys.orEmpty()
                        val was = (if (i == 0) before else demo.frames[i - 1]).drums.lanes.getOrNull(lane)?.hits?.keys.orEmpty()
                        (now - was).minOrNull()
                    }
                    _ui.value = _ui.value?.copy(gesture = i + 1, gestureCell = cell, gestureDrag = if (cell == null) dragOf(step.check) else null)
                    val mine = project.value == put
                    demoShow(frame)
                    if (mine) put = project.value
                    if (i == 0) goFor(step, frame, spot = false)?.takeIf { it.notes != null }?.let { _goes.tryEmit(it) }
                    demo.sounds[i]?.let(demoSound)
                    delay(each)
                }
                // C18T-N11: the 303's line (13 notes with their accents and slides) stays as shown, in one « Annuler », and
                // ticks the step: taken away, the words « « Montre-moi » y écrit la ligne » were not true.
                if (step.check == "notes:acid") {
                    watch.cancel()
                    demoShow(null)
                    restored = true
                    kept = true
                    // P-11, S-n11-4: notes written while it played are the user's: said first, the next « Montre-moi » goes on.
                    if (heard(project.value.acid) != heard(before.acid) && warnsAcid(step, t, u.progress.level, com.pocketstudio.model.i18n.tr("Montre-moi"))) return@launch
                    writingAcid { edit { TutoChecks.show(step, this, t, u.progress.level) ?: this } }
                    return@launch
                }
                _ui.value = _ui.value?.copy(demo = TutoDemoPhase.HOLDING, gesture = 0, gestureCell = null, gestureDrag = null)
                delay(holdMs)
                val pad = target?.let { TutoChecks.padOf(step, demo.frames.last(), it) } ?: _ui.value?.pad
                val cells = pad?.let { lane ->
                    val shown = demo.frames.last().drums
                    (lane to (shown.lanes[lane].hits.keys - before.drums.lanes[lane].hits.keys)).takeIf { it.second.isNotEmpty() && shown.steps == before.drums.steps }
                }
                _ui.value = _ui.value?.copy(demo = TutoDemoPhase.FADING, demoCells = cells, fade = 1f)
                watch.cancel()
                demoShow(null)
                restored = true
                val n = (fadeMs / FADE_TICK).coerceAtLeast(1)
                for (k in 1..n) {
                    delay(FADE_TICK)
                    _ui.value = _ui.value?.copy(fade = 1f - k / n.toFloat())
                }
            } finally {
                watch.cancel()
                // Stopped on the way (another step, « Quitter »): the project as it was all the same.
                if (!restored) demoShow(null)
                // A step with nothing to do on the screen (« J'ai compris »): the panel back, its button in sight. Testers
                // (lot « tuto 4 »): so too when the step's track is still to make (the demonstration's went with it, as
                // all it showed): « Créer la piste … » in sight rather than another track's notes without a word.
                val back = step.manual || step.spot.isEmpty() || _ui.value?.need != null
                if (_ui.value?.demo != null) _ui.value = _ui.value?.let { it.copy(demo = null, demoTouched = false, demoCells = null, fade = 0f, gesture = 0, gestureCell = null, gestureDrag = null, open = it.open || (back && it.current.id == step.id)) }
                // TUTOB-53 (t9-02): the line's « Arrêter » became the unfolded card's « Suivant » under the finger.
                // Not when its own card's button ended it ([endDemoNow], F036): the next touch there is meant (TUTOB-54 review).
                if (_ui.value?.current?.id == step.id && demoJob === coroutineContext[Job]) demoEnded = step.id to now()
                // CMA-70: handed over (the whole demonstration seen): its folded line keeps « Je le fais ».
                // C18T-53, V1-199: a tempo is no cell to touch: what is handed over is said (« règle-le »), until it is set.
                if (restored && !kept && _ui.value?.current?.id == step.id)
                    _ui.value = _ui.value?.let { ui -> ui.copy(shown = step.id, handed = step.id.takeIf { step.check == "tempo" }) }
                if (demoJob === coroutineContext[Job]) demoJob = null
                look()
            }
        }
        return true
    }

    /**
     * True (once) when a touch on the unfolded card comes right as the demonstration of [stepId] handed over: the finger
     * was going for what it showed (TUTOB-53, TUTOB-54). Any touch forgets the hand-over.
     */
    private fun touchedAsDemoEnded(stepId: String): Boolean {
        val ended = demoEnded ?: return false
        demoEnded = null
        return ended.first == stepId && now() - ended.second < DEMO_END_GRACE_MS
    }

    /** Stops « Montre-moi » at once, the project put back as it was before this returns. */
    private fun endDemoNow() {
        val job = demoJob ?: return
        demoJob = null
        job.cancel()
        demoShow(null)
        _ui.value = _ui.value?.copy(demo = null, demoCells = null, fade = 0f, gesture = 0, gestureCell = null, gestureDrag = null)
    }

    /** Stops « Montre-moi » where it is (the project as it was). */
    fun stopDemo() {
        demoJob?.cancel()
    }

    /** Whether the current step has a « Montre-moi ». */
    fun canShow(): Boolean {
        val u = _ui.value ?: return false
        val t = target ?: return false
        return u.demo != null || TutoPlay.canShow(u.current, project.value, t, u.progress.level)
    }

    /**
     * Tour 9, F093: the dotted cells of the step shown ([hint]) on the screens, with those a tap does not make at
     * the level played ([TutoPlay.longPressCells]): TalkBack says « appui long » there.
     */
    fun showHint(steps: Int) {
        TutoHints.cells = hint(steps)
        val u = _ui.value
        val t = target
        TutoHints.longPress = if (u == null || t == null) emptySet() else TutoPlay.longPressCells(u.current, t, steps, u.progress.level)
        TutoHints.soften = if (u == null || t == null) null else ::softenAll
    }

    /** C18T-29, V1-021: what « Tous doux » softens of the step shown, in the project as it is ([TutoHints.soften]). */
    private fun softenAll(p: Project): TutoSoften? {
        val step = _ui.value?.current ?: return null
        val t = target ?: return null
        return TutoChecks.loudToSoften(step, p, t).takeIf { it.isNotEmpty() }?.let { loud -> TutoSoften(loud) { edit { TutoChecks.softened(step, this, t) } } }
    }

    /** The dotted cells of the step shown on a pad ([TutoChecks.hint]), null when none. */
    fun hint(steps: Int): Pair<Int, Set<Int>>? {
        val u = _ui.value ?: return null
        // Testers (lot « tuto 4 »): the crash « tout au début » of the Drop, dotted on its first cell (the grid
        // showed the second bar), once the Drop is the part shown.
        return target?.let { TutoPlay.hint(u.current, project.value, it, steps, u.need, u.current.id in u.progress.done) }
    }

    /**
     * The hits the current step asks to take away ([TutoChecks.toErase]), null when it takes none, or
     * while its part is not the one shown (testers: crosses drawn in the Drop for the Montée's hits).
     */
    fun toErase(p: Project): Map<Int, Set<Int>>? = _ui.value?.let { TutoPlay.toErase(it.current, p, target, it.need) }

    /** Tour 11, B1: the notes written beside the step's dotted ones that keep it undone, by track; null: none. */
    fun strays(p: Project): Pair<Int, List<com.pocketstudio.model.Note>>? {
        val u = _ui.value ?: return null
        return target?.let { com.pocketstudio.model.tuto.TutoChecks.strays(u.current, p, it) }
    }

    /**
     * The 303 steps the current step shows dotted ([TutoChecks.acidWanted]), by index; null when none. C18T-N11: and
     * what « Écris-moi une ligne » writes while the line asked is not there, and the cells to empty ([TutoAcidLine]).
     */
    fun acidHints(p: Project): Map<Int, com.pocketstudio.model.AcidStep>? {
        // C18T-56: the step done, nothing is asked of the 303 any more, whatever line it plays.
        val u = _ui.value?.takeIf { it.current.check != "notes:acid" || it.current.id !in it.progress.done }
        val t = target
        TutoAcidLine.write = if (u == null || t == null || u.current.check != "notes:acid" || TutoPlay.done(u.current, p, t, null)) null else ::writeAcid
        TutoAcidLine.again = if (TutoAcidLine.write == null && t != null && _ui.value?.current?.check == "notes:acid") ::writeAgain else null
        TutoAcidLine.erase = if (u == null || t == null) emptySet() else TutoChecks.acidToEmpty(u.current, p, t)
        if (u == null || t == null) return null
        // P-11, S-56-9: in « Facile », the line to write shows once « Montre-moi » has played it, or a line begun is to fix.
        if (u.current.check == "notes:acid" && u.progress.level == TutoLevel.Facile && acidShown != u.current.id && TutoChecks.acidToFix(p, t) == null) return null
        return TutoPlay.acid(u.current, p, t)
    }

    /**
     * C18T-56, V1-117: every mark of the step shown on [p]: its dotted cells and notes, the crosses of what is in excess.
     * Drawn when the song changes (the screen) and when what the tutorial knows of it does ([remember]): the crosses read
     * before a look were left as they were after it.
     */
    fun drawHints(p: Project) {
        showHint(p.drums.steps)
        TutoHints.notes = ghostNotes(p)
        TutoHints.strays = strays(p)
        TutoHints.acid = acidHints(p)
        TutoHints.erase = toErase(p)
        TutoHints.sendNote = sendNote(p)
        nextStrip(p)
    }

    private var nextStripJob: Job? = null

    /**
     * T18-14 (second seat a): « Accords » lowered, the line still asked for « Accords ». Once the fader rests
     * ([STRIP_NEXT_MS]), it goes on to the next one the step asks for. The words only: the page, the tab and the ring stay
     * where they are (fresh review: the page left under the finger, the Mix came back over another tab); « Y aller » goes there.
     */
    private fun nextStrip(p: Project) {
        nextStripJob?.cancel()
        val (was, name) = TutoHints.stripNamed ?: return
        fun next(q: Project): TutoGo? = _ui.value?.takeIf { it.demo == null && it.current.id !in it.progress.done }
            ?.let { goFor(it.current, q, spot = true) }?.takeIf { it.strip != null && it.strip != was }
        if (next(p) == null) return
        nextStripJob = own.launch {
            delay(STRIP_NEXT_MS)
            val go = next(project.value) ?: return@launch
            val ch = go.strip ?: return@launch
            val named = stripName(project.value, ch).takeIf { it != "?" } ?: return@launch
            val u = _ui.value ?: return@launch
            // The user has not asked for that fader (another line shows): nothing moves.
            if (u.made != com.pocketstudio.model.i18n.tr(LOWER_STRIP, name)) return@launch
            TutoHints.stripNamed = ch to named
            _ui.value = u.copy(made = com.pocketstudio.model.i18n.tr(LOWER_STRIP, named))
        }
    }

    /** C18T-N11: the 303 line the current step asks for, written at once (one « Annuler »): the step ticks. */
    private fun writeAcid() {
        val u = _ui.value ?: return
        val t = target ?: return
        if (u.current.check != "notes:acid") return
        endDemoNow()
        if (warnsAcid(u.current, t, u.progress.level, acidButton())) return
        writingAcid { edit { TutoChecks.show(u.current, this, t, u.progress.level) ?: this } }
        look()
    }

    /** [line] as heard when a button of the 303 wrote it, and the cells of it that play the user's own notes all the same ([kept]: locked). */
    private class AcidWritten(val line: List<Triple<Int, Boolean, Boolean>?>, val kept: Set<Int>)

    /** A 303 line as heard, a cell each: its pitch, its accent and its slide; null when silent. */
    private fun heard(a: com.pocketstudio.model.AcidPattern): List<Triple<Int, Boolean, Boolean>?> =
        a.steps.take(a.length).map { st -> if (st.gate) Triple(TutoTarget.acidPitch(a.root, st), st.accent, st.slide) else null }

    /** The cells of the 303 line played now whose note is the user's: all of them, but in a line a button has written. */
    private fun acidMine(): Set<Int> = heard(project.value.acid).let { line ->
        line.indices.filterTo(mutableSetOf()) { line[it] != null && acidWritten.let { w -> w == null || w.line != line || it in w.kept } }
    }

    /** P-11, S-n11-4: the step done, [invent] writes a line of the 303's own, once the user's is said lost. */
    private fun writeAgain(invent: () -> Unit) {
        val u = _ui.value ?: return invent()
        val t = target ?: return invent()
        endDemoNow()
        if (warnsAcid(u.current, t, u.progress.level, acidButton(), invents = true)) return
        writingAcid(invent)
    }

    /** [write] the 303's line: what it changed is the button's own; a line it left as it was, a locked note it kept stay the user's. */
    private fun writingAcid(write: () -> Unit) {
        val before = heard(project.value.acid)
        val mine = acidMine()
        write()
        val a = project.value.acid
        val after = heard(a)
        if (after != before) acidWritten = AcidWritten(after, mine.filterTo(mutableSetOf()) { it in a.locked && after.getOrNull(it) == before[it] })
    }

    /**
     * P-11, S-n11-4: whether the line written by the user would lose notes to the one asked: said once, naming the
     * button touched ([button]); the next touch, the line the same and the words still there, goes on. False when nothing is lost
     * ([invents]: the button writes another line than the one asked, round the locked notes).
     */
    private fun warnsAcid(step: TutoStep, t: TutoTarget, level: TutoLevel, button: String, invents: Boolean = false): Boolean {
        if (step.check != "notes:acid") return false
        val own = project.value.acid
        val mine = acidMine()
        val lost = if (invents) mine.any { it !in own.locked } || (mine.isNotEmpty() && acidWritten?.line != heard(own))
        // The line asked there already, [TutoChecks.show] has nothing to write.
        else TutoChecks.show(step, project.value, t, level)?.acid?.let { asked ->
            val (now, then) = heard(own) to heard(asked)
            mine.any { then.getOrNull(it) != now[it] }
        } ?: false
        val warned = acidWarned
        if (!lost || (warned == step.id to own && _ui.value?.made == acidWarning)) {
            acidWarned = null
            // Told and accepted: the words go with the line.
            if (acidWarning != null) _ui.value = _ui.value?.let { if (it.made == acidWarning) it.copy(made = null) else it }
            acidWarning = null
            return false
        }
        val said = com.pocketstudio.model.i18n.tr("Ta ligne 303 va être remplacée. Touche encore « %s » pour continuer (« Annuler » la remet).", button)
        acidWarned = step.id to own
        acidWarning = said
        _ui.value = _ui.value?.copy(made = said, open = true)
        return true
    }

    /** The words of the 303's button (RhythmScreen's « Nouvelle ligne », simple or not). */
    private fun acidButton(): String =
        if (com.pocketstudio.app.settings.SettingsStore.state.value.simpleMode) com.pocketstudio.model.i18n.tr("Écris-moi une ligne")
        else com.pocketstudio.model.i18n.tr("Génère-moi un pattern")

    /** The dotted notes of a melodic step on its track ([TutoChecks.ghostNotes]), null when none. */
    fun ghostNotes(p: Project): Pair<Int, List<com.pocketstudio.model.Note>>? {
        val u = _ui.value ?: return null
        return target?.let { TutoPlay.notes(u.current, p, it) }
    }

    /**
     * « ▶ Écouter l'exemple » (again: it stops). A listening step is ticked once enough of the
     * example really went out ([GuideListenPlayer.heard]), never only because it started.
     */
    fun listen() {
        val u = _ui.value ?: return
        if (u.preparing || u.playing) {
            stopListening()
            return
        }
        val t = target ?: return
        val step = u.current
        stopDemo()
        pauseMusic()
        // L29-TUTO-1, TUTOA-34 (t9-12): « Exemple passé sans l'écouter. » said of the step before is not said of this one,
        // whose example the user now listens to.
        _ui.value = u.copy(preparing = true, failed = false, made = u.made.takeUnless { it == skippedLine() })
        listenJob = own.launch {
            val example = withContext(worker) { TutoChecks.example(step, t) }
            val pcm = example?.let { render(it) }
            // A render with nothing to hear is not played (it would say « Arrêter l'écoute » over silence).
            if (pcm == null || !audible(pcm)) {
                _ui.value = _ui.value?.copy(preparing = false, failed = true)
                return@launch
            }
            val frames = pcm.size / 2L
            val played = player.play(Pcm(pcm, 2, OfflineExport.SAMPLE_RATE)) {
                own.launch { _ui.value = _ui.value?.copy(playing = false) }
            }
            _ui.value = _ui.value?.copy(preparing = false, playing = played, failed = !played)
            if (!played) return@launch
            listenedStep = step.id
            // Ticked once half of it (or 2 s) went out to the speakers; nothing out after 3 s: said.
            val enough = minOf(frames / 2, 2L * OfflineExport.SAMPLE_RATE)
            var waited = 0L
            while (true) {
                val heard = player.heard()
                if (heard >= enough) {
                    if (step.listening) heardPart(step, EXAMPLE)
                    break
                }
                if (heard <= 0 && waited >= SILENT_MS) {
                    player.stop()
                    _ui.value = _ui.value?.copy(playing = false, failed = true)
                    break
                }
                if (_ui.value?.playing != true && heard < enough) break
                delay(LISTEN_POLL_MS)
                waited += LISTEN_POLL_MS
            }
        }
    }

    /** What the step after one left undone says ([move]). */
    private fun passedLine() = com.pocketstudio.model.i18n.tr("Étape passée sans la faire : elle reste à faire, la fin du tuto te la rappellera.")

    private fun skippedLine() = com.pocketstudio.model.i18n.tr("Exemple passé sans l'écouter.")

    fun stopListening() {
        listenJob?.cancel()
        listenJob = null
        player.stop()
        _ui.value = _ui.value?.copy(preparing = false, playing = false)
    }

    /**
     * Whether the current listening step can play the user's own music (« Écoute toute ta batterie »,
     * « Écoute ta boucle en entier »): the project already holds what its example plays.
     */
    fun mineToHear(p: Project = project.value): Boolean = _ui.value?.current?.let { mineFor(it, p) } == true

    /** The user's own music played long enough while a listening step is shown ([mineToHear]): it is ticked. */
    fun heardMine() {
        val u = _ui.value ?: return
        if (u.current.listening && mineFor(u.current, project.value)) heardPart(u.current, MINE)
    }

    /**
     * [part] of listening step [step] heard ([MINE] or [EXAMPLE]): ticked, but a step that says « ta
     * boucle, puis l'exemple » ([TutoStep.hearMine]) only once both were (testers, lot « tuto 4 »: it
     * was ticked on the user's loop alone); its example alone when the user has nothing to hear yet.
     */
    private fun heardPart(step: TutoStep, part: String) {
        val now = (heard?.takeIf { it.first == step.id }?.second.orEmpty()) + part
        heard = step.id to now
        val both = !step.hearMine || !mineFor(step, project.value) || (MINE in now && EXAMPLE in now)
        if (both) {
            tick(setOf(step.id), advance = false, bravo = false)
            // REP-TUTO-1, T12-11: both heard, « Écoute maintenant l'exemple » is said no more (it stayed under « Bravo »).
            if (leftToHear != null && _ui.value?.made == leftToHear) _ui.value = _ui.value?.copy(made = null)
            leftToHear = null
        }
        // L30-TUTO-2, TUTOB-56 (tour 6, seat D b): « Écouter ton résultat » heard, nothing said the step waits for the
        // example as well (« Suivant » guessed): what is left is said.
        else if (_ui.value?.current?.id == step.id) {
            leftToHear = if (MINE in now) com.pocketstudio.model.i18n.tr("Ton résultat est entendu. Écoute maintenant l'exemple pour finir l'étape.")
            else com.pocketstudio.model.i18n.tr("L'exemple est entendu. Écoute maintenant ton résultat pour finir l'étape.")
            _ui.value = _ui.value?.copy(made = leftToHear)
        }
    }

    // ---- inside ----

    private fun base(): Any? {
        val step = _ui.value?.current ?: return null
        val b = baseline?.takeIf { it.first == step.id } ?: return null
        // Tour 7 (seat d, House « Drop 2 »): the part the step changes made after the step began (« Créer la partie »):
        // its hits as made are what the step compares to (a null baseline never ticked, whatever was played).
        val now = TutoPlay.base(step, b.second, project.value)
        if (now !== b.second) baseline = step.id to now
        return now
    }

    private fun show(p: TutoProgress) {
        val course = TutoCourse.of(p.style) ?: return
        target = TutoTarget.of(p.style) ?: return
        // The course open at another level goes on: the hits on the shared pads are still the same lines'.
        // C18T-56, V1-115: opened again, it takes up what was saved with it.
        if (_ui.value?.progress?.style != p.style) memory = p.memory
        if (!p.active) return
        TutoPadEar.heard = padEar
        save(p, chapters = course.chaptersFor(p.level))
        look()
    }

    /** [p] saved and shown on its current step (the first not done when none is named); a new step opens the panel unless the user folded it, its « Bravo » kept while it stays. */
    private fun save(p: TutoProgress, chapters: List<TutoChapter> = _ui.value?.chapters.orEmpty(), bravo: Boolean = false, atEnd: Boolean = false) {
        val course = TutoCourse.of(p.style) ?: return
        val list = if (_ui.value?.progress?.level == p.level && chapters.isNotEmpty()) chapters else course.chaptersFor(p.level)
        val flat = list.flatMap { it.steps }
        val step = flat.firstOrNull { it.id == p.current } ?: flat.firstOrNull { it.id !in p.done } ?: flat.last()
        val chapter = list.indexOfFirst { step in it.steps }
        val before = _ui.value
        val moved = before?.current?.id != step.id
        // Tour 7 (seat d, V2): a step reached ticked whose part no longer holds what it asks (the « Montée » renamed, an
        // empty part given its name) is to do again: never « Déjà fait » on a tick kept from another part.
        val stale = moved && step.id in p.done && target?.let { TutoPlay.undone(step, project.value, it) } == true
        val saved = p.copy(current = step.id, done = if (stale) p.done - step.id else p.done)
        // C18T-29, V1-117: what is ticked and what is being written tell apart two lines of the same cells.
        if (moved && before != null && before.current.id !in saved.done) target?.let { memory = TutoChecks.left(memory, before.current, project.value, it) }
        store.save(projectId, remembering(saved))
        target = target?.at(saved.done, step, memory)
        if (moved) {
            skipSaid = null
            arrived = project.value
            tracksSeen = rolesOf(project.value)
            stopListening()
            stopDemo()
            baseline = step.check.takeIf { it.startsWith("changed:") }?.let { step.id to TutoPlay.arrive(step, project.value) }
            changedTicked = null
        }
        val kept = _ui.value
        val same = kept != null && !moved
        val need = target?.let { TutoPlay.button(step, project.value, it, base(), saved.level) }
        // T18-14 (fresh review): read again as long as it is finished; at the other level, with steps left, it is a course to do.
        val rereading = !atEnd && kept?.rereading == true && list.all { c -> c.steps.all { saved.settled(it, c) } }
        _ui.value = TutoUi(
            saved, list, chapter, list[chapter].steps.indexOf(step), open = if (same && !atEnd) kept!!.open else !userFolded || atEnd, bravo = bravo || (same && kept!!.bravo),
            preparing = same && kept!!.preparing, playing = same && kept!!.playing, failed = same && kept!!.failed,
            need = need, partEmpty = TutoPlay.emptyPart(project.value, need), firstPart = need != null || (same && kept!!.firstPart),
            demo = if (same) kept!!.demo else null, demoCells = if (same) kept!!.demoCells else null, fade = if (same) kept!!.fade else 0f,
            atEnd = atEnd || (same && kept!!.atEnd), made = if (same) kept!!.made.takeUnless { kept.tooSoon && kept.progress.level != saved.level } else null,
            reported = if (same) kept!!.reported else null,
            soon = if (same) kept!!.soon else null,
            // N20: a step reached done (ticked earlier, by the project or by the user) is said « Déjà fait ».
            // T18-14, V2-159: in a finished course read again, the step's words, not « Déjà fait » in their place.
            already = if (same) kept!!.already else step.id in saved.done && !rereading,
            note = noteFor(step, project.value), noteFirst = noteFirst(step, project.value), tooMany = tooManyFor(step, project.value), noEnding = noEndingFor(step, project.value),
            shown = if (same) kept!!.shown else null, handed = if (same) kept!!.handed else null,
            byUser = step.id !in heldBySong,
            rereading = rereading,
        )
        // L28 (SEA-09): « Touche une partie, puis sous « Longueur » »: the song's frame goes on the part, not on its ▶.
        TutoHints.partLength = step.check == "song:phrases"
        TutoHints.nextPart = TutoChecks.nextPartOf(step, project.value)
        // A step already done when it is reached (the key already right) is ticked at once.
        if (moved && before != null) look()
    }

    /**
     * Ticks [ids]; [advance] (« C'est fait », the user's own touch): on to the next step not done
     * when the current one is among them; [bravo]: « Bravo ! » on the current one, which stays.
     */
    private fun tick(ids: Set<String>, advance: Boolean, bravo: Boolean) {
        val u = _ui.value ?: return
        // v37.6, D1: « Quitter » touched in another studio's panel of this same project: this one is quit too, it
        // never writes the course open again.
        if (store.load(projectId)?.active == false) {
            _ui.value = null
            return
        }
        val done = u.progress.done + ids
        // Nothing new (a second look that found what the first already ticked): nothing moves.
        if (done == u.progress.done && !(advance && u.current.id in ids)) return
        val flat = u.chapters.flatMap { it.steps }
        val moveOn = advance && u.current.id in ids
        // Testers (lot « tuto 4 »): nothing left after this one, the end (what is left, or « Bravo »), never
        // back to the first step not done without a word.
        // REP-TUTO-1, RET-326/327: in the chapter of the map, the next part in the song's order, done or not (the Montée
        // heard before was jumped over).
        val after = u.chapters[u.chapter].takeIf { it.map }?.steps?.getOrNull(u.step + 1)
            ?: flat.drop(flat.indexOf(u.current) + 1).firstOrNull { it.id !in done }
        val next = if (moveOn) after ?: u.current else u.current
        // Tour 9, T31 (seat lotT/b): the share ticking the last step under a panel folded by « Je le fais » ended the course
        // folded, one line « Tuto fini : bravo ! » and no way on. The tick that finishes the course opens the end's card.
        val finishes = !u.finished && u.copy(progress = u.progress.copy(done = done)).finished
        save(u.progress.copy(done = done, current = next.id), bravo = bravo && !moveOn && u.current.id in ids, atEnd = (moveOn && after == null) || finishes)
        // L29-TUTO-1, TUTOA-34: the step shown, now done, is not said skipped (the line was the step before's).
        // REP-TUTO-1, T12-11: nor is what was left to hear asked for any more.
        // C18T-53, V1-130: nor the step before's (« Étape passée sans la faire »).
        if (!moveOn && u.current.id in ids && u.made != null && (u.made == leftToHear || u.made in listOf(skippedLine(), passedLine()))) _ui.value = _ui.value?.copy(made = null)
    }

    /**
     * Asks for a look at the project ([check]) as it will be when the look begins: at once when none is under way, else
     * once that one has answered. Never two at a time, never an answer out of its turn (CI 43425565244, 43448175188,
     * 43449478539: the looks were launched from each place that wanted one and worked side by side; on a slow phone an
     * answer about a project that was no more came last and took back what a newer one had said: « Déjà fait » lost,
     * the song's order never said, « Copier sur les mesures suivantes » gone until the next note).
     */
    private fun look() {
        asked.trySend(Unit)
    }

    /**
     * The looks asked for ([look]), one at a time. A look whose answer no longer counts ([check]: the step, the progress
     * or the project moved while it worked) is made again, on what is there now; a project that moved is looked at once
     * its edits have settled, as any edit is. A look that ticked steps is made again too: what is left on the step
     * shown (its button, its words) is said by a look that finds nothing new.
     */
    private suspend fun looks() {
        while (true) {
            asked.receive()
            while (true) {
                val p = project.value
                if (check(p)) break
                if (project.value.let { it !== p && it != p }) project.debounce(debounceMs).first()
            }
        }
    }

    /** C18T-N11, V1-117: whose hits [p] holds, for the looks to come; the dotted cells drawn again when that moves them. */
    private fun remember(p: Project, u: TutoUi) {
        val t = target ?: return
        val before = memory
        memory = TutoChecks.looked(memory, p, u.progress.done, u.current, t)
        if (memory != before) keepMemory()
        target = t.at(u.progress.done, u.current, memory)
        if (target !== t) drawHints(p)
    }

    /** C18T-56, V1-115: [p] as it is saved, with what the tutorial knows beyond its ticks. */
    private fun remembering(p: TutoProgress) = p.copy(memory = memory, emptyShare = emptyShare)

    /** [remembering] in the entry saved, the rest of it as it is (nothing saved: nothing to keep). */
    private fun keepMemory() {
        store.load(projectId)?.let { store.save(projectId, remembering(it)) }
    }

    /**
     * Every step whose detector holds now is ticked (a "changed:…" one only while it is shown); never during « Montre-moi ».
     * False: this look is to be made again ([looks]).
     */
    private suspend fun check(p: Project): Boolean {
        val share = p.guide.cards[TutoChecks.SHARED_CARD]?.takeIf { it.status == GuideStatus.DONE }
        if (share != null && share != emptyShare && TutoChecks.nothingToShare(p)) {
            emptyShare = share
            keepMemory()
        }
        val u = _ui.value ?: return true
        if (target == null || u.demo != null || demoJob != null) return true
        remember(p, u)
        val t = target ?: return true
        val base = base()
        val (seen, need) = withContext(worker) {
            u.chapters.flatMap { it.steps }.filter { s ->
                s.id !in u.progress.done && (!s.check.startsWith("changed:") || s.id == u.current.id) && TutoPlay.done(s, p, t, base) && !(s.check == "shared" && share == emptyShare)
            }.map { it.id }.toSet() to TutoPlay.button(u.current, p, t, base, u.progress.level)
        }
        // The tutorial quit, or « Montre-moi » begun meanwhile (its end asks for a look): nothing to say.
        val now = _ui.value?.takeIf { it.demo == null } ?: return true
        // The answer is about the step, the progress and the project it began on: one of them moved, it counts no more.
        if (now.progress != u.progress || target !== t || project.value.let { it !== p && it != p }) return false
        // C18T-53, V1-255: the song changed since « Suivant » too soon: the user is on the step again, its instruction back.
        // C18T-N11: worked on since, it is warned of again before it is left.
        // The warning may be off already (the panel folded, « Je le fais »): the change counts all the same.
        // P-11, S-n11-7: renamed only, it is the song the warning was read on.
        if (skipSaid == now.current.id && warnedAt.let { it !== p && it?.copy(name = p.name) != p }) {
            if (now.tooSoon) _ui.value = now.copy(made = null)
            skipSaid = null
        }
        // Tour 9, F043 (t9-43): the track the step asks for, made from « + Piste » (not its button): shown, its notes
        // on screen, as the step's own button does (the screen stayed on the drums).
        val tracks = rolesOf(p)
        val madeNow = tracksSeen?.let { seenBefore -> tracks.filter { (id, role) -> seenBefore[id] != role }.keys }.orEmpty()
        tracksSeen = tracks
        if (madeNow.isNotEmpty()) trackRole(u.current)?.let { TutoChecks.trackFor(p, it) }?.takeIf { it in madeNow }
            ?.let { _goes.tryEmit(TutoGo(notes = it, spot = false)) }
        // Only what is not ticked yet NOW (lot « tutoordre2 », CI 43448175188; since the looks are made one at a time and
        // an answer about a progress that moved is thrown away, that is all of what this look saw).
        val found = seen - now.progress.done
        // Never on by itself: the step stays with « Bravo », « Écouter ton résultat » and « Étape suivante ».
        if (found.isNotEmpty()) {
            // REP-TUTO-1, T12-12: only the step shown, the song changed since it was reached, is the user's own work.
            val own = _ui.value?.current?.id?.takeIf { it in found && arrived.let { a -> a == null || (a !== p && a != p) } }
            heldBySong = heldBySong + found - setOfNotNull(own)
            tick(found, advance = false, bravo = true)
            // N20: the step shown ticked with nothing changed since it was reached: the project held it already. The step
            // shown NOW, not the one this look began on (CI 43425565244: a look begun on the step before, answered after
            // the step was reached, ticked it and said nothing; the arrival's own look then found it ticked already).
            if (_ui.value?.current?.id in found && arrived.let { it != null && (it === p || it == p) }) _ui.value = _ui.value?.copy(already = true)
            // The Drop 2's bass written: what its button said (« à toi d'écrire ») is said no more under « Bravo ».
            if (u.current.id in found && u.current.check.startsWith("changed:") && _ui.value?.already != true) changedTicked = u.current.id
            if (u.current.id in found && (u.current.transpose != 0 || skipSaid == u.current.id || u.current.check.startsWith("song:"))) _ui.value = _ui.value?.copy(made = null)
        }
        // Tour 9, F037 (t9-42, t9-55): the step's work taken away while it is shown (Annuler took back the part it
        // made): to do again, its « Bravo » and what was made said no more, its button back.
        // C18T-56: the 303's step done, another line asked of « Écris-moi une ligne » is the user's own: nothing taken back.
        else if (_ui.value?.current?.id == u.current.id && u.current.id in now.progress.done &&
            !(u.current.check == "notes:acid" && TutoChecks.acidIsAnother(p, t)) && TutoPlay.takenBack(u.current, p, t, base().takeIf { changedTicked == u.current.id })) {
            changedTicked = null
            save(now.progress.copy(done = now.progress.done - u.current.id))
            _ui.value = _ui.value?.copy(bravo = false, already = false, made = null)
        }
        else if (_ui.value?.current?.id == u.current.id && (_ui.value?.need != need || _ui.value?.partEmpty != TutoPlay.emptyPart(p, need))) {
            _ui.value = _ui.value?.let { it.copy(need = need, partEmpty = TutoPlay.emptyPart(p, need), firstPart = it.firstPart || need != null) }
        }
        // REP-TUTO-4, DIALOG-61: the step's part shown at last, the line that sent there is said no more.
        if (otherPart != null && _ui.value?.current?.id == u.current.id && elsewhere(u.current) == null) {
            if (_ui.value?.made == otherPart) _ui.value = _ui.value?.copy(made = null)
            otherPart = null
        }
        // Tour 6, seat Da-3: the cells all hit, only their softness missing, the panel folded: it opens once on its words
        // (« appui long dessus, puis « Doux » »), which say what is left to do.
        if (found.isEmpty() && _ui.value?.current?.id == u.current.id && softSaid != u.current.id && TutoChecks.onlySoftnessMissing(u.current, p, t)) {
            softSaid = u.current.id
            // Lot 5 (T14 everywhere): words that only say « un coup doux » do not say how: said here.
            // Tuto restes 2: a note step's softness is set in the piano roll's « Force » lane, not by a long press.
            val (left, cells) = softLeft(u.current, p, t)
            // Tour 10, MIN-5: kept in French, shown in the app's language of the moment (TutoPanel's shownMade): the
            // language changed while the step is shown, the hint follows it.
            _ui.value = _ui.value?.let { if (it.made != null) it.copy(open = true) else it.copy(open = true, made = left, softCells = cells, softPerBar = p.stepsPerBar) }
        }
        // T14-TUTO-4, T14 N3: one of the cells named softened, the hint names those left (never an empty list).
        else if (found.isEmpty() && _ui.value?.current?.id == u.current.id && softSaid == u.current.id && _ui.value?.made in SOFT_HINTS &&
            TutoChecks.onlySoftnessMissing(u.current, p, t)) {
            val (left, cells) = softLeft(u.current, p, t)
            if (_ui.value?.made != left || _ui.value?.softCells != cells) _ui.value = _ui.value?.copy(made = left, softCells = cells, softPerBar = p.stepsPerBar)
        }
        // The softness made since: the step ticks, its « Bravo » not taken by the hint.
        if (u.current.id in found && _ui.value?.made in SOFT_HINTS) _ui.value = _ui.value?.copy(made = null)
        // L29-TUTO-2, TUTOA-65 (tour 9: every dotted cell hit, not a word of the rolls ×3 and the triplets left): the
        // cells whose roll or triplet is still to make are named, the folded panel opened once; gone once all made.
        if (_ui.value?.current?.id == u.current.id && u.current.id !in found && (_ui.value?.made == null || _ui.value?.made == ROLLS_LEFT)) {
            val left = rollsHintOf(u.current, p, t)
            val ui = _ui.value
            if (left == null) { if (ui?.made == ROLLS_LEFT) _ui.value = ui.copy(made = null) }
            else if (ui != null && (ui.made != ROLLS_LEFT || ui.softCells != left.second || ui.tripletCells != left.third))
                _ui.value = ui.copy(made = ROLLS_LEFT, softCells = left.second, tripletCells = left.third, softPerBar = p.stepsPerBar, open = ui.open || ui.made != ROLLS_LEFT)
        }
        if (u.current.id in found && _ui.value?.made == ROLLS_LEFT) _ui.value = _ui.value?.copy(made = null)
        // The step's note follows the project (the tempo once set: nothing more to say).
        if (_ui.value?.current?.id == u.current.id) {
            val (n, many, end) = Triple(noteFor(u.current, p), tooManyFor(u.current, p), noEndingFor(u.current, p))
            TutoHints.nextPart = TutoChecks.nextPartOf(u.current, p)
            val first = noteFirst(u.current, p)
            _ui.value?.let { if (it.note != n || it.noteFirst != first || it.tooMany != many || it.noEnding != end) _ui.value = it.copy(note = n, noteFirst = first, tooMany = many, noEnding = end) }
        }
        // Testers (lot « tuto 5 »: seven parts in a wrong order, not a word): what is missing, or where the order goes wrong.
        // The durations too: they are not ticked while the order is wrong.
        if (found.isEmpty() && u.current.check.startsWith("song:") && _ui.value?.current?.id == u.current.id && p.song.isNotEmpty()) {
            val (wanted, have) = TutoChecks.orderOf(u.current, p)
            val said = if (wanted != have) orderText(u.current, p) else null
            if (said != null && _ui.value?.made != said) _ui.value = _ui.value?.copy(made = said)
        }
        // Lot L01, SONS-05: a 303 line written, not the one asked: what to fix is said, and follows the line (never over
        // another word); the line right, the step ticks and it is said no more.
        if (u.current.check == "notes:acid" && _ui.value?.current?.id == u.current.id) {
            val said = if (u.current.id in _ui.value?.progress?.done.orEmpty()) null else TutoChecks.acidToFix(p, t)?.let { acidFixText(it, p.stepsPerBar) }
            val made = _ui.value?.made
            // The line changed since the warning: what is to fix in it is said again.
            val old = made == acidWarning && acidWarned?.second != p.acid
            if (said != made && (made == null || made == acidSaid || old)) {
                acidSaid = said
                _ui.value = _ui.value?.copy(made = said)
            }
        }
        return found.isEmpty() || _ui.value?.progress == u.progress
    }

    /** The hint of a step whose softness alone is missing ([SOFT_HINTS]) and the cells it names (T14 N3, REV-275). */
    private fun softLeft(step: TutoStep, p: Project, t: TutoTarget): Pair<String, List<Int>> = softLeftOf(step, p, t)

    private fun audible(pcm: FloatArray): Boolean {
        var peak = 0f
        for (v in pcm) { val a = kotlin.math.abs(v); if (a > peak) peak = a; if (peak >= AUDIBLE) return true }
        return false
    }

    companion object {
        /** Lot L01, TUTOA-26: « mesure 1 » in a card (its French source, what [TutoStep.textFor] gives). */
        private val BAR_NAMED = Regex("""\bmesure (\d+)\b""")

        /** P-11, S-n11-3: the 303's cell [index] as its card is titled: its number in its bar, the bar said from the second one. */
        private fun cellNumber(index: Int, perBar: Int): String {
            val (bar, cell) = index / perBar + 1 to index % perBar + 1
            return if (bar == 1) com.pocketstudio.model.i18n.tr("n° %s", cell.toString())
            else com.pocketstudio.model.i18n.tr("n° %1\$s (mesure %2\$d)", cell.toString(), bar)
        }

        /** Lot L01, SONS-05: « Ta ligne 303 n'est pas encore celle demandée. À revoir : notes 2, accents 5. » */
        internal fun acidFixText(f: TutoChecks.AcidFix, perBar: Int = 16): String {
            val items = listOfNotNull(
                f.notes.takeIf { it > 0 }?.let { com.pocketstudio.model.i18n.tr("notes : %d", it) },
                f.accents.takeIf { it > 0 }?.let { com.pocketstudio.model.i18n.tr("accents : %d", it) },
                f.slides.takeIf { it > 0 }?.let { com.pocketstudio.model.i18n.tr("slides : %d", it) },
                // Lot C18T-53, V1-256: a step to leave silent, by the number its card shows (P-11: « Mesure 2 · case 3 »).
                f.extra.takeIf { it.isNotEmpty() }?.let { e ->
                    com.pocketstudio.model.i18n.trCount(e.size, "case à vider : %s", "cases à vider : %s", listedIn(e.map { cellNumber(it, perBar) }))
                },
            )
            // C18T-N11: a beginner did not find how a cell is emptied: the crossed one, by a touch.
            return com.pocketstudio.model.i18n.tr("Ta ligne 303 n'est pas encore celle demandée. À revoir : %s.", listedIn(items)) +
                if (f.extra.isEmpty()) "" else " " + com.pocketstudio.model.i18n.tr("Touche une case barrée pour la vider.")
        }

        /** [listed]'s words, for the companion's own lines too (lot L32, REV-252: « イントロ, Aメロ » in Japanese). */
        internal fun listedIn(items: List<String>, lang: com.pocketstudio.model.i18n.Lang = com.pocketstudio.model.i18n.I18n.lang): String =
            items.joinToString(
                when (lang) {
                    com.pocketstudio.model.i18n.Lang.ZH_CN, com.pocketstudio.model.i18n.Lang.JA -> "、"
                    com.pocketstudio.model.i18n.Lang.AR -> "، "
                    else -> ", "
                },
            )

        /** Where [have] (the user's parts) stands against [wanted] (the order a step asks for), as [orderText] says it. */
        internal fun orderLine(wanted: List<String>, have: List<String>, parts: List<String>? = null): String {
            // C18T-53, V1-259: no button makes a « Fin » either while the project ([parts], its parts' names) has none: a
            // course's song ends on its Intro played again.
            val noEnding = parts != null && com.pocketstudio.model.tuto.TutoTarget.ENDINGS.none { it in parts }
            // Tour 9, F078: a course's « Outro » is no part the user can add: it is made with the Intro button
            // (« puis Intro pour l'Outro », as TutoChecks counts it); a « Fin » keeps its name (« Ajouter une fin »).
            val button = { l: String ->
                if (l in com.pocketstudio.model.tuto.TutoTarget.ENDINGS && (noEnding || l !in com.pocketstudio.model.Scene.SECTIONS)) "Intro" else l
            }
            val shown = { l: String -> com.pocketstudio.model.Scene.shownLabel(button(l)) }
            val k = have.indices.firstOrNull { have[it] != wanted.getOrNull(it) }
            return when {
                k == null -> com.pocketstudio.model.i18n.tr("Encore : %s.", listedIn(wanted.drop(have.size).map(shown)))
                k == 0 -> com.pocketstudio.model.i18n.tr("Pas dans l'ordre : le morceau commence par « %s ».", shown(wanted[0]))
                else -> com.pocketstudio.model.i18n.tr("Pas dans l'ordre : après « %1\$s » vient « %2\$s ». Le menu ⋮ d'une partie la retire, ou en insère une autre après.", shown(wanted[k - 1]), shown(wanted[k]))
            }
        }

        /**
         * What « Suivant » says on a step left undone: what the song will miss ([TutoStep.skip]), and that a second touch goes on.
         * Lot L01, SONS-05: a 303 line written, not the one asked: what to fix ([fix]), never « Sans 303 ».
         */
        internal fun skipText(s: TutoStep, fix: TutoChecks.AcidFix?, perBar: Int = 16): String =
            (fix?.let { acidFixText(it, perBar) } ?: if (s.skip.isNotEmpty()) tutoText(s.skip) else com.pocketstudio.model.i18n.tr("Cette étape n'est pas encore faite.")) +
                " " + com.pocketstudio.model.i18n.tr(NEXT_AGAIN)

        /** The end of what « Suivant » says on a step left undone ([skipText], [TutoUi.tooSoon]). */
        internal const val NEXT_AGAIN = "Touche encore « Suivant » pour la passer quand même."

        /** What is left once a drum step's cells are all hit but its soft ones too loud (lot 5, T14 everywhere). */
        internal const val SOFT_LEFT = "Il reste à adoucir des coups : appui long sur le coup, puis « Doux »."

        /** The same for a note step ([TutoChecks.notesNuanced]): its strength is the « Force » lane under the grid. */
        internal const val SOFT_NOTES_LEFT = "Il reste à adoucir des notes : dans le couloir « Force » sous la grille, glisse vers le bas sous chaque note douce."

        /** T14-TUTO-4, T14 N3: the same, naming the cells to soften (« ne dit pas lesquelles »); %s: [cellsText]. */
        internal const val SOFT_CELLS_LEFT = "Il reste à adoucir les coups des cases %s : appui long sur chacun, puis « Doux »."

        /** C18T-29, V1-021: [SOFT_CELLS_LEFT] for two cells or more: one gesture softens them all. */
        internal const val SOFT_CELLS_ALL = "Il reste à adoucir les coups des cases %s : appui long sur l'un d'eux, puis « Tous doux »."

        /**
         * REV-275: a soft note stacked with a loud one on the same start (a mixed chord): the « Force » lane sets every
         * note of that start, unless one is selected first.
         */
        internal const val SOFT_CHORD_LEFT =
            "Il reste à adoucir une note d'un accord : touche « ⬚ Sélectionner », puis la note douce, puis glisse vers le bas sous elle dans le couloir « Force »."

        /** A bar of [cellsText] when the loop has more than one (« mesure 2 : 5, 13 »). */
        internal const val SOFT_BAR = "mesure %1\$d : %2\$s"

        /**
         * L29-TUTO-2, TUTOA-65: a rolls step's dotted cells all hit, some roll or triplet still to make: the cells
         * named ([TutoUi.softCells] the rolls, [TutoUi.tripletCells] the triplets), each a line of [ROLLS_CELLS] / [TRIPLET_CELLS].
         */
        internal const val ROLLS_LEFT = "Il reste des roulements ou des triolets à poser."
        internal const val ROLLS_CELLS = "Roulement à poser, %s : appui long sur la case, puis « Roulement »."
        internal const val TRIPLET_CELLS = "Triolet à poser, %s : appui long sur la case, puis « Triolet » › « 3 sur 2 cases »."

        /** [ROLLS_CELLS]' and [TRIPLET_CELLS]' cells: of a one-bar loop, else bar by bar (the hint names bar 2's « 10 », not « 26 »). */
        internal const val PLACES = "cases %s"
        internal const val BAR_PLACES = "mesure %1\$d, cases %2\$s"

        /** The hints [TutoPanel] translates when shown (MIN-5): kept in French in [TutoUi.made]. */
        internal val SOFT_HINTS = setOf(SOFT_LEFT, SOFT_NOTES_LEFT, SOFT_CELLS_LEFT, SOFT_CHORD_LEFT)

        /** The fader at rest before the line goes on to the next one. */
        private const val STRIP_NEXT_MS = 800L

        /** « Je le fais » on a volumes step: the ringed fader, named, and the gesture to make. */
        internal const val LOWER_STRIP = "Glisse vers le bas le curseur entouré : « %s »."
        /** REP-TUTO-4, DIALOG-61: where « Je le fais » works when that is not the part shown. */
        internal const val OTHER_PART = "Ce geste se fait dans la partie « %s »."

        /** [made] as shown: a soft hint in the app's language of the moment, any other text as made. */
        fun shownMade(made: String?): String? = made?.let { if (it in SOFT_HINTS) com.pocketstudio.model.i18n.tr(it) else it }

        /** Lot REP-FILTRE: [shownMade] only reports what was done: the step's words come first. */
        fun onlyReports(ui: TutoUi): Boolean = !ui.tooSoon && ui.made != null && ui.made == ui.reported

        /** [TutoUi.made] as shown, with the cells [SOFT_CELLS_LEFT] names. */
        fun shownMade(ui: TutoUi): String? =
            if (ui.tooSoon) skipText(ui.current, ui.soon?.fix, ui.soon?.perBar ?: 16)
            else if (ui.made == ROLLS_LEFT) rollsText(ui)
            else if (ui.made == SOFT_CELLS_LEFT) com.pocketstudio.model.i18n.tr(if (ui.softCells.size > 1) SOFT_CELLS_ALL else SOFT_CELLS_LEFT, cellsText(ui.softCells, ui.softPerBar)) else shownMade(ui.made)

        /** [cells] (loop cells from 0) as the grid numbers them: from 1 in each bar, the bar said when past the first. */
        internal fun cellsText(cells: List<Int>, perBar: Int, lang: com.pocketstudio.model.i18n.Lang = com.pocketstudio.model.i18n.I18n.lang): String {
            val per = perBar.coerceAtLeast(1)
            val bars = cells.sorted().groupBy { it / per }
            if (bars.keys.all { it == 0 }) return listedIn(cells.sorted().map { (it + 1).toString() }, lang)
            return bars.entries.joinToString(if (lang == com.pocketstudio.model.i18n.Lang.AR) "؛ " else "; ") { (b, cs) ->
                com.pocketstudio.model.i18n.tr(SOFT_BAR, b + 1, listedIn(cs.map { (it % per + 1).toString() }, lang))
            }
        }

        /** TUTOA-65: [ROLLS_LEFT] as shown, a line for the rolls and one for the triplets left. */
        private fun rollsText(ui: TutoUi): String = listOfNotNull(
            ui.softCells.takeIf { it.isNotEmpty() }?.let { com.pocketstudio.model.i18n.tr(ROLLS_CELLS, placesText(it, ui)) },
            ui.tripletCells.takeIf { it.isNotEmpty() }?.let { com.pocketstudio.model.i18n.tr(TRIPLET_CELLS, placesText(it, ui)) },
        ).ifEmpty { listOf(com.pocketstudio.model.i18n.tr(ROLLS_LEFT)) }.joinToString("\n")

        /** [cells] as [PLACES] or [BAR_PLACES]: bar by bar when the hint names a cell past the first bar. */
        private fun placesText(cells: List<Int>, ui: TutoUi): String {
            val per = ui.softPerBar.coerceAtLeast(1)
            val lang = com.pocketstudio.model.i18n.I18n.lang
            if ((ui.softCells + ui.tripletCells).all { it < per }) return com.pocketstudio.model.i18n.tr(PLACES, listedIn(cells.sorted().map { (it + 1).toString() }, lang))
            return cells.sorted().groupBy { it / per }.entries.joinToString(if (lang == com.pocketstudio.model.i18n.Lang.AR) "؛ " else "; ") { (b, cs) ->
                com.pocketstudio.model.i18n.tr(BAR_PLACES, b + 1, listedIn(cs.map { (it % per + 1).toString() }, lang))
            }
        }

        /** TUTOA-65: the hint of a rolls step whose cells are hit but some roll or triplet missing, its roll cells and triplet cells (from 0). */
        internal fun rollsHintOf(step: TutoStep, p: Project, t: TutoTarget): Triple<String, List<Int>, List<Int>>? =
            TutoChecks.rollsLeft(step, p, t)?.let { (rolls, triplets) -> Triple(ROLLS_LEFT, rolls.map { it - 1 }, triplets.map { it - 1 }) }

        /** [softLeft], for tests: the hint of [step] and the cells it names. */
        internal fun softLeftOf(step: TutoStep, p: Project, t: TutoTarget): Pair<String, List<Int>> = when {
            step.check.startsWith("notes:") -> (if (TutoChecks.softInMixedChord(step, p, t)) SOFT_CHORD_LEFT else SOFT_NOTES_LEFT) to emptyList()
            else -> TutoChecks.softCellsLeft(step, p, t).map { it - 1 }.let { if (it.isEmpty()) SOFT_LEFT to it else SOFT_CELLS_LEFT to it }
        }

        /** A send counts from here (as [TutoChecks.done]). */
        private const val SENT = 0.05f

        /** The knobs a "changed:synth:<role>:<KNOB>+<KNOB>" check names (the course's names, as [TutoChecks]). */
        private val KNOBS = mapOf(
            "CUTOFF" to com.pocketstudio.model.SynthPatch.CUTOFF, "RESONANCE" to com.pocketstudio.model.SynthPatch.RESONANCE,
            "OSC2_DETUNE" to com.pocketstudio.model.SynthPatch.OSC2_DETUNE, "GLIDE" to com.pocketstudio.model.SynthPatch.GLIDE,
            "A_ATTACK" to com.pocketstudio.model.SynthPatch.A_ATTACK, "UNISON_DETUNE" to com.pocketstudio.model.SynthPatch.UNISON_DETUNE,
        )

        /** How long each frame of « Montre-moi » shows: a melodic one's notes slower (about 8 s in all, at most 0.7 s each), at [frameMs]'s pace. */
        internal fun demoFrameMs(melodic: Boolean, frames: Int, frameMs: Long = FRAME_MS): Long =
            // n° 20 (« trop rapide et sans montrer »): a gesture at a time, about 1 to 1.5 s each; a long one
            // (sixteen hats) a little quicker, never under [GESTURE_MIN_MS], about [DEMO_SHOWN_MS] in all.
            (DEMO_SHOWN_MS * frameMs / FRAME_MS / frames.coerceAtLeast(1))
                .coerceIn(GESTURE_MIN_MS * frameMs / FRAME_MS, (if (melodic) NOTE_FRAME_MAX else FRAME_MS) * frameMs / FRAME_MS)

        /**
         * n° 20: how « Montre-moi »'s finger moves on [check]'s control: a knob or a send turned up, a curve
         * drawn, slides right; a fader lowered slides down; anything else is a touch (null).
         */
        fun dragOf(check: String): TutoDrag? = when {
            check == "changed:volumes" || check.startsWith("changed:volumes:") -> TutoDrag.DOWN
            check.startsWith("changed:synth:") || check.startsWith("send:") || check == "automation" || check.startsWith("automation:") -> TutoDrag.RIGHT
            else -> null
        }

        internal fun knobsOf(check: String): List<Int> =
            check.removePrefix("changed:synth:").substringAfter(':', "").split('+').mapNotNull { KNOBS[it.trim()] }

        /** The bars of a tutorial example (each half of a before / after). */
        const val EXAMPLE_BARS = 8

        /** The key step's own sheet (« Gamme » and « Tonique »). */
        const val KEY_SPOT = "tuto.key"
        /** The song's « Ajouter : » buttons ([com.pocketstudio.app.guide.GuideNav]). */
        const val SONG_ADD_SPOT = "song.add"
        /** « Ajouter : » when it is on the screen, else the parts' list or the view switch (F034). */
        const val SONG_MAKE_SPOT = "song.make"
        private val DRUM_ROLES = TutoChecks.DRUM_ROLES.toSet()

        /**
         * Whether listening step [s] can play the user's own music: every instrument its example
         * plays has notes in [p] and at least half its drum sounds have hits (« ta batterie »
         * after the drums, « ta boucle » after the Groove; never the examples of what comes next).
         */
        fun mineFor(s: TutoStep, p: Project): Boolean {
            if (!s.listening) return false
            val (kind, list) = s.listen.split(':', limit = 2).takeIf { it.size == 2 }?.let { it[0] to it[1].split(',').map(String::trim) } ?: return false
            if (kind != "drums" && kind != "parts") return false
            val (drums, melodic) = list.partition { it in DRUM_ROLES }
            // The hats count with the open one; « perc » is any other pad of the kit but the crash.
            val known = setOf(0, 1, 2, 3, 4, 5, 6, TutoChecks.CRASH_LANE)
            fun hit(lanes: (Int) -> Boolean) = (p.allScenes.map { it.drums } + p.drums).any { d -> d.lanes.withIndex().any { (i, l) -> lanes(i) && l.hits.isNotEmpty() } }
            val drumsHeard = drums.count { role -> if (role == "perc") hit { it !in known } else TutoChecks.laneOf(role).let { lane -> hit { it == lane } } }
            val melodicHeard = melodic.all { role -> TutoChecks.trackFor(p, role)?.let { id -> p.allScenes.any { sc -> (if (id == 0) sc.synthNotes else sc.trackNotes[id])?.notes?.isNotEmpty() == true } || p.track(id).notes.notes.isNotEmpty() } == true }
            return melodicHeard && (drums.isEmpty() && melodic.isNotEmpty() || drums.isNotEmpty() && drumsHeard * 2 >= drums.size && drumsHeard > 0)
        }

        private const val MINE = "mine"
        private const val EXAMPLE = "example"

        /** A gesture of « Montre-moi » (a cell touched): about a second (n° 20). */
        const val FRAME_MS = 1000L
        /** A demonstration: about this long in all, each gesture at least [GESTURE_MIN_MS], a note at most [NOTE_FRAME_MAX] ms. */
        private const val DEMO_SHOWN_MS = 12000L
        const val GESTURE_MIN_MS = 700L
        const val NOTE_FRAME_MAX = 1500L
        /** Before the first gesture: the screen scrolls to its place. */
        private const val LEAD_MS = 900L
        const val HOLD_MS = 3200L
        const val FADE_MS = 700L
        /** L30-TUTO-2, TUTOB-53: how long after « Montre-moi » hands over a « Suivant » is taken as the finger going for « Arrêter ». */
        const val DEMO_END_GRACE_MS = 1200L
        /** REP-TUTO-1, RET-326: under this, two touches on « Suivant » are one double touch. */
        const val TWICE_MS = 500L
        private const val FADE_TICK = 50L
        private const val LISTEN_POLL_MS = 100L
        /** Nothing went out this long after « Écouter l'exemple »: it says so rather than pretend. */
        const val SILENT_MS = 3000L
        /** A peak under -60 dBFS: nothing to hear. */
        private const val AUDIBLE = 0.001f

        /** Before / after of an example: two renders one after the other. */
        fun joined(before: FloatArray?, after: FloatArray): FloatArray =
            if (before == null) after else LearnViewModel.join(listOf(before, after), LearnViewModel.GAP_FRAMES).first
    }
}
