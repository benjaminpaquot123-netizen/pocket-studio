package com.pocketstudio.app.remix

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot F52, CMA-17 (tour 6, seat E c, pt-BR, phone, text at 200 %, screens 9 and 11): « Pronto, o modelo está no seu
 * celular. Escolha uma música » cut, the Remix a window of ~4 lines to scroll all the time. With the app's bars around
 * it, the Remix page has 479 dp of a 852 dp phone there; once the model is in, what the page says is all in that window
 * at once, above the thumb row, with no scrolling.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp")
class F52WholePageTest {
    @get:Rule
    val compose = createComposeRule()
    private var installed by mutableStateOf(false)
    private var state by mutableStateOf<SeparationState>(SeparationState.Idle)
    private var set = false

    @Test
    fun theModelReadyIsAllSeenAtTwiceTheText() {
        // The seat's language first, then French (Lang.FR is the app's default, restored after).
        try {
            for (lang in listOf(Lang.PT_BR, Lang.FR)) { I18n.lang = lang; seen(lang) }
        } finally { I18n.lang = Lang.FR }
    }

    private fun seen(lang: Lang) {
        installed = false
        state = SeparationState.Idle
        if (!set) { set = true; compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, 2f)) {
                PocketStudioTheme {
                    Box(Modifier.size(392.dp, 479.dp)) { RemixScreen(RemixUi(installed, state, emptyList()), RemixActions()) }
                }
            }
        } }
        compose.waitForIdle()
        state = SeparationState.DownloadingModel(0.5f)
        compose.waitForIdle()
        installed = true
        state = SeparationState.Idle
        compose.waitForIdle()
        val thumb = compose.onNodeWithTag("remix_thumb").getBoundsInRoot()
        val ready = compose.onNodeWithTag("remix_model_ready").getBoundsInRoot()
        val last = compose.onNodeWithTag("remix_keep").getBoundsInRoot()
        val title = compose.onNodeWithTag("remix_start").getBoundsInRoot()
        assertTrue(
            "$lang: card ${title.top}, ready ${ready.top}..${ready.bottom}, last ${last.bottom}, thumb ${thumb.top}",
            title.top.value >= 0f && ready.bottom <= thumb.top && last.bottom <= thumb.top,
        )
    }
}
