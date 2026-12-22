package com.pocketstudio.app.mixer

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** CHERCHE-18, zone « morceau »: one send, one number, in the whole effects box. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class Cherche18MorceauSendWordsTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    /** A send a finger left at 0.288 reads 29 %, as in « Réglé aussi sur ce son » and « Ce qui joue ». */
    @Test
    fun aSendOfTwentyNineReadsTwentyNine() {
        compose.setContent { PocketStudioTheme { Column { SendSliders(0, listOf(0.288f, 0.568f), MixerActions()) } } }
        compose.waitForIdle()
        val texts = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true).fetchSemanticsNodes()
            .flatMap { n -> n.config.getOrNull(SemanticsProperties.Text)!!.map { it.text } }
        assertTrue("29 % and 57 % read $texts", texts.any { it.startsWith("29") } && texts.any { it.startsWith("57") })
    }
}
