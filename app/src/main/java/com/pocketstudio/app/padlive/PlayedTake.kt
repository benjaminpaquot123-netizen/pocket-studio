package com.pocketstudio.app.padlive

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.ClosingSaves
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.SampleTask
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor

/** « Enregistrer ce que je joue », as the button shows it. */
sealed interface PlayedTakeUi {
    /** Nothing recorded: a touch arms it. */
    data object Ready : PlayedTakeUi
    /** Armed: it starts on the next bar line where the music plays. */
    data object Armed : PlayedTakeUi
    /** Recording, [bars] begun so far: a touch ends it on the next bar line. */
    data class Recording(val bars: Int) : PlayedTakeUi
    /** Asked to end: on the next bar line. */
    data object Ending : PlayedTakeUi
    /** Recorded: [bars] whole bars, waiting to be put on a pad or in a brick. */
    data class Done(val bars: Int) : PlayedTakeUi
}

/** Where the engine records the output from bar line to bar line (a test gives its own). */
interface ResampleSource {
    /** Armed for at most [seconds]; 0: refused (no memory). */
    fun start(seconds: Int): Long
    /** [state 0 armed, 1 recording, 2 finished; frames written]. */
    fun status(handle: Long): LongArray?
    /** Take [handle] ends on the next bar line heard (a take armed since is left alone). */
    fun stop(handle: Long)
    /** What was recorded (stereo interleaved, [RATE]), freed; ends it at once when still running. */
    fun finish(handle: Long): FloatArray?

    companion object {
        const val RATE = 48_000
    }
}

private object EngineResample : ResampleSource {
    // Armed in silence it waits for the music (the first pad tapped starts the clock on a bar line).
    override fun start(seconds: Int): Long = if (NativeEngine.isNative) NativeEngine.resampleStart(seconds, waitForSound = true) else 0L
    override fun status(handle: Long): LongArray? = if (handle != 0L) NativeEngine.resampleStatus(handle) else null
    override fun stop(handle: Long) { if (NativeEngine.isNative && handle != 0L) NativeEngine.resampleStop(handle) }
    override fun finish(handle: Long): FloatArray? = if (handle != 0L) NativeEngine.resampleFinish(handle) else null
}

/**
 * « Enregistrer ce que je joue » (n° 25, lot B2): what Pad Live plays (the whole output, its
 * effects included) from a bar line to a bar line, whole bars, then put on an empty pad (a loop at
 * the project's tempo) or in a brick of the Live grid; each one undo step, saved with the project.
 * Held by [PadLiveController.played].
 */
class PlayedTake(private val vm: RhythmViewModel) {
    private val _ui = MutableStateFlow<PlayedTakeUi>(PlayedTakeUi.Ready)
    val ui: StateFlow<PlayedTakeUi> = _ui.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    /** A word for the player (too short, no room, placed), shown once. */
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _unwritten = MutableStateFlow<String?>(null)
    /** Why the take waiting could not be placed (null: it was not tried): its sheet, over the messages, says it as long as it waits. */
    val unwritten: StateFlow<String?> = _unwritten.asStateFlow()

    fun messageShown() {
        _message.value = null
    }

    internal var sourceForTest: ResampleSource? = null
    private val source: ResampleSource get() = sourceForTest ?: EngineResample

    /** The engine's buffer armed or recording (0: none); whoever takes it out frees it, once. */
    private val handle = AtomicLong(0L)
    private var job: Job? = null
    /** The take recorded, waiting for its place, and the tempo it was played at. */
    private var take: Pcm? = null
    private var takeBpm = 0.0
    private var takeBeats = 4

    /** T18-01: a take on its way to a pad or a brick: in none yet, no longer waiting. Kept until it is there. */
    private class Placing(val take: KeptTake, val name: String)
    private var placing: Placing? = null

    init {
        // The take left behind when this project was closed waits again.
        KeptTake.again(vm.projectId)?.let { k ->
            take = k.pcm
            takeBpm = k.bpm
            takeBeats = k.beats
            if (k.cut) _unwritten.value = tr("Elle n'est encore nulle part : sans place, elle est perdue.")
            _ui.value = PlayedTakeUi.Done(k.bars)
        }
    }

