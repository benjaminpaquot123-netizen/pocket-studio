package com.pocketstudio.app.nav

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.performScrollTo
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot F08. LP-68: the Plus list kept the place where it was left, so on coming back the first entries were out of
 * sight and a touch meant for one fell on another (« Passer en mode … »). Each time Plus is opened, the list starts
 * at the top. LP-61: « Mes fichiers » (the exports) is among the first entries, seen without scrolling.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class F08PlusOpensAtTopTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @After
    fun back() = h.finish()

    private fun firstEntryAtTop(): Boolean {
        val b = shell.bounds("plus_projects") ?: return false
        val page = shell.bounds("plus") ?: return false
        return b.top >= page.top - 1f && b.top < page.top + 300f
    }

    private fun scrolledAwayAndBack(open: () -> Unit, away: String) {
        open()
        shell.idle(200)
        assertTrue("Plus opens at the top the first time", firstEntryAtTop())
        compose.onNodeWithTagScroll("tool_Recette")
        shell.idle(200)
        assertTrue("the list was scrolled down", !firstEntryAtTop())
        shell.tap(away)
        shell.idle(300)
        open()
        shell.idle(300)
        assertTrue("Plus opened again, still scrolled where it was left: the first entries are out of sight", firstEntryAtTop())
    }

    private fun androidx.compose.ui.test.junit4.AndroidComposeTestRule<*, *>.onNodeWithTagScroll(tag: String) {
        onNode(androidx.compose.ui.test.hasTestTag(tag), useUnmergedTree = true).performScrollTo()
        waitForIdle()
    }

    @Test
    fun proPlusStartsAtTheTop() {
        h.start(simple = false)
        scrolledAwayAndBack({ shell.tap("tab_Plus") }, "tab_Structure")
    }

    @Test
    fun filesSeenWithoutScrolling() {
        h.start(simple = false)
        shell.tap("tab_Plus")
        shell.idle(200)
        val f = shell.bounds("plus_files")
        assertTrue("« Mes fichiers » is on Plus", f != null)
        val win = compose.activity.window.decorView.height.toFloat()
        assertTrue("« Mes fichiers » seen without scrolling (bottom ${f!!.bottom} of $win)", f.bottom <= win * 0.6f)
    }
}
