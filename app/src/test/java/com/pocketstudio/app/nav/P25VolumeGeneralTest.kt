package com.pocketstudio.app.nav

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.Remix
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** S-16-2: « Petit écran, grand texte ou remix : le volume général du Mix reste visible sans défiler. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
class P25VolumeGeneralTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @After
    fun done() = h.finish()

    private fun inSight(name: String, scale: Float = 1f, remix: Boolean = false) {
        h.start(simple = false, scale = scale) {
            session.edit { acidTechnoSong().let { if (remix) it.copy(remix = Remix(setId = "s", name = "Ma chanson", seconds = 60.0)) else it } }
            addAutomation(AutoTarget(AutoTarget.VOLUME, 0))
        }
        h.awaitGuide()
        assertTrue(shell.reached { !h.vm.guide.ui.value.loading })
        shell.idle(300)
        shell.tap("tab_Mix")
        shell.idle(600)
        val n = shell.nodes().firstOrNull { Tour6Shell.tagOf(it) == "master_gain" }
        println("S-16-2 $name: page ${shell.bounds("mixer")} volume ${shell.bounds("master_gain")}")
        assertTrue("$name: the general volume is not whole on the screen", n != null && n.boundsInRoot.height >= Tour6Shell.whole(n).height - 1f && n.boundsInRoot.height > 0f)
    }

    @Test fun theVolumeShowsInVeryBigText() = inSight("640_160", scale = 1.6f)
    @Test @Config(qualifiers = "w320dp-h533dp-xhdpi") fun theVolumeShowsOnTheSmallestPhone() = inSight("533")
    @Test @Config(qualifiers = "w320dp-h533dp-xhdpi") fun theVolumeShowsOnARemixOnTheSmallestPhone() = inSight("remix_533_130", scale = 1.3f, remix = true)
    @Test @Config(qualifiers = "w640dp-h360dp-land-xhdpi") fun theVolumeShowsLyingDown() = inSight("lying")
}
