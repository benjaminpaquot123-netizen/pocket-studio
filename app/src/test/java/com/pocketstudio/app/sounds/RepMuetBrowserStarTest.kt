package com.pocketstudio.app.sounds

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.library.SoundMarksUi
import com.pocketstudio.app.library.keyOf
import com.pocketstudio.app.nav.Tour6Shell
import com.pocketstudio.model.SoundCategories
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.model.SoundMarks
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** REP-MUET-FAVORIS, V1-168: « J'ôte un favori : un message le dit et propose « Annuler ». », in the ready-made sounds of a track. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
class RepMuetBrowserStarTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private var favorites by mutableStateOf(emptyList<String>())
    private val leads = SoundLibrary.SYNTH.filter { it.category == SoundCategories.SYNTH.first() }

    @Before
    fun french() {
        I18n.lang = Lang.FR
    }

    /** The browser in a page that scrolls, as on the track's screens: things above it and under it. */
    private fun show() = compose.setContent {
        PocketStudioTheme {
            CompositionLocalProvider(LocalPresetStars provides SoundMarksUi(favorites = favorites, toggle = { favorites = SoundMarks.toggled(favorites, keyOf(it)!!) })) {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Spacer(Modifier.height(300.dp))
                    SoundBrowser(SoundBrowserUi(SoundCategories.SYNTH, SoundLibrary.SYNTH, emptyList(), current = null, tag = TAG))
                    Spacer(Modifier.height(300.dp))
                }
            }
        }
    }

    private fun star(n: Int) {
        compose.onNodeWithTag("${TAG}_sound_fav_$n", useUnmergedTree = true).performScrollTo().performClick()
        compose.waitForIdle()
    }

    private fun said() = compose.onAllNodesWithTag("${TAG}_unstarred").fetchSemanticsNodes()

    @Test
    fun aStarTakenOffIsSaidAndCanBeGivenBack() {
        favorites = leads.take(3).map { keyOf(presetMark(it))!! }
        val before = favorites
        show()
        star(1)
        assertEquals("control: taken off", 2, favorites.size)
        assertEquals("the message", 1, said().size)
        val text = Tour6Shell(compose).textOf("${TAG}_unstarred")
        assertTrue(text, tr("« %s » retiré des favoris.", leads[1].name) in text)
        val page = compose.onNode(isRoot()).fetchSemanticsNode().boundsInRoot
        val at = said().single().boundsInRoot
        assertTrue("whole on the screen, in its lower half: $at in $page", at.top > page.center.y && at.bottom <= page.bottom && at.height > 40)
        compose.onNodeWithTag("${TAG}_unstarred_undo").performClick()
        compose.waitForIdle()
        assertEquals("given back", before.toSet(), favorites.toSet())
        assertEquals("the message goes", 0, said().size)
    }

    /** A star given says nothing; the same star given back by hand takes the message away; else it goes by itself. */
    @Test
    fun onlyAStarTakenOffIsSaidAndNotForLong() {
        compose.mainClock.autoAdvance = true
        show()
        star(0)
        assertEquals("a star given says nothing", 0, said().size)
        star(0)
        assertEquals("taken off", 1, said().size)
        star(0)
        assertEquals("given back by hand", 0, said().size)
        star(0)
        assertEquals("taken off again", 1, said().size)
        compose.mainClock.advanceTimeBy(30_000)
        compose.waitForIdle()
        assertEquals("gone by itself", 0, said().size)
        assertEquals("still taken off", emptyList<String>(), favorites)
    }

    private companion object {
        const val TAG = "synth_sounds"
    }
}
