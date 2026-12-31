package com.pocketstudio.bentest

import android.app.Application
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File
import java.util.zip.ZipFile

/**
 * Lot BENTEST-NEUF (Benjamin, 2026-12-29: « Et tu fais un uniquement des paquets de 50 à cliquet avec un vert quand
 * c'est fait. Et quand on clique en bas sur générer rapport il prend uniquement les vert. »): the packs' list and rules.
 */
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class PaquetsTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private val app: Application get() = RuntimeEnvironment.getApplication()

    @Before
    fun avant() { Robot.dir(app).deleteRecursively() }

    @After
    fun apres() { Robot.dir(app).deleteRecursively() }

    private fun repondreTout(n: Int, sauf: Map<String, Recette.Reponse> = emptyMap()) =
        PaquetsListe.TOUS[n - 1].ids.forEach { Robot.repondre(app, it, sauf[it] ?: Recette.Reponse.OUI) }

    // The list.

    @Test
    fun fiftyChecksAPackOnlyTheLastMayHoldFewerAndNoneTwice() {
        val tous = PaquetsListe.TOUS
        assertTrue(tous.size > 1)
        assertEquals((1..tous.size).toList(), tous.map { it.numero })
        tous.dropLast(1).forEach { assertEquals(it.sujet, 50, it.ids.size) }
        assertTrue(tous.last().ids.size in 1..50)
        assertTrue(tous.all { it.sujet.isNotBlank() })
        val ids = tous.flatMap { it.ids }
        assertEquals(emptyList<String>(), ids.groupBy { it }.filter { it.value.size > 1 }.keys.toList())
    }

    /** Every check the app knows is in a pack, or its exit is written with its reason: none is lost in silence. */
    @Test
    fun noCheckIsLostAndNoneIsUnknown() {
        Robot.dir(app).mkdirs()
        val etapes = listOf(Robot.TOUT, Robot.SCENARIOS, Robot.GUIDES, Robot.OREILLE, Robot.MICRO, Robot.ECLAIR).flatMap { p ->
            File(Robot.dir(app), "paquet.txt").writeText(Scenarios.COMPLET)
            Robot.etapes(app, p, retest = false).map { it.name }
        }.toSet()
        val controles = RecetteReprise.CONTROLES.map { if (RecetteRobot.automatique(it)) RecetteRobot.scenarioId(it.id) else it.id }.toSet()
        val connus = etapes + controles
        val offerts = PaquetsListe.TOUS.flatMap { it.ids }.toSet()
        val retires = listOf("../docs/audits/ultra/bentest-neuf-retires.tsv", "docs/audits/ultra/bentest-neuf-retires.tsv").map(::File).first { it.exists() }
            .readLines().filter { it.isNotBlank() && !it.startsWith("#") }.drop(1).map { it.split('\t') }
        assertTrue("each exit has its reason and its proof", retires.all { it.size == 4 && it[1].isNotBlank() && it[3].isNotBlank() })
        val prealables = setOf("ouverture", "micro_ouverture", "oreille_ouverture")
        val sortis = Scenarios.PASSES_V23 + Scenarios.VERTS_ROBOT_V23
        assertEquals("unknown", emptySet<String>(), offerts - connus)
        assertEquals("lost", emptySet<String>(), connus - offerts - retires.map { it[0] }.toSet() - prealables - sortis)
        assertEquals("removed and still there", emptySet<String>(), retires.map { it[0] }.toSet() intersect offerts)
        // A duplicate leaves only if the check that replaces it is kept.
        retires.filter { it[1] == "doublon" }.forEach { assertTrue("${it[0]} → ${it[2]}", it[2] in offerts) }
        assertEquals("each check has words for its report", emptyList<String>(), offerts.filter { id -> Paquets.controle(id) == null && Robot.etapesPaquets(app).none { it.name == id } })
    }

    // How far.

    @Test
    fun finishedMeansEveryAnswerGivenTheCrossesIncluded() {
        val ids = (1..50).map { "c$it" }
        fun notes(n: Int, r: (Int) -> Recette.Reponse = { Recette.Reponse.OUI }) = ids.take(n).mapIndexed { i, id -> id to Recette.Note(r(i)) }.toMap()
        Paquets.avancement(ids, notes(23)).let { assertEquals("23 sur 50", it.ligne()); assertFalse(it.fini) }
        assertFalse(Paquets.avancement(ids, notes(49)).fini)
        val a = Paquets.avancement(ids, notes(50) { if (it < 2) Recette.Reponse.NON else if (it == 2) Recette.Reponse.PASSE else Recette.Reponse.OUI })
        assertTrue(a.fini)
        assertEquals("47 ✅, 2 ❌, 1 passé", a.detail())
        assertFalse("an empty pack is not finished", Paquets.avancement(emptyList(), emptyMap()).fini)
    }

    @Test
    fun theAnnouncementCountsTheGreenPacksOnly() {
        assertNull(Paquets.annonce(emptyList()))
        val trois = (1..3).map { n -> EssaiPaquets.paquet(n, (1..50).map { "p$n-$it" }) }
        assertEquals("1 paquet vert, 50 contrôles", Paquets.annonce(trois.take(1)))
        assertEquals("3 paquets verts, 150 contrôles", Paquets.annonce(trois))
        val notes = (trois[0].ids + trois[2].ids.drop(1)).associateWith { Recette.Note(Recette.Reponse.OUI) }
        assertEquals(listOf(1), Paquets.verts(notes, trois).map { it.numero })
    }

    // The robot's word.

    private fun carnet(vararg l: Triple<String, String, String>) =
        Carnet(File(tmp.newFolder(), "carnet.tsv")).also { c -> l.forEach { (k, id, t) -> c.add(k, id, t) } }.lines()

    private fun reporter(lines: List<Carnet.Ligne>, ids: List<String>, avant: (Recette.Carnet) -> Unit = {}): Pair<Map<String, Recette.Note>, Map<String, Recette.Note>> {
        val d = tmp.newFolder()
        val notes = Recette.Carnet(File(d, "n.tsv"), BenTestVersion.NOM).also(avant)
        val main = Recette.Carnet(File(d, "m.tsv"), BenTestVersion.NOM)
        Paquets.reporter(lines, ids, notes, main)
        return notes.lire() to main.lire()
    }

    @Test
    fun theRobotsLightsBecomeAnswers() {
        val (a, b, c, d) = EssaiPaquets.ROBOT
        val lines = carnet(
            Triple(Carnet.DEBUT, a, ""), Triple(Carnet.REUSSI, a, "ok"),
            Triple(Carnet.DEBUT, b, ""), Triple(Carnet.ECHEC, b, "le son se coupe à la mesure 3"),
            Triple(Carnet.DEBUT, c, ""),
        )
        val (notes, main) = reporter(lines, listOf(a, b, c, d))
        assertEquals(Recette.Reponse.OUI, notes[a]?.reponse)
        assertEquals(Recette.Reponse.NON, notes[b]?.reponse)
        assertTrue(notes[b]!!.texte, notes[b]!!.texte.contains("mesure 3"))
        assertNull("still playing: no answer yet", notes[c])
        assertNull("not played: no answer yet", notes[d])
        assertTrue(main.isEmpty())
    }

    /** An answer given stays: the logbook read again never writes over it. */
    @Test
    fun anAnswerAlreadyGivenIsNeverReplaced() {
        val a = EssaiPaquets.ROBOT[0]
        val (notes, _) = reporter(carnet(Triple(Carnet.DEBUT, a, ""), Triple(Carnet.REUSSI, a, "ok")), listOf(a)) { it.noter(a, Recette.Reponse.NON, "vu") }
        assertEquals(Recette.Reponse.NON, notes[a]?.reponse)
    }

    /** A run over leaves nothing in the air: what was not played is « passé », or asked by hand when it can be. */
    @Test
    fun aRunOverLeavesNothingWithoutAnAnswer() {
        val seul = EssaiPaquets.ROBOT.first { Paquets.controle(it) == null }
        val aussiMain = EssaiPaquets.ROBOT.first { Paquets.controle(it) != null }
        val (notes, main) = reporter(carnet(Triple(Carnet.FINI, "", "")), listOf(seul, aussiMain))
        assertEquals(Recette.Reponse.PASSE, notes[seul]?.reponse)
        assertTrue(notes[seul]!!.texte, notes[seul]!!.texte.contains(Paquets.PAS_JOUE))
        assertNull(notes[aussiMain])
        assertNotNull(main[aussiMain])
    }

    /** Benjamin away when the ear's « retour » question came: « passé », never a ❌ he did not say (relecture M1). */
    @Test
    fun aQuestionLeftWithoutAnAnswerIsNeverACross() {
        val id = "oreille_8_retour"
        val (notes, _) = reporter(carnet(Triple(Carnet.DEBUT, id, ""), Triple(Carnet.ECHEC, id, "pas de réponse"), Triple(Carnet.FINI, "", "")), listOf(id))
        assertEquals(Recette.Reponse.PASSE, notes[id]?.reponse)
        assertEquals("pas de réponse à temps", notes[id]?.texte)
    }

    // The order of a pack: the robot, what it waits for, the questions.

    @Test
    fun theRobotFirstThenWhatItNeedsThenTheQuestions() {
        val libre = EssaiPaquets.ROBOT[0]
        val remix = ScenariosRemix.LISTE[0].id
        val main = EssaiPaquets.MAIN[0]
        val ids = listOf(main, remix, libre)
        val tout = Paquets.Besoin.entries.toSet()
        assertEquals(listOf(libre), Paquets.aJouer(ids, emptyMap(), emptySet(), tout))
        val notes = mapOf(libre to Recette.Note(Recette.Reponse.OUI))
        assertEquals(Paquets.Besoin.REMIX to listOf(remix), Paquets.aPreparer(ids, notes, emptySet(), tout))
        assertEquals("prepared, it is played", listOf(remix), Paquets.aJouer(ids, notes, emptySet(), emptySet()))
        assertEquals(main, Paquets.prochaine(ids, notes, emptySet()))
        assertNull(Paquets.prochaine(ids, notes + (main to Recette.Note(Recette.Reponse.PASSE)), emptySet()))
    }

    /** The robot's timed questions wait for Benjamin to say he is there: never asked to an empty room (relecture M2). */
    @Test
    fun theTimedQuestionsWaitForBenjaminToBeThere() {
        val minutees = PaquetsListe.TOUS.flatMap { it.ids }.filter { it.startsWith("oreille_") || it == "sortie_change" || it == "economie_energie" }
        assertEquals(10, minutees.size)
        assertEquals(emptyList<String>(), minutees.filter { Paquets.besoin(it)?.name != "PRESENCE" })
        assertEquals(emptyList<String>(), Paquets.aJouer(minutees, emptyMap(), emptySet(), Paquets.Besoin.entries.toSet()))
    }

    // On the disk, and the report.

    /** The answers are on the disk: the app closed and opened again finds « 23 sur 50 ». */
    @Test
    fun theAnswersOutliveTheApp() {
        val p = PaquetsListe.TOUS[0]
        p.ids.take(23).forEach { Robot.repondre(app, it, Recette.Reponse.OUI) }
        assertEquals("23 sur 50", Paquets.avancement(p.ids, Robot.reponsesPaquets(app).lire()).ligne())
        Robot.synchroniser(app)
        assertEquals("23 sur 50", Paquets.avancement(p.ids, Robot.reponses.value.notes).ligne())
    }

    @Test
    fun aPackDoneAgainForgetsItsOwnAnswersOnly() {
        repondreTout(1); repondreTout(2)
        Robot.refaire(app, PaquetsListe.TOUS[0])
        assertEquals(listOf(2), Paquets.verts(Robot.reponsesPaquets(app).lire()).map { it.numero })
        assertEquals(0, Paquets.avancement(PaquetsListe.TOUS[0].ids, Robot.reponsesPaquets(app).lire()).faits)
    }

    @Test
    fun nothingGreenMakesNoReport() {
        PaquetsListe.TOUS[0].ids.dropLast(1).forEach { Robot.repondre(app, it, Recette.Reponse.OUI) }
        assertNull(Robot.annonce(app))
        assertNull(Robot.writeReport(app))
        assertFalse(Robot.share(app))
    }

    /** Only the green packs leave, with every answer of theirs, ❌ and « passé » included. */
    @Test
    fun theReportTakesTheGreenPacksOnlyWithAllTheirAnswers() {
        val (un, deux, trois) = PaquetsListe.TOUS
        repondreTout(1, mapOf(un.ids[3] to Recette.Reponse.NON, un.ids[4] to Recette.Reponse.PASSE))
        repondreTout(3)
        deux.ids.take(20).forEach { Robot.repondre(app, it, Recette.Reponse.NON) }
        assertEquals("2 paquets verts, 100 contrôles", Robot.annonce(app)?.texte)
        ZipFile(Robot.writeReport(app)!!.zip).use { z ->
            fun lire(n: String) = z.getInputStream(z.getEntry(n)).readBytes().toString(Charsets.UTF_8)
            val lignes = lire("reponses.tsv").trim().lines().drop(1).map { it.split('\t') }
            assertEquals(un.ids + trois.ids, lignes.map { it[1] })
            assertEquals(Recette.Reponse.NON.code, lignes[3][2])
            assertEquals(Recette.Reponse.PASSE.code, lignes[4][2])
            val md = lire("rapport.md")
            assertTrue(md, md.contains("2 paquets verts, 100 contrôles"))
            assertTrue(md, md.contains("98 ✅, 1 ❌, 1 passé"))
            assertTrue(md, md.contains("## Paquet 1") && md.contains("## Paquet 3") && !md.contains("## Paquet 2"))
            deux.ids.forEach { assertFalse(it, md.contains("`$it`")) }
        }
    }

    private fun lireZip(nom: String): String = ZipFile(Robot.writeReport(app)!!.zip).use { z -> z.getInputStream(z.getEntry(nom)).readBytes().toString(Charsets.UTF_8) }

    /** An answer given on another version says so, or a ❌ since repaired would look like today's (relecture M3). */
    @Test
    fun anAnswerOfAnotherVersionSaysWhichOne() {
        val p = PaquetsListe.TOUS[0]
        val avant = Recette.Carnet(File(Robot.dir(app), "paquets.tsv"), "1.2.3")
        avant.noter(p.ids[0], Recette.Reponse.NON, "bloqué")
        avant.noter(p.ids[1], Recette.Reponse.OUI)
        p.ids.drop(2).forEach { Robot.repondre(app, it, Recette.Reponse.OUI) }
        val md = lireZip("rapport.md")
        assertTrue(md, md.contains("- 2 réponses données sur la version 1.2.3"))
        assertEquals("under ❌ and in its pack", 2, md.lines().count { it.contains("`${p.ids[0]}`") && it.endsWith("(bloqué) [version 1.2.3]") })
        assertEquals(3, md.lines().count { it.endsWith("[version 1.2.3]") })
        val tsv = lireZip("reponses.tsv").trim().lines()
        assertEquals("version", tsv[0].split('\t').last())
        assertEquals(listOf("1.2.3", "1.2.3", BenTestVersion.NOM), tsv.subList(1, 4).map { it.split('\t').last() })
    }

    /** « Le refaire »: the first try's lines and pictures do not come back beside the new answers (relecture m3). */
    @Test
    fun aPackDoneAgainLeavesItsFirstTryBehind() {
        val p = PaquetsListe.TOUS[0]
        val id = p.ids.first { !Paquets.pourBenjamin(it) }
        val c = Robot.carnet(app)
        c.nouveauPassage(BenTestVersion.NOM)
        c.add(Carnet.DEBUT, id, ""); c.add(Carnet.ECHEC, id, "premier essai")
        val photo = File(Robot.dir(app), "captures/echec-$id.png").apply { parentFile?.mkdirs(); writeText("x") }
        Robot.refaire(app, p)
        assertFalse(photo.exists())
        c.nouveauPassage(BenTestVersion.NOM)
        c.add(Carnet.DEBUT, id, ""); c.add(Carnet.REUSSI, id, "second essai")
        repondreTout(1)
        val lignes = lireZip("carnet.tsv")
        assertTrue(lignes, lignes.contains("second essai"))
        assertFalse(lignes, lignes.contains("premier essai"))
    }

    /** The app died in a check, another pack was played, the check then went well: its cut start stays in the report (relecture 2). */
    @Test
    fun aCheckCutThenPlayedAgainKeepsTheTraceOfTheCut() {
        val id = PaquetsListe.TOUS[0].ids.first { !Paquets.pourBenjamin(it) }
        val c = Robot.carnet(app)
        c.nouveauPassage(BenTestVersion.NOM)
        c.add(Carnet.DEBUT, id, "essai coupé")
        val garde = File(tmp.root, "journal.txt")
        Reprise.garderJournal(garde, c.lines()) { "avant la coupure" }
        c.nouveauPassage(BenTestVersion.NOM)
        c.nouveauPassage(BenTestVersion.NOM)
        c.add(Carnet.DEBUT, id, "essai fini"); c.add(Carnet.REUSSI, id, "bon")
        repondreTout(1)
        val lignes = lireZip("carnet.tsv")
        assertTrue(lignes, lignes.contains("essai coupé") && lignes.contains("essai fini"))
        val dAvant = Rapport.journalDAvant
        try {
            Rapport.journalDAvant = { Reprise.journalGarde(garde, it) }
            val md = lireZip("rapport.md")
            assertTrue(md, md.contains("avant la coupure"))
        } finally { Rapport.journalDAvant = dAvant }
    }

    /** A pack done again whose check is then passed: the first try's failure is not shown beside « passé » (relecture 2). */
    @Test
    fun aPackDoneAgainThenPassedShowsNoOldFailure() {
        val p = PaquetsListe.TOUS[0]
        val id = p.ids.first { !Paquets.pourBenjamin(it) }
        val c = Robot.carnet(app)
        c.nouveauPassage(BenTestVersion.NOM)
        c.add(Carnet.DEBUT, id, ""); c.add(Carnet.ECHEC, id, "premier essai")
        Robot.refaire(app, p)
        repondreTout(1, mapOf(id to Recette.Reponse.PASSE))
        val lignes = lireZip("carnet.tsv")
        assertFalse(lignes, lignes.contains("premier essai"))
    }

    /** Answers the phone cannot read are an error, never « no green pack » (relecture 2). */
    @Test
    fun unreadableAnswersAreAnErrorNotAnEmptyReport() {
        val fichier = File(Robot.dir(app), "paquets.tsv").apply { parentFile?.mkdirs() }
        // A file that is there and whose reading fails (read at its start, the process' memory is an I/O error).
        java.nio.file.Files.createSymbolicLink(fichier.toPath(), java.nio.file.Paths.get("/proc/self/mem"))
        assertTrue(fichier.isFile)
        assertTrue(runCatching { Robot.annonce(app) }.exceptionOrNull() is java.io.IOException)
    }

    /** Retour de la simulation, D2: an order that cannot be followed (« Va dans « Mix » et regarde », a button the app does not have) is no order. */
    @Test
    fun everyOrderSaysWhatToDoWithNamesTheAppHas() {
        fun plat(s: String) = s.replace("\\'", "'").replace('’', '\'').replace('\u00a0', ' ').replace('\u202f', ' ')
        val appli = listOf("src/main/java", "src/main/res", "src/main/assets", "../project-model/src/main/resources/tutos").map(::File)
            .onEach { assertTrue("$it not found", it.isDirectory) }
            .flatMap { d -> d.walkTopDown().filter { it.isFile && it.extension in setOf("kt", "xml", "json") } }
            .plus(listOf("SoundLibrary.kt", "StyleRecipes.kt", "i18n/I18n.kt").map { File("../project-model/src/main/kotlin/com/pocketstudio/model/$it") })
            .joinToString("\n") { plat(it.readText()) }
        // A text that must NOT be seen; a sentence built from a model (StemBoardRouter.kt).
        val aPart = setOf("Ta chanson est vide", "… est sur le pad live 1",
            // Built by the app from a name or a number: touched or read on the real screen in SimuConsignesTest (CMA-47, CMA-11).
            "Créer la partie « Drop", "+ … · Drop", "↓ … autres", "× 4")
        val fautes = PaquetsListe.TOUS.flatMap { it.ids }.flatMap { id ->
            // The robot hands any of them over when it cannot judge.
            val c = Paquets.controle(id) ?: return@flatMap emptyList()
            val dit = plat("${c.geste} ${c.attendu}")
            listOfNotNull("$id: vague".takeIf { Regex("Va dans « [^»]+ » et regarde").containsMatchIn(dit) }) +
                Regex("«\\s*([^»]+?)\\s*»").findAll(dit).map { it.groupValues[1] }.filter { it !in aPart && it !in appli }.map { "$id: « $it » is not in the app" }
        }
        assertEquals(emptyList<String>(), fautes)
    }
}
