package com.pocketstudio.app.padlive

import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.followClockTempoBody
import com.pocketstudio.app.session.livePadColor
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadChallenge
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadMode
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.TrackColors
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Pad Live's challenge (« refais ce rythme », lot B3), as its panel shows it. */
sealed interface ChallengeUi {
    /** Closed: the effects are there instead. */
    data object Off : ChallengeUi
    /** No « coup » pad on any page to play a rhythm on. */
    data object NoShots : ChallengeUi
    /** LP-26: the pads are being made (the « Live » set, a pack): the challenge comes once they are there. */
    data object Preparing : ChallengeUi
    /** Ready: « Écouter » plays the rhythm. */
    data class Ready(val c: PadChallenge.Challenge) : ChallengeUi
    /** The rhythm plays: hit [at] sounds now (-1: between two). */
    data class Listening(val c: PadChallenge.Challenge, val at: Int) : ChallengeUi
    /** The player plays it back: [taps] touches so far. */
    data class YourTurn(val c: PadChallenge.Challenge, val taps: Int) : ChallengeUi
    /** Played back: how it went. */
    data class Done(val c: PadChallenge.Challenge, val result: PadChallenge.Result) : ChallengeUi
}

/** The challenge the panel shows (null: closed or none on the page). */
internal val ChallengeUi.shown: PadChallenge.Challenge?
    get() = when (this) {
        is ChallengeUi.Ready -> c
        is ChallengeUi.Listening -> c
        is ChallengeUi.YourTurn -> c
        is ChallengeUi.Done -> c
        else -> null
    }

/**
 * The colours of [page]'s pads, keyed by pad: the sound's own ([livePadColor]: a piece keeps the colour of the workshop, as
 * on « Gros pads », C18-live-65). While [c] is open on that page, each pad its rhythm hits has a colour no other pad of the
 * page shows, so a dot names its pad (T5-DEFI-COULEURS); the pads and the dots both take them.
 */
internal fun padColors(pads: com.pocketstudio.model.LivePads, page: Int, c: PadChallenge.Challenge?): Map<Int, Color> {
    val first = PadLive.pad(page, 0)
    val clips = (first until first + PadLive.PAGE_SIZE).mapNotNull { pad -> pads.at(pad)?.let { pad to it } }.toMap()
    val out = clips.mapValuesTo(LinkedHashMap()) { (pad, clip) -> livePadColor(clip, pad - first) }
    val marked = c?.hits.orEmpty().map { it.pad }.filter { it in clips }.toSet()
    val used = out.filterKeys { it !in marked }.values.toMutableSet()
    // The pieces first: of two marked pads that look alike, the piece keeps its colour.
    for (pad in marked.sortedWith(compareBy({ clips.getValue(it).color <= 0 }, { it }))) {
        val own = out.getValue(pad)
        val pick = if (own !in used) own else MARK_COLORS.firstOrNull { it !in used } ?: own
        out[pad] = pick
        used += pick
    }
    return out
}

/** Where a marked pad that looks like another finds its colour: the tracks', then other hues. */
private val MARK_COLORS: List<Color> = TrackColors + (0 until 24).map { Color.hsv(it * 15f + 7f, 0.55f, 0.95f) }

/**
 * The challenges' logic, held by [PadLiveController.challenge]: the rhythm of the level to play
 * made on the « coup » pads of the page shown, its example rendered from the pads' own sounds (as
 * the engine plays them) and played once, the touches timed, then scored ([PadChallenge.score]) and
 * the best stars kept with the project (not an edit: never undone). Nothing here keeps time for
 * the music: the example is one sound, rendered beforehand, and the touches only need their gaps.
 */
class ChallengeController(private val vm: RhythmViewModel) {
    private val _ui = MutableStateFlow<ChallengeUi>(ChallengeUi.Off)
    val ui: StateFlow<ChallengeUi> = _ui.asStateFlow()

    /** Plays the example (the engine's preview, set by the route; the bench gives its own). */
    var player: GuideListenPlayer? = null

    /** The clock the touches are timed on (milliseconds). */
    internal var now: () -> Long = { SystemClock.uptimeMillis() }

    /** Tests: the example's sound (no pad sounds on disk there). */
    internal var exampleForTest: ((PadChallenge.Challenge) -> Pcm?)? = null

    private val taps = ArrayList<PadChallenge.Tap>()
    private var job: Job? = null

    /** While the example plays: whether its last hit has been heard (null: no example playing). */
    private var exampleHeard: (() -> Boolean)? = null

    /** When the last try was scored ([now]'s clock), for [justScored]. */
    private var scoredAt = Long.MIN_VALUE

    /**
     * Audit ultra round 3, zone 1, n° 5 (seats A a 9, F a 41): the last hit scores the try at once, and the finger's next
     * touch landed on what came under it (« Défi suivant », the level list's 5): the result was never seen. For a moment
     * after the score, the panel's buttons wait.
     */
    fun justScored(): Boolean = _ui.value is ChallengeUi.Done && now() - scoredAt < SCORE_SHOWN_MS

