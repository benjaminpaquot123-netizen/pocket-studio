package com.pocketstudio.app.session

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.i18n.percent
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** C18T-36, V1-132: « Je bouge le volume du pad : son pourcentage s'affiche à côté. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class C18t36LivePadsTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun thePadsVolumeIsWrittenBesideItsName() {
        var clip by mutableStateOf(LiveClip("a.wav", "Batterie", 4))
        compose.setContent {
            PocketStudioTheme { LivePadsCard(LivePadsUi(LivePads(8).with(0, clip), List(8) { 0 }, editing = 0), LivePadsActions()) }
        }
        fun written() = compose.onNodeWithTag("live_pad_volume_value").fetchSemanticsNode().config[SemanticsProperties.Text].single().text
        assertEquals(percent(100), written())
        clip = clip.copy(gain = 0.5f)
        compose.waitForIdle()
        assertEquals(percent(50), written())
    }
}
