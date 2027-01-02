package com.pocketstudio.app.session

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.assertTextContains
import com.pocketstudio.app.help.Glossary
import com.pocketstudio.app.mixer.WhatPlaysContent
import com.pocketstudio.app.mixer.whoPlaysWhere
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.renameScene
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot F38-B, DIALOG-140: « Quand je lis l'aide « Morceau » en Simple, elle décrit ce que je vois (et « Ce qui joue »
 * montre qui joue où). »
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h640dp")
class F38BSongHelpTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun theSimpleHelpSaysWhatIsShown() {
        val simple = Glossary.songFor(true).text
        // The Mode simple has no timeline: its help must not send there, and it names the button it shows.
        assertFalse(simple, simple.contains("ligne du temps"))
        assertTrue(simple, simple.contains("Ce qui joue"))
        assertEquals(Glossary.SONG, Glossary.songFor(false))
    }

    @Test
    fun whatPlaysSaysWhoPlaysWhere() {
        val p = Project(drums = DrumPattern(steps = 16).toggle(0, 0)).sanitized().renameScene(0, "Refrain")
            .let { it.copy(song = listOf(SongPart(0), SongPart(0, muted = setOf(SongPart.DRUMS)))).sanitized() }
        val who = whoPlaysWhere(p)
        assertEquals(2, who.size)
        assertTrue(who.toString(), who[0].first.contains("Refrain") && "Batterie" in who[0].second)
        assertFalse(who.toString(), "Batterie" in who[1].second)
        compose.setContent { PocketStudioTheme { WhatPlaysContent(emptyList(), null, null, emptyList(), {}, {}, {}, who = who) } }
        compose.onNodeWithTag("what_plays_who_0").assertTextContains("Batterie", substring = true)
    }
}
