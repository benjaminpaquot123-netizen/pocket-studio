package com.pocketstudio.app.live

import androidx.activity.OnBackPressedDispatcher
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.session.LivePadsActions
import com.pocketstudio.app.session.LivePadsUi
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** V2-049: « Panneau d'un pad ouvert, je fais retour : le panneau se ferme et je reste dans le Live. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class T1807BackTest {
    @get:Rule
    val compose = createComposeRule()

    private val pads = LivePads(8).with(0, LiveClip("a.wav", "Batterie", 8))
    private var back: OnBackPressedDispatcher? = null
    private var editing by mutableStateOf<Int?>(null)
    private var left = 0

    private fun show(tab: LivePanelTab = LivePanelTab.Briques) = compose.setContent {
        back = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
        PocketStudioTheme {
            LiveScreen(
                LiveScreenUi(Project()), LiveActions(back = { left++ }),
                pads = LivePadsUi(pads, List(8) { 0 }, editing = editing), padsActions = LivePadsActions(edit = { editing = it }), initialTab = tab,
            )
        }
    }

    private fun goBack() {
        compose.runOnUiThread { back!!.onBackPressed() }
        compose.waitForIdle()
    }

    @Test
    fun backClosesThePadsSettingsFirst() {
        show()
        compose.runOnUiThread { editing = 0 }
        compose.waitForIdle()
        compose.onNodeWithTag("live_panel").assertIsDisplayed()
        goBack()
        assertEquals("still in the Live", 0, left)
        assertNull(editing)
        compose.onNodeWithTag("live_panel").assertDoesNotExist()
        goBack()
        assertEquals("nothing open any more: back leaves", 1, left)
    }

    @Test
    fun backFoldsThePadsPanelFirst() {
        show(LivePanelTab.Pads)
        goBack()
        assertEquals("still in the Live", 0, left)
        compose.onNodeWithTag("live_panel").assertDoesNotExist()
        goBack()
        assertEquals(1, left)
    }

    /** A tablet lying down: the pads always stand beside the grid. Back closes the settings, then leaves. */
    @Test
    @Config(qualifiers = "w1280dp-h800dp-mdpi")
    fun onATabletThePadsStayBesideTheGrid() {
        show()
        compose.runOnUiThread { editing = 0 }
        compose.waitForIdle()
        goBack()
        assertEquals("still in the Live", 0, left)
        assertNull(editing)
        goBack()
        assertEquals(1, left)
    }

    /** The settings folded away with the panel: nothing of them on the screen, so back does not spend itself on them. */
    @Test
    fun settingsOutOfSightCostNoBack() {
        show()
        compose.runOnUiThread { editing = 0 }
        compose.waitForIdle()
        compose.onNodeWithTag("live_panel_fold").performClick()
        compose.onNodeWithTag("live_panel").assertDoesNotExist()
        goBack()
        assertEquals("back leaves at once", 1, left)
    }
}
