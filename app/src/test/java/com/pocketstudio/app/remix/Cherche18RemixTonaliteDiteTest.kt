package com.pocketstudio.app.remix

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.appViewModelsOfThisTest
import com.pocketstudio.model.Project
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowToast
import java.io.File

/** CHERCHE-18, zone remix (red test, nothing repaired): the words after « Mettre dans mon projet » name only what the project took. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp")
class Cherche18RemixTonaliteDiteTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @Before
    fun appViewModels() = h.appViewModelsOfThisTest()

    @After
    fun end() {
        h.finish()
        StemStore.dirFor(h.app, SET).parentFile?.deleteRecursively()
    }

    /** The song put in an empty project, its key left out when [key] is false: the words said. */
    private fun said(key: Boolean): String {
        val dir = StemStore.dirFor(h.app, SET).apply { mkdirs() }
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        val set = StemStore.commit(dir, "Ma chanson", 60.0, SongInfo(bpm = 113.0, firstBeat = 0.1, root = 9, minor = true))
        val id = "c18-tonalite-${System.nanoTime()}"
        RemixFromHome.put(id, set.id)
        h.start(projectId = id, build = { session.edit { Project(name = it.name) } })
        val harmony = h.vm.project.value.harmony
        h.awaitTag("import_key", 10_000)
        if (!key) compose.onNodeWithTag("import_key").performScrollTo().performClick()
        compose.waitForIdle()
        h.confirmImport()
        if (!key) assertEquals("the project's key", harmony, h.vm.project.value.harmony)
        return ShadowToast.getTextOfLatestToast().orEmpty()
    }

    @Test
    fun aKeyLeftOutIsNotNamed() {
        val words = said(key = false)
        assertTrue(words, words.contains("113 BPM"))
        assertFalse("the key was left out, the words: $words", words.contains("mineur"))
    }

    @Test
    fun control_aKeyTakenIsNamed() {
        val words = said(key = true)
        assertTrue(words, words.contains("mineur"))
    }

    private companion object { const val SET = "c18-tonalite-dite" }
}
