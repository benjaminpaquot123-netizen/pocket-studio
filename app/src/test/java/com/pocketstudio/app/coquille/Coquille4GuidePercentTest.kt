package com.pocketstudio.app.coquille

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** SEA-19 (Guide): « le pourcentage du Guide ne bouge pas tout seul »: analyses run again, nothing decided: same %. */
@RunWith(RobolectricTestRunner::class)
class Coquille4GuidePercentTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun song(): Project {
        val style = StarterWizard.style("jump_up")!!
        return StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() })
    }

    private fun idle(ms: Long) {
        val end = System.currentTimeMillis() + ms
        while (System.currentTimeMillis() < end) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100)); Thread.sleep(5) }
    }

    private fun await(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 60_000
        while (!ok()) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
            check(System.currentTimeMillis() < end) { "$what: not in time" }
            Thread.sleep(5)
        }
    }

    @Test
    fun theGuidesPercentStaysPutWhenNothingIsDecided() {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app).also { it.session.edit { song() } }
        val guide = vm.guide
        await("first analysis") { !guide.ui.value.loading && guide.ui.value.total > 0 }
        idle(2_000)
        val first = guide.ui.value.percent
        val runs = guide.analyses
        // Analyses again with nothing decided: the course's style, the same language, the mode as it was, time passing.
        guide.courseStyleChanged()
        await("analysed again") { guide.analyses > runs }
        guide.setLanguage(com.pocketstudio.model.i18n.I18n.lang)
        idle(3_000)
        assertTrue("the Guide analysed again", guide.analyses > runs)
        assertEquals("same %, nothing decided", first, guide.ui.value.percent)
    }
}
