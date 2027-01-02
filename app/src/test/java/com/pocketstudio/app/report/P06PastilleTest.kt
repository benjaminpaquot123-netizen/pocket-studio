package com.pocketstudio.app.report

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.height
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.lifecycle.ViewModelProvider
import com.pocketstudio.app.human.BenchWindows
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot P-06, V2-370: « La pastille de capture ne couvre aucun bouton de la barre du bas. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class P06PastilleTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun end() {
        h.finish()
        RuntimeEnvironment.setFontScale(1f)
        I18n.lang = Lang.FR
    }

    /** The chip's window, the bottom bar and the tabs, at this size: the chip ends above both. */
    private fun check(simple: Boolean, scale: Float, font: Float = 1f) {
        RuntimeEnvironment.setFontScale(font)
        lateinit var bug: BugReportViewModel
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T = BugReportViewModel(h.app) as T
        }
        bug = ViewModelProvider(compose.activity, factory)[BugReportViewModel::class.java]
        h.start(simple = simple, scale = scale)
        bug.startCapture()
        compose.waitForIdle()
        val chip = compose.onNodeWithTag("bug_capture_chip", useUnmergedTree = true).fetchSemanticsNode()
        val screen = compose.activity.resources.displayMetrics
        val window = BenchWindows.windows().first { it.index != 0 }.drawn(screen)
        val bar = (compose.onAllNodesWithTag("thumb_bar", useUnmergedTree = true).fetchSemanticsNodes() +
            compose.onAllNodesWithTag("space_bar", useUnmergedTree = true).fetchSemanticsNodes()).map { it.boundsInWindow }
        assertTrue("the chip is drawn whole: $window for ${chip.size}", window.top >= 0 && window.height() >= chip.size.height)
        // Lying down there is no bar at the bottom (the spaces are on the side): the chip has only to be whole.
        if (screen.widthPixels > screen.heightPixels) return
        assertTrue("the tabs are there", bar.isNotEmpty())
        val top = bar.minOf { it.top }
        assertTrue("simple $simple, interface $scale, text $font: the chip ends at ${window.bottom} px, the bar starts at $top", window.bottom <= top)
    }

    @Test fun simpleAt100() = check(true, 1f)

    @Test fun simpleAt130() = check(true, 1.3f)

    @Test fun simpleInBigText() = check(true, 1.3f, 1.3f)

    @Test fun simpleInHugeText() = check(true, 1f, 2f)

    @Test fun proAt100() = check(false, 1f)

    @Test fun proAt130() = check(false, 1.3f)

    @Test fun proInHugeText() = check(false, 1.3f, 2f)

    @Test
    @Config(qualifiers = "w780dp-h360dp-land-xhdpi")
    fun lyingDown() = check(true, 1f)
}
