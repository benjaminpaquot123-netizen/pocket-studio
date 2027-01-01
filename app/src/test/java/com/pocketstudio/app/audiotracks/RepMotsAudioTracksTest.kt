package com.pocketstudio.app.audiotracks

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.audit.CutWords
import com.pocketstudio.app.rhythm.SampleInfo
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** CMA-93, CMA-83, CMA-90, T12-39: the voice screen (Pistes audio) on a 360 dp phone. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class RepMotsAudioTracksTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @After
    fun tearDown() {
        I18n.lang = Lang.FR
        RuntimeEnvironment.setFontScale(1f)
    }

    private val titles = listOf("A · Couplet", "B · Refrain")
    private val take = AudioClip("a.wav", "Prise 12:00", seconds = 7.0, take = 1)
    private val info = mapOf("a.wav" to SampleInfo(7.0, FloatArray(200) { (it % 10) / 10f }))
    private var lang by mutableStateOf(Lang.FR)
    private var ui by mutableStateOf(AudioTracksUi(emptyList()))

    private fun show(first: AudioTracksUi, fontScale: Float = 1f) {
        if (fontScale != 1f) RuntimeEnvironment.setFontScale(fontScale)
        ui = first
        compose.setContent { I18n.lang = lang; key(lang) { PocketStudioTheme { AudioTracksScreen(ui, AudioTracksActions()) } } }
        compose.waitForIdle()
    }

    /** The screen with [track], the part [part] of [names] open. */
    private fun seen(track: AudioTrack, part: Int, names: List<String> = titles) =
        AudioTracksUi(listOf(track), info = info, songParts = names, sceneTitles = names, scene = part, sceneTitle = names[part])

    private fun track(scene: Int?) = AudioTrack(0, "Voix", clip = take.copy(scene = scene))

    private fun waveformInEachPart(fontScale: Float) {
        show(seen(track(0), 0), fontScale)
        val problems = ArrayList<String>()
        for (part in titles.indices) for (own in listOf(0, 1, null)) {
            ui = seen(track(own), part)
            compose.waitForIdle()
            val where = "part $part, take of ${own ?: "none"}"
            compose.onNodeWithTag("waveform").performScrollTo().assertIsDisplayed()
            CutWords.under(compose, "audio_track_0").mapTo(problems) { "$where: $it" }
            val card = compose.onNodeWithTag("audio_track_0").getUnclippedBoundsInRoot()
            val inCard = hasAnyAncestor(hasTestTag("audio_track_0")) and SemanticsMatcher.keyIsDefined(SemanticsProperties.Text)
            val nodes = compose.onAllNodes(inCard, useUnmergedTree = true)
            for (i in nodes.fetchSemanticsNodes().indices) {
                // V2-251, « Sous « Joue », je vois quel choix est en place avant de toucher. »: a row that scrolls opens on the
                // choice in place, so its first ones may be past its left edge. It cuts them there: what must stay in the card is the row.
                val text = nodes[i].fetchSemanticsNode()
                val row = generateSequence(text) { it.parent }.firstOrNull { SemanticsProperties.HorizontalScrollAxisRange in it.config } ?: text
                val b = with(compose.density) { DpRect(row.positionInRoot.x.toDp(), row.positionInRoot.y.toDp(), (row.positionInRoot.x + row.size.width).toDp(), (row.positionInRoot.y + row.size.height).toDp()) }
                if (b.top < card.top - 1.dp || b.bottom > card.bottom + 1.dp || b.left < card.left - 1.dp) {
                    problems += "$where: ${nodes[i].fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text)} leaves the card ($b, card $card)"
                }
            }
        }
        assertTrue(problems.distinct().joinToString("\n"), problems.isEmpty())
    }

    /** CMA-93: « Dans chaque partie, je vois la forme d'onde de la prise et le texte ne chevauche pas la carte. » */
    @Test fun everyPartShowsTheTakesWaveform() = waveformInEachPart(1f)

    @Test fun everyPartShowsTheTakesWaveformAt200() = waveformInEachPart(2f)

    /** CMA-83: « À 360 dp et à 200 %, je lis en entier « Tout le morceau » dans « Enregistrer sur ». » */
    @Test
    fun theWholeSongChoiceIsReadWholeAt200() {
        show(AudioTracksUi(listOf(track(0)), songParts = titles, sceneTitles = titles, scene = 1, sceneTitle = titles[1]), 2f)
        val problems = ArrayList<String>()
        for (l in Lang.entries) {
            lang = l
            I18n.lang = l
            compose.waitForIdle()
            val chip = compose.onNodeWithTag("audio_target_song").getUnclippedBoundsInRoot()
            if (chip.right > 360.dp || chip.left < 0.dp) problems += "${l.code}: « ${tr("Tout le morceau")} » from ${chip.left} to ${chip.right} on 360 dp"
            CutWords.under(compose, "audio_target").mapTo(problems) { "${l.code}: $it" }
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    /** CMA-90: « Après avoir choisi la partie A, l'option dit « La partie A ». » */
    @Test
    fun theOptionNamesThePartTheTakePlaysIn() {
        show(seen(track(0), 1, listOf("A", "B")))
        fun says(tag: String, text: String) =
            compose.onAllNodes(hasText(text) and (hasTestTag(tag) or hasAnyAncestor(hasTestTag(tag))), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        assertTrue("the take of part A, seen from part B", says("audio_scene_0", tr("La partie %s", "A")))
        ui = seen(track(0), 0, listOf("A", "B"))
        compose.waitForIdle()
        assertTrue("part A chosen: where it plays", says("audio_scene_0", tr("La partie %s", "A")))
        assertTrue("part A chosen: where to record", says("audio_target_scene", tr("La partie %s", "A")))
    }

    /** T12-39: « L'aide de l'écran voix parle de ce que je vois. » */
    @Test
    fun theHelpNamesTheControlsOfTheScreen() {
        val missing = ArrayList<String>()
        show(AudioTracksUi(listOf(track(0)), info = info, songParts = titles, sceneTitles = titles, sceneTitle = titles[0]))
        for (l in Lang.entries) {
            lang = l
            I18n.lang = l
            compose.waitForIdle()
            val dots = compose.onAllNodes(hasContentDescription(tr("Qu'est-ce que « %s » ?", tr("Piste audio"))))
            assertEquals("${l.code}: one help dot", 1, dots.fetchSemanticsNodes().size)
            dots[0].performScrollTo().performClick()
            compose.waitForIdle()
            val help = compose.onAllNodes(hasText(tr("Enregistrer sur"), substring = true) and hasAnyAncestor(isDialog()), useUnmergedTree = true)
                .fetchSemanticsNodes().joinToString(" ") { n -> n.config[SemanticsProperties.Text].joinToString(" ") { it.text } }
            if (help.isEmpty()) missing += "${l.code}: the help does not say « ${tr("Enregistrer sur")} »"
            // « Enregistrer sur » holds « Enregistrer »: taken out first, the button's own name must still be there.
            else if (tr("Enregistrer") !in help.replace(tr("Enregistrer sur"), "")) missing += "${l.code}: the help does not say « ${tr("Enregistrer")} »"
        }
        assertTrue(missing.joinToString("\n"), missing.isEmpty())
    }
}
