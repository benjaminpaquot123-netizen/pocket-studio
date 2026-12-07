package com.pocketstudio.app.nav

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * L31-GUIDE-1, SEA-62 (tour 6 lotF/a #23, it, 8" tablet, text at 130 %, Mode simple): on « Condividi » the Guide's open
 * card showed « Più tardi », « Salta », « Scopri di più », « Non proporre più » cut under the bottom bar.
 * « Quand le Guide propose ses 4 boutons sur Envoyer, les 4 sont visibles au-dessus de la barre du bas. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w600dp-h1006dp-port-hdpi")
class L31GuideSendTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @After
    fun back() = h.finish()

    @Test
    fun theGuidesButtonsOnSendAreWholeAboveTheBottomBar() {
        h.start(simple = true, scale = 1.3f, lang = com.pocketstudio.model.i18n.Lang.IT)
        h.awaitGuide()
        assertTrue("the Guide has read the song", shell.reached { !h.vm.guide.ui.value.loading })
        shell.tap("tab_simple_Envoyer")
        assertTrue("the share page", shell.reached(5_000) { shell.has("share_sheet") })
        shell.tap("guide_bar")
        assertTrue("the Guide's panel opens", shell.reached(3_000) { shell.has("guide_panel") })
        shell.idle(600)
        val floor = listOfNotNull(shell.bounds("thumb_bar")?.top, shell.bounds("guide_panel")?.bottom).minOrNull()!!
        val buttons = listOf("guide_later", "guide_skip", "guide_learn", "guide_refuse")
        val seen = shell.nodes().filter { Tour6Shell.tagOf(it) in buttons }
        assertTrue("the card has its buttons: ${seen.map { Tour6Shell.tagOf(it) }}", seen.size >= 3)
        val cut = seen.filter { it.boundsInRoot.height < Tour6Shell.whole(it).height - 1f || Tour6Shell.whole(it).bottom > floor + 1f }
            .map { "${Tour6Shell.name(it)} laid out at ${Tour6Shell.whole(it)}, in view ${it.boundsInRoot}, the floor at $floor" }
        assertTrue("the Guide's buttons are cut on Condividi:\n" + cut.joinToString("\n"), cut.isEmpty())
        compose.onRoot().captureRoboImage("screenshots/l31-guide/send_guide_open.png")
    }
}
