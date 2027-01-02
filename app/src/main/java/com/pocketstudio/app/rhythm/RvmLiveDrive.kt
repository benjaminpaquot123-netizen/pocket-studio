package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.audio.finishOrRelease
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.LIVE_DRIVE_SETTLE_MS
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.Project
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.sceneView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Loudness heard live. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

// --- S6 son (G5): « ce que j'entends = ce que j'envoie » -----------------------------------
// The live loudness gain used to start at 0 dB and rise for 11 to 32 s (an Intro 6.5 LU low, a
// first Drop 1.4 LU under the export). For an assistant's song whose target is on its Drop (mix
// version 2 and later), the drive is found offline as the export finds it (FirstListen.loudPart:
// the fullest Drop rendered on its own by a private engine, its loud part brought to the target
// within the chain's 3 LU) and given to the live engine before ▶ (NativeEngine.setKnownDrive: it
// glides there and is settled, coming down only on a loss past the cap). Projects aimed at the
// whole song (mix version 1) keep the live estimate as before.
// (its state is declared next to [projectId]: the init blocks start it)

internal fun RhythmViewModel.liveDriveWanted(p: Project) = p.mixVersion >= Project.MIX_V2 && p.song.isNotEmpty() && p.style != null

/**
 * The song's shape and sound as the estimate heard it: another song made here, or (REVIEW S6)
 * another sound or mix on its tracks, estimates again.
 */
internal fun RhythmViewModel.liveDriveKeyOf(p: Project): Int = java.util.Objects.hash(p.song, p.style, p.tempoBpm, p.mixVersion, p.allScenes.size, liveSoundKeyOf(p))

/**
 * What the tracks sound like: their sounds and layers, each strip's effects, sends and quick
 * controls, the master's effects and buses, the 303's sound. Not the faders, pans, mutes nor
 * solos (son 8 review: soloing the hi-hat while playing must not estimate the drive on it).
 */
internal fun RhythmViewModel.liveSoundKeyOfBody(p: Project): Int = java.util.Objects.hash(
    p.instrumentTracks.map { listOf(it.engine, it.synth, it.plaits, it.instrument, it.sampled, it.multi, it.voice808, it.layers) },
    p.mixer.channels.map { listOf(it.inserts, it.sends, it.macros) }, p.mixer.master, p.mixer.buses, p.mixer.masterDb, p.mixer.target,
    p.acid.sound,
    // C18-rythme-396: another kit is another sound; S-81-4: so is the volume aimed at, one set by hand too.
    p.kitVersion, p.padVoices, p.drums.lanes.map { it.sample }, p.mixer.pro?.targetLufs,
)

/**
 * REVIEW S6: a change of sound or mix (a track's sound, an effect, a fader) makes the live gain
 * found before it stale (a softer sound kept a gain set for a louder one): once the edits have
 * stopped for [LIVE_DRIVE_SETTLE_MS], it is estimated again (an export's own gain, found on the
 * sound before, gives way to it too).
 */
internal fun RhythmViewModel.watchSoundForLiveDrive() {
    viewModelScope.launch {
        var last: Int? = null
        project.map { liveSoundKeyOf(it) }.distinctUntilChanged().collect { key ->
            val before = last
            last = key
            if (before == null) return@collect
            liveDriveSettle?.cancel()
            liveDriveSettle = viewModelScope.launch {
                kotlinx.coroutines.delay(LIVE_DRIVE_SETTLE_MS)
                if (liveDriveKey == null && liveDriveTriedKey == null) return@launch  // never estimated: ▶ will
                liveDriveJob?.join()  // one estimated for the sound before: this one after it
                // An export's gain gives way only when an estimate really starts for the new sound.
                val p = project.value
                val now = liveDriveKeyOf(p)
                if (!NativeEngine.isAvailable || !liveDriveWanted(p) || now == liveDriveKey || now == liveDriveTriedKey) return@launch
                liveDriveFromExport = false
                estimateLiveDrive()
            }
        }
    }
}

