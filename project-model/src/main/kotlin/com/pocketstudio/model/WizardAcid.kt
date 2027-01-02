package com.pocketstudio.model

import kotlin.random.Random

/**
 * The assistant's small 303 editor: the style's line in the song's key, a touch on a step to go
 * up the scale (a rest after the top note), a long touch for its accent and slide, a new line from
 * the Acide tab's generator kept on the scale, and four quick sounds.
 */
object WizardAcid {
    /** The quick 303 sounds: their label (French, translated at display) and the library sound each one takes. */
    val SOUNDS: List<Pair<String, String>> = listOf(
        "Classique" to "Acide de base",
        "Saturée" to "Carré saturé",
        "Ronde" to "Basse ronde",
        "Criarde" to "Squelchy",
    )

    /** Lengths the assistant offers, in bars. */
    val BARS = listOf(1, 2)

    /** The sound of quick choice [label], at its calibrated level, keeping [keep]'s tuning (null: unknown label). */
    fun sound(label: String, keep: AcidSound = AcidSound()): AcidSound? =
        SOUNDS.firstOrNull { it.first == label }?.let { (_, name) -> SoundLibrary.ACID.firstOrNull { it.name == name }?.sound }
            ?.copy(tuning = keep.tuning)  // at its calibrated level

    /** [style]'s 303 line in [mood]'s key, with the style's 303 sound (null: the style has none). */
    fun recipe(style: StarterWizard.Style, mood: StarterWizard.Mood): AcidPattern? = style.melody.acid?.let { a ->
        acidLine(StarterWizard.harmonyOf(style, mood), a.pattern, a.accents, a.slides).let { it.copy(sound = a.soundFrom(it.sound)) }
    }

    /** Whether [pattern] plays a note at all (a line of rests is no line). */
    fun plays(pattern: AcidPattern): Boolean = pattern.steps.take(pattern.length).any { it.gate }

    /** The notes a touch goes through, in semitones above the line's root: the scale over an octave, and the octave. */
    fun offsets(harmony: Harmony): List<Int> = (harmony.scale.intervals.filter { it in 0..11 } + 12).distinct().sorted()

    /** A touch on [step]: the next note up the scale, a rest after the top one, the root after a rest. */
    fun nextNote(step: AcidStep, harmony: Harmony): AcidStep {
        if (!step.gate) return AcidStep(gate = true)
        val current = step.note + 12 * step.octave
        val next = offsets(harmony).firstOrNull { it > current } ?: return AcidStep()
        return step.copy(note = next % 12, octave = next / 12, gate = true)
    }

    /** A long touch on [step]: plain → accent → slide → both → plain (a rest becomes an accented root). */
    fun nextMarks(step: AcidStep): AcidStep = when {
        !step.gate -> AcidStep(gate = true, accent = true)
        !step.accent && !step.slide -> step.copy(accent = true)
        step.accent && !step.slide -> step.copy(accent = false, slide = true)
        !step.accent -> step.copy(accent = true)
        else -> step.copy(accent = false, slide = false)
    }

    /**
     * [pattern] over [bars] bars: a new second bar starts as a copy of the first; one written
     * before (two bars, back to one, then two again) comes back as it was.
     */
    fun withBars(pattern: AcidPattern, bars: Int): AcidPattern {
        val n = AcidPattern.STEPS_PER_PAGE
        val length = bars.coerceIn(1, AcidPattern.LENGTHS_IN_BARS.max()) * n
        val secondEmpty = pattern.steps.subList(n, 2 * n).none { it.gate }
        val grown = if (length > pattern.length && pattern.length == n && secondEmpty) pattern.copyPage(0, 1) else pattern
        return grown.copy(length = length).sanitized()
    }

    /**
     * [pattern]'s notes brought onto [harmony]'s scale (the mood changed after the line was
     * written): each played note goes to the nearest note of the scale, accents, slides and
     * octaves kept; rests stay rests.
     */
    fun inScale(pattern: AcidPattern, harmony: Harmony): AcidPattern = pattern.copy(
        steps = pattern.steps.map { s ->
            if (!s.gate) s else {
                val offset = s.note + 12 * s.octave
                val snapped = harmony.snap(harmony.root + offset) - harmony.root
                val octave = Math.floorDiv(snapped, 12)
                // At the edges of the 303's range, the scale note just inside it.
                if (octave in -1..2) s.copy(note = Math.floorMod(snapped, 12), octave = octave)
                else {
                    val inside = (if (octave < -1) (offset..offset + 6) else (offset downTo offset - 6))
                        .firstOrNull { harmony.inScale(harmony.root + it) } ?: offset
                    s.copy(note = Math.floorMod(inside, 12), octave = Math.floorDiv(inside, 12))
                }
            }
        },
    ).sanitized()

    /**
     * A new line from the Acide tab's generator ([AcidGenerator], at [pattern]'s density and
     * length, with the style's [feel]), its note set brought onto [harmony]'s scale so that it fits the song.
     */
    fun generate(pattern: AcidPattern, harmony: Harmony, random: Random = Random.Default, feel: AcidGenerator.Feel = AcidGenerator.Feel.CLASSIC): AcidPattern {
        val set = AcidGenerator.NOTE_SETS.random(random).map { o -> harmony.snap(harmony.root + o) - harmony.root }
        // « 1 mesure » chosen: the line stays one bar (a two-bar phrase would make it two).
        val asked = if (pattern.length <= AcidPattern.STEPS_PER_PAGE) feel.copy(phraseBars = 1) else feel
        return AcidGenerator(random).generate(pattern.copy(locked = emptySet()), set, asked, keepLength = true).sanitized()
    }

