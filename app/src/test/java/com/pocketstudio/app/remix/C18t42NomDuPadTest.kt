package com.pocketstudio.app.remix

import com.pocketstudio.app.padlive.padName
import com.pocketstudio.model.PieceUse
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot C18T-42: AIL-20, a pad of page B is called by the name its screen gives. */
// S-55-3 (REP-GEL): a Live pad is said by its page and number (« pad A1 »), no more « pad live 1 ».
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class C18t42NomDuPadTest {
    @get:Rule
    val compose = createComposeRule()

    private fun label(use: PieceUse): String {
        var said = ""
        compose.setContent { PocketStudioTheme { said = use.label() } }
        compose.waitForIdle()
        return said
    }

    @Test
    fun controlAPadOfPageAIsNamed() = assertEquals("Pad A5 du Live", label(PieceUse(PieceUse.PAD, pad = 4)))

    @Test
    fun aPadOfPageBIsCalledByTheNameItsScreenGives() {
        assertEquals("B2", padName(17))
        assertEquals("Pad B2 du Live", label(PieceUse(PieceUse.PAD, pad = 17)))
    }
}
