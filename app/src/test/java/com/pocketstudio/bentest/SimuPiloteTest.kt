package com.pocketstudio.bentest

import android.app.Activity
import android.app.Application
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.export.WavExporter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.android.controller.ActivityController
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowToast
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

/** One control as Benjamin saw it: its words on the screen, and what he answered (null: seen, not answered). */
internal data class Vu(val textes: List<String>, val reponse: String?)

/** A pack played: its controls in the order shown, without the words that never change from one to the next. */
internal data class Joue(val numero: Int, val vus: List<Vu>) {
    private val fixes: Set<String> = if (vus.size < 2) emptySet() else vus.map { it.textes.toSet() }.reduce { a, b -> a intersect b }

    /** What tells control [i] from the others. */
    fun propres(i: Int): List<String> = vus[i].textes.filter { it !in fixes && !SimuPilote.COMPTEUR.containsMatchIn(it) && it.length >= 12 }
    fun cle(i: Int): String = propres(i).joinToString(" | ")
}

/**
 * Lot BENTEST-SIMU: Benjamin's hands on BenStudio Test's real screen, black box. It knows only the agreed test tags
 * (docs/lots/BENTEST-SIMU.md), touches with real touches, reads what is written, opens the file that is shared.
 * A simulation on Linux (Robolectric), never a phone.
 */
internal class SimuPilote(private val compose: ComposeTestRule, private val ecran: Class<out ComponentActivity>) {
    val app: Application = ApplicationProvider.getApplicationContext()
    lateinit var controleur: ActivityController<out ComponentActivity>
    private var micro = 0

    /** What the end of the process makes the app forget (its memory): done at each opening, before the screen is made. */
    var oubli: () -> Unit = {}

    /** Called on each preparation screen met on the way into a pack, before « Passer ces N contrôles » is touched. */
    var prepare: () -> Unit = {}

    init {
        // FileProvider keeps the folders of the first application of the process: each test here is another phone.
        androidx.core.content.FileProvider::class.java.declaredFields
            .filter { java.lang.reflect.Modifier.isStatic(it.modifiers) && MutableMap::class.java.isAssignableFrom(it.type) }
            .forEach { it.isAccessible = true; (it.get(null) as MutableMap<*, *>).clear() }
    }

    // --- Opening, closing ---------------------------------------------------------------------------------------

    fun ouvrir() {
        oubli()
        controleur = Robolectric.buildActivity(ecran).setup()
        poser()
    }

    fun fermer() {
        if (::controleur.isInitialized && !controleur.get().isDestroyed) controleur.pause().stop().destroy()
    }

    /**
     * Forced stop: nothing the app writes in its goodbyes (onPause, onStop, onDestroy) survives, only what was on the disk
     * at the moment of the stop. The process itself stays (a limit of the simulation, said in the report).
     */
    fun tuerEtRouvrir() {
        val garde = File(app.cacheDir, "simu-disque").apply { deleteRecursively() }
        app.filesDir.copyRecursively(garde)
        fermer()
        val dates = garde.walkTopDown().filter { it.isFile }.map { it.relativeTo(garde).path }.toList().associateWith { File(app.filesDir, it).lastModified() }
        app.filesDir.listFiles()!!.forEach { it.deleteRecursively() }
        garde.copyRecursively(app.filesDir, overwrite = true)
        dates.forEach { (chemin, date) -> if (date > 0) File(app.filesDir, chemin).setLastModified(date) }
        garde.deleteRecursively()
        ouvrir()
    }

    fun retour() {
        compose.runOnUiThread { controleur.get().onBackPressedDispatcher.onBackPressed() }
        poser()
    }

    /** Lets everything settle; a microphone request met on the way is refused, as a user can. */
    fun poser() {
        compose.waitForIdle()
        shadowOf(Looper.getMainLooper()).idle()
        val a = controleur.get()
        val demande = shadowOf(a).lastRequestedPermission
        if (demande != null && demande.requestCode != micro) {
            micro = demande.requestCode
            @Suppress("DEPRECATION")
            compose.runOnUiThread { a.onRequestPermissionsResult(demande.requestCode, demande.requestedPermissions, IntArray(demande.requestedPermissions.size) { PackageManager.PERMISSION_DENIED }) }
        }
        compose.waitForIdle()
    }

