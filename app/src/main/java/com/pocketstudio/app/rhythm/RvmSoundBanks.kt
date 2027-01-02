package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.instruments.InstrumentLibrary
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.report.forUser
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.SoundFont
import com.pocketstudio.model.InstrumentChoice
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.Project
import com.pocketstudio.model.allTrackSounds
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// SoundFont banks and instruments. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

internal fun RhythmViewModel.bankState(id: String, state: LibraryState) = synchronized(bankStates) {
    bankStates[id] = state
    if (_bankId.value == id) _library.value = state
}

/** Every track's General MIDI instrument (a track whose bank is not open yet plays its synth). */
internal fun RhythmViewModel.pushInstrument(p: Project = project.value) {
    if (!NativeEngine.isAvailable) return
    // The live engine only gets the tracks that change: a new instance cuts the notes held on
    // that track (an undo while playing must not). An export engine gets them all.
    val live = !NativeEngine.isCapturing
    // G1b: the layers' sounds too (as sounds of their own), and the slots of the layers gone back to none.
    val layerSounds = (0 until InstrumentTrack.MAX).flatMap { id ->
        val layers = if (id == 0 || p.tracks.any { it.id == id }) p.track(id).layers else emptyList()
        (0 until NativeEngine.LAYERS).map { k -> (layers.getOrNull(k)?.sound ?: com.pocketstudio.model.LayerSound()).asTrack(NativeEngine.layerSound(id, k)) }
    }
    (p.instrumentTracks + layerSounds).forEach { t ->
        val font = t.instrument?.let { fonts[it.bankId] }
        val index = t.instrument?.let { font?.indexOf(it.bank, it.program) } ?: -1
        val wanted = if (font != null && index >= 0) font to index else null to 0
        if (live) {
            val had = liveInstruments[t.id]
            if (had != null && had.first === wanted.first && had.second == wanted.second) return@forEach
        }
        // Remembered only once the engine took it: a lost command is sent again next time.
        if (NativeEngine.setInstrument(wanted.first, wanted.second, t.id) && live) liveInstruments[t.id] = wanted
    }
}

/** Opens the banks the tracks play that are on the phone but not in memory yet. */
internal fun RhythmViewModel.loadTrackFonts() {
    val app = getApplication<Application>()
    val wanted = project.value.allTrackSounds.mapNotNull { it.instrument?.bankId }.toSet()
    refusedBanks.retainAll(wanted)
    wanted.filter { it !in fonts && it !in loadingBanks && it !in refusedBanks }.forEach { id ->
        val bank = InstrumentLibrary.bank(id)
        if (!InstrumentLibrary.isInstalled(app, bank)) return@forEach
        InstrumentLibrary.memoryShortfall(app, bank)?.let { needed ->
            AppLog.add("Banque ${bank.name} non ouverte : mémoire libre insuffisante")
            sayBankRefused(id, bankMemoryMessage(needed))
            return@forEach
        }
        readBank(bank)
    }
}

