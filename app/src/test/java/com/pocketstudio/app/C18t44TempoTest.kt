package com.pocketstudio.app

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.LayoutDirection
import com.pocketstudio.app.ui.TempoActions
import com.pocketstudio.app.ui.TempoSheet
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

/** V1-224: « En arabe, j'ouvre le tempo : la première rangée du pavé se lit 1 2 3 de gauche à droite. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class C18t44TempoTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun french() {
        I18n.lang = Lang.FR
    }

    @Test
    fun theKeypadReadsLeftToRightInArabic() = order()

    @Test
    @Config(qualifiers = "w780dp-h360dp-land-xxhdpi")
    fun theKeypadReadsLeftToRightInArabic_lyingDown() = order()

    private fun order() {
        I18n.lang = Lang.AR
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                PocketStudioTheme { TempoSheet(124.0, TempoActions(), onClose = {}) }
            }
        }
        compose.waitForIdle()
        val x = (1..9).map { compose.onNodeWithTag("tempo_key_$it").fetchSemanticsNode().boundsInRoot.left }
        x.chunked(3).forEachIndexed { row, (a, b, c) -> assertTrue("row ${row + 1} of the keypad: $x", a < b && b < c) }
    }
}
