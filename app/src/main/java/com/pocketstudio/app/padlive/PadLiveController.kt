package com.pocketstudio.app.padlive

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.audio.AudioDecoder
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.audio.finishOrRelease
import com.pocketstudio.app.library.SoundLibraryViewModel
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.app.rhythm.ClosingSaves
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePadPlan
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.LiveStarter
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadMode
import com.pocketstudio.model.PadTouch
import com.pocketstudio.model.PartySounds
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.cellHasContent
import com.pocketstudio.model.partSteps
import com.pocketstudio.model.slotLoopSteps
import com.pocketstudio.model.stemView
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.abs

/** One sound a pack puts on its page: [slot] (0..15), its audio, its name, and its clip once stored in [file]. */
class PackSound(val slot: Int, val pcm: Pcm, val name: String, val clip: (file: String) -> LiveClip)

/** Makes a pack's sounds at a tempo (the engine's renders on the phone; a test gives its own). */
fun interface PackMaker {
    suspend fun make(pack: PadLive.Pack, bpm: Double, beatsPerBar: Int): List<PackSound>
}

/**
 * Pad Live's logic (n° 25, lot B1), held by [RhythmViewModel.padLive] in one field: a touch on a
 * pad by its mode (coup, boucle, tenir) and its « un seul à la fois » group, the page shown, the
 * pad settings, the packs by style. Every change is one undo step of the project (saved with it);
 * the page shown is not an edit (never undone).
 */
class PadLiveController(private val vm: RhythmViewModel) {
    private val _busy = MutableStateFlow<String?>(null)
    /** « Préparation du pack Trap… » while a pack is made (null: ready). */
    val busy: StateFlow<String?> = _busy.asStateFlow()

    private var packJob: Job? = null

    /** [packJob] fills a page on its own ([fillShownPage]): a pack the user touches goes first. */
    private var packQuiet = false

    /** Lot B2: « Enregistrer ce que je joue ». */
    val played = PlayedTake(vm)

    /** Lot B3: the challenges (« refais ce rythme »). */
    val challenge = ChallengeController(vm)

    /** Lot B3: « Partager ma perf » (the sound, the pads one file each). */
    val perf = PerfShare(vm)

    /** S-50-4: the last performance, found again once the app was started again. */
    private val lastPerf = PerfOnPhone(vm)

    /** Pad Live is on the screen (set by its route): a controller's pads play its pads. */
    @Volatile var shown: Boolean = false

    /**
     * Lot B2: a MIDI command while Pad Live is shown: its pads (hit, let go) play the page shown.
     * True when taken (else it goes where it went before Pad Live).
     */
    fun midi(c: com.pocketstudio.app.midi.MidiCommand): Boolean {
        // A pad pressed here is let go here, even once Pad Live is closed.
        if (!shown && (c as? com.pocketstudio.app.midi.MidiCommand.PadUp)?.index !in held) return false
        return when (c) {
            is com.pocketstudio.app.midi.MidiCommand.Pad -> { midiPad(c.index, true, c.velocity); true }
            is com.pocketstudio.app.midi.MidiCommand.PadUp -> { midiPad(c.index, false); true }
            else -> false
        }
    }

    /** C18-live-48: the pad each of the controller's pads (0..15) holds down, until it is let go. */
    private val held = HashMap<Int, Int>()

    /**
     * Lot B2: a controller's pad [index] (0..15, as the screen's pads of the page shown) hit
     * ([down], [velocity]) or let go: played as a finger on that pad (its mode, its group).
     * Let go, it is the pad it pressed, whatever the page shown since.
     */
    fun midiPad(index: Int, down: Boolean, velocity: Float = 1f) {
        if (index !in 0 until PadLive.PAGE_SIZE) return
        val before = held.remove(index)?.also { fingers -= it }
        val pad = PadLive.pad(vm.project.value.padLive.shownPage, index)
        if (!down) return touch(before ?: pad, false, velocity)
        if (before != null && before != pad) touch(before, false)
        held[index] = pad
        touch(pad, true, velocity)
    }

    /** Tests: the pads the controller switched (in the engine's place). */
    internal var toggleForTest: ((Int) -> Unit)? = null

    /** Tests: the pack maker (no audio engine there). */
    internal var makerForTest: PackMaker? = null

    private fun toggle(pad: Int, velocity: Float = 1f) {
        toggleForTest?.let { it(pad); return }
        vm.toggleLive(pad, velocity)
    }

