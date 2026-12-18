package com.pocketstudio.app.guide

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.cancel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors

/**
 * L24, REV-175 (G1): « une action du Guide lancée sur un morceau ne se rejoue pas sur le suivant. » Not reproduced: the Guide
 * is bound to the session of the song it was made for, and an action still working when that song is left (its scope
 * cancelled) changes nothing and says nothing, on that song or on the next one.
 */
@RunWith(RobolectricTestRunner::class)
class L24GuideNoReplayTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun jumpUp(): Project {
        val style = StarterWizard.style("jump_up")!!
        return StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() })
    }

    private fun idle(ms: Long) {
        val end = System.currentTimeMillis() + ms
        while (System.currentTimeMillis() < end) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
            Thread.sleep(5)
        }
    }

    @Test
    fun anActionStillWorkingWhenTheSongIsLeftIsNotPlayedOnTheNext() {
        File(app.filesDir, "projects").deleteRecursively()
        val first = RhythmViewModel(app).also { it.session.edit { jumpUp() } }
        val pool = Executors.newSingleThreadExecutor()
        val gate = CountDownLatch(1)
        val scope = kotlinx.coroutines.MainScope()
        val told = ArrayList<String>()
        val guide = GuideViewModel(first.session, scope, pool.asCoroutineDispatcher(), said = { told += it })
        idle(1_500)
        val card = guide.ui.value.next?.id ?: "fx.review"
        pool.execute { gate.await() } // the Guide's worker is busy: the action waits there
        val before = first.session.project.value
        guide.later(card)
        idle(300)
        // The song is left (its ViewModel cleared), the next one opens.
        scope.cancel()
        val next = RhythmViewModel(app).also { it.session.edit { jumpUp().copy(tempoBpm = 99.0) } }
        val nextBefore = next.session.project.value
        gate.countDown()
        idle(1_000)
        assertSame("the song left is unchanged", before, first.session.project.value)
        assertSame("the next song is unchanged", nextBefore, next.session.project.value)
        assertEquals("nothing said: $told", emptyList<String>(), told)
        assertEquals(0, guide.edits)
        pool.shutdownNow()
    }
}
