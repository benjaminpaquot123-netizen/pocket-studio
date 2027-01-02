package com.pocketstudio.model

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.UUID

/**
 * The words an automatic name is made of, given by the app in the language of the moment: the [stem]'s name
 * (0 drums, 1 bass, 2 other, 3 voice) and the [kind] of cut (an [AutoCut] name, or nothing) with its number.
 */
class ShelfWords(val stem: (Int) -> String, val kind: (String, Int) -> String)

/**
 * One piece on the workshop's shelf: [start] until [end] of stem [stem], with a [name], a [color] of the palette
 * (1..[CutShelf.COLORS]) and an identity ([id]) that survives every retouch. [free]: it no longer follows the cut
 * screen (a copy, a piece sent, a piece of another project): nothing there moves or removes it. [span]: it was made
 * as « Un bout ». [kind] is the cut mode it came from, [createdAt] when it was made.
 */
@Serializable
data class ShelfPiece(
    val id: String,
    val stem: Int,
    val start: Long,
    val end: Long,
    val loop: Boolean = false,
    val name: String = "",
    val color: Int = 0,
    val kind: String = "",
    val createdAt: Long = 0L,
    val free: Boolean = false,
    val span: Boolean = false,
    /** Remix audit 1215, W9: where the piece was put, the last [CutShelf.USES] (« Pad 5 », « Refrain », « Live »). */
    val uses: List<PieceUse> = emptyList(),
    /** C18-remix-11: the sound each live pad of [uses] was given (pad to its file), so an update knows its own. */
    @EncodeDefault(EncodeDefault.Mode.NEVER) val padFiles: Map<Int, String> = emptyMap(),
    /** C18-remix-172: the bounds (start, end) each sound of [padFiles] was cut at; absent when not known. */
    @EncodeDefault(EncodeDefault.Mode.NEVER) val padCuts: Map<Int, List<Long>> = emptyMap(),
    /** V2-124: the song each place of [uses] is in ([PieceUse.place] to it); absent for a piece put before that was kept. */
    @EncodeDefault(EncodeDefault.Mode.NEVER) val useSongs: Map<String, PieceSong> = emptyMap(),
) {
    /** The song [use] is in, null when not known. */
    fun songOf(use: PieceUse): PieceSong? = useSongs[use.place]

    /** The live pads given this piece's sound as it is now (its bounds not moved since), each with its file. */
    val padsAsCut: Map<Int, String> get() = padFiles.filterKeys { padCuts[it] == listOf(start, end) }


    val frames: Long get() = end - start
}

/** The song (project) a piece was put in: its identity, "" when not known, and its [name] on that day. */
@Serializable
data class PieceSong(val id: String = "", val name: String = "") {
    /** The same song: by identity when both have one (a renamed song stays itself), else by name. */
    fun isSame(other: PieceSong): Boolean = if (id.isNotEmpty() && other.id.isNotEmpty()) id == other.id else name == other.name
}

/**
 * Remix audit 1215, W9: one place a piece was put: live pad [pad] ([PAD]), the song's part [part] ([TRACK]), the
 * Live ([LIVE]). Said when it was put, never read back from a project (a pad emptied elsewhere still says it).
 */
@Serializable
data class PieceUse(val kind: String, val pad: Int = -1, val part: String = "") {
    /** The sound a live pad was given, kept by the shelf ([ShelfPiece.padFiles]); no part of what makes two uses the same. */
    @kotlinx.serialization.Transient
    var file: String = ""
        private set

    /** The bounds (start, end) that sound was cut at, null when not known ([ShelfPiece.padCuts]). */
    @kotlinx.serialization.Transient
    var cut: List<Long>? = null
        private set

    /** V2-124: the song it is in, kept by the shelf ([ShelfPiece.useSongs]); null when not known. */
    @kotlinx.serialization.Transient
    var song: PieceSong? = null
        private set

    /** What tells this place from the others, whatever the song: the key of [ShelfPiece.useSongs]. */
    val place: String get() = "$kind:$pad:$part"

    fun of(file: String, cut: List<Long>? = null): PieceUse = copy().also { it.file = file; it.cut = cut; it.song = song }

