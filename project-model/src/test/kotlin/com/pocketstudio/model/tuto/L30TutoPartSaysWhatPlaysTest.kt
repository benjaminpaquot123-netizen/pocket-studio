package com.pocketstudio.model.tuto

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * L30-TUTO-1, TUTOB-33 (tour 9, t9-18 #12, t9-17): « Quand je finis une partie, le message dit les instruments qui jouent
 * vraiment. » Detroit's Fin said « la batterie et les « Accords » » but kept neither the snare nor the ride, and the part
 * made read « sans Caisse, Ride, Basse, Mélodie »; its mix step spoke of « cordes » and « cloche », tracks named
 * « Accords » and « Mélodie » on screen.
 */
class L30TutoPartSaysWhatPlaysTest {
    private fun step(style: String, id: String) = TutoCourse.of(style)!!.chapters.flatMap { it.steps }.first { it.id == id }

    @Test
    fun detroitFinKeepsTheWholeDrumKit() {
        val target = TutoTarget.of("detroit")!!
        val drums = target.style.lines.filter { it.voice == null }.map { it.role.id }.toSet()
        val fin = step("detroit", "make_fin")
        val keep = fin.keep.split(',').map { it.trim() }.toSet()
        assertTrue("« la batterie » said, drums $drums, kept $keep", "la batterie" in fin.text && keep.containsAll(drums))
        assertTrue("no bass, no bell: $keep", "bass" !in keep && "lead" !in keep)
        // The Intro names kick, hats, « toc » and « Accords »; the snare comes in Intro 2 and the ride waits for the Drop.
        val intro = step("detroit", "make_intro").keep.split(',').map { it.trim() }.toSet()
        assertTrue("Intro keeps no snare nor ride: $intro", "snare" !in intro && "ride" !in intro)
    }

    @Test
    fun detroitMixStepNamesTheTracksAsShown() {
        val texts = TutoCourse.of("detroit")!!.chapters.flatMap { it.steps }.flatMap { s -> TutoLevel.entries.map { s.textFor(it) } }
        val ref = texts.filter { "Repères" in it }
        assertTrue("the mix's landmarks step", ref.isNotEmpty())
        for (t in ref) assertTrue(t, "cordes" !in t && "cloche" !in t && "« Accords »" in t && "« Mélodie »" in t)
    }

    /** TUTOA-41: a Pré-refrain or a Pont that says « sans … » and loses the chords too says so, heard and made, in the 37 tutos. */
    @Test
    fun aPartWithoutItsChordsSaysSo() {
        val bad = ArrayList<String>()
        for (style in TutoCourse.STYLES) {
            val chords = "pad" in TutoCourse.of(style)!!.lines
            val steps = TutoCourse.of(style)!!.chapters.flatMap { it.steps }
            for (id in listOf("pre", "pont")) {
                val made = steps.firstOrNull { it.id == "make_$id" } ?: continue
                val keep = made.keep.split(',').map { it.trim() }
                if (!chords || "pad" in keep) continue
                for (s in listOfNotNull(steps.firstOrNull { it.id == "map_$id" }, made))
                    if (("sans" in s.text || "plus de" in s.text) && "accords" !in s.text) bad += "$style ${s.id}: ${s.text}"
            }
        }
        assertTrue("${bad.size} texts forget the chords:\n" + bad.joinToString("\n"), bad.isEmpty())
    }
}
