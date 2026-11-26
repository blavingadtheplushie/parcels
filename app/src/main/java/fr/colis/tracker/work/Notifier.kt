package fr.colis.tracker.work

import android.Manifest
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.*
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import fr.colis.tracker.MainActivity
import fr.colis.tracker.R
import fr.colis.tracker.data.*

object Notifier {
    private const val CH_UPDATES = "updates"
    private const val CH_DELIVERY = "delivery"
    private const val GROUP = "parcels"

    fun createChannels(ctx: Context) {
        NotificationManagerCompat.from(ctx).createNotificationChannelsCompat(listOf(
     NotificationChannelCompat.Builder(CH_UPDATES, NotificationManagerCompat.IMPORTANCE_DEFAULT)
  .setName("Mises à jour des colis").setDescription("Chaque nouvelle étape de suivi").build(),
     NotificationChannelCompat.Builder(CH_DELIVERY, NotificationManagerCompat.IMPORTANCE_HIGH)
  .setName("Livraison et retrait").setDescription("En livraison, à retirer, livré, problème").build(),
        ))
    }

    @SuppressLint("MissingPermission")
    fun notifyUpdate(ctx: Context, parcel: ParcelEntity, events: List<EventEntity>) {
        if (Build.VERSION.SDK_INT >= 33 &&
     ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
        val latest = events.lastOrNull() ?: return
 val carrier = Carriers.byId(parcel.carrierId)
        val important = parcel.status in setOf(
     ParcelStatus.OUT_FOR_DELIVERY, ParcelStatus.AVAILABLE_FOR_PICKUP, ParcelStatus.DELIVERED, ParcelStatus.EXCEPTION
        )
        val open = Intent(Intent.ACTION_VIEW, "colis://parcel/${parcel.id}".toUri(), ctx, MainActivity::class.java)
     .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
 val pi = PendingIntent.getActivity(ctx, parcel.id.toInt(), open,
     PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)

        val title = "${parcel.status.label} · ${parcel.label ?: carrier?.name ?: parcel.trackingNumber}"
        val style = if (events.size > 1) NotificationCompat.InboxStyle().also { s ->
     events.takeLast(5).reversed().forEach { s.addLine(it.description) }
        } else NotificationCompat.BigTextStyle().bigText(
     listOfNotNull(latest.description, latest.location).joinToString("\n")
        )

 val n = NotificationCompat.Builder(ctx, if (important) CH_DELIVERY else CH_UPDATES)
     .setSmallIcon(R.drawable.ic_package)
     .setContentTitle(title)
     .setContentText(latest.description)
     .setStyle(style)
     .setWhen(latest.timestamp).setShowWhen(true)
     .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setContentIntent(pi).setAutoCancel(true)
     .setGroup(GROUP)
     .apply { if (parcel.pickupCode != null && parcel.status == ParcelStatus.AVAILABLE_FOR_PICKUP) setSubText("Code : ${parcel.pickupCode}") }
            .build()

        val nm = NotificationManagerCompat.from(ctx)
        nm.notify(parcel.id.toInt(), n)
        nm.notify(0, NotificationCompat.Builder(ctx, CH_UPDATES)
            .setSmallIcon(R.drawable.ic_package).setGroup(GROUP).setGroupSummary(true).setAutoCancel(true).build())
    }
}