    /** What became of a take placed from Pad Live ([here]): said there, or on the screen one went to meanwhile. */
    private fun say(words: String, here: Boolean) {
        if (here && !vm.padLive.shown) vm._notice.value = words else _message.value = words
    }

    /** The word [said] by [say] goes, wherever it was said; another one stays. */
    private fun unsay(said: String) {
        _message.compareAndSet(said, null)
        vm._notice.compareAndSet(said, null)
    }
    /** The bars of the take armed or recording, counted at the tempo they are played at. */
    private var count = BarCount(120.0, 4)

    /**
     * C18-live-77: the beats a take has heard. The tempo can move while it records: each stretch of
     * sound counts at the tempo it was played at, never the whole take at the last one.
     */
    private class BarCount(private var bpm: Double, val beatsPerBar: Int) {
        /** The stretches heard: frames, and their tempo. */
        private val parts = ArrayList<Pair<Long, Double>>()
        private var frames = 0L

        private fun beatsOf(frames: Long, bpm: Double) = frames.toDouble() / ResampleSource.RATE * bpm / 60.0

        /** The tempo changed while it recorded. */
        val moved: Boolean get() = parts.size > 1

        val beats: Double get() = parts.sumOf { (n, b) -> beatsOf(n, b) }
        val bars: Double get() = beats / beatsPerBar
        val seconds: Double get() = frames.toDouble() / ResampleSource.RATE
        val barSeconds: Double get() = beatsPerBar * 60.0 / bpm
        /** The most bars a pad holds in this measure (C18-live-76), a take's most otherwise. */
        val maxBars: Int get() = minOf(MAX_BARS, LivePads.MAX_BEATS / beatsPerBar).coerceAtLeast(1)

        /** [total] frames heard so far, the ones since the last call at the tempo of that call; [next] from now on. */
        fun heard(total: Long, next: Double) {
            if (total > frames) {
                val more = total - frames
                val last = parts.lastOrNull()
                if (last != null && last.second == bpm) parts[parts.size - 1] = last.first + more to bpm else parts += more to bpm
                frames = total
            }
            bpm = next.coerceAtLeast(1.0)
        }

        /** The whole bars heard (the bar line may fall a few frames off; more when the tempo moved: it is read every [POLL_MS]). */
        fun wholeBars(): Int {
            val near = if (moved) MOVED_SLACK_BARS else SLACK_SECONDS / barSeconds
            return floor(bars + near).toInt().coerceAtMost(maxBars)
        }

        /** The frame bar line [bar] falls on, at most the last one heard. */
        fun frameOf(bar: Int): Int {
            val target = bar.toDouble() * beatsPerBar
            // The end is that bar line, give or take the slack: nothing to cut when the tempo moved.
            if (moved && abs(beats - target) <= MOVED_SLACK_BARS * beatsPerBar) return frames.toInt()
            var left = target
            var at = 0.0
            for ((n, b) in parts) {
                val here = beatsOf(n, b)
                if (here >= left) return Math.round(at + left * 60.0 / b * ResampleSource.RATE).coerceAtMost(frames).toInt()
                left -= here
                at += n
            }
            return frames.toInt()
        }

        /** The tempo that makes [bars] bars last [length] frames: the one played, or the mean when it moved. */
        fun tempoFor(bars: Int, length: Int): Double =
            if (parts.size == 1) parts[0].second else bars * beatsPerBar * 60.0 * ResampleSource.RATE / length.coerceAtLeast(1)
    }

    /** The seconds asked of the engine when armed, at the tempo and measure of then: it stops there. */
    private var armedSeconds = MAX_SECONDS
    private var armedBar = 0.0

    /** V1-098: the limit was said for this take. */
    private var limitSaid = false

