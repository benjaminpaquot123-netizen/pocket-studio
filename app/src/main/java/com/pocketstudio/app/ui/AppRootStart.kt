package com.pocketstudio.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.projects.ProjectStarter
import com.pocketstudio.app.projects.ProjectsViewModel
import com.pocketstudio.app.projects.StarterGroup
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.Project
import com.pocketstudio.model.hasMusicOfItsOwn
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.ScaledAlertDialog
import kotlinx.coroutines.flow.first

// The start: the home page's choices, a song opened or made, what is found again. Out of AppRoot.kt (lot decoupe-approot).

/**
 * Tour 11, F131-cov: whether the Sons tab's « Notes » view takes Back. Whatever lies over it (the timeline, the Guide,
 * a lit spot, the « ? » labels) closes first; only then does Back leave the notes.
 */
/**
 * SEA-80 (« Quand je touche Continuer, je reviens sur la piste et la vue où j'étais »): back from the
 * home screen to the project left for it ([leftFor] is its id), the tab the user was on ([current]);
 * else (the app just started, another project) the project opens as a start does (OpeningTab).
 */
internal fun continueTab(current: AppTab, leftFor: String?, projectId: String?, p: Project): AppTab =
    // The Live tab needs its own setup (where it was opened from): Continuer opens the start tab instead.
    if (leftFor != null && leftFor == projectId && current != AppTab.Live) current else OpeningTab.of(p)

/**
 * Ways to start a new project (Mes projets › Nouveau projet), by group, besides the guided song
 * and the assistant's styles made whole in one touch (shown by the page itself).
 */
internal val PROJECT_STARTERS: List<Pair<ProjectStarter, () -> Project>> = listOf(
    ProjectStarter("Rythme de départ", "Un rythme et une ligne d'acide prêts à tourner.", "starter", StarterGroup.Style) to { RhythmViewModel.starterProject("") },
) + com.pocketstudio.model.Demos.ALL.mapIndexed { i, (title, description, build) ->
    ProjectStarter(title.removePrefix("Démo · "), description, "demo_$i", StarterGroup.Demo) to build
} + listOf(
    ProjectStarter("Projet vide", "Tout est vierge : à toi de jouer.", "empty", StarterGroup.Empty) to { Project(name = "") },
)

/** What the screens under it find again: how the timeline was left (V1-111), the live pads for a drum pad's sound (V1-090). */
@Composable
internal fun FoundAgain(rhythmVm: RhythmViewModel, libraryVm: com.pocketstudio.app.library.SoundLibraryViewModel, content: @Composable () -> Unit) {
    val keep = rememberSaveable(rhythmVm, saver = com.pocketstudio.app.session.TimelineKeep.Saver) { com.pocketstudio.app.session.TimelineKeep() }
    val scope = rememberCoroutineScope()
    val toLive = remember(rhythmVm, libraryVm, scope) {
        { lane: Int, say: (String) -> Unit -> drumPadToLive(rhythmVm, libraryVm, scope, lane, say) }
    }
    androidx.compose.runtime.CompositionLocalProvider(
        com.pocketstudio.app.session.LocalTimelineKeep provides keep, com.pocketstudio.app.rhythm.LocalPadToLive provides toLive, content = content,
    )
}

/** C18-parcours-15: over Pad Live's « Live », the list of songs read before one is looked for in it (« nothing yet » is not « none »). */
internal suspend fun ProjectsViewModel.listReadAfterPadLive(vm: RhythmViewModel) {
    if (vm.project.value.padLive.home) state.first { !it.loading }
}

/**
 * Pad Live's own song, found or made, given to [open] once it is there. C18-parcours-01: it could not be made: said, then
 * [refused], and nothing opens. C18-parcours-15: the list is read first (else a second « Live » was made). [asked]: its
 * card is still on screen (a second touch, or another choice made while waiting, opens nothing). The song left is saved
 * first: it could not be, that is said and Pad Live does not open over it. Of several « Live » (copies made before
 * C18-parcours-07), the one still named so.
 */
internal suspend fun ProjectsViewModel.padLiveSong(vm: RhythmViewModel, asked: () -> Boolean, refused: () -> Unit, open: (String) -> Unit) {
    if (padLiveMaking) return
    state.first { !it.loading }
    if (!asked() || padLiveMaking) return
    val lives = state.value.projects.filter { it.padLive && !it.unreadable }
    val home = lives.firstOrNull { it.name == com.pocketstudio.model.PadLive.newProject().name } ?: lives.firstOrNull()
    if (home?.id != vm.projectId) {
        vm.keepTake()
        vm.flushNow()
        vm.session.lastSaveError.value?.let { sayOnScreen(notSavedText(it)); refused(); return }
        if (!asked() || padLiveMaking) return
    }
    if (home != null) { sayLeftForPadLive(vm, home.id); open(home.id); return }
    padLiveMaking = true
    create(com.pocketstudio.model.PadLive.newProject(), failed = { padLiveMaking = false; sayOnScreen(it); refused() }) { id ->
        padLiveMaking = false
        if (asked()) { sayLeftForPadLive(vm, id); open(id) } else refused()  // another card chosen meanwhile: « Live » waits in the list
    }
}

