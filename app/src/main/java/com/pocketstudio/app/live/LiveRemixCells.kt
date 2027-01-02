package com.pocketstudio.app.live

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.audio.finishOrRelease
import com.pocketstudio.app.remix.StemRouting
import com.pocketstudio.app.remix.StemSelection
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.TempoFits
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.NativeSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.RemixCell
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.variedFrom
import com.pocketstudio.model.newScene
import com.pocketstudio.model.withScene
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Lot D2 (« case Remix du Live »): a passage of the separated song in a cell of the Live grid's
 * remix column, one per brick. Chosen from the cell's menu (a stem or the whole song, a start bar,
 * a length) or sent from « Découper la chanson » ([StemDestination.Live][com.pocketstudio.app.remix.StemDestination.Live]):
 * cut on whole bars at the song's tempo, kept as a sound of the project (`samples/`, saved and
 * zipped with it), one undo step. The engine plays it on the remix slot (commands 170 and 171);
 * like the loops of step 4e, it follows the project's tempo through a copy stretched on a worker
 * thread (the engine keeps the old copy on the beat meanwhile). Held by [RhythmViewModel] in one field.
 */
class LiveRemixCells internal constructor(private val vm: RhythmViewModel) {
    private val fits = TempoFits()
    private var fitJob: Job? = null
    private var fitFor = Double.NaN
    /** The cells the live engine was given a passage (to empty them when they go). */
    private val sent = HashSet<Int>()

    private val _busy = MutableStateFlow<Int?>(null)
    /** The brick whose passage is being cut (its cell shows it), or null. */
    val busy: StateFlow<Int?> = _busy.asStateFlow()

    /** The cut in hand: one the user gave up ([clear]) finds another here (or none) and touches nothing more. */
    private var cut: Any? = null

    /**
     * S-n6-2: the passages the takes of this session launched over another brick, by take ([Project.liveTake]). Nothing in a
     * part tells them from the passage a « Variation » kept, so they are noted when the take is written; the project does not
     * keep them: once the app is closed, [songHearing] is back to the look of the two bricks.
     */
    private val launchedBy = HashMap<String, Set<Launched>>()
    private var takesFollowed: Job? = null

    /** The passage of brick [from] launched over brick [scene], with the names they had (a brick moved since is not mistaken for another). */
    private data class Launched(val scene: Int, val from: Int, val sceneName: String, val fromName: String)

    /** Started from the first [push] and not at birth: the fields of [vm] are not all there yet when this one is made. */
    private fun followTakes() {
        if (takesFollowed != null) return
        takesFollowed = vm.viewModelScope.launch(Dispatchers.Main) {
            var before = ""  // the take the song held when this one began: not always the last one written (a new version undone)
            vm.take.collect { take ->
                val p = vm.project.value
                if (take.running) before = p.liveTake
                if (take !is TakeUi.Done) return@collect
                if (p.liveTake.isEmpty()) return@collect
                val names = p.allScenes.map { it.label }
                val written = p.song.drop(take.firstPart).take(take.parts).mapNotNull { part ->
                    val from = part.play[SongPart.REMIX]?.takeIf { it != part.scene && it in names.indices && part.scene in names.indices } ?: return@mapNotNull null
                    Launched(part.scene, from, names[part.scene], names[from])
                }.toSet()
                // A take put after the song: the parts of the one before are still there.
                launchedBy[p.liveTake] = if (take.firstPart > 0) written + launchedBy[before].orEmpty() else written
            }
        }
    }

    private fun launchedInTake(p: Project): Set<Pair<Int, Int>> {
        val names = p.allScenes.map { it.label }
        return launchedBy[p.liveTake].orEmpty()
            .filter { names.getOrNull(it.scene) == it.sceneName && names.getOrNull(it.from) == it.fromName }
            .mapTo(HashSet()) { it.scene to it.from }
    }

    /** Every cell's passage to the engine (the live one, or an export's while capturing), then the copies at the tempo. */
    internal fun push(p: Project) {
        followTakes()
        if (!NativeEngine.isAvailable) return
        val capturing = NativeEngine.isCapturing
        for (scene in 0 until minOf(Scene.MAX, NativeEngine.REMIX_CELLS)) {
            val cell = p.remix.cell(scene)?.takeIf { p.remix.setId != null }
            val stored = cell?.let { vm.padSamples.native(it.file) }
            if (cell == null || stored == null) {
                if (!capturing && sent.remove(scene)) {
                    fits.pick(slot(scene), null)
                    NativeEngine.setRemixCellSound(scene, null, 1)
                }
                continue
            }
            val want = TempoFits.want(slot(scene), cell.file, stored.frames, cell.bpm, p.tempoBpm)
            val pick = if (capturing) TempoFits.Pick(fits.ready(want), false) else fits.pick(slot(scene), want)
            // C18-live-110: as many beats as the sound holds, whatever the project's bar is now.
            val steps = cell.withBeatsOf(stored.frames.toLong(), StemSelection.SAMPLE_RATE).loopSteps(p.stepsPerBar)
            NativeEngine.setRemixCellSound(scene, pick.sample ?: stored, steps, pick.refit)
            if (!capturing) sent += scene
        }
        if (!capturing) fitAll(p)
    }

