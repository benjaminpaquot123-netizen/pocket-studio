package com.pocketstudio.app.mixer

import androidx.compose.foundation.background
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.graphics.asAndroidBitmap
import com.pocketstudio.app.nav.acidTechnoSong
import com.pocketstudio.app.ui.simpleTracks
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.guide.MixTips
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Lot REP-MIX, CMA-74: the Mode simple's Mix, every column on the same lines, « Sortie » included. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w800dp-h780dp-xhdpi")
class RepMixSimpleAlignTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun everyColumnStartsAndEndsOnTheSameLines() {
        val song = acidTechnoSong()
        // One track cut: its word is « Remettre », the others' « Couper ».
        val tracks = simpleTracks(song).mapIndexed { i, t -> if (i == 1) com.pocketstudio.app.ui.SimpleTrack(t.key, t.ch, t.name, t.color, t.volume, true, t.solo, t.pads, t.deletable) else t }
        val meters = FloatArray(NativeEngine.METERS)
        val loudness = FloatArray(NativeEngine.LOUDNESS) { NativeEngine.LOUDNESS_NONE }
        val app = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        com.pocketstudio.app.settings.SettingsStore.update(app) { it.copy(simpleMode = true) }
        compose.setContent {
            PocketStudioTheme {
                androidx.compose.foundation.layout.Box(androidx.compose.ui.Modifier.background(com.pocketstudio.ui.Neon.Background)) { SimpleMixScreen(
                    SimpleMixUi(DefaultNames.shown(song.name), tracks, emptyMap(), 0f, false, null, MixTips.of(song).firstOrNull()),
                    { meters }, { loudness }, SimpleMixActions(), words = { OutputWords.LOUD },
                ) }
            }
        }
        compose.waitForIdle()
        File("build/rep-mix").mkdirs()
        File("build/rep-mix/simple-mix.png").outputStream().use {
            compose.onRoot().captureToImage().asAndroidBitmap().compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)
        }
        fun box(tag: String) = compose.onNodeWithTag(tag).getUnclippedBoundsInRoot()
        val out = box("mix_out")
        val outFader = box("mix_out_fader")
        tracks.forEach { t ->
            val strip = box("mix_strip_${t.ch}")
            val fader = box("mix_fader_${t.ch}")
            assertEquals("${t.name}: its top", out.top.value, strip.top.value, 0.5f)
            assertEquals("${t.name}: its fader's top", outFader.top.value, fader.top.value, 0.5f)
            assertEquals("${t.name}: its fader's end", outFader.bottom.value, fader.bottom.value, 0.5f)
            assertEquals("${t.name}: its end", out.bottom.value, strip.bottom.value, 0.5f)
        }
    }
}
