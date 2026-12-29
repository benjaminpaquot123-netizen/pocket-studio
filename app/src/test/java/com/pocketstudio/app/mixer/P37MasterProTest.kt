package com.pocketstudio.app.mixer

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.rhythm.ClosingSaves
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.Insert
import com.pocketstudio.model.MasterPro
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import kotlin.coroutines.CoroutineContext

/** Lot P-37: the master's reference song, and the word of a full master. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class P37MasterProTest {
    @get:Rule val compose = createComposeRule()

    private class Sink : CommandSink {
        /** InstallReference's loudness, in order (NaN: none). */
        val references = java.util.Collections.synchronizedList(ArrayList<Float>())
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (type == 191) references += value
        }
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = 1
        override fun sampleFrames(handle: Long): Long = 0
        override fun sampleRelease(handle: Long) = Unit
        override fun exportCreate(): Long = 1
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    /** The screen's thread, stood in for: what a coroutine asks of it waits for [turn]. A reading lasts as long as the test wants. */
    private class ByHand : CoroutineDispatcher() {
        private val waiting = LinkedBlockingQueue<Runnable>()
        override fun dispatch(context: CoroutineContext, block: Runnable) { waiting += block }
        fun turn(): Boolean = waiting.poll(200, TimeUnit.MILLISECONDS)?.run() != null
    }

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val dir = File(app.filesDir, "references")
    private val projects = File(app.filesDir, "projects")
    private val thread = ByHand()
    private val sink = Sink()
    private val made = ArrayList<MasterProController>()

    private fun controller(p: MutableStateFlow<Project>, id: String) = MasterProController(
        CoroutineScope(thread), app, p,
        edit = { _, t -> p.value = p.value.let { q -> q.copy(mixer = q.mixer.copy(pro = t(q.mixer.pro ?: MasterPro()))) } },
        sync = {}, setInsertType = { _, _, _ -> }, setMonoBass = {}, projectId = { id },
    ).also { made += it }

    private fun referring(file: String, lufs: Float) =
        MutableStateFlow(Project(mixer = Mixer(pro = MasterPro(reference = file, referenceName = file, referenceLufs = lufs))))

    private fun readable(name: String) = FloatWav.write(File(dir, name), FloatArray(2_000) { 0.1f }, 0, 1_000, 2, 48_000)

    private fun until(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 20_000
        while (!ok()) {
            if (System.currentTimeMillis() > end) error("waited in vain: $what")
            thread.turn()
        }
    }

    @Before
    fun setUp() {
        listOf(dir, projects).forEach { it.deleteRecursively() }
        dir.mkdirs()
        NativeEngine.sink = sink
    }

    @After
    fun tearDown() {
        made.forEach { it.close() }  // the engine's reference is shared by every controller: none left for the next test
        ClosingSaves.awaitIdleBlocking(20_000)
        NativeEngine.sink = null
        I18n.lang = Lang.FR
    }

    private fun panel(c: MasterProController) {
        compose.setContent {
            PocketStudioTheme { Column(Modifier.background(com.pocketstudio.ui.Neon.Background).verticalScroll(rememberScrollState())) { MasterProPanel(MasterProActions(c, c.live)) } }
        }
        compose.onNodeWithTag("master_pro").performClick()
        compose.waitForIdle()
    }

    private fun shown(tag: String) = compose.onAllNodes(hasTestTag(tag)).fetchSemanticsNodes().isNotEmpty()

    /** S-16-6: « Le master est plein : l'avertissement orange n'apparaît que lorsque je demande la chaîne pro. » */
    @Test
    fun aFullMasterIsOnlySaidOnceTheChainIsAskedFor() {
        val full = Project().let { p -> p.copy(mixer = p.mixer.copy(master = List(p.mixer.master.size) { Insert.of(EffectType.CHORUS) })) }
        panel(controller(MutableStateFlow(full), "full"))
        assertTrue("warned before anything was asked", !shown("pro_chain_full"))
        compose.onNodeWithTag("pro_chain").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("pro_chain_full").performScrollTo().assertIsDisplayed()
        File("build/p37").mkdirs()
        File("build/p37/master-plein.png").outputStream().use {
            compose.onRoot().captureToImage().asAndroidBitmap().compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    /** S-16-6: the answer belongs to that touch: room made, then the master filled again, nothing was asked since. */
    @Test
    fun aMasterFilledAgainLaterIsNotSaidByItself() {
        fun with(n: Int) = Project().let { p -> p.copy(mixer = p.mixer.copy(master = List(p.mixer.master.size) { if (it < n) Insert.of(EffectType.CHORUS) else Insert() })) }
        val all = Project().mixer.master.size
        val project = MutableStateFlow(with(all))
        panel(controller(project, "again"))
        compose.onNodeWithTag("pro_chain").performScrollTo().performClick()
        compose.waitForIdle()
        assertTrue("the touch is answered", shown("pro_chain_full"))
        for (n in listOf(all - 1, all)) { project.value = with(n); compose.waitForIdle() }
        assertTrue("warned again though nothing was asked since", !shown("pro_chain_full"))
    }

    /** S-n8-3: « … n'en joue jamais une d'un autre projet »: the next project opens its panel before the first one closes. */
    @Test
    fun anotherProjectsReferenceIsOutWhileThisOnesIsRead() {
        listOf("a.wav", "b.wav").forEach(::readable)
        controller(referring("a.wav", -9f), "a").attach()
        until("the first project's reference") { sink.references.isNotEmpty() }
        assertEquals(listOf(-9f), sink.references.toList())
        controller(referring("b.wav", -14f), "b").attach()
        assertTrue("the other project's song is still in the engine while this one's is read", sink.references.last().isNaN())
        until("this project's reference") { sink.references.size >= 3 }
        assertEquals(-14f, sink.references.last())
    }

    /** S-n8-3: « Je change de référence : l'appli dit qu'elle la lit … ». */
    @Test
    fun theReadingOfAReferenceIsSaid() {
        readable("a.wav")
        panel(controller(referring("a.wav", -9f), "a"))
        assertTrue("already in the engine", sink.references.none { !it.isNaN() })
        compose.onNodeWithTag("pro_reference").performScrollTo().assertTextEquals("Lecture…").assertIsNotEnabled()
        until("the reference") { sink.references.any { !it.isNaN() } }
        compose.waitForIdle()
        compose.onNodeWithTag("pro_reference").assertTextEquals("Changer la référence").assertIsEnabled()
    }

    /** « Retirer » while it is read: nothing is being read any more, now or once the file has come. */
    @Test
    fun aReferenceTakenOutWhileItIsReadIsNoLongerSaidToBeRead() {
        readable("a.wav")
        val c = controller(referring("a.wav", -9f), "a")
        panel(c)
        c.clearReference()
        compose.waitForIdle()
        compose.onNodeWithTag("pro_reference").performScrollTo().assertTextEquals("Importer une référence").assertIsEnabled()
        repeat(5) { thread.turn() }
        compose.waitForIdle()
        compose.onNodeWithTag("pro_reference").assertTextEquals("Importer une référence").assertIsEnabled()
        assertTrue("it came back in the engine", sink.references.last().isNaN())
    }

    /** S-n8-4 and S-47a-3: « Un fichier de référence illisible : le message dit qu'il s'agit de la référence. » */
    @Test
    fun anUnreadableReferenceIsNamedAsTheReference() {
        File(dir, "a.wav").writeBytes(ByteArray(8))
        val c = controller(referring("a.wav", -9f), "a")
        c.attach()
        until("said") { c.live.value.error != null }
        assertEquals("Impossible de lire ce fichier de référence.", c.live.value.error)
        assertTrue("nothing plays in its place", sink.references.all { it.isNaN() })
    }

    /** The same sentence in every language. */
    @Test
    fun theSentenceIsTranslated() {
        val french = "Impossible de lire ce fichier de référence."
        for (l in Lang.entries.filter { it != Lang.FR }) {
            I18n.lang = l
            File(dir, "a.wav").delete()
            val c = controller(referring("a.wav", -9f), "a")
            c.attach()
            val said = org.json.JSONObject(File("../project-model/src/main/resources/i18n/${l.code}/p_37.json").readText()).getString(french)
            assertNotEquals(l.code, french, said)
            assertEquals(l.code, said, c.live.value.error)
        }
    }

    /** S-47a-2: « Je ferme l'appli juste après avoir changé de référence : elle est encore là à la réouverture. » */
    @Test
    fun aReferenceChangedJustBeforeClosingIsThereAtTheNextOpening() {
        listOf("p~1.wav", "p~2.wav").forEach(::readable)
        val store = ProjectStore(projects)
        val p = referring("p~1.wav", -9f)
        store.save("p", p.value)
        val c = controller(p, "p")
        // Changed, not saved yet; the project closes: the files are cleaned first, the save comes after.
        p.value = referring("p~2.wav", -14f).value
        c.close()
        ClosingSaves.launch { store.save("p", p.value) }
        ClosingSaves.awaitIdleBlocking(20_000)
        val again = MutableStateFlow(store.load("p")!!)
        assertEquals("p~2.wav", again.value.mixer.pro!!.reference)
        val next = controller(again, "p")
        next.attach()
        until("heard again") { sink.references.lastOrNull() == -14f || next.live.value.error != null }
        assertEquals(null, next.live.value.error)
    }

    /** The same, the app killed before its last save: the one the file still names is there. */
    @Test
    fun aClosingSaveThatNeverCameLeavesTheReferenceBefore() {
        listOf("p~1.wav", "p~2.wav").forEach(::readable)
        val store = ProjectStore(projects)
        val p = referring("p~1.wav", -9f)
        store.save("p", p.value)
        val c = controller(p, "p")
        p.value = referring("p~2.wav", -14f).value
        c.close()
        ClosingSaves.awaitIdleBlocking(20_000)
        assertTrue(File(dir, store.load("p")!!.mixer.pro!!.reference!!).isFile)
    }
}
