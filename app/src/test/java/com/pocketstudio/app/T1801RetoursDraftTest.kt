package com.pocketstudio.app

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.retours.Retours
import com.pocketstudio.app.retours.RetoursHost
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** T18-01, V1-085: « J'écris une note, je touche à côté, je rouvre la note : mon texte est encore là. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class T1801RetoursDraftTest {
    @get:Rule
    val compose = createComposeRule()

    private val context: Context get() = ApplicationProvider.getApplicationContext()

    @Before
    fun fresh() {
        Retours.resetForTests()
        File(context.filesDir, Retours.DIR).deleteRecursively()
        SettingsStore.forgetForTests()
        SettingsStore.load(context)
        Retours.attach(context)
        Retours.flush()
    }

    @After
    fun back() {
        Retours.resetForTests()
        File(context.filesDir, Retours.DIR).deleteRecursively()
        SettingsStore.forgetForTests()
    }

    private fun open() {
        compose.onNodeWithTag("retours_note").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("retours_note_sheet").assertExists()
    }

    private fun text(): String = compose.onNodeWithTag("retours_note_text").fetchSemanticsNode().config.getOrNull(SemanticsProperties.EditableText)?.text.orEmpty()

    @Test
    fun theTextIsStillThereAfterATouchBesideAndGoneOnceSaved() {
        compose.setContent { PocketStudioTheme { RetoursHost(show = true) { Box(Modifier.fillMaxSize()) } } }
        open()
        compose.onNodeWithTag("retours_note_text").performTextInput("Le pad 3 est muet")
        compose.onRoot().performTouchInput { click(Offset(width / 2f, 40f)) }
        compose.waitForIdle()
        compose.onNodeWithTag("retours_note_sheet").assertDoesNotExist()
        open()
        assertEquals("the note written is lost", "Le pad 3 est muet", text())
        // « Annuler » closes the sheet the same way: nothing is thrown away without a word.
        compose.onNodeWithTag("retours_note_cancel").performClick()
        compose.waitForIdle()
        open()
        assertEquals("Le pad 3 est muet", text())
        compose.onNodeWithTag("retours_note_save").performClick()
        compose.waitForIdle()
        Retours.flush()
        assertEquals("Le pad 3 est muet", Retours.notes.value.single().text)
        open()
        assertEquals("a saved note starts the next one", "", text())
    }
}
