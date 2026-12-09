package com.pocketstudio.bentest

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.app.journey.ComposeRuleDriver
import com.pocketstudio.app.journey.Journey
import com.pocketstudio.app.journey.JourneyDriver
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.rhythm.ProjectOpening
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.Project
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * Lot H3, B1: every recipe of the recette pack ([RecetteRobot.PAQUET]) played by the robot's own code (the
 * in-app driver, [Scenarios], [ScenariosTour10.jouerRecette]) against the real app's screens, as on the phone,
 * and judged by its logbook: each one ends green, or is listed in [HORS_ROBOLECTRIC] with the reason it cannot
 * run here. Replaces the tag-only check (LotHBenTestTest « theRecipesTagsExistInTheApp »).
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@Config(qualifiers = "fr-rFR-w360dp-h780dp")
class RecetteVraieAppliTest(private val id: String) {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @get:Rule
    val tmp = TemporaryFolder()

    private val h = AppHarness(compose)

    private val here = object : MainThread {
        override fun <T> run(block: () -> T): T = block()
        override fun pause(ms: Long) {
            runCatching { compose.mainClock.advanceTimeBy(ms) }
            ComposeRuleDriver(compose).idle(minOf(ms, 200L))
        }
    }
    private val driver = InAppDriver(here)

    @After
    fun back() = h.finish()

    /** The phone: the real screens through the in-app driver; the engine made up from the ▶ touched (no engine here). */
    private inner class Telephone(private val d: InAppDriver) : JourneyDriver by d, Sonde, Appli {
        var playing = false
        override fun click(tag: String) {
            if (tag in setOf("thumb_play", "top_song", "live_play", "padlive_play")) playing = !playing
            if (tag.startsWith("live_pad_") || tag.startsWith("part_play_")) playing = true
            if (tag == "live_stop_all") playing = false
            d.click(tag)
        }
        override fun lire() = Sonde.Lecture(0, 0.2f, if (playing) 0.5f else 0f, false, true, playing, cpuWorst = 0.3f, gapWorst = 1f)
        override fun ouvrirStudio() = Unit
        override fun export() = Appli.ExportVu(false, emptyList(), null)
        override fun capture(file: File) = false
        override fun demander(question: String, maxMs: Long): Boolean? = null
        override fun retour() {
            compose.activity.onBackPressedDispatcher.onBackPressed()
            compose.waitForIdle()
        }
        override fun projetId(): String? = h.vm.projectId
        override fun projets(): Map<String, ProjetVu.Disque> {
            val store = ProjectOpening.projectStore(h.app)
            return store.list().mapNotNull { id -> store.load(id)?.let { id to ProjetVu.Disque(it.name, it.song.size, emptyList()) } }.toMap()
        }
        override fun projet(): ProjetVu {
            val p = h.vm.project.value
            fun effets(of: Project) = of.mixer.channels.map { ch -> ch.inserts.filter { it.effect != EffectType.NONE }.map { it.effect.name } }
            val disk = runCatching { ProjectOpening.projectStore(h.app).load(h.vm.projectId) }.getOrNull()
            return ProjetVu(
                h.vm.projectId, p.name, p.song.size, effets(p), disk?.let { ProjetVu.Disque(it.name, it.song.size, effets(it), montee = ProjetVu.montee(it)) },
                tempo = p.tempoBpm, montee = ProjetVu.montee(p), pads = ProjetVu.pads(p), mesuresAvant = ProjetVu.mesuresAvant(p),
            )
        }
    }

    @Test
    fun theRecipeEndsGreenOnTheRealApp() {
        h.start()
        val t = Telephone(driver)
        val carnet = Carnet(tmp.newFile())
        val s = Scenarios(
            Journey(t), t, t, carnet, tmp.newFolder(), ecran = driver::ecran, saisir = driver::saisir, regler = driver::regler,
            paquet = RecetteRobot.PAQUET, enHaut = driver::enHaut, texte = driver::texte, taillePolice = driver::taillePolice,
            textes = driver::textes, bornes = driver::bornes, coche = driver::coche,
            ecouteMs = 1_000, decrochagesMs = 1_000, sauvegardeMs = 20_000, liveMs = 5_000, liveEcouteMs = 1_000, effetEcouteMs = 1_000, styleEcouteMs = 1_000, courtMs = 1_000,
        )
        val step = RecetteRobot.scenarioId(id)
        val etape = s.etapes().single { it.name == step }
        driver.deadlineMs = System.currentTimeMillis() + etape.maxMs
        val err = runCatching { etape.work(driver.deadlineMs) }.exceptionOrNull()
        val feu = carnet.lines().lastOrNull { it.kind == Carnet.FEU && it.step == step }?.text
        val why = HORS_ROBOLECTRIC[id]
        if (why != null) {
            assertTrue("$id is listed as not runnable here ($why) but ended green: take it off the list", feu?.startsWith("vert") != true)
            return
        }
        assertTrue("$id: $feu ${err ?: ""}", feu?.startsWith("vert") == true)
    }

