package com.pocketstudio.app.tuto

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.Scale
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot REP-TUTO-5, TUTOB-39: the key sheet in Korean on a short screen: once the key is right, « Revenir au tuto » is in sight, whole. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h480dp-xhdpi")
class RepTuto5KeySheetTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tidy() { I18n.lang = Lang.FR }

    private val wanted = Harmony(root = 5, scale = Scale.Minor, lock = true)
    private var harmony by mutableStateOf(Harmony(0, Scale.Major, lock = true))

    private fun show(font: Float) {
        I18n.lang = Lang.KO
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, font)) {
                PocketStudioTheme { Box(Modifier.testTag("sheet").verticalScroll(rememberScrollState())) { TutoKeySheetContent(harmony, wanted, { harmony = it }, {}) } }
            }
        }
        compose.waitForIdle()
    }

    private fun assertBackIsWhole(said: String) {
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
        val n = compose.onNodeWithTag("tuto_key_continue").fetchSemanticsNode()
        val sheet = compose.onNodeWithTag("sheet").fetchSemanticsNode().boundsInWindow
        assertTrue("$said: « ${tr("Revenir au tuto")} » shows ${n.boundsInWindow} of ${n.size}, sheet $sheet", n.boundsInWindow.height >= n.size.height - 1f)
    }

    private fun touchTheKey() {
        compose.onNodeWithTag("tuto_root_5").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("tuto_scale_Minor").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(wanted, harmony)
    }

    @Test
    fun theWayBackComesIntoSight() { show(1f); touchTheKey(); assertBackIsWhole("100 %") }

    @Test
    fun theWayBackComesIntoSightAt130() { show(1.3f); touchTheKey(); assertBackIsWhole("130 %") }

    @Test
    fun openedWithTheKeyAlreadyRight() { harmony = wanted; show(1.3f); assertBackIsWhole("opened again") }

    /** Nothing moves before the key is right (the chips stay under the finger). */
    @Test
    fun nothingScrollsBeforeTheKeyIsRight() {
        show(1.3f)
        compose.onNodeWithTag("tuto_root_5").performScrollTo()
        compose.waitForIdle()
        val before = compose.onNodeWithTag("tuto_root_5").fetchSemanticsNode().positionInRoot
        compose.onNodeWithTag("tuto_root_5").performClick()
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
        // The touch landed: the header names the note picked, the scale still to pick.
        compose.onNodeWithTag("tuto_key_now").assert(androidx.compose.ui.test.hasText("· ?", substring = true))
        assertEquals(before, compose.onNodeWithTag("tuto_root_5").fetchSemanticsNode().positionInRoot)
    }
}
