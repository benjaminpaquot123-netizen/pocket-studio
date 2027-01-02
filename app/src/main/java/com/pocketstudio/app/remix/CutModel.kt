package com.pocketstudio.app.remix

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.CutMagnet
import com.pocketstudio.model.CutPiece
import com.pocketstudio.model.Cuts
import com.pocketstudio.model.SongCuts
import com.pocketstudio.model.StemCuts
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToLong
import kotlin.math.sqrt
import kotlinx.serialization.json.Json
import org.json.JSONArray
import org.json.JSONObject

/*
 * Lot C (n° 24): what « Découper la chanson » holds while it is open, apart from Compose so that it
 * is tested on its own: the stem shown, its numbered pieces ([SongCuts], pure rules in [Cuts]), the
 * pieces ticked, the play head the tools act at, the magnet, and the undo of every change.
 */

/**
 * The cut screen's state for song [setId] ([frames] long at [BOARD_RATE], [bpm] 0: tempo unknown,
 * first beat [firstBeatSeconds]), starting from the cuts [saved]; every change is handed to
 * [onChange] (the project keeps it) and can be undone. With a [shelf], the workshop keeps the pieces of the song
 * ([title]) outside the project, each with its identity, name and colour. It opens in cut mode [mode]: « Un bout »
 * (Benjamin, 2026-11-04: « propre et sans fioriture », two bars only) unless told otherwise.
 */
