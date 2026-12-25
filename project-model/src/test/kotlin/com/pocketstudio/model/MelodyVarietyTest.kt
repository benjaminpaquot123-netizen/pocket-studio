package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * S3 (docs/sons/PLAN-SONS-2026-12-02.md): « Parmi les styles traités, un même son de mélodie sert à 2 styles au plus,
 * et jamais à deux styles de la même famille de l'appli. » Within one batch of choices, a sound serves one style only.
 * A batch is the styles whose melody Benjamin kept on one listening page (docs/sons/melodies/CHOIX.md); the next
 * integration lot adds its own batch here.
 */
class MelodyVarietyTest {
    private val batches = mapOf(
        "M2" to listOf("trap", "phonk", "grime", "reggaeton"),
        "M2 bis" to listOf("boom_bap", "drill", "lofi"),
    )

    /** The melody sound a new project of [id] plays, packs installed or not (the same here: none of these takes a pack). */
    private fun lead(id: String): String {
        val style = StarterWizard.style(id)!!
        val packs = style.packs.map { PackManifest(it, it, sounds = listOf(PackSound("lead_01.flac", "lead", "lead 1"))) }
        val none = StarterWizard.soundsFor(StarterWizard.Part.Lead, style).first()
        val full = StarterWizard.soundsFor(StarterWizard.Part.Lead, style, packs).first()
        assertEquals(id, none.name, full.name)
        return none.name.removeSuffix(" (Plaits)")
    }

    /** What breaks S3 in [batches] (style → its melody sound): empty when the choices are varied. */
    private fun faults(batches: Map<String, Map<String, String>>): List<String> {
        val out = mutableListOf<String>()
        for ((batch, chosen) in batches) {
            chosen.entries.groupBy({ it.value }, { it.key }).filter { it.value.size > 1 }
                .forEach { (sound, ids) -> out += "$batch: $sound serves $ids" }
        }
        val all = batches.values.flatMap { it.entries }.groupBy({ it.value }, { it.key })
        for ((sound, ids) in all) {
            val distinct = ids.distinct()
            if (distinct.size > 2) out += "$sound serves ${distinct.size} styles: $distinct"
            distinct.groupBy { StarterWizard.style(it)!!.family }.filter { it.value.size > 1 }
                .forEach { (family, same) -> out += "$sound twice in $family: $same" }
        }
        return out
    }

    @Test
    fun eachKeptMelodySoundServesOneStyle() {
        val chosen = batches.mapValues { (_, ids) -> ids.associateWith(::lead) }
        assertEquals(emptyList<String>(), faults(chosen))
    }

    @Test
    fun aSoundTakenTwiceIsCaught() {
        // The M2 page's B side offered the electric piano to three styles: the check must refuse it.
        val b = mapOf("boom_bap" to "Piano électrique", "lofi" to "Piano électrique", "afrobeats" to "Piano électrique")
        val f = faults(mapOf("M2 B" to b))
        assertTrue(f.toString(), f.any { it.startsWith("M2 B: Piano électrique") })
        assertTrue(f.toString(), f.any { it.contains("serves 3 styles") })
        assertTrue(f.toString(), f.any { it.contains("twice in") })
    }

    @Test
    fun theRedoneMelodiesLeaveThePiano() {
        // Benjamin (CHOIX.md, M2): « Il faut prendre un autre son de synthé car ça sonne pareil qu'avant » for the
        // boom bap, the drill and the lofi, which all played « Piano FM »: each takes a sound of another family (SON-STYLES-3).
        val piano = setOf("Pluck", "Claviers")
        for (id in batches.getValue("M2 bis")) {
            val name = lead(id)
            val family = (SoundLibrary.SYNTH + SoundLibrary.PLAITS).first { it.name == name }.category
            assertTrue("$id plays $name ($family)", family !in piano)
        }
    }
}