    companion object {
        /** The recipes Robolectric cannot play to the end, each with its precise reason (the phone plays them). */
        val HORS_ROBOLECTRIC: Map<String, String> = mapOf(
            "SEA-83" to WIZ, "DIALOG-07" to WIZ, "TUTOA-47" to WIZ, "SEA-31" to WIZ, "CMA-65" to WIZ, "CMA-91" to WIZ, "DIALOG-65" to WIZ, "SEA-61" to WIZ, "DIALOG-26" to WIZ, "DIALOG-66" to WIZ, "SEA-57" to WIZ, "SEA-58" to WIZ, "SEA-67" to WIZ, "CMA-92" to WIZ,
            "GRILLE-PAD" to TUTO, "TUTOB-31" to TUTO, "TUTOA-21" to TUTO, "TUTOA-24" to TUTO, "TUTOA-61" to TUTO, "TUTOB-57" to TUTO, "CMA-47" to TUTO, "SONS-49" to TUTO, "TUTOA-16" to TUTO, "DIALOG-94" to TUTO,
            "LP-28" to PADLIVE, "LP-47" to PADLIVE, "DIALOG-17" to PADLIVE,
            "LP-12" to PADLIVE, "LP-29" to PADLIVE, "LP-48" to PADLIVE, "LP-53" to PADLIVE,
            "SEA-64" to SON,
            "SEA-72" to GUIDE,
            "SEA-16" to POLICE,
            "SEA-01" to BORNES, "SONS-19" to BORNES, "SONS-22" to BORNES, "TUTOA-53" to BORNES,
            "SEA-70" to PARTAGE,
            "LP-03" to PADLIVE, "LP-35" to PADLIVE, "LP-36" to PADLIVE, "LP-39" to PADLIVE, "LP-46" to PADLIVE, "LP-02" to PADLIVE, "LP-04" to PADLIVE, "LP-05" to PADLIVE, "LP-32" to PADLIVE, "LP-09" to PADLIVE,
            "CMA-103" to SON, "LP-22" to SON, "DIALOG-16" to SON, "CMA-85" to SON, "CMA-89" to SON, "SONS-77" to SON,
            "DIALOG-78" to WIZ, "DIALOG-02" to WIZ, "DIALOG-104" to WIZ, "CMA-99" to WIZ, "DIALOG-73" to WIZ,
            "TUTOB-47" to TUTO, "CMA-31" to TUTO, "SONS-29" to TUTO,
            "DIALOG-120" to GUIDE, "DIALOG-125" to GUIDE,
            "SONS-21" to PROJET, "SONS-33" to PROJET, "SONS-44" to PROJET, "SONS-42" to PROJET, "SONS-43" to PROJET, "SONS-53" to PROJET, "CMA-39" to PROJET,
            "CMA-04" to REMIX, "CMA-05" to REMIX, "CMA-06" to REMIX, "CMA-13" to REMIX, "CMA-08" to REMIX, "CMA-11" to REMIX, "CMA-14" to REMIX,
            "CMA-10" to REMIX, "CMA-16" to REMIX, "CMA-17" to REMIX, "DIALOG-53" to REMIX, "DIALOG-57" to REMIX, "DIALOG-54" to REMIX,
            "DIALOG-62" to IDLE,
            // Recipes the current screens contradict (later fixes changed them, e.g. F40 shows « × 1 »): to rewrite
            // on the phone, reported to the chef with lot H3.
            "SEA-11" to RECETTE, "SEA-17" to RECETTE, "SEA-20" to RECETTE, "SEA-23" to RECETTE, "SEA-50" to RECETTE,
            "SEA-85" to RECETTE, "TUTOB-54" to RECETTE, "DIALOG-39" to RECETTE, "SEA-08" to RECETTE,
            "DIALOG-114" to RECETTE, "DIALOG-81" to RECETTE,
        )
        private const val WIZ = "the assistant's song generation never ends under Robolectric (no engine, no render thread)"
        private const val TUTO = "the tutorial panel needs the tutorial's assets and timers, absent here"
        private const val PADLIVE = "the Pad Live screen needs the engine's live session, absent here"
        private const val SON = "it listens to or records the engine's real output"
        private const val GUIDE = "the guided-song cards and the style packs need the downloaded packs"
        private const val POLICE = "it reads the phone's system font size"
        private const val BORNES = "the node's window bounds read empty under Robolectric (« pos »/« fixe »)"
        private const val IDLE = "an endless animation: Compose never gets idle under Robolectric"
        private const val RECETTE = "the recipe disagrees with the current screen: to rewrite (reported with lot H3)"
        private const val PARTAGE = "it opens another app (the share sheet)"
        private const val REMIX = "the remix screen needs a downloaded song, absent here"
        private const val PROJET = "it reads notes of a song the test's empty project does not have (piano roll, acid line)"

        /**
         * Every recipe but those of [HORS_ROBOLECTRIC] (they would only time out here, minutes each); PS_RECETTES
         * names some (any, listed ones included: they must then still fail), « ALL » every one.
         */
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun ids(): List<Array<Any>> = when (val env = System.getenv("PS_RECETTES")) {
            null, "" -> RecetteRobot.RECETTES.keys.filter { it !in HORS_ROBOLECTRIC }
            "ALL" -> RecetteRobot.RECETTES.keys.toList()
            else -> env.split(',').map { it.trim() }.filter { it.isNotBlank() }
        }.map { arrayOf<Any>(it) }
    }
}
