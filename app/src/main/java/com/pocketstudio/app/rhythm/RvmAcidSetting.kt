package com.pocketstudio.app.rhythm

import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AcidSound
import com.pocketstudio.model.AutoTarget

// 303: a setting of the sound. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

internal fun RhythmViewModel.setAcidSoundBody(index: Int, value: Float) {
    val before = project.value.acid.sound
    session.edit("acid-sound-$index") { p -> p.copy(acid = p.acid.copy(sound = p.acid.sound.with(index, value))) }
    acidTuned.getOrPut(this) { AcidTuned() }.add(before, project.value.acid.sound, index)
    if (NativeEngine.isAvailable) NativeEngine.setAcidParam(index, project.value.acid.sound.values()[index])
    // Turned while the automation records: the gesture goes into a lane of that knob.
    if (index in AutoTarget.ACID_PARAMS) recordAutomation(AutoTarget.acid(index), value.coerceIn(0f, 1f))
}

/** The 303 sounds made by hand, by value as the synth's ([RhythmViewModel.tunedSynth]): a step undone to one still asks. */
private class AcidTuned {
    private val sounds = LinkedHashSet<AcidSound>()
    private var knob = -1

    /** One drag of one knob is one tuning, not one per tick; the same knob on another sound ([before]) is another tuning. */
    fun add(before: AcidSound, sound: AcidSound, index: Int) {
        if (index == knob && sounds.lastOrNull() == before) sounds.remove(before)
        knob = index
        sounds.remove(sound)
        sounds.add(sound)
        while (sounds.size > KEPT) sounds.remove(sounds.first())
    }

    operator fun contains(sound: AcidSound) = sound in sounds

    private companion object { const val KEPT = 32 }
}

private val acidTuned = java.util.WeakHashMap<RhythmViewModel, AcidTuned>()

/** The 303 plays settings made by hand that are not kept: a kept sound over them asks first (C18-rythme-407). */
internal fun RhythmViewModel.acidTunedUnkept(): Boolean = acidTuned[this]?.contains(project.value.acid.sound) == true && keptAcidName() == null
