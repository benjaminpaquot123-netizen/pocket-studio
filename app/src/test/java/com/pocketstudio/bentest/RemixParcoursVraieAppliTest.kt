package com.pocketstudio.bentest

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.journey.ComposeRuleDriver
import com.pocketstudio.app.journey.Journey
import com.pocketstudio.app.journey.JourneyDriver
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.appViewModelsOfThisTest
import com.pocketstudio.app.nav.songWithTracks
import com.pocketstudio.app.remix.SongInfo
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.app.rhythm.ProjectOpening
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.LiveStarter
import com.pocketstudio.model.Project
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import kotlin.math.PI
import kotlin.math.sin

/**
 * Lot REMIX-FABLE-V376 (D5): the Remix button's run, as on the phone: the 31 scenarios of [ScenariosRemix.LISTE]
 * played in their order, in ONE session of the real app (what a scenario leaves is what the next one finds), on a
 * short phone screen (360 x 780 dp), with two songs already separated and a tutorial left open by an earlier run. Each must end
 * green, and no tutorial panel may show once a scenario's « Quitter » is done (D1).
 *
 * What it cannot say: the engine's real sound (the probe is made up from the ▶ touched), the separation of the MP3
 * themselves, the phone's own speed and its screen going to sleep.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "fr-rFR-w360dp-h780dp")
internal abstract class RemixParcoursSeance {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @get:Rule
    val tmp = TemporaryFolder()

    protected val h = AppHarness(compose)

    private val here: MainThread = object : MainThread {
        override fun <T> run(block: () -> T): T = block()
        override fun pause(ms: Long) {
            runCatching { compose.mainClock.advanceTimeBy(ms) }
            ComposeRuleDriver(compose).idle(minOf(ms, 200L))
        }
    }
    protected val driver: InAppDriver = InAppDriver(here)

    /** The two songs are on the phone before the Remix reads its list (it reads it once, when it is made). */
    @Before
    fun songsThenAppViewModels() {
        // Robolectric has no native engine: the bench's stand-in reads the stems, so the song's board comes as on a phone.
        com.pocketstudio.engine.NativeEngine.sink = com.pocketstudio.app.human.BenchEngine()
        song(SETS[0], "remix-exemple-1", 220.0)
        song(SETS[1], "remix-exemple-2", 330.0)
        h.appViewModelsOfThisTest()
    }

    @After
    fun back() {
        h.finish()
        com.pocketstudio.engine.NativeEngine.sink = null
        SETS.forEach { StemStore.dirFor(h.app, it).deleteRecursively() }
    }

    /** The phone: the real screens through the in-app driver; the engine made up from what was touched (no engine here). */
    protected inner class Telephone(private val d: InAppDriver) : JourneyDriver by d, Sonde, Appli {
        /** The robot's own finger (Robot.kt), as on the phone. */
        private val doigt = Portee(d, here)
        override fun scrollTo(tag: String) = doigt.scrollTo(tag)
        override fun longClick(tag: String) = doigt.longClick(tag)
        var playing = false

        /** « Boucle » in the cut screen: a preview, the transport stays still (L-B2). */
        var boucle = false
        var trace = false
        override fun click(tag: String) {
            if (tag in TOGGLES) playing = !playing
            if (tag == "cut_loop") boucle = !boucle
            if (tag.startsWith("live_pad_") || tag.startsWith("live_full_pad_") || tag.startsWith("cut_piece_play_")) playing = true
            if (tag in STOPS) playing = false
            if (trace) println("    TOUCHE $tag ${d.bornes(tag)} dans ${d.bornes("cut_screen")}")
            doigt.click(tag)
        }
        override fun lire() = Sonde.Lecture(0, 0.2f, if (playing || boucle) 0.5f else 0f, false, true, playing, cpuWorst = 0.3f, gapWorst = 1f)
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

    /** A separated song on the phone: twelve seconds of notes with breaths between them, a beat every half second. */
    private fun song(set: String, name: String, hz: Double) {
        val dir = StemStore.dirFor(h.app, set)
        dir.mkdirs()
        val rate = 44_100
        val frames = rate * SECONDS
        listOf("drums", "bass", "other", "vocals").forEachIndexed { i, stem ->
            val data = FloatArray(frames * 2)
            for (f in 0 until frames) {
                val t = f.toDouble() / rate
                val v = if (stem == "drums") {
                    val inBeat = t % 0.5
                    if (inBeat < 0.05) (0.8 * sin(2 * PI * 80 * inBeat) * (1 - inBeat / 0.05)).toFloat() else 0f
                } else {
                    // A two-second phrase, then half a second of silence (shifted: the middle of the zoomed curve is inside a phrase).
                    val inPhrase = (t + 0.6) % 2.5
                    if (inPhrase < 2.0) (0.4 * sin(2 * PI * hz * (i + 1) * t)).toFloat() else 0f
                }
                data[2 * f] = v
                data[2 * f + 1] = v
            }
            FloatWav.write(File(dir, "$stem.wav"), data, 0, frames, 2, rate)
        }
        StemStore.commit(dir, name, SECONDS.toDouble(), SongInfo(bpm = 120.0, firstBeat = 0.0, root = 9, minor = true))
    }

    protected fun the31Scenarios() {
        // A tutorial left open by an earlier run, as on Benjamin's phone.
        val id = "remix-parcours-" + System.nanoTime()
        val tuto = h.app.getSharedPreferences("tuto", 0)
        tuto.edit().clear().commit()
        tuto.edit().putString(id, TutoProgress("techno", TutoLevel.Facile, active = true).encode()).commit()
        // The ready-to-play pads (« Boucle de kick », « Clap »…) the phone's engine makes when the Live first opens:
        // no engine here, so they are put on the project as that step leaves them.
        h.start(projectId = id) {
            songWithTracks()
            session.edit { p ->
                p.copy(live = LiveStarter.applied(p.live, LiveStarter.PADS.indices.associateWith { LiveStarter.Made("starter-$it.wav", LiveStarter.PADS[it].beats) }))
            }
        }

        val t = Telephone(driver)
        val carnet = Carnet(tmp.newFile())
        val s = Scenarios(
            Journey(t), t, t, carnet, tmp.newFolder(), ecran = driver::ecran, saisir = driver::saisir, regler = driver::regler,
            paquet = ScenariosRemix.PAQUET, enHaut = driver::enHaut, texte = driver::texte, taillePolice = driver::taillePolice,
            textes = driver::textes, bornes = driver::bornes, coche = driver::coche,
            ecouteMs = 1_000, decrochagesMs = 1_000, sauvegardeMs = 20_000, liveMs = 5_000, liveEcouteMs = 1_000, effetEcouteMs = 1_000, styleEcouteMs = 1_000, courtMs = 1_000,
        )
        val only = System.getProperty("ps.bench.styles")?.split(',')?.filter { it.isNotBlank() }
        t.trace = only != null
        val bad = mutableListOf<String>()
        var seen = 0
        for (etape in s.etapes()) {
            if (only != null && only.none { etape.name.endsWith(it) }) continue
            val from = carnet.lines().size
            t.playing = false
            t.boucle = false
            driver.deadlineMs = System.currentTimeMillis() + etape.maxMs
            val err = runCatching { etape.work(driver.deadlineMs) }.exceptionOrNull()
            val lines = carnet.lines().drop(from)
            val feu = lines.lastOrNull { it.kind == Carnet.FEU && it.step == etape.name }?.text
            val tutoBack = "tuto_panel" in driver.ecran()
            println("REMIX-PARCOURS ${etape.name}: ${feu ?: "sans feu"}${if (tutoBack) " [TUTO REVENU]" else ""} ${err?.message.orEmpty().take(200)}")
            if (feu?.startsWith("vert") != true || tutoBack) {
                lines.filter { it.kind != Carnet.FEU }.takeLast(if (only != null) 40 else 6).forEach { println("    ${it.kind}: ${it.text.take(if (only != null) 3000 else 400)}") }
                if (only != null) println("    ECRAN: " + driver.ecran().joinToString(","))
                if (only != null) println("    BORNES: " + DEBUG_TAGS.joinToString(" | ") { "$it=${driver.bornes(it)}" })
                if (only != null) println("    FENETRES: " + android.view.inspector.WindowInspector.getGlobalWindowViews().joinToString(" | ") { v ->
                    val o = IntArray(2).also { v.getLocationOnScreen(it) }
                    "${v.javaClass.simpleName} ${v.width}x${v.height}@${o[0]},${o[1]} shown=${v.isShown} att=${v.isAttachedToWindow}"
                })
                bad += "${etape.name}: ${feu ?: err?.message ?: "sans feu"}${if (tutoBack) " [tuto revenu]" else ""}"
            }
            seen++
        }
        if (only == null) assertTrue("31 scenarios expected, $seen played", seen == 31)
        assertTrue("${bad.size} of $seen not green:\n" + bad.joinToString("\n"), bad.isEmpty())
    }

    protected companion object {
        val SETS = listOf("remix-parcours-a", "remix-parcours-b")
        const val SECONDS = 12
        val TOGGLES = setOf("thumb_play", "top_song", "live_play", "padlive_play", "remix_play", "board_play")
        val STOPS = setOf("live_stop_all", "live_pads_full_stop")
        val DEBUG_TAGS = listOf("cut_screen", "cut_here", "cut_remove", "cut_count", "cut_piece_0", "cut_piece_play_0", "cut_to_track", "remix_cut_thumb", "top_mode", "live_pad_chooser")
    }
}

