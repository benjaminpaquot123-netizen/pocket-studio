package com.pocketstudio.app.remix

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.RoborazziTaskType
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot remix-1214, B3: while the model separates the song, the screen shows the four stems (drums, bass, vocals,
 * other) appearing one after the other, so the long wait shows what it is making.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp")
class SeparationAnimTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun reset() = SeparationJob.set(SeparationState.Idle)

    private val stems = listOf("drums", "bass", "vocals", "other")

    private fun show(progress: Float) = compose.setContent {
        PocketStudioTheme {
            RemixScreen(RemixUi(true, SeparationState.Separating("Ma chanson", progress), emptyList(), home = true), RemixActions())
        }
    }

    @Test
    fun theFourStemsAppearWhileSeparating() {
        show(0.05f)
        compose.waitForIdle()
        compose.onNodeWithTag("remix_separation_anim").assertExists()
        compose.onNodeWithTag("remix_anim_drums").assertExists()
        compose.onNodeWithTag("remix_anim_other").assertDoesNotExist()
        compose.onRoot().captureRoboImage(
            "build/remix-1214/remix_separating_start.png",
            roborazziOptions = RoborazziOptions(taskType = RoborazziTaskType.Record),
        )
    }

    @Test
    fun allFourShownNearTheEnd() {
        show(0.9f)
        compose.waitForIdle()
        stems.forEach { compose.onNodeWithTag("remix_anim_$it").assertExists() }
        compose.onRoot().captureRoboImage(
            "build/remix-1214/remix_separating_end.png",
            roborazziOptions = RoborazziOptions(taskType = RoborazziTaskType.Record),
        )
    }
}
