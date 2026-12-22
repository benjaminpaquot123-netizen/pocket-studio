package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * C18-rythme: the chords of the song and the bass that is not a track (the 808 on its pad, the 303).
 * Red on purpose; the `control_` tests are green.
 */
class Cherche18RythmeModelBasse808Test {
    private fun song(id: String, on808: Boolean = true): Project {
        val style = StarterWizard.style(id)!!
        val parts = StarterWizard.defaultParts(style).associateWith { part ->
            StarterWizard.soundsFor(part, style).first { part != StarterWizard.Part.Bass || on808 || !StudioDrums.bassOn808(style, it) }
        }
        return StarterWizard.build(style, style.lines.associate { it.role to null }, style.melody.mood, parts)
    }

    /** The pitch classes of the bass in each bar of [scene]: the 808 pad's hits, or the « Basse » track's notes. */
    private fun bass(p: Project, scene: Int, on808: Boolean): List<Set<Int>> {
        val s = p.allScenes[scene]
        val tune = p.padVoices[StudioDrums.LANE_808]?.param(PadVoice.TUNE)?.toInt() ?: 0
        val notes = if (on808) s.drums.lanes[StudioDrums.LANE_808].hits.map { (st, h) -> st / 16 to tune + h.pitch }
        else s.synthNotes.notes.map { it.start / (16 * NoteClip.TICKS_PER_STEP) to it.pitch }
        return List(4) { bar -> notes.filter { it.first == bar }.map { Math.floorMod(it.second, 12) }.toSet() }
    }

    private fun barsOffTheChords(id: String, on808: Boolean): List<Int> {
        val p = song(id)
        val style = StarterWizard.style(id)!!
        val written = StarterWizard.progressionOf(style, style.melody.mood).second.map { Math.floorMod(p.harmony.progressionDegree(it), 7) }
        val scene = (0 until p.allScenes.size).first { i -> bass(p, i, on808).all { it.isNotEmpty() } }
        val q = ChordTrack.withProgression(p, Progression.entries.maxByOrNull { pr ->
            val asked = ChordTrack.degreesOf(p, pr)
            (0 until 4).count { asked[it % asked.size] != written[it % written.size] }
        }!!)
        val chords = ChordTrack.chordsOf(q, scene)
        return bass(q, scene, on808).mapIndexedNotNull { bar, played ->
            bar.takeIf { Math.floorMod(q.harmony.degreeRoot(chords[bar % chords.size], 36), 12) !in played }
        }
    }

    @Test
    fun theBassOnThe808PadFollowsTheNewChords() =
        assertEquals("trap: bars whose 808 never plays the chord's root", emptyList<Int>(), barsOffTheChords("trap", on808 = true))

    @Test
    fun control_theBassTrackFollowsTheNewChords() =
        assertEquals("house", emptyList<Int>(), barsOffTheChords("house", on808 = false))

    /** The two verses where the bass says the root (the third one drops it: misread with any bass). */
    private fun misread(id: String, on808: Boolean = true): List<String> {
        val p = song(id, on808)
        val style = StarterWizard.style(id)!!
        val (_, degrees) = StarterWizard.progressionOf(style, style.melody.mood)
        val expected = degrees.map { Math.floorMod(p.harmony.progressionDegree(it), 7) }
        return ChordTrack.songScenes(p).filter { s -> p.allScenes[s].label in setOf("Couplet", "Couplet 2") }.mapNotNull { s ->
            val read = ChordTrack.chordsOf(p, s)
            "${p.sceneTitle(s)}: $read for $expected".takeIf { read != List(read.size) { expected[it % expected.size] } }
        }
    }

    @Test
    fun theChordsOfAnAssistantTrapAreReadOnItsProgression() = assertEquals(emptyList<String>(), misread("trap"))

    @Test
    fun theChordsOfAnAssistantDrillAreReadOnItsProgression() = assertEquals(emptyList<String>(), misread("drill"))

    @Test
    fun control_theSameTrapWithItsBassOnATrackIsReadOnItsProgression() = assertEquals(emptyList<String>(), misread("trap", on808 = false))

    @Test
    fun control_theSameDrillWithItsBassOnATrackIsReadOnItsProgression() = assertEquals(emptyList<String>(), misread("drill", on808 = false))

    // --- The 303 -----------------------------------------------------------------------------

    private fun line(vararg gates: Int) = AcidPattern(length = 16, root = 36, steps = List(AcidPattern.MAX_STEPS) { AcidStep(gate = it in gates) })

    /** Two parts: the 303 written in the first, the second shown and empty; « Générer » there. The pitches of the first. */
    private fun firstPartAfterGenerate(harmony: Harmony): Pair<List<Int>, List<Int>> {
        val p = Project(acid = line(0, 4, 8), harmony = harmony).sanitized().switchScene(1).sanitized()
        assertEquals("the second part is shown", 1, p.scene)
        fun pitches(q: Project) = q.sceneView(0).acid.let { a -> a.steps.take(a.length).filter { it.gate }.map { a.root + it.note + 12 * it.octave } }
        val q = p.copy(acid = WizardAcid.generateFor(p, Random(1))).sanitized()
        return pitches(p) to pitches(q)
    }

    @Test
    fun generateInOnePartLeavesTheLineOfTheOthers() {
        val (before, after) = firstPartAfterGenerate(Harmony(9, Scale.Minor))
        assertEquals(before, after)
    }

    @Test
    fun control_generateWithTheRootAlreadyRightLeavesTheOthers() {
        val (before, after) = firstPartAfterGenerate(Harmony(0, Scale.Minor))
        assertTrue(before.isNotEmpty())
        assertEquals(before, after)
    }

    @Test
    fun aBarHiddenByShorteningThe303ComesBackOnTheNewChords() {
        val p = Project(harmony = Harmony(0, Scale.Major))
        val moved = ChordTrack.reharmonizedAcid(p, line(0, 16), 16, listOf(0), listOf(3)).copy(length = 32)
        fun pitch(i: Int) = moved.steps[i].let { moved.root + it.note + 12 * it.octave }
        assertEquals("the hidden bar, as the first", pitch(0), pitch(16))
    }

    @Test
    fun control_aBarHiddenByShorteningAMelodyComesBackOnTheNewChords() {
        val p = Project(harmony = Harmony(0, Scale.Major))
        val clip = NoteClip(steps = 16, notes = listOf(Note(0, 24, 60)), hidden = listOf(Note(16 * NoteClip.TICKS_PER_STEP, 24, 60)))
        val moved = ChordTrack.reharmonized(p, clip, 16, listOf(0), listOf(3))
        assertEquals(moved.notes.single().pitch, moved.hidden.single().pitch)
        assertEquals(65, moved.hidden.single().pitch)
    }
}
