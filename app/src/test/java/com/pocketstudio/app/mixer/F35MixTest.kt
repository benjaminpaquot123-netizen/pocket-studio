package com.pocketstudio.app.mixer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot F35 (MIXEUR 2): the Mix's strip names, the compressor's reduction, where the page opens, the target chip. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w392dp-h852dp-port-hdpi")
class F35MixTest {
    @get:Rule
    val compose = createComposeRule()

    private fun textOf(tag: String): String =
        compose.onNodeWithTag(tag).fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }.orEmpty()

    /** CMA-50: a track named « 808 808 » (a sound's name added to a track's) reads « 808 » once, and its name opens its sheet. */
    @Test
    fun cma50_stripNameNotDoubled_andOpensItsSheet() {
        val strips = BASIC_STRIPS + StripInfo(8, "808 808")
        compose.setContent { PocketStudioTheme { Box(Modifier.fillMaxSize()) { Console(strips, Project().mixer.channels, { FloatArray(NativeEngine.METERS) }, MixerActions(), emptyMap(), {}, {}) } } }
        compose.waitForIdle()
        assertEquals("the strip's head reads its name once", "808", textOf("strip_more_8"))
        compose.onNodeWithTag("strip_more_8").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("strip_sheet_title").assertExists()
        assertEquals("the sheet's title reads its name once", "808", textOf("strip_sheet_title"))
    }
}
