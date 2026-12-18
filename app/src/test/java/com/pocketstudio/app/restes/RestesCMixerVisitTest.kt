package com.pocketstudio.app.restes

import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.app.ui.AppTab
import com.pocketstudio.app.ui.rememberMixerVisit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Lot RESTES-C, défaut 3: « Aller au Mixeur compte une seule visite, aucune recomposition en boucle. » */
@RunWith(RobolectricTestRunner::class)
class RestesCMixerVisitTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun goingToTheMixerCountsOneVisitWithoutAnExtraPass() {
        var tab by mutableStateOf(AppTab.Rythme)
        val passes = mutableListOf<Pair<AppTab, Int>>()
        compose.setContent {
            val visit = rememberMixerVisit(tab)
            SideEffect { passes += tab to visit }
        }
        compose.waitForIdle()

        fun go(to: AppTab): List<Pair<AppTab, Int>> {
            val from = passes.size
            tab = to
            compose.waitForIdle()
            return passes.subList(from, passes.size).toList()
        }

        val first = go(AppTab.Mixeur)
        // The Mixeur is shown once, with its visit number already set: no second pass on arriving.
        assertEquals("passes on arriving at the Mixeur: $first", 1, first.size)
        val firstVisit = first.single().second
        go(AppTab.Rythme)
        val again = go(AppTab.Mixeur)
        assertEquals("passes on coming back to the Mixeur: $again", 1, again.size)
        assertNotEquals("coming back must start the Mixeur again", firstVisit, again.single().second)
        // Still on the Mixeur: nothing loops, the number stays.
        val idle = passes.size
        compose.waitForIdle()
        assertEquals(idle, passes.size)
        assertTrue(passes.filter { it.first == AppTab.Mixeur }.map { it.second }.distinct().size == 2)
    }
}
