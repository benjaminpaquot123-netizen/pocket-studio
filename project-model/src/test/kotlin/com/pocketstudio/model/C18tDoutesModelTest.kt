package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** C18T-DOUTES, S28: the voice of the wizard (shout, crushed hit) sings the tonic and its fifth. */
class C18tDoutesModelTest {
    private fun voicePitches(id: String, root: Int): Set<Int> {
        val s = StarterWizard.style(id)!!.let { it.copy(melody = it.melody.copy(root = root)) }
        val lines = s.lines.filter { !it.off }.associate { it.role to null as PadSample? }
        val parts = StarterWizard.Part.entries.associateWith { StarterWizard.soundsFor(it, s).first() }
        val p = StarterWizard.build(s, lines, s.melody.mood, parts)
        val voice = p.instrumentTracks.single { it.name == StarterWizard.VOCAL_TRACK }
        return p.allScenes.flatMap { sc -> (if (voice.id == 0) sc.synthNotes else sc.trackNotes[voice.id] ?: NoteClip()).notes }
            .map { Math.floorMod(it.pitch - root, 12) }.toSet()
    }

    private val shouts = listOf("dnb", "jump_up")

    /** « The fifth » of the shout is the fifth, whatever the key. */
    @Test
    fun theShoutSingsTheTonicAndItsFifthInEveryKey() {
        val wrong = shouts.flatMap { id -> (0..11).map { Triple(id, it, voicePitches(id, it)) } }.filter { it.third != setOf(0, 7) }
        assertEquals("(style, key, semitones above the tonic)", emptyList<Any>(), wrong)
    }

    /** The phonk's crushed hit is the fifth. */
    @Test
    fun theCrushedHitIsTheFifthInEveryKey() {
        val wrong = (0..11).map { it to voicePitches("phonk", it) }.filter { it.second != setOf(7) }
        assertEquals("(key, semitones above the tonic)", emptyList<Any>(), wrong)
    }

    /** Witness: in C both are right today, so the test can say « good ». */
    @Test
    fun controlInCTheFifthIsTheFifth() {
        shouts.forEach { assertEquals(it, setOf(0, 7), voicePitches(it, 0)) }
        assertEquals(setOf(7), voicePitches("phonk", 0))
    }
}