/** The 31 scenarios on a short phone (360×780), and the Remix screens they found short. */
internal class RemixParcoursVraieAppliTest : RemixParcoursSeance() {
    @Test
    fun the31ScenariosEndGreenInOneRunAndNoTutorialComesBack() = the31Scenarios()

    /** D3: « La chanson dépasse la fin du morceau » closed once does not come back for that song. */
    @Test
    fun theNoticeClosedOnceStaysClosedForThatSong() {
        h.app.getSharedPreferences("tuto", 0).edit().clear().commit()
        h.start()
        val j = Journey(Telephone(driver))
        fun pick() {
            j.tap("tab_Sons")
            j.tap("sons_Remix")
            j.await("remix_start")
            j.tap(j.tagsMatching(Regex("use_.+")).first())
            j.idle(500)
            if (j.exists("import_go")) j.tap("import_go")
            j.await("remix_project")
        }
        pick()
        j.await("notice_lengthen")
        j.tap("notice_close")
        j.awaitGone("notice_lengthen")
        // The same song chosen again (a scenario after another): said once, it is not said again.
        h.vm.clearRemix()
        j.idle(500)
        pick()
        j.idle(1_000)
        assertTrue("the notice closed for this song is back: ${driver.ecran()}", !j.exists("notice") && !j.exists("notice_lengthen"))
        assertTrue("the notice still waits behind the screen", h.vm.notice.value == null)
    }

