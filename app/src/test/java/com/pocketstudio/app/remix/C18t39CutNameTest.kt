package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.model.AutoCut
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** C18-remix-67: « Le menu « Coupes : » dit la coupe de la piste que je regarde. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class C18t39CutNameTest {
    @get:Rule val compose = createComposeRule()

    private class Board : StemBoardActions by NoStemBoardActions {
        val calls = ArrayList<String>()
        override val state = MutableStateFlow(StemBoardState())
        override fun play(sel: StemSelection) { calls += "play" }
        override fun play(sel: StemSelection, loop: Boolean) { calls += "play" }
        override suspend fun autoCuts(setId: String, stem: Int, mode: AutoCut, from: Long, to: Long): List<LongRange> =
            (0 until 6).map { (it * 96_000L) until ((it + 1) * 96_000L) }
    }

    @Test
    fun theMenuNamesTheCutOfTheStemShown() {
        val model = CutTestKit.model(CutTestKit.cuts(3))
        compose.setContent { PocketStudioTheme { CutScreen(BoardTestKit.ui(), Board(), onClose = {}, model = model) } }
        compose.waitForIdle()
        compose.onNodeWithTag("cut_auto").assertTextContains("Phrases", substring = true)
        compose.onNodeWithTag("cut_stem_0").performClick()
        compose.waitForIdle()
        assertEquals("the drums are cut bar by bar", AutoCut.Bars, model.auto)
        assertEquals(6, model.pieces.size)
        compose.onNodeWithTag("cut_auto").assertTextContains("Mesures", substring = true)
    }
}
