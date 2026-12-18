package com.pocketstudio.app.session

import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.renameScene
import com.pocketstudio.model.sceneTitle
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot L28, acidcore gêne 8: « Énergie 4 » made « D · Drop 1 + » in silence. Acceptance: « Quand Énergie crée une
 * variante, le message me dit qu'elle est créée et où la trouver. »
 */
class L28EnergyNamesItsVariantTest {
    @Test
    fun energyFourSaysWhichVariantItMade() {
        val p = Project().let { it.copy(drums = it.drums.toggle(0, 0).toggle(1, 4)) }.sanitized().renameScene(0, "Drop 1").let { it.copy(song = listOf(SongPart(0, 2))) }
        val after = PartIntent.Energy(4).applyTo(p, 0)
        val made = after.allScenes.indices.firstOrNull { i ->
            after.allScenes[i].label.endsWith(Scene.ENERGY_SUFFIX) && p.allScenes.getOrNull(i)?.label != after.allScenes[i].label
        }
        assertNotNull("energy 4 makes a « + » variant here", made)
        val ui = partSheetUi(p, 0)!!
        val said = PartIntent.Energy(4).saidIn(p, 0, ui).orEmpty()
        val name = after.sceneTitle(made!!)
        assertTrue("the sheet names the variant « $name »: $said", said.contains(name))
    }
}
