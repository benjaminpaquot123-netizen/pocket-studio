package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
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
 * L30-TUTO-1, TUTOB-42 (tour 9, seats t9-12, t9-42: jungle, English, the « Share » tab, the end with steps left):
 * « Back to the step » was cut by the bottom bar, only its top edge showed. « Quand je suis sur Envoyer, je vois en entier
 * le bouton pour revenir à mon étape. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-port-xxhdpi")
class L30TutoEndBackOnShareTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val style = "jungle"
    private val target = TutoTarget.of(style)!!

    @After
    fun end() {
        RuntimeEnvironment.setFontScale(1f)
        TutoTestHooks.kitOffer = true
        h.finish()
    }

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))
    private fun settle(ms: Long = 2000) { var t = 0L; while (t < ms) { idle(50); compose.mainClock.advanceTimeBy(50); compose.waitForIdle(); t += 50 } }
    private fun has(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
    private fun bounds(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot

    private fun check(font: Float) {
        RuntimeEnvironment.setFontScale(font)
        val all = TutoCourse.of(style)!!.chaptersFor(TutoLevel.Facile).flatMap { it.steps }
        // Seven steps left, as the seats had: the end lists four and « … and 3 more ».
        val done = all.drop(7).dropLast(1).map { it.id }.toSet()
        TutoTestHooks.kitOffer = false
        h.start(simple = true, lang = Lang.EN, build = {
            session.edit { target.blank() }
            PrefsTutoStore(h.app).save(projectId, TutoProgress(style, TutoLevel.Facile, done = done, current = all.last().id))
        })
        settle(2500)
        if (has("tab_Envoyer")) { compose.onNodeWithTag("tab_Envoyer").performClick(); settle(800) }
        val next = compose.onNodeWithTag("tuto_next")
        runCatching { next.performScrollTo() }
        next.performClick()
        settle(800)
        assertTrue("the end's card (${font * 100} %)", has("tuto_end_back"))
        val back = bounds("tuto_end_back")
        val bar = bounds("thumb_bar")
        val density = compose.activity.resources.displayMetrics.density
        assertTrue("« Back to the step » (${back.top}..${back.bottom}) under the bottom bar (top ${bar.top}) at ${font * 100} %", back.bottom <= bar.top + 1f)
        assertTrue("« Back to the step » cut: ${back.height / density} dp high at ${font * 100} %", back.height / density >= 47f)
    }

    @Test
    fun wholeAt100() = check(1f)

    @Test
    fun wholeAt130() = check(1.3f)
}
