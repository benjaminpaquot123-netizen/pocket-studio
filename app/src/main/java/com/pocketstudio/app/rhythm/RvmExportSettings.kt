package com.pocketstudio.app.rhythm

import android.app.Application
import android.net.Uri
import com.pocketstudio.app.audio.AudioDecoder
import com.pocketstudio.app.export.ExportSpan
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.MAX_CHECK_SECONDS
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.MAX_EXPORT_BARS
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.MAX_LONG_EXPORT_BARS
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.SHARE_FORMAT_KEY
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.fileWordOf
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project
import com.pocketstudio.model.currentSceneContent
import com.pocketstudio.model.exportEndBars
import com.pocketstudio.model.i18n.tr
import java.io.File

// Export: what, format and loudness. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

internal fun RhythmViewModel.sharedFormat(): ExportFormat? =
    sharePrefs.getString(SHARE_FORMAT_KEY, null)?.let { com.pocketstudio.app.export.SharePrefs.parse(it) }

internal fun RhythmViewModel.sceneBars(p: Project) = (p.currentSceneContent().stepsFor(p.stepsPerBar) / p.stepsPerBar).coerceIn(1, MAX_EXPORT_BARS)

/** Where the audio clips and the remix's song end (its length from the stems loaded when the project does not know it). */
internal fun RhythmViewModel.exportEnd(p: Project): Int =
    p.exportEndBars(p.remix.seconds.takeIf { it > 0 } ?: remixSeconds.value.takeIf { stemsId == p.remix.setId } ?: 0.0)

internal fun RhythmViewModel.setExportBarsBody(bars: Int) {
    val max = maxOf(MAX_EXPORT_BARS, exportEnd(project.value).coerceAtMost(MAX_LONG_EXPORT_BARS))
    _export.value = _export.value.copy(bars = bars.coerceIn(1, max), barsChosen = true)
}

internal fun RhythmViewModel.setExportWhatBody(what: ExportWhat) {
    _export.value = _export.value.copy(what = what, whatChosen = true)
}

internal fun RhythmViewModel.setExportFormatBody(format: ExportFormat) {
    _export.value = _export.value.copy(format = format, formatChosen = true)
}

internal fun RhythmViewModel.setExportFadeBody(fade: ExportFade) {
    _export.value = _export.value.copy(fade = fade, fadeChosen = true)
}

internal fun RhythmViewModel.setExportNoLimiterBody(on: Boolean) {
    _export.value = _export.value.copy(noLimiter = on)
}

/** « 44,1 kHz » for the next exports (48 kHz otherwise). */
internal fun RhythmViewModel.setExportCdRateBody(on: Boolean) {
    _export.value = _export.value.copy(cdRate = on)
}

/** « 16 bits » for the next WAV and FLAC exports (24 otherwise). */
internal fun RhythmViewModel.setExportBits16Body(on: Boolean) {
    _export.value = _export.value.copy(bits16 = on)
}

/** The master's « Cible » (saved with the project): the engine brings the mix to its loudness. */
internal fun RhythmViewModel.setLoudnessTargetBody(target: com.pocketstudio.model.LoudnessTarget) {
    session.edit("mix-loudness-target") { p -> p.copy(mixer = com.pocketstudio.model.LoudnessTargets.withTarget(p.mixer, target)) }
    sendLoudnessTarget()
}

/**
 * Audit ultra round 1 (n° 13-15): « Volume visé », the one loudness target of the app (Auto, Club,
 * Streaming, Apple Music, a free value, none): every screen, the engine and the export read it.
 */
internal fun RhythmViewModel.chooseLoudnessTargetBody(choice: com.pocketstudio.model.TargetChoice, freeLufs: Float?) {
    session.edit(if (choice == com.pocketstudio.model.TargetChoice.FREE) "pro-target" else "mix-loudness-target") { p ->
        p.copy(mixer = com.pocketstudio.model.LoudnessTargets.choose(p.mixer, choice, freeLufs))
    }
    sendLoudnessTarget()
}

/** The target [p] is brought to here: its own, or its course's when it has no style (lot RESTES, R2). */
internal fun RhythmViewModel.targetLufsOfBody(p: Project): Float? = com.pocketstudio.model.LoudnessTargets.of(p, courseStyle)

/** Lot RESTES, R2: a course of [style] starts (null: it ends); the live target follows at once. */
internal fun RhythmViewModel.setCourseStyleBody(style: String?) {
    if (courseStyle == style) return
    courseStyle = style
    sendLoudnessTarget()
    // T12-05: the Guide's target follows at once (only a Guide already made: it reads the style when it starts).
    if (guideMade.isInitialized()) guide.courseStyleChanged()
}

/** The project's target to the live engine, after any gain found for another one is forgotten. */
internal fun RhythmViewModel.sendLoudnessTarget() {
    if (!NativeEngine.isAvailable) return
    forgetOtherDrive()
    NativeEngine.setLoudnessTarget(loudnessLufs(project.value))
}

/** What [p] aims at: the loudness, and over the whole song or its loud part. */
internal fun RhythmViewModel.loudnessAim(p: Project): Pair<Float?, Boolean> = targetLufsOf(p) to com.pocketstudio.model.LoudnessTargets.wholeSong(p.mixer)

/**
 * C18-rythme-464: the gain the engine was given was found for another aim: forgotten, so that ▶
 * starts from what the song needs now. Never while the song plays (its volume would jump): at the next ▶.
 */
