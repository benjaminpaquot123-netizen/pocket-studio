package com.pocketstudio.app.rhythm

import android.app.Application
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.BUSY_TRACK_SOUND
import com.pocketstudio.app.rhythm.RhythmViewModel.StemReading
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.NativeStems
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.Project
import com.pocketstudio.model.RootNote
import com.pocketstudio.model.SampledPatch
import com.pocketstudio.model.addAudioTrack
import com.pocketstudio.model.addTrackOrFirst
import com.pocketstudio.model.firstTrackDeleted
import com.pocketstudio.model.intoFirstTrack
import com.pocketstudio.model.track
import com.pocketstudio.model.withAudioTrack
import com.pocketstudio.model.withTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

// Board of the stems. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * The song follows the project's tempo and its fitted copy is still being made (or its stems read): a piece cut now
 * would keep the song's own tempo (C18-remix-144). False once the copy is there, has failed, or cannot be made.
 */
internal fun RhythmViewModel.remixCopyToCome(): Boolean {
    val p = project.value
    val wanted = (p.remix.setId ?: return false) to p.remix.stretchFor(p.tempoBpm)
    if (p.remix.heardStretchFor(p.tempoBpm) == 1.0 || wanted in stretchFailed || stretchedFor == wanted) return false
    return _remixLoading.value || (remixStretchJob?.isActive == true && stretchPending == wanted)
}

