package com.pocketstudio.app.ui

import android.app.Application
import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.ClosingSaves
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Duration

/** S-n7-5: « Je déplace la lecture au milieu d'une mesure : la barre du haut dit aussi le temps. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp")
class RepGelBeatTest {
    @get:Rule
    val compose = createComposeRule()

    /** A phone's engine as far as its place in the song goes: [at], in steps. */
    private class Engine : CommandSink {
        private var next = 1L
        @Volatile var at = 0
        override fun songStep(): Int = at
        override fun absoluteStep(): Int = at
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    private val engine = Engine()
    private lateinit var vm: RhythmViewModel

    @Before
    fun french() { I18n.lang = Lang.FR; I18n.everyday = false }

    @After
    fun noEngine() {
        if (vm.transport.value.playing) vm.togglePlay()
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
        french()
    }

    private fun idle(ms: Long) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms)); compose.mainClock.advanceTimeBy(ms); compose.waitForIdle() }

    /** The strip under the top bar, [width] dp wide, over a song of eight bars that plays. */
    private fun playing(width: Int = 400) {
        val app: Application = ApplicationProvider.getApplicationContext()
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = engine
        vm = RhythmViewModel(app)
        vm.session.edit {
            it.copy(
                scenes = listOf(Scene("A", DrumPattern(steps = 64), label = "Intro"), Scene("B", DrumPattern(steps = 64), label = "Refrain")),
                song = listOf(SongPart(1), SongPart(1)),
            ).sanitized()
        }
        compose.setContent { PocketStudioTheme { Box(Modifier.width(width.dp)) { PositionStrip(vm, tempoOpen = false, setTempoOpen = {}) } } }
        vm.togglePlay()
        idle(300)
        assertTrue("it plays", vm.transport.value.playing)
    }

    private fun bar(): String = compose.onNodeWithTag("top_position_bar", useUnmergedTree = true).fetchSemanticsNode()
        .config[SemanticsProperties.Text].joinToString("") { it.text }

    private fun movedTo(step: Int): String { engine.at = step; idle(600); return bar() }

    @Test
    fun movedToTheMiddleOfABarTheTopSaysTheBeatToo() {
        playing()
        assertEquals("mes. 3.3/8", movedTo(2 * 16 + 8))
        assertEquals("the next beat", "mes. 3.4/8", movedTo(2 * 16 + 13))
        assertEquals("the next bar", "mes. 4.1/8", movedTo(3 * 16))
    }

    @Test
    fun inTheSimpleModeTheBarIsSaidWhole() {
        I18n.everyday = true
        playing()
        assertEquals("mesure 3.3/8", movedTo(2 * 16 + 8))
    }

    @Test
    fun control_stoppedOnlyTheBarIsSaid() {
        playing()
        movedTo(2 * 16 + 8)
        vm.togglePlay()
        idle(600)
        assertEquals("mes. 1/8", bar())
    }

    /** The letters doubled on a narrow phone, in every language: whatever is said, its figures are whole. */
    @Test
    @Config(qualifiers = "w320dp-h640dp", fontScale = 2f)
    fun inBigLettersTheFiguresStayWhole() {
        playing(width = 320)
        for (everyday in listOf(false, true)) for (l in Lang.entries) {
            I18n.everyday = everyday
            I18n.lang = l
            assertTrue("${l.code}, simple $everyday: ${movedTo(3 * 16 + 4)}", Regex("4(\\.2)?/8").containsMatchIn(bar()))
        }
    }

    @Test
    fun everyLanguageSaysTheBeat() {
        playing()
        for (everyday in listOf(false, true)) for (l in Lang.entries) {
            I18n.everyday = everyday
            I18n.lang = l
            assertTrue("${l.code}, simple $everyday: ${movedTo(3 * 16 + 4)}", "4.2/8" in bar())
        }
    }
}
