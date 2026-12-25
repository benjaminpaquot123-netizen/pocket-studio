package com.pocketstudio.app.journey

import android.app.Application
import android.os.Looper
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.MainActivity
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.onboarding.LaunchRule
import com.pocketstudio.app.projects.NewProjectName
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.engine.NativeEngine
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.time.Duration

/** C18-parcours-14: leaving the app quickly, even twice, is not a crash: my song stays the open one (ProjectOpening). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class C18t49QuitteViteTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    private val app: Application get() = ApplicationProvider.getApplicationContext()
    private var scenario: ActivityScenario<MainActivity>? = null

    @Before
    fun freshInstall() {
        for (dir in listOf("projects", "projects-trash", "stems")) File(app.filesDir, dir).deleteRecursively()
        File(app.filesDir, "../shared_prefs").listFiles()?.forEach { app.getSharedPreferences(it.name.removeSuffix(".xml"), 0).edit().clear().commit() }
        app.getSharedPreferences("settings", 0).edit().putString("language", "fr").commit()
        SettingsStore.forgetForTests()
        NewProjectName.take()
        LaunchRule.askAtStartForTest = true
        shadowOf(app).grantPermissions(android.Manifest.permission.RECORD_AUDIO)
        forgetTheViewModelFactory()
        NativeEngine.sink = BenchEngine()
    }

    private fun forgetTheViewModelFactory() {
        ViewModelProvider.AndroidViewModelFactory::class.java.getDeclaredField("_instance").apply { isAccessible = true }.set(null, null)
    }

    @After
    fun end() {
        runCatching { scenario?.close() }
        com.pocketstudio.app.rhythm.ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
        NewProjectName.take()
        for (dir in listOf("projects", "projects-trash", "stems")) File(app.filesDir, dir).deleteRecursively()
        LaunchRule.askAtStartForTest = true
        SettingsStore.forgetForTests()
        forgetTheViewModelFactory()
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

    private fun await(what: String, seconds: Int = 40, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + seconds * 1000L
        while (!runCatching(ok).getOrDefault(false)) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
            runCatching { compose.waitForIdle() }
            if (System.currentTimeMillis() > end) throw AssertionError("$what: not in time. Tags: ${tags()}\nTexts: ${texts()}")
            Thread.sleep(5)
        }
        runCatching { compose.waitForIdle() }
    }

    private fun tags(): String = runCatching {
        compose.onAllNodes(SemanticsMatcher("tagged") { it.config.contains(SemanticsProperties.TestTag) })
            .fetchSemanticsNodes().map { it.config[SemanticsProperties.TestTag] }.takeLast(70).joinToString(" ")
    }.getOrDefault("?")

    private fun texts(): List<String> = runCatching {
        compose.onAllNodes(SemanticsMatcher("text") { it.config.contains(SemanticsProperties.Text) || it.config.contains(SemanticsProperties.EditableText) }, useUnmergedTree = true)
            .fetchSemanticsNodes().flatMap { n -> n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } + listOfNotNull(n.config.getOrNull(SemanticsProperties.EditableText)?.text) }
    }.getOrDefault(emptyList())

    private fun shown(tag: String) = runCatching { compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty() }.getOrDefault(false)

    private fun tap(tag: String) {
        await("$tag on screen") { shown(tag) }
        val node = compose.onAllNodesWithTag(tag).onFirst()
        if (!node.isDisplayed()) runCatching { node.performScrollTo() }
        node.performClick()
        runCatching { compose.waitForIdle() }
        await("after $tag") { true }
    }

    private fun launch() {
        scenario = ActivityScenario.launch(MainActivity::class.java)
        await("the first screen") { shown("welcome") || shown("launch") }
        vm()
    }

    /** The welcome's demo, in the Mode simple. */
    private fun demo() {
        tap("welcome_demo"); if (shown("mode_card_simple")) tap("mode_card_simple")
        await("the demo") { !shown("welcome") && !shown("mode_step") && names().isNotEmpty() }
    }
    private fun names() = com.pocketstudio.app.projects.projectCatalog(app).list().map { it.name }

    private fun currentId() = com.pocketstudio.app.projects.CurrentProject.get(app)

    /** 14. The app opened then left at once by its user, twice, without any crash: my song opens as usual the third time. */
    @Test
    fun leavingTheAppQuicklyTwiceIsNotTakenForACrash() {
        launch(); demo(); val id = currentId()
        compose.mainClock.advanceTimeBy(4_000)
        repeat(3) {
            scenario!!.moveToState(androidx.lifecycle.Lifecycle.State.CREATED)  // on the phone: Home, then swiped away
            scenario!!.onActivity { it.viewModelStore.clear(); it.recreate() }
            scenario!!.moveToState(androidx.lifecycle.Lifecycle.State.RESUMED)
            await("opened again") { shown("thumb_bar") || shown("launch") || shown("projects") }
        }
        assertEquals("my song is no longer the open one, nothing had crashed: ${texts().take(6)}", id, currentId())
    }

    // --- Left while « Ouverture du projet… » still shows: the song is read, no screen of it exists yet.

    private fun aSong() {
        com.pocketstudio.app.rhythm.ProjectOpening.projectStore(app).save("p-nuit", com.pocketstudio.model.Project(name = "Nuit"))
        com.pocketstudio.app.projects.CurrentProject.set(app, "p-nuit")
    }

    /** One opening read; [left]: then the app put behind and swiped away (else it closed by itself). */
    private fun opened(left: Boolean): com.pocketstudio.app.rhythm.OpenedProject {
        val activity = org.robolectric.Robolectric.buildActivity(androidx.activity.ComponentActivity::class.java).setup()
        val o = kotlinx.coroutines.runBlocking { com.pocketstudio.app.rhythm.ProjectOpening.prepare(app) }
        com.pocketstudio.app.rhythm.ProjectOpening.forget(o)
        if (left) activity.pause().stop().destroy()
        return o
    }

    /** 14, on a song long to read: left twice before its screens, it opens the third time and nothing is said of a crash. */
    @Test
    fun leavingTwiceWhileTheSongIsStillReadIsNotTakenForACrash() {
        aSong()
        repeat(2) { opened(left = true) }
        val third = opened(left = true)
        assertEquals("taken for a crash: ${third.notice}", listOf<Any>("p-nuit", false), listOf(third.id, third.rescued))
    }

    /** Leaving takes back that opening alone: the crashes before it still count, the rescue still comes. */
    @Test
    fun leavingOnceDoesNotForgetTheCrashesBefore() {
        aSong()
        opened(left = false); opened(left = true); opened(left = false)
        assertEquals("two crashes, one quick leave", true, opened(left = false).rescued)
    }
}
