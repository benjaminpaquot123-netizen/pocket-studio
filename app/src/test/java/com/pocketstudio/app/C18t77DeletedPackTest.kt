package com.pocketstudio.app

import com.pocketstudio.app.rhythm.*
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.library.PackStore
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.testutil.PinnedPackCatalogue
import com.pocketstudio.model.PackEntry
import com.pocketstudio.model.PackIndex
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper
import java.io.File

/** C18T-77 (from the search's own tests): a pack deleted in the library, still offered in « Réglages du pad ». */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h914dp")
class C18t77DeletedPackTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)
    private val folder get() = File(PackStore.dir(h.app), "c18pack")

    @Before
    fun pack() {
        folder.mkdirs()
        listOf("kick", "snare").forEach { File(folder, "$it.flac").writeBytes(ByteArray(16)) }
        File(folder, "pack.json").writeText(
            """{"id":"c18pack","name":"Essai","sounds":[{"file":"kick.flac","kind":"kick","name":"Coup"},{"file":"snare.flac","kind":"snare","name":"Claque"}]}""",
        )
        PackStore.catalogueForTest = { PackIndex(listOf(PackEntry("c18pack", "Essai", "c18pack.zip", "a".repeat(64), 1000, sounds = 2))) }
    }

    @After
    fun end() {
        h.finish()
        folder.deleteRecursively()
        PinnedPackCatalogue.byDefault()
    }

    private fun tap(tag: String) {
        h.awaitTag(tag)
        val n = compose.onNodeWithTag(tag, useUnmergedTree = true)
        runCatching { n.performScrollTo() }
        n.performClick()
        compose.waitForIdle()
    }

    private fun until(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 20_000
        while (!ok()) {
            check(System.currentTimeMillis() < end) { what }
            Thread.sleep(20)
            ShadowLooper.idleMainLooper()
            compose.waitForIdle()
        }
    }

    /** The tiles of the pad's sheet that name the pack « Essai ». */
    private fun tiles(): List<String> = (0 until 12).flatMap { i ->
        compose.onAllNodesWithTag("pad_sound_$i").fetchSemanticsNodes().map { n -> n.config.getOrNull(SemanticsProperties.Text).orEmpty().joinToString(" ") { it.text } }
    }.filter { "Essai" in it }

    private fun closeSheet() {
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()
        if (compose.onAllNodesWithTag("pad_sheet").fetchSemanticsNodes().isNotEmpty()) tap("pad_sound_0")
        until("the sheet never closed") { compose.onAllNodesWithTag("pad_sheet").fetchSemanticsNodes().isEmpty() }
    }

    /** Rythme, the pad's sheet (the pack is offered), then the library. */
    private fun upToTheLibrary() {
        h.start(simple = true)
        tap("tab_simple_Rythme")
        until("the pack is never seen") { h.vm.packsOnPhone.value.any { it.id == "c18pack" } }
        tap("pad_settings")
        h.awaitTag("pad_sheet")
        assertEquals("the pack is offered before", 1, tiles().size)
        closeSheet()
        tap("open_library")
        h.awaitTag("library_delete_c18pack")
    }

    private fun backToTheSheet() {
        tap("library_close")
        until("the library never closed") { compose.onAllNodesWithTag("library_close").fetchSemanticsNodes().isEmpty() }
        tap("pad_settings")
        h.awaitTag("pad_sheet")
        repeat(20) { Thread.sleep(20); ShadowLooper.idleMainLooper(); compose.waitForIdle() }
    }

    @Test
    fun aDeletedPackIsNoLongerOfferedForThePad() {
        upToTheLibrary()
        tap("library_delete_c18pack")
        tap("library_delete_confirm")
        until("never deleted") { !folder.exists() }
        until("the library still says it is there") { compose.onAllNodesWithTag("library_download_c18pack", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
        backToTheSheet()
        assertEquals("sounds of the deleted pack offered in the pad's sheet", emptyList<String>(), tiles())
    }

    /** A sound offered that cannot be read (its pack still there): the tile closes the sheet, and the screen says why. */
    @Test
    fun aSoundOfThePadsSheetThatCannotBeReadIsSaid() {
        h.start(simple = true)
        tap("tab_simple_Rythme")
        until("the pack is never seen") { h.vm.packsOnPhone.value.any { it.id == "c18pack" } }
        File(folder, "kick.flac").delete()
        tap("pad_settings")
        h.awaitTag("pad_sheet")
        val i = (0 until 12).first { k -> compose.onAllNodesWithTag("pad_sound_$k").fetchSemanticsNodes().any { n -> n.config.getOrNull(SemanticsProperties.Text).orEmpty().any { "Essai" in it.text } } }
        tap("pad_sound_$i")
        repeat(50) { Thread.sleep(20); ShadowLooper.idleMainLooper(); compose.waitForIdle() }
        assertEquals("nothing can be placed", null, h.vm.project.value.drums.lanes[h.vm.transport.value.selectedPad].sample)
        val said = compose.onAllNodes(hasText("pas pu être lu", substring = true), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        assertTrue("the tile was touched: no sound placed, not a word", said)
    }

    /** Control: the pack left alone is still offered after the library. */
    @Test
    fun control_aPackKeptIsStillOffered() {
        upToTheLibrary()
        backToTheSheet()
        assertEquals(1, tiles().size)
    }
}
