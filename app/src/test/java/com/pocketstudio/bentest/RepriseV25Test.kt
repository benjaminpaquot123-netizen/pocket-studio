package com.pocketstudio.bentest

import androidx.compose.ui.geometry.Rect
import com.pocketstudio.app.journey.Journey
import com.pocketstudio.app.journey.JourneyDriver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * R1 (BenStudio Test v25's « Tout tester » on the Xiaomi, 2026-12-09: 84 of 112 not measured). « t10_rec_tutoa_61 »
 * passed and left the tutos' chooser open, drawn in its own window over the studio; no clean-up ran after a success,
 * and the one after a failure read the studio's tags under the window and took it as ready. 82 tests then failed on
 * « touché sous une autre fenêtre ». After a test that leaves a window open, the next one starts on the studio, clear.
 */
class RepriseV25Test {
    @get:Rule
    val tmp = TemporaryFolder()

    /** The studio, the tutos' chooser in its own window over it, and another dialog the robot knows no tag of. */
    private class Telephone : JourneyDriver, Sonde, Appli {
        var choix = false
        var inconnu = false
        var structure = false
        val clics = ArrayList<String>()
        var retours = 0

        fun couvert() = choix || inconnu

        fun screen(): Set<String> = buildSet {
            addAll(listOf("space_bar", "tab_Mix", "tab_Live", "tab_Structure", "tab_Sons", "tab_Plus", "top_projects", "top_mode", "help_tuto"))
            if (structure) add("structure")
            if (choix) addAll(listOf("tuto_chooser", "tuto_chooser_back", "tuto_under_way", "tuto_style_techno"))
            if (inconnu) addAll(listOf("mystere_dialog", "mystere_ok"))
        }

        override fun count(tag: String, merged: Boolean) = if (tag in screen()) 1 else 0
        override fun bounds(tag: String) = Rect(0f, 0f, 10f, 10f)
        override fun scrollTo(tag: String) = Unit
        override fun tags(pattern: Regex) = screen().filter { pattern.matches(it) }
        override fun idle(ms: Long) = Thread.sleep(minOf(ms, 2))

        override fun click(tag: String) {
            check(tag in screen()) { "nothing tagged $tag" }
            val dessus = (choix && tag.startsWith("tuto_")) || (inconnu && tag.startsWith("mystere_"))
            if (couvert() && !dessus) throw IllegalStateException("touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : $tag")
            clics += tag
            when (tag) {
                "help_tuto" -> choix = true
                "tuto_chooser_back" -> choix = false
                "mystere_ok" -> inconnu = false
                "tab_Structure" -> structure = true
                "tab_Sons", "tab_Mix", "tab_Live" -> structure = false
            }
        }

        override fun lire() = Sonde.Lecture(0, 0.2f, 0f, false, true, false)
        override fun ouvrirStudio() = Unit

        /** The phone's « retour »: the top window closes, as a finger's back gesture would. */
        override fun retour() {
            retours++
            when {
                inconnu -> inconnu = false
                choix -> choix = false
            }
        }

        override fun studioDevant() = true
        override fun export() = Appli.ExportVu(false, emptyList(), null)
        override fun capture(file: File) = false
        override fun demander(question: String, maxMs: Long): Boolean? = null
    }

    private class Banc(val tel: Telephone, val c: Carnet, val remise: Remise, val t10: ScenariosTour10)

    private fun banc(tel: Telephone = Telephone()): Banc {
        val c = Carnet(tmp.newFile())
        val j = Journey(tel)
        val e = EssaiEclair(j, tel, tel, c, tmp.newFolder(), 100, { tel.tags(Regex(".+")) })
        val t10 = ScenariosTour10(
            j, tel, c, ecran = { tel.screen().toList() }, texte = { null },
            auStudio = { e.auStudioPro() }, auChoix = { e.allerAuChoix() }, jouer = { "joue" }, arreter = {},
            retour = { tel.retour() }, orienter = {}, deleguer = { _, g -> "délégué $g" },
            echellePolice = { 1f }, largeurDp = { 360 }, langue = { "fr" }, attenteMs = 200,
        )
        return Banc(tel, c, Remise(j, tel, c, e, couvert = { tel.couvert() }), t10)
    }

    private fun etapes(b: Banc, vararg steps: Pair<String, String>) = steps.map { (name, r) -> Etape(name, name, 120_000) { b.t10.jouerRecette(name, r) } }

    private fun passer(b: Banc, etapes: List<Etape>) {
        Passage(b.c, etapes, crashText = { null }, avant = { e, rate -> b.remise.avantEtape(e.name, rate, b.c.lines()) }).run { }
    }

    private fun feu(c: Carnet, step: String) = c.lines().last { it.step == step && it.kind == Carnet.FEU }.text

    /** The v25 run: a green test leaves the tutos' chooser open; the tests after it are measured, green. */
    @Test
    fun aGreenTestThatLeavesTheTutoChooserOpenDoesNotBringDownTheNextOnes() {
        val b = banc()
        passer(
            b,
            etapes(
                b,
                "tutoa_61" to "tap=help_tuto;vu=tuto_chooser",
                "tutob_57" to "studio;tap=tab_Structure;vu=structure",
                "cma_47" to "studio;tap=tab_Sons;pasvu=structure",
            ),
        )
        assertTrue(feu(b.c, "tutoa_61"), feu(b.c, "tutoa_61").startsWith("vert"))
        assertTrue("the next test: ${feu(b.c, "tutob_57")}", feu(b.c, "tutob_57").startsWith("vert"))
        assertTrue("the one after: ${feu(b.c, "cma_47")}", feu(b.c, "cma_47").startsWith("vert"))
        assertFalse("the chooser is closed", b.tel.choix)
        // Closed as a finger would: by its own « retour » arrow.
        assertTrue(b.tel.clics.contains("tuto_chooser_back"))
        assertTrue(b.c.lines().any { it.kind == Carnet.NOTE && it.text.contains("tuto_chooser") && it.text.contains("refermée") })
    }

    /** The way back after a failure no longer takes the studio's tags read under the chooser for a studio ready. */
    @Test
    fun theWayBackAfterAFailureClosesTheTutoChooser() {
        val b = banc()
        b.tel.choix = true
        b.remise.avantEtape("x", true, emptyList())
        assertFalse(b.tel.choix)
    }

    /** Any other window over the studio (no tag the robot knows): closed by the phone's « retour », and said. */
    @Test
    fun anUnknownWindowOverTheStudioIsClosedByBack() {
        val b = banc()
        b.tel.inconnu = true
        b.remise.avantEtape("x", false, emptyList())
        assertFalse(b.tel.inconnu)
        assertTrue(b.c.lines().any { it.kind == Carnet.NOTE && it.text.contains("fenêtre") && it.text.contains("refermée") })
    }

    /** Nothing over the studio: the clean-up touches nothing, no « retour » that would leave it. */
    @Test
    fun aClearStudioIsLeftAlone() {
        val b = banc()
        b.remise.avantEtape("x", false, emptyList())
        assertEquals(0, b.tel.retours)
        assertTrue(b.tel.clics.isEmpty())
    }
}
