package com.pocketstudio.app.padlive

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.ClosingSaves
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.i18n.tr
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
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.ceil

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

    /** « Tout couper »: the same as the button when a take is armed or recording; nothing otherwise (never arms one). */
    fun endForCut() {
        if (_ui.value == PlayedTakeUi.Armed || _ui.value is PlayedTakeUi.Recording) press()
    }

    private fun framesPerBar(bpm: Double = vm.project.value.tempoBpm): Double =
        60.0 / bpm.coerceAtLeast(1.0) * vm.project.value.beatsPerBar * ResampleSource.RATE

    /** LP-45: the bars begun after [frames] (a bar just full is one bar, not two), as the take will say them. */
    private fun barsBegun(frames: Long): Int = ceil((frames - 1).coerceAtLeast(0) / framesPerBar()).toInt().coerceAtLeast(1)

    private fun arm() {
        take = null
        val seconds = ceil(minOf(MAX_SECONDS.toDouble(), MAX_BARS * framesPerBar() / ResampleSource.RATE)).toInt() + 1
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
                    1 -> if (_ui.value !is PlayedTakeUi.Ending) {
                        _ui.value = PlayedTakeUi.Recording(barsBegun(status[1]))
                        hintDone()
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
        val bpm = vm.project.value.tempoBpm
        // Freed even when the screen closes meanwhile (the buffer is native: nothing else would free it).
        val data = withContext(NonCancellable + Dispatchers.IO) { source.finish(h) } ?: FloatArray(0)
        val perBar = framesPerBar(bpm)
        val bars = Math.round(data.size / 2 / perBar).toInt().coerceAtMost(MAX_BARS)
        if (bars < 1) {
            _ui.value = PlayedTakeUi.Ready
            _message.value = tr("Trop court : joue au moins une mesure.")
            return
        }
        // Whole bars (ended by the buffer's size, it stops anywhere): cut on the last bar line.
        val frames = Math.round(bars * perBar).toInt().coerceAtMost(data.size / 2)
        take = Pcm(data.copyOf(frames * 2), 2, ResampleSource.RATE)
        takeBpm = bpm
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
     * engine buffer (up to ~23 MB, native) freed away from the screen's scope, which is gone.
     */
    fun release() {
        job?.cancel()
        job = null
        val h = handle.getAndSet(0L)
        if (h != 0L) ClosingSaves.launch { source.finish(h) }
        take = null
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

    private fun takeName(): String {
        val names = vm.project.value.live.all.mapNotNull { it?.name }.toSet()
        return (1..999).map { tr("Ma prise %d", it) }.first { it !in names }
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
        take = null
        _ui.value = PlayedTakeUi.Ready
        vm.viewModelScope.launch {
            val (sample, prepared) = withContext(Dispatchers.IO) { vm.padSamples.add(pcm, name) }
            vm.padSamples.register(prepared)
            val beats = (bars * vm.project.value.beatsPerBar).coerceIn(1, LivePads.MAX_BEATS)
            vm.session.edit { q -> q.copy(live = q.live.withAt(target, LiveClip(sample.file, name, beats, oneShot = false, bpm = bpm).sanitized())) }
            vm.pushLive()
            _message.value = tr("Ta prise est sur le pad %1\$s%2\$d.", PadLive.PAGE_NAMES[PadLive.pageOf(target)], target % PadLive.PAGE_SIZE + 1)
            AppLog.add("Pad Live : prise sur le pad $target ($bars mesures)")
            // LP-40: undone (or emptied), the take is on no pad: its word goes with it.
            val said = _message.value
            vm.project.first { it.live.at(target)?.file != sample.file }
            _message.compareAndSet(said, null)
        }
        return true
    }

    /** The take in a brick of the Live grid (the scene shown, on a free audio track): one undo step. */
    fun placeInBrick(): Boolean {
        val pcm = take ?: return false
        val p = vm.project.value
        val name = takeName()
        val before = p.audioTracks.mapNotNull { it.clip?.file }.toSet()
        if (!vm.placeInCell(com.pocketstudio.model.SongPart.audio(-1), p.scene, pcm, name, known = takeBpm)) return false
        take = null
        _ui.value = PlayedTakeUi.Ready
        val said = tr("Ta prise est dans une brique du Live (Plus › Briques).")
        _message.value = said
        // LP-40-SUITE: undone (or emptied, or never placed), the take is in no brick: its word goes with it.
        vm.viewModelScope.launch {
            vm.sampleTask.first { it !is com.pocketstudio.app.rhythm.SampleTask.Busy }
            val file = vm.project.value.audioTracks.mapNotNull { it.clip }.firstOrNull { it.name == name && it.file !in before }?.file
            combine(vm.project, _message) { q, shown -> shown != said || q.audioTracks.none { it.clip != null && it.clip?.file == file } }.first { it }
            _message.compareAndSet(said, null)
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
    }
}