    fun inSong(song: PieceSong?): PieceUse = copy().also { it.file = file; it.cut = cut; it.song = song }

    companion object {
        const val PAD = "pad"
        const val TRACK = "track"
        const val LIVE = "live"
    }
}

/**
 * A song's shelf: its [pieces] and the [board] the cut screen reads back (the cuts as they stand, every piece of
 * the shelf stamped with its identity). [title] is kept even when the stems are gone from the phone.
 */
@Serializable
data class ShelfSong(
    val setId: String,
    val title: String = "",
    val pieces: List<ShelfPiece> = emptyList(),
    val board: List<StemCuts> = emptyList(),
    val updatedAt: Long = 0L,
)

/**
 * The workshop's shelf (lot ATELIER-RANGEMENT): the pieces cut out of every song, by song, outside any project.
 * The shelf is the truth about pieces: a project only carries a copy of the cuts of its song. Every operation
 * returns a new shelf, or this very one when it changes nothing (an unknown song or piece is never an error).
 * [migrated] remembers the old projects whose cuts were already brought in, so that they come once only.
 */
@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class CutShelf(
    @EncodeDefault val version: Int = VERSION,
    val songs: List<ShelfSong> = emptyList(),
    val migrated: List<String> = emptyList(),
) {
    fun song(setId: String): ShelfSong? = songs.firstOrNull { it.setId == setId }

    fun piece(setId: String, id: String): ShelfPiece? = song(setId)?.pieces?.firstOrNull { it.id == id }

    /** The pieces of song [setId] (of one [stem] when given) as the workshop shows them: the last made first. */
    fun pieces(setId: String, stem: Int? = null): List<ShelfPiece> =
        song(setId)?.pieces.orEmpty().filter { stem == null || it.stem == stem }.sortedWith(SHOWN)

    /** The cuts of song [setId] as the cut screen opens them, null when the shelf does not know the song. */
    fun cutsOf(setId: String): SongCuts? = song(setId)?.let { SongCuts(setId, it.board) }

    /** The songs that still have a piece: their stems are never purged. */
    fun songsWithPieces(): Set<String> = songs.filter { it.pieces.isNotEmpty() }.map { it.setId }.toSet()

    /**
     * The cut screen saved [cuts] (a song of [frames]): the shelf follows. A piece known by its identity is
     * retouched (its name and colour stay); a new one gets an identity, an automatic name and its stem's colour;
     * a piece gone from the board leaves the shelf, unless it is [ShelfPiece.free]. The whole stem is no piece;
     * « Un bout » always is one. A piece that comes back with an identity the shelf forgot (an undo) is the piece
     * it was, with the name it carries. An empty [title] keeps the one known.
     */
    fun record(cuts: SongCuts, title: String, frames: Long, now: Long, words: ShelfWords, ids: () -> String = ::freshId): CutShelf {
        val setId = cuts.setId?.takeIf { it.isNotBlank() } ?: return this
        if (frames <= 0) return this
        val known = song(setId)
        val stems = cuts.stems.filter { it.stem in 0 until SongCuts.STEMS }.distinctBy { it.stem }
        val old = known?.pieces.orEmpty()
        val bound = old.filter { !it.free }.associateBy { it.id }
        val loose = old.filter { it.free }
        val slots = slots(stems, frames)
        val found = arrayOfNulls<ShelfPiece>(slots.size)
        val taken = HashSet<String>()

        // First the pieces the shelf knows by their identity.
        slots.forEachIndexed { i, s ->
            val was = bound[s.piece.id] ?: return@forEachIndexed
            if (taken.add(was.id)) found[i] = was.at(s)
        }
        // Then those it knows by their place, and the list of those to make.
        val looseIds = loose.map { it.id }.toSet()
        val reborn = HashMap<Int, String>()
        val toMake = ArrayList<Int>()
        slots.forEachIndexed { i, s ->
            if (found[i] != null) return@forEachIndexed
            val p = s.piece
            if (p.id.length in 1..MAX_ID && p.id !in bound && p.id !in looseIds && taken.add(p.id)) {
                reborn[i] = p.id
                toMake += i
                return@forEachIndexed
            }
            val twin = bound.values.firstOrNull { it.id !in taken && it.sits(s.stem, p) }
            when {
                twin != null -> { taken += twin.id; found[i] = twin.at(s) }
                // In the shadow of a free piece (the one just sent): not a second piece.
                loose.any { it.sits(s.stem, p) } -> Unit
                else -> toMake += i
            }
        }
        val current = ArrayList<ShelfPiece>(loose).apply { addAll(found.filterNotNull()) }
        val usedIds = HashSet<String>(taken).apply { old.forEach { add(it.id) } }
        val fresh = ArrayList<ShelfPiece>()
        for (i in toMake) {
            val s = slots[i]
            val names = current.map { it.name }
            val carried = if (i in reborn) clean(s.piece.name) else ""
            val made = ShelfPiece(
                id = reborn[i] ?: uniqueId(ids, usedIds),
                stem = s.stem, start = s.piece.start, end = s.piece.end, loop = s.piece.loop,
                name = if (carried.isNotEmpty()) MySounds.freeName(carried, names) else autoName(s.stem, s.kind, names, words, current.count { it.stem == s.stem && it.kind == s.kind } + 1),
                color = s.piece.color.takeIf { i in reborn && it in 1..COLORS } ?: (s.stem + 1),
                kind = s.kind, createdAt = now, span = s.span,
            )
            found[i] = made
            current += made
            fresh += made
        }

        val byId = found.filterNotNull().associateBy { it.id }
        val pieces = old.mapNotNull { if (it.free) it else byId[it.id] } + fresh
        val at = HashMap<Pair<Int, Int>, ShelfPiece>()
        slots.forEachIndexed { i, s -> found[i]?.let { at[s.stem to s.index] = it } }
        val board = stems.map { s ->
            s.copy(
                pieces = s.pieces.mapIndexed { i, p -> at[s.stem to i]?.let { p.stamped(it) } ?: p.unknown() },
                span = s.span?.let { sp -> at[s.stem to SPAN]?.let { sp.stamped(it) } ?: sp.unknown() },
            )
        }
        val next = ShelfSong(setId, clean(title, MAX_TITLE).ifEmpty { known?.title.orEmpty() }, pieces, board, known?.updatedAt ?: 0L)
        if (known == null && pieces.isEmpty()) return this
        if (next == known) return this
        return withSong(next.copy(updatedAt = now))
    }

    /**
     * A project is opened on its song with the [cuts] it carries. A song the shelf does not know takes them whole
     * (as [record]). For a song it knows, the shelf stays the truth: only the pieces without an identity (those of
     * a project of before) that it has not at the very same place are added, as free pieces, and once only for a
     * given set of cuts: a piece removed in the workshop does not come back each time its old project opens.
     */
    fun adopt(cuts: SongCuts, title: String, frames: Long, now: Long, words: ShelfWords, ids: () -> String = ::freshId): CutShelf {
        val setId = cuts.setId?.takeIf { it.isNotBlank() } ?: return this
        if (frames <= 0) return this
        val stems = cuts.stems.filter { it.stem in 0 until SongCuts.STEMS }.distinctBy { it.stem }
        val nameless = slots(stems, frames).filter { it.piece.id.isEmpty() }
        val key = "$setId:" + java.lang.Long.toHexString(fingerprint(nameless))
        val known = song(setId) ?: return if (gone(setId)) this
            else record(cuts, title, frames, now, words, ids).let { if (nameless.isEmpty() || it === this) it else it.marked(key) }
        if (nameless.isEmpty() || key in migrated) return this
        val current = ArrayList(known.pieces)
        val usedIds = HashSet(known.pieces.map { it.id })
        for (s in nameless) {
            if (current.size >= MAX_SONG_PIECES) break
            if (current.any { it.sits(s.stem, s.piece) }) continue
            current += ShelfPiece(
                id = uniqueId(ids, usedIds),
                stem = s.stem, start = s.piece.start, end = s.piece.end, loop = s.piece.loop,
                name = autoName(s.stem, s.kind, current.map { it.name }, words, current.count { it.stem == s.stem && it.kind == s.kind } + 1),
                color = s.stem + 1, kind = s.kind, createdAt = now, free = true,
            )
        }
        val next = if (current.size == known.pieces.size) this else withSong(known.copy(pieces = current, updatedAt = now))
        return next.marked(key)
    }

    /**
     * The piece renamed: spaces tidied, [MAX_NAME] signs at most; an empty name takes the automatic one again, a
     * name another piece of the song has gets a number. The cut screen shows it too.
     */
    fun rename(setId: String, id: String, name: String, words: ShelfWords): CutShelf {
        val piece = piece(setId, id) ?: return this
        val others = song(setId)?.pieces.orEmpty().filter { it.id != id }.map { it.name }
        val asked = clean(name)
        return relabel(setId, id, if (asked.isEmpty()) autoName(piece.stem, piece.kind, others, words, 1) else asked, piece.color)
    }

    /** The piece in colour [color], brought back into the palette. */
    fun recolor(setId: String, id: String, color: Int): CutShelf {
        val piece = piece(setId, id) ?: return this
        return relabel(setId, id, piece.name, color.coerceIn(1, COLORS))
    }

    /** The piece with this [name] (made unique in its song) and [color], on the shelf and on the board. */
    internal fun relabel(setId: String, id: String, name: String, color: Int): CutShelf {
        val song = song(setId) ?: return this
        val piece = song.pieces.firstOrNull { it.id == id } ?: return this
        val unique = MySounds.freeName(name, song.pieces.filter { it.id != id }.map { it.name })
        val next = piece.copy(name = unique, color = color)
        if (next == piece) return this
        val board = if (piece.free) song.board else song.board.map { s ->
            if (s.stem != piece.stem) s else s.copy(
                pieces = s.pieces.map { if (it.id == id) it.stamped(next) else it },
                span = s.span?.let { if (it.id == id) it.stamped(next) else it },
            )
        }
        return withSong(song.copy(pieces = song.pieces.map { if (it.id == id) next else it }, board = board))
    }

    /**
     * The piece leaves the shelf. In the song it leaves a gap, as « Enlever » does in the cut screen: its
     * neighbours do not move, and the ticks stay on the pieces they were on.
     */
    fun remove(setId: String, id: String): CutShelf {
        val song = song(setId) ?: return this
        val piece = song.pieces.firstOrNull { it.id == id } ?: return this
        val board = if (piece.free) song.board else song.board.map { s ->
            val i = s.pieces.indexOfFirst { it.id == id }
            when {
                s.stem != piece.stem -> s
                s.span?.id == id -> s.copy(span = null)
                i < 0 -> s
                else -> s.copy(pieces = s.pieces.filterIndexed { k, _ -> k != i }, chosen = s.chosen.filter { it != i }.map { if (it > i) it - 1 else it })
            }
        }
        return withSong(song.copy(pieces = song.pieces.filter { it.id != id }, board = board))
    }

    /**
     * Remix audit 1215, W12: the song and all its pieces leave the shelf (the workshop's « Supprimer la chanson et ses
     * bouts »). Its old projects keep what they placed; their cuts never bring the pieces back ([gone]).
     */
    fun removeSong(setId: String): CutShelf =
        if (song(setId) == null) this else copy(songs = songs.filter { it.setId != setId }).marked(goneKey(setId))

    /** The song's pieces were thrown away on purpose (until a new cut of it comes in). */
    fun gone(setId: String): Boolean = song(setId) == null && goneKey(setId) in migrated

    private fun goneKey(setId: String) = "$setId:gone"

    /**
     * [piece] back on the shelf as it was (an undo). It takes its place in the song again when that place is
     * still empty; else it comes back as a free piece, and nothing is lost.
     */
    fun restore(setId: String, piece: ShelfPiece): CutShelf {
        val song = song(setId) ?: return this
        if (piece.id.isEmpty() || song.pieces.any { it.id == piece.id }) return this
        val named = piece.copy(name = MySounds.freeName(piece.name, song.pieces.map { it.name }))
        val stem = song.board.firstOrNull { it.stem == piece.stem }
        val placed = when {
            named.free || stem == null -> null
            named.span -> if (stem.span == null) stem.copy(span = CutPiece(named.start, named.end).stamped(named)) else null
            stem.pieces.size >= Cuts.MAX_PIECES || stem.pieces.any { it.start < named.end && named.start < it.end } -> null
            else -> {
                val i = stem.pieces.count { it.start < named.start }
                val pieces = stem.pieces.toMutableList().apply { add(i, CutPiece(named.start, named.end, named.loop).stamped(named)) }
                stem.copy(pieces = pieces, chosen = stem.chosen.map { if (it >= i) it + 1 else it })
            }
        }
        val back = if (placed == null) named.copy(free = true) else named
        val board = if (placed == null) song.board else song.board.map { if (it.stem == placed.stem) placed else it }
        return withSong(song.copy(pieces = song.pieces + back, board = board))
    }

    /** W9: every piece of song [setId] that is [stem] from [start] to [end] now serves at [use] (said once, the last [USES]). */
    fun used(setId: String, stem: Int, start: Long, end: Long, use: PieceUse): CutShelf =
        serving(setId, stem, start, end) { piece ->
            val uses = ((piece.uses - use) + use).takeLast(USES)
            // A put that does not say its sound forgets the one known: it is no longer there.
            val files = if (use.kind != PieceUse.PAD) piece.padFiles else if (use.file.isEmpty()) piece.padFiles - use.pad else piece.padFiles + (use.pad to use.file)
            val cut = use.cut ?: piece.padCuts[use.pad]?.takeIf { piece.padFiles[use.pad] == use.file }
            val cuts = if (use.kind != PieceUse.PAD) piece.padCuts else if (cut == null) piece.padCuts - use.pad else piece.padCuts + (use.pad to cut)
            val still = uses.filter { it.kind == PieceUse.PAD }.map { it.pad }.toSet()
            // As for the sounds: a put that does not say its song forgets the one known.
            val song = use.song
            val songs = if (song == null) piece.useSongs - use.place else piece.useSongs + (use.place to song)
            val places = uses.map { it.place }.toSet()
            piece.copy(
                uses = uses, padFiles = files.filterKeys { it in still }, padCuts = cuts.filterKeys { it in still && it in files },
                useSongs = songs.filterKeys { it in places },
            )
        }

    /** W9: [use] undone (« Annuler »): the pieces of [used] no longer say it. */
    fun unused(setId: String, stem: Int, start: Long, end: Long, use: PieceUse): CutShelf =
        serving(setId, stem, start, end) {
            if (use.kind == PieceUse.PAD) it.copy(uses = it.uses - use, padFiles = it.padFiles - use.pad, padCuts = it.padCuts - use.pad, useSongs = it.useSongs - use.place)
            else it.copy(uses = it.uses - use, useSongs = it.useSongs - use.place)
        }

    /** The pieces of song [setId] at [stem] from [start] to [end], each [change]d; this shelf when none moves. */
    private fun serving(setId: String, stem: Int, start: Long, end: Long, change: (ShelfPiece) -> ShelfPiece): CutShelf {
        val song = song(setId) ?: return this
        var moved = false
        val pieces = song.pieces.map { piece ->
            if (piece.stem != stem || piece.start != start || piece.end != end) return@map piece
            change(piece).also { if (it != piece) moved = true }
        }
        return if (moved) withSong(song.copy(pieces = pieces)) else this
    }

    /** A copy of the piece, free (nothing in the cut screen moves it), with a name of its own, serving nowhere yet. */
    fun duplicate(setId: String, id: String, now: Long, ids: () -> String = ::freshId): CutShelf {
        val song = song(setId) ?: return this
        val piece = song.pieces.firstOrNull { it.id == id } ?: return this
        if (song.pieces.size >= MAX_SONG_PIECES) return this
        val copy = piece.copy(
            id = uniqueId(ids, HashSet(song.pieces.map { it.id })),
            name = MySounds.freeName(piece.name, song.pieces.map { it.name }),
            createdAt = now, free = true, uses = emptyList(), padFiles = emptyMap(), padCuts = emptyMap(), useSongs = emptyMap(),
        )
        return withSong(song.copy(pieces = song.pieces + copy))
    }

    /**
     * The piece set free (it was sent to a pad or to the song): what the cut screen does next no longer moves or
     * removes it. Its place on the board forgets it, so that the next piece cut there is another one.
     */
    fun free(setId: String, id: String): CutShelf {
        val song = song(setId) ?: return this
        val piece = song.pieces.firstOrNull { it.id == id } ?: return this
        if (piece.free) return this
        val board = song.board.map { s ->
            if (s.stem != piece.stem) s else s.copy(
                pieces = s.pieces.map { if (it.id == id) it.unknown() else it },
                span = s.span?.let { if (it.id == id) it.unknown() else it },
            )
        }
        return withSong(song.copy(pieces = song.pieces.map { if (it.id == id) it.copy(free = true) else it }, board = board))
    }

    /**
     * Remix audit 1215, X5: piece [id] back in its song's cut, as « Un bout » of its stem, to move its bounds: the
     * same piece (identity, name, colour, uses) follows the bars again. A piece « Un bout » held before is set free
     * (kept as it is); a piece of the stem's list leaves the list (a hole, the others where they were).
     */
    fun retouch(setId: String, id: String): CutShelf {
        val song = song(setId) ?: return this
        val piece = song.pieces.firstOrNull { it.id == id } ?: return this
        val span = CutPiece(piece.start, piece.end, piece.loop).stamped(piece)
        val held = song.board.firstOrNull { it.stem == piece.stem }?.span?.id?.takeIf { it.isNotEmpty() && it != id }
        val freed = held?.let { free(setId, it) } ?: this
        val before = freed.song(setId) ?: return this
        val stem = before.board.firstOrNull { it.stem == piece.stem }
        val placed = if (stem == null) StemCuts(piece.stem, emptyList(), span = span) else {
            val at = stem.pieces.indexOfFirst { it.id == id }
            if (at < 0) stem.copy(span = span) else stem.copy(
                pieces = stem.pieces.filterIndexed { i, _ -> i != at },
                chosen = stem.chosen.filter { it != at }.map { if (it > at) it - 1 else it },
                span = span,
            )
        }
        val board = if (stem == null) (before.board + placed).sortedBy { it.stem } else before.board.map { if (it.stem == placed.stem) placed else it }
        val pieces = before.pieces.map { if (it.id == id) it.copy(free = false, span = true) else it }
        val next = before.copy(pieces = pieces, board = board)
        return if (next == song) this else freed.withSong(next)
    }

    /** As read from a file: without what cannot be a piece (no identity, twice the same, outside the stems). */
    fun sanitized(): CutShelf {
        val clean = songs.filter { it.setId.isNotBlank() }.distinctBy { it.setId }.map { s ->
            val pieces = s.pieces.filter { it.id.isNotEmpty() && it.stem in 0 until SongCuts.STEMS && it.start >= 0 && it.end > it.start }.distinctBy { it.id }
            if (pieces.size == s.pieces.size) s else s.copy(pieces = pieces)
        }
        return if (clean == songs) this else copy(songs = clean)
    }

    private fun withSong(song: ShelfSong): CutShelf =
        copy(songs = if (songs.any { it.setId == song.setId }) songs.map { if (it.setId == song.setId) song else it } else songs + song)

    private fun marked(key: String): CutShelf = if (key in migrated) this else copy(migrated = (migrated + key).takeLast(MAX_MIGRATED))

    /** A place of the board that is a piece of the shelf: [index] in the stem's pieces, [SPAN] for « Un bout ». */
    private class Slot(val stem: Int, val kind: String, val piece: CutPiece, val index: Int) {
        val span: Boolean get() = index == SPAN
    }

    private fun slots(stems: List<StemCuts>, frames: Long): List<Slot> = stems.flatMap { s ->
        val kind = s.auto.take(MAX_KIND)
        // The whole stem, never cut, is no piece.
        s.pieces.mapIndexedNotNull { i, p -> if (p.start <= 0L && p.end >= frames) null else Slot(s.stem, kind, p, i) } +
            listOfNotNull(s.span?.let { Slot(s.stem, AutoCut.Selection.name, it, SPAN) })
    }

    private fun ShelfPiece.at(slot: Slot): ShelfPiece =
        copy(stem = slot.stem, start = slot.piece.start, end = slot.piece.end, loop = slot.piece.loop, span = slot.span)

    private fun ShelfPiece.sits(stem: Int, piece: CutPiece): Boolean = this.stem == stem && start == piece.start && end == piece.end

    /** « Voix · Phrase 3 »: the first number from [from] whose name no piece of the song has. */
    private fun autoName(stem: Int, kind: String, taken: Collection<String>, words: ShelfWords, from: Int): String {
        val first = from.coerceAtLeast(1)
        for (n in first..first + taken.size) {
            val name = "${words.stem(stem)} · ${words.kind(kind, n)}".take(MAX_NAME).trimEnd()
            if (name.isNotEmpty() && name !in taken) return name
        }
        return MySounds.freeName("${words.stem(stem)} · ${words.kind(kind, first)}", taken)
    }

    private fun uniqueId(ids: () -> String, used: MutableSet<String>): String {
        repeat(8) { ids().take(MAX_ID).let { if (it.isNotEmpty() && used.add(it)) return it } }
        var n = used.size
        while (!used.add("p$n")) n++
        return "p$n"
    }

    /** A stable mark of a set of cuts (FNV-1a over stems and bounds): the same old project, the same mark. */
    private fun fingerprint(slots: List<Slot>): Long {
        var h = -0x340d631b7bdddcdbL
        fun mix(v: Long) {
            for (shift in 0 until Long.SIZE_BITS step 8) h = (h xor ((v ushr shift) and 0xff)) * 0x100000001b3L
        }
        slots.forEach { mix(it.stem.toLong()); mix(it.index.toLong()); mix(it.piece.start); mix(it.piece.end) }
        return h
    }

    companion object {
        const val VERSION = 1

        /** The colours of the palette: a piece's colour is 1..[COLORS], its stem's at first (stem + 1). */
        const val COLORS = 8
        const val MAX_NAME = MySounds.MAX_NAME

        /** Copies and pieces of other projects included: beyond it nothing more is copied or brought in. */
        const val MAX_SONG_PIECES = 600
        /** W9: what a piece says it serves, the last ones first: beyond it the oldest is forgotten. */
        const val USES = 3
        private const val MAX_TITLE = 80
        private const val MAX_ID = 64
        private const val MAX_KIND = 16
        private const val MAX_MIGRATED = 200
        private const val SPAN = -1

        private val SHOWN = compareByDescending<ShelfPiece> { it.createdAt }.thenBy { it.stem }.thenBy { it.start }.thenBy { it.id }
        private val SPACES = Regex("\\s+")

        fun freshId(): String = UUID.randomUUID().toString().replace("-", "").take(12)

        private fun clean(text: String, max: Int = MAX_NAME): String = text.trim().replace(SPACES, " ").take(max).trimEnd()

        private fun CutPiece.stamped(piece: ShelfPiece): CutPiece = copy(name = piece.name, color = piece.color, id = piece.id)
    }
}

