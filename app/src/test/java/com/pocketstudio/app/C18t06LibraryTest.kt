package com.pocketstudio.app

import android.app.Application
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.performTouchInput
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.library.IndexState
import com.pocketstudio.app.library.KIT_FAMILY
import com.pocketstudio.app.library.KIT_OTHER_FAMILY
import com.pocketstudio.app.library.LibraryActions
import com.pocketstudio.app.library.LibraryScreen
import com.pocketstudio.app.library.LibraryUi
import com.pocketstudio.app.library.MySoundLibrary
import com.pocketstudio.app.library.PacksUi
import com.pocketstudio.model.MySound
import com.pocketstudio.model.MySoundStore
import com.pocketstudio.model.PackEntry
import com.pocketstudio.model.PackIndex
import com.pocketstudio.model.PackManifest
import com.pocketstudio.model.PackSound
import com.pocketstudio.model.PartySounds
import com.pocketstudio.model.SoundCharacter
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.runBlocking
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
import java.io.File

/** Lot C18T-06: the sound library and the user's own sounds, as they are seen on a small phone. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class C18t06LibraryTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val dir = File(app.filesDir, MySoundStore.DIR)

    private val voice = MySound("a1", "Refrain de juin", "vocal", "a1.wav", seconds = 2.4)
    private val loop = MySound("b2", "Tourne en rond", "loop", "b2.wav", seconds = 4.9)
    private val noise = MySound("c3", "Porte du garage", "fx", "c3.wav", seconds = 0.4)

    /** The library's list lives in an object: every test starts and ends on an empty folder. */
    @Before
    @After
    fun emptyLibrary() {
        dir.deleteRecursively()
        runBlocking { MySoundLibrary.refresh(app) }
    }

    private fun exists(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    private fun said(tag: String): String =
        compose.onNodeWithTag(tag).fetchSemanticsNode().config[SemanticsProperties.Text].joinToString(" ") { it.text }

    private fun library(kind: String, mine: List<MySound> = emptyList(), installed: List<PackManifest> = emptyList(), toCome: Boolean = false) {
        val entries = if (toCome) listOf(PackEntry("essai", "Pack essai", "essai.zip", "a".repeat(64), 2_000_000, 10, 1)) else emptyList()
        compose.setContent {
            PocketStudioTheme {
                LibraryScreen(
                    LibraryUi(PacksUi(IndexState.Ready(PackIndex(entries)), installed = installed), target = "le pad 1 (Kick)", startKind = kind, mine = mine),
                    LibraryActions(),
                )
            }
        }
        compose.waitForIdle()
    }

    private fun kept(name: String): MySound {
        val store = MySoundLibrary.store(app)
        val f = store.newFile().apply { writeBytes(ByteArray(64)) }
        return store.add(MySound(f.nameWithoutExtension, name, "vocal", f.name, seconds = 1.0, createdAt = 1L))
    }

    // ---- C18-fichiers-15 and 19: what went wrong with the user's own sounds is said

    @Test
    fun aDamagedListIsSaidInTheLibrary() {
        val sound = kept("Voix")
        File(dir, MySoundStore.INDEX).writeText("{ pas du json")
        runBlocking { MySoundLibrary.refresh(app) }
        library("vocal")
        assertTrue("nothing said", exists("library_message"))
        assertTrue(said("library_message"), "illisible" in said("library_message") && "restent" in said("library_message"))
        assertTrue("the sound is still on the phone", File(dir, sound.file).exists())
    }

    /** Said once: the library opened again says nothing more, and the sound is still there. */
    @Test
    fun aDamagedListIsSaidOnlyOnce() {
        val sound = kept("Voix")
        File(dir, MySoundStore.INDEX).writeText("{ pas du json")
        runBlocking { MySoundLibrary.refresh(app) }
        var open by mutableStateOf(true)
        compose.setContent {
            PocketStudioTheme { if (open) LibraryScreen(LibraryUi(PacksUi(IndexState.Ready(PackIndex(emptyList()))), target = "le pad 1", startKind = "vocal"), LibraryActions()) }
        }
        compose.waitUntil(5_000) { exists("library_message") && !MySoundLibrary.store(app).damaged }
        open = false
        compose.waitForIdle()
        runBlocking { MySoundLibrary.refresh(app) }
        open = true
        compose.waitForIdle()
        assertFalse("said again", exists("library_message"))
        assertTrue(File(dir, sound.file).exists())
    }

    /** Two notices at once leave the end of the list readable above it. */
    @Test
    fun theNoticeNeverCoversTheEndOfTheList() {
        kept("Voix")
        File(dir, MySoundStore.INDEX).writeText("{ pas du json")
        runBlocking { MySoundLibrary.refresh(app) }
        // A pack's own error on top of it, as when the phone is full.
        val packs = PacksUi(IndexState.Ready(PackIndex(emptyList())), message = "Le téléchargement du pack a été coupé : vérifie la connexion, puis touche « Télécharger ».")
        compose.setContent { PocketStudioTheme { LibraryScreen(LibraryUi(packs, target = "le pad 1", startKind = "kick"), LibraryActions()) } }
        compose.onNodeWithTag("library_list").performTouchInput { repeat(6) { swipeUp() } }
        compose.waitForIdle()
        val notice = compose.onNodeWithTag("library_message").fetchSemanticsNode().boundsInRoot
        val last = compose.onNodeWithTag("library_list").fetchSemanticsNode().children.maxOf { it.boundsInRoot.bottom }
        assertTrue("the list ends at $last, the notice starts at ${notice.top}", last <= notice.top)
    }

    /** Storage full: the change is undone on the screen, and the library says why. */
    private fun changeRefused(change: suspend (String) -> Unit) {
        val sound = kept("Voix")
        File(dir, MySoundStore.INDEX + ".tmp").apply { deleteRecursively(); mkdirs() }
        runBlocking { change(sound.id) }
        assertEquals("the old sound is back", listOf("Voix" to "vocal"), MySoundLibrary.sounds.value.map { it.name to it.kind })
        library("vocal", mine = MySoundLibrary.sounds.value)
        assertTrue("nothing said", exists("library_message"))
        assertTrue(said("library_message"), "pas pu être gardé" in said("library_message"))
    }

    @Test
    fun aRenameThatCouldNotBeWrittenIsSaid() = changeRefused { MySoundLibrary.rename(app, it, "Refrain") }

    @Test
    fun aFamilyThatCouldNotBeWrittenIsSaid() = changeRefused { MySoundLibrary.setKind(app, it, "loop") }

    @Test
    fun aDeletionThatCouldNotBeWrittenIsSaid() = changeRefused { MySoundLibrary.delete(app, it) }

    /** Control: a change that was written says nothing. */
    @Test
    fun controlARenameThatWasWrittenSaysNothing() {
        val sound = kept("Voix")
        runBlocking { MySoundLibrary.rename(app, sound.id, "Refrain") }
        assertEquals("Refrain", MySoundLibrary.sounds.value.single().name)
        library("vocal", mine = MySoundLibrary.sounds.value)
        assertFalse(exists("library_message"))
    }

    // ---- V1-039 and V1-212: a family shows its own sounds, or says there is none

    /** What « Fête » says of itself in the open family: its name and how many sounds it holds. */
    private fun partyCount(): String {
        compose.onNodeWithTag("library_folder_Fête").performScrollTo()
        return said("library_folder_Fête")
    }

    @Test
    fun theVoicesShowOnlyVoices() {
        library("vocal", installed = listOf(risers))
        assertTrue(partyCount(), Regex("\\b8 sons").containsMatchIn(partyCount()))
    }

    @Test
    fun theNoisesShowOnlyNoises() {
        library("fx")
        assertTrue(partyCount(), Regex("\\b14 sons").containsMatchIn(partyCount()))
    }

    @Test
    fun aFamilyWithNoSoundSaysSo() {
        library("mallet", installed = listOf(risers))
        assertFalse("party sounds offered as mallets", exists("library_folder_Fête"))
        val texts = compose.onNodeWithTag("library_sounds").fetchSemanticsNode().let { root ->
            fun all(n: androidx.compose.ui.semantics.SemanticsNode): List<String> =
                n.config.getOrElse(SemanticsProperties.Text) { emptyList() }.map { it.text } + n.children.flatMap(::all)
            all(root)
        }
        assertTrue(texts.toString(), texts.any { it == "Aucun son de ce type pour l'instant." })
    }

    /** Control: a drum pad's families keep « Fête » whole (the team's reading: an air horn on a pad). */
    @Test
    fun controlTheDrumFamiliesKeepTheWholeParty() {
        library("kick")
        assertTrue(partyCount(), Regex("\\b22 sons").containsMatchIn(partyCount()))
    }

    private val risers = PackManifest("fx", "Montées", "Bruitages", sounds = List(10) { PackSound("riser_0$it.flac", "fx", "Montée $it") })

    // ---- V1-038: « Ma bibliothèque » holds every kept sound

    @Test
    fun myLibraryHoldsEveryKeptSoundWhateverTheFamily() {
        library("vocal", mine = listOf(loop, voice, noise))
        val names = (0..2).map { said("library_mine_$it") }
        // The open family's first.
        assertTrue(names.toString(), "Refrain de juin" in names[0])
        assertTrue(names.toString(), names.any { "Tourne en rond" in it } && names.any { "Porte du garage" in it })
    }

    @Test
    fun aFamilyWithoutAKeptSoundStillOpensMyLibrary() {
        library("kick", mine = listOf(voice))
        compose.onNodeWithTag("library_shelf_mine").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("library_mine_0").assertTextContains("Refrain de juin", substring = true)
    }

    /** The family's only kept sound filed elsewhere: its folders again, « Ma bibliothèque » still among them. */
    @Test
    fun theFamilysLastKeptSoundFiledElsewhereGivesTheFoldersBack() {
        val sound = kept("Voix")
        runBlocking { MySoundLibrary.refresh(app) }
        compose.setContent {
            val mine by MySoundLibrary.sounds.collectAsState()
            PocketStudioTheme { LibraryScreen(LibraryUi(PacksUi(IndexState.Ready(PackIndex(emptyList()))), target = "le pad 1", startKind = "vocal", mine = mine), LibraryActions()) }
        }
        compose.onNodeWithTag("library_mine_0").assertExists()
        runBlocking { MySoundLibrary.setKind(app, sound.id, "loop") }
        compose.waitForIdle()
        assertFalse(exists("library_mine_0"))
        compose.onNodeWithTag("library_shelf_mine").assertExists()
    }

    // ---- V1-167: the family of the sound being edited is in view

    @Test
    fun theEditedSoundsFamilyIsInView() {
        library("fx", mine = listOf(noise))
        compose.onNodeWithTag("library_mine_edit_0").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("library_mine_name").performScrollTo()
        compose.onNodeWithTag("library_mine_kind_fx").assertIsSelected().assertIsDisplayed()
    }

    /** The same from right to left: a noise (the end of the row) and a kick (its start). */
    private fun inViewFromRightToLeft(sound: MySound) {
        compose.setContent {
            androidx.compose.runtime.CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl) {
                PocketStudioTheme { LibraryScreen(LibraryUi(PacksUi(IndexState.Ready(PackIndex(emptyList()))), target = "le pad 1", startKind = sound.kind, mine = listOf(sound)), LibraryActions()) }
            }
        }
        compose.onNodeWithTag("library_mine_edit_0").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("library_mine_name").performScrollTo()
        compose.onNodeWithTag("library_mine_kind_${sound.kind}").assertIsSelected().assertIsDisplayed()
    }

    @Test
    fun theEditedNoisesFamilyIsInViewFromRightToLeft() = inViewFromRightToLeft(noise)

    @Test
    fun theEditedKicksFamilyIsInViewFromRightToLeft() = inViewFromRightToLeft(MySound("d4", "Boum", "kick", "d4.wav", seconds = 0.4))

    // ---- C18-langues-31: one pack left

    /** A single pack left to download: « 1 pack », on the button and in its question. */
    @Test
    fun onePackLeftIsSaidInTheSingular() {
        library("kick", toCome = true)
        compose.onNodeWithTag("library_download_all").performScrollTo()
        val button = said("library_download_all")
        assertTrue(button, "1 pack" in button)
        assertFalse(button, "1 packs" in button)
        compose.onNodeWithTag("library_download_all").performClick()
        compose.waitForIdle()
        assertTrue(compose.onAllNodes(androidx.compose.ui.test.hasText("1 packs", substring = true)).fetchSemanticsNodes().isEmpty())
        assertTrue(compose.onAllNodes(androidx.compose.ui.test.hasText("1 pack, ", substring = true)).fetchSemanticsNodes().isNotEmpty())
    }

    // ---- V1-187: a numbered 808 carries a word, the claps have their row

    private val aside = setOf(PartySounds.FAMILY, KIT_FAMILY, KIT_OTHER_FAMILY)

    /** Opens the first folder of a pack (neither « Fête » nor the built-in sounds), level after level, down to the sounds; how many tiles are on show. */
    private fun openSounds(): Int {
        repeat(3) {
            if (exists("library_sound_0")) return@repeat
            val folder = compose.onAllNodes(androidx.compose.ui.test.SemanticsMatcher("a folder") { n ->
                n.config.getOrElse(SemanticsProperties.TestTag) { "" }.let { it.startsWith("library_folder_") && it.removePrefix("library_folder_") !in aside }
            }).fetchSemanticsNodes().first().config[SemanticsProperties.TestTag]
            compose.onNodeWithTag(folder).performScrollTo().performClick()
            compose.waitForIdle()
        }
        return generateSequence(0) { it + 1 }.takeWhile { exists("library_sound_$it") }.count()
    }

    private fun eights(id: String, name: String) =
        PackManifest(id, name, "Bass music", sounds = List(9) { PackSound("808_0${it + 1}.flac", "808", "808 ${it + 1}") })

    private fun eightsAreDescribed(pack: PackManifest, words: Collection<String>) {
        library("808", installed = listOf(pack))
        val shown = openSounds()
        assertTrue("no 808 on show", shown > 0)
        for (i in 0 until shown) {
            val tile = said("library_sound_$i")
            assertTrue("« $tile » has no word that describes it", words.any { it in tile })
            assertTrue("« $tile » no longer says its pack", pack.name in tile)
        }
    }

    @Test
    fun everyMeasured808CarriesItsCharacter() = eightsAreDescribed(eights("modern_808", "Pack neuf"), SoundCharacter.LABELS.values)

    @Test
    fun an808NobodyMeasuredIsStillNamed() = eightsAreDescribed(eights("sel_essai", "Pack choisi"), listOf("Basses 808"))

    @Test
    fun theClapsHaveTheirOwnRow() {
        val pack = PackManifest("machine", "Machine", "Machines", sounds = List(9) { PackSound("clap_0$it.flac", "clap", "Clap $it") } + PackSound("snare_01.flac", "snare", "Caisse 1"))
        library("snare", installed = listOf(pack))
        compose.onNodeWithTag("library_kind_clap").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(9, openSounds())
        for (i in 0 until 9) compose.onNodeWithTag("library_sound_$i").assertTextContains("Clap", substring = true)
    }
}
