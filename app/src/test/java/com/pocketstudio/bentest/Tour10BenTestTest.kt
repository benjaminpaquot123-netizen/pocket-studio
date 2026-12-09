package com.pocketstudio.bentest

import com.pocketstudio.app.journey.Journey
import com.pocketstudio.app.journey.JourneyDriver
import androidx.compose.ui.geometry.Rect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * Tour 10 in « BenStudio Test » (chef, 2026-12-01): every tour 10 fix the robot can see has its check, played on the
 * real screens with a green or red light; at least 30 new scenarios over the five levels; the home's count.
 */
class Tour10BenTestTest {
    @get:Rule
    val tmp = TemporaryFolder()

    @Test
    fun theChecksAndTheNewScenariosAreNewAndSpreadOverTheLevels() {
        val ids = ScenariosTour10.LISTE.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        val old = Scenarios.LISTE.map { it.id }.toSet()
        assertTrue(ids.none { it in old })
        assertTrue(ids.all { it.startsWith("t10_") })
        assertTrue(ScenariosTour10.NEUFS.size >= 30)
        for (level in listOf(Scenarios.NIVEAU_CURIEUX, Scenarios.NIVEAU_MOTIVE, Scenarios.NIVEAU_MOYEN, Scenarios.NIVEAU_CONFIRME, Scenarios.NIVEAU_PRO)) {
            assertTrue(level, ScenariosTour10.NEUFS.count { it.niveau == level } >= 6)
        }
        // No new scenario plays a gesture the old list already plays.
        val gestes = Scenarios.TOUTES.filter { !it.id.startsWith("t10_") }.mapNotNull { it.geste }.toSet()
        assertTrue(ScenariosTour10.NEUFS.none { it.geste in gestes })
        for (s in ScenariosTour10.LISTE) assertTrue(s.id, s.oracle.isNotBlank() && s.estimeS > 0 && s.estimeS * 1000L <= s.maxMs)
        assertTrue(ids.all { it in Scenarios.TOUTES.map { s -> s.id } })
        assertEquals(133, Scenarios.LISTE.size)
    }

    @Test
    fun eachFixedDefectTheRobotCanSeeHasItsCheck() {
        val codes = ScenariosTour10.DEFAUTS.values.flatten().toSet()
        for (c in listOf("SON-1", "SON-3", "T10-CPU", "T10-PAD6", "F131", "MISC-23", "mo26", "mo9", "mo4", "mo5", "MISC-05", "G-2", "mo11")) {
            assertTrue(c, c in codes)
        }
        assertEquals(9, ScenariosTour10.DEFAUTS.count { "T10-CPU" in it.value })
        assertEquals(ScenariosTour10.CONTROLES.map { it.id }, ScenariosTour10.CORRECTIFS)
        assertTrue(ScenariosTour10.CONTROLES.all { it.id.startsWith("t10_fix_") && it.code.isNotBlank() })
    }

    @Test
    fun theHomeCountsTheChecksAndGroupsThem() {
        val f = ScenariosTour10.CORRECTIFS
        val feux = mapOf(f[0] to Feu.VERT, f[1] to Feu.ROUGE, f[2] to Feu.GRIS, "latence" to Feu.VERT)
        assertEquals(1 to f.size - 1, Retest.correctifs(feux))
        assertEquals("Anciennes réparations : 1 confirmées, ${f.size - 1} à revoir", Retest.texteCorrectifs(feux))
        assertEquals("Anciennes réparations", Retest.groupe(f[0]))
        assertEquals(Retest.PARCOURS, Retest.groupe(ScenariosTour10.NEUFS[0].id))
        assertTrue("Anciennes réparations" in Retest.GROUPES && Retest.PARCOURS in Retest.GROUPES)
    }

    @Test
    fun theChecksAreOfferedEvenWithTheCompletePackLabels() {
        val tout = listOf(Etape("ouverture", "Ouverture", 1_000) { "ok" })
        val scen = Scenarios.liste(Scenarios.COMPLET).map { s -> Etape(s.id, s.label, s.maxMs) { "ok" } }
        val ids = Retest.proposees(Retest.avecScenarios(tout, scen)).map { it.name }
        assertTrue(ScenariosTour10.CORRECTIFS.all { it in ids })
        assertEquals(ids.size, ids.toSet().size)
    }