    /** A pad silenced by another of its group (C18-live-47): a hit still sounding stops, it is not struck again. */
    private fun cut(pad: Int) {
        toggleForTest?.let { it(pad); return }
        vm.cutLive(pad)
    }

    /**
     * A finger [down] on pad [pad] (any page), or up from it: what its mode says (see
     * [PadLive.touch]); starting, it first stops the others of its group. [velocity]: a
     * controller's pad strength (the screen: 1).
     */
    fun touch(pad: Int, down: Boolean, velocity: Float = 1f) {
        val pads = vm.project.value.live
        val again = if (down) !fingers.add(pad) else !fingers.remove(pad)
        val clip = pads.at(pad) ?: return
        // S-50-7: a second finger on a hit held that waits for its beat: the touch would take it back.
        if (down && again && PadLive.modeOf(clip) == PadMode.SHOT && vm.transport.value.playing && waits(pad)) return
        if (down) challenge.tapped(pad)
        val sounding = vm.padsSoundingNow()
        // Lot F15, LP-36: an armed take starts on a bar line that sounds; a « coup » alone, nothing playing, never makes one.
        if (down && sounding.isEmpty() && PadLive.modeOf(clip) == PadMode.SHOT && !vm.transport.value.playing) played.hitWithoutBars()
        if (PadLive.touch(clip, down, pad in sounding) != PadTouch.TOGGLE) return
        PadLive.choked(pads, pad, sounding).forEach { cut(it) }
        toggle(pad, velocity)
    }

    /**
     * V26-17: Pad Live's ▶. Nothing playing (no loop, no transport; a hit ringing out does not count), the scene alone may be silent
     * (the home « Live » project has none): ▶ also launches the first row of the page shown that
     * holds a loop, on the bar line of the playback it starts. Pads already playing (or ■): as before.
     */
    fun play() {
        val starts = !vm.transport.value.playing && !loopsSound()
        vm.togglePlay()
        if (!starts) return
        val page = vm.project.value.padLive.shownPage
        val pads = vm.project.value.live
        val row = (0 until PadLive.ROWS).firstOrNull { r ->
            (0 until PadLive.ROW_SIZE).any { pads.at(PadLive.pad(page, r * PadLive.ROW_SIZE + it))?.oneShot == false }
        } ?: return
        launchRow(page, row)
    }

    /** A loop or a held pad sounds or waits for its line (a hit ringing out does not count), as the screen's ▶ / ■ reads it. */
    private fun loopsSound(): Boolean {
        val pads = vm.project.value.live
        return vm.padsSoundingNow().any { pads.at(it)?.oneShot == false }
    }

    /** C18-live-33: a controller's ▶ does what the screen's does: ▶ ([play]), or ■ while something plays. True: it stopped. */
    fun playOrStop(): Boolean {
        if (stop()) return true
        play()
        return false
    }

    /** C18T-56, AIL-21: a keyboard's space bar: the ▶ of the screen shown, Pad Live's own ([playOrStop]) or the song's. */
    fun space() {
        if (shown) playOrStop() else vm.togglePlay()
    }

    /** C18-live-33: a controller's ■ does what the screen's does; false when nothing plays. */
    fun stop(): Boolean {
        if (vm.transport.value.playing) play() else if (loopsSound()) vm.cutEverything() else return false
        return true
    }

    /** The pads a finger (or a controller's key) is on. */
    private val fingers = HashSet<Int>()

    private fun waits(pad: Int): Boolean =
        NativeEngine.isAvailable && IntArray(NativeEngine.LIVE_PADS).also(NativeEngine::clipStatesNow).getOrNull(pad) == 1

    /** The engine's pads: 0 off, 1 waiting for its line, 2 playing (without an engine: as [RhythmViewModel.padsSoundingNow] says, playing). */
    private fun padStates(): IntArray {
        if (!NativeEngine.isNative) {
            val sounding = vm.padsSoundingNow()
            return IntArray(LivePads.ALL) { if (it in sounding) 2 else 0 }
        }
        return IntArray(NativeEngine.LIVE_PADS).also(NativeEngine::clipStates)
    }

    /** Tests: the rows launched (first pad, pads starting, pads stopping) in the engine's place. */
    internal var rowForTest: ((Int, List<Int>, List<Int>) -> Unit)? = null

