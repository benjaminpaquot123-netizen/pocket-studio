package com.pocketstudio.app.rhythm

import com.pocketstudio.model.*
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** C18-rythme-193: « Le casque qui fait réentendre une chanson plus longue que la boucle le dit, comme le haut-parleur. » */
@RunWith(RobolectricTestRunner::class)
class RepRestesPistesStemSoloTest : RepRestesPistesBase() {
    private fun loopWithASong(mute: Boolean) = open(Project(tempoBpm = 120.0, remix = Remix(setId = "s", name = "Chanson", songBpm = 120.0,
        firstBeat = 0.0, seconds = 180.0, placed = true, stems = List(4) { StemMix(mute = mute) })))

    private fun said(vm: RhythmViewModel) = vm.notice.value.orEmpty().contains("de plus que ta boucle")

    @Test
    fun theHeadphonesSayTheSongRunsPastTheLoop() {
        val vm = loopWithASong(mute = true)
        vm.toggleStemSolo(3)
        assertTrue("said: ${vm.notice.value}", said(vm))
    }

    @Test
    fun control_theSpeakerSaysIt() {
        val vm = loopWithASong(mute = true)
        vm.toggleStemMute(3)
        assertTrue("said: ${vm.notice.value}", said(vm))
    }

    @Test
    fun control_theHeadphonesSayNothingWhenTheSongWasHeardAlready() {
        val vm = loopWithASong(mute = false)
        vm.toggleStemSolo(3)
        assertFalse(said(vm))
    }
}
