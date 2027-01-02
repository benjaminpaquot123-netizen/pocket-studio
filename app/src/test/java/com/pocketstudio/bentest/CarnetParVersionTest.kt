package com.pocketstudio.bentest

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * Robot R1 (D2, D22): after an update the report counts only what the new version played, the logbook of before
 * kept apart in the zip; each failure, crash and « non concluant » says its version and date; what was not played
 * again today goes under « Passages d'avant, pas rejoués » and never in the verdict; a pick-up stays the same run.
 */
class CarnetParVersionTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private var now = 1_765_000_000_000L
    private val clock = { now += 1_000; now }
    private fun dir() = File(tmp.root, "bentest")
    private fun ouvrir(v: String) = Carnet.ouvrir(dir(), v, clock = clock)
    private fun steps(vararg names: String, failing: String? = null) = names.map { n ->
        Etape(n, "Étape $n", 10_000) { if (n == failing) error("$n a raté") else "$n vu" }
    }

    @Test
    fun aLogbookOfAnotherVersionIsKeptApart() {
        val c = ouvrir("0.4.1")
        c.nouveauPassage("0.4.1")
        Passage(c, steps("a", "b", failing = "b"), clock = clock).run()
        val d = ouvrir("0.4.2")
        assertEquals("the new version starts empty", emptyList<Carnet.Ligne>(), d.lines())
        val avant = File(dir(), Carnet.AVANT)
        assertTrue("the old logbook kept apart", avant.isFile && avant.readText().contains("b a raté"))
        assertTrue(d.anciennes().any { it.step == "b" && it.kind == Carnet.ECHEC })
        // Opened again by the same version: nothing moves.
        d.nouveauPassage("0.4.2")
        Passage(d, steps("a"), clock = clock).run()
        assertTrue(ouvrir("0.4.2").lines().any { it.step == "a" && it.kind == Carnet.REUSSI })
        val md = Rapport.markdown(d.lines(), steps("a", "b"), listOf("Version" to "0.4.2"), avant = d.anciennes())
        assertTrue(md, md.contains("Passage : version 0.4.2"))
        assertTrue(md, md.contains("## Passages d'avant, pas rejoués"))
        val old = md.lines().single { it.contains("Étape b") && it.startsWith("- ") }
        assertTrue(old, old.contains("❌") && old.contains("version 0.4.1") && Regex("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}").containsMatchIn(old))
        assertFalse("the old failure is not in the verdict: $md", md.contains("1 ratée"))
    }

    @Test
    fun aLogbookWithNoVersionIsKeptApartAsUnknown() {
        Carnet(File(dir(), "carnet.tsv"), clock).add(Carnet.PLANTAGE, "x", "boum")
        val c = ouvrir("0.4.2")
        assertEquals(emptyList<Carnet.Ligne>(), c.lines())
        val md = Rapport.markdown(c.lines(), steps("x"), emptyList(), avant = c.anciennes())
        assertTrue(md, md.lines().any { it.startsWith("- 💥 plantage") && it.contains("version ?") })
    }

    @Test
    fun theVerdictOfTodayIsTheSecondRunAlone() {
        val c = ouvrir("0.4.1")
        c.nouveauPassage("0.4.1")
        Passage(c, steps("a", "b", "c", failing = "b"), clock = clock).run()
        c.nouveauPassage("0.4.1")
        val rapide = steps("a", "c")
        Passage(c, rapide, clock = clock).run()
        assertTrue("only the second run's lines", c.lines().none { it.step == "b" })
        val md = Rapport.markdown(c.lines(), rapide, emptyList(), avant = c.anciennes())
        assertTrue(md, md.contains("**Verdict : 2 réussies, 0 ratée, 0 plantage**"))
        assertTrue(md, md.lines().any { it.startsWith("- ❌ ratée · b") && it.contains("version 0.4.1") })
        // A step played again today leaves the old section.
        assertFalse(md, md.lines().any { it.startsWith("- ") && it.contains("· Étape a ·") })
    }

    @Test
    fun aPickUpAfterACloseIsTheSameRun() {
        val c = ouvrir("0.4.1")
        c.nouveauPassage("0.4.1")
        c.add(Carnet.DEBUT, "a")
        // The app closed in « a » then opened again: no new run, the same version.
        val again = ouvrir("0.4.1")
        Passage(again, steps("a", "b"), clock = clock).run()
        val lines = again.lines()
        assertEquals(Carnet.PASSAGE, lines.first().kind)
        assertEquals(1, again.toutes().count { it.kind == Carnet.PASSAGE })
        assertTrue(lines.any { it.step == "b" && it.kind == Carnet.REUSSI })
        assertEquals(emptyList<Carnet.Ligne>(), again.anciennes())
    }

    @Test
    fun theChecklistCountsTheAnswersOfThisVersionOnly() {
        val f = File(dir(), "recette.tsv")
        val ids = RecetteReprise.CONTROLES.map { it.id }
        Recette.Carnet(f, "0.4.1", clock).noter(ids[0], Recette.Reponse.NON)
        Recette.Carnet(f, "0.4.2", clock).noter(ids[1], Recette.Reponse.OUI)
        val r = Recette.rapport(Recette.Carnet(f, "0.4.2").lire(), version = "0.4.2")!!
        assertTrue(r, r.contains("1 ✅, 0 ❌"))
        val old = r.substringAfter("## Passages d'avant, pas rejoués")
        assertTrue(r, old != r && old.contains(ids[0]) && old.contains("version 0.4.1"))
        // Answered again today: no longer an old one.
        Recette.Carnet(f, "0.4.2", clock).noter(ids[0], Recette.Reponse.NON, "toujours")
        val r2 = Recette.rapport(Recette.Carnet(f, "0.4.2").lire(), version = "0.4.2")!!
        assertFalse(r2, r2.contains("Passages d'avant"))
        assertTrue(r2, r2.lines().any { it.contains(ids[0]) && it.contains("❌") && it.contains("version 0.4.2") })
    }

    @Test
    fun aStepCutByANewRunOrAnUpdateStaysListed() {
        val c = ouvrir("0.4.1")
        c.nouveauPassage("0.4.1")
        c.add(Carnet.DEBUT, "a")
        // The app died in « a », then a button of the menu began a new run.
        c.nouveauPassage("0.4.1")
        Passage(c, steps("b"), clock = clock).run()
        val md = Rapport.markdown(c.lines(), steps("a", "b"), emptyList(), avant = c.anciennes())
        assertTrue(md, md.lines().any { it.startsWith("- ⚪ non concluant · Étape a") && it.contains("version 0.4.1") })
        // Two updates before a report: both logbooks kept.
        ouvrir("0.4.2").apply { nouveauPassage("0.4.2"); add(Carnet.DEBUT, "c") }
        val e = ouvrir("0.4.3")
        val versions = e.anciennes().filter { it.kind == Carnet.PASSAGE }.map { it.text }.toSet()
        assertEquals(setOf("0.4.1", "0.4.2"), versions)
    }

    @Test
    fun onlyOldAnswersOkMakeNoChecklistReport() {
        val f = File(dir(), "recette.tsv")
        Recette.Carnet(f, "0.4.1", clock).noter(RecetteReprise.CONTROLES[0].id, Recette.Reponse.OUI)
        assertEquals(null, Recette.rapport(Recette.Carnet(f, "0.4.2").lire(), version = "0.4.2"))
    }
}
