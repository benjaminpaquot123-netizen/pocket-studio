package com.pocketstudio.app.rhythm

import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.i18n.trCount
import com.pocketstudio.model.RemixVoice
import com.pocketstudio.app.report.forUser
import com.pocketstudio.app.report.AppLog
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.net.Uri
import android.provider.OpenableColumns
import com.pocketstudio.app.audio.AudioDecoder
import com.pocketstudio.app.audio.AudioEdits
import com.pocketstudio.app.Metrics
import com.pocketstudio.app.audio.MicRecorder
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.export.WavExporter
import com.pocketstudio.app.export.ExportSpan
import com.pocketstudio.app.instruments.InstrumentLibrary
import com.pocketstudio.engine.Preset
import com.pocketstudio.engine.SoundFont
import com.pocketstudio.model.InstrumentChoice
import com.pocketstudio.app.playback.PlaybackService
import com.pocketstudio.app.playback.PlaybackStatus
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.NativeSample
import com.pocketstudio.engine.NativeStems
import com.pocketstudio.app.remix.StemSet
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.model.Remix
import com.pocketstudio.model.hasMusicOfItsOwn
import com.pocketstudio.model.remixOverrunSeconds
import com.pocketstudio.model.remixSteps
import com.pocketstudio.model.remixEndBars
import com.pocketstudio.model.heardSceneSteps
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.LiveCells
import com.pocketstudio.model.withRecordedCell
import com.pocketstudio.model.withCopiedCell
import com.pocketstudio.model.withAudioInCell
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.LiveDivision
import com.pocketstudio.app.live.LiveFxUi
import com.pocketstudio.model.liveColumnsMask
import com.pocketstudio.model.liveRowsShown
import com.pocketstudio.model.writeJournal
import com.pocketstudio.model.keepingVersion
import com.pocketstudio.model.takeUndoTarget
import com.pocketstudio.model.restoreVersion
import com.pocketstudio.model.dropVersion
import com.pocketstudio.model.liveQuantumSteps
import com.pocketstudio.model.liveLaunchSteps
import com.pocketstudio.model.nextLaunchStep
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Macros
import com.pocketstudio.model.insertsOf
import com.pocketstudio.model.withInsertScenes
import com.pocketstudio.model.withInsertsSwapped
import com.pocketstudio.model.FxPresets
import com.pocketstudio.model.currentSceneContent
import com.pocketstudio.model.withFx
import com.pocketstudio.model.longFxLimitNotice
import com.pocketstudio.model.longFxOverLimit
import com.pocketstudio.model.keptFx
import com.pocketstudio.model.withKeptFx
import com.pocketstudio.model.withoutStaleInsertLanes
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.everySoundFile
import com.pocketstudio.model.copySceneTo
import com.pocketstudio.model.firstEmptyScene
import com.pocketstudio.model.clearCurrentScene
import com.pocketstudio.model.sceneView
import com.pocketstudio.model.inTime
import com.pocketstudio.model.withCaptured
import com.pocketstudio.model.switchScene
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.Insert
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.AcidGenerator
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.model.AcidStep
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Hit
import com.pocketstudio.model.PadVoice
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.Scale
import com.pocketstudio.model.Note
import com.pocketstudio.model.Performance
import com.pocketstudio.model.Progression
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.ArpMode
import com.pocketstudio.model.PadLayer
import com.pocketstudio.model.PadSample
import com.pocketstudio.app.export.AacEncoder
import com.pocketstudio.app.export.FlacEncoder
import com.pocketstudio.app.export.Loudness
import com.pocketstudio.model.HeardNote
import com.pocketstudio.model.Transcription
import com.pocketstudio.separation.BasicPitch
import com.pocketstudio.model.AcidSound
import com.pocketstudio.model.Favorites
import com.pocketstudio.model.NamedSound
import com.pocketstudio.model.PlaitsPatch
import com.pocketstudio.model.SoundCategories
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.SampledPatch
import com.pocketstudio.model.RootNote
import com.pocketstudio.model.remixCellOf
import com.pocketstudio.model.sampleFiles
import com.pocketstudio.model.Project
import com.pocketstudio.model.hasOwnFx
import com.pocketstudio.model.routesPad
import com.pocketstudio.app.session.applyTo
import com.pocketstudio.app.session.doneText
import com.pocketstudio.app.session.refusal
import com.pocketstudio.model.partEnergy
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.MidiMapping
import com.pocketstudio.model.partView
import com.pocketstudio.model.stemView
import com.pocketstudio.model.partHeard
import com.pocketstudio.model.partSteps
import com.pocketstudio.model.writeTake
import com.pocketstudio.model.takeParts
import com.pocketstudio.model.liveStateOf
import com.pocketstudio.model.songCurveCommands
import com.pocketstudio.model.CurveCommand
import com.pocketstudio.model.Layers
import com.pocketstudio.model.addLayer
import com.pocketstudio.model.allLayers
import com.pocketstudio.model.allTrackSounds
import com.pocketstudio.model.editLayer
import com.pocketstudio.model.layersOf
import com.pocketstudio.model.removeLayer
import com.pocketstudio.model.setLayer
import com.pocketstudio.model.subAsLayer
import com.pocketstudio.model.hasPoints
import com.pocketstudio.model.withPartScene
import com.pocketstudio.model.sceneSteps
import com.pocketstudio.model.togglePartTrack
import com.pocketstudio.model.songBars
import com.pocketstudio.model.withBeatsPerBar
import com.pocketstudio.model.followSongIndex
import com.pocketstudio.model.songIndexAfterRemoval
import com.pocketstudio.model.songIndexAfterMove
import com.pocketstudio.model.songIndexAfterInsert
import com.pocketstudio.model.songIndexAcross
import com.pocketstudio.model.songNextIndexLooped
import com.pocketstudio.model.splitSongPart
import com.pocketstudio.model.renameScene
import com.pocketstudio.model.removeEmptyScene
import com.pocketstudio.model.moveScene
import com.pocketstudio.model.SceneMove
import com.pocketstudio.model.insertSongPart
import com.pocketstudio.model.songEndPlace
import com.pocketstudio.model.duplicateSongPart
import com.pocketstudio.model.moveSongPart
import com.pocketstudio.model.removeSongPart
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.PendingTakes
import com.pocketstudio.model.TakeAnchor
import com.pocketstudio.model.micTrackFor
import com.pocketstudio.model.partAt
import com.pocketstudio.model.restorePreviousTake
import com.pocketstudio.model.chooseTake
import com.pocketstudio.model.withSongRepeats
import com.pocketstudio.model.previousTakeFiles
import com.pocketstudio.model.versionSampleFiles
import com.pocketstudio.model.songCurvesAt
import com.pocketstudio.model.acidKnobsDriven
import com.pocketstudio.model.automationBefore
import com.pocketstudio.model.songStepOf
import com.pocketstudio.model.takeStart
import com.pocketstudio.model.PunchIn
import com.pocketstudio.model.passageBase
import com.pocketstudio.model.passageForgets
import com.pocketstudio.model.withKeptTake
import com.pocketstudio.model.withPadsSetAside
import com.pocketstudio.model.withPadsTrack
import com.pocketstudio.model.withPassage
import com.pocketstudio.model.withTake
import com.pocketstudio.model.withFirstTakeLevel
import com.pocketstudio.model.takeForgets
import com.pocketstudio.model.addAudioTrack
import com.pocketstudio.model.cellHasContent
import com.pocketstudio.model.exportEndBars
import com.pocketstudio.model.remixFromStepAlone
import com.pocketstudio.model.remixStemStart
import com.pocketstudio.model.onlyPassage
import com.pocketstudio.model.withSongSections
import com.pocketstudio.model.cutStem
import com.pocketstudio.model.moveStemPiece
import com.pocketstudio.model.fadeStemPiece
import com.pocketstudio.model.removeStemPiece
import com.pocketstudio.model.resetStem
import com.pocketstudio.model.piecesOf
import com.pocketstudio.model.pieceAt
import com.pocketstudio.model.remixTimeAtStep
import com.pocketstudio.model.remixSecondsPerStep
import com.pocketstudio.model.stemClipFrames
import com.pocketstudio.model.withRemixCutAtSongEnd
import com.pocketstudio.model.withSongLengthenedForRemix
import com.pocketstudio.model.withRemixPlaced
import com.pocketstudio.model.audioPlays
import com.pocketstudio.model.removeAudioTrack
import com.pocketstudio.model.withAudioTrack
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.multiPacks
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import com.pocketstudio.model.addTrack
import com.pocketstudio.model.sceneTitle
import com.pocketstudio.model.editedShownScene
import com.pocketstudio.model.duplicateTrack
import com.pocketstudio.model.removeTrack
import com.pocketstudio.model.removeFirstTrack
import com.pocketstudio.model.withClearedCell
import com.pocketstudio.model.forgetTake
import com.pocketstudio.model.firstTrackDeleted
import com.pocketstudio.model.intoFirstTrack
import com.pocketstudio.model.ProjectSession
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.SynthPatch
import com.pocketstudio.model.TapTempo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import com.pocketstudio.app.audio.finishOrRelease
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.asCoroutineDispatcher
import kotlin.math.roundToInt
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import java.io.File

sealed interface LibraryState {
    data object Missing : LibraryState
    data class Downloading(val progress: Float) : LibraryState
    data object Loading : LibraryState
    data class Ready(val presets: List<Preset>) : LibraryState
    data class Failed(val message: String) : LibraryState
}

/** A microphone take on an audio track: [waiting] during the count-in; [song]: over the whole song. */
/** A microphone take in progress; [beatsLeft]: beats of count-in still to come (0 once it records). */
data class AudioRecordingUi(val track: Int, val waiting: Boolean = true, val seconds: Float = 0f, val level: Float = 0f, val song: Boolean = false, val beatsLeft: Int = 0)

/** Where the next microphone take goes: the scene shown, or the whole song from part [fromPart]. */
data class RecordTarget(val song: Boolean = false, val fromPart: Int = 0)

/**
 * « Enregistrer sur » until the user picks: once there is a song, the whole song from the first
 * part of the scene shown (a take then sits at its place in the song); else the scene.
 */
fun defaultRecordTarget(p: Project): RecordTarget =
    if (p.song.isEmpty()) RecordTarget() else RecordTarget(song = true, fromPart = p.song.indexOfFirst { it.scene == p.scene }.coerceAtLeast(0))

/** The keyboard's arpeggiator: [steps] sixteenths per note (0.5 = 1/32 … 4 = 1/4). */
data class ArpUi(val on: Boolean = false, val steps: Float = 1f, val mode: Int = 0, val octaves: Int = 1, val gate: Float = 0.5f)

/** Live playing settings of the keyboard. */
data class PlayUi(val bend: Float = 0f, val mod: Float = 0f, val sustain: Boolean = false, val arp: ArpUi = ArpUi())

sealed interface SampleTask {
    data object Idle : SampleTask
    /** [cancellable]: an « Annuler » stops it (the song recorded onto a pad). */
    data class Busy(val message: String, val cancellable: Boolean = false) : SampleTask
    data class Recording(val seconds: Float, val level: Float) : SampleTask
    data class Failed(val message: String) : SampleTask
}

/** What an export renders: the current loop, the whole song (scenes chained), or each track apart. */
enum class ExportWhat { Loop, Song, Stems }

/** WAV 24 bits (studio quality), FLAC (the same, about half the size) or M4A/AAC (about ten times smaller, for sharing). */
enum class ExportFormat(val extension: String, val mime: String) { Wav("wav", "audio/wav"), M4a("m4a", "audio/mp4"), Flac("flac", "audio/flac") }

/** « Fondu de fin »: the end of an export fades to silence over [seconds] (none for a loop by default). */
enum class ExportFade(val seconds: Int) {
    None(0), Short(3), Long(8);

    val label: String get() = when (this) {
        None -> tr("Aucun")
        Short -> tr("Court")
        Long -> tr("Long")
    }
}

data class ExportUi(
    /** Length of « La scène », in bars: the scene's own ([sceneBars]) until the user picks one. */
    val bars: Int = 4,
    val barsChosen: Boolean = false,
    /** The current scene's length in bars (offered among the lengths). */
    val sceneBars: Int = 4,
    /**
     * The bar where the audio clips heard and the remix's song end (« Partager » without a song,
     * and « La scène » until a length is picked, last at least that long).
     */
    val audioBars: Int = 0,
    /** The whole song when the project has one, the scene otherwise, until the user picks. */
    val what: ExportWhat = ExportWhat.Loop,
    val whatChosen: Boolean = false,
    val format: ExportFormat = ExportFormat.Wav,
    /** Tour 11 (B a): the format was picked in the Mix; « Partager » then starts from it rather than overwrite it. */
    val formatChosen: Boolean = false,
    /** A short fade for the song, none for a loop, until the user picks; never on separate tracks. */
    val fade: ExportFade = ExportFade.None,
    val fadeChosen: Boolean = false,
    /** « Sans limiteur (pour le mastering) »: the mix without the master's limiter, in 32-bit float WAV. */
    val noLimiter: Boolean = false,
    /** Separate tracks through the master's effects and limiter (off: they add back up to the mix). */
    val stemsWithMaster: Boolean = false,
    /** « Partager mon morceau »: this export opens the share sheet when it is done. */
    val sharing: Boolean = false,
    val running: Boolean = false,
    val progress: Float = 0f,
    /** Step being done ("Batterie 1/4", "Compression M4A"…). */
    val stage: String? = null,
    val files: List<File> = emptyList(),
    val savedInMusic: Boolean = false,
    /** Audit ultra round 2 (n° 10): the text report (« Rapport avec le fichier ») was copied to Documents › BenStudio. */
    val reportInDocuments: Boolean = false,
    /** Integrated loudness of the exported mix in LUFS (null for stems or silence). */
    val loudness: Double? = null,
    /** The exported mix's true peak (dBTP) and length (seconds), measured on the file; null for stems. */
    val truePeakDb: Double? = null,
    val seconds: Double? = null,
    /** S5: what the master chain took off the mix for its loudness target (dB, the « tassé » line); null without one. */
    val lossDb: Double? = null,
    /** Phase 38: an M4A's true peak once decoded again (what a player hears), null when not checked. */
    val decodedPeakDb: Double? = null,
    /** The file written: its format, rate and bits (the report says them). */
    val writtenRate: Int = 48000,
    val writtenBits: Int = 24,
    /** The format the last export was written in (« Partager » may use another than the card's). */
    val writtenFormat: ExportFormat? = null,
    /** « 44,1 kHz » (the CD's rate, resampled after the master) instead of 48 kHz. */
    val cdRate: Boolean = false,
    /** « 16 bits » (dithered) instead of 24 for WAV and FLAC. */
    val bits16: Boolean = false,
    val error: String? = null,
    /** Lot E (« Master pro »): the file's final form under « Avancé » (its defaults: the export as before). */
    val pro: com.pocketstudio.app.export.ExportOptions = com.pocketstudio.app.export.ExportOptions(),
    /** Lot E: the last mix's full report (the pro readings), null for separate tracks. */
    val proReport: com.pocketstudio.engine.ExportReport? = null,
    /** Decision 1A: the loudness the last mix aimed at (LUFS; null without a target), to say when it stayed under it. */
    val targetLufs: Double? = null,
    /** Audit ultra round 1 (n° 15): which target that was (its name in the report), and whether it aimed at the whole song (else the Drop). */
    val targetChoice: com.pocketstudio.model.TargetChoice = com.pocketstudio.model.TargetChoice.OFF,
    val targetWholeSong: Boolean = true,
    /** Lot E: the song's parts and bars (« Plage exportée »). */
    val parts: Int = 0,
    val songBars: Int = 0,
    /** Audit ultra round 3 (n° 13): the name typed in « Prêt à partager ? » for this file (the project keeps its own); null: the project's. */
    val fileTitle: String? = null,
    /** Audit ultra round 3 (n° 12, seat F d 48): the project the files were made from ([madeHash]); null: no files. */
    val madeFrom: Int? = null,
) {
    /**
     * Audit ultra round 3 (n° 11): these settings with the result of [earlier] (its files still there, its report):
     * a cancelled run gives back what the one before it made.
     */
    fun withResultOf(earlier: ExportUi): ExportUi {
        val kept = earlier.files.filter { it.exists() }
        if (kept.isEmpty()) return this
        return copy(
            files = kept, savedInMusic = earlier.savedInMusic, reportInDocuments = earlier.reportInDocuments, loudness = earlier.loudness,
            truePeakDb = earlier.truePeakDb, seconds = earlier.seconds, lossDb = earlier.lossDb, decodedPeakDb = earlier.decodedPeakDb,
            writtenRate = earlier.writtenRate, writtenBits = earlier.writtenBits, writtenFormat = earlier.writtenFormat, proReport = earlier.proReport,
            targetLufs = earlier.targetLufs, targetChoice = earlier.targetChoice, targetWholeSong = earlier.targetWholeSong, madeFrom = earlier.madeFrom,
        )
    }

    /** Audit ultra round 3 (n° 12): the files were made from another state of the project than [now]: never offered to share as they are. */
    fun staleFor(now: Project): Boolean = files.isNotEmpty() && madeFrom != null && madeFrom != madeHash(now)

    val file: File? get() = files.firstOrNull()

    /** The end-of-export report in plain words (phase 38), for the mix (null for separate tracks). */
    val summary: com.pocketstudio.app.export.ExportSummary? get() = loudness?.let {
        com.pocketstudio.app.export.ExportSummary(
            seconds, it, decodedPeakDb ?: truePeakDb, checkedAfterCompression = decodedPeakDb != null,
            sampleRate = writtenRate, bits = writtenBits,
            format = when (writtenFormat ?: format) { ExportFormat.M4a -> "M4A"; ExportFormat.Flac -> "FLAC"; ExportFormat.Wav -> "WAV" },
        )
    }

    /** Audit ultra round 1 (n° 15): the short report in numbers (LUFS, dBTP, format, length, target and why), for the mix. */
    val bilan: com.pocketstudio.app.export.ExportBilan? get() = summary?.let { s ->
        com.pocketstudio.app.export.ExportBilan(
            loudness, decodedPeakDb ?: truePeakDb, s.formatLine(), seconds, targetChoice, targetLufs, targetWholeSong, proReport?.loudLufs, lossDb,
        )
    }

    /**
     * These settings for a scene [sceneBars] long whose audio clips and remix end on bar [audioBars]:
     * the loop « Partager » sends is the default (audit ultra round 3, n° 14, seats A d 3, F d 7: Mix said
     * « 1 mesure » where « Prêt à partager ? » said 8 bars, 0:16): the scene repeated up to 8 bars, or up to
     * where the audio clips and the remix end ([com.pocketstudio.app.export.ShareSong.loopBars]).
     */
    fun forScene(sceneBars: Int, audioBars: Int = 0): ExportUi = copy(
        sceneBars = sceneBars, audioBars = audioBars,
        bars = if (barsChosen) bars else com.pocketstudio.app.export.ShareSong.loopBars(sceneBars, audioBars),
    )

    /** These settings for a project: the scene's length, the song if there is one, the fade that goes with it. */
    fun forProject(sceneBars: Int, hasSong: Boolean, audioBars: Int = 0): ExportUi {
        val w = if (whatChosen) what else if (hasSong) ExportWhat.Song else ExportWhat.Loop
        val f = when {
            w == ExportWhat.Stems -> ExportFade.None
            fadeChosen -> fade
            else -> defaultFade(w)
        }
        return forScene(sceneBars, audioBars).copy(what = w, fade = f)
    }

    /** No limiter was asked for (« Sans limiteur », or separate tracks without the master). */
    val limiterOff: Boolean get() = if (what == ExportWhat.Stems) !stemsWithMaster else noLimiter

    /**
     * The export goes through the master's limiter. Without it only a float WAV keeps the peaks
     * over 0 dBFS: M4A and FLAC would clip them hard, so they always keep it.
     */
    val limited: Boolean get() = !limiterOff || format != ExportFormat.Wav

    /** Through the master's effects: separate tracks skip them unless asked (together they give back the mix). */
    val masterFx: Boolean get() = what != ExportWhat.Stems || stemsWithMaster

    /** Frames the end of this export fades over at 48 kHz: never more than half of the [frames] rendered. */
    fun fadeFrames(frames: Long): Long =
        if (what == ExportWhat.Stems) 0L else minOf(fade.seconds.toLong() * com.pocketstudio.engine.OfflineExport.SAMPLE_RATE, frames / 2)

    companion object {
        fun defaultFade(what: ExportWhat) = if (what == ExportWhat.Song) ExportFade.Short else ExportFade.None

        /**
         * What [madeFrom] keeps of a project: all that is heard (its name only names the file). Round 3 review: never what
         * no export plays (a challenge's stars, the Pad Live page shown, the MIDI map, the song's versions kept aside):
         * a star won in Pad Live called the song « changé depuis cet export » and took its « Partager » away.
         * T5-ALERTE: nor the Guide's cards (sharing ticks « Prêt à partager ? »: the song just shared was called changed).
         * Lot 6, U3 (seat A c, screens 14, 20, 24): nor, once there is a song, the part shown (the screens follow the part
         * playing): the same project seen on another part. Without a song the loop shared is the part shown: it counts.
         */
        fun madeHash(p: Project): Int =
            (if (p.song.isNotEmpty()) p.switchScene(0) else p).let { q ->
                q.copy(
                    name = "", midiMap = emptyList(), songVersions = emptyList(), padLive = p.padLive.copy(stars = emptyList(), page = 0),
                    guide = com.pocketstudio.model.guide.GuideState.EMPTY,
                    // Tour 6, seat A c (E2): the volume the NEXT file aims at (« Streaming », « Club », « Auto ») is no change of the
                    // song: choosing it called the song « changé depuis cet export ».
                    mixer = withoutTarget(q.mixer),
                )
            }.hashCode()

        /**
         * [m] without its loudness target. Lot C03, SEA-60: a pro part left with nothing but the target counts as none
         * (« Apple Music » then « Streaming » turned it from default to absent: « changé depuis cet export »).
         */
        private fun withoutTarget(m: com.pocketstudio.model.Mixer): com.pocketstudio.model.Mixer =
            m.copy(target = com.pocketstudio.model.LoudnessTarget.OFF, pro = m.pro?.copy(targetLufs = null, free = false)?.takeUnless { it.isDefault })

        /** [p] aiming at [m]'s loudness target (its « Cible » and its pro value), the rest of its mixer as it is. */
        internal fun withTargetOf(p: Project, m: com.pocketstudio.model.Mixer): Project = p.copy(
            mixer = p.mixer.copy(
                target = m.target,
                pro = (p.mixer.pro ?: com.pocketstudio.model.MasterPro()).copy(targetLufs = m.pro?.targetLufs, free = m.pro?.free ?: false)
                    .takeUnless { it.isDefault },
            ),
        )
    }
}

/** What the audio engine is doing right now, polled for the playhead and pad lights. */
data class LiveUi(val currentStep: Int = -1, val litPads: Set<Int> = emptySet(), val absoluteStep: Int = -1, val songStep: Int = -1)

/** Peaks (0..1) of each stem for the waveform view, and the song length in frames at 48 kHz. */
class StemOverview(val peaks: List<FloatArray>, val frames: Long)

/**
 * Session state. [pending]: the scene waiting to take over; [songIndex]: the song part playing
 * (-1: not the song). [removed]: that part was taken out of the song while it played and still
 * finishes ([songIndex] then only says the song plays). [queued]: the part chosen to come next
 * (-1: the one after [songIndex]; while a removed part finishes, the part that followed it).
 * [ending]: the song ends after the part playing (the engine stops on its last bar line).
 */
data class SessionUi(
    val pending: Int? = null,
    val songIndex: Int = -1,
    val removed: SongPart? = null,
    val queued: Int = -1,
    val ending: Boolean = false,
) {
    /** The part to light up in the song: none while a removed one finishes. */
    val shownSongIndex: Int get() = if (removed == null) songIndex else -1

    /**
     * The part that comes next in a song of [size] parts, or -1 (not playing the song, or it ends);
     * [loop]: the parts the timeline loops over (its last one leads back to its first).
     */
    fun upcoming(size: Int, loops: Boolean, loop: IntRange? = null): Int = when {
        songIndex < 0 -> queued.takeIf { pending != null && it in 0 until size } ?: -1
        ending -> -1
        else -> songNextIndexLooped(songIndex, queued, size, loops, loop)
    }
}

data class TransportUi(
    val playing: Boolean = false,
    val metronome: Boolean = false,
    val countIn: Boolean = false,
    val selectedPad: Int = 0,
)

/**
 * The drum machine: owns the open project (autosaved) and mirrors every edit to the engine.
 * The engine never reads the project directly: it receives small commands.
 */
class RhythmViewModel(app: Application) : AndroidViewModel(app) {
    private val store = ProjectOpening.projectStore(app)

    /** A one-off message for the user (e.g. an unreadable project was set aside). Declared before `session`. */
    private val _notice = MutableStateFlow<String?>(null)
    val notice: StateFlow<String?> = _notice.asStateFlow()

    /** Tour 6, seat B a (A6): the notice says the song goes past the project's end; « Allonger le morceau » offered with it. */
    // The notice it belongs to (fresh review): a notice put over it later carries no « Allonger ».
    private val _noticeLengthen = MutableStateFlow<String?>(null)
    val noticeLengthen: StateFlow<String?> = _noticeLengthen.asStateFlow()

    /**
     * Audit ultra round 2 (n° 17, seat B d: a track's sound changed or a track deleted said nothing): said as « Fait : … »
     * is, with « Annuler » beside it ([done], [com.pocketstudio.app.ui.DoneBar]).
     */
    private fun saidDone(text: String) {
        _done.value = text
    }

    /**
     * Audit ultra round 2 (n° 17, seats B d and B c: « Synthé » after « Basse sub », « Piste 2 » after « Sub House Ben »):
     * a track still under a name the app gave it (« Synthé », « Piste 2 », a sound's name) takes its new sound's; a name
     * the user typed stays.
     */
    // Round 3 (n° 26, seat C c): a role's name (« Mélodie », « Basse ») stays: the melody is still found as the melody.
    private fun followingName(t: InstrumentTrack, sound: String): String {
        val given = com.pocketstudio.model.DefaultNames.isDefault(t.name) || t.name in keptSoundNames() || t.name in givenNames() ||
            t.name in listOfNotNull(t.sampled.name, t.instrument?.name, t.multi.name).map { it.take(NAME_MAX) }
        if (sound.isBlank() || !given || com.pocketstudio.model.DefaultNames.isRole(t.name)) return t.name
        return sound.take(NAME_MAX).also { rememberGiven(listOf(it)) }
    }

    private fun keptSoundNames(): Set<String> = keptNames(_favorites.value)

    private fun keptNames(f: Favorites): Set<String> = (f.synth.map { it.name } + f.plaits.map { it.name }).toSet()

    /**
     * C18-rythme-133, 169: the names the app gave to tracks (a General MIDI instrument since left, a kept sound since
     * deleted), the latest last: such a track still takes its next sound's name, the app closed and opened again included.
     */
    private fun givenNames(): List<String> = givenPrefs.getString(GIVEN_NAMES, null)?.split('\n').orEmpty()

    private val givenPrefs get() = getApplication<Application>().getSharedPreferences("given_names", android.content.Context.MODE_PRIVATE)

    private fun rememberGiven(names: Collection<String>) {
        val fresh = names.map { it.replace('\n', ' ') }.filter { it.isNotBlank() && !com.pocketstudio.model.DefaultNames.isDefault(it) }
        if (fresh.isEmpty()) return
        val had = givenNames()
        if (had.containsAll(fresh)) return
        givenPrefs.edit().putString(GIVEN_NAMES, (had - fresh.toSet() + fresh).takeLast(GIVEN_MAX).joinToString("\n")).apply()
    }

    fun dismissNotice() {
        _notice.value = null
        _noticeLengthen.value = null
        favoritesDelete = null
    }

    /** The journals of the Live takes in progress ([com.pocketstudio.model.TakeJournal]): one writer for the whole app. Declared before `session`. */
    private val journals = LiveTakeJournals.of(app)

    /** The open project (the last one used). Another project = a new ViewModel (see ProjectsViewModel). */
    val projectId: String = com.pocketstudio.app.projects.CurrentProject.get(app)
    // S6 (G5), see estimateLiveDrive: declared before the init blocks that start it.
    private var liveDriveJob: kotlinx.coroutines.Job? = null
    /** The wait before estimating again after a change of sound or mix (watchSoundForLiveDrive). */
    private var liveDriveSettle: kotlinx.coroutines.Job? = null
    /** The drive last given to the live engine (giveKnownDrive); null: none yet. */
    private var liveDriveGiven: Float? = null
    /** What the drive was estimated for ([liveDriveKeyOf]); null: not yet. */
    private var liveDriveKey: Int? = null
    /** What an estimate was last tried for, found or not: a failed one is not tried again at each ▶. */
    private var liveDriveTriedKey: Int? = null
    /** The estimate given again with the song's own target, at ▶ (once per estimate). */
    private var liveDrivePlayedKey: Int? = null
    /** An export's own drive came in: an estimate does not take its place. */
    private var liveDriveFromExport = false
    /** The aim ([loudnessAim]) [liveDriveDb] was found for: given to the engine only while the song still aims there (C18-rythme-464). */
    private var liveDriveAim: Pair<Float?, Boolean>? = null
    /** The aim of the drive the engine holds ([giveKnownDrive]); null: none given since it was forgotten. */
    private var liveDriveGivenAim: Pair<Float?, Boolean>? = null
    /** Which track each number names, for what is prepared in the background (C18-rythme-226, 466). */
    private val trackLives = TrackLives()
    /** Takes on their track, but not yet in a project saved on disk (a full phone): their waiting note goes at the next save (C18-rythme-223). */
    private val unsavedTakes = LinkedHashSet<String>()
    /** What the last Live take lost, as said on screen: what is known later adds to it (C18-rythme-284). */
    private var takeLossNotice: String? = null
    /** The estimated drive (dB), for tests and the bug report's journal. */
    @Volatile internal var liveDriveDb: Float? = null
        private set
    /** S7 (mix version 4): the loud part's level before the drive that [liveDriveDb] was found on (LUFS; NaN: none). */
    @Volatile internal var liveDriveLevel: Float = Float.NaN
        private set

    /**
     * The project as read before the screens were made ([ProjectOpening.prepare], off the main
     * thread); read here only when nothing was (the tests, a screen made another way), the saves
     * of a screen just closed waited for 3 s at most in all.
     */
    private val opened: OpenedProject = (
        ProjectOpening.take(projectId) ?: run {
            val deadline = System.currentTimeMillis() + 3000
            TakeVault.app.awaitIdleBlocking(3000)
            ClosingSaves.awaitIdleBlocking((deadline - System.currentTimeMillis()).coerceAtLeast(0))
            ProjectOpener(projectId, store, journals).open()
        }
    ).also { o ->
        // What opening it found, and what was waiting for it (a pack sound the assistant replaced).
        val said = listOfNotNull(o.notice, PendingNotice.take(projectId))
        if (said.isNotEmpty()) _notice.value = said.joinToString("\n\n")
    }

    /** True when the app opened on no project because the last one crashed it twice as it opened. */
    val rescued: Boolean get() = opened.rescued

    val session: ProjectSession = ProjectSession(
        id = projectId,
        initial = opened.project,
        store = store,
        scope = viewModelScope,
        io = Dispatchers.IO,
        // Lot 1: no project open (the last one deleted): a blank one in memory, never written.
        // REV-L680: nor over a project that could be neither read nor moved aside.
        persist = opened.writable && !com.pocketstudio.app.projects.CurrentProject.isNone(projectId),
    ).apply { beforeChange = { endTutoDemoShown() } }
    val project: StateFlow<Project> = session.project

    /**
     * The Guide (docs/PLAN-GUIDE.md): its analysis follows the project (debounced, off the main
     * thread); its buttons edit through the session, one undo step each, then [afterGuideEdit].
     * Made when its panel first asks for it.
     */
    private val guideMade = lazy {
        com.pocketstudio.app.guide.GuideViewModel(
            session, viewModelScope, onEdited = ::afterGuideEdit, measurer = ::measureGuide,
            pauseMusic = { if (transport.value.playing) togglePlay() },
            canMeasure = { !recording.value && audioRecording.value == null },
            playing = { transport.value.playing },
            // n° 25: what a Guide's choice did, in « Fait : … » with « Annuler ».
            said = { _done.value = it },
            // T12-05: the course's style sets the target of a song without one, in the Guide as in the mix and the share.
            courseStyle = { courseStyleNow },
        )
    }
    // Declared after its delegate (a property delegate is read when the object is built).
    val guide: com.pocketstudio.app.guide.GuideViewModel by guideMade

    /** « Tuto de A à Z »'s « Montre-moi »: [transform] as one undo step, what plays following as after a Guide's edit. */
    fun tutoEdit(transform: Project.() -> Project) {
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

    /** Engine updates the Guide's edits asked for (tests). */
    internal var guideSyncs = 0
        private set

    /**
     * After a Guide's step: nothing for the engine when only the Guide's own state changed (a card
     * skipped, a note); otherwise what plays follows as after an undo (the mixer, the part playing
     * with its muted tracks, the next part staged again), and more long effects than the engine
     * holds are said (the Guide refuses to add them; one already over stays said).
     */
    private fun afterGuideEdit(before: Project) {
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

    private val _transport = MutableStateFlow(TransportUi())
    val transport: StateFlow<TransportUi> = _transport.asStateFlow()

    private val tapTempo = TapTempo()

    private val _live = MutableStateFlow(LiveUi())
    val live: StateFlow<LiveUi> = _live.asStateFlow()
    private val lastTriggers = IntArray(NativeEngine.LANES)
    private val triggers = IntArray(NativeEngine.LANES)
    private val litUntil = LongArray(NativeEngine.LANES)

    /**
     * Report 3, BenStudio Test 0.22.1: an engine reading is published at the start of the next step of the app's shared
     * grid of what moves ([com.pocketstudio.ui.MOVING_PERIOD_NS], [every] steps: 1 = about 30 a second), so the frame
     * that shows it is the one on which the lights move anyway, never a frame drawn for it alone.
     */
    private suspend fun awaitMovingStep(every: Int = 1) {
        // Rounded up: the reading lands just after the step starts, never just before it (twice in one step).
        // The main Handler counts whole ms and can wake up to 1 ms early: 2 ms of margin keeps the wake in the new step.
        kotlinx.coroutines.delay((com.pocketstudio.ui.nanosToMovingStep(every = every) + 999_999L) / 1_000_000L + 2L)
    }

    /** The meters' pace (20 readings a second, as before: two steps of the grid in three), on the grid all the same. */
    private suspend fun awaitMeterStep() {
        do awaitMovingStep() while (Math.floorMod(com.pocketstudio.ui.movingStepOf(System.nanoTime()), 3L) == 2L)
    }

    /** Polls the engine about 30 times a second while the screen is visible. */
    suspend fun pollLive() {
        // The lanes' triggers are the native engine's own (a test's command sink has none).
        if (!NativeEngine.isNative) return
        NativeEngine.laneTriggers(lastTriggers)
        while (true) {
            NativeEngine.laneTriggers(triggers)
            val now = System.currentTimeMillis()
            for (i in triggers.indices) {
                if (triggers[i] != lastTriggers[i]) litUntil[i] = now + 120
                lastTriggers[i] = triggers[i]
            }
            val lit = (0 until NativeEngine.LANES).filter { litUntil[it] > now }.toSet()
            _live.value = LiveUi(NativeEngine.currentStep(), lit, NativeEngine.absoluteStep(), NativeEngine.songStep())
            awaitMovingStep()
        }
    }

    /**
     * The Live take in progress kept on disk (also when the app is killed): written at the next
     * opening if not finished. Only a snapshot is taken here (copies of the take's lists, a few
     * per half beat and setting): the encoding and the write are the journal writer's.
     */
    private fun keepTakeJournal() {
        val t = performance ?: return
        if (_take.value !is com.pocketstudio.app.live.TakeUi.Recording) return
        val step = takeClock()
        if (step < 0) return
        val end = performanceEnd(step)
        val p = project.value
        val (spans, clips) = padsPlayed(p, t.start, end)
        val pads = if (spans.isEmpty()) null else com.pocketstudio.app.padlive.PerfExport.record(-1, spans, clips, t.start, end, p.tempoBpm)
        journals.write(t.journal(projectId, end, performanceAppend).copy(pads = pads))
    }

    /** The take [t] is over and nothing of it is written: its journal goes (after any write of it under way). */
    private fun dropTakeJournal(t: com.pocketstudio.model.PerformanceTake?) {
        if (t == null) return
        journals.seal(t.id)
        journals.drop(projectId, t.id)
    }

    /**
     * Take [id] is in the song: its journal goes once the project holding it is saved (until then
     * a kill finds it at the next opening, written once: see [Project.liveTake]).
     */
    private fun dropTakeJournalOnceSaved(id: String) {
        journals.seal(id)
        viewModelScope.launch {
            if (withContext(NonCancellable) { session.flush() }) journals.drop(projectId, id)
        }
    }

    /** What the app keeps every 5 s while a take records; [wait]: until it is on disk. */
    internal fun keepTakeJournalForTest(wait: Boolean = true) {
        keepTakeJournal()
        if (wait) journals.awaitIdle(5000)
    }
    internal val journalsForTest get() = journals

    /** The audio stream (re)started: everything is sent again, instruments included. */
    fun engineStarted() {
        liveInstruments.clear()
        liveMulti.clear()
        pushedLayers.fill(null)
        pushedStacks.clear()
        pushedVoices = null
        syncEngine()
    }

    /** The mix version last sent to the engine (-1: none yet). */
    private var mixVersionInEngine = -1

    /** Tests: how many times a new mix version started the live loudness estimate over. */
    internal var loudnessResetsForTest = 0

    /**
     * L26 (REV-147 m13): another mix version is other music for the live target (the Drop mode's « settled »
     * level): its estimate starts over, as with another project. True when the version changed (the caller resets).
     */
    private fun mixVersionSent(version: Int): Boolean {
        val changed = mixVersionInEngine >= 0 && version != mixVersionInEngine
        if (changed) loudnessResetsForTest++
        mixVersionInEngine = version
        return changed
    }

    /** Sends the whole project to the engine, e.g. after the audio stream (re)started. */
    fun syncEngine(p: Project = project.value) {
        val newMix = mixVersionSent(p.mixVersion)
        if (!NativeEngine.isAvailable) return
        val dropped = NativeEngine.droppedCommands
        NativeEngine.setStaging(false)  // whatever happened before, edits go to the playing scene
        NativeEngine.setTempo(p.tempoBpm)
        NativeEngine.setSwing(p.swing)
        NativeEngine.setBeatsPerBar(p.beatsPerBar)
        NativeEngine.setKitVersion(p.kitVersion)
        NativeEngine.setSoundVersion(p.soundVersion)
        NativeEngine.setMixVersion(p.mixVersion)
        // After the new version is in the queue: no block of the old mix feeds the fresh estimate.
        if (newMix) NativeEngine.resetLoudnessEstimate()
        pushPadVoices(p)
        NativeEngine.setDrumSeed(p.drumSeed)
        pushDrumPattern(p.drums)
        NativeEngine.setMetronome(_transport.value.metronome)
        pushAcid(p.acid)
        pushMixer(p)
        pushPads(p)
        pushTracks(p)
        pushAudio(p)
        pushRemix(p)
        pushAutomation(p)
        pushLive(p)
        pushLiveFxSettings(p)
        // Playing the song: the part on now keeps its muted tracks (live only: an export renders
        // the scene or the song as written, whatever plays at that moment).
        if (p === project.value && !NativeEngine.isCapturing) playingPart()?.let { pushPart(p, it.scene, it) }
        sendAgainIfDropped(dropped)
    }

    private var dropRetry: kotlinx.coroutines.Job? = null
    private var dropRetries = 0

    /**
     * The engine's queue stayed full (the stream stalled 100 ms) since [dropped]: some commands of
     * that burst were lost (stale notes or curve points). Everything is sent again a moment later
     * (three times at most in a row: a stream that stays stopped resends on its restart).
     */
    private fun sendAgainIfDropped(dropped: Int) {
        if (NativeEngine.isCapturing) return
        if (NativeEngine.droppedCommands == dropped) {
            if (dropRetry?.isActive != true) dropRetries = 0
            return
        }
        if (dropRetries >= 3 || dropRetry?.isActive == true) return
        dropRetries++
        AppLog.add("Moteur : ${NativeEngine.droppedCommands - dropped} commandes perdues, tout est renvoyé")
        dropRetry = viewModelScope.launch {
            kotlinx.coroutines.delay(300)
            syncEngine()
            val ui = _sessionUi.value
            if (_transport.value.playing && ui.songIndex >= 0 && ui.pending != null && !ui.ending) stageSongPart()
        }
    }

    /** The song part playing now, or null outside song playback, its tracks as the engine plays them ([underWay]). */
    private fun playingPart(): SongPart? {
        val i = _sessionUi.value.songIndex
        return if (i >= 0 && _transport.value.playing) (removedPlaying ?: project.value.song.getOrNull(i))?.let(::underWay) else null
    }

    /**
     * The part on now can be only a piece of the one that was started (cut in two behind the
     * playhead, a fill at its end), or the whole of a piece (the cut undone), while the engine goes
     * on counting from where it started: the song is [partOffset] steps further into the part than
     * the engine counts (less when negative). Zero again at the next part.
     */
    private var partOffset = 0

    /** The steps the song is into the part on now. */
    private fun stepsIntoPart(): Int =
        partOffset + if (NativeEngine.isAvailable && _transport.value.playing) NativeEngine.absoluteStep().coerceAtLeast(0) else 0

    /** [part], on now, for the engine: its tracks carry on from where they were when it started counting ([partOffset]). */
    private fun underWay(part: SongPart): SongPart {
        val bars = partOffset / project.value.stepsPerBar.coerceAtLeast(1)
        if (bars == 0) return part
        val keys = (0 until LiveSlots.COUNT).map(LiveSlots::key) + part.from.keys
        return part.copy(from = keys.associateWith { part.fromBars(it) + bars }.filterValues { it > 0 })
    }

    // --- Live pads: sounds switched on and off by a tap, in time ---------------------------------

    /** Pad Live (n° 25, lot B1): pages, modes, groups and packs, kept apart from this file (`padlive/`). */
    val padLive = com.pocketstudio.app.padlive.PadLiveController(this)

    private val _liveStates = MutableStateFlow(List(LivePads.ALL) { 0 })
    /** Per live pad of the four pages ([LivePads.ALL]): 0 off, 1 waiting for its beat, 2 playing. */
    val liveStates: StateFlow<List<Int>> = _liveStates.asStateFlow()

    /** Polls the pads' lights about 30 times a second while their screen is visible. */
    suspend fun pollLiveStates() {
        // The pads' states are the native engine's own (a test's command sink has none).
        if (!NativeEngine.isNative) return
        val buf = IntArray(NativeEngine.LIVE_PADS)
        while (true) {
            NativeEngine.clipStatesNow(buf)
            val now = buf.take(LivePads.ALL)
            if (now != _liveStates.value) _liveStates.value = now
            awaitMovingStep()
        }
    }

    internal fun pushLive(p: Project = project.value) {
        followHeldPads(p)
        if (!NativeEngine.isAvailable) return
        p.live.all.take(NativeEngine.LIVE_PADS).forEachIndexed { i, clip ->
            if (clip != null) {
                NativeEngine.setClipParams(i, clip.beats, clip.oneShot, clip.gain)
                NativeEngine.setClipSound(i, clip.pitch.toFloat(), clip.reverse, clip.attack, clip.release)
            }
            val stored = clip?.let { padSamples.native(it.file) }
            val pick = fitPick("l$i", clip?.takeIf { it.follows }?.let { c -> stored?.let { TempoFits.want("l$i", c.file, it.frames, c.bpm, p.tempoBpm) } })
            NativeEngine.setClip(i, pick.sample ?: stored, refit = pick.refit)
        }
        fitLoops(p)
    }

    // --- Step 4e: loops that follow the tempo, and the tempo set by the first one ---------------

    private val tempoFits = TempoFits()
    private var fitJob: kotlinx.coroutines.Job? = null

    /** What a slot plays (an export takes the copy if made, without touching what the phone plays). */
    private fun fitPick(slot: String, want: TempoFits.Want?): TempoFits.Pick =
        if (NativeEngine.isCapturing) TempoFits.Pick(tempoFits.ready(want), false) else tempoFits.pick(slot, want)

    /** Every loop of [p] that follows the tempo, as it should play now. */
    private fun fitWants(p: Project): List<TempoFits.Want> {
        val audio = p.audioTracks.mapNotNull { t ->
            val c = t.clip?.takeIf { it.follows } ?: return@mapNotNull null
            padSamples.native(c.file)?.let { TempoFits.want("a${t.id}", c.file, it.frames, c.bpm, p.tempoBpm) }
        }
        val live = p.live.all.take(NativeEngine.LIVE_PADS).mapIndexedNotNull { i, c ->
            c?.takeIf { it.follows }?.let { cl -> padSamples.native(cl.file)?.let { TempoFits.want("l$i", cl.file, it.frames, cl.bpm, p.tempoBpm) } }
        }
        return audio + live
    }

    /**
     * The copies the loops need at the tempo, made one by one on a worker thread once the tempo
     * settles (a « + » held, a drag), then handed to the engine as refits.
     */
    private fun fitLoops(p: Project) {
        if (NativeEngine.isCapturing || !NativeEngine.isAvailable) return
        val wants = fitWants(p)
        val missing = tempoFits.missing(wants)
        if (missing.isEmpty()) {
            if (fitJob?.isActive != true) tempoFits.prune(wants + exportHold?.let { fitWants(it.project) }.orEmpty())
            return
        }
        if (fitJob?.isActive == true && fitFor == p.tempoBpm) return
        fitJob?.cancel()
        fitFor = p.tempoBpm
        fitJob = viewModelScope.launch {
            kotlinx.coroutines.delay(250)  // tempo nudges and drags settle first
            for (w in missing) {
                val source = padSamples.native(w.file) ?: continue
                val copy = finishOrRelease(Dispatchers.Default, NativeSample::close) { tempoFits.compute(source, w.frames) }
                if (copy == null) AppLog.add("Calage au tempo impossible pour une boucle (${w.slot})")
                tempoFits.register(w.key, copy)
                if (!isActive) break
            }
            fitFor = Double.NaN
            pushAudio()
            pushLive()
        }
    }

    private var fitFor = Double.NaN

    /** « Tempo calé sur Boys : 113 · Annuler »: shown once a sound set the tempo. */
    data class TempoSet(val name: String, val bpm: Double, val previous: Double)

    private val _tempoSet = MutableStateFlow<TempoSet?>(null)
    val tempoSet: StateFlow<TempoSet?> = _tempoSet.asStateFlow()

    /** A sound just set the tempo ([lead]), it was [previous]: heard at once, the banner shown. */
    private fun tempoLed(lead: com.pocketstudio.model.TempoLead, previous: Double) {
        AppLog.add("Tempo calé sur « ${lead.name} » : ${"%.1f".format(lead.bpm)} BPM (avant ${"%.1f".format(previous)})")
        _tempoSet.value = TempoSet(lead.name, lead.bpm, previous)
        pushTempo()
    }

    /** « Annuler » on the banner: the tempo before, in one step; the sound stays (stretched to it). */
    fun undoTempoSet() {
        val set = _tempoSet.value ?: return
        _tempoSet.value = null
        session.edit { com.pocketstudio.model.AutoTempo.undone(it, set.previous) }
        pushTempo()
    }

    fun dismissTempoSet() {
        _tempoSet.value = null
    }

    /** « Revenir au tempo de Boys » in the tempo sheet. */
    fun backToLeadTempo() {
        val lead = project.value.tempoLead ?: return
        if (lead.bpm == project.value.tempoBpm) return
        // Its exact tempo (a song's 113.2), not the sheet's whole BPM: nothing stretched any more.
        session.edit { it.copy(tempoBpm = lead.bpm) }
        tempoSheetDepth = session.undoDepth
        pushTempo()
    }

    /**
     * The tempo of a sound about to be placed ([file] stored, [seconds] long): [known] (the
     * library's), else the engine's beat tracker on it; 0 for a hit, a shout, nothing found.
     */
    private suspend fun tempoOfPlaced(file: String, seconds: Double, known: Double, oneShot: Boolean): Double {
        if (oneShot || seconds < com.pocketstudio.model.AutoTempo.MIN_LOOP_SECONDS) return 0.0
        if (known > 0.0) return com.pocketstudio.model.AutoTempo.tempoOf(seconds, known = known)
        if (!NativeEngine.isNative) return 0.0
        val found = withContext(Dispatchers.Default) { runCatching { NativeEngine.analyzeTempo(padSamples.fileOf(file).path) }.getOrNull() }
        val bpm = found?.getOrNull(0)?.toDouble() ?: 0.0
        val confidence = found?.getOrNull(1) ?: 0f
        return if (confidence >= MIN_TEMPO_CONFIDENCE) com.pocketstudio.model.AutoTempo.tempoOf(seconds, detected = bpm) else 0.0
    }

    /** A live pad tapped; [velocity]: its strength (a controller's pad), the loop or hit it starts plays that loud. */
    fun toggleLive(pad: Int, velocity: Float = 1f) {
        if (project.value.live.at(pad) == null) return
        // Started with the transport stopped (their clock runs on its own): the music plays all the same.
        val starts = !_transport.value.playing && pad !in padsSoundingNow()
        val v = velocity.takeIf { it.isFinite() && it > 0f }?.coerceAtMost(1f) ?: 1f
        if (NativeEngine.isAvailable) NativeEngine.toggleClip(pad, v)
        livePadTapped(pad, v)
        liveToggledForTest?.invoke(pad)
        if (starts) watchPadsAlone()
    }

    /**
     * Pad Live B2: the row of pads from [first] ([count] pads) launched together: [starting] start on
     * the next bar line, [stopping] stop (its loops were all on), as the engine does it
     * ([NativeEngine.launchClipRow]); a take writes each of them.
     */
    internal fun launchLiveRow(first: Int, count: Int, starting: List<Int>, stopping: List<Int>) {
        if (starting.isEmpty() && stopping.isEmpty()) return
        val starts = !_transport.value.playing && starting.isNotEmpty() && padsSoundingNow().isEmpty()
        dropAloneEnd(); if (NativeEngine.isAvailable) NativeEngine.launchClipRow(first, count)
        stopping.forEach { livePadTapped(it) }
        starting.forEach { livePadTapped(it, bar = true) }
        if (starts) watchPadsAlone()
    }

    private val _padsAlone = MutableStateFlow(false)
    /**
     * Live pads sound with the transport stopped: the music plays as with ▶ (in the background,
     * screen off, the headphones out or a call stopping it, the screen kept on).
     */
    val padsAlone: StateFlow<Boolean> = _padsAlone.asStateFlow()
    private var padsWatch: kotlinx.coroutines.Job? = null

    /** The live pads sounding or waiting now, as the engine says. */
    internal fun padsSoundingNow(): Set<Int> {
        livePadsSoundingForTest?.let { return it }
        if (!NativeEngine.isAvailable) return emptySet()
        val buf = IntArray(NativeEngine.LIVE_PADS)
        NativeEngine.clipStatesNow(buf)
        return buf.indices.filterTo(HashSet()) { buf[it] != 0 }
    }

    /** A pad started with the transport stopped: [padsAlone] until they are all off (or ▶ takes over). */
    private fun watchPadsAlone() {
        setPadsAlone(true)
        if (padsWatch?.isActive == true) return
        padsWatch = viewModelScope.launch {
            do { kotlinx.coroutines.delay(250) } while (!_transport.value.playing && padsSoundingNow().isNotEmpty())
            setPadsAlone(false)
        }
    }

    private fun setPadsAlone(on: Boolean) {
        if (_padsAlone.value == on) return
        _padsAlone.value = on
        AppLog.add(if (on) "Pads live sans lecture : le son reste ouvert" else "Pads live arrêtés")
        // The service holds the headphones' and the calls' stops (they call stopLive) and the background.
        val app = getApplication<Application>()
        if (on) PlaybackService.start(app) else if (!_transport.value.playing) PlaybackService.stopAfterTakes(app)
    }

    /**
     * C18-live-47: pad [pad] silenced, not struck (another of its group is): a loop stops, and so does a hit still sounding
     * (a plain touch would strike it again). The engine only stops loops: the hit is one for that instant.
     */
    internal fun cutLive(pad: Int) {
        val clip = project.value.live.at(pad) ?: return
        if (!clip.oneShot) return toggleLive(pad)
        if (NativeEngine.isAvailable && pad in padsSoundingNow()) {
            NativeEngine.setClipParams(pad, clip.beats, false, clip.gain)
            NativeEngine.toggleClip(pad, 1f)
            NativeEngine.setClipParams(pad, clip.beats, true, clip.gain)
        }
        livePadTapped(pad, cut = true)
        liveToggledForTest?.invoke(pad)
    }

    fun stopLive() {
        if (NativeEngine.isAvailable) NativeEngine.toggleClip(-1)
        livePadTapped(-1)
        liveStoppedForTest?.invoke()
    }

    /**
     * « Tout couper » of Pad Live and of the live pads (plan of the audits, step 4, n° 7; Benjamin's 4A, recette tel-08):
     * everything stops, the pads AND the music with its bars and time (the transport's ■ also cuts the pads). The next pad
     * starts its clock again from zero, so a rhythm can be played again at once.
     */
    fun cutEverything() {
        // A « Enregistrer ce que je joue » take in progress ends like its own button (kept on its bar line, or let go if armed).
        padLive.played.endForCut()
        if (_transport.value.playing) togglePlay()
        stopLive()
    }

    fun setLiveSize(size: Int) = session.edit { p -> p.copy(live = p.live.copy(size = size)) }

    internal fun editLive(pad: Int, key: String? = null, transform: (LiveClip) -> LiveClip) {
        val clip = project.value.live.at(pad) ?: return
        session.edit(key) { p -> p.copy(live = p.live.withAt(pad, transform(clip).sanitized())) }
        pushLive()
    }

    fun setLiveBeats(pad: Int, beats: Int) = editLive(pad) { it.copy(beats = beats) }
    fun setLiveOneShot(pad: Int, oneShot: Boolean) = editLive(pad) { it.copy(oneShot = oneShot) }
    fun setLiveGain(pad: Int, gain: Float) = editLive(pad, "live-gain-$pad") { it.copy(gain = gain) }

    fun clearLive(pad: Int) {
        session.edit { p -> p.copy(live = p.live.withAt(pad, null)) }
        pushLive()
    }

    /** An audio file from the phone onto live pad [pad]. */
    fun importLive(pad: Int, uri: Uri) = sampleJob(tr("Lecture du fichier…"), live = pad) {
        val app = getApplication<Application>()
        val name = PadSamples.nameFrom(displayName(app, uri))
        val pcm = try {
            AudioDecoder.decode(app, uri)
        } catch (e: AudioDecoder.TooLongException) {
            throw UserMessage(tr("Ce fichier est trop long : choisis un son plus court."))
        } catch (e: Exception) {
            throw UserMessage(tr("Ce fichier n'a pas pu être lu (%s).", e.message ?: tr("format inconnu")))
        }
        AppLog.add("Pad live ${pad + 1} : « $name », ${"%.1f".format(pcm.seconds)} s")
        padSamples.add(pcm, name)
    }

    /** Live pad [pad] gets the sound of drum pad [drumPad] (the same file, nothing copied). */
    fun liveFromDrumPad(pad: Int, drumPad: Int) {
        val s = project.value.drums.lanes.getOrNull(drumPad)?.sample ?: return
        val seconds = padSamples.info.value[s.file]?.seconds ?: 0.0
        session.edit { p -> p.copy(live = p.live.with(pad, LiveClip(s.file, s.name, LivePads.beatsFor(seconds, p.tempoBpm)).onPadOf(p.live.at(pad)))) }
        pushLive()
    }

    // --- Instrument tracks: piano roll + sound, added at will -----------------------------------

    private val _selectedTrack = MutableStateFlow(0)
    /** The instrument track shown by the synth screen, the keyboard and recording (0 = the first). */
    val selectedTrack: StateFlow<Int> = _selectedTrack.asStateFlow()

    /** The selected track, or the first one when it no longer exists (deleted, undone). */
    private val track: Int get() = _selectedTrack.value.takeIf { id -> id == 0 || project.value.tracks.any { it.id == id } } ?: 0

    private val currentTrack: InstrumentTrack get() = project.value.track(track)

    /**
     * Lot 2: the track a melody goes to in the Mode simple (« ● Enregistrer ma mélodie »): the one
     * named « Lead » or « Mélodie » (the assistant's lead, « + Piste › Mélodie »), the last such
     * one; null when the song has none (the track shown stays).
     */
    fun melodyTrackId(): Int? =
        com.pocketstudio.model.SimpleMelody.trackOf(project.value) ?: project.value.instrumentTracks.lastOrNull { isMelodyName(it.name) }?.id

    /**
     * Audit final (01 M3, 05 #5): the Mode simple's melody goes on « Ma mélodie », made at its first
     * take with the sound of the song's melody track (a melody sound of the style without one), and
     * selected. Never the assistant's riff, never the bass. Null when the eight tracks are taken.
     */
    fun simpleMelodyTrack(): Int? {
        val p = project.value
        // DIALOG-131: the melody track the user is on (a sound just chosen on it) gives « Ma mélodie » its sound.
        val chosen = track.takeIf { id -> id != 0 && p.instrumentTracks.any { it.id == id && it.name != com.pocketstudio.model.SimpleMelody.NAME && isMelodyName(it.name) } }
        com.pocketstudio.model.SimpleMelody.trackOf(p)?.let { mine ->
            if (chosen != null) {
                val next = com.pocketstudio.model.SimpleMelody.withSoundOf(p, chosen, mine)
                if (next !== p) { session.edit { next }; pushTracks(); pushMixer() }
            }
            selectTrack(mine)
            return mine
        }
        // Round 3 (n° 26): the first track (« Synthé », the style's melody at times) counts too.
        val like = chosen ?: p.instrumentTracks.lastOrNull { isMelodyName(it.name) }?.id
        val style = com.pocketstudio.app.library.styleOfProject(p.name)?.let(com.pocketstudio.model.StarterWizard::style)
        val next = com.pocketstudio.model.SimpleMelody.add(p, like, style) ?: run {
            _notice.value = tr("Huit pistes d'instruments au maximum : supprime-en une pour en ajouter une autre.")
            return null
        }
        val id = next.tracks.first { t -> p.tracks.none { it.id == t.id } }.id
        session.edit { next }
        pushTracks()
        pushMixer()
        selectTrack(id)
        AppLog.add("Piste ajoutée : ${com.pocketstudio.model.SimpleMelody.NAME}")
        return id
    }

    /** The Mode simple's « ● Enregistrer ma mélodie »: a take of the keys on « Ma mélodie » (or the take recording ends). */
    fun recordMelodyTake() {
        if (_recording.value) {
            recordTake(com.pocketstudio.app.record.TakeSource.KEYS)
            return
        }
        if (_audioRecording.value != null || performanceTaking) return
        simpleMelodyTrack() ?: return
        recordTake(com.pocketstudio.app.record.TakeSource.KEYS, melody = true)
    }

    fun selectTrack(id: Int) {
        if (id == track) return
        // C18T-80: a key still down keeps sounding on its track: its note goes on in the take, up to its release.
        // The pedal lets go of that track: what it held ends here.
        val pedal = sustained.toList()
        sustained.clear()
        pedal.forEach { writeNoteOff(it) }
        val from = track
        _selectedTrack.value = id
        NativeEngine.liveTrack = id
        movePlay(from, id)
        if (followTrackBank()) showBank()
    }

    /**
     * Phase 37: a track the user adds to the assistant's song keeps its notes as written when the
     * song's chords change (the assistant's own tracks follow them); « Suit les accords » changes it.
     */
    private fun userTrack(p: Project, id: Int): Project =
        if (p.style == null) p else p.withTrack(p.track(id).copy(followChords = false))

    private fun editTrack(key: String? = null, id: Int = track, transform: (InstrumentTrack) -> InstrumentTrack) {
        // A track deleted meanwhile (a sheet still open on it): nothing, never the first track in its place.
        session.edit(key) { p -> if (p.instrumentTracks.none { it.id == id }) p else p.withTrack(transform(p.track(id)).sanitized()) }
    }

    /**
     * Track [id] is frozen (its song plays a recording of it): [words] say why nothing changes.
     * A change let through would go unheard until « Dégeler » (C18-rythme-46, 49, 298).
     */
    private fun refusedFrozen(id: Int, words: String = tr("Piste gelée : « Dégeler » pour changer son son.")): Boolean {
        if (!com.pocketstudio.model.Freeze.isFrozen(project.value, id)) return false
        _notice.value = words
        return true
    }

    /** Track [id] is in the project (a sheet may still be open on one just deleted). */
    private fun hasTrack(id: Int): Boolean = project.value.instrumentTracks.any { it.id == id }

    /** A new instrument track (with its own mixer channel), selected at once. */
    fun addTrack() {
        val p = project.value
        val next = p.addTrack() ?: run {
            _notice.value = tr("Huit pistes d'instruments au maximum : supprime-en une pour en ajouter une autre.")
            return
        }
        val added = next.tracks.first { t -> p.tracks.none { it.id == t.id } }.id
        // The first track deleted from « Mes pistes »: the new track takes its place (one undo step).
        val reuse = p.firstTrackDeleted
        val id = if (reuse) 0 else added
        session.edit { userTrack(next, added).let { if (reuse) it.intoFirstTrack(added) else it } }
        pushTracks()
        pushMixer()
        pushAutomation()
        selectTrack(id)
        AppLog.add("Piste ajoutée : ${project.value.track(id).name}")
    }

    /**
     * A new instrument track for [kind] (a melody, chords, a bass…), named for it, with a sound
     * suited to it (the style's, when the project was made from one), selected at once; with
     * [write], four bars of melody in the song's key in the scene shown. One step to undo.
     */
    fun addTrackOf(kind: com.pocketstudio.model.TrackKind, write: Boolean = false) {
        val p = project.value
        val style = com.pocketstudio.app.library.styleOfProject(p.name)?.let(com.pocketstudio.model.StarterWizard::style)
        val next = com.pocketstudio.model.NewTracks.add(p, kind, style, write) ?: run {
            _notice.value = tr("Huit pistes d'instruments au maximum : supprime-en une pour en ajouter une autre.")
            return
        }
        val added = next.tracks.first { t -> p.tracks.none { it.id == t.id } }.id
        val reuse = p.firstTrackDeleted
        val id = if (reuse) 0 else added
        session.edit { userTrack(next, added).let { if (reuse) it.intoFirstTrack(added) else it } }
        pushTracks()
        pushMixer()
        pushAutomation()
        selectTrack(id)
        if (write) _notice.value = tr("Mélodie écrite : 4 mesures dans la tonalité du morceau, dans la partie %s. « Annuler » la retire.", project.value.sceneTitle(project.value.scene))
        AppLog.add("Piste ajoutée : ${project.value.track(id).name}${if (write) " (mélodie écrite)" else ""}")
    }

    fun duplicateTrack(id: Int) {
        val p = project.value
        val next = p.duplicateTrack(id) ?: run {
            _notice.value = tr("Huit pistes d'instruments au maximum : supprime-en une pour en dupliquer une autre.")
            return
        }
        if (longFxRefused(next)) return
        session.edit { next }
        pushTracks()
        pushMixer()
        selectTrack(next.tracks.first { t -> p.tracks.none { it.id == t.id } }.id)
    }

    /** Deletes an added track (Annuler brings it back); the first track stays. */
    fun removeTrack(id: Int) {
        if (id == 0) return
        val name = project.value.track(id).name
        if (track == id) selectTrack(0)
        forgetPlayedOn(id)
        session.edit { it.removeTrack(id) }
        trackLives.removed(TrackLives.instrument(id))
        pushTracks()
        pushAudio()  // C18-rythme-367: its frozen sound goes too
        pushMixer()
        pushAutomation()
        releaseUnusedFonts()
        freeMulti()
        AppLog.add("Piste supprimée : $name")
        saidDone(tr("Piste « %s » supprimée.", com.pocketstudio.model.DefaultNames.shown(name)))
    }

    /**
     * Owner (2026-11-04): « Supprimer la piste » of the first track, which stays in the project: emptied
     * (notes of every part, sound, strip) and hidden from « Mes pistes » and the track chips; Annuler
     * brings it back as it was. « Ajouter une piste » puts the next one in its place.
     */
    fun removeFirstTrack() {
        val name = project.value.track(0).name
        forgetPlayedOn(0)
        session.edit { it.removeFirstTrack() }
        trackLives.removed(TrackLives.instrument(0))
        // Another track to show the synth screen with, when there is one.
        project.value.tracks.firstOrNull()?.let { if (track == 0) selectTrack(it.id) }
        pushTracks()
        pushAudio()  // C18-rythme-367: its frozen sound goes too
        pushMixer()
        pushAutomation()
        releaseUnusedFonts()
        freeMulti()
        AppLog.add("Première piste supprimée : $name")
        saidDone(tr("Piste « %s » supprimée.", com.pocketstudio.model.DefaultNames.shown(name)))
    }

    /** « Supprimer la piste » of any instrument track: the first one emptied and hidden ([removeFirstTrack]). */
    fun deleteTrack(id: Int) = if (id == 0) removeFirstTrack() else removeTrack(id)

    /**
     * « Supprimer la piste » of the Acid 303 (Mode simple's « Mes pistes »): its line emptied in every
     * part (its sound stays), so it is no longer listed; Annuler brings it back.
     */
    fun removeAcidLine() {
        session.edit { p ->
            fun AcidPattern.silent() = copy(steps = steps.map { it.copy(gate = false) })
            p.copy(acid = p.acid.silent(), scenes = p.scenes.map { it.copy(acid = it.acid.silent()) })
        }
        pushAcid(project.value.acid)
        AppLog.add("Acid 303 vidée dans tout le morceau")
        saidDone(tr("Piste « %s » supprimée.", com.pocketstudio.model.DefaultNames.shown(com.pocketstudio.model.DefaultNames.ACID)))
    }

    fun renameTrack(id: Int, name: String) {
        if (name.isBlank()) return
        editTrack(id = id) { it.copy(name = name.trim()) }
    }

    fun setTrackColor(id: Int, color: Int) = editTrack(id = id) { it.copy(color = color) }

    /** Sends every instrument track to the engine; tracks that do not exist are switched off. */
    private fun pushTracks(p: Project = project.value) {
        // A selected track that went away (undo, another project) hands over to the first one.
        if (p.tracks.none { it.id == _selectedTrack.value }) {
            _selectedTrack.value = 0
            if (NativeEngine.isAvailable) NativeEngine.liveTrack = 0
        }
        if (!NativeEngine.isAvailable) return
        for (id in 1 until InstrumentTrack.MAX) {
            if (p.tracks.none { it.id == id }) NativeEngine.setTrackOn(id, false)
        }
        p.instrumentTracks.forEach { t ->
            if (t.id > 0) NativeEngine.setTrackOn(t.id, true)
            pushSynth(t.synth, t.id)
            pushSampled(p, t.id)
            pushMulti(p, t.id)
            pushPlaits(p, t.id)
            pushNotes(t.notes, t.id)
        }
        pushInstrument(p)
        for (id in 0 until InstrumentTrack.MAX) pushLayers(p, id)
        if (p === project.value) {
            // The memory first: an instrument no track plays any more leaves its room to the one refused (C18-rythme-104).
            releaseUnusedMulti()
            loadMultiBanks()
        }
    }

    // --- G1b: a track's layers (Track.layers), more sounds playing its notes ---------------------

    /**
     * Every layer of track [id] to the engine: its sound (as a sound of its own, [Layers.soundIndex]),
     * how it plays the track's notes, its strip ([Layers.channel]); the layers it does not have (or
     * a track that is not there) are switched off and their strips emptied. Its General MIDI
     * instrument comes with [pushInstrument]. Listening goes back to every sound ([soloLayer]).
     */
    private fun pushLayers(p: Project, id: Int) {
        if (!NativeEngine.isAvailable) return
        val layers = if (id == 0 || p.tracks.any { it.id == id }) p.track(id).layers else emptyList()
        for (k in 0 until NativeEngine.LAYERS) {
            val l = layers.getOrNull(k)
            val ch = NativeEngine.layerChannel(id, k)
            if (l == null) {
                // Already off in the engine (this project never had it there): nothing to send.
                if (!NativeEngine.isCapturing && pushedLayers[id * NativeEngine.LAYERS + k] == false) continue
                NativeEngine.setLayer(id, k, NativeEngine.LAYER_ON, 0f)
                NativeEngine.clearInserts(ch)
                if (!NativeEngine.isCapturing) {
                    // Its sample and its instrument's zones let go (up to 100 MB a pack), whatever project comes next.
                    val none = com.pocketstudio.model.LayerSound().asTrack(NativeEngine.layerSound(id, k))
                    pushSampledSound(none)
                    pushMultiSound(none)
                    pushedLayers[id * NativeEngine.LAYERS + k] = false
                }
                continue
            }
            pushLayer(p, id, k, l)
        }
        // An export hears every sound; live, a layer heard alone stays so while the stack is the same
        // (an undo that moves or removes layers would shift the mask onto another one).
        if (!NativeEngine.isCapturing) {
            val stack = layers.map { it.sound to it.role }
            if (pushedStacks[id] != stack) listening.remove(id)
            pushedStacks[id] = stack
        }
        val present = (1 shl (layers.size + 1)) - 1
        val mask = if (NativeEngine.isCapturing) NativeEngine.LISTEN_ALL
        else listening[id]?.and(present)?.takeIf { it != 0 && it != present } ?: NativeEngine.LISTEN_ALL
        if (!NativeEngine.isCapturing && mask == NativeEngine.LISTEN_ALL) listening.remove(id)
        NativeEngine.setLayerListen(id, mask)
    }

    /** Layer [k] of track [id]: its sound, then how it plays and mixes, then on. */
    private fun pushLayer(p: Project, id: Int, k: Int, l: com.pocketstudio.model.TrackLayer) {
        val sound = l.sound.asTrack(NativeEngine.layerSound(id, k))
        pushSynth(sound.synth, sound.id)
        pushSampledSound(sound)
        pushMultiSound(sound)
        pushPlaitsSound(sound)
        val ch = NativeEngine.layerChannel(id, k)
        NativeEngine.setLayer(id, k, NativeEngine.LAYER_LOW, l.low.toFloat())
        NativeEngine.setLayer(id, k, NativeEngine.LAYER_HIGH, l.high.toFloat())
        NativeEngine.setLayer(id, k, NativeEngine.LAYER_TRANSPOSE, l.transpose.toFloat())
        NativeEngine.setLayer(id, k, NativeEngine.LAYER_FINE, l.fine / 100f)
        NativeEngine.setLayer(id, k, NativeEngine.LAYER_GAIN, l.engineGain)
        NativeEngine.setLayer(id, k, NativeEngine.LAYER_THROUGH, if (l.throughTrackFx) 1f else 0f)
        NativeEngine.setChannelPan(ch, l.pan)
        NativeEngine.setChannelMute(ch, l.mute)
        l.sends.forEachIndexed { bus, level -> NativeEngine.setSend(ch, bus, level) }
        // Its effects in the strip's first slots, the others emptied (no scenes of their own: always on).
        val inserts = (l.inserts + List(NativeEngine.INSERTS) { Insert() }).take(NativeEngine.INSERTS)
        insertCommands(inserts, { slot, type -> NativeEngine.setInsertType(ch, slot, type) }) { slot, key, v -> NativeEngine.setInsertParam(ch, slot, key, v) }
        NativeEngine.setLayer(id, k, NativeEngine.LAYER_ON, 1f)
        if (!NativeEngine.isCapturing) pushedLayers[id * NativeEngine.LAYERS + k] = true
    }

    /** Each track's layers as last pushed live (their sounds and roles): a stack changed lets go of its listening. */
    private val pushedStacks = HashMap<Int, List<Pair<com.pocketstudio.model.LayerSound, String>>>()

    /** Which layers the live engine has on (null: not known, sent at the next push). */
    private val pushedLayers = arrayOfNulls<Boolean>(InstrumentTrack.MAX * NativeEngine.LAYERS)

    /** The tracks heard partly (« cette couche seule », « sans elle »): their listening mask, live only. */
    private val listening = HashMap<Int, Int>()

    /** Tests: what the live engine was last told of each track's listening (absent: every sound). */
    internal fun listeningForTest(id: Int): Int = listening[id] ?: NativeEngine.LISTEN_ALL

    /** Track [id]'s layers changed ([before]: as they were): what changed goes to the engine. */
    private fun pushLayersChange(id: Int, before: List<com.pocketstudio.model.TrackLayer>) {
        if (!NativeEngine.isAvailable) return
        val p = project.value
        val now = p.layersOf(id)
        // Fewer or moved layers: the whole stack again (each layer's strip takes its place).
        if (now.size != before.size || now.indices.any { now[it].sound != before[it].sound && now[it].role != before[it].role }) {
            pushLayers(p, id)
            pushInstrument(p)
            loadTrackFonts()
            loadMultiBanks()
            return
        }
        now.forEachIndexed { k, l ->
            val was = before[k]
            if (l == was) return@forEachIndexed
            if (l.sound != was.sound) {
                pushLayer(p, id, k, l)
                pushInstrument(p)
                loadTrackFonts()
                loadMultiBanks()
                return@forEachIndexed
            }
            val ch = NativeEngine.layerChannel(id, k)
            if (l.low != was.low) NativeEngine.setLayer(id, k, NativeEngine.LAYER_LOW, l.low.toFloat())
            if (l.high != was.high) NativeEngine.setLayer(id, k, NativeEngine.LAYER_HIGH, l.high.toFloat())
            if (l.transpose != was.transpose) NativeEngine.setLayer(id, k, NativeEngine.LAYER_TRANSPOSE, l.transpose.toFloat())
            if (l.fine != was.fine) NativeEngine.setLayer(id, k, NativeEngine.LAYER_FINE, l.fine / 100f)
            if (l.gainDb != was.gainDb) NativeEngine.setLayer(id, k, NativeEngine.LAYER_GAIN, l.engineGain)
            if (l.throughTrackFx != was.throughTrackFx) NativeEngine.setLayer(id, k, NativeEngine.LAYER_THROUGH, if (l.throughTrackFx) 1f else 0f)
            if (l.pan != was.pan) NativeEngine.setChannelPan(ch, l.pan)
            if (l.mute != was.mute) NativeEngine.setChannelMute(ch, l.mute)
            l.sends.forEachIndexed { bus, level -> if (was.sends.getOrNull(bus) != level) NativeEngine.setSend(ch, bus, level) }
            if (l.inserts != was.inserts) {
                val inserts = (l.inserts + List(NativeEngine.INSERTS) { Insert() }).take(NativeEngine.INSERTS)
                insertCommands(inserts, { slot, type -> NativeEngine.setInsertType(ch, slot, type) }) { slot, key, v -> NativeEngine.setInsertParam(ch, slot, key, v) }
            }
        }
    }

    /** Track [id]'s layers as an edit (one undo step; slider drags merge into one per [key]). */
    private fun editLayers(id: Int, key: String?, edit: (Project) -> Project?): Boolean {
        if (!hasTrack(id)) return false
        val before = project.value.layersOf(id)
        var done = false
        // G3: kept in the track's history too (its sheet's « Historique », « Ramener »), in the same undo step.
        val at = System.currentTimeMillis()
        session.edit(key) { p -> edit(p)?.also { done = true }?.let { com.pocketstudio.model.guide.GuideActions.withTrackEdit(p, it, at, merge = key != null) } ?: p }
        if (done) pushLayersChange(id, before)
        return done
    }

    // --- G3: a track's sheet, « Ailleurs ? » -------------------------------------------------------

    /**
     * « Copier cette chaîne sur… »: the effects and sends of track [from] on track [to] (Guide track
     * keys: "inst:3", "pad:0"…), one undo step, kept in [to]'s history; refused and said when it is
     * already the same or past the engine's long effects.
     */
    fun copyChain(from: String, to: String) {
        val out = com.pocketstudio.model.guide.GuideActions.tryCopyChain(project.value, from, to, System.currentTimeMillis())
        out.problem?.let { _notice.value = it }
        if (out.project === project.value) return
        session.edit { out.project }
        pushMixer()
        pushAutomation()
        _notice.value = tr("Chaîne copiée. Annuler, ou « Ramener » dans la fiche, la retire.")
    }

    /** « Garder ce son dans mes favoris » for track [id]: a synth's or a Plaits sound (the others cannot be kept), said. */
    fun saveFavoriteOf(id: Int) {
        if (!hasTrack(id)) return
        val t = project.value.track(id)
        when (t.engine) {
            InstrumentTrack.ENGINE_SYNTH -> if (t.instrument == null) { keepSynthSound(id); return }
            InstrumentTrack.ENGINE_PLAITS -> { keepPlaitsSound(id); return }
        }
        _notice.value = tr("Seuls les sons du synthé et de Plaits se gardent en favori.")
    }

    // --- Audit ultra round 1, n° 35 (seat D c): a kept sound with its effects, a name of its own, never twice ---

    /** Track [id]'s effects, as a kept sound takes them along (null: none). */
    private fun keptFxOf(id: Int): com.pocketstudio.model.Channel? =
        project.value.mixer.channels.getOrNull(InstrumentTrack.mixerChannel(id))?.keptFx()

    /** The name of the kept synth sound that is track [id]'s sound with its effects now (null: none is). */
    fun keptSynthName(id: Int = track): String? {
        if (!hasTrack(id)) return null
        val t = project.value.track(id)
        val fx = keptFxOf(id)
        return _favorites.value.synth.firstOrNull { k -> k.fx == fx && SoundLibrary.synthNameOf(t.synth, listOf(k)) != null }?.name
    }

    /** The name of the kept Plaits sound that is track [id]'s sound with its effects now (null: none is). */
    fun keptPlaitsName(id: Int = track): String? {
        if (!hasTrack(id)) return null
        val t = project.value.track(id)
        val fx = keptFxOf(id)
        return _favorites.value.plaits.firstOrNull { k -> k.fx == fx && k.sound.sanitized() == t.plaits.sanitized() }?.name
    }

    /** DIALOG-82: the name track [id]'s sound was kept under, synth or Plaits (null: not a kept sound). */
    fun keptSoundName(id: Int): String? {
        if (!hasTrack(id)) return null
        val t = project.value.track(id)
        if (t.instrument != null) return null
        return when (t.engine) {
            InstrumentTrack.ENGINE_SYNTH -> keptSynthName(id)
            InstrumentTrack.ENGINE_PLAITS -> keptPlaitsName(id)
            else -> null
        }
    }

    /** The name of the kept 303 sound that is the acid's now (null: none is). */
    fun keptAcidName(): String? = _favorites.value.acid.firstOrNull { it.sound.sanitized() == project.value.acid.sound.sanitized() }?.name

    /** A name typed for a kept sound of [names], or the next « Mon son N »; null (said) when another one has it. */
    // COQUILLE-6, DIALOG-90: the clash is also offered as « Remplacer » with the typed name kept ([keptNameClash]).
    private fun keptNameFrom(typed: String?, names: List<String>, kind: String = "", id: Int = track): String? {
        val clean = typed?.let(Favorites::cleanName) ?: return Favorites.nextName(names)
        if (clean in names) {
            _notice.value = tr("Un son gardé s'appelle déjà « %s » : choisis un autre nom.", clean)
            if (kind.isNotEmpty()) _keptNameClash.value = KeptNameClash(kind, clean, id, null)
            return null
        }
        return clean
    }

    /** « Garder ce son » for track [id]'s synth sound, its effects with it, named [name] (else « Mon son N »); twice: said. */
    fun keepSynthSound(id: Int = track, name: String? = null) {
        if (!hasTrack(id)) return
        keptSynthName(id)?.let { _notice.value = tr("Ce son est déjà dans tes favoris : « %s ».", it); return }
        val f = _favorites.value
        val named = keptNameFrom(name, f.synth.map { it.name }, "synth", id) ?: return
        addFavorite(f.synth) { f.copy(synth = f.synth + NamedSound(named, SoundCategories.FAVORITES, project.value.track(id).synth.sanitized(), keptFxOf(id))) }
        if (_favorites.value.synth.size > f.synth.size) _notice.value = keptSaid(named, keptFxOf(id) != null)
    }

    /** « Garder ce son » for track [id]'s Plaits sound, as [keepSynthSound]. */
    fun keepPlaitsSound(id: Int = track, name: String? = null) {
        if (!hasTrack(id)) return
        keptPlaitsName(id)?.let { _notice.value = tr("Ce son est déjà dans tes favoris : « %s ».", it); return }
        val f = _favorites.value
        val named = keptNameFrom(name, f.plaits.map { it.name }, "plaits", id) ?: return
        addFavorite(f.plaits) { f.copy(plaits = f.plaits + NamedSound(named, SoundCategories.FAVORITES, project.value.track(id).plaits, keptFxOf(id))) }
        if (_favorites.value.plaits.size > f.plaits.size) _notice.value = keptSaid(named, keptFxOf(id) != null)
    }

    /** « Garder ce son » for the acid's sound, as [keepSynthSound] (its effects stay on its own strip). */
    fun keepAcidSound(name: String? = null) {
        keptAcidName()?.let { _notice.value = tr("Ce son est déjà dans tes favoris : « %s ».", it); return }
        val f = _favorites.value
        val named = keptNameFrom(name, f.acid.map { it.name }, "acid", -1) ?: return
        addFavorite(f.acid) { f.copy(acid = f.acid + NamedSound(named, SoundCategories.FAVORITES, project.value.acid.sound)) }
        if (_favorites.value.acid.size > f.acid.size) _notice.value = keptSaid(named, false)
    }

    private fun keptSaid(name: String, fx: Boolean): String =
        if (fx) tr("Son gardé dans tes favoris avec ses effets : « %s ».", name) else tr("Son gardé dans tes favoris : « %s ».", name)

    /** « Renommer » kept sound [i] of [list] ([kind]: "synth", "plaits", "acid"): said when the name is taken or blank. */
    private fun renameKept(kind: String, i: Int, typed: String) {
        val f = _favorites.value
        val list = when (kind) { "synth" -> f.synth; "plaits" -> f.plaits; else -> f.acid }
        val old = list.getOrNull(i) ?: return
        val clean = Favorites.cleanName(typed) ?: return
        if (clean == old.name) return
        if (list.withIndex().any { (k, it) -> k != i && it.name == clean }) {
            _notice.value = tr("Un son gardé s'appelle déjà « %s » : choisis un autre nom.", clean)
            _keptNameClash.value = KeptNameClash(kind, clean, -1, i)
            return
        }
        editFavorites {
            when (kind) {
                "synth" -> it.copy(synth = it.synth.mapIndexed { k, s -> if (k == i) s.copy(name = clean) else s })
                "plaits" -> it.copy(plaits = it.plaits.mapIndexed { k, s -> if (k == i) s.copy(name = clean) else s })
                else -> it.copy(acid = it.acid.mapIndexed { k, s -> if (k == i) s.copy(name = clean) else s })
            }
        }
        _notice.value = tr("Son renommé : « %s ».", clean)
    }
    /** COQUILLE-6, DIALOG-83: a kept sound touched while the track's own tuning is not kept: asked before it goes on. */
    data class KeptAsk(val kind: String, val index: Int, val name: String)
    private val _keptAsk = MutableStateFlow<KeptAsk?>(null)
    val keptAsk: StateFlow<KeptAsk?> = _keptAsk.asStateFlow()
    fun confirmKeptAsk() {
        val a = _keptAsk.value ?: return
        _keptAsk.value = null
        if (a.kind == "plaits") applyPlaitsFavorite(a.index, confirmed = true) else applySynthFavorite(a.index, confirmed = true)
    }
    /**
     * Track id → the sounds the user tuned by hand on it, newest last (a kept sound asks before it goes over one).
     * COQUILLE-7 (rest a of COQUILLE-6): all of them, not only the last, so an undo that brings an earlier
     * tuning back, or the tuning a kept sound went over, still asks.
     */
    private val tunedSynth = HashMap<Int, LinkedHashSet<com.pocketstudio.model.SynthPatch>>()
    private val tunedPlaits = HashMap<Int, LinkedHashSet<com.pocketstudio.model.PlaitsPatch>>()
    /** Track id → the knob its newest tuned sound came from: one drag of one knob is one tuning, not one per tick. */
    private val tunedKnob = HashMap<Int, String>()
    private fun <T> HashMap<Int, LinkedHashSet<T>>.tuned(id: Int, sound: T, knob: String) {
        val set = getOrPut(id) { LinkedHashSet() }
        if (tunedKnob.put(id, knob) == knob && set.isNotEmpty()) set.remove(set.last())
        set.remove(sound)
        set.add(sound)
        while (set.size > TUNED_KEPT) set.remove(set.first())
    }
    private fun tunedUnkept(id: Int, plaits: Boolean): Boolean {
        if (!hasTrack(id)) return false
        val t = project.value.track(id)
        if (t.instrument != null) return false
        return if (plaits) tunedPlaits[id]?.contains(t.plaits) == true && keptPlaitsName(id) == null
        else tunedSynth[id]?.contains(t.synth) == true && keptSynthName(id) == null
    }
    fun dismissKeptAsk() { _keptAsk.value = null }

    /** COQUILLE-6, DIALOG-90: a name typed for a kept sound that another one has: « Remplacer » offered, the name kept. */
    data class KeptNameClash(val kind: String, val name: String, val track: Int, val rename: Int?)
    private val _keptNameClash = MutableStateFlow<KeptNameClash?>(null)
    val keptNameClash: StateFlow<KeptNameClash?> = _keptNameClash.asStateFlow()
    fun resolveKeptNameClash(name: String) {
        val c = _keptNameClash.value ?: return
        _keptNameClash.value = null
        dismissNotice()
        val clean = Favorites.cleanName(name) ?: return
        val f = _favorites.value
        val list = when (c.kind) { "synth" -> f.synth; "plaits" -> f.plaits; else -> f.acid }
        val i = c.rename
        if (i != null) {
            val other = list.withIndex().firstOrNull { (k, it) -> k != i && it.name == clean }?.index
            // Only the name the dialog offered to replace swaps; another taken name asks again.
            if (other == null || clean != c.name) { renameKept(c.kind, i, clean); return }
            fun <T> swap(l: List<NamedSound<T>>) = l.mapIndexed { k, s -> if (k == i) s.copy(name = clean) else s }.filterIndexed { k, _ -> k != other }
            // COQUILLE-7 (rest b of COQUILLE-6): the replaced sound comes back with the notice's « Annuler ».
            val before = _favorites.value
            editFavorites { when (c.kind) { "synth" -> it.copy(synth = swap(it.synth)); "plaits" -> it.copy(plaits = swap(it.plaits)); else -> it.copy(acid = swap(it.acid)) } }
            _notice.value = tr("Son renommé : « %s ».", clean)
            favoritesDelete = before to _favorites.value
            return
        }
        if (clean != c.name || list.none { it.name == clean }) {
            when (c.kind) { "synth" -> keepSynthSound(c.track, clean); "plaits" -> keepPlaitsSound(c.track, clean); else -> keepAcidSound(clean) }
            return
        }
        // « Remplacer »: the kept sound of that name becomes this one (its place in the list kept).
        val already = when (c.kind) { "synth" -> keptSynthName(c.track); "plaits" -> keptPlaitsName(c.track); else -> keptAcidName() }
        if (already != null) { _notice.value = tr("Ce son est déjà dans tes favoris : « %s ».", already); return }
        if (c.kind != "acid" && !hasTrack(c.track)) return
        val fx = if (c.kind == "acid") null else keptFxOf(c.track)
        editFavorites {
            when (c.kind) {
                "synth" -> it.copy(synth = it.synth.map { s -> if (s.name == clean) NamedSound(clean, SoundCategories.FAVORITES, project.value.track(c.track).synth.sanitized(), fx) else s })
                "plaits" -> it.copy(plaits = it.plaits.map { s -> if (s.name == clean) NamedSound(clean, SoundCategories.FAVORITES, project.value.track(c.track).plaits, fx) else s })
                else -> it.copy(acid = it.acid.map { s -> if (s.name == clean) NamedSound(clean, SoundCategories.FAVORITES, project.value.acid.sound) else s })
            }
        }
        _notice.value = keptSaid(clean, fx != null)
    }
    fun dismissKeptNameClash() { _keptNameClash.value = null }

    fun renameSynthFavorite(i: Int, name: String) = renameKept("synth", i, name)
    fun renamePlaitsFavorite(i: Int, name: String) = renameKept("plaits", i, name)
    fun renameAcidFavorite(i: Int, name: String) = renameKept("acid", i, name)

    /** Kept sound [fx]'s effects on track [id]'s strip, in the undo step [key] of its sound (said when the engine has no room). */
    /** Track [id]'s project with kept effects [fx] on its strip; null when nothing changes. */
    private fun withKeptFx(id: Int, fx: com.pocketstudio.model.Channel?): Project? {
        fx ?: return null
        val ch = InstrumentTrack.mixerChannel(id)
        val before = project.value
        val c = before.mixer.channels.getOrNull(ch) ?: return null
        val next = c.withKeptFx(fx)
        if (next == c) return null
        return before.copy(mixer = before.mixer.copy(channels = before.mixer.channels.mapIndexed { k, o -> if (k == ch) next else o })).withoutStaleInsertLanes(before)
    }

    /**
     * Relecture tour 1 (mineur): kept effects past the long effects' limit refuse the whole kept
     * sound, said, before its sound goes on (it went on alone: half a kept sound).
     */
    private fun keptFxRefused(id: Int, fx: com.pocketstudio.model.Channel?): Boolean {
        val edited = withKeptFx(id, fx) ?: return false
        val over = edited.mixer.longFxOverLimit(project.value.mixer) ?: return false
        _notice.value = longFxLimitNotice(over)
        return true
    }

    private fun putKeptFx(id: Int, fx: com.pocketstudio.model.Channel?, key: String) {
        val before = project.value
        val edited = withKeptFx(id, fx) ?: return
        edited.mixer.longFxOverLimit(before.mixer)?.let { _notice.value = longFxLimitNotice(it); return }
        session.edit(key) { edited }
        pushMixer()
        pushAutomation()
    }

    /** Kept synth sound [i] on the track shown: its sound and its effects, one undo step. */
    fun applySynthFavorite(i: Int, confirmed: Boolean = false) {
        val k = _favorites.value.synth.getOrNull(i) ?: return
        if (refusedFrozen(track)) return
        // COQUILLE-6, DIALOG-83: the track's hand-tuned sound, not kept, is not lost without a word.
        if (!confirmed && tunedUnkept(track, plaits = false)) { _keptAsk.value = KeptAsk("synth", i, k.name); return }
        if (keptFxRefused(track, k.fx)) return
        val key = "kept:" + System.nanoTime()
        applySynthPreset(k.sound, key, k.name, say = false, hear = true)
        putKeptFx(track, k.fx, key)
        saidDone(tr("Nouveau son : %s", k.name))
    }

    /** Kept Plaits sound [i] on the track shown: its sound and its effects, one undo step. */
    fun applyPlaitsFavorite(i: Int, confirmed: Boolean = false) {
        val k = _favorites.value.plaits.getOrNull(i) ?: return
        if (refusedFrozen(track)) return
        if (!confirmed && tunedUnkept(track, plaits = true)) { _keptAsk.value = KeptAsk("plaits", i, k.name); return }
        if (keptFxRefused(track, k.fx)) return
        val key = "kept:" + System.nanoTime()
        playPlaits(k.sound, k.name, key)
        putKeptFx(track, k.fx, key)
        saidDone(tr("Nouveau son : %s", k.name))
    }

    /** A new layer of [sound] on track [id] for [role] ([com.pocketstudio.model.LayerRole]): one undo step. False when it has three. */
    fun addLayer(id: Int, sound: com.pocketstudio.model.LayerSound, role: String = "", label: String = ""): Boolean {
        if (refusedFrozen(id)) return false
        val ok = editLayers(id, null) { it.addLayer(id, sound, role, label) }
        if (!ok && hasTrack(id)) _notice.value = tr("Quatre sons par piste au maximum : retire une couche pour en ajouter une autre.")
        return ok
    }

    /** Layer [index] of track [id] removed: one undo step (« Annuler » brings it back). */
    fun removeLayer(id: Int, index: Int) {
        if (index !in project.value.layersOf(id).indices) return
        if (refusedFrozen(id)) return
        listening.remove(id)
        editLayers(id, null) { it.removeLayer(id, index) }
    }

    /** A setting of layer [index] of track [id] (null: as it is). A drag merges into one undo step per [key]. */
    fun setLayer(
        id: Int, index: Int, key: String? = null, gainDb: Float? = null, pan: Float? = null, low: Int? = null, high: Int? = null,
        transpose: Int? = null, fine: Float? = null, mute: Boolean? = null, throughTrackFx: Boolean? = null,
    ) {
        if (index !in project.value.layersOf(id).indices) return
        editLayers(id, key?.let { "layer-$id-$index-$it" }) { it.setLayer(id, index, gainDb, pan, low, high, transpose, fine, mute, throughTrackFx) }
    }

    /** Layer [index] of track [id] changed by [transform] (its sound, its effects…): one undo step per [key]. */
    fun editLayer(id: Int, index: Int, key: String? = null, transform: (com.pocketstudio.model.TrackLayer) -> com.pocketstudio.model.TrackLayer) {
        if (index !in project.value.layersOf(id).indices) return
        if (refusedFrozen(id)) return
        editLayers(id, key?.let { "layer-$id-$index-$it" }) { it.editLayer(id, index, transform) }
    }

    /**
     * Listening, live (saved nowhere): only layer [only] of track [id] ([Layers.OWN]: only its own
     * sound), or every sound again (null). [without]: every sound but that one (« sans cette couche »).
     */
    fun soloLayer(id: Int, only: Int?, without: Boolean = false) {
        if (!hasTrack(id)) return
        val mask = when {
            only == null -> NativeEngine.LISTEN_ALL
            without -> Layers.without(only)
            else -> Layers.only(only)
        }
        if (mask == NativeEngine.LISTEN_ALL) listening.remove(id) else listening[id] = mask
        if (NativeEngine.isAvailable) NativeEngine.setLayerListen(id, mask)
    }

    /**
     * « Écouter avec / sans cette couche », offline: [bars] bars of what plays (the part shown, or
     * the loop), rendered twice by a private engine as an export renders it, with every sound of
     * track [id] and without its layer [index] ([Layers.OWN]: without its own sound), the louder of
     * the two brought down to the other's loudness (the same LUFS: the ear judges the sound, not the
     * level). Interleaved stereo at [OfflineExport.SAMPLE_RATE]: (with, without); null when it cannot.
     * Main thread (the description), the renders on a worker.
     */
    suspend fun renderLayerAB(id: Int, index: Int, bars: Int = 8): Pair<FloatArray, FloatArray>? {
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
    suspend fun renderGuideAB(with: Project, without: Project, maxBars: Int = 8): Pair<FloatArray, FloatArray>? {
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
    suspend fun renderExample(p: Project, maxBars: Int = 8, minBars: Int = EXAMPLE_MIN_BARS): FloatArray? {
        guideRenderForTest?.let { return it(p, p)?.first }
        if (!NativeEngine.isAvailable) return null
        awaitSoundsLoaded()
        return renderGuidePeak(p, maxBars, minBars)
    }

    /** « Montre-moi »'s demonstration: the project as it was before its first frame (null: none under way). */
    private var tutoDemoBefore: Project? = null

    /**
     * « Montre-moi » of the tutorial: [frame] shown and heard as it is (the screens and the engine
     * follow), never written to disk nor kept in « Annuler »; null: the project as it was before
     * the first frame, at once.
     */
    /** A change, an undo or a redo during « Montre-moi »: the project itself back first (see ProjectSession.beforeChange). */
    private fun endTutoDemoShown() {
        val before = tutoDemoBefore ?: return
        tutoDemoBefore = null
        session.showQuietly { before }
        session.saveAs = null
    }

    fun tutoDemo(frame: Project?) {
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
    fun tutoDemoSound(sound: com.pocketstudio.model.tuto.TutoSound) {
        if (!NativeEngine.isAvailable || _transport.value.playing) return
        sound.lane?.let { NativeEngine.triggerPad(it, 0.9f) }
        val id = sound.track ?: return
        sound.pitches.forEach { NativeEngine.synthNoteOn(it, 0.8f, id) }
        viewModelScope.launch {
            kotlinx.coroutines.delay(180)
            sound.pitches.forEach { NativeEngine.synthNoteOff(it, id) }
        }
    }

    /** Tests (G6): the Guide's « Sans / Avec » rendered here in place of the engine (Robolectric has none). */
    @androidx.annotation.VisibleForTesting
    internal var guideRenderForTest: (suspend (with: Project, without: Project) -> Pair<FloatArray, FloatArray>?)? = null

    /** The song's first Drop (else Refrain, else its first part, else the scene shown), up to [maxBars] bars, as the Guide's listenings hear it. */
    private suspend fun renderGuidePeak(p: Project, maxBars: Int = 8, minBars: Int = 1): FloatArray? {
        val part = com.pocketstudio.model.FirstListen.firstMain(p).coerceAtLeast(0)
        val steps = p.song.getOrNull(part)?.let { p.partSteps(it) } ?: p.sceneSteps(p.scene)
        // A loop of one bar (the kick alone) goes round [minBars] times: an example heard, not a blip.
        val bars = (steps / p.stepsPerBar.coerceAtLeast(1)).coerceIn(minBars.coerceAtMost(maxBars), maxBars)
        return renderOffline(p.partHeard(part), OfflineExport.framesFor(bars, p.tempoBpm, p.beatsPerBar)) {}
    }

    /** G4: the reference the Guide compares the song with (« À côté d'un morceau que tu aimes »), kept while the app runs. */
    private val _guideReference = MutableStateFlow<com.pocketstudio.app.guide.GuideReference?>(null)
    val guideReference: StateFlow<com.pocketstudio.app.guide.GuideReference?> = _guideReference.asStateFlow()

    /** An audio file picked as the reference: its loudest 16 s, decoded off the main thread. False when it does not read. */
    suspend fun loadGuideReference(uri: Uri): Boolean {
        val app = getApplication<Application>()
        val name = withContext(Dispatchers.IO) { displayName(app, uri) }?.substringBeforeLast('.')?.takeIf { it.isNotBlank() } ?: tr("Morceau choisi")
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
    suspend fun renderGuideCheck(name: String, p: Project): com.pocketstudio.app.guide.GuideCheckTakes? {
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
    suspend fun measureGuide(p: Project): com.pocketstudio.model.guide.GuideMeasures? {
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
    private suspend fun renderOffline(p: Project, frames: Long, setup: () -> Unit): FloatArray? {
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

    /** The bass music sub folded into its bass as its « Sub » layer (SubLayers): one undo step. False when it stays apart. */
    fun foldSubIntoBass(sub: Int): Boolean {
        val bass = com.pocketstudio.model.SubLayers.bassOf(project.value, sub) ?: return false
        if (project.value.subAsLayer(bass, sub) == null) return false
        session.edit { p -> p.subAsLayer(bass, sub) ?: p }
        syncEngine()
        return true
    }

    // --- Audio tracks: recorded or imported clips -----------------------------------------------

    private val _audioRecording = MutableStateFlow<AudioRecordingUi?>(null)
    /** The microphone take in progress (null when none). */
    val audioRecording: StateFlow<AudioRecordingUi?> = _audioRecording.asStateFlow()
    private var recordHandle = 0L
    private var recordPoll: kotlinx.coroutines.Job? = null

    /** Every audio track's clip and settings to the engine; free slots play nothing. */
    private fun pushAudio(p: Project = project.value) {
        if (!NativeEngine.isAvailable) return
        val part = if (NativeEngine.isCapturing) null else playingPart()
        // A "once" clip comes back with its scene played alone; in a song part, with the next part.
        val sceneSteps = if (part != null) null else p.currentSceneContent().stepsFor(p.stepsPerBar)
        // The scene the engine plays on its own (another one while staying on this one).
        val alone = if (NativeEngine.isCapturing) p.scene else heardScene ?: p.scene
        for (id in 0 until AudioTrack.MAX) {
            // On the live grid, a track playing another scene (or stopped) keeps what it plays.
            if (!waitsFor(LiveSlots.audio(id)) || _liveGrid.value?.diverged != true) NativeEngine.setAudioOn(id, audioPlays(p, id, part, alone))
            val clip = p.audioTracks.firstOrNull { it.id == id }?.clip
            val stored = clip?.let { padSamples.native(it.file) }
            // A loop following the tempo (step 4e): its copy at the project's tempo once made.
            val pick = fitPick("a$id", clip?.takeIf { it.follows }?.let { c -> stored?.let { TempoFits.want("a$id", c.file, it.frames, c.bpm, p.tempoBpm) } })
            val native = pick.sample ?: stored
            if (clip != null && native != null) {
                NativeEngine.setAudioClipParams(
                    id, clip.start, clip.engineLoopSteps(sceneSteps, p.tempoBpm), clip.gain,
                    (clip.fadeIn * OfflineExport.SAMPLE_RATE).toInt(), (clip.fadeOut * OfflineExport.SAMPLE_RATE).toInt(),
                    song = clip.song, offsetFrames = clip.offsetFrames(OfflineExport.SAMPLE_RATE),
                )
            }
            NativeEngine.setAudioClip(id, native, refit = pick.refit)
        }
        fitLoops(p)
    }

    /** Audio track [id] sounds in song [part] (null: scene [scene] alone); never the track being retaken (live only). */
    private fun audioPlays(p: Project, id: Int, part: SongPart?, scene: Int): Boolean =
        p.audioPlays(id, part, scene) && (NativeEngine.isCapturing || takeMuted != id)

    /** The audio track whose clip is silent while a new take is recorded on it (P3: no double voice). */
    private var takeMuted: Int? = null

    /** The retaken track sounds again (the take ended or was left). */
    private fun endTakeMute() {
        if (takeMuted == null) return
        takeMuted = null
        pushAudio()  // the part playing keeps its own mutes
    }

    fun addAudioTrack() {
        val next = project.value.addAudioTrack() ?: run {
            _notice.value = tr("Huit pistes audio au maximum : supprime-en une pour en ajouter une autre.")
            return
        }
        session.edit { next }
        pushMixer()
    }

    fun removeAudioTrack(id: Int) {
        if (_audioRecording.value?.track == id) {
            // C18-morceau-18: the take running is kept first (thrown away only when asked), so that Annuler brings it back too.
            stopAudioRecording()
            val written = takeJob
            viewModelScope.launch {
                written?.join()
                removeAudioTrack(id)
            }
            return
        }
        val name = project.value.audioTracks.firstOrNull { it.id == id }?.name
        session.edit { it.removeAudioTrack(id) }
        trackLives.removed(TrackLives.audio(id))
        pushAudio()
        pushMixer()
        pushAutomation()
        name?.let { saidDone(tr("Piste « %s » supprimée.", com.pocketstudio.model.DefaultNames.shown(it))) }
    }

    fun renameAudioTrack(id: Int, name: String) {
        if (name.isBlank()) return
        editAudio(id) { it.copy(name = name.trim()) }
    }

    // Remix audit 1215, X7: a colour picked by hand wins over the workshop piece's one its clip kept.
    fun setAudioTrackColor(id: Int, color: Int) = editAudio(id) { it.copy(color = color, clip = it.clip?.copy(color = 0)) }

    /** The audio track whose own ● (« Enregistrer », « Nouvelle prise ») was used last. */
    private var lastRecordTrack = -1

    /**
     * The audio track the top bar's ● records the microphone on (see [micTrackFor]): the one
     * recorded on last when this take is a retake of the same passage (or it is empty), else an
     * empty one, else a new « Voix » track. It never replaces another passage's take: with four
     * tracks holding takes, it says so and records nothing (null).
     */
    fun micTakeTrack(): Int? {
        // A track made for an earlier take is no longer this take's own (C01 review).
        trackMadeForTake = null
        val p = project.value
        p.micTrackFor(lastRecordTrack, takeAnchor(p, currentRecordTarget()), p.scene)?.let { return it }
        val next = p.addAudioTrack(com.pocketstudio.model.voiceName(p)) ?: run {
            _notice.value = tr("Les huit pistes audio ont déjà une prise : touche « Nouvelle prise » sur celle à refaire.")
            return null
        }
        session.edit { next }
        pushMixer()
        val id = next.audioTracks.first { t -> p.audioTracks.none { it.id == t.id } }.id
        trackMadeForTake = MadeForTake(id, session.undoDepth, project.value)
        return id
    }

    /** The audio track [micTakeTrack] made for the take to come: the step and the project it left. */
    private data class MadeForTake(val id: Int, val depth: Int, val after: com.pocketstudio.model.Project)
    private var trackMadeForTake: MadeForTake? = null

    /** Lot A, SONS-77: the microphone refused for the ● take: the track made for it goes. */
    fun micTakeRefused() = dropTrackMadeForTake()

    /**
     * SONS-77: a take cancelled takes away the track made for it, while still empty. Its undo
     * step goes with it when it is still the last one, else it comes off as a step of its own.
     */
    private fun dropTrackMadeForTake(made: MadeForTake? = trackMadeForTake) {
        if (made == null) return
        if (trackMadeForTake == made) trackMadeForTake = null
        // Never under a take recording on it now (a second ● while the first is still being written).
        if (_audioRecording.value?.track == made.id) return
        val track = project.value.audioTracks.firstOrNull { it.id == made.id } ?: return
        if (track.clip != null) return
        if (session.undoDepth == made.depth && project.value == made.after) stepBack()
        else session.edit { it.removeAudioTrack(made.id) }
        trackLives.removed(TrackLives.audio(made.id))
        if (lastRecordTrack == made.id) lastRecordTrack = -1
        pushAudio()
        pushMixer()
        pushAutomation()
    }

    private fun editAudio(id: Int, key: String? = null, transform: (AudioTrack) -> AudioTrack) {
        val t = project.value.audioTracks.firstOrNull { it.id == id } ?: return
        session.edit(key) { it.withAudioTrack(transform(t)) }
        pushAudio()
    }

    private fun editClip(id: Int, key: String? = null, transform: (AudioClip) -> AudioClip) =
        editAudio(id, key) { t -> t.copy(clip = t.clip?.let(transform)) }

    /** The clip starts on bar [bar] (1 = the first). */
    fun setAudioStart(id: Int, bar: Int) = editClip(id) { it.copy(start = (bar - 1) * project.value.stepsPerBar) }
    fun setAudioLoopBars(id: Int, bars: Int) = editClip(id) { it.copy(loopSteps = bars * project.value.stepsPerBar, once = false) }
    /** Plays once in each part of its scene (true) or loops (false). */
    fun setAudioOnce(id: Int, once: Boolean) = editClip(id) { it.copy(once = once) }
    /**
     * Its start becomes a bar of the song (true: where the scene shown first plays in the song)
     * or of the scene again (false: its first bar).
     */
    fun setAudioSong(id: Int, song: Boolean) = editClip(id) { c ->
        if (c.song == song) return@editClip c
        val p = project.value
        val scene = c.scene ?: p.scene
        val first = p.song.indexOfFirst { it.scene == scene }
        val start = if (song) (if (first >= 0) p.songStepOf(first) else 0) + c.start else 0
        // Back to a scene clip: the scene of the part it started in.
        val part = if (!song) p.partAt(c.start) else -1
        c.copy(song = song, start = start, scene = if (song) null else p.song.getOrNull(part)?.scene ?: p.scene)
    }

    /** A scene clip plays in the parts of [scene] only (null: in every part). */
    fun setAudioScene(id: Int, scene: Int?) = editClip(id) { c ->
        if (c.song) c.copy(song = false, start = 0, scene = scene) else c.copy(scene = scene)
    }

    /** « Décaler la prise » in ms (5 ms steps, ±300), sample-accurate in the engine. */
    fun setAudioOffset(id: Int, ms: Float) = editClip(id, "audio-offset-$id") {
        it.withOffset((Math.round(ms / AudioClip.OFFSET_STEP_MS) * AudioClip.OFFSET_STEP_MS).coerceIn(-AudioClip.MAX_OFFSET_MS, AudioClip.MAX_OFFSET_MS))
    }

    /**
     * « Prise précédente »: the take the last one replaced comes back (one undo step), and the
     * newer one becomes the previous (a second touch swaps them back).
     */
    fun restorePreviousTake(id: Int) = chooseTake(id, 0)

    /**
     * Audit ultra round 3 (n° 25, seat C a: a take touched was chosen in silence): take [other] of audio track [id]'s
     * other takes (null: the one playing) plays on it, and the track is heard alone in a loop, to compare takes.
     */
    fun hearTake(id: Int, other: Int?) {
        if (other != null) chooseTake(id, other)
        val target = com.pocketstudio.app.rhythm.AloneTarget.ofSongKey(com.pocketstudio.model.SongPart.audio(id))
        if (_alone.value?.target != target) toggleAlone(target, from = "audio_takes")
    }

    /** « Écouter seule » of audio track [id]'s takes: alone in a loop, or everything again. */
    fun listenToTakesAlone(id: Int) =
        toggleAlone(com.pocketstudio.app.rhythm.AloneTarget.ofSongKey(com.pocketstudio.model.SongPart.audio(id)), from = "audio_takes")

    /**
     * The take picker: take [index] of the track's other takes ([AudioTrack.otherTakes], newest
     * first) plays, and the one it replaces is kept first among them. One undo step.
     */
    fun chooseTake(id: Int, index: Int) {
        val t = project.value.audioTracks.firstOrNull { it.id == id } ?: return
        if (index !in t.otherTakes.indices || _audioRecording.value != null || _takeSaving.value) return
        session.edit { it.chooseTake(id, index) }
        // Its sound is on disk only: read again, then sent to the engine; the other one leaves memory.
        reloadMissingSamples()
        pushAudio()
        pruneSounds()
    }

    /** « Prises »: take [index] of track [id]'s other takes left out (Annuler brings it back). */
    fun forgetTake(id: Int, index: Int) {
        val t = project.value.audioTracks.firstOrNull { it.id == id } ?: return
        if (index !in t.otherTakes.indices || _audioRecording.value != null || _takeSaving.value) return
        session.edit { it.forgetTake(id, index) }
        AppLog.add("Prise retirée de la piste audio ${id + 1}")
    }

    /**
     * « ▶ Depuis ma prise »: the song plays from the part the clip of track [id] starts in (a
     * scene clip: the first part of its scene), without count-in; no song: its scene plays.
     */
    fun playFromTake(id: Int) {
        val clip = project.value.audioTracks.firstOrNull { it.id == id }?.clip ?: return
        if (!NativeEngine.isAvailable || _audioRecording.value != null) return
        if (_transport.value.playing) toggleTransport()
        val p = project.value
        val part = if (clip.song) p.partAt(clip.start) else p.song.indexOfFirst { clip.belongsTo(it.scene) }
        if (part >= 0) {
            playSongFrom(part, countInBars = 0)
        } else {
            clip.scene?.takeIf { it != p.scene && it in p.allScenes.indices }?.let { scene ->
                session.editQuietly { it.switchScene(scene) }
                syncEngine()
            }
            heardScene = project.value.scene
            pushAudio()
            toggleTransport(countInBars = 0, songStep = aloneSongStep())
        }
    }
    fun setAudioGain(id: Int, gain: Float) = editClip(id, "audio-gain-$id") { it.copy(gain = gain) }
    fun setAudioFadeIn(id: Int, seconds: Float) = editClip(id, "audio-in-$id") { it.copy(fadeIn = seconds) }
    fun setAudioFadeOut(id: Int, seconds: Float) = editClip(id, "audio-out-$id") { it.copy(fadeOut = seconds) }
    fun clearAudioClip(id: Int) = editAudio(id) { it.copy(clip = null) }

    /** A clip made of [pcm] on audio track [id] (one undo step), its loop the bars it lasts. A take playing there goes to « Prises » (C18-remix-157). */
    private suspend fun putClip(id: Int, pcm: Pcm, name: String, life: Long) {
        val (sample, prepared) = withContext(Dispatchers.IO) { padSamples.add(pcm, name) }
        // C18-rythme-226: its track deleted meanwhile, or its number given to another: said, nothing lands.
        if (!stillThere(TrackLives.audio(id), life)) {
            prepared.native.close()
            throw UserMessage(tr("La piste a été supprimée entre-temps : rien n'a changé."))
        }
        padSamples.register(prepared)
        val bars = AudioClip.barsFor(pcm.seconds, project.value.tempoBpm, project.value.beatsPerBar)
        val clip = AudioClip(sample.file, sample.name, loopSteps = bars * project.value.stepsPerBar).copy(seconds = pcm.seconds)
        fun sung(t: AudioTrack) = t.clip?.takeIf { (it.take > 0 || it.bpm > 0.0) && !it.fit && t.frozenFrom == null }
        val forgotten = if (project.value.audioTracks.any { it.id == id && sung(it) != null }) project.value.passageForgets(id) else null
        editAudio(id) { t ->
            val kept = listOfNotNull(sung(t)) + t.otherTakes
            t.copy(clip = clip, previous = kept.firstOrNull(), older = kept.drop(1))
        }
        sayForgotten(forgotten)
        // Long clips weigh tens of MB each: older takes and edits leave memory (Annuler reloads them).
        pruneSounds()
    }

    /** The sounds the project no longer uses leave memory, never those an export under way still plays (C18-rythme-220). */
    private fun pruneSounds() = padSamples.prune(project.value.sampleFiles + exportHold?.project?.sampleFiles.orEmpty())

    /** An export or a video is over: what only it still played leaves memory. */
    private fun afterRender() {
        exportHold = null
        pruneSounds()
        // An instrument chosen meanwhile, refused for want of room, has it now.
        releaseUnusedMulti()
        loadMultiBanks()
    }

    /** After Annuler / Rétablir: sounds freed by [PadSamples.prune] come back from their files. */
    private fun reloadMissingSamples() {
        val missing = padSamples.missing(project.value.sampleFiles)
        if (missing.isEmpty()) return
        viewModelScope.launch {
            // Audit 17: the screen gone meanwhile (another project opened), what was read is freed
            // and nothing of this project reaches the engine (the cancellation is not swallowed).
            val prepared = try {
                finishOrRelease(Dispatchers.IO, { list: List<PadSamples.Prepared> -> list.forEach { it.native.close() } }) { padSamples.reload(missing) }
                    ?: emptyList()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                emptyList()
            }
            // Meanwhile the project may have moved on (« Prise précédente » touched twice): a sound
            // it no longer uses, or one another reload already brought back, is freed at once.
            val used = project.value.sampleFiles
            prepared.forEach { if (it.file in used && padSamples.native(it.file) == null) padSamples.register(it) else it.native.close() }
            pushPads()
            pushLive()
            pushAudio()
            pushEverySampled()
        }
    }

    /** [read] on the IO threads; null when it fails, but a cancellation goes on (never taken for a failure). */
    private suspend fun <T> readOrNull(read: () -> T): T? = try {
        withContext(Dispatchers.IO) { read() }
    } catch (e: kotlinx.coroutines.CancellationException) {
        throw e
    } catch (e: Exception) {
        null
    }

    /** An audio file from the phone onto audio track [id]. */
    /** The longest an audio track loops: 64 bars of the time signature (at most [AudioClip.MAX_LOOP] steps). */
    private fun maxLoopSteps(): Int =
        minOf(com.pocketstudio.model.AudioClip.MAX_LOOP, com.pocketstudio.model.AudioClip.MAX_LOOP / 16 * project.value.stepsPerBar)

    fun importAudio(id: Int, uri: Uri) {
        val life = trackLives.of(TrackLives.audio(id))
        audioJob(tr("Lecture du fichier…")) {
            val app = getApplication<Application>()
            val name = PadSamples.nameFrom(displayName(app, uri))
            val pcm = try {
                // 5 minutes at most (cut), in mono past 2 minutes: a whole song's voice fits.
                withContext(Dispatchers.IO) { AudioDecoder.decodeForTrack(app, uri, app.cacheDir) }
            } catch (e: Exception) {
                throw UserMessage(tr("Ce fichier n'a pas pu être lu (%s).", e.message ?: tr("format inconnu")))
            }
            if (!stillThere(TrackLives.audio(id), life)) throw UserMessage(tr("La piste a été supprimée entre-temps : rien n'a changé."))
            AppLog.add("Piste audio ${id + 1} : « $name », ${"%.1f".format(pcm.seconds)} s")
            val loopSeconds = maxLoopSteps() * 15.0 / project.value.tempoBpm
            val clip = project.value.audioTracks.firstOrNull { it.id == id }?.clip
            when {
                pcm.seconds >= AudioDecoder.TRACK_MAX_SECONDS - 0.5 ->
                    _notice.value = tr("Ce fichier dure plus de %d minutes : seul le début est gardé.", AudioDecoder.TRACK_MAX_SECONDS / 60)
                // A song clip plays once from its bar, whatever its length; a scene clip loops.
                clip?.song != true && pcm.seconds > loopSeconds ->
                    _notice.value = tr("À ce tempo, une piste audio boucle au bout de 64 mesures : choisis « Tout le morceau » pour que « %s » joue en entier.", name)
            }
            putClip(id, pcm, name, life)
        }
    }

    // --- Generated sounds (text to sound): placed like an imported file -------------------------

    /** On the selected drum pad (it plays once placed). */
    /** False when another sound is still being placed or recorded (nothing done). */
    fun placeOnPad(pcm: Pcm, name: String, oneShot: Boolean = false): Boolean {
        if (_sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording) return false
        // A library one-shot loses its silent tail; a loop or a phrase keeps its length.
        val lane = _transport.value.selectedPad
        val own = nameOfItsOwn(name, lane)
        // T17-44: said once it is there, with the sound it took the place of.
        val replaced = padName(project.value, lane)
        val said = { saidDone(tr("« %1\$s » est sur le pad %2\$d, à la place de « %3\$s ».", com.pocketstudio.model.DefaultNames.shownOnPad(own), lane + 1, replaced)) }
        sampleJob(tr("Pose du son sur le pad %d…", lane + 1), lane = lane, done = said) { padSamples.add(if (oneShot) pcm.withoutTail() else pcm, own) }
        return true
    }

    /**
     * L26 AC-6: a sound shown like another pad (« Kick 2 » from the library while pad 1 is « Kick 2 ») would make
     * two pads with one name; it gets the pad's number (« Kick 2 (pad 5) »). A free name is kept as it is.
     */
    private fun nameOfItsOwn(name: String, lane: Int): String {
        val p = project.value
        val others = p.drums.lanes.indices.filter { it != lane }.map { padName(p, it) }.toSet()
        if (com.pocketstudio.model.DefaultNames.shownOnPad(name) !in others) return name
        // PadSamples keeps 40 characters: the pad's number is never the part cut.
        val suffix = " (pad ${lane + 1})"
        return name.take(40 - suffix.length) + suffix
    }

    /** On the first free live pad, its length in beats fitted to the tempo. */
    fun placeOnLive(pcm: Pcm, name: String) {
        if (_sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording) return
        val pad = project.value.live.clips.indexOfFirst { it == null }
        if (pad < 0) {
            _sampleTask.value = SampleTask.Failed(tr("Les 16 pads live sont pris : vides-en un dans Live › Pads."))
            return
        }
        if (project.value.live.size <= pad) setLiveSize(LivePads.SIZES.first { it > pad })
        sampleJob(tr("Pose du son sur le pad live %d…", pad + 1), live = pad) { padSamples.add(pcm, name) }
    }

    private var liveStarterJob: kotlinx.coroutines.Job? = null

    private val _liveStarting = MutableStateFlow(false)
    /** The ready-to-play live pads are being prepared (a few seconds). */
    val liveStarting: StateFlow<Boolean> = _liveStarting.asStateFlow()

    /**
     * The live pads opened empty (Benjamin's list n° 12): the ready-to-play set
     * ([com.pocketstudio.model.LiveStarter]) made by [make] at the project's tempo goes on them,
     * once per project (emptied by hand later, they stay empty). One quiet step: « Annuler » never
     * meets it. A pad filled meanwhile keeps its sound.
     */
    fun fillLiveStarter(make: suspend (Double) -> Map<Int, Pair<Pcm, Int>>) {
        if (!NativeEngine.isAvailable || !com.pocketstudio.model.LiveStarter.wanted(project.value) || liveStarterJob?.isActive == true) return
        // Asked again: why the last try failed is no longer true.
        if (_sampleTask.value === liveStarterFailure) _sampleTask.value = SampleTask.Idle
        val job = viewModelScope.launch(start = kotlinx.coroutines.CoroutineStart.LAZY) {
            try {
                awaitSoundsLoaded()
                val madeAt = project.value.tempoBpm
                val sounds = make(madeAt)
                val made = HashMap<Int, com.pocketstudio.model.LiveStarter.Made>()
                for ((i, sound) in sounds) {
                    val pad = com.pocketstudio.model.LiveStarter.PADS.getOrNull(i) ?: continue
                    val (sample, prepared) = withContext(Dispatchers.IO) { padSamples.add(sound.first, pad.name) }
                    padSamples.register(prepared)
                    made[i] = com.pocketstudio.model.LiveStarter.Made(sample.file, sound.second)
                }
                // Its loops follow the tempo from then on (step 4e), its hits stay as they are.
                val files = made.values.map { it.file }.toSet()
                session.editQuietly { q ->
                    val live = com.pocketstudio.model.LiveStarter.applied(q.live, made)
                    q.copy(live = live.copy(clips = live.clips.map { c -> if (c != null && c.file in files && !c.oneShot) c.copy(bpm = madeAt) else c }))
                }
                pushLive()
                AppLog.add("Pads prêts à jouer : ${made.size} sons posés")
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: OutOfMemoryError) {
                AppLog.add("Pads prêts à jouer : mémoire insuffisante")
                sayLiveStarterFailed()
            } catch (e: Throwable) {
                // Audit ultra round 2, zone 1: an engine that cannot take a sound ends the set here, never the app.
                AppLog.add("Pads prêts à jouer : échec (${e.message ?: e.javaClass.simpleName})")
                sayLiveStarterFailed()
            } finally {
                // One given up on ([LIVE_STARTER_MS]) never hides the « Préparation… » of the next.
                if (liveStarterJob === coroutineContext[kotlinx.coroutines.Job]) _liveStarting.value = false
            }
        }
        liveStarterJob = job
        _liveStarting.value = true
        job.start()
        // T12-56: « Préparation… » never stays, even when making a sound blocks its thread (a cancel alone would wait for it).
        viewModelScope.launch {
            if (kotlinx.coroutines.withTimeoutOrNull(LIVE_STARTER_MS) { job.join() } != null) return@launch
            AppLog.add("Pads prêts à jouer : trop long, abandonné")
            job.cancel()
            if (liveStarterJob !== job) return@launch
            liveStarterJob = null
            _liveStarting.value = false
            sayLiveStarterFailed()
        }
    }

    /** T12-56: why Pad Live opens without its ready pads; a sound being loaded or recorded keeps its own message. */
    private fun sayLiveStarterFailed() {
        if (_sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording) return
        _sampleTask.value = SampleTask.Failed(tr("Les pads prêts à jouer n'ont pas pu être préparés : pose tes sons, ou rouvre Pad Live pour réessayer.")).also { liveStarterFailure = it }
    }
    private var liveStarterFailure: SampleTask? = null

    /** Past this, the ready pads are given up on (they take a few seconds on a slow phone). */
    private val LIVE_STARTER_MS = 90_000L

    /**
     * On live pad [pad] (from the sound library), its length in beats fitted to the tempo; false
     * when busy. Step 4e: a loop with a tempo ([known], else the beat tracker's) follows the
     * project's tempo, stretched live, and the first one of a project without a tempo sets it.
     */
    fun placeOnLivePad(pad: Int, pcm: Pcm, name: String, known: Double = 0.0, oneShot: Boolean = false): Boolean {
        if (_sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording) return false
        if (pad !in 0 until LivePads.ALL) return true
        // Fix 2, n° 3: Pad Live's pages B to D the same way (tempo, busy guard, a full phone said),
        // their hits as hits (« coup »), their pads named as Pad Live names them (« B1 »).
        val paged = pad >= LivePads.MAX
        val shown = if (paged) com.pocketstudio.app.padlive.padName(pad) else (pad + 1).toString()
        AppLog.add("Pad live $shown : « $name » de la bibliothèque")
        val busy = if (paged) tr("Pose du son sur le pad %s…", shown) else tr("Pose du son sur le pad live %d…", pad + 1)
        sampleJob(busy, live = pad, liveTempo = LiveTempo(known, oneShot, shot = paged && oneShot)) { padSamples.add(pcm, name) }
        return true
    }

    /** How a live pad's new sound finds its tempo ([placeOnLivePad]); [shot]: a hit kept as a hit (Pad Live's pages B to D). */
    private class LiveTempo(val known: Double, val oneShot: Boolean, val shot: Boolean = false)

    /** On the first audio track without a clip; one is added when all are taken. */
    fun placeOnAudioTrack(pcm: Pcm, name: String) {
        if (_sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording || _audioRecording.value != null) return
        val p = project.value
        val id = p.audioTracks.firstOrNull { it.clip == null }?.id ?: run {
            val next = p.addAudioTrack() ?: run {
                _notice.value = tr("Les huit pistes audio sont prises : vide-en une ou pose le son sur un pad.")
                return
            }
            session.edit { next }
            pushMixer()
            next.audioTracks.first { t -> p.audioTracks.none { it.id == t.id } }.id
        }
        AppLog.add("Son généré « $name » sur la piste audio ${id + 1}")
        val life = trackLives.of(TrackLives.audio(id))
        audioJob(tr("Pose du son…")) { putClip(id, pcm, name, life) }
    }

    /**
     * Busy line and errors like the pad sounds (same "sampleTask" card). [always]: runs even while
     * another sound is being prepared (a take must never be dropped).
     */
    private fun audioJob(busy: String, always: Boolean = false, work: suspend () -> Unit): kotlinx.coroutines.Job? {
        if (!always && _sampleTask.value is SampleTask.Busy) return null
        _sampleTask.value = SampleTask.Busy(busy)
        return viewModelScope.launch {
            try {
                work()
                _sampleTask.value = SampleTask.Idle
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: OutOfMemoryError) {
                _sampleTask.value = SampleTask.Failed(tr("Pas assez de mémoire pour ce son : essaie plus court."))
            } catch (e: Exception) {
                AppLog.add("Piste audio : échec (${e.message})")
                _sampleTask.value = SampleTask.Failed(failedWords(e))
            }
        }
    }

    /** « Enregistrer sur » as the user chose it (null: not yet, see [defaultRecordTarget]). */
    private val _recordChoice = MutableStateFlow<RecordTarget?>(null)

    /** Where the next take goes: the scene shown, or the whole song (« Enregistrer sur »). */
    val recordTarget: StateFlow<RecordTarget> = combine(project, _recordChoice) { p, chosen -> chosen ?: defaultRecordTarget(p) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, defaultRecordTarget(project.value))

    /** The target the next take uses now (the flow may not have caught up yet). */
    private fun currentRecordTarget(): RecordTarget = _recordChoice.value ?: defaultRecordTarget(project.value)

    fun setRecordTarget(target: RecordTarget) {
        _recordChoice.value = target
    }

    /** Where a take is anchored for [target] (the song from its part, or the scene shown). */
    private fun takeAnchor(p: Project, target: RecordTarget): TakeAnchor {
        val songPart = if (target.song && p.song.isNotEmpty()) target.fromPart.coerceIn(0, p.song.lastIndex) else -1
        return if (songPart >= 0) TakeAnchor(song = true, from = p.songStepOf(songPart)) else TakeAnchor()
    }

    /** How the take in progress is placed once it ends (see [TakeVault.Request]). */
    private class TakePlan(
        val track: Int, val anchor: TakeAnchor, val start: Int, val bpm: Double, val stepsPerBar: Int,
        val replaces: String? = null, val scene: Int? = null, val punch: PunchIn? = null,
        /** The song part it starts on (-1: a scene's take), in a song of [songSize] parts. */
        val songPart: Int = -1, val songSize: Int = 0,
    ) {
        /** The same take on tempo [bpm] (changed before its first step). */
        fun at(bpm: Double) = TakePlan(track, anchor, start, bpm, stepsPerBar, replaces, scene, punch, songPart, songSize)

        /** C18-remix-185: how far the part sung on moved in song [p] since (a part before it made longer or shorter). */
        fun movedIn(p: Project): Int = if (punch != null || songPart !in p.song.indices || p.song.size != songSize) 0 else p.songStepOf(songPart) - anchor.from
    }

    /**
     * « Refaire mes. [fromBar]-[toBar] » on audio track [id]: the song starts from the part holding
     * the bar before (a clip's part: from its start), after the count-in, the take records and stops by itself after bar [toBar]; only
     * those bars of the take replace the clip's (crossfaded), the whole take before is kept in the
     * take picker. Bars of the song for a song clip, of the part otherwise (from 1).
     */
    fun recordPunch(id: Int, fromBar: Int, toBar: Int) {
        val p = project.value
        val clip = p.audioTracks.firstOrNull { it.id == id }?.clip ?: return
        if (toBar < fromBar || fromBar < 1 || clip.tempoDiffers(p.tempoBpm)) return
        if (_audioRecording.value != null) return
        val spb = p.stepsPerBar
        // C18-remix-111: while the song plays, another part only comes on at the next bar: stopped first.
        if (NativeEngine.isAvailable) {
            if (_recording.value) stopRecordingTake()
            if (_transport.value.playing) togglePlay()
        }
        if (!clip.song) clip.scene?.takeIf { it != p.scene && it in p.allScenes.indices }?.let { selectScene(it) }
        recordAudio(id, PunchIn(clip, (fromBar - 1) * spb, toBar * spb))
    }
    private var takePlan: TakePlan? = null
    /** The take plays the whole song: the song ends instead of starting over (the take stops there). */
    private var recordingSong = false

    /**
     * Records the microphone onto audio track [id]: the scene shown (or the whole song, see
     * [recordTarget]) starts after the count-in and the take begins exactly on its first step.
     * The track's own clip is silent meanwhile. [stopAudioRecording] ends it.
     */
    fun recordAudio(id: Int) = recordAudio(id, null)

    /** The take asked for last, until it ends or is cancelled (null: none). */
    private var takeToken: Any? = null

    private fun recordAudio(id: Int, punch: PunchIn?) {
        if (_audioRecording.value != null) return
        // Audit ultra round 1 (n° 29): never a silent « Enregistrer »: why, and what to do.
        if (!NativeEngine.isAvailable) {
            // The voice's track stays (made, the microphone asked for on it): the take starts once the engine is back.
            _notice.value = tr("Le moteur audio n'a pas démarré : ferme l'appli puis rouvre-la.")
            return
        }
        if (_recording.value) stopRecordingTake()
        if (_transport.value.playing) togglePlay()
        val p = project.value
        val target = currentRecordTarget()
        // A punch-in starts with the part holding the bar before its first one (a song clip), or the part from its start.
        val songPart = when {
            punch != null && punch.clip.song && p.song.isNotEmpty() -> p.partAt((punch.from - p.stepsPerBar).coerceAtLeast(0)).coerceAtLeast(0)
            punch != null -> -1
            target.song && p.song.isNotEmpty() -> target.fromPart.coerceIn(0, p.song.lastIndex)
            else -> -1
        }
        val anchor = if (songPart >= 0) TakeAnchor(song = true, from = p.songStepOf(songPart)) else TakeAnchor()
        val previous = p.audioTracks.firstOrNull { it.id == id }?.clip
        lastRecordTrack = id
        // A punch keeps the whole take from where it began (only its bars are used): nothing cut.
        val start = if (punch != null) anchor.from else p.takeStart(previous, anchor, p.scene)
        takePlan = TakePlan(id, anchor, start, p.tempoBpm, p.stepsPerBar, previous?.file, scene = if (anchor.song) null else p.scene, punch = punch, songPart = songPart, songSize = p.song.size)
        _audioRecording.value = AudioRecordingUi(id, waiting = true, song = songPart >= 0)
        // C18-rythme-42: this take's own mark: another one may have started on the same track meanwhile.
        val mine = Any()
        takeToken = mine
        viewModelScope.launch {
            // Opening the microphone can take up to a second: never on the main thread.
            // No longer than a track can loop at this tempo (64 bars): the rest would never play.
            // A song take may last the whole song (up to the longest take).
            val bars = if (songPart >= 0) maxOf(64, p.songBars - p.songStepOf(songPart) / p.stepsPerBar) else 64
            val seconds = minOf(MAX_AUDIO_SECONDS, (bars * p.stepsPerBar * 15.0 / p.tempoBpm).toInt() + 1)
            // A microphone opened while the project closes is closed again, not left armed.
            // Two beats of the count-in kept in front of the take: a word sung ahead of the « 1 »
            // (03 M1). A punch keeps only its own bars.
            val preroll = if (punch == null) prerollFrames(p.tempoBpm) else 0
            // A microphone that throws (its stream closed under it) is one that did not open: said, never a take stuck « waiting ».
            val handle = try {
                finishOrRelease(Dispatchers.IO, { h: Long -> TakeVault.app.discard(h) }) {
                    NativeEngine.micStart(onStart = true, seconds = seconds, prerollFrames = preroll)
                } ?: 0L
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Throwable) {
                AppLog.add("Micro : ouverture impossible (${e.javaClass.simpleName}: ${e.message})")
                0L
            }
            if (takeToken !== mine) {  // cancelled meanwhile (another take may already wait on this track)
                TakeVault.app.discard(handle)
                return@launch
            }
            if (handle == 0L) {
                _audioRecording.value = null
                takeToken = null
                takePlan = null
                // Lot A, SONS-77: the take never started: the empty track made for it goes.
                dropTrackMadeForTake()
                AppLog.add("Micro : la prise n'a pas pu commencer")
                _notice.value = tr("Le micro n'a pas pu être ouvert. Vérifie l'autorisation du micro et qu'aucune autre appli ne l'utilise.")
                return@launch
            }
            TakeVault.app.opened(handle)
            recordHandle = handle
            takePreroll = preroll
            // The output the take is heard on now (a headset unplugged later must not change it).
            takeLatencyMs = Metrics.recordLatencyMs()
            if (punch != null) {
                // A punch-in: the take is heard up to the first bar sung again, as in a studio (03 M4).
                NativeEngine.recordMuteAt(id, punch.from, punch.clip.song)
            } else {
                // The previous take of this track stays silent (no double voice, nothing in the microphone).
                takeMuted = id
                NativeEngine.setAudioOn(id, false)
            }
            monitorOn = false
            updateMonitor(id)
            // The microphone needs at least a bar to start on time (and to keep what is sung before the « 1 »).
            val countIn = com.pocketstudio.app.settings.SettingsStore.state.value.recordCountIn.coerceAtLeast(1)
            if (songPart >= 0) {
                recordingSong = true
                playSongFrom(songPart, countIn)
            } else {
                val at = playedClock()
                _transport.value = _transport.value.copy(playing = true)
                playedClockChanged(true, at)
                heardScene = project.value.scene
                // The scene on its own: song curves and song clips wait for the song.
                enginePlay(countIn, aloneSongStep())
                PlaybackService.start(getApplication())
            }
            AppLog.add("Prise audio sur la piste ${id + 1}" + if (songPart >= 0) " (morceau, partie ${songPart + 1})" else "")
            recordPoll = launch {
                while (true) {
                    val st = NativeEngine.micStatus(handle)
                    val ui = _audioRecording.value ?: break
                    // Headphones unplugged (or the choice changed): the voice in the headphones follows.
                    updateMonitor(id)
                    val waiting = st[0] < 0.5f
                    // The beats of count-in left, as the editors' takes show them (03 M6).
                    val pos = if (waiting) NativeEngine.playPosition() else 0.0
                    val beatsLeft = if (waiting && pos < 0) kotlin.math.ceil(-pos / 4.0).toInt().coerceAtLeast(1) else 0
                    _audioRecording.value = ui.copy(waiting = waiting, seconds = st[1] / OfflineExport.SAMPLE_RATE.toFloat(), level = st[2], beatsLeft = beatsLeft)
                    // A punch-in ends by itself a beat after its last bar.
                    val punchEnd = punch?.let { (it.until - anchor.from + 4) * 15.0 / p.tempoBpm * OfflineExport.SAMPLE_RATE }
                    if (punchEnd != null && st[0] > 0.5f && st[1] >= punchEnd) {
                        stopAudioRecording()
                        break
                    }
                    if (st[0] > 1.5f) {  // full (or the transport stopped): the take ends by itself
                        endTake(full = seconds.takeIf { st[1] >= (seconds - 1) * OfflineExport.SAMPLE_RATE.toFloat() })
                        break
                    }
                    kotlinx.coroutines.delay(50)
                }
            }
        }
    }

    /** What [TakeVault] needs to place take [handle] (also when the screen is gone). */
    private fun takeRequest(handle: Long, waiting: Boolean): TakeVault.Request {
        val plan = takePlan ?: (_audioRecording.value?.track ?: 0).let { id ->
            TakePlan(id, TakeAnchor(), 0, project.value.tempoBpm, project.value.stepsPerBar, project.value.audioTracks.firstOrNull { it.id == id }?.clip?.file, project.value.scene)
        }
        val sixteenth = 15.0 / plan.bpm * OfflineExport.SAMPLE_RATE
        val start = (plan.start + plan.movedIn(project.value)).coerceAtLeast(0)
        return TakeVault.Request(
            handle = handle,
            projectFolder = store.folder(projectId),
            track = plan.track,
            // Saved in French, shown in the interface's language (DefaultNames).
            name = "Prise " + java.text.SimpleDateFormat("HH:mm", java.util.Locale.FRANCE).format(java.util.Date()),
            bpm = plan.bpm,
            song = plan.anchor.song,
            start = start,
            // What the microphone hears lags what was played by the round trip (speaker → micro).
            latencyFrames = (takeLatencyMs / 1000.0 * OfflineExport.SAMPLE_RATE).toInt(),
            // A retake that keeps a later start: what was sung before it is cut.
            cutFrames = Math.round((plan.start - plan.anchor.from) * sixteenth).toInt(),
            waiting = waiting,
            // C18-remix-110: the clip as it is now (its sound normalised, another take chosen while singing).
            replaces = project.value.audioTracks.firstOrNull { it.id == plan.track }?.let { it.clip?.file } ?: plan.replaces,
            scene = plan.scene,
            prerollFrames = takePreroll,
            // Sung ahead of the « 1 »: a song take from its anchor may start up to two beats
            // earlier. A scene clip cannot (before its scene's first step is the previous pass).
            leadInSteps = if (plan.punch == null && plan.anchor.song && plan.start == plan.anchor.from) minOf(com.pocketstudio.model.LEAD_IN_STEPS, start) else 0,
            punch = plan.punch,
        )
    }

    /** Frames of count-in kept in front of a take at [bpm]: two beats (at most 4 s). */
    private fun prerollFrames(bpm: Double): Int =
        (2 * 60.0 / bpm.coerceAtLeast(30.0) * OfflineExport.SAMPLE_RATE).toInt().coerceAtMost(4 * OfflineExport.SAMPLE_RATE)

    private var takePreroll = 0
    private var monitorOn = false

    /**
     * « M'entendre dans le casque » (03 G1): during a take on track [id], the voice comes back in
     * wired headphones (or USB), through the track's effects. Never on the speaker (it would
     * howl) nor in Bluetooth (far too late to sing with).
     */
    private fun updateMonitor(id: Int) {
        // Revue neuve (MOYEN 4): the engine cut the voice when its output reopened (the headphones
        // unplugged, the speaker now): on again only if the outputs, read again, still say headphones.
        if (monitorOn && NativeEngine.monitorTrack() == -1) {
            monitorOn = false
            com.pocketstudio.app.audio.Headphones.refresh()
        }
        val wanted = com.pocketstudio.app.settings.SettingsStore.state.value.monitorVoice &&
            com.pocketstudio.app.audio.Headphones.state.value == com.pocketstudio.app.audio.Listening.Wired
        if (wanted == monitorOn) return
        monitorOn = wanted
        NativeEngine.setMonitor(if (wanted) id else -1)
    }

    private fun stopMonitor() {
        if (!monitorOn) return
        monitorOn = false
        NativeEngine.setMonitor(-1)
    }

    /** Ends the take: the song stops and the recording becomes the track's clip (Annuler possible). */
    fun stopAudioRecording() = endTake(full = null)

    /** [full]: the take ended by itself at its longest (seconds): said kept only once it is on its track (C18-rythme-468). */
    private fun endTake(full: Int?) {
        val ui = _audioRecording.value ?: return
        // Kept: the track made for the take is the user's now, never dropped by a later cancel (C01 review);
        // only a take that gives nothing takes it away (lot A, SONS-77).
        val made = trackMadeForTake
        trackMadeForTake = null
        val handle = recordHandle
        recordHandle = 0L
        recordPoll?.cancel()
        _audioRecording.value = null
        takeToken = null
        recordingSong = false
        val request = if (handle != 0L) takeRequest(handle, ui.waiting) else null
        val punch = takePlan?.punch
        takePlan = null
        stopMonitor()
        if (_transport.value.playing) togglePlay()
        endTakeMute()
        // Revue neuve (MOYEN 3): the clip the punch silenced sounds again whatever becomes of the take
        // (too short, silent, lost, failed); a punch kept is pushed again once placed.
        if (punch != null) pushAudio()
        if (request == null) { dropTrackMadeForTake(made); return }
        // Written into the project outside this screen: closing the app now keeps the take.
        val written = TakeVault.app.finish(request)
        _takeSaving.value = true
        takeJob = audioJob(tr("Écriture de la prise…"), always = true) {
            val r = written.await()
            if (r !is TakeVault.Outcome.Saved) dropTrackMadeForTake(made)
            when (r) {
                is TakeVault.Outcome.Saved -> {
                    if (punch != null) placePunch(r, punch) else placeTake(r, request.latencyFrames)
                    if (full != null) _notice.value = tr("La prise s'est arrêtée toute seule : elle a atteint sa durée maximale (%d s). Elle est gardée.", full)
                }
                TakeVault.Outcome.Nothing -> Unit  // stopped during the count-in: nothing was recorded
                TakeVault.Outcome.TooShort -> throw UserMessage(tr("La prise est trop courte ou le micro n'a rien donné."))
                TakeVault.Outcome.Silent -> throw UserMessage(tr("Le micro n'a rien entendu : rapproche-toi et réessaie."))
                TakeVault.Outcome.Lost -> throw UserMessage(tr("La prise n'a pas pu être récupérée : réessaie."))
                is TakeVault.Outcome.Failed -> throw r.error
            }
        }
        // Annuler waits until the take is on its track (or has failed).
        takeJob?.invokeOnCompletion { _takeSaving.value = false } ?: run { _takeSaving.value = false }
    }

    /** A written take onto its track (one undo step); once saved with the project, its waiting note goes. */
    private suspend fun placeTake(r: TakeVault.Outcome.Saved, latencyFrames: Int) {
        // On its track and saved first: whatever fails afterwards (memory for the engine's copy),
        // the take is in the project, and its sound comes back from its file.
        // Whatever was touched on the track while it was sung, it goes there (C18-remix-110).
        fun onto(p: Project) = r.take.copy(replaces = p.audioTracks.firstOrNull { it.id == r.take.track }?.clip?.file)
        val forgotten = project.value.let { it.takeForgets(onto(it)) }
        // The track's first take: brought to a usual voice level, « Voix claire » on a bare strip
        // (03 G2; one undo step with the take). A retake keeps the volume chosen.
        val first = project.value.audioTracks.firstOrNull { it.id == r.take.track }?.clip == null
        val gain = if (first) withContext(Dispatchers.Default) { AudioEdits.voiceLevelGain(r.pcm, AudioClip.MAX_GAIN) } else 1f
        val top = session.undoTop
        session.edit { p -> p.withTake(onto(p)).let { if (first) it.withFirstTakeLevel(r.take.track, r.take.file, gain) else it } }
        if (session.undoTop !== top) markTakeStep()
        // The ninth take: the oldest leaves the take picker (its sound waits a week aside; Annuler brings it back).
        sayForgotten(forgotten)
        AppLog.add("Prise audio : ${"%.1f".format(r.take.seconds)} s, latence compensée ${latencyFrames * 1000 / OfflineExport.SAMPLE_RATE} ms")
        // The waiting note goes only once the project with the take is really on disk.
        saveTake(r.take.file)
        val prepared = withContext(Dispatchers.Default) { padSamples.prepared(r.take.file, r.pcm) }
        padSamples.register(prepared)
        pushAudio()
        // Long clips weigh tens of MB each: older takes and edits leave memory (Annuler reloads them).
        pruneSounds()
    }

    /** The project with the take [file] on its track goes to disk, then its waiting note goes; a phone too full tries again. */
    private suspend fun saveTake(file: String) {
        unsavedTakes += file
        if (saveAndSettleTakes()) return
        AppLog.add("Prise : projet pas encore sauvé, la prise reste en attente")
        if (takeSaves?.isActive == true) return
        takeSaves = viewModelScope.launch {
            while (unsavedTakes.isNotEmpty()) {
                kotlinx.coroutines.delay(TAKE_SAVE_RETRY_MS)
                saveAndSettleTakes()
            }
        }
    }

    private var takeSaves: kotlinx.coroutines.Job? = null

    /**
     * Everything to disk (false: not yet). The takes placed before it are then in the project saved,
     * or undone in it: their waiting notes go, or the next opening would put them back (C18-rythme-223).
     */
    private suspend fun saveAndSettleTakes(): Boolean = withContext(NonCancellable) {
        val placed = unsavedTakes.toList()
        val saved = session.flush()
        if (saved && placed.isNotEmpty()) {
            withContext(Dispatchers.IO) { placed.forEach { PendingTakes.remove(store.folder(projectId), it) } }
            unsavedTakes -= placed.toSet()
        }
        saved
    }

    /** The ninth take pushed [forgotten] out of the takes kept. */
    private fun sayForgotten(forgotten: AudioClip?) {
        if (forgotten == null) return
        AppLog.add("Prise : la plus ancienne (${forgotten.file}) quitte les prises gardées")
        _done.value = tr("Huit prises gardées : la plus ancienne (« %s ») est oubliée. Annuler la ramène.", forgotten.name)
    }

    /**
     * A punch-in's take: its bars replace the clip's in a new sound file (one undo step), the clip
     * as it was kept first in the take picker. What was set on the clip meanwhile stays (C18-remix-112);
     * its sound edited meanwhile, even during the splice, is the one the bars go into (C18-remix-110).
     */
    private suspend fun placePunch(r: TakeVault.Outcome.Saved, punch: PunchIn) {
        val folder = store.folder(projectId)
        var base = project.value.passageBase(r.take)
        if (base == null) {
            placeTake(r, 0)
            return
        }
        while (base != null) {
            val voice = base
            val passage = try {
                withContext(Dispatchers.Default) { AudioEdits.passage(padSamples.read(voice.file), punch, r.pcm, r.take.start, r.take.bpm) }
            } catch (e: java.io.IOException) {
                AppLog.add("Prise : la voix à compléter n'a pas pu être relue (${e.message})")
                null
            } catch (e: OutOfMemoryError) {
                AppLog.add("Prise : pas assez de mémoire pour compléter la voix")
                null
            }
            val top = session.undoTop
            var forgotten: AudioClip? = null
            if (passage == null) {
                // The bars cannot go into the voice: kept on their own in « Prises ».
                forgotten = project.value.passageForgets(r.take.track)
                session.edit { it.withKeptTake(r.take) }
            } else {
                val (sample, prepared) = withContext(Dispatchers.IO) {
                    padSamples.add(passage.pcm, voice.name).also {
                        // The app may close from here on: the next opening knows which sound holds the passage.
                        PendingTakes.write(folder, r.take.copy(spliced = it.first.file))
                    }
                }
                padSamples.register(prepared)
                val now = project.value.passageBase(r.take)
                if (now != null && now.file != voice.file) {
                    base = now
                    continue
                }
                forgotten = project.value.passageForgets(r.take.track)
                session.edit { p ->
                    val onto = p.passageBase(r.take) ?: return@edit p.withTake(r.take)
                    p.withPassage(r.take, onto, sample.file, passage.pcm.seconds, passage.leadSeconds)
                }
            }
            if (session.undoTop !== top) markTakeStep()
            sayForgotten(forgotten)
            base = null
        }
        AppLog.add("Prise audio : mesures ${punch.from / project.value.stepsPerBar + 1} à ${punch.until / project.value.stepsPerBar} refaites")
        saveTake(r.take.file)
        reloadMissingSamples()
        pushAudio()
        pruneSounds()
    }

    private var takeJob: kotlinx.coroutines.Job? = null
    private var takeLatencyMs = 0.0
    private val _takeSaving = MutableStateFlow(false)
    /** A stopped take is still being written to its track (Annuler waits for it). */
    val takeSaving: StateFlow<Boolean> = _takeSaving.asStateFlow()

    /** Before another project opens (or a song is shared): a take in progress is stopped and kept on its track. */
    suspend fun keepTake() {
        if (_audioRecording.value != null) stopAudioRecording()
        takeJob?.join()
    }

    /** Leaves the take without keeping it. */
    fun cancelAudioRecording() {
        val handle = recordHandle
        recordHandle = 0L
        recordPoll?.cancel()
        _audioRecording.value = null
        takeToken = null
        recordingSong = false
        val punched = takePlan?.punch != null
        takePlan = null
        stopMonitor()
        if (_transport.value.playing) togglePlay()
        endTakeMute()
        TakeVault.app.discard(handle)
        // Revue neuve (MOYEN 3): the clip the punch silenced sounds again (after the take's end).
        if (punched) pushAudio()
        dropTrackMadeForTake()
    }

    /** Clip edits: a new sound file each time, so Annuler brings the previous one back. [change]: what else moves on the clip. */
    private fun editClipAudio(id: Int, label: String, change: (AudioClip) -> AudioClip = { it }, transform: (Pcm) -> Pcm) {
        val track = project.value.audioTracks.firstOrNull { it.id == id } ?: return
        val clip = track.clip ?: return
        audioJob("$label…") {
            val pcm = withContext(Dispatchers.Default) { transform(padSamples.read(clip.file)) }
            putEdited(track, clip, pcm, change)
        }
    }

    /**
     * The edited sound [pcm] of [source], the clip of [touched] when the edit was asked, onto the
     * track as it is now: what was set meanwhile stays, a take chosen or sung meanwhile stays in
     * « Prises », a track emptied stays empty (C18-remix-129).
     */
    private suspend fun putEdited(touched: AudioTrack, source: AudioClip, pcm: Pcm, change: (AudioClip) -> AudioClip) {
        val (sample, prepared) = withContext(Dispatchers.IO) { padSamples.add(pcm, source.name) }
        padSamples.register(prepared)
        val known = touched.otherTakes.map { it.file }.toSet()
        session.edit { p ->
            val t = p.audioTracks.firstOrNull { it.id == touched.id } ?: return@edit p
            val playing = t.clip ?: return@edit p
            fun edited(c: AudioClip) = change(c).copy(file = sample.file, seconds = pcm.seconds)
            if (playing.file == source.file) return@edit p.withAudioTrack(t.copy(clip = edited(playing)))
            val aside = t.otherTakes.firstOrNull { it.file == source.file } ?: return@edit p
            if (playing.file in known) {
                // Another take was chosen: the edit asked for is heard, the one chosen is a touch away.
                val kept = listOf(playing) + (t.otherTakes - aside)
                p.withAudioTrack(t.copy(clip = edited(aside), previous = kept.first(), older = kept.drop(1)))
            } else {
                // A take sung since: it plays, the edited one waits among the others.
                val kept = t.otherTakes.map { if (it.file == source.file) edited(it) else it }
                p.withAudioTrack(t.copy(previous = kept.first(), older = kept.drop(1)))
            }
        }
        pushAudio()
        pruneSounds()
    }

    /**
     * « Recaler sur le tempo »: a take recorded at another tempo stretched to the project's, its
     * pitch kept (Signalsmith Stretch, as the pads fitted to the tempo); its start stays on its bar.
     * A new sound file: Annuler brings the old one back.
     */
    fun realignTake(id: Int) {
        val track = project.value.audioTracks.firstOrNull { it.id == id } ?: return
        val clip = track.clip ?: return
        val bpm = project.value.tempoBpm
        // The stretch is the native library's (a test's command sink has none).
        if (!clip.tempoDiffers(bpm) || !NativeEngine.isNative || _audioRecording.value != null) return
        val ratio = clip.bpm / bpm
        audioJob(tr("Recalage sur le tempo…")) {
            val pcm = withContext(Dispatchers.Default) { padSamples.read(clip.file) }
            val out = withContext(Dispatchers.Default) { NativeEngine.stretchPcm(pcm.data, pcm.channels, Math.round(pcm.frames * ratio), pcm.sampleRate) }
                ?: throw UserMessage(tr("Cette prise n'a pas pu être recalée (trop courte ou trop longue)."))
            AppLog.add("Piste audio ${id + 1} : recalée de ${clip.bpm.toInt()} à ${bpm.toInt()} BPM")
            putEdited(track, clip, Pcm(out, pcm.channels, pcm.sampleRate)) { it.copy(bpm = bpm, offsetMs = (it.offsetMs * ratio).toFloat()) }
        }
    }

    /** Loudest point at -1 dBFS. */
    fun normalizeAudio(id: Int) = editClipAudio(id, tr("Normalisation")) { AudioEdits.normalize(it) }
    fun reverseAudio(id: Int) = editClipAudio(id, tr("Inversion")) { AudioEdits.reverse(it) }
    /** Keeps [from]..[to] (fractions of the clip); what is kept stays where it was heard (see [AudioClip.afterCutStart]). */
    fun trimAudio(id: Int, from: Float, to: Float) {
        val clip = project.value.audioTracks.firstOrNull { it.id == id }?.clip ?: return
        val cut = from.coerceIn(0f, 1f) * clip.seconds
        val p = project.value
        val steps = p.sceneSteps(clip.scene ?: p.scene)
        editClipAudio(id, tr("Découpe"), change = { it.afterCutStart(cut, p.tempoBpm, steps) }) { AudioEdits.trim(it, from, to) }
    }

    // --- Live playing: velocity, pitch bend, mod wheel, sustain, arpeggiator --------------------

    private val _play = MutableStateFlow(PlayUi())
    /** The keyboard's live settings (not saved in the project). */
    val play: StateFlow<PlayUi> = _play.asStateFlow()

    private fun expression(kind: Int, value: Float, id: Int = track) {
        if (NativeEngine.isAvailable) NativeEngine.liveExpression(kind, value, id)
    }

    /** -1..1, springs back to 0 (±2 semitones). */
    fun setBend(amount: Float) {
        _play.value = _play.value.copy(bend = amount)
        expression(NativeEngine.EXPR_BEND, amount * com.pocketstudio.app.midi.MidiViewModel.BEND_RANGE)
    }

    fun setMod(amount: Float) {
        _play.value = _play.value.copy(mod = amount)
        expression(NativeEngine.EXPR_MOD, amount)
    }

    fun setSustain(on: Boolean) {
        _play.value = _play.value.copy(sustain = on)
        expression(NativeEngine.EXPR_SUSTAIN, if (on) 1f else 0f)
    }

    fun setArp(arp: ArpUi) {
        _play.value = _play.value.copy(arp = arp)
        pushArp(track)
    }

    private fun pushArp(id: Int) {
        val a = _play.value.arp
        expression(NativeEngine.EXPR_ARP_RATE, a.steps, id)
        expression(NativeEngine.EXPR_ARP_MODE, a.mode.toFloat(), id)
        expression(NativeEngine.EXPR_ARP_OCTAVES, a.octaves.toFloat(), id)
        expression(NativeEngine.EXPR_ARP_GATE, a.gate, id)
        expression(NativeEngine.EXPR_ARP_ON, if (a.on) 1f else 0f, id)
    }

    /** The live settings leave the old track and follow the newly selected one. */
    private fun movePlay(from: Int, to: Int) {
        expression(NativeEngine.EXPR_BEND, 0f, from)
        expression(NativeEngine.EXPR_MOD, 0f, from)
        expression(NativeEngine.EXPR_SUSTAIN, 0f, from)
        expression(NativeEngine.EXPR_ARP_ON, 0f, from)
        _play.value = _play.value.copy(bend = 0f, mod = 0f, sustain = false)
        pushArp(to)
    }

    // --- MIDI learn: a controller's knobs move settings ------------------------------------------

    private val _learning = MutableStateFlow<AutoTarget?>(null)
    /** The setting waiting for a knob to be turned (null: not learning). */
    val learning: StateFlow<AutoTarget?> = _learning.asStateFlow()

    fun learn(target: AutoTarget?) {
        _learning.value = target
    }

    fun removeMapping(controller: Int) = session.edit { p -> p.copy(midiMap = p.midiMap.filterNot { it.controller == controller }) }

    /**
     * A knob moved on the MIDI controller: learnt now, or applied to its setting. False when no
     * MIDI learn mapping takes it (the screen's automatic knobs may, phase 39).
     */
    fun midiControl(channel: Int, controller: Int, value: Int): Boolean {
        if (controller == com.pocketstudio.app.midi.MidiViewModel.CC_MOD_WHEEL || controller == com.pocketstudio.app.midi.MidiViewModel.CC_SUSTAIN) {
            // The pedal holds the notes of a take too (the engine already holds the sound).
            if (controller == com.pocketstudio.app.midi.MidiViewModel.CC_SUSTAIN && channel != 9) recordSustain(value >= 64)
            if (_learning.value == null) return true  // played by the engine already
        }
        _learning.value?.let { target ->
            _learning.value = null
            session.edit { p ->
                p.copy(midiMap = (p.midiMap.filterNot { it.controller == controller || it.target == target } + MidiMapping(controller, target)).take(MidiMapping.MAX))
            }
            AppLog.add("MIDI learn : bouton $controller")
            return true
        }
        val mapping = project.value.midiMap.firstOrNull { it.controller == controller } ?: return false
        val v = value / 127f
        val t = mapping.target
        when (t.kind) {
            AutoTarget.VOLUME -> setChannelVolume(t.ch, v)
            AutoTarget.PAN -> setChannelPan(t.ch, v * 2f - 1f)
            AutoTarget.SEND -> setSend(t.ch, t.slot, v)
            AutoTarget.INSERT_PARAM -> setInsertParam(t.ch, t.slot, t.param, v)
            AutoTarget.BUS_PARAM -> setBusParam(t.slot, t.param, v)
            // During a take the 303 plays as on the Live page (heard, written into the song, its saved
            // settings kept for the rest of the song).
            AutoTarget.ACID -> if (performanceTaking && t.param in AutoTarget.ACID_PARAMS) setLiveAcid(t.param, v) else setAcidSound(t.param, v)
            MidiMapping.SYNTH -> setSynthParam(t.param, v)
            MidiMapping.PLAITS -> setPlaitsParam(t.param, v)
            // The live effects as the Live page plays them (followed, held against song curves, written into a take).
            MidiMapping.PERFORMANCE -> livePerformance(
                t.param,
                if (t.param in AutoTarget.LIVE_ON_OFF && t.param != AutoTarget.LIVE_DIVISION) (if (v > 0.5f) 1f else 0f) else v,
            )
            MidiMapping.TEMPO -> setTempo((60.0 + 140.0 * v).roundToInt().toDouble())
        }
        return true
    }

    // --- A sound played across the keys (track source 2) ----------------------------------------

    private fun pushSampled(p: Project = project.value, id: Int = track) = pushSampledSound(p.track(id))

    /** Once files are read: every track's sampled sound, its sampled layers too (else silent until the next whole push). */
    private fun pushEverySampled() = project.value.instrumentTracks.forEach { t ->
        pushSampledSound(t)
        t.layers.forEachIndexed { k, l -> if (l.sound.sampled.file != null) pushSampledSound(l.sound.asTrack(NativeEngine.layerSound(t.id, k))) }
    }

    /** [t]'s sampled sound to engine sound [t.id] (a track's own, or a layer's: [Layers.soundIndex]). */
    private fun pushSampledSound(t: InstrumentTrack) {
        if (!NativeEngine.isAvailable) return
        t.sampled.engineValues().forEachIndexed { i, v -> NativeEngine.setTrackSampleParam(i, v, t.id) }
        NativeEngine.setTrackSample(t.id, t.sampled.file?.let { padSamples.native(it) })
        if (!NativeEngine.isCapturing) liveRoots[t.id] = t.sampled.root
    }

    /** The original note the live engine has of each sampled sound (a track's, a layer's). */
    private val liveRoots = HashMap<Int, Float>()

    /**
     * C18-rythme-355: the project moves a sample's original note by octaves to suit the notes it plays
     * (withFittedSampleRoots): once track [id]'s notes changed, the engine follows, its layers too, so
     * what is heard while writing is what comes back after ■, at the next opening and in the export.
     */
    private fun followRoots(id: Int) {
        if (!NativeEngine.isAvailable || NativeEngine.isCapturing) return
        val t = project.value.track(id)
        (listOf(t) + t.layers.mapIndexed { k, l -> l.sound.asTrack(NativeEngine.layerSound(id, k)) }).forEach {
            val had = liveRoots[it.id] ?: return@forEach
            if (it.engine != InstrumentTrack.ENGINE_SAMPLED || it.sampled.file == null || had == it.sampled.root) return@forEach
            NativeEngine.setTrackSampleParam(0, it.sampled.root, it.id)  // 0: the root (SampledPatch.engineValues)
            liveRoots[it.id] = it.sampled.root
        }
    }

    private val _trackSoundBusy = MutableStateFlow<String?>(null)
    /** "Préparation du son…" while a library sound becomes the track's instrument, or an error. */
    val trackSoundBusy: StateFlow<String?> = _trackSoundBusy.asStateFlow()

    /**
     * [pcm] becomes the selected track's instrument, played across the keys from the note it was
     * recorded at (detected). An 808 glides between held notes from the start. One undo step.
     */
    fun useAsTrackSound(pcm: Pcm, name: String, kind: String? = null): Boolean =
        soundOnKeys(pcm, name, kind, track, trackLives.of(TrackLives.instrument(track)))

    /** The same for track [id], when it was [life] (the sound may have taken a while to read: C18-rythme-226). */
    private fun soundOnKeys(pcm: Pcm, name: String, kind: String?, id: Int, life: Long): Boolean {
        if (_trackSoundBusy.value == BUSY_TRACK_SOUND) return false
        if (refusedFrozen(id)) return false
        _trackSoundBusy.value = BUSY_TRACK_SOUND
        viewModelScope.launch {
            try {
                val root = withContext(Dispatchers.Default) {
                    val ch = pcm.channels
                    val mono = FloatArray(pcm.data.size / ch) { i -> (0 until ch).sumOf { c -> pcm.data[i * ch + c].toDouble() }.toFloat() / ch }
                    RootNote.detect(mono, pcm.sampleRate)
                }
                val (sample, prepared) = withContext(Dispatchers.IO) { padSamples.add(pcm, name) }
                padSamples.register(prepared)
                // The track went away meanwhile (deleted, undone), its number perhaps on another: never land on that one.
                // (The first track, deleted before the sound was asked for, is only hidden: a sound brings it back.)
                if (trackLives.of(TrackLives.instrument(id)) != life || (id != 0 && project.value.tracks.none { it.id == id })) {
                    _trackSoundBusy.value = tr("La piste a été supprimée entre-temps : rien n'a changé.")
                    return@launch
                }
                if (refusedFrozen(id)) {  // frozen while the sound was being prepared
                    _trackSoundBusy.value = null
                    return@launch
                }
                // A 808 glides, unless the track plays chords (one gliding voice would drop them).
                val notes = project.value.track(id).notes.notes
                // Every part counts, not only the one shown (C18-rythme-356).
                val slide = kind == "808" && project.value.allScenes.all { s ->
                    SampledPatch.isMonophonic(if (id == 0) s.synthNotes.notes else s.trackNotes[id]?.notes.orEmpty())
                }
                editTrack(id = id) {
                    it.copy(
                        name = followingName(it, name),
                        engine = 2, instrument = null,
                        sampled = SampledPatch(
                            file = sample.file, name = name, root = SampledPatch.fitRoot(root, notes),
                            glide = if (slide) SampledPatch.SLIDE else 0f,
                            release = if (slide || kind == "bass") 0.08f else 0.2f,
                        ),
                    )
                }
                AppLog.add("Piste ${id + 1} : « $name » au clavier, note d'origine ${root?.let { "%.2f".format(it) } ?: "inconnue (Do 3)"}")
                pushInstrument()
                pushSampled(id = id)
                pushPlaits(id = id)
                releaseUnusedFonts()
                freeMulti()
                pruneSounds()
                _trackSoundBusy.value = if (root == null) tr("Note d'origine introuvable : règle-la à l'oreille avec − et +.") else null
                if (NativeEngine.isAvailable && !_transport.value.playing) previewNote(root?.let { Math.round(it) }?.coerceIn(24, 96) ?: 60)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Throwable) {
                AppLog.add("Son au clavier : échec (${e.message})")
                _trackSoundBusy.value = tr("Ce son n'a pas pu être préparé.")
            }
        }
        return true
    }

    /**
     * The selected pad's own sound, cut to its region (and reversed if it is), played across the
     * keyboard of the selected track from its original note. False when the pad has no sample.
     */
    fun padToKeyboard(): Boolean {
        val s = project.value.drums.lanes[_transport.value.selectedPad].sample ?: return false
        // Another sound is still being prepared for the keyboard: this touch waits for it.
        if (_trackSoundBusy.value == BUSY_TRACK_SOUND) return false
        val id = track
        val life = trackLives.of(TrackLives.instrument(id))
        viewModelScope.launch {
            val pcm = readOrNull { padSamples.read(s.file) }
            if (pcm == null || pcm.frames == 0) {
                if (_trackSoundBusy.value != BUSY_TRACK_SOUND) _trackSoundBusy.value = tr("Ce son n'a pas pu être lu.")
                return@launch
            }
            val ch = pcm.channels
            val from = (s.start * pcm.frames).toInt().coerceIn(0, pcm.frames - 1)
            val to = (s.end * pcm.frames).toInt().coerceIn(from + 1, pcm.frames)
            var data = pcm.data.copyOfRange(from * ch, to * ch)
            if (s.reverse) {
                val frames = data.size / ch
                data = FloatArray(data.size) { i -> data[(frames - 1 - i / ch) * ch + i % ch] }
            }
            soundOnKeys(Pcm(data, ch, pcm.sampleRate), s.name, null, id, life)
        }
        return true
    }

    /**
     * « Garder dans ma bibliothèque »: pad [lane]'s own sound (imported, recorded, a piece of the
     * Remix), cut to its region, kept for every project ([com.pocketstudio.app.library.MySoundLibrary]);
     * said when it is there (or why not). The project does not change.
     */
    fun keepPadInLibrary(lane: Int = _transport.value.selectedPad): Boolean {
        val s = project.value.drums.lanes.getOrNull(lane)?.sample ?: return false
        val bpm = if (s.fitBeats > 0) project.value.tempoBpm else 0.0
        viewModelScope.launch {
            val pcm = readOrNull { padSamples.read(s.file) }
            if (pcm == null || pcm.frames == 0) {
                _notice.value = tr("Ce son n'a pas pu être lu.")
                return@launch
            }
            val ch = pcm.channels
            val from = (s.start * pcm.frames).toInt().coerceIn(0, pcm.frames - 1)
            val to = (s.end * pcm.frames).toInt().coerceIn(from + 1, pcm.frames)
            var data = if (from == 0 && to == pcm.frames) pcm.data else pcm.data.copyOfRange(from * ch, to * ch)
            if (s.reverse) {
                val frames = data.size / ch
                val src = data
                data = FloatArray(src.size) { i -> src[(frames - 1 - i / ch) * ch + i % ch] }
            }
            val cut = Pcm(data, ch, pcm.sampleRate)
            try {
                val kept = com.pocketstudio.app.library.MySoundLibrary.keep(
                    getApplication(), cut, s.name, com.pocketstudio.model.MySounds.kindOfPad(com.pocketstudio.model.MySounds.padKind(lane), cut.seconds, s.name),
                    bpm = bpm, origin = project.value.name,
                )
                sayKept(kept)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Throwable) {
                _notice.value = tr("Ce son n'a pas pu être gardé (%s).", e.message ?: e.javaClass.simpleName)
            }
        }
        return true
    }

    /**
     * Step 7e: « Garder dans ma bibliothèque » from audio track [trackId]'s clip (a take, a sound put
     * in a Live cell): its sound file as it plays, for every project; the project does not change.
     */
    fun keepAudioClipInLibrary(trackId: Int): Boolean {
        val clip = project.value.audioTracks.firstOrNull { it.id == trackId }?.clip ?: return false
        keepFileInLibrary(clip.file, clip.name, null, clip.bpm)
        return true
    }

    /** Step 7e: the same from live pad [pad] (Live › Pads): a loop keeps its tempo, a hit none. */
    fun keepLivePadInLibrary(pad: Int): Boolean {
        val clip = project.value.live.clips.getOrNull(pad) ?: return false
        keepFileInLibrary(clip.file, clip.name, null, if (clip.follows) clip.bpm else 0.0)
        return true
    }

    private var keptWatch: kotlinx.coroutines.Job? = null

    /** Says [kept] is in the library, until it is not (V1-196: deleted there, the message goes with it). */
    private fun sayKept(kept: com.pocketstudio.model.MySound) {
        val said = com.pocketstudio.app.library.keptNotice(kept).let {
            if (kept.kind == com.pocketstudio.model.MySounds.DEFAULT_KIND) it + " " + tr("Pour le ranger ailleurs : ouvre-le dans la bibliothèque et choisis sa famille.") else it
        }
        _notice.value = said
        keptWatch?.cancel()
        keptWatch = viewModelScope.launch {
            com.pocketstudio.app.library.MySoundLibrary.sounds.first { all -> all.none { it.id == kept.id } }
            _notice.compareAndSet(said, null)
        }
    }

    /** Keeps sound file [file] of the project in « Ma bibliothèque » under [name], said when it is there (or why not). */
    private fun keepFileInLibrary(file: String, name: String, padKind: String?, bpm: Double) {
        viewModelScope.launch {
            val pcm = readOrNull { padSamples.read(file) }
            if (pcm == null || pcm.frames == 0) {
                _notice.value = tr("Ce son n'a pas pu être lu.")
                return@launch
            }
            try {
                val kept = com.pocketstudio.app.library.MySoundLibrary.keep(
                    getApplication(), pcm, name, com.pocketstudio.model.MySounds.kindOfPad(padKind, pcm.seconds, name),
                    bpm = bpm, origin = project.value.name,
                )
                sayKept(kept)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Throwable) {
                _notice.value = tr("Ce son n'a pas pu être gardé (%s).", e.message ?: e.javaClass.simpleName)
            }
        }
    }

    /** A sound file of the phone on the keyboard of the selected track. */
    fun importTrackSound(uri: Uri) {
        val id = track
        if (refusedFrozen(id)) return
        val life = trackLives.of(TrackLives.instrument(id))
        viewModelScope.launch {
            val app = getApplication<Application>()
            val name = PadSamples.nameFrom(displayName(app, uri))
            val pcm = readOrNull { AudioDecoder.decode(app, uri) }
            if (pcm == null || PadSamples.isSilent(pcm)) {
                if (_trackSoundBusy.value != BUSY_TRACK_SOUND) _trackSoundBusy.value = tr("Ce fichier n'a pas pu être lu.")
                return@launch
            }
            AppLog.add("Son au clavier importé « $name » : ${"%.1f".format(pcm.seconds)} s")
            soundOnKeys(pcm.withoutTail(), name, null, id, life)
        }
    }

    /** A change to the selected track's sampled sound (slider drags merge into one undo step per [key]). */
    fun editSampled(key: String?, transform: (SampledPatch) -> SampledPatch) {
        if (refusedFrozen(track)) return
        editTrack(key?.let { "sampled-$it-$track" }) { it.copy(sampled = transform(it.sampled)) }
        pushSampled()
    }

    fun dismissTrackSoundMessage() {
        if (_trackSoundBusy.value != BUSY_TRACK_SOUND) _trackSoundBusy.value = null
    }

    // --- Plaits (Mutable Instruments) voice for the instrument tracks -------------------------

    private fun pushPlaits(p: Project = project.value, id: Int = track) = pushPlaitsSound(p.track(id))

    /** [t]'s Plaits settings and its source to engine sound [t.id]. */
    private fun pushPlaitsSound(t: InstrumentTrack) {
        if (!NativeEngine.isAvailable) return
        t.plaits.engineValues().forEachIndexed { i, v -> NativeEngine.setPlaitsParam(i, v, t.id) }
        NativeEngine.setSynthEngine(t.engine, t.id)
    }

    /** 0 = subtractive synth, 1 = Plaits, 2 = the sampled sound, 4 = the 808; leaves any General MIDI instrument. */
    fun selectSynthEngine(engine: Int) {
        if (refusedFrozen(track)) return
        editTrack { it.copy(engine = engine, instrument = null) }
        pushInstrument()
        pushSampled()
        pushMulti()
        pushPlaits()
        releaseUnusedFonts()
        freeMulti()
    }

    // --- Multizone instruments (phase 38: pianos, strings, brass, woodwinds, harp) and the 808 track ----

    /** Instruments in the engine's memory, by pack (shared by every track and export that plays them). */
    private val multiBanks = HashMap<String, com.pocketstudio.app.instruments.MultiBank>()
    private val loadingMulti = HashSet<String>()
    /** What each track's multizone instrument is in the live engine (and its gain): only changes are sent. */
    private val liveMulti = HashMap<Int, Pair<com.pocketstudio.app.instruments.MultiBank?, Float>>()

    private val _multiLoading = MutableStateFlow<Set<String>>(emptySet())
    /** The instruments being read into memory (« Préparation du piano… »). */
    val multiLoading: StateFlow<Set<String>> = _multiLoading.asStateFlow()

    /** Track [id]'s multizone instrument and 808 settings to the engine (a track whose instrument is not loaded yet plays its synth). */
    private fun pushMulti(p: Project = project.value, id: Int = track) = pushMultiSound(p.track(id))

    /** [t]'s multizone instrument and 808 settings to engine sound [t.id] (a track's own, or a layer's). */
    private fun pushMultiSound(t: InstrumentTrack) {
        if (!NativeEngine.isAvailable) return
        if (t.engine == InstrumentTrack.ENGINE_808) {
            com.pocketstudio.model.PadVoice.TRACK_808_PARAMS.forEach { param ->
                NativeEngine.setTrack808Param(t.id, param, t.voice808.param(param) ?: com.pocketstudio.model.PadVoice.track808Default(param))
            }
        }
        val bank = if (t.engine == InstrumentTrack.ENGINE_MULTI) t.multi.pack?.let { multiBanks[it] } else null
        val live = !NativeEngine.isCapturing
        if (live) {
            val had = liveMulti[t.id]
            if (had != null && had.first === bank && had.second == t.multi.gain) return
        }
        // None (or not loaded yet): its zones let go, the synth plays (and an instrument a project
        // before this one left on the track never sounds here).
        if (bank != null) bank.push(t.id, t.multi.gain)
        else if (!live || liveMulti[t.id]?.first != null || t.id !in liveMulti) {
            com.pocketstudio.app.instruments.MultiBank.clear(t.id)
            if (live) collectEngineGarbageSoon()
        }
        if (live) liveMulti[t.id] = bank to t.multi.gain
    }

    private var garbageJob: kotlinx.coroutines.Job? = null

    /**
     * An instrument's zones were let go: their memory (up to 100 MB) is freed once the audio thread
     * has dropped them, and again once the notes still ringing on them are over (10 s of release at most).
     */
    private fun collectEngineGarbageSoon() {
        if (!NativeEngine.isNative) return
        garbageJob?.cancel()
        garbageJob = viewModelScope.launch {
            kotlinx.coroutines.delay(500)
            NativeEngine.collectGarbage()
            kotlinx.coroutines.delay(10_500)
            NativeEngine.collectGarbage()
        }
    }

    /** The memory the instruments being read will take, by pack: counted against the budget at once. */
    private val reservedMulti = HashMap<String, Long>()

    /** Tests: how an installed instrument's manifest and zones are read (the phone's files by default). */
    @androidx.annotation.VisibleForTesting
    internal var multiManifest: (Application, String) -> com.pocketstudio.model.PackManifest? = { app, pack -> com.pocketstudio.app.instruments.MultiBank.manifest(app, pack) }
    @androidx.annotation.VisibleForTesting
    internal var multiLoader: (Application, String) -> com.pocketstudio.app.instruments.MultiBank = { app, pack -> com.pocketstudio.app.instruments.MultiBank.load(app, pack) }

    /** Reads into memory the instruments the tracks play that are on the phone but not loaded yet ([only] these, when given). */
    private fun loadMultiBanks(only: Set<String>? = null) {
        val app = getApplication<Application>()
        project.value.multiPacks.filter { it !in multiBanks && it !in loadingMulti && (only == null || it in only) }.forEach { pack ->
            loadingMulti += pack
            _multiLoading.value = loadingMulti.toSet()
            viewModelScope.launch {
                var waits = false
                var held = false
                try {
                    val (manifest, onPhone) = withContext(Dispatchers.IO) {
                        val m = multiManifest(app, pack)
                        m to (m == null && com.pocketstudio.model.PackManifest.safeName(pack) &&
                            File(File(com.pocketstudio.app.library.PackStore.dir(app), pack), "pack.json").exists())
                    }
                    if (onPhone) project.value.allTrackSounds.firstOrNull { it.engine == InstrumentTrack.ENGINE_MULTI && it.multi.pack == pack }
                        ?.let { sayUnreadMulti(pack, it.multi.name ?: pack) }
                    val bytes = manifest?.instrument?.memoryBytes ?: 0L
                    // The ones being read count too: two instruments opened together never pass the budget.
                    val used = multiBanks.values.sumOf { it.instrument.memoryBytes } + reservedMulti.values.sum()
                    val bank = when {
                        manifest?.instrument == null -> null  // not downloaded here: the track plays its synth sound
                        // C18-rythme-309: one being read that nothing plays any more is about to leave its room: wait for it.
                        used + bytes > com.pocketstudio.app.instruments.MultiBank.BUDGET_BYTES &&
                            used + bytes - reservedMulti.filterKeys { it !in neededMulti() }.values.sum() <= com.pocketstudio.app.instruments.MultiBank.BUDGET_BYTES -> {
                            waits = true
                            null
                        }
                        used + bytes > com.pocketstudio.app.instruments.MultiBank.BUDGET_BYTES -> {
                            waits = true  // one being read may still leave its room: its track changed, or it cannot be read
                            if (fullMulti.add(pack)) _notice.value = tr("Trop d'instruments à la fois : « %s » joue son son de synthé. Retire un instrument d'une autre piste.", manifest?.name ?: pack)
                            null
                        }
                        else -> {
                            reservedMulti[pack] = bytes
                            held = true
                            try {
                                // Read to the end even when the screen closes meanwhile, then freed (never left in the engine's memory).
                                finishOrRelease(Dispatchers.IO, com.pocketstudio.app.instruments.MultiBank::close) {
                                    runCatching { multiLoader(app, pack) }.onFailure { AppLog.add("Instrument $pack : échec (${it.message})") }.getOrNull()
                                }.also { if (it == null && pack in project.value.multiPacks) sayUnreadMulti(pack, manifest.name) }
                            } finally {
                                reservedMulti.remove(pack)
                            }
                        }
                    }
                    if (bank == null) return@launch
                    // Not needed any more (the track changed meanwhile), or already there.
                    // (An export asked with it still waits for it: C18-rythme-465.)
                    if (pack !in neededMulti() || multiBanks.containsKey(pack)) {
                        bank.close()
                        return@launch
                    }
                    multiBanks[pack] = bank
                    unreadMulti -= pack
                    fullMulti -= pack
                    AppLog.add("Instrument « ${manifest?.name} » : ${bank.zones.size} zones, ${bank.instrument.memoryBytes / 1_000_000} Mo")
                    project.value.instrumentTracks.filter { it.engine == InstrumentTrack.ENGINE_MULTI && it.multi.pack == pack }.forEach { pushMulti(id = it.id) }
                    // G1b: and the layers playing it (until now on their synth stand-in, live).
                    project.value.instrumentTracks.forEach { t ->
                        t.layers.forEachIndexed { k, l ->
                            if (l.sound.engine == InstrumentTrack.ENGINE_MULTI && l.sound.multi.pack == pack) {
                                pushMultiSound(l.sound.asTrack(NativeEngine.layerSound(t.id, k)))
                            }
                        }
                    }
                } finally {
                    loadingMulti -= pack
                    _multiLoading.value = loadingMulti.toSet()
                    if (waits) waitingMulti += pack
                    else if (held && waitingMulti.isNotEmpty()) {  // only one that held room can have left some
                        val again = waitingMulti.toSet()
                        waitingMulti.clear()
                        loadMultiBanks(again)  // these alone: one that cannot be read is not read over and over
                    }
                }
            }
        }
    }

    /** The instruments without room so far: each read that ends gives them another try (main thread). */
    private val waitingMulti = HashSet<String>()

    /** The instruments said to have no room, so that each is said once until it plays or is chosen again (main thread). */
    private val fullMulti = HashSet<String>()

    /** The instruments said unreadable, so that each is said once, not at every ↶ (main thread). */
    private val unreadMulti = HashSet<String>()

    /** C18-rythme-134: [pack] is on the phone but could not be read. */
    private fun sayUnreadMulti(pack: String, name: String) {
        if (unreadMulti.add(pack)) _notice.value =
            tr("« %s » n'a pas pu être lu : sa piste joue un son de synthé. Choisis-le à nouveau, ou supprime son pack dans la bibliothèque et retélécharge-le.", com.pocketstudio.model.DefaultNames.shown(name))
    }

    /** The instruments the tracks play, those an export under way was asked with (C18-rythme-465), and the user's own during a tutorial's demo. */
    private fun neededMulti(): Set<String> =
        project.value.multiPacks + exportHold?.project?.multiPacks.orEmpty() + tutoDemoBefore?.multiPacks.orEmpty()

    /** A track left its instrument: when that made room, the instrument refused until now gets it (C18-rythme-104). */
    private fun freeMulti() {
        if (releaseUnusedMulti()) loadMultiBanks()
    }

    /** Instruments were downloaded or deleted: the tracks waiting for theirs get them. */
    fun instrumentsChanged() {
        unreadMulti.clear()
        releaseUnusedMulti()
        loadMultiBanks()
    }

    /** Lets go of the instruments no track plays any more (the engine keeps its own references while they ring); true when one left. */
    private fun releaseUnusedMulti(): Boolean {
        val used = neededMulti()
        unreadMulti.retainAll(used)
        fullMulti.retainAll(used)
        val gone = multiBanks.keys.filter { it !in used }
        gone.forEach { pack ->
            val bank = multiBanks.remove(pack) ?: return@forEach
            emptyZones(bank)
            bank.close()
        }
        return gone.isNotEmpty()
    }

    /** The live engine lets go of [bank]'s zones wherever a track that left it (deleted, on another sound) still holds them: its memory is free. */
    private fun emptyZones(bank: com.pocketstudio.app.instruments.MultiBank) {
        if (!NativeEngine.isAvailable || NativeEngine.isCapturing) return
        val held = liveMulti.filterValues { it.first === bank }
        held.forEach { (id, was) ->
            com.pocketstudio.app.instruments.MultiBank.clear(id)
            liveMulti[id] = null to was.second
        }
        if (held.isNotEmpty()) collectEngineGarbageSoon()
    }

    /**
     * Track [id] plays the downloaded multizone instrument [pack] (its synth sound becomes the
     * instrument's fallback, heard while it loads and on a phone without it). One undo step.
     */
    fun useMultiInstrument(pack: String, name: String, fallback: String, id: Int = track) {
        if (!hasTrack(id) || refusedFrozen(id)) return
        editTrack(id = id) {
            it.copy(
                name = followingName(it, name),
                engine = InstrumentTrack.ENGINE_MULTI, instrument = null,
                multi = com.pocketstudio.model.MultiPatch(pack, name),
                synth = com.pocketstudio.model.MultiInstruments.fallbackSynth(fallback),
            )
        }
        pushInstrument()
        pushSynth(project.value.track(id).synth, id)
        pushMulti(id = id)
        pushPlaits(id = id)
        releaseUnusedFonts()
        releaseUnusedMulti()
        unreadMulti -= pack  // asked for again: said again when it still cannot be read, or has no room
        fullMulti -= pack
        loadMultiBanks()
        AppLog.add("Piste ${id + 1} : instrument « $name »")
        saidDone(tr("Nouveau son : %s", com.pocketstudio.model.DefaultNames.shown(name)))
    }

    /** Track [id] plays the 808 (glide on). One undo step. */
    fun use808(id: Int = track) {
        if (!hasTrack(id) || refusedFrozen(id)) return
        editTrack(id = id) {
            it.copy(
                name = followingName(it, com.pocketstudio.model.TrackKind.Bass808.trackName),
                engine = InstrumentTrack.ENGINE_808, instrument = null,
                voice808 = it.voice808.with(com.pocketstudio.model.PadVoice.GLIDE, it.voice808.param(com.pocketstudio.model.PadVoice.GLIDE) ?: com.pocketstudio.model.NewTracks.GLIDE_808),
            )
        }
        pushInstrument()
        pushMulti(id = id)
        pushPlaits(id = id)
        releaseUnusedFonts()
        freeMulti()
    }

    fun setPlaitsModel(model: Int) {
        if (refusedFrozen(track)) return
        editTrack { it.copy(plaits = if (model == it.plaits.model) it.plaits else it.plaits.copy(model = model, gain = PlaitsPatch().gain)) }  // the gain levelled the sound left (C18-rythme-354)
        if (hasTrack(track)) tunedPlaits.tuned(track, project.value.track(track).plaits, "plaits-model")
        pushPlaits()
        if (NativeEngine.isAvailable && !_transport.value.playing) {
            viewModelScope.launch {
                kotlinx.coroutines.delay(30)
                previewNote(60)  // hear the new model right away
            }
        }
    }

    fun setPlaitsParam(param: Int, value: Float) {
        if (refusedFrozen(track)) return
        editTrack("plaits-$param-$track") { it.copy(plaits = it.plaits.with(param, value)) }
        if (hasTrack(track)) tunedPlaits.tuned(track, project.value.track(track).plaits, "plaits-$param")
        if (NativeEngine.isAvailable) NativeEngine.setPlaitsParam(param, value.coerceIn(0f, 1f), track)
    }

    private fun pushDrumPattern(drums: DrumPattern) {
        if (waitsFor(LiveSlots.DRUMS)) return  // another scene plays: this one goes to the engine on its turn
        NativeEngine.setPatternSteps(drums.steps)
        drums.lanes.forEachIndexed { lane, l ->
            for (step in 0 until drums.engineReach) pushHit(lane, step, l.hits[step], loopOf(drums, lane))
            NativeEngine.setDrumLaneSteps(lane, l.length)
        }
    }

    // --- Scenes and song ------------------------------------------------------------------------

    private val _sessionUi = MutableStateFlow(SessionUi())
    val sessionUi: StateFlow<SessionUi> = _sessionUi.asStateFlow()
    private var swapsSeen = 0
    private var swapWatch: kotlinx.coroutines.Job? = null

    /** The song part still playing after it was taken out of the song (see [SessionUi.removed]). */
    private val removedPlaying: SongPart? get() = _sessionUi.value.removed

    /** The song [removedPlaying] was last in, and its place there: Annuler gives both back. */
    private var removedFrom: Pair<List<SongPart>, Int>? = null

    private val _loopPart = MutableStateFlow(project.value.loopPart)
    /**
     * « ⟳ Partie »: ▶ loops the part being edited (the scene shown) rather than playing the song.
     * Off: once there is a song, ▶ plays it on every tab, from [playFrom]. Kept with the project.
     */
    val loopPart: StateFlow<Boolean> = _loopPart.asStateFlow()

    /**
     * Turns « ⟳ Partie » on or off (kept with the project, no undo step). While the music plays it
     * takes effect at once: the song part playing goes on as a loop (staying on another scene: that
     * one takes over at the next bar), or the song takes over at the next bar from the part of the
     * scene heard.
     */
    fun setLoopPart(on: Boolean) {
        if (_loopPart.value == on) return
        if (heldByVoiceTake()) return
        _loopPart.value = on
        if (!on) _loopArmedBySelf.value = false
        keepListenChoice()
        val rowLooped = !on && partLoopRow >= 0
        if (!on) partLoopRow = -1
        if (!NativeEngine.isAvailable || !_transport.value.playing) return
        // CS-9: the song row looped goes on, the song follows it at the row's end.
        if (rowLooped && songPlaying()) {
            stageSongPart()
            return
        }
        val song = project.value.song
        // CS-9: the song row playing is the part shown and lasts longer than its scene: that row loops, whole.
        val rowNow = _sessionUi.value.songIndex
        if (on && songPlaying() && _sessionUi.value.removed == null && rowNow in song.indices && song[rowNow].scene == project.value.scene &&
            project.value.partSteps(song[rowNow]) > project.value.sceneSteps(project.value.scene)
        ) {
            partLoopRow = rowNow
            _sessionUi.value = _sessionUi.value.copy(queued = -1)
            stageSongPart()
        } else if (on && songPlaying()) {
            endSongFollow()
        } else if (!on && song.isNotEmpty() && _sessionUi.value.songIndex < 0) {
            val heard = heardScene ?: project.value.scene
            playSongPart(song.indexOfFirst { it.scene == heard }.takeIf { it >= 0 } ?: playFromNow())
        }
    }

    private val _loopArmedBySelf = MutableStateFlow(false)
    /**
     * « ⟳ Partie » went on by itself: a grid, a pad or a note of the part shown was touched while
     * the song played (or another part was picked), so that part loops under the fingers instead
     * of the screens following the song. The editors say so above their grids. Off again when
     * « ⟳ Partie » goes off or the music stops.
     */
    val loopArmedBySelf: StateFlow<Boolean> = _loopArmedBySelf.asStateFlow()

    /** The project as last seen by [loopOnEdit]. */
    private var lastEdited: Project = project.value
    /** Chords are being tried or taken back: the notes move, nobody touched them ([asChordTry]). */
    private var chordsMoving = false

    /**
     * Editing must not move under the finger: the song plays, the screens follow it, and the
     * part shown just changed in content (a hit, a note, an acid step), so « ⟳ Partie » goes on
     * for that part (it loops from the next bar, the edits are heard at once). Not during a take.
     */
    private fun loopOnEdit(now: Project) {
        val before = lastEdited
        lastEdited = now
        if (before === now || chordsMoving || _loopPart.value || !_followSong.value || !songPlaying()) return
        if (_recording.value || _audioRecording.value != null || _take.value.running) return
        // C18-rythme-389: a stroke on a « Par partie » curve is such an edit; a knob's gesture being recorded is not.
        if (!editedShownScene(before, now, curves = !gestureOn)) return
        _loopArmedBySelf.value = true
        setLoopPart(true)
    }

    private val _playFrom = MutableStateFlow(0)
    /**
     * Where ▶ starts the song (a part): where it was stopped, the part chosen to play from or the
     * part of the scene picked to edit; back to the start once the song played to its end.
     */
    val playFrom: StateFlow<Int> = _playFrom.asStateFlow()

    /**
     * Tour 7, lot 4, D1 (U28): [playFrom] was only moved by picking a scene to edit ([selectScene]), not chosen
     * (« Jouer depuis… ») nor where the song stopped. « ▶ le morceau » then plays the song from its first bar.
     */
    private var playFromByEditing = false

    /**
     * Lot RESTES, R1 (C11): the part last chosen in « Jouer depuis… » (-1: none). « ▶ le morceau » starts there, else
     * from bar 1; where the song stopped or a part looped is not a choice. L26 (LOT-RESTES-1): it is the part, not the
     * place: a part removed or moved before it, an Annuler, keep it; the chosen part removed: bar 1 again.
     */
    private var playFromChosen: Int
        get() = chosenPartIn(project.value.song) ?: -1
        set(value) {
            chosenPartFor.clear()
            chosenPartLast = null
            if (value >= 0) recordChosenPart(project.value.song, value)
        }

    /** The chosen part's place for each version of the song it was followed through (null: none). */
    private val chosenPartFor = object : LinkedHashMap<List<SongPart>, Int?>() {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<List<SongPart>, Int?>?) = size > 256
    }
    private var chosenPartLast: List<SongPart>? = null

    private fun recordChosenPart(song: List<SongPart>, k: Int?) {
        chosenPartFor[song] = k
        chosenPartLast = song
    }

    /**
     * The chosen part's place in [song] (null: none). A known version: its place. Otherwise, from the last one known:
     * the same part at the same place, else the one place holding that same part, else (changed in place, as many
     * parts) the same place, else none.
     */
    private fun chosenPartIn(song: List<SongPart>): Int? {
        if (chosenPartFor.containsKey(song)) return chosenPartFor[song]?.takeIf { it in song.indices }
        val last = chosenPartLast ?: return null
        val k = chosenPartFor[last]?.takeIf { it in last.indices } ?: return null
        val part = last[k]
        val place = when {
            song.getOrNull(k) == part -> k
            song.count { it == part } == 1 -> song.indexOf(part)
            song.size == last.size -> k
            else -> null
        }
        recordChosenPart(song, place)
        return place
    }

    /** A song edit ([before] → the song now, [map]: a place in [before] to its place now): the chosen part follows. */
    private fun followChosenPart(before: List<SongPart>, map: (Int) -> Int?) {
        val k = chosenPartIn(before) ?: return
        recordChosenPart(project.value.song, map(k)?.takeIf { it in project.value.song.indices })
    }

    /** [playFrom] if it is still a part of the song (parts removed since: the start). */
    private fun playFromNow(): Int = _playFrom.value.takeIf { it in project.value.song.indices } ?: 0

    /** Tests: what ▶ started ("song <part>" or "part <scene>"), engine or not. */
    internal var playStartsForTest: MutableList<String>? = null

    private val _playBar = MutableStateFlow(-1)
    /**
     * The bar playing (from 0): of the song while it plays, else of the scene's loop; -1 stopped.
     * Changes once a bar at most; up to date while a screen polls it ([pollPosition]).
     */
    val playBar: StateFlow<Int> = _playBar.asStateFlow()

    /** Keeps [playBar] up to date a few times a second, while the caller runs (a screen showing it). */
    suspend fun pollPosition() {
        if (!NativeEngine.isAvailable) return
        while (true) {
            _playBar.value = barNow()
            awaitMovingStep(every = 4)
        }
    }

    private fun barNow(): Int {
        if (!_transport.value.playing) return -1
        val p = project.value
        val spb = p.stepsPerBar.coerceAtLeast(1)
        if (_sessionUi.value.songIndex >= 0) return NativeEngine.songStep().let { if (it < 0) -1 else it / spb }
        val steps = NativeEngine.absoluteStep()
        if (steps < 0) return -1
        // Tour 6, P6: the bar in what is heard, the scene's audio bricks included ([heardSceneSteps]).
        return steps % p.heardSceneSteps(heardScene ?: p.scene).coerceAtLeast(1) / spb
    }

    /**
     * « Lancer à » and the Live page's effect settings are not undo steps: Annuler / Rétablir of
     * something else keep them as they were ([before]: the project before the step).
     */
    private fun keepLiveSettings(before: Project) {
        val p = project.value
        if (p.liveQuantum == before.liveQuantum && p.liveQuantumFine == before.liveQuantumFine && p.liveFx == before.liveFx) return
        session.editQuietly { it.copy(liveQuantum = before.liveQuantum, liveQuantumFine = before.liveQuantumFine, liveFx = before.liveFx) }
        pushLiveFxSettings(project.value)
    }

    /** The project keeps « ⟳ Partie » as set (also after Annuler / Rétablir, which do not change it). */
    private fun keepListenChoice() {
        val loop = _loopPart.value
        if (project.value.loopPart != loop) session.editQuietly { it.copy(loopPart = loop) }
    }

    /** True when ▶ plays the song: there is one, and « ⟳ Partie » is off. */
    val listensToSong: Boolean get() = project.value.song.isNotEmpty() && !_loopPart.value

    private val _followSong = MutableStateFlow(true)
    /** While the song plays: the screens follow the part playing (true) or stay on the scene picked (false). */
    val followSong: StateFlow<Boolean> = _followSong.asStateFlow()

    /** DIALOG-35: « Suivre » turned off by a new empty part, on again when ▶ stops (Simple mode has no switch for it). */
    private var followOffForNewPart = false

    fun setFollowSong(follow: Boolean) {
        followOffForNewPart = false
        _followSong.value = follow
        // Following again: the screens jump to what plays now.
        val heard = heardScene
        if (follow && heard != null && heard != project.value.scene && heard in project.value.allScenes.indices) {
            session.editQuietly { it.switchScene(heard) }
        }
    }

    /** At the song's end: stop (false) or start over (true). One undo step. */
    fun setSongLoops(loops: Boolean) {
        session.edit { it.copy(songLoops = loops) }
        if (songPlaying()) stageSongPart()
    }

    /**
     * The scene the engine plays while the transport runs (null: not tracked, the scene shown).
     * Staying on a scene while the song plays, it differs from the scene shown: edits then wait
     * for that scene's turn (see [editsWait]).
     */
    private var heardScene: Int? = null

    /** True while [pushPart] sends a part on purpose (to the playing or the waiting slot). */
    private var pushingPart = false

    /**
     * The engine plays another scene than the one being edited (the song goes on, the screens
     * stay): pattern edits must not reach the playing slot. They reach the engine when their scene
     * is sent ahead of its turn ([stageSongPart], [restageIfEditingUpcoming]).
     */
    /** The scene the engine plays now (another one than [p]'s while staying on a scene during the song). */
    private fun engineScene(p: Project): Int = if (editsWait) heardScene ?: p.scene else p.scene

    private val editsWait: Boolean get() {
        val heard = heardScene ?: return false
        return !pushingPart && !NativeEngine.isCapturing && _transport.value.playing && heard != project.value.scene
    }

    /** The screens follow the scene the engine swaps in (always, except while staying on a scene during the song). */
    private fun screensFollow(ui: SessionUi): Boolean = _followSong.value || (ui.songIndex < 0 && ui.queued < 0)

    /**
     * Stopped: ▶ then plays the song from where scene [index] first plays in it (the start point the top indicator
     * says), unless the start point already is one of its parts. Tour 10, F105: every way the part shown changes
     * (a touch on it, the tuto's « Montre-moi », a new part), not only a touch on its chip.
     */
    private fun followEditedScene(index: Int) {
        if (_transport.value.playing && NativeEngine.isAvailable) return
        val song = project.value.song
        if (song.getOrNull(playFromNow())?.scene != index) song.indexOfFirst { it.scene == index }.takeIf { it >= 0 }?.let {
            _playFrom.value = it
            playFromByEditing = true
        }
    }

    /** C18-remix-185, -190: while a voice is being sung the song's parts and the music stay where it will be placed: said, true. */
    private fun heldByVoiceTake(): Boolean {
        if (_audioRecording.value == null) return false
        _notice.value = tr("Arrête d'abord l'enregistrement pour toucher aux parties.")
        return true
    }

    /** Another scene picked would change the music (not when it is only shown while the song plays on). */
    private fun pickChangesMusic(): Boolean = _followSong.value || !songPlaying()

    /** Stopped: shows and edits [index]. Playing: [index] takes over at the next bar (or, staying on a scene during the song, is just shown). */
    fun selectScene(index: Int) {
        if (index !in 0 until Scene.MAX) return
        if (_audioRecording.value != null && pickChangesMusic()) {
            if (index != project.value.scene || _sessionUi.value.pending != null) heldByVoiceTake()
            return
        }
        if (!_transport.value.playing || !NativeEngine.isAvailable) {
            followEditedScene(index)
            _sessionUi.value = SessionUi()
            session.edit { it.switchScene(index) }
            syncEngine()
            return
        }
        if (!_followSong.value && songPlaying()) {
            // The song plays on; the screens show [index] (its edits wait for its turn).
            if (index != project.value.scene) session.edit { it.switchScene(index) }
            return
        }
        if (index == project.value.scene && _sessionUi.value.pending == null) return
        // Following the song, the scene picked loops from the next bar: « ⟳ Partie » says so, and
        // the editors say above their grids that it went on by itself.
        if (songPlaying() && !_loopPart.value) {
            _loopPart.value = true
            _loopArmedBySelf.value = true
            keepListenChoice()
        }
        _sessionUi.value = SessionUi(pending = index)
        stageScene(index, 0)
    }

    /** Names scene [index] after a song section ("Refrain"; blank: back to its letter). One undo step. */
    fun renameScene(index: Int, label: String) {
        if (index !in project.value.allScenes.indices) return
        session.edit { it.renameScene(index, label) }
    }

    /** REV-73: whether scene [index] can be taken out (empty, not the only one, nothing names it). */
    fun canRemoveScene(index: Int): Boolean =
        project.value.removeEmptyScene(index) != null && project.value.remix.cells.none { it.scene == index }

    /**
     * REV-73: empty scene [index] taken out, the scenes after it closing up (one undo step). What plays goes
     * on: the scene heard, the one waiting and the song parts follow their scene's new place.
     */
    fun removeEmptyScene(index: Int) {
        if (!canRemoveScene(index)) return
        val liveTake = _take.value.let { it.running || it is com.pocketstudio.app.live.TakeUi.Writing }
        if (_recording.value || _audioRecording.value != null || _takeSaving.value || liveTake) {
            _notice.value = tr("Arrête d'abord l'enregistrement pour supprimer une partie.")
            return
        }
        val map = { s: Int -> if (s > index) s - 1 else s }
        val heard = sceneHeard()?.let(map)
        followSceneMove(map)
        // A Remix passage goes with its scene (REV-216, as for moveScene).
        session.edit(tag = EmptySceneGone(index)) { p ->
            val next = p.removeEmptyScene(index) ?: return@edit p
            next.copy(remix = next.remix.copy(cells = p.remix.cells.map { it.copy(scene = map(it.scene)) }.sortedBy { it.scene }))
        }
        if (heard != null && _sessionUi.value.songIndex >= 0) {
            syncEngine()
            stageSongPart()
        } else {
            followPlaybackAfterHistory(heard)
        }
    }

    /**
     * Scene [from] dragged onto slot [to] (one undo step): moved to an empty slot, or swapped
     * with the scene there, or put in its place ([replace]). What plays goes on: the scene heard,
     * the one waiting and the song parts follow their scene's new place.
     */
    fun moveScene(from: Int, to: Int, replace: Boolean = false) {
        if (from == to || from !in project.value.allScenes.indices || to !in 0 until Scene.MAX) return
        // A take records into its scene's slot (as for Annuler, the take ends first). A Live take
        // names its launches by scene: moved in the middle, it would write the wrong music (REV-114).
        val liveTake = _take.value.let { it.running || it is com.pocketstudio.app.live.TakeUi.Writing }
        if (_recording.value || _audioRecording.value != null || _takeSaving.value || liveTake) {
            _notice.value = tr("Arrête d'abord l'enregistrement pour déplacer une partie.")
            return
        }
        val move = SceneMove(from, to, replace)
        val heard = sceneHeard()?.let(move::forward)
        followSceneMove(move::forward)
        // REV-216: a brick's Remix passage goes with it (the one of a brick replaced goes; Annuler brings it back).
        session.edit(tag = move) { p ->
            val cells = p.remix.cells.filter { !(replace && it.scene == to) }.map { it.copy(scene = move.forward(it.scene)) }
            p.moveScene(from, to, replace).let { it.copy(remix = it.remix.copy(cells = cells.sortedBy { c -> c.scene })) }
        }
        // The engine gets the scenes as they are now, and the waiting one is sent again (the song
        // keeps its order and the part chosen to come next; outside the song, as after Annuler).
        if (heard != null && _sessionUi.value.songIndex >= 0) {
            syncEngine()
            stageSongPart()
        } else {
            followPlaybackAfterHistory(heard)
        }
    }

    /**
     * True (and the warning shown) when [next] has more long effects of a pool (echoes, reverbs,
     * tape stops) than the engine holds and more than now: the edit must not happen, or the last
     * one would stay silent with nothing said.
     */
    private fun longFxRefused(next: Project): Boolean {
        val over = next.mixer.longFxOverLimit(project.value.mixer) ?: return false
        _notice.value = longFxLimitNotice(over)
        return true
    }

    /** After a project opens, or Annuler/Rétablir: more long effects than the engine holds are said, not left silent. */
    private fun warnLongFxOverLimit(before: Project? = null) {
        project.value.mixer.longFxOverLimit(before?.mixer)?.let { _notice.value = longFxLimitNotice(it) }
    }

    /** What plays and waits follows a scene move (done, undone or redone): [map] gives each scene's new place. */
    private fun followSceneMove(map: (Int) -> Int) {
        heardScene = heardScene?.let(map)
        val ui = _sessionUi.value
        _sessionUi.value = ui.copy(pending = ui.pending?.let(map), removed = ui.removed?.let { it.copy(scene = map(it.scene)) })
    }

    /** Shows a new, empty scene (the first free slot), to start something else. */
    fun newScene() {
        val target = project.value.firstEmptyScene()
        if (target == null) {
            _notice.value = tr("Les %d parties sont déjà prises : vide-en une pour recommencer.", Scene.MAX)
            return
        }
        selectScene(target)
    }

    /** Empties the scene shown (one undo step): its notes and hits go, its sounds stay. */
    fun clearScene() {
        session.edit { it.clearCurrentScene() }
        syncEngine()
    }

    /** Copies the current scene to the first empty slot and shows it (one undo step): the usual way to make a variation. */
    fun duplicateScene() {
        if (pickChangesMusic() && heldByVoiceTake()) return
        // Relecture tour 1, M5: never onto a scene holding an audio take or played by the song.
        val target = project.value.firstEmptyScene()
        if (target == null) {
            _notice.value = tr("Les %d parties sont déjà prises : plus de place pour une copie.", Scene.MAX)
            return
        }
        if (!_transport.value.playing || !NativeEngine.isAvailable || (!_followSong.value && songPlaying())) {
            if (!_transport.value.playing || !NativeEngine.isAvailable) _sessionUi.value = SessionUi()
            session.edit { it.copySceneTo(target).switchScene(target) }
            syncEngine()
            return
        }
        // Playing: the copy takes over at the next bar, and the screens follow it then (no second step).
        session.edit { it.copySceneTo(target) }
        selectScene(target)
    }

    /** Time signature [beats]/4: the drum loop keeps its number of bars (up to 64 steps). */
    fun setBeatsPerBar(beats: Int) {
        session.edit { it.withBeatsPerBar(beats) }
        syncEngine()
        // C18-rythme-140: what waits for its turn was sent, and its swap armed, in the old metre.
        if (NativeEngine.isAvailable && _transport.value.playing) restageWaiting(_sessionUi.value)
    }

    /** The timeline's long press: track [key] plays scene [scene] in song part [index] (one undo step). */
    fun setPartScene(index: Int, key: String, scene: Int) {
        val before = project.value
        session.edit { it.withPartScene(index, key, scene) }
        if (project.value == before) return
        val ui = _sessionUi.value
        val song = project.value.song
        if (!NativeEngine.isAvailable || !_transport.value.playing || ui.songIndex < 0 || song.isEmpty()) return
        // The part on now waits for its next turn (its tracks carry on); the next one is sent again.
        stageSongPart()
    }

    /** The timeline: track [key] plays or stays silent in song part [index]. */
    fun togglePartTrack(index: Int, key: String) {
        val before = project.value
        session.edit { it.togglePartTrack(index, key).sanitized() }
        // T17-38: a touch on the song's drawing turns a track off without a sound to tell it: said, with « Annuler ».
        project.value.song.getOrNull(index)?.takeIf { project.value.song != before.song }?.let { part ->
            val name = if (key == SongPart.REMIX) project.value.remix.name.ifBlank { tr("Remix") } else liveColumnName(project.value, key)
            val where = project.value.sceneTitle(part.scene)
            saidDone(if (part.plays(key)) tr("« %1\$s » rejoue dans « %2\$s ».", name, where) else tr("« %1\$s » ne joue plus dans « %2\$s ».", name, where))
        }
        // Playing the song: the part on now changes at once, the next one is sent again.
        val ui = _sessionUi.value
        val song = project.value.song
        if (!NativeEngine.isAvailable || !_transport.value.playing || ui.songIndex < 0 || song.isEmpty()) return
        if (ui.songIndex == index && removedPlaying == null) {
            // C18-rythme-469: the grid too, so that what is added next goes to a track on, not to one off.
            val now = underWay(song[index])
            _liveGrid.value = gridOfPart(now, now.scene, liveTransportStep(), slotStatesNow())
            pushPart(project.value, now.scene, now)
        }
        stageSongPart()
    }

    /** Scene [scene] added at the end of the song (before its « Fin », which stays last: tour 11, G4). */
    fun addSongPart(scene: Int) = insertSongPart(project.value.songEndPlace(), scene)

    /**
     * Audit ultra round 1, n° 24 (seat B b: « seulement A », no way to a part B in the Mode simple): a new part at
     * place [at] of the song (null: at its end), on a scene of its own: a copy of the scene shown ([copy], the usual
     * way to a variation) or an empty one, which the screens then show to change it. One undo step.
     */
    fun newSongPart(copy: Boolean, at: Int? = null) {
        if (heldByVoiceTake()) return
        val p = project.value
        if (p.song.size >= SongPart.MAX_PARTS) {
            _notice.value = tr("Le morceau a déjà %d parties : retires-en une pour en ajouter une autre.", SongPart.MAX_PARTS)
            return
        }
        // Relecture tour 1, M5: a copy too goes on a scene really free (no audio take, not in the song).
        val target = p.firstEmptyScene()
        if (target == null) {
            _notice.value = tr("Les %d parties sont déjà prises : vide-en une pour recommencer.", Scene.MAX)
            return
        }
        // Lot 6, U28 (seat F a #8): no song yet, the part shown loops alone: it becomes the song's first part, the new
        // one comes after it (B alone, then « + A » after it, was the song the other way round). An empty part stays out.
        val first = p.scene.takeIf { p.song.isEmpty() && p.allScenes.getOrNull(it)?.isEmpty == false }
        val place = if (first != null) 1 else (at ?: p.songEndPlace()).coerceIn(0, p.song.size)
        val following = songPlaying()
        val newPart: (Int) -> Int? = { k -> songIndexAfterInsert(k, place) }
        // The new scene made (a copy, or an empty one) and placed in the song while it is the one shown (an empty scene
        // at the end that nothing uses yet is dropped by any other step), then the scene shown before.
        // Lot COQUILLE-5, DIALOG-35: an empty part gets a section name of its own (never a slot's old one, nor the
        // bare letter), so the part list and the timeline read « C · Pont » and not two « Refrain ».
        val name = if (copy) null else freshPartName(p, target)
        fun made(q: Project): Project = (if (copy) q.copySceneTo(target) else q)
            .let { r -> if (first != null) r.insertSongPart(0, first) else r }
            .switchScene(target).insertSongPart(place, target)
            .let { r -> if (name != null) r.renameScene(target, name) else r }
            .switchScene(q.scene)
        val songOn = !copy && songPlaying()
        if (!_transport.value.playing || !NativeEngine.isAvailable || songOn) {
            if (!_transport.value.playing || !NativeEngine.isAvailable) _sessionUi.value = SessionUi()
            session.edit { made(it).switchScene(target) }
            followExportPart(p.song, map = newPart)
            // DIALOG-35: the song plays on and the editor goes onto the new part at once (no wait for the next bar,
            // « ⟳ Partie » stays off): the screens stay on it until « Suivre » is on again.
            if (songOn && following && _followSong.value) {
                followSongEdit { i, explicit -> songIndexAfterInsert(i, place, explicit) }
                _followSong.value = false
                followOffForNewPart = true
            }
            followEditedScene(target)
            syncEngine()
            return
        }
        // Playing: the song plays on (a part placed before the one on now moves it on); the screens show the new part at the next bar.
        // The screens left on their part (« Suivre » off) show it now: in the same step, or the first ↶ would only leave it.
        val showNow = following && !_followSong.value
        session.edit { q -> made(q).let { if (showNow) it.switchScene(target) else it } }
        followExportPart(p.song, map = newPart)
        if (following) followSongEdit { i, explicit -> songIndexAfterInsert(i, place, explicit) }
        selectScene(target)
    }

    /**
     * DIALOG-35: the name a new empty part [target] takes: the first usual section no other part is called yet
     * (« Couplet », « Refrain », « Pont »…), else the next « Couplet N ». Saved in French, shown translated.
     */
    private fun freshPartName(p: Project, target: Int): String {
        val taken = p.allScenes.indices.filter { it != target }.mapTo(HashSet()) { p.allScenes[it].label }
        val usual = listOf("Couplet", "Refrain", "Pont", "Break", "Drop", "Montée", "Groove", "Pré-refrain", "Post-refrain", "Intro")
        return usual.firstOrNull { it !in taken } ?: generateSequence(2) { it + 1 }.map { "Couplet $it" }.first { it !in taken }
    }

    /** Scene [scene] played once at place [at] of the song (one undo step). */
    fun insertSongPart(at: Int, scene: Int) {
        if (heldByVoiceTake()) return
        if (project.value.song.size >= SongPart.MAX_PARTS) {
            _notice.value = tr("Le morceau a déjà %d parties : retires-en une pour en ajouter une autre.", SongPart.MAX_PARTS)
            return
        }
        val place = at.coerceIn(0, project.value.song.size)
        val following = songPlaying()
        val before = project.value.song
        session.edit { it.insertSongPart(place, scene) }
        if (project.value.song == before) return  // refused (a scene no longer there): nothing moved
        followExportPart(before) { k -> songIndexAfterInsert(k, place) }
        // Playing: the part on now keeps playing; one inserted right after it comes next.
        if (following) followSongEdit { i, explicit -> songIndexAfterInsert(i, place, explicit) }
    }

    private val _done = MutableStateFlow<String?>(null)
    /** « Fait : … » after an intention (the part sheet, a kit): said with « Annuler » beside it; null: nothing. */
    val done: StateFlow<String?> = _done.asStateFlow()

    fun dismissDone() {
        _done.value = null
    }

    /** « Annuler » beside « Fait : … »: the intention undone (it was one step). */
    fun undoDone() {
        _done.value = null
        undo()
    }

    /**
     * The part sheet: [intent] on song part [index], one undo step. What plays follows as after
     * Annuler (the part on now and the next one sent again). Nothing changed (no room for a
     * scene, a part or a curve): said why. « Toutes les 3 » shows the shared scene to edit it.
     */
    fun partIntent(index: Int, intent: com.pocketstudio.app.session.PartIntent) {
        val p = project.value
        val part = p.song.getOrNull(index) ?: return
        if (intent == com.pocketstudio.app.session.PartIntent.EditAll) {
            selectScene(part.scene)
            return
        }
        if (_recording.value || _audioRecording.value != null || _takeSaving.value || performanceTaking) {
            _notice.value = tr("Arrête d'abord l'enregistrement pour transformer une partie.")
            return
        }
        if (intent is com.pocketstudio.app.session.PartIntent.Energy && p.partEnergy(index) == intent.level) return
        val title = p.sceneTitle(part.scene)
        val heard = sceneHeard()
        session.edit { intent.applyTo(it, index) }
        if (project.value == p) {
            _notice.value = intent.refusal()
            return
        }
        if (heard == null) _sessionUi.value = SessionUi()
        followPlaybackAfterHistory(heard, p)
        AppLog.add("Partie ${index + 1} : $intent")
        _done.value = intent.doneText(title)
    }

    /** Song part [index] played again right after itself (one undo step). */
    fun duplicateSongPart(index: Int) {
        if (index !in project.value.song.indices) return
        if (heldByVoiceTake()) return
        if (project.value.song.size >= SongPart.MAX_PARTS) {
            _notice.value = tr("Le morceau a déjà %d parties : retires-en une pour en ajouter une autre.", SongPart.MAX_PARTS)
            return
        }
        val following = songPlaying()
        val before = project.value.song
        session.edit { it.duplicateSongPart(index) }
        followExportPart(before) { k -> songIndexAfterInsert(k, index + 1) }
        if (following) followSongEdit { i, explicit -> songIndexAfterInsert(i, index + 1, explicit) }
    }

    /** Song part [from] moved to place [to] (one undo step): up or down the song. */
    fun moveSongPart(from: Int, to: Int) {
        val song = project.value.song
        if (from !in song.indices || to !in song.indices || from == to) return
        if (heldByVoiceTake()) return
        val following = songPlaying()
        session.edit { it.moveSongPart(from, to) }
        followExportPart(song, moved = from) { k -> songIndexAfterMove(k, from, to) }
        if (following) followSongEdit { i, _ -> if (i < song.size) songIndexAfterMove(i, from, to) else i }
    }

    /**
     * Playing the song while it was edited: the part on now and the one chosen to come next keep
     * their place ([map]: an old index to the new one; its flag: an index the user chose, not
     * just "the part that follows"), then the next part is sent again. [now]: the part playing, when
     * the edit already told it.
     */
    private fun followSongEdit(now: Int? = null, map: (Int, Boolean) -> Int) {
        val ui = _sessionUi.value
        val playing = now ?: if (ui.removed == null) map(ui.songIndex, true) else ui.songIndex
        val queued = if (ui.queued < 0) -1 else map(ui.queued, ui.removed == null)
        _sessionUi.value = ui.copy(songIndex = playing.coerceIn(0, (project.value.song.size - 1).coerceAtLeast(0)), queued = queued)
        sendSongPlaces()
    }

    /** The removed part still plays: the places of what follows it are sent when it ends ([sendSongPlaces]). */
    private var placesWait = false

    /**
     * C18-rythme-250, 368, 452, 470: the length or the order of the parts changed. Everything placed from them goes to
     * the engine again: the voices (their place in the song, or their pass of the part), the song's curves, and while
     * the song plays the end of the part on now, what follows it and the song position ([alignSongPosition]).
     */
    private fun sendSongPlaces() {
        lengthsSent = lengthsOf(project.value)
        if (!NativeEngine.isAvailable) return
        placesJob?.cancel()
        // A part taken out of the song plays to its end: the voices moved onto its time would sound over it.
        // While singing, the engine's place is left alone until the next part ([alignSongPosition]): they wait with it.
        placesWait = removedPlaying != null || songPlaying() && _audioRecording.value != null
        if (songPlaying()) stageSongPart()
        if (placesWait || removedPlaying != null) return
        if (!songMarked) { pushPlaces(); return }
        // The voice heard would jump if its place moved before the engine's: sent during the step before the mark, both
        // take effect on the mark's own step (AudioTracks.cpp picks a start up on the next step).
        val swaps = NativeEngine.sceneSwaps()
        placesJob = viewModelScope.launch {
            while (songMarked && _transport.value.playing && NativeEngine.sceneSwaps() == swaps && NativeEngine.transportStep() < songMarkStep - 1) kotlinx.coroutines.delay(5)
            pushPlaces()
        }
    }

    private var placesJob: kotlinx.coroutines.Job? = null

    /** The lengths (scenes, song parts) the engine's places were last sent for. */
    private var lengthsSent: List<List<Int>>? = null

    private fun lengthsOf(p: Project) = listOf(p.allScenes.indices.map(p::sceneSteps), p.song.map(p::partSteps))

    /** C18-rythme-368: whatever made a part longer or shorter while it plays (a take that makes room, « Annuler »...). */
    private fun followLengths() {
        if (lengthsOf(project.value) == lengthsSent) return
        // Posted: this runs inside the edit, before its gesture has said which part plays now ([followSongEdit]).
        viewModelScope.launch(Dispatchers.Main) {
            val lengths = lengthsOf(project.value)
            if (lengths == lengthsSent) return@launch
            if (lengthsSent != null && _transport.value.playing) sendSongPlaces() else lengthsSent = lengths
        }
    }

    private fun pushPlaces() {
        placesWait = false
        val p = project.value
        pushAudio(p)
        p.automation.forEachIndexed { i, lane -> if (lane.mode == AutomationLane.SONG) pushSongCurve(p, i, lane) }
    }

    /** A song position on its way to the engine, not to be left there for another scene or the next ▶ ([dropAloneEnd]). */
    private var songMarked = false
    private var songMarkStep = 0

    /**
     * The engine counts the song position from where the part on now began: a part before it made longer, moved or
     * removed leaves that count behind until the next part. It is put right two steps ahead.
     */
    private fun alignSongPosition() {
        val ui = _sessionUi.value
        val p = project.value
        val part = p.song.getOrNull(ui.songIndex) ?: return
        if (ui.removed != null || !_transport.value.playing || !NativeEngine.isAvailable || _take.value.running || _audioRecording.value != null) return
        fun read() = listOf(NativeEngine.sceneSwaps(), NativeEngine.transportStep(), NativeEngine.absoluteStep(), NativeEngine.songStep())
        // The audio thread writes them one by one: the same twice, or left to the next change.
        val now = read()
        if (now != read() || now[0] != swapsSeen || now.drop(1).any { it < 0 }) return
        val (_, step, local, songStep) = now
        if (partOffset + local + SONG_MARK_AHEAD >= p.partSteps(part)) return  // the next part puts it right
        val place = p.songStepOf(ui.songIndex) + partOffset + local
        if (place == songStep) return
        songMarked = true
        songMarkStep = step + SONG_MARK_AHEAD
        NativeEngine.markSong(songMarkStep, place + SONG_MARK_AHEAD)
    }

    /**
     * R56: « Exporter › Partie N » names a part of the song by its place. The place chosen is kept
     * for each version of the song it was followed through ([exportPartFor]): an edit here maps it
     * ([map]: its place in [before] to the one in the song now, null: the whole song), Annuler and
     * Rétablir bring a known version (and its place) back, a part changed in place (its repeats,
     * its tracks: as many parts as before) keeps it, and any other change of the song (another
     * project, a scene deleted, a part added by an intent) exports the whole song, never another
     * part without a word.
     */
    private fun followExportPart(before: List<SongPart>, moved: Int? = null, places: (Int) -> List<Int>? = { null }, map: (Int) -> Int?) {
        followChosenPart(before, map)
        fun become(k: Int) = places(k) ?: listOfNotNull(map(k))
        followSongPlaces(before, part = { become(it).firstOrNull() }, loop = { loopThrough(it, moved, ::become) })
        if (_export.value.pro.part == null) return
        val k = exportPartIn(before) ?: return  // already the whole song (an unknown version)
        recordExportPart(project.value.song, map(k)?.takeIf { it in project.value.song.indices })
        // The card may have read the new song before this edit's place was known: it reads it again.
        exportPartTick.value++
    }

    /**
     * Whatever names a part of the song by its place goes where that part went: where ▶ starts,
     * where a take starts, the part played on its own, and « Boucle » (gone with its parts).
     * ▶ at the top of the song, no part chosen, stays at the top. [undone]: a song seen before brings back
     * what was chosen in it, unless it was chosen anew since ([PlaceMemory]).
     */
    private fun followSongPlaces(before: List<SongPart>, undone: Boolean = false, part: (Int) -> Int?, loop: (IntRange) -> IntRange?) {
        val song = project.value.song
        // A part that is gone: the one that took its place.
        fun start(k: Int) = (part(k) ?: k).coerceIn(0, (song.size - 1).coerceAtLeast(0))
        val chosen = playFromChosen >= 0
        // ▶ only went with the part shown, which the step takes away again: back where it started before.
        val shown = undone && playFromByEditing && part(_playFrom.value) == null
        _playFrom.value = playPlaces.follow(before, song, undone, _playFrom.value, chosen = !shown) { if (shown || it == 0 && !chosen) 0 else start(it) }
        val take = _recordChoice.value?.fromPart
        val takeNow = takePlaces.follow(before, song, undone, take) { k -> k?.let(::start) }
        if (take != null && takeNow != null) _recordChoice.value = _recordChoice.value?.copy(fromPart = takeNow)
        if (partLoopRow >= 0) partLoopRow = part(partLoopRow) ?: -1
        _songLoop.value = loopPlaces.follow(before, song, undone, _songLoop.value) { it?.let(loop) }
    }

    /** [followSongPlaces] after Annuler, Rétablir and the edits that only leave a new song: it was [before]. */
    private fun followSongPlaces(before: List<SongPart>) {
        val song = project.value.song
        if (before == song) return
        val change = SongChange(before, song)
        followSongPlaces(before, undone = true, part = change::place, loop = change::loop)
    }

    /** Where ▶ starts, where a take starts (null: not chosen) and « Boucle », in each version of the song an edit left or made. */
    private val playPlaces = PlaceMemory<Int>()
    private val takePlaces = PlaceMemory<Int?>()
    private val loopPlaces = PlaceMemory<IntRange?>()

    /** Bumped when [exportPartFor] learns a place [export] may have read too early. */
    private val exportPartTick = MutableStateFlow(0)

    /** The part chosen for each version of the song it was followed through (see [followExportPart]). */
    private val exportPartFor = object : LinkedHashMap<List<SongPart>, Int?>() {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<List<SongPart>, Int?>?) = size > 256
    }
    /** The version of the song last recorded in [exportPartFor]. */
    private var exportPartLast: List<SongPart>? = null

    private fun recordExportPart(song: List<SongPart>, k: Int?) {
        exportPartFor[song] = k
        exportPartLast = song
    }

    /** The chosen part's place in [song] (null: the whole song; see [followExportPart]). */
    private fun exportPartIn(song: List<SongPart>): Int? {
        if (exportPartFor.containsKey(song)) return exportPartFor[song]?.takeIf { it in song.indices }
        val last = exportPartLast ?: return null
        // Parts added or removed elsewhere: the whole song from this version on (until Annuler brings a known one back).
        if (last.size != song.size) return null.also { recordExportPart(song, null) }
        // A part changed in place since: the same place, this version recorded for the edits after it.
        return exportPartFor[last].also { recordExportPart(song, it) }
    }

    /** [e] with its chosen part as it is in [p]'s song now (null: the whole song; see [followExportPart]). */
    private fun withExportPart(e: ExportUi, p: Project): ExportUi {
        if (e.pro.part == null) return e
        val k = exportPartIn(p.song)
        return if (k == e.pro.part) e else e.copy(pro = e.pro.copy(part = k))
    }

    fun removeSongPart(index: Int) {
        val before = project.value.song
        if (index !in before.indices) return
        if (heldByVoiceTake()) return
        val following = songPlaying()
        session.edit { it.removeSongPart(index) }
        // R56: the part chosen for « Exporter » keeps being the same part (the whole song when it is the one removed).
        followExportPart(before) { k -> when { k == index -> null; k > index -> k - 1; else -> k } }
        // Report 0.22.1-6: a part gone with no trace of why. Every removal is written.
        AppLog.add("Partie ${index + 1} retirée (${before.size} parties → ${project.value.song.size})")
        if (!following) return
        // Playing the song: what plays now finishes, then the song goes on in its new order.
        val ui = _sessionUi.value
        val song = project.value.song
        if (song.isEmpty()) {
            endSongFollow()
            return
        }
        val removedNow = ui.removed == null && index == ui.songIndex
        val queued = when {
            ui.queued >= 0 -> if (ui.queued > index) ui.queued - 1 else ui.queued
            removedNow -> index  // the part that followed it (now at its place) comes next
            else -> -1
        }
        val removed = ui.removed ?: before[index].takeIf { removedNow }
        if (removedNow) removedFrom = before to index
        val playing = songIndexAfterRemoval(ui.songIndex, index, song.size)
        _sessionUi.value = ui.copy(songIndex = playing, removed = removed, queued = queued)
        sendSongPlaces()
    }

    /** What follows the part (song curves, song clips) moves with its new end, in the same undo step. */
    fun setSongRepeats(index: Int, repeats: Int) {
        if (heldByVoiceTake()) return
        session.edit("song-$index") { p -> p.withSongRepeats(index, repeats) }
        // The part playing now: its end moves (a swap armed for a bar already gone waits for the next bar).
        // C18-rythme-250: any part: what follows it moves.
        if (songPlaying()) sendSongPlaces()
    }

    /**
     * The timeline's « Couper ici »: song part [index] cut in two at [atBar] bars from its start
     * (see [splitSongPart]; one undo step). The song plays the same; playing it, the part on now
     * and the one chosen to come next keep their place.
     */
    fun splitSongPart(index: Int, atBar: Int) {
        val was = project.value
        val before = was.song
        if (index !in before.indices) return
        if (before.size >= SongPart.MAX_PARTS) {
            _notice.value = tr("Le morceau a déjà %d parties : retires-en une pour en ajouter une autre.", SongPart.MAX_PARTS)
            return
        }
        val following = songPlaying()
        session.edit { it.splitSongPart(index, atBar) }
        if (project.value.song == before) return
        // The part chosen for « Exporter » cut in two: the whole song (it no longer is one part).
        followExportPart(before, places = { k -> if (k == index) listOf(k, k + 1) else null }) { k -> when { k == index -> null; k > index -> k + 1; else -> k } }
        if (!following) return
        // The part on now cut behind the playhead: its second half plays, the next part comes at its end.
        val ui = _sessionUi.value
        val at = stepsIntoPart()
        val half = if (ui.removed == null && ui.songIndex == index) songPlaceAcross(was, project.value, index, at) else null
        if (half != null) {
            if (partLoopRow == index) partLoopRow = half.first
            partOffset += half.second - at
        }
        followSongEdit(now = half?.first) { i, _ -> if (i > index) i + 1 else i }
    }

    private val _songLoop = MutableStateFlow<IntRange?>(null)
    /**
     * The song parts the timeline loops over (« Boucle »), null: none. Not saved: a way of
     * listening, like « suivre le morceau ». By place in the song: it goes where its parts go
     * ([followSongPlaces]), and is over when none is left.
     */
    val songLoop: StateFlow<IntRange?> = _songLoop.asStateFlow()

    /** The loop if it still fits the song (parts removed since: none). */
    private fun loopNow(): IntRange? {
        partLoopRow.takeIf { _loopPart.value && it in project.value.song.indices }?.let { return it..it }
        return _songLoop.value?.takeIf { !it.isEmpty() && it.first >= 0 && it.last < project.value.song.size }
    }

    /**
     * Lot UI-RESTES, CS-9: the song row « ▶ cette partie » loops when that part lasts longer than its scene (a
     * Couplet of 16 bars on a scene of 8): the row plays as the song has it, its whole length, over and over.
     * -1: the scene loops on its own. Only while « ⟳ Partie » is on.
     */
    private var partLoopRow = -1

    /** The song row of the scene open that lasts longer than the scene (the one ▶ starts from first), else -1. */
    private fun longPartRow(): Int {
        val p = project.value
        val rows = p.song.indices.filter { p.song[it].scene == p.scene && p.partSteps(p.song[it]) > p.sceneSteps(p.scene) }
        return rows.firstOrNull { it == _playFrom.value } ?: rows.firstOrNull() ?: -1
    }

    /** Loops the song over parts [range] (null: plays on to the end again); the part that comes next follows at once. */
    fun setSongLoop(range: IntRange?) {
        val r = range?.takeIf { !it.isEmpty() && it.first >= 0 && it.last < project.value.song.size }
        if (r == _songLoop.value) return
        if (r != null && heldByVoiceTake()) return
        _songLoop.value = r
        if (songPlaying() && removedPlaying == null) stageSongPart()
    }

    /**
     * The timeline's « Ouvrir dans … »: shows scene [index] to edit it. The song playing goes on
     * (its edits wait for that scene's turn, as when staying on a scene); else as [selectScene].
     */
    fun showSceneToEdit(index: Int) {
        if (index !in project.value.allScenes.indices) return
        if (songPlaying()) {
            if (index != project.value.scene) session.editQuietly { it.switchScene(index) }
            return
        }
        selectScene(index)
    }

    /** True while the song plays in the engine (song mode). */
    private fun songPlaying(): Boolean =
        NativeEngine.isAvailable && _transport.value.playing && _sessionUi.value.songIndex >= 0 && project.value.song.isNotEmpty()

    /**
     * The song stops following its parts: the scene playing goes on as a loop. Staying on another
     * scene, that one takes over at the next bar (the screens and the sound agree again).
     */
    private fun endSongFollow() {
        val edited = project.value.scene
        val heard = heardScene
        if (NativeEngine.isAvailable && _transport.value.playing && heard != null && heard != edited) {
            _sessionUi.value = SessionUi(pending = edited)
            stageScene(edited, 0)
            return
        }
        _sessionUi.value = SessionUi()
        // The scene playing goes on by itself: song curves and song clips wait for the song.
        dropAloneEnd(); if (NativeEngine.isAvailable) NativeEngine.leaveSong()
    }

    /** Plays the song from its first part (or stops it); « ⟳ Partie » goes off (the song was asked for). */
    fun toggleSong() {
        if (_transport.value.playing) {
            toggleTransport()
            return
        }
        loopPartOff()
        _playFrom.value = 0
        playFromChosen = -1
        playStartsForTest?.add("song 0")
        playSongFrom(0)
    }

    /**
     * « Écouter » on « Ton morceau est prêt ! » (decision 2A, S6): stopped, the song plays from about
     * 8 bars before its first Drop (or Refrain, [com.pocketstudio.model.FirstListen.startPart]), on a
     * part's start: the Drop after about 15 s, even in a techno whose Drop is two minutes in. Playing
     * (the Guide's button, SEA-32), it starts again from there rather than only stopping. A song
     * without a Drop or Refrain plays from its start.
     */
    fun listenFromDrop() {
        if (heldByVoiceTake()) return  // before the music is stopped under the voice
        if (_transport.value.playing) toggleTransport()
        val start = com.pocketstudio.model.FirstListen.startPart(project.value)
        playStartsForTest?.add("listen $start")
        if (start <= 0) toggleSong() else playSongPart(start)
    }

    /** « Depuis le début », next to « Écouter »: the whole song from its first bar (playing: from there again). */
    fun listenFromStart() {
        if (heldByVoiceTake()) return
        if (_transport.value.playing) toggleTransport()
        toggleSong()
    }

    /** The song was asked for (« Jouer le morceau », a part touched): « ⟳ Partie » goes off. */
    private fun loopPartOff() {
        _loopArmedBySelf.value = false
        partLoopRow = -1
        if (!_loopPart.value) return
        _loopPart.value = false
        keepListenChoice()
    }

    /**
     * A touch on song part [index] (Morceau, « Jouer depuis… »): stopped, the song plays from there;
     * playing the song, that part comes next (a touch on the part already chosen goes back to the
     * usual order); playing a scene, the song starts from that part at the next bar. « ⟳ Partie »
     * goes off, and ▶ starts from there next time.
     */
    fun playSongPart(index: Int) {
        val song = project.value.song
        if (index !in song.indices) return
        if (heldByVoiceTake()) return
        loopPartOff()
        _playFrom.value = index
        playFromChosen = index
        playFromByEditing = false
        if (!NativeEngine.isAvailable) return
        val ui = _sessionUi.value
        when {
            !_transport.value.playing -> playSongFrom(index)
            ui.songIndex >= 0 -> {
                _sessionUi.value = ui.copy(queued = if (ui.queued == index && ui.removed == null) -1 else index)
                stageSongPart()
            }
            else -> {
                _sessionUi.value = SessionUi(pending = song[index].scene, queued = index)
                stageScene(song[index].scene, 0, song[index], restartsSong = true, songStep = project.value.songStepOf(index))
            }
        }
    }

    /**
     * Starts the song from part [index] (the screens go to its scene, unless they stay on theirs),
     * after [countInBars] (null: the count-in switch). The song position starts at the part's place
     * in the song, with the automation as the parts before it left it: what plays is what the
     * export has there, and song automation records on the right bar.
     */
    private fun playSongFrom(index: Int, countInBars: Int? = null) {
        val song = project.value.song
        if (index !in song.indices || !NativeEngine.isAvailable) return
        val part = song[index]
        // Playing is not an edit: no undo step for the screens going to the part's scene.
        if (_followSong.value) session.showQuietly { it.switchScene(part.scene) }
        forgetOtherDrive()
        syncEngine()
        partOffset = 0
        pushPart(project.value, part.scene, part)  // the part's scene without its muted tracks
        applyAutomationState(project.value, project.value.automationBefore(index))
        heardScene = part.scene
        _sessionUi.value = SessionUi(songIndex = index)
        // S6 (G5): another song made in this project is estimated again (applied when found); the drive
        // found is given once more with the target syncEngine just sent (a target left by another
        // project would have moved it).
        estimateLiveDrive()
        // Only a gain found for what the song aims at now (C18-rythme-464), an export's own too once forgotten.
        val toGive = liveDriveGiven == null || (!liveDriveFromExport && liveDriveKey != null && liveDrivePlayedKey != liveDriveKey)
        if (toGive && liveDriveAim == loudnessAim(project.value)) {
            liveDriveDb?.let { giveKnownDrive(project.value, it, liveDriveLevel) }
            liveDrivePlayedKey = liveDriveKey
        }
        toggleTransport(countInBars, project.value.songStepOf(index))
        // The whole project just went to the engine: let the queue drain before the next scene.
        viewModelScope.launch {
            kotlinx.coroutines.delay(150)
            val ui = _sessionUi.value
            if (_transport.value.playing && ui.songIndex == index && ui.pending == null && !ui.ending) stageSongPart()
        }
    }

    /**
     * In song mode the next part is sent ahead; if it is the scene being edited (a part
     * repeated, or A then A), edits must reach that waiting copy too, or the swap would undo them.
     * The same for a scene waiting to take over at the next bar.
     */
    private var restageJob: kotlinx.coroutines.Job? = null

    /**
     * C18-rythme-140, 141, 262, 456, 458, 472: any edit may change what waits (a scene's drums played by the next part,
     * a track removed or copied everywhere, a melody spread, where a voice plays), whatever scene is shown: it is sent
     * again when it is no longer what the engine was given ([waitingSent]).
     */
    private fun restageIfEditingUpcoming() {
        if (!somethingWaits()) return
        restageJob?.cancel()
        restageJob = viewModelScope.launch {
            kotlinx.coroutines.delay(150)  // one resend after a burst of edits
            // Swapped, not seen yet by the 40 ms watch: sent now, it would play twice.
            if (somethingWaits() && NativeEngine.sceneSwaps() != swapsSeen) {
                swapsSeen = NativeEngine.sceneSwaps()
                onSceneSwapped()
                return@launch
            }
            val ui = _sessionUi.value
            if (somethingWaits() && waitingAsItShouldBe(ui) != waitingSent) restageWaiting(ui)
        }
    }

    private fun somethingWaits(): Boolean =
        (_sessionUi.value.pending != null || _sessionUi.value.ending) && _transport.value.playing && NativeEngine.isAvailable

    /** What the engine was given for its next swap: when, from which song step, in which metre, and what plays ([partContent]). */
    private var waitingSent: Waiting? = null

    private data class Waiting(val steps: Int, val songStep: Int, val bar: Int, val content: List<Any?>?)

    /** What [stageSongPart] or [stageScene] would send for [ui] now. */
    private fun waitingAsItShouldBe(ui: SessionUi): Waiting? {
        val p = project.value
        if (ui.songIndex < 0) {
            val scene = ui.pending ?: return null
            val part = p.song.getOrNull(ui.queued) ?: return Waiting(0, 0, p.stepsPerBar, partContent(p, scene, null))
            return Waiting(0, p.songStepOf(ui.queued), p.stepsPerBar, partContent(p, part.scene, part))
        }
        val steps = stepsToEnd(ui.removed ?: p.song.getOrNull(ui.songIndex) ?: return null)
        val next = nextSongIndex(ui)
        val part = p.song.getOrNull(next) ?: return Waiting(steps, 0, p.stepsPerBar, null)
        return Waiting(steps, p.songStepOf(next), p.stepsPerBar, partContent(p, part.scene, part))
    }

    /** The song part that follows the one on now (-1: the song ends). Recording a take over the whole song: no loop, it ends with the song. */
    private fun nextSongIndex(ui: SessionUi): Int =
        songNextIndexLooped(ui.songIndex, ui.queued, project.value.song.size, project.value.songLoops && !recordingSong, if (recordingSong) null else loopNow())

    /** The song part waiting for its swap (null: a scene on its own). */
    private fun waitingPart(ui: SessionUi): SongPart? =
        project.value.song.getOrNull(if (ui.songIndex >= 0) nextSongIndex(ui) else ui.queued)?.takeIf { it.scene == ui.pending }

    /** Sends what waits for its swap ([ui]) again, as the project is now. */
    private fun restageWaiting(ui: SessionUi) {
        when {
            ui.songIndex >= 0 -> stageSongPart()
            ui.queued >= 0 -> project.value.song.getOrNull(ui.queued)?.let { stageScene(it.scene, 0, it, restartsSong = true, songStep = project.value.songStepOf(ui.queued)) }
            else -> ui.pending?.let { stageScene(it, 0) }
        }
    }

    /**
     * AIL-03: cell [key] of [scene] changed (the Live grid): the part sent ahead that plays it is sent
     * again, whatever scene is shown.
     */
    private fun restageIfWaitingFor(key: String, scene: Int) {
        val ui = _sessionUi.value
        val pending = ui.pending ?: return
        if (!_transport.value.playing || !NativeEngine.isAvailable) return
        val p = project.value
        val part = p.song.getOrNull(ui.upcoming(p.song.size, p.songLoops && !recordingSong, if (recordingSong) null else loopNow()))
        if ((part?.sceneFor(key) ?: pending) == scene) restageWaiting(ui)
    }

    /** The engine swapped scenes but the 40 ms watch had not seen it yet: follow it now. */
    private fun catchUpMissedSwap() {
        if (!NativeEngine.isAvailable) return
        val ui = _sessionUi.value
        if (ui.pending != null && NativeEngine.sceneSwaps() != swapsSeen) {
            swapsSeen = NativeEngine.sceneSwaps()
            ui.pending.let { now -> if (screensFollow(ui)) session.showQuietly { it.switchScene(now) } }
        }
    }

    /**
     * Sends scene [index] to the engine's waiting slot and arms the swap after [afterSteps] (0 = next
     * bar). A song [part] plays without its muted tracks.
     */
    private fun stageScene(index: Int, afterSteps: Int, part: SongPart? = null, restartsSong: Boolean = false, songStep: Int = 0) {
        dropAloneEnd(); NativeEngine.setStaging(true)
        pushPart(project.value, index, part)
        NativeEngine.setStaging(false)
        // A scene alone (not a song part) plays outside the song.
        NativeEngine.armSceneSwap(afterSteps, restartsSong, songStep, leavesSong = part == null && !restartsSong)
        val p = project.value
        waitingSent = Waiting(afterSteps, songStep, p.stepsPerBar, partContent(p, index, part))
        watchSwaps()
    }

    /** Loop and per-scene lanes' settings as [values] (lane index → 0..1) say, like the engine sets them. */
    private fun applyAutomationState(p: Project, values: Map<Int, Float>) {
        values.forEach { (i, v) ->
            val t = p.automation.getOrNull(i)?.target ?: return@forEach
            when (t.kind) {
                AutoTarget.VOLUME -> NativeEngine.setChannelVolume(t.ch, v)
                AutoTarget.PAN -> NativeEngine.setChannelPan(t.ch, v * 2f - 1f)
                AutoTarget.SEND -> NativeEngine.setSend(t.ch, t.slot, v)
                AutoTarget.INSERT_PARAM -> NativeEngine.setInsertParam(t.ch, t.slot, t.param, v)
                AutoTarget.BUS_PARAM -> NativeEngine.setBusParam(t.slot, t.param, v)
                AutoTarget.ACID -> NativeEngine.setAcidParam(t.param, v)
                AutoTarget.MACRO -> NativeEngine.setMacro(t.ch, t.param, v)
                AutoTarget.SYNTH -> t.track?.let { NativeEngine.setSynthParam(t.param, v, it) }
                AutoTarget.PLAITS -> t.track?.let { NativeEngine.setPlaitsParam(t.param, v, it) }
                AutoTarget.LIVE ->
                    if (t.param == AutoTarget.LIVE_REVERB_RETURN || t.param == AutoTarget.LIVE_ECHO_RETURN) {
                        NativeEngine.setBusReturn(t.param - AutoTarget.LIVE_REVERB_RETURN, v * 2f)
                    } else {
                        NativeEngine.setPerformance(t.param, v)
                    }
            }
        }
    }

    /** Scene [index] as [part] plays it. Phase 37: a frozen track's notes are silent in the song (its sound plays from its audio track). */
    private fun viewOf(p: Project, index: Int, part: SongPart?): Project {
        val frozen = if (part != null) com.pocketstudio.model.Freeze.mutedKeys(p) else emptySet()
        return if (part != null) p.partView(if (frozen.isEmpty()) part else part.copy(muted = part.muted + frozen)) else p.sceneView(index)
    }

    /** Everything [pushPart] sends that waits with the part, to be compared: the two change together. */
    private fun partContent(p: Project, index: Int, part: SongPart?): List<Any?> {
        val view = viewOf(p, index, part)
        val sceneSteps = if (part != null) null else p.sceneSteps(index)
        return listOf(
            view.drums,
            view.acid.length, view.acid.root, view.acid.steps,
            view.instrumentTracks.map { it.id to it.notes },
            (0 until AudioTrack.MAX).map { audioPlays(p, it, part, index) },
            p.audioTracks.map { t -> t.id to t.clip?.engineLoopSteps(sceneSteps, p.tempoBpm) },
            (0 until LiveSlots.COUNT).map { part?.fromBars(LiveSlots.key(it)) ?: 0 },
            part?.plays(SongPart.REMIX) ?: true,
            p.remixCellOf(part?.sceneFor(SongPart.REMIX) ?: index),
            p.automation.map { lane -> if (lane.mode == AutomationLane.PER_SCENE) lane.target to lane.valuesFor(laneSceneIn(lane.target, index, part)) else null },
            (usedStrips(p) + MASTER).map { ch ->
                val on = ArrayList<Pair<Int, Boolean>>()
                insertOnCommands(p.insertsOf(ch), stripSceneIn(ch, index, part)) { slot, plays -> on += slot to plays }
                ch to on
            },
        )
    }

    /** The scene strip [ch]'s track plays in [part] of scene [index] (the master and the buses: the part's). */
    private fun stripSceneIn(ch: Int?, index: Int, part: SongPart?): Int =
        ch?.takeIf { it != MASTER }?.let(::liveSlotOfChannel)?.let { part?.sceneFor(LiveSlots.key(it)) } ?: index

    /** The scene whose « Par partie » curve on [t] plays in [part] of scene [index]. */
    private fun laneSceneIn(t: AutoTarget, index: Int, part: SongPart?): Int = when (t.kind) {
        AutoTarget.ACID -> part?.sceneFor(SongPart.ACID) ?: index
        AutoTarget.BUS_PARAM, AutoTarget.LIVE -> index
        else -> stripSceneIn(t.ch, index, part)
    }

    /** Per-scene automation clips: the scene's own steps (all of them, empty ones included). */
    private fun pushPartCurves(p: Project, index: Int, part: SongPart?) = p.automation.forEachIndexed { i, lane ->
        if (lane.mode == AutomationLane.PER_SCENE) {
            lane.valuesFor(laneSceneIn(lane.target, index, part)).forEachIndexed { step, v -> NativeEngine.setAutomationPoint(i, step, v) }
        }
    }

    /** The patterns of scene [index] as [part] plays them (to the playing or the waiting slot); see [partContent]. */
    private fun pushPart(p: Project, index: Int, part: SongPart?) {
        pushingPart = true
        try {
            val view = viewOf(p, index, part)
            pushDrumPattern(view.drums)
            // The 303 knobs that lanes move in this scene stay where the automation has them;
            // the others (a lane without points here) go back to the project's setting.
            pushAcid(view.acid, keep = p.acidKnobsDriven(part?.sceneFor(SongPart.ACID) ?: index, inSong = part != null))
            view.instrumentTracks.forEach { pushNotes(it.notes, it.id) }
            for (id in 0 until AudioTrack.MAX) NativeEngine.setAudioOn(id, audioPlays(p, id, part, index))
            // "Once" clips: once per song part, or once per pass of the scene played alone.
            val sceneSteps = if (part != null) null else p.sceneSteps(index)
            // Every clip's loop goes with its part (a stale one can never be left waiting).
            p.audioTracks.forEach { t -> t.clip?.let { NativeEngine.setAudioLoop(t.id, it.engineLoopSteps(sceneSteps, p.tempoBpm)) } }
            // A part written from the live grid: each track carries on where it was (else from its start).
            for (slot in 0 until LiveSlots.COUNT) NativeEngine.setSlotOffset(slot, (part?.fromBars(LiveSlots.key(slot)) ?: 0) * p.stepsPerBar)
            // The remix: silent in a part that mutes it (it keeps its place), else heard.
            NativeEngine.setRemixOn(part?.plays(SongPart.REMIX) ?: true)
            // Lot D2: the passage of the brick the remix plays in this part (-1: the whole song).
            NativeEngine.setRemixCell(p.remixCellOf(part?.sceneFor(SongPart.REMIX) ?: index))
            pushPartCurves(p, index, part)
            // « Joue dans »: each effect heard plays in this scene or lets the sound through.
            (usedStrips(p) + MASTER).forEach { ch ->
                insertOnCommands(p.insertsOf(ch), stripSceneIn(ch, index, part)) { slot, on -> NativeEngine.setInsertOn(ch, slot, on) }
            }
        } finally {
            pushingPart = false
        }
    }

    /** Where [part], on now, ends in the engine's count ([partOffset]). */
    private fun stepsToEnd(part: SongPart): Int = (project.value.partSteps(part) - partOffset).coerceAtLeast(1)

    /**
     * Prepares what follows the song part now playing: the next part (or the one chosen, see
     * [SessionUi.queued]), the first again when the song starts over, or the song's end.
     */
    private fun stageSongPart() {
        // The engine may have swapped (or ended the song) since the 40 ms watch last looked: follow
        // it first, or this would stage from a part that is no longer playing.
        if (NativeEngine.isAvailable && _transport.value.playing && NativeEngine.sceneSwaps() != swapsSeen &&
            (_sessionUi.value.pending != null || _sessionUi.value.ending)
        ) {
            swapsSeen = NativeEngine.sceneSwaps()
            onSceneSwapped()
            return
        }
        val ui = _sessionUi.value
        val p = project.value
        val song = p.song
        if (song.isEmpty() || ui.songIndex < 0) return
        val playing = ui.removed ?: song.getOrNull(ui.songIndex) ?: return
        val steps = stepsToEnd(playing)
        val next = nextSongIndex(ui)
        if (next < 0) {
            // The song ends: the engine stops on the last part's last bar line.
            _sessionUi.value = ui.copy(pending = null, ending = true)
            dropAloneEnd(); NativeEngine.armSongEnd(steps)
            waitingSent = Waiting(steps, 0, p.stepsPerBar, null)
            watchSwaps()
            alignSongPosition()
            return
        }
        val upcoming = song[next]
        _sessionUi.value = ui.copy(pending = upcoming.scene, ending = false)
        // The song position follows the arrangement: a part chosen out of order (or the song
        // starting over) moves it to that part's place; the next part in order keeps it running.
        stageScene(upcoming.scene, steps, upcoming, restartsSong = true, songStep = p.songStepOf(next))
        alignSongPosition()
    }

    /** Follows the engine's scene swaps (also with the screen off, while the transport runs). */
    private fun watchSwaps() {
        if (swapWatch?.isActive == true) return
        swapsSeen = NativeEngine.sceneSwaps()
        swapWatch = viewModelScope.launch {
            while (NativeEngine.isAvailable && _transport.value.playing && (_sessionUi.value.pending != null || _sessionUi.value.songIndex >= 0)) {
                val swaps = NativeEngine.sceneSwaps()
                if (swaps != swapsSeen) {
                    swapsSeen = swaps
                    onSceneSwapped()
                }
                kotlinx.coroutines.delay(40)
            }
        }
    }

    private fun onSceneSwapped() {
        val ui = _sessionUi.value
        if (ui.ending) {
            songEnded()
            return
        }
        val now = ui.pending ?: return
        beforeSwap = slotScenesNow()
        heardScene = now
        partOffset = 0
        val song = project.value.song
        val index = when {
            song.isEmpty() -> -1
            ui.songIndex >= 0 -> songNextIndexLooped(ui.songIndex, ui.queued, song.size, loops = true, loop = if (recordingSong) null else loopNow())
            else -> ui.queued.takeIf { it in song.indices } ?: -1  // the song starts from the part chosen
        }
        // A whole scene (a song part) took over: the live grid plays it as the engine does, each
        // track on its scene of the part (a muted one stopped), from the step it really started on.
        _liveGrid.value = gridOfPart(song.getOrNull(index)?.takeIf { it.scene == now }, now, liveTransportStep(), slotStatesNow())
        stagedFrom.fill(null)
        // The engine already plays it: only the screens follow (no undo step).
        if (screensFollow(ui)) session.showQuietly { it.switchScene(now) }
        // Edits the waiting copy missed ("rester sur ma scène", a track removed everywhere): it plays now.
        if (restageJob?.isActive == true) {
            restageJob?.cancel()
            val part = song.getOrNull(index)?.takeIf { it.scene == now }
            if (partContent(project.value, now, part) != waitingSent?.content) pushPart(project.value, now, part)
        }
        if (index >= 0) {
            _sessionUi.value = SessionUi(songIndex = index)
            if (placesWait) pushPlaces()
            stageSongPart()
        } else {
            _sessionUi.value = SessionUi()
        }
    }

    /** The engine stopped on the song's last bar line: the app stops too (a microphone take is kept). */
    private fun songEnded() {
        AppLog.add("Fin du morceau")
        if (_audioRecording.value != null) stopAudioRecording()
        else if (_transport.value.playing) toggleTransport()
        // Played to its end: ▶ starts it from the top again.
        _playFrom.value = 0
        playFromChosen = -1
    }

    // --- Live grid (« Live » page): each track launches its own scene on a global quantum -------

    private val _liveGrid = MutableStateFlow<LiveState?>(null)
    /** What each column of the live grid plays and waits for while the transport runs (null: stopped). */
    val liveGrid: StateFlow<LiveState?> = _liveGrid.asStateFlow()

    private val _liveClock = MutableStateFlow(-1)
    /** Transport steps since play (-1: stopped or counting in), polled while the Live page is shown. */
    val liveClock: StateFlow<Int> = _liveClock.asStateFlow()

    private val _liveMuted = MutableStateFlow<Set<String>>(emptySet())
    /** Tracks muted on the Live page (M): instant, never written in the project, gone at Stop. */
    val liveMuted: StateFlow<Set<String>> = _liveMuted.asStateFlow()

    private val _liveAcid = MutableStateFlow<Map<Int, Float>>(emptyMap())
    /** The 303 settings moved on the Live page (param to 0..1): heard until Stop or a double tap, not written. */
    val liveAcid: StateFlow<Map<Int, Float>> = _liveAcid.asStateFlow()

    private val _liveReturns = MutableStateFlow(listOf(0.5f, 0.5f))
    /** The reverb and echo returns on the Live page (0.5 = as mixed, 0 = none, 1 = twice): until Stop. */
    val liveReturns: StateFlow<List<Float>> = _liveReturns.asStateFlow()

    /** The project each slot's part was staged from: launched on the scene edited since, it is sent again. */
    private val stagedFrom = arrayOfNulls<Project>(LiveSlots.COUNT)

    /** The grid as it plays now: every column on the scene heard when nothing was launched apart. */
    private fun liveNow(): LiveState = _liveGrid.value ?: LiveState.on(heardScene ?: project.value.scene)

    /**
     * Lot D2: a remix cell changed (a passage chosen or taken away): the remix slot plays what the
     * brick it plays now holds, at once, at its place (the song part's, else the grid's).
     */
    /** Lot D2: what a remix cell's choice said (« Voix dans la case Remix de la brique C. »), or why not. */
    internal fun liveRemixSays(text: String) {
        _notice.value = text
    }

    internal fun liveRemixPushed() {
        if (!NativeEngine.isAvailable || NativeEngine.isCapturing || pushingPart) return
        val p = project.value
        val scene = playingPart()?.sceneFor(SongPart.REMIX) ?: liveNow().slot(LiveSlots.REMIX).playing
        if (scene >= 0) NativeEngine.setRemixCell(p.remixCellOf(scene))
    }

    /** The grid as song part [part] plays (null: scene [scene] alone), from [start] or the engine's [states]. */
    private fun gridOfPart(part: SongPart?, scene: Int, start: Int, states: IntArray?): LiveState =
        project.value.liveStateOf(part, scene, start, states)

    /** Tests (no engine): the slot states the engine would give (see [NativeEngine.slotStates]). */
    internal var slotStatesForTest: IntArray? = null

    /** The engine's slots now (tag playing, tag waiting, start step each), or null without an engine. */
    private fun slotStatesNow(): IntArray? {
        if (!NativeEngine.isAvailable) return slotStatesForTest
        return IntArray(NativeEngine.SLOTS * 3).also(NativeEngine::slotStates)
    }

    private fun liveTransportStep(): Int = if (NativeEngine.isAvailable) NativeEngine.transportStep().coerceAtLeast(0) else takeClockForTest.coerceAtLeast(0)

    /** Tests: the engine swapped song part [index] in (its slots as [states] say), seen by the 40 ms watch. */
    internal fun songPartSwappedForTest(index: Int, states: IntArray) {
        val part = project.value.song.getOrNull(index) ?: return
        beforeSwap = slotScenesNow()
        slotStatesForTest = states
        heardScene = part.scene
        partOffset = 0
        _sessionUi.value = SessionUi(songIndex = index)
        _liveGrid.value = gridOfPart(part, part.scene, liveTransportStep(), slotStatesNow())
    }

    /**
     * The scene whose per-scene curves and « Joue dans » effects [slot]'s track hears now: on a
     * grid where tracks play different scenes, its own (null: stopped, left alone); else the
     * scene the engine plays ([engineScene]). Null [slot]: the master, the buses, the whole mix.
     */
    private fun sceneOfSlot(p: Project, slot: Int?): Int? {
        val g = _liveGrid.value
        if (slot == null || g == null || !g.diverged || pushingPart || NativeEngine.isCapturing || !_transport.value.playing) return engineScene(p)
        return g.slot(slot).playing.takeIf { it >= 0 }
    }

    /** The grid slot whose track automation lane target [t] belongs to (null: the master, buses, whole mix). */
    private fun laneSlot(t: AutoTarget): Int? = when (t.kind) {
        AutoTarget.ACID -> LiveSlots.ACID
        AutoTarget.BUS_PARAM, AutoTarget.LIVE -> null
        else -> liveSlotOfChannel(t.ch)
    }

    internal fun laneSceneForTest(t: AutoTarget): Int? = sceneOfSlot(project.value, laneSlot(t))

    /** Tests (no engine): song part [index] chosen to come next (« ensuite »), as [playSongPart] does while the song plays. */
    internal fun queueSongPartForTest(index: Int) {
        _sessionUi.value = _sessionUi.value.copy(queued = index)
    }

    /**
     * Edits of [slot]'s track wait for their scene's turn: on the live grid it plays another scene
     * than the one edited, or is stopped (else as [editsWait]).
     */
    private fun waitsFor(slot: Int): Boolean {
        val g = _liveGrid.value
        if (g == null || !g.diverged || pushingPart || NativeEngine.isCapturing || !_transport.value.playing) return editsWait
        return g.slot(slot).playing != project.value.scene
    }

    internal fun waitsForTest(slot: Int): Boolean = waitsFor(slot)

    /**
     * « Lancer à » (kept with the project, no undo step): 1, 2 or 4 bars, or [code] -1 a beat and
     * -2 half a bar (see [liveQuantumCode]). During a take, launches still fall on bar lines.
     */
    fun setLiveQuantum(code: Int) {
        val p = project.value
        val next = when (code) {
            -1 -> p.copy(liveQuantumFine = LiveSlots.QUANTUM_BEAT)
            -2 -> p.copy(liveQuantumFine = LiveSlots.QUANTUM_HALF_BAR)
            in LiveSlots.QUANTA -> p.copy(liveQuantum = code, liveQuantumFine = 0)
            else -> return
        }
        if (next.liveQuantum == p.liveQuantum && next.liveQuantumFine == p.liveQuantumFine) return
        session.editQuietly { it.copy(liveQuantum = next.liveQuantum, liveQuantumFine = next.liveQuantumFine) }
    }

    /** « Cases − 8 + »: bricks the Live grid shows at once (kept with the project, no undo step). */
    fun setLiveRows(rows: Int) {
        if (rows !in com.pocketstudio.model.LiveCells.ROWS || rows == project.value.liveRowsShown) return
        // Step 4f: a step of its own (quiet, an « Annuler » of an earlier edit took it back too).
        session.edit("live-rows") { it.copy(liveRows = rows) }
    }

    /**
     * A pad: track [key] plays its part of scene [scene] from the next launch line (each track
     * counts from its own launch). Stopped, the transport starts with that track alone. During the
     * song, the first touch leaves it (the scene playing goes on by itself).
     */
    fun launchPad(key: String, scene: Int) {
        val slot = LiveSlots.of(key) ?: return
        if (scene !in project.value.allScenes.indices) return
        if (heldByVoiceTake()) return
        if (!_transport.value.playing) {
            startLive(scene, LiveSlots.mask(slot))
            return
        }
        leaveSongForLive()
        armSlots(LiveSlots.mask(slot), scene)
    }

    /** « ▶ A · Refrain »: the whole scene from the next launch line (stopped: it starts now). */
    fun launchRow(scene: Int) {
        if (scene !in project.value.allScenes.indices) return
        if (heldByVoiceTake()) return
        if (!_transport.value.playing) {
            startLive(scene, LiveSlots.ALL)
            return
        }
        leaveSongForLive()
        armSlots(LiveSlots.ALL, scene)
    }

    /**
     * The grid as it was before each finger's press that launched ([pressLive]), by what it
     * pressed (a column's key, [ROW_PRESS] for a row or « ■ Tout »): a retract puts back what
     * waited before that press, whatever another finger pressed since.
     */
    private val beforePress = HashMap<String, com.pocketstudio.model.LiveState>()

    /**
     * A finger down on the Live grid while it plays on its own: a pad ([key], [scene]), a row
     * ([key] null) or a ■ ([scene] -1) launches at once, so it lands on the line after the press
     * (a let-go after the line would wait a whole quantum more). False (stopped, the song followed:
     * a press would leave it): nothing yet, the tap does it.
     */
    fun pressLive(key: String?, scene: Int): Boolean {
        val ui = _sessionUi.value
        if (!_transport.value.playing || ui.songIndex >= 0 || ui.pending != null || ui.ending) return false
        val grid = _liveGrid.value
        if (grid != null) beforePress[key ?: ROW_PRESS] = grid else beforePress.remove(key ?: ROW_PRESS)
        when {
            key == null && scene >= 0 -> launchRow(scene)
            key == null -> stopLiveAll()
            scene < 0 -> stopLiveTrack(key)
            else -> launchPad(key, scene)
        }
        return true
    }

    /** The finger that pressed [key] (null: a row, « ■ Tout ») slid on: the grid scrolls, the launch is taken back. */
    fun retractLive(key: String?) {
        val before = beforePress.remove(key ?: ROW_PRESS) ?: return
        if (!_transport.value.playing) return
        val mask = if (key == null) LiveSlots.ALL else LiveSlots.of(key)?.let(LiveSlots::mask) ?: return
        // Already launched (the line passed meanwhile): it stays, as heard.
        val waiting = (0 until LiveSlots.COUNT).filter { mask and (1 shl it) != 0 && liveNow().slot(it).pending != null }
        if (waiting.isEmpty()) return
        stopAllArmed = false  // « ■ Tout » taken back: the transport goes on
        val m = waiting.fold(0) { acc, k -> acc or (1 shl k) }
        if (NativeEngine.isAvailable) NativeEngine.cancelLaunch(m)
        waiting.forEach { stagedFrom[it] = null }
        _liveGrid.value = liveNow().cancelled(m)
        // What waited before the press waits again.
        waiting.groupBy { before.slot(it).pending }.forEach { (scene, slots) ->
            if (scene != null) armSlots(slots.fold(0) { acc, k -> acc or (1 shl k) }, scene)
        }
    }

    /** ■ under a column: that track stops on the next launch line. */
    fun stopLiveTrack(key: String) {
        val slot = LiveSlots.of(key) ?: return
        if (!_transport.value.playing) return
        if (songPlaying() && heldByVoiceTake()) return  // that track alone would leave the song
        leaveSongForLive()
        armSlots(LiveSlots.mask(slot), -1)
    }

    /**
     * « ■ Tout »: every track stops on the next launch line, and the transport with them there (4A, T4-01, recette tel-12:
     * « ■ Tout coupe le son mais mesures et temps continuent »): [onLaunched] stops it once no block plays nor waits.
     */
    fun stopLiveAll() {
        if (!_transport.value.playing) {
            // T17-51: no launch line to wait for, but a live pad may sound alone: it stops at once.
            if (_padsAlone.value || padsSoundingNow().isNotEmpty()) stopLive()
            return
        }
        leaveSongForLive()
        armSlots(LiveSlots.ALL, -1)
        stopAllArmed = true
    }

    /** « ■ Tout » armed: the transport stops when the engine has stopped every block (a block launched since: not any more). */
    private var stopAllArmed = false

    /**
     * Audit ultra round 3, zone 1, n° 3 (seat E d): the Live columns cut outside the Live page: their strip muted in Mix,
     * or the remix with all its parts muted (a song put in « muette, pour la découper »). Their blocks said « joue » and
     * the column's speaker « Son », but nothing was heard: the Live page shows them muted.
     */
    fun liveCutElsewhere(p: Project = project.value): Set<String> = (0 until LiveSlots.COUNT).mapNotNullTo(HashSet()) { slot ->
        val key = LiveSlots.key(slot)
        val strip = liveChannel(key)?.let { p.mixer.channels.getOrNull(it) }?.mute == true
        val parts = slot == LiveSlots.REMIX && p.remix.setId != null && p.remix.stems.isNotEmpty() && p.remix.stems.all { it.mute }
        key.takeIf { strip || parts }
    }

    /** M: track [key] silent at once, or heard again (not written in the project). */
    fun toggleLiveMute(key: String) {
        // Round 3, zone 1, n° 3: shown muted because Mix cuts it: the touch gives it back there (one undo step), and says so.
        if (key !in _liveMuted.value && key in liveCutElsewhere()) return soundBackFromMix(key)
        val ch = liveChannel(key) ?: return
        val muted = _liveMuted.value.let { if (key in it) it - key else it + key }
        _liveMuted.value = muted
        if (NativeEngine.isAvailable) NativeEngine.setChannelMute(ch, key in muted || project.value.mixer.channels.getOrNull(ch)?.mute == true)
    }

    private fun soundBackFromMix(key: String) {
        val ch = liveChannel(key) ?: return
        val before = project.value
        val strip = before.mixer.channels.getOrNull(ch)?.mute == true
        val parts = LiveSlots.of(key) == LiveSlots.REMIX && before.remix.stems.all { it.mute }
        session.edit { p ->
            var q = p
            if (strip) q = q.copy(mixer = q.mixer.copy(channels = q.mixer.channels.mapIndexed { i, c -> if (i == ch) c.copy(mute = false) else c }))
            if (parts) q = q.copy(remix = q.remix.copy(stems = q.remix.stems.map { it.copy(mute = false) }))
            q
        }
        if (strip) pushStrip(ch, before.mixer.channels[ch])
        if (parts) pushRemix()
        val name = if (LiveSlots.of(key) == LiveSlots.REMIX) before.remix.name.ifBlank { tr("Remix") } else liveColumnName(before, key)
        _notice.value = tr("« %s » était coupé dans Mix : il joue de nouveau.", name)
    }

    /** A Live column's name as Mix shows it. */
    private fun liveColumnName(p: Project, key: String): String = when (val slot = LiveSlots.of(key)) {
        LiveSlots.DRUMS -> tr("Batterie")
        LiveSlots.ACID -> "Acid 303"
        null -> key
        else -> (LiveSlots.audioOf(slot)?.let { id -> p.audioTracks.firstOrNull { it.id == id }?.name }
            ?: p.tracks.firstOrNull { it.id == slot - LiveSlots.INST }?.name)?.let(com.pocketstudio.model.DefaultNames::shown) ?: key
    }

    /** The mixer channel of a grid column. */
    private fun liveChannel(key: String): Int? = when (val slot = LiveSlots.of(key)) {
        null -> null
        LiveSlots.DRUMS -> 0
        LiveSlots.ACID -> 1
        LiveSlots.REMIX -> 3
        else -> LiveSlots.audioOf(slot)?.let(AudioTrack::mixerChannel) ?: InstrumentTrack.mixerChannel(slot - LiveSlots.INST)
    }

    private fun liveMutedChannels(): Set<Int> = _liveMuted.value.mapNotNull(::liveChannel).toSet()

    /** A 303 setting moved on the Live page: heard at once, not written (Stop or a double tap brings back the saved one). */
    fun setLiveAcid(param: Int, value: Float) {
        if (param !in AutoTarget.ACID_PARAMS) return
        val v = value.coerceIn(0f, 1f)
        takeGesture(AutoTarget.acid(param), v, _liveAcid.value[param] ?: project.value.acid.sound.values()[param])
        _liveAcid.value = _liveAcid.value + (param to v)
        if (NativeEngine.isAvailable) NativeEngine.setAcidParam(param, v)
    }

    /** Double tap: the 303 setting [param] back to the one saved in the project. */
    fun resetLiveAcid(param: Int) {
        if (param !in _liveAcid.value) return
        takeGesture(AutoTarget.acid(param), project.value.acid.sound.values()[param], _liveAcid.value[param] ?: 0f)
        _liveAcid.value = _liveAcid.value - param
        val saved = project.value.acid.sound.values()[param]
        liveCommandsForTest?.add("acid $param $saved")
        if (NativeEngine.isAvailable) NativeEngine.setAcidParam(param, saved)
    }

    /** The reverb (0) or echo (1) return on the Live page: 0..1, 0.5 = as mixed. */
    fun setLiveReturn(bus: Int, value: Float) {
        if (bus !in 0..1) return
        val v = value.coerceIn(0f, 1f)
        settleDropIfPassed()
        // Back to as mixed: at once (a double touch, leaving the page), written as a jump.
        takeGesture(AutoTarget.live(AutoTarget.LIVE_REVERB_RETURN + bus), v, _liveReturns.value[bus], jump = v == 0.5f)
        _liveReturns.value = _liveReturns.value.toMutableList().also { it[bus] = v }
        engineBusReturn(bus, v * 2f)
    }

    /**
     * Tests only: the Live page's commands to the engine, in words (« perf 31 1.0 », « hold … »,
     * « macro … », « return … »), kept when set (unit tests run without the engine).
     */
    @androidx.annotation.VisibleForTesting
    internal var liveCommandsForTest: MutableList<String>? = null

    /** The Live page's effects talk to an engine (or a test listens). */
    private val liveEngine: Boolean get() = NativeEngine.isAvailable || liveCommandsForTest != null

    private fun enginePerformance(param: Int, v: Float) {
        liveCommandsForTest?.add("perf $param $v")
        if (NativeEngine.isAvailable) NativeEngine.setPerformance(param, v)
    }

    private fun engineHold(packed: Int, on: Boolean) {
        liveCommandsForTest?.add("hold $packed $on")
        if (NativeEngine.isAvailable) NativeEngine.setAutomationHold(packed, on)
    }

    private fun engineMacro(ch: Int, macro: Int, v: Float) {
        liveCommandsForTest?.add("macro $ch $macro $v")
        if (NativeEngine.isAvailable) NativeEngine.setMacro(ch, macro, v)
    }

    private fun engineBusReturn(bus: Int, gain: Float) {
        liveCommandsForTest?.add("return $bus $gain")
        if (NativeEngine.isAvailable) NativeEngine.setBusReturn(bus, gain)
    }

    /** Where the Live page's whole-mix effects are, by [AutoTarget.LIVE] number (the returns apart: [liveReturns]). */
    private val livePerf = FloatArray(AutoTarget.LIVE_RESET_ALL + 1) { AutoTarget.liveRest(it) }

    /** Song curves of the Live page's effects a finger holds (touch take-over), packed targets. */
    private val liveHeld = HashSet<Int>()

    private val _liveFx = MutableStateFlow(LiveFxUi())
    /**
     * What the Live page's effects are doing (until Stop, not saved): each whole-mix effect away
     * from its rest (held effects at 1, the build-up knob, the DJ filter), the locked ones, the
     * tracks' kills, a Drop armed for the next bar. Their settings are the project's
     * ([com.pocketstudio.model.Project.liveFx], [setLiveFxSettings]).
     */
    val liveFx: StateFlow<LiveFxUi> = _liveFx.asStateFlow()

    private fun publishLiveFx(dropArmed: Boolean = _liveFx.value.dropArmed) {
        val values = AutoTarget.LIVE_GESTURES.filter { livePerf[it] != AutoTarget.liveRest(it) }.associateWith { livePerf[it] }
        _liveFx.value = _liveFx.value.copy(values = values, dropArmed = dropArmed)
    }

    /**
     * Where the engine starts a gesture of the whole-mix effects (sixteenths since play): the next
     * line of [gridSteps] after what it has rendered, as it waits for it (a take writes the gesture
     * there, so the song plays it where it was heard); with no grid, where it was heard.
     */
    private fun gesturePosition(gridSteps: Int): Double {
        if (gridSteps <= 0 || !_transport.value.playing) return takePosition()
        val rendered = if (NativeEngine.isAvailable) NativeEngine.transportPosition() else takeClockForTest.toDouble()
        return com.pocketstudio.model.nextGridLine(rendered, gridSteps)
    }

    /** The grid of the held effects (the project's « Départ des effets »), in sixteenths. */
    private val liveGridSteps: Int get() = project.value.liveFx.gridSteps

    /**
     * The whole-mix effects of the Live page ([AutoTarget.LIVE_GESTURES]: DJ filter, Répéter,
     * Freinage, Hachoir, Rembobinage, À l'envers, Demi-tempo, Sortie en écho, the kills, Réverbe
     * figée, the throws, the risers, the Montée): heard at once (a held effect from the next line of
     * the grid), written into the song during a take. Away from its rest, a song curve leaves it
     * alone. A locked effect ([setLiveLock]) ignores being let go (its rest value).
     */
    fun livePerformance(param: Int, value: Float) {
        if (param !in AutoTarget.LIVE_GESTURES) return
        val v = value.coerceIn(0f, 1f)
        val rest = AutoTarget.liveRest(param)
        if (v == rest && param in _liveFx.value.locks) return
        settleDropIfPassed()
        // Already at rest (a press refused while a Drop waited, let go): nothing to do.
        if (v == rest && livePerf[param] == rest) return
        // On/off effects start on the grid's next line (the kills and the freeze stop there too, the
        // brake restarts there): written there, so the song plays them where they were heard.
        val quantised = param in AutoTarget.LIVE_ON_OFF && param != AutoTarget.LIVE_DIVISION &&
            (v != rest || param in AutoTarget.LIVE_KILL_LOW..AutoTarget.LIVE_KILL_HIGH || param == AutoTarget.LIVE_FREEZE ||
                (param == AutoTarget.LIVE_TAPE_STOP && project.value.liveFx.restart > 0))
        val at = when (param) {
            AutoTarget.LIVE_RISER, AutoTarget.LIVE_DOWNLIFTER, AutoTarget.LIVE_DROP -> gesturePosition(project.value.stepsPerBar)
            AutoTarget.LIVE_THROW_REVERB, AutoTarget.LIVE_THROW_ECHO -> gesturePosition(if (liveGridSteps > 0) 4 else 0)
            AutoTarget.LIVE_RESET_ALL -> null
            else -> if (quantised) gesturePosition(liveGridSteps) else null
        }
        // A Drop waits for its bar line: a press that would start in the last half beat before it
        // (written on that bar's beat, where the Drop clears it) is not played, nor written: the
        // engine and the song agree. The next press after the bar line plays.
        if (v != rest && cutByDrop(at ?: takePositionNow())) return
        // Let go before the grid line its press waits for: the engine never plays it, the take
        // forgets it (else the song would play a beat the performer never heard).
        if (!pressedThenLetGoEarly(AutoTarget.live(param), v != rest, at, param in AutoTarget.LIVE_ON_OFF && !AutoTarget.isTrigger(param))) {
            // Back to rest: at once (a let-go, unlocked), written as a jump rather than a slide.
            takeGesture(AutoTarget.live(param), v, livePerf[param], at, jump = v == rest)
        }
        livePerf[param] = v
        publishLiveFx()
        if (!liveEngine) return
        val target = AutoTarget.live(param).pack()
        val away = v != rest
        if (away && liveHeld.add(target)) engineHold(target, true)
        enginePerformance(param, v)
        if (!away && liveHeld.remove(target)) releaseHold(target)
    }

    /** A held button of the whole mix ([AutoTarget.LIVE_ON_OFF]: Freinage, Hachoir, Rembobinage…): on while held. */
    fun liveHold(param: Int, on: Boolean) {
        if (param !in AutoTarget.LIVE_ON_OFF || param == AutoTarget.LIVE_DIVISION || AutoTarget.isTrigger(param)) return
        if (param == AutoTarget.LIVE_REPEAT) {
            if (on) liveRoll(project.value.liveFx.repeat) else liveRoll(null)
            return
        }
        livePerformance(param, if (on) 1f else 0f)
    }

    /**
     * The roll pads: the whole mix repeats [division] (a slice from its own line of the grid) while
     * held; another pad slid to takes over at the end of the slice playing; null: let go (the
     * division back at rest too, else its song curve would stay « held »).
     */
    fun liveRoll(division: LiveDivision?) {
        if (division == null) {
            livePerformance(AutoTarget.LIVE_REPEAT, 0f)
            if (AutoTarget.LIVE_REPEAT !in _liveFx.value.locks) livePerformance(AutoTarget.LIVE_DIVISION, AutoTarget.liveRest(AutoTarget.LIVE_DIVISION))
            return
        }
        livePerformance(AutoTarget.LIVE_DIVISION, division.engineValue)
        livePerformance(AutoTarget.LIVE_REPEAT, 1f)
    }

    /** The division the roll plays (null: none held). */
    fun liveRollDivision(): LiveDivision? =
        if (livePerf[AutoTarget.LIVE_REPEAT] > 0.5f) LiveDivision.ofValue(livePerf[AutoTarget.LIVE_DIVISION]) else null

    /**
     * A kill: [band] (0 bass, 1 mids, 2 highs) of the whole mix ([ch] = [MASTER]) or of track strip
     * [ch] cut while [on], switching on the grid's lines both ways.
     */
    fun liveKill(band: Int, on: Boolean, ch: Int = MASTER) {
        if (band !in 0..2) return
        if (ch == MASTER) {
            livePerformance(AutoTarget.liveKill(band), if (on) 1f else 0f)
            return
        }
        if (ch !in 0 until Mixer.CHANNELS || Mixer.isPad(ch)) return
        settleDropIfPassed()
        val kills = _liveFx.value.trackKills
        val now = kills[ch].orEmpty()
        if ((band in now) == on) return
        val target = AutoTarget.macro(ch, AutoTarget.MACRO_KILL_LOW + band)
        val at = gesturePosition(liveGridSteps)
        // Starting where a waiting Drop clears it: not played (see livePerformance).
        if (on && cutByDrop(at)) return
        if (!pressedThenLetGoEarly(target, on, at, true)) takeGesture(target, if (on) 1f else 0f, if (on) 0f else 1f, at)
        val next = if (on) now + band else now - band
        _liveFx.value = _liveFx.value.copy(trackKills = if (next.isEmpty()) kills - ch else kills + (ch to next))
        if (!liveEngine) return
        val packed = target.pack()
        if (on && liveHeld.add(packed)) engineHold(packed, true)
        engineMacro(ch, AutoTarget.MACRO_KILL_LOW + band, if (on) 1f else 0f)
        if (!on && liveHeld.remove(packed)) releaseHold(packed)
    }

    /**
     * A dub « throw »: the whole mix ([ch] = [MASTER]) or track [ch] sent into the reverb ([bus] 0)
     * or the echo (1) for one beat, from the next beat line (written there during a take).
     */
    fun liveThrow(bus: Int, ch: Int = MASTER) {
        if (bus !in 0..1) return
        if (ch == MASTER) {
            livePerformance(AutoTarget.LIVE_THROW_REVERB + bus, 1f)
            livePerformance(AutoTarget.LIVE_THROW_REVERB + bus, 0f)
            return
        }
        if (ch !in 0 until Mixer.CHANNELS || Mixer.isPad(ch)) return
        val target = AutoTarget.macro(ch, AutoTarget.MACRO_THROW_REVERB + bus)
        val at = gesturePosition(if (liveGridSteps > 0) 4 else 0)
        // Pressed and let go at once: the take writes one beat (an on/off lasts at least a beat).
        if (cutByDrop(at)) return  // the waiting Drop would clear it on its line
        takeGesture(target, 1f, 0f, at)
        takeGesture(target, 0f, 1f, at)
        if (!liveEngine) return
        engineMacro(ch, AutoTarget.MACRO_THROW_REVERB + bus, 1f)
        engineMacro(ch, AutoTarget.MACRO_THROW_REVERB + bus, 0f)
    }

    /** A noise riser ([down]: a downlifter) over the project's [com.pocketstudio.model.LiveFxSettings.riserBars], from the next bar line. */
    fun liveRiser(down: Boolean = false) {
        val param = if (down) AutoTarget.LIVE_DOWNLIFTER else AutoTarget.LIVE_RISER
        livePerformance(param, 1f)
        livePerformance(param, 0f)
    }

    /**
     * The one-knob « Montée » (0 rest .. 1): a high-pass rising over the whole mix, more reverb and
     * echo, noise rising under it and, past the middle, rolls getting faster (1/4 to 1/32). Written
     * as one song curve during a take.
     */
    fun setLiveBuildUp(value: Float) = livePerformance(AutoTarget.LIVE_BUILD_UP, value)

    /**
     * « Drop »: on the next bar line, every whole-mix effect back at rest at once (the Montée, held
     * effects, kills, freeze, throws, returns, the tracks' kills); locks are let go. A take writes
     * each of them at rest on that bar.
     */
    fun liveDrop() {
        settleDropIfPassed()
        if (dropAt != null) return  // already armed: it drops on that bar line
        val bar = project.value.stepsPerBar
        val at = gesturePosition(bar)
        val playing = _transport.value.playing
        // Playing, the engine keeps what it holds until the bar line (a song curve does not take
        // over before the drop); stopped, everything is at rest at once.
        liveBackToRest(at, releaseHolds = !playing)
        // One press to the engine (written into a take too: the song drops on the same bar line).
        livePerformance(AutoTarget.LIVE_DROP, 1f)
        livePerformance(AutoTarget.LIVE_DROP, 0f)
        publishLiveFx(dropArmed = playing)
        if (playing) {
            dropAt = at
            // The armed Drop lights until its bar line has passed; then what was pressed meanwhile
            // shows as the engine cut it.
            dropWatch?.cancel()
            dropWatch = viewModelScope.launch {
                while (_transport.value.playing && takePositionNow() < at) kotlinx.coroutines.delay(50)
                settleDrop()
            }
        }
    }

    private var dropWatch: kotlinx.coroutines.Job? = null

    /** On/off effects pressed and waiting for their grid line (packed target → that line, sixteenths). */
    private val livePressLine = HashMap<Int, Double>()

    /**
     * An on/off [target] (an effect held, a kill: [held]) [pressed] for grid line [at], or let go.
     * True when this let-go comes before the line its press waits for: the engine drops both, and
     * so does the take ([com.pocketstudio.model.PerformanceTake.forget]); nothing to write.
     */
    private fun pressedThenLetGoEarly(target: AutoTarget, pressed: Boolean, at: Double?, held: Boolean): Boolean {
        val packed = target.pack()
        if (!held) return false
        if (pressed) {
            if (at != null) livePressLine[packed] = at else livePressLine.remove(packed)
            return false
        }
        val line = livePressLine.remove(packed) ?: return false
        if (!_transport.value.playing || takePositionNow() >= line) return false
        performance?.forget(target, line)
        return true
    }

    /** The bar line a Drop waits for (sixteenths since play), null: none waiting. */
    private var dropAt: Double? = null

    /**
     * A press starting at [at] (sixteenths) is cleared by the Drop waiting: it would be written on
     * the Drop's beat or later (the nearest beat), where everything is at rest.
     */
    private fun cutByDrop(at: Double): Boolean = dropAt?.let { at >= it - 2.0 } == true

    /** A gesture comes after the Drop's bar line, before the watch saw it pass: settled first. */
    private fun settleDropIfPassed() {
        val at = dropAt ?: return
        if (takePositionNow() >= at) settleDrop()
    }

    /**
     * The Drop's bar line has passed: the engine cleared everything there, what was pressed
     * between the Drop and that line too. The page shows it so, a take writes it at rest on that
     * line (as heard), and the engine's holds are let go (song curves drive them again).
     */
    private fun settleDrop() {
        val at = dropAt ?: return
        dropAt = null
        dropWatch?.cancel()
        dropWatch = null
        liveBackToRest(at, releaseHolds = true)
        publishLiveFx(dropArmed = false)
    }

    private fun takePositionNow(): Double = if (NativeEngine.isAvailable) NativeEngine.transportPosition() else takeClockForTest.toDouble()

    /**
     * « Tout remettre »: every live effect back at rest now (one command to the engine: the whole
     * mix's, the returns, the tracks' kills and choppers, the 303 back to its saved settings),
     * locks let go; written into a take as it is heard.
     */
    fun liveResetAll() {
        settleDropIfPassed()
        // A Drop still waiting is cancelled (the engine's reset drops it too): nothing more happens
        // on its bar line, and a take has everything at rest from now rather than from there.
        dropAt?.let { at ->
            dropAt = null
            dropWatch?.cancel()
            dropWatch = null
            performance?.dropCancelled(at, takePosition())
        }
        livePressLine.clear()
        liveBackToRest(null, releaseHolds = true)
        livePerformance(AutoTarget.LIVE_RESET_ALL, 1f)
        livePerformance(AutoTarget.LIVE_RESET_ALL, 0f)
        _liveChops.value.toList().forEach { liveTrackChop(it, false) }
        _liveAcid.value.keys.toList().forEach { resetLiveAcid(it) }
        publishLiveFx(dropArmed = false)
    }

    /**
     * The whole mix's effects, returns and tracks' kills at rest in the ViewModel (the engine resets
     * its own with one command), each written into a take at [at] (null: as heard now); holds let go.
     */
    private fun liveBackToRest(at: Double?, releaseHolds: Boolean) {
        val position = at ?: takePosition()
        // Each at rest at once: written as a jump (the Montée stays up to the Drop's bar line).
        for (param in AutoTarget.LIVE_GESTURES) {
            val rest = AutoTarget.liveRest(param)
            if (livePerf[param] == rest) continue
            takeGesture(AutoTarget.live(param), rest, livePerf[param], position, jump = true)
            livePerf[param] = rest
        }
        _liveReturns.value.forEachIndexed { bus, v ->
            if (v != 0.5f) takeGesture(AutoTarget.live(AutoTarget.LIVE_REVERB_RETURN + bus), 0.5f, v, position, jump = true)
        }
        _liveReturns.value = listOf(0.5f, 0.5f)
        _liveFx.value.trackKills.forEach { (ch, bands) ->
            bands.forEach { b -> takeGesture(AutoTarget.macro(ch, AutoTarget.MACRO_KILL_LOW + b), 0f, 1f, position) }
        }
        _liveFx.value = _liveFx.value.copy(locks = emptySet(), trackKills = emptyMap())
        if (releaseHolds && liveEngine) {
            val held = liveHeld.filter { (it shr 16) == AutoTarget.LIVE || ((it shr 16) == AutoTarget.MACRO && (it and 0xFF) in AutoTarget.MACRO_KILL_LOW..AutoTarget.MACRO_KILL_HIGH) }
            liveHeld.removeAll(held.toSet())
            held.forEach(::releaseHold)
        }
        publishLiveFx()
    }

    /**
     * Leaving the Live page: nothing it set stays on unseen. The tracks muted with M play again; the
     * whole-mix effects (the Montée, the DJ filter, what the lock kept), the returns, the tracks' kills and choppers go back to rest
     * (written into a take as heard, at once); a Drop already waiting still drops on its bar line.
     */
    fun leaveLive() {
        // Lot 4b: a cell recording keeps what was played (as if touched again).
        stopCellRecording()
        // M of the Live page: heard again (it was never written in the project, nothing else shows it).
        _liveMuted.value.toList().forEach(::toggleLiveMute)
        _liveFx.value.locks.toList().forEach { setLiveLock(it, false) }
        for (param in AutoTarget.LIVE_GESTURES) {
            if (AutoTarget.isTrigger(param)) continue
            val rest = AutoTarget.liveRest(param)
            if (livePerf[param] != rest) livePerformance(param, rest)
        }
        for (bus in 0..1) if (_liveReturns.value[bus] != 0.5f) setLiveReturn(bus, 0.5f)
        _liveFx.value.trackKills.forEach { (ch, bands) -> bands.forEach { liveKill(it, false, ch) } }
        _liveChops.value.toList().forEach { liveTrackChop(it, false) }
        // The 303 as the page's sliders left it: back to the sound saved (Sons › Acid 303 shows it).
        _liveAcid.value.keys.toList().forEach(::resetLiveAcid)
    }

    /**
     * « Verrou »: a locked whole-mix effect stays as it is when let go (the DJ filter where the
     * finger left it, a held effect on) until unlocked; unlocked, it goes back to its rest.
     */
    fun setLiveLock(param: Int, locked: Boolean) {
        if (param !in AutoTarget.LIVE_GESTURES || AutoTarget.isTrigger(param)) return
        settleDropIfPassed()
        val locks = _liveFx.value.locks
        if ((param in locks) == locked) return
        _liveFx.value = _liveFx.value.copy(locks = if (locked) locks + param else locks - param)
        if (!locked) {
            when (param) {
                AutoTarget.LIVE_REPEAT -> liveRoll(null)
                AutoTarget.LIVE_FILTER, AutoTarget.LIVE_RESONANCE -> {
                    livePerformance(AutoTarget.LIVE_FILTER, AutoTarget.liveRest(AutoTarget.LIVE_FILTER))
                    livePerformance(AutoTarget.LIVE_RESONANCE, AutoTarget.liveRest(AutoTarget.LIVE_RESONANCE))
                }
                else -> livePerformance(param, AutoTarget.liveRest(param))
            }
        }
    }

    /** The Live page's effect settings (grid, release effect, lengths), kept with the project (no undo step). */
    fun setLiveFxSettings(settings: com.pocketstudio.model.LiveFxSettings) {
        val s = settings.sanitized()
        if (s == project.value.liveFx) return
        session.editQuietly { it.copy(liveFx = s) }
        pushLiveFxSettings(project.value)
    }

    /** The settings to the engine (an export's too: it is part of the project's description). */
    private fun pushLiveFxSettings(p: Project) {
        if (!NativeEngine.isAvailable) return
        p.liveFx.engineParams().forEach { (param, v) -> NativeEngine.setPerformance(param, v) }
    }

    private val _liveChops = MutableStateFlow<Set<Int>>(emptySet())
    /** Mixer channels whose « Hachoir de voie » is held on the Live page (until let go or Stop, not saved). */
    val liveChops: StateFlow<Set<Int>> = _liveChops.asStateFlow()

    /** « Hachoir de voie »: track strip [ch] chopped in sixteenths while held (written during a take). */
    fun liveTrackChop(ch: Int, on: Boolean) {
        if (ch !in 0 until Mixer.CHANNELS || Mixer.isPad(ch) || ch == MASTER || (ch in _liveChops.value) == on) return
        takeGesture(AutoTarget.macro(ch, AutoTarget.MACRO_CHOP), if (on) 1f else 0f, if (on) 0f else 1f)
        _liveChops.value = if (on) _liveChops.value + ch else _liveChops.value - ch
        if (!liveEngine) return
        val target = AutoTarget.macro(ch, AutoTarget.MACRO_CHOP).pack()
        if (on && liveHeld.add(target)) engineHold(target, true)
        engineMacro(ch, AutoTarget.MACRO_CHOP, if (on) 1f else 0f)
        if (!on && liveHeld.remove(target)) releaseHold(target)
    }

    /** Settings a take moved (packed targets): held in the engine to the take's end, as written. */
    private val takeHeld = HashSet<Int>()
    internal val takeHeldForTest: Set<Int> get() = takeHeld

    /** Let go of [packed] in the engine unless something else still holds it (a finger, the Live page, a take). */
    private fun releaseHold(packed: Int) {
        if (!liveEngine || packed in liveHeld || packed in takeHeld || heldSettings.any { it.pack() == packed }) return
        engineHold(packed, false)
    }

    /** The take ended: what it held goes back to its lanes. */
    private fun releaseTakeHolds() {
        val held = takeHeld.toList()
        takeHeld.clear()
        held.forEach(::releaseHold)
    }

    /** Stop: the grid, the mutes and the gestures of the Live page end; the project's sound comes back. */
    private fun endLiveGestures() {
        endPerformanceOnStop()
        _liveGrid.value = null
        _liveClock.value = -1
        stagedFrom.fill(null)
        _liveMuted.value = emptySet()
        _liveAcid.value = emptyMap()
        // The whole-mix effects and the track choppers at rest (also where song curves left them).
        val curves = project.value.automation.filter { it.hasPoints }.map { it.target.kind }.toSet()
        if (liveEngine) {
            val held = liveHeld.toList()
            liveHeld.clear()
            held.forEach(::releaseHold)
            // Always (it is cheap): one command, every live effect at rest, the kills, freeze and
            // throws of the buses too, and a Drop still waiting (the engine also settles it on Stop).
            enginePerformance(com.pocketstudio.model.LiveFxSettings.ENGINE_RESET_ALL, 1f)
            enginePerformance(com.pocketstudio.model.LiveFxSettings.ENGINE_RESET_ALL, 0f)
            AutoTarget.LIVE_GESTURES.forEach { enginePerformance(it, AutoTarget.liveRest(it)) }
            for (bus in 0..1) engineBusReturn(bus, 1f)
            if (AutoTarget.MACRO in curves || _liveChops.value.isNotEmpty()) {
                for (ch in Mixer.TRACK_STRIPS) if (ch != MASTER) engineMacro(ch, AutoTarget.MACRO_CHOP, 0f)
            }
        }
        liveHeld.clear()
        livePerf.indices.forEach { livePerf[it] = AutoTarget.liveRest(it) }
        livePressLine.clear()
        dropWatch?.cancel()
        dropAt = null
        _liveFx.value = LiveFxUi()
        _liveChops.value = emptySet()
        if (_liveReturns.value.any { it != 0.5f }) _liveReturns.value = listOf(0.5f, 0.5f)
    }

    /** Stopped: the transport starts on [scene] (shown), the tracks outside [mask] silent from the first step. */
    private fun startLive(scene: Int, mask: Int) {
        if (scene != project.value.scene) session.editQuietly { it.switchScene(scene) }
        _sessionUi.value = SessionUi()
        syncEngine()
        heardScene = project.value.scene
        val others = LiveSlots.ALL and mask.inv()
        // Armed before ▶: they take effect on the very first step.
        if (others != 0 && NativeEngine.isAvailable) NativeEngine.armLaunch(others, launchSteps(), -1)
        toggleTransport(songStep = aloneSongStep())
        if (others != 0) _liveGrid.value = liveNow().armed(others, -1, launchSteps())
        watchLaunches()
    }

    /** During the song (or a scene waiting to take over): the grid takes over, what was armed is dropped. */
    private fun leaveSongForLive() {
        var ui = _sessionUi.value
        if (ui.songIndex < 0 && ui.pending == null && !ui.ending) return
        // A swap the 40 ms watch has not seen yet: the part it brought in is what plays.
        if (NativeEngine.isAvailable && (ui.pending != null || ui.ending) && NativeEngine.sceneSwaps() != swapsSeen) {
            swapsSeen = NativeEngine.sceneSwaps()
            onSceneSwapped()
            if (!_transport.value.playing) return  // the song just ended
            ui = _sessionUi.value
        }
        dropAloneEnd(); if (NativeEngine.isAvailable) NativeEngine.leaveSong()
        _sessionUi.value = SessionUi()
        // The part playing as the engine plays it (exact starts): what the grid and a take go on from.
        val part = project.value.song.getOrNull(ui.songIndex)
        val g = if (part != null && NativeEngine.isAvailable) gridOfPart(underWay(part), part.scene, liveTransportStep(), slotStatesNow()) else liveNow()
        partOffset = 0
        _liveGrid.value = g.cancelled(LiveSlots.ALL)
        AppLog.add("Live : le morceau ne suit plus ses parties")
    }

    /** [mask]'s slots take [scene]'s part (staged now) or stop (-1) on the next launch line. */
    private fun armSlots(mask: Int, scene: Int) {
        stopAllArmed = false
        val p = project.value
        if (NativeEngine.isAvailable) {
            if (scene >= 0) {
                NativeEngine.setStaging(true)
                if (mask == LiveSlots.ALL) pushPart(p, scene, null)
                else for (k in 0 until LiveSlots.COUNT) if (mask and (1 shl k) != 0) pushSlot(p, k, scene)
                NativeEngine.setStaging(false)
            }
            NativeEngine.armLaunch(mask, launchSteps(), scene, launchGraceSteps())
        }
        for (k in 0 until LiveSlots.COUNT) if (mask and (1 shl k) != 0) stagedFrom[k] = p.takeIf { scene >= 0 }
        _liveGrid.value = liveNow().armed(mask, scene, launchSteps())
        watchLaunches()
    }

    /**
     * Slot [slot]'s part of [scene] to the engine (the waiting slot while staging, else the playing
     * one): its notes or clip, its per-scene curves and effects that play in some scenes only.
     */
    private fun pushSlot(p: Project, slot: Int, scene: Int) {
        if (!NativeEngine.isAvailable) return
        pushingPart = true
        try {
            val view = p.sceneView(scene)
            NativeEngine.setSlotOffset(slot, 0)  // a pad starts its part from the start
            when (slot) {
                LiveSlots.DRUMS -> pushDrumPattern(view.drums)
                LiveSlots.ACID -> {
                    NativeEngine.setAcidLength(view.acid.length)
                    view.acid.steps.forEachIndexed { i, st -> NativeEngine.setAcidStep(i, st.pack()) }
                }
                LiveSlots.REMIX -> NativeEngine.setRemixCell(p.remixCellOf(scene))
                in LiveSlots.AUDIO until LiveSlots.AUDIO + 4, in LiveSlots.AUDIO2 until LiveSlots.AUDIO2 + AudioTrack.MAX - 4 -> {
                    val id = LiveSlots.audioOf(slot)!!
                    NativeEngine.setAudioOn(id, audioPlays(p, id, null, scene))
                    p.audioTracks.firstOrNull { it.id == id }?.clip?.let { NativeEngine.setAudioLoop(id, it.engineLoopSteps(p.sceneSteps(scene), p.tempoBpm)) }
                }
                else -> view.instrumentTracks.firstOrNull { it.id == slot - LiveSlots.INST }?.let { pushNotes(it.notes, it.id) }
            }
            p.automation.forEachIndexed { i, lane ->
                val owner = if (lane.target.kind == AutoTarget.ACID) LiveSlots.ACID else liveSlotOfChannel(lane.target.ch)
                if (lane.mode == AutomationLane.PER_SCENE && owner == slot && lane.target.kind != AutoTarget.BUS_PARAM) {
                    lane.valuesFor(scene).forEachIndexed { step, v -> NativeEngine.setAutomationPoint(i, step, v) }
                }
            }
            // « Joue dans » of every strip of the track (the drums: their pads with their own effects too).
            for (ch in slotStrips(p, slot)) insertOnCommands(p.insertsOf(ch), scene) { s, on -> NativeEngine.setInsertOn(ch, s, on) }
        } finally {
            pushingPart = false
        }
    }

    /** The mixer strips in use whose sound is grid slot [slot]'s track (the drums: channel 0 and the pads' own strips). */
    internal fun slotStrips(p: Project, slot: Int): List<Int> = usedStrips(p).filter { liveSlotOfChannel(it) == slot }.sorted()

    /**
     * The 303 launched on [scene] (a pad or a row): its knobs that no lane drives there go back to
     * the project's settings, as the song's part does ([pushAcid] with the knobs driven kept); those
     * moved on the Live page stay where the fingers left them. Without it a knob stays where the
     * last scene's curve left it.
     */
    private fun acidSettingsOnLaunch(p: Project, scene: Int) {
        if (!liveEngine || NativeEngine.isCapturing) return
        val keep = p.acidKnobsDriven(scene, inSong = false)
        val moved = _liveAcid.value
        p.acid.sound.values().forEachIndexed { i, v ->
            if (i in keep || i in moved) return@forEachIndexed
            liveCommandsForTest?.add("acid $i $v")
            if (NativeEngine.isAvailable) NativeEngine.setAcidParam(i, v)
        }
    }

    private fun liveSlotOfChannel(ch: Int): Int? = when {
        ch == 0 || Mixer.isPad(ch) -> LiveSlots.DRUMS
        ch == 1 -> LiveSlots.ACID
        ch == 2 -> LiveSlots.INST
        ch == 3 -> LiveSlots.REMIX
        ch in 5..11 -> LiveSlots.INST + ch - 4
        else -> AudioTrack.ofChannel(ch)?.let(LiveSlots::audio)
    }

    /**
     * The engine launched [slot] on [scene] (-1: stopped) at transport [step]. A part staged before
     * its scene was edited gets the edits now; every column on one scene again makes it the scene
     * heard, and the screens show it.
     */
    private fun onLaunched(slot: Int, scene: Int, step: Int) {
        if (!_transport.value.playing || slot !in 0 until LiveSlots.COUNT) return
        val was = liveNow()
        val g = was.launched(slot, scene, step, project.value.liveColumnsMask)
        _liveGrid.value = g
        if (_take.value.running) performance?.launched(slot, scene, step)
        val p = project.value
        val from = stagedFrom[slot]
        stagedFrom[slot] = null
        if (scene >= 0 && scene == p.scene && from != null && from !== p) pushSlot(p, slot, scene)
        if (slot == LiveSlots.ACID && scene >= 0) acidSettingsOnLaunch(p, scene)
        // Every track brought to another scene pad by pad: the master and the buses follow that
        // row too (a whole row launched brought its own with it), as the song's part plays them.
        if (g.row != was.row && was.pendingRow != g.row) pushRowMaster(p, g.row)
        if (!g.diverged && !g.hasPending) {
            heardScene = g.row
            if (g.row != project.value.scene && g.row in project.value.allScenes.indices) session.editQuietly { it.switchScene(g.row) }
            if (NativeEngine.isAvailable) swapsSeen = NativeEngine.sceneSwaps()
        }
        // « ■ Tout » (4A): its last block stopped on the line, the transport stops there too.
        if (stopAllArmed && !g.hasPending) {
            stopAllArmed = false
            AppLog.add("■ Tout : tout est arrêté, la lecture aussi")
            toggleTransport(songStep = aloneSongStep())
        }
    }

    internal fun liveLaunchedForTest(slot: Int, scene: Int, step: Int) = onLaunched(slot, scene, step)

    /** The master's and buses' part of scene [scene] (« Joue dans » of the master, their per-scene curves) to the engine. */
    private fun pushRowMaster(p: Project, scene: Int) {
        liveCommandsForTest?.add("master $scene")
        if (!NativeEngine.isAvailable) return
        insertOnCommands(p.insertsOf(MASTER), scene) { s, on -> NativeEngine.setInsertOn(MASTER, s, on) }
        p.automation.forEachIndexed { i, lane ->
            if (lane.mode == AutomationLane.PER_SCENE && laneSlot(lane.target) == null) {
                lane.valuesFor(scene).forEachIndexed { step, v -> NativeEngine.setAutomationPoint(i, step, v) }
            }
        }
    }

    private val launchBuf = IntArray(LiveSlots.COUNT * 3 * 4)

    /** Reads the launches the engine made since the last look ([apply] false: forgets them). */
    private fun drainLaunches(apply: Boolean = true) {
        if (!NativeEngine.isAvailable) return
        var total = 0
        while (true) {
            val n = NativeEngine.drainLaunchEvents(launchBuf)
            if (apply) for (i in 0 until n) onLaunched(launchBuf[i * 3], launchBuf[i * 3 + 1], launchBuf[i * 3 + 2])
            total += n
            if (n < launchBuf.size / 3) break
        }
        // Its queue full (the app asleep), some were lost: the engine's own state says where each slot is.
        if (apply && total >= 256) resyncLiveFromEngine()
    }

    private fun resyncLiveFromEngine() {
        val buf = IntArray(NativeEngine.SLOTS * 3)
        NativeEngine.slotStates(buf)
        val g = liveNow()
        _liveGrid.value = g.copy(slots = List(LiveSlots.COUNT) { k ->
            val tag = buf[k * 3]
            val pending = buf[k * 3 + 1]
            com.pocketstudio.model.LiveSlot(
                playing = if (tag == NativeEngine.ROW_TAG) g.row else tag,
                pending = pending.takeIf { it != NativeEngine.NO_LAUNCH },
                start = buf[k * 3 + 2],
            )
        })
    }

    private var launchWatch: kotlinx.coroutines.Job? = null

    /** Follows the engine's launches while some wait (also with the screen off). */
    private fun watchLaunches() {
        if (!NativeEngine.isAvailable || launchWatch?.isActive == true) return
        launchWatch = viewModelScope.launch {
            while (_transport.value.playing && _liveGrid.value?.hasPending == true) {
                drainLaunches()
                kotlinx.coroutines.delay(30)
            }
        }
    }

    /** Polls the grid's clock and launches about 30 times a second while the Live page is shown. */
    suspend fun pollLiveGrid() {
        if (!NativeEngine.isAvailable) return
        while (true) {
            val step = if (_transport.value.playing) NativeEngine.transportStep() else -1
            if (step != _liveClock.value) _liveClock.value = step
            if (_transport.value.playing) drainLaunches()
            awaitMovingStep()
        }
    }

    // --- « Enregistrer la performance »: the Live page's play written into the song ------------

    private val _take = MutableStateFlow<com.pocketstudio.app.live.TakeUi>(com.pocketstudio.app.live.TakeUi.Ready)
    /** The ● of the Live page: ready, armed, recording, writing, done. */
    val take: StateFlow<com.pocketstudio.app.live.TakeUi> = _take.asStateFlow()

    private val _takeAppend = MutableStateFlow(false)
    /** The take replaces the song (false, the default) or comes after it (« Ajouter à la suite »). */
    val takeAppend: StateFlow<Boolean> = _takeAppend.asStateFlow()

    fun setTakeAppend(append: Boolean) {
        val p = project.value
        // Armed with a full song: « Ajouter à la suite » could write nothing; it stays « Remplacer ».
        if (append && _take.value is com.pocketstudio.app.live.TakeUi.Armed && performance != null && songFullForTake(p)) {
            _notice.value = tr("Le morceau est plein : choisis « Nouvelle version » pour enregistrer.")
            return
        }
        _takeAppend.value = append
        // Armed: the take's song position moves with the choice (the song's end, or its start).
        if (_take.value !is com.pocketstudio.app.live.TakeUi.Armed || performance == null) return
        performanceAppend = append && p.song.isNotEmpty()
        // C18-live-14: what the song already holds counts only when the take comes after it.
        performancePartsUsed = (if (performanceAppend) p.song.size else 0) + 1
        val start = performance?.start ?: return
        if (NativeEngine.isAvailable && NativeEngine.songMarkStep() < start) NativeEngine.markSong(p.liveLaunchSteps(taking = true), if (performanceAppend) p.song.sumOf { p.partSteps(it) } else 0)
    }

    /** No room after song [p] for a take « à la suite » (its parts all used). */
    private fun songFullForTake(p: Project): Boolean = p.song.isNotEmpty() && p.song.size >= SongPart.MAX_PARTS

    /**
     * How late after a launch line a tap still launches on it (in steps): what is heard lags what
     * is rendered by the output latency, and a finger on the « one » lands a little after it.
     * At most half the quantum (a tap late in the bar always waits for the next line).
     */
    private fun launchGraceSteps(): Double {
        val latencyMs = Metrics.streamInfo.value.outputLatencyMs.takeIf { it > 0 } ?: 0.0
        return launchGrace(latencyMs, project.value.tempoBpm, launchSteps())
    }

    /** The steps a launch waits for now: « Lancer à », whole bars during a take (it writes whole-bar parts). */
    private fun launchSteps(): Int = project.value.liveLaunchSteps(_take.value.running)

    /** True while a take is armed or recording: Annuler waits for its end. */
    val performanceTaking: Boolean get() = _take.value.running

    private var performance: com.pocketstudio.model.PerformanceTake? = null
    private var performanceBefore: Project? = null
    private var performanceDepth = 0
    private var performanceAppend = false
    /** Launches of the take counted for its parts (the song holds 128). */
    private var performanceParts = 0
    /** 256-bar stretches of the take counted for its parts (a part lasts 256 bars at most). */
    private var performanceStretch = 0
    /** Song parts the take uses so far (the song's before it, when appending). */
    private var performancePartsUsed = 0
    private var performanceJob: kotlinx.coroutines.Job? = null

    /** Tests (no engine): the transport step the take's clock reads. */
    internal var takeClockForTest = -1

    /** Tests: what the phone's notification was last told (REC, its chronometer). */
    internal var playbackShownForTest = PlaybackStatus()
        private set

    /** Transport steps since play (-1 stopped or counting in). */
    private fun takeClock(): Int = if (NativeEngine.isAvailable) NativeEngine.transportStep() else takeClockForTest

    /** Where a gesture lands in the take: what is heard lags what is rendered by the output latency. */
    private fun takePosition(): Double {
        if (!NativeEngine.isAvailable) return takeClockForTest.toDouble()
        val latencyMs = Metrics.streamInfo.value.outputLatencyMs.takeIf { it > 0 } ?: 0.0
        return NativeEngine.transportPosition() - latencyMs / 1000.0 * project.value.tempoBpm / 15.0
    }

    /** ●: armed for the next launch line (stopped: the scene shown starts now); ■ Fin during the take; armed: cancelled. */
    fun togglePerformance() {
        when (_take.value) {
            is com.pocketstudio.app.live.TakeUi.Armed -> cancelPerformance()
            is com.pocketstudio.app.live.TakeUi.Recording -> finishPerformance(performanceEndHeard(takePosition()))
            is com.pocketstudio.app.live.TakeUi.Writing -> Unit
            else -> armPerformance()
        }
    }

    private fun armPerformance() {
        if (_recording.value || _audioRecording.value != null) return
        val p = project.value
        val append = _takeAppend.value && p.song.isNotEmpty()
        val base = if (append) p.song.sumOf { p.partSteps(it) } else 0
        if (append && songFullForTake(p)) {
            _notice.value = tr("Le morceau est plein : choisis « Nouvelle version » pour enregistrer.")
            return
        }
        if (append && base / p.stepsPerBar + 1 > effectsEndBar(p)) {
            _notice.value = tr("Le morceau dépasse la mesure %d : à la suite, seuls les lancements seront enregistrés, pas les effets.", effectsEndBar(p))
        }
        performanceBefore = p
        performanceDepth = session.undoDepth
        performanceAppend = append
        performanceParts = 0
        performanceStretch = 0
        performancePartsUsed = (if (append) p.song.size else 0) + 1
        val q = p.liveLaunchSteps(taking = true)
        val start = if (!_transport.value.playing) {
            // Marked before ▶ (the transport's start keeps it): the take's song position is there from step 0.
            if (NativeEngine.isAvailable) NativeEngine.markSong(q, base)
            launchRow(p.scene)  // the scene shown starts now; the take with it
            0
        } else {
            leaveSongForLive()
            if (NativeEngine.isAvailable) NativeEngine.markSong(q, base)
            nextLaunchStep(takeClock(), q)
        }
        performance = com.pocketstudio.model.PerformanceTake(start, liveNow(), p.liveColumnsMask, id = java.util.UUID.randomUUID().toString())
        performancePadTaps = ArrayList()
        // C18-live-03: the pads still waiting for their line too: they are heard during the take.
        performancePadsAtStart = if (livePadsSoundingForTest != null || NativeEngine.isAvailable) padsSoundingNow()
            else _liveStates.value.withIndex().filter { it.value != 0 }.map { it.index }.toSet()
        performancePadsHeld = padsHeld
        _take.value = com.pocketstudio.app.live.TakeUi.Armed(start, (start - takeClock().coerceAtLeast(0)).coerceAtLeast(0))
        AppLog.add("Live : prise armée (mesure ${start / p.stepsPerBar + 1}${if (append) ", à la suite" else ""})")
        watchPerformance()
    }

    // « Notes » on the Live page: an instrument track played live, written into a take on the sixteenth.

    /** [early]: pressed while the take was still armed, a hair before its first step. */
    private class LiveHeld(val at: Double, val velocity: Float, val early: Boolean = false)
    private val liveKeysHeld = HashMap<Long, LiveHeld>()
    private fun liveKey(id: Int, pitch: Int): Long = id.toLong() shl 8 or pitch.toLong()

    /** Tests: the grid's state as the take reads it (null: [liveGrid]). */
    internal fun liveNoteHeldForTest(id: Int, pitch: Int): Boolean = liveKeysHeld.containsKey(liveKey(id, pitch))

    /**
     * A key down on the Live page's « Notes »: it sounds on instrument track [id]; while a take
     * records, it is held until let go, then written into the scene the track plays.
     */
    fun liveNoteOn(id: Int, pitch: Int, velocity: Float) {
        if (project.value.instrumentTracks.none { it.id == id }) return
        if (_cellRecording.value?.key == com.pocketstudio.model.SongPart.ACID) return acidKeyOn(pitch, velocity)
        if (NativeEngine.isAvailable) NativeEngine.synthNoteOn(pitch, velocity, id)
        playedNoteOn(id, pitch, velocity)
        liveNoteTaken(id, pitch, velocity)
    }

    fun liveNoteOff(id: Int, pitch: Int) {
        if (acidKeyOff(pitch)) return
        if (NativeEngine.isAvailable) NativeEngine.synthNoteOff(pitch, id)
        playedNoteOff(id, pitch)
        liveNoteReleased(id, pitch)
    }

    /**
     * A key down (on the Live page's keys or a MIDI keyboard, already sounding) into what records
     * it: the cell recording of its track, the performance take.
     */
    private fun liveNoteTaken(id: Int, pitch: Int, velocity: Float) {
        if (_cellRecording.value?.key == com.pocketstudio.model.SongPart.inst(id)) cellHeld[liveKey(id, pitch)] = LiveHeld(playedClock(), velocity)
        // C18T-80: the take's first beat may be there before the 100 ms watch saw it.
        if (_take.value is com.pocketstudio.app.live.TakeUi.Armed) tickPerformance()
        val t = performance ?: return
        val at = takePosition()
        when (_take.value) {
            is com.pocketstudio.app.live.TakeUi.Recording -> liveKeysHeld[liveKey(id, pitch)] = LiveHeld(at, velocity)
            is com.pocketstudio.app.live.TakeUi.Armed -> if (at >= t.start - LIVE_EARLY_STEPS) liveKeysHeld[liveKey(id, pitch)] = LiveHeld(at, velocity, early = true)
            else -> Unit
        }
    }

    private fun liveNoteReleased(id: Int, pitch: Int) {
        cellHeld.remove(liveKey(id, pitch))?.let { h -> cellNoteEnded(id, pitch, h, playedClock()) }
        val held = liveKeysHeld.remove(liveKey(id, pitch)) ?: return
        endLiveNote(id, pitch, held, takePosition())
    }

    /** A key of the take let go at [to]: written; one pressed a hair before the take starts with it, or is left out when the take did not start. */
    private fun endLiveNote(id: Int, pitch: Int, held: LiveHeld, to: Double) {
        if (!held.early) return writeLiveNote(id, pitch, held.at, to, held.velocity)
        if (_take.value is com.pocketstudio.app.live.TakeUi.Armed) tickPerformance()
        val start = performance?.start ?: return
        if (_take.value !is com.pocketstudio.app.live.TakeUi.Recording || held.at < start - LIVE_EARLY_STEPS) return
        writeLiveNote(id, pitch, maxOf(held.at, start.toDouble()), to, held.velocity)
    }

    /** Step 7b: the keys held on the 303 while its cell records, the last one sounding. */
    private val acidKeys = ArrayList<Int>()

    /** Step 7b: a key of Live › Notes while a 303 cell records: it sounds on the 303 and goes into the cell. */
    private fun acidKeyOn(pitch: Int, velocity: Float) {
        acidKeys.remove(pitch); acidKeys += pitch
        if (NativeEngine.isAvailable) NativeEngine.acidLiveNote(pitch, velocity)
        cellHeld[liveKey(LiveCells.ACID_TRACK, pitch)] = LiveHeld(playedClock(), velocity)
    }

    /** A key let go on the 303 (false: not one of its keys): the one still held under it sounds again, sliding. */
    private fun acidKeyOff(pitch: Int): Boolean {
        if (!acidKeys.remove(pitch)) return false
        if (NativeEngine.isAvailable) NativeEngine.acidLiveNote(acidKeys.lastOrNull() ?: -1)
        cellHeld.remove(liveKey(LiveCells.ACID_TRACK, pitch))?.let { h -> cellNoteEnded(LiveCells.ACID_TRACK, pitch, h, playedClock()) }
        return true
    }

    private fun acidKeysOff() {
        if (acidKeys.isEmpty()) return
        acidKeys.clear()
        if (NativeEngine.isAvailable) NativeEngine.acidLiveNote(-1)
    }

    /** MIDI keys down, each with the track it started on (its release goes there, as the engine's). */
    private val midiKeyTrack = HashMap<Int, Int>()

    // --- Lot 4b: an empty cell of the Live grid filled from the Live page (Benjamin's n° 9) ---

    private val _cellRecording = MutableStateFlow<com.pocketstudio.app.live.CellRecording?>(null)
    /** The empty cell recording what is played (« Jouer et enregistrer ici »), null: none. */
    val cellRecording: StateFlow<com.pocketstudio.app.live.CellRecording?> = _cellRecording.asStateFlow()
    private val cellNotes = ArrayList<com.pocketstudio.model.PlayedMemory.KeptNote>()
    private val cellHits = ArrayList<com.pocketstudio.model.PlayedMemory.KeptHit>()
    private val cellHeld = HashMap<Long, LiveHeld>()
    /** Where the cell was armed, on the clock of [playedClock] (the engine's own while it plays). */
    private var cellArmedAt = 0.0

    /**
     * « Jouer et enregistrer ici »: cell ([key], [scene]), empty, records what is played on Live ›
     * Notes (its instrument track) or on the drum pads until it is touched again ([stopCellRecording]);
     * no maximum length. Stopped: the brick's row starts, so there is a beat to play on. The times
     * are the engine's transport position (counted in frames on the audio thread, read here).
     */
    fun recordCell(key: String, scene: Int) {
        val p = project.value
        if (!com.pocketstudio.model.LiveCells.canRecord(key) || scene !in 0 until Scene.MAX || p.cellHasContent(key, scene)) return
        // C18-live-96: a sound being placed or recorded, or a voice being sung: said, never a silent touch.
        val preparing = _sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording
        if (_audioRecording.value != null || (preparing && LiveCells.kindOf(key) == LiveCells.Kind.AUDIO)) {
            _notice.value = tr("Un son est encore en train d'être posé ou enregistré : réessaie dans un instant.")
            return
        }
        if (_cellRecording.value != null) stopCellRecording()
        // A new brick (a row past the last one) has nothing to play yet: the current brick gives the beat.
        if (!_transport.value.playing) launchRow(if (scene in p.allScenes.indices) scene else p.scene)
        cellNotes.clear(); cellHits.clear(); cellHeld.clear()
        // A MIDI keyboard plays the selected track: the cell's, so its keys go into the cell too.
        key.removePrefix("inst:").toIntOrNull()?.takeIf { key.startsWith("inst:") }?.let(::selectTrack)
        cellArmedAt = playedClock()
        val rec = com.pocketstudio.app.live.CellRecording(key, scene)
        _cellRecording.value = rec
        if (LiveCells.kindOf(key) == LiveCells.Kind.AUDIO) recordAudioCell(rec)
        AppLog.add("Live : case $key ${Scene.NAMES.getOrElse(scene) { "?" }} en enregistrement")
    }

    /** Step 7b: the microphone of the audio cell recording (null: none). Each recording has its own (C18-live-90). */
    private var cellMic: CellMicrophone? = null
    /** Tests: the take an audio cell « records » instead of the microphone, and the step its first frame is heard at. */
    internal var cellMicForTest: Pair<Pcm, Double>? = null

    /**
     * Step 7b: « Jouer et enregistrer ici » on an audio cell: the microphone until the cell is touched
     * again, as it is (no silence cut: the take stays on the beat), its first frame placed on the
     * transport as heard (the input's share of the measured round trip taken off). Then, as notes:
     * from the bar line of the first sound, whole bars, the clip of that cell (one undo step).
     */
    private fun recordAudioCell(rec: com.pocketstudio.app.live.CellRecording) {
        val p = project.value
        val perSecond = p.tempoBpm / 15.0  // sixteenths a second
        val longest = LiveCells.maxBars(rec.key, p.stepsPerBar) * p.stepsPerBar / perSecond
        if (cellMicForTest != null) return  // placed when the cell is touched again (stopCellRecording)
        val mic = CellMicrophone(keepSeconds = (longest + 8).toInt().coerceIn(10, MAX_AUDIO_SECONDS)).also { cellMic = it }
        val inputMs = Metrics.roundTripMs.value?.let { (it - Metrics.streamInfo.value.outputLatencyMs.coerceAtLeast(0.0)).coerceAtLeast(0.0) } ?: 0.0
        viewModelScope.launch {
            var startStep = Double.NaN
            val heard = try {
                withContext(Dispatchers.IO) {
                    mic.record { sec -> if (startStep.isNaN()) startStep = playedClock() - sec * perSecond - inputMs / 1000.0 * perSecond }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Throwable) {
                // Out of memory included: a long take holds a lot.
                if (e !is Exception && e !is OutOfMemoryError) throw e
                AppLog.add("Live : micro de la case indisponible (${e.message})")
                if (cellMic === mic) cellMic = null
                if (_cellRecording.value === rec) _cellRecording.value = null
                _notice.value = tr("Le micro ne répond pas : réessaie.")
                return@launch
            }
            if (cellMic === mic) cellMic = null
            // The microphone went away by itself: the cell no longer says it records, what was heard is kept.
            if (_cellRecording.value === rec) _cellRecording.value = null
            if (mic.cancelled) return@launch
            val framesPerStep = heard.pcm.sampleRate / perSecond
            // C18-remix-130: sung longer than the cell holds: the bars go on from the first sound, long gone.
            val onset = if (heard.firstSound in 0L until heard.dropped) 0 else null
            placeMicTake(rec.key, rec.scene, heard.pcm, startStep + heard.dropped / framesPerStep, onset, mic.launch)
        }
    }

    /**
     * A microphone take of audio cell ([key], [scene]), its first frame heard at [startStep]: cut on its
     * bars, the cell's clip. [firstSound]: the frame of its first sound when known (null: looked for).
     * [launch]: the cell starts from the next launch line, if the music still plays.
     */
    private fun placeMicTake(key: String, scene: Int, take: Pcm, startStep: Double, firstSound: Int? = null, launch: Boolean = true) {
        val q = project.value
        val onset = if (PadSamples.isSilent(take)) -1 else firstSound ?: take.data.indexOfFirst { kotlin.math.abs(it) > MIC_ONSET }
        val cut = LiveCells.micCut(key, startStep, take.frames, onset, take.sampleRate * 15.0 / q.tempoBpm, q.stepsPerBar)
        if (cut == null) {
            _notice.value = tr("Rien n'a été entendu : rapproche-toi du micro et réessaie.")
            return
        }
        val pcm = Pcm(LiveCells.cutMic(take.data, cut), 1, take.sampleRate)
        AppLog.add("Live : case $key enregistrée au micro (${cut.bars} mesures)")
        // C18-remix-142: a take is never dropped because another sound is being placed.
        audioJob(tr("Pose du son…"), always = true) {
            val (kept, prepared) = withContext(Dispatchers.IO) { padSamples.add(pcm, "Micro ${java.time.LocalTime.now().withNano(0)}") }  // French, shown translated (DefaultNames)
            padSamples.register(prepared)
            val clip = AudioClip(kept.file, kept.name, seconds = pcm.seconds, loopSteps = cut.bars * q.stepsPerBar, bpm = q.tempoBpm, fit = true)
            val before = project.value
            if (before.withAudioInCell(key, scene, clip) == null) throw UserMessage(tr("Les huit pistes audio sont prises : vide-en une pour poser ce son."))
            session.edit { r -> r.withAudioInCell(key, scene, clip) ?: r }
            pushMixer(); pushAudio()
            // C18-live-92: on another track when this one was taken meanwhile: that is the one heard.
            val landed = audioLandedIn(before, key, scene)
            cellChanged(landed, scene)
            if (launch && _transport.value.playing && _audioRecording.value == null) launchPad(landed, scene)
        }
    }

    /** The audio track that got a sound for cell ([key], [scene]) since [before] (see [withAudioInCell]: maybe not the one touched). */
    private fun audioLandedIn(before: Project, key: String, scene: Int): String =
        project.value.audioTracks.firstOrNull { t -> t.clip?.scene == scene && before.audioTracks.firstOrNull { it.id == t.id }?.clip != t.clip }
            ?.let { com.pocketstudio.model.SongPart.audio(it.id) } ?: key

    /** A drum pad played on the Live page: it sounds, and goes into the drum cell recording. */
    fun liveDrumHit(lane: Int, velocity: Float = 0.9f) {
        if (lane !in 0 until DrumPattern.PAD_COUNT) return
        if (NativeEngine.isAvailable) NativeEngine.triggerPad(lane, velocity)
        playedPad(lane, velocity)
        if (_cellRecording.value?.key == com.pocketstudio.model.SongPart.DRUMS) cellHits += com.pocketstudio.model.PlayedMemory.KeptHit(lane, velocity, playedClock())
    }

    /**
     * A pad of a MIDI controller on the Live page: while a drum cell records, it plays that drum pad
     * into the cell (true); otherwise false and it keeps its Live role (a launch, a mute, a live pad).
     */
    fun midiCellPad(lane: Int, velocity: Float): Boolean {
        if (_cellRecording.value?.key != com.pocketstudio.model.SongPart.DRUMS || lane !in 0 until DrumPattern.PAD_COUNT) return false
        liveDrumHit(lane, velocity)
        return true
    }

    private fun cellNoteEnded(id: Int, pitch: Int, held: LiveHeld, at: Double) {
        val key = if (id == LiveCells.ACID_TRACK) com.pocketstudio.model.SongPart.ACID else com.pocketstudio.model.SongPart.inst(id)
        if (_cellRecording.value?.key != key) return
        cellNotes += com.pocketstudio.model.PlayedMemory.KeptNote(id, pitch, held.velocity, held.at, (at - held.at).coerceAtLeast(com.pocketstudio.model.PlayedMemory.MIN_NOTE_STEPS))
    }

    /**
     * The recording cell touched again: what was played becomes its content (one undo step), from
     * the bar line of the first thing played, whole bars (the nearest: the loop stays in time), and
     * it loops from the next launch line. Live effects are not written there (choice 3B).
     */
    fun stopCellRecording() = endCellRecording(launch = true)

    /** The cell recording ended and kept; [launch] false (C18-live-15: ■ ends it with the music): nothing starts. */
    private fun endCellRecording(launch: Boolean) {
        val rec = _cellRecording.value ?: return
        _cellRecording.value = null
        acidKeysOff()
        // An audio cell: the microphone stops, its take is placed when it has come in (recordAudioCell).
        if (LiveCells.kindOf(rec.key) == LiveCells.Kind.AUDIO) {
            cellMicForTest?.let { (take, at) -> placeMicTake(rec.key, rec.scene, take, at, launch = launch) } ?: cellMic?.let {
                it.launch = launch
                it.stop()
            }
            return
        }
        val now = playedClock()
        val id = if (rec.key == com.pocketstudio.model.SongPart.ACID) LiveCells.ACID_TRACK else rec.key.removePrefix("inst:").toIntOrNull()
        cellHeld.toList().forEach { (k, h) -> if (id != null) cellNoteEnded(id, (k and 0xFF).toInt(), h, now) }
        cellHeld.clear()
        val first = (cellNotes.map { it.start } + cellHits.map { it.at }).minOrNull()
        val p = project.value
        val bar = p.stepsPerBar.coerceAtLeast(1).toDouble()
        val origin = first?.let { kotlin.math.floor((it + com.pocketstudio.model.PlayedMemory.EARLY_STEPS) / bar) * bar }
        val notes = cellNotes.toList()
        val hits = cellHits.toList()
        cellNotes.clear(); cellHits.clear()
        if (origin == null || p.withRecordedCell(rec.key, rec.scene, notes, hits, origin, now) == null) {
            _notice.value = tr("Rien n'a été joué : la case reste vide.")
            return
        }
        session.edit { q -> q.withRecordedCell(rec.key, rec.scene, notes, hits, origin, now) ?: q }
        AppLog.add("Live : case ${rec.key} enregistrée (${com.pocketstudio.model.LiveCells.bars(origin, now, p.stepsPerBar)} mesures jouées)")
        cellChanged(rec.key, rec.scene)
        if (launch) launchPad(rec.key, rec.scene)
    }

    /** « Annuler » while a cell records: nothing written. */
    fun cancelCellRecording() {
        _cellRecording.value = null
        acidKeysOff()
        cellMic?.let {
            it.cancelled = true
            it.stop()
        }
        cellNotes.clear(); cellHits.clear(); cellHeld.clear()
    }

    /** « Copier une autre case »: cell ([fromKey], [fromScene]) onto the empty ([toKey], [toScene]), one undo step; false: not the same kind. */
    fun copyCell(fromKey: String, fromScene: Int, toKey: String, toScene: Int): Boolean {
        val before = project.value
        val next = before.withCopiedCell(fromKey, fromScene, toKey, toScene)
        if (next == null) {
            _notice.value = tr("Cette case ne va pas ici : choisis une case de la même piste ou du même genre.")
            return false
        }
        session.edit { q -> q.withCopiedCell(fromKey, fromScene, toKey, toScene) ?: q }
        AppLog.add("Live : case $fromKey ${Scene.NAMES.getOrElse(fromScene) { "?" }} copiée sur $toKey ${Scene.NAMES.getOrElse(toScene) { "?" }}")
        val audio = LiveCells.kindOf(toKey) == LiveCells.Kind.AUDIO
        if (audio) { pushMixer(); pushAudio() }
        cellChanged(if (audio) audioLandedIn(before, toKey, toScene) else toKey, toScene)
        return true
    }

    /** Owner (2026-11-04): « Vider la case » of a full cell of the Live grid (one undo step). */
    fun clearCell(key: String, scene: Int) {
        if (project.value.withClearedCell(key, scene) == null) return
        session.edit { q -> q.withClearedCell(key, scene) ?: q }
        AppLog.add("Live : case $key ${Scene.NAMES.getOrElse(scene) { "?" }} vidée")
        if (LiveCells.kindOf(key) == LiveCells.Kind.AUDIO) { pushMixer(); pushAudio() }
        cellChanged(key, scene)
    }

    /**
     * « Un son de ma bibliothèque » on cell ([key], [scene]), on an audio track in that brick (see
     * [withAudioInCell]); one undo step. False while another sound is still being placed.
     * Step 4e: a loop with a tempo ([known], else the beat tracker's) is kept as it is and follows
     * the project's tempo, stretched live; the first one of a project without a tempo sets it
     * (« Tempo calé sur … · Annuler »). A loop of unknown tempo is fitted to whole bars at the
     * project's tempo (its pitch kept) and follows it from then on; a short sound plays once a bar.
     * [bars]: its length when it is known (a take of 3, 5 or 7 bars: C18-live-95).
     */
    fun placeInCell(key: String, scene: Int, pcm: Pcm, name: String, known: Double = 0.0, oneShot: Boolean = false, bars: Int? = null): Boolean {
        if (_sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording) return false
        audioJob(tr("Pose du son…")) {
            val (kept, keptPrepared) = withContext(Dispatchers.IO) { padSamples.add(pcm, name) }
            padSamples.register(keptPrepared)
            val bpm = tempoOfPlaced(kept.file, pcm.seconds, known, oneShot)
            val p = project.value
            val lead = com.pocketstudio.model.AutoTempo.leadFor(p, name, bpm)
            val tempo = lead?.bpm ?: p.tempoBpm
            val clip = if (bpm > 0.0 && com.pocketstudio.model.AutoTempo.canFit(bpm, tempo)) {
                val loop = bars ?: LiveCells.loopBars(pcm.seconds, bpm, p.beatsPerBar) ?: 1
                AudioClip(kept.file, kept.name, seconds = pcm.seconds, loopSteps = loop * p.stepsPerBar, bpm = bpm, fit = true)
            } else {
                val whole = bars ?: LiveCells.loopBars(pcm.seconds, p.tempoBpm, p.beatsPerBar)
                val fitted = if (whole != null && !oneShot && NativeEngine.isNative) {
                    val frames = Math.round(whole * p.beatsPerBar * 60.0 / p.tempoBpm * pcm.sampleRate)
                    withContext(Dispatchers.Default) { NativeEngine.stretchPcm(pcm.data, pcm.channels, frames, pcm.sampleRate) }
                        ?.let { Pcm(it, pcm.channels, pcm.sampleRate) }
                } else null
                val (sample, prepared) = if (fitted != null) withContext(Dispatchers.IO) { padSamples.add(fitted, name) } else kept to null
                prepared?.let(padSamples::register)
                val loops = whole != null && !oneShot
                AudioClip(sample.file, sample.name, seconds = (fitted ?: pcm).seconds, loopSteps = (if (loops) whole!! else 1) * p.stepsPerBar, bpm = p.tempoBpm, fit = loops)
            }
            if (p.withAudioInCell(key, scene, clip) == null) throw UserMessage(tr("Les huit pistes audio sont prises : vide-en une pour poser ce son."))
            session.edit { q -> (lead?.let { com.pocketstudio.model.AutoTempo.led(q, it) } ?: q).withAudioInCell(key, scene, clip) ?: q }
            AppLog.add("Live : « $name » dans la brique ${Scene.NAMES.getOrElse(scene) { "?" }} (${clip.loopSteps / p.stepsPerBar.coerceAtLeast(1)} mesures, ${"%.1f".format(clip.bpm)} BPM)")
            if (lead != null) tempoLed(lead, p.tempoBpm)
            pushMixer()
            pushAudio()
            restageCell(audioLandedIn(p, key, scene), scene)
            pruneSounds()
        }
        return true
    }

    /** C18-live-124: a cell changed while it waits for its launch line: the line brings what it holds now. */
    private fun restageCell(key: String, scene: Int) {
        val slot = LiveSlots.of(key) ?: return
        if (_liveGrid.value?.slot(slot)?.pending != scene) return
        val p = project.value
        if (NativeEngine.isAvailable) {
            NativeEngine.setStaging(true)
            pushSlot(p, slot, scene)
            NativeEngine.setStaging(false)
        }
        stagedFrom[slot] = p
    }

    /** A cell just filled or emptied: heard at once where its track plays that brick now, or from its launch line where it waits. */
    private fun cellChanged(key: String, scene: Int) {
        val slot = LiveSlots.of(key) ?: return
        // Its notes may move the octave every part's sample is read in, this one not heard now included (C18-rythme-355).
        project.value.instrumentTracks.firstOrNull { LiveSlots.INST + it.id == slot }?.let { followRoots(it.id) }
        restageCell(key, scene)
        if (playsNow(slot, scene)) pushSlot(project.value, slot, scene) else if (scene == project.value.scene) syncEngine()
        restageIfWaitingFor(key, scene)
    }

    /**
     * A note of the Live page's keys into the take: on the nearest sixteenth of the loop of the
     * scene track [id] plays (counted from where its part was launched), its length kept (half a
     * sixteenth at least). A track stopped on the grid: nothing written. Folded into the take's
     * undo step; the song version kept before the take has the scene as it was.
     */
    private fun writeLiveNote(id: Int, pitch: Int, from: Double, to: Double, velocity: Float) {
        val p = project.value
        if (p.instrumentTracks.none { it.id == id }) return
        val slot = LiveSlots.INST + id
        val scene = sceneOfSlot(p, slot)?.takeIf { it in p.allScenes.indices } ?: return
        val start = _liveGrid.value?.slot(slot)?.start ?: 0
        val clip = p.sceneView(scene).track(id).notes
        val step = NoteClip.TICKS_PER_STEP
        val tick = Math.floorMod(Math.round(from - start).toInt() * step, clip.ticks.coerceAtLeast(step))
        val length = Math.round((to - from) * step).toInt().coerceIn(step / 2, NoteClip.MAX_TICKS)
        session.editQuietly { q ->
            inScene(q, scene) { r ->
                val t = r.track(id)
                r.withTrack(t.copy(notes = t.notes.copy(notes = t.notes.notes.filterNot { it.start == tick && it.pitch == pitch } + Note(tick, length, pitch, velocity)).sanitized()))
            }
        }
        if (playsNow(slot, scene)) pushNotesNow(project.value.sceneView(scene).track(id).notes, id)
    }

    // The live pads played during the take: one audio track (« Pads live ») once it is written.

    /** Taps on the live pads during the take (armed or recording), on its clock. */
    private var performancePadTaps = ArrayList<com.pocketstudio.model.LivePadTake.Tap>()
    /** The pads already sounding when the take was armed. */
    private var performancePadsAtStart: Set<Int> = emptySet()
    /** Where, how hard and with which sound they were struck ([padsHeld] when the take was armed). */
    private var performancePadsHeld: Map<Int, com.pocketstudio.model.LivePadTake.Held> = emptyMap()

    /** The live pads struck since the transport started, a take or not: a loop is often on long before ● (C18-live-125, 131). */
    private var padsHeld: Map<Int, com.pocketstudio.model.LivePadTake.Held> = emptyMap()

    /** Tests: what the last take's live pads played. */
    internal var padSpansForTest: List<com.pocketstudio.model.LivePadTake.Span>? = null

    /** Tests: the pads sounding as the engine says (null: [liveStates]). */
    internal var livePadsSoundingForTest: Set<Int>? = null

    /** Tests (the bench's stand-in engine): a live pad toggled, from Pad Live or from Live › Pads ([toggleLive]). */
    internal var liveToggledForTest: ((Int) -> Unit)? = null

    /** Tests (the bench's stand-in engine): every live pad cut ([stopLive]). */
    internal var liveStoppedForTest: (() -> Unit)? = null

    private fun livePadTapped(pad: Int, velocity: Float = 1f, bar: Boolean = false, cut: Boolean = false) {
        // With the clip the pad holds now: it may be emptied or refilled before the take ends (C18-live-02).
        keepPadTap(com.pocketstudio.model.LivePadTake.Tap(pad, takePosition(), velocity, bar, project.value.live.at(pad), cut))
    }

    private fun keepPadTap(tap: com.pocketstudio.model.LivePadTake.Tap) {
        val playing = _transport.value.playing
        // Transport stopped: a loop starts again with it, from its first line; a hit is over by then.
        if (playing) padsHeld = com.pocketstudio.model.LivePadTake.after(padsHeld, tap.copy(at = tap.at.coerceAtLeast(0.0)), project.value.beatsPerBar)
        else if (tap.pad < 0 || tap.cut || tap.clip?.oneShot == false) padsHeld = com.pocketstudio.model.LivePadTake.after(padsHeld, tap.copy(at = 0.0), project.value.beatsPerBar)
        if (performance != null && _take.value.running) performancePadTaps += tap
    }

    /**
     * The pads struck whose sound [p] no longer holds: emptied, the pad fell silent; refilled, its loop goes on with
     * the new sound from its next pass (what the engine does): a take keeps both (C18-live-02).
     */
    private fun followHeldPads(p: Project) {
        if (padsHeld.isEmpty() || NativeEngine.isCapturing) return
        for ((pad, h) in padsHeld) {
            val old = h.clip ?: continue
            val now = p.live.at(pad)
            if (now?.file == old.file) continue
            val at = takePosition()
            livePadTapped(pad, cut = true)
            if (now == null || now.oneShot || old.oneShot) continue
            keepPadTap(com.pocketstudio.model.LivePadTake.refilled(pad, h, old, now, at))
        }
    }

    /** What the take's live pads played between transport steps [start] and [end], and the sounds they played, by pad. */
    private fun padsPlayed(p: Project, start: Int, end: Int): Pair<List<com.pocketstudio.model.LivePadTake.Span>, List<LiveClip?>> {
        val spans = com.pocketstudio.model.LivePadTake.spans(p.live.all, performancePadsAtStart, performancePadTaps, start, end, p.beatsPerBar, performancePadsHeld)
        return com.pocketstudio.model.LivePadTake.settled(spans, p.live.all)
    }

    /** C18-live-05: take [takeId]'s live pads being written: undone meanwhile, the writing stops; redone, it starts again. */
    private class PadsWriting(val takeId: String, val write: (PadsWriting) -> kotlinx.coroutines.Job?) {
        var job: kotlinx.coroutines.Job? = null
        /** The takes written over this one's song since: true, a new version took its place (its pads go to « Prises », C18-live-09); false, « à la suite ». */
        private val since = HashMap<String, Boolean>()
        /** This take in the song take [live] made: null, it is not there; true, only as the version replaced. */
        fun replacedIn(live: String): Boolean? = if (live == takeId) false else since[live]
        /** Take [id] was written over the song take [live] made. */
        fun followedBy(id: String, live: String, append: Boolean) { replacedIn(live)?.let { since[id] = it || !append } }
        /** Stopped by ↶ (never one that failed: it is not tried again behind the user's back). */
        var stopped = false
    }

    /** Several at once: a short take ended while a long one's pads are still being written. */
    private val padsWritings = ArrayList<PadsWriting>()

    /** After ↶ or ↷: the pads being written go or come with their take. */
    private fun followPadsWriting() {
        val live = project.value.liveTake
        padsWritings.toList().forEach { w ->
            if (w.replacedIn(live) != null) {
                if (w.stopped) {
                    w.stopped = false
                    w.job = w.write(w)
                }
            } else if (w.job?.isActive == true) {
                w.stopped = true
                w.job?.cancel()
                if (padsWritings.none { it.job?.isActive == true } && (_sampleTask.value as? SampleTask.Busy)?.message == tr("Écriture des pads live…")) _sampleTask.value = SampleTask.Idle
            }
        }
    }

    /**
     * The live pads the take played, as one sound on a new audio track « Pads live », a song clip
     * where the take begins in the song ([songStart]), in every undo and redo step the take is in:
     * they come and go with it. No free audio track: returned to be said, the take keeps the rest.
     */
    private fun bouncePerformancePads(spans: List<com.pocketstudio.model.LivePadTake.Span>, clips: List<LiveClip?>, start: Int, end: Int, songStart: Int): String? {
        if (spans.isEmpty()) return null
        val p = project.value
        if (p.audioTracks.size >= AudioTrack.MAX) {
            return tr("Les pistes audio sont toutes prises : les pads live de cette prise n'ont pas été gardés.")
        }
        val bpm = p.tempoBpm
        val writing = PadsWriting(p.liveTake) { w -> writePads(w, spans, clips, start, end, songStart, bpm) }
        padsWritings += writing
        writing.job = writing.write(writing)
        return null
    }

    private fun writePads(
        writing: PadsWriting, spans: List<com.pocketstudio.model.LivePadTake.Span>, clips: List<LiveClip?>,
        start: Int, end: Int, songStart: Int, bpm: Double,
    ): kotlinx.coroutines.Job? =
        audioJob(tr("Écriture des pads live…"), always = true) {
            val sounds = withContext(Dispatchers.IO) { padSoundsOf(spans.map { it.pad }, clips) { padSamples.read(it) } }
            val pcm = withContext(Dispatchers.Default) { com.pocketstudio.app.audio.PadBounce.render(spans, clips, sounds, start, end, bpm) }
            if (pcm == null) {
                padsWritings -= writing
                return@audioJob
            }
            val name = com.pocketstudio.model.DefaultNames.PADS_LIVE
            val (sample, prepared) = withContext(Dispatchers.IO) { padSamples.add(pcm, name) }
            padSamples.register(prepared)
            // Pad Live B3: with how each pad played, for « Pistes séparées » (one file per pad).
            val record = com.pocketstudio.app.padlive.PerfExport.record(-1, spans, clips, start, end, bpm)
            // In every step the take is in (↶ and ↷ alike) and in what a take under way goes back to; never a step of its own.
            fun added(q: Project): Project? = writing.replacedIn(q.liveTake)?.let { replaced ->
                q.withPadsTrack(sample.file, pcm.seconds, songStart, record, heard = !replaced, latest = q.liveTake == writing.takeId)
            }
            padsWritings -= writing
            val room = added(project.value) != null
            session.editEverywhere { added(it) ?: it }
            performanceBefore = performanceBefore?.let { added(it) ?: it }
            // C18-rythme-284: what the take lost, still on screen, is added to, never covered.
            val lost = takeLossNotice?.takeIf { it == _notice.value }
            if (!room) {
                takeLossNotice = listOfNotNull(lost, tr("Les pistes audio sont toutes prises : les pads live de cette prise n'ont pas été gardés.")).joinToString(" ")
                _notice.value = takeLossNotice
                return@audioJob
            }
            pushAudio()
            pushMixer()
            AppLog.add("Live : pads gardés (${spans.size} passages, ${"%.1f".format(pcm.seconds)} s)")
            if (lost == null) _notice.value = tr("Les pads live de ta prise sont sur la piste audio « %s ».", name)
        }

    /** Armed, not started: nothing is written. */
    private fun cancelPerformance() {
        dropTakeJournal(performance)
        if (NativeEngine.isAvailable) NativeEngine.markSong(0, 0)
        releaseTakeHolds()
        performance = null
        performanceBefore = null
        liveKeysHeld.clear()
        _take.value = com.pocketstudio.app.live.TakeUi.Ready
    }

    /** The bar line a take stopped at [step] ends on (the bar being played is kept). */
    private fun performanceEnd(step: Int): Int {
        val bar = project.value.stepsPerBar
        return (step.coerceAtLeast(0) / bar + 1) * bar
    }

    /**
     * The bar line ■ Fin ends the take on, pressed where [heard] is heard: in a bar's first beat,
     * that bar's line (a ■ on the « one » ends there, it does not add the bar just begun); later
     * in the bar, the bar being played is kept.
     */
    private fun performanceEndHeard(heard: Double): Int {
        val bar = project.value.stepsPerBar
        val at = heard.coerceAtLeast(0.0)
        val line = (at / bar).toInt() * bar
        // Never before the take's first bar is over (a ■ right after it began keeps that bar). 4: a beat.
        val first = performance?.start ?: 0
        return if (line > first && at - line < 4) line else performanceEnd(at.toInt())
    }

    /** The take ends on [end]: written into the song in one undo step. */
    private fun finishPerformance(end: Int) {
        // A Drop's bar line passed before the watch saw it: what it cleared is written first.
        settleDropIfPassed()
        val t = performance ?: return
        // Keys of « Notes » still held: written up to the take's end.
        liveKeysHeld.keys.toList().forEach { k -> liveKeysHeld.remove(k)?.let { h -> endLiveNote((k shr 8).toInt(), (k and 0xFF).toInt(), h, end.toDouble()) } }
        performance = null
        performanceJob?.cancel()
        // Its writes still waiting are dropped; the journal itself goes once the song is saved.
        journals.seal(t.id)
        if (_transport.value.playing) drainLaunches()
        releaseTakeHolds()
        _take.value = com.pocketstudio.app.live.TakeUi.Writing
        val before = performanceBefore ?: project.value
        performanceBefore = null
        var written = com.pocketstudio.model.TakeWritten(project.value, 0, 0)
        val now = System.currentTimeMillis()
        session.editQuietly { p ->
            // The song it replaces (or writes after) is kept as a version, as it was when the take
            // began (notes played live went into the scenes since): never lost.
            val w = before.keepingVersion(p.writeTake(t, end, performanceAppend), now).also { written = it }
            if (w.parts > 0) (if (performanceAppend) w.project else w.project.withPadsSetAside()).copy(liveTake = t.id) else w.project
        }
        if (written.parts == 0) {
            // C18T-80: the notes played meanwhile are in the scenes: one undo step of their own.
            session.commitQuietEdits(project.value.takeUndoTarget(before, t.gestureTargets), performanceDepth)
            dropTakeJournal(t)
            _take.value = com.pocketstudio.app.live.TakeUi.Ready
            _notice.value = if (written.cut) tr("Le morceau est plein : choisis « Nouvelle version » pour enregistrer.") else tr("Prise trop courte : rien n'a été écrit.")
            return
        }
        // Its undo step takes the take back, not the tempo, mixer or effects changed meanwhile.
        val undoTo = project.value.takeUndoTarget(before, t.gestureTargets)
        session.commitQuietEdits(undoTo, performanceDepth)
        markTakeStep()
        performanceDoneDepth = session.undoDepth
        performanceDoneId = t.id
        // Undone for good (a new take: no ↷ any more), its pads are let go.
        padsWritings.removeAll { it.replacedIn(before.liveTake) == null }
        padsWritings.forEach { it.followedBy(t.id, before.liveTake, performanceAppend) }
        if (!performanceAppend) {
            if (undoTo.audioTracks != project.value.audioTracks) { pushAudio(); pushMixer() }
        }
        dropTakeJournalOnceSaved(t.id)
        // The live pads it played: one more audio track, written in the background.
        val (padSpans, padClips) = padsPlayed(project.value, t.start, end)
        performancePadTaps = ArrayList()
        padSpansForTest = padSpans
        val padsLost = bouncePerformancePads(padSpans, padClips, t.start, end, if (performanceAppend) before.song.sumOf { before.partSteps(it) } else 0)
        // Never silently: the song full (128 parts) or no lane left for a setting moved.
        val lost = listOfNotNull(
            tr("Le morceau est plein (%d parties) : la fin de la prise n'a pas été écrite.", SongPart.MAX_PARTS).takeIf { written.cut },
            (if (written.skipped == 1) tr("Plus de place pour d'autres réglages (16 au plus) : 1 n'a pas été écrit.")
            else tr("Plus de place pour d'autres réglages (16 au plus) : %d n'ont pas été écrits.", written.skipped)).takeIf { written.skipped > 0 },
            tr("Les effets joués après la mesure %d n'ont pas été écrits (les lancements, si).", effectsEndBar(project.value)).takeIf { written.late > 0 },
            padsLost,
        )
        takeLossNotice = lost.takeIf { it.isNotEmpty() }?.joinToString(" ")
        takeLossNotice?.let { _notice.value = it }
        if (NativeEngine.isAvailable) {
            // The song is written: from here the grid plays on its own again (its curves wait for the song).
            if (_transport.value.playing) { dropAloneEnd(); NativeEngine.leaveSong() }
            pushAutomation()
        }
        val first = if (performanceAppend) before.song.size else 0
        _take.value = com.pocketstudio.app.live.TakeUi.Done(written.parts, written.settings, first.coerceAtMost(project.value.song.lastIndex))
        AppLog.add("Live : morceau écrit (${written.parts} parties, ${written.settings} réglages)")
    }

    /** The clock of the ●: armed until the take starts, then its time and bar; launches go to the take. */
    private fun watchPerformance() {
        performanceJob?.cancel()
        performanceJob = viewModelScope.launch {
            var ticks = 0
            while (_take.value.running) {
                tickPerformance()
                // Every 5 s on disk: a take the app could not finish is not lost (see withWaitingLiveTake).
                if (++ticks % 50 == 0) keepTakeJournal()
                kotlinx.coroutines.delay(100)
            }
        }
    }

    /** One look at the transport for the take (tests call it after moving [takeClockForTest]). */
    internal fun tickPerformance() {
        settleDropIfPassed()
        val t = performance ?: return
        if (!_transport.value.playing) return
        drainLaunches()
        val step = takeClock()
        val p = project.value
        when (val ui = _take.value) {
            is com.pocketstudio.app.live.TakeUi.Armed -> {
                // The engine marks the song on the launch line after its command came: a quantum
                // late when it came past the line planned. The take starts where it marked.
                val mark = if (NativeEngine.isAvailable) NativeEngine.songMarkStep() else t.start.takeIf { step >= it } ?: -1
                if (mark > t.start) t.startsAt(mark)
                val marked = mark >= t.start
                _take.value = if (marked && step >= t.start) com.pocketstudio.app.live.TakeUi.Recording(t.start, 0, songBarOf(p, 0))
                else ui.copy(start = t.start, stepsLeft = (t.start - step).coerceAtLeast(0))
            }
            is com.pocketstudio.app.live.TakeUi.Recording -> {
                val elapsed = (step - t.start).coerceAtLeast(0)
                // 128 parts: the take ends there (the parts that fit are written, and it is said).
                // The parts are counted again at each launch, and each 256 bars (a part's longest).
                val stretch = elapsed / (SongPart.MAX_BARS * p.stepsPerBar)
                if (t.launchCount != performanceParts || stretch != performanceStretch) {
                    performanceParts = t.launchCount
                    performanceStretch = stretch
                    val before = if (performanceAppend) p.song.size else 0
                    performancePartsUsed = before + p.takeParts(t, performanceEnd(step)).size
                    if (performancePartsUsed > SongPart.MAX_PARTS) {
                        finishPerformance(performanceEnd(step))
                        return
                    }
                }
                val bar = songBarOf(p, elapsed)
                _take.value = ui.copy(seconds = (elapsed * 15.0 / p.tempoBpm).toInt(), bar = bar, warning = takeWarning(p, bar))
            }
            else -> Unit
        }
    }

    /**
     * What the REC line says besides the clock: a limit coming or passed, said before it bites (the
     * song's parts: the take ends at 128; the effects: written up to the song's bar
     * [effectsEndBar], the launches after it too). Null: nothing to say.
     */
    private fun takeWarning(p: Project, bar: Int): String? {
        val partsLeft = SongPart.MAX_PARTS - performancePartsUsed
        val effectsEnd = effectsEndBar(p)
        return when {
            partsLeft <= 0 -> tr("Plus aucune partie possible : la prise va s'arrêter.")
            partsLeft == 1 -> tr("Plus qu'une partie possible : la prise s'arrêtera ensuite.")
            partsLeft <= TAKE_PARTS_WARNING -> tr("Plus que %d parties possibles : la prise s'arrêtera ensuite.", partsLeft)
            bar > effectsEnd -> tr("Après la mesure %d, les effets ne sont plus enregistrés (les lancements, si).", effectsEnd)
            bar > effectsEnd - TAKE_BARS_WARNING -> tr("Les effets sont enregistrés jusqu'à la mesure %d.", effectsEnd)
            else -> null
        }
    }

    /** The last song bar a take writes effects on (song curves hold a point per beat, [AutomationLane.MAX_SONG_BEATS]). */
    private fun effectsEndBar(p: Project): Int = AutomationLane.MAX_SONG_BEATS / p.beatsPerBar.coerceAtLeast(1)

    /** The song's bar (from 1) a take is on after [elapsed] steps (after the song when appending). */
    private fun songBarOf(p: Project, elapsed: Int): Int {
        val base = if (performanceAppend) p.song.sumOf { p.partSteps(it) } else 0
        return (base + elapsed) / p.stepsPerBar + 1
    }

    /**
     * A gesture on [target] during a take (armed or recording): written into the song at [at]
     * (sixteenths since play; null: where it was heard).
     */
    private fun takeGesture(target: AutoTarget, value: Float, before: Float, at: Double? = null, jump: Boolean = false) {
        val t = performance ?: return
        if (!_take.value.running) return
        t.gesture(target, value, at ?: takePosition(), before, jump)
        // Held to the take's end: no lane pulls it back between two gestures, so what is heard is
        // what the take writes (the setting stays where the finger left it).
        val packed = target.pack()
        if (takeHeld.add(packed) && liveEngine) engineHold(packed, true)
    }

    /** [session.undoDepth] just after the last take was written (its undo step on top). */
    private var performanceDoneDepth = -1
    /** The id of the last take written ([Project.liveTake] while the song holds it). */
    private var performanceDoneId = ""

    /**
     * « Annuler » of the « Morceau écrit » line still undoes the take alone: nothing was done
     * since (a macro, a send, a pattern edited after it would be what ↶ takes back instead).
     */
    fun canUndoPerformance(): Boolean =
        _take.value is com.pocketstudio.app.live.TakeUi.Done && session.undoDepth == performanceDoneDepth && session.canUndo.value

    /** « Annuler » on the written take: the song as it was (only while the take is the last change). */
    fun undoPerformance() {
        if (_take.value !is com.pocketstudio.app.live.TakeUi.Done) return
        val alone = canUndoPerformance()
        _take.value = com.pocketstudio.app.live.TakeUi.Ready
        if (alone) undo() else _notice.value = tr("D'autres changements ont suivi la prise : utilise ↶ en haut pour revenir en arrière pas à pas.")
    }

    /**
     * « Écouter »: the song from the take's first part. Lot 6, U20 (seat G b #38: « plus aucune trace de la prise à
     * l'écran »): its line (« Perf gardée », « Partager », « Annuler ») stays while it plays; ✕ takes it away.
     */
    fun listenPerformance() {
        val done = _take.value as? com.pocketstudio.app.live.TakeUi.Done ?: return
        if (_transport.value.playing) toggleTransport()
        playSongFrom(done.firstPart.coerceIn(0, (project.value.song.size - 1).coerceAtLeast(0)))
    }

    /**
     * Leaving the Live page, or the full-screen live pads opened from Morceau: a take never goes on
     * unseen behind another page. Armed, it is cancelled; recording, it ends and is written (the
     * song before it kept as a version), and said, since its « Morceau écrit » line goes with the
     * page. Nothing the page set stays on ([leaveLive]).
     */
    fun leaveLiveEndingTake() {
        if (performanceTaking) {
            togglePerformance()
            if (_take.value is com.pocketstudio.app.live.TakeUi.Done && _notice.value == null) {
                _notice.value = tr("Prise terminée : le morceau est écrit (↶ pour l'annuler).")
            }
        }
        leaveLive()
        dismissPerformance()
    }

    /** The « Morceau écrit » line goes. */
    fun dismissPerformance() {
        if (_take.value is com.pocketstudio.app.live.TakeUi.Done) _take.value = com.pocketstudio.app.live.TakeUi.Ready
    }

    /**
     * « Versions du morceau »: version [index] becomes the song, and the song it replaces is kept
     * in its place (a second restore brings it back). One undo step; the song stops first.
     */
    fun restoreSongVersion(index: Int) {
        if (performanceTaking || _recording.value || _audioRecording.value != null) return
        if (index !in project.value.songVersions.indices) return
        if (_transport.value.playing) toggleTransport()
        if (_take.value is com.pocketstudio.app.live.TakeUi.Done) _take.value = com.pocketstudio.app.live.TakeUi.Ready
        dropTakeCard()
        val before = project.value
        session.edit { it.restoreVersion(index, System.currentTimeMillis()) }
        forgetGoneTracks(before)
        // The places are those of the other version (Annuler brings them back with it).
        val song = project.value.song
        playFromChosen = -1
        _playFrom.value = playPlaces.follow(before.song, song, false, _playFrom.value) { 0 }
        _songLoop.value = loopPlaces.follow(before.song, song, false, _songLoop.value) { null }
        val take = takePlaces.follow(before.song, song, false, _recordChoice.value?.fromPart) { k -> k?.let { 0 } }
        _recordChoice.value = _recordChoice.value?.copy(fromPart = take ?: 0)
        syncEngine()
        // Its pads' sounds (on disk, not in memory while it was put aside) come back to the pads.
        reloadMissingSamples()
        pushPads()
        AppLog.add("Version du morceau remise (${index + 1})")
        _done.value = tr("Fait : version remise. L'autre est gardée dans les versions.")
    }

    /** Version [index] forgotten (one undo step). */
    fun dropSongVersion(index: Int) {
        if (index !in project.value.songVersions.indices) return
        session.edit { it.dropVersion(index) }
    }

    /** Stop during a take: it ends at the bar being played (armed: dropped). */
    private fun endPerformanceOnStop() {
        when (_take.value) {
            is com.pocketstudio.app.live.TakeUi.Armed -> cancelPerformance()
            is com.pocketstudio.app.live.TakeUi.Recording -> finishPerformance(performanceEndHeard(takePosition()))
            else -> Unit
        }
    }

    // --- Automation (mixer settings that move with the loop) ----------------------------------

    private val _automationRecord = MutableStateFlow(false)
    /** While on and playing, moving an automated control writes it on the current step. */
    val automationRecord: StateFlow<Boolean> = _automationRecord.asStateFlow()

    fun toggleAutomationRecord() {
        _automationRecord.value = !_automationRecord.value
    }

    private fun pushAutomation(p: Project = project.value) {
        if (!NativeEngine.isAvailable) return
        val dropped = NativeEngine.droppedCommands
        for (i in 0 until AutomationLane.MAX_LANES) {
            val lane = p.automation.getOrNull(i)
            NativeEngine.setAutomationTarget(i, lane?.target?.pack() ?: -1)
            if (lane == null) continue
            pushSongCurve(p, i, lane)
            // Per-scene clips: those of the scene the lane's track plays (another one while staying
            // on this one, or on the live grid; a track stopped there keeps what it had).
            val scene = sceneOfSlot(p, laneSlot(lane.target)) ?: continue
            lane.valuesFor(scene).forEachIndexed { step, v -> if (v != null) NativeEngine.setAutomationPoint(i, step, v) }
        }
        // C18-rythme-471: aiming the lanes again emptied what they held for the part waiting: given back.
        val ui = _sessionUi.value
        val waiting = ui.pending
        if (waiting != null && _transport.value.playing && !NativeEngine.isCapturing) {
            NativeEngine.setStaging(true)
            pushPartCurves(p, waiting, waitingPart(ui))
            NativeEngine.setStaging(false)
        }
        sendAgainIfDropped(dropped)
    }

    /** A song lane's curve over the bars the screen shows (the song, at least 8 bars). */
    private fun pushSongCurve(p: Project, i: Int, lane: AutomationLane) {
        val points = maxOf(SONG_LANE_MIN_BARS, p.songBars) * lane.pointsPerBar(p.beatsPerBar)
        val curve = if (lane.mode == AutomationLane.SONG) lane.songCurve(points) else emptyList()
        NativeEngine.setAutomationMode(i, lane.mode, curve.size, lane.songPerBeat, lane.hold, if (lane.mode == AutomationLane.SONG) 0 else lane.loopSteps)
        // Runs of equal values and straight slides in one command each: the curves of a whole song
        // fit in the engine's queue (a full queue waits for the audio thread; see sendAgainIfDropped).
        for (c in songCurveCommands(curve)) when (c) {
            is CurveCommand.Run ->
                if (c.count == 1) NativeEngine.setAutomationSong(i, c.first, c.value) else NativeEngine.setAutomationSongRun(i, c.first, c.count, c.value)
            is CurveCommand.Ramp -> NativeEngine.setAutomationSongRamp(i, c.first, c.count, c.from, c.to)
        }
        // The points before a jump hold (a take's Drop, a let-go): runs of them, one command each.
        for (run in flatRuns(lane.songFlatPoints(curve.size))) NativeEngine.setAutomationSongFlat(i, run.first, run.last - run.first + 1)
    }

    private fun flatRuns(points: List<Int>): List<IntRange> {
        val out = ArrayList<IntRange>()
        var start = -1
        var last = -2
        for (p in points) {
            if (p != last + 1) {
                if (start >= 0) out += start..last
                start = p
            }
            last = p
        }
        if (start >= 0) out += start..last
        return out
    }

    /**
     * Audit 06: loop lane [index] over [steps] from the part's start (the whole part), or over the
     * drum loop (0). Points past the new length stay (a longer one later finds them).
     */
    fun setAutomationLoopSteps(index: Int, steps: Int) {
        val lane = project.value.automation.getOrNull(index) ?: return
        val want = steps.takeIf { it in 1..AutomationLane.STEPS } ?: 0
        if (lane.loopSteps == want) return
        session.edit { p -> p.copy(automation = p.automation.mapIndexed { i, l -> if (i == index) l.copy(loopSteps = want) else l }) }
        pushAutomation()
        pushMixer()
    }

    /** Clip kind of lane [index]: loop, per scene or the whole song. */
    fun setAutomationMode(index: Int, mode: Int) {
        if (index !in project.value.automation.indices) return
        session.edit { p ->
            p.copy(automation = p.automation.mapIndexed { i, l ->
                if (i != index || l.mode == mode) l
                // Going per scene: every scene starts from the loop's steps.
                else if (mode == AutomationLane.PER_SCENE) l.copy(mode = mode, sceneValues = p.allScenes.indices.associateWith { l.values })
                else l.copy(mode = mode)
            })
        }
        pushAutomation()
        pushMixer()
    }

    /** The song curve: [value] on bar [bar] (null erases; a curve with a point per beat: its bar's first beat). */
    fun setAutomationSongPoint(index: Int, bar: Int, value: Float?) {
        if (index !in project.value.automation.indices) return
        session.edit("auto-song-$index") { p ->
            p.copy(automation = p.automation.mapIndexed { i, l -> if (i == index) l.withSongPoint(bar * l.pointsPerBar(p.beatsPerBar), value) else l })
        }
        // Only this lane (a finger drag sends many points).
        if (NativeEngine.isAvailable) pushSongCurve(project.value, index, project.value.automation[index])
    }

    /**
     * One edit of lane [index] (a ramp, smoothing, a point of a beat curve): one undo step, strokes
     * with the same [key] merged; the lane's points stay where they always were (same fields).
     */
    fun editAutomationLane(index: Int, key: String?, transform: (AutomationLane, Project) -> AutomationLane) {
        if (index !in project.value.automation.indices) return
        session.edit(key) { p -> p.copy(automation = p.automation.mapIndexed { i, l -> if (i == index) transform(l, p).sanitized() else l }) }
        val lane = project.value.automation.getOrNull(index) ?: return
        if (!NativeEngine.isAvailable) return
        if (lane.mode == AutomationLane.SONG) pushSongCurve(project.value, index, lane) else pushAutomation()
    }

    /** « Filtre (balayage) »: a filter on the track's first free slot, its cutoff automated. */
    fun addFilterAutomation(ch: Int) {
        val c = project.value.mixer.channels.getOrNull(ch) ?: return
        val slot = c.inserts.indexOfFirst { it.effect == com.pocketstudio.model.EffectType.NONE }
        if (slot < 0 || project.value.automation.size >= AutomationLane.MAX_LANES) return
        setInsertType(ch, slot, com.pocketstudio.model.EffectType.FILTER)
        addAutomation(AutoTarget(AutoTarget.INSERT_PARAM, ch, slot, 0))
    }

    fun addAutomation(target: AutoTarget) {
        if (!target.isValid || project.value.automation.size >= AutomationLane.MAX_LANES || project.value.automation.any { it.target == target }) return
        // A volume is moved along the song (louder at the start, a fade at the end), not every loop.
        val song = target.kind == AutoTarget.VOLUME && project.value.song.isNotEmpty()
        val lane = if (song) AutomationLane(target, mode = AutomationLane.SONG) else AutomationLane(target)
        session.edit { p -> p.copy(automation = p.automation + lane) }
        pushAutomation()
    }

    fun removeAutomation(index: Int) {
        val before = project.value.automation
        session.edit { p -> p.copy(automation = p.automation.filterIndexed { i, _ -> i != index }) }
        pushAutomation()
        pushMixer(project.value)  // back to the static settings
        if (project.value.automation != before) saidDone(tr("Courbe retirée."))  // T17-40
    }

    fun clearAutomation(index: Int) {
        val before = project.value.automation
        session.edit { p -> p.copy(automation = p.automation.mapIndexed { i, l -> if (i == index) AutomationLane(l.target) else l }) }
        pushAutomation()
        pushMixer(project.value)
        if (project.value.automation == before) return
        // T17-40: said with « Annuler », over the screen: the lane's sheet (opened from a knob) would hide both.
        closeAutomateLane()
        saidDone(tr("Courbe effacée."))
    }

    /** Drawing: [value] 0..1 on [step] (null erases). Consecutive strokes merge into one undo step. */
    fun setAutomationPoint(index: Int, step: Int, value: Float?) {
        if (index !in project.value.automation.indices) return
        session.edit("auto-$index") { p -> p.copy(automation = p.automation.mapIndexed { i, l -> if (i == index) l.withPoint(step, value, p.scene) else l }) }
        val mode = project.value.automation[index].mode
        if (NativeEngine.isAvailable && mode != AutomationLane.SONG && !(mode == AutomationLane.PER_SCENE && editsWait)) {
            NativeEngine.setAutomationPoint(index, step, value?.coerceIn(0f, 1f))
        }
    }

    /** C18-rythme-389: a gesture is being written (its edits are seen inside it): it is a take, it never loops the part. */
    private var gestureOn = false

    private fun recordAutomation(target: AutoTarget, value: Float) {
        if (!_automationRecord.value || !_transport.value.playing || !NativeEngine.isAvailable || !target.isValid) return
        gestureOn = true
        try { recordGesture(target, value, NativeEngine.currentStep(), NativeEngine.songStep()) } finally { gestureOn = false }
    }

    /**
     * A gesture on [target] recorded at pattern [step] (song lanes: on the bar of [songStep], the
     * engine's song position): into its lane, made when there is none yet.
     */
    internal fun recordGesture(target: AutoTarget, value: Float, step: Int, songStep: Int) {
        if (!target.isValid || step !in 0 until AutomationLane.STEPS) return
        var index = project.value.automation.indexOfFirst { it.target == target }
        if (index < 0) {
            if (project.value.automation.size >= AutomationLane.MAX_LANES) return
            addAutomation(target)
            index = project.value.automation.indexOfFirst { it.target == target }
        }
        // A song curve records on the bar the song is at.
        if (project.value.automation[index].mode == AutomationLane.SONG) {
            // The bar the engine's song curve is reading now (it restarts when the song loops);
            // none while a scene plays on its own: its bars are not the song's.
            if (songStep >= 0 && (songPlaying() || project.value.song.isEmpty())) {
                val lane = project.value.automation[index]
                if (lane.songPerBeat) {
                    session.edit("auto-song-$index") { p -> p.copy(automation = p.automation.mapIndexed { i, l -> if (i == index) l.withSongPoint(songStep / 4, value) else l }) }
                    if (NativeEngine.isAvailable) pushSongCurve(project.value, index, project.value.automation[index])
                } else {
                    setAutomationSongPoint(index, songStep / project.value.stepsPerBar, value)
                }
            } else {
                val refused = tr("Écoute tout le morceau pour enregistrer sur la ligne du morceau.")
                if (_notice.value != refused) _notice.value = refused
            }
        } else {
            // A curve over the whole part: on its step from the part's start (audit 06).
            val own = project.value.automation[index].loopSteps
            setAutomationPoint(index, if (own > 0) Math.floorMod(NativeEngine.absoluteStep(), own) else step, value)
        }
    }

    /** After a stop, settings left where the automation put them go back to the project's values. */
    private fun restoreAfterAutomation() {
        if (project.value.automation.isNotEmpty()) pushMixer(project.value)
    }

    // --- Remix: a separated song played along with the project ---------------------------------

    /** Lot D2 (« case Remix du Live »): a passage of the song per brick of the Live grid's remix column. */
    val liveRemix = com.pocketstudio.app.live.LiveRemixCells(this)

    private var stems: NativeStems? = null
    private var stemsId: String? = null
    /** Length in seconds of the stems loaded ([stemsId]): the export's end for a project saved before it kept it. */
    private val remixSeconds = MutableStateFlow(0.0)
    // The song stretched to the project's tempo (Remix.followTempo), and what it was made for.
    private var stretched: NativeStems? = null
    private var stretchedFor: Pair<String?, Double>? = null
    private var remixStretchJob: kotlinx.coroutines.Job? = null
    private var stretchPending: Pair<String, Double>? = null
    /** Stretch of what the engine plays now (engine frames = song frames x this). */
    private var playRatio = 1.0
    private val _remixStretching = MutableStateFlow(false)
    /** True while the song is being fitted to the project's tempo. */
    val remixStretching: StateFlow<Boolean> = _remixStretching.asStateFlow()

    private fun dropStretched() {
        remixStretchJob?.cancel()
        _remixStretching.value = false
        // The engine keeps its own reference until it lets go; freeing a whole song is not for Main.
        stretched?.let(::letGo)
        stretched = null
        stretchedFor = null
    }

    /** What an export renders with, from its start to its end (C18-remix-146): never the tempo touched meanwhile. */
    private inner class ExportHold(val project: Project) {
        /** The song's copy it plays (null: its song is not in memory) and how much longer that copy lasts. */
        var song: NativeStems? = null
        var ratio = 1.0
        /** The songs in use here, and those the project let go of meanwhile: closed by [end]. */
        private val held = ArrayList<NativeStems>()
        private val left = ArrayList<NativeStems>()

        private val cells = TempoFits()

        /** The Remix cells of [p] (the project, or one of its files alone) at this export's tempo, on the engine described. */
        fun pushCells(p: Project) {
            for (c in p.remix.cells) {
                if (c.scene !in 0 until minOf(Scene.MAX, NativeEngine.REMIX_CELLS)) continue
                val stored = padSamples.native(c.file) ?: continue
                val copy = cells.ready(TempoFits.want("r${c.scene}", c.file, stored.frames, c.bpm, project.tempoBpm)) ?: continue
                NativeEngine.setRemixCellSound(c.scene, copy, c.withBeatsOf(stored.frames.toLong(), OfflineExport.SAMPLE_RATE).loopSteps(p.stepsPerBar), false)
            }
        }

        /** Whether [s], no longer the project's, is still needed here: it is then closed at the end. */
        fun keeps(s: NativeStems): Boolean = held.any { it === s }.also { if (it) left += s }

        /** The project's song and loops at its own tempo, made here when the tempo moved before it began. Main thread. */
        suspend fun take() {
            for (w in tempoFits.missing(fitWants(project))) {
                val source = padSamples.native(w.file) ?: continue
                tempoFits.register(w.key, finishOrRelease(Dispatchers.Default, NativeSample::close) { tempoFits.compute(source, w.frames) })
            }
            for (pad in padSamples.missingStretches(project.drums.lanes.map { it.sample }, project.tempoBpm)) {
                val source = padSamples.sourceOf(pad) ?: continue
                padSamples.registerStretch(padSamples.keyOf(pad, project.tempoBpm),
                    finishOrRelease(Dispatchers.Default, NativeSample::close) { padSamples.computeStretch(source, pad, project.tempoBpm) })
            }
            val id = project.remix.setId ?: return
            // The Remix cells' passages at the tempo too: the grid keeps only its own tempo's copies.
            for (c in project.remix.cells) {
                val source = padSamples.native(c.file) ?: continue
                val want = TempoFits.want("r${c.scene}", c.file, source.frames, c.bpm, project.tempoBpm) ?: continue
                if (cells.missing(listOf(want)).isEmpty()) continue
                cells.register(want.key, finishOrRelease(Dispatchers.Default, NativeSample::close) { cells.compute(source, want.frames) })
            }
            if (this@RhythmViewModel.project.value.remix.setId != id) throw UserMessage(tr("La chanson de ton morceau a changé pendant la préparation : recommence."))
            // A song that cannot be read is said, never left out of the file (every stem muted, nothing is missed).
            val own = stems?.takeIf { stemsId == id }
                ?: if (project.remix.stems.all { it.mute }) return
                else throw UserMessage(tr("Les pistes de « %s » ne sont plus sur l'appareil (ou la mémoire manque). Sépare à nouveau le morceau.", project.remix.name))
            held += own
            song = own
            val wanted = project.remix.stretchFor(project.tempoBpm)
            // A fitting that failed for the ears is tried again here: never a file out of time, without a word.
            if (wanted == 1.0 || wanted !in 0.5..2.0) return
            val ready = stretched?.takeIf { stretchedFor == (id to wanted) }
            val copy = ready ?: finishOrRelease(Dispatchers.Default, NativeStems::close) { runCatching { own.stretched(wanted) }.getOrNull() }
                ?: throw UserMessage(tr("Le morceau n'a pas pu être calé au tempo (mémoire insuffisante) : ferme d'autres applis et réessaie."))
            held += copy
            if (ready == null) left += copy
            song = copy
            ratio = wanted
        }

        /** The export is over: what only it still held goes (freeing a whole song is not for Main). */
        fun end() {
            held.clear()
            cells.close()
            val old = left.toList()
            left.clear()
            if (old.isNotEmpty()) kotlinx.coroutines.CoroutineScope(Dispatchers.Default).launch { old.forEach { it.close() } }
        }
    }

    private var exportHold: ExportHold? = null
    /** The hold whose export is being described ([pushRemix] gives the engine its song). */
    private var describedHold: ExportHold? = null

    /** The project no longer plays [old]: freed off the main thread, once an export using it is over. */
    private fun letGo(old: NativeStems) {
        if (exportHold?.keeps(old) == true) return
        viewModelScope.launch(Dispatchers.Default) { old.close() }
    }

    /** Fits the song to the tempo in the background; tempo drags settle first. */
    private val stretchFailed = HashSet<Pair<String, Double>>()

    private fun stretchStems(source: NativeStems, id: String, ratio: Double) {
        if (remixStretchJob?.isActive == true && stretchPending == id to ratio) return  // already on it
        if (id to ratio in stretchFailed) return  // tried already: no new attempt on every mixer move
        if (ratio !in 0.5..2.0) {
            stretchFailed += id to ratio
            _notice.value = tr("Le tempo de ton morceau est trop loin de celui de la chanson pour la caler (de la moitié au double).")
            return
        }
        remixStretchJob?.cancel()
        stretchPending = id to ratio
        _remixStretching.value = true
        remixStretchJob = viewModelScope.launch {
            kotlinx.coroutines.delay(600)
            // Once started it finishes: the copy is closed below (or on cancellation) if no longer wanted.
            val copy = finishOrRelease(Dispatchers.Default, NativeStems::close) {
                runCatching { source.stretched(ratio) }.getOrNull()
            }
            val p = project.value
            if (!isActive || p.remix.setId != id || p.remix.stretchFor(p.tempoBpm) != ratio || stems !== source) {
                copy?.close()
                return@launch
            }
            _remixStretching.value = false
            if (copy == null) {
                stretchFailed += id to ratio
                AppLog.add("Remix : calage au tempo impossible (mémoire ?)")
                _notice.value = tr("Le morceau n'a pas pu être calé au tempo (mémoire insuffisante) : il garde son tempo.")
                pushRemix()  // back to the song as is, not the copy for another tempo
                return@launch
            }
            val old = stretched
            stretched = copy
            stretchedFor = id to ratio
            pushRemix()  // the engine goes on from the same musical point in the new copy, crossfading
            // Freeing a whole song takes long: never on Main (the freeze of phase 16).
            if (old != null) letGo(old)
            AppLog.add("Remix : calé à ${"%.1f".format(p.tempoBpm)} BPM (x${"%.3f".format(ratio)})")
        }
    }

    internal object RemixCopy {
        /**
         * Stretch of the copy to play for [wanted] (1.0 = the song as is): the one made for it once
         * ready; meanwhile the copy for the previous tempo goes on (no swap back to the song's own
         * tempo during a tempo drag); the song as is when it cannot be fitted.
         */
        fun playRatio(canFit: Boolean, setId: String?, wanted: Double, stretchedFor: Pair<String?, Double>?): Double =
            if (!canFit || wanted == 1.0) 1.0 else stretchedFor?.takeIf { it.first == setId }?.second ?: 1.0
    }

    /** The song follows the project's tempo (stretched) or keeps its own. */
    fun setRemixFollowTempo(on: Boolean) = editRemix(null) { it.copy(followTempo = on) }
    private var stemsJob: kotlinx.coroutines.Job? = null
    private val _remixLoading = MutableStateFlow(false)
    val remixLoading: StateFlow<Boolean> = _remixLoading.asStateFlow()

    /** Waveform overview of the loaded stems (null until loaded). */
    private val _stemOverview = MutableStateFlow<StemOverview?>(null)
    val stemOverview: StateFlow<StemOverview?> = _stemOverview.asStateFlow()

    /** Song position (frames at 48 kHz) while the stems play, else -1. */
    private val _stemPosition = MutableStateFlow(-1L)
    val stemPosition: StateFlow<Long> = _stemPosition.asStateFlow()

    /**
     * The stem board's peaks: read from the song loaded for the remix, a few seconds at a time
     * (worker thread). Frames at 48 kHz, of the song as separated (never the stretched copy).
     */
    val boardPeaks: com.pocketstudio.app.remix.StemPeakSource = com.pocketstudio.app.remix.StemPeakSource { stem ->
        val loaded = stems ?: error("no stems loaded")
        com.pocketstudio.app.remix.StemPeaks.of(loaded.frames, 2) { start, count -> loaded.extract(stem, start, count.toLong()) }
    }

    /** Polls the playhead about 30 times a second while the Remix screen is visible. */
    suspend fun pollStemPosition() {
        if (!NativeEngine.isAvailable) return
        while (true) {
            // Back to song frames when a stretched copy plays.
            _stemPosition.value = NativeEngine.stemPositionNow().let { if (it < 0) it else Math.round(it / playRatio) }
            awaitMovingStep()
        }
    }

    /** Touching the waveform at [fraction] (0..1) of the song starts the remix at that bar. */
    fun setRemixStartAt(fraction: Float) {
        val r = project.value.remix
        val overview = _stemOverview.value ?: return
        val bar = r.barFrames(OfflineExport.SAMPLE_RATE)
        if (bar <= 0) return
        val frame = (fraction.coerceIn(0f, 1f) * overview.frames).toLong() - Math.round(r.firstBeat * OfflineExport.SAMPLE_RATE)
        setRemixStartBar((frame / bar).toInt().coerceAtLeast(0))
    }

    private fun pushRemix(p: Project = project.value) {
        if (!NativeEngine.isAvailable) return
        describedHold?.takeIf { NativeEngine.isCapturing && it.song != null && it.project.remix.setId == p.remix.setId }?.let { hold ->
            // C18-remix-146: an export plays the song as it was when it began, the phone's own is left alone.
            NativeEngine.setStems(hold.song)
            pushRemixStart(p, hold.ratio)
            pushStemMix(p)
            liveRemix.push(p)
            hold.pushCells(p)
            NativeEngine.setRemixCell(p.remixCellOf(p.scene))
            return
        }
        val loaded = stems?.takeIf { stemsId == p.remix.setId }
        // Following the project's tempo: the stretched copy once it is ready, the previous copy meanwhile.
        val ratio = p.remix.stretchFor(p.tempoBpm)
        val canFit = loaded != null && ratio in 0.5..2.0 && (p.remix.setId to ratio) !in stretchFailed
        val playRatioNow = RemixCopy.playRatio(canFit, p.remix.setId, ratio, stretchedFor)
        val fitted = stretched?.takeIf { loaded != null && stretchedFor == (p.remix.setId to ratio) }
        NativeEngine.setStems(if (playRatioNow != 1.0) stretched else loaded)
        playRatio = playRatioNow
        pushRemixStart(p)
        if (loaded != null && ratio != 1.0 && fitted == null) stretchStems(loaded, p.remix.setId!!, ratio)
        if (loaded != null && _stemOverview.value == null) readOverview(loaded)
        if (ratio == 1.0 && (stretched != null || remixStretchJob?.isActive == true)) dropStretched()
        pushStemMix(p)
        val wanted = p.remix.setId
        if (loaded == null && stems != null) {
            // Another song (or none): the engine let go of the old one, free it now, not after the next load.
            dropStretched()
            stems?.takeIf { exportHold?.keeps(it) != true }?.close()
            stems = null
            stemsId = null
            _stemOverview.value = null
        }
        if (loaded == null && wanted != null && stemsJob?.isActive != true) loadStems(wanted)
        liveRemix.push(p)
        // The passage of the brick heard (an export: the scene it renders; a song's parts stage theirs).
        if (NativeEngine.isCapturing) NativeEngine.setRemixCell(p.remixCellOf(p.scene)) else liveRemixPushed()
    }

    /** The four stems' faders, mutes, solos and pieces. */
    private fun pushStemMix(p: Project) {
        p.remix.stems.forEachIndexed { i, m ->
            NativeEngine.setStemParam(i, 0, m.volume)
            NativeEngine.setStemParam(i, 1, if (m.mute) 1f else 0f)
            NativeEngine.setStemParam(i, 2, if (m.solo) 1f else 0f)
            // Step 5b: its pieces (cut, moved, faded), in frames of the song as separated.
            NativeEngine.setStemClips(i, p.remix.stemClipFrames(i, OfflineExport.SAMPLE_RATE))
        }
    }

    /** Song step the live playback started on, as the remix places its song ([remixFrom]). */
    private var remixFromLive = 0
    /** The song step an export engine starts on ([describe] sets it; else a scene on its own). */
    private var captureSongStep = NativeEngine.OUTSIDE_SONG

    /**
     * The song step a playback starting on song step [songStep] stands for, as the remix places its
     * song: that step in the song; a scene on its own ([NativeEngine.OUTSIDE_SONG]) where [scene]
     * first plays in the song; without a song, the song comes in right away.
     */
    private fun remixFrom(p: Project, songStep: Int, scene: Int): Int = when {
        p.song.isEmpty() -> p.remix.atStep
        songStep >= 0 -> songStep
        else -> p.remixFromStepAlone(scene)
    }

    /** Where the stems start on the transport's first step: the song comes in on its step ([Remix.atStep]). */
    private fun pushRemixStart(p: Project = project.value, ratio: Double = playRatio) {
        if (!NativeEngine.isAvailable) return
        val from = if (NativeEngine.isCapturing) remixFrom(p, captureSongStep, p.scene) else remixFromLive
        NativeEngine.setStemStart(p.remixStemStart(OfflineExport.SAMPLE_RATE, ratio, from))
    }

    /** Starts the transport on song step [songStep], the remix's song placed for it first. */
    private fun enginePlay(countInBars: Int, songStep: Int) {
        val p = project.value
        remixFromLive = remixFrom(p, songStep, heardScene ?: p.scene)
        pushRemixStart(p)
        NativeEngine.play(countInBars, songStep)
    }

    /**
     * Where the song comes in, in the project's song (a sixteenth from its start): its voice on
     * the drop. Heard there from the next ▶. One undo step for a drag.
     */
    fun setRemixAt(step: Int) = editRemix("remix-at") { it.copy(atStep = step.coerceIn(0, Remix.MAX_AT_STEP)) }

    /** Reads the stems into the engine's memory (seconds, worker thread), then plays them along. */
    private fun loadStems(id: String) {
        val app = getApplication<Application>()
        _remixLoading.value = true
        stemsJob = viewModelScope.launch {
            // A finished load reaches the code below, which closes it if unwanted (or is closed on cancellation).
            val loaded = finishOrRelease(Dispatchers.IO, NativeStems::close) {
                StemStore.pin(app, id)  // also covers projects reopened from disk
                StemStore.read(StemStore.dirFor(app, id))?.let { set ->
                    NativeStems.load(set.stem("drums").path, set.stem("bass").path, set.stem("other").path, set.stem("vocals").path)
                }
            }
            _remixLoading.value = false
            stemsJob = null  // so pushRemix below may start the next load
            if (!isActive) {
                loaded?.close()
                return@launch
            }
            val wanted = project.value.remix
            if (loaded == null) {
                if (wanted.setId == id) {
                    AppLog.add("Remix : pistes de « ${wanted.name} » introuvables ou illisibles")
                    stemsLoadEnded(loaded = false)
                    _notice.value = tr("Les pistes de « %s » ne sont plus sur l'appareil (ou la mémoire manque). Sépare à nouveau le morceau.", wanted.name)
                }
                return@launch
            }
            if (wanted.setId != id) {
                loaded.close()
                if (wanted.setId != null) pushRemix()
                return@launch
            }
            val old = stems
            stems = loaded
            stemsId = id
            remixSeconds.value = loaded.frames.toDouble() / OfflineExport.SAMPLE_RATE
            // A project saved before the remix kept its length learns it (not an undo step).
            if (wanted.seconds <= 0) session.editQuietly { p -> if (p.remix.setId == id) p.copy(remix = p.remix.copy(seconds = remixSeconds.value)) else p }
            pushRemix()
            old?.takeIf { exportHold?.keeps(it) != true }?.close()  // the engine keeps its own reference until it lets go
            readOverview(loaded)
            AppLog.add("Remix : « ${wanted.name} » chargé (${loaded.frames / OfflineExport.SAMPLE_RATE} s)")
            stemsLoadEnded(loaded = true)
        }
    }

    private var overviewJob: kotlinx.coroutines.Job? = null
    private var overviewFor: NativeStems? = null

    /**
     * The four waveforms of [loaded] (worker thread). REV-224: a read gone wrong leaves them null,
     * and the next touch on the remix ([pushRemix]) reads them again, never null for good.
     */
    private fun readOverview(loaded: NativeStems) {
        if (overviewJob?.isActive == true && overviewFor === loaded) return
        overviewJob?.cancel()
        overviewFor = loaded
        overviewJob = viewModelScope.launch {
            val read = withContext(Dispatchers.Default) {
                runCatching { StemOverview(List(4) { loaded.peaks(it, OVERVIEW_BUCKETS) }, loaded.frames) }.getOrNull()
            }
            // Still the song loaded (not one let go meanwhile).
            if (stems === loaded) _stemOverview.value = read
        }
    }

    /** A8: the board of a song of the library cut apart (null: the project's own song, or none). */
    private val _apartBoard = MutableStateFlow<com.pocketstudio.app.remix.StemBoardUi?>(null)
    val apartBoard: StateFlow<com.pocketstudio.app.remix.StemBoardUi?> = _apartBoard.asStateFlow()

    /**
     * A8: « Découper » on a song of the library cuts it apart: never put in the project (no import, no song
     * changed), its pieces go to the workshop only ([stemBoardHost] keeps no cuts of a song the project does not
     * have). The project's own song opens its own board.
     */
    fun cutApart(set: StemSet) {
        _apartBoard.value = if (set.id == project.value.remix.setId) null
        else com.pocketstudio.app.remix.StemBoardUi(
            set.id, set.name, Math.round(set.seconds * OfflineExport.SAMPLE_RATE), set.info.bpm, set.info.firstBeat, apartPeaks(set.id),
        )
    }

    /** The peaks of a song apart: its 4 stems read once (worker thread), then kept with its board. */
    private fun apartPeaks(setId: String): com.pocketstudio.app.remix.StemPeakSource {
        val lock = Any()
        var all: List<com.pocketstudio.app.remix.StemPeaks>? = null
        return com.pocketstudio.app.remix.StemPeakSource { stem ->
            synchronized(lock) {
                val ready = all ?: run {
                    val set = StemStore.read(StemStore.dirFor(getApplication(), setId)) ?: error("stems gone")
                    val loaded = NativeStems.load(set.stem("drums").path, set.stem("bass").path, set.stem("other").path, set.stem("vocals").path)
                        ?: error("stems unreadable")
                    try {
                        List(4) { s -> com.pocketstudio.app.remix.StemPeaks.of(loaded.frames, 2) { start, count -> loaded.extract(s, start, count.toLong()) } }
                    } finally {
                        loaded.close()
                    }
                }.also { all = it }
                ready[stem]
            }
        }
    }

    fun closeApart() {
        _apartBoard.value = null
    }

    /**
     * The project plays a separated song along. One undo step. A project with music of its own keeps
     * its tempo and its key: the song follows the project's tempo (stretched, its pitch kept; remix
     * lot 1: Sarah's and Mehdi's jump up went from 174 to 120 BPM and changed key without a word).
     * An empty project takes the song's tempo and key. Returns true when the project took them.
     * [heard]: the parts the user kept on while listening (« Voix » alone): the others come in muted.
     */
    fun useSong(
        set: StemSet, heard: List<Boolean>? = null,
        choice: com.pocketstudio.model.SongImport? = null, sections: List<com.pocketstudio.model.SongSection> = emptyList(),
        /** Audit ultra round 1, n° 1: « Découper ce que je veux »: every part muted (a store of sounds, as « Dans un nouveau projet »). */
        asSource: Boolean = false,
    ): Boolean {
        val info = set.info
        val before = project.value
        // Step 5c: « Mettre Boys dans mon projet » says it (its defaults follow the same rule).
        val adopts = choice?.takeTempo ?: !before.hasMusicOfItsOwn()
        val setKey = choice?.setKey ?: adopts
        val place = choice?.place ?: com.pocketstudio.model.SongPlace.Whole
        // Step 4e: the song sets the tempo of a project without one (« Tempo calé sur Boys »).
        val lead = if (adopts) com.pocketstudio.model.AutoTempo.leadFor(before.copy(remix = Remix()), set.name, info.bpm) else null
        // Everything in one undo step (« Annuler » takes it all back).
        session.edit("remix") { p ->
            val stems = when {
                asSource -> List(Remix.STEMS) { com.pocketstudio.model.StemMix(mute = true) }
                place == com.pocketstudio.model.SongPlace.VoiceOnly -> Remix.stemsHeard(listOf(false, false, false, true))
                else -> Remix.stemsHeard(heard)
            }
            var remix = Remix(set.id, set.name, info.bpm, info.firstBeat, seconds = set.seconds, stems = stems)
            if (place == com.pocketstudio.model.SongPlace.Passage && choice != null) remix = remix.onlyPassage(choice.fromBar, choice.bars)
            val keyed = if (setKey) info.root?.let { p.copy(harmony = Harmony(it, if (info.minor) Scale.Minor else Scale.Major)) } ?: p else p
            val put = if (!adopts) keyed.copy(remix = remix.copy(followTempo = info.bpm > 0 && kotlin.math.abs(info.bpm - p.tempoBpm) > 0.05))
            else (lead?.let { com.pocketstudio.model.AutoTempo.led(keyed, it) } ?: keyed).copy(
                // A loop set the tempo already (a live pad): it stays, the song is stretched to it (unless asked).
                tempoBpm = if (info.bpm > 0 && (before.tempoLead == null || choice?.takeTempo == true)) info.bpm else p.tempoBpm,
                // It follows the tempo from then on: « − BPM + » on the Live moves it too.
                remix = remix.copy(followTempo = info.bpm > 0),
            )
            // Step 5a: in the song's structure too (a part as long as it when the song has none);
            // step 5c: or its parts as bricks.
            // Relecture tour 1, M2: « Découper ce que je veux » only keeps the song as a store of sounds,
            // a project in a loop stays a loop (no 90-bar part made for it).
            val placed = if (asSource) put.copy(remix = put.remix.copy(placed = true)) else put.withRemixPlaced()
            if (choice?.bricks == true && place != com.pocketstudio.model.SongPlace.Passage) placed.withSongSections(sections) ?: placed else placed
        }
        if (lead != null && kotlin.math.abs(lead.bpm - before.tempoBpm) >= 0.05) _tempoSet.value = TempoSet(lead.name, lead.bpm, before.tempoBpm)
        // Lot 6, R4 (seats B a #38, G a #12): a song longer than the project is said when it is chosen, not only in
        // « Prêt à partager ? » (its end is cut in the file; that sheet offers the two fixes).
        // Control seat B a-4 (A6, screens 37-39): a loop made as long as the song (it had no song) is said too.
        val made = project.value
        if (before.song.isEmpty() && made.song.isNotEmpty() && made.remixOverrunSeconds() <= 0) {
            val steps = made.song.sumOf { made.partSteps(it).toLong() }
            _notice.value = tr("Ta boucle devient un morceau aussi long que la chanson (%s). ↶ Annuler la remet comme avant.",
                com.pocketstudio.app.export.shareClock(kotlin.math.ceil(steps * 15.0 / made.tempoBpm.coerceAtLeast(1.0)).toInt()))
        } else sayRemixPastEnd()
        StemStore.pin(getApplication(), set.id)
        if (!NativeEngine.isAvailable) return adopts
        NativeEngine.setTempo(project.value.tempoBpm)
        if (project.value.drums.lanes.any { (it.sample?.fitBeats ?: 0) > 0 }) pushPads()
        pushRemix()
        return adopts
    }

    fun clearRemix() {
        dropStretched()
        session.edit("remix") { p -> p.copy(remix = Remix()) }
        StemStore.pin(getApplication(), null)
        pushRemix()
        stems?.takeIf { exportHold?.keeps(it) != true }?.close()
        stems = null
        stemsId = null
        _stemOverview.value = null
    }

    fun setStemVolume(stem: Int, v: Float) = editRemix("stem-$stem-vol") { it.withStem(stem) { s -> s.copy(volume = v) } }
    // Muted and alone at once means nothing (Benjamin, 2026-11-04): lighting one puts the other out.
    fun toggleStemMute(stem: Int) {
        val before = remixPastEnd()
        editRemix(null) { it.withStem(stem) { s -> s.copy(mute = !s.mute, solo = s.solo && s.mute) } }
        // Tour 6, seat B a (A6): the song heard again past the project's end (a 1-bar loop) is said, with the offer to lengthen.
        if (before <= 0) sayRemixPastEnd()
    }

    /**
     * Tour 6, seat B a (A6): seconds of the remix's song heard past the project's end: its song's, or, when it has none
     * (a loop, the song kept as a store of sounds), the loop's; 0 when it ends in time or is not heard.
     */
    private fun remixPastEnd(p: Project = project.value): Int {
        p.remixOverrunSeconds().let { if (it > 0) return it }
        val seconds = remixSecondsNow(p)
        if (p.song.isNotEmpty() || p.tempoBpm <= 0 || p.remixEndBars(seconds) == 0) return 0
        val over = p.remix.atStep.toLong() + p.remixSteps(seconds) - p.sceneSteps(p.scene)
        return if (over > 1) kotlin.math.ceil(over * 15.0 / p.tempoBpm - 1e-6).toInt().coerceAtLeast(1) else 0
    }

    /** Lot 6, R4 / tour 6 A6: « sa fin sera coupée », with « Allonger le morceau » in the same window. */
    private fun sayRemixPastEnd() {
        remixPastEnd().takeIf { it > 0 }?.let {
            val clock = com.pocketstudio.app.export.shareClock(it)
            // Fresh review (grave): a loop lets the song ring on (nothing is cut): said as such, the offer the same.
            val said = if (project.value.song.isEmpty()) tr("La chanson dure %s de plus que ta boucle : elle continue de jouer pendant que la boucle se répète.", clock)
            else tr("La chanson dépasse la fin du morceau de %s : sa fin sera coupée.", clock)
            _notice.value = said
            _noticeLengthen.value = said
        }
    }
    fun toggleStemSolo(stem: Int) = editRemix(null) { it.withStem(stem) { s -> s.copy(solo = !s.solo, mute = s.mute && s.solo) } }
    fun setRemixStartBar(bar: Int) = editRemix("remix-start") { it.copy(startBar = bar.coerceIn(0, Remix.MAX_START_BAR)) }

    // Step 5b: the song's stems edited in the Structure, on the bars (song step [step], a bar's
    // start), each an undo step; the stems' files are never changed.
    private fun remixSecondsNow(p: Project = project.value): Double =
        p.remix.seconds.takeIf { it > 0 } ?: _stemOverview.value?.let { it.frames.toDouble() / OfflineExport.SAMPLE_RATE } ?: 0.0

    /** Stem [stem] cut on song step [step]. */
    fun cutStemAt(stem: Int, step: Int) {
        val p = project.value
        editRemix(null) { it.cutStem(stem, p.remixTimeAtStep(step), remixSecondsNow(p)) }
    }

    /** The piece of stem [stem] under song step [step] moved by [bars] bars (later when positive). */
    fun moveStemPieceAt(stem: Int, step: Int, bars: Int) {
        val p = project.value
        editRemix(null) { it.moveStemPiece(stem, p.remixTimeAtStep(step) + 1e-6, bars * p.stepsPerBar * p.remixSecondsPerStep(), remixSecondsNow(p)) }
    }

    /** A fade of a bar in ([atStart]) or out on the piece of stem [stem] under song step [step]; again: none. */
    fun toggleStemFadeAt(stem: Int, step: Int, atStart: Boolean) {
        val p = project.value
        val t = p.remixTimeAtStep(step) + 1e-6
        val seconds = remixSecondsNow(p)
        val piece = p.remix.piecesOf(stem, seconds).getOrNull(p.remix.pieceAt(stem, t, seconds)) ?: return
        val bar = p.stepsPerBar * p.remixSecondsPerStep()
        editRemix(null) {
            if (atStart) it.fadeStemPiece(stem, t, fadeIn = if (piece.fadeIn > 0) 0.0 else bar, seconds = seconds)
            else it.fadeStemPiece(stem, t, fadeOut = if (piece.fadeOut > 0) 0.0 else bar, seconds = seconds)
        }
    }

    /** The piece of stem [stem] under song step [step] taken away. */
    fun removeStemPieceAt(stem: Int, step: Int) {
        val p = project.value
        editRemix(null) { it.removeStemPiece(stem, p.remixTimeAtStep(step) + 1e-6, remixSecondsNow(p)) }
    }

    /** Stem [stem] as separated again. */
    fun resetStem(stem: Int) = editRemix(null) { it.resetStem(stem) }

    /** Chantier 10 (« Prêt à partager ? »): « Allonger le morceau » until the remix's song ends in it; one undo step. */
    fun lengthenSongForRemix() {
        val following = songPlaying()
        val before = project.value.song
        val seconds = remixSecondsNow()
        session.edit { p ->
            if (p.song.isNotEmpty()) p.withSongLengthenedForRemix()
            // Tour 6 (A6): a loop gets a song as long as the remix's (the loop's brick replayed), as a placed song does.
            else if (remixPastEnd(p) <= 0) p
            else {
                val steps = p.remix.atStep.toLong() + p.remixSteps(seconds)
                val bars = ((steps + p.stepsPerBar - 1) / p.stepsPerBar.coerceAtLeast(1)).toInt().coerceIn(1, com.pocketstudio.model.SongPart.MAX_BARS)
                p.copy(song = listOf(com.pocketstudio.model.SongPart(scene = p.scene, bars = bars)))
            }
        }
        // Fresh review (grave): the engine may already hold the song's end for the part playing; the parts added
        // after it are staged as « + » does ([insertSongPart]); the part on now keeps playing.
        if (following && project.value.song != before) followSongEdit { i, _ -> i }
    }

    /** Chantier 10: « Couper la chanson à la fin »: the remix's stems end with the song (a short fade); one undo step. */
    fun cutRemixAtSongEnd() {
        session.edit { it.withRemixCutAtSongEnd() }
        pushRemix()
    }

    private fun editRemix(key: String?, transform: (Remix) -> Remix) {
        session.edit(key) { p -> p.copy(remix = transform(p.remix)) }
        pushRemix()
    }

    /** Bars « → Pad » and « → Live » copy (1, 2 or 4): kept while the user goes to the drums and back. */
    private val _remixPadBars = MutableStateFlow(1)
    val remixPadBars: StateFlow<Int> = _remixPadBars.asStateFlow()
    fun setRemixPadBars(bars: Int) { if (bars in listOf(1, 2, 4)) _remixPadBars.value = bars }

    /** A cut waiting for the user's word: every pad is used, the selected one would be covered. */
    data class StemPadAsk(val stem: Int, val bars: Int, val lane: Int)
    private val _stemPadAsk = MutableStateFlow<StemPadAsk?>(null)
    val stemPadAsk: StateFlow<StemPadAsk?> = _stemPadAsk.asStateFlow()

    /** The last cut of the song put on a pad (its pad), and what the screen says of it. */
    data class RemixCut(val lane: Int, val message: String)
    private val _remixCut = MutableStateFlow<RemixCut?>(null)
    val remixCut: StateFlow<RemixCut?> = _remixCut.asStateFlow()

    /**
     * [bars] bars of one stem, from the remix start, onto a free pad: the selected one when it is
     * free, else the first one no beat uses ([RemixVoice.padFor]). Every pad used: the screen asks
     * before covering the selected one ([stemPadAsk]). Never a kick silently replaced.
     */
    fun stemToPad(stem: Int, bars: Int) {
        // Audit ultra round 3, zone 1, n° 4: every drum pad holds a kit sound (a free one is a Tom médium nobody plays):
        // never covered unasked, the pads' names shown first, the free one proposed.
        val lane = RemixVoice.padFor(project.value, _transport.value.selectedPad)
        _stemPadAsk.value = StemPadAsk(stem, bars, lane ?: _transport.value.selectedPad)
    }

    /**
     * The pad picked in the question (audit ultra round 1, n° 2: a pad picker, not « replace the
     * selected pad? »): the cut goes on pad [lane] after all (null: the one first proposed).
     */
    fun confirmStemPad(lane: Int? = null) {
        val ask = _stemPadAsk.value ?: return
        _stemPadAsk.value = null
        cutToPad(ask.stem, ask.bars, lane?.takeIf { it in 0 until DrumPattern.PAD_COUNT } ?: ask.lane)
    }

    fun dismissStemPadAsk() {
        _stemPadAsk.value = null
    }

    private fun cutToPad(stem: Int, bars: Int, lane: Int) {
        val source = stems ?: return
        if (_sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording) return
        val r = project.value.remix
        val count = r.barFrames(OfflineExport.SAMPLE_RATE) * bars
        if (count <= 0) return
        if (count > AudioDecoder.MAX_SECONDS * OfflineExport.SAMPLE_RATE) {
            _sampleTask.value = SampleTask.Failed(tr("Trop long pour un pad : choisis moins de mesures."))
            return
        }
        val french = STEM_LABELS.getOrElse(stem) { "Piste" }
        val name = RemixVoice.cutName(project.value, french)
        _remixCut.value = null
        // Audit ultra round 2, zone 1, n° 5: the drum sound the cut takes the place of, said with it.
        val replaced = padName(project.value, lane)
        sampleJob(tr("%s vers le pad…", tr(STEM_LABELS.getOrElse(stem) { "Piste" })), lane = lane, done = { cutDone(lane, replaced) }) {
            val audio = source.extract(stem, r.startFrame(OfflineExport.SAMPLE_RATE), count)
            if (audio.isEmpty()) throw UserMessage(tr("Ce passage est après la fin du morceau."))
            val (sample, prepared) = padSamples.add(Pcm(audio, 2, OfflineExport.SAMPLE_RATE), name)  // French, shown translated
            sample.copy(attack = RemixVoice.CUT_ATTACK, release = RemixVoice.CUT_RELEASE) to prepared
        }
    }

    /** PRISES-RYTHME: the Mode simple calls the drums' page « Rythme »: the words that send there say so. */
    private fun simpleMode(): Boolean = com.pocketstudio.app.settings.SettingsStore.state.value.simpleMode

    /** The cut is on pad [lane]: selected (the drums open on it), and said on the Remix page. */
    private fun cutDone(lane: Int, replaced: String) {
        selectPad(lane)
        val name = project.value.drums.lanes.getOrNull(lane)?.sample?.name ?: return
        val shown = com.pocketstudio.model.DefaultNames.shownSample(name)
        _remixCut.value = RemixCut(
            lane,
            if (simpleMode()) tr("« %1\$s » remplace « %2\$s » sur le pad %3\$d (la flèche retour le remet). Pose-le dans Rythme, sur la partie de ton choix.", shown, replaced, lane + 1)
            else tr("« %1\$s » remplace « %2\$s » sur le pad %3\$d (la flèche retour le remet). Pose-le dans Batterie, sur la partie de ton choix.", shown, replaced, lane + 1),
        )
    }

    /**
     * « Découper la voix en phrases »: each sung phrase from the remix start (the voice's silences
     * part them) on a free pad, up to 8, with a short fade on each end. One undo step. The kick
     * and the pads the beat plays are never covered.
     */
    fun splitVoice() {
        val source = stems ?: return
        if (_sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording) return
        val p = project.value
        val free = RemixVoice.freePads(p)
        if (free.isEmpty()) {
            _sampleTask.value = SampleTask.Failed(
                if (simpleMode()) tr("Tous les pads servent déjà : vide un pad dans Rythme, puis recommence.")
                else tr("Tous les pads servent déjà : vide un pad dans Batterie, puis recommence."),
            )
            return
        }
        val from = p.remix.startFrame(OfflineExport.SAMPLE_RATE).coerceAtLeast(0L)
        val left = source.frames - from
        if (left <= 0) {
            _sampleTask.value = SampleTask.Failed(tr("Ce passage est après la fin du morceau."))
            return
        }
        _remixCut.value = null
        _sampleTask.value = SampleTask.Busy(tr("Découpe de la voix en phrases…"))
        val first = RemixVoice.cutName(p, VOICE_LABEL).substringAfterLast(' ').toIntOrNull() ?: 1
        viewModelScope.launch {
            try {
                val made = withContext(Dispatchers.IO) {
                    // The voice's loudness every 10 ms, from the remix start.
                    val slice = OfflineExport.SAMPLE_RATE / 100
                    val all = source.peaks(VOICE_STEM, (source.frames / slice).toInt().coerceIn(1, 200_000))
                    val perSlice = source.frames.toDouble() / all.size
                    val skip = (from / perSlice).toInt().coerceIn(0, all.size)
                    val peaks = all.copyOfRange(skip, all.size)
                    val found = RemixVoice.phrases(
                        peaks, minGapSlices = 35, minSlices = 30, padBefore = 3, padAfter = 12, max = minOf(8, free.size),
                    )
                    found.mapIndexed { k, (a, b) ->
                        val start = Math.round((skip + a) * perSlice)
                        val count = minOf(Math.round((b - a) * perSlice), AudioDecoder.MAX_SECONDS.toLong() * OfflineExport.SAMPLE_RATE)
                        val audio = source.extract(VOICE_STEM, start, count)
                        val (sample, prepared) = padSamples.add(Pcm(audio, 2, OfflineExport.SAMPLE_RATE), "$VOICE_LABEL ${first + k}")
                        Triple(free[k], sample.copy(attack = RemixVoice.CUT_ATTACK, release = RemixVoice.CUT_RELEASE), prepared)
                    }
                }
                if (made.isEmpty()) {
                    _sampleTask.value = SampleTask.Failed(tr("Aucune phrase chantée trouvée après le trait vert."))
                    return@launch
                }
                made.forEach { padSamples.register(it.third) }
                session.edit { q -> q.copy(drums = made.fold(q.drums) { d, (lane, sample, _) -> d.withSample(lane, sample) }) }
                pushPads()
                _sampleTask.value = SampleTask.Idle
                selectPad(made.first().first)
                val pads = made.map { it.first + 1 }
                AppLog.add("Remix : ${made.size} phrases de la voix sur les pads $pads")
                _remixCut.value = RemixCut(
                    made.first().first,
                    if (simpleMode()) {
                        if (made.size == 1) tr("1 phrase sur le pad %s. Pose-la dans Rythme, sur la partie de ton choix.", pads.joinToString(", "))
                        else tr("Tes phrases sont sur les pads %s. Pose-les dans Rythme, sur la partie de ton choix.", pads.joinToString(", "))
                    } else trCount(made.size, "1 phrase sur le pad %2\$s. Pose-la dans Batterie, sur la partie de ton choix.", "%1\$d phrases sur les pads %2\$s. Pose-les dans Batterie, sur la partie de ton choix.", made.size, pads.joinToString(", ")),
                )
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Throwable) {
                AppLog.add("Remix : découpe en phrases impossible (${e.message})")
                _sampleTask.value = SampleTask.Failed(tr("Ça n'a pas marché : %s", e.message ?: e.javaClass.simpleName))
            }
        }
    }

    // --- Step 5d: « Piocher dans la chanson » (the song's stems as material of the project) -------

    /** Stereo floats to mono. */
    private fun monoOf(stereo: FloatArray) = FloatArray(stereo.size / 2) { (stereo[it * 2] + stereo[it * 2 + 1]) * 0.5f }

    /**
     * « La batterie en kit »: the drums stem's hits (its first minute from the remix start) told
     * apart, the cleanest kicks, snares and hat made one-shots on the kit's pads (Kick, Kick 2,
     * Caisse, Caisse 2, Charley): the step grid plays them at once. One undo step.
     */
    fun drumsToKit() {
        val source = stems ?: return
        if (_sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording) return
        val p = project.value
        val rate = OfflineExport.SAMPLE_RATE
        val from = p.remix.startFrame(rate).coerceAtLeast(0L)
        val count = minOf(source.frames - from, 60L * rate)
        val song = p.remix.name.ifBlank { "Remix" }
        if (count <= 0) return
        val lane808 = com.pocketstudio.model.StudioDrums.LANE_808
        val keeps808 = p.padVoices[lane808]?.kind == PadVoice.BASS_808 && p.drums.lanes[lane808].sample == null
        _remixCut.value = null
        _sampleTask.value = SampleTask.Busy(tr("Kit de %s : je cherche les coups…", song))
        viewModelScope.launch {
            try {
                val made = withContext(Dispatchers.IO) {
                    val hits = com.pocketstudio.model.SongMatter.drumHits(monoOf(source.extract(DRUMS_STEM, from, count)), rate)
                    val starts = hits.map { it.at }
                    val lanes = mapOf(
                        // C18-remix-154: the song's own 808 bass is never covered by a second kick.
                        com.pocketstudio.model.SongMatter.Drum.Kick to if (keeps808) listOf(0) else listOf(0, 1),
                        com.pocketstudio.model.SongMatter.Drum.Snare to listOf(2, 3),
                        com.pocketstudio.model.SongMatter.Drum.Hat to listOf(5),
                    )
                    val names = mapOf(com.pocketstudio.model.SongMatter.Drum.Kick to "Kick", com.pocketstudio.model.SongMatter.Drum.Snare to "Caisse", com.pocketstudio.model.SongMatter.Drum.Hat to "Charley")
                    com.pocketstudio.model.SongMatter.bestHits(hits).flatMap { (kind, best) ->
                        best.zip(lanes.getValue(kind)).map { (hit, lane) ->
                            // Up to the next hit (a one-shot, not the next one too), at most its kind's length.
                            val next = starts.firstOrNull { it > hit.at } ?: Int.MAX_VALUE
                            val length = minOf(com.pocketstudio.model.SongMatter.oneShotFrames(kind, rate), next - hit.at).toLong()
                            val audio = source.extract(DRUMS_STEM, from + hit.at, length)
                            val (sample, prepared) = padSamples.add(Pcm(audio, 2, rate), com.pocketstudio.model.DefaultNames.stemPad(names.getValue(kind), song))
                            Triple(lane, sample.copy(release = RemixVoice.CUT_RELEASE), prepared)
                        }
                    }.sortedBy { it.first }
                }
                if (made.isEmpty()) {
                    _sampleTask.value = SampleTask.Failed(tr("Pas de coups de batterie trouvés dans %s.", song))
                    return@launch
                }
                made.forEach { padSamples.register(it.third) }
                session.edit { q -> q.copy(drums = made.fold(q.drums) { d, (lane, sample, _) -> d.withSample(lane, sample) }) }
                pushPads()
                _sampleTask.value = SampleTask.Idle
                val pads = made.map { it.first + 1 }
                AppLog.add("Remix : kit de la batterie sur les pads $pads")
                val lanes = project.value.drums.lanes
                val said = if (made.any { lanes[it.first].hits.isNotEmpty() }) tr("Kit « %1\$s » sur les pads %2\$s : tes pas le jouent déjà.", song, pads.joinToString(", "))
                    else tr("Kit « %1\$s » sur les pads %2\$s : touche-les pour les entendre, ou pose des pas.", song, pads.joinToString(", "))
                _remixCut.value = RemixCut(made.first().first, if (keeps808) said + " " + tr("Ta basse 808 reste sur le pad %d.", lane808 + 1) else said)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Throwable) {
                AppLog.add("Remix : kit de la batterie impossible (${e.message})")
                _sampleTask.value = SampleTask.Failed(tr("Ça n'a pas marché : %s", e.message ?: e.javaClass.simpleName))
            }
        }
    }

    /**
     * « La basse en notes »: the bass stem followed note by note over the bars where the scene shown
     * plays in the song (as heard there, on the project's sixteenths, at most 16 bars), on a new
     * bass track (any sound can play it) or, [acid], on the Acid 303. One undo step.
     */
    fun bassToNotes(acid: Boolean = false) = stemToNotes(voice = false, acid = acid)

    /**
     * Step 7f: « La voix en notes »: the sung melody of the « Voix » stem followed note by note, as
     * [bassToNotes] does the bass, on a new melody track (any sound can sing it). One undo step.
     */
    fun voiceToNotes() = stemToNotes(voice = true, acid = false)

    private fun stemToNotes(voice: Boolean, acid: Boolean) {
        val source = stems ?: return
        if (_sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording) return
        val p = project.value
        val rate = OfflineExport.SAMPLE_RATE
        val part = p.song.indexOfFirst { it.scene == p.scene }
        val step0 = if (part >= 0) p.songStepOf(part) else p.remix.atStep
        val maxSteps = if (acid) com.pocketstudio.model.AcidPattern.MAX_STEPS else com.pocketstudio.model.NoteClip.MAX_STEPS
        val steps = (if (part >= 0) p.partSteps(p.song[part]) else 8 * p.stepsPerBar).coerceIn(p.stepsPerBar, maxSteps)
        // Frames of the song as separated a sixteenth lasts here (the song stretched or not).
        val stepFrames = p.remixSecondsPerStep() * rate
        val partStart = Math.round(p.remixTimeAtStep(step0) * rate).coerceAtLeast(0L)
        val song = p.remix.name.ifBlank { "Remix" }
        if (stepFrames <= 0 || partStart >= source.frames) return
        _sampleTask.value = SampleTask.Busy(if (voice) tr("La voix de %s en notes…", song) else tr("La basse de %s en notes…", song))
        viewModelScope.launch {
            try {
                val notes = withContext(Dispatchers.Default) {
                    // n° 23: from where it sings (the part shown may be the song's silent intro: two notes, then
                    // nothing): the bars of the song with the most singing, from the part's bar on, else from the start.
                    val stem = if (voice) VOICE_STEM else BASS_STEM
                    val barFrames = stepFrames * p.stepsPerBar.coerceAtLeast(1)
                    val levels = stemBarLevels(source, stem, barFrames)
                    val fromBar = (partStart / barFrames).toInt()
                    val after = levels.copyOfRange(fromBar.coerceAtMost(levels.size), levels.size)
                    val bars = steps / p.stepsPerBar.coerceAtLeast(1)
                    val pick = if (after.any { it >= 0.25 * (levels.maxOrNull() ?: 0.0) && it > 0 }) fromBar + com.pocketstudio.model.SongMatter.singingStart(after, bars)
                    else com.pocketstudio.model.SongMatter.singingStart(levels, bars)
                    val start = if (levels.isEmpty()) partStart else Math.round(pick * barFrames).coerceIn(0L, source.frames - 1)
                    val count = minOf(source.frames - start, Math.round(stepFrames * (steps + 2)))
                    if (voice) com.pocketstudio.model.SongMatter.voiceNotes(monoOf(source.extract(VOICE_STEM, start, count)), rate, stepFrames, steps)
                    else com.pocketstudio.model.SongMatter.bassNotes(monoOf(source.extract(BASS_STEM, start, count)), rate, stepFrames, steps)
                }
                if (notes.isEmpty()) {
                    _sampleTask.value = SampleTask.Failed(if (voice) tr("Pas de notes de voix trouvées dans %s.", song) else tr("Pas de notes de basse trouvées dans %s.", song))
                    return@launch
                }
                _sampleTask.value = SampleTask.Idle
                if (acid) {
                    session.edit { q -> q.copy(acid = q.acid.copy(length = steps, steps = com.pocketstudio.model.SongMatter.acidSteps(notes, steps, q.acid.root))) }
                    pushAcid(project.value.acid)
                    _notice.value = tr("La basse de %1\$s sur l'Acid 303 : %2\$d notes.", song, notes.size)
                } else {
                    val q = project.value
                    val style = com.pocketstudio.app.library.styleOfProject(q.name)?.let(com.pocketstudio.model.StarterWizard::style)
                    val kind = if (voice) com.pocketstudio.model.TrackKind.Melody else com.pocketstudio.model.TrackKind.Bass
                    val next = com.pocketstudio.model.NewTracks.add(q, kind, style, false) ?: run {
                        _notice.value = tr("Huit pistes d'instruments au maximum : supprime-en une pour en ajouter une autre.")
                        return@launch
                    }
                    val added = next.tracks.first { t -> q.tracks.none { it.id == t.id } }.id
                    // The first track deleted from « Mes pistes »: this one takes its place (as « Ajouter une piste »).
                    val reuse = q.firstTrackDeleted
                    val id = if (reuse) 0 else added
                    val name = com.pocketstudio.model.DefaultNames.stemPad(if (voice) VOICE_LABEL else "Basse", song)
                    session.edit {
                        userTrack(next, added).let { r ->
                            // n° 23: the voice sings with a soft, voice-like sound at first (not the melody's test-like lead).
                            r.copy(tracks = r.tracks.map { t ->
                                if (t.id == added) t.copy(name = name, notes = com.pocketstudio.model.NoteClip(steps = steps, notes = notes))
                                    .let { if (voice) it.copy(synth = com.pocketstudio.model.SongMatter.VOICE_SOUND) else it } else t
                            })
                        }.let { if (reuse) it.intoFirstTrack(added) else it }
                    }
                    pushTracks()
                    pushMixer()
                    if (reuse) pushAutomation()
                    selectTrack(id)
                    _notice.value = if (voice) tr("La voix de %1\$s en %2\$d notes sur une piste à elle : change son son comme tu veux.", song, notes.size)
                    else tr("La basse de %1\$s en %2\$d notes sur une piste à elle : change son son comme tu veux.", song, notes.size)
                }
                AppLog.add("Remix : ${if (voice) "voix" else "basse"} en ${notes.size} notes${if (acid) " (Acid 303)" else ""}")
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Throwable) {
                AppLog.add("Remix : ${if (voice) "voix" else "basse"} en notes impossible (${e.message})")
                _sampleTask.value = SampleTask.Failed(tr("Ça n'a pas marché : %s", e.message ?: e.javaClass.simpleName))
            }
        }
    }

    /**
     * n° 23: each bar's loudness of stem [stem] (root mean square, mono), read ten seconds at a time
     * (a whole song never sits in memory). Worker thread.
     */
    private fun stemBarLevels(source: NativeStems, stem: Int, barFrames: Double): DoubleArray {
        if (barFrames <= 0) return DoubleArray(0)
        val bars = (source.frames / barFrames).toInt()
        val sums = DoubleArray(bars)
        val piece = 10L * OfflineExport.SAMPLE_RATE
        var at = 0L
        while (at < source.frames) {
            val mono = monoOf(source.extract(stem, at, minOf(piece, source.frames - at)))
            for (i in mono.indices) {
                val b = ((at + i) / barFrames).toInt()
                if (b < bars) sums[b] += mono[i].toDouble() * mono[i]
            }
            at += piece
        }
        return DoubleArray(bars) { kotlin.math.sqrt(sums[it] / barFrames) }
    }

    /** The last cut's start, end and fades ([remixCut]'s pad), one undo step per drag. */
    fun editCut(key: String?, transform: (PadSample) -> PadSample) {
        val lane = _remixCut.value?.lane ?: return
        editPadSampleOf(lane, key, transform)
    }

    /** Plays the last cut once, as its pad does. */
    fun playCut() {
        val lane = _remixCut.value?.lane ?: return
        if (NativeEngine.isAvailable) NativeEngine.triggerPad(lane, 0.9f)
    }

    /** [bars] bars of one stem onto the first empty live pad: switch the parts on and off in time. */
    fun stemToLive(stem: Int, bars: Int) {
        val source = stems ?: return
        if (_sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording) return
        val pad = project.value.live.clips.indexOfFirst { it == null }
        if (pad < 0) {
            _sampleTask.value = SampleTask.Failed(tr("Les 16 pads live sont pris : vides-en un dans Live › Pads."))
            return
        }
        val r = project.value.remix
        val count = r.barFrames(OfflineExport.SAMPLE_RATE) * bars
        if (count <= 0) return
        if (count > AudioDecoder.MAX_SECONDS * OfflineExport.SAMPLE_RATE) {
            _sampleTask.value = SampleTask.Failed(tr("Trop long pour un pad : choisis moins de mesures."))
            return
        }
        val label = tr(STEM_LABELS.getOrElse(stem) { "Piste" })
        if (project.value.live.size <= pad) setLiveSize(LivePads.SIZES.first { it > pad })
        sampleJob(tr("%1\$s vers le pad live %2\$d…", label, pad + 1), live = pad, beats = bars * 4) {
            val audio = source.extract(stem, r.startFrame(OfflineExport.SAMPLE_RATE), count)
            if (audio.isEmpty()) throw UserMessage(tr("Ce passage est après la fin du morceau."))
            padSamples.add(Pcm(audio, 2, OfflineExport.SAMPLE_RATE), com.pocketstudio.model.DefaultNames.stemPad(STEM_LABELS.getOrElse(stem) { "Piste" }, r.name))  // French, shown translated
        }
    }

    // --- Stem board (Remix « tableau des pistes », B3): where a stretch of a stem goes ------------

    private var stemBoardMade: com.pocketstudio.app.remix.StemBoardRouter? = null

    /**
     * The stem board's actions: a stretch onto a free pad, a new instrument or audio track, a live
     * pad; a voice cut into its phrases. The cuts and the phrases are B2's [com.pocketstudio.app.remix.StemEditor].
     */
    val stemBoard: com.pocketstudio.app.remix.StemBoardRouter
        get() = stemBoardMade ?: com.pocketstudio.app.remix.StemBoardRouter(
            viewModelScope, stemBoardHost, com.pocketstudio.app.remix.StemEditor,
            com.pocketstudio.app.guide.EnginePcmPlayer(viewModelScope),
        ).also {
            stemBoardMade = it
            // A2: the workshop's shelf is read from its file once; read here, off the screen's thread, before the cut screen asks.
            viewModelScope.launch(Dispatchers.IO) { runCatching { com.pocketstudio.app.remix.CutShelfStore.of(getApplication()) } }
        }

    /** What the stem board does to the project (tests drive it with their own edits and player). */
    internal val stemBoardHost: com.pocketstudio.app.remix.StemBoardHost = object : com.pocketstudio.app.remix.StemBoardHost {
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

        override fun busy(): Boolean =
            _sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording ||
                _audioRecording.value != null || _trackSoundBusy.value == BUSY_TRACK_SOUND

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
            if (project.value.addTrack() == null) return null
            val root = withContext(Dispatchers.Default) {
                val ch = pcm.channels
                RootNote.detect(FloatArray(pcm.frames) { i -> (0 until ch).sumOf { c -> pcm.data[i * ch + c].toDouble() }.toFloat() / ch }, pcm.sampleRate)
            }
            val (sample, prepared) = withContext(Dispatchers.IO) { padSamples.add(pcm, name) }
            padSamples.register(prepared)
            var id: Int? = null
            // One undo step: the track and its sound together.
            session.edit { p ->
                val next = p.addTrack(name) ?: return@edit p
                val added = next.tracks.first { t -> p.tracks.none { it.id == t.id } }
                // The first track deleted from « Mes pistes »: this one takes its place (as « Ajouter une piste »).
                val reuse = p.firstTrackDeleted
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
                    sample.file, sample.name, seconds = pcm.seconds, start = atStep, loopSteps = bars * p.stepsPerBar,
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

        override suspend fun putOnLivePad(pcm: Pcm, name: String, pad: Int, bpm: Double, color: Int) {
            val (sample, prepared) = withContext(Dispatchers.IO) { padSamples.add(pcm, name) }
            padSamples.register(prepared)
            // One undo step: the grid grown to show the pad, and its sound.
            session.edit { p ->
                val size = if (p.live.size <= pad) LivePads.SIZES.first { it > pad } else p.live.size
                val seconds = prepared.info.seconds
                // Step 4f: a loop of the song (cut at [bpm]) follows the project's tempo, as a library loop.
                val follows = bpm > 0.0 && seconds >= com.pocketstudio.model.AutoTempo.MIN_LOOP_SECONDS && com.pocketstudio.model.AutoTempo.canFit(bpm, p.tempoBpm)
                // Remix audit 1215, X7: the workshop piece's colour, kept by the pad.
                val clip = if (follows) LiveClip(sample.file, sample.name, LivePads.beatsFor(seconds, bpm), bpm = bpm, color = color)
                else LiveClip(sample.file, sample.name, LivePads.beatsFor(seconds, p.tempoBpm), color = color)
                p.copy(live = p.live.copy(size = size).with(pad, clip.onPadOf(p.live.at(pad))))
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
            this@RhythmViewModel.undo()
            return session.undoTop !== step
        }

        // Remix code 1215, R2: the step that undo would take back, so the banner takes back only its own piece.
        override fun lastStep(): Any? = session.undoTop
    }

    /** A song's stems as the stem board reads them: [fit] the copy at the project's tempo ([ratio] times as long), if any. */
    private class StemReading(
        private val stems: NativeStems,
        private val fit: NativeStems?,
        private val ratio: Double,
        override val songBpm: Double,
        firstBeat: Double,
        override val fittedBpm: Double,
    ) : com.pocketstudio.app.remix.StemSource {
        override val frames: Long = stems.frames
        override val firstBeatFrame: Long = Math.round(firstBeat * OfflineExport.SAMPLE_RATE)

        override fun read(stem: Int, start: Long, count: Long, fitted: Boolean): FloatArray {
            val copy = fit
            if (fitted && copy != null) {
                // The copy went meanwhile (another tempo): the song as it is.
                runCatching { return copy.extract(stem, Math.round(start * ratio), Math.round(count * ratio)) }
            }
            return stems.extract(stem, start, count)
        }
    }

    // --- Instrument library (General MIDI banks) -------------------------------------------

    private val _library = MutableStateFlow<LibraryState>(LibraryState.Missing)
    val library: StateFlow<LibraryState> = _library.asStateFlow()
    /** The bank shown in the browser (and loaded once opened). */
    private val _bankId = MutableStateFlow(project.value.instrument?.bankId ?: InstrumentLibrary.BANKS[0].id)
    val bankId: StateFlow<String> = _bankId.asStateFlow()
    /** Banks in memory: the one shown in the browser and those the tracks play. */
    private val fonts = HashMap<String, SoundFont>()
    private val loadingBanks = HashSet<String>()
    /** The bank shown in the browser, once open. */
    private val soundFont: SoundFont? get() = fonts[_bankId.value]
    /** Each bank's own state (C18-rythme-51); the one shown is [library]. Its lock: a download says how far it is from its own thread. */
    private val bankStates = HashMap<String, LibraryState>()
    /** The banks being downloaded, and whether the user cancelled. */
    private val bankDownloads = HashMap<String, java.util.concurrent.atomic.AtomicBoolean>()

    private fun bankState(id: String, state: LibraryState) = synchronized(bankStates) {
        bankStates[id] = state
        if (_bankId.value == id) _library.value = state
    }

    /** What each track's General MIDI instrument is in the live engine (bank, preset index). */
    private val liveInstruments = HashMap<Int, Pair<SoundFont?, Int>>()

    /** Every track's General MIDI instrument (a track whose bank is not open yet plays its synth). */
    private fun pushInstrument(p: Project = project.value) {
        if (!NativeEngine.isAvailable) return
        // The live engine only gets the tracks that change: a new instance cuts the notes held on
        // that track (an undo while playing must not). An export engine gets them all.
        val live = !NativeEngine.isCapturing
        // G1b: the layers' sounds too (as sounds of their own), and the slots of the layers gone back to none.
        val layerSounds = (0 until InstrumentTrack.MAX).flatMap { id ->
            val layers = if (id == 0 || p.tracks.any { it.id == id }) p.track(id).layers else emptyList()
            (0 until NativeEngine.LAYERS).map { k -> (layers.getOrNull(k)?.sound ?: com.pocketstudio.model.LayerSound()).asTrack(NativeEngine.layerSound(id, k)) }
        }
        (p.instrumentTracks + layerSounds).forEach { t ->
            val font = t.instrument?.let { fonts[it.bankId] }
            val index = t.instrument?.let { font?.indexOf(it.bank, it.program) } ?: -1
            val wanted = if (font != null && index >= 0) font to index else null to 0
            if (live) {
                val had = liveInstruments[t.id]
                if (had != null && had.first === wanted.first && had.second == wanted.second) return@forEach
            }
            // Remembered only once the engine took it: a lost command is sent again next time.
            if (NativeEngine.setInstrument(wanted.first, wanted.second, t.id) && live) liveInstruments[t.id] = wanted
        }
    }

    /** Opens the banks the tracks play that are on the phone but not in memory yet. */
    private fun loadTrackFonts() {
        val app = getApplication<Application>()
        val wanted = project.value.allTrackSounds.mapNotNull { it.instrument?.bankId }.toSet()
        refusedBanks.retainAll(wanted)
        wanted.filter { it !in fonts && it !in loadingBanks && it !in refusedBanks }.forEach { id ->
            val bank = InstrumentLibrary.bank(id)
            if (!InstrumentLibrary.isInstalled(app, bank)) return@forEach
            InstrumentLibrary.memoryShortfall(app, bank)?.let { needed ->
                AppLog.add("Banque ${bank.name} non ouverte : mémoire libre insuffisante")
                _notice.value = bankMemoryMessage(needed)
                return@forEach
            }
            readBank(bank)
        }
    }

    /** The tracks' banks, sound files that would not open: not checked and said again at every ↶ (« Réessayer » tries again). */
    private val refusedBanks = HashSet<String>()

    /** Opens [bank], on the phone (checked first; a damaged file is deleted and said, C18-rythme-170). */
    private fun readBank(bank: com.pocketstudio.app.instruments.Bank) {
        val app = getApplication<Application>()
        val id = bank.id
        loadingBanks += id
        bankState(id, LibraryState.Loading)
        viewModelScope.launch {
            var damaged = false
            val font = withContext(Dispatchers.IO) {
                if (InstrumentLibrary.verify(app, bank)) SoundFont.load(InstrumentLibrary.file(app, bank))
                else null.also { damaged = true; InstrumentLibrary.file(app, bank).delete() }
            }
            loadingBanks -= id
            if (font == null) {
                // The file is sound but would not open: the memory went short meanwhile, downloading it again changes nothing.
                val why = if (damaged) tr("La bibliothèque était abîmée : télécharge-la à nouveau.")
                else bankMemoryMessage(com.pocketstudio.app.instruments.BankMemory.needed(bank.sizeBytes))
                AppLog.add("Banque ${bank.name} non ouverte : ${if (damaged) "fichier abîmé" else "ouverture refusée"}")
                bankState(id, LibraryState.Failed(why))
                if (!damaged) refusedBanks += id
                if (project.value.allTrackSounds.any { it.instrument?.bankId == id }) _notice.value = why
                return@launch
            }
            refusedBanks -= id
            if (fonts.containsKey(id)) font.close() else fonts[id] = font
            bankState(id, LibraryState.Ready(fonts[id]!!.presets))
            AppLog.add("Bibliothèque ${bank.name} : ${fonts[id]!!.presets.size} sons")
            pushInstrument()
            releaseUnusedFonts()
        }
    }

    private fun bankMemoryMessage(needed: Long) =
        tr("Pas assez de mémoire libre pour ouvrir cette banque de sons (il faut environ %d Mo). Ferme des applis, ou choisis une banque plus légère.", (needed / 1_000_000).toInt())

    /** Closes banks nobody plays or browses any more (the engine keeps its own instances). */
    private fun releaseUnusedFonts() {
        // An export may be copying a font on its worker (TinySoundFont's count is not atomic).
        if (running != null || exportJobLive) return
        val used = project.value.allTrackSounds.mapNotNull { it.instrument?.bankId }.toSet() + _bankId.value + setOfNotNull(kitBank)
        fonts.keys.filter { it !in used }.forEach {
            bankState(it, LibraryState.Missing)  // looked at again when it is shown
            fonts.remove(it)?.close()
        }
    }

    /** Shows another bank in the browser, opening it if it is on the phone. */
    fun selectBank(id: String) {
        browseBank(id)
        showBank()
    }

    private fun browseBank(id: String) = synchronized(bankStates) {
        _bankId.value = id
        _library.value = bankStates[id] ?: LibraryState.Missing
    }

    /** The bank browsed becomes the one the track shown plays, if it plays one (C18-rythme-52); true when it changed. */
    private fun followTrackBank(): Boolean {
        val id = currentTrack.instrument?.let { InstrumentLibrary.bank(it.bankId).id } ?: return false
        if (id == _bankId.value) return false
        browseBank(id)
        return true
    }

    /** The panel opens: on the bank the track shown plays, or the one browsed last. */
    fun openLibrary() {
        followTrackBank()
        showBank()
    }

    /** Opens the shown bank if it is on the phone (checked first), else says it must be downloaded. */
    private fun showBank() {
        val bank = InstrumentLibrary.bank(_bankId.value)
        if (bank.id in bankDownloads || bank.id in loadingBanks) return
        fonts[bank.id]?.let {
            bankState(bank.id, LibraryState.Ready(it.presets))
            releaseUnusedFonts()
            return
        }
        val app = getApplication<Application>()
        if (!InstrumentLibrary.isInstalled(app, bank)) {
            // Why it is not there (a download that failed, a damaged file) stays said.
            if (_library.value !is LibraryState.Failed) bankState(bank.id, LibraryState.Missing)
            return
        }
        InstrumentLibrary.memoryShortfall(app, bank)?.let { needed ->
            AppLog.add("Banque ${bank.name} non ouverte : mémoire libre insuffisante")
            bankState(bank.id, LibraryState.Failed(bankMemoryMessage(needed)))
            return
        }
        readBank(bank)
    }

    /** « Télécharger », « Réessayer »: a bank already on the phone is only opened again (C18-rythme-50). */
    fun downloadLibrary() {
        val app = getApplication<Application>()
        val bank = InstrumentLibrary.bank(_bankId.value)
        if (bank.id in bankDownloads || bank.id in loadingBanks) return
        if (InstrumentLibrary.isInstalled(app, bank)) return showBank()
        val cancelled = java.util.concurrent.atomic.AtomicBoolean(false)
        bankDownloads[bank.id] = cancelled
        bankState(bank.id, LibraryState.Downloading(0f))
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    InstrumentLibrary.download(app, bank, { p -> bankState(bank.id, LibraryState.Downloading(p)) }) { cancelled.get() }
                }
                AppLog.add("Bibliothèque ${bank.name} téléchargée")
                bankDownloads -= bank.id
                bankState(bank.id, LibraryState.Missing)
                if (_bankId.value == bank.id) showBank() else loadTrackFonts()
            } catch (e: Exception) {
                AppLog.add("Téléchargement de ${bank.name} : ${e.message}")
                bankDownloads -= bank.id
                bankState(
                    bank.id,
                    if (cancelled.get()) LibraryState.Missing
                    else LibraryState.Failed(tr("Le téléchargement a échoué (%s). Vérifie la connexion et réessaie.", e.forUser())),
                )
            }
        }
    }

    fun cancelLibraryDownload() {
        bankDownloads[_bankId.value]?.set(true)
    }

    /** null: back to the subtractive synth. */
    fun selectInstrument(choice: InstrumentChoice?) {
        if (refusedFrozen(track)) return
        editTrack {
            it.copy(
                instrument = choice, name = choice?.let { c -> followingName(it, c.name) } ?: it.name,
                // A multizone instrument it hides would keep its room (C18-rythme-104).
                engine = if (choice != null && it.engine == InstrumentTrack.ENGINE_MULTI) InstrumentTrack.ENGINE_SYNTH else it.engine,
            )
        }
        pushInstrument()
        pushMulti()
        pushPlaits()
        releaseUnusedFonts()
        freeMulti()
        if (choice != null && NativeEngine.isAvailable && !_transport.value.playing) {
            viewModelScope.launch {
                kotlinx.coroutines.delay(30)  // let the new instrument arrive first
                previewNote(60)
            }
        }
    }

    /**
     * Puts a General MIDI drum kit on the 16 pads: each pad gets the kit's sound for its role
     * (kick, snare, hats…), hats in one choke group. One undo step.
     */
    fun loadKit(kit: Preset, whole: Boolean = false) {
        val font = soundFont
        if (font == null || _sampleTask.value is SampleTask.Busy) {
            android.widget.Toast.makeText(getApplication(), tr("Patiente un instant, un son est en cours de préparation."), android.widget.Toast.LENGTH_SHORT).show()
            return
        }
        _sampleTask.value = SampleTask.Busy(tr("Kit %s…", tr(kit.name)))
        kitBank = _bankId.value
        viewModelScope.launch {
            try {
                val pads = ArrayList<Pair<Int, PadSample>>()
                InstrumentLibrary.KIT_NOTES.forEachIndexed { pad, note ->
                    // Rendering shares the font's reference count: main thread, one note at a time.
                    val audio = font.renderNote(kit, note)
                    kotlinx.coroutines.yield()
                    if (audio.size < 480) return@forEachIndexed
                    // Some kit samples peak above full scale: bring them to -1 dBFS.
                    val peak = audio.maxOf { kotlin.math.abs(it) }
                    if (peak > 0.89f) for (i in audio.indices) audio[i] *= 0.89f / peak
                    val (sample, prepared) = withContext(Dispatchers.IO) {
                        padSamples.add(Pcm(audio, 1, OfflineExport.SAMPLE_RATE), com.pocketstudio.model.DefaultNames.kitPad(kit.name, pad))  // French, shown translated
                    }
                    padSamples.register(prepared)
                    pads += pad to sample.copy(choke = if (note == 42 || note == 46) 1 else 0)
                }
                if (whole) putKit(pads) else session.edit { p -> p.copy(drums = Slicer.apply(p.drums, pads)) }
                pushPads()
                AppLog.add("Kit ${kit.name} : ${pads.size} sons sur les pads")
                _sampleTask.value = SampleTask.Idle
                if (NativeEngine.isAvailable) NativeEngine.triggerPad(0, 0.9f)
                // From Rythme's « Kit ▾ »: said under the pads, with Annuler.
                if (whole) {
                    _done.value = tr("Fait : kit %s sur les 16 pads", tr(kit.name))
                    return@launch
                }
                android.widget.Toast.makeText(
                    getApplication(), tr("Kit « %s » sur les pads : va dans Rythme (Annuler possible).", tr(kit.name)), android.widget.Toast.LENGTH_LONG,
                ).show()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _sampleTask.value = SampleTask.Failed(tr("Le kit n'a pas pu être chargé (%s).", e.message))
                android.widget.Toast.makeText(getApplication(), tr("Le kit n'a pas pu être chargé."), android.widget.Toast.LENGTH_LONG).show()
            } finally {
                kitBank = null
                releaseUnusedFonts()
            }
        }
    }

    /** The bank whose kit is being rendered ([loadKit]): not closed under it when another track, on another bank, is shown. */
    private var kitBank: String? = null

    private val _packsOnPhone = MutableStateFlow<List<com.pocketstudio.model.PackManifest>>(emptyList())
    /** The sound packs downloaded, read again when « Kit ▾ » or a pad's sheet opens. */
    val packsOnPhone: StateFlow<List<com.pocketstudio.model.PackManifest>> = _packsOnPhone.asStateFlow()

    fun refreshPacks() {
        viewModelScope.launch {
            _packsOnPhone.value = withContext(Dispatchers.IO) {
                runCatching { com.pocketstudio.app.library.PackStore.installed(getApplication()) }.getOrDefault(emptyList())
            }
        }
    }

    /**
     * What « Kit ▾ » offers: the two kits built in (Studio, the assistant's; Classique, the first
     * one), the General MIDI kits once the instrument bank is on the phone, and each downloaded
     * pack that has drums.
     */
    fun kitChoices(packs: List<com.pocketstudio.model.PackManifest>, lib: LibraryState): List<KitChoice> = buildList {
        add(KitChoice("builtin:${Project.KIT_V3}", tr("Studio"), KitChoice.BUILT_IN))
        add(KitChoice("builtin:${Project.KIT_V1}", tr("Classique"), KitChoice.BUILT_IN))
        // Lot 2: trap and drill without a pack, the studio kit with the engine's 808 on its pad.
        add(KitChoice("kit808:trap", tr("Trap (808)"), KitChoice.BUILT_IN))
        add(KitChoice("kit808:drill", tr("Drill (808)"), KitChoice.BUILT_IN))
        // Tutorial lot 3: drum & bass without a pack (the jump up tutorial starts on it).
        add(KitChoice("kitdnb:jump_up", tr("Drum & bass"), KitChoice.BUILT_IN))
        (lib as? LibraryState.Ready)?.presets?.filter { it.bank == 128 }?.sortedBy { it.program }?.forEach { kit ->
            add(KitChoice("gm:${kit.program}", tr(kit.name), KitChoice.GM))
        }
        packs.filter(com.pocketstudio.model.PackKits::hasDrums).forEach { add(KitChoice("pack:${it.id}", it.name, KitChoice.PACK)) }
    }

    /**
     * A sound a kit put on pad [lane] (« <kit> · <that pad's name> », [com.pocketstudio.model.DefaultNames.kitPad]),
     * not one the user recorded, imported, cut or took from the library (« Kick », « Ma voix · Kick » on pad 3):
     * another kit replaces it.
     */
    private fun isKitSound(sample: com.pocketstudio.model.PadSample?, lane: Int): Boolean {
        val name = sample?.name ?: return false
        val pad = com.pocketstudio.model.DefaultNames.KIT_PADS.getOrNull(lane) ?: return false
        return name.contains(" · ") && name.substringAfterLast(" · ") == pad
    }

    /**
     * « Kit ▾ »: kit [id] (see [kitChoices]) on the 16 pads, the whole kit replaced (a built-in kit
     * keeps the user's own sounds: L26, REV-147 m14), one undo step. A kit built in is the engine's voices; the others are sounds
     * prepared first (the busy line under the pads says so).
     */
    fun chooseKit(id: String) {
        val kind = id.substringBefore(':')
        val rest = id.substringAfter(':', "")
        when (kind) {
            "builtin" -> {
                val version = rest.toIntOrNull()?.coerceIn(Project.KIT_V1, Project.KIT_V3) ?: return
                // The kit's kicks replace the studio kicks; the 808 and the rumble (the song's bass) stay.
                // L26 (REV-147 m14): an earlier kit's sounds give way; the user's own sounds stay on their pads.
                session.edit { p ->
                    p.copy(
                        kitVersion = version,
                        drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { lane, it -> if (isKitSound(it.sample, lane)) it.copy(sample = null) else it }),
                        padVoices = p.padVoices.filterValues { !it.isKick },
                    )
                }
                pushPads()
                if (NativeEngine.isAvailable) {
                    NativeEngine.setKitVersion(version)
                    pushPadVoices(project.value)
                    NativeEngine.triggerPad(0, 0.9f)
                }
                val kit = if (version >= Project.KIT_V2) tr("Studio") else tr("Classique")
                // T17-96: the pads holding the user's own sounds did not change: « les 16 pads » would be false.
                _done.value = if (project.value.drums.lanes.any { it.sample != null }) tr("Fait : kit %s. Tes sons sont restés sur leurs pads.", kit)
                else tr("Fait : kit %s sur les 16 pads", kit)
            }
            "gm" -> {
                val program = rest.toIntOrNull() ?: return
                val kit = (_library.value as? LibraryState.Ready)?.presets?.firstOrNull { it.bank == 128 && it.program == program } ?: return
                loadKit(kit, whole = true)
            }
            "pack" -> _packsOnPhone.value.firstOrNull { it.id == rest }?.let(::loadPackKit)
            "kitdnb" -> {
                session.edit { p -> com.pocketstudio.model.StudioDrums.withDnbKit(p) }
                pushPads()
                pushMixer()
                if (NativeEngine.isAvailable) {
                    NativeEngine.setKitVersion(Project.KIT_V3)
                    pushPadVoices(project.value)
                    NativeEngine.triggerPad(0, 0.9f)
                }
                _done.value = tr("Fait : kit %s sur les 16 pads", tr("Drum & bass"))
            }
            "kit808" -> {
                if (com.pocketstudio.model.StudioDrums.with808Kit(project.value, rest) == null) return
                session.edit { p -> com.pocketstudio.model.StudioDrums.with808Kit(p, rest) ?: p }
                pushPads()
                pushMixer()
                if (NativeEngine.isAvailable) {
                    NativeEngine.setKitVersion(Project.KIT_V3)
                    pushPadVoices(project.value)
                    NativeEngine.triggerPad(com.pocketstudio.model.StudioDrums.LANE_808, 0.9f)
                }
                val kitName = if (rest == "drill") tr("Drill (808)") else tr("Trap (808)")
                // A « Basse 808 » track already plays the bass: said, so two 808s are not a surprise.
                _done.value = if (project.value.tracks.any { it.engine == com.pocketstudio.model.InstrumentTrack.ENGINE_808 }) {
                    tr("Fait : kit %s sur les 16 pads. Ta piste Basse 808 joue aussi : coupe-la si tu n'en veux qu'une.", kitName)
                } else {
                    tr("Fait : kit %s sur les 16 pads", kitName)
                }
            }
        }
    }

    /** The 16 pads with [pads]' sounds (pad, sound), the others back to the kit's voices: one undo step. */
    private fun putKit(pads: List<Pair<Int, PadSample>>) {
        val byLane = pads.toMap()
        session.edit { p -> p.copy(drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l -> l.copy(sample = byLane[i]) })) }
    }

    /**
     * Socle 2 (owner: every tutorial on its style's box of sounds): the style's pack sounds on their
     * pads ([com.pocketstudio.model.tuto.TutoKit.sounds]: pad → pack id, pack name, sound), each decoded and
     * prepared, then all placed in one undo step; the other pads keep theirs, the studio voices on
     * those pads leave. [done] true once at least one came (a sound that cannot be read keeps the built-in one).
     */
    fun loadTutoKit(sounds: Map<Int, Triple<String, String, com.pocketstudio.model.PackSound>>, done: (Boolean) -> Unit) {
        // Review (MINEUR 1): one load at a time (the offer may be seen again while this one runs).
        if (tutoKitLoading) return
        tutoKitLoading = true
        viewModelScope.launch {
            try {
                val app = getApplication<Application>()
                val pads = ArrayList<Pair<Int, PadSample>>()
                // Lot 6, T2 (seat D b #31): a pad the course names by its studio voice (« Rumble », « 808 ») keeps that
                // name with the pack's sound (it was « Techno · Caisse 2 », a name no step says).
                val voices = project.value.padVoices
                for ((lane, s) in sounds) {
                    val (id, name, sound) = s
                    val kept = voices[lane]?.kind?.takeIf { it == PadVoice.RUMBLE || it == PadVoice.BASS_808 }?.let { PadVoice.NAMES[it] }
                    val file = com.pocketstudio.app.library.PackStore.file(app, id, sound)
                    val pcm = withContext(Dispatchers.IO) {
                        runCatching { tutoKitDecodeForTest?.invoke(file) ?: com.pocketstudio.app.audio.AudioDecoder.decode(app, Uri.fromFile(file)) }
                            .onFailure { AppLog.add("Tuto : son du kit illisible, ${sound.file} (${it.message})") }.getOrNull()
                    } ?: continue
                    val prepared = runCatching { withContext(Dispatchers.IO) { padSamples.add(pcm.withoutTail(), kept ?: tutoPadName(name, lane)) } }
                        .onFailure { AppLog.add("Tuto : son du kit non préparé, ${sound.file} (${it.message})") }.getOrNull() ?: continue
                    padSamples.register(prepared.second)
                    pads += lane to prepared.first.copy(choke = if (lane == 5 || lane == 6) 1 else 0)
                }
                // Tour 9, CYMBALE-RIDE D2: a course with a ride whose pack has none gets the assistant's shaped ride (the
                // kit's cymbal a fifth up, short and softer), not the kit's long cymbal heard as a second open hat.
                if (pads.isNotEmpty()) {
                    try {
                        tutoShapedRide(sounds, voices, pads.map { it.first }.toSet())?.let { pads += it }
                    } catch (e: kotlinx.coroutines.CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        AppLog.add("Tuto : ride du kit non rendue (${e.message})")
                    }
                }
                if (pads.isEmpty()) {
                    done(false)
                    return@launch
                }
                val byLane = pads.toMap()
                session.edit { p ->
                    p.copy(
                        drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l -> byLane[i]?.let { l.copy(sample = it) } ?: l }),
                        padVoices = p.padVoices - byLane.keys,
                    )
                }
                pushPads()
                if (NativeEngine.isAvailable) pushPadVoices(project.value)
                AppLog.add("Tuto : kit du style, ${pads.size} sons sur les pads")
                done(true)
            } finally {
                tutoKitLoading = false
            }
        }
    }

    private var tutoKitLoading = false

    /**
     * The Cymbal pad of the tutorial's kit when its course plays a ride and no pack sound came for it: the kit's
     * cymbal rendered and shaped as the assistant's songs have it ([com.pocketstudio.model.StarterWizard.kitShaped]), named as the tutorial
     * names its pads. Null: a pack ride was placed, the course has no ride line, or the pad is a studio voice.
     */
    private suspend fun tutoShapedRide(
        sounds: Map<Int, Triple<String, String, com.pocketstudio.model.PackSound>>,
        voices: Map<Int, PadVoice>,
        placed: Set<Int>,
    ): Pair<Int, PadSample>? {
        val lane = com.pocketstudio.model.StarterWizard.Role.Ride.lane
        if (lane in placed || lane in voices) return null
        val name = sounds.values.firstOrNull()?.second ?: return null
        val style = com.pocketstudio.model.StarterWizard.STYLES.firstOrNull { it.name == name } ?: return null
        val target = com.pocketstudio.model.tuto.TutoTarget.of(style.id) ?: return null
        if (target.style.lines.none { it.role == com.pocketstudio.model.StarterWizard.Role.Ride && it.voice == null }) return null
        val pcm = tutoRideRenderForTest?.invoke() ?: renderKitCymbal(lane) ?: return null
        val prepared = runCatching { withContext(Dispatchers.IO) { padSamples.add(pcm.withoutTail(), tutoPadName(name, lane)) } }
            .onFailure { AppLog.add("Tuto : ride du kit non préparée (${it.message})") }.getOrNull() ?: return null
        padSamples.register(prepared.second)
        val shaped = com.pocketstudio.model.StarterWizard.kitShaped(com.pocketstudio.model.StarterWizard.Role.Ride, prepared.first)
        return lane to shaped.copy(name = prepared.first.name)
    }

    /** Kit voice [voice] as the assistant renders it (kit v3, one hit at 120 BPM), null without the engine. */
    private suspend fun renderKitCymbal(voice: Int): com.pocketstudio.app.audio.Pcm? {
        if (!NativeEngine.isAvailable) return null
        val job = finishOrRelease(Dispatchers.Default, OfflineExport::close) { OfflineExport(preview = true) } ?: return null
        val data = try {
            NativeEngine.captureInto(job) {
                NativeEngine.setKitVersion(com.pocketstudio.model.Project.KIT_V3)
                NativeEngine.setTempo(120.0)
                NativeEngine.setPatternSteps(16)
                NativeEngine.setDrumHit(voice, 0, 1f)
            }
            withContext(Dispatchers.Default) { job.renderToArray(OfflineExport.SAMPLE_RATE * 3L / 2, 0) }
        } finally {
            withContext(NonCancellable + Dispatchers.Main) { job.close() }
        }
        if (data.isEmpty()) return null
        return com.pocketstudio.app.audio.Pcm(com.pocketstudio.app.library.SoundLibraryViewModel.trimSilence(data), 2, OfflineExport.SAMPLE_RATE)
    }

    /** A pack sound's decoding on the bench (Robolectric has no FLAC decoder). */
    @androidx.annotation.VisibleForTesting
    internal var tutoKitDecodeForTest: ((java.io.File) -> com.pocketstudio.app.audio.Pcm)? = null

    /** The kit's cymbal rendered on the bench (Robolectric has no engine). */
    @androidx.annotation.VisibleForTesting
    internal var tutoRideRenderForTest: (() -> com.pocketstudio.app.audio.Pcm)? = null

    /** A downloaded pack as a kit ([com.pocketstudio.model.PackKits]): each pad's sound decoded, then all placed at once. */
    private fun loadPackKit(m: com.pocketstudio.model.PackManifest) {
        if (_sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording) {
            _notice.value = tr("Patiente un instant, un son est en cours de préparation.")
            return
        }
        _sampleTask.value = SampleTask.Busy(tr("Kit %s…", m.name))
        viewModelScope.launch {
            try {
                val app = getApplication<Application>()
                val pads = ArrayList<Pair<Int, PadSample>>()
                for ((lane, sound) in com.pocketstudio.model.PackKits.sounds(m)) {
                    val pcm = withContext(Dispatchers.IO) {
                        runCatching { com.pocketstudio.app.audio.AudioDecoder.decode(app, Uri.fromFile(com.pocketstudio.app.library.PackStore.file(app, m.id, sound))) }.getOrNull()
                    } ?: continue
                    val (sample, prepared) = withContext(Dispatchers.IO) { padSamples.add(pcm.withoutTail(), com.pocketstudio.model.DefaultNames.kitPad(m.name, lane)) }
                    padSamples.register(prepared)
                    // The two hats cut each other, as on a drum machine.
                    pads += lane to sample.copy(choke = if (lane == 5 || lane == 6) 1 else 0)
                }
                if (pads.isEmpty()) {
                    _sampleTask.value = SampleTask.Failed(tr("Ce pack n'a pas pu être lu."))
                    return@launch
                }
                putKit(pads)
                pushPads()
                AppLog.add("Kit du pack ${m.id} : ${pads.size} sons sur les pads")
                _sampleTask.value = SampleTask.Idle
                if (NativeEngine.isAvailable) NativeEngine.triggerPad(0, 0.9f)
                _done.value = tr("Fait : kit %s sur les 16 pads", m.name)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _sampleTask.value = SampleTask.Failed(tr("Le kit n'a pas pu être chargé (%s).", e.message))
            }
        }
    }

    // --- Piano roll ------------------------------------------------------------------------

    /** The engine plays the clip as performed: arpeggios and strums expanded here. */
    private fun pushNotes(clip: NoteClip, id: Int = track) {
        if (!NativeEngine.isAvailable || waitsFor(LiveSlots.INST + id)) return
        pushNotesNow(clip, id)
    }

    /** [clip] to track [id] in the engine, whatever scene is shown. */
    private fun pushNotesNow(clip: NoteClip, id: Int) {
        if (!NativeEngine.isAvailable) return
        val played = clip.performance.expand(clip)
        NativeEngine.setSynthSteps(clip.steps, id)
        played.forEachIndexed { i, n -> NativeEngine.setSynthNote(i, n.start, n.length, n.pitch, n.velocity, id) }
        NativeEngine.setSynthNoteCount(played.size, id)
        followRoots(id)
    }

    // --- Harmony (scale lock, chords, progressions, arpeggio, strum) -------------------------

    /** The empty 303's root before the keys tried in a row, the one the last of them gave it, and that key. */
    private var keyTried: Triple<Int, Int, Harmony>? = null

    fun setHarmony(harmony: Harmony) {
        // C18-rythme-385: each key counts from the root the first one found (the nearest of the nearest climbs octaves).
        // BenStudio Test v36, SONS-21: the Acid line's root (« base ») follows the song's key, the nearest one to where it was.
        // PAD-HARMONIE-V38, HARMONIE-303: only while the 303 is still empty; a written line is never moved behind my back.
        session.edit { p ->
            val written = p.acid.steps.any { it.gate } || p.scenes.any { s -> s.acid.steps.any { it.gate } }
            val acid = if (harmony.scale == Scale.Off || written) p.acid else {
                val from = keyTried?.takeIf { (_, last, key) -> last == p.acid.root && key == p.harmony }?.first ?: p.acid.root
                val shift = Math.floorMod(harmony.root - from, 12).let { if (it > 6) it - 12 else it }
                val root = (from + shift).let { if (it < 24) it + 12 else if (it > 60) it - 12 else it }
                keyTried = Triple(from, root, harmony)
                p.acid.copy(root = root)
            }
            p.copy(harmony = harmony, acid = acid)
        }
        if (NativeEngine.isAvailable) NativeEngine.setAcidRoot(project.value.acid.root)
    }

    /** A whole chord of the current scale on [pitch], in one tap. */
    fun addChord(start: Int, length: Int, pitch: Int) {
        val chord = project.value.harmony.chord(pitch)
        editNotes { clip -> chord.fold(clip) { c, p -> c.add(Note(start, length, p)) } }
        if (NativeEngine.isAvailable && !_transport.value.playing) chord.forEach(::previewNote)
    }

    /** Played as its notes are written: the arpeggio of « Arpège » goes with the notes it was made for. */
    private fun NoteClip.asWritten(): NoteClip = copy(performance = performance.copy(arp = ArpMode.Off))

    fun applyProgression(progression: Progression) {
        val h = project.value.harmony
        editNotes { it.withProgression(progression, h).asWritten() }
        AppLog.add("Progression ${progression.label}")
    }

    /** The progression's roots as a bass line (eighth notes, in the bass) on the selected track. */
    fun applyBassLine(progression: Progression) {
        val h = project.value.harmony
        editNotes { it.withBassLine(progression.degrees, h).asWritten() }
        AppLog.add("Ligne de basse ${progression.label}")
    }

    /** The progression's chords an octave up, played one note at a time by the arpeggiator. */
    fun applyArpeggio(progression: Progression) {
        val h = project.value.harmony
        editNotes {
            it.copy(performance = it.performance.copy(arp = ArpMode.UpDown, arpRate = NoteClip.TICKS_PER_STEP))
                .withChords(progression.degrees, h, octaveRoot = 72, velocity = 0.7f)
        }
        AppLog.add("Arpège ${progression.label}")
    }

    fun setPerformance(performance: Performance) = editNotes("perf") { it.copy(performance = performance).sanitized() }

    /** Keyboard in chord mode: the chord of the scale on the key. */
    fun synthChordOn(pitch: Int) {
        val chord = project.value.harmony.chord(pitch)
        keysDown.pressChord(pitch, chord)
        chord.forEach { synthNoteOn(it) }
    }

    fun synthChordOff(pitch: Int) = (keysDown.releaseChord(pitch) ?: project.value.harmony.chord(pitch)).forEach { synthNoteOff(it) }

    // --- Audio to notes (Basic Pitch): a recording becomes the piano roll's notes --------------

    private val _transcription = MutableStateFlow<SampleTask>(SampleTask.Idle)
    /** Busy / Recording / Failed while turning audio into notes; Idle otherwise. */
    val transcription: StateFlow<SampleTask> = _transcription.asStateFlow()
    private var noteRecorder: MicRecorder? = null

    /** The bundled model, copied out of the APK once and checked before every use. */
    private fun pitchModel(): File {
        val app = getApplication<Application>()
        val file = File(app.filesDir, "basic-pitch.onnx")
        fun ok() = file.exists() && sha256(file) == BasicPitch.MODEL_SHA256
        if (!ok()) {
            // Copied beside it, then renamed: a copy cut short never passes for the model.
            val tmp = File(file.path + ".tmp")
            app.assets.open(BasicPitch.MODEL_ASSET).use { input -> tmp.outputStream().use { input.copyTo(it) } }
            if (!tmp.renameTo(file)) tmp.delete()
            check(ok()) { "modèle de notes abîmé" }
        }
        return file
    }

    private fun sha256(file: File): String {
        val digest = java.security.MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buf = ByteArray(64 * 1024)
            while (true) {
                val n = input.read(buf)
                if (n < 0) break
                digest.update(buf, 0, n)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    /** An audio file (a hummed tune, a melody played on a guitar…) to piano-roll notes. */
    fun transcribeFile(uri: Uri) {
        // C18-rythme-49: said before the listening, never after it.
        if (refusedFrozen(track, tr("Piste gelée : « Dégeler » pour modifier ses notes."))) return
        transcribeJob(tr("Lecture du fichier…")) {
            try {
                AudioDecoder.decode(getApplication(), uri)
            } catch (e: AudioDecoder.TooLongException) {
                throw UserMessage(tr("Ce fichier est trop long : choisis un passage plus court."))
            }
        }
    }

    /** Sing, whistle or play near the phone; [stopNoteRecording] ends it (30 s at most). */
    fun recordNotes() {
        if (transcribing?.isActive == true || refusedFrozen(track, tr("Piste gelée : « Dégeler » pour modifier ses notes."))) return
        val rec = MicRecorder().also { noteRecorder = it }
        _transcription.value = SampleTask.Recording(0f, 0f)
        transcribeJob(null) {
            val pcm = rec.record { sec -> _transcription.value = SampleTask.Recording(sec, rec.level) }
            noteRecorder = null
            if (pcm.frames < 4800 || PadSamples.isSilent(pcm)) throw UserMessage(tr("Rien n'a été entendu : rapproche-toi du micro et réessaie."))
            pcm
        }
    }

    fun stopNoteRecording() {
        noteRecorder?.stop()
    }

    fun dismissTranscription() {
        if (_transcription.value is SampleTask.Failed) _transcription.value = SampleTask.Idle
    }

    private var transcribing: kotlinx.coroutines.Job? = null

    private fun transcribeJob(busy: String?, read: suspend () -> Pcm) {
        if (transcribing?.isActive == true && busy != null) return  // one at a time
        if (busy != null) _transcription.value = SampleTask.Busy(busy)
        transcribing = viewModelScope.launch {
            try {
                val heard = withContext(Dispatchers.Default) {
                    val pcm = read()
                    _transcription.value = SampleTask.Busy(tr("Écoute des notes…"))
                    val mono = FloatArray(pcm.frames) { f ->
                        var v = 0f
                        for (c in 0 until pcm.channels) v += pcm.data[f * pcm.channels + c]
                        v / pcm.channels
                    }
                    BasicPitch.transcribe(pitchModel(), mono, pcm.sampleRate).map { HeardNote(it.start, it.end, it.pitch, it.amplitude) }
                }
                if (heard.isEmpty()) throw UserMessage(tr("Aucune note reconnue : essaie une mélodie plus nette, une note à la fois."))
                AppLog.add("Audio vers notes : ${heard.size} notes")
                editNotes { Transcription.toClip(heard, project.value.tempoBpm, base = it) }
                _transcription.value = SampleTask.Idle
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                noteRecorder = null
                AppLog.add("Audio vers notes : échec (${e.message})")
                _transcription.value = SampleTask.Failed(if (e is UserMessage) e.message!! else tr("Ça n'a pas marché : %s", e.message ?: e.javaClass.simpleName))
            }
        }
    }

    private fun editNotes(key: String? = null, transform: (NoteClip) -> NoteClip) {
        val id = track
        // Phase 37: a frozen track plays its audio in the song; its notes wait for « Dégeler ».
        if (com.pocketstudio.model.Freeze.isFrozen(project.value, id)) {
            _notice.value = tr("Piste gelée : « Dégeler » pour modifier ses notes.")
            return
        }
        editTrackNotes(key, id, transform)
    }

    /**
     * Track [id]'s notes [transform]ed (one undo step); the assistant's Sub and Basse 2 that double it
     * follow ([com.pocketstudio.model.LinkedNotes]), in the engine too.
     */
    private fun editTrackNotes(key: String?, id: Int, transform: (NoteClip) -> NoteClip) {
        session.edit(key) { p ->
            if (p.instrumentTracks.none { it.id == id }) p
            else com.pocketstudio.model.LinkedNotes.sync(p, p.withTrack(p.track(id).let { it.copy(notes = transform(it.notes)) }.sanitized()), id)
        }
        // followRoots here too: notes of a part not heard now are not sent, yet they may move the root every part plays.
        (listOf(id) + com.pocketstudio.model.LinkedNotes.followers(project.value, id).map { it.id }).forEach {
            pushNotes(project.value.track(it).notes, it)
            followRoots(it)
        }
    }

    /**
     * After a take (quiet edits since [before]): the Sub and Basse 2 doubling a track it wrote in
     * follow its new notes, in the same undo step; heard at once where their scene plays.
     */
    private fun followTakeNotes(before: Project) {
        val led = project.value.instrumentTracks.map { it.id }.filter { com.pocketstudio.model.LinkedNotes.followers(before, it).isNotEmpty() }
        if (led.isEmpty()) return
        val now = project.value
        session.editQuietly { p -> led.fold(p) { acc, id -> com.pocketstudio.model.LinkedNotes.sync(before, acc, id) } }
        if (project.value === now) return
        val scenes = takeNotes.keys.map { it.first }.toSet() + project.value.scene
        for (id in led) for (f in com.pocketstudio.model.LinkedNotes.followers(before, id)) for (scene in scenes) {
            if (scene in project.value.allScenes.indices && playsNow(LiveSlots.INST + f.id, scene)) pushNotesNow(project.value.sceneView(scene).track(f.id).notes, f.id)
        }
    }

    /** A whole-clip edit from the piano roll's selection tools. */
    fun replaceNoteClip(clip: NoteClip, key: String?) = editNotes(key) { clip.sanitized() }

    fun addNote(note: Note) {
        editNotes { it.add(note) }
        if (NativeEngine.isAvailable && !_transport.value.playing) previewNote(note.pitch)
    }

    fun removeNote(note: Note) = editNotes { it.remove(note) }

    /** A note dragged elsewhere forgets where it was played (« Comme joué » would pull it back). */
    fun changeNote(old: Note, new: Note) = editNotes { it.replace(old, if (new.start != old.start) new.copy(played = null) else new) }

    fun quantizeNotes(gridTicks: Int, strength: Float) = editNotes { it.quantized(gridTicks, strength) }

    /** « Comme joué » in the piano roll: every note put in time back where it was played (one undo step). */
    fun notesAsPlayed() = editNotes { it.asPlayed { true } }

    fun setNoteClipSteps(steps: Int) {
        editNotes { it.withSteps(steps) }
        sendSongPlaces()
    }

    fun clearNotes() {
        val id = track
        val before = project.value.track(id).notes.notes.size
        editNotes { it.cleared() }
        // T17-39: how many went, with « Annuler » (nothing to say over an empty clip or a frozen track).
        val gone = before - project.value.track(id).notes.notes.size
        if (gone > 0) saidDone(tr("Notes effacées : %d", gone))
    }

    /** Empties track [id]'s notes in the scene shown (one undo step), whichever track is open. */
    fun clearTrackNotes(id: Int) {
        if (project.value.instrumentTracks.none { it.id == id }) return
        editTrackNotes(null, id) { it.cleared() }
    }

    /** A short note so the user hears what they placed. */
    private fun previewNote(pitch: Int) {
        val id = track
        NativeEngine.synthNoteOn(pitch, 0.8f, id)
        viewModelScope.launch {
            kotlinx.coroutines.delay(250)
            if (NativeEngine.isAvailable) NativeEngine.synthNoteOff(pitch, id)
        }
    }

    // --- Pad samples (import, microphone) --------------------------------------------------

    private var stretchJob: kotlinx.coroutines.Job? = null

    /** Gives every pad its sound; tempo-fitted pads get their stretched copy as soon as it is ready. */
    private fun pushPads(p: Project = project.value) {
        if (NativeEngine.isAvailable) p.drums.lanes.forEachIndexed { i, l -> NativeEngine.setPadPan(i, l.pan) }
        val pads = p.drums.lanes.map { it.sample }
        padSamples.pushPads(pads, p.tempoBpm)
        val missing = padSamples.missingStretches(pads, p.tempoBpm)
        if (missing.isEmpty()) return
        stretchJob?.cancel()
        stretchJob = viewModelScope.launch {
            kotlinx.coroutines.delay(250)  // tempo and slider drags settle first
            val bpm = p.tempoBpm
            for (s in missing) {
                val source = padSamples.sourceOf(s) ?: continue
                val key = padSamples.keyOf(s, bpm)
                // A copy made while the tempo moved again is freed, never lost on the way.
                val copy = finishOrRelease(Dispatchers.Default, NativeSample::close) { padSamples.computeStretch(source, s, bpm) }
                if (copy == null) AppLog.add("Calage au tempo impossible pour « ${s.name} » (son trop court)")
                padSamples.registerStretch(key, copy)
                if (!isActive) break
            }
            if (project.value.tempoBpm == bpm) padSamples.pushPads(project.value.drums.lanes.map { it.sample }, bpm)
        }
    }

    val padSamples = PadSamples(File(store.folder(projectId), "samples"))
    val sampleInfo: StateFlow<Map<String, SampleInfo>> = padSamples.info
    private val _sampleTask = MutableStateFlow<SampleTask>(SampleTask.Idle)
    val sampleTask: StateFlow<SampleTask> = _sampleTask.asStateFlow()
    private var recorder: MicRecorder? = null

    /** The project's sounds being read after it opened (an export waits for it). */
    private var samplesLoad: kotlinx.coroutines.Job? = null

    private fun loadPadSamples() {
        val files = project.value.sampleFiles
        // « Prise précédente »: kept on disk, not loaded.
        // The pads of the song versions kept aside too (« Ramener » loads them).
        val previousTakes = project.value.previousTakeFiles + project.value.versionSampleFiles
        // After a failed load the folder may still hold the user's sounds: never clean it then, nor
        // while a take is being written (its sound file would look unused).
        val cleanUp = _notice.value == null && TakeVault.app.busy.value <= 0
        val folder = store.folder(projectId)
        val openedId = projectId
        samplesLoad = viewModelScope.launch {
            // Sounds read while the project closes are freed, not lost on the way.
            val prepared = finishOrRelease(Dispatchers.IO, { list: List<PadSamples.Prepared> -> list.forEach { it.native.close() } }) {
                // Takes waiting to be put on their track keep their sound.
                // C18-fichiers-01: so do the sounds of « la version d'avant la séance », offered in the list.
                val opening = runCatching { store.loadOpening(openedId)?.everySoundFile() }.getOrNull().orEmpty()
                padSamples.loadAll(files, cleanUp, keep = previousTakes + opening + runCatching { PendingTakes.files(folder) }.getOrElse { emptySet() })
            }.orEmpty()
            prepared.forEach(padSamples::register)
            sayLostSounds(files - prepared.map { it.file }.toSet())
            pushPads()
            pushLive()
            pushAudio()
            pushEverySampled()
            // A song the assistant just made: its live pads are prepared now that its sounds are in.
            if (project.value.livePadsPending) fillLivePads()
        }
    }

    /** C18-fichiers-01: a copy of the version before the session that opens without some of its sounds says so. */
    private fun sayLostSounds(lost: Set<String>) {
        if (lost.isEmpty() || !com.pocketstudio.model.ProjectCatalog.isBeforeSession(project.value.name)) return
        _notice.value = tr("Sons introuvables sur le téléphone dans cette version d'avant : %d. Elle joue sans eux.", lost.size)
    }

    /** The live pads being prepared from the song ([fillLivePads]). */
    private var liveFill: kotlinx.coroutines.Job? = null

    /**
     * A song the assistant made ([Project.livePadsPending]): each track's loop of the scene where it
     * plays fullest, the riser's impact and the whole scene go onto the free live pads
     * ([com.pocketstudio.model.LivePadPlan]), rendered offline from the song as written, one by one
     * on a private engine (as « Rééchantillonner » records the song). One quiet change at the end, put in every
     * undo and redo step (an « Annuler » never meets it nor takes the pads off); pads already set stay. Interrupted (the
     * project closed), it starts over next time; failed, the pads stay empty and it is not tried again.
     */
    private fun fillLivePads() {
        if (!NativeEngine.isAvailable || liveFill?.isActive == true) return
        liveFill = viewModelScope.launch {
            // Banks and multizone instruments still opening: waited for (else their track renders
            // silent, or its synth stand-in).
            awaitSoundsLoaded()
            // The song as it is once the sounds are in (edits made while waiting included).
            val p = project.value
            val plan = com.pocketstudio.model.LivePadPlan.of(p)
            val made = ArrayList<LiveClip>()
            try {
                for (spec in plan) {
                    val view = p.stemView(spec.key, spec.scene)
                    val frames = OfflineExport.framesFor(spec.bars, p.tempoBpm, p.beatsPerBar)
                    val tail = if (spec.oneShot) OfflineExport.SAMPLE_RATE * 2L else OfflineExport.SAMPLE_RATE / 2L
                    // A private engine costs tens of milliseconds to build: off the main thread.
                    val job = finishOrRelease(Dispatchers.IO, OfflineExport::close) { OfflineExport() }!!
                    val data = try {
                        NativeEngine.captureInto(job) {
                            syncEngine(view)
                            NativeEngine.setMetronome(false)
                            // The view has no target (stemView); said again here: the pad is
                            // brought to the song's loudness once, live, in the master chain.
                            NativeEngine.setLoudnessTarget(null)
                        }
                        withContext(Dispatchers.Default) { job.renderToArray(frames, tail) }
                    } finally {
                        // Native instruments share reference counts: freed on the main thread only.
                        withContext(NonCancellable + Dispatchers.Main) { job.close() }
                    }
                    if (data.isEmpty()) continue
                    val audio = withContext(Dispatchers.Default) {
                        if (spec.oneShot) com.pocketstudio.app.library.SoundLibraryViewModel.trimSilence(data)
                        else com.pocketstudio.app.library.SoundLibraryViewModel.loopOf(data, frames)
                    }
                    // A track the scene leaves silent (a riser held shut): no pad for it.
                    if (audio.none { kotlin.math.abs(it) > SILENT }) continue
                    val (sample, prepared) = withContext(Dispatchers.IO) { padSamples.add(Pcm(audio, 2, OfflineExport.SAMPLE_RATE), spec.name) }
                    padSamples.register(prepared)
                    made += LiveClip(sample.file, sample.name, (spec.bars * p.beatsPerBar).coerceAtMost(LivePads.MAX_BEATS), spec.oneShot, bpm = if (spec.oneShot) 0.0 else p.tempoBpm)
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                AppLog.add("Pads live du morceau : échec (${e.message ?: e.javaClass.simpleName})")
            } catch (e: OutOfMemoryError) {
                AppLog.add("Pads live du morceau : mémoire insuffisante")
            }
            // In every undo and redo step too: an « Annuler » of an edit made while they were rendered keeps
            // the pads (else they came off, and were rendered again at the next opening).
            session.editEverywhere { q ->
                var live = q.live
                var next = 0
                for (clip in made) {
                    while (next < LivePads.MAX && live.clips.getOrNull(next) != null) next++
                    if (next >= LivePads.MAX) break
                    live = live.with(next, clip.sanitized())
                    next++
                }
                q.copy(live = live, livePadsPending = false)
            }
            pushLive()
            AppLog.add("Pads live du morceau : ${made.size} sons préparés")
        }
    }

    /** Decodes an audio file from the phone and puts it on the selected pad. */
    fun importSample(uri: Uri) = sampleJob(tr("Lecture du fichier…")) {
        val app = getApplication<Application>()
        val name = PadSamples.nameFrom(displayName(app, uri))
        val pcm = try {
            AudioDecoder.decode(app, uri)
        } catch (e: AudioDecoder.TooLongException) {
            throw UserMessage(tr("Ce fichier est trop long : choisis un son plus court."))
        } catch (e: Exception) {
            throw UserMessage(tr("Ce fichier n'a pas pu être lu (%s).", e.message ?: tr("format inconnu")))
        }
        AppLog.add("Import « $name » : ${pcm.channels} canal(aux), ${pcm.sampleRate} Hz, ${"%.1f".format(pcm.seconds)} s")
        padSamples.add(pcm, name)
    }

    /**
     * Resampling: renders [bars] bars of the whole song (as heard, metronome off) and puts the
     * result on the selected pad, like recording the master output.
     */
    fun resampleSong(bars: Int) {
        if (!NativeEngine.isAvailable || _sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording) return
        val p = project.value
        val frames = OfflineExport.framesFor(bars, p.tempoBpm, p.beatsPerBar)
        if (frames > AudioDecoder.MAX_SECONDS * OfflineExport.SAMPLE_RATE) {
            _sampleTask.value = SampleTask.Failed(tr("Trop long à ce tempo : choisis moins de mesures."))
            return
        }
        val busy = tr("Enregistrement du morceau…")
        resampleCancelled = false
        sampleJob(busy, cancellable = true) {
            // A private engine costs tens of milliseconds to build: here, off the main thread (this
            // work runs on IO); described on the main thread, like every other command.
            val job = finishOrRelease(Dispatchers.IO, OfflineExport::close) { OfflineExport() }!!
            val data = try {
                withContext(Dispatchers.Main) {
                    NativeEngine.captureInto(job) {
                        syncEngine()
                        NativeEngine.setMetronome(false)
                    }
                    resampling = job
                }
                kotlinx.coroutines.coroutineScope {
                    val poll = launch {
                        while (!resampleCancelled) {
                            _sampleTask.value = SampleTask.Busy("$busy ${com.pocketstudio.model.i18n.percent((job.progress * 100).roundToInt())}", cancellable = true)
                            kotlinx.coroutines.delay(100)
                        }
                    }
                    try {
                        job.renderToArray(frames, 0)
                    } finally {
                        poll.cancel()
                    }
                }
            } finally {
                // Native instruments share reference counts: free them on the main thread only.
                withContext(kotlinx.coroutines.NonCancellable + Dispatchers.Main) {
                    resampling = null
                    job.close()
                }
            }
            if (resampleCancelled) throw kotlinx.coroutines.CancellationException("annulé")
            if (data.isEmpty()) throw UserMessage(tr("Le rendu a été interrompu."))
            AppLog.add("Rééchantillonnage : $bars mesures à ${p.tempoBpm.toInt()} BPM")
            padSamples.add(Pcm(data, 2, OfflineExport.SAMPLE_RATE), if (bars > 1) "Morceau $bars mesures" else "Morceau 1 mesure")  // shown translated (DefaultNames)
        }
    }

    /** The song being recorded onto the pad ([resampleSong]), its engine and whether it was stopped. */
    private var resampleJob: kotlinx.coroutines.Job? = null
    private var resampling: OfflineExport? = null
    @Volatile private var resampleCancelled = false

    /** « Annuler » while the song is recorded onto the pad: nothing is written. */
    fun cancelResample() {
        if (resampleJob?.isActive != true) return
        resampleCancelled = true
        resampling?.cancel()
        resampleJob?.cancel()
        _sampleTask.value = SampleTask.Idle
    }

    /**
     * A sample pack: the audio files of a folder (by name) go onto the pads from the selected
     * one on, one undo step. Files that cannot be read are skipped.
     */
    fun importFolder(tree: Uri) = importPack(tr("Lecture du dossier…"), tr("Aucun son dans ce dossier (MP3, WAV, FLAC, M4A, OGG).")) { app, max ->
        audioFilesIn(app, tree).take(max)
    }

    /** A sample pack as a .zip: its audio files (any folder inside) go onto the pads in name order. */
    fun importZip(zip: Uri) = importPack(tr("Ouverture du pack…"), tr("Aucun son dans ce .zip (MP3, WAV, FLAC, M4A, OGG).")) { app, max ->
        val dir = File(app.cacheDir, "zip-pack")
        val stream = app.contentResolver.openInputStream(zip) ?: throw UserMessage(tr("Le .zip n'a pas pu être ouvert."))
        try {
            stream.use { ZipPack.extractAudio(it, dir, max, AUDIO_EXTENSIONS) }.map { (file, name) -> Uri.fromFile(file) to name }
        } catch (e: ZipPack.TooBigException) {
            throw UserMessage(tr("Ce pack est trop gros (plus de 256 Mo de sons)."))
        } catch (e: java.util.zip.ZipException) {
            throw UserMessage(tr("Ce fichier n'est pas un .zip lisible."))
        }
    }

    /**
     * Sounds of a pack go onto the pads from the selected one on, one undo step. Files that cannot
     * be read are skipped.
     */
    private fun importPack(busy: String, empty: String, list: (Application, Int) -> List<Pair<Uri, String>>) {
        if (_sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording) return
        val first = _transport.value.selectedPad
        val app = getApplication<Application>()
        _sampleTask.value = SampleTask.Busy(busy)
        viewModelScope.launch {
            try {
                val files = withContext(Dispatchers.IO) { list(app, DrumPattern.PAD_COUNT - first) }
                if (files.isEmpty()) throw UserMessage(empty)
                val added = ArrayList<Pair<Int, PadSample>>()
                files.forEachIndexed { i, (uri, name) ->
                    _sampleTask.value = SampleTask.Busy(tr("Import %1\$d/%2\$d : %3\$s", i + 1, files.size, name))
                    val result = withContext(Dispatchers.IO) {
                        runCatching { padSamples.add(AudioDecoder.decode(app, uri), PadSamples.nameFrom(name)) }.getOrNull()
                    }
                    if (result != null) {
                        padSamples.register(result.second)
                        added += (first + i) to result.first
                    }
                }
                session.edit { p -> p.copy(drums = Slicer.apply(p.drums, added)) }
                pushPads()
                AppLog.add("Pack : ${added.size}/${files.size} sons sur les pads ${first + 1}…")
                _sampleTask.value = if (added.size == files.size) SampleTask.Idle
                else SampleTask.Failed(tr("%d fichier(s) illisible(s) ignoré(s).", files.size - added.size))
            } catch (e: UserMessage) {
                _sampleTask.value = SampleTask.Failed(e.message!!)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _sampleTask.value = SampleTask.Failed(tr("Le pack n'a pas pu être lu (%s).", e.message))
            } finally {
                withContext(kotlinx.coroutines.NonCancellable + Dispatchers.IO) { File(app.cacheDir, "zip-pack").deleteRecursively() }
            }
        }
    }

    private fun audioFilesIn(app: Application, tree: Uri): List<Pair<Uri, String>> {
        val children = android.provider.DocumentsContract.buildChildDocumentsUriUsingTree(
            tree, android.provider.DocumentsContract.getTreeDocumentId(tree),
        )
        val cols = arrayOf(
            android.provider.DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            android.provider.DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            android.provider.DocumentsContract.Document.COLUMN_MIME_TYPE,
        )
        val out = ArrayList<Pair<Uri, String>>()
        app.contentResolver.query(children, cols, null, null, null)?.use { c ->
            while (c.moveToNext()) {
                val name = c.getString(1) ?: continue
                val mime = c.getString(2) ?: ""
                val audio = mime.startsWith("audio/") || name.substringAfterLast('.').lowercase() in AUDIO_EXTENSIONS
                if (audio) out += android.provider.DocumentsContract.buildDocumentUriUsingTree(tree, c.getString(0)) to name
            }
        }
        return out.sortedBy { it.second.lowercase() }
    }

    /** Records the microphone until [stopRecording] (or 30 s) and puts it on the selected pad. */
    fun startRecording() {
        if (_sampleTask.value != SampleTask.Idle && _sampleTask.value !is SampleTask.Failed) return
        val rec = MicRecorder().also { recorder = it }
        _sampleTask.value = SampleTask.Recording(0f, 0f)
        sampleJob(null) {
            val pcm = rec.record { sec -> _sampleTask.value = SampleTask.Recording(sec, rec.level) }
            recorder = null
            if (pcm.frames < 480 || PadSamples.isSilent(pcm)) throw UserMessage(tr("Rien n'a été entendu : rapproche-toi du micro et réessaie."))
            AppLog.add("Enregistrement micro : ${"%.1f".format(pcm.seconds)} s")
            padSamples.add(pcm.withoutTail(), "Micro ${java.time.LocalTime.now().withNano(0)}")  // French, shown translated (DefaultNames)
        }
    }

    /** Lot 4a: records the microphone until [stopRecording] (or 30 s) onto live pad [pad], its loop length fitted to the tempo. */
    fun startLiveRecording(pad: Int) {
        if (pad !in 0 until LivePads.MAX) return
        if (_sampleTask.value != SampleTask.Idle && _sampleTask.value !is SampleTask.Failed) return
        val rec = MicRecorder().also { recorder = it }
        _sampleTask.value = SampleTask.Recording(0f, 0f)
        AppLog.add("Pad live ${pad + 1} : enregistrement micro")
        sampleJob(null, live = pad) {
            val pcm = rec.record { sec -> _sampleTask.value = SampleTask.Recording(sec, rec.level) }
            recorder = null
            if (pcm.frames < 480 || PadSamples.isSilent(pcm)) throw UserMessage(tr("Rien n'a été entendu : rapproche-toi du micro et réessaie."))
            padSamples.add(pcm.withoutTail(), "Micro ${java.time.LocalTime.now().withNano(0)}")  // French, shown translated (DefaultNames)
        }
    }

    fun stopRecording() {
        recorder?.stop()
    }

    /** Back to the kit's own sound for the selected pad (undo brings the sample back). */
    fun removeSample() {
        val lane = _transport.value.selectedPad
        session.edit { p -> p.copy(drums = p.drums.withSample(lane, null)) }
        pushPads()
    }

    /** Changes the selected pad's sound settings; the same [key] in a quick burst is one undo step. */
    fun editPadSample(key: String?, transform: (PadSample) -> PadSample) = editPadSampleOf(_transport.value.selectedPad, key, transform)

    /** As [editPadSample], for pad [lane]. */
    fun editPadSampleOf(lane: Int, key: String?, transform: (PadSample) -> PadSample) {
        if (lane !in 0 until DrumPattern.PAD_COUNT) return
        val current = project.value.drums.lanes[lane].sample ?: return
        session.edit(key?.let { "pad-$lane-$it" }) { p -> p.copy(drums = p.drums.withSample(lane, transform(current))) }
        val updated = project.value.drums.lanes[lane].sample ?: return
        if (updated.fitBeats > 0 || current.fitBeats > 0) pushPads()
        else if (NativeEngine.isAvailable) NativeEngine.setPadParams(lane, updated.engineParams())
    }

    // --- Slicing ---------------------------------------------------------------------------

    private val _slicer = MutableStateFlow<SlicerUi?>(null)
    val slicer: StateFlow<SlicerUi?> = _slicer.asStateFlow()
    private var sliceJob: kotlinx.coroutines.Job? = null

    fun openSlicer() {
        val sample = project.value.drums.lanes[_transport.value.selectedPad].sample ?: return
        _slicer.value = SlicerUi(sample.file)
        detectSlices()
    }

    fun closeSlicer() {
        sliceJob?.cancel()
        _slicer.value = null
    }

    fun setSliceMode(mode: SliceMode) {
        val s = _slicer.value ?: return
        _slicer.value = s.copy(mode = mode)
        if (mode == SliceMode.Attacks) detectSlices() else _slicer.value = s.copy(mode = mode, markers = Slicer.grid(s.grid))
    }

    fun setSliceSensitivity(v: Float) {
        val s = _slicer.value ?: return
        _slicer.value = s.copy(sensitivity = v)
        detectSlices()
    }

    fun setSliceGrid(n: Int) {
        val s = _slicer.value ?: return
        _slicer.value = s.copy(grid = n, markers = Slicer.grid(n))
    }

    fun toggleSliceMarker(at: Float) {
        val s = _slicer.value ?: return
        _slicer.value = s.copy(markers = Slicer.toggle(s.markers, at))
    }

    /** Puts one slice per pad, from the selected pad on (one undo step). */
    fun applySlices() {
        val s = _slicer.value ?: return
        val lane = _transport.value.selectedPad
        val source = project.value.drums.lanes[lane].sample?.takeIf { it.file == s.file } ?: return closeSlicer()
        val slices = Slicer.toPads(source, s.markers, lane)
        session.edit { p -> p.copy(drums = Slicer.apply(p.drums, slices)) }
        AppLog.add("Découpe : ${slices.size} tranches sur les pads ${lane + 1} à ${lane + slices.size}")
        pushPads()
        closeSlicer()
    }

    private fun detectSlices() {
        val s = _slicer.value ?: return
        val native = padSamples.native(s.file) ?: return
        sliceJob?.cancel()
        _slicer.value = s.copy(busy = true)
        val maxSlices = DrumPattern.PAD_COUNT - _transport.value.selectedPad
        sliceJob = viewModelScope.launch {
            kotlinx.coroutines.delay(150)  // a slider drag computes once, at the end
            val onsets = withContext(Dispatchers.Default) { native.onsets(s.sensitivity, maxSlices) }
            val now = _slicer.value
            if (now != null && now.file == s.file && now.mode == SliceMode.Attacks) {
                _slicer.value = now.copy(markers = onsets.toList(), busy = false)
            }
        }
    }

    fun dismissSampleError() {
        if (_sampleTask.value is SampleTask.Failed) _sampleTask.value = SampleTask.Idle
    }

    private class UserMessage(message: String) : Exception(message)

    /** What a sound that could not be put in place says (pads and audio tracks alike). */
    /**
     * A sound that could not go on its pad: the pad's own line says why (Pad Live, the Live page, the pad's card in
     * Pro) and, for a drum pad, a word over the screen too (Audit ultra round 2, zone 1, n° 1: the Mode simple's pad
     * shows no such line, « Poser » looked like it did nothing).
     */
    private fun failedPlacing(words: String, live: Int?) {
        _sampleTask.value = SampleTask.Failed(words)
        if (live == null) _notice.value = tr("Le son n'a pas pu être posé sur le pad : %s", words)
    }

    private fun failedWords(e: Throwable): String = when (e) {
        is UserMessage -> e.message!!
        // Fix 2, n° 3: the sound could not be written (a full phone, most likely), in plain words.
        is java.io.IOException -> tr("Le son n'a pas pu être rangé sur le téléphone : il manque peut-être de la place.")
        else -> tr("Ça n'a pas marché : %s", e.message ?: e.javaClass.simpleName)
    }

    /**
     * Runs [work] off the main thread and puts the sound it makes on the selected drum pad,
     * or on live pad [live] (looping every [beats] beats, or as long as the sound lasts).
     */
    private fun sampleJob(
        busy: String?, live: Int? = null, beats: Int? = null, cancellable: Boolean = false, liveTempo: LiveTempo? = null,
        lane: Int = _transport.value.selectedPad, done: () -> Unit = {},
        /** Where the sound goes on the drum pad (null: it becomes the pad's own sound). */
        place: ((Project, PadSample) -> Project)? = null,
        work: suspend () -> Pair<PadSample, PadSamples.Prepared>,
    ) {
        if (busy != null) _sampleTask.value = SampleTask.Busy(busy, cancellable)
        // The one that can be cancelled is the song recorded onto the pad ([cancelResample]).
        val job = viewModelScope.launch {
            try {
                val (sample, prepared) = withContext(Dispatchers.IO) { work() }
                padSamples.register(prepared)
                if (live != null) {
                    val seconds = prepared.info.seconds
                    val bpm = liveTempo?.let { tempoOfPlaced(sample.file, seconds, it.known, it.oneShot) } ?: 0.0
                    val before = project.value
                    val lead = com.pocketstudio.model.AutoTempo.leadFor(before, sample.name, bpm)
                    val follows = bpm > 0.0 && com.pocketstudio.model.AutoTempo.canFit(bpm, lead?.bpm ?: before.tempoBpm)
                    val clip = when {
                        follows -> LiveClip(sample.file, sample.name, LivePads.beatsFor(seconds, bpm), bpm = bpm)
                        liveTempo?.shot == true -> LiveClip(sample.file, sample.name, 1, oneShot = true)
                        else -> LiveClip(sample.file, sample.name, beats ?: LivePads.beatsFor(seconds, before.tempoBpm))
                    }.sanitized()
                    session.edit { p -> (lead?.let { com.pocketstudio.model.AutoTempo.led(p, it) } ?: p).let { q -> q.copy(live = q.live.withAt(live, clip.onPadOf(q.live.at(live)))) } }
                    if (lead != null) tempoLed(lead, before.tempoBpm)
                    pushLive()
                    _sampleTask.value = SampleTask.Idle
                    return@launch
                }
                session.edit { p -> place?.invoke(p, sample) ?: p.copy(drums = p.drums.withSample(lane, sample)) }
                pushPads()
                _sampleTask.value = SampleTask.Idle
                if (NativeEngine.isAvailable) NativeEngine.triggerPad(lane, if (place != null) 1f else 0.9f)
                done()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: OutOfMemoryError) {
                recorder = null
                AppLog.add("Son du pad : mémoire insuffisante")
                failedPlacing(tr("Pas assez de mémoire pour ce son : essaie plus court."), live)
            } catch (e: Throwable) {
                // Audit ultra round 2, zone 1, n° 1: any failure (an engine that cannot take the sound too) is said and
                // ends here: the coroutine never dies with the pad left « busy » for good and nothing said.
                recorder = null
                AppLog.add("Son du pad : échec (${e.message ?: e.javaClass.simpleName})")
                failedPlacing(failedWords(e), live)
            }
        }
        if (cancellable) resampleJob = job
    }

    /** The file's name as the phone shows it; for plain file links, the last part of the path. */
    private fun displayName(app: Application, uri: Uri): String? = runCatching {
        app.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        }
    }.getOrNull() ?: uri.lastPathSegment

    // --- Mixer -----------------------------------------------------------------------------

    // The limiter's slot starts at 1 (no limiting): 0 read as a gain was « retenu de 214748368 dB » (lot 2).
    private val _meters = MutableStateFlow(FloatArray(NativeEngine.METERS).also { it[NativeEngine.METER_LIMITER] = 1f })
    /** Peak per mixer channel (the master's at [MASTER]), the limiter gain, the master's level into the limiter. */
    val meters: StateFlow<FloatArray> = _meters.asStateFlow()

    /**
     * True while the audio thread has almost no time to spare (too many heavy effects at once):
     * the effects box says so. Polled twice a second, only while a box is on screen.
     */
    val cpuBusy: StateFlow<Boolean> = kotlinx.coroutines.flow.flow {
        if (!NativeEngine.isAvailable) {
            emit(false)
            return@flow
        }
        val watch = com.pocketstudio.app.mixer.CpuBusyWatch()
        while (true) {
            // An engine stood in for (tests, the bench) has no stream: no native call, its load reads 0 (as cpuLoadNow).
            val callbacks = if (NativeEngine.sink != null) 0L else NativeEngine.streamInfo().callbacks
            emit(watch.next(NativeEngine.cpuLoadNow(), callbacks))
            kotlinx.coroutines.delay(500)
        }
    }.distinctUntilChanged().stateIn(viewModelScope, SharingStarted.WhileSubscribed(1000), false)

    /** Each scene's section name, by scene ("" for its letter alone), a part out of the song marked: the effects box's « Joue dans ». */
    val sceneLabels: StateFlow<List<String>> = project.map { p -> com.pocketstudio.app.mixer.playsInLabels(p) }.distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, com.pocketstudio.app.mixer.playsInLabels(project.value))

    /** Who reads the meters now: of the screens watching them (the mixer, an effects box), one polls. */
    private var meterPoller: Any? = null
    private val meterPeaks = FloatArray(NativeEngine.METERS).also { it[NativeEngine.METER_LIMITER] = 1f }
    private val meterFresh = FloatArray(NativeEngine.METERS)
    private val reductionShown = FloatArray(NativeEngine.INSERT_METERS)
    private val reductionFresh = FloatArray(NativeEngine.INSERT_METERS)
    private val _reductions = MutableStateFlow(FloatArray(NativeEngine.INSERT_METERS))
    /** Each insert's compressor gain reduction in dB (channel * 8 + slot), polled with the meters. */
    val reductions: StateFlow<FloatArray> = _reductions.asStateFlow()
    private val loudnessFresh = FloatArray(NativeEngine.LOUDNESS)
    private val _loudness = MutableStateFlow(FloatArray(NativeEngine.LOUDNESS) { NativeEngine.LOUDNESS_NONE })
    /**
     * The master's loudness and true peak ([NativeEngine.LOUDNESS_MOMENTARY]…), polled with [meters];
     * the peak since the last reading ([NativeEngine.LOUDNESS_RECENT_PEAK]) is held a second (a clip light).
     */
    val loudness: StateFlow<FloatArray> = _loudness.asStateFlow()
    private val recentPeak = com.pocketstudio.app.mixer.PeakHold()

    /**
     * Polls meter peaks about 20 times a second while the mixer or an effects box is visible.
     * Several watchers at once (a box inside the mixer): one of them reads, the others wait and
     * take over when it goes (all on the main thread).
     */
    suspend fun pollMeters() {
        // The meters are the native engine's only (a test's command sink has none: « Prêt à partager ? » opened
        // with the bench's engine plugged in threw here and froze the screen, lot « tuto 5 »).
        if (!NativeEngine.isNative) return
        val n = NativeEngine.MIXER_CHANNELS
        val me = Any()
        try {
            while (true) {
                if (meterPoller == null) meterPoller = me
                if (meterPoller === me) {
                    NativeEngine.mixerMeters(meterFresh)
                    // Published only when a bar moves: stopped, the mixer is left alone.
                    if (com.pocketstudio.app.mixer.holdMeterPeaks(meterPeaks, meterFresh)) _meters.value = meterPeaks.copyOf()
                    // The compressors' reduction: at once when it deepens, back up by 1 dB a reading (20 dB/s).
                    NativeEngine.insertReductions(reductionFresh)
                    var moved = false
                    for (i in reductionShown.indices) {
                        val next = if (reductionFresh[i] < reductionShown[i]) reductionFresh[i] else minOf(0f, reductionShown[i] + 1f)
                        if (next != reductionShown[i]) {
                            reductionShown[i] = next
                            moved = true
                        }
                    }
                    if (moved) _reductions.value = reductionShown.copyOf()
                    NativeEngine.loudnessMeters(loudnessFresh)
                    loudnessFresh[NativeEngine.LOUDNESS_RECENT_PEAK] = recentPeak.update(loudnessFresh[NativeEngine.LOUDNESS_RECENT_PEAK])
                    if (!loudnessFresh.contentEquals(_loudness.value)) _loudness.value = loudnessFresh.copyOf()
                }
                awaitMeterStep()
            }
        } finally {
            if (meterPoller === me) meterPoller = null
        }
    }

    private val _spectrum = MutableStateFlow<FloatArray?>(null)
    /** Master output spectrum (dB per band) while the analyser is open. */
    val spectrum: StateFlow<FloatArray?> = _spectrum.asStateFlow()

    /** Spectrum of the output about 15 times a second while the analyser is shown. */
    suspend fun pollSpectrum() {
        // The scope is the native engine's only (a test's command sink has none, as for the meters).
        if (!NativeEngine.isNative) return
        val buf = FloatArray(NativeEngine.SCOPE_FRAMES)
        var smooth: FloatArray? = null
        try {
            while (true) {
                NativeEngine.readScope(false, buf)
                val fresh = withContext(Dispatchers.Default) { com.pocketstudio.app.analysis.Spectrum.bands(buf, OfflineExport.SAMPLE_RATE) }
                // Bars fall gently, rise at once.
                smooth = smooth?.let { old -> FloatArray(fresh.size) { maxOf(fresh[it], old[it] - 3f) } } ?: fresh
                _spectrum.value = smooth
                kotlinx.coroutines.delay(66)
            }
        } finally {
            _spectrum.value = null
        }
    }

    private val micThread = java.util.concurrent.Executors.newSingleThreadExecutor().asCoroutineDispatcher()
    private val _tuner = MutableStateFlow<com.pocketstudio.app.analysis.TunerReading?>(null)
    val tuner: StateFlow<com.pocketstudio.app.analysis.TunerReading?> = _tuner.asStateFlow()
    private val _tunerMic = MutableStateFlow<Boolean?>(null)
    /** null while opening, false when the microphone is unavailable. */
    val tunerMic: StateFlow<Boolean?> = _tunerMic.asStateFlow()

    /** Listens to the microphone while the tuner is shown (needs the permission). */
    suspend fun runTuner() {
        // The tuner's microphone is the native engine's only (a test's command sink has none).
        if (!NativeEngine.isNative || _audioRecording.value != null) {
            _tunerMic.value = false
            return
        }
        _tunerMic.value = null
        var open = false
        val buf = FloatArray(NativeEngine.SCOPE_FRAMES)
        try {
            // Opened and closed on one thread, in order: leaving and coming back never closes the new one.
            open = withContext(micThread + kotlinx.coroutines.NonCancellable) { NativeEngine.micOpen() }
            _tunerMic.value = open
            if (!open) return
            while (true) {
                NativeEngine.readScope(true, buf)
                val reading = withContext(Dispatchers.Default) { com.pocketstudio.app.analysis.PitchDetector.detect(buf, OfflineExport.SAMPLE_RATE) }
                // Hold the last note a moment when the sound fades, so the needle does not vanish at once.
                if (reading != null) _tuner.value = reading
                kotlinx.coroutines.delay(80)
            }
        } finally {
            _tuner.value = null
            // Always let go: the engine counts its listeners, so a take that started meanwhile keeps the microphone.
            if (open) withContext(micThread + kotlinx.coroutines.NonCancellable) { NativeEngine.micClose() }
        }
    }

    fun setChannelVolume(ch: Int, v: Float) {
        project.value.mixer.channels.getOrNull(ch)?.let { takeGesture(AutoTarget(AutoTarget.VOLUME, ch), v, it.volume) }
        editChannel(ch, "vol") { it.copy(volume = v) }
        recordAutomation(AutoTarget(AutoTarget.VOLUME, ch), v)
    }

    fun setChannelPan(ch: Int, pan: Float) {
        project.value.mixer.channels.getOrNull(ch)?.let { takeGesture(AutoTarget(AutoTarget.PAN, ch), (pan + 1f) / 2f, (it.pan + 1f) / 2f) }
        editChannel(ch, "pan") { it.copy(pan = pan) }
        recordAutomation(AutoTarget(AutoTarget.PAN, ch), (pan + 1f) / 2f)
    }
    // Muted and alone at once means nothing (Benjamin, 2026-11-04): lighting one puts the other out.
    fun toggleMute(ch: Int) = editChannel(ch, null) { it.copy(mute = !it.mute, solo = it.solo && it.mute) }
    fun toggleSolo(ch: Int) = editChannel(ch, null) { it.copy(solo = !it.solo, mute = it.mute && it.solo) }

    /** « Solo actif : tout désactiver »: every track heard again, in one undo step. */
    fun clearSolos() {
        val soloed = project.value.mixer.channels.indices.filter { project.value.mixer.channels[it].solo }
        if (soloed.isEmpty()) return
        session.edit { p -> p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.map { if (it.solo) it.copy(solo = false) else it })) }
        soloed.forEach { ch ->
            mixerPushesForTest?.add("strip $ch")
            if (NativeEngine.isAvailable && ch < NativeEngine.MIXER_CHANNELS) NativeEngine.setChannelSolo(ch, false)
        }
    }

    /** « Tout réentendre » (Prêt à partager ?): strips [chs] no longer muted, in one undo step. */
    fun unmuteChannels(chs: List<Int>) {
        val before = project.value.mixer.channels
        val muted = chs.filter { before.getOrNull(it)?.mute == true }.toSet()
        if (muted.isEmpty()) return
        session.edit { p -> p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c -> if (i in muted) c.copy(mute = false) else c })) }
        muted.forEach { pushStrip(it, before[it]) }
    }

    // --- Mode simple « Mix » ------------------------------------------------------------------

    /** « ↺ Tout à zéro »: every strip back to the assistant's level (0 dB in a song made by hand), one undo step. */
    fun resetMixLevels() {
        val p = project.value
        if (p.mixer.atStartVolumes().channels == p.mixer.channels) return
        session.edit { it.copy(mixer = it.mixer.atStartVolumes()) }
        pushMixer()
        saidDone(tr("Volumes remis au départ."))  // T17-41
    }

    /** A fader touched twice: back to 0 dB, an undo step of its own. */
    fun resetChannelVolume(ch: Int) {
        val now = project.value.mixer.channels.getOrNull(ch)?.volume ?: return
        if (now == Mixer.DEFAULT_VOLUME) return
        editChannel(ch, null) { it.copy(volume = Mixer.DEFAULT_VOLUME) }
    }

    /** A mix tip's one-tap fix ([com.pocketstudio.model.guide.MixTips]), one undo step. */
    fun applyMixTip(tip: com.pocketstudio.model.guide.MixTip) {
        val p = project.value
        val next = com.pocketstudio.model.guide.MixTips.apply(p, tip)
        if (next == p) return
        session.edit { com.pocketstudio.model.guide.MixTips.apply(it, tip) }
        pushMixer()
    }

    /**
     * The drum sounds the Mix tab shows with a meter each: while shown they play through their
     * own strip (left neutral when the project gives it nothing: the sound is the same), whose
     * meter the engine reads. Empty when the tab goes.
     */
    private var meteredPads: Set<Int> = emptySet()

    fun meterPads(lanes: Set<Int>) {
        if (lanes == meteredPads) return
        meteredPads = lanes
        if (NativeEngine.isAvailable) pushMixer()
    }

    /** Pad [lane] goes through its own strip for its meter alone (never in an export). */
    private fun metered(lane: Int): Boolean = lane in meteredPads && !NativeEngine.isCapturing

    /** Tests: the meters and the loudness as the engine would give them (Robolectric has no engine). */
    internal fun showMetersForTest(meters: FloatArray, loudness: FloatArray? = null) {
        _meters.value = meters.copyOf()
        loudness?.let { _loudness.value = it.copyOf() }
    }

    private fun editChannel(ch: Int, key: String?, transform: (com.pocketstudio.model.Channel) -> com.pocketstudio.model.Channel) {
        val before = project.value.mixer.channels.getOrNull(ch)
        session.edit(key?.let { "mix-$ch-$it" }) { p ->
            val channels = p.mixer.channels.toMutableList()
            channels[ch] = transform(channels[ch])
            p.copy(mixer = p.mixer.copy(channels = channels))
        }
        pushStrip(ch, before)
    }

    /** Tests: the mixer pushes made ("all", or "strip <ch>" for one strip's changes). */
    internal var mixerPushesForTest: MutableList<String>? = null

    /**
     * Strip [ch] changed from [before]: only what changed there goes to the engine (a fader moved
     * live sends its volume, not the whole mixer). The master, a strip not in use, or a pad strip
     * that starts or stops having a sound of its own: the whole mixer, as [pushMixer] does it.
     */
    private fun pushStrip(ch: Int, before: com.pocketstudio.model.Channel?) {
        val p = project.value
        val c = p.mixer.channels.getOrNull(ch) ?: return
        val pad = Mixer.isPad(ch)
        if (before == null || ch == MASTER || ch >= NativeEngine.MIXER_CHANNELS || ch !in usedStrips(p) || (pad && before.routesPad() != c.routesPad())) {
            pushMixer(p)
            return
        }
        mixerPushesForTest?.add("strip $ch")
        if (!NativeEngine.isAvailable) return
        if (c.volume != before.volume) NativeEngine.setChannelVolume(ch, c.volume)
        if (c.pan != before.pan) NativeEngine.setChannelPan(ch, c.pan)
        if (c.mute != before.mute) NativeEngine.setChannelMute(ch, c.mute || (!NativeEngine.isCapturing && ch in liveMutedChannels()))
        if (c.solo != before.solo) NativeEngine.setChannelSolo(ch, c.solo)
        if (c.inserts != before.inserts) pushInserts(ch, c.inserts)
        c.sends.forEachIndexed { bus, level -> if (before.sends.getOrNull(bus) != level) NativeEngine.setSend(ch, bus, level) }
        c.macros.forEachIndexed { m, v -> if (before.macros.getOrNull(m) != v) NativeEngine.setMacro(ch, m, v) }
        if (c.mute != before.mute || c.solo != before.solo) applyAlone()
    }

    private fun pushMixer(p: Project = project.value) {
        mixerPushesForTest?.add("all")
        if (!NativeEngine.isAvailable) return
        // Only the strips in use: the engine's command queue has room for whole projects.
        val pads = (0 until DrumPattern.PAD_COUNT).filter { p.mixer.channels.getOrNull(Mixer.padChannel(it))?.routesPad() == true }
        val used = usedStrips(p)
        // First the strips of tracks gone (deleted, undone, another project): their effects go in
        // one command, giving their echo, reverb and tape stop memory back before the strips in
        // use ask for it (else an effect there would stay silent live while the export plays it).
        // No solo or mute may linger in the engine either, where a solo would silence the rest.
        stripsToClear(p).forEach { i ->
            NativeEngine.clearInserts(i)
            if (!Mixer.isPad(i)) {
                NativeEngine.setChannelMute(i, false)
                NativeEngine.setChannelSolo(i, false)
            }
        }
        p.mixer.channels.take(NativeEngine.MIXER_CHANNELS).forEachIndexed { i, c ->
            // The master's index (its settings are below) and the strips just emptied.
            if (i == MASTER || i !in used) return@forEachIndexed
            NativeEngine.setChannelVolume(i, c.volume)
            NativeEngine.setChannelPan(i, c.pan)
            NativeEngine.setChannelMute(i, c.mute || (!NativeEngine.isCapturing && i in liveMutedChannels()))
            NativeEngine.setChannelSolo(i, c.solo)
            pushInserts(i, c.inserts)
            c.sends.forEachIndexed { bus, level -> NativeEngine.setSend(i, bus, level) }
            c.macros.forEachIndexed { m, v -> NativeEngine.setMacro(i, m, v) }
        }
        pushInserts(MASTER, p.mixer.master)
        NativeEngine.setMasterGain(p.mixer.masterGain)
        NativeEngine.setLoudnessTarget(loudnessLufs(p))
        NativeEngine.setMonoBass(p.mixer.monoBassHz)
        pushSidechain(p)
        p.mixer.buses.forEachIndexed { bus, params -> params.forEachIndexed { k, v -> NativeEngine.setBusParam(bus, k, v) } }
        // The Mix tab's drum sounds with their meter: their strip as the project has it (neutral).
        pads.let { routed ->
            for (lane in meteredPads) {
                val ch = Mixer.padChannel(lane)
                if (lane in routed || !metered(lane) || ch >= NativeEngine.MIXER_CHANNELS) continue
                val c = p.mixer.channels.getOrNull(ch) ?: com.pocketstudio.model.Channel()
                NativeEngine.setChannelVolume(ch, c.volume)
                NativeEngine.setChannelPan(ch, c.pan)
                NativeEngine.setChannelMute(ch, c.mute)
                NativeEngine.setChannelSolo(ch, c.solo)
                c.sends.forEachIndexed { bus, level -> NativeEngine.setSend(ch, bus, level) }
                c.macros.forEachIndexed { m, v -> NativeEngine.setMacro(ch, m, v) }
            }
        }
        // Pads with effects of their own go through their strip, the others straight into the drums.
        (0 until DrumPattern.PAD_COUNT).forEach { NativeEngine.setPadStrip(it, it in pads || metered(it)) }
        // « Écouter seul » playing: its solos again over the project's.
        applyAlone()
    }

    /**
     * S5: the sidechain's key and the « Musique » bus. Every strip's membership is said (a strip
     * left in the bus by another project must not stay there); a project without the bus sends
     * none, its depth 0: the engine mixes as before.
     */
    private fun pushSidechain(p: Project) {
        // A pump on « Le son du kick » without a key of its own follows the kick's pad (audit 06).
        val key = p.mixer.heardSidechainKey
        if (!NativeEngine.isCapturing) liveSidechainKey = key
        NativeEngine.setSidechainKey(key)
        val bus = p.mixer.musicBus
        NativeEngine.setMusicBusDuck(bus?.depth ?: 0f, bus?.lowDepth ?: 0f, bus?.release ?: 0.35f)
        for (ch in Mixer.TRACK_STRIPS) if (ch != MASTER) NativeEngine.setMusicBusMember(ch, bus != null && ch in bus.members)
        for (b in 0 until com.pocketstudio.model.Buses.COUNT) NativeEngine.setMusicBusReturn(b, bus?.returns == true)
    }

    /** The sidechain key the live engine was last given (pushSidechain). */
    private var liveSidechainKey = Int.MIN_VALUE

    /** An effect changed: a pump switched to « Le son du kick » (or away) changes the key at once. */
    private fun pushSidechainKeyIfChanged() {
        val key = project.value.mixer.heardSidechainKey
        if (key == liveSidechainKey || NativeEngine.isCapturing) return
        liveSidechainKey = key
        NativeEngine.setSidechainKey(key)
    }

    /** After a change to a pad's strip: it plays through it only while something there changes the sound. */
    private fun routePad(ch: Int) {
        if (!Mixer.isPad(ch) || !NativeEngine.isAvailable) return
        val c = project.value.mixer.channels.getOrNull(ch) ?: return
        if (c.routesPad()) {
            // Its whole strip first (a strip left from another project must not linger).
            NativeEngine.setChannelVolume(ch, c.volume)
            NativeEngine.setChannelPan(ch, c.pan)
            NativeEngine.setChannelMute(ch, c.mute)
            pushInserts(ch, c.inserts)
            c.sends.forEachIndexed { bus, level -> NativeEngine.setSend(ch, bus, level) }
            c.macros.forEachIndexed { m, v -> NativeEngine.setMacro(ch, m, v) }
        }
        NativeEngine.setPadStrip(ch - Mixer.FIRST_PAD, c.routesPad() || metered(ch - Mixer.FIRST_PAD))
        applyAlone()
    }

    private fun pushInserts(ch: Int, inserts: List<Insert>) {
        insertCommands(inserts, { slot, type -> NativeEngine.setInsertType(ch, slot, type) }) { slot, k, v -> NativeEngine.setInsertParam(ch, slot, k, v) }
        pushInsertScenes(ch, inserts)
    }

    /**
     * « Joue dans »: whether each effect of [ch] plays in the scene the engine plays now, and in
     * the scene waiting to take over (its copy in the engine was sent before this change).
     */
    private fun pushInsertScenes(ch: Int, inserts: List<Insert>) {
        // The scene this strip's track plays (on the live grid, its own; stopped: left as it is).
        sceneOfSlot(project.value, if (ch == MASTER) null else liveSlotOfChannel(ch))?.let { scene ->
            insertOnCommands(inserts, scene) { slot, on -> NativeEngine.setInsertOn(ch, slot, on) }
        }
        val waiting = _sessionUi.value.pending
        if (waiting != null && _transport.value.playing && !NativeEngine.isCapturing && inserts.any { it.heardType != 0 }) {
            NativeEngine.setStaging(true)
            // C18-rythme-457: the scene this strip's track plays in the part waiting (its drums may be another scene's).
            insertOnCommands(inserts, stripSceneIn(ch, waiting, waitingPart(_sessionUi.value))) { slot, on -> NativeEngine.setInsertOn(ch, slot, on) }
            NativeEngine.setStaging(false)
        }
    }

    /** « Joue dans »: effect [slot] of strip [ch] plays only in [scenes] (null: in every scene). One undo step. */
    fun setInsertScenes(ch: Int, slot: Int, scenes: Set<Int>?) {
        if (ch !in 0 until Mixer.CHANNELS) return
        session.edit { it.withInsertScenes(ch, slot, scenes) }
        if (NativeEngine.isAvailable) pushInsertScenes(ch, project.value.insertsOf(ch))
    }

    // --- Effects (inserts on channels and master, sends, buses) ------------------------------

    /** [ch] 0..3 = a channel, [MASTER] = the master. A new type starts from its defaults. */
    fun setInsertType(ch: Int, slot: Int, type: EffectType) = editInserts(ch, null) { list ->
        list.mapIndexed { i, ins -> if (i == slot) Insert.of(type) else ins }
    }

    /** An effect switched off (kept with its settings) or on again (one undo step). */
    fun setInsertBypass(ch: Int, slot: Int, bypass: Boolean) = editInserts(ch, null) { list ->
        list.mapIndexed { i, ins -> if (i == slot && ins.effect != EffectType.NONE) ins.copy(bypass = bypass) else ins }
    }

    /** An effect moved up or down the chain: slots [from] and [to] swap, their automation with them. */
    fun moveInsert(ch: Int, from: Int, to: Int) {
        if (ch !in 0 until Mixer.CHANNELS || from == to) return
        session.edit { p -> p.withInsertsSwapped(ch, from, to) }
        pushAutomation()
        if (NativeEngine.isAvailable) pushInserts(ch, project.value.insertsOf(ch))
        if (ch != MASTER) routePad(ch)
    }

    // Sliders send only the value that moved (the whole mixer is over a thousand commands).
    fun setInsertParam(ch: Int, slot: Int, param: Int, value: Float) {
        val v = value.coerceIn(0f, 1f)
        // Played during a take (the Wobble pad, « Effets… », a MIDI knob): written into the song.
        project.value.insertsOf(ch).getOrNull(slot)?.params?.getOrNull(param)?.let { takeGesture(AutoTarget(AutoTarget.INSERT_PARAM, ch, slot, param), v, it) }
        editInserts(ch, "fx-$slot-$param", push = false) { list ->
            list.mapIndexed { i, ins -> if (i == slot) ins.copy(params = ins.params.mapIndexed { k, old -> if (k == param) v else old }) else ins }
        }
        if (NativeEngine.isAvailable) NativeEngine.setInsertParam(ch, slot, param, v)
        recordAutomation(AutoTarget(AutoTarget.INSERT_PARAM, ch, slot, param), v)
    }

    // --- Quick sound play: macros, pad XY, ready-made effects -------------------------------

    /** One quick control of a track (a knob drag is one undo step). */
    fun setMacro(ch: Int, macro: Int, value: Float) = setMacros(ch, mapOf(macro to value), "macro-$ch-$macro")

    /** The pad XY: two macros at once (one drag, one undo step). */
    fun setMacroPair(ch: Int, x: Int, xValue: Float, y: Int, yValue: Float) = setMacros(ch, mapOf(x to xValue, y to yValue), "macro-xy-$ch")

    private fun setMacros(ch: Int, values: Map<Int, Float>, key: String) {
        if (ch !in 0 until Mixer.CHANNELS || ch == MASTER) return
        project.value.mixer.channels.getOrNull(ch)?.let { c ->
            values.forEach { (m, v) -> takeGesture(AutoTarget.macro(ch, m), v.coerceIn(0f, 1f), c.macros.getOrElse(m) { 0f }) }
        }
        session.edit(key) { p ->
            val channels = p.mixer.channels.toMutableList()
            channels[ch] = channels[ch].let { c -> c.copy(macros = Macros.sanitized(c.macros.mapIndexed { m, old -> values[m] ?: old })) }
            p.copy(mixer = p.mixer.copy(channels = channels))
        }
        if (NativeEngine.isAvailable) values.keys.forEach { m -> NativeEngine.setMacro(ch, m, project.value.mixer.channels[ch].macros[m]) }
        routePad(ch)
    }

    /** A ready-made effect on a track, in one tap (one undo step). */
    fun applyFx(ch: Int, presetId: String) {
        val preset = FxPresets.byId(presetId) ?: return
        if (ch !in 0 until Mixer.CHANNELS || ch == MASTER) return
        val lanes = project.value.automation.size
        val edit = { p: Project ->
            val channels = p.mixer.channels.toMutableList()
            channels[ch] = channels[ch].withFx(preset)
            p.copy(mixer = p.mixer.copy(channels = channels)).withoutStaleInsertLanes(p)
        }
        if (longFxRefused(edit(project.value))) return
        session.edit(transform = edit)
        if (project.value.automation.size != lanes) pushAutomation()
        if (NativeEngine.isAvailable) {
            val c = project.value.mixer.channels[ch]
            pushInserts(ch, c.inserts)
            c.sends.forEachIndexed { bus, level -> NativeEngine.setSend(ch, bus, level) }
            c.macros.forEachIndexed { m, v -> NativeEngine.setMacro(ch, m, v) }
        }
        AppLog.add("Effet « ${preset.name} » sur la voie $ch")
        routePad(ch)
    }

    private val _auditioning = MutableStateFlow<Pair<Int, String>?>(null)
    /** The ready-made effect heard on a strip while a finger holds its chip (strip, preset id). */
    val auditioning: StateFlow<Pair<Int, String>?> = _auditioning.asStateFlow()

    /**
     * Hold-to-listen: ready-made effect [presetId] heard on strip [ch] as if chosen, nothing
     * written (no undo step, the project unchanged); null: the strip back to what is saved. Refused
     * (said) when it would need more long effects than the engine holds.
     */
    fun auditionFx(ch: Int, presetId: String?) {
        // Let go after the strip shown changed under the finger: the strip actually heard comes back (and its ▶ stops).
        if (presetId == null) _auditioning.value?.first?.let { held -> if (held != ch) return auditionFx(held, null) }
        if (ch !in 0 until Mixer.CHANNELS || ch == MASTER) return
        val saved = project.value.mixer.channels.getOrNull(ch) ?: return
        val preset = presetId?.let { FxPresets.byId(it) ?: return }
        val heard = if (preset == null) saved else saved.withFx(preset)
        if (preset != null) {
            val channels = project.value.mixer.channels.toMutableList().also { it[ch] = heard }
            project.value.mixer.copy(channels = channels).longFxOverLimit(project.value.mixer)?.let {
                _notice.value = longFxLimitNotice(it)
                return
            }
        } else if (_auditioning.value?.first != ch) {
            return
        }
        _auditioning.value = preset?.let { ch to it.id }
        pushHeard(ch, heard)
        // DIALOG-05: the song stopped, holding plays it so the ambience is heard; letting go stops it again.
        if (preset != null) {
            if (!_transport.value.playing) {
                togglePlay()
                auditionStartedPlay = true
            }
        } else if (auditionStartedPlay) {
            auditionStartedPlay = false
            if (_transport.value.playing) togglePlay()
        }
    }

    /** The song started by holding an ambience ([auditionFx]): letting go stops it, unless ▶ or ■ was touched since. */
    private var auditionStartedPlay = false

    private fun pushHeard(ch: Int, heard: com.pocketstudio.model.Channel) {
        if (!NativeEngine.isAvailable) return
        if (Mixer.isPad(ch) && !heard.routesPad()) {
            NativeEngine.setPadStrip(ch - Mixer.FIRST_PAD, false)
            return
        }
        pushInserts(ch, heard.inserts)
        heard.sends.forEachIndexed { bus, level -> NativeEngine.setSend(ch, bus, level) }
        heard.macros.forEachIndexed { m, v -> NativeEngine.setMacro(ch, m, v) }
        if (Mixer.isPad(ch)) {
            NativeEngine.setChannelVolume(ch, heard.volume)
            NativeEngine.setChannelPan(ch, heard.pan)
            NativeEngine.setChannelMute(ch, heard.mute)
            NativeEngine.setPadStrip(ch - Mixer.FIRST_PAD, true)
        }
    }

    fun setSend(ch: Int, bus: Int, level: Float) {
        val v = level.coerceIn(0f, 1f)
        takeGesture(AutoTarget(AutoTarget.SEND, ch, bus), v, project.value.mixer.channels.getOrNull(ch)?.sends?.getOrNull(bus) ?: 0f)
        session.edit("mix-$ch-send-$bus") { p ->
            val channels = p.mixer.channels.toMutableList()
            channels[ch] = channels[ch].let { c -> c.copy(sends = c.sends.mapIndexed { b, old -> if (b == bus) v else old }) }
            p.copy(mixer = p.mixer.copy(channels = channels))
        }
        if (NativeEngine.isAvailable) NativeEngine.setSend(ch, bus, v)
        routePad(ch)
        recordAutomation(AutoTarget(AutoTarget.SEND, ch, bus), v)
    }

    fun setBusParam(bus: Int, param: Int, value: Float) {
        val v = value.coerceIn(0f, 1f)
        session.edit("bus-$bus-$param") { p ->
            val buses = p.mixer.buses.mapIndexed { b, ps -> if (b == bus) ps.mapIndexed { k, old -> if (k == param) v else old } else ps }
            p.copy(mixer = p.mixer.copy(buses = buses))
        }
        if (NativeEngine.isAvailable) NativeEngine.setBusParam(bus, param, v)
        recordAutomation(AutoTarget(AutoTarget.BUS_PARAM, 0, bus, param), v)
    }

    private fun editInserts(ch: Int, key: String?, push: Boolean = true, transform: (List<Insert>) -> List<Insert>) {
        val lanes = project.value.automation.size
        val edit = { p: Project ->
            val edited = if (ch == MASTER) {
                p.copy(mixer = p.mixer.copy(master = transform(p.mixer.master)))
            } else {
                val channels = p.mixer.channels.toMutableList()
                channels[ch] = channels[ch].let { c -> c.copy(inserts = transform(c.inserts)) }
                p.copy(mixer = p.mixer.copy(channels = channels))
            }
            edited.withoutStaleInsertLanes(p)
        }
        // An effect added or switched on past what the engine holds: refused, said (never silent).
        if (longFxRefused(edit(project.value))) return
        session.edit(key?.let { "fx-$ch-$it" }, transform = edit)
        if (project.value.automation.size != lanes) pushAutomation()
        if (push && NativeEngine.isAvailable) {
            pushInserts(ch, if (ch == MASTER) project.value.mixer.master else project.value.mixer.channels[ch].inserts)
        }
        if (NativeEngine.isAvailable) pushSidechainKeyIfChanged()
        if (ch != MASTER) routePad(ch)
    }

    // --- Subtractive synth -------------------------------------------------------------------

    private val _keyboardOctave = MutableStateFlow(4)
    val keyboardOctave: StateFlow<Int> = _keyboardOctave.asStateFlow()

    fun shiftKeyboardOctave(delta: Int) {
        _keyboardOctave.value = (_keyboardOctave.value + delta).coerceIn(1, 7)
    }

    /** Keys down on the keyboard, the track each one plays (released there, whatever is selected since). */
    private val keysDown = HeldKeys()

    fun synthNoteOn(note: Int, velocity: Float = 0.85f) {
        val press = keysDown.press(note, track)
        if (NativeEngine.isAvailable) NativeEngine.synthNoteOn(note, velocity, press.track)
        if (press.alreadyHeld) playedNoteOff(press.track, note)
        playedNoteOn(press.track, note, velocity)
        // A note another chord already holds sounds again: the take ends it there and starts it anew.
        if (press.alreadyHeld) recordNoteOff(note)
        recordNoteOn(note, velocity)
    }

    fun synthNoteOff(note: Int) {
        // Still held by another key (overlapping chords): it keeps sounding.
        val on = keysDown.release(note, track) ?: return
        if (NativeEngine.isAvailable) NativeEngine.synthNoteOff(note, on)
        playedNoteOff(on, note)
        recordNoteOff(note)
    }

    // --- Live recording: what is played (keyboard, MIDI, pads) is written into the loop --------

    private val _recording = MutableStateFlow(false)
    /** True while armed: notes go into the piano roll, pad hits into the drum steps. */
    val recording: StateFlow<Boolean> = _recording.asStateFlow()

    /**
     * Recording while another scene than the one shown plays (« Rester sur ma scène » during the
     * song): that scene, where the take goes (said by the ●); else null.
     */
    val recordInto: StateFlow<Int?> = combine(_recording, project, _sessionUi, _transport) { rec, _, _, t ->
        if (rec && t.playing && editsWait) heardScene else null
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    private var recordBefore: Project? = null
    /** Undo steps when the take started: an edit made during it folds into the take's step. */
    private var recordDepth = 0
    private val heldNotes = HashMap<Int, HeldNote>()  // by pitch
    /** The keys down on each pitch during the take: two keys of a scale may play the same one (it sounds until the last goes up). */
    private val heldKeys = HashMap<Int, Int>()

    /** A key held while recording: where it started, on which track and in which scene. */
    private data class HeldNote(val tick: Int, val velocity: Float, val track: Int, val scene: Int)

    /** Starts (with a bar of count-in when stopped) or ends a take; the whole take is one undo step. */
    /**
     * ● on the top bar. [notes]: armed from the synth, where a phrase is played on the keyboard (a
     * one-bar loop grows to four bars first, see [TakeLoop]).
     */
    fun toggleRecord(notes: Boolean = false) {
        if (_recording.value) {
            stopRecordingTake()
            return
        }
        // A microphone take is on: the notes wait (one recording at a time).
        if (_audioRecording.value != null) return
        _takeLoopGrown.value = false
        _takeLoopSong.value = false
        if (notes) {
            // Its own undo step, before the take's: « Annuler » after the take gives the bar back.
            // C18T-80: in the part heard, where the take goes, not the one shown.
            val before = project.value
            val into = sceneOfSlot(before, LiveSlots.INST + track) ?: engineScene(before)
            com.pocketstudio.app.synth.TakeLoop.grown(before.sceneView(into).track(track).notes, before.stepsPerBar)?.let { grown ->
                if (into == before.scene) editNotes { grown } else growHeard(into, grown)
                _takeLoopGrown.value = project.value != before  // a frozen track stays as it is
                // A longer scene makes its song parts longer too: said, never silently.
                _takeLoopSong.value = before.song.any { it.scene == into } &&
                    project.value.sceneSteps(into) != before.sceneSteps(into)
            }
        }
        recordBefore = project.value
        recordDepth = session.undoDepth
        heldNotes.clear()
        heldKeys.clear()
        if (!_transport.value.playing) beforeSwap = null
        val countIn = com.pocketstudio.app.settings.SettingsStore.state.value.recordCountIn
        val countsIn = !_transport.value.playing && countIn > 0 && (NativeEngine.isAvailable || liveCountInForTest)
        _recording.value = true
        if (!countsIn) _liveTaking.value = true
        takeStartedPlay = !_transport.value.playing
        AppLog.add("Enregistrement en direct")
        if (!_transport.value.playing) {
            val at = playedClock()
            _transport.value = _transport.value.copy(playing = true)
            playedClockChanged(true, at)
            if (NativeEngine.isAvailable) {
                applySongCurves(project.value, project.value.scene)
                enginePlay(countIn, aloneSongStep())
            }
            if (countsIn) watchLiveCountIn()
            PlaybackService.start(getApplication())
        }
    }

    /** The shown track's notes in scene [scene], heard but not shown, become [grown] (as [editNotes] does in the scene shown). */
    private fun growHeard(scene: Int, grown: NoteClip) {
        val id = track
        if (com.pocketstudio.model.Freeze.isFrozen(project.value, id)) {
            _notice.value = tr("Piste gelée : « Dégeler » pour modifier ses notes.")
            return
        }
        session.edit { p ->
            inScene(p, scene) { q -> com.pocketstudio.model.LinkedNotes.sync(q, q.withTrack(q.track(id).copy(notes = grown).sanitized()), id) }
        }
        val now = project.value.sceneView(scene)
        (listOf(id) + com.pocketstudio.model.LinkedNotes.followers(now, id).map { it.id }).forEach {
            if (playsNow(LiveSlots.INST + it, scene)) pushNotesNow(now.track(it).notes, it)
        }
    }

    /** T12-69: the live take started the music: its « Arrêter » stops both. Music already playing goes on. */
    private var takeStartedPlay = false

    /** REV-66: the live take really records (a take started stopped counts in first: its chronometer waits). */
    private val _liveTaking = MutableStateFlow(false)
    private var liveCountInJob: kotlinx.coroutines.Job? = null
    /** Tests: without the engine, [takeClockForTest] plays its count-in. */
    internal var liveCountInForTest = false

    private fun watchLiveCountIn() {
        liveCountInJob?.cancel()
        liveCountInJob = viewModelScope.launch {
            // The transport counts in below step 0 (the engine takes the ▶ within a buffer).
            do kotlinx.coroutines.delay(20) while (_recording.value && takeClock() < 0)
            if (_recording.value) _liveTaking.value = true
        }
    }

    private val _takeLoopGrown = MutableStateFlow(false)
    /** The last ● on the synth grew a one-bar note loop to four bars (said under the top bar until dismissed). */
    val takeLoopGrown: StateFlow<Boolean> = _takeLoopGrown.asStateFlow()
    private val _takeLoopSong = MutableStateFlow(false)
    /** That longer loop also made the song's parts of this scene longer (said in the same notice). */
    val takeLoopSong: StateFlow<Boolean> = _takeLoopSong.asStateFlow()
    fun dismissTakeLoop() {
        _takeLoopGrown.value = false
        _takeLoopSong.value = false
    }

    private fun stopRecordingTake() {
        // Keys still down when the take ends keep the length they have so far.
        sustained.clear()
        heldNotes.keys.toList().forEach { writeNoteOff(it) }
        if (takeSpreads) spreadMelody()
        _recording.value = false
        liveCountInJob?.cancel()
        _liveTaking.value = false
        val before = recordBefore
        before?.let { followTakeNotes(it) }
        val top = session.undoTop
        before?.let { session.commitQuietEdits(it, recordDepth) }
        if (session.undoTop !== top) markTakeStep()
        recordBefore = null
        takeEnded(before)
    }

    /** The take is the Mode simple's melody (« Ma mélodie »): it is heard through the song once written. */
    private var takeSpreads = false

    /** « Ma mélodie »'s take written: every part where it has nothing plays it (with the take, one undo step). */
    private fun spreadMelody() {
        val id = com.pocketstudio.model.SimpleMelody.trackOf(project.value) ?: return
        val scenes = takeNotes.filter { (k, v) -> k.second == id && v.isNotEmpty() }.keys.map { it.first }.distinct()
        if (scenes.isEmpty()) return
        scenes.forEach { scene -> session.editQuietly { com.pocketstudio.model.SimpleMelody.spread(it, id, scene) } }
        if (!NativeEngine.isCapturing) playingPart()?.let { pushPart(project.value, it.scene, it) }
    }

    /** Tests (no engine): the place a gesture is heard at, in sixteenths of the playing scene (see [recordPosition]). */
    internal var recordPositionForTest: Double? = null

    /**
     * What each grid slot plays: its scene (-1: stopped), the steps its loop had already played when the
     * part began ([SongPart.fromBars]), and how long the part or scene playing lasts, in steps.
     */
    private class SlotScenes(val scenes: IntArray, val from: IntArray, val steps: Int)

    /**
     * What the grid slots played before the engine's last scene swap: a gesture heard before the
     * swap but read after it goes there. Null: no swap since play.
     */
    private var beforeSwap: SlotScenes? = null

    /** The song part the engine plays (null: a scene on its own). */
    private fun partHeard(): SongPart? {
        val ui = _sessionUi.value
        return (ui.removed ?: project.value.song.getOrNull(ui.songIndex))?.takeIf { ui.songIndex >= 0 }?.let(::underWay)
    }

    /** The steps of its loop grid slot [slot] had already played when the part heard began on [scene] (« Fill à la fin »: 3 bars). */
    private fun slotFrom(p: Project, slot: Int, scene: Int): Int {
        val part = partHeard() ?: return 0
        val key = LiveSlots.key(slot)
        return if (part.sceneFor(key) == scene) part.fromBars(key) * p.stepsPerBar else 0
    }

    private fun slotScenesNow(): SlotScenes {
        val p = project.value
        val scenes = IntArray(LiveSlots.COUNT) { s -> sceneOfSlot(p, s) ?: -1 }
        return SlotScenes(scenes, IntArray(LiveSlots.COUNT) { s -> slotFrom(p, s, scenes[s]) }, partHeard()?.let(::stepsToEnd) ?: p.sceneSteps(engineScene(p)))
    }

    /** The place a gesture is heard at, in sixteenths of the playing scene, or null when nothing is recorded (not armed, stopped). */
    private fun recordPosition(): Double? {
        if (!_recording.value || !_transport.value.playing) return null
        recordPositionForTest?.let { return it }
        if (!NativeEngine.isAvailable) return null
        // What is heard lags what is rendered by the output latency (much more over Bluetooth).
        val latencyMs = Metrics.streamInfo.value.outputLatencyMs.takeIf { it > 0 } ?: 0.0
        return NativeEngine.playPosition() - latencyMs / 1000.0 * project.value.tempoBpm / 15.0
    }

    /**
     * The scene a gesture of grid slot [slot]'s track is written into and its tick in that scene's
     * loop ([loopTicks] of a scene), or null when nothing is recorded (not armed, stopped, counting
     * in). The scene is the one the engine plays for that track (staying on another scene during
     * the song: the scene heard, not the one shown). Heard more than half a sixteenth before a part
     * change the engine already made: the part before's scene, at its end.
     */
    private fun recordAt(slot: Int, loopTicks: (scene: Int) -> Int): Pair<Int, Int>? {
        sceneHeard()  // a swap the 40 ms watch has not seen yet is followed first
        val pos = recordPosition() ?: return null
        val step = NoteClip.TICKS_PER_STEP
        val before = beforeSwap
        val old = before?.scenes?.getOrNull(slot)?.takeIf { it >= 0 }
        if (pos < -0.5 && before != null && old != null) {
            val ticks = loopTicks(old).coerceAtLeast(1).toLong()
            return old to Math.floorMod(((before.from[slot] + before.steps + pos) * step).toLong(), ticks).toInt()
        }
        val p = project.value
        val scene = sceneOfSlot(p, slot) ?: engineScene(p)
        // Before the first step (end of the count-in, or the latency pulling a note played on the
        // "1" just before it): up to a sixteenth early lands on the "1", earlier is not recorded.
        if (pos < -EARLY_STEPS) return null
        // C18T-80: a part that carries on inside its loop (« Fill à la fin ») is heard from there.
        val heard = slotFrom(p, slot, scene) + pos.coerceAtLeast(0.0)
        return scene to Math.floorMod((heard * step).toLong(), loopTicks(scene).coerceAtLeast(1).toLong()).toInt()
    }

    /** [p] with [edit] made in scene [scene] (shown or not), the scene shown kept. */
    private fun inScene(p: Project, scene: Int, edit: (Project) -> Project): Project =
        if (scene == p.scene || scene !in p.allScenes.indices) edit(p) else edit(p.switchScene(scene)).switchScene(p.scene)

    /** The engine plays scene [scene] for grid slot [slot]'s track now: an edit there is heard at once. */
    private fun playsNow(slot: Int, scene: Int): Boolean = !NativeEngine.isCapturing && sceneOfSlot(project.value, slot) == scene

    /** A note played live (keyboard or MIDI) while recording: remembered until released. */
    /** Track [id]'s loop in scene [scene], in ticks. */
    private fun clipTicks(id: Int, scene: Int): Int = project.value.sceneView(scene).track(id).notes.ticks

    fun recordNoteOn(pitch: Int, velocity: Float) {
        val id = track
        if (_noteTake.value != null && _recording.value) takeKeys++
        if (_recording.value) heldKeys[pitch] = (heldKeys[pitch] ?: 0) + 1
        val at = recordAt(LiveSlots.INST + id) { clipTicks(id, it) }
        if (at == null) {
            takeDropped { "key $pitch: ${whyNotRecorded()}" }
            return
        }
        // The same note again while the pedal or another key held the one before: that one ends here.
        sustained.remove(pitch)
        writeNoteOff(pitch)
        heldNotes[pitch] = HeldNote(at.second, velocity, id, at.first)
    }

    /** The sustain pedal is down: keys released meanwhile are written when it comes up. */
    private var sustainDown = false
    /** Keys released while the pedal is down, still sounding (by pitch). */
    private val sustained = HashSet<Int>()

    /**
     * The sustain pedal (MIDI CC 64) down or up: while it is down, a key released keeps its note
     * going, written in the take with the length heard (up to the pedal's release).
     */
    fun recordSustain(down: Boolean) {
        sustainDown = down
        if (down) return
        val released = sustained.toList()
        sustained.clear()
        released.forEach { writeNoteOff(it) }
    }

    /** Why a gesture is not recorded now (the take's journal line). */
    private fun whyNotRecorded(): String = when {
        !_recording.value -> "not armed"
        !_transport.value.playing -> "transport stopped"
        else -> recordPosition()?.let { String.format(java.util.Locale.ROOT, "position %.2f (before the take's first step)", it) }
            ?: "no position (engine ${if (NativeEngine.isAvailable) "on" else "off"})"
    }

    private fun takeDropped(why: () -> String) {
        if (_noteTake.value == null || !_recording.value) return
        if (takeDrops.size < 4) takeDrops += why()
    }

    fun recordNoteOff(pitch: Int) {
        val down = (heldKeys.remove(pitch) ?: 0) - 1
        if (down > 0) {
            heldKeys[pitch] = down
            return
        }
        if (sustainDown && pitch in heldNotes) {
            sustained += pitch
            return
        }
        writeNoteOff(pitch)
    }

    private fun writeNoteOff(pitch: Int) {
        // Written on the track and in the scene it started on, even if another one came meanwhile.
        val (start, velocity, id, scene) = heldNotes.remove(pitch) ?: return
        if (project.value.instrumentTracks.none { it.id == id } || scene !in project.value.allScenes.indices) {
            takeDropped { "key $pitch: track $id or scene $scene gone" }
            return
        }
        val ticks = clipTicks(id, scene)
        val step = NoteClip.TICKS_PER_STEP
        // Released after a part change into another scene: held to its loop's end.
        val end = recordAt(LiveSlots.INST + id) { clipTicks(id, it) }?.let { (s, t) -> if (s == scene) t else ticks } ?: start + step
        // Kept where it was played (« Remettre en rythme » puts it on the sixteenths afterwards,
        // without losing that); the length too (at least half a sixteenth). The same key played
        // again on a later pass of the loop (within half a sixteenth) replaces the one before.
        val at = Math.floorMod(start, ticks)
        val length = maxOf(step / 2, Math.floorMod(end - start, ticks).let { if (it == 0 && end != start) ticks else it })
        // As the clean-up of the clip leaves it: « Refaire » finds it again by what it is.
        val note = Note(at, minOf(length, NoteClip.MAX_TICKS), pitch, velocity.coerceIn(0.05f, 1f))
        val near = { n: Note -> n.pitch == pitch && kotlin.math.abs(n.playedStart - at).let { d -> minOf(d, ticks - d) } < step / 2 }
        // Notes there before the take that this one replaces: kept aside for « Refaire » (not the take's own).
        if (_noteTake.value != null) {
            val key = scene to id
            val mine = takeNotes[key].orEmpty()
            val replaced = project.value.sceneView(scene).track(id).notes.notes.filter { near(it) && it !in mine }
            if (replaced.isNotEmpty()) takeReplaced[key] = takeReplaced[key].orEmpty() + replaced
            val gone = project.value.sceneView(scene).track(id).notes.notes.filter(near)
            takeGestures += TakeGesture.Key(scene, id, note, gone, replaced)
        }
        session.editQuietly { p ->
            inScene(p, scene) { q ->
                val t = q.track(id)
                q.withTrack(t.copy(notes = t.notes.copy(notes = t.notes.notes.filterNot(near) + note).sanitized()))
            }
        }
        noteTaken(scene, id, note)
        if (playsNow(LiveSlots.INST + id, scene)) pushNotesNow(project.value.sceneView(scene).track(id).notes, id)
    }

    /** A pad hit while recording becomes a step of the drum loop (nearest sixteenth) of the scene heard. */
    private fun recordPad(lane: Int, velocity: Float) {
        // C18T-80: a pad with its own loop is written in that loop, where it is heard.
        fun steps(scene: Int) = project.value.sceneView(scene).drums.let { it.lanes[lane].loopSteps(it.steps) }.coerceAtLeast(1)
        val (scene, tick) = recordAt(LiveSlots.DRUMS) { steps(it) * NoteClip.TICKS_PER_STEP } ?: return
        val steps = steps(scene)
        val step = Math.floorMod(Math.round(tick.toDouble() / NoteClip.TICKS_PER_STEP).toInt(), steps)
        // Inside a triplet the grid has no hit of its own there: the triplet stays, nothing is written nor counted.
        if (project.value.sceneView(scene).drums.lanes[lane].covering(step) != null) {
            takeCovered = true
            return
        }
        val old = project.value.sceneView(scene).drums.lanes[lane].hits[step]
        val fresh = old == null
        // A hit there before the take: its strength kept aside for « Refaire » (not one the take added).
        val where = Triple(scene, lane, step)
        val firstReplace = old != null && _noteTake.value != null && where !in takeHits && where !in takeReplacedHits
        if (firstReplace) takeReplacedHits[where] = old!!
        if (_noteTake.value != null) takeGestures += TakeGesture.Pad(where, old, firstReplace)
        session.editQuietly { p ->
            inScene(p, scene) { q ->
                val l = q.drums.lanes[lane]
                // A hit already there keeps its roll, pitch, glide…: only its strength is played again.
                val hit = l.hits[step]?.copy(velocity = velocity) ?: Hit(velocity)
                q.copy(drums = q.drums.copy(lanes = q.drums.lanes.toMutableList().also { it[lane] = l.copy(hits = l.hits + (step to hit)) }))
            }
        }
        if (fresh) hitTaken(scene, lane, step) else takeCounted()
        if (playsNow(LiveSlots.DRUMS, scene) && NativeEngine.isAvailable) {
            val drums = project.value.sceneView(scene).drums
            val hits = drums.lanes[lane].hits
            for (s in 0 until drums.engineReach) pushHitNow(lane, s, hits[s], loopOf(drums, lane))
        }
    }

    /** MIDI notes arrive here too (they already sound): recorded when armed. */
    fun midiNote(channel: Int, pitch: Int, velocity: Float, on: Boolean) {
        if (channel == 9) {
            if (on && pitch in 36 until 36 + DrumPattern.PAD_COUNT) {
                playedPad(pitch - 36, velocity)
                recordPad(pitch - 36, velocity)
                if (_cellRecording.value?.key == com.pocketstudio.model.SongPart.DRUMS) {
                    cellHits += com.pocketstudio.model.PlayedMemory.KeptHit(pitch - 36, velocity, playedClock())
                }
            }
        } else if (on) {
            // n° 9: an Acid 303 cell recording: the keyboard plays the 303 into it (MidiViewModel.keysToAcid).
            if (_cellRecording.value?.key == com.pocketstudio.model.SongPart.ACID) {
                midiKeyTrack.remove(pitch)?.let { liveNoteReleased(it, pitch) }
                acidKeyOn(pitch, velocity)
                return
            }
            playedNoteOn(track, pitch, velocity)
            recordNoteOn(pitch, velocity)
            // Step 4f: on the Live page, a cell recording and a take keep the keyboard's notes too.
            midiKeyTrack.remove(pitch)?.let { liveNoteReleased(it, pitch) }
            midiKeyTrack[pitch] = track
            liveNoteTaken(track, pitch, velocity)
        } else {
            if (acidKeyOff(pitch)) return
            playedNoteOff(midiKeyTrack[pitch] ?: track, pitch)
            recordNoteOff(pitch)
            liveNoteReleased(midiKeyTrack.remove(pitch) ?: track, pitch)
        }
    }

    /** Safety net: releases every synth voice (leaving the synth tab or the app). */
    fun synthAllOff() {
        keysDown.clear()
        // C18T-80: silent from here, so ended in the take too; no key stays counted as down.
        heldKeys.clear()
        sustained.clear()
        heldNotes.keys.toList().forEach(::writeNoteOff)
        if (NativeEngine.isAvailable) NativeEngine.synthAllOff()
    }

    fun setSynthParam(index: Int, value: Float) {
        val id = track
        if (refusedFrozen(id)) return
        editTrack("synth-$index-$id", id) { it.copy(synth = it.synth.with(index, value)) }
        if (hasTrack(id)) tunedSynth.tuned(id, project.value.track(id).synth, "synth-$index")
        if (NativeEngine.isAvailable) NativeEngine.setSynthParam(index, project.value.track(id).synth.get(index), id)
    }

    /**
     * A sound of the synth's list on the selected track. Audit 01 (G1): a track played by a sound
     * file, a pack's instrument, the 808 or a General MIDI instrument goes to the synth too (in
     * the same undo step), or the sound chosen would never be heard.
     */
    /** [name]: the sound's (a library preset's in French, or a kept sound's), which a track named by the app takes. */
    fun applySynthPreset(patch: SynthPatch, key: String? = null, name: String? = null, say: Boolean = name != null, hear: Boolean = false) {
        if (refusedFrozen(track)) return
        val other = currentTrack.engine != InstrumentTrack.ENGINE_SYNTH || currentTrack.instrument != null
        editTrack(key) { it.copy(synth = patch, engine = InstrumentTrack.ENGINE_SYNTH, instrument = null, name = name?.let { n -> followingName(it, n) } ?: it.name) }
        pushSynth(currentTrack.synth)
        if (other) {
            pushInstrument()
            pushSampled()
            pushMulti()
            pushPlaits()
            releaseUnusedFonts()
            freeMulti()
        }
        // SEA-38: a sound picked by the user (named, or « au hasard ») is heard at once, as a Plaits one is.
        if ((say || hear) && NativeEngine.isAvailable && !_transport.value.playing) {
            viewModelScope.launch {
                kotlinx.coroutines.delay(30)
                if (NativeEngine.isAvailable) previewNote(60)
            }
        }
        if (say && name != null) saidDone(tr("Nouveau son : %s", com.pocketstudio.model.DefaultNames.shown(name)))
    }

    // --- Phase 35: « ● Enregistrer » in each editor, what comes after a take, the last bars played --

    private val _noteTake = MutableStateFlow<com.pocketstudio.app.record.NoteTakeUi?>(null)
    /**
     * The take of an editor's record bar: counting in, recording, then done (Garder, Remettre en
     * rythme, Refaire). Null: none (the record bar shows « ● Enregistrer »).
     */
    val noteTake: StateFlow<com.pocketstudio.app.record.NoteTakeUi?> = _noteTake.asStateFlow()

    private val _takeEmpty = MutableStateFlow(false)
    /** The last take ended with nothing played: « Rien n'a été joué » under its button, for [TAKE_EMPTY_MS] or until the next one. */
    val takeEmpty: StateFlow<Boolean> = _takeEmpty.asStateFlow()
    private var takeEmptyJob: kotlinx.coroutines.Job? = null

    /** The notes the last take wrote, by (scene, track), as they are now in the project. */
    private var takeNotes: MutableMap<Pair<Int, Int>, List<Note>> = HashMap()
    /** The hits the last take added, as (scene, lane, step). */
    private var takeHits: MutableList<Triple<Int, Int, Int>> = ArrayList()
    /** The notes there before that the last take replaced (the same key played on them), by (scene, track): « Refaire » gives them back. */
    private var takeReplaced: MutableMap<Pair<Int, Int>, List<Note>> = HashMap()
    /** The hits there before whose strength the last take changed, by (scene, lane, step): « Refaire » gives them back. */
    private var takeReplacedHits: MutableMap<Triple<Int, Int, Int>, com.pocketstudio.model.Hit> = HashMap()
    /** The project when the last take began (Refaire of a 303 take puts its curves back). */
    private var takeStartProject: Project? = null
    private var takeMetronomeOn = false
    private var takeAcidRecord = false
    /** Keys pressed during the take, and those it could not keep with why (the first few): its journal line. */
    private var takeKeys = 0
    /** The take played a hit inside a triplet already there, which plays it. */
    private var takeCovered = false
    private val takeDrops = ArrayList<String>()

    /**
     * What the last take heard and kept, as its journal line says (« Prise clavier : 4 touches,
     * 4 notes »; a key it could not keep, with why and where): a take that keeps nothing of keys
     * played is told apart from one where nothing was played. Null before the first take.
     */
    var lastTakeReport: String? = null
        private set
    private var takeWatch: kotlinx.coroutines.Job? = null

    /**
     * « ● Enregistrer » in an editor (also the top bar's ● outside the Audio tab): a take of
     * [source] starts (stopped: after the count-in, the shown part looping; the metronome on, as
     * Réglages says) or the one recording ends and says what it wrote. A take done and not yet
     * kept is kept first.
     */
    fun recordTake(source: com.pocketstudio.app.record.TakeSource, melody: Boolean = false) {
        if (_recording.value) {
            stopRecordingTake()
            if (takeStartedPlay && _transport.value.playing) togglePlay()
            return
        }
        if (_audioRecording.value != null || performanceTaking) return
        keepNoteTake()
        takeSpreads = melody
        _takeEmpty.value = false
        takeNotes = HashMap()
        takeHits = ArrayList()
        takeReplaced = HashMap()
        takeReplacedHits = HashMap()
        takeGestures.clear()
        _takeCanUndo.value = false
        takeKeys = 0
        takeCovered = false
        takeDrops.clear()
        takeStartProject = project.value
        // The metronome during the take (Réglages › Son), given back as it was at its end.
        takeMetronomeOn = !_transport.value.metronome && com.pocketstudio.app.settings.SettingsStore.state.value.metronomeInTakes
        if (takeMetronomeOn) toggleMetronome()
        takeAcidRecord = source == com.pocketstudio.app.record.TakeSource.ACID && !_automationRecord.value
        if (takeAcidRecord) _automationRecord.value = true
        toggleRecord(notes = source == com.pocketstudio.app.record.TakeSource.KEYS)
        if (!_recording.value) {
            endTakeExtras()
            return
        }
        val counting = NativeEngine.isAvailable && NativeEngine.playPosition() < 0
        _noteTake.value = com.pocketstudio.app.record.NoteTakeUi(source, if (counting) com.pocketstudio.app.record.TakePhase.COUNT_IN else com.pocketstudio.app.record.TakePhase.RECORDING, beatsLeft = if (counting) project.value.beatsPerBar else 0)
        watchTake()
    }

    /** The count-in counted down beat by beat (« 4 · 3 · 2 · 1 »), then the take records. */
    private fun watchTake() {
        takeWatch?.cancel()
        if (!NativeEngine.isAvailable) return
        takeWatch = viewModelScope.launch {
            while (_recording.value) {
                val ui = _noteTake.value ?: break
                val pos = NativeEngine.playPosition()
                val next = if (pos < 0 && _transport.value.playing) {
                    ui.copy(phase = com.pocketstudio.app.record.TakePhase.COUNT_IN, beatsLeft = kotlin.math.ceil(-pos / 4.0).toInt().coerceAtLeast(1))
                } else {
                    ui.copy(phase = com.pocketstudio.app.record.TakePhase.RECORDING, beatsLeft = 0)
                }
                if (next != ui) _noteTake.value = next
                kotlinx.coroutines.delay(40)
            }
        }
    }

    /** The metronome and the 303's recording back as they were before the take. */
    private fun endTakeExtras() {
        if (takeMetronomeOn && _transport.value.metronome) toggleMetronome()
        takeMetronomeOn = false
        if (takeAcidRecord) _automationRecord.value = false
        takeAcidRecord = false
        takeWatch?.cancel()
    }

    /** The take just ended ([stopRecordingTake]): what it wrote, and the choice that follows. */
    private fun takeEnded(before: Project?) {
        val ui = _noteTake.value ?: return
        endTakeExtras()
        takeGestures.clear()
        _takeCanUndo.value = false
        val notes = takeNotes.values.sumOf { it.size }
        val moves = ui.source == com.pocketstudio.app.record.TakeSource.ACID && before != null && before.automation != project.value.automation
        val report = "Prise ${ui.source.name.lowercase()} : $takeKeys touches, $notes notes, ${takeHits.size} coups" +
            if (takeDrops.isEmpty()) "" else " (non gardé : ${takeDrops.joinToString("; ")})"
        lastTakeReport = report
        AppLog.add(report)
        if (notes == 0 && takeHits.isEmpty() && !moves) {
            // Nothing played: no card to answer, a short line where the take was (not a window).
            _noteTake.value = null
            if (takeReplacedHits.isNotEmpty() || takeCovered) {
                // C18T-80: hits were played, all on hits already there: said so, not « Rien n'a été joué ».
                _notice.value = tr("Ta prise n'a ajouté aucun coup : la grille avait déjà ceux que tu as joués.")
                com.pocketstudio.app.report.Journal.action("Prise sans coup neuf")
                return
            }
            _takeEmpty.value = true
            // Audit ultra round 1 (n° 31, seat C c): said a moment, then gone (it stayed on every screen).
            takeEmptyJob?.cancel()
            takeEmptyJob = viewModelScope.launch { kotlinx.coroutines.delay(TAKE_EMPTY_MS); _takeEmpty.value = false }
            com.pocketstudio.app.report.Journal.action(if (takeKeys == 0) "Prise vide : rien n'a été joué" else "Prise vide : $takeKeys touches non gardées")
            return
        }
        _noteTake.value = ui.copy(phase = com.pocketstudio.app.record.TakePhase.DONE, beatsLeft = 0, notes = notes, hits = takeHits.size, moves = moves)
        showTheTakesPart()
    }

    /**
     * Audit ultra round 4 (T4-26, CI 243 JourneyTest « the take's notes: [] »): the notes go to the part heard (the song
     * playing another part than the one shown), and the screen kept showing the part without them: « 4 notes » said,
     * none seen. The part that got them all is shown (the song plays on; its edits wait for that part's turn as when
     * staying on a part). Notes spread over several parts (the take crossed a part change): the screen stays.
     */
    private fun showTheTakesPart() {
        val scenes = takeNotes.filterValues { it.isNotEmpty() }.keys.map { it.first }.toSet() + takeHits.map { it.first }
        val only = scenes.singleOrNull() ?: return
        if (only != project.value.scene && only in project.value.allScenes.indices) showSceneToEdit(only)
    }

    /** « Garder »: the take stays as it is (it already is in the project); the card goes. */
    fun keepNoteTake() {
        if (_noteTake.value?.phase == com.pocketstudio.app.record.TakePhase.DONE) _noteTake.value = null
    }

    /** The song shown is another one (a version put back): the take before it has nothing to redo or take out there. */
    private fun dropTakeCard() {
        keepNoteTake()
        takeNotes = HashMap()
        takeHits = ArrayList()
        takeReplaced = HashMap()
        takeReplacedHits = HashMap()
    }

    /** The tracks of [p] on screen, as [trackLives] names them (the first one, hidden, is not there). */
    private fun trackKeys(p: Project): Set<String> =
        p.instrumentTracks.filterNot { it.id == 0 && p.firstTrackDeleted }.map { TrackLives.instrument(it.id) }.toSet() +
            p.audioTracks.map { TrackLives.audio(it.id) }

    /** The track [key] named when it was [life] is still there (deleted since, or its number on another track: false). */
    private fun stillThere(key: String, life: Long): Boolean = trackLives.of(key) == life && key in trackKeys(project.value)

    /** The tracks of [before] that are no longer there (↶, ↷, a version put back). */
    private fun forgetGoneTracks(before: Project) {
        val left = project.value.instrumentTracks.map { it.id }
        before.instrumentTracks.forEach { if (it.id !in left) forgetPlayedOn(it.id) }
        trackLives.moved(trackKeys(before), trackKeys(project.value))
    }

    /**
     * Track [id] goes: its number may come back on a new track, so nothing played on it is kept for later
     * (« Garder », and the take's « Refaire » or « Enlever »). The take keeps what it wrote elsewhere.
     */
    private fun forgetPlayedOn(id: Int) {
        nowToKeep(keys = played.forgetTrack(id) && _canKeepKeys.value, pads = _canKeepPads.value)
        heldNotes.values.removeAll { it.track == id }
        takeReplaced.keys.removeAll { it.second == id }
        takeGestures.removeAll { it is TakeGesture.Key && it.id == id }
        if (!takeNotes.keys.removeAll { it.second == id }) return
        val ui = _noteTake.value ?: return
        if (ui.running) return takeCounted()
        if (takeNotes.values.all { it.isEmpty() } && takeHits.isEmpty() && !ui.moves) return dropTakeCard()
        _noteTake.value = ui.copy(notes = takeNotes.values.sumOf { it.size })
    }

    /** The take's notes [transform]ed where they are (one undo step, [key] gathers the strengths). */
    private fun editTakeNotes(key: String?, transform: (Note, Int) -> Note) {
        val p = project.value
        val updated = HashMap<Pair<Int, Int>, List<Note>>()
        session.edit(key) { q ->
            var out = q
            takeNotes.forEach { (where, notes) ->
                val (scene, id) = where
                if (out.instrumentTracks.none { it.id == id } || scene !in out.allScenes.indices) return@forEach
                out = inScene(out, scene) { r ->
                    val t = r.track(id)
                    val ticks = t.notes.ticks
                    val mine = notes.toMutableList()
                    val next = mutableListOf<Note>()
                    val clip = t.notes.copy(notes = t.notes.notes.map { n ->
                        val i = mine.indexOf(n)
                        if (i < 0) n else transform(n, ticks).also { mine.removeAt(i); next += it }
                    })
                    updated[where] = next
                    r.withTrack(t.copy(notes = clip.sanitized()))
                }
            }
            out
        }
        if (project.value === p) return
        takeNotes = HashMap(updated)
        pushTakeNotes(updated.keys)
    }

    /**
     * « Remettre en rythme »: the take's notes onto the sixteenths by [strength] (0.5, 0.75, 1),
     * from where they were played (nothing is lost: [takeAsPlayed] brings them back). One undo step.
     */
    fun takeInTime(strength: Float = 1f) {
        val ui = _noteTake.value?.takeIf { it.phase == com.pocketstudio.app.record.TakePhase.DONE && it.canPutInTime } ?: return
        editTakeNotes("take-in-time") { n, ticks -> n.inTime(NoteClip.TICKS_PER_STEP, strength, ticks) }
        _noteTake.value = ui.copy(strength = strength, tuned = true)
    }

    /** « Comme joué »: the take's notes back where they were played. One undo step. */
    fun takeAsPlayed() {
        val ui = _noteTake.value?.takeIf { it.phase == com.pocketstudio.app.record.TakePhase.DONE } ?: return
        editTakeNotes("take-in-time") { n, _ -> n.played?.let { at -> n.copy(start = at, played = null) } ?: n }
        _noteTake.value = ui.copy(strength = null)
    }

    /**
     * « Refaire »: what the take wrote goes (one undo step) and a new take of the same kind starts
     * at once, with its count-in. « Enlever » for what « Garder ce que je viens de jouer » kept.
     */
    fun redoTake() {
        val ui = _noteTake.value?.takeIf { it.phase == com.pocketstudio.app.record.TakePhase.DONE } ?: return
        removeTake()
        _noteTake.value = null
        if (ui.source != com.pocketstudio.app.record.TakeSource.CAPTURE) recordTake(ui.source, takeSpreads)
    }

    private fun removeTake() {
        val acidBefore = takeStartProject?.takeIf { _noteTake.value?.moves == true }
        val hits = takeHits.toList()
        val replaced = takeReplaced
        val replacedHits = takeReplacedHits
        session.edit { q ->
            var out = q
            (takeNotes.keys + replaced.keys).forEach { where ->
                val (scene, id) = where
                if (out.instrumentTracks.none { it.id == id } || scene !in out.allScenes.indices) return@forEach
                out = inScene(out, scene) { r ->
                    val t = r.track(id)
                    val mine = takeNotes[where].orEmpty().toMutableList()
                    // The take's notes go; the ones it had replaced come back.
                    val kept = t.notes.notes.filter { n -> !mine.remove(n) }
                    val back = replaced[where].orEmpty().filter { it !in kept }
                    r.withTrack(t.copy(notes = t.notes.copy(notes = kept + back).sanitized()))
                }
            }
            (hits.map { it.first } + replacedHits.keys.map { it.first }).distinct().forEach { scene ->
                if (scene !in out.allScenes.indices) return@forEach
                out = inScene(out, scene) { r ->
                    var d = r.drums
                    hits.filter { it.first == scene }.forEach { (_, lane, step) -> d.lanes.getOrNull(lane)?.let { l -> d = d.copy(lanes = d.lanes.toMutableList().also { it[lane] = l.copy(hits = l.hits - step) }) } }
                    replacedHits.filterKeys { it.first == scene }.forEach { (k, hit) ->
                        d.lanes.getOrNull(k.second)?.let { l -> d = d.copy(lanes = d.lanes.toMutableList().also { it[k.second] = l.copy(hits = l.hits + (k.third to hit)) }) }
                    }
                    r.copy(drums = d)
                }
            }
            if (acidBefore != null) out = out.copy(automation = acidBefore.automation)
            out
        }
        val scenes = takeNotes.keys + replaced.keys
        takeNotes = HashMap()
        takeHits = ArrayList()
        takeReplaced = HashMap()
        takeReplacedHits = HashMap()
        pushTakeNotes(scenes)
        if ((hits.isNotEmpty() || replacedHits.isNotEmpty()) && NativeEngine.isAvailable) {
            (hits.map { it.first } + replacedHits.keys.map { it.first }).distinct().forEach { scene ->
                // A track muted in the song part playing now stays silent: what it holds goes with the next part.
                if (playsNow(LiveSlots.DRUMS, scene) || (scene == project.value.scene && !waitsFor(LiveSlots.DRUMS))) {
                    val drums = project.value.sceneView(scene).drums
                    drums.lanes.forEachIndexed { lane, l -> for (s in 0 until drums.engineReach) pushHitNow(lane, s, l.hits[s], loopOf(drums, lane)) }
                }
            }
        }
        if (acidBefore != null) pushAutomation()
    }

    /** Notes of tracks in scenes changed by a take to the engine, where it plays them now. */
    private fun pushTakeNotes(keys: Collection<Pair<Int, Int>>) {
        val p = project.value
        keys.forEach { (scene, id) ->
            if (p.instrumentTracks.none { it.id == id } || scene !in p.allScenes.indices) return@forEach
            val clip = p.sceneView(scene).track(id).notes
            if (playsNow(LiveSlots.INST + id, scene)) pushNotesNow(clip, id) else if (scene == p.scene) pushNotes(clip, id)
        }
    }

    /** A note written by the take recording now (see [recordNoteOff]). */
    private fun noteTaken(scene: Int, id: Int, note: Note) {
        if (_noteTake.value == null) return
        val key = scene to id
        takeNotes[key] = (takeNotes[key] ?: emptyList()) + note
        takeCounted()
    }

    /** Round 3, n° 37: the take says what it has written so far (« Ta prise : 3 notes »), seen and heard while it records. */
    private fun takeCounted() {
        val ui = _noteTake.value?.takeIf { it.running }
        _takeCanUndo.value = ui != null && takeGestures.isNotEmpty()
        ui ?: return
        _noteTake.value = ui.copy(notes = takeNotes.values.sumOf { it.size }, hits = takeHits.size)
    }

    /** SONS-56: takes back the last note or hit the take recording now wrote (not written yet). */
    fun undoLastTakeGesture() {
        if (_noteTake.value?.running != true) return
        when (val g = takeGestures.removeLastOrNull() ?: return) {
            is TakeGesture.Key -> {
                val key = g.scene to g.id
                if (project.value.instrumentTracks.any { it.id == g.id } && g.scene in project.value.allScenes.indices) {
                    session.editQuietly { p ->
                        inScene(p, g.scene) { q ->
                            val t = q.track(g.id)
                            val rest = t.notes.notes.toMutableList().also { it.remove(g.note) }
                            q.withTrack(t.copy(notes = t.notes.copy(notes = rest + g.gone.filter { it !in rest }).sanitized()))
                        }
                    }
                }
                takeNotes[key] = takeNotes[key].orEmpty().toMutableList().also { it.remove(g.note) }
                if (g.replaced.isNotEmpty()) takeReplaced[key] = takeReplaced[key].orEmpty().toMutableList().also { l -> g.replaced.forEach { l.remove(it) } }
                pushTakeNotes(listOf(key))
            }
            is TakeGesture.Pad -> {
                val (scene, lane, step) = g.where
                if (scene in project.value.allScenes.indices) {
                    session.editQuietly { p ->
                        inScene(p, scene) { q ->
                            val l = q.drums.lanes.getOrNull(lane) ?: return@inScene q
                            val hits = if (g.old == null) l.hits - step else l.hits + (step to g.old)
                            q.copy(drums = q.drums.copy(lanes = q.drums.lanes.toMutableList().also { it[lane] = l.copy(hits = hits) }))
                        }
                    }
                }
                if (g.old == null) takeHits.remove(g.where)
                if (g.firstReplace) takeReplacedHits.remove(g.where)
                if (playsNow(LiveSlots.DRUMS, scene) && NativeEngine.isAvailable) {
                    val drums = project.value.sceneView(scene).drums
                    val hits = drums.lanes[lane].hits
                    for (s in 0 until drums.engineReach) pushHitNow(lane, s, hits[s], loopOf(drums, lane))
                }
            }
        }
        _takeCanUndo.value = takeGestures.isNotEmpty()
        takeCounted()
    }

    /** One gesture a take wrote, in the order played: what [undoLastTakeGesture] takes back. */
    private sealed interface TakeGesture {
        /** A note written; [gone]: the notes it took the place of; [replaced]: those of them there before the take. */
        data class Key(val scene: Int, val id: Int, val note: Note, val gone: List<Note>, val replaced: List<Note>) : TakeGesture
        /** A pad hit at [where]; [old]: the hit there before (null: none); [firstReplace]: it put [old] aside for « Refaire ». */
        data class Pad(val where: Triple<Int, Int, Int>, val old: com.pocketstudio.model.Hit?, val firstReplace: Boolean) : TakeGesture
    }

    private val takeGestures = ArrayList<TakeGesture>()
    private val _takeCanUndo = MutableStateFlow(false)
    /** The take recording now has a gesture [undoLastTakeGesture] can take back. */
    val takeCanUndo: StateFlow<Boolean> = _takeCanUndo.asStateFlow()


    /** A hit added by the take recording now (see [recordPad]). */
    private fun hitTaken(scene: Int, lane: Int, step: Int) {
        if (_noteTake.value == null) return
        takeHits += Triple(scene, lane, step)
        takeCounted()
    }

    // « Garder ce que je viens de jouer »: the keys and pads played lately, recording or not.

    /** The last notes and hits played (a ring made once, see [com.pocketstudio.model.PlayedMemory]). */
    private val played = com.pocketstudio.model.PlayedMemory()
    private val _canKeepPlayed = MutableStateFlow(false)
    /** Something was played lately that « Garder ce que je viens de jouer » can keep. */
    val canKeepPlayed: StateFlow<Boolean> = _canKeepPlayed.asStateFlow()
    private val _canKeepKeys = MutableStateFlow(false)
    /** T17-92: the same for the keys alone (the Clavier's bar), and for the pads alone (Rythme's). */
    val canKeepKeys: StateFlow<Boolean> = _canKeepKeys.asStateFlow()
    private val _canKeepPads = MutableStateFlow(false)
    val canKeepPads: StateFlow<Boolean> = _canKeepPads.asStateFlow()
    private val _keptLoop = MutableStateFlow<Pair<Int, Int>?>(null)
    /** T17-94: the loop's bars before and after the last « Garder ce que je viens de jouer », when it grew (null: it did not). */
    val keptLoop: StateFlow<Pair<Int, Int>?> = _keptLoop.asStateFlow()

    private fun nowToKeep(keys: Boolean, pads: Boolean) {
        if (_canKeepKeys.value != keys) _canKeepKeys.value = keys
        if (_canKeepPads.value != pads) _canKeepPads.value = pads
        if (_canKeepPlayed.value != (keys || pads)) _canKeepPlayed.value = keys || pads
    }

    /** Tests: the clock the memory reads, in sixteenths (null: the transport's or the wall's). */
    internal var playedClockForTest: Double? = null
    private var wallAt = android.os.SystemClock.uptimeMillis()
    private var wallSteps = 0.0
    private var wallTempo = 0.0

    /**
     * The wall's clock while nothing plays, in sixteenths. C18T-80: a tempo change only counts from
     * where it comes (what was played before stays where it was); [wallTempo] is the tempo since [wallAt].
     */
    @Synchronized  // the cell's microphone reads it from its own thread
    private fun wallClock(): Double {
        val now = android.os.SystemClock.uptimeMillis()
        val tempo = project.value.tempoBpm
        if (wallTempo != tempo) {
            if (wallTempo > 0) wallSteps += (now - wallAt) / 1000.0 * wallTempo / 15.0
            wallAt = now
            wallTempo = tempo
        }
        return wallSteps + (now - wallAt) / 1000.0 * tempo / 15.0
    }

    /** Where a key or pad is played on the memory's clock: the music's while it plays, else the wall's at the tempo. */
    private fun playedClock(): Double {
        playedClockForTest?.let { return it }
        if (_transport.value.playing && NativeEngine.isAvailable) {
            val latencyMs = Metrics.streamInfo.value.outputLatencyMs.takeIf { it > 0 } ?: 0.0
            return NativeEngine.transportPosition() - latencyMs / 1000.0 * project.value.tempoBpm / 15.0
        }
        return wallClock()
    }

    /**
     * The clock changes (play, stop) and was at [at] ([playedClock] just before): the memory starts
     * counting on the new one. T17-02: what was just played can still be kept.
     */
    private fun playedClockChanged(playing: Boolean, at: Double) = played.newEpoch(playing, at)

    /** A take writes what is played by itself: the memory lets go, or « Garder » would write it twice. */
    private fun takenElsewhere(): Boolean {
        if (!_recording.value) return false
        if (!played.isEmpty) played.clear()
        nowToKeep(keys = false, pads = false)
        return true
    }

    private fun playedNoteOn(id: Int, pitch: Int, velocity: Float) {
        if (takenElsewhere()) return
        played.noteOn(id, pitch, velocity, playedClock())
        nowToKeep(keys = true, pads = _canKeepPads.value)
    }

    private fun playedNoteOff(id: Int, pitch: Int) = played.noteOff(id, pitch, playedClock())

    private fun playedPad(lane: Int, velocity: Float) {
        if (takenElsewhere()) return
        played.pad(lane, velocity, playedClock())
        nowToKeep(keys = _canKeepKeys.value, pads = true)
    }

    /**
     * « Garder ce que je viens de jouer »: the last [com.pocketstudio.model.PlayedMemory.BARS] bars
     * played on the keys and pads (recorded or not) go into the shown part, each note on the track
     * it was played on, as it was played (one undo step); the card then offers « Remettre en rythme ».
     */
    fun keepPlayed() = keepPlayed(null)

    private fun barsOf(steps: Int, stepsPerBar: Int): Int = (steps + stepsPerBar - 1) / stepsPerBar.coerceAtLeast(1)

    /**
     * Audit ultra round 1 (n° 31, seat F a): from an editor's record bar only what is played there
     * is kept: the Clavier's keys ([com.pocketstudio.app.record.TakeSource.KEYS]) without a pad hit
     * touched on Rythme before, Rythme's pads without the keys; null: both.
     */
    fun keepPlayed(source: com.pocketstudio.app.record.TakeSource?) {
        if (_recording.value || _audioRecording.value != null || performanceTaking) return
        keepNoteTake()
        val p = project.value
        val keys = source != com.pocketstudio.app.record.TakeSource.PADS
        val pads = source != com.pocketstudio.app.record.TakeSource.KEYS && source != com.pocketstudio.app.record.TakeSource.ACID
        val capture = played.capture(playedClock(), com.pocketstudio.model.PlayedMemory.BARS, p.stepsPerBar, keys = keys, pads = pads)
        if (capture.isEmpty) {
            nowToKeep(keys = _canKeepKeys.value && !keys, pads = _canKeepPads.value && !pads)
            _notice.value = tr("Rien à garder : joue quelques notes d'abord.")
            return
        }
        val scene = p.scene
        val added = HashMap<Pair<Int, Int>, List<Note>>()
        val hits = ArrayList<Triple<Int, Int, Int>>()
        val grown = HashMap<Int, Pair<Int, Int>>()
        session.edit { q ->
            var out = q
            capture.notes.map { it.track }.distinct().forEach { id ->
                if (out.instrumentTracks.none { it.id == id }) return@forEach
                val t = out.track(id)
                val next = t.notes.withCaptured(capture, id, out.stepsPerBar) ?: return@forEach
                if (next.steps > t.notes.steps) grown[id] = barsOf(t.notes.steps, out.stepsPerBar) to barsOf(next.steps, out.stepsPerBar)
                val left = t.notes.notes.toMutableList()
                added[scene to id] = next.notes.filter { n -> !left.remove(n) }
                out = out.withTrack(t.copy(notes = next))
            }
            out.drums.withCaptured(capture, out.stepsPerBar)?.let { d ->
                d.lanes.forEachIndexed { lane, l -> l.hits.keys.filter { it !in out.drums.lanes[lane].hits }.forEach { hits += Triple(scene, lane, it) } }
                out = out.copy(drums = d)
            }
            out
        }
        played.clear(keys, pads)
        nowToKeep(keys = _canKeepKeys.value && !keys, pads = _canKeepPads.value && !pads)
        if (capture.hits.isNotEmpty() && hits.isEmpty() && added.values.all { it.isEmpty() }) {
            // C18T-80: every hit was there already: said, no card to answer.
            keepNoteTake()
            _notice.value = tr("Ta prise n'a ajouté aucun coup : la grille avait déjà ceux que tu as joués.")
            return
        }
        // The track shown is the one whose loop the user sees; else the longest that grew.
        _keptLoop.value = grown[track] ?: grown.values.maxByOrNull { it.second }
        takeNotes = added
        takeHits = hits
        takeReplaced = HashMap()
        takeReplacedHits = HashMap()
        takeStartProject = p
        pushTakeNotes(added.keys)
        if (hits.isNotEmpty() && NativeEngine.isAvailable) pushDrumPattern(project.value.drums)
        AppLog.add("Garder ce que je viens de jouer : ${added.values.sumOf { it.size }} notes, ${hits.size} coups")
        _noteTake.value = com.pocketstudio.app.record.NoteTakeUi(
            com.pocketstudio.app.record.TakeSource.CAPTURE, com.pocketstudio.app.record.TakePhase.DONE,
            notes = added.values.sumOf { it.size }, hits = hits.size,
        )
    }

    // --- Sound library: built-in sounds, favourites, random ---------------------------------------

    private val favoritesFile = com.pocketstudio.model.FavoritesFile(File(app.filesDir, "favorites.json"))
    private val _favorites = MutableStateFlow(
        favoritesFile.load().let { loaded ->
            // Unreadable: set aside, never written over by the next favourite; and said.
            loaded.setAside?.let { aside ->
                AppLog.add("Favoris illisibles, mis de côté : $aside")
                _notice.value = tr("Tes favoris n'ont pas pu être relus. Le fichier est mis de côté (%s) et une nouvelle liste commence.", aside)
            }
            if (!favoritesFile.writable) {
                AppLog.add("Favoris illisibles, pas mis de côté")
                _notice.value = tr("Tes favoris n'ont pas pu être relus : le fichier est gardé tel quel et les nouveaux favoris ne seront pas enregistrés.")
            }
            loaded.favorites
        },
    )
    /** The user's own sounds, shared by every project. */
    val favorites: StateFlow<Favorites> = _favorites.asStateFlow()

    private val favoritesWriter = kotlinx.coroutines.sync.Mutex()
    /** The favourites before and just after the last delete (or replacing rename), for "Annuler". */
    private var favoritesDelete: Pair<Favorites, Favorites>? = null

    private fun editFavorites(transform: (Favorites) -> Favorites) {
        val next = transform(_favorites.value).sanitized()
        // C18-rythme-169: a sound deleted or renamed still counts as the name the app gave its tracks.
        rememberGiven(keptNames(_favorites.value) - keptNames(next))
        _favorites.value = next
        viewModelScope.launch(Dispatchers.IO) {
            // One write at a time, always of the latest list: an older one can never land last.
            favoritesWriter.withLock {
                runCatching { favoritesFile.save(_favorites.value) }.onFailure {
                    AppLog.add("Favoris non enregistrés : ${it.message}")
                    // C18-fichiers-36: « Son gardé » is no longer true (unreadable favourites, never written over, included).
                    // Said after the « gardé » of the touch that asked for it, however fast the write failed.
                    viewModelScope.launch(Dispatchers.Main) {
                        _notice.value = tr("Tes favoris n'ont pas pu être écrits sur le téléphone (la place manque peut-être) : ils seront perdus à la fermeture de l'appli.")
                    }
                }
            }
        }
    }

    private fun <T> addFavorite(list: List<T>, add: () -> Favorites) {
        if (list.size >= Favorites.MAX) {
            _notice.value = tr("Tu as déjà %d favoris de ce son : supprime-en un pour en garder un nouveau.", Favorites.MAX)
            return
        }
        editFavorites { add() }
    }

    fun saveSynthFavorite(name: String? = null) = keepSynthSound(track, name)
    fun savePlaitsFavorite(name: String? = null) = keepPlaitsSound(track, name)
    fun saveAcidFavorite(name: String? = null) = keepAcidSound(name)

    private fun deleteFavorite(name: String, transform: (Favorites) -> Favorites) {
        val before = _favorites.value
        editFavorites(transform)
        favoritesDelete = before to _favorites.value
        _notice.value = tr("Favori « %s » supprimé.", name)
    }
    fun deleteSynthFavorite(i: Int) = _favorites.value.synth.getOrNull(i)?.let { deleteFavorite(it.name) { f -> f.copy(synth = f.synth.filterIndexed { k, _ -> k != i }) } }
    fun deletePlaitsFavorite(i: Int) = _favorites.value.plaits.getOrNull(i)?.let { deleteFavorite(it.name) { f -> f.copy(plaits = f.plaits.filterIndexed { k, _ -> k != i }) } }
    fun deleteAcidFavorite(i: Int) = _favorites.value.acid.getOrNull(i)?.let { deleteFavorite(it.name) { f -> f.copy(acid = f.acid.filterIndexed { k, _ -> k != i }) } }
    /**
     * Takes the last delete back, and only it (L-C3): what was kept or renamed since stays. A full list loses none of
     * its sounds: the deleted one stays out, and it is said.
     */
    fun undoFavoriteDelete() {
        val (before, after) = favoritesDelete ?: return
        favoritesDelete = null
        val now = _favorites.value
        val back = Favorites(
            undoneDelete(before.synth, after.synth, now.synth),
            undoneDelete(before.plaits, after.plaits, now.plaits),
            undoneDelete(before.acid, after.acid, now.acid),
        )
        if (maxOf(back.synth.size, back.plaits.size, back.acid.size) > Favorites.MAX) {
            _notice.value = tr("Tu as déjà %d favoris de ce son : supprime-en un pour en garder un nouveau.", Favorites.MAX)
            return
        }
        editFavorites { back }
        _notice.value = null
    }

    /** [now] with what went from [before] to [after] back at its place, under a free name when its own was taken since. */
    private fun <T> undoneDelete(before: List<NamedSound<T>>, after: List<NamedSound<T>>, now: List<NamedSound<T>>): List<NamedSound<T>> {
        // A replacing rename put its new sound in [after]: it goes as the two come back.
        val out = (now - (after - before.toSet()).toSet()).toMutableList()
        before.forEachIndexed { i, s ->
            if (s in after) return@forEachIndexed
            val names = out.map { it.name }
            // Short enough for the number to stay within a kept sound's name.
            val name = if (s.name in names) com.pocketstudio.model.MySounds.freeName(s.name.take(Favorites.NAME_MAX - 4), names) else s.name
            out.add(i.coerceAtMost(out.size), s.copy(name = name))
        }
        return out
    }
    val canUndoFavoriteDelete get() = favoritesDelete != null

    fun randomSynth() = applySynthPreset(SoundLibrary.randomSynth(), hear = true)

    fun applyPlaits(patch: PlaitsPatch, name: String? = null) {
        if (refusedFrozen(track)) return
        playPlaits(patch, name)
        if (name != null) saidDone(tr("Nouveau son : %s", com.pocketstudio.model.DefaultNames.shown(name)))
    }

    /** The track shown plays the Plaits sound [patch], whatever it played (C18-rythme-152), heard at once when stopped (131). */
    private fun playPlaits(patch: PlaitsPatch, name: String?, key: String? = null) {
        val other = currentTrack.engine != InstrumentTrack.ENGINE_PLAITS || currentTrack.instrument != null
        editTrack(key) {
            it.copy(plaits = patch.sanitized(), engine = InstrumentTrack.ENGINE_PLAITS, instrument = null, name = name?.let { n -> followingName(it, n) } ?: it.name)
        }
        pushPlaits()
        if (other) {
            pushInstrument()
            pushSampled()
            pushMulti()
            releaseUnusedFonts()
            freeMulti()
        }
        if (NativeEngine.isAvailable && !_transport.value.playing) {
            viewModelScope.launch {
                kotlinx.coroutines.delay(30)
                if (NativeEngine.isAvailable) previewNote(60)  // hear it right away
            }
        }
    }

    fun randomPlaits() = applyPlaits(SoundLibrary.randomPlaits().copy(level = currentTrack.plaits.level))

    fun applyAcidSound(sound: AcidSound) {
        session.edit { p -> p.copy(acid = p.acid.copy(sound = sound.sanitized())) }
        if (NativeEngine.isAvailable) project.value.acid.sound.values().forEachIndexed { i, v -> NativeEngine.setAcidParam(i, v) }
    }

    /** New character, same tuning and volume. */
    /** Lot RESTES, R3 (B4): the bench seeds the acid draw so a replay makes the same song; the app keeps its randomness. */
    internal var acidRandomForTest: kotlin.random.Random? = null
    fun randomAcid() = applyAcidSound(SoundLibrary.randomAcid(acidRandomForTest ?: kotlin.random.Random.Default, keep = project.value.acid.sound))

    private fun pushSynth(patch: SynthPatch, id: Int = track) {
        if (!NativeEngine.isAvailable) return
        patch.sanitized().values.forEachIndexed { i, v -> NativeEngine.setSynthParam(i, v, id) }
    }

    // --- Acid bass -------------------------------------------------------------------------

    private val _selectedAcidStep = MutableStateFlow(0)
    val selectedAcidStep: StateFlow<Int> = _selectedAcidStep.asStateFlow()

    fun selectAcidStep(step: Int) {
        _selectedAcidStep.value = step
    }

    /** New random line (locked steps kept). */
    /** Pattern length in bars (1 bar = 16 steps): the end of a longer line is kept when shortening. */
    fun setAcidBars(bars: Int) {
        session.edit { p -> p.copy(acid = p.acid.copy(length = bars * AcidPattern.STEPS_PER_PAGE).sanitized()) }
        if (_selectedAcidStep.value >= project.value.acid.length) _selectedAcidStep.value = 0
        pushAcid(project.value.acid)
        sendSongPlaces()
    }

    /** Copies bar [from] onto bar [to] (0-based), the usual way to build a longer line. */
    fun copyAcidPage(from: Int, to: Int) {
        session.edit { p -> p.copy(acid = p.acid.copyPage(from, to)) }
        pushAcid(project.value.acid)
    }

    fun generateAcid() {
        val before = project.value.acid
        // In the song's key (and with its style's feel), as the assistant's generator: no wrong note.
        session.edit { it.copy(acid = com.pocketstudio.model.WizardAcid.generateFor(it)) }
        pushAcid(project.value.acid)
        // T17-42: a line was written there: said replaced, with « Annuler ».
        if (before.steps.take(before.length).any { it.gate } && project.value.acid != before) saidDone(tr("Nouveau pattern : il remplace l'ancien."))
    }

    fun editAcidStep(transform: (AcidStep) -> AcidStep) {
        val index = _selectedAcidStep.value
        session.edit { p -> p.copy(acid = p.acid.withStep(index, transform(p.acid.steps[index]))) }
        if (NativeEngine.isAvailable && !waitsFor(LiveSlots.ACID)) NativeEngine.setAcidStep(index, project.value.acid.steps[index].pack())
    }

    fun toggleAcidLock() {
        val index = _selectedAcidStep.value
        session.edit { p ->
            val locked = p.acid.locked.let { if (index in it) it - index else it + index }
            p.copy(acid = p.acid.copy(locked = locked))
        }
    }

    fun setAcidSound(index: Int, value: Float) {
        session.edit("acid-sound-$index") { p -> p.copy(acid = p.acid.copy(sound = p.acid.sound.with(index, value))) }
        if (NativeEngine.isAvailable) NativeEngine.setAcidParam(index, project.value.acid.sound.values()[index])
        // Turned while the automation records: the gesture goes into a lane of that knob.
        if (index in AutoTarget.ACID_PARAMS) recordAutomation(AutoTarget.acid(index), value.coerceIn(0f, 1f))
    }

    /** A finger on 303 knob [index] or off it: while held, its automation lane lets the finger play it (see [holdSetting]). */
    fun holdAcidKnob(index: Int, held: Boolean) {
        if (index in AutoTarget.ACID_PARAMS) holdSetting(AutoTarget.acid(index), held)
    }

    /**
     * Touch take-over: while a finger holds the control of [target] (a 303 knob now; a fader or an
     * effect's knob later, the Live screen's big controls), no automation lane writes that setting
     * in the engine, so the gesture is heard during the song; let go, the lanes drive it again from
     * the next step. While recording, the gesture is still written into its lane ([recordAutomation]).
     */
    fun holdSetting(target: AutoTarget, held: Boolean) {
        if (!target.isValid) return
        val changed = if (held) heldSettings.add(target) else heldSettings.remove(target)
        if (!changed || !NativeEngine.isAvailable) return
        if (held) NativeEngine.setAutomationHold(target.pack(), true) else releaseHold(target.pack())
    }

    /** The settings a finger holds now (touch take-over). */
    private val heldSettings = HashSet<AutoTarget>()
    internal val heldSettingsForTests: Set<AutoTarget> get() = heldSettings

    fun shiftAcidRoot(semitones: Int) {
        session.edit { p -> p.copy(acid = p.acid.copy(root = p.acid.root + semitones)) }
        if (NativeEngine.isAvailable) NativeEngine.setAcidRoot(project.value.acid.root)
    }

    fun setAcidDensity(density: Float) {
        session.edit("acid-density") { p -> p.copy(acid = p.acid.copy(density = density)) }
    }

    /** The acid line to the engine: its notes (unless [editsWait]), root and knobs ([keep]: knobs left as they are). */
    private fun pushAcid(acid: AcidPattern, keep: Set<Int> = emptySet()) {
        if (!NativeEngine.isAvailable) return
        // Another scene plays (staying on this one during the song): only the sound goes now.
        val notes = !waitsFor(LiveSlots.ACID)
        if (notes) NativeEngine.setAcidLength(acid.length)
        NativeEngine.setAcidRoot(acid.root)
        if (notes) acid.steps.forEachIndexed { i, s -> NativeEngine.setAcidStep(i, s.pack()) }
        // The knobs moved on the Live page stay where the fingers left them (until Stop).
        val moved = if (NativeEngine.isCapturing) emptyMap() else _liveAcid.value
        acid.sound.values().forEachIndexed { i, v -> if (i !in keep) NativeEngine.setAcidParam(i, moved[i] ?: v) }
    }

    /**
     * ▶ / ■, the same on every tab: plays the song from [playFrom] once there is one, unless
     * « ⟳ Partie » loops the scene shown ([listensToSong]); without a song, the scene shown.
     */
    fun togglePlay() {
        auditionStartedPlay = false
        // A few lines a minute at most: what ▶ found, for a bug report saying « ▶ does nothing ».
        AppLog.add(if (_transport.value.playing) "■ (arrêt)" else "▶ (moteur ${if (NativeEngine.isNative) "natif, pas ${NativeEngine.currentStep()}" else if (NativeEngine.isAvailable) "de test" else "absent"})")
        if (_transport.value.playing) {
            toggleTransport(songStep = aloneSongStep())
            if (followOffForNewPart && !_transport.value.playing) { followOffForNewPart = false; _followSong.value = true }
        } else if (playWhenStemsReady && remixStillLoading()) {
            // ▶ again while it waits for the song: the wait is called off.
            cancelPlayWhenStemsReady()
        } else if (remixStillLoading()) {
            // Remix v37.4, n° 1: the engine starts the stems only on a ▶ that finds them in it; a ▶ during the load
            // played silence for good. It waits for the song, says so, and starts by itself once it is ready.
            playWhenStemsReady = true
            AppLog.add("Remix : ▶ attend la fin du chargement")
            _notice.value = tr("Chargement des pistes…")
        } else {
            // A wait left over from a song changed during its load: this ▶ plays, it does not call anything off.
            if (playWhenStemsReady) cancelPlayWhenStemsReady()
            startPlaying(null)
        }
    }

    /** ▶ pressed while the remix's song was still loading: the playback starts once it is in the engine. */
    private var playWhenStemsReady = false

    /** The project's remix song is still being read into the engine (its ▶ would play it never). */
    private fun remixStillLoading(): Boolean =
        NativeEngine.isAvailable && project.value.remix.setId != null && stemsId != project.value.remix.setId && stemsJob?.isActive == true

    /** A ▶ waiting for the song is called off (■, another ▶, the song changed): its « chargement » goes with it. */
    private fun cancelPlayWhenStemsReady() {
        playWhenStemsReady = false
        if (_notice.value == tr("Chargement des pistes…")) _notice.value = null
    }

    /** The song's load ended ([loaded]: in the engine): a ▶ waiting for it starts now. */
    private fun stemsLoadEnded(loaded: Boolean) {
        if (!playWhenStemsReady) return
        playWhenStemsReady = false
        if (_notice.value == tr("Chargement des pistes…")) _notice.value = null
        if (loaded && !_transport.value.playing) startPlaying(null)
    }

    /** ▶ from where it starts: the song from its part ([playFromNow]), else the scene on its own; [countInBars] null: the switch. */
    private fun startPlaying(countInBars: Int?) {
        if (listensToSong) {
            val from = playFromNow()
            playStartsForTest?.add("song $from")
            if (NativeEngine.isAvailable) {
                playSongFrom(from, countInBars)
                return
            }
        }
        partLoopRow = -1
        // CS-9 is « ▶ cette partie »'s alone: the general ▶ (Remix, Rythme…) with « ⟳ Partie » on still loops the scene.
        val wholeRow = partPlayAsked
        partPlayAsked = false
        if (_loopPart.value && wholeRow) {
            val row = longPartRow()
            if (row >= 0) {
                playStartsForTest?.add("part ${project.value.scene} row $row")
                if (NativeEngine.isAvailable) {
                    partLoopRow = row
                    playSongFrom(row, countInBars)
                    return
                }
            }
        }
        if (!listensToSong) playStartsForTest?.add("part ${project.value.scene}")
        heardScene = project.value.scene
        // The scene on its own: song curves hold the value they have where it first plays.
        if (NativeEngine.isAvailable) applySongCurves(project.value, project.value.scene)
        toggleTransport(countInBars, songStep = aloneSongStep())
    }

    /**
     * « ▶ cette partie » (tour 5, chantier 4, Benjamin's 2B): the part open, looped (« ⟳ Partie » on). Looping it (or no
     * song: the part is all that plays), a touch stops; the song playing, the part open takes over and loops.
     */
    fun togglePart() {
        if (_transport.value.playing) {
            // Tour 5, moyens M2: during a take (notes or microphone) it stops, as « ▶ le morceau » does (both show ■).
            val takeOn = _recording.value || _audioRecording.value != null
            if (takeOn || _loopPart.value || project.value.song.isEmpty()) togglePlay() else setLoopPart(true)
            return
        }
        setLoopPart(true)
        partPlayAsked = true
        try { togglePlay() } finally { partPlayAsked = false }
    }

    /** Set by [togglePart] for the start it asks: only « ▶ cette partie » plays a long part's whole song row (CS-9). */
    private var partPlayAsked = false

    /**
     * « ▶ le morceau »: the song, from where ▶ starts it (« Jouer depuis… »; « ⟳ Partie » off). Playing it, a touch
     * stops; a part looping, the song starts again from there. No song yet: the part open, as ▶ always did.
     */
    fun toggleWholeSong() {
        if (_transport.value.playing) {
            if (!_loopPart.value || project.value.song.isEmpty()) {
                togglePlay()
                return
            }
            // Lot RESTES, R1 (C11): a part looping, the song starts again from its start (bar 1, or the part chosen
            // in « Jouer depuis… »), not from where the loop happens to be.
            togglePlay()
        }
        if (project.value.song.isNotEmpty()) loopPartOff()
        // Tour 7, lot 4, D1: the button says the song; a part picked to edit is not where it starts.
        _playFrom.value = playFromChosen.takeIf { it in project.value.song.indices } ?: 0
        playFromByEditing = false
        togglePlay()
        // T12-71: no song yet and « À la fin : arrêter » (the song's loop off): the part open plays once, then stops,
        // as a song does at its end; never a loop without end.
        val p = project.value
        if (p.song.isEmpty() && !p.songLoops && _transport.value.playing && NativeEngine.isAvailable) endAloneAfterOnePass(p.sceneSteps(p.scene))
    }

    private var aloneEndWatch: kotlinx.coroutines.Job? = null

    /** The one pass's end is dropped by any other engine swap (a part picked, a Live row, a stop): its count is no end. */
    private fun dropAloneEnd() {
        aloneEndWatch?.cancel()
        aloneEndWatch = null
        // A song position still on its way ([alignSongPosition]) goes with what it was for.
        if (songMarked) { songMarked = false; NativeEngine.markSong(0, 0) }
    }

    /** Arms the end of the scene playing alone after [steps] steps: the engine stops on that bar line, the app follows. */
    private fun endAloneAfterOnePass(steps: Int) {
        aloneEndWatch?.cancel()
        val seen = NativeEngine.sceneSwaps()
        NativeEngine.armSongEnd(steps)
        aloneEndWatch = viewModelScope.launch {
            while (_transport.value.playing) {
                if (NativeEngine.sceneSwaps() != seen) {
                    songEnded()
                    return@launch
                }
                kotlinx.coroutines.delay(40)
            }
        }
    }

    /** Tests: the count-in (bars) the last start played, engine or not. */
    internal var countInForTest: Int = -1

    /**
     * A MIDI Start ([fromTop]) or Continue from the machine whose clock is followed: never a count-in
     * (it is already on its first beat). Start plays from the top, the song's first part (while
     * playing too: both machines line up again on the 1); Continue carries on from the part it stopped in.
     */
    fun midiStart(fromTop: Boolean) {
        if (_transport.value.playing) {
            if (!fromTop) return
            toggleTransport(songStep = aloneSongStep())
        }
        if (fromTop) _playFrom.value = 0
        startPlaying(countInBars = 0)
    }

    /**
     * The song position a scene played on its own starts with: outside the song once there is one
     * (song curves and song clips wait for it); without a song, song curves follow the bars from
     * the start of playback, as the Automation card says.
     */
    private fun aloneSongStep(): Int = if (project.value.song.isEmpty()) 0 else NativeEngine.OUTSIDE_SONG

    /** Song lanes set to their value on the bar where [scene] first plays in the song (a scene played on its own). */
    private fun applySongCurves(p: Project, scene: Int) = applyAutomationState(p, p.songCurvesAt(scene))

    /**
     * Starts or stops the transport, whatever it plays. Starting: [countInBars] (null: the count-in
     * switch), the first step being song step [songStep] ([NativeEngine.OUTSIDE_SONG]: a scene on its own).
     */
    private fun toggleTransport(countInBars: Int? = null, songStep: Int = NativeEngine.OUTSIDE_SONG) {
        dropAloneEnd(); val t = _transport.value
        val playing = !t.playing
        stopAllArmed = false
        if (!playing) {
            // « ⟳ Partie » the app turned on by itself (a part picked or written in while the song played) ends with the
            // music: ▶ then plays the song again, never that part in a loop (SEA-26). One chosen by hand stays.
            if (_loopArmedBySelf.value) loopPartOff()
            _loopArmedBySelf.value = false
            // ■ ends « Écouter seul » too: the sync below gives the engine the project's mixer back.
            _alone.value?.let { a ->
                _alone.value = null
                aloneCheck?.cancel()
                releaseAlone(a)
            }
            // A take ends before the transport does: its last launches are read while they still count.
            endPerformanceOnStop()
            // So does a cell of the Live that records: kept as if touched again, but nothing starts (C18-live-15).
            endCellRecording(launch = false)
            // Stopped during the song: plain ▶ goes on from the part it stopped in (the song's end sets the start again);
            // « ▶ le morceau » (toggleWholeSong) starts from bar 1 or the « Jouer depuis… » choice (lot RESTES, R1).
            _sessionUi.value.songIndex.takeIf { it >= 0 && _sessionUi.value.removed == null }?.let {
                _playFrom.value = it
                playFromByEditing = false
            }
            _playBar.value = -1
        }
        val playedAt = playedClock()
        _transport.value = t.copy(playing = playing)
        playedClockChanged(playing, playedAt)
        beforeSwap = null
        // The live grid starts from the scene heard (a song part: as it plays it, each track from
        // where it carries on); Stop ends what the Live page did.
        if (playing) {
            val part = _sessionUi.value.songIndex.takeIf { it >= 0 }?.let { project.value.song.getOrNull(it) }
            _liveGrid.value = gridOfPart(part, heardScene ?: project.value.scene, 0, null)
            countInForTest = countInBars ?: if (t.countIn) 1 else 0
        } else {
            endLiveGestures()
        }
        // A stop (■, a call taking the sound, the headphones out) ends the take, engine or not (Audit stage 2).
        if (!playing && _recording.value) stopRecordingTake()
        if (!playing) padsHeld = emptyMap()  // Stop means silence, for the pads too
        if (!NativeEngine.isAvailable) return
        if (playing) {
            drainLaunches(apply = false)  // what an earlier run left
            enginePlay(countInBars ?: if (t.countIn) 1 else 0, songStep)
        } else {
            NativeEngine.stopTransport()
            NativeEngine.toggleClip(-1)  // live pads too: Stop means silence
            catchUpMissedSwap()
            _sessionUi.value = SessionUi()
            heardScene = null
            // Engine and screens agree again on the scene, whatever the swaps did.
            syncEngine()
        }
        val app = getApplication<Application>()
        AppLog.add(if (playing) "Lecture (${project.value.tempoBpm.toInt()} BPM)" else "Stop")
        if (playing) PlaybackService.start(app) else PlaybackService.stopAfterTakes(app)
    }

    /**
     * Silence: the transport stops if it plays (opening the assistant: its previews must not play over the song), and live
     * pads looping on their own too (audit ultra round 3, zone 1, n° 1: ← out of Pad Live left its loops playing on the
     * home screen, Défis, Remix, with no ■ anywhere there).
     */
    fun stop() {
        // A ▶ still waiting for the remix's song must not start it later on another screen.
        if (playWhenStemsReady) cancelPlayWhenStemsReady()
        if (_transport.value.playing) togglePlay()
        else if (_padsAlone.value || padsSoundingNow().isNotEmpty()) stopLive()
    }

    // --- « Écouter seul » (bug report, APK 224): one sound alone, in a loop ------------------------

    private val _alone = MutableStateFlow<AloneListen?>(null)
    /** What is heard alone in a loop (null: nothing). Never in the project: no undo step, nothing saved. */
    val alone: StateFlow<AloneListen?> = _alone.asStateFlow()

    /** Screens that keep [alone] going ([holdAlone]); none left: it stops after [ALONE_GRACE_MS]. */
    private var aloneHolds = 0
    private var aloneCheck: kotlinx.coroutines.Job? = null

    /**
     * « ▶ Écouter seul » of [target]: the scene where it plays loops with only it heard (a drum
     * pad alone inside the kit, a track alone); touched again, it stops and everything is heard as
     * the project says. Another target while one plays: that one instead. The song playing stops
     * first. Only the engine changes (temporary solos): the project, its undo and its file never do.
     */
    fun toggleAlone(target: AloneTarget, from: String = "") {
        val now = _alone.value
        if (now != null && now.target == target) {
            stopAlone()
            return
        }
        if (target.isEmpty) return
        if (now != null) {
            // Another sound: the same loop goes on, heard through the new one.
            _alone.value = AloneListen(target, from, resume = now.resume)
            releaseAlone(now)
            if (NativeEngine.isAvailable) pushMixer()
            return
        }
        // Round 2, n° 19: the music playing now goes on once the sound alone ends.
        val resume = _transport.value.playing
        if (resume) toggleTransport()
        val scene = target.sceneIn(project.value)
        // The loop is the scene where the sound plays: shown, as a touch on a part would (not an edit).
        if (scene != project.value.scene) {
            val left = project.value.sceneTitle(project.value.scene)
            session.showQuietly { it.switchScene(scene) }
            if (NativeEngine.isAvailable) syncEngine()
            // T17-31: the part shown is no longer the one that was. No edit, so no « Annuler »: a plain word.
            _notice.value = tr("Ce son ne joue pas dans « %1\$s » : tu l'écoutes dans « %2\$s ».", left, project.value.sceneTitle(scene))
        }
        _alone.value = AloneListen(target, from, resume)
        applyAlone()
        heardScene = project.value.scene
        if (NativeEngine.isAvailable) applySongCurves(project.value, project.value.scene)
        playStartsForTest?.add("alone ${project.value.scene}")
        toggleTransport(songStep = aloneSongStep())
    }

    /**
     * « ■ » of the sound alone (or its screen left): the engine hears the project's own mutes and
     * solos again, and everything is as it was: the music that was playing when it began goes on,
     * the whole mix heard (audit ultra round 2, n° 19, seat B b: it stopped everything); begun
     * from silence, the loop stops. The top bar's ■ stops everything (toggleTransport).
     */
    fun stopAlone() {
        val a = _alone.value ?: return
        _alone.value = null
        aloneCheck?.cancel()
        releaseAlone(a)
        // Stopping syncs the engine with the project (its mixer included); otherwise the mixer alone.
        if (_transport.value.playing && !a.resume) toggleTransport() else if (NativeEngine.isAvailable) pushMixer()
    }

    /**
     * The solos [a] put on strips the project does not use (a pad without a strip of its own): taken
     * off before the mixer is pushed again, which only speaks of the strips in use.
     */
    private fun releaseAlone(a: AloneListen) {
        if (!NativeEngine.isAvailable || NativeEngine.isCapturing) return
        a.target.channels.forEach { if (it < NativeEngine.MIXER_CHANNELS) NativeEngine.setChannelSolo(it, false) }
        a.target.pads.forEach { lane ->
            NativeEngine.setChannelSolo(Mixer.padChannel(lane), false)
            NativeEngine.setPadStrip(lane, metered(lane))
        }
    }

    /** A screen showing « Écouter seul » (a Guide card, a sheet) keeps it going until the returned release. */
    fun holdAlone(): () -> Unit {
        aloneHolds++
        aloneCheck?.cancel()
        var released = false
        return {
            if (!released) {
                released = true
                aloneHolds = (aloneHolds - 1).coerceAtLeast(0)
                if (aloneHolds == 0 && _alone.value != null) {
                    aloneCheck?.cancel()
                    // A moment's grace: the Guide's « Autre idée de son » folds a card and opens a sheet.
                    aloneCheck = viewModelScope.launch {
                        kotlinx.coroutines.delay(ALONE_GRACE_MS)
                        if (aloneHolds == 0) stopAlone()
                    }
                }
            }
        }
    }

    /**
     * The engine's solos for [alone] (after every mixer push while it plays, never in an export):
     * every other strip unsoloed, the sound's strips unmuted; a pad goes through its own strip (as
     * neutral as the drums' when the project gives it none: its sound is unchanged) and is soloed
     * there, so the rest of the kit goes quiet.
     */
    private fun applyAlone() {
        val a = _alone.value ?: return
        if (!NativeEngine.isAvailable || NativeEngine.isCapturing) return
        val t = a.target
        val p = project.value
        for (ch in Mixer.TRACK_STRIPS) {
            if (ch == MASTER || ch >= NativeEngine.MIXER_CHANNELS) continue
            val heard = ch in t.channels || (ch == 0 && t.pads.isNotEmpty())
            // The drums' strip is never soloed for a pad: a soloed drums strip lets every pad through.
            NativeEngine.setChannelSolo(ch, ch in t.channels)
            if (heard) NativeEngine.setChannelMute(ch, false)
        }
        for (lane in 0 until DrumPattern.PAD_COUNT) {
            val ch = Mixer.padChannel(lane)
            if (ch >= NativeEngine.MIXER_CHANNELS) continue
            if (lane in t.pads) {
                val c = p.mixer.channels.getOrNull(ch) ?: com.pocketstudio.model.Channel()
                NativeEngine.setChannelVolume(ch, c.volume)
                NativeEngine.setChannelPan(ch, c.pan)
                pushInserts(ch, c.inserts)
                c.sends.forEachIndexed { bus, level -> NativeEngine.setSend(ch, bus, level) }
                c.macros.forEachIndexed { m, v -> NativeEngine.setMacro(ch, m, v) }
                NativeEngine.setChannelMute(ch, false)
                NativeEngine.setPadStrip(lane, true)
                NativeEngine.setChannelSolo(ch, true)
            } else {
                NativeEngine.setChannelSolo(ch, false)
            }
        }
    }

    /** True while the activity is on screen; set by the UI. */
    var visible = true

    /** The engine must keep running in the background only while the music plays (▶, or live pads on their own). */
    val keepsRunningInBackground: Boolean get() = _transport.value.playing || _padsAlone.value

    init {
        viewModelScope.launch { project.collect { wallClock(); restageIfEditingUpcoming(); followLengths(); loopOnEdit(it) } }
        // A project with more long effects than the engine holds (made elsewhere, or by hand): said at once.
        if (_notice.value == null) warnLongFxOverLimit()
        loadPadSamples()
        if (project.value.instrument != null) openLibrary()
        loadTrackFonts()
        if (NativeEngine.isAvailable) NativeEngine.liveTrack = 0
        // The engine outlives a project: its loudness target forgets the last one's music.
        if (NativeEngine.isAvailable) NativeEngine.resetLoudnessEstimate()
        // S6 (G5): the live gain this song's export will use, found before ▶ (in the background).
        estimateLiveDrive()
        watchSoundForLiveDrive()
        // The engine outlives a project: the keyboard's sustain, wheel and arpeggio of the last
        // one must not hold or arpeggiate this one's notes while its buttons show them off.
        for (id in 0 until InstrumentTrack.MAX) {
            expression(NativeEngine.EXPR_BEND, 0f, id)
            expression(NativeEngine.EXPR_MOD, 0f, id)
            expression(NativeEngine.EXPR_SUSTAIN, 0f, id)
            expression(NativeEngine.EXPR_ARP_ON, 0f, id)
        }
        viewModelScope.launch {
            session.lastSaveError.collect { e -> if (e != null) AppLog.add("Sauvegarde impossible : ${e.message}") }
        }
        // What the phone shows while playing (media player) or recording (live activity "REC").
        viewModelScope.launch {
            var since = 0L
            kotlinx.coroutines.flow.combine(
                project.map { com.pocketstudio.model.DefaultNames.shown(it.name) to it.tempoBpm }.distinctUntilChanged(),
                _recording,
                // null: no take; false: the microphone opens or counts in; true: it records.
                _audioRecording.map { it?.let { take -> !take.waiting } }.distinctUntilChanged(),
                _liveTaking,
                // C18-live-93: an audio cell of the Live that records uses the microphone, as a voice take does.
                _cellRecording.map { it != null && LiveCells.kindOf(it.key) == LiveCells.Kind.AUDIO }.distinctUntilChanged(),
            ) { song, live, take, taking, cell -> Triple(song, taking || cell, if (cell) true else take) to (live || cell || take != null) }.collect { (state, recording) ->
                val (song, live, take) = state
                // The chronometer starts with what is really recorded, as the take's own time does
                // (a live take started stopped: after its count-in, REV-66).
                if (!recording) since = 0L else if (since == 0L && (live || take == true)) since = System.currentTimeMillis()
                PlaybackStatus(song.first, song.second, recording, since, microphone = take != null).let {
                    playbackShownForTest = it
                    PlaybackService.update(it)
                }
            }
        }
        viewModelScope.launch {
            PlaybackService.stops.collect { why ->
                AppLog.add("Arrêt : $why")
                // C18-live-79: a take of a live pad ends here and waits in its window, before its loop is cut.
                padLive.played.endForCut()
                // A microphone take ends and is kept; otherwise the song stops.
                if (_audioRecording.value != null) stopAudioRecording()
                else if (_transport.value.playing) togglePlay()
                stopLive()  // headphones out: no live pad keeps looping full blast on the speaker
                if (visible) return@collect
                // C18-live-79: a Pad Live take ends on the engine's next bar line: the engine runs until then.
                if (padLive.played.ui.value != com.pocketstudio.app.padlive.PlayedTakeUi.Ending) stopEngineAway()
                else viewModelScope.launch {
                    kotlinx.coroutines.withTimeoutOrNull(TAKE_END_MS) { padLive.played.ui.first { it != com.pocketstudio.app.padlive.PlayedTakeUi.Ending } }
                    // Back on the app, or played again from the notification meanwhile: the engine is needed.
                    if (!visible && !_transport.value.playing) stopEngineAway()
                }
            }
        }
    }

    /** A test's stand-in for the engine's audio stream being stopped. */
    @androidx.annotation.VisibleForTesting
    var engineStopForTest: (() -> Unit)? = null

    /** The app is away and nothing plays any more: the engine stops. */
    private fun stopEngineAway() {
        // The phone's engine only (a test's stand-in has no audio stream to stop).
        engineStopForTest?.let { return it() }
        if (NativeEngine.isNative) NativeEngine.stop()
    }

    fun toggleMetronome() {
        val on = !_transport.value.metronome
        _transport.value = _transport.value.copy(metronome = on)
        if (NativeEngine.isAvailable) NativeEngine.setMetronome(on)
    }

    fun toggleCountIn() {
        _transport.value = _transport.value.copy(countIn = !_transport.value.countIn)
    }

    /** Tapping a pad plays it and makes it the pad shown in the step grid. */
    fun hitPad(lane: Int) {
        // Audit stage 3 (fuzzing): a pad out of range became the selected pad, and the next cell touched crashed.
        if (lane !in 0 until DrumPattern.PAD_COUNT) return
        if (lane != _transport.value.selectedPad) closeSlicer()
        _transport.value = _transport.value.copy(selectedPad = lane)
        if (NativeEngine.isAvailable) NativeEngine.triggerPad(lane, 0.9f)
        playedPad(lane, 0.9f)
        recordPad(lane, 0.9f)
    }

    /** Drum loop length in bars (1 to 4). */
    fun setDrumBars(bars: Int) {
        session.edit { it.copy(drums = it.drums.withSteps(bars * it.stepsPerBar)) }
        if (NativeEngine.isAvailable) pushDrumPattern(project.value.drums)
        sendSongPlaces()
    }

    fun toggleStep(step: Int) {
        val lane = _transport.value.selectedPad
        session.edit { it.copy(drums = it.drums.toggle(lane, step)) }
        pushLane(lane)
    }

    /** Long press: cycles the hit between strong, medium and soft. */
    fun cycleVelocity(step: Int) {
        val lane = _transport.value.selectedPad
        session.edit { p ->
            val current = p.drums.lanes[lane].hits[step]?.velocity
            // Strong 1.0, medium 0.5 (−6 dB), soft 0.2 (−14 dB): clearly audible steps.
            val next = when {
                current == null -> 1f
                current > 0.75f -> 0.5f
                current > 0.35f -> 0.2f
                else -> 1f
            }
            val lanes = p.drums.lanes.toMutableList()
            // Keeps the hit's roll, pan and pitch.
            val hit = lanes[lane].hits[step]?.copy(velocity = next) ?: Hit(next)
            lanes[lane] = lanes[lane].copy(hits = lanes[lane].hits + (step to hit))
            p.copy(drums = p.drums.copy(lanes = lanes))
        }
        pushLane(lane)
    }

    /** The selected pad's place in the stereo field, -1..1 (a drag is one undo step). */
    fun setPadPan(pan: Float) = setPadPanOf(_transport.value.selectedPad, pan)

    /** The selected pad's pan gesture ended (its journal line). */
    fun padPanDone() = padPanDoneOf(_transport.value.selectedPad)

    /** Chooses pad [lane] without sounding it (its sheet opens on it, an appui long). */
    fun selectPad(lane: Int) {
        if (lane !in 0 until DrumPattern.PAD_COUNT) return
        if (lane != _transport.value.selectedPad) closeSlicer()
        _transport.value = _transport.value.copy(selectedPad = lane)
    }

    /** Pad [lane]'s own volume (its strip's fader, 0.8 = as the kit plays it); a drag is one undo step. */
    fun setPadVolume(lane: Int, volume: Float) {
        if (lane !in 0 until DrumPattern.PAD_COUNT) return
        editChannel(Mixer.padChannel(lane), "vol") { it.copy(volume = volume.coerceIn(0f, 1f)) }
    }

    /** Pad [lane]'s place in the stereo field, -1..1 (a drag is one undo step). */
    fun setPadPanOf(lane: Int, pan: Float) {
        if (lane !in 0 until DrumPattern.PAD_COUNT) return
        if (padPanFrom?.first != lane) padPanFrom = lane to project.value.drums.lanes[lane].pan
        session.edit("pad-pan-$lane") { it.copy(drums = it.drums.withPadPan(lane, pan)) }
        if (NativeEngine.isAvailable) NativeEngine.setPadPan(lane, project.value.drums.lanes[lane].pan)
    }

    /** Pad and pan when its pan gesture started: one journal line per gesture, from what to what. */
    private var padPanFrom: Pair<Int, Float>? = null

    /**
     * Pad [lane]'s pan gesture ended: one line in the bug report's journal when it moved
     * (« Pan du pad 1 · Kick : centre → G 100 »), so a pan nobody meant to touch shows there.
     */
    fun padPanDoneOf(lane: Int) {
        val from = padPanFrom?.takeIf { it.first == lane }?.second ?: return
        padPanFrom = null
        val to = project.value.drums.lanes.getOrNull(lane)?.pan ?: return
        if (from != to) com.pocketstudio.app.report.Journal.action("Pan du pad ${lane + 1} · ${padName(project.value, lane)} : ${journalPan(from)} → ${journalPan(to)}")
    }

    /** Pad [lane] silent or heard again (« Couper ce pad »); its hits stay. */
    fun togglePadMute(lane: Int) {
        if (lane !in 0 until DrumPattern.PAD_COUNT) return
        editChannel(Mixer.padChannel(lane), null) { it.copy(mute = !it.mute, solo = it.solo && it.mute) }
    }

    /** Pad [lane] back to the kit's own voice (« Son d'origine »). */
    fun removeSampleOf(lane: Int) {
        if (project.value.drums.lanes.getOrNull(lane)?.sample == null) return
        session.edit { p -> p.copy(drums = p.drums.withSample(lane, null)) }
        pushPads()
    }

    /**
     * « Couches » (Pro): [pcm] becomes a layer of pad [lane] for its hard hits (from
     * [PadLayer.DEFAULT_FROM], or above the last layer). Only on a pad with its own sound, [PadLayer.MAX]
     * at most. False when the pad cannot take one now (busy, no sound of its own, full).
     */
    fun addPadLayer(lane: Int, pcm: Pcm, name: String): Boolean {
        val own = project.value.drums.lanes.getOrNull(lane)?.sample ?: return false
        if (own.layers.size >= PadLayer.MAX) return false
        // LOT-AUDIT-3-1: fitted to the tempo, the pad plays its fitted copy only: a layer would never be heard.
        if (own.fitBeats > 0) return false
        if (_sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording) return false
        sampleJob(tr("Pose du son sur le pad %d…", lane + 1), lane = lane, place = { p, added ->
            val base = p.drums.lanes.getOrNull(lane)?.sample
            if (base == null) p
            else {
                val from = maxOf(PadLayer.DEFAULT_FROM, (base.layers.lastOrNull()?.from ?: 0) + 1).coerceAtMost(PadLayer.FROM_RANGE.last)
                p.copy(drums = p.drums.withSample(lane, base.withLayer(PadLayer(added.file, added.name, from))))
            }
        }) { padSamples.add(pcm.withoutTail(), name) }
        return true
    }

    /** Pad [lane] without its layer [index] (« Couches »). */
    fun removePadLayer(lane: Int, index: Int) {
        val own = project.value.drums.lanes.getOrNull(lane)?.sample ?: return
        if (index !in own.layers.indices) return
        session.edit { p -> p.copy(drums = p.drums.withSample(lane, own.copy(layers = own.layers.filterIndexed { i, _ -> i != index }))) }
        pushPads()
    }

    /** Layer [index] of pad [lane] plays from velocity [from] (1..127); a slide is one undo step. */
    fun setPadLayerFrom(lane: Int, index: Int, from: Int) {
        val own = project.value.drums.lanes.getOrNull(lane)?.sample ?: return
        val layer = own.layers.getOrNull(index) ?: return
        // Kept between its neighbours: the slider never reorders the layers under the finger.
        val low = (own.layers.getOrNull(index - 1)?.from ?: (PadLayer.FROM_RANGE.first - 1)) + 1
        val high = (own.layers.getOrNull(index + 1)?.from ?: (PadLayer.FROM_RANGE.last + 1)) - 1
        if (low > high) return
        val v = from.coerceIn(low, high)
        if (v == layer.from) return
        session.edit("pad-layer-$lane-$index") { p ->
            val base = p.drums.lanes[lane].sample ?: return@edit p
            p.copy(drums = p.drums.withSample(lane, base.copy(layers = base.layers.mapIndexed { i, l -> if (i == index) l.copy(from = v) else l }).sanitized()))
        }
        pushPads()
    }

    /** One hit's own pan (-1..1) on the selected pad. */
    fun setHitPan(step: Int, pan: Float) = editHitDetail(step, "hit-pan") { it.copy(pan = pan) }

    /** One hit's strength (« Force »), 0.05..1, on the selected pad; a slide is one undo step. */
    fun setHitVelocity(step: Int, velocity: Float) {
        val lane = _transport.value.selectedPad
        if (project.value.drums.lanes[lane].hits[step] == null) return
        session.edit("hit-vel-$lane-$step") { it.copy(drums = it.drums.withHitVelocity(lane, step, velocity)) }
        if (NativeEngine.isAvailable) pushHit(lane, step, project.value.drums.lanes[lane].hits[step])
    }

    /**
     * One hit's micro-timing on the selected pad, in ms: early (< 0) or late (> 0), up to
     * [com.pocketstudio.model.Hit.MAX_OFFSET_MS] (the lo-fi's lazy snare, a clap pushed ahead); a slide is one undo step.
     */
    fun setHitOffset(step: Int, ms: Float) {
        val lane = _transport.value.selectedPad
        val hit = project.value.drums.lanes[lane].hits[step] ?: return
        session.edit("hit-offset-$lane-$step") { p ->
            p.copy(drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l -> if (i == lane) l.copy(hits = l.hits + (step to hit.copy(offset = ms).sanitized())) else l }))
        }
        if (NativeEngine.isAvailable) pushHit(lane, step, project.value.drums.lanes[lane].hits[step])
    }

    /** One hit's pitch in semitones on the selected pad (its own sound only). */
    fun setHitPitch(step: Int, pitch: Int) = editHitDetail(step, "hit-pitch") { it.copy(pitch = pitch) }

    private fun editHitDetail(step: Int, key: String, transform: (Hit) -> Hit) {
        val lane = _transport.value.selectedPad
        val hit = project.value.drums.lanes[lane].hits[step] ?: return
        val next = transform(hit)
        session.edit("$key-$lane-$step") { it.copy(drums = it.drums.withHitDetail(lane, step, next.pan, next.pitch)) }
        if (NativeEngine.isAvailable) pushHit(lane, step, project.value.drums.lanes[lane].hits[step])
    }

    fun clearPad() {
        val lane = _transport.value.selectedPad
        session.edit { p ->
            val lanes = p.drums.lanes.toMutableList()
            lanes[lane] = lanes[lane].copy(hits = emptyMap())
            p.copy(drums = p.drums.copy(lanes = lanes))
        }
        pushLane(lane)
    }

    fun nudgeTempo(delta: Int) {
        session.edit("tempo") { it.copy(tempoBpm = (Math.round(it.tempoBpm).toDouble() + delta).coerceIn(Project.MIN_TEMPO, Project.MAX_TEMPO)) }
        pushTempo()
    }

    /** An exact tempo from outside (MIDI clock): one undo step while it keeps moving. */
    fun setTempo(bpm: Double) {
        session.edit("tempo") { it.copy(tempoBpm = bpm) }
        pushTempo()
    }

    /**
     * The tempo of the MIDI clock followed: not an undo step of its own (« Annuler » never steps
     * through the clock's small moves), saved with the project.
     */
    fun followClockTempo(bpm: Double) {
        if (bpm == project.value.tempoBpm) return
        session.editQuietly { it.copy(tempoBpm = bpm) }
        pushTempo()
    }

    fun tapTempo() {
        val bpm = tapTempo.tap(System.currentTimeMillis()) ?: return
        session.edit("tempo") { it.copy(tempoBpm = Math.round(bpm).toDouble()) }
        pushTempo()
    }

    /** The project's tempo to the engine, and to what follows it (the remix, pads fitted to beats). */
    private fun pushTempo() {
        if (NativeEngine.isAvailable) NativeEngine.setTempo(project.value.tempoBpm)
        // C18-remix-176: changed before the take's first step (count-in): the voice is sung on this tempo.
        if (_audioRecording.value?.waiting == true) takePlan = takePlan?.let { if (it.punch == null) it.at(project.value.tempoBpm) else it }
        // Loops following the tempo: their copies at the new one, then refitted (step 4e).
        if (project.value.audioTracks.any { it.clip?.follows == true } || project.value.live.all.any { it?.follows == true }) {
            pushAudio()
            pushLive()
        }
        if (project.value.remix.followTempo) pushRemix()
        if (project.value.drums.lanes.any { (it.sample?.fitBeats ?: 0) > 0 }) pushPads()
    }

    /** The undo depth right after the tempo sheet's first change (-1: none yet): its next changes join that step. */
    private var tempoSheetDepth = -1

    /** The tempo sheet opens: whatever it changes until it closes is one undo step. */
    fun beginTempoSheet() {
        tempoSheetDepth = -1
    }

    /**
     * A tempo chosen in the tempo sheet (typed, ready-made, ½, ×2, tapped), heard at once: a whole
     * BPM within the tempos the app plays. The sheet's first change makes the undo step, the next
     * ones join it (unless something else made a step in between).
     */
    fun setSheetTempo(bpm: Double) {
        if (!bpm.isFinite()) return
        val clean = Math.round(bpm).toDouble().coerceIn(Project.MIN_TEMPO, Project.MAX_TEMPO)
        if (clean == project.value.tempoBpm) return
        if (tempoSheetDepth >= 0 && tempoSheetDepth == session.undoDepth && !session.canRedo.value) {
            session.editQuietly { it.copy(tempoBpm = clean) }
        } else {
            session.edit { it.copy(tempoBpm = clean) }
            tempoSheetDepth = session.undoDepth
        }
        pushTempo()
    }

    /** « Taper » in the tempo sheet: the tempo of the taps so far (from the second), in the sheet's undo step. */
    fun tapSheetTempo() {
        tapTempo.tap(System.currentTimeMillis())?.let(::setSheetTempo)
    }

    fun setSwing(swing: Double) {
        session.edit("swing") { it.copy(swing = swing) }
        if (NativeEngine.isAvailable) NativeEngine.setSwing(project.value.swing)
    }

    private val _cutsBack = MutableStateFlow(0)

    /** The undo or redo just made changed the song's cuts ([before]: the project before it): [cutsBack] moves on. */
    private fun followCutsBack(before: Project) {
        if (project.value.songCuts != before.songCuts) _cutsBack.value++
    }

    /**
     * Counts the undos and redos that changed the song's cuts (CMA-13): the cut screen, which reads them only when it
     * opens, opens again on them.
     */
    val cutsBack: StateFlow<Int> = _cutsBack.asStateFlow()

    /**
     * CMA-45 (« Quand j'annule en Mode simple, un petit message me dit ce qui a été annulé »): « Annulé : … » after the
     * last [undo] that took a step back (null: it undid nothing); the Mode simple's ↶ shows it as a short message.
     */
    var undoneSaid: String? = null
        private set

    /**
     * T12-38 (« Quand Annuler efface ma prise, le message dit “ta prise” »): the undo steps that are takes, by their
     * depth (it stays through a rebase, unlike [ProjectSession.undoTop]), and for each redo step whether it is one.
     */
    private val takeSteps = HashSet<Int>()
    private val redoTakes = ArrayDeque<Boolean>()

    /** The last undo step is a take just written. */
    private fun markTakeStep() {
        takeSteps.removeAll { it > session.undoDepth }
        takeSteps += session.undoDepth
    }

    /** The session's undo; whether the step was a take goes to its redo step ([redoTakes]' last). */
    private fun stepBack(): Any? {
        if (!session.canUndo.value) return session.undo()
        if (!session.canRedo.value) redoTakes.clear()  // an edit since dropped the redo steps
        redoTakes.addLast(takeSteps.remove(session.undoDepth))
        return session.undo()
    }

    private fun stepForward(): Any? {
        val take = session.canRedo.value && redoTakes.removeLastOrNull() == true
        val tag = session.redo()
        if (take) takeSteps += session.undoDepth else takeSteps -= session.undoDepth
        return tag
    }

    fun undo() {
        undoneSaid = null
        // A take ends first: a live one then undoes in one step; a mic take keeps its track.
        if (_recording.value || _audioRecording.value != null || _takeSaving.value || performanceTaking) return
        val could = session.canUndo.value
        padPanFrom = null  // a pan gesture's start belongs to the project before the undo
        keepNoteTake()  // the card's notes may be gone
        val heard = sceneHeard()
        val before = project.value
        // Lot C03, SEA-60: the file just exported aims at the target chosen before it; Annuler keeps that target, and a
        // step that only chose it is gone through to the song's own last edit.
        // A target chosen after the export (the file aims at another) is a plain step: Annuler takes it back to the
        // export's own target, never further than that step.
        val e = _export.value
        val fresh = e.files.isNotEmpty() && !e.staleFor(before)
        val choice = com.pocketstudio.model.LoudnessTargets.choiceOf(before.mixer)
        val sameTarget = choice == e.targetChoice &&
            (choice != com.pocketstudio.model.TargetChoice.FREE || before.mixer.pro?.targetLufs?.toDouble() == e.targetLufs)
        val exported = before.mixer.takeIf { fresh && sameTarget }
        // A scene move undone: the scene playing goes on from its old place (not the one now there).
        var tag = stepBack()
        if (exported != null) {
            while (session.canUndo.value && ExportUi.withTargetOf(project.value, exported) == ExportUi.withTargetOf(before, exported)) tag = stepBack()
            if (ExportUi.withTargetOf(project.value, exported) != project.value) session.editQuietly { ExportUi.withTargetOf(it, exported) }
        } else if (fresh && e.targetChoice != com.pocketstudio.model.TargetChoice.OFF) {
            val back = com.pocketstudio.model.LoudnessTargets.choose(project.value.mixer, e.targetChoice, e.targetLufs?.toFloat())
            // Only when the step undone changed nothing but the target (it was fused with the choices before the export).
            if (ExportUi.withTargetOf(project.value, back) == ExportUi.withTargetOf(before, back) && project.value.mixer != back)
                session.editQuietly { ExportUi.withTargetOf(it, back) }
        }
        val back = when (val t = tag) {
            is SceneMove -> t::back
            is EmptySceneGone -> t::back
            else -> null
        }
        back?.let(::followSceneMove)
        forgetGoneTracks(before)
        keepListenChoice()
        keepLiveSettings(before)
        // The scenes alone moved: the song's parts name them anew, and stay where they are.
        followPlaybackAfterHistory(if (back != null) heard?.let(back) else heard, if (back != null) null else before)
        warnLongFxOverLimit(before)
        loadTrackFonts()
        reloadMissingSamples()
        followCutsBack(before)
        followPadsWriting()
        // C18-live-06: the take undone, its « Morceau écrit » line goes with it.
        if (performanceDoneId.isNotEmpty() && before.liveTake == performanceDoneId && project.value.liveTake != performanceDoneId) dismissPerformance()
        // Audit ultra round 3, zone 1, n° 4 (seat E d 22): « “Voix 2” remplace “Tom aigu”… » stayed on screen once undone.
        stemBoardMade?.dismissMessage()
        _remixCut.value = null
        if (could) undoneSaid = if (redoTakes.lastOrNull() == true) tr("Annulé : ta prise. Touche ↷ pour la retrouver.")
            else tr("Annulé : %s", undoneWhat(before, project.value))
    }

    fun redo() {
        if (_recording.value || _audioRecording.value != null || _takeSaving.value || performanceTaking) return
        padPanFrom = null
        keepNoteTake()
        val heard = sceneHeard()
        val before = project.value
        val forward = when (val t = stepForward()) {
            is SceneMove -> t::forward
            is EmptySceneGone -> t::forward
            else -> null
        }
        forward?.let(::followSceneMove)
        forgetGoneTracks(before)
        keepListenChoice()
        keepLiveSettings(before)
        followPlaybackAfterHistory(if (forward != null) heard?.let(forward) else heard, if (forward != null) null else before)
        warnLongFxOverLimit(before)
        loadTrackFonts()
        reloadMissingSamples()
        followPadsWriting()
        followCutsBack(before)
    }

    /** Tests (no engine there): behave as while playing, for what follows the scene heard. */
    internal var playingForTest = false

    /** While playing: the scene the engine plays now (a swap the 40 ms watch missed is followed first); else null. */
    private fun sceneHeard(): Int? {
        if (playingForTest) return heardScene ?: project.value.scene
        if (!_transport.value.playing || !NativeEngine.isAvailable) return null
        if ((_sessionUi.value.pending != null || _sessionUi.value.ending) && NativeEngine.sceneSwaps() != swapsSeen) {
            swapsSeen = NativeEngine.sceneSwaps()
            onSceneSwapped()
            if (!_transport.value.playing) return null  // the song just ended
        }
        return heardScene ?: project.value.scene
    }

    /**
     * After undo or redo: the step brought back may show another scene, or another song, than
     * what plays. While playing, the screens stay on the scene [heard] (quietly), the engine gets
     * its content as it is now, and the waiting scene or song part is sent again (or dropped
     * when the song no longer has it). [before]: the project until then (null: its song did not
     * change), to find the part on now and the places chosen in the new song ([SongChange]).
     */
    private fun followPlaybackAfterHistory(sceneHeard: Int?, before: Project? = null) {
        val songBefore = before?.song
        if (songBefore != null) followSongPlaces(songBefore)
        if (sceneHeard == null) {
            syncEngine()
            return
        }
        val ui = _sessionUi.value
        // The part on now, by its place in the song (another part may play the same scene, a variation gives it a new one).
        val at = stepsIntoPart()
        // A part removed while it plays finishes, whatever the step changes, until one gives it back its place.
        val finishing = ui.removed != null && project.value.song.isNotEmpty() && removedFrom?.first != project.value.song
        val change = songBefore?.let { SongChange(it, project.value.song) }
        val place = when {
            ui.songIndex < 0 -> null
            finishing -> (change?.place(ui.songIndex) ?: ui.songIndex).coerceIn(project.value.song.indices) to at
            ui.removed != null -> removedFrom?.takeIf { it.first == project.value.song }?.let { it.second to at }
            before == null -> null
            else -> songPlaceAcross(before, project.value, ui.songIndex, at)
        }
        val heard = place?.takeIf { !finishing }?.let { project.value.song[it.first].scene } ?: sceneHeard
        if (heard != sceneHeard) heardScene = heard
        // Staying on a scene during the song: the screens keep the scene the step brought back.
        if (screensFollow(ui) && project.value.scene != heard && heard in project.value.allScenes.indices) session.showQuietly { it.switchScene(heard) }
        if (ui.songIndex >= 0) {
            val index = place?.first ?: followSongIndex(project.value.song, ui.songIndex, heard)
            if (index < 0) {
                endSongFollow()
                syncEngine()
                return
            }
            // The part chosen to come next (« ensuite ») stays chosen, at its place in the song the step
            // brought back (REV-82: Annuler gives back exactly the state before); one the step changed
            // or took away: the usual order again.
            val song = project.value.song
            val queued = if (songBefore == null || songBefore == song) ui.queued.takeIf { it in song.indices } ?: -1
            else if (ui.queued < 0 || (ui.removed != null && !finishing)) -1
            else change?.place(ui.queued)?.takeIf { finishing || song[it] == songBefore[ui.queued] } ?: -1
            if (place != null) {
                if (partLoopRow >= 0 && ui.removed == null && partLoopRow == change?.place(ui.songIndex)) partLoopRow = index
                partOffset += place.second - at
            } else if (index != ui.songIndex || ui.removed != null) partOffset = 0
            _sessionUi.value = SessionUi(songIndex = index, removed = ui.removed.takeIf { finishing }, queued = queued)
            // C18-rythme-469: a track the step turned on or off is so on the grid as well.
            if (NativeEngine.isAvailable) _liveGrid.value = (ui.removed.takeIf { finishing } ?: song[index]).let { gridOfPart(underWay(it), it.scene, liveTransportStep(), slotStatesNow()) }
            syncEngine()  // the part on now, with its muted tracks
            if (NativeEngine.isAvailable) stageSongPart()
        } else {
            syncEngine()
            // A waiting scene that undo took away (a duplicate) is dropped, not played empty.
            // C18-rythme-402: one that was there and empty before it was filled comes back empty: dropped too.
            ui.pending?.let {
                val now = project.value.allScenes.getOrNull(it)
                val emptied = now?.isEmpty == true && before?.allScenes?.getOrNull(it)?.isEmpty == false
                if (now != null && !emptied) stageScene(it, 0) else endSongFollow()
            }
        }
    }

    /** Writes pending changes now (the app is going to the background), and the Live take recording so far. */
    fun flush() {
        keepTakeJournal()
        viewModelScope.launch { saveAndSettleTakes() }
    }

    /** Writes pending changes and waits for the write (before another project is opened). */
    suspend fun flushNow() = saveAndSettleTakes()

    /** Renames the open project (one undo step). */
    fun renameProject(name: String) {
        val clean = name.trim().take(com.pocketstudio.model.ProjectCatalog.MAX_NAME)
        val old = project.value.name
        if (clean.isEmpty() || clean == old) return
        val key = "rename-${++renames}"  // its own key: never merged with another rename
        session.edit(key) { it.copy(name = clean) }
        renamed = Renamed(key, old, clean, session.undoTop, System.currentTimeMillis())
    }

    /** T12-81: renames the open project for a video made from « Partager »: part of that sharing, no undo step. */
    fun renameForShare(name: String) {
        renameProject(name)
        shareTakesRename(name.trim().take(com.pocketstudio.model.ProjectCatalog.MAX_NAME))
    }

    private class Renamed(val key: String, val old: String, val name: String, val step: Any?, val at: Long)
    private var renamed: Renamed? = null
    private var renames = 0

    /**
     * T12-81 (« Exporter n'allume pas “Annuler” »): « Partager » renames the project ([renameProject]) then shares it
     * under that name at once: that rename is part of the sharing, no undo step. One made by hand before stays a step.
     */
    private fun shareTakesRename(title: String?) {
        val r = renamed ?: return
        renamed = null
        // Well within the burst an edit back to its start erases its step in ([com.pocketstudio.model.History]).
        if (title != r.name || project.value.name != r.name || session.undoTop !== r.step || System.currentTimeMillis() - r.at !in 0..300) return
        session.edit(r.key) { it.copy(name = r.old) }
        session.editEverywhere { if (it.name == r.old) it.copy(name = r.name) else it }
    }

    /** A hit and its roll (rolls only travel with hits: an empty step needs nothing more). */
    private fun pushHit(lane: Int, step: Int, written: Hit?, loop: Int = loopOf(project.value.drums, lane)) {
        if (waitsFor(LiveSlots.DRUMS)) return
        pushHitNow(lane, step, written, loop)
    }

    /** The steps pad [lane] of [drums] loops over (its own loop, else the pattern's). */
    private fun loopOf(drums: DrumPattern, lane: Int): Int = drums.lanes[lane].loopSteps(drums.steps)

    /** [written] as the pad's loop of [loop] steps plays it ([Hit.within]: a triplet never spills past the loop's end). */
    private fun pushHitNow(lane: Int, step: Int, written: Hit?, loop: Int = loopOf(project.value.drums, lane)) {
        val hit = written?.within(step, loop)
        NativeEngine.setDrumHit(lane, step, hit?.velocity ?: 0f, hit?.repeats ?: 1, hit?.ramp ?: 0)
        if (hit == null) return
        // A triplet (its hits spread over several steps): the roll command after the hit.
        DrumHits.sendSpread(lane, step, hit)
        // Only hits with their own pan or pitch, timing, 808 slide or chance need more (the hit command resets them).
        if (!hit.isPlain) NativeEngine.setDrumStepDetail(lane, step, hit.pan, hit.pitch)
        if (hit.offset != 0f) NativeEngine.setDrumStepOffset(lane, step, hit.offset)
        if (hit.glide > 0) NativeEngine.setDrumStepGlide(lane, step, hit.glide.toFloat())
        // A hit with a chance (phase 37): the hit command made it « always ».
        if (hit.chance < 100) NativeEngine.setDrumStepChance(lane, step, hit.chance / 100f)
    }

    /** The studio voices last sent to the live engine (null: unknown, everything is sent). */
    private var pushedVoices: Map<Int, PadVoice>? = null

    /**
     * The pads' studio voices ([Project.padVoices]), after the kit's version (which resets the kit's
     * own kicks): a pad that changes voice goes back to its kit voice first, so that its new voice
     * starts from its defaults, then takes its settings. An export's engine gets all of them.
     */
    private fun pushPadVoices(p: Project) {
        val capturing = NativeEngine.isCapturing
        val before = if (capturing) null else pushedVoices
        if (before == p.padVoices) return
        for (lane in 0 until DrumPattern.PAD_COUNT) {
            val voice = p.padVoices[lane]
            if (before != null && before[lane] == voice) continue
            NativeEngine.setPadVoice(lane, PadVoice.KIT)
            if (voice == null) continue
            NativeEngine.setPadVoice(lane, voice.kind)
            voice.params.toSortedMap().forEach { (param, value) -> NativeEngine.setPadVoiceParam(lane, param, value) }
        }
        if (!capturing) pushedVoices = p.padVoices
    }

    fun fillPad(every: Int) {
        val lane = _transport.value.selectedPad
        session.edit { it.copy(drums = it.drums.fill(lane, every)) }
        pushLane(lane)
    }

    fun rotatePad(by: Int) {
        val lane = _transport.value.selectedPad
        session.edit("rotate-$lane") { it.copy(drums = it.drums.rotate(lane, by)) }
        pushLane(lane)
    }

    fun cycleRoll(step: Int) {
        val lane = _transport.value.selectedPad
        session.edit { it.copy(drums = it.drums.cycleRepeats(lane, step)) }
        pushLane(lane)
    }

    private var paintBefore: Project? = null
    private var paintDepth = 0

    /**
     * A finger drawn across the steps: [step] gets a hit ([on]) or loses it on the selected pad.
     * The stroke is one undo step ([paintEnd]); each cell is heard at once.
     */
    fun paintStep(step: Int, on: Boolean) {
        val lane = _transport.value.selectedPad
        if (paintBefore == null) {
            paintBefore = project.value
            paintDepth = session.undoDepth
        }
        val before = project.value
        session.editQuietly { it.copy(drums = it.drums.setHit(lane, step, on)) }
        // Erasing a step a triplet covers takes the triplet away: its own step is sent too.
        if (project.value != before && NativeEngine.isAvailable) {
            val was = before.drums.lanes[lane].hits
            val now = project.value.drums.lanes[lane].hits
            (was.keys + now.keys).filter { was[it] != now[it] }.forEach { pushHit(lane, it, now[it]) }
        }
    }

    /** The finger lifted: the stroke becomes one undo step. */
    fun paintEnd() {
        val before = paintBefore ?: return
        paintBefore = null
        if (project.value != before) session.commitQuietEdits(before, paintDepth)
    }

    /** A hit's roll on the selected pad: [repeats] hits in its step (×1 to ×8), [ramp] 1 rising, -1 falling. */
    fun setRoll(step: Int, repeats: Int, ramp: Int) {
        val lane = _transport.value.selectedPad
        if (project.value.drums.lanes[lane].hits[step] == null) return
        session.edit { it.copy(drums = it.drums.withRoll(lane, step, repeats, ramp)) }
        if (NativeEngine.isAvailable) pushHit(lane, step, project.value.drums.lanes[lane].hits[step])
    }

    /** The step a triplet on the selected pad covers [step] from (its own step), [step] itself when none. */
    fun hitStepOf(step: Int): Int = project.value.drums.lanes[_transport.value.selectedPad].covering(step) ?: step

    /**
     * A triplet on the selected pad: [hits] evenly over [span] steps from [step]'s hit (3 over 2:
     * « Triolet »; 6 over 4: « 6 sur le temps »), [ramp] as in [setRoll]. The steps it covers lose
     * their own hit (the same undo step). No room before the pad's loop ends: nothing changes.
     */
    fun setSpread(step: Int, hits: Int, span: Int, ramp: Int) {
        val lane = _transport.value.selectedPad
        if (project.value.drums.lanes[lane].hits[step] == null) return
        session.edit { it.copy(drums = it.drums.withRoll(lane, step, hits, ramp, span)) }
        pushLane(lane)
    }

    /** 32nds over the beat of [step] on the selected pad ([ramp] as in [setRoll]): one undo step. */
    fun burstAt(step: Int, ramp: Int) {
        val lane = _transport.value.selectedPad
        session.edit { it.copy(drums = it.drums.burst(lane, step, ramp)) }
        pushLane(lane)
    }

    /** All-pads grid: toggles [lane] at [step] without changing the selected pad. */
    fun toggleHit(lane: Int, step: Int) {
        session.edit { it.copy(drums = it.drums.toggle(lane, step)) }
        pushLane(lane)
    }

    private fun pushLane(lane: Int) {
        if (!NativeEngine.isAvailable) return
        val drums = project.value.drums
        val hits = drums.lanes[lane].hits
        for (step in 0 until drums.engineReach) pushHit(lane, step, hits[step])
        if (!waitsFor(LiveSlots.DRUMS)) NativeEngine.setDrumLaneSteps(lane, project.value.drums.lanes[lane].length)
    }

    /**
     * Phase 37: the selected pad loops over [length] steps of its own (a polyrhythm: 3 against 4),
     * 0 = the pattern's loop. One undo step (taps of − / + in a row merge).
     */
    fun setPadLength(length: Int) {
        val lane = _transport.value.selectedPad
        session.edit("pad-length-$lane") { it.copy(drums = it.drums.withLaneLength(lane, length)) }
        pushLane(lane)
    }

    /** Phase 37: the chance (5..100 %) the hit on [step] of the selected pad plays on each pass. */
    fun setHitChance(step: Int, chance: Int) {
        val lane = _transport.value.selectedPad
        if (project.value.drums.lanes[lane].hits[step] == null) return
        session.edit { it.copy(drums = it.drums.withHitChance(lane, step, chance)) }
        if (NativeEngine.isAvailable) pushHit(lane, step, project.value.drums.lanes[lane].hits[step])
    }

    /** « Autre tirage »: the same chances, drawn again (another seed, the same in the export). One undo step. */
    fun rerollChances() {
        session.edit { it.copy(drumSeed = com.pocketstudio.model.DrumChance.next(it.drumSeed)) }
        if (NativeEngine.isAvailable) NativeEngine.setDrumSeed(project.value.drumSeed)
    }

    // --- Phase 37: « Écrire comme un pro » ------------------------------------------------------

    /**
     * « Accords du morceau » being listened to before « Appliquer »: the chords tried (scene index to
     * one chord a bar), the follow choices made meanwhile, and the progression picked (if any).
     */
    data class ChordTry(val chords: Map<Int, List<Int>>, val follows: Map<Int, Boolean> = emptyMap(), val progression: Progression? = null)

    private val _chordTry = MutableStateFlow<ChordTry?>(null)
    /** The chords being tried (heard, not yet applied), null: none. */
    val chordTry: StateFlow<ChordTry?> = _chordTry.asStateFlow()
    /** The project before the chords tried, and the undo depth then (« Appliquer » makes one step of it). */
    private var chordBefore: Project? = null
    private var chordDepth = 0
    /** The project as the last try left it, and the one it was made from: [withoutTriedChords] tells the tried notes by them. */
    private var chordCandidate: Project? = null
    private var chordFrom: Project? = null
    /** The redo steps left were there before the first try: they hold no tried chord. */
    private var chordRedoOld = false
    /** The last answer of [withoutTriedChords] ([chordBase] is read at every drawing of the sheet). */
    private var chordsTakenBack: Pair<Project, Project>? = null

    /**
     * The chords tried are heard, never saved (the app killed in the background, the screen closed):
     * until « Appliquer » the disk keeps the chords of before the tries. Whatever else changed
     * meanwhile (the scene shown as the song moves on, a sound placed on a pad, a knob) is saved.
     */
    private fun holdChordTrial(on: Boolean) {
        session.saveAs = if (!on) null else { p -> withoutTriedChords(p) }
    }

    /** The project the chords are tried on: the current one, without the chords being tried. */
    val chordBase: Project get() = if (chordBefore == null) project.value else withoutTriedChords(project.value)

    /**
     * [p] with the notes the last try wrote taken back, and all the rest left as it is: what is
     * still exactly as the try wrote it gets what stood there before; a line, a clip or the 303
     * changed by hand since then is kept.
     */
    private fun withoutTriedChords(p: Project): Project {
        val from = chordFrom ?: return p
        val tried = chordCandidate ?: return p
        if (p === tried) return from
        chordsTakenBack?.let { (of, result) -> if (of === p) return result }
        return takeChordsBack(p, tried, from).also { chordsTakenBack = p to it }
    }

    private fun takeChordsBack(p: Project, tried: Project, from: Project): Project {
        fun clip(now: NoteClip, tried: NoteClip?, from: NoteClip?): NoteClip =
            if (tried == null || now.copy(performance = tried.performance) != tried) now
            else (from ?: NoteClip()).copy(performance = now.performance)
        val triedScenes = tried.allScenes
        val fromScenes = from.allScenes
        val scenes = p.allScenes.mapIndexed { i, now ->
            val t = triedScenes.getOrNull(i) ?: return@mapIndexed now
            val f = fromScenes.getOrNull(i) ?: return@mapIndexed now
            val sameAcid = now.acid.steps == t.acid.steps && now.acid.length == t.acid.length && now.acid.locked == t.acid.locked
            now.copy(
                chords = if (now.chords == t.chords) f.chords else now.chords,
                chordStarts = if (now.chordStarts == t.chordStarts) f.chordStarts else now.chordStarts,
                drums = now.drums.copy(
                    steps = if (now.drums.steps == t.drums.steps) f.drums.steps else now.drums.steps,
                    lanes = now.drums.lanes.mapIndexed lane@{ k, lane ->
                        val tl = t.drums.lanes.getOrNull(k) ?: return@lane lane
                        val fl = f.drums.lanes.getOrNull(k) ?: return@lane lane
                        if (lane.hits == tl.hits && lane.length == tl.length) lane.copy(hits = fl.hits, length = fl.length) else lane
                    },
                ),
                acid = if (sameAcid) now.acid.copy(steps = f.acid.steps, length = f.acid.length, locked = f.acid.locked) else now.acid,
                synthNotes = clip(now.synthNotes, t.synthNotes, f.synthNotes),
                trackNotes = now.trackNotes.mapValues { (id, c) -> clip(c, t.trackNotes[id], f.trackNotes[id]) },
            )
        }
        val shown = scenes.getOrNull(p.scene) ?: return p
        return p.copy(
            scenes = if (p.scenes.isEmpty() || from.scenes.isEmpty() && scenes.size == 1 && shown.label.isEmpty()) emptyList() else scenes,
            acidFollowChords = if (p.acidFollowChords == tried.acidFollowChords) from.acidFollowChords else p.acidFollowChords,
            synthFollowChords = if (p.synthFollowChords == tried.synthFollowChords) from.synthFollowChords else p.synthFollowChords,
            drums = p.drums.copy(
                steps = shown.drums.steps,
                lanes = p.drums.lanes.mapIndexed { k, lane ->
                    shown.drums.lanes.getOrNull(k)?.let { lane.copy(hits = it.hits, length = it.length) } ?: lane
                },
            ),
            acid = p.acid.copy(steps = shown.acid.steps, length = shown.acid.length, locked = shown.acid.locked),
            synthNotes = shown.synthNotes,
            tracks = p.tracks.map { track ->
                val was = from.tracks.firstOrNull { it.id == track.id }
                val with = tried.tracks.firstOrNull { it.id == track.id }
                track.copy(
                    notes = shown.trackNotes[track.id] ?: track.notes,
                    followChords = if (was != null && with != null && track.followChords == with.followChords) was.followChords else track.followChords,
                )
            },
        )
    }

    /**
     * [next] becomes the project, without a step of undo. The steps made during the tries hold the
     * chords of the last one: they lose them, so ↶ and ↷ never bring back chords that were only
     * tried (the older steps are left alone). A try is not a touch on the notes: the part playing
     * does not start looping for it ([loopOnEdit]).
     */
    private fun writeChords(next: Project) {
        loopOnEdit(project.value)  // what was really touched before keeps its effect
        val depth = session.undoDepth
        var n = 0
        chordsMoving = true
        try {
            session.editEverywhere { q ->
                val step = n++  // the current project, then the undo steps (oldest first), then the redo ones
                when {
                    step == 0 -> next
                    step in 1..chordDepth || step > depth && chordRedoOld -> q
                    else -> withoutTriedChords(q)
                }
            }
        } finally {
            chordsMoving = false
        }
        lastEdited = project.value
    }

    /** The trial is over (applied or refused): nothing is held back from the disk any more. */
    private fun endChordTrial() {
        chordBefore = null
        chordCandidate = null
        chordFrom = null
        chordsTakenBack = null
        holdChordTrial(false)
        _chordTry.value = null
    }

    /** The tracks the chords move: those that follow, but the frozen ones (their notes wait). */
    private fun chordFollowers(p: Project): Set<Int> =
        com.pocketstudio.model.ChordTrack.followers(p) - com.pocketstudio.model.Freeze.frozenIds(p)

    /**
     * Tries [next] (heard at once, the music started if it was stopped): a quiet edit from the
     * project without the chords of the try before ([chordBase]), so tries never pile up. What
     * changed between two tries (a sound arrived on a pad, a knob by MIDI) stays.
     */
    private fun tryChords(next: ChordTry) {
        if (_recording.value || _audioRecording.value != null || _takeSaving.value || performanceTaking) {
            _notice.value = tr("Arrête d'abord l'enregistrement pour changer les accords.")
            return
        }
        if (chordBefore == null) {
            chordBefore = project.value
            chordDepth = session.undoDepth
            chordRedoOld = true
        }
        chordRedoOld = chordRedoOld && session.canRedo.value
        val before = withoutTriedChords(project.value)
        val heard = sceneHeard()
        val songBefore = project.value
        val base = next.follows.entries.fold(before) { q, (id, on) -> com.pocketstudio.model.ChordTrack.withFollow(q, id, on) }
        val candidate = com.pocketstudio.model.ChordTrack.withChordsOf(base, next.chords, chordFollowers(base))
        _chordTry.value = next
        writeChords(candidate)
        chordFrom = before
        chordCandidate = project.value
        chordsTakenBack = null
        holdChordTrial(true)
        followPlaybackAfterHistory(heard, songBefore)
        if (NativeEngine.isAvailable && !_transport.value.playing) togglePlay()
    }

    /** « Accords du morceau »: the whole song on [progression], heard before « Appliquer ». */
    fun tryProgression(progression: Progression) {
        val p = chordBase
        val degrees = com.pocketstudio.model.ChordTrack.degreesOf(p, progression)
        tryChords(ChordTry(com.pocketstudio.model.ChordTrack.progressionChords(p, degrees), _chordTry.value?.follows.orEmpty(), progression))
    }

    /** One bar's chord of scene [scene] changed to [degree] (the other chords tried stay). */
    fun tryChord(scene: Int, bar: Int, degree: Int) {
        val p = chordBase
        val current = _chordTry.value
        val chords = current?.chords?.get(scene) ?: com.pocketstudio.model.ChordTrack.chordsOf(p, scene)
        val bars = com.pocketstudio.model.ChordTrack.bars(p, scene)
        if (bar !in 0 until bars || chords.isEmpty()) return
        val full = List(bars) { chords[it % chords.size] }.toMutableList().also { it[bar] = Math.floorMod(degree, 7) }
        tryChords(ChordTry(current?.chords.orEmpty() + (scene to full), current?.follows.orEmpty(), null))
    }

    /** Track [id] follows the song's chords ([on]) or keeps its notes: tried with the chords when some are, else one undo step. */
    fun setFollowsChords(id: Int, on: Boolean) {
        val current = _chordTry.value
        if (current != null) {
            tryChords(current.copy(follows = current.follows + (id to on)))
        } else {
            session.edit { com.pocketstudio.model.ChordTrack.withFollow(it, id, on) }
        }
    }

    /** « Appliquer à tout le morceau »: the chords tried become one undo step (« Fait : … Annuler »). */
    fun applyChords() {
        val before = chordBefore ?: return
        val tried = _chordTry.value
        endChordTrial()
        if (project.value == before) return
        session.commitQuietEdits(before, chordDepth)
        val p = project.value
        val english = com.pocketstudio.app.settings.SettingsStore.state.value.englishNotes
        // Lot 6, U14 (seat F a, screen 30): the chords the song got, not the whole progression: parts shorter than it
        // go on through it in turn (DIALOG-71: two 1-bar parts on Do Sol La m Fa: Do Sol).
        val placed = com.pocketstudio.model.ChordTrack.songScenes(p).flatMap { com.pocketstudio.model.ChordTrack.chordsOf(p, it) }.toSet()
        val names = tried?.progression?.let { pr ->
            val degrees = com.pocketstudio.model.ChordTrack.degreesOf(p, pr)
            (if (degrees.all { it in placed }) degrees else degrees.filter { it in placed }.distinct()).takeIf { it.isNotEmpty() }
                ?.joinToString(" ") { com.pocketstudio.model.ChordTrack.name(p, it, english) }
        }
        _done.value = if (names != null) tr("Fait : accords du morceau %s", names) else tr("Fait : accords du morceau changés")
        AppLog.add("Accords du morceau : ${tried?.progression ?: tried?.chords}")
    }

    /**
     * « Annuler » in the chords' sheet: the chords go back to those of before the tries; what was
     * done meanwhile stays.
     */
    fun cancelChords() {
        if (chordBefore == null) return
        val heard = sceneHeard()
        val songBefore = project.value
        writeChords(withoutTriedChords(project.value))
        endChordTrial()
        followPlaybackAfterHistory(heard, songBefore)
    }

    private val _noteClipboard = MutableStateFlow<com.pocketstudio.model.NoteClipboard?>(null)
    /** Notes copied in a piano roll: kept here, so they paste into any track and any part. */
    val noteClipboard: StateFlow<com.pocketstudio.model.NoteClipboard?> = _noteClipboard.asStateFlow()

    /** Copies [board] (said as coming from the track and part shown). */
    fun copyNotes(board: com.pocketstudio.model.NoteClipboard) {
        val p = project.value
        _noteClipboard.value = board.copy(from = "${com.pocketstudio.model.DefaultNames.shown(p.track(track).name)} · ${p.sceneTitle(p.scene)}")
    }

    private val _freezing = MutableStateFlow<Int?>(null)
    /** The instrument track being frozen (rendered), null: none. */
    val freezing: StateFlow<Int?> = _freezing.asStateFlow()

    /**
     * « Geler la piste »: track [id] rendered offline over the whole song (its strip alone: its
     * effects, sends and curves, not the master's) onto a new audio track; its notes stay, silent in
     * the song (the CPU of its sound is saved). One undo step; « Dégeler » brings it back.
     */
    fun freezeTrack(id: Int) {
        val p = project.value
        if (com.pocketstudio.model.Freeze.isFrozen(p, id) || p.instrumentTracks.none { it.id == id } || _freezing.value != null) return
        if (p.song.isEmpty()) {
            _notice.value = tr("Pour geler une piste, il faut un morceau : ajoute tes parties dans Structure.")
            return
        }
        if (p.audioTracks.size >= AudioTrack.MAX) {
            _notice.value = tr("Les huit pistes audio sont prises : libères-en une pour geler cette piste.")
            return
        }
        val frames = songFrames(p)
        val seconds = frames.toDouble() / OfflineExport.SAMPLE_RATE
        if (!com.pocketstudio.model.Freeze.fits(seconds)) {
            _notice.value = tr("Morceau trop long pour geler une piste (%d minutes au plus).", com.pocketstudio.model.Freeze.MAX_SECONDS / 60)
            return
        }
        // Past two minutes, rendered straight to mono (the stereo never held in full: memory).
        val mono = com.pocketstudio.model.Freeze.mono(seconds)
        if (!NativeEngine.isAvailable) return
        val name = "❄ " + com.pocketstudio.model.DefaultNames.shown(p.track(id).name)
        // The whole mix's volume (fades, the silence before a Drop) is the master's: it stays on the mix.
        val rendered = p.copy(automation = p.automation.filterNot { it.target.isMasterVolume })
        val life = trackLives.of(TrackLives.instrument(id))
        _freezing.value = id
        audioJob(tr("Gel de la piste…"), always = true) {
            try {
                // Its multizone instrument still being read: the frozen sound would be the synth stand-in.
                awaitSoundsLoaded()
                val job = finishOrRelease(Dispatchers.IO, OfflineExport::close) { OfflineExport() }!!
                val data = try {
                    describe(job, rendered, song = true, soloChannel = InstrumentTrack.mixerChannel(id), limited = false, masterFx = false)
                    withContext(Dispatchers.Default) {
                        if (mono) job.renderToArrayMono(frames, OfflineExport.SAMPLE_RATE.toLong()) else job.renderToArray(frames, OfflineExport.SAMPLE_RATE.toLong())
                    }
                } finally {
                    withContext(NonCancellable + Dispatchers.Main) { job.close() }
                }
                if (data.isEmpty()) throw UserMessage(tr("Le rendu a été interrompu."))
                // Like an audio track's file: mono past two minutes (half the memory).
                val pcm = Pcm(data, if (mono) 1 else 2, OfflineExport.SAMPLE_RATE)
                val (sample, prepared) = withContext(Dispatchers.IO) { padSamples.add(pcm, name) }
                // C18-rythme-466: another track may bear its number now: the frozen sound never goes on it.
                if (!stillThere(TrackLives.instrument(id), life)) {
                    prepared.native.close()
                    throw UserMessage(tr("La piste a été supprimée entre-temps : rien n'a changé."))
                }
                padSamples.register(prepared)
                val heard = sceneHeard()
                val songBefore = project.value
                val signature = com.pocketstudio.model.Freeze.signature(p, id)
                session.edit { q ->
                    com.pocketstudio.model.Freeze.frozen(q, id, sample.file, pcm.seconds, name)?.let { r ->
                        r.withAudioTrack(r.audioTracks.first { it.frozenFrom == id }.copy(frozenSignature = signature))
                    } ?: q
                }
                pushMixer()
                followPlaybackAfterHistory(heard, songBefore)
                if (com.pocketstudio.model.Freeze.isFrozen(project.value, id)) {
                    _done.value = tr("Fait : piste gelée (%s)", name)
                    AppLog.add("Piste gelée : $name, ${"%.1f".format(pcm.seconds)} s")
                }
            } finally {
                _freezing.value = null
            }
        }
    }

    /** « Dégeler »: the frozen sound's audio track goes, the notes play again. One undo step. */
    fun unfreezeTrack(id: Int) {
        val p = project.value
        if (!com.pocketstudio.model.Freeze.isFrozen(p, id)) return
        val heard = sceneHeard()
        session.edit { com.pocketstudio.model.Freeze.unfrozen(it, id) }
        pushMixer()
        followPlaybackAfterHistory(heard, p)
        _done.value = tr("Fait : piste dégelée (%s)", com.pocketstudio.model.DefaultNames.shown(p.track(id).name))
    }

    private val _automateTarget = MutableStateFlow<AutoTarget?>(null)
    /**
     * The control whose lane « Automatiser » opened from a knob (shown over the screen), null: none.
     * Its target, not its index: an undo or a lane removed meanwhile never shows another lane.
     */
    val automateTarget: StateFlow<AutoTarget?> = _automateTarget.asStateFlow()

    /**
     * « Automatiser » on a knob (appui long): its lane, made when there is none (along the song with
     * a point per beat, a quarter of a bar in 4/4, when there is a song; else on the loop), then
     * opened. A lane already there is opened as it is.
     */
    fun automateKnob(target: AutoTarget) {
        if (!target.isValid) return
        val index = project.value.automation.indexOfFirst { it.target == target }
        if (index < 0) {
            if (project.value.automation.size >= AutomationLane.MAX_LANES) {
                _notice.value = tr("%d réglages bougent déjà : retires-en un dans Mix pour en automatiser un autre.", AutomationLane.MAX_LANES)
                return
            }
            val song = project.value.song.isNotEmpty()
            val lane = if (song) AutomationLane(target, mode = AutomationLane.SONG, songPerBeat = true) else AutomationLane(target)
            session.edit { p -> p.copy(automation = p.automation + lane) }
            pushAutomation()
        }
        _automateTarget.value = target
    }

    fun closeAutomateLane() {
        _automateTarget.value = null
    }

    /** A song lane's points: one a bar, or one a beat (a quarter of a bar in 4/4). One undo step. */
    fun setLaneResolution(index: Int, perBeat: Boolean) {
        val lane = project.value.automation.getOrNull(index) ?: return
        if (lane.songPerBeat == perBeat) return
        session.edit { p ->
            p.copy(automation = p.automation.mapIndexed { i, l ->
                if (i != index) l else if (perBeat) l.perBeat(p.beatsPerBar) else com.pocketstudio.model.perBar(l, p.beatsPerBar)
            })
        }
        if (NativeEngine.isAvailable) project.value.automation.getOrNull(index)?.let { pushSongCurve(project.value, index, it) }
    }

    // --- Export ----------------------------------------------------------------------------

    /**
     * Lot 6, U5: the Mode simple's « Partager » keeps its format (M4A / WAV) in [com.pocketstudio.app.export.SharePrefs];
     * once one was chosen there, the Mix (Pro) starts from it and follows each new choice (its own FLAC stays until then).
     */
    private val sharePrefs = app.getSharedPreferences(com.pocketstudio.app.export.SharePrefs.PREFS, android.content.Context.MODE_PRIVATE)

    private fun sharedFormat(): ExportFormat? =
        sharePrefs.getString(SHARE_FORMAT_KEY, null)?.let { com.pocketstudio.app.export.SharePrefs.parse(it) }

    private val sharedFormatListener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if (key == SHARE_FORMAT_KEY) sharedFormat()?.let { f -> _export.value = _export.value.copy(format = f) }
    }

    private val _export = MutableStateFlow(ExportUi().let { e -> sharedFormat()?.let { e.copy(format = it) } ?: e })

    init {
        sharePrefs.registerOnSharedPreferenceChangeListener(sharedFormatListener)
    }
    /** The export settings, « La scène » as long as the current scene unless a length was picked. */
    val export: StateFlow<ExportUi> = combine(_export, project, remixSeconds, exportPartTick) { e, p, _, _ ->
        withExportPart(e, p).forProject(sceneBars(p), p.song.isNotEmpty(), exportEnd(p))
            .copy(parts = p.song.size, songBars = (p.song.sumOf { p.partSteps(it).toLong() } / p.stepsPerBar.coerceAtLeast(1)).toInt())
    }
        .stateIn(viewModelScope, SharingStarted.Eagerly, ExportUi().forProject(sceneBars(project.value), project.value.song.isNotEmpty()))
    private var running: OfflineExport? = null

    private fun sceneBars(p: Project) = (p.currentSceneContent().stepsFor(p.stepsPerBar) / p.stepsPerBar).coerceIn(1, MAX_EXPORT_BARS)

    /** Where the audio clips and the remix's song end (its length from the stems loaded when the project does not know it). */
    private fun exportEnd(p: Project): Int =
        p.exportEndBars(p.remix.seconds.takeIf { it > 0 } ?: remixSeconds.value.takeIf { stemsId == p.remix.setId } ?: 0.0)

    fun setExportBars(bars: Int) {
        val max = maxOf(MAX_EXPORT_BARS, exportEnd(project.value).coerceAtMost(MAX_LONG_EXPORT_BARS))
        _export.value = _export.value.copy(bars = bars.coerceIn(1, max), barsChosen = true)
    }

    fun setExportWhat(what: ExportWhat) {
        _export.value = _export.value.copy(what = what, whatChosen = true)
    }

    fun setExportFormat(format: ExportFormat) {
        _export.value = _export.value.copy(format = format, formatChosen = true)
    }

    fun setExportFade(fade: ExportFade) {
        _export.value = _export.value.copy(fade = fade, fadeChosen = true)
    }

    fun setExportNoLimiter(on: Boolean) {
        _export.value = _export.value.copy(noLimiter = on)
    }

    /** « 44,1 kHz » for the next exports (48 kHz otherwise). */
    fun setExportCdRate(on: Boolean) {
        _export.value = _export.value.copy(cdRate = on)
    }

    /** « 16 bits » for the next WAV and FLAC exports (24 otherwise). */
    fun setExportBits16(on: Boolean) {
        _export.value = _export.value.copy(bits16 = on)
    }

    /** The master's « Cible » (saved with the project): the engine brings the mix to its loudness. */
    fun setLoudnessTarget(target: com.pocketstudio.model.LoudnessTarget) {
        session.edit("mix-loudness-target") { p -> p.copy(mixer = com.pocketstudio.model.LoudnessTargets.withTarget(p.mixer, target)) }
        sendLoudnessTarget()
    }

    /**
     * Audit ultra round 1 (n° 13-15): « Volume visé », the one loudness target of the app (Auto, Club,
     * Streaming, Apple Music, a free value, none): every screen, the engine and the export read it.
     */
    fun chooseLoudnessTarget(choice: com.pocketstudio.model.TargetChoice, freeLufs: Float? = null) {
        session.edit(if (choice == com.pocketstudio.model.TargetChoice.FREE) "pro-target" else "mix-loudness-target") { p ->
            p.copy(mixer = com.pocketstudio.model.LoudnessTargets.choose(p.mixer, choice, freeLufs))
        }
        sendLoudnessTarget()
    }

    /**
     * Lot RESTES, R2 (S-g21): the style of the course being played (null: no course). A tutorial's project
     * keeps no style of its own, yet its target, its badge and its export aim at the course's.
     */
    @Volatile private var courseStyle: String? = null

    /** The course style the loudness target follows (the share sheet says its target). */
    val courseStyleNow: String? get() = courseStyle

    /** The course style the loudness target follows (tests; the share sheet moves to [courseStyleNow]). */
    internal val courseStyleForTest: String? get() = courseStyle

    /** The target [p] is brought to here: its own, or its course's when it has no style (lot RESTES, R2). */
    internal fun targetLufsOf(p: Project): Float? = com.pocketstudio.model.LoudnessTargets.of(p, courseStyle)

    /** Lot RESTES, R2: a course of [style] starts (null: it ends); the live target follows at once. */
    fun setCourseStyle(style: String?) {
        if (courseStyle == style) return
        courseStyle = style
        sendLoudnessTarget()
        // T12-05: the Guide's target follows at once (only a Guide already made: it reads the style when it starts).
        if (guideMade.isInitialized()) guide.courseStyleChanged()
    }

    /** The project's target to the live engine, after any gain found for another one is forgotten. */
    private fun sendLoudnessTarget() {
        if (!NativeEngine.isAvailable) return
        forgetOtherDrive()
        NativeEngine.setLoudnessTarget(loudnessLufs(project.value))
    }

    /** What [p] aims at: the loudness, and over the whole song or its loud part. */
    private fun loudnessAim(p: Project): Pair<Float?, Boolean> = targetLufsOf(p) to com.pocketstudio.model.LoudnessTargets.wholeSong(p.mixer)

    /**
     * C18-rythme-464: the gain the engine was given was found for another aim: forgotten, so that ▶
     * starts from what the song needs now. Never while the song plays (its volume would jump): at the next ▶.
     */
    private fun forgetOtherDrive() {
        val given = liveDriveGivenAim ?: return
        if (_transport.value.playing || given == loudnessAim(project.value)) return
        NativeEngine.resetLoudnessEstimate()
        liveDriveGivenAim = null
        liveDriveGiven = null
        liveDrivePlayedKey = null
    }

    private fun loudnessLufs(p: Project): Float? {
        // Lot E: syncEngine sends the target from here (live, or into an export being described): the
        // master pro's settings go with it, to the same engine.
        pushMasterPro(p)
        return targetLufsOf(p)
    }

    /** Lot E: the pro target's mode, the ceiling and the limiter's settings (the defaults: the master as before). */
    private fun pushMasterPro(p: Project) {
        val pro = p.mixer.pro ?: com.pocketstudio.model.MasterPro()
        // « Streaming » and the pro values aim at the whole song (as the platforms measure it), « Auto » and « Club » at the Drop.
        NativeEngine.setTargetWholeSong(com.pocketstudio.model.LoudnessTargets.wholeSong(p.mixer))
        NativeEngine.setMasterCeiling(pro.ceilingDb)
        NativeEngine.setLimiterAttack(pro.attack)
        NativeEngine.setLimiterRelease(pro.release)
    }

    // --- Lot E, « Master pro » ------------------------------------------------------------------
    /** The pro master's settings, the « A/B » state and the reference song. */
    private val masterProMade = lazy {
        com.pocketstudio.app.mixer.MasterProController(
            viewModelScope, getApplication(), project,
            edit = { label, f -> session.edit(label) { p -> p.copy(mixer = p.mixer.copy(pro = f(p.mixer.pro ?: com.pocketstudio.model.MasterPro()).takeUnless { it.isDefault })) } },
            sync = ::sendLoudnessTarget,
            setInsertType = ::setInsertType,
            setMonoBass = { hz -> session.edit("mix-mono-bass") { p -> p.copy(mixer = p.mixer.copy(monoBassHz = hz)) }; if (NativeEngine.isAvailable) NativeEngine.setMonoBass(hz) },
            projectId = { projectId },
        )
    }
    val masterPro: com.pocketstudio.app.mixer.MasterProController by masterProMade

    /** Lot E: what the mixer's « Avancé » panels act through (MixerActions.pro). */
    val masterProActions: com.pocketstudio.app.mixer.MasterProActions by lazy {
        com.pocketstudio.app.mixer.MasterProActions(masterPro, masterPro.live, ::setExportOptions)
    }

    /** Lot E: « Avancé » › the file's final form. */
    fun setExportOptions(options: com.pocketstudio.app.export.ExportOptions) {
        // R56: a part chosen now is the one of the song as it is now (earlier versions forgotten).
        if (options.part != withExportPart(_export.value, project.value).pro.part) {
            exportPartFor.clear()
            exportPartLast = null
            options.part?.let { recordExportPart(project.value.song, it) }
        }
        _export.value = _export.value.copy(pro = options)
    }

    fun setStemsWithMaster(on: Boolean) {
        _export.value = _export.value.copy(stemsWithMaster = on)
    }

    /** The master's gain before the limiter, in dB (saved with the project). */
    fun setMasterDb(db: Float) {
        session.edit("mix-master-db") { p -> p.copy(mixer = p.mixer.copy(masterDb = db.coerceIn(Mixer.MASTER_MIN_DB, Mixer.MASTER_MAX_DB))) }
        if (NativeEngine.isAvailable) NativeEngine.setMasterGain(project.value.mixer.masterGain)
    }

    /**
     * Tour 9 (T19, blocker): [files] made to be shared (a share export that ended, Mix's « Partager » on its file): the
     * Guide's « Prêt à partager ? » is done, so the tuto's « Partage ton morceau » ticks. [from]: where, for the report.
     */
    fun shareReady(files: List<File>, from: String) {
        if (files.isEmpty()) {
            AppLog.add("Partage ($from) : aucun fichier à partager")
            return
        }
        guide.markDone(com.pocketstudio.model.tuto.TutoChecks.SHARED_CARD, "keep")
        AppLog.add("Partage ($from) : ${files.size} fichier(s) prêt(s), « Prêt à partager ? » fait")
    }

    /** Files of a finished « Partager mon morceau », for the share sheet (the screen opens it). */
    private val _shareRequests = kotlinx.coroutines.channels.Channel<List<File>>(kotlinx.coroutines.channels.Channel.CONFLATED)
    val shareRequests: kotlinx.coroutines.flow.Flow<List<File>> = _shareRequests.receiveAsFlow()

    /**
     * « Partager mon morceau »: the whole song (or the scene looped when there is none) in M4A
     * (or WAV, as « Prêt à partager ? » chose), with a short fade, then the share sheet. The
     * export card's own choices stay as they were.
     */
    fun shareSong(format: ExportFormat = ExportFormat.M4a, title: String? = null) {
        shareTakesRename(title)
        val p = project.value
        // Testers (lot « tuto 5 »): « Partager » touched twice in a row makes one song, one share menu.
        if (stillEnding(share = true) || _export.value.running || exportJobLive || shareWaiting) return
        if (!NativeEngine.isAvailable) {
            _export.value = _export.value.copy(sharing = true, error = tr("Le moteur audio n'a pas démarré : ferme l'appli puis rouvre-la."))
            return
        }
        // Nothing is left to stop here: an « Annuler » touched as the last export ended does not hold this one.
        exportCancelled = false
        // A take just stopped may still be being written: the song waits for it.
        shareWaiting = true
        viewModelScope.launch {
            try { shareAfterTake(format, title) } finally { shareWaiting = false }
        }
    }

    /** « Annuler » touched on an export that has not ended yet: a new one asked meanwhile says so (C18-fichiers-34). */
    private fun stillEnding(share: Boolean): Boolean {
        if (!exportCancelled || !(exportJobLive || shareWaiting)) return false
        _export.value = _export.value.copy(running = false, stage = null, sharing = share, error = tr("Un partage est déjà en cours : attends qu'il finisse."), files = emptyList())
        return true
    }

    /** « Partager mon morceau » waiting for a take being written (one at a time, see [shareSong]). */
    private var shareWaiting = false

    private suspend fun shareAfterTake(format: ExportFormat, title: String? = null) {
        if (_takeSaving.value) {
            _export.value = _export.value.copy(sharing = true, running = true, progress = 0f, stage = tr("Écriture de la prise…"), error = null, files = emptyList())
            takeJob?.join()
            _export.value = _export.value.copy(running = false, stage = null)
            // « Annuler » touched while the take was written (lot 1: it always works).
            if (exportCancelled) {
                exportCancelled = false
                _export.value = _export.value.copy(sharing = _export.value.sharing && _export.value.error != null)
                return
            }
        }
        val now = project.value
        // T5-8MES (recette tel-06): the loop's length picked in Mix or in « Prêt à partager ? » is the one sent.
        val chosen = _export.value.takeIf { it.barsChosen }?.bars
        startExport(com.pocketstudio.app.export.ShareSong.settings(now.song.isNotEmpty(), sceneBars(now), exportEnd(now), format, chosen).copy(fileTitle = title), share = true)
    }

    /** Closes the « Partager mon morceau » window after an error. */
    fun dismissShare() {
        _export.value = _export.value.copy(sharing = false, error = null)
    }

    /** Frames of the whole song (each part: its scene's length × its repeats). */
    private fun songFrames(p: Project): Long = ExportSpan.songFrames(p)

    /**
     * Describes the project to an export engine. For the song, the first part's scene plays first
     * and each next scene is staged half a step into the part before it, swapping on its last bar line.
     */
    private fun describe(job: OfflineExport, p: Project, song: Boolean, soloChannel: Int?, limited: Boolean = true, masterFx: Boolean = true, dry: Boolean = false) {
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

    private fun describeInto(job: OfflineExport, p: Project, song: Boolean, soloChannel: Int?, limited: Boolean, masterFx: Boolean) {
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

    /** Lot E: a stem rendered, waiting for the others' length before it is packed. */
    private class HeldStem(val index: Int, val wav: File)

    /** Lot E: the « sans les envois » files of each send's return (reverb, echo) the project uses. */
    private fun returnStems(p: Project): List<Pair<String, Int?>> = listOfNotNull(
        ("reverbe" to RETURN_REVERB_STEM).takeIf { p.mixer.channels.any { c -> (c.sends.getOrNull(0) ?: 0f) > 0f } },
        ("echo" to RETURN_ECHO_STEM).takeIf { p.mixer.channels.any { c -> (c.sends.getOrNull(1) ?: 0f) > 0f } },
    )

    /** The bus (0 reverb, 1 echo) whose return a stem holds alone, or null. */
    private fun returnStemBus(solo: Int?): Int? = when (solo) {
        RETURN_REVERB_STEM -> 0
        RETURN_ECHO_STEM -> 1
        else -> null
    }

    /** Lot E: a held stem's WAV into FLAC or M4A (an M4A over the ceiling once decoded: encoded lower, never rendered again). */
    private suspend fun packStem(app: Application, h: HeldStem, settings: ExportUi, count: Int, ceilingDb: Float, m4aCeiling: Float): File {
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
    private suspend fun tagAndReport(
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
     * The song bench (app test `SongBenchExport`, with a recording [NativeEngine.sink]): the song
     * as « Exporter › Morceau » renders it with the card's first settings, once the sounds are in
     * (same waits, lengths and calls as [startExport]) into [file].
     */
    internal suspend fun renderSongForBench(job: OfflineExport, file: File): ExportResult {
        awaitSoundsLoaded()
        val p = project.value
        val settings = ExportUi().forProject(sceneBars(p), p.song.isNotEmpty()).copy(what = ExportWhat.Song)
        val (frames, _, fadeFrames, tailFrames) = ExportSpan.of(settings, p)
        describe(job, p, song = true, soloChannel = null, limited = settings.limited, masterFx = settings.masterFx)
        return job.render(file, frames, tailFrames, fadeFrames, autoTail = true, floatWav = !settings.limited)
    }

    /**
     * Waits (15 s at most) until the project's sounds are in: pad sounds, General MIDI banks,
     * multizone instruments still being read, the remix's stems and stretches. An offline render
     * started before would have the kit and the synth stand-in in their place. [whole] (a file made to
     * be kept or shared, C18-remix-145): as long as it takes, [waiting] called when it does; « Annuler » ends it.
     */
    private suspend fun awaitSoundsLoaded(whole: Boolean = false, waiting: () -> Unit = {}) {
        var said = false
        if (samplesLoad?.isActive == true) { said = true; waiting() }
        samplesLoad?.join()
        // The instruments the project plays (its tracks' and their layers') asked for first: a render
        // started before anything looked for them (the project just opened, the stream not started
        // yet) would find none being read and go ahead with the synth stand-in.
        loadTrackFonts()
        loadMultiBanks()
        // The song too, when nothing asked for it yet.
        if (whole && project.value.remix.setId.let { it != null && it != stemsId } && stemsJob?.isActive != true) pushRemix()
        var waited = 0
        while ((loadingBanks.isNotEmpty() || loadingMulti.isNotEmpty() || stemsJob?.isActive == true || remixStretchJob?.isActive == true || stretchJob?.isActive == true || fitJob?.isActive == true) &&
            (whole || waited < 300)
        ) {
            if (waited++ == 0 && !said) waiting()
            kotlinx.coroutines.delay(50)
        }
    }

    /** Tests and the live bench: waits as an export does until the project's sounds are in. */
    @androidx.annotation.VisibleForTesting
    internal suspend fun awaitSoundsLoadedForTest() = awaitSoundsLoaded()

    // --- S6 son (G5): « ce que j'entends = ce que j'envoie » -----------------------------------
    // The live loudness gain used to start at 0 dB and rise for 11 to 32 s (an Intro 6.5 LU low, a
    // first Drop 1.4 LU under the export). For an assistant's song whose target is on its Drop (mix
    // version 2 and later), the drive is found offline as the export finds it (FirstListen.loudPart:
    // the fullest Drop rendered on its own by a private engine, its loud part brought to the target
    // within the chain's 3 LU) and given to the live engine before ▶ (NativeEngine.setKnownDrive: it
    // glides there and is settled, coming down only on a loss past the cap). Projects aimed at the
    // whole song (mix version 1) keep the live estimate as before.
    // (its state is declared next to [projectId]: the init blocks start it)

    private fun liveDriveWanted(p: Project) = p.mixVersion >= Project.MIX_V2 && p.song.isNotEmpty() && p.style != null

    /**
     * The song's shape and sound as the estimate heard it: another song made here, or (REVIEW S6)
     * another sound or mix on its tracks, estimates again.
     */
    private fun liveDriveKeyOf(p: Project): Int = java.util.Objects.hash(p.song, p.style, p.tempoBpm, p.mixVersion, p.allScenes.size, liveSoundKeyOf(p))

    /**
     * What the tracks sound like: their sounds and layers, each strip's effects, sends and quick
     * controls, the master's effects and buses, the 303's sound. Not the faders, pans, mutes nor
     * solos (son 8 review: soloing the hi-hat while playing must not estimate the drive on it).
     */
    internal fun liveSoundKeyOf(p: Project): Int = java.util.Objects.hash(
        p.instrumentTracks.map { listOf(it.engine, it.synth, it.plaits, it.instrument, it.sampled, it.multi, it.voice808, it.layers) },
        p.mixer.channels.map { listOf(it.inserts, it.sends, it.macros) }, p.mixer.master, p.mixer.buses, p.mixer.masterDb, p.mixer.target,
        p.acid.sound,
    )

    /**
     * REVIEW S6: a change of sound or mix (a track's sound, an effect, a fader) makes the live gain
     * found before it stale (a softer sound kept a gain set for a louder one): once the edits have
     * stopped for [LIVE_DRIVE_SETTLE_MS], it is estimated again (an export's own gain, found on the
     * sound before, gives way to it too).
     */
    private fun watchSoundForLiveDrive() {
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
    private fun estimateLiveDrive() {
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
    private fun knownLevelOf(p: Project, report: com.pocketstudio.engine.ExportReport): Float {
        val loud = report.loudLufs ?: return Float.NaN
        return if (p.mixVersion >= Project.MIX_V4) (loud - report.driveDb + report.lossDb).toFloat() else Float.NaN
    }

    /**
     * The known drive to the live engine; with mix version 4 its level first (MasterChain::setKnownLevel:
     * an Intro quieter than that, limited harder, leaves the drive where the export has it). The
     * projects made before send the drive alone, as in S6.
     */
    private fun giveKnownDrive(p: Project, drive: Float, level: Float) {
        liveDriveGiven = drive
        liveDriveGivenAim = loudnessAim(p)
        if (p.mixVersion >= Project.MIX_V4) NativeEngine.setKnownLevel(level)
        NativeEngine.setKnownDrive(drive)
    }

    /** The live bench and tests: the estimate started (if any) is done. */
    @androidx.annotation.VisibleForTesting
    internal suspend fun awaitLiveDriveForTest() {
        estimateLiveDrive()
        liveDriveJob?.join()
    }

    /** Tests: [pack] counts as an instrument still being read into memory (null: none any more). */
    @androidx.annotation.VisibleForTesting
    internal fun holdMultiLoading(pack: String?) {
        if (pack == null) loadingMulti.clear() else loadingMulti += pack
        _multiLoading.value = loadingMulti.toSet()
    }

    /** The « vidéo 9:16 » is being made ([com.pocketstudio.app.export.video.VideoExportViewModel]): no export meanwhile. */
    @Volatile internal var videoBusy = false

    /** An export is being made (the card's, « Partager », the video, the pads' files): one private render at a time. */
    val exportBusy: Boolean get() = running != null || exportJobLive || videoBusy || padLive.perf.busy

    /**
     * The « vidéo 9:16 » (phase 39): the song (or the scene looped when there is none) as
     * « Partager » renders it, from its start for [frames] frames, into the 24-bit WAV [file], the
     * master held under the M4A's ceiling (the video's sound is AAC too). Once the sounds are in
     * (same waits as [startExport]); the export itself is not changed. Worker side: call from a
     * coroutine, [job] is cancelled through [OfflineExport.cancel].
     */
    internal suspend fun renderForVideo(job: OfflineExport, file: File, frames: Long, onRenderStart: () -> Unit = {}): ExportResult {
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
    fun exportWav() {
        startExport(cardExportSettings(project.value), share = false)
    }

    /** The card's settings as « Exporter » runs them on [p]. */
    private fun cardExportSettings(p: Project) = withExportPart(_export.value, p).forProject(sceneBars(p), p.song.isNotEmpty(), exportEnd(p))

    /** The length the card's next export renders (tests: three exports in a row, parts removed). */
    internal fun nextExportSpan(): ExportSpan = project.value.let { exportSpan(cardExportSettings(it), it) }

    /**
     * [ExportSpan.of], a loop's tail held to one loop length (lot C04, SEA-54): a 1-bar loop rendered
     * 2 s of music then up to 10 s of tail, the bar sitting near the middle for long seconds.
     */
    private fun exportSpan(settings: ExportUi, p: Project): ExportSpan = ExportSpan.of(settings, p).let { span ->
        if (settings.what == ExportWhat.Loop) span.copy(tailFrames = minOf(span.tailFrames, span.keptFrames)) else span
    }

    /** Renders with [settings] (the card's, or « Partager mon morceau »'s with [share]). */
    private fun startExport(settings: ExportUi, share: Boolean) {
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
            _export.value = shown.copy(error = tr("Le morceau est vide : ajoute des parties dans Structure."), files = emptyList())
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
        com.pocketstudio.app.export.ExportRun.begin(app, tr("Fichier de « %s »", com.pocketstudio.model.DefaultNames.shown(p.name)), ::cancelExport)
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
                        // S5: the live target settles on the drive the whole song needed.
                        report?.takeIf { p.mixVersion >= Project.MIX_V2 && it.loudLufs != null && settings.what == ExportWhat.Song }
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
            } finally {
                // Whatever ended it (even an error that is not an Exception), the window never stays on a run that is over.
                if (_export.value.running) _export.value = _export.value.copy(running = false, stage = null, sharing = _export.value.sharing && _export.value.error != null)
                // C18-rythme-221: even after an error that is not an Exception (memory full), no copy of an unfinished export stays.
                if (copies.isNotEmpty()) withContext(NonCancellable + Dispatchers.IO) { WavExporter.removeCopies(app, copies) }
                exportHold?.end()
                padSamples.hold(emptyList(), p.tempoBpm)
                afterRender()
                exportCancelled = false
                exportJob = null
                com.pocketstudio.app.export.ExportRun.end(ending)
            }
        }
    }

    /** The word an export's file name gets for [p]'s target: « club », « streaming », « apple-music », « -11lufs »; null for « Auto » or none. */
    private fun targetFileWord(p: Project): String? = when (com.pocketstudio.model.LoudnessTargets.choiceOf(p.mixer)) {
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
    private fun decodedTruePeak(app: Application, file: File, isCancelled: () -> Boolean, progress: (Float) -> Unit = {}): Double? =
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

    /** The project's notes as a MIDI file (the whole song when there is one), copied to Music. */
    fun exportMidi() {
        val app = getApplication<Application>()
        val p = project.value
        viewModelScope.launch {
            try {
                val file = withContext(Dispatchers.IO) {
                    val wav = WavExporter.newFile(app, WavExporter.nameWith(com.pocketstudio.model.DefaultNames.shown(p.name), if (p.song.isNotEmpty()) fileWord("morceau") else null))
                    val mid = File(wav.parentFile, wav.nameWithoutExtension + ".mid")
                    mid.writeBytes(com.pocketstudio.model.MidiFile.export(p))
                    mid
                }
                val music = withContext(Dispatchers.IO) { WavExporter.copyToMusic(app, file, "audio/midi") }
                // T5-ALERTE: the MIDI file is the song as it was when asked for (the WAV made before it kept its own mark: « a changé »).
                _export.value = _export.value.copy(files = listOf(file), savedInMusic = music, error = null, loudness = null, truePeakDb = null, seconds = null,
                    madeFrom = ExportUi.madeHash(p))
                AppLog.add("Export MIDI : ${file.length()} octets")
            } catch (e: Exception) {
                _export.value = _export.value.copy(error = tr("Le partage MIDI a échoué : %s", e.message))
            }
        }
    }

    /** A MIDI file's notes into the current scene (piano roll, drum pads, tempo): one undo step. */
    fun importMidi(uri: Uri) {
        val app = getApplication<Application>()
        val onto = track  // the one shown when asked, whatever is touched while the file is read
        viewModelScope.launch {
            try {
                val content = withContext(Dispatchers.IO) {
                    val bytes = app.contentResolver.openInputStream(uri)?.use { input ->
                        val out = java.io.ByteArrayOutputStream()
                        val buf = ByteArray(64 * 1024)
                        while (true) {
                            val n = input.read(buf)
                            if (n < 0) break
                            out.write(buf, 0, n)
                            if (out.size() > MAX_MIDI_BYTES) throw UserMessage(tr("Ce fichier MIDI est trop gros."))
                        }
                        out.toByteArray()
                    } ?: throw UserMessage(tr("Le fichier n'a pas pu être ouvert."))
                    com.pocketstudio.model.MidiFile.read(bytes)
                }
                if (content.notes.isEmpty()) throw UserMessage(tr("Aucune note dans ce fichier MIDI."))
                val drumsOnly = content.notes.all { it.channel == com.pocketstudio.model.MidiFile.DRUM_CHANNEL }
                // C18-rythme-46: a frozen track keeps its notes for « Dégeler »; a file of drums alone goes to the pads.
                if (!drumsOnly && refusedFrozen(onto, tr("Piste gelée : « Dégeler » pour modifier ses notes."))) return@launch
                session.edit { p ->
                    val read = com.pocketstudio.model.MidiFile.importInto(p, content)
                    // The melody goes on the track shown (AIL-01): the first one keeps its notes.
                    if (onto == 0 || drumsOnly) read
                    else {
                        val shown = read.track(onto)
                        val notes = shown.notes.copy(steps = read.synthNotes.steps, notes = read.synthNotes.notes, hidden = emptyList())
                        read.copy(synthNotes = p.synthNotes).withTrack(shown.copy(notes = notes)).sanitized()
                    }
                }
                syncEngine()
                AppLog.add("Import MIDI : ${content.notes.size} notes")
                _transcription.value = SampleTask.Idle
            } catch (e: Exception) {
                _transcription.value = SampleTask.Failed(if (e is UserMessage) e.message!! else tr("Ce fichier MIDI n'a pas pu être lu (%s).", e.message))
            }
        }
    }

    private var exportJob: kotlinx.coroutines.Job? = null

    /**
     * An export job not over yet, a cancelled one still unwinding included (its render may still
     * be running and copying banks on its worker). A completed job left in the field (an export
     * that ended without suspending, so its `finally` ran before the assignment) counts as free.
     * Not `isActive`: that is false as soon as « Annuler » is touched, before the render stops.
     */
    private val exportJobLive: Boolean get() = exportJob?.isCompleted == false
    @Volatile private var exportCancelled = false

    fun cancelExport() {
        exportCancelled = true
        running?.cancel()
        // Lot 1: whatever step it is in (waiting for the sounds, between two steps), the export stops now.
        exportJob?.cancel()
        // Testers (lot « tuto 5 »): « Annuler » closes « Je prépare ton morceau… » at once; the run ends behind it
        // (its files deleted, no share menu). A run with no job left (it died) is let go too.
        _export.value = if (!exportJobLive && !_takeSaving.value) _export.value.copy(running = false, stage = null, sharing = false)
        else _export.value.copy(sharing = false)
    }

    override fun onCleared() {
        sharePrefs.unregisterOnSharedPreferenceChangeListener(sharedFormatListener)
        liveRemix.close()
        stemBoardMade?.stop()  // the stretch heard alone goes with the screen
        exportCancelled = true  // a conversion in progress stops and leaves no file behind
        resampleCancelled = true
        resampling?.cancel()
        // « Enregistrer ce que je joue » armed or recording: its native buffer freed (FIX-1).
        padLive.played.release()
        // Master pro: this project's reference song leaves the engine with it (FIX-1).
        if (masterProMade.isInitialized()) masterPro.close()
        // A Live take recording: kept as it was played up to the bar being played, written into
        // the song at the next opening (the screen's scope is gone: nothing can be written here).
        when (_take.value) {
            // On the journal's own writer: it outlives this screen, and the next one reads after it.
            is com.pocketstudio.app.live.TakeUi.Recording -> keepTakeJournal()
            is com.pocketstudio.app.live.TakeUi.Armed -> dropTakeJournal(performance)
            else -> Unit
        }
        performance = null
        // « Écouter seul »: the engine outlives this project, its temporary solos must not (a pad
        // strip left soloed would silence the next project's drums).
        _alone.value?.let { a ->
            _alone.value = null
            releaseAlone(a)
        }
        // The last edits (after the flush of ON_STOP, or never flushed) reach the disk all the same;
        // a save being written is waited for too (the next screen, or a trash, waits for these).
        val placed = unsavedTakes.toList()
        if (!session.settled || placed.isNotEmpty()) ClosingSaves.launch {
            if (session.flush()) placed.forEach { PendingTakes.remove(store.folder(projectId), it) }
        }
        // A take in progress is kept: written into the project away from this screen, it is on
        // its track the next time the project opens.
        recordHandle.takeIf { it != 0L }?.let { handle ->
            AppLog.add("Prise en cours gardée à la fermeture")
            TakeVault.app.finish(takeRequest(handle, _audioRecording.value?.waiting ?: false))
        }
        recordHandle = 0L
        bankDownloads.values.forEach { it.set(true) }
        fonts.values.forEach { it.close() }
        fonts.clear()
        multiBanks.values.forEach { it.close() }
        multiBanks.clear()
        micThread.close()
        running?.cancel()
        recorder?.stop()
        padSamples.close()
        tempoFits.close()
        stems?.close()
        stretched?.close()
        if (NativeEngine.isAvailable) NativeEngine.stopTransport()
        PlaybackService.stopAfterTakes(getApplication())
    }

    companion object {
        /** Hand-tuned sounds remembered per track for the kept sounds' ask (COQUILLE-7). */
        private const val TUNED_KEPT = 32
        /** The length of a name the app gives a track, and how many of them are remembered ([givenNames]). */
        private const val NAME_MAX = 40
        private const val GIVEN_MAX = 300
        private const val GIVEN_NAMES = "names"
        /** [com.pocketstudio.app.export.SharePrefs]' key for the format chosen in « Partager » (its only one). */
        private const val SHARE_FORMAT_KEY = "format"

        /** Tour 11 (B a): the bar's share for the renders of separate tracks packed afterwards (FLAC, M4A). */
        private const val PACKED_STEMS_RENDER_SHARE = 0.85f
        /** A microphone sample louder than this is the take's first sound (step 7b, an audio cell's bar line). */
        private const val MIC_ONSET = 0.02f
        /** [beforePress]'s key for a row or « ■ Tout » (a column's key is never empty). */
        private const val ROW_PRESS = ""
        const val PROJECT_ID = "projet-1"
        /** The tutorial's examples last at least this many bars (a one-bar loop goes round). */
        const val EXAMPLE_MIN_BARS = 4
        const val BUSY_TRACK_SOUND = "Préparation du son…"
        /** How early (sixteenths) a note played ahead of the first step still lands on it. */
        private const val EARLY_STEPS = 1.0
        /** A key pressed up to this much before a Live take's first step starts with the take (it rounds there). */
        private const val LIVE_EARLY_STEPS = 0.5

        /** The longest export whose M4A is decoded again to check its peak (an hour). */
        private const val MAX_CHECK_SECONDS = 3600.0

        /** Below this a rendered pad is silence (about -80 dBFS): no pad for it. */
        private const val SILENT = 1e-4f
        /** The beat tracker's share of agreeing beats under which a sound is taken as having no tempo. */
        private const val MIN_TEMPO_CONFIDENCE = 0.3f

        /** The first project of a new install, and the "Rythme de départ" choice: a beat and an acid line. */
        fun starterProject(name: String = "Mon premier rythme"): Project {
            var drums = DrumPattern()
            DrumKitInfo.starterHits.forEach { (lane, steps) -> steps.forEach { drums = drums.toggle(lane, it) } }
            val acid = AcidGenerator().generate(AcidPattern(), AcidGenerator.NOTE_SETS[5])
            return Project(name = name, drums = drums, acid = acid)
        }
        /** A take whose project could not be saved (a full phone): how long before trying again. */
        const val TAKE_SAVE_RETRY_MS = 15_000L
        const val MAX_MIDI_BYTES = 4 * 1024 * 1024
        /** The REC line warns when this many song parts are left, or bars before the effects' end. */
        const val TAKE_PARTS_WARNING = 8
        /** A launch tapped this long (ms) after its line, beyond the output latency, still goes on it. */
        const val LAUNCH_GRACE_MS = 60.0

        /**
         * [launchGraceSteps] for an output [latencyMs] late, at [bpm], launches every [launchSteps]:
         * at most half the quantum, and (revue neuve, MINEUR 6) at most a beat, so a late tap with a
         * Bluetooth output at a fast tempo never starts a scene half a bar in.
         */
        internal fun launchGrace(latencyMs: Double, bpm: Double, launchSteps: Int): Double =
            ((latencyMs + LAUNCH_GRACE_MS) / 1000.0 * bpm / 15.0).coerceAtMost(launchSteps / 2.0).coerceAtMost(4.0)
        const val TAKE_BARS_WARNING = 16
        /** Stems export: one render per mixer channel. */
        /** A song automation lane spans at least this many bars (the song can be shorter or empty). */
        const val SONG_LANE_MIN_BARS = 8
        /** Steps ahead of the one heard for a song position put right ([alignSongPosition]): the command is always there in time. */
        const val SONG_MARK_AHEAD = 2
        /** Longest microphone take (34 MB of memory). */
        /** A take lasts 5 minutes at most (a whole song: 57 MB of mono float in memory). */
        const val MAX_AUDIO_SECONDS = 300
        /** App away: how long the engine still runs for a Pad Live take to reach its bar line (10.5 s for 7 beats at 40 BPM). */
        const val TAKE_END_MS = 12_000L
        /** Audit ultra round 1 (n° 31): how long « Rien n'a été joué pendant la prise » stays. */
        const val TAKE_EMPTY_MS = 6000L
        const val MAX_EXPORT_BARS = 64
        /** A loop export may run on to the end of an audio clip or of the remix's song, up to this. */
        const val MAX_LONG_EXPORT_BARS = 1024
        private val AUDIO_EXTENSIONS = setOf("wav", "mp3", "flac", "m4a", "aac", "ogg", "opus", "aif", "aiff")
        /** After the last bar, releases, reverbs and echoes ring out until silent (−90 dBFS), ten seconds at most. */
        const val MAX_TAIL_FRAMES = ExportSpan.MAX_TAIL_FRAMES
        /** The master limiter's ceiling of a WAV (dBTP, the engine's MasterChain::kDefaultCeilingDb): an M4A searches its drive there (S6). */
        const val MASTER_CEILING_DBTP = -1f
        /** Lot E: the « Réverbe » and « Écho » files of separate tracks without their sends (no strip: a return alone). */
        internal const val RETURN_REVERB_STEM = -10
        internal const val RETURN_ECHO_STEM = -11

        /** How long the sound and mix stay unchanged before the live gain is estimated again (watchSoundForLiveDrive). */
        const val LIVE_DRIVE_SETTLE_MS = 1500L
        /** « Écouter seul »: how long it waits for another screen to hold it (a card folds, a sheet opens). */
        const val ALONE_GRACE_MS = 700L
        internal val STEM_LABELS = listOf("Batterie", "Basse", "Reste", "Voix")
        /** The voice: its stem and its label (French, as names are saved). */
        private const val VOICE_STEM = 3
        private const val DRUMS_STEM = 0
        private const val BASS_STEM = 1
        private const val VOICE_LABEL = "Voix"

        /** [french] in a file's name, or [shown] (its word in the app's language) in another language, lower case as [fileWord] does. */
        internal fun fileWordOf(french: String, shown: String): String =
            if (com.pocketstudio.model.i18n.I18n.lang == com.pocketstudio.model.i18n.Lang.FR) french else shown.lowercase(java.util.Locale.ROOT)

        /**
         * An export file's label in the file's name, in the app's language (audit ultra tour 0, seat b, English:
         * « Remix-morceau-….m4a »): the app's own words translated, a track's name as it is.
         */
        internal fun fileWord(label: String): String =
            if (label in FILE_WORDS && com.pocketstudio.model.i18n.I18n.lang != com.pocketstudio.model.i18n.Lang.FR) stageName(label).lowercase(java.util.Locale.ROOT) else label

        private val FILE_WORDS = setOf("morceau", "boucle", "batterie", "acide", "synthe", LIVE_FX_STEM_LABEL, "reverbe", "echo") + REMIX_STEM_LABELS.values

        /** An export file's label ("batterie", "piste2-basse"…) as the progress line shows it. */
        private fun stageName(label: String): String = when (label) {
            "morceau" -> tr("Morceau")
            "boucle" -> tr("Boucle")
            "batterie" -> tr("Batterie")
            "acide" -> tr("Acid 303")
            "synthe" -> tr("Synthé")
            LIVE_FX_STEM_LABEL -> tr("Effets live")
            "reverbe" -> tr("Réverbe")
            "echo" -> tr("Écho")
            // Audit ultra round 3 (n° 12): « Remix · Voix », said and named in the language of the app.
            else -> REMIX_STEM_LABELS.entries.firstOrNull { it.value == label }?.let { tr("Remix · %s", com.pocketstudio.app.remix.StemRouting.stemLabel(it.key)) }
                ?: label.replaceFirstChar { it.uppercase() }
        }
        private const val OVERVIEW_BUCKETS = 400
        /** Insert "channel" index of the master. */
        const val MASTER = NativeEngine.MASTER

        /** The mixer strips [p] uses (the drums, acid, synth, its tracks, the pads with effects of their own). */
        internal fun usedStrips(p: Project): Set<Int> {
            val pads = (0 until DrumPattern.PAD_COUNT).filter { p.mixer.channels.getOrNull(Mixer.padChannel(it))?.routesPad() == true }
            return setOf(0, 1, 3) + p.instrumentTracks.map { InstrumentTrack.mixerChannel(it.id) } +
                p.audioTracks.map { AudioTrack.mixerChannel(it.id) } + pads.map { Mixer.padChannel(it) }
        }

        /** The engine's strips [p] does not use (the master's index aside): emptied at each sync. */
        internal fun stripsToClear(p: Project): List<Int> {
            val used = usedStrips(p)
            return (0 until NativeEngine.MIXER_CHANNELS).filter { it != MASTER && it !in used }
        }

        /**
         * A strip's effects as engine commands: each slot's type (a switched-off effect: an empty
         * slot, its settings kept here), and the settings of the slots heard only (the engine
         * ignores them on an empty slot, and switching an effect on sends the slot again).
         */
        /** « Joue dans » as engine commands: each effect heard plays in [scene] or not (empty and switched-off slots: nothing). */
        /**
         * [a] and [b] (interleaved stereo at [OfflineExport.SAMPLE_RATE]) at the same integrated
         * loudness: the louder one is brought down to the other's (never up: no clipping). Silence
         * is left as it is.
         */
        /** G4: the reference's loudest passage kept (s), each section measured over (s), each track alone over (s). */
        const val REFERENCE_SECONDS = 16.0
        const val MEASURE_SECONDS = 8.0
        const val SOLO_SECONDS = 5.0

        internal fun matchLoudness(a: FloatArray, b: FloatArray): Pair<FloatArray, FloatArray> {
            fun lufs(x: FloatArray) = Loudness.Meter(OfflineExport.SAMPLE_RATE, 2).apply { add(x, x.size / 2) }.integrated()
            val la = lufs(a) ?: return a to b
            val lb = lufs(b) ?: return a to b
            val gain = Math.pow(10.0, -kotlin.math.abs(la - lb) / 20.0).toFloat()
            return if (la > lb) FloatArray(a.size) { a[it] * gain } to b else a to FloatArray(b.size) { b[it] * gain }
        }

        internal inline fun insertOnCommands(inserts: List<Insert>, scene: Int, on: (slot: Int, on: Boolean) -> Unit) {
            inserts.forEachIndexed { slot, ins -> if (ins.heardType != 0) on(slot, ins.playsIn(scene)) }
        }

        internal inline fun insertCommands(inserts: List<Insert>, type: (slot: Int, type: Int) -> Unit, param: (slot: Int, k: Int, v: Float) -> Unit) {
            inserts.forEachIndexed { slot, ins ->
                type(slot, ins.heardType)
                if (ins.heardType != 0) ins.params.forEachIndexed { k, v -> param(slot, k, v) }
            }
        }
    }
}

/**
 * F01 (TUTOB-31): the name of the tutorial kit's pad [lane], after its kit [kit] (the style's name) whole: the Kit
 * button shows that name, the same as the tutorial's card (« Techno industrielle » was cut to 18 letters).
 */
internal fun tutoPadName(kit: String, lane: Int): String = kit + " · " + com.pocketstudio.model.DefaultNames.KIT_PADS[lane]

/** A pan as the journal says it, in French whatever the app's language (the report is read in French). */
/**
 * LOT-COMPO-SORTIE-2: the loudness an M4A says, [lufs] of the mix measured before encoding, moved by the
 * [gain] the M4A guard encoded it at (1: unchanged; lower: the file is that much quieter).
 */
internal fun m4aShownLufs(lufs: Double?, gain: Float): Double? =
    if (lufs == null || gain >= 1f || gain <= 0f) lufs else lufs + 20.0 * kotlin.math.log10(gain.toDouble())

/** LOT-COMPO-SORTIE-2: the readings of [r] moved by the M4A guard's [gain] (levels, not ranges nor correlation). */
internal fun m4aShownReport(r: com.pocketstudio.engine.ExportReport?, gain: Float): com.pocketstudio.engine.ExportReport? {
    if (r == null || gain >= 1f || gain <= 0f) return r
    val db = 20.0 * kotlin.math.log10(gain.toDouble())
    return r.copy(
        lufs = r.lufs?.plus(db), truePeakDb = r.truePeakDb + db, loudLufs = r.loudLufs?.plus(db),
        maxMomentary = r.maxMomentary?.plus(db), maxShortTerm = r.maxShortTerm?.plus(db), monoLufs = r.monoLufs?.plus(db),
    )
}

internal fun journalPan(pan: Float): String = when {
    pan < -0.05f -> "G ${(-pan * 100).roundToInt()}"
    pan > 0.05f -> "D ${(pan * 100).roundToInt()}"
    else -> "centre"
}

/** A melody track's name, as saved (French) or translated: « Lead », « Mélodie », « Lead 2 »… */
internal fun isMelodyName(name: String): Boolean {
    val french = com.pocketstudio.model.i18n.I18n.frenchOf(name.trim())
    val words = listOf("Lead", "Mélodie", com.pocketstudio.model.TrackKind.Melody.trackName)
    // DIALOG-131 (hi): a translated name can stand for two French words (« मेलोडी »), so the shown word counts too.
    val shown = name.trim()
    val melody = tr("Mélodie")
    return shown == melody || shown.startsWith("$melody ") || words.any { w -> french == w || french.startsWith("$w ") }
}

/**
 * CMA-13: whether [now] after [was] is a setting the user made on « Découper » (an undo step), not one the cut screen made
 * alone: a stem first cut or its « Un bout » first placed, other first cuts asked ([com.pocketstudio.model.StemCuts.auto]
 * changed), the pieces ticked.
 */
internal fun userCutSetting(was: com.pocketstudio.model.SongCuts, now: com.pocketstudio.model.SongCuts): Boolean {
    if (was.setId != now.setId) return false
    return now.stems.any { n ->
        val o = was.of(n.stem) ?: return@any false
        // A2: the workshop's stamps (identity, name, colour) are no setting of the user's, only the bounds and the loop.
        (o.span != null && n.span?.unknown() != o.span?.unknown()) || (n.auto == o.auto && n.pieces.map { it.unknown() } != o.pieces.map { it.unknown() })
    } || was.stems.any { o -> now.of(o.stem) == null }
}

/**
 * CMA-45: what an undo took back, from the project [before] it to the one [after]: a few words for « Annulé : … »
 * (the most telling difference first; « la dernière action » when none is named).
 */
internal fun undoneWhat(before: Project, after: Project): String {
    // T17-131: a line's or a track's notes without its sound, or a sound changed was said « les notes ».
    fun line(a: com.pocketstudio.model.AcidPattern) = a.copy(sound = com.pocketstudio.model.AcidSound())
    fun notes(p: Project) = listOf(line(p.acid), p.synthNotes, p.tracks.map { it.id to it.notes }, p.scenes.map { listOf(line(it.acid), it.synthNotes, it.trackNotes) })
    fun sounds(p: Project) = listOf(p.acid.sound, p.scenes.map { it.acid.sound }, p.synth, p.plaits, p.sampled, p.tracks.map { listOf(it.engine, it.synth, it.plaits, it.instrument, it.sampled, it.multi, it.voice808, it.layers) })
    fun drums(p: Project) = listOf(p.drums, p.scenes.map { it.drums })
    return when {
        before.name != after.name -> tr("le nom du morceau")
        before.tempoBpm != after.tempoBpm -> tr("le tempo")
        before.scenes.map { it.chords } != after.scenes.map { it.chords } || before.harmony != after.harmony -> tr("les accords")
        before.song != after.song || before.scenes.size != after.scenes.size -> tr("la structure du morceau")
        drums(before) != drums(after) -> tr("la batterie")
        before.audioTracks != after.audioTracks -> tr("les pistes audio")
        notes(before) != notes(after) -> tr("les notes")
        // The sound before the mix: a sound chosen may set its strip too.
        sounds(before) != sounds(after) -> tr("le son")
        before.mixer != after.mixer -> tr("le mixage")
        else -> tr("la dernière action")
    }
}

/**
 * The microphone of an audio cell of the Live (mono, 48 kHz float): it listens until [stop], however long
 * (C18-remix-130), and keeps the last [keepSeconds] as they are, no silence cut, so the take stays on the beat.
 */
private class CellMicrophone(private val keepSeconds: Int) {
    /** What was heard: the end kept, [dropped] frames before it let go, and the first sound's frame counted from the start (-1: none). */
    class Heard(val pcm: Pcm, val dropped: Long, val firstSound: Long)

    @Volatile private var stopRequested = false
    /** « Annuler »: nothing is written. */
    @Volatile var cancelled = false
    /** What was recorded plays from the next launch line (false: ■ ended it). */
    @Volatile var launch = true

    fun stop() {
        stopRequested = true
    }

    @SuppressLint("MissingPermission")  // checked by the screen before recording
    suspend fun record(onProgress: (seconds: Double) -> Unit): Heard {
        val minBuf = AudioRecord.getMinBufferSize(RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_FLOAT)
        val bufferBytes = maxOf(minBuf, 4096 * 4)
        // As [MicRecorder]: raw input first (no automatic gain or noise gate), plain microphone otherwise.
        val rec = listOf(MediaRecorder.AudioSource.UNPROCESSED, MediaRecorder.AudioSource.MIC).firstNotNullOfOrNull { source ->
            runCatching { AudioRecord(source, RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_FLOAT, bufferBytes) }
                .getOrNull()
                ?.takeIf { it.state == AudioRecord.STATE_INITIALIZED || run { it.release(); false } }
        } ?: error("no microphone")
        val chunks = ArrayDeque<FloatArray>()
        var kept = 0
        var dropped = 0L
        var firstSound = -1L
        val chunk = FloatArray(1024)
        try {
            rec.startRecording()
            while (!stopRequested && currentCoroutineContext().isActive) {
                val n = rec.read(chunk, 0, chunk.size, AudioRecord.READ_BLOCKING)
                if (n < 0) break
                if (n == 0) continue
                if (firstSound < 0) {
                    val at = (0 until n).firstOrNull { kotlin.math.abs(chunk[it]) > ONSET }
                    if (at != null) firstSound = dropped + kept + at
                }
                chunks.addLast(chunk.copyOf(n))
                kept += n
                while (kept - chunks.first().size >= keepSeconds * RATE) {
                    val gone = chunks.removeFirst().size
                    kept -= gone
                    dropped += gone
                }
                onProgress((dropped + kept).toDouble() / RATE)
            }
        } finally {
            runCatching { rec.stop() }
            rec.release()
        }
        val out = FloatArray(kept)
        var at = 0
        while (chunks.isNotEmpty()) chunks.removeFirst().let { it.copyInto(out, at); at += it.size }
        return Heard(Pcm(out, 1, RATE), dropped, firstSound)
    }

    private companion object {
        const val RATE = 48_000
        /** Louder than this is a sound (as the bar line of a cell's take looks for). */
        const val ONSET = 0.02f
    }
}

/**
 * Which track each number names: a track deleted leaves its number to the next one added, and what
 * was being prepared for the first must never land on the second (C18-rythme-226, 466). Main thread only.
 */
internal class TrackLives {
    private var count = 0L
    private val now = HashMap<String, Long>()
    private val deleted = HashMap<String, Long>()

    /** The track [key] names now: compared with what it was when the work was asked for. */
    fun of(key: String): Long = now[key] ?: 0L

    /** The track [key] was deleted by an edit: Annuler can bring the same one back. */
    fun removed(key: String) {
        deleted[key] = of(key)
        now[key] = ++count
    }

    /** An undo, a redo or a version put back: the tracks on screen went from [before] to [after]. */
    fun moved(before: Set<String>, after: Set<String>) {
        (before - after).forEach { deleted.remove(it); now[it] = ++count }
        (after - before).forEach { key -> deleted.remove(key)?.let { now[key] = it } }
    }

    companion object {
        fun instrument(id: Int) = "i$id"
        fun audio(id: Int) = "a$id"
    }
}
