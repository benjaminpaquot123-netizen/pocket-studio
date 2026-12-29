package com.pocketstudio.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pocketstudio.app.library.asPlaced
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.applyAcidFavorite
import com.pocketstudio.app.rhythm.sayOnlyAChange
import com.pocketstudio.app.rhythm.soundChosenOn
import com.pocketstudio.app.sounds.SoundBrowserUi
import com.pocketstudio.app.sounds.SoundLooks
import com.pocketstudio.model.AcidSound
import com.pocketstudio.model.PlaitsPatch
import com.pocketstudio.model.Project
import com.pocketstudio.model.SoundCategories
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.model.SynthPatch
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.track
import com.pocketstudio.model.viewOfTrack
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.ScaledBottomSheet
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

// The choice of a sound: a track's, a pad's, L'Acid's. Out of AppRoot.kt (lot decoupe-approot).

/**
 * C18T-76B, V1-150: the name a sound of the library takes on a pad: one of the app's shows in the interface's language
 * ([com.pocketstudio.app.library.asPlaced]), one of the user's keeps its own.
 */
internal fun libraryName(option: com.pocketstudio.app.library.SoundOption): String = option.asPlaced().name.substringBefore(" · ")

/** The kind of sound a drum pad usually holds, to open the library on it. */
/**
 * The sounds a pad's sheet offers (appui long on a pad): the built-in kit's voices for its kind,
 * then the downloaded packs' best sounds of that kind, each pack in turn, a dozen at most.
 */
internal fun padSoundOptions(lane: Int, installed: List<com.pocketstudio.model.PackManifest>): List<com.pocketstudio.app.library.SoundOption> =
    com.pocketstudio.app.library.quickPicks(padKind(lane), installed, 12)

internal fun padKind(lane: Int) = when (lane) {
    0, 1 -> "kick"
    2, 3, 10 -> "snare"
    4 -> "clap"
    5, 13 -> "hat"
    6, 12 -> if (lane == 12) "ride" else "open_hat"
    else -> "perc"
}

/**
 * The sounds of the instrument track [project] is the view of (see [com.pocketstudio.model.viewOfTrack]):
 * the synth's presets, or Plaits' when the track plays that engine; the favourites; a touch applies one.
 */
internal fun trackSoundBrowser(vm: RhythmViewModel, project: com.pocketstudio.model.Project, favorites: com.pocketstudio.model.Favorites, afterPick: () -> Unit = {}, track: com.pocketstudio.model.InstrumentTrack? = null): SoundBrowserUi =
    if (project.synthEngine == 1) {
        SoundBrowserUi(
            SoundCategories.PLAITS, SoundLibrary.PLAITS, favorites.plaits,
            current = (SoundLibrary.PLAITS + favorites.plaits).firstOrNull { it.sound == project.plaits.copy(level = it.sound.level, gain = it.sound.gain) }?.name,
            pick = { vm.sayOnlyAChange { vm.applyPlaits(SoundLibrary.PLAITS[it].sound.copy(level = project.plaits.level), SoundLibrary.PLAITS[it].name) }; vm.soundChosenOn(vm.selectedTrack.value); afterPick() },
            // Round 1, n° 35: a kept sound comes back with its effects, named, renamed, never kept twice.
            pickFavorite = { vm.sayOnlyAChange { vm.applyPlaitsFavorite(it) }; afterPick() },
            deleteFavorite = vm::deletePlaitsFavorite,
            random = { vm.randomPlaits(); vm.soundChosenOn(vm.selectedTrack.value) },
            save = { vm.savePlaitsFavorite() },
            tag = "plaits_sounds",
            family = track?.let { com.pocketstudio.app.sounds.familyOfTrack(it) },
            describe = { (it.sound as? PlaitsPatch)?.let(SoundLooks::describe) },
            saveNamed = { vm.savePlaitsFavorite(it) }, nextName = com.pocketstudio.model.Favorites.nextName(favorites.plaits.map { it.name }),
            keptAs = vm.keptPlaitsName(), rename = vm::renamePlaitsFavorite, owner = track?.id,
        )
    } else {
        SoundBrowserUi(
            SoundCategories.SYNTH, SoundLibrary.SYNTH, favorites.synth,
            // T17-95: a real instrument, a sample or the 808 plays: the synth's patch under it (its fallback) is not ticked.
            current = if (project.synthEngine == com.pocketstudio.model.InstrumentTrack.ENGINE_SYNTH && project.instrument == null)
                SoundLibrary.synthShown(project.synth, favorites.synth) else null,
            pick = { vm.sayOnlyAChange { vm.applySynthPreset(SoundLibrary.SYNTH[it].sound, name = SoundLibrary.SYNTH[it].name) }; afterPick() },
            pickFavorite = { vm.sayOnlyAChange { vm.applySynthFavorite(it) }; afterPick() },
            deleteFavorite = vm::deleteSynthFavorite,
            random = vm::randomSynth,
            save = { vm.saveSynthFavorite() },
            tag = "synth_sounds",
            describe = { (it.sound as? SynthPatch)?.let(SoundLooks::describe) },
            // Lot C10 (SONS-47): « Piste 2 » (its name says no family) opens on its notes' family, never the basses.
            family = track?.let { com.pocketstudio.app.sounds.familyOfTrack(it) },
            saveNamed = { vm.saveSynthFavorite(it) }, nextName = com.pocketstudio.model.Favorites.nextName(favorites.synth.map { it.name }),
            keptAs = vm.keptSynthName(), rename = vm::renameSynthFavorite, owner = track?.id,
        )
    }

