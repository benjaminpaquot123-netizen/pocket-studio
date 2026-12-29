package com.pocketstudio.app.library

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.model.PackEntry
import com.pocketstudio.model.PackIndex
import com.pocketstudio.model.PackManifest
import com.pocketstudio.model.PackSound
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot T18-17: what a downloaded pack offers where the finger is, and where the sound will go. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class T1817PacksTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun pack(i: Int) = PackManifest(
        "pack$i", "Essai $i", "Batterie",
        sounds = listOf(PackSound("k$i.flac", "kick", "Zinc grave $i"), PackSound("s$i.flac", "snare", "Zinc claque $i")),
    )

    private val entries = (1..8).map { PackEntry("pack$it", "Essai $it", "$it.zip", "sha", 1_000_000L) }
    private var packs by mutableStateOf(PacksUi(IndexState.Ready(PackIndex(entries)), installed = (1..7).map(::pack)))
    private val songs = (1..6).map { "s$it" to "Morceau $it" }

    private fun library() = compose.setContent { PocketStudioTheme { LibraryScreen(LibraryUi(packs, target = "le pad 1 (Kick)", startKind = "kick", songs = songs), LibraryActions()) } }

    private fun node(tag: String): SemanticsNode? = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()

    private fun touch(tag: String) {
        compose.onNodeWithTag(tag).performScrollTo()
        compose.onNodeWithTag(tag).performClick()
        compose.waitForIdle()
    }

    private val height get() = 780.dp()
    private fun Int.dp() = this * compose.density.density

    /** V2-065: the results are on the screen, with songs and news over them. */
    @Test
    fun seeItsSoundsBringsThemUnderTheEyes() {
        library()
        touch("library_show_pack7")
        val first = node("library_result_0")
        assertTrue("V2-065 : les sons du pack sont affichés", first != null)
        val box = first!!.boundsInRoot
        assertTrue("V2-065 : ses sons sont sous mes yeux : $box", box.height > 0f && box.top >= 0f && box.bottom <= height)
    }

    /** V2-065: again after a search erased, the same pack still answers. */
    @Test
    fun seeItsSoundsAnswersTheSecondTimeToo() {
        library()
        touch("library_show_pack7")
        compose.onNodeWithTag("library_search").performScrollTo()
        compose.onNodeWithTag("library_search").performSemantics("")
        touch("library_show_pack7")
        assertTrue("V2-065 : la deuxième fois aussi", node("library_result_0") != null)
    }

    private fun androidx.compose.ui.test.SemanticsNodeInteraction.performSemantics(text: String) {
        fetchSemanticsNode().config[androidx.compose.ui.semantics.SemanticsActions.SetText].action!!
            .let { set -> compose.runOnUiThread { set(androidx.compose.ui.text.AnnotatedString(text)) } }
        compose.waitForIdle()
    }

    /** V2-064: the finger is on « Télécharger » at the bottom; « C'est prêt » is read there, without going up. */
    @Test
    fun readyIsReadWhereDownloadWasTouched() {
        library()
        compose.onNodeWithTag("library_pack_pack8").performScrollTo()
        compose.waitForIdle()
        packs = packs.copy(downloading = mapOf("pack8" to 0.5f))
        compose.waitForIdle()
        packs = packs.copy(downloading = emptyMap(), installed = (1..8).map(::pack), readyNote = READY)
        compose.waitForIdle()
        val row = node("library_pack_pack8")!!.boundsInRoot
        val lines = compose.onAllNodes(hasText("C'est prêt", substring = true), useUnmergedTree = true).fetchSemanticsNodes().map { it.boundsInRoot }
        assertTrue(
            "V2-064 : « C'est prêt » près du doigt ($row) : $lines",
            lines.any { it.height > 0f && it.top >= 0f && it.bottom <= height && it.top - row.bottom < 200.dp() && row.top - it.bottom < 200.dp() },
        )
        assertEquals("V2-064 : les autres packs ne disent rien", null, node("library_ready_pack7"))
    }

    /** V2-064: in the search's offers too, and nothing is then left « À télécharger » above it. */
    @Test
    fun readyIsReadInTheSearchsOffersToo() {
        library()
        compose.onNodeWithTag("library_search").performScrollTo()
        compose.onNodeWithTag("library_search").performTextReplacement("Essai 8")
        compose.onNodeWithTag("library_offer_pack8").performScrollTo()
        packs = packs.copy(downloading = mapOf("pack8" to 0.5f))
        compose.waitForIdle()
        packs = packs.copy(downloading = emptyMap(), installed = (1..8).map(::pack), readyNote = "C'est prêt : le pack « Essai 8 » est sur ton téléphone.")
        compose.waitForIdle()
        assertTrue("V2-064 : « C'est prêt » là où était « Télécharger »", node("library_offer_ready_pack8") != null)
        assertTrue("V2-064 : plus rien « à télécharger » au-dessus", node("library_offers") == null)
    }

    /** V2-070: the head says where the sound chosen will go, in its largest words after the title. */
    @Test
    fun theHeadSaysWhereTheSoundWillGo() {
        library()
        val place = compose.onAllNodes(hasText("Pour le pad 1", substring = true), useUnmergedTree = true).fetchSemanticsNodes().single()
        val layouts = mutableListOf<androidx.compose.ui.text.TextLayoutResult>()
        compose.runOnUiThread { place.config[androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult].action!!(layouts) }
        val size = layouts.single().layoutInput.style.fontSize.value
        assertTrue("V2-070 : l'endroit se lit comme un titre, pas comme une note ($size sp)", size >= 16f)
        assertTrue("V2-070 : en entier", !layouts.single().hasVisualOverflow)
        assertEquals("Pour le pad 1 (Kick)", place.config.getOrNull(SemanticsProperties.Text)?.joinToString { it.text })
    }

    private companion object {
        const val READY = "C'est prêt : le pack « Essai 8 » est sur ton téléphone."
    }
}
