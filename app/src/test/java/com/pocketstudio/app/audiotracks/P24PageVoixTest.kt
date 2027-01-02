package com.pocketstudio.app.audiotracks

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import com.pocketstudio.app.rhythm.AudioRecordingUi
import com.pocketstudio.app.rhythm.RecordTarget
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot P-24, « Ma voix »: what the page of the audio tracks says and brings into sight. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
class P24PageVoixTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @After
    fun french() { I18n.lang = Lang.FR }

    private val ui = mutableStateOf(AudioTracksUi(emptyList()))

    private fun show(first: AudioTracksUi, fontScale: Float = 1f, high: Int = 520, actions: AudioTracksActions = AudioTracksActions()) {
        ui.value = first
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                PocketStudioTheme { Box(Modifier.size(360.dp, high.dp).testTag("page")) { AudioTracksScreen(ui.value, actions) } }
            }
        }
        compose.waitForIdle()
    }

    private fun inSight(tag: String): Boolean {
        val page = compose.onNodeWithTag("page").getUnclippedBoundsInRoot()
        val b = compose.onNodeWithTag(tag).getUnclippedBoundsInRoot()
        return b.top >= page.top && b.bottom <= page.bottom
    }

    private val first = AudioClip("a.wav", "Prise 12:00", seconds = 8.0, take = 1)
    private val second = AudioClip("b.wav", "Prise 12:05", seconds = 8.0, take = 2)

    /** The chips lit in the take's card, by their words (« La partie A » is the next take's own place). */
    private fun lit(): List<String> = compose.onAllNodes(isSelected()).fetchSemanticsNodes()
        .map { n -> n.config.getOrNull(SemanticsProperties.Text).orEmpty().joinToString(" ") { it.text } } - "La partie A"

    // V2-223: « Je touche ma prise : ses actions apparaissent. »

    private fun myTakeShowsWhatCanBeDone(fontScale: Float, high: Int) {
        var chosen = -1
        show(AudioTracksUi(listOf(AudioTrack(0, "Voix", clip = second, previous = first))), fontScale, high, AudioTracksActions(chooseTake = { _, i -> chosen = i }))
        compose.onNodeWithTag("audio_take_0_2").performScrollTo()
        compose.waitForIdle()
        assertFalse("control: the take's actions are off the screen", inSight("audio_normalize_0"))
        compose.onNodeWithTag("audio_take_0_2").performClick()
        compose.waitForIdle()
        assertTrue("« Normaliser » at ${compose.onNodeWithTag("audio_normalize_0").getUnclippedBoundsInRoot()}", inSight("audio_normalize_0"))
        assertEquals("the take in place is not chosen again", -1, chosen)
    }

    @Test
    fun myTakeTouchedShowsItsActions() = myTakeShowsWhatCanBeDone(1f, 420)

    @Test
    fun myTakeTouchedShowsItsActionsInBigLetters() = myTakeShowsWhatCanBeDone(1.3f, 520)

    // V2-251: « Sous « Joue », je vois quel choix est en place avant de toucher. »

    private fun placed(clip: AudioClip): List<String> {
        show(AudioTracksUi(listOf(AudioTrack(0, "Voix", clip = clip))))
        return lit()
    }

    @Test
    fun aLoopOfThreeBarsIsLit() {
        val now = placed(first.copy(loopSteps = 48))
        assertTrue("lit: $now", "toutes les 3 mesures" in now)
    }

    @Test
    fun aLoopOfABarAndAHalfIsLit() {
        val now = placed(first.copy(loopSteps = 24))
        assertTrue("lit: $now", "toutes les 1,5 mesures" in now)
    }

    @Test
    fun aStartOnBarElevenIsLit() {
        val now = placed(first.copy(start = 160))
        assertTrue("lit: $now", "11" in now)
    }

    @Test
    fun aStartInsideABarIsLit() {
        val now = placed(first.copy(start = 20))
        assertTrue("lit: $now", "2,25" in now)
    }

    /** Lit is not enough: the chip in place is inside the page, whole, in every row that has no room for all. */
    private fun everyLitChipIsInSight(lang: Lang, fontScale: Float) {
        I18n.lang = lang
        fun song(clip: AudioClip) = AudioTracksUi(listOf(AudioTrack(0, "Voix", clip = clip)), songParts = listOf("A", "B", "C"), sceneTitles = listOf("A", "B", "C"), songBars = 12)
        show(song(first), fontScale, 700)
        for (clip in listOf(first.copy(start = 160, loopSteps = 48), first.copy(start = 112, loopSteps = 128), first.copy(start = 20, loopSteps = 24))) {
            ui.value = song(clip)
            compose.waitForIdle()
            val chips = compose.onAllNodes(isSelected()).fetchSemanticsNodes()
            assertEquals("control: where the next take goes, where this one plays, its start and its loop are lit", 4, chips.size)
            for (n in chips) {
                val from = n.positionInRoot.x / compose.density.density
                val to = from + n.size.width / compose.density.density
                assertTrue("$clip: « ${n.config[SemanticsProperties.Text]} » from $from to $to dp", from >= 28f && to <= 332f)
            }
        }
    }

    @Test
    fun theChoiceInPlaceIsInSight() = everyLitChipIsInSight(Lang.FR, 1f)

    @Test
    fun theChoiceInPlaceIsInSightInArabic() = everyLitChipIsInSight(Lang.AR, 1f)

    /** A choice offered is lit as before, and nothing is added beside it. */
    @Test
    fun control_aChoiceOfferedIsLitAlone() {
        assertEquals(listOf("3", "toutes les 2 mesures"), placed(first.copy(start = 32, loopSteps = 32)))
        compose.onNodeWithText("toutes les 3 mesures").assertDoesNotExist()
    }

    /** « Une fois par partie »: no loop is shown as the choice in place. */
    @Test
    fun control_aTakePlayedOnceShowsNoLoop() = assertEquals(listOf("1", "une fois par partie"), placed(first.copy(loopSteps = 48, once = true)))

    // V2-355: « J'enregistre à partir de la partie C : l'écran dit « à partir de C, mesure 9 ». »

    private fun singing(from: Int, song: Boolean = true, clip: AudioClip? = null) = AudioTracksUi(
        listOf(AudioTrack(0, "Voix", clip = clip)), recording = AudioRecordingUi(0, waiting = false, seconds = 2f, song = song), target = RecordTarget(song, from),
        songParts = listOf("A", "B", "C"), songBars = 12, partStarts = listOf(0, 64, 128),
    )

    @Test
    fun aTakeFromPartCSaysWhereItStarts() {
        show(singing(2))
        compose.onNodeWithText("Voix · à partir de C, mesure 9").assertExists()
        compose.onNode(hasText("tout le morceau", substring = true) and !isSelected() and hasText("sur", substring = true)).assertDoesNotExist()
    }

    @Test
    fun control_aTakeFromTheTopIsOnTheWholeSong() {
        show(singing(0))
        compose.onNodeWithText("Voix · sur tout le morceau").assertExists()
    }

    /** « Refaire » starts where its bars are, not at the part chosen for the next take. */
    @Test
    fun control_aPassageSungAgainDoesNotSayThePartOfTheNextTake() {
        val clip = first.copy(song = true, bpm = 120.0)
        val before = singing(2, clip = clip)
        show(AudioTracksUi(before.tracks, target = before.target, songParts = before.songParts, songBars = 12, partStarts = before.partStarts))
        compose.onNodeWithTag("audio_punch_0").performScrollTo().performClick()
        ui.value = before
        compose.waitForIdle()
        compose.onNodeWithText("à partir de C", substring = true).assertDoesNotExist()
    }

    private fun notSinging(song: AudioTracksUi) =
        AudioTracksUi(song.tracks, target = song.target, songParts = song.songParts, songBars = song.songBars, partStarts = song.partStarts)

    /** Once the passage is sung, the next take says its own place again. */
    @Test
    fun theTakeAfterAPassageSaysWhereItStarts() {
        val song = singing(2, clip = first.copy(song = true, bpm = 120.0))
        show(notSinging(song))
        compose.onNodeWithTag("audio_punch_0").performScrollTo().performClick()
        for (page in listOf(song, notSinging(song), song)) {
            ui.value = page
            compose.waitForIdle()
        }
        compose.onNodeWithText("Voix · à partir de C, mesure 9").assertExists()
    }

    /** A passage refused (no microphone) was never sung: the take started from the top bar says its own place. */
    @Test
    fun theTakeAfterAPassageRefusedSaysWhereItStarts() {
        val song = singing(2, clip = first.copy(song = true, bpm = 120.0))
        show(notSinging(song))
        compose.onNodeWithTag("audio_punch_0").performScrollTo().performClick()
        compose.mainClock.advanceTimeBy(3_000)
        compose.waitForIdle()
        ui.value = song
        compose.waitForIdle()
        compose.onNodeWithText("Voix · à partir de C, mesure 9").assertExists()
    }

    /** The microphone's permission asked over the page takes its time: the passage sung after is still one. */
    @Test
    fun aPassageWaitsForTheMicrophonesPermission() {
        val song = singing(2, clip = first.copy(song = true, bpm = 120.0))
        show(notSinging(song))
        compose.onNodeWithTag("audio_punch_0").performScrollTo().performClick()
        compose.activityRule.scenario.moveToState(Lifecycle.State.STARTED)
        compose.mainClock.advanceTimeBy(10_000)
        compose.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        ui.value = song
        compose.waitForIdle()
        compose.onNodeWithText("Voix · sur tout le morceau").assertExists()
        compose.onNodeWithText("à partir de C", substring = true).assertDoesNotExist()
    }

    // S-02-5: « Je finis une prise : « Ta prise est gardée » s'affiche à chaque fois, même si l'écriture tarde. »

    /** The take ends, « saving » comes [late] frames after, then its sound. */
    private fun takeWritten(late: Int, clip: AudioClip?) {
        fun page(clip: AudioClip?, singing: Boolean, saving: Boolean) =
            AudioTracksUi(listOf(AudioTrack(0, "Voix", clip = clip)), recording = if (singing) AudioRecordingUi(0, waiting = false, seconds = 3f) else null, saving = saving)
        show(page(null, singing = true, saving = false))
        if (late > 0) {
            ui.value = page(null, singing = false, saving = false)
            compose.waitForIdle()
            compose.mainClock.advanceTimeBy(16L * late)
            compose.waitForIdle()
        }
        ui.value = page(null, singing = false, saving = true)
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(3_000)
        compose.waitForIdle()
        ui.value = page(clip, singing = false, saving = false)
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
    }

    @Test
    fun aTakeWrittenLateIsSaidKept() {
        takeWritten(late = 20, first)
        compose.onNodeWithTag("audio_kept_0").assertExists()
        assertTrue("in sight", inSight("audio_kept_0"))
    }

    @Test
    fun control_aTakeWrittenAtOnceIsSaidKept() {
        takeWritten(late = 0, first)
        compose.onNodeWithTag("audio_kept_0").assertExists()
    }

    /** A take thrown away is never said kept, even when a take of its number comes back later (Rétablir). */
    @Test
    fun control_aTakeThrownAwayIsNeverSaidKept() {
        takeWritten(late = 20, null)
        compose.mainClock.advanceTimeBy(5_000)
        ui.value = AudioTracksUi(listOf(AudioTrack(0, "Voix", clip = first)))
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_500)
        compose.onNodeWithTag("audio_kept_0").assertDoesNotExist()
    }

    // S-74-6: « Au-dessus du bouton « Recaler », une phrase me dit à quoi il sert pour une boucle étirée. »

    @Test
    fun aStretchedLoopSaysWhatRecalerIsFor() {
        show(AudioTracksUi(listOf(AudioTrack(0, "Boucle", clip = first.copy(bpm = 100.0, fit = true))), tempoBpm = 120.0))
        compose.onNodeWithTag("audio_realign_0").assertExists()
        val words = compose.onNodeWithTag("audio_stretched_0")
        words.assertTextEquals("Cette boucle est étirée pour suivre le tempo du morceau. Recale-la pour pouvoir y refaire un passage.")
        assertTrue("above its button", words.getUnclippedBoundsInRoot().bottom <= compose.onNodeWithTag("audio_realign_0").getUnclippedBoundsInRoot().top)
    }

    /** A take off the tempo keeps its own sentence; a loop at the tempo has neither. */
    @Test
    fun control_theSentenceIsForAStretchedLoopOnly() {
        show(AudioTracksUi(listOf(AudioTrack(0, "Voix", clip = first.copy(bpm = 100.0))), tempoBpm = 120.0))
        compose.onNodeWithTag("audio_tempo_0").assertExists()
        compose.onNodeWithTag("audio_stretched_0").assertDoesNotExist()
        ui.value = AudioTracksUi(listOf(AudioTrack(0, "Boucle", clip = first.copy(bpm = 120.0, fit = true))), tempoBpm = 120.0)
        compose.waitForIdle()
        compose.onNodeWithTag("audio_stretched_0").assertDoesNotExist()
    }

    // V2-252, already done: « Chaque passage se distingue par son numéro. »

    @Test
    fun partsOfTheSameNameReadByTheirNumber() {
        val page = AudioTracksUi(listOf(AudioTrack(0, "Voix", clip = first.copy(song = true))), target = RecordTarget(true, 0),
            songParts = listOf("Refrain", "Couplet", "Refrain"), songBars = 12, partStarts = listOf(0, 64, 128))
        show(page)
        // Once in « Enregistrer sur », once in the take's own « Mettre au début de ».
        for (name in listOf("1. Refrain", "2. Couplet", "3. Refrain")) {
            assertEquals(name, 2, compose.onAllNodes(hasText(name)).fetchSemanticsNodes().size)
        }
    }
}
