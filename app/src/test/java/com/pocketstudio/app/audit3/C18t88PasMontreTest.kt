package com.pocketstudio.app.audit3

import android.app.Application
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.MainActivity
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.playback.PlaybackService
import com.pocketstudio.app.playback.PlaybackStatus
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowMediaCodec
import java.io.File

/** Lot C18T-88: the 303 step the card shows is on the line shown. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t88PasMontreTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    private val app: Application get() = ApplicationProvider.getApplicationContext()

    /** As [ChaosAndroidTest]: the first test's Application is forgotten. */
    private fun forgetViewModelFactory() {
        val c = ViewModelProvider.AndroidViewModelFactory::class.java
        c.declaredFields.filter { java.lang.reflect.Modifier.isStatic(it.modifiers) && c.isAssignableFrom(it.type) }.forEach {
            it.isAccessible = true
            it.set(null, null)
        }
    }

    @Before
    fun setUp() {
        forgetViewModelFactory()
        NativeEngine.sink = BenchEngine()
        File(app.filesDir, "projects").deleteRecursively()
        listOf("nav", "missions", "settings", "next_steps", "song_ready", "share", "tools", "launch", "project_modes").forEach {
            app.getSharedPreferences(it, 0).edit().clear().commit()
        }
        val id = "chosen-" + System.nanoTime()
        ProjectStore(File(app.filesDir, "projects")).save(id, Project(name = "Pas", acid = acid(2), scenes = listOf(Scene("A", acid = acid(2)), Scene("B", acid = acid(1))), scene = 0, song = listOf(SongPart(0, 8), SongPart(1, 8))).sanitized())
        CurrentProject.set(app, id)
        SettingsStore.forgetForTests()
        SettingsStore.update(app) { it.copy(guideSeen = true, simpleMode = false) }
        com.pocketstudio.app.onboarding.LaunchRule.askAtStartForTest = false
    }

    @After
    fun end() {
        NativeEngine.sink = null
        ShadowMediaCodec.clearCodecs()
        com.pocketstudio.app.onboarding.LaunchRule.askAtStartForTest = true
        SettingsStore.forgetForTests()
        PlaybackService.update(PlaybackStatus())
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun nodes(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true)

    private fun shown(tag: String) = nodes(tag).fetchSemanticsNodes().isNotEmpty()

    private fun await(what: String, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 15_000
        while (!done()) {
            check(System.currentTimeMillis() < until) { "never: $what" }
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            compose.waitForIdle()
            Thread.sleep(20)
        }
    }

    private fun tap(tag: String) {
        await(tag) { shown(tag) }
        runCatching { nodes(tag)[0].performScrollTo() }
        nodes(tag)[0].performClick()
        compose.waitForIdle()
    }

    private fun acid(bars: Int) = AcidPattern().copy(length = bars * 16, steps = AcidPattern().steps.mapIndexed { i, s -> if (i % 4 == 0) s.copy(gate = true) else s }).sanitized()

    /** Step 21 set in A (two bars); the song plays A, the screens stay where the person goes: B (one bar) is chosen. */
    @Test
    fun theCardShowsAStepOfTheLineWhenThePartChangesWhileTheSongPlays() {
        val activity = Robolectric.buildActivity(MainActivity::class.java).setup()
        await("the project open") { shown("space_bar") }
        val vm = ViewModelProvider(activity.get())[RhythmViewModel::class.java]
        await("the project read") { vm.project.value.name == "Pas" }
        tap("tab_Sons")
        tap("sons_Acide")
        fun card(n: Int) = compose.onAllNodesWithText("Pas $n", ignoreCase = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        compose.runOnIdle {
            vm._followSong.value = false
            vm.playSongPart(0)
            vm.selectAcidStep(20)
        }
        await("step 21 on the card") { card(21) }
        compose.runOnIdle { vm.selectScene(1) }
        await("part B shown") { vm.project.value.scene == 1 }
        compose.waitForIdle()
        assertTrue("the song still plays", vm.transport.value.playing)
        assertFalse("the card shows step 21 of a line of 16", card(21))
        assertTrue("the card shows step 1", card(1))
        activity.pause().stop().destroy()
    }
}
