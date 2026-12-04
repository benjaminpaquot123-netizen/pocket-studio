package com.pocketstudio.app.guide

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import kotlinx.coroutines.cancel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/**
 * L24, REV-228: « quand le morceau change pendant que le Guide applique un choix, rien n'est fait et le Guide ne dit pas
 * « C'est fait ». » The edit that gives way to a newer project no longer says it was done, nor counts as one.
 */
@RunWith(RobolectricTestRunner::class)
class L24GuideNoFalseDoneTest {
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
    fun anEditOvertakenByAnotherChangeSaysNothingDone() {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app).also { it.session.edit { jumpUp() } }
        val scope = kotlinx.coroutines.MainScope()
        val told = ArrayList<String>()
        val guide = GuideViewModel(vm.session, scope, said = { told += it })
        idle(1_500)
        val card = guide.ui.value.next?.id ?: "fx.review"
        // Another change lands at the very moment the Guide's step goes in: the step gives way to it.
        val old = vm.session.beforeChange
        var once = true
        vm.session.beforeChange = {
            old?.invoke()
            if (once) { once = false; vm.session.editQuietly { p -> p.copy(tempoBpm = p.tempoBpm + 1) } }
        }
        guide.later(card)
        idle(1_500)
        assertTrue("the other change went in", !once)
        assertEquals("nothing done, nothing said: $told", emptyList<String>(), told)
        assertEquals(0, guide.edits)
        scope.cancel()
    }

    @Test
    fun anEditThatGoesInStillSaysItsDone() {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app).also { it.session.edit { jumpUp() } }
        val scope = kotlinx.coroutines.MainScope()
        val told = ArrayList<String>()
        val guide = GuideViewModel(vm.session, scope, said = { told += it })
        idle(1_500)
        val card = guide.ui.value.next?.id ?: "fx.review"
        guide.later(card)
        idle(1_500)
        assertEquals(1, told.size)
        assertEquals(1, guide.edits)
        scope.cancel()
    }
}
