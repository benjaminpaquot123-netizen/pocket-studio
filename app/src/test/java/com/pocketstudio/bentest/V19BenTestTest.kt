package com.pocketstudio.bentest

import com.pocketstudio.model.EffectType
import com.pocketstudio.model.StarterWizard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * BenStudio Test v19 (lot BENTEST-V19, Benjamin 2026-12-04: « tous les tests bien avec les derniers sons et derniers
 * réglages »): every style, effect and screen tag a scenario names exists in today's app, so no check plays a name
 * that has gone.
 */
class V19BenTestTest {
    private val app = File(".").canonicalFile.let { if (File(it, "src/benTest").isDirectory) it else File(it, "app") }
    private val root = app.parentFile

    /** Every scenario of every list (the run's, the checks', the parts'). */
    private val scenarios = Scenarios.TOUTES

    private fun recipeOps(s: Scenarios.Scenario): List<Pair<String, String>> {
        val g = s.geste ?: return emptyList()
        val body = listOf(ScenariosTour10.PREFIXE, ScenariosV15.PREFIXE, ScenariosV16.PREFIXE, ScenariosV19.PREFIXE).firstOrNull { g.startsWith(it) }?.let { g.removePrefix(it) }
            ?: return emptyList()
        return body.split(';').filter { it.isNotBlank() }.map { it.substringBefore('=') to it.substringAfter('=', "") }
    }

    /** The style ids a scenario's line names (« style:x », « export:x:f », « relance:x », « guide:x », « scen=style:x », style tags). */
    private fun stylesOf(s: Scenarios.Scenario): List<String> {
        val out = ArrayList<String>()
        val g = s.geste ?: return out
        val parts = g.split(':')
        if (parts[0] in setOf("style", "export", "relance", "guide") && parts.size > 1) out += parts[1]
        for ((op, arg) in recipeOps(s)) {
            if (op == "scen" && arg.startsWith("style:")) out += arg.removePrefix("style:")
            for (t in arg.split(',')) TAG_STYLE.find(t)?.let { m -> m.groupValues[1].takeIf { it !in TAG_NOT_STYLE }?.let { out += it } }
        }
        return out
    }

    @Test
    fun everyStyleAScenarioNamesIsInTodaysCatalogue() {
        val known = StarterWizard.STYLES.map { it.id }.toSet()
        val named = scenarios.flatMap { s -> stylesOf(s).map { s.id to it } } +
            (QuestionsOreille.STYLES + EcouteMicro.STYLES + EssaiEclair.STYLES + ScenariosV15.STYLES + Scenarios.STYLES_NEUFS +
                Scenarios.EXPORTS_STYLES.map { it.first } + ToutTester.LOURDS + ToutTester.GUIDE + Epreuves.STYLE).map { "liste" to it }
        assertTrue("the scenarios name styles", named.size > 50)
        val gone = named.filter { it.second !in known }
        assertEquals("styles named by a scenario but absent from the catalogue", emptyList<Pair<String, String>>(), gone)
    }

    /** The check itself turns red on a name that has gone (a style line, a recipe's style, a style card). */
    @Test
    fun aGoneStyleIsCaught() {
        val known = StarterWizard.STYLES.map { it.id }.toSet()
        for (g in listOf("style:zz_gone", "export:zz_gone:wav", "${ScenariosV16.PREFIXE}scen=style:zz_gone", "${ScenariosV16.PREFIXE}vu=wizard_style_zz_gone")) {
            val named = stylesOf(Scenarios.Scenario("x", "x", Scenarios.NIVEAU_MESURE, 1L, 1, "", g))
            assertEquals(g, listOf("zz_gone"), named.filter { it !in known })
        }
        assertTrue(!inApp("zz_gone_tag_never_written"))
        // A template's word end must exist too: a gone tab or help term is caught.
        assertTrue(inApp("tab_Sons") && !inApp("tab_Bidule") && !inApp("help_zz gone"))
    }

