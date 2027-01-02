package com.pocketstudio.app.synth

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot REP-DEMO, V2-135: a long press on another track opens its menu and leaves mine chosen. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class RepDemoTrackBarTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val said = mutableListOf<String>()

    private fun bar() {
        compose.setContent {
            PocketStudioTheme {
                TrackBar(
                    TracksUi(
                        tracks = List(3) { InstrumentTrack(it, "Piste $it") }, selected = 0, scene = "A",
                        select = { said += "select $it" }, changeSound = { said += "track_menu_sound $it" }, sheet = { said += "track_menu_sheet $it" },
                        soundSettings = { said += "track_menu_settings $it" }, duplicate = { said += "track_duplicate $it" },
                        freeze = { said += "track_freeze $it" }, remove = { said += "track_delete $it" },
                    ),
                )
            }
        }
    }

    private fun hold(id: Int) {
        compose.onNodeWithTag("track_$id").performScrollTo().performTouchInput { longClick() }
        compose.waitForIdle()
    }

    /** « Appui long sur une autre piste, « Changer le son », je ferme : ma piste est toujours choisie. » (the bar's part) */
    @Test
    fun aLongPressOnAnotherTrackLeavesMineChosen() {
        bar()
        hold(1)
        compose.onNodeWithTag("track_menu_sound").assertIsDisplayed()
        assertEquals("nothing chosen by the press", emptyList<String>(), said)
    }

    /** Each entry of the menu acts on the track held, not on the chosen one. */
    @Test
    fun everyEntryActsOnTheTrackHeld() {
        bar()
        listOf("track_menu_sound", "track_menu_sheet", "track_menu_settings", "track_duplicate", "track_freeze").forEach { entry ->
            hold(1)
            said.clear()
            compose.onNodeWithTag(entry).performScrollTo().performClick()
            compose.waitForIdle()
            assertEquals(entry, listOf("$entry 1"), said.toList())
        }
    }
}
