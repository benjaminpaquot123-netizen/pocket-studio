package com.pocketstudio.app

import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.app.ui.ModeStep
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.PocketStudioTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot écrans-1214, A4 (RETOURS, 2026-11-14 and again): « Après « J'apprends », « Simple ou Pro ? » occupe l'écran : titre
 * en haut, deux cartes au milieu, pas de grand vide sombre au-dessus. » Replaces ModeStepCenteredTest's « the whole
 * step centred » (a step shorter than the screen left its empty half above the title): the title now starts at the top.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-port-xxhdpi")
class ModeChoiceFillsScreenTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun theCardsStartInTheTopHalf() {
        compose.setContent {
            PocketStudioTheme { Surface(Modifier.fillMaxSize(), color = Neon.Background) { ModeStep(choose = {}, back = {}, tuto = true) } }
        }
        compose.waitForIdle()
        val step = compose.onNodeWithTag("mode_step").getBoundsInRoot()
        val title = compose.onNodeWithText(tr("Simple ou Pro ?")).getBoundsInRoot()
        val card = compose.onNodeWithTag("mode_card_simple").getBoundsInRoot()
        compose.onNodeWithTag("mode_step").captureRoboImage("screenshots/mode_choice_fills_screen.png")
        val titleGap = title.top.value - step.top.value
        assertTrue("the title ${titleGap.toInt()} dp below the top: an empty dark band above it", titleGap <= 72f)
        val half = step.top.value + (step.bottom.value - step.top.value) / 2
        assertTrue("the first card starts at ${card.top.value.toInt()} dp, past the half (${half.toInt()} dp)", card.top.value < half)
    }
}
