package com.pocketstudio.bentest

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** BenStudio Test v18 (Benjamin's « Tout tester » on v16/v17, 82 tests of 240, 2026-12-04). */
class V18BenTestTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private fun l(kind: String, step: String, text: String = "") = Carnet.Ligne(0, kind, step, text)

    /** W1: with every scenario in the list (the robot's « Tout tester » with a retest), each control is its real one, once. */
    @Test
    fun aFixControlAlwaysPlaysItsRealScenario() {
        val tout = listOf("ouverture", "accueil", "styles", Retest.DERNIERE).map { Etape(it, it, 1_000) { "ok" } }
        val reels = Scenarios.liste(Scenarios.TOUS).map { s -> Etape(s.id, s.label, s.maxMs) { "vrai" } }
        val all = Retest.avecScenarios(tout, reels)
        val names = all.map { it.name }
        assertEquals("no step twice", names.size, names.toSet().size)
        val controles = (ScenariosV15.LISTE + ScenariosV16.LISTE + ScenariosTour10.LISTE).map { it.id }
        val chosen = Retest.choisir(all, controles.toSet())
        assertEquals(chosen.map { it.name }.size, chosen.map { it.name }.toSet().size)
        for (e in chosen.filter { it.name in controles }) assertEquals(e.name, "vrai", e.work(0))
        // The fix controls Benjamin saw fail in 0 s are all there, before the rest.
        assertTrue(ScenariosV15.LISTE.all { s -> chosen.any { it.name == s.id } })
        assertTrue(ScenariosV16.LISTE.all { s -> chosen.any { it.name == s.id } })
    }

    /** W1: with only the names (the home's list), a control missing from the scenarios still gets its stand-in, once. */
    @Test
    fun standInsComeOnlyForControlsNotInTheList() {
        val tout = listOf("ouverture", Retest.DERNIERE).map { Etape(it, it, 1_000) { "ok" } }
        val all = Retest.avecScenarios(tout, emptyList())
        val names = all.map { it.name }
        assertEquals(names.size, names.toSet().size)
        assertTrue((ScenariosV15.LISTE + ScenariosV16.LISTE + ScenariosTour10.LISTE).all { s -> s.id in names })
    }

    /** W2 and W3: before each test the robot hears it, with whether the previous one failed (it then goes back to a known screen). */
    @Test
    fun eachTestIsPrecededByTheRobotsCleanUpAfterAFailure() {
        val heard = mutableListOf<Pair<String, Boolean>>()
        val steps = listOf(
            Etape("a", "a", 10_000) { "ok" },
            Etape("b", "b", 10_000) { error("nothing tagged tab_Structure after 15000 ms") },
            Etape("c", "c", 10_000) { "ok" },
        )
        Passage(Carnet(File(tmp.root, "c.tsv")), steps, avant = { e, rate -> heard += e.name to rate }).run()
        assertEquals(listOf("a" to false, "b" to false, "c" to true), heard)
    }

    /** W3: a test that crashed (noted at the restart) is followed by the clean-up too. */
    @Test
    fun aCrashIsFollowedByTheCleanUp() {
        val c = Carnet(File(tmp.root, "c.tsv"))
        c.add(Carnet.DEBUT, "a")
        val heard = mutableListOf<Pair<String, Boolean>>()
        Passage(c, listOf(Etape("a", "a", 10_000) { "ok" }, Etape("b", "b", 10_000) { "ok" }), avant = { e, rate -> heard += e.name to rate }).run()
        assertEquals(listOf("b" to true), heard)
    }

    /** W4: a crash with nothing read from the app still says why (the app killed with no reason read, at least). */
    @Test
    fun aCrashAlwaysNotesItsReason() {
        val c = Carnet(File(tmp.root, "c.tsv"))
        c.add(Carnet.DEBUT, "fuite_memoire")
        Passage(c, listOf(Etape("fuite_memoire", "Fuite", 10_000) { "ok" }), crashText = { null }).recover()
        val crash = c.lines().single { it.kind == Carnet.PLANTAGE }
        assertEquals(Reprise.APPLI_TUEE, crash.text)
        // Android's reason when it gave one.
        val c2 = Carnet(File(tmp.root, "c2.tsv"))
        c2.add(Carnet.DEBUT, "images_temoin")
        Passage(c2, listOf(Etape("images_temoin", "Images", 10_000) { "ok" }), crashText = { null }, raisonPlantage = { "tuée par Android : mémoire basse" }).recover()
        assertEquals("tuée par Android : mémoire basse", c2.lines().single { it.kind == Carnet.PLANTAGE }.text)
        assertTrue(Rapport.markdown(c2.lines(), listOf(Etape("images_temoin", "Images", 1) { "" }), emptyList(), tout = true).contains("mémoire basse"))
    }

    @Test
    fun androidsExitReasonsReadInFrench() {
        assertTrue(Reprise.raisonSortie(3, 0, null).contains("mémoire"))
        assertTrue(Reprise.raisonSortie(4, 0, "boom").contains("plantage"))
        assertTrue(Reprise.raisonSortie(6, 0, null).contains("ne répondait plus"))
        assertTrue(Reprise.raisonSortie(2, 9, null).contains("signal 9"))
        assertTrue(Reprise.raisonSortie(42, 0, null).isNotBlank())
    }

    /** W5: at the restart, a passed test is not played again; one failed by the robot is, once; a real failure stays. */
    @Test
    fun theRobotsOwnFailuresArePlayedAgainOnce() {
        val c = Carnet(File(tmp.root, "c.tsv"))
        val names = listOf("ok", "liste", "fenetre", "vraie", "cascade", "plante", "neuf")
        c.add(Carnet.DEBUT, "ok"); c.add(Carnet.REUSSI, "ok")
        c.add(Carnet.DEBUT, "liste"); c.add(Carnet.ECHEC, "liste", "contrôle joué hors de sa liste")
        c.add(Carnet.DEBUT, "fenetre"); c.add(Carnet.ECHEC, "fenetre", "touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : launch_new")
        c.add(Carnet.DEBUT, "vraie"); c.add(Carnet.ECHEC, "vraie", "la piste n'a pas été ajoutée")
        c.add(Carnet.DEBUT, "cascade"); c.add(Carnet.ECHEC, "cascade", "nothing tagged tab_Structure after 15000 ms")
        c.add(Carnet.DEBUT, "plante"); c.add(Carnet.PLANTAGE, "plante", "")
        val played = mutableListOf<String>()
        val steps = names.map { n -> Etape(n, n, 10_000) { played += n; if (n == "fenetre") error("touché sous une autre fenêtre : x") else "ok" } }
        val p = Progression.de(c.lines(), steps)
        assertEquals(2, p.joues)
        assertEquals(4, p.aRejouer)
        assertEquals("2 déjà faits, 4 à rejouer", p.accueil())
        Passage(c, steps).run()
        assertEquals(listOf("liste", "fenetre", "cascade", "plante", "neuf"), played)
        // « fenetre » failed again for the robot: counted now, never a third time.
        played.clear()
        Passage(c, steps).run()
        assertEquals(emptyList<String>(), played)
        val after = Progression.de(c.lines(), steps)
        assertEquals(7, after.joues)
        assertEquals(0, after.aRejouer)
    }

    /** W5: a test played again for the robot whose replay crashed is a crash, not its old robot failure. */
    @Test
    fun aCrashDuringARobotReplayIsCounted() {
        val c = Carnet(File(tmp.root, "c.tsv"))
        c.add(Carnet.DEBUT, "x"); c.add(Carnet.ECHEC, "x", "contrôle joué hors de sa liste")
        c.add(Carnet.NOTE, "x", Reprise.REJOUEE_ROBOT); c.add(Carnet.DEBUT, "x")
        val p = Passage(c, listOf(Etape("x", "x", 10_000) { "ok" }), crashText = { null })
        assertEquals(listOf("x"), p.recover())
        assertEquals(Carnet.PLANTAGE, c.lines().last { it.step == "x" && it.kind != Carnet.NOTE }.kind)
        assertTrue(p.remaining().isEmpty())
    }

    /** W3: the clean-up comes before the test is armed (its time is its own). */
    @Test
    fun theCleanUpComesBeforeTheTestIsArmed() {
        val order = mutableListOf<String>()
        Passage(Carnet(File(tmp.root, "c.tsv")), listOf(Etape("a", "a", 10_000) { "ok" }), avant = { _, _ -> order += "avant" }).run { order += "arme" }
        assertEquals(listOf("avant", "arme"), order)
    }

    /** W5: a « nothing tagged » after a test that passed is the app's own failure, not a cascade. */
    @Test
    fun aMissingMarkAfterAPassIsARealFailure() {
        val lines = listOf(
            l(Carnet.DEBUT, "a"), l(Carnet.REUSSI, "a"),
            l(Carnet.DEBUT, "b"), l(Carnet.ECHEC, "b", "nothing tagged mix_panel after 15000 ms"),
        )
        assertFalse(Reprise.causeRobot(lines, "b"))
        assertTrue(Reprise.aRejouer(lines, listOf("a", "b")).isEmpty())
    }

    @Test
    fun theHomeSaysHowManyAreDone() {
        val steps = listOf("a", "b").map { Etape(it, it, 1) { "" } }
        assertEquals("1 déjà fait, 0 à rejouer", Progression.de(listOf(l(Carnet.DEBUT, "a"), l(Carnet.REUSSI, "a")), steps).accueil())
    }

    /** W6: v18 installs over v17; its changelog in five lines, with a fresh Kaamelott line. */
    @Test
    fun versionAndChangelog() {
        val gradle = listOf(File("build.gradle.kts"), File("app/build.gradle.kts")).first { it.isFile && it.readText().contains("benTest") }.readText()
        assertTrue(gradle.contains("if (benTest && envVersionCode == null) versionCode = 18"))
        val log = listOf(File("src/main/assets/changelog.txt"), File("app/src/main/assets/changelog.txt")).first { it.isFile }.readText()
        val lines = log.lines().filter { it.isNotBlank() }
        assertTrue(lines.size <= 5)
        assertTrue(lines.first().startsWith("BenStudio Test v18"))
        assertFalse(log.contains("Fort heureusement") || log.contains("Attila") || log.contains("Guenièvre"))
    }
}