    /** « Défi »: the panel opens on the next challenge to win (or [level]). */
    fun open(level: Int? = null) {
        if (level != null && justScored()) return
        stopExample()
        taps.clear()
        // LP-26: the challenge opens on the page whose « coup » pads it uses (the page shown first), never on an empty one.
        val shown = vm.project.value.padLive.shownPage
        val page = (listOf(shown) + (0 until PadLive.PAGES).filter { it != shown })
            .firstOrNull { PadChallenge.shotsOf(vm.project.value.live, it).isNotEmpty() }
        if (page != null && page != shown) vm.padLive.setPage(page)
        val p = vm.project.value
        val c = page?.let { PadChallenge.make(level ?: p.padLive.nextChallenge, PadChallenge.shotsOf(p.live, it), p.tempoBpm) }
        waitingLevel = level
        _ui.value = when {
            c != null -> ChallengeUi.Ready(c)
            vm.liveStarting.value || vm.padLive.busy.value != null -> ChallengeUi.Preparing
            else -> ChallengeUi.NoShots
        }
        if (c != null) waitingLevel = null
        waiting?.cancel()
        waiting = if (_ui.value == ChallengeUi.Preparing) waitForPads() else null
        AppLog.add(if (c == null) "Défi : aucun pad « coup » (${_ui.value})" else "Défi ${c.level} prêt")
    }

    /** The level asked while the pads were being made ([ChallengeUi.Preparing]). */
    private var waitingLevel: Int? = null
    private var waiting: Job? = null

    /** L-R3: the kit or the pack ended (failed too, no pad came to ask again): asked once more, « Les pads du défi arrivent… » ends. */
    private fun waitForPads(): Job = vm.viewModelScope.launch {
        combine(vm.liveStarting, vm.padLive.busy) { starting, busy -> starting || busy != null }.first { !it }
        waiting = null
        refresh()
    }

    /** Audit ultra round 1, n° 9: « il faut des pads coup » stayed after a pack brought them: asked again as the pads change. */
    fun refresh() {
        val now = _ui.value
        if (now == ChallengeUi.NoShots || now == ChallengeUi.Preparing) open(waitingLevel)
        // C18-live-52: a pad of the rhythm emptied (or no hit any more) could never be played: the try had no end. Made
        // again on the pads left, or the panel says which pads it needs. A score shown stays.
        else if (now !is ChallengeUi.Done) current()?.takeIf { c -> c.hits.any { !isHit(it.pad) } }?.let { open(it.level) }
    }

    private fun isHit(pad: Int): Boolean = vm.project.value.live.at(pad)?.let { PadLive.modeOf(it) == PadMode.SHOT } == true

    fun close() {
        waiting?.cancel()
        waiting = null
        stopExample()
        taps.clear()
        _ui.value = ChallengeUi.Off
        giveTempoBack()
    }

    /** T18-13, V2-093: the song's tempo before the challenge's − / + (null: they were not touched), and the one they left. */
    private var tempoBefore: Double? = null
    private var tempoSet = 0.0

    /** The challenge's − / +: the tempo of the try, never a step of « Annuler »: the song has its own back ([giveTempoBack]). */
    internal fun tempoBy(delta: Int) {
        val now = vm.project.value.tempoBpm
        if (tempoBefore == null || now != tempoSet) tempoBefore = now
        vm.followClockTempoBody((Math.round(now).toDouble() + delta).coerceIn(Project.MIN_TEMPO, Project.MAX_TEMPO))
        tempoSet = vm.project.value.tempoBpm
    }

    /** The challenge closed, or Pad Live left: the song has its tempo back, unless it was changed elsewhere since. */
    internal fun giveTempoBack() {
        val before = tempoBefore ?: return
        tempoBefore = null
        if (vm.project.value.tempoBpm == tempoSet) vm.followClockTempoBody(before)
    }

    val open: Boolean get() = _ui.value != ChallengeUi.Off

    /** Lot F45, LP-38: [c] at the project's tempo as it is now (lowered from the challenge's frame), kept 80 to 120. */
    private fun atProjectTempo(c: PadChallenge.Challenge): PadChallenge.Challenge {
        val bpm = challengeBpm(vm.project.value.tempoBpm) ?: return c
        return if (bpm == c.bpm) c else c.copy(bpm = bpm)
    }

    /** The challenge shown (null: none). */
    private fun current(): PadChallenge.Challenge? = when (val u = _ui.value) {
        is ChallengeUi.Ready -> u.c
        is ChallengeUi.Listening -> u.c
        is ChallengeUi.YourTurn -> u.c
        is ChallengeUi.Done -> u.c
        else -> null
    }

