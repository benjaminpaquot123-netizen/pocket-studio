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
import com.pocketstudio.app.projects.projectCatalog
import com.pocketstudio.app.remix.SongInfo
import com.pocketstudio.app.remix.StemStore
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

/** C18T-07: whole paths on the real [MainActivity], from the home screen: Back, the list still being read, the app killed. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class C18t07CreationsTest {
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

    /** The app killed by the phone in the background, then opened again from the recent apps (its saved state given back). */
    private fun killedAndReopened() {
        // Used a moment first: an app gone within 3 s of its opening, twice, is taken for a song that crashes it (ProjectOpening).
        compose.mainClock.advanceTimeBy(4_000)
        scenario!!.onActivity { it.viewModelStore.clear(); it.recreate() }
        await("rebuilt") { true }
    }

    private fun names() = projectCatalog(app).list().map { it.name }
    private fun openName() = vm().project.value.name

    private fun launch() {
        scenario = ActivityScenario.launch(MainActivity::class.java)
        await("the first screen") { shown("welcome") || shown("launch") }
        vm()
    }

    private fun separatedSong() {
        val dir = StemStore.dirFor(app, SET)
        dir.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        StemStore.commit(dir, "Ma chanson", 180.0, SongInfo(bpm = 98.0, firstBeat = 0.1, root = 9, minor = true))
    }

    private fun home() { repeat(5) { if (!shown("launch")) back() }; await("home") { shown("launch") } }

    /** The welcome's demo, in the Mode simple. */
    private fun demo() {
        tap("welcome_demo"); if (shown("mode_card_simple")) tap("mode_card_simple")
        await("the demo") { !shown("welcome") && !shown("mode_step") && names().isNotEmpty() }
    }
    private fun currentId() = com.pocketstudio.app.projects.CurrentProject.get(app)

    /** 3. « J'apprends » from the home screen, Back: the home screen, as for « Mes projets » and « Remixer ». */
    @Test
    fun backFromLearnGivesTheHomeScreenBack() {
        launch(); tap("welcome_empty"); if (shown("mode_card_pro")) tap("mode_card_pro")
        await("in") { !shown("welcome") }
        home(); tap("launch_learn"); await("the question") { shown("mode_step") }
        back()
        assertTrue("Back from « J'apprends » does not give the home screen back: ${tags().split(" ").take(8)}", shown("launch"))
    }

    /** 7. A separated song put into a song of mine, the app killed while it asks what to keep: it is still asked. */
    @Test
    fun aSongForMyProjectIsStillAskedAfterAKill() {
        separatedSong()
        launch(); demo()
        home(); tap("launch_remix"); tap("use_$SET"); tap("remix_dest_existing")
        tap("remix_dest_project_${currentId()}"); await("asked") { shown("song_import") || shown("song_import_put") || allTags().contains("song_import") }
        killedAndReopened()
        assertTrue("the song I put in my project is gone, without a word", allTags().contains("song_import") || vm().project.value.remix.setId == SET)
    }

    /** 12. « Mes missions » from the home screen, Back on the assistant it opens: the home screen. */
    @Test
    fun backFromMissionsGivesTheHomeScreenBack() {
        launch(); tap("welcome_empty"); if (shown("mode_card_pro")) tap("mode_card_pro")
        await("in") { !shown("welcome") }
        home(); tap("launch_missions"); await("the assistant") { shown("wizard") }
        back(); if (shown("wizard")) back()
        assertTrue("Back from « Mes missions » does not give the home screen back: ${tags().split(" ").take(8)}", shown("launch"))
    }

    /** 15. Pad Live touched while the list of my songs is still being read: my « Live » opens, not a second one. */
    @Test
    fun padLiveTouchedBeforeTheListIsReadOpensMyLive() {
        launch(); demo()
        home(); tap("launch_padlive"); await("Pad Live's project") { openName() == "Live" }; val live = currentId()
        home(); tap("launch_projects"); tap("project_${projectCatalog(app).list().first { it.id != live }.id}")
        await("my song again") { currentId() != live && currentId() != "no-project" }
        home()
        val read = java.util.concurrent.atomic.AtomicBoolean(false)
        scenario!!.onActivity { a ->
            ViewModelProvider(a)[com.pocketstudio.app.projects.ProjectsViewModel::class.java].apply {
                beforeOperationForTest = { while (!read.get()) kotlinx.coroutines.delay(20) }; listNotReadYetForTest(); refresh()
            }
        }
        await("the list is being read") { true }
        tap("launch_padlive"); read.set(true)
        await("Pad Live opened") { openName() == "Live" }
        assertEquals("the home of Pad Live: ${names()}", live, currentId())
        assertEquals("one « Live » in my list: ${names()}", 1, names().count { it == "Live" })
    }

    /** 16. « Enregistrer ma voix » after Pad Live, the list still being read: the microphone goes over my song, not over « Live ». */
    @Test
    fun myVoiceAfterPadLiveNeverGoesOverLive() {
        launch(); demo(); val song = currentId()
        home(); tap("launch_padlive"); await("Pad Live's project") { openName() == "Live" }; home()
        val read = java.util.concurrent.atomic.AtomicBoolean(false)
        scenario!!.onActivity { a ->
            ViewModelProvider(a)[com.pocketstudio.app.projects.ProjectsViewModel::class.java].apply {
                beforeOperationForTest = { while (!read.get()) kotlinx.coroutines.delay(20) }; listNotReadYetForTest(); refresh()
            }
        }
        await("the list is being read") { true }
        tap("launch_voice"); read.set(true)
        await("the microphone's page") { !shown("launch") }
        assertEquals("the song the microphone goes over: ${openName()}", song, currentId())
    }

    /** 16, the list unread already when I leave Pad Live for the home screen: the microphone still goes over my song. */
    @Test
    fun myVoiceWithTheListUnreadSinceBeforeHomeNeverGoesOverLive() {
        launch(); demo(); val song = currentId()
        home(); tap("launch_padlive"); await("Pad Live's project") { openName() == "Live" }
        val read = java.util.concurrent.atomic.AtomicBoolean(false)
        scenario!!.onActivity { a ->
            ViewModelProvider(a)[com.pocketstudio.app.projects.ProjectsViewModel::class.java].apply {
                beforeOperationForTest = { while (!read.get()) kotlinx.coroutines.delay(20) }; listNotReadYetForTest(); refresh()
            }
        }
        home(); tap("launch_voice"); read.set(true)
        await("the microphone's page") { !shown("launch") }
        await("my song under the microphone", seconds = 20) { currentId() == song }
    }

    /** V1-034. The assistant opened from the home screen (« Mes missions »), its ✕ touched: the home screen. */
    @Test
    fun theCrossOfTheAssistantGivesTheHomeScreenBack() {
        launch(); tap("welcome_empty"); if (shown("mode_card_pro")) tap("mode_card_pro")
        await("in") { !shown("welcome") }
        home(); tap("launch_missions"); await("the assistant") { shown("wizard") }
        tap("wizard_close"); if (shown("wizard_close_confirm")) tap("wizard_close_confirm")
        await("the assistant closed") { !shown("wizard") }
        assertTrue("the assistant's cross does not give the home screen back: ${tags().split(" ").take(8)}", shown("launch"))
    }

    /** V1-034's own control: the assistant opened from « Mes projets » (itself opened from the home screen) gives « Mes projets » back. */
    @Test
    fun controlTheCrossOfTheAssistantOverMyProjectsGivesThemBack() {
        launch(); tap("welcome_empty"); if (shown("mode_card_pro")) tap("mode_card_pro")
        await("in") { !shown("welcome") }
        home(); tap("launch_projects"); tap("project_wizard"); await("the assistant") { shown("wizard") }
        tap("wizard_close"); if (shown("wizard_close_confirm")) tap("wizard_close_confirm")
        await("the assistant closed") { !shown("wizard") }
        assertTrue("« Mes projets » is not back: ${tags().split(" ").take(8)}", shown("project_wizard") && !shown("launch"))
    }

    /** fichiers-39. Mix's « Partager » on a file that is gone: said on the screen, the export offered again, no menu. */
    @Test
    fun mixShareOfAFileGoneSaysItAndOffersTheExportAgain() {
        launch(); tap("welcome_empty"); if (shown("mode_card_pro")) tap("mode_card_pro")
        await("in") { !shown("welcome") }
        tap("tab_Mix")
        val gone = com.pocketstudio.app.export.WavExporter.newFile(app, "Parti")
        gone.delete()
        @Suppress("UNCHECKED_CAST")
        val export = RhythmViewModel::class.java.getDeclaredField("_export").apply { isAccessible = true }
            .get(vm()) as kotlinx.coroutines.flow.MutableStateFlow<com.pocketstudio.app.rhythm.ExportUi>
        export.value = export.value.copy(files = listOf(gone))
        await("the export's result") { shown("share") }
        while (shadowOf(app).nextStartedActivity != null) Unit
        tap("share")
        assertEquals("a share menu opened on a file that is gone", null, shadowOf(app).nextStartedActivity)
        await("the missing file is said") { shown("file_gone") }
        assertTrue("the export is not offered again", shown("file_gone_again"))
    }

    private fun allTags() = runCatching {
        compose.onAllNodes(SemanticsMatcher("tagged") { it.config.contains(SemanticsProperties.TestTag) })
            .fetchSemanticsNodes().joinToString(" ") { it.config[SemanticsProperties.TestTag] }
    }.getOrDefault("")

    companion object { const val SET = "c18creations00000000abcd" }
}
