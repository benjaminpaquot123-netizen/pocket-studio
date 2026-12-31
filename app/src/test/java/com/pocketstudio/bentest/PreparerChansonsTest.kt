package com.pocketstudio.bentest

import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.journey.Journey
import com.pocketstudio.app.journey.JourneyDriver
import com.pocketstudio.app.remix.SongInfo
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.separation.Demucs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * REMIX-PRET (Benjamin, 2026-12-17: « Un bouton qui me mène dans Remix pour faire mes 2 chansons. Ensuite je relance
 * BenStudio Test, je lance les 30 scénarios, et il sait déjà que les 2 musiques sont intégrées. »). It replaces the
 * run's import step « remix_importer » (ScenariosRemixTest.theFirstStepBringsTheSongsAndNoLaterOneAsksAgain and
 * theButtonSaysToBringTheMp3sFirst, RemixImportSurimpTest.theImportStepShowsItsInstructionOverTheStudioBeforeWaiting
 * and theImportStepWaitsForBothSeparatedSongs) and the ungated « Remix » button (ScenariosRemixTest.theHomeHasOneRemixButton).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class PreparerChansonsTest {
    @get:Rule
    val tmp = TemporaryFolder()

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val deux = listOf("remix-exemple-1", "remix-exemple-2")

    /** (2) What the button says: ready only with both songs, else what is missing. */
    @Test
    fun theStatusSaysReadyOnlyWithBothSongs() {
        assertEquals("2 chansons prêtes ✓", ChansonsRemix.etat(deux))
        assertEquals("2 chansons prêtes ✓", ChansonsRemix.etat(listOf("remix-exemple-2.mp3", "Autre", "remix-exemple-1.mp3")))
        val aucune = ChansonsRemix.etat(emptyList())
        assertTrue(aucune, "remix-exemple-1" in aucune && "remix-exemple-2" in aucune && "✓" !in aucune)
        val une = ChansonsRemix.etat(listOf("remix-exemple-1"))
        assertTrue(une, "remix-exemple-2" in une && "remix-exemple-1" !in une && "✓" !in une)
        assertFalse(ChansonsRemix.pretes(listOf("remix-exemple-1")))
    }

    /** (2) After the app is closed and reopened: the separated songs are read from the phone's disk, a half-written one does not count. */
    @Test
    fun theSongsAreReadFromTheSeparatedOnesOnDisk() {
        val app = ApplicationProvider.getApplicationContext<android.content.Context>()
        fun separee(cle: String, nom: String, finie: Boolean) {
            val dir = StemStore.dirFor(app, cle).apply { mkdirs() }
            Demucs.STEMS.forEach { File(dir, "$it.wav").writeBytes(ByteArray(4)) }
            if (finie) StemStore.commit(dir, nom, 10.0, SongInfo())
        }
        separee("a", "remix-exemple-1", finie = true)
        separee("b", "remix-exemple-2", finie = false)
        assertFalse(ChansonsRemix.pretes(ChansonsRemix.noms(app)))
        separee("b", "remix-exemple-2", finie = true)
        assertTrue(ChansonsRemix.noms(app).toString(), ChansonsRemix.pretes(ChansonsRemix.noms(app)))
    }

    /** (1)(2) Lot BENTEST-NEUF (Benjamin, 2026-12-29: « Et tu fais un uniquement des paquets de 50 à cliquet avec un vert quand c'est fait. »): the button to prepare the songs is in the pack that needs them, with their status; a touch opens the Remix. */
    @Test
    fun thePackOpensTheRemixAndSaysTheStatus() {
        var ouvert = 0
        val remix = listOf(EssaiPaquets.paquet(1, ScenariosRemix.LISTE.take(3).map { it.id }))
        compose.setContent { BenTestScreen(Robot.Etat(), emptyList(), BenTestActions(preparerRemix = { ouvert++ }), chansonsRemix = deux.take(1), paquets = remix) }
        compose.onNodeWithTag("bentest_paquet_1").performScrollTo().performClick()
        compose.onNodeWithTag("bentest_remix_etat").assertTextContains(ChansonsRemix.etat(deux.take(1)), substring = true)
        compose.onNodeWithTag("bentest_preparer_remix").performScrollTo().performClick()
        assertEquals(1, ouvert)
    }

    /** (3) Without both songs the Remix checks do not start and the pack says so; with them they start. */
    @Test
    fun theRemixRunWaitsForTheSongs() {
        val ids = ScenariosRemix.LISTE.take(3).map { it.id }
        val e = EssaiPaquets(listOf(EssaiPaquets.paquet(1, ids)), chansons = deux.take(1))
        compose.setContent { e.Ecran() }
        compose.onNodeWithTag("bentest_paquet_1").performScrollTo().performClick()
        assertTrue(e.joues.toString(), e.joues.isEmpty())
        compose.onNodeWithTag("bentest_preparer_remix").assertExists()
        e.chansons = deux
        compose.waitForIdle()
        compose.onNodeWithTag("bentest_lancer").performScrollTo().performClick()
        assertEquals(listOf(1 to ids), e.joues)
    }

    /** (3) No step asks to import any more: the first one finds the two songs already there and plays one. */
    @Test
    fun theRunHasNoImportStep() {
        val liste = ScenariosRemix.LISTE
        assertTrue(liste.none { it.id == "remix_importer" })
        for (s in liste) assertTrue(s.id, !Regex("[Ii]mporte|[Aa]pporte").containsMatchIn(s.label + s.geste))
        val premier = liste.first()
        val ops = premier.geste.orEmpty().removePrefix(ScenariosRemix.PREFIXE).split(';').filter { it.isNotBlank() }
        assertTrue(ops.toString(), ops.any { it.startsWith("compte=stems_.+~2") })
        assertTrue(ops.toString(), "tapexpsans=use_.+~remix_project" in ops)
        assertTrue(premier.maxMs.toString(), premier.maxMs <= 5 * 60_000L)
    }

    private class Ecran(
        val tags: MutableSet<String>,
        val touches: MutableList<String> = mutableListOf(),
        val auToucher: (String, MutableSet<String>) -> Unit = { _, _ -> },
    ) : JourneyDriver, Sonde {
        override fun count(tag: String, merged: Boolean) = if (tag in tags) 1 else 0
        override fun bounds(tag: String) = Rect(0f, 0f, 10f, 10f)
        override fun scrollTo(tag: String) = Unit
        override fun click(tag: String) { touches += tag; auToucher(tag, tags) }
        override fun idle(ms: Long) = Thread.sleep(minOf(ms, 5))
        override fun tags(pattern: Regex) = tags.filter { pattern.matches(it) }
        override fun lire() = Sonde.Lecture(xruns = 0, cpu = 0.3f, peak = 0f, nonFinite = false, running = true, playing = false, buffer = 192, rate = 48_000)
    }

    private fun joueur(e: Ecran) = ScenariosTour10(
        Journey(e), e, Carnet(File(tmp.newFolder(), "c.tsv")), ecran = { e.tags.toList() }, texte = { null },
        auStudio = {}, auChoix = {}, jouer = { "joue" }, arreter = {}, retour = {}, orienter = {}, deleguer = { _, g -> g },
        echellePolice = { 1f }, largeurDp = { 360 }, langue = { "fr" }, attenteMs = 50, consigne = {},
    )

    /** (3) « tapexpsans »: a song put in the project only when none is there yet. */
    @Test
    fun aSongIsPutInTheProjectOnlyWhenNoneIs() {
        val vide = Ecran(mutableSetOf("stems_a", "stems_b", "use_a", "use_b"))
        joueur(vide).jouerRecette("remix_z", "tapexpsans=use_.+~remix_project")
        assertEquals(listOf("use_a"), vide.touches)
        val plein = Ecran(mutableSetOf("stems_a", "use_a", "remix_project"))
        joueur(plein).jouerRecette("remix_z", "tapexpsans=use_.+~remix_project")
        assertEquals(emptyList<String>(), plein.touches)
    }

    /**
     * (3) Fresh review (REMIX-PRET): « Jouer avec mon morceau » opens the song_import sheet, and the song only reaches
     * the project on « import_go ». The first step's own ops, from the touch to « vu=remix_project », go through it.
     */
    @Test
    fun theFirstStepConfirmsTheImportSheet() {
        val ops = ScenariosRemix.LISTE.first().geste.orEmpty().split(';')
        val debut = ops.indexOfFirst { it.startsWith("tapexpsans=") }
        val fin = ops.indexOfFirst { it.startsWith("vu=remix_project") || it.startsWith("grissans=^remix_project") }
        assertTrue(ops.toString(), debut >= 0 && fin > debut)
        val e = Ecran(mutableSetOf("stems_a", "stems_b", "use_a", "use_b")) { tag, tags ->
            when (tag) {
                "use_a" -> tags += listOf("song_import", "import_go", "import_cancel")
                "import_go" -> { tags -= setOf("song_import", "import_go", "import_cancel"); tags += "remix_project" }
            }
        }
        val r = joueur(e).jouerRecette("remix_z", ops.subList(debut, fin + 1).joinToString(";"))
        assertEquals(listOf("use_a", "import_go"), e.touches)
        assertTrue(r.toString(), "remix_project" in e.tags)
    }

    /**
     * REMIX-PLANTAGE (4): after the bench's reset the Remix opens on its home, no song in the project, the separated
     * songs still on the shelf. A Pro and a Simple scenario put the first one in the project themselves before waiting
     * for remix_project, instead of going grey « il faut une chanson séparée ».
     */
    @Test
    fun theScenariosOpenTheFirstSeparatedSongThemselves() {
        val pro = ScenariosRemix.LISTE.first { it.id == "remix_ouvrir" }
        val simple = ScenariosRemix.LISTE.first { "mode_card_simple" in it.geste.orEmpty() }
        for (s in listOf(pro, simple)) {
            val ops = s.geste.orEmpty().removePrefix(ScenariosRemix.PREFIXE).split(';')
            val debut = ops.indexOf("vu=remix_start@8000") + 1
            val fin = ops.indexOfFirst { it.startsWith("grissans=") }
            assertTrue(ops.toString(), debut > 0 && fin >= debut)
            val e = Ecran(mutableSetOf("remix_start", "stems_a", "stems_b", "use_a", "use_b")) { tag, tags ->
                when (tag) {
                    "use_a" -> tags += listOf("song_import", "import_go", "import_cancel")
                    "import_go" -> { tags -= setOf("song_import", "import_go", "import_cancel"); tags += "remix_project" }
                }
            }
            val r = runCatching { joueur(e).jouerRecette("remix_z", ops.subList(debut, fin + 1).joinToString(";")) }
            assertTrue("${s.id}: $r", r.getOrNull().orEmpty().startsWith("vérifié") && "remix_project" in e.tags)
            assertEquals(s.id, listOf("use_a", "import_go"), e.touches)
        }
    }

    /**
     * REMIX-PLANTAGE (4), fresh review: « Mettre dans mon projet » may show the song in the project a moment after the
     * touch; the scenarios wait for it before going grey, instead of reading the screen once.
     */
    @Test
    fun aSongShownLateInTheProjectIsWaitedFor() {
        val s = ScenariosRemix.LISTE.first { it.id == "remix_ouvrir" }
        val ops = s.geste.orEmpty().removePrefix(ScenariosRemix.PREFIXE).split(';')
        val debut = ops.indexOf("vu=remix_start@8000") + 1
        val fin = ops.indexOfFirst { it.startsWith("grissans=") }
        val tags: MutableSet<String> = java.util.concurrent.ConcurrentHashMap.newKeySet()
        tags += listOf("remix_start", "stems_a", "use_a")
        val e = Ecran(tags) { tag, t ->
            when (tag) {
                "use_a" -> t += listOf("song_import", "import_go")
                "import_go" -> { t -= setOf("song_import", "import_go"); Thread { Thread.sleep(1_500); t += "remix_project" }.start() }
            }
        }
        val r = runCatching { joueur(e).jouerRecette("remix_z", ops.subList(debut, fin + 1).joinToString(";")) }
        assertTrue(r.toString(), r.getOrNull().orEmpty().startsWith("vérifié"))
    }

    /**
     * REMIX-PLANTAGE (6): the whole list the retests pick from (« tous ») gets the Remix button's guard: without both
     * songs its Remix steps are left out (they would only go grey), with them they are kept.
     */
    @Test
    fun theWholeRunLeavesTheRemixOutWithoutTheSongs() {
        val etapes = listOf(Etape("autre", "Autre", 1_000) { "" }) + ScenariosRemix.LISTE.map { s -> Etape(s.id, s.label, s.maxMs) { "" } }
        assertEquals(listOf("autre"), ChansonsRemix.garde(etapes, listOf("remix-exemple-1")).map { it.name })
        assertEquals(etapes, ChansonsRemix.garde(etapes, deux))
    }
}
