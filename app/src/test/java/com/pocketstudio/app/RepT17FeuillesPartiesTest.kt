package com.pocketstudio.app

import com.pocketstudio.app.ui.sceneInfo
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.copySceneTo
import com.pocketstudio.model.switchScene
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** T17-132, the other ways a copy is made: into a part placed before its origin, and a copy of a copy. */
class RepT17FeuillesPartiesTest {
    private val song = StarterWizard.style("pop")!!.let { s -> StarterWizard.build(s, s.lines.associate { it.role to null as PadSample? }) }
    private val free = song.allScenes.size

    private fun Project.says(part: Int, copied: Pair<Int, Int>) = sceneInfo(switchScene(part), copied)
    private fun copyOf(part: Int, from: Int) = "Partie ${Scene.NAMES[part]} : copie de la partie ${Scene.NAMES[from]}"

    @Test
    fun aCopyPutBeforeItsOriginIsTheOneThatSaysSo() {
        // The two parts hold the same music; the app remembers that the first was made from the last.
        val p = song.copySceneTo(free)
        assertTrue(p.says(0, copied = 0 to free).startsWith(copyOf(0, free)))
        assertEquals("T17-132 : la partie d'origine, placée après, se dit copie", "", p.says(free, copied = 0 to free))
    }

    @Test
    fun aCopyOfACopyStillSaysSo() {
        val p = song.copySceneTo(free).switchScene(free).copySceneTo(free + 1)
        assertTrue(p.says(free + 1, copied = free + 1 to free).startsWith(copyOf(free + 1, free)))
        assertTrue(p.says(free, copied = free + 1 to free).startsWith(copyOf(free, 0)))
        assertEquals("T17-132 : la toute première se dit copie", "", p.says(0, copied = free + 1 to free))
    }
}
