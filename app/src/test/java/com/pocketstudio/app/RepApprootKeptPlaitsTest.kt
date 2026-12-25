package com.pocketstudio.app

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.Tour6Shell
import com.pocketstudio.app.nav.appViewModelsOfThisTest
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.InstrumentChoice
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.longFxCount
import com.pocketstudio.model.longFxLimitNotice
import com.pocketstudio.model.track
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** T17-75, fresh review of REP-APPROOT: the kept Plaits sound touched in « Ma bibliothèque » is the one heard, or nothing moves. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
class RepApprootKeptPlaitsTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @After
    fun end() = h.finish()

    private fun settle() = repeat(10) { shell.idle(100) }

    private fun tap(tag: String) {
        check(shell.reached(10_000) { shell.has(tag) }) { "mise en place : « $tag » absent" }
        shell.tap(tag)
        settle()
    }

    private fun shown() = h.vm.project.value.track(h.vm.selectedTrack.value)

    private fun touchTheKeptSound() {
        h.vm.dismissNotice()
        settle()
        tap("thumb_more")
        tap("plus_mine")
        tap("library_kept_plaits_0")
    }

    @Test
    fun aKeptPlaitsSoundTakesThePlaceOfTheInstrument() {
        h.appViewModelsOfThisTest()
        h.start(simple = true)
        h.vm.selectSynthEngine(InstrumentTrack.ENGINE_PLAITS)
        h.vm.savePlaitsFavorite("Cloche")
        h.vm.selectInstrument(InstrumentChoice(0, 0, "Piano"))
        settle()
        check(shown().engine == InstrumentTrack.ENGINE_PLAITS && shown().instrument != null) { "mise en place : pas d'instrument sur Plaits" }
        touchTheKeptSound()
        assertNull("the instrument would still be heard over the sound touched", shown().instrument)
        assertEquals(h.vm.favorites.value.plaits[0].sound, shown().plaits.sanitized())
    }

    @Test
    fun aKeptPlaitsSoundRefusedLeavesTheTrackAsItIs() {
        h.appViewModelsOfThisTest()
        h.start(simple = true)
        val ch = InstrumentTrack.mixerChannel(h.vm.selectedTrack.value)
        val own = shown().engine
        check(own != InstrumentTrack.ENGINE_PLAITS) { "mise en place : la piste joue déjà Plaits" }
        h.vm.applyPlaits(shown().plaits.copy(model = 2))
        h.vm.setInsertType(ch, 1, EffectType.ECHO)
        h.vm.savePlaitsFavorite("Cloche écho")
        h.vm.setInsertType(ch, 1, EffectType.NONE)
        h.vm.applyPlaits(shown().plaits.copy(model = 5))
        h.vm.selectSynthEngine(own)
        val limit = EffectType.longLimit(EffectType.ECHO)
        loop@ for (c in h.vm.project.value.mixer.channels.indices.filter { it != ch }) for (slot in 0 until Mixer.INSERTS) {
            if (h.vm.project.value.mixer.longFxCount(EffectType.ECHO) >= limit) break@loop
            h.vm.setInsertType(c, slot, EffectType.ECHO)
        }
        settle()
        check(h.vm.project.value.mixer.longFxCount(EffectType.ECHO) == limit) { "mise en place : la limite n'est pas atteinte" }
        val before = shown()
        check(before.engine == own) { "mise en place : la piste a changé de moteur" }
        touchTheKeptSound()
        assertEquals("the sound is refused: the track keeps its own", before, shown())
        assertEquals(longFxLimitNotice(EffectType.ECHO), h.vm.notice.value)
    }
}
