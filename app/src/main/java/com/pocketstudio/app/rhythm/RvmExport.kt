package com.pocketstudio.app.rhythm

import android.app.Application
import android.net.Uri
import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.audio.finishOrRelease
import com.pocketstudio.app.export.AacEncoder
import com.pocketstudio.app.export.ExportSpan
import com.pocketstudio.app.export.FlacEncoder
import com.pocketstudio.app.export.Loudness
import com.pocketstudio.app.export.WavExporter
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.MASTER
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.MASTER_CEILING_DBTP
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.PACKED_STEMS_RENDER_SHARE
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.fileWord
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.stageName
import com.pocketstudio.app.rhythm.RhythmViewModel.ExportHold
import com.pocketstudio.app.rhythm.RhythmViewModel.HeldStem
import com.pocketstudio.app.rhythm.RhythmViewModel.UserMessage
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project
import com.pocketstudio.model.Remix
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.partSteps
import com.pocketstudio.model.sceneView
import java.io.File
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Export to a file. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** Frames of the whole song (each part: its scene's length × its repeats). */
internal fun RhythmViewModel.songFrames(p: Project): Long = ExportSpan.songFrames(p)

/**
 * Describes the project to an export engine. For the song, the first part's scene plays first
 * and each next scene is staged half a step into the part before it, swapping on its last bar line.
 */
internal fun RhythmViewModel.describe(job: OfflineExport, p: Project, song: Boolean, soloChannel: Int?, limited: Boolean = true, masterFx: Boolean = true, dry: Boolean = false) {
    // The remix's song comes in where the song has it (the song plays from its first step).
    captureSongStep = if (song) 0 else NativeEngine.OUTSIDE_SONG
    try {
        // Audit ultra round 3 (n° 12): a remix stem's file is the remix strip with that stem alone.
        val alone = remixAlone(p, soloChannel)
        if (alone != null) {
            describeInto(job, alone, song, Remix.STRIP, limited, masterFx)
            if (dry) NativeEngine.captureInto(job) { NativeEngine.setStemMode(NativeEngine.STEM_DRY) }
            return
        }
        describeInto(job, p, song, soloChannel, limited, masterFx)
        // Lot E: separate tracks without their sends (each strip dry), and each send's return alone.
        val returnBus = returnStemBus(soloChannel)
        if (returnBus != null || (dry && soloChannel != null)) NativeEngine.captureInto(job) {
            NativeEngine.setStemMode(if (returnBus != null) NativeEngine.STEM_RETURN_REVERB + returnBus else NativeEngine.STEM_DRY)
        }
    } finally {
        captureSongStep = NativeEngine.OUTSIDE_SONG
    }
}

internal fun RhythmViewModel.describeInto(job: OfflineExport, p: Project, song: Boolean, soloChannel: Int?, limited: Boolean, masterFx: Boolean) {
    NativeEngine.captureInto(job) {
        val first = if (song) p.sceneView(p.song[0].scene) else p
        syncEngine(first)
        if (song) pushPart(p, p.song[0].scene, p.song[0])
        NativeEngine.setMetronome(false)
        // A pre-master mix keeps its headroom; separate tracks also skip the master's
        // effects, so that together they give back the mix.
        if (!limited) NativeEngine.setLimiter(false)
        if (soloChannel != null && !masterFx) NativeEngine.setMasterFx(false)
        // A track alone is not brought to the song's loudness (it would be as loud as the mix).
        if (soloChannel != null) NativeEngine.setLoudnessTarget(null)
        // The Live page's own sounds (riser, build-up noise): only in the « Effets live » file.
        if (soloChannel != null) NativeEngine.setLiveNoises(if (soloChannel == LIVE_FX_STEM) NativeEngine.LIVE_NOISES_ONLY else NativeEngine.LIVE_NOISES_OFF)
        // Lot E: a project's own ceiling and limiter (Master pro), as live.
        pushMasterPro(p)
        if (soloChannel != null && soloChannel != LIVE_FX_STEM && returnStemBus(soloChannel) == null) {
            // A stem is its strip alone, whatever solos and mutes the mix was left with.
            for (ch in Mixer.TRACK_STRIPS) if (ch != MASTER) NativeEngine.setChannelSolo(ch, false)
            NativeEngine.setChannelMute(soloChannel, false)
            NativeEngine.setChannelSolo(soloChannel, true)
        }
        if (song) {
            val sixteenth = 15.0 / p.tempoBpm * OfflineExport.SAMPLE_RATE
            var stepsSoFar = 0L
            p.song.forEachIndexed { i, part ->
                val steps = p.partSteps(part)
                val next = p.song.getOrNull(i + 1)
                if (next != null) {
                    NativeEngine.captureAt(Math.round((stepsSoFar + 0.5) * sixteenth))
                    NativeEngine.setStaging(true)
                    pushPart(p, next.scene, next)
                    NativeEngine.setStaging(false)
                    NativeEngine.armSceneSwap(steps)
                }
                stepsSoFar += steps
            }
            NativeEngine.captureAt(-1)
        } else if (p.song.isNotEmpty()) {
            // The scene on its own, as ▶ plays it: song curves hold their value where it first
            // plays in the song, song clips stay silent (no song position from its first step).
            applySongCurves(p, p.scene)
            NativeEngine.captureAt(0)
            NativeEngine.leaveSong()
            NativeEngine.captureAt(-1)
        }
    }
}

/** Lot E: a held stem's WAV into FLAC or M4A (an M4A over the ceiling once decoded: encoded lower, never rendered again). */
internal suspend fun RhythmViewModel.packStem(app: Application, h: HeldStem, settings: ExportUi, count: Int, ceilingDb: Float, m4aCeiling: Float): File {
    val wav = h.wav
    val name = if (settings.format == ExportFormat.M4a) tr("Compression M4A") else tr("Conversion FLAC")
    val stage = "$name (${h.index + 1}/$count)"
    // Tour 11 (B a): the bar goes on from the renders' share to the end, file by file (from the encoder's thread: atomic).
    fun packedBar(fraction: Float) {
        val bar = PACKED_STEMS_RENDER_SHARE + (1f - PACKED_STEMS_RENDER_SHARE) * (h.index + fraction.coerceIn(0f, 1f)) / count
        _export.update { it.copy(progress = maxOf(it.progress, bar)) }
    }
    _export.value = _export.value.copy(stage = stage)
    packedBar(0f)
    com.pocketstudio.app.export.ExportRun.progress(_export.value.progress, stage)
    val packed = File(wav.parentFile, wav.nameWithoutExtension + "." + settings.format.extension)
    try {
        if (settings.format == ExportFormat.Flac) {
            withContext(Dispatchers.IO) { FlacEncoder.encode(wav, packed, { exportCancelled }, ::packedBar) }
        } else {
            val cancelled = { exportCancelled }
            com.pocketstudio.app.export.M4aGuard.run(
                withContext(Dispatchers.IO) { com.pocketstudio.app.rhythm.WavLength.peakDb(wav) },
                render = { null },
                encode = { g -> withContext(Dispatchers.IO) { AacEncoder.encode(wav, packed, g, cancelled, ::packedBar) } },
                decodedPeak = { withContext(Dispatchers.IO) { decodedTruePeak(app, packed, cancelled) } },
                mayGoOn = { it.kind != com.pocketstudio.app.export.M4aGuard.Step.Kind.Render },
                maxDecodedDb = ceilingDb.toDouble(),
                firstCeiling = m4aCeiling,
            )
        }
    } catch (e: Exception) {
        packed.delete()
        throw e
    } finally {
        wav.delete()
    }
    packedBar(1f)
    com.pocketstudio.app.export.ExportRun.progress(_export.value.progress, stage)
    return packed
}

/**
 * Lot E: [out]'s tags (the song's name, the artist from « Avancé », its BPM and key; never fails the
 * export), and for the card's mix export the report beside it (returned, null otherwise).
 */
internal suspend fun RhythmViewModel.tagAndReport(
    p: Project, out: File, report: com.pocketstudio.engine.ExportReport?, decodedPeak: Double?, settings: ExportUi,
    rate: Int, bits: Int, ceilingDb: Float, share: Boolean,
): File? = withContext(Dispatchers.IO) {
    val tags = com.pocketstudio.app.export.SongTags(
        title = com.pocketstudio.model.DefaultNames.shown(p.name), artist = settings.pro.artist, bpm = p.tempoBpm,
        key = com.pocketstudio.app.export.SongTags.keyOf(p.harmony), cover = masterPro.coverBytes(),
    )
    runCatching { com.pocketstudio.app.export.Metadata.tag(out, tags) }.onFailure { AppLog.add("Export : étiquettes impossibles (${it.message})") }
    if (share || report == null || !settings.pro.report) return@withContext null
    runCatching {
        val mixBands = if (out.extension == "wav") com.pocketstudio.app.export.Bands.of(out) else null
        com.pocketstudio.app.export.ProReport.write(
            out, tags.title, settings.format.name.uppercase(), rate, bits,
            targetLufsOf(p), ceilingDb, report, decodedPeak,
            mixBands, masterPro.referenceBands(), p.mixer.pro?.referenceName,
        )
    }.onFailure { AppLog.add("Export : rapport impossible (${it.message})") }.getOrNull()
}

/**
 * The « vidéo 9:16 » (phase 39): the song (or the scene looped when there is none) as
 * « Partager » renders it, from its start for [frames] frames, into the 24-bit WAV [file], the
 * master held under the M4A's ceiling (the video's sound is AAC too). Once the sounds are in
 * (same waits as [startExport]); the export itself is not changed. Worker side: call from a
 * coroutine, [job] is cancelled through [OfflineExport.cancel].
 */
internal suspend fun RhythmViewModel.renderForVideoBody(job: OfflineExport, file: File, frames: Long, onRenderStart: () -> Unit): ExportResult {
    // As it is when asked for ([frames] was counted on it), its song in it at its own tempo or the reason said.
    val p = project.value
    val hold = ExportHold(p)
    exportHold = hold
    padSamples.hold(p.drums.lanes.map { it.sample }, p.tempoBpm)
    try {
        awaitSoundsLoaded(whole = true)
        hold.take()
        describedHold = hold
        try {
            describe(job, p, song = p.song.isNotEmpty(), soloChannel = null)
        } finally {
            describedHold = null
        }
        NativeEngine.captureInto(job) {
            NativeEngine.setMasterCeiling(AacEncoder.CEILING_DBTP)
            // S6 (G6): as loud as the song's WAV (its drive searched at −1 dBTP).
            if (p.mixVersion >= Project.MIX_V2) NativeEngine.setDriveCeiling(MASTER_CEILING_DBTP)
        }
        // The sounds are in and the song described: the render itself starts (the stall watch arms here).
        onRenderStart()
        return withContext(Dispatchers.IO) { job.render(file, frames, 0L) }
    } finally {
        hold.end()
        padSamples.hold(emptyList(), p.tempoBpm)
        afterRender()
    }
}

/**
 * Renders the project offline (never the live engine): the loop, the whole song or each track,
 * into WAV (or M4A), then copies the files to Music › BenStudio.
 */
internal fun RhythmViewModel.exportWavBody() {
    startExport(cardExportSettings(project.value), share = false)
}

/** V1-246: the Mode simple has no « Structure »: its song area is « Mon morceau ». */
private fun RhythmViewModel.emptySongError(): String =
    if (simpleMode()) tr("Le morceau est vide : ajoute des parties dans « Mon morceau ».") else tr("Le morceau est vide : ajoute des parties dans Structure.")

/** Renders with [settings] (the card's, or « Partager mon morceau »'s with [share]). */
internal fun RhythmViewModel.startExport(settings: ExportUi, share: Boolean) {
    startRender(settings, share)
    // M-06-5: refused before it began (an empty song, a video going on…): nothing was shared under the name typed.
    if (share && !exportJobLive) giveShareNameBack()
}

private fun RhythmViewModel.startRender(settings: ExportUi, share: Boolean) {
    if (!NativeEngine.isAvailable || stillEnding(share) || running != null || exportJobLive) return
    if (videoBusy) {
        _export.value = _export.value.copy(error = tr("Une vidéo est en cours : attends qu'elle finisse."), files = emptyList())
        return
    }
    // C18-fichiers-34: the pads' files are being written, with the one notification there is.
    if (padLive.perf.busy) {
        _export.value = _export.value.copy(sharing = share, error = tr("Un partage est déjà en cours : attends qu'il finisse."), files = emptyList())
        return
    }
    exportCancelled = false
    val app = getApplication<Application>()
    val made = project.value
    // Audit ultra round 3 (n° 13): a version's own name (typed when sharing) names the file and its tags, not the project.
    val p = settings.fileTitle?.trim()?.takeIf { it.isNotEmpty() }?.let { made.copy(name = it) } ?: made
    // The card keeps its own choices; only the run's state (progress, files, error) is shown.
    val shown = _export.value.copy(sharing = share)
    val song = settings.what == ExportWhat.Song || (settings.what == ExportWhat.Stems && p.song.isNotEmpty())
    if (settings.what == ExportWhat.Song && p.song.isEmpty()) {
        _export.value = shown.copy(error = emptySongError(), files = emptyList())
        return
    }
    // One length for every export path (song, part or selection, loop; fade or tail): ExportSpan.
    val (frames, rangeStart, fadeFrames, tailFrames) = exportSpan(settings, p)
    // Each render: (label for the file and the screen, solo channel or null for the mix).
    val renders: List<Pair<String, Int?>> = when (settings.what) {
        ExportWhat.Stems -> stemExports(p, song).let { s -> if (settings.pro.stemsDry && s.isNotEmpty()) s + returnStems(p) else s }
        ExportWhat.Song -> listOf("morceau" to null)
        ExportWhat.Loop -> listOf("boucle" to null)
    }
    if (renders.isEmpty()) {
        _export.value = shown.copy(error = tr("Rien à partager : chaque piste est vide ou coupée dans le mixeur."), files = emptyList())
        return
    }
    // Audit ultra round 3 (n° 11, seat A d 57): the last result, given back if this run is cancelled (« Sauvegardé dans… » vanished).
    val before = _export.value
    _export.value = shown.copy(running = true, progress = 0f, files = emptyList(), error = null, stage = null, loudness = null,
        truePeakDb = null, seconds = null, lossDb = null, decodedPeakDb = null)
    // A foreground service keeps a long export going while the screen is elsewhere (notification, « Annuler »).
    com.pocketstudio.app.export.ExportRun.begin(app, tr("Fichier de « %s »", com.pocketstudio.model.DefaultNames.shown(p.name)), this::cancelExport)
    exportJob = viewModelScope.launch {
        // How it ended, for the notification when the app is not on screen (null: cancelled).
        var ending: String? = null
        val done = ArrayList<File>()
        // Its copies in Musique and Documents: they go with it when it is cancelled or fails (C18-rythme-221).
        val copies = ArrayList<Uri>()
        var musicOk = true
        // Audit ultra round 2 (n° 10): the text report goes to Documents (Musique takes sound only): its copy never
        // makes the song's own « Sauvegardé dans Musique » line disappear.
        var reportOk = false
        var loudness: Double? = null
        var truePeak: Double? = null
        var seconds: Double? = null
        var loss: Double? = null
        var decodedPeak: Double? = null
        val writtenRate = settings.pro.rateFor(settings.format, settings.cdRate)
        val writtenBits = settings.pro.bitsFor(settings.format, settings.limited, settings.bits16)
        val stems = settings.what == ExportWhat.Stems
        // Tour 11 (B a): separate tracks in FLAC or M4A are packed once all are rendered: the renders fill the
        // bar up to [PACKED_STEMS_RENDER_SHARE], the packing the rest (never a bar standing still for minutes).
        val renderShare = if (stems && settings.format != ExportFormat.Wav) PACKED_STEMS_RENDER_SHARE else 1f
        // Lot E: the ceiling the file stays under (Master pro), an M4A's limiter 1 dB lower (its codec's headroom).
        val ceilingDb = p.mixer.pro?.ceilingDb ?: MASTER_CEILING_DBTP
        val m4aCeiling = ceilingDb + (AacEncoder.CEILING_DBTP - MASTER_CEILING_DBTP)
        // Stems wait for one length (the longest), then are packed.
        val held = ArrayList<HeldStem>()
        var proReport: com.pocketstudio.engine.ExportReport? = null
        try {
            // Just after the project opened, its sounds, banks and song may still be loading: the
            // file would have the kit and the synth in their place.
            exportHold = ExportHold(p)
            padSamples.hold(p.drums.lanes.map { it.sample }, p.tempoBpm)
            awaitSoundsLoaded(whole = true) {
                _export.value = _export.value.copy(stage = tr("J'attends que tous les sons soient chargés…"))
                com.pocketstudio.app.export.ExportRun.progress(0f, _export.value.stage)
            }
            exportHold?.take()
            renders.forEachIndexed { index, (label, solo) ->
                // Lot 1: what this render may still spend on its M4A check (a new render of the
                // song, a further lowering); each stem its own, counted once the sounds are in.
                val budget = com.pocketstudio.app.export.ExportBudget()
                val fileLabel = if (stems) "%02d-%s".format(java.util.Locale.ROOT, index + 1, fileWord(label)) else fileWord(label)
                // Audit ultra round 1 (n° 17): the mix's file says its target (« -club », « -streaming »), never a word twice.
                val targetWord = if (solo == null && !stems && settings.limited) targetFileWord(p) else null
                val wav = runCatching {
                    WavExporter.newFile(app, WavExporter.nameWith(com.pocketstudio.model.DefaultNames.shown(p.name).take(28), fileLabel, targetWord))
                }.getOrElse { throw UserMessage(tr("Impossible de préparer le fichier à partager.")) }
                _export.value = _export.value.copy(stage = if (renders.size > 1) "${stageName(label)} (${index + 1}/${renders.size})" else null)
                // The mix into [wav], its limiter at [ceiling] dBTP (an M4A's; null: the default −1). Again
                // for an M4A that went over −1 dBTP once decoded (M4aGuard): the limiter, lower, takes the peaks down.
                suspend fun renderMix(ceiling: Float?): com.pocketstudio.engine.ExportReport? {
                    // A private engine costs tens of milliseconds to build: not on the main thread (never lost if cancelled).
                    val job = finishOrRelease(Dispatchers.Default, OfflineExport::close) { OfflineExport() }!!
                    var poll: kotlinx.coroutines.Job? = null
                    var rendered: com.pocketstudio.engine.ExportReport? = null
                    // Lot 1: a render that stops moving is stopped, and the export says so (never a bar stuck for good).
                    var stalled = false
                    val result = try {
                        // In the try: a describe that fails (a sound gone) still closes the private engine.
                        describedHold = exportHold
                        try {
                            describe(job, p, song, solo, settings.limited && returnStemBus(solo) == null, settings.masterFx && returnStemBus(solo) == null, settings.pro.stemsDry)
                        } finally {
                            describedHold = null
                        }
                        if (ceiling != null) NativeEngine.captureInto(job) {
                            NativeEngine.setMasterCeiling(ceiling)
                            // S6 (G6): a Drop-aimed song's M4A keeps its WAV's drive (searched at −1 dBTP), the
                            // lower ceiling only limits: as loud as the WAV instead of 3 LU under it.
                            if (p.mixVersion >= Project.MIX_V2) NativeEngine.setDriveCeiling(ceilingDb)
                        }
                        running = job
                        val watch = com.pocketstudio.app.export.StallWatch()
                        poll = launch {
                            while (true) {
                                val done = job.progress
                                _export.value = _export.value.copy(progress = renderShare * (index + done) / renders.size)
                                com.pocketstudio.app.export.ExportRun.progress(_export.value.progress, _export.value.stage)
                                // « Annuler » touched before this render began: it stops at once.
                                if (exportCancelled) job.cancel()
                                if (!stalled && watch.stalled(done)) {
                                    stalled = true
                                    AppLog.add("Export : rendu bloqué à ${(done * 100).roundToInt()} %")
                                    job.cancel()
                                }
                                kotlinx.coroutines.delay(100)
                            }
                        }
                        withContext(Dispatchers.IO) {
                            job.render(
                                wav, frames, tailFrames, fadeFrames, autoTail = true, floatWav = writtenBits == 32,
                                sampleRate = writtenRate,
                                // M4A is encoded from 16 bits, dithered there: its WAV stays 24-bit.
                                bits = if (settings.format == ExportFormat.M4a) 24 else writtenBits,
                                finish = settings.pro.finish(stems, rangeStart, writtenBits),
                            ).also { rendered = job.report() }
                        }
                    } catch (e: Throwable) {
                        // Audit stage 3: a render that threw (a sound gone, the disk) leaves no half file.
                        wav.delete()
                        throw e
                    } finally {
                        poll?.cancel()
                        // Closed on the main thread, after the render returned.
                        job.close()
                        running = null
                    }
                    when (result) {
                        ExportResult.Cancelled -> {
                            wav.delete()
                            if (stalled && !exportCancelled) throw UserMessage(tr("La fabrication du son s'est bloquée : réessaie dans un instant."))
                            throw kotlinx.coroutines.CancellationException("annulé")
                        }
                        ExportResult.IoError -> { wav.delete(); throw UserMessage(tr("L'écriture du fichier a échoué (stockage plein ?).")) }
                        ExportResult.Ok -> Unit
                    }
                    return rendered
                }
                // An M4A's limiter holds −2 dBTP: decoded, the AAC stays under −1 dBTP (checked below).
                var report = budget.took(com.pocketstudio.app.export.M4aGuard.Step.Kind.Render) {
                    renderMix(if (settings.format == ExportFormat.M4a) m4aCeiling else null)
                }
                // Measured on the full-quality mix, before any compression (the engine's own report,
                // as written; read again here only if it is missing).
                if (solo == null) {
                    loudness = report?.lufs ?: withContext(Dispatchers.IO) { runCatching { Loudness.integrated(wav) }.getOrNull() }
                    // Audit ultra round 1 (n° 15): never « crête — »: without the engine's report, read on the file.
                    val measured = if (report == null) withContext(Dispatchers.IO) { runCatching { com.pocketstudio.app.export.TruePeakMeter.ofWav(wav) }.getOrNull() } else null
                    truePeak = report?.truePeakDb ?: measured?.first
                    seconds = report?.seconds ?: measured?.second
                    proReport = report
                    loss = report?.takeIf { it.driveDb != 0.0 }?.lossDb
                    // S5: the live target settles on the drive the whole song needed (C18-rythme-83: never on one part's).
                    report?.takeIf { p.mixVersion >= Project.MIX_V2 && it.loudLufs != null && settings.what == ExportWhat.Song && !settings.pro.ranged }
                        ?.let {
                            liveDriveAim = loudnessAim(p)
                            if (liveDriveAim == loudnessAim(project.value)) giveKnownDrive(p, it.driveDb.toFloat(), knownLevelOf(p, it))
                            // S6 (G5): the export's own drive, better than any estimate.
                            liveDriveFromExport = true
                            liveDriveDb = it.driveDb.toFloat()
                            liveDriveLevel = knownLevelOf(p, it)
                        }
                }
                if (exportCancelled) {
                    wav.delete()
                    throw kotlinx.coroutines.CancellationException("annulé")
                }
                // Lot E: separate tracks are packed once all are rendered, at one length (the longest).
                if (stems) {
                    _export.value = _export.value.copy(progress = renderShare * (index + 1) / renders.size)
                    held += HeldStem(index, wav)
                    return@forEachIndexed
                }
                val out = if (settings.format == ExportFormat.Wav) {
                    wav
                } else {
                    val name = if (settings.format == ExportFormat.M4a) tr("Compression M4A") else tr("Conversion FLAC")
                    val part = if (renders.size > 1) " (${index + 1}/${renders.size})" else ""
                    _export.value = _export.value.copy(stage = name + part)
                    com.pocketstudio.app.export.ExportRun.progress(_export.value.progress, name + part)
                    val packed = File(wav.parentFile, wav.nameWithoutExtension + "." + settings.format.extension)
                    withContext(Dispatchers.IO) {
                        try {
                            if (settings.format == ExportFormat.Flac) {
                                FlacEncoder.encode(wav, packed, { exportCancelled || !isActive }) { p ->
                                    _export.value = _export.value.copy(stage = "$name ${com.pocketstudio.model.i18n.percent((p * 100).roundToInt())}$part")
                                }
                            }
                        } finally {
                            if (settings.format == ExportFormat.Flac) wav.delete()
                        }
                    }
                    if (settings.format == ExportFormat.M4a) {
                        try {
                            // Each step named and its own bar (lot 1): « Compression M4A », « Vérification »,
                            // « Nouvel essai 2/3 »… never a full bar while minutes of work go on.
                            fun stepDone(fraction: Float) {
                                // From the encoder's thread: an atomic update, never a lost write against the main thread.
                                _export.update { it.copy(progress = (index + fraction.coerceIn(0f, 1f)) / renders.size) }
                            }
                            val cancelled = { exportCancelled || !isActive }
                            // Encoded, decoded again as a player would: over −1 dBTP, the mix is rendered again
                            // with its limiter lower by what it went over (the loudness stays) while that fits
                            // in the export's time budget, else encoded lower (M4aGuard).
                            val checked = com.pocketstudio.app.export.M4aGuard.run(
                                report?.truePeakDb,
                                render = { ceiling ->
                                    budget.took(com.pocketstudio.app.export.M4aGuard.Step.Kind.Render) { renderMix(ceiling) }.also { r ->
                                        report = r
                                        if (solo == null) {
                                            loudness = r?.lufs ?: loudness
                                            // Tour 5, moyens2: the pro readings are the file's too (−9,4 under « Mesures pro », −9,2 above).
                                            r?.let { proReport = it }
                                            truePeak = r?.truePeakDb
                                            // S5: the « tassé » line follows the mix kept (its limiter lower).
                                            loss = r?.takeIf { it.driveDb != 0.0 }?.lossDb ?: loss
                                        }
                                    }?.truePeakDb
                                },
                                encode = { g ->
                                    budget.took(com.pocketstudio.app.export.M4aGuard.Step.Kind.Encode) {
                                        withContext(Dispatchers.IO) { AacEncoder.encode(wav, packed, g, cancelled, ::stepDone) }
                                    }
                                },
                                decodedPeak = {
                                    budget.took(com.pocketstudio.app.export.M4aGuard.Step.Kind.Check) {
                                        withContext(Dispatchers.IO) { decodedTruePeak(app, packed, cancelled, ::stepDone) }
                                    }
                                },
                                step = { s ->
                                    _export.value = _export.value.copy(stage = s.label() + part, progress = index.toFloat() / renders.size)
                                    com.pocketstudio.app.export.ExportRun.progress(_export.value.progress, s.label() + part)
                                },
                                mayGoOn = budget::allows,
                                maxDecodedDb = ceilingDb.toDouble(),
                                firstCeiling = m4aCeiling,
                            )
                            if (exportCancelled) throw kotlinx.coroutines.CancellationException("annulé")
                            if (checked.encodings > 1) {
                                AppLog.add("M4A : crête décodée trop haute, ${checked.renders} rendu(s), ${checked.encodings} encodage(s), limiteur à " +
                                    "${"%.1f".format(checked.ceiling)} dBTP, gain ${"%.2f".format(checked.gain)}")
                            }
                            if (solo == null) {
                                decodedPeak = checked.decodedPeakDb
                                // LOT-COMPO-SORTIE-2: encoded lower, the file is quieter than the mix measured: every
                                // reading said (card, « Mesures pro », the report beside it) is the file's.
                                if (checked.gain < 1f) {
                                    loudness = m4aShownLufs(loudness, checked.gain)
                                    proReport = m4aShownReport(proReport, checked.gain)
                                    report = m4aShownReport(report, checked.gain)
                                    truePeak = truePeak?.let { m4aShownLufs(it, checked.gain) }
                                }
                            }
                        } catch (e: Exception) {
                            // A file half written is never shared.
                            packed.delete()
                            throw e
                        } finally {
                            wav.delete()
                        }
                    }
                    packed
                }
                // Listed first: a cancel from here on deletes it with the others.
                done += out
                if (exportCancelled) throw kotlinx.coroutines.CancellationException("annulé")
                // Lot E: the file's title, artist, BPM, key (and the report beside it, from « Avancé »).
                tagAndReport(p, out, if (solo == null) report else null, if (solo == null) decodedPeak else null, settings, writtenRate, writtenBits, ceilingDb, share)
                    ?.let { done += it; reportOk = withContext(Dispatchers.IO) { WavExporter.copyToDocuments(app, it, "text/plain", copies) } }
                musicOk = withContext(Dispatchers.IO) { WavExporter.copyToMusic(app, out, settings.format.mime, copies) } && musicOk
            }
            // Lot E: the separate tracks at one length from frame 0, then packed (FLAC, M4A) one by one.
            if (held.isNotEmpty()) {
                val longest = withContext(Dispatchers.IO) { held.maxOf { com.pocketstudio.app.rhythm.WavLength.frames(it.wav) } }
                held.forEach { h ->
                    if (exportCancelled) throw kotlinx.coroutines.CancellationException("annulé")
                    withContext(Dispatchers.IO) { com.pocketstudio.app.rhythm.WavLength.padTo(h.wav, longest) }
                    val out = if (settings.format == ExportFormat.Wav) h.wav else packStem(app, h, settings, renders.size, ceilingDb, m4aCeiling)
                    done += out
                    tagAndReport(p, out, null, null, settings, writtenRate, writtenBits, ceilingDb, share)
                    musicOk = withContext(Dispatchers.IO) { WavExporter.copyToMusic(app, out, settings.format.mime, copies) } && musicOk
                }
            }
            _export.value = _export.value.copy(running = false, files = done, savedInMusic = musicOk, reportInDocuments = reportOk, stage = null, loudness = loudness,
                truePeakDb = truePeak, seconds = seconds, lossDb = loss, decodedPeakDb = decodedPeak, writtenRate = writtenRate,
                writtenBits = writtenBits, writtenFormat = settings.format, sharing = false, proReport = proReport, madeFrom = ExportUi.madeHash(made),
                targetLufs = targetLufsOf(p)?.toDouble(),
                targetChoice = com.pocketstudio.model.LoudnessTargets.choiceOf(p.mixer),
                targetWholeSong = com.pocketstudio.model.LoudnessTargets.wholeSong(p.mixer) || p.mixVersion < Project.MIX_V2)
            copies.clear()  // finished: they are the user's now
            ending = tr("Fichier prêt : %s", done.joinToString(", ") { it.name })
            AppLog.add("Export ${settings.what} ${settings.format} : ${done.size} fichier(s), ${frames / OfflineExport.SAMPLE_RATE} s" +
                if (share) " (partage)" else "")
            // « Annuler » touched at the very end: no share menu opens after the window closed.
            if (share && exportCancelled) AppLog.add("Partage : annulé à la fin, menu de partage non ouvert")
            if (share && !exportCancelled) {
                // SHARE-1 (replaces tour 9 T19's tick here): « Prêt à partager ? » (and the tuto's last step) is done
                // once an app is picked in Android's share menu (ShareSongProgress), never by the export alone.
                if (!_shareRequests.trySend(done.toList()).isSuccess) AppLog.add("Partage : fichiers non transmis au menu de partage")
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            done.forEach { it.delete() }
            held.forEach { it.wav.delete() }
            // C18-rythme-221: nor in Musique or Documents, where the first files were already copied.
            withContext(NonCancellable + Dispatchers.IO) { WavExporter.removeCopies(app, copies) }
            _export.value = _export.value.copy(running = false, files = emptyList(), stage = null,
                // What a share asked meanwhile was answered stays on screen.
                sharing = _export.value.sharing && _export.value.error != null).withResultOf(before)
        } catch (e: Exception) {
            done.forEach { it.delete() }
            held.forEach { it.wav.delete() }
            // C18-rythme-221: nor in Musique or Documents, where the first files were already copied.
            withContext(NonCancellable + Dispatchers.IO) { WavExporter.removeCopies(app, copies) }
            AppLog.add("Export : échec (${e.message})")
            // « Partager mon morceau » keeps its window open to show what went wrong.
            _export.value = _export.value.copy(running = false, files = emptyList(), stage = null,
                error = when (e) {
                    is UserMessage -> e.message
                    // Lot 1: the phone's codec stopped answering; the WAV needs none.
                    is com.pocketstudio.app.export.CodecStalledException -> tr("La compression ne répond pas sur ce téléphone : réessaie, ou partage en WAV.")
                    else -> tr("Le fichier n'a pas pu être créé : %s", e.message ?: e.javaClass.simpleName)
                })
            ending = _export.value.error
            // M-06-7: the song has its name of before, the page the one typed, for the next try.
            if (share) giveShareNameBack()
        } finally {
            // Whatever ended it (even an error that is not an Exception), the window never stays on a run that is over.
            if (_export.value.running) _export.value = _export.value.copy(running = false, stage = null, sharing = _export.value.sharing && _export.value.error != null)
            // C18-rythme-221: even after an error that is not an Exception (memory full), no copy of an unfinished export stays.
            if (copies.isNotEmpty()) withContext(NonCancellable + Dispatchers.IO) { WavExporter.removeCopies(app, copies) }
            exportHold?.end()
            padSamples.hold(emptyList(), p.tempoBpm)
            afterRender()
            // Made: the name given stays, the one typed has served. Cancelled or failed gave them back already.
            shareKept.rename = null
            shareKept.typed = null
            exportCancelled = false
            exportJob = null
            com.pocketstudio.app.export.ExportRun.end(ending)
        }
    }
}

internal fun RhythmViewModel.cancelExportBody() {
    // V2-044: a share stopped is said; Mix's own export, or nothing left to stop, is not one.
    val share = _export.value.sharing && (_export.value.running || exportJobLive || shareWaiting)
    exportCancelled = true
    running?.cancel()
    // Lot 1: whatever step it is in (waiting for the sounds, between two steps), the export stops now.
    exportJob?.cancel()
    // Testers (lot « tuto 5 »): « Annuler » closes « Je prépare ton morceau… » at once; the run ends behind it
    // (its files deleted, no share menu). A run with no job left (it died) is let go too.
    _export.value = if (!exportJobLive && !_takeSaving.value) _export.value.copy(running = false, stage = null, sharing = false)
    else _export.value.copy(sharing = false)
    if (share) {
        giveShareNameBack()
        _notice.value = tr("Partage annulé.")
    }
}
