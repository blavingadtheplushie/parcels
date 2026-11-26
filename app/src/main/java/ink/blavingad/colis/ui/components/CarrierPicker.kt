package ink.blavingad.colis.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ink.blavingad.colis.data.Carrier
import ink.blavingad.colis.data.Carriers
import ink.blavingad.colis.data.ParcelStatus
import ink.blavingad.colis.data.Region
import ink.blavingad.colis.ui.components.Fmt
import ink.blavingad.colis.ui.map.MapPoint

/**
 * Sélecteur de transporteur : bottom sheet avec recherche instantanée,
 * regroupement France / International, pastille de couleur et coche sur la sélection.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CarrierPickerSheet(
    current: String?,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit,
    title: String = "Choose carrier",
) {
    var query by remember { mutableStateOf("") }
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheet) {
        Column(Modifier.fillMaxWidth().heightIn(max = 640.dp)) {
            Text(title, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(horizontal = 24.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Search") },
                singleLine = true,
                leadingIcon = { Icon(Icons.Rounded.Search, null) },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp),
            )
            val q = query.trim()
            val match: (Carrier) -> Boolean = { q.isBlank() || it.name.contains(q, ignoreCase = true) || it.id.contains(q, ignoreCase = true) }
            val auto = listOf(Carriers.auto).filter(match)
            val fr = Carriers.france.filter(match)
            val intl = Carriers.international.filter(match)

            LazyColumn(Modifier.weight(1f, fill = false)) {
                if (auto.isNotEmpty()) item(key = "hdr-auto") { PickerSection("Automatic detection") }
                items(auto, key = { it.id }) { c -> PickerRow(c, current == c.id, onPick) }
                if (fr.isNotEmpty()) item(key = "h-fr") { PickerSection("France") }
                items(fr, key = { it.id }) { c -> PickerRow(c, current == c.id, onPick) }
                if (intl.isNotEmpty()) item(key = "h-intl") { PickerSection("International") }
                items(intl, key = { it.id }) { c -> PickerRow(c, current == c.id, onPick) }
                if (auto.isEmpty() && fr.isEmpty() && intl.isEmpty()) {
                    item(key = "none") {
                        Text(
                            "No carrier matches “$q”",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(24.dp),
                        )
                    }
                }
                item(key = "pad") { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
private fun PickerSection(title: String) =
    Text(
        title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 24.dp, top = 12.dp, bottom = 4.dp),
    )

@Composable
private fun PickerRow(c: Carrier, selected: Boolean, onPick: (String) -> Unit) {
    ListItem(
        headlineContent = { Text(c.name) },
        supportingContent = { Text(if (c.region == Region.FRANCE) "France" else "International", style = MaterialTheme.typography.bodySmall) },
        leadingContent = { Box(Modifier.size(14.dp).background(Color(c.color), CircleShape)) },
        trailingContent = if (selected) {
            { Icon(Icons.Rounded.Check, null, tint = MaterialTheme.colorScheme.primary) }
        } else null,
        modifier = Modifier.clickable { onPick(c.id) },
    )
}

/* ---------- Popup d'étape expressive (plein écran carte) ---------- */

/** Popup en bas de la carte plein écran : icône de statut morphing, nom de l'étape, lieu, date et heure. */
@Composable
fun StepPopup(point: MapPoint?, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    AnimatedVisibility(
        point != null,
        modifier = modifier,
        enter = fadeIn() + slideInVertically { it },
        exit = fadeOut() + slideOutVertically { it },
    ) {
        val p = point ?: return@AnimatedVisibility
        Card(
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
            modifier = Modifier.fillMaxWidth().padding(16.dp),
        ) {
            Row(
                Modifier.padding(horizontal = 20.dp, vertical = 16.dp).fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StatusShapeIcon(p.status ?: ParcelStatus.IN_TRANSIT, size = 56.dp)
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        p.description.ifBlank { p.label.ifBlank { "Stop" } },
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                    )
                    if (p.location.isNotBlank()) {
                        Text(p.location, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (p.timestamp != 0L) {
                        Text(Fmt.dateTime(p.timestamp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, "Close") }
            }
        }
    }
}
