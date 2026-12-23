package com.pocketstudio.app.mixer

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.Insert
import com.pocketstudio.model.MasterPro
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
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
}
