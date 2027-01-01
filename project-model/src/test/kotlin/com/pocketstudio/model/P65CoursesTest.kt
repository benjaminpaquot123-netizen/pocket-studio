package com.pocketstudio.model

import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoStep
import com.pocketstudio.model.tuto.TutoTarget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot P-65: what the courses say and play in « Comprendre les parties », and Acid house's tempo step. */
class P65CoursesTest {
    private fun all(style: String): List<TutoStep> = TutoCourse.of(style)!!.chapters.flatMap { it.steps }
    private fun step(style: String, id: String): TutoStep? = all(style).firstOrNull { it.id == id }

    /** The bricks (roles) that sound in what [step] plays. */
    private fun sounding(style: String, step: TutoStep): Set<String> {
        val target = TutoTarget.of(style)!!
        val p = TutoChecks.example(step, target)!!.after
        val drums = p.drums.lanes.indices.filter { p.drums.lanes[it].hits.isNotEmpty() }.map { TutoChecks.roleOfLane(it, target) }
        val tracks = p.instrumentTracks.filter { it.notes.notes.isNotEmpty() }.map { TutoChecks.roleOf(p, it.id) }
        val acid = if (p.acid.steps.take(p.acid.length).any { it.gate }) listOf("acid") else emptyList()
        return (drums + tracks + acid).filterNotNull().toSet()
    }

    /** The bricks « À toi » keeps when the user makes [part]. */
    private fun kept(style: String, part: String): Set<String> =
        all(style).first { it.check.startsWith("part:$part:") }.keep.split(',').map { it.trim() }.toSet()

    /** The courses whose Drop 2 or Montée was heard from the finished song, with bricks « À toi » takes away. */
    private val cited = listOf(
        "techno", "detroit", "acid_techno", "hard_techno", "industrial_techno", "retro_techno", "acidcore", "trance", "minimal", "gabber",
    )

    private fun differences(id: String, part: String) = cited.mapNotNull { style ->
        val s = step(style, id) ?: return@mapNotNull null
        val heard = sounding(style, s)
        val made = kept(style, part)
        if (heard == made) null else "$style $id: heard only ${heard - made}, made only ${made - heard}"
    }

    /** S-parties-3 « J'écoute le Drop 2 […] : j'entends les mêmes briques que celles que « À toi » me fera garder. » */
    @Test
    fun theDrop2HeardHasTheBricksTheUserKeeps() {
        val bad = differences("map_drop2", "Drop 2")
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    /** S-parties-3 « J'écoute […] la Montée : j'entends les mêmes briques que celles que « À toi » me fera garder. » */
    @Test
    fun theMonteeHeardHasTheBricksTheUserKeeps() {
        val bad = differences("map_montee", "Montée")
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    /** S-tuto3-2 « Tuto techno, Drop 2 : le texte dit ce qui change (sans le Rim), pas « avec toute son énergie ». » */
    @Test
    fun technosDrop2SaysWhatChanges() {
        val said = step("techno", "map_drop2")!!.text
        assertTrue(said, "sans le « Rim »" in said)
        assertFalse(said, "toute son énergie" in said)
    }

    /** S-n11-5 « En Pro, l'étape du tempo d'Acid house garde son explication, avec le bon tempo. » */
    @Test
    fun acidHousesTempoKeepsItsExplanationInPro() {
        val s = all("acid_house").first { it.check == "tempo" }
        val said = s.textFor(TutoLevel.Pro)
        assertEquals(130f, TutoTarget.of("acid_house")!!.style.bpm.toFloat(), 0.01f)
        assertTrue(said, "sur 130 BPM" in said && "Acid Tracks" in said)
        assertFalse(said, "sur 120 BPM" in said)
    }

    /** S-parties-1 « Tuto techno : le Drop 2 et la Fin ont leur étape d'écoute. » */
    @Test
    fun technoHasTheDrop2AndTheFinToHear() {
        for (id in listOf("map_drop2", "map_fin")) {
            val s = step("techno", id)
            assertNotNull("techno has no $id", s)
            assertTrue(s!!.text, s.text.startsWith("Écoute ") && s.listen.isNotEmpty())
        }
    }

    private val words = mapOf(
        "kick" to "kick", "charleys" to "hat", "shaker" to "perc", "percussions" to "perc",
        "mélodie" to "lead", "nappe" to "pad", "accords" to "pad", "basse" to "bass",
    )

    private fun unsaid(style: String): Set<String> {
        val s = step(style, "map_fin")!!
        val named = words.filterKeys { it in s.text }.values.toSet()
        return sounding(style, s) - named - (if ("charleys" in s.text) setOf("open_hat") else emptySet())
    }

    /** S-parties-5 « Tutos […] dubstep : le texte de la Fin nomme tout ce qui reste. » (pop: see the lot's report) */
    @Test
    fun dubstepsFinNamesAllThatIsLeft() = assertEquals(emptySet<String>(), unsaid("dubstep"))

    /** S-parties-4 « J'écoute l'Intro d'un tuto : j'entends les briques que le texte annonce, pas d'autres. » */
    @Test
    fun theIntroPlaysTheBricksItAnnounces() {
        val styles = listOf(
            "reggaeton", "synthwave", "pop", "acid_house", "amapiano", "deep_house", "riddim", "neurofunk",
            "speed_garage", "jungle", "jump_up", "trap", "drill", "phonk", "lofi", "boom_bap",
        )
        val bad = styles.mapNotNull { style ->
            val s = step(style, "map_intro")!!
            val heard = sounding(style, s)
            val made = kept(style, "Intro")
            if (heard == made) null else "$style « ${s.text} »: heard $heard, made $made"
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }
}
