package com.pocketstudio.app.testutil

import java.net.ServerSocket
import java.net.SocketException
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread

/**
 * A slow network for one block (lot BANC-INST-6): a local proxy holds the first connection to github.com (the packs'
 * catalogue) [holdMs] and refuses every other one at once, as BenchNetworkEndTest does. [block] gets how many catalogue
 * connections were held so far. The JVM's proxy settings are put back after.
 */
object SlowGithub {
    fun <T> hold(holdMs: Long, block: (held: () -> Int) -> T): T {
        val held = AtomicInteger()
        val server = ServerSocket(0, 50, java.net.InetAddress.getLoopbackAddress())
        val keys = listOf("https.proxyHost", "https.proxyPort", "http.proxyHost", "http.proxyPort")
        val before = keys.associateWith { System.getProperty(it) }
        val proxy = thread(isDaemon = true, name = "slow-github-proxy") {
            try {
                while (true) {
                    val s = server.accept()
                    thread(isDaemon = true) {
                        runCatching {
                            val line = s.getInputStream().bufferedReader().readLine().orEmpty()
                            if (line.startsWith("CONNECT github.com:") && held.getAndIncrement() == 0) Thread.sleep(holdMs)
                            s.close()
                        }
                    }
                }
            } catch (_: SocketException) {
                // the server closed: the block is over
            }
        }
        try {
            for (scheme in listOf("https", "http")) {
                System.setProperty("$scheme.proxyHost", "127.0.0.1")
                System.setProperty("$scheme.proxyPort", server.localPort.toString())
            }
            return block { held.get() }
        } finally {
            before.forEach { (k, v) -> if (v == null) System.clearProperty(k) else System.setProperty(k, v) }
            server.close()
            proxy.join(1_000)
        }
    }
}
