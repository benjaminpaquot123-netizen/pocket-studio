package com.pocketstudio.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.copyOf
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// What a part's sheet says of it. Out of AppRoot.kt (lot decoupe-approot).

/** What the scene shown is, in a sentence: new and empty, a fresh copy of another, or nothing to say. */
internal fun sceneInfo(p: Project, copied: Pair<Int, Int>? = null): String {
    val name = Scene.NAMES[p.scene]
    val all = p.allScenes
    // The part this one was just copied from, while both still hold the same music (SEA-03).
    val source = copied?.takeIf { it.first == p.scene }?.second?.takeIf { src ->
        val a = all.getOrNull(src)
        val b = all.getOrNull(p.scene)
        a != null && b != null && !b.isEmpty && a.copy(name = "", label = "") == b.copy(name = "", label = "")
    }
    // T17-132: the part the copy was made from never says it is a copy of its copy, even placed after it.
    val from = source ?: p.copyOf(p.scene)?.takeUnless { copied?.second == p.scene && copied.first == it }
    val global = if (p.audioTracks.any { it.clip != null } || p.remix.setId != null) " " + tr("Les pistes audio et le remix jouent dans toutes les parties.") else ""
    return when {
        all.getOrNull(p.scene)?.isEmpty != false -> tr("Partie %s : nouvelle et vide. Remplis-la dans Rythme, Acide ou Synthé.", name) + global
        else -> from?.let { tr("Partie %1\$s : copie de la partie %2\$s. Change-la pour en faire une variante, ou « Vider ».", name, Scene.NAMES[it]) } ?: ""
    }
}

@Composable
@NonRestartableComposable
internal fun SceneOverview(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    val simple = shell.simple
    var tab by shell.tabState
    var overviewScene by shell.overviewSceneState
    var overviewCh by shell.overviewChState
    var mixerFocus by shell.mixerFocusState
    val trail = shell.trail
    var fxChannel by shell.fxChannelState
    var showTimeline by shell.showTimelineState
    val here = shell.here
    // --- as it was in AppRoot()
    if (overviewScene >= -1) {
        val p by rhythmVm.project.collectAsStateWithLifecycle()
        val all = p.allScenes
        val sceneChoices = (p.song.map { it.scene } + p.scene).distinct().sorted().filter { it in all.indices }.map { i ->
            i to (Scene.NAMES.getOrElse(i) { "?" } + all[i].label.takeIf { it.isNotBlank() }?.let { " · " + Scene.shownLabel(it) }.orEmpty())
        }
        com.pocketstudio.app.mixer.WhatPlaysDialog(
            p, mixerStrips(p), scene = overviewScene.takeIf { it >= 0 }, onlyCh = overviewCh.takeIf { it >= 0 }, scenes = sceneChoices,
            setScene = { overviewScene = it ?: -1 },
            showAll = { overviewCh = -1 },
            go = { w ->
                overviewScene = -2
                when {
                    w is com.pocketstudio.app.mixer.Where.Effects -> fxChannel = w.ch
                    // Audit final (05 #12, 08): the Mode simple stays in its four tabs: the master's
                    // level is on « Envoyer » (« Baisser le volume général »), the rest has no « Modifier ».
                    // T17-10: a link: Retour gives back the screen (the timeline too) « Ce qui joue » was opened on.
                    else -> {
                        val to = if (simple) AppTab.Envoyer else AppTab.Mixeur
                        trail.leave(here(), to)
                        showTimeline = false
                        tab = to
                        if (!simple) mixerFocus = w
                    }
                }
            },
            canGo = { w -> !simple || w is com.pocketstudio.app.mixer.Where.Effects || w == com.pocketstudio.app.mixer.Where.Master },
            dismiss = { overviewScene = -2 },
        )
    }
}
