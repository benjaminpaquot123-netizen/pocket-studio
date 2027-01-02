package com.pocketstudio.app.remix

import androidx.activity.ComponentActivity
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.Tour6Shell
import com.pocketstudio.app.nav.appViewModelsOfThisTest
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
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
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Lot C18T-49, the V1 points played in the whole app: where a piece sent from the cut or from « Mes bouts » is shown
 * (V1-029, V1-120), the drum pad the cut was opened from (V1-052), a drum pad sent to the Live from its sheet (V1-090)
 * and the timeline found again as it was left (V1-111).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class C18t49AllerVoirTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    /** The songs' stems are read (20 s each); nothing sounds. */
    private class Sink : CommandSink {
        private var next = 1L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 4800L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
        @Synchronized override fun stemsLoad(paths: Array<String>): Long = next++
        override fun stemsFrames(handle: Long): Long = FRAMES
        override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray =
            FloatArray((minOf(count, FRAMES - start).coerceAtLeast(0) * 2).toInt()) { if (start in SILENT) 0f else 0.1f }
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets) { 0.5f }
        @Synchronized override fun stemsStretched(handle: Long, ratio: Double): Long = next++
        override fun stemsRelease(handle: Long): Boolean = true
        override fun stemPosition(): Long = -1L
    }

    @Before
    fun appViewModels() {
        NativeEngine.sink = Sink()
        h.appViewModelsOfThisTest()
    }

    @After
    fun end() {
        h.finish()
        NativeEngine.sink = null
        StemStore.dirFor(h.app, SONG).parentFile?.deleteRecursively()
        CutShelfStore.of(h.app).removeSong(SONG)
    }

    private fun settle() = repeat(10) { shell.idle(100) }

    private fun tap(tag: String) {
        assertTrue("« $tag » is not on the screen", shell.reached(10_000) { shell.has(tag) })
        if (shell.has("notice_close")) { shell.tap("notice_close"); settle() }
        runCatching { compose.onNodeWithTag(tag, useUnmergedTree = true).performScrollTo() }
        shell.tap(tag)
        settle()
    }

    private fun start() {
        val dir = StemStore.dirFor(h.app, SONG).apply { mkdirs() }
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        val song = StemStore.commit(dir, "Boys", 20.0, SongInfo(bpm = 120.0, firstBeat = 0.0))
        h.start(build = { useSong(song) })
        androidx.lifecycle.ViewModelProvider(com.pocketstudio.app.projects.AppViewModels.of(h.app))[RemixViewModel::class.java].refreshSets()
        settle()
    }

    /** The voice, one second, sent as the screens send it; waits for what is said of it. */
    private fun send(dest: StemDestination, start: Long = 48_000L) {
        val board = h.vm.stemBoard
        board.send(StemSelection(SONG, 3, start, start + 48_000L), dest)
        assertTrue("nothing said: ${board.state.value}", shell.reached(15_000) { board.state.value.busy == null && board.state.value.message != null })
        settle()
    }

    private fun cut() {
        tap("tab_Sons")
        tap("sons_Remix")
        tap("remix_cut_thumb")
        assertTrue("the cut", shell.reached(10_000) { shell.has("cut_screen") })
    }

    private fun livePadWithThePiece(): Int {
        val on = (0 until com.pocketstudio.model.LivePads.MAX).filter { i -> h.vm.project.value.live.at(i)?.let { it.file !in listOf("un.wav", "deux.wav") } == true }
        assertEquals("the piece is on one live pad; said: ${h.vm.stemBoard.state.value.message}", 1, on.size)
        return on.single()
    }

    private fun assertOnItsLivePad() {
        val pad = livePadWithThePiece()
        assertTrue("the Live's pads are not on the screen", shell.has("live_pad_$pad"))
        repeat(5) { settle() }
        // In sight, not only there: the panel used to scroll down to the end of the pad's settings.
        val node = compose.onNodeWithTag("live_pad_$pad", useUnmergedTree = true).fetchSemanticsNode()
        assertTrue("live pad ${pad + 1} is out of sight: ${node.boundsInRoot} of ${node.size}", node.boundsInRoot.height >= node.size.height - 1f && node.boundsInRoot.width >= node.size.width - 1f)
        assertTrue("live pad ${pad + 1} does not show chosen", node.config.getOrElse(androidx.compose.ui.semantics.SemanticsProperties.Selected) { false })
    }

    /** Pads 1 and 2 hold another piece: the pad shown is never the first by default. */
    private fun twoPadsTaken() = h.vm.session.edit { p ->
        p.copy(live = p.live.withAt(0, com.pocketstudio.model.LiveClip("un.wav", "Un")).withAt(1, com.pocketstudio.model.LiveClip("deux.wav", "Deux")))
    }

    /** V1-029: « Je touche « Aller aux pads » : les pads s'affichent, avec mon bout dessus. » */
    @Test
    fun goToThePadsShowsThePadOfThePiece() {
        start()
        twoPadsTaken()
        WorkshopTestKit.seed(checkNotNull(h.vm.stemBoard.cutShelf()), SONG, "Boys", 2)
        tap("tab_Structure")
        tap("my_pieces")
        send(StemDestination.Pad())
        tap("workshop_banner_go")
        assertOnItsLivePad()
    }

    /** V1-120: « Je pose la voix sur un pad puis je touche « Voir » : ce pad apparaît, choisi. » */
    @Test
    fun seeAfterTheVoiceOnALivePadShowsThatPad() {
        start()
        twoPadsTaken()
        cut()
        send(StemDestination.Pad())
        tap("cut_message_see")
        assertOnItsLivePad()
    }

    /** V1-120, on a small phone with big letters. */
    @Test
    @Config(qualifiers = "w360dp-h780dp-xhdpi")
    fun seeAfterTheVoiceShowsThatPadOnASmallPhone() {
        org.robolectric.RuntimeEnvironment.setFontScale(1.3f)
        start()
        twoPadsTaken()
        cut()
        send(StemDestination.Pad())
        tap("cut_message_see")
        assertOnItsLivePad()
    }

    /** V1-120: « Régler les pads » opens the settings of the pad shown, and once they are done no pad stays chosen. */
    @Test
    fun thePadsSettingsAfterSeeAreThatPads() {
        start()
        twoPadsTaken()
        cut()
        send(StemDestination.Pad())
        tap("cut_message_see")
        assertOnItsLivePad()
        val pad = livePadWithThePiece()
        tap("live_edit")
        assertTrue("the settings closed by themselves", shell.has("live_editor"))
        // S-55-3 (P-55): « Les messages sur un pad du Live me disent sa page et son numéro (« pad B3 »), jamais « pad 19 » seul. »
        val title = com.pocketstudio.model.i18n.tr("Pad %1\$s : %2\$s", com.pocketstudio.app.padlive.padName(pad), "").trim()
        assertTrue("the settings of another pad than ${pad + 1}", compose.onAllNodes(androidx.compose.ui.test.hasText(title, substring = true), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty())
        tap("live_done")
        val node = compose.onNodeWithTag("live_pad_$pad", useUnmergedTree = true).fetchSemanticsNode()
        assertTrue("the pad is still shown chosen", !node.config.getOrElse(androidx.compose.ui.semantics.SemanticsProperties.Selected) { false })
    }

    /** V1-120, a drum pad chosen in the list. */
    @Test
    fun seeAfterTheVoiceOnADrumPadShowsThatPad() {
        start()
        h.vm.selectPad(0)
        cut()
        send(StemDestination.Pad(5))
        assertNotNull("mise en place", h.vm.project.value.drums.lanes[5].sample)
        tap("cut_message_see")
        assertFalse("still the cut", shell.has("cut_screen"))
        assertTrue("the pads are not on the screen", shell.has("open_library"))
        assertEquals("the pad chosen", 5, h.vm.transport.value.selectedPad)
    }

    /** V1-052: « J'ouvre la découpe depuis un pad de batterie : le bout choisi arrive sur ce pad. » */
    @Test
    fun theCutOpenedFromADrumPadSendsThePieceThere() {
        start()
        tap("tab_Sons")
        h.vm.selectPad(5)
        settle()
        tap("open_library")
        tap("library_cut_$SONG")
        assertTrue("the cut", shell.reached(10_000) { shell.has("cut_screen") })
        send(StemDestination.Pad())
        assertNotNull("the piece is not on the drum pad: ${h.vm.stemBoard.state.value.message}", h.vm.project.value.drums.lanes[5].sample)
        assertTrue("a live pad took it too", (0 until com.pocketstudio.model.LivePads.MAX).all { h.vm.project.value.live.at(it) == null })
        // The next piece goes where a piece always goes: an empty live pad, the drum pad keeps the first.
        val first = h.vm.project.value.drums.lanes[5].sample
        h.vm.stemBoard.dismissMessage()
        send(StemDestination.Pad(), start = 200_000L)
        assertEquals("the second piece replaced the first", first, h.vm.project.value.drums.lanes[5].sample)
        livePadWithThePiece()
    }

    /** V1-052: the first piece had no sound in it: nothing was put, the next one still goes on the drum pad chosen. */
    @Test
    fun aSilentPieceDoesNotLoseTheDrumPadChosen() {
        start()
        tap("tab_Sons")
        h.vm.selectPad(5)
        settle()
        tap("open_library")
        tap("library_cut_$SONG")
        assertTrue("the cut", shell.reached(10_000) { shell.has("cut_screen") })
        send(StemDestination.Pad(), start = 400_000L)
        assertEquals("mise en place : the silent piece was put", null, h.vm.project.value.drums.lanes[5].sample)
        h.vm.stemBoard.dismissMessage()
        send(StemDestination.Pad())
        assertNotNull("the piece is not on the drum pad: ${h.vm.stemBoard.state.value.message}", h.vm.project.value.drums.lanes[5].sample)
    }

    /** V1-052: a cut opened from a pad, then left, no longer aims at that pad (DECISIONS.md, « jamais remplacé sans le choisir »). */
    @Test
    fun theCutLeftForgetsTheDrumPad() {
        start()
        tap("tab_Sons")
        h.vm.selectPad(5)
        settle()
        tap("open_library")
        tap("library_cut_$SONG")
        assertTrue("the cut", shell.reached(10_000) { shell.has("cut_screen") })
        tap("cut_close")
        cut()
        send(StemDestination.Pad())
        assertEquals("the drum pad was replaced unasked", null, h.vm.project.value.drums.lanes[5].sample)
        livePadWithThePiece()
    }

    private fun padSheet(pad: Int) {
        tap("tab_Sons")
        h.vm.selectPad(pad)
        settle()
        tap("pad_settings")
        assertTrue("the pad's sheet", shell.reached(10_000) { shell.has("pad_sheet") })
    }

    /** V1-090: « J'ouvre la fiche d'un pad de batterie : un bouton l'envoie vers un pad du Live. » */
    @Test
    fun theDrumPadsSheetSendsItToALivePad() {
        start()
        send(StemDestination.Pad(5))
        val sound = checkNotNull(h.vm.project.value.drums.lanes[5].sample)
        padSheet(5)
        tap("pad_to_live")
        assertEquals("the pad's own sound", sound.file, h.vm.project.value.live.at(livePadWithThePiece())!!.file)
        assertTrue("nothing says where it went", shell.has("pad_to_live_said"))
        // A second touch makes no copy.
        tap("pad_to_live")
        livePadWithThePiece()
    }

    private fun library() = androidx.lifecycle.ViewModelProvider(compose.activity)[com.pocketstudio.app.library.SoundLibraryViewModel::class.java]

    private fun said(): String = compose.onNodeWithTag("pad_to_live_said", useUnmergedTree = true).fetchSemanticsNode()
        .config[androidx.compose.ui.semantics.SemanticsProperties.Text].joinToString("") { it.text }

    private fun kitSound() = com.pocketstudio.app.audio.Pcm(FloatArray(9600) { 0.3f }, 2, 48_000)

    /** V1-090: a pad with the kit's own sound has no file yet: it goes to a live pad too, once. */
    @Test
    fun aPadWithTheKitsSoundGoesToALivePadOnce() {
        start()
        library().kitCache[5] = kitSound()
        padSheet(5)
        tap("pad_to_live")
        assertTrue("not on a live pad, it says « ${said()} »", shell.reached(10_000) { h.vm.project.value.live.at(0) != null })
        settle()
        assertTrue("it says « ${said()} »", "est sur le pad live 1" in said())
        tap("pad_to_live")
        assertTrue("it says « ${said()} »", shell.reached(10_000) { "est déjà sur le pad live 1" in said() })
        assertEquals("a second copy", 0, livePadWithThePiece())
    }

    /** V1-090: another sound that only has the same name is not that sound: the pad still goes to the Live. */
    @Test
    fun anotherSoundOfTheSameNameIsNotTheKits() {
        start()
        library().kitCache[5] = kitSound()
        val kitName = com.pocketstudio.app.rhythm.DrumKitInfo.names[5]
        h.vm.session.edit { p -> p.copy(live = p.live.withAt(0, com.pocketstudio.model.LiveClip("un.wav", kitName))) }
        padSheet(5)
        tap("pad_to_live")
        assertTrue("not on a live pad, it says « ${said()} »", shell.reached(10_000) { h.vm.project.value.live.at(1) != null })
    }

    /** V1-090: the kit's sound cannot be read: the sheet says so, it does not stay on « vers le pad live… ». */
    @Test
    fun aKitSoundThatCannotBeReadIsSaid() {
        start()
        library().kitCache.remove(5)
        padSheet(5)
        tap("pad_to_live")
        assertTrue("it says « ${said()} »", shell.reached(10_000) { "n'a pas pu être lu" in said() })
    }

    private fun ruler(): List<Int> {
        val b = compose.onNodeWithTag("timeline_ruler").captureToImage().asAndroidBitmap()
        return IntArray(b.width * b.height).also { b.getPixels(it, 0, b.width, 0, 0, b.width, b.height) }.toList()
    }

    /** V1-111: « Je quitte la ligne du temps puis j'y reviens : le zoom et la position sont les mêmes. » */
    @Test
    fun theTimelineIsFoundAgainAsItWasLeft() {
        h.start()
        settle()
        tap("tab_Structure")
        if (!shell.has("timeline_ruler")) tap("structure_timeline")
        val opening = ruler()
        repeat(3) { tap("timeline_zoom_in") }
        val left = ruler()
        assertFalse("mise en place : the zoom changed nothing", opening == left)
        tap("structure_parts")
        tap("structure_timeline")
        assertTrue("« Parties » then back: another zoom or place", left == ruler())
        tap("tab_Sons")
        tap("tab_Structure")
        assertTrue("another tab then back: another zoom or place", left == ruler())
    }

    private companion object {
        const val SONG = "song-mine"
        const val FRAMES = 48_000L * 20
        /** Nothing is sung there. */
        val SILENT = 380_000L..500_000L
    }
}
