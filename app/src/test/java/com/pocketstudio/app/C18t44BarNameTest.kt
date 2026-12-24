package com.pocketstudio.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.ui.SceneChipUi
import com.pocketstudio.app.ui.TopBar
import com.pocketstudio.app.ui.TopBarActions
import com.pocketstudio.app.ui.TopBarUi
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * V1-198, V1-250, fresh review: the mode chip never takes the song's name away. Full mode, ↶ at the thumb, a 393 dp phone
 * with its font at 200 %: the chip was judged on a row 48 dp narrower than the one drawn, and the name went.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w900dp-h900dp-xxhdpi")
class C18t44BarNameTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun french() {
        I18n.lang = Lang.FR
    }

    private class Case(val lang: Lang, val scene: Boolean)

    @Test
    fun theSongsNameStaysWithTheChipsWholeWord() {
        var c by mutableStateOf(Case(Lang.FR, false))
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, 2f)) {
                PocketStudioTheme {
                    key(c) {
                        Box(Modifier.width(393.dp)) {
                            TopBar(
                                TopBarUi(
                                    "Mon premier rythme", playing = false, canUndo = true, canRedo = true, saved = true, mode = false,
                                    undo = true, undoAtThumb = true, redo = true, scene = if (c.scene) SceneChipUi(0, listOf("A · Couplet")) else null,
                                ),
                                TopBarActions(more = {}),
                            )
                        }
                    }
                }
            }
        }
        val gone = ArrayList<String>()
        for (lang in Lang.entries) for (scene in listOf(false, true)) {
            I18n.lang = lang
            c = Case(lang, scene)
            compose.waitForIdle()
            if (compose.onAllNodesWithText("Mon premier rythme", useUnmergedTree = true).fetchSemanticsNodes().isEmpty()) gone += "${lang.code} scene=$scene"
        }
        Assert.assertEquals("no name of the song in the bar", emptyList<String>(), gone)
    }
}
