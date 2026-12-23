package com.pocketstudio.app.live

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audit.CutWords
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** V1-189: the mode's badge in the Live's bar, as on the other screens. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class C18t38ModeTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() {
        RuntimeEnvironment.setFontScale(1f)
        SettingsStore.update(app) { it.copy(simpleMode = false) }
    }

    private fun show() = compose.setContent {
        PocketStudioTheme { LiveScreen(LiveScreenUi(Project(drums = DrumPattern().toggle(0, 0)).sanitized(), LiveState.on(0), clock = 468, playing = true), LiveActions()) }
    }

    private fun badgeInTheBar(font: Float = 1f, whole: String = "live_top_bar") {
        RuntimeEnvironment.setFontScale(font)
        show()
        val bar = compose.onNodeWithTag("live_top_bar").getBoundsInRoot()
        val badge = compose.onNodeWithTag("top_mode").assertIsDisplayed().getBoundsInRoot()
        assertTrue("$badge in $bar", badge.left >= bar.left && badge.right <= bar.right + 0.5.dp && badge.top >= bar.top - 0.5.dp && badge.bottom <= bar.bottom + 0.5.dp)
        for (tag in listOf("live_title", "live_play", "live_tempo", "live_counter", "live_record", "live_back")) {
            val o = compose.onNodeWithTag(tag).assertIsDisplayed().getBoundsInRoot()
            assertTrue("$tag $o under the badge $badge", o.right <= badge.left + 0.5.dp || o.left >= badge.right - 0.5.dp || o.bottom <= badge.top + 0.5.dp || o.top >= badge.bottom - 0.5.dp)
        }
        assertEquals(emptyList<String>(), CutWords.under(compose, whole).map { it.toString() })
    }

    @Test fun theLiveShowsTheModeBadge() = badgeInTheBar()

    @Test fun theLiveShowsTheModeBadgeAt200() = badgeInTheBar(2f)

    @Test fun theLiveShowsTheModeBadgeAt130() = badgeInTheBar(1.3f)

    /** « Simple », the longer word (« Tempo », cut there before too, is LiveDock.kt's). */
    @Test fun theLiveShowsTheSimpleBadgeAt200() { SettingsStore.update(app) { it.copy(simpleMode = true) }; badgeInTheBar(2f, whole = "top_mode") }

    @Test @Config(qualifiers = "w316dp-h640dp-xxhdpi") fun theLiveShowsTheModeBadgeOnASmallPhone() = badgeInTheBar()

    @Test @Config(qualifiers = "w411dp-h891dp-xxhdpi") fun theLiveShowsTheModeBadgeOnABigPhone() = badgeInTheBar()

    @Test @Config(qualifiers = "w780dp-h360dp-land-xxhdpi") fun theLiveShowsTheModeBadgeLyingDown() = badgeInTheBar()

    /** Touched, it offers the two modes, as elsewhere; the Live stays open. */
    @Test
    fun theBadgeChangesTheMode() {
        SettingsStore.update(app) { it.copy(simpleMode = false) }
        show()
        compose.onNodeWithTag("top_mode").performClick()
        compose.onNodeWithTag("mode_switch").assertIsDisplayed()
        compose.onNodeWithTag("mode_card_simple").performClick()
        compose.waitForIdle()
        assertTrue("Simple chosen", SettingsStore.state.value.simpleMode)
        compose.onNodeWithTag("mode_switch").assertDoesNotExist()
        compose.onNodeWithTag("live_screen").assertExists()
    }
}
