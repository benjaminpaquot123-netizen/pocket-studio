package com.pocketstudio.app.guide

import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import com.pocketstudio.model.guide.GuideStatus
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * L24, REV-183 (G5): « Changer un son » and « Enregistre une mélodie » had only « Voir le réglage » links, no main button.
 * Both cards, still to do, show the button their step names inside the step block (tour 7 D2 made it a full button).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class L24GuideMainButtonTest {
    @get:Rule
    val compose = createComposeRule()

    private fun card(id: String, title: String, options: List<GuideOptionUi>) = GuideCardUi(
        id = id, stage = -1, target = "song", kind = "decide", title = title, why = "Pour le faire tien.",
        options = options, elsewhere = emptyList(), lexicon = "", status = GuideStatus.TODO, alert = false, undoable = false,
    )

    private fun mainButton(c: GuideCardUi, first: String) {
        compose.setContent { PocketStudioTheme { GuideCard(c, null, GuidePanelActions()) } }
        compose.waitForIdle()
        val inBlock = compose.onAllNodesWithTag("guide_step_block", useUnmergedTree = true).fetchSemanticsNodes()
        assertEquals("${c.title}: one step block", 1, inBlock.size)
        fun all(n: androidx.compose.ui.semantics.SemanticsNode): List<androidx.compose.ui.semantics.SemanticsNode> = listOf(n) + n.children.flatMap { all(it) }
        val tags = all(inBlock[0]).mapNotNull { it.config.getOrElseNullable(androidx.compose.ui.semantics.SemanticsProperties.TestTag) { null } }
        assertTrue("${c.title}: its main button « guide_open_$first » stands in the step block, got $tags", "guide_open_$first" in tags)
    }

    @Test
    fun changeASoundHasAMainButton() = mainButton(
        card("start.sound", "Change un son", listOf(
            GuideOptionUi("melody", "Le son de la mélodie", "", null, "sounds.main", false),
            GuideOptionUi("kit", "Une autre batterie", "", null, "rhythm.kit", false),
        )), "melody",
    )

    @Test
    fun recordAMelodyHasAMainButton() = mainButton(
        card("start.melody", "Enregistre une mélodie", listOf(
            GuideOptionUi("keys", "Ouvrir le clavier", "", null, "record.melody", false),
            GuideOptionUi("notes", "Voir les notes", "", null, "notes.track", false),
        )), "keys",
    )
}
