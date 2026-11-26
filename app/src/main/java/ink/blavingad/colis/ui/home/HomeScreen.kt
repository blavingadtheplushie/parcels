package ink.blavingad.colis.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.material3.ToggleFloatingActionButtonDefaults.animateIcon
import androidx.compose.material3.pulltorefresh.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import ink.blavingad.colis.ColisApp
import ink.blavingad.colis.data.*
import ink.blavingad.colis.tracking.TrackingRepository
import ink.blavingad.colis.ui.add.AddParcelSheet
import ink.blavingad.colis.ui.components.*
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(private val repo: TrackingRepository, archived: Boolean) : ViewModel() {
    val parcels = repo.observeParcels(archived).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    var refreshing by mutableStateOf(false); private set

    fun refresh() = viewModelScope.launch {
        refreshing = true
        runCatching { repo.refreshAll(force = true) }
        refreshing = false
    }
    fun setArchived(id: Long, b: Boolean) = viewModelScope.launch { repo.setArchived(id, b) }
    suspend fun add(n: String, c: String, label: String?, pc: String?, code: String?) = repo.add(n, c, label, pc, code)
}

private enum class Filter(val label: String, val test: (ParcelEntity) -> Boolean) {
    ALL("All", { true }),
    MOVING("Moving", { it.status in setOf(ParcelStatus.UNKNOWN, ParcelStatus.INFO_RECEIVED, ParcelStatus.IN_TRANSIT, ParcelStatus.OUT_FOR_DELIVERY) }),
    PICKUP("Pickup", { it.status == ParcelStatus.AVAILABLE_FOR_PICKUP }),
    ISSUES("Issues", { it.status == ParcelStatus.EXCEPTION || it.lastError != null }),
    DELIVERED("Delivered", { it.status == ParcelStatus.DELIVERED }),
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalSharedTransitionApi::class, ExperimentalComposeUiApi::class)
@Composable
fun HomeScreen(
    archived: Boolean,
    shared: SharedTransitionScope,
    anim: AnimatedVisibilityScope,
    incomingText: String?,
    onIncomingConsumed: () -> Unit,
    onOpen: (Long) -> Unit,
    onOpenArchive: () -> Unit,
    onOpenSettings: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val app = context.applicationContext as ColisApp
    val vm: HomeViewModel = viewModel(key = "home-$archived") { HomeViewModel(app.container.repo, archived) }
    val parcels by vm.parcels.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val clipboard = LocalClipboard.current
    var filter by rememberSaveable { mutableStateOf(Filter.ALL) }
    var showSheet by rememberSaveable { mutableStateOf(false) }
    var prefill by rememberSaveable { mutableStateOf<String?>(null) }

    // Lien ou texte partagé vers l'app → ouverture du formulaire pré-rempli
    LaunchedEffect(incomingText) {
        if (!incomingText.isNullOrBlank()) { prefill = incomingText; showSheet = true; onIncomingConsumed() }
    }

    val scroll = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val ptr = rememberPullToRefreshState()
    val list = parcels

    Scaffold(
        modifier = Modifier.nestedScroll(scroll.nestedScrollConnection),
        topBar = {
            LargeFlexibleTopAppBar(
         title = {
      if (archived) Text("Archives")
      else Text("Colis", style = MaterialTheme.typography.displaySmall.copy(
   fontWeight = FontWeight.Black,
   brush = Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary)),
      ))
         },
         subtitle = {
      Text(when {
   list == null -> "…"
   archived -> "${list.size} parcels"
   list.isEmpty() -> "No parcels yet — tap + to add one"
   else -> homeSummary(list)
      })
         },
  navigationIcon = {
      if (archived) IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back") }
  },
         actions = {
      if (!archived) {
          IconButton(onClick = onOpenArchive) { Icon(Icons.Rounded.Inventory, "Archives") }
   IconButton(onClick = onOpenSettings) { Icon(Icons.Rounded.Settings, "Settings") }
      }
         },
         scrollBehavior = scroll,
     )
        },
        floatingActionButton = {
            if (!archived) AddFabMenu(
  onType = { prefill = null; showSheet = true },
  onScan = { scanBarcode(context) { v, _ -> prefill = v; showSheet = true } },
         onPaste = {
      scope.launch {
   val t = clipboard.getClipEntry()?.clipData?.getItemAt(0)?.text?.toString()
   if (t.isNullOrBlank()) snackbar.showSnackbar("Clipboard is empty")
   else { prefill = t; showSheet = true }
      }
  },
     )
 },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
 PullToRefreshBox(
     isRefreshing = vm.refreshing,
     onRefresh = { vm.refresh() },
            state = ptr,
     indicator = {
  PullToRefreshDefaults.LoadingIndicator(state = ptr, isRefreshing = vm.refreshing, modifier = Modifier.align(Alignment.TopCenter))
     },
     modifier = Modifier.padding(padding).fillMaxSize(),
        ) {
            when {
  list == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { LoadingIndicator() }
         list.isEmpty() -> EmptyState(archived)
         else -> {
      val visible = list.filter(filter.test)
      val motion = MaterialTheme.motionScheme
      LazyColumn(
          contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 128.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.fillMaxSize(),
      ) {
          if (!archived) item(key = "stats") {
       val moving = list.count { it.status in setOf(ParcelStatus.UNKNOWN, ParcelStatus.INFO_RECEIVED, ParcelStatus.IN_TRANSIT, ParcelStatus.OUT_FOR_DELIVERY) }
       val pickup = list.count { it.status == ParcelStatus.AVAILABLE_FOR_PICKUP }
       val delivered = list.count { it.status == ParcelStatus.DELIVERED }
       Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    if (moving > 0) StatPill(Icons.Rounded.LocalShipping, "$moving", "in transit", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
    if (pickup > 0) StatPill(Icons.Rounded.Key, "$pickup", "to pick up", MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer)
    if (delivered > 0) StatPill(Icons.Rounded.TaskAlt, "$delivered", "delivered", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
       }
   }
          if (!archived) item(key = "filters") {
       Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    Filter.entries.forEach { f ->
        FilterChip(
     selected = filter == f, onClick = { filter = f },
     label = { Text(f.label) },
            leadingIcon = if (filter == f) {{ Icon(Icons.Rounded.Check, null, Modifier.size(18.dp)) }} else null,
        )
           }
       }
   }
          items(visible, key = { it.id }) { p ->
       SwipeArchive(
    archived = archived,
    onSwiped = {
 vm.setArchived(p.id, !archived)
 scope.launch {
     val r = snackbar.showSnackbar(
         if (archived) "Parcel restored" else "Parcel archived",
         actionLabel = "Undo", duration = SnackbarDuration.Short
     )
     if (r == SnackbarResult.ActionPerformed) vm.setArchived(p.id, archived)
        }
           },
           modifier = Modifier.animateItem(
        fadeInSpec = motion.defaultEffectsSpec(),
 placementSpec = motion.defaultSpatialSpec(),
        fadeOutSpec = motion.defaultEffectsSpec(),
           ),
       ) { ParcelCard(p, shared, anim) { onOpen(p.id) } }
   }
      }
  }
     }
        }
    }

    if (showSheet) {
        AddParcelSheet(
     prefill = prefill,
     onDismiss = { showSheet = false },
     onAdd = { n, c, label, pc, code ->
         val id = vm.add(n, c, label, pc, code)
         showSheet = false
         onOpen(id)
     },
 )
    }
}

