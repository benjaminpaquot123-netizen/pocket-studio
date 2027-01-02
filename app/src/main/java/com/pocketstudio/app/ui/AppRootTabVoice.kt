package com.pocketstudio.app.ui

import android.Manifest
import android.content.pm.PackageManager
import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pocketstudio.app.Metrics
import com.pocketstudio.app.audiotracks.AudioTracksActions
import com.pocketstudio.app.audiotracks.AudioTracksScreen
import com.pocketstudio.app.audiotracks.AudioTracksUi
import com.pocketstudio.app.rhythm.SampleTask
import com.pocketstudio.app.rhythm.redoBarsOfTake
import com.pocketstudio.app.rhythm.refusedPassage
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.sceneTitle
import com.pocketstudio.model.songBars
import com.pocketstudio.model.songStepOf
import com.pocketstudio.model.startBarsHeard
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

// The tab Audio, « Ma voix »: the audio tracks. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun ColumnScope.VoicePage(shell: Shell) {
    val context = shell.context
    val rhythmVm = shell.rhythmVm
    val simple = shell.simple
    val asks = shell.asks
    var fxChannel by shell.fxChannelState
    val settings by shell.settingsState
    var audioShown by shell.audioShownState
    var audioRecordTrack by shell.audioRecordTrackState
    var audioPunch by shell.audioPunchState
    var audioImportTrack by shell.audioImportTrackState
    val audioMicPermission = shell.audioMicPermission
    val pickTrackAudio = shell.pickTrackAudio
    val startMicTake = shell.startMicTake
    // --- as it was in AppRoot()
    val project by rhythmVm.project.collectAsStateWithLifecycle()
    val recording by rhythmVm.audioRecording.collectAsStateWithLifecycle()
    val info by rhythmVm.sampleInfo.collectAsStateWithLifecycle()
    val task by rhythmVm.sampleTask.collectAsStateWithLifecycle()
    val roundTripMs by Metrics.roundTripMs.collectAsStateWithLifecycle()
    val listening by com.pocketstudio.app.audio.Headphones.state.collectAsStateWithLifecycle()
    val recordTarget by rhythmVm.recordTarget.collectAsStateWithLifecycle()
    val takeSaving by rhythmVm.takeSaving.collectAsStateWithLifecycle()
    val takesAlone by rhythmVm.alone.collectAsStateWithLifecycle()
    val tracks: @Composable (Modifier, (@Composable ColumnScope.() -> Unit)?) -> Unit = { partModifier, head ->
                                    AudioTracksScreen(
        AudioTracksUi(
            project.audioTracks, recording, info,
            task = when (val t = task) {
                is SampleTask.Busy -> t.message
                is SampleTask.Failed -> t.message
                else -> null
            },
            latencyMeasured = roundTripMs != null,
            stepsPerBar = project.stepsPerBar,
            listening = listening,
            target = recordTarget,
            sceneTitle = project.sceneTitle(project.scene),
            songParts = project.song.map { project.sceneTitle(it.scene) },
            songBars = project.songBars,
            tempoBpm = project.tempoBpm,
            saving = takeSaving,
            scene = project.scene,
            sceneTitles = project.allScenes.indices.map { project.sceneTitle(it) },
            partStarts = project.song.indices.map { project.songStepOf(it) },
            startBars = { project.startBarsHeard(it) },
            monitor = settings.monitorVoice,
            aloneTrack = project.audioTracks.firstOrNull { t ->
                takesAlone?.target == com.pocketstudio.app.rhythm.AloneTarget.ofSongKey(com.pocketstudio.model.SongPart.audio(t.id))
            }?.id,
            shownTrack = audioShown,
        ),
        AudioTracksActions(
            trackShown = { audioShown = null },
            add = rhythmVm::addAudioTrack,
            recordNew = startMicTake,
            effects = { id -> fxChannel = com.pocketstudio.model.AudioTrack.mixerChannel(id) },
            remove = { askRemoveAudioTrack(asks, rhythmVm, it) },
            rename = rhythmVm::renameAudioTrack,
            setColor = rhythmVm::setAudioTrackColor,
            record = { id ->
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                    rhythmVm.recordAudio(id)
                } else {
                    audioRecordTrack = id
                    audioPunch = null
                    audioMicPermission.launch(Manifest.permission.RECORD_AUDIO)
                }
            },
            stop = rhythmVm::stopAudioRecording,
            cancel = rhythmVm::cancelAudioRecording,
            import = { id -> audioImportTrack = id; pickTrackAudio.launch(arrayOf("audio/*")) },
            setStart = rhythmVm::setAudioStart,
            setLoopBars = rhythmVm::setAudioLoopBars,
            setGain = rhythmVm::setAudioGain,
            setFadeIn = rhythmVm::setAudioFadeIn,
            setFadeOut = rhythmVm::setAudioFadeOut,
            normalize = rhythmVm::normalizeAudio,
            keepInLibrary = { rhythmVm.keepAudioClipInLibrary(it) },
            reverse = rhythmVm::reverseAudio,
            trim = rhythmVm::trimAudio,
            clear = rhythmVm::clearAudioClip,
            setTarget = rhythmVm::setRecordTarget,
            setOnce = rhythmVm::setAudioOnce,
            setSong = rhythmVm::setAudioSong,
            setOffset = rhythmVm::setAudioOffset,
            setScene = rhythmVm::setAudioScene,
            playFrom = rhythmVm::playFromTake,
            restorePrevious = rhythmVm::restorePreviousTake,
            chooseTake = rhythmVm::chooseTake,
            forgetTake = rhythmVm::forgetTake,
            realign = rhythmVm::realignTake,
            punch = { id, from, to ->
                if (rhythmVm.refusedPassage(id)) { /* said on screen */ } else if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                    rhythmVm.redoBarsOfTake(id, from, to)
                } else {
                    audioPunch = "$id,$from,$to"
                    audioMicPermission.launch(Manifest.permission.RECORD_AUDIO)
                }
            },
            setMonitor = { on -> com.pocketstudio.app.settings.SettingsStore.update(context) { it.copy(monitorVoice = on) } },
            listenAlone = rhythmVm::listenToTakesAlone,
            holdAlone = rhythmVm::holdAlone,
        ),
        modifier = partModifier,
        head = head,
    )
    }
    if (!voicePageScrollsWhole()) WithPartHeader(rhythmVm, simple, keepsNotePlace = true) { partModifier ->
        if (!simple) VoiceDotLine()
        tracks(partModifier, null)
    } else Box(Modifier.fillMaxSize()) {
        com.pocketstudio.app.sounds.PresetStars {
            tracks(Modifier) {
                if (simple) SimpleAudioHead(shell, inPage = true)
                PartHeaderLine(rhythmVm, simple, keepsNotePlace = true, waitingApart = true)
                if (!simple) VoiceDotLine()
            }
        }
        PartWaitingNote(rhythmVm, Modifier.align(Alignment.TopStart))
    }
}

/**
 * Lot REP-PAGE-AUDIO: upright, above 130 % of letters (the phone's times the app's), what stands over the tracks took the
 * whole page and no « Enregistrer » could be reached: there it scrolls away with them. With the interface at 130 % too,
 * whatever the letters: a message over the page left no room. And above 130 % of the phone's letters alone, in a small
 * interface: [PartHeaderLine] keeps no place for a note there, so the part that waits must not push the page.
 */
@Composable
internal fun voicePageScrollsWhole(): Boolean =
    LocalConfiguration.current.orientation != Configuration.ORIENTATION_LANDSCAPE &&
        com.pocketstudio.ui.LocalUiScale.current.let { it > 1.25f || LocalDensity.current.fontScale.let { font -> font > 1.3f || font * it > 1.31f } }