/**
 * One act of the workshop on a piece of song [setId]: [before] null for a copy made, [after] null for a piece removed.
 * Red of packet 24 (oneUndoPath): the workshop's own history (ShelfHistory) is gone, the project's undo is the only
 * one; the app keeps just the piece removed last, put back with [CutShelf.restore].
 */
data class ShelfEdit(val setId: String, val before: ShelfPiece?, val after: ShelfPiece?)

/** How the shelf came back from the phone: [Sound], [FromBackup] (the last file was broken) or [Lost] (both were). */
enum class ShelfHealth { Sound, FromBackup, Lost }

object CutShelfJson {
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    fun encode(shelf: CutShelf): String = json.encodeToString(CutShelf.serializer(), shelf)

    fun decode(text: String): CutShelf = json.decodeFromString(CutShelf.serializer(), text).sanitized()
}

/** Why the shelf could not be written: no room left on the phone, or the storage refused. */
enum class SaveRefusal { Full, Refused }

/**
 * The shelf on disk, in [dir]: `index.json`, and `index.bak`, the copy of before the last save. A save writes a
 * temporary file first and swaps it in whole, so a phone that dies in the middle never leaves half a shelf. A
 * broken index is set aside (`index-illisible-<time>.json`, never written over) and the backup comes back by itself.
 * With no backup the shelf is [ShelfHealth.Lost], and stays so at every start until a sound one is saved again.
 */
