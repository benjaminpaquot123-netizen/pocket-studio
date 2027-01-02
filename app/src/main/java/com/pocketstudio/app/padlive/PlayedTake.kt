package com.pocketstudio.app.padlive

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.keepPadsAtClose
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
import java.io.File
import java.io.IOException
import java.util.Properties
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
    /** The take recorded, waiting for its place, with the tempo it was played at. */
    private var take: KeptTake? = null

    /** S-05-2: takes in no pad and no brick while another one is armed, recording or waiting: each comes back in turn. */
    private val others = ArrayDeque<KeptTake>()

    /** The takes placed or thrown away on this page: one still being read from the phone is not shown again. */
    private val over = HashSet<String>()

    /** T18-01: a take on its way to a pad ([pad]) or a brick: in none yet, no longer waiting. Kept until it is there. */
    private class Placing(val take: KeptTake, val name: String, val pad: Int?)
    /** S-t1801-2: more than one when the phone writes slower than the player places. */
    private val placings = ArrayList<Placing>()

    /** S-t1801-1: where the takes of this project wait on the phone. */
    private val folder get() = File(vm.store.folder(vm.projectId), KeptTake.FOLDER)

    init {
        // The take left behind when this project was closed waits again.
        others += KeptTake.again(vm.projectId)
        nextWaiting()
        // S-t1801-1: the phone ended the app meanwhile, or the take was still running when its project closed.
        // Dispatchers.Main: never in the middle of the opening, however fast the phone answers.
        if (KeptTake.ending(vm.projectId) || folder.isDirectory) vm.viewModelScope.launch(Dispatchers.Main) {
            val written = withContext(Dispatchers.IO) {
                ClosingSaves.awaitIdleBlocking(10_000)
                KeptTake.read(folder, vm.projectId)
            }
            // Those in memory are taken here, where nothing can cut in: one the phone could not write is nowhere else.
            val found = KeptTake.again(vm.projectId) + written
            val here = (others + listOfNotNull(take) + placings.map { it.take }).mapTo(HashSet(over)) { it.id }
            val names = namesUsed()
            for (k in found.filter { here.add(it.id) }) if (k.name != null && k.name in names) forget(k) else others += k
            nextWaiting()
        }
        // S-n10-7: what the project just closed ended with it.
        val sounds = vm.project.value.audioTracks.flatMapTo(HashSet()) { t -> (listOfNotNull(t.clip) + t.otherTakes).map { it.file } }
        KeptTake.lastWord(vm.projectId, sounds, vm.store.folder(vm.projectId))?.let { said -> vm._notice.value = listOfNotNull(vm._notice.value, said).joinToString("\n\n") }
    }

    /** [k] waits for its place, as its sheet shows it. */
    private fun waits(k: KeptTake) {
        take = k
        _unwritten.value = if (k.cut) k.why ?: tr("Elle n'est encore nulle part : sans place, elle est perdue.") else null
        _ui.value = PlayedTakeUi.Done(k.bars)
    }

    /** Nothing armed and nothing waiting: a take set aside is asked about again. */
    private fun nextWaiting() {
        if (take == null && _ui.value == PlayedTakeUi.Ready) others.removeFirstOrNull()?.let(::waits)
    }

    /** S-t1801-1: [k] written on the phone, away from the screen. */
    private fun write(k: KeptTake) {
        val dir = folder
        ClosingSaves.launch { k.write(dir) }
    }

    /** [k] placed, thrown away or replaced: it does not come back. Placed ([saved]), only once the project that holds it is written. */
    private fun forget(k: KeptTake, saved: Boolean = false) {
        val dir = folder
        if (!saved) k.gone = true
        over += k.id
        ClosingSaves.launch { if (!saved || vm.session.flush()) k.erase(dir) }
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

    /** V1-098: the limit was said for this take: the bars said, and what a bar lasted then (S-05-3). */
    private var limitSaid: Pair<Int, Double>? = null

    /** V1-098: the take is about to reach what it can hold: the player hears it before the stop. */
    private fun sayLimit() {
        val barSeconds = count.barSeconds
        // S-05-3: the engine stops at the seconds asked, a second more than the bars need: a whole bar may fit in it.
        val left = minOf((count.maxBars - count.bars) * barSeconds, armedSeconds - count.seconds)
        val said = limitSaid
        // Said once, and again when the tempo moved since: the bars said would be wrong.
        if (if (said == null) left > maxOf(LIMIT_NOTICE_SECONDS, barSeconds) else said.second == barSeconds) return
        val bars = floor(count.bars + left / barSeconds + SLACK_SECONDS / barSeconds).toInt().coerceIn(1, count.maxBars)
        limitSaid = bars to barSeconds
        if (said?.first == bars) return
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
        count = newCount()
        limitSaid = null
        val seconds = ceil(minOf(MAX_SECONDS.toDouble(), count.maxBars * count.barSeconds)).toInt() + 1
        armedSeconds = seconds
        armedBar = count.barSeconds
        val h = source.start(seconds)
        if (h == 0L) {
            _message.value = tr("Pas assez de mémoire pour enregistrer : ferme d'autres applis et réessaie.")
            return
        }
        // The take waiting is replaced, once the new one can be recorded.
        take?.let { forget(it) }
        take = null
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
        val k = keptOf(vm.projectId, count, data, vm.project.value.tempoBpm)
        if (k == null) {
            _ui.value = PlayedTakeUi.Ready
            _message.value = tr("Trop court : joue au moins une mesure.")
            nextWaiting()
            return
        }
        waits(k)
        write(k)
        val (bars, bpm) = k.bars to k.bpm
        AppLog.add("Pad Live : prise de $bars mesures à ${"%.1f".format(bpm)} BPM")
    }

    /** The whole bars of [data] as a take of [project] ([bpm]: the tempo at its end); null: not one bar. */
    private fun keptOf(project: String, count: BarCount, data: FloatArray, bpm: Double): KeptTake? {
        count.heard(data.size / 2L, bpm)
        // Whole bars only: a bar begun and not finished would leave a hole in the loop (C18-live-78).
        val bars = count.wholeBars()
        if (bars < 1) return null
        // Ended by the buffer's size, it stops anywhere: cut on the last bar line.
        val frames = count.frameOf(bars)
        return KeptTake(project, Pcm(data.copyOf(frames * 2), 2, ResampleSource.RATE), bars, count.tempoFor(bars, frames), count.beatsPerBar)
    }

    /** Armed and nothing heard yet, or the take thrown away: back to ready. */
    fun cancel() {
        job?.cancel()
        job = null
        val h = handle.getAndSet(0L)
        if (h != 0L) vm.viewModelScope.launch(NonCancellable + Dispatchers.IO) { source.finish(h) }
        take?.let { forget(it) }
        take = null
        _ui.value = PlayedTakeUi.Ready
        hintDone()
        nextWaiting()
    }

    /**
     * The project closes ([RhythmViewModel.onCleared]): a take armed or recording is ended and its engine buffer (up to
     * ~23 MB, native) freed away from the screen's scope, which is gone. Its whole bars, and a take already recorded, are
     * kept ([KeptTake]); what ended is said on the next project opened (S-n10-7).
     */
    fun release() {
        job?.cancel()
        job = null
        val project = vm.projectId
        val dir = folder
        val h = handle.getAndSet(0L)
        val at = count
        val bpm = vm.project.value.tempoBpm
        val recording = _ui.value is PlayedTakeUi.Recording || _ui.value == PlayedTakeUi.Ending
        // T18-01: the take waiting for its place, or cut on its way there, waits for this project to open again.
        val names = namesUsed()
        val left = listOfNotNull(take) + placings.filter { it.name !in names }.map { it.take } + others
        left.forEach { KeptTake.keep(it); write(it) }
        KeptTake.closed(project, com.pocketstudio.model.DefaultNames.shown(vm.project.value.name), wordAtClose(h != 0L && recording, at.wholeBars() >= 1, left.isNotEmpty()))
        vm.keepPadsAtClose()
        if (h != 0L) {
            KeptTake.end(project)
            ClosingSaves.launch {
                try {
                    val data = source.finish(h)
                    // S-t1801-1: closed in the middle of the take, its whole bars wait for this project.
                    if (recording && data != null) keptOf(project, at, data, bpm)?.let { KeptTake.keep(it); it.write(dir) }
                } finally {
                    KeptTake.ended(project)
                }
            }
        }
        take = null
        placings.clear()
        others.clear()
    }

    /** S-n10-7: what ends with the project (%s: its name), null when nothing was running; [ClosedWord.elsewhere]: nothing to say in the project itself. */
    private fun wordAtClose(recording: Boolean, bar: Boolean, left: Boolean): ClosedWord? {
        val challenge = vm.padLive.challenge.ui.value
        val perf = vm.take.value
        return when {
            recording && bar -> ClosedWord(tr("Ta prise s'est arrêtée avec le projet « %s » : elle t'y attend dans Pad Live."))
            recording -> ClosedWord(tr("Ta prise s'est arrêtée avec le projet « %s » : trop courte, elle n'est pas gardée."))
            _ui.value == PlayedTakeUi.Armed || perf is com.pocketstudio.app.live.TakeUi.Armed -> ClosedWord(tr("La prise qui attendait s'est arrêtée avec le projet « %s »."))
            challenge is ChallengeUi.Listening || challenge is ChallengeUi.YourTurn -> ClosedWord(tr("Ton défi s'est arrêté avec le projet « %s »."))
            // Opened again, its project says itself that the take is in the song.
            perf is com.pocketstudio.app.live.TakeUi.Recording -> ClosedWord(tr("Ta perf s'est arrêtée avec le projet « %s » : elle y est gardée."), elsewhere = true)
            left -> ClosedWord(tr("Ta prise n'est pas perdue : elle t'attend dans Pad Live, projet « %s »."), elsewhere = true)
            else -> null
        }
    }

    /**
     * S-50-8: « Écouter » ([listen]) stops the song, and with it a take ● REC had armed: said here (the one « Enregistrer
     * ce que je joue » armed says so itself, [endNow]).
     */
    internal fun sayingArmedOff(listen: () -> Unit) {
        val armed = vm.take.value is com.pocketstudio.app.live.TakeUi.Armed
        listen()
        if (armed && vm.take.value !is com.pocketstudio.app.live.TakeUi.Armed) _message.value = tr("La prise qui attendait est annulée : retouche ● REC pour la relancer.")
    }

    /** The first empty pad of the page shown (else of any page), or null: every pad is taken. */
    fun emptyPad(): Int? {
        val p = vm.project.value
        val page = p.padLive.shownPage
        val shown = (0 until PadLive.PAGE_SIZE).map { PadLive.pad(page, it) }
        val all = shown + (0 until LivePads.ALL)
        // T17-87: a page whose pack is still to come plays at the first touch: its pads are not « vides », they come last.
        val reserved = reservedPages(p)
        // S-t1801-2: a pad another take is on its way to is no longer free.
        val free = all.filter { p.live.at(it) == null && !awaited(it) }
        return free.firstOrNull { it / PadLive.PAGE_SIZE !in reserved } ?: free.firstOrNull()
    }

    /** A take is on its way to [pad]. */
    private fun awaited(pad: Int) = placings.any { it.pad == pad }

    /** C18-live-85: a name no pad, brick, take or audio track has, nor a take on its way there. */
    private fun takeName(): String {
        val names = namesUsed() + placings.map { it.name }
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

    /**
     * Gives the take [k] back when it could not be placed, and says why. S-05-2: another one armed or waiting since, it
     * comes back after that one.
     */
    private fun keeper(k: KeptTake, here: Boolean): (String) -> Unit = { why ->
        placings.removeAll { it.take === k }
        k.name = null
        k.cut = true
        k.why = why
        write(k)
        others.addFirst(k)
        nextWaiting()
        say(why, here)
    }

    /** [k] goes to pad [pad] (null: a brick) under [name]: closed on the way, it waits again unless the project has that name. */
    private fun leaves(k: KeptTake, name: String, pad: Int? = null) {
        k.cut = true
        k.why = null
        k.name = name
        placings += Placing(k, name, pad)
        take = null
        _ui.value = PlayedTakeUi.Ready
        write(k)
    }

    /** [k] is on its pad or in its brick. */
    private fun placed(k: KeptTake) {
        placings.removeAll { it.take === k }
        forget(k, saved = true)
        nextWaiting()
    }

    /**
     * The take on pad [pad] (null: [emptyPad]), a loop of its bars that follows the tempo from now
     * on: one undo step. False: no empty pad (the take waits).
     */
    fun placeOnPad(pad: Int? = null): Boolean {
        val k = take ?: return false
        val pcm = k.pcm
        val target = pad ?: emptyPad()
        if (target == null || awaited(target) || vm.project.value.live.at(target) != null) {
            _message.value = tr("Aucun pad vide : vide un pad, ou mets la prise dans une brique.")
            return false
        }
        val bars = (_ui.value as? PlayedTakeUi.Done)?.bars ?: return false
        val name = takeName()
        val bpm = k.bpm
        val beats = (bars * k.beats).coerceIn(1, LivePads.MAX_BEATS)
        val here = vm.padLive.shown
        val back = keeper(k, here)
        leaves(k, name, target)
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
            // S-t1801-2: a pad filled meanwhile (another sound put there) is not covered: the take goes to the next empty one.
            val on = target.takeIf { vm.project.value.live.at(it) == null } ?: emptyPad()
            if (on == null) {
                prepared.native?.close()
                back(tr("Aucun pad vide : vide un pad, ou mets la prise dans une brique."))
                return@launch
            }
            vm.padSamples.register(prepared)
            val clip = LiveClip(sample.file, name, beats, oneShot = false, bpm = bpm).sanitized()
            TakePut.clip = clip
            vm.session.edit { q -> q.copy(live = q.live.withAt(on, clip)) }
            placed(k)
            vm.pushLive()
            val said = tr("Ta prise est sur le pad %1\$s%2\$d.", PadLive.PAGE_NAMES[PadLive.pageOf(on)], on % PadLive.PAGE_SIZE + 1)
            say(said, here)
            AppLog.add("Pad Live : prise sur le pad $on ($bars mesures)")
            // LP-40: undone (or emptied), the take is on no pad: its word goes with it.
            vm.project.first { it.live.at(on)?.file != sample.file }
            unsay(said)
        }
        return true
    }

    /** The take in a brick of the Live grid (the scene shown, on a free audio track): one undo step. */
    fun placeInBrick(): Boolean {
        val k = take ?: return false
        val pcm = k.pcm
        val bars = (_ui.value as? PlayedTakeUi.Done)?.bars ?: return false
        val p = vm.project.value
        val name = takeName()
        val before = p.audioTracks.mapNotNull { it.clip?.file }.toSet()
        // C18-live-95: its bars as they were played, 3, 5 or 7 of them too (in bars of the song now).
        val beats = bars * k.beats
        val whole = (beats / p.beatsPerBar).takeIf { beats % p.beatsPerBar == 0 }
        if (!vm.placeInCell(com.pocketstudio.model.SongPart.audio(-1), p.scene, pcm, name, known = k.bpm, bars = whole)) {
            // C18-live-74: another sound is being made: said, the take waits.
            if (vm.sampleTask.value.let { it is SampleTask.Busy || it is SampleTask.Recording }) {
                _message.value = tr("Un autre son se prépare : attends qu'il finisse, ta prise est toujours là.")
            }
            return false
        }
        val here = vm.padLive.shown
        val back = keeper(k, here)
        leaves(k, name)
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
            placed(k)
            say(said, here)
            // LP-40-SUITE: undone (or emptied), the take is in no brick: its word goes with it.
            combine(vm.project, _message, vm._notice) { q, shown, notice -> (shown != said && notice != said) || q.audioTracks.none { it.clip != null && it.clip?.file == file } }.first { it }
            unsay(said)
        }
        return true
    }

    /** Tests: the take waiting for its place. */
    internal val takeForTest: Pcm? get() = take?.pcm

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

