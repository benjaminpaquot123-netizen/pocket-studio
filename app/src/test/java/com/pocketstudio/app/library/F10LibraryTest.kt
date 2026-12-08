package com.pocketstudio.app.library

import android.app.Application
import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audit.CutWords
import com.pocketstudio.app.human.BenchPartySounds
import com.pocketstudio.model.PartySounds
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * Lot F10 (lane BIBLIO), the sound library: DIALOG-16 (a sound touched, the list stays put), DIALOG-17 (the Fête
 * sounds read), DIALOG-15 (a swipe on the families scrolls), DIALOG-14 (names whole on a tablet at 130 %).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class F10LibraryTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tearDown() {
        I18n.lang = Lang.FR
        RuntimeEnvironment.setFontScale(1f)
    }

    /** DIALOG-16: « Quand je touche un son de la bibliothèque, je l'entends tout de suite et la liste ne saute pas. » */
    @Test
    fun dialog16_aNoticeAfterATouchDoesNotMoveTheList() {
        val packs = mutableStateOf(PacksUi())
        compose.setContent { PocketStudioTheme { LibraryScreen(LibraryUi(packs.value, target = "le pad 1 (Kick)", startKind = "kick"), LibraryActions()) } }
        compose.waitForIdle()
        val before = compose.onNodeWithTag("library_kind_kick").fetchSemanticsNode().boundsInRoot.top
        val sounds = compose.onNodeWithTag("library_sounds").fetchSemanticsNode().boundsInRoot.top
        // A sound that could not be prepared says so, as it does after a touch.
        packs.value = (PacksUi(message = "Cette écoute n'a pas pu être préparée : réessaie dans un instant."))
        compose.waitForIdle()
        assertEquals("the message is shown", 1, compose.onAllNodesWithTag("library_message").fetchSemanticsNodes().size)
        assertEquals("the families did not move", before, compose.onNodeWithTag("library_kind_kick").fetchSemanticsNode().boundsInRoot.top, 0.5f)
        assertEquals("the sounds did not move", sounds, compose.onNodeWithTag("library_sounds").fetchSemanticsNode().boundsInRoot.top, 0.5f)
    }

    /** DIALOG-17: « Quand je pose un son de la liste Fête sur un pad, le pad le joue (pas « Ce son n'a pas pu être lu »). » */
    @Test
    fun dialog17_everyPartySoundReads() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        // Each asset is a real Ogg file (the phone's decoder reads it; Robolectric has none, the bench's stands in).
        PartySounds.ALL.forEach { s ->
            val head = app.assets.open(s.asset).use { it.readNBytes(4) }
            assertEquals("${s.id} is an Ogg file", "OggS", String(head, Charsets.US_ASCII))
        }
        BenchPartySounds(app).register()
        val vm = SoundLibraryViewModel(app)
        PartySounds.ALL.forEach { s ->
            val pcm = await { vm.loadForTest(SoundRef.Party(s.id)) }
            assertNotNull("${s.id} reads", pcm)
            assertTrue("${s.id} has sound", pcm!!.frames > 0)
        }
    }

    /** DIALOG-15: « Quand je glisse sur les onglets des familles de sons, la liste défile sans changer d'onglet. » */
    @Test
    fun dialog15_aLongSwipeFromAFamilyScrollsWithoutChoosing() {
        compose.setContent { PocketStudioTheme { LibraryScreen(LibraryUi(PacksUi(), target = "le pad 1 (Kick)", startKind = "kick"), LibraryActions()) } }
        compose.waitForIdle()
        compose.onNodeWithTag("library_kind_kick").assertIsSelected()
        // From the chosen family itself, then from another, slowly and fast.
        for (tag in listOf("library_kind_kick", "library_kind_snare", "library_kind_hat")) {
            compose.onNodeWithTag(tag).performTouchInput { swipeLeft(startX = right - 2f, endX = left - 300f, durationMillis = 600) }
            compose.waitForIdle()
            compose.onNodeWithTag("library_kind_kick").assertIsSelected()
        }
    }

    /** DIALOG-14: « En grand texte ou sur tablette, chaque nom de son d'un dossier se lit en entier, jamais coupé au milieu d'un mot. » */
    @Config(qualifiers = "w600dp-h1006dp-port-hdpi")
    @Test
    fun dialog14_theSoundsOfEachFolderReadWholeOnATabletAt130() {
        val problems = ArrayList<String>()
        val style = com.pocketstudio.model.StarterWizard.STYLES.first { it.packs.isNotEmpty() }
        val lang = mutableStateOf(Lang.DE to 1f)
        var opened = 0
        RuntimeEnvironment.setFontScale(1.3f)
        compose.setContent {
            val (l, scale) = lang.value
            I18n.lang = l
            androidx.compose.runtime.key(l, scale) {
                com.pocketstudio.app.ui.UiScaled(scale) {
                    PocketStudioTheme {
                        Box(Modifier.fillMaxSize()) { LibraryScreen(LibraryUi(PacksUi(), target = "le pad 1 (Kick)", startKind = "kick", styleId = style.id), LibraryActions()) }
                    }
                }
            }
        }
        for (scale in listOf(1f, 1.3f)) for (l in listOf(Lang.FR, Lang.DE, Lang.NL, Lang.AR)) {
            lang.value = l to scale
            compose.waitForIdle()
            for (f in listOf(KIT_FAMILY, KIT_OTHER_FAMILY)) {
                val folder = compose.onAllNodesWithTag("library_folder_$f", useUnmergedTree = true).fetchSemanticsNodes()
                if (folder.isEmpty()) continue
                compose.onNodeWithTag("library_folder_$f", useUnmergedTree = true).performScrollTo().performClick()
                compose.waitForIdle()
                opened++
                CutWords.under(compose, "library_sounds").forEach { problems += "$scale ${l.code} $f: $it" }
                // Back to the folders.
                compose.onAllNodesWithTag("library_back", useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()?.let {
                    compose.onNodeWithTag("library_back", useUnmergedTree = true).performClick()
                    compose.waitForIdle()
                }
            }
        }
        assertTrue("folders opened: $opened", opened >= 8)
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    private fun <T> await(block: suspend () -> T): T {
        var done = false
        var result: Result<T>? = null
        CoroutineScope(Dispatchers.Main).launch { result = runCatching { block() }; done = true }
        val until = System.currentTimeMillis() + 60_000
        while (!done) {
            check(System.currentTimeMillis() < until) { "waited too long" }
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(2)
        }
        return result!!.getOrThrow()
    }
}