    // ---- The recipe player on a fake screen --------------------------------------------------------------------

    private class Ecran(var tags: MutableSet<String>, val textes: MutableMap<String, String> = mutableMapOf()) : JourneyDriver, Sonde {
        val clics = ArrayList<String>()
        var playing = false
        var peak = 0f
        var xruns = 0
        var buffer = 192
        var onClick: (String) -> Unit = {}
        /** Reads left before a grown buffer shrinks back to 192 (0: it stays). */
        var shrinkAfter = 0
        override fun count(tag: String, merged: Boolean) = if (tag in tags) 1 else 0
        override fun bounds(tag: String) = Rect(0f, 0f, 10f, 10f)
        override fun scrollTo(tag: String) = Unit
        override fun click(tag: String) { clics += tag; onClick(tag) }
        override fun idle(ms: Long) = Unit
        override fun tags(pattern: Regex) = tags.filter { pattern.matches(it) }
        override fun lire() = run {
            if (shrinkAfter > 0 && --shrinkAfter == 0) buffer = 192
            Sonde.Lecture(xruns = xruns, cpu = 0.3f, peak = peak, nonFinite = false, running = true, playing = playing, buffer = buffer, rate = 48_000)
        }
    }

    private fun joueur(e: Ecran, c: Carnet, police: Float = 1f, sw: Int = 360, retour: () -> Unit = {}, deleguer: (String, String) -> String = { _, g -> "délégué $g" }) =
        ScenariosTour10(
            Journey(e), e, c, ecran = { e.tags.toList() }, texte = { e.textes[it] },
            auStudio = {}, auChoix = {}, jouer = { e.playing = true; e.peak = 0.3f; "joue" }, arreter = { e.playing = false; e.peak = 0f },
            retour = retour, orienter = {}, deleguer = deleguer,
            echellePolice = { police }, largeurDp = { sw }, langue = { "fr" }, attenteMs = 50,
        )

    private fun feux(c: Carnet, step: String) = c.lines().filter { it.kind == Carnet.FEU && it.step == step }.map { Feu.of(it.text.substringBefore(';')) }

    /** V16-1: a part folded in a group of pieces (C1, C5, C11, FIX-TE2) is unfolded first, then touched. */
    @Test
    fun aFoldedPartIsUnfoldedBeforeItIsTouched() {
        val c = Carnet(File(tmp.root, "c.tsv"))
        val e = Ecran(mutableSetOf("tab_Structure", "song_section_open_0", "song_section_open_3"))
        e.onClick = {
            when (it) {
                "song_section_open_0" -> e.tags += listOf("part_open_0", "part_open_1", "part_open_2", "part_play_0", "part_play_1")
                "part_open_1" -> e.tags += "part_sheet"
            }
        }
        assertTrue(joueur(e, c).jouerRecette("f", "studio;tap=tab_Structure;tap=part_open_1;vu=part_sheet").startsWith("vérifié"))
        assertEquals(listOf("tab_Structure", "song_section_open_0", "part_open_1"), e.clics)
        // Already shown: touched as is, nothing folded or unfolded.
        e.clics.clear()
        joueur(e, c).jouerRecette("g", "tap=part_play_0")
        assertEquals(listOf("part_play_0"), e.clics)
    }

    /** MISC-23 on the phone: the Plus page's scrolling box (plus_tiles_*) is not one of its entries. */
    @Test
    fun simplesPlusPageWithItsScrollBoxIsGreen() {
        val c = Carnet(File(tmp.root, "c.tsv"))
        val voulues = ScenariosTour10.SIMPLE_PLUS.split(',').filterNot { it.endsWith("?") }
        val e = Ecran((voulues + listOf("plus_back", "plus_tiles_full")).toMutableSet())
        val ok = joueur(e, c).jouerRecette("m", "seules=${ScenariosTour10.SIMPLE_PLUS}")
        assertTrue(ok, ok.startsWith("vérifié"))
        e.tags += "tool_Mixer"
        assertTrue(runCatching { joueur(e, c).jouerRecette("n", "seules=${ScenariosTour10.SIMPLE_PLUS}") }.isFailure)
    }

