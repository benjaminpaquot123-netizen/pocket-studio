package com.pocketstudio.app.live

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.app.audit.CutWords
import com.pocketstudio.app.nav.acidTechnoSong
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.layoutDirectionOf
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** REP-GEL, point 3: the Live's tab « Pads du morceau » is read whole in every language, with the phone's font at 130 %. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class RepGelPadsTabTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tearDown() {
        I18n.lang = Lang.FR
        RuntimeEnvironment.setFontScale(1f)
    }

    @Test
    fun theTabOfTheSongsPadsIsWholeInEveryLanguage() {
        RuntimeEnvironment.setFontScale(1.3f)
        var lang by mutableStateOf(Lang.FR)
        compose.setContent {
            I18n.lang = lang
            key(lang) {
                CompositionLocalProvider(LocalLayoutDirection provides layoutDirectionOf(lang.rtl)) {
                    PocketStudioTheme { Column(Modifier.testTag("rep_gel")) { LiveScreen(LiveScreenUi(acidTechnoSong(), LiveState.on(0), clock = 468, playing = true), LiveActions()) } }
                }
            }
        }
        val cut = Lang.entries.flatMap { l ->
            lang = l
            I18n.lang = l
            compose.waitForIdle()
            CutWords.under(compose, "rep_gel").filter { "live_tab_Pads" in it.toString() }.map { "${l.code}: $it" }
        }
        assertEquals(emptyList<String>(), cut)
    }
}
