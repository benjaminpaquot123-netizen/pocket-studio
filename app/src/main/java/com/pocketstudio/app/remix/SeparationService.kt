package com.pocketstudio.app.remix

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.pocketstudio.app.MainActivity
import com.pocketstudio.app.R
import com.pocketstudio.app.audio.AudioDecoder
import com.pocketstudio.app.download.VerifiedDownload
import com.pocketstudio.app.generate.GenerationJob
import com.pocketstudio.app.generate.GenerationModel
import com.pocketstudio.app.generate.ModelDownload
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.separation.Demucs
import com.pocketstudio.separation.SeparationResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.roundToInt
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.app.report.forUser
import com.pocketstudio.app.report.isNetworkFailure
import com.pocketstudio.app.report.isStorageFull

/**
 * Splits a song into stems (or downloads the model) in the foreground: it takes minutes, so it
 * must survive the screen going off and the user switching apps. One job at a time.
 */
class SeparationService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val cancelled = AtomicBoolean(false)
    private var running = false
    /** What [running] is, whatever is asked for next ([currentJob] already names that one). */
    private var runningJob: String? = null
    private var wakeLock: PowerManager.WakeLock? = null
    /** Why Android itself stopped the job ([onTimeout]); null: it did not. Its pass, still winding down, ends with it. */
    @Volatile private var stoppedByAndroid: String? = null
    private var lastPercent = -1
    private var lastTitle: String? = null
    /** The job this service runs ([JOB_SEPARATION] or [JOB_GENERATION]): its « Annuler » names it. */
    @Volatile private var currentJob: String? = null
    /** C18-remix-15: asked for while a cancelled job winds down (up to the model's next checkpoint); it starts when that one ends. */
    @Volatile private var next: Intent? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Always honour the foreground promise first, even for a request we then ignore.
        // Platform call on purpose: androidx ServiceCompat (core 1.19) masks out types newer than
        // its table, turning mediaProcessing into "none", which Android 14+ refuses with a crash.
        if (!running) currentJob = jobOf(intent?.action)
        startForeground(NOTIFICATION_ID, notification(tr("Préparation…"), null), foregroundType())
        when (intent?.action) {
            ACTION_CANCEL -> if (cancelApplies(if (running) currentJob else null, intent.getStringExtra(EXTRA_JOB))) {
                cancelled.set(true)
                dropNext()
                if (!running) finish()
            }
            ACTION_DOWNLOAD_GENERATION -> if (!running) {
                running = true
                runningJob = JOB_GENERATION
                cancelled.set(false)
                stoppedByAndroid = null
                wakeLock = getSystemService(PowerManager::class.java)
                    .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "PocketStudio:separation")
                    .apply { acquire(4 * 60 * 60 * 1000L) }
                scope.launch {
                    val end = try {
                        downloadGeneration()
                        ModelDownload.Idle
                    } catch (_: VerifiedDownload.CancelledException) {
                        ModelDownload.Idle
                    } catch (e: VerifiedDownload.NoRoomException) {
                        ModelDownload.Failed(e.forUser())
                    } catch (e: IOException) {
                        AppLog.add("Modèle de génération : ${e.message}")
                        ModelDownload.Failed(
                            if (e.isNetworkFailure()) networkLost(e) else tr("Échec du téléchargement : %s. Relance pour reprendre.", e.forUser()),
                        )
                    } catch (e: Exception) {
                        AppLog.add("Modèle de génération : ${e.javaClass.simpleName} ${e.message}")
                        ModelDownload.Failed(tr("Échec du téléchargement (%s).", e.javaClass.simpleName))
                    }
                    // Stopped by Android: its reason stays on screen, whatever the pass says while it winds down.
                    val stopped = stoppedByAndroid?.takeIf { !GenerationModel.isInstalled(this@SeparationService) }
                    GenerationJob.set(stopped?.let { ModelDownload.Failed(it) } ?: end)
                    withContext(Dispatchers.Main) { ended() }
                }
            } else {
                GenerationJob.set(ModelDownload.Failed(tr("Une séparation est en cours : attends qu'elle finisse.")))
            }
            ACTION_DOWNLOAD_MODEL, ACTION_SEPARATE -> if (!running) {
                begin(intent)
            } else if (cancelled.get() && stoppedByAndroid == null) {
                // C18-remix-15: the job on its way out was cancelled: this one waits for its end, and the screen says so.
                dropNext()
                next = intent
                val separation = runningJob == JOB_SEPARATION
                currentJob = jobOf(intent.action)
                SeparationJob.begin()
                // Said only of a separation (the generation model's download may be the one that ends).
                _waiting.value = separation
                SeparationJob.set(
                    if (intent.data == null) SeparationState.DownloadingModel(0f)
                    else SeparationState.Decoding(intent.getStringExtra(EXTRA_NAME) ?: tr("Morceau")),
                )
            } else {
                // Another job (the generation model download) holds the service: say so, keep nothing.
                intent.data?.let { runCatching { contentResolver.releasePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION) } }
                if (!SeparationJob.state.value.busy) {
                    SeparationJob.set(SeparationState.Failed(tr("Un téléchargement de modèle est en cours : réessaie quand il sera fini.")))
                }
            }
            else -> if (!running) finish()
        }
        return START_NOT_STICKY
    }

    /** Starts [intent]'s job: the separation of its song, or its model's download alone. */
    private fun begin(intent: Intent) {
        running = true
        runningJob = JOB_SEPARATION
        cancelled.set(false)
        stoppedByAndroid = null
        SeparationJob.begin()
        val uri = intent.data
        val name = intent.getStringExtra(EXTRA_NAME) ?: tr("Morceau")
        wakeLock = getSystemService(PowerManager::class.java)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "PocketStudio:separation")
            .apply { acquire(4 * 60 * 60 * 1000L) }
        scope.launch {
            val ended = try {
                // REMIX-PLANTAGE: marked before the model download too, so a song whose 174 MB
                // model was still coming when Android closed the app is said on the next start.
                if (intent.action == ACTION_SEPARATE && uri != null) {
                    // Busy first: a Remix page opening now must not take the marker for a dead job.
                    SeparationJob.set(
                        if (SeparationModel.isInstalled(this@SeparationService)) SeparationState.Decoding(name)
                        else SeparationState.DownloadingModel(0f, name),
                    )
                    SeparationJob.markRunning(this@SeparationService, name, uri.toString())
                }
                // Lot F52, DIALOG-57: the model's progress names the song waiting for it.
                ensureModel(if (intent.action == ACTION_SEPARATE && uri != null) name else null)
                if (intent.action == ACTION_SEPARATE && uri != null) separate(uri, name) else SeparationState.Idle
            } catch (_: VerifiedDownload.CancelledException) {
                SeparationState.Idle
            } catch (_: AudioDecoder.CancelledException) {
                SeparationState.Idle
            } catch (e: AudioDecoder.TooLongException) {
                SeparationState.Failed(tooLong(e.seconds))
            } catch (e: VerifiedDownload.NoRoomException) {
                SeparationState.Failed(e.forUser())
            } catch (e: IOException) {
                AppLog.add("Séparation : ${e.message}")
                SeparationState.Failed(if (e.isNetworkFailure()) networkLost(e) else tr("Échec : %s.", e.forUser()))
            } catch (_: OutOfMemoryError) {
                AppLog.add("Séparation : mémoire Java insuffisante")
                SeparationState.Failed(tr("Mémoire insuffisante : essaie une chanson plus courte."))
            } catch (e: Exception) {
                // Codec errors, revoked file access…: report, never crash the app mid-job.
                AppLog.add("Séparation : ${e.javaClass.simpleName} ${e.message}")
                SeparationState.Failed(tr("Ce fichier n'a pas pu être lu (%s).", e.javaClass.simpleName))
            } finally {
                SeparationJob.clearRunning(this@SeparationService)
                // The same song asked for again keeps its access.
                if (uri != null && uri != next?.data) {
                    runCatching { contentResolver.releasePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
                }
            }
            // Stopped by Android: its reason stays on screen, whatever the pass says while it winds down.
            val end = stoppedByAndroid?.takeIf { ended !is SeparationState.Done }?.let { SeparationState.Failed(it) } ?: ended
            // Another song waits: the screen already speaks of that one.
            if (next == null) SeparationJob.set(end)
            if (end is SeparationState.Failed) AppLog.add("Séparation : échec affiché « ${end.message} »")
            if (next == null) notifyEnd(end)
            withContext(Dispatchers.Main) { ended() }
        }
    }

    /** The song waiting for its turn is given up (« Annuler », or Android stops the service). */
    private fun dropNext() {
        next?.data?.let { runCatching { contentResolver.releasePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION) } }
        next = null
        _waiting.value = false
    }

    /** A job ended: the one asked for meanwhile starts, or the service stops. */
    private fun ended() {
        val waiting = next ?: return finish()
        next = null
        _waiting.value = false
        wakeLock?.let { if (it.isHeld) it.release() }
        currentJob = jobOf(waiting.action)
        begin(waiting)
    }

    // Android 15+ caps media processing at 6 h a day: stop cleanly instead of being killed.
    override fun onTimeout(startId: Int, fgsType: Int) {
        val generation = GenerationJob.download.value is ModelDownload.Running
        val why = if (generation || SeparationJob.state.value is SeparationState.DownloadingModel) {
            tr("Android a arrêté le téléchargement (temps maximum par jour atteint).")
        } else {
            tr("Android a arrêté la séparation (temps maximum par jour atteint).")
        }
        // Before the stop itself: the pass reads it to know what came is to be kept, and what to say.
        stoppedByAndroid = why
        cancelled.set(true)
        dropNext()
        if (generation) GenerationJob.set(ModelDownload.Failed(why)) else SeparationJob.set(SeparationState.Failed(why))
        finish()
    }

    override fun onDestroy() {
        cancelled.set(true)
        dropNext()
        scope.cancel()
        wakeLock?.let { if (it.isHeld) it.release() }
        super.onDestroy()
    }

    private fun finish() {
        running = false
        currentJob = null
        wakeLock?.let { if (it.isHeld) it.release() }
        wakeLock = null
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    /** A pass's own progress, silent once another song waits for its end. */
    private fun tell(state: SeparationState) {
        if (next == null) SeparationJob.set(state)
    }

    private fun ensureModel(song: String? = null) {
        if (SeparationModel.isInstalled(this)) return
        VerifiedDownload.checkRoom(listOf(SeparationModel.SPEC to SeparationModel.file(this)), filesDir.usableSpace)
        tell(SeparationState.DownloadingModel(0f, song))
        // A cut connection keeps what came: the next try asks for the rest only (174 MB).
        VerifiedDownload.fetch(SeparationModel.SPEC, SeparationModel.file(this), { p ->
            tell(SeparationState.DownloadingModel(p, song))
            progress(tr("Téléchargement du modèle"), p)
        }, cancelled::get, resume = true, keepWhenStopped = { stoppedByAndroid != null })
    }

    /** Files already there (checked by size) are kept, and a cut file resumes where it stopped. */
    private fun downloadGeneration() {
        val specs = GenerationModel.SPECS
        VerifiedDownload.checkRoom(specs.map { it to GenerationModel.file(this, it) }, filesDir.usableSpace)
        var done = 0L
        GenerationJob.set(ModelDownload.Running(0f))
        for (spec in specs) {
            val target = GenerationModel.file(this, spec)
            if (target.length() != spec.sizeBytes) {
                VerifiedDownload.fetch(spec, target, { p ->
                    val total = (done + p * spec.sizeBytes) / GenerationModel.TOTAL_BYTES
                    GenerationJob.set(ModelDownload.Running(total))
                    progress(tr("Téléchargement du modèle de génération"), total)
                }, cancelled::get, resume = true, keepWhenStopped = { stoppedByAndroid != null })
            }
            done += spec.sizeBytes
        }
    }

    private fun separate(uri: Uri, name: String): SeparationState {
        if (!work.available) return SeparationState.Failed(tr("La séparation n'est pas disponible sur cet appareil."))
        if (GenerationJob.generating.get()) return SeparationState.Failed(tr("Une génération de son est en cours : relance quand elle sera finie."))
        tell(SeparationState.Decoding(name))
        // Found on the next start if Android stops the app meanwhile (cleared when the job ends).
        SeparationJob.markRunning(this, name, uri.toString())
        progress(tr("Lecture de « %s »", name), null)
        val dir = File(cacheDir, "separation").apply { deleteRecursively(); mkdirs() }
        try {
            val raw = read(uri, File(dir, "input.raw"))
            if (raw.seconds < 1.0) return SeparationState.Failed(tr("Son trop court (1 seconde au minimum)."))
            val key = (VerifiedDownload.sha256(raw.file) + "|${raw.channels}|${raw.sampleRate}|${SeparationModel.VERSION}")
                .let { VerifiedDownload.sha256Of(it) }.take(24)
            val final = StemStore.dirFor(this, key)
            // Looked for before the clean-up: a song still in the list is never separated a second time. Chosen again
            // under another name, it takes that name.
            val known = StemStore.read(final)?.let { StemStore.touch(it.copy(name = name)) }
            StemStore.prune(this)
            if (known != null) return SeparationState.Done(known)
            // Four stereo float stems at 44.1 kHz, plus margin.
            val needed = (raw.seconds * Demucs.SAMPLE_RATE * 2 * 4 * 4 * 1.1).toLong()
            if (filesDir.usableSpace < needed) {
                return SeparationState.Failed(tr("Stockage plein : il faut %d Mo libres.", needed / 1_000_000))
            }
            // The model needs about 2.6 GB while it runs (measured), plus the song and its stems.
            val availMem = work.availableMemory(this)
            val neededRam = RemixMemory.needed(raw.seconds)
            AppLog.add("Séparation : mémoire libre ${availMem / 1_000_000} Mo, besoin ~${neededRam / 1_000_000} Mo")
            if (availMem < neededRam) {
                return SeparationState.Failed(
                    RemixMemory.notEnough(availMem, neededRam),
                )
            }
            // A corrupt model could crash ONNX Runtime: check it each time (a second or two).
            if (!VerifiedDownload.verify(SeparationModel.SPEC, SeparationModel.file(this))) {
                SeparationModel.file(this).delete()
                return SeparationState.Failed(tr("Modèle abîmé, supprimé : relance pour le retélécharger."))
            }
            val part = File(final.parentFile, "$key.part").apply { deleteRecursively() }
            // Audit stage 3: whatever fails from here (the analysis, a full phone at the rename or the
            // meta file), no half-made song stays behind (hundreds of MB until the next separation).
            try {
                return separateInto(part, final, raw, name)
            } catch (e: Throwable) {
                part.deleteRecursively()
                if (StemStore.read(final) == null) final.deleteRecursively()
                throw e
            }
        } finally {
            dir.deleteRecursively()
        }
    }

    /** The song's sound; a phone too full to hold it gets the room of the old songs first (the usual clean-up). */
    private fun read(uri: Uri, target: File): AudioDecoder.RawAudio {
        fun decode() = work.decode(this, uri, target, MAX_SECONDS.toDouble(), cancelled::get)
        return try {
            decode()
        } catch (e: IOException) {
            if (!e.isStorageFull()) throw e
            target.delete()
            StemStore.prune(this)
            decode()
        }
    }

    /** No network, or cut in the middle: said in the interface's words, with what to do (what came is kept). */
    private fun networkLost(e: IOException) =
        tr("Échec du téléchargement : %s. Vérifie ta connexion internet, puis relance.", e.forUser())

    private fun separateInto(part: File, final: File, raw: AudioDecoder.RawAudio, name: String): SeparationState {
        // REMIX-R, CMA-19: the Remix tells the time left from when the model started.
        val startedAt = android.os.SystemClock.elapsedRealtime()
        tell(SeparationState.Separating(name, 0f, startedAt))
        AppLog.add("Séparation : modèle lancé (${raw.seconds.roundToInt()} s, ${raw.channels} canaux, ${raw.sampleRate} Hz)")
        val (result, why) = work.separate(SeparationModel.file(this), raw, part) { p ->
            tell(SeparationState.Separating(name, p, startedAt))
            progress(tr("Séparation de « %s »", name), p)
            !cancelled.get()
        }
        if (result != SeparationResult.Ok) {
            part.deleteRecursively()
            // The model's own words (an ONNX Runtime error…) reach the bug report.
            if (result != SeparationResult.Cancelled) AppLog.add("Séparation : le modèle a échoué (${result.name}) : ${why.ifBlank { "sans détail" }}")
            return when (result) {
                SeparationResult.Cancelled -> SeparationState.Idle
                SeparationResult.BadInput -> SeparationState.Failed(tr("Son illisible."))
                SeparationResult.IoError -> SeparationState.Failed(tr("Écriture impossible (stockage plein ou mémoire insuffisante)."))
                SeparationResult.OutOfMemory -> SeparationState.Failed(RemixMemory.outOfMemory())
                else -> SeparationState.Failed(tr("Le modèle de séparation a échoué."))
            }
        }
        // « Annuler » touched once the model was done: nothing is kept (audit 02 M12).
        if (cancelled.get()) {
            part.deleteRecursively()
            return SeparationState.Idle
        }
        tell(SeparationState.Analysing(name))
        progress(tr("Tempo et tonalité de « %s »", name), null)
        val info = work.analyse(part)
        if (cancelled.get()) {
            part.deleteRecursively()
            return SeparationState.Idle
        }
        final.deleteRecursively()
        if (!part.renameTo(final)) throw IOException(tr("écriture impossible"))
        val set = StemStore.commit(final, name, raw.seconds, info)
        StemStore.prune(this)
        AppLog.add("Séparation : « $name » (${raw.seconds.roundToInt()} s) terminée")
        return SeparationState.Done(set)
    }


    private fun progress(title: String, fraction: Float?) {
        val percent = fraction?.let { (it * 100).roundToInt() } ?: -1
        // A service Android stopped posts nothing more: its notification would stay there for good.
        if (stoppedByAndroid != null || next != null || (percent == lastPercent && title == lastTitle)) return
        lastPercent = percent
        lastTitle = title
        post(NOTIFICATION_ID, notification(title, fraction))
    }

    private fun notifyEnd(state: SeparationState) {
        val text = when (state) {
            is SeparationState.Done -> tr("« %s » est séparé : touche pour l'ouvrir.", state.set.name)
            is SeparationState.Failed -> state.message
            else -> return
        }
        post(
            DONE_NOTIFICATION_ID,
            NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("BenStudio")
                .setContentText(text)
                .setContentIntent(openApp(JOB_SEPARATION))
                .setAutoCancel(true)
                .build(),
        )
    }

    /** Posts only with the notification permission, checked here so lint sees it (Android 13+). */
    private fun post(id: Int, notification: Notification) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        NotificationManagerCompat.from(this).notify(id, notification)
    }

    // Touching the separation's notification opens the Remix page (MainActivity reads the extra); the sound
    // generator's download only brings the app back. The separation has its own request code: Android keeps one intent per code, and code 0
    // is also the playback's and the export's, which must not take its extra.
    private fun openApp(job: String) = PendingIntent.getActivity(
        this, if (job == JOB_GENERATION) 0 else 6,
        Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
            .apply { if (job != JOB_GENERATION) putExtra(EXTRA_OPEN, OPEN_REMIX) },
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    private fun notification(title: String, fraction: Float?): Notification {
        getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(CHANNEL_ID, tr("Séparation"), NotificationManager.IMPORTANCE_LOW).apply {
                description = tr("Progression de la séparation des pistes")
                setShowBadge(false)
            },
        )
        // The button names its own job: it never stops another one started later.
        val job = currentJob ?: JOB_SEPARATION
        val cancel = PendingIntent.getService(
            this, if (job == JOB_GENERATION) 5 else 2,
            Intent(this, SeparationService::class.java).setAction(ACTION_CANCEL).putExtra(EXTRA_JOB, job),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(fraction?.let { com.pocketstudio.model.i18n.percent((it * 100).roundToInt()) } ?: tr("Patiente un peu…"))
            .setProgress(100, fraction?.let { (it * 100).roundToInt() } ?: 0, fraction == null)
            .setContentIntent(openApp(job))
            .setOngoing(true)
            .setSilent(true)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .addAction(0, tr("Annuler"), cancel)

            .build()
    }

    private fun foregroundType() = when {
        Build.VERSION.SDK_INT >= 35 -> ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROCESSING
        else -> ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
    }

    /**
     * The heavy work, behind a seam so that tests run the service with a stand-in (no codec, no
     * model): decoding the song, the model, the tempo and key, the free memory.
     */
    internal interface Work {
        val available: Boolean
        fun decode(context: Context, uri: Uri, target: File, maxSeconds: Double, isCancelled: () -> Boolean): AudioDecoder.RawAudio
        /** The model's result, and its own words when it failed (for the bug log). */
        fun separate(model: File, raw: AudioDecoder.RawAudio, outDir: File, progress: Demucs.Progress): Pair<SeparationResult, String>
        fun analyse(dir: File): SongInfo
        fun availableMemory(context: Context): Long
    }

    private object RealWork : Work {
        override val available get() = Demucs.isAvailable

        override fun decode(context: Context, uri: Uri, target: File, maxSeconds: Double, isCancelled: () -> Boolean) =
            AudioDecoder.decodeToFile(context, uri, target, maxSeconds, isCancelled)

        override fun separate(model: File, raw: AudioDecoder.RawAudio, outDir: File, progress: Demucs.Progress): Pair<SeparationResult, String> {
            val result = Demucs.separateFile(model, raw.file, raw.channels, raw.sampleRate, outDir, progress)
            return result to if (result == SeparationResult.Ok) "" else Demucs.lastMessage()
        }

        // Tempo from the drums alone, key from bass + other: each is cleaner than the full mix.
        override fun analyse(dir: File): SongInfo {
            if (!NativeEngine.isNative) return SongInfo()
            val tempo = NativeEngine.analyzeTempo(File(dir, "drums.wav").absolutePath)
            val key = NativeEngine.analyzeKey(arrayOf(File(dir, "bass.wav").absolutePath, File(dir, "other.wav").absolutePath))
            val root = key[0].toInt().takeIf { it in 0..11 }
            return SongInfo(tempo[0].toDouble(), tempo[2].toDouble(), root, key[1] > 0.5f)
        }

        override fun availableMemory(context: Context): Long {
            val memory = android.app.ActivityManager.MemoryInfo()
            context.getSystemService(android.app.ActivityManager::class.java).getMemoryInfo(memory)
            return memory.availMem
        }
    }

    companion object {
        private val _waiting = MutableStateFlow(false)
        /** The song asked for waits for the job just cancelled to stop: the Remix page says so. */
        val waiting: StateFlow<Boolean> = _waiting.asStateFlow()

        /** Whole songs; 7 minutes need about 3.9 GB free (the model, then the song and its stems: see RemixMemory). */
        const val MAX_SECONDS = 7 * 60
        /** The work done (a test swaps in a stand-in). */
        @Volatile internal var work: Work = RealWork
        /** MainActivity's extra: [OPEN_REMIX] shows the Remix page. */
        const val EXTRA_OPEN = "open"
        const val OPEN_REMIX = "remix"

        /** « Morceau trop long (7:42) : 7 minutes au maximum. » */
        fun tooLong(seconds: Double): String {
            val s = seconds.roundToInt()
            return tr("Morceau trop long (%s) : %d minutes au maximum.", "%d:%02d".format(s / 60, s % 60), MAX_SECONDS / 60)
        }
        private const val CHANNEL_ID = "separation"
        private const val NOTIFICATION_ID = 3
        private const val DONE_NOTIFICATION_ID = 4
        private const val ACTION_SEPARATE = "com.pocketstudio.SEPARATE"
        private const val ACTION_DOWNLOAD_MODEL = "com.pocketstudio.DOWNLOAD_MODEL"
        private const val ACTION_DOWNLOAD_GENERATION = "com.pocketstudio.DOWNLOAD_GENERATION_MODEL"
        private const val ACTION_CANCEL = "com.pocketstudio.CANCEL_SEPARATION"
        private const val EXTRA_NAME = "name"
        const val EXTRA_JOB = "job"
        const val JOB_SEPARATION = "separation"
        const val JOB_GENERATION = "generation"

        private fun jobOf(action: String?) = when (action) {
            ACTION_DOWNLOAD_GENERATION -> JOB_GENERATION
            ACTION_SEPARATE, ACTION_DOWNLOAD_MODEL -> JOB_SEPARATION
            else -> null
        }

        /** A cancel that names another job than the running one is ignored (REV-29). */
        internal fun cancelApplies(running: String?, asked: String?) = running == null || asked == null || running == asked

        fun separate(context: Context, uri: Uri, name: String) = start(
            context,
            Intent(context, SeparationService::class.java).setAction(ACTION_SEPARATE).setData(uri)
                .putExtra(EXTRA_NAME, name).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION),
        )

        fun downloadModel(context: Context) =
            start(context, Intent(context, SeparationService::class.java).setAction(ACTION_DOWNLOAD_MODEL))

        fun downloadGenerationModel(context: Context) =
            start(context, Intent(context, SeparationService::class.java).setAction(ACTION_DOWNLOAD_GENERATION))

        /** Stops the separation (or its model download) only. */
        fun cancel(context: Context) {
            if (SeparationJob.state.value.busy) {
                start(context, Intent(context, SeparationService::class.java).setAction(ACTION_CANCEL).putExtra(EXTRA_JOB, JOB_SEPARATION))
            }
        }

        /** Stops the generation model download only. */
        fun cancelGenerationDownload(context: Context) {
            if (GenerationJob.download.value is ModelDownload.Running) {
                start(context, Intent(context, SeparationService::class.java).setAction(ACTION_CANCEL).putExtra(EXTRA_JOB, JOB_GENERATION))
            }
        }

        private fun start(context: Context, intent: Intent) = ContextCompat.startForegroundService(context, intent)
    }
}