    /**
     * D5: « Découper la chanson » in the real app (under the studio's bars, not alone on a page): on a short phone its
     * curve and « Couper ici » are on screen on arrival. With the top bar above it the cut had 372 dp of the 780, and
     * its curve, its tools and its pieces shared a 22 dp slot.
     */
    @Test
    fun theCutShowsItsCurveAndItsToolsOnAShortPhone() {
        h.app.getSharedPreferences("tuto", 0).edit().clear().commit()
        h.start()
        val j = Journey(Telephone(driver))
        j.tap("tab_Sons")
        j.tap("sons_Remix")
        j.await("remix_start")
        j.tap(j.tagsMatching(Regex("use_.+")).first())
        j.idle(500)
        if (j.exists("import_go")) j.tap("import_go")
        j.await("remix_project")
        j.idle(1_000)
        if (j.exists("notice_close")) j.tap("notice_close")
        j.tap("remix_cut_thumb")
        j.await("cut_screen")
        j.tap("cut_auto")
        j.tap("cut_auto_1")
        j.await("cut_piece_0")
        j.idle(500)
        val density = compose.activity.resources.displayMetrics.density
        val wave = driver.bornes("cut_wave")
        val here = driver.bornes("cut_here")
        assertTrue("the curve shows ${wave?.let { it.height / density }} dp of itself (cut: ${driver.bornes("cut_screen")})", wave != null && wave.height / density >= 100f)
        assertTrue("« Couper ici » is cut by the list's edge: $here", here != null && here.height / density >= 40f)
        // Leaving the cut gives the studio's bar back.
        j.tap("cut_close")
        j.await("top_mode")
    }

