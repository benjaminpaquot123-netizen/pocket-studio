package com.pocketstudio.app.guide

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.LoudnessTarget
import com.pocketstudio.model.LoudnessTargets
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.guide.GuideAnalyzer
import com.pocketstudio.model.guide.GuideStatus
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/**
 * T12-04 (ticks): « Après un partage réussi, les cartes start.ready et share.remix se cochent, et « Tout est
 * fait » apparaît quand toutes les cartes sont réglées. »
 * T12-05 (wiring): « Changer le style du cours change tout de suite la cible de volume affichée dans le guide. »
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp")
class T12GuideShareAndCourseTest {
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

    private fun shownTarget(): Float? = h.vm.guide.ui.value.facts.firstOrNull { it.id == "master.headroom" }?.values?.getOrNull(1)

    @Test
    fun changingTheCourseStyleChangesTheTargetTheGuideShowsAtOnce() {
        val p = Project(name = "Cours").let { it.copy(mixer = it.mixer.copy(target = LoudnessTarget.CLUB)) }
        val style = StarterWizard.STYLES.map { it.id }.firstOrNull { LoudnessTargets.of(p, it) != LoudnessTargets.of(p, null) }
        assertNotNull("a style whose club target differs", style)
        h.start(simple = false) { session.edit { p } }
        await("first analysis") { !h.vm.guide.ui.value.loading && shownTarget() != null }
        assertEquals(LoudnessTargets.of(p, null)!!, shownTarget()!!, 0.01f)
        h.vm.setCourseStyle(style)
        val wanted = LoudnessTargets.of(p, style)!!
        await("the course's target shown") { shownTarget()?.let { kotlin.math.abs(it - wanted) < 0.01f } == true }
        h.vm.setCourseStyle(null)
        await("back to the song's own") { shownTarget()?.let { kotlin.math.abs(it - LoudnessTargets.of(p, null)!!) < 0.01f } == true }
    }

    @Test
    fun aSuccessfulShareTicksReadyAndRemixThenEverythingIsDone() {
        val base = Project(name = "Fini").let { it.copy(drums = it.drums.toggle(0, 0).toggle(0, 8)) }
        val left = setOf("start.ready", "share.remix", "share.ready")
        // Every other card the Guide asks for is settled: only the three the share settles stay open.
        var settled = base
        repeat(3) {
            GuideAnalyzer.analyze(settled, simple = true).cards.filter { !it.settled && it.card.id !in left }.forEach {
                settled = settled.copy(guide = settled.guide.withStatus(it.card.id, GuideStatus.SKIPPED, 1L))
            }
        }
        h.start(simple = true) { session.edit { settled } }
        await("first analysis") { !h.vm.guide.ui.value.loading && h.vm.guide.ui.value.summary.isNotEmpty() }
        // The share made (ShareSongUi: markDone("share.ready", "keep")).
        h.vm.guide.markDone("share.ready", "keep")
        await("ticked") { h.vm.project.value.guide.statusOf("share.ready").settled }
        val g = h.vm.project.value.guide
        assertTrue("start.ready ticked: ${g.statusOf("start.ready")}", g.statusOf("start.ready").settled)
        assertTrue("share.remix ticked: ${g.statusOf("share.remix")}", g.statusOf("share.remix").settled)
        val r = GuideAnalyzer.analyze(h.vm.project.value, simple = true)
        assertTrue("every card settled: ${r.cards.filter { !it.settled }.map { it.card.id }}", r.next == null)
        await("« Tout est fait » shown") { h.vm.guide.ui.value.summary.firstOrNull() == "Tout est fait : ton morceau est prêt à partager." }
    }
}