    /**
     * Lot B2: row [row] (0..3) of page [page] launched together on the next bar line (its loops all
     * on: they stop). Starting, the others of their « un seul à la fois » groups stop first.
     */
    fun launchRow(page: Int, row: Int) {
        val pads = vm.project.value.live
        val first = PadLive.pad(page, row.coerceIn(0, PadLive.ROWS - 1) * PadLive.ROW_SIZE)
        val states = padStates()
        val playing = states.indices.filterTo(HashSet()) { states[it] == 2 }
        val waiting = states.indices.filterTo(HashSet()) { states[it] == 1 }
        val sounding = playing + waiting
        val plan = PadLive.rowLaunch(pads, first, playing, waiting)
        if (plan.starting.isEmpty() && plan.stopping.isEmpty()) return
        val left = PadLive.filledRow(pads, first) - PadLive.rowPads(pads, first).toSet()
        if (plan.starting.isNotEmpty()) {
            (plan.starting.flatMap { PadLive.choked(pads, it, sounding) } + left.filter { it in sounding }).filter { it !in plan.starting }.distinct().forEach { cut(it) }
        }
        rowForTest?.let { it(first, plan.starting, plan.stopping); return }
        if (plan.starting.isEmpty() && left.isNotEmpty()) return plan.stopping.forEach { toggle(it) }
        // One order for the whole row, or its pads could start a bar apart: the engine launches every
        // loaded pad of it, so those a group leaves out go in silent and are switched off right after.
        if (NativeEngine.isAvailable) left.forEach { muteForRow(it, pads.at(it)!!) }
        vm.launchLiveRow(first, PadLive.ROW_SIZE, plan.starting, plan.stopping)
        if (NativeEngine.isAvailable) left.forEach { outOfRow(it, pads.at(it)!!) }
    }

    /**
     * Pad [pad], left out of the row about to leave: a loop (a waiting one goes off at a touch) nobody hears, should
     * the engine start it before [outOfRow]: it fades in over the longest time. Its volume stays: the end of its last
     * sound may still ring.
     */
    private fun muteForRow(pad: Int, clip: LiveClip) {
        NativeEngine.setClipParams(pad, clip.beats, false, clip.gain)
        NativeEngine.setClipSound(pad, clip.pitch.toFloat(), clip.reverse, LiveClip.MAX_ATTACK, 0f)
    }

    /** The row launched: pad [pad] goes off, its settings are its own again. */
    private fun outOfRow(pad: Int, clip: LiveClip) {
        NativeEngine.toggleClip(pad)
        NativeEngine.setClipParams(pad, clip.beats, clip.oneShot, clip.gain)
        NativeEngine.setClipSound(pad, clip.pitch.toFloat(), clip.reverse, clip.attack, clip.release)
    }

    /**
     * Lot B2: pad [pad]'s own sound: [pitch] semitones, [reverse], [attack] and [release] seconds
     * (null: unchanged). A slider's moves make one undo step.
     */
    fun setSound(pad: Int, pitch: Int? = null, reverse: Boolean? = null, attack: Float? = null, release: Float? = null) {
        val key = when {
            attack != null -> "padlive-attack-$pad"
            release != null -> "padlive-release-$pad"
            else -> null
        }
        vm.editLive(pad, key) { c ->
            c.copy(pitch = pitch ?: c.pitch, reverse = reverse ?: c.reverse, attack = attack ?: c.attack, release = release ?: c.release)
        }
    }

    /** The page shown (A to D): not an edit, never undone, kept with the project. */
    fun setPage(page: Int) {
        val p = page.coerceIn(0, PadLive.PAGES - 1)
        if (vm.project.value.padLive.page == p) return
        vm.session.editQuietly { it.copy(padLive = it.padLive.copy(page = p)) }
    }

    /** The name field of pad [pad]'s sound [file] is open: the name it [had] then. */
    private class Typing(val pad: Int, val file: String, val had: String)

    private var typing: Typing? = null

    /** The name field of pad [pad] opens: left empty, the pad takes back the name it has now. */
    fun nameOpen(pad: Int) {
        typing = vm.project.value.live.at(pad)?.let { Typing(pad, it.file, it.name) }
    }

    /** The name field is closed: what is typed next starts from the name the pad has then. */
    fun nameDone() {
        typing = null
    }

    /**
     * LP-34: pad [pad] named [name]; none: it takes back the one it had when its field opened ([nameOpen]; C18-live-60: wiped letter
     * by letter, it kept the first letter). What is typed makes one undo step.
     */
    fun rename(pad: Int, name: String) {
        val clip = vm.project.value.live.at(pad) ?: return
        val had = typing?.takeIf { it.pad == pad && it.file == clip.file }?.had ?: clip.name
        val kept = name.trim().take(PAD_NAME_MAX).ifEmpty { had }
        if (clip.name == kept) return
        com.pocketstudio.app.session.PadLooks.renamed(clip, kept)
        vm.editLive(pad, "padlive-name-$pad") { it.copy(name = kept) }
    }

