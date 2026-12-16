package com.pocketstudio.bentest

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.app.journey.ComposeRuleDriver
import com.pocketstudio.app.journey.Journey
import com.pocketstudio.app.journey.JourneyDriver
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.songWithTracks
import com.pocketstudio.app.rhythm.ProjectOpening
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.Project
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * Lot tour-9 robot-oracles-1215 (BenStudio Test v34's report, TRI-RAPPORT-1215 D7 to D15): each scenario the phone
 * marked red is played by the robot's own code against the real app's screens, on the song that triggered it, and
 * must end as the acceptance sentence says (green, or grey when the phone cannot measure it: never a false red).
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@Config(qualifiers = "fr-rFR-w360dp-h780dp")
class Oracles1215Test(private val case: String) {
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
            if (tag.startsWith("live_pad_") || tag.startsWith("part_play_") || tag.startsWith("song_section_play_")) playing = true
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

    /** One defect's check: the scenario, the song it is played on, and the lights its acceptance sentence allows. */
    class Cas(
        val step: String, val feux: Set<String>, val chant: RhythmViewModel.() -> Unit = { songWithTracks() }, val choix: Boolean = false,
        /** A screen this harness cannot show (Pad Live needs the engine's live session): the recipe's text is checked instead. */
        val recette: ((String) -> String?)? = null,
    )

    @Test
    fun theRobotJudgesTheRealAppRight() {
        val c = CAS.getValue(case)
        c.recette?.let { check ->
            val geste = Scenarios.liste(Scenarios.TOUS).single { it.id == c.step }.geste.orEmpty()
            val faute = check(geste)
            assertTrue("$case (${c.step}): $faute — $geste", faute == null)
            return
        }
        h.start(launchChoice = c.choix, build = c.chant)
        val t = Telephone(driver)
        val carnet = Carnet(tmp.newFile())
        val s = Scenarios(
            Journey(t), t, t, carnet, tmp.newFolder(), ecran = driver::ecran, saisir = driver::saisir, regler = driver::regler,
            paquet = Scenarios.TOUS, enHaut = driver::enHaut, texte = driver::texte, taillePolice = driver::taillePolice,
            textes = driver::textes, bornes = driver::bornes, coche = driver::coche,
            ecouteMs = 1_000, decrochagesMs = 1_000, sauvegardeMs = 20_000, liveMs = 5_000, liveEcouteMs = 1_000, effetEcouteMs = 1_000, styleEcouteMs = 1_000, courtMs = 1_000,
        )
        val etape = s.etapes().single { it.name == c.step }
        driver.deadlineMs = System.currentTimeMillis() + etape.maxMs
        val err = runCatching { etape.work(driver.deadlineMs) }.exceptionOrNull()
        val feu = carnet.lines().lastOrNull { it.kind == Carnet.FEU && it.step == c.step }?.text
        val notes = carnet.lines().filter { it.step == c.step && it.kind != Carnet.FEU }.takeLast(3).joinToString(" | ") { it.text.take(200) }
        // A plain scenario writes no light when it passes: no error and no light is its green.
        val lu = feu ?: if (err == null) "vert" else null
        assertTrue("$case (${c.step}): $feu ${err ?: ""} — $notes", c.feux.any { lu?.startsWith(it) == true })
    }

    companion object {
        private val VERT = setOf("vert")
        private val PAS_ROUGE = setOf("vert", "non concluant")
        private val GRIS = setOf("non concluant")

        /** Two pieces of the same part side by side: the Structure shows them as one section (« Voir les bouts »). */
        private val GROUPES: RhythmViewModel.() -> Unit = { songWithTracks(); duplicateSongPart(0) }

        /** Pad Live's first touch only after « Que veux-tu faire ? » left and its pads are ready; its leaving waited for. */
        private val PADLIVE_ATTEND: (String) -> String? = { geste ->
            val ops = geste.split(';')
            val ouvert = ops.indexOfFirst { it.startsWith("vu=padlive_title") }
            val premier = ops.indexOfFirst { it.startsWith("tap=padlive") || it == "retour" }
            val sortie = ops.drop(premier).firstOrNull { it.startsWith("pasvu=padlive@") }?.substringAfter('@')?.toLongOrNull() ?: 0
            when {
                ouvert < 0 || premier < 0 -> "Pad Live jamais ouvert ni quitté"
                ops.subList(ouvert, premier).none { it.startsWith("pasvu=launch_page") } -> "touché avant que « Que veux-tu faire ? » parte"
                ops.subList(ouvert, premier).none { it.startsWith("pasvu=padlive_busy") } -> "touché avant que les pads soient prêts"
                sortie < 10_000 -> "sa sortie attendue $sortie ms seulement"
                else -> null
            }
        }

        /** « Simple ou Pro ? » (and its level) answered before the tutorials' choice is awaited. */
        private val MODE_AVANT_TUTO: (String) -> String? = { geste ->
            val ops = geste.split(';')
            val choix = ops.indexOfFirst { it.startsWith("vu=tuto_chooser") }
            val mode = ops.indexOfFirst { it.startsWith("tapsi=mode_card_") }
            val niveau = ops.indexOfFirst { it.startsWith("tapsi=tuto_level_") }
            if (choix < 0 || mode !in 0 until choix || niveau !in mode until choix) "« Simple ou Pro ? » pas passé avant le choix des tutos" else null
        }

        val CAS: Map<String, Cas> = linkedMapOf(
            // R1 (D7): ×2 is greyed out past 300 bpm: at 174 bpm the doubled tempo cannot be measured, never « ne monte pas ».
            "R1_tempo_haut_174" to Cas("tempo_haut", PAS_ROUGE, { songWithTracks(); setTempo(174.0) }),
            "R1_tempo_haut" to Cas("tempo_haut", VERT),
            // R2 (D8): the tempo's « + » the robot uses is there (the bar's own « + » only on the Live page).
            "R2_tempo_plus" to Cas("t10_motive_tempo_plus", VERT),
            "R2_tempo_jouer" to Cas("t10_moyen_tempo_jouer", VERT),
            // R3 (D9): a part played by its ▶, the Structure showing sections or parts.
            "R3_partie_sections" to Cas("changer_partie_10", VERT, GROUPES),
            "R3_te2_sections" to Cas("v16_fix_fix_te2", VERT, GROUPES),
            // (Its « ▶ le morceau » is top_song, absent under the thumbs' bar: outside this lot, only the part's ▶ checked.)
            "R3_c11_sections" to Cas("v16_fix_c11", VERT, GROUPES, recette = { g ->
                if ("tapsi=song_section_open_0" in g && Regex("unde=[^;]*song_section_play_").containsMatchIn(g)) null else "le ▶ d'une section n'est pas cherché"
            }),
            // R4 (D10): the grouped pieces' row found where it is; a song without one: grey.
            "R4_groupes" to Cas("v16_fix_c4", VERT, GROUPES),
            "R4_sans_groupe" to Cas("v16_fix_c4", GRIS),
            // R5 (D11): an empty song's timeline tab is greyed out on purpose: grey, not red.
            "R5_p_g2_vide" to Cas("v15_fix_p_g2", GRIS, {}),
            "R5_p_g10_vide" to Cas("v15_fix_p_g10", GRIS, {}),
            // R6 (D12): « Simple ou Pro ? » passed before the tutorials' choice.
            "R6_tuto_choix" to Cas("t10_curieux_tuto_choix", VERT),
            // Their Retour: the chooser is a dialog the robot's Retour (the studio's own handlers) never reaches: robot
            // work for the lot that holds Robot.kt; here only « Simple ou Pro ? » passed first.
            "R6_tuto_retour" to Cas("t10_motive_tuto_retour", VERT, recette = MODE_AVANT_TUTO),
            "R6_tuto_simple" to Cas("t10_moyen_tuto_simple", VERT, recette = MODE_AVANT_TUTO),
            // R7 (D13): Mes projets then Retour; « Dupliquer » sees « Mes projets ».
            "R7_projets_retour" to Cas("t10_motive_projets_retour", VERT),
            "R7_dupliquer" to Cas(Scenarios.DUPLIQUER, VERT),
            // R8 (D14): Pad Live's ← and Retour leave it (F01PadLiveBackTest: the app does, even touched at once); the oracle
            // touches it only once it is there for good, and waits for it to leave.
            "R8_mo11" to Cas("t10_fix_mo11", VERT, recette = PADLIVE_ATTEND),
            "R8_padlive_retour" to Cas("t10_curieux_padlive_retour", VERT, recette = PADLIVE_ATTEND),
            "R8_padlive_defi" to Cas("t10_confirme_padlive_defi", VERT, recette = PADLIVE_ATTEND),
            // R9 (D15): the Aide found in « Plus ».
            "R9_aide" to Cas("t10_curieux_aide", VERT),
        )

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun ids(): List<Array<Any>> = (System.getenv("PS_CAS")?.takeIf { it.isNotBlank() }?.split(',')?.map { it.trim() } ?: CAS.keys.toList()).map { arrayOf<Any>(it) }
    }
}
