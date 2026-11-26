package ink.blavingad.colis.`data`

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Double
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class GeoDao_Impl(
  __db: RoomDatabase,
) : GeoDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfGeoCacheEntity: EntityInsertAdapter<GeoCacheEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfGeoCacheEntity = object : EntityInsertAdapter<GeoCacheEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `geocache` (`query`,`lat`,`lon`,`fetchedAt`) VALUES (?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: GeoCacheEntity) {
        statement.bindText(1, entity.query)
        val _tmpLat: Double? = entity.lat
        if (_tmpLat == null) {
          statement.bindNull(2)
        } else {
          statement.bindDouble(2, _tmpLat)
        }
        val _tmpLon: Double? = entity.lon
        if (_tmpLon == null) {
          statement.bindNull(3)
        } else {
          statement.bindDouble(3, _tmpLon)
        }
        statement.bindLong(4, entity.fetchedAt)
      }
    }
  }

  public override suspend fun put(e: GeoCacheEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfGeoCacheEntity.insert(_connection, e)
  }

  public override suspend fun `get`(q: String): GeoCacheEntity? {
    val _sql: String = "SELECT * FROM geocache WHERE `query` = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, q)
        val _columnIndexOfQuery: Int = getColumnIndexOrThrow(_stmt, "query")
        val _columnIndexOfLat: Int = getColumnIndexOrThrow(_stmt, "lat")
        val _columnIndexOfLon: Int = getColumnIndexOrThrow(_stmt, "lon")
        val _columnIndexOfFetchedAt: Int = getColumnIndexOrThrow(_stmt, "fetchedAt")
        val _result: GeoCacheEntity?
        if (_stmt.step()) {
          val _tmpQuery: String
          _tmpQuery = _stmt.getText(_columnIndexOfQuery)
          val _tmpLat: Double?
          if (_stmt.isNull(_columnIndexOfLat)) {
            _tmpLat = null
          } else {
            _tmpLat = _stmt.getDouble(_columnIndexOfLat)
          }
          val _tmpLon: Double?
          if (_stmt.isNull(_columnIndexOfLon)) {
            _tmpLon = null
          } else {
            _tmpLon = _stmt.getDouble(_columnIndexOfLon)
          }
          val _tmpFetchedAt: Long
          _tmpFetchedAt = _stmt.getLong(_columnIndexOfFetchedAt)
          _result = GeoCacheEntity(_tmpQuery,_tmpLat,_tmpLon,_tmpFetchedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clear() {
    val _sql: String = "DELETE FROM geocache"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
