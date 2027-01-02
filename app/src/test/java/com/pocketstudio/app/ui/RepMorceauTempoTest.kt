package com.pocketstudio.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.model.TempoLead
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * - T15-Hb2: « La feuille Tempo ne bouge pas sous le doigt pendant que je règle. »
 * - T12-30: « Quand je tape un 4e chiffre au tempo, l'appli me dit qu'il est trop grand. »
 */
@RunWith(RobolectricTestRunner::class)
class RepMorceauTempoTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var bpm by mutableDoubleStateOf(120.0)

    @After
    fun french() { I18n.lang = Lang.FR }

    private fun node(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode()

    // Keys never pressed in these tests: a pressed key shrinks for a moment (pressScale), its own feedback.
    private val still = listOf("tempo_close", "tempo_display", "tempo_range", "tempo_minus", "tempo_plus", "tempo_preset_120", "tempo_key_3", "tempo_key_ok", "tempo_tap")

    private fun places() = still.associateWith { node(it).boundsInWindow.run { top to left } }.filterKeys { it != "tempo_display" } +
        ("tempo_display top" to (node("tempo_display").boundsInWindow.top to 0f))

    private fun open(lead: TempoLead? = null) {
        compose.setContent {
            PocketStudioTheme { TempoSheet(bpm, TempoActions(set = { bpm = it }, lead = lead, backToLead = { bpm = lead!!.bpm }), onClose = {}) }
        }
        settle()
    }

    private fun settle() {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitForIdle()
    }

    private fun touch(tag: String) {
        compose.onNodeWithTag(tag, useUnmergedTree = true).performClick()
        settle()
    }

    private fun setsWithoutMoving(lead: TempoLead?) {
        open(lead)
        val before = places()
        for (tag in listOf("tempo_plus", "tempo_plus", "tempo_minus", "tempo_minus", "tempo_half", "tempo_double", "tempo_minus", "tempo_plus")) {
            touch(tag)
            assertEquals("after $tag ($bpm)", before, places())
        }
    }

    @Test
    @Config(qualifiers = "w360dp-h780dp-xxhdpi")
    fun settingTheTempoKeepsTheSheetStill() = setsWithoutMoving(null)

    @Test
    @Config(qualifiers = "w360dp-h780dp-xxhdpi")
    fun leavingTheSoundsTempoKeepsTheSheetStill() = setsWithoutMoving(TempoLead("Boucle", 120.0))

    @Test
    @Config(qualifiers = "w780dp-h360dp-xxhdpi")
    fun lyingDownTooTheSheetStaysStill() = setsWithoutMoving(TempoLead("Boucle", 120.0))

    @Test
    @Config(qualifiers = "w360dp-h780dp-xxhdpi")
    fun theWayBackIsNotOfferedAtTheSoundsOwnTempo() {
        open(TempoLead("Boucle", 120.0))
        compose.onNodeWithTag("tempo_back_to_lead").assertDoesNotExist()
        touch("tempo_plus")
        compose.onNodeWithTag("tempo_back_to_lead").assertExists()
        touch("tempo_back_to_lead")
        assertEquals(120.0, bpm, 0.0)
        compose.onNodeWithTag("tempo_back_to_lead").assertDoesNotExist()
    }

    private fun range() = node("tempo_range").config.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text }.orEmpty()

    @Test
    @Config(qualifiers = "w360dp-h780dp-xxhdpi")
    fun aFourthFigureIsSaidTooBig() {
        open()
        val usual = range()
        listOf(1, 2, 8).forEach { touch("tempo_key_$it") }
        assertEquals("three figures say nothing", usual, range())
        val before = places()
        touch("tempo_key_0")
        assertTrue("« ${range()} »", "1280" in range() && "300" in range() && "trop grand" in range())
        assertEquals("saying it moves nothing", before, places())
        // The three figures stay, and OK still takes them.
        assertEquals("128", node("tempo_display").config.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text })
        touch("tempo_key_erase")
        assertEquals(usual, range())
        assertFalse("trop grand" in range())
    }

    @Test
    @Config(qualifiers = "w360dp-h780dp-xxhdpi")
    fun theFourthFigureMovesNothingInAnyLanguage() {
        val lang = androidx.compose.runtime.mutableStateOf(Lang.FR)
        compose.setContent {
            val l = lang.value
            androidx.compose.runtime.key(l) { PocketStudioTheme { TempoSheet(120.0, TempoActions(), onClose = {}) } }
        }
        val moved = Lang.entries.mapNotNull { l ->
            I18n.lang = l
            lang.value = l
            settle()
            listOf(9, 9, 9).forEach { touch("tempo_key_$it") }
            val before = places()
            touch("tempo_key_9")
            val said = "9999" in range()
            if (said && before == places()) null else "$l « ${range()} »"
        }
        assertEquals(emptyList<String>(), moved)
    }
}
