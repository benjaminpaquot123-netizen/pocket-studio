package com.pocketstudio.app.mixer

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.Insert
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project
import com.pocketstudio.model.insertsOf
import com.pocketstudio.model.withInsertsSwapped
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** CHERCHE-18, zone « morceau »: the effects in place, one after the other. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class Cherche18MorceauChainTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    /** The distortion's knobs are open; moved down, its knobs stay open under it (not the chorus's). */
    @Test
    fun theOpenEffectStaysOpenWhenMoved() {
        val base = Project()
        val project = mutableStateOf(
            base.copy(mixer = base.mixer.copy(master = Mixer.sanitizeInserts(listOf(Insert.of(EffectType.DISTORTION), Insert.of(EffectType.COMPRESSOR))))),
        )
        val ch = Mixer.MASTER
        val actions = MixerActions(moveInsert = { c, from, to -> project.value = project.value.withInsertsSwapped(c, from, to) })
        compose.setContent {
            PocketStudioTheme { Column(Modifier.verticalScroll(rememberScrollState())) { InsertChain(ch, project.value.insertsOf(ch), actions) } }
        }
        fun open(): List<EffectType> = project.value.insertsOf(ch).indices
            .filter { compose.onAllNodesWithTag("fx_editor_${ch}_$it").fetchSemanticsNodes().isNotEmpty() }
            .map { project.value.insertsOf(ch)[it].effect }
        compose.onNodeWithTag("fx_chip_${ch}_0").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals("the distortion's knobs are open", listOf(EffectType.DISTORTION), open())
        compose.onNodeWithTag("fx_down_${ch}_0").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals("the knobs under the finger changed effect", listOf(EffectType.DISTORTION), open())
    }
}
