package com.pocketstudio.app.rhythm

import android.app.Application
import android.net.Uri
import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.audio.AudioDecoder
import com.pocketstudio.app.audio.finishOrRelease
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.MEASURE_SECONDS
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.REFERENCE_SECONDS
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.SOLO_SECONDS
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.matchLoudness
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.Layers
import com.pocketstudio.model.Project
import com.pocketstudio.model.allLayers
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.layersOf
import com.pocketstudio.model.partHeard
import com.pocketstudio.model.partSteps
import com.pocketstudio.model.sceneSteps
import com.pocketstudio.model.switchScene
import com.pocketstudio.model.track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// What the guide edits, waits for, renders and measures. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** « Tuto de A à Z »'s « Montre-moi »: [transform] as one undo step, what plays following as after a Guide's edit. */
internal fun RhythmViewModel.tutoEditBody(transform: Project.() -> Project) {
    val before = project.value
    session.edit(tag = "tuto") { it.transform() }
    val wanted = project.value.scene
    if (wanted != before.scene) followEditedScene(wanted)
    afterGuideEdit(before)
    // Lot 6, N25 (seat B b-suite #178): « Aller dans la partie « Build-up » » while the song plays: the screens
    // following the song took the part back at the next swap. It is picked as a touch on it does: it loops from the
    // next bar (the editors say « … arrive à la prochaine mesure »), shown from then on.
    val heard = heardScene
    if (wanted != before.scene && _transport.value.playing && NativeEngine.isAvailable && _followSong.value && heard != null && heard != wanted) {
        if (project.value.scene != heard) session.showQuietly { it.switchScene(heard) }
        selectScene(wanted)
    }
}

/**
 * After a Guide's step: nothing for the engine when only the Guide's own state changed (a card
 * skipped, a note); otherwise what plays follows as after an undo (the mixer, the part playing
 * with its muted tracks, the next part staged again), and more long effects than the engine
 * holds are said (the Guide refuses to add them; one already over stays said).
 */
internal fun RhythmViewModel.afterGuideEdit(before: Project) {
    val now = project.value
    if (now.copy(guide = before.guide) == before) return
    guideSyncs++
    followPlaybackAfterHistory(sceneHeard(), before)
    warnLongFxOverLimit(before)
    // G3: a layer brought back from a track's sheet: its instrument and its General MIDI sound come back too.
    if (now.allLayers != before.allLayers) {
        loadTrackFonts()
        loadMultiBanks()
    }
}

/**
 * Report 3, BenStudio Test 0.22.1: an engine reading is published at the start of the next step of the app's shared
 * grid of what moves ([com.pocketstudio.ui.MOVING_PERIOD_NS], [every] steps: 1 = about 30 a second), so the frame
 * that shows it is the one on which the lights move anyway, never a frame drawn for it alone.
 */
internal suspend fun RhythmViewModel.awaitMovingStep(every: Int = 1) {
    // Rounded up: the reading lands just after the step starts, never just before it (twice in one step).
    // The main Handler counts whole ms and can wake up to 1 ms early: 2 ms of margin keeps the wake in the new step.
    kotlinx.coroutines.delay((com.pocketstudio.ui.nanosToMovingStep(every = every) + 999_999L) / 1_000_000L + 2L)
}

/** The meters' pace (20 readings a second, as before: two steps of the grid in three), on the grid all the same. */
internal suspend fun RhythmViewModel.awaitMeterStep() {
    do awaitMovingStep() while (Math.floorMod(com.pocketstudio.ui.movingStepOf(System.nanoTime()), 3L) == 2L)
}

/**
 * « Écouter avec / sans cette couche », offline: [bars] bars of what plays (the part shown, or
 * the loop), rendered twice by a private engine as an export renders it, with every sound of
 * track [id] and without its layer [index] ([Layers.OWN]: without its own sound), the louder of
 * the two brought down to the other's loudness (the same LUFS: the ear judges the sound, not the
 * level). Interleaved stereo at [OfflineExport.SAMPLE_RATE]: (with, without); null when it cannot.
 * Main thread (the description), the renders on a worker.
 */
