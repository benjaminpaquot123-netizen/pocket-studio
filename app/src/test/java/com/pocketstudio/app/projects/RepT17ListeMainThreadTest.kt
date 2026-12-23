package com.pocketstudio.app.projects

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.Project
import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/**
 * LISTE-1 (t17_59 red about one run in eight: « Mes projets » open on the one old song, the two new ones never shown,
 * the model's state holding all three). The list is read on the catalog's worker thread; a listener that takes its
 * values where they are sent (the screens under the Compose test rule do: its effects run unconfined) was told on that
 * worker thread, in the middle of the main thread drawing the page, and the page's update was lost. On a phone the
 * screens listen through the main thread's dispatcher, so the fault was the bench's alone; the model now tells every
 * listener on the main thread, whoever listens.
 */
@RunWith(RobolectricTestRunner::class)
class RepT17ListeMainThreadTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()

    @Test
    fun theListIsToldOnTheMainThreadWhoeverListens() {
        val catalog = projectCatalog(app)
        val vm = ProjectsViewModel(app)
        val heard = CopyOnWriteArrayList<Pair<Int, Thread>>()
        // As a screen under the Compose test rule listens: on no thread of its own.
        val listener = CoroutineScope(Dispatchers.Unconfined)
        listener.launch { vm.state.collect { heard += it.projects.size to Thread.currentThread() } }
        try {
            catalog.create(Project(name = "Ma chanson d'hier"))
            catalog.create(Project(name = "Un brouillon"))
            vm.refresh()
            val until = System.currentTimeMillis() + 10_000
            while (heard.none { it.first == 2 }) {
                assertTrue("the two songs were never told (state: ${vm.state.value.projects.size})", System.currentTimeMillis() < until)
                shadowOf(Looper.getMainLooper()).idle()
                Thread.sleep(10)
            }
            val main = Looper.getMainLooper().thread
            assertEquals("the list was told off the main thread", emptyList<String>(), heard.filter { it.second !== main }.map { "${it.first} songs on ${it.second.name}" })
        } finally {
            listener.cancel()
        }
    }
}