    @Test
    fun everyEffectAScenarioNamesIsInTodaysCatalogue() {
        val known = EffectType.entries.map { it.name }.toSet()
        val named = scenarios.mapNotNull { s -> s.geste?.split(':')?.takeIf { it[0] == "effet" }?.let { s.id to it[1] } }
        assertTrue("the scenarios name effects", named.size > 20)
        assertEquals(emptyList<Pair<String, String>>(), named.filter { it.second !in known })
    }

    /** All the app's sources (screens and modules) and the guide's card files (« guide_card_start.bassline »), where a tag must be written. */
    private val mainText: String by lazy {
        listOf("app/src/main", "ui-components/src/main", "project-model/src/main").map { File(root, it) }.filter { it.isDirectory }
            .flatMap { d -> d.walkTopDown().filter { it.isFile && (it.extension == "kt" || (it.extension == "json" && it.parentFile.name == "guides")) }.toList() }
            .joinToString("\n") { it.readText() }
    }

    /**
     * [tag] is written in the app: as is, or as a template whose fixed start it begins with (« part_open_$i »); a
     * template's last word (« tab_Sons », « help_Pad Live ») must itself be a word of the app (a literal or an enum name), so « tab_Bidule » fails.
     */
    private fun inApp(tag: String): Boolean {
        if (tag.startsWith("texte:")) return mainText.contains(tag.removePrefix("texte:"))
        if (mainText.contains("\"$tag\"")) return true
        return tag.indices.filter { tag[it] == '_' }.any { i ->
            val rest = tag.substring(i + 1).substringAfterLast('_')
            val after = tag.substring(i + 1)
            val fixedStart = mainText.contains("\"${tag.substring(0, i + 1)}$") && (rest.isEmpty() || rest.all { it.isDigit() || it == '_' } ||
                mainText.contains("\"$rest\"") || Regex("(?<![A-Za-z0-9_])" + Regex.escape(rest) + "(?![A-Za-z0-9_])").containsMatchIn(mainText))
            // « "${tag}_$i" » with tag = "cut_auto », « "${ui.tag}_browser" » with tag = "synth_sounds".
            val fixedEnd = mainText.contains("\"${tag.substring(0, i)}\"") &&
                (mainText.contains("}_$after\"") || (after.all { it.isDigit() } && Regex("\\}_\\$[a-zA-Z]+\"").containsMatchIn(mainText)))
            fixedStart || fixedEnd
        }
    }

    @Test
    fun everyScreenTagARecipeTouchesOrLooksForIsInTodaysApp() {
        val ops = setOf("tap", "tapsi", "unde", "vu", "pasvu", "memo", "change", "egal", "long", "pos", "fixe", "coche", "pascoche")
        // « texte=tag~words », « saisir=tag~value », « grissi=tag~words »: the tag is before the « ~ ».
        val withText = setOf("texte", "saisir", "grissi")
        val named = scenarios.flatMap { s -> recipeOps(s).filter { it.first in ops }.flatMap { (_, a) -> a.split(',').map { s.id to it.replace(Regex("@\\d+$"), "") } } } +
            scenarios.flatMap { s -> recipeOps(s).filter { it.first in withText }.map { s.id to it.second.substringBefore('~').replace(Regex("@\\d+$"), "") } } +
            scenarios.flatMap { s -> recipeOps(s).filter { it.first == "vuexp" || it.first == "pasvuexp" }.map { s.id to it.second.removePrefix("^") }.filter { (_, t) -> Regex("^[a-z][A-Za-z0-9_]*_$").matches(t) } }
        assertTrue("the recipes name tags", named.size > 100)
        val gone = named.filter { !inApp(it.second) }.distinct()
        assertEquals("tags a recipe needs but the app no longer has", emptyList<Pair<String, String>>(), gone)
    }