    @Test
    fun aSheetThatBackClosesIsGreenOneThatStaysIsRed() {
        val c = Carnet(File(tmp.root, "c.tsv"))
        val e = Ecran(mutableSetOf("top_tempo", "tab_Structure"))
        e.onClick = { if (it == "top_tempo") e.tags += "tempo_sheet" }
        val ok = joueur(e, c, retour = { e.tags -= "tempo_sheet" }).jouerRecette("a", "studio;tap=top_tempo;vu=tempo_sheet;retour;pasvu=tempo_sheet;vuexp=^tab_.+$")
        assertTrue(ok, ok.startsWith("vérifié"))
        assertEquals(listOf(Feu.VERT), feux(c, "a"))
        val stuck = runCatching { joueur(e, c, retour = {}).jouerRecette("b", "studio;tap=top_tempo;retour;pasvu=tempo_sheet") }
        assertTrue(stuck.isFailure)
        assertEquals(listOf(Feu.ROUGE), feux(c, "b"))
    }

    @Test
    fun aMissingButtonOrAnotherPhoneIsNotConclusiveNotRed() {
        val c = Carnet(File(tmp.root, "c.tsv"))
        val e = Ecran(mutableSetOf("tab_Structure"))
        assertTrue(joueur(e, c).jouerRecette("a", "studio;tap=top_tempo;vu=tempo_sheet").startsWith("non mesuré"))
        assertEquals(listOf(Feu.GRIS), feux(c, "a"))
        assertTrue(joueur(e, c, police = 1f).jouerRecette("b", "grand;studio;vu=tab_Structure").startsWith("non mesuré"))
        assertTrue(joueur(e, c, sw = 360).jouerRecette("t", "tablette;vu=tab_Structure").startsWith("non mesuré"))
        assertTrue(joueur(e, c, police = 1.3f).jouerRecette("g", "grand;vu=tab_Structure").startsWith("vérifié"))
        assertTrue(c.lines().any { it.step == "b" && it.text.startsWith(ToutTester.NON_MESURE) })
    }

    @Test
    fun anEnglishWordOrTheRecetteTileIsRed() {
        val c = Carnet(File(tmp.root, "c.tsv"))
        val e = Ecran(mutableSetOf("tool_Aide", "tool_Recette", "solo"), mutableMapOf("solo" to "Solo on", "tool_Aide" to "Aide"))
        assertTrue(runCatching { joueur(e, c).jouerRecette("m", "fr;sansmots=Solo on|\\bMute\\b") }.isFailure)
        assertEquals(listOf(Feu.ROUGE), feux(c, "m"))
        assertTrue(runCatching { joueur(e, c).jouerRecette("r", "pasvu=tool_Recette") }.isFailure)
        e.tags -= "tool_Recette"; e.textes["solo"] = "Solo"
        joueur(e, c).jouerRecette("r2", "fr;pasvu=tool_Recette;sansmots=Solo on|\\bMute\\b")
        assertEquals(listOf(Feu.VERT), feux(c, "r2"))
    }

    private fun recette(id: String) = ScenariosTour10.LISTE.first { it.id == id }.geste!!

    /**
     * BenStudio Test v18, MISC-23 (grey, « ni tab_Plus ni top_more à l'écran »): in Simple, « Plus » is the thumb bar's
     * ⋮ (thumb_more) when ↶ sits at the thumb. RV-MISC23 (the chef's call: G15 kept, Recette stays in Simple): the check
     * reads that the page shows exactly Simple's entries, Recette included; a Pro entry or a missing one is red.
     */
    @Test
    fun misc23OpensSimplesPlusThroughTheThumbBarAndMeasures() {
        val c = Carnet(File(tmp.root, "c.tsv"))
        val simple = mutableSetOf("top_mode", "tab_Structure", "thumb_more", "thumb_play")
        val entrees = listOf("plus_back", "plus_leave", "plus_home", "plus_projects", "plus_voice", "plus_library", "plus_mine", "plus_remix", "tool_Aide", "tool_Reglages", "plus_mode", "plus_live", "plus_bug", "tool_Recette")
        fun ecran(tuiles: List<String>) = Ecran(simple.toMutableSet()).also { e ->
            e.onClick = {
                when (it) {
                    "mode_card_simple" -> e.tags += "tab_simple_Morceau"
                    "top_mode" -> e.tags += "mode_card_simple"
                    "thumb_more" -> e.tags += listOf("plus") + tuiles
                }
            }
        }
        val id = "t10_fix_misc_23"
        val ok = joueur(ecran(entrees), c).jouerRecette(id, recette(id))
        assertTrue(ok, ok.startsWith("vérifié"))
        assertEquals(listOf(Feu.VERT), feux(c, id))
        // A Pro entry shown in Simple, or one of Simple's missing (Recette included), is red.
        for ((n, tuiles) in listOf(entrees + "tool_Midi", entrees - "tool_Recette", entrees - "plus_voice").withIndex()) {
            val e = ecran(tuiles)
            assertTrue(runCatching { joueur(e, c).jouerRecette("${id}_r$n", recette(id)) }.isFailure)
            assertEquals(listOf(Feu.ROUGE), feux(c, "${id}_r$n"))
            assertTrue(e.clics.toString(), "thumb_more" in e.clics)
        }
    }