    /**
     * « Écouter »: the music stops (the rhythm is heard alone), the example plays once with its pads
     * lit as it goes, then it is the player's turn.
     */
    fun listen() {
        val c = current()?.let(::atProjectTempo) ?: return
        stopExample()
        taps.clear()
        // C18-live-53: « Enregistrer ce que je joue » takes what comes out: its take is over before the example is heard.
        val take = vm.padLive.played.endNow()
        if (vm.transport.value.playing) vm.togglePlay()
        if (vm.padsSoundingNow().isNotEmpty()) vm.stopLive()
        job = vm.viewModelScope.launch {
            take?.join()
            val pcm = try {
                exampleForTest?.invoke(c) ?: withContext(Dispatchers.Default) { example(c) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                AppLog.add("Défi : exemple impossible (${e.message ?: e.javaClass.simpleName})")
                null
            }
            val play = player
            if (pcm == null || play == null) {
                // Not heard: the player can still play it back from the pads' names.
                _ui.value = ChallengeUi.YourTurn(c, 0)
                return@launch
            }
            _ui.value = ChallengeUi.Listening(c, -1)
            val ended = java.util.concurrent.atomic.AtomicBoolean(false)
            if (!play.play(pcm) { ended.set(true) }) {
                _ui.value = ChallengeUi.YourTurn(c, 0)
                return@launch
            }
            // The pads light where the example is heard (read from what really went out).
            val rate = pcm.sampleRate
            val starts = c.hits.indices.map { PadChallenge.frameOf(c, it, rate).toLong() }
            // T5-DEFI-ECOUTE: half a beat past the last hit heard, the example is over for the player (its ring goes on).
            val over = starts.last() + (rate * c.beatMs / 2000.0).toLong()
            exampleHeard = { play.heard() >= over }
            while (!ended.get()) {
                val at = litHit(starts, play.heard(), rate)
                if ((_ui.value as? ChallengeUi.Listening)?.at != at) _ui.value = ChallengeUi.Listening(c, at)
                delay(FRAME_MS)
            }
            if (_ui.value is ChallengeUi.Listening) _ui.value = ChallengeUi.YourTurn(c, 0)
        }
    }

    /** « À toi » straight away (the example skipped or heard already). */
    fun yourTurn() {
        // Lot F45, LP-38: not heard yet, the try is played at the tempo just chosen (a rhythm heard keeps the tempo heard).
        val c = current()?.let { if (_ui.value is ChallengeUi.Listening || _ui.value is ChallengeUi.YourTurn) it else atProjectTempo(it) } ?: return
        stopExample()
        taps.clear()
        _ui.value = ChallengeUi.YourTurn(c, 0)
    }

    /** A finger down on pad [pad] (the screen or a controller): counted while it is the player's turn. */
    fun tapped(pad: Int) {
        // T5-DEFI-ECOUTE: a player who answers on the beat after the example's last hit (its ring still going) starts the
        // try with that touch, instead of losing it to « Écoute ».
        (_ui.value as? ChallengeUi.Listening)?.let { l ->
            if (l.c.hits.any { it.pad == pad } && exampleHeard?.invoke() == true) {
                stopExample()
                taps.clear()
                _ui.value = ChallengeUi.YourTurn(l.c, 0)
            }
        }
        val u = _ui.value as? ChallengeUi.YourTurn ?: return
        taps += PadChallenge.Tap(pad, now())
        // As many touches as the rhythm has hits: scored at once (« J'ai fini » before that).
        if (taps.size >= u.c.hits.size) finish() else _ui.value = u.copy(taps = taps.size)
    }

    /** « J'ai fini » (or every hit played): scored, the best stars kept. LP-24: before any touch, the try goes on. */
    fun finish() {
        val c = (_ui.value as? ChallengeUi.YourTurn)?.c ?: return
        if (taps.isEmpty()) return
        val result = PadChallenge.score(c, taps)
        taps.clear()
        _ui.value = ChallengeUi.Done(c, result)
        scoredAt = now()
        vm.session.editQuietly { it.copy(padLive = it.padLive.withStars(c.level, result.stars)) }
        AppLog.add("Défi ${c.level} : ${result.right}/${result.total}, ${result.stars} étoile(s)")
    }

    /** « Rejouer » the same challenge. */
    fun again() {
        if (justScored()) return
        val c = current() ?: return
        open(c.level)
    }

    /** « Défi suivant ». */
    fun next() {
        if (justScored()) return
        val c = current() ?: return
        open((c.level + 1).coerceAtMost(PadChallenge.LEVELS.size))
    }

    private fun stopExample() {
        exampleHeard = null
        job?.cancel()
        job = null
        player?.stop()
    }

    /** The pads that sound in the example now (lit as if they played). */
    fun litPad(): Int? {
        val u = _ui.value as? ChallengeUi.Listening ?: return null
        return u.c.hits.getOrNull(u.at)?.pad
    }

    /** [src] at [rate], read between its frames as [PadSound.shaped] does: a sound made at another rate was left out. */
    private fun atRate(src: Pcm, rate: Int): Pcm {
        if (src.sampleRate == rate || src.sampleRate <= 0 || src.frames == 0) return src
        val ch = src.channels
        val step = src.sampleRate.toDouble() / rate
        val out = FloatArray((src.frames / step).toInt().coerceAtLeast(1) * ch)
        for (k in 0 until out.size / ch) {
            val pos = k * step
            val i = pos.toInt().coerceAtMost(src.frames - 1)
            val next = (i + 1).coerceAtMost(src.frames - 1)
            val frac = (pos - i).toFloat()
            for (c in 0 until ch) {
                val v = src.data[i * ch + c]
                out[k * ch + c] = v + frac * (src.data[next * ch + c] - v)
            }
        }
        return Pcm(out, ch, rate)
    }

    /**
     * The example: each hit's pad sound (its pitch, reverse and attack, at its volume) where the
     * rhythm puts it, stereo at the engine's rate. Off the main thread.
     */
    private fun example(c: PadChallenge.Challenge): Pcm? {
        val rate = ResampleSource.RATE
        val clips = vm.project.value.live
        val sounds = HashMap<Int, Pcm>()
        for (pad in c.hits.map { it.pad }.distinct()) {
            val clip: LiveClip = clips.at(pad) ?: continue
            val src = runCatching { PadSound.shaped(vm.padSamples.read(clip.file), clip) }.getOrNull() ?: continue
            sounds[pad] = atRate(src, rate)
        }
        if (sounds.isEmpty()) return null
        val frames = PadChallenge.exampleFrames(c, rate)
        val out = FloatArray(frames * 2)
        for ((i, h) in c.hits.withIndex()) {
            val src = sounds[h.pad] ?: continue
            val gain = clips.at(h.pad)?.gain ?: 1f
            val at = PadChallenge.frameOf(c, i, rate)
            // Each hit until the next one on its own pad: a hit tapped again starts over at once, as on the engine since R.7
            // (ClipLauncher::toggle, the transport stopped and no other pad on; it used to wait for the project's beat line).
            val nextSame = c.hits.withIndex().firstOrNull { it.index > i && it.value.pad == h.pad }?.let { PadChallenge.frameOf(c, it.index, rate) } ?: frames
            val n = minOf(src.frames, nextSame - at, frames - at)
            for (k in 0 until n) {
                val o = (at + k) * 2
                if (src.channels == 2) {
                    out[o] += src.data[k * 2] * gain
                    out[o + 1] += src.data[k * 2 + 1] * gain
                } else {
                    val v = src.data[k] * gain
                    out[o] += v
                    out[o + 1] += v
                }
            }
        }
        // Never louder than full scale (several hits on top of one another).
        val peak = out.maxOfOrNull { kotlin.math.abs(it) } ?: 0f
        if (peak > 0.98f) for (k in out.indices) out[k] *= 0.98f / peak
        return Pcm(out, 2, rate)
    }

    companion object {
        /** How long a pad stays lit for a hit of the example, at least. */
        const val LIT_MS = 180
        /** How long the score shows before the panel's buttons answer again. */
        const val SCORE_SHOWN_MS = 1_200L
        /** The dark gap before the next hit, so that a pad hit twice in a row flashes twice. */
        const val GAP_MS = 70
        private const val FRAME_MS = 30L

        /**
         * The hit of the example lit when [heard] frames went out ([starts]: each hit's frame), -1
         * before the first, past the last's [LIT_MS], or in the short gap before the next. Audit ultra
         * round 1, n° 9: lit for 180 ms only, the pads were dark most of the example (« regarde les
         * pads s'allumer », none was): a hit's pad now stays lit until just before the next one.
         */
        fun litHit(starts: List<Long>, heard: Long, rate: Int): Int {
            if (heard < 0) return -1
            val at = starts.indexOfLast { it <= heard }.takeIf { it >= 0 } ?: return -1
            val minLit = rate.toLong() * LIT_MS / 1000
            val gap = rate.toLong() * GAP_MS / 1000
            val until = starts.getOrNull(at + 1)?.let { maxOf(it - gap, starts[at] + minLit) } ?: (starts[at] + minLit)
            return if (heard < until) at else -1
        }
    }
}

/** A challenge's name as shown (« Défi 2 · Ping-pong »). */
internal fun challengeTitle(c: PadChallenge.Challenge): String = tr("Défi %1\$d · %2\$s", c.level, levelName(c.level))

/** A level's name in the language shown ([PadChallenge.LEVELS]' French names, in order). */
internal fun levelName(level: Int): String = when (level) {
    1 -> tr("Boum boum")
    2 -> tr("Ping-pong")
    3 -> tr("Le galop")
    4 -> tr("Le contretemps")
    5 -> tr("Le roulement")
    else -> tr("Le boss")
}

/** T18-13, V2-093: what the challenge's − / + change, given by the page ([ChallengeController.tempoBy]); null: the song's tempo. */
internal val LocalChallengeTempo = staticCompositionLocalOf<((Int) -> Unit)?> { null }

/**
 * The challenge's panel, in place of the scene effects while it is open: what to do now in one
 * line, the rhythm as dots (one per hit, its pad's colour; lit as the example plays, filled as the
 * player plays, green or red once scored), and at most two buttons.
 */
@Composable
internal fun ChallengePanel(
    ui: ChallengeUi, pads: com.pocketstudio.model.LivePads, actions: ChallengeActions,
    /** The best stars of each level ([com.pocketstudio.model.PadLiveSet.stars]). */
    best: List<Int> = emptyList(),
    /** The tempo the screen shows (the project's), see [TempoLight]. */
    screenBpm: Double? = null,
    /** Lot F45, LP-38: the tempo changed from the challenge's frame (null: no − / + there). */
    nudgeTempo: ((Int) -> Unit)? = null,
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        Modifier.fillMaxWidth().clip(shape).background(Neon.Surface).border(1.dp, Neon.Amber.copy(alpha = 0.45f), shape)
            .padding(horizontal = 12.dp, vertical = 10.dp).testTag("padlive_challenge"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        val c = when (ui) {
            is ChallengeUi.Ready -> ui.c
            is ChallengeUi.Listening -> ui.c
            is ChallengeUi.YourTurn -> ui.c
            is ChallengeUi.Done -> ui.c
            else -> null
        }
        // The next try is still to start: the tempo shown is the one it will play at.
        val beforeATry = ui is ChallengeUi.Ready || ui is ChallengeUi.Done && !ui.result.won
        val scored = (ui as? ChallengeUi.Done)?.result
        var settled by remember(scored) { mutableStateOf(scored == null) }
        LaunchedEffect(scored) {
            if (scored != null) kotlinx.coroutines.delay(ChallengeController.SCORE_SHOWN_MS)
            settled = true
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            // LP-PETITS: with a large text, two lines of 10 sp whole in Arabic too (its lines are the tallest).
            val fontScale = androidx.compose.ui.platform.LocalDensity.current.fontScale
            Column(Modifier.weight(1f).heightIn(max = if (fontScale > 1f) 60.dp * fontScale else 50.dp)) {
                com.pocketstudio.ui.FitText(
                    c?.let { challengeTitle(it) } ?: tr("Défi"), Modifier.testTag("padlive_challenge_title"),
                    MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Neon.Amber,
                )
                // LP-23: the project's tempo is out of the challenge's (80 to 120): the panel says why it plays at another
                // one. Beside ✕, in the title's height: a line of its own pushed « À moi ! » out of the finger's reach.
                // P-20, N-padlive-2: a try under way keeps its tempo, the project's moved or not: the line stays with it.
                val played = if (ui is ChallengeUi.Listening || ui is ChallengeUi.YourTurn) c?.bpm else screenBpm?.let(::challengeBpm)
                if (c != null && screenBpm != null && played != null && Math.round(screenBpm) != Math.round(played)) {
                    val heard = Math.round(if (beforeATry) played else c.bpm).toInt()
                    com.pocketstudio.ui.FitText(
                        // The project moved to a tempo a challenge can have: the range is not why, the try keeps the one it began with.
                        if (challengeBpm(screenBpm) == Math.round(screenBpm).toDouble()) tr("Joué à %d BPM : cet essai garde son tempo.", heard)
                        else tr("Joué à %1\$d BPM : un défi va de %2\$d à %3\$d.", heard, PadChallenge.MIN_BPM.toInt(), PadChallenge.MAX_BPM.toInt()),
                        Modifier.testTag("padlive_challenge_why"), MaterialTheme.typography.labelMedium.copy(lineHeight = 14.sp, letterSpacing = 0.sp), color = Neon.TextSecondary, maxLines = 2, min = 10.sp,
                    )
                }
            }
            com.pocketstudio.ui.HelpDot(com.pocketstudio.app.help.ScreenHelp.PADLIVE_CHALLENGE, about = listOf("padlive_challenge_slower", "padlive_challenge_faster", "padlive_challenge_listen", "padlive_challenge_go", "padlive_challenge_finish", "padlive_challenge_again", "padlive_challenge_next") + (1..PadChallenge.LEVELS.size).map { "padlive_challenge_level_$it" })
            IconButton(onClick = actions.close, modifier = Modifier.size(48.dp).testTag("padlive_challenge_close")) {
                Icon(Icons.Filled.Close, contentDescription = tr("Fermer le défi"), tint = Neon.TextSecondary)
            }
        }
        val line = when (ui) {
            ChallengeUi.NoShots -> tr("Il faut des pads « coup » sur cette page : choisis un pack ou une autre page.")
            ChallengeUi.Preparing -> tr("Les pads du défi arrivent…")
            is ChallengeUi.Ready -> tr("Écoute le rythme, puis refais-le sur les pads.")
            is ChallengeUi.Listening -> tr("Écoute bien… regarde les pads qui s'allument.")
            is ChallengeUi.YourTurn -> if (ui.taps == 0) tr("À toi ! Joue-le sur les pads.") else tr("À toi ! %1\$d sur %2\$d", ui.taps, ui.c.hits.size)
            is ChallengeUi.Done -> resultWords(ui.result)
            ChallengeUi.Off -> ""
        }
        // C18-live-107: without a « coup » pad, these words are all there is to act on (no button under them): never cut.
        Text(
            line, style = MaterialTheme.typography.bodyMedium, color = Neon.TextPrimary, maxLines = if (ui is ChallengeUi.NoShots) Int.MAX_VALUE else 2, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite }.testTag("padlive_challenge_line"),
        )
        // T17-34: what to do next right under the words that ask for it, never under the fold.
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            when (ui) {
                is ChallengeUi.Ready -> {
                    ChallengeButton(Icons.AutoMirrored.Filled.VolumeUp, tr("Écouter"), "padlive_challenge_listen", Modifier.weight(1f), main = true, onClick = actions.listen)
                    ChallengeButton(androidx.compose.material.icons.Icons.Filled.TouchApp, tr("À moi !"), "padlive_challenge_go", Modifier.weight(1f), onClick = actions.yourTurn)
                }
                is ChallengeUi.Listening -> ChallengeButton(androidx.compose.material.icons.Icons.Filled.TouchApp, tr("À moi !"), "padlive_challenge_go", Modifier.weight(1f), onClick = actions.yourTurn)
                is ChallengeUi.YourTurn -> {
                    ChallengeButton(Icons.AutoMirrored.Filled.VolumeUp, tr("Réécouter"), "padlive_challenge_listen", Modifier.weight(1f), onClick = actions.listen)
                    // LP-24: yellow (and answering) only once a pad is hit; before, the try is still to play.
                    ChallengeButton(androidx.compose.material.icons.Icons.Filled.Check, tr("J'ai fini"), "padlive_challenge_finish", Modifier.weight(1f), main = ui.taps > 0, enabled = ui.taps > 0, onClick = actions.finish)
                }
                is ChallengeUi.Done -> {
                    ChallengeButton(Icons.Filled.Refresh, tr("Rejouer"), "padlive_challenge_again", Modifier.weight(1f), main = !ui.result.won, onClick = actions.again)
                    if (ui.c.level < PadChallenge.LEVELS.size) {
                        ChallengeButton(Icons.AutoMirrored.Filled.ArrowForward, tr("Défi suivant"), "padlive_challenge_next", Modifier.weight(1f), main = ui.result.won, onClick = actions.next)
                    }
                }
                else -> Unit
            }
        }
        // F15-B, LP-35: a missed try says which hits were wrong, by their place in the rhythm and their pad (the red dots
        // alone did not say which pad, nor which moment).
        if (ui is ChallengeUi.Done) {
            val missed = missedWords(ui.c, ui.result)
            if (missed != null) {
                Text(
                    missed, style = MaterialTheme.typography.labelLarge, color = Neon.RedText, maxLines = 2, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth().testTag("padlive_challenge_missed"),
                )
            }
        }
        // Tour 6 lot 7 (« Boum boum »): the pads to tap, by their place and their sound (« A9 · Klaxon »), before and
        // during the try (only the colour of the rhythm's dots hinted at them).
        if (c != null && (ui is ChallengeUi.Ready || ui is ChallengeUi.Listening || ui is ChallengeUi.YourTurn)) {
            val names = c.hits.map { it.pad }.distinct().joinToString(", ") { pad ->
                padName(pad) + (pads.all.getOrNull(pad)?.name?.takeIf { it.isNotBlank() }?.let { " · " + com.pocketstudio.model.DefaultNames.shownSample(it) } ?: "")
            }
            Text(
                tr("À taper : %s", names), style = MaterialTheme.typography.labelLarge, color = Neon.Amber, maxLines = 2,
                overflow = TextOverflow.Ellipsis, modifier = Modifier.fillMaxWidth().testTag("padlive_challenge_pads"),
            )
        }
        // Audit ultra round 1, n° 9: every challenge with its best stars, one touch to play it (it went back
        // to challenge 1 with no list, and a try worse than the best seemed to wipe it).
        // Round 3, zone 1, n° 5: shown in every state, so that nothing moves under the finger as the try is scored.
        if (c != null) LevelList(c.level, best, actions.pick)
        if (c != null) {
            // The rhythm's dots, said as one (TalkBack had a row of nameless dots).
            val said = when (ui) {
                is ChallengeUi.Done -> tr("Rythme · coups : %1\$d · réussis : %2\$d", c.hits.size, ui.result.right)
                is ChallengeUi.YourTurn -> tr("Rythme · coups : %1\$d · joués : %2\$d", c.hits.size, ui.taps)
                else -> tr("Rythme · coups : %d", c.hits.size)
            }
            // Audit ultra round 3, zone 1, n° 5 (seat A a, a child who cannot read): the rhythm to play back as a picture
            // that stays (each hit where it falls in the bar, in its pad's colour), the tempo as a light beating, the
            // stars won big.
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                // Lot F45, LP-38: the challenge's tempo in its frame, and « − » / « + » by 5 to slow it down for a try (the
                // number hid when the project's tempo was over 120, and the tempo was only at the top of the screen, by 1).
                // Not yet heard (or scored), the next try plays at the project's tempo as it is now: that is the number shown.
                // P-20, V2-273: before a try, and on a missed one (the one to slow down), once the score was seen ([ChallengeController.SCORE_SHOWN_MS]).
                val waiting = beforeATry
                val bpm = if (waiting) screenBpm?.let(::challengeBpm) ?: c.bpm else c.bpm
                val nudge = LocalChallengeTempo.current ?: nudgeTempo
                if (nudge != null && waiting) {
                    // From the number shown (a project at 150 plays the challenge at 120: « − » gives 115, not 145).
                    val from = Math.round(screenBpm ?: bpm).toInt()
                    val to: (Int) -> Unit = { step -> if (settled) nudge((bpm.toInt() + step).coerceIn(PadChallenge.MIN_BPM.toInt(), PadChallenge.MAX_BPM.toInt()) - from) }
                    ChallengeTempoButton(Icons.Filled.Remove, tr("Moins vite"), "padlive_challenge_slower", bpm > PadChallenge.MIN_BPM) { to(-CHALLENGE_TEMPO_STEP) }
                    TempoLight(bpm, on = true)
                    ChallengeTempoButton(Icons.Filled.Add, tr("Plus vite"), "padlive_challenge_faster", bpm < PadChallenge.MAX_BPM) { to(CHALLENGE_TEMPO_STEP) }
                } else {
                    TempoLight(c.bpm, on = ui !is ChallengeUi.Done, screenBpm = screenBpm)
                }
                RhythmStrip(c, ui, pads, said, Modifier.weight(1f))
            }
            Stars(if (ui is ChallengeUi.Done) ui.result.stars else best.getOrElse(c.level - 1) { 0 }, big = ui is ChallengeUi.Done)
        }
        // The best stays, said when this try did less (on its own line: the buttons keep their words).
        if (ui is ChallengeUi.Done) {
            val record = best.getOrElse(ui.c.level - 1) { 0 }
            if (record > ui.result.stars) {
                Text(tr("Ton record : %d sur 3", record), style = MaterialTheme.typography.labelMedium, color = Neon.Amber, modifier = Modifier.testTag("padlive_challenge_record"))
            }
        }
    }
}

