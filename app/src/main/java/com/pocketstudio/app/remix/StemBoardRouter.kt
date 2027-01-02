package com.pocketstudio.app.remix

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.model.addAudioTrack
import com.pocketstudio.model.addTrack
import com.pocketstudio.model.firstTrackDeleted
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.Project
import com.pocketstudio.model.firstFreeRemixCell
import com.pocketstudio.model.songStepOf
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.i18n.trCount
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * A separated song as the board's actions read it (a worker thread, inside [StemBoardHost.withSong]):
 * frames at [StemSelection.SAMPLE_RATE], stereo.
 */
interface StemSource {
    /** The song's length in frames. */
    val frames: Long

    /** The song's tempo (0: unknown) and the frame of its first beat: the beat grid of the phrases. */
    val songBpm: Double
    val firstBeatFrame: Long

    /** The tempo of what [read] gives when fitted: the project's while the song follows it, else the song's. */
    val fittedBpm: Double

    /**
     * Stereo of stem [stem], [count] frames of the song from [start] (fewer past its end).
     * [fitted]: as the project plays the song (stretched to its tempo when it follows it, pitch kept).
     */
    fun read(stem: Int, start: Long, count: Long, fitted: Boolean): FloatArray
}

/** One cut for a drum pad: [pcm] onto pad [lane] (0..15), named [name] (French, shown translated). */
class PadCut(val lane: Int, val pcm: Pcm, val name: String)

/**
 * What [StemBoardRouter] needs of the app (the drum machine's ViewModel in the app, a stand-in in
 * the tests). Every « put » is one undo step and never changes the project's tempo nor its key.
 */
interface StemBoardHost {
    /** The open project, as it is now. */
    fun project(): Project

    /** Runs [block] on a worker with song [setId]; null when its stems are gone from the phone. */
    suspend fun <T> withSong(setId: String, block: (StemSource) -> T): T?

    /** A pad's sound is being prepared or recorded elsewhere (another one would race it). */
    fun busy(): Boolean

    /**
     * S-28b-2: song [setId] is being fitted to the project's tempo: a piece of it cut at that tempo waits for the copy.
     * Everything else of the board serves meanwhile.
     */
    fun copyToCome(setId: String): Boolean = false

    /** Each cut onto its pad, in one undo step. */
    suspend fun putOnPads(cuts: List<PadCut>)

    /** [pcm] played across the keys of a new instrument track named [name]; its id, null when there are eight. */
    suspend fun putOnNewInstrument(pcm: Pcm, name: String): Int?

    /** [pcm] on a new audio track named [name], from song step [atStep] ([bpm]: its tempo); its id, null when there are eight. */
    suspend fun putOnNewAudioTrack(pcm: Pcm, name: String, atStep: Int, bpm: Double): Int?

    /** [pcm] on live pad [pad], named [name]; [bpm]: its tempo (a loop then follows the project's, 0: unknown). */
    suspend fun putOnLivePad(pcm: Pcm, name: String, pad: Int, bpm: Double = 0.0)

    /** Remix audit 1215, X7: [putOnNewAudioTrack] whose clip keeps the workshop piece's [color] (0: none). */
    suspend fun putOnNewAudioTrack(pcm: Pcm, name: String, atStep: Int, bpm: Double, color: Int): Int? =
        putOnNewAudioTrack(pcm, name, atStep, bpm)

    /** Remix audit 1215, X7: [putOnLivePad] whose pad keeps the workshop piece's [color] (0: none). */
    suspend fun putOnLivePad(pcm: Pcm, name: String, pad: Int, bpm: Double, color: Int) = putOnLivePad(pcm, name, pad, bpm)

    /** C18-remix-61: [putOnLivePad] over the sound of a pad brought up to date: the pad keeps « une fois » or « en boucle » too. */
    suspend fun updateLivePad(pcm: Pcm, name: String, pad: Int, bpm: Double, color: Int) = putOnLivePad(pcm, name, pad, bpm, color)

    /**
     * [pcm] kept in « Ma bibliothèque » named [name], filed under [kind], at [bpm] with song
     * [setId]'s key; A9 (audit remix 1215): cut from frames [start] to [end] of that song, which the
     * sound remembers. The sound as kept (null: the library is not available here).
     */
    suspend fun keepInLibrary(
        pcm: Pcm, name: String, kind: String, bpm: Double, setId: String, start: Long = -1L, end: Long = -1L,
    ): com.pocketstudio.model.MySound? = null

    /** A9 (audit remix 1215): the name of song [setId] (the project's or one cut apart from the library), empty when unknown. */
    fun songName(setId: String): String = project().remix.takeIf { it.setId == setId }?.name.orEmpty()

    /** The song step the transport plays now, -1 when it is stopped. */
    fun songStepNow(): Int

    /** The project stops playing (listening to a stretch alone: never two sounds at once). */
    fun pauseMusic()

    /** Lot C: the cut screen's pieces kept in the project ([Project.songCuts]), no undo step; a stand-in may ignore them. */
    fun saveCuts(cuts: com.pocketstudio.model.SongCuts) {}

    /** The workshop's shelf (A2): the cut screen keeps every song's pieces there; a stand-in has none. */
    fun cutShelf(): CutShelfStore? = null

    /**
     * Lot D2: [pcm] (cut at [bpm], the song's tempo) in brick [scene]'s cell of the Live grid's remix
     * column, named [name], taken from stem [stem] at [fromSeconds] into the song; one undo step.
     */
    suspend fun putInRemixCell(pcm: Pcm, name: String, scene: Int, bpm: Double, stem: Int, fromSeconds: Double) {}

    /** Remix audit 1215, X7: [putInRemixCell] whose cell keeps the workshop piece's [color] (0: none). */
    suspend fun putInRemixCell(pcm: Pcm, name: String, scene: Int, bpm: Double, stem: Int, fromSeconds: Double, color: Int) =
        putInRemixCell(pcm, name, scene, bpm, stem, fromSeconds)

    /**
     * Remix audit 1215, W8: the project's last step taken back (the piece just put), through the project's one undo,
     * and only while [step] is still that last step. False: refused (a recording going on, another step came since,
     * or no step of the put's own: null), nothing undone. A stand-in that keeps no steps says true.
     */
    fun takeBack(step: Any?): Boolean = true

    /**
     * Remix code 1215, R2: the step [takeBack] would take back, as an identity, compared by reference (null: this host
     * keeps no steps, a stand-in, and [takeBack] is trusted as it is; the project's host always has one after a put).
     */
    fun lastStep(): Any? = null
}

/** The pads a cut can play on, in the router's book of them: the live grid's and the drums'. */
private const val LIVE = "L"
private const val DRUM = "D"

/** The sounds the router's book keeps the cut of: well over both boards, several songs in a row. */
private const val MAX_CUT_FROM = 500

/**
 * Where a stretch of a stem goes (B3), behind [StemBoardActions]: a free pad (never one with a
 * sound of its own unless the user named it), a new instrument track, a new audio track at its
 * place, a free live pad; a voice cut into its phrases, one a free pad. Each in one undo step,
 * said in one short sentence ([state]). The work (reading the song, cutting, writing the sounds)
 * runs off the main thread; calls come from the main thread.
 */
