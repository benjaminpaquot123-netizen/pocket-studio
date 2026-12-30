package com.pocketstudio.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import com.pocketstudio.model.track

// What the Timeline opens. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun TimelineToClip(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    val tab by shell.tabState
    val trail = shell.trail
    var audioPage by shell.audioPageState
    var audioShown by shell.audioShownState
    val go = shell.go
    var showTimeline by shell.showTimelineState
    val here = shell.here
    val openRemix = shell.openRemix
    var notesRequest by shell.notesRequestState
    // --- as it was in AppRoot()
    // The timeline (in Structure or on the whole screen): two touches on a clip open its editor on
    // that part (the track's scene there, in Sons); a curve opens in Mix.
    val openFromTimeline: (Int, String) -> Unit = { i, key ->
        val part = rhythmVm.project.value.song.getOrNull(i)
        if (part != null) {
            // The track's scene in that part, in its own editor.
            rhythmVm.showSceneToEdit(part.sceneFor(key))
            val from = here()
            showTimeline = false
            when {
                key == com.pocketstudio.model.SongPart.DRUMS -> go(AppTab.Rythme)
                key == com.pocketstudio.model.SongPart.ACID -> go(AppTab.Acide)
                key.startsWith("inst:") -> {
                    key.removePrefix("inst:").toIntOrNull()?.let(rhythmVm::selectTrack)
                    notesRequest++
                    trail.notesOfBlock = true
                    go(AppTab.Synthe)
                }
                key.startsWith("audio:") -> { audioShown = key.removePrefix("audio:").toIntOrNull(); go(AppTab.Audio); audioPage = 0 }
                // Step 5a: the song and its stems open on its card (Sons › Chanson).
                key == com.pocketstudio.model.SongPart.REMIX || com.pocketstudio.model.Remix.stemOfKey(key) != null -> openRemix()
            }
            if (tab != from.tab) trail.leave(from, tab)  // T17-09: Retour gives the timeline back
        }
    }
    shell.openFromTimeline = openFromTimeline
}

@Composable
@NonRestartableComposable
internal fun TimelineToLane(shell: Shell) {
    var mixerFocus by shell.mixerFocusState
    val trail = shell.trail
    val go = shell.go
    var showTimeline by shell.showTimelineState
    val here = shell.here
    // --- as it was in AppRoot()
    val openLaneFromTimeline: (Int) -> Unit = { lane ->
        trail.leave(here(), AppTab.Mixeur)
        showTimeline = false
        go(AppTab.Mixeur)
        mixerFocus = com.pocketstudio.app.mixer.Where.Lane(lane)
    }
    shell.openLaneFromTimeline = openLaneFromTimeline
}
