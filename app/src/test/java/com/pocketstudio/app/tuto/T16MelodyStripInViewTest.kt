package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.human.TutoAnchor
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.tuto.TutoChecks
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
import java.time.Duration

/**
 * TUTO-9-V37 defect 3 (T16-04 seat Gb, es, reggaeton: « Melodía » hidden on the right of the mixing desk).
 * Acceptance: « Au chapitre Mix, la tranche Melodía visée par le tuto est amenée à l'écran (défilement de la table
 * de mixage) ; je n'ai pas à la chercher. »
 */
@RunWith(RobolectricTestRunner::class)
@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
class T16MelodyStripInViewTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() {
        TutoTestHooks.kitOffer = true
        TutoHints.reset()
        h.finish()
    }

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))
    private fun settle(ms: Long = 1500) { var t = 0L; while (t < ms) { idle(50); compose.mainClock.advanceTimeBy(50); compose.waitForIdle(); t += 50 } }
    private fun has(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
    private fun all(): List<SemanticsNode> {
        val out = ArrayList<SemanticsNode>()
        fun walk(n: SemanticsNode) { out += n; n.children.forEach(::walk) }
        walk(compose.onRoot(useUnmergedTree = true).fetchSemanticsNode())
        return out
    }

    private fun melodyStripShown(simple: Boolean, q: String, doIt: Boolean = true) {
        org.robolectric.RuntimeEnvironment.setQualifiers(q)
        val style = "reggaeton"
        val target = TutoTarget.of(style)!!
        val level = if (simple) TutoLevel.Facile else TutoLevel.Pro
        val chapters = TutoCourse.of(style)!!.chaptersFor(level)
        val chapter = chapters.indexOfFirst { c -> c.steps.any { it.check?.startsWith("changed:volumes:pad,lead") == true } } + 1
        assertTrue("reggaeton has its mix chapter", chapter > 0)
        val ch = chapters[chapter - 1]
        val index = ch.steps.indexOfFirst { it.check?.startsWith("changed:volumes") == true }
        val done = chapters.take(chapter - 1).flatMap { it.steps }.map { it.id }.toSet() + ch.steps.take(index).map { it.id }
        TutoTestHooks.kitOffer = false
        h.start(simple = simple, lang = Lang.ES, build = {
            val built = TutoAnchor.built(target.blank(), style, level, chapter)!!
            session.edit { built }
            PrefsTutoStore(h.app).save(projectId, TutoProgress(style, level, done = done, current = ch.steps[index].id))
        })
        settle(2000)
        if (has("tuto_need")) { compose.onNodeWithTag("tuto_need").performClick(); settle(2000) }
        // The seat on the mixer, where the step sends them (the Mode simple's « Mix », else the desk).
        if (!doIt) {
            val tab = if (simple) "tab_simple_Mix" else "tab_Mix"
            assertTrue("$tab shown", has(tab))
            compose.onNodeWithTag(tab).performClick()
            settle(1500)
        }
        // « Acordes » lowered first, as the seat did: « Lo hago yo » now aims at « Melodía ».
        val p = h.vm.project.value
        val pad = TutoChecks.stripOf(p, "pad")!!
        val lead = TutoChecks.stripOf(p, "lead")!!
        h.vm.setChannelVolume(pad, p.mixer.channels[pad].volume - 0.2f)
        settle(1000)
        if (doIt) {
            compose.onNodeWithTag("tuto_do").performClick()
            settle(3000)
            assertEquals("« Lo hago yo » aims at « Melodía »", lead, TutoHints.strip)
        } else settle(3000)
        val tag = if (simple) "mix_strip_$lead" else "strip_$lead"
        val width = compose.onRoot().fetchSemanticsNode().boundsInRoot.width
        val strip = all().firstOrNull { it.config.getOrNull(SemanticsProperties.TestTag) == tag }
        assertTrue("$tag on screen", strip != null)
        val b = strip!!.boundsInRoot
        assertTrue("« Melodía » ($tag) brought into view: $b, screen $width wide", b.left >= -1f && b.right <= width + 1f)
    }

    @Test
    fun spanishPhoneProDeskScrollsToMelodia() = melodyStripShown(simple = false, q = "w360dp-h780dp-port-hdpi")

    // The seat lowered « Acordes » by hand: the tuto now aims at « Melodía », brought into view without searching for it.
    @Test
    fun spanishPhoneProDeskShowsMelodiaOnceAcordesIsLowered() = melodyStripShown(simple = false, q = "w360dp-h780dp-port-hdpi", doIt = false)

    @Test
    fun spanishPhoneSimpleMixShowsMelodiaOnceAcordesIsLowered() = melodyStripShown(simple = true, q = "w360dp-h780dp-port-hdpi", doIt = false)

    @Test
    fun spanishTabletProDeskScrollsToMelodia() = melodyStripShown(simple = false, q = "w800dp-h1280dp-port-xhdpi")

    @Test
    fun spanishPhoneSimpleMixScrollsToMelodia() = melodyStripShown(simple = true, q = "w360dp-h780dp-port-hdpi")
}
