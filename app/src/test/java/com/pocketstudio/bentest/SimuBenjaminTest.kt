package com.pocketstudio.bentest

import android.Manifest
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.hasScrollAction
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
 * the lot's sheet (docs/lots/BENTEST-SIMU.md), then fitted to the delivered screens. The numbers are the sheet's points. The
 * microphone is refused all along. The robot's own checks need the real studio and its engine, which Robolectric has not:
 * [SimuRobot] stands in for the robot, writing the very logbook it writes; the app reads it by itself.
 */
internal class SimuRobot(private val app: android.app.Application) {
    enum class Dit(val code: String) { OK("ok"), RATE("non"), A_LA_MAIN("passe") }

    /** What the report must hold, by control: ok, non, passe. */
    val attendu = mutableMapOf<String, String>()

    private fun f(nom: String) = File(Robot.dir(app).apply { mkdirs() }, nom)

    /**
     * The run a touch on pack [n] starts, everything ready but the songs, the big font (unless [police]), Benjamin's presence
     * and the microphone. [coupe]: the app dies in that check (counted from 0), begun and never ended.
     */
    fun joue(n: Int, coupe: Int = Int.MAX_VALUE, police: Boolean = false, dit: (String) -> Dit = { Dit.OK }): List<String> {
        val notes = Robot.reponsesPaquets(app).lire()
        val main = Robot.aLaMain(app).lire().keys
        val manque = Paquets.Besoin.entries.toSet() - (if (police) setOf(Paquets.Besoin.POLICE) else emptySet())
        val ids = Paquets.aJouer(PaquetsListe.numero(n)!!.ids, notes, main, manque)
        if (ids.isEmpty()) return ids
        Robot.carnet(app).nouveauPassage(BenTestVersion.NOM)
        f("passage.txt").writeText(Robot.PAQUET)
        f("paquet-numero.txt").writeText("$n")
        Retest.ecrireChoix(f("retest.txt"), ids)
        val c = Robot.carnet(app)
        ids.forEachIndexed { i, id ->
            if (i > coupe) return@forEachIndexed
            c.add(Carnet.DEBUT, id)
            if (i == coupe) return@forEachIndexed
            when (val d = dit(id)) {
                Dit.OK -> c.add(Carnet.REUSSI, id, "simulé").also { attendu[id] = d.code }
                Dit.RATE -> c.add(Carnet.ECHEC, id, "raté simulé").also { attendu[id] = d.code }
                Dit.A_LA_MAIN -> c.add(Carnet.REUSSI, id, Scenarios.NON_MESURE + " : simulé").also { if (Paquets.controle(id) == null) attendu[id] = d.code }
            }
        }
        if (coupe == Int.MAX_VALUE) c.add(Carnet.FINI, "", "")
        Robot.etatEssai(Robot.Etat())
        Robot.look(app)
        return ids
    }

    /** The control asked now, by the app's own order. */
    fun demande(n: Int): String = Paquets.prochaine(PaquetsListe.numero(n)!!.ids, Robot.reponsesPaquets(app).lire(), Robot.aLaMain(app).lire().keys)!!

    /**
     * The report's table against the answers of the [verts], line by line: nothing missing, nothing wrong, nothing more. In
     * rapport.md a ❌ is told twice on purpose: under « Ce qui ne marche pas », then in its pack.
     */
    fun ecarts(r: SimuPilote.Rapport, verts: List<Int>): List<String> {
        val table = r.entrees.entries.firstOrNull { it.key.endsWith("reponses.tsv") }?.value ?: return listOf("pas de reponses.tsv : ${r.noms}")
        val lignes = table.lines().drop(1).filter { it.isNotBlank() }.map { it.split('\t') }
        val lu = lignes.map { Triple(it[0], it[1], it[2]) }
        val du = verts.flatMap { n -> PaquetsListe.numero(n)!!.ids.map { Triple("$n", it, attendu[it] ?: "passe") } }
        val texte = r.entrees.entries.first { it.key.endsWith("rapport.md") }.value.lines()
        val signe = mapOf("ok" to "✅", "non" to "❌", "passe" to "passé")
        return (du - lu.toSet()).map { "manque ou faux dans reponses.tsv : $it ; lu ${lu.filter { l -> l.second == it.second }}" } +
            (lu - du.toSet()).map { "en trop dans reponses.tsv : $it" } +
            lu.groupBy { it.second }.filter { it.value.size > 1 }.map { "deux fois dans reponses.tsv : ${it.key}" } +
            du.filter { d -> texte.count { "`${d.second}`" in it } != (if (d.third == "non") 2 else 1) || texte.any { "`${d.second}`" in it && !it.startsWith("- ${signe[d.third]}") } }.map { "rapport.md : pas une ligne juste pour $it ; lu ${texte.filter { l -> "`${it.second}`" in l }}" } +
            PaquetsListe.TOUS.filter { it.numero !in verts }.flatMap { it.ids }.filter { id -> texte.any { "`$id`" in it } }.map { "en trop dans rapport.md : $it" }
    }
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp")
class SimuBenjaminTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    private val p by lazy { SimuPilote(compose, BenTestActivity::class.java).apply { oubli = { Robot.etatEssai(Robot.Etat()) } } }
    private val robot by lazy { SimuRobot(p.app) }