    /** V1-098: the take is about to reach what it can hold: the player hears it before the stop. */
    private fun sayLimit() {
        val barSeconds = count.barSeconds
        val left = minOf((count.maxBars - count.bars) * barSeconds, minOf(MAX_SECONDS, armedSeconds) - count.seconds)
        if (limitSaid || left > maxOf(LIMIT_NOTICE_SECONDS, barSeconds)) return
        limitSaid = true
        val bars = floor(count.bars + left / barSeconds + SLACK_SECONDS / barSeconds).toInt().coerceIn(1, count.maxBars)
        _message.value = tr("La prise s'arrête bientôt (mesures au plus : %d).", bars)
    }

    /** The button: arms, ends on the bar line, or (armed, nothing heard yet) lets go. */
    fun press() {
        when (_ui.value) {
            PlayedTakeUi.Ready, is PlayedTakeUi.Done -> arm()
            PlayedTakeUi.Armed -> cancel()
            is PlayedTakeUi.Recording -> {
                source.stop(handle.get())
                _ui.value = PlayedTakeUi.Ending
            }
            PlayedTakeUi.Ending -> Unit
        }
    }

    /**
     * Lot F15, LP-36: a « coup » pad tapped while nothing plays: an armed take waits for a bar line
     * that sounds and none comes, so a word says how to start it.
     */
    fun hitWithoutBars() {
        if (_ui.value != PlayedTakeUi.Armed) return
        val said = tr("La prise part avec la musique : appuie sur ▶ Jouer ou lance une boucle.")
        hint = said
        _message.value = said
    }

    /** T17-130: the word of [hitWithoutBars], while it is worth something. */
    private var hint: String? = null

    /** T17-130: the take counts its bars (or is over): « appuie sur ▶ » goes, another word stays. */
    private fun hintDone() {
        hint?.let { _message.compareAndSet(it, null) }
        hint = null
    }

    /** « Tout couper »: the same as the button when a take is armed (let go, and said) or recording; nothing otherwise (never arms one). */
    fun endForCut() {
        if (_ui.value == PlayedTakeUi.Armed) disarmed() else if (_ui.value is PlayedTakeUi.Recording) press()
    }

    /** An armed take let go by something else than its own button: said, or I would play for nothing. */
    private fun disarmed() {
        cancel()
        _message.value = tr("La prise qui attendait est annulée : retouche « Enregistrer ce que je joue » pour la relancer.")
    }

    /**
     * C18-live-53: « Écouter » of a challenge cuts the music, so no bar line comes any more to end the take on, and the
     * example would go in it. Ended at once, its whole bars kept; the job ends when nothing records any more (null: no take).
     */
    fun endNow(): Job? = when (_ui.value) {
        PlayedTakeUi.Ready, is PlayedTakeUi.Done -> null
        PlayedTakeUi.Armed -> { disarmed(); null }
        is PlayedTakeUi.Recording, PlayedTakeUi.Ending -> {
            val h = handle.get()
            // Taken out already: it is being kept, by the job under way.
            if (h == 0L) job else {
                job?.cancel()
                hintDone()
                _ui.value = PlayedTakeUi.Ending
                vm.viewModelScope.launch { collect(h) }.also { job = it }
            }
        }
    }

    private fun newCount() = vm.project.value.let { BarCount(it.tempoBpm.coerceAtLeast(1.0), it.beatsPerBar.coerceAtLeast(1)) }

    /** LP-45: the bars begun so far (a bar just full is one bar, not two), as the take will say them. */
    private fun barsBegun(): Int = ceil(count.bars - SLACK_SECONDS / count.barSeconds).toInt().coerceIn(1, count.maxBars)

