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

/**
 * Lot C18T-32, C18-parcours-11: the assistant left half way and the app closed by the phone; back, it is open at the same
 * step with the same choices. The first test is CHERCHE-18's own, the two others are stricter.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class C18t32RetourAssistantTest {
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

    /** The app killed by the phone in the background, then opened again from the recent apps (its saved state given back). */
    private fun killedAndReopened() {
        // Used a moment first: an app gone within 3 s of its opening, twice, is taken for a song that crashes it (ProjectOpening).
        compose.mainClock.advanceTimeBy(4_000)
        scenario!!.onActivity { it.viewModelStore.clear(); it.recreate() }
        // The song is read first (« Ouverture du projet… »), its screens come after: they are what is looked at.
        await("opened again") { !shown("project_opening") && (shown("thumb_bar") || shown("wizard") || shown("launch") || shown("projects")) }
    }

    private fun launch() {
        scenario = ActivityScenario.launch(MainActivity::class.java)
        await("the first screen") { shown("welcome") || shown("launch") }
        vm()
    }
    /** 2. The assistant half way, the app killed by the phone: the assistant is still there, or the screen says why not. */
    @Test
    fun theAssistantIsStillThereAfterAKill() {
        launch(); tap("welcome_guided"); if (shown("mode_card_simple")) tap("mode_card_simple")
        await("the assistant") { shown("wizard") }
        killedAndReopened()
        assertTrue("the assistant I was in is gone, without a word: ${texts().takeLast(12)}", shown("wizard") || shown("launch"))
    }

    /** The same, the song long to read as the app comes back (a phone under load): the assistant shows once it is read. */
    @Test
    fun theAssistantIsStillThereAfterAKillOnASlowOpening() {
        launch(); tap("welcome_guided"); if (shown("mode_card_simple")) tap("mode_card_simple")
        await("the assistant") { shown("wizard") }
        com.pocketstudio.app.rhythm.ClosingSaves.launch { kotlinx.coroutines.delay(1_500) }  // the opening waits for it
        killedAndReopened()
        assertTrue("the assistant I was in is gone, without a word: ${texts().takeLast(12)}", shown("wizard") || shown("launch"))
    }

    /** The same, half way: the step, the style, the mood, the sounds and the length chosen are all found again. */
    @Test
    fun theAssistantComesBackAtTheSameStepWithMyChoices() {
        launch(); tap("welcome_guided"); if (shown("mode_card_simple")) tap("mode_card_simple")
        await("the assistant") { shown("wizard") }
        val lib = library()
        lib.chooseStyle("jump_up")
        lib.setMood(com.pocketstudio.model.StarterWizard.Mood.Happy)
        lib.setShort(true)
        lib.next(); lib.next()
        val role = lib.wizard.value.style!!.lines.first().role
        val category = com.pocketstudio.app.library.soundCategories(role, "jump_up", emptyList()).first { it.options.size > 1 }
        lib.setCategory(role, category.id)
        lib.choose(role, category.options[1])
        lib.setRowEnabled(lib.wizard.value.style!!.lines[1].role, false)
        lib.chooseBassGrid(com.pocketstudio.model.BassPatterns.ALL.first().id)
        lib.stopPreview()
        await("choices shown") { true }
        val before = lib.wizard.value
        killedAndReopened()
        val after = library()
        assertTrue("the same library view model: nothing was killed", after !== lib)
        await("the assistant again") { shown("wizard") && after.wizard.value.rows.isNotEmpty() }
        val now = after.wizard.value
        org.junit.Assert.assertEquals(before.current, now.current)
        org.junit.Assert.assertEquals(before.styleId, now.styleId)
        org.junit.Assert.assertEquals(before.mood, now.mood)
        org.junit.Assert.assertEquals(before.short, now.short)
        org.junit.Assert.assertEquals(before.bassGrid, now.bassGrid)
        org.junit.Assert.assertEquals(before.rows, now.rows)
        org.junit.Assert.assertEquals(before.parts, now.parts)
    }

    /** An assistant closed stays closed: the app reopened shows no assistant nobody asked for. */
    @Test
    fun aClosedAssistantStaysClosed() {
        launch(); tap("welcome_guided"); if (shown("mode_card_simple")) tap("mode_card_simple")
        await("the assistant") { shown("wizard") }
        library().closeWizard()
        await("closed") { !shown("wizard") }
        killedAndReopened()
        assertTrue("the assistant came back by itself", !shown("wizard"))
    }

    private fun library(): com.pocketstudio.app.library.SoundLibraryViewModel {
        lateinit var v: com.pocketstudio.app.library.SoundLibraryViewModel
        scenario!!.onActivity { v = ViewModelProvider(it)[com.pocketstudio.app.library.SoundLibraryViewModel::class.java] }
        return v
    }
}
