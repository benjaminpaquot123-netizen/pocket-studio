package com.pocketstudio.bentest

import android.Manifest
import android.content.res.Configuration
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import com.pocketstudio.bentest.SimuPilote.Companion.NON
import com.pocketstudio.bentest.SimuPilote.Companion.OUI
import com.pocketstudio.bentest.SimuPilote.Companion.PASSER
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Lot BENTEST-SIMU: Benjamin uses BenStudio Test from end to end on its real screen ([BenTestActivity]), written blind from
 * the lot's sheet (docs/lots/BENTEST-SIMU.md). The numbers are the sheet's points. The microphone is refused all along.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp")
class SimuBenjaminTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    private val p by lazy { SimuPilote(compose, BenTestActivity::class.java) }
    private lateinit var projets: Map<String, String>

    private fun lesProjets() = File(p.app.filesDir, "projects").walkTopDown().filter { it.isFile }.associate { it.path to it.readText() + it.lastModified() }

    @Before
    fun unTelephoneAvecDesProjets() {
        shadowOf(p.app).denyPermissions(Manifest.permission.RECORD_AUDIO)
        for (n in 1..2) File(p.app.filesDir, "projects/simu-$n/project.json").apply { parentFile!!.mkdirs() }.writeText("{\"simu\":$n}")
        projets = lesProjets()
    }

    /** 5: whatever was done, the projects are the same, byte for byte. */
    @After
    fun lesProjetsNontPasBouge() {
        p.fermer()
        assertEquals(projets, lesProjets())
    }

    private fun rien(l: List<String>) = assertTrue(l.joinToString("\n", "${l.size} défaut(s) :\n"), l.isEmpty())

    /** Same control as before the interruption, the pack opened again if the home is shown. */
    private fun memeControle(quoi: String, avant: List<String>, n: Int = 1) {
        println("SIMU $quoi : ${if (p.enPaquet()) "toujours dans le paquet" else "revenu à l'accueil"}")
        if (!p.enPaquet()) {
            assertFalse("$quoi : un paquet arrêté ne doit pas être vert", p.vert(n))
            p.entrer(n)
        }
        assertEquals(quoi, avant, p.controle())
    }

    @Test
    fun p1_theHomeShowsOnlyThePacksAndTheReport() {
        p.ouvrir()
        p.photo("1-accueil-neuf")
        println("SIMU accueil : ${p.textes()}")
        val n = p.paquets()
        rien(p.intrus())
        assertTrue(p.trouve(SimuPilote.RAPPORT))
        assertEquals("aucun vert au départ, sur ${n.size}", emptyList<Int>(), p.verts())
    }

    /** 2, 3 and 4: every pack to its end (one with three ❌ and a skipped one); all green; the report holds it all. */
    @Test
    fun p2_everyPackIsPlayedToItsEnd() {
        p.ouvrir()
        val joues = p.paquets().map { n ->
            p.jouer(n, chaque = { if (it == 0) p.photo("2-paquet-$n") }) { i -> if (n == 1 && i in 1..3) NON else if (n == 1 && i == 5) PASSER else OUI }.also {
                assertTrue("paquet $n fini : pas vert", p.vert(n))
                println("SIMU paquet $n : ${it.vus.size} contrôles, ${p.textesDe("bentest_paquet_$n")}")
            }
        }
        p.photo("2-accueil-tout-vert")
        rien(p.doublons(joues))
        assertTrue("les 3 ❌ se lisent sur le paquet 1 : ${p.textesDe("bentest_paquet_1")}", Regex("(^|\\D)3(\\D|$)").containsMatchIn(p.textesDe("bentest_paquet_1")))
        val r = p.rapport()
        assertNotNull("rien n'est partagé : ${p.message}", r)
        println("SIMU rapport : ${r!!.nom} ${r.noms}")
        rien(p.ecarts(r, joues, emptyList()))
        // Sent twice: the same answers again.
        val deux = p.rapport()
        assertNotNull("deuxième envoi : rien n'est partagé : ${p.message}", deux)
        rien(p.ecarts(deux!!, joues, emptyList()))
    }

    @Test
    fun p3_aStoppedPackIsNotGreenAndResumesEvenAfterAForcedStop() {
        p.ouvrir()
        val avant = p.jouer(1, arret = 7).vus.last().textes
        p.retour()
        assertTrue("retour arrière : l'accueil", p.surAccueil())
        assertFalse(p.controleur.get().isFinishing)
        assertFalse("à moitié : pas vert", p.vert(1))
        val dit = p.textesDe("bentest_paquet_1_avancement")
        assertTrue("l'avancement dit 7 : « $dit »", Regex("(^|\\D)7(\\D|$)").containsMatchIn(dit))
        p.photo("3-accueil-a-moitie")
        memeControle("après un retour arrière", avant)
        p.tuerEtRouvrir()
        memeControle("après une fermeture forcée", avant)
    }

    /** 4: no green, then one, with another pack half done: the file holds the green one and nothing else. */
    @Test
    fun p4_theReportTakesOnlyTheGreenPacks() {
        p.ouvrir()
        val moitie = p.jouer(1, arret = 5) { if (it == 2) NON else OUI }
        p.accueil()
        val zero = p.rapport()
        p.photo("4-rapport-sans-vert")
        println("SIMU rapport sans vert : ${zero?.noms} ${p.message}")
        if (zero == null) assertTrue("rien ne se passe et rien n'est dit", p.message.isNotEmpty()) else rien(p.ecarts(zero, emptyList(), listOf(moitie)))
        val vert = p.jouer(2) { if (it == 0) NON else OUI }
        assertEquals(listOf(2), p.verts())
        val un = p.rapport()
        assertNotNull("rien n'est partagé : ${p.message}", un)
        rien(p.ecarts(un!!, listOf(vert), listOf(moitie)))
    }

    @Test
    fun p5_aCallAndTheScreenOffKeepThePlace() {
        p.ouvrir()
        val avant = p.jouer(1, arret = 4).vus.last().textes
        p.controleur.pause()
        p.controleur.resume()
        p.poser()
        memeControle("après un appel", avant)
        p.controleur.pause().stop()
        p.controleur.restart().start().resume()
        p.poser()
        memeControle("après l'écran éteint", avant)
    }

    @Test
    fun p5_turningThePhoneKeepsThePlace() {
        p.ouvrir()
        val avant = p.jouer(1, arret = 4).vus.last().textes
        RuntimeEnvironment.setQualifiers("w640dp-h360dp-land")
        p.controleur.configurationChange(Configuration(p.app.resources.configuration))
        p.poser()
        p.photo("5-rotation")
        memeControle("après une rotation", avant)
        p.toucher(OUI)
        assertTrue(p.controle() != avant)
    }

    /** A double touch answers one control, never the next one unseen. */
    @Test
    fun p5_aDoubleTouchAnswersOneControl() {
        p.ouvrir()
        val ordre = p.jouer(1, arret = 3).vus.map { it.textes }
        p.fermer()
        Robot.dir(p.app).deleteRecursively()
        p.ouvrir()
        p.entrer(1)
        assertEquals("le paquet repart au début, sans ses réponses", ordre[0], p.controle())
        p.toucherDeuxFois(OUI)
        assertEquals("un double toucher", ordre[1], p.controle())
    }

    @Test
    fun p5_bigTextKeepsEveryButtonInReach() {
        RuntimeEnvironment.setFontScale(2f)
        p.ouvrir()
        p.photo("5-grand-texte-accueil")
        val dernier = p.paquets().last()
        p.jouer(dernier, chaque = { if (it == 0) p.photo("5-grand-texte-paquet") }) { if (it % 3 == 0) NON else if (it % 3 == 1) PASSER else OUI }
        assertTrue(p.vert(dernier))
        assertNotNull("rien n'est partagé : ${p.message}", p.rapport())
    }

    /** Installed over v37.7 with its old results: it opens, nothing is green, the old answers never reach the report. */
    @Test
    fun p5_theUpdateOverV377() {
        val d = File(p.app.filesDir, "bentest").apply { mkdirs() }
        File(d, "nettoye-37.txt").writeText("1\n")
        File(d, "recette.tsv").writeText("DIALOG-47\tok\tancienne note simu\t37.7.44\t1766000000000\nSEA-28\tnon\tancienne note simu\t37.7.44\t1766000001000\nligne abimee")
        File(d, "carnet.tsv").writeText("debut\ts\nplantage\ts\tancienne note simu\n")
        p.ouvrir()
        p.photo("5-mise-a-jour")
        assertEquals("aucun vert hérité", emptyList<Int>(), p.verts())
        val r = p.rapport()
        if (r != null) assertFalse("les anciens résultats partent dans le rapport", "ancienne note simu" in r.tout || "SEA-28" in r.tout)
        val un = p.jouer(1)
        val apres = p.rapport()
        assertNotNull("rien n'est partagé : ${p.message}", apres)
        rien(p.ecarts(apres!!, listOf(un), emptyList()))
        assertFalse("ancienne note simu" in apres.tout)
    }

    /** 6: every name between « » in an instruction is written in the app (its place is checked by eye, in the report). */
    @Test
    fun p6_everyNamedButtonExistsInTheApp() {
        p.ouvrir()
        val joues = p.paquets().map { p.jouer(it) }
        val appli = listOf("src/main/java", "src/main/res", "src/main/assets").flatMap { File(it).walkTopDown().filter { f -> f.isFile && f.extension in setOf("kt", "xml", "json") } }
            .joinToString("\n") { it.readText() }.replace("\\'", "'").replace('’', '\'').replace('\u00a0', ' ').replace('\u202f', ' ')
        val out = mutableListOf<String>()
        val feuille = File("build/simu-captures/consignes.txt").apply { parentFile!!.mkdirs(); writeText("") }
        for (j in joues) for (i in j.vus.indices) {
            val dit = j.cle(i)
            feuille.appendText("${j.numero}.${i + 1}\t$dit\n")
            if (Regex("Va dans « [^»]+ » et regarde").containsMatchIn(dit)) out += "consigne vague : ${j.numero}.${i + 1} $dit"
            for (m in Regex("«[\\s\\u00a0\\u202f]*([^»]+?)[\\s\\u00a0\\u202f]*»").findAll(dit)) {
                if (m.groupValues[1].replace('’', '\'').replace('\u00a0', ' ') !in appli) out += "introuvable dans l'appli : « ${m.groupValues[1]} » (${j.numero}.${i + 1})"
            }
        }
        rien(out)
    }
}