internal suspend fun RhythmViewModel.renderLayerABBody(id: Int, index: Int, bars: Int): Pair<FloatArray, FloatArray>? {
    val count = project.value.layersOf(id).size
    if (!NativeEngine.isAvailable || count == 0 || (index != Layers.OWN && index !in 0 until count)) return null
    // As an export: the sounds in first (no synth stand-in), then the part shown.
    awaitSoundsLoaded()
    val p = project.value
    if (p.layersOf(id).size != count) return null
    val frames = OfflineExport.framesFor(bars, p.tempoBpm, p.beatsPerBar)
    val with = renderOffline(p, frames) { NativeEngine.setLayerListen(id, NativeEngine.LISTEN_ALL) } ?: return null
    val without = renderOffline(p, frames) { NativeEngine.setLayerListen(id, Layers.without(index)) } ?: return null
    return matchLoudness(with, without)
}

/**
 * The Guide's « écouter avec / sans » (docs/PLAN-GUIDE.md §4.3): the song's first Drop (else
 * Refrain; else its first part, else the scene shown) as [with] and as [without] play it, up to
 * [maxBars] bars each, rendered offline as an export renders it, the louder brought down to the
 * other's loudness. (with, without), interleaved stereo at [OfflineExport.SAMPLE_RATE]; null
 * when it cannot (no engine). Main thread (the descriptions), the renders on a worker.
 */
internal suspend fun RhythmViewModel.renderGuideABBody(with: Project, without: Project, maxBars: Int): Pair<FloatArray, FloatArray>? {
    guideRenderForTest?.let { return it(with, without) }
    if (!NativeEngine.isAvailable) return null
    awaitSoundsLoaded()
    val a = renderGuidePeak(with, maxBars) ?: return null
    val b = renderGuidePeak(without, maxBars) ?: return null
    return matchLoudness(a, b)
}

/**
 * « Tuto de A à Z »'s « Écouter l'exemple »: [p] (a sandbox made from the course's target, never
 * the open project) as the Guide's listenings hear it, up to [maxBars] bars, rendered offline.
 */
internal suspend fun RhythmViewModel.renderExampleBody(p: Project, maxBars: Int, minBars: Int): FloatArray? {
    guideRenderForTest?.let { return it(p, p)?.first }
    if (!NativeEngine.isAvailable) return null
    awaitSoundsLoaded()
    return renderGuidePeak(p, maxBars, minBars)
}

/** C18-rythme-313: the demonstration under way was left by a change: its next frames are neither shown nor heard, until it ends. */
private val demosLeft = java.util.WeakHashMap<RhythmViewModel, Boolean>()

/** A change, an undo or a redo during « Montre-moi »: the project itself back first (see ProjectSession.beforeChange). */
internal fun RhythmViewModel.endTutoDemoShown() {
    val before = tutoDemoBefore ?: return
    tutoDemoBefore = null
    demosLeft[this] = true
    val shown = project.value
    session.showQuietly { before }
    session.saveAs = null
    // C18-rythme-313: the engine too, or the demonstration went on being heard.
    if (before.tracks != shown.tracks || before.synthTrackName != shown.synthTrackName) loadTrackFonts()
    syncEngine()
}

/**
 * « Montre-moi » of the tutorial: [frame] shown and heard as it is (the screens and the engine
 * follow), never written to disk nor kept in « Annuler »; null: the project as it was before
 * the first frame, at once.
 */
internal fun RhythmViewModel.tutoDemoBody(frame: Project?) {
    if (frame == null) demosLeft.remove(this) else if (demosLeft[this] == true) return
    if (frame != null) {
        val before = tutoDemoBefore ?: project.value.also { b ->
            tutoDemoBefore = b
            // A save meanwhile writes the project as it was, never the demonstration.
            session.saveAs = { b }
        }
        session.showQuietly { frame }
        if (before.tracks != frame.tracks || before.synthTrackName != frame.synthTrackName) loadTrackFonts()
    } else {
        val before = tutoDemoBefore ?: return
        tutoDemoBefore = null
        session.showQuietly { before }
        session.saveAs = null
    }
    syncEngine()
}

/** What a frame of « Montre-moi » sounds: a pad, or notes on a track (as the keys play them, a moment). */
internal fun RhythmViewModel.tutoDemoSoundBody(sound: com.pocketstudio.model.tuto.TutoSound) {
    if (!NativeEngine.isAvailable || _transport.value.playing || demosLeft[this] == true) return
    sound.lane?.let { NativeEngine.triggerPad(it, 0.9f) }
    val id = sound.track ?: return
    sound.pitches.forEach { NativeEngine.synthNoteOn(it, 0.8f, id) }
    viewModelScope.launch {
        kotlinx.coroutines.delay(180)
        sound.pitches.forEach { NativeEngine.synthNoteOff(it, id) }
    }
}