@Stable
class CutModel(
    val setId: String,
    val frames: Long,
    val bpm: Double,
    firstBeatSeconds: Double,
    saved: SongCuts,
    private val onChange: (SongCuts) -> Unit = {},
    mode: AutoCut = AutoCut.Selection,
    private val shelf: CutShelfStore? = null,
    private val title: String = "",
) {
    /** One beat in frames (0: no tempo, no magnet, no bars). */
    val beat: Double = Cuts.beatFrames(bpm, BOARD_RATE)
    val firstBeat: Long = Math.round(firstBeatSeconds.coerceAtLeast(0.0) * BOARD_RATE)
    val hasGrid: Boolean get() = beat > 0.0

    /** The project's cuts the screen opened on because the shelf has none of them ([opened]); null: the shelf is read. */
    private var projectOnly: SongCuts? = null

    /** V1-035: what this project shows that nobody asked for ([placed]): the workshop knows nothing of it. */
    private var projectPlaced = SongCuts(setId)

    var cuts by mutableStateOf(opened(saved))
        private set

    /**
     * The cuts the screen opens on. With the workshop's [shelf], the shelf is the truth about this song's pieces: what
     * it knows wins over what the project carries (a new project finds the pieces again, « Annuler » in the song never
     * empties the workshop); what the project has that the shelf does not comes in, once only. Opening saves nothing.
     */
    private fun opened(saved: SongCuts): SongCuts {
        val mine = saved.sanitized(setId, frames)
        val shelf = shelf ?: return mine
        val known = shelf.cutsOf(setId)?.sanitized(setId, frames)
        shelf.adopt(mine.asked(), title, frames)
        if (!shelf.gone(setId)) projectPlaced = mine.placedOnly()
        // Remix audit 1215, W12: a song thrown away in the workshop opens empty, its project's old cuts kept out.
        return (known ?: shelf.cutsOf(setId)?.sanitized(setId, frames))?.withPlaced() ?: if (shelf.gone(setId)) SongCuts(setId, emptyList()) else mine.also { projectOnly = it }
    }

    /**
     * V1-035: a piece the screen put there by itself (the first auto cuts, « Un bout » placed on arrival) says so with its
     * identity, made of its bounds: cut, moved or looped by the user, it no longer is that piece and is asked for.
     */
    private fun CutPiece.placed(): Boolean = !loop && id == "$PLACED$start-$end"

    private fun CutPiece.byTheScreen(): CutPiece =
        if (shelf == null || (start <= 0L && end >= this@CutModel.frames)) this else copy(id = "$PLACED$start-$end")

    /** The piece as asked for: the mark of a place it no longer has, or no longer deserves, is no identity. */
    private fun CutPiece.wanted(): CutPiece = if (id.startsWith(PLACED)) unknown() else this

    /** What the workshop is told: the pieces asked for, and only them. */
    private fun SongCuts.asked(): SongCuts = copy(stems = stems.map { s ->
        val on = s.pieces.indices.filter { !s.pieces[it].placed() }
        val none = on.isEmpty() && s.pieces.isNotEmpty()
        s.copy(
            pieces = if (none) Cuts.whole(frames) else on.map { s.pieces[it].wanted() },
            chosen = s.chosen.mapNotNull { c -> on.indexOf(c).takeIf { it >= 0 } },
            auto = if (none) "" else s.auto,
            span = s.span?.takeIf { !it.placed() }?.wanted(),
        )
    })

    private fun SongCuts.placedOnly(): SongCuts = copy(stems = stems.map { s ->
        val on = s.pieces.indices.filter { s.pieces[it].placed() }
        s.copy(pieces = on.map { s.pieces[it] }, chosen = s.chosen.mapNotNull { c -> on.indexOf(c).takeIf { it >= 0 } }, span = s.span?.takeIf { it.placed() })
    }.filter { it.pieces.isNotEmpty() || it.span != null })

    /** The workshop's cuts, with what this project shows around them ([projectPlaced]) where there is room. */
    private fun SongCuts.withPlaced(): SongCuts = projectPlaced.stems.fold(this) { all, placed ->
        val s = all.of(placed.stem) ?: StemCuts(placed.stem, Cuts.whole(frames))
        val theirs = if (s.pieces == Cuts.whole(frames)) emptyList() else s.pieces
        val room = placed.pieces.filter { p -> theirs.none { it.start < p.end && p.start < it.end } }.take(Cuts.MAX_PIECES - theirs.size)
        val pieces = if (room.isEmpty()) s.pieces else Cuts.ordered(theirs + room)
        val ticked = s.chosen.mapNotNull { s.pieces.getOrNull(it) } + placed.chosen.mapNotNull { placed.pieces.getOrNull(it) }
        all.with(s.copy(
            pieces = pieces, chosen = pieces.indices.filter { pieces[it] in ticked },
            auto = s.auto.ifEmpty { if (room.isEmpty()) "" else placed.auto }, span = s.span ?: placed.span,
        ))
    }

    /** V1-035: the bounds sent somewhere, by stem: asked for from then on, even once ↶ brings back the cuts of before. */
    private val sentOnce = HashSet<Triple<Int, Long, Long>>()

    private fun StemCuts.withSent(): StemCuts {
        fun CutPiece.known() = if (Triple(stem, start, end) in sentOnce) wanted() else this
        return copy(pieces = pieces.map { it.known() }, span = span?.known())
    }

    /**
     * The stems a gesture of the user's has cut: until then, the workshop is told nothing of them (opening keeps
     * nothing). C18-remix-179: stem by stem, so that looking at the drums puts none of their pieces there because the
     * voice was cut.
     */
    private val touched = HashSet<Int>()

    /**
     * Every change goes to the shelf first, which gives each piece its identity, name and colour; the project then
     * keeps the cuts with them. The ticks stay ours: the shelf only knows the ones made on purpose. A change the
     * screen makes by itself ([shelve] false: the first auto cuts, « Un bout » placed) reaches the shelf only with
     * the user's first gesture. [of]: the stem the gesture changed, the one shown but for [undo].
     */
    private fun save(shelve: Boolean = true, of: Int = stem) {
        if (shelve) touched += of
        if (touched.isNotEmpty()) stamp()
        onChange(kept())
    }

    /**
     * What is kept of the cuts shown. C18-remix-179: a stem only looked at is not the user's work, neither here nor in
     * the project (its cuts would come into the workshop from there the next time the song opens): the shelf's own
     * version of it stays, or nothing, and its first cuts are looked for again.
     */
    private fun kept(): SongCuts {
        val mine = toSave(cuts)
        val shelf = shelf ?: return mine
        val known = shelf.cutsOf(setId)?.withPlaced() ?: projectOnly
        val ours = mine.stems.mapNotNull { if (it.stem in touched) it else known?.of(it.stem) }
        return mine.copy(stems = ours + known?.stems.orEmpty().filter { k -> k.stem !in touched && ours.none { it.stem == k.stem } })
    }

    /** The cuts on the shelf, each piece asked for given back with its identity, name and colour. */
    private fun stamp() {
        val shelf = shelf ?: return
        // A stem the shelf already has goes with them: left out, the shelf would take its pieces for removed ones.
        val known = shelf.cutsOf(setId)
        val told = kept().let { c -> c.copy(stems = c.stems.filter { it.stem in touched || known?.of(it.stem) != null }) }
        shelf.sync(told.asked(), title, frames).let { stamped ->
            cuts = cuts.copy(stems = cuts.stems.map { sc ->
                val st = stamped.of(sc.stem) ?: return@map sc
                val asked = sc.pieces.count { !it.placed() }
                if (asked != 0 && asked != st.pieces.size) return@map sc
                val given = st.pieces.iterator()
                sc.copy(
                    pieces = if (asked == 0) sc.pieces else sc.pieces.map { if (it.placed()) it else given.next() },
                    span = st.span ?: sc.span?.takeIf { sc.stem !in touched || it.placed() },
                )
            })
        }
    }

    /**
     * Remix code 1215, R1: « Un bout » sent and not arrived yet: what was sent, and its piece in the workshop. Lot
     * REP-T17-REMIX, COUPE-ENVOI: no piece yet ([id] null) for a passage that only followed on the track sent, which
     * had [own] then.
     */
    private class Waiting(val sel: StemSelection, val id: String?, val own: CutPiece? = null)

    private var waiting: Waiting? = null

    /** COUPE-DOUBLE: the pieces a passage put in their place set aside ([settle]): [undo] takes them back. */
    private val setAside = HashSet<String>()

    /**
     * The cut screen sent [those] somewhere (a pad, the Live, a track, « Garder »): what was sent is in the workshop
     * now. « Un bout » waits for [arrived]: a send refused (no pad free, too long) keeps it the piece it is. A passage
     * that only followed on this track, or bars the screen placed by itself on a track only looked at ([lookedFrom],
     * S-coupe-2), is put nowhere until then: refused, nothing has moved (COUPE-ENVOI).
     */
    fun sent(those: List<StemSelection>) {
        if (single && onlyLooked()) {
            waiting = those.singleOrNull()?.let { Waiting(it, null, cuts.of(stem)?.span) }
            shelf?.expect(waiting?.sel, title, frames)
            return
        }
        those.forEach { sentOnce += Triple(it.stem, it.startFrame, it.endFrame) }
        cuts.of(stem)?.let { cuts = cuts.with(it.withSent()) }
        save()
        waiting = those.singleOrNull()?.takeIf { single }?.let { sel -> span?.id?.takeIf { it.isNotEmpty() }?.let { Waiting(sel, it) } }
    }

    /** C18-remix-24: the pads of « Un bout » are being brought up to date: a send refused before is no longer waited for. */
    internal fun updating() {
        waiting = null
    }

    /**
     * [sel] arrived where it was sent ([StemBoardState.arrived]): « Un bout » sent stays in the workshop as it is, and
     * the two bars now make another piece as soon as they move. Nothing to undo: the piece sent is kept whatever the
     * cut screen does next (« Annuler » of the send itself gives it back: [CutShelfStore.unuse]).
     */
    fun arrived(sel: StemSelection) {
        val sent = waiting ?: return
        if (sel != sent.sel) return
        waiting = null
        if (sent.id == null) return landed(sel, sent.own)
        val shelf = shelf ?: return
        shelf.letGo(setId, sent.id)
        val now = span ?: return
        if (now.id == sent.id) cuts = cuts.with(stemCuts().copy(span = now.unknown()))
    }

    /**
     * COUPE-ENVOI: the passage [sel], which only followed on its track, landed: it is a piece of that track, let go, in
     * place of [own], which stays in the workshop. The bars the user moved there meanwhile stay where they are.
     */
    private fun landed(sel: StemSelection, own: CutPiece?) {
        val s = sel.stem
        val before = cuts
        val there = before.of(s) ?: StemCuts(s, Cuts.whole(frames))
        val now = there.span
        val same = now != null && now.start == sel.startFrame && now.end == sel.endFrame
        val moved = !same && now != own
        shelf?.expected = null
        touched += s
        if (!same) {
            now?.id?.takeIf { it.isNotEmpty() }?.let {
                shelf?.free(setId, it)
                if (!moved) setAside += it
            }
            cuts = before.with(there.copy(span = CutPiece(sel.startFrame, sel.endFrame)))
        } else {
            cuts = before.with(there.copy(span = now?.wanted()))
        }
        if (!moved && follow?.stem == s) follow = null
        stamp()
        val piece = cuts.of(s)?.span
        piece?.id?.takeIf { it.isNotEmpty() }?.let { shelf?.letGo(setId, it) }
        if (moved) {
            cuts = before
            now?.id?.takeIf { it.isNotEmpty() }?.let { shelf?.takeBack(setId, it) }
            stamp()
        } else if (piece != null) {
            cuts = cuts.with((cuts.of(s) ?: there).copy(span = piece.unknown()))
        }
        // The project has just made the step the banner's « Annuler » takes back: a piece it already had there changing
        // would be another step on top. The workshop has it; the project follows with the next gesture.
        if (shelf == null || own == null) onChange(kept())
    }

    /**
     * COUPE-DOUBLE: a send undone gave « Un bout » its piece back on the shelf: the bars take its identity, name and
     * colour again before they move.
     */
    private fun knownAgain() {
        if (following() != null) return
        val here = cuts.of(stem)?.span?.takeIf { it.id.isEmpty() } ?: return
        val back = shelf?.cutsOf(setId)?.of(stem)?.span ?: return
        if (back.id.isNotEmpty() && back.start == here.start && back.end == here.end) cuts = cuts.with(stemCuts().copy(span = back))
    }

    /** The stem shown (0 drums, 1 bass, 2 other, 3 voice): the voice first, it is what is cut most. */
    var stem by mutableIntStateOf(VOCALS_STEM)

    /**
     * Review of remix2 (grave): the pieces ticked ON PURPOSE (their number, their tile, « Tout choisir »), by stem and by
     * their bounds — not their index, which shifts with every cut — so no edit loses them. Only those are
     * saved ([toSave]); « Enlever » takes every tick shown (C18-remix-107).
     */
    private val ticked = mutableSetOf<Triple<Int, Long, Long>>().apply {
        // The choices of a saved project count as ticked on purpose.
        cuts.stems.forEach { sc -> sc.chosen.forEach { i -> sc.pieces.getOrNull(i)?.let { add(Triple(sc.stem, it.start, it.end)) } } }
    }

    /**
     * Review of remix2 (grave, third pass): what the project keeps. A choice made by placing the play head (A7) is a
     * moment's choice: it lights the send buttons now but is not saved, so reopening the cut screen never turns it into
     * a tick « Enlever » would take.
     */
    private fun toSave(c: SongCuts): SongCuts = c.copy(stems = c.stems.map { sc ->
        sc.copy(chosen = sc.chosen.filter { i -> sc.pieces.getOrNull(i)?.let { Triple(sc.stem, it.start, it.end) in ticked } == true })
    })

    /** The orange play head: where « Couper ici », « Début » and « Fin » act; a touch on the curve moves it. */
    var cursor: Long
        get() = line
        set(at) {
            line = at
            lineMoves++
        }

    private var line by mutableLongStateOf(0L)

    /** C18-remix-178: how many times the line was put somewhere by a finger, not by a tool ([headTo]). */
    internal var lineMoves = 0
        private set

    /** The line follows a tool, or the screen that opens: no gesture of the user's on it. */
    internal fun headTo(at: Long) {
        line = at
    }

    var magnet by mutableStateOf(if (beat > 0.0) CutMagnet.Beat else CutMagnet.Free)

    /** The cut mode the menu shows: « Un bout » (two bars) or the pieces of the auto cuts. */
    var mode by mutableStateOf(mode)

    /** « Un bout »: the two bars « Début » and « Fin », no numbered pieces. */
    val single: Boolean get() = mode == AutoCut.Selection

    /** The auto cuts the pieces were last made with (the last asked for this stem, else the stem's own). */
    val auto: AutoCut get() = cuts.of(stem)?.auto?.let { a -> AutoCut.entries.firstOrNull { it.name == a && it != AutoCut.Selection } } ?: defaultAuto(stem)

    /** C18-remix-07: a step remembers the stem it was made on: undoing it only touches that one, in view. */
    private class Step(val cuts: SongCuts, val follow: Follow?, val stem: Int, val mode: AutoCut, val aside: String? = null, var mark: CutMark? = null)

    private val history = ArrayDeque<Step>()

    /** T18-11, V2-020: what ↶ took back, for « Rétablir »; a new gesture empties it. */
    private val future = ArrayDeque<Step>()
    var redoCount by mutableIntStateOf(0)
        private set
    val canRedo: Boolean get() = redoCount > 0

    /**
     * V2-020: where the last step of ↶, and the next of ↷, stand among the project's own ([CutHand]). The bars that read
     * them are drawn again at each step, even one that leaves the project alone (a song of the library cut apart).
     */
    internal val lastMark: CutMark? get() = if (undoCount == 0 || unmarked) null else history.lastOrNull()?.mark
    internal val nextMark: CutMark? get() = if (redoCount == 0) null else future.lastOrNull()?.mark

    /** A step was just made (or made again) and nobody has told where it stands yet. */
    internal var unmarked by mutableStateOf(false)
        private set

    internal fun markLast(mark: CutMark?) {
        history.lastOrNull()?.mark = mark
        unmarked = false
    }

    /** A gesture on the song came since ↶: « Rétablir » has nothing of the cut's any more. */
    internal fun forgetRedo() {
        future.clear()
        redoCount = 0
    }

    var undoCount by mutableIntStateOf(0)
        private set
    val canUndo: Boolean get() = undoCount > 0

    /** The pieces of the stem shown: the whole stem as one piece while it was never cut. */
    val pieces: List<CutPiece> get() = cuts.of(stem)?.pieces ?: Cuts.whole(frames)

    /**
     * Whether the stem shown was ever cut (else its auto cuts are made when it is first shown): auto
     * cuts asked for, or pieces other than the whole stem (« Un bout » placed alone is no cut).
     */
    val cutYet: Boolean get() = cuts.of(stem)?.let { it.auto.isNotEmpty() || it.pieces != Cuts.whole(frames) } == true

    /** « Un bout » of the stem shown, null until placed. */
    val span: CutPiece? get() = following()?.piece ?: cuts.of(stem)?.span

    /** V1-035: how many of the [pieces] shown the user asked for: those are in the workshop. */
    val askedCount: Int get() = pieces.count { !it.placed() }

    val chosen: List<Int> get() = cuts.of(stem)?.chosen.orEmpty()

    /** The piece under the play head, -1 in a gap. */
    val current: Int get() = Cuts.pieceAt(pieces, cursor)

    /** The auto cuts a stem gets first: the voice's phrases, every bar of the others (their attacks without a tempo). */
    fun defaultAuto(stem: Int): AutoCut = when {
        stem == VOCALS_STEM -> AutoCut.Phrases
        hasGrid -> AutoCut.Bars
        else -> AutoCut.Attacks
    }

    /** [frame] as the magnet takes it. */
    fun stuck(frame: Long): Long = Cuts.magnet(frame, magnet, beat, firstBeat).coerceIn(0L, frames)

    /** Whether [frame] sits on a beat (or bar) of the song: « sur le temps ». */
    fun onBeat(frame: Long): Boolean = hasGrid && Cuts.magnet(frame, CutMagnet.Beat, beat, firstBeat) == frame

    /** T15-R12: [piece], chosen on the stem [from], shown on [stem] too: only shown, [cuts] knows nothing of it. */
    private data class Follow(val stem: Int, val from: Int, val piece: CutPiece)

    private var follow by mutableStateOf<Follow?>(null)

    private fun following(): Follow? = follow?.takeIf { it.stem == stem }

    /** S-coupe-2: the stems shown by [switchStem] from another one, and that other one: the stem worked on. */
    private val lookedFrom = HashMap<Int, Int>()

    /** Whether the stem shown is only looked at: « Un bout » there is another stem's, or the screen's own bars. */
    private fun onlyLooked(): Boolean = following() != null || (stem in lookedFrom && span?.placed() == true)

    /** The stems whose « Un bout » is the user's: the song had it when the screen opened, or a bar was moved here. */
    private var placedOn by mutableStateOf(cuts.stems.filter { s -> s.span?.placed() == false }.map { it.stem }.toSet())

    /** V2-090: whether the passage shown was chosen by the user, not only placed by the screen that opens. */
    val spanChosen: Boolean get() = single && (following()?.from ?: stem) in placedOn

    /**
     * T15-R12: shows stem [to]. In « Un bout » the passage chosen stays the one on screen: same start, same end on the
     * new stem. Looking writes nothing: a piece [to] already had stays as it is under it, until a gesture ([settle]).
     * Back on the stem worked on, with no bars there yet: it gets its own, not those the screen placed on another.
     */
    fun switchStem(to: Int) {
        val from = following()?.from ?: stem
        val piece = span.takeIf { single }
        // With no bars yet, the screen places its own on [to]: only looked at too.
        val worked = lookedFrom[stem]?.takeIf { span == null || onlyLooked() } ?: from
        if (worked != to) lookedFrom[to] = worked else lookedFrom.remove(to)
        stem = to
        val own = cuts.of(to)?.span
        follow = piece?.takeIf { if (own == null) to != worked else own.start != it.start || own.end != it.end }?.let { Follow(to, from, CutPiece(it.start, it.end)) }
    }

    /**
     * « Un bout » of the stem shown becomes [now]. In place of a passage that only followed there, the piece the stem had
     * stays in the workshop as it is, name and colour.
     */
    private fun settle(now: CutPiece) {
        if (spanChosen) placedOn = placedOn + stem  // a passage chosen on another stem stays chosen here
        if (following() != null) {
            cuts.of(stem)?.span?.id?.takeIf { it.isNotEmpty() }?.let {
                shelf?.free(setId, it)
                setAside += it
            }
            follow = null
        }
        cuts = cuts.with(stemCuts().copy(span = now))
    }

    /** One undoable move of « Un bout » to [now]; false when it is there already. */
    private fun place(now: CutPiece): Boolean {
        if (now == span) return false
        pushUndo()
        placedOn = placedOn + stem
        settle(now)
        save()
        return true
    }

    private fun stemCuts(): StemCuts = cuts.of(stem) ?: StemCuts(stem, Cuts.whole(frames))

    /** One undoable change of the stem shown; false (nothing kept) when it changed nothing. */
    private fun edit(save: Boolean = true, change: (StemCuts) -> StemCuts): Boolean {
        val before = stemCuts()
        val after = change(before)
        if (after == before && cuts.of(stem) != null) return false
        pushUndo()
        cuts = cuts.with(after)
        if (save) save()
        return true
    }

    /**
     * V1-031: what ↶ knows, as the screen leaves it, with the pieces it was made on. Only data: nothing of the screen,
     * nor of the board, is kept with it.
     */
    internal class Past private constructor(
        private val steps: List<Step>, private val later: List<Step>, private val aside: Set<String>, private val sent: Set<Triple<Int, Long, Long>>, private val on: String,
    ) {
        internal constructor(m: CutModel) : this(m.history.toList(), m.future.toList(), m.setAside.toSet(), m.sentOnce.toSet(), m.shape().toString())

        internal fun into(m: CutModel) {
            if (m.shape().toString() != on) return
            m.history.clear()
            m.history.addAll(steps)
            m.setAside.addAll(aside)
            m.sentOnce.addAll(sent)
            m.undoCount = m.history.size
            m.future.clear()
            m.future.addAll(later)
            m.redoCount = m.future.size
        }

        /** S-39-8: the last [KEPT_STEPS] steps as [CutMemory] writes them; « Rétablir » is not kept once the app is closed. */
        internal fun toJson(): JSONObject = JSONObject().put("on", on).put("aside", JSONArray(aside.toList()))
            .put("sent", JSONArray(sent.map { JSONArray(listOf(it.first, it.second, it.third)) }))
            .put("steps", JSONArray(steps.takeLast(KEPT_STEPS).map { s ->
                JSONObject().put("cuts", Json.encodeToString(SongCuts.serializer(), s.cuts)).put("stem", s.stem).put("mode", s.mode.name).put("aside", s.aside)
                    .put("from", s.follow?.let { JSONArray(listOf(it.stem, it.from)) })
                    .put("piece", s.follow?.let { Json.encodeToString(CutPiece.serializer(), it.piece) })
            }))

        internal companion object {
            /** What [toJson] wrote; [top]: the project's step on top now (its steps of before are gone with the app). */
            fun of(o: JSONObject, top: Any?): Past = Past(
                o.getJSONArray("steps").let { a -> List(a.length(), a::getJSONObject) }.map { s ->
                    val from = s.optJSONArray("from")
                    Step(
                        Json.decodeFromString(SongCuts.serializer(), s.getString("cuts")),
                        from?.let { Follow(it.getInt(0), it.getInt(1), Json.decodeFromString(CutPiece.serializer(), s.getString("piece"))) },
                        s.getInt("stem"), AutoCut.valueOf(s.getString("mode")), if (s.has("aside")) s.getString("aside") else null, CutMark(top, false),
                    )
                },
                emptyList(),
                o.getJSONArray("aside").let { a -> List(a.length(), a::getString) }.toSet(),
                o.getJSONArray("sent").let { a -> List(a.length(), a::getJSONArray) }.map { Triple(it.getInt(0), it.getLong(1), it.getLong(2)) }.toSet(),
                o.getString("on"),
            )
        }
    }

    internal fun past() = Past(this)

    /** The screen opens again on the song: ↶ takes back what it did, if the pieces are still those it left. */
    internal fun recall(past: Past) = past.into(this)

    /**
     * The pieces as they sound (bounds and loops), whatever their identities: another project's are not these. Only
     * those kept: a stem only looked at has none when the screen opens again.
     */
    private fun shape(): List<Any?> = kept().stems.sortedBy { it.stem }.map { sc ->
        listOf(sc.stem, sc.pieces.map { Triple(it.start, it.end, it.loop) }, sc.span?.let { it.start to it.end })
    }

    private fun pushUndo() {
        history.addLast(Step(cuts, following(), stem, mode))
        while (history.size > MAX_UNDO) history.removeFirst()
        undoCount = history.size
        future.clear()
        redoCount = 0
        unmarked = true
    }

    /** The ticks follow the pieces: a new piece is ticked when most of it was a ticked piece. */
    private fun keepChoice(before: StemCuts, pieces: List<CutPiece>): List<Int> {
        val was = before.chosen.mapNotNull { before.pieces.getOrNull(it) }
        return pieces.indices.filter { i ->
            val p = pieces[i]
            was.any { w -> min(w.end, p.end) - max(w.start, p.start) > p.frames / 2 }
        }
    }

    /** [pieces] in [s], their ticks kept; a loop that is no longer a whole number of beats says so no more (C18-remix-08). */
    private fun withPieces(s: StemCuts, pieces: List<CutPiece>) = s.copy(pieces = Cuts.trueLoops(pieces, beat), chosen = keepChoice(s, pieces))

    /** Why the last tool changed nothing (C18-remix-03, 04, 05), null when it did its work: the screen says it. */
    var refused: CutRefusal? = null
        private set

    private fun refuse(why: CutRefusal): Boolean {
        refused = why
        return false
    }

    /**
     * Nothing shorter than this is left of [p] by a tool: a quarter of a beat on the magnet (a quarter of the piece when it
     * is shorter than a beat), else the shortest piece.
     */
    private fun crumb(p: CutPiece): Long =
        if (magnet == CutMagnet.Free || !hasGrid) Cuts.MIN_FRAMES else max(Cuts.MIN_FRAMES, min((beat / 4).toLong(), p.frames / 4))

    /**
     * C18-remix-04, 06: where a tool acts for the head at [at], between [lo] and [hi] of the piece under it: where the
     * magnet takes it, else on the nearest beat, else at the head itself; null when all are too near the piece's edge.
     * « Début » and « Fin » leave out the edge the piece already has: the tool would do nothing.
     */
    private fun inside(at: Long, lo: Long, hi: Long): Long? =
        listOf(stuck(at), if (magnet == CutMagnet.Free) at else Cuts.magnet(at, CutMagnet.Beat, beat, firstBeat), at).firstOrNull { it in lo..hi }

    /**
     * « Couper ici »: a cut at [at] (the play head, or where the music plays), stuck by the magnet as long as it stays
     * in the piece under the head; false, and [refused] says why, when there is no cut to make.
     */
    fun cutHere(at: Long = cursor): Boolean {
        refused = null
        val p = pieces.getOrNull(Cuts.pieceAt(pieces, at)) ?: return refuse(CutRefusal.Gap)
        if (pieces.size >= Cuts.MAX_PIECES) return refuse(CutRefusal.Full)
        if (p.frames < 2 * Cuts.MIN_FRAMES) return refuse(CutRefusal.TooShort)
        val f = inside(at, p.start + crumb(p), p.end - crumb(p)) ?: return refuse(CutRefusal.Edge)
        return edit { s -> withPieces(s, Cuts.split(s.pieces, f)) }
    }

    /** « Début »: the piece under the play head starts there (« Un bout »: its « Début » goes to the play head). */
    fun setStart(): Boolean {
        refused = null
        if (single) return setSpanEdge(end = false, at = cursor)
        val i = current.takeIf { it >= 0 } ?: return refuse(CutRefusal.Gap)
        val p = pieces[i]
        if (p.frames <= Cuts.MIN_FRAMES) return refuse(CutRefusal.TooShort)
        val f = inside(cursor, p.start + 1, p.end - crumb(p)) ?: return refuse(CutRefusal.Edge)
        return edit { s -> withPieces(s, Cuts.setStart(s.pieces, i, f)) } || refuse(CutRefusal.Edge)
    }

    /** « Fin »: the piece under the play head ends there (« Un bout »: its « Fin » goes to the play head). */
    fun setEnd(): Boolean {
        refused = null
        if (single) return setSpanEdge(end = true, at = cursor)
        val i = current.takeIf { it >= 0 } ?: return refuse(CutRefusal.Gap)
        val p = pieces[i]
        if (p.frames <= Cuts.MIN_FRAMES) return refuse(CutRefusal.TooShort)
        val f = inside(cursor, p.start + crumb(p), p.end - 1) ?: return refuse(CutRefusal.Edge)
        return edit { s -> withPieces(s, Cuts.setEnd(s.pieces, i, f, frames)) } || refuse(CutRefusal.Edge)
    }

    /**
     * « Enlever »: the pieces shown ticked go, all of them and no other (C18-remix-107, 64), however they were ticked and
     * even after their ends moved or an « Annuler »; none ticked: the one under the play head.
     * [heard]: the piece being heard alone goes, no other, and the others stay ticked (S-39-2).
     */
    fun remove(heard: Int? = null): Boolean {
        refused = null
        if (heard != null && heard in pieces.indices) {
            val kept = chosen.filter { it != heard }.map { if (it > heard) it - 1 else it }
            return edit { s -> s.copy(pieces = Cuts.remove(s.pieces, listOf(heard)), chosen = kept) }
        }
        val which = chosen.ifEmpty { listOfNotNull(current.takeIf { it >= 0 }) }
        if (which.isEmpty()) return refuse(CutRefusal.Gap)
        return edit { s -> s.copy(pieces = Cuts.remove(s.pieces, which), chosen = emptyList()) }
    }

    /**
     * « Boucle »: the piece under the play head (else the first ticked one) becomes a clean loop, or a plain piece again;
     * its index, -1 when there is none. Without room for one whole beat it stays as it is ([refused]).
     */
    fun loop(): Int {
        refused = null
        val i = current.takeIf { it >= 0 } ?: chosen.firstOrNull() ?: return -1.also { refuse(CutRefusal.Gap) }
        val was = pieces.getOrNull(i)?.loop
        edit { s -> withPieces(s, Cuts.loopPiece(s.pieces, i, beat, firstBeat, frames)) }
        if (was == false && pieces.getOrNull(i)?.loop == false) refuse(CutRefusal.NoRoom)
        return i
    }

    /**
     * The first auto cuts of a stem, made by the screen when it is first shown (no act of the
     * user's: no undo step), and « Un bout » placed around the first of them when it was not yet
     * (else the first two bars from [shownFrom]).
     */
    fun firstCuts(mode: AutoCut, from: Long, to: Long, found: List<LongRange>, shownFrom: Long = 0L) {
        // C18-remix-10: cut by hand while they were looked for: those pieces stay, only « Un bout » is still placed.
        if (cutYet) return ensureSpan(shownFrom)
        val s = stemCuts()
        val pieces = if (found.isEmpty()) s.pieces else Cuts.replaceIn(s.pieces, from, to, found).map { if (it.id.isEmpty()) it.byTheScreen() else it }
        val auto = if (found.isEmpty()) s.auto else mode.name
        val span = s.span ?: if (following() != null) null else firstSpan(found, shownFrom)?.byTheScreen()
        cuts = cuts.with(s.copy(pieces = pieces, chosen = keepChoice(s, pieces), auto = auto, span = span))
        save(shelve = false)
    }

    /** « Un bout » placed when a stem cut before has none (a project of before): on its first piece, else two bars from [shownFrom]. */
    fun ensureSpan(shownFrom: Long = 0L) {
        if (span != null) return
        val s = stemCuts()
        val first = s.pieces.takeIf { it != Cuts.whole(frames) }.orEmpty().map { it.start until it.end }
        val placed = firstSpan(first, shownFrom)?.byTheScreen() ?: return
        cuts = cuts.with(s.copy(span = placed))
        save(shelve = false)
    }

    /**
     * « Un bout » first placed: on the magnet's beats, so that its length reads in beats or bars. C18-remix-150: on the
     * drums, the bass and the rest it is a bar long at least and starts on a beat, whatever the magnet: what comes
     * before a late first beat is no piece to start with.
     */
    private fun firstSpan(found: List<LongRange>, shownFrom: Long): CutPiece? {
        val onBeats = stem != VOCALS_STEM && hasGrid
        val long = if (onBeats) found.filter { it.last + 1 - it.first >= (4 * beat).toLong() - 1 } else found
        val m = if (onBeats && magnet == CutMagnet.Free) CutMagnet.Beat else magnet
        val placed = Cuts.firstSpan(long, shownFrom, frames, beat, firstBeat, BOARD_RATE)?.let { Cuts.spanOnGrid(it, m, beat, firstBeat, frames) }
        if (!onBeats || placed == null || placed.start > 0L) return placed
        // The grid's line before the file's start was brought back to 0, which is no beat: the song's first one is.
        val start = (firstBeat - floor(firstBeat / beat) * beat).roundToLong()
        val end = max(placed.end, (start + 4 * beat).roundToLong())
        if (end <= frames) return placed.copy(start = start, end = end)
        // S-09-6: a song shorter than a bar: the whole beats it holds from there.
        val beats = floor((frames - start) / beat)
        return if (beats >= 1) placed.copy(start = start, end = (start + beats * beat).roundToLong().coerceAtMost(frames)) else placed
    }

    /**
     * « Début ici » (or « Fin ici », [end]) of « Un bout » at [at], stuck by the magnet: one undo
     * step; past the other bar the piece moves there whole (see [Cuts.spanStartHere]). « Fin ici » only
     * ever moves the end (F20-B, CMA-04): a line on or before « Début » puts « Fin » one beat (a quarter
     * of a second without a grid) after « Début », never the whole piece.
     */
    fun setSpanEdge(end: Boolean, at: Long): Boolean {
        knownAgain()
        val now = span ?: return false
        val f = stuck(at)
        if (!end) return place(Cuts.spanStartHere(now, f, frames))
        val shortest = max(Cuts.MIN_FRAMES, if (hasGrid) beat.toLong() else BOARD_RATE / 4L)
        val to = if (f >= now.start + Cuts.MIN_FRAMES) f else now.start + shortest
        return place(Cuts.spanEnd(now, to, frames))
    }

    /**
     * What is heard when a bar of « Un bout » is let go (Début: [end] false, the piece from its new
     * start; Fin: its last [PREVIEW_SECONDS] up to the new end), so each move is judged by ear at once.
     */
    fun previewAfter(end: Boolean, fade: BoardFade = BoardFade.Small): StemSelection? {
        val sp = span ?: return null
        val from = if (end) max(sp.start, sp.end - PREVIEW_SECONDS * BOARD_RATE) else sp.start
        return StemSelection(setId, stem, from, sp.end, fade.inMs, fade.outMs)
    }

    /**
     * TalkBack's « avancer / reculer d'un temps » on « Début » (or « Fin », [end]): [beats] beats
     * later (earlier when negative), on the beats; a quarter of a second each without a tempo.
     */
    fun nudgeSpan(end: Boolean, beats: Int): Boolean {
        knownAgain()
        val now = span ?: return false
        val edge = if (end) now.end else now.start
        val to = if (hasGrid) Cuts.magnet(Math.round(edge + beats * beat), CutMagnet.Beat, beat, firstBeat)
        else edge + beats.toLong() * BOARD_RATE / 4
        return place(if (end) Cuts.spanEnd(now, to, frames) else Cuts.spanStart(now, to))
    }

    /**
     * Auto cuts [mode] found between [from] and [to] ([found]) in place of the pieces there. C18-remix-02: when the
     * pieces outside would no longer all fit, nothing changes ([refused]).
     */
    fun applyAuto(mode: AutoCut, from: Long, to: Long, found: List<LongRange>): Boolean {
        refused = null
        if (!Cuts.roomFor(pieces, from, to, found)) return refuse(CutRefusal.TooMany)
        return edit { s ->
            val pieces = Cuts.replaceIn(s.pieces, from, to, found)
            s.copy(pieces = pieces, chosen = keepChoice(s, pieces).filter { pieces[it].end <= from || pieces[it].start >= to }, auto = mode.name)
        }
    }

    /** S-09-4: how many pieces start at [stop] or after it: « Mesures » that stops there leaves them no room. */
    fun piecesAfter(stop: Long): Int = if (pieces == Cuts.whole(frames)) 0 else pieces.count { it.start >= stop }

    /** V1-035: the pieces shown were chosen in the « Coupes » menu: asked for from then on, though they are where the screen had put them. One undo step, back to where the choice was made. */
    fun askForPieces() {
        val s = stemCuts()
        if (s.pieces.none { it.placed() }) return
        pushUndo()
        cuts = cuts.with(s.copy(pieces = s.pieces.map { if (it.placed()) it.wanted() else it }))
        save()
    }

    fun toggleChosen(i: Int) {
        if (i !in pieces.indices) return
        val p = pieces[i]
        val key = Triple(stem, p.start, p.end)
        if (i in chosen) ticked.remove(key) else ticked.add(key)
        setChosen(chosen.toMutableSet().apply { if (!add(i)) remove(i) }.sorted())
    }

    private fun setChosen(now: List<Int>) {
        // Ticking is no cut to undo: kept without an undo step.
        cuts = cuts.with(stemCuts().copy(chosen = now))
        save()
    }

    /**
     * Audit ultra round 3, zone 1, n° 9 (seat B c): a touch on a piece of the curve ticks it (or unticks it), as its line in
     * the list does: the pieces of « Phrases » could not be chosen where they are seen. Outside a piece: nothing.
     */
    fun touchPiece(at: Long): Boolean {
        if (single) return false
        val i = Cuts.pieceAt(pieces, at).takeIf { it in pieces.indices } ?: return false
        toggleChosen(i)
        return true
    }

    /**
     * Tour 6, control Ba-2 (A7): a touch on a piece's body in « Phrases », « Attaques », « Mesures » chooses it — it is
     * added, never taken out, so placing the play head again in a chosen piece keeps it chosen (its number or its tile
     * untick it). False in « Un bout » or off the pieces.
     */
    fun choosePieceAt(at: Long): Boolean {
        if (single) return false
        val i = Cuts.pieceAt(pieces, at).takeIf { it in pieces.indices } ?: return false
        if (i !in chosen) setChosen((chosen + i).sorted())
        return true
    }

    /** « Tout choisir », or none when all are. */
    fun chooseAll() {
        val all = pieces.indices.toList()
        ticked.removeAll { it.first == stem }
        if (chosen.size != all.size) pieces.forEach { ticked.add(Triple(stem, it.start, it.end)) }
        cuts = cuts.with(stemCuts().copy(chosen = if (chosen.size == all.size) emptyList() else all))
        save()
    }

    // --- A cut moved by a finger: one undo step for the whole move, saved when it lifts ---------

    private var moving: Cuts.Line? = null
    private var movingFrom: StemCuts? = null

    /** ↶ as it was before the move, for [cancelMove]. */
    private var undoBefore: List<Step> = emptyList()
    private var redoBefore: List<Step> = emptyList()

    /** « Un bout »: the bar moving (false « Début », true « Fin »), null when none; the span before the move. */
    private var movingEdge: Boolean? = null
    private var spanFrom: CutPiece? = null

    /** Whether the moving cut really moved yet: the undo step and the save wait for that. */
    private var moved = false

    /**
     * The cut line within [slop] frames of [frame] starts following the finger; false when none is
     * there, or when another line is within twice [slop] of it (the whole song shown, cut every bar:
     * a touch places the play head, the lines are grabbed once zoomed in).
     */
    fun beginMove(frame: Long, slop: Long): Boolean {
        if (single) {
            knownAgain()
            val edge = spanEdgeNear(frame, slop) ?: return false
            movingEdge = edge
            spanFrom = span
            moved = false
            return true
        }
        val line = grabbable(frame, slop) ?: return false
        moving = line
        movingFrom = stemCuts()
        moved = false
        return true
    }

    /**
     * « Un bout »: the bar a finger at [frame] grabs within [slop] frames (false « Début », true
     * « Fin »), the nearer one; both within reach (a short piece): the one on the finger's side.
     */
    fun spanEdgeNear(frame: Long, slop: Long): Boolean? {
        val sp = span ?: return null
        val toStart = abs(frame - sp.start)
        val toEnd = abs(frame - sp.end)
        return when {
            toStart > slop && toEnd > slop -> null
            toStart <= slop && toEnd <= slop -> if (frame > sp.end) true else if (frame < sp.start) false else toEnd < toStart
            else -> toEnd <= slop
        }
    }

    /** The line a finger at [frame] grabs with a zone of [slop] frames, null when none (or too crowded). */
    fun grabbable(frame: Long, slop: Long): Cuts.Line? {
        val all = Cuts.lines(pieces)
        val i = all.indices.filter { abs(all[it].frame - frame) <= slop }.minByOrNull { abs(all[it].frame - frame) } ?: return null
        val at = all[i].frame
        val near = listOfNotNull(all.getOrNull(i - 1), all.getOrNull(i + 1)).any { abs(it.frame - at) <= 2 * slop }
        return if (near) null else all[i]
    }

    /** Where the moved cut is now (stuck by the magnet), null when none moves. */
    var movedTo by mutableStateOf<Long?>(null)
        private set

    fun moveTo(frame: Long) {
        movingEdge?.let { end ->
            val from = spanFrom ?: return
            val now = if (end) Cuts.spanEnd(from, stuck(frame), frames) else Cuts.spanStart(from, stuck(frame))
            movedTo = if (end) now.end else now.start
            if (!moved) {
                if (now == from) return
                keepBefore()
                pushUndo()
                moved = true
            }
            settle(now)
            return
        }
        val line = moving ?: return
        val from = movingFrom ?: return
        val now = Cuts.moveLine(from.pieces, line, stuck(frame), frames)
        movedTo = Cuts.movedLine(now, line).frame
        if (!moved) {
            if (now == from.pieces) return
            keepBefore()
            pushUndo()  // one undo step for the whole move, on its first real change
            moved = true
        }
        // AIL-22: from the pieces AND the ticks the finger found. A line only moves bounds: the ticks do not change hands.
        val placed = withPieces(from, now)
        cuts = cuts.with(if (now.size == from.pieces.size) placed.copy(chosen = from.chosen) else placed)
    }

    private fun keepBefore() {
        undoBefore = history.toList()
        redoBefore = future.toList()
    }

    /**
     * C18-remix-169, C18-remix-170: the finger was going up the page, or a second one came to zoom: nothing was moved.
     * The cuts, « Un bout » and ↶ are those of before the finger.
     */
    fun cancelMove() {
        if (moved) {
            val was = history.last()
            history.clear()
            history.addAll(undoBefore)
            undoCount = history.size
            future.addAll(redoBefore)
            redoCount = future.size
            unmarked = false
            cuts = was.cuts
            follow = was.follow
            // What [settle] set aside in the workshop is its track's again, as [undo] does.
            cuts.of(stem)?.span?.id?.takeIf { was.follow != null && it in setAside }?.let {
                shelf?.takeBack(setId, it)
                setAside -= it
            }
        }
        moved = false
        endMove()
    }

    /**
     * The finger lifted: saved once when the cut really moved. Returns the
     * bar of « Un bout » that really moved (false « Début », true « Fin »), null otherwise.
     */
    fun endMove(): Boolean? {
        if (moving == null && movingEdge == null) return null
        // A line brought back where it was: nothing to save, nothing for ↶ to take back (AIL-22).
        if (moved && movingFrom?.pieces == pieces) return null.also { cancelMove() }
        // The same for a bar of « Un bout » (S-46-4).
        val from = spanFrom.takeIf { movingEdge != null }
        if (moved && from != null && from.start == span?.start && from.end == span?.end) return null.also { cancelMove() }
        val edge = movingEdge.takeIf { moved }
        moving = null
        movingEdge = null
        spanFrom = null
        movingFrom = null
        movedTo = null
        undoBefore = emptyList()
        redoBefore = emptyList()
        if (moved) {
            if (edge != null) placedOn = placedOn + stem
            save()
        }
        moved = false
        return edge
    }

    /**
     * C18-remix-07: « ↶ défait ce que je vois, ou me ramène sur la piste où il défait »: a step made on another stem
     * shows that stem again (unless its passage is the one shown here: it goes back in view), and only that stem goes
     * back: what the others got meanwhile (their first cuts, « Un bout ») stays.
     */
    fun undo() {
        val step = history.removeLastOrNull() ?: return
        undoCount = history.size
        val aside = step.cuts.of(step.stem)?.span?.id?.takeIf { it in setAside }
        future.addLast(Step(cuts, following(), step.stem, mode, aside, step.mark))
        redoCount = future.size
        back(step)
    }

    /** V2-020, « Rétablir »: the last step ↶ took back is there again, the piece it had set aside set aside again. */
    fun redo() {
        val step = future.removeLastOrNull() ?: return
        redoCount = future.size
        history.addLast(Step(cuts, following(), step.stem, mode))
        undoCount = history.size
        unmarked = true
        step.aside?.let {
            shelf?.free(setId, it)
            setAside += it
        }
        back(step)
    }

    /** The stem of [step] as it was, in view (see [undo]). */
    private fun back(step: Step) {
        refused = null
        val before = step.cuts
        val followed = step.follow
        if (step.stem != stem && !(single && step.mode == AutoCut.Selection && following()?.from == step.stem)) {
            follow = null
            stem = step.stem
        }
        // The same between « Un bout » and the pieces: what goes back is in view.
        if (single != (step.mode == AutoCut.Selection)) mode = step.mode
        val old = before.of(step.stem)?.withSent()
        cuts = if (old != null) cuts.with(old) else cuts.copy(stems = cuts.stems.filter { it.stem != step.stem })
        // C18-remix-67: the menu says the cuts that are back, not those just taken back.
        if (!single && cutYet) mode = auto
        // The passage that follows goes back with the piece it comes from.
        follow = followed?.takeIf { it.stem == stem }
            ?: following()?.let { f ->
                val was = followed?.takeIf { it.stem == f.from }?.piece ?: before.of(f.from)?.span ?: f.piece
                val own = before.of(stem)?.span
                if (own != null && own.start == was.start && own.end == was.end) null else f.copy(piece = CutPiece(was.start, was.end))
            }
        // COUPE-DOUBLE: a piece a passage had set aside is its track's again: moving it moves it, not a copy.
        old?.span?.id?.takeIf { it in setAside }?.let {
            shelf?.takeBack(setId, it)
            setAside -= it
        }
        save(of = step.stem)
    }

    // --- What the actions take ---------------------------------------------------------------

    fun selection(i: Int, fade: BoardFade = BoardFade.Small): StemSelection? =
        pieces.getOrNull(i)?.let { StemSelection(setId, stem, it.start, it.end, fade.inMs, fade.outMs) }

    /** « Un bout » as the actions take it. */
    fun spanSelection(fade: BoardFade = BoardFade.Small): StemSelection? =
        span?.let { StemSelection(setId, stem, it.start, it.end, fade.inMs, fade.outMs) }

    /** What the send buttons send: « Un bout » by itself, else the ticked pieces. */
    fun toSend(): List<StemSelection> = if (single) listOfNotNull(spanSelection()) else chosenSelections()

    /** The ticked pieces, in time order. */
    fun chosenSelections(): List<StemSelection> = chosen.sorted().mapNotNull { selection(it) }

    /** Their total length, in frames. */
    val chosenFrames: Long get() = chosen.sumOf { pieces.getOrNull(it)?.frames ?: 0L }

    companion object {
        const val MAX_UNDO = 50

        /** S-39-8: the steps of ↶ kept on the phone for after the app is closed. */
        const val KEPT_STEPS = 10

        /** The identity of a piece the screen placed starts so ([placed]). */
        private const val PLACED = "auto:"

        /** « Fin » let go: this many seconds before it are heard. */
        const val PREVIEW_SECONDS = 2L
    }
}

