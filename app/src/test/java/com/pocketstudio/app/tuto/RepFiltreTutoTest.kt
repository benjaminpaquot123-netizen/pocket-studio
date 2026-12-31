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

/**
 * Lot REP-FILTRE, in the whole app.
 * « Quand ma courbe n'est pas sur le Drop, le tuto me dit où la dessiner. »
 * « Après « Poser ce qui manque », je lis tout de suite quel volume régler. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w393dp-h851dp-xhdpi")
class RepFiltreTutoTest {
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

    private fun whereToDraw(line: (Int) -> List<Float?>) {
        val p = upTo("acid_techno", "filter")
        val runs = TutoChecks.runs(p)
        val k = runs.indexOfFirst { p.sceneLabel(it.scene) == "Drop" }
        val (at, bars) = runs.take(k).sumOf { it.bars } to runs[k].bars
        val total = runs.sumOf { it.bars }
        assertTrue("the Drop is not the song's start: $at", at > 0)
        start("acid_techno", "filter", p.switchScene(runs[k].scene).copy(automation = listOf(AutomationLane(AutoTarget.acid(0), mode = AutomationLane.SONG, songValues = line(total)))))
        val wanted = "sur « Drop » : mesures ${at + 1} à ${at + bars}"
        if (!has("tuto_text")) click("tuto_fold")
        assertTrue("unfolded: « $wanted »; read: ${words("tuto_panel")}", wanted in words("tuto_panel"))
        click("tuto_fold")
        assertTrue("folded: « $wanted »; read: ${words("tuto_folded_text")}", wanted in words("tuto_folded_text"))
    }

    @Test fun aCurveBesideTheDropSaysItsBars() = whereToDraw { List(8) { i -> 0.2f + 0.08f * (4 - kotlin.math.abs(4 - i)) } }

    @Test fun aCurveOverTheWholeSongSaysTheDropsBars() = whereToDraw { total -> List(total) { i -> 0.2f + 0.6f * (1f - kotlin.math.abs(2f * i / (total - 1f) - 1f)) } }

    /** Techno's step asks for the Drop's own loop (« Par partie »); its curve drawn elsewhere, moved by [away], says where. */
    private fun loopCurveElsewhere(wanted: String, away: (Project, AutomationLane) -> AutomationLane) {
        val p = upTo("techno", "filter")
        val step = TutoCourse.of("techno")!!.chaptersFor(TutoLevel.Pro).flatMap { it.steps }.first { it.id == "filter" }
        val shown = TutoChecks.show(step, p, TutoTarget.of("techno")!!)!!
        val lane = shown.automation.first { l -> l.mode == AutomationLane.PER_SCENE && l.sceneValues.values.any { v -> v.any { it != null } } }
        val drop = shown.allScenes.indexOfFirst { it.label == "Drop" }
        start("techno", "filter", shown.copy(automation = listOf(away(shown, lane))).switchScene(drop))
        if (!has("tuto_text")) click("tuto_fold")
        assertTrue("unfolded: « $wanted »; read: ${words("tuto_panel")}", wanted in words("tuto_panel"))
        click("tuto_fold")
        assertTrue("folded: « $wanted »; read: ${words("tuto_folded_text")}", wanted in words("tuto_folded_text"))
    }

    /** Seat rep-filtre-tuto-2/a, screen 279: drawn in « Morceau », nothing answered. */
    private fun loopCurveOverTheSong() = loopCurveElsewhere("Touche « Par partie », puis dessine la courbe dans « Drop ».") { _, l ->
        AutomationLane(l.target, mode = AutomationLane.SONG, songValues = List(8) { i -> 0.2f + 0.08f * i })
    }

    @Test fun aLoopCurveDrawnOverTheSongSaysPerPart() = loopCurveOverTheSong()
    @Test @Config(qualifiers = "w800dp-h360dp-land-xhdpi") fun aLoopCurveDrawnOverTheSongSaysPerPartLyingDown() = loopCurveOverTheSong()

    @Test fun aLoopCurveInAnotherPartSaysTheDrop() = loopCurveElsewhere("Ce geste se fait dans la partie « Drop ».") { p, l ->
        val drop = p.allScenes.indexOfFirst { it.label == "Drop" }
        l.copy(sceneValues = mapOf((if (drop == 0) 1 else 0) to l.sceneValues.getValue(drop)))
    }

    private fun volumesRead(letters: Float) {
        RuntimeEnvironment.setFontScale(letters)
        start("techno", "levels", TutoTarget.of("techno")!!.blank())
        if (!has("tuto_text")) click("tuto_fold")
        assertTrue("« Poser ce qui manque »", has("tuto_need_course"))
        click("tuto_need")
        // Which volume: the first strip to bring down, by its name.
        val first = "baisse d'environ 2 dB le curseur de la piste « Accords »"
        fun unfolded() {
            assertTrue("unfolded: the instruction; read: ${words("tuto_panel")}", first in words("tuto_text"))
            val text = nodes("tuto_text").first()
            assertTrue("its first line in sight: ${text.boundsInRoot} of ${text.size}", text.boundsInRoot.height >= minOf(40, text.size.height))
            nodes("tuto_made").firstOrNull()?.let { made ->
                assertTrue("the report comes after the instruction: ${made.positionInRoot.y} / ${text.positionInRoot.y}", made.positionInRoot.y > text.positionInRoot.y)
            }
        }
        fun folded() = assertTrue("folded: which volume; read: ${words("tuto_folded_text")}", first in words("tuto_folded_text"))
        if (has("tuto_text")) { unfolded(); click("tuto_fold"); folded() } else { folded(); click("tuto_fold"); unfolded() }
    }

    @Test fun afterWhatIsMissingIsLaidIReadWhichVolume() = volumesRead(1f)
    @Test fun afterWhatIsMissingIsLaidIReadWhichVolumeInLargeLetters() = volumesRead(1.3f)
    @Test @Config(qualifiers = "w800dp-h360dp-land-xhdpi") fun afterWhatIsMissingIsLaidIReadWhichVolumeLyingDown() = volumesRead(1f)
}