    private fun slot(scene: Int) = "r$scene"

    private fun wants(p: Project): List<TempoFits.Want> = p.remix.cells.mapNotNull { c ->
        vm.padSamples.native(c.file)?.let { TempoFits.want(slot(c.scene), c.file, it.frames, c.bpm, p.tempoBpm) }
    }

    /** The copies at the project's tempo, made one by one on a worker once the tempo settles. */
    private fun fitAll(p: Project) {
        val wants = wants(p)
        val missing = fits.missing(wants)
        if (missing.isEmpty()) {
            if (fitJob?.isActive != true) fits.prune(wants)
            return
        }
        if (fitJob?.isActive == true && fitFor == p.tempoBpm) return
        fitJob?.cancel()
        fitFor = p.tempoBpm
        fitJob = vm.viewModelScope.launch {
            delay(250)  // tempo nudges and drags settle first
            for (w in missing) {
                val source = vm.padSamples.native(w.file) ?: continue
                val copy = finishOrRelease(Dispatchers.Default, NativeSample::close) { fits.compute(source, w.frames) }
                if (copy == null) AppLog.add("Case Remix : calage au tempo impossible (${w.slot})")
                fits.register(w.key, copy)
                if (!isActive) break
            }
            fitFor = Double.NaN
            push(vm.project.value)
        }
    }

    /**
     * The cell's menu: brick [scene]'s cell plays [bars] bars of stem [stem] ([RemixCell.WHOLE]: the
     * whole song) from the song's bar [fromBar] (counted from its first beat).
     */
    fun choose(scene: Int, stem: Int, fromBar: Int, bars: Int) {
        val p = vm.project.value
        val setId = p.remix.setId ?: return
        val bpm = p.remix.songBpm
        if (_busy.value != null || scene !in 0 until Scene.MAX) return
        if (bpm <= 0.0) {
            vm.liveRemixSays(tr("Le tempo de la chanson n'est pas connu : choisis le passage dans « Découper la chanson »."))
            return
        }
        val n = bars.coerceIn(1, RemixCell.MAX_BARS)
        val barFrames = RemixCell.framesFor(1, bpm, p.beatsPerBar, StemSelection.SAMPLE_RATE)
        val start = Math.round(p.remix.firstBeat * StemSelection.SAMPLE_RATE) + fromBar.coerceAtLeast(0) * barFrames
        val mine = Any()
        cut = mine
        _busy.value = scene
        vm.viewModelScope.launch {
            try {
                val pcm = vm.stemBoardHost.withSong(setId) { src ->
                    if (start >= src.frames) return@withSong null
                    val count = n * barFrames
                    val data = if (stem == RemixCell.WHOLE) {
                        (0 until com.pocketstudio.model.Remix.STEMS).map { src.read(it, start, count, fitted = false) }
                            .reduce { a, b -> FloatArray(maxOf(a.size, b.size)) { i -> a.getOrElse(i) { 0f } + b.getOrElse(i) { 0f } } }
                    } else {
                        src.read(stem, start, count, fitted = false)
                    }
                    Pcm(data, 2, StemSelection.SAMPLE_RATE)
                }
                if (cut !== mine) return@launch
                if (pcm == null || pcm.frames == 0) {
                    vm.liveRemixSays(tr("Ce passage n'a pas pu être lu."))
                    return@launch
                }
                place(scene, pcm, nameOf(stem, p), bpm, stem, start.toDouble() / StemSelection.SAMPLE_RATE, wanted = { cut === mine })
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: OutOfMemoryError) {
                AppLog.add("Case Remix : mémoire insuffisante")
                if (cut === mine) vm.liveRemixSays(tr("Pas assez de mémoire pour ce son : essaie plus court."))
            } catch (e: Exception) {
                // Fix 2, n° 3: a full phone (the sound cannot be stored) is said, never a crash.
                AppLog.add("Case Remix : échec (${e.message ?: e.javaClass.simpleName})")
                if (cut === mine) vm.liveRemixSays(tr("Le son n'a pas pu être rangé sur le téléphone : il manque peut-être de la place."))
            } finally {
                if (cut === mine) {
                    cut = null
                    _busy.value = null
                }
            }
        }
    }

