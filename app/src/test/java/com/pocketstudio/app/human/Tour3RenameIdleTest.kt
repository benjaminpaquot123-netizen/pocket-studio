package com.pocketstudio.app.human

import android.app.Application
import android.os.Looper
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.text.AnnotatedString
import org.robolectric.Shadows.shadowOf
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.activity.compose.setContent
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import androidx.compose.ui.platform.testTag
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.MainActivity
import com.pocketstudio.app.settings.SettingsStore
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Audit ultra round 3 (lot banc, seat B a: Mode simple, night theme): after « ecris » in « Nom du projet » (Mes projets ›
 * ⋮ › Renommer) the bench never came back. Verdict of zone 3 (Zone3DialogDiagTest): Robolectric, not the app: a text
 * field in any Compose dialog never lets Compose rest there. What a person does is checked here, without waiting for that
 * rest while the window is open (frames instead): the name typed in the window, « OK », the project renamed on the list,
 * and once the window is closed the screen comes back to rest. To check on a phone too (recette: rename a project).
 */
abstract class Tour3RenameIdleBase(private val theme: String, private val slowOpeningMs: Long = 0) {
    /** PLAN-RESTE 4.5: the state inherited from the test before must be pristine (else: red, naming that test). */
    @get:Rule
    val pristine = BenchPristineRule()
    @get:Rule
    val compose = composeRule()

    private val app: Application get() = ApplicationProvider.getApplicationContext()
    private var scenario: ActivityScenario<MainActivity>? = null

    companion object {
        /**
         * The compose rule of the rename tests and of [Tour3RenameEffectsIdleTest], which checks how its effects run. Lot
         * « banc-fin »: the v2 rule (a standard test dispatcher for the effects): a value an app's flow emits on another
         * thread resumes its collector on the main thread, when the test's clock runs, as Compose's UI dispatcher does on a
         * phone. The v1 rule (an unconfined dispatcher) resumed it on the emitting thread, and the screen's state written
         * there, against the main thread composing, was sometimes never recomposed (« Mes projets » stuck on « loading »).
         */
        fun composeRule() = androidx.compose.ui.test.junit4.v2.createEmptyComposeRule()
    }

    @After
    fun close() {
        scenario?.close()
        com.pocketstudio.app.rhythm.ClosingSaves.awaitIdleBlocking(15_000)
        com.pocketstudio.app.onboarding.LaunchRule.askAtStartForTest = true
        SettingsStore.forgetForTests()
        // PLAN-RESTE 4.5: the ViewModel factory kept this test's Application (as HumanTester.end).
        androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory::class.java.getDeclaredField("_instance").apply { isAccessible = true }.set(null, null)
    }

    private val projectMenu = androidx.compose.ui.test.SemanticsMatcher("a project's ⋮") { n ->
        n.config.getOrElse(androidx.compose.ui.semantics.SemanticsProperties.TestTag) { "" }.startsWith("project_menu_")
    }

