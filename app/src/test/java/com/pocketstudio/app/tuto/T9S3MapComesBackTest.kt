package com.pocketstudio.app.tuto

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 9, series 3, T34 redo: the map of parts is whole or not there, and only while the room is really too small. A first
 * try remembered « too small » for good and the map was gone on every step, even on a tablet. Acceptance: « La carte des
 * parties est entière ou absente, et elle revient dès qu'il y a la place. » The same panel, its room small then large:
 * whole or absent first, there and whole after.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp", fontScale = 2f)
class T9S3MapComesBackTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() {
        I18n.lang = Lang.FR
        TutoHints.reset()
    }

    private fun nodes(tag: String) = compose.onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes()

    /** The map shown (null: not there), or a word on how it is cut. */
    private fun map(where: String): Pair<Boolean, String?> {
        val m = nodes("tuto_map").firstOrNull()?.takeIf { it.boundsInRoot.height > 0f } ?: return false to null
        val panel = nodes("tuto_panel").firstOrNull()?.boundsInRoot ?: return true to "$where: no panel"
        val b = m.boundsInRoot
        if (b.height < m.size.height - 1f) return true to "$where: the map ${b.height.toInt()} of ${m.size.height} px seen"
        if (b.top < panel.top - 1f || b.bottom > panel.bottom + 1f) return true to "$where: the map out of the panel ($b, panel $panel)"
        // The names of the colours, its last line, when the map shows them (it leaves them out first, never cut).
        val names = nodes("tuto_map_names").firstOrNull()?.takeIf { it.layoutInfo.isPlaced } ?: return true to null
        val nb = names.boundsInRoot
        if (nb.bottom > b.bottom + 1f || nb.height < names.size.height - 1f) return true to "$where: the map's last line cut ($nb in $b)"
        return true to null
    }

    @Test
    fun theMapIsWholeOrAbsentAndComesBackWithRoom() {
        var room by mutableStateOf(300)
        I18n.lang = Lang.ES
        val style = "techno"
        val chapters = TutoCourse.of(style)!!.chaptersFor(TutoLevel.Facile)
        val c = chapters.indexOfFirst { it.map }
        val step = chapters[c].steps[0]
        val shown = TutoUi(TutoProgress(style, TutoLevel.Facile, current = step.id), chapters, c, 0, open = true)
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.fillMaxWidth().height(room.dp), contentAlignment = Alignment.BottomCenter) {
                    TutoPanel(shown, canShow = true, actions = TutoActions(), map = tutoMap(style), reducedMotion = true)
                }
            }
        }
        compose.waitForIdle()
        val bad = ArrayList<String>()
        map("small room (300 dp)").second?.let { bad += it }
        room = 2400
        compose.waitForIdle()
        val (there, cut) = map("large room (2400 dp)")
        if (!there) bad += "large room (2400 dp): the map did not come back"
        cut?.let { bad += it }
        room = 300
        compose.waitForIdle()
        map("small room again").second?.let { bad += it }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }
}
