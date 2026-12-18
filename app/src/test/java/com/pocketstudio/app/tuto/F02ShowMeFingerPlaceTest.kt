package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.learn.SpotChecks
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/**
 * Lot F02, TUTOB-57: « Quand je touche Montre-moi, je vois le doigt aller sur le bon réglage ou bouton. »
 * « Je le fais » on the tempo's step lights the tempo; at the next step (the key, whose place is its own sheet),
 * « Montre-moi »'s finger went on the tempo still, the former step's place.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class F02ShowMeFingerPlaceTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val style = "techno"

    @After
    fun end() {
        SpotChecks.log = null
        TutoTestHooks.kitOffer = true
        h.finish()
    }

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))
    private fun has(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
    private fun await(what: String, timeoutMs: Long = 20_000, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + timeoutMs
        while (!ok()) {
            idle(50)
            compose.mainClock.advanceTimeBy(50)
            compose.waitForIdle()
            check(System.currentTimeMillis() < end) { "$what: not in time" }
        }
    }
    private fun click(tag: String) {
        val node = compose.onNodeWithTag(tag, useUnmergedTree = true)
        runCatching { node.performScrollTo() }
        node.performClick()
        compose.waitForIdle()
    }
    private fun run(ms: Long) {
        repeat((ms / 100).toInt()) { compose.mainClock.advanceTimeBy(100); idle(100); compose.waitForIdle() }
    }
    private fun tags() = compose.onAllNodes(androidx.compose.ui.test.SemanticsMatcher("any") { true }, useUnmergedTree = true).fetchSemanticsNodes()
        .mapNotNull { n -> n.config.firstOrNull { it.key == androidx.compose.ui.semantics.SemanticsProperties.TestTag }?.value as? String }.filter { it.startsWith("tuto") }
    private fun progress(): TutoProgress = PrefsTutoStore(h.app).load(h.vm.projectId)!!

    @Test
    fun theFingerNeverGoesOnTheFormerStepsPlace() {
        SpotChecks.log = mutableListOf()
        TutoTestHooks.kitOffer = false
        val steps = TutoCourse.of(style)!!.chaptersFor(TutoLevel.Facile).flatMap { it.steps }
        val tempo = steps.indexOfFirst { it.id == "tempo" }
        assertEquals("key", steps[tempo + 1].id)
        h.start(simple = false, build = {
            session.edit { TutoTarget.of(style)!!.blank() }
            PrefsTutoStore(h.app).save(projectId, TutoProgress(style, TutoLevel.Facile, done = steps.take(tempo).map { it.id }.toSet(), current = "tempo"))
        })
        await("panel") { has("tuto_panel") }
        await("the tempo's step") { progress().current == "tempo" && has("tuto_do") }
        // « Montre-moi » on the tempo: its finger on the tempo.
        SpotChecks.log = mutableListOf()
        if (!has("tuto_show")) { click("tuto_toggle"); run(600) }
        click("tuto_show")
        await("demo shown") { has("tuto_demo_caption") }
        await("demo over", 30_000) { !has("tuto_demo_caption") }
        if (has("tuto_demo_caption")) { click("tuto_show"); run(600) }
        if (has("tuto_key_sheet")) runCatching { click("tuto_key_close") }
        // Folded by « Je le fais »: unfolded, then the next step.
        if (!has("tuto_next")) { click("tuto_toggle"); run(600) }
        check(has("tuto_next")) { "F02 tags: ${tags()}" }
        // Lot F02-C (CI 1058): a « Suivant » touched within DEMO_END_GRACE_MS of the demonstration's end is taken as the
        // finger going for « Arrêter » (TUTOB-53) and does nothing; the user's own touch comes after that grace.
        run(TutoController.DEMO_END_GRACE_MS + 200)
        // The first « Suivant » says the tempo is left to do, the second goes on.
        check(!has("tuto_made")) { "F02 tags: ${tags()}" }
        click("tuto_next")
        run(300)
        // Lot F02-C (CI 1058): the first « Suivant » said nothing and the key's step was never reached.
        check(has("tuto_made")) { "the first « Suivant » said nothing, the step stays ${progress().current}, tags ${tags()}" }
        click("tuto_next")
        run(800)
        await("the key's step, tags ${tags()}", 5_000) { progress().current == "key" }
        SpotChecks.log = mutableListOf()
        if (!has("tuto_show")) { click("tuto_toggle"); run(600) }
        check(has("tuto_show")) { "F02 tags: ${tags()}" }
        click("tuto_show")
        // F02-C review: the key's demonstration did run (else an empty log would prove nothing).
        check(has("tuto_demo_caption")) { "no demonstration on the key's step, tags ${tags()}" }
        run(3_000)
        val seen = SpotChecks.log.orEmpty().map { it.first }
        assertTrue("the finger went on the former step's place: $seen", seen.none { "top_tempo" in it })
    }
}
