package fr.colis.tracker.ui.home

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
import androidx.compose.ui.graphics.Color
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
import fr.colis.tracker.ColisApp
import fr.colis.tracker.data.*
import fr.colis.tracker.tracking.TrackingRepository
import fr.colis.tracker.ui.add.AddParcelSheet
import fr.colis.tracker.ui.components.*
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
    ALL("Tous", { true }),
    MOVING("En route", { it.status in setOf(ParcelStatus.UNKNOWN, ParcelStatus.INFO_RECEIVED, ParcelStatus.IN_TRANSIT, ParcelStatus.OUT_FOR_DELIVERY) }),
    PICKUP("À retirer", { it.status == ParcelStatus.AVAILABLE_FOR_PICKUP }),
    ISSUES("Problèmes", { it.status == ParcelStatus.EXCEPTION || it.lastError != null }),
    DELIVERED("Livrés", { it.status == ParcelStatus.DELIVERED }),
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
         title = { Text(if (archived) "Archives" else "Mes colis") },
         subtitle = {
      val active = list?.count { it.status != ParcelStatus.DELIVERED } ?: 0
      Text(if (archived) "${list?.size ?: 0} colis" else "$active en cours")
         },
  navigationIcon = {
      if (archived) IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Retour") }
  },
         actions = {
      if (!archived) {
          IconButton(onClick = onOpenArchive) { Icon(Icons.Rounded.Inventory, "Archives") }
   IconButton(onClick = onOpenSettings) { Icon(Icons.Rounded.Settings, "Réglages") }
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
   if (t.isNullOrBlank()) snackbar.showSnackbar("Le presse-papiers est vide")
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
         if (archived) "Colis restauré" else "Colis archivé",
         actionLabel = "Annuler", duration = SnackbarDuration.Short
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
         Icon(icon, contentDescription = "Ajouter un colis", modifier = Modifier.animateIcon({ checkedProgress }))
            }
        },
    ) {
        FloatingActionButtonMenuItem(onClick = { expanded = false; onScan() },
     icon = { Icon(Icons.Rounded.QrCodeScanner, null) }, text = { Text("Scanner l'étiquette") })
 FloatingActionButtonMenuItem(onClick = { expanded = false; onPaste() },
     icon = { Icon(Icons.Rounded.ContentPaste, null) }, text = { Text("Coller un lien") })
 FloatingActionButtonMenuItem(onClick = { expanded = false; onType() },
     icon = { Icon(Icons.Rounded.Keyboard, null) }, text = { Text("Saisir un numéro") })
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
      Text("${carrier?.name ?: "Transporteur"} · ${p.status.label}",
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
      Icon(Icons.Rounded.Key, "Code de retrait disponible", tint = MaterialTheme.colorScheme.primary)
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
        Text(if (archived) "Aucun colis archivé" else "Aucun colis suivi", style = MaterialTheme.typography.headlineSmall)
        Text(
     if (archived) "Les colis livrés arrivent ici automatiquement."
     else "Appuie sur + ou partage un lien de suivi vers l'app.",
     style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
