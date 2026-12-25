package com.pocketstudio.app

import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.app.library.LibraryActions
import com.pocketstudio.app.library.LibraryScreen
import com.pocketstudio.app.library.LibraryUi
import com.pocketstudio.app.library.PacksUi
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.Tour6Shell
import com.pocketstudio.app.session.PartIntent
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * T18-01, V2-016: « Je touche « ▶ cette partie » juste après « Écris-moi une ligne » : la ligne joue, elle n'est pas
 * retirée. » and V1-030: « Je choisis un son : « Annuler » apparaît ailleurs qu'à la place où était « Fermer ». »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class T1801DoneBarPlaceTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @After
    fun done() {
        h.finish()
        I18n.lang = Lang.FR
    }

    /** « Fait : … » after an intention on the part, as after « Écris-moi une ligne ». */
    private fun line() {
        compose.runOnIdle { h.vm.partIntent(0, PartIntent.Fill) }
        assertTrue("« Fait : … » shows", shell.reached(5_000) { shell.has("done_bar") })
        shell.idle(100)
    }

    private fun touch(at: Offset) {
        compose.onAllNodes(isRoot()).onFirst().performTouchInput { click(at) }
        shell.idle(200)
    }

    @Test
    fun playTouchedWhereItWasPlaysAndUndoesNothing() {
        h.start(simple = true)
        h.awaitGuide()
        val play = shell.bounds("top_play")
        assertNotNull("no ▶ in the top bar", play)
        line()
        val written = h.vm.project.value
        // The whole ▶, not only its middle: a thumb lands at its edges too.
        val undo = shell.bounds("done_undo")!!
        assertTrue("« Annuler » at $undo over ▶ at $play", !undo.overlaps(play!!))
        touch(play.center)
        assertEquals("the line just written was taken off", written, h.vm.project.value.copy(loopPart = written.loopPart)) // ▶ « cette partie » sets the loop
        assertTrue("▶ did not play", h.vm.transport.value.playing)
    }

    @Test
    fun undoStillUndoesAndTheCardStillLetsItselfGo() {
        h.start(simple = true)
        h.awaitGuide()
        val before = h.vm.project.value.song
        line()
        val text = shell.bounds("done_text")!!
        touch(shell.bounds("done_undo")!!.center)
        assertNull(h.vm.done.value)
        assertEquals(before, h.vm.project.value.song)
        line()
        touch(Offset(text.left + 4f, text.center.y))
        assertNull("the card stays after a touch on it", h.vm.done.value)
        assertTrue(!h.vm.transport.value.playing)
    }
}

/** The library's « Fermer », where « Annuler » came under the finger (V1-030): both measured on the same phone. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class T1801CloseIsNotUndoTest {
    @get:Rule
    val compose = createComposeRule()

    private fun bounds(tag: String): Rect = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    @Test
    fun undoIsNotWhereCloseWas() {
        compose.setContent {
            PocketStudioTheme {
                LibraryScreen(LibraryUi(PacksUi(), target = "le pad 2 (Caisse)"), LibraryActions())
                com.pocketstudio.app.ui.DoneBar("Nouveau son : Caisse 12", undo = {}, dismiss = {}, overTopBar = true)
            }
        }
        compose.mainClock.autoAdvance = false
        val close = bounds("library_close")
        val undo = bounds("done_undo")
        // Whatever the row's height: they do not share the same width of the screen.
        assertTrue("« Annuler » at $undo where « Fermer » was at $close", undo.right <= close.left || undo.left >= close.right)
    }
}
