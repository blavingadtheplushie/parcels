package ink.blavingad.colis.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ink.blavingad.colis.ColisApp
import ink.blavingad.colis.data.AppSettings
import ink.blavingad.colis.data.Carriers
import ink.blavingad.colis.work.RefreshWorker
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val c = (context.applicationContext as ColisApp).container
    val s by c.settings.flow.collectAsStateWithLifecycle(AppSettings())
    val scope = rememberCoroutineScope()
    val uri = LocalUriHandler.current
    val scroll = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    var ship24 by rememberSaveable(s.ship24Key) { mutableStateOf(s.ship24Key) }
    var laposte by rememberSaveable(s.laPosteKey) { mutableStateOf(s.laPosteKey) }
    var dhl by rememberSaveable(s.dhlKey) { mutableStateOf(s.dhlKey) }
    var days by remember(s.archiveDelayDays) { mutableFloatStateOf(s.archiveDelayDays.toFloat()) }
    var saved by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.nestedScroll(scroll.nestedScrollConnection),
        topBar = {
     MediumFlexibleTopAppBar(
         title = { Text("Settings") },
         navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back") } },
         scrollBehavior = scroll,
     )
        },
    ) { pad ->
        Column(
            Modifier.padding(pad).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Section("Tracking sources")
     Text("${Carriers.all.size} supported carriers. Ship24 covers them all; La Poste and DHL add more detailed direct tracking.",
  style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
     KeyField("Ship24 key (all carriers)", ship24, { ship24 = it }) { uri.openUri("https://www.ship24.com/tracking-api") }
     KeyField("La Poste Okapi key (Colissimo, Chronopost)", laposte, { laposte = it }) { uri.openUri("https://developer.laposte.fr") }
     KeyField("DHL key (DHL Express / Paket)", dhl, { dhl = it }) { uri.openUri("https://developer.dhl.com") }
     Button(
  onClick = { scope.launch { c.settings.update { it.copy(ship24Key = ship24, laPosteKey = laposte, dhlKey = dhl) }; saved = true } },
         shapes = ButtonDefaults.shapes(), modifier = Modifier.fillMaxWidth(),
     ) { Text(if (saved) "Keys saved ✔" else "Save keys") }

     Section("Auto-archive")
     val d = days.roundToInt()
     Text(if (d == 0) "Archive on delivery" else "Archive $d day${if (d > 1) "s" else ""} after delivery")
     Slider(value = days, onValueChange = { days = it }, valueRange = 0f..14f, steps = 13,
  onValueChangeFinished = { scope.launch { c.settings.update { it.copy(archiveDelayDays = days.roundToInt()) }; c.repo.autoArchive(days.roundToInt()) } })

     Section("Background checks")
            val options = listOf(30 to "30 min", 60 to "1 h", 180 to "3 h", 360 to "6 h")
     Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)) {
         options.forEachIndexed { i, (m, label) ->
      ToggleButton(
   checked = s.refreshMinutes == m,
   onCheckedChange = {
       scope.launch { c.settings.update { it.copy(refreshMinutes = m) }; RefreshWorker.schedule(context, m) }
          },
          shapes = when (i) {
       0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
       options.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
       else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
   },
   modifier = Modifier.weight(1f),
      ) { Text(label) }
         }
     }
     Row(verticalAlignment = Alignment.CenterVertically) {
  Column(Modifier.weight(1f)) {
      Text("Notifications", style = MaterialTheme.typography.titleMedium)
      Text("An alert for every new event", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
  }
         Switch(
      checked = s.notifications,
      onCheckedChange = { v -> scope.launch { c.settings.update { it.copy(notifications = v) } } },
      thumbContent = if (s.notifications) {{ Icon(Icons.Rounded.Check, null, Modifier.size(SwitchDefaults.IconSize)) }} else null,
         )
     }

     Section("Cache")
     Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
         FilledTonalButton(onClick = { RefreshWorker.runNow(context) }, shapes = ButtonDefaults.shapes()) {
      Icon(Icons.Rounded.Sync, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Check all")
         }
  OutlinedButton(onClick = { scope.launch { c.db.geoDao().clear() } }, shapes = ButtonDefaults.shapes()) {
      Text("Clear location cache")
         }
     }
            Text("Map data © OpenStreetMap, tiles by OpenFreeMap.", style = MaterialTheme.typography.labelSmall,
         color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun Section(title: String) =
    Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 8.dp))

@Composable
private fun KeyField(label: String, value: String, onChange: (String) -> Unit, onHelp: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    OutlinedTextField(
 value = value, onValueChange = onChange, label = { Text(label) }, singleLine = true,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        modifier = Modifier.fillMaxWidth(),
        trailingIcon = {
     Row {
         IconButton(onClick = { visible = !visible }) { Icon(if (visible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, "Show") }
  IconButton(onClick = onHelp) { Icon(Icons.Rounded.HelpOutline, "Get a key") }
     }
 },
    )
}