/** What the stem board does to the project (tests drive it with their own edits and player). */
internal fun RhythmViewModel.makeStemBoardHost(): com.pocketstudio.app.remix.StemBoardHost = object : com.pocketstudio.app.remix.StemBoardHost {
    override fun project(): Project = project.value

    override suspend fun <T> withSong(setId: String, block: (com.pocketstudio.app.remix.StemSource) -> T): T? {
        val p = project.value
        val own = stems?.takeIf { stemsId == setId }
        if (own != null) {
            // The project's song: its copy fitted to the project's tempo, once ready, gives the fitted stretches.
            val ratio = p.remix.stretchFor(p.tempoBpm)
            val fit = stretched?.takeIf { ratio != 1.0 && stretchedFor == (setId to ratio) }
            val source = StemReading(own, fit, if (fit != null) ratio else 1.0, p.remix.songBpm, p.remix.firstBeat, if (fit != null) p.tempoBpm else p.remix.songBpm)
            return withContext(Dispatchers.Default) { block(source) }
        }
        // Another song of the phone: read for this once, then freed.
        val app = getApplication<Application>()
        return withContext(Dispatchers.IO) {
            val set = StemStore.read(StemStore.dirFor(app, setId)) ?: return@withContext null
            val loaded = NativeStems.load(set.stem("drums").path, set.stem("bass").path, set.stem("other").path, set.stem("vocals").path)
                ?: return@withContext null
            try {
                block(StemReading(loaded, null, 1.0, set.info.bpm, set.info.firstBeat, set.info.bpm))
            } finally {
                loaded.close()
            }
        }
    }

    // S-28b-2: a song being fitted holds only its own pieces cut at the tempo ([copyToCome]), not the whole board.
    override fun busy(): Boolean = _sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording ||
            _audioRecording.value != null || _trackSoundBusy.value == BUSY_TRACK_SOUND

    override fun copyToCome(setId: String): Boolean = project.value.remix.setId == setId && remixCopyToCome()

    override suspend fun putOnPads(cuts: List<com.pocketstudio.app.remix.PadCut>) {
        if (cuts.isEmpty()) return
        val made = withContext(Dispatchers.IO) { cuts.map { c -> c.lane to padSamples.add(c.pcm, c.name) } }
        made.forEach { (_, s) -> padSamples.register(s.second) }
        // One undo step for every pad.
        session.edit { p -> p.copy(drums = made.fold(p.drums) { d, (lane, s) -> d.withSample(lane, s.first) }) }
        pushPads()
        selectPad(cuts.first().lane)
        AppLog.add("Tableau des pistes : ${cuts.size} son(s) sur les pads ${cuts.map { it.lane + 1 }}")
    }

    override suspend fun putOnNewInstrument(pcm: Pcm, name: String): Int? {
        if (project.value.addTrackOrFirst() == null) return null
        val root = withContext(Dispatchers.Default) {
            val ch = pcm.channels
            RootNote.detect(FloatArray(pcm.frames) { i -> (0 until ch).sumOf { c -> pcm.data[i * ch + c].toDouble() }.toFloat() / ch }, pcm.sampleRate)
        }
        val (sample, prepared) = withContext(Dispatchers.IO) { padSamples.add(pcm, name) }
        padSamples.register(prepared)
        var id: Int? = null
        // One undo step: the track and its sound together.
        session.edit { p ->
            val next = p.addTrackOrFirst(name) ?: return@edit p
            val added = next.tracks.firstOrNull { t -> p.tracks.none { it.id == t.id } } ?: next.track(0)
            // The first track deleted from « Mes pistes »: this one takes its place (as « Ajouter une piste »).
            val reuse = p.firstTrackDeleted && added.id != 0
            id = if (reuse) 0 else added.id
            userTrack(next, added.id).let { q ->
                q.withTrack(q.track(added.id).copy(
                    engine = 2, instrument = null,
                    sampled = SampledPatch(file = sample.file, name = name, root = SampledPatch.fitRoot(root, emptyList()), release = 0.2f),
                ).sanitized())
            }.let { if (reuse) it.intoFirstTrack(added.id) else it }
        }
        val made = id ?: return null
        pushTracks()
        pushMixer()
        pushInstrument()
        pushSampled(id = made)
        pushPlaits(id = made)
        selectTrack(made)
        AppLog.add("Tableau des pistes : « $name » au clavier sur la piste ${made + 1}, note d'origine ${root?.let { "%.2f".format(it) } ?: "inconnue"}")
        return made
    }

    override suspend fun putOnNewAudioTrack(pcm: Pcm, name: String, atStep: Int, bpm: Double): Int? =
        putOnNewAudioTrack(pcm, name, atStep, bpm, 0)

    override suspend fun putOnNewAudioTrack(pcm: Pcm, name: String, atStep: Int, bpm: Double, color: Int): Int? {
        if (project.value.addAudioTrack(name) == null) return null
        val (sample, prepared) = withContext(Dispatchers.IO) { padSamples.add(pcm, name) }
        padSamples.register(prepared)
        var id: Int? = null
        // One undo step: the track and its clip together. With a song, it plays once from that
        // step of the song; without, once per pass of the scene shown, from that step of it.
        session.edit { p ->
            val next = p.addAudioTrack(name) ?: return@edit p
            val added = next.audioTracks.first { t -> p.audioTracks.none { it.id == t.id } }
            id = added.id
            val song = p.song.isNotEmpty()
            val bars = AudioClip.barsFor(pcm.seconds, p.tempoBpm, p.beatsPerBar)
            val clip = AudioClip(
                sample.file, sample.name, seconds = pcm.seconds,
                start = if (song) atStep else atStep.coerceAtMost(AudioClip.lastBarStart(p.stepsPerBar)), loopSteps = bars * p.stepsPerBar,
                song = song, once = !song, bpm = bpm, scene = if (song) null else p.scene, color = color,
            )
            next.withAudioTrack(added.copy(clip = clip))
        }
        val made = id ?: return null
        pushMixer()
        pushAudio()
        AppLog.add("Tableau des pistes : « $name » sur la piste audio ${made + 1}, pas $atStep")
        return made
    }

    override suspend fun putInRemixCell(pcm: Pcm, name: String, scene: Int, bpm: Double, stem: Int, fromSeconds: Double) =
        putInRemixCell(pcm, name, scene, bpm, stem, fromSeconds, 0)

    override suspend fun putInRemixCell(pcm: Pcm, name: String, scene: Int, bpm: Double, stem: Int, fromSeconds: Double, color: Int) =
        liveRemix.place(scene, pcm, name, bpm, stem, fromSeconds, say = false, color = color)

    override suspend fun putOnLivePad(pcm: Pcm, name: String, pad: Int, bpm: Double) = putOnLivePad(pcm, name, pad, bpm, 0)

    override suspend fun putOnLivePad(pcm: Pcm, name: String, pad: Int, bpm: Double, color: Int) = onLivePad(pcm, name, pad, bpm, color, update = false)

    override suspend fun updateLivePad(pcm: Pcm, name: String, pad: Int, bpm: Double, color: Int) = onLivePad(pcm, name, pad, bpm, color, update = true)

    /** [update]: the pad's own sound made again, it keeps « une fois » or « en boucle » as the user set it (C18-remix-61). */
    private suspend fun onLivePad(pcm: Pcm, name: String, pad: Int, bpm: Double, color: Int, update: Boolean) {
        val (sample, prepared) = withContext(Dispatchers.IO) { padSamples.add(pcm, name) }
        padSamples.register(prepared)
        // One undo step: the grid grown to show the pad, and its sound.
        session.edit { p ->
            // S-42-1: the pads past the sixteenth are on pages B to D, whatever the size shown.
            val size = if (pad < LivePads.MAX && p.live.size <= pad) LivePads.SIZES.first { it > pad } else p.live.size
            val seconds = prepared.info.seconds
            val old = p.live.at(pad)
            // Step 4f: a loop of the song (cut at [bpm]) follows the project's tempo, as a library loop.
            val follows = bpm > 0.0 && seconds >= com.pocketstudio.model.AutoTempo.MIN_LOOP_SECONDS && com.pocketstudio.model.AutoTempo.canFit(bpm, p.tempoBpm)
            // Remix audit 1215, X7: the workshop piece's colour, kept by the pad.
            val clip = if (follows) LiveClip(sample.file, sample.name, LivePads.beatsFor(seconds, bpm, p.beatsPerBar), bpm = bpm, color = color)
            else LiveClip(sample.file, sample.name, LivePads.beatsFor(seconds, p.tempoBpm, p.beatsPerBar), color = color)
            p.copy(live = p.live.copy(size = size).withAt(pad, clip.onPadOf(old).let { if (update && old != null) it.copy(oneShot = old.oneShot) else it }))
        }
        pushLive()
        AppLog.add("Tableau des pistes : « $name » sur le pad live ${pad + 1}")
    }

    override suspend fun keepInLibrary(pcm: Pcm, name: String, kind: String, bpm: Double, setId: String, start: Long, end: Long): com.pocketstudio.model.MySound? {
        val app = getApplication<Application>()
        val info = withContext(Dispatchers.IO) { com.pocketstudio.app.remix.StemStore.read(com.pocketstudio.app.remix.StemStore.dirFor(app, setId))?.info }
        return com.pocketstudio.app.library.MySoundLibrary.keep(
            app, pcm, name, kind, bpm = bpm, root = info?.root, minor = info?.minor == true,
            // A9 (audit remix 1215): the piece remembers its song, also one cut apart from the library (A8).
            origin = songName(setId), setId = setId, start = start, end = end,
        )
    }

    override fun songName(setId: String): String =
        project.value.remix.takeIf { it.setId == setId }?.name
            ?: _apartBoard.value?.takeIf { it.setId == setId }?.name.orEmpty()

    override fun songStepNow(): Int =
        if (_transport.value.playing && NativeEngine.isAvailable) NativeEngine.songStep() else -1

    override fun pauseMusic() {
        if (_transport.value.playing) togglePlay()
    }

    // Lot C: « Découper la chanson » keeps its pieces in the project (its own « Annuler » undoes them).
    // CMA-13: a setting of the user's (« Un bout » moved, a piece cut, removed or made a loop) is an undo step of
    // its own; what the screen does alone (the first cuts, « Un bout » first placed, the ticks) stays quiet, but
    // never in the song import's step any more for the user's settings: « Annuler » undoes the last one only.
    override fun saveCuts(cuts: com.pocketstudio.model.SongCuts) {
        // A8: a song cut apart (from the library) is the workshop's only; the project's song and cuts stay.
        if (_apartBoard.value?.setId == cuts.setId && cuts.setId != project.value.remix.setId) return
        if (userCutSetting(project.value.songCuts, cuts)) session.edit(tag = "song-cuts") { it.copy(songCuts = cuts) }
        else session.editQuietly { it.copy(songCuts = cuts) }
    }

    // A2: the cut screen keeps every song's pieces in the workshop, the phone's shelf (outside the project).
    override fun cutShelf(): com.pocketstudio.app.remix.CutShelfStore = com.pocketstudio.app.remix.CutShelfStore.of(getApplication())

    // Remix audit 1215, W8: the workshop banner's « Annuler » takes the piece just put back, as the ↶ would.
    // Red of packet 24 (oneUndoPath): no undo of its own on the bridge, the project's one undo, on that step only.
    // Fresh review: a put that left no step (null) has nothing of its own to take back; never undo another gesture.
    override fun takeBack(step: Any?): Boolean {
        if (step == null || session.undoTop !== step) return false
        this@makeStemBoardHost.undo()
        return session.undoTop !== step
    }

    // Remix code 1215, R2: the step that undo would take back, so the banner takes back only its own piece.
    override fun lastStep(): Any? = session.undoTop
}
