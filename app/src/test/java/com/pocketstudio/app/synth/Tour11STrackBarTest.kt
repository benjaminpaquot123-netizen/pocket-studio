package com.pocketstudio.app.synth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.app.audit.CutWords
import com.pocketstudio.model.InstrumentTrack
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
 * Tour 11, lot S, T13 (TRI-ECRANS-10:96): « Sur l'écran Sons du synthé, "Effets →" se lit en entier. »
 * The track bar's « Effets » button, capped in height (rule 16), wrapped its word over two lines in a long language
 * at a big font and lost the second one under the cap.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-hdpi", fontScale = 2f)
class Tour11STrackBarTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun french() { I18n.lang = Lang.FR }

    @Test
    fun theEffectsButtonReadsWholeInEveryLanguageAt200() {
        var lang by mutableStateOf(Lang.FR)
        val tracks = listOf(InstrumentTrack(0, "Basse"), InstrumentTrack(1, "Lead"))
        compose.setContent {
            I18n.lang = lang
            androidx.compose.runtime.key(lang) {
                PocketStudioTheme { TrackBar(TracksUi(tracks, 0, changeSound = {}, effects = {})) }
            }
        }
        val problems = ArrayList<String>()
        for (l in Lang.entries) {
            lang = l
            I18n.lang = l
            compose.waitForIdle()
            CutWords.under(compose, "track_effects").forEach { problems += "${l.code}: $it" }
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }
}
