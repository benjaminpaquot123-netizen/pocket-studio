package com.pocketstudio.app.session

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.ui.StructureSwitch
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.copySceneTo
import com.pocketstudio.ui.PocketStudioTheme
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * ECRANS-RESTES E2 (BenStudio Test v16, « Boucl› » under the chevron): the timeline's tool line scrolls with the same
 * fading edge as the other bars, and no switch of it (Suivre, Boucle) shows its word half under that fade.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class EcransRestesTimelineToolsTest {
    @get:Rule
    val compose = createComposeRule()

    private fun render(shot: String) {
        val p = Project(drums = DrumPattern().toggle(0, 0)).sanitized().copySceneTo(1)
            .let { it.copy(song = listOf(SongPart(0, 1), SongPart(1, 1))).sanitized() }
        compose.setContent {
            PocketStudioTheme {
                TimelineScreen(
                    TimelineUi(p, rows = listOf(TimelineRow(SongPart.DRUMS, "Batterie", Color.Blue))), TimelineActions(), barDp = 40.dp,
                    embedded = true, lead = { StructureSwitch(parts = false) {} }, expand = {},
                )
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/ecrans-restes/$shot.png")
    }

    /** The pills' right edge stays clear of the 28 dp fade, or the pill is not there as a word at all. */
    private fun problems(): List<String> {
        val bar = compose.onNode(hasTestTag("timeline_tools_bar")).fetchSemanticsNode().boundsInRoot
        val expand = compose.onNode(hasTestTag("timeline_expand")).fetchSemanticsNode().boundsInRoot
        val fadeStart = expand.left - with(compose.density) { 28.dp.toPx() }
        val out = ArrayList<String>()
        for (tag in listOf("timeline_follow", "timeline_loop")) {
            val n = compose.onNode(hasTestTag(tag)).fetchSemanticsNode()
            val r = n.boundsInRoot
            val text = n.config.getOrElseNullable(androidx.compose.ui.semantics.SemanticsProperties.Text) { null }?.joinToString { it.text }
            if (text.isNullOrEmpty()) continue // an icon alone: nothing to read half
            if (r.right > fadeStart + 0.5f && r.left < expand.left) out += "$tag « $text » under the fade (${r.right} > $fadeStart, bar ${bar.right})"
        }
        return out
    }

    @Test
    @Config(qualifiers = "w360dp-h780dp-xxhdpi")
    fun phoneToolsAreNotHalfUnderTheFade() {
        render("timeline_tools_phone")
        val p = problems()
        assertTrue(p.joinToString("\n"), p.isEmpty())
    }

    @Test
    @Config(qualifiers = "w360dp-h780dp-xxhdpi", fontScale = 2f)
    fun bigTextToolsAreNotHalfUnderTheFade() {
        render("timeline_tools_200")
        val p = problems()
        assertTrue(p.joinToString("\n"), p.isEmpty())
    }

    @Test
    @Config(qualifiers = "w800dp-h1280dp-xhdpi")
    fun aWideScreenKeepsTheWords() {
        render("timeline_tools_tablet")
        for (tag in listOf("timeline_follow", "timeline_loop")) {
            val n = compose.onNode(hasTestTag(tag)).fetchSemanticsNode()
            val text = n.config.getOrElseNullable(androidx.compose.ui.semantics.SemanticsProperties.Text) { null }?.joinToString { it.text }
            assertTrue("$tag lost its word on a wide screen", !text.isNullOrEmpty())
        }
    }
}
