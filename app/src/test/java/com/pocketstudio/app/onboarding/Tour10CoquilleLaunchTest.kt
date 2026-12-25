package com.pocketstudio.app.onboarding

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onRoot
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.projects.ProjectOpeningViewModel
import com.pocketstudio.app.projects.ProjectsViewModel
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * Tour 10, R205 (Benjamin's video, 2026-11-21): « Au lancement, je passe du logo à l'accueil sans voir le studio
 * clignoter entre les deux. » The activity's own screen (as MainActivity draws it: the app under the opening's logo,
 * read off the main thread, the logo over it), played frame by frame from the first image to well after the logo:
 * at every frame, what is under the logo (and what stays once it is gone) is the welcome (first launch) or
 * « Que veux-tu faire ? » (a later start), the whole window, or the project still opening; never the studio alone.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class Tour10CoquilleLaunchTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val app: Application get() = ApplicationProvider.getApplicationContext()

    @After
    fun end() {
        Intro.playing = false
        LaunchRule.askAtStartForTest = true
        SettingsStore.forgetForTests()
    }

    private fun nodes(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes()

    /** The app opens as MainActivity opens it ([firstLaunch]: the welcome; otherwise « Que veux-tu faire ? »). */
    private fun launch(firstLaunch: Boolean, cover: String) {
        File(app.filesDir, "projects").deleteRecursively()
        listOf("nav", "missions", "settings", "next_steps", "song_ready", "share", "tools", "launch", "project_modes").forEach {
            app.getSharedPreferences(it, 0).edit().clear().commit()
        }
        CurrentProject.set(app, "t10-launch-" + System.nanoTime())
        SettingsStore.forgetForTests()
        SettingsStore.update(app) { it.copy(guideSeen = !firstLaunch, simpleMode = false) }
        org.robolectric.Shadows.shadowOf(app).grantPermissions(android.Manifest.permission.RECORD_AUDIO)
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T = modelClass.getConstructor(Application::class.java).newInstance(app)
        }
        val vm = ViewModelProvider(compose.activity, factory)[RhythmViewModel::class.java]
        ViewModelProvider(compose.activity, factory)[ProjectsViewModel::class.java]
        ViewModelProvider(compose.activity, factory)[ProjectOpeningViewModel::class.java]
        LaunchRule.askAtStartForTest = !firstLaunch
        if (!firstLaunch) kotlinx.coroutines.runBlocking { vm.flushNow() }
        Intro.splashElapsedMs = 0L
        Intro.playing = true

        compose.mainClock.autoAdvance = false
        compose.setContent {
            PocketStudioTheme {
                Box {
                    com.pocketstudio.app.projects.ProjectGate { com.pocketstudio.app.learn.LearnLayer { com.pocketstudio.app.ui.AppRoot() } }
                    if (Intro.playing) BrandIntro(onDone = { Intro.playing = false }, reducedMotion = false)
                }
            }
        }
        val window = compose.onRoot().fetchSemanticsNode().boundsInRoot
        val bad = mutableListOf<String>()
        var opening = 0
        var covered = 0
        var introGoneAt = -1L
        var t = 0L
        // 10 s of frames of 16 ms: the logo (about 6.5 s) and 3 s after it.
        while (t <= 10_000L) {
            val page = nodes(cover).firstOrNull()
            val full = page != null && page.boundsInRoot.width >= window.width - 1f && page.boundsInRoot.height >= window.height - 1f
            when {
                full -> covered++
                nodes("project_opening").isNotEmpty() -> opening++
                else -> bad += "${t} ms (logo ${if (Intro.playing) "on" else "gone"})"
            }
            if (!Intro.playing && introGoneAt < 0) introGoneAt = t
            // The project's read is off the main thread: let it land, as on a phone, while the logo plays.
            if (t % 320L == 0L) Thread.sleep(5)
            compose.mainClock.advanceTimeBy(16L)
            t += 16L
        }
        println("R205($cover): frames covered=$covered opening=$opening studio-alone=${bad.size} logo gone at $introGoneAt ms first=${bad.take(3)}")
        assertTrue("the logo ends within the 10 s looked at", introGoneAt in 1..9_000)
        assertTrue("the page is there under the logo and after it", covered > 0)
        assertTrue("the studio alone, between the logo and $cover: ${bad.take(5)}", bad.isEmpty())
    }

    @Test
    fun firstLaunchGoesFromTheLogoToTheWelcome() = launch(firstLaunch = true, cover = "welcome_page")

    @Test
    fun aLaterStartGoesFromTheLogoToTheChoice() = launch(firstLaunch = false, cover = "launch_page")
}
