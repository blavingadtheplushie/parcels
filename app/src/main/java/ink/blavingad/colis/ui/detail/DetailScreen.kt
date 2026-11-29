package ink.blavingad.colis.ui.detail

import android.content.ClipData
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.*
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import ink.blavingad.colis.ColisApp
import ink.blavingad.colis.data.*
import ink.blavingad.colis.tracking.TrackingRepository
import ink.blavingad.colis.ui.components.*
import ink.blavingad.colis.ui.map.MapPoint
import ink.blavingad.colis.ui.components.CarrierPickerSheet
import ink.blavingad.colis.ui.components.StepCard
import ink.blavingad.colis.ui.map.ParcelMap
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DetailViewModel(private val repo: TrackingRepository, val id: Long) : ViewModel() {
    val parcel = repo.observeParcel(id).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val events = repo.observeEvents(id).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    var refreshing by mutableStateOf(false); private set

    init { refresh(force = false) } // respecte le cache de 10 min

    fun refresh(force: Boolean = true) = viewModelScope.launch {
 refreshing = true
        runCatching { repo.refresh(id, force) }
        refreshing = false
    }
    fun setArchived(b: Boolean) = viewModelScope.launch { repo.setArchived(id, b) }
    fun delete() = viewModelScope.launch { repo.delete(id) }
    fun rename(l: String) = viewModelScope.launch { repo.rename(id, l) }
    fun setCarrier(c: String) = viewModelScope.launch { repo.setCarrier(id, c) }
    fun setNotifications(b: Boolean) = viewModelScope.launch { repo.setNotifications(id, b) }
    fun updatePickup(code: String?, point: String?, deadline: Long?, barcode: String?, format: String?) =
        viewModelScope.launch { repo.updatePickup(id, code, point, deadline, barcode, format) }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalSharedTransitionApi::class, ExperimentalComposeUiApi::class)
