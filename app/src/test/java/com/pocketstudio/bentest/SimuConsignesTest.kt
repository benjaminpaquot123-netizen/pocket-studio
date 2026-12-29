package com.pocketstudio.bentest

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import com.pocketstudio.app.learn.LearnLayer
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.appViewModelsOfThisTest
import com.pocketstudio.app.remix.SongInfo
import com.pocketstudio.app.remix.StemSet
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.app.tuto.PrefsTutoStore
import com.pocketstudio.app.ui.AppRoot
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoStep
import com.pocketstudio.model.tuto.TutoTarget
import com.pocketstudio.ui.PocketStudioTheme
import java.io.File
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * BENTEST-SIMU, phase C: the rewritten instructions, followed to the letter in the real BenStudio (its AppRoot, no sound
 * engine) by someone who only reads the screen: each touch is on a button found by the words the instruction gives.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h860dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SimuConsignesTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @Before
    fun prepare() {
        NativeEngine.sink = Muet()
        h.appViewModelsOfThisTest()
    }

    @After
    fun range() {
        h.finish()
        NativeEngine.sink = null
        StemStore.dirFor(h.app, CHANSON).parentFile?.deleteRecursively()
    }

    // --- The reader -------------------------------------------------------------------------------------------------------

    private fun mots(n: SemanticsNode): List<String> =
        n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } + n.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty()

    private fun propre(s: String) = s.replace('’', '\'').replace('\u00a0', ' ').replace('\u202f', ' ').trim()

    private fun lu(): List<String> = compose.onAllNodes(SemanticsMatcher("words") { mots(it).isNotEmpty() }, useUnmergedTree = true)
        .fetchSemanticsNodes().filter { it.boundsInWindow.width > 0 && it.boundsInWindow.height > 0 }.flatMap(::mots).map(::propre).distinct()

    private fun poser() { compose.mainClock.advanceTimeBy(900); compose.waitForIdle() }

    /** The buttons that say [mot]: exactly, else at the start, else somewhere. */
    private fun boutons(mot: String): List<SemanticsNode> {
        fun racine(n: SemanticsNode): Int = generateSequence(n) { it.parent }.last().id
        val ici = devant().fetchSemanticsNode().id
        val tous = compose.onAllNodes(hasClickAction()).fetchSemanticsNodes().filter { racine(it) == ici }
            .filter { n -> n.boundsInWindow.height > 0 && mots(n).none { "Qu'est-ce que" in propre(it) } }
        fun dit(f: (String) -> Boolean) = tous.filter { n -> mots(n).map(::propre).any(f) }
        return dit { it == mot }.ifEmpty { dit { it.startsWith(mot) } }.ifEmpty { dit { mot in it } }
    }

    private fun touche(mot: String) {
        val fin = System.currentTimeMillis() + 2_500
        while (boutons(mot).isEmpty() && System.currentTimeMillis() < fin) { Thread.sleep(50); poser() }
        var glisses = 0
        while (boutons(mot).isEmpty() && glisses < 14) { glisser(); glisses++ }
        if (glisses > 0) println("SIMU « $mot » : $glisses glissement(s) avant de le voir")
        val b = boutons(mot)
        if (b.isEmpty()) photo("echec-$mot")
        assertTrue("aucun bouton « $mot » ; à l'écran : ${lu()}", b.isNotEmpty())
        val n = compose.onNode(SemanticsMatcher("« $mot »") { it.id == b.first().id })
        if (b.first().boundsInWindow.height < b.first().size.height - 1) runCatching { n.performScrollTo() }
        n.performTouchInput { click() }
        poser()
        println("SIMU touche « $mot » (${b.size} bouton(s) : ${b.map { mots(it).joinToString("/") }})")
    }

    /** The window in front: a sheet, a menu or a dialog when there is one, else the app's page. */
    private fun devant(): androidx.compose.ui.test.SemanticsNodeInteraction {
        val roots = compose.onAllNodes(isRoot())
        val tous = roots.fetchSemanticsNodes()
        fun tient(n: SemanticsNode): Boolean = mots(n).any { it == "Jouer le morceau" } || n.children.any(::tient)
        val i = tous.indexOfLast { !tient(it) }
        return roots[if (i < 0) tous.lastIndex else i]
    }

    /** A thumb's slide up in the middle of the screen, on the last window. */
    private fun glisser() {
        devant().performTouchInput { swipe(Offset(width * 0.5f, height * 0.62f), Offset(width * 0.5f, height * 0.32f), 400) }
        poser()
    }

    private fun voit(mot: String): Boolean = lu().any { mot in it }

    private fun photo(nom: String) {
        val f = File("build/simu-captures/$nom.png").apply { parentFile!!.mkdirs() }
        f.outputStream().use { devant().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it) }
        println("SIMU $nom : ${lu()}")
    }

    /** What is really shown (cut by its parents) of the tags that start with [debut], in dp. */
    private fun bornes(quoi: String, debut: String) {
        val d = compose.activity.resources.displayMetrics.density
        val n = compose.onAllNodes(SemanticsMatcher("tags") { it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith(debut) == true }, useUnmergedTree = true).fetchSemanticsNodes()
        println("SIMU $quoi : " + n.joinToString { "%s %.0f..%.0f".format(it.config[SemanticsProperties.TestTag], it.boundsInWindow.top / d, it.boundsInWindow.bottom / d) })
    }

    private fun chanson(): StemSet {
        val dir = StemStore.dirFor(h.app, CHANSON).apply { mkdirs() }
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        return StemStore.commit(dir, "Essai", 64.0, SongInfo(bpm = 120.0, firstBeat = 0.0))
    }

    // --- The instructions -------------------------------------------------------------------------------------------------

    @Test
    fun lp62_importMidi() {
        h.start()
        touche("Plus")
        touche("Clavier MIDI")
        touche("Importer des notes")
        photo("c-LP-62")
        assertTrue(lu().any { it.equals("Fichier MIDI", ignoreCase = true) })
        val choix = org.robolectric.Shadows.shadowOf(h.app).nextStartedActivity ?: org.robolectric.Shadows.shadowOf(compose.activity).nextStartedActivityForResult?.intent
        assertEquals("ouvre le choix d'un fichier", android.content.Intent.ACTION_OPEN_DOCUMENT, choix?.action)
    }

    @Test
    fun cma37_pianoRollHeader() {
        h.start(simple = true)
        touche("Clavier")
        touche("Notes")
        photo("c-CMA-37-avant")
        assertTrue("« mes. » avant", voit("mes."))
        val grille = compose.onNodeWithTag("piano_roll", useUnmergedTree = true)
        grille.performTouchInput { swipe(Offset(centerX, height * 0.8f), Offset(centerX, height * 0.2f), 300) }
        poser()
        photo("c-CMA-37-apres")
        assertTrue("« mes. » après", voit("mes."))
    }

    @Test
    fun cma75_smallSlide() {
        h.start(simple = true)
        com.pocketstudio.app.human.BenchPhoneTouch.apply(compose.activity)
        touche("Mix")
        val rail = compose.onNodeWithTag("mix_fader_0", useUnmergedTree = true)
        fun volume() = h.vm.project.value.mixer.channels[0].volume
        photo("c-CMA-75-avant")
        // The finger on the cap itself, small slides up then down; then beside the cap, for the record.
        for (dp in listOf(4f, 8f, 16f, 24f)) for (sens in listOf(-1, 1)) {
            val avant = volume()
            val pas = mutableListOf<Float>()
            rail.performTouchInput {
                down(Offset(centerX, 6f * density + (1f - avant) * (height - 12f * density)))
            }
            repeat(8) {
                rail.performTouchInput { advanceEventTime(30); moveBy(Offset(0f, sens * dp * density / 8)) }
                poser()
                pas += volume()
            }
            rail.performTouchInput { up() }
            poser()
            println("SIMU CMA-75 ${if (sens < 0) "monte" else "descend"} de $dp dp : $avant ; pendant $pas ; après ${volume()}")
            assertTrue("$dp dp, sens $sens : $avant devient ${volume()}", if (sens < 0) volume() > avant else volume() < avant)
            // The sentence's half centimetre: under the finger, not only once it is up, and by small steps.
            if (dp == 24f) assertTrue("ne suit pas le doigt : $pas", (listOf(avant) + pas).distinct().size >= 3 && pas.last() != avant)
            assertTrue("$dp dp : un saut", kotlin.math.abs(volume() - avant) < 0.25f)
        }
        photo("c-CMA-75")
    }

    private fun boutonsAvecTag(debut: String = "") = println("SIMU boutons : " + compose.onAllNodes(hasClickAction()).fetchSemanticsNodes()
        .map { mots(it).joinToString("/") + "#" + it.config.getOrNull(SemanticsProperties.TestTag) }.filter { debut in it })

    private fun muettes(simple: Boolean) {
        val nom = if (simple) "simple" else "pro"
        h.start(simple = simple)
        touche("Mix")
        val muets = compose.onAllNodes(SemanticsMatcher("mute") { it.config.getOrNull(SemanticsProperties.TestTag)?.matches(Regex("([a-z]+_)?mute_\\d+")) == true })
        val n = muets.fetchSemanticsNodes().size
        println("SIMU CMA-91 $nom : $n haut-parleurs : ${muets.fetchSemanticsNodes().map { mots(it) }}")
        boutonsAvecTag("mute")
        repeat(2) { muets[it].performTouchInput { click() }; poser() }
        photo("c-CMA-91-mix-$nom")
        val coupees = h.vm.project.value.mixer.channels.filter { it.mute }.size
        assertEquals("deux pistes coupées", 2, coupees)
        touche("Partager")
        repeat(3) { Thread.sleep(200); poser() }
        photo("c-CMA-91-partager-$nom")
        val debut = if (simple) "Coupé dans Mes pistes, donc absent du fichier" else "Coupé (muet), donc absent du fichier"
        var g = 0
        while (lu().none { debut in it } && g < 14) { glisser(); g++ }
        println("SIMU CMA-91 $nom : après $g glissement(s) : ${lu().filter { "absent du fichier" in it }}")
        photo("c-CMA-91-phrase-$nom")
        assertTrue("la phrase « $debut »", lu().any { debut in it })
    }

    @Test fun cma91_mutedTracksSimple() = muettes(true)
    @Test fun cma91_mutedTracksPro() = muettes(false)

    @Test
    fun cma99_padNames() {
        h.start()
        touche("Sons")
        touche("Batterie")
        photo("c-CMA-99-pro")
        fun pads() = compose.onAllNodes(SemanticsMatcher("pad") { it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("pad_") == true }, useUnmergedTree = true)
            .fetchSemanticsNodes().map { it.config[SemanticsProperties.TestTag] + "=" + mots(it) }
        println("SIMU CMA-99 pro : ${pads()}")
        touche("Mode Pro")
        photo("c-CMA-99-pastille")
        if (boutons("Mode simple").isNotEmpty()) touche("Mode simple") else if (boutons("Simple").isNotEmpty()) touche("Simple")
        touche("Rythme")
        photo("c-CMA-99-simple")
        println("SIMU CMA-99 simple : ${pads()}")
    }

    private fun remix(avec: Boolean) {
        val c = if (avec) chanson() else null
        h.start(build = { c?.let { useSong(it) } })
        touche("Sons")
        touche(if (avec) "Essai" else "Remix")
        photo("c-CMA-16-${if (avec) "chanson" else "vide"}")
        glisser(); photo("c-CMA-17-${if (avec) "chanson" else "vide"}")
        for (mot in listOf("Choisir une chanson", "Télécharger le modèle", "Découper la chanson")) println("SIMU « $mot » : ${boutons(mot).size}")
    }

    @Test fun cma16_remixEmpty() = remix(false)
    @Test fun cma16_remixWithASong() = remix(true)

    private fun decoupe(nom: String) {
        val c = chanson()
        var attente = 0
        h.start(build = { useSong(c) })
        touche("Sons")
        touche("Essai")
        touche("Découper la chanson")
        while (boutons("Un bout").isEmpty()) { Thread.sleep(50); poser(); if (attente++ > 200) break }
        photo("c-CMA-11-$nom-ouverture")
        assertTrue("le menu « Un bout »", boutons("Un bout").isNotEmpty())
        touche("Un bout")
        photo("c-CMA-11-$nom-menu")
        touche("Phrases")
        repeat(3) { Thread.sleep(300); poser() }
        photo("c-CMA-11-$nom-phrases")
        bornes("CMA-11 $nom", "cut_")
        // What the sentence promises on arrival, no scroll: the three ways out, whole.
        for (envoi in listOf("Sur un pad", "Dans le morceau", "Dans le Live")) assertTrue("« $envoi » sans le chercher ; vu : ${lu()}", voit(envoi))
        dit("CMA-11", "Phrases", "Sur un pad", "Dans le morceau", "Dans le Live", "↓ … autres")
        assertTrue("« Tes bouts » n'est promis que s'il est là", voit("TES BOUTS") || "« Tes bouts »" !in texteDe("CMA-11"))
        val pastille = boutons("↓").isNotEmpty()
        println("SIMU CMA-11 $nom : « Tes bouts » à l'arrivée = ${voit("TES BOUTS")}, pastille = $pastille")
        assertTrue("la pastille « ↓ … autres », ou la liste déjà là", pastille || voit("Voix 1"))
        if (pastille) { touche("↓"); repeat(3) { Thread.sleep(200); poser() }; photo("c-CMA-11-$nom-pastille") }
        assertTrue("la liste des bouts ; vu : ${lu()}", voit("Voix 1") && voit("Voix 2"))
    }

    private fun texteDe(id: String) = RecetteReprise.CONTROLES.single { it.id == id }.let { it.geste + " " + it.attendu }

    /** The control's own words name every button the test touches: the walk and the sentence never part again. */
    private fun dit(id: String, vararg mots: String) = mots.forEach { assertTrue("la consigne $id ne dit pas « $it »", "« $it" in texteDe(id)) }

    @Test fun cma11_cut() = decoupe("grand")

    @Test
    @Config(sdk = [36], qualifiers = "w360dp-h640dp-xhdpi")
    fun cma11_cutSmallScreen() = decoupe("petit")

    @Test
    @Config(sdk = [36], qualifiers = "w392dp-h852dp-xhdpi")
    fun cma11_cutReferencePhone() = decoupe("reference")

    /** The sentence said « Marimba », which no list of the Mode simple's melody track holds: it names a sound that is there. */
    @Test
    fun cma39_recordWithTheSoundIChose() {
        dit("CMA-39", "Clavier", "Changer le son", "Supersaw", "Enregistrer ma mélodie", "Une mélodie au clavier")
        h.start(simple = true)
        touche("Clavier")
        touche("Changer le son")
        photo("c-CMA-39-sons")
        assertTrue("« Supersaw » sous les yeux à l'ouverture de la liste", boutons("Supersaw").isNotEmpty())
        assertTrue("« Leads » est le dossier que nomme la consigne ; vu : ${lu()}", boutons("Leads").isNotEmpty() && "« Leads »" in texteDe("CMA-39"))
        // The robot touches the same tile (its tag is a number: said here when the list moves).
        val tuile = boutons("Supersaw").first().config.getOrNull(SemanticsProperties.TestTag)
        assertTrue("sans ce son dans la liste, le robot demande au lieu de dire ❌", "grissans=^$tuile$" in RecetteRobot.RECETTES.getValue("CMA-39"))
        assertTrue("sans ce son dans la liste, la consigne dit quoi faire", "s'il n'est pas dans la liste" in texteDe("CMA-39"))
        assertTrue("le robot touche $tuile", "tap=$tuile;" in RecetteRobot.RECETTES.getValue("CMA-39"))
        touche("Supersaw")
        photo("c-CMA-39-choisi")
        println("SIMU CMA-39 après le choix : ${lu().takeLast(12)}")
        if (boutons("Fermer").isNotEmpty()) touche("Fermer")
        val avant = h.vm.project.value.instrumentTracks.associate { it.id to it.notes.notes.size }
        h.vm.playingForTest = true; horloge(1.0)
        remonte("Enregistrer ma mélodie")
        photo("c-CMA-39-avant-prise")
        touche("Enregistrer ma mélodie")
        if (boutons("Une mélodie au clavier").isNotEmpty()) touche("Une mélodie au clavier")
        photo("c-CMA-39-prise")
        var at = 1.0
        val harmonie = h.vm.project.value.harmony
        val touches = compose.onAllNodes(SemanticsMatcher("keys") { n -> n.config.getOrNull(SemanticsProperties.TestTag)?.removePrefix("key_")?.toIntOrNull()?.let { harmonie.inScale(it) } == true }, useUnmergedTree = true)
            .fetchSemanticsNodes().map { it.config[SemanticsProperties.TestTag] }.take(3)
        assertEquals("trois touches à jouer", 3, touches.size)
        for (t in touches) {
            compose.onNodeWithTag(t, useUnmergedTree = true).performTouchInput { down(center) }
            at += 1.5; horloge(at)
            compose.onNodeWithTag(t, useUnmergedTree = true).performTouchInput { up() }
            compose.waitForIdle()
            at += 1.0; horloge(at)
        }
        compose.onNodeWithTag("record_stop", useUnmergedTree = true).performTouchInput { click() }
        poser()
        photo("c-CMA-39-fin")
        if (compose.onAllNodes(hasTestTag("take_keep"), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()) compose.onNodeWithTag("take_keep", useUnmergedTree = true).performClick()
        h.vm.playingForTest = false
        poser()
        photo("c-CMA-39-gardee")
        val p = h.vm.project.value
        val prises = p.instrumentTracks.filter { it.notes.notes.size > (avant[it.id] ?: 0) }
        println("SIMU CMA-39 prise : ${prises.map { it.name + " " + it.notes.notes.size }} ; écran ${lu()}")
        assertEquals("la prise est sur une seule piste", 1, prises.size)
        // What plays again: the notes, and the sound chosen, on the track that holds them.
        assertEquals("trois notes gardées", 3, prises.single().notes.notes.size - (avant[prises.single().id] ?: 0))
        assertEquals("la prise rejoue avec le son choisi", "Supersaw", SoundLibrary.synthNameOf(prises.single().synth))
        assertTrue("l'écran nomme le son choisi", compose.onAllNodes(hasTestTag("simple_sound_name"), useUnmergedTree = true).fetchSemanticsNodes().any { "Supersaw" in mots(it) })
    }

    private fun horloge(at: Double) { h.vm.recordPositionForTest = at; h.vm.playedClockForTest = at }

    /** The finger back towards the top of the page, until [mot] shows. */
    private fun remonte(mot: String) {
        var g = 0
        while (boutons(mot).isEmpty() && g++ < 8) { devant().performTouchInput { swipe(Offset(width * 0.5f, height * 0.40f), Offset(width * 0.5f, height * 0.62f), 400) }; poser() }
    }

    /** Up to the middle, down again, over [de]..[a] of the width the graph shows. */
    private fun tracer(de: Float, a: Float) {
        val g = compose.onAllNodes(SemanticsMatcher("curve") { n -> n.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("song_lane_") == true }, useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()?.boundsInWindow
        assertTrue("le graphe à l'écran", g != null)
        fun x(k: Int) = g!!.left + g.width * (de + (a - de) * k / 20f)
        fun y(k: Int) = g!!.top + g.height * (if (k <= 10) 0.8f - 0.06f * k else 0.2f + 0.06f * (k - 10))
        devant().performTouchInput { down(Offset(x(0), y(0))); for (k in 1..20) { advanceEventTime(30); moveTo(Offset(x(k), y(k))) }; up() }
        patiente()
    }

    private fun patiente(fois: Int = 20) = repeat(fois) { Thread.sleep(100); poser() }

    private val reglages = listOf("Automatiser un réglage", "Acid 303", "Coupure", "Morceau")

    /** The end of the sentence, the same from every start: the curve's sheet, the curve, « Bravo ». */
    private fun courbe(nom: String, de: Float) {
        if (boutons("Y aller").isEmpty()) touche("Déplier")
        assertTrue("l'étape nomme le Drop ; vu : ${lu()}", lu().any { "Coupure" in it && "Drop" in it })
        touche("Y aller")
        for (mot in reglages) touche(mot)
        glisser()
        photo("c-CMA-47-$nom-graphe")
        tracer(de, 0.97f)
        photo("c-CMA-47-$nom-courbe")
        if (boutons("Déplier").isNotEmpty()) touche("Déplier")
        photo("c-CMA-47-$nom-fini")
        assertTrue("l'étape se valide ; vu : ${lu()}", voit("Bravo, c'est réussi"))
    }

    /** From the home, on a new song: the sentence as it is written. */
    @Test
    fun cma47_filterCurve() {
        dit("CMA-47", "J'apprends", "Pro", "Acid techno", "Chapitres", "Le geste du filtre", "Créer la partie", "Structure", "Parties", "Déplier", "Y aller", *reglages.toTypedArray())
        h.start(launchChoice = true)
        touche("J'apprends"); touche("Pro"); touche("Acid techno")
        repeat(20) { Thread.sleep(100); runCatching { poser() } }
        // The app rebuilds its activity on the new song; as MainActivity does, it shows the app again.
        compose.activityRule.scenario.onActivity { it.setContent { PocketStudioTheme { LearnLayer { AppRoot() } } } }
        patiente()
        touche("Chapitres")
        photo("c-CMA-47-chapitres")
        boutonsAvecTag("geste du filtre")
        touche("Le geste du filtre")
        patiente(5)
        photo("c-CMA-47-etape")
        // The robot takes the same way and reads the same step, then leaves the curve to Benjamin (grey, never red).
        val robot = RecetteRobot.RECETTES.getValue("CMA-47").split(';')
        val vus = compose.onAllNodes(hasTestTag("tuto_text"), useUnmergedTree = true).fetchSemanticsNodes().flatMap { mots(it) }.joinToString(" ")
        assertTrue("le robot prend « Pro », comme la consigne : $robot", "tapsi=tuto_level_pro" in robot && robot.none { "tuto_level_easy" in it })
        assertTrue(robot.toString(), "tap=tuto_chapter_8" in robot && robot.last().startsWith("grissans=^jamais$~"))
        for (op in robot.filter { it.startsWith("texte=tuto_text~") }) assertTrue("le robot lit « ${op.substringAfter('~')} » ; vu : $vus", Regex(op.substringAfter('~')).containsMatchIn(vus))
        for (op in robot.filter { it.startsWith("paslit=") }) assertFalse(op, voit(op.substringAfter('=')))
        touche("Créer la partie « Drop »")
        patiente(5)
        touche("Structure")
        patiente(5)
        touche("Parties")
        val ajout = boutons("+").map { mots(it).joinToString(" ") }.filter { "· Drop" in it }
        assertTrue("« + … · Drop » ; vu : $ajout", ajout.isNotEmpty())
        touche("· Drop")
        photo("c-CMA-47-drop-range")
        repeat(3) {
            val plus = compose.onAllNodes(SemanticsMatcher("plus") { "Une fois de plus" in mots(it) })
            plus[plus.fetchSemanticsNodes().lastIndex].performTouchInput { click() }
            poser()
        }
        assertTrue("« × 4 » sur la ligne du Drop ; vu : ${lu()}", voit("× 4"))
        photo("c-CMA-47-drop-quatre")
        courbe("neuf", 0.03f)
    }

    /** With chapters 1 to 8 done before, the sentence's detour by « Créer la partie » never shows: « Y aller » at once. */
    @Test
    fun cma47_filterCurveAfterTheChaptersBefore() {
        val steps = TutoCourse.of("acid_techno")!!.chaptersFor(TutoLevel.Pro).flatMap { it.steps }
        val p = avantLeFiltre(steps)
        h.start(simple = false, build = {
            session.edit { p }
            PrefsTutoStore(h.app).save(projectId, TutoProgress("acid_techno", TutoLevel.Pro, current = "filter", done = steps.takeWhile { it.id != "filter" }.map { it.id }.toSet()))
        })
        patiente(10)
        photo("c-CMA-47-avance-etape")
        assertTrue("rien à créer", boutons("Créer la partie").isEmpty())
        courbe("avance", 0.515f)
    }

    /** The song the course's own steps make, up to the filter's. */
    private fun avantLeFiltre(steps: List<TutoStep>): Project {
        val target = TutoTarget.of("acid_techno")!!
        var p = target.blank()
        for (s in steps.takeWhile { it.id != "filter" }) {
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

    /** No sound; the song's stems are read (64 s, a breath every 4 s). */
    private class Muet : CommandSink {
        private var next = 1L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 4800L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult = ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
        @Synchronized override fun stemsLoad(paths: Array<String>): Long = next++
        override fun stemsFrames(handle: Long): Long = FRAMES
        override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray = FloatArray((minOf(count, FRAMES - start).coerceAtLeast(0) * 2).toInt()) { i -> if ((start + i / 2) % 192_000 < 160_000) 0.3f * kotlin.math.sin(i * 0.03f) else 0f }
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets) { 0.5f }
        @Synchronized override fun stemsStretched(handle: Long, ratio: Double): Long = next++
        override fun stemsRelease(handle: Long): Boolean = true
        override fun stemPosition(): Long = -1L
    }

    private companion object {
        const val CHANSON = "simu-essai"
        const val FRAMES = 48_000L * 64
    }
}
