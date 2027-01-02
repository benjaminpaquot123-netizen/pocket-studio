package com.pocketstudio.app.human

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Remix
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.time.Duration

/**
 * Tour 11, T5-Cb-67 (seat C b: the song's column muted in the Live, the bench still said « avec la chanson … entière »):
 * the app mutes the song's channel (Tour5AppProof4Test#theSongsColumnMutedInTheLiveMutesItsChannel), the bench's sound line
 * read only the song's parts. It now reads the Live's mute first.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = HumanTester.PHONE)
class BenchRemixLiveMuteTest : HumanTester("remixlivemute") {
    private val app: Application get() = ApplicationProvider.getApplicationContext()
    private val stores = ArrayList<androidx.lifecycle.ViewModelStore>()
    private var lang: Lang? = null

    @Before
    fun french() {
        assumeTrue("not while the bench runs seats", System.getProperty("ps.human.dir").isNullOrBlank())
        lang = I18n.lang
        I18n.lang = Lang.FR
    }

    @After
    fun clearStores() {
        stores.forEach { it.clear() }
        lang?.let { I18n.lang = it }
    }

    private fun idle() = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20))

    /** The app's view model on [p], as a screen makes it (as Tour5AppProof4Test's). */
    private fun open(p: Project): RhythmViewModel {
        val id = "remixlivemute-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p)
        CurrentProject.set(app, id)
        val store = androidx.lifecycle.ViewModelStore().also { stores += it }
        val factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T = RhythmViewModel(app) as T
        }
        val vm = androidx.lifecycle.ViewModelProvider(store, factory)[RhythmViewModel::class.java]
        val until = System.currentTimeMillis() + 10_000
        while (vm.project.value.remix.setId == null) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            idle(); Thread.sleep(5)
        }
        return vm
    }

    @Test
    fun theSongMutedInTheLiveIsSaidMuted() {
        NativeEngine.sink = Tour5AppProof3Test.SongEngine()
        val vm = open(Project().copy(remix = Remix(setId = "remixlivemute-song", name = "Ma chanson préférée")))
        val before = remixHeard(vm)
        assertTrue("on: not said muted: $before", before == null || "coupée dans le Live" !in before)
        vm.toggleLiveMute(SongPart.REMIX)
        idle()
        assertTrue("muted in the Live", SongPart.REMIX in vm.liveMuted.value)
        val said = remixHeard(vm)
        assertTrue("the bench says the song is muted in the Live: $said", said == "la chanson « Ma chanson préférée » est coupée dans le Live")
    }
}