    /**
     * BenStudio Test v18, mo5 (grey, « top_share introuvable »): with ↶ at the thumb, « Partager » is the thumb bar's
     * (thumb_share). The check finds it and reads the sheet's words; every recipe that opens Partager does the same.
     */
    @Test
    fun mo5FindsTheRealShareButtonAndReadsTheWords() {
        val c = Carnet(File(tmp.root, "c.tsv"))
        fun ecran(mot: String) = Ecran(mutableSetOf("tab_Structure", "thumb_share", "thumb_play")).also { e ->
            e.onClick = { if (it == "thumb_share") { e.tags += listOf("share_sheet", "share_title"); e.textes["share_title"] = mot } }
        }
        val id = "t10_fix_mo5"
        val ok = joueur(ecran("Partager mon morceau"), c).jouerRecette(id, recette(id))
        assertTrue(ok, ok.startsWith("vérifié"))
        assertEquals(listOf(Feu.VERT), feux(c, id))
        assertTrue(runCatching { joueur(ecran("Renvoyer l'export"), c).jouerRecette("${id}_r", recette(id)) }.isFailure)
        assertEquals(listOf(Feu.ROUGE), feux(c, "${id}_r"))
        val toutes = ScenariosTour10.LISTE + ScenariosV15.LISTE
        for (s in toutes) assertTrue(s.id, s.geste?.contains("tap=top_share") != true && s.geste?.contains("tap=top_more") != true)
    }

    @Test
    fun soundChecksReadTheEngine() {
        val c = Carnet(File(tmp.root, "c.tsv"))
        val e = Ecran(mutableSetOf())
        joueur(e, c).jouerRecette("s", "jouerarreter=3;propre;arret;jouer;sonne;arreter")
        assertEquals(listOf(Feu.VERT), feux(c, "s"))
        e.onClick = {}
        val crack = joueur(e, c, deleguer = { _, _ -> e.xruns += 2; "joué" })
        assertTrue(runCatching { crack.jouerRecette("x", "scen=style:phonk;propre") }.isFailure)
        // The buffer that stays grown after the heavy style is red; the one that shrinks back green.
        val grown = joueur(e, c, deleguer = { _, _ -> e.buffer = 384; "joué" })
        assertTrue(runCatching { grown.jouerRecette("t", "tampon0;scen=style:phonk;tampon=100") }.isFailure)
        e.buffer = 192
        val back = joueur(e, c, deleguer = { _, _ -> e.buffer = 384; e.shrinkAfter = 3; "joué" })
        back.jouerRecette("t2", "tampon0;scen=style:phonk;tampon=2000")
        assertEquals(listOf(Feu.VERT), feux(c, "t2"))
        // A buffer that never grew proves nothing: grey, not green.
        val flat = joueur(e, c, deleguer = { _, _ -> "joué" })
        assertTrue(flat.jouerRecette("t3", "tampon0;scen=style:phonk;tampon=100").startsWith("non mesuré"))
        assertEquals(listOf(Feu.GRIS), feux(c, "t3"))
    }