    /** The robot's run, then the pack played by hand; what the robot cannot judge is asked ([main]: everything it can ask). */
    private fun joue(n: Int, arret: Int = Int.MAX_VALUE, police: Boolean = false, chaque: (Int) -> Unit = {}, dit: (String) -> SimuRobot.Dit = { SimuRobot.Dit.A_LA_MAIN }, reponses: (Int) -> String = { OUI }): Joue {
        robot.joue(n, police = police, dit = dit)
        if (p.vert(n)) return Joue(n, emptyList())
        return p.jouer(n, arret, chaque) { i ->
            reponses(i).also { r ->
                val id = robot.demande(n)
                val c = Paquets.controle(id)!!
                assertTrue("paquet $n, question ${i + 1} : l'écran ne montre pas le contrôle $id ; vu ${p.textes()}", c.geste in p.textesDe("bentest_geste") && c.attendu in p.textesDe("bentest_attendu"))
                robot.attendu[id] = mapOf(OUI to "ok", NON to "non", PASSER to "passe").getValue(r)
            }
        }
    }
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
        // The phone's own permissions are the only thing allowed besides (fiche BENTEST-NEUF, 1: « accords micro »).
        rien(p.intrus().filterNot { "[bentest_allow_" in it })
        assertTrue(p.trouve(SimuPilote.RAPPORT))
        assertEquals("aucun vert au départ, sur ${n.size}", emptyList<Int>(), p.verts())
    }

    /** 2, 3 and 4: every pack to its end (one with three ❌ and a skipped one); all green; the report holds it all. */
    @Test
    fun p2_everyPackIsPlayedToItsEnd() {
        p.ouvrir()
        val joues = p.paquets().map { n ->
            var ecran = 0
            p.prepare = { p.photo("2-paquet-$n-preparation-${++ecran}") }
            // Pack 1: the robot finds nothing wrong, three ❌ and a skipped one by hand. The others: a robot's ❌ now and then.
            joue(n, chaque = { if (it == 0) p.photo("2-paquet-$n") }, dit = { id -> if (n > 1 && id.hashCode() % 7 == 0) SimuRobot.Dit.RATE else if (id.hashCode() % 2 == 0) SimuRobot.Dit.OK else SimuRobot.Dit.A_LA_MAIN }) { i -> if (n == 1 && i in 1..3) NON else if (n == 1 && i == 5) PASSER else OUI }.also {
                assertTrue("paquet $n fini : pas vert", p.vert(n))
                val rates = PaquetsListe.numero(n)!!.ids.count { id -> robot.attendu[id] == "non" }
                assertTrue("paquet $n : $rates ❌ à lire, vu ${p.textesDe("bentest_paquet_$n")}", rates == 0 || Regex("(^|\\D)$rates ❌").containsMatchIn(p.textesDe("bentest_paquet_$n")))
                println("SIMU paquet $n : ${it.vus.size} contrôles, ${p.textesDe("bentest_paquet_$n")}")
            }
        }
        p.photo("2-accueil-tout-vert")
        rien(p.doublons(joues))
        assertTrue("les 3 ❌ se lisent sur le paquet 1 : ${p.textesDe("bentest_paquet_1")}", Regex("(^|\\D)3(\\D|$)").containsMatchIn(p.textesDe("bentest_paquet_1")))
        val r = p.rapport()
        assertNotNull("rien n'est partagé : ${p.message}", r)
        println("SIMU rapport : ${r!!.nom} ${r.noms} annonce : ${p.annonce}")
        rien(robot.ecarts(r, (1..7).toList()))
        // Sent twice: the same answers again.
        val deux = p.rapport()
        assertNotNull("deuxième envoi : rien n'est partagé : ${p.message}", deux)
        rien(robot.ecarts(deux!!, (1..7).toList()))
    }

    @Test
    fun p3_aStoppedPackIsNotGreenAndResumesEvenAfterAForcedStop() {
        p.ouvrir()
        val avant = joue(1, arret = 7).vus.last().textes
        p.retour()
        assertTrue("retour arrière : l'accueil", p.surAccueil())
        assertFalse(p.controleur.get().isFinishing)
        assertFalse("à moitié : pas vert", p.vert(1))
        val dit = p.textesDe("bentest_paquet_1_avancement")
        val faits = PaquetsListe.numero(1)!!.ids.count { it in Robot.reponsesPaquets(p.app).lire() }
        assertEquals("l'avancement", "$faits sur 50", dit)
        p.photo("3-accueil-a-moitie")
        memeControle("après un retour arrière", avant)
        p.tuerEtRouvrir()
        memeControle("après une fermeture forcée", avant)
    }

    /** 4: no green, then one, with another pack half done: the file holds the green one and nothing else. */
    @Test
    fun p4_theReportTakesOnlyTheGreenPacks() {
        p.ouvrir()
        val moitie = joue(1, arret = 5) { if (it == 2) NON else OUI }
        p.accueil()
        val zero = p.rapport()
        p.photo("4-rapport-sans-vert")
        println("SIMU rapport sans vert : ${zero?.noms} ${p.message}")
        assertTrue("sans vert, rien ne part et c'est dit : ${zero?.noms} ${p.message}", zero == null && p.message.any { it.isNotBlank() })
        val vert = joue(2) { if (it == 0) NON else OUI }
        assertEquals(listOf(2), p.verts())
        val un = p.rapport()
        assertNotNull("rien n'est partagé : ${p.message}", un)
        println("SIMU un vert : ${p.annonce} ; ${moitie.vus.size} et ${vert.vus.size} questions")
        rien(robot.ecarts(un!!, listOf(2)))
    }

    @Test
    fun p5_aCallAndTheScreenOffKeepThePlace() {
        p.ouvrir()
        val avant = joue(1, arret = 4).vus.last().textes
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
        val avant = joue(1, arret = 4).vus.last().textes
        RuntimeEnvironment.setQualifiers("w640dp-h360dp-land")
        // Android makes the screen again: closed with its state, opened with it.
        p.controleur.recreate()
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
        val ordre = joue(1, arret = 3).vus.map { it.textes }
        p.fermer()
        Robot.dir(p.app).deleteRecursively()
        p.ouvrir()
        robot.joue(1) { SimuRobot.Dit.A_LA_MAIN }
        p.entrer(1)
        assertEquals("le paquet repart au début, sans ses réponses", ordre[0], p.controle())
        val avant = Robot.reponsesPaquets(p.app).lire().keys
        p.toucherDeuxFois(OUI)
        val ecrits = Robot.reponsesPaquets(p.app).lire().keys - avant
        p.photo("5-double-toucher")
        assertEquals("un double toucher a écrit une réponse à $ecrits", 1, ecrits.size)
        assertEquals("un double toucher", ordre[1], p.controle())
    }

    /** The same with ❌ and « Passer », slow and quick double touches; and on a pack and the report button of the home. */
    @Test
    fun p5_aDoubleTouchElsewhereDoesOneThing() {
        p.ouvrir()
        val defauts = mutableListOf<String>()
        // One touch, then a double one: both must lead to the same screen, with nothing answered.
        for (n in listOf(1, 4)) for (ecart in listOf(80L, 200L, 350L, 450L)) {
            val vus = listOf(false, true).map { double ->
                if (double) p.toucherDeuxFois("bentest_paquet_$n", ecart) else p.toucher("bentest_paquet_$n")
                p.photo("5-paquet-$n-" + if (double) "double" else "simple")
                if (Robot.reponsesPaquets(p.app).lire().isNotEmpty()) defauts += "paquet $n : une réponse écrite"
                p.textes().filterNot { it.startsWith("Test ") || it.startsWith("Étape : ") }.also { p.fermer(); Robot.dir(p.app).deleteRecursively(); p.ouvrir() }
            }
            println("SIMU paquet $n à $ecart ms : simple ${vus[0]} ; double ${vus[1]}")
            if (vus[0] != vus[1]) defauts += "paquet $n à $ecart ms : le double toucher mène ailleurs : ${vus[1]}"
        }
        robot.joue(1) { SimuRobot.Dit.A_LA_MAIN }
        p.entrer(1)
        for (ecart in listOf(80L, 200L, 350L, 450L)) for (tag in listOf(OUI, NON, PASSER)) {
            val id = robot.demande(1)
            val avant = Robot.reponsesPaquets(p.app).lire().keys
            p.toucherDeuxFois(tag, ecart)
            val ecrits = Robot.reponsesPaquets(p.app).lire().keys - avant
            println("SIMU double toucher $tag à $ecart ms : demandé $id, écrit $ecrits")
            if (ecrits != setOf(id)) defauts += "$tag à $ecart ms : demandé $id, écrit $ecrits"
        }
        p.accueil()
        p.toucherDeuxFois(SimuPilote.RAPPORT, 120)
        p.photo("5-double-rapport")
        println("SIMU double toucher sur le rapport : ${p.textes()}")
        rien(defauts)
    }

    /** Can he miss « Passer »? Where it stands on a 360 × 640 and a 392 × 852 screen, before any scroll, at every question of pack [n]. */
    private fun passerSousLesYeux(nom: String) {
        p.ouvrir()
        var total = 0; var caches = 0; var non = 0; var mots = 0; var essai = 0
        for (n in p.paquets()) joue(n, chaque = {
            total++
            if (!p.enVue(PASSER)) { caches++; if (caches == 1) p.photo("6-passer-$nom") }
            if (!p.enVue(OUI) || !p.enVue(NON)) non++
            // The answers have the bottom of the screen for themselves: what is left under the fold is counted, not judged.
            if (!p.enVue("bentest_geste") || !p.enVue("bentest_attendu")) { mots++; if (mots == 1) p.photo("d-mots-sous-le-pli-$nom") }
            if (!p.enVue("bentest_studio")) essai++
        }, reponses = { PASSER }, police = true)
        println("SIMU « Passer » $nom : hors de l'écran sans défiler à $caches question(s) sur $total ; ✅ ou ❌ hors de l'écran à $non")
        println("SIMU D $nom : consigne pas entière sans défiler à $mots question(s) sur $total ; « Ouvrir BenStudio pour essayer » pas entier à $essai")
        assertTrue("aucune question vue", total > 0)
        assertEquals("questions sur $total avec « Passer », ✅ ou ❌ coupé, sans défiler", 0 to 0, caches to non)
    }

    @Test
    fun p6_isPasserSeenOnASmallScreenInBigText() {
        RuntimeEnvironment.setFontScale(2f)
        passerSousLesYeux("petit-grand-texte")
    }

    @Test
    @Config(qualifiers = "w392dp-h852dp")
    fun p6_isPasserSeenOnThePhoneInBigText() {
        RuntimeEnvironment.setFontScale(2f)
        passerSousLesYeux("telephone-grand-texte")
    }

    /** The phone lying down: not in the fiche's sizes, so only a cut answer is a fault. */
    @Test
    @Config(qualifiers = "w852dp-h392dp-land")
    fun p6_isPasserSeenLyingDown() = passerSousLesYeux("couche")

    @Test fun p6_isPasserSeenOnASmallScreen() = passerSousLesYeux("petit")

    @Test
    @Config(qualifiers = "w392dp-h852dp")
    fun p6_isPasserSeenOnThePhone() = passerSousLesYeux("telephone")

    /**
     * BENTEST-CMA47, 2: the answers keep the bottom of the screen, so the words often end under the fold. While something is
     * below, « ↓ La suite » says so; at the bottom it is gone. ✅, ❌ and « Passer » stay whole all along.
     */
    private fun suiteAnnoncee(nom: String) {
        p.ouvrir()
        val mots = listOf("bentest_geste", "bentest_attendu", "bentest_studio")
        val signe = "scroll_hint"
        var total = 0; var dessous = 0
        val defauts = mutableListOf<String>()
        fun reponsesEntieres(ou: String, id: String) { for (t in listOf(OUI, NON, PASSER)) if (!p.enVue(t)) defauts += "$id $ou : « $t » coupé" }
        for (n in p.paquets()) joue(n, chaque = {
            total++
            val id = robot.demande(n)
            reponsesEntieres("en haut", id)
            // Something lies below: a word of the question cut, or anything else the words' area can still scroll to.
            val reste = compose.onAllNodes(hasScrollAction()).onFirst().fetchSemanticsNode().config[SemanticsProperties.VerticalScrollAxisRange].maxValue() > 0f
            if (mots.all(p::enVue) && !reste) {
                if (p.la(signe)) defauts += "$id : le signe est là alors que tout est à l'écran"
            } else {
                dessous++
                if (!p.enVue(signe)) { defauts += "$id : du texte sous le pli, aucun signe"; if (defauts.size == 1) p.photo("e-suite-sans-signe-$nom") }
                else if (dessous == 1) p.photo("e-suite-$nom")
                // A thumb that slides to the very end of the words (the first scrolling area: the answers' bar has its own).
                val zone = compose.onAllNodes(hasScrollAction()).onFirst()
                zone.performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, 100_000f) }
                p.poser()
                val bas = zone.fetchSemanticsNode().config[SemanticsProperties.VerticalScrollAxisRange].let { it.value() >= it.maxValue() }
                if (!bas || !p.enVue("bentest_studio")) defauts += "$id : le bas de la question ne se rejoint pas"
                if (p.la(signe)) defauts += "$id : le signe reste alors que je suis en bas"
                if (dessous == 1) p.photo("e-suite-en-bas-$nom")
                reponsesEntieres("en bas", id)
            }
        }, reponses = { PASSER }, police = true)
        println("SIMU E suite $nom : texte sous le pli à $dessous question(s) sur $total ; ${defauts.size} défaut(s)")
        assertTrue("aucune question vue", total > 0)
        assertTrue(defauts.take(12).joinToString("\n", "${defauts.size} défaut(s) sur $total questions :\n"), defauts.isEmpty())
    }

    @Test fun p7_moreBelowIsSaidOnASmallScreen() = suiteAnnoncee("petit")

    @Test
    fun p7_moreBelowIsSaidOnASmallScreenInBigText() {
        RuntimeEnvironment.setFontScale(2f)
        suiteAnnoncee("petit-grand-texte")
    }

    @Test
    @Config(qualifiers = "w392dp-h852dp")
    fun p7_moreBelowIsSaidOnThePhone() = suiteAnnoncee("telephone")

    @Test
    @Config(qualifiers = "w392dp-h852dp")
    fun p7_moreBelowIsSaidOnThePhoneInBigText() {
        RuntimeEnvironment.setFontScale(2f)
        suiteAnnoncee("telephone-grand-texte")
    }

    @Test
    fun p5_bigTextKeepsEveryButtonInReach() {
        RuntimeEnvironment.setFontScale(2f)
        p.ouvrir()
        p.photo("5-grand-texte-accueil")
        val dernier = p.paquets().last()
        // The last pack holds the checks in big text, pack 1 questions by hand.
        var questions = 0
        for (n in listOf(dernier, 1)) {
            joue(n, police = true, chaque = { if (n == 1) questions++; if (it == 0) p.photo("5-grand-texte-paquet-$n") }) { if (it % 3 == 0) NON else if (it % 3 == 1) PASSER else OUI }
            assertTrue("paquet $n", p.vert(n))
        }
        assertTrue("aucune question vue en grand texte", questions > 0)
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
        joue(1)
        val apres = p.rapport()
        assertNotNull("rien n'est partagé : ${p.message}", apres)
        rien(robot.ecarts(apres!!, listOf(1)))
        assertFalse("ancienne note simu" in apres.tout)
    }

    /** 2: what the packs hold is what the robot can play or Benjamin can judge: else it is « passé » without being played. */
    @Test
    fun p2_everyCheckCanReallyBePlayedOrAsked() {
        val tous = PaquetsListe.TOUS.flatMap { it.ids }
        println("SIMU paquets : ${PaquetsListe.TOUS.map { it.ids.size }} = ${tous.size}")
        assertTrue(PaquetsListe.TOUS.all { it.ids.size in 1..50 })
        assertEquals("doublons", emptyMap<String, Int>(), tous.groupingBy { it }.eachCount().filter { it.value > 1 })
        val f = File(Robot.dir(p.app).apply { mkdirs() }, "passage.txt").apply { writeText(Robot.PAQUET) }
        Retest.ecrireChoix(File(f.parentFile, "retest.txt"), tous)
        val offerts = Robot.etapes(p.app).map { it.name }.toSet()
        assertEquals("ni jouable par le robot, ni demandé", emptyList<String>(), tous.filter { !Paquets.pourBenjamin(it) && it !in offerts })
    }

    /** 3: the app dies in the robot's 6th check: not green, « 5 sur 50 », nothing in the report; the same pack goes on. */
    @Test
    fun p3_aRobotCutInHalfGoesOnWhereItWas() {
        // The first opening of a version wipes the older results: the run comes after it, as in life.
        p.ouvrir()
        p.fermer()
        val ids = robot.joue(1, coupe = 5)
        p.ouvrir()
        assertFalse(p.vert(1))
        assertEquals("5 sur 50", p.textesDe("bentest_paquet_1_avancement"))
        assertEquals(null, p.rapport())
        p.photo("3-robot-coupe")
        val avant = Robot.carnet(p.app).toutes().size
        p.toucher("bentest_paquet_1")
        p.photo("3-robot-au-travail")
        println("SIMU robot reparti : ${p.textes()}")
        assertTrue(Robot.etat.value.running)
        p.toucher("bentest_arreter")
        println("SIMU arrêt demandé : ${p.textes()}")
        val fin = System.currentTimeMillis() + 240_000
        while (Robot.etat.value.running && System.currentTimeMillis() < fin) { shadowOf(android.os.Looper.getMainLooper()).idle(); Thread.sleep(50) }
        val suite = Robot.carnet(p.app).toutes().drop(avant)
        println("SIMU suite : ${suite.map { it.kind + " " + it.step }}")
        assertFalse("le robot ne s'arrête pas", Robot.etat.value.running)
        val rejoues = suite.filter { it.kind == Carnet.DEBUT }.map { it.step }
        assertTrue("rejoue ce qui était fait : $rejoues", rejoues.none { it in ids.take(5) })
        assertTrue("pas de nouveau passage", suite.none { it.kind == Carnet.PASSAGE })
    }

    /** 6: every name between « » in an instruction is written in the app (its place is checked by eye, in the report). */
    @Test
    fun p6_everyNamedButtonExistsInTheApp() {
        p.ouvrir()
        val joues = p.paquets().map { joue(it) }
        val appli = listOf("src/main/java", "src/main/res", "src/main/assets", "../project-model/src/main/kotlin/com/pocketstudio/model/SoundLibrary.kt", "../project-model/src/main/kotlin/com/pocketstudio/model/StyleRecipes.kt", "../project-model/src/main/kotlin/com/pocketstudio/model/i18n/I18n.kt", "../project-model/src/main/resources/tutos").flatMap { File(it).walkTopDown().filter { f -> f.isFile && f.extension in setOf("kt", "xml", "json") } }
            .joinToString("\n") { it.readText() }.replace("\\'", "'").replace('’', '\'').replace('\u00a0', ' ').replace('\u202f', ' ')
        val out = mutableListOf<String>()
        val feuille = File("build/simu-captures/consignes.txt").apply { parentFile!!.mkdirs(); writeText("") }
        for (j in joues) for (i in j.vus.indices) {
            val dit = j.cle(i)
            feuille.appendText("${j.numero}.${i + 1}\t$dit\n")
            if (Regex("Va dans « [^»]+ » et regarde").containsMatchIn(dit)) out += "consigne vague : ${j.numero}.${i + 1} $dit"
            for (m in Regex("«[\\s\\u00a0\\u202f]*([^»]+?)[\\s\\u00a0\\u202f]*»").findAll(dit)) {
                // Checked by hand: a text that must NOT be seen; a sentence built from a model (StemBoardRouter.kt:615).
                if (m.groupValues[1] in setOf("Ta chanson est vide", "… est sur le pad live 1")) continue
                // Built by the app from a name or a number: read on the real screen and touched in SimuConsignesTest (CMA-47, CMA-11).
                if (m.groupValues[1] in setOf("Créer la partie « Drop", "+ … · Drop", "↓ … autres", "× 4")) continue
                if (m.groupValues[1].replace('’', '\'').replace('\u00a0', ' ') !in appli) out += "introuvable dans l'appli : « ${m.groupValues[1]} » (${j.numero}.${i + 1})"
            }
        }
        rien(out)
    }
}