/** Why a tool of the cut screen changed nothing. */
enum class CutRefusal {
    /** No piece under the play head. */
    Gap,

    /** The piece leaves no room for two of [Cuts.MIN_FRAMES] (« Début », « Fin »: it is as short as one gets), S-09-6. */
    TooShort,

    /** The stem has its [Cuts.MAX_PIECES] pieces. */
    Full,

    /** The new auto cuts and the pieces kept around them are more than [Cuts.MAX_PIECES]. */
    TooMany,

    /** The play head is too near the piece's edge. */
    Edge,

    /** Not one whole beat of room between the neighbours. */
    NoRoom,
}

/** The auto cuts, worked on a song's stem (a worker thread, inside [StemBoardHost.withSong]). */
object SongCutFinder {
    /** The loudness is read one value every this many frames (6 kHz), as the phrases of the stem board. */
    const val FACTOR = 8

    /** 10 ms windows for the attacks: this many loudness values each. */
    private const val ATTACK_VALUES = 60

    fun find(src: StemSource, edits: StemEdits, stem: Int, mode: AutoCut, from: Long, to: Long): List<LongRange> {
        val a = from.coerceIn(0L, src.frames)
        val z = to.coerceIn(a, src.frames)
        if (z - a < Cuts.MIN_FRAMES) return emptyList()
        val beat = Cuts.beatFrames(src.songBpm, StemSelection.SAMPLE_RATE)
        return when (mode) {
            // « Un bout » is placed, not found.
            AutoCut.Selection -> emptyList()
            AutoCut.Bars -> Cuts.bars(a, z, beat, src.firstBeatFrame)
            AutoCut.Phrases -> {
                val energy = energyIn(src, stem, a, z)
                phrases(edits, energy, FACTOR, a, z, beat, src.firstBeatFrame, Cuts.MAX_PIECES)
            }
            AutoCut.Attacks -> {
                val e = energyIn(src, stem, a, z).data
                val windows = FloatArray(e.size / ATTACK_VALUES) { w ->
                    var sum = 0.0
                    for (i in w * ATTACK_VALUES until (w + 1) * ATTACK_VALUES) sum += e[i].toDouble() * e[i]
                    sqrt(sum / ATTACK_VALUES).toFloat()
                }
                Cuts.attacks(windows, ATTACK_VALUES * FACTOR, a, StemSelection.SAMPLE_RATE).map { it.first until min(z, it.last + 1) }
            }
        }
    }

