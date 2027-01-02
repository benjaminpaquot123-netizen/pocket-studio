package com.pocketstudio.app.mixer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** V2-315: « Je touche l'icône de courbe d'une piste : ses courbes s'ouvrent. » */
@RunWith(RobolectricTestRunner::class)
@org.robolectric.annotation.Config(qualifiers = "w400dp-h900dp-xhdpi")
class P25CourbesPisteTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun theCurveIconOpensTheTracksCurves() {
        val opened = mutableListOf<Int>()
        val ch = BASIC_STRIPS[0].ch
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.height(700.dp)) {
                    Console(BASIC_STRIPS, Project().mixer.channels, { FloatArray(64) }, MixerActions(), mapOf(ch to 2), {}, { opened += it })
                }
            }
        }
        compose.onNodeWithContentDescription(tr("Ce qui bouge sur cette piste"), useUnmergedTree = true).performTouchInput { click() }
        compose.waitForIdle()
        assertEquals(listOf(ch), opened)
    }
}
