package benchhold

import java.util.concurrent.CountDownLatch

/**
 * L01, REV-260 (CI 936: OrdinaryTestsLeaveNothingTest « started late » red, « red itself, by name: null »): a worker that
 * has taken the app's work from the queue but is not yet in the app's code. The queue reads empty, no worker shows the
 * app's frames, and the check said « ended ». Here that moment is made [gapMs] long: the worker waits for [release],
 * stays [gapMs] in code that is not the app's (this package, on purpose), then runs [appWork].
 */
class LateHand(private val release: CountDownLatch, private val gapMs: Long, private val appWork: Runnable) : Runnable {
    override fun run() {
        release.await()
        Thread.sleep(gapMs)
        appWork.run()
    }
}
