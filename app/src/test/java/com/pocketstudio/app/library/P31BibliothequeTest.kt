package com.pocketstudio.app.library

import android.app.Application
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.model.MySound
import com.pocketstudio.model.PackEntry
import com.pocketstudio.model.PackIndex
import com.pocketstudio.model.PackManifest
import com.pocketstudio.model.PackSound
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.LocalFoldStore
import com.pocketstudio.ui.MemoryFoldStore
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import androidx.compose.runtime.remember
import androidx.compose.ui.test.junit4.StateRestorationTester
import org.robolectric.annotation.GraphicsMode

/** Lot P-31: the screen of the sound library. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class P31BibliothequeTest {
    @get:Rule
    val compose = createComposeRule()
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun back() {
        I18n.lang = Lang.FR
    }

    private fun entry(id: String, name: String = "Pack $id", family: String = "") = PackEntry(id, name, "$id.zip", "a".repeat(64), 1_200_000, 60, family = family)

    private fun manifest(id: String, vararg sounds: String) =
        PackManifest(id, "Pack $id", sounds = sounds.mapIndexed { i, n -> PackSound("s$i.flac", "kick", n) })

    private var ui by mutableStateOf(LibraryUi(PacksUi(), target = "le pad 1 (Kick)", startKind = "kick"))

    private fun LibraryUi.copy(packs: PacksUi = this.packs, styleId: String? = this.styleId, current: String? = this.current, recents: List<String> = this.recents, favorites: List<String> = this.favorites) =
        LibraryUi(packs, target = target, startKind = startKind, styleId = styleId, current = current, recents = recents, favorites = favorites)

    private fun show(actions: LibraryActions = LibraryActions()) {
        compose.setContent {
            CompositionLocalProvider(LocalFoldStore provides remember { MemoryFoldStore() }) { PocketStudioTheme { LibraryScreen(ui, actions) } }
        }
        compose.waitForIdle()
    }

    private fun top(tag: String) = compose.onNodeWithTag(tag).fetchSemanticsNode().positionInRoot.y

    private fun there(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    /** AIL-46: « En néerlandais, le bouton qui garde mon son ne dit pas « enregistrer au micro ». » */
    @Test
    fun inDutchTheButtonThatKeepsMySoundDoesNotSayRecord() {
        I18n.lang = Lang.NL
        compose.setContent { PocketStudioTheme { MySoundEditor(MySound("m1", "Stem", "vocal", "m1.wav"), LibraryActions()) {} } }
        compose.onNodeWithTag("library_mine_save").assertExists()
        assertEquals("« Opnemen » is the microphone's", 0, compose.onAllNodesWithText("Opnemen", useUnmergedTree = true).fetchSemanticsNodes().size)
        assertEquals(1, compose.onAllNodesWithText("Houden", useUnmergedTree = true).fetchSemanticsNodes().size)
    }

    /** V2-295: « Je lis les packs dans l'ordre alphabétique de ma langue. » */
    @Test
    fun thePacksAreInTheAlphabeticalOrderOfMyLanguage() {
        ui = ui.copy(packs = PacksUi(IndexState.Ready(PackIndex(listOf(entry("z", "Zoulou"), entry("e", "Éthiopie"), entry("f", "Fanfare"))))))
        show()
        assertEquals(listOf("e", "f", "z"), listOf("z", "e", "f").sortedBy { top("library_pack_$it") })
    }

    /** V2-350: « Je rouvre la bibliothèque : la tuile des favoris est à la même place qu'avant. » */
    @Test
    fun openedAgainTheFavouritesAreWhereTheyWere() {
        val style = StarterWizard.STYLES.first { it.packs.isNotEmpty() }
        val ready = PacksUi(IndexState.Ready(PackIndex(style.packs.map { entry(it) })))
        var opening by mutableStateOf(0)
        ui = ui.copy(styleId = style.id)
        compose.setContent {
            androidx.compose.runtime.key(opening) {
                CompositionLocalProvider(LocalFoldStore provides remember { MemoryFoldStore() }) { PocketStudioTheme { LibraryScreen(ui, LibraryActions()) } }
            }
        }
        compose.waitForIdle()
        val first = top("library_sounds")
        ui = ui.copy(packs = ready)
        compose.waitForIdle()
        opening++
        compose.waitForIdle()
        assertTrue("control: the news are there", there("library_news"))
        assertEquals(first, top("library_sounds"), 0.5f)
    }

    /** S-assistant-3: « Je tourne le téléphone : les nouveautés restent à leur place dans la bibliothèque. » */
    @Test
    fun turningThePhoneLeavesTheNewsWhereTheyAre() {
        val tester = StateRestorationTester(compose)
        tester.setContent {
            CompositionLocalProvider(LocalFoldStore provides remember { MemoryFoldStore() }) { PocketStudioTheme { LibraryScreen(ui, LibraryActions()) } }
        }
        compose.waitForIdle()
        ui = ui.copy(packs = PacksUi(IndexState.Ready(PackIndex(listOf(entry("a"), entry("b"))))))
        compose.waitForIdle()
        val before = top("library_news")
        assertTrue("control: under the sounds", before > top("library_sounds"))
        tester.emulateSavedInstanceStateRestore()
        compose.waitForIdle()
        assertEquals(before, top("library_news"), 0.5f)
    }

    private val ids = listOf("a", "b", "c", "d", "e", "f")
    private fun places() = ids.associateWith { top("library_pack_$it") }

    /** V2-372: « Un téléchargement finit : les packs de la liste ne bougent pas. » */
    @Test
    fun aDownloadEndsAndThePacksDoNotMove() = endsInPlace("b", hasKit = true)

    /** V2-372, a pack that brings no drums. */
    @Test
    fun aDownloadWithoutDrumsEndsAndThePacksDoNotMove() = endsInPlace("c", hasKit = false)

    private fun endsInPlace(id: String, hasKit: Boolean) {
        val index = IndexState.Ready(PackIndex(ids.map { entry(it) }))
        ui = ui.copy(packs = PacksUi(index, seen = ids.toSet()))
        show(LibraryActions(useKit = {}, download = { asked -> ui = ui.copy(packs = ui.packs.copy(downloading = mapOf(asked to 0.4f))) }))
        compose.onNodeWithTag("library_download_$id").performScrollTo().performClick()
        compose.waitForIdle()
        val before = places()
        val drums = PackManifest(id, "Pack $id", sounds = listOf("kick", "snare", "hat", "clap").map { PackSound("$it.flac", it, it) })
        ui = ui.copy(packs = ui.packs.copy(downloading = emptyMap(), installed = listOf(if (hasKit) drums else manifest(id)), readyNote = "C'est prêt"))
        compose.waitForIdle()
        assertTrue("control: its sounds are offered", there("library_show_$id"))
        assertEquals("control: its kit", hasKit, there("library_kit_$id"))
        assertEquals(before, places())
        // The next one starts: the line « C'est prêt » goes, nothing moves above it.
        ui = ui.copy(packs = ui.packs.copy(readyNote = null))
        compose.waitForIdle()
        assertEquals("once the news is read", before, places())
    }

    /** V2-372, « Tout télécharger »: its card goes, every pack brings its links. */
    @Test
    fun everythingIsThereAndThePacksDoNotMove() {
        ui = ui.copy(packs = PacksUi(IndexState.Ready(PackIndex(ids.map { entry(it) })), seen = ids.toSet()))
        show(LibraryActions(downloadAll = { ui = ui.copy(packs = ui.packs.copy(queue = QueueUi(0, ids.size, "Pack a", 0f, ids.toSet()))) }))
        compose.onNodeWithTag("library_download_all").performScrollTo().performClick()
        compose.onNodeWithTag("library_all_confirm").performClick()
        compose.onNodeWithTag("library_pack_d").performScrollTo()
        compose.waitForIdle()
        assertTrue("control: it runs", there("library_queue"))
        val before = places()
        ui = ui.copy(packs = ui.packs.copy(queue = null, installed = ids.map { manifest(it, "Boum") }, message = "6 packs installés : toute la bibliothèque est à jour."))
        compose.waitForIdle()
        assertTrue("control: its sounds are offered", there("library_show_d"))
        assertEquals(before, places())
    }

    /** V2-372, the other way round: « Un téléchargement arrêté ou raté ne laisse pas de vide sous son pack. » */
    @Test
    fun aDownloadThatBringsNothingLeavesNoHole() {
        ui = ui.copy(packs = PacksUi(IndexState.Ready(PackIndex(ids.map { entry(it) })), seen = ids.toSet()))
        show(LibraryActions(useKit = {}))
        fun gap() = top("library_pack_c") - top("library_pack_b")
        val before = gap()
        ui = ui.copy(packs = ui.packs.copy(downloading = mapOf("b" to 0.4f)))
        compose.waitForIdle()
        assertTrue("control: its room is held while it comes", gap() > before)
        ui = ui.copy(packs = ui.packs.copy(downloading = emptyMap(), message = "Le pack « Pack b » n'a pas pu être téléchargé."))
        compose.waitForIdle()
        assertEquals("one download", before, gap(), 0.5f)
        ui = ui.copy(packs = ui.packs.copy(message = null, queue = QueueUi(0, ids.size, "Pack a", 0f, ids.toSet())))
        compose.waitForIdle()
        assertTrue("control: the queue holds it too", gap() > before)
        ui = ui.copy(packs = ui.packs.copy(queue = null, message = "Téléchargement arrêté"))
        compose.waitForIdle()
        assertEquals("« Tout arrêter »", before, gap(), 0.5f)
    }

    /** V2-372: nor does the new version of a pack, stopped or failed. */
    @Test
    fun aNewVersionThatDoesNotComeLeavesNoHole() {
        val index = PackIndex(ids.map { if (it == "b") entry(it).copy(version = 2) else entry(it) })
        ui = ui.copy(packs = PacksUi(IndexState.Ready(index), installed = listOf(manifest("b", "Boum")), seen = ids.toSet()))
        show(LibraryActions(useKit = {}))
        fun gap() = top("library_pack_c") - top("library_pack_b")
        val before = gap()
        ui = ui.copy(packs = ui.packs.copy(downloading = mapOf("b" to 0.4f)))
        compose.waitForIdle()
        assertTrue("control: its room is held while it comes", gap() > before)
        ui = ui.copy(packs = ui.packs.copy(downloading = emptyMap()))
        compose.waitForIdle()
        assertEquals("stopped", before, gap(), 0.5f)
    }

    /** V2-372: nothing is held for a « C'est prêt » that the queue never says. */
    @Test
    fun afterTheQueueNoHoleIsLeftUnderThePacks() {
        var opening by mutableStateOf(0)
        ui = ui.copy(packs = PacksUi(IndexState.Ready(PackIndex(ids.map { entry(it) })), seen = ids.toSet(), queue = QueueUi(0, ids.size, "Pack a", 0f, ids.toSet())))
        compose.setContent {
            androidx.compose.runtime.key(opening) {
                CompositionLocalProvider(LocalFoldStore provides remember { MemoryFoldStore() }) { PocketStudioTheme { LibraryScreen(ui, LibraryActions()) } }
            }
        }
        compose.waitForIdle()
        ui = ui.copy(packs = ui.packs.copy(queue = null, installed = ids.map { manifest(it, "Boum") }))
        compose.waitForIdle()
        fun gap() = top("library_pack_c") - top("library_pack_b")
        val held = gap()
        opening++
        compose.waitForIdle()
        assertEquals("as when the library is opened again", gap(), held, 0.5f)
    }

    /** V2-372: nor the sounds, when one reads them. */
    @Test
    fun aDownloadEndsAndTheSoundsDoNotMove() {
        ui = ui.copy(packs = PacksUi(IndexState.Ready(PackIndex(ids.map { entry(it) })), downloading = mapOf("b" to 0.4f), seen = ids.toSet()))
        show()
        val before = top("library_sounds")
        ui = ui.copy(packs = ui.packs.copy(downloading = emptyMap(), installed = listOf(manifest("b", "Boum")), readyNote = "C'est prêt"))
        compose.waitForIdle()
        assertTrue("control: said", there("library_ready"))
        assertEquals(before, top("library_sounds"), 0.5f)
    }

    private fun texts(n: androidx.compose.ui.semantics.SemanticsNode): String =
        n.config.joinToString { it.value.toString() } + n.children.joinToString { texts(it) }

    /** S-76-4: « Deux sons du même nom : seul celui qui joue est coché. » */
    @Test
    fun ofTwoSoundsOfTheSameNameOnlyTheOneThatPlaysIsChecked() {
        val one = manifest("a", "Boum")
        val two = manifest("b", "Boum")
        ui = ui.copy(packs = PacksUi(installed = listOf(one, two)), current = "Boum", recents = listOf("pack:b/s0.flac", "pack:a/s0.flac"))
        show()
        compose.onNodeWithTag("library_search").performTextInput("Boum")
        compose.waitForIdle()
        val tiles = (0..1).map { texts(compose.onNodeWithTag("library_result_$it", useUnmergedTree = true).fetchSemanticsNode()) }
        val checked = tiles.withIndex().filter { "✓" in it.value }.map { it.index }
        // The results are in the order of the packs: a, then b.
        assertEquals("one only, the one of Pack b: $tiles", listOf(1), checked)
    }

    /** V1-168: « J'ôte un favori : un message le dit et propose « Annuler ». » */
    @Test
    fun aStarTakenOffIsSaidAndCanBeGivenBack() {
        ui = ui.copy(packs = PacksUi(installed = listOf(manifest("a", "Boum"))), favorites = listOf("pack:a/s0.flac"))
        show(LibraryActions(toggleFavorite = { ref ->
            val key = keyOf(ref)!!
            ui = ui.copy(favorites = if (key in ui.favorites) ui.favorites - key else listOf(key) + ui.favorites)
        }))
        compose.onNodeWithTag("library_search").performTextInput("Boum")
        compose.waitForIdle()
        compose.onNodeWithTag("library_result_fav_0").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals("control: taken off", emptyList<String>(), ui.favorites)
        compose.onNodeWithText("« Boum » retiré des favoris.").assertExists()
        compose.onNodeWithTag("library_unstarred_undo").performClick()
        compose.waitForIdle()
        assertEquals(listOf("pack:a/s0.flac"), ui.favorites)
        assertTrue("the message goes", !there("library_unstarred"))
    }
}