    /** What a cell of stem [stem] is called (French, shown translated): « Voix », the song's name for the whole song
     *  (Tour 10, mo8: an unnamed song is « Chanson » in the user's language). */
    private fun nameOf(stem: Int, p: Project): String =
        if (stem == RemixCell.WHOLE) p.remix.name.ifBlank { tr("Chanson") } else StemRouting.stemFrench(stem)

    /**
     * [pcm] (a passage of the song cut at [bpm], the song's tempo; 0: not known) in brick [scene]'s
     * remix cell: brought to whole bars (silence after a short one, the end of a long one cut), with
     * short fades so its loop never clicks; one undo step. Also the « Découper la chanson » route.
     * No longer [wanted] once cut (« Toute la chanson ici » asked meanwhile): the cell is left as it is.
     */
    suspend fun place(
        scene: Int, pcm: Pcm, name: String, bpm: Double, stem: Int, fromSeconds: Double, say: Boolean = true, color: Int = 0,
        wanted: () -> Boolean = { true },
    ) {
        val p = vm.project.value
        // An unknown tempo: as many whole bars at the project's tempo (it then keeps its speed).
        val tempo = bpm.takeIf { it > 0.0 } ?: p.tempoBpm
        val bars = RemixCell.barsFor(pcm.seconds, tempo, p.beatsPerBar)
        val frames = RemixCell.framesFor(bars, tempo, p.beatsPerBar, pcm.sampleRate).toInt()
        val loop = withContext(Dispatchers.Default) { wholeBars(pcm, frames) }
        val (sample, prepared) = withContext(Dispatchers.IO) { vm.padSamples.add(loop, name) }
        vm.padSamples.register(prepared)
        if (!wanted()) return
        vm.session.edit { q ->
            // Remix audit 1215, X7: the workshop piece's colour, kept by the cell.
            val cell = RemixCell(scene, sample.file, sample.name, bars, bpm.takeIf { it > 0.0 } ?: 0.0, stem, fromSeconds, color = color, beats = RemixCell.beatsOf(p.beatsPerBar))
            withBrickFor(q, scene, sample.name).copy(remix = q.remix.withCell(scene, cell), song = songHearing(q, scene, launchedInTake(q)))
        }
        push(vm.project.value)
        vm.liveRemixPushed()
        AppLog.add("Case Remix : « $name », $bars mesure(s), brique ${Scene.NAMES.getOrElse(scene) { "?" }}")
        if (say) vm.liveRemixSays(tr("%1\$s dans la case Remix de la brique %2\$s.", com.pocketstudio.model.DefaultNames.shownSample(name), Scene.NAMES.getOrElse(scene) { "?" }))
    }

    /**
     * Brick [scene]'s cell plays the whole song again (one undo step); the brick stays, even made by its passage.
     * C18-live-116: a passage still being cut for it is given up: what is asked last stays.
     */
    fun clear(scene: Int) {
        if (_busy.value == scene) {
            cut = null
            _busy.value = null
        }
        val cell = vm.project.value.remix.cell(scene) ?: return
        vm.session.edit { q -> withSongFor(q, scene, cell.name, nameOf(RemixCell.WHOLE, q)).copy(remix = q.remix.withCell(scene, null)) }
        push(vm.project.value)
        vm.liveRemixPushed()
    }

    fun close() {
        fitJob?.cancel()
        fits.close()
    }

