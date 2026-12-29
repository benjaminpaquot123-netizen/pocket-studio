package com.pocketstudio.app.instruments

import android.app.Application
import android.os.Looper
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.library.IndexState
import com.pocketstudio.app.library.PackStore
import com.pocketstudio.app.library.SoundLibraryViewModel
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.testutil.PinnedPackCatalogue
import com.pocketstudio.app.ui.realInstrumentsUi
import com.pocketstudio.model.MultiInstruments
import com.pocketstudio.model.SoundPacks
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
import java.time.Duration

/**
 * Lot C18T-76B, point 1 (rests of C18-rythme-167 and 182), as the app shows the list ([realInstrumentsUi]): « Un vrai
 * instrument qui ne se télécharge pas le dit sur l'écran où je l'ai lancé, avec la raison. » and « Sans réseau, les vrais
 * instruments disent qu'il faut une connexion et proposent « Réessayer », au lieu de « Bientôt disponible ». »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t76bInstrumentsTest {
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

    private val index get() = SoundPacks.parseIndex(
        """{"packs":[{"id":"${piano.pack}","name":"${piano.name}","file":"${piano.pack}.zip","sha256":"${"a".repeat(64)}","sizeBytes":4000000,"family":"${MultiInstruments.FAMILY}"}]}""",
    )

    private fun shown(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().size

    private fun words(tag: String) = compose.onNodeWithTag(tag).fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text).orEmpty().joinToString { it.text }

    private fun waitFor(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 20_000
        while (System.currentTimeMillis() < end) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            compose.waitForIdle()
            if (ok()) return
            Thread.sleep(10)
        }
        throw AssertionError("never: $what")
    }

    private fun panel(lib: SoundLibraryViewModel) {
        val vm = RhythmViewModel(app)
        compose.setContent {
            PocketStudioTheme { Column(Modifier.verticalScroll(rememberScrollState())) { RealInstruments(realInstrumentsUi(vm, lib, 0) {}) } }
        }
        compose.waitForIdle()
    }

    @Test
    fun withoutNetworkItSaysSoAndReadsAgain() {
        PackStore.catalogueForTest = null
        panel(SoundLibraryViewModel(app))
        waitFor("offline said") { shown("real_offline") == 1 }
        assertEquals("not « Bientôt disponible »", 0, compose.onAllNodesWithText("Bientôt disponible", substring = true).fetchSemanticsNodes().size)
        PackStore.catalogueForTest = { index }
        compose.onNodeWithTag("real_retry").performScrollTo().performClick()
        waitFor("online again") { shown("real_offline") == 0 }
    }

    @Test
    fun aDownloadThatFailsIsSaidHere() {
        PackStore.catalogueForTest = { index }
        val lib = SoundLibraryViewModel(app)
        panel(lib)
        waitFor("the list") { lib.packs.value.index is IndexState.Ready }
        assertEquals("control: nothing said yet", 0, shown("real_message"))
        compose.onNodeWithTag("real_${piano.pack}").performScrollTo().performClick()
        waitFor("the failure") { lib.packs.value.downloading.isEmpty() && lib.packs.value.message != null }
        assertEquals("said on this screen", 1, shown("real_message"))
        assertTrue("with its reason: ${words("real_message")}", lib.packs.value.message!! in words("real_message"))
    }

    /** Control: with the network, no word of a connection. */
    @Test
    fun control_onlineNothingIsSaid() {
        PackStore.catalogueForTest = { index }
        val lib = SoundLibraryViewModel(app)
        panel(lib)
        waitFor("the list") { lib.packs.value.index is IndexState.Ready }
        assertEquals(0, shown("real_offline") + shown("real_message"))
    }
}
