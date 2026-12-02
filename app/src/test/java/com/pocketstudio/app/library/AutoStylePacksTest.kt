package com.pocketstudio.app.library

import android.app.Application
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.PackEntry
import com.pocketstudio.model.PackIndex
import com.pocketstudio.model.PackManifest
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot SONS-D-OFFICE, D2: « Je choisis un style dans l'assistant : ses sons lourds (instrument) se téléchargent tout seuls,
 * je vois l'avancement, et en attendant ça joue quand même. » Sans réseau, la carte reste.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h2400dp")
class AutoStylePacksTest {
    @get:Rule
    val compose = createComposeRule()
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val lofi = StarterWizard.STYLES.first { it.id == "lofi" }
    private fun entry(id: String) = PackEntry(id, "Pack $id", "$id.zip", "a".repeat(64), 1_200_000, 60)

    @Before
    fun on() {
        AutoStylePacks.reset()
        AutoStylePacks.on = true
    }

    @After
    fun off() {
        AutoStylePacks.reset()
        AutoStylePacks.on = false
    }

    @Test
    fun choosingAStyleFetchesItsMissingPacksOnItsOwn() {
        val vm = SoundLibraryViewModel(app)
        vm.openWizard()
        vm.chooseStyle(lofi.id)
        vm.stopPreview()
        val index = PackIndex(lofi.packs.map(::entry))
        // One pack already on the phone: never fetched again.
        val here = lofi.packs.first()
        val asked = mutableListOf<String>()
        compose.setContent {
            val ui by vm.wizard.collectAsState()
            PocketStudioTheme { WizardScreen(ui, PacksUi(IndexState.Ready(index), listOf(PackManifest(here, "Pack $here"))), null, WizardActions(download = { asked += it })) }
        }
        compose.waitForIdle()
        assertEquals(lofi.packs.drop(1).toSet(), asked.toSet())
        // The heavy one (the style's piano) is among them.
        assertTrue(asked.toString(), asked.any { it.startsWith("instrument_") })
        // No network: nothing came, the card and its button stay.
        compose.onNodeWithTag("wizard_style_packs").assertExists()
        compose.onNodeWithTag("wizard_style_packs_download").assertExists()
    }

    @Test
    fun oneTryPerStyleNoLoopWithNoNetwork() {
        val missing = lofi.packs.map(::entry)
        assertEquals(missing, AutoStylePacks.take(lofi, missing, emptySet()))
        // The download failed (no network): the card stays, nothing is fetched again by itself.
        assertEquals(emptyList<PackEntry>(), AutoStylePacks.take(lofi, missing, emptySet()))
        // One already downloading is not asked twice.
        val pop = StarterWizard.STYLES.first { it.id == "pop" }
        val popMissing = pop.packs.map(::entry)
        assertEquals(popMissing.drop(1), AutoStylePacks.take(pop, popMissing, setOf(popMissing.first().id)))
    }

    @Test
    fun offInTestsUnlessAsked() {
        AutoStylePacks.reset()
        AutoStylePacks.on = AutoStylePacks.default
        assertFalse(AutoStylePacks.on)
        assertEquals(emptyList<PackEntry>(), AutoStylePacks.take(lofi, lofi.packs.map(::entry), emptySet()))
    }

    /** Fresh review: the app's default sounds (version 0) never hide the whole pack from the card nor from the auto download. */
    @Test
    fun theAppsDefaultSoundsStillLeaveTheWholePackToFetch() {
        val catalogue = lofi.packs.map(::entry)
        val defaults = lofi.packs.map { PackManifest(it, it, version = 0) }
        assertEquals(lofi.packs, missingStylePacks(lofi, catalogue, defaults).map { it.id })
        val real = lofi.packs.map { PackManifest(it, it) }
        assertEquals(emptyList<PackEntry>(), missingStylePacks(lofi, catalogue, real))
    }
}
