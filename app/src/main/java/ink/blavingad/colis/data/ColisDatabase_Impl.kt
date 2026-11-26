package ink.blavingad.colis.`data`

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class ColisDatabase_Impl : ColisDatabase() {
  private val _parcelDao: Lazy<ParcelDao> = lazy {
    ParcelDao_Impl(this)
  }

  private val _geoDao: Lazy<GeoDao> = lazy {
    GeoDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(1, "3f43a4c4d80adde9192786f305db98f1", "0fdca4f544864f2138d714a40e428d96") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `parcels` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `trackingNumber` TEXT NOT NULL, `carrierId` TEXT NOT NULL, `label` TEXT, `postcode` TEXT, `status` TEXT NOT NULL, `lastEventSummary` TEXT, `lastEventAt` INTEGER, `etaAt` INTEGER, `deliveredAt` INTEGER, `createdAt` INTEGER NOT NULL, `lastCheckedAt` INTEGER, `lastError` TEXT, `archived` INTEGER NOT NULL, `archivedAt` INTEGER, `notificationsEnabled` INTEGER NOT NULL, `pickupCode` TEXT, `pickupPointName` TEXT, `pickupDeadline` INTEGER, `pickupBarcode` TEXT, `pickupBarcodeFormat` TEXT)")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_parcels_trackingNumber` ON `parcels` (`trackingNumber`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `events` (`parcelId` INTEGER NOT NULL, `hash` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, `description` TEXT NOT NULL, `location` TEXT, `status` TEXT NOT NULL, `lat` REAL, `lon` REAL, PRIMARY KEY(`parcelId`, `hash`), FOREIGN KEY(`parcelId`) REFERENCES `parcels`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_events_parcelId` ON `events` (`parcelId`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `geocache` (`query` TEXT NOT NULL, `lat` REAL, `lon` REAL, `fetchedAt` INTEGER NOT NULL, PRIMARY KEY(`query`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '3f43a4c4d80adde9192786f305db98f1')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `parcels`")
        connection.execSQL("DROP TABLE IF EXISTS `events`")
        connection.execSQL("DROP TABLE IF EXISTS `geocache`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        connection.execSQL("PRAGMA foreign_keys = ON")
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection): RoomOpenDelegate.ValidationResult {
        val _columnsParcels: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsParcels.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsParcels.put("trackingNumber", TableInfo.Column("trackingNumber", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsParcels.put("carrierId", TableInfo.Column("carrierId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsParcels.put("label", TableInfo.Column("label", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsParcels.put("postcode", TableInfo.Column("postcode", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsParcels.put("status", TableInfo.Column("status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsParcels.put("lastEventSummary", TableInfo.Column("lastEventSummary", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsParcels.put("lastEventAt", TableInfo.Column("lastEventAt", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsParcels.put("etaAt", TableInfo.Column("etaAt", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsParcels.put("deliveredAt", TableInfo.Column("deliveredAt", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsParcels.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsParcels.put("lastCheckedAt", TableInfo.Column("lastCheckedAt", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsParcels.put("lastError", TableInfo.Column("lastError", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsParcels.put("archived", TableInfo.Column("archived", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsParcels.put("archivedAt", TableInfo.Column("archivedAt", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsParcels.put("notificationsEnabled", TableInfo.Column("notificationsEnabled", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsParcels.put("pickupCode", TableInfo.Column("pickupCode", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsParcels.put("pickupPointName", TableInfo.Column("pickupPointName", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsParcels.put("pickupDeadline", TableInfo.Column("pickupDeadline", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsParcels.put("pickupBarcode", TableInfo.Column("pickupBarcode", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsParcels.put("pickupBarcodeFormat", TableInfo.Column("pickupBarcodeFormat", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysParcels: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesParcels: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesParcels.add(TableInfo.Index("index_parcels_trackingNumber", true, listOf("trackingNumber"), listOf("ASC")))
        val _infoParcels: TableInfo = TableInfo("parcels", _columnsParcels, _foreignKeysParcels, _indicesParcels)
        val _existingParcels: TableInfo = read(connection, "parcels")
        if (!_infoParcels.equals(_existingParcels)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |parcels(ink.blavingad.colis.data.ParcelEntity).
              | Expected:
              |""".trimMargin() + _infoParcels + """
              |
              | Found:
              |""".trimMargin() + _existingParcels)
        }
        val _columnsEvents: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsEvents.put("parcelId", TableInfo.Column("parcelId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsEvents.put("hash", TableInfo.Column("hash", "TEXT", true, 2, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsEvents.put("timestamp", TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsEvents.put("description", TableInfo.Column("description", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsEvents.put("location", TableInfo.Column("location", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsEvents.put("status", TableInfo.Column("status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsEvents.put("lat", TableInfo.Column("lat", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsEvents.put("lon", TableInfo.Column("lon", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysEvents: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysEvents.add(TableInfo.ForeignKey("parcels", "CASCADE", "NO ACTION", listOf("parcelId"), listOf("id")))
        val _indicesEvents: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesEvents.add(TableInfo.Index("index_events_parcelId", false, listOf("parcelId"), listOf("ASC")))
        val _infoEvents: TableInfo = TableInfo("events", _columnsEvents, _foreignKeysEvents, _indicesEvents)
        val _existingEvents: TableInfo = read(connection, "events")
        if (!_infoEvents.equals(_existingEvents)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |events(ink.blavingad.colis.data.EventEntity).
              | Expected:
              |""".trimMargin() + _infoEvents + """
              |
              | Found:
              |""".trimMargin() + _existingEvents)
        }
        val _columnsGeocache: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsGeocache.put("query", TableInfo.Column("query", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsGeocache.put("lat", TableInfo.Column("lat", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsGeocache.put("lon", TableInfo.Column("lon", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsGeocache.put("fetchedAt", TableInfo.Column("fetchedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysGeocache: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesGeocache: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoGeocache: TableInfo = TableInfo("geocache", _columnsGeocache, _foreignKeysGeocache, _indicesGeocache)
        val _existingGeocache: TableInfo = read(connection, "geocache")
        if (!_infoGeocache.equals(_existingGeocache)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |geocache(ink.blavingad.colis.data.GeoCacheEntity).
              | Expected:
              |""".trimMargin() + _infoGeocache + """
              |
              | Found:
              |""".trimMargin() + _existingGeocache)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "parcels", "events", "geocache")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(ParcelDao::class, ParcelDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(GeoDao::class, GeoDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>): List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun parcelDao(): ParcelDao = _parcelDao.value

  public override fun geoDao(): GeoDao = _geoDao.value

  public override fun clearAllTables() {
    performClear(true, "parcels", "events", "geocache")
  }
}
