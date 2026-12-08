package com.pocketstudio.app.nav

import android.app.Application
import android.os.Looper
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.guide.GuideCard
import com.pocketstudio.app.guide.GuidePanelActions
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.time.Duration

/**
 * F57, TUTOA-44 (seat tab_simple_Clavier: « guide arrange les parties puis à toi touche plus tard »): « Quand le guide me
 * demande d'arranger les parties, il me montre comment au lieu de me dire de passer. » On a style song, in the Mode
 * simple, the card « Arrange les parties » says the gesture (open the parts, then a long press on one), its button
 * « Voir les parties » stands in its step, and its sentence never names « Plus tard ».
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class F57GuideArrangeHowTest {
    @get:Rule
    val compose = createComposeRule()
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun back() {
        I18n.lang = Lang.FR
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
    fun arrangingThePartsShowsHow() {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        val style = StarterWizard.style("jump_up")!!
        val song = StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() })
        vm.session.edit { com.pocketstudio.model.guide.GuideStart.begin(song, com.pocketstudio.model.guide.GuideStart.FIRST) }
        vm.guide.setSimple(true)
        await("the Guide's analysis") { !vm.guide.ui.value.loading && vm.guide.ui.value.simple && vm.guide.ui.value.cards.isNotEmpty() }
        val card = vm.guide.ui.value.cards["start.arrange"]
        assertNotNull("« Arrange les parties » is one of the song's cards", card)
        compose.setContent { PocketStudioTheme { GuideCard(card!!, null, GuidePanelActions()) } }
        compose.waitForIdle()
        val said = compose.onAllNodesWithTag("guide_next_step", useUnmergedTree = true).fetchSemanticsNodes().flatMap { Tour6Shell.textsOf(it) }.joinToString(" ")
        assertTrue("« $said » never says to touch « Plus tard »", !said.contains(tr("Plus tard")))
        val how = tr("À toi : touche « %s », puis garde le doigt sur une partie pour lui ajouter un Fill, un Break ou une Montée.", tr("Voir les parties"))
        assertTrue("« $said » shows how to arrange: « $how »", said.contains(how))
        assertTrue("its button « Voir les parties » is in the step",
            compose.onAllNodesWithTag("guide_open_parts", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty())
    }
}
