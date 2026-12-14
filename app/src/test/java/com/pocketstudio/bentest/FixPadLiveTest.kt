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
 * FIX-PADLIVE (BenStudio Test v19, Xiaomi, Android 17): « Pad Live » opened late on its first launch, after the check
 * gave up on its title; it then stayed open over the studio, whose tags the robot still read, and every test after
 * it failed (« project_wizard », « projects » … introuvables). Each test now starts from a known screen.
 */
class FixPadLiveTest {
    @get:Rule
    val tmp = TemporaryFolder()

    /**
     * The app as the robot reads it: « Que veux-tu faire ? », Mes projets, the studio, and Pad Live drawn over them
     * in the same window. The screen under Pad Live keeps its tags, but a touch on it does nothing.
     */
    private class Telephone : JourneyDriver, Sonde, Appli {
        var where = "studio"
        var padlive = false
        var help = false

        /** Pad Live's open asked for, landing [padliveDelayMs] after the touch. */
        var padliveDueAt: Long? = null
        var padliveDelayMs = 3_500L

        /** A screen that answers no touch until « retour » (a stuck screen the robot cannot name). */
        var frozen = false
        val clics = ArrayList<String>()
        var backs = 0

        private fun land() {
            val due = padliveDueAt ?: return
            if (System.currentTimeMillis() >= due) {
                padliveDueAt = null
                padlive = true
            }
        }

        /** The late Pad Live lands now (the phone took its time between two tests). */
        fun landNow() {
            if (padliveDueAt != null) {
                padliveDueAt = null
                padlive = true
            }
        }

        private val padliveTags = listOf("padlive", "padlive_back", "padlive_title", "help_Pad Live")

        fun screen(): Set<String> {
            land()
            return buildSet {
                when (where) {
                    "launch" -> addAll(listOf("launch", "launch_continue", "launch_padlive"))
                    "projects" -> addAll(listOf("projects", "projects_back", "project_wizard", "project_new", "project_import"))
                    else -> addAll(listOf("space_bar", "tab_Mix", "tab_Live", "tab_Structure", "top_projects", "top_mode"))
                }
                if (padlive) {
                    addAll(padliveTags)
                    if (help) add("help_sheet")
                }
            }
        }

        private fun closePadLive() {
            padlive = false
            help = false
            where = "launch"
        }

        override fun count(tag: String, merged: Boolean) = if (tag in screen()) 1 else 0
        override fun bounds(tag: String) = Rect(0f, 0f, 10f, 10f)
        override fun scrollTo(tag: String) = Unit
        override fun tags(pattern: Regex) = screen().filter { pattern.matches(it) }
        override fun idle(ms: Long) {
            land()
            Thread.sleep(minOf(ms, 2))
        }

        override fun click(tag: String) {
            check(tag in screen()) { "nothing tagged $tag" }
            clics += tag
            if (frozen) return
            if (padlive) {
                when (tag) {
                    "padlive_back" -> closePadLive()
                    "help_Pad Live" -> help = true
                }
                // Under Pad Live: the studio's tags are read, a touch on them reaches nothing.
                return
            }
            when (tag) {
                "launch_padlive" -> padliveDueAt = System.currentTimeMillis() + padliveDelayMs
                "launch_continue" -> where = "studio"
                "top_projects" -> where = "projects"
                "projects_back" -> where = "launch"
                "tab_Structure", "tab_Mix", "tab_Live" -> Unit
            }
        }

        override fun lire() = Sonde.Lecture(0, 0.2f, 0f, false, true, false)
        override fun ouvrirStudio() = Unit
        override fun retour() {
            backs++
            when {
                frozen -> { frozen = false; where = "launch" }
                help -> help = false
                padlive -> closePadLive()
                where == "projects" -> where = "launch"
            }
        }

        override fun studioDevant() = true
        override fun export() = Appli.ExportVu(false, emptyList(), null)
        override fun capture(file: File) = false
        override fun demander(question: String, maxMs: Long): Boolean? = null
    }

    private class Banc(val tel: Telephone, val c: Carnet, val remise: Remise, val t10: ScenariosTour10)

    private fun banc(tel: Telephone, attenteMs: Long = 3_000): Banc {
        val c = Carnet(tmp.newFile())
        val j = Journey(tel)
        val e = EssaiEclair(j, tel, tel, c, tmp.newFolder(), 100, { tel.tags(Regex(".+")) })
        val t10 = ScenariosTour10(
            j, tel, c, ecran = { tel.screen().toList() }, texte = { null },
            auStudio = { e.auStudioPro() }, auChoix = { e.allerAuChoix() }, jouer = { "joue" }, arreter = {},
            retour = { tel.retour() }, orienter = {}, deleguer = { _, g -> "délégué $g" },
            echellePolice = { 2f }, largeurDp = { 360 }, langue = { "fr" }, attenteMs = attenteMs,
        )
        return Banc(tel, c, Remise(j, tel, c, e), t10)
    }

