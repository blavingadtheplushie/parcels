package ink.blavingad.colis.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.glance.*
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.*
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.components.CircleIconButton
import androidx.glance.appwidget.components.Scaffold
import androidx.glance.appwidget.components.TitleBar
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import ink.blavingad.colis.ColisApp
import ink.blavingad.colis.MainActivity
import ink.blavingad.colis.R
import ink.blavingad.colis.data.ParcelEntity
import ink.blavingad.colis.data.ParcelStatus
import ink.blavingad.colis.work.RefreshWorker

object WidgetUpdater {
    suspend fun updateAll(ctx: Context) {
        ParcelsWidget().updateAll(ctx)
 NextParcelWidget().updateAll(ctx)
    }
}

private fun openIntent(ctx: Context, id: Long) =
    Intent(Intent.ACTION_VIEW, "colis://parcel/$id".toUri(), ctx, MainActivity::class.java)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)

class RefreshCallback : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        RefreshWorker.runNow(context)
    }
}

@Composable
private fun statusColor(s: ParcelStatus): ColorProvider = when (s) {
    ParcelStatus.OUT_FOR_DELIVERY -> GlanceTheme.colors.primary
    ParcelStatus.AVAILABLE_FOR_PICKUP -> GlanceTheme.colors.secondary
    ParcelStatus.DELIVERED -> GlanceTheme.colors.tertiary
    ParcelStatus.EXCEPTION -> GlanceTheme.colors.error
    else -> GlanceTheme.colors.outline
}

/* ---------- Widget « Mes colis » (liste) ---------- */
class ParcelsWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Exact
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val dao = (context.applicationContext as ColisApp).container.db.parcelDao()
        provideContent {
     val parcels by dao.observe(false).collectAsState(initial = emptyList())
     GlanceTheme { ParcelsContent(context, parcels) }
        }
    }
}
class ParcelsWidgetReceiver : GlanceAppWidgetReceiver() { override val glanceAppWidget: GlanceAppWidget = ParcelsWidget() }

@Composable
private fun ParcelsContent(context: Context, parcels: List<ParcelEntity>) {
    Scaffold(
        titleBar = {
     TitleBar(
  startIcon = ImageProvider(R.drawable.ic_package),
         title = "Parcels · ${parcels.size}",
         actions = {
      CircleIconButton(
   imageProvider = ImageProvider(R.drawable.ic_refresh),
          contentDescription = "Refresh",
   onClick = actionRunCallback<RefreshCallback>(),
          backgroundColor = null,
      )
  }
     )
        },
        horizontalPadding = 12.dp,
    ) {
        if (parcels.isEmpty()) {
     Box(GlanceModifier.fillMaxSize(), contentAlignment = Alignment.Center) {
  Text("No active parcels", style = TextStyle(color = GlanceTheme.colors.onSurfaceVariant))
     }
 } else {
     LazyColumn(GlanceModifier.fillMaxSize()) {
         items(parcels, itemId = { it.id }) { p ->
      Column(GlanceModifier.fillMaxWidth().padding(bottom = 6.dp)) {
   Row(
       GlanceModifier.fillMaxWidth().background(GlanceTheme.colors.secondaryContainer)
    .cornerRadius(20.dp).padding(12.dp)
    .clickable(actionStartActivity(openIntent(context, p.id))),
verticalAlignment = Alignment.CenterVertically,
   ) {
       Box(GlanceModifier.size(12.dp).cornerRadius(6.dp).background(statusColor(p.status))) {}
       Spacer(GlanceModifier.width(10.dp))
       Column(GlanceModifier.defaultWeight()) {
           Text(p.label ?: p.trackingNumber, maxLines = 1, style = TextStyle(
        fontWeight = FontWeight.Medium, color = GlanceTheme.colors.onSecondaryContainer))
    Text(p.lastEventSummary ?: p.status.label, maxLines = 1, style = TextStyle(
 fontSize = 12.sp, color = GlanceTheme.colors.onSecondaryContainer))
}
       p.pickupCode?.let {
    Spacer(GlanceModifier.width(8.dp))
           Text(it, style = TextStyle(fontWeight = FontWeight.Bold, fontSize = 16.sp, color = GlanceTheme.colors.primary))
       }
          }
      }
         }
            }
        }
    }
}

/* ---------- Widget « Prochain colis » (gros code de retrait) ---------- */
class NextParcelWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Exact
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val dao = (context.applicationContext as ColisApp).container.db.parcelDao()
        provideContent {
     val parcels by dao.observe(false).collectAsState(initial = emptyList())
            val p = parcels.firstOrNull { it.status == ParcelStatus.AVAILABLE_FOR_PICKUP }
         ?: parcels.firstOrNull { it.status == ParcelStatus.OUT_FOR_DELIVERY }
  ?: parcels.firstOrNull()
     GlanceTheme { NextContent(context, p) }
        }
    }
}
class NextParcelWidgetReceiver : GlanceAppWidgetReceiver() { override val glanceAppWidget: GlanceAppWidget = NextParcelWidget() }

@Composable
private fun NextContent(context: Context, p: ParcelEntity?) {
    val base = GlanceModifier.fillMaxSize().background(GlanceTheme.colors.primaryContainer).cornerRadius(28.dp).padding(16.dp)
    if (p == null) {
        Box(base, contentAlignment = Alignment.Center) {
     Text("Nothing to track 🎉", style = TextStyle(color = GlanceTheme.colors.onPrimaryContainer))
 }
        return
    }
    val on = GlanceTheme.colors.onPrimaryContainer
    Column(base.clickable(actionStartActivity(openIntent(context, p.id)))) {
        Text(p.status.label.uppercase(), style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold, color = on))
        Text(p.label ?: p.trackingNumber, maxLines = 2, style = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Medium, color = on))
        Spacer(GlanceModifier.defaultWeight())
        if (p.pickupCode != null) {
     Text("Code", style = TextStyle(fontSize = 11.sp, color = on))
     Text(p.pickupCode, style = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.Bold, color = GlanceTheme.colors.primary))
     p.pickupPointName?.let { Text(it, maxLines = 1, style = TextStyle(fontSize = 12.sp, color = on)) }
        } else {
     Text(p.lastEventSummary ?: "", maxLines = 3, style = TextStyle(fontSize = 13.sp, color = on))
 }
    }
}
