package com.pocketstudio.app.remix

import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.SongCuts
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/*
 * « Tableau des pistes » (owner, 2026-10-28): each stem's sound drawn as a curve, a stretch chosen
 * by sliding a finger from left to right (two handles to adjust it), trimmed with short fades and
 * sent wherever the user wants: a pad, an instrument played on the keyboard, a new track of the
 * song, a live pad; the voice cut into its phrases in one touch. The shared contract of the three
 * teams building it: the board on screen (B1), the edits (B2), where a stretch goes (B3).
 */

/** A stretch of stem [stem] of song [setId], in frames of the stem, with its fades. */
data class StemSelection(
    val setId: String,
    val stem: Int,
    val startFrame: Long,
    val endFrame: Long,
    val fadeInMs: Int = DEFAULT_FADE_IN_MS,
    val fadeOutMs: Int = DEFAULT_FADE_OUT_MS,
    /** C18-remix-35: the workshop piece meant (its id), "" when none is: a duplicated piece has the bounds of the first. */
    val piece: String = "",
) {
    val frames: Long get() = (endFrame - startFrame).coerceAtLeast(0)

    /** The same stretch sounds the same whichever piece it was taken from: [piece] only tells twins apart. */
    override fun equals(other: Any?): Boolean = other is StemSelection && setId == other.setId && stem == other.stem &&
        startFrame == other.startFrame && endFrame == other.endFrame && fadeInMs == other.fadeInMs && fadeOutMs == other.fadeOutMs

    override fun hashCode(): Int = listOf(setId, stem, startFrame, endFrame, fadeInMs, fadeOutMs).hashCode()

    companion object {
        /** Short enough not to soften an attack, long enough not to click. */
        const val DEFAULT_FADE_IN_MS = 4
        const val DEFAULT_FADE_OUT_MS = 12

        /** The rate of the frames (B3): the stems as the engine plays them ([com.pocketstudio.engine.NativeStems], 48 kHz). */
        const val SAMPLE_RATE = 48_000
    }
}

/** Where a stretch goes. */
sealed interface StemDestination {
    /**
     * A drum pad: [pad], or the first free one when null (never one that has a sound of its own without asking).
     * [ask] (REV-196, L23): the user picks the pad in the list of the 16 pads, even with some free.
     */
    data class Pad(val pad: Int? = null, val ask: Boolean = false) : StemDestination

    /** A new instrument track that plays the stretch on the keyboard (its pitch follows the keys). */
    data object Instrument : StemDestination

    /** A new audio track of the song, the stretch starting at song step [atStep] (null: where the play head is). */
    data class Track(val atStep: Int? = null) : StemDestination

    /** A free live pad (Live › Pads). */
    data object Live : StemDestination

    /**
     * Remix audit 1215, W6: live pad [pad] itself, the one the user touched in the workshop (what it held, the user
     * chose to replace it: one undo step gives it back).
     */
    data class LivePad(val pad: Int) : StemDestination

    /**
     * Remix audit 1215, X6: the live [pads] a retouched piece already sat on, each given the new bounds in place
     * (« Mettre à jour aussi »): one cut, one work, the piece's places kept.
     */
    data class LivePads(val pads: List<Int>) : StemDestination

    /** « Ma bibliothèque »: kept for every project, at the song's own tempo, with its key. */
    data object Mine : StemDestination
}

/** The edits (B2): pure work on samples, off the main thread, never on the audio thread. */
interface StemEdits {
    /** [sel] cut out of [stem] with its fades (the same channels and rate). */
    fun cut(stem: Pcm, sel: StemSelection): Pcm

    /**
     * The phrases of [stem] (a voice): the stretches between its silences, in frames, at most
     * [max], each snapped to the nearest beat when [beatFrames] is given. Each range is
     * `start until end` (so a selection's `endFrame` is `range.last + 1`), in time order.
     */
    fun phrases(stem: Pcm, beatFrames: Long? = null, max: Int = 8): List<LongRange>

    /**
     * As [phrases], the beat grid starting at frame [firstBeatFrame] of the stem (the song's first
     * beat, `Remix.firstBeat` × rate) instead of frame 0. Added by B2: a song rarely starts on a
     * beat. The default ignores the offset, so simple fakes need not implement it.
     */
    fun phrases(stem: Pcm, beatFrames: Long?, max: Int, firstBeatFrame: Long): List<LongRange> =
        phrases(stem, beatFrames, max)
}

/** What the board asks of the app (B3). */
interface StemBoardActions {
    /** Plays [sel] alone (again: it stops). */
    fun play(sel: StemSelection)

    fun stop()

    /** Sends [sel] to [dest], one undo step; says what it did (« Voix → pad Zap ») or why not. */
    fun send(sel: StemSelection, dest: StemDestination)

    /** Cuts stem [stem] of [setId] into its phrases, one a pad (free pads only), at most [max]. */
    fun chop(setId: String, stem: Int, max: Int = 8)

