package com.pocketstudio.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.session.PartSheet
import com.pocketstudio.app.session.applyTo
import com.pocketstudio.app.session.partSheetUi
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.partEnergy
import com.pocketstudio.model.sceneLabel
import com.pocketstudio.model.songSections
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * V1-058, from a folded row of the song's list: the sheet opens on the first piece of the Drop, often one bar (its
 * crash). The level stays on that piece, and one more touch takes it to the whole Drop, nothing else.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class C18t25WholeEnergyTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun theEnergyOfAPieceGoesToTheWholePartInOneTouch() {
        val style = StarterWizard.style("retro_techno")!!
        val lines = style.lines.associate { it.role to null as PadSample? }
        val start = StarterWizard.build(style, lines, StarterWizard.Mood.Dark, StarterWizard.Part.entries.associateWith { StarterWizard.soundsFor(it, style).first() })
        val drop = start.songSections().first { it.count() > 1 && start.sceneLabel(start.song[it.first].scene) == "Drop" }
        var p: Project by mutableStateOf(start)
        compose.setContent {
            PocketStudioTheme { PartSheet(partSheetUi(p, drop.first)!!, onIntent = { p = it.applyTo(p, drop.first) }, close = {}, project = p) }
        }
        compose.onNodeWithTag("part_energy_all").assertDoesNotExist()
        compose.onNodeWithTag("part_energy_1").performScrollTo().performClick()
        compose.waitForIdle()
        for (i in p.song.indices - drop.first) assertEquals("piece $i after the first touch", start.partEnergy(i), p.partEnergy(i))
        compose.onNodeWithTag("part_energy_all").performScrollTo().assertIsDisplayed().performClick()
        compose.waitForIdle()
        assertTrue("the drop is in pieces: $drop", drop.count() > 1)
        for (i in p.song.indices) assertEquals("piece $i after the second touch", if (i in drop) 1 else start.partEnergy(i), p.partEnergy(i))
        compose.onNodeWithTag("part_energy_all").assertDoesNotExist()
    }
}
