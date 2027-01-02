package com.pocketstudio.app.synth

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.pocketstudio.app.audit.CutWords
import com.pocketstudio.app.rhythm.ArpUi
import com.pocketstudio.app.rhythm.PlayUi
import com.pocketstudio.model.i18n.percent
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** C18T-92 (C18-morceau-34, the arpeggio's part): « Longueur des notes » says the nearest percent, written and read aloud, whole at 100 and 200 %. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class C18t92NoteLengthTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @After
    fun tearDown() = RuntimeEnvironment.setFontScale(1f)

    private var gate by mutableStateOf(0.5f)

    private fun check(fontScale: Float) {
        RuntimeEnvironment.setFontScale(fontScale)
        compose.setContent {
            PocketStudioTheme { Box(Modifier.testTag("panel")) { PlayPanel(PlayUi(arp = ArpUi(on = true, gate = gate)), PlayActions()) } }
        }
        val slider = hasContentDescription(tr("Longueur des notes")) and SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo)
        for ((value, said) in listOf(0.296f to 30, 0.999f to 100, 0.5f to 50, 0.054f to 5, 1f to 100)) {
            gate = value
            compose.waitForIdle()
            assertEquals("read aloud at $value", percent(said), compose.onNode(slider).fetchSemanticsNode().config.getOrNull(SemanticsProperties.StateDescription))
            compose.onNodeWithText(percent(said)).assertIsDisplayed()
            val cut = CutWords.under(compose, "panel").filter { tr("Longueur des notes") in it.text || percent(said) in it.text }
            assertEquals("whole at $value", emptyList<Any>(), cut)
        }
    }

    @Test fun theNearestPercentAt100() = check(1f)

    @Test fun theNearestPercentAt200() = check(2f)
}
