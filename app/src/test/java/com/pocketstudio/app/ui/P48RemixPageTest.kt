package com.pocketstudio.app.ui

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.remix.CutHand
import com.pocketstudio.app.remix.CutVisits
import com.pocketstudio.app.remix.rememberCutHandSong
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowToast
import java.io.File

/** Lot P-48, S-49-3: a send from the workshop, without the cut or the board ever open, is known and said as well. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class P48RemixPageTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() {
        CutHand.song = null
        h.finish()
    }

    private fun mark() = File(compose.activity.filesDir, "cut-memory/${h.vm.projectId}.envoi")

    /** What is written off the screen's thread: a few seconds at most. */
    private fun until(what: String, ok: () -> Boolean) {
        repeat(50) { if (ok()) return; Thread.sleep(100) }
        assertTrue(what, ok())
    }

    @Test
    fun aSendFromTheWorkshopLeavesItsMarkUntilItLands() {
        h.start()
        val page = mutableStateOf(false)
        compose.runOnUiThread { compose.activity.addContentView(androidx.compose.ui.platform.ComposeView(compose.activity).apply { setContent { if (page.value) rememberCutHandSong(h.vm) } }, android.view.ViewGroup.LayoutParams(1, 1)) }
        compose.runOnUiThread { page.value = true }
        compose.waitForIdle()
        compose.runOnUiThread { CutVisits.onItsWay(h.vm.stemBoard, 1) }
        until("nothing will tell the send was cut short") { mark().exists() }
        compose.runOnUiThread { CutVisits.onItsWay(h.vm.stemBoard, 0) }
        until("the piece landed") { !mark().exists() }
    }

    @Test
    fun theRemixPageSaysTheSendCutShort() {
        h.start()
        mark().apply { parentFile!!.mkdirs(); writeText("1") }
        compose.runOnUiThread { compose.activity.addContentView(androidx.compose.ui.platform.ComposeView(compose.activity).apply { setContent { rememberCutHandSong(h.vm) } }, android.view.ViewGroup.LayoutParams(1, 1)) }
        compose.waitForIdle()
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals("L'envoi a été interrompu : le son n'est pas posé. Envoie-le à nouveau.", ShadowToast.getTextOfLatestToast())
        until("said once") { !mark().exists() }
    }
}
