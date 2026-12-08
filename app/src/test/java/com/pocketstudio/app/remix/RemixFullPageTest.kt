package com.pocketstudio.app.remix

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * REMIX-R, CMA-17 (tour 6, seat E c #12, pt-BR phone at 200 %): « Sur Remix, la page utilise tout l'écran, sans fenêtre
 * de 4 lignes à faire défiler. » The thumb row stayed fixed under a page the app's bars had already made short: at
 * twice the text its two buttons took half of it, the songs scrolled in a window of a few lines. On a short page the
 * thumb row's buttons now scroll with the page, at its end, and the page's scroll takes the whole page.
 */
@RunWith(RobolectricTestRunner::class)
@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp", fontScale = 2f)
class RemixFullPageTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun french() { I18n.lang = Lang.FR }

    @Test
    fun aShortRemixPageScrollsWholeAtTwiceTheText() {
        I18n.lang = Lang.PT_BR
        val song = StemSet(java.io.File("/tmp/stems/cma17"), "Ma chanson préférée", 200.0, 1L, SongInfo(bpm = 120.0))
        var cuts = 0
        compose.setContent {
            PocketStudioTheme {
                // The app's top bar and tabs above, its bottom bar under: the Remix page is what is left of the phone.
                Box(Modifier.fillMaxWidth().height(400.dp).testTag("page")) {
                    RemixScreen(RemixUi(true, SeparationState.Done(song), listOf(song)), RemixActions(cutSong = { cuts++ }))
                }
            }
        }
        compose.waitForIdle()
        val page = compose.onNodeWithTag("page").getBoundsInRoot()
        val scroller = compose.onNodeWithTag("remix_page").fetchSemanticsNode()
        assertTrue("the page scrolls", scroller.config.getOrNull(SemanticsProperties.VerticalScrollAxisRange) != null)
        val window = scroller.boundsInRoot.height / scroller.layoutInfo.density.density
        val pageHeight = (page.bottom - page.top).value
        assertTrue("the Remix scrolls in ${window} dp of a $pageHeight dp page", window >= pageHeight - 1f)
        compose.onNodeWithTag("cut_song_${song.id}").performScrollTo().performClick()
        assertEquals(1, cuts)
        compose.onNodeWithTag("remix_pick_thumb").performScrollTo()
        // Looked at by hand (not compared): the page scrolled to its end, the thumb row's buttons whole.
        compose.onNodeWithTag("page").captureRoboImage(
            "build/remix-r/cma17_short_page_end.png",
            roborazziOptions = com.github.takahirom.roborazzi.RoborazziOptions(taskType = com.github.takahirom.roborazzi.RoborazziTaskType.Record),
        )
    }
}
