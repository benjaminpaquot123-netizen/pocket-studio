package com.pocketstudio.app.export

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.assertIsDisplayed
import com.pocketstudio.app.WhatPlaysTest
import com.pocketstudio.app.session.songChordsStrip
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * SEA-12 (guard, not reproduced): the share sheet counts the distinct parts, as the song screen's
 * list does; the rows (a part played again) are said as « passages », never as parts.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h1600dp-xxhdpi")
class Divers1PartsCountTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun theSongScreenAndTheShareSheetCountTheSameParts() {
        val p = WhatPlaysTest.wizard("jump_up")
        val distinct = p.song.map { it.scene }.distinct().size
        assertEquals(distinct, songChordsStrip(p, false).size)
        assertTrue("the song repeats parts", p.song.size > distinct)
        compose.setContent {
            PocketStudioTheme { ShareSheetContent(ShareSheetUi("Mon tube", seconds = 180, parts = distinct, rows = p.song.size, checks = emptyList()), ShareSheetActions()) }
        }
        compose.onNodeWithText("$distinct parties différentes", substring = true).assertIsDisplayed()
        assertTrue(compose.onAllNodesWithText("${p.song.size} parties", substring = true).fetchSemanticsNodes().isEmpty())
    }
}