    private fun arm() {
        take = null
        count = newCount()
        limitSaid = false
        val seconds = ceil(minOf(MAX_SECONDS.toDouble(), count.maxBars * count.barSeconds)).toInt() + 1
        armedSeconds = seconds
        armedBar = count.barSeconds
        val h = source.start(seconds)
        if (h == 0L) {
            _message.value = tr("Pas assez de mémoire pour enregistrer : ferme d'autres applis et réessaie.")
            return
        }
        handle.set(h)
        _ui.value = PlayedTakeUi.Armed
        AppLog.add("Pad Live : enregistrer ce que je joue (armé, $seconds s au plus)")
        job?.cancel()
        job = vm.viewModelScope.launch {
            while (true) {
                val status = source.status(h) ?: break
                when (status[0].toInt()) {
                    // Waiting for its bar line: the tempo and the measure it will start in.
                    0 -> count = newCount()
                    1 -> {
                        count.heard(status[1], vm.project.value.tempoBpm)
                        if (_ui.value !is PlayedTakeUi.Ending) {
                            _ui.value = PlayedTakeUi.Recording(barsBegun())
                            hintDone()
                            sayLimit()
                            // The tempo moved since it was armed: full sooner than the buffer, what comes next would be cut.
                            if ((count.moved || count.barSeconds != armedBar) && count.bars >= count.maxBars) {
                                source.stop(h)
                                _ui.value = PlayedTakeUi.Ending
                            }
                        }
                    }
                    2 -> break
                }
                delay(POLL_MS)
            }
            hintDone()
            collect(h)
        }
    }

    private suspend fun collect(h: Long) {
        // Already taken out ([release], [cancel]): freed there.
        if (!handle.compareAndSet(h, 0L)) return
        // Freed even when the screen closes meanwhile (the buffer is native: nothing else would free it).
        val data = withContext(NonCancellable + Dispatchers.IO) { source.finish(h) } ?: FloatArray(0)
        count.heard(data.size / 2L, vm.project.value.tempoBpm)
        // Whole bars only: a bar begun and not finished would leave a hole in the loop (C18-live-78).
        val bars = count.wholeBars()
        if (bars < 1) {
            _ui.value = PlayedTakeUi.Ready
            _message.value = tr("Trop court : joue au moins une mesure.")
            return
        }
        // Ended by the buffer's size, it stops anywhere: cut on the last bar line.
        val frames = count.frameOf(bars)
        val bpm = count.tempoFor(bars, frames)
        take = Pcm(data.copyOf(frames * 2), 2, ResampleSource.RATE)
        takeBpm = bpm
        takeBeats = count.beatsPerBar
        _unwritten.value = null
        _ui.value = PlayedTakeUi.Done(bars)
        AppLog.add("Pad Live : prise de $bars mesures à ${"%.1f".format(bpm)} BPM")
    }

    /** Armed and nothing heard yet, or the take thrown away: back to ready. */
    fun cancel() {
        job?.cancel()
        job = null
        val h = handle.getAndSet(0L)
        if (h != 0L) vm.viewModelScope.launch(NonCancellable + Dispatchers.IO) { source.finish(h) }
        take = null
        _ui.value = PlayedTakeUi.Ready
        hintDone()
    }

    /**
     * The project closes ([RhythmViewModel.onCleared]): a take armed or recording is ended and its
     * engine buffer (up to ~23 MB, native) freed away from the screen's scope, which is gone. One already recorded is kept ([KeptTake]).
     */
    fun release() {
        job?.cancel()
        job = null
        val h = handle.getAndSet(0L)
        if (h != 0L) ClosingSaves.launch { source.finish(h) }
        // T18-01: the take waiting for its place, or cut on its way there, waits for this project to open again.
        val bars = (_ui.value as? PlayedTakeUi.Done)?.bars
        val waiting = take?.let { pcm -> bars?.let { KeptTake(vm.projectId, pcm, it, takeBpm, takeBeats, cut = _unwritten.value != null) } }
        (waiting ?: placing?.takeIf { it.name !in namesUsed() }?.take)?.let(KeptTake::keep)
        take = null
        placing = null
    }

    /** The first empty pad of the page shown (else of any page), or null: every pad is taken. */
    fun emptyPad(): Int? {
        val p = vm.project.value
        val page = p.padLive.shownPage
        val shown = (0 until PadLive.PAGE_SIZE).map { PadLive.pad(page, it) }
        val all = shown + (0 until LivePads.ALL)
        // T17-87: a page whose pack is still to come plays at the first touch: its pads are not « vides », they come last.
        val reserved = reservedPages(p)
        return all.firstOrNull { p.live.at(it) == null && it / PadLive.PAGE_SIZE !in reserved } ?: all.firstOrNull { p.live.at(it) == null }
    }

