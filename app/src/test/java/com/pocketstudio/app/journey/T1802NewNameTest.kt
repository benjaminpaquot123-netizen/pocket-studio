package com.pocketstudio.app.journey

import android.app.Application
import android.os.Looper
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.onNodeWithTag
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.MainActivity
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.onboarding.LaunchRule
import com.pocketstudio.app.projects.NewProjectName
import com.pocketstudio.app.projects.projectCatalog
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

/**
 * Lot T18-02, V1-083 on the real [MainActivity]: « Je crée un morceau neuf avec l'assistant : le nom proposé est nouveau,
 * pas celui du précédent. » Every way to come back to « Nouveau morceau » after a song.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class T1802NewNameTest {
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

    /** The phone's Back, given to the window in front, as Android does: the dialog shown, else the activity. */
    private fun back() {
        val dialog = org.robolectric.shadows.ShadowDialog.getShownDialogs().lastOrNull { it.isShowing }
        scenario!!.onActivity { if (dialog is androidx.activity.ComponentDialog) dialog.onBackPressedDispatcher.onBackPressed() else it.onBackPressedDispatcher.onBackPressed() }
        await("a step back") { true }
    }

    private fun names() = projectCatalog(app).list().map { it.name }
    private fun openName() = vm().project.value.name

    private fun launch() {
        scenario = ActivityScenario.launch(MainActivity::class.java)
        await("the first screen") { shown("welcome") || shown("launch") }
        vm()
    }

    private fun home() { repeat(6) { if (!shown("launch")) back() }; await("home") { shown("launch") } }

    /** In the app with an empty song, the mode chosen: nothing is asked any more before a song. */
    private fun started() {
        launch(); tap("welcome_empty"); if (shown("mode_card_pro")) tap("mode_card_pro")
        await("in") { !shown("welcome") && names().isNotEmpty() }
    }

    /** The name line of « Nouveau morceau », as it is read. */
    private fun proposed(): String {
        await("the name line") { shown("new_project_name") }
        await("the list read") { true }
        return compose.onAllNodes(hasTestTag("new_project_name") or hasAnyAncestor(hasTestTag("new_project_name")), useUnmergedTree = true)
            .fetchSemanticsNodes().flatMap { it.config.getOrNull(SemanticsProperties.Text).orEmpty() }.joinToString(" ") { it.text }
    }

    /** The clock held while the field is there: its cursor blinks for ever, the page would never be at rest. */
    private fun typeName(name: String) {
        await("the name line") { shown("new_project_name") }
        compose.mainClock.autoAdvance = false
        compose.onNodeWithTag("new_project_name").performScrollTo().performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick)
        repeat(5) { compose.mainClock.advanceTimeBy(200); shadowOf(Looper.getMainLooper()).idle() }
        compose.onNodeWithTag("new_project_name_field").performTextReplacement(name)
        compose.onNodeWithTag("new_project_name_ok").performClick()
        compose.mainClock.advanceTimeBy(1_000)
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        await("typed") { name in proposed() }
    }

    /** « Fais-moi un morceau » from the page, to the song made. */
    private fun makeWithTheAssistant() {
        val before = names().size
        tap("starter_wizard"); await("the assistant") { shown("wizard") }
        tap("wizard_family_Techno"); tap("wizard_style_techno"); tap("wizard_style_choose_techno"); tap("wizard_create_now")
        await("the song made", seconds = 90) { names().size > before && !shown("wizard") && openName() in names() }
        vm()
    }

    private fun checkNew(how: String) {
        val line = proposed()
        val taken = names().filter { "« $it »" in line || line.contains(": $it ") }
        assertTrue("$how: the name of a song I have is proposed again: « $line », my songs: ${names()}", taken.isEmpty())
        assertTrue("$how: a new name is written in: « $line »", "Mon projet" in line)
    }

    /** From the home screen, twice, the first with a name of mine. */
    @Test
    fun fromTheHomeScreenTheNextNameIsNew() {
        started(); home(); tap("launch_new"); typeName("Nuit blanche"); makeWithTheAssistant()
        assertTrue("named as typed: ${names()}", "Nuit blanche" in names())
        home(); tap("launch_new"); checkNew("from the home screen")
        makeWithTheAssistant()
        assertFalse("the second song has the first one's name: ${names()}", names().count { it.startsWith("Nuit blanche") } > 1)
    }

    /** From « Mes projets », then « Nouveau projet » again. */
    @Test
    fun fromMyProjectsTheNextNameIsNew() {
        started(); home(); tap("launch_projects"); tap("project_new"); typeName("Nuit blanche"); makeWithTheAssistant()
        assertTrue("named as typed: ${names()}", "Nuit blanche" in names())
        home(); tap("launch_projects"); tap("project_new"); checkNew("from « Mes projets »")
    }

    /** An empty song with a name of mine, then one with the name written in. */
    @Test
    fun anEmptySongThenTheAssistantProposesANewName() {
        started(); home(); tap("launch_new"); typeName("Nuit blanche")
        val before = names().size
        tap("start_empty"); await("made") { names().size > before && openName() == "Nuit blanche" }
        home(); tap("launch_new"); checkNew("after an empty song")
        // The name written in, left as it is, is the empty song's: the next one is another.
        tap("start_empty"); await("made too") { names().size > before + 1 && openName().startsWith("Mon projet") }
        home(); tap("launch_new"); checkNew("after a song with the name written in")
    }

    /** The app killed and opened again, « Nouveau morceau » at once: the songs may not be read yet when the page opens. */
    @Test
    fun rightAfterAColdStartTheNameIsNew() {
        started(); home(); tap("launch_new"); tap("start_empty"); await("made") { names().size > 1 && openName().startsWith("Mon projet") }
        com.pocketstudio.app.rhythm.ClosingSaves.awaitIdleBlocking(15_000)
        scenario!!.close(); LaunchRule.askAtStartForTest = true; forgetTheViewModelFactory()
        NewProjectName.suggested = "Mon projet 1"  // as a new process has it
        launch(); tap("launch_new")
        await("a new name: ${names()}") { runCatching { checkNew("after a cold start") }.isSuccess }
    }
}