private fun homeSummary(l: List<ParcelEntity>): String {
    val moving = l.count { it.status in setOf(ParcelStatus.UNKNOWN, ParcelStatus.INFO_RECEIVED, ParcelStatus.IN_TRANSIT, ParcelStatus.OUT_FOR_DELIVERY) }
    val pickup = l.count { it.status == ParcelStatus.AVAILABLE_FOR_PICKUP }
    val delivered = l.count { it.status == ParcelStatus.DELIVERED }
    return listOfNotNull(
        "$moving in transit".takeIf { moving > 0 },
        "$pickup ready for pickup".takeIf { pickup > 0 },
        "$delivered delivered".takeIf { delivered > 0 },
    ).joinToString(" · ").ifEmpty { "Nothing in transit" }
}

@Composable
private fun StatPill(icon: ImageVector, value: String, label: String, container: Color, content: Color) {
    Surface(shape = MaterialTheme.shapes.large, color = container) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(icon, null, Modifier.size(18.dp), tint = content)
            Text("$value $label", style = MaterialTheme.typography.labelLarge, color = content)
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AddFabMenu(onType: () -> Unit, onScan: () -> Unit, onPaste: () -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    BackHandler(expanded) { expanded = false }
    FloatingActionButtonMenu(
        expanded = expanded,
        button = {
     ToggleFloatingActionButton(checked = expanded, onCheckedChange = { expanded = it }) {
         val icon by remember { derivedStateOf { if (checkedProgress > 0.5f) Icons.Rounded.Close else Icons.Rounded.Add } }
         Icon(icon, contentDescription = "Add parcel", modifier = Modifier.animateIcon({ checkedProgress }))
            }
        },
    ) {
        FloatingActionButtonMenuItem(onClick = { expanded = false; onScan() },
     icon = { Icon(Icons.Rounded.QrCodeScanner, null) }, text = { Text("Scan label") })
 FloatingActionButtonMenuItem(onClick = { expanded = false; onPaste() },
     icon = { Icon(Icons.Rounded.ContentPaste, null) }, text = { Text("Paste link") })
 FloatingActionButtonMenuItem(onClick = { expanded = false; onType() },
     icon = { Icon(Icons.Rounded.Keyboard, null) }, text = { Text("Enter number") })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeArchive(archived: Boolean, onSwiped: () -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val state = rememberSwipeToDismissBoxState()
    LaunchedEffect(state.currentValue) {
        if (state.currentValue != SwipeToDismissBoxValue.Settled) onSwiped()
    }
    SwipeToDismissBox(
        state = state,
        modifier = modifier,
        backgroundContent = {
     val active = state.dismissDirection != SwipeToDismissBoxValue.Settled
     val bg by animateColorAsState(
  if (active) MaterialTheme.colorScheme.tertiaryContainer else Color.Transparent,
  MaterialTheme.motionScheme.defaultEffectsSpec(), label = "bg"
     )
     Box(
         Modifier.fillMaxSize().clip(MaterialTheme.shapes.extraLarge).background(bg).padding(horizontal = 28.dp),
         contentAlignment = if (state.dismissDirection == SwipeToDismissBoxValue.StartToEnd) Alignment.CenterStart else Alignment.CenterEnd,
     ) {
         Icon(if (archived) Icons.Rounded.Unarchive else Icons.Rounded.Archive, null,
      tint = MaterialTheme.colorScheme.onTertiaryContainer)
     }
        },
    ) { content() }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun ParcelCard(p: ParcelEntity, shared: SharedTransitionScope, anim: AnimatedVisibilityScope, onClick: () -> Unit) {
    val carrier = Carriers.byId(p.carrierId)
    val source = remember { MutableInteractionSource() }
    with(shared) {
        Card(
     onClick = onClick,
            interactionSource = source,
     shape = MaterialTheme.shapes.extraLarge,
     colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
     modifier = Modifier
         .fillMaxWidth()
  .pressBounce(source)
         .sharedBounds(rememberSharedContentState("card-${p.id}"), anim),
        ) {
     Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
         StatusShapeIcon(p.status, Modifier.sharedElement(rememberSharedContentState("status-${p.id}"), anim), size = 52.dp)
  Spacer(Modifier.width(16.dp))
         Column(Modifier.weight(1f)) {
      Text(p.label ?: p.trackingNumber, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
      Text("${carrier?.name ?: "Carrier"} · ${p.status.label}",
   style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
      p.lastEventSummary?.let {
          Text(it, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis,
       color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      Spacer(Modifier.height(10.dp))
      StatusProgress(p.status)
  }
  if (p.pickupCode != null || p.pickupBarcode != null) {
      Spacer(Modifier.width(12.dp))
      Icon(Icons.Rounded.Key, "Pickup code available", tint = MaterialTheme.colorScheme.primary)
         }
     }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun EmptyState(archived: Boolean) {
    val rot by rememberInfiniteTransition(label = "e").animateFloat(
        0f, 360f, infiniteRepeatable(tween(14_000, easing = LinearEasing)), label = "rot"
    )
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
    ) {
        Box(contentAlignment = Alignment.Center) {
     Box(Modifier.size(168.dp).graphicsLayer { rotationZ = rot }
         .clip(MaterialShapes.Cookie12Sided.toShape()).background(MaterialTheme.colorScheme.primaryContainer))
            Icon(if (archived) Icons.Rounded.Inventory else Icons.Rounded.LocalShipping, null,
  Modifier.size(64.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
 }
        Spacer(Modifier.height(24.dp))
        Text(if (archived) "No archived parcels" else "No tracked parcels", style = MaterialTheme.typography.headlineSmall)
        Text(
     if (archived) "Delivered parcels are archived here automatically."
     else "Tap + or share a tracking link into the app.",
     style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