/**
 * « Changer un son » (from « Ton morceau est prêt »): the sounds of track [track] in a sheet,
 * titled with the track's name; one touch on a tile changes the sound and closes the sheet.
 */
/**
 * The multizone instruments for track [track] in the sound chooser (phase 38): downloaded or not
 * (a touch on one not there yet gives it to the track at once, its synth sound playing until the
 * download is done), heard with ▶, and the 808.
 */
@Composable
internal fun realInstrumentsUi(
    vm: RhythmViewModel, libraryVm: com.pocketstudio.app.library.SoundLibraryViewModel, track: Int, close: () -> Unit,
): com.pocketstudio.app.instruments.RealInstrumentsUi {
    val packs by libraryVm.packs.collectAsStateWithLifecycle()
    val playing by libraryVm.playing.collectAsStateWithLifecycle()
    val loading by vm.multiLoading.collectAsStateWithLifecycle()
    val project by vm.project.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { libraryVm.refreshPacks() }
    // C18-rythme-168: the excerpt belongs to this list: it stops with it, and as soon as an instrument is taken.
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { libraryVm.stopPreview() } }
    val t = project.track(track)
    val published = (packs.index as? com.pocketstudio.app.library.IndexState.Ready)?.index?.packs?.associateBy { it.id }.orEmpty()
    return com.pocketstudio.app.instruments.RealInstrumentsUi(
        items = com.pocketstudio.app.instruments.realItems(
            published, packs.installed, packs.downloading, loading,
            currentPack = t.multi.pack.takeIf { t.engine == com.pocketstudio.model.InstrumentTrack.ENGINE_MULTI },
            previewing = (playing as? com.pocketstudio.app.library.SoundRef.Instrument)?.packId,
            list = packs.index,
        ),
        pick = { e ->
            libraryVm.stopPreview()
            vm.useMultiInstrument(e.pack, e.name, e.fallback, track)
            vm.soundChosenOn(track)
            // Lot 81: a frozen track keeps its sound (the note says why): nothing is downloaded for it.
            val taken = vm.project.value.track(track).let { it.engine == com.pocketstudio.model.InstrumentTrack.ENGINE_MULTI && it.multi.pack == e.pack }
            if (taken && packs.installed.none { it.id == e.pack }) libraryVm.downloadPack(e.pack) else close()
        },
        preview = { libraryVm.preview(com.pocketstudio.app.library.SoundRef.Instrument(it.pack)) },
        cancel = { libraryVm.cancelDownload(it.pack) },
        use808 = { libraryVm.stopPreview(); vm.use808(track); vm.soundChosenOn(track); close() },
        is808 = t.engine == com.pocketstudio.model.InstrumentTrack.ENGINE_808,
        // C18T-56, V1-055: a ▶ or a download that fails is said here.
        message = packs.message,
        retry = { libraryVm.refreshPacks() },
    )
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
internal fun SoundChooserSheet(vm: RhythmViewModel, track: Int, close: () -> Unit, real: com.pocketstudio.app.instruments.RealInstrumentsUi? = null) {
    val fullProject by vm.project.collectAsStateWithLifecycle()
    val favorites by vm.favorites.collectAsStateWithLifecycle()
    val project = remember(fullProject, track) { fullProject.viewOfTrack(track) }
    // T17-118: the first track is the song's own synth, not one of [Project.tracks].
    val name = fullProject.instrumentTracks.firstOrNull { it.id == track }?.name?.let { com.pocketstudio.model.DefaultNames.shown(it) } ?: tr("Synthé")
    val state = androidx.compose.material3.rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ScaledBottomSheet(onDismissRequest = close, sheetState = state, containerColor = Neon.Surface, modifier = Modifier.testTag("sound_chooser")) {
        Column(
            Modifier.fillMaxWidth().weight(1f, fill = false).verticalScroll(androidx.compose.foundation.rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(tr("Son de : %s", name), style = MaterialTheme.typography.titleLarge, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, modifier = Modifier.testTag("sound_chooser_title"))
                }
                TextButton(onClick = close, modifier = Modifier.testTag("sound_chooser_close")) { Text(tr("Fermer")) }
            }
            // DIALOG-01: the description under « Fermer », across the sheet, never wrapped against the button.
            Text(tr("Touche un son : il remplace celui de cette piste dans tout le morceau."), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
            com.pocketstudio.app.sounds.PresetStars {
                com.pocketstudio.app.sounds.SoundBrowser(trackSoundBrowser(vm, project, favorites, afterPick = close, track = fullProject.instrumentTracks.firstOrNull { it.id == track }))
            }
            real?.let { com.pocketstudio.app.instruments.RealInstruments(it) }
            com.pocketstudio.app.library.MySoundsOnKeys(vm, track, close)
        }
        FavoriteRemoved(vm)
    }
}

