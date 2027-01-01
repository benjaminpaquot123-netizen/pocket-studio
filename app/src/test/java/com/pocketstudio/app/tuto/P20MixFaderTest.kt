package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.learn.SpotChecks
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertEquals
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

/** P-20, V2-423: « Je touche « Y aller » : le curseur entouré est visible en entier. » (the phone upright). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class P20MixFaderTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After fun end() {
        SpotChecks.log = null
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

    /** The techno course at [current], every step before it done in the song. */
    private fun at(current: String, level: TutoLevel, letters: Float, style: String, lang: Lang = Lang.FR) {
        RuntimeEnvironment.setFontScale(letters)
        TutoTestHooks.kitOffer = false
        val target = TutoTarget.of(style)!!
        val done = TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }.takeWhile { it.id != current }
        h.start(simple = level == TutoLevel.Facile, lang = lang, build = {
            var p = target.blank()
            for (s in done) if (!TutoChecks.done(s, p, target)) p = TutoChecks.show(s, p, target) ?: p
            session.edit { p }
            PrefsTutoStore(h.app).save(projectId, TutoProgress(style, level, done = done.map { it.id }.toSet(), current = current))
        })
        repeat(20) { tick() }
    }

    private fun panelTop() = nodes("tuto_panel").first().boundsInRoot.top

    /** Each node [tag] in sight, whole, over the panel. */
    private fun wholeOverThePanel(tag: String, name: String) {
        val top = panelTop()
        val all = nodes(tag)
        assertTrue("$name: $tag is there", all.isNotEmpty())
        val cut = all.filter { it.boundsInRoot.height < it.size.height - 1 || it.boundsInRoot.width < it.size.width - 1 || it.boundsInRoot.bottom > top + 1 }
        assertEquals("$name: every $tag whole over the panel (top $top)", emptyList<String>(), cut.map { "${it.boundsInRoot} of ${it.size}" })
    }

    /** The step « levels » reached, « Y aller » (or « Montre-moi ») touched: the fader it rings is whole. */
    private fun theFaderIsWhole(level: TutoLevel, letters: Float, style: String, lang: Lang = Lang.FR) {
        at("levels", level, letters, style, lang)
        for (time in 1..3) {
            if (!has("tuto_do")) click("tuto_fold")
            // The step is done (the next one waits): every fader it asked for was seen.
            if (!has("tuto_do")) return assertTrue("« Y aller » is there the first time", time > 1)
            click("tuto_do"); repeat(30) { tick() }
            repeat(20) { tick() }
            val ch = TutoHints.strip ?: return assertTrue("no fader asked for the first time", time > 1)
            val tag = when {
                level == TutoLevel.Pro -> "volume_$ch"
                com.pocketstudio.model.Mixer.isPad(ch) -> "mix_pad_fader_${ch - com.pocketstudio.model.Mixer.padChannel(0)}"
                else -> "mix_fader_$ch"
            }
            System.getenv("P20_SHOT")?.let { d -> com.github.takahirom.roborazzi.captureScreenRoboImage(java.io.File(d, "mix-$style-$level-$letters-$time.png").path, com.github.takahirom.roborazzi.RoborazziOptions(taskType = com.github.takahirom.roborazzi.RoborazziTaskType.Record)) }
            System.getenv("P20_SHOT")?.let { println("PAGE " + nodes("simple_mix").map { it.boundsInRoot }) }
            wholeOverThePanel(tag, "$style $level, letters $letters, fader $time")
            compose.runOnIdle { h.vm.session.edit { it.copy(mixer = it.mixer.copy(channels = it.mixer.channels.mapIndexed { i, c -> if (i == ch) c.copy(volume = c.volume * 0.7f) else c })) } }
            repeat(20) { tick() }
        }
    }

    @Test fun simple() = theFaderIsWhole(TutoLevel.Facile, 1f, "techno")
    @Test fun simpleLargeLetters() = theFaderIsWhole(TutoLevel.Facile, 1.3f, "techno")
    @Test fun simpleAcid() = theFaderIsWhole(TutoLevel.Facile, 1f, "acid_techno")
    @Test fun simpleAcidLargeLetters() = theFaderIsWhole(TutoLevel.Facile, 1.3f, "acid_techno")
    @Test @Config(qualifiers = "w360dp-h640dp-port-hdpi") fun simpleSmallPhone() = theFaderIsWhole(TutoLevel.Facile, 1f, "acid_techno")
    @Test @Config(qualifiers = "w411dp-h891dp-port-xhdpi") fun simpleLargePhone() = theFaderIsWhole(TutoLevel.Facile, 1f, "techno")
    /** Written from right to left, the row scrolls the other way. */
    @Test fun simpleArabic() = theFaderIsWhole(TutoLevel.Facile, 1f, "techno", Lang.AR)
    @Test fun console() = theFaderIsWhole(TutoLevel.Pro, 1f, "techno")
    @Test fun consoleLargeLetters() = theFaderIsWhole(TutoLevel.Pro, 1.3f, "techno")
}
