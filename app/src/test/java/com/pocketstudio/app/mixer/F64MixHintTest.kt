package com.pocketstudio.app.mixer

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.app.audit.CutWords
import com.pocketstudio.app.nav.acidTechnoSong
import com.pocketstudio.app.ui.UiScaled
import com.pocketstudio.app.ui.simpleTracks
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.layoutDirectionOf
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * F64, CMA-77 guard (« tocca a te alza ciò che deve sentirsi… » read cut, Mix simple in Italian): at 130 % (the
 * phone's font or Réglages › Taille) the tip at the top of the Mix is read whole, and so are the words under the
 * faders (« Normal », « −2 »), in every language.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class F64MixHintTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tearDown() {
        I18n.lang = Lang.FR
        RuntimeEnvironment.setFontScale(1f)
    }

    private val song = acidTechnoSong()
    private val hint = "À toi : monte ce qui doit s'entendre, baisse ce qui gêne. Touche ▶ pour écouter une piste seule."

    private fun cuts(label: String, uiScale: Float, fontScale: Float): List<String> {
        if (fontScale != 1f) RuntimeEnvironment.setFontScale(fontScale)
        var lang by mutableStateOf(Lang.FR)
        val meters = FloatArray(NativeEngine.METERS)
        val loudness = FloatArray(NativeEngine.LOUDNESS) { NativeEngine.LOUDNESS_NONE }
        // One track at « Normal » (0 dB), one a little lower (« −2 »).
        val tracks = simpleTracks(song).mapIndexed { i, t ->
            com.pocketstudio.app.ui.SimpleTrack(t.key, t.ch, t.name, t.color, if (i == 1) 0.75f else 0.8f, t.mute, t.solo, t.pads, t.deletable)
        }
        compose.setContent {
            I18n.lang = lang
            key(lang) {
                CompositionLocalProvider(LocalLayoutDirection provides layoutDirectionOf(lang.rtl)) {
                    UiScaled(uiScale) {
                        PocketStudioTheme {
                            SimpleMixScreen(SimpleMixUi("Acid techno", tracks, emptyMap(), 0f, false, null, null), { meters }, { loudness }, SimpleMixActions(), words = { OutputWords.GOOD })
                        }
                    }
                }
            }
        }
        val problems = ArrayList<String>()
        for (l in Lang.entries) {
            lang = l
            I18n.lang = l
            compose.waitForIdle()
            val read = compose.onNodeWithTag("mix_hint", useUnmergedTree = true).fetchSemanticsNode().config[SemanticsProperties.Text].joinToString("") { it.text }
            if (read != tr(hint)) problems += "$label ${l.code}: the tip reads « $read »"
            (listOf("mix_hint") + tracks.map { "mix_db_${it.ch}" }).forEach { tag ->
                CutWords.under(compose, tag).forEach { problems += "$label ${l.code} $tag: $it" }
            }
        }
        return problems
    }

    @Test
    fun theTipAndTheFaderWordsAreWholeWithThePhonesFontAt130() {
        val p = cuts("font 130 %", 1f, 1.3f)
        assertTrue(p.joinToString("\n"), p.isEmpty())
    }

    @Test
    fun theTipAndTheFaderWordsAreWholeAtTaille130() {
        val p = cuts("Taille 130 %", 1.3f, 1f)
        assertTrue(p.joinToString("\n"), p.isEmpty())
    }
}
