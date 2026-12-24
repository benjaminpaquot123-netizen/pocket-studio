package com.pocketstudio.app

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.Tour6Shell
import com.pocketstudio.app.tuto.TutoTestHooks
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DrumArrangement
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.clearCurrentScene
import com.pocketstudio.model.copySceneTo
import com.pocketstudio.model.firstEmptyScene
import com.pocketstudio.model.switchScene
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
 * Lot REP-T17-FEUILLES, the places next to the ones of [RepT17FeuillesRougesTest]: the same words wherever the same
 * thing is read or touched, and nothing said where the screen already says it.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)  // the texts take their real width
@Config(qualifiers = "w360dp-h780dp")
class RepT17FeuillesVoisinsTest {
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

    private fun textsUnder(tag: String): List<String> {
        val out = mutableListOf<String>()
        fun walk(n: SemanticsNode) { n.config.getOrNull(SemanticsProperties.Text)?.forEach { out += it.text }; n.children.forEach(::walk) }
        all().firstOrNull { it.config.getOrNull(SemanticsProperties.TestTag) == tag }?.let(::walk)
        return out
    }

    // --- The places -------------------------------------------------------------------------------

    /** T17-88: the whole library, opened from an empty pad's sheet, asks to choose too. */
    @Test
    fun theLibraryOfAnEmptyPadAsksToChooseASound() {
        NativeEngine.sink = BenchEngine()
        h.start(launchChoice = true) { session.edit { PadLive.newProject() } }
        h.awaitTag("launch_continue")
        shell.tap("launch_continue")
        setup(shell.reached(30_000) { shell.has("padlive_more") }, "Pad Live ne s'ouvre pas")
        compose.runOnIdle { h.vm.clearLive(15) }
        settle()
        tap("padlive_pad_15")
        tap("padlive_pick_more")
        setup(shell.reached(10_000) { shell.has("library_title") }, "la bibliothèque ne s'ouvre pas")
        assertEquals("T17-88 : titre de la bibliothèque, pad vide", listOf("Choisir un son"), textsUnder("library_title"))
    }

    /** T17-91: on the voice's own page the take is in sight: no message over it. */
    @Test
    fun aTakeStoppedOnItsOwnPageSaysNothingMore() {
        NativeEngine.sink = BenchEngine()
        h.start(simple = false)
        tap("tab_Sons")
        tap("sons_Audio")
        compose.runOnIdle { h.vm.addAudioTrack() }
        val track = h.vm.project.value.audioTracks.last()
        compose.runOnIdle { h.vm.recordAudio(track.id) }
        setup(shell.reached(20_000) { (h.vm.audioRecording.value?.seconds ?: 0f) > 1.5f }, "la prise n'enregistre pas")
        tap("top_record")
        setup(shell.reached(20_000) { h.vm.project.value.audioTracks.any { it.id == track.id && it.clip != null } }, "la prise n'est pas sur sa piste")
        settle()
        assertTrue("T17-91 : message en trop : ${ShadowToast.getTextOfLatestToast()}", ShadowToast.getTextOfLatestToast()?.contains("gardée sur la piste") != true)
    }

    /** T17-91: a take running, the user is on [leave]; [stop] ends it: the message says it is kept, and where. */
    private fun aTakeStoppedElsewhereIsSaid(leave: () -> Unit, stop: () -> Unit) {
        NativeEngine.sink = BenchEngine()
        h.start(simple = false)
        tap("tab_Sons")
        tap("sons_Audio")
        compose.runOnIdle { h.vm.addAudioTrack() }
        val track = h.vm.project.value.audioTracks.last()
        compose.runOnIdle { h.vm.recordAudio(track.id) }
        setup(shell.reached(20_000) { (h.vm.audioRecording.value?.seconds ?: 0f) > 1.5f }, "la prise n'enregistre pas")
        leave()
        setup(h.vm.audioRecording.value != null, "la prise s'est arrêtée toute seule")
        stop()
        setup(shell.reached(20_000) { h.vm.project.value.audioTracks.any { it.id == track.id && it.clip != null } }, "la prise n'est pas sur sa piste")
        val said = shell.reached(4_000) { ShadowToast.getTextOfLatestToast()?.contains("gardée sur la piste") == true }
        assertTrue("T17-91 : la prise arrêtée ne dit pas où elle est ; dernier message : ${ShadowToast.getTextOfLatestToast()}", said)
    }

    /** T17-91: ■ of the thumb's bar stops the song and the take with it. */
    @Test
    fun aTakeStoppedByTheThumbsStopIsSaidToo() = aTakeStoppedElsewhereIsSaid({ tap("tab_Mix") }, { tap("thumb_play") })

    /** T17-91: ■ of the top bar. */
    @Test
    fun aTakeStoppedByTheTopStopIsSaidToo() = aTakeStoppedElsewhereIsSaid({ tap("tab_Mix") }, { tap("top_play") })

    /** T17-91: the space's other pages do not show the track. */
    @Test
    fun aTakeStoppedFromTheTunersPageIsSaidToo() = aTakeStoppedElsewhereIsSaid(
        { compose.onAllNodesWithText("Accordeur")[0].performClick(); settle() }, { tap("top_record") },
    )

    /** T17-132: « Dupliquer » into a place before the part: the copy says it is one, its origin never. */
    @Test
    fun aPartDuplicatedBeforeItselfStaysTheOrigin() {
        h.start(simple = false)
        compose.runOnIdle { h.vm.session.edit { it.copy(song = emptyList()).copySceneTo(2).clearCurrentScene().switchScene(2) } }
        settle()
        setup(h.vm.project.value.firstEmptyScene() == 0, "la première place n'est pas libre")
        tap("tab_Structure")
        fun info() = if (shell.has("scene_info")) textsUnder("scene_info").joinToString(" ") else ""
        tap("scene_duplicate")
        setup(h.vm.project.value.scene == 0, "la copie n'est pas à l'écran")
        assertTrue("T17-132 : la copie ne dit pas d'où elle vient : ${info()}", "Partie A : copie de la partie C" in info())
        compose.runOnIdle { h.vm.selectScene(2) }
        settle()
        assertTrue("T17-132 : la partie d'origine se dit copie : ${info()}", "copie de" !in info())
    }

    /** T17-124: the explanation goes with the name, and only with it. */
    @Test
    fun onlyCrashAndFillAreExplained() {
        h.start(simple = false)
        tap("tab_Sons")
        if (!shell.has("part_header")) tap("sons_Rythme")
        fun name(label: String): List<String> {
            compose.runOnIdle { h.vm.renameScene(h.vm.project.value.scene, label) }
            settle()
            return textsUnder("part_header")
        }
        assertTrue("T17-124 : Crash", name(DrumArrangement.CRASH_LABEL).any { "cymbale" in it })
        assertTrue("T17-124 : Refrain garde une explication", name("Refrain").none { "cymbale" in it || "roulement" in it })
    }

    /** T12-38: the timeline's own « Annuler » says what it undid. */
    @Test
    fun theTimelinesUndoSaysWhatItUndid() {
        h.start(simple = false)
        tap("tab_Structure")
        tap("timeline_expand")
        compose.runOnIdle { h.vm.renameTrack(h.trackId("Lead"), "Voix") }
        settle()
        tap("timeline_undo")
        setup(h.vm.project.value.tracks.any { it.name == "Lead" }, "« Annuler » n'a rien défait")
        assertTrue("T12-38-SUITE : frise, « Annuler » ne dit rien : ${ShadowToast.getTextOfLatestToast()}", ShadowToast.getTextOfLatestToast().orEmpty().startsWith("Annulé"))
    }
}
