package com.pocketstudio.app.ui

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
import com.pocketstudio.app.rhythm.LiveUi
import com.pocketstudio.app.rhythm.RhythmActions
import com.pocketstudio.app.rhythm.RhythmScreen
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.TransportUi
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

/** S-mots-1: « Japonais et chinois à 130 % : le titre du volet des pas n'est pas coupé. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class P58FoldTitleTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tearDown() {
        I18n.lang = Lang.FR
        I18n.everyday = false
        RuntimeEnvironment.setFontScale(1f)
    }

    private fun check(taille: Boolean, simple: Boolean) {
        if (!taille) RuntimeEnvironment.setFontScale(1.3f)
        I18n.everyday = simple
        var lang by mutableStateOf(Lang.FR)
        compose.setContent {
            I18n.lang = lang
            key(lang) {
                CompositionLocalProvider(LocalLayoutDirection provides layoutDirectionOf(lang.rtl)) {
                    UiScaled(if (taille) 1.3f else 1f) {
                        PocketStudioTheme {
                            Column(Modifier.testTag("p58_fold")) {
                                RhythmScreen(RhythmViewModel.starterProject(), TransportUi(), { LiveUi() }, canUndo = false, canRedo = false, actions = RhythmActions(), simple = simple)
                            }
                        }
                    }
                }
            }
        }
        val cut = ArrayList<String>()
        for (l in Lang.entries) {
            lang = l
            I18n.lang = l
            compose.waitForIdle()
            (CutWords.under(compose, "p58_fold").map { "$it" } + splitLabels(compose, "p58_fold")).filter { "fold_Pas" in it }.mapTo(cut) { "${l.code}: $it" }
        }
        assertEquals(emptyList<String>(), cut.distinct())
    }

    @Test fun theStepsTitleIsWholeWithThePhonesLargeFont() = check(taille = false, simple = false)
    @Test fun theStepsTitleIsWholeWithTheAppsLargeSize() = check(taille = true, simple = false)
    @Test fun theStepsTitleIsWholeInTheSimpleMode() = check(taille = false, simple = true)
}
