package com.pocketstudio.app.remix

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.Remix
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.rules.TemporaryFolder
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Lot C18T-49 (V1-078): « Je touche « Mettre dans mon projet » : la page s'ouvre en haut de la chanson posée, titre
 * visible. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class C18t49HautDePageTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private fun set(i: Int) = StemSet(File(tmp.root, "s$i"), "Chanson $i", 60.0, 1L, SongInfo(bpm = 120.0))

    private fun putFromTheListsEnd() {
        val remix = mutableStateOf(Remix())
        val sets = List(8, ::set)
        compose.setContent {
            PocketStudioTheme {
                RemixScreen(RemixUi(true, SeparationState.Idle, sets, remix = remix.value), RemixActions(useSong = { remix.value = Remix(it.id, it.name, 120.0, 0.0) }))
            }
        }
        compose.onNodeWithTag("use_s7", useUnmergedTree = true).performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals("s7", remix.value.setId)
        compose.onNodeWithTag("remix_project", useUnmergedTree = true).assertIsDisplayed()
        val page = compose.onRoot().fetchSemanticsNode().boundsInRoot
        val card = compose.onNodeWithTag("remix_project", useUnmergedTree = true).fetchSemanticsNode()
        assertTrue("the song put is above the screen", card.positionInRoot.y >= page.top)
    }

    @Test
    fun theSongPutInTheProjectIsShownFromItsTitle() = putFromTheListsEnd()

    @Test
    @Config(qualifiers = "w1000dp-h600dp-land-xhdpi")
    fun theSongPutInTheProjectIsShownOnALyingTablet() = putFromTheListsEnd()
}
