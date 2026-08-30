package br.com.williamfranco.synchealthapp.src.`data`.local

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class HeartRateEntryDao_Impl(
  __db: RoomDatabase,
) : HeartRateEntryDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfHeartRateEntryEntity: EntityInsertAdapter<HeartRateEntryEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfHeartRateEntryEntity = object :
        EntityInsertAdapter<HeartRateEntryEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `heart_rate_entries` (`id`,`bpm`,`timestamp`,`isAlert`,`synced`) VALUES (?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: HeartRateEntryEntity) {
        statement.bindText(1, entity.id)
        statement.bindLong(2, entity.bpm.toLong())
        statement.bindLong(3, entity.timestamp)
        val _tmp: Int = if (entity.isAlert) 1 else 0
        statement.bindLong(4, _tmp.toLong())
        val _tmp_1: Int = if (entity.synced) 1 else 0
        statement.bindLong(5, _tmp_1.toLong())
      }
    }
  }

  public override suspend fun insert(entry: HeartRateEntryEntity): Unit = performSuspending(__db,
      false, true) { _connection ->
    __insertAdapterOfHeartRateEntryEntity.insert(_connection, entry)
  }

  public override suspend fun entriesBetween(start: Long, end: Long): List<HeartRateEntryEntity> {
    val _sql: String =
        "SELECT * FROM heart_rate_entries WHERE timestamp >= ? AND timestamp < ? ORDER BY timestamp ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, start)
        _argIndex = 2
        _stmt.bindLong(_argIndex, end)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfBpm: Int = getColumnIndexOrThrow(_stmt, "bpm")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _columnIndexOfIsAlert: Int = getColumnIndexOrThrow(_stmt, "isAlert")
        val _columnIndexOfSynced: Int = getColumnIndexOrThrow(_stmt, "synced")
        val _result: MutableList<HeartRateEntryEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: HeartRateEntryEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpBpm: Int
          _tmpBpm = _stmt.getLong(_columnIndexOfBpm).toInt()
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          val _tmpIsAlert: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsAlert).toInt()
          _tmpIsAlert = _tmp != 0
          val _tmpSynced: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfSynced).toInt()
          _tmpSynced = _tmp_1 != 0
          _item = HeartRateEntryEntity(_tmpId,_tmpBpm,_tmpTimestamp,_tmpIsAlert,_tmpSynced)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun latestBetween(start: Long, end: Long): HeartRateEntryEntity? {
    val _sql: String =
        "SELECT * FROM heart_rate_entries WHERE timestamp >= ? AND timestamp < ? ORDER BY timestamp DESC LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, start)
        _argIndex = 2
        _stmt.bindLong(_argIndex, end)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfBpm: Int = getColumnIndexOrThrow(_stmt, "bpm")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _columnIndexOfIsAlert: Int = getColumnIndexOrThrow(_stmt, "isAlert")
        val _columnIndexOfSynced: Int = getColumnIndexOrThrow(_stmt, "synced")
        val _result: HeartRateEntryEntity?
        if (_stmt.step()) {
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpBpm: Int
          _tmpBpm = _stmt.getLong(_columnIndexOfBpm).toInt()
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          val _tmpIsAlert: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsAlert).toInt()
          _tmpIsAlert = _tmp != 0
          val _tmpSynced: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfSynced).toInt()
          _tmpSynced = _tmp_1 != 0
          _result = HeartRateEntryEntity(_tmpId,_tmpBpm,_tmpTimestamp,_tmpIsAlert,_tmpSynced)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
