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
 * FABLE-PADS-V20 (BenStudio Test v19, a fresh install): « tout tester » stayed more than four minutes on the pads.
 * Opening Pad Live makes its « Live » project the open one (the install's unused first song goes to the trash); from
 * then on « Continuer » reopens Pad Live, by design, and every way back to the studio waited 30 s for a studio that
 * never came. The phone below behaves as the app does there.
 */
class FablePadsV20Test {
    @get:Rule
    val tmp = TemporaryFolder()

    /** The app as the robot reads it; Pad Live covers everything under it (the robot's driver hides what it covers). */
    private class Telephone(starter: Boolean = true) : JourneyDriver, Sonde, Appli {
        var where = "studio"
        var padlive = false
        var help = false
        var defi = false

        /** The open project, the songs on the disk (never the « Live » project) and whether « Live » exists. */
        var open = "song1"
        val songs = ArrayList(listOf("song1"))
        var live = false

        /** The install's first song, never touched: the app trashes it once another project is open. */
        var unusedStarter: String? = if (starter) "song1" else null

        var padliveDueAt: Long? = null
        var padliveDelayMs = 3_500L
        val clics = ArrayList<String>()
        var created = 0

        private fun openLive() {
            padlive = true
            where = "studio"
            live = true
            open = LIVE
            unusedStarter?.let { songs.remove(it) }
            unusedStarter = null
        }

        private fun land() {
            val due = padliveDueAt ?: return
            if (System.currentTimeMillis() >= due) landNow()
        }

        fun landNow() {
            if (padliveDueAt != null) {
                padliveDueAt = null
                openLive()
            }
        }

        fun screen(): Set<String> {
            land()
            return buildSet {
                if (padlive) {
                    addAll(listOf("padlive", "padlive_back", "padlive_title", "padlive_challenge_open", "help_Pad Live"))
                    if (defi) add("padlive_challenge_dots")
                    if (help) add("help_sheet")
                    return@buildSet
                }
                when (where) {
                    "launch" -> addAll(listOf("launch", "launch_continue", "launch_padlive", "launch_projects"))
                    "projects" -> {
                        addAll(listOf("projects", "projects_back", "project_wizard", "project_new", "project_import"))
                        songs.forEach { add("project_$it") }
                        if (live) add("project_$LIVE")
                    }
                    else -> addAll(listOf("space_bar", "tab_Mix", "tab_Live", "tab_Structure", "tab_Sons", "track_sound_0", "top_projects", "top_mode"))
                }
            }
        }

        private fun closePadLive() {
            padlive = false
            help = false
            defi = false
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
            if (padlive) {
                when (tag) {
                    "padlive_back" -> closePadLive()
                    "help_Pad Live" -> help = true
                    "padlive_challenge_open" -> defi = true
                }
                return
            }
            when {
                tag == "launch_padlive" -> padliveDueAt = System.currentTimeMillis() + padliveDelayMs
                // « Continuer »: the open project where it is played, Pad Live for « Live ».
                tag == "launch_continue" -> { where = "studio"; padlive = open == LIVE }
                tag == "launch_projects" || tag == "top_projects" -> where = "projects"
                tag == "projects_back" -> where = "launch"
                tag.startsWith("project_") && tag.removePrefix("project_").let { it in songs || it == LIVE } -> {
                    open = tag.removePrefix("project_")
                    where = "studio"
                    padlive = open == LIVE
                    if (open != unusedStarter) { unusedStarter?.let { songs.remove(it) }; unusedStarter = null }
                }
            }
        }

        override fun lire() = Sonde.Lecture(0, 0.2f, 0f, false, true, false)
        override fun ouvrirStudio() = Unit

        /** The robot's « retour » goes by the activity's handlers: Pad Live's closes it, even under its help's dialog. */
        override fun retour() {
            when {
                padlive -> closePadLive()
                where == "projects" -> where = "launch"
            }
        }

        override fun studioDevant() = true
        override fun projetLive(): Boolean? = open == LIVE
        override fun chansons(): Set<String>? = songs.toSet()
        override fun creerChanson(): String? {
            created++
            return "song${songs.size + 2}".also { songs += it }
        }

        override fun projetId(): String? = open
        override fun export() = Appli.ExportVu(false, emptyList(), null)
        override fun capture(file: File) = false
        override fun demander(question: String, maxMs: Long): Boolean? = null

        companion object {
            const val LIVE = "live"
        }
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

    private fun v19(code: String) = ScenariosV19.LISTE.first { it.id == "v19_fix_" + code.lowercase().replace(Regex("[^a-z0-9]+"), "_") }.geste!!.removePrefix(ScenariosV19.PREFIXE)

    private fun t10(id: String) = ScenariosTour10.LISTE.first { it.id == "t10_$id" || it.id == "t10_fix_$id" }.geste!!.removePrefix(ScenariosTour10.PREFIXE)

    private fun passer(b: Banc, vararg steps: Pair<String, String>) {
        val etapes = steps.map { (name, r) -> Etape(name, name, 120_000) { b.t10.jouerRecette(name, r) } }
        Passage(b.c, etapes, crashText = { null }, avant = { e, rate ->
            b.tel.landNow()
            b.remise.avantEtape(e.name, rate, b.c.lines())
        }).run { }
    }

    private fun assertReussi(c: Carnet, step: String) {
        val l = c.lines().last { it.step == step && (it.kind == Carnet.REUSSI || it.kind == Carnet.ECHEC) }
        assertEquals("$step : ${l.text}", Carnet.REUSSI, l.kind)
    }

    private val studio = "studio;tap=top_projects;vu=project_wizard"

    /** Défaut 1: the v19 run's first tests on a fresh install, in their order: no wait for a studio that cannot come. */
    @Test(timeout = 60_000)
    fun theChecksAfterPadLiveFindTheStudioOnAFreshInstall() {
        val b = banc(Telephone())
        val start = System.currentTimeMillis()
        passer(b, "lot_aide_2" to v19("LOT-AIDE-2"), "l22" to v19("L22"), "fix_er2" to v19("FIX-ER2"), "n29" to v19("N29"), "suivant" to studio)
        for (s in listOf("lot_aide_2", "l22", "fix_er2", "n29", "suivant")) assertReussi(b.c, s)
        assertFalse("no way back failed", b.c.lines().any { it.kind == Carnet.NOTE && it.text.contains("ratée") })
        assertFalse("Pad Live is closed at the end", b.tel.padlive)
        assertTrue("a song is open, not the Live project", b.tel.open != Telephone.LIVE)
        assertTrue("five tests in well under their time: ${System.currentTimeMillis() - start} ms", System.currentTimeMillis() - start < 40_000)
    }

    /** Défaut 3: « Live » is the only project left (the unused first song went to the trash): a song is made, and opened. */
    @Test(timeout = 60_000)
    fun aSongIsMadeWhenLiveIsTheOnlyProject() {
        val b = banc(Telephone())
        passer(b, "l22" to v19("L22"), "suivant" to studio)
        assertReussi(b.c, "suivant")
        assertEquals(1, b.tel.created)
        assertTrue("the robot says what it did", b.c.lines().any { it.kind == Carnet.NOTE && it.text.contains("Pad Live") && it.text.contains("morceau") })
    }

    /** Défaut 3: with a song already worked on, that song is the one opened again; nothing is created. */
    @Test(timeout = 60_000)
    fun theSongLeftForPadLiveIsOpenedAgain() {
        val tel = Telephone(starter = false).apply { songs += "song2"; open = "song2" }
        val b = banc(tel)
        passer(b, "avant" to studio, "l22" to v19("L22"), "suivant" to studio)
        assertReussi(b.c, "suivant")
        assertEquals("song2", tel.open)
        assertEquals(0, tel.created)
    }

    /** Défaut 3: every Tour 10 check on Pad Live waits for its slow first launch and leaves it closed, the next test in the studio. */
    @Test(timeout = 90_000)
    fun theTour10PadLiveChecksWaitAndClose() {
        for (id in listOf("mo11", "curieux_padlive_retour", "confirme_padlive_defi")) {
            val b = banc(Telephone())
            passer(b, id to t10(id), "suivant" to studio)
            assertReussi(b.c, id)
            assertReussi(b.c, "suivant")
            assertFalse("$id: Pad Live is closed at the end", b.tel.padlive)
            assertFalse("$id: no clean-up was needed", b.c.lines().any { it.kind == Carnet.NOTE && (it.text.contains("resté ouvert") || it.text.contains("ratée")) })
        }
    }

    private fun etapes(vararg names: String, work: (String) -> String = { "ok" }) = names.map { n -> Etape(n, n, 60_000) { work(n) } }

    private fun joues(c: Carnet, from: Int = 0) = c.lines().drop(from).filter { it.kind == Carnet.DEBUT }.map { it.step }

    /** Défaut 2: a test the robot failed is played again once, after the tests never played, not first at the restart. */
    @Test
    fun aTestFailedByTheRobotComesBackAfterTheFreshOnes() {
        val c = Carnet(tmp.newFile())
        c.add(Carnet.DEBUT, "a"); c.add(Carnet.REUSSI, "a", "ok")
        c.add(Carnet.DEBUT, "b"); c.add(Carnet.ECHEC, "b", "padlive_title touché sous une autre fenêtre")
        val p = Passage(c, etapes("a", "b", "c", "d", Retest.DERNIERE), crashText = { null })
        assertEquals(listOf("c", "d", "b", Retest.DERNIERE), p.remaining().map { it.name })
        val from = c.lines().size
        p.run { }
        assertEquals(listOf("c", "d", "b", Retest.DERNIERE), joues(c, from))
    }

    /** Défaut 2: a test cut by a restart (the owner closed the app in it) is not the one the new run opens with. */
    @Test
    fun aTestCutByARestartIsNotPlayedTwiceInARow() {
        val c = Carnet(tmp.newFile())
        c.add(Carnet.DEBUT, "a"); c.add(Carnet.REUSSI, "a", "ok")
        c.add(Carnet.DEBUT, "b"); c.add(Carnet.FAUSSE, "b", "sortie de l'appli")
        val from = c.lines().size
        Passage(c, etapes("a", "b", "c", "d"), crashText = { null }).run { }
        assertEquals(listOf("c", "d", "b"), joues(c, from))
    }

    /** Review: the opening step every other one needs stays first when it has to be played again. */
    @Test
    fun theOpeningStepCutByARestartStillComesFirst() {
        val pre = Retest.PREALABLES.first()
        val c = Carnet(tmp.newFile())
        c.add(Carnet.DEBUT, pre); c.add(Carnet.FAUSSE, pre, "sortie de l'appli")
        val p = Passage(c, etapes(pre, "a", "b", Retest.DERNIERE), crashText = { null })
        assertEquals(listOf(pre, "a", "b", Retest.DERNIERE), p.remaining().map { it.name })
    }

    /** Défaut 2: « tout tester » never plays the same screen's check twice in a row at its start (Pad Live twice in v19). */
    @Test
    fun theFirstChecksOfToutTesterChangeScreenEachTime() {
        fun ecran(s: Scenarios.Scenario): String {
            val g = s.geste.orEmpty()
            return when {
                "launch_padlive" in g -> "padlive"
                "top_projects" in g -> "projets"
                "tab_Sons" in g -> "sons"
                else -> "structure"
            }
        }
        val screens = ScenariosV19.CONTROLES.map(::ecran)
        assertTrue("two checks in a row on one screen: $screens", screens.zipWithNext().none { (a, b) -> a == b })
        assertTrue("at least three screens in the first four checks: $screens", screens.take(4).toSet().size >= 3)
    }
}
