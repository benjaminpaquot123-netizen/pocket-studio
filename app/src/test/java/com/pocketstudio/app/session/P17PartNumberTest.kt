package com.pocketstudio.app.session

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.ui.timelineRows
import com.pocketstudio.model.*
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot P-17, S-n7-3: « TalkBack dit le même numéro de partie sur la ligne du temps que sur sa feuille. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class P17PartNumberTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    /** Four scenes, the unnamed fourth laid first: its sheet says « Partie 4 »; then it twice more. */
    private fun project(vararg scenes: Int) = Project(drums = DrumPattern(steps = 16).toggle(0, 0)).copySceneTo(1).copySceneTo(2).copySceneTo(3)
        .copy(song = scenes.map { SongPart(it, 2) }).sanitized()

    private fun actions(p: Project, tag: String): List<CustomAccessibilityAction> {
        compose.setContent { PocketStudioTheme { TimelineScreen(TimelineUi(p, timelineRows(p)), TimelineActions(playPart = { played += it }), barDp = 40.dp) } }
        return compose.onNodeWithTag(tag).fetchSemanticsNode().config[SemanticsActions.CustomActions]
    }

    private val played = ArrayList<Int>()

    @Test
    fun theRulerSaysTheSheetsNumber() {
        val p = project(3, 0)
        assertEquals(4, partSheetUi(p, 0)?.number)
        val actions = actions(p, "timeline_ruler")
        assertEquals(listOf("Jouer depuis la partie 4", "Jouer depuis la partie 1"), actions.map { it.label })
        actions[1].action()
        assertEquals(listOf(1), played)
    }

    @Test
    fun theTracksSayTheSheetsNumberToo() {
        val labels = actions(project(3, 0), "timeline_grid").map { it.label }
        assertTrue("$labels", labels.any { it.endsWith(", partie 4 : ouvrir") } && labels.none { "partie 2 " in it })
    }

    /** The same unnamed part laid twice bears one number: its places tell them apart. */
    @Test
    fun aPartLaidTwiceIsNotSaidTwiceTheSame() {
        val labels = actions(project(3, 0, 3), "timeline_ruler").map { it.label }
        assertEquals("$labels", 3, labels.distinct().size)
        assertTrue("$labels", labels[0].endsWith("Place 1 sur 3 du morceau") && labels[1] == "Jouer depuis la partie 1")
    }
}
