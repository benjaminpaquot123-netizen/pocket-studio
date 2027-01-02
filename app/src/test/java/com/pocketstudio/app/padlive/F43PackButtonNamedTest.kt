package com.pocketstudio.app.padlive

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot F43, LP-47: « Quand je regarde à côté de A B C D, le bouton des packs porte un nom ou une icône. » Beside the page
 * letters, at every width of the row and in every language, the pack button shows its pack icon (never squeezed out) and
 * says its pack by name to TalkBack and to the bench.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w420dp-h800dp-xxhdpi")
class F43PackButtonNamedTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tearDown() {
        I18n.lang = Lang.FR
    }

    @Test
    fun packButtonShowsAnIconAndSaysItsPackAtEveryWidth() {
        var lang by mutableStateOf(Lang.FR)
        var width by mutableStateOf(360)
        var pack by mutableStateOf("fete")
        compose.setContent {
            PocketStudioTheme {
                androidx.compose.runtime.key(lang, width, pack) {
                    Box(Modifier.width(width.dp)) {
                        PageRow(PadLiveUi(pads = LivePads(), states = emptyList(), page = 0, pack = pack, playing = false, tempoBpm = 120.0, beatsPerBar = 4), PadLiveActions())
                    }
                }
            }
        }
        for (l in Lang.entries) for (w in listOf(280, 300, 340, 360, 400, 420)) for (p in listOf(PadLive.PACKS.first().id, "trap")) {
            lang = l
            I18n.lang = l
            width = w
            pack = p
            compose.waitForIdle()
            val name = packName(PadLive.pack(p)!!)
            val node = compose.onNodeWithTag("padlive_pack").fetchSemanticsNode()
            val said = node.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty().joinToString(" ")
            assertTrue("$l at $w dp, $p: the pack button says « $said », not its pack « $name »", name in said)
            val icon = compose.onNodeWithTag("padlive_pack_icon", useUnmergedTree = true).fetchSemanticsNode()
            assertTrue("$l at $w dp, $p: the pack icon is ${icon.size.width} px wide", icon.size.width >= 40)
        }
    }
}