    /**
     * The phrases of [energy] (one value every [factor] frames from [a] to [z]), in the song's frames, on its beats.
     * C18-remix-108: a beat is rarely a whole number of values: rounded, the grid drifted, by 33 ms at the 400th beat
     * of a song at 128 bpm, and the phrases of the end started late. Where rounding would shift it, the phrases are
     * asked for without a grid and put on the exact one here, by the editor's own rule.
     */
    fun phrases(edits: StemEdits, energy: Pcm, factor: Int, a: Long, z: Long, beat: Double, firstBeat: Long, max: Int): List<LongRange> {
        fun song(found: List<LongRange>) = found.map { (a + it.first * factor) until min(z, a + (it.last + 1) * factor) }.filter { !it.isEmpty() }
        val whole = Math.round(beat / factor)
        if (beat <= 0) return song(edits.phrases(energy, null, max, 0L))
        if (whole > 0 && abs(whole * factor.toDouble() - beat) < 1e-3) return song(edits.phrases(energy, whole, max, Math.floorDiv(firstBeat - a, factor.toLong())))
        val tol = StemEditor.SNAP_TOLERANCE_MS.toLong() * StemSelection.SAMPLE_RATE / 1000
        val out = ArrayList<LongArray>()
        for (p in song(edits.phrases(energy, null, Int.MAX_VALUE, 0L))) {
            val s = max(a, (firstBeat + floor((p.first + tol - firstBeat) / beat) * beat).roundToLong())
            val e = min(z, (firstBeat + ceil((p.last + 1 - tol - firstBeat) / beat) * beat).roundToLong())
            if (e <= s) continue
            val last = out.lastOrNull()
            if (last != null && s < last[1]) last[1] = max(last[1], e) else out += longArrayOf(s, e)
        }
        return out.sortedByDescending { it[1] - it[0] }.take(max).sortedBy { it[0] }.map { it[0] until it[1] }
    }

    /**
     * Stem [stem]'s loudness between [from] and [to], mono, one root mean square every [FACTOR]
     * frames, read ten seconds at a time (the window of a phone's screen, or the whole song).
     */
    fun energyIn(src: StemSource, stem: Int, from: Long, to: Long): Pcm {
        val out = FloatArray(((to - from + FACTOR - 1) / FACTOR).toInt())
        val piece = 10L * StemSelection.SAMPLE_RATE
        var start = from
        while (start < to) {
            val data = src.read(stem, start, min(piece, to - start), fitted = false)
            val got = data.size / 2
            if (got == 0) break
            var f = 0
            while (f < got) {
                val end = min(got, f + FACTOR)
                var sum = 0.0
                for (i in f * 2 until end * 2) sum += data[i].toDouble() * data[i]
                val k = ((start - from + f) / FACTOR).toInt()
                if (k < out.size) out[k] = sqrt(sum / ((end - f) * 2)).toFloat()
                f = end
            }
            start += got
        }
        return Pcm(out, 1, StemSelection.SAMPLE_RATE / FACTOR)
    }
}
