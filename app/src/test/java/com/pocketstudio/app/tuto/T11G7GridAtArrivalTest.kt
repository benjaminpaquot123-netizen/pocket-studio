package com.pocketstudio.app.tuto

import com.pocketstudio.app.human.HumanTester
import com.pocketstudio.app.human.SeatOptions
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Tour 11, G7 (techno chap. 3; 200 %, 130 % in French and Japanese at Pro, 360 dp, foldable): « En arrivant sur l'étape,
 * je vois au moins une rangée de la grille. » The panel over the cells had been let open whole (« Déplier », the
 * squeezed panel's button), then the step was reached again from « Chapitres »: the whole panel stayed, no cell in sight.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class T11G7GridAtArrivalTest : HumanTester("t11-g7") {
    @get:Rule val tmp = TemporaryFolder()

    @Test
    fun aCellOfTheGridIsInSightOnArrival() {
        val o = SeatOptions.parse(mapOf("lang" to "fr", "device" to "phone360", "font" to "200", "mode" to "pro", "amenee" to "tuto:techno:3")).first
        begin(o)
        amenee("tuto:techno:3", File(tmp.root, "journal.txt"))
        val lines = screenLines()
        val cells = lines.count { it.startsWith("bouton") && "état « " in it && !it.contains("désactivé") }
        assertTrue("no cell of the grid in sight on arrival:\n" + lines.joinToString("\n"), cells > 0)
    }
}
