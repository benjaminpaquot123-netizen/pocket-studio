package com.pocketstudio.app.journey

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.projects.NewProjectName
import com.pocketstudio.app.projects.projectCatalog
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** CHERCHE-18, zone « parcours »: ways to start a song, touch for touch. Red on the frozen code: what the user should see. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class Cherche18ParcoursDepartsTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val j = Journey(compose)

    @Before fun fresh() { NewProjectName.take() }

    @After
    fun back() { NewProjectName.take(); h.finish() }

    private fun names() = projectCatalog(h.app).list().map { it.name }

    private fun awaitProjects(count: Int) {
        val end = System.currentTimeMillis() + 15_000
        while (names().size < count) {
            check(System.currentTimeMillis() < end) { "still ${names()}" }
            Thread.sleep(50)
            compose.waitForIdle()
        }
    }

    /** A finger that bounces: two whole touches 90 ms apart, frames drawn in between, as on a phone. */
    private fun twoQuickTouches(tag: String) {
        compose.onNodeWithTag(tag).performTouchInput {
            down(center); advanceEventTime(40); up()
            advanceEventTime(90)
            down(center); advanceEventTime(40); up()
        }
    }

    /** The dialog's focused field blinks its cursor for ever: the clock is moved by hand while it is open. */
    private fun typeName(name: String) {
        j.await("new_project_name")
        compose.mainClock.autoAdvance = false
        compose.onNodeWithTag("new_project_name").performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick)
        repeat(5) { compose.mainClock.advanceTimeBy(200); org.robolectric.shadows.ShadowLooper.idleMainLooper() }
        compose.onNodeWithTag("new_project_name_field").performTextReplacement(name)
        compose.onNodeWithTag("new_project_name_ok").performClick()
        compose.mainClock.advanceTimeBy(1_000)
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
    }

    /** « Nouveau morceau », a name typed, « Fais-moi un morceau », ✕; then the Pad Live card. */
    @Test
    fun aNameTypedForASongNotMadeNeverNamesPadLive() {
        h.start(launchChoice = true)
        h.app.getSharedPreferences("project_modes", 0).edit().putBoolean("last", true).commit()
        val before = names()
        j.await("launch", 30_000)
        j.tap("launch_new")
        typeName("Anniversaire de Lea")
        j.tap("starter_wizard")
        j.await("wizard")
        j.tap("wizard_close")
        j.awaitGone("wizard")
        println("C18 after close: launch=${j.exists("launch")} new=${j.exists("new_project")} projects=${j.exists("projects")}")
        if (!j.exists("launch")) j.tap(if (j.exists("new_project_back")) "new_project_back" else "projects_back")
        j.tap("launch_padlive")
        awaitProjects(before.size + 1)
        assertEquals("Pad Live's own song", listOf("Live"), names() - before.toSet())
        assertFalse("Anniversaire de Lea" in names())
    }

    /** Two quick touches on « Partir de zéro »: one song. */
    @Test
    fun twoQuickTouchesOnEmptyMakeOneSong() {
        h.start(launchChoice = true)
        val before = names().size
        j.await("launch", 30_000)
        j.tap("launch_new")
        j.tap("start_empty")
        j.await("mode_card_simple")
        twoQuickTouches("mode_card_simple")
        awaitProjects(before + 1)
        Thread.sleep(1500); compose.waitForIdle()
        assertEquals("${names()}", before + 1, names().size)
    }

    /** Two quick touches on the Pad Live card, its song not made yet: one « Live ». */
    @Test
    fun twoQuickTouchesOnPadLiveMakeOneSong() {
        h.start(launchChoice = true)
        val before = names().size
        j.await("launch_padlive", 30_000)
        j.awaitGone("intro")
        twoQuickTouches("launch_padlive")
        awaitProjects(before + 1)
        Thread.sleep(1500); compose.waitForIdle()
        assertEquals("${names()}", before + 1, names().size)
    }
}
