package com.pocketstudio.app.nav

import android.graphics.Bitmap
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
import java.io.File

/**
 * T18-05, the Mix as it opens in the whole app. V1-122: « Sur un petit écran, j'ouvre le Mix : le volume général est
 * visible, courbes ouvertes. » V2-133: « Téléphone couché, j'ouvre le Mix : je lis le nom de chaque piste avec son curseur. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
class T1805MixInSightTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @After
    fun done() = h.finish()

    /** The whole screen, to look at (in the build folder: no reference image). */
    private fun shot(name: String) {
        shell.idle(800)
        val file = File("build/t1805/$name.png").apply { parentFile?.mkdirs() }
        file.outputStream().use { shell.screen().compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun start(simple: Boolean, scale: Float, guide: Boolean, curves: Boolean = false, remix: Boolean = false) {
        h.start(simple = simple, scale = scale) {
            session.edit { acidTechnoSong().let { if (remix) it.copy(remix = Remix(setId = "s", name = "Ma chanson", seconds = 60.0)) else it } }
            if (curves) addAutomation(AutoTarget(AutoTarget.VOLUME, 0))
        }
        h.awaitGuide()
        assertTrue(shell.reached { !h.vm.guide.ui.value.loading })
        shell.idle(300)
        if (guide) { shell.tap("guide_bar"); shell.idle(600) }
    }

    /** Whole on the screen: as tall as laid out, none of it cut by the page or the bars. */
    private fun whole(tag: String): Boolean {
        val n = shell.nodes().firstOrNull { Tour6Shell.tagOf(it) == tag } ?: return false
        val laid = Tour6Shell.whole(n)
        return n.boundsInRoot.height >= laid.height - 1f && laid.height > 0f
    }

    /** [guide]: unfolded on the tab before; the Mix opens with it folded back. */
    private fun theVolumeIsInSight(name: String, scale: Float = 1f, guide: Boolean = false, curves: Boolean = true, remix: Boolean = false) {
        start(simple = false, scale = scale, guide = guide, curves = curves, remix = remix)
        shell.tap("tab_Mix")
        shell.idle(600)
        println("V1-122 $name: page ${shell.bounds("mixer")} volume ${shell.bounds("master_gain")} entry ${shell.bounds("automation_entry")}")
        shot("v1_122_$name")
        assertTrue("$name: the general volume is not whole on the screen (${shell.bounds("master_gain")})", whole("master_gain"))
    }

    @Test fun theVolumeShowsOnASmallPhone() = theVolumeIsInSight("640")
    @Test fun theVolumeShowsOnASmallPhoneInBigText() = theVolumeIsInSight("640_130", scale = 1.3f)
    @Test fun theVolumeShowsWithoutAnyCurve() = theVolumeIsInSight("640_no_curve", curves = false)
    @Test @Config(qualifiers = "w360dp-h780dp-xhdpi") fun theVolumeShowsWhenTheGuideWasOpen() = theVolumeIsInSight("780_guide", guide = true)
    @Test @Config(qualifiers = "w360dp-h780dp-xhdpi") fun theVolumeShowsInBigText() = theVolumeIsInSight("780_130", scale = 1.3f)

    /** A remix: its song's tracks stay under, the volume shows all the same. */
    @Test fun theVolumeShowsOnARemix() = theVolumeIsInSight("remix_640", remix = true)
    @Test fun theVolumeShowsOnARemixInBigText() = theVolumeIsInSight("remix_640_130", scale = 1.3f, remix = true)
    @Test @Config(qualifiers = "w360dp-h780dp-xhdpi") fun theVolumeShowsOnARemixWhenTheGuideWasOpen() = theVolumeIsInSight("remix_780_guide", guide = true, remix = true)
    @Test @Config(qualifiers = "w360dp-h780dp-xhdpi") fun theVolumeShowsOnARemixOnATallerPhone() = theVolumeIsInSight("remix_780", remix = true)

    private fun theNamesShowLyingDown(name: String, scale: Float = 1f, guide: Boolean = false) {
        start(simple = true, scale = scale, guide = guide)
        shell.tap("tab_simple_Mix")
        shell.idle(600)
        val page = shell.bounds("simple_mix")
        println("V2-133 $name: page $page head ${shell.bounds("mix_head")} fader ${shell.bounds("mix_fader_1")}")
        shot("v2_133_$name")
        val heads = shell.nodes().filter { Tour6Shell.tagOf(it) == "mix_head" }
        assertTrue("no head", heads.isNotEmpty())
        val head = heads.first()
        assertTrue("$name: the tracks' names are not whole on the screen: ${head.boundsInRoot} of ${Tour6Shell.whole(head)}",
            head.boundsInRoot.height >= Tour6Shell.whole(head).height - 1f)
        val fader = shell.nodes().first { Tour6Shell.tagOf(it) == "mix_fader_1" }
        assertTrue("$name: the fader is not on the screen: ${fader.boundsInRoot}", fader.boundsInRoot.height >= 48 * 2)
    }

    @Test @Config(qualifiers = "w780dp-h360dp-land-xhdpi") fun theNamesShowLying() = theNamesShowLyingDown("360")
    @Test @Config(qualifiers = "w780dp-h360dp-land-xhdpi") fun theNamesShowLyingWhenTheGuideWasOpen() = theNamesShowLyingDown("360_guide", guide = true)
    @Test @Config(qualifiers = "w780dp-h360dp-land-xhdpi") fun theNamesShowLyingInBigText() = theNamesShowLyingDown("360_130", scale = 1.3f)
    @Test @Config(qualifiers = "w640dp-h360dp-land-xhdpi") fun theNamesShowLyingOnASmallPhone() = theNamesShowLyingDown("640x360")
    @Test @Config(qualifiers = "w891dp-h411dp-land-xhdpi") fun theNamesShowLyingOnABiggerPhone() = theNamesShowLyingDown("411")

    /** The page shortened once open (a message, the Guide): the names come with the faders. */
    @Test
    @Config(qualifiers = "w780dp-h360dp-land-xhdpi")
    fun theNamesStayWhenTheGuideOpensOverTheMix() {
        start(simple = true, scale = 1f, guide = false)
        shell.tap("tab_simple_Mix")
        shell.idle(600)
        if (shell.has("guide_bar")) shell.tap("guide_bar")
        shell.idle(800)
        println("V2-133 reopened: page ${shell.bounds("simple_mix")} head ${shell.bounds("mix_head")} fader ${shell.bounds("mix_fader_1")}")
        shot("v2_133_guide_after")
        assertTrue("the tracks' names are not whole once the page got shorter", whole("mix_head"))
        assertTrue("their faders are gone", shell.bounds("mix_fader_1")!!.height >= 48 * 2)
    }
}
