package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.audio.finishOrRelease
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.PadVoice
import com.pocketstudio.model.Project
import com.pocketstudio.model.allTrackSounds
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.multiPacks
import com.pocketstudio.model.track
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Multisampled instruments: memory and push. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/** Track [id]'s multizone instrument and 808 settings to the engine (a track whose instrument is not loaded yet plays its synth). */
internal fun RhythmViewModel.pushMulti(p: Project = project.value, id: Int = track) = pushMultiSound(p.track(id))

/** [t]'s multizone instrument and 808 settings to engine sound [t.id] (a track's own, or a layer's). */
internal fun RhythmViewModel.pushMultiSound(t: InstrumentTrack) {
    if (!NativeEngine.isAvailable) return
    if (t.engine == InstrumentTrack.ENGINE_808) {
        com.pocketstudio.model.PadVoice.TRACK_808_PARAMS.forEach { param ->
            NativeEngine.setTrack808Param(t.id, param, t.voice808.param(param) ?: com.pocketstudio.model.PadVoice.track808Default(param))
        }
    }
    val bank = if (t.engine == InstrumentTrack.ENGINE_MULTI) t.multi.pack?.let { multiBanks[it] } else null
    val live = !NativeEngine.isCapturing
    if (live) {
        val had = liveMulti[t.id]
        if (had != null && had.first === bank && had.second == t.multi.gain) return
    }
    // None (or not loaded yet): its zones let go, the synth plays (and an instrument a project
    // before this one left on the track never sounds here).
    if (bank != null) bank.push(t.id, t.multi.gain)
    else if (!live || liveMulti[t.id]?.first != null || t.id !in liveMulti) {
        com.pocketstudio.app.instruments.MultiBank.clear(t.id)
        if (live) collectEngineGarbageSoon()
    }
    if (live) liveMulti[t.id] = bank to t.multi.gain
}

/**
 * An instrument's zones were let go: their memory (up to 100 MB) is freed once the audio thread
 * has dropped them, and again once the notes still ringing on them are over (10 s of release at most).
 */
internal fun RhythmViewModel.collectEngineGarbageSoon() {
    if (!NativeEngine.isNative) return
    garbageJob?.cancel()
    garbageJob = viewModelScope.launch {
        kotlinx.coroutines.delay(500)
        NativeEngine.collectGarbage()
        kotlinx.coroutines.delay(10_500)
        NativeEngine.collectGarbage()
    }
}

