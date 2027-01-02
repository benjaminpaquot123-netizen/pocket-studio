package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.export.ExportRun
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectCatalog
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

// Project name and what follows a rename. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** A name typed in « Partager » for [projectId], and what its « Renommer » switch was set to (null: untouched). */
internal class SharedName(val projectId: String, val name: String, val renameChoice: Boolean?)

/** What a share holds until it ends, so that « Annuler » leaves the song and the page as they were. */
internal class ShareKept {
    /**
     * The project a share renamed, its name before and the one it gave. [steps]: the song at each step of its history
     * once renamed, the oldest first; [byHand]: those that bore this name already (M-06-3: never the share's to take back).
     */
    internal class Rename(val projectId: String, val old: String, val name: String, val steps: List<Project>, val byHand: Set<Int>)
    /** Renamed by « Partager » for the share about to start ([renameForSharing]). */
    var next: Rename? = null
    var rename: Rename? = null
    /** The name typed for the share going on. */
    var typed: SharedName? = null
    /** The name typed before going to the video, read by [renameForShareBody]. */
    var typedForVideo: SharedName? = null
    /** Waits for the end of the video the project was renamed for ([renameForShareBody]). */
    var video: Job? = null
    /** Gives back the name taken for a video never made; null once one is made, or nothing is to give back. */
    var videoUnmade: (() -> Unit)? = null
    /** The name a cancelled share (or a trip to the video) hands back to the page or the sheet, which takes it. */
    val back = MutableStateFlow<SharedName?>(null)
}

/** The share going on is cancelled, or failed: the song has its name of before again (no undo step), the page what was typed. */
internal fun RhythmViewModel.giveShareNameBack() {
    val r = shareKept.rename
    val typed = shareKept.typed
    shareKept.rename = null
    shareKept.typed = null
    giveNameBack(r, typed)
}

/** M-06-5: « Partager » touched, but nothing started (no engine, an export still ending): the names go back at once. */
internal fun RhythmViewModel.shareNotStartedGivesBack() {
    if (!sharingNow()) giveShareNameBack()
}

/** A share or an export is on its way: « Partager » touched again starts nothing. */
internal fun RhythmViewModel.sharingNow(): Boolean = export.value.running || exportJobLive || shareWaiting

private fun RhythmViewModel.giveNameBack(r: ShareKept.Rename?, typed: SharedName?) {
    if (r != null && r.projectId == projectId) {
        val now = songSteps()
        val shared = sharedSteps(now, r)
        editSteps(now.size) { i, p -> if (shared[i]) p.copy(name = r.old) else p }
    }
    typed?.let { shareKept.back.value = it }
}

/**
 * M-06-3: which steps of [now] bear the name the share gave, not one chosen by hand. As many steps as when it was given:
 * each is still the same one, whatever the app wrote in it on its own since (M-06-2). Else, a step made since follows the
 * one under it when that one bears the name too; one that changes nothing is a change of name the share made empty: its own.
 */
private fun sharedSteps(now: List<Project>, r: ShareKept.Rename): List<Boolean> {
    val shared = ArrayList<Boolean>(now.size)
    now.forEachIndexed { i, p ->
        val under = now.getOrNull(i - 1)
        shared += p.name == r.name && when {
            now.size == r.steps.size || p == r.steps.getOrNull(i) -> i !in r.byHand
            under == p -> true
            under?.name != r.name -> i !in r.byHand
            else -> shared[i - 1]
        }
    }
    return shared
}

/** The song at each step of its history, the oldest first, those « Rétablir » brings back last. */
private fun RhythmViewModel.songSteps(): List<Project> {
    val seen = ArrayList<Project>()
    session.editEverywhere { seen += it; it }  // nothing changed: read only
    val depth = session.undoDepth
    // It goes through the song as it is, its undo steps (the oldest first), then its redo steps (the furthest first).
    return seen.subList(1, 1 + depth) + seen.first() + seen.subList(1 + depth, seen.size).asReversed()
}