    private fun shown(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()

    /** Waits for [ok]; on a timeout, fails naming every tag on screen (a red says where it stood). */
    private fun waitOrSay(ms: Long, ok: () -> Boolean) {
        runCatching { compose.waitUntil(ms) { ok() } }.onFailure {
            val tags = compose.onAllNodes(androidx.compose.ui.test.SemanticsMatcher("tagged") { n -> SemanticsProperties.TestTag in n.config })
                .fetchSemanticsNodes(atLeastOneRootRequired = false).map { n -> n.config[SemanticsProperties.TestTag] }
            throw AssertionError("Tour3RenameIdleTest: waited $ms ms; tags shown: $tags", it)
        }
    }

    @Test
    fun aProjectRenamedInSimpleModeKeepsItsNewName() = renameAProject(simple = true, theme = theme)

    private fun renameAProject(simple: Boolean, theme: String) {
        // A phone just set up (as ForegroundSoundTest): no project, no preference left by a test before.
        for (d in listOf("projects", "projects-trash", "stems")) File(app.filesDir, d).deleteRecursively()
        File(app.filesDir, "../shared_prefs").listFiles()?.forEach { app.getSharedPreferences(it.name.removeSuffix(".xml"), 0).edit().clear().commit() }
        app.getSharedPreferences("settings", 0).edit()
            .putString("language", "fr").putBoolean("simpleMode", simple).putBoolean("guideSeen", !simple).putString("theme", theme).commit()
        SettingsStore.forgetForTests()
        // The project to rename, on the phone and open (as GestureFuzzTest): the list never waits for the starter's first write.
        val id = "renommer-" + System.nanoTime()
        com.pocketstudio.model.ProjectStore(File(app.filesDir, "projects")).save(id, com.pocketstudio.model.Project(name = "Mon premier rythme").sanitized())
        com.pocketstudio.app.projects.CurrentProject.set(app, id)
        androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory::class.java.getDeclaredField("_instance").apply { isAccessible = true }.set(null, null)
        // Lot RENAME-R: a save of the screen before still being written when the app opens (as on a phone): the project is
        // read off the main thread after it ([ProjectOpening.prepare]), so the welcome comes once Compose already rests.
        if (slowOpeningMs > 0) com.pocketstudio.app.rhythm.ClosingSaves.launch { kotlinx.coroutines.delay(slowOpeningMs) }
        val t0 = System.currentTimeMillis()
        scenario = ActivityScenario.launch(MainActivity::class.java)
        compose.waitForIdle()
        println("Tour3RenameIdleTest($theme): launched in ${System.currentTimeMillis() - t0} ms, ${BenchPristine.workerCount()} workers, opening shown=${shown("project_opening")}")
        // The seat's way: the welcome's « Plus tard », the project's name on top, its ⋮, « Renommer », the field.
        // Banc fiable 1.2 (red twice by luck, 2026-11-08: « no project's ⋮ », still on the pads): a window of the start
        // (the welcome, the launch's choice) can come just after the first look and take the touch. As a person does, look
        // again and touch « Mes projets » again, three times at most; the screen's rest is awaited before each touch.
        for (attempt in 1..3) {
            compose.waitForIdle()
            // Tour 9 (lot flash): « Plus tard » sits below the fold, as a finger does the welcome is scrolled to it first
            // (touched unscrolled, the touch was lost and the test went on touching « Mes projets » through the welcome,
            // which a window of its own let it do; drawn over the studio now, the studio under it is out of reach).
            pastTheStart()
            compose.onNodeWithTag("top_projects").performClick()
            val opened = runCatching { compose.waitUntil(7_000) { compose.onAllNodes(projectMenu).fetchSemanticsNodes().isNotEmpty() } }.isSuccess
            if (opened) break
            // Review of session 1: a retry is said, never silent (a start window taking the touch could be a phone's issue too).
            val where = compose.onAllNodes(androidx.compose.ui.test.SemanticsMatcher("placed") { n -> n.config.getOrNull(SemanticsProperties.TestTag) in setOf("welcome_later", "top_projects", "projects") })
                .fetchSemanticsNodes(atLeastOneRootRequired = false).joinToString(" ") { n -> "${n.config[SemanticsProperties.TestTag]}@${n.boundsInRoot}" }
            println("Tour3RenameIdleTest: « Mes projets » touched again (attempt ${attempt + 1}): the start's window took the touch; $where")
        }
        runCatching { compose.waitUntil(1_000) { compose.onAllNodes(projectMenu).fetchSemanticsNodes().isNotEmpty() } }.onFailure {
            val tags = compose.onAllNodes(androidx.compose.ui.test.SemanticsMatcher("tagged") { n -> androidx.compose.ui.semantics.SemanticsProperties.TestTag in n.config })
                .fetchSemanticsNodes(atLeastOneRootRequired = false).map { n -> n.config[androidx.compose.ui.semantics.SemanticsProperties.TestTag] }
            // PLAN-RESTE 4.5 (run A of banc45, red with every checked state pristine): what the app was doing, to name the cause.
            var inside = ""
            scenario?.onActivity { a ->
                val projects = runCatching { androidx.lifecycle.ViewModelProvider(a)[com.pocketstudio.app.projects.ProjectsViewModel::class.java].state.value }.getOrNull()
                val rhythm = runCatching { androidx.lifecycle.ViewModelProvider(a)[com.pocketstudio.app.rhythm.RhythmViewModel::class.java] }.getOrNull()
                inside = "projects: loading=${projects?.loading} n=${projects?.projects?.size} busy=${projects?.busy} message=${projects?.message}; " +
                    "rhythm: projectId=${rhythm?.projectId} app=${rhythm?.getApplication<Application>()?.hashCode()} (test's ${app.hashCode()}); " +
                    "current=${com.pocketstudio.app.projects.CurrentProject.get(app)} saved=$id listed=${com.pocketstudio.model.ProjectStore(File(app.filesDir, "projects")).list()}; " +
                    "guideSeen=${SettingsStore.state.value.guideSeen}"
            }
            // Where the nodes a finger would touch are drawn (run 1 of banc45: the list held one project, no row composed, the
            // welcome's « Plus tard » clicked without effect): laid out or not, on screen or below it, the bubble over them.
            val m = app.resources.displayMetrics
            val placed = compose.onAllNodes(androidx.compose.ui.test.SemanticsMatcher("placed") { n ->
                n.config.getOrNull(SemanticsProperties.TestTag)?.let { t -> t in setOf("welcome", "welcome_later", "top_projects", "projects", "retours_bubble") || t.startsWith("project_menu_") } == true
            }).fetchSemanticsNodes(atLeastOneRootRequired = false).joinToString(" | ") { n ->
                "${n.config[SemanticsProperties.TestTag]} root=${n.boundsInRoot} window=${n.boundsInWindow} size=${n.size} placed=${n.layoutInfo.isPlaced}"
            }
            val windows = runCatching { BenchWindows.windows().joinToString(" | ") { w -> "type ${w.params.type} ${w.view.width}x${w.view.height} drawn=${w.drawn(m)} attached=${w.view.isAttachedToWindow} laidOut=${w.view.isLaidOut}" } }.getOrElse { "? $it" }
            val roots = compose.onAllNodes(androidx.compose.ui.test.isRoot()).fetchSemanticsNodes(atLeastOneRootRequired = false).joinToString(",") { "${it.size}" }
            val looper = "mainLooper paused=${shadowOf(Looper.getMainLooper()).isPaused} choreographerPaused=${runCatching { org.robolectric.shadows.ShadowChoreographer.isPaused() }.getOrNull()} screen=${m.widthPixels}x${m.heightPixels} density=${m.density} fontScale=${app.resources.configuration.fontScale} roots=[$roots] theme=${SettingsStore.state.value.theme} uiScale=${SettingsStore.state.value.uiScale} simple=${SettingsStore.state.value.simpleMode}"
            // Run 4 of banc45: the list held one project (loading=false in the view model) but the screen still showed none and
            // the welcome's button was never placed: the screens' flows seem not to reach them. Frames forced by hand, then the
            // recomposers and clocks, to tell a stalled frame clock from a lost collection.
            val recomposers = runCatching { androidx.compose.runtime.Recomposer.runningRecomposers.value.joinToString(",") { r -> "pending=${r.hasPendingWork}" } }.getOrElse { "? $it" }
            val clocks = "mainClock autoAdvance=${compose.mainClock.autoAdvance} time=${compose.mainClock.currentTime} Dispatchers.Main=${kotlinx.coroutines.Dispatchers.Main} lifecycle=${scenario?.state}"
            repeat(3) { runCatching { compose.mainClock.advanceTimeByFrame() }; shadowOf(Looper.getMainLooper()).idle() }
            runCatching { compose.waitForIdle() }
            val afterFrames = compose.onAllNodes(projectMenu).fetchSemanticsNodes(atLeastOneRootRequired = false).size
            val emptyShown = compose.onAllNodesWithTag("projects_empty").fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()
            error("no project's ⋮ in Mes projets; $inside; after 3 frames by hand: menus=$afterFrames emptyState=$emptyShown; recomposers: $recomposers; $clocks; app threads: ${BenchPristine.appThreads()} (${BenchPristine.workerCount()} workers); $looper; windows: $windows; placed: $placed; tags: $tags")
        }
        compose.onAllNodes(projectMenu)[0].performClick()
        compose.onNodeWithText("Renommer").performClick()
        // The window is open: no wait for Compose's rest (Robolectric's limit), frames go by instead.
        compose.runWithoutImplicitWait {
            frames()
            val field = node("project_name_field")
            assertTrue("the field shows the project's name", field.config.getOrNull(SemanticsProperties.EditableText)?.text?.isNotBlank() == true)
            compose.runOnUiThread { field.config[SemanticsActions.RequestFocus].action!!() }
            frames()
            compose.runOnUiThread { node("project_name_field").config[SemanticsActions.SetText].action!!(AnnotatedString("Révisions lofi")) }
            frames()
            assertEquals("Révisions lofi", node("project_name_field").config.getOrNull(SemanticsProperties.EditableText)?.text)
            compose.runOnUiThread { node("project_rename_ok").config[SemanticsActions.OnClick].action!!() }
            frames()
        }
        // The window closed: the screen rests again, the project has its new name.
        compose.waitUntil(20_000) { !shown("project_name_field") }
        compose.waitForIdle()
        compose.waitUntil(20_000) { compose.onAllNodes(hasText("Révisions lofi")).fetchSemanticsNodes().isNotEmpty() }
        println("Tour3RenameIdleTest($theme): renamed in ${System.currentTimeMillis() - t0} ms")
    }

    /**
     * Lot RENAME-R (CI 1080, 1084): the welcome can come after a first look. The project is read off the main thread
     * (« Ouverture du projet… », [com.pocketstudio.app.projects.ProjectGate]), which Compose's rest does not wait for.
     * So, as a person does, look again until « Mes projets » is on top, and touch « Plus tard » whenever the welcome
     * shows (once the opening's logo is gone, which would only take the touch to skip itself). At most 20 s, else red,
     * saying what covers the start.
     */
    private fun pastTheStart() {
        val deadline = System.currentTimeMillis() + 20_000
        while (true) {
            compose.waitForIdle()
            if (shown("top_projects")) return
            if (System.currentTimeMillis() > deadline) throw AssertionError("no « Mes projets » on top after 20 s: ${startState()}")
            if (shown("welcome_later") && !com.pocketstudio.app.onboarding.Intro.playing) compose.onNodeWithTag("welcome_later").performScrollTo().performClick()
            else Thread.sleep(20)
        }
    }

    /** What covers the start (the opening's logo, the welcome, « Que veux-tu faire ? »): said when « Mes projets » never shows. */
    private fun startState(): String {
        val tags = compose.onAllNodes(androidx.compose.ui.test.SemanticsMatcher("tagged") { n -> SemanticsProperties.TestTag in n.config })
            .fetchSemanticsNodes(atLeastOneRootRequired = false).map { n -> n.config[SemanticsProperties.TestTag] }
        return "introPlaying=${com.pocketstudio.app.onboarding.Intro.playing} guideSeen=${SettingsStore.state.value.guideSeen} " +
            "prefsGuideSeen=${app.getSharedPreferences("settings", 0).getBoolean("guideSeen", false)} lifecycle=${scenario?.state} " +
            "clock=${compose.mainClock.currentTime} tags=$tags"
    }

    private fun node(tag: String): SemanticsNode =
        compose.onAllNodesWithTag(tag).fetchSemanticsNodes(atLeastOneRootRequired = false).firstOrNull() ?: error("$tag absent")

    /** A few frames of the test clock and the main looper (a bounded wait, see the class). */
    private fun frames() = repeat(6) {
        compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idle()
    }
}

/** The night theme (seat B a of round 3). Banc fiable 1.2: one test, one activity a class (two in one class went red by order). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class Tour3RenameIdleTest : Tour3RenameIdleBase("Night")

/** The studio theme, in a class of its own (banc fiable 1.2). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class Tour3StudioRenameIdleTest : Tour3RenameIdleBase("Studio")

/**
 * Lot RENAME-R (CI 1080 and 1084, « Mes projets » never on top): the project read off the main thread after a save still
 * being written, « Ouverture du projet… » first and the welcome only after the test's first look. In a class of its own
 * (banc fiable 1.2).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class Tour3SlowOpeningRenameIdleTest : Tour3RenameIdleBase("Night", slowOpeningMs = 6_000)

/**
 * Round 3 (coordinator: seat E c, a track's « Name » field, the first typing unanswered for 5 min): the field the
 * renames share (NameField, SelectAllTextField, round 2's n° 26), alone, touched as a finger does (a real touch that
 * moves the cursor, as the bench's, not the semantics click of NameFieldTest), typed in, then the screen must rest.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class Tour3NameFieldIdleTest {
    /** PLAN-RESTE 4.5: the state inherited from the test before must be pristine (else: red, naming that test). */
    @get:Rule
    val pristine = BenchPristineRule()
    @get:Rule
    val compose = androidx.compose.ui.test.junit4.createComposeRule()

