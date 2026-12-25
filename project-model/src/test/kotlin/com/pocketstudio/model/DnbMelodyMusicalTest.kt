package com.pocketstudio.model

import com.pocketstudio.model.StarterWizard.Mood
import com.pocketstudio.model.StarterWizard.Part
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot SON-DNB-MELODIE (Benjamin, 2026-12-05: « La mélodie de drum and bass, elle fait peur, elle est
 * bizarre, il faut la refaire. »). The drum & bass melody sounds musical: every lead note is in the key,
 * the chords hold no semitone nor tritone, the lead rarely rubs a semitone or a tritone against them, and
 * the chords are played by an instrument that sounds one note per key (the pack's « pad » sounds are
 * recorded chords: played as chords they stack chord on chord, out of the key).
 */
class DnbMelodyMusicalTest {
    private val style = StarterWizard.style("dnb")!!

    /** Interval classes heard as harsh: the minor second (or major seventh) and the tritone. */
    private fun harsh(a: Int, b: Int): Boolean = Math.floorMod(a - b, 12).let { it == 1 || it == 11 || it == 6 }

    private fun overlap(a: Note, b: Note): Int = minOf(a.start + a.length, b.start + b.length) - maxOf(a.start, b.start)

    @Test
    fun chordsArePlayedByAOneNoteInstrument() {
        val pack = style.melody.packSounds[Part.Pad]
        assertTrue("dnb chords play a recorded chord ($pack)", pack == null || !pack.endsWith(":pad"))
    }

    @Test
    fun leadNotesStayInTheKey() {
        for (mood in style.melody.progressions.keys) {
            val harmony = StarterWizard.harmonyOf(style, mood)
            val out = MelodyAudit.lead(style, mood).notes.filter { !harmony.inScale(it.pitch) }
            assertEquals("$mood: lead notes out of the key ${out.map { it.pitch }}", 0, out.size)
        }
    }

    @Test
    fun chordsHoldNoSemitoneNorTritone() {
        for (mood in style.melody.progressions.keys) {
            val pad = MelodyAudit.pad(style, mood).notes
            val bad = pad.flatMap { a -> pad.filter { b -> b !== a && b.pitch > a.pitch && overlap(a, b) > 0 && harsh(a.pitch, b.pitch) }.map { a.pitch to it.pitch } }
            assertEquals("$mood: harsh intervals inside the chords $bad", 0, bad.size)
        }
    }

    @Test
    fun leadRarelyRubsAgainstTheChords() {
        for (mood in style.melody.progressions.keys) {
            val lead = MelodyAudit.lead(style, mood).notes
            val pad = MelodyAudit.pad(style, mood).notes
            val total = lead.sumOf { it.length }
            val rub = lead.sumOf { l -> pad.filter { harsh(l.pitch, it.pitch) }.sumOf { maxOf(0, overlap(l, it)) } }
            val share = rub.toFloat() / total
            assertTrue("$mood: the lead rubs a semitone or a tritone against the chords ${"%.2f".format(java.util.Locale.ROOT, share)} of its time", share <= 0.05f)
        }
    }

    @Test
    fun theDefaultMoodIsBright() {
        // Benjamin wants a classic, energetic and positive drum & bass first: not the dark one.
        assertTrue("dnb default mood ${style.melody.mood}", style.melody.mood != Mood.Dark)
    }
}
