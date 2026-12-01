package com.pocketstudio.app.live

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.github.takahirom.roborazzi.captureScreenRoboImage
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Test
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Tour 10, LIVE-200: the Live at 200 % on a 360 dp phone, its counter's subtitle whole and big (the screen to look at whole). */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp-xxhdpi")
class Tour10L2LiveCaptureTest(private val lang: Lang, private val playing: Boolean) {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun backToFrench() {
        I18n.lang = Lang.FR
    }

    @Test fun liveAt200() {
        I18n.lang = lang
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(d.density, 2f),
                LocalLayoutDirection provides if (lang.rtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
            ) {
                PocketStudioTheme {
                    LiveScreen(
                        LiveScreenUi(Project(drums = DrumPattern().toggle(0, 0)).sanitized(), LiveState.on(0, 0), clock = if (playing) 37 else -1, playing = playing),
                        LiveActions(),
                    )
                }
            }
        }
        compose.waitForIdle()
        captureScreenRoboImage("screenshots/tour10_l2_live_200pc_${lang.name.lowercase()}_${if (playing) "played" else "stopped"}.png")
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} playing={1}")
        fun cases(): List<Array<Any>> = listOf(arrayOf(Lang.FR, true), arrayOf(Lang.PL, false), arrayOf(Lang.AR, false))
    }
}
