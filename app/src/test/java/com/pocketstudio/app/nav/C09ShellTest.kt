package com.pocketstudio.app.nav

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.app.session.PartIntent
import com.pocketstudio.model.SongPart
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
 * Lot C09 (shell): « Fait : … · Annuler » and the Morceau's « Écouter seul ».
 * CMA-29 (« Nouveau son : … » over the keys and « Mes fichiers ») and SEA-04 (over the blocks and the page's bottom):
 * the line lies over the top bar, never over the page. SEA-40 (garde): the drums' « Écouter seul » is in reach and
 * answers a real touch.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class C09ShellTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @After
    fun done() = h.finish()

    private fun start() {
        h.start(simple = true)
        h.awaitGuide()
    }

    /** A « Fait : … » said by the app (the Guide's « Passer »), as after a new sound. */
    private fun doneLine() {
        val card = h.vm.guide.ui.value.next ?: h.vm.guide.ui.value.cards.values.first { !it.status.settled }
        h.vm.guide.skip(card.id)
        assertTrue("« Fait : … » shows", shell.reached(5_000) { shell.has("done_bar") })
        shell.idle(300)
    }

    private fun overTheTopBarOnly(where: String) {
        val line = shell.bounds("done_bar")
        val bar = shell.bounds("top_bar")
        assertNotNull("$where: no « Fait : … »", line)
        assertNotNull("$where: no top bar", bar)
        assertTrue("$where: « Fait : … » at $line goes down over the page (top bar ends at ${bar!!.bottom})", line!!.bottom <= bar.bottom + 1f)
        assertTrue("$where: « Fait : … » at $line goes up past the top bar at $bar", line.top >= bar.top - 1f)
        listOf("thumb_bar", "guide_bar").forEach { tag ->
            val other = shell.bounds(tag)
            assertTrue("$where: « Fait : … » at $line over $tag at $other", other == null || !other.overlaps(line))
        }
    }

    @Test
    fun theDoneLineLiesOverTheTopBarNotThePage() {
        start()
        doneLine()
        overTheTopBarOnly("Rythme")
        // CMA-29: on the keys' page.
        shell.tap("tab_simple_Clavier")
        assertTrue(shell.reached(3_000) { !shell.has("done_bar") })
        doneLine()
        overTheTopBarOnly("Clavier")
    }

    @Test
    fun aTouchOnTheLineLetsItGoAndOpensNothingUnderIt() {
        start()
        doneLine()
        val roots = compose.onAllNodes(isRoot()).fetchSemanticsNodes().size
        compose.onNodeWithTag("done_text", useUnmergedTree = true).performTouchInput { click() }
        shell.idle(300)
        assertNull("« Fait : … » still there after a touch on it", h.vm.done.value)
        assertEquals("a touch on the line opened something under it", roots, compose.onAllNodes(isRoot()).fetchSemanticsNodes().size)
        assertTrue("a touch on the line reached ▶ under it", !h.vm.transport.value.playing)
    }

    /** SEA-40 (garde): Morceau, « Mes pistes »: the drums' « Écouter seul » whole on screen, a real touch plays them alone. */
    @Test
    fun theDrumsAloneButtonIsInReachAndAnswers() {
        start()
        shell.tap("tab_simple_Morceau")
        val tag = "simple_alone_${SongPart.DRUMS}"
        assertTrue("no « Écouter seul » for the drums", shell.reached(5_000) { shell.has(tag) })
        val node = compose.onNodeWithTag(tag)
        if (!node.isDisplayed()) node.performScrollTo()
        shell.idle(300)
        val button = shell.bounds(tag)!!
        listOf("thumb_bar", "guide_bar", "done_bar", "top_bar").forEach { other ->
            val b = shell.bounds(other)
            assertTrue("« Écouter seul » at $button under $other at $b", b == null || !b.overlaps(button))
        }
        node.performTouchInput { click() }
        shell.idle(300)
        assertEquals(setOf(0), h.vm.alone.value?.target?.channels)
        assertTrue(h.vm.transport.value.playing)
        node.performTouchInput { click() }
        shell.idle(300)
        assertNull(h.vm.alone.value)
    }
}

/**
 * Lot CŒUR-R3: on a tablet the top bar holds ↶ ↷ (no thumb bar): « Fait : … » over the bar leaves them in reach,
 * so a real touch on ↶ undoes (CI 1082: the card took the robot's ↶ and only let itself go).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w800dp-h1280dp-hdpi")
class C09ShellTabletTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @After
    fun done() = h.finish()

    @Test
    fun theTopBarUndoStaysInReachUnderTheDoneLine() {
        h.start()
        val parts = h.vm.project.value.song.size
        assertTrue("the song has no part to change", parts >= 1)
        compose.runOnIdle { h.vm.partIntent(0, PartIntent.Fill) }
        assertTrue("« Fait : … » shows", shell.reached(5_000) { shell.has("done_bar") })
        shell.idle(300)
        val line = shell.bounds("done_bar")!!
        println("CR3 line=$line bar=${shell.bounds("top_bar")} " + listOf("top_projects", "top_undo", "top_redo", "top_record", "top_song", "top_more", "top_share").joinToString { "$it=${shell.bounds(it)}" })
        listOf("top_undo", "top_redo").forEach { tag ->
            val b = shell.bounds(tag)
            assertNotNull("no $tag on the tablet's top bar", b)
            assertTrue("« Fait : … » at $line over $tag at $b", !b!!.overlaps(line))
        }
        // A real touch on ↶ undoes the change said by the line.
        val before = h.vm.project.value
        compose.onNodeWithTag("top_undo").performTouchInput { click() }
        shell.idle(300)
        assertTrue("a touch on ↶ under « Fait : … » undid nothing", h.vm.project.value != before)
    }
}
