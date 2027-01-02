package com.pocketstudio.app.remix

import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.NetworkInfo
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.Remix
import com.pocketstudio.model.RemixVoice
import com.pocketstudio.ui.Palettes
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowNetworkCapabilities
import org.robolectric.shadows.ShadowNetworkInfo

/** Lot P-49: the Remix page's sentences and its strip (S-28b-1, S-33-3, S-33-5). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w392dp-h850dp-xxhdpi")
class P49RemixPageTest {
    @get:Rule val compose = createComposeRule()

    // --- S-28b-1 ---------------------------------------------------------------------------------

    private fun colorOf(text: String): Color {
        val out = mutableListOf<TextLayoutResult>()
        compose.onNode(hasText(text, substring = true), useUnmergedTree = true).fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action!!(out)
        return out.single().layoutInput.style.color
    }

    @Test
    fun aSongTooFarFromTheTempoSaysSoInAmber() {
        var bpm by mutableStateOf(120.0)
        compose.setContent {
            PocketStudioTheme {
                RemixScreen(
                    RemixUi(true, SeparationState.Idle, emptyList(), remix = Remix("set", "Ma chanson", songBpm = 174.0, seconds = 40.0, followTempo = true), projectBpm = bpm),
                    RemixActions(),
                )
            }
        }
        assertEquals("it follows: grey", Palettes.Studio.textSecondary, colorOf(tempoLine(true, 174.0, 120.0)))
        bpm = 60.0
        compose.waitForIdle()
        assertEquals("too far to follow: amber", Palettes.Studio.warning, colorOf(tempoLine(true, 174.0, 60.0)))
    }

    // --- S-33-3 ----------------------------------------------------------------------------------

    private val cm get() = ApplicationProvider.getApplicationContext<android.content.Context>().getSystemService(ConnectivityManager::class.java)

    @Suppress("DEPRECATION")
    private fun network(type: Int, transport: Int, metered: Boolean) {
        shadowOf(cm).setDefaultNetworkActive(true)
        shadowOf(cm).setActiveNetworkInfo(ShadowNetworkInfo.newInstance(NetworkInfo.DetailedState.CONNECTED, type, 0, true, NetworkInfo.State.CONNECTED))
        val caps = ShadowNetworkCapabilities.newInstance()
        shadowOf(caps).addTransportType(transport)
        if (!metered) shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
        shadowOf(cm).setNetworkCapabilities(cm.activeNetwork, caps)
        follow(caps)
    }

    @Suppress("DEPRECATION")
    private fun noNetwork() {
        shadowOf(cm).setActiveNetworkInfo(null)
        shadowOf(cm).setDefaultNetworkActive(false)
        follow(null)
    }

    /** Whoever listens to the network is told, and whoever looks at it from time to time has the time to. */
    private fun follow(caps: NetworkCapabilities?) {
        cm.activeNetwork?.let { n -> if (caps != null) shadowOf(cm).networkCallbacks.toList().forEach { it.onCapabilitiesChanged(n, caps) } }
        compose.mainClock.advanceTimeBy(2_500)
        compose.waitForIdle()
    }

    private fun says(text: String) = compose
        .onAllNodes(hasAnyAncestor(hasTestTag("remix_model_ask")) and hasText(text, substring = true), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    private fun ask() {
        compose.setContent { PocketStudioTheme { RemixScreen(RemixUi(false, SeparationState.Idle, emptyList(), home = true), RemixActions()) } }
        compose.onNodeWithTag("remix_pick").performClick()
        compose.waitForIdle()
    }

    @Suppress("DEPRECATION")
    @Test
    fun theModelsWindowFollowsTheConnection() {
        ask()
        assertTrue("on mobile data", says("forfait mobile") && !says("Tu es en Wi-Fi"))
        network(ConnectivityManager.TYPE_WIFI, NetworkCapabilities.TRANSPORT_WIFI, metered = false)
        assertTrue("Wi-Fi came in while the window is open", says("Tu es en Wi-Fi") && !says("forfait mobile"))
        noNetwork()
        assertTrue("the network went", says("Tu n'as pas de réseau") && !says("Tu es en Wi-Fi"))
    }

    /** A cable, or anything else that costs nothing: not Wi-Fi, so not said to be. */
    @Suppress("DEPRECATION")
    @Test
    fun aCableIsNotSaidToBeWifi() {
        network(ConnectivityManager.TYPE_ETHERNET, NetworkCapabilities.TRANSPORT_ETHERNET, metered = false)
        ask()
        assertTrue("no Wi-Fi here", !says("Tu es en Wi-Fi"))
        assertTrue("and no mobile plan either", !says("forfait mobile"))
    }

    /** A Wi-Fi that counts its data (another phone's hotspot): neither free, nor « pas en Wi-Fi ». */
    @Suppress("DEPRECATION")
    @Test
    fun aMeteredWifiIsSaidToBeOne() {
        // Robolectric reads « metered » off the old network type alone.
        network(ConnectivityManager.TYPE_MOBILE, NetworkCapabilities.TRANSPORT_WIFI, metered = true)
        ask()
        assertTrue("a Wi-Fi, and counted", says("Ton Wi-Fi est compté"))
        assertTrue("not « pas en Wi-Fi »", !says("Tu n'es pas en Wi-Fi") && !says("Tu es en Wi-Fi"))
    }

    // --- S-33-5 ----------------------------------------------------------------------------------

    private val plan = SongPlan(
        listOf("Intro" to 128, "Montée" to 64, "Drop" to 128, "Drop" to 128), 16,
        listOf(RemixVoice.Place(0, "Intro", 0), RemixVoice.Place(1, "Montée", 128), RemixVoice.Place(2, "Drop", 192)),
    )

    /** How wide the song's magenta band is on the strip, in dp. */
    private fun bandDp(): Float {
        val map = compose.onNodeWithTag("remix_plan").captureToImage().toPixelMap()
        val y = (map.height * 0.2f).toInt()
        val lit = (0 until map.width).count { x -> map[x, y].let { c -> listOf(c.red - Palettes.Studio.playing.red, c.green - Palettes.Studio.playing.green, c.blue - Palettes.Studio.playing.blue).all { d -> d in -0.05f..0.05f } } }
        return lit / compose.density.density
    }

    @Test
    fun aTouchAtTheRightEdgeKeepsTheSongInSight() {
        var at by mutableStateOf(0)
        compose.setContent {
            PocketStudioTheme {
                RemixScreen(
                    RemixUi(true, SeparationState.Idle, emptyList(), remix = Remix("set", "Ma chanson", songBpm = 120.0, seconds = 40.0, atStep = at), plan = plan, songSteps = 320),
                    RemixActions(setAt = { at = it }),
                )
            }
        }
        compose.onNodeWithTag("remix_plan").performScrollTo()
        assertTrue("the song shows to begin with: ${bandDp()} dp", bandDp() > 24f)
        for (x in listOf(0.999f, 0.97f, 0.999f)) {
            compose.onNodeWithTag("remix_plan").performTouchInput { click(Offset(width * x, height / 2f)) }
            compose.waitForIdle()
            assertTrue("put near the end: step $at", at >= 416)
            assertTrue("touched at $x, the song is a line of ${bandDp()} dp", bandDp() >= 23f)
        }
    }
}
