package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Choose a kit. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

internal fun RhythmViewModel.refreshPacksBody() {
    viewModelScope.launch {
        _packsOnPhone.value = withContext(Dispatchers.IO) {
            runCatching { com.pocketstudio.app.library.PackStore.installed(getApplication()) }.getOrDefault(emptyList())
        }
    }
}

/**
 * What « Kit ▾ » offers: the two kits built in (Studio, the assistant's; Classique, the first
 * one), the General MIDI kits once the instrument bank is on the phone, and each downloaded
 * pack that has drums.
 */
internal fun RhythmViewModel.kitChoicesBody(packs: List<com.pocketstudio.model.PackManifest>, lib: LibraryState): List<KitChoice> = buildList {
    add(KitChoice("builtin:${Project.KIT_V3}", tr("Studio"), KitChoice.BUILT_IN))
    add(KitChoice("builtin:${Project.KIT_V1}", tr("Classique"), KitChoice.BUILT_IN))
    // Lot 2: trap and drill without a pack, the studio kit with the engine's 808 on its pad.
    add(KitChoice("kit808:trap", tr("Trap (808)"), KitChoice.BUILT_IN))
    add(KitChoice("kit808:drill", tr("Drill (808)"), KitChoice.BUILT_IN))
    // Tutorial lot 3: drum & bass without a pack (the jump up tutorial starts on it).
    add(KitChoice("kitdnb:jump_up", tr("Drum & bass"), KitChoice.BUILT_IN))
    (lib as? LibraryState.Ready)?.presets?.filter { it.bank == 128 }?.sortedBy { it.program }?.forEach { kit ->
        add(KitChoice("gm:${kit.program}", tr(kit.name), KitChoice.GM))
    }
    // C18-rythme-287: a bank being opened, or that would not open, is said, never « download it ».
    when (lib) {
        is LibraryState.Failed -> add(KitChoice("note:bank", lib.message, KitChoice.NOTE))
        LibraryState.Loading -> add(KitChoice("note:bank", tr("Ouverture de la bibliothèque…"), KitChoice.NOTE))
        else -> {}
    }
    packs.filter(com.pocketstudio.model.PackKits::hasDrums).forEach { add(KitChoice("pack:${it.id}", it.name, KitChoice.PACK)) }
}

/**
 * A sound a kit put on pad [lane] (« <kit> · <that pad's name> », [com.pocketstudio.model.DefaultNames.kitPad]),
 * not one the user recorded, imported, cut or took from the library (« Kick », « Ma voix · Kick » on pad 3):
 * another kit replaces it.
 */
internal fun RhythmViewModel.isKitSound(sample: com.pocketstudio.model.PadSample?, lane: Int): Boolean {
    val name = sample?.name ?: return false
    val pad = com.pocketstudio.model.DefaultNames.KIT_PADS.getOrNull(lane) ?: return false
    return name.contains(" · ") && name.substringAfterLast(" · ") == pad
}

/**
 * « Kit ▾ »: kit [id] (see [kitChoices]) on the 16 pads, the whole kit replaced (a built-in kit
 * keeps the user's own sounds: L26, REV-147 m14), one undo step. A kit built in is the engine's voices; the others are sounds
 * prepared first (the busy line under the pads says so).
 */
internal fun RhythmViewModel.chooseKitBody(id: String) {
    // C18-rythme-287: « Kit ▾ » opened: the bank on the phone but not read yet is opened for its kits (never at the app's start: it is big).
    if (id == KitChoice.LOOK) {
        if (_library.value == LibraryState.Missing) showBank()
        return
    }
    // C18-rythme-215: a kit on its way would land over the one chosen now.
    if (_sampleTask.value is SampleTask.Busy || _sampleTask.value is SampleTask.Recording) {
        _notice.value = tr("Patiente un instant, un son est en cours de préparation.")
        return
    }
    val before = session.undoTop
    val kind = id.substringBefore(':')
    val rest = id.substringAfter(':', "")
    when (kind) {
        "builtin" -> {
            val version = rest.toIntOrNull()?.coerceIn(Project.KIT_V1, Project.KIT_V3) ?: return
            // The kit's kicks replace the studio kicks; the 808 and the rumble (the song's bass) stay.
            // L26 (REV-147 m14): an earlier kit's sounds give way; the user's own sounds stay on their pads.
            session.edit { p ->
                p.copy(
                    kitVersion = version,
                    drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { lane, it -> if (isKitSound(it.sample, lane)) it.copy(sample = null) else it }),
                    padVoices = p.padVoices.filterValues { !it.isKick },
                )
            }
            pushPads()
            if (NativeEngine.isAvailable) {
                NativeEngine.setKitVersion(version)
                pushPadVoices(project.value)
                NativeEngine.triggerPad(0, 0.9f)
            }
            val kit = if (version >= Project.KIT_V2) tr("Studio") else tr("Classique")
            // T17-96: the pads holding the user's own sounds did not change: « les 16 pads » would be false.
            sayDone(
                if (project.value.drums.lanes.any { it.sample != null }) tr("Fait : kit %s. Tes sons sont restés sur leurs pads.", kit)
                else tr("Fait : kit %s sur les 16 pads", kit),
                before,
            )
        }
        "gm" -> {
            val program = rest.toIntOrNull() ?: return
            val kit = (_library.value as? LibraryState.Ready)?.presets?.firstOrNull { it.bank == 128 && it.program == program } ?: return
            loadKit(kit, whole = true)
        }
        "pack" -> _packsOnPhone.value.firstOrNull { it.id == rest }?.let(this::loadPackKit)
        "kitdnb" -> {
            session.edit { p -> com.pocketstudio.model.StudioDrums.withDnbKit(p) }
            pushPads()
            pushMixer()
            if (NativeEngine.isAvailable) {
                NativeEngine.setKitVersion(Project.KIT_V3)
                pushPadVoices(project.value)
                NativeEngine.triggerPad(0, 0.9f)
            }
            sayDone(tr("Fait : kit %s sur les 16 pads", tr("Drum & bass")), before)
        }
        "kit808" -> {
            if (com.pocketstudio.model.StudioDrums.with808Kit(project.value, rest) == null) return
            session.edit { p -> com.pocketstudio.model.StudioDrums.with808Kit(p, rest) ?: p }
            pushPads()
            pushMixer()
            if (NativeEngine.isAvailable) {
                NativeEngine.setKitVersion(Project.KIT_V3)
                pushPadVoices(project.value)
                NativeEngine.triggerPad(com.pocketstudio.model.StudioDrums.LANE_808, 0.9f)
            }
            val kitName = if (rest == "drill") tr("Drill (808)") else tr("Trap (808)")
            // A « Basse 808 » track already plays the bass: said, so two 808s are not a surprise.
            sayDone(
                if (project.value.tracks.any { it.engine == com.pocketstudio.model.InstrumentTrack.ENGINE_808 }) {
                    tr("Fait : kit %s sur les 16 pads. Ta piste Basse 808 joue aussi : coupe-la si tu n'en veux qu'une.", kitName)
                } else {
                    tr("Fait : kit %s sur les 16 pads", kitName)
                },
                before,
            )
        }
    }
}
