package fr.colis.tracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import fr.colis.tracker.data.Carrier
import fr.colis.tracker.data.Carriers
import fr.colis.tracker.data.Region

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
    title: String = "Choisir le transporteur",
) {
    var query by remember { mutableStateOf("") }
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheet) {
        Column(Modifier.fillMaxWidth().heightIn(max = 640.dp)) {
            Text(title, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(horizontal = 24.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Rechercher") },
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
                if (auto.isNotEmpty()) item(key = "auto") { PickerSection("Détection automatique") }
                items(auto, key = { it.id }) { c -> PickerRow(c, current == c.id, onPick) }
                if (fr.isNotEmpty()) item(key = "h-fr") { PickerSection("France") }
                items(fr, key = { it.id }) { c -> PickerRow(c, current == c.id, onPick) }
                if (intl.isNotEmpty()) item(key = "h-intl") { PickerSection("International") }
                items(intl, key = { it.id }) { c -> PickerRow(c, current == c.id, onPick) }
                if (auto.isEmpty() && fr.isEmpty() && intl.isEmpty()) {
                    item(key = "none") {
                        Text(
                            "Aucun transporteur ne correspond à « $q »",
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
