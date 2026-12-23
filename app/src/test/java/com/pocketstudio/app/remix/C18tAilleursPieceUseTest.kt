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

/** C18T-AILLEURS L12: where a piece serves, said with the pad's own name. Red on the base. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class C18tAilleursPieceUseTest {
    @get:Rule
    val compose = createComposeRule()

    private fun label(use: PieceUse): String {
        var said = ""
        compose.setContent { PocketStudioTheme { said = use.label() } }
        compose.waitForIdle()
        return said
    }

    @Test
    fun controlAPadOfPageAIsNamed() = assertEquals("Pad 5", label(PieceUse(PieceUse.PAD, pad = 4)))

    @Test
    fun aPadOfPageBIsCalledByTheNameItsScreenGives() {
        assertEquals("B2", padName(17))
        assertEquals("Pad B2", label(PieceUse(PieceUse.PAD, pad = 17)))
    }
}