    @Test
    fun everyTagTheRobotsCodeTouchesIsInTodaysApp() {
        val dir = File(app, "src/benTest/java/com/pocketstudio/bentest")
        val call = Regex("""\bj\.(?:tap|await|exists|awaitGone|enabledHere|text|textOf)\("([a-z][A-Za-z0-9_]*)"""")
        val named = (dir.listFiles()!!.filter { it.extension == "kt" }.flatMap { f -> call.findAll(f.readText()).map { f.name to it.groupValues[1] } } +
            (EssaiEclair.STUDIO.toList() + EssaiEclair.SCREENS.flatMap { listOf(it.second, it.third) } + EssaiEclair.PLAY + EssaiEclair.REPERES +
                Epreuves.DRUMS_NAME).map { "constantes" to it }).distinct()
        assertTrue("the robot names tags", named.size > 50)
        val gone = named.filter { !inApp(it.second) && it.second !in ROBOT_OWN }
        assertEquals("tags the robot's code needs but the app no longer has", emptyList<Pair<String, String>>(), gone)
    }

    /** V3: one check per visible fix since v18, every step one the robot knows, in every list it must be in. */
    @Test
    fun theV19ChecksAreWiredEverywhere() {
        val v19 = ScenariosV19.LISTE
        assertTrue("at least five checks", v19.size >= 5)
        assertEquals(v19.size, v19.map { it.id }.distinct().size)
        for (s in v19) {
            assertTrue(s.id, s.id.startsWith("v19_fix_") && s.geste!!.startsWith(ScenariosV19.PREFIXE))
            assertTrue(s.id, s.id in Scenarios.TOUTES.map { it.id })
            assertEquals(s.id, Retest.A_CONTROLER, Retest.groupe(s.id))
            val unknown = recipeOps(s).map { it.first }.filter { it !in ScenariosTour10.OPS }
            assertEquals(s.id, emptyList<String>(), unknown)
        }
        assertEquals("the v19 checks come first among the checks", ScenariosV19.CORRECTIFS, Retest.CONTROLES.take(v19.size))
        val offered = Retest.avecScenarios(emptyList(), emptyList()).map { it.name }
        assertTrue("the checklist offers them", offered.containsAll(ScenariosV19.CORRECTIFS))
    }

    /** V3: « Tout tester » plays the v19 checks first, right after opening the studio, each once. */
    @Test
    fun toutTesterPlaysTheV19ChecksFirst() {
        fun e(n: String) = Etape(n, n, 1L) { "" }
        val tout = listOf(e("ouverture"), e("style_dnb_froid"), e("export_wav"), e(Retest.DERNIERE))
        val scen = (listOf("partie_x") + ScenariosV19.CORRECTIFS.reversed()).map { e(it) }
        val names = Retest.v19EnTete(tout, scen).map { it.name }
        assertEquals(listOf("ouverture") + ScenariosV19.CORRECTIFS + listOf("style_dnb_froid", "export_wav", Retest.DERNIERE), names)
        // Already in the list: moved to the front, never twice; with a chosen subset, they still lead.
        assertEquals(names, Retest.v19EnTete(Retest.v19EnTete(tout, scen), scen).map { it.name })
        val chosen = Retest.choisir(Retest.v19EnTete(tout, scen), setOf("export_wav", ScenariosV19.CORRECTIFS.last()))
        assertEquals(listOf("ouverture", ScenariosV19.CORRECTIFS.last(), "export_wav"), chosen.map { it.name })
    }

    // V5's versionAndChangelog (v22) is replaced by RecetteRepriseTest.versionAndChangelog (lot C, v23).

    companion object {
        /** A style id inside a screen tag (the assistant's style cards, the one-touch styles). */
        val TAG_STYLE = Regex("^(?:wizard_style_choose_|wizard_style_|one_touch_)([a-z_0-9]+)$")

        /** Tags shaped like a style tag that hold the whole row (« one_touch_styles »). */
        val TAG_NOT_STYLE = setOf("styles", "packs_download", "packs_cancel", "packs_progress")

        /** Tags BenStudio Test's own screens carry (not the app's). */
        val ROBOT_OWN = emptySet<String>()
    }
}
