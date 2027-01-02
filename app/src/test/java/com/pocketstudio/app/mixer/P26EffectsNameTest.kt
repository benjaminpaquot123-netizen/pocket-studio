package com.pocketstudio.app.mixer

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.nav.AppHarness
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot P-26, V2-280: « J'ouvre les effets de la mélodie et je lis « Pour : Mélodie ». » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h914dp-xhdpi")
class P26EffectsNameTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    /** The melody's page, its track renamed. */
    private fun theMelodysPage() {
        h.start(simple = false)
        val id = h.trackId("Lead")
        h.vm.renameTrack(id, "Mélodie")
        h.vm.selectTrack(id)
        compose.onNodeWithTag("tab_Sons").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("track_$id").performScrollTo().performClick()
        compose.waitForIdle()
    }

    @Test
    fun theEffectsWindowNamesTheTrack() {
        theMelodysPage()
        compose.onNodeWithTag("track_effects").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Effets · Mélodie").assertExists()
        // The window's own chip: the card of the page under it has one too.
        compose.onNode(hasTestTag("fx_category_suggested") and hasAnyAncestor(isDialog())).assertTextEquals("Pour : Mélodie")
    }

    @Test
    fun theCardUnderTheSoundNamesTheTrack() {
        theMelodysPage()
        compose.onNode(hasTestTag("fx_category_suggested")).assertTextEquals("Pour : Mélodie")
    }
}
