package com.pocketstudio.app.journey

import android.app.Application
import android.os.Looper
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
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

/**
 * CHERCHE-18, zone « parcours »: whole creations on the real [MainActivity] (its rebuilds, its double-touch guard), touch
 * for touch, from an install to the song taken up again. Red on the frozen code: what the user should see.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class Cherche18ParcoursCreationsTest {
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
    private fun toast() = org.robolectric.shadows.ShadowToast.getTextOfLatestToast()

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
    private fun menuOf(id: String, line: String) {
        tap("project_menu_$id")
        await("the line $line") { compose.onAllNodesWithText(line, substring = true).fetchSemanticsNodes().isNotEmpty() }
        compose.onAllNodesWithText(line, substring = true).onFirst().performClick()
        await("after $line") { true }
    }

    /** 1. A beginner: the assistant to a song, killed, « Continuer ». */
    @Test
    fun theAssistantsSongIsThereAfterAKill() {
        launch(); tap("welcome_guided"); if (shown("mode_card_simple")) tap("mode_card_simple")
        tap("wizard_family_Techno")
        tap("wizard_style_techno"); tap("wizard_style_choose_techno"); tap("wizard_create_now")
        await("the song made", 90) { !shown("wizard") && vm().project.value.song.isNotEmpty() }
        val before = vm().project.value
        killedAndReopened(); await("open again") { vm().project.value.song.isNotEmpty() }
        assertEquals(before.name, openName()); assertEquals(before.song.size, vm().project.value.song.size)
        home(); tap("launch_continue"); assertEquals(before.name, openName())
    }

    /** 2. The assistant half way, the app killed by the phone: the assistant is still there, or the screen says why not. */
    @Test
    fun theAssistantIsStillThereAfterAKill() {
        launch(); tap("welcome_guided"); if (shown("mode_card_simple")) tap("mode_card_simple")
        await("the assistant") { shown("wizard") }
        killedAndReopened()
        assertTrue("the assistant I was in is gone, without a word: ${texts().takeLast(12)}", shown("wizard") || shown("launch"))
    }

    /** 3. « J'apprends » from the home screen, Back: the home screen, as for « Mes projets » and « Remixer ». */
    @Test
    fun backFromLearnGivesTheHomeScreenBack() {
        launch(); tap("welcome_empty"); if (shown("mode_card_pro")) tap("mode_card_pro")
        await("in") { !shown("welcome") }
        home(); tap("launch_learn"); await("the question") { shown("mode_step") }
        back()
        assertTrue("Back from « J'apprends » does not give the home screen back: ${tags().split(" ").take(8)}", shown("launch"))
    }

    /** 4. A song from zero, a melody recorded and kept, the app killed at once: the notes are there. */
    @Test
    fun aKeptTakeIsThereAfterAKill() {
        launch(); tap("welcome_empty"); if (shown("mode_card_pro")) tap("mode_card_pro")
        await("in") { !shown("welcome") }
        tap("tab_Sons")
        val v = vm()
        tap("track_0"); await("rec") { shown("record_start") }
        v.playingForTest = true
        tap("record_start")
        val key = Regex(Journey.KEY.pattern).find(allTags())!!.value
        v.recordPositionForTest = 1.3; v.playedClockForTest = 1.3
        compose.onAllNodesWithTag(key).onFirst().performTouchInput { down(center) }
        v.recordPositionForTest = 2.6; v.playedClockForTest = 2.6
        compose.onAllNodesWithTag(key).onFirst().performTouchInput { up() }
        tap("record_stop"); await("summary") { shown("take_summary") }; tap("take_keep")
        val kept = v.project.value.synthNotes.notes.size
        assertEquals(1, kept)
        killedAndReopened()
        assertEquals("the melody I kept", 1, vm().project.value.synthNotes.notes.size)
    }

    /** 5. A song duplicated, the copy thrown away, taken back, the app killed between the steps. */
    @Test
    fun copyTrashAndBackAcrossKills() {
        launch(); demo()
        home(); tap("launch_projects"); val id = currentId()
        menuOf(id, "Dupliquer"); await("a copy") { names().size == 2 }
        killedAndReopened(); if (!shown("projects")) { home(); tap("launch_projects") }
        val copy = projectCatalog(app).list().first { it.id != currentId() }.id
        menuOf(copy, "Supprimer"); if (shown("project_delete_$copy")) tap("project_delete_$copy")
        await("thrown away") { names().size == 1 }
        killedAndReopened(); if (!shown("projects")) { home(); tap("launch_projects") }
        tap("project_trash"); val entry = Regex("restore_\\S+").find(allTags())!!.value
        tap(entry); await("back") { names().size == 2 }
        assertEquals("the song I had open is still the open one", id, currentId())
    }

    /** 6. The open song thrown away from « Mes projets »: another one is open, and « Continuer » is that one. */
    @Test
    fun theOpenSongThrownAwayLeavesTheOther() {
        launch(); demo()
        home(); tap("launch_projects"); val id = currentId()
        menuOf(id, "Dupliquer"); await("a copy") { names().size == 2 }
        menuOf(id, "Supprimer"); if (shown("project_delete_$id")) tap("project_delete_$id")
        await("thrown away") { names().size == 1 }
        home(); tap("launch_continue"); await("open") { true }
        assertEquals(names().single(), openName()); assertTrue(currentId() != id)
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

    /** 8. A song built on the separated one: made, killed, taken up again with its stems. */
    @Test
    fun aSongBuiltOnTheSeparatedOneIsThereAfterAKill() {
        separatedSong()
        launch(); tap("welcome_later"); home(); tap("launch_remix"); tap("use_$SET"); tap("remix_dest_build")
        await("the song built", 90) { openName() == "Ma chanson" && vm().project.value.song.isNotEmpty() }
        killedAndReopened()
        assertEquals("Ma chanson", openName()); assertEquals(SET, vm().project.value.remix.setId)
    }

    /** 9. Pad Live, then two songs of the same style in one touch each: three names, and Pad Live back on its own. */
    @Test
    fun padLiveThenTwoSongsOfAStyleKeepTheirOwnNames() {
        launch(); tap("launch_padlive"); await("padlive") { shown("padlive") }
        killedAndReopened(); await("padlive again") { shown("padlive") }
        back()
        for (n in 1..2) {
            home(); tap("launch_new"); tap("one_touch_techno")
            await("song $n", 90) { if (shown("mode_card_pro")) tap("mode_card_pro"); names().size == 1 + n && vm().project.value.song.isNotEmpty() }
        }
        assertEquals(3, names().toSet().size)
        home(); tap("launch_padlive"); await("padlive at the end") { shown("padlive") && openName() == "Live" }
        assertEquals(3, names().size)
    }

    /** 10. The song of the Remix put in a song of mine: asked, « Mettre », killed: it is in the song. */
    @Test
    fun aSongPutInMyProjectIsThereAfterAKill() {
        separatedSong()
        launch(); demo()
        home(); tap("launch_remix"); tap("use_$SET"); tap("remix_dest_existing"); tap("remix_dest_project_${currentId()}")
        await("asked") { shown("song_import") }; tap("import_go"); await("put") { vm().project.value.remix.setId == SET }
        killedAndReopened(); assertEquals(SET, vm().project.value.remix.setId)
    }

    /** 11. A song of the Mode simple put in the Mode Pro, killed: still in the Mode Pro. */
    @Test
    fun aSongKeepsItsModeAfterAKill() {
        launch(); demo(); assertTrue(shown("tab_simple_Rythme"))
        tap("top_mode"); tap("mode_card_pro"); await("Pro") { shown("tab_Mix") }
        killedAndReopened(); assertTrue("still Pro", shown("tab_Mix"))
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

    /** 13. My only song thrown away, « Annuler »: it is my open song again, the home screen offers « Continuer ». */
    @Test
    fun undoingTheThrowAwayOfMyOpenSongOpensItAgain() {
        launch(); demo()
        home(); tap("launch_projects"); val id = currentId()
        menuOf(id, "Supprimer"); await("gone") { names().isEmpty() && shown("project_undo_delete") }
        tap("project_undo_delete"); await("back in the list") { names().size == 1 }
        back(); await("home") { shown("launch") }
        assertTrue("« Annuler » gave the song back, but the home screen has no « Continuer »: ${tags().split(" ").take(12)}", shown("launch_continue"))
    }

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

    private fun allTags() = runCatching {
        compose.onAllNodes(SemanticsMatcher("tagged") { it.config.contains(SemanticsProperties.TestTag) })
            .fetchSemanticsNodes().joinToString(" ") { it.config[SemanticsProperties.TestTag] }
    }.getOrDefault("")

    companion object { const val SET = "c18creations00000000abcd" }
}
