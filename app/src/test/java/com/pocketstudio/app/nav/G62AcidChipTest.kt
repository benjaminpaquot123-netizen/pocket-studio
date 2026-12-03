package com.pocketstudio.app.nav

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * T11-APP G6-2: « Acid 303 » is a chip of Sons only when the song has a 303 that plays, as in
 * MES PISTES and the Mix (acidPlays); « + Piste » adds one.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class G62AcidChipTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    private fun openSons() {
        compose.onNodeWithTag("tab_Sons").performClick()
        compose.waitForIdle()
    }

    @Test
    fun aSongWithoutA303ShowsNoAcidChip() {
        h.start { session.edit { it.copy(acid = com.pocketstudio.model.AcidPattern()) }; toggleHit(0, 0) }
        openSons()
        compose.onNodeWithTag("sons_Rythme").assertExists()
        compose.onNodeWithTag("sons_Acide").assertDoesNotExist()
    }

    @Test
    fun aSongWithA303ShowsItsChip() {
        h.start()
        openSons()
        compose.onNodeWithTag("sons_Acide").assertExists()
    }
}
