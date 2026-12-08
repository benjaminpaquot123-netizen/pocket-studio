package com.pocketstudio.app

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.app.nav.AppHarness
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/** SEA-63: renaming the song from Envoyer, the field and « OK » are at thumb reach (the lower half), not under the top bar. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C05RenameAtThumbTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun done() = h.finish()

    private fun idle(ms: Long = 300) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))
        compose.mainClock.advanceTimeBy(ms)
        compose.waitForIdle()
    }

    @Test
    fun theRenameFieldAndOkAreAtThumbReach() {
        h.start(simple = true)
        idle()
        if (compose.onAllNodes(hasTestTag("tab_simple_Envoyer")).fetchSemanticsNodes().isNotEmpty()) {
            compose.onNodeWithTag("tab_simple_Envoyer").performClick()
            idle()
        }
        compose.onNodeWithTag("top_projects").performTouchInput { longClick() }
        idle()
        val screen = compose.onRoot().fetchSemanticsNode().boundsInRoot.height
        listOf("rename_project_field", "rename_project_ok").forEach { tag ->
            val b = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
            assertTrue("$tag top ${b.top} of $screen", b.top > screen / 2)
        }
    }
}