    private fun typeAndRest(shown: String) {
        compose.onNodeWithTag("field").performTouchInput { click() }
        compose.waitForIdle()
        compose.onNodeWithTag("field").performTextInput(" exam")
        val at = System.currentTimeMillis()
        compose.waitForIdle()
        compose.onNodeWithTag("field").performTextInput("Révisions lofi")
        compose.waitForIdle()
        assertTrue("idle again in ${System.currentTimeMillis() - at} ms", System.currentTimeMillis() - at < 30_000)
        compose.onNodeWithText(shown).assertExists()
    }

    @Test
    fun aNameFieldTouchedThenTypedInRests() {
        compose.setContent {
            com.pocketstudio.ui.PocketStudioTheme {
                var name by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("Mon premier rythme") }
                com.pocketstudio.app.ui.NameField(name, { name = it }, max = 40, label = "Nom du projet", modifier = androidx.compose.ui.Modifier.testTag("field"))
                androidx.compose.material3.Text("[$name]")
            }
        }
        typeAndRest("[ examRévisions lofi]")
    }

    @Test
    fun aSelectAllFieldTouchedThenTypedInRests() {
        compose.setContent {
            com.pocketstudio.ui.PocketStudioTheme {
                var name by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("Audio 1") }
                com.pocketstudio.app.ui.SelectAllTextField(name, { name = it }, modifier = androidx.compose.ui.Modifier.testTag("field"))
                androidx.compose.material3.Text("[$name]")
            }
        }
        typeAndRest("[ examRévisions lofi]")
    }
    /**
     * The project rename's own window (ScaledAlertDialog, its field rescaled), at night, without the app around it: the name
     * typed is the one the window confirms. No wait for Compose's rest while it is open (Robolectric's limit, Zone3DialogDiagTest).
     */
    @Test
    fun aNameFieldInTheRenameWindowTakesTheNameTyped() {
        // The window opens after setContent (whose own wait for rest would never end with it open).
        val open = androidx.compose.runtime.mutableStateOf(false)
        compose.setContent {
            com.pocketstudio.ui.PocketStudioTheme(com.pocketstudio.ui.Palettes.Dark) {
                var name by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("Mon premier rythme") }
                if (open.value) com.pocketstudio.ui.ScaledAlertDialog(
                    onDismissRequest = {},
                    title = { androidx.compose.material3.Text("Renommer") },
                    text = { com.pocketstudio.app.ui.NameField(name, { name = it }, max = 40, label = "Nom du projet", modifier = androidx.compose.ui.Modifier.testTag("field")) },
                    confirmButton = { androidx.compose.material3.Text("[$name]") },
                )
            }
        }
        compose.runWithoutImplicitWait {
            fun frames() = repeat(6) { compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idle() }
            fun field() = compose.onAllNodesWithTag("field").fetchSemanticsNodes(atLeastOneRootRequired = false).firstOrNull() ?: error("field absent")
            compose.runOnUiThread { open.value = true }
            frames()
            compose.runOnUiThread { field().config[SemanticsActions.RequestFocus].action!!() }
            frames()
            compose.runOnUiThread { field().config[SemanticsActions.SetText].action!!(AnnotatedString("Révisions lofi")) }
            frames()
            assertTrue(compose.onAllNodes(hasText("[Révisions lofi]")).fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty())
        }
    }
}

