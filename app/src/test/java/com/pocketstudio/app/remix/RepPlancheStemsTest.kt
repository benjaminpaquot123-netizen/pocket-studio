package com.pocketstudio.app.remix

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.appViewModelsOfThisTest
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.StemOverview
import com.pocketstudio.app.settings.SettingsStore
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * L-R6 (TRI-RETOURS-1214, B4): « Après une séparation en nouveau projet, même après plusieurs Simple ↔ Pro, je retrouve
 * en Simple un bouton clair vers mes pistes séparées. » The whole app.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class RepPlancheStemsTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @Before
    fun appViewModels() = h.appViewModelsOfThisTest()

    @After
    fun end() {
        h.finish()
        StemStore.dirFor(h.app, SET).parentFile?.deleteRecursively()
    }

    private fun tap(tag: String) {
        val node = compose.onNodeWithTag(tag)
        if (!node.isDisplayed()) node.performScrollTo()
        node.performClick()
        compose.waitForIdle()
    }

    /** Two quiet seconds, 48 kHz stereo: a file the app can really open. */
    private fun wav(): ByteArray {
        val data = 48_000 * 2 * 4
        return ByteBuffer.allocate(44 + data).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray()); putInt(36 + data); put("WAVEfmt ".toByteArray()); putInt(16)
            putShort(1); putShort(2); putInt(48_000); putInt(48_000 * 4); putShort(4); putShort(16)
            put("data".toByteArray()); putInt(data)
        }.array()
    }

    private fun song(): StemSet {
        val dir = StemStore.dirFor(h.app, SET)
        dir.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(wav()) }
        return StemStore.commit(dir, "Ma chanson", 2.0, SongInfo(bpm = 98.0, firstBeat = 0.1, root = 9, minor = true))
    }

    private fun mode(simple: Boolean) {
        compose.runOnUiThread { SettingsStore.update(h.app) { it.copy(simpleMode = simple) } }
        compose.waitForIdle()
    }

    /**
     * The new project « Que veux-tu faire ? » makes of a separated song, opened on its Remix page as the app does
     * ([RemixBothWaysTest][com.pocketstudio.app.nav.RemixBothWaysTest] keeps the way from home to that project).
     */
    private fun separatedInANewProject(way: RemixWay) {
        val set = song()
        h.start(simple = true, build = { session.edit { RemixFromHome.projectFor(set, way) } })
        SeparationJob.requestOpen()
        compose.waitForIdle()
        h.awaitTag("remix_project", 30_000)
        curvesRead()
    }

    /**
     * The song's curves come from the native engine, which no JVM test has: given here as [RhythmViewModel] keeps them
     * once read. Given once, before the switches: what a switch would lose is not put back.
     */
    private fun curvesRead() {
        val vm = h.vm
        val kept = RhythmViewModel::class.java.getDeclaredField("_stemOverview").apply { isAccessible = true }
        @Suppress("UNCHECKED_CAST")
        (kept.get(vm) as MutableStateFlow<StemOverview?>).value = StemOverview(List(4) { FloatArray(64) { 0.3f } }, 96_000)
        compose.waitForIdle()
    }

    private fun switchesThenTheBoard() {
        repeat(3) { mode(false); mode(true) }
        assertTrue(SettingsStore.state.value.simpleMode)
        h.awaitTag("remix_open_board", 30_000)
        compose.onNodeWithTag("remix_open_board").performScrollTo().assertIsDisplayed()
        tap("remix_open_board")
        compose.onNodeWithTag("board").assertIsDisplayed()
        assertEquals(4, (0 until 4).count { compose.onAllNodes(hasTestTag("board_track_$it"), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() })
    }

    @Test
    fun simpleProSimpleStillShowsTheStems() {
        separatedInANewProject(RemixWay.Source)
        switchesThenTheBoard()
    }

    @Test
    fun aSongBuiltInANewProjectStillShowsTheStems() {
        separatedInANewProject(RemixWay.Build)
        switchesThenTheBoard()
    }

    private companion object {
        const val SET = "rep-planche-stems"
    }
}
