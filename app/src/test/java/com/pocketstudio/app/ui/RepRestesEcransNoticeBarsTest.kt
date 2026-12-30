package com.pocketstudio.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.appViewModelsOfThisTest
import com.pocketstudio.app.nav.songWithTracks
import com.pocketstudio.app.record.NoteTakeUi
import com.pocketstudio.app.record.TakePhase
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.app.remix.SongInfo
import com.pocketstudio.app.remix.StemSet
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.app.remix.cutOnScreen
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.ProjectSession
import com.pocketstudio.model.i18n.Lang
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.IOException

/**
 * Lot REP-RESTES-ECRANS, 3, after its review: in very big letters the message lies over the play strip, and over nothing
 * else of the bar: « Sauvegarde impossible… », the crash's line and the tempo's « Annuler » stay seen and touchable; and
 * where the bar is away (« Découper la chanson »), it keeps its card at the thumb.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class RepRestesEcransNoticeBarsTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    /** The songs' stems are read (20 s); nothing sounds. */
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
            FloatArray((minOf(count, FRAMES - start).coerceAtLeast(0) * 2).toInt()) { 0.1f }
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets) { 0.5f }
        @Synchronized override fun stemsStretched(handle: Long, ratio: Double): Long = next++
        override fun stemsRelease(handle: Long): Boolean = true
        override fun stemPosition(): Long = -1L
    }

    @After
    fun end() {
        RuntimeEnvironment.setFontScale(1f)
        h.finish()
        NativeEngine.sink = null
        StemStore.dirFor(h.app, SONG).parentFile?.deleteRecursively()
        File(h.app.filesDir, "last_crash.txt").delete()
    }

    private fun tap(tag: String) {
        h.awaitTag(tag)
        val node = compose.onNodeWithTag(tag, useUnmergedTree = true)
        runCatching { node.performScrollTo() }
        node.performClick()
        compose.mainClock.advanceTimeBy(800)
        compose.waitForIdle()
    }

    private fun box(tag: String): Rect = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    private fun voicePage(font: Float, build: RhythmViewModel.() -> Unit = { songWithTracks() }) {
        RuntimeEnvironment.setFontScale(font)
        h.start(simple = false, scale = 1.3f, lang = Lang.FR, build = build)
        tap("top_record")
        tap("record_choice_mic")
        tap("record_place_go")
        assertNotNull("the message shows", h.vm.notice.value)
        compose.waitForIdle()
    }

    /** [tag] is seen whole beside the message, and the message is not laid over it. */
    private fun isFree(tag: String) {
        compose.onNodeWithTag("notice").assertIsDisplayed()
        compose.onNodeWithTag(tag, useUnmergedTree = true).assertIsDisplayed()
        assertFalse("the message ${box("notice")} covers $tag ${box(tag)}", box("notice").overlaps(box(tag)))
    }

    private fun saveFails() {
        val field = ProjectSession::class.java.getDeclaredField("_lastSaveError").apply { isAccessible = true }
        @Suppress("UNCHECKED_CAST")
        (field.get(h.vm.session) as MutableStateFlow<Throwable?>).value = IOException("No space left on device")
        compose.waitForIdle()
    }

    private fun tempoIsSet() {
        h.vm._tempoSet.value = RhythmViewModel.TempoSet("Boys", 128.0, 120.0)
        compose.waitForIdle()
    }

    @Test fun aFailedSaveStaysReadAt130() { voicePage(1.3f); saveFails(); isFree("save_error") }
    @Test fun aFailedSaveStaysReadAt150() { voicePage(1.5f); saveFails(); isFree("save_error") }
    @Test fun aFailedSaveStaysReadAt200() { voicePage(2f); saveFails(); isFree("save_error") }

    @Test
    fun theCrashLineStaysTouchableAt150() {
        File(h.app.filesDir, "last_crash.txt").writeText("Version 0.22 · 2026-10-24 · thread main\njava.lang.IllegalStateException: boum")
        voicePage(1.5f)
        isFree("crash_banner")
    }

    @Test fun theTemposUndoStaysTouchableAt130() { voicePage(1.3f); tempoIsSet(); tempoIsUndone() }
    @Test fun theTemposUndoStaysTouchableAt150() { voicePage(1.5f); tempoIsSet(); tempoIsUndone() }
    @Test fun theTemposUndoStaysTouchableAt200() { voicePage(2f); tempoIsSet(); tempoIsUndone() }

    /** Notes taken on another page, whose choice (« Garder », « Refaire ») waits under the bar on the voice's page. */
    @Test
    fun theTakesChoiceStaysTouchableAt200() {
        voicePage(2f)
        h.vm._noteTake.value = NoteTakeUi(TakeSource.ACID, TakePhase.DONE, notes = 4)
        compose.waitForIdle()
        isFree("take_done")
    }

    /** The take still runs as the voice's page opens: « Arrêter » stays under the finger. */
    @Test
    fun theRunningTakesStopStaysTouchableAt200() {
        voicePage(2f)
        h.vm._noteTake.value = NoteTakeUi(TakeSource.ACID, TakePhase.RECORDING, notes = 4)
        compose.waitForIdle()
        isFree("record_running")
        isFree("record_stop")
    }

    @Test
    fun theEmptyTakeStaysReadAt200() {
        voicePage(2f)
        h.vm._takeEmpty.value = true
        compose.waitForIdle()
        isFree("take_empty")
    }

    private fun tempoIsUndone() {
        isFree("tempo_banner")
        compose.onNodeWithTag("tempo_banner_undo", useUnmergedTree = true).performClick()
        compose.waitForIdle()
        assertTrue("« Annuler » of the tempo was reached", h.vm.tempoSet.value == null)
    }

    /** « Découper la chanson » open, the bar is away: the message keeps its card, in the room the page gives it. */
    @Test
    fun overTheCutTheMessageKeepsItsCard() {
        withASong()
        RuntimeEnvironment.setFontScale(1.3f)
        h.start(simple = true, scale = 1.3f, lang = Lang.FR, launchChoice = true, build = { useSong(song()) })
        h.vm.dismissNotice()
        tap("launch_continue")
        tap("thumb_more")
        tap("plus_remix")
        cutUnderTheMessage()
    }

    @Test
    fun overTheCutTheMessageKeepsItsCardInTheCompleteMode() {
        withASong()
        voicePage(2f) { useSong(song()) }
        tap("notice_close")
        tap("audio_page_1")
        cutUnderTheMessage()
    }

    private fun withASong() {
        NativeEngine.sink = Sink()
        h.appViewModelsOfThisTest()
    }

    private fun song(): StemSet {
        val dir = StemStore.dirFor(h.app, SONG).apply { mkdirs() }
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        return StemStore.commit(dir, "Boys", 20.0, SongInfo(bpm = 120.0, firstBeat = 0.0))
    }

    private fun cutUnderTheMessage() {
        // By its action: in the biggest letters the page leaves this button hardly any room, which is not what is looked at here.
        h.awaitTag("remix_cut_thumb")
        compose.onNodeWithTag("remix_cut_thumb", useUnmergedTree = true).performSemanticsAction(SemanticsActions.OnClick)
        h.awaitTag("cut_screen")
        assertTrue("the cut has the bar's room", cutOnScreen.value)
        h.vm._notice.value = "Le moteur audio n'a pas démarré."
        compose.waitForIdle()
        isFree("cut_screen")
        assertTrue("the card lies over the thumb's bar", box("notice").bottom <= box("thumb_bar").top + 1f)
        tap("notice_close")
    }

    /** The strip folded under the message is neither seen nor touched, and comes back as the message goes. */
    @Test
    fun theFoldedStripComesBackWithCompris() {
        voicePage(2f)
        compose.onNodeWithTag("play_strip", useUnmergedTree = true).assertIsNotDisplayed()
        aWholeLineIsRead()
        tap("notice_close")
        compose.onNodeWithTag("play_strip", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test fun aWholeLineIsReadAt130() { voicePage(1.3f); aWholeLineIsRead() }
    @Test fun aWholeLineIsReadAt150() { voicePage(1.5f); aWholeLineIsRead() }

    private fun aWholeLineIsRead() {
        val words = compose.onAllNodes(hasAnyAncestor(hasTestTag("notice")) and androidx.compose.ui.test.hasText(h.vm.notice.value!!), useUnmergedTree = true).onFirst()
        val laid = mutableListOf<TextLayoutResult>()
        words.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(laid) }
        val line = laid.first().getLineBottom(0) - laid.first().getLineTop(0)
        val seen = words.fetchSemanticsNode().boundsInRoot.height
        assertTrue("$seen px of the message show, a line is $line", seen >= line)
    }

    private companion object {
        const val SONG = "restes-ecrans-cut"
        const val FRAMES = 20L * 48_000
    }
}
