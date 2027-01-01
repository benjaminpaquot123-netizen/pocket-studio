package com.pocketstudio.app.onboarding

import android.app.Application
import android.os.Looper
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.MainActivity
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.engine.NativeEngine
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
import java.lang.reflect.Modifier
import java.time.Duration

/**
 * S-accueil-2, what P-58 left: after Pad Live, a song opened from « Mes projets », then the home: it is at its top.
 * The whole app, its activity rebuilt on each project as on the phone.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-hdpi", fontScale = 1.3f)
class RepGelHomeTest {
    @get:Rule val compose = createEmptyComposeRule()

    private val app: Application get() = ApplicationProvider.getApplicationContext()
    private var scenario: ActivityScenario<MainActivity>? = null

    /** What a new process knows of the home's height: nothing. */
    private fun newProcess() = HomeHeight::class.java.declaredFields.filterNot { Modifier.isFinal(it.modifiers) }.forEach { f ->
        f.isAccessible = true
        when (f.type) {
            Int::class.javaPrimitiveType -> f.setInt(null, 0)
            Boolean::class.javaPrimitiveType -> f.setBoolean(null, false)
            else -> f.set(null, null)
        }
    }

    private fun clean() {
        for (dir in listOf("projects", "projects-trash", "stems")) File(app.filesDir, dir).deleteRecursively()
        LaunchRule.askAtStartForTest = true
        SettingsStore.forgetForTests()
        ViewModelProvider.AndroidViewModelFactory::class.java.getDeclaredField("_instance").apply { isAccessible = true }.set(null, null)
        newProcess()
    }

    @Before
    fun fresh() {
        clean()
        File(app.filesDir, "../shared_prefs").listFiles()?.forEach { app.getSharedPreferences(it.name.removeSuffix(".xml"), 0).edit().clear().commit() }
        SettingsStore.update(app) { it.copy(guideSeen = true, simpleMode = false, language = com.pocketstudio.model.i18n.Lang.FR) }
        shadowOf(app).grantPermissions(android.Manifest.permission.RECORD_AUDIO)
        NativeEngine.sink = BenchEngine()
    }

    @After
    fun end() {
        runCatching { scenario?.close() }
        com.pocketstudio.app.rhythm.ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
        clean()
    }

    private fun vm(): RhythmViewModel {
        lateinit var v: RhythmViewModel
        scenario!!.onActivity { a ->
            v = ViewModelProvider(a)[RhythmViewModel::class.java]
            val lib = ViewModelProvider(a)[com.pocketstudio.app.library.SoundLibraryViewModel::class.java]
            if (lib.kitCache.isEmpty()) for (voice in 0 until 64) {
                lib.kitCache[voice] = com.pocketstudio.app.audio.Pcm(FloatArray(2 * 9600) { k -> 0.5f * kotlin.math.sin(k * 0.01f) }, 2, com.pocketstudio.engine.OfflineExport.SAMPLE_RATE)
            }
        }
        return v
    }

    private fun tags(): String = runCatching {
        compose.onAllNodes(SemanticsMatcher("tagged") { it.config.contains(SemanticsProperties.TestTag) })
            .fetchSemanticsNodes().map { it.config[SemanticsProperties.TestTag] }.takeLast(60).joinToString(" ")
    }.getOrDefault("?")

    private fun await(what: String, seconds: Int = 40, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + seconds * 1000L
        while (!runCatching(ok).getOrDefault(false)) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
            runCatching { compose.waitForIdle() }
            if (System.currentTimeMillis() > end) throw AssertionError("$what: not in time. Tags: ${tags()}")
            Thread.sleep(5)
        }
        runCatching { compose.waitForIdle() }
    }

    private fun shown(tag: String) = runCatching { compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty() }.getOrDefault(false)

    private fun tap(tag: String) {
        await("$tag on screen") { shown(tag) }
        val node = compose.onAllNodesWithTag(tag).onFirst()
        if (!node.isDisplayed()) runCatching { node.performScrollTo() }
        node.performClick()
        runCatching { compose.waitForIdle() }
    }

    private fun height() = compose.onNodeWithTag("launch").fetchSemanticsNode().config[SemanticsProperties.VerticalScrollAxisRange].value()

    /** The home scrolled, then Pad Live opened from its card, on its own project; the height left and the first song's id. */
    private fun fromTheHomeToPadLive(): Pair<Float, String> {
        scenario = ActivityScenario.launch(MainActivity::class.java)
        await("the home") { shown("launch") }
        val song = vm().projectId
        compose.onNodeWithTag("launch").performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, 300f) }
        compose.waitForIdle()
        val left = height()
        assertTrue("set up: the home did not scroll", left > 100f)
        // Touched where it is, without moving the page.
        compose.onNodeWithTag("launch_padlive").performSemanticsAction(SemanticsActions.OnClick)
        await("Pad Live on its own project") { shown("padlive") && vm().projectId != song && !shown("project_opening") }
        return left to song
    }

    /** Pad Live › « Briques » (the Live page of its project) › Structure › « Mes projets » › [song]. */
    private fun openFromMyProjects(song: String) {
        tap("padlive_more")
        tap("padlive_live")
        await("the studio") { !shown("padlive") }
        tap("tab_Structure")
        tap("thumb_projects")
        tap("project_$song")
        await("the song open") { vm().projectId == song && shown("thumb_bar") && !shown("projects") && !shown("project_opening") }
    }

    /** [songs] being read again, those it knows still shown (the home keeps its height), until the next refresh. */
    @Suppress("UNCHECKED_CAST")
    private fun reading(songs: com.pocketstudio.app.projects.ProjectsViewModel) {
        val state = songs.javaClass.getDeclaredField("_state").apply { isAccessible = true }.get(songs)
            as kotlinx.coroutines.flow.MutableStateFlow<com.pocketstudio.app.projects.ProjectsUi>
        state.value = state.value.copy(loading = true)
    }

    private fun backToTheHome() {
        repeat(6) {
            if (shown("launch")) return
            scenario!!.onActivity { it.onBackPressedDispatcher.onBackPressed() }
            repeat(5) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100)); runCatching { compose.waitForIdle() } }
        }
        await("the home again") { shown("launch") }
    }

    @Test
    fun aSongOpenedAfterPadLiveLeavesTheHomeAtItsTop() {
        val (_, song) = fromTheHomeToPadLive()
        openFromMyProjects(song)
        backToTheHome()
        assertEquals(0f, height(), 1f)
    }

    /** The same, the app ended by the phone while Pad Live shows: what was written is forgotten too. */
    @Test
    fun aSongOpenedAfterPadLiveAndAnAppEndedLeavesTheHomeAtItsTop() {
        val (_, song) = fromTheHomeToPadLive()
        newProcess()
        openFromMyProjects(song)
        newProcess()
        backToTheHome()
        assertEquals(0f, height(), 1f)
    }

    /** The song of before opens again under the home once it shows (« Continuer »; the list of songs read late): the home stays where it is. */
    @Test
    fun theSongOfBeforeOpenedAgainUnderTheHomeMovesNothing() {
        val (left, song) = fromTheHomeToPadLive()
        lateinit var songs: com.pocketstudio.app.projects.ProjectsViewModel
        scenario!!.onActivity { songs = ViewModelProvider(it)[com.pocketstudio.app.projects.ProjectsViewModel::class.java] }
        reading(songs)
        await("set up: the list not read") { songs.state.value.loading }
        tap("padlive_back")
        await("the home again") { shown("launch") }
        assertEquals("as soon as it shows", left, height(), 1f)
        assertTrue("set up: the song of before is open already", vm().projectId != song)
        songs.refresh()
        await("the home, the song of before under it") { shown("launch") && vm().projectId == song && !shown("project_opening") }
        assertEquals(left, height(), 1f)
    }

    /** Pad Live's own project opened is no other song: its « ← » finds the home where it was left. */
    @Test
    fun control_backFromPadLiveTheHomeIsWhereItWasLeft() {
        val (left, _) = fromTheHomeToPadLive()
        tap("padlive_back")
        await("the home again") { shown("launch") }
        assertEquals(left, height(), 1f)
    }
}
