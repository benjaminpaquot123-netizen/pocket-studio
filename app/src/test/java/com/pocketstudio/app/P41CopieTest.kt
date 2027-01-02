package com.pocketstudio.app

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.export.ProjectZipSender
import com.pocketstudio.app.export.savedWithTake
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.projects.ProjectsViewModel
import com.pocketstudio.app.remix.StemBoardRouter
import com.pocketstudio.app.remix.StemBoardState
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowToast
import java.time.Duration

/** Lot P-41, S-07-5: a copy or a .zip made while a Remix piece still lands has it, or says that it goes without it. */
@RunWith(RobolectricTestRunner::class)
class P41CopieTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val scope = CoroutineScope(Dispatchers.Main)
    private lateinit var vm: RhythmViewModel

    @Before
    fun setUp() {
        I18n.lang = Lang.FR
        vm = RhythmViewModel(app)
        idle(2_000)
    }

    @After
    fun tearDown() {
        busy(null)
        scope.cancel()
        idle(500)
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun idle(ms: Long) {
        repeat((ms / 100).toInt()) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
            Thread.sleep(1)
        }
    }

    private fun until(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 60_000
        while (!ok()) {
            check(System.currentTimeMillis() < end) { what }
            idle(100)
        }
    }

    /** A Remix piece on its way to the song: what the Remix's page shows while it is placed. */
    @Suppress("UNCHECKED_CAST")
    private fun busy(said: String?) {
        val field = StemBoardRouter::class.java.getDeclaredField("_state").apply { isAccessible = true }
        (field.get(vm.stemBoard) as MutableStateFlow<StemBoardState>).update { it.copy(busy = said) }
    }

    private fun copy(): () -> Boolean? {
        var done: Boolean? = null
        scope.launch { done = vm.savedWithTake(vm.projectId) }
        return { done }
    }

    @Test
    fun aCopyThatLeavesWithoutThePieceSaysSo() {
        busy("Je pose…")
        val done = copy()
        until("the copy never went on") { done() != null }
        assertEquals("the song itself is written", true, done())
        assertEquals(LATE, vm.notice.value)
        // « Mes projets » and the home page cover the studio's line of messages: it is said over them too.
        assertEquals("seen where the copy is made", LATE, ShadowToast.getTextOfLatestToast())
    }

    @Test
    fun aZipThatLeavesWithoutThePieceSaysSo() {
        busy("Je pose…")
        val sender = ProjectZipSender(app, ProjectsViewModel(app), vm)
        sender.sendOpen()
        until("the .zip never came") { sender.saved != null }
        assertTrue("said with the .zip: ${sender.lacks}", LATE in sender.lacks)
    }

    @Test
    fun control_aPieceThatLandsInTimeIsWaitedForAndNothingIsSaid() {
        busy("Je pose…")
        val done = copy()
        idle(10_000)
        assertNull("the copy waits for the piece", done())
        busy(null)
        until("the copy never went on") { done() != null }
        assertNull(vm.notice.value)
    }

    /** The piece lands late, but while a take is still being written: the copy has it, nothing is missing. */
    @Test
    @Suppress("UNCHECKED_CAST")
    fun aPieceThatLandsBeforeTheCopyIsMadeIsNotSaidMissing() {
        val vault = com.pocketstudio.app.rhythm.TakeVault.app
        val writing = vault.javaClass.getDeclaredField("_busy").apply { isAccessible = true }.get(vault) as MutableStateFlow<Int>
        busy("Je pose…")
        writing.update { it + 1 }
        try {
            val done = copy()
            idle(35_000)
            assertNull("the copy waits for the take", done())
            busy(null)
            writing.update { it - 1 }
            until("the copy never went on") { done() != null }
        } finally {
            writing.value = 0
        }
        assertNull(vm.notice.value)
    }

    private companion object {
        const val LATE = "Une pièce de Remix ou une prise n'avait pas fini de se poser : la copie part sans elle."
    }
}