    /**
     * Lot REMIX-SON-V377 (D3): « Mes bouts » on a short phone, in the real app: the button is whole on the song's screen,
     * and its sheet shows a piece and the places to put it without a scroll (the sheet's 340 dp left the list the height
     * of the song's name: every piece was under the fold).
     */
    @Test
    fun myPiecesShowsAPieceOnAShortPhoneWithoutAScroll() {
        h.app.getSharedPreferences("tuto", 0).edit().clear().commit()
        com.pocketstudio.app.remix.WorkshopTestKit.seed(com.pocketstudio.app.remix.CutShelfStore.of(h.app), SETS[0], "remix-parcours-a", 3)
        h.start { songWithTracks() }
        val j = Journey(Telephone(driver))
        val density = compose.activity.resources.displayMetrics.density
        val screen = compose.activity.window.decorView.height.toFloat()
        fun dp(tag: String) = driver.bornes(tag)?.let { "%.0f..%.0f".format(it.top / density, it.bottom / density) }
        j.tap("tab_Structure")
        j.await("my_pieces")
        val button = driver.bornes("my_pieces")
        assertTrue("« Mes bouts » is not whole on the screen: ${dp("my_pieces")} of ${screen / density}", button != null && button.height / density >= 48f && button.bottom <= screen)
        j.tap("my_pieces")
        j.await("my_pieces_sheet")
        j.idle(500)
        val seen = driver.ecran().filter { it.startsWith("workshop") }.joinToString(" | ") { "$it=${dp(it)}" }
        val tile = driver.ecran().firstOrNull { it.startsWith("workshop_tile_") }?.let { driver.bornes(it) }
        assertTrue("no piece is seen in « Mes bouts » without a scroll: $seen", tile != null && tile.height / density >= 48f)
        val pads = driver.bornes("workshop_to_pads")
        assertTrue("« Sur un pad » is not whole under the pieces: $seen", pads != null && pads.height / density >= 48f && pads.bottom <= screen)
        val sheet = driver.bornes("my_pieces_sheet")!!
        val scrim = driver.bornes("my_pieces_scrim")!!
        assertTrue("the song is out of sight over the sheet: $seen", (sheet.top - scrim.top) / density >= 40f)
    }

    /**
     * Lot REMIX-SON-V377 (D4, Benjamin's phone, v37.6): on the reference phone (852 dp) the cut stays under the studio's
     * bars; with « Reprendre le tuto » shown too it had 444 dp, its curve 2 dp and no piece in sight (the robot's
     * « cut_count pas trouvée »). Squeezed that much, it takes the bars' room as it does on a shorter phone.
     */
    @Test
    @Config(qualifiers = "fr-rFR-w392dp-h852dp")
    fun theCutKeepsItsCurveAndItsPiecesUnderAPausedTutorial() {
        val id = "remix-son-v377-" + System.nanoTime()
        val tuto = h.app.getSharedPreferences("tuto", 0)
        tuto.edit().clear().commit()
        tuto.edit().putString(id, TutoProgress("techno", com.pocketstudio.model.tuto.TutoLevel.Facile, active = false).encode()).commit()
        h.start(projectId = id)
        val j = Journey(Telephone(driver))
        val density = compose.activity.resources.displayMetrics.density
        fun dp(tag: String) = driver.bornes(tag)?.let { "%.0f..%.0f".format(it.top / density, it.bottom / density) }
        j.tap("tab_Sons")
        j.tap("sons_Remix")
        j.await("remix_start")
        j.tap(j.tagsMatching(Regex("use_.+")).first())
        j.idle(500)
        if (j.exists("import_go")) j.tap("import_go")
        j.await("remix_project")
        j.idle(1_000)
        if (j.exists("notice_close")) j.tap("notice_close")
        assertTrue("the test's premise: « Reprendre le tuto » is shown before the cut opens", driver.bornes("tuto_resume") != null)
        j.tap("remix_cut_thumb")
        j.await("cut_screen")
        j.tap("cut_auto")
        j.tap("cut_auto_1")
        j.await("cut_piece_0")
        j.idle(500)
        val seen = listOf("tuto_resume", "cut_screen", "cut_wave", "cut_here", "cut_count", "cut_piece_0", "scroll_hint", "cut_send").joinToString(" | ") { "$it=${dp(it)}" }
        fun tall(tag: String) = (driver.bornes(tag)?.height ?: 0f) / density
        assertTrue("the curve is squeezed: $seen", tall("cut_wave") >= 90f)
        assertTrue("« Couper ici » is squeezed: $seen", tall("cut_here") >= 40f)
        assertTrue("« Tes bouts » is not in sight: $seen", tall("cut_count") >= 16f)
        // The pieces wait under the tools, as on a short phone: one is in sight, or « ↓ N autres » says they are below.
        assertTrue("no piece and no « ↓ N autres » under « Tes bouts »: $seen", tall("cut_piece_0") > 0f || driver.bornes("scroll_hint") != null)
    }
}

/**
 * Lot REMIX-SON-V377: the same run on Benjamin's phone (392×852), where the cut stays under the studio's bars. A class of
 * its own: each run of the 31 scenarios takes about 17 minutes, so the CI shards (scripts/ci/shards.py) can put them
 * side by side.
 */
@Config(qualifiers = "fr-rFR-w392dp-h852dp")
internal class RemixParcoursTelephoneReferenceTest : RemixParcoursSeance() {
    @Test
    fun the31ScenariosEndGreenOnTheReferencePhoneToo() = the31Scenarios()
}
