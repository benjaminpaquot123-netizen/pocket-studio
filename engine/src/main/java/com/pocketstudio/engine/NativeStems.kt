package com.pocketstudio.engine

/**
 * A separated song held by the native engine: four stereo stems (drums, bass, other, vocals) at
 * 48 kHz in 16 bits. The engine keeps its own reference while it plays them, so [close] is safe
 * at any time, and never waits: a copy being made ([stretched], seconds of work) goes on, and the
 * song is freed when the last work on it is over (C18-remix-141). Copies are made one at a time.
 */
class NativeStems private constructor(internal val handle: Long, private val sink: CommandSink? = null) : AutoCloseable {
    // [sink]: the test sink that made this bundle (as NativeSample), asked even once it is unset.

    private val lock = Any()
    /** Both under [lock], held for these two fields only, never during a native call. */
    private var closed = false
    private var users = 0

    /** Runs [work] on the bundle, which stays in memory until it is over (it only reads: several may run at once). */
    private inline fun <T> use(work: () -> T): T {
        synchronized(lock) {
            check(!closed)
            users++
        }
        try {
            return work()
        } finally {
            if (synchronized(lock) { --users == 0 && closed }) release()
        }
    }

    private fun release() {
        if (sink?.stemsRelease(handle) == true) return
        NativeEngine.stemsRelease(handle)
    }

    /** Length in frames at 48 kHz. */
    val frames: Long = sink?.stemsFrames(handle) ?: NativeEngine.stemsFrames(handle)

    /** Interleaved stereo float of one stem's region (for a pad). Empty when out of range. */
    fun extract(stem: Int, start: Long, count: Long): FloatArray = use {
        sink?.stemsExtract(handle, stem, start, count) ?: NativeEngine.stemsExtract(handle, stem, start, count)
    }

    /** Waveform overview of one stem: the peak (0..1) of each of [buckets] slices. Worker thread. */
    fun peaks(stem: Int, buckets: Int): FloatArray = use {
        sink?.stemsPeaks(handle, stem, buckets) ?: NativeEngine.stemsPeaks(handle, stem, buckets)
    }

    /**
     * A copy lasting [ratio] times as long, pitch kept. Blocking (seconds): worker thread. Null if it failed. One at a
     * time in the whole app: each takes hundreds of MB, and one no longer wanted still runs to its end. The song is
     * taken only once it is this copy's turn, so one let go meanwhile is refused as closed, and freed without waiting.
     */
    fun stretched(ratio: Double): NativeStems? = synchronized(stretching) {
        use {
            val h = sink?.stemsStretched(handle, ratio) ?: NativeEngine.stemsStretched(handle, ratio)
            if (h == 0L) null else NativeStems(h, sink)
        }
    }

    override fun close() {
        val free = synchronized(lock) {
            if (closed) return
            closed = true
            users == 0
        }
        if (free) release()
    }

    companion object {
        /** Held for the length of a [stretched], by worker threads only; never by [close]. */
        private val stretching = Any()

        /** Reads and resamples the four WAVs. Blocking (seconds): worker thread. Null if unreadable. */
        /** [data] (interleaved stereo at 48 kHz) as a bundle for the preview player ([NativeEngine.setPreviewStems]). */
        fun fromPcm(data: FloatArray): NativeStems? {
            val sink = NativeEngine.sink
            val mine = sink?.stemsFromPcm(data)
            val handle = mine ?: NativeEngine.stemsFromPcm(data)
            return if (handle == 0L) null else NativeStems(handle, sink.takeIf { mine != null })
        }

        fun load(drums: String, bass: String, other: String, vocals: String): NativeStems? {
            val paths = arrayOf(drums, bass, other, vocals)
            val sink = NativeEngine.sink
            val mine = sink?.stemsLoad(paths)
            val handle = mine ?: NativeEngine.stemsLoad(paths)
            return if (handle == 0L) null else NativeStems(handle, sink.takeIf { mine != null })
        }
    }
}