/** What the panel's buttons do. */
class ChallengeActions(
    val listen: () -> Unit = {},
    val yourTurn: () -> Unit = {},
    val finish: () -> Unit = {},
    val again: () -> Unit = {},
    val next: () -> Unit = {},
    val close: () -> Unit = {},
    /** Audit ultra round 1, n° 9: a challenge of the list (its level, 1-based). */
    val pick: (Int) -> Unit = {},
)

/** Every challenge, its number and its best stars; the one shown is outlined. */
@Composable
private fun LevelList(shown: Int, best: List<Int>, pick: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().testTag("padlive_challenge_levels"), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        for (level in 1..PadChallenge.LEVELS.size) {
            val stars = best.getOrElse(level - 1) { 0 }
            val here = level == shown
            val said = tr("%1\$s · étoiles : %2\$d sur 3", tr("Défi %1\$d · %2\$s", level, levelName(level)), stars)
            Column(
                Modifier.weight(1f).heightIn(min = 48.dp).clip(RoundedCornerShape(10.dp))
                    .background(if (here) Neon.Amber.copy(alpha = 0.22f) else Neon.SurfaceHigh)
                    .border(1.dp, if (here) Neon.Amber else Color.Transparent, RoundedCornerShape(10.dp))
                    .clickable(role = Role.Button) { pick(level) }
                    .semantics(mergeDescendants = true) { contentDescription = said }
                    .padding(vertical = 4.dp).testTag("padlive_challenge_level_$level"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text("$level", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = if (here) Neon.Amber else Neon.TextPrimary)
                Row {
                    for (i in 0 until 3) {
                        Icon(if (i < stars) Icons.Filled.Star else Icons.Filled.StarBorder, contentDescription = null,
                            tint = if (i < stars) Neon.Amber else Neon.TextSecondary, modifier = Modifier.size(10.dp))
                    }
                }
            }
        }
    }
}

