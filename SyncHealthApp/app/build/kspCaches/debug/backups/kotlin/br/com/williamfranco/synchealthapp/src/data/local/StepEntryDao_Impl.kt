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
public class StepEntryDao_Impl(
  __db: RoomDatabase,
) : StepEntryDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfStepEntryEntity: EntityInsertAdapter<StepEntryEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfStepEntryEntity = object : EntityInsertAdapter<StepEntryEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `step_entries` (`id`,`stepCount`,`timestamp`,`synced`) VALUES (?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: StepEntryEntity) {
        statement.bindText(1, entity.id)
        statement.bindLong(2, entity.stepCount.toLong())
        statement.bindLong(3, entity.timestamp)
        val _tmp: Int = if (entity.synced) 1 else 0
        statement.bindLong(4, _tmp.toLong())
      }
    }
  }

  public override suspend fun insert(entry: StepEntryEntity): Unit = performSuspending(__db, false,
      true) { _connection ->
    __insertAdapterOfStepEntryEntity.insert(_connection, entry)
  }

  public override suspend fun totalBetween(start: Long, end: Long): Int {
    val _sql: String =
        "SELECT COALESCE(SUM(stepCount), 0) FROM step_entries WHERE timestamp >= ? AND timestamp < ?"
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

  public override suspend fun entriesBetween(start: Long, end: Long): List<StepEntryEntity> {
    val _sql: String =
        "SELECT * FROM step_entries WHERE timestamp >= ? AND timestamp < ? ORDER BY timestamp DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, start)
        _argIndex = 2
        _stmt.bindLong(_argIndex, end)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfStepCount: Int = getColumnIndexOrThrow(_stmt, "stepCount")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _columnIndexOfSynced: Int = getColumnIndexOrThrow(_stmt, "synced")
        val _result: MutableList<StepEntryEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: StepEntryEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpStepCount: Int
          _tmpStepCount = _stmt.getLong(_columnIndexOfStepCount).toInt()
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          val _tmpSynced: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfSynced).toInt()
          _tmpSynced = _tmp != 0
          _item = StepEntryEntity(_tmpId,_tmpStepCount,_tmpTimestamp,_tmpSynced)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun totalForDay(dayStart: Long, dayEnd: Long): Int {
    val _sql: String =
        "SELECT COALESCE(SUM(stepCount), 0) FROM step_entries WHERE timestamp >= ? AND timestamp < ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, dayStart)
        _argIndex = 2
        _stmt.bindLong(_argIndex, dayEnd)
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

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