internal fun RhythmViewModel.forgetOtherDrive() {
    val given = liveDriveGivenAim ?: return
    if (_transport.value.playing || given == loudnessAim(project.value)) return
    NativeEngine.resetLoudnessEstimate()
    liveDriveGivenAim = null
    liveDriveGiven = null
    liveDrivePlayedKey = null
}

internal fun RhythmViewModel.loudnessLufs(p: Project): Float? {
    // Lot E: syncEngine sends the target from here (live, or into an export being described): the
    // master pro's settings go with it, to the same engine.
    pushMasterPro(p)
    return targetLufsOf(p)
}

/** Lot E: the pro target's mode, the ceiling and the limiter's settings (the defaults: the master as before). */
internal fun RhythmViewModel.pushMasterPro(p: Project) {
    val pro = p.mixer.pro ?: com.pocketstudio.model.MasterPro()
    // « Streaming » and the pro values aim at the whole song (as the platforms measure it), « Auto » and « Club » at the Drop.
    NativeEngine.setTargetWholeSong(com.pocketstudio.model.LoudnessTargets.wholeSong(p.mixer))
    NativeEngine.setMasterCeiling(pro.ceilingDb)
    NativeEngine.setLimiterAttack(pro.attack)
    NativeEngine.setLimiterRelease(pro.release)
}

/** Lot E: « Avancé » › the file's final form. */
internal fun RhythmViewModel.setExportOptionsBody(options: com.pocketstudio.app.export.ExportOptions) {
    // R56: a part chosen now is the one of the song as it is now (earlier versions forgotten).
    if (options.part != withExportPart(_export.value, project.value).pro.part) {
        exportPartFor.clear()
        exportPartLast = null
        options.part?.let { recordExportPart(project.value.song, it) }
    }
    _export.value = _export.value.copy(pro = options)
}

internal fun RhythmViewModel.setStemsWithMasterBody(on: Boolean) {
    _export.value = _export.value.copy(stemsWithMaster = on)
}

/** The master's gain before the limiter, in dB (saved with the project). */
internal fun RhythmViewModel.setMasterDbBody(db: Float) {
    session.edit("mix-master-db") { p -> p.copy(mixer = p.mixer.copy(masterDb = db.coerceIn(Mixer.MASTER_MIN_DB, Mixer.MASTER_MAX_DB))) }
    if (NativeEngine.isAvailable) NativeEngine.setMasterGain(project.value.mixer.masterGain)
}

/** The card's settings as « Exporter » runs them on [p]. */
internal fun RhythmViewModel.cardExportSettings(p: Project) = withExportPart(_export.value, p).forProject(sceneBars(p), p.song.isNotEmpty(), exportEnd(p))

/** The length the card's next export renders (tests: three exports in a row, parts removed). */
internal fun RhythmViewModel.nextExportSpanBody(): ExportSpan = project.value.let { exportSpan(cardExportSettings(it), it) }

/**
 * [ExportSpan.of], a loop's tail held to one loop length (lot C04, SEA-54): a 1-bar loop rendered
 * 2 s of music then up to 10 s of tail, the bar sitting near the middle for long seconds.
 */
internal fun RhythmViewModel.exportSpan(settings: ExportUi, p: Project): ExportSpan = ExportSpan.of(settings, p).let { span ->
    if (settings.what == ExportWhat.Loop) span.copy(tailFrames = minOf(span.tailFrames, span.keptFrames)) else span
}

/** The word an export's file name gets for [p]'s target: « club », « streaming », « apple-music », « -11lufs »; null for « Auto » or none. */
internal fun RhythmViewModel.targetFileWord(p: Project): String? = when (com.pocketstudio.model.LoudnessTargets.choiceOf(p.mixer)) {
    // Round 3, n° 38: in the app's language, as the other words of the name (« 클럽 », « 스트리밍 », not « streaming »).
    com.pocketstudio.model.TargetChoice.CLUB -> fileWordOf("club", tr("Club"))
    com.pocketstudio.model.TargetChoice.STREAMING -> fileWordOf("streaming", tr("Streaming"))
    com.pocketstudio.model.TargetChoice.APPLE -> "apple-music"
    com.pocketstudio.model.TargetChoice.FREE -> com.pocketstudio.model.LoudnessTargets.of(p)?.let { "${Math.round(-it)}lufs" }
    else -> null
}

/**
 * The true peak (dBTP) of [file] decoded as a player would (null when it cannot be read: the
 * file, already encoded, is kept as it is; a stuck decoder too, review M1). Read as it is
 * decoded: nothing written to disk. A cancel throws. Blocking.
 */
internal fun RhythmViewModel.decodedTruePeak(app: Application, file: File, isCancelled: () -> Boolean, progress: (Float) -> Unit = {}): Double? =
    com.pocketstudio.app.export.M4aGuard.checkOrKeep({ AppLog.add("M4A : vérification impossible ($it), fichier gardé") }) {
        var meter: com.pocketstudio.app.export.TruePeakMeter? = null
        try {
            AudioDecoder.scan(app, Uri.fromFile(file), MAX_CHECK_SECONDS, isCancelled, progress) { channels, v ->
                (meter ?: com.pocketstudio.app.export.TruePeakMeter(channels).also { meter = it }).add(v)
            }
        } catch (e: AudioDecoder.CancelledException) {
            throw kotlinx.coroutines.CancellationException("annulé")
        }
        meter?.peakDb
    }
