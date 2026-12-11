package com.pocketstudio.app.mixer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.WhatPlaysTest
import com.pocketstudio.app.audit.CutWords
import com.pocketstudio.app.nav.acidTechnoSong
import com.pocketstudio.app.ui.mixerStrips
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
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
 * Lot MIXEUR-1, SONS-17 (« Quand la police est grande (130 à 200 %), je lis les noms des pistes du Mix sans coupure
 * au milieu d'un mot »): the Mix of real songs (the tracks the assistant and the demo give), on a 360 dp phone, the
 * phone's font at 130 % and 200 %, in each language: every strip's name is whole, scrolled to each strip.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-port-hdpi")
class F36StripNamesBigFontTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tearDown() {
        I18n.lang = Lang.FR
        RuntimeEnvironment.setFontScale(1f)
    }

    private fun cuts(font: Float): List<String> {
        RuntimeEnvironment.setFontScale(font)
        val songs = listOf(acidTechnoSong(), WhatPlaysTest.wizard("jump_up"), WhatPlaysTest.wizard("boom_bap"))
        val song = mutableStateOf(songs.first())
        val lang = mutableStateOf(Lang.FR)
        compose.setContent {
            I18n.lang = lang.value
            key(lang.value, song.value) {
                CompositionLocalProvider(LocalLayoutDirection provides layoutDirectionOf(lang.value.rtl)) {
                    PocketStudioTheme {
                        Box(Modifier.fillMaxSize()) {
                            MixerScreen(song.value.mixer.channels, { FloatArray(NativeEngine.METERS) }, MixerActions(), strips = mixerStrips(song.value))
                        }
                    }
                }
            }
        }
        val problems = ArrayList<String>()
        for (p: Project in songs) {
            song.value = p
            for (l in Lang.entries) {
                lang.value = l
                I18n.lang = l
                compose.waitForIdle()
                for (s in mixerStrips(p)) {
                    compose.onNodeWithTag("strip_more_${s.ch}").performScrollTo()
                    compose.waitForIdle()
                    CutWords.under(compose, "mixer").filter { c -> "strip_more_${s.ch}" in c.tags }
                        .forEach { problems += "${(font * 100).toInt()} % ${p.name} ${l.code}: $it" }
                }
            }
        }
        return problems.distinct()
    }

    @Test
    fun theStripsNamesAreWholeAt130() {
        val problems = cuts(1.3f)
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    @Test
    fun theStripsNamesAreWholeAt200() {
        val problems = cuts(2f)
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }
}