    /** C18-live-85: a name no pad, brick, take or audio track has. */
    private fun takeName(): String {
        val names = namesUsed()
        return (1..999).map { tr("Ma prise %d", it) }.first { it !in names }
    }

    private fun namesUsed(): Set<String> {
        val p = vm.project.value
        val names = HashSet<String>()
        p.live.all.mapNotNullTo(names) { it?.name }
        for (t in p.audioTracks) {
            names += t.name
            t.mapTakes { c -> names += c.name; c }
        }
        return names
    }

    /** Gives the take [pcm] of [bars] bars back when it could not be placed, unless another one took its place, and says why. */
    private fun keeper(pcm: Pcm, bars: Int, here: Boolean): (String) -> Unit {
        val bpm = takeBpm
        val beats = takeBeats
        return { why ->
            placing = null
            if (take == null && _ui.value == PlayedTakeUi.Ready) {
                take = pcm
                takeBpm = bpm
                takeBeats = beats
                _unwritten.value = why
                _ui.value = PlayedTakeUi.Done(bars)
                say(why, here)
            } else {
                say(tr("Le fichier n'a pas pu être créé."), here)
            }
        }
    }

    /**
     * The take on pad [pad] (null: [emptyPad]), a loop of its bars that follows the tempo from now
     * on: one undo step. False: no empty pad (the take waits).
     */
    fun placeOnPad(pad: Int? = null): Boolean {
        val pcm = take ?: return false
        val target = pad ?: emptyPad()
        if (target == null || vm.project.value.live.at(target) != null) {
            _message.value = tr("Aucun pad vide : vide un pad, ou mets la prise dans une brique.")
            return false
        }
        val bars = (_ui.value as? PlayedTakeUi.Done)?.bars ?: return false
        val name = takeName()
        val bpm = takeBpm
        val beats = (bars * takeBeats).coerceIn(1, LivePads.MAX_BEATS)
        val here = vm.padLive.shown
        val back = keeper(pcm, bars, here)
        placing = Placing(KeptTake(vm.projectId, pcm, bars, bpm, takeBeats, cut = true), name)
        take = null
        _ui.value = PlayedTakeUi.Ready
        vm.viewModelScope.launch {
            // C18-live-75: a full phone cannot write it: said, and the take waits again.
            val (sample, prepared) = try {
                withContext(Dispatchers.IO) { vm.padSamples.add(pcm, name) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                AppLog.add("Pad Live : prise non écrite (${e.message ?: e.javaClass.simpleName})")
                back(if (e is IOException) unwrittenWords() else tr("Le fichier n'a pas pu être créé."))
                return@launch
            } catch (e: OutOfMemoryError) {
                back(tr("Pas assez de mémoire pour enregistrer : ferme d'autres applis et réessaie."))
                return@launch
            }
            vm.padSamples.register(prepared)
            vm.session.edit { q -> q.copy(live = q.live.withAt(target, LiveClip(sample.file, name, beats, oneShot = false, bpm = bpm).sanitized())) }
            placing = null
            vm.pushLive()
            val said = tr("Ta prise est sur le pad %1\$s%2\$d.", PadLive.PAGE_NAMES[PadLive.pageOf(target)], target % PadLive.PAGE_SIZE + 1)
            say(said, here)
            AppLog.add("Pad Live : prise sur le pad $target ($bars mesures)")
            // LP-40: undone (or emptied), the take is on no pad: its word goes with it.
            vm.project.first { it.live.at(target)?.file != sample.file }
            unsay(said)
        }
        return true
    }

    /** The take in a brick of the Live grid (the scene shown, on a free audio track): one undo step. */
    fun placeInBrick(): Boolean {
        val pcm = take ?: return false
        val bars = (_ui.value as? PlayedTakeUi.Done)?.bars ?: return false
        val p = vm.project.value
        val name = takeName()
        val before = p.audioTracks.mapNotNull { it.clip?.file }.toSet()
        // C18-live-95: its bars as they were played, 3, 5 or 7 of them too (in bars of the song now).
        val beats = bars * takeBeats
        val whole = (beats / p.beatsPerBar).takeIf { beats % p.beatsPerBar == 0 }
        if (!vm.placeInCell(com.pocketstudio.model.SongPart.audio(-1), p.scene, pcm, name, known = takeBpm, bars = whole)) {
            // C18-live-74: another sound is being made: said, the take waits.
            if (vm.sampleTask.value.let { it is SampleTask.Busy || it is SampleTask.Recording }) {
                _message.value = tr("Un autre son se prépare : attends qu'il finisse, ta prise est toujours là.")
            }
            return false
        }
        val here = vm.padLive.shown
        val back = keeper(pcm, bars, here)
        placing = Placing(KeptTake(vm.projectId, pcm, bars, takeBpm, takeBeats, cut = true), name)
        take = null
        _ui.value = PlayedTakeUi.Ready
        val said = tr("Ta prise est dans une brique du Live (Plus › Briques).")
        // C18-live-74: said once it is there, never before (every brick may be taken).
        vm.viewModelScope.launch {
            val ended = vm.sampleTask.first { it !is SampleTask.Busy }
            if (ended is SampleTask.Failed) {
                // C18-live-75: in no brick: the take waits again. A full phone in our words, another reason (no track left) as it is.
                vm.dismissSampleError()
                val full = ended.message == tr("Le son n'a pas pu être rangé sur le téléphone : il manque peut-être de la place.")
                back(if (full) unwrittenWords() else ended.message)
                return@launch
            }
            val file = vm.project.value.audioTracks.mapNotNull { it.clip }.firstOrNull { it.name == name && it.file !in before }?.file
                ?: return@launch back(unwrittenWords())
            placing = null
            say(said, here)
            // LP-40-SUITE: undone (or emptied), the take is in no brick: its word goes with it.
            combine(vm.project, _message, vm._notice) { q, shown, notice -> (shown != said && notice != said) || q.audioTracks.none { it.clip != null && it.clip?.file == file } }.first { it }
            unsay(said)
        }
        return true
    }

    /** Tests: the take waiting for its place. */
    internal val takeForTest: Pcm? get() = take

    companion object {
        /** A take lasts at most this many bars, and this many seconds. */
        const val MAX_BARS = 16
        const val MAX_SECONDS = 60
        private const val POLL_MS = 40L
        /** A bar line this close is reached: a few frames of rounding, never a hole one can hear. */
        private const val SLACK_SECONDS = 0.005
        /** The same when the tempo moved during the take (read every [POLL_MS]), in bars. */
        private const val MOVED_SLACK_BARS = 0.1
        /** V1-098: the limit is said this long before the take reaches it (a bar at least). */
        private const val LIMIT_NOTICE_SECONDS = 8.0
    }
}

/**
 * T18-01 (V2-136, and Pad Live left while a take is being placed): a take [PlayedTake] had, in no pad and no brick yet, when
 * its [project] was closed. Found again when that project opens, as long as the app runs: one take at most, the last one (its
 * sound takes up to ~23 MB), in no file. Main thread only. [cut]: it was being placed, or could not be.
 */
internal class KeptTake(val project: String, val pcm: Pcm, val bars: Int, val bpm: Double, val beats: Int, val cut: Boolean) {
    companion object {
        private var kept: KeptTake? = null

        fun keep(take: KeptTake) {
            kept = take
        }

        /** The take of [project], once: it is the new page's from now on. */
        fun again(project: String): KeptTake? = kept?.takeIf { it.project == project }?.also { kept = null }
    }
}

/** C18-live-75: the phone could not write the take. */
internal fun unwrittenWords(): String = tr("Ta prise est gardée, mais pas encore écrite : libère de la place sur l'appareil, puis réessaie.")
