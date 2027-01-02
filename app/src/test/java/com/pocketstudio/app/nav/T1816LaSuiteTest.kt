package com.pocketstudio.app.nav

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/** T18-16, V1-066: once the page is at its end, « ↓ La suite » brings the card's rest up. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp")
class T1816LaSuiteTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    private val shell = Tour6Shell(compose)

    @After
    fun back() = h.finish()

    private fun song(id: String): Project {
        val style = StarterWizard.style(id)!!
        return StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() })
    }

    private fun await(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 60_000
        while (!ok()) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
            compose.waitForIdle()
            check(System.currentTimeMillis() < end) { "$what: not in time" }
            Thread.sleep(5)
        }
        compose.waitForIdle()
    }

    private fun shown(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    private fun tap(tag: String) {
        val node = compose.onNodeWithTag(tag)
        if (!node.isDisplayed()) runCatching { node.performScrollTo() }
        node.performClick()
        compose.waitForIdle()
    }

    private fun scrolls(inPanel: Boolean) = shell.nodes().filter {
        it.config.getOrNull(SemanticsProperties.VerticalScrollAxisRange) != null && Tour6Shell.within(it, setOf("guide_panel")) == inPanel
    }

    private fun at(node: SemanticsNode) = node.config[SemanticsProperties.VerticalScrollAxisRange].let { it.value() to it.maxValue() }

    private fun card() = scrolls(true).maxByOrNull { it.boundsInRoot.height }?.let(::at)

    /** The page the open panel cuts, as the app reads it. */
    private fun page() = shell.bounds("guide_panel")!!.let { panel ->
        scrolls(false).filter { it.boundsInRoot.top < panel.top && it.boundsInRoot.height > 0f && it.boundsInRoot.bottom >= panel.top - 2f }
            .maxByOrNull { it.boundsInRoot.width * it.boundsInRoot.height }?.let(::at)
    }

    private fun theCardComesUp(simple: Boolean, scale: Float) {
        h.start(simple = simple, scale = scale)
        h.awaitGuide()
        await("the song read") { !h.vm.guide.ui.value.loading }
        shell.tap("guide_bar")
        assertTrue(shell.reached(3_000) { shell.has("guide_panel") })
        shell.idle(600)
        var pageTouches = 0
        while (page()?.let { it.first < it.second - 1f } == true && pageTouches < 30) { shell.tap("guide_more_below"); shell.idle(600); pageTouches++ }
        val before = card()!!
        assertTrue("this card is whole: the case proves nothing", before.first < before.second - 1f)
        assertTrue("the card goes on below and nothing says so", shell.has("guide_more_below"))
        shell.tap("guide_more_below")
        shell.idle(600)
        assertTrue("the page at its end, « ↓ La suite » left the card at ${before.first}", card()!!.first > before.first + 1f)
    }

    @Test
    fun inSimpleTheCardComesUpOnceThePageIsAtItsEnd() = theCardComesUp(simple = true, scale = 1f)

    @Test
    fun inProWithBigTextTheCardComesUpOnceThePageIsAtItsEnd() = theCardComesUp(simple = false, scale = 1.3f)
}