    /** What the actions are doing and what they said (B3); a fake may leave it idle. */
    val state: StateFlow<StemBoardState> get() = StemBoardState.IDLE

    /** The board showed [StemBoardState.message]: it goes. */
    fun dismissMessage() {}

    /** The question of [StemBoardState.pick]: its pieces go on pad [lane] (and the next ones), covering their sounds. */
    fun pickPad(lane: Int) {}

    /** The question of [StemBoardState.pick] answered « Annuler »: nothing is sent. */
    fun dismissPick() {}

    // --- Lot C (n° 24): « Découper la chanson » (CutScreen.kt) ---------------------------------

    /** [play], round and round until [stop] when [loop] (« Boucle »). */
    fun play(sel: StemSelection, loop: Boolean) = play(sel)

    /** The pieces kept for song [setId] ([frames] long): empty when none, or when they were another song's. */
    fun savedCuts(setId: String, frames: Long): SongCuts = SongCuts(setId)

    /** The cut screen's pieces, kept in the project as they change (no undo step: the screen has its own « Annuler »). */
    fun saveCuts(cuts: SongCuts) {}

    /** The workshop's shelf the cut screen keeps its pieces in, song by song (null: none, a stand-in). */
    fun cutShelf(): CutShelfStore? = null

    /**
     * The auto cuts [mode] of stem [stem] between frames [from] and [to] of song [setId], each
     * `start until end`; worked off the main thread. Null when the song cannot be read.
     */
    suspend fun autoCuts(setId: String, stem: Int, mode: AutoCut, from: Long, to: Long): List<LongRange>? = null

    /** Several pieces sent together: one undo step on the pads and on a track; said once. */
    fun sendPieces(sels: List<StemSelection>, dest: StemDestination) {
        sels.forEach { send(it, dest) }
    }

    // --- Remix audit 1215, lot 4 (W6-W8): the workshop's dock ---------------------------------------

    /** W6: the 16 live pads, each the name of the sound it holds as shown, null when empty (empty list: none known). */
    fun livePads(): List<String?> = emptyList()

    /** W7: the song's parts in order, each its name (« Intro », « Refrain ») and the song step it starts at. */
    fun songParts(): List<Pair<String, Int>> = emptyList()

    /** W8: the banner's « Annuler »: the last piece put ([StemBoardState.landed]) leaves where it went. */
    fun undoLast() {}
}

/**
 * Remix audit 1215, W8: where the last piece went ([sel]), for the banner's « Annuler » and « Aller aux pads » (or
 * « Aller au morceau », « Aller au Live »): live pad [pad] ([Kind.PAD]), the song's part [part] ([Kind.TRACK]), the
 * Live ([Kind.LIVE]).
 */
data class Landing(val sel: StemSelection, val kind: Kind, val pad: Int = -1, val part: String = "") {
    enum class Kind { PAD, TRACK, LIVE }
}

/**
 * Remix code 1215, R1: [sel] arrived where it was sent. Not a data class: two arrivals of the same piece are two
 * events, so the screen hears each one.
 */
class Arrival(val sel: StemSelection)

/** What the board shows of its actions' work (B3). */
/**
 * Audit ultra round 1, n° 2: no pad is free for [sels] (the kit's first eight are never taken
 * unasked): the user picks one; [names] are the 16 pads' names as the drums show them.
 */
data class PadPick(val sels: List<StemSelection>, val names: List<String>)

data class StemBoardState(
    /** The stretch heard alone ([StemBoardActions.play]), null when nothing plays. */
    val playing: StemSelection? = null,
    /** Where the listening is, in frames of the stem (the play head), -1 when nothing plays. */
    val playFrame: Long = -1,
    /** What is being prepared (« Voix vers le pad… »), null when nothing is. */
    val busy: String? = null,
    /** What the last send or chop did (« 6 phrases sur les pads 9 à 14. ») or why not, until read. */
    val message: String? = null,
    /** No pad free for [PadPick.sels]: the user picks the pad they go on ([StemBoardActions.pickPad]). */
    val pick: PadPick? = null,
    /**
     * Remix audit 1215, P8: the audio track the last « Sur une piste » made (its id), while [message] says where it
     * is; « Voir » then takes the user to the song. Null: nothing placed to see.
     */
    val placed: Int? = null,
    /** Remix audit 1215, W8: where the last piece went, while [message] says it; null: nothing to undo nor to go to. */
    val landed: Landing? = null,
    /**
     * Remix code 1215, R1: the last piece that really arrived somewhere (a pad, a track, an instrument, the library),
     * a new [Arrival] each time; the cut screen lets « Un bout » go only then, never on a refused send.
     */
    val arrived: Arrival? = null,
) {
    companion object {
        /** Nothing playing, nothing said. */
        val IDLE: StateFlow<StemBoardState> = MutableStateFlow(StemBoardState())

        /** No song position known (a board shown without the project's transport). */
        val NO_SONG: StateFlow<Long> = MutableStateFlow(-1L)
    }
}
