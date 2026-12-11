package com.pocketstudio.app.rhythm

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.Tour6Shell
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot RYTHME-3, SONS-79: « Quand le bandeau « C'est fait : garder ce son / annuler » a servi, il part seul et ne
 * cache pas les cases. » The seat said it on the keys, then went to Rythme: the line stayed over the step cells.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class Rythme3Sons79Test {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @After
    fun done() = h.finish()

    @Test
    fun theDoneLineSaidOnTheKeysNeitherHidesTheCellsNorStays() {
        h.start(simple = true)
        h.awaitGuide()
        shell.tap("tab_simple_Clavier")
        shell.idle(300)
        val card = h.vm.guide.ui.value.next ?: h.vm.guide.ui.value.cards.values.first { !it.status.settled }
        h.vm.guide.skip(card.id)
        assertTrue("« C'est fait : … » shows", shell.reached(5_000) { shell.has("done_bar") })
        shell.tap("tab_simple_Rythme")
        shell.idle(300)
        val cells = shell.bounds("step_cells")
        assertNotNull("no step cells on Rythme", cells)
        val line = shell.bounds("done_bar")
        assertTrue("« C'est fait : … » at $line hides the cells at $cells", line == null || !line.overlaps(cells!!))
        assertTrue("« C'est fait : … » never goes on its own", shell.reached(20_000) { !shell.has("done_bar") })
    }
}
