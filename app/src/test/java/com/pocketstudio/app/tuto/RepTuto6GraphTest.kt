package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.Project
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.sceneLabel
import com.pocketstudio.model.switchScene
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/** Lot REP-TUTO-6, in the whole app. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w393dp-h851dp-xhdpi")
class RepTuto6GraphTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After fun end() {
        TutoTestHooks.kitOffer = true
        TutoHints.reset()
        h.finish()
        RuntimeEnvironment.setFontScale(1f)
    }

    private fun nodes(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes()
    private fun has(tag: String) = nodes(tag).isNotEmpty()
    private fun tick() {
        // The tutorial looks at the song on a thread of its own, in real time: this clock runs ahead of it otherwise.
        Thread.sleep(20)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
        compose.mainClock.advanceTimeBy(100)
        compose.waitForIdle()
    }
    private fun click(tag: String) {
        compose.onAllNodesWithTag(tag).onFirst().performClick()
        repeat(20) { tick() }
    }
    private fun words(n: SemanticsNode): String =
        (n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } + n.children.map(::words)).filter { it.isNotBlank() }.joinToString(" ")
    private fun words(tag: String) = nodes(tag).joinToString(" ", transform = ::words)

    private fun start(style: String, id: String, project: Project) {
        TutoTestHooks.kitOffer = false
        h.start(simple = false, build = {
            session.edit { project }
            PrefsTutoStore(h.app).save(projectId, TutoProgress(style, TutoLevel.Pro, done = emptySet(), current = id))
        })
        repeat(20) { tick() }
    }

    private fun upTo(style: String, id: String): Project {
        val target = TutoTarget.of(style)!!
        var p = target.blank()
        for (s in TutoCourse.of(style)!!.chaptersFor(TutoLevel.Pro).flatMap { it.steps }.takeWhile { it.id != id })
            if (!TutoChecks.done(s, p, target)) p = TutoChecks.show(s, p, target) ?: p
        return p
    }

    /** [tag] is whole between the top bar and the tuto's panel. */
    private fun wholeOverThePanel(tag: String) {
        val n = nodes(tag).firstOrNull()
        assertTrue("$tag is on the screen", n != null)
        val top = n!!.positionInRoot.y
        val panel = nodes("tuto_panel").first().boundsInRoot.top
        assertTrue("$tag cut at its top: ${n.boundsInRoot}, $top", n.boundsInRoot.top <= top + 1f)
        assertTrue("$tag, $top + ${n.size.height}, under the panel at $panel", top + n.size.height <= panel + 1f)
    }

    /** « Après ce bouton, je vois le graphique sans faire défiler. »: other curves stand before the step's, as after a few tries. */
    private fun graphInSightAfter(word: String, place: (Project) -> Project) {
        val p = upTo("acid_techno", "filter")
        val rising = List<Float?>(8) { i -> 0.2f + 0.08f * i }
        val lanes = listOf(AutoTarget(AutoTarget.VOLUME, 0), AutoTarget.acid(0)).map { AutomationLane(it, mode = AutomationLane.SONG, songValues = rising) }
        start("acid_techno", "filter", place(p).copy(automation = lanes))
        assertTrue("« $word »: ${words("tuto_panel")}", word in words("tuto_need"))
        click("tuto_need")
        wholeOverThePanel("song_lane_${AutoTarget.acid(0).pack()}")
    }

    /** Lying down, the panel unfolded: « where to draw » is read without « Lire la suite ». */
    @Test
    @Config(qualifiers = "w800dp-h360dp-land-xhdpi")
    fun whereToDrawIsReadUnfoldedLyingDown() {
        val p = upTo("acid_techno", "filter").let { q -> q.switchScene(q.allScenes.indexOfFirst { it.label == "Drop" }) }
        val beside = AutomationLane(AutoTarget.acid(0), mode = AutomationLane.SONG, songValues = List(8) { i -> 0.2f + 0.08f * (4 - kotlin.math.abs(4 - i)) })
        start("acid_techno", "filter", p.copy(automation = listOf(beside)))
        if (!has("tuto_text")) click("tuto_fold")
        val note = nodes("tuto_note").first()
        assertTrue("« ${words("tuto_note")} »: ${note.boundsInRoot} of ${note.size}", note.boundsInRoot.height >= note.size.height - 1f)
    }

    private fun goToTheDrop() = graphInSightAfter("Aller dans la partie « Drop »") { p -> p.switchScene(p.allScenes.indexOfFirst { it.label != "Drop" }) }
    private fun putTheDropInTheSong() = graphInSightAfter("Mettre « Drop » dans le morceau") { p ->
        val drop = p.allScenes.indexOfFirst { it.label == "Drop" }
        p.copy(song = p.song.filter { it.scene != drop })
    }

    @Test fun afterGoToTheDropISeeTheGraph() = goToTheDrop()
    @Test @Config(qualifiers = "w360dp-h780dp-xhdpi") fun afterGoToTheDropISeeTheGraphOnASmallPhone() = goToTheDrop()
    @Test fun afterTheDropIsInTheSongISeeTheGraph() = putTheDropInTheSong()
}
