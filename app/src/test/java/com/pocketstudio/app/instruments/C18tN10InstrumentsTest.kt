package com.pocketstudio.app.instruments

import android.app.Application
import android.os.Looper
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.library.IndexState
import com.pocketstudio.app.library.PackStore
import com.pocketstudio.app.library.SoundLibraryViewModel
import com.pocketstudio.app.testutil.PinnedPackCatalogue
import com.pocketstudio.model.MultiInstruments
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Duration

/** Lot C18T-N10, points 4 and 7: the real instruments offline with a list already read, and their stop buttons. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18tN10InstrumentsTest {
    @get:Rule(order = 0)
    val catalogue = PinnedPackCatalogue()

    @get:Rule(order = 1)
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val piano = MultiInstruments.KNOWN[0]
    private val proxy = listOf("https.proxyHost", "https.proxyPort", "https.nonProxyHosts", "http.nonProxyHosts")
    private val before = proxy.associateWith { System.getProperty(it) }

    /** No network: every https address goes through a door nothing answers behind. */
    @Before
    fun offline() {
        System.setProperty("https.proxyHost", "127.0.0.1")
        System.setProperty("https.proxyPort", "9")
        System.clearProperty("https.nonProxyHosts")
        System.clearProperty("http.nonProxyHosts")
        PackStore.dir(app).deleteRecursively()
    }

    @After
    fun online() {
        before.forEach { (k, v) -> if (v == null) System.clearProperty(k) else System.setProperty(k, v) }
        PackStore.dir(app).deleteRecursively()
    }

    /** The list read before, kept on the phone. */
    private fun listReadBefore() {
        PackStore.dir(app).mkdirs()
        File(PackStore.dir(app), "catalogue.json").writeText(
            """{"packs":[{"id":"${piano.pack}","name":"${piano.name}","file":"${piano.pack}.zip","sha256":"${"a".repeat(64)}","sizeBytes":4000000,"family":"${MultiInstruments.FAMILY}"}]}""",
        )
    }

    private fun waitFor(what: String, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 20_000
        while (!done()) {
            assertTrue("never: $what", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(10)
        }
        compose.waitForIdle()
    }

    private fun shown(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().size

    /** The panel as lot 76B feeds it (AppRoot.kt: `list`, `message`, `retry`). */
    private fun panel(lib: SoundLibraryViewModel, picked: MutableList<String>) {
        compose.setContent {
            PocketStudioTheme {
                val packs by lib.packs.collectAsState()
                val published = (packs.index as? IndexState.Ready)?.index?.packs?.associateBy { it.id }.orEmpty()
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    RealInstruments(
                        RealInstrumentsUi(
                            realItems(published, packs.installed, packs.downloading, emptySet(), null, null, list = packs.index),
                            pick = { picked += it.pack }, message = packs.message, retry = { lib.refreshPacks() },
                        ),
                    )
                }
            }
        }
        compose.waitForIdle()
    }

    /** Point 4 (rest of C18-rythme-182): « Hors ligne, même si la liste des packs a déjà été lue une fois, l'absence de réseau se dit avant que je touche une tuile. » */
    @Test
    fun offlineIsSaidEvenWithTheListReadBefore() {
        listReadBefore()
        PackStore.catalogueForTest = null
        val lib = SoundLibraryViewModel(app)
        val picked = mutableListOf<String>()
        panel(lib, picked)
        lib.refreshPacks()
        waitFor("the list") { lib.packs.value.index is IndexState.Ready }
        assertEquals("offline, said before a touch", 1, shown("real_offline"))
        compose.onNodeWithTag("real_${piano.pack}").performScrollTo().performClick()
        assertEquals("control: the copy still serves", listOf(piano.pack), picked)
        // The network is back: « Réessayer » reads the list again and the sentence goes.
        PackStore.catalogueForTest = { com.pocketstudio.model.SoundPacks.parseIndex(File(PackStore.dir(app), "catalogue.json").readText()) }
        compose.onNodeWithTag("real_retry").performScrollTo().performClick()
        waitFor("online again") { shown("real_offline") == 0 }
    }

    /** The same, the list read online by this very session: the plane mode comes after, the panel opens again. */
    @Test
    fun offlineIsSaidWhenTheNetworkWentAwaySinceTheList() {
        listReadBefore()
        val published = com.pocketstudio.model.SoundPacks.parseIndex(File(PackStore.dir(app), "catalogue.json").readText())
        PackStore.catalogueForTest = { published }
        val lib = SoundLibraryViewModel(app)
        val picked = mutableListOf<String>()
        panel(lib, picked)
        lib.refreshPacks()
        waitFor("the list") { lib.packs.value.index is IndexState.Ready }
        assertEquals("control: online", 0, shown("real_offline"))
        PackStore.catalogueForTest = null
        lib.refreshPacks()
        waitFor("offline, said before a touch") { shown("real_offline") == 1 }
        compose.onNodeWithTag("real_${piano.pack}").performScrollTo().performClick()
        assertEquals("control: the list still serves", listOf(piano.pack), picked)
        PackStore.catalogueForTest = { published }
        lib.refreshPacks()
        waitFor("online again") { shown("real_offline") == 0 }
    }

    /** Control: online, nothing is said. */
    @Test
    fun control_onlineNothingIsSaid() {
        listReadBefore()
        PackStore.catalogueForTest = { com.pocketstudio.model.SoundPacks.parseIndex(File(PackStore.dir(app), "catalogue.json").readText()) }
        val lib = SoundLibraryViewModel(app)
        panel(lib, mutableListOf())
        lib.refreshPacks()
        waitFor("the list") { lib.packs.value.index is IndexState.Ready }
        assertEquals(0, shown("real_offline"))
    }

    /** Point 7: « Deux téléchargements en cours : chaque bouton d'arrêt nomme son instrument (TalkBack compris). » */
    @Test
    fun eachStopNamesItsInstrument() {
        val two = MultiInstruments.KNOWN.take(2)
        compose.setContent {
            PocketStudioTheme {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    RealInstruments(RealInstrumentsUi(two.mapIndexed { i, e -> RealInstrumentItem(e, RealState.Downloading(.3f + i * .2f)) }))
                }
            }
        }
        for (e in two) {
            val said = compose.onNodeWithTag("real_stop_${e.pack}").performScrollTo().fetchSemanticsNode().config[SemanticsProperties.ContentDescription].joinToString(" ")
            assertTrue("the stop of « ${e.name} » says « $said »", e.name in said && "Arrêter le téléchargement" in said)
        }
    }
}
