package com.pocketstudio.app.nav

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.StarterWizard
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/** Lot REP-AIDE, REV-L1193: the Guide's « ↗ » lines say that they open the control's screen. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp")
class RepAideGuideOpensTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun back() = h.finish()

    private fun tap(tag: String) {
        val node = compose.onNodeWithTag(tag)
        runCatching { node.performScrollTo() }
        node.performClick()
        compose.waitForIdle()
    }

    @Test
    fun theGuidesOpenLineSaysWhereItLeads() {
        val style = StarterWizard.style("jump_up")!!
        val p = StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() })
        h.start(simple = false) { session.edit { p } }
        val end = System.currentTimeMillis() + 60_000
        while (h.vm.guide.ui.value.loading || h.vm.guide.ui.value.next == null) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
            compose.waitForIdle()
            check(System.currentTimeMillis() < end) { "first analysis: not in time" }
            Thread.sleep(5)
        }
        compose.waitForIdle()
        tap("guide_bar")
        tap("guide_stage_0")
        tap("guide_item_frame.style")
        assertEquals(1, compose.onAllNodesWithTag("guide_open_tempo").fetchSemanticsNodes().size)
        val config = compose.onNodeWithTag("guide_open_tempo").fetchSemanticsNode().config
        val said = config[SemanticsProperties.ContentDescription].joinToString()
        assertTrue("the line read aloud says it opens a screen: $said", said.startsWith("Ouvrir l'écran : "))
        assertEquals("Ouvrir l'écran du réglage", config[SemanticsActions.OnClick].label)
    }
}