    // --- Eyes ---------------------------------------------------------------------------------------------------

    fun la(tag: String): Boolean = compose.onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    /** [tag] is there, after scrolling a list that only makes what it shows. */
    fun trouve(tag: String): Boolean {
        if (la(tag)) return true
        if (compose.onAllNodes(hasScrollAction()).fetchSemanticsNodes().isEmpty()) return false
        runCatching { compose.onAllNodes(hasScrollAction()).onFirst().performScrollToNode(hasTestTag(tag)) }
        return la(tag)
    }

    private fun mots(n: SemanticsNode): List<String> =
        n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text.trim() }.filter { it.isNotEmpty() } +
            n.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty()

    fun textes(): List<String> = compose.onAllNodes(SemanticsMatcher("any") { true }, useUnmergedTree = true).fetchSemanticsNodes().flatMap(::mots).distinct()

    fun textesDe(tag: String): String {
        if (!trouve(tag)) return ""
        fun tout(n: SemanticsNode): List<String> = mots(n) + n.children.flatMap(::tout)
        return compose.onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes().flatMap(::tout).distinct().joinToString(" · ")
    }

    fun surAccueil(): Boolean = la("bentest_paquet_1") || la(RAPPORT)
    fun enPaquet(): Boolean = la(OUI)

    fun paquets(): List<Int> {
        assertTrue("l'accueil n'a pas de « bentest_paquet_1 » ; vu : ${textes()}", trouve("bentest_paquet_1"))
        return generateSequence(1) { it + 1 }.takeWhile { trouve("bentest_paquet_$it") }.toList()
    }

    fun vert(n: Int): Boolean = trouve("bentest_paquet_$n") && trouve("bentest_paquet_${n}_fait")
    fun verts(): List<Int> = paquets().filter(::vert)

    /** Everything that can be touched on the home, with its tag: only the packs and the report belong there. */
    fun intrus(): List<String> = compose.onAllNodes(hasClickAction()).fetchSemanticsNodes().mapNotNull { n ->
        val tag = n.config.getOrNull(SemanticsProperties.TestTag).orEmpty()
        if (Regex("bentest_paquet_\\d+").matches(tag) || tag == RAPPORT) null else "[$tag] " + mots(n).joinToString(" ")
    }

    fun photo(nom: String) {
        val f = File("build/simu-captures/$nom.png").apply { parentFile!!.mkdirs() }
        f.outputStream().use { compose.onAllNodes(isRoot())[0].captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it) }
        // A dialog is a window of its own (captureToImage would show the screen under it): its view, drawn apart.
        val d = org.robolectric.shadows.ShadowDialog.getLatestDialog()?.takeIf { it.isShowing }?.window?.decorView ?: return
        if (d.width == 0 || d.height == 0) return
        val image = Bitmap.createBitmap(d.width, d.height, Bitmap.Config.ARGB_8888)
        compose.runOnUiThread { d.draw(android.graphics.Canvas(image)) }
        File(f.path.removeSuffix(".png") + "-fenetre.png").outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    // --- Hands --------------------------------------------------------------------------------------------------

    private fun viser(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).also {
        assertTrue("« $tag » n'est pas à l'écran ; vu : ${textes()}", trouve(tag))
        runCatching { it.performScrollTo() }
        val n = it.fetchSemanticsNode()
        val vue = n.boundsInRoot
        assertTrue("« $tag » ne se voit pas en entier : $vue pour ${n.size}", vue.width >= n.size.width - 1 && vue.height >= n.size.height - 1 && vue.height > 0)
    }

    fun toucher(tag: String) { viser(tag).performTouchInput { click() }; poser() }
    fun toucherDeuxFois(tag: String) { viser(tag).performTouchInput { doubleClick() }; poser() }

    /** Two touches at the same place of the glass, [ecart] ms apart: the second lands on whatever the first one brought. */
    fun toucherDeuxFois(tag: String, ecart: Long) {
        val ou = viser(tag).fetchSemanticsNode().boundsInRoot.center
        val auto = compose.mainClock.autoAdvance
        compose.mainClock.autoAdvance = false
        repeat(2) {
            compose.onAllNodes(isRoot())[0].performTouchInput { down(ou); advanceEventTime(40); up() }
            compose.mainClock.advanceTimeBy(ecart)
        }
        compose.mainClock.autoAdvance = auto
        poser()
    }

    /** [tag] is entirely on the glass as the screen stands, without a scroll. */
    fun enVue(tag: String): Boolean = compose.onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes()
        .any { it.boundsInRoot.height >= it.size.height - 1 && it.boundsInRoot.height > 0 }

    /** Leaves whatever stands between two screens (« Commencer », « Bravo »…): a named button, else Back. */
    private fun jusqua(quoi: String, but: () -> Boolean) {
        repeat(4) {
            if (but()) return
            val bouton = compose.onAllNodes(hasClickAction()).fetchSemanticsNodes().firstOrNull { PASSAGE.containsMatchIn(mots(it).joinToString(" ")) }
            if (bouton == null) retour() else {
                compose.runOnUiThread { bouton.config.getOrNull(SemanticsActions.OnClick)?.action?.invoke() }
                poser()
            }
        }
        assertTrue("jamais arrivé : $quoi ; vu : ${textes()}", but())
    }

    /** Touches pack [n]; false when it was finished on the way (nothing left to ask). */
    fun entrer(n: Int): Boolean {
        assertTrue("pas de paquet $n", trouve("bentest_paquet_$n"))
        toucher("bentest_paquet_$n")
        repeat(6) {
            if (enPaquet()) return@repeat
            if (la(PREPARATION)) { prepare(); toucher(PREPARATION); return@repeat }
            val b = compose.onAllNodes(hasClickAction()).fetchSemanticsNodes().firstOrNull { DEBUT.containsMatchIn(mots(it).joinToString(" ")) } ?: return@repeat
            compose.runOnUiThread { b.config.getOrNull(SemanticsActions.OnClick)?.action?.invoke() }
            poser()
        }
        if (!enPaquet()) { accueil(); if (vert(n)) return false }
        assertTrue("le paquet $n ne s'ouvre pas ; vu : ${textes()}", enPaquet())
        for (t in listOf(NON, PASSER)) assertTrue("pas de « $t » dans le paquet $n", trouve(t))
        return true
    }

    /** The control on the screen, without the counters. */
    fun controle(): List<String> = textes().filterNot { COMPTEUR.containsMatchIn(it) }

    fun accueil() = jusqua("l'accueil") { surAccueil() && !enPaquet() }

    /** Plays pack [n] from the control it stands on: [reponses] gives the answer by step; [arret] stops after that many. */
    fun jouer(n: Int, arret: Int = Int.MAX_VALUE, chaque: (Int) -> Unit = {}, reponses: (Int) -> String = { OUI }): Joue {
        val vus = mutableListOf<Vu>()
        if (!entrer(n)) return Joue(n, vus)
        while (enPaquet()) {
            if (vus.size == arret) { vus += Vu(controle(), null); break }
            assertTrue("le paquet $n a plus de 50 contrôles", vus.size < 50)
            val avant = textes()
            val r = reponses(vus.size)
            chaque(vus.size)
            vus += Vu(controle(), r)
            toucher(r)
            if (enPaquet()) assertTrue("paquet $n, contrôle ${vus.size} : « $r » ne fait rien ; vu : $avant", textes() != avant)
        }
        if (arret == Int.MAX_VALUE) accueil()
        return Joue(n, vus)
    }

    // --- The report ---------------------------------------------------------------------------------------------

    /** Touches « Générer le rapport »; the shared file's text entries, or null when nothing is shared (then [message]). */
    fun rapport(): Rapport? {
        while (shadowOf(app).nextStartedActivity != null) Unit
        while (shadowOf(controleur.get()).nextStartedActivity != null) Unit
        ShadowToast.reset()
        val avant = textes()
        toucher(RAPPORT)
        // The app counts on another thread, then opens its window: never judged before it is there.
        val pret = System.nanoTime() + 20_000_000_000L
        while (!la(VIDE) && !la(ENVOYER) && textes() == avant && System.nanoTime() < pret && shadowOf(controleur.get()).peekNextStartedActivity() == null) { Thread.sleep(20); poser() }
        annonce = textesDe(ANNONCE)
        if (la(VIDE)) {
            message = listOf(textesDe(VIDE))
            photo("4-rapport-vide")
            toucher(VIDE_OK)
            return null
        }
        if (la(ENVOYER)) { photo("4-rapport-annonce"); toucher(ENVOYER) }
        val fin = System.nanoTime() + 20_000_000_000L
        while (System.nanoTime() < fin) {
            poser()
            val parti = shadowOf(controleur.get()).nextStartedActivity ?: shadowOf(app).nextStartedActivity
            if (parti != null) return lire(parti)
            message = listOfNotNull(ShadowToast.getTextOfLatestToast()) + (textes() - avant.toSet())
            if (message.isNotEmpty() && ShadowToast.getTextOfLatestToast() != null) return null
            Thread.sleep(20)
        }
        return null
    }

    var message: List<String> = emptyList()

    /** What the app says will go, before it goes. */
    var annonce: String = ""

    class Rapport(val nom: String, val entrees: Map<String, String>, val noms: List<String>) {
        val tout get() = entrees.values.joinToString("\n")
    }

    @Suppress("DEPRECATION")
    private fun lire(parti: Intent): Rapport {
        assertEquals("le menu de partage d'Android", Intent.ACTION_CHOOSER, parti.action)
        val envoi = parti.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)!!
        val uri = envoi.getParcelableExtra<android.net.Uri>(Intent.EXTRA_STREAM) ?: error("partage sans fichier")
        val nom = uri.lastPathSegment!!.substringAfterLast('/')
        val f = app.cacheDir.walkTopDown().plus(app.filesDir.walkTopDown()).firstOrNull { it.isFile && it.name == nom } ?: error("fichier partagé introuvable : $nom")
        if (!nom.endsWith(".zip")) return Rapport(nom, mapOf(nom to f.readText()), listOf(nom))
        return ZipFile(f).use { z ->
            val e = z.entries().toList().filterNot { it.isDirectory }
            Rapport(nom, e.filter { it.name.substringAfterLast('.') in setOf("md", "txt", "tsv", "json", "csv") }.associate { it.name to z.getInputStream(it).readBytes().toString(Charsets.UTF_8) }, e.map { it.name })
        }
    }

    // --- The judgements: each returns the defects found, so the tool itself can be tested ------------------------

    fun doublons(joues: List<Joue>): List<String> =
        joues.flatMap { j -> j.vus.indices.map { j.cle(it) to "paquet ${j.numero}, contrôle ${it + 1}" } }
            .groupBy({ it.first }, { it.second }).filter { it.value.size > 1 }.map { "« ${it.key} » : ${it.value}" }

    /** The report holds every answer of [verts], as given, and nothing of [autres]. */
    fun ecarts(r: Rapport, verts: List<Joue>, autres: List<Joue>): List<String> {
        val out = mutableListOf<String>()
        val lignes = r.tout.lines().map(::plat)
        val dedans = verts.flatMap { j -> j.vus.indices.flatMap { j.propres(it) } }.map(::plat).toSet()
        for (j in verts) for (i in j.vus.indices) {
            val textes = j.propres(i).sortedByDescending { it.length }
            val la = lignes.indices.filter { l -> textes.any { t -> formes(t).any { it in lignes[l] } } }
            val ou = "paquet ${j.numero}, contrôle ${i + 1} (${textes.firstOrNull()})"
            if (la.isEmpty()) { out += "absent du rapport : $ou"; continue }
            val lus = la.mapNotNull { marque(lignes, it) }.toSet()
            if (j.vus[i].reponse !in lus) out += "réponse fausse ou absente : $ou, donné ${j.vus[i].reponse}, lu $lus"
        }
        for (j in autres) for (i in j.vus.indices) for (t in j.propres(i)) {
            if (plat(t) !in dedans && lignes.any { l -> formes(t).any { it in l } }) out += "en trop dans le rapport : paquet ${j.numero}, contrôle ${i + 1} ($t)"
        }
        return out
    }

    private fun plat(s: String) = s.replace(Regex("[\\s\\u00a0\\u202f]+"), " ").trim()
    private fun formes(t: String): List<String> = listOf(plat(t), plat(t).substringAfter(" : ")).distinct().filter { it.length >= 12 }

    /** The answer written on the line, else just under it, else on the title above. */
    private fun marque(lignes: List<String>, l: Int): String? =
        lue(lignes[l]) ?: lignes.getOrNull(l + 1)?.let(::lue) ?: lignes.take(l).lastOrNull { it.startsWith("#") }?.let(::lue)

    private fun lue(s: String): String? = when {
        "❌" in s || "\tnon\t" in s -> NON
        "✅" in s -> OUI
        Regex("⏭|\\bpass[ée]", RegexOption.IGNORE_CASE).containsMatchIn(s) -> PASSER
        else -> null
    }

    companion object {
        const val OUI = "bentest_oui"
        const val NON = "bentest_non"
        const val PASSER = "bentest_passer"
        const val RAPPORT = "bentest_generer_rapport"
        const val PREPARATION = "bentest_preparation_passer"
        private const val ANNONCE = "bentest_rapport_annonce"
        private const val ENVOYER = "bentest_rapport_envoyer"
        private const val VIDE = "bentest_rapport_vide"
        private const val VIDE_OK = "bentest_rapport_ok"
        val COMPTEUR = Regex("\\d+\\s*(/|sur|de)\\s*\\d+|\\d+\\s*%")
        private val DEBUT = Regex("commencer|reprendre|continuer|c'est parti|ouvrir", RegexOption.IGNORE_CASE)
        private val PASSAGE = Regex("retour|accueil|paquets|terminer|fermer|d'accord|^ok$|menu", RegexOption.IGNORE_CASE)
    }
}

