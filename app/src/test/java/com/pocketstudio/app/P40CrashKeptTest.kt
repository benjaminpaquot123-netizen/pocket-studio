package com.pocketstudio.app

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.report.BugReportViewModel
import com.pocketstudio.app.report.HealthMonitor
import com.pocketstudio.app.report.Journal
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** P-40, S-40-4: « Je rouvre la fiche d'un plantage par « Signaler un bug », ou je la ferme : le plantage n'est pas oublié. » */
@RunWith(RobolectricTestRunner::class)
class P40CrashKeptTest {
    private lateinit var vm: BugReportViewModel

    @Before
    fun fresh() {
        Journal.clear()
        HealthMonitor.reset()
        vm = BugReportViewModel(ApplicationProvider.getApplicationContext<Application>())
        vm.request("plantage", crash = CRASH, crashJournal = "{}")
        vm.opened(null)
    }

    @After
    fun back() {
        Journal.clear()
        HealthMonitor.reset()
    }

    @Test
    fun closedThenOpenedFromTheMenuTheCrashIsStillThere() {
        vm.close()
        vm.request("menu")
        vm.opened(null)
        assertEquals(CRASH, vm.state.value.crash)
        assertEquals("{}", vm.state.value.crashJournal)
        assertTrue(vm.reportText().contains("IllegalStateException"))
    }

    @Test
    fun askedAgainWhileOpenTheCrashIsStillThere() {
        vm.request("menu")
        vm.opened(null)
        assertEquals(CRASH, vm.state.value.crash)
    }

    /** The screen behind says nothing about yesterday's crash: not joined on its own, as the first time. */
    @Test
    fun controlTheScreenBehindIsStillNotJoined() {
        vm.close()
        vm.request("menu")
        assertFalse("with the crash, the screen is not joined on its own", vm.state.value.crash != null && vm.state.value.attachAuto)
    }

    /** Taken out by hand, it does not come back. */
    @Test
    fun controlACrashTakenOutStaysOut() {
        vm.removeCrash()
        vm.close()
        vm.request("menu")
        vm.opened(null)
        assertNull(vm.state.value.crash)
        assertTrue(vm.state.value.attachAuto)
    }

    /** A newer crash takes its place. */
    @Test
    fun controlANewerCrashTakesItsPlace() {
        vm.close()
        vm.request("plantage", crash = "java.lang.OutOfMemoryError", crashJournal = null)
        assertEquals("java.lang.OutOfMemoryError", vm.state.value.crash)
        assertNull(vm.state.value.crashJournal)
    }

    private companion object { const val CRASH = "java.lang.IllegalStateException: hier" }
}
