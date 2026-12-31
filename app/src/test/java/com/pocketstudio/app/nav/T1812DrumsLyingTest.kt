package com.pocketstudio.app.nav

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** T18-12, V2-149, in the whole app: « Couché, j'ouvre la batterie : je vois la grille des pas sans défiler. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class T1812DrumsLyingTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @After fun done() = h.finish()

    private fun theGridShows(simple: Boolean, scale: Float = 1f) {
        h.start(simple = simple, scale = scale) { session.edit { acidTechnoSong() } }
        h.awaitGuide()
        if (simple) shell.tap("tab_simple_Rythme") else { shell.tap("tab_Sons"); shell.idle(300); shell.tap("sons_Rythme") }
        shell.idle(800)
        val page = shell.bounds("rhythm")!!
        val file = File("build/t1812/lying_${page.width.toInt()}x${page.height.toInt()}_${if (simple) "simple" else "full"}_$scale.png").apply { parentFile?.mkdirs() }
        file.outputStream().use { shell.screen().compress(Bitmap.CompressFormat.PNG, 100, it) }
        // The first beat of each of the grid's rows on one bar: the whole bar is in sight.
        listOf("step_0", "step_8").forEach { tag ->
            val n = shell.nodes().firstOrNull { Tour6Shell.tagOf(it) == tag }
            println("V2-149 page $page $tag ${n?.boundsInRoot} of ${n?.size}")
            assertTrue("$tag is not there", n != null)
            assertTrue("$tag is not whole on the screen: ${n!!.boundsInRoot} (${n.size})", n.boundsInRoot.height >= n.size.height - 1f && n.size.height > 0)
        }
    }

    @Test @Config(qualifiers = "w640dp-h360dp-land-xhdpi") fun smallPhone() = theGridShows(false)
    @Test @Config(qualifiers = "w640dp-h360dp-land-xhdpi") fun smallPhoneSimple() = theGridShows(true)
    @Test @Config(qualifiers = "w640dp-h360dp-land-xhdpi") fun smallPhoneBigText() = theGridShows(false, 1.3f)
    @Test @Config(qualifiers = "w780dp-h360dp-land-xhdpi") fun phone() = theGridShows(false)
    @Test @Config(qualifiers = "w780dp-h360dp-land-xhdpi") fun phoneSimple() = theGridShows(true)
    @Test @Config(qualifiers = "w891dp-h411dp-land-xhdpi") fun bigPhone() = theGridShows(false)
    @Test @Config(qualifiers = "w891dp-h411dp-land-xhdpi") fun bigPhoneSimple() = theGridShows(true)
}
