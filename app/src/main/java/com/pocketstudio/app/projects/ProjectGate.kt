package com.pocketstudio.app.projects

import android.app.Application
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.HasDefaultViewModelProviderFactory
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.OpenedProject
import com.pocketstudio.app.rhythm.ProjectOpening
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.Neon
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Reads the project to open off the main thread ([ProjectOpening.prepare]) before the screens are
 * made on it. Lives with them (the activity's ViewModels, cleared when another project opens), so
 * a turn of the phone does not read it again.
 */
class ProjectOpeningViewModel(app: Application) : AndroidViewModel(app) {
    private val _ready = MutableStateFlow(false)
    val ready: StateFlow<Boolean> = _ready.asStateFlow()
    private var opened: OpenedProject? = null

    init {
        // Off the main thread from start to end (CI 242, ForegroundSoundTest: the read done, its way back to the main
        // dispatcher was never run after an earlier activity of the same process, and « Ouverture du projet… » stayed;
        // on a phone, a busy main thread delayed it the same way). [ready] is a StateFlow: set from any thread.
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            // The steps of an opening in the app's log (bug reports; the CI emulator once stalled here).
            val started = android.os.SystemClock.elapsedRealtime()
            AppLog.add("Ouverture du projet : début")
            opened = try {
                ProjectOpening.prepare(app).also {
                    AppLog.add("Ouverture du projet : lu en ${android.os.SystemClock.elapsedRealtime() - started} ms")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // The screens then read it themselves (as before), rather than never open.
                AppLog.add("Ouverture en arrière-plan impossible : ${e.message}")
                null
            }
            _ready.value = true
        }
    }

    override fun onCleared() {
        ProjectOpening.forget(opened)
    }
}

/** The screens once the project is read ([ProjectOpeningViewModel]); « Ouverture… » until then. */
@Composable
fun ProjectGate(content: @Composable () -> Unit) {
    val opening: ProjectOpeningViewModel = viewModel()
    val ready by opening.ready.collectAsStateWithLifecycle()
    BackWhileOpening(ready)  // before the screens: what they do of Back comes first
    if (ready) content() else OpeningScreen()
}

/**
 * REP-ETAGE-1B: a song just made or chosen rebuilds the screens, and none of them is there to take Back while it is read:
 * Android then closed the app (« Retour » from a new song, meant for the home screen). Back is held meanwhile, and given
 * once to the screens as soon as one of them takes it. The app just started, nothing of it seen yet: Back leaves it.
 */
@Composable
private fun BackWhileOpening(ready: Boolean) {
    val dispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher ?: return
    var screensSeen by rememberSaveable { mutableStateOf(false) }  // kept through the rebuild another song brings
    val hold = remember {
        object : OnBackPressedCallback(enabled = screensSeen) {
            var asked = false
            override fun handleOnBackPressed() { asked = true }
        }
    }
    DisposableEffect(dispatcher) {
        dispatcher.addCallback(hold)
        onDispose { hold.remove() }
    }
    LaunchedEffect(ready) {
        if (!ready) return@LaunchedEffect
        screensSeen = true
        if (!hold.isEnabled) return@LaunchedEffect
        // The studio's own Back is set a few frames after its first one (its window's focus, what is open over it).
        repeat(BACK_FRAMES) {
            withFrameNanos { }
            hold.isEnabled = false
            if (dispatcher.hasEnabledCallbacks()) {
                if (hold.asked) dispatcher.onBackPressed()
                return@LaunchedEffect
            }
            hold.isEnabled = true
        }
        // A window over the screens has its own Back (the assistant, a sheet): the one held is dropped, the app stays.
        hold.isEnabled = false
    }
}

private const val BACK_FRAMES = 60

@Composable
private fun OpeningScreen() {
    Box(Modifier.fillMaxSize().background(Neon.Background).testTag("project_opening"), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            CircularProgressIndicator(Modifier.size(36.dp), color = Neon.Cyan)
            Text(tr("Ouverture du projet…"), style = MaterialTheme.typography.bodyLarge, color = Neon.TextSecondary)
        }
    }
}

/**
 * The app's own ViewModels, kept when another project opens (audit 16: the activity's were all
 * cleared then, which checked for an update on GitHub again and cut the MIDI keyboard off): held
 * by the application, cleared when the activity really ends (not when it is rebuilt).
 */
class AppViewModels : ViewModelStoreOwner {
    override val viewModelStore = ViewModelStore()

    companion object {
        private val stores = java.util.WeakHashMap<android.content.Context, AppViewModels>()

        fun of(app: android.content.Context): AppViewModels = synchronized(stores) { stores.getOrPut(app.applicationContext) { AppViewModels() } }
    }
}

/**
 * A ViewModel of the app itself (not of the open project): see [AppViewModels]. Made with the
 * activity's own factory.
 */
@Composable
inline fun <reified T : ViewModel> appViewModel(): T {
    val activityOwner = checkNotNull(LocalViewModelStoreOwner.current) { "no ViewModelStoreOwner" }
    val context = LocalContext.current
    val owner = remember(context) { AppViewModels.of(context) }
    KeepAppViewModels(owner)
    return viewModel(
        viewModelStoreOwner = owner,
        factory = (activityOwner as? HasDefaultViewModelProviderFactory)?.defaultViewModelProviderFactory,
        extras = (activityOwner as? HasDefaultViewModelProviderFactory)?.defaultViewModelCreationExtras
            ?: androidx.lifecycle.viewmodel.CreationExtras.Empty,
    )
}

/** The app's ViewModels cleared when the activity ends for good (back out, finished), not when rebuilt. */
@PublishedApi
@Composable
internal fun KeepAppViewModels(owner: AppViewModels) {
    val activity = LocalContext.current.findComponentActivity() ?: return
    DisposableEffect(activity, owner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_DESTROY && !activity.isChangingConfigurations) owner.viewModelStore.clear()
        }
        activity.lifecycle.addObserver(observer)
        onDispose { activity.lifecycle.removeObserver(observer) }
    }
}

private tailrec fun android.content.Context.findComponentActivity(): androidx.activity.ComponentActivity? = when (this) {
    is androidx.activity.ComponentActivity -> this
    is android.content.ContextWrapper -> baseContext.findComponentActivity()
    else -> null
}
