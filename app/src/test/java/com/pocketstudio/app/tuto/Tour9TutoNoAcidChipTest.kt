package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import org.junit.After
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
 * Tour 9, T17: in the techno tuto (no 303 in its course), Sons showed the « Acid 303 » chip: a beginner touched it and
 * left the course for a screen no step talks about. Acceptance: pendant un tuto dont le cours n'a pas de 303, la puce
 * « Acid 303 » n'est pas dans Sons ; dans un tuto acid, et hors tuto, elle y est.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp")
class Tour9TutoNoAcidChipTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))
    private fun has(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
    private fun await(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 20_000
        while (!ok()) {
            idle(50)
            compose.waitForIdle()
            check(System.currentTimeMillis() < end) { "$what: not in time" }
        }
    }

    /** The app on [style]'s tuto (none when null), on Sons. */
    private fun open(style: String?, simple: Boolean) {
        h.start(simple = simple, build = {
            if (style != null) {
                session.edit { TutoTarget.of(style)!!.blank() }
                PrefsTutoStore(h.app).save(projectId, TutoProgress(style, TutoLevel.Facile))
            }
        })
        if (style != null) await("panel") { has("tuto_panel") }
        val tab = if (simple) "tab_simple_Clavier" else "tab_Sons"
        compose.onNodeWithTag(tab).performClick()
        compose.waitForIdle()
        await("Sons' chips") { has("track_add") }
        idle(200)
        compose.waitForIdle()
    }

    @Test
    fun theTechnoTutoHasNoAcidChipPro() {
        open("techno", simple = false)
        assertFalse("« Acid 303 » in the techno tuto (Pro)", has("sons_Acide"))
    }

    @Test
    fun theTechnoTutoHasNoAcidChipSimple() {
        open("techno", simple = true)
        assertFalse("« Acid 303 » in the techno tuto (simple)", has("sons_Acide"))
    }

    @Test
    fun anAcidTutoKeepsIt() {
        open("acid_house", simple = false)
        assertTrue("« Acid 303 » in the acid house tuto", has("sons_Acide"))
    }

    @Test
    fun withoutATutoItStays() {
        open(null, simple = false)
        assertTrue("« Acid 303 » without a tuto", has("sons_Acide"))
    }
}
