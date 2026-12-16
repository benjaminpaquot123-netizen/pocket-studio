package com.pocketstudio.app.tuto

import android.app.Application
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.LiveUi
import com.pocketstudio.app.rhythm.RhythmActions
import com.pocketstudio.app.rhythm.RhythmScreen
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * T16-06 (tour 16, Ic, ko, dnb chap. 3; tour 15 Ca): « Le ✕ du panneau des coups le ferme, quel que soit le nombre de
 * coups. » The hit's sheet opened by a long press (the tutorial ticking its step for that hit), a roll of 1 to 4 hits
 * chosen, then its ✕: the sheet is gone.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp")
class T16RollCloseTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @get:Rule
    val compose = createComposeRule()

    @After
    fun reset() { TutoHints.ticked = 0; com.pocketstudio.model.i18n.I18n.lang = com.pocketstudio.model.i18n.Lang.FR }

    @Test
    fun theCrossClosesTheHitSheetWhateverItsRoll() = closes()

    /** The seat's case: Korean, on a tablet. */
    @Test
    @Config(qualifiers = "w800dp-h1280dp")
    fun inKoreanOnATabletToo() {
        com.pocketstudio.model.i18n.I18n.lang = com.pocketstudio.model.i18n.Lang.KO
        closes()
    }

    private fun closes() {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.selectPad(4)
        compose.setContent {
            PocketStudioTheme {
                val p by vm.project.collectAsState()
                val t by vm.transport.collectAsState()
                RhythmScreen(
                    p, t, { LiveUi() }, canUndo = true, canRedo = false,
                    actions = RhythmActions(
                        toggleStep = vm::toggleStep,
                        cycleVelocity = { vm.cycleVelocity(it); TutoHints.ticked++ },
                        setHitVelocity = vm::setHitVelocity, selectPad = vm::selectPad,
                        setRoll = vm::setRoll,
                    ),
                )
            }
        }
        for (n in 1..4) {
            compose.onNodeWithTag("step_7").performScrollTo().performTouchInput { longClick() }
            compose.waitForIdle()
            assertTrue("×$n: no sheet", compose.onAllNodesWithTag("roll_menu").fetchSemanticsNodes().isNotEmpty())
            assertTrue("×$n: no « $n » chip in the sheet", compose.onAllNodesWithTag("roll_$n").fetchSemanticsNodes().isNotEmpty())
            compose.onNodeWithTag("roll_$n").performTouchInput { click() }
            compose.waitForIdle()
            // The pick may close the sheet by itself: open it again, the ✕ must still close it with $n hits set.
            if (compose.onAllNodesWithTag("roll_menu").fetchSemanticsNodes().isEmpty()) {
                compose.onNodeWithTag("step_7").performScrollTo().performTouchInput { longClick() }
                compose.waitForIdle()
            }
            assertTrue("×$n: the sheet did not open again", compose.onAllNodesWithTag("roll_menu").fetchSemanticsNodes().isNotEmpty())
            compose.onNodeWithTag("roll_close").performTouchInput { click() }
            compose.waitForIdle()
            assertTrue("×$n: the ✕ left the hit's sheet open", compose.onAllNodesWithTag("roll_menu").fetchSemanticsNodes().isEmpty())
        }
    }
}
