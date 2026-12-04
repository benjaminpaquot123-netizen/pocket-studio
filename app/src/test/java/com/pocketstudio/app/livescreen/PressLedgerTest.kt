package com.pocketstudio.app.livescreen

import com.pocketstudio.app.live.PressLedger
import org.junit.Assert.assertEquals
import org.junit.Test

/** REV-130: two fingers on one Live column play right (a slid finger takes back only its own launch). */
class PressLedgerTest {
    private val ledger = PressLedger()
    private val taken = mutableListOf<String>()
    private val launched = mutableListOf<String>()

    private fun press(button: String, key: String?) = ledger.press(button, key) { launched += button; true }
    private fun retract(button: String, key: String?) = ledger.retract(button, key) { taken += button }

    @Test
    fun aFingerAloneTakesItsLaunchBack() {
        press("pad:kick:0", "kick")
        retract("pad:kick:0", "kick")
        assertEquals(listOf("pad:kick:0"), taken)
    }

    @Test
    fun theFirstFingerSlidingKeepsTheSecondFingersLaunch() {
        press("pad:kick:0", "kick")
        press("pad:kick:1", "kick")
        retract("pad:kick:0", "kick")
        assertEquals(emptyList<String>(), taken)
        retract("pad:kick:1", "kick")
        assertEquals(listOf("pad:kick:1"), taken)
    }

    @Test
    fun anotherColumnIsNotTouched() {
        press("pad:kick:0", "kick")
        press("pad:bass:1", "bass")
        retract("pad:kick:0", "kick")
        assertEquals(listOf("pad:kick:0"), taken)
    }

    @Test
    fun aRowSlidingIsTakenBackAndAPadStillHeldIsLaunchedAgain() {
        press("row:0", null)
        press("pad:bass:1", "bass")
        retract("row:0", null)
        // The row's launch never stays on the other columns; the bass pad, still held, is pressed again.
        assertEquals(listOf("row:0"), taken)
        assertEquals(listOf("row:0", "pad:bass:1", "pad:bass:1"), launched)
    }

    @Test
    fun aPadAlreadyLiftedIsNotLaunchedAgain() {
        press("row:0", null)
        press("pad:bass:1", "bass")
        ledger.release("pad:bass:1")
        retract("row:0", null)
        assertEquals(listOf("row:0"), taken)
        assertEquals(listOf("row:0", "pad:bass:1"), launched)
    }

    @Test
    fun aLiftedFingerHasNothingLeftToTakeBack() {
        press("pad:kick:0", "kick")
        ledger.release("pad:kick:0")
        retract("pad:kick:0", "kick")
        assertEquals(emptyList<String>(), taken)
    }

    @Test
    fun aPadSlidingUnderALaterRowLeavesTheRowsLaunch() {
        press("pad:kick:1", "kick")
        press("row:0", null)
        retract("pad:kick:1", "kick")
        retract("row:0", null)
        assertEquals(listOf("row:0"), taken)
    }

    @Test
    fun aPressThatLaunchedNothingTakesNothingBack() {
        ledger.press("pad:kick:0", "kick") { false }
        retract("pad:kick:0", "kick")
        assertEquals(emptyList<String>(), taken)
    }

    @Test
    fun aSecondRetractOfOnePressDoesNothing() {
        press("pad:kick:0", "kick")
        retract("pad:kick:0", "kick")
        retract("pad:kick:0", "kick")
        assertEquals(listOf("pad:kick:0"), taken)
    }
}