/** [change] on each of the [count] steps of [songSteps], by its place there; no undo step. */
private fun RhythmViewModel.editSteps(count: Int, change: (Int, Project) -> Project) {
    val depth = session.undoDepth
    var k = 0
    session.editEverywhere { p ->
        val i = when { k == 0 -> depth; k <= depth -> k - 1; else -> count + depth - k }
        k += 1
        change(i, p)
    }
}

/** Renames the open project (one undo step). */
internal fun RhythmViewModel.renameProjectBody(name: String) {
    val clean = name.trim().take(ProjectCatalog.MAX_NAME)
    if (clean.isEmpty() || clean == project.value.name) return
    // its own key: never merged with another rename
    session.edit("rename-${++renames}") { it.copy(name = clean) }
}

/**
 * T12-81 (« Exporter n'allume pas “Annuler” »): « Partager » renames the project, then shares it under that name: the
 * rename is part of the sharing, no undo step. M-06-6: said so here, never guessed from how fast the share follows.
 */
internal fun RhythmViewModel.renameForSharing(name: String) {
    val clean = name.trim().take(ProjectCatalog.MAX_NAME)
    val old = project.value.name
    if (clean.isEmpty() || clean == old) return
    val before = songSteps()
    editSteps(before.size) { _, p -> if (p.name == old) p.copy(name = clean) else p }
    shareKept.next = ShareKept.Rename(projectId, old, clean, songSteps(), before.indices.filter { before[it].name == clean }.toSet())
}

/** T12-81: renames the open project for a video made from « Partager »: part of that sharing, no undo step. */
internal fun RhythmViewModel.renameForShareBody(name: String) {
    renameForSharing(name)
    shareTakesRename(name.trim().take(ProjectCatalog.MAX_NAME))
    val r = shareKept.rename
    val typed = shareKept.typedForVideo
    shareKept.rename = null  // the video's: no share's « Annuler » gives a name from before it back
    shareKept.typedForVideo = null
    if (r != null) shareKept.video = viewModelScope.launch { giveBackIfTheVideoIsCancelled(r, typed) }
}

/**
 * V2-041: the video [r] was given for, cancelled (from its sheet or the notification), gives the name back; so does its
 * window closed without one (M-06-1). Made, or the song worked on before it starts, it gives nothing back; failed, its
 * next try still counts. [ExportRun] says the end: no text when cancelled.
 */
private suspend fun RhythmViewModel.giveBackIfTheVideoIsCancelled(r: ShareKept.Rename, typed: SharedName?) = coroutineScope {
    // M-06-2: an edit, an undo or a redo changes how many steps there are; what the app writes on its own never does.
    val depth = session.undoDepth
    var workedOn = false
    val watch = launch { project.first { session.undoDepth != depth }; workedOn = true }
    fun mine() = !workedOn && r.projectId == projectId && project.value.name == r.name
    val unmade = { if (mine()) giveNameBack(r, typed) }
    shareKept.videoUnmade = unmade
    try {
        val failed = tr("La vidéo n'a pas pu être faite : %s", "\u0000").substringBefore("\u0000")
        while (true) {
            ExportRun.state.first { it != null && videoBusy }
            if (!mine()) break
            ExportRun.state.first { it == null }
            val ended = ExportRun.ended
            if (ended == null) giveNameBack(r, typed)
            if (ended == null || failed.isEmpty() || !ended.startsWith(failed)) break
        }
    } finally {
        if (shareKept.videoUnmade === unmade) shareKept.videoUnmade = null
        watch.cancel()
    }
}

/** M-06-1: the video's window closed: when none was made, the song has its name of before, the page what was typed. */
internal fun RhythmViewModel.videoWindowClosed() {
    if (videoBusy) return  // still ending: its own end says it
    shareKept.videoUnmade?.invoke()
    shareKept.video?.cancel()
}

/** The share about to start takes the rename « Partager » made for it ([renameForSharing]). */
internal fun RhythmViewModel.shareTakesRename(title: String?) {
    shareKept.video?.cancel()  // another sharing: the video of before has nothing to give back any more
    val r = shareKept.next
    shareKept.next = null
    // A share going on (« Partager » touched twice) keeps what it would give back.
    if (!exportJobLive && !shareWaiting) shareKept.rename = r?.takeIf { it.name == title && it.projectId == projectId }
}
