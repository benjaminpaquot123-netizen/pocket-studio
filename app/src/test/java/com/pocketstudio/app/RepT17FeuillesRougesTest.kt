package com.pocketstudio.app

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.Tour6Shell
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.tuto.PrefsTutoStore
import com.pocketstudio.app.tuto.TutoTestHooks
import com.pocketstudio.app.ui.sceneInfo
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DrumArrangement
import com.pocketstudio.model.MultiInstruments
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PartIntents
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.sceneLabel
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import java.io.File
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowToast

/**
 * Lot REP-T17-FEUILLES, the reds written ahead (docs/lots/REP-ROUGES-APPROOT.md): sheets, pages and buttons that say
 * the right name, one acceptance phrase of the owner's list each, read on the screen. The setups are checked with
 * `check` (« mise en place »): only an assertion that quotes the defect's number is the defect.
 * What each one says today: docs/audits/ultra/rep-rouges-approot-rapport.md.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)  // the texts take their real width
@Config(qualifiers = "w360dp-h780dp")
class RepT17FeuillesRougesTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @Before
    fun quiet() = ShadowToast.reset()

    @After
    fun end() {
        h.finish()
        NativeEngine.sink = null
        TutoTestHooks.kitOffer = true
    }

    // --- What the user sees -----------------------------------------------------------------------

    private fun settle() = repeat(10) { shell.idle(100) }

    private fun setup(ok: Boolean, what: String) = check(ok) { "mise en place : $what ; à l'écran : ${words().take(40)}" }

    private fun tap(tag: String) {
        setup(shell.reached(10_000) { shell.has(tag) }, "« $tag » absent")
        shell.tap(tag)
        settle()
    }

    private fun all(): List<SemanticsNode> {
        val out = mutableListOf<SemanticsNode>()
        fun walk(n: SemanticsNode) { out += n; n.children.forEach(::walk) }
        compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach(::walk)
        return out
    }

    /** Every text on the screen, the windows over it too, and the system's short messages. */
    private fun words(): List<String> =
        all().flatMap { n -> n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } }.filter { it.isNotBlank() } +
            listOfNotNull(ShadowToast.getTextOfLatestToast())

    /** After [act]: the texts that were not there before. */
    private fun newWords(before: List<String>): List<String> {
        val left = before.toMutableList()
        return words().filter { !left.remove(it) }
    }

    private fun re(s: String) = Regex(s, RegexOption.IGNORE_CASE)

    /** Touches the button that carries (or contains) the text or the description [label]. */
    private fun tapLabel(label: String) {
        fun reads(n: SemanticsNode) = n.config.getOrNull(SemanticsProperties.Text).orEmpty().any { it.text == label } ||
            label in n.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty()
        fun find(): SemanticsNode? = all().firstOrNull(::reads)?.let { n ->
            generateSequence(n) { it.parent }.firstOrNull { it.config.getOrNull(SemanticsActions.OnClick) != null }
        }
        setup(shell.reached(5_000) { find() != null }, "« $label » absent")
        compose.runOnUiThread { find()!!.config[SemanticsActions.OnClick].action!!.invoke() }
        settle()
    }

    private fun textsUnder(tag: String): List<String> {
        val out = mutableListOf<String>()
        fun walk(n: SemanticsNode) { n.config.getOrNull(SemanticsProperties.Text)?.forEach { out += it.text }; n.children.forEach(::walk) }
        all().firstOrNull { it.config.getOrNull(SemanticsProperties.TestTag) == tag }?.let(::walk)
        return out
    }

    // --- The defects ------------------------------------------------------------------------------

    /** T17-118: the first track's own name, on its sheet of sounds. */
    @Test
    fun t17_118_theSheetOfTheFirstTrackWearsItsName() {
        h.start(simple = false)
        compose.runOnIdle { h.vm.renameTrack(0, "Grosse corde") }
        settle()
        tap("tab_Structure")
        setup("Grosse corde" in words(), "la première piste ne s'appelle pas « Grosse corde »")
        tap("timeline_name_inst:0")
        if (!shell.has("sound_chooser_title")) tapLabel("Changer le son")
        setup(shell.reached(5_000) { shell.has("sound_chooser_title") }, "la feuille des sons ne s'ouvre pas")
        assertEquals("T17-118 : titre de la feuille des sons", listOf("Son de : Grosse corde"), textsUnder("sound_chooser_title"))
    }

    /** T17-132: the copy says it is one; the part it was made from does not. */
    @Test
    fun t17_132_onlyTheCopySaysItIsACopy() {
        h.start(simple = false)
        val from = h.vm.project.value.scene
        compose.runOnIdle { h.vm.duplicateScene() }
        settle()
        val copy = h.vm.project.value.scene
        setup(copy != from, "la partie n'est pas copiée")
        val said = "copie de la partie"
        setup(said in sceneInfo(h.vm.project.value, copy to from), "la copie ne dit pas d'où elle vient")
        compose.runOnIdle { h.vm.selectScene(from) }
        settle()
        setup(h.vm.project.value.scene == from, "la partie d'origine n'est pas à l'écran")
        val info = sceneInfo(h.vm.project.value, copy to from)
        assertTrue("T17-132 : la partie d'origine se dit copie de sa copie : « $info »", said !in info)
        // The same once the app no longer holds which was copied from which (a song opened again).
        val later = sceneInfo(h.vm.project.value)
        assertTrue("T17-132 : sans souvenir de la copie, la partie d'origine se dit copie : « $later »", said !in later)
    }

    /** T17-88: an empty pad has no sound to change. */
    @Test
    fun t17_88_anEmptyPadAsksToChooseASound() {
        NativeEngine.sink = BenchEngine()
        h.start(launchChoice = true) { session.edit { PadLive.newProject() } }
        h.awaitTag("launch_continue")
        shell.tap("launch_continue")
        setup(shell.reached(30_000) { shell.has("padlive_more") }, "Pad Live ne s'ouvre pas")
        compose.runOnIdle { h.vm.clearLive(15) }
        settle()
        setup(h.vm.project.value.live.at(15) == null, "le pad 16 n'est pas vide")
        tap("padlive_pad_15")
        setup(shell.reached(10_000) { shell.has("padlive_pick") }, "la feuille du pad ne s'ouvre pas")
        val title = textsUnder("padlive_pick").take(3)
        assertTrue("T17-88 : pad vide, la feuille ne s'appelle pas « Choisir un son » : $title", "Choisir un son" in title && "Changer le son" !in title)
    }

    /** T17-91: the take stopped from another tab: kept, and where. */
    @Test
    fun t17_91_aTakeStoppedFromAnotherTabSaysWhereItIs() {
        NativeEngine.sink = BenchEngine()
        h.start(simple = false)
        compose.runOnIdle { h.vm.addAudioTrack() }
        val track = h.vm.project.value.audioTracks.last()
        compose.runOnIdle { h.vm.recordAudio(track.id) }
        setup(shell.reached(20_000) { (h.vm.audioRecording.value?.seconds ?: 0f) > 1.5f }, "la prise n'enregistre pas")
        tap("tab_Mix")
        setup(h.vm.audioRecording.value != null, "la prise s'est arrêtée toute seule")
        val before = words()
        tap("top_record")
        setup(shell.reached(20_000) { h.vm.project.value.audioTracks.any { it.id == track.id && it.clip != null } }, "la prise n'est pas sur sa piste")
        val kept = re("gard")
        val where = re("audio|" + Regex.escape(track.name))
        val ok = shell.reached(4_000) { newWords(before).any { kept in it && where in it } }
        assertTrue("T17-91 : prise arrêtée depuis le Mix, rien ne dit qu'elle est gardée ni où ; nouveau à l'écran : ${newWords(before).take(8)}", ok)
    }

    /** T17-95: a real instrument plays: it alone is ticked. */
    @Test
    fun t17_95_onlyTheSoundThatPlaysIsTicked() {
        h.start(simple = false)
        val e = MultiInstruments.KNOWN.first { it.pack == MultiInstruments.PIANO_SALAMANDER }
        val lead = h.trackId("Lead")
        compose.runOnIdle { h.vm.useMultiInstrument(e.pack, e.name, e.fallback, id = lead) }
        settle()
        tap("tab_Structure")
        tap("timeline_name_${h.inst("Lead")}")
        if (!shell.has("sound_chooser")) tapLabel("Changer le son")
        setup(shell.reached(5_000) { shell.has("sound_chooser") }, "la feuille des sons ne s'ouvre pas")
        fun tag(n: SemanticsNode) = n.config.getOrNull(SemanticsProperties.TestTag).orEmpty()
        // The tiles of the sheet: the shelf's (synth_sounds_<n>) and the real instruments' (real_<pack>).
        fun ticked() = all().filter { it.config.getOrNull(SemanticsProperties.Selected) == true }.map { n -> tag(n) }
            .filter { it.startsWith("synth_sounds_") || it.startsWith("real_") }
        assertEquals("T17-95 : cochés pendant que « ${e.name} » joue", listOf("real_${e.pack}"), ticked())
    }

    /** T17-151: one name for a page, on its tile and in the line that says where I am, in Korean too. */
    @Test
    fun t17_151_thePathWearsTheNameOfThePage() {
        h.start(simple = false, lang = Lang.KO)
        tap("tab_Plus")
        val wrong = listOf("Fond" to "Lecture en arrière-plan", "Son" to "Son de test").mapNotNull { (page, name) ->
            setup(tr(name) in words(), "la tuile « $name » absente")
            tap("tool_$page")
            val path = textsUnder("plus_back").last().removePrefix(" · ")
            tap("plus_back")
            if (path == tr(name)) null else "« ${tr(name)} » se lit « $path »"
        }
        assertTrue("T17-151 : le fil d'Ariane n'a pas le nom de la page : $wrong", wrong.isEmpty())
    }

    /** T17-124: the two jargon names of the parts, said clearly where the part is read. */
    @Test
    fun t17_124_crashAndFillAreExplainedWhereThePartIsRead() {
        h.start(simple = false)
        tap("tab_Sons")
        if (!shell.has("part_header")) tap("sons_Rythme")
        setup(shell.has("part_header"), "le nom de la partie n'est pas à l'écran")
        val before = words()
        val bare = listOf(DrumArrangement.CRASH_LABEL to re("cymbale"), PartIntents.FILL_LABEL to re("roulement|transition|relance")).mapNotNull { (label, clear) ->
            compose.runOnIdle { h.vm.renameScene(h.vm.project.value.scene, label) }
            settle()
            setup(h.vm.project.value.let { it.sceneLabel(it.scene) } == label, "la partie ne s'appelle pas « $label »")
            if (newWords(before).any { clear in it }) null else textsUnder("part_header").toString()
        }
        assertTrue("T17-124 : le nom est nu, sans mot clair : $bare", bare.isEmpty())
    }

    /** T17-154 (doubt): the part playing is taken out of the song; it plays to its end, and is still the one named. */
    @Test
    fun t17_154_thePartTakenOutOfTheSongIsStillNamedWhileItPlays() {
        NativeEngine.sink = BenchEngine()
        h.start(simple = false)
        compose.runOnIdle { h.vm.toggleWholeSong() }
        setup(shell.reached(60_000) { h.vm.sessionUi.value.songIndex == 1 }, "le Refrain ne joue pas : ${h.vm.sessionUi.value}")
        setup(textsUnder("top_position").any { "Refrain" in it }, "le Refrain n'est pas nommé : ${textsUnder("top_position")}")
        compose.runOnIdle { h.vm.removeSongPart(1) }
        shell.idle(100)
        setup(h.vm.sessionUi.value.removed != null, "le Refrain ne finit pas de jouer")
        val said = textsUnder("top_position")
        assertTrue("T17-154 : le Refrain, sorti du morceau, joue encore ; le bouton nomme $said", said.any { "Refrain" in it })
        // The song emptied: that part goes on as a loop, and is the one named.
        compose.runOnIdle { while (h.vm.project.value.song.isNotEmpty()) h.vm.removeSongPart(0) }
        settle()
        setup(h.vm.transport.value.playing, "la musique s'est arrêtée")
        val alone = textsUnder("top_position")
        assertTrue("T17-154 : le morceau vidé, le Refrain tourne encore ; le bouton nomme $alone", alone.any { "Refrain" in it })
    }

    /** T17-03, what is left: two quick touches, one new song. */
    @Test
    fun t17_03_suite_restartTouchedTwiceMakesOneSong() {
        val steps = TutoCourse.of("house")!!.chaptersFor(TutoLevel.Facile).flatMap { it.steps }
        val done = steps.take(6).map { it.id }.toSet()
        TutoTestHooks.kitOffer = false
        h.start(simple = true, build = {
            session.edit { TutoTarget.of("house")!!.blank() }
            PrefsTutoStore(h.app).save(projectId, TutoProgress("house", TutoLevel.Facile, done, steps[6].id, active = false))
        })
        setup(shell.reached { shell.has("tuto_restart_quit") }, "le bouton « Recommencer » absent")
        val folder = File(h.app.filesDir, "projects")
        fun songs() = folder.list().orEmpty().filter { File(folder, it).isDirectory }.toSet()
        val opened = h.vm.projectId
        val before = songs() + opened
        val touch = all().first { it.config.getOrNull(SemanticsProperties.TestTag) == "tuto_restart_quit" }
            .config[SemanticsActions.OnClick].action!!
        compose.runOnUiThread { touch(); touch() }
        setup(shell.reached { CurrentProject.get(h.app) != opened }, "aucune chanson neuve ne s'ouvre")
        repeat(20) { runCatching { shell.idle(100) }; Thread.sleep(50) }
        val new = (songs() - before).size
        assertEquals("T17-03-SUITE : chansons créées par deux touches rapides", 1, new)
    }

    /** T12-38, what is left: « Annuler » says what it undid outside the Mode simple too. */
    @Test
    fun t12_38_suite_undoSaysWhatItUndidOutsideTheModeSimple() {
        h.start(simple = false)
        compose.runOnIdle { h.vm.renameTrack(h.trackId("Lead"), "Voix") }
        settle()
        val before = words()
        tap(if (shell.has("thumb_undo")) "thumb_undo" else "top_undo")
        setup(h.vm.project.value.tracks.any { it.name == "Lead" }, "« Annuler » n'a rien défait")
        val ok = shell.reached(3_000) { newWords(before).any { re("^annulé") in it } }
        assertTrue("T12-38-SUITE : hors du mode Simple, « Annuler » ne dit pas ce qu'il défait ; nouveau à l'écran : ${newWords(before).take(8)}", ok)
    }
}