    companion object {
        /**
         * C18T-N6: the song once brick [scene] gets a cell, its first one or another (C18T-N12: a project saved before
         * that repair has its cell already, and still played the old one). « Variation » keeps the passage of the brick a part came
         * from (`play["remix"]`): that old cell went on playing, unlit, under the one just put here. A passage launched from a
         * brick of another kind in a take is the user's choice: it stays. S-n6-2: so does one of the same kind, when the
         * take is known to have [launched] it (brick played to brick of the passage).
         */
        internal fun songHearing(p: Project, scene: Int, launched: Set<Pair<Int, Int>> = emptySet()): List<SongPart> {
            return p.song.map { part ->
                val old = part.play[SongPart.REMIX]
                if (part.scene != scene || old == null || (scene to old) in launched || !p.variedFrom(scene, old)) part else part.withScene(SongPart.REMIX, scene)
            }
        }

        /**
         * Lot REMIX-3 (LP-01): brick [scene] made to exist for its remix cell. A project with fewer
         * bricks grows to it, and an empty brick with no name takes the passage's [name]: an empty
         * unnamed brick at the end is tidied away on every edit, which left the cell « vide » and
         * unlaunchable (the 2nd piece sent from « Découper »).
         * C18-live-42: a brick that had only the name of its last passage (or the song's, see [withSongFor]) takes the
         * new one's; a name written by hand never moves. S-51-2: given notes meanwhile too, a passage's name says what it plays
         * (in a name the song alone gave it as well: the brick has a passage of its own now).
         */
        fun withBrickFor(p: Project, scene: Int, name: String): Project {
            if (scene !in 0 until Scene.MAX) return p
            val all = p.allScenes
            val grown = grownTo(p, scene)
            val brick = grown[scene]
            val label = labelOf(name)
            // The brick being edited too (V1-003): it is tidied away as soon as another one is opened. Brick A never is.
            val toName = (scene > 0 || scene != p.scene) && brick.isEmpty && brick.label.isBlank()
            val before = p.remix.cell(scene)
            val given = labelOf(before?.name ?: p.remix.name.ifBlank { tr("Chanson") })
            val toRename = brick.label.isNotBlank() && brick.label == given && brick.label != label
            if (grown.size == all.size && !toName && !toRename) return p
            val named = if (toName || toRename) grown.mapIndexed { i, s -> if (i == scene) s.copy(label = label) else s } else grown
            return p.copy(scenes = named)
        }

        /**
         * What the grid shows for [cell] (LP-01): « Voix · 4 », and « Voix 2 · 4 » for the second
         * piece of the same stem, so two bricks never read the same. A piece given its own name shows it (AIL-44).
         */
        fun gridLabel(cell: RemixCell): String {
            val stem = StemRouting.stemFrench(cell.stem)
            val number = Regex("^${Regex.escape(stem)} (\\d{1,4})$").matchEntire(cell.name)?.groupValues?.get(1)
            val named = cell.name.isNotBlank() && cell.name != stem && number == null
            if (cell.stem == RemixCell.WHOLE || named) return "${com.pocketstudio.model.DefaultNames.shownSample(cell.name)} · ${cell.bars}"
            return "${StemRouting.stemLabel(cell.stem)}${number?.let { " $it" } ?: ""} · ${cell.bars}"
        }

        /**
         * REP-V1-GRAVES (V1-003): brick [scene], whose cell's passage [name] goes, takes the [song]'s name when it is
         * empty and had only the passage's (or none, the brick being edited). With no name it would be tidied away and
         * its cell, given the whole song, would read « vide » and not launch. A row whose brick was already tidied away
         * (a project saved so) gets it back. Brick A is always there: it just loses the passage's name,
         * and so does a brick with notes of its own (C18-live-42): it needs no name to stay.
         */
        fun withSongFor(p: Project, scene: Int, name: String, song: String): Project {
            if (scene !in 0 until Scene.MAX) return p
            val all = grownTo(p, scene)
            val brick = all[scene]
            if (brick.label.isNotBlank() && brick.label != labelOf(name)) return p
            val label = if (scene > 0 && brick.isEmpty) labelOf(song) else ""
            if (brick.label == label) return p
            return p.copy(scenes = all.mapIndexed { i, s -> if (i == scene) s.copy(label = label) else s })
        }

        /** [p]'s bricks, with empty ones added until brick [scene] exists. */
        private fun grownTo(p: Project, scene: Int): List<Scene> =
            p.allScenes.let { all -> all + List((scene + 1 - all.size).coerceAtLeast(0)) { p.newScene() } }

        /** [name] as a brick's name: one line, not too long. */
        private fun labelOf(name: String) = name.replace(Regex("\\s+"), " ").trim().take(Scene.MAX_LABEL)

        /** Fades at the passage's ends, so its loop goes round without a click (ms). */
        const val FADE_IN_MS = 3
        const val FADE_OUT_MS = 8

        /** [pcm] made exactly [frames] long (silence after, or cut), with short fades at both ends. */
        fun wholeBars(pcm: Pcm, frames: Int): Pcm {
            val ch = pcm.channels
            val out = FloatArray(frames.coerceAtLeast(1) * ch)
            System.arraycopy(pcm.data, 0, out, 0, minOf(pcm.data.size, out.size))
            val heard = minOf(pcm.frames, frames)
            val fadeIn = (pcm.sampleRate * FADE_IN_MS / 1000).coerceAtMost(heard / 2)
            val fadeOut = (pcm.sampleRate * FADE_OUT_MS / 1000).coerceAtMost(heard / 2)
            for (i in 0 until fadeIn) for (c in 0 until ch) out[i * ch + c] *= i.toFloat() / fadeIn
            for (i in 0 until fadeOut) for (c in 0 until ch) out[(heard - 1 - i) * ch + c] *= i.toFloat() / fadeOut
            return Pcm(out, ch, pcm.sampleRate)
        }
    }
}