class CutShelfFile(private val dir: File) {
    var health: ShelfHealth = ShelfHealth.Sound
        private set

    /** C18-remix-25: why the last [save] wrote nothing, null when it wrote. Never part of [health]: what is on disk is sound. */
    var refusal: SaveRefusal? = null
        private set

    /** False when a broken index could not be set aside: nothing is written over it. */
    private var writable = true

    /** Whether `index.json` is known to be readable: only then is it worth keeping as the backup. */
    private var soundIndex = false

    private val index get() = File(dir, INDEX)
    private val backup get() = File(dir, BACKUP)

    @Synchronized
    fun load(): CutShelf {
        health = ShelfHealth.Sound
        writable = true
        soundIndex = false
        if (index.isFile) {
            read(index)?.let { soundIndex = true; return it }
            writable = setAside()
        } else if (!backup.isFile) {
            // A broken index set aside at an earlier start, and nothing sound written since: still lost.
            if (asides().isNotEmpty()) health = ShelfHealth.Lost
            return CutShelf()
        }
        val saved = if (backup.isFile) read(backup) else null
        health = if (saved != null) ShelfHealth.FromBackup else ShelfHealth.Lost
        return saved ?: CutShelf()
    }

    @Synchronized
    fun save(shelf: CutShelf): Boolean {
        if (!writable) {
            // The broken index may move now (« Réessayer »): what it holds is still never written over.
            if (index.isFile && !setAside()) {
                refusal = SaveRefusal.Refused
                return false
            }
            writable = true
        }
        val tmp = File(dir, "$INDEX.tmp")
        val bakTmp = File(dir, "$BACKUP.tmp")
        return try {
            dir.mkdirs()
            FileOutputStream(tmp).use { out ->
                out.write(CutShelfJson.encode(shelf).toByteArray(Charsets.UTF_8))
                out.fd.sync()
            }
            if (soundIndex && index.isFile) {
                index.copyTo(bakTmp, overwrite = true)
                swap(bakTmp, backup)
            }
            swap(tmp, index)
            soundIndex = true
            refusal = null
            true
        } catch (e: Exception) {
            tmp.delete()
            bakTmp.delete()
            refusal = if (full(e)) SaveRefusal.Full else SaveRefusal.Refused
            false
        }
    }

