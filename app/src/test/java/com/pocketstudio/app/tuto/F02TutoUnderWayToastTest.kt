package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.songWithTracks
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowToast
import java.time.Duration

/**
 * F02, TUTOA-61: « Quand je lance un tuto alors qu'un autre est en cours, l'appli me prévient et me dit quel
 * projet a un tuto. » The open song holds a House course; « J'apprends » → Pro → Techno starts a new course:
 * a message names the House course and its song as the new one opens.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class F02TutoUnderWayToastTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    private fun idle() = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
    private fun has(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
    private fun tap(tag: String) {
        val end = System.currentTimeMillis() + 10_000
        while (!has(tag)) { idle(); compose.waitForIdle(); check(System.currentTimeMillis() < end) { "no $tag" } }
        runCatching { compose.onNodeWithTag(tag).performScrollTo() }
        compose.onNodeWithTag(tag).performClick()
        compose.waitForIdle()
    }

    @Test
    fun startingACourseWhileAnotherIsUnderWaySaysWhichSongHoldsIt() {
        h.start(launchChoice = true, build = {
            songWithTracks()
            PrefsTutoStore(h.app).save(projectId, TutoProgress("house", TutoLevel.Facile))
        })
        val shown = ShadowToast.shownToastCount()
        tap("launch_new")
        tap("start_learn")
        tap("mode_card_pro")
        // The projects' list is read off the main thread: let it land before the style is touched.
        repeat(20) { idle(); compose.waitForIdle() }
        tap("tuto_style_techno")
        repeat(20) { idle(); compose.waitForIdle() }
        val said = ShadowToast.getTextOfLatestToast()
        assertTrue("a message as the course starts (toasts ${ShadowToast.shownToastCount() - shown}, latest « $said »)",
            ShadowToast.shownToastCount() > shown && said != null && "House" in said && "en cours" in said)
    }
}
