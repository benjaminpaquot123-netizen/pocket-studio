package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pocketstudio.app.library.toGuidePages
import com.pocketstudio.app.library.toSongGuide
import com.pocketstudio.app.settings.GuideDialog
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.ScaledDialog
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// The song made step by step: its guide, its assistant. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun WizardState(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    val libraryVm = shell.libraryVm
    var tab by shell.tabState
    var tabAsked by shell.tabAskedState
    var guideOpen by shell.guideOpenState
    var firstSongNext by shell.firstSongNextState
    val showProjects by shell.showProjectsState
    val launch = shell.launch
    val projectsVm = shell.projectsVm
    val openProject = shell.openProject
    // --- as it was in AppRoot()
    // G5: the assistant made a song: it starts in the Guide (« Ton morceau est prêt » is its first
    // card, the panel opens on it), its guide kept with it and read from that card.
    val songGuideOpenState = rememberSaveable(key = "song_guide_open") { mutableStateOf(false) }
    var songGuideOpen by songGuideOpenState
    shell.songGuideOpenState = songGuideOpenState
    val songMade: (Project, List<com.pocketstudio.app.settings.GuidePage>) -> Project = { project, guide ->
        val mode = if (firstSongNext) com.pocketstudio.model.guide.GuideStart.FIRST else com.pocketstudio.model.guide.GuideStart.SONG
        firstSongNext = false
        com.pocketstudio.model.guide.GuideStart.begin(project, mode, guide.toSongGuide())
    }
    shell.songMade = songMade
    if (songGuideOpen) rhythmVm.project.collectAsStateWithLifecycle().value.guide.songGuide.takeIf { it.isNotEmpty() }?.let { saved ->
        com.pocketstudio.app.settings.GuideDialog(
            onClose = { songGuideOpen = false }, pages = saved.toGuidePages(), tag = "song_guide", done = tr("▶ Écouter mon morceau"),
            // The guide ends on the song itself, from its first part.
            onDone = {
                songGuideOpen = false
                if (!rhythmVm.transport.value.playing) {
                    if (rhythmVm.project.value.song.isNotEmpty()) rhythmVm.toggleSong() else rhythmVm.togglePlay()
                }
            },
        )
    }
    val wizardUiState = libraryVm.wizard.collectAsStateWithLifecycle()
    val wizardUi by wizardUiState
    shell.wizardUiState = wizardUiState
    // Closed without a song (G5 review): the next song is not « Mon premier morceau » by mistake.
    // V1-034, C18-parcours-12: opened from the home screen, closing gives it back (« Mes projets » in between: those first).
    val backHome: () -> Unit = { if (!showProjects) launch.returned() }
    shell.backHome = backHome
    val closeWizard: () -> Unit = { firstSongNext = false; libraryVm.closeWizard(); backHome() }
    shell.closeWizard = closeWizard
    // Audit ultra round 2 (n° 12): « Créer et écouter »'s song plays as soon as it is open (from about 8 bars before its
    // first Drop, as « Écouter » of « Ton morceau est prêt »): a beat two touches after the style.
    LaunchedEffect(rhythmVm.projectId) {
        if (com.pocketstudio.app.rhythm.PendingNotice.takePlay(rhythmVm.projectId) && !rhythmVm.transport.value.playing) {
            com.pocketstudio.app.report.Journal.action("▶ Morceau créé : il joue")
            if (rhythmVm.project.value.song.isNotEmpty()) rhythmVm.listenFromDrop() else rhythmVm.togglePlay()
        }
    }
    // The assistant's song written, then opened on « Mon morceau »; [play]: it starts playing there (PendingNotice.playOnOpen).
    val wizardCreate: (Boolean) -> Unit = { play ->
        libraryVm.create { project, sounds, guide ->
            projectsVm.createForWizard(libraryVm, songMade(project, guide), sounds) { id ->
                com.pocketstudio.app.rhythm.PendingNotice.put(id, libraryVm.takeCreatedNotice())
                if (play) com.pocketstudio.app.rhythm.PendingNotice.playOnOpen(id)
                guideOpen = true
                libraryVm.closeWizard()
                tab = AppTab.Morceau  // the song is ready to hear: land on it (kept across the rebuild)
                tabAsked = true
                openProject(id)
            }
        }
    }
    shell.wizardCreate = wizardCreate
}

