package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.audio.finishOrRelease
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.RhythmViewModel.Companion.OVERVIEW_BUCKETS
import com.pocketstudio.engine.NativeStems
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.Remix
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Song of the Remix: load, choose, fit to the tempo. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

internal fun RhythmViewModel.dropStretched() {
    remixStretchJob?.cancel()
    _remixStretching.value = false
    // The engine keeps its own reference until it lets go; freeing a whole song is not for Main.
    stretched?.let(this::letGo)
    stretched = null
    stretchedFor = null
}

/** The project no longer plays [old]: freed off the main thread, once an export using it is over. */
internal fun RhythmViewModel.letGo(old: NativeStems) {
    if (exportHold?.keeps(old) == true) return
    viewModelScope.launch(Dispatchers.Default) { old.close() }
}

internal fun RhythmViewModel.stretchStems(source: NativeStems, id: String, ratio: Double) {
    if (remixStretchJob?.isActive == true && stretchPending == id to ratio) return  // already on it
    if (id to ratio in stretchFailed) return  // tried already: no new attempt on every mixer move
    if (ratio !in 0.5..2.0) {
        stretchFailed += id to ratio
        _notice.value = tr("Le tempo de ton morceau est trop loin de celui de la chanson pour la caler (de la moitié au double).")
        return
    }
    remixStretchJob?.cancel()
    stretchPending = id to ratio
    _remixStretching.value = true
    remixStretchJob = viewModelScope.launch {
        kotlinx.coroutines.delay(600)
        // Once started it finishes: the copy is closed below (or on cancellation) if no longer wanted.
        val copy = finishOrRelease(Dispatchers.Default, NativeStems::close) {
            runCatching { source.stretched(ratio) }.getOrNull()
        }
        val p = project.value
        if (!isActive || p.remix.setId != id || p.remix.stretchFor(p.tempoBpm) != ratio || stems !== source) {
            copy?.close()
            // C18-remix-54: nothing left to fit (the tempo came back): « Calage… » goes. Cancelled, the next one says its own.
            if (isActive) _remixStretching.value = false
            return@launch
        }
        _remixStretching.value = false
        if (copy == null) {
            stretchFailed += id to ratio
            AppLog.add("Remix : calage au tempo impossible (mémoire ?)")
            _notice.value = tr("Le morceau n'a pas pu être calé au tempo (mémoire insuffisante) : il garde son tempo.")
            pushRemix()  // back to the song as is, not the copy for another tempo
            return@launch
        }
        val old = stretched
        stretched = copy
        stretchedFor = id to ratio
        pushRemix()  // the engine goes on from the same musical point in the new copy, crossfading
        // Freeing a whole song takes long: never on Main (the freeze of phase 16).
        if (old != null) letGo(old)
        AppLog.add("Remix : calé à ${"%.1f".format(p.tempoBpm)} BPM (x${"%.3f".format(ratio)})")
    }
}

/** The song follows the project's tempo (stretched) or keeps its own. */
internal fun RhythmViewModel.setRemixFollowTempoBody(on: Boolean) {
    // Switched on by hand: a fitting that failed for want of memory is tried again, and said again (C18-remix-192).
    if (on) project.value.remix.setId?.let { id -> stretchFailed.removeAll { it.first == id } }
    editRemix(null) { it.copy(followTempo = on) }
}

/** The song whose absence from the device each open project was told of (main thread only). */
private val absenceSaid = java.util.WeakHashMap<RhythmViewModel, String>()

/** The user waits for the song being read: a ▶, a cut of one of its tracks ([whenSongRead]) or a file made. */
private fun RhythmViewModel.songAskedFor(): Boolean =
    playWhenStemsReady || exportHold != null || (_sampleTask.value as? SampleTask.Busy)?.message == tr("Chargement des pistes…")

