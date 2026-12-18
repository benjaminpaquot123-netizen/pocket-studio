package com.pocketstudio.app.tuto

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.ScrollState
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 11, SWIPE: a vertical swipe on the folded panel (on its line, its progress or its edge) does not scroll the page
 * behind it, whether the panel lies over the page or inside its scrolling column.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
class T11SwipeFoldedPanelTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() { TutoHints.reset() }

    private val chapters = TutoCourse.of("techno")!!.chaptersFor(TutoLevel.Facile)
    private val folded = TutoUi(TutoProgress("techno", TutoLevel.Facile, current = chapters[1].steps[1].id), chapters, 1, 1, open = false)

    private fun swipeAll(page: ScrollState) {
        val panel = compose.onNode(hasTestTag("tuto_panel"), useUnmergedTree = true)
        val start = page.value
        panel.performTouchInput { swipeUp(startY = bottom - 2f, endY = top + 2f) }
        compose.waitForIdle()
        assertEquals("swipe up on the folded panel scrolled the page", start, page.value)
        panel.performTouchInput { swipeDown(startY = top + 2f, endY = bottom - 2f) }
        compose.waitForIdle()
        assertEquals("swipe down on the folded panel scrolled the page", start, page.value)
    }

    @Test
    fun overThePage() {
        lateinit var page: ScrollState
        compose.setContent {
            page = rememberScrollState(400)
            PocketStudioTheme {
                Box(Modifier.fillMaxSize()) {
                    Column(Modifier.fillMaxSize().verticalScroll(page)) { repeat(80) { Text("ligne $it", Modifier.height(40.dp)) } }
                    TutoPanel(folded, canShow = true, actions = TutoActions(), reducedMotion = true, modifier = Modifier.align(Alignment.BottomCenter))
                }
            }
        }
        compose.waitForIdle()
        swipeAll(page)
    }

    @Test
    fun insideThePage() {
        lateinit var page: ScrollState
        compose.setContent {
            page = rememberScrollState(400)
            PocketStudioTheme {
                Column(Modifier.fillMaxSize().verticalScroll(page)) {
                    repeat(20) { Text("ligne $it", Modifier.height(40.dp)) }
                    TutoPanel(folded, canShow = true, actions = TutoActions(), reducedMotion = true)
                    repeat(40) { Text("ligne $it", Modifier.height(40.dp)) }
                }
            }
        }
        compose.waitForIdle()
        swipeAll(page)
    }
}