class StemBoardRouter(
    private val scope: CoroutineScope,
    private val host: StemBoardHost,
    private val edits: StemEdits,
    private val player: GuideListenPlayer,
) : StemBoardActions {
    /** The open project's identity ("" when nothing gives it, as in the tests). */
    internal var songId: String = ""

    /** The open song, as a piece put in it keeps it (V2-124). */
    fun openSong() = com.pocketstudio.model.PieceSong(songId, host.project().name)

    /** V2-058: the drum pads the open song's beat plays, in any of its parts. */
    internal fun playedPads(): Set<Int> = host.project().let { p ->
        val beats = p.scenes.filterIndexed { i, _ -> i != p.scene }.map { it.drums } + p.drums
        beats.flatMapTo(HashSet()) { d -> d.lanes.indices.filter { d.lanes[it].hits.isNotEmpty() } }
    }

    private val _state = MutableStateFlow(StemBoardState())
    override val state: StateFlow<StemBoardState> = _state.asStateFlow()

    private var work: Job? = null
    /** Lot C: several pieces sent one after the other (live pads, instruments). */
    private var batch: Job? = null
    private var listening: Job? = null

    override fun dismissMessage() = _state.update { it.copy(message = null, placed = null, landed = null) }

    // --- Listening -------------------------------------------------------------------------------

    override fun play(sel: StemSelection) = play(sel, loop = false)

    override fun play(sel: StemSelection, loop: Boolean) {
        if (_state.value.playing == sel) {
            stop()
            return
        }
        stop()
        listen(sel, loop)
    }

    private fun listen(sel: StemSelection, loop: Boolean) {
        if (sel.frames <= 0) return
        val music = host.songStepNow() >= 0
        host.pauseMusic()
        round = if (loop) sel else null
        val long = sel.frames > PLAY_MAX_SECONDS * StemSelection.SAMPLE_RATE.toLong()
        _state.update { it.copy(playing = sel, playFrame = sel.startFrame, message = listening(it, music, long)) }
        val job = scope.launch(start = kotlinx.coroutines.CoroutineStart.LAZY) {
            // A long stretch is heard from its start, the first minute only (memory).
            val heard = sel.copy(endFrame = minOf(sel.endFrame, sel.startFrame + PLAY_MAX_SECONDS * StemSelection.SAMPLE_RATE.toLong()))
            val pcm = try {
                host.withSong(sel.setId) { cutOf(it, heard, fitted = false) }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Throwable) {
                null
            }
            if (pcm == null || pcm.frames == 0) {
                _state.update { it.copy(playing = null, playFrame = -1, message = tr("Ce passage n'a pas pu être lu."), placed = null, landed = null) }
                return@launch
            }
            val me = coroutineContext[Job]
            // « Boucle »: once it has played to its end, it starts again (off the player's callback).
            lateinit var again: () -> Unit
            again = {
                if (listening === me) {
                    when (round) {
                        null -> ended()
                        sel -> scope.launch { if (listening === me && !sound(pcm, again)) ended() }
                        // The loop has other ends than the piece heard until now.
                        else -> scope.launch { if (listening === me) round?.let { stop(); listen(it, loop = true) } }
                    }
                }
            }
            val started = sound(pcm, again)
            if (!started) {
                ended()
                return@launch
            }
            // The play head follows what really went out, about 30 times a second.
            while (true) {
                val h = player.heard()
                if (h >= 0) _state.update { if (it.playing == sel || it.playing == round) it.copy(playFrame = sel.startFrame + h) else it }
                delay(33)
            }
        }
        listening = job
        PreviewSlot.piece = quiet
        job.start()
    }

    /** « Boucle »: what goes round once what is heard has come to its end, null when it only stops. */
    @Volatile private var round: StemSelection? = null

    /** C18-remix-131: [heard] is what is heard now: it goes on, then [loop] goes round. False when it is not heard. */
    internal fun loopHeard(heard: StemSelection, loop: StemSelection): Boolean {
        if (_state.value.playing != heard || loop.frames <= 0) return false
        round = loop
        // Said as the loop at once: its own button stops it.
        _state.update { it.copy(playing = loop) }
        return true
    }

    /** [pcm] on the engine's preview player, which is this board's from now on ([PreviewSlot]). */
    private fun sound(pcm: Pcm, ended: () -> Unit): Boolean = player.play(pcm, ended).also { if (it) PreviewSlot.taken++ }

    /**
     * What listening to a piece says. Lot REP-T17-REMIX, T17-100: the song that played stops for it ([music]);
     * C18-remix-23: a [long] one is heard for its first minute only. The banner of the piece just put stays, those
     * lines under it.
     */
    private fun listening(state: StemBoardState, music: Boolean, long: Boolean): String? {
        val said = listOfNotNull(
            if (music) tr("Musique en pause pour écouter ce bout : relance-la avec ▶.") else null,
            if (long) tr("L'écoute s'arrête à une minute : ce passage est plus long.") else null,
        )
        if (said.isEmpty()) return state.message
        val put = state.message?.takeIf { state.landed != null || state.placed != null }
        return (listOfNotNull(put) + said.filter { put == null || it !in put }).joinToString("\n")
    }

    /** This board's [stop], as [PreviewSlot.piece] keeps it while a piece is heard. */
    private val quiet: () -> Unit = { stop() }

    private fun notHeard() {
        listening?.cancel()
        listening = null
        if (PreviewSlot.piece === quiet) PreviewSlot.piece = null
    }

    private fun ended() {
        notHeard()
        _state.update { it.copy(playing = null, playFrame = -1) }
    }

    override fun stop() {
        notHeard()
        player.stop()
        _state.update { it.copy(playing = null, playFrame = -1) }
    }

    // --- Sending ----------------------------------------------------------------------------------

    override fun send(sel: StemSelection, dest: StemDestination) {
        if (refusedBusy()) return
        route(sel, dest)
    }

    /** [send] without the busy check (a batch of pieces sends them one after the other). */
    private fun route(sel: StemSelection, dest: StemDestination, copy: Boolean = false) {
        if (sel.frames <= 0) return say(tr("Choisis d'abord un bout de la piste : glisse le doigt sur sa courbe."))
        val p = host.project()
        val french = StemRouting.stemFrench(sel.stem)
        val label = StemRouting.stemLabel(sel.stem)
        val seconds = sel.frames / StemSelection.SAMPLE_RATE.toDouble()
        val short = dest !is StemDestination.Track
        if (short && seconds > PAD_MAX_SECONDS) return say(tooLong(dest, p, sel))
        if (!short && seconds > TRACK_MAX_SECONDS) {
            return say(tr("Trop long pour une piste : %d minutes au plus. Choisis un morceau plus court.", TRACK_MAX_SECONDS / 60))
        }
        when (dest) {
            // Audit ultra round 3, zone 1, n° 4 (seat E d, back from round 2): « Sur les pads » took Tom médium, then Tom
            // aigu, while eight live pads were empty. A drum pad always holds a kit sound: a piece goes on an EMPTY pad (a
            // live pad, Pad Live and Live › Pads play it), never over a drum sound unasked; none empty: which drum pad, asked.
            // REV-196 (L23): « → Choisir le pad »: the list of the pads, whatever is free.
            is StemDestination.Pad if dest.ask -> ask(listOf(sel))
            is StemDestination.Pad if dest.pad == null && !copy && together == null && drumTarget?.first == sel.setId -> {
                // Kept until a piece is there: a silent one, or a try that failed, does not lose the pad chosen.
                route(sel, StemDestination.Pad(pad = drumTarget?.second))
            }
            is StemDestination.Pad if dest.pad == null -> {
                if (!copy) alreadyOnLivePad(sel, p)?.let { (pad, name) ->
                    // T12-51: a second tap keeps « Voir » (and « Annuler ») of the piece the first one put there.
                    val landed = _state.value.landed?.takeIf { it.sel == sel && it.kind == Landing.Kind.PAD }
                    say(tr("« %1\$s » est déjà sur le pad %2\$s : pas de copie.", DefaultNames.shownSample(name), padSaid(pad)))
                    _state.update { it.copy(landed = landed) }
                    toSee = pad
                    return
                }
                val pad = freeLivePad(p) ?: return if (copy && alreadyOnLivePad(sel, p) != null) say(padsFull()) else ask(listOf(sel))
                toLivePad(sel, pad, p, Landing.Kind.PAD)
            }
            is StemDestination.Pad -> {
                val lane = StemRouting.padFor(p, dest.pad) ?: return ask(listOf(sel))
                val onPads = p.drums.lanes.mapNotNull { it.sample?.name }
                val name = pieceName(sel, onPads) ?: StemRouting.nextName(onPads, french)
                // Audit ultra round 2, zone 1, n° 5: the kit's own sound it replaces said too (« Tom médium »), not only a sample.
                val replaced = com.pocketstudio.app.rhythm.padName(p, lane)
                launchWork(tr("%s vers le pad…", label), fits = sel.setId, pieces = 1) {
                    val pcm = cut(sel, fitted = true) ?: return@launchWork null
                    host.putOnPads(listOf(PadCut(lane, pcm, name)))
                    putOnDrums(sel, lane)
                    if (drumTarget == sel.setId to lane) drumTarget = null
                    arrived(sel)
                    tr("« %1\$s » remplace « %2\$s » sur le pad %3\$d (la flèche retour le remet).", DefaultNames.shownSample(name), replaced, lane + 1)
                        .also { saidOfDrums = it }
                }
            }
            is StemDestination.Instrument -> {
                if (p.addTrack() == null && !p.firstTrackDeleted) {
                    return say(tr("Huit pistes d'instruments au maximum : supprime-en une pour en ajouter une autre."))
                }
                val tracks = p.instrumentTracks.map { it.name }
                val name = pieceName(sel, tracks, InstrumentTrack.MAX_NAME) ?: StemRouting.nextName(tracks, french).take(InstrumentTrack.MAX_NAME)
                launchWork(tr("%s vers une piste d'instrument…", label), fits = sel.setId, pieces = 1) {
                    val pcm = cut(sel, fitted = true) ?: return@launchWork null
                    host.putOnNewInstrument(pcm, name)
                        ?: return@launchWork tr("Huit pistes d'instruments au maximum : supprime-en une pour en ajouter une autre.")
                    arrived(sel)
                    tr("« %s » est une nouvelle piste d'instrument : joue-la au clavier.", DefaultNames.shown(name))
                }
            }
            is StemDestination.Track -> {
                if (p.addAudioTrack() == null) {
                    return say(tr("Les huit pistes audio sont prises : vide-en une ou pose le son sur un pad."))
                }
                val tracks = p.audioTracks.map { it.name }
                val name = pieceName(sel, tracks, InstrumentTrack.MAX_NAME) ?: StemRouting.nextName(tracks, french).take(InstrumentTrack.MAX_NAME)
                val step = (dest.atStep ?: host.songStepNow().takeIf { it >= 0 } ?: StemRouting.stepOf(p, sel)).coerceAtLeast(0)
                launchWork(tr("%s vers une piste audio…", label), fits = sel.setId, pieces = 1) {
                    var bpm = 0.0
                    val pcm = cut(sel, fitted = true) { bpm = it } ?: return@launchWork null
                    val track = host.putOnNewAudioTrack(pcm, name, step, bpm, colorOf(sel))
                        ?: return@launchWork tr("Les huit pistes audio sont prises : vide-en une ou pose le son sur un pad.")
                    // Remix audit 1215, P8: where it is (the song's bar and its part), and « Voir » takes the user there.
                    _state.update { it.copy(placed = track) }
                    // W7-W9: the part it starts in, for the banner and the piece's badge.
                    landed(sel, Landing(sel, Landing.Kind.TRACK, part = partAt(p, step)))
                    StemRouting.trackSaid(p, DefaultNames.shown(name), step)
                }
            }
            is StemDestination.Mine -> {
                // A9 (audit remix 1215): a song cut apart from the library (A8) names its pieces too.
                val song = host.songName(sel.setId).trim()
                val name = if (song.isEmpty()) french else "$french · $song"
                launchWork(tr("%s vers ma bibliothèque…", label)) {
                    var bpm = 0.0
                    val pcm = cut(sel, fitted = false) { bpm = it } ?: return@launchWork null
                    val kept = host.keepInLibrary(pcm, name, com.pocketstudio.model.MySounds.kindOfStem(sel.stem, pcm.seconds), bpm, sel.setId, sel.startFrame, sel.endFrame)
                        ?: return@launchWork tr("Ce son n'a pas pu être gardé (%s).", tr("bibliothèque indisponible"))
                    arrived(sel)
                    com.pocketstudio.app.library.keptNotice(kept)
                }
            }
            // Lot D2: a passage of the project's own song goes in the Live grid's remix column, the
            // first brick without a passage (a song of another set still goes on a live pad).
            // Round 3, zone 1, n° 4 (seat E d 33): the cut screen opened from the library « pour le pad live 1 »: that pad.
            is StemDestination.Live if liveTarget?.let { p.live.at(it) == null } == true -> {
                if (waitsForCopy(sel.setId)) return
                val pad = liveTarget!!
                liveTarget = null
                toLivePad(sel, pad, p, Landing.Kind.LIVE)
            }
            is StemDestination.Live if toRemixColumn(p, sel) -> {
                val scene = p.firstFreeRemixCell()
                    ?: return say(
                        if ((0 until com.pocketstudio.model.Scene.MAX).all { p.remix.cell(it) != null }) tr("Chaque brique a déjà un passage dans la colonne Remix : enlèves-en un dans Live.")
                        // C18-remix-201: the bricks left play the song in the morceau, never replaced by a passage.
                        else tr("Toutes les briques sont prises : chacune a déjà un passage, ou joue ta chanson dans le morceau."),
                    )
                val letter = com.pocketstudio.model.Scene.NAMES.getOrElse(scene) { "?" }
                launchWork(tr("%1\$s vers la case Remix de la brique %2\$s…", label, letter), pieces = 1) {
                    var bpm = 0.0
                    val pcm = cut(sel, fitted = false) { bpm = it } ?: return@launchWork null
                    val cells = host.project().remix.cells.map { it.name }
                    val name = pieceName(sel, cells) ?: StemRouting.cellName(cells, french)
                    host.putInRemixCell(pcm, name, scene, bpm, sel.stem, sel.startFrame / StemSelection.SAMPLE_RATE.toDouble(), colorOf(sel))
                    landed(sel, Landing(sel, Landing.Kind.LIVE))
                    val tempo = if (bpm > 0) bpm else p.tempoBpm
                    val seconds = pcm.frames / StemSelection.SAMPLE_RATE.toDouble()
                    tr("« %1\$s » est dans la case Remix de la brique %2\$s.", DefaultNames.shownSample(name), letter) +
                        cutAtTheBar(seconds, tempo, com.pocketstudio.model.RemixCell.barsFor(seconds, tempo, p.beatsPerBar) * p.beatsPerBar)
                }
            }
            is StemDestination.Live -> {
                val pad = freeLivePad(p) ?: return say(padsFull())
                toLivePad(sel, pad, p, Landing.Kind.LIVE)
            }
            // W6: the live pad the workshop's dock named (« Remplacer » over its sound included).
            is StemDestination.LivePad -> {
                if (dest.pad !in 0 until LivePads.MAX) return
                toLivePad(sel, dest.pad, p, Landing.Kind.PAD)
            }
            // X6: a retouched piece brought up to date on the live pads it already sat on.
            is StemDestination.LivePads -> {
                val pads = dest.pads.filter { it in 0 until LivePads.ALL }.distinct()
                if (pads.isEmpty()) return
                val names = p.live.clips.mapNotNull { it?.name }
                val piece = pieceName(sel, names)
                // C18-remix-11: a pad that holds another sound since is never covered: said, and asked where to put the piece.
                val (own, others) = pads.partition { p.live.at(it) == null || holds(sel, it, p) }
                val kept = when (others.size) {
                    0 -> null
                    1 -> {
                        val pad = others.single()
                        val holds = DefaultNames.shownSample(p.live.at(pad)?.name.orEmpty())
                        tr("Le pad %1\$s tient maintenant « %2\$s » : il n'est pas remplacé.", padSaid(pad), holds)
                    }
                    else -> tr("Les pads live %s tiennent maintenant d'autres sons : ils ne sont pas remplacés.", others.joinToString(", ", transform = ::padSaid))
                }
                if (own.isEmpty()) {
                    ask(listOf(sel))
                    return say(kept.orEmpty())
                }
                launchWork(tr("%s : mise à jour des pads…", label), fits = sel.setId, pieces = 1) {
                    var bpm = 0.0
                    val pcm = cut(sel, fitted = true) { bpm = it } ?: return@launchWork null
                    val shelved = pieceOf(sel)?.id
                    val done = ArrayList<Int>()
                    for (pad in own) {
                        // « Annuler » gives the pad this sound back: still the piece's own, it can be updated again.
                        host.project().live.at(pad)?.let { old -> if (shelved != null) replaced[old.file] = shelved }
                        val name = host.project().live.at(pad)?.name ?: piece ?: StemRouting.nextName(names, french)
                        if (!updateLivePad(pcm, name, pad, bpm, colorOf(sel))) continue
                        done += pad
                        putOn(sel, pad)
                        host.cutShelf()?.use(sel.setId, sel.stem, sel.startFrame, sel.endFrame, padUse(sel, pad))
                    }
                    val said = when {
                        done.isEmpty() -> null
                        done.size > 1 -> tr("Les pads live %s sont à jour.", done.joinToString(", ", transform = ::padSaid))
                        else -> tr("Mis à jour : pad %s.", padSaid(done.single()))
                    }
                    val old = (own - done.toSet()).takeIf { it.isNotEmpty() }
                        ?.let { tr("Ancien son gardé : pad %s.", it.joinToString(", ", transform = ::padSaid)) }
                    if (kept != null) ask(listOf(sel))
                    // C18-remix-24: the cut screen offers the update until the pads really play it.
                    // S-39-3: known by the pads themselves, whether the cut screen is there to see it or not.
                    if (old == null) Arrival(sel).let { arrival ->
                        CutVisits.arrived(this, arrival)
                        _state.update { it.copy(arrived = arrival) }
                    }
                    listOfNotNull(said?.plus(cutOnItsPad(pcm, bpm)), old, kept).joinToString("\n")
                }
            }
        }
    }

    /**
     * Round 3, zone 1, n° 4: the live pad the cut screen was opened for (« Ma bibliothèque » of live pad N › « Découper »):
     * « Dans le Live » puts the piece there (it went to the remix column's brick A, the whole song playing there).
     */
    var liveTarget: Int? = null

    /**
     * V1-052: the song and the drum pad the cut screen was opened for (« Changer le son » of a pad › « Découper »): the
     * first piece sent « Sur les pads » goes on that pad, chosen by its user; the next ones on an empty live pad again.
     */
    var drumTarget: Pair<String, Int>? = null

    /** V1-029, V1-120: the live pad of the last piece put, for « Aller aux pads » and « Voir »; it outlives the message. */
    private var toSee: Int? = null

    /** The live pad to open now, once. */
    fun padToSee(): Int? = toSee.also { toSee = null; if (it != null) padShown.value = it }

    /** The same pad, for the pads' card to bring in sight and show chosen; the card empties it (V1-029, V1-120). */
    val padShown = androidx.compose.runtime.mutableStateOf<Int?>(null)

    /** V1-120: what was said of the last piece put on a drum pad. */
    private var saidOfDrums: String? = null

    /** Whether [message] tells of a piece put on a drum pad (its « Voir » shows the pads of the kit). */
    fun tellsOfDrums(message: String?): Boolean = saidOfDrums?.let { message?.contains(it) } == true

    /**
     * Lot REMIX-3 (SONS-08): each live pad a piece was put on, with the piece and the file of the sound it was given
     * (C18-remix-172: every pad of a piece, the one before is still known when the project's undo takes the last back).
     */
    private val onLivePads = HashMap<Int, Pair<StemSelection, String>>()

    /**
     * Lot P-48 (S-42-2, S-46-2): what each sound put on a pad was cut from, fades included, by the song opened, the pad and the
     * sound's own file. A pad says what it plays by the file it holds now: another song, a pad emptied or put back, nothing lies.
     */
    private val cutFrom = LinkedHashMap<String, StemSelection>()

    private fun padKey(kind: String, pad: Int, file: String) = "$songId/$kind$pad/$file"

    private fun keepCut(kind: String, pad: Int, file: String?, sel: StemSelection) {
        if (file.isNullOrEmpty()) return
        val key = padKey(kind, pad, file)
        cutFrom.remove(key)
        cutFrom[key] = sel
        while (cutFrom.size > MAX_CUT_FROM) cutFrom.remove(cutFrom.keys.first())
        cutsKept++
        CutVisits.save(this)
    }

    /** Counts what [cutFrom] learns: the cut screen says again what its piece's pads play. */
    private var cutsKept by mutableIntStateOf(0)

    /** S-39-8: what the pads play, for [CutMemory]. */
    internal fun cutsPut(): Map<String, StemSelection> = LinkedHashMap(cutFrom)

    /** S-39-8: [cuts], known before the app was closed; what was put since wins. */
    internal fun knewCuts(cuts: Map<String, StemSelection>) {
        val since = LinkedHashMap(cutFrom)
        cutFrom.clear()
        cutFrom.putAll(cuts)
        since.forEach { (key, sel) -> cutFrom.remove(key); cutFrom[key] = sel }
        cutsKept++
    }

    /** S-39-4: what live pad [pad] plays was cut from, by the sound it holds now; null when it is not known. */
    internal fun livePadCut(pad: Int): StemSelection? {
        cutsKept
        return livePlays(host.project(), pad)
    }

    /** S-49-3: the app, or its project, was closed while [pieces] pieces were on their way: nothing else says they never landed. */
    internal fun cutShort(pieces: Int) = say(cutShortText(pieces))

    internal fun cutShortText(pieces: Int): String =
        if (pieces > 1) tr("L'envoi a été interrompu : tes bouts ne sont pas tous posés. Envoie à nouveau ceux qui manquent.")
        else tr("L'envoi a été interrompu : le son n'est pas posé. Envoie-le à nouveau.")

    /** What live pad [pad] plays was cut from, null when it is not known (or the pad is empty). */
    private fun livePlays(p: Project, pad: Int): StemSelection? = p.live.at(pad)?.let { cutFrom[padKey(LIVE, pad, it.file)] }

    private fun drumPlays(p: Project, lane: Int): StemSelection? = p.drums.lanes.getOrNull(lane)?.sample?.let { cutFrom[padKey(DRUM, lane, it.file)] }

    private fun putOnDrums(sel: StemSelection, lane: Int) = keepCut(DRUM, lane, host.project().drums.lanes.getOrNull(lane)?.sample?.file, sel)

    /** Whether a pad plays [sel]'s bounds now, whatever the fades (C18-remix-21, C18-remix-63). */
    internal fun isOnPad(sel: StemSelection): Boolean {
        val p = host.project()
        return (0 until LivePads.MAX).any { pad -> livePlays(p, pad)?.let { sameBounds(it, sel) } == true } ||
            p.drums.lanes.indices.any { lane -> drumPlays(p, lane)?.let { sameBounds(it, sel) } == true }
    }

    private fun sameBounds(a: StemSelection, b: StemSelection) =
        a.setId == b.setId && a.stem == b.stem && a.startFrame == b.startFrame && a.endFrame == b.endFrame

    /** V1-147: the step [sel] is heard at when the project plays its own song; null when it plays another one, or none. */
    internal fun placeOf(sel: StemSelection): Int? {
        val p = host.project()
        return if (p.remix.setId != sel.setId || p.tempoBpm <= 0) null else StemRouting.stepOf(p, sel)
    }

    /** V1-147: the step the song plays now, null when it does not. */
    internal fun songStep(): Int? = host.songStepNow().takeIf { it >= 0 }

    /**
     * The live pad [sel] already sits on (C18-remix-20: still holding that very sound) and its name, or null. What the
     * shelf kept of the piece's pads counts too (C18-remix-172: the app started again), but not a sound known here to
     * have been put with other fades.
     */
    private fun alreadyOnLivePad(sel: StemSelection, p: Project): Pair<Int, String>? {
        val kept = pieceOf(sel)?.padsAsCut.orEmpty()
        return (0 until LivePads.MAX).firstNotNullOfOrNull { pad ->
            p.live.at(pad)?.takeIf { clip ->
                livePlays(p, pad)?.let { it == sel } ?: (clip.file.isNotEmpty() && kept[pad] == clip.file)
            }?.let { pad to it.name }
        }
    }

    /** [sel] has just been put on live pad [pad]: any other piece known there no longer is. */
    private fun putOn(sel: StemSelection, pad: Int) {
        val file = host.project().live.at(pad)?.file.orEmpty()
        onLivePads[pad] = sel to file
        keepCut(LIVE, pad, file, sel)
    }

    /** AIL-20, S-55-3: a live pad as its own screen calls it, page A included: « A5 », « B2 ». */
    private fun padSaid(pad: Int): String = com.pocketstudio.app.padlive.padName(pad)

    /**
     * AIL-20: [pcm] over the sound of live pad [pad], of any page. False: this host has no way to a pad past page A (it
     * finds no grid that large, or leaves the pad as it was); the old sound is still there, and said so.
     */
    private suspend fun updateLivePad(pcm: Pcm, name: String, pad: Int, bpm: Double, color: Int): Boolean {
        if (pad < LivePads.MAX) {
            host.updateLivePad(pcm, name, pad, bpm, color)
            return true
        }
        val before = host.project().live.at(pad)
        try {
            host.updateLivePad(pcm, name, pad, bpm, color)
        } catch (_: NoSuchElementException) {
            return false
        }
        return host.project().live.at(pad) !== before
    }

    /** The sounds an update took off the live pads, with the piece they were made of. */
    private val replaced = HashMap<String, String>()

    /** The file live pad [pad] plays, "" for none. */
    internal fun livePadFile(pad: Int): String = host.project().live.at(pad)?.file.orEmpty()

    /** Every workshop piece with the bounds of [sel]: a duplicated one has a twin. */
    private fun twinsOf(sel: StemSelection): List<com.pocketstudio.model.ShelfPiece> =
        host.cutShelf()?.pieces(sel.setId, sel.stem)?.filter { it.start == sel.startFrame && it.end == sel.endFrame }.orEmpty()

    /** The workshop piece [sel] is: the very one it was taken from (C18-remix-35), else the first with its bounds. */
    private fun pieceOf(sel: StemSelection) = twinsOf(sel).let { twins -> twins.firstOrNull { it.id == sel.piece } ?: twins.firstOrNull() }

    /** What the shelf keeps of a piece just put on live pad [pad], the sound it holds with it. */
    private fun padUse(sel: StemSelection, pad: Int) =
        com.pocketstudio.model.PieceUse(com.pocketstudio.model.PieceUse.PAD, pad = pad).of(host.project().live.at(pad)?.file.orEmpty(), listOf(sel.startFrame, sel.endFrame)).inSong(openSong())

    /**
     * C18-remix-11: live pad [pad] of [p] still holds [sel]'s own sound: the very file it was given or, for a piece put
     * there before that was kept, a sound of its name (« Voix 2 » for a piece with none).
     */
    private fun holds(sel: StemSelection, pad: Int, p: Project): Boolean {
        val clip = p.live.at(pad) ?: return false
        val piece = pieceOf(sel)
        if (piece != null && replaced[clip.file] == piece.id) return true
        val file = piece?.padFiles?.get(pad) ?: p.live.at(pad)?.file?.takeIf { livePlays(p, pad) == sel }
        if (!file.isNullOrEmpty()) return clip.file == file
        val name = piece?.name?.takeIf { it.isNotBlank() } ?: StemRouting.stemFrench(sel.stem)
        return clip.name == name || Regex("^${Regex.escape(name)} \\d{1,4}$").matches(clip.name)
    }

    /**
     * Remix audit 1215, X7: the colour of the workshop piece [sel] is (one of [CutShelf.COLORS]), so
     * the pad, the cell or the clip it lands on wears it; 0 when it is no piece of the shelf.
     */
    private fun colorOf(sel: StemSelection): Int =
        pieceOf(sel)
            ?.color?.takeIf { it in 1..com.pocketstudio.model.CutShelf.COLORS }
            // A passage that followed from another track is a piece there once landed: the colour it will have.
            ?: if (host.cutShelf()?.expected?.let { sameBounds(it, sel) } == true) sel.stem + 1 else 0

    /**
     * Lot REP-T17-REMIX, T17-103: the name of the workshop piece [sel] is (« Voix · Phrase 3 »), kept where it is put:
     * free among [taken], [max] letters at most; null when it is no piece of the shelf.
     */
    private fun pieceName(sel: StemSelection, taken: List<String>, max: Int = com.pocketstudio.model.MySounds.MAX_NAME): String? {
        val name = pieceOf(sel)?.name?.takeIf { it.isNotBlank() } ?: nameToCome(sel) ?: return null
        if (name !in taken && name.length <= max) return name
        val free = com.pocketstudio.model.MySounds.freeName(name, taken)
        if (free.length <= max) return free
        // Too long for a track: the start of the name shortened, its number kept.
        return (1..taken.size + 1).firstNotNullOf { n ->
            val end = if (n == 1) "" else " $n"
            val number = name.substringAfterLast(' ', "").takeIf { it.length < max / 2 }?.let { " $it" }.orEmpty() + end
            (name.removeSuffix(number.removeSuffix(end)).take(max - number.length - 1).trimEnd(' ', '·') + "…" + number).takeIf { it !in taken }
        }
    }

    /**
     * S-t17remix-4: a passage that followed from another track is a piece only once landed ([CutShelfStore.land]): the name it
     * will have in the workshop (« Voix · Bout 2 »), so the pad and the piece say the same; null for any other selection.
     */
    private fun nameToCome(sel: StemSelection): String? {
        val shelf = host.cutShelf() ?: return null
        if (shelf.expected?.let { sameBounds(it, sel) } != true) return null
        val known = shelf.shelf.value.song(sel.setId)?.pieces.orEmpty()
        val kind = com.pocketstudio.model.AutoCut.Selection.name
        val words = CutShelfStore.WORDS
        val first = known.count { it.stem == sel.stem && it.kind == kind } + 1
        return (first..first + known.size).map { "${words.stem(sel.stem)} · ${words.kind(kind, it)}" }.firstOrNull { name -> known.none { it.name == name } }
    }

    /**
     * T17-105: what to add when the loop of [beats] beats ends before the sound does ([seconds] at [bpm]): a piece of a
     * few beats and a bit more was cut without a word. Empty when it is heard whole (a quarter of a beat is not missed).
     */
    private fun cutAtTheBar(seconds: Double, bpm: Double, beats: Int): String =
        if (seconds * bpm / 60.0 <= beats + LOST_BEATS) ""
        else " " + tr("Coupé à la mesure : la boucle dure %s, la fin du bout ne s'entend pas.", trCount(beats, "1 temps", "%d temps"))

    /** The first empty live pad, or null. */
    private fun freeLivePad(p: Project): Int? = (0 until LivePads.MAX).firstOrNull { p.live.at(it) == null }

    /** [sel] on live pad [pad] (empty, or replaced when the workshop asked), said; [kind]: where the banner goes. */
    private fun toLivePad(sel: StemSelection, pad: Int, p: Project, kind: Landing.Kind) {
        val french = StemRouting.stemFrench(sel.stem)
        val label = StemRouting.stemLabel(sel.stem)
        val names = p.live.clips.mapNotNull { it?.name }
        val name = pieceName(sel, names) ?: StemRouting.nextName(names, french)
        launchWork(tr("%1\$s vers le pad %2\$s…", label, padSaid(pad)), fits = sel.setId, pieces = 1) {
            var bpm = 0.0
            val pcm = cut(sel, fitted = true) { bpm = it } ?: return@launchWork null
            host.putOnLivePad(pcm, name, pad, bpm, colorOf(sel))
            val known = HashMap(onLivePads)
            putOn(sel, pad)
            landed(sel, Landing(sel, kind, pad = if (kind == Landing.Kind.PAD) pad else -1), known)
            toSee = pad
            tr("« %1\$s » est sur le pad %2\$s.", DefaultNames.shownSample(name), padSaid(pad)) + cutOnItsPad(pcm, bpm)
        }
    }

    /** [cutAtTheBar] for the sound just put on a live pad: its loop as the host makes it, at the piece's own tempo when it can follow the project's. */
    private fun cutOnItsPad(pcm: Pcm, bpm: Double): String {
        val seconds = pcm.frames / StemSelection.SAMPLE_RATE.toDouble()
        val now = host.project().tempoBpm
        val follows = bpm > 0 && seconds >= com.pocketstudio.model.AutoTempo.MIN_LOOP_SECONDS && com.pocketstudio.model.AutoTempo.canFit(bpm, now)
        val tempo = if (follows) bpm else now
        return cutAtTheBar(seconds, tempo, LivePads.beatsFor(seconds, tempo, host.project().beatsPerBar))
    }

    // --- Remix audit 1215, lot 4 (W6-W9): the workshop's dock ------------------------------------------

    /**
     * A piece put, where the shelf says it serves, and the project's undo step it made (R2). C18-remix-171, 172: with what
     * was known just before it, given back by « Annuler »: the piece's own marks ([uses]) and the pieces on the live pads.
     */
    private class Put(
        val sel: StemSelection,
        val use: com.pocketstudio.model.PieceUse,
        val step: Any?,
        val uses: List<com.pocketstudio.model.PieceUse>,
        val onLivePads: Map<Int, Pair<StemSelection, String>>,
        /** V2-045: the bounds its place was known to play before it ([CutVisits.landedAt]). */
        val bounds: Map<String, CutVisits.PadBounds?>,
        /** S-42-3: the workshop pieces it marked: found again by them, their bounds may move before « Annuler ». */
        val pieces: List<String>,
    )

    /**
     * What the banner's « Annuler » takes back, and only while its last step is still the project's last one: the last
     * piece put or, sent together, every piece of that send (C18-remix-124).
     */
    private var puts: List<Put> = emptyList()

    /** The pieces a send of several has put so far (null: no such send going on). */
    private var together: ArrayList<Put>? = null

    /** Remix code 1215, R1: [sel] really is somewhere now; the cut screen may let its « Un bout » go. */
    private fun arrived(sel: StemSelection) {
        host.cutShelf()?.land(sel)
        _state.update { it.copy(arrived = Arrival(sel)) }
    }

    /** [sel] is at [landing]: its piece's badge says so (W9), the banner too (W8). */
    private fun landed(sel: StemSelection, landing: Landing, known: Map<Int, Pair<StemSelection, String>> = HashMap(onLivePads)) {
        toSee = null
        val use = when (landing.kind) {
            Landing.Kind.PAD -> padUse(sel, landing.pad)
            Landing.Kind.TRACK -> com.pocketstudio.model.PieceUse(com.pocketstudio.model.PieceUse.TRACK, part = landing.part).inSong(openSong())
            Landing.Kind.LIVE -> com.pocketstudio.model.PieceUse(com.pocketstudio.model.PieceUse.LIVE).inSong(openSong())
        }
        val step = host.lastStep()
        val before = usesOf(sel)
        val bounds = playsNow(sel, use)
        host.cutShelf()?.land(sel)
        host.cutShelf()?.use(sel.setId, sel.stem, sel.startFrame, sel.endFrame, use)
        val put = Put(sel, use, step, before, known, bounds, twinsOf(sel).map { it.id })
        arrived(sel)
        puts = together?.apply { add(put) }?.toList() ?: listOf(put)
        _state.update { it.copy(landed = landing) }
    }

    /** V2-045: a track or a Remix cell given [sel] plays it as it is now (a pad's bounds follow its sound: [CutVisits]). */
    private fun playsNow(sel: StemSelection, use: com.pocketstudio.model.PieceUse): Map<String, CutVisits.PadBounds?> =
        if (use.kind == com.pocketstudio.model.PieceUse.PAD) emptyMap() else CutVisits.landedAt(this, sel, use.kind, use.part, twinsOf(sel).map { it.id })

    override fun livePads(): List<String?> {
        val live = host.project().live
        return (0 until LivePads.MAX).map { pad -> live.at(pad)?.name?.let(DefaultNames::shownSample) }
    }

    override fun songParts(): List<Pair<String, Int>> {
        val p = host.project()
        return p.song.indices.map { com.pocketstudio.app.ui.partName(p, p.song[it].scene) to p.songStepOf(it) }
    }

    /** V1-226: the project's mix keeps [stem] of song [setId] silent (« Couper »); never said of another song's. */
    internal fun stemCut(setId: String, stem: Int): Boolean =
        host.project().remix.let { it.setId == setId && it.stems.getOrNull(stem)?.mute == true }

    override fun undoLast() {
        if (_state.value.landed == null) return
        val step = (puts.lastOrNull() ?: return).step
        if (refusedBusy()) return
        // R2: something else done since is the project's last step now; the banner never takes that back.
        if (step != null && host.lastStep() !== step) {
            puts = emptyList()
            _state.update { it.copy(message = tr("Autre chose a changé depuis : le bout reste en place."), landed = null, placed = null) }
            return
        }
        // R2: the undo was refused (a recording going on): the piece stays, and so does the banner's offer.
        if (!host.takeBack(step)) {
            _state.update { it.copy(message = tr("Pas d'annulation pendant un enregistrement : réessaie après.")) }
            return
        }
        var taken = 0
        for (put in puts.asReversed()) {
            // The first is taken back above; those sent with it follow, each while its own step is the last one.
            if (taken > 0 && !((put.step == null || host.lastStep() === put.step) && host.takeBack(put.step))) break
            forget(put)
            taken++
        }
        val left = puts.size - taken
        puts = emptyList()
        val said = when {
            // S-42-3: stopped on its way (another step came between): those still there are said too.
            left > 0 -> tr("Annulé : %s en moins.", countSaid(taken)) + " " + tr("Encore en place : %s.", countSaid(left))
            taken == 1 -> tr("Annulé : le bout est retiré.")
            else -> tr("Annulé : %s en moins.", countSaid(taken))
        }
        _state.update { it.copy(message = said, landed = null, placed = null) }
    }

    private fun countSaid(pieces: Int) = trCount(pieces, "1 bout", "%d bouts")

    /** What the shelf says of [sel]'s piece, each pad with the sound it was given; of twins, only what they all say. */
    private fun usesOf(sel: StemSelection): List<com.pocketstudio.model.PieceUse> {
        val twins = twinsOf(sel)
        val piece = twins.firstOrNull() ?: return emptyList()
        return piece.uses.filter { use -> twins.all { use in it.uses } }
            .map { (if (it.kind == com.pocketstudio.model.PieceUse.PAD) it.of(piece.padFiles[it.pad].orEmpty(), piece.padCuts[it.pad]) else it).inSong(piece.songOf(it)) }
    }

    /** [put] was taken back: its piece and the live pads say again what they said before it (the last mark pushes the oldest out). */
    private fun forget(put: Put) {
        val sel = put.sel
        onLivePads.clear()
        onLivePads.putAll(put.onLivePads)
        put.onLivePads.forEach { (pad, known) -> keepCut(LIVE, pad, known.second, known.first) }
        CutVisits.given(this, put.bounds)
        val shelf = host.cutShelf() ?: return
        // S-42-3: where its pieces are now: shortened or moved since, a piece kept the mark of a place it had left.
        val places = shelf.pieces(sel.setId, sel.stem).filter { it.id in put.pieces }.map { it.start to it.end }.distinct()
        for ((start, end) in places.ifEmpty { listOf(sel.startFrame to sel.endFrame) }) {
            if (put.use !in put.uses) shelf.unuse(sel.setId, sel.stem, start, end, put.use)
            put.uses.forEach { shelf.use(sel.setId, sel.stem, start, end, it) }
        }
    }

    // --- Lot C: « Découper la chanson » ---------------------------------------------------------

    override fun savedCuts(setId: String, frames: Long): com.pocketstudio.model.SongCuts =
        host.project().songCuts.sanitized(setId, frames)

    override fun saveCuts(cuts: com.pocketstudio.model.SongCuts) {
        val store = host.cutShelf()
        if (store != null && !hearsUnsaved) {
            hearsUnsaved = true
            // The shelf outlives this router: it never holds it back.
            val me = java.lang.ref.WeakReference(this)
            store.onUnsaved = { why -> me.get()?.sayUnsaved(why) }
            // The gesture that found out came just before: said now.
            store.unsaved.value?.let { sayUnsaved(it.why) }
        }
        host.saveCuts(cuts)
    }

    private var hearsUnsaved = false

    /** C18-remix-25: the pieces just cut are not kept: said on the cut screen at once, after what it was saying. */
    private fun sayUnsaved(why: com.pocketstudio.model.SaveRefusal) {
        _state.update { it.copy(message = listOfNotNull(keptAside(it.message), unsavedSaid(why)).joinToString("\n")) }
    }

    /** What a finished send says, and that the pieces are not kept while they are not: its news never covers that. */
    private fun withUnsaved(message: String?): String? {
        val why = host.cutShelf()?.unsaved?.value?.why ?: return message
        return listOfNotNull(keptAside(message), unsavedSaid(why)).joinToString("\n")
    }

    /** [message] without what [sayUnsaved] put in it; null when nothing else is said. */
    private fun keptAside(message: String?): String? {
        val told = com.pocketstudio.model.SaveRefusal.entries.map { unsavedSaid(it) }
        return message?.lines()?.filter { it !in told }?.joinToString("\n")?.ifEmpty { null }
    }

    override fun cutShelf(): CutShelfStore? = host.cutShelf()

    /**
     * X2: a shelf piece's sound for a sound chooser (pads, Live, song) — cut at the song's fitted tempo
     * like a pad drop. [ready] gets the sound and its tempo, [failed] what to say; the board's own
     * state is left alone (the chooser shows its own notice).
     */
    fun pieceSound(sel: StemSelection, ready: (Pcm, Double) -> Unit, failed: (String) -> Unit) {
        if (host.busy() || host.copyToCome(sel.setId)) return failed(tr("Patiente un instant, un son est en cours de préparation."))
        scope.launch {
            val said = try {
                var bpm = 0.0
                val pcm = host.withSong(sel.setId) { src ->
                    bpm = src.fittedBpm
                    cutOf(src, sel, true)
                }
                when {
                    pcm == null -> gone()
                    StemRouting.isSilent(pcm) -> tr("Ce bout de la piste est muet : rien n'a été posé.")
                    else -> {
                        ready(pcm, bpm)
                        null
                    }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: OutOfMemoryError) {
                tr("Pas assez de mémoire pour ce son : essaie plus court.")
            } catch (e: Exception) {
                com.pocketstudio.app.report.AppLog.add("Tableau des pistes : échec (${e.message})")
                tr("Ça n'a pas marché : %s", e.message ?: e.javaClass.simpleName)
            }
            if (said != null) failed(said)
        }
    }

    override suspend fun autoCuts(setId: String, stem: Int, mode: com.pocketstudio.model.AutoCut, from: Long, to: Long): List<LongRange>? =
        try {
            host.withSong(setId) { src -> SongCutFinder.find(src, edits, stem, mode, from, to) }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            com.pocketstudio.app.report.AppLog.add("Découpe : coupes auto impossibles (${e.message})")
            null
        }

    override fun sendPieces(sels: List<StemSelection>, dest: StemDestination) = sendPieces(sels, dest, copy = false)

    /**
     * V2-001: « Envoyer encore »: [sels], on a pad already, each go on the next empty live pad too. No live pad empty:
     * said for a piece that is on one already (no sound is offered to be replaced by its copy).
     */
    internal fun sendCopies(sels: List<StemSelection>) = sendPieces(sels, StemDestination.Pad(), copy = true)

    /** Whether a live pad is empty: what a copy needs. */
    internal fun roomForCopies(): Boolean = freeLivePad(host.project()) != null

    private fun padsFull() = tr("Les 16 pads live sont pris : vides-en un dans Live › Pads.")

    private fun sendPieces(sels: List<StemSelection>, dest: StemDestination, copy: Boolean) {
        val pieces = sels.filter { it.frames > 0 }.sortedBy { it.startFrame }
        if (pieces.isEmpty()) return say(tr("Coche d'abord un ou plusieurs bouts."))
        if (refusedBusy()) return
        if (pieces.size == 1 && dest !is StemDestination.Mine) return route(pieces.single(), dest, copy)
        val p = host.project()
        val french = StemRouting.stemFrench(pieces.first().stem)
        val label = StemRouting.stemLabel(pieces.first().stem)
        val longest = pieces.maxOf { it.frames } / StemSelection.SAMPLE_RATE.toDouble()
        if (dest !is StemDestination.Track && longest > PAD_MAX_SECONDS) return say(tooLong(dest, p, pieces.first()))
        when (dest) {
            // Round 3, zone 1, n° 4: the empty live pads, one piece each (by the batch below); none empty: asked.
            is StemDestination.Pad if dest.ask || freeLivePad(p) == null -> {
                val new = if (copy) pieces.filter { alreadyOnLivePad(it, p) == null } else pieces
                if (new.isEmpty()) say(padsFull()) else ask(new)
            }
            is StemDestination.Track -> {
                val span = pieces.last().endFrame - pieces.first().startFrame
                if (span / StemSelection.SAMPLE_RATE.toDouble() > TRACK_MAX_SECONDS) {
                    return say(tr("Trop long pour une piste : %d minutes au plus. Choisis un morceau plus court.", TRACK_MAX_SECONDS / 60))
                }
                if (p.addAudioTrack() == null) return say(tr("Les huit pistes audio sont prises : vide-en une ou pose le son sur un pad."))
                val tracks = p.audioTracks.map { it.name }
                val name = pieceName(pieces.first(), tracks, InstrumentTrack.MAX_NAME) ?: StemRouting.nextName(tracks, french).take(InstrumentTrack.MAX_NAME)
                val step = (dest.atStep ?: StemRouting.stepOf(p, pieces.first())).coerceAtLeast(0)
                launchWork(tr("%s vers une piste audio…", label), fits = pieces.first().setId, pieces = pieces.size) {
                    var bpm = 0.0
                    var ratio = 1.0
                    val heard = ArrayList<StemSelection>()
                    val joined = host.withSong(pieces.first().setId) { src ->
                        bpm = src.fittedBpm
                        ratio = fittedRatio(src)
                        joinedAtTheirPlace(src, pieces, heard)
                    } ?: return@launchWork gone()
                    if (StemRouting.isSilent(joined)) return@launchWork tr("Ce bout de la piste est muet : rien n'a été posé.")
                    val track = host.putOnNewAudioTrack(joined, name, step, bpm, colorOf(pieces.first()))
                        ?: return@launchWork tr("Les huit pistes audio sont prises : vide-en une ou pose le son sur un pad.")
                    _state.update { it.copy(placed = track) }
                    // C18-remix-14: each piece is marked as one sent alone, with the part its own place is in.
                    // S-42-5: a silent one is nowhere in the song: no mark, and said apart.
                    fun stepOf(sel: StemSelection) = step + Math.round((sel.startFrame - pieces.first().startFrame) * ratio / StemSelection.SAMPLE_RATE * p.tempoBpm / 15.0).toInt()
                    for (sel in heard) {
                        val use = com.pocketstudio.model.PieceUse(com.pocketstudio.model.PieceUse.TRACK, part = partAt(p, stepOf(sel))).inSong(openSong())
                        host.cutShelf()?.land(sel)
                        host.cutShelf()?.use(sel.setId, sel.stem, sel.startFrame, sel.endFrame, use)
                        playsNow(sel, use)
                    }
                    val silent = pieces.size - heard.size
                    val own = step == StemRouting.stepOf(p, pieces.first())
                    StemRouting.piecesSaid(p, heard.size, DefaultNames.shown(name), stepOf(heard.first()), own) +
                        if (silent > 0) " " + tr("Laissé de côté (pas de son) : %s.", countSaid(silent)) else ""
                }
            }
            is StemDestination.Mine -> {
                val song = host.songName(pieces.first().setId).trim()
                val name = if (song.isEmpty()) french else "$french · $song"
                launchWork(tr("%s vers ma bibliothèque…", label)) {
                    var kept = 0
                    var last: com.pocketstudio.model.MySound? = null
                    for (sel in pieces) {
                        var bpm = 0.0
                        val pcm = cut(sel, fitted = false) { bpm = it } ?: continue
                        last = host.keepInLibrary(pcm, name, com.pocketstudio.model.MySounds.kindOfStem(sel.stem, pcm.seconds), bpm, sel.setId, sel.startFrame, sel.endFrame)
                            ?: return@launchWork tr("Ce son n'a pas pu être gardé (%s).", tr("bibliothèque indisponible"))
                        kept++
                    }
                    when {
                        kept == 0 -> null
                        kept == 1 -> last?.let { com.pocketstudio.app.library.keptNotice(it) }
                        song.isEmpty() -> tr("%s gardés dans Ma bibliothèque.", countSaid(kept))
                        else -> tr("%1\$s gardés dans Ma bibliothèque, dans le dossier %2\$s.", countSaid(kept), song)
                    }
                }
            }
            else -> {
                // The live pads and the instruments take one piece at a time, each by its own route.
                CutVisits.onItsWay(this, pieces.size)
                batch = scope.launch {
                    val said = ArrayList<String>()
                    together = ArrayList()
                    try {
                        // C18-remix-12: the pieces that find no empty pad, asked for all together once the others are put.
                        val left = ArrayList<StemSelection>()
                        for ((k, sel) in pieces.withIndex()) {
                            val now = host.project()
                            if (dest is StemDestination.Pad && dest.pad == null && freeLivePad(now) == null && alreadyOnLivePad(sel, now) == null) {
                                left += sel
                                continue
                            }
                            if (copy && freeLivePad(now) == null) {
                                padsFull().let { if (it !in said) said += it }
                                continue
                            }
                            if (dest is StemDestination.Live && k > 0 && !hasLiveRoom(now, sel)) {
                                val n = pieces.size - k
                                said += if (toRemixColumn(now, sel)) trCount(n, "Plus de brique libre pour le dernier bout.", "Plus de brique libre pour les %d derniers bouts.", n)
                                else trCount(n, "Plus de pad libre pour le dernier bout.", "Plus de pad libre pour les %d derniers bouts.", n)
                                break
                            }
                            _state.update { it.copy(message = null, placed = null) }
                            route(sel, dest, copy)
                            work?.join()
                            keptAside(_state.value.message)?.let { if (it !in said) said += it }
                        }
                        if (left.isNotEmpty()) ask(left)
                    } finally {
                        // Tour 7 lot 2 D6: a silent piece among placed ones is not said as « rien n'a été posé ».
                        val silent = tr("Ce bout de la piste est muet : rien n'a été posé.")
                        val shown = if (said.any { it != silent }) said - silent else said
                        _state.update { it.copy(busy = null, message = withUnsaved(shown.joinToString("\n").ifEmpty { null }), placed = null) }
                        together = null
                        batch = null
                        // Cancelled with the project or the app: what was left never landed.
                        if (isActive) CutVisits.onItsWay(this@StemBoardRouter, 0)
                    }
                }
            }
        }
    }

    /** C18-remix-183: a piece past [PAD_MAX_SECONDS] is said too long for the place asked, a pad only where a pad was. */
    private fun tooLong(dest: StemDestination, p: Project, sel: StemSelection): String = when {
        dest is StemDestination.Instrument -> tr("Trop long pour un instrument : %s au plus. Choisis un bout plus court.", tr("%d s", PAD_MAX_SECONDS))
        dest is StemDestination.Mine -> tr("Trop long pour ta bibliothèque : %s au plus. Choisis un bout plus court.", tr("%d s", PAD_MAX_SECONDS))
        dest is StemDestination.Live && toRemixColumn(p, sel) && liveTarget?.let { p.live.at(it) == null } != true ->
            tr("Trop long pour une case du Live : %s au plus. Choisis un bout plus court.", tr("%d s", PAD_MAX_SECONDS))
        else -> tr("Trop long pour un pad : %d secondes au plus. Choisis un morceau plus court.", PAD_MAX_SECONDS)
    }

    /** « Dans le Live » puts [sel] in the remix column (the project's own song), not on a live pad. */
    private fun toRemixColumn(p: Project, sel: StemSelection) = p.remix.setId != null && p.remix.setId == sel.setId

    private fun hasLiveRoom(p: Project, sel: StemSelection): Boolean =
        if (toRemixColumn(p, sel)) p.firstFreeRemixCell() != null else freeLivePad(p) != null

    /** [pieces] (one stem) on [lanes] in order, one undo step; those past the last lane are said, not placed. */
    private fun putPiecesOn(pieces: List<StemSelection>, lanes: List<Int>) {
        val p = host.project()
        val french = StemRouting.stemFrench(pieces.first().stem)
        val label = StemRouting.stemLabel(pieces.first().stem)
        val onPads = p.drums.lanes.mapNotNull { it.sample?.name }
        val first = StemRouting.nextNumber(onPads, french)
        val placed = pieces.take(lanes.size)
        val names = placed.foldIndexed(emptyList<String>()) { k, done, sel -> done + (pieceName(sel, onPads + done) ?: "$french ${first + k}") }
        launchWork(tr("%s vers les pads…", label), fits = pieces.first().setId, pieces = pieces.size) {
            val made = placed.mapIndexedNotNull { k, sel -> cut(sel, fitted = true)?.let { sel to PadCut(lanes[k], it, names[k]) } }
            if (made.isEmpty()) return@launchWork null
            val cuts = made.map { it.second }
            val instead = insteadOf(cuts)
            host.putOnPads(cuts)
            made.forEach { (sel, cut) -> putOnDrums(sel, cut.lane) }
            val left = pieces.size - placed.size
            trCount(cuts.size, "1 bout sur le pad %2\$s.", "%1\$d bouts sur les pads %2\$s.", cuts.size, StemRouting.padsText(cuts.map { it.lane })) +
                instead + onDrums() + if (left > 0) " " + trCount(left, "Plus de pad libre pour le dernier bout.", "Plus de pad libre pour les %d derniers bouts.", left) else ""
        }
    }

    /**
     * Tour 6, seat G a #14 (grave): « 6 phrases sur les pads 9 à 14 » never said those were the drums' pads (the seat looked
     * in Live › Pads). Lot F53, SONS-57: said as the way there, the tab and its chip, « Sons › Batterie ».
     * T12-86: in the Mode simple those pads are in the tab « Rythme »; « Sons » is not on screen.
     */
    private fun onDrums(): String = " " + if (simpleMode()) tr("À jouer dans Rythme.") else tr("À jouer dans Sons › Batterie.")

    /** S-t17remix-2: the sounds [cuts] are about to replace on the drums' pads, the kit's own too, as a piece sent alone says it. */
    private fun insteadOf(cuts: List<PadCut>): String {
        val p = host.project()
        return " " + tr("À la place de : %s.", cuts.map { com.pocketstudio.app.rhythm.padName(p, it.lane) }.distinct().joinToString(", "))
    }

    private fun simpleMode() = com.pocketstudio.app.settings.SettingsStore.state.value.simpleMode

    /** No pad free for [pieces]: the user is asked which pad they go on ([pickPad]). */
    private fun ask(pieces: List<StemSelection>) {
        val p = host.project()
        _state.update { it.copy(message = null, placed = null, pick = PadPick(pieces, List(DrumPattern.PAD_COUNT) { lane -> com.pocketstudio.app.rhythm.padName(p, lane) })) }
    }

    override fun pickPad(lane: Int) {
        val pick = _state.value.pick ?: return
        _state.update { it.copy(pick = null) }
        if (lane !in 0 until DrumPattern.PAD_COUNT || refusedBusy()) return
        if (pick.sels.size == 1) route(pick.sels.single(), StemDestination.Pad(lane))
        // Relecture tour 1, M1: only the pad touched is replaced (as the question says), the other
        // pieces take the pads freed since, the rest is said, never the kit's next pads overwritten.
        // Round 3, zone 1, n° 4: only that one (a « free » kit pad still holds a drum sound): the rest is said.
        else putPiecesOn(pick.sels, listOf(lane))
    }

    override fun dismissPick() = _state.update { it.copy(pick = null) }

    /** How many times as long a stretch of [src] is once fitted to the project's tempo. */
    private fun fittedRatio(src: StemSource): Double = if (src.fittedBpm > 0 && src.songBpm > 0) src.songBpm / src.fittedBpm else 1.0

    /** The name of the song's part playing at [step], "" past the last one. */
    private fun partAt(p: Project, step: Int): String =
        com.pocketstudio.model.RemixVoice.partAt(p, step).takeIf { it >= 0 }?.let { com.pocketstudio.app.ui.partName(p, p.song[it].scene) }.orEmpty()

    /**
     * [pieces] of one stem as one sound from the first's start to the last's end, each at its own
     * place (silence between them, their fades kept), as the project plays the song (fitted). Those with a sound go to [heard].
     */
    private fun joinedAtTheirPlace(src: StemSource, pieces: List<StemSelection>, heard: MutableList<StemSelection>): Pcm {
        val from = pieces.first().startFrame
        val span = pieces.last().endFrame - from
        val ratio = fittedRatio(src)
        val out = FloatArray((Math.round(span * ratio) * 2).toInt())
        for (sel in pieces) {
            val pcm = cutOf(src, sel, fitted = true)
            if (!StemRouting.isSilent(pcm)) heard += sel
            val at = (Math.round((sel.startFrame - from) * ratio) * 2).toInt()
            val n = minOf(pcm.data.size, out.size - at)
            if (n > 0) System.arraycopy(pcm.data, 0, out, at, n)
        }
        return Pcm(out, 2, StemSelection.SAMPLE_RATE)
    }

    // --- Phrases ----------------------------------------------------------------------------------

    override fun chop(setId: String, stem: Int, max: Int) {
        if (refusedBusy()) return
        val p = host.project()
        val free = StemRouting.freePads(p)
        if (free.isEmpty()) return say(
            if (simpleMode()) tr("Pads 9 à 16 tous pris : dans Rythme, vide un de ces pads (son et coups, partout).")
            else tr("Pads 9 à 16 tous pris : dans Batterie, vide un de ces pads (son et coups, partout)."),
        )
        val french = StemRouting.stemFrench(stem)
        val first = StemRouting.nextNumber(p.drums.lanes.mapNotNull { it.sample?.name }, french)
        launchWork(tr("Découpe en phrases…"), fits = setId, pieces = 2) {
            class Found(val cuts: List<Pcm>, val left: Int)
            val found = host.withSong(setId) { src ->
                val energy = StemRouting.energy(src, stem, ENERGY_FACTOR)
                val beat = com.pocketstudio.model.Cuts.beatFrames(src.songBpm, StemSelection.SAMPLE_RATE)
                val most = max.coerceAtLeast(1)
                fun phrases(max: Int) = SongCutFinder.phrases(edits, energy, ENERGY_FACTOR, 0L, src.frames, beat, src.firstBeatFrame, max)
                // C18-remix-22: as many as asked: there may be more, looked for again to say how many are left out.
                val all = phrases(most).let { if (it.size < most) it else phrases(MOST_PHRASES) }
                // More phrases than free pads: the longest ones, in song order.
                val kept = all.sortedByDescending { it.last - it.first }.take(minOf(most, free.size)).sortedBy { it.first }
                Found(kept.map { r -> cutOf(src, StemSelection(setId, stem, r.first, r.last + 1), fitted = true) }, all.size - kept.size)
            } ?: return@launchWork gone()
            if (found.cuts.isEmpty()) return@launchWork tr("Aucune phrase trouvée sur cette piste : elle est presque muette.")
            val cuts = found.cuts.mapIndexed { k, pcm -> PadCut(free[k], pcm, "$french ${first + k}") }
            val instead = insteadOf(cuts)
            host.putOnPads(cuts)
            val pads = StemRouting.padsText(cuts.map { it.lane })
            trCount(cuts.size, "1 phrase sur le pad %2\$s.", "%1\$d phrases sur les pads %2\$s.", cuts.size, pads) +
                instead + onDrums() + when {
                    found.left <= 0 -> ""
                    // S-42-4: the longest are put, so those left are the shorter ones, wherever they come in the song.
                    else -> " " + if (found.left == 1) tr("1 phrase plus courte est restée de côté.") else tr("Phrases plus courtes laissées de côté : %d.", found.left)
                }
        }
    }

    // --- Work -------------------------------------------------------------------------------------

    /** The stretch cut out with its fades ([edits]); null (said) when the song is gone or silent there. */
    private suspend fun cut(sel: StemSelection, fitted: Boolean, tempo: (Double) -> Unit = {}): Pcm? {
        val pcm = host.withSong(sel.setId) { src ->
            tempo(if (fitted) src.fittedBpm else src.songBpm)
            cutOf(src, sel, fitted)
        }
        if (pcm == null) {
            say(gone())
            return null
        }
        if (StemRouting.isSilent(pcm)) {
            say(tr("Ce bout de la piste est muet : rien n'a été posé."))
            return null
        }
        return pcm
    }

    private fun cutOf(src: StemSource, sel: StemSelection, fitted: Boolean): Pcm {
        val data = src.read(sel.stem, sel.startFrame, sel.frames, fitted)
        val region = Pcm(data, 2, StemSelection.SAMPLE_RATE)
        return edits.cut(region, sel.copy(startFrame = 0, endFrame = region.frames.toLong()))
    }

    private fun gone() = tr("Les pistes de cette chanson ne sont plus sur l'appareil : sépare-la à nouveau.")

    /**
     * [block] off the main thread's way; what it returns is said (null: it said why itself). [fits]: the song it cuts at
     * the project's tempo. [pieces]: how many pieces it puts in the project (0: none), told on opening again if the app
     * is closed before its end (S-49-3).
     */
    private fun launchWork(busy: String, fits: String? = null, pieces: Int = 0, block: suspend () -> String?) {
        if (fits != null && waitsForCopy(fits)) return
        // One of several sent one after the other: the whole send is told, not each piece.
        val told = pieces > 0 && together == null
        if (told) CutVisits.onItsWay(this, pieces)
        _state.update { it.copy(busy = busy, message = null, placed = null, landed = null) }
        work = scope.launch {
            val said = try {
                block()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: OutOfMemoryError) {
                tr("Pas assez de mémoire pour ce son : essaie plus court.")
            } catch (e: Exception) {
                com.pocketstudio.app.report.AppLog.add("Tableau des pistes : échec (${e.message})")
                tr("Ça n'a pas marché : %s", e.message ?: e.javaClass.simpleName)
            }
            if (told) CutVisits.onItsWay(this@StemBoardRouter, 0)
            _state.update { it.copy(busy = null, message = withUnsaved(said ?: it.message)) }
            work = null
        }
    }

    /** S-28b-2: a piece cut at the project's tempo waits for its song's copy, said. */
    private fun waitsForCopy(setId: String): Boolean {
        if (!host.copyToCome(setId)) return false
        say(tr("Patiente un instant, un son est en cours de préparation."))
        return true
    }

    private fun refusedBusy(): Boolean {
        if (work?.isActive != true && batch?.isActive != true && !host.busy()) return false
        say(tr("Patiente un instant, un son est en cours de préparation."))
        return true
    }

    private fun say(message: String) {
        toSee = null
        _state.update { it.copy(message = message, placed = null, landed = null) }
    }

    companion object {
        /** Every phrase of a song, however chopped ([chop] counts those it leaves out). */
        private const val MOST_PHRASES = 999
        /** A pad's or a live pad's sound, an instrument's: as long as an imported sound may be. */
        const val PAD_MAX_SECONDS = com.pocketstudio.app.audio.AudioDecoder.MAX_SECONDS
        /** An audio track's clip: as long as an imported file on a track may be. */
        const val TRACK_MAX_SECONDS = com.pocketstudio.app.audio.AudioDecoder.TRACK_MAX_SECONDS
        /** Listening to a stretch alone: its first minute (a longer one would weigh hundreds of MB in the engine). */
        const val PLAY_MAX_SECONDS = 60

        /** T17-105: beats of sound past the loop's end nobody misses (a cut a little off the beat, its fade). */
        const val LOST_BEATS = 0.25
        /** The voice's energy for the phrases: one value every this many frames (6 kHz). */
        const val ENERGY_FACTOR = 8
    }
}

/** The pure rules of [StemBoardRouter]: which pad, which name, which step, how it is said. */
object StemRouting {
    /** The parts of a separated song, in stem order, as their names are saved (French, shown translated). */
    val STEMS = listOf("Batterie", "Basse", "Reste", "Voix")

    fun stemFrench(stem: Int): String = STEMS.getOrElse(stem) { "Piste" }

    /**
     * Remix audit 1215, P8: where a new audio track's piece [name] starts, said as the Remix's placement says it: the
     * song's bar, then the part it falls in (« au début de « Refrain » », « dans « Couplet » »). The bar alone with
     * no song made, or past its end.
     */
    fun trackSaid(p: Project, name: String, step: Int): String {
        // C18-remix-119: with no song made, the bar the clip really starts on.
        val last = com.pocketstudio.model.AudioClip.lastBarStart(p.stepsPerBar)
        if (p.song.isEmpty() && step > last) return trackSaid(p, name, last)
        val bar = step / p.stepsPerBar.coerceAtLeast(1) + 1
        val part = com.pocketstudio.model.RemixVoice.partAt(p, step)
        if (part < 0) return tr("« %1\$s » est sur une nouvelle piste audio, à la mesure %2\$d.", name, bar)
        val label = com.pocketstudio.app.ui.partName(p, p.song[part].scene)
        return if (p.songStepOf(part) == step) tr("« %1\$s » est sur une nouvelle piste audio, à la mesure %2\$d, au début de « %3\$s ».", name, bar, label)
        else tr("« %1\$s » est sur une nouvelle piste audio, à la mesure %2\$d, dans « %3\$s ».", name, bar, label)
    }

    /** As [trackSaid], for [count] pieces joined on one new track: where the first one is; [own]: at their place in the song. */
    fun piecesSaid(p: Project, count: Int, name: String, step: Int, own: Boolean = true): String {
        // The others were silent: said as a piece sent alone.
        if (count == 1) return trackSaid(p, name, step)
        if (!own) {
            val bar = step / p.stepsPerBar.coerceAtLeast(1) + 1
            return tr("%1\$s sur la nouvelle piste audio « %2\$s », à partir de la mesure %3\$d.", trCount(count, "1 bout", "%d bouts"), name, bar)
        }
        val part = com.pocketstudio.model.RemixVoice.partAt(p, step)
        if (part < 0) return tr("%1\$s sur la nouvelle piste audio « %2\$s », à leur place dans la chanson.", trCount(count, "1 bout", "%d bouts"), name)
        val bar = step / p.stepsPerBar.coerceAtLeast(1) + 1
        val label = com.pocketstudio.app.ui.partName(p, p.song[part].scene)
        return tr("%1\$s sur la nouvelle piste audio « %2\$s », à leur place dans la chanson : le premier à la mesure %3\$d, dans « %4\$s ».", trCount(count, "1 bout", "%d bouts"), name, bar, label)
    }

    /** [stemFrench] in the interface's language. */
    fun stemLabel(stem: Int): String = when (stem) {
        0 -> tr("Batterie")
        1 -> tr("Basse")
        2 -> tr("Reste")
        3 -> tr("Voix")
        else -> tr("Piste")
    }

    /**
     * Pad [lane] is free for a cut: no sound of its own, no studio voice, no hit in any scene (one
     * rule for the Remix page's « → Pad » and the board: [com.pocketstudio.model.RemixVoice.padIsFree]).
     */
    fun padIsFree(p: Project, lane: Int): Boolean = com.pocketstudio.model.RemixVoice.padIsFree(p, lane)

    fun freePads(p: Project): List<Int> = com.pocketstudio.model.RemixVoice.freePads(p)

    /** The pad a stretch goes to: the one the user named (even with a sound: the user chose it), else the first free one. */
    fun padFor(p: Project, named: Int?): Int? =
        named?.takeIf { it in 0 until DrumPattern.PAD_COUNT } ?: freePads(p).firstOrNull()

    /** One more than the highest « [stem] N » among [names] (1 when none). */
    fun nextNumber(names: List<String>, stem: String): Int {
        val re = Regex("^${Regex.escape(stem)} (\\d{1,4})$")
        return (names.mapNotNull { re.matchEntire(it)?.groupValues?.get(1)?.toIntOrNull() }.maxOrNull() ?: 0) + 1
    }

    /**
     * Lot REMIX-3 (LP-01): the name of a passage put in the Live's remix column: « Voix » for the
     * first, then « Voix 2 », « Voix 3 »… so each brick reads its own piece.
     */
    fun cellName(names: List<String>, stem: String): String =
        if (names.none { it == stem || Regex("^${Regex.escape(stem)} \\d{1,4}$").matches(it) }) stem
        else "$stem ${maxOf(2, nextNumber(names, stem))}"

    /** « Voix 3 » when « Voix 1 » and « Voix 2 » are there. */
    fun nextName(names: List<String>, stem: String): String = "$stem ${nextNumber(names, stem)}"

    /** « 9 à 14 » for pads in a row, else « 3, 5 et 9 » (pads counted from 1). */
    fun padsText(lanes: List<Int>): String {
        val n = lanes.sorted().map { it + 1 }
        if (n.size == 1) return n[0].toString()
        if (n.zipWithNext().all { (a, b) -> b == a + 1 }) return tr("%1\$d à %2\$d", n.first(), n.last())
        return tr("%1\$s et %2\$d", n.dropLast(1).joinToString(", "), n.last())
    }

    /**
     * The song step nearest to where [sel]'s start is heard when the project plays its remix (the song's
     * [com.pocketstudio.model.Remix.startFrame] on [com.pocketstudio.model.Remix.atStep], stretched when it follows the
     * tempo): a bar of the song found a few frames early still lands on that bar. 0 for another song, before the
     * morceau's start, or with no known tempo.
     */
    fun stepOf(p: Project, sel: StemSelection): Int {
        val r = p.remix
        if (r.setId != sel.setId || p.tempoBpm <= 0) return 0
        val rate = StemSelection.SAMPLE_RATE
        val seconds = (sel.startFrame - r.startFrame(rate)).toDouble() / rate * r.heardStretchFor(p.tempoBpm)
        return (r.atStep + Math.round(seconds * p.tempoBpm / 15.0)).coerceAtLeast(0L).toInt()  // a sixteenth = 15/bpm s
    }

    /**
     * Stem [stem]'s loudness, mono, one value every [factor] frames: the root mean square of those
     * frames' samples (all channels), so a window's mean power is the same as in the sound itself.
     * Read in pieces of ten seconds: a whole song never sits in memory twice.
     */
    fun energy(src: StemSource, stem: Int, factor: Int): Pcm {
        val out = FloatArray(((src.frames + factor - 1) / factor).toInt())
        val piece = 10L * StemSelection.SAMPLE_RATE / factor * factor
        var start = 0L
        while (start < src.frames) {
            val data = src.read(stem, start, minOf(piece, src.frames - start), fitted = false)
            val frames = data.size / 2
            var f = 0
            while (f < frames) {
                val end = minOf(frames, f + factor)
                var sum = 0.0
                for (i in f * 2 until end * 2) sum += data[i].toDouble() * data[i]
                val k = ((start + f) / factor).toInt()
                if (k < out.size) out[k] = kotlin.math.sqrt(sum / ((end - f) * 2)).toFloat()
                f = end
            }
            if (frames == 0) break
            start += frames
        }
        return Pcm(out, 1, StemSelection.SAMPLE_RATE / factor)
    }

    /** Nothing above -80 dB: the separation left only silence there. */
    fun isSilent(pcm: Pcm): Boolean = pcm.data.none { kotlin.math.abs(it) > 1e-4f }
}

/** The router behind these actions, through [beforePlay]'s wrappers; null for a screen's own (a test, a preview). */
internal fun StemBoardActions.router(): StemBoardRouter? = when (this) {
    is StemBoardRouter -> this
    is PlayFirst -> base.router()
    else -> null
}

/** These actions, [hook] first whenever a stretch is to be heard (the Remix's own listening stops: one preview player). */
fun StemBoardActions.beforePlay(hook: () -> Unit): StemBoardActions = PlayFirst(this, hook)

/**
 * [beforePlay]'s wrapper. Remix audit 1215, P7: named so that what is kept per board ([CutVisits]) follows [base],
 * the board itself, and not this wrapper, made again each time the studio is drawn again (a mode switch).
 */
internal class PlayFirst(val base: StemBoardActions, private val hook: () -> Unit) : StemBoardActions by base {
    override fun play(sel: StemSelection) {
        first(sel)
        base.play(sel)
    }

    /** C18-remix-65: the workshop's list listens through this one. */
    override fun play(sel: StemSelection, loop: Boolean) {
        first(sel)
        base.play(sel, loop)
    }

    /** The piece heard, touched again, is stopped by [base]: were it stopped here, [base] would start it again. */
    private fun first(sel: StemSelection) {
        if (base.state.value.playing != sel) hook()
    }
}