/** Audit ultra round 2, zone 1, n° 4 (seat A b: « Remix » left behind in silence): Pad Live has its own project, said. */
private fun ProjectsViewModel.sayLeftForPadLive(vm: RhythmViewModel, live: String) {
    val left = vm.project.value
    if (CurrentProject.isNone(vm.projectId) || left.padLive.home || live == vm.projectId || (left.remix.setId == null && !left.hasMusicOfItsOwn())) return
    sayOnScreen(tr("Pad Live a son propre morceau « Live » : « %s » t'attend dans Mes projets.", com.pocketstudio.model.DefaultNames.shown(left.name)))
}

/** The assistant's song written (C18-fichiers-20): the assistant left meanwhile, nothing is kept, said nor opened. */
internal fun ProjectsViewModel.createForWizard(library: com.pocketstudio.app.library.SoundLibraryViewModel, song: Project, sounds: Map<String, com.pocketstudio.app.audio.Pcm>, made: (String) -> Unit) {
    val waits = library.wizardStillWaits()
    create(song, sounds, failed = { if (waits()) library.createFailed(it) }) { id -> if (waits()) made(id) else discardNew(id) }
}

@Composable
internal fun LaunchPrompts(vm: MainViewModel) {
    val context = LocalContext.current
    val update by vm.update.collectAsStateWithLifecycle()

    // A crash of the last session is offered by the banner under the top bar (« Signaler un bug »),
    // which holds nothing back: the update prompt still shows.
    when (val u = update) {
        is UpdateState.Available, is UpdateState.Failed -> {
            val info = if (u is UpdateState.Available) u.info else (u as UpdateState.Failed).info
            ScaledAlertDialog(
                onDismissRequest = { vm.dismissUpdate(remember = false) },
                title = { Text(tr("Nouvelle version %s", info.versionName)) },
                text = {
                    // Long notes scroll: the buttons always stay on screen.
                    Column(Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState())) {
                        if (u is UpdateState.Failed) Text(tr("Le téléchargement a échoué, on retente ?"), color = Neon.RedText)
                        Text(info.notes.ifBlank { tr("Une nouvelle version est prête.") })
                    }
                },
                confirmButton = { TextButton(onClick = vm::installUpdate) { Text(tr("Installer")) } },
                dismissButton = { TextButton(onClick = { vm.dismissUpdate() }) { Text(tr("Plus tard")) } },
            )
        }
        is UpdateState.Downloading -> ScaledAlertDialog(
            onDismissRequest = {},
            title = { Text(tr("Téléchargement…")) },
            text = { LinearProgressIndicator(progress = { u.progress }) },
            confirmButton = {},
            dismissButton = { TextButton(onClick = vm::cancelUpdate, modifier = Modifier.testTag("update_cancel")) { Text(tr("Annuler")) } },
        )
        UpdateState.None -> Unit
    }
}

/**
 * What is said when the way to « Que veux-tu faire ? » stopped the music (tour 6, N16): « ■ Arrêté », the app's own
 * sign and word for it, and that the song is [saved] when it is.
 */
internal fun musicStoppedForHome(saved: Boolean): String =
    "■ " + tr("Arrêté") + if (saved) " · " + tr("Ton morceau est sauvegardé.") else ""

/** T12-01: what is said on the way home: the music stopped ([musicStoppedForHome]), an export still running, or both. */
internal fun saidForHome(musicStopped: Boolean, saved: Boolean, exporting: Boolean): String = listOfNotNull(
    if (musicStopped) musicStoppedForHome(saved) else null,
    if (exporting) tr("Ton export continue.") else null,
).joinToString("\n")

/** At most this long a plain background stands in for the project while another one opens. */
internal const val SWITCH_COVER_MS = 5000L

/** The ways to start a new project that wait for « Simple ou Pro ? » ([com.pocketstudio.app.ui.ModeStepDialog]). */
internal const val START_MISSIONS = "missions"

internal const val START_MISSIONS_NEW = "missions_new"

internal const val START_REMIX_NEW = "remix_new"

internal const val START_REMIX_WAY = "remix_way"

internal const val START_NEW_STYLE = "new_style"

internal const val START_TUTO = "tuto"

/**
 * The studio hidden under a screen shown over it (« Mes projets », « Que veux-tu faire ? », another
 * project opening): a plain background drawn over it. Its content is still drawn underneath:
 * skipped, the layers of its screens (each pad has its own) could come back empty when shown
 * again (owner, 2026-10-29: no pads on Rythme until another tab was visited).
 */
internal fun Modifier.studioCover(covered: Boolean, color: Color): Modifier =
    if (covered) drawWithContent { drawContent(); drawRect(color) } else this