/** The song's first Drop (else Refrain, else its first part, else the scene shown), up to [maxBars] bars, as the Guide's listenings hear it. */
internal suspend fun RhythmViewModel.renderGuidePeak(p: Project, maxBars: Int = 8, minBars: Int = 1): FloatArray? {
    val part = com.pocketstudio.model.FirstListen.firstMain(p).coerceAtLeast(0)
    val steps = p.song.getOrNull(part)?.let { p.partSteps(it) } ?: p.sceneSteps(p.scene)
    // A loop of one bar (the kick alone) goes round [minBars] times: an example heard, not a blip.
    val bars = (steps / p.stepsPerBar.coerceAtLeast(1)).coerceIn(minBars.coerceAtMost(maxBars), maxBars)
    return renderOffline(p.partHeard(part), OfflineExport.framesFor(bars, p.tempoBpm, p.beatsPerBar)) {}
}

/** S-72-1: « Mr. Oizo » and « v1.2 » keep their whole name: only a sound file's ending goes ([PadSamples.nameFrom] knows them). */
private fun withoutSoundEnding(file: String): String =
    if (PadSamples.nameFrom("x." + file.substringAfterLast('.', "")) == "x") file.substringBeforeLast('.') else file

/** An audio file picked as the reference: its loudest 16 s, decoded off the main thread. False when it does not read. */
internal suspend fun RhythmViewModel.loadGuideReferenceBody(uri: Uri): Boolean {
    val app = getApplication<Application>()
    val name = withContext(Dispatchers.IO) { displayName(app, uri) }?.let(::withoutSoundEnding)?.takeIf { it.isNotBlank() } ?: tr("Morceau choisi")
    val excerpt = runCatching {
        withContext(Dispatchers.IO) { com.pocketstudio.app.guide.GuideChecks.loudestExcerpt(AudioDecoder.decode(app, uri), REFERENCE_SECONDS) }
    }.getOrNull()?.takeIf { it.size >= 2 * OfflineExport.SAMPLE_RATE } ?: return false
    _guideReference.value = com.pocketstudio.app.guide.GuideReference(name, excerpt)
    return true
}

/**
 * G4: a check of stage 6 heard (docs/PLAN-GUIDE.md §3.5): [name] "mono" (the first Drop in stereo,
 * then folded to mono, as it is: what fades away is the point), "phone" (as it is, then through a
 * phone's speaker, at the same loudness), "reference" (the Drop, then the reference's loudest
 * passage, at the same loudness). Null when it cannot (no engine, no reference).
 */
internal suspend fun RhythmViewModel.renderGuideCheckBody(name: String, p: Project): com.pocketstudio.app.guide.GuideCheckTakes? {
    if (!NativeEngine.isAvailable) return null
    val ref = if (name == "reference") _guideReference.value ?: return null else null
    awaitSoundsLoaded()
    val peak = renderGuidePeak(p) ?: return null
    val checks = com.pocketstudio.app.guide.GuideChecks
    return withContext(Dispatchers.Default) {
        when (name) {
            "mono" -> com.pocketstudio.app.guide.GuideCheckTakes(peak, checks.mono(peak), matched = false)
            "phone" -> matchLoudness(peak, checks.phone(peak)).let { (a, b) -> com.pocketstudio.app.guide.GuideCheckTakes(a, b, matched = true) }
            "reference" -> {
                val diff = (checks.lufs(ref!!.excerpt) ?: 0.0) - (checks.lufs(peak) ?: 0.0)
                matchLoudness(peak, ref.excerpt).let { (a, b) -> com.pocketstudio.app.guide.GuideCheckTakes(a, b, matched = true, louderDb = diff.toFloat()) }
            }
            else -> null
        }
    }
}

/**
 * G4: the Guide's measures of [p] (stage 6): the loudness of each kind of section (its last part,
 * the master's target left out as the « Sans / Avec » does), each track heard alone in the first
 * peak (the kick and the instruments), what the peak loses in mono, and what a phone's speaker keeps
 * of the basses. A few short offline renders (8 s at most each, about 15 of them); null when it
 * cannot (no engine, no song). Main thread (the descriptions), the renders on a worker.
 */