    /** Whether the phone had no room left: the system says so, or there is next to nothing free where the shelf goes. */
    private fun full(e: Exception): Boolean =
        generateSequence<Throwable>(e) { it.cause }.take(5).any { t -> t.message.orEmpty().let { "ENOSPC" in it || "No space left" in it } } ||
            (dir.isDirectory && dir.usableSpace in 1 until FULL_UNDER)

    private fun read(file: File): CutShelf? = runCatching { CutShelfJson.decode(file.readText(Charsets.UTF_8)) }.getOrNull()

    private fun swap(from: File, to: File) {
        Files.move(from.toPath(), to.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
    }

    /** The broken index renamed, the oldest ones of before dropped; false when it would not move. */
    private fun setAside(): Boolean {
        var time = System.currentTimeMillis()
        while (File(dir, "$ASIDE$time.json").exists()) time++
        if (!index.renameTo(File(dir, "$ASIDE$time.json"))) return false
        asides().sortedByDescending { it.name }.drop(KEEP_ASIDE).forEach { it.delete() }
        return true
    }

    private fun asides(): List<File> = dir.listFiles().orEmpty().filter { it.name.startsWith(ASIDE) }

    private companion object {
        const val INDEX = "index.json"
        const val BACKUP = "index.bak"
        const val ASIDE = "index-illisible-"
        const val KEEP_ASIDE = 3
        const val FULL_UNDER = 256L * 1024
    }
}
