package com.pocketstudio.app.human

import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.onAllNodesWithTag
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot C18T-53, V1-114 « Je touche « Y aller » : « + B · Intro » se voit en entier au-dessus du tuto. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class C18t53AddPartsTest : HumanTester("C18t53AddParts") {
    @get:Rule val tmp = TemporaryFolder()

    @Before
    fun notOnTheBench() = assumeTrue("not while the bench runs seats", System.getProperty("ps.human.dir").isNullOrBlank())

    private fun node(tag: String): SemanticsNode = checkNotNull(compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()) { "no $tag\n${screenLines().joinToString("\n")}" }

    private fun secondPartIsWhole(font: Int) {
        val (o, warnings) = SeatOptions.parse(mapOf("lang" to "fr", "device" to "phone360", "font" to "$font", "mode" to "simple"))
        assertEquals("the seat's options", emptyList<String>(), warnings)
        begin(o)
        amenee("tuto:detroit:9", tmp.newFile("amenee.txt"))
        val at = reachTag("tuto_do")
        assertNotNull("nothing to touch: tuto_do", at)
        act("touche ${at!!.first} ${at.second}")
        act("attends 2")
        val add = node("add_part_1")
        val panel = node("tuto_panel").boundsInWindow
        val seen = add.boundsInWindow
        val overPanel = minOf(seen.bottom, panel.top) - seen.top
        assertEquals("« + B · Intro » at $font %: $seen of ${add.size}, the panel at $panel", add.size.height, overPanel.toInt())
    }

    @Test
    fun theSecondPartIsWholeOverThePanelAt100() = secondPartIsWhole(100)

    @Test
    fun theSecondPartIsWholeOverThePanelAt130() = secondPartIsWhole(130)

    @Test
    fun theSecondPartIsWholeOverThePanelAt200() = secondPartIsWhole(200)
}