/** The acid's sounds (the 303's presets, the favourites); a touch applies one (see the Acide editor). */
internal fun acidSoundBrowser(vm: RhythmViewModel, project: Project, favorites: com.pocketstudio.model.Favorites, afterPick: () -> Unit = {}): SoundBrowserUi = SoundBrowserUi(
    SoundCategories.ACID, SoundLibrary.ACID, favorites.acid,
    current = (SoundLibrary.ACID + favorites.acid).firstOrNull {
        it.sound.copy(tuning = project.acid.sound.tuning, level = project.acid.sound.level) == project.acid.sound
    }?.name,
    // Tuning stays; the volume is the sound's calibrated one unless the user set their own.
    pick = { vm.applyAcidSound(SoundLibrary.withAcidPreset(SoundLibrary.ACID[it].sound, project.acid.sound)); afterPick() },
    pickFavorite = { vm.sayOnlyAChange { vm.applyAcidFavorite(it) }; afterPick() },
    deleteFavorite = vm::deleteAcidFavorite,
    random = vm::randomAcid,
    save = { vm.saveAcidFavorite() },
    tag = "acid_sounds",
    describe = { (it.sound as? AcidSound)?.let(SoundLooks::describe) },
    saveNamed = { vm.saveAcidFavorite(it) }, nextName = com.pocketstudio.model.Favorites.nextName(favorites.acid.map { it.name }),
    keptAs = vm.keptAcidName(), rename = vm::renameAcidFavorite,
)

