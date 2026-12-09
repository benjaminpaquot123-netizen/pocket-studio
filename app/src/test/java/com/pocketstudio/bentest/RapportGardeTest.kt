package com.pocketstudio.bentest

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** R2 limit (lot R2-bis): a recipe « coupé par la garde » has its own line in rapport.md, never « non concluant ». */
class RapportGardeTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private val etapes = listOf("vert", "garde", "gris").map { Etape(it, "Test $it", 1_000) { "ok" } }
    private val why = "« style:techno » : pire bloc vrai 92 %"

    private fun carnet(): Carnet {
        val c = Carnet(File(tmp.root, "carnet.tsv"))
        c.add(Carnet.DEBUT, "vert"); c.add(Carnet.FEU, "vert", Feu.VERT.mot + ";ok"); c.add(Carnet.REUSSI, "vert", "ok")
        // What Passage writes for the guard's cut (Carnet.add turns the red into grey « coupé par la garde »).
        c.add(Carnet.DEBUT, "garde"); c.add(Carnet.FEU, "garde", Feu.ROUGE.mot + ";$why [écran : tab_Structure]")
        c.add(Carnet.NOTE, "garde", "${Feux.GARDE} : $why"); c.add(Carnet.REUSSI, "garde", "${Feux.GARDE} : $why")
        c.add(Carnet.DEBUT, "gris"); c.add(Carnet.FEU, "gris", Feu.GRIS.mot + ";micro refusé"); c.add(Carnet.REUSSI, "gris", "passée")
        return c
    }

    @Test
    fun theGuardsCutHasItsOwnLine() {
        val lines = carnet().lines()
        val md = Rapport.markdown(lines, etapes, emptyList(), tout = true)
        val row = md.lines().single { it.startsWith("| Test garde |") }
        assertFalse(row, row.contains("non concluant"))
        assertFalse(row, row.contains("🟠"))
        assertTrue(row, row.contains(Feux.GARDE))
        // The real grey keeps its word.
        assertTrue(md.lines().single { it.startsWith("| Test gris |") }.contains("non concluant"))
        assertEquals("1 réussie, 0 ratée, 0 plantage, 1 coupée par la garde, 1 non concluante", Rapport.bilan(lines, etapes).verdict())
        assertEquals("1 vert, 0 orange, 0 rouge, 1 coupée par la garde, 1 non concluante", Rapport.bilanFeux(lines, etapes).verdict())
        val bref = Rapport.enBref(lines, etapes)
        assertTrue(bref.toString(), bref.contains("1 coupé par la garde (la charge du téléphone, pas un bug de l'appli) : Test garde."))
        assertTrue(bref.toString(), bref.contains("1 mis de côté, ce n'est pas l'appli : 1 non concluant."))
    }

    /** Review R2-bis: a CPU-only orange kept by the recipe never hides a grey (unmeasured) end: it stays non concluant. */
    @Test
    fun aKeptCpuOrangeNeverHidesTheGrey() {
        val c = Carnet(File(tmp.root, "c2.tsv"))
        c.add(Carnet.DEBUT, "gris"); c.add(Carnet.FEU, "gris", Feu.ORANGE.mot + ";pire bloc vrai 92 %")
        c.add(Carnet.FEU, "gris", Feu.GRIS.mot + ";aucun projet noté avant"); c.add(Carnet.REUSSI, "gris", "passée")
        val lines = c.lines()
        assertEquals(Feu.GRIS, Rapport.feux(lines, etapes)["gris"])
        assertEquals(1, Rapport.bilan(lines, etapes).nonConcluantes)
        // Another orange beside the grey still shows.
        c.add(Carnet.DEBUT, "vert"); c.add(Carnet.FEU, "vert", Feu.ORANGE.mot + ";lent"); c.add(Carnet.FEU, "vert", Feu.GRIS.mot + ";x"); c.add(Carnet.REUSSI, "vert", "ok")
        assertEquals(Feu.ORANGE, Rapport.feux(c.lines(), etapes)["vert"])
    }
}
