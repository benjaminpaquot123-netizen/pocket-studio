package com.pocketstudio.app.update

import android.app.Application
import android.content.ContextWrapper
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.ui.MainViewModel
import com.pocketstudio.app.ui.UpdateState
import com.sun.net.httpserver.HttpServer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.net.InetSocketAddress
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/** Lot C18T-34, C18-fichiers-32: « Annuler » of the app's own update while the network is slow. */
@RunWith(RobolectricTestRunner::class)
class C18t34AnnulerMajTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val more = CountDownLatch(1)
    private val sent = CountDownLatch(1)
    private lateinit var server: HttpServer

    @Before
    fun start() {
        server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.executor = Executors.newCachedThreadPool()
        server.createContext("/") { ex ->
            runCatching {
                ex.sendResponseHeaders(200, 200_000)
                ex.responseBody.write(ByteArray(20_000)); ex.responseBody.flush()
                more.await(20, TimeUnit.SECONDS)
                ex.responseBody.write(ByteArray(20_000)); ex.responseBody.flush()
                sent.countDown()
                Thread.sleep(500)
            }
            ex.close()
        }
        server.start()
        shadowOf(app.packageManager).setCanRequestPackageInstalls(true)
    }

    @After
    fun stop() { more.countDown(); server.stop(0) }

    @Test
    fun cancellingTheDownloadClosesItsWindowForGood() {
        val vm = MainViewModel(app)
        @Suppress("UNCHECKED_CAST")
        val state = MainViewModel::class.java.getDeclaredField("_update").apply { isAccessible = true }.get(vm) as MutableStateFlow<UpdateState>
        state.value = UpdateState.Available(UpdateInfo(999_999, "9.9", "http://127.0.0.1:${server.address.port}/app.apk", ""))
        vm.installUpdate()
        val until = System.currentTimeMillis() + 10_000
        while ((vm.update.value as? UpdateState.Downloading)?.progress?.let { it > 0f } != true) {
            assertTrue("never downloading: ${vm.update.value}", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idle(); Thread.sleep(5)
        }
        Thread.sleep(200)  // the next read is waiting for the network
        vm.cancelUpdate()
        assertEquals(UpdateState.None, vm.update.value)
        more.countDown()
        sent.await(5, TimeUnit.SECONDS)
        repeat(100) { shadowOf(Looper.getMainLooper()).idle(); Thread.sleep(5) }
        assertEquals("the window is back, « Annuler » touched", UpdateState.None, vm.update.value)
    }

    /** What Android's installer holds after an update whose hand-over to it runs [atHandOver] as it starts. */
    private fun sessionsLeft(atHandOver: (Job) -> Unit): Int {
        val small = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        small.createContext("/") { ex -> ex.sendResponseHeaders(200, 100_000); ex.responseBody.write(ByteArray(100_000)); ex.close() }
        small.start()
        try {
            runBlocking {
                launch(Dispatchers.IO) {
                    val me = coroutineContext[Job]!!
                    val phone = object : ContextWrapper(app) {
                        // Asked for by the hand-over alone: the download is over, its file not copied yet.
                        override fun getPackageManager() = super.getPackageManager().also { atHandOver(me) }
                    }
                    UpdateInstaller.downloadAndInstall(phone, UpdateInfo(999_999, "9.9", "http://127.0.0.1:${small.address.port}/app.apk", "")) {}
                }.join()
            }
        } finally { small.stop(0) }
        return app.packageManager.packageInstaller.mySessions.size
    }

    /** « Annuler » while the file is handed to Android: nothing is asked of Android, so no window of its own opens after. */
    @Test
    fun cancellingWhileTheFileIsHandedToAndroidInstallsNothing() = assertEquals(0, sessionsLeft { it.cancel() })

    @Test
    fun controlWithoutCancellingAndroidGetsTheUpdate() = assertEquals(1, sessionsLeft {})
}
