package com.pocketstudio.app.export

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot T18-06, V2-040: « Je change le nom au partage : je vois en entier la phrase et l'interrupteur qui renomment le morceau. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class T1806NomEntierTest {
    @get:Rule
    val compose = createComposeRule()

    private fun whole(tag: String): Boolean {
        val nodes = compose.onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes()
        return nodes.any { it.size.height > 0 && it.boundsInRoot.height >= it.size.height - 1f && it.boundsInRoot.width >= it.size.width - 1f }
    }

    /** What of the switch's line is cut, once a name is typed, in a page or a sheet [room] high. */
    private fun cutAfterTyping(room: Int, page: Boolean, simple: Boolean, renames: Boolean): List<String> {
        var name by mutableStateOf(initialShareName("Mon projet 3"))
        var on by mutableStateOf(renames)
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.fillMaxWidth().height(room.dp)) {
                    ShareSheetContent(
                        ShareSheetUi(
                            name = name, seconds = 180, parts = 1, checks = emptyList(), projectName = "Mon projet 3", renameProject = on,
                            loop = LoopPick.of(16, 8, 0), target = com.pocketstudio.app.mixer.TargetPick(com.pocketstudio.model.TargetChoice.AUTO),
                        ),
                        ShareSheetActions(setName = { name = it }, renameProject = { on = it }), page = page, simple = simple,
                    )
                }
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("share_name").performTextReplacement("Mon tube")
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("build/t1806/nom-$room-$page-$simple-$renames.png")
        assertEquals("Mon tube", name)
        return listOf("share_rename_project", "share_rename_label", if (renames) "share_renames" else "share_keeps_name").filterNot { whole(it) }
    }

    @Test fun theSwitchIsWholeOnAShortPage() = assertEquals(emptyList<String>(), cutAfterTyping(480, page = true, simple = true, renames = true))

    @Test fun theSwitchIsWholeOnAPhonesPage() = assertEquals(emptyList<String>(), cutAfterTyping(560, page = true, simple = false, renames = true))

    @Test fun theSwitchIsWholeInTheSheet() = assertEquals(emptyList<String>(), cutAfterTyping(520, page = false, simple = false, renames = false))

    @Test fun theSwitchStaysWholeOnceTouched() {
        assertEquals(emptyList<String>(), cutAfterTyping(640, page = true, simple = true, renames = true))
        compose.onNodeWithTag("share_rename_project").performClick()
        compose.waitForIdle()
        assertTrue(whole("share_rename_project") && whole("share_keeps_name"))
    }
}