/** What a project closed has to say on the next one ([PlayedTake.release]); [elsewhere]: not when it is that same project. */
internal class ClosedWord(val words: String, val elsewhere: Boolean = false)

/**
 * T18-01 (V2-136, and Pad Live left while a take is being placed): a take [PlayedTake] had, in no pad and no brick yet, when
 * its [project] was closed. S-t1801-1: it is written on the phone too, in its project's own folder, so it is found again
 * when that project opens after the app was closed, whatever was recorded in another one. [cut]: it was being placed (under
 * [name], as long as it is on its way), or could not be ([why]).
 */
internal class KeptTake(
    val project: String, val pcm: Pcm, val bars: Int, val bpm: Double, val beats: Int, @Volatile var cut: Boolean = false,
    @Volatile var name: String? = null, val id: String = java.util.UUID.randomUUID().toString(),
) {
    @Volatile var why: String? = null
    /** Placed, thrown away or replaced: no file of it is written any more. */
    @Volatile var gone = false
    @Volatile private var onPhone = false

    /** Off the main thread. The sound once, then what it is, written last: a take cut in between is not read. */
    fun write(dir: File) = synchronized(files) {
        // The project itself is gone (thrown away meanwhile): never made again.
        if (gone || dir.parentFile?.isDirectory != true) return
        try {
            dir.mkdirs()
            if (!onPhone) FloatWav.write(File(dir, "$id.wav"), pcm)
            val about = Properties().apply {
                setProperty("bars", "$bars"); setProperty("bpm", "$bpm"); setProperty("beats", "$beats"); setProperty("cut", "$cut")
                name?.let { setProperty("name", it) }
            }
            val part = File(dir, "$id.part")
            part.outputStream().use { about.store(it, null); it.fd.sync() }
            if (!part.renameTo(File(dir, "$id$ABOUT"))) throw IOException("rename")
            onPhone = true
        } catch (e: IOException) {
            // A full phone: it stays in memory, as long as the app runs.
            AppLog.add("Pad Live : prise en attente non écrite (${e.message})")
            if (!onPhone) dir.listFiles { f -> f.name.startsWith(id) }?.forEach { it.delete() }
            Unit
        }
    }

    fun erase(dir: File): Unit = synchronized(files) {
        gone = true
        File(dir, "$id$ABOUT").delete()
        dir.listFiles { f -> f.name.startsWith(id) }?.forEach { it.delete() }
        dir.delete()  // only when empty: another take waits in it otherwise
    }

    companion object {
        /** In the project's folder, beside its sounds. */
        const val FOLDER = "take"

        /** The start of the marks of a closing, in the project's folder. */
        private const val MARK = "pads-closing-"
        private const val ABOUT = ".take"
        private val files = Any()

        /** [work] on [FOLDER] with no take written or erased meanwhile (the folder goes when it is empty); off the main thread. */
        fun <T> alone(work: () -> T): T = synchronized(files, work)

        /** By project, while the app runs. */
        private val kept = HashMap<String, List<KeptTake>>()
        /** The projects closed whose take is still being ended. */
        private val endings = HashMap<String, Int>()

        fun keep(take: KeptTake) = synchronized(kept) {
            // Up to ~23 MB each: the sound of another project, once on the phone, leaves the memory.
            for (other in kept.keys.filter { it != take.project }) {
                val rest = kept.getValue(other).filterNot { it.onPhone }
                if (rest.isEmpty()) kept.remove(other) else kept[other] = rest
            }
            kept[take.project] = kept[take.project].orEmpty() + take
        }

        /** The takes of [project], once: they are the new page's from now on. */
        fun again(project: String): List<KeptTake> = synchronized(kept) { kept.remove(project).orEmpty() }

        fun end(project: String) = synchronized(endings) { endings[project] = (endings[project] ?: 0) + 1 }
        fun ended(project: String) = synchronized(endings) { endings[project] = (endings[project] ?: 1) - 1 }
        fun ending(project: String): Boolean = synchronized(endings) { (endings[project] ?: 0) > 0 }

        /** The takes of [project] waiting in [dir], oldest first; off the main thread. */
        fun read(dir: File, project: String): List<KeptTake> = synchronized(files) {
            // In memory already: not a second time (up to ~23 MB each).
            val here = synchronized(kept) { kept[project].orEmpty().mapTo(HashSet()) { it.id + ABOUT } }
            dir.listFiles { f -> f.name.endsWith(ABOUT) && f.name !in here }.orEmpty().sortedBy { it.lastModified() }.mapNotNull { f ->
                try {
                    val about = Properties().apply { f.inputStream().use(::load) }
                    val id = f.name.removeSuffix(ABOUT)
                    KeptTake(
                        project, FloatWav.read(File(dir, "$id.wav")), about.getProperty("bars").toInt(), about.getProperty("bpm").toDouble(),
                        about.getProperty("beats").toInt(), about.getProperty("cut").toBoolean(), about.getProperty("name"), id,
                    ).also { it.onPhone = true }
                } catch (e: Exception) {
                    AppLog.add("Pad Live : prise en attente illisible (${e.message ?: e.javaClass.simpleName})")
                    null
                } catch (e: OutOfMemoryError) {
                    AppLog.add("Pad Live : prise en attente trop lourde pour la mémoire")
                    null
                }
            }
        }

        private var last: Triple<String, String, ClosedWord>? = null
        /** S-20-7: what projects closed still write, or could not. */
        private val closings = ArrayList<Closing>()

        /** The project [project], called [name], closed: [word] waits for the next one opened. Main thread, as [lastWord]. */
        @Synchronized
        fun closed(project: String, name: String, word: ClosedWord?) {
            last = word?.let { Triple(project, name, it) }
        }

        /**
         * S-20-7: the project closed still writes something: [here] is said when it is opened again, [elsewhere] on another
         * one opened first, after what [closed] had to say, unless it is [Closing.written] (or taken back) before. A mark
         * in the project's [folder] says it too: the app may be swept away before the end.
         */
        @Synchronized
        fun closing(project: String, folder: File, here: String, elsewhere: String): Closing =
            Closing(project, File(folder, MARK + System.nanoTime() + ".txt"), here, elsewhere).also {
                closings += it
                it.mark()
            }

        /** What [closing] has to say. */
        class Closing internal constructor(internal val project: String, internal val disk: File, internal var here: String, internal var elsewhere: String) {
            /** The sound it wrote: the project opened again must hold it (it may have been read just before). */
            internal var file: String? = null

            /** On the disk, as in memory; a project thrown away meanwhile is never made again. */
            internal fun mark() {
                if (disk.parentFile?.isDirectory != true) return
                try {
                    disk.writeText(file.orEmpty() + "\n" + here)
                } catch (e: java.io.IOException) {
                    AppLog.add("Pad Live : marque de fermeture non écrite (${e.message ?: e.javaClass.simpleName})")
                }
            }

            /** Nothing to say after all. */
            fun unsay(): Unit = synchronized(KeptTake) {
                closings -= this
                kept()
            }

            /** It is in the project, on the disk. */
            fun kept() {
                disk.delete()
            }

            /** [sound] is about to be in the project; false: a project was opened meanwhile, that heard it was not. */
            fun written(sound: String): Boolean = synchronized(KeptTake) {
                (this in closings).also {
                    if (it) {
                        file = sound
                        mark()
                    }
                }
            }

            /** It was not, after all, or [instead] is to be said, [there] on another project. */
            fun say(instead: String? = null, there: String? = instead): Unit = synchronized(KeptTake) {
                file = null
                if (instead != null) here = instead
                if (there != null) elsewhere = there
                if (this !in closings) closings += this
                mark()
            }
        }

        /** What the marks of [folder] say, left by an app swept away as the project closed; [sounds] tells those that ended well. */
        private fun marked(folder: File?, sounds: Set<String>): List<String> {
            val live = closings.mapTo(HashSet()) { it.disk.name }
            return folder?.listFiles { f -> f.name.startsWith(MARK) && f.name !in live }.orEmpty().sortedBy { it.name }.mapNotNull { f ->
                val lines = try {
                    f.readText().split("\n", limit = 2)
                } catch (e: java.io.IOException) {
                    AppLog.add("Pad Live : marque de fermeture illisible (${e.message ?: e.javaClass.simpleName})")
                    return@mapNotNull null
                }
                f.delete()
                // Cut short (the phone full, or swept away in the middle of it): its words are lost, not what they were about.
                val words = lines.getOrNull(1)?.takeIf { it.isNotBlank() } ?: tr("Les pads live de cette prise n'ont pas pu être écrits.")
                words.takeIf { lines[0] !in sounds }
            }
        }

        /** What the projects closed have to say on [project], once; [sounds]: those of its audio tracks; [folder]: its own. */
        @Synchronized
        fun lastWord(project: String, sounds: Set<String>, folder: File? = null): String? {
            val word = last?.takeIf { (from, _, word) -> from != project || !word.elsewhere }?.let { (_, name, word) -> word.words.format(name) }
            val lost = closings.filter { c -> c.file.let { it == null || (c.project == project && it !in sounds) } }
                .map {
                    it.disk.delete()
                    if (it.project == project) it.here else it.elsewhere
                } + marked(folder, sounds)
            last = null
            closings.clear()
            return (listOfNotNull(word) + lost.distinct()).takeIf { it.isNotEmpty() }?.joinToString(" ")
        }
    }
}

/** C18-live-75: the phone could not write the take. */
internal fun unwrittenWords(): String = tr("Ta prise est gardée, mais pas encore écrite : libère de la place sur l'appareil, puis réessaie.")

/** P-20: the last take put on a pad, as it was put: Pad Live opened again knows it from another change. Main thread only. */
internal object TakePut {
    var clip: LiveClip? = null

    fun on(pads: LivePads): Boolean = clip.let { c -> c != null && (0 until LivePads.ALL).any { pads.at(it) == c } }
}
