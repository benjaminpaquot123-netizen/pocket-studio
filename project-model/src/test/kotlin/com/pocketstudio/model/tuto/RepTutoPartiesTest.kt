package com.pocketstudio.model.tuto

import com.pocketstudio.model.instrumentTracks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot REP-TUTO-PARTIES: « Dans chaque tuto, toute partie présente dans le morceau du style a son étape au chapitre des
 * parties, dans l'ordre du morceau, sans saut ni étape pour une partie absente. » A part the song repeats under the same
 * name counts once, where it first comes.
 */
class RepTutoPartiesTest {
    /** 2026-12-22: RepTuto1PartsInOrderTest freezes techno's chapter right after the Montée; both leave together. */
    private val waiting = mapOf("techno" to setOf("Drop 2", "Fin"))

    /** The parts a course tells of inside another step on purpose: style to (part, the step that names it). */
    private val grouped = mapOf(
        "hard_techno" to ("Faux drop" to "map_phrases"),
        "industrial_techno" to ("Drop B" to "map_phrases"),
        "retro_techno" to ("Mini-break" to "map_phrases"),
        "tech_house" to ("Drop B" to "map_halves"),
    )

    private fun all(style: String) = TutoCourse.of(style)!!.chapters.flatMap { it.steps }

    private fun parts(style: String) = TutoCourse.of(style)!!.chapters.first { it.id == "structure" }.steps

    private fun song(style: String) = all(style).first { it.song.isNotBlank() }.song.split(',').map { it.substringBeforeLast(':').trim() }.distinct()

    /** The part a text says it plays: « Écoute l'Intro 2 : … ». */
    private fun named(s: TutoStep, labels: List<String>): String? {
        val said = s.text.removePrefix("Écoute ").replace(Regex("^(l'|la |le )"), "")
        return labels.sortedByDescending { it.length }.firstOrNull { said.startsWith(it) && !said.removePrefix(it).first().isLetterOrDigit() }
    }

    /** The parts [style]'s chapter has the user hear, in its order. */
    private fun heard(style: String): List<String> = parts(style).filter { it.check == "listen" }.flatMap { s ->
        when {
            s.listen.startsWith("part:") -> listOf(s.listen.removePrefix("part:"))
            s.listen.startsWith("vs:") -> s.listen.removePrefix("vs:").split(':')
            else -> listOf(named(s, song(style)) ?: "?${s.id}")
        }
    }.distinct()

    private fun hears(styles: List<String>, id: String, part: String) {
        val bad = styles.filter { style ->
            val s = parts(style).firstOrNull { it.id == id }
            s == null || s.check != "listen" || named(s, song(style)) != part
        }
        assertTrue("no listening step for « $part »: $bad", bad.isEmpty())
    }

    /** RET-326 bis. house has no Intro 2 in its song. */
    @Test
    fun theIntro2HasItsStepBetweenTheIntroAndTheDrop() {
        val styles = listOf("acid_techno", "acidcore", "hard_techno", "retro_techno", "minimal", "detroit", "industrial_techno")
        hears(styles, "map_intro2", "Intro 2")
        for (style in styles) assertEquals(style, listOf("Intro", "Intro 2", "Drop"), heard(style).take(3))
        assertTrue("Intro 2" !in song("house"))
    }

    /** RET-327 bis. retro_techno, detroit and industrial_techno have no Montée in their songs. */
    @Test
    fun theMonteeHasItsStepAtItsPlace() {
        hears(listOf("acid_techno", "acidcore", "hard_techno", "minimal"), "map_montee", "Montée")
        for (style in listOf("acid_techno", "acidcore", "hard_techno", "minimal"))
            assertEquals(style, listOf("Break", "Montée"), heard(style).drop(3).take(2))
        for (style in listOf("retro_techno", "detroit", "industrial_techno")) assertTrue(style, "Montée" !in song(style))
    }

    /** PARTIES-TOUS. */
    @Test
    fun everyPartOfEverySongHasItsStepInOrder() {
        val bad = ArrayList<String>()
        for (style in TutoCourse.STYLES) {
            val (part, step) = grouped[style] ?: (null to null)
            if (part != null) {
                assertTrue("$style: « $part » is no part of the song", part in song(style))
                val s = parts(style).first { it.id == step }
                assertTrue("$style ${s.id} does not name « $part »", part.lowercase() in (s.text + s.why.orEmpty()).lowercase())
            }
            val want = song(style) - setOfNotNull(part) - waiting[style].orEmpty()
            if (heard(style) != want) bad += "$style: ${heard(style)}, the song has $want"
        }
        assertTrue("${bad.size} tutos:\n" + bad.joinToString("\n"), bad.isEmpty())
    }

    /** A listening step names the part it plays; one made of bricks plays the bricks the course has the user put in that part. */
    @Test
    fun whatIsHeardIsThePartNamed() {
        val bad = ArrayList<String>()
        for (style in TutoCourse.STYLES) for (s in parts(style).filter { it.check == "listen" }) {
            val name = named(s, song(style))
            val played = s.listen.substringAfter(':')
            if (s.listen.startsWith("part:") && name != played) bad += "$style ${s.id}: says $name, plays $played"
            if (s.listen.startsWith("parts:")) {
                val keep = all(style).first { it.check.startsWith("part:$name:") }.keep.split(',').map { it.trim() }.toSet()
                if (played.split(',').toSet() != keep) bad += "$style ${s.id}: plays $played, the user makes $keep"
            }
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    /** The bricks (roles) that sound in what [step] plays. */
    private fun sounding(style: String, step: TutoStep): Set<String> {
        val target = TutoTarget.of(style)!!
        val p = TutoChecks.example(step, target)!!.after
        val drums = p.drums.lanes.indices.filter { p.drums.lanes[it].hits.isNotEmpty() }.map { TutoChecks.roleOfLane(it, target) }
        val tracks = p.instrumentTracks.filter { it.notes.notes.isNotEmpty() }.map { TutoChecks.roleOf(p, it.id) }
        val acid = if (p.acid.steps.take(p.acid.length).any { it.gate }) listOf("acid") else emptyList()
        return (drums + tracks + acid).filterNotNull().toSet()
    }

    /** A brick the Intro 2 says comes in is heard there and was not yet in the Intro; « seule » drums play alone. */
    @Test
    fun whatArrivesWasNotThereBefore() {
        val words = mapOf(
            "clap" to "clap", "charley ouvert" to "open_hat", "303" to "acid", "toms" to "tom", "caisse" to "snare",
            "basse" to "bass", "lead" to "lead", "accords" to "pad", "stab" to "pad",
        )
        val bad = ArrayList<String>()
        for (style in TutoCourse.STYLES) {
            val intro = parts(style).firstOrNull { it.id == "map_intro" } ?: continue
            val before = sounding(style, intro)
            if (Regex("(909|batterie) seule").containsMatchIn(intro.text) && before.any { it in setOf("bass", "pad", "pad2", "lead", "acid") })
                bad += "$style map_intro: « ${intro.text} » plays $before"
            val second = parts(style).firstOrNull { it.id == "map_intro2" && "arrivent" in it.text } ?: continue
            val now = sounding(style, second)
            for ((word, role) in words) if (word in second.text && (role in before || role !in now))
                bad += "$style: « $word » arrives in the Intro 2, the Intro plays $before, the Intro 2 $now"
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    /** UK garage's Intro names the same bricks as the step where the user makes it. */
    @Test
    fun theGarageIntroNamesTheRimAndTheShaker() {
        val said = parts("uk_garage").first { it.id == "map_intro" }.text
        assertTrue(said, "rim" in said && "shaker" in said)
    }
}
