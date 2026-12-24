package com.pocketstudio.app.mixer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.Insert
import com.pocketstudio.model.MasterPro
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project
import com.pocketstudio.model.withInsertsSwapped
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** V1-045 (seat Ic #37): « Mettre la chaîne pro » touched, the user sees, by the button, that the chain is in place. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class C18t16ChainStateTest {
    @get:Rule val compose = createComposeRule()

    private val project = MutableStateFlow(Project(style = "house"))

    private val controller = MasterProController(
        CoroutineScope(Dispatchers.Unconfined), ApplicationProvider.getApplicationContext(), project,
        { _, t -> project.value = project.value.let { p -> p.copy(mixer = p.mixer.copy(pro = t(p.mixer.pro ?: MasterPro()))) } },
        {},
        { _, slot, type ->
            project.value = project.value.let { p ->
                p.copy(mixer = p.mixer.copy(master = p.mixer.master.mapIndexed { i, ins -> if (i == slot) Insert.of(type) else ins }))
            }
        },
        { hz -> project.value = project.value.let { p -> p.copy(mixer = p.mixer.copy(monoBassHz = hz)) } }, { "chain" },
    )

    @Test
    fun theChainPutInPlaceIsSaidByItsButton() {
        compose.setContent {
            PocketStudioTheme { Column(Modifier.verticalScroll(rememberScrollState())) { MasterProPanel(MasterProActions(controller)) } }
        }
        compose.onNodeWithTag("master_pro").performClick()
        compose.waitForIdle()
        assertTrue("nothing in place yet", compose.onAllNodes(hasTestTag("pro_chain_state")).fetchSemanticsNodes().isEmpty())
        compose.onNodeWithTag("pro_chain").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("pro_chain_state").assertIsDisplayed().assertTextEquals("La chaîne pro est en place.")
    }

    /** Every slot taken by the user's own effects: the button cannot put the chain in, and says why. */
    @Test
    fun aFullMasterSaysWhyTheChainIsNotWhole() {
        project.value = project.value.let { p -> p.copy(mixer = p.mixer.copy(master = List(p.mixer.master.size) { Insert.of(EffectType.CHORUS) })) }
        compose.setContent {
            PocketStudioTheme { Column(Modifier.verticalScroll(rememberScrollState())) { MasterProPanel(MasterProActions(controller)) } }
        }
        compose.onNodeWithTag("master_pro").performClick()
        compose.onNodeWithTag("pro_chain").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("pro_chain_full").performScrollTo().assertIsDisplayed()
        assertTrue("never said in place", compose.onAllNodes(hasTestTag("pro_chain_state")).fetchSemanticsNodes().isEmpty())
    }

    /** « Je déplace un effet : ce sont toujours ses réglages à lui qui restent ouverts. », also when the pro chain moves it. */
    @Test
    fun theOpenEffectStaysOpenWhenTheProChainMovesIt() {
        val ch = Mixer.MASTER
        project.value = project.value.let { p ->
            p.copy(mixer = p.mixer.copy(master = Mixer.sanitizeInserts(listOf(Insert.of(EffectType.SATURATION), Insert.of(EffectType.CHORUS)))))
        }
        compose.setContent {
            val p by project.collectAsState()
            PocketStudioTheme {
                Box(Modifier.fillMaxSize()) {
                    MixerScreen(
                        p.mixer.channels, { FloatArray(NativeEngine.METERS) },
                        MixerActions(
                            moveInsert = { c, from, to -> project.value = project.value.withInsertsSwapped(c, from, to) },
                            pro = MasterProActions(controller),
                        ),
                        master = p.mixer.master,
                    )
                }
            }
        }
        fun open(): List<EffectType> = project.value.mixer.master.indices
            .filter { compose.onAllNodes(hasTestTag("fx_editor_${ch}_$it")).fetchSemanticsNodes().isNotEmpty() }
            .map { project.value.mixer.master[it].effect }
        compose.onNodeWithTag("master_effects").performScrollTo().performClick()
        compose.onNodeWithTag("fx_chip_${ch}_0").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals("the saturation's knobs are open", listOf(EffectType.SATURATION), open())
        compose.onNodeWithTag("master_pro").performScrollTo().performClick()
        compose.onNodeWithTag("pro_chain").performScrollTo().performClick()
        compose.waitForIdle()
        assertTrue("the saturation moved to its turn", project.value.mixer.master[0].effect != EffectType.SATURATION)
        assertEquals("the open knobs changed effect", listOf(EffectType.SATURATION), open())
    }
}