/** Reads the stems into the engine's memory (seconds, worker thread), then plays them along. */
internal fun RhythmViewModel.loadStems(id: String) {
    val app = getApplication<Application>()
    _remixLoading.value = true
    stemsJob = viewModelScope.launch {
        // A finished load reaches the code below, which closes it if unwanted (or is closed on cancellation).
        val loaded = finishOrRelease(Dispatchers.IO, NativeStems::close) {
            StemStore.pin(app, id)  // also covers projects reopened from disk
            StemStore.read(StemStore.dirFor(app, id))?.let { set ->
                NativeStems.load(set.stem("drums").path, set.stem("bass").path, set.stem("other").path, set.stem("vocals").path)
            }
        }
        _remixLoading.value = false
        stemsJob = null  // so pushRemix below may start the next load
        if (!isActive) {
            loaded?.close()
            return@launch
        }
        val wanted = project.value.remix
        if (loaded == null) {
            if (wanted.setId == id) {
                AppLog.add("Remix : pistes de « ${wanted.name} » introuvables ou illisibles")
                val asked = songAskedFor()
                stemsLoadEnded(loaded = false)
                // C18-rythme-162: said once; every scene change reads it again, and says it no more.
                if (absenceSaid.put(this@loadStems, id) != id || asked) _notice.value = tr("Les pistes de « %s » ne sont plus sur l'appareil (ou la mémoire manque). Sépare à nouveau le morceau.", wanted.name)
            } else if (wanted.setId != null) pushRemix()  // C18-remix-143: another song was chosen meanwhile
            return@launch
        }
        if (wanted.setId != id) {
            loaded.close()
            if (wanted.setId != null) pushRemix()
            return@launch
        }
        val old = stems
        stems = loaded
        stemsId = id
        absenceSaid.remove(this@loadStems)
        remixSeconds.value = loaded.frames.toDouble() / OfflineExport.SAMPLE_RATE
        // A project saved before the remix kept its length learns it (not an undo step).
        if (wanted.seconds <= 0) session.editQuietly { p -> if (p.remix.setId == id) p.copy(remix = p.remix.copy(seconds = remixSeconds.value)) else p }
        pushRemix()
        old?.takeIf { exportHold?.keeps(it) != true }?.close()  // the engine keeps its own reference until it lets go
        readOverview(loaded)
        AppLog.add("Remix : « ${wanted.name} » chargé (${loaded.frames / OfflineExport.SAMPLE_RATE} s)")
        stemsLoadEnded(loaded = true)
    }
}

/**
 * The four waveforms of [loaded] (worker thread). REV-224: a read gone wrong leaves them null,
 * and the next touch on the remix ([pushRemix]) reads them again, never null for good.
 */
internal fun RhythmViewModel.readOverview(loaded: NativeStems) {
    if (overviewJob?.isActive == true && overviewFor === loaded) return
    overviewJob?.cancel()
    overviewFor = loaded
    overviewJob = viewModelScope.launch {
        val read = withContext(Dispatchers.Default) {
            runCatching { StemOverview(List(4) { loaded.peaks(it, OVERVIEW_BUCKETS) }, loaded.frames) }.getOrNull()
        }
        // Still the song loaded (not one let go meanwhile).
        if (stems === loaded) _stemOverview.value = read
    }
}

internal fun RhythmViewModel.clearRemixBody() {
    // A ▶ waiting for this song has nothing to wait for any more, nor to start with the next one (C18-remix-180).
    if (playWhenStemsReady) cancelPlayWhenStemsReady()
    dropStretched()
    absenceSaid.remove(this)
    val gone = project.value.remix
    // V2-217: a step of its own: just put in, the song went away with it on « Annuler » instead of coming back.
    session.edit { p -> p.copy(remix = Remix()) }
    // Gone in silence it looked lost: what is taken out, where it stays, how it comes back.
    if (gone.setId != null) _notice.value = tr("« %s » est retirée du morceau. Elle reste dans Remix ; « Annuler » la remet.", gone.name.ifBlank { tr("Chanson") })
    StemStore.pin(getApplication(), null)
    pushRemix()
    stems?.takeIf { exportHold?.keeps(it) != true }?.close()
    stems = null
    stemsId = null
    _stemOverview.value = null
}
