package com.pocketstudio.app.remix

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.lifecycle.ViewModelProvider
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.appViewModelsOfThisTest
import com.pocketstudio.app.projects.AppViewModels
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * Tour 10, B6 (lot L5): RemixSongEverywhereTest went red at random (« nothing tagged stem_…_vocals after 10000 ms »).
 * The Remix's ViewModel is made before the song is on the phone and reads the songs once at start, on a worker
 * thread; that first reading, when it lands after the test's own [RemixViewModel.refreshSets], puts back a list
 * without the song, and nothing reads it again. Here that late, stale list is written on purpose: the test's wait
 * still finds the song on the page.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class Tour10L5RemixStaleListTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @Before
    fun appViewModels() = h.appViewModelsOfThisTest()

    @After
    fun end() {
        h.finish()
        StemStore.dirFor(h.app, SET).parentFile?.deleteRecursively()
    }

    @Test
    fun aLateFirstReadingOfTheSongsDoesNotHideTheSong() {
        val dir = StemStore.dirFor(h.app, SET).apply { mkdirs() }
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        StemStore.commit(dir, "Boys", 64.0, SongInfo(bpm = 120.0, firstBeat = 0.0))
        val remix = ViewModelProvider(AppViewModels.of(h.app))[RemixViewModel::class.java]
        remix.refreshSets()
        h.start(build = { })
        SeparationJob.requestOpen()
        compose.waitForIdle()
        // Every reading done, then the late first one: the list as it was before the song.
        val end = System.currentTimeMillis() + 30_000
        while (remix.sets.value.none { it.id == SET } && System.currentTimeMillis() < end) { Thread.sleep(50); compose.waitForIdle() }
        @Suppress("UNCHECKED_CAST")
        val sets = RemixViewModel::class.java.getDeclaredField("_sets").apply { isAccessible = true }.get(remix) as MutableStateFlow<List<StemSet>>
        compose.runOnIdle { sets.value = emptyList() }
        compose.waitForIdle()
        val shown = runCatching { awaitSongOnRemixPage(h, SET) }
        assertTrue("the song on the Remix page after a stale list: ${shown.exceptionOrNull()?.message}", shown.isSuccess)
    }

    private companion object {
        const val SET = "song-stale-list"
    }
}