/** A tiny BenStudio Test that respects the contract, with one [defaut] at a time: what the tool must see. */
class SimuFausseActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val f = File(filesDir, "faux.txt")
        fun lu(): Map<String, String> = if (f.exists()) f.readLines().associate { it.substringBefore('=') to it.substringAfter('=') } else emptyMap()
        val parPaquet = if (defaut == "51") 51 else 4
        fun id(p: Int, c: Int) = if (defaut == "doublon" && p == 2 && c == 1) "1-1" else "$p-$c"
        setContent {
            var notes by remember { mutableStateOf(lu()) }
            var ouvert by remember { mutableIntStateOf(0) }
            fun faits(p: Int) = (1..parPaquet).count { "$p.$it" in notes }
            fun fini(p: Int) = faits(p) == parPaquet || (defaut == "faux vert" && faits(p) > 0)
            androidx.activity.compose.BackHandler(ouvert > 0) { ouvert = 0 }
            Column(Modifier.verticalScroll(rememberScrollState())) {
                if (ouvert == 0) {
                    for (p in 1..2) Button({ ouvert = p }, Modifier.testTag("bentest_paquet_$p")) {
                        Text("Paquet $p")
                        Text("${faits(p)} sur $parPaquet", Modifier.testTag("bentest_paquet_${p}_avancement"))
                        val rates = (1..parPaquet).count { notes["$p.$it"] == "❌" }
                        if (fini(p)) Text(if (rates > 0) "$rates ❌" else "fait", Modifier.testTag("bentest_paquet_${p}_fait"))
                    }
                    if (defaut == "intrus") Button({}) { Text("Autres tests") }
                    Button({
                        val zip = File(File(cacheDir, "exports").apply { mkdirs() }, "faux.zip")
                        ZipOutputStream(zip.outputStream()).use { z ->
                            z.putNextEntry(ZipEntry("rapport.md"))
                            for (p in 1..2) if (fini(p) || defaut == "tout au rapport") for (c in 1..parPaquet) notes["$p.$c"]?.let {
                                z.write("- ${if (defaut == "reponse fausse") "✅" else it} Geste du contrôle numéro ${id(p, c)}\n".toByteArray())
                            }
                        }
                        WavExporter.share(this@SimuFausseActivity, zip)
                    }, Modifier.testTag("bentest_generer_rapport")) { Text("Générer le rapport") }
                } else {
                    val c = (1..parPaquet).first { "$ouvert.$it" !in notes }
                    Text("$c / $parPaquet")
                    Text("Geste du contrôle numéro ${id(ouvert, c)}")
                    for ((tag, r) in listOf("oui" to "✅", "non" to "❌", "passer" to "passé")) Button({
                        if (!(defaut == "bloque" && c == 2)) {
                            val p = ouvert
                            notes = notes + ("$p.$c" to r)
                            if (defaut != "perdu") f.writeText(notes.entries.joinToString("\n") { "${it.key}=${it.value}" })
                            if (faits(p) == parPaquet) ouvert = 0
                        }
                    }, Modifier.testTag("bentest_$tag")) { Text(tag) }
                }
            }
        }
    }

    companion object { var defaut = "" }
}