/** The hits a scored try missed (« À revoir : coup 2 (A10) »), or null when none was. */
internal fun missedWords(c: PadChallenge.Challenge, r: PadChallenge.Result): String? {
    val missed = c.hits.indices.filter { !r.matched.getOrElse(it) { true } }
    if (missed.isEmpty()) return null
    return tr("À revoir : %s", missed.joinToString(", ") { tr("coup %1\$d (%2\$s)", it + 1, padName(c.hits[it].pad)) })
}

/** The score in plain words (said by TalkBack as it comes). */
internal fun resultWords(r: PadChallenge.Result): String {
    val praise = when (r.stars) {
        3 -> tr("Parfait !")
        2 -> tr("Bravo !")
        1 -> tr("Presque !")
        else -> tr("Encore un essai !")
    }
    val pace = when (r.tendency) {
        -1 -> " " + tr("Un peu trop vite.")
        1 -> " " + tr("Un peu trop lent.")
        else -> ""
    }
    return tr("%1\$s %2\$d sur %3\$d.", praise, r.right, r.total) + pace
}

@Composable
private fun Stars(stars: Int, big: Boolean = true) {
    // Always the same room (three stars): the buttons under them never move.
    Row(
        Modifier.fillMaxWidth().semantics { contentDescription = tr("Étoiles : %d sur 3", stars) }.testTag(if (big) "padlive_challenge_stars" else "padlive_challenge_best"),
        horizontalArrangement = Arrangement.Center,
    ) {
        for (i in 0 until 3) {
            Icon(if (i < stars) Icons.Filled.Star else Icons.Filled.StarBorder, contentDescription = null,
                tint = if (i < stars) Neon.Amber else Neon.TextSecondary.copy(alpha = if (big) 1f else 0.5f), modifier = Modifier.size(36.dp))
        }
    }
}

