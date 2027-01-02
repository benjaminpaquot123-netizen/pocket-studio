package com.pocketstudio.app.guide

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.Project
import com.pocketstudio.model.guide.GuideStatus
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/**
 * TUTO-9-V37 defect 4: « Une carte share.ready déjà SKIPPED se coche quand même quand je partage
 * (markDone ne l'ignore plus). »
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp")
class T16ShareReadySkippedTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun back() = h.finish()

    private fun await(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 60_000
        while (!ok()) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
            compose.waitForIdle()
            check(System.currentTimeMillis() < end) { "$what: not in time" }
            Thread.sleep(5)
        }
        compose.waitForIdle()
    }

    @Test
    fun aSkippedShareReadyCardIsTickedWhenTheSongIsShared() {
        val base = Project(name = "Passée").let { it.copy(drums = it.drums.toggle(0, 0).toggle(0, 8)) }
        val skipped = base.copy(guide = base.guide.withStatus("share.ready", GuideStatus.SKIPPED, 1L))
        h.start(simple = true) { session.edit { skipped } }
        await("first analysis") { !h.vm.guide.ui.value.loading && h.vm.guide.ui.value.summary.isNotEmpty() }
        assertEquals(GuideStatus.SKIPPED, h.vm.project.value.guide.statusOf("share.ready"))
        // The share made (ShareSongUi: markDone("share.ready", "keep")).
        h.vm.guide.markDone("share.ready", "keep")
        await("share.ready ticked") { h.vm.project.value.guide.statusOf("share.ready") == GuideStatus.DONE }
        assertEquals(GuideStatus.DONE, h.vm.project.value.guide.statusOf("share.ready"))
    }

    @Test
    fun aCardAlreadyDoneKeepsItsFirstTick() {
        val base = Project(name = "Faite").let { it.copy(drums = it.drums.toggle(0, 0).toggle(0, 8)) }
        val done = base.copy(guide = base.guide.withStatus("share.ready", GuideStatus.DONE, 1L, "keep"))
        h.start(simple = true) { session.edit { done } }
        await("first analysis") { !h.vm.guide.ui.value.loading && h.vm.guide.ui.value.summary.isNotEmpty() }
        h.vm.guide.markDone("share.ready", "keep")
        compose.waitForIdle()
        assertEquals(GuideStatus.DONE, h.vm.project.value.guide.statusOf("share.ready"))
    }
}