@Composable
fun DetailScreen(id: Long, shared: SharedTransitionScope, anim: AnimatedVisibilityScope, onBack: () -> Unit) {
    val context = LocalContext.current
    val app = context.applicationContext as ColisApp
    val vm: DetailViewModel = viewModel(key = "detail-$id") { DetailViewModel(app.container.repo, id) }
    val parcel by vm.parcel.collectAsStateWithLifecycle()
    val events by vm.events.collectAsStateWithLifecycle()
    val clipboard = LocalClipboard.current
    val uri = LocalUriHandler.current
    val scope = rememberCoroutineScope()

    var menu by remember { mutableStateOf(false) }
    var fullMap by remember { mutableStateOf(false) }
    var editPickup by remember { mutableStateOf(false) }
    var rename by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var carrierPicker by remember { mutableStateOf(false) }
    var selectedPoint by remember { mutableStateOf<MapPoint?>(null) }

    val p = parcel ?: run {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { LoadingIndicator() }
        return
    }
    val carrier = Carriers.byId(p.carrierId) ?: Carriers.auto
    val points = remember(events) {
 events.filter { it.lat != null && it.lon != null }.sortedBy { it.timestamp }
            .map { MapPoint(it.lat!!, it.lon!!, it.location.orEmpty(), it.description, it.location.orEmpty(), it.timestamp, it.status) }
     .fold(mutableListOf<MapPoint>()) { acc, m ->
  if (acc.lastOrNull()?.let { it.lat == m.lat && it.lon == m.lon } != true) acc += m; acc
     }
    }
    fun copy(text: String) = scope.launch { clipboard.setClipEntry(ClipEntry(ClipData.newPlainText("colis", text))) }

    Scaffold(
 topBar = {
     TopAppBar(
         title = { Text(p.label ?: carrier.name, maxLines = 1) },
  navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back") } },
  actions = {
      IconButton(onClick = {
          val text = "${carrier.name} tracking: ${p.trackingNumber}\n${carrier.urlFor(p.trackingNumber)}"
   context.startActivity(Intent.createChooser(
       Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text), "Share tracking"))
      }) { Icon(Icons.Rounded.Share, "Share") }
      Box {
          IconButton(onClick = { menu = true }) { Icon(Icons.Rounded.MoreVert, "More") }
          DropdownMenu(menu, onDismissRequest = { menu = false }) {
       DropdownMenuItem(text = { Text("Rename") }, leadingIcon = { Icon(Icons.Rounded.Edit, null) },
           onClick = { menu = false; rename = true })
       DropdownMenuItem(text = { Text("Change carrier") }, leadingIcon = { Icon(Icons.Rounded.LocalShipping, null) },
           onClick = { menu = false; carrierPicker = true })
       DropdownMenuItem(text = { Text(if (p.notificationsEnabled) "Mute notifications" else "Enable notifications") },
    leadingIcon = { Icon(if (p.notificationsEnabled) Icons.Rounded.NotificationsOff else Icons.Rounded.NotificationsActive, null) },
    onClick = { menu = false; vm.setNotifications(!p.notificationsEnabled) })
       DropdownMenuItem(text = { Text(if (p.archived) "Unarchive" else "Archive") },
           leadingIcon = { Icon(if (p.archived) Icons.Rounded.Unarchive else Icons.Rounded.Archive, null) },
    onClick = { menu = false; vm.setArchived(!p.archived); if (!p.archived) onBack() })
       DropdownMenuItem(text = { Text("Delete") }, leadingIcon = { Icon(Icons.Rounded.Delete, null) },
           onClick = { menu = false; confirmDelete = true })
   }
      }
         },
     )
        },
    ) { pad ->
        val ptr = rememberPullToRefreshState()
        // PullToRefreshBox se déclenche sur n'importe quel overscroll : un scroll qui
        // atteint le sommet de la liste déclencherait un refresh. On bloque sauf si le
        // geste commence déjà en haut (fix du sample JetNews de Google).
        val guard = remember {
            object : NestedScrollConnection {
                var scrolledInGesture = false
                override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                    if (source != NestedScrollSource.UserInput) return Offset.Zero
                    if (consumed.y > 0f) scrolledInGesture = true
                    return if (scrolledInGesture && available.y > 0f) available else Offset.Zero
                }
                override suspend fun onPreFling(available: Velocity): Velocity {
                    scrolledInGesture = false
                    return Velocity.Zero
                }
            }
        }
        PullToRefreshBox(
            isRefreshing = vm.refreshing,
            onRefresh = { vm.refresh() },
            state = ptr,
            indicator = {
                PullToRefreshDefaults.LoadingIndicator(state = ptr, isRefreshing = vm.refreshing,
                    modifier = Modifier.align(Alignment.TopCenter).zIndex(1f).graphicsLayer { translationY = pad.calculateTopPadding().toPx() })
            },
            modifier = Modifier.fillMaxSize(),
        ) {
        val motion = MaterialTheme.motionScheme
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = pad.calculateTopPadding() + 8.dp, bottom = pad.calculateBottomPadding() + 32.dp),
     verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize().nestedScroll(guard),
        ) {
     item(key = "header") {
         with(shared) {
      Card(
   shape = MaterialTheme.shapes.extraLarge,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
   modifier = Modifier.fillMaxWidth().sharedBounds(rememberSharedContentState("card-${p.id}"), anim),
      ) {
          Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
       Row(verticalAlignment = Alignment.CenterVertically) {
    StatusShapeIcon(p.status, Modifier.sharedElement(rememberSharedContentState("status-${p.id}"), anim), size = 72.dp)
    Spacer(Modifier.width(16.dp))
    Column(Modifier.weight(1f)) {
        Text(p.status.label, style = MaterialTheme.typography.headlineSmall)
        Text(carrier.name, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
       }
StatusProgress(p.status)
       when {
    p.deliveredAt != null -> Text("Delivered on ${Fmt.date(p.deliveredAt)}", style = MaterialTheme.typography.bodyLarge)
    p.etaAt != null -> Text("Estimated delivery: ${Fmt.date(p.etaAt)}", style = MaterialTheme.typography.bodyLarge)
}
       Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    AssistChip(onClick = { copy(p.trackingNumber) }, label = { Text(p.trackingNumber) },
        leadingIcon = { Icon(Icons.Rounded.ContentCopy, null, Modifier.size(18.dp)) })
           FilledTonalButton(onClick = { uri.openUri(carrier.urlFor(p.trackingNumber)) }, shapes = ButtonDefaults.shapes()) {
        Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Website")
           }
       }
       p.lastCheckedAt?.let {
           Text("Checked ${Fmt.dateTime(it)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
       }
   }
      }
  }
     }

     if (points.isNotEmpty()) item(key = "map") {
  Card(shape = MaterialTheme.shapes.extraLarge, modifier = Modifier.fillMaxWidth().height(240.dp)) {
      Box(Modifier.fillMaxSize().clip(MaterialTheme.shapes.extraLarge)) {
          ParcelMap(points, interactive = false, modifier = Modifier.matchParentSize())
          Box(Modifier.matchParentSize().clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { fullMap = true })
      }
         }
            }

     if (p.pickupCode != null || p.pickupBarcode != null || p.status == ParcelStatus.AVAILABLE_FOR_PICKUP || carrier.hasLockers) {
         item(key = "pickup") { PickupCard(p, onEdit = { editPickup = true }, onCopy = ::copy) }
     }

            p.lastError?.let { err ->
  item(key = "error") {
      Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer), shape = MaterialTheme.shapes.large) {
   Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
       Icon(Icons.Rounded.CloudOff, null); Spacer(Modifier.width(12.dp)); Text(err, style = MaterialTheme.typography.bodyMedium)
          }
      }
         }
     }

     item(key = "title") { Text("History", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 8.dp)) }
     if (events.isEmpty()) item(key = "noevents") {
         Text("No events yet. Carriers sometimes take a few hours to publish tracking.",
      color = MaterialTheme.colorScheme.onSurfaceVariant)
     }
     itemsIndexed(events, key = { _, e -> e.hash }) { i, e ->
         TimelineRow(e, first = i == 0, last = i == events.lastIndex,
      modifier = Modifier.animateItem(fadeInSpec = motion.defaultEffectsSpec(), placementSpec = motion.defaultSpatialSpec()))
     }
 }
        }
    }

    if (fullMap) FullMapDialog(points) { fullMap = false }
    if (carrierPicker) CarrierPickerSheet(current = p.carrierId, onPick = { vm.setCarrier(it); carrierPicker = false }, onDismiss = { carrierPicker = false })
    if (editPickup) PickupEditor(p, onDismiss = { editPickup = false }) { code, point, deadline, barcode, format ->
 vm.updatePickup(code, point, deadline, barcode, format); editPickup = false
    }
    if (rename) {
 var text by remember { mutableStateOf(p.label.orEmpty()) }
        AlertDialog(onDismissRequest = { rename = false },
            title = { Text("Rename") },
     text = { OutlinedTextField(text, { text = it }, singleLine = true) },
     confirmButton = { TextButton(onClick = { vm.rename(text); rename = false }) { Text("OK") } },
     dismissButton = { TextButton(onClick = { rename = false }) { Text("Cancel") } })
    }
    if (confirmDelete) {
        AlertDialog(onDismissRequest = { confirmDelete = false },
            icon = { Icon(Icons.Rounded.Delete, null) },
     title = { Text("Delete this parcel?") },
     text = { Text("Its history and pickup code will be erased.") },
     confirmButton = { TextButton(onClick = { vm.delete(); confirmDelete = false; onBack() }) { Text("Delete") } },
     dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } })
    }
}