/** The tool checked before it measures: silent on a right screen, and each defect seen for what it is. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp")
class SimuPiloteTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    private fun avec(defaut: String, quoi: SimuPilote.() -> Unit) {
        SimuFausseActivity.defaut = defaut
        val p = SimuPilote(compose, SimuFausseActivity::class.java)
        try { p.ouvrir(); p.quoi() } finally { p.fermer(); SimuFausseActivity.defaut = "" }
    }

    private fun rouge(mot: String, quoi: () -> Unit) {
        val e = runCatching(quoi).exceptionOrNull() ?: return fail("le défaut n'a pas été vu : $mot")
        assertTrue("vu autre chose que « $mot » : $e", mot in e.message.orEmpty())
    }

    @Test
    fun aRightScreenRaisesNothing() = avec("") {
        photo("0-outil")
        assertEquals(emptyList<String>(), intrus())
        val un = jouer(1) { if (it == 1) SimuPilote.NON else if (it == 2) SimuPilote.PASSER else SimuPilote.OUI }
        val deux = jouer(2, arret = 2)
        accueil()
        assertEquals(listOf(1), verts())
        assertEquals(emptyList<String>(), ecarts(rapport()!!, listOf(un), listOf(deux)))
        tuerEtRouvrir()
        entrer(2)
        assertEquals(deux.vus.last().textes, controle())
        retour()
        assertEquals(emptyList<String>(), doublons(listOf(un, jouer(2))))
        assertEquals(listOf(1, 2), verts())
    }

    @Test
    fun aHomeWithSomethingElseIsSeen() = avec("intrus") { assertTrue(intrus().single().contains("Autres tests")) }

    @Test
    fun aPackOfFiftyOneIsSeen() = avec("51") { rouge("plus de 50") { jouer(1) } }

    @Test
    fun aBlockedControlIsSeen() = avec("bloque") { rouge("ne fait rien") { jouer(1) } }

    @Test
    fun aDoubleIsSeen() = avec("doublon") { assertEquals(1, doublons(listOf(jouer(1), jouer(2))).size) }

    @Test
    fun aFalseGreenIsSeen() = avec("faux vert") {
        jouer(1, arret = 2)
        accueil()
        assertEquals("the half pack shown green is seen as green", listOf(1), verts())
    }

    @Test
    fun aHalfPackInTheReportIsSeen() = avec("tout au rapport") {
        val un = jouer(1)
        val deux = jouer(2, arret = 2)
        accueil()
        assertEquals(2, ecarts(rapport()!!, listOf(un), listOf(deux)).count { "en trop" in it })
    }

    @Test
    fun aWrongAnswerInTheReportIsSeen() = avec("reponse fausse") {
        val un = jouer(1) { if (it == 1) SimuPilote.NON else SimuPilote.OUI }
        assertEquals(1, ecarts(rapport()!!, listOf(un), emptyList()).count { "réponse fausse" in it })
    }

    @Test
    fun anAnswerLostByAForcedStopIsSeen() = avec("perdu") {
        val un = jouer(1, arret = 2)
        tuerEtRouvrir()
        entrer(1)
        assertTrue(un.vus.last().textes != controle())
    }
}