/** Phase 36: « Changer le son » of the acid from its name (Structure, Mon morceau): its sounds in a sheet. */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
internal fun AcidSoundSheet(vm: RhythmViewModel, close: () -> Unit) {
    val project by vm.project.collectAsStateWithLifecycle()
    val favorites by vm.favorites.collectAsStateWithLifecycle()
    val state = androidx.compose.material3.rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ScaledBottomSheet(onDismissRequest = close, sheetState = state, containerColor = Neon.Surface, modifier = Modifier.testTag("acid_sound_sheet")) {
        Column(
            Modifier.fillMaxWidth().weight(1f, fill = false).verticalScroll(androidx.compose.foundation.rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(tr("Son de : %s", tr("Acid 303")), style = MaterialTheme.typography.titleLarge, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                }
                TextButton(onClick = close, modifier = Modifier.testTag("acid_sound_close")) { Text(tr("Fermer")) }
            }
            // DIALOG-01: the description under « Fermer », across the sheet, never wrapped against the button.
            Text(tr("Touche un son : il remplace celui de cette piste dans tout le morceau."), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
            com.pocketstudio.app.sounds.PresetStars { com.pocketstudio.app.sounds.SoundBrowser(acidSoundBrowser(vm, project, favorites, afterPick = close)) }
        }
        FavoriteRemoved(vm)
    }
}

/**
 * T17-75: the sounds kept from the synth, Plaits and the acid (their own favourites, not the library's files), at the top
 * of « Ma bibliothèque ». A touch puts one on the track written beside it ([track], the one shown), then [done].
 */
@Composable
internal fun KeptSynthSounds(vm: RhythmViewModel, track: String, done: () -> Unit) {
    val kept by vm.favorites.collectAsStateWithLifecycle()
    if (kept.synth.isEmpty() && kept.plaits.isEmpty() && kept.acid.isEmpty()) return
    val context = LocalContext.current
    val acid = com.pocketstudio.model.DefaultNames.shown(com.pocketstudio.model.DefaultNames.ACID)
    // Under the clock and the notch, as the library's own header; a third of the screen at most, the library below.
    Column(
        Modifier.fillMaxWidth().background(Neon.Surface)
            .windowInsetsPadding(androidx.compose.foundation.layout.WindowInsets.safeDrawing.only(androidx.compose.foundation.layout.WindowInsetsSides.Top + androidx.compose.foundation.layout.WindowInsetsSides.Horizontal))
            .heightIn(max = (androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp / 3).dp)
            .verticalScroll(androidx.compose.foundation.rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp).testTag("library_kept_synth"),
    ) {
        Text(tr("Sons de synthé gardés"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(tr("Touche un son : il va sur la piste écrite à côté."), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
        val row = @Composable { name: String, to: String, tag: String, put: () -> Unit ->
            Row(
                Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(role = androidx.compose.ui.semantics.Role.Button) { put(); done() }.testTag(tag),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                Text("→ $to", style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.widthIn(max = 140.dp))
            }
        }
        kept.synth.forEachIndexed { i, s -> row(s.name, track, "library_kept_synth_$i") { vm.sayOnlyAChange { vm.applySynthFavorite(i) } } }
        kept.plaits.forEachIndexed { i, s ->
            row(s.name, track, "library_kept_plaits_$i") {
                val engine = com.pocketstudio.model.InstrumentTrack.ENGINE_PLAITS
                fun shown() = vm.project.value.track(vm.selectedTrack.value)
                val playsIt = shown().engine == engine && shown().instrument == null
                // The track may play another engine or an instrument: the sound first, then the engine that plays it,
                // unless the sound was refused (its effects past the limit): the track then keeps its own.
                vm.sayOnlyAChange { vm.applyPlaitsFavorite(i, confirmed = !playsIt) }
                if (!playsIt && shown().plaits.sanitized() == s.sound.sanitized()) vm.selectSynthEngine(engine)
            }
        }
        kept.acid.forEachIndexed { i, s ->
            row(s.name, acid, "library_kept_acid_$i") { vm.sayOnlyAChange { vm.applyAcidFavorite(i) } }
        }
    }
}

/**
 * REV-1 (end): opening the sound can take the driver a second; the screen never waits for it. [open] returns at
 * once, the stream opens off the main thread and [open]'s follow-up runs back on the caller's scope. A [close]
 * that comes while the stream is still opening wins: the stream is shut again as soon as it is open.
 */
internal class SoundOpener(
    private val start: () -> Boolean,
    private val stop: () -> Unit,
    private val io: kotlinx.coroutines.CoroutineDispatcher = kotlinx.coroutines.Dispatchers.IO,
) {
    @Volatile private var wanted = false

    fun open(scope: kotlinx.coroutines.CoroutineScope, then: (Boolean) -> Unit): kotlinx.coroutines.Job {
        wanted = true
        return scope.launch {
            val ok = kotlinx.coroutines.withContext(io) {
                // A close came first (its stop already ran): shut the stream this start has just opened.
                start().also { if (it && !wanted) stop() }
            }
            if (wanted) then(ok)
        }
    }

    fun close() {
        wanted = false
        stop()
    }
}

/**
 * « Importer un son » on the pad selected: opens the phone's files. The pad waits on screen for its file (C18-rythme-461):
 * Android may close the app meanwhile, and the pad selected is then the first one again.
 */
@Composable
internal fun rememberPadSoundPicker(vm: RhythmViewModel): () -> Unit {
    var pad by rememberSaveable { mutableIntStateOf(-1) }
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            if (pad >= 0 && pad != vm.transport.value.selectedPad) vm.selectPad(pad)
            vm.importSample(uri)
        }
    }
    return { pad = vm.transport.value.selectedPad; pick.launch(arrayOf("audio/*")) }
}
