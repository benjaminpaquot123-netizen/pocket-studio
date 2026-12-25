package com.pocketstudio.app.session

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.copySceneTo
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * SEA-12 (reste): « Quand je compte les parties, le même nombre s'affiche sur tous les écrans. » The chords' strip
 * of Mon morceau counts different parts (9 for a song of 19 passages over 9 parts), as the share sheet (CS-8) does.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class Sea12ChordsStripPartCountTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun theStripHoldsTheDifferentPartsNotThePassages() {
        I18n.lang = Lang.FR
        var p = Project(drums = DrumPattern().toggle(0, 0)).sanitized()
        for (i in 1 until 9) p = p.copySceneTo(i)
        p = p.copy(song = (0 until 19).map { SongPart(it % 9, 1) }).sanitized()
        val strip = songChordsStrip(p, english = false)
        assertEquals("one entry per different part", 9, strip.size)
        assertEquals("its lines hold 9 parts", 9, sameChordsSizes(strip).sum())
    }

    @Test
    fun theHiddenCountAddsUpToTheDifferentParts() {
        I18n.lang = Lang.FR
        // 9 different parts, each with its own chords: 6 shown, « … et 3 autres parties » (6 + 3 = 9, never 19).
        val chords = (0 until 9).map { "P$it" to listOf("C$it") }
        compose.setContent { PocketStudioTheme { SongChordsStrip(sameChordsTogether(chords), sameChordsSizes(chords)) {} } }
        compose.onAllNodesWithText("et 3 autres parties", substring = true).assertCountEquals(1)
    }
}
