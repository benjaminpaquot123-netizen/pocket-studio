package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.clickable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.app.learn.SpotRegistry
import com.pocketstudio.app.learn.SpotRingOverlay
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.Project
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoTarget
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import org.robolectric.Shadows.shadowOf
import java.time.Duration
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot REP-TUTO-5, TUTOA-55: « Je le fais » opens the next screen at once, and TalkBack says what the ring shows. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class RepTuto5RingTest {
    @get:Rule
    val compose = createComposeRule()
    private val scope = MainScope()

    @After
    fun tidy() { scope.cancel(); I18n.lang = Lang.FR; TutoHints.reset() }

    /** What TalkBack is told by itself: the words of the polite regions on the screen. */
    private fun told(): List<String> = compose.onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite), useUnmergedTree = true)
        .fetchSemanticsNodes().flatMap { it.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty() }

    @Test
    fun theRingSaysWhatItShows() {
        val spots = SpotRegistry()
        spots.put("tab_mix", this, Rect(10f, 10f, 90f, 60f), "Mixeur")
        spots.put("mix_strip_3", this, Rect(10f, 100f, 90f, 160f), null)
        var ids by mutableStateOf(listOf("nowhere"))
        var touched = 0
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.fillMaxSize()) {
                    Box(Modifier.size(60.dp).testTag("under").clickable { touched++ })
                    SpotRingOverlay(spots, ids)
                }
            }
        }
        compose.waitForIdle()
        assertEquals("nothing lit, nothing said", emptyList<String>(), told())
        for (l in Lang.entries) {
            I18n.lang = l
            ids = listOf("nowhere"); compose.waitForIdle()
            ids = listOf("tab_mix"); compose.waitForIdle()
            assertTrue("${l.code}: ${told()}", told().singleOrNull()?.contains("Mixeur") == true)
            // A control with no name of its own: still told, never an empty ring nor its id.
            ids = listOf("mix_strip_3"); compose.waitForIdle()
            val said = told().singleOrNull().orEmpty()
            assertTrue("${l.code}: « $said »", said.isNotBlank() && "_" !in said)
        }
        // The controls the tutorial lights without a name in the registry: a synth knob, a strip.
        I18n.lang = Lang.FR
        spots.put("synth_knob_${com.pocketstudio.model.SynthPatch.CUTOFF}", this, Rect(10f, 100f, 90f, 160f), null)
        TutoHints.stripNamed = 3 to "Accords"
        ids = listOf("mix_strip_3"); compose.waitForIdle()
        assertEquals(listOf("Le tuto montre : Accords"), told())
        ids = listOf("synth_knob_${com.pocketstudio.model.SynthPatch.CUTOFF}"); compose.waitForIdle()
        assertEquals(listOf("Le tuto montre : Coupure"), told())
        // The control under the ring stays the finger's.
        compose.onNodeWithTag("under").performClick()
        assertEquals(1, touched)
    }

    /** An Arabic screen is laid out from the right: the words stay on the control, never off the screen. */
    @Test
    fun theWordsAreOnTheControlFromTheRightToo() {
        val spots = SpotRegistry()
        spots.put("tab_mix", this, Rect(200f, 100f, 280f, 160f), "Mixeur")
        compose.setContent {
            CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl) {
                PocketStudioTheme { SpotRingOverlay(spots, listOf("tab_mix")) }
            }
        }
        compose.waitForIdle()
        val at = compose.onNodeWithTag("tuto_spot_said").fetchSemanticsNode().positionInRoot
        assertEquals(androidx.compose.ui.geometry.Offset(200f, 100f), at)
    }

    private class Player : GuideListenPlayer {
        override fun play(pcm: com.pocketstudio.app.audio.Pcm, ended: () -> Unit): Boolean = true
        override fun stop() {}
        override fun heard(): Long = 0L
    }

    private class Store : TutoStore {
        private val kept = HashMap<String, com.pocketstudio.model.tuto.TutoProgress?>()
        override fun load(projectId: String) = kept[projectId]
        override fun save(projectId: String, progress: com.pocketstudio.model.tuto.TutoProgress?) { kept[projectId] = progress }
    }

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    /** Without letting one millisecond pass: the touch itself has the screen to open on its way. */
    @Test
    fun doItOpensTheScreenAtOnce() {
        val flow = MutableStateFlow<Project>(TutoTarget.of("techno")!!.song)
        val goes = ArrayList<TutoGo>()
        val c = TutoController(
            scope, "p1", flow, edit = { f -> flow.value = flow.value.f() }, store = Store(),
            render = { FloatArray(OfflineExport.SAMPLE_RATE * 2) { 0.1f } }, player = Player(), debounceMs = 10,
        )
        scope.launch { c.goes.collect { goes += it } }
        idle()
        c.start("techno", TutoLevel.Pro)
        idle()
        val chapters = c.ui.value!!.chapters
        val ch = chapters.indexOfFirst { chapter -> chapter.steps.any { it.id == "levels" } }
        c.goTo(ch, chapters[ch].steps.indexOfFirst { it.id == "levels" })
        idle()
        goes.clear()
        c.doIt()
        shadowOf(Looper.getMainLooper()).idle()
        assertTrue("no screen opened by the touch itself", goes.isNotEmpty())
        // The strip it lights is named for TalkBack.
        assertEquals(goes.last().strip, TutoHints.stripNamed?.first)
        assertTrue("the lit strip has no name", TutoHints.stripNamed?.second?.isNotBlank() == true)
        assertTrue("the panel still covers it", c.ui.value?.open == false)
    }
}