private val CircleShapeLarge = RoundedCornerShape(50)

@Composable
private fun TimelineRow(e: EventEntity, first: Boolean, last: Boolean, modifier: Modifier = Modifier) {
    val line = MaterialTheme.colorScheme.outlineVariant
    val dot = MaterialTheme.colorScheme.secondary
    Row(modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        Box(
            Modifier.width(44.dp).fillMaxHeight().drawBehind {
         val x = size.width / 2
  val startY = if (first) 22.dp.toPx() else 0f
  val endY = if (last) 14.dp.toPx() else size.height
         if (endY > startY) drawLine(line, Offset(x, startY), Offset(x, endY), strokeWidth = 2.dp.toPx())
     },
            contentAlignment = Alignment.TopCenter,
        ) {
     if (first) StatusShapeIcon(e.status, size = 36.dp)
     else Box(Modifier.padding(top = 8.dp).size(12.dp).clip(RoundedCornerShape(50)).background(dot))
        }
 Column(Modifier.weight(1f).padding(start = 8.dp, bottom = 20.dp)) {
     Text(e.description,
         style = if (first) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
  color = if (first) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant)
     Text(listOfNotNull(e.location, Fmt.dateTime(e.timestamp)).joinToString(" · "),
  style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
 }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PickupCard(p: ParcelEntity, onEdit: () -> Unit, onCopy: (String) -> Unit) {
    var fullscreen by remember { mutableStateOf(false) }
    val source = remember { MutableInteractionSource() }
    Card(
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
     Row(verticalAlignment = Alignment.CenterVertically) {
  Icon(Icons.Rounded.Storefront, null)
  Spacer(Modifier.width(10.dp))
         Text("Pickup", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
         IconButton(onClick = onEdit) { Icon(Icons.Rounded.Edit, "Edit pickup") }
     }
     p.pickupPointName?.let { Text(it, style = MaterialTheme.typography.bodyLarge) }
     p.pickupDeadline?.let { d ->
         val soon = d - System.currentTimeMillis() < 2 * 86_400_000L
         Text("Pick up before ${Fmt.date(d)}", style = MaterialTheme.typography.bodyMedium,
      color = if (soon) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSecondaryContainer)
            }
     p.pickupCode?.let { code ->
         Text("Code", style = MaterialTheme.typography.labelMedium)
         Text(code, style = MaterialTheme.typography.displaySmall.copy(fontFamily = FontFamily.Monospace, letterSpacing = 6.sp),
      modifier = Modifier.clickable { onCopy(code) })
     }
     p.pickupBarcode?.let { content ->
         val bmp = remember(content, p.pickupBarcodeFormat) { renderBarcode(content, p.pickupBarcodeFormat) }
         if (bmp != null) {
      Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
          Image(bmp, "Code to show", filterQuality = FilterQuality.None,
       modifier = Modifier
    .pressBounce(source)
    .clip(RoundedCornerShape(28.dp)).background(Color.White)
           .clickable(source, indication = null) { fullscreen = true }
    .padding(16.dp)
    .fillMaxWidth(if (isLinear(p.pickupBarcodeFormat)) 0.95f else 0.6f)
    .aspectRatio(if (isLinear(p.pickupBarcodeFormat)) 3f else 1f))
      }
      Text("Tap the code to view it fullscreen", style = MaterialTheme.typography.labelSmall,
          modifier = Modifier.align(Alignment.CenterHorizontally))
         }
     }
     if (p.pickupCode == null && p.pickupBarcode == null) {
  Text("Add the code or QR you received by SMS or email to have it handy at the pickup point or locker.",
      style = MaterialTheme.typography.bodyMedium)
     }
        }
    }
    if (fullscreen && p.pickupBarcode != null) FullscreenCode(p) { fullscreen = false }
}

/** Plein écran avec luminosité au maximum pour les lecteurs des consignes. */
@Composable
private fun FullscreenCode(p: ParcelEntity, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        val window = (LocalView.current.parent as? DialogWindowProvider)?.window
 DisposableEffect(window) {
            val attrs = window?.attributes
     val old = attrs?.screenBrightness
            window?.attributes = attrs?.apply { screenBrightness = 1f }
     onDispose { window?.attributes = window?.attributes?.apply { screenBrightness = old ?: -1f } }
 }
        val bmp = remember(p.pickupBarcode) { renderBarcode(p.pickupBarcode!!, p.pickupBarcodeFormat, 1024) }
        Column(
     Modifier.fillMaxSize().background(Color.White).clickable(onClick = onDismiss).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
        ) {
     bmp?.let { Image(it, null, filterQuality = FilterQuality.None,
         modifier = Modifier.fillMaxWidth().aspectRatio(if (isLinear(p.pickupBarcodeFormat)) 3f else 1f)) }
     p.pickupCode?.let { Spacer(Modifier.height(24.dp)); Text(it, color = Color.Black, fontSize = 44.sp, fontFamily = FontFamily.Monospace) }
            p.pickupPointName?.let { Text(it, color = Color.DarkGray) }
        }
    }
}

@Composable
private fun PickupEditor(
    p: ParcelEntity, onDismiss: () -> Unit,
    onSave: (code: String?, point: String?, deadline: Long?, barcode: String?, format: String?) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var code by remember { mutableStateOf(p.pickupCode.orEmpty()) }
    var point by remember { mutableStateOf(p.pickupPointName.orEmpty()) }
    var deadline by remember { mutableStateOf(p.pickupDeadline?.let(Fmt::short).orEmpty()) }
    var barcode by remember { mutableStateOf(p.pickupBarcode.orEmpty()) }
    var format by remember { mutableStateOf(p.pickupBarcodeFormat ?: "QR_CODE") }
    var info by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
     val r = decodeFromImage(context, uri)
     if (r != null) { barcode = r.first; format = r.second; info = "Code imported ✔" } else info = "No code found in the image"
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pickup code") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
         OutlinedTextField(code, { code = it.uppercase() }, label = { Text("Code (PIN / unlock)") }, singleLine = true)
         OutlinedTextField(point, { point = it }, label = { Text("Pickup point / locker") }, singleLine = true)
  OutlinedTextField(deadline, { deadline = it }, label = { Text("Pick up before (dd/mm/yyyy)") }, singleLine = true)
         OutlinedTextField(barcode, { barcode = it }, label = { Text("QR / barcode content") }, minLines = 1, maxLines = 3)
         Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      FilledTonalButton(onClick = { scanBarcode(context) { v, f -> barcode = v; format = f; info = "Code scanned ✔" } }) {
   Icon(Icons.Rounded.QrCodeScanner, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Scan")
      }
      FilledTonalButton(onClick = {
   picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
      }) {
   Icon(Icons.Rounded.Image, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Photo")
      }
         }
         info?.let { Text(it, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary) }
     }
        },
        confirmButton = {
     TextButton(onClick = { onSave(code, point, Fmt.parseShort(deadline), barcode, format) }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun FullMapDialog(points: List<MapPoint>, onDismiss: () -> Unit) {
    var selected by remember { mutableStateOf<Int?>(null) }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize()) {
     ParcelMap(
                points,
                interactive = true,
                onPointClick = { p -> selected = p?.let { points.indexOf(it) } },
                focusIndex = selected,
                modifier = Modifier.fillMaxSize(),
     )
     SmallFloatingActionButton(onClick = onDismiss, modifier = Modifier.align(Alignment.TopStart).statusBarsPadding().padding(16.dp)) {
         Icon(Icons.Rounded.Close, "Close")
     }
     selected?.let { i ->
         StepCard(
             index = i,
             points = points,
             onSelect = { selected = it },
             onDismiss = { selected = null },
             modifier = Modifier.align(Alignment.BottomCenter),
         )
     }
        }
    }
}
