package com.pocketstudio.app.nav

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot REP-MIX, T12-45: « Autres fichiers » says, before it is touched, that it leads to « Piste par piste ». */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp")
class RepMixOtherFilesTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    @Test
    fun theSendPageSaysItLeadsToTheTracks() {
        h.start(simple = true)
        compose.onNodeWithTag("tab_simple_Envoyer").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("share_other_where", useUnmergedTree = true).assertTextContains("Piste par piste", substring = true)
    }
}
