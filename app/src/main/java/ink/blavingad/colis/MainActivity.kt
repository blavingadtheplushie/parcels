package ink.blavingad.colis

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import ink.blavingad.colis.ui.detail.DetailScreen
import ink.blavingad.colis.ui.home.HomeScreen
import ink.blavingad.colis.ui.settings.SettingsScreen
import ink.blavingad.colis.ui.theme.ColisTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.serialization.Serializable

@Serializable object HomeRoute
@Serializable object ArchiveRoute
@Serializable object SettingsRoute
@Serializable data class DetailRoute(val id: Long)

class MainActivity : ComponentActivity() {
    private val incomingText = MutableStateFlow<String?>(null)
    private val openParcel = MutableStateFlow<Long?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
 enableEdgeToEdge()
 super.onCreate(savedInstanceState)
        if (savedInstanceState == null) handleIntent(intent)
 setContent {
            ColisTheme {
  NotificationPermission()
  ColisNavHost(incomingText, openParcel)
     }
 }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(i: Intent?) {
        when (i?.action) {
     Intent.ACTION_SEND ->
         incomingText.value = listOfNotNull(i.getStringExtra(Intent.EXTRA_SUBJECT), i.getStringExtra(Intent.EXTRA_TEXT)).joinToString("\n")
            Intent.ACTION_PROCESS_TEXT ->
         incomingText.value = i.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString()
     Intent.ACTION_VIEW -> {
  val u = i.data ?: return
  when {
      u.scheme == "colis" && u.host == "parcel" -> openParcel.value = u.lastPathSegment?.toLongOrNull()
      u.scheme == "colis" && u.host == "add" -> incomingText.value = u.getQueryParameter("n")
      else -> incomingText.value = u.toString()
         }
     }
        }
    }
}

@Composable
private fun NotificationPermission() {
    if (Build.VERSION.SDK_INT < 33) return
    val ctx = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(Unit) {
 if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
     launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
}

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ColisNavHost(incoming: MutableStateFlow<String?>, open: MutableStateFlow<Long?>) {
    val nav = rememberNavController()
    val text by incoming.collectAsStateWithLifecycle()
    val openId by open.collectAsStateWithLifecycle()

    LaunchedEffect(openId) {
        openId?.let { nav.navigate(DetailRoute(it)) { launchSingleTop = true }; open.value = null }
    }

    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()

    SharedTransitionLayout {
        NavHost(
            navController = nav, startDestination = HomeRoute,
     enterTransition = { slideInHorizontally(spatial) { it / 4 } + fadeIn(effects) },
     exitTransition = { slideOutHorizontally(spatial) { -it / 8 } + fadeOut(effects) },
     popEnterTransition = { slideInHorizontally(spatial) { -it / 8 } + fadeIn(effects) },
     popExitTransition = { slideOutHorizontally(spatial) { it / 4 } + fadeOut(effects) },
        ) {
     composable<HomeRoute> {
         HomeScreen(
      archived = false, shared = this@SharedTransitionLayout, anim = this,
      incomingText = text, onIncomingConsumed = { incoming.value = null },
      onOpen = { nav.navigate(DetailRoute(it)) },
      onOpenArchive = { nav.navigate(ArchiveRoute) },
      onOpenSettings = { nav.navigate(SettingsRoute) },
      onBack = {},
         )
     }
     composable<ArchiveRoute> {
         HomeScreen(
      archived = true, shared = this@SharedTransitionLayout, anim = this,
      incomingText = null, onIncomingConsumed = {},
      onOpen = { nav.navigate(DetailRoute(it)) },
      onOpenArchive = {}, onOpenSettings = {}, onBack = { nav.popBackStack() },
         )
            }
     composable<DetailRoute> { entry ->
         DetailScreen(entry.toRoute<DetailRoute>().id, this@SharedTransitionLayout, this, onBack = { nav.popBackStack() })
     }
     composable<SettingsRoute> { SettingsScreen(onBack = { nav.popBackStack() }) }
 }
    }
}
