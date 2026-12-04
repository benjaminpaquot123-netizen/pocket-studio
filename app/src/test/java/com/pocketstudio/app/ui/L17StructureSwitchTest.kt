package com.pocketstudio.app.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.app.session.TimelineActions
import com.pocketstudio.app.session.TimelineRow
import com.pocketstudio.app.session.TimelineScreen
import com.pocketstudio.app.session.TimelineUi
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.copySceneTo
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * L17, LOT-ECRANS-RESTES-2: « À 200 %, le sélecteur « Ligne du temps / Parties » laisse voir les outils et le bouton ⛶. »
 * The switch keeps to about half the line, its two words whole; ⛶ stays on screen, whole.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class L17StructureSwitchTest {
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
        compose.onRoot().captureRoboImage("screenshots/l17/$shot.png")
    }

    private fun node(tag: String) = compose.onNode(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNode()

    private fun problems(): List<String> {
        val width = compose.onRoot().fetchSemanticsNode().size.width
        val out = ArrayList<String>()
        val expand = node("timeline_expand")
        val e = expand.boundsInRoot
        if (e.right > width + 0.5f || e.width < expand.size.width - 1f) out += "⛶ not whole on screen ($e, screen $width)"
        val switchWidth = node("structure_parts").boundsInRoot.right - node("structure_timeline").boundsInRoot.left
        if (switchWidth > 0.6f * width) out += "the switch takes $switchWidth of $width"
        for (tag in listOf("structure_timeline", "structure_parts")) {
            val n = node(tag)
            if (n.boundsInRoot.width < n.size.width - 1f) out += "$tag cut (${n.boundsInRoot.width} of ${n.size.width})"
        }
        return out
    }

    @Test
    @Config(qualifiers = "w360dp-h780dp-xxhdpi", fontScale = 2f)
    fun bigTextSwitchLeavesToolsAndExpandInView() {
        render("structure_switch_200")
        val p = problems()
        assertTrue(p.joinToString("\n"), p.isEmpty())
    }

    @Test
    @Config(qualifiers = "w360dp-h780dp-xxhdpi")
    fun phoneSwitchIsWholeToo() {
        render("structure_switch_100")
        val p = problems()
        assertTrue(p.joinToString("\n"), p.isEmpty())
    }
}
