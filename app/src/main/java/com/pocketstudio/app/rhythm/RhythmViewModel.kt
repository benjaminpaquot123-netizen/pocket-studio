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
    /** V2-412: the song's parts by their names, in order (« 2. Refrain · 0:12 »); empty until they are read. */
    val partNames: List<String> = emptyList(),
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
                    // C18-rythme-393: nor how it is listened to, nor how the Live shows it (no export reads them).
                    loopPart = false, songLoops = false, liveQuantum = 1, liveQuantumFine = 0, liveRows = 0,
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
    internal val store = ProjectOpening.projectStore(app)

    /** A one-off message for the user (e.g. an unreadable project was set aside). Declared before `session`. */
    internal val _notice = MutableStateFlow<String?>(null)
    val notice: StateFlow<String?> = _notice.asStateFlow()

    /** Tour 6, seat B a (A6): the notice says the song goes past the project's end; « Allonger le morceau » offered with it. */
    // The notice it belongs to (fresh review): a notice put over it later carries no « Allonger ».
    internal val _noticeLengthen = MutableStateFlow<String?>(null)
    /** « Mélodie écrite… » as said, and the track it is about ([dropMelodyNotice]). */
    internal var melodySaid: Pair<String, Int>? = null
    val noticeLengthen: StateFlow<String?> = _noticeLengthen.asStateFlow()

    internal val givenPrefs get() = getApplication<Application>().getSharedPreferences("given_names", android.content.Context.MODE_PRIVATE)

    fun dismissNotice() { dismissNoticeBody() }

    /** The journals of the Live takes in progress ([com.pocketstudio.model.TakeJournal]): one writer for the whole app. Declared before `session`. */
    internal val journals = LiveTakeJournals.of(app)

    /** The open project (the last one used). Another project = a new ViewModel (see ProjectsViewModel). */
    val projectId: String = com.pocketstudio.app.projects.CurrentProject.get(app)
    // S6 (G5), see estimateLiveDrive: declared before the init blocks that start it.
    internal var liveDriveJob: kotlinx.coroutines.Job? = null
    /** The wait before estimating again after a change of sound or mix (watchSoundForLiveDrive). */
    internal var liveDriveSettle: kotlinx.coroutines.Job? = null
    /** The drive last given to the live engine (giveKnownDrive); null: none yet. */
    internal var liveDriveGiven: Float? = null
    /** What the drive was estimated for ([liveDriveKeyOf]); null: not yet. */
    internal var liveDriveKey: Int? = null
    /** What an estimate was last tried for, found or not: a failed one is not tried again at each ▶. */
    internal var liveDriveTriedKey: Int? = null
    /** The estimate given again with the song's own target, at ▶ (once per estimate). */
    internal var liveDrivePlayedKey: Int? = null
    /** An export's own drive came in: an estimate does not take its place. */
    internal var liveDriveFromExport = false
    /** The aim ([loudnessAim]) [liveDriveDb] was found for: given to the engine only while the song still aims there (C18-rythme-464). */
    internal var liveDriveAim: Pair<Float?, Boolean>? = null
    /** The aim of the drive the engine holds ([giveKnownDrive]); null: none given since it was forgotten. */
    internal var liveDriveGivenAim: Pair<Float?, Boolean>? = null
    /** Which track each number names, for what is prepared in the background (C18-rythme-226, 466). */
    internal val trackLives = TrackLives()
    /** Takes on their track, but not yet in a project saved on disk (a full phone): their waiting note goes at the next save (C18-rythme-223). */
    internal val unsavedTakes = LinkedHashSet<String>()
    /** How much louder « Normaliser » made each voice file than what the microphone gave (C18-rythme-378). */
    internal val takeLevels = HashMap<String, Float>()
    /** The last failure an audio job said, with its busy line: tried again, it goes (C18-rythme-310). */
    internal var audioFailure: Pair<String, SampleTask.Failed>? = null
    /** What the last Live take lost, as said on screen: what is known later adds to it (C18-rythme-284). */
    internal var takeLossNotice: String? = null
    /** The estimated drive (dB), for tests and the bug report's journal. */
    @Volatile internal var liveDriveDb: Float? = null
        internal set
    /** S7 (mix version 4): the loud part's level before the drive that [liveDriveDb] was found on (LUFS; NaN: none). */
    @Volatile internal var liveDriveLevel: Float = Float.NaN
        internal set

    /**
     * The project as read before the screens were made ([ProjectOpening.prepare], off the main
     * thread); read here only when nothing was (the tests, a screen made another way), the saves
     * of a screen just closed waited for 3 s at most in all.
     */
    internal val opened: OpenedProject = (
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

    internal val curveMemory = CurveMemory()
    val session: ProjectSession = ProjectSession(
        id = projectId,
        initial = opened.project,
        store = store,
        scope = viewModelScope,
        io = Dispatchers.IO,
        // Lot 1: no project open (the last one deleted): a blank one in memory, never written.
        // REV-L680: nor over a project that could be neither read nor moved aside.
        persist = opened.writable && !com.pocketstudio.app.projects.CurrentProject.isNone(projectId),
    ).apply { beforeChange = { endTutoDemoShown(); curveMemory.seen(session.project.value, session.undoDepth); followTake(session.project.value) } }
    val project: StateFlow<Project> = session.project.also { com.pocketstudio.app.mixer.SongCurves.song = it }

    /**
     * The Guide (docs/PLAN-GUIDE.md): its analysis follows the project (debounced, off the main
     * thread); its buttons edit through the session, one undo step each, then [afterGuideEdit].
     * Made when its panel first asks for it.
     */
    internal val guideMade = lazy {
        com.pocketstudio.app.guide.GuideViewModel(
            session, viewModelScope, onEdited = this::afterGuideEdit, measurer = ::measureGuide,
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

    fun tutoEdit(transform: Project.() -> Project) { tutoEditBody(transform) }

    /** Engine updates the Guide's edits asked for (tests). */
    internal var guideSyncs = 0
        internal set

    internal val _transport = MutableStateFlow(TransportUi())
    val transport: StateFlow<TransportUi> = _transport.asStateFlow()

    internal val tapTempo = TapTempo()

    internal val _live = MutableStateFlow(LiveUi())
    val live: StateFlow<LiveUi> = _live.asStateFlow()
    internal val lastTriggers = IntArray(NativeEngine.LANES)
    internal val triggers = IntArray(NativeEngine.LANES)
    internal val litUntil = LongArray(NativeEngine.LANES)

    suspend fun pollLive() { pollLiveBody() }

    internal fun keepTakeJournalForTest(wait: Boolean = true) { keepTakeJournalForTestBody(wait) }
    internal val journalsForTest get() = journals

    fun engineStarted() { engineStartedBody() }

    /** The mix version last sent to the engine (-1: none yet). */
    internal var mixVersionInEngine = -1

    /** Tests: how many times a new mix version started the live loudness estimate over. */
    internal var loudnessResetsForTest = 0

    fun syncEngine(p: Project = project.value) { syncEngineBody(p) }

    internal var dropRetry: kotlinx.coroutines.Job? = null
    internal var dropRetries = 0

    /**
     * The part on now can be only a piece of the one that was started (cut in two behind the
     * playhead, a fill at its end), or the whole of a piece (the cut undone), while the engine goes
     * on counting from where it started: the song is [partOffset] steps further into the part than
     * the engine counts (less when negative). Zero again at the next part.
     */
    internal var partOffset = 0

    // --- Live pads: sounds switched on and off by a tap, in time ---------------------------------

    /** Pad Live (n° 25, lot B1): pages, modes, groups and packs, kept apart from this file (`padlive/`). */
    val padLive = com.pocketstudio.app.padlive.PadLiveController(this)

    internal val _liveStates = MutableStateFlow(List(LivePads.ALL) { 0 })
    /** Per live pad of the four pages ([LivePads.ALL]): 0 off, 1 waiting for its beat, 2 playing. */
    val liveStates: StateFlow<List<Int>> = _liveStates.asStateFlow()

    suspend fun pollLiveStates() { pollLiveStatesBody() }

    internal fun pushLive(p: Project = project.value) { pushLiveBody(p) }

    // --- Step 4e: loops that follow the tempo, and the tempo set by the first one ---------------

    internal val tempoFits = TempoFits()
    internal var fitJob: kotlinx.coroutines.Job? = null

    internal var fitFor = Double.NaN

    /** « Tempo calé sur Boys : 113 · Annuler »: shown once a sound set the tempo. */
    data class TempoSet(val name: String, val bpm: Double, val previous: Double)

    internal val _tempoSet = MutableStateFlow<TempoSet?>(null)
    val tempoSet: StateFlow<TempoSet?> = _tempoSet.asStateFlow()

    fun undoTempoSet() { undoTempoSetBody() }

    fun dismissTempoSet() { dismissTempoSetBody() }

    fun backToLeadTempo() { backToLeadTempoBody() }

    fun toggleLive(pad: Int, velocity: Float = 1f) { toggleLiveBody(pad, velocity) }

    internal fun launchLiveRow(first: Int, count: Int, starting: List<Int>, stopping: List<Int>) { launchLiveRowBody(first, count, starting, stopping) }

    internal val _padsAlone = MutableStateFlow(false)
    /**
     * Live pads sound with the transport stopped: the music plays as with ▶ (in the background,
     * screen off, the headphones out or a call stopping it, the screen kept on).
     */
    val padsAlone: StateFlow<Boolean> = _padsAlone.asStateFlow()
    internal var padsWatch: kotlinx.coroutines.Job? = null

    internal fun padsSoundingNow(): Set<Int> = padsSoundingNowBody()

    internal fun cutLive(pad: Int) { cutLiveBody(pad) }

    fun stopLive() { stopLiveBody() }

    fun cutEverything() { cutEverythingBody() }

    fun setLiveSize(size: Int) = setLiveSizeBody(size)

    internal fun editLive(pad: Int, key: String? = null, transform: (LiveClip) -> LiveClip) { editLiveBody(pad, key, transform) }

    fun setLiveBeats(pad: Int, beats: Int) = setLiveBeatsBody(pad, beats)
    fun setLiveOneShot(pad: Int, oneShot: Boolean) = setLiveOneShotBody(pad, oneShot)
    fun setLiveGain(pad: Int, gain: Float) = setLiveGainBody(pad, gain)

    fun clearLive(pad: Int) { clearLiveBody(pad) }

    fun importLive(pad: Int, uri: Uri) { val before = project.value.live.at(pad); importLiveBody(pad, uri); sayingOnLivePad(pad, before) }

    fun liveFromDrumPad(pad: Int, drumPad: Int) { liveFromDrumPadBody(pad, drumPad) }

    // --- Instrument tracks: piano roll + sound, added at will -----------------------------------

    internal val _selectedTrack = MutableStateFlow(0)
    /** The instrument track shown by the synth screen, the keyboard and recording (0 = the first). */
    val selectedTrack: StateFlow<Int> = _selectedTrack.asStateFlow()

    /** The selected track, or the first one when it no longer exists (deleted, undone). */
    internal val track: Int get() = _selectedTrack.value.takeIf { id -> id == 0 || project.value.tracks.any { it.id == id } } ?: 0

    internal val currentTrack: InstrumentTrack get() = project.value.track(track)

    fun melodyTrackId(): Int? = melodyTrackIdBody()

    fun simpleMelodyTrack(): Int? = simpleMelodyTrackBody()

    fun recordMelodyTake() { recordMelodyTakeBody() }

    fun selectTrack(id: Int) { if (id != track) pedalUp(); selectTrackBody(id) }

    fun addTrack() { addTrackBody() }

    fun addTrackOf(kind: com.pocketstudio.model.TrackKind, write: Boolean = false) { addTrackOfBody(kind, write) }

    fun duplicateTrack(id: Int) { duplicateTrackBody(id) }

    fun removeTrack(id: Int) { removeTrackBody(id) }

    fun removeFirstTrack() { removeFirstTrackBody() }

    fun deleteTrack(id: Int) = deleteTrackBody(id)

    fun removeAcidLine() { removeAcidLineBody() }

    fun renameTrack(id: Int, name: String) { renameTrackBody(id, name) }

    fun setTrackColor(id: Int, color: Int) = setTrackColorBody(id, color)

    /** Each track's layers as last pushed live (their sounds and roles): a stack changed lets go of its listening. */
    internal val pushedStacks = HashMap<Int, List<Pair<com.pocketstudio.model.LayerSound, String>>>()

    /** Which layers the live engine has on (null: not known, sent at the next push). */
    internal val pushedLayers = arrayOfNulls<Boolean>(InstrumentTrack.MAX * NativeEngine.LAYERS)

    /** The tracks heard partly (« cette couche seule », « sans elle »): their listening mask, live only. */
    internal val listening = HashMap<Int, Int>()

    internal fun listeningForTest(id: Int): Int = listeningForTestBody(id)

    fun copyChain(from: String, to: String) { copyChainBody(from, to) }

    fun saveFavoriteOf(id: Int) { saveFavoriteOfBody(id) }

    fun keptSynthName(id: Int = track): String? = keptSynthNameBody(id)

    fun keptPlaitsName(id: Int = track): String? = keptPlaitsNameBody(id)

    fun keptSoundName(id: Int): String? = keptSoundNameBody(id)

    fun keptAcidName(): String? = keptAcidNameBody()

    fun keepSynthSound(id: Int = track, name: String? = null) { keepSynthSoundBody(id, name) }

    fun keepPlaitsSound(id: Int = track, name: String? = null) { keepPlaitsSoundBody(id, name) }

    fun keepAcidSound(name: String? = null) { keepAcidSoundBody(name) }

    /** COQUILLE-6, DIALOG-83: a kept sound touched while the track's own tuning is not kept: asked before it goes on. */
    data class KeptAsk(val kind: String, val index: Int, val name: String)
    internal val _keptAsk = MutableStateFlow<KeptAsk?>(null)
    val keptAsk: StateFlow<KeptAsk?> = _keptAsk.asStateFlow()
    fun confirmKeptAsk() { confirmKeptAskBody() }
    /**
     * Track id → the sounds the user tuned by hand on it, newest last (a kept sound asks before it goes over one).
     * COQUILLE-7 (rest a of COQUILLE-6): all of them, not only the last, so an undo that brings an earlier
     * tuning back, or the tuning a kept sound went over, still asks.
     */
    internal val tunedSynth = HashMap<Int, LinkedHashSet<com.pocketstudio.model.SynthPatch>>()
    internal val tunedPlaits = HashMap<Int, LinkedHashSet<com.pocketstudio.model.PlaitsPatch>>()
    /** Track id → the knob its newest tuned sound came from: one drag of one knob is one tuning, not one per tick. */
    private val tunedKnob = HashMap<Int, String>()
    internal fun <T> HashMap<Int, LinkedHashSet<T>>.tuned(id: Int, sound: T, knob: String) {
        val set = getOrPut(id) { LinkedHashSet() }
        if (tunedKnob.put(id, knob) == knob && set.isNotEmpty()) set.remove(set.last())
        set.remove(sound)
        set.add(sound)
        while (set.size > TUNED_KEPT) set.remove(set.first())
    }
    /** C18-rythme-392: track id → each volume a kept sound came with there, and the volume before it ([withOwnLevel]). */
    internal val keptLevels = HashMap<Int, HashMap<Float, Float>>()
    fun dismissKeptAsk() { dismissKeptAskBody() }

    /** COQUILLE-6, DIALOG-90: a name typed for a kept sound that another one has: « Remplacer » offered, the name kept. */
    data class KeptNameClash(val kind: String, val name: String, val track: Int, val rename: Int?)
    internal val _keptNameClash = MutableStateFlow<KeptNameClash?>(null)
    val keptNameClash: StateFlow<KeptNameClash?> = _keptNameClash.asStateFlow()
    fun resolveKeptNameClash(name: String) { resolveKeptNameClashBody(name) }
    fun dismissKeptNameClash() { dismissKeptNameClashBody() }

    fun renameSynthFavorite(i: Int, name: String) = renameSynthFavoriteBody(i, name)
    fun renamePlaitsFavorite(i: Int, name: String) = renamePlaitsFavoriteBody(i, name)
    fun renameAcidFavorite(i: Int, name: String) = renameAcidFavoriteBody(i, name)

    /** Kept sound [fx]'s effects on track [id]'s strip, in the undo step [key] of its sound (said when the engine has no room). */
    /** Track [id]'s project with kept effects [fx] on its strip; null when nothing changes. */
    internal fun withKeptFx(id: Int, fx: com.pocketstudio.model.Channel?): Project? {
        fx ?: return null
        val ch = InstrumentTrack.mixerChannel(id)
        val before = project.value
        val c = before.mixer.channels.getOrNull(ch) ?: return null
        val next = c.withKeptFx(fx)
        if (next == c) return null
        return before.copy(mixer = before.mixer.copy(channels = before.mixer.channels.mapIndexed { k, o -> if (k == ch) next else o })).withoutStaleInsertLanes(before)
    }

    fun applySynthFavorite(i: Int, confirmed: Boolean = false) { applySynthFavoriteBody(i, confirmed) }

    fun applyPlaitsFavorite(i: Int, confirmed: Boolean = false) { applyPlaitsFavoriteBody(i, confirmed) }

    fun addLayer(id: Int, sound: com.pocketstudio.model.LayerSound, role: String = "", label: String = ""): Boolean = addLayerBody(id, sound, role, label)

    fun removeLayer(id: Int, index: Int) { removeLayerBody(id, index) }

    fun setLayer(
        id: Int, index: Int, key: String? = null, gainDb: Float? = null, pan: Float? = null, low: Int? = null, high: Int? = null,
        transpose: Int? = null, fine: Float? = null, mute: Boolean? = null, throughTrackFx: Boolean? = null,
    ) { setLayerBody(id, index, key, gainDb, pan, low, high, transpose, fine, mute, throughTrackFx) }

    fun editLayer(id: Int, index: Int, key: String? = null, transform: (com.pocketstudio.model.TrackLayer) -> com.pocketstudio.model.TrackLayer) { editLayerBody(id, index, key, transform) }

    fun soloLayer(id: Int, only: Int?, without: Boolean = false) { soloLayerBody(id, only, without) }

    suspend fun renderLayerAB(id: Int, index: Int, bars: Int = 8): Pair<FloatArray, FloatArray>? = renderLayerABBody(id, index, bars)

    suspend fun renderGuideAB(with: Project, without: Project, maxBars: Int = 8): Pair<FloatArray, FloatArray>? = renderGuideABBody(with, without, maxBars)

    suspend fun renderExample(p: Project, maxBars: Int = 8, minBars: Int = EXAMPLE_MIN_BARS): FloatArray? = renderExampleBody(p, maxBars, minBars)

    /** « Montre-moi »'s demonstration: the project as it was before its first frame (null: none under way). */
    internal var tutoDemoBefore: Project? = null

    fun tutoDemo(frame: Project?) { tutoDemoBody(frame) }

    fun tutoDemoSound(sound: com.pocketstudio.model.tuto.TutoSound) { tutoDemoSoundBody(sound) }

    /** Tests (G6): the Guide's « Sans / Avec » rendered here in place of the engine (Robolectric has none). */
    @androidx.annotation.VisibleForTesting
    internal var guideRenderForTest: (suspend (with: Project, without: Project) -> Pair<FloatArray, FloatArray>?)? = null

    /** G4: the reference the Guide compares the song with (« À côté d'un morceau que tu aimes »), kept while the app runs. */
    internal val _guideReference = MutableStateFlow<com.pocketstudio.app.guide.GuideReference?>(null)
    val guideReference: StateFlow<com.pocketstudio.app.guide.GuideReference?> = _guideReference.asStateFlow()

    suspend fun loadGuideReference(uri: Uri): Boolean = loadGuideReferenceBody(uri)

    suspend fun renderGuideCheck(name: String, p: Project): com.pocketstudio.app.guide.GuideCheckTakes? = renderGuideCheckBody(name, p)

    suspend fun measureGuide(p: Project): com.pocketstudio.model.guide.GuideMeasures? = measureGuideBody(p)

    fun foldSubIntoBass(sub: Int): Boolean = foldSubIntoBassBody(sub)

    // --- Audio tracks: recorded or imported clips -----------------------------------------------

    internal val _audioRecording = MutableStateFlow<AudioRecordingUi?>(null)
    /** The microphone take in progress (null when none). */
    val audioRecording: StateFlow<AudioRecordingUi?> = _audioRecording.asStateFlow()
    internal var recordHandle = 0L
    internal var recordPoll: kotlinx.coroutines.Job? = null

    /** Audio track [id] sounds in song [part] (null: scene [scene] alone, or a take of the song itself heard alone, C18-rythme-124); never the track being retaken (live only). */
    internal fun audioPlays(p: Project, id: Int, part: SongPart?, scene: Int): Boolean =
        (p.audioPlays(id, part, scene) || part == null && songTakeAlone(p, id)) && (NativeEngine.isCapturing || takeMuted != id)

    /** The audio track whose clip is silent while a new take is recorded on it (P3: no double voice). */
    internal var takeMuted: Int? = null

    fun addAudioTrack() { addAudioTrackBody() }

    fun removeAudioTrack(id: Int) { removeAudioTrackBody(id) }

    fun renameAudioTrack(id: Int, name: String) { renameAudioTrackBody(id, name) }

    fun setAudioTrackColor(id: Int, color: Int) = setAudioTrackColorBody(id, color)

    /** The audio track whose own ● (« Enregistrer », « Nouvelle prise ») was used last. */
    internal var lastRecordTrack = -1

    fun micTakeTrack(): Int? = micTakeTrackBody()

    /** The audio track [micTakeTrack] made for the take to come: the step and the project it left. */
    internal data class MadeForTake(val id: Int, val depth: Int, val after: com.pocketstudio.model.Project)
    internal var trackMadeForTake: MadeForTake? = null

    fun micTakeRefused() = micTakeRefusedBody()

    fun setAudioStart(id: Int, bar: Int) = setAudioStartBody(id, bar)
    fun setAudioLoopBars(id: Int, bars: Int) = setAudioLoopBarsBody(id, bars)
    fun setAudioOnce(id: Int, once: Boolean) = setAudioOnceBody(id, once)
    fun setAudioSong(id: Int, song: Boolean) = setAudioSongBody(id, song)

    fun setAudioScene(id: Int, scene: Int?) = setAudioSceneBody(id, scene)

    fun setAudioOffset(id: Int, ms: Float) = setAudioOffsetBody(id, ms)

    fun restorePreviousTake(id: Int) = restorePreviousTakeBody(id)

    fun hearTake(id: Int, other: Int?) { hearTakeBody(id, other) }

    fun listenToTakesAlone(id: Int) = listenToTakesAloneBody(id)

    fun chooseTake(id: Int, index: Int) { chooseTakeBody(id, index) }

    fun forgetTake(id: Int, index: Int) { forgetTakeBody(id, index) }

    fun playFromTake(id: Int) { playFromTakeBody(id) }
    fun setAudioGain(id: Int, gain: Float) = setAudioGainBody(id, gain)
    fun setAudioFadeIn(id: Int, seconds: Float) = setAudioFadeInBody(id, seconds)
    fun setAudioFadeOut(id: Int, seconds: Float) = setAudioFadeOutBody(id, seconds)
    fun clearAudioClip(id: Int) = clearAudioClipBody(id)

    fun importAudio(id: Int, uri: Uri) { importAudioBody(id, uri) }

    fun placeOnPad(pcm: Pcm, name: String, oneShot: Boolean = false): Boolean = placeOnPadBody(pcm, name, oneShot)

    fun placeOnLive(pcm: Pcm, name: String) = sayingFreeLivePad { placeOnLiveBody(pcm, name) }

    internal var liveStarterJob: kotlinx.coroutines.Job? = null

    internal val _liveStarting = MutableStateFlow(false)
    /** The ready-to-play live pads are being prepared (a few seconds). */
    val liveStarting: StateFlow<Boolean> = _liveStarting.asStateFlow()

    fun fillLiveStarter(make: suspend (Double) -> Map<Int, Pair<Pcm, Int>>) { fillLiveStarterBody(make) }

    internal var liveStarterFailure: SampleTask? = null

    /** Past this, the ready pads are given up on (they take a few seconds on a slow phone). */
    internal val LIVE_STARTER_MS = 90_000L

    fun placeOnLivePad(pad: Int, pcm: Pcm, name: String, known: Double = 0.0, oneShot: Boolean = false): Boolean = placeOnLivePadBody(pad, pcm, name, known, oneShot)

    /** How a live pad's new sound finds its tempo ([placeOnLivePad]); [shot]: a hit kept as a hit (Pad Live's pages B to D). */
    internal class LiveTempo(val known: Double, val oneShot: Boolean, val shot: Boolean = false)

    fun placeOnAudioTrack(pcm: Pcm, name: String) { placeOnAudioTrackBody(pcm, name) }

    /** « Enregistrer sur » as the user chose it (null: not yet, see [defaultRecordTarget]). */
    internal val _recordChoice = MutableStateFlow<RecordTarget?>(null)

    /** Where the next take goes: the scene shown, or the whole song (« Enregistrer sur »). */
    val recordTarget: StateFlow<RecordTarget> = combine(project, _recordChoice) { p, chosen -> chosen ?: defaultRecordTarget(p) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, defaultRecordTarget(project.value))

    fun setRecordTarget(target: RecordTarget) { setRecordTargetBody(target) }

    /** How the take in progress is placed once it ends (see [TakeVault.Request]). */
    internal class TakePlan(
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

    fun recordPunch(id: Int, fromBar: Int, toBar: Int) { if (!refusedPassage(id)) recordPunchBody(id, fromBar, toBar) }
    internal var takePlan: TakePlan? = null
    /** The take plays the whole song: the song ends instead of starting over (the take stops there). */
    internal var recordingSong = false

    fun recordAudio(id: Int) = recordAudioBody(id)

    /** The take asked for last, until it ends or is cancelled (null: none). */
    internal var takeToken: Any? = null

    internal var takePreroll = 0
    internal var monitorOn = false

    fun stopAudioRecording() = stopAudioRecordingBody()

    internal var takeSaves: kotlinx.coroutines.Job? = null

    internal var takeJob: kotlinx.coroutines.Job? = null
    internal var takeLatencyMs = 0.0
    internal val _takeSaving = MutableStateFlow(false)
    /** A stopped take is still being written to its track (Annuler waits for it). */
    val takeSaving: StateFlow<Boolean> = _takeSaving.asStateFlow()

    suspend fun keepTake() { keepTakeBody() }

    fun cancelAudioRecording() { cancelAudioRecordingBody() }

    fun realignTake(id: Int) { realignTakeBody(id) }

    fun normalizeAudio(id: Int) = normalizeTakeBody(id)
    fun reverseAudio(id: Int) = reverseAudioBody(id)
    fun trimAudio(id: Int, from: Float, to: Float) { trimAudioBody(id, from, to) }

    // --- Live playing: velocity, pitch bend, mod wheel, sustain, arpeggiator --------------------

    internal val _play = MutableStateFlow(PlayUi())
    /** The keyboard's live settings (not saved in the project). */
    val play: StateFlow<PlayUi> = _play.asStateFlow()

    fun setBend(amount: Float) { setBendBody(amount) }

    fun setMod(amount: Float) { setModBody(amount) }

    fun setSustain(on: Boolean) { setSustainBody(on) }

    fun setArp(arp: ArpUi) { setArpBody(arp) }

    // --- MIDI learn: a controller's knobs move settings ------------------------------------------

    internal val _learning = MutableStateFlow<AutoTarget?>(null)
    /** The setting waiting for a knob to be turned (null: not learning). */
    val learning: StateFlow<AutoTarget?> = _learning.asStateFlow()

    fun learn(target: AutoTarget?) { learnBody(target) }

    fun removeMapping(controller: Int) = removeMappingBody(controller)

    fun midiControl(channel: Int, controller: Int, value: Int): Boolean = midiControlBody(channel, controller, value)

    /** The original note the live engine has of each sampled sound (a track's, a layer's). */
    internal val liveRoots = HashMap<Int, Float>()

    internal val _trackSoundBusy = MutableStateFlow<String?>(null)
    /** "Préparation du son…" while a library sound becomes the track's instrument, or an error. */
    val trackSoundBusy: StateFlow<String?> = _trackSoundBusy.asStateFlow()

    fun useAsTrackSound(pcm: Pcm, name: String, kind: String? = null): Boolean = useAsTrackSoundBody(pcm, name, kind)

    fun padToKeyboard(): Boolean = padToKeyboardBody()

    fun keepPadInLibrary(lane: Int = _transport.value.selectedPad): Boolean = keepPadInLibraryBody(lane)

    fun keepAudioClipInLibrary(trackId: Int): Boolean = keepAudioClipInLibraryBody(trackId)

    fun keepLivePadInLibrary(pad: Int): Boolean = keepLivePadInLibraryBody(pad)

    internal var keptWatch: kotlinx.coroutines.Job? = null

    fun importTrackSound(uri: Uri) { importTrackSoundBody(uri) }

    fun editSampled(key: String?, transform: (SampledPatch) -> SampledPatch) { editSampledBody(key, transform) }

    fun dismissTrackSoundMessage() { dismissTrackSoundMessageBody() }

    fun selectSynthEngine(engine: Int) { selectSynthEngineBody(engine) }

    // --- Multizone instruments (phase 38: pianos, strings, brass, woodwinds, harp) and the 808 track ----

    /** Instruments in the engine's memory, by pack (shared by every track and export that plays them). */
    internal val multiBanks = HashMap<String, com.pocketstudio.app.instruments.MultiBank>()
    internal val loadingMulti = HashSet<String>()
    /** What each track's multizone instrument is in the live engine (and its gain): only changes are sent. */
    internal val liveMulti = HashMap<Int, Pair<com.pocketstudio.app.instruments.MultiBank?, Float>>()

    internal val _multiLoading = MutableStateFlow<Set<String>>(emptySet())
    /** The instruments being read into memory (« Préparation du piano… »). */
    val multiLoading: StateFlow<Set<String>> = _multiLoading.asStateFlow()

    internal var garbageJob: kotlinx.coroutines.Job? = null

    /** The memory the instruments being read will take, by pack: counted against the budget at once. */
    internal val reservedMulti = HashMap<String, Long>()

    /** Tests: how an installed instrument's manifest and zones are read (the phone's files by default). */
    @androidx.annotation.VisibleForTesting
    internal var multiManifest: (Application, String) -> com.pocketstudio.model.PackManifest? = { app, pack -> com.pocketstudio.app.instruments.MultiBank.manifest(app, pack) }
    @androidx.annotation.VisibleForTesting
    internal var multiLoader: (Application, String) -> com.pocketstudio.app.instruments.MultiBank = { app, pack -> com.pocketstudio.app.instruments.MultiBank.load(app, pack) }

    /** The instruments without room so far: each read that ends gives them another try (main thread). */
    internal val waitingMulti = HashSet<String>()

    /** The instruments said to have no room, so that each is said once until it plays or is chosen again (main thread). */
    internal val fullMulti = HashSet<String>()

    /** The instruments said unreadable, so that each is said once, not at every ↶ (main thread). */
    internal val unreadMulti = HashSet<String>()

    fun instrumentsChanged() { instrumentsChangedBody() }

    fun useMultiInstrument(pack: String, name: String, fallback: String, id: Int = track) { useMultiInstrumentBody(pack, name, fallback, id) }

    fun use808(id: Int = track) { use808Body(id) }

    fun setPlaitsModel(model: Int) { setPlaitsModelBody(model) }

    fun setPlaitsParam(param: Int, value: Float) { setPlaitsParamBody(param, value) }

    // --- Scenes and song ------------------------------------------------------------------------

    internal val _sessionUi = MutableStateFlow(SessionUi())
    val sessionUi: StateFlow<SessionUi> = _sessionUi.asStateFlow()
    internal var swapsSeen = 0
    internal var swapWatch: kotlinx.coroutines.Job? = null

    /** The song part still playing after it was taken out of the song (see [SessionUi.removed]). */
    internal val removedPlaying: SongPart? get() = _sessionUi.value.removed

    /** The song [removedPlaying] was last in, and its place there: Annuler gives both back. */
    internal var removedFrom: Pair<List<SongPart>, Int>? = null

    internal val _loopPart = MutableStateFlow(project.value.loopPart)
    /**
     * « ⟳ Partie »: ▶ loops the part being edited (the scene shown) rather than playing the song.
     * Off: once there is a song, ▶ plays it on every tab, from [playFrom]. Kept with the project.
     */
    val loopPart: StateFlow<Boolean> = _loopPart.asStateFlow()

    fun setLoopPart(on: Boolean) { setLoopPartBody(on) }

    internal val _loopArmedBySelf = MutableStateFlow(false)
    /**
     * « ⟳ Partie » went on by itself: a grid, a pad or a note of the part shown was touched while
     * the song played (or another part was picked), so that part loops under the fingers instead
     * of the screens following the song. The editors say so above their grids. Off again when
     * « ⟳ Partie » goes off or the music stops.
     */
    val loopArmedBySelf: StateFlow<Boolean> = _loopArmedBySelf.asStateFlow()

    /** The project as last seen by [loopOnEdit]. */
    internal var lastEdited: Project = project.value
    /** Chords are being tried or taken back: the notes move, nobody touched them ([asChordTry]). */
    internal var chordsMoving = false

    internal val _playFrom = MutableStateFlow(0)
    /**
     * Where ▶ starts the song (a part): where it was stopped, the part chosen to play from or the
     * part of the scene picked to edit; back to the start once the song played to its end.
     */
    val playFrom: StateFlow<Int> = _playFrom.asStateFlow()

    /**
     * Tour 7, lot 4, D1 (U28): [playFrom] was only moved by picking a scene to edit ([selectScene]), not chosen
     * (« Jouer depuis… ») nor where the song stopped. « ▶ le morceau » then plays the song from its first bar.
     */
    internal var playFromByEditing = false

    /**
     * Lot RESTES, R1 (C11): the part last chosen in « Jouer depuis… » (-1: none). « ▶ le morceau » starts there, else
     * from bar 1; where the song stopped or a part looped is not a choice. L26 (LOT-RESTES-1): it is the part, not the
     * place: a part removed or moved before it, an Annuler, keep it; the chosen part removed: bar 1 again.
     */
    internal var playFromChosen: Int
        get() = chosenPartIn(project.value.song) ?: -1
        set(value) {
            chosenPartFor.clear()
            chosenPartLast = null
            if (value >= 0) recordChosenPart(project.value.song, value)
        }

    /** The chosen part's place for each version of the song it was followed through (null: none). */
    internal val chosenPartFor = object : LinkedHashMap<List<SongPart>, Int?>() {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<List<SongPart>, Int?>?) = size > 256
    }
    internal var chosenPartLast: List<SongPart>? = null

    /** Tests: what ▶ started ("song <part>" or "part <scene>"), engine or not. */
    internal var playStartsForTest: MutableList<String>? = null

    internal val _playBar = MutableStateFlow(-1)
    /**
     * The bar playing (from 0): of the song while it plays, else of the scene's loop; -1 stopped.
     * Changes once a bar at most; up to date while a screen polls it ([pollPosition]).
     */
    val playBar: StateFlow<Int> = _playBar.asStateFlow()

    suspend fun pollPosition() { pollPositionBody() }

    /** True when ▶ plays the song: there is one, and « ⟳ Partie » is off. */
    val listensToSong: Boolean get() = project.value.song.isNotEmpty() && !_loopPart.value

    internal val _followSong = MutableStateFlow(true)
    /** While the song plays: the screens follow the part playing (true) or stay on the scene picked (false). */
    val followSong: StateFlow<Boolean> = _followSong.asStateFlow()

    /** DIALOG-35: « Suivre » turned off by a new empty part, on again when ▶ stops (Simple mode has no switch for it). */
    internal var followOffForNewPart = false

    /** V2-032: with [followOffForNewPart], « Suivre » was put off by a part opened to edit it: a touch on it still loops it ([loopOnEdit]). */
    internal var openedToEdit = false

    /** V2-078: the part a try of its chords last called for (-1: none). */
    internal var chordPartCalled = -1

    fun setFollowSong(follow: Boolean) { setFollowSongBody(follow) }

    fun setSongLoops(loops: Boolean) { setSongLoopsBody(loops) }

    /**
     * The scene the engine plays while the transport runs (null: not tracked, the scene shown).
     * Staying on a scene while the song plays, it differs from the scene shown: edits then wait
     * for that scene's turn (see [editsWait]).
     */
    internal var heardScene: Int? = null

    /** True while [pushPart] sends a part on purpose (to the playing or the waiting slot). */
    internal var pushingPart = false

    /** The project [pushMixer] is sending (a listen or a render of another one than the screen's); null outside it. */
    internal var pushedProject: Project? = null

    internal val editsWait: Boolean get() {
        val heard = heardScene ?: return false
        return !pushingPart && !NativeEngine.isCapturing && _transport.value.playing && heard != project.value.scene
    }

    fun selectScene(index: Int) { selectSceneBody(index) }

    fun renameScene(index: Int, label: String) { renameSceneBody(index, label) }

    fun canRemoveScene(index: Int): Boolean = canRemoveSceneBody(index)

    fun removeEmptyScene(index: Int) { removeEmptySceneBody(index) }

    fun moveScene(from: Int, to: Int, replace: Boolean = false) { moveSceneBody(from, to, replace) }

    fun newScene() { newSceneBody() }

    fun clearScene() { clearSceneBody() }

    fun duplicateScene() { duplicateSceneBody() }

    fun setBeatsPerBar(beats: Int) { setBeatsPerBarBody(beats) }

    fun setPartScene(index: Int, key: String, scene: Int) { setPartSceneBody(index, key, scene) }

    fun togglePartTrack(index: Int, key: String) { togglePartTrackBody(index, key) }

    fun addSongPart(scene: Int) = addSongPartBody(scene)

    fun newSongPart(copy: Boolean, at: Int? = null) { newSongPartBody(copy, at) }

    fun insertSongPart(at: Int, scene: Int) { insertSongPartBody(at, scene) }

    internal val _done = MutableStateFlow<String?>(null)
    /** « Fait : … » after an intention (the part sheet, a kit): said with « Annuler » beside it; null: nothing. */
    val done: StateFlow<String?> = _done.asStateFlow()
    /** The « Fait : … » said for a choice that changed nothing (C18-rythme-3): its « Annuler » takes nothing back. */
    internal var doneNothing: String? = null

    fun dismissDone() { dismissDoneBody() }

    fun undoDone() { undoDoneBody() }

    fun partIntent(index: Int, intent: com.pocketstudio.app.session.PartIntent) { partIntentBody(index, intent) }

    fun duplicateSongPart(index: Int) { duplicateSongPartBody(index) }

    fun moveSongPart(from: Int, to: Int) { moveSongPartBody(from, to) }

    /** The removed part still plays: the places of what follows it are sent when it ends ([sendSongPlaces]). */
    internal var placesWait = false

    internal var placesJob: kotlinx.coroutines.Job? = null

    /** The lengths (scenes, song parts) the engine's places were last sent for. */
    internal var lengthsSent: List<List<Int>>? = null

    /** A song position on its way to the engine, not to be left there for another scene or the next ▶ ([dropAloneEnd]). */
    internal var songMarked = false
    internal var songMarkStep = 0

    /** Where ▶ starts, where a take starts (null: not chosen) and « Boucle », in each version of the song an edit left or made. */
    internal val playPlaces = PlaceMemory<Int>()
    internal val takePlaces = PlaceMemory<Int?>()
    internal val loopPlaces = PlaceMemory<IntRange?>()

    /** Bumped when [exportPartFor] learns a place [export] may have read too early. */
    internal val exportPartTick = MutableStateFlow(0)

    /** The part chosen for each version of the song it was followed through (see [followExportPart]). */
    internal val exportPartFor = object : LinkedHashMap<List<SongPart>, Int?>() {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<List<SongPart>, Int?>?) = size > 256
    }
    /** The version of the song last recorded in [exportPartFor]. */
    internal var exportPartLast: List<SongPart>? = null

    fun removeSongPart(index: Int) { removeSongPartBody(index) }

    fun setSongRepeats(index: Int, repeats: Int) { setSongRepeatsBody(index, repeats) }

    fun splitSongPart(index: Int, atBar: Int) { splitSongPartBody(index, atBar) }

    internal val _songLoop = MutableStateFlow<IntRange?>(null)
    /**
     * The song parts the timeline loops over (« Boucle »), null: none. Not saved: a way of
     * listening, like « suivre le morceau ». By place in the song: it goes where its parts go
     * ([followSongPlaces]), and is over when none is left.
     */
    val songLoop: StateFlow<IntRange?> = _songLoop.asStateFlow()

    /**
     * Lot UI-RESTES, CS-9: the song row « ▶ cette partie » loops when that part lasts longer than its scene (a
     * Couplet of 16 bars on a scene of 8): the row plays as the song has it, its whole length, over and over.
     * -1: the scene loops on its own. Only while « ⟳ Partie » is on.
     */
    internal var partLoopRow = -1

    fun setSongLoop(range: IntRange?) { setSongLoopBody(range) }

    fun showSceneToEdit(index: Int) { showSceneToEditBody(index) }

    fun toggleSong() { toggleSongBody() }

    fun listenFromDrop() { listenFromDropBody() }

    fun listenFromStart() { listenFromStartBody() }

    fun playSongPart(index: Int) { playSongPartBody(index) }

    /**
     * In song mode the next part is sent ahead; if it is the scene being edited (a part
     * repeated, or A then A), edits must reach that waiting copy too, or the swap would undo them.
     * The same for a scene waiting to take over at the next bar.
     */
    internal var restageJob: kotlinx.coroutines.Job? = null

    /** What the engine was given for its next swap: when, from which song step, in which metre, and what plays ([partContent]). */
    internal var waitingSent: Waiting? = null

    internal data class Waiting(val steps: Int, val songStep: Int, val bar: Int, val content: List<Any?>?)

    // --- Live grid (« Live » page): each track launches its own scene on a global quantum -------

    internal val _liveGrid = MutableStateFlow<LiveState?>(null)
    /** What each column of the live grid plays and waits for while the transport runs (null: stopped). */
    val liveGrid: StateFlow<LiveState?> = _liveGrid.asStateFlow()

    internal val _liveClock = MutableStateFlow(-1)
    /** Transport steps since play (-1: stopped or counting in), polled while the Live page is shown. */
    val liveClock: StateFlow<Int> = _liveClock.asStateFlow()

    internal val _liveMuted = MutableStateFlow<Set<String>>(emptySet())
    /** Tracks muted on the Live page (M): instant, never written in the project, gone at Stop. */
    val liveMuted: StateFlow<Set<String>> = _liveMuted.asStateFlow()

    internal val _liveAcid = MutableStateFlow<Map<Int, Float>>(emptyMap())
    /** The 303 settings moved on the Live page (param to 0..1): heard until Stop or a double tap, not written. */
    val liveAcid: StateFlow<Map<Int, Float>> = _liveAcid.asStateFlow()

    internal val _liveReturns = MutableStateFlow(listOf(0.5f, 0.5f))
    /** The reverb and echo returns on the Live page (0.5 = as mixed, 0 = none, 1 = twice): until Stop. */
    val liveReturns: StateFlow<List<Float>> = _liveReturns.asStateFlow()

    /** The project each slot's part was staged from: launched on the scene edited since, it is sent again. */
    internal val stagedFrom = arrayOfNulls<Project>(LiveSlots.COUNT)

    internal fun liveRemixSays(text: String) { liveRemixSaysBody(text) }

    internal fun liveRemixPushed() { liveRemixPushedBody() }

    /** Tests (no engine): the slot states the engine would give (see [NativeEngine.slotStates]). */
    internal var slotStatesForTest: IntArray? = null

    internal fun songPartSwappedForTest(index: Int, states: IntArray) { songPartSwappedForTestBody(index, states) }

    internal fun laneSceneForTest(t: AutoTarget): Int? = laneSceneForTestBody(t)

    internal fun queueSongPartForTest(index: Int) { queueSongPartForTestBody(index) }

    internal fun waitsForTest(slot: Int): Boolean = waitsForTestBody(slot)

    fun setLiveQuantum(code: Int) { setLiveQuantumBody(code) }

    fun setLiveRows(rows: Int) { setLiveRowsBody(rows) }

    fun launchPad(key: String, scene: Int) { launchPadBody(key, scene) }

    fun launchRow(scene: Int) { launchRowBody(scene) }

    /**
     * The grid as it was before each finger's press that launched ([pressLive]), by what it
     * pressed (a column's key, [ROW_PRESS] for a row or « ■ Tout »), the last press on top: a
     * retract puts back what waited before that press, whatever another finger pressed since.
     */
    internal val beforePress = HashMap<String, ArrayDeque<BeforePress>>()

    fun pressLive(key: String?, scene: Int): Boolean = pressLiveBody(key, scene)

    fun retractLive(key: String?) { retractLiveBody(key) }

    fun stopLiveTrack(key: String) { stopLiveTrackBody(key) }

    fun stopLiveAll() { stopLiveAllBody() }

    /** « ■ Tout » armed: the transport stops when the engine has stopped every block (a block launched since: not any more). */
    internal var stopAllArmed = false

    fun liveCutElsewhere(p: Project = project.value): Set<String> = liveCutElsewhereBody(p)

    fun toggleLiveMute(key: String) { toggleLiveMuteBody(key) }

    fun setLiveAcid(param: Int, value: Float) { setLiveAcidBody(param, value) }

    fun resetLiveAcid(param: Int) { resetLiveAcidBody(param) }

    fun setLiveReturn(bus: Int, value: Float) { setLiveReturnBody(bus, value) }

    /**
     * Tests only: the Live page's commands to the engine, in words (« perf 31 1.0 », « hold … »,
     * « macro … », « return … »), kept when set (unit tests run without the engine).
     */
    @androidx.annotation.VisibleForTesting
    internal var liveCommandsForTest: MutableList<String>? = null

    /** The Live page's effects talk to an engine (or a test listens). */
    internal val liveEngine: Boolean get() = NativeEngine.isAvailable || liveCommandsForTest != null

    /** Where the Live page's whole-mix effects are, by [AutoTarget.LIVE] number (the returns apart: [liveReturns]). */
    internal val livePerf = FloatArray(AutoTarget.LIVE_RESET_ALL + 1) { AutoTarget.liveRest(it) }

    /** Song curves of the Live page's effects a finger holds (touch take-over), packed targets. */
    internal val liveHeld = HashSet<Int>()

    internal val _liveFx = MutableStateFlow(LiveFxUi())
    /**
     * What the Live page's effects are doing (until Stop, not saved): each whole-mix effect away
     * from its rest (held effects at 1, the build-up knob, the DJ filter), the locked ones, the
     * tracks' kills, a Drop armed for the next bar. Their settings are the project's
     * ([com.pocketstudio.model.Project.liveFx], [setLiveFxSettings]).
     */
    val liveFx: StateFlow<LiveFxUi> = _liveFx.asStateFlow()

    /** The grid of the held effects (the project's « Départ des effets »), in sixteenths. */
    internal val liveGridSteps: Int get() = project.value.liveFx.gridSteps

    fun livePerformance(param: Int, value: Float) { livePerformanceBody(param, value) }

    fun liveHold(param: Int, on: Boolean) { liveHoldBody(param, on) }

    fun liveRoll(division: LiveDivision?) { liveRollBody(division) }

    fun liveRollDivision(): LiveDivision? = liveRollDivisionBody()

    fun liveKill(band: Int, on: Boolean, ch: Int = MASTER) { liveKillBody(band, on, ch) }

    fun liveThrow(bus: Int, ch: Int = MASTER) { liveThrowBody(bus, ch) }

    fun liveRiser(down: Boolean = false) { liveRiserBody(down) }

    fun setLiveBuildUp(value: Float) = setLiveBuildUpBody(value)

    fun liveDrop() { liveDropBody() }

    internal var dropWatch: kotlinx.coroutines.Job? = null

    /** On/off effects pressed and waiting for their grid line (packed target → that line, sixteenths). */
    internal val livePressLine = HashMap<Int, Double>()

    /** The bar line a Drop waits for (sixteenths since play), null: none waiting. */
    internal var dropAt: Double? = null

    fun liveResetAll() { liveResetAllBody() }

    fun leaveLive() {
        val on = liveLeftOn()
        leaveLiveBody()
        if (on && _notice.value == null) _notice.value = tr("Tu as quitté le Live : effets, cadenas, pistes coupées et réglages de la 303 sont remis comme avant.")
    }

    fun setLiveLock(param: Int, locked: Boolean) { if (!locked || !lockWouldBeMute(param)) setLiveLockBody(param, locked) }

    fun setLiveFxSettings(settings: com.pocketstudio.model.LiveFxSettings) { setLiveFxSettingsBody(settings) }

    internal val _liveChops = MutableStateFlow<Set<Int>>(emptySet())
    /** Mixer channels whose « Hachoir de voie » is held on the Live page (until let go or Stop, not saved). */
    val liveChops: StateFlow<Set<Int>> = _liveChops.asStateFlow()

    fun liveTrackChop(ch: Int, on: Boolean) { liveTrackChopBody(ch, on) }

    /** Settings a take moved (packed targets): held in the engine to the take's end, as written. */
    internal val takeHeld = HashSet<Int>()
    internal val takeHeldForTest: Set<Int> get() = takeHeld

    internal fun slotStrips(p: Project, slot: Int): List<Int> = slotStripsBody(p, slot)

    internal fun liveLaunchedForTest(slot: Int, scene: Int, step: Int) = liveLaunchedForTestBody(slot, scene, step)

    internal val launchBuf = IntArray(LiveSlots.COUNT * 3 * 4)

    internal var launchWatch: kotlinx.coroutines.Job? = null

    suspend fun pollLiveGrid() { pollLiveGridBody() }

    // --- « Enregistrer la performance »: the Live page's play written into the song ------------

    internal val _take = MutableStateFlow<com.pocketstudio.app.live.TakeUi>(com.pocketstudio.app.live.TakeUi.Ready)
    /** The ● of the Live page: ready, armed, recording, writing, done. */
    val take: StateFlow<com.pocketstudio.app.live.TakeUi> = _take.asStateFlow()

    internal val _takeAppend = MutableStateFlow(false)
    /** The take replaces the song (false, the default) or comes after it (« Ajouter à la suite »). */
    val takeAppend: StateFlow<Boolean> = _takeAppend.asStateFlow()

    fun setTakeAppend(append: Boolean) { setTakeAppendBody(append) }

    /** True while a take is armed or recording: Annuler waits for its end. */
    val performanceTaking: Boolean get() = _take.value.running

    internal var performance: com.pocketstudio.model.PerformanceTake? = null
    internal var performanceBefore: Project? = null
    internal var performanceDepth = 0
    internal var performanceAppend = false
    /** Launches of the take counted for its parts (the song holds 128). */
    internal var performanceParts = 0
    /** 256-bar stretches of the take counted for its parts (a part lasts 256 bars at most). */
    internal var performanceStretch = 0
    /** Song parts the take uses so far (the song's before it, when appending). */
    internal var performancePartsUsed = 0
    internal var performanceJob: kotlinx.coroutines.Job? = null

    /** Tests (no engine): the transport step the take's clock reads. */
    internal var takeClockForTest = -1

    /** Tests: what the phone's notification was last told (REC, its chronometer). */
    internal var playbackShownForTest = PlaybackStatus()
        private set

    fun togglePerformance() { togglePerformanceBody() }

    // « Notes » on the Live page: an instrument track played live, written into a take on the sixteenth.

    /** [early]: pressed while the take was still armed, a hair before its first step. */
    internal class LiveHeld(val at: Double, val velocity: Float, val early: Boolean = false)
    internal val liveKeysHeld = HashMap<Long, LiveHeld>()

    internal fun liveNoteHeldForTest(id: Int, pitch: Int): Boolean = liveNoteHeldForTestBody(id, pitch)

    fun liveNoteOn(id: Int, pitch: Int, velocity: Float) { liveNoteOnBody(id, pitch, velocity) }

    fun liveNoteOff(id: Int, pitch: Int) { liveNoteOffBody(id, pitch) }

    /** Step 7b: the keys held on the 303 while its cell records, the last one sounding. */
    internal val acidKeys = ArrayList<Int>()

    /** MIDI keys down, each with the track it started on (its release goes there, as the engine's). */
    internal val midiKeyTrack = HashMap<Int, Int>()

    // --- Lot 4b: an empty cell of the Live grid filled from the Live page (Benjamin's n° 9) ---

    internal val _cellRecording = MutableStateFlow<com.pocketstudio.app.live.CellRecording?>(null)
    /** The empty cell recording what is played (« Jouer et enregistrer ici »), null: none. */
    val cellRecording: StateFlow<com.pocketstudio.app.live.CellRecording?> = _cellRecording.asStateFlow()
    internal val cellNotes = ArrayList<com.pocketstudio.model.PlayedMemory.KeptNote>()
    internal val cellHits = ArrayList<com.pocketstudio.model.PlayedMemory.KeptHit>()
    internal val cellHeld = HashMap<Long, LiveHeld>()
    /** Where the cell was armed, on the clock of [playedClock] (the engine's own while it plays). */
    internal var cellArmedAt = 0.0

    fun recordCell(key: String, scene: Int) { recordCellBody(key, scene) }

    /** Step 7b: the microphone of the audio cell recording (null: none). Each recording has its own (C18-live-90). */
    internal var cellMic: CellMicrophone? = null
    /** Tests: the take an audio cell « records » instead of the microphone, and the step its first frame is heard at. */
    internal var cellMicForTest: Pair<Pcm, Double>? = null

    fun liveDrumHit(lane: Int, velocity: Float = 0.9f) { liveDrumHitBody(lane, velocity) }

    fun midiCellPad(lane: Int, velocity: Float): Boolean = midiCellPadBody(lane, velocity)

    fun stopCellRecording() = stopCellRecordingBody()

    fun cancelCellRecording() { cancelCellRecordingBody() }

    fun copyCell(fromKey: String, fromScene: Int, toKey: String, toScene: Int): Boolean = copyCellBody(fromKey, fromScene, toKey, toScene)

    fun clearCell(key: String, scene: Int) { clearCellBody(key, scene) }

    fun placeInCell(key: String, scene: Int, pcm: Pcm, name: String, known: Double = 0.0, oneShot: Boolean = false, bars: Int? = null): Boolean = placeInCellBody(key, scene, pcm, name, known, oneShot, bars)

    // The live pads played during the take: one audio track (« Pads live ») once it is written.

    /** Taps on the live pads during the take (armed or recording), on its clock. */
    internal var performancePadTaps = ArrayList<com.pocketstudio.model.LivePadTake.Tap>()
    /** The pads already sounding when the take was armed. */
    internal var performancePadsAtStart: Set<Int> = emptySet()
    /** Where, how hard and with which sound they were struck ([padsHeld] when the take was armed). */
    internal var performancePadsHeld: Map<Int, com.pocketstudio.model.LivePadTake.Held> = emptyMap()

    /** The live pads struck since the transport started, a take or not: a loop is often on long before ● (C18-live-125, 131). */
    internal var padsHeld: Map<Int, com.pocketstudio.model.LivePadTake.Held> = emptyMap()

    /** Tests: what the last take's live pads played. */
    internal var padSpansForTest: List<com.pocketstudio.model.LivePadTake.Span>? = null

    /** Tests: the pads sounding as the engine says (null: [liveStates]). */
    internal var livePadsSoundingForTest: Set<Int>? = null

    /** Tests (the bench's stand-in engine): a live pad toggled, from Pad Live or from Live › Pads ([toggleLive]). */
    internal var liveToggledForTest: ((Int) -> Unit)? = null

    /** Tests (the bench's stand-in engine): every live pad cut ([stopLive]). */
    internal var liveStoppedForTest: (() -> Unit)? = null

    /** C18-live-05: take [takeId]'s live pads being written: undone meanwhile, the writing stops; redone, it starts again. */
    internal class PadsWriting(val takeId: String, val write: (PadsWriting) -> kotlinx.coroutines.Job?) {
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
    internal val padsWritings = ArrayList<PadsWriting>()

    internal fun tickPerformance() { tickPerformanceBody() }

    /** [session.undoDepth] just after the last take was written (its undo step on top). */
    internal var performanceDoneDepth = -1
    /** V2-082: the undo steps of the song versions dropped right after that take, oldest first ([canUndoPerformance]). */
    internal val versionDropsAfterTake = ArrayList<Any?>()
    /** V2-066: the undo step of the last song version dropped, taken back from its own sheet. */
    internal var versionDropStep: Any? = null
    /** That version, with its place in the list: brought back during a take, when [undo] waits. */
    internal var versionDropped: Pair<Int, com.pocketstudio.model.SongVersion>? = null
    /** The id of the last take written ([Project.liveTake] while the song holds it). */
    internal var performanceDoneId = ""

    fun canUndoPerformance(): Boolean = canUndoPerformanceBody()

    fun undoPerformance() { undoPerformanceBody() }

    fun listenPerformance() { listenPerformanceBody() }

    fun leaveLiveEndingTake() { leaveLiveEndingTakeBody() }

    fun dismissPerformance() { dismissPerformanceBody() }

    fun restoreSongVersion(index: Int) { restoreSongVersionBody(index) }

    fun dropSongVersion(index: Int) { dropSongVersionBody(index) }

    // --- Automation (mixer settings that move with the loop) ----------------------------------

    internal val _automationRecord = MutableStateFlow(false)
    /** While on and playing, moving an automated control writes it on the current step. */
    val automationRecord: StateFlow<Boolean> = _automationRecord.asStateFlow()

    fun toggleAutomationRecord() { toggleAutomationRecordBody() }

    fun setAutomationLoopSteps(index: Int, steps: Int) { setAutomationLoopStepsBody(index, steps) }

    fun setAutomationMode(index: Int, mode: Int) { setAutomationModeBody(index, mode) }

    fun setAutomationSongPoint(index: Int, bar: Int, value: Float?) { setAutomationSongPointBody(index, bar, value) }

    fun editAutomationLane(index: Int, key: String?, transform: (AutomationLane, Project) -> AutomationLane) { editAutomationLaneBody(index, key, transform) }

    fun addFilterAutomation(ch: Int) { addFilterAutomationBody(ch) }

    fun addAutomation(target: AutoTarget) { addAutomationBody(target) }

    fun removeAutomation(index: Int) { removeAutomationBody(index) }

    fun clearAutomation(index: Int) { clearAutomationBody(index) }

    fun setAutomationPoint(index: Int, step: Int, value: Float?) { setAutomationPointBody(index, step, value) }

    /** C18-rythme-389: a gesture is being written (its edits are seen inside it): it is a take, it never loops the part. */
    internal var gestureOn = false

    internal fun recordGesture(target: AutoTarget, value: Float, step: Int, songStep: Int) { recordGestureBody(target, value, step, songStep) }

    // --- Remix: a separated song played along with the project ---------------------------------

    /** Lot D2 (« case Remix du Live »): a passage of the song per brick of the Live grid's remix column. */
    val liveRemix = com.pocketstudio.app.live.LiveRemixCells(this)

    internal var stems: NativeStems? = null
    internal var stemsId: String? = null
    /** Length in seconds of the stems loaded ([stemsId]): the export's end for a project saved before it kept it. */
    internal val remixSeconds = MutableStateFlow(0.0)
    // The song stretched to the project's tempo (Remix.followTempo), and what it was made for.
    internal var stretched: NativeStems? = null
    internal var stretchedFor: Pair<String?, Double>? = null
    internal var remixStretchJob: kotlinx.coroutines.Job? = null
    internal var stretchPending: Pair<String, Double>? = null
    /** Stretch of what the engine plays now (engine frames = song frames x this). */
    internal var playRatio = 1.0
    internal val _remixStretching = MutableStateFlow(false)
    /** True while the song is being fitted to the project's tempo. */
    val remixStretching: StateFlow<Boolean> = _remixStretching.asStateFlow()

    /** What an export renders with, from its start to its end (C18-remix-146): never the tempo touched meanwhile. */
    internal inner class ExportHold(val project: Project) {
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

    internal var exportHold: ExportHold? = null
    /** The hold whose export is being described ([pushRemix] gives the engine its song). */
    internal var describedHold: ExportHold? = null

    /** Fits the song to the tempo in the background; tempo drags settle first. */
    internal val stretchFailed = HashSet<Pair<String, Double>>()

    internal object RemixCopy {
        /**
         * Stretch of the copy to play for [wanted] (1.0 = the song as is): the one made for it once
         * ready; meanwhile the copy for the previous tempo goes on (no swap back to the song's own
         * tempo during a tempo drag); the song as is when it cannot be fitted.
         */
        fun playRatio(canFit: Boolean, setId: String?, wanted: Double, stretchedFor: Pair<String?, Double>?): Double =
            if (!canFit || wanted == 1.0) 1.0 else stretchedFor?.takeIf { it.first == setId }?.second ?: 1.0
    }

    fun setRemixFollowTempo(on: Boolean) = setRemixFollowTempoBody(on)
    internal var stemsJob: kotlinx.coroutines.Job? = null
    internal val _remixLoading = MutableStateFlow(false)
    val remixLoading: StateFlow<Boolean> = _remixLoading.asStateFlow()

    /** Waveform overview of the loaded stems (null until loaded). */
    internal val _stemOverview = MutableStateFlow<StemOverview?>(null)
    val stemOverview: StateFlow<StemOverview?> = _stemOverview.asStateFlow()

    /** Song position (frames at 48 kHz) while the stems play, else -1. */
    internal val _stemPosition = MutableStateFlow(-1L)
    val stemPosition: StateFlow<Long> = _stemPosition.asStateFlow()

    /**
     * The stem board's peaks: read from the song loaded for the remix, a few seconds at a time
     * (worker thread). Frames at 48 kHz, of the song as separated (never the stretched copy).
     */
    val boardPeaks: com.pocketstudio.app.remix.StemPeakSource = com.pocketstudio.app.remix.StemPeakSource { stem ->
        val loaded = stems ?: error("no stems loaded")
        com.pocketstudio.app.remix.StemPeaks.of(loaded.frames, 2) { start, count -> loaded.extract(stem, start, count.toLong()) }
    }

    suspend fun pollStemPosition() { pollStemPositionBody() }

    fun setRemixStartAt(fraction: Float) { setRemixStartAtBody(fraction) }

    /** Song step the live playback started on, as the remix places its song ([remixFrom]). */
    internal var remixFromLive = 0
    /** The song step an export engine starts on ([describe] sets it; else a scene on its own). */
    internal var captureSongStep = NativeEngine.OUTSIDE_SONG

    fun setRemixAt(step: Int) = setRemixAtBody(step)

    internal var overviewJob: kotlinx.coroutines.Job? = null
    internal var overviewFor: NativeStems? = null

    /** A8: the board of a song of the library cut apart (null: the project's own song, or none). */
    internal val _apartBoard = MutableStateFlow<com.pocketstudio.app.remix.StemBoardUi?>(null)
    val apartBoard: StateFlow<com.pocketstudio.app.remix.StemBoardUi?> = _apartBoard.asStateFlow()

    fun cutApart(set: StemSet) { cutApartBody(set) }

    fun closeApart() { closeApartBody() }

    fun useSong(
        set: StemSet, heard: List<Boolean>? = null,
        choice: com.pocketstudio.model.SongImport? = null, sections: List<com.pocketstudio.model.SongSection> = emptyList(),
        /** Audit ultra round 1, n° 1: « Découper ce que je veux »: every part muted (a store of sounds, as « Dans un nouveau projet »). */
        asSource: Boolean = false,
    ): Boolean = useSongBody(set, heard, choice, sections, asSource)

    fun clearRemix() { clearRemixBody() }

    fun setStemVolume(stem: Int, v: Float) = setStemVolumeBody(stem, v)
    fun toggleStemMute(stem: Int) { toggleStemMuteBody(stem) }

    fun toggleStemSolo(stem: Int) = toggleStemSoloBody(stem)
    fun setRemixStartBar(bar: Int) = setRemixStartBarBody(bar)

    fun cutStemAt(stem: Int, step: Int) { cutStemAtBody(stem, step) }

    fun moveStemPieceAt(stem: Int, step: Int, bars: Int) { moveStemPieceAtBody(stem, step, bars) }

    fun toggleStemFadeAt(stem: Int, step: Int, atStart: Boolean) { toggleStemFadeAtBody(stem, step, atStart) }

    fun removeStemPieceAt(stem: Int, step: Int) { removeStemPieceAtBody(stem, step) }

    fun resetStem(stem: Int) = resetStemBody(stem)

    fun lengthenSongForRemix() { lengthenSongForRemixBody() }

    fun cutRemixAtSongEnd() { cutRemixAtSongEndBody() }

    /** Bars « → Pad » and « → Live » copy (1, 2 or 4): kept while the user goes to the drums and back. */
    internal val _remixPadBars = MutableStateFlow(1)
    val remixPadBars: StateFlow<Int> = _remixPadBars.asStateFlow()
    fun setRemixPadBars(bars: Int) { setRemixPadBarsBody(bars) }

    /** A cut waiting for the user's word: every pad is used, the selected one would be covered. */
    data class StemPadAsk(val stem: Int, val bars: Int, val lane: Int)
    internal val _stemPadAsk = MutableStateFlow<StemPadAsk?>(null)
    val stemPadAsk: StateFlow<StemPadAsk?> = _stemPadAsk.asStateFlow()

    /** The last cut of the song put on a pad (its pad), and what the screen says of it. */
    data class RemixCut(val lane: Int, val message: String, /** V2-051: the live pad it is on, [lane] then -1. */ val live: Int = -1)
    internal val _remixCut = MutableStateFlow<RemixCut?>(null)
    val remixCut: StateFlow<RemixCut?> = _remixCut.asStateFlow()
    init { watchCutCard() }

    fun stemToPad(stem: Int, bars: Int) { stemToPadBody(stem, bars) }

    fun confirmStemPad(lane: Int? = null) { confirmStemPadBody(lane) }

    fun dismissStemPadAsk() { dismissStemPadAskBody() }

    fun splitVoice() { splitVoiceBody() }

    fun drumsToKit() { drumsToKitBody() }

    fun bassToNotes(acid: Boolean = false) = bassToNotesBody(acid)

    fun voiceToNotes() = voiceToNotesBody()

    fun editCut(key: String?, transform: (PadSample) -> PadSample) { editCutBody(key, transform) }

    fun playCut() { playCutBody() }

    fun stemToLive(stem: Int, bars: Int) = sayingFreeLivePad { stemToLiveBody(stem, bars) }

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
            it.songId = projectId
            // A2: the workshop's shelf is read from its file once; read here, off the screen's thread, before the cut screen asks.
            viewModelScope.launch(Dispatchers.IO) { runCatching { com.pocketstudio.app.remix.CutShelfStore.of(getApplication()) } }
        }

    /** What the stem board does to the project (tests drive it with their own edits and player). */
    internal val stemBoardHost: com.pocketstudio.app.remix.StemBoardHost = makeStemBoardHost()

    /** A song's stems as the stem board reads them: [fit] the copy at the project's tempo ([ratio] times as long), if any. */
    internal class StemReading(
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

    internal val _library = MutableStateFlow<LibraryState>(LibraryState.Missing)
    val library: StateFlow<LibraryState> = _library.asStateFlow()
    /** The bank shown in the browser (and loaded once opened). */
    internal val _bankId = MutableStateFlow(project.value.instrument?.bankId ?: InstrumentLibrary.BANKS[0].id)
    val bankId: StateFlow<String> = _bankId.asStateFlow()
    /** Banks in memory: the one shown in the browser and those the tracks play. */
    internal val fonts = HashMap<String, SoundFont>()
    internal val loadingBanks = HashSet<String>()
    /** The bank shown in the browser, once open. */
    internal val soundFont: SoundFont? get() = fonts[_bankId.value]
    /** Each bank's own state (C18-rythme-51); the one shown is [library]. Its lock: a download says how far it is from its own thread. */
    internal val bankStates = HashMap<String, LibraryState>()
    /** The banks being downloaded, and whether the user cancelled. */
    internal val bankDownloads = HashMap<String, java.util.concurrent.atomic.AtomicBoolean>()

    /** What each track's General MIDI instrument is in the live engine (bank, preset index). */
    internal val liveInstruments = HashMap<Int, Pair<SoundFont?, Int>>()

    /** The tracks' banks, sound files that would not open: not checked and said again at every ↶ (« Réessayer » tries again). */
    internal val refusedBanks = HashSet<String>()

    fun selectBank(id: String) { selectBankBody(id) }

    fun openLibrary() { openLibraryBody() }

    fun downloadLibrary() { downloadLibraryBody() }

    fun cancelLibraryDownload() { cancelLibraryDownloadBody() }

    fun selectInstrument(choice: InstrumentChoice?) { selectInstrumentBody(choice) }

    fun loadKit(kit: Preset, whole: Boolean = false) { loadKitBody(kit, whole) }

    /** The bank whose kit is being rendered ([loadKit]): not closed under it when another track, on another bank, is shown. */
    internal var kitBank: String? = null

    internal val _packsOnPhone = MutableStateFlow<List<com.pocketstudio.model.PackManifest>>(emptyList())
    /** The sound packs downloaded, read again when « Kit ▾ » or a pad's sheet opens. */
    val packsOnPhone: StateFlow<List<com.pocketstudio.model.PackManifest>> = _packsOnPhone.asStateFlow()

    fun refreshPacks() { refreshPacksBody() }

    fun kitChoices(packs: List<com.pocketstudio.model.PackManifest>, lib: LibraryState): List<KitChoice> = kitChoicesBody(packs, lib)

    fun chooseKit(id: String) { chooseKitBody(id) }

    fun loadTutoKit(sounds: Map<Int, Triple<String, String, com.pocketstudio.model.PackSound>>, done: (Boolean) -> Unit) { loadTutoKitBody(sounds, done) }

    internal var tutoKitLoading = false

    /** A pack sound's decoding on the bench (Robolectric has no FLAC decoder). */
    @androidx.annotation.VisibleForTesting
    internal var tutoKitDecodeForTest: ((java.io.File) -> com.pocketstudio.app.audio.Pcm)? = null

    /** The kit's cymbal rendered on the bench (Robolectric has no engine). */
    @androidx.annotation.VisibleForTesting
    internal var tutoRideRenderForTest: (() -> com.pocketstudio.app.audio.Pcm)? = null

    // --- Harmony (scale lock, chords, progressions, arpeggio, strum) -------------------------

    /** The empty 303's root before the keys tried in a row, the one the last of them gave it, and that key. */
    internal var keyTried: Triple<Int, Int, Harmony>? = null

    fun setHarmony(harmony: Harmony) { setHarmonyBody(harmony) }

    fun addChord(start: Int, length: Int, pitch: Int) { addChordBody(start, length, pitch) }

    /** Played as its notes are written: the arpeggio of « Arpège » goes with the notes it was made for. */
    internal fun NoteClip.asWritten(): NoteClip = copy(performance = performance.copy(arp = ArpMode.Off))

    fun applyProgression(progression: Progression) { applyProgressionBody(progression) }

    fun applyBassLine(progression: Progression) { applyBassLineBody(progression) }

    fun applyArpeggio(progression: Progression) { applyArpeggioBody(progression) }

    fun setPerformance(performance: Performance) = setPerformanceBody(performance)

    fun synthChordOn(pitch: Int) { synthChordOnBody(pitch) }

    fun synthChordOff(pitch: Int) = synthChordOffBody(pitch)

    // --- Audio to notes (Basic Pitch): a recording becomes the piano roll's notes --------------

    internal val _transcription = MutableStateFlow<SampleTask>(SampleTask.Idle)
    /** Busy / Recording / Failed while turning audio into notes; Idle otherwise. */
    val transcription: StateFlow<SampleTask> = _transcription.asStateFlow()
    internal var noteRecorder: MicRecorder? = null

    fun transcribeFile(uri: Uri) { transcribeFileBody(uri) }

    fun recordNotes() { recordNotesBody() }

    fun stopNoteRecording() { stopNoteRecordingBody() }

    fun dismissTranscription() { dismissTranscriptionBody() }

    internal var transcribing: kotlinx.coroutines.Job? = null

    fun replaceNoteClip(clip: NoteClip, key: String?) = replaceNoteClipBody(clip, key)

    fun addNote(note: Note) { addNoteBody(note) }

    fun removeNote(note: Note) = removeNoteBody(note)

    fun changeNote(old: Note, new: Note) = changeNoteBody(old, new)

    fun quantizeNotes(gridTicks: Int, strength: Float) = quantizeNotesBody(gridTicks, strength)

    fun notesAsPlayed() = notesAsPlayedBody()

    fun setNoteClipSteps(steps: Int) { setNoteClipStepsBody(steps) }

    fun clearNotes() { clearNotesBody() }

    fun clearTrackNotes(id: Int) { clearTrackNotesBody(id) }

    // --- Pad samples (import, microphone) --------------------------------------------------

    internal var stretchJob: kotlinx.coroutines.Job? = null

    val padSamples = PadSamples(File(store.folder(projectId), "samples"))
    val sampleInfo: StateFlow<Map<String, SampleInfo>> = padSamples.info
    internal val _sampleTask = MutableStateFlow<SampleTask>(SampleTask.Idle)
    val sampleTask: StateFlow<SampleTask> = _sampleTask.asStateFlow()
    internal var recorder: MicRecorder? = null

    /** The project's sounds being read after it opened (an export waits for it). */
    internal var samplesLoad: kotlinx.coroutines.Job? = null

    /** The live pads being prepared from the song ([fillLivePads]). */
    internal var liveFill: kotlinx.coroutines.Job? = null

    fun importSample(uri: Uri) = importSampleBody(uri)

    fun resampleSong(bars: Int) { resampleSongBody(bars) }

    /** The song being recorded onto the pad ([resampleSong]), its engine and whether it was stopped. */
    internal var resampleJob: kotlinx.coroutines.Job? = null
    internal var resampling: OfflineExport? = null
    @Volatile internal var resampleCancelled = false

    fun cancelResample() { cancelResampleBody() }

    fun importFolder(tree: Uri) = importFolderBody(tree)

    fun importZip(zip: Uri) = importZipBody(zip)

    fun startRecording() { startRecordingBody() }

    fun startLiveRecording(pad: Int) { startLiveRecordingBody(pad) }

    fun stopRecording() { stopRecordingBody() }

    fun removeSample() { removeSampleBody() }

    fun editPadSample(key: String?, transform: (PadSample) -> PadSample) = editPadSampleBody(key, transform)

    fun editPadSampleOf(lane: Int, key: String?, transform: (PadSample) -> PadSample) { editPadSampleOfBody(lane, key, transform) }

    // --- Slicing ---------------------------------------------------------------------------

    internal val _slicer = MutableStateFlow<SlicerUi?>(null)
    val slicer: StateFlow<SlicerUi?> = _slicer.asStateFlow()
    internal var sliceJob: kotlinx.coroutines.Job? = null

    fun openSlicer() { openSlicerBody() }

    fun closeSlicer() { closeSlicerBody() }

    fun setSliceMode(mode: SliceMode) { setSliceModeBody(mode) }

    fun setSliceSensitivity(v: Float) { setSliceSensitivityBody(v) }

    fun setSliceGrid(n: Int) { setSliceGridBody(n) }

    fun toggleSliceMarker(at: Float) { toggleSliceMarkerBody(at) }

    fun applySlices() { applySlicesBody() }

    fun dismissSampleError() { dismissSampleErrorBody() }

    internal class UserMessage(message: String) : Exception(message)

    /** What a sound that could not be put in place says (pads and audio tracks alike). */
    /**
     * A sound that could not go on its pad: the pad's own line says why (Pad Live, the Live page, the pad's card in
     * Pro) and, for a drum pad, a word over the screen too (Audit ultra round 2, zone 1, n° 1: the Mode simple's pad
     * shows no such line, « Poser » looked like it did nothing).
     */
    @JvmName("failedPlacing") // internal would rename it on the JVM: C18t77LeftoversTest calls it by its name
    internal fun failedPlacing(words: String, live: Int?) {
        _sampleTask.value = SampleTask.Failed(words)
        if (live == null) _notice.value = tr("Le son n'a pas pu être posé sur le pad : %s", words)
    }

    // --- Mixer -----------------------------------------------------------------------------

    // The limiter's slot starts at 1 (no limiting): 0 read as a gain was « retenu de 214748368 dB » (lot 2).
    internal val _meters = MutableStateFlow(FloatArray(NativeEngine.METERS).also { it[NativeEngine.METER_LIMITER] = 1f })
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
    internal var meterPoller: Any? = null
    internal val meterPeaks = FloatArray(NativeEngine.METERS).also { it[NativeEngine.METER_LIMITER] = 1f }
    internal val meterFresh = FloatArray(NativeEngine.METERS)
    internal val reductionShown = FloatArray(NativeEngine.INSERT_METERS)
    internal val reductionFresh = FloatArray(NativeEngine.INSERT_METERS)
    internal val _reductions = MutableStateFlow(FloatArray(NativeEngine.INSERT_METERS))
    /** Each insert's compressor gain reduction in dB (channel * 8 + slot), polled with the meters. */
    val reductions: StateFlow<FloatArray> = _reductions.asStateFlow()
    internal val loudnessFresh = FloatArray(NativeEngine.LOUDNESS)
    internal val _loudness = MutableStateFlow(FloatArray(NativeEngine.LOUDNESS) { NativeEngine.LOUDNESS_NONE })
    /**
     * The master's loudness and true peak ([NativeEngine.LOUDNESS_MOMENTARY]…), polled with [meters];
     * the peak since the last reading ([NativeEngine.LOUDNESS_RECENT_PEAK]) is held a second (a clip light).
     */
    val loudness: StateFlow<FloatArray> = _loudness.asStateFlow()
    internal val recentPeak = com.pocketstudio.app.mixer.PeakHold()

    suspend fun pollMeters() { pollMetersBody() }

    internal val _spectrum = MutableStateFlow<FloatArray?>(null)
    /** Master output spectrum (dB per band) while the analyser is open. */
    val spectrum: StateFlow<FloatArray?> = _spectrum.asStateFlow()

    suspend fun pollSpectrum() { pollSpectrumBody() }

    internal val micThread = java.util.concurrent.Executors.newSingleThreadExecutor().asCoroutineDispatcher()
    internal val _tuner = MutableStateFlow<com.pocketstudio.app.analysis.TunerReading?>(null)
    val tuner: StateFlow<com.pocketstudio.app.analysis.TunerReading?> = _tuner.asStateFlow()
    internal val _tunerMic = MutableStateFlow<Boolean?>(null)
    /** null while opening, false when the microphone is unavailable. */
    val tunerMic: StateFlow<Boolean?> = _tunerMic.asStateFlow()

    suspend fun runTuner() { runTunerBody() }

    fun setChannelVolume(ch: Int, v: Float) { setChannelVolumeBody(ch, v) }

    fun setChannelPan(ch: Int, pan: Float) { setChannelPanBody(ch, pan) }
    fun toggleMute(ch: Int) = toggleMuteBody(ch)
    fun toggleSolo(ch: Int) = toggleSoloBody(ch)

    fun clearSolos() { clearSolosBody() }

    fun unmuteChannels(chs: List<Int>) { unmuteChannelsBody(chs) }

    fun resetMixLevels() { resetMixLevelsBody() }

    fun resetChannelVolume(ch: Int) { resetChannelVolumeBody(ch) }

    fun applyMixTip(tip: com.pocketstudio.model.guide.MixTip) { applyMixTipBody(tip) }

    /**
     * The drum sounds the Mix tab shows with a meter each: while shown they play through their
     * own strip (left neutral when the project gives it nothing: the sound is the same), whose
     * meter the engine reads. Empty when the tab goes.
     */
    internal var meteredPads: Set<Int> = emptySet()

    fun meterPads(lanes: Set<Int>) { meterPadsBody(lanes) }

    internal fun showMetersForTest(meters: FloatArray, loudness: FloatArray? = null) { showMetersForTestBody(meters, loudness) }

    /** Tests: the mixer pushes made ("all", or "strip <ch>" for one strip's changes). */
    internal var mixerPushesForTest: MutableList<String>? = null

    /** The sidechain key the live engine was last given (pushSidechain). */
    internal var liveSidechainKey = Int.MIN_VALUE

    fun setInsertScenes(ch: Int, slot: Int, scenes: Set<Int>?) { setInsertScenesBody(ch, slot, scenes) }

    fun setInsertType(ch: Int, slot: Int, type: EffectType) = setInsertTypeBody(ch, slot, type)

    fun setInsertBypass(ch: Int, slot: Int, bypass: Boolean) = setInsertBypassBody(ch, slot, bypass)

    fun moveInsert(ch: Int, from: Int, to: Int) { moveInsertBody(ch, from, to) }

    fun setInsertParam(ch: Int, slot: Int, param: Int, value: Float) { setInsertParamBody(ch, slot, param, value) }

    fun setMacro(ch: Int, macro: Int, value: Float) = setMacroBody(ch, macro, value)

    fun setMacroPair(ch: Int, x: Int, xValue: Float, y: Int, yValue: Float) = setMacroPairBody(ch, x, xValue, y, yValue)

    fun applyFx(ch: Int, presetId: String) { applyFxBody(ch, presetId) }

    internal val _auditioning = MutableStateFlow<Pair<Int, String>?>(null)
    /** The ready-made effect heard on a strip while a finger holds its chip (strip, preset id). */
    val auditioning: StateFlow<Pair<Int, String>?> = _auditioning.asStateFlow()

    fun auditionFx(ch: Int, presetId: String?) { auditionFxBody(ch, presetId) }

    /** The song started by holding an ambience ([auditionFx]): letting go stops it, unless ▶ or ■ was touched since. */
    internal var auditionStartedPlay = false

    fun setSend(ch: Int, bus: Int, level: Float) { setSendBody(ch, bus, level) }

    fun setBusParam(bus: Int, param: Int, value: Float) { setBusParamBody(bus, param, value) }

    // --- Subtractive synth -------------------------------------------------------------------

    internal val _keyboardOctave = MutableStateFlow(4)
    val keyboardOctave: StateFlow<Int> = _keyboardOctave.asStateFlow()

    fun shiftKeyboardOctave(delta: Int) { shiftKeyboardOctaveBody(delta) }

    /** Keys down on the keyboard, the track each one plays (released there, whatever is selected since). */
    internal val keysDown = HeldKeys()

    fun synthNoteOn(note: Int, velocity: Float = 0.85f) { synthNoteOnBody(note, velocity) }

    fun synthNoteOff(note: Int) { synthNoteOffBody(note) }

    // --- Live recording: what is played (keyboard, MIDI, pads) is written into the loop --------

    internal val _recording = MutableStateFlow(false)
    /** True while armed: notes go into the piano roll, pad hits into the drum steps. */
    val recording: StateFlow<Boolean> = _recording.asStateFlow()

    /**
     * Recording while another scene than the one shown plays (« Rester sur ma scène » during the
     * song): that scene, where the take goes (said by the ●); else null.
     */
    val recordInto: StateFlow<Int?> = combine(_recording, project, _sessionUi, _transport) { rec, _, _, t ->
        if (rec && t.playing && editsWait) heardScene else null
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    internal var recordBefore: Project? = null
    /** Undo steps when the take started: an edit made during it folds into the take's step. */
    internal var recordDepth = 0
    internal val heldNotes = HashMap<Int, HeldNote>()  // by pitch
    /** The keys down on each pitch during the take: two keys of a scale may play the same one (it sounds until the last goes up). */
    internal val heldKeys = HashMap<Int, Int>()
    /** N-35-1: the frozen tracks already said since ● was touched: each key let go does not say it again. */
    internal val frozenSaid = HashSet<Int>()

    /** A key held while recording: where it started, on which track and in which scene. */
    internal data class HeldNote(val tick: Int, val velocity: Float, val track: Int, val scene: Int)

    fun toggleRecord(notes: Boolean = false) { toggleRecordBody(notes) }

    /** T12-69: the live take started the music: its « Arrêter » stops both. Music already playing goes on. */
    internal var takeStartedPlay = false

    /** REV-66: the live take really records (a take started stopped counts in first: its chronometer waits). */
    internal val _liveTaking = MutableStateFlow(false)
    internal var liveCountInJob: kotlinx.coroutines.Job? = null
    /** Tests: without the engine, [takeClockForTest] plays its count-in. */
    internal var liveCountInForTest = false

    internal val _takeLoopGrown = MutableStateFlow(false)
    /** The last ● on the synth grew a one-bar note loop to four bars (said under the top bar until dismissed). */
    val takeLoopGrown: StateFlow<Boolean> = _takeLoopGrown.asStateFlow()
    internal val _takeLoopSong = MutableStateFlow(false)
    /** That longer loop also made the song's parts of this scene longer (said in the same notice). */
    val takeLoopSong: StateFlow<Boolean> = _takeLoopSong.asStateFlow()
    fun dismissTakeLoop() { dismissTakeLoopBody() }

    /** The take is the Mode simple's melody (« Ma mélodie »): it is heard through the song once written. */
    internal var takeSpreads = false

    /** Tests (no engine): the place a gesture is heard at, in sixteenths of the playing scene (see [recordPosition]). */
    internal var recordPositionForTest: Double? = null

    /**
     * What each grid slot plays: its scene (-1: stopped), the steps its loop had already played when the
     * part began ([SongPart.fromBars]), and how long the part or scene playing lasts, in steps.
     */
    internal class SlotScenes(val scenes: IntArray, val from: IntArray, val steps: Int)

    /**
     * What the grid slots played before the engine's last scene swap: a gesture heard before the
     * swap but read after it goes there. Null: no swap since play.
     */
    internal var beforeSwap: SlotScenes? = null

    /** The song part the engine plays (null: a scene on its own). */
    internal fun partHeard(): SongPart? {
        val ui = _sessionUi.value
        return (ui.removed ?: project.value.song.getOrNull(ui.songIndex))?.takeIf { ui.songIndex >= 0 }?.let(this::underWay)
    }

    fun recordNoteOn(pitch: Int, velocity: Float) { recordNoteOnBody(pitch, velocity) }

    /** The sustain pedal is down: keys released meanwhile are written when it comes up. */
    internal var sustainDown = false
    /** Keys released while the pedal is down, still sounding (by pitch). */
    internal val sustained = HashSet<Int>()

    fun recordSustain(down: Boolean) { recordSustainBody(down) }

    fun recordNoteOff(pitch: Int) { recordNoteOffBody(pitch) }

    fun midiNote(channel: Int, pitch: Int, velocity: Float, on: Boolean) { midiNoteBody(channel, pitch, velocity, on) }

    fun synthAllOff() { pedalUp(); synthAllOffBody() }

    fun setSynthParam(index: Int, value: Float) { setSynthParamBody(index, value) }

    fun applySynthPreset(patch: SynthPatch, key: String? = null, name: String? = null, say: Boolean = name != null, hear: Boolean = false) { applySynthPresetBody(patch, key, name, say, hear) }

    // --- Phase 35: « ● Enregistrer » in each editor, what comes after a take, the last bars played --

    internal val _noteTake = MutableStateFlow<com.pocketstudio.app.record.NoteTakeUi?>(null)
    /**
     * The take of an editor's record bar: counting in, recording, then done (Garder, Remettre en
     * rythme, Refaire). Null: none (the record bar shows « ● Enregistrer »).
     */
    val noteTake: StateFlow<com.pocketstudio.app.record.NoteTakeUi?> = _noteTake.asStateFlow()

    internal val _takeEmpty = MutableStateFlow(false)
    /** The last take ended with nothing played: « Rien n'a été joué » under its button, for [TAKE_EMPTY_MS] or until the next one. */
    val takeEmpty: StateFlow<Boolean> = _takeEmpty.asStateFlow()
    internal var takeEmptyJob: kotlinx.coroutines.Job? = null

    /** The notes the last take wrote, by (scene, track), as they are now in the project. */
    internal var takeNotes: MutableMap<Pair<Int, Int>, List<Note>> = HashMap()
    internal val takeTrail = TakeTrail()
    /** The hits the last take added, as (scene, lane, step). */
    internal var takeHits: MutableList<Triple<Int, Int, Int>> = ArrayList()
    /** The notes there before that the last take replaced (the same key played on them), by (scene, track): « Refaire » gives them back. */
    internal var takeReplaced: MutableMap<Pair<Int, Int>, List<Note>> = HashMap()
    /** The hits there before whose strength the last take changed, by (scene, lane, step): « Refaire » gives them back. */
    internal var takeReplacedHits: MutableMap<Triple<Int, Int, Int>, com.pocketstudio.model.Hit> = HashMap()
    /** The project when the last take began (Refaire of a 303 take puts its curves back). */
    internal var takeStartProject: Project? = null
    internal var takeEndProject: Project? = null  // C18-remix-53: as it was when the last take ended
    internal var takeTrack = -1  // C18-remix-84: the track shown when the last take began (-1: gone since)
    internal var takeMetronomeOn = false
    internal var takeAcidRecord = false
    /** Keys pressed during the take, and those it could not keep with why (the first few): its journal line. */
    internal var takeKeys = 0
    /** The take played a hit inside a triplet already there, which plays it. */
    internal var takeCovered = false
    internal val takeDrops = ArrayList<String>()

    /**
     * What the last take heard and kept, as its journal line says (« Prise clavier : 4 touches,
     * 4 notes »; a key it could not keep, with why and where): a take that keeps nothing of keys
     * played is told apart from one where nothing was played. Null before the first take.
     */
    var lastTakeReport: String? = null
        internal set
    internal var takeWatch: kotlinx.coroutines.Job? = null

    fun recordTake(source: com.pocketstudio.app.record.TakeSource, melody: Boolean = false) { recordTakeBody(source, melody) }

    fun keepNoteTake() { keepNoteTakeBody() }

    fun takeInTime(strength: Float = 1f) { takeInTimeBody(strength) }

    fun takeAsPlayed() { takeAsPlayedBody() }

    fun redoTake() { redoTakeBody() }

    fun undoLastTakeGesture() { undoLastTakeGestureBody() }

    /** One gesture a take wrote, in the order played: what [undoLastTakeGesture] takes back. */
    internal sealed interface TakeGesture {
        /** A note written; [gone]: the notes it took the place of; [replaced]: those of them there before the take. */
        data class Key(val scene: Int, val id: Int, val note: Note, val gone: List<Note>, val replaced: List<Note>) : TakeGesture
        /** A pad hit at [where]; [old]: the hit there before (null: none); [firstReplace]: it put [old] aside for « Refaire ». */
        data class Pad(val where: Triple<Int, Int, Int>, val old: com.pocketstudio.model.Hit?, val firstReplace: Boolean) : TakeGesture
    }

    internal val takeGestures = ArrayList<TakeGesture>()
    internal val _takeCanUndo = MutableStateFlow(false)
    /** The take recording now has a gesture [undoLastTakeGesture] can take back. */
    val takeCanUndo: StateFlow<Boolean> = _takeCanUndo.asStateFlow()


    // « Garder ce que je viens de jouer »: the keys and pads played lately, recording or not.

    /** The last notes and hits played (a ring made once, see [com.pocketstudio.model.PlayedMemory]). */
    internal val played = com.pocketstudio.model.PlayedMemory()
    internal val _canKeepPlayed = MutableStateFlow(false)
    /** Something was played lately that « Garder ce que je viens de jouer » can keep. */
    val canKeepPlayed: StateFlow<Boolean> = _canKeepPlayed.asStateFlow()
    internal val _canKeepKeys = MutableStateFlow(false)
    /** T17-92: the same for the keys alone (the Clavier's bar), and for the pads alone (Rythme's). */
    val canKeepKeys: StateFlow<Boolean> = _canKeepKeys.asStateFlow()
    internal val _canKeepPads = MutableStateFlow(false)
    val canKeepPads: StateFlow<Boolean> = _canKeepPads.asStateFlow()
    internal val _keptLoop = MutableStateFlow<Pair<Int, Int>?>(null)
    /** T17-94: the loop's bars before and after the last « Garder ce que je viens de jouer », when it grew (null: it did not). */
    val keptLoop: StateFlow<Pair<Int, Int>?> = _keptLoop.asStateFlow()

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
    internal fun wallClock(): Double {
        val now = android.os.SystemClock.uptimeMillis()
        val tempo = project.value.tempoBpm
        if (wallTempo != tempo) {
            if (wallTempo > 0) wallSteps += (now - wallAt) / 1000.0 * wallTempo / 15.0
            wallAt = now
            wallTempo = tempo
        }
        return wallSteps + (now - wallAt) / 1000.0 * tempo / 15.0
    }

    fun keepPlayed() = keepPlayedBody()

    fun keepPlayed(source: com.pocketstudio.app.record.TakeSource?) { keepPlayedBody(source) }

    // --- Sound library: built-in sounds, favourites, random ---------------------------------------

    internal val favoritesFile = com.pocketstudio.model.FavoritesFile(File(app.filesDir, "favorites.json"))
    internal val _favorites = MutableStateFlow(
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

    internal val favoritesWriter = kotlinx.coroutines.sync.Mutex()
    /** The favourites before and just after the last delete (or replacing rename), for "Annuler". */
    internal var favoritesDelete: Pair<Favorites, Favorites>? = null

    fun saveSynthFavorite(name: String? = null) = saveSynthFavoriteBody(name)
    fun savePlaitsFavorite(name: String? = null) = savePlaitsFavoriteBody(name)
    fun saveAcidFavorite(name: String? = null) = saveAcidFavoriteBody(name)

    fun deleteSynthFavorite(i: Int) = deleteSynthFavoriteBody(i)
    fun deletePlaitsFavorite(i: Int) = deletePlaitsFavoriteBody(i)
    fun deleteAcidFavorite(i: Int) = deleteAcidFavoriteBody(i)
    fun undoFavoriteDelete() { undoFavoriteDeleteBody() }

    val canUndoFavoriteDelete get() = favoritesDelete != null

    fun randomSynth() = randomSynthBody()

    fun applyPlaits(patch: PlaitsPatch, name: String? = null) { applyPlaitsBody(patch, name) }

    fun randomPlaits() = randomPlaitsBody()

    fun applyAcidSound(sound: AcidSound) { applyAcidSoundBody(sound) }

    /** New character, same tuning and volume. */
    /** Lot RESTES, R3 (B4): the bench seeds the acid draw so a replay makes the same song; the app keeps its randomness. */
    internal var acidRandomForTest: kotlin.random.Random? = null
    fun randomAcid() = randomAcidBody()

    // --- Acid bass -------------------------------------------------------------------------

    internal val _selectedAcidStep = MutableStateFlow(0)
    val selectedAcidStep: StateFlow<Int> = _selectedAcidStep.asStateFlow()

    fun selectAcidStep(step: Int) { selectAcidStepBody(step) }

    fun setAcidBars(bars: Int) { setAcidBarsBody(bars) }

    fun copyAcidPage(from: Int, to: Int) { copyAcidPageBody(from, to) }

    fun generateAcid() { generateAcidBody() }

    fun editAcidStep(transform: (AcidStep) -> AcidStep) { editAcidStepBody(transform) }

    fun toggleAcidLock() { toggleAcidLockBody() }

    fun setAcidSound(index: Int, value: Float) { setAcidSoundBody(index, value) }

    fun holdAcidKnob(index: Int, held: Boolean) { holdAcidKnobBody(index, held) }

    fun holdSetting(target: AutoTarget, held: Boolean) { holdSettingBody(target, held) }

    /** The settings a finger holds now (touch take-over). */
    internal val heldSettings = HashSet<AutoTarget>()
    internal val heldSettingsForTests: Set<AutoTarget> get() = heldSettings

    fun shiftAcidRoot(semitones: Int) { shiftAcidRootBody(semitones) }

    fun setAcidDensity(density: Float) { setAcidDensityBody(density) }

    fun togglePlay() { togglePlayBody() }

    /** ▶ pressed while the remix's song was still loading: the playback starts once it is in the engine. */
    internal var playWhenStemsReady = false

    fun togglePart() { togglePartBody() }

    /** Set by [togglePart] for the start it asks: only « ▶ cette partie » plays a long part's whole song row (CS-9). */
    internal var partPlayAsked = false

    fun toggleWholeSong() { toggleWholeSongBody() }

    internal var aloneEndWatch: kotlinx.coroutines.Job? = null

    /** Tests: the count-in (bars) the last start played, engine or not. */
    internal var countInForTest: Int = -1

    fun midiStart(fromTop: Boolean) { midiStartBody(fromTop) }

    fun stop() { stopBody() }

    // --- « Écouter seul » (bug report, APK 224): one sound alone, in a loop ------------------------

    internal val _alone = MutableStateFlow<AloneListen?>(null)
    /** What is heard alone in a loop (null: nothing). Never in the project: no undo step, nothing saved. */
    val alone: StateFlow<AloneListen?> = _alone.asStateFlow()

    /** Screens that keep [alone] going ([holdAlone]); none left: it stops after [ALONE_GRACE_MS]. */
    internal var aloneHolds = 0
    internal var aloneCheck: kotlinx.coroutines.Job? = null

    fun toggleAlone(target: AloneTarget, from: String = "") { toggleAloneBody(target, from) }

    fun stopAlone() { stopAloneBody() }

    fun holdAlone(): () -> Unit = holdAloneBody()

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

    fun toggleMetronome() { toggleMetronomeBody() }

    fun toggleCountIn() { toggleCountInBody() }

    fun hitPad(lane: Int) { hitPadBody(lane) }

    fun setDrumBars(bars: Int) { setDrumBarsBody(bars) }

    fun toggleStep(step: Int) { toggleStepBody(step) }

    fun cycleVelocity(step: Int) { cycleVelocityBody(step) }

    fun setPadPan(pan: Float) = setPadPanBody(pan)

    fun padPanDone() = padPanDoneBody()

    fun selectPad(lane: Int) { selectPadBody(lane) }

    fun setPadVolume(lane: Int, volume: Float) { setPadVolumeBody(lane, volume) }

    fun setPadPanOf(lane: Int, pan: Float) { setPadPanOfBody(lane, pan) }

    /** Pad and pan when its pan gesture started: one journal line per gesture, from what to what. */
    internal var padPanFrom: Pair<Int, Float>? = null

    fun padPanDoneOf(lane: Int) { padPanDoneOfBody(lane) }

    fun togglePadMute(lane: Int) { togglePadMuteBody(lane) }

    fun removeSampleOf(lane: Int) { removeSampleOfBody(lane) }

    fun addPadLayer(lane: Int, pcm: Pcm, name: String): Boolean = addPadLayerBody(lane, pcm, name)

    fun removePadLayer(lane: Int, index: Int) { removePadLayerBody(lane, index) }

    fun setPadLayerFrom(lane: Int, index: Int, from: Int) { setPadLayerFromBody(lane, index, from) }

    fun setHitPan(step: Int, pan: Float) = setHitPanBody(step, pan)

    fun setHitVelocity(step: Int, velocity: Float) { setHitVelocityBody(step, velocity) }

    fun setHitOffset(step: Int, ms: Float) { setHitOffsetBody(step, ms) }

    fun setHitPitch(step: Int, pitch: Int) = setHitPitchBody(step, pitch)

    fun clearPad() { clearPadBody() }

    fun nudgeTempo(delta: Int) { nudgeTempoBody(delta) }

    fun setTempo(bpm: Double) { setTempoBody(bpm) }

    fun followClockTempo(bpm: Double) { followClockTempoBody(bpm) }

    fun tapTempo() { tapTempoBody() }

    /** The undo depth right after the tempo sheet's first change (-1: none yet): its next changes join that step. */
    internal var tempoSheetDepth = -1

    fun beginTempoSheet() { beginTempoSheetBody() }

    fun setSheetTempo(bpm: Double) { setSheetTempoBody(bpm) }

    fun tapSheetTempo() { tapSheetTempoBody() }

    fun setSwing(swing: Double) { setSwingBody(swing) }

    internal val _cutsBack = MutableStateFlow(0)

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
    internal val takeSteps = HashSet<Int>()
    private val redoTakes = ArrayDeque<Boolean>()

    /** The session's undo; whether the step was a take goes to its redo step ([redoTakes]' last). */
    internal fun stepBack(): Any? {
        if (!session.canUndo.value) return session.undo()
        if (!session.canRedo.value) redoTakes.clear()  // an edit since dropped the redo steps
        redoTakes.addLast(takeSteps.remove(session.undoDepth))
        return stepping { session.undo() }
    }

    private fun stepping(step: () -> Any?): Any? {
        curveMemory.stepping = true
        return try { step().also { followTake(project.value, back = true) } } finally { curveMemory.stepping = false }
    }

    private fun stepForward(): Any? {
        val take = session.canRedo.value && redoTakes.removeLastOrNull() == true
        val tag = stepping { session.redo() }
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
        val fresh = e.files.isNotEmpty() && !e.staleFor(before) && e.files.none { it.extension == "mid" }  // a MIDI file aims at no loudness (C18-rythme-321)
        val choice = com.pocketstudio.model.LoudnessTargets.choiceOf(before.mixer)
        val sameTarget = choice == e.targetChoice &&
            (choice != com.pocketstudio.model.TargetChoice.FREE || before.mixer.pro?.targetLufs?.toDouble() == e.targetLufs)
        val exported = before.mixer.takeIf { fresh && sameTarget }
        // A scene move undone: the scene playing goes on from its old place (not the one now there).
        // S-61-3: a knob's move and the curve it drew are one gesture: one touch takes them back.
        val gesture = curveMemory.endedAt(before, session.undoDepth)
        var tag = stepBack()
        if (gesture != null) while (session.undoDepth > gesture.depth && session.canUndo.value && !curveMemory.same(gesture.before, project.value)) tag = stepBack()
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
        back?.let(this::followSceneMove)
        forgetGoneTracks(before)
        keepListenChoice()
        keepLiveSettings(before)
        // The scenes alone moved: the song's parts name them anew, and stay where they are.
        followPlaybackAfterHistory(if (back != null) heard?.let(back) else heard, if (back != null) null else before)
        warnLongFxOverLimit(before)
        chooseTrackBack(before)
        loadTrackFonts()
        reloadMissingSamples()
        followCutsBack(before)
        followPadsWriting()
        // C18-live-06: the take undone, its « Morceau écrit » line goes with it.
        if (performanceDoneId.isNotEmpty() && before.liveTake == performanceDoneId && project.value.liveTake != performanceDoneId) dismissPerformance()
        dropMelodyNotice()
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
        val gesture = curveMemory.startedAt(before, session.undoDepth)  // S-61-3: and one brings it again
        var tag = stepForward()
        if (gesture != null) while (session.undoDepth < gesture.depthAfter && session.canRedo.value && !curveMemory.same(gesture.after, project.value)) tag = stepForward()
        val forward = when (val t = tag) {
            is SceneMove -> t::forward
            is EmptySceneGone -> t::forward
            else -> null
        }
        forward?.let(this::followSceneMove)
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

    fun flush() { flushBody() }

    suspend fun flushNow() = flushNowBody()

    fun renameProject(name: String) { renameProjectBody(name) }

    fun renameForShare(name: String) { renameForShareBody(name) }

    internal class Renamed(val key: String, val old: String, val name: String, val step: Any?, val at: Long)
    internal var renamed: Renamed? = null
    internal var renames = 0
    /** What the share going on gives back when it is cancelled (V2-041, V2-129). */
    internal val shareKept = ShareKept()

    /** The studio voices last sent to the live engine (null: unknown, everything is sent). */
    internal var pushedVoices: Map<Int, PadVoice>? = null

    fun fillPad(every: Int) { fillPadBody(every) }

    fun rotatePad(by: Int) { rotatePadBody(by) }

    fun cycleRoll(step: Int) { cycleRollBody(step) }

    internal var paintBefore: Project? = null
    internal var paintDepth = 0

    fun paintStep(step: Int, on: Boolean) { paintStepBody(step, on) }

    fun paintEnd() { paintEndBody() }

    fun setRoll(step: Int, repeats: Int, ramp: Int) { setRollBody(step, repeats, ramp) }

    fun hitStepOf(step: Int): Int = hitStepOfBody(step)

    fun setSpread(step: Int, hits: Int, span: Int, ramp: Int) { setSpreadBody(step, hits, span, ramp) }

    fun burstAt(step: Int, ramp: Int) { burstAtBody(step, ramp) }

    fun toggleHit(lane: Int, step: Int) { toggleHitBody(lane, step) }

    fun setPadLength(length: Int) { setPadLengthBody(length) }

    fun setHitChance(step: Int, chance: Int) { setHitChanceBody(step, chance) }

    fun rerollChances() { rerollChancesBody() }

    // --- Phase 37: « Écrire comme un pro » ------------------------------------------------------

    /**
     * « Accords du morceau » being listened to before « Appliquer »: the chords tried (scene index to
     * one chord a bar), the follow choices made meanwhile, and the progression picked (if any).
     */
    data class ChordTry(val chords: Map<Int, List<Int>>, val follows: Map<Int, Boolean> = emptyMap(), val progression: Progression? = null)

    internal val _chordTry = MutableStateFlow<ChordTry?>(null)
    /** The chords being tried (heard, not yet applied), null: none. */
    val chordTry: StateFlow<ChordTry?> = _chordTry.asStateFlow()
    /** The project before the chords tried, and the undo depth then (« Appliquer » makes one step of it). */
    internal var chordBefore: Project? = null
    internal var chordDepth = 0
    /** The project as the last try left it, and the one it was made from: [withoutTriedChords] tells the tried notes by them. */
    internal var chordCandidate: Project? = null
    internal var chordFrom: Project? = null
    /** The redo steps left were there before the first try: they hold no tried chord. */
    internal var chordRedoOld = false
    /** The last answer of [withoutTriedChords] ([chordBase] is read at every drawing of the sheet). */
    internal var chordsTakenBack: Pair<Project, Project>? = null

    /** The project the chords are tried on: the current one, without the chords being tried. */
    val chordBase: Project get() = if (chordBefore == null) project.value else withoutTriedChords(project.value)

    fun tryProgression(progression: Progression) { tryProgressionBody(progression) }

    fun tryChord(scene: Int, bar: Int, degree: Int) { tryChordBody(scene, bar, degree) }

    fun setFollowsChords(id: Int, on: Boolean) { setFollowsChordsBody(id, on) }

    fun applyChords() { applyChordsBody() }

    fun cancelChords() { cancelChordsBody() }

    internal val _noteClipboard = MutableStateFlow<com.pocketstudio.model.NoteClipboard?>(null)
    /** Notes copied in a piano roll: kept here, so they paste into any track and any part. */
    val noteClipboard: StateFlow<com.pocketstudio.model.NoteClipboard?> = _noteClipboard.asStateFlow()

    fun copyNotes(board: com.pocketstudio.model.NoteClipboard) { copyNotesBody(board) }

    internal val _freezing = MutableStateFlow<Int?>(null)
    /** The instrument track being frozen (rendered), null: none. */
    val freezing: StateFlow<Int?> = _freezing.asStateFlow()

    fun freezeTrack(id: Int) { freezeTrackBody(id) }

    fun unfreezeTrack(id: Int) { unfreezeTrackBody(id) }

    internal val _automateTarget = MutableStateFlow<AutoTarget?>(null)
    /**
     * The control whose lane « Automatiser » opened from a knob (shown over the screen), null: none.
     * Its target, not its index: an undo or a lane removed meanwhile never shows another lane.
     */
    val automateTarget: StateFlow<AutoTarget?> = _automateTarget.asStateFlow()

    fun automateKnob(target: AutoTarget) { automateKnobBody(target) }

    fun closeAutomateLane() { closeAutomateLaneBody() }

    fun setLaneResolution(index: Int, perBeat: Boolean) { setLaneResolutionBody(index, perBeat) }

    // --- Export ----------------------------------------------------------------------------

    /**
     * Lot 6, U5: the Mode simple's « Partager » keeps its format (M4A / WAV) in [com.pocketstudio.app.export.SharePrefs];
     * once one was chosen there, the Mix (Pro) starts from it and follows each new choice (its own FLAC stays until then).
     */
    internal val sharePrefs = app.getSharedPreferences(com.pocketstudio.app.export.SharePrefs.PREFS, android.content.Context.MODE_PRIVATE)

    private val sharedFormatListener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if (key == SHARE_FORMAT_KEY) sharedFormat()?.let { f -> _export.value = _export.value.copy(format = f) }
    }

    internal val _export = MutableStateFlow(ExportUi().let { e -> sharedFormat()?.let { e.copy(format = it) } ?: e })

    init {
        sharePrefs.registerOnSharedPreferenceChangeListener(sharedFormatListener)
    }
    /** The export settings, « La scène » as long as the current scene unless a length was picked. */
    val export: StateFlow<ExportUi> = combine(_export, project, remixSeconds, exportPartTick) { e, p, _, _ ->
        withExportPart(e, p).forProject(sceneBars(p), p.song.isNotEmpty(), exportEnd(p))
            .copy(parts = p.song.size, partNames = com.pocketstudio.app.export.video.videoPartLabels(p), songBars = (p.song.sumOf { p.partSteps(it).toLong() } / p.stepsPerBar.coerceAtLeast(1)).toInt())
    }
        .stateIn(viewModelScope, SharingStarted.Eagerly, ExportUi().forProject(sceneBars(project.value), project.value.song.isNotEmpty()))
    internal var running: OfflineExport? = null

    fun setExportBars(bars: Int) { setExportBarsBody(bars) }

    fun setExportWhat(what: ExportWhat) { setExportWhatBody(what) }

    fun setExportFormat(format: ExportFormat) { setExportFormatBody(format) }

    fun setExportFade(fade: ExportFade) { setExportFadeBody(fade) }

    fun setExportNoLimiter(on: Boolean) { setExportNoLimiterBody(on) }

    fun setExportCdRate(on: Boolean) { setExportCdRateBody(on) }

    fun setExportBits16(on: Boolean) { setExportBits16Body(on) }

    fun setLoudnessTarget(target: com.pocketstudio.model.LoudnessTarget) { setLoudnessTargetBody(target) }

    fun chooseLoudnessTarget(choice: com.pocketstudio.model.TargetChoice, freeLufs: Float? = null) { chooseLoudnessTargetBody(choice, freeLufs) }

    /**
     * Lot RESTES, R2 (S-g21): the style of the course being played (null: no course). A tutorial's project
     * keeps no style of its own, yet its target, its badge and its export aim at the course's.
     */
    @Volatile internal var courseStyle: String? = null

    /** The course style the loudness target follows (the share sheet says its target). */
    val courseStyleNow: String? get() = courseStyle

    /** The course style the loudness target follows (tests; the share sheet moves to [courseStyleNow]). */
    internal val courseStyleForTest: String? get() = courseStyle

    internal fun targetLufsOf(p: Project): Float? = targetLufsOfBody(p)

    fun setCourseStyle(style: String?) { setCourseStyleBody(style) }

    // --- Lot E, « Master pro » ------------------------------------------------------------------
    /** The pro master's settings, the « A/B » state and the reference song. */
    private val masterProMade = lazy {
        com.pocketstudio.app.mixer.MasterProController(
            viewModelScope, getApplication(), project,
            edit = { label, f -> session.edit(label) { p -> p.copy(mixer = p.mixer.copy(pro = f(p.mixer.pro ?: com.pocketstudio.model.MasterPro()).takeUnless { it.isDefault })) } },
            sync = this::sendLoudnessTarget,
            setInsertType = ::setInsertType,
            setMonoBass = { hz -> session.edit("mix-mono-bass") { p -> p.copy(mixer = p.mixer.copy(monoBassHz = hz)) }; if (NativeEngine.isAvailable) NativeEngine.setMonoBass(hz) },
            projectId = { projectId },
            asOneStep = { work -> endTutoDemoShown(); val before = project.value; val depth = session.undoDepth; work(); session.commitQuietEdits(before, depth) },
        )
    }
    val masterPro: com.pocketstudio.app.mixer.MasterProController by masterProMade

    /** Lot E: what the mixer's « Avancé » panels act through (MixerActions.pro). */
    val masterProActions: com.pocketstudio.app.mixer.MasterProActions by lazy {
        com.pocketstudio.app.mixer.MasterProActions(masterPro, masterPro.live, ::setExportOptions)
    }

    fun setExportOptions(options: com.pocketstudio.app.export.ExportOptions) { setExportOptionsBody(options) }

    fun setStemsWithMaster(on: Boolean) { setStemsWithMasterBody(on) }

    fun setMasterDb(db: Float) { setMasterDbBody(db) }

    fun shareReady(files: List<File>, from: String) { shareReadyBody(files, from) }

    /** Files of a finished « Partager mon morceau », for the share sheet (the screen opens it). */
    internal val _shareRequests = kotlinx.coroutines.channels.Channel<List<File>>(kotlinx.coroutines.channels.Channel.CONFLATED)
    val shareRequests: kotlinx.coroutines.flow.Flow<List<File>> = _shareRequests.receiveAsFlow()

    fun shareSong(format: ExportFormat = ExportFormat.M4a, title: String? = null) { shareSongBody(format, title) }

    /** « Partager mon morceau » waiting for a take being written (one at a time, see [shareSong]). */
    internal var shareWaiting = false

    fun dismissShare() { dismissShareBody() }

    /** Lot E: a stem rendered, waiting for the others' length before it is packed. */
    internal class HeldStem(val index: Int, val wav: File)

    internal suspend fun renderSongForBench(job: OfflineExport, file: File): ExportResult = renderSongForBenchBody(job, file)

    @androidx.annotation.VisibleForTesting
    internal suspend fun awaitSoundsLoadedForTest() = awaitSoundsLoadedForTestBody()

    internal fun liveSoundKeyOf(p: Project): Int = liveSoundKeyOfBody(p)

    @androidx.annotation.VisibleForTesting
    internal suspend fun awaitLiveDriveForTest() { awaitLiveDriveForTestBody() }

    @androidx.annotation.VisibleForTesting
    internal fun holdMultiLoading(pack: String?) { holdMultiLoadingBody(pack) }

    /** The « vidéo 9:16 » is being made ([com.pocketstudio.app.export.video.VideoExportViewModel]): no export meanwhile. */
    @Volatile internal var videoBusy = false

    /** An export is being made (the card's, « Partager », the video, the pads' files): one private render at a time. */
    val exportBusy: Boolean get() = running != null || exportJobLive || videoBusy || padLive.perf.busy

    internal suspend fun renderForVideo(job: OfflineExport, file: File, frames: Long, onRenderStart: () -> Unit = {}): ExportResult = renderForVideoBody(job, file, frames, onRenderStart)

    fun exportWav() { exportWavBody() }

    internal fun nextExportSpan(): ExportSpan = nextExportSpanBody()

    fun exportMidi() { exportMidiBody() }

    fun importMidi(uri: Uri) { importMidiBody(uri) }

    internal var exportJob: kotlinx.coroutines.Job? = null

    /**
     * An export job not over yet, a cancelled one still unwinding included (its render may still
     * be running and copying banks on its worker). A completed job left in the field (an export
     * that ended without suspending, so its `finally` ran before the assignment) counts as free.
     * Not `isActive`: that is false as soon as « Annuler » is touched, before the render stops.
     */
    internal val exportJobLive: Boolean get() = exportJob?.isCompleted == false
    @Volatile internal var exportCancelled = false

    fun cancelExport() { cancelExportBody() }

    override fun onCleared() {
        if (com.pocketstudio.app.mixer.SongCurves.song === project) com.pocketstudio.app.mixer.SongCurves.song = null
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
        internal const val NAME_MAX = 40
        internal const val GIVEN_MAX = 300
        internal const val GIVEN_NAMES = "names"
        /** [com.pocketstudio.app.export.SharePrefs]' key for the format chosen in « Partager » (its only one). */
        internal const val SHARE_FORMAT_KEY = "format"

        /** Tour 11 (B a): the bar's share for the renders of separate tracks packed afterwards (FLAC, M4A). */
        internal const val PACKED_STEMS_RENDER_SHARE = 0.85f
        /** A microphone sample louder than this is the take's first sound (step 7b, an audio cell's bar line). */
        internal const val MIC_ONSET = 0.02f
        /** [beforePress]'s key for a row or « ■ Tout » (a column's key is never empty). */
        internal const val ROW_PRESS = ""
        const val PROJECT_ID = "projet-1"
        /** The tutorial's examples last at least this many bars (a one-bar loop goes round). */
        const val EXAMPLE_MIN_BARS = 4
        const val BUSY_TRACK_SOUND = "Préparation du son…"
        /** How early (sixteenths) a note played ahead of the first step still lands on it. */
        internal const val EARLY_STEPS = 1.0
        /** A key pressed up to this much before a Live take's first step starts with the take (it rounds there). */
        internal const val LIVE_EARLY_STEPS = 0.5

        /** The longest export whose M4A is decoded again to check its peak (an hour). */
        internal const val MAX_CHECK_SECONDS = 3600.0

        /** Below this a rendered pad is silence (about -80 dBFS): no pad for it. */
        internal const val SILENT = 1e-4f
        /** The beat tracker's share of agreeing beats under which a sound is taken as having no tempo. */
        internal const val MIN_TEMPO_CONFIDENCE = 0.3f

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
        internal val AUDIO_EXTENSIONS = setOf("wav", "mp3", "flac", "m4a", "aac", "ogg", "opus", "aif", "aiff")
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
        internal const val VOICE_STEM = 3
        internal const val DRUMS_STEM = 0
        internal const val BASS_STEM = 1
        internal const val VOICE_LABEL = "Voix"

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
        internal fun stageName(label: String): String = when (label) {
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
        internal const val OVERVIEW_BUCKETS = 400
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
    // C18-rythme-305: the app's own names first, as the tracks save them, with or without their number.
    val french = com.pocketstudio.model.DefaultNames.french(name.trim().replace(Regex(""" \d+$"""), "")) ?: com.pocketstudio.model.i18n.I18n.frenchOf(name.trim())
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
 * (V2-021: everything that changed, tempo and structure first; « la dernière action » when none is named).
 */
internal fun undoneWhat(before: Project, after: Project): String {
    // T17-131: a line's or a track's notes without its sound, or a sound changed was said « les notes ».
    fun line(a: com.pocketstudio.model.AcidPattern) = a.copy(sound = com.pocketstudio.model.AcidSound())
    // What each part plays, the one shown included: its name, or another part shown in between, is not an edit.
    fun parts(p: Project) = p.allScenes.indices.map { i ->
        val s = if (i == p.scene) p.currentSceneContent() else p.allScenes[i]
        s.copy(name = "", label = "", chordStarts = emptyMap(), ownHits = emptyMap(), trackNotes = s.trackNotes.filterValues { it.notes.isNotEmpty() })
    }
    val was = parts(before)
    val now = parts(after)
    val moved = was != now && was.size == now.size && was.groupingBy { it }.eachCount() == now.groupingBy { it }.eachCount()
    // Parts moved, copied or taken away are the structure alone: nothing in them was edited.
    fun edited(what: (com.pocketstudio.model.Scene) -> Any?): Boolean {
        val a = was.map(what)
        val b = now.map(what)
        return when {
            moved -> false
            a.size == b.size -> a != b
            else -> { val more = if (a.size > b.size) a else b; (if (a.size > b.size) b else a).any { it !in more } }
        }
    }
    val had = before.tracks.associateBy { it.id }
    val has = after.tracks.associateBy { it.id }
    fun sound(t: com.pocketstudio.model.InstrumentTrack) = listOf(t.engine, t.synth, t.plaits, t.instrument, t.sampled, t.multi, t.voice808, t.layers)
    fun first(p: Project) = listOf(p.synth, p.plaits, p.sampled)
    val sounds = had.keys.filter { id -> has[id]?.let { sound(it) != sound(had.getValue(id)) } == true }
    val firstSound = first(before) != first(after)
    val acidSound = edited { it.acid.sound }
    val audio = (before.audioTracks + after.audioTracks).map { it.id }.distinct()
        .filter { id -> before.audioTracks.firstOrNull { it.id == id } != after.audioTracks.firstOrNull { it.id == id } }
    // A sound chosen, a track added or a first take may set its strip too: that strip is not a mix of its own.
    val strips = (sounds + (had.keys + has.keys).filter { (it in had) != (it in has) }).map { com.pocketstudio.model.InstrumentTrack.mixerChannel(it) } +
        audio.map { com.pocketstudio.model.AudioTrack.mixerChannel(it) } +
        listOfNotNull(com.pocketstudio.model.InstrumentTrack.mixerChannel(0).takeIf { firstSound }, com.pocketstudio.model.AutoTarget.ACID_CHANNEL.takeIf { acidSound })
    fun mix(p: Project) = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c -> if (i in strips) com.pocketstudio.model.Channel() else c })
    val all = listOfNotNull(
        tr("le nom du morceau").takeIf { before.name != after.name },
        tr("le tempo").takeIf { before.tempoBpm != after.tempoBpm },
        tr("le swing").takeIf { before.swing != after.swing },
        tr("la mesure").takeIf { before.beatsPerBar != after.beatsPerBar },
        tr("les accords").takeIf { before.harmony != after.harmony || edited { it.chords } },
        tr("la structure du morceau").takeIf { before.song != after.song || was.size != now.size || moved },
        tr("la batterie").takeIf { edited { it.drums } },
        tr("les pistes audio").takeIf { before.audioTracks != after.audioTracks },
        tr("les notes").takeIf { had.keys != has.keys || edited { listOf(line(it.acid), it.synthNotes, it.trackNotes) } },
        // The sound before the mix: a sound chosen may set its strip too.
        tr("le son").takeIf { acidSound || firstSound || sounds.isNotEmpty() },
        tr("le mixage").takeIf { mix(before) != mix(after) },
        // A part copied, moved or taken away takes its curves along: that is the structure alone.
        tr("l'automation").takeIf { !moved && was.size == now.size && before.automation != after.automation },
    )
    // V2-247: one thing changed: the word for it alone (the strips' volumes, the sounds' layers, the drums' steps).
    val precise = when (all.singleOrNull()) {
        tr("la batterie") -> tr("le rythme").takeIf {
            !edited { it.drums.copy(steps = 0, metreBefore = null, lanes = it.drums.lanes.map { l -> l.copy(hits = emptyMap(), length = 0) }) }
        }
        tr("le son") -> tr("les couches").takeIf {
            !acidSound && !firstSound && sounds.all { id -> sound(had.getValue(id).copy(layers = emptyList())) == sound(has.getValue(id).copy(layers = emptyList())) }
        }
        tr("le mixage") -> tr("le volume").takeIf {
            fun level(p: Project) = mix(p).let { m -> m.copy(channels = m.channels.map { c -> c.copy(volume = 0f) }) }
            level(before) == level(after)
        }
        else -> null
    }
    if (precise != null) return precise
    return if (all.isEmpty()) tr("la dernière action") else all.joinToString(com.pocketstudio.model.i18n.listComma())
}

/**
 * The microphone of an audio cell of the Live (mono, 48 kHz float): it listens until [stop], however long
 * (C18-remix-130), and keeps the last [keepSeconds] as they are, no silence cut, so the take stays on the beat.
 */
internal class CellMicrophone(private val keepSeconds: Int) {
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