    /** C18-live-58, S-26-3: each pad's length as a loop, kept while it is a « coup » or held, and once the app is closed. */
    private val lengths = PadLengths(vm)

    /** The sheet's length: [beats] chosen for pad [pad]; one beat touched there is a choice, « Boucle » keeps it. */
    fun setBeats(pad: Int, beats: Int) {
        val clip = vm.project.value.live.at(pad)
        // Held, a longer one is read on the pad itself: « Annuler » takes it back with the pad.
        if (clip != null && (beats == 1 || PadLive.modeOf(clip) == PadMode.LOOP)) lengths.keep(pad, clip.file, beats)
        vm.setLiveBeats(pad, beats)
    }

    fun setMode(pad: Int, mode: PadMode) {
        val clip = vm.project.value.live.at(pad) ?: return
        if (PadLive.modeOf(clip) == mode) return
        // A held pad sounds only under a finger: leaving « tenir », or becoming it (C18-live-64), it stops first.
        if ((clip.hold || mode == PadMode.HOLD) && pad in vm.padsSoundingNow()) cut(pad)
        val bar = vm.project.value.beatsPerBar
        val was = PadLive.modeOf(clip)
        val known = lengths.of(pad, clip.file)
        // Held for more than one beat, or a loop: the length it shows. One beat held may come from a « coup ».
        val length = if (was == PadMode.LOOP || was == PadMode.HOLD && (clip.beats > 1 || known == null)) clip.beats else known
        lengths.keep(pad, clip.file, length ?: PadLengths.A_BAR)
        vm.editLive(pad) {
            val made = PadLive.withMode(it, mode, bar)
            when {
                mode == PadMode.SHOT || length == null -> made
                length != PadLengths.A_BAR -> made.copy(beats = length)
                mode == PadMode.LOOP -> made.copy(beats = bar)
                else -> made
            }
        }
    }

    fun setGroup(pad: Int, group: Int) = vm.editLive(pad) { PadLive.withGroup(it, group) }

    /**
     * Pack [id] on the page shown: its sounds made at the project's tempo, then put on the page in
     * one undo step (the page's sounds before come back with « Annuler »). [fete]: the ready-to-play
     * set ([LiveStarter], « Fête »), made by the sound library.
     */
    fun loadPack(id: String, quiet: Boolean = false, fete: suspend (Double) -> Map<Int, Pair<Pcm, Int>>) =
        loadPack(id, quiet, vm.project.value.padLive.shownPage, fete)

