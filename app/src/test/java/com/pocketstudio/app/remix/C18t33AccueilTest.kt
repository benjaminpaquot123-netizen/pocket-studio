package com.pocketstudio.app.remix

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.Tour6Shell
import com.pocketstudio.app.nav.appViewModelsOfThisTest
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot C18T-33, in the whole app: the home tells a song that is ready until it has really been seen. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class C18t33AccueilTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    @get:Rule val tmp = TemporaryFolder()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @Before
    fun appViewModels() = h.appViewModelsOfThisTest()

    @After
    fun end() {
        SeparationJob.set(SeparationState.Idle)
        SeparationJob.openHandled()
        h.finish()
    }

    private fun home() = shell.has("launch_page") || shell.has("launch")

    /** From the Sons space: Back then leads straight home, the Remix page still under it. */
    private fun remixPage() {
        h.start()
        shell.tap("tab_Sons")
        SeparationJob.requestOpen()
        h.awaitTag("remix_start")
    }

    /** The phone's Back, from the Remix page to the home. */
    private fun goHome() {
        var presses = 0
        while (!home() && presses++ < 5) {
            compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
            shell.idle(300)
        }
        assertTrue("Back leads to the home", home())
    }

    private fun ready() {
        SeparationJob.set(SeparationState.Done(WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A")))
        shell.idle(300)
    }

    @Test
    fun aSongReadyWhileTheHomeCoversTheRemixPageIsToldThere() {
        remixPage()
        goHome()
        ready()
        assertTrue("the home does not say the song is ready", shell.has("separation_ready"))
    }

    @Test
    fun aSongSeenReadyOnTheRemixPageIsNotToldOnTheHome() {
        remixPage()
        ready()
        goHome()
        assertFalse("the home still says it is ready", shell.has("separation_ready"))
    }
}