/** Reads into memory the instruments the tracks play that are on the phone but not loaded yet ([only] these, when given). */
internal fun RhythmViewModel.loadMultiBanks(only: Set<String>? = null) {
    val app = getApplication<Application>()
    project.value.multiPacks.filter { it !in multiBanks && it !in loadingMulti && (only == null || it in only) }.forEach { pack ->
        loadingMulti += pack
        _multiLoading.value = loadingMulti.toSet()
        viewModelScope.launch {
            var waits = false
            var held = false
            try {
                val (manifest, onPhone) = withContext(Dispatchers.IO) {
                    val m = multiManifest(app, pack)
                    m to (m == null && com.pocketstudio.model.PackManifest.safeName(pack) &&
                        File(File(com.pocketstudio.app.library.PackStore.dir(app), pack), "pack.json").exists())
                }
                if (onPhone) project.value.allTrackSounds.firstOrNull { it.engine == InstrumentTrack.ENGINE_MULTI && it.multi.pack == pack }
                    ?.let { sayUnreadMulti(pack, it.multi.name ?: pack) }
                val bytes = manifest?.instrument?.memoryBytes ?: 0L
                // The ones being read count too: two instruments opened together never pass the budget.
                val used = multiBanks.values.sumOf { it.instrument.memoryBytes } + reservedMulti.values.sum()
                val bank = when {
                    manifest?.instrument == null -> null  // not downloaded here: the track plays its synth sound
                    // C18-rythme-309: one being read that nothing plays any more is about to leave its room: wait for it.
                    used + bytes > com.pocketstudio.app.instruments.MultiBank.BUDGET_BYTES &&
                        used + bytes - reservedMulti.filterKeys { it !in neededMulti() }.values.sum() <= com.pocketstudio.app.instruments.MultiBank.BUDGET_BYTES -> {
                        waits = true
                        null
                    }
                    used + bytes > com.pocketstudio.app.instruments.MultiBank.BUDGET_BYTES -> {
                        waits = true  // one being read may still leave its room: its track changed, or it cannot be read
                        if (fullMulti.add(pack)) _notice.value = tr("Trop d'instruments à la fois : « %s » joue son son de synthé. Retire un instrument d'une autre piste.", manifest?.name ?: pack)
                        null
                    }
                    else -> {
                        reservedMulti[pack] = bytes
                        held = true
                        try {
                            // Read to the end even when the screen closes meanwhile, then freed (never left in the engine's memory).
                            finishOrRelease(Dispatchers.IO, com.pocketstudio.app.instruments.MultiBank::close) {
                                runCatching { multiLoader(app, pack) }.onFailure { AppLog.add("Instrument $pack : échec (${it.message})") }.getOrNull()
                            }.also { if (it == null && pack in project.value.multiPacks) sayUnreadMulti(pack, manifest.name) }
                        } finally {
                            reservedMulti.remove(pack)
                        }
                    }
                }
                if (bank == null) return@launch
                // Not needed any more (the track changed meanwhile), or already there.
                // (An export asked with it still waits for it: C18-rythme-465.)
                if (pack !in neededMulti() || multiBanks.containsKey(pack)) {
                    bank.close()
                    return@launch
                }
                multiBanks[pack] = bank
                unreadMulti -= pack
                fullMulti -= pack
                AppLog.add("Instrument « ${manifest?.name} » : ${bank.zones.size} zones, ${bank.instrument.memoryBytes / 1_000_000} Mo")
                project.value.instrumentTracks.filter { it.engine == InstrumentTrack.ENGINE_MULTI && it.multi.pack == pack }.forEach { pushMulti(id = it.id) }
                // G1b: and the layers playing it (until now on their synth stand-in, live).
                project.value.instrumentTracks.forEach { t ->
                    t.layers.forEachIndexed { k, l ->
                        if (l.sound.engine == InstrumentTrack.ENGINE_MULTI && l.sound.multi.pack == pack) {
                            pushMultiSound(l.sound.asTrack(NativeEngine.layerSound(t.id, k)))
                        }
                    }
                }
            } finally {
                loadingMulti -= pack
                _multiLoading.value = loadingMulti.toSet()
                if (waits) waitingMulti += pack
                else if (held && waitingMulti.isNotEmpty()) {  // only one that held room can have left some
                    val again = waitingMulti.toSet()
                    waitingMulti.clear()
                    loadMultiBanks(again)  // these alone: one that cannot be read is not read over and over
                }
            }
        }
    }
}

/** C18-rythme-134: [pack] is on the phone but could not be read. */
internal fun RhythmViewModel.sayUnreadMulti(pack: String, name: String) {
    if (unreadMulti.add(pack)) _notice.value =
        tr("« %s » n'a pas pu être lu : sa piste joue un son de synthé. Choisis-le à nouveau, ou supprime son pack dans la bibliothèque et retélécharge-le.", com.pocketstudio.model.DefaultNames.shown(name))
}

/** The instruments the tracks play, those an export under way was asked with (C18-rythme-465), and the user's own during a tutorial's demo. */
internal fun RhythmViewModel.neededMulti(): Set<String> =
    project.value.multiPacks + exportHold?.project?.multiPacks.orEmpty() + tutoDemoBefore?.multiPacks.orEmpty()

/** A track left its instrument: when that made room, the instrument refused until now gets it (C18-rythme-104). */
internal fun RhythmViewModel.freeMulti() {
    if (releaseUnusedMulti()) loadMultiBanks()
}

/** Instruments were downloaded or deleted: the tracks waiting for theirs get them. */
internal fun RhythmViewModel.instrumentsChangedBody() {
    unreadMulti.clear()
    releaseUnusedMulti()
    loadMultiBanks()
}

/** Lets go of the instruments no track plays any more (the engine keeps its own references while they ring); true when one left. */
internal fun RhythmViewModel.releaseUnusedMulti(): Boolean {
    val used = neededMulti()
    unreadMulti.retainAll(used)
    fullMulti.retainAll(used)
    val gone = multiBanks.keys.filter { it !in used }
    gone.forEach { pack ->
        val bank = multiBanks.remove(pack) ?: return@forEach
        emptyZones(bank)
        bank.close()
    }
    return gone.isNotEmpty()
}

/** The live engine lets go of [bank]'s zones wherever a track that left it (deleted, on another sound) still holds them: its memory is free. */
internal fun RhythmViewModel.emptyZones(bank: com.pocketstudio.app.instruments.MultiBank) {
    if (!NativeEngine.isAvailable || NativeEngine.isCapturing) return
    val held = liveMulti.filterValues { it.first === bank }
    held.forEach { (id, was) ->
        com.pocketstudio.app.instruments.MultiBank.clear(id)
        liveMulti[id] = null to was.second
    }
    if (held.isNotEmpty()) collectEngineGarbageSoon()
}