    private fun loadPack(id: String, quiet: Boolean, page: Int, fete: suspend (Double) -> Map<Int, Pair<Pcm, Int>>) {
        val pack = PadLive.pack(id) ?: return
        // Relecture tour 1, M3: a pack touched while a page fills on its own is taken (that filling
        // stops), never dropped; one touched while another of the user's is made waits for nothing.
        val before = packJob?.takeIf { it.isActive }
        if (before != null && (quiet || !packQuiet)) return
        // S-26-4: the page whose filling stops for this pack is filled after it.
        filling?.takeIf { before != null && it != page }?.let { toFill.getOrPut(it) { fete } }
        packQuiet = quiet
        filling = page.takeIf { quiet }
        // A page filled on its own does not take away the words of the pack that failed before it.
        if (!quiet) _said.value = null
        val job = vm.viewModelScope.launch {
            before?.cancelAndJoin()
            _busy.value = tr("Préparation du pack %s…", packName(pack))
            try {
                val p = vm.project.value
                val maker = makerForTest ?: EnginePackMaker(vm, fete)
                val sounds = maker.make(pack, p.tempoBpm, p.beatsPerBar)
                if (sounds.isEmpty()) {
                    AppLog.add("Pack ${pack.id} : aucun son")
                    notLoaded(pack)
                    return@launch
                }
                val clips = arrayOfNulls<LiveClip>(PadLive.PAGE_SIZE)
                for (s in sounds) {
                    if (s.slot !in 0 until PadLive.PAGE_SIZE) continue
                    val (sample, prepared) = withContext(Dispatchers.IO) { vm.padSamples.add(s.pcm, s.name) }
                    vm.padSamples.register(prepared)
                    clips[s.slot] = s.clip(sample.file)
                }
                // C18-live-134: a sound put on the page while the pack was made is the user's: it stays.
                fun mine(q: com.pocketstudio.model.Project, slot: Int): LiveClip? =
                    q.live.at(PadLive.pad(page, slot))?.takeIf { it != p.live.at(PadLive.pad(page, slot)) }
                // The page's pads that sound stop: their sounds are being replaced.
                val sounding = vm.padsSoundingNow()
                // A « coup » ringing is cut: toggled, it was struck again and its new sound played (C18-live-98).
                (0 until PadLive.PAGE_SIZE).filter { mine(vm.project.value, it) == null }.map { PadLive.pad(page, it) }.filter { it in sounding }
                    .forEach { if (vm.project.value.live.at(it)?.oneShot == true) vm.cutLive(it) else toggle(it) }
                val put = { q: com.pocketstudio.model.Project ->
                    q.copy(live = PadLive.placed(q.live, page, clips.mapIndexed { slot, c -> mine(q, slot) ?: c }), padLive = q.padLive.withPack(page, id))
                }
                // A page filled on its own ([fillShownPage]) is not an undo step: it is put in every
                // step (relecture tour 1, M3: « Annuler » of an older step took it away), wherever the
                // page is still empty and never had a pack.
                if (quiet) vm.session.editEverywhere { q -> if (PadLive.filled(q.live, page) > 0 || q.padLive.packOf(page).isNotEmpty()) q else put(q) }
                else vm.session.edit(transform = put)
                vm.pushLive()
                AppLog.add("Pack ${pack.id} sur la page ${PadLive.PAGE_NAMES[page]} : ${sounds.size} sons")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                AppLog.add("Pack ${pack.id} : échec (${e.message ?: e.javaClass.simpleName})")
                notLoaded(pack)
            } catch (e: OutOfMemoryError) {
                AppLog.add("Pack ${pack.id} : mémoire insuffisante")
                notLoaded(pack)
            } finally {
                _busy.value = null
                // Lot F15, LP-03: a challenge waiting for its « coup » pads starts once the pack brought them.
                challenge.refresh()
            }
        }
        packJob = job
        // C18-live-49, S-26-4: the pages opened meanwhile get their own pack now, the one shown first.
        job.invokeOnCompletion {
            vm.viewModelScope.launch {
                while (packJob === job && toFill.isNotEmpty()) {
                    val next = vm.project.value.padLive.shownPage.takeIf { it in toFill } ?: toFill.keys.first()
                    toFill.remove(next)?.let { fillPage(next, it) }
                }
            }
        }
    }

    /** The page the pack being made fills on its own (null: a pack the user chose). */
    private var filling: Int? = null

    /** The pages that asked for their pack while another one was made ([fillShownPage]): asked again after it, even left. */
    private val toFill = LinkedHashMap<Int, suspend (Double) -> Map<Int, Pair<Pcm, Int>>>()

    private val _said = MutableStateFlow<String?>(null)
    /** C18-live-50: a pack that could not be loaded, for the screen's message line (null: nothing to say). */
    val said: StateFlow<String?> = _said.asStateFlow()

    /** [said] was read. */
    fun saidShown() {
        _said.value = null
    }

    private fun notLoaded(pack: PadLive.Pack) {
        _said.value = tr("Le pack %s ne s'est pas chargé. Choisis-le encore pour réessayer.", packName(pack))
    }

    /**
     * Audit ultra round 1, n° 5 (four testers met pages of « + »): in the home's « Live » project, a
     * page B to D shown empty for the first time gets its pack ([PadLive.FIRST_PACKS]), not an undo
     * step. A page the user emptied keeps its pack's name: it is not filled again.
     */
    fun fillShownPage(fete: suspend (Double) -> Map<Int, Pair<Pcm, Int>>) = fillPage(vm.project.value.padLive.shownPage, fete)

    private fun fillPage(page: Int, fete: suspend (Double) -> Map<Int, Pair<Pcm, Int>>) {
        val p = vm.project.value
        if (!p.padLive.home || page == 0 || PadLive.filled(p.live, page) > 0 || p.padLive.packOf(page).isNotEmpty()) return
        if (packJob?.isActive == true) {
            // Back on the page being filled: its pack is on its way.
            if (filling != page) toFill[page] = fete
            return
        }
        PadLive.FIRST_PACKS.getOrNull(page)?.let { loadPack(it, quiet = true, page = page, fete = fete) }
    }