/** Opens [bank], on the phone (checked first; a damaged file is deleted and said, C18-rythme-170). */
internal fun RhythmViewModel.readBank(bank: com.pocketstudio.app.instruments.Bank) {
    val app = getApplication<Application>()
    val id = bank.id
    loadingBanks += id
    bankState(id, LibraryState.Loading)
    viewModelScope.launch {
        var damaged = false
        var opened: SoundFont? = null
        try {
            withContext(Dispatchers.IO) {
                if (InstrumentLibrary.verify(app, bank)) opened = SoundFont.load(InstrumentLibrary.file(app, bank))
                else { damaged = true; InstrumentLibrary.file(app, bank).delete() }
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            opened?.close()  // S-81-5: the song closed while the bank opened: nobody else has it
            throw e
        }
        val font = opened
        loadingBanks -= id
        if (font == null) {
            // The file is sound but would not open: the memory went short meanwhile, downloading it again changes nothing.
            val why = if (damaged) tr("La bibliothèque était abîmée : télécharge-la à nouveau.")
            else bankMemoryMessage(com.pocketstudio.app.instruments.BankMemory.needed(bank.sizeBytes))
            AppLog.add("Banque ${bank.name} non ouverte : ${if (damaged) "fichier abîmé" else "ouverture refusée"}")
            bankState(id, LibraryState.Failed(why))
            if (!damaged) refusedBanks += id
            if (project.value.allTrackSounds.any { it.instrument?.bankId == id }) { if (damaged) _notice.value = why else sayBankRefused(id, why) }
            return@launch
        }
        refusedBanks -= id
        synchronized(refusalsSaid) { refusalsSaid[this@readBank]?.remove("$projectId|$id") }
        if (fonts.containsKey(id)) font.close() else fonts[id] = font
        bankState(id, LibraryState.Ready(fonts[id]!!.presets))
        AppLog.add("Bibliothèque ${bank.name} : ${fonts[id]!!.presets.size} sons")
        pushInstrument()
        releaseUnusedFonts()
    }
}

/** The banks said to be too big for the memory, by project; one that opens later may be said again. */
private val refusalsSaid = java.util.WeakHashMap<RhythmViewModel, HashSet<String>>()

/** S-82-4: a bank refused is said once each time the project is opened, however often the app looks at it again. */
private fun RhythmViewModel.sayBankRefused(id: String, why: String) {
    if (synchronized(refusalsSaid) { refusalsSaid.getOrPut(this) { HashSet() }.add("$projectId|$id") }) _notice.value = why
}

internal fun RhythmViewModel.bankMemoryMessage(needed: Long) =
    tr("Pas assez de mémoire libre pour ouvrir cette banque de sons (il faut environ %d Mo). Ferme des applis, ou choisis une banque plus légère.", (needed / 1_000_000).toInt())

/** Closes banks nobody plays or browses any more (the engine keeps its own instances). */
internal fun RhythmViewModel.releaseUnusedFonts() {
    // An export may be copying a font on its worker (TinySoundFont's count is not atomic).
    if (running != null || exportJobLive) return releaseFontsAfterExport()
    val used = project.value.allTrackSounds.mapNotNull { it.instrument?.bankId }.toSet() + _bankId.value + setOfNotNull(kitBank)
    fonts.keys.filter { it !in used }.forEach {
        bankState(it, LibraryState.Missing)  // looked at again when it is shown
        fonts.remove(it)?.close()
    }
}

/** S-81-5: looked at again once the export is over, or the banks left meanwhile would keep their memory. */
private fun RhythmViewModel.releaseFontsAfterExport() {
    if (!synchronized(releaseWaits) { releaseWaits.add(this) }) return
    viewModelScope.launch {
        try {
            exportJob?.join()
        } finally {
            synchronized(releaseWaits) { releaseWaits.remove(this@releaseFontsAfterExport) }
        }
        if (running == null || exportJobLive) releaseUnusedFonts()
    }
}

private val releaseWaits = java.util.Collections.newSetFromMap(java.util.WeakHashMap<RhythmViewModel, Boolean>())

/** Shows another bank in the browser, opening it if it is on the phone. */
internal fun RhythmViewModel.selectBankBody(id: String) {
    browseBank(id)
    showBank()
}

internal fun RhythmViewModel.browseBank(id: String) = synchronized(bankStates) {
    _bankId.value = id
    _library.value = bankStates[id] ?: LibraryState.Missing
}

/** The bank browsed becomes the one the track shown plays, if it plays one (C18-rythme-52); true when it changed. */
internal fun RhythmViewModel.followTrackBank(): Boolean {
    val id = currentTrack.instrument?.let { InstrumentLibrary.bank(it.bankId).id } ?: return false
    if (id == _bankId.value) return false
    browseBank(id)
    return true
}

/** The panel opens: on the bank the track shown plays, or the one browsed last. */
internal fun RhythmViewModel.openLibraryBody() {
    followTrackBank()
    showBank()
}

/** Opens the shown bank if it is on the phone (checked first), else says it must be downloaded. */
internal fun RhythmViewModel.showBank() {
    val bank = InstrumentLibrary.bank(_bankId.value)
    if (bank.id in bankDownloads || bank.id in loadingBanks) return
    fonts[bank.id]?.let {
        bankState(bank.id, LibraryState.Ready(it.presets))
        releaseUnusedFonts()
        return
    }
    val app = getApplication<Application>()
    if (!InstrumentLibrary.isInstalled(app, bank)) {
        // Why it is not there (a download that failed, a damaged file) stays said.
        if (_library.value !is LibraryState.Failed) bankState(bank.id, LibraryState.Missing)
        return
    }
    InstrumentLibrary.memoryShortfall(app, bank)?.let { needed ->
        AppLog.add("Banque ${bank.name} non ouverte : mémoire libre insuffisante")
        bankState(bank.id, LibraryState.Failed(bankMemoryMessage(needed)))
        return
    }
    readBank(bank)
}

/** « Télécharger », « Réessayer »: a bank already on the phone is only opened again (C18-rythme-50). */
internal fun RhythmViewModel.downloadLibraryBody() {
    val app = getApplication<Application>()
    val bank = InstrumentLibrary.bank(_bankId.value)
    if (bank.id in bankDownloads || bank.id in loadingBanks) return
    if (InstrumentLibrary.isInstalled(app, bank)) return showBank()
    val cancelled = java.util.concurrent.atomic.AtomicBoolean(false)
    bankDownloads[bank.id] = cancelled
    bankState(bank.id, LibraryState.Downloading(0f))
    viewModelScope.launch {
        try {
            withContext(Dispatchers.IO) {
                InstrumentLibrary.download(app, bank, { p -> bankState(bank.id, LibraryState.Downloading(p)) }) { cancelled.get() }
            }
            AppLog.add("Bibliothèque ${bank.name} téléchargée")
            bankDownloads -= bank.id
            bankState(bank.id, LibraryState.Missing)
            if (_bankId.value == bank.id) showBank() else loadTrackFonts()
        } catch (e: Exception) {
            AppLog.add("Téléchargement de ${bank.name} : ${e.message}")
            bankDownloads -= bank.id
            bankState(
                bank.id,
                if (cancelled.get()) LibraryState.Missing
                else LibraryState.Failed(tr("Le téléchargement a échoué (%s). Vérifie la connexion et réessaie.", e.forUser())),
            )
        }
    }
}

internal fun RhythmViewModel.cancelLibraryDownloadBody() {
    bankDownloads[_bankId.value]?.set(true)
}

/** null: back to the subtractive synth. */
internal fun RhythmViewModel.selectInstrumentBody(choice: InstrumentChoice?) {
    if (refusedFrozen(track)) return
    editTrack {
        it.copy(
            instrument = choice, name = choice?.let { c -> followingName(it, c.name) } ?: it.name,
            // A multizone instrument it hides would keep its room (C18-rythme-104).
            engine = if (choice != null && it.engine == InstrumentTrack.ENGINE_MULTI) InstrumentTrack.ENGINE_SYNTH else it.engine,
        )
    }
    pushInstrument()
    pushMulti()
    pushPlaits()
    releaseUnusedFonts()
    freeMulti()
    if (choice != null && NativeEngine.isAvailable && !_transport.value.playing) {
        viewModelScope.launch {
            kotlinx.coroutines.delay(30)  // let the new instrument arrive first
            previewNote(60)
        }
    }
}
