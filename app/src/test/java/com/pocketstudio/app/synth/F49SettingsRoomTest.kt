package com.pocketstudio.app.synth

import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/**
 * Lot F49, SONS-36 (tour 3 C d, a foldable opened; tour 4 E d): the sound's settings, reached on a short page (a small
 * phone, a foldable between the app's bars), had the keyboard that follows open by itself over the bottom half: two rows
 * of sliders left. On a page too short for both, it comes folded (the « Clavier » button), and opens on a touch.
 */
abstract class F49SettingsRoomBase(private val page: Dp) {
    @get:Rule
    val compose = createComposeRule()

    private fun idle() = repeat(6) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(60)); compose.waitForIdle() }
    private fun has(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    private fun showSettings() {
        compose.setContent {
            PocketStudioTheme {
                // The synth's page between the app's bars (the top bar, the transport, the tabs).
                Box(Modifier.fillMaxWidth().height(page)) {
                    SynthScreen(
                        Project().synth, 4, SynthActions(),
                        browser = com.pocketstudio.app.sounds.SoundBrowserUi(
                            com.pocketstudio.model.SoundCategories.SYNTH, com.pocketstudio.model.SoundLibrary.SYNTH, emptyList(),
                            current = com.pocketstudio.model.SoundLibrary.SYNTH[1].name,
                        ),
                    )
                }
            }
        }
        idle()
        repeat(2) {
            compose.onNodeWithTag("sounds_save").performScrollTo()
            idle()
        }
    }

    @Test
    fun theSettingsKeepTheirRoom() {
        showSettings()
        assertFalse("the keyboard that follows opened by itself over the settings", has("float_keyboard"))
        assertTrue("its « Clavier » button, to open it", has("float_keyboard_open"))
        compose.onNodeWithTag("float_keyboard_open", useUnmergedTree = true).performClick()
        idle()
        assertTrue("opened on a touch", has("float_keyboard"))
    }
}

/** A foldable opened (690 x 829 dp): the page between the app's bars is about 450 dp high. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w690dp-h829dp")
class F49SettingsRoomFoldableTest : F49SettingsRoomBase(450.dp)

/** A small phone (360 x 640 dp): the page between the app's bars is about 320 dp high. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h640dp")
class F49SettingsRoomSmallPhoneTest : F49SettingsRoomBase(320.dp)