    /**
     * Tour 6, padlive2 (P3, control seat A b #49: a first perf of 4 bars, then a take of 0:01, and the « Live » project
     * falls to « 1 mes. »): Pad Live's ● [record]. Pad Live has no « Nouvelle version » / « Ajouter à la suite » to
     * show, so a take after one already in the song goes after it and the project keeps its length; the first take
     * still replaces the new project's empty song. Ready (or a take done): the choice is made here, never while armed.
     */
    fun record(record: () -> Unit) {
        val take = vm.take.value
        if (take is com.pocketstudio.app.live.TakeUi.Ready || take is com.pocketstudio.app.live.TakeUi.Done) {
            val p = vm.project.value
            vm.setTakeAppend(p.liveTake.isNotEmpty() && p.song.isNotEmpty())
        }
        record()
        // « Fin » (LP-09): the set is over, so the playback and the pads stop with it.
        if (take is com.pocketstudio.app.live.TakeUi.Recording && !vm.take.value.running) vm.cutEverything()
    }
}

/**
 * S-50-4: the performance [KeptPerf] offers again, noted on the phone too (its place in the song, and the song it is the
 * one of): it is still there, with its own length, once the app was started again. ✕ or another take ends it.
 */
private class PerfOnPhone(private val vm: RhythmViewModel) {
    private val file = File(File(vm.store.folder(vm.projectId), KeptTake.FOLDER), "perf.txt")
    private var closing: Job? = null

    init {
        val song = vm.project.value.song
        if (file.isFile) {
            // Still in memory when its project is opened again in the same run: its ✕ ends the file too.
            val known = KeptPerf.follow(vm.projectId, TakeUi.Ready, song) != null
            val done = if (known) null else read(song)
            if (done != null) KeptPerf.note(vm.projectId, done, song)
            if (known || done != null) untilClosed(song) else erase()
        }
        // Not at once: this is made while its project is still being opened.
        vm.viewModelScope.launch(Dispatchers.Main) {
            vm.take.collect { take ->
                if (take is TakeUi.Done) {
                    val now = vm.project.value.song
                    KeptPerf.note(vm.projectId, take, now)
                    write(take, now)
                    untilClosed(now)
                } else if (take.running) {
                    closing?.cancel()
                    erase()
                }
            }
        }
    }

    private fun untilClosed(song: List<SongPart>) {
        closing?.cancel()
        closing = vm.viewModelScope.launch(Dispatchers.Main) {
            snapshotFlow { KeptPerf.follow(vm.projectId, TakeUi.Ready, song) }.first { it == null }
            erase()
        }
    }

    private fun keyOf(song: List<SongPart>): String {
        val said = song.joinToString("\n") { "${it.scene} ${it.repeats} ${it.muted.sorted()} ${it.play.toSortedMap()} ${it.from.toSortedMap()} ${it.bars}" }
        return java.security.MessageDigest.getInstance("SHA-256").digest(said.toByteArray()).joinToString("") { "%02x".format(java.util.Locale.ROOT, it) }
    }

    private fun read(song: List<SongPart>): TakeUi.Done? = try {
        val said = file.readText().split(' ')
        if (said.last() != keyOf(song)) null else TakeUi.Done(said[0].toInt(), said[1].toInt(), said[2].toInt())
    } catch (e: Exception) {
        AppLog.add("Pad Live : dernière perf illisible (${e.message ?: e.javaClass.simpleName})")
        null
    }

    private fun write(done: TakeUi.Done, song: List<SongPart>) = ClosingSaves.launch {
        val dir = file.parentFile
        // The project itself is gone (thrown away meanwhile): never made again.
        if (dir?.parentFile?.isDirectory == true) try {
            KeptTake.alone {
                dir.mkdirs()
                file.writeText("${done.parts} ${done.settings} ${done.firstPart} ${keyOf(song)}")
            }
        } catch (e: java.io.IOException) {
            AppLog.add("Pad Live : dernière perf pas notée (${e.message ?: e.javaClass.simpleName})")
        }
    }

    private fun erase() = ClosingSaves.launch {
        KeptTake.alone {
            file.delete()
            file.parentFile?.delete()  // only when empty: a take waits in it otherwise
        }
    }
}

/**
 * C18-live-58, S-26-3: the length « Boucle » gives back to each pad, kept while it is a « coup » or held. The loops seen
 * tell it (« Annuler » brings back the pads of before, so their lengths too), and it is noted beside the project's sounds.
 */
private class PadLengths(private val vm: RhythmViewModel) {
    private val file = File(File(vm.store.folder(vm.projectId), KeptTake.FOLDER), "lengths.txt")
    private val known = HashMap<Int, Pair<String, Int>>()

    /** The pads whose length is on the phone: those whose mode or length was changed. */
    private val noted = HashSet<Int>()

    /** The last lines to write, whichever write comes last. */
    @Volatile private var lines = ""

