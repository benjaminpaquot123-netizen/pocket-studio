package com.pocketstudio.app.export

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.mixer.TargetPick
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * T12-04 (tri v25, seat Aa): « Dans la feuille Partager, les vérifications se lisent AVANT le bouton Partager. » A song
 * with a muted track, on a phone (about 500 dp between the app's bars): the warning is whole in sight when the page
 * opens, above « Partager », without a scroll (it was under the name, the length, the loop and the target, behind
 * « ↓ La suite »).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-hdpi", fontScale = 1.0f)
class T12ShareChecksBeforeShareTest {
    @get:Rule
    val compose = createComposeRule()

    private fun warningInSight(simple: Boolean) {
        I18n.lang = Lang.FR
        val ui = ShareSheetUi(
            name = "Trap", seconds = 178, parts = 26, checks = listOf(ShareCheck.Muted(listOf("Basse"))), projectName = "Trap",
            lufs = -13.0, exportLufs = -8.5, target = TargetPick.of(Project(style = "trap")), loop = LoopPick(8, LoopPick.BARS),
        )
        compose.setContent {
            PocketStudioTheme { Box(Modifier.fillMaxWidth().height(500.dp)) { ShareSheetContent(ui, ShareSheetActions(), page = true, simple = simple) } }
        }
        compose.waitForIdle()
        val warn = compose.onAllNodesWithTag("share_check_muted", useUnmergedTree = true).fetchSemanticsNodes().single()
        val go = compose.onAllNodesWithTag("share_go", useUnmergedTree = true).fetchSemanticsNodes().single()
        val seen = warn.boundsInRoot
        assertTrue("simple=$simple: the warning is whole in sight (${seen.height} of ${warn.size.height} px)",
            warn.size.height > 0 && seen.height >= warn.size.height - 1f)
        assertTrue("simple=$simple: the warning (${seen.bottom}) comes before « Partager » (${go.boundsInRoot.top})", seen.bottom <= go.boundsInRoot.top)
    }

    @Test
    fun theWarningIsReadBeforeShareInTheSimpleMode() = warningInSight(simple = true)

    @Test
    fun theWarningIsReadBeforeShareInPro() = warningInSight(simple = false)
}
