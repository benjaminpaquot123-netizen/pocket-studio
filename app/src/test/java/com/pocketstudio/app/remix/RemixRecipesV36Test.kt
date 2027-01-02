package com.pocketstudio.app.remix

import com.pocketstudio.bentest.RecetteRobot
import com.pocketstudio.bentest.ScenariosRemix
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot REMIX-BANC-V36 (report v36, Remix lines): the robot's Remix recipes judged the phone it played on, not the app.
 * CMA-16 read the thumb row « à l'écran » while it sat below the fold (red on a page where it was there); the
 * recipes that need a separated song (« remix_cut_thumb » ×8, DIALOG-54's « remix_project ») were non-conclusive or
 * red on a phone without one, instead of a grey light saying why; and they acted while the launch page was still up.
 */
@com.pocketstudio.app.GardeTransverse
class RemixRecipesV36Test {
    private val remix = RecetteRobot.RECETTES.filter { (id, r) -> id.startsWith("CMA-") || id.startsWith("DIALOG-") }
        .filterValues { "sons_Remix" in it }
    private val all = remix.values + ScenariosRemix.LISTE.map { it.geste.orEmpty().removePrefix(ScenariosRemix.PREFIXE) }

    private fun ops(r: String) = r.split(';').filter { it.isNotBlank() }

    @Test
    fun cma16ReadsTheThumbRowWhereverItSits() {
        val r = RecetteRobot.RECETTES.getValue("CMA-16")
        assertFalse("CMA-16 reads the thumbs on screen only: $r", ops(r).any { it.startsWith("vuexp=") && "thumb" in it })
        assertTrue(r, "vu=remix_thumb" in ops(r))
    }

    @Test
    fun theRemixWaitsForTheLaunchPageToGoBeforeActing() {
        all.filter { "tap=sons_Remix" in it }.forEach { r ->
            val o = ops(r)
            val wait = o.indexOfFirst { it.startsWith("pasvu=launch_page") }
            assertTrue("no wait for the launch page: $r", wait in 0 until o.indexOf("tap=tab_Sons").coerceAtLeast(0))
            // REMIX-BANC-V374 D2: « le robot ferme le message et la découpe avant d'attendre remix_start » (replaces V36's
            // vu=remix_start right after tap=sons_Remix): only « tapsi= » steps may sit in between.
            // REMIX-FABLE-V376 D4: « chaque scénario part d'un Remix propre » : the checks that the tutorial, the cut screen
            // and the notice are gone (« pasvu= ») sit there too.
            val after = o.drop(o.indexOf("tap=sons_Remix") + 1).dropWhile { it.startsWith("tapsi=") || it.startsWith("pasvu=") }
            assertTrue("the Remix is not waited for: $r", after.firstOrNull()?.startsWith("vu=remix_start@") == true)
        }
    }

    @Test
    fun withoutASeparatedSongTheRecipeIsGreyNotRedOrLost() {
        all.forEach { r ->
            val o = ops(r)
            val first = o.indexOfFirst { it == "tap=remix_cut_thumb" || it.startsWith("vu=remix_project") || it == "tap=remix_open_board" }
            if (first < 0) return@forEach
            // REMIX-PLANTAGE: the grey guard may wait for the song to show (« grissans=…@ms~why »).
            val guard = o.indexOfFirst { Regex("""grissans=\^remix_project\$(@\d+)?~.+""").matches(it) }
            assertTrue("acts on the separated song without a grey guard: $r", guard in 0 until first)
        }
    }
}
