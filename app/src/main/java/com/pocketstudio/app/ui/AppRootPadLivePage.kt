package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import com.pocketstudio.app.padlive.LocalChallengeTempo
import com.pocketstudio.app.padlive.LocalPadSoundChoice
import kotlinx.coroutines.launch

// Pad Live over the studio. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun BoxScope.PadLivePage(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    val libraryVm = shell.libraryVm
    var showProjects by shell.showProjectsState
    val openScope = shell.openScope
    val trail = shell.trail
    val stopAndSave = shell.stopAndSave
    val goHome = shell.goHome
    var livePick by shell.livePickState
    val showLibrary by shell.showLibraryState
    val libraryPad by shell.libraryPadState
    var fxChannel by shell.fxChannelState
    var fxFromPadLive by shell.fxFromPadLiveState
    val noProject = shell.noProject
    var padLiveChallenge by shell.padLiveChallengeState
    val lifecycleOwner = shell.lifecycleOwner
    var liveFromPadLive by shell.liveFromPadLiveState
    val openLive = shell.openLive
    var showPadLive by shell.showPadLiveState
    var padLiveWelcome by shell.padLiveWelcomeState
    // --- as it was in AppRoot()
    // Pad Live (n° 25) over the studio, as an app of its own; « Que veux-tu faire ? » stays above it.
    if (showPadLive && !noProject) {
        Box(Modifier.fillMaxSize().zIndex(3f)) {
            // T18-13, V2-091: « Changer le son » of a pad is open (its list, or the library it led to); « Enregistrer ma voix »
            // still counts until it has left Pad Live, so that no sheet opens on the way.
            val choosing = livePick >= 0 || (showLibrary && libraryPad >= 0) || shell.asks.voice
            CompositionLocalProvider(LocalChallengeTempo provides rhythmVm.padLive.challenge::tempoBy, LocalPadSoundChoice provides choosing) {
                com.pocketstudio.app.padlive.PadLiveRoute(
                    rhythmVm, lifecycleOwner,
                    close = {
                        leavePadLive(rhythmVm)
                        showPadLive = false
                        // T17-08: opened from « Mes projets », ← gives them back.
                        // Lot B3 (persona Claire): ← left her in the « Live » project's drum grid, a studio she never
                        // asked for; Pad Live is an app of its own: ← goes back to « Que veux-tu faire ? ».
                        if (trail.last?.projects == true) {
                            val wasPlaying = rhythmVm.transport.value.playing
                            trail.clear(); showProjects = true
                            openScope.launch { stopAndSave(wasPlaying) }
                        } else goHome()
                    },
                    browse = { pad -> rhythmVm.dismissSampleError(); livePick = pad },
                    // « Plus » › Briques: the Live page of the same project, Pad Live closed under it.
                    openLive = { rhythmVm.padLive.played.endForCut(); rhythmVm.padLive.challenge.giveTempoBack(); showPadLive = false; openLive(); liveFromPadLive = true },
                    openEffects = { fxFromPadLive = true; fxChannel = it },
                    fete = libraryVm::liveStarter,
                    welcome = padLiveWelcome,
                    welcomed = { padLiveWelcome = false },
                    challengeAsked = padLiveChallenge,
                    challengeOpened = { padLiveChallenge = false },
                )
            }
        }
    }
}
