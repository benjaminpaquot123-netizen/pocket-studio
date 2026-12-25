package com.pocketstudio.app.guide

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/**
 * L24, REV-178: « une mesure du Guide en échec le dit » : the measure the panel asks for by itself (a card of the levels
 * shows) that cannot be taken is said once, as « Placer chaque piste » says it; not again at each card shown.
 */
@RunWith(RobolectricTestRunner::class)
class L24MeasureFailSaidTest {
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
    fun anAutomaticMeasureThatFailsSaysSoOnce() {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app).also { it.session.edit { jumpUp() } }
        val scope = kotlinx.coroutines.MainScope()
        var calls = 0
        val guide = GuideViewModel(vm.session, scope, measurer = { calls++; null })
        val notices = ArrayList<String>()
        scope.launch { guide.notices.collect { notices += it } }
        idle(1_000)
        guide.measure()
        idle(500)
        guide.measure()
        idle(500)
        assertEquals(2, calls)
        assertEquals("said once: $notices", 1, notices.count { it.contains("pas pu écouter") })
        scope.cancel()
    }
}
