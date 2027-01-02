package com.pocketstudio.app.learn

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.ViewModelProvider
import com.pocketstudio.ui.Help
import com.pocketstudio.ui.HelpDot
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot REP-AIDE, L-C4: a help closed right after its ▶ (before the screen is drawn again) leaves no example playing. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class RepAideListenCloseTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun closingRightAfterListenLeavesNothingPlaying() {
        compose.setContent { PocketStudioTheme { LearnLayer { HelpDot(Help("Kick", "La grosse caisse.")) } } }
        val learn = ViewModelProvider(compose.activity)[LearnViewModel::class.java]
        compose.onNodeWithTag("help_Kick").performClick()
        compose.waitForIdle()
        // Both touches between two frames: the dialog has not been composed again in between.
        compose.mainClock.autoAdvance = false
        var asked: GlossaryPlay? = null
        var left: GlossaryPlay? = null
        // On a phone the example takes a while to render; here it fails at once (no engine). Inside this block the
        // view model's own work waits its turn, so the example is still being prepared when the help is closed.
        CoroutineScope(Dispatchers.Main.immediate).launch {
            compose.onNodeWithTag("help_listen").performClick()
            asked = learn.playing.value
            compose.onNodeWithText("Compris").performClick()
            left = learn.playing.value
        }
        assertNotNull("the example was asked for", asked)
        assertNull("the help is closed, its example plays on", left)
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        assertNull(learn.playing.value)
    }
}
