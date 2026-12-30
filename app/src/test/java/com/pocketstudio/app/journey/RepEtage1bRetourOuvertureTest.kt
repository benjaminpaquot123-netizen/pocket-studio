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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.time.Duration
import java.util.concurrent.CountDownLatch

/**
 * REP-ETAGE-1B: Back given while « Ouverture du projet… » shows (the song made is still read, slowly here: a save still
 * closing holds it) leads home, as it does once the screens are there; it no longer closes the app.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class RepEtage1bRetourOuvertureTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    private val app: Application get() = ApplicationProvider.getApplicationContext()
    private var scenario: ActivityScenario<MainActivity>? = null
    private val hold = CountDownLatch(1)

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
        hold.countDown()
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

    private fun names() = com.pocketstudio.app.projects.projectCatalog(app).list().map { it.name }

    /** The next song opened stays « Ouverture du projet… » until [hold] is released (at most 10 s): its opening waits for the saves. */
    private fun slowOpening() = com.pocketstudio.app.rhythm.ClosingSaves.launch { while (hold.count > 0) kotlinx.coroutines.delay(5) }

    private fun back() = scenario!!.onActivity { it.onBackPressedDispatcher.onBackPressed() }

    private fun leaving(): Boolean {
        var leaving = false
        scenario!!.onActivity { leaving = it.isFinishing || shadowOf(it).let { s -> s.isTaskMovedToBack() } }
        return leaving
    }

    private fun songStillRead() {
        launch(); slowOpening()
        tap("welcome_empty"); if (shown("mode_card_pro")) tap("mode_card_pro")
        await("the song made, still read") { shown("project_opening") && names().isNotEmpty() }
    }

    /** Once is enough, and pressing again while nothing moves does no harm: home, not out of the app. */
    @Test
    fun backWhileTheSongMadeIsStillReadLeadsHome() {
        songStillRead()
        repeat(3) { back() }
        assertFalse("Back closed the app while the song was read", leaving())
        assertTrue("the song is still read", shown("project_opening"))
        hold.countDown()
        await("home") { shown("launch") }
        assertFalse("Back closed the app once the song was read", leaving())
    }

    /** « Créer et écouter », left while its song is read: the music that starts with the screens does not go on behind home. */
    @Test
    fun aSongThatPlaysByItselfIsQuietOnceHome() {
        songStillRead()
        com.pocketstudio.app.rhythm.PendingNotice.playOnOpen(com.pocketstudio.app.projects.CurrentProject.get(app))
        back()
        hold.countDown()
        await("home") { shown("launch") }
        await("the music stopped") { !vm().transport.value.playing }
        compose.mainClock.advanceTimeBy(5_000)
        await("still quiet") { true }
        assertFalse("the song plays behind the home screen", vm().transport.value.playing)
        assertFalse("the song would start later", com.pocketstudio.app.rhythm.PendingNotice.takePlay(com.pocketstudio.app.projects.CurrentProject.get(app)))
    }

    /** Nobody gave Back: the song made shows, as before. */
    @Test
    fun withoutBackTheSongMadeShows() {
        songStillRead()
        hold.countDown()
        await("the song") { shown("thumb_bar") }
        compose.mainClock.advanceTimeBy(3_000)
        assertFalse("home, though nobody gave Back", shown("launch"))
        back()
        await("home by a Back given on the song") { shown("launch") }
    }

    /** The app just started, nothing of it seen yet: Back leaves it at once, as before. */
    @Test
    fun backAtTheStartOfTheAppLeavesIt() {
        launch(); tap("welcome_empty"); if (shown("mode_card_pro")) tap("mode_card_pro")
        await("the song") { shown("thumb_bar") }
        scenario!!.close(); com.pocketstudio.app.rhythm.ClosingSaves.awaitIdleBlocking(15_000); forgetTheViewModelFactory()
        slowOpening()
        scenario = ActivityScenario.launch(MainActivity::class.java)
        await("the song read at the start") { shown("project_opening") }
        back()
        assertTrue("Back at the start of the app does nothing", leaving())
    }
}
