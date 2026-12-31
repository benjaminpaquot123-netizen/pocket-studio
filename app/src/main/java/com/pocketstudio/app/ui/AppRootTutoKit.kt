package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// The tutorial's drum kit: offered, loaded, refused. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun TutoKit(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    val libraryVm = shell.libraryVm
    val startTuto = shell.startTuto
    val tuto = shell.tuto
    // --- as it was in AppRoot()
    // Socle 2 (owner: every tutorial on its style's box of sounds): the style's pack, once on the phone, on the pads.
    val tutoKitUi by tuto.ui.collectAsStateWithLifecycle()
    val tutoPacksState = (com.pocketstudio.app.tuto.TutoTestHooks.packs ?: libraryVm.packs).collectAsStateWithLifecycle()
    val tutoPacks by tutoPacksState
    shell.tutoPacksState = tutoPacksState
    val tutoKitStyle = tutoKitUi?.progress?.style
    val tutoKitChoice = tutoKitUi?.progress?.kit
    // The user asked for the kit here (« Télécharger », « Mettre ces sons »): it goes on the pads once on the phone.
    val tutoKitAskedState = rememberSaveable(tutoKitStyle) { mutableStateOf(false) }
    var tutoKitAsked by tutoKitAskedState
    shell.tutoKitAskedState = tutoKitAskedState
    LaunchedEffect(tutoKitStyle) {
        if (tutoKitStyle != null && com.pocketstudio.app.tuto.TutoTestHooks.kitOffer && com.pocketstudio.app.tuto.TutoTestHooks.packs == null) libraryVm.refreshPacks()
    }
    // What the kit card shows, and what is done by itself (review 2026-10-29: never over a course under way).
    val tutoKitOffer = run {
        val u = tutoKitUi ?: return@run com.pocketstudio.model.tuto.TutoKit.Offer.Wait
        val target = com.pocketstudio.model.tuto.TutoTarget.of(u.progress.style)
        if (target == null || !com.pocketstudio.app.tuto.TutoTestHooks.kitOffer) return@run com.pocketstudio.model.tuto.TutoKit.Offer.Wait
        val index = (tutoPacks.index as? com.pocketstudio.app.library.IndexState.Ready)?.index?.packs
        // Read once the effect runs: the pads' sounds at that moment, not a key of it.
        com.pocketstudio.model.tuto.TutoKit.offer(target, u.progress, rhythmVm.project.value, index, tutoPacks.installed, tutoKitAsked)
    }
    shell.tutoKitOffer = tutoKitOffer
    // Tour 9, D17 (seat t9-75): a kit on the phone whose sounds cannot be loaded went back to the built-in sounds and its
    // card went away without a word. The lesson still goes on with the built-in sounds, and the card stays to say so,
    // its button trying again (« Mettre les sons du kit … sur les pads ») and « Plus tard » putting it away.
    val tutoKitFailedState = remember(tutoKitStyle) { mutableStateOf(false) }
    var tutoKitFailed by tutoKitFailedState
    shell.tutoKitFailedState = tutoKitFailedState
    // Lot F02, TUTOA-21 (tour 3, seat lotB/d: « chargement 0 % puis la carte disparaît, le kit reste Studio »): the bar
    // was the mean of the packs still missing, so it went back each time one landed, and the card went away once the last
    // one was on the phone, while its sounds still went on the pads. The packs asked for are kept: the bar runs over all of
    // them (one on the phone counts whole), and stays at 100 % until the kit is on the pads (or its failure said).
    val tutoKitPacksState = remember(tutoKitStyle) { mutableStateOf<List<String>>(emptyList()) }
    var tutoKitPacks by tutoKitPacksState
    shell.tutoKitPacksState = tutoKitPacksState
    var tutoKitBusy by remember(tutoKitStyle) { mutableStateOf(false) }
    val tutoKitLoad: (com.pocketstudio.model.tuto.TutoTarget) -> Unit = { target ->
        val sounds = tutoKitNamed(target, com.pocketstudio.model.tuto.TutoKit.sounds(target, tutoPacks.installed))
        tutoKitBusy = true
        rhythmVm.loadTutoKit(sounds) { ok ->
            tuto.setKit(if (ok) com.pocketstudio.model.tuto.TutoProgress.KIT_PACK else com.pocketstudio.model.tuto.TutoProgress.KIT_BUILT_IN)
            tutoKitFailed = !ok
            tutoKitBusy = false
            tutoKitPacks = emptyList()
        }
    }
    shell.tutoKitLoad = tutoKitLoad
    val tutoKitHeld = tutoKitPacks.isNotEmpty() && !tutoKitFailed && (tutoKitBusy ||
        tutoKitOffer == com.pocketstudio.model.tuto.TutoKit.Offer.Apply || tutoKitPacks.any { it in tutoPacks.downloading })
    shell.tutoKitHeld = tutoKitHeld
    val tutoKitBar: Float? = if (!tutoKitHeld) null else {
        val onPhone = tutoPacks.installed.map { it.id }.toSet()
        tutoKitPacks.sumOf { id -> (if (id in onPhone) 1f else tutoPacks.downloading[id] ?: 0f).toDouble() }.toFloat() / tutoKitPacks.size
    }
    shell.tutoKitBar = tutoKitBar
    LaunchedEffect(tutoKitOffer) {
        val style = tutoKitStyle ?: return@LaunchedEffect
        val target = com.pocketstudio.model.tuto.TutoTarget.of(style) ?: return@LaunchedEffect
        when (tutoKitOffer) {
            com.pocketstudio.model.tuto.TutoKit.Offer.BuiltIn -> tuto.setKit(com.pocketstudio.model.tuto.TutoProgress.KIT_BUILT_IN)
            com.pocketstudio.model.tuto.TutoKit.Offer.Apply -> tutoKitLoad(target)
            else -> Unit
        }
    }
    // Tour 9 (T15): the kit's card came back on every step, over the words' definitions. It shows on the step it first
    // came on; going on to another step without an answer is « Plus tard » (the built-in sounds, the card gone for good).
    val tutoKitCardUp = tutoKitFailed || tutoKitHeld || tutoKitOffer == com.pocketstudio.model.tuto.TutoKit.Offer.Ask ||
        (tutoKitOffer as? com.pocketstudio.model.tuto.TutoKit.Offer.Download)?.missing?.isNotEmpty() == true
    // BenStudio Test v36 (TUTOA-21, TUTOB-31, TUTOA-24, TUTOA-16): a jump to another chapter (« Chapitres ») is no
    // answer: the card goes with the user to that chapter, no kit chosen for them. « Suivant » in its chapter stays « Plus tard ».
    // The step is kept as « chapter/step » (no second state: AppRoot is at the JVM's method size limit). The ready step
    // hides the card (« sa carte te le propose plus loin »): leaving it is no answer, the card's first step is the next one.
    var tutoKitFirstStep by rememberSaveable(tutoKitStyle) { mutableStateOf<String?>(null) }
    val tutoKitStepNow = tutoKitUi?.let { "${it.chapter}/${it.current?.id?.takeIf { id -> id != "ready" } ?: return@let null}" }
    // Lot T18-14, V2-098: over cells to fill, the panel may leave the card out for room (the boom bap's first kick in Pro):
    // a step gone by without it on screen is no answer, it waits for the first one that shows it ([TutoHints.kitSeen]).
    LaunchedEffect(tutoKitStepNow, tutoKitCardUp, com.pocketstudio.app.tuto.TutoHints.kitSeen) {
        if (!tutoKitCardUp || tutoKitStepNow == null) return@LaunchedEffect
        val first = tutoKitFirstStep
        if (first == null || first.substringBefore('/') != tutoKitStepNow.substringBefore('/')) tutoKitFirstStep = tutoKitStepNow.takeIf { com.pocketstudio.app.tuto.TutoHints.kitSeen }
        else if (first != tutoKitStepNow && !tutoKitAsked) {
            tutoKitFailed = false
            tuto.setKit(com.pocketstudio.model.tuto.TutoProgress.KIT_BUILT_IN)
        }
    }
    TutoKitAgain(tuto, tutoKitUi, (tutoPacks.index as? com.pocketstudio.app.library.IndexState.Ready)?.index?.packs) { tutoKitAsked = false; tutoKitFirstStep = null }
    // « Recommencer le tuto » (owner, 2A): a new empty project, the same style and level; this one is kept.
    val restartTuto: () -> Unit = { tuto.saved?.let { startTuto(it.style, it.level, true) } }
    shell.restartTuto = restartTuto
}