    init {
        if (file.isFile) try {
            file.readLines().map { it.split(' ', limit = 3) }.forEach { (pad, beats, sound) -> known[pad.toInt()] = sound to beats.toInt(); noted += pad.toInt() }
        } catch (e: Exception) {
            AppLog.add("Pad Live : longueurs des pads illisibles (${e.message ?: e.javaClass.simpleName})")
        }
        vm.viewModelScope.launch(Dispatchers.Main) {
            var seen: LivePads? = null
            vm.project.collect { p ->
                if (p.live === seen) return@collect
                seen = p.live
                p.live.all.forEachIndexed { pad, clip ->
                    if (clip == null || PadLive.modeOf(clip) != PadMode.LOOP) return@forEachIndexed
                    val length = clip.file to clip.beats
                    if (known.put(pad, length) != length && pad in noted) note()
                }
            }
        }
    }

    /** Pad [pad]'s length as a loop with the sound [sound] ([A_BAR]: a « coup » nobody gave a length; null: never seen). */
    fun of(pad: Int, sound: String): Int? = known[pad]?.takeIf { it.first == sound }?.second

    fun keep(pad: Int, sound: String, beats: Int) {
        known[pad] = sound to beats
        noted += pad
        note()
    }

    private fun note() {
        val live = vm.project.value.live
        lines = noted.mapNotNull { i -> known[i]?.takeIf { live.at(i)?.file == it.first }?.let { "$i ${it.second} ${it.first}" } }.joinToString("\n")
        ClosingSaves.launch { write() }
    }

    @Synchronized private fun write() {
        val dir = file.parentFile
        // The project itself is gone (thrown away meanwhile): never made again.
        if (dir?.parentFile?.isDirectory == true) try {
            KeptTake.alone {
                dir.mkdirs()
                file.writeText(lines)
            }
        } catch (e: java.io.IOException) {
            AppLog.add("Pad Live : longueurs des pads pas notées (${e.message ?: e.javaClass.simpleName})")
        }
    }

    companion object {
        const val A_BAR = 0
    }
}

/**
 * The packs as the phone makes them: « Fête » is the ready-to-play set of the sound library
 * ([fete]); a style's pack renders one loop per track of a song the assistant builds in that style
 * (as [LivePadPlan] does for a song), offline on a private engine, then its party hits.
 */
private class EnginePackMaker(private val vm: RhythmViewModel, private val fete: suspend (Double) -> Map<Int, Pair<Pcm, Int>>) : PackMaker {
    override suspend fun make(pack: PadLive.Pack, bpm: Double, beatsPerBar: Int): List<PackSound> {
        if (!NativeEngine.isAvailable) return emptyList()
        val style = pack.style ?: return fete(bpm).mapNotNull { (i, made) ->
            val pad = LiveStarter.PADS.getOrNull(i) ?: return@mapNotNull null
            val (pcm, beats) = made
            PackSound(i, pcm, pad.name) { file ->
                LiveClip(file, pad.name, if (pad.oneShot) 1 else beats, pad.oneShot, pad.gain, bpm = if (pad.oneShot) 0.0 else bpm)
            }
        }
        val out = ArrayList<PackSound>()
        // Audit ultra round 1, n° 5: the style with its kit and its parts (built empty, a pack had only its hits).
        val song = PadLive.packSong(pack, bpm, beatsPerBar) ?: return out
        for (spec in packLoops(song, PadLive.MAX_LOOPS)) {
            if (out.size >= PadLive.MAX_LOOPS) break
            val view = song.stemView(spec.key, spec.scene)
            // Whole bars, within the longest loop a pad plays (C18-live-117: 16 bars of 5 beats are more).
            val bars = if (spec.oneShot) spec.bars else spec.bars.coerceAtMost(LivePads.MAX_BEATS / song.beatsPerBar)
            val frames = OfflineExport.framesFor(bars, song.tempoBpm, song.beatsPerBar)
            val tail = if (spec.oneShot) OfflineExport.SAMPLE_RATE * 2L else OfflineExport.SAMPLE_RATE / 2L
            val job = finishOrRelease(Dispatchers.IO, OfflineExport::close) { OfflineExport() }!!
            val data = try {
                NativeEngine.captureInto(job) {
                    vm.syncEngine(view)
                    NativeEngine.setMetronome(false)
                    NativeEngine.setLoudnessTarget(null)
                }
                withContext(Dispatchers.Default) { job.renderToArray(frames, tail) }
            } finally {
                // Native instruments share reference counts: freed on the main thread only.
                withContext(NonCancellable + Dispatchers.Main) { job.close() }
            }
            if (data.isEmpty()) continue
            val audio = withContext(Dispatchers.Default) {
                if (spec.oneShot) SoundLibraryViewModel.trimSilence(data) else SoundLibraryViewModel.loopOf(data, frames)
            }
            if (audio.none { abs(it) > SILENT }) continue
            val beats = bars * song.beatsPerBar
            val slot = out.size
            out += PackSound(slot, Pcm(audio, 2, OfflineExport.SAMPLE_RATE), spec.name) { file ->
                LiveClip(file, spec.name, if (spec.oneShot) 1 else beats, spec.oneShot, bpm = if (spec.oneShot) 0.0 else song.tempoBpm)
            }
        }
        pack.hits.forEachIndexed { i, hit ->
            val pcm = partySound(vm.getApplication(), hit.party) ?: return@forEachIndexed
            out += PackSound(PadLive.HITS_FROM + i, pcm, PadLive.soundName(hit)) { file -> PadLive.hitClip(hit, file) }
        }
        return out
    }

