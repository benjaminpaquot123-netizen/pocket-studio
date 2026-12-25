package com.pocketstudio.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.platform.app.InstrumentationRegistry
import com.pocketstudio.app.audiotracks.AudioTracksActions
import com.pocketstudio.app.audiotracks.AudioTracksScreen
import com.pocketstudio.app.audiotracks.AudioTracksUi
import com.pocketstudio.app.library.QuickUi
import com.pocketstudio.app.projects.NewProjectName
import com.pocketstudio.app.projects.NewProjectPage
import com.pocketstudio.app.projects.ProjectStarter
import com.pocketstudio.app.projects.ProjectsActions
import com.pocketstudio.app.projects.StarterGroup
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * V1-235: « Je touche « Renommer » : le curseur est dans le champ et le clavier s'ouvre. »
 * V1-046: « Téléphone couché, le champ du nom se lit et se touche en entier. » (the part's own window: C18t45StructureTest)
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp-xhdpi")
class C18tN4NameFieldTest {
    @get:Rule
    val compose = createComposeRule()

    /** A finger's phone: out of touch mode a window gives its first field the focus by itself, and the test would see nothing. */
    private fun touchMode() = InstrumentationRegistry.getInstrumentation().setInTouchMode(true)

    @After
    fun leaveTouchMode() = InstrumentationRegistry.getInstrumentation().setInTouchMode(false)

    private fun content(size: Float = 1f, page: @Composable () -> Unit) {
        compose.setContent { UiScaled(size) { PocketStudioTheme { page() } } }
        compose.waitForIdle()
        // A focused field blinks its cursor for ever: from here the clock is moved by hand.
        compose.mainClock.autoAdvance = false
    }

    private fun settle() = repeat(6) {
        compose.mainClock.advanceTimeBy(200)
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
    }

    private fun SemanticsNodeInteraction.touch() {
        performSemanticsAction(SemanticsActions.OnClick)
        settle()
    }

    private fun lying(font: Float) {
        RuntimeEnvironment.setQualifiers("+w640dp-h360dp-land-xhdpi")
        RuntimeEnvironment.setFontScale(font)
    }

    private fun audioTrack(size: Float = 1f) {
        content(size) { AudioTracksScreen(AudioTracksUi(listOf(AudioTrack(0, "Voix"))), AudioTracksActions()) }
        compose.onNode(hasContentDescription("Options de Voix")).touch()
        compose.onNode(hasText("Renommer")).touch()
    }

    private fun newSong(size: Float = 1f) {
        NewProjectName.take()
        NewProjectName.suggested = "Mon projet 4"
        content(size) { NewProjectPage(listOf(ProjectStarter("Projet vide", "Tout est vierge.", "empty", StarterGroup.Empty)), QuickUi(), ProjectsActions(), close = {}) }
        compose.onNodeWithTag("new_project_name").touch()
    }

    // A field with the cursor in it never lets Robolectric rest (Tour3RenameIdleTest): read without waiting.
    private fun nodeOf(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes(atLeastOneRootRequired = false).firstOrNull() ?: error("$tag is not there")

    private fun cursorIn(tag: String) = compose.runWithoutImplicitWait {
        val field = nodeOf(tag)
        assertEquals("the cursor is not in $tag", true, field.config.getOrNull(SemanticsProperties.Focused))
    }

    private fun whole(tag: String) = compose.runWithoutImplicitWait {
        val field = nodeOf(tag)
        val dp = compose.density.density
        println("FIELD $tag ${field.boundsInRoot} size ${field.size.height / dp}")
        assertTrue("$tag is ${field.boundsInRoot.height / dp} dp high", field.boundsInRoot.height / dp >= 48f)
    }

    @Test
    fun renamingAnAudioTrackPutsTheCursorInTheField() {
        touchMode()
        audioTrack()
        cursorIn("audio_name_field")
    }

    @Test
    fun namingTheNewSongPutsTheCursorInTheField() {
        touchMode()
        newSong()
        cursorIn("new_project_name_field")
    }

    @Test
    fun lyingDownTheAudioTracksNameIsWhole() { lying(1f); audioTrack(); whole("audio_name_field") }

    @Test
    fun lyingDownInBigTextTheAudioTracksNameIsWhole() { lying(1.3f); audioTrack(1.3f); whole("audio_name_field") }

    @Test
    fun lyingDownTheNewSongsNameIsWhole() { lying(1f); newSong(); whole("new_project_name_field") }

    @Test
    fun lyingDownInBigTextTheNewSongsNameIsWhole() { lying(1.3f); newSong(1.3f); whole("new_project_name_field") }

    @Test
    fun lyingDownTheProjectsNameIsWhole() {
        lying(1.3f)
        content(1.3f) { RenameProjectBar("Mon morceau", {}, {}) }
        settle()
        whole("rename_project_field")
    }
}
