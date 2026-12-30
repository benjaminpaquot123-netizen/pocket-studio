package com.pocketstudio.app.guide

import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectSession
import com.pocketstudio.model.guide.GuideActions
import com.pocketstudio.model.guide.GuideAnalyzer
import com.pocketstudio.model.guide.GuideCard
import com.pocketstudio.model.guide.GuideCardStatus
import com.pocketstudio.model.guide.GuideFact
import com.pocketstudio.model.guide.GuideOutcome
import com.pocketstudio.model.guide.GuideProposal
import com.pocketstudio.model.guide.GuideReport
import com.pocketstudio.model.guide.GuideSheet
import com.pocketstudio.model.guide.GuideStages
import com.pocketstudio.model.guide.GuideStatus
import com.pocketstudio.model.guide.guideText
import com.pocketstudio.model.guide.guideTracks
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.i18n.trCount
import com.pocketstudio.model.Buses
import com.pocketstudio.model.EffectType
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** An option of a card as the panel shows it; [opens]: the screen it opens instead of changing the song (« Voir le réglage »). */
data class GuideOptionUi(
    val id: String, val label: String, val why: String, val value: String?, val opens: String?, val refused: Boolean,
    /** It changes the song. */
    val edits: Boolean = false,
    /** Its change can be heard with and without before it is applied (▶; not the master's target nor curves elsewhere: G2 review). */
    val heard: Boolean = edits,
    /** G4: a check to hear ("mono", "phone", "reference"): the option itself plays it. */
    val listen: String? = null,
    /** It only puts the card off (« Plus tard »): a way out, never the thing to do (tour 6, G3). */
    val later: Boolean = false,
)

/**
 * G4: one effect the assistant (or anyone) put on a track, as « Voilà ce que j'ai mis » lists it:
 * the track, the effect's name and its why, whether it is set aside ([off]), and the option that
 * retires it or puts it back ([option], heard first with ▶ like any other).
 */
data class GuideFxUi(val track: String, val trackName: String, val name: String, val why: String, val off: Boolean, val option: String)

/** A card as the panel shows it (texts in the interface's language, everyday words in the Mode simple). */
data class GuideCardUi(
    val id: String,
    val stage: Int,
    val target: String,
    val kind: String,
    val title: String,
    val why: String,
    val options: List<GuideOptionUi>,
    val elsewhere: List<GuideOptionUi>,
    val lexicon: String,
    val status: GuideStatus,
    val alert: Boolean,
    /** Its choice can be undone (« Annuler mon choix »): it changed the song and that change is still there. */
    val undoable: Boolean,
    /** G3: the track it is about ([com.pocketstudio.model.guide.GuideTrack.key]) and its name, for « La fiche de la piste » (null: the song). */
    val sheet: String? = null,
    val sheetName: String = "",
    /** G4: the effects it is about (stage 3), track by track. */
    val effects: List<GuideFxUi> = emptyList(),
    /** G4: what the analysis reads in the song about it (« En mono, le morceau ne perd que 0,8 dB »), in the interface's language. */
    val heard: List<String> = emptyList(),
    /** Its stage's title, in everyday words in the Mode simple. */
    val stageTitle: String = GuideStages.title(stage),
)

/** A line of the plan: a card, its status (faite ✓, sautée ⟶, à revoir ↺), ticked by the analysis or decided. */
data class GuidePlanItem(val id: String, val title: String, val status: GuideStatus, val auto: Boolean)

/** A stage of the plan, folded under its title, with its cards (the applicable ones). */
data class GuideStageUi(val stage: Int, val title: String, val items: List<GuidePlanItem>) {
    val done: Int get() = items.count { it.status.done }
    val settled: Boolean get() = items.all { it.status.settled }
}

/** What the Guide's panel (G2) binds to: « Où on en est », the card, the plan, the track sheets. */
data class GuideUi(
    /** True until the first analysis is in. */
    val loading: Boolean = true,
    /**
     * F56, DIALOG-10: the language these texts are written in. Until the Guide writes them again
     * after a change of language, the bar shows no step rather than the old language's.
     */
    val lang: com.pocketstudio.model.i18n.Lang = com.pocketstudio.model.i18n.I18n.lang,
    val header: String = "",
    /** « Tu en étais à… », « Fait : … », « Reste : … ». */
    val summary: List<String> = emptyList(),
    val percent: Int = 0,
    val done: Int = 0,
    val total: Int = 0,
    val toDecide: Int = 0,
    val next: GuideCardUi? = null,
    val alerts: List<GuideCardUi> = emptyList(),
    val plan: List<GuideStageUi> = emptyList(),
    /** Every card of the plan, by id (to open one from the plan or a sheet). */
    val cards: Map<String, GuideCardUi> = emptyMap(),
    val sheets: List<GuideSheet> = emptyList(),
    val facts: List<GuideFact> = emptyList(),
    val simple: Boolean = false,
    /** Where [next] is in the plan (from 1; 0: an alert, or nothing left), for « Étape 12/34 ». */
    val step: Int = 0,
    /** The Mode simple: the other stages, folded under « Aller plus loin » (empty in the full app). */
    val further: List<GuideStageUi> = emptyList(),
    /** The Guide was last used a day ago or more: its panel opens on « où on en est ». */
    val back: Boolean = false,
    /** G4: the song is being measured (each track alone, mono, phone), and its measures are those of the song as it is. */
    val measuring: Boolean = false,
    val measured: Boolean = false,
)

