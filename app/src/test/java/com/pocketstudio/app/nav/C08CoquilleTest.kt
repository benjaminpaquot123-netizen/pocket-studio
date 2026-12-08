package com.pocketstudio.app.nav

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowToast

/**
 * Lot C08 (coquille AppRoot), on a phone.
 * LP-33: « Quand je reviens vers Pad Live (Pad Live › Plus › Briques puis ←), je retrouve Pad Live, pas le studio. »
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class C08CoquilleTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @Before
    fun quiet() = ShadowToast.reset()

    @After
    fun end() = h.finish()

    private fun back() {
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        shell.idle(300)
    }

    /** LP-33: Pad Live › Plus › Briques (the Live page), then Retour: Pad Live again, not the studio. */
    @Test
    fun lp33_backFromBriquesComesBackToPadLive() {
        h.start(simple = false, launchChoice = true, build = { session.edit { com.pocketstudio.model.PadLive.newProject() } })
        h.awaitTag("launch_continue")
        shell.tap("launch_continue")
        h.awaitTag("padlive_play")
        shell.tap("padlive_more")
        shell.tap("padlive_live")
        assertTrue("the Live page open", shell.reached(5_000) { shell.has("live_screen") })
        back()
        assertTrue("Retour from Briques: Pad Live again", shell.reached(5_000) { shell.has("padlive_play") })
        assertFalse("Retour from Briques left the Live page on screen", shell.has("live_screen"))
    }
}
