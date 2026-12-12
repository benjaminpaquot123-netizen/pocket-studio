package com.pocketstudio.app.guide

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.guide.GuideStatus
import com.pocketstudio.model.guide.guideTracks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/**
 * F56, CMA-63: « Un solo voulu n'est pas marqué « À corriger » et ne fait pas reculer le Guide. »
 * A solo switched on in the mixer is the person listening on purpose: the Guide keeps its card and
 * its step; the solo is only brought up once the rest of the plan is decided.
 */
@RunWith(RobolectricTestRunner::class)
class F56WantedSoloTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun jumpUp(): Project {
        val style = StarterWizard.style("jump_up")!!
        return StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() })
    }

    private fun soundsKept(p: Project): Project {
        val ids = com.pocketstudio.model.guide.GuideLibrary.forProject(p).cards.filter { it.stage == 1 }.map { it.id }
        return p.copy(guide = ids.fold(p.guide) { g, id -> g.withStatus(id, GuideStatus.DONE, System.currentTimeMillis(), "keep") })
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
    fun aSoloSwitchedOnDoesNotPutTheGuideBackToAnAlert() {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app).also { v -> v.session.edit { soundsKept(jumpUp()) } }
        val guide = vm.guide
        await("first analysis") { !guide.ui.value.loading && guide.ui.value.next != null }
        val before = guide.ui.value
        assertTrue("a plan step before the solo", before.step > 0)

        val channel = vm.project.value.guideTracks().first { it.channel != com.pocketstudio.model.Mixer.MASTER }.channel
        val runs = guide.analyses
        vm.session.edit { p -> p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c -> if (i == channel) c.copy(solo = true) else c })) }
        await("analysis after the solo") { guide.analyses > runs && !guide.ui.value.loading }

        val ui = guide.ui.value
        assertNotEquals("the solo is not the Guide's card", "alert.mix.solo", ui.next?.id)
        assertFalse("not marked « À corriger »", ui.next?.alert == true)
        assertTrue("the panel does not lead with the solo: ${ui.alerts.map { it.id }}", ui.alerts.none { it.id == "alert.mix.solo" })
        assertEquals("the Guide keeps its step", before.step, ui.step)
        assertEquals(before.next?.id, ui.next?.id)
    }
}