/**
 * Lot « banc-fin » (CI 42789204633, banc45 run 4, the quarantine of the two renames): « Mes projets » stayed on its first
 * frame (« loading », no row, no empty state) while its ViewModel held the project; the next value the list emitted
 * showed it at once. An app's flow collected by a screen (collectAsStateWithLifecycle: produceState) must write the
 * screen's state on the main thread, as on a phone, where the effects run on Compose's UI dispatcher. With the compose
 * rule of the rename tests, a value emitted on an IO thread (the list loaded by ProjectsViewModel) is checked here.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = HumanTester.PHONE)
class Tour3RenameEffectsIdleTest {
    /** PLAN-RESTE 4.5: the state inherited from the test before must be pristine (else: red, naming that test). */
    @get:Rule
    val pristine = BenchPristineRule()
    @get:Rule
    val compose = Tour3RenameIdleBase.composeRule()

    @Test
    fun aFlowEmittedOnAnIoThreadIsWrittenOnTheMainThread() {
        val flow = kotlinx.coroutines.flow.MutableStateFlow(0)
        val writers = java.util.concurrent.CopyOnWriteArrayList<Thread>()
        val scenario = ActivityScenario.launch(androidx.activity.ComponentActivity::class.java)
        try {
            scenario.onActivity { a ->
                a.setContent {
                    val shown = androidx.compose.runtime.produceState(0, flow) { flow.collect { writers += Thread.currentThread(); value = it } }
                    androidx.compose.material3.Text("[${shown.value}]")
                }
            }
            compose.waitForIdle()
            writers.clear()
            val io = Thread({ flow.value = 1 }, "io-emitter").apply { start(); join() }
            compose.waitUntil(5_000) { compose.onAllNodes(hasText("[1]")).fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty() }
            assertTrue("the value emitted on ${io.name} reached the screen", writers.isNotEmpty())
            val main = Looper.getMainLooper().thread
            assertTrue("written on the main thread (${main.name}), as a phone does: ${writers.map { it.name }.distinct()}", writers.all { it === main })
        } finally {
            scenario.close()
        }
    }
}
