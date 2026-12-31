package com.pocketstudio.bentest

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import com.pocketstudio.app.learn.LearnLayer
import com.pocketstudio.app.library.IndexState
import com.pocketstudio.app.library.PacksUi
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.appViewModelsOfThisTest
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.projects.projectCatalog
import com.pocketstudio.app.tuto.PrefsTutoStore
import com.pocketstudio.app.tuto.TutoTestHooks
import com.pocketstudio.app.ui.AppRoot
import com.pocketstudio.model.PackEntry
import com.pocketstudio.model.PackIndex
import com.pocketstudio.model.Project
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import com.pocketstudio.ui.PocketStudioTheme
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * BENTEST-SIMU2, 4: CMA-47's one instruction from the starts the lot before did not play: the kit's card up, very large
 * text, a course finished, left, or another one under way; and what is left of the former song in « Mes projets ».
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w392dp-h852dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SimuCma47EtatsTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @Before
    fun prepare() = h.appViewModelsOfThisTest()

    @After
    fun range() {
        TutoTestHooks.packs = null
        h.finish()
    }

    // --- The reader: only words on the screen -------------------------------------------------------------------------------

    private fun mots(n: SemanticsNode): List<String> =
        n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } + n.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty()

    private fun propre(s: String) = s.replace('’', '\'').replace('\u00a0', ' ').replace('\u202f', ' ').trim()

    private fun lu(): List<String> = compose.onAllNodes(SemanticsMatcher("words") { mots(it).isNotEmpty() }, useUnmergedTree = true)
        .fetchSemanticsNodes().filter { it.boundsInWindow.width > 0 && it.boundsInWindow.height > 0 }.flatMap(::mots).map(::propre).distinct()

    private fun voit(mot: String) = lu().any { mot in it }

    private fun poser() { compose.mainClock.advanceTimeBy(900); compose.waitForIdle() }

    private fun patiente(fois: Int = 20) = repeat(fois) { Thread.sleep(100); poser() }

    /** The window in front: a sheet or a dialog when there is one, else the app's page. */
    private fun devant(): SemanticsNodeInteraction {
        repeat(5) { val d = devantLa(); if (runCatching { d.fetchSemanticsNode() }.isSuccess) return d; compose.waitForIdle() }
        return devantLa()
    }

    private fun devantLa(): SemanticsNodeInteraction {
        val roots = compose.onAllNodes(isRoot())
        val tous = roots.fetchSemanticsNodes()
        fun tient(n: SemanticsNode): Boolean = mots(n).any { it == "Jouer le morceau" } || n.children.any(::tient)
        val i = tous.indexOfLast { !tient(it) }
        return roots[if (i < 0) tous.lastIndex else i]
    }

    /** The buttons that say [mot]: exactly, else at the start, else somewhere. */
    private fun boutons(mot: String): List<SemanticsNode> {
        fun racine(n: SemanticsNode): Int = generateSequence(n) { it.parent }.last().id
        val ici = devant().fetchSemanticsNode().id
        val tous = compose.onAllNodes(hasClickAction()).fetchSemanticsNodes().filter { racine(it) == ici }
            .filter { n -> n.boundsInWindow.height > 0 && mots(n).none { "Qu'est-ce que" in propre(it) } }
        fun dit(f: (String) -> Boolean) = tous.filter { n -> mots(n).map(::propre).any(f) }
        return dit { it == mot }.ifEmpty { dit { it.startsWith(mot) } }.ifEmpty { dit { mot in it } }
    }

    /** A thumb's slide up: on the chapters themselves when their list is open (the buttons under it are fixed), else mid-screen. */
    private fun glisser() {
        val lignes = chapitresVus()
        if (lignes.isNotEmpty()) {
            val x = lignes.first().center.x
            devant().performTouchInput { swipe(Offset(x, lignes.last().bottom - 4f), Offset(x, lignes.first().top + 4f), 400) }
        } else devant().performTouchInput { swipe(Offset(width * 0.5f, height * 0.55f), Offset(width * 0.5f, height * 0.26f), 400) }
        poser()
    }

    /** What is shown of each chapter's line, in the open list. */
    private fun chapitresVus(): List<Rect> = compose.onAllNodes(SemanticsMatcher("chapters") { n ->
        n.config.getOrNull(SemanticsProperties.TestTag)?.let { it.startsWith("tuto_chapter_") && it.removePrefix("tuto_chapter_").toIntOrNull() != null } == true
    }).fetchSemanticsNodes().map { it.boundsInWindow }.filter { it.height > 0 }.sortedBy { it.top }

    /** [exact]: that word and no longer one (« Morceau » is not the tab « Morceaux »): slides until it is there. */
    private fun touche(mot: String, exact: Boolean = false) {
        fun vus() = boutons(mot).filter { n -> !exact || mots(n).any { propre(it) == mot } }
        val fin = System.currentTimeMillis() + 2_500
        while (vus().isEmpty() && System.currentTimeMillis() < fin) { Thread.sleep(50); poser() }
        var glisses = 0
        while (vus().isEmpty() && glisses < 14) { glisser(); glisses++ }
        if (glisses > 0) println("SIMU2 « $mot » : $glisses glissement(s) avant de le voir")
        val b = vus()
        if (b.isEmpty()) photo("echec-$mot")
        assertTrue("aucun bouton « $mot » ; à l'écran : ${lu()}", b.isNotEmpty())
        val n = compose.onNode(SemanticsMatcher("« $mot »") { it.id == b.first().id })
        if (b.first().boundsInWindow.height < b.first().size.height - 1) runCatching { n.performScrollTo() }
        n.performTouchInput { click() }
        poser()
        println("SIMU2 touche « $mot » (${b.size} : ${b.map { mots(it).joinToString("/") }})")
    }

    private fun photo(nom: String) {
        val f = File("build/simu-captures/s2-${nom.filter { it.isLetterOrDigit() || it == '-' }}.png").apply { parentFile!!.mkdirs() }
        // captureToImage takes the page behind a dialog: the window in front draws itself.
        val v = (devant().fetchSemanticsNode().root as androidx.compose.ui.platform.ViewRootForTest).view.rootView
        val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        compose.runOnUiThread { v.draw(android.graphics.Canvas(b)) }
        f.outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
        println("SIMU2 $nom : ${lu()}")
    }

    /** Neither cut by its parents nor outside the screen. */
    private fun entier(n: SemanticsNode): Boolean {
        val m = compose.activity.resources.displayMetrics
        val b = n.boundsInWindow
        return n.size.height > 0 && b.height >= n.size.height - 1 && b.width >= n.size.width - 1 && b.top >= -1 && b.bottom <= m.heightPixels + 1 && b.left >= -1 && b.right <= m.widthPixels + 1
    }

    private fun dp(r: Rect): String {
        val d = compose.activity.resources.displayMetrics.density
        return "%.0f..%.0f × %.0f..%.0f dp".format(r.left / d, r.right / d, r.top / d, r.bottom / d)
    }

    private fun marque(tag: String): SemanticsNode? =
        compose.onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes().firstOrNull { it.boundsInWindow.height > 0 }

    /** The button [mot] under the eyes, whole, without a slide. */
    private fun sousLesYeux(ou: String, mot: String) {
        val b = boutons(mot)
        println("SIMU2 $ou « $mot » : ${b.map { dp(it.boundsInWindow) + if (entier(it)) " entier" else " coupé (haut ${it.size.height} px)" }}")
        assertTrue("$ou : « $mot » n'est pas entier à l'écran sans le chercher ; vu : ${lu()}", b.any(::entier))
    }

    // --- The starts ---------------------------------------------------------------------------------------------------------

    private val etapes = TutoCourse.of("acid_techno")!!.chaptersFor(TutoLevel.Pro).flatMap { it.steps }

    /** The song the course's own steps make, up to the filter's. */
    private fun avantLeFiltre(): Project {
        val target = TutoTarget.of("acid_techno")!!
        var p = target.blank()
        for (s in etapes.takeWhile { it.id != "filter" }) {
            if (s.listening) continue
            var n = 0
            while (!TutoChecks.done(s, p, target, null) && n++ < 9) {
                val need = TutoChecks.need(s, p, target, null)
                val q = need?.let { TutoChecks.fulfil(it, s, p, target)?.first } ?: TutoChecks.show(s, p, target) ?: break
                if (q == p) break
                p = q
            }
        }
        return p
    }

    private val huitFaits get() = TutoProgress("acid_techno", TutoLevel.Pro, current = "filter", done = etapes.takeWhile { it.id != "filter" }.map { it.id }.toSet())

    /** The app opens on its home, [progress] kept in the open song [p] (null: a new song, no course). */
    private fun ouvre(p: Project? = null, progress: TutoProgress? = null) {
        h.start(simple = false, launchChoice = true, build = {
            if (p != null) session.edit { p }
            progress?.let { PrefsTutoStore(h.app).save(projectId, it) }
        })
        patiente(10)
    }

    private fun morceau() = CurrentProject.get(h.app)

    /** After a touch that may open another song: the app rebuilds its activity on it; shown again as MainActivity does. */
    private fun surLeMorceau(avant: String?): String? {
        repeat(20) { Thread.sleep(100); runCatching { poser() } }
        println("SIMU2 morceau : $avant -> ${morceau()}")
        if (morceau() != avant) compose.activityRule.scenario.onActivity { it.setContent { PocketStudioTheme { LearnLayer { AppRoot() } } } }
        patiente()
        return morceau()
    }

    // --- CMA-47, word for word ------------------------------------------------------------------------------------------------

    /** « J'apprends » to « Le geste du filtre »; [chapitres] looks at the screen each time « Chapitres » is asked for. */
    private fun jusquAuFiltre(nom: String, reprend: Boolean, chapitres: (String) -> Unit = {}) {
        val depart = morceau()
        touche("J'apprends"); touche("Pro"); touche("Acid techno")
        val cours = surLeMorceau(depart)
        if (reprend) assertEquals("le cours reprend dans son morceau", depart, cours) else assertNotEquals("le cours s'ouvre dans un autre morceau", depart, cours)
        photo("$nom-1-cours"); chapitres("avant « Recommencer »")
        touche("Chapitres")
        photo("$nom-2-liste")
        touche("Recommencer le tuto (nouveau morceau vide)")
        val vide = surLeMorceau(cours)
        assertTrue("« Recommencer » ouvre un autre morceau, au chapitre 1 ; vu : ${lu()}", vide != cours && (voit("Chapitre 1/12") || voit("1/12")))
        photo("$nom-3-vide"); chapitres("après « Recommencer »")
        touche("Chapitres")
        photo("$nom-4-liste")
        println("SIMU2 $nom chapitres vus : ${chapitresVus().map(::dp)}")
        touche("Le geste du filtre")
        patiente(5)
        photo("$nom-5-etape")
    }

    private fun graphe() = compose.onAllNodes(SemanticsMatcher("curve") { n -> n.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("song_lane_") == true }, useUnmergedTree = true)
        .fetchSemanticsNodes().firstOrNull()

    /** The heights of what stands above the graph on the same page and changes with the first point. */
    private fun auDessus(): String {
        val d = compose.activity.resources.displayMetrics.density
        return listOf("automation_entry", "automation_entry_open", "automation_entry_overview").joinToString { t ->
            t + " " + compose.onAllNodes(hasTestTag(t), useUnmergedTree = true).fetchSemanticsNodes().map { (it.size.height / d).toInt() }
        }
    }

    /** « Créer la partie « Drop » » to the song's graph, whole on the screen and still empty. */
    private fun jusquAuGraphe(nom: String) {
        touche("Créer la partie « Drop »")
        patiente(5)
        photo("$nom-6-cree")
        touche("Structure")
        patiente(5)
        touche("Parties")
        val plus = compose.onAllNodes(SemanticsMatcher("plus") { "Une fois de plus" in mots(it) }).fetchSemanticsNodes()
        assertEquals("une seule partie dans le morceau, donc un seul « + » ; vu : ${lu()}", 1, plus.size)
        repeat(3) { touche("Une fois de plus") }
        assertTrue("« × 4 » sur la ligne du Drop ; vu : ${lu()}", voit("× 4"))
        photo("$nom-7-quatre")
        if (boutons("Y aller").isEmpty()) touche("Déplier")
        for (mot in listOf("Y aller", "Automatiser un réglage", "Acid 303", "Coupure")) touche(mot, exact = mot == "Automatiser un réglage")
        photo("$nom-7b-coupure")
        // The page has slid to the curve: « Morceau » may be above; looked for with the thumb, and said.
        var remontees = 0
        while (boutons("Morceau").none { n -> entier(n) && mots(n).any { propre(it) == "Morceau" } } && remontees < 6) {
            devant().performTouchInput { swipe(Offset(width * 0.03f, height * 0.25f), Offset(width * 0.03f, height * 0.45f), 400) }
            poser(); remontees++
        }
        println("SIMU2 $nom « Morceau » : $remontees remontée(s) avant de le voir")
        touche("Morceau", exact = true)
        // The thumb goes on, by the page's edge and by little steps, until the whole graph is there.
        var pas = 0
        while (graphe()?.let { it.boundsInWindow.height >= it.size.height - 1 } != true && pas < 20) {
            devant().performTouchInput { swipe(Offset(width * 0.03f, height * 0.5f), Offset(width * 0.03f, height * 0.4f), 400) }
            poser(); pas++
        }
        println("SIMU2 $nom graphe : $pas petit(s) glissement(s) pour le voir en entier")
        photo("$nom-8-graphe")
    }

    /** « Créer la partie « Drop » » to « Bravo ». */
    private fun jusquAuBravo(nom: String) {
        jusquAuGraphe(nom)
        val g = graphe()?.boundsInWindow
        println("SIMU2 $nom hauteurs avant : ${auDessus()}")
        assertTrue("le graphe à l'écran ; vu : ${lu()}", g != null)
        println("SIMU2 $nom graphe : ${dp(g!!)}, taille ${graphe()!!.size}")
        fun x(k: Int) = g!!.left + g.width * (0.03f + 0.94f * k / 20f)
        fun y(k: Int) = g!!.top + g.height * (if (k <= 10) 0.8f - 0.06f * k else 0.2f + 0.06f * (k - 10))
        devant().performTouchInput { down(Offset(x(0), y(0))); for (k in 1..20) { advanceEventTime(30); moveTo(Offset(x(k), y(k))) }; up() }
        patiente()
        println("SIMU2 $nom hauteurs après : ${auDessus()}")
        println("SIMU2 $nom graphe après le trait : ${graphe()?.let { dp(it.boundsInWindow) }}")
        photo("$nom-8b-trait")
        if (boutons("Déplier").isNotEmpty()) touche("Déplier")
        photo("$nom-9-fini")
        patiente(30)
        val projet = projectCatalog(h.app).store.load(morceau()!!)!!
        println("SIMU2 $nom étapes cochées : ${PrefsTutoStore(h.app).load(morceau()!!)?.done}")
        photo("$nom-9-fini-apres")
        val validee = TutoChecks.done(etapes.first { it.id == "filter" }, projet, TutoTarget.of("acid_techno")!!, null)
        println("SIMU2 $nom étape validée par l'appli : $validee ; courbes : ${projet.automation.map { it.mode to it.songValues.take(8) }}")
        assertTrue("l'étape se valide ; vu : ${lu()}", voit("Bravo, c'est réussi"))
    }

    /** The first point is laid: the graph stays where the finger is (it slid away under it, the curve drawn was another). */
    private fun grapheSousLeDoigt(nom: String) {
        ouvre(avantLeFiltre(), huitFaits)
        jusquAuFiltre(nom, reprend = true)
        jusquAuGraphe(nom)
        val avant = graphe()!!.boundsInWindow
        println("SIMU2 $nom hauteurs avant : ${auDessus()}")
        // One stroke, held half-way: what the finger still down has under it.
        devant().performTouchInput {
            down(Offset(avant.left + avant.width * 0.05f, avant.top + avant.height * 0.8f))
            for (k in 1..5) { advanceEventTime(30); moveTo(Offset(avant.left + avant.width * (0.05f + 0.08f * k), avant.top + avant.height * (0.8f - 0.05f * k))) }
        }
        poser()
        val pendant = graphe()!!.boundsInWindow
        println("SIMU2 $nom hauteurs après : ${auDessus()}")
        photo("$nom-8c-doigt-pose")
        devant().performTouchInput { up() }
        println("SIMU2 doigt $nom : graphe ${dp(avant)} avant, ${dp(pendant)} doigt posé ; vu : ${lu()}")
        assertEquals("le graphe a bougé sous le doigt (px)", avant.top, pendant.top, 2f)
    }

    @Test fun theGraphStaysUnderTheFinger() = grapheSousLeDoigt("doigt-reference")
    @Test @Config(sdk = [36], qualifiers = "w411dp-h860dp-xhdpi") fun theGraphStaysUnderTheFingerWide() = grapheSousLeDoigt("doigt-large")
    @Test @Config(sdk = [36], qualifiers = "w360dp-h640dp-xhdpi") fun theGraphStaysUnderTheFingerSmall() = grapheSousLeDoigt("doigt-petit")

    /** « Coupure » touched, the next word of the instructions is « Morceau »: it is there without looking for it. */
    private fun morceauSousLesYeux(nom: String) {
        ouvre(avantLeFiltre(), huitFaits)
        touche("J'apprends"); touche("Pro"); touche("Acid techno")
        patiente(5)
        for (mot in listOf("Y aller", "Automatiser un réglage", "Acid 303", "Coupure")) touche(mot, exact = mot == "Automatiser un réglage")
        patiente(5)
        photo("morceau-$nom")
        val b = boutons("Morceau").filter { n -> mots(n).any { propre(it) == "Morceau" } }
        println("SIMU2 morceau $nom : ${b.map { dp(it.boundsInWindow) + if (entier(it)) " entier" else " coupé" }}")
        assertTrue("« Morceau » n'est pas entier à l'écran après « Coupure » ; vu : ${lu()}", b.any(::entier))
    }

    @Test fun songButtonShownAfterTheSetting() = morceauSousLesYeux("reference")
    @Test @Config(sdk = [36], qualifiers = "w411dp-h860dp-xhdpi") fun songButtonShownAfterTheSettingWide() = morceauSousLesYeux("large")
    @Test @Config(sdk = [36], qualifiers = "w360dp-h640dp-xhdpi") fun songButtonShownAfterTheSettingSmall() = morceauSousLesYeux("petit")

    @Test
    fun aCourseFinished() {
        ouvre(avantLeFiltre(), huitFaits.copy(done = etapes.map { it.id }.toSet(), current = etapes.last().id))
        jusquAuFiltre("fini", reprend = false)
        jusquAuBravo("fini")
    }

    /** Left by its own button (« Quitter le tuto »), then the app opened again on its home. */
    @Test
    fun aCourseLeft() {
        ouvre(avantLeFiltre(), huitFaits.copy(active = false))
        jusquAuFiltre("quitte", reprend = true)
        jusquAuBravo("quitte")
    }

    @Test
    fun anotherCourseUnderWay() {
        val autre = TutoProgress("house", TutoLevel.Facile, current = TutoCourse.of("house")!!.chaptersFor(TutoLevel.Facile)[1].steps.first().id)
        ouvre(TutoTarget.of("house")!!.blank(), autre)
        val house = morceau()!!
        jusquAuFiltre("autre", reprend = false)
        jusquAuBravo("autre")
        val garde = PrefsTutoStore(h.app).load(house)
        assertEquals("l'autre cours reste où il était", autre.style to autre.current, garde?.style to garde?.current)
    }

    // --- The kit's card -------------------------------------------------------------------------------------------------------

    private fun carteDuKit(nom: String) {
        val s = TutoTarget.of("acid_techno")!!.style
        val ids = (s.lines.filter { it.voice == null }.mapNotNull { s.kit[it.role] } + s.id).distinct()
        val packs = MutableStateFlow(PacksUi(IndexState.Ready(PackIndex(ids.map { PackEntry(it, "Pack $it", "$it.zip", "a".repeat(64), 1_500_000, 12) }))))
        TutoTestHooks.packs = packs
        ouvre()
        jusquAuFiltre("kit-$nom", reprend = false)
        val carte = marque("tuto_kit")
        println("SIMU2 kit $nom : carte ${carte?.let { dp(it.boundsInWindow) }} ; ${listOf("Télécharger", "Plus tard").map { m -> m to boutons(m).map { dp(it.boundsInWindow) } }}")
        // Without the card the question is not asked: the test says so rather than pass for nothing.
        assertTrue("la carte du kit n'est pas là ; vu : ${lu()}", carte != null)
        sousLesYeux("la carte du kit affichée", "Créer la partie « Drop »")
        val creer = boutons("Créer la partie « Drop »").first().boundsInWindow
        for (t in listOf("tuto_kit", "tuto_kit_download", "tuto_kit_later")) marque(t)?.let { assertFalse("$t couvre « Créer la partie » : ${dp(it.boundsInWindow)} et ${dp(creer)}", it.boundsInWindow.overlaps(creer)) }
        jusquAuBravo("kit-$nom")
        assertTrue("aucun téléchargement parti tout seul", packs.value.downloading.isEmpty())
    }

    @Test fun kitCardAndCreateDrop() = carteDuKit("telephone")
    @Test @Config(sdk = [36], qualifiers = "w360dp-h640dp-xhdpi") fun kitCardAndCreateDropSmall() = carteDuKit("petit")

    // --- Very large text --------------------------------------------------------------------------------------------------------

    private fun tresGrand(nom: String, avance: Boolean = false) {
        RuntimeEnvironment.setFontScale(2f)
        if (avance) ouvre(avantLeFiltre(), huitFaits) else ouvre()
        jusquAuFiltre("grand-$nom", reprend = avance) { sousLesYeux("très grande police, $nom, $it", "Chapitres") }
        jusquAuBravo("grand-$nom")
    }

    @Test fun veryLargeText() = tresGrand("telephone")
    @Test @Config(sdk = [36], qualifiers = "w360dp-h640dp-xhdpi") fun veryLargeTextSmall() = tresGrand("petit")
    @Test fun veryLargeTextFromChapterNine() = tresGrand("telephone-avance", avance = true)
    @Test @Config(sdk = [36], qualifiers = "w360dp-h640dp-xhdpi") fun veryLargeTextFromChapterNineSmall() = tresGrand("petit-avance", avance = true)

    /** The way back to the chapters from the filter's step itself: whole, and wide enough for its word (48 dp, a finger). */
    private fun chapitresALEtape(nom: String) {
        RuntimeEnvironment.setFontScale(2f)
        ouvre()
        jusquAuFiltre("etape-$nom", reprend = false)
        val d = compose.activity.resources.displayMetrics.density
        val b = boutons("Chapitres")
        println("SIMU2 étape $nom « Chapitres » : ${b.map { dp(it.boundsInWindow) + " sur ${(it.size.height / d).toInt()} dp de haut" }}")
        assertTrue("à l'étape du filtre, « Chapitres » ne se lit pas ; vu : ${lu()}", b.any { entier(it) && it.boundsInWindow.width >= 48 * d - 1 })
    }

    @Test fun veryLargeTextChaptersAtTheStep() = chapitresALEtape("telephone")
    @Test @Config(sdk = [36], qualifiers = "w360dp-h640dp-xhdpi") fun veryLargeTextChaptersAtTheStepSmall() = chapitresALEtape("petit")

    /** The very first « Chapitres » of the instruction, asked for from a lesson already at chapter 9. */
    private fun premierChapitres(nom: String) {
        RuntimeEnvironment.setFontScale(2f)
        ouvre(avantLeFiltre(), huitFaits)
        touche("J'apprends"); touche("Pro"); touche("Acid techno")
        surLeMorceau(morceau()!!)
        val d = compose.activity.resources.displayMetrics.density
        val b = boutons("Chapitres")
        println("SIMU2 premier $nom « Chapitres » : ${b.map { dp(it.boundsInWindow) }}")
        assertTrue("« Chapitres », que la consigne fait toucher, ne se lit pas ; vu : ${lu()}", b.any { entier(it) && it.boundsInWindow.width >= 48 * d - 1 })
    }

    @Test fun veryLargeTextFirstChapters() = premierChapitres("telephone")
    @Test @Config(sdk = [36], qualifiers = "w360dp-h640dp-xhdpi") fun veryLargeTextFirstChaptersSmall() = premierChapitres("petit")

    // --- « Mes projets » ----------------------------------------------------------------------------------------------------------

    @Test
    fun theFormerSongStaysInMyProjects() {
        val p = avantLeFiltre()
        ouvre(p, huitFaits)
        val ancien = morceau()!!
        val avant = h.vm.project.value
        jusquAuFiltre("projets", reprend = true)
        val neuf = morceau()
        touche("Mes projets")
        patiente(10)
        photo("projets-6-mes-projets")
        val cartes = compose.onAllNodes(SemanticsMatcher("card") { it.config.getOrNull(SemanticsProperties.TestTag) in setOf("project_$ancien", "project_$neuf") }).fetchSemanticsNodes()
        println("SIMU2 projets : " + cartes.map { it.config[SemanticsProperties.TestTag] + " " + mots(it) })
        assertEquals("les deux morceaux, l'ancien et le neuf", 2, cartes.size)
        compose.onNode(hasTestTag("project_$ancien")).performTouchInput { click() }
        assertEquals("l'ancien s'ouvre", ancien, surLeMorceau(neuf))
        photo("projets-7-ancien")
        val relu = projectCatalog(h.app).store.load(ancien)!!
        assertEquals("ses parties", avant.scenes, relu.scenes)
        assertEquals("ses pistes", avant.tracks, relu.tracks)
        assertEquals("sa batterie", avant.drums, relu.drums)
        assertEquals("son cours n'a pas reculé", huitFaits.done, PrefsTutoStore(h.app).load(ancien)?.done)
    }
}