/**
 * Lot T18-14, V2-098: the ready step says « sa carte te le propose plus loin » even once the card was put away (« Plus
 * tard », chapter 1), and it never came back. Going on from there asks again, once: the kit is undecided on the step
 * reached, « Plus tard » or the next « Suivant » puts the card away as the first time. Nothing done yet (« Chapitres » at
 * once): asked from the first step done on, a kit on the phone would go on the pads by itself before
 * ([com.pocketstudio.model.tuto.TutoKit.fresh]). [asking]: what an earlier
 * answer left (the kit asked for, the card's first step) is forgotten.
 */
@Composable
private fun TutoKitAgain(tuto: com.pocketstudio.app.tuto.TutoController, ui: com.pocketstudio.app.tuto.TutoUi?, index: List<com.pocketstudio.model.PackEntry>?, asking: () -> Unit) {
    val style = ui?.progress?.style
    // The place of the ready step (« chapter/step ») left behind without its card, to say on the next step forward.
    var said by rememberSaveable(style) { mutableStateOf<Int?>(null) }
    val steps = ui?.chapters?.flatMap { it.steps }.orEmpty()
    val at = steps.indexOfFirst { it.id == ui?.current?.id }
    val target = remember(style) { style?.let { com.pocketstudio.model.tuto.TutoTarget.of(it) } }
    val ready = ui?.current?.id == "ready"
    val away = ui != null && target != null && com.pocketstudio.app.tuto.TutoTestHooks.kitOffer &&
        ui.progress.kit == com.pocketstudio.model.tuto.TutoProgress.KIT_BUILT_IN &&
        com.pocketstudio.model.tuto.TutoKit.away(target, ui.progress, index)
    val begun = ui?.progress?.done?.isNotEmpty() == true
    LaunchedEffect(at, away, begun) {
        val from = said
        if (ready) said = if (away) at else null
        else if (from != null && at > from && (begun || !away)) {
            said = null
            if (away) { asking(); tuto.setKit("") }
        }
    }
}