    private fun recette(code: String) = ScenariosV19.LISTE.first { it.id == "v19_fix_" + code.lowercase().replace(Regex("[^a-z0-9]+"), "_") }.geste!!.removePrefix(ScenariosV19.PREFIXE)

    /** Plays [steps] (name to recipe) as the robot does: the way back before each one, the late screen landed before it. */
    private fun passer(b: Banc, vararg steps: Pair<String, String>) {
        val etapes = steps.map { (name, r) -> Etape(name, name, 120_000) { b.t10.jouerRecette(name, r) } }
        Passage(b.c, etapes, crashText = { null }, avant = { e, rate ->
            b.tel.landNow()
            b.remise.avantEtape(e.name, rate, b.c.lines())
        }).run { }
    }

    private fun fin(c: Carnet, step: String) = c.lines().last { it.step == step && (it.kind == Carnet.REUSSI || it.kind == Carnet.ECHEC) }

    private fun assertReussi(c: Carnet, step: String) {
        val l = fin(c, step)
        assertEquals("$step : ${l.text}", Carnet.REUSSI, l.kind)
    }

    /** Défauts 1 et 2: the late Pad Live (and the studio read under it) never fails « Mes projets couché » after it. */
    @Test
    fun aLatePadLiveDoesNotStayOpenForTheNextTest() {
        val b = banc(Telephone())
        passer(b, "lot_aide_2" to recette("LOT-AIDE-2"), "fix_er2" to recette("FIX-ER2"))
        assertReussi(b.c, "fix_er2")
        assertFalse("Pad Live is closed at the end", b.tel.padlive)
    }

    /** Défaut 3: LOT-AIDE-2 and L22 wait for Pad Live's slow first launch, then close it. */
    @Test
    fun padLiveChecksWaitForItsSlowFirstLaunchAndCloseIt() {
        for (code in listOf("LOT-AIDE-2", "L22")) {
            val b = banc(Telephone())
            passer(b, code to recette(code))
            assertReussi(b.c, code)
            assertFalse("$code: Pad Live is closed at the end", b.tel.padlive)
        }
    }

    /** Défaut 1, whatever the screen: a check that gave up too soon, its screen landed after it, the next one starts clean. */
    @Test
    fun aScreenOpenedLateIsClosedBeforeTheNextTestEvenAfterASuccess() {
        val b = banc(Telephone(), attenteMs = 50)
        b.tel.padliveDelayMs = 60_000
        passer(b, "ouvre" to "choix;tap=launch_padlive", "suivant" to "studio;tap=top_projects;vu=project_wizard")
        assertReussi(b.c, "ouvre")
        assertReussi(b.c, "suivant")
    }

    /** Défaut 1, after a success: Pad Live's ← goes home, so the next test (no « studio » first) still finds the studio. */
    @Test
    fun aLatePadLiveClosedByTheRobotLeavesTheStudioInFront() {
        val b = banc(Telephone(), attenteMs = 50)
        b.tel.padliveDelayMs = 60_000
        passer(b, "ouvre" to "choix;tap=launch_padlive", "suivant" to "tap=top_projects;vu=project_wizard")
        assertReussi(b.c, "ouvre")
        assertReussi(b.c, "suivant")
        assertTrue("the closing is noted", b.c.lines().any { it.kind == Carnet.NOTE && it.text.contains("resté ouvert") })
    }

    /** Défaut 4, once: the reset is not done again before every test while the same target keeps missing. */
    @Test
    fun aCascadeResetsOnlyOnce() {
        val b = banc(Telephone(), attenteMs = 50)
        val rate = "vu=nowhere"
        passer(b, "a" to rate, "b" to rate, "c" to rate, "d" to rate, "e" to rate)
        assertEquals(1, b.c.lines().count { it.kind == Carnet.NOTE && it.text.startsWith("remise à zéro") })
    }

    /** Défaut 4: the same target missing three tests in a row starts everything again (back to the studio). */
    @Test
    fun aCascadeOfTheSameMissingTargetResetsTheApp() {
        val b = banc(Telephone(), attenteMs = 50)
        b.tel.frozen = true
        val rate = "studio;tap=top_projects;vu=projects"
        passer(b, "a" to rate, "b" to rate, "c" to rate, "d" to rate)
        assertEquals(Carnet.ECHEC, fin(b.c, "c").kind)
        assertReussi(b.c, "d")
        assertTrue("the reset is noted", b.c.lines().any { it.step == "d" && it.kind == Carnet.NOTE && it.text.contains("remise à zéro") })
    }
}
