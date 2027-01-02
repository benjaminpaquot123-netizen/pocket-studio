package com.pocketstudio.app.nav

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.app.ui.withinGestures
import com.pocketstudio.model.SongPart
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Phase 36 in the whole app: every space opens what it holds, nothing the seven tabs had is
 * lost, the Mode simple shows the same project in four tabs and everyday words (switching never
 * changes it), « Mon premier morceau » is in the Guide (G5), and « ? »
 * labels the screen.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
@com.pocketstudio.app.GardeTransverse
class SpacesTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @org.junit.After
    fun everydayWordsOff() = h.finish()

    private fun tap(tag: String) {
        val node = compose.onNodeWithTag(tag)
        // Below the fold (the welcome's last choices): scrolled to first, as a finger would.
        if (!node.isDisplayed()) node.performScrollTo()
        node.performClick()
        compose.waitForIdle()
    }

    @Test
    fun eachSpaceOpensWhatItHolds() {
        h.start()
        // Structure: the timeline, the parts a switch away (with what the Morceau tab had).
        compose.onNodeWithTag("timeline_screen").assertIsDisplayed()
        tap("structure_parts")
        compose.onNodeWithTag("session").assertIsDisplayed()
        compose.onNodeWithTag("part_play_0").assertIsDisplayed()
        compose.onNodeWithTag("open_live").assertDoesNotExist()
        tap("structure_timeline")
        compose.onNodeWithTag("timeline_screen").assertIsDisplayed()
        // Sons: the drums at first, a chip per track; the editors behind each.
        tap("tab_Sons")
        compose.onNodeWithTag("rhythm").assertIsDisplayed()
        tap("sons_Acide")
        compose.onNodeWithTag("acid").assertIsDisplayed()
        tap("track_${h.trackId("Lead")}")
        compose.onNodeWithTag("synth").assertIsDisplayed()
        assertEquals(h.trackId("Lead"), h.vm.selectedTrack.value)
        tap("sons_Audio")
        compose.onNodeWithTag("audio_page_0").assertIsDisplayed()
        // Mix: the console, a sheet per strip.
        tap("tab_Mix")
        compose.onNodeWithTag("console").assertIsDisplayed()
        tap("strip_more_0")
        compose.onNodeWithTag("strip_sheet").assertExists()
        compose.onNodeWithTag("strip_moves_0").assertExists()
        tap("strip_sheet_close")
        // Live, then back where it was opened from.
        tap("tab_Live")
        compose.onNodeWithTag("live_screen").assertIsDisplayed()
        tap("live_back")
        compose.onNodeWithTag("console").assertIsDisplayed()
        // Plus: the list, a page, back.
        tap("tab_Plus")
        compose.onNodeWithTag("plus").assertIsDisplayed()
        tap("tool_Reglages")
        compose.onNodeWithTag("settings").assertIsDisplayed()
        tap("plus_back")
        listOf("plus_projects", "tool_Aide", "plus_missions", "plus_glossary", "plus_mode", "tool_Midi", "tool_Latence", "tool_Fond", "tool_Son", "tool_Recette")
            .forEach { compose.onNodeWithTag(it).assertExists() }
    }

    @Test
    fun sonsOpensAgainOnTheLastEditor() {
        h.start()
        tap("tab_Sons")
        tap("sons_Acide")
        tap("tab_Mix")
        tap("tab_Sons")
        compose.onNodeWithTag("acid").assertIsDisplayed()
        compose.onNodeWithTag("sons_Acide").assertIsSelected()
        // Kept on the phone too: the next start opens there.
        assertEquals(com.pocketstudio.app.ui.AppTab.Acide, com.pocketstudio.app.ui.NavPrefs(h.app).lastSons)
    }

    @Test
    fun theTimelinesTrackNamesOpenTheirSounds() {
        h.start()
        tap("timeline_name_${SongPart.ACID}")
        compose.onNodeWithTag("acid_sound_sheet").assertExists()
        tap("acid_sound_close")
        tap("timeline_name_${h.inst("Lead")}")
        compose.onNodeWithTag("sound_chooser").assertExists()
        compose.onNodeWithTag("sound_chooser_title").assertTextContains("Lead", substring = true)
    }

    @Test
    fun theSimpleModeHasFiveTabsInEverydayWords() {
        h.start(simple = true)
        listOf("Morceau", "Rythme", "Clavier", "Mix", "Envoyer").forEach { compose.onNodeWithTag("tab_simple_$it").assertIsDisplayed() }
        compose.onNodeWithTag("tab_Structure").assertDoesNotExist()
        // Mon morceau: the parts and « Mes pistes ». Remplacé par DIALOG-24: the « Lead » keeps its name
        // in both modes (it was shown « Mélodie » in the Mode simple).
        compose.onNodeWithTag("simple_tracks").assertExists()
        compose.onNodeWithTag("simple_track_${h.inst("Lead")}").assertTextContains("Lead", substring = true)
        // No ⤴ twice: « Envoyer » is a tab, the rest is in « ⋯ », once, at the thumb (MISC-07, principle 14).
        compose.onNodeWithTag("top_share").assertDoesNotExist()
        compose.onNodeWithTag("thumb_share").assertDoesNotExist()
        compose.onNodeWithTag("top_more").assertDoesNotExist()
        compose.onNodeWithTag("thumb_more").assertIsDisplayed()
        for (t in listOf("Morceau", "Rythme", "Clavier", "Mix", "Envoyer")) {
            tap("tab_simple_$t")
            // Remplacé par DIALOG-24: « Lead » left the list, a track's name is the same in both modes.
            for (jargon in listOf("303", "Quantifier")) {
                // « Acid 303 » is the 303's name (Benjamin, 2026-10-29), shown in the Mode simple too: a bare « 303 » is the jargon.
                val found = compose.onAllNodes(hasText(jargon, substring = true), useUnmergedTree = true).fetchSemanticsNodes()
                    .filter { n -> (n.config.getOrElseNullable(androidx.compose.ui.semantics.SemanticsProperties.Text) { null } ?: emptyList()).any { it.text.replace("Acid 303", "").contains(jargon) } }
                assertTrue("« $jargon » on $t: ${found.map { it.config }}", found.isEmpty())
            }
        }
        // Envoyer is the « Fini ? » page itself.
        compose.onNodeWithTag("share_sheet").assertIsDisplayed()
        compose.onNodeWithTag("share_go").assertExists()
        compose.onNodeWithTag("share_close").assertDoesNotExist()
    }

    @Test
    fun theSimpleModesKeyActionsAreShort() {
        h.start(simple = true)
        val lead = h.trackId("Lead")
        val lib = com.pocketstudio.model.SoundLibrary.SYNTH
        val before = h.vm.project.value.tracks.first { it.id == lead }.synth
        val current = com.pocketstudio.model.SoundLibrary.synthNameOf(before, lib)
        val family = lib.firstOrNull { it.name == current }?.category ?: com.pocketstudio.model.SoundCategories.SYNTH.first()
        val pick = lib.indexOfFirst { it.category == family && it.name != current }
        compose.withinGestures("Changer le son de la mélodie (Mode simple)", 2) {
            tap("simple_track_${h.inst("Lead")}")
            tap("synth_sounds_$pick")
        }
        compose.withinGestures("Enregistrer ma mélodie (Mode simple)", 2) {
            tap("tab_simple_Clavier")
            tap("record_start")
        }
        assertTrue(h.vm.recording.value)
        h.vm.recordTake(com.pocketstudio.app.record.TakeSource.KEYS)
        compose.waitForIdle()
        // Audit ultra round 2 (n° 17): « ✓ Nouveau son : … · Annuler » said over the bottom of the page goes after 6 s.
        h.vm.dismissDone()
        compose.waitForIdle()
        compose.withinGestures("Partager (Mode simple)", 2) {
            tap("tab_simple_Envoyer")
            tap("share_go")
        }
        assertTrue(h.vm.export.value.sharing)
    }

    @Test
    fun switchingModesNeverChangesTheProject() {
        h.start()
        val before = h.vm.project.value
        tap("tab_Plus")
        // Tour 6, N17: the entry asks (« Mode de ce projet »), the card answers.
        tap("plus_mode")
        tap("mode_card_simple")
        assertTrue(SettingsStore.state.value.simpleMode)
        compose.onNodeWithTag("tab_simple_Morceau").assertIsDisplayed()
        assertEquals(before, h.vm.project.value)
        // Back with « ⋯ › Mode complet »: the same project, nothing to undo.
        tap("thumb_more")
        tap("plus_mode")
        tap("mode_card_pro")
        assertFalse(SettingsStore.state.value.simpleMode)
        compose.onNodeWithTag("tab_Structure").assertIsDisplayed()
        assertEquals(before, h.vm.project.value)
        assertFalse(h.vm.session.canUndo.value && h.vm.project.value != before)
        // And from Réglages.
        tap("tab_Plus")
        tap("tool_Reglages")
        tap("mode_simple")
        assertTrue(SettingsStore.state.value.simpleMode)
        assertEquals(before, h.vm.project.value)
        // Owner (2026-10-29): the change is the project's own, kept with it.
        assertEquals(true, com.pocketstudio.app.settings.ProjectModes.of(h.app, h.vm.projectId))
        // And from the top bar's chip: its window says what changes, the other card switches.
        compose.onNodeWithTag("top_mode_text", useUnmergedTree = true).assertTextEquals("Simple")
        tap("top_mode")
        compose.onNodeWithText("Ton morceau ne change pas : seuls les écrans et les mots changent. Il garde le mode choisi.").assertExists()
        tap("mode_card_pro")
        assertFalse(SettingsStore.state.value.simpleMode)
        compose.onNodeWithTag("mode_switch").assertDoesNotExist()
        compose.onNodeWithTag("top_mode_text", useUnmergedTree = true).assertTextEquals("Pro")
        assertEquals(false, com.pocketstudio.app.settings.ProjectModes.of(h.app, h.vm.projectId))
        assertEquals(before, h.vm.project.value)
    }

    /**
     * Owner (2026-10-29): the welcome no longer lights a mode beforehand; each way to start asks
     * « Simple ou Pro ? », its Retour back on the welcome. « J'apprends »: the mode is the
     * tutorial's level, not asked twice. « Plus tard » keeps the Mode simple of a first launch.
     */
    @Test
    fun theFirstLaunchAsksSimpleOrProForEachWayToStart() {
        h.start(firstLaunch = true)
        compose.onNodeWithTag("welcome").assertExists()
        compose.onNodeWithTag("welcome_mode").assertDoesNotExist()
        assertTrue(SettingsStore.state.value.simpleMode)
        tap("welcome_empty")
        compose.onNodeWithTag("mode_step").assertExists()
        // Nothing marked: no choice was made yet on this phone.
        compose.onNodeWithTag("mode_mark", useUnmergedTree = true).assertDoesNotExist()
        tap("mode_step_back")
        compose.onNodeWithTag("welcome").assertExists()
        assertFalse(SettingsStore.state.value.guideSeen)
        tap("welcome_learn")
        compose.onNodeWithText("Avec le tuto Simple").assertExists()
        tap("mode_card_pro")
        assertFalse(SettingsStore.state.value.simpleMode)
        compose.onNodeWithTag("tuto_chooser").assertExists()
        compose.onNodeWithTag("tuto_level_easy").assertDoesNotExist()
        compose.onNodeWithTag("tuto_level_pro").assertDoesNotExist()
        assertEquals(false, com.pocketstudio.app.settings.ProjectModes.last(h.app))
        assertTrue(SettingsStore.state.value.guideSeen)
    }

    @Test
    fun theFirstLaunchLaterStaysInTheModeSimple() {
        h.start(firstLaunch = true)
        compose.onNodeWithTag("welcome_later").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("tab_simple_Morceau").assertIsDisplayed()
        compose.onNodeWithTag("top_mode_text", useUnmergedTree = true).assertTextEquals("Simple")
        assertTrue(SettingsStore.state.value.guideSeen)
    }

    @Test
    fun theQuestionMarkLabelsTheScreenOneTouchOnOneTouchOff() {
        h.start()
        compose.onNodeWithTag("help_labels").assertDoesNotExist()
        tap("help_labels_button")
        compose.onNodeWithTag("help_labels").assertExists()
        assertTrue(compose.onAllNodes(hasText("Ordre des parties"), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty())
        assertTrue(compose.onAllNodes(hasText("Jouer d'une partie"), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty())
        tap("help_labels_button")
        compose.onNodeWithTag("help_labels").assertDoesNotExist()
        // « Masquer les étiquettes » too.
        tap("help_labels_button")
        tap("help_labels_hide")
        assertEquals(0, compose.onAllNodesWithTag("help_labels").fetchSemanticsNodes().size)
    }
}

/** Phase 36: the space shown and the Structure view come back after the process is killed (saved instance state). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class SpacesRestoreTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @org.junit.After
    fun back() {
        SettingsStore.forgetForTests()
        com.pocketstudio.model.i18n.I18n.everyday = false
    }

    @Test
    fun theSpaceAndTheViewSurviveARestore() {
        val h = AppHarness(compose)
        val restore = androidx.compose.ui.test.junit4.StateRestorationTester(compose)
        h.start(restore = restore)
        compose.onNodeWithTag("structure_parts").performClick()
        compose.onNodeWithTag("tab_Mix").performClick()
        compose.waitForIdle()
        restore.emulateSavedInstanceStateRestore()
        compose.waitForIdle()
        compose.onNodeWithTag("console").assertIsDisplayed()
        compose.onNodeWithTag("tab_Structure").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("session").assertIsDisplayed()
    }
}
