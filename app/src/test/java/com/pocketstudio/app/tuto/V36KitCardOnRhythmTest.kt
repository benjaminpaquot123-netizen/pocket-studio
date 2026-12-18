package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.library.IndexState
import com.pocketstudio.app.library.PacksUi
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.PackEntry
import com.pocketstudio.model.PackIndex
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/**
 * BenStudio Test v36, TUTOA-21 (grave), TUTOB-31, TUTOA-24, TUTOA-16: the robot's route (the panel, « Chapitres »,
 * chapter 2 « Rythme ») found no kit card. The card had come with the catalogue on the course's first step, and the jump
 * to another chapter counted as « Plus tard » (Tour9TutoKitFirstStepTest's rule, meant for « Suivant »).
 * Acceptance: « au tuto Rythme, la carte du kit (tuto_kit) s'affiche avec sa progression, puis Plus tard et le kit entier ».
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "fr-rFR-w360dp-h780dp")
class V36KitCardOnRhythmTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val style = "techno"
    private val target = TutoTarget.of(style)!!

    @After
    fun end() {
        TutoTestHooks.kitOffer = true
        TutoTestHooks.packs = null
        h.finish()
    }

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun await(what: String, timeoutMs: Long = 30_000, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + timeoutMs
        while (!ok()) {
            idle(50)
            compose.mainClock.advanceTimeBy(50)
            compose.waitForIdle()
            check(System.currentTimeMillis() < end) { "$what: not in time" }
        }
    }

    private fun has(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
    private fun progress(): TutoProgress = PrefsTutoStore(h.app).load(h.vm.projectId)!!
    private fun tap(tag: String) {
        val n = compose.onNodeWithTag(tag, useUnmergedTree = true)
        runCatching { n.performScrollTo() }
        n.performClick()
        compose.waitForIdle()
    }

    @Test
    fun theKitCardWaitsForTheRhythmChapterReachedByTheChapterList() {
        val packs = MutableStateFlow(PacksUi())
        TutoTestHooks.packs = packs
        val s = target.style
        val ids = (s.lines.filter { it.voice == null }.mapNotNull { s.kit[it.role] } + s.id).distinct()
        h.start(simple = false, build = {
            session.edit { target.blank() }
            PrefsTutoStore(h.app).save(projectId, TutoProgress(style, TutoLevel.Pro))
        })
        await("panel") { has("tuto_panel") }
        packs.value = PacksUi(IndexState.Ready(PackIndex(ids.map { PackEntry(it, "Pack $it", "$it.zip", "a".repeat(64), 1_500_000, 12) })))
        await("the kit's card on the first step") { has("tuto_kit") }
        compose.mainClock.advanceTimeBy(1_100L)
        idle(300)
        tap("tuto_chapters")
        await("the chapter list") { has("tuto_chapter_1") }
        val before = progress().current
        tap("tuto_chapter_1")
        await("chapter 2") { progress().current != before }
        idle(300)
        compose.mainClock.advanceTimeBy(500)
        compose.waitForIdle()
        // The Rhythm chapter opens on its ready step, where the card waits (« sa carte te le propose plus loin »):
        // no choice made there; « Suivant » leads to its first lesson step, where the card shows.
        assertTrue("no choice made on the ready step (kit \"${progress().kit}\")", progress().kit.isEmpty())
        if (progress().current == "ready") {
            tap("tuto_next")
            await("the first lesson step") { progress().current != "ready" }
            idle(300)
            compose.mainClock.advanceTimeBy(500)
            compose.waitForIdle()
        }
        assertTrue("the kit's card on the Rhythm chapter", has("tuto_kit"))
        assertTrue("its download button", has("tuto_kit_download"))
        assertTrue("its « Plus tard »", has("tuto_kit_later"))
        assertTrue("the step's words", has("tuto_text"))
        assertTrue("no choice made for the user (kit \"${progress().kit}\")", progress().kit.isEmpty())
    }
}
