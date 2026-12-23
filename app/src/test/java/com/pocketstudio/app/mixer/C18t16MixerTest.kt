package com.pocketstudio.app.mixer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.ExportUi
import com.pocketstudio.app.rhythm.ExportWhat
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.Insert
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** V1-122, V1-215, V1-246: the Mix's general volume, a strip's « Centre », the tab's name in Mode simple. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class C18t16MixerTest {
    @get:Rule val compose = createComposeRule()

    @After
    fun forget() = SettingsStore.forgetForTests()

    private fun mix() {
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.fillMaxSize()) {
                    MixerScreen(
                        Project().mixer.channels, { FloatArray(NativeEngine.METERS) }, MixerActions(),
                        automation = AutomationUi(lanes = listOf(AutomationLane(AutoTarget(AutoTarget.VOLUME, 0)))),
                    )
                }
            }
        }
        compose.waitForIdle()
    }

    /** V1-122 (seat Ic #4): « Le volume général du Mix ne se voit pas tant que les courbes ne sont pas repliées. » */
    @Test
    fun theGeneralVolumeIsInSightWhenTheMixOpens() {
        mix()
        compose.onNodeWithTag("master_gain").assertIsDisplayed()
    }

    /** The same, lying down: the second column starts with it, not with the curves. */
    @Test
    @Config(qualifiers = "w891dp-h411dp-land")
    fun theGeneralVolumeIsInSightLyingDown() {
        mix()
        compose.onNodeWithTag("master_gain").assertIsDisplayed()
    }

    /** V1-215 (seat Bf #25): one touch on a visible « Centre » puts the pan back in the middle. */
    @Test
    fun aVisibleCentreButtonPutsThePanBack() {
        val pans = mutableListOf<Pair<Int, Float>>()
        val channels = Project().mixer.channels.mapIndexed { i, c -> if (i == 0) c.copy(pan = 0.6f) else c }
        compose.setContent {
            PocketStudioTheme {
                MixerScreen(channels, { FloatArray(NativeEngine.METERS) }, MixerActions(setPan = { c, v -> pans += c to v }))
            }
        }
        compose.onNodeWithTag("strip_more_0").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("sheet_pan_center_0").assertIsDisplayed().assertHeightIsAtLeast(48.dp).assertTextContains("Centre").performClick()
        compose.waitForIdle()
        assertEquals(listOf(0 to 0f), pans)
    }

    private fun texts(): List<String> =
        compose.onAllNodes(SemanticsMatcher("any text") { true }, useUnmergedTree = true).fetchSemanticsNodes()
            .flatMap { it.config.getOrNull(SemanticsProperties.Text).orEmpty() }.map { it.text }

    private fun exportTexts(simple: Boolean, hasSong: Boolean): List<String> {
        SettingsStore.update(ApplicationProvider.getApplicationContext()) { it.copy(simpleMode = simple) }
        compose.setContent { PocketStudioTheme { ExportCard(ExportUi(what = ExportWhat.Song), MixerActions(), hasSong = hasSong) } }
        compose.waitForIdle()
        return texts()
    }

    private fun namesTheSimpleTab(said: List<String>) {
        assertEquals("no tab is called « Structure » in Mode simple", emptyList<String>(), said.filter { "Structure" in it })
        assertTrue("the tab by its name on screen: $said", said.any { "Mon morceau" in it })
    }

    /** V1-246 (seat Hb #68). */
    @Test
    fun theSimpleModeNamesItsOwnTab() = namesTheSimpleTab(exportTexts(simple = true, hasSong = true))

    @Test
    fun theSimpleModeNamesItsOwnTabForAnEmptySong() = namesTheSimpleTab(exportTexts(simple = true, hasSong = false))

    /** The Mode complet keeps the name of its own tab. */
    @Test
    fun theFullModeStillSaysStructure() = assertTrue(exportTexts(simple = false, hasSong = true).any { "Structure" in it })

    /** The Mix is open; « Ce qui joue » then sends to the master. */
    private fun sentToTheMaster(remix: Boolean, master: List<Insert> = List(Mixer.INSERTS) { Insert() }) {
        var focus by mutableStateOf<Where?>(null)
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.fillMaxSize()) {
                    MixerScreen(
                        Project().mixer.channels, { FloatArray(NativeEngine.METERS) }, MixerActions(), master = master, masterDb = -3f,
                        songTracks = if (remix) ({ Box(Modifier.fillMaxWidth().height(1200.dp)) }) else null, focus = focus,
                    )
                }
            }
        }
        compose.waitForIdle()
        focus = Where.Master
        compose.waitForIdle()
    }

    /** « Ce qui joue » › « Volume général » lands on the volume, now in its own card. */
    @Test
    @Config(qualifiers = "w360dp-h640dp")
    fun whatPlaysLandsOnTheGeneralVolume() {
        sentToTheMaster(remix = false)
        compose.onNodeWithTag("master_gain").assertIsDisplayed()
    }

    @Test
    fun whatPlaysLandsOnTheGeneralVolumeOfARemix() {
        sentToTheMaster(remix = true)
        compose.onNodeWithTag("master_gain").assertIsDisplayed()
    }

    /** A remix whose master has an effect: the card that holds it, far under the volume, is the one shown. */
    @Test
    fun whatPlaysStillLandsOnARemixsMasterEffects() {
        sentToTheMaster(remix = true, master = Mixer.sanitizeInserts(listOf(Insert.of(EffectType.CHORUS))))
        compose.onNodeWithTag("master_effects").assertIsDisplayed()
    }
}
