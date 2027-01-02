package com.pocketstudio.app.rhythm

import com.pocketstudio.app.report.AppLog
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.ArpMode
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Performance
import com.pocketstudio.model.Progression
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scale
import kotlinx.coroutines.flow.first

// Key, chords and phrases. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

internal fun RhythmViewModel.setHarmonyBody(harmony: Harmony) {
    session.edit { p -> inKey(p, harmony) }
    if (NativeEngine.isAvailable) NativeEngine.setAcidRoot(project.value.acid.root)
}

/** [p] in key [harmony], its empty Acid line on it: the user's choice, or a song's key as it comes in (C18-remix-188). */
internal fun RhythmViewModel.inKey(p: Project, harmony: Harmony): Project {
    // C18-rythme-385: each key counts from the root the first one found (the nearest of the nearest climbs octaves).
    // BenStudio Test v36, SONS-21: the Acid line's root (« base ») follows the song's key, the nearest one to where it was.
    // PAD-HARMONIE-V38, HARMONIE-303: only while the 303 is still empty; a written line is never moved behind my back.
    val written = p.acid.steps.any { it.gate } || p.scenes.any { s -> s.acid.steps.any { it.gate } }
    val acid = if (harmony.scale == Scale.Off || written) p.acid else {
        val from = keyTried?.takeIf { (_, last, key) -> last == p.acid.root && key == p.harmony }?.first ?: p.acid.root
        val root = acidRootFor(from, harmony)
        keyTried = Triple(from, root, harmony)
        p.acid.copy(root = root)
    }
    return p.copy(harmony = harmony, acid = acid)
}

/** The Acid line's root in key [harmony]: the nearest one to [from], within its octaves. */
internal fun acidRootFor(from: Int, harmony: Harmony): Int {
    val shift = Math.floorMod(harmony.root - from, 12).let { if (it > 6) it - 12 else it }
    return (from + shift).let { if (it < 24) it + 12 else if (it > 60) it - 12 else it }
}

internal fun RhythmViewModel.applyProgressionBody(progression: Progression) {
    val h = project.value.harmony
    editNotes { it.withProgression(progression, h, barSteps = project.value.stepsPerBar).asWritten() }
    AppLog.add("Progression ${progression.label}")
}

/** The progression's roots as a bass line (eighth notes, in the bass) on the selected track. */
internal fun RhythmViewModel.applyBassLineBody(progression: Progression) {
    val h = project.value.harmony
    editNotes { it.withBassLine(progression.degrees, h, barSteps = project.value.stepsPerBar).asWritten() }
    AppLog.add("Ligne de basse ${progression.label}")
}

/** The progression's chords an octave up, played one note at a time by the arpeggiator. */
internal fun RhythmViewModel.applyArpeggioBody(progression: Progression) {
    val h = project.value.harmony
    editNotes {
        it.copy(performance = it.performance.copy(arp = ArpMode.UpDown, arpRate = NoteClip.TICKS_PER_STEP))
            .withChords(progression.degrees, h, octaveRoot = 72, velocity = 0.7f, barSteps = project.value.stepsPerBar)
    }
    AppLog.add("Arpège ${progression.label}")
}

internal fun RhythmViewModel.setPerformanceBody(performance: Performance) = editNotes("perf") { it.copy(performance = performance).sanitized() }

/** Keyboard in chord mode: the chord of the scale on the key. */
internal fun RhythmViewModel.synthChordOnBody(pitch: Int) {
    val chord = project.value.harmony.chord(pitch)
    keysDown.pressChord(pitch, chord)
    chord.forEach { synthNoteOn(it) }
}

internal fun RhythmViewModel.synthChordOffBody(pitch: Int) = (keysDown.releaseChord(pitch) ?: project.value.harmony.chord(pitch)).forEach { synthNoteOff(it) }
