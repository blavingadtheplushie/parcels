package fr.colis.tracker.ui.add

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import fr.colis.tracker.data.*
import fr.colis.tracker.ui.components.scanBarcode
import fr.colis.tracker.ui.components.CarrierPickerSheet
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
fun AddParcelSheet(
    prefill: String?,
    onDismiss: () -> Unit,
    onAdd: suspend (number: String, carrierId: String, label: String?, postcode: String?, pickupCode: String?) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val parsed = remember(prefill) { prefill?.let(TrackingInputParser::parse).orEmpty() }

    var number by rememberSaveable(prefill) {
 mutableStateOf(parsed.firstOrNull()?.number ?: prefill?.trim()?.takeIf { it.length <= 40 }?.uppercase().orEmpty())
    }
    var label by rememberSaveable { mutableStateOf("") }
    var postcode by rememberSaveable { mutableStateOf("") }
    var pickupCode by rememberSaveable(prefill) { mutableStateOf(parsed.firstOrNull()?.pickupCode.orEmpty()) }
    var chosen by rememberSaveable { mutableStateOf<String?>(null) }
    var picker by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }

    val candidates = remember(number) { CarrierDetector.detect(number) }
    val carrierId = chosen ?: candidates.firstOrNull()?.carrier?.id
    val carrier = Carriers.byId(carrierId)

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
 Column(
     Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 24.dp).padding(bottom = 32.dp),
     verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
     Text("Ajouter un colis", style = MaterialTheme.typography.headlineSmall)

     if (parsed.size > 1) {
         Text("Plusieurs numéros trouvés", style = MaterialTheme.typography.labelLarge)
         FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      parsed.forEach { p -> SuggestionChip(onClick = { number = p.number; chosen = null }, label = { Text(p.number) }) }
         }
     }

     OutlinedTextField(
  value = number,
  onValueChange = { number = it.uppercase(); chosen = null },
  label = { Text("Numéro de suivi") },
  singleLine = true,
  modifier = Modifier.fillMaxWidth(),
         trailingIcon = {
      IconButton(onClick = { scanBarcode(context) { v, _ -> number = CarrierDetector.normalize(v); chosen = null } }) {
   Icon(Icons.Rounded.QrCodeScanner, "Scanner")
      }
         },
  supportingText = {
      val best = candidates.firstOrNull()
      Text(when {
   number.length < 8 -> "Colle un numéro ou un lien de suivi"
          best == null -> "Format inconnu : choisis le transporteur"
   best.score >= 80 -> "Détecté : ${best.carrier.name}"
   else -> "Probablement ${best.carrier.name} (à confirmer)"
      })
         },
     )

     AnimatedVisibility(number.length >= 8) {
         Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text("Transporteur", style = MaterialTheme.typography.labelLarge)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
   val shown = (candidates.take(5).map { it.carrier } + listOfNotNull(carrier)).distinct()
          shown.forEach { c ->
       FilterChip(
    selected = carrierId == c.id,
    onClick = { chosen = c.id },
    label = { Text(c.name) },
    leadingIcon = { Box(Modifier.size(10.dp).background(Color(c.color), CircleShape)) },
       )
          }
   AssistChip(onClick = { picker = true }, label = { Text("Autre…") },
       leadingIcon = { Icon(Icons.Rounded.Search, null, Modifier.size(18.dp)) })
      }
         }
     }

     AnimatedVisibility(carrier?.needsPostcode == true) {
         OutlinedTextField(postcode, { postcode = it }, label = { Text("Code postal du destinataire") },
      singleLine = true, modifier = Modifier.fillMaxWidth())
     }
     OutlinedTextField(label, { label = it }, label = { Text("Nom (ex. Chaussures Vinted)") },
         singleLine = true, modifier = Modifier.fillMaxWidth())
     OutlinedTextField(pickupCode, { pickupCode = it.uppercase() }, label = { Text("Code de retrait (facultatif)") },
         singleLine = true, modifier = Modifier.fillMaxWidth(),
         leadingIcon = { Icon(Icons.Rounded.Key, null) })

            Button(
         onClick = {
      val c = carrierId ?: return@Button
      busy = true
      scope.launch { onAdd(number, c, label, postcode, pickupCode); busy = false }
  },
  enabled = number.length >= 6 && carrierId != null && !busy,
  shapes = ButtonDefaults.shapes(),
         modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
     ) {
         if (busy) LoadingIndicator(Modifier.size(28.dp), color = MaterialTheme.colorScheme.onPrimary)
         else Text("Suivre ce colis")
     }
        }
    }

    if (picker) CarrierPickerSheet(current = carrierId, onPick = { chosen = it; picker = false }, onDismiss = { picker = false })
}


