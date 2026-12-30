package com.pocketstudio.app.library

import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.pocketstudio.ui.PocketStudioTheme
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

/** Lot T18-17: back, search and favourites in the sounds' folders. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class T1817BrowserTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var closed = 0

    /** A chooser of the kick's sounds ([library]: the library's own), itself closed by back when the folders do not take it. */
    private fun chooser(start: String?, library: Boolean = false, search: ((String) -> List<SoundOption>)? = null) {
        val shelves = shelvesOf(libraryChoices("kick", emptyList(), null), emptyList(), null, party = true)
        compose.setContent {
            PocketStudioTheme {
                BackHandler { closed++ }
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    ShelfBrowser(
                        ShelfBrowserUi(shelves, "kick", favorites = listOf("party:air_horn"), tag = "b", start = start, search = search, backToFolders = library),
                        ShelfBrowserActions(),
                    )
                }
            }
        }
    }

    private fun back() {
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()
    }

    private fun there(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    private fun texts(tag: String): List<String> {
        val out = mutableListOf<String>()
        fun walk(n: androidx.compose.ui.semantics.SemanticsNode) {
            n.config.getOrNull(SemanticsProperties.Text)?.forEach { out += it.text }
            n.children.forEach(::walk)
        }
        compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().forEach(::walk)
        return out
    }

    private val builtIn by lazy {
        shelvesOf(libraryChoices("kick", emptyList(), null), emptyList(), null, party = true).first().id
    }

    // --- V1-104 -----------------------------------------------------------------------------------

    @Test
    fun backFromAPackOpenedByItselfShowsTheFoldersAgain() {
        chooser(start = builtIn, library = true)
        assertTrue("mise en place : le dossier est ouvert", there("b_back"))
        back()
        assertEquals("V1-104 : le choix du son reste ouvert", 0, closed)
        assertTrue("V1-104 : la liste des dossiers réapparaît", there("b_folder_$builtIn") && !there("b_back"))
        back()
        assertEquals("V1-104 : sur la liste des dossiers, retour sort", 1, closed)
    }

    @Test
    fun backWithASearchFilledShowsTheFoldersAgain() {
        val options = libraryChoices("kick", emptyList(), null).flatMap { it.options }
        chooser(start = null, library = true, search = { q -> options.filter { q in it.name.lowercase() } })
        compose.onNodeWithTag("b_search").performTextInput("kick")
        assertTrue("mise en place : des résultats", there("b_result_0") && !there("b_folder_$builtIn"))
        back()
        assertEquals("V1-104 : le choix du son reste ouvert", 0, closed)
        assertTrue("V1-104 : la liste des dossiers réapparaît", there("b_folder_$builtIn") && !there("b_result_0"))
        back()
        assertEquals("V1-104 : puis retour sort", 1, closed)
    }

    /** V2-096: a chooser that is not the library (a layer's sounds) gives back to its page at once. */
    @Test
    fun backElsewhereLeavesAPackOpenedByItself() {
        chooser(start = builtIn)
        assertTrue("mise en place : le dossier est ouvert", there("b_back"))
        back()
        assertEquals("V2-096 : hors de la bibliothèque, un retour rend la page d'avant", 1, closed)
    }

    @Test
    fun backElsewhereLeavesASearchFilled() {
        val options = libraryChoices("kick", emptyList(), null).flatMap { it.options }
        chooser(start = null, search = { q -> options.filter { q in it.name.lowercase() } })
        compose.onNodeWithTag("b_search").performTextInput("kick")
        assertTrue("mise en place : des résultats", there("b_result_0"))
        back()
        assertEquals("V2-096 : hors de la bibliothèque, un retour rend la page d'avant", 1, closed)
    }

    /** V1-104 on the library's own screen: « Voir ses sons » fills the search, back shows the folders. */
    @Test
    fun backInTheLibraryAfterAPacksSoundsShowsTheFolders() {
        val listed = PackIndex(listOf(com.pocketstudio.model.PackEntry("t1817", "Essai", "essai.zip", "sha", 1_000L, sounds = 3)))
        val ui = LibraryUi(PacksUi(IndexState.Ready(listed), installed = listOf(pack)), target = "le pad 1 (Kick)", startKind = "kick")
        compose.setContent { PocketStudioTheme { BackHandler { closed++ }; LibraryScreen(ui, LibraryActions()) } }
        compose.onNodeWithTag("library_show_t1817").performScrollTo()
        compose.onNodeWithTag("library_show_t1817").performClick()
        compose.waitForIdle()
        assertTrue("mise en place : les sons du pack", there("library_result_0"))
        back()
        assertEquals("V1-104 : la bibliothèque reste ouverte", 0, closed)
        assertTrue("V1-104 : la liste des dossiers réapparaît", !there("library_result_0") && there("library_folder_$builtIn"))
    }

    // --- The library: V2-141, V2-108, V2-142 -------------------------------------------------------

    private val pack = PackManifest(
        "t1817", "Essai", "Batterie",
        sounds = listOf(
            PackSound("k1.flac", "kick", "Zinc grave"),
            PackSound("h1.flac", "hat_closed", "Zinc fin"),
            PackSound("s1.flac", "snare", "Zinc claque"),
        ),
    )

    private fun chosen(kind: String = "kick", favorites: List<String> = emptyList(), mine: List<com.pocketstudio.model.MySound> = emptyList()) = LibraryUi(
        PacksUi(IndexState.Ready(PackIndex(emptyList())), installed = listOf(pack)),
        target = if (kind == "kick") "le pad 1 (Kick)" else "le pad 2 (Snare)", startKind = kind, favorites = favorites, mine = mine,
    )

    private fun library(ui: LibraryUi = chosen()) = compose.setContent { PocketStudioTheme { LibraryScreen(ui, LibraryActions()) } }

    private fun search(words: String) {
        compose.onNodeWithTag("library_search").performScrollTo()
        compose.onNodeWithTag("library_search").performTextInput(words)
        compose.waitForIdle()
    }

    private fun family(kind: String) {
        compose.onNodeWithTag("library_kind_$kind").performScrollTo()
        compose.onNodeWithTag("library_kind_$kind").performClick()
        compose.waitForIdle()
    }

    /** V2-141 and V2-108 together: the word stays, and the sounds of the family touched come first. */
    @Test
    fun theWordTypedStaysWhenAFamilyIsTouchedAndItsSoundsComeFirst() {
        library()
        search("zinc")
        assertTrue("mise en place : ${texts("library_result_0")}", "Zinc grave" in texts("library_result_0"))
        family("snare")
        assertTrue("V2-141 : le mot tapé reste : ${texts("library_search")}", compose.onAllNodesWithTag("library_result_0").fetchSemanticsNodes().isNotEmpty())
        compose.onNodeWithTag("library_search").assertTextContains("zinc")
        assertTrue("V2-141 : ses sons de cette famille : ${texts("library_result_0")}", "Zinc claque" in texts("library_result_0"))
    }

    @Test
    fun aSnareLookedForComesBeforeTheOtherFamilies() {
        library(chosen("snare"))
        search("zinc")
        assertTrue("V2-108 : la caisse claire en premier : ${texts("library_result_0")}", "Zinc claque" in texts("library_result_0"))
        assertTrue("V2-108 : les autres restent trouvés", there("library_result_1") && there("library_result_2"))
    }

    @Test
    fun aFavouriteOfAnotherFamilyIsSaid() {
        library(chosen(favorites = listOf("pack:t1817/s1.flac")))
        val said = compose.onAllNodes(hasText("Favoris dans d'autres familles", substring = true)).fetchSemanticsNodes()
            .flatMap { it.config[SemanticsProperties.Text] }.map { it.text }
        assertEquals("V2-142 : l'écran dit où est le favori", 1, said.size)
        assertTrue("V2-142 : sa famille est nommée : $said", said.single().contains("Caisse", ignoreCase = true))
        family("snare")
        compose.onAllNodes(hasText("Favoris dans d'autres familles", substring = true)).assertCountEquals(0)
        assertTrue("V2-142 : dans sa famille, le dossier « Favoris » est là", there("library_favorites"))
    }

    /** V2-142: said too when the library opens by itself on the user's own sounds of the family. */
    @Test
    fun aFavouriteOfAnotherFamilyIsSaidOverMyOwnSoundsToo() {
        library(chosen(favorites = listOf("pack:t1817/s1.flac"), mine = listOf(com.pocketstudio.model.MySound("m1", "Le mien", "kick", "m1.wav"))))
        assertTrue("mise en place : ouvert sur mes sons", !there("library_search"))
        compose.onAllNodes(hasText("Favoris dans d'autres familles", substring = true)).assertCountEquals(1)
    }

    /** A favourite whose pack is gone is nowhere: nothing is said of it. */
    @Test
    fun aFavouriteWhosePackIsGoneIsNotAnnounced() {
        library(chosen(favorites = listOf("pack:gone/s1.flac")))
        compose.onAllNodes(hasText("Favoris dans d'autres familles", substring = true)).assertCountEquals(0)
    }
}