/** A screen to open for an option (« Voir le réglage »): the spot ([com.pocketstudio.model.guide.GuideAction.spot]) and the track role. */
data class GuideOpen(val spot: String, val target: String)

/** The tag of a Guide's undo step (the session's [ProjectSession.undo] returns it). */
data class GuideEdit(val card: String, val what: String)

/**
 * The Guide's plumbing between the open project and its panel: the analysis runs again after each
 * change of the project (debounced, off the main thread) and is published as [ui]; the buttons
 * write the Guide's state, and the changes an option makes, through the session, one undo step
 * each, worked out off the main thread. [onEdited] gets the project as it was before each such
 * step (the engine and the playback follow it). No screen here: the panel binds to [ui] and calls
 * the actions.
 */
class GuideViewModel(
    private val session: ProjectSession,
    private val scope: CoroutineScope,
    private val worker: CoroutineDispatcher = Dispatchers.Default,
    private val clock: () -> Long = { clockForTest?.invoke() ?: System.currentTimeMillis() },
    private val debounceMs: Long = DEBOUNCE_MS,
    private val onEdited: (Project) -> Unit = {},
    /** G4: measures the song (the app's offline renders), null when it cannot. */
    private val measurer: (suspend (Project) -> com.pocketstudio.model.guide.GuideMeasures?)? = null,
    /** The song playing stops before a measure asked for (two things at once would load the phone). */
    private val pauseMusic: () -> Unit = {},
    /** False while a take records: no measure then (G4 review: the phone is busy, the take comes first). */
    private val canMeasure: () -> Boolean = { true },
    /** The song is playing: no measure starts by itself then (G5 review). */
    private val playing: () -> Boolean = { false },
    /**
     * Audit ultra round 1, n° 25 (seat B b: the big button seemed to do nothing, the next card looks alike): what a
     * choice did, said a moment with « Annuler » beside it (the app's « Fait : … »), never a line more in the panel.
     */
    private val said: (String) -> Unit = {},
    /** T12-05: the course's style, which sets a song without one's loudness target (as the mix and the share read it). */
    private val courseStyle: () -> String? = { null },
) {
    private val _ui = MutableStateFlow(GuideUi())
    val ui: StateFlow<GuideUi> = _ui.asStateFlow()

    private val _opens = MutableSharedFlow<GuideOpen>(extraBufferCapacity = 4)
    /** The screens the options ask to open. */
    val opens: SharedFlow<GuideOpen> = _opens.asSharedFlow()

    // No replay: a notice closed does not come back after a rotation or on another song (G2 review).
    private val _notices = MutableSharedFlow<String>(extraBufferCapacity = 4)
    /** What an action could not do, and why (« ce réglage a changé depuis… »), to show in a line. */
    val notices: SharedFlow<String> = _notices.asSharedFlow()

    private val simple = MutableStateFlow(false)
    /**
     * Tour 6, G2 (seats B c and F b): the interface's language. The panel's texts are worked out with the analysis, so a
     * new language brings it round again (the step stayed in the old one until the song changed).
     */
    private val language = MutableStateFlow(com.pocketstudio.model.i18n.I18n.lang)
    private val measuring = MutableStateFlow(false)
    /** T12-05: bumped when the course's style changes, so that the analysis runs again. */
    private val courseTicks = MutableStateFlow(0)
    /** One measure at a time: a balance asked for while one runs waits for it (G4 review). */
    private val measureLock = kotlinx.coroutines.sync.Mutex()
    /**
     * Every measure (and a balance waiting for one) runs under this parent: [cancelMeasure] stops them
     * all at once when the music starts or the panel closes (G5 review: one job overwritten by another survived).
     */
    private val measures = kotlinx.coroutines.SupervisorJob(scope.coroutineContext[Job])

    /** The last report, for the actions (null before the first analysis). */
    @Volatile private var report: GuideReport? = null
    @Volatile private var fullReport: GuideReport? = null
    private var job: Job? = null
    /** T17-61: the percentage shown, which what is added does not bring down. */
    private val progress = com.pocketstudio.model.guide.GuideProgress()

    /** How many analyses ran (tests). */
    @Volatile var analyses = 0
        private set

    init {
        start()
    }

    @OptIn(FlowPreview::class)
    private fun start() {
        job = scope.launch {
            // The language is not read below: [tr] reads the one in use. It is here so that a change of it runs this again.
            combine(session.project, simple, measuring, language, courseTicks) { p, s, m, _, _ -> Triple(p, s, m) }.debounce(debounceMs).collectLatest { (p, s, busy) ->
                if (p.style != null && p.guide.seen.isEmpty()) {
                    // An assistant's song the Guide sees for the first time: what each chain is now, quietly (not an undo step).
                    session.editQuietly { GuideActions.withBaseline(it) }
                    return@collectLatest  // the edit brings the project round again
                }
                val now = clock()
                // F56, DIALOG-10: the language the texts below are written in (read before the analysis runs).
                val lang = com.pocketstudio.model.i18n.I18n.lang
                // F56, CMA-63: a solo is someone listening on purpose: its card waits for the end of the plan.
                val read = soloWaits(p, now)
                val r = withContext(worker) { GuideAnalyzer.analyze(read, s, now, courseStyle = courseStyle()) }
                // The Mode simple folds the other stages under « Aller plus loin »: they come from the whole parcours.
                val full = if (s) withContext(worker) { GuideAnalyzer.analyze(read, false, now, courseStyle = courseStyle()) } else null
                // The song's sound signature once (a JSON of the whole song, G5 review): both checks read it.
                val (fresh, levels) = withContext(worker) {
                    val m = p.guide.measures
                    val same = m != null && m.signature != 0 && m.signature == com.pocketstudio.model.guide.GuideSignatures.sound(p)
                    (same && !m!!.partial) to same
                }
                analyses++
                report = r
                fullReport = full
                _ui.value = uiOf(r, p, full, now, levels).copy(percent = progress.shown(p, r.parcours.style, r.percent), lang = lang, measuring = busy, measured = fresh)
            }
        }
    }

    /** The Mode simple's cards and words (the settings say). */
    fun setSimple(on: Boolean) {
        simple.value = on
    }

    /** The interface's language changed (the settings say): the cards are written again in it. */
    fun setLanguage(lang: com.pocketstudio.model.i18n.Lang) {
        language.value = lang
    }

    /**
     * Option [optionId] of card [cardId]: an option that opens a screen asks for it ([opens]); a check
     * is heard, not applied (the panel plays it); the others change the song, one undo step (one that
     * needs the song's measures measures it first).
     */
    fun apply(cardId: String, optionId: String) {
        val card = cardOf(cardId) ?: return
        val option = GuideActions.optionOf(session.project.value, card, optionId) ?: return
        when (option.action.type) {
            com.pocketstudio.model.guide.GuideAction.OPEN -> {
                _opens.tryEmit(GuideOpen(option.action.spot, option.action.target.ifEmpty { card.target }))
                return
            }
            com.pocketstudio.model.guide.GuideAction.LISTEN -> return
            // G5: « Écouter » (« Ton morceau est prêt »): the song plays, and the card is decided.
            com.pocketstudio.model.guide.GuideAction.PLAY -> _opens.tryEmit(GuideOpen(PLAY, option.action.name))
        }
        // C18T-08 (C18-tuto-07): touched twice, a choice is made once: the second touch is let go while the first is
        // worked out, then until the card shown is no longer the one it was made on, or the choice is undone ([doneOn]).
        val key = "$cardId/$optionId"
        if (doneOn?.let { it.key == key && it.on === report && it.mark == markOf(cardId) } == true) return
        if (!pending.add(key)) return
        if (option.action.needsMeasure && measurer != null) {
            if (!canMeasure()) {
                // Not made: the same choice is taken once the take is over.
                pending.remove(key)
                _notices.tryEmit(tr("Le Guide écoutera le morceau après la prise."))
                return
            }
            var written = false
            scope.launch(measures) {
                if (!measured()) {
                    pauseMusic()
                    // A measure already running is waited for (not given up silently).
                    if (!measureNow()) return@launch
                }
                written = true
                // The faders moved: the song's loudness, its sections and mono are measured again, as any measure.
                write(cardId, optionId, doneWords(option)) { measure() }.invokeOnCompletion { pending.remove(key) }
            }.invokeOnCompletion { stopped ->
                if (!written) pending.remove(key)
                // C18T-56, C18-tuto-05: the listening it waited for was stopped ([cancelMeasure]): said, not given up silently.
                if (!written && stopped is kotlinx.coroutines.CancellationException && scope.isActive) {
                    _notices.tryEmit(tr("Réglage pas encore fait : le Guide doit finir d'écouter le morceau. Touche encore une fois ton choix."))
                }
            }
            return
        }
        write(cardId, optionId, doneWords(option)).invokeOnCompletion { pending.remove(key) }
    }

    /** The choices (« card/option ») being worked out: a second touch on one is let go. */
    private val pending: MutableSet<String> = java.util.concurrent.ConcurrentHashMap.newKeySet()

    /** A choice made ([key]) on a card of the report [on], and what the song said of that card right after ([markOf]). */
    private class Done(val key: String, val on: GuideReport?, val mark: Any)

    /** The last choice made: until the next report, the screen still offers it. */
    private var doneOn: Done? = null

    /** What the song says of [cardId]: its status and its changes in place. « Annuler », the card's or the app's, moves it. */
    private fun markOf(cardId: String): Any = session.project.value.guide.let { g -> g.statusOf(cardId) to g.history.filter { it.card == cardId && !it.reverted }.map { it.id } }

    /** Option [optionId] of [cardId] written in the song; the song changed under it: said, never dropped (C18-tuto-06). */
    private fun write(cardId: String, optionId: String, done: String, after: (suspend () -> Unit)? = null): Job {
        // Worked out with the choice, not after it: said as soon as the song has it.
        var words = done
        return editing(
            cardId, "apply:$optionId",
            after = {
                doneOn = Done("$cardId/$optionId", report, markOf(cardId))
                after?.invoke()
            },
            done = { words }, overtaken = { _notices.tryEmit(changedWords()) },
        ) { p ->
            // V2-386: a step shown still to do takes its choice, even once said done.
            val shown = GuideActions.cardOf(p, cardId)?.let { com.pocketstudio.model.guide.GuideAnalyzer.asShown(p, it) } ?: p
            GuideActions.tryApply(shown, cardId, optionId, clock()).let { out ->
                words = openedWords(out.project, cardId, optionId) ?: done
                if (out.project === shown) out.copy(project = p) else out
            }
        }
    }

    /** Why a choice asked for was not made: the song changed while the Guide listened to it or wrote it. */
    private fun changedWords(): String = tr("Le morceau vient de changer : touche encore une fois ton choix.")

    /** V2-386: what is said when the choice leaves its step to do (a track still away from its place): the same touch again. */
    private fun openedWords(p: Project, cardId: String, optionId: String): String? {
        val card = GuideActions.cardOf(p, cardId) ?: return null
        val option = GuideActions.optionOf(p, card, optionId) ?: return null
        if (!com.pocketstudio.model.guide.GuideAnalyzer.reopened(p, card)) return null
        return tr("Les pistes se rapprochent de leur place. Touche encore « %s » pour finir.", option.labelFor(report?.simple ?: false))
    }

    /** What choice [option] is answered with. T17-63: the one named « C'est fait » is not repeated (« C'est fait : C'est fait. »). */
    private fun doneWords(option: com.pocketstudio.model.guide.GuideProposal): String {
        // V2-191: « Plus tard » does nothing to the song: it is put off, not done.
        if (option.action.type == com.pocketstudio.model.guide.GuideAction.LATER) return tr("Mis de côté : tu y reviendras plus tard.")
        val label = withTempo(option.labelFor(report?.simple ?: false), session.project.value)
        return if (label == tr("C'est fait")) tr("C'est fait.") else tr("C'est fait : %s.", label)
    }

    /** Audit final, V2-190: the generic parcours says the song's own tempo (« {bpm} » in its texts), on its cards and once done. */
    private fun withTempo(text: String, p: Project): String =
        if ("{bpm}" !in text) text
        else text.replace("{bpm}", if (p.tempoBpm % 1.0 == 0.0) p.tempoBpm.toInt().toString() else com.pocketstudio.model.LoudnessTargets.format(p.tempoBpm))

    /** The song's measures are those of the song as it is. */
    private suspend fun measured(): Boolean = withContext(worker) { isFresh(session.project.value) }

    private fun isFresh(p: Project): Boolean =
        p.guide.measures?.let { !it.partial && it.signature != 0 && it.signature == com.pocketstudio.model.guide.GuideSignatures.sound(p) } == true

    /**
     * G4: the song measured (each track alone, mono, phone, its sections), unless its measures are
     * those of the song as it is; quietly (not an undo step), and only when nothing changed meanwhile.
     * The panel asks for it when a card of the levels shows, the music stopped.
     */
    fun measure() {
        if (measurer == null || measuring.value || !canMeasure() || playing()) return
        scope.launch(measures) { if (!measured()) measureNow(say = false, auto = true) }
    }

    /** L24, REV-178: an automatic measure that failed is said once, not at every card of the levels; again after one worked. */
    @Volatile private var autoFailSaid = false

    /** G4 review: every measure running (about 15 renders each) stops: the music starts, the panel closes. */
    fun cancelMeasure() {
        measures.children.forEach { it.cancel() }
    }

    /**
     * One measure now, or the one running waited for; false when it could not be taken (said in
     * [notices] when [say]: asked for by a button). The song changed while it was listened to: a
     * measure asked for by a button is taken once more, then why it was given up is said (C18T-08, C18-tuto-06).
     */
    private suspend fun measureNow(say: Boolean = true, auto: Boolean = false): Boolean {
        val m = measurer ?: return false
        measureLock.lock()
        measuring.value = true
        try {
            // Taken meanwhile (the one this waited for): nothing more to do.
            if (measured()) return true
            repeat(if (say) 2 else 1) {
                val p = session.project.value
                val measures = m(p)
                if (measures == null) {
                    if (say || (auto && !autoFailSaid)) _notices.tryEmit(tr("Le Guide n'a pas pu écouter le morceau ici."))
                    if (auto) autoFailSaid = true
                    return false
                }
                val now = session.project.value
                val same = now === p || withContext(worker) { com.pocketstudio.model.guide.GuideSignatures.sound(now) } == measures.signature
                if (same) {
                    session.editQuietly { cur -> cur.copy(guide = cur.guide.copy(measures = measures)) }
                    measureCount++
                    autoFailSaid = false
                    return true
                }
            }
            if (say) _notices.tryEmit(changedWords())
            return false
        } finally {
            measuring.value = false
            measureLock.unlock()
        }
    }

    /** How many measures were taken (tests). */
    @Volatile var measureCount = 0
        private set

    /** « Sauter »; [forever]: refused, never offered again. */
    fun skip(cardId: String, forever: Boolean = false) = edit(cardId, if (forever) "refuse" else "skip",
        done = if (forever) tr("Le Guide ne le proposera plus.") else tr("Sauté : le Guide passe à la suite.")) { GuideOutcome(GuideActions.skip(it, cardId, clock(), forever)) }

    /** « Plus tard ». */
    fun later(cardId: String) = edit(cardId, "later", done = tr("Mis de côté : tu y reviendras plus tard.")) { GuideOutcome(GuideActions.later(it, cardId, clock())) }

    /** One option of a card refused (the others stay). */
    fun refuseOption(cardId: String, optionId: String) = edit(cardId, "refuse:$optionId") { GuideOutcome(GuideActions.refuseOption(it, cardId, optionId, clock())) }

    /** « Annuler mon choix »: what the card changed comes back, the card is to decide again (refused, with a [notices], when a track changed since). */
    fun undoChoice(cardId: String) = edit(cardId, "undo") { GuideActions.tryUndoChoice(it, cardId, clock()) }

    /** « Ramener » the changes of group [id] ([com.pocketstudio.model.guide.GuideChange.id], a track sheet's line). */
    fun revert(id: String) = edit("", "revert:$id") { GuideActions.tryRevert(it, id, clock()) }

    /** A free note, on the song or on track [track]. */
    fun note(text: String, track: String = "") = edit("", "note") { GuideOutcome(GuideActions.note(it, text, clock(), track)) }

    /**
     * G5: « Mon premier morceau » on the open song (the old Missions, now its first cards), quietly
     * (not an undo step); a song already on it stays where it was.
     */
    fun beginFirstSong() {
        session.editQuietly { com.pocketstudio.model.guide.GuideStart.begin(it, com.pocketstudio.model.guide.GuideStart.FIRST) }
    }

    /** G5: a user mid-mission (the old settings): the open song becomes a first song, on the step reached. */
    fun fromMissions(step: Int, skipped: Set<Int>) {
        session.editQuietly { com.pocketstudio.model.guide.GuideStart.fromMissions(it, step, skipped, clock()) }
    }

    /**
     * G5: card [cardId] decided by what the app saw (the song shared: « Prêt à partager ? »), quietly;
     * a card already settled stays as it is.
     */
    fun markDone(cardId: String, optionId: String = "") {
        session.editQuietly { p ->
            val now = clock()
            // T12-04 (tri v25, seat Aa): a song shared was ready (« start.ready ») and its remix question is answered
            // (« share.remix »): both tick with it, so « Tout est fait » can come once every card is settled.
            val cards = if (cardId == SHARE_READY) listOf(cardId to optionId, READY to "", SHARE_REMIX to "keep") else listOf(cardId to optionId)
            cards.fold(p) { q, (id, option) ->
                // A card put off (« Plus tard ») stays put off: the share only answers cards still open.
                // TUTO-9-V37: the share itself is a fact: a share.ready card passed over before still ticks.
                // C18T-56, V1-115: shared again, it is dated again (the share before could be of an empty song).
                if (id == cardId && id == SHARE_READY && q.guide.statusOf(id) == GuideStatus.DONE) q.copy(guide = q.guide.withStatus(id, GuideStatus.DONE, now, option))
                else if (q.guide.statusOf(id).let { (if (id == cardId && id == SHARE_READY) it.done else it.settled) || id != cardId && it == GuideStatus.LATER }) q
                else q.copy(guide = q.guide.withStatus(id, GuideStatus.DONE, now, option))
            }
        }
    }

    /** T12-05: the course's style changed: the analysis runs again at once (its loudness target follows). */
    fun courseStyleChanged() {
        courseTicks.value++
    }

    /** G5 review: card [cardId] put off quietly (its panel folded on it), unless already decided or put off. */
    fun markLater(cardId: String) {
        session.editQuietly { p ->
            if (p.guide.statusOf(cardId) != GuideStatus.TODO) p
            else p.copy(guide = p.guide.withStatus(cardId, GuideStatus.LATER, clock()))
        }
    }

    /** Stops following the project (the screen that owns it is gone). */
    fun close() {
        job?.cancel()
        cancelMeasure()
    }

    private fun cardOf(id: String): GuideCard? =
        report?.status(id)?.card ?: fullReport?.status(id)?.card ?: GuideActions.cardOf(session.project.value, id)

    /**
     * [transform] worked out on [worker] (the analysis it needs takes tens of ms), then written on the
     * session's thread as one undo step: again on the project as it is when it changed meanwhile. A
     * problem it gives is said ([notices]); [onEdited] gets the project from before the step.
     */
    private fun edit(cardId: String, what: String, done: String? = null, transform: (Project) -> GuideOutcome) {
        editing(cardId, what, done = done?.let { words -> { words } }, transform = transform)
    }

    /** [edit], followed: [after] once the step is written, [overtaken] when another change passed before it (nothing written). */
    private fun editing(
        cardId: String, what: String, after: (suspend () -> Unit)? = null, done: (() -> String)? = null, overtaken: () -> Unit = {},
        transform: (Project) -> GuideOutcome,
    ): Job =
        scope.launch {
            val before = session.project.value
            val worked = withContext(worker) { transform(before) }
            val now = session.project.value
            val out = if (now === before) worked else transform(now)
            out.problem?.let { _notices.tryEmit(it) }
            if (out.project == now) return@launch
            var applied = false
            session.edit(tag = GuideEdit(cardId, what)) { cur -> if (cur === now) out.project.also { applied = true } else cur }
            // L24, REV-228: overtaken by another change (the edit's own beforeChange included), nothing went in: nothing said.
            if (!applied || session.project.value === now) {
                overtaken()
                return@launch
            }
            // T17-62: the step passed over for want of anything to change: its problem is said, nothing was done.
            if (out.problem != null) return@launch
            onEdited(now)
            done?.let { said(it()) }
            edits++
            after?.invoke()
        }

    /** How many actions changed the project (tests). */
    @Volatile var edits = 0
        private set

    /**
     * F56, CMA-63: the solo's alert put off while it is still to decide (only for the analysis, never
     * saved): a solo switched on is wanted, it neither leads the Guide (« À corriger ») nor takes its
     * step back; it comes up once the rest of the plan is decided (before sharing).
     */
    private fun soloWaits(p: Project, now: Long): Project =
        if (p.guide.statusOf(SOLO) != GuideStatus.TODO || p.guide.refused(SOLO)) p
        else p.copy(guide = p.guide.withStatus(SOLO, GuideStatus.LATER, now).copy(lastUsed = p.guide.lastUsed))

    /** [levels]: the tracks' levels were measured on the song as it is (G4 review: the balance is heard only then). */
    private fun uiOf(r: GuideReport, p: Project, full: GuideReport? = null, now: Long = 0L, levels: Boolean = false): GuideUi {
        val undoable = p.guide.history.filter { !it.reverted }.map { it.card }.toSet()
        fun said(text: String) = withTempo(text, p)
        fun option(card: GuideCard, o: GuideProposal) = GuideOptionUi(
            o.id, said(o.labelFor(r.simple)), said(o.whyFor(r.simple)), o.valueFor(r.simple)?.let { said(it) },
            o.action.spot.takeIf { o.action.type == com.pocketstudio.model.guide.GuideAction.OPEN }, p.guide.refusals.any { it.card == card.id && it.option == o.id },
            edits = o.action.edits, heard = o.action.heard && (o.action.type != com.pocketstudio.model.guide.GuideAction.BALANCE || levels),
            listen = o.action.name.takeIf { o.action.type == com.pocketstudio.model.guide.GuideAction.LISTEN },
            later = o.action.type == com.pocketstudio.model.guide.GuideAction.LATER,
        )
        val effects = effectsOf(r, p)
        // The first track of each role (« Voir le réglage » › its sheet).
        val byRole = p.guideTracks().groupBy { it.role }.mapValues { it.value.first() }
        // G5: « Ton morceau est prêt »: « Depuis le début » only when « Écouter » starts later; its guide when the assistant wrote one.
        val later = com.pocketstudio.model.FirstListen.startsLater(p)
        // C18T-08 (V1-068): « Le son de la mélodie » only where a melody plays.
        val tune = GuideNav.hasTune(p)
        fun shown(card: GuideCard, o: GuideOptionUi): Boolean = (o.opens != "sounds.main" || tune) && (card.id != READY ||
            (o.id != "start" || later) && (o.id != "guide" || p.guide.songGuide.isNotEmpty()))
        fun cardUi(s: GuideCardStatus): GuideCardUi {
            val track = byRole[s.card.target]?.takeIf { it.channel != com.pocketstudio.model.Mixer.MASTER }
            return GuideCardUi(
                s.card.id, s.card.stage, s.card.target, s.card.kind, said(s.card.titleFor(r.simple)), said(s.card.whyFor(r.simple)),
                s.card.proposals.map { option(s.card, it) }.filter { !it.refused && shown(s.card, it) }, s.card.elsewhere.map { option(s.card, it) }.filter { shown(s.card, it) }, s.card.lexicon,
                s.status, s.alert, s.card.id in undoable, track?.key, track?.name?.let(com.pocketstudio.model.DefaultNames::shown).orEmpty(),
                heard = if (s.card.id == READY) listOf(readyLine(p)) else FACTS[s.card.id].orEmpty().mapNotNull { id -> r.fact(id)?.text },
                effects = if (s.card.stage == 3 && s.card.id !in NO_EFFECTS) effects.filter { fx -> s.card.target == com.pocketstudio.model.guide.GuideRoles.SONG || fx.role in rolesOf(s.card.target) }.map { it.ui } else emptyList(),
                stageTitle = GuideStages.title(s.card.stage, r.simple),
            )
        }
        fun planOf(cards: List<GuideCardStatus>, simple: Boolean) = cards.groupBy { it.card.stage }.toSortedMap().map { (stage, cs) ->
            GuideStageUi(stage, GuideStages.title(stage, simple), cs.map { GuidePlanItem(it.card.id, said(it.card.titleFor(simple)), it.status, it.auto) })
        }
        val applicable = r.cards.filter { it.applicable }
        val plan = planOf(applicable, r.simple)
        // The Mode simple's « Aller plus loin »: the stages it leaves out, as the full app has them.
        val furtherCards = full?.cards?.filter { it.applicable && it.card.stage !in GuideStages.SIMPLE }.orEmpty()
        // Audit final: « Étape n/N » counts the cards settled (the same count as « à décider » and as the plan's %, which GuideProgress may hold higher), not the card's place in the plan.
        val step = r.next?.takeIf { n -> applicable.any { it.card.id == n.card.id } }?.let { applicable.count { it.settled } + 1 } ?: 0
        val back = p.guide.lastUsed > 0 && now - p.guide.lastUsed >= GuideAnalyzer.DAY_MS
        return GuideUi(
            loading = false, header = r.header, summary = r.summary, percent = r.percent, done = r.done, total = r.applicable, toDecide = r.toDecide,
            next = r.next?.let(::cardUi), alerts = r.alerts.filter { it.card.id != SOLO || r.next?.card?.id == SOLO }.map(::cardUi), plan = plan,
            cards = (furtherCards + r.alerts + applicable).associate { it.card.id to cardUi(it) }, sheets = r.sheets, facts = r.facts, simple = r.simple,
            step = step, further = planOf(furtherCards, false), back = back,
        )
    }

    private class Fx(val role: String, val ui: GuideFxUi)

    private fun effectName(t: EffectType): String = tr(t.label)

    private fun busName(bus: Int): String = tr(Buses.NAMES.getOrElse(bus) { "Réverbe" })

    /** Every effect and send on the song's tracks and its master, in the pro order (the sheets'), with its why. */
    private fun effectsOf(r: GuideReport, p: Project): List<Fx> {
        val out = ArrayList<Fx>()
        for (sheet in r.sheets) {
            val t = sheet.track
            val name = com.pocketstudio.model.DefaultNames.shown(t.name)
            for (e in sheet.chain) {
                val id = if (e.bypassed) GuideActions.effectOn(t.key, e.slot) else GuideActions.effectOff(t.key, e.slot)
                out += Fx(t.role, GuideFxUi(t.key, name, effectName(e.type), guideText(e.why), e.bypassed, id))
            }
            sheet.sends.forEachIndexed { bus, level ->
                val back = GuideActions.sendOn(t.key, bus)
                val off = level <= 0.01f
                if (off && GuideActions.dynamicOption(p, back) == null) return@forEachIndexed
                val type = if (bus == 0) com.pocketstudio.model.EffectType.REVERB else com.pocketstudio.model.EffectType.ECHO
                val label = tr("Envoi : %s", busName(bus))
                out += Fx(t.role, GuideFxUi(t.key, name, label, guideText(r.parcours.why(t.role, type)), off, if (off) back else GuideActions.sendOff(t.key, bus)))
            }
        }
        val master = com.pocketstudio.model.guide.GuideTrack.MASTER
        p.mixer.master.forEachIndexed { slot, ins ->
            if (ins.effect == com.pocketstudio.model.EffectType.NONE) return@forEachIndexed
            val id = if (ins.bypass) GuideActions.effectOn(master, slot) else GuideActions.effectOff(master, slot)
            out += Fx(com.pocketstudio.model.guide.GuideRoles.MASTER, GuideFxUi(master, tr("Sortie générale"), effectName(ins.effect),
                guideText(r.parcours.why(com.pocketstudio.model.guide.GuideRoles.MASTER, ins.effect)), ins.bypass, id))
        }
        return out
    }

    companion object {
        /** « House du soir · 2:40 · 6 parties »: the song just made, in a line (as « Ton morceau est prêt » said it). */
        internal fun readyLine(p: Project): String = listOf(
            com.pocketstudio.model.DefaultNames.shown(p.name), GuideAnalyzer.duration(p),
            songCount(p),
        ).filter { it.isNotBlank() }.joinToString(" · ")

        /** Same words as the share sheet (SEA-12): repeated parts read as passages over different parts. */
        private fun songCount(p: Project): String {
            val parts = p.song.map { it.scene }.distinct().size
            return if (p.song.size > parts) {
                trCount(p.song.size, "1 passage", "%d passages") + " · " +
                    trCount(parts, "1 partie différente", "%d parties différentes")
            } else {
                trCount(parts, "1 partie", "%d parties")
            }
        }

        /**
         * Tests (G6): the Guide's clock, moved days ahead without waiting (« Te revoilà »); null: the
         * phone's. Read at each use, by every Guide made with the default clock.
         */
        @androidx.annotation.VisibleForTesting
        @Volatile
        var clockForTest: (() -> Long)? = null

        /** « Ton morceau est prêt » (G5): the first card of a song just made. */
        const val READY = com.pocketstudio.model.guide.GuideStart.READY
        /** The card a successful share ticks (ShareSongUi; TutoChecks.SHARED_CARD). */
        const val SHARE_READY = "share.ready"
        /** « Et un remix ? », answered « garder » by a share (T12-04). */
        const val SHARE_REMIX = "share.remix"
        /** F56, CMA-63: the card of a solo left on. */
        const val SOLO = "alert.mix.solo"

        /** The screen [GuideOpen.spot] of a [com.pocketstudio.model.guide.GuideAction.PLAY]: the song plays ([GuideOpen.target] "drop" or "start"). */
        const val PLAY = "play"

        /** A burst of edits (a slider drag) is analysed once, this long after the last one. */
        const val DEBOUNCE_MS = 300L

        /** The facts each card shows (« ce que le Guide entend »). */
        private val FACTS = mapOf(
            "fx.lowcut" to listOf("track.no_lowcut"),
            // Audit final: the melody rules the analysis checks, shown on the card of the line they are about.
            "sound.lead" to listOf("melody.lead"),
            "sound.bass" to listOf("melody.bass"),
            "sound.counter" to listOf("melody.counter"),
            "arr.differ" to listOf("peaks.identical"),
            "arr.bass" to listOf("bass.repeats"),
            "arr.pad" to listOf("pad.everywhere"),
            "move.sections" to listOf("automation.missing"),
            "mix.balance" to listOf("mix.levels", "mix.faders_flat"),
            "mix.pans" to listOf("mix.no_pans"),
            "mix.master" to listOf("master.headroom"),
            "mix.contrast" to listOf("loudness.contrast"),
            "mix.mono" to listOf("mono.loss"),
            "mix.phone" to listOf("phone.low"),
        )

        /** The cards of stage 3 that are about something else than a track's effects (the ducking, the returns, the low cuts). */
        private val NO_EFFECTS = setOf("fx.sidechain", "fx.sends", "fx.lowcut")

        /** The tracks a card about [target] lists: the drums' card every drum line. */
        private fun rolesOf(target: String): Set<String> = when (target) {
            com.pocketstudio.model.guide.GuideRoles.DRUMS -> with(com.pocketstudio.model.guide.GuideRoles) { setOf(KICK, SNARE, HATS, PERC, RUMBLE, DRUMS) }
            else -> setOf(target)
        }
    }
}
