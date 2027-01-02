package com.pocketstudio.app.rhythm

import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AcidSound
import com.pocketstudio.model.AutoTarget

// 303: a setting of the sound. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

internal fun RhythmViewModel.setAcidSoundBody(index: Int, value: Float) {
    val before = project.value.acid.sound
    session.edit("acid-sound-$index") { p -> p.copy(acid = p.acid.copy(sound = p.acid.sound.with(index, value))) }
    val tuned = acidTunedHere()
    tuned.add(before, project.value.acid.sound, index, session.undoTop)
    handMade.edit().putString("$projectId/acid", tuned.write()).apply()
    if (NativeEngine.isAvailable) NativeEngine.setAcidParam(index, project.value.acid.sound.values()[index])
    // Turned while the automation records: the gesture goes into a lane of that knob.
    if (index in AutoTarget.ACID_PARAMS) recordAutomation(AutoTarget.acid(index), value.coerceIn(0f, 1f))
}

/** The 303 sounds made by hand, by value as the synth's ([RhythmViewModel.tunedSynth]): a step undone to one still asks. */
private class AcidTuned {
    private val sounds = LinkedHashSet<AcidSound>()
    private var knob = -1
    private var step: Any? = null

    /**
     * One drag of one knob is one tuning, not one per tick: the same undo step ([step], an identity). The same knob turned
     * again later, a step of its own, is another tuning: undone, the one before still asks (S-89-5).
     */
    fun add(before: AcidSound, sound: AcidSound, index: Int, step: Any?) {
        if (index == knob && step != null && step === this.step && sounds.lastOrNull() == before) sounds.remove(before)
        knob = index
        this.step = step
        sounds.remove(sound)
        sounds.add(sound)
        while (sounds.size > KEPT) sounds.remove(sounds.first())
    }

    operator fun contains(sound: AcidSound) = sound in sounds

    /** One sound a line, its settings in the engine's order: light enough to write at every tick of a drag. */
    fun write(): String = sounds.joinToString("\n") { it.values().joinToString(" ") }

    companion object {
        private const val KEPT = 32

        fun read(text: String?) = AcidTuned().apply {
            text?.lines()?.takeLast(KEPT)?.forEach { line ->
                val v = line.split(' ').map { it.toFloatOrNull() ?: return@forEach }
                sounds.add(v.foldIndexed(AcidSound()) { i, s, x -> s.with(i, x) })
            }
        }
    }
}

private val acidTuned = java.util.WeakHashMap<RhythmViewModel, AcidTuned>()

/** The song's, as written on the phone the last time the app was open on it (S-89-1). */
private fun RhythmViewModel.acidTunedHere() = acidTuned.getOrPut(this) { AcidTuned.read(handMade.getString("$projectId/acid", null)) }

/** The 303 plays settings made by hand that are not kept: a kept sound over them asks first (C18-rythme-407). */
internal fun RhythmViewModel.acidTunedUnkept(): Boolean = project.value.acid.sound in acidTunedHere() && keptAcidName() == null