/** Starts the estimate when this song has none yet (worker side; posted when found). */
internal fun RhythmViewModel.estimateLiveDrive() {
    val p0 = project.value
    if (!NativeEngine.isAvailable || !liveDriveWanted(p0) || liveDriveFromExport) return
    if (liveDriveJob?.isActive == true || liveDriveKey == liveDriveKeyOf(p0) || liveDriveTriedKey == liveDriveKeyOf(p0)) return
    // Dispatched (never run inside the constructor that may start it: the sounds' loaders come later).
    liveDriveJob = viewModelScope.launch(Dispatchers.Main) {
        awaitSoundsLoaded()
        val p = project.value
        if (!liveDriveWanted(p)) return@launch
        val key = liveDriveKeyOf(p)
        liveDriveTriedKey = key
        val index = com.pocketstudio.model.FirstListen.loudPart(p)
        val part = p.song.getOrNull(index) ?: return@launch
        val frames = Math.round(com.pocketstudio.model.FirstListen.loudSteps(p, index) * 15.0 / p.tempoBpm * OfflineExport.SAMPLE_RATE)
        val job = finishOrRelease(Dispatchers.Default, OfflineExport::close) { OfflineExport() } ?: return@launch
        val report = try {
            NativeEngine.captureInto(job) {
                // The part on its own, as ▶ plays it: the song's curves where it first plays.
                syncEngine(p.sceneView(part.scene))
                pushPart(p, part.scene, part)
                NativeEngine.setMetronome(false)
                applySongCurves(p, part.scene)
                NativeEngine.captureAt(0)
                NativeEngine.leaveSong()
                NativeEngine.captureAt(-1)
            }
            withContext(Dispatchers.Default) {
                // Its report only: no multi-MB array of samples thrown away (S6 review).
                if (job.renderForReport(frames, 0)) job.report() else null
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            AppLog.add("Gain du direct : estimation impossible (${e.message})")
            null
        } finally {
            withContext(kotlinx.coroutines.NonCancellable + Dispatchers.Main) { job.close() }
        }
        // Only a Drop-aimed render knows the loud part; an export that came in meanwhile wins.
        val found = report?.takeIf { it.loudLufs != null } ?: return@launch
        val drive = found.driveDb.toFloat()
        if (liveDriveFromExport) return@launch
        liveDriveDb = drive
        liveDriveLevel = knownLevelOf(p, found)
        liveDriveKey = key
        liveDriveAim = loudnessAim(p)
        // Taken at once while the song plays; before ▶ the engine keeps it until the target comes on.
        // Son 8 review: a new estimate (the sound changed) that would push the drive up while the
        // song plays or a take records waits for the next ▶; one that brings it down is taken.
        val busy = _transport.value.playing || _recording.value
        val given = liveDriveGiven
        if (busy && given != null && drive > given) return@launch
        if (liveDriveAim != loudnessAim(project.value)) return@launch  // aimed elsewhere meanwhile
        giveKnownDrive(p, drive, liveDriveLevel)
        if (_transport.value.playing) liveDrivePlayedKey = key
        AppLog.add("Gain du direct : ${"%+.1f".format(drive)} dB (estimé sur « ${com.pocketstudio.model.video.VideoPlanner.partLabel(p, part.scene)} »)")
    }
}

/**
 * S7 son (mix version 4): the level, before the drive, of the loud part [report]'s drive was found
 * on (its loud part's loudness, minus the drive, plus what the chain took off); NaN before.
 */
internal fun RhythmViewModel.knownLevelOf(p: Project, report: com.pocketstudio.engine.ExportReport): Float {
    val loud = report.loudLufs ?: return Float.NaN
    return if (p.mixVersion >= Project.MIX_V4) (loud - report.driveDb + report.lossDb).toFloat() else Float.NaN
}

/**
 * The known drive to the live engine; with mix version 4 its level first (MasterChain::setKnownLevel:
 * an Intro quieter than that, limited harder, leaves the drive where the export has it). The
 * projects made before send the drive alone, as in S6.
 */
internal fun RhythmViewModel.giveKnownDrive(p: Project, drive: Float, level: Float) {
    liveDriveGiven = drive
    liveDriveGivenAim = loudnessAim(p)
    if (p.mixVersion >= Project.MIX_V4) NativeEngine.setKnownLevel(level)
    NativeEngine.setKnownDrive(drive)
}

/** The live bench and tests: the estimate started (if any) is done. */
@androidx.annotation.VisibleForTesting
internal suspend fun RhythmViewModel.awaitLiveDriveForTestBody() {
    estimateLiveDrive()
    liveDriveJob?.join()
}
