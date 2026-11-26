package ink.blavingad.colis

import android.app.Application
import android.content.Context
import androidx.room.Room
import ink.blavingad.colis.data.ColisDatabase
import ink.blavingad.colis.data.SettingsStore
import ink.blavingad.colis.geo.Geocoder
import ink.blavingad.colis.tracking.TrackingRepository
import ink.blavingad.colis.widget.WidgetUpdater
import ink.blavingad.colis.work.Notifier
import ink.blavingad.colis.work.RefreshWorker
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.drop
import okhttp3.Cache
import okhttp3.OkHttpClient
import org.maplibre.android.MapLibre
import org.maplibre.android.offline.OfflineManager
import java.io.File
import java.util.concurrent.TimeUnit

class ColisApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
 container = AppContainer(this)
        Notifier.createChannels(this)
        // MapLibre : si la lib native ne charge pas, on ne doit pas tuer l'app au démarrage
        runCatching { MapLibre.getInstance(this) }
        runCatching {
            // Cache des tuiles de carte : 150 Mo
            OfflineManager.getInstance(this).setMaximumAmbientCacheSize(150L * 1024 * 1024, null)
        }
        runCatching { container.start() }
    }
}

class AppContainer(private val context: Context) {
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val db: ColisDatabase = Room.databaseBuilder(context, ColisDatabase::class.java, "colis.db")
 .fallbackToDestructiveMigration(true)
        .build()

    val settings = SettingsStore(context)

    val http: OkHttpClient = OkHttpClient.Builder()
        .cache(Cache(File(context.cacheDir, "http"), 20L * 1024 * 1024))
        .connectTimeout(15, TimeUnit.SECONDS)
 .callTimeout(40, TimeUnit.SECONDS)
        .build()

    val geocoder = Geocoder(http, db.geoDao())
    val repo = TrackingRepository(db, settings, http, geocoder)

    @OptIn(kotlinx.coroutines.FlowPreview::class)
    fun start() {
        // Les widgets se mettent à jour dès que la base change
 appScope.launch {
     db.parcelDao().observe(archived = false).drop(1).debounce(800).collect {
  runCatching { WidgetUpdater.updateAll(context) }
     }
        }
        appScope.launch {
     val s = settings.current()
     repo.autoArchive(s.archiveDelayDays)
     RefreshWorker.schedule(context, s.refreshMinutes)
 }
    }
}
