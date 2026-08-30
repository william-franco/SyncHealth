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
public class HydrationEntryDao_Impl(
  __db: RoomDatabase,
) : HydrationEntryDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfHydrationEntryEntity: EntityInsertAdapter<HydrationEntryEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfHydrationEntryEntity = object :
        EntityInsertAdapter<HydrationEntryEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `hydration_entries` (`id`,`amountMl`,`timestamp`,`synced`) VALUES (?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: HydrationEntryEntity) {
        statement.bindText(1, entity.id)
        statement.bindLong(2, entity.amountMl.toLong())
        statement.bindLong(3, entity.timestamp)
        val _tmp: Int = if (entity.synced) 1 else 0
        statement.bindLong(4, _tmp.toLong())
      }
    }
  }

  public override suspend fun insert(entry: HydrationEntryEntity): Unit = performSuspending(__db,
      false, true) { _connection ->
    __insertAdapterOfHydrationEntryEntity.insert(_connection, entry)
  }

  public override suspend fun totalBetween(start: Long, end: Long): Int {
    val _sql: String =
        "SELECT COALESCE(SUM(amountMl), 0) FROM hydration_entries WHERE timestamp >= ? AND timestamp < ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, start)
        _argIndex = 2
        _stmt.bindLong(_argIndex, end)
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun entriesBetween(start: Long, end: Long): List<HydrationEntryEntity> {
    val _sql: String =
        "SELECT * FROM hydration_entries WHERE timestamp >= ? AND timestamp < ? ORDER BY timestamp DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, start)
        _argIndex = 2
        _stmt.bindLong(_argIndex, end)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfAmountMl: Int = getColumnIndexOrThrow(_stmt, "amountMl")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _columnIndexOfSynced: Int = getColumnIndexOrThrow(_stmt, "synced")
        val _result: MutableList<HydrationEntryEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: HydrationEntryEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpAmountMl: Int
          _tmpAmountMl = _stmt.getLong(_columnIndexOfAmountMl).toInt()
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          val _tmpSynced: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfSynced).toInt()
          _tmpSynced = _tmp != 0
          _item = HydrationEntryEntity(_tmpId,_tmpAmountMl,_tmpTimestamp,_tmpSynced)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteById(id: String) {
    val _sql: String = "DELETE FROM hydration_entries WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, id)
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
