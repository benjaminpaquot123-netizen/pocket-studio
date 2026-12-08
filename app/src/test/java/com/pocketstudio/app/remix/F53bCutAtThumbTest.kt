package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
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
 * F53-B, SONS-60 (tour 6, a Spanish seat): « Après la séparation, je vois et touche « Couper ce que je veux »
 * au pouce, sans bouton flottant par-dessus. » Right after a song is separated, its « Découper ce que je veux »
 * shows whole without scrolling and the thumb row's « Choisir une chanson » sits under it, never on top of it
 * (kept: no floating button any more). Not here: the button is still in the screen's top half (212 dp of 780);
 * moving it to the thumb row is RemixScreen.kt's (RemixThumbRow), outside lot F53-B (docs/lots/F53-B.md).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class F53bCutAtThumbTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun french() { I18n.lang = Lang.FR }

    private fun check(lang: Lang) {
        I18n.lang = lang
        val song = StemSet(java.io.File("/tmp/stems/f53b"), "Boys", 200.0, 1L, SongInfo(bpm = 120.0))
        var cuts = 0
        compose.setContent {
            PocketStudioTheme {
                RemixScreen(RemixUi(true, SeparationState.Done(song), listOf(song)), RemixActions(cutSong = { cuts++ }))
            }
        }
        compose.waitForIdle()
        val root = compose.onRoot().getBoundsInRoot()
        val cut = compose.onNodeWithTag("cut_song_${song.id}").assertIsDisplayed().getBoundsInRoot()
        assertTrue("$lang: the button whole on screen (${cut.top}..${cut.bottom} of ${root.bottom})", cut.top >= root.top && cut.bottom <= root.bottom)
        val thumb = compose.onNodeWithTag("remix_thumb").getBoundsInRoot()
        assertTrue("$lang: « Choisir une chanson » under the button, not on it (${thumb.top} vs ${cut.bottom})", thumb.top >= cut.bottom)
        compose.onNodeWithTag("cut_song_${song.id}").performClick()
        assertEquals(1, cuts)
    }

    @Test
    fun cutIsAtTheThumbInFrench() = check(Lang.FR)

    @Test
    fun cutIsAtTheThumbInSpanish() = check(Lang.ES)
}
