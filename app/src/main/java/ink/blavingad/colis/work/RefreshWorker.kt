package ink.blavingad.colis.work

import android.content.Context
import androidx.work.*
import ink.blavingad.colis.ColisApp
import java.util.concurrent.TimeUnit

class RefreshWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        val c = (applicationContext as ColisApp).container
        val s = c.settings.current()
        val outcomes = c.repo.refreshAll(force = inputData.getBoolean("force", false))
 if (s.notifications) {
     outcomes.filter { it.newEvents.isNotEmpty() && it.parcel.notificationsEnabled }
  .forEach { Notifier.notifyUpdate(applicationContext, it.parcel, it.newEvents) }
        }
        c.repo.autoArchive(s.archiveDelayDays)
        return Result.success()
    }

    companion object {
        private val network = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()

        fun schedule(ctx: Context, minutes: Int) {
     val req = PeriodicWorkRequestBuilder<RefreshWorker>(minutes.coerceAtLeast(15).toLong(), TimeUnit.MINUTES)
         .setConstraints(network)
         .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, TimeUnit.MINUTES)
  .build()
     WorkManager.getInstance(ctx).enqueueUniquePeriodicWork("refresh", ExistingPeriodicWorkPolicy.UPDATE, req)
 }

        fun runNow(ctx: Context) {
     val req = OneTimeWorkRequestBuilder<RefreshWorker>()
         .setInputData(workDataOf("force" to true))
         .setConstraints(network).build()
     WorkManager.getInstance(ctx).enqueueUniqueWork("refresh-now", ExistingWorkPolicy.REPLACE, req)
 }
    }
}