    /**
     * The Acide tab's « Générer » for [project]: a new line at the line's density and length, its
     * locked steps kept, with the feel of the style the project was made from (its name, when the
     * assistant gave it), and in the project's key when it has one: the line's root moves to the
     * key's root (the nearest one, its locked steps keeping their pitch) and the generator's note set
     * is brought onto the scale, so that the 303 starts from the song's key note. Without a key: the
     * generator as it is.
     */
    fun generateFor(project: Project, random: Random = Random.Default): AcidPattern {
        val original = project.acid
        val pattern = if (project.harmony.scale == Scale.Off) original else onKeyRoot(original, project.harmony.root, othersPitches(project))
        val feel = AcidGenerator.Feel.forStyle(StarterWizard.STYLES.firstOrNull { it.name == project.name }?.id.orEmpty())
        // The song's own bar (3/4, 5/4 ..), not sixteen steps: a line of one bar stays one bar, any other keeps its length.
        val bar = project.stepsPerBar
        val asked = if (pattern.length <= bar) feel.copy(phraseBars = 1) else feel
        val harmony = project.harmony
        if (harmony.scale == Scale.Off) return AcidGenerator(random).generate(original, feel = asked, barSteps = bar, keepLength = true)
        val set = AcidGenerator.NOTE_SETS.random(random).map { o ->
            (harmony.snap(pattern.root + o) - pattern.root).let { if (it < 0) it + 12 else it }
        }
        val line = AcidGenerator(random).generate(pattern, set, asked, barSteps = bar, keepLength = true)
        // A rest the generator turns into a note (the phrase's last turn) lands on the line's root: onto the scale too.
        return line.copy(
            steps = line.steps.mapIndexed { i, st ->
                // Past the length: put aside, not generated, it keeps its pitch.
                if (!st.gate || i in pattern.locked || i >= pattern.length) st else {
                    val pitch = pattern.root + st.note + 12 * st.octave
                    val snapped = harmony.snap(pitch) - pattern.root
                    // Under the line's root (or over its range): the same scale note an octave up (or down).
                    st.copy(note = Math.floorMod(snapped, 12), octave = Math.floorDiv(snapped, 12).coerceIn(0, 2))
                }
            },
        ).sanitized()
    }

    /** [project] with the line « Générer » writes ([generateFor]). */
    fun generatedIn(project: Project, random: Random = Random.Default): Project {
        val line = generateFor(project, random)
        val from = project.acid.root
        if (line.root == from) return project.copy(acid = line)
        // The root is every part's: the lines of the others are written again from the new one, each note where it was.
        return project.copy(
            acid = line,
            scenes = project.scenes.mapIndexed { i, s ->
                s.copy(
                    acid = if (i == project.scene) s.acid else s.acid.copy(root = line.root, steps = s.acid.steps.map { it.from(from, line.root) }),
                    chordStarts = s.chordStarts.mapValues { (track, start) ->
                        if (track == ChordTrack.ACID) start.copy(acid = start.acid.map { it.from(from, line.root) }) else start
                    },
                )
            },
        )
    }

    /** The pitches of [project]'s other 303 lines (what each remembers of its chords too): the new root must be able to write them. */
    private fun othersPitches(project: Project): List<Int> = project.scenes.flatMapIndexed { i, s ->
        (if (i == project.scene) emptyList() else s.acid.steps) + s.chordStarts[ChordTrack.ACID]?.acid.orEmpty()
    }.filter { it.gate }.map { project.acid.root + it.note + 12 * it.octave }

    /** This step written from root [old], as written from [new]: the same pitch. */
    private fun AcidStep.from(old: Int, new: Int): AcidStep {
        if (!gate) return this
        val offset = old + note + 12 * octave - new
        return copy(note = Math.floorMod(offset, 12), octave = Math.floorDiv(offset, 12))
    }

    /**
     * [pattern] with its root on the nearest [keyRoot] pitch class in the 303's range; the steps « Générer » leaves (locked,
     * or past the length) keep their pitch, as do [others], the pitches of the other parts.
     */
    private fun onKeyRoot(pattern: AcidPattern, keyRoot: Int, others: List<Int>): AcidPattern {
        fun kept(i: Int) = i in pattern.locked || i >= pattern.length
        val pitches = others + pattern.steps.filterIndexed { i, st -> kept(i) && st.gate }.map { pattern.root + it.note + 12 * it.octave }
        // A root every one of them can still be written from (octave -1..2), so none changes pitch; none: the root stays.
        val candidates = (24..60).filter { r -> Math.floorMod(r - keyRoot, 12) == 0 && pitches.all { Math.floorDiv(it - r, 12) in -1..2 } }
        val root = candidates.minByOrNull { kotlin.math.abs(it - pattern.root) } ?: return pattern
        if (root == pattern.root) return pattern
        return pattern.copy(
            root = root,
            steps = pattern.steps.mapIndexed { i, st ->
                if (kept(i)) st.from(pattern.root, root) else st
            },
        )
    }
}