    @Test
    fun aDelegatedScenarioKeepsItsOwnLight() {
        val c = Carnet(File(tmp.root, "c.tsv"))
        val e = Ecran(mutableSetOf())
        val rouge = joueur(e, c, deleguer = { s, _ -> c.add(Carnet.FEU, s, "orange;lent"); "fait" })
        assertTrue(runCatching { rouge.jouerRecette("o", "scen=style:phonk") }.isFailure)
        assertEquals(Feu.ROUGE, feux(c, "o").last())
        val gris = joueur(e, c, deleguer = { _, _ -> "non mesuré : pas de pad" })
        assertTrue(gris.jouerRecette("g", "scen=pad:1").startsWith("non mesuré"))
        // The last pad far below its neighbours is red; close to them green.
        val pics = mapOf("pad:3" to "0.400", "pad:4" to "0.300", "pad:5" to "0.020")
        val bas = joueur(e, c, deleguer = { _, g -> "pad : le son sort (crête ${pics[g]})" })
        assertTrue(runCatching { bas.jouerRecette("p", "cretes=3,4,5") }.isFailure)
        val ok = joueur(e, c, deleguer = { _, _ -> "pad : le son sort (crête 0.300)" })
        assertTrue(ok.jouerRecette("p2", "cretes=3,4,5").startsWith("vérifié"))
        // An unplanned failure still leaves a red light.
        val boom = joueur(e, c, retour = { throw IllegalArgumentException("boum") })
        assertTrue(runCatching { boom.jouerRecette("b", "retour") }.isFailure)
        assertEquals(listOf(Feu.ROUGE), feux(c, "b"))
    }

    /**
     * V26-03b: a delegated gesture whose only orange is the CPU load (true worst block 70-150 %) no longer fails the
     * recipe: it keeps its own verdict and the load stays orange on its line. Replaces the « orange is red » rule of
     * [aDelegatedScenarioKeepsItsOwnLight] for that one cause; any other orange, or a red, stays red.
     */
    @Test
    fun aDelegatedCpuOrangeAloneKeepsTheRecipesVerdict() {
        val c = Carnet(File(tmp.root, "c.tsv"))
        val e = Ecran(mutableSetOf())
        val charge = joueur(e, c, deleguer = { s, _ -> c.add(Carnet.FEU, s, "orange;pire bloc vrai 92 %"); "fait" })
        assertTrue(charge.jouerRecette("cpu", "scen=style:techno").startsWith("vérifié"))
        assertEquals(listOf(Feu.ORANGE, Feu.VERT), feux(c, "cpu"))
        assertTrue(c.lines().any { it.kind == Carnet.FEU && it.step == "cpu" && it.text == "orange;pire bloc vrai 92 %" })
        // Another cause beside the load, a gap, a red block: still red (a gap stays the guard's cut, as before).
        val attendus = mapOf(
            "orange;pire bloc vrai 92 %, plus long écart 3 blocs" to Feu.GRIS, "orange;plus long écart 3 blocs" to Feu.GRIS,
            "rouge;pire bloc vrai 160 %" to Feu.ROUGE, "orange;lent" to Feu.ROUGE,
        )
        for ((why, feu) in attendus) {
            val step = "x" + why.hashCode()
            val autre = joueur(e, c, deleguer = { s, _ -> c.add(Carnet.FEU, s, why); "fait" })
            assertTrue(why, runCatching { autre.jouerRecette(step, "scen=style:techno") }.isFailure)
            assertEquals(why, feu, feux(c, step).last())
        }
    }

    @Test
    fun theTempoTextChangesAndComesBack() {
        val c = Carnet(File(tmp.root, "c.tsv"))
        var bpm = 120
        val e = Ecran(mutableSetOf("top_tempo", "top_tempo_plus", "top_tempo_minus"))
        e.textes["top_tempo"] = "120"
        e.onClick = { if (it == "top_tempo_plus") bpm++ else if (it == "top_tempo_minus") bpm--; e.textes["top_tempo"] = "$bpm" }
        joueur(e, c).jouerRecette("t", "memo=top_tempo;tap=top_tempo_plus;change=top_tempo;tap=top_tempo_minus;egal=top_tempo")
        assertEquals(listOf(Feu.VERT), feux(c, "t"))
    }

    @Test
    fun everyRecipeStepIsKnown() {
        for (s in ScenariosTour10.LISTE) {
            val r = s.geste!!
            assertTrue(s.id, r.startsWith(ScenariosTour10.PREFIXE))
            for (op in r.removePrefix(ScenariosTour10.PREFIXE).split(';')) assertTrue("${s.id} : $op", op.substringBefore('=') in ScenariosTour10.OPS)
        }
    }
}
