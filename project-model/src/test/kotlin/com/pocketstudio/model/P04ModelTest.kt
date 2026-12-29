package com.pocketstudio.model

import com.pocketstudio.model.StarterWizard.Part
import com.pocketstudio.model.StarterWizard.Role
import com.pocketstudio.model.StarterWizard.ScenePlan
import com.pocketstudio.model.StarterWizard.Style
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot P-04: what the assistant says of a song (its sections, what they play, its texts) is what the song holds. */
class P04ModelTest {
    private fun rolesOf(style: Style) = StarterWizard.withBody(style).lines.filter { !it.off }.map { it.role }.toSet()

    /** The plans a beginner can reach from [style]: as advised, then each line, each part or the 303 left out, then no part, then every part. */
    private fun plans(style: Style): Map<String, ScenePlan> {
        val roles = rolesOf(style)
        val parts = StarterWizard.defaultParts(style)
        val acid = style.melody.acid != null
        fun plan(r: Set<Role> = roles, p: Set<Part> = parts, a: Boolean = acid) = StarterWizard.planFor(style, r, p, a)
        return mapOf("advised" to plan(), "no part" to plan(p = emptySet()), "every part" to plan(p = Part.entries.toSet()), "no 303" to plan(a = false), "no drum" to plan(r = emptySet())) +
            roles.associate { "without ${it.id}" to plan(r = roles - it) } + parts.associate { "without ${it.id}" to plan(p = parts - it) }
    }

    /** What each section's words name, and whether it plays there. */
    private fun wrong(plan: ScenePlan, index: Int): List<String> {
        fun line(vararg r: Role) = r.any { index in plan.lines[it].orEmpty() }
        fun part(p: Part) = index in plan.parts[p].orEmpty()
        val bass = part(Part.Bass) || line(Role.Bass808)
        // « sans kick ni basse », « sans accords », « la basse attend le Drop » say what is absent.
        val words = plan.roleKey(index)
        val named = words.replace(Regex("sans kick ni basse|sans kick|sans accords|la basse attend le Drop"), "")
        val out = ArrayList<String>()
        if ("batterie" in named && plan.lines.values.none { index in it }) out += "batterie"
        if ("basse" in named && !bass) out += "basse"
        if ("kick" in named && !line(Role.Kick)) out += "kick"
        if ("ambiance" in named && !part(Part.Pad)) out += "ambiance"
        if ("accords" in named && !part(Part.Pad)) out += "accords"
        if ("mélodie" in named && !part(Part.Lead)) out += "mélodie"
        if ("303" in named && index !in plan.acid) out += "303"
        if ("charleys" in named && !line(Role.Hat, Role.OpenHat)) out += "charleys"
        if ("caisse claire" in named && plan.rollLine != Role.Snare) out += "caisse claire"
        if ("sans accords" in words && part(Part.Pad)) out += "sans accords"
        if ("ni basse" in words && bass) out += "ni basse"
        if ("sans kick" in words && line(Role.Kick)) out += "sans kick"
        if ("attend le Drop" in words && (bass || 2 !in plan.parts[Part.Bass].orEmpty() + plan.lines[Role.Bass808].orEmpty())) out += "attend le Drop"
        return out
    }

    /** V2-211: « Je lis le nom d'une partie : il ne cite que des pistes qui y jouent. » */
    @Test
    fun aSectionNamesOnlyWhatPlaysInIt() {
        val faults = StarterWizard.STYLES.flatMap { style ->
            plans(style).filterValues { !it.isEmpty }.flatMap { (how, plan) ->
                (0 until plan.count).mapNotNull { i -> wrong(plan, i).takeIf { it.isNotEmpty() }?.let { "${style.id} $how, ${plan.labels[i]} « ${plan.roleKey(i)} »: $it" } }
            }
        }
        assertEquals(faults.take(40).joinToString("\n"), 0, faults.size)
    }

    /** V2-211's control: the words that were right stay (the groove with its bass, the gabber's Montée). */
    @Test
    fun theWordsThatWereRightStay() {
        fun role(id: String, index: Int) = StarterWizard.style(id)!!.let { plans(it).getValue("advised").roleKey(index) }
        assertEquals("le groove, avec la basse", role("house", 1))
        assertEquals("la batterie et l'ambiance pour démarrer", role("dnb", 0))
        assertEquals("tout tombe d'un coup : le kick et la basse", role("dnb", 2))
        assertEquals("la 303 seule, son filtre s'ouvre", role("acidcore", 0))
    }

    /** V2-408: « Le plan de mon morceau est celui du résumé. »: the song's scenes, copies counted once, are the summary's sections. */
    @Test
    fun theSummarysPlanIsTheSongs() {
        for (style in StarterWizard.STYLES) {
            val parts = StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style, emptyList()).first() }
            val roles = rolesOf(style)
            val song = StarterWizard.build(style, roles.associateWith { null }, style.melody.mood, parts)
            val labels = song.song.map { song.allScenes[it.scene].label }
            val sections = labels.map { it.replace(Regex(""" \d+$"""), "") }
            val made = sections.filterIndexed { i, s -> i == 0 || sections[i - 1] != s }
            val plan = StarterWizard.planFor(style, roles, parts.keys, style.melody.acid != null)
            assertEquals(style.id, made, StarterWizard.songSectionTitles(style, plan))
        }
    }

    /** V2-183: « Je lis le texte d'une étape : l'instrument qu'il annonce est bien celui proposé. » */
    @Test
    fun theAfrobeatsMelodyIsSaidWithItsInstrument() {
        val style = StarterWizard.style("afrobeats")!!
        val tip = style.melody.tips.getValue(Part.Lead)
        assertEquals("Marimba", StarterWizard.soundsFor(Part.Lead, style, emptyList()).first().name)
        assertTrue(tip, "marimba" in tip.lowercase() && "guitare" !in tip.lowercase())
    }

    /** V1-175: « La description de Gabber ne dit plus « le plus rapide » tant qu'un autre style va plus vite. » */
    @Test
    fun noStyleSaysItIsTheFastestWhileAnotherIsFaster() {
        val top = StarterWizard.STYLES.maxOf { it.bpm }
        val wrong = StarterWizard.STYLES.filter { "le plus rapide" in it.description && it.bpm < top }.map { "${it.id} ${it.bpm} < $top" }
        assertEquals(emptyList<String>(), wrong)
    }
}