@Composable
@NonRestartableComposable
internal fun WizardPages(shell: Shell) {
    val context = shell.context
    val libraryVm = shell.libraryVm
    val simple = shell.simple
    val wizardUi by shell.wizardUiState
    val closeWizard = shell.closeWizard
    val wizardCreate = shell.wizardCreate
    // --- as it was in AppRoot()
    // Tour 5, chantier 5 (3A): the assistant's « Changer » of the song's mode.
    var wizardModeAsk by rememberSaveable(key = "wizard_mode_ask") { mutableStateOf(false) }
    LaunchedEffect(wizardUi.open) { if (!wizardUi.open) wizardModeAsk = false }
    if (wizardUi.open) {
        val packsUi by libraryVm.packs.collectAsStateWithLifecycle()
        val previewing by libraryVm.playing.collectAsStateWithLifecycle()
        val preparing by libraryVm.preparing.collectAsStateWithLifecycle()
        ScaledDialog(
            onDismissRequest = closeWizard,
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        ) {
            androidx.activity.compose.BackHandler { if (wizardUi.step > 0) libraryVm.back() else closeWizard() }
            val wizardRecents by libraryVm.recents.collectAsStateWithLifecycle()
            val wizardFavorites by libraryVm.favorites.collectAsStateWithLifecycle()
            androidx.compose.material3.Surface(color = Neon.Background, modifier = Modifier.fillMaxSize()) {
              WizardStars(libraryVm, wizardRecents, wizardFavorites, wizardUi, packsUi.installed) {
                com.pocketstudio.app.library.WizardScreen(
                    wizardUi, packsUi, previewing,
                    com.pocketstudio.app.library.WizardActions(
                        close = closeWizard,
                        chooseStyle = libraryVm::chooseStyle,
                        next = libraryVm::next,
                        back = libraryVm::back,
                        setEnabled = libraryVm::setRowEnabled,
                        setCategory = libraryVm::setCategory,
                        choose = libraryVm::choose,
                        setMood = libraryVm::setMood,
                        setShort = libraryVm::setShort,
                        setMedium = libraryVm::setMedium,
                        setPartEnabled = libraryVm::setPartEnabled,
                        setAcidEnabled = libraryVm::setAcidEnabled,
                        acidTap = libraryVm::acidTapStep,
                        acidHold = libraryVm::acidHoldStep,
                        generateAcid = libraryVm::generateAcid,
                        setAcidDensity = libraryVm::setAcidDensity,
                        setAcidBars = libraryVm::setAcidBars,
                        acidFromStyle = libraryVm::acidFromStyle,
                        chooseAcidSound = libraryVm::chooseAcidSound,
                        setAcidKnob = libraryVm::setAcidKnob,
                        choosePartSound = libraryVm::choosePartSound,
                        chooseBassGrid = libraryVm::chooseBassGrid,
                        preview = libraryVm::preview,
                        download = libraryVm::downloadPack,
                        cancelDownload = libraryVm::cancelDownload,
                        deletePack = libraryVm::deletePack,
                        create = { wizardCreate(false) },
                        // Audit ultra round 2 (n° 12): the style's song with the advised choices, playing as it opens.
                        playNow = { id -> libraryVm.chooseStyle(id); wizardCreate(true) },
                        // Tour 5, chantier 5 (3A): the song's mode said, « Changer » asks « Simple ou Pro ? » for it.
                        mode = simple,
                        changeMode = { wizardModeAsk = true },
                    ),
                    preparing = preparing,
                )
                if (wizardModeAsk) {
                    com.pocketstudio.app.ui.ModeStepDialog(
                        choose = { v -> wizardModeAsk = false; com.pocketstudio.app.settings.ProjectModes.choose(context, v) },
                        back = { wizardModeAsk = false },
                    )
                }
              }
            }
        }
    }
}

/**
 * The stars of the assistant's sounds; one taken off is said above the page's buttons, « Annuler » gives it back (V1-168,
 * as in the library).
 */
@Composable
private fun WizardStars(
    vm: com.pocketstudio.app.library.SoundLibraryViewModel,
    recents: List<String>,
    favorites: List<String>,
    ui: com.pocketstudio.app.library.WizardUi,
    installed: List<com.pocketstudio.model.PackManifest>,
    page: @Composable () -> Unit,
) {
    val unstarred = com.pocketstudio.app.library.rememberStarUndo()
    val marks = com.pocketstudio.app.library.SoundMarksUi(recents, favorites) { ref ->
        val name = wizardSoundName(ref, ui, installed)
        // A sound the assistant no longer knows by name: its star goes all the same.
        unstarred.toggle(name.orEmpty(), name != null && com.pocketstudio.app.library.keyOf(ref) in favorites) { vm.toggleFavorite(ref) }
    }
    androidx.compose.foundation.layout.Box(Modifier.fillMaxSize()) {
        androidx.compose.runtime.CompositionLocalProvider(com.pocketstudio.app.library.LocalSoundMarks provides marks, content = page)
        // « Retour » and « Suivant », as tall as the letters make them.
        val buttons = 28.dp + 48.dp * androidx.compose.ui.platform.LocalDensity.current.fontScale.coerceAtLeast(1f)
        com.pocketstudio.app.library.UnstarredNotice(
            unstarred, "wizard", Modifier.align(androidx.compose.ui.Alignment.BottomCenter).padding(start = 12.dp, end = 12.dp, bottom = buttons),
        )
    }
}

/** The name the page open in the assistant shows [ref] by: a part's sound, or a drum line's. */
internal fun wizardSoundName(
    ref: com.pocketstudio.app.library.SoundRef,
    ui: com.pocketstudio.app.library.WizardUi,
    installed: List<com.pocketstudio.model.PackManifest>,
): String? {
    val style = ui.styleId?.let(StarterWizard::style)
    val part = (ui.current as? StarterWizard.Step.Melodic)?.part
    if (style != null && part != null) {
        val ready = (com.pocketstudio.model.SoundLibrary.SYNTH + com.pocketstudio.model.SoundLibrary.PLAITS)
            .filter { com.pocketstudio.app.sounds.presetMark(it) == ref }
        return StarterWizard.soundsFor(part, style, installed).firstOrNull { s ->
            when (ref) {
                is com.pocketstudio.app.library.SoundRef.Kit -> s.kitVoice == ref.voice
                is com.pocketstudio.app.library.SoundRef.Pack -> s.packFile == ref.packId to ref.sound.file
                else -> s.sampled == null && s.multi == null && ready.any { r -> r.name == s.name.removeSuffix(" (Plaits)") && (r.sound is com.pocketstudio.model.PlaitsPatch) == (s.plaits != null) }
            }
        }?.let { StarterWizard.shownLabel(it.name) }
    }
    val key = com.pocketstudio.app.library.keyOf(ref)
    return StarterWizard.Role.entries.firstNotNullOfOrNull { role ->
        com.pocketstudio.app.library.libraryChoices(role.id, installed, ui.styleId).flatMap { it.options }.firstOrNull { com.pocketstudio.app.library.keyOf(it.ref) == key }
    }?.let { com.pocketstudio.app.library.starName(it) }
}