    private companion object {
        const val SILENT = 1e-4f
    }
}

/**
 * Lot F43, LP-04: the loops a style's pack renders, in order, while its page's loop rows are not full ([max]): what
 * [LivePadPlan] takes from the song, then each looping track's other parts (another scene where it plays something
 * else, the ones heard longest first, « Batterie 2 »…), taken in turn from each track. More than [max] when the song
 * has them: a loop that renders silent is skipped and the next one takes its pad.
 */
internal fun packLoops(song: com.pocketstudio.model.Project, max: Int): List<com.pocketstudio.model.LivePadSpec> {
    val base = LivePadPlan.of(song, max)
    if (base.size >= max) return base
    val scenes = song.allScenes
    fun part(key: String, scene: Int): Any? {
        val s = scenes.getOrNull(scene) ?: return null
        return when {
            key == com.pocketstudio.model.SongPart.DRUMS -> s.drums
            key == com.pocketstudio.model.SongPart.ACID -> s.acid
            key == "inst:0" -> s.synthNotes
            key.startsWith("inst:") -> s.trackNotes[key.removePrefix("inst:").toIntOrNull()]
            else -> null
        }
    }
    val heard = HashMap<Int, Int>()
    song.song.forEach { p -> heard[p.scene] = (heard[p.scene] ?: 0) + song.partSteps(p) }
    val bar = song.stepsPerBar.coerceAtLeast(1)
    // Each looping track's other parts, the ones heard longest first, each sounding unlike those already taken.
    val more = base.filter { it.key != null && !it.oneShot }.map { spec ->
        val key = spec.key!!
        val taken = mutableListOf(part(key, spec.scene))
        scenes.indices
            .filter { it != spec.scene && song.cellHasContent(key, it) }
            .sortedWith(compareByDescending<Int> { heard[it] ?: 0 }.thenBy { it })
            .filter { scene -> part(key, scene).let { p -> p != null && p !in taken }.also { if (it) taken += part(key, scene) } }
            .mapIndexed { i, scene ->
                val bars = ((song.slotLoopSteps(key, scene) + bar - 1) / bar).coerceIn(1, LivePadPlan.MAX_LOOP_BARS)
                com.pocketstudio.model.LivePadSpec(key, scene, bars, false, "${spec.name} ${i + 2}")
            }
    }
    val out = base.toMutableList()
    var round = 0
    while (more.any { round < it.size }) {
        more.forEach { it.getOrNull(round)?.let(out::add) }
        round++
    }
    return out
}

/** A party sound of the app ([PartySounds]): its asset copied once to the cache (the decoder reads files), then decoded. */
internal suspend fun partySound(app: Application, id: String): Pcm? = withContext(Dispatchers.IO) {
    val sound = PartySounds.byId(id) ?: return@withContext null
    runCatching {
        val dir = File(app.cacheDir, "party").apply { mkdirs() }
        val file = File(dir, "${sound.id}.ogg")
        if (!file.isFile || file.length() == 0L) {
            // Written aside then renamed: a copy cut short is never read as the sound.
            val part = File(dir, "${sound.id}.padlive.part")
            app.assets.open(sound.asset).use { input -> part.outputStream().use { input.copyTo(it) } }
            if (!part.renameTo(file)) error("rename")
        }
        AudioDecoder.decode(app, Uri.fromFile(file))
    }.onFailure { AppLog.add("Son de fête illisible ${sound.id} : ${it.message}") }.getOrNull()
}