/**
 * The tempo, without a word: a light that beats with the rhythm's beat ([bpm]), and the number under it. Still once the
 * try is scored.
 */
@Composable
internal fun TempoLight(bpm: Double, on: Boolean, screenBpm: Double? = null) {
    val beatMs = (60_000.0 / bpm.coerceIn(30.0, 300.0)).toInt()
    // Tour 10, ANIM-4: the beat steps on the shared grid of what moves (an infinite transition asked for every frame),
    // read only where the light is drawn.
    val ms = com.pocketstudio.ui.rememberMovingMillis(on)
    Column(
        Modifier.semantics(mergeDescendants = true) { contentDescription = tr("Tempo : %d BPM", kotlin.math.round(bpm).toInt()) }.testTag("padlive_challenge_tempo"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val amber = Neon.Amber
        Box(
            Modifier.size(22.dp).clip(CircleShape)
                .drawBehind { drawRect(amber.copy(alpha = if (on) tempoLevel(ms.value, beatMs) else 0.25f)) }
                .border(1.5.dp, Neon.Amber, CircleShape),
        )
        // Audit ultra round 3 (zone 1 note, CI 242 n° 9): « ♩ 120 » beside the screen's 124. The challenge is played at the
        // project's tempo kept between 80 and 120 (PadChallenge.MAX_BPM, a child keeps up): slowed, its number would contradict
        // the tempo on screen. The number shows only when it is the screen's; the light beats what is played, TalkBack says it.
        if (screenBpm == null || Math.round(screenBpm) == Math.round(bpm)) {
            Text("♩ ${kotlin.math.round(bpm).toInt()}", style = MaterialTheme.typography.labelSmall, color = Neon.TextSecondary, maxLines = 1, modifier = Modifier.testTag("padlive_challenge_bpm"))
        }
    }
}

/** Lot F45, LP-38: the step of the challenge's « − » / « + » (one touch to slow down a try that goes too fast). */
internal const val CHALLENGE_TEMPO_STEP = 5

/** The tempo a challenge plays at for a project at [tempoBpm] (as [PadChallenge.make]); null: no tempo. */
internal fun challengeBpm(tempoBpm: Double): Double? =
    tempoBpm.takeIf { it.isFinite() && it > 0 }?.let { Math.round(it).toDouble().coerceIn(PadChallenge.MIN_BPM, PadChallenge.MAX_BPM) }

/** The height « − » and « + » take in their row, the rhythm's: a finger's 48 dp go over the gaps around it, the stars stay in sight. */
private val TEMPO_ROW = 40.dp

@Composable
private fun ChallengeTempoButton(icon: androidx.compose.ui.graphics.vector.ImageVector, said: String, tag: String, enabled: Boolean, click: () -> Unit) {
    IconButton(onClick = click, enabled = enabled, modifier = Modifier.size(48.dp, TEMPO_ROW).requiredSize(48.dp).testTag(tag)) {
        Icon(icon, contentDescription = said, tint = if (enabled) Neon.TextPrimary else Neon.TextSecondary.copy(alpha = 0.4f))
    }
}

/** The tempo light at [ms] into its beats of [beatMs]: full on each beat, fading to 0.15 by the next. */
internal fun tempoLevel(ms: Long, beatMs: Int): Float {
    val b = beatMs.coerceAtLeast(1).toLong()
    return 1f - 0.85f * Math.floorMod(ms, b).toFloat() / b
}

/**
 * The rhythm as a picture: the bar's four beats (a line each), each hit a round of its pad's colour where it falls. Lit as
 * the example plays, filled as the player plays, green or red once scored.
 */
@Composable
private fun RhythmStrip(c: PadChallenge.Challenge, ui: ChallengeUi, pads: com.pocketstudio.model.LivePads, said: String, modifier: Modifier) {
    val first = c.hits.first().beat
    val beats = kotlin.math.ceil(c.hits.maxOf { it.beat } - first + 1.0).coerceAtLeast(1.0)
    val dot = 26.dp
    androidx.compose.foundation.layout.BoxWithConstraints(
        modifier.heightIn(min = 40.dp).clip(RoundedCornerShape(10.dp)).background(Neon.SurfaceHigh)
            .semantics(mergeDescendants = true) { contentDescription = said }.testTag("padlive_challenge_dots"),
        contentAlignment = Alignment.CenterStart,
    ) {
        val room = maxWidth - dot - 8.dp
        for (b in 0 until beats.toInt()) {
            Box(Modifier.padding(start = 4.dp + dot / 2 + room * (b / beats).toFloat()).size(width = 2.dp, height = 30.dp).background(Neon.Outline))
        }
        val colors = remember(pads, c) { padColors(pads, PadLive.pageOf(c.hits.first().pad), c) }
        c.hits.forEachIndexed { i, h ->
            val color = colors[h.pad] ?: Neon.TextSecondary
            val fill = when (ui) {
                is ChallengeUi.Listening -> if (i == ui.at) color else color.copy(alpha = 0.45f)
                is ChallengeUi.YourTurn -> if (i < ui.taps) color else color.copy(alpha = 0.3f)
                is ChallengeUi.Done -> if (ui.result.matched.getOrElse(i) { false }) Neon.Acid else Neon.Red
                else -> color.copy(alpha = 0.75f)
            }
            val x = 4.dp + room * ((h.beat - first) / beats).toFloat()
            val lit = ui is ChallengeUi.Listening && i == ui.at
            // F15-B, LP-41: on the player's turn, the next hit to play is marked (bigger, a white ring) and moves on with each tap.
            val next = ui is ChallengeUi.YourTurn && i == ui.taps
            Box(
                Modifier.padding(start = x).size(if (lit || next) dot + 4.dp else dot).clip(CircleShape).background(fill)
                    .border(if (next) 3.dp else 2.dp, if (next) Color.White else color, CircleShape)
                    .then(if (next) Modifier.testTag("padlive_challenge_cue") else Modifier),
            )
        }
    }
}

@Composable
private fun ChallengeButton(icon: ImageVector?, label: String, tag: String, modifier: Modifier, main: Boolean = false, enabled: Boolean = true, onClick: () -> Unit) {
    Row(
        modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(12.dp))
            .background(if (main) Neon.Amber else Neon.SurfaceHigh)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick).padding(horizontal = 10.dp).testTag(tag)
            .then(if (enabled) Modifier else Modifier.alpha(0.5f)),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        val tint = if (main) Color.Black else Neon.TextPrimary
        // Audit ultra round 2, zone 1, n° 3: each button has its picture (ear, hand, tick, arrow), big enough to read without words.
        icon?.let { Icon(it, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp).padding(end = 4.dp)) }
        Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = tint, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