internal suspend fun RhythmViewModel.measureGuideBody(p: Project): com.pocketstudio.model.guide.GuideMeasures? {
    if (!NativeEngine.isAvailable || p.song.isEmpty()) return null
    awaitSoundsLoaded()
    val song = com.pocketstudio.model.guide.GuideSong(p)
    val roles = com.pocketstudio.model.guide.GuideRoles
    val peakPart = song.sectionsOf(com.pocketstudio.model.guide.GuideSection.Kind.PEAK).firstOrNull()?.parts?.last()
        ?: com.pocketstudio.model.FirstListen.firstMain(p).coerceAtLeast(0)
    val barSeconds = p.beatsPerBar * 60.0 / p.tempoBpm
    fun frames(part: Int, seconds: Double): Long {
        val bars = minOf(song.partBars.getOrElse(part) { 1 }, maxOf(2, (seconds / barSeconds).toInt()))
        return OfflineExport.framesFor(bars, p.tempoBpm, p.beatsPerBar)
    }
    val checks = com.pocketstudio.app.guide.GuideChecks
    suspend fun lufsOf(view: Project, part: Int, seconds: Double): Float? =
        renderOffline(view, frames(part, seconds)) {}?.let { a -> withContext(Dispatchers.Default) { checks.lufs(a)?.toFloat() } }
    val sections = HashMap<String, Float>()
    for (kind in song.sections.map { it.kind }.distinct()) {
        val i = song.sectionsOf(kind).first().parts.last()
        lufsOf(p.partHeard(i), i, MEASURE_SECONDS)?.let { sections[kind.name] = it }
    }
    val heard = p.partHeard(peakPart)
    val full = renderOffline(heard, frames(peakPart, MEASURE_SECONDS)) {} ?: return null
    val (integrated, mono) = withContext(Dispatchers.Default) { checks.lufs(full)?.toFloat() to checks.monoLossDb(full) }
    // Each track alone: its strip soloed (a pad's own strip for the kick).
    fun solo(channels: Set<Int>): Project = heard.copy(mixer = heard.mixer.copy(channels = heard.mixer.channels.mapIndexed { i, c -> c.copy(solo = i in channels) }))
    val inPeak = (song.partStarts[peakPart] until song.partStarts[peakPart] + song.partBars[peakPart])
    val tracks = song.tracks.filter { t -> inPeak.any { song.sounds(t.key, it) } }
    val measured = tracks.filter { it.role == roles.KICK }.take(1) +
        tracks.filter { it.key.startsWith("inst:") || it.key == com.pocketstudio.model.guide.GuideTrack.ACID || it.key.startsWith("audio:") }
    val levels = HashMap<String, Float>()
    for (t in measured) lufsOf(solo(setOf(t.channel)), peakPart, SOLO_SECONDS)?.let { levels[t.key] = it }
    val lows = tracks.filter { it.role in setOf(roles.BASS, roles.SUB, roles.BASS2) }.map { it.channel }.toSet()
    val phone = if (lows.isEmpty()) null else renderOffline(solo(lows), frames(peakPart, SOLO_SECONDS)) {}?.let { a -> withContext(Dispatchers.Default) { checks.phoneDb(a) } }
    return com.pocketstudio.model.guide.GuideMeasures(
        at = System.currentTimeMillis(), integratedLufs = integrated, sections = sections, tracks = levels, monoLossDb = mono, phoneDb = phone,
        signature = withContext(Dispatchers.Default) { com.pocketstudio.model.guide.GuideSignatures.sound(p) },
    )
}

/** [p] rendered offline for [frames] frames by a private engine, no metronome, [setup] said after it; null when it cannot. */
internal suspend fun RhythmViewModel.renderOffline(p: Project, frames: Long, setup: () -> Unit): FloatArray? {
    val job = finishOrRelease(Dispatchers.IO, OfflineExport::close) { OfflineExport() } ?: return null
    try {
        NativeEngine.captureInto(job) {
            syncEngine(p)
            NativeEngine.setMetronome(false)
            setup()
        }
        return withContext(Dispatchers.Default) { job.renderToArray(frames, 0) }.takeIf { it.isNotEmpty() }
    } finally {
        withContext(kotlinx.coroutines.NonCancellable + Dispatchers.Main) { job.close() }
    }
}
